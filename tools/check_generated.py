#!/usr/bin/env python3
"""Reruns every generator (tools/**/gen_*.py) in a throwaway copy of the repo and fails on any difference.

Usage (repo root, standard library only):  python3 tools/check_generated.py [--script <substr>] [--serial] [--jobs N] [--keep] [--only s] [--no-warn]

guide/generated-files.md promises that a generator run leaves `git status` clean. This checks it without touching your
working tree: it copies tools/, guide/, gradle.properties and src/main/{resources,java} (APFS clones, in parallel), runs
the generators and compares file hashes with the working tree.

Speed: every generator runs through tools/_gen_trace.py, which records the files it reads and writes. The first run (or any
run after a generator was added, removed or reordered) is serial, in the order of tools/generators.json, and saves the
dependency graph to build/check_generated_deps.json. Later runs start generators that do not depend on each other at the
same time, longest chain first. After a parallel run the recorded reads and writes are checked against the graph: if any
generator read a file an unordered generator wrote (the graph is stale), the findings of that run are discarded and the whole
check reruns serially, so the result is always the one a serial run gives. --serial forces the serial run (and rebuilds the graph).

Errors:
  gen-drift   a generator rewrites a file: the file was hand-edited (never do that) or the generator is out of date
              (extend the script so a rerun keeps the file)
  gen-fail    a generator exits non-zero (its own rule checks, such as the yield cap and the gates, exit 1 on a violation)
  gen-new     a generator creates a file that is not in the working tree (run it and commit, or the file is stale output)

--script limits the run to generators whose path contains the substring (serial); --keep leaves the copy (path printed).
"""

import concurrent.futures
import hashlib
import json
import os
import shutil
import subprocess
import sys
import tempfile
import time
from pathlib import Path

from _check_common import ROOT, TOOLS, cli

NAME = "check_generated"
PREFIXES = ("gen-",)  # finding ids this check emits (stale-allowlist detection)
COPY = ["tools", "guide", "gradle.properties", "src/main/resources", "src/main/java"]
TRACER = TOOLS / "_gen_trace.py"
CACHE = ROOT / "build" / "check_generated_deps.json"
CLONE_SPLIT = 250  # a directory with more entries than this is cloned in chunks of this size (in parallel); others whole


# ---- the throwaway copy ---------------------------------------------------------------------------------------------

def _cp(srcs, dst):
    """Clone files/directories into the directory `dst` (APFS clonefile on macOS, plain copy elsewhere)."""
    cmd = ["cp", "-cR"] if sys.platform == "darwin" else ["cp", "-R"]
    if subprocess.run(cmd + [str(s) for s in srcs] + [str(dst)], capture_output=True).returncode == 0:
        return
    for s in srcs:
        if s.is_dir():
            shutil.copytree(s, dst / s.name, dirs_exist_ok=True, ignore=shutil.ignore_patterns("__pycache__"))
        else:
            shutil.copy2(s, dst / s.name)


def clone_all(work, jobs):
    """Copy COPY into `work`; directories near the top are split into many cp calls that run side by side."""
    tasks = []  # (list of sources, destination directory)

    def expand(src, depth):
        dst = work / src.relative_to(ROOT)
        entries = sorted(e for e in src.iterdir() if e.name != "__pycache__") if src.is_dir() else []
        if src.is_file() or (depth > 3 and len(entries) <= CLONE_SPLIT):
            tasks.append(([src], dst.parent))
            return
        dst.mkdir(parents=True, exist_ok=True)
        files = []
        for e in entries:
            if e.is_dir() and not e.is_symlink():
                expand(e, depth + 1)
            else:
                files.append(e)
        for i in range(0, len(files), CLONE_SPLIT):
            tasks.append((files[i:i + CLONE_SPLIT], dst))

    for sub in COPY:
        expand(ROOT / sub, 1)
    with concurrent.futures.ThreadPoolExecutor(jobs) as pool:
        list(pool.map(lambda task: _cp(*task), tasks))


# ---- hashing the results --------------------------------------------------------------------------------------------

def md5(path):
    try:
        return hashlib.md5(Path(path).read_bytes()).hexdigest()
    except OSError:
        return None


def list_files(base):
    """Relative paths of every file under the COPY entries of `base` (stat-free scandir walk)."""
    out = set()
    for sub in COPY:
        top = base / sub
        if top.is_file():
            out.add(sub)
            continue
        stack = [top]
        while stack:
            with os.scandir(stack.pop()) as it:
                for e in it:
                    if e.is_dir(follow_symlinks=False):
                        if e.name != "__pycache__":
                            stack.append(e.path)
                    else:
                        out.add(os.path.relpath(e.path, base))
    return out


def modified_since(base, started_ns):
    """Relative paths of files touched after `started_ns` (cheap stat walk; only those get re-hashed)."""
    out = []
    for sub in COPY:
        top = base / sub
        stack = [top]
        while stack:
            d = stack.pop()
            if d.is_file():
                if d.stat().st_mtime_ns >= started_ns:
                    out.append(d.relative_to(base).as_posix())
                continue
            with os.scandir(d) as it:
                for e in it:
                    if e.is_dir(follow_symlinks=False):
                        if e.name != "__pycache__":
                            stack.append(Path(e.path))
                    elif e.stat().st_mtime_ns >= started_ns:
                        out.append(Path(e.path).relative_to(base).as_posix())
    return out


# ---- the dependency graph -------------------------------------------------------------------------------------------

class Node:
    """What one generator did: exact files read / written, directories listed, directory trees removed."""

    def __init__(self, trace):
        self.reads = set(trace["reads"])
        self.listed = set(trace["listed"])
        self.writes = set(trace["writes"])
        self.trees = tuple(trace.get("trees", ()))
        self.opaque = trace["opaque"]
        self.wdirs = set()  # every ancestor directory of a written file ("" is the repo root)
        for w in self.writes:
            while "/" in w:
                w = w.rsplit("/", 1)[0]
                if w in self.wdirs:
                    break
                self.wdirs.add(w)
        self.wdirs.add("")
        self.rw = self.reads | self.writes


def must_follow(a, b):
    """True when b (later in the order) has to wait for a: it reads, lists or writes what a writes, or writes what a reads."""
    if a.opaque or b.opaque:
        return True
    if a.writes & b.rw or b.writes & a.reads:
        return True
    if a.wdirs & b.listed or b.wdirs & a.listed:
        return True
    for tree in a.trees:  # a removed a whole directory: anything of b below it conflicts
        pre = tree + "/"
        if any(r.startswith(pre) for r in b.rw) or any(d == tree or d.startswith(pre) for d in b.listed):
            return True
    for tree in b.trees:
        pre = tree + "/"
        if any(r.startswith(pre) for r in a.reads) or any(d == tree or d.startswith(pre) for d in a.listed):
            return True
    return False


def conflict_edges(nodes):
    """{j: [i, ...]} for every pair i < j that must keep its order (before transitive reduction)."""
    return {j: [i for i in range(j) if must_follow(nodes[i], nodes[j])] for j in range(len(nodes))}


def reduce_edges(edges):
    """Transitive reduction: drop i from j's list when another kept dependency of j already (transitively) follows i."""
    closure, kept = [], {}
    for j in range(len(edges)):
        reach, keep = 0, []
        for i in sorted(edges[j], reverse=True):
            if not (reach >> i) & 1:
                keep.append(i)
                reach |= closure[i]
        closure.append(reach | 1 << j)
        kept[j] = sorted(keep)
    return kept, closure


def load_cache(plan):
    try:
        data = json.loads(CACHE.read_text())
    except (OSError, ValueError):
        return None
    if data.get("plan") != plan:
        return None
    return data


def save_cache(plan, kept, seconds):
    CACHE.parent.mkdir(parents=True, exist_ok=True)
    CACHE.write_text(json.dumps({"plan": plan, "deps": {str(j): d for j, d in kept.items()},
                                 "seconds": [round(s, 2) for s in seconds]}))


# ---- one attempt ----------------------------------------------------------------------------------------------------

def attempt(plan, deps, seconds, jobs, keep):
    """Run `plan` once with the given dependency lists. Returns (findings, nodes, durations, work path or None).

    findings: [(id, message, repo-relative file, key)]."""
    findings = []
    work = Path(tempfile.mkdtemp(prefix="cemr_generated_"))
    traces = Path(tempfile.mkdtemp(prefix="cemr_traces_"))
    started_all = time.time_ns() - 50_000_000
    try:
        t_clone = time.time()
        clone_all(work, jobs)
        clone_secs = time.time() - t_clone
        if (ROOT / "run").exists() and not (work / "run").exists():
            os.symlink(ROOT / "run", work / "run")
        env = dict(os.environ, PYTHONDONTWRITEBYTECODE="1")
        root_hash, seen = {}, {}  # hashes of the working tree (lazy) and of the copy as it stands after the finished runs

        def want(k):
            if k not in root_hash:
                root_hash[k] = md5(ROOT / k) if (ROOT / k).is_file() else None
            return root_hash[k]

        def run_one(j):
            script = plan[j]
            t0 = time.time()
            trace = traces / ("%d.json" % j)
            try:
                proc = subprocess.run([sys.executable, str(TRACER), str(trace), script], cwd=work, capture_output=True,
                                      text=True, timeout=300, env=env)
                rc, tail = proc.returncode, (proc.stderr or proc.stdout).strip().splitlines()[-1:] or [""]
            except subprocess.TimeoutExpired:
                rc, tail = "timeout", ["exceeded 300 s"]
            return j, rc, tail, time.time() - t0, time.time_ns()

        nodes, durations = [None] * len(plan), [0.0] * len(plan)

        def finish(j, rc, tail, secs, t_start_ns):
            script = plan[j]
            durations[j] = secs
            if rc != 0:
                findings.append(("gen-fail", "%s exited %s: %s" % (script, rc, tail[0][:300]), script, script))
            try:
                nodes[j] = Node(json.loads((traces / ("%d.json" % j)).read_text()))
            except (OSError, ValueError):
                nodes[j] = Node({"reads": [], "listed": [], "writes": [], "opaque": True})  # no trace: treat as a barrier
            node = nodes[j]
            written = {w for w in node.writes if not w.startswith("tools/")}
            if node.opaque:  # it started other processes: find what changed by modification time, as nothing else ran
                written |= {k for k in modified_since(work, t_start_ns - int(secs * 1e9) - 50_000_000) if not k.startswith("tools/")}
            changed = []
            for k in sorted(written):
                f = work / k
                if not f.is_file():
                    continue
                h = md5(f)
                if h != seen.get(k, want(k)):
                    changed.append(k)
                seen[k] = h
            for k in changed[:6]:
                kind = "gen-drift" if want(k) is not None else "gen-new"
                what = "rewrites" if want(k) is not None else "creates"
                findings.append((kind, "%s %s %s (hand-edited, or the generator is stale)" % (script, what, k), k, script))
            if len(changed) > 6:
                findings.append(("gen-drift", "%s changes %d more files" % (script, len(changed) - 6), script, script))

        # Schedule: a generator starts once everything it depends on has finished; longest remaining chain first.
        n = len(plan)
        waiting = {j: set(deps[j]) for j in range(n)}
        followers = {j: [] for j in range(n)}
        for j in range(n):
            for i in deps[j]:
                followers[i].append(j)
        tail_len = [0.0] * n  # longest chain of (previous) durations from j to the end
        for j in range(n - 1, -1, -1):
            tail_len[j] = seconds[j] + max((tail_len[f] for f in followers[j]), default=0.0)
        ready = [j for j in range(n) if not waiting[j]]
        t_sched = time.time()
        with concurrent.futures.ThreadPoolExecutor(jobs) as pool:
            running = {}
            while ready or running:
                ready.sort(key=lambda j: (-tail_len[j], j))
                while ready and len(running) < jobs:
                    j = ready.pop(0)
                    running[pool.submit(run_one, j)] = j
                done, _ = concurrent.futures.wait(running, return_when=concurrent.futures.FIRST_COMPLETED)
                for fut in done:
                    del running[fut]
                    j, rc, tail, secs, t_end = fut.result()
                    finish(j, rc, tail, secs, t_end)
                    for f in followers[j]:
                        waiting[f].discard(j)
                        if not waiting[f]:
                            ready.append(f)

        sched_secs = time.time() - t_sched
        t_final = time.time()
        # Whatever the traces did not show (files made or deleted behind their back).
        work_files, root_files = list_files(work), list_files(ROOT)
        for k in sorted(root_files - work_files):
            if not k.startswith("tools/"):
                findings.append(("gen-drift", "a generator deletes %s" % k, k, None))
        for k in modified_since(work, started_all):
            if k.startswith("tools/") or k in seen:
                continue
            h = md5(work / k)
            if h != want(k):
                kind = "gen-drift" if want(k) is not None else "gen-new"
                findings.append((kind, "a generator changes %s (not seen in any trace)" % k, k, None))
        if os.environ.get("CHECK_GENERATED_TIMING"):
            print("timing: clone %.1fs, generators %.1fs (sum of runs %.1fs), final pass %.1fs"
                  % (clone_secs, sched_secs, sum(durations), time.time() - t_final))
        return findings, nodes, durations, work
    finally:
        shutil.rmtree(traces, ignore_errors=True)
        if keep:
            print("copy kept at", work)
        else:
            shutil.rmtree(work, ignore_errors=True)


def run(ctx):
    manifest = json.loads((TOOLS / "generators.json").read_text())
    argv = sys.argv[1:]
    only_script = argv[argv.index("--script") + 1] if "--script" in argv else None
    jobs = int(argv[argv.index("--jobs") + 1]) if "--jobs" in argv else (os.cpu_count() or 4)
    scripts = sorted(p.relative_to(ROOT).as_posix() for p in TOOLS.glob("**/gen_*.py"))
    ordered = [s for s in manifest["first"] if s in scripts]
    last = [s for s in manifest["last"] if s in scripts]
    middle = [s for s in scripts if s not in ordered and s not in last]
    plan = [s for s in ordered + middle + last if s not in manifest.get("skip", {})]
    full = not only_script
    if only_script:
        plan = [s for s in plan if only_script in s]
    for s in manifest["first"] + manifest["last"]:
        if s not in scripts:
            ctx.error("gen-fail", "tools/generators.json names %s, which does not exist" % s)
    keep = "--keep" in argv
    n = len(plan)
    serial = {j: ([j - 1] if j else []) for j in range(n)}

    cache = load_cache(plan) if full and "--serial" not in argv else None
    findings, mode = None, "serial"
    if cache:
        deps = {int(j): d for j, d in cache["deps"].items()}
        seconds = cache["seconds"]
        found, nodes, durations, _ = attempt(plan, deps, seconds, jobs, keep)
        # Did every pair that must keep its order actually keep it? (edges found from this run's own traces)
        reach = []
        for j in range(n):
            r = 1 << j
            for i in deps[j]:
                r |= reach[i]
            reach.append(r)
        stale = [(i, j) for j, ins in conflict_edges(nodes).items() for i in ins if not (reach[j] >> i) & 1]
        if stale:
            i, j = stale[0]
            print("note: dependency graph is stale (%s and %s touch the same files unordered; %d such pairs): rerunning serially"
                  % (plan[i], plan[j], len(stale)))
        else:
            findings, mode = found, "parallel, %d jobs" % jobs
            save_cache(plan, reduce_edges(conflict_edges(nodes))[0], durations)
    if findings is None:
        found, nodes, durations, _ = attempt(plan, serial, [0.0] * n, 1, keep)
        findings = found
        if full:
            save_cache(plan, reduce_edges(conflict_edges(nodes))[0], durations)
    for kind, msg, file, key in findings:
        ctx.error(kind, msg, file=ROOT / file if file else None, key=key)
    print("%d generator(s) run (%s)" % (n, mode))


if __name__ == "__main__":
    sys.exit(cli(NAME, run))

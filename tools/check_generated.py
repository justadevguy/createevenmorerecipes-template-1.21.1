#!/usr/bin/env python3
"""Reruns every generator (tools/**/gen_*.py) in a throwaway copy of the repo and fails on any difference.

Usage (repo root, standard library only):  python3 tools/check_generated.py [--script <substr>] [--shard I/N] [--jobs N] [--keep] [--only s] [--no-warn]

guide/generated-files.md promises that a generator run leaves `git status` clean. This checks it for each generator on its
own, without touching your working tree: it copies tools/, guide/, gradle.properties and src/main/{resources,java} (one APFS
clone per directory on macOS) and runs the generators in the copy.

Speed: when every generator leaves the tree as it is, no generator can depend on another one's run, so they all run at the
same time in any order. tools/_gen_sandbox/sitecustomize.py makes that safe: a write that changes nothing never touches the
disk, and a clear-and-rebuild never shows the cleared state to the others.

Reliability: that first pass only decides who is suspect. Every generator that changed or deleted a file, failed, or did
something the sandbox cannot model reruns alone, without the sandbox, in a fresh copy that is put back after each run (up to
RERUN_COPIES of them side by side, each with its own copy); only this plain rerun reports errors. A last comparison of the first copy catches anything done behind the
sandbox's back: if the suspects do not explain it, every generator is rerun plainly.

Setup: generators read Create's jar, the Minecraft client jar and TaCZ's default pack, so when one is missing the check stops at
once with gen-setup instead of running for minutes and reporting a hundred failures.

Errors:
  gen-setup   a file the generators read is not on this machine yet; the message says which command makes it
  gen-drift   a generator rewrites or deletes a file: the file was hand-edited (never do that), the generator is out of date
              (extend the script so a rerun keeps the file), or it clears a directory another generator also writes
  gen-fail    a generator exits non-zero (its own rule checks, such as the yield cap and the gates, exit 1 on a violation)
  gen-new     a generator creates a file that is not in the working tree (run it and commit, or the file is stale output)

--script limits the run to generators whose path contains the substring; --shard I/N runs every N-th generator, starting at the
I-th, so that N runs with I = 1..N cover each one exactly once (CI runs the halves on two runners); --jobs 1 runs one at a time; --keep leaves the copy
(path printed). Every run also saves which files each generator writes to build/generated_files.json: tools/which_gen.py answers
from it. CHECK_GENERATED_TIMING=1 prints where the time goes and which generators were rerun.
"""

import concurrent.futures
import ctypes
import json
import os
import re
import shutil
import subprocess
import sys
import tempfile
import time
from pathlib import Path

from _check_common import ROOT, TOOLS, cli

sys.path.append(str(TOOLS / "_gen_sandbox"))
from png_same import same_picture

NAME = "check_generated"
PREFIXES = ("gen-",)  # finding ids this check emits (stale-allowlist detection)
COPY = ["tools", "guide", "gradle.properties", "src/main/resources", "src/main/java"]
SANDBOX = TOOLS / "_gen_sandbox"
# {script: {"wrote": [files]}} of the last run, for tools/which_gen.py. A script that wrote nothing compares first and leaves an equal
# file alone: {"read": [files]}, its own output and whatever else it reads.
FILE_MAP = ROOT / "build" / "generated_files.json"
SECONDS = ROOT / "build" / "check_generated_seconds.json"  # {script: seconds} of the last run: only used to start the slow ones first
TIMEOUT = 300
RERUN_COPIES = 6


# ---- the throwaway copy ---------------------------------------------------------------------------------------------

def _clonefile(src, dst):
    """Clone a file or a whole directory tree with one macOS system call (about 2 s for the repo; `cp -cR` takes 10+ s)."""
    if sys.platform != "darwin":
        return False
    try:
        return ctypes.CDLL(None, use_errno=True).clonefile(os.fsencode(src), os.fsencode(dst), 0) == 0
    except (OSError, AttributeError):
        return False


def _cp(src, dst):
    """Copy a directory with GNU cp, about twice as fast as shutil.copytree for the 50k small files; False = use the slow way."""
    if sys.platform != "linux" or not src.is_dir() or src.parts[-2] != "main":  # tools/ holds __pycache__, which must stay behind
        return False
    try:
        return subprocess.run(["cp", "-a", "--reflink=auto", "-T", str(src), str(dst)], capture_output=True).returncode == 0
    except OSError:
        return False


def make_copy(source=None):
    """A new throwaway copy of COPY (from the working tree, or from another copy); returns its path."""
    work = Path(os.path.realpath(tempfile.mkdtemp(prefix="cemr_generated_")))
    for sub in COPY:
        src, dst = (source or ROOT) / sub, work / sub
        dst.parent.mkdir(parents=True, exist_ok=True)
        if _clonefile(src, dst) or _cp(src, dst):
            continue
        if src.is_dir():
            shutil.copytree(src, dst, dirs_exist_ok=True, ignore=shutil.ignore_patterns("__pycache__"))
        else:
            shutil.copy2(src, dst)
    run_dir = ROOT / "run"
    if not run_dir.exists():  # a git worktree: the git-ignored run/ (TaCZ default pack) lives in the main checkout
        try:
            common = subprocess.run(["git", "rev-parse", "--path-format=absolute", "--git-common-dir"], cwd=ROOT,
                                    capture_output=True, text=True, timeout=20).stdout.strip()
            run_dir = Path(common).parent / "run" if common else run_dir
        except (OSError, subprocess.SubprocessError):
            pass
    if run_dir.exists():
        os.symlink(run_dir, work / "run")
    return work


def drop_copy(work):
    """Delete a copy without waiting for it (removing 50k files takes several seconds)."""
    try:
        subprocess.Popen(["rm", "-rf", str(work)], stdout=subprocess.DEVNULL, stderr=subprocess.DEVNULL, start_new_session=True)
    except OSError:
        shutil.rmtree(work, ignore_errors=True)


def snapshot(base):
    """{relative path: (mtime_ns, inode, size)} of every file under the COPY entries of `base`."""
    out, cut = {}, len(str(base)) + 1
    for sub in COPY:
        stack = [str(base / sub)]
        if os.path.isfile(stack[0]):
            st = os.stat(stack.pop())
            out[sub] = (st.st_mtime_ns, st.st_ino, st.st_size)
        while stack:
            with os.scandir(stack.pop()) as it:
                for e in it:
                    if e.is_dir(follow_symlinks=False):
                        if e.name != "__pycache__":
                            stack.append(e.path)
                    else:
                        st = e.stat(follow_symlinks=False)
                        out[e.path[cut:]] = (st.st_mtime_ns, st.st_ino, st.st_size)
    return out


def differences(work, original, before):
    """(changed, created, deleted, new snapshot) of `work` against `original`; reads only files whose stat moved since `before`."""
    after = snapshot(work)
    changed, created = [], []
    for k, st in after.items():
        if before.get(k) == st:
            continue
        if not (original / k).is_file():
            created.append(k)
        else:
            new, old = (work / k).read_bytes(), (original / k).read_bytes()
            if new != old and not (k.endswith(".png") and same_picture(old, new)):
                changed.append(k)
    return sorted(changed), sorted(created), sorted(k for k in before if k not in after), after


# ---- running generators ---------------------------------------------------------------------------------------------

def run_script(script, work, sandbox_out=None):
    """Run one generator in `work`; returns (return code, last line of its output, seconds)."""
    env = dict(os.environ, PYTHONDONTWRITEBYTECODE="1")
    if sandbox_out:
        env.update(GEN_SANDBOX_ROOT=str(work), GEN_SANDBOX_OUT=str(sandbox_out),
                   PYTHONPATH=os.pathsep.join([str(SANDBOX)] + ([env["PYTHONPATH"]] if env.get("PYTHONPATH") else [])))
    started = time.time()
    try:
        proc = subprocess.run([sys.executable, script], cwd=work, capture_output=True, text=True, timeout=TIMEOUT, env=env)
        rc, tail = proc.returncode, ((proc.stderr.strip() or proc.stdout.strip()).splitlines() or [""])[-1]
    except subprocess.TimeoutExpired:
        rc, tail = "timeout", "exceeded %d s" % TIMEOUT
    return rc, tail, time.time() - started


def first_pass(plan, work, jobs, seconds):
    """Run all of `plan` side by side in the sandbox; returns ({script: why it is suspect}, {script: seconds}, paths touched, {script: its FILE_MAP entry})."""
    records = Path(tempfile.mkdtemp(prefix="cemr_records_"))
    suspects, took, touched, wrote = {}, {}, set(), {}

    def one(j):
        out = records / str(j)
        out.mkdir()
        rc, tail, secs = run_script(plan[j], work, out)
        entries = [json.loads(p.read_text()) for p in out.iterdir()]
        paths = {kind: sorted({x for e in entries for x in e[kind]}) for kind in ("wrote", "read", "changed", "deleted", "unsure")}
        files, read = paths.pop("wrote"), [f for f in paths.pop("read") if f.startswith("src/main/")]
        wrote[plan[j]] = {"wrote": files} if files else {"read": read}
        why = ["%s %s" % (kind, v[0]) for kind, v in paths.items() if v]
        if rc != 0:
            why.append("exit %s: %s" % (rc, tail[:200]))
        elif not entries:
            why.append("left no sandbox record")
        return plan[j], why, secs, paths["changed"] + paths["deleted"] + paths["unsure"]

    # Slowest first, so no long generator is left over at the end; unknown ones count as slow.
    order = sorted(range(len(plan)), key=lambda j: (-seconds.get(plan[j], 5.0), j))
    try:
        with concurrent.futures.ThreadPoolExecutor(jobs) as pool:
            for script, why, secs, paths in pool.map(one, order):
                took[script] = secs
                touched.update(paths)
                if why:
                    suspects[script] = "; ".join(why)
    finally:
        shutil.rmtree(records, ignore_errors=True)
    return suspects, took, touched, wrote


def plain_rerun(scripts, jobs, original, copies):
    """Rerun `scripts` unsandboxed, spread over private copies (added to `copies`); returns (findings in script order, paths they touched)."""
    n = max(1, min(jobs, RERUN_COPIES, len(scripts) // 3))
    works = [make_copy(original) for _ in range(n)]
    copies += works
    queue, findings, touched = list(enumerate(scripts)), {}, set()

    def worker(work):
        before = snapshot(work)
        while True:
            try:
                i, script = queue.pop(0)
            except IndexError:
                return
            findings[i], paths, before = rerun_one(script, work, original, before)
            touched.update(paths)

    with concurrent.futures.ThreadPoolExecutor(n) as pool:
        list(pool.map(worker, works))
    return [f for i in sorted(findings) for f in findings[i]], touched


def rerun_one(script, work, original, before):
    """Run one script in `work` (a tree equal to `original`), then put the copy back; returns ([(id, message, file, key)], touched paths, snapshot)."""
    findings = []
    rc, tail, _ = run_script(script, work)
    if rc != 0:
        findings.append(("gen-fail", "%s exited %s: %s" % (script, rc, tail[:300]), script, script))
    changed, created, deleted, after = differences(work, original, before)
    rows = ([("gen-drift", "%s rewrites %s (hand-edited, or the generator is stale)" % (script, k), k) for k in changed]
            + [("gen-new", "%s creates %s (run it and commit, or the generator is stale)" % (script, k), k) for k in created]
            + [("gen-drift", "%s deletes %s (stale file, or another generator's output)" % (script, k), k) for k in deleted])
    rows = [r for r in rows if not r[2].startswith("tools/")]
    findings += [r + (script,) for r in rows[:6]]
    if len(rows) > 6:
        findings.append(("gen-drift", "%s changes %d more files" % (script, len(rows) - 6), script, script))
    for k in created:
        (work / k).unlink()
    for k in changed + deleted:
        (work / k).parent.mkdir(parents=True, exist_ok=True)
        shutil.copy2(original / k, work / k)
    return findings, changed + created + deleted, (snapshot(work) if changed or created or deleted else after)


# ---- the check ------------------------------------------------------------------------------------------------------

def check(plan, jobs, seconds, keep=False, timing=False):
    """Run the generators of `plan`; returns (findings, {script: seconds}, number of plain reruns, {script: its FILE_MAP entry})."""
    clock = [time.time()]

    def lap(what):
        if timing:
            print("timing: %-13s %5.1fs" % (what, time.time() - clock[0]))
        clock[0] = time.time()

    original = make_copy()  # untouched, to compare with (so you may edit the working tree meanwhile)
    work = make_copy(original)
    copies = [original, work]
    try:
        before = snapshot(work)
        lap("copies")
        suspects, took, touched, wrote = first_pass(plan, work, jobs, seconds)
        lap("generators")
        changed, created, deleted, _ = differences(work, original, before)
        hidden = {k for k in changed + created + deleted if not k.startswith("tools/")} - touched
        lap("comparison")
        rerun, findings = [s for s in plan if s in suspects], []
        if rerun:
            if timing:
                print("\n".join("timing: rerun %s (%s)" % (s, suspects[s][:200]) for s in rerun))
            findings, paths = plain_rerun(rerun, jobs, original, copies)
            hidden -= paths
        if hidden:  # done behind the sandbox's back, and no suspect does it: find out who
            print("note: %s changed outside the sandbox: rerunning every generator without it" % min(hidden))
            rest = [s for s in plan if s not in suspects]
            findings += plain_rerun(rest, jobs, original, copies)[0]
            rerun += rest
        lap("plain reruns")
        return findings, took, len(rerun), wrote
    finally:
        for c in copies:
            if keep:
                print("copy kept at", c)
            else:
                drop_copy(c)


def shard_of(plan, spec):
    """Part I of N ("I/N") of `plan`: every N-th script from the I-th. A bad spec raises, so that no run silently checks nothing."""
    m = re.fullmatch(r"(\d+)/(\d+)", spec)
    if not m or not 1 <= int(m.group(1)) <= int(m.group(2)):
        raise SystemExit("--shard wants I/N with 1 <= I <= N, not %r" % spec)
    return plan[int(m.group(1)) - 1::int(m.group(2))]


def missing_setup():
    """[(what, command that makes it)] of the files outside the repo's tracked tree that generators read and this machine lacks."""
    caches = Path.home() / ".gradle/caches"
    version = re.search(r"(?m)^create_version *= *(\S+)", (ROOT / "gradle.properties").read_text()).group(1)
    compile_java = "python3 tools/build_quiet.py compileJava"
    needed = [
        ("Create's jar", compile_java, list((caches / "modules-2/files-2.1/com.simibubi.create/create-1.21.1" / version).glob("*/*%s.jar" % version))),
        ("the Minecraft client jar", compile_java, list((caches / "neoformruntime/artifacts").glob("minecraft_1.21.1_client.jar"))),
        ("TaCZ's default pack (run/tacz)", "python3 tools/check_boot.py", list((ROOT / "run/tacz").glob("*/assets/tacz/display/ammo"))),
    ]
    return [(what, command) for what, command, hits in needed if not hits]


def save_file_map(wrote, scripts):
    """Keep which files each generator wrote; a run with --script updates only its own entries."""
    try:
        known = json.loads(FILE_MAP.read_text())
    except (OSError, ValueError):
        known = {}
    FILE_MAP.write_text(json.dumps({s: files for s, files in {**known, **wrote}.items() if s in scripts}))


def run(ctx):
    missing = missing_setup()
    for what, command in missing:
        ctx.error("gen-setup", "%s is missing, no generator was run: first run `%s`" % (what, command))
    if missing:
        return
    manifest = json.loads((TOOLS / "generators.json").read_text())
    argv = sys.argv[1:]
    only_script = argv[argv.index("--script") + 1] if "--script" in argv else None
    jobs = int(argv[argv.index("--jobs") + 1]) if "--jobs" in argv else (os.cpu_count() or 4)
    scripts = sorted(p.relative_to(ROOT).as_posix() for p in TOOLS.glob("**/gen_*.py"))
    for s in manifest["first"] + manifest["last"]:
        if s not in scripts:
            ctx.error("gen-fail", "tools/generators.json names %s, which does not exist" % s)
    plan = [s for s in scripts if s not in manifest.get("skip", {}) and (not only_script or only_script in s)]
    if "--shard" in argv:
        plan = shard_of(plan, argv[argv.index("--shard") + 1])
    try:
        seconds = json.loads(SECONDS.read_text())
    except (OSError, ValueError):
        seconds = {}
    findings, took, reruns, wrote = check(plan, jobs, seconds, "--keep" in argv, bool(os.environ.get("CHECK_GENERATED_TIMING")))
    for kind, msg, file, key in findings:
        ctx.error(kind, msg, file=ROOT / file, key=key)
    SECONDS.parent.mkdir(parents=True, exist_ok=True)
    save_file_map(wrote, scripts)
    SECONDS.write_text(json.dumps({**seconds, **{s: round(t, 2) for s, t in took.items()}}))
    print("%d generator(s) run, %d job(s), %d rerun alone" % (len(plan), jobs, reruns))


if __name__ == "__main__":
    sys.exit(cli(NAME, run))

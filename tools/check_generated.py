#!/usr/bin/env python3
"""Reruns every generator (tools/**/gen_*.py) in a throwaway copy of the repo and fails on any difference.

Usage (repo root, standard library only):  python3 tools/check_generated.py [--script <substr>] [--keep] [--only s] [--no-warn]

guide/generated-files.md promises that a generator run leaves `git status` clean. This checks it without touching your
working tree: it copies tools/, guide/, gradle.properties and src/main/{resources,java} (APFS clones, instant on macOS),
runs the generators in the order of tools/generators.json (~45 s for all 167), and compares file hashes.

Errors:
  gen-drift   a generator rewrites a file: the file was hand-edited (never do that) or the generator is out of date
              (extend the script so a rerun keeps the file)
  gen-fail    a generator exits non-zero (its own rule checks, such as the yield cap and the gates, exit 1 on a violation)
  gen-new     a generator creates a file that is not in the working tree (run it and commit, or the file is stale output)

--script limits the run to generators whose path contains the substring; --keep leaves the copy (path printed).
"""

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


def clone(src, dst):
    dst.parent.mkdir(parents=True, exist_ok=True)
    if sys.platform == "darwin" and subprocess.run(["cp", "-cR", str(src), str(dst)], capture_output=True).returncode == 0:
        return
    if src.is_dir():
        shutil.copytree(src, dst, ignore=shutil.ignore_patterns("__pycache__"))
    else:
        shutil.copy2(src, dst)


def hash_tree(base):
    out = {}
    for sub in COPY:
        p = base / sub
        files = [p] if p.is_file() else [f for f in p.rglob("*") if f.is_file()]
        for f in files:
            if "__pycache__" in f.parts:
                continue
            out[f.relative_to(base).as_posix()] = hashlib.md5(f.read_bytes()).hexdigest()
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


def run(ctx):
    manifest = json.loads((TOOLS / "generators.json").read_text())
    argv = sys.argv[1:]
    only_script = argv[argv.index("--script") + 1] if "--script" in argv else None
    scripts = sorted(p.relative_to(ROOT).as_posix() for p in TOOLS.glob("**/gen_*.py"))
    ordered = [s for s in manifest["first"] if s in scripts]
    last = [s for s in manifest["last"] if s in scripts]
    middle = [s for s in scripts if s not in ordered and s not in last]
    plan = [s for s in ordered + middle + last if s not in manifest.get("skip", {})]
    if only_script:
        plan = [s for s in plan if only_script in s]
    for s in manifest["first"] + manifest["last"]:
        if s not in scripts:
            ctx.error("gen-fail", "tools/generators.json names %s, which does not exist" % s)

    work = Path(tempfile.mkdtemp(prefix="cemr_generated_"))
    try:
        for sub in COPY:
            clone(ROOT / sub, work / sub)
        if (ROOT / "run").exists() and not (work / "run").exists():
            os.symlink(ROOT / "run", work / "run")
        # Compare against the working tree itself (not the clone, which is identical by construction).
        baseline = hash_tree(work)
        seen = dict(baseline)
        env = dict(os.environ, PYTHONDONTWRITEBYTECODE="1")
        for script in plan:
            started = time.time_ns() - 50_000_000
            try:
                proc = subprocess.run([sys.executable, script], cwd=work, capture_output=True, text=True, timeout=300, env=env)
                rc, tail = proc.returncode, (proc.stderr or proc.stdout).strip().splitlines()[-1:] or [""]
            except subprocess.TimeoutExpired:
                rc, tail = "timeout", ["exceeded 300 s"]
            if rc != 0:
                ctx.error("gen-fail", "%s exited %s: %s" % (script, rc, tail[0][:300]), file=ROOT / script, key=script)
            now = dict(seen)
            for k in modified_since(work, started):
                f = work / k
                now[k] = hashlib.md5(f.read_bytes()).hexdigest() if f.exists() else None
            changed = sorted(k for k in now if now.get(k) != seen.get(k) and not k.startswith("tools/"))
            for k in changed[:6]:
                kind = "gen-new" if k not in baseline else "gen-drift"
                what = "creates" if k not in baseline else "rewrites"
                ctx.error(kind, "%s %s %s (hand-edited, or the generator is stale)" % (script, what, k), file=ROOT / k, key=script)
            if len(changed) > 6:
                ctx.error("gen-drift", "%s changes %d more files" % (script, len(changed) - 6), file=ROOT / script, key=script)
            seen = now
        for k in sorted(set(baseline) - {k for k in baseline if (work / k).exists()}):
            if not k.startswith("tools/"):
                ctx.error("gen-drift", "a generator deletes %s" % k, file=ROOT / k)
    finally:
        if "--keep" in argv:
            print("copy kept at", work)
        else:
            shutil.rmtree(work, ignore_errors=True)
    print("%d generator(s) run" % len(plan))


if __name__ == "__main__":
    sys.exit(cli(NAME, run))

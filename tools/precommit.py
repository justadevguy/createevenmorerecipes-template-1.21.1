#!/usr/bin/env python3
"""One-call pre-commit / pre-finish snapshot: git state, version, main checkout and (optionally) the checks. Standard library only.

Usage (repo root):
    python3 tools/precommit.py [--check] [--fast] [--boot] [--sable]

Always prints, each under its own `== heading ==`:
  branch    current branch and the worktrees
  status    `git status --short` (first 30 lines, with a count) and `git diff --stat` (unstaged and staged, last 5 lines each)
  version   mod_version from gradle.properties
  main      the main checkout's `git status --short` (uncommitted changes there that are not yours: do not merge into it)

    --check   also run `check_all.py --no-warn` (last 40 lines); with --fast: `--fast --changed --no-warn` (about 10 s)
    --boot    also run `check_boot.py` (last 15 lines; ~45 s, longer the first time); --sable adds the Sable run
    --check --boot together run side by side when that is safe (see `can_overlap`), else the game run goes first; --serial
              always runs them one after the other
Replaces the separate `git status`, `git diff --stat`, `git branch`, `grep mod_version` and check calls before a commit
(CLAUDE.md "Batch calls"). Exit 1 if a requested check failed.
"""
import os
import re
import subprocess
import sys
import time
from concurrent.futures import ThreadPoolExecutor
from pathlib import Path

ROOT = Path(__file__).resolve().parent.parent
PY = sys.executable


def sh(*cmd, cwd=ROOT):
    r = subprocess.run(list(cmd), cwd=cwd, capture_output=True, text=True, errors="replace")
    return r.returncode, (r.stdout + r.stderr).rstrip("\n")


def head(text, n):
    lines = text.split("\n") if text else []
    if len(lines) > n:
        return "\n".join(lines[:n] + ["[... %d more]" % (len(lines) - n)])
    return "\n".join(lines)


def tail(text, n):
    lines = text.split("\n") if text else []
    return "\n".join(lines[-n:])


def can_overlap():
    """May check_all and the game run at the same time? Not before a first game run: that one writes TaCZ's default pack to run/tacz
    (tools/tacz/gen_*.py read it) and marks it done with .export-state.json, and Gradle writes the Minecraft classes to
    build/moddev (check_mixins reads them). A TaCZ jar newer than the mark is an update: the game writes the pack again."""
    mark = ROOT / "run/tacz/.export-state.json"
    file_id = re.search(r"(?m)^tacz_file_id *= *(\S+)", (ROOT / "gradle.properties").read_text())
    if not mark.exists() or not file_id or not any((ROOT / "build/moddev/artifacts").glob("neoforge-*.jar")):
        return False
    home = Path(os.environ.get("GRADLE_USER_HOME") or Path.home() / ".gradle")
    jars = list((home / "caches/modules-2/files-2.1/curse.maven").glob("*/%s/*/*.jar" % file_id.group(1)))
    return bool(jars) and all(jar.stat().st_mtime < mark.stat().st_mtime for jar in jars)


def timed(*cmd):
    start = time.time()
    code, out = sh(*cmd)
    return code, out, time.time() - start


def section(title, body):
    print("== %s ==" % title)
    print(body if body.strip() else "(clean)")
    print()


def main(argv):
    if "-h" in argv or "--help" in argv:
        print(__doc__)
        return 0
    rc = 0
    verdicts = []
    section("branch", sh("git", "branch", "--show-current")[1] + "\n" + sh("git", "worktree", "list")[1])
    status = sh("git", "status", "--short")[1]
    n = len([l for l in status.split("\n") if l.strip()])
    stat = tail(sh("git", "diff", "--stat")[1], 5)
    staged = tail(sh("git", "diff", "--cached", "--stat")[1], 5)
    body = "%d changed path(s)\n%s" % (n, head(status, 30))
    if stat.strip():
        body += "\n-- unstaged:\n" + stat
    if staged.strip():
        body += "\n-- staged:\n" + staged
    section("status", body)
    ver = [l for l in (ROOT / "gradle.properties").read_text().split("\n") if l.startswith("mod_version")]
    section("version", "\n".join(ver))
    first = sh("git", "worktree", "list", "--porcelain")[1].split("\n")[0].replace("worktree ", "", 1)
    if first and Path(first) != ROOT:
        section("main checkout (%s)" % first, head(sh("git", "status", "--short", cwd=first)[1], 8))
    args = ["--fast", "--changed", "--no-warn"] if "--fast" in argv else ["--no-warn"]
    jobs = {}  # the game run first: when they cannot overlap it prepares what check_all reads
    if "--boot" in argv:
        jobs["boot"] = [PY, "tools/check_boot.py"] + (["--sable"] if "--sable" in argv else [])
    if "--check" in argv:
        jobs["check"] = [PY, "tools/check_all.py"] + args
    side_by_side = len(jobs) > 1 and "--serial" not in argv and can_overlap()
    with ThreadPoolExecutor(2 if side_by_side else 1) as pool:
        results = dict(zip(jobs, pool.map(lambda cmd: timed(*cmd), jobs.values())))
    if "check" in results:
        code, out, secs = results["check"]
        rc |= code
        section("check_all.py %s (exit %d, %.0fs%s)" % (" ".join(args), code, secs, ", next to the game run" if side_by_side else ""),
                tail(out, 40))
        verdicts.append(out.split("\n")[-1] if out.strip() else "CHECK_ALL: no output")
    if "boot" in results:
        code, out, secs = results["boot"]
        rc |= code
        section("check_boot.py (exit %d, %.0fs)" % (code, secs), tail(out, 15))
        verdicts.append("CHECK_BOOT: %s" % ("PASS" if code == 0 else "FAIL (exit %d)" % code))
    for v in verdicts:
        print(v)  # the last lines of the output, so a `| tail` keeps them
    return 1 if rc else 0


if __name__ == "__main__":
    sys.exit(main(sys.argv[1:]))

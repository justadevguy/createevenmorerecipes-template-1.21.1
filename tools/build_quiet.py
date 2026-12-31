#!/usr/bin/env python3
"""Run a Gradle task and print only what matters: `OK <task> (Ns)` or the compile errors (stdlib only).

Usage (repo root):
    python3 tools/build_quiet.py [task ...] [-- extra gradle args]      default task: compileJava
    python3 tools/build_quiet.py build
    python3 tools/build_quiet.py compileJava -- -Pwith_sable=true --offline

Failure output: each javac `error:` with its source line and caret (at most 25), or the first lines of Gradle's
"What went wrong" when there is no javac error (dependency, toml or resource problems). The full log is kept in
build/quiet-build.log; a long warning list is only counted. Exit code is Gradle's. Not for runClient/runServer (use
check_log.py on run/logs/latest.log for those) and not a replacement for `python3 tools/check_boot.py`.
"""

import re
import subprocess
import sys
import time
from pathlib import Path

ROOT = Path(__file__).resolve().parent.parent
LOG = ROOT / "build" / "quiet-build.log"
MAX_ERRORS = 25


def main(argv):
    extra = []
    if "--" in argv:
        i = argv.index("--")
        argv, extra = argv[:i], argv[i + 1:]
    tasks = [a for a in argv if not a.startswith("-")] or ["compileJava"]
    print("Building...", flush=True)
    start = time.time()
    proc = subprocess.run(["./gradlew", *tasks, "--console=plain", *extra], cwd=ROOT, capture_output=True, text=True)
    out = proc.stdout + proc.stderr
    LOG.parent.mkdir(exist_ok=True)
    LOG.write_text(out, encoding="utf-8")
    secs = time.time() - start
    lines = out.splitlines()
    warns = sum(1 for l in lines if re.search(r"\.java:\d+: warning:", l))
    if proc.returncode == 0:
        print("OK %s (%.0fs)%s" % (" ".join(tasks), secs, ", %d javac warning(s)" % warns if warns else ""))
        return 0

    blocks, i = [], 0
    while i < len(lines):
        if re.search(r"\.java:\d+: error:", lines[i]):
            j = i + 1
            while j < len(lines) and j < i + 4 and not re.search(r"\.java:\d+: (error|warning):|^> Task|^\d+ errors?$", lines[j]):
                j += 1
            blocks.append("\n".join(lines[i:j]))
            i = j
        else:
            i += 1
    seen, uniq = set(), []  # Gradle prints each error twice (compile output and the failure summary, indented)
    for b in blocks:
        key = "\n".join(l.strip() for l in b.splitlines())
        if key not in seen:
            seen.add(key)
            uniq.append(b)
    blocks = uniq
    print("FAILED %s (%.0fs)" % (" ".join(tasks), secs))
    if blocks:
        root = str(ROOT) + "/"
        for b in blocks[:MAX_ERRORS]:
            print(b.replace(root, ""))
        if len(blocks) > MAX_ERRORS:
            print("(+%d more errors)" % (len(blocks) - MAX_ERRORS))
    else:
        keep = []
        for k, l in enumerate(lines):
            if l.startswith("* What went wrong"):
                keep = lines[k:k + 8]
                break
        print("\n".join(keep) if keep else "\n".join(lines[-15:]))
    print("(full log: %s)" % LOG.relative_to(ROOT))
    return proc.returncode


if __name__ == "__main__":
    sys.exit(main(sys.argv[1:]))

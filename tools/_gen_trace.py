#!/usr/bin/env python3
"""Runs one generator script and records which files it reads and writes (used by check_generated.py).

Usage: python3 tools/_gen_trace.py <trace.json> <script> [args...]   (cwd = the repo copy the generator should work in)

The generator runs exactly as `python3 <script>` would (same __main__, same sys.path[0], same exit code). A Python audit
hook logs every open / listdir / scandir / glob / remove / rename / copy under the cwd, so check_generated.py can tell
which generators depend on each other's output and run the independent ones in parallel. The trace JSON holds
    reads   exact files (or directories that were listed) read
    writes  exact files written, removed or renamed over
    trees   directories removed recursively (everything below them counts as written)
    opaque  true when the script spawned another process (its I/O cannot be seen: treated as a barrier)
"""

import json
import os
import runpy
import sys

CWD = os.getcwd()
reads, writes, listed, trees = set(), set(), set(), set()
state = {"opaque": False}


def rel(p):
    if isinstance(p, bytes):
        p = os.fsdecode(p)
    if not isinstance(p, (str, os.PathLike)):
        return None
    p = os.path.abspath(os.fspath(p))
    if p == CWD:
        return ""
    if not p.startswith(CWD + os.sep):
        return None
    p = p[len(CWD) + 1:]
    return None if "__pycache__" in p else p


def hook(event, args):
    if event == "open":
        p = rel(args[0]) if args and not isinstance(args[0], int) else None
        if p is None:
            return
        mode, flags = args[1], args[2]
        if isinstance(mode, str):
            writing = any(c in mode for c in "wax+")
            reading = "r" in mode or "+" in mode
        else:
            writing = bool(flags & (os.O_WRONLY | os.O_RDWR | os.O_CREAT | os.O_TRUNC | os.O_APPEND))
            reading = not (flags & os.O_WRONLY)
        if writing:
            writes.add(p)
        if reading:
            reads.add(p)
    elif event in ("os.listdir", "os.scandir"):
        p = rel(args[0]) if args and args[0] is not None else ""
        if p is not None:
            listed.add(p)
    elif event == "glob.glob":
        base = args[2] if len(args) > 2 and args[2] else None
        pattern = os.fspath(args[0])
        root = os.path.join(base, pattern) if base else pattern
        head = root
        while any(c in os.path.basename(head) for c in "*?[") and head not in ("", os.sep):
            head = os.path.dirname(head)
        p = rel(head)
        if p is not None:
            listed.add(p)
    elif event in ("os.remove", "os.rmdir", "os.truncate", "os.mkdir", "os.makedirs"):
        p = rel(args[0])
        if p is not None and event != "os.mkdir":
            writes.add(p)
    elif event in ("os.rename", "shutil.move", "shutil.copyfile", "shutil.copymode", "shutil.copystat"):
        for a in args[:2]:
            p = rel(a) if not isinstance(a, int) else None
            if p is not None:
                writes.add(p)
        src = rel(args[0]) if not isinstance(args[0], int) else None
        if src is not None:
            reads.add(src)
    elif event == "shutil.rmtree":
        p = rel(args[0])
        if p is not None:
            writes.add(p)
            trees.add(p)
            listed.add(p)
    elif event == "shutil.copytree":
        for a in args[:2]:
            p = rel(a)
            if p is not None:
                writes.add(p) if a is args[1] else listed.add(p)
    elif event in ("subprocess.Popen", "os.system", "os.exec", "os.posix_spawn", "os.spawn", "os.fork"):
        state["opaque"] = True


def main(argv):
    trace_file, script, rest = argv[0], argv[1], argv[2:]
    sys.argv = [script] + rest
    sys.path[0] = os.path.dirname(os.path.abspath(script))
    sys.addaudithook(hook)
    code = 0
    try:
        runpy.run_path(script, run_name="__main__")
    except SystemExit as e:
        code = e.code if isinstance(e.code, int) else (0 if e.code is None else 1)
        if isinstance(e.code, str):
            print(e.code, file=sys.stderr)
    except BaseException:
        import traceback
        traceback.print_exc()
        code = 1
    sys.stdout.flush()
    with open(trace_file, "w") as f:
        json.dump({"reads": sorted(reads), "listed": sorted(listed), "writes": sorted(writes), "trees": sorted(trees),
                   "opaque": state["opaque"]}, f)
    return code


if __name__ == "__main__":
    sys.exit(main(sys.argv[1:]))

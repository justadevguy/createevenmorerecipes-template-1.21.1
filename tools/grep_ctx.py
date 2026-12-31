#!/usr/bin/env python3
"""Find a pattern AND read around it in one call (replaces `grep -n` followed by `sed -n A,Bp`). Standard library only.

Usage (repo root):
    python3 tools/grep_ctx.py REGEX PATH [PATH ...] [-C N] [-m N] [-i] [--glob '*.java'] [-w COLS] [--max-lines N]

PATH is a file or a directory (searched recursively; build/, run/, .git/, .gradle/, __pycache__ and big generated
files are skipped). For every file with a match it prints `== path (N matches) ==`, then each match with N lines of
context in grep's format (`123:` a matching line, `120-` a context line, `--` between separate windows; windows that
touch are merged).

    -C N          lines of context before and after each match (default 12)
    -A N / -B N   lines after / before only (override -C)
    -m N          stop after N matches in total (default 8; the rest are counted, not printed)
    -i            ignore case
    --glob G      only files whose name matches G (repeatable); default: java py json md toml properties gradle sh txt
    -w COLS       cut every printed line to COLS characters (default 200)
    --max-lines N cap on printed lines (default 220)
    --force       also read files over 1 MB (en_us.json, mineable/pickaxe.json ...: use lang_find.py / tag_find.py instead)

Use it when you would otherwise run `grep -n X file` and then `sed -n 100,140p file`: one call, no guessed line range.
For a long file you have no pattern for, `java_outline.py` / `py_outline.py` first, then Read a range. Exit 0 with a
match, 1 without.
"""
import fnmatch
import os
import re
import sys
from pathlib import Path

ROOT = Path(__file__).resolve().parent.parent
SKIP_DIRS = {".git", ".gradle", "build", "run", "__pycache__", "node_modules", ".idea", ".claude"}
EXTS = {".java", ".py", ".json", ".md", ".toml", ".properties", ".gradle", ".sh", ".txt", ".mcmeta", ".cfg"}
BIG = 1_000_000


def opt(argv, flag, default=None, cast=str):
    if flag in argv:
        i = argv.index(flag)
        v = cast(argv[i + 1])
        del argv[i:i + 2]
        return v
    return default


def opts(argv, flag):
    vals = []
    while flag in argv:
        i = argv.index(flag)
        vals.append(argv[i + 1])
        del argv[i:i + 2]
    return vals


def files_under(path, globs):
    p = Path(path)
    if not p.is_absolute():
        p = Path.cwd() / p
    if p.is_file():
        yield p
        return
    for dirpath, dirnames, filenames in os.walk(p):
        dirnames[:] = sorted(d for d in dirnames if d not in SKIP_DIRS)
        for name in sorted(filenames):
            if globs:
                if not any(fnmatch.fnmatch(name, g) for g in globs):
                    continue
            elif os.path.splitext(name)[1] not in EXTS:
                continue
            yield Path(dirpath) / name


def rel(p):
    try:
        return str(p.relative_to(Path.cwd()))
    except ValueError:
        return str(p)


def main(argv):
    if not argv or "-h" in argv or "--help" in argv:
        print(__doc__)
        return 0 if argv else 2
    argv = list(argv)
    ctx = opt(argv, "-C", 12, int)
    after = opt(argv, "-A", ctx, int)
    before = opt(argv, "-B", ctx, int)
    limit = opt(argv, "-m", 8, int)
    width = opt(argv, "-w", 200, int)
    cap = opt(argv, "--max-lines", 220, int)
    globs = opts(argv, "--glob")
    flags = re.I if "-i" in argv else 0
    force = "--force" in argv
    pos = [a for a in argv if a not in ("-i", "--force")]
    if len(pos) < 2:
        print(__doc__)
        return 2
    try:
        rx = re.compile(pos[0], flags)
    except re.error as e:
        print("bad regex: %s" % e)
        return 2

    shown = total = printed = 0
    skipped = []
    for path in pos[1:]:
        if not Path(path).exists():
            print("no such path: %s" % path)
            continue
        for f in files_under(path, globs):
            if f.stat().st_size > BIG and not force:
                skipped.append(rel(f))
                continue
            try:
                lines = f.read_text(encoding="utf-8", errors="replace").split("\n")
            except OSError:
                continue
            hits = [i for i, l in enumerate(lines) if rx.search(l)]
            if not hits:
                continue
            total += len(hits)
            if shown >= limit or printed >= cap:
                continue
            take = hits[:limit - shown]
            print("== %s (%d match%s) ==" % (rel(f), len(hits), "" if len(hits) == 1 else "es"))
            printed += 1
            last = -2
            hitset = set(hits)
            for h in take:
                lo, hi = max(0, h - before), min(len(lines) - 1, h + after)
                if lo <= last + 1:
                    lo = last + 1  # merge with the previous window
                elif last >= 0:
                    print("--")
                for i in range(lo, hi + 1):
                    if printed >= cap:
                        break
                    sep = ":" if i in hitset else "-"
                    print("%d%s%s" % (i + 1, sep, lines[i][:width]))
                    printed += 1
                last = max(last, hi)
            shown += len(take)
    if total == 0:
        print("no match for /%s/" % pos[0])
        return 1
    if total > shown:
        print("[%d more match(es) not shown: raise -m, narrow PATH or the regex]" % (total - shown))
    if printed >= cap:
        print("[output capped at %d lines: raise --max-lines or lower -C]" % cap)
    if skipped:
        print("[skipped %d file(s) over 1 MB: %s%s; --force reads them, but see lang_find.py / tag_find.py]"
              % (len(skipped), ", ".join(skipped[:3]), " ..." if len(skipped) > 3 else ""))
    return 0


if __name__ == "__main__":
    sys.exit(main(sys.argv[1:]))

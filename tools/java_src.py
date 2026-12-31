#!/usr/bin/env python3
"""Print our own Java source without the noise: no package/import lines, comments or blank lines (about 20% fewer tokens).

Usage (repo root, standard library only):
    python3 tools/java_src.py CLASS [CLASS ...] [-s REGEX] [-c] [-m KB]

CLASS is a path or a class name, as in tools/java_outline.py (which lists the members). Code lines are printed exactly as in the
file, so they can be copied into an Edit; each member gets a `// lines A-B` header.

    -s, --show REGEX  only the methods, fields and constants whose signature matches REGEX (case-insensitive)
    -c, --comments    keep the comments (read them before you change behaviour: they hold the reasons)
    -m KB             output limit for the whole call (default 12 KB, at most 20)

Examples:
    python3 tools/java_src.py RailSwitchBlock ExitSwitchBlock
    python3 tools/java_src.py Trolleys -s "launch|onEnter"
"""
import re
import sys

from java_outline import ROOT, resolve, scan


def code_lines(src, comments):
    """-> [(line number, text)] without imports, blank lines and (unless `comments`) lines that are only comment"""
    out, in_comment, in_text = [], False, False
    for n, line in enumerate(src.split("\n"), 1):
        s = line.strip()
        if in_text:
            out.append((n, line))
            in_text = line.count('"""') % 2 == 0
            continue
        if in_comment or s.startswith("/*"):
            end = s.find("*/", 0 if in_comment else 2)
            in_comment = end < 0
            rest = "" if in_comment else s[end + 2:].strip()
            if comments or rest:
                out.append((n, line))
            continue
        if not s or re.match(r"(package|import)\s", s) or (s.startswith("//") and not comments):
            continue
        out.append((n, line))
        in_text = line.count('"""') % 2 == 1
    return out


def main(argv):
    if not argv or "-h" in argv or "--help" in argv:
        print(__doc__)
        return 0 if argv else 2
    show, comments, limit, args, i = None, False, 12, [], 0
    while i < len(argv):
        a = argv[i]
        if a in ("-s", "--show"):
            show = re.compile(argv[i + 1], re.I); i += 2
        elif a == "-m":
            limit = min(20, int(argv[i + 1])); i += 2
        elif a in ("-c", "--comments"):
            comments = True; i += 1
        else:
            args.append(a); i += 1
    rc, left = 0, limit * 1000
    for a in args:
        paths = resolve(a)
        if len(paths) != 1:
            print("%s: %s" % (a, "no such Java file" if not paths else "%d files match, give a path:" % len(paths)))
            for p in paths[:15]:
                print("  " + p.relative_to(ROOT).as_posix())
            rc = 1
            continue
        src = paths[0].read_text(encoding="utf-8", errors="replace")
        lines = code_lines(src, comments)
        out = ["== %s (%d lines) ==" % (paths[0].name, src.count("\n") + 1)]
        if show:
            hits = [(x[2], x[3]) for x in scan(src) if x[0] != "type" and show.search(x[1])]
            if not hits:
                out.append("no member matches; list them with java_outline.py -f")
                rc = 1
            for first, last in hits:
                out.append("// lines %d-%d" % (first, last))
                out += [t for n, t in lines if first <= n <= last]
        else:
            out += [t for _, t in lines]
        for t in out:
            left -= len(t.encode()) + 1
            if left < 0:
                print("(cut at %d KB: pick members with -s REGEX, or -m KB up to 20)" % limit)
                return rc
            print(t)
    return rc


if __name__ == "__main__":
    sys.exit(main(sys.argv[1:]))

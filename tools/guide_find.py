#!/usr/bin/env python3
"""Find which guide section covers a term, without opening the 50-140 KB guides (stdlib only).

Usage (repo root):
    python3 tools/guide_find.py REGEX [REGEX ...] [-l] [-m N] [-C]

Searches CLAUDE.md and guide/**/*.md (case-insensitive; several regexes = any of them) and prints one line per SECTION that
contains a hit:   guide/systems/foo.md:120-180 (4.2 KB) "Section title" [3 hits]  first matching line
Sections are the same units as the Contents block (`##` / `###` headings and big top-level bullets). Then read just that
range (Read offset/limit) or print it with `python3 tools/guide_section.py foo "Section title"`.
    -l   list only the files and hit counts
    -m N max sections printed (default 15)
    -C   case-sensitive
"""

import re
import sys
from pathlib import Path

from gen_guide_toc import build  # (start, end, depth, title, size) per section

ROOT = Path(__file__).resolve().parent.parent
SKIP = {"guide/refrences.md"}


def docs():
    yield ROOT / "CLAUDE.md"
    for p in sorted((ROOT / "guide").rglob("*.md")):
        if "archive" not in p.parts and str(p.relative_to(ROOT)) not in SKIP:
            yield p


def main(argv):
    flags = {"-l", "-C"}
    list_only = "-l" in argv
    case = "-C" in argv
    mx = 15
    if "-m" in argv:
        i = argv.index("-m")
        mx = int(argv[i + 1])
        argv = argv[:i] + argv[i + 2:]
    pats = [a for a in argv if a not in flags and a not in ("-h", "--help")]
    if not pats or "-h" in argv or "--help" in argv:
        print(__doc__)
        return 0 if "-h" in argv or "--help" in argv else 2
    regs = [re.compile(p, 0 if case else re.I) for p in pats]

    rows, files = [], []
    for path in docs():
        lines = path.read_text(encoding="utf-8", errors="replace").split("\n")
        skip = set()  # the generated Contents block repeats every title: not a hit
        if "<!-- contents" in "\n".join(lines[:60]):
            a = next(i for i, l in enumerate(lines) if l.startswith("<!-- contents"))
            b = next((i for i, l in enumerate(lines) if l.startswith("<!-- /contents")), a)
            skip = set(range(a, b + 1))
        hits = [i for i, l in enumerate(lines) if i not in skip and any(r.search(l) for r in regs)]
        if not hits:
            continue
        rel = str(path.relative_to(ROOT))
        files.append((rel, len(hits)))
        secs = build(lines)
        for i0, i1, _d, title, size in secs:
            h = [i for i in hits if i0 <= i < i1]
            if h:
                rows.append((len(h), rel, i0 + 1, i1, size, title, lines[h[0]].strip()))
        pre = [i for i in hits if not secs or i < secs[0][0]]  # hits above the first section (title, TL;DR)
        if pre:
            rows.append((len(pre), rel, 1, (secs[0][0] if secs else len(lines)), 0, "(top: title / TL;DR)", lines[pre[0]].strip()))

    if list_only:
        for rel, n in files:
            print("%s  [%d hits]" % (rel, n))
        return 0 if files else 1
    rows.sort(key=lambda r: -r[0])
    for n, rel, a, b, size, title, line in rows[:mx]:
        print('%s:%d-%d (%.1f KB) "%s" [%d hit%s]  %s' % (rel, a, b, size / 1000, title, n, "" if n == 1 else "s", line[:100]))
    if len(rows) > mx:
        print("(+%d more sections: narrow the regex, or -m N)" % (len(rows) - mx))
    return 0 if rows else 1


if __name__ == "__main__":
    sys.exit(main(sys.argv[1:]))

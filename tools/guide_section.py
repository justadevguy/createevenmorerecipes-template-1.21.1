#!/usr/bin/env python3
"""Print one section of a guide (or list its sections) instead of Reading the whole 50-140 KB file (stdlib only).

Usage (repo root):
    python3 tools/guide_section.py GUIDE [TITLE] [--list] [--max-kb N]

GUIDE   a name (`fan`, `fluid-expansion`), a file name, or a path under guide/. Names are looked up in guide/systems/, then
        guide/, then every sub-folder of guide/ (the parts of a split guide).
TITLE   a case-insensitive substring of a section title (`##`/`###` heading or big top-level bullet, the same units as the
        Contents block). A `##` section includes its `###` children. Several matches are all printed.
--list  print every section with its line range and size (what the Contents block shows)
--max-kb  stop after N KB (default 24; 0 = no limit)
Without TITLE the file's title, TL;DR and Contents block are printed (its first lines), which is usually the right start.
"""

import sys
from pathlib import Path

from gen_guide_toc import build

ROOT = Path(__file__).resolve().parent.parent


def find(name):
    name = name[:-3] if name.endswith(".md") else name
    p = ROOT / name
    if p.with_suffix(".md").is_file():
        return p.with_suffix(".md")
    g = ROOT / "guide"
    for base in (g / "systems", g):
        if (base / (name + ".md")).is_file():
            return base / (name + ".md")
    hit = sorted(g.rglob(Path(name).name + ".md"))
    return hit[0] if hit else None


def main(argv):
    mx = 24
    if "--max-kb" in argv:
        i = argv.index("--max-kb")
        mx = int(argv[i + 1])
        argv = argv[:i] + argv[i + 2:]
    lst = "--list" in argv
    args = [a for a in argv if not a.startswith("--")]
    if not args or "--help" in argv or "-h" in argv:
        print(__doc__)
        return 0 if ("--help" in argv or "-h" in argv) else 2
    path = find(args[0])
    if path is None:
        print("no guide named %r" % args[0])
        return 1
    folder = path.with_suffix("")
    files = [path] + (sorted(folder.glob("*.md")) if folder.is_dir() else [])  # a split guide: hub + parts
    if len(args) == 1 and not lst:
        lines = path.read_text(encoding="utf-8").split("\n")
        top = build(lines)
        end = next((i for i, l in enumerate(lines) if l.startswith("<!-- /contents") or l.startswith("<!-- /parts")), 0) + 1
        end = max(end, next((i for i, l in enumerate(lines) if l.startswith("<!-- /contents")), 0) + 1)
        print("\n".join(lines[:max(end, 1)]))
        print("[%s: first %d lines of %d; sections with --list]" % (path.relative_to(ROOT), max(end, 1), len(lines)))
        return 0
    out = []  # (file, lines, a, b)
    want = args[1].lower() if len(args) > 1 else None
    for f in files:
        lines = f.read_text(encoding="utf-8").split("\n")
        for a, b, d, title, size in build(lines):
            if lst:
                print("%s%s: %s:%d-%d, %.1f KB" % ("  " * d, title, f.relative_to(ROOT / "guide"), a + 1, b, size / 1000))
                continue
            if want not in title.lower():
                continue
            if not lines[a].startswith("- "):  # a heading runs until the next heading of the same or higher level
                hd = len(lines[a]) - len(lines[a].lstrip("#"))
                b = next((i for i in range(a + 1, len(lines)) if lines[i].startswith("#") and len(lines[i]) - len(lines[i].lstrip("#")) <= hd), len(lines))
            out.append((f, lines, a, b))
    if lst:
        return 0
    if not out:
        print("no section of %s has %r in its title (try --list)" % (path.relative_to(ROOT), args[1]))
        return 1
    budget = mx * 1000 if mx else None
    for f, lines, a, b in out:
        text = "\n".join(lines[a:b])
        print("[%s:%d-%d]" % (f.relative_to(ROOT), a + 1, b))
        if budget is not None and len(text) > budget:
            print(text[:budget])
            print("[cut at %d KB; Read %s with offset=%d for the rest, or --max-kb 0]" % (mx, f.relative_to(ROOT), a + 1))
            return 0
        print(text)
        if budget is not None:
            budget -= len(text)
    return 0


if __name__ == "__main__":
    sys.exit(main(sys.argv[1:]))

#!/usr/bin/env python3
"""Search a data tag file (e.g. mineable/pickaxe.json, 27k tokens whole, never Read it) by regex; prints only the matching entries.

Usage (repo root, standard library only):
    python3 tools/tag_find.py TAG [PATTERN ...] [options]

TAG is a file path, or a name matched against the end of the path under src/main/resources/data/*/tags/
(`mineable/pickaxe`, `pickaxe`, `gated/ingots/steel`). Several matches: they are listed and nothing is searched.
PATTERN is a case-insensitive regex on the entry id (several = any of them). No pattern: prints only the entry count.
    -a, --all        print every entry (big tags: avoid)
    -m N             print at most N hits (default 40, 0 = all); the rest is only counted
    -c, --count      print only the number of hits
    --missing ID...  instead of searching, print which of these ids are NOT in the tag (exit 1 if any); a bare name gets
                     the `createevenmorerecipes:` prefix. Use it before adding entries.

Examples:
    python3 tools/tag_find.py pickaxe blast_furnace            entries mentioning blast_furnace
    python3 tools/tag_find.py mineable/pickaxe --missing carbon_steel_block vacuum_arc_remelter
To add entries use tools/tag_add.py.
"""

import argparse
import json
import re
import sys
from pathlib import Path

DATA = Path(__file__).resolve().parent.parent / "src/main/resources/data"
MOD = "createevenmorerecipes"


def resolve(name):
    """Path of the tag file `name` (a path, or a name matched against the end of the tags/ path)."""
    p = Path(name)
    if p.is_file():
        return p
    suffix = name[:-5] if name.endswith(".json") else name
    suffix = suffix.replace(":", "/").strip("/")
    hits = [f for f in DATA.glob("*/tags/**/*.json") if f.relative_to(DATA).with_suffix("").as_posix().endswith("/" + suffix)]
    if len(hits) == 1:
        return hits[0]
    if not hits:
        sys.exit(f"no tag file matches '{name}'")
    sys.exit("several tag files match '{}', pass the path:\n  ".format(name) + "\n  ".join(str(h) for h in hits))


def ids(data):
    return [v if isinstance(v, str) else v.get("id", "") for v in data.get("values", [])]


def main(argv):
    ap = argparse.ArgumentParser(add_help=False)
    ap.add_argument("tag", nargs="?")
    ap.add_argument("patterns", nargs="*")
    ap.add_argument("-a", "--all", action="store_true")
    ap.add_argument("-c", "--count", action="store_true")
    ap.add_argument("-m", type=int, default=40)
    ap.add_argument("--missing", nargs="+")
    ap.add_argument("-h", "--help", action="store_true")
    a = ap.parse_args(argv)
    if a.help or not a.tag:
        print(__doc__)
        return 0 if a.help else 2

    path = resolve(a.tag)
    entries = ids(json.loads(path.read_text(encoding="utf-8")))
    if a.missing:
        have = set(entries)
        miss = [i for i in (x if ":" in x else f"{MOD}:{x}" for x in a.missing) if i not in have]
        print("\n".join(miss) if miss else f"all {len(a.missing)} present")
        return 1 if miss else 0
    if a.all:
        hits = entries
    elif a.patterns:
        regs = [re.compile(p, re.I) for p in a.patterns]
        hits = [e for e in entries if any(r.search(e) for r in regs)]
    else:
        print(f"{path.relative_to(DATA.parent.parent.parent.parent)}: {len(entries)} entries")
        return 0
    if a.count:
        print(len(hits))
        return 0
    shown = hits if a.m == 0 else hits[:a.m]
    for e in shown:
        print(e)
    print(f"-- {len(hits)} of {len(entries)} entries" + (f" ({len(hits) - len(shown)} not shown)" if len(shown) < len(hits) else ""))
    return 0 if hits else 1


if __name__ == "__main__":
    sys.exit(main(sys.argv[1:]))

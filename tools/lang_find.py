#!/usr/bin/env python3
"""Search lang/en_us.json (1.7 MB, never Read it) by key or value; prints `key = value` lines, values clipped.

Usage (repo root, standard library only):
    python3 tools/lang_find.py PATTERN [PATTERN ...] [options]

PATTERN is a case-insensitive regex matched against the KEY (several patterns = any of them).
    -v, --values     also match the VALUE text
    -p, --prefix     PATTERN is a literal key prefix instead of a regex (e.g. block.createevenmorerecipes.heat_sink)
    -x, --exact      PATTERN is a whole key (prints nothing and exits 1 when a key is missing: a quick existence test)
    -k, --keys       print keys only
    -w N             clip values to N characters (default 110, 0 = no clipping)
    -m N             print at most N hits (default 40, 0 = all); the rest is only counted
    -c, --count      print only the number of hits
    --ponder         include the generated `createevenmorerecipes.ponder.*` keys (hidden by default, ~1,500 lines)

Examples:
    python3 tools/lang_find.py "transport.*tooltip"          keys of the transport tooltips
    python3 tools/lang_find.py -v "gunmetal" -k              every key whose key or text mentions gunmetal
    python3 tools/lang_find.py -x block.createevenmorerecipes.locked_vault
To add or change keys use tools/lang_add.py.
"""

import argparse
import json
import re
import sys
from pathlib import Path

LANG = Path(__file__).resolve().parent.parent / "src/main/resources/assets/createevenmorerecipes/lang/en_us.json"
PONDER = "createevenmorerecipes.ponder."


def main(argv):
    ap = argparse.ArgumentParser(add_help=False)
    ap.add_argument("patterns", nargs="*")
    ap.add_argument("-v", "--values", action="store_true")
    ap.add_argument("-p", "--prefix", action="store_true")
    ap.add_argument("-x", "--exact", action="store_true")
    ap.add_argument("-k", "--keys", action="store_true")
    ap.add_argument("-c", "--count", action="store_true")
    ap.add_argument("-w", type=int, default=110)
    ap.add_argument("-m", type=int, default=40)
    ap.add_argument("--ponder", action="store_true")
    ap.add_argument("-h", "--help", action="store_true")
    a = ap.parse_args(argv)
    if a.help or not a.patterns:
        print(__doc__)
        return 0 if a.help else 2

    data = json.loads(LANG.read_text(encoding="utf-8"))
    regs = [re.compile(p, re.I) for p in a.patterns] if not (a.prefix or a.exact) else []
    hits = []
    for k, v in data.items():
        if k.startswith(PONDER) and not a.ponder:
            continue
        if a.exact:
            ok = k in a.patterns
        elif a.prefix:
            ok = any(k.startswith(p) for p in a.patterns)
        else:
            ok = any(r.search(k) or (a.values and r.search(v)) for r in regs)
        if ok:
            hits.append((k, v))

    if a.count:
        print(len(hits))
        return 0 if hits else 1
    shown = hits if a.m == 0 else hits[:a.m]
    for k, v in shown:
        if a.keys:
            print(k)
        else:
            v = v.replace("\n", "\\n")
            if a.w and len(v) > a.w:
                v = v[:a.w] + "..."
            print("%s = %s" % (k, v))
    if len(hits) > len(shown):
        print("(+%d more: narrow the pattern, or -m 0)" % (len(hits) - len(shown)))
    return 0 if hits else 1


if __name__ == "__main__":
    sys.exit(main(sys.argv[1:]))

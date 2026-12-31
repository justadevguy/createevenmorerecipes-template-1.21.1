#!/usr/bin/env python3
"""Add or remove entries in a data tag file (e.g. mineable/pickaxe.json) without reading it (stdlib only).

Usage (repo root):
    python3 tools/tag_add.py TAG ID [ID ...]        add entries (duplicates skipped)
    python3 tools/tag_add.py TAG --rm ID [ID ...]   remove entries
    python3 tools/tag_add.py TAG -f ids.txt         add every id of a file (one per line; `-` = stdin)
Options:
    --dry-run   show what would change, write nothing

TAG as in tools/tag_find.py (a path, or `mineable/pickaxe`, `gated/ingots/steel`). A bare ID gets the `createevenmorerecipes:`
prefix; `#namespace:tag` entries and `minecraft:x` ids are kept as given. If the file's string entries are already sorted the
result is sorted again, otherwise new ids go at the end. Object entries ({"id", "required"}) are kept. The file is written
with 2-space indent and a final newline, so only your entries show in `git diff`.

Many tag entries are appended by tools/**/gen_*.py (`python3 tools/which_gen.py <tag file>`): if a generator owns the block,
add the id there instead, or the next run puts it back. Afterwards run `python3 tools/check_all.py --checks tags --no-warn`.
"""

import argparse
import json
import sys
from pathlib import Path

sys.path.insert(0, str(Path(__file__).resolve().parent))
from tag_find import MOD, resolve  # noqa: E402


def norm(x):
    return x if (":" in x or x.startswith("#")) else f"{MOD}:{x}"


def key(v):
    return v if isinstance(v, str) else v.get("id", "")


def main(argv):
    ap = argparse.ArgumentParser(add_help=False)
    ap.add_argument("tag", nargs="?")
    ap.add_argument("ids", nargs="*")
    ap.add_argument("--rm", action="store_true")
    ap.add_argument("-f", dest="file")
    ap.add_argument("--dry-run", action="store_true")
    ap.add_argument("-h", "--help", action="store_true")
    a = ap.parse_args(argv)
    if a.help or not a.tag or not (a.ids or a.file):
        print(__doc__)
        return 0 if a.help else 2

    wanted = list(a.ids)
    if a.file:
        text = sys.stdin.read() if a.file == "-" else Path(a.file).read_text(encoding="utf-8")
        wanted += [l.strip() for l in text.splitlines() if l.strip() and not l.startswith("//")]
    wanted = [norm(x) for x in wanted]

    path = resolve(a.tag)
    data = json.loads(path.read_text(encoding="utf-8"))
    values = data.setdefault("values", [])
    strings = [v for v in values if isinstance(v, str)]
    was_sorted = strings == sorted(strings)
    have = {key(v) for v in values}
    if a.rm:
        gone = [w for w in wanted if w in have]
        values[:] = [v for v in values if key(v) not in set(wanted)]
        report = (gone, [w for w in wanted if w not in have])
    else:
        new = []
        for w in wanted:
            if w not in have and w not in new:
                new.append(w)
        values.extend(new)
        if was_sorted and all(isinstance(v, str) for v in values):
            values.sort()
        report = (new, [w for w in wanted if w in have])
    verb = ("removed", "not present") if a.rm else ("added", "already there")
    print(f"{path.name}: {verb[0]} {len(report[0])}, {verb[1]} {len(report[1])}, now {len(values)} entries" + (" (dry run)" if a.dry_run else ""))
    for x in report[0]:
        print(f"  {verb[0]}: {x}")
    if not a.dry_run and report[0]:
        path.write_text(json.dumps(data, indent=2) + "\n", encoding="utf-8")
    return 0


if __name__ == "__main__":
    sys.exit(main(sys.argv[1:]))

"""Helpers shared by the Culinary generators (`tools/culinary/gen_culinary_*.py`): JSON writing, tag appending, the lang block."""

import json
import sys
from pathlib import Path

sys.path.insert(0, str(Path(__file__).resolve().parent.parent / "workshop"))
from workshop_common import ASSETS, MOD, ROOT  # noqa: E402,F401

DATA = ROOT / "src/main/resources/data"
MODID_DATA = DATA / MOD
LANG = ASSETS / "lang/en_us.json"
PONDER = "createevenmorerecipes.ponder."


def write_json(path, data):
    path.parent.mkdir(parents=True, exist_ok=True)
    path.write_text(json.dumps(data, indent=2, ensure_ascii=True) + "\n", encoding="utf-8")


def asset(path, data):
    write_json(ASSETS / path, data)


def mod(path):
    return "%s:%s" % (MOD, path)


def append_tag(path, entries):
    """Adds entries (never removes) to a tag file {"values": [...]}; creates the file when missing."""
    data = json.loads(path.read_text(encoding="utf-8")) if path.exists() else {"values": []}
    was_sorted = data["values"] == sorted(data["values"])
    for e in entries:
        if e not in data["values"]:
            data["values"].append(e)
    if was_sorted:  # other generators (gen_multiblocks) keep big tags sorted: stay in that order
        data["values"].sort()
    write_json(path, data)


def item_tag(name, entries):
    """Writes (replaces) one of our own item tags: this generator owns the whole file."""
    write_json(MODID_DATA / ("tags/item/%s.json" % name), {"values": list(entries)})


def write_lang(entries):
    """Sets keys in en_us.json: an existing key is replaced in place, new keys go as one block right before the generated
    Ponder block (the same rule as tools/lang_add.py)."""
    data = json.loads(LANG.read_text(encoding="utf-8"))
    added = {}
    for k, v in entries.items():
        if k in data:
            data[k] = v
        else:
            added[k] = v
    if added:
        keys = list(data)
        ponder = [i for i, k in enumerate(keys) if k.startswith(PONDER)]
        at = ponder[0] if ponder else len(keys)
        data = {**{k: data[k] for k in keys[:at]}, **added, **{k: data[k] for k in keys[at:]}}
    write_json(LANG, data)

#!/usr/bin/env python3
"""Generates the Irrigation Sprinkler (FR9) assets.

Usage (from the repo root): python3 tools/frontier/gen_sprinkler.py

Models (models/block/irrigation_sprinkler/): block.json is the static body drawn by the game (a Create copper casing
base and a copper tank), head.json the partial that spins with the shaft below (a neck, two crossed arms and a nozzle
cap on each of the four tips), item.json both together. Only Create's and vanilla's own textures are used. Also writes
the blockstate, the item model and the loot table.
"""

import json
import sys
from pathlib import Path

sys.path.insert(0, str(Path(__file__).resolve().parent.parent / "workshop"))
from workshop_common import ASSETS, MOD, ROOT, box, write_model

BLOCK = "irrigation_sprinkler"
DATA = ROOT / "src/main/resources/data/createevenmorerecipes"
TEXTURES = {
    "casing": "create:block/copper_casing",
    "tank": "minecraft:block/copper_block",
    "pipe": "minecraft:block/cut_copper",
    "nozzle": "minecraft:block/exposed_copper",
    "particle": "create:block/copper_casing",
}


def body():
    return [
        # Casing base, with a lip.
        box([1, 0, 1], [15, 3, 15], "#casing", name="base"),
        box([2, 3, 2], [14, 6, 14], "#casing", name="casing"),
        # The tank body on top of it, with a collar where the head turns.
        box([4, 6, 4], [12, 11, 12], "#tank", name="tank"),
        box([5, 11, 5], [11, 12, 11], "#pipe", name="collar"),
    ]


def head():
    return [
        # Neck, then two crossed arms and a nozzle cap on every tip.
        box([7, 12, 7], [9, 14, 9], "#pipe", name="neck"),
        box([2, 13, 7], [14, 14.5, 9], "#pipe", name="arm_x"),
        box([7, 13.01, 2], [9, 14.51, 14], "#pipe", name="arm_z"),
        box([1, 12.5, 6.5], [3, 15, 9.5], "#nozzle", name="nozzle_w"),
        box([13, 12.5, 6.5], [15, 15, 9.5], "#nozzle", name="nozzle_e"),
        box([6.5, 12.5, 1], [9.5, 15, 3], "#nozzle", name="nozzle_n"),
        box([6.5, 12.5, 13], [9.5, 15, 15], "#nozzle", name="nozzle_s"),
    ]


def model(elements, keys):
    return {
        "parent": "minecraft:block/block",
        "textures": {k: TEXTURES[k] for k in keys} | {"particle": TEXTURES["particle"]},
        "elements": elements,
    }


def write_json(path, data):
    path.parent.mkdir(parents=True, exist_ok=True)
    path.write_text(json.dumps(data, indent=2) + "\n")


def main():
    body_keys = ("casing", "tank", "pipe")
    head_keys = ("pipe", "nozzle")
    write_model("block/%s/block" % BLOCK, model(body(), body_keys))
    write_model("block/%s/head" % BLOCK, model(head(), head_keys))
    write_model("block/%s/item" % BLOCK, model(body() + head(), body_keys + head_keys))
    write_json(ASSETS / "blockstates" / (BLOCK + ".json"),
               {"variants": {"": {"model": "%s:block/%s/block" % (MOD, BLOCK)}}})
    write_json(ASSETS / "models/item" / (BLOCK + ".json"), {"parent": "%s:block/%s/item" % (MOD, BLOCK)})
    write_json(DATA / "loot_table/blocks" / (BLOCK + ".json"), {
        "type": "minecraft:block",
        "pools": [{
            "rolls": 1.0,
            "bonus_rolls": 0.0,
            "entries": [{"type": "minecraft:item", "name": "%s:%s" % (MOD, BLOCK)}],
            "conditions": [{"condition": "minecraft:survives_explosion"}],
        }],
        "random_sequence": "%s:blocks/%s" % (MOD, BLOCK),
    })
    print("Wrote the Irrigation Sprinkler models, blockstate, item model and loot table.")


if __name__ == "__main__":
    main()

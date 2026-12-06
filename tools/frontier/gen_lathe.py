#!/usr/bin/env python3
"""Generates the Brass Lathe (FR15) assets: models, blockstate, item model and loot table.

Usage (from the repo root): python3 tools/frontier/gen_lathe.py

Models (models/block/brass_lathe/): block.json is the static frame drawn by the game (a brass-casing bed, a headstock
wall behind the chuck and a tool rest with a gouge on a post), chuck.json the partial that spins with the shaft below
(a hub, a brass chuck plate with four jaws and the wood blank held in them), item.json both together. Only Create's
and vanilla's own textures are used, so no textures are written.
"""

import json
import sys
from pathlib import Path

sys.path.insert(0, str(Path(__file__).resolve().parent.parent / "workshop"))
from workshop_common import ASSETS, MOD, ROOT, box, write_model

BASE = "brass_lathe"
DATA = ROOT / "src/main/resources/data/createevenmorerecipes"
TEXTURES = {
    "casing": "create:block/brass_casing",
    "brass": "create:block/brass_block",
    "axis": "create:block/axis",
    "axis_top": "create:block/axis_top",
    "wood": "minecraft:block/stripped_oak_log",
    "wood_top": "minecraft:block/stripped_oak_log_top",
    "handle": "minecraft:block/stripped_dark_oak_log",
    "particle": "create:block/brass_casing",
}


def frame():
    return [
        # The bed.
        box([0, 0, 0], [16, 6, 16], "#casing", name="bed"),
        # Headstock wall behind the chuck.
        box([0, 6, 0], [16, 13, 3], "#casing", name="headstock"),
        box([5, 13, 0], [11, 15, 3], "#brass", name="motor_cap"),
        # Tool rest: a post and a cross-bar parallel to the work, with a gouge lying on it.
        box([12.5, 6, 11], [14.5, 10, 13], "#brass", name="rest_post"),
        box([11.5, 10, 4.5], [15, 11.5, 14], "#brass", name="rest_bar"),
        box([12.5, 11.5, 5], [14, 12.5, 11], "#handle", name="gouge"),
    ]


def chuck():
    side = [6, 0, 10, 16]
    end = [6, 6, 10, 10]
    axis = {f: "#axis" for f in ("north", "east", "south", "west")} | {"up": "#axis_top", "down": "#axis_top"}
    wood = {f: "#wood" for f in ("north", "east", "south", "west")} | {"up": "#wood_top", "down": "#wood_top"}
    jaw = [[4.5, 6.8], [9.2, 11.5]]
    e = [
        # Spindle from the bed up into the chuck.
        box([6, 6, 6], [10, 9, 10], axis,
            uv={"north": side, "east": side, "south": side, "west": side, "up": end, "down": end}, name="spindle"),
        # Chuck plate.
        box([3.5, 9, 3.5], [12.5, 10.5, 12.5], "#brass", name="plate"),
    ]
    # Four jaws gripping the blank.
    for i, (x0, x1) in enumerate(jaw):
        for j, (z0, z1) in enumerate(jaw):
            e.append(box([x0 + 0.2, 10.5, z0 + 0.2], [x1 - 0.2, 12.5, z1 - 0.2], "#brass", name="jaw_%d%d" % (i, j)))
    # The blank: a stripped oak log.
    e.append(box([6, 10.5, 6], [10, 15.5, 10], wood,
                 uv={"north": [6, 0, 10, 5], "east": [6, 0, 10, 5], "south": [6, 0, 10, 5], "west": [6, 0, 10, 5],
                     "up": [6, 6, 10, 10], "down": [6, 6, 10, 10]}, name="blank"))
    return e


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
    frame_keys = ("casing", "brass", "handle")
    chuck_keys = ("brass", "axis", "axis_top", "wood", "wood_top")
    write_model("block/%s/block" % BASE, model(frame(), frame_keys))
    write_model("block/%s/chuck" % BASE, model(chuck(), chuck_keys))
    write_model("block/%s/item" % BASE, model(frame() + chuck(), tuple(dict.fromkeys(frame_keys + chuck_keys))))
    write_json(ASSETS / "blockstates" / (BASE + ".json"), {"variants": {"": {"model": "%s:block/%s/block" % (MOD, BASE)}}})
    write_json(ASSETS / "models/item" / (BASE + ".json"), {"parent": "%s:block/%s/item" % (MOD, BASE)})
    write_json(DATA / "loot_table/blocks" / (BASE + ".json"), {
        "type": "minecraft:block",
        "pools": [{
            "rolls": 1.0,
            "bonus_rolls": 0.0,
            "entries": [{"type": "minecraft:item", "name": "%s:%s" % (MOD, BASE)}],
            "conditions": [{"condition": "minecraft:survives_explosion"}],
        }],
        "random_sequence": "%s:blocks/%s" % (MOD, BASE),
    })
    print("Wrote the Brass Lathe models, blockstate, item model and loot table.")


if __name__ == "__main__":
    main()

#!/usr/bin/env python3
"""Generates the Andesite, Brass, Galvanized and Compressed Item Vacuum models (models only: Create's textures, plus this mod's
Galvanized Casing and Galvanized Sheet Block for the Galvanized tier).

Usage (from the repo root; standard library only): python3 tools/workshop/gen_vacuum.py

Models (models/block/<id>/): block.json is the static frame drawn by the game (casing plinth, four corner posts, a
top plate and a grille bar on each side, so the fan shows between the posts), fan.json the partial that spins with the
shaft (the shaft, a hub and four tilted blades), item.json both together. The Andesite vacuum has wooden blades and
Create's andesite casing, the Brass one brass blades and the brass casing, the Galvanized one galvanized sheet
blades and the Galvanized Casing, the Compressed one bronze sheet blades and the compressed machines' dark casing.
"""

import sys
from pathlib import Path

sys.path.insert(0, str(Path(__file__).resolve().parent))
from workshop_common import box, write_model

VARIANTS = {
    "andesite_item_vacuum": {
        "casing": "create:block/andesite_casing",
        "blade": "minecraft:block/stripped_spruce_log",
        "axis": "create:block/axis",
        "axis_top": "create:block/axis_top",
        "particle": "create:block/andesite_casing",
    },
    "brass_item_vacuum": {
        "casing": "create:block/brass_casing",
        "blade": "create:block/brass_block",
        "axis": "create:block/axis",
        "axis_top": "create:block/axis_top",
        "particle": "create:block/brass_casing",
    },
    "galvanized_item_vacuum": {
        "casing": "createevenmorerecipes:block/galvanized_casing",
        "blade": "createevenmorerecipes:block/galvanized_sheet_block",
        "axis": "create:block/axis",
        "axis_top": "create:block/axis_top",
        "particle": "createevenmorerecipes:block/galvanized_casing",
    },
    "compressed_item_vacuum": {
        "casing": "createevenmorerecipes:block/compressed_seed_oil_press/casing",
        "blade": "createevenmorerecipes:block/bronze_sheet_block",
        "axis": "create:block/axis",
        "axis_top": "create:block/axis_top",
        "particle": "createevenmorerecipes:block/compressed_seed_oil_press/casing",
    },
}


def frame():
    e = [box([0, 0, 0], [16, 3, 16], "#casing", name="plinth")]
    for i, (x, z) in enumerate([(0, 0), (13, 0), (0, 13), (13, 13)]):
        e.append(box([x, 3, z], [x + 3, 13, z + 3], "#casing", name="post%d" % i))
    e.append(box([0, 13, 0], [16, 16, 16], "#casing", name="top"))
    # A grille bar across each open side.
    e += [
        box([3, 7, 0.5], [13, 9, 1.5], "#casing", name="bar_n"),
        box([3, 7, 14.5], [13, 9, 15.5], "#casing", name="bar_s"),
        box([0.5, 7, 3], [1.5, 9, 13], "#casing", name="bar_w"),
        box([14.5, 7, 3], [15.5, 9, 13], "#casing", name="bar_e"),
    ]
    return e


def tilted(frm, to, axis, angle, origin, name):
    e = box(frm, to, "#blade", name=name)
    e["rotation"] = {"angle": angle, "axis": axis, "origin": origin}
    return e


def fan():
    side = [6, 0, 10, 16]
    end = [6, 6, 10, 10]
    shaft = box([6, 0, 6], [10, 13, 10], {f: "#axis" for f in ("north", "east", "south", "west")} | {"up": "#axis_top", "down": "#axis_top"},
                uv={"north": side, "east": side, "south": side, "west": side, "up": end, "down": end}, name="shaft")
    return [
        shaft,
        box([5, 6, 5], [11, 10, 11], "#blade", name="hub"),
        # Four blades, each twisted about its own length.
        tilted([10, 7.6, 6], [14, 8.4, 10], "x", 22.5, [12, 8, 8], "blade_e"),
        tilted([2, 7.6, 6], [6, 8.4, 10], "x", -22.5, [4, 8, 8], "blade_w"),
        tilted([6, 7.6, 2], [10, 8.4, 6], "z", 22.5, [8, 8, 4], "blade_n"),
        tilted([6, 7.6, 10], [10, 8.4, 14], "z", -22.5, [8, 8, 12], "blade_s"),
    ]


def model(elements, textures, keys):
    return {
        "parent": "minecraft:block/block",
        "textures": {k: textures[k] for k in keys} | {"particle": textures["particle"]},
        "elements": elements,
    }


def main():
    for block_id, textures in VARIANTS.items():
        frame_keys = ("casing",)
        fan_keys = ("blade", "axis", "axis_top")
        write_model("block/%s/block" % block_id, model(frame(), textures, frame_keys))
        write_model("block/%s/fan" % block_id, model(fan(), textures, fan_keys))
        write_model("block/%s/item" % block_id, model(frame() + fan(), textures, frame_keys + fan_keys))
    print("Wrote the Andesite, Brass, Galvanized and Compressed Item Vacuum models.")


if __name__ == "__main__":
    main()

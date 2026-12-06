#!/usr/bin/env python3
"""Generates the Jaw Crusher (FR2) and Compressed Jaw Crusher assets.

Usage (from the repo root): python3 tools/frontier/gen_jaw_crusher.py

Models (models/block/<id>/): block.json is the static frame drawn by the game (andesite plinth, four casing walls,
a toothed fixed jaw plate against the west wall and an open top ring), rotor.json the partial that spins with the
shaft (shaft, an eccentric cam that does the crushing and a cross-bar flywheel above it), item.json both together.
The Compressed models are children that swap textures to the ones written here (textures/block/compressed_jaw_crusher/:
Create's casing in the compressed machines' dark copper, the jaw, cam and flywheel in bronze). The base crusher uses
Create's and vanilla's own textures. Also writes the blockstates, item models and loot tables of both blocks.
"""

import json
import sys
from pathlib import Path

sys.path.insert(0, str(Path(__file__).resolve().parent.parent / "workshop"))
from workshop_common import (ASSETS, BRONZE, DARK_COPPER, MOD, ROOT, box, child_model, create_texture,
                             minecraft_texture, recolour, save_texture, write_model)

BASE = "jaw_crusher"
COMPRESSED = "compressed_jaw_crusher"
DATA = ROOT / "src/main/resources/data/createevenmorerecipes"
TEXTURES = {
    "casing": "create:block/andesite_casing",
    "frame": "create:block/andesite_casing",
    "jaw": "create:block/andesite_block",
    "cam": "minecraft:block/polished_andesite",
    "bar": "minecraft:block/stripped_spruce_log",
    "axis": "create:block/axis",
    "axis_top": "create:block/axis_top",
    "particle": "create:block/andesite_casing",
}
COMPRESSED_TEXTURES = {
    "casing": "%s:block/%s/casing" % (MOD, COMPRESSED),
    "frame": "%s:block/%s/casing" % (MOD, COMPRESSED),
    "jaw": "%s:block/%s/jaw" % (MOD, COMPRESSED),
    "cam": "%s:block/%s/cam" % (MOD, COMPRESSED),
    "bar": "minecraft:block/stripped_dark_oak_log",
    "particle": "%s:block/%s/casing" % (MOD, COMPRESSED),
}


def frame():
    e = [box([0, 0, 0], [16, 4, 16], "#casing", name="plinth")]
    # Chamber walls on the plinth.
    e += [
        box([0, 4, 0], [16, 12, 2], "#casing", name="wall_n"),
        box([0, 4, 14], [16, 12, 16], "#casing", name="wall_s"),
        box([0, 4, 2], [2, 12, 14], "#casing", name="wall_w"),
        box([14, 4, 2], [16, 12, 14], "#casing", name="wall_e"),
    ]
    # The fixed jaw: a toothed plate against the west wall.
    e += [
        box([2, 5, 3], [4, 11, 13], "#jaw", name="jaw_plate"),
        box([4, 6, 4], [5, 7.5, 12], "#jaw", name="tooth_1"),
        box([4, 8.5, 4], [5, 10, 12], "#jaw", name="tooth_2"),
    ]
    # Open top ring.
    e += [
        box([0, 12, 0], [16, 14, 3], "#frame", name="ring_n"),
        box([0, 12, 13], [16, 14, 16], "#frame", name="ring_s"),
        box([0, 12, 3], [3, 14, 13], "#frame", name="ring_w"),
        box([13, 12, 3], [16, 14, 13], "#frame", name="ring_e"),
    ]
    return e


def rotor():
    side = [6, 0, 10, 16]
    end = [6, 6, 10, 10]
    return [
        # Shaft from the plinth up through the flywheel.
        box([6, 4, 6], [10, 16, 10], {f: "#axis" for f in ("north", "east", "south", "west")} | {"up": "#axis_top", "down": "#axis_top"},
            uv={"north": side, "east": side, "south": side, "west": side, "up": end, "down": end}, name="shaft"),
        # The eccentric cam: the swinging jaw, offset from the shaft so it rocks toward the fixed plate.
        box([5, 5, 4], [12, 10, 12], "#cam", name="cam"),
        # Flywheel: a hub and two crossed bars.
        box([5, 11, 5], [11, 12.5, 11], "#bar", name="hub"),
        box([3, 11, 7], [13, 12.5, 9], "#bar", name="bar_x"),
        box([7, 11, 3], [9, 12.5, 13], "#bar", name="bar_z"),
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
    frame_keys = ("casing", "frame", "jaw")
    rotor_keys = ("axis", "axis_top", "cam", "bar")
    write_model("block/%s/block" % BASE, model(frame(), frame_keys))
    write_model("block/%s/rotor" % BASE, model(rotor(), rotor_keys))
    write_model("block/%s/item" % BASE, model(frame() + rotor(), frame_keys + rotor_keys))

    def swap(keys):
        return {k: COMPRESSED_TEXTURES[k] for k in keys if k in COMPRESSED_TEXTURES} | {"particle": COMPRESSED_TEXTURES["particle"]}

    for part, keys in (("block", frame_keys), ("rotor", rotor_keys), ("item", frame_keys + rotor_keys)):
        write_model("block/%s/%s" % (COMPRESSED, part), child_model("%s:block/%s/%s" % (MOD, BASE, part), swap(keys)))

    save_texture("block/%s/casing" % COMPRESSED, recolour(create_texture("block/andesite_casing"), DARK_COPPER))
    save_texture("block/%s/jaw" % COMPRESSED, recolour(create_texture("block/andesite_block"), BRONZE))
    save_texture("block/%s/cam" % COMPRESSED, recolour(minecraft_texture("block/polished_andesite"), BRONZE))

    for block in (BASE, COMPRESSED):
        write_json(ASSETS / "blockstates" / (block + ".json"),
                   {"variants": {"": {"model": "%s:block/%s/block" % (MOD, block)}}})
        write_json(ASSETS / "models/item" / (block + ".json"), {"parent": "%s:block/%s/item" % (MOD, block)})
        write_json(DATA / "loot_table/blocks" / (block + ".json"), {
            "type": "minecraft:block",
            "pools": [{
                "rolls": 1.0,
                "bonus_rolls": 0.0,
                "entries": [{"type": "minecraft:item", "name": "%s:%s" % (MOD, block)}],
                "conditions": [{"condition": "minecraft:survives_explosion"}],
            }],
            "random_sequence": "%s:blocks/%s" % (MOD, block),
        })
    print("Wrote the Jaw Crusher and Compressed Jaw Crusher models, textures, blockstates and loot tables.")


if __name__ == "__main__":
    main()

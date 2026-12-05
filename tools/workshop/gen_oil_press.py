#!/usr/bin/env python3
"""Generates the Seed Oil Press and Compressed Seed Oil Press models and the Compressed textures.

Usage (from the repo root): python3 tools/workshop/gen_oil_press.py

Models (models/block/<id>/): block.json is the static frame drawn by the game (andesite plinth, copper vat, corner
posts and a top beam), screw.json the partial that spins with the shaft (screw, press plate in the vat and the
capstan bars), item.json both together. The Compressed models are children that swap textures to the ones written
here (textures/block/compressed_seed_oil_press/: Create's casings in the compressed machines' dark copper and the vat
and plate in bronze, the press's sheet block). The base press uses Create's own textures.
"""

import sys
from pathlib import Path

sys.path.insert(0, str(Path(__file__).resolve().parent))
from workshop_common import (BRONZE, DARK_COPPER, MOD, box, child_model, create_texture, recolour, save_texture,
                             write_model)

BASE = "seed_oil_press"
COMPRESSED = "compressed_seed_oil_press"
TEXTURES = {
    "casing": "create:block/andesite_casing",
    "vat": "create:block/copper_casing",
    "frame": "create:block/andesite_casing",
    "plate": "create:block/andesite_casing",
    "axis": "create:block/axis",
    "axis_top": "create:block/axis_top",
    "bar": "minecraft:block/stripped_spruce_log",
    "particle": "create:block/copper_casing",
}
COMPRESSED_TEXTURES = {
    "casing": "%s:block/%s/casing" % (MOD, COMPRESSED),
    "vat": "%s:block/%s/vat" % (MOD, COMPRESSED),
    "frame": "%s:block/%s/casing" % (MOD, COMPRESSED),
    "plate": "%s:block/%s/plate" % (MOD, COMPRESSED),
    "bar": "minecraft:block/stripped_dark_oak_log",
    "particle": "%s:block/%s/vat" % (MOD, COMPRESSED),
}


def frame():
    e = [box([0, 0, 0], [16, 4, 16], "#casing", name="plinth")]
    # The vat: four copper walls on the plinth, open at the top.
    e += [
        box([1, 4, 1], [15, 10, 2], "#vat", name="vat_n"),
        box([1, 4, 14], [15, 10, 15], "#vat", name="vat_s"),
        box([1, 4, 2], [2, 10, 14], "#vat", name="vat_w"),
        box([14, 4, 2], [15, 10, 14], "#vat", name="vat_e"),
    ]
    # Corner posts up to a top ring, and a beam across the middle that holds the screw's nut.
    for i, (x, z) in enumerate([(0, 0), (14, 0), (0, 14), (14, 14)]):
        e.append(box([x, 4, z], [x + 2, 14, z + 2], "#frame", name="post%d" % i))
    e += [
        box([0, 14, 0], [16, 16, 2], "#frame", name="ring_n"),
        box([0, 14, 14], [16, 16, 16], "#frame", name="ring_s"),
        box([0, 14, 2], [2, 16, 14], "#frame", name="ring_w"),
        box([14, 14, 2], [16, 16, 14], "#frame", name="ring_e"),
        box([2, 14, 5], [14, 15.5, 11], "#frame", name="beam"),
    ]
    return e


def screw():
    side = [6, 0, 10, 16]
    end = [6, 6, 10, 10]
    return [
        # The screw: a Create shaft from the press plate up through the beam.
        box([6, 9, 6], [10, 16, 10], {f: "#axis" for f in ("north", "east", "south", "west")} | {"up": "#axis_top", "down": "#axis_top"},
            uv={"north": side, "east": side, "south": side, "west": side, "up": end, "down": end}, name="screw"),
        # Press plate in the vat.
        box([4, 8, 4], [12, 9, 12], "#plate", name="plate"),
        # Capstan bars across the screw, between the vat and the beam.
        box([1, 11, 7], [15, 12.5, 9], "#bar", name="bar_x"),
        box([7, 11, 1], [9, 12.5, 7], "#bar", name="bar_z_n"),
        box([7, 11, 9], [9, 12.5, 15], "#bar", name="bar_z_s"),
    ]


def model(elements, keys):
    return {
        "parent": "minecraft:block/block",
        "textures": {k: TEXTURES[k] for k in keys} | {"particle": TEXTURES["particle"]},
        "elements": elements,
    }


def main():
    frame_keys = ("casing", "vat", "frame")
    screw_keys = ("axis", "axis_top", "plate", "bar")
    write_model("block/%s/block" % BASE, model(frame(), frame_keys))
    write_model("block/%s/screw" % BASE, model(screw(), screw_keys))
    write_model("block/%s/item" % BASE, model(frame() + screw(), frame_keys + screw_keys))

    def swap(keys):
        return {k: COMPRESSED_TEXTURES[k] for k in keys if k in COMPRESSED_TEXTURES} | {"particle": COMPRESSED_TEXTURES["particle"]}

    for part, keys in (("block", frame_keys), ("screw", screw_keys), ("item", frame_keys + screw_keys)):
        write_model("block/%s/%s" % (COMPRESSED, part), child_model("%s:block/%s/%s" % (MOD, BASE, part), swap(keys)))

    save_texture("block/%s/casing" % COMPRESSED, recolour(create_texture("block/andesite_casing"), DARK_COPPER))
    save_texture("block/%s/vat" % COMPRESSED, recolour(create_texture("block/copper_casing"), BRONZE))
    save_texture("block/%s/plate" % COMPRESSED, recolour(create_texture("block/andesite_casing"), BRONZE))
    print("Wrote the Seed Oil Press models and the Compressed Seed Oil Press textures.")


if __name__ == "__main__":
    main()

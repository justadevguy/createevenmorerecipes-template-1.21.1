#!/usr/bin/env python3
"""Generates the Fluid Expansion F3a assets: Tree Tap, Fermentation Vat, Evaporation Pan, Seawater Intake.

Usage (from the repo root, needs Pillow): python3 tools/fluids/gen_bronze_a.py

Owns (all under src/main/resources/):
  assets/createevenmorerecipes/models/block/<id>/block.json (+ evaporation_pan/salt_1.json, salt_2.json), blockstates/<id>.json,
  models/item/<id>.json and data/createevenmorerecipes/loot_table/blocks/<id>.json of the four machines
  assets/createevenmorerecipes/textures/block/fluid_expansion/{intake_grate,salt_layer,pan_inner}.png
The models reuse vanilla barrel textures and the mod's Bronze Sheet Block / Bronze Casing textures.
No random: noise comes from hashes, so a rerun leaves git status clean.
"""

import hashlib
import json
import sys
from pathlib import Path

from PIL import Image

sys.path.insert(0, str(Path(__file__).resolve().parent.parent / "workshop"))
from workshop_common import (ASSETS, MOD, ROOT, box, minecraft_texture, recolour, save_texture,  # noqa: E402
                             write_model)

DATA = ROOT / "src/main/resources/data" / MOD
BRONZE_SHEET = MOD + ":block/bronze_sheet_block"
BRONZE_CASING = MOD + ":block/infrastructure/bronze_casing"
TEX = MOD + ":block/fluid_expansion/"
DARK_BRONZE = [(0.0, (34, 18, 8)), (0.5, (70, 38, 12)), (1.0, (117, 65, 18))]


def hv(*parts):
    return hashlib.sha256("|".join(str(p) for p in parts).encode()).digest()


def write_json(path, data):
    path.parent.mkdir(parents=True, exist_ok=True)
    path.write_text(json.dumps(data, indent=2) + "\n")


def loot(block_id):
    return {
        "type": "minecraft:block",
        "pools": [{
            "rolls": 1.0,
            "bonus_rolls": 0.0,
            "entries": [{"type": "minecraft:item", "name": "%s:%s" % (MOD, block_id)}],
            "conditions": [{"condition": "minecraft:survives_explosion"}],
        }],
        "random_sequence": "%s:blocks/%s" % (MOD, block_id),
    }


# ---- Textures -------------------------------------------------------------------------------------------------------

def intake_grate():
    """Dark bronze plate with horizontal slits."""
    img = recolour(minecraft_texture("block/copper_block"), DARK_BRONZE)
    px = img.load()
    for y in range(16):
        for x in range(16):
            if 2 <= x <= 13 and 2 <= y <= 13 and y % 3 == 0:
                px[x, y] = (12, 10, 10, 255)
            elif x in (0, 15) or y in (0, 15):
                px[x, y] = (150, 88, 30, 255)
    return img


def salt_layer():
    """White-grey crystals: the sand texture mapped onto a near-white ramp."""
    ramp = [(0.0, (196, 202, 214)), (0.5, (232, 236, 242)), (1.0, (252, 252, 255))]
    img = recolour(minecraft_texture("block/sand"), ramp)
    px = img.load()
    for y in range(16):
        for x in range(16):
            if hv("salt", x, y)[0] < 24:
                px[x, y] = (255, 255, 255, 255)
    return img


def pan_inner():
    return recolour(minecraft_texture("block/copper_block"), DARK_BRONZE)


# ---- Models ---------------------------------------------------------------------------------------------------------

def tap_model():
    pot_tex = {"north": "#wood", "east": "#wood", "south": "#wood", "west": "#wood", "up": "#open", "down": "#wood"}
    return {
        "parent": "minecraft:block/block",
        "textures": {"wood": "minecraft:block/barrel_side", "open": "minecraft:block/barrel_top_open",
                     "metal": BRONZE_SHEET, "particle": BRONZE_SHEET},
        "elements": [
            box([5, 7, 15], [11, 13, 16], "#metal", name="plate"),
            box([7, 9, 8], [9, 11, 15], "#metal", name="spile"),
            box([7.5, 8, 8], [8.5, 9, 9.5], "#metal", name="drip"),
            box([4, 1, 3], [12, 8, 11], pot_tex, name="pot"),
            box([3.5, 6, 2.5], [12.5, 7, 11.5], "#metal", name="rim"),
        ],
    }


def vat_model():
    body_tex = {"north": "#side", "east": "#side", "south": "#side", "west": "#side", "up": "#top", "down": "#bottom"}
    elements = [box([1, 0, 1], [15, 14, 15], body_tex, name="barrel")]
    for i, (y0, y1) in enumerate(((2, 3.5), (7, 8.5), (11, 12.5))):
        elements.append(box([0.5, y0, 0.5], [15.5, y1, 15.5], "#metal", name="band%d" % i))
    elements += [
        box([2, 14, 2], [14, 15, 14], "#casing", name="lid"),
        box([7, 15, 7], [9, 16, 9], "#metal", name="vent"),
        box([7, 3, 0], [9, 5, 1], "#metal", name="spigot"),
    ]
    return {
        "parent": "minecraft:block/block",
        "textures": {"side": "minecraft:block/barrel_side", "top": "minecraft:block/barrel_top",
                     "bottom": "minecraft:block/barrel_bottom", "metal": BRONZE_SHEET, "casing": BRONZE_CASING,
                     "particle": "minecraft:block/barrel_side"},
        "elements": elements,
    }


def pan_model(salt):
    """The pan: a floor, four rims; `salt` 0-2 adds a layer of crystals on the floor."""
    floor_tex = {"north": "#casing", "east": "#casing", "south": "#casing", "west": "#casing", "up": "#inner",
                 "down": "#casing"}
    elements = [
        box([0, 0, 0], [16, 2, 16], floor_tex, name="floor"),
        box([0, 2, 0], [16, 5, 1], "#rim", name="rim_n"),
        box([0, 2, 15], [16, 5, 16], "#rim", name="rim_s"),
        box([0, 2, 1], [1, 5, 15], "#rim", name="rim_w"),
        box([15, 2, 1], [16, 5, 15], "#rim", name="rim_e"),
    ]
    if salt:
        elements.append(box([1, 2, 1], [15, 2 + (0.7 if salt == 1 else 1.6), 15], "#salt", name="salt"))
    return {
        "parent": "minecraft:block/block",
        "textures": {"casing": BRONZE_CASING, "rim": BRONZE_SHEET, "inner": TEX + "pan_inner", "salt": TEX + "salt_layer",
                     "particle": BRONZE_CASING},
        "elements": elements,
    }


def intake_model():
    # North-facing: the grate looks north, the shaft stub (drawn by the renderer) sticks out of the south face.
    grate = {"north": "#grate", "east": "#casing", "south": "#casing", "west": "#casing", "up": "#casing", "down": "#casing"}
    return {
        "parent": "minecraft:block/block",
        "textures": {"casing": BRONZE_CASING, "grate": TEX + "intake_grate", "metal": BRONZE_SHEET,
                     "particle": BRONZE_CASING},
        "elements": [
            box([0, 0, 4], [16, 16, 16], "#casing", name="body"),
            box([2, 2, 2], [14, 14, 4], grate, name="grate"),
            box([1, 1, 3.5], [15, 15, 4.5], "#metal", name="frame"),
        ],
    }


def main():
    # textures
    save_texture("block/fluid_expansion/intake_grate", intake_grate())
    save_texture("block/fluid_expansion/salt_layer", salt_layer())
    save_texture("block/fluid_expansion/pan_inner", pan_inner())
    # models
    write_model("block/tree_tap/block", tap_model())
    write_model("block/fermentation_vat/block", vat_model())
    write_model("block/evaporation_pan/block", pan_model(0))
    write_model("block/evaporation_pan/salt_1", pan_model(1))
    write_model("block/evaporation_pan/salt_2", pan_model(2))
    write_model("block/seawater_intake/block", intake_model())
    # blockstates
    turns = {"north": 0, "east": 90, "south": 180, "west": 270}
    variants = {}
    for facing, y in turns.items():
        v = {"model": "%s:block/tree_tap/block" % MOD}
        if y:
            v["y"] = y
        variants["facing=" + facing] = v
    write_json(ASSETS / "blockstates/tree_tap.json", {"variants": variants})
    write_json(ASSETS / "blockstates/fermentation_vat.json",
               {"variants": {"": {"model": "%s:block/fermentation_vat/block" % MOD}}})
    write_json(ASSETS / "blockstates/evaporation_pan.json", {"variants": {
        "salt=0": {"model": "%s:block/evaporation_pan/block" % MOD},
        "salt=1": {"model": "%s:block/evaporation_pan/salt_1" % MOD},
        "salt=2": {"model": "%s:block/evaporation_pan/salt_2" % MOD}}})
    rot = {"north": {}, "east": {"y": 90}, "south": {"y": 180}, "west": {"y": 270},
           "up": {"x": 270}, "down": {"x": 90}}
    write_json(ASSETS / "blockstates/seawater_intake.json", {"variants": {
        "facing=" + f: {"model": "%s:block/seawater_intake/block" % MOD, **r} for f, r in rot.items()}})
    # items and loot
    for block_id in ("tree_tap", "fermentation_vat", "evaporation_pan", "seawater_intake"):
        write_json(ASSETS / "models/item" / (block_id + ".json"), {"parent": "%s:block/%s/block" % (MOD, block_id)})
        write_json(DATA / "loot_table/blocks" / (block_id + ".json"), loot(block_id))
    print("Wrote the Tree Tap, Fermentation Vat, Evaporation Pan and Seawater Intake assets.")


if __name__ == "__main__":
    main()

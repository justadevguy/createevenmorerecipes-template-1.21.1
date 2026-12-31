#!/usr/bin/env python3
"""Frontier FR23: textures, models, blockstate, item model and loot table for the Alloy Crucible.

Usage: python3 tools/frontier/gen_alloy_crucible.py
"""

import json
import sys
from pathlib import Path

from PIL import Image

HERE = Path(__file__).resolve().parent
sys.path.insert(0, str(HERE.parent / "workshop"))
sys.path.insert(0, str(HERE))
from workshop_common import ASSETS, TEXTURES, box, minecraft_texture, ramp_colour, save_texture, write_model  # noqa: E402
from gen_materials import GALVANIZED, evenly  # noqa: E402

ROOT = HERE.parent.parent
DATA = ROOT / "src/main/resources/data/createevenmorerecipes"
MOD = "createevenmorerecipes"


def tex(name):
    return "%s:block/alloy_crucible/%s" % (MOD, name)


def write_json(path, obj):
    path.parent.mkdir(parents=True, exist_ok=True)
    path.write_text(json.dumps(obj, indent=2) + "\n")


def textures():
    galv = Image.open(TEXTURES / "block/galvanized_sheet_block.png").convert("RGBA")
    save_texture("block/alloy_crucible/body", galv)

    bricks = minecraft_texture("block/bricks").convert("RGBA")
    save_texture("block/alloy_crucible/lining", bricks)

    # Molten alloy surface (unlit = dark slag, lit = glowing orange-gold)
    for lit, ramp in ((False, evenly("#24201E", "#3B3430", "#544A44")),
                      (True, evenly("#992800", "#E05A00", "#FFAE2B", "#FFF099"))):
        img = Image.new("RGBA", (16, 16))
        px = img.load()
        for y in range(16):
            for x in range(16):
                t = 0.25 + 0.55 * (((x * 7 + y * 13) % 11) / 10.0)
                px[x, y] = ramp_colour(ramp, t) + (255,)
        save_texture("block/alloy_crucible/bath_" + ("lit" if lit else "idle"), img)


def build_model(lit):
    body = tex("body")
    lining = tex("lining")
    bath = tex("bath_" + ("lit" if lit else "idle"))
    casing = "createevenmorerecipes:block/galvanized_casing"
    elements = [
        # Base plate sitting over the Blaze Burner
        box([1, 0, 1], [15, 3, 15], {f: lining for f in ("north", "south", "east", "west", "up", "down")}),
        # Crucible walls
        box([1, 3, 1], [15, 14, 3], {f: body for f in ("north", "south", "east", "west", "up", "down")}),
        box([1, 3, 13], [15, 14, 15], {f: body for f in ("north", "south", "east", "west", "up", "down")}),
        box([1, 3, 3], [3, 14, 13], {f: body for f in ("north", "south", "east", "west", "up", "down")}),
        box([13, 3, 3], [15, 14, 13], {f: body for f in ("north", "south", "east", "west", "up", "down")}),
        # Back gearbox housing for the shaft
        box([4, 4, 13], [12, 12, 16], {f: casing for f in ("north", "south", "east", "west", "up", "down")}),
        # Bath inside
        box([3, 3, 3], [13, 11, 13], {f: bath for f in ("north", "south", "east", "west", "up", "down")}),
    ]
    return {
        "parent": "minecraft:block/block",
        "textures": {"particle": body},
        "elements": elements,
    }


def models_and_loot():
    write_model("block/alloy_crucible/block", build_model(False))
    write_model("block/alloy_crucible/block_lit", build_model(True))
    write_model("block/alloy_crucible/shaft", {
        "parent": "create:block/shaft_half",
        "textures": {"0": "create:block/axis", "1": "create:block/axis_top", "particle": "create:block/axis"},
    })
    write_model("block/alloy_crucible/item", {
        "parent": "%s:block/alloy_crucible/block" % MOD,
    })
    write_json(ASSETS / "models/item/alloy_crucible.json", {"parent": "%s:block/alloy_crucible/item" % MOD})

    rot = {"north": 0, "east": 90, "south": 180, "west": 270}
    variants = {}
    for facing, y in rot.items():
        for lit in (False, True):
            m = "%s:block/alloy_crucible/%s" % (MOD, "block_lit" if lit else "block")
            v = {"model": m}
            if y:
                v["y"] = y
            variants["facing=%s,lit=%s" % (facing, str(lit).lower())] = v
    write_json(ASSETS / "blockstates/alloy_crucible.json", {"variants": variants})

    loot = {
        "type": "minecraft:block",
        "pools": [{"rolls": 1.0, "bonus_rolls": 0.0,
                   "entries": [{"type": "minecraft:item", "name": "%s:alloy_crucible" % MOD}],
                   "conditions": [{"condition": "minecraft:survives_explosion"}]}],
        "random_sequence": "%s:blocks/alloy_crucible" % MOD,
    }
    write_json(DATA / "loot_table/blocks/alloy_crucible.json", loot)


def main():
    textures()
    models_and_loot()
    print("wrote alloy_crucible assets")


if __name__ == "__main__":
    main()

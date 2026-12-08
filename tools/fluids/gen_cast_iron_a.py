#!/usr/bin/env python3
"""Generates the Fluid Expansion F4a assets (Pyrolysis Retort, Sulfur Burner, Flue Gas Scrubber). Never hand-edit them.

Usage (from the repo root, needs Pillow): python3 tools/fluids/gen_cast_iron_a.py

Owns (under src/main/resources/):
  assets/createevenmorerecipes/textures/block/fluid_expansion/{pyrolysis_retort,sulfur_burner,flue_gas_scrubber}_*.png
  assets/createevenmorerecipes/models/block/<id>[_lit].json, models/item/<id>.json, blockstates/<id>.json
  data/createevenmorerecipes/loot_table/blocks/<id>.json

All textures are derived from Cast Iron Sheet Block (graphite ramp) with hash-free, fixed edits, so a rerun is clean.
"""

import json
from pathlib import Path

from PIL import Image, ImageDraw

ROOT = Path(__file__).resolve().parent.parent.parent
RES = ROOT / "src/main/resources"
ASSETS = RES / "assets/createevenmorerecipes"
DATA = RES / "data/createevenmorerecipes"
MOD = "createevenmorerecipes"
TEX = ASSETS / "textures/block/fluid_expansion"

GRAPHITE = [(0x1E, 0x1F, 0x22), (0x3B, 0x3D, 0x42), (0x55, 0x58, 0x5E), (0x7A, 0x7E, 0x86)]


def base():
    return Image.open(ASSETS / "textures/block/cast_iron_sheet_block.png").convert("RGBA")


def rivets(img, step=5):
    px = img.load()
    for x in range(1, 16, step * 2 // 2 + 3):
        for y in (1, 14):
            px[x, y] = GRAPHITE[3] + (255,)
    return img


def retort_side():
    img = rivets(base())
    d = ImageDraw.Draw(img)
    d.rectangle((0, 6, 15, 8), fill=GRAPHITE[0] + (255,))  # retort band
    d.line((0, 7, 15, 7), fill=GRAPHITE[2] + (255,))
    d.rectangle((5, 10, 10, 13), outline=GRAPHITE[0] + (255,), fill=GRAPHITE[1] + (255,))  # hatch
    return img


def retort_top():
    img = base()
    d = ImageDraw.Draw(img)
    d.ellipse((3, 3, 12, 12), fill=GRAPHITE[0] + (255,), outline=GRAPHITE[3] + (255,))
    d.ellipse((6, 6, 9, 9), fill=GRAPHITE[2] + (255,))  # gas outlet
    return img


def burner_side(lit):
    img = rivets(base())
    d = ImageDraw.Draw(img)
    d.rectangle((3, 4, 12, 12), fill=GRAPHITE[0] + (255,))
    flame = ((0xFF, 0xB0, 0x20), (0xFF, 0xE0, 0x60)) if lit else ((0x6A, 0x5A, 0x18), (0x8A, 0x78, 0x20))
    for x in range(4, 12, 2):
        d.line((x, 5, x, 11), fill=flame[0] + (255,))
        d.line((x + 1, 7, x + 1, 11), fill=flame[1] + (255,))
    d.rectangle((3, 2, 12, 3), fill=(0xC8, 0xA8, 0x20, 255))  # sulfur stripe
    return img


def burner_top(lit):
    img = base()
    d = ImageDraw.Draw(img)
    d.rectangle((3, 3, 12, 12), fill=GRAPHITE[0] + (255,), outline=(0xC8, 0xA8, 0x20, 255))
    c = (0xFF, 0xA0, 0x20, 255) if lit else (0x55, 0x48, 0x14, 255)
    d.rectangle((5, 5, 10, 10), fill=c)
    return img


def scrubber_side():
    img = base()
    d = ImageDraw.Draw(img)
    for x in range(2, 15, 3):
        d.line((x, 2, x, 13), fill=GRAPHITE[0] + (255,))
        d.line((x + 1, 2, x + 1, 13), fill=GRAPHITE[3] + (255,))
    d.rectangle((0, 0, 15, 1), fill=GRAPHITE[1] + (255,))
    d.rectangle((0, 14, 15, 15), fill=GRAPHITE[1] + (255,))
    return img


def scrubber_top():
    img = base()
    d = ImageDraw.Draw(img)
    d.rectangle((2, 2, 13, 13), fill=GRAPHITE[0] + (255,), outline=GRAPHITE[3] + (255,))
    for y in range(4, 12, 2):
        d.line((3, y, 12, y), fill=GRAPHITE[2] + (255,))
    return img


def write_json(path, obj):
    path.parent.mkdir(parents=True, exist_ok=True)
    path.write_text(json.dumps(obj, indent=2) + "\n")


def save(name, img):
    TEX.mkdir(parents=True, exist_ok=True)
    img.save(TEX / (name + ".png"))


def cube_model(block, side, top, bottom):
    t = lambda n: "%s:block/fluid_expansion/%s" % (MOD, n)
    return {"parent": "minecraft:block/cube",
            "textures": {"particle": t(side), "down": t(bottom), "up": t(top), "north": t(side),
                         "south": t(side), "east": t(side), "west": t(side)}}


def loot(block):
    return {"type": "minecraft:block", "pools": [{"rolls": 1.0, "bonus_rolls": 0.0,
            "entries": [{"type": "minecraft:item", "name": "%s:%s" % (MOD, block)}],
            "conditions": [{"condition": "minecraft:survives_explosion"}]}],
            "random_sequence": "%s:blocks/%s" % (MOD, block)}


def block_files(block, models):
    for name, model in models.items():
        write_json(ASSETS / "models/block" / (name + ".json"), model)
    write_json(ASSETS / "models/item" / (block + ".json"), {"parent": "%s:block/%s" % (MOD, block)})
    write_json(DATA / "loot_table/blocks" / (block + ".json"), loot(block))


def main():
    bottom = base()
    save("cast_iron_bottom", bottom)

    # Pyrolysis Retort
    save("pyrolysis_retort_side", retort_side())
    save("pyrolysis_retort_top", retort_top())
    block_files("pyrolysis_retort", {"pyrolysis_retort": cube_model("pyrolysis_retort", "pyrolysis_retort_side", "pyrolysis_retort_top", "cast_iron_bottom")})
    write_json(ASSETS / "blockstates/pyrolysis_retort.json", {"variants": {"": {"model": "%s:block/pyrolysis_retort" % MOD}}})

    # Sulfur Burner (blockstate property is `blaze`, Create's HEAT_LEVEL)
    for lit in (False, True):
        sfx = "_lit" if lit else ""
        save("sulfur_burner_side" + sfx, burner_side(lit))
        save("sulfur_burner_top" + sfx, burner_top(lit))
    models = {"sulfur_burner": cube_model("sulfur_burner", "sulfur_burner_side", "sulfur_burner_top", "cast_iron_bottom"),
              "sulfur_burner_lit": cube_model("sulfur_burner", "sulfur_burner_side_lit", "sulfur_burner_top_lit", "cast_iron_bottom")}
    block_files("sulfur_burner", models)
    state = {}
    for level in ("none", "smouldering", "fading", "kindled", "seething"):
        lit = level in ("kindled", "seething")
        state["blaze=" + level] = {"model": "%s:block/sulfur_burner%s" % (MOD, "_lit" if lit else "")}
    write_json(ASSETS / "blockstates/sulfur_burner.json", {"variants": state})

    # Flue Gas Scrubber
    save("flue_gas_scrubber_side", scrubber_side())
    save("flue_gas_scrubber_top", scrubber_top())
    block_files("flue_gas_scrubber", {"flue_gas_scrubber": cube_model("flue_gas_scrubber", "flue_gas_scrubber_side", "flue_gas_scrubber_top", "cast_iron_bottom")})
    write_json(ASSETS / "blockstates/flue_gas_scrubber.json", {"variants": {"": {"model": "%s:block/flue_gas_scrubber" % MOD}}})


if __name__ == "__main__":
    main()

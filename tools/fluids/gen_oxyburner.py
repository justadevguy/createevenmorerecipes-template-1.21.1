#!/usr/bin/env python3
"""Generates the Fluid Expansion F7 assets (Oxy-Hydrogen Burner). Never hand-edit them.

Usage (from the repo root, needs Pillow): python3 tools/fluids/gen_oxyburner.py

Owns (under src/main/resources/):
  assets/createevenmorerecipes/textures/block/fluid_expansion/oxy_hydrogen_burner_{side,side_lit,top,top_lit,bottom}.png
  assets/createevenmorerecipes/models/block/oxy_hydrogen_burner[_lit].json, models/item/oxy_hydrogen_burner.json,
  blockstates/oxy_hydrogen_burner.json, data/createevenmorerecipes/loot_table/blocks/oxy_hydrogen_burner.json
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
ID = "oxy_hydrogen_burner"

STEEL = [(0x2A, 0x2D, 0x33), (0x4A, 0x4E, 0x57), (0x6B, 0x70, 0x7A), (0x93, 0x99, 0xA4)]
HEAT_LEVELS = ["none", "smouldering", "fading", "kindled", "seething"]


def base():
    img = Image.new("RGBA", (16, 16), STEEL[1] + (255,))
    d = ImageDraw.Draw(img)
    d.rectangle((0, 0, 15, 15), outline=STEEL[0] + (255,))
    d.line((1, 1, 14, 1), fill=STEEL[3] + (255,))
    d.line((1, 14, 14, 14), fill=STEEL[0] + (255,))
    for x, y in ((2, 2), (13, 2), (2, 13), (13, 13)):
        img.putpixel((x, y), STEEL[3] + (255,))
    return img


def side(lit):
    img = base()
    d = ImageDraw.Draw(img)
    d.rectangle((3, 4, 12, 11), fill=STEEL[0] + (255,), outline=STEEL[3] + (255,))  # window frame
    if lit:
        d.rectangle((4, 5, 11, 10), fill=(0x9A, 0xC8, 0xFF, 255))
        d.rectangle((5, 6, 10, 9), fill=(0xD8, 0xF0, 0xFF, 255))
        d.rectangle((6, 7, 9, 8), fill=(0xFF, 0xFF, 0xFF, 255))
    else:
        d.rectangle((4, 5, 11, 10), fill=(0x1A, 0x22, 0x30, 255))
        d.line((4, 10, 11, 10), fill=(0x2C, 0x3A, 0x50, 255))
    d.rectangle((3, 12, 12, 12), fill=(0x6A, 0xA8, 0xE8, 255) if lit else STEEL[2] + (255,))  # blue stripe
    return img


def top(lit):
    img = base()
    d = ImageDraw.Draw(img)
    d.ellipse((3, 3, 12, 12), fill=STEEL[0] + (255,), outline=STEEL[3] + (255,))
    c = (0xD8, 0xF0, 0xFF, 255) if lit else (0x1A, 0x22, 0x30, 255)
    d.ellipse((5, 5, 10, 10), fill=c)
    d.ellipse((7, 7, 8, 8), fill=(0xFF, 0xFF, 0xFF, 255) if lit else STEEL[2] + (255,))
    return img


def bottom():
    img = base()
    d = ImageDraw.Draw(img)
    d.rectangle((4, 4, 11, 11), outline=STEEL[0] + (255,))
    return img


def write_json(path, obj):
    path.parent.mkdir(parents=True, exist_ok=True)
    path.write_text(json.dumps(obj, indent=2) + "\n")


def cube_model(sfx):
    t = lambda n: "%s:block/fluid_expansion/%s_%s" % (MOD, ID, n)
    s = t("side" + sfx)
    return {"parent": "minecraft:block/cube",
            "textures": {"particle": s, "down": t("bottom"), "up": t("top" + sfx), "north": s,
                         "south": s, "east": s, "west": s}}


def main():
    TEX.mkdir(parents=True, exist_ok=True)
    for lit, sfx in ((False, ""), (True, "_lit")):
        side(lit).save(TEX / ("%s_side%s.png" % (ID, sfx)))
        top(lit).save(TEX / ("%s_top%s.png" % (ID, sfx)))
    bottom().save(TEX / (ID + "_bottom.png"))
    write_json(ASSETS / ("models/block/%s.json" % ID), cube_model(""))
    write_json(ASSETS / ("models/block/%s_lit.json" % ID), cube_model("_lit"))
    write_json(ASSETS / ("models/item/%s.json" % ID), {"parent": "%s:block/%s" % (MOD, ID)})
    variants = {}
    for h in HEAT_LEVELS:
        for ultra in ("false", "true"):
            lit = h == "seething" and ultra == "true"
            variants["blaze=%s,ultra=%s" % (h, ultra)] = {"model": "%s:block/%s%s" % (MOD, ID, "_lit" if lit else "")}
    write_json(ASSETS / ("blockstates/%s.json" % ID), {"variants": variants})
    write_json(DATA / ("loot_table/blocks/%s.json" % ID), {"type": "minecraft:block", "pools": [{
        "rolls": 1.0, "bonus_rolls": 0.0,
        "entries": [{"type": "minecraft:item", "name": "%s:%s" % (MOD, ID)}],
        "conditions": [{"condition": "minecraft:survives_explosion"}]}],
        "random_sequence": "%s:blocks/%s" % (MOD, ID)})


main()

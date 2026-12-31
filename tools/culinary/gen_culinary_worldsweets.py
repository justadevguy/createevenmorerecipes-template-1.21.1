#!/usr/bin/env python3
"""World desserts (culinary/worldsweets): the Waffle Iron, Crepe Griddle, Mochi Mortar and Kulfi. Tables:
culinary_worldsweets_table.py; the other dishes are lines of foods_table.py (gen_foods.py).

Usage (repo root): python3 tools/culinary/gen_culinary_worldsweets.py
"""

import sys
from pathlib import Path

sys.path.insert(0, str(Path(__file__).resolve().parent))
from culinary_common import DATA, MOD, append_tag, asset, mod, write_lang  # noqa: E402
from culinary_worldsweets_table import WORLD_SWEETS_STATIONS  # noqa: E402
from gen_culinary_kitchen import processing, shaped, station_model  # noqa: E402
from gen_culinary_mithai import ball, faces, flat, fluid, image, rect, shade  # noqa: E402
from workshop_common import box, save_texture  # noqa: E402

# Recipes that share a grid get their signature item back when this script exits (tools/recipe_variants.py).
sys.path.insert(0, str(Path(__file__).resolve().parents[1]))
import recipe_variants  # noqa: E402,F401

COLOURS = {"waffle_iron": (92, 96, 108), "crepe_griddle": (58, 58, 66), "mochi_mortar": (150, 108, 70)}
TOPS = {"waffle_iron": (224, 170, 80), "crepe_griddle": (238, 204, 132), "mochi_mortar": (248, 244, 236)}
SHAPES = {
    "waffle_iron": [([1, 3, 1], [15, 8, 15], "base"), ([2, 8, 2], [14, 11, 14], "plate"), ([2, 11, 2], [14, 13, 14], "lid")],
    "crepe_griddle": [([1, 3, 1], [15, 10, 15], "base"), ([0, 10, 0], [16, 12, 16], "plate")],
    "mochi_mortar": [([2, 3, 2], [14, 6, 14], "foot"), ([1, 6, 1], [15, 14, 15], "bowl"), ([6, 14, 6], [10, 16, 10], "mochi")],
}


def station_texture(station, face):
    colour = COLOURS[station]
    img = flat(colour, len(station))
    rect(img, 0, 0, 15, 1, shade(colour, 1.25))
    rect(img, 0, 14, 15, 15, shade(colour, 0.6))
    if face == "top":
        if station == "waffle_iron":
            rect(img, 2, 2, 13, 13, TOPS[station])
            for x in (5, 10):
                rect(img, x, 2, x, 13, shade(TOPS[station], 0.65))
                rect(img, 2, x, 13, x, shade(TOPS[station], 0.65))
        else:
            ball(img, 7.5, 7.5, 6 if station == "crepe_griddle" else 4.5, TOPS[station])
    elif face == "front":
        rect(img, 4, 5, 11, 11, shade(colour, 0.5))
        if station != "mochi_mortar":
            rect(img, 5, 9, 10, 10, (240, 130, 50))
    return img


def kulfi_art():
    img = image()
    rect(img, 7, 11, 8, 15, (186, 140, 90))
    rect(img, 5, 3, 10, 11, (236, 214, 150))
    rect(img, 6, 2, 9, 2, (236, 214, 150))
    for x, y in ((6, 4), (9, 6), (7, 9)):
        img.putpixel((x, y), (120, 160, 70, 255))
    return img


def main():
    for ident, *_ in WORLD_SWEETS_STATIONS:
        for face in ("front", "side", "top"):
            save_texture("block/culinary/%s_%s" % (ident, face), station_texture(ident, face))
        station_model(ident, [box(a, b, faces(), name=n) for a, b, n in SHAPES[ident]])
    save_texture("item/culinary/kulfi", kulfi_art())
    asset("models/item/kulfi.json", {"parent": "minecraft:item/generated", "textures": {"layer0": mod("item/culinary/kulfi")}})
    processing("gelato_freezing", "kulfi", ["m:sugar", "cardamom"], [("kulfi", 2)], 200, fluid=fluid("minecraft:milk", 250))
    for ident, metal in (("waffle_iron", "iron_ingot"), ("crepe_griddle", "copper_ingot"), ("mochi_mortar", "copper_ingot")):
        shaped(ident, ["I I", "IMI", "ACA"], {"I": "m:" + metal, "M": "andesite_mechanism",
                                               "A": "c:andesite_alloy" if ident != "crepe_griddle" else "m:iron_ingot",
                                               "C": "c:andesite_casing"}, ident)
    append_tag(DATA / "minecraft/tags/block/mineable/pickaxe.json", [mod(s[0]) for s in WORLD_SWEETS_STATIONS])
    lang()
    print("World desserts: %d stations" % len(WORLD_SWEETS_STATIONS))


def tooltip(L, ident, name, summary, c1, b1, c2, b2):
    key = "block.%s.%s" % (MOD, ident)
    L[key] = name
    L.update({key + ".tooltip.summary": summary, key + ".tooltip.condition1": c1, key + ".tooltip.behaviour1": b1,
              key + ".tooltip.condition2": c2, key + ".tooltip.behaviour2": b2})


def lang():
    L = {"item.%s.kulfi" % MOD: "Kulfi"}
    fed = ("When it is fed", "Funnels and arms feed the 3 slots.")
    tooltip(L, "waffle_iron", "Waffle Iron", "A heated iron that presses _waffles_.", "When it cooks",
            "It needs _heat_ like the Brick Oven. A batch takes 8 seconds at 16 RPM.", *fed)
    tooltip(L, "crepe_griddle", "Crepe Griddle", "A heated plate for thin _crepes_ and _dorayaki_.", "When it cooks",
            "It needs _heat_ like the Brick Oven. A batch takes 8 seconds at 16 RPM.", "When it is fed",
            "Pipes fill the 2000 mB Milk tank; funnels and arms feed the 3 slots.")
    tooltip(L, "mochi_mortar", "Mochi Mortar", "Pounds rice into _mochi_ and _dango_.", "When it pounds",
            "A batch takes 8 seconds at 16 RPM and 250 mB of Water. No heat needed.", "When it is fed",
            "Pipes fill the 2000 mB Water tank; funnels and arms feed the 3 slots.")
    r = "createevenmorerecipes.recipe."
    L.update({r + "waffle_ironing": "Waffle Ironing", r + "crepe_griddling": "Crepe Griddling", r + "mochi_pounding": "Mochi Pounding"})
    info = "createevenmorerecipes.info.culinary."
    L[info + "waffle_iron"] = "Needs heat at its back or above. Flour, an egg and Sugar, Cocoa Powder or Cinnamon Sugar make waffles."
    L[info + "crepe_griddle"] = ("Needs heat at its back or above. Flour, an egg and 250 mB of Milk make crepes; add Sweet Bean Paste "
                                 "for dorayaki.")
    L[info + "mochi_mortar"] = ("Cooked Rice, Sugar and 250 mB of Water make mochi; Cooked Rice, Rice and Sugar make dango. Soybeans "
                                "and Sugar make Sweet Bean Paste.")
    write_lang(L)


if __name__ == "__main__":
    main()

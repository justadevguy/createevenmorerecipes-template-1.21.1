#!/usr/bin/env python3
"""The candy works (culinary/candy): Cotton Candy Spinner, Taffy Puller, Rock Candy Crystallizer, Jawbreaker Drum, their sweets and
the gummy and jelly moulds of the Chocolate Moulder. The table is culinary_candy_table.py.

Usage (repo root): python3 tools/culinary/gen_culinary_candy.py   (then gen_culinary_chocolate.py, gen_culinary_parlour.py,
gen_culinary_twins.py, gen_culinary_advancements.py, gen_culinary_showpieces.py, tools/culinary2/gen_culinary2_dining.py and
tools/supercompressed/gen_supercompressed.py)

Times are ticks at 16 RPM, copied into the lang text below.
"""

import sys
from pathlib import Path

sys.path.insert(0, str(Path(__file__).resolve().parent))
from culinary_common import DATA, MOD, append_tag, asset, mod, write_lang  # noqa: E402
from culinary_candy_table import CANDY_DISHES, CANDY_STATIONS  # noqa: E402
from culinary_table import title  # noqa: E402
from gen_culinary_kitchen import processing, shaped, station_model  # noqa: E402
from gen_culinary_mithai import ball, faces, flat, fluid, image, rect, shade  # noqa: E402
from workshop_common import box, save_texture  # noqa: E402

# Recipes that share a grid get their signature item back when this script exits (tools/recipe_variants.py).
sys.path.insert(0, str(Path(__file__).resolve().parents[1]))
import recipe_variants  # noqa: E402,F401

METALS = {"cotton_candy_spinner": (222, 150, 186), "taffy_puller": (196, 168, 104), "rock_candy_crystallizer": (150, 190, 220),
          "jawbreaker_drum": (178, 72, 72)}
STICK = (206, 170, 112)


def station_texture(sid, face):
    base = METALS[sid]
    img = flat(base, len(sid))
    rect(img, 0, 0, 15, 1, shade(base, 1.25))
    rect(img, 0, 14, 15, 15, shade(base, 0.6))
    if face == "top":
        rect(img, 2, 2, 13, 13, shade(base, 0.7))
        ball(img, 7.5, 7.5, 3, (250, 236, 244))
    else:
        for x in (2, 13):
            for y in (3, 11):
                img.putpixel((x, y), shade(base, 1.4) + (255,))
        if face == "front":
            rect(img, 4, 4, 11, 11, (54, 56, 70))
            rect(img, 5, 7, 10, 8, shade(base, 1.3))
    return img


def item_art(shape, colour):
    img = image()
    if shape == "floss":
        rect(img, 7, 9, 8, 15, STICK)
        ball(img, 7.5, 6, 5, colour)
        ball(img, 6, 4, 1.5, shade(colour, 1.2))
    elif shape == "wrapped":
        rect(img, 4, 5, 11, 10, colour)
        for x, h in ((1, 3), (2, 2), (3, 1), (12, 1), (13, 2), (14, 3)):
            rect(img, x, 8 - h, x, 7 + h, (244, 240, 230))
        rect(img, 6, 5, 7, 10, shade(colour, 1.25))
    elif shape == "cane":
        rect(img, 9, 4, 11, 15, (244, 240, 236))
        rect(img, 4, 1, 10, 3, (244, 240, 236))
        rect(img, 4, 4, 6, 6, (244, 240, 236))
        for y in (2, 6, 10, 14):
            rect(img, 9, y, 11, y, colour)
        for x in (5, 8):
            rect(img, x, 1, x, 3, colour)
    elif shape == "crystal":
        rect(img, 7, 11, 8, 15, STICK)
        for x0, y0, x1, y1 in ((5, 2, 8, 11), (8, 4, 11, 9), (3, 6, 6, 11)):
            rect(img, x0, y0, x1, y1, colour)
            rect(img, x0, y0, x0, y1, shade(colour, 1.2))
    elif shape == "ball":
        ball(img, 7.5, 7.5, 6, colour)
        ball(img, 7.5, 7.5, 4, (240, 210, 80))
        ball(img, 7.5, 7.5, 2, (220, 70, 80))
    elif shape == "worm":
        for x, y in ((2, 10), (4, 8), (6, 10), (8, 12), (10, 10), (12, 8)):
            rect(img, x, y, x + 1, y + 1, colour if x % 4 else (226, 80, 110))
    else:  # jelly
        rect(img, 4, 4, 11, 6, shade(colour, 1.2))
        rect(img, 3, 7, 12, 12, colour)
        rect(img, 1, 13, 14, 13, (220, 224, 232))
    return img


def mould_art(worm):
    steel, hole = (176, 186, 196), (92, 100, 110)
    img = image()
    rect(img, 2, 3, 13, 12, steel)
    rect(img, 2, 3, 13, 3, shade(steel, 1.25))
    rect(img, 2, 12, 13, 12, shade(steel, 0.65))
    if worm:
        for x, y in ((3, 6), (5, 5), (7, 7), (9, 9), (11, 8)):
            rect(img, x, y, x + 1, y + 1, hole)
    else:
        ball(img, 7.5, 7.5, 3.5, hole)
        ball(img, 7.5, 7.5, 1.5, steel)
    return img


def textures():
    for sid in METALS:
        for face in ("front", "side", "top"):
            save_texture("block/culinary/%s_%s" % (sid, face), station_texture(sid, face))
    for d in CANDY_DISHES:
        save_texture("item/culinary/" + d[0], item_art(d[3], d[4][0]))
    save_texture("item/culinary/gummy_worm_mould", mould_art(True))
    save_texture("item/culinary/jelly_mould", mould_art(False))


BOXES = {
    "cotton_candy_spinner": [([1, 3, 1], [15, 8, 15], "base"), ([0, 8, 0], [16, 12, 16], "bowl"), ([6, 12, 6], [10, 15, 10], "head")],
    "taffy_puller": [([1, 3, 1], [15, 7, 15], "base"), ([2, 7, 7], [4, 16, 9], "post"), ([12, 7, 7], [14, 16, 9], "post2"),
                     ([4, 12, 7], [12, 13, 9], "arm")],
    "rock_candy_crystallizer": [([2, 3, 2], [14, 5, 14], "base"), ([3, 5, 3], [13, 14, 13], "jar"), ([2, 14, 2], [14, 16, 14], "lid")],
    "jawbreaker_drum": [([1, 3, 3], [15, 6, 13], "base"), ([2, 6, 2], [14, 15, 14], "drum"), ([5, 8, 0], [11, 13, 2], "mouth")],
}


def models():
    for sid, boxes in BOXES.items():
        station_model(sid, [box(a, b, faces(), name=n) for a, b, n in boxes])
    for ident in [d[0] for d in CANDY_DISHES] + ["gummy_worm_mould", "jelly_mould"]:
        asset("models/item/%s.json" % ident, {"parent": "minecraft:item/generated", "textures": {"layer0": mod("item/culinary/" + ident)}})


def recipes():
    for result, extra in (("pink_cotton_candy", "m:pink_dye"), ("blue_cotton_candy", "m:light_blue_dye"),
                          ("golden_cotton_candy", "m:honey_bottle")):
        processing("cotton_spinning", result, ["m:sugar", "m:sugar", extra], [(result, 1)], 80, heat="heated")
    for flavour, extra in (("vanilla", "vanilla_extract"), ("berry", "m:sweet_berries"), ("chocolate", "cocoa_powder")):
        processing("taffy_pulling", flavour + "_taffy", ["caramel", "butter", extra], [(flavour + "_taffy", 3)], 160)
    processing("taffy_pulling", "candy_cane", ["m:sugar", "m:sugar", "mint"], [("candy_cane", 3)], 120)
    for result, items in (("clear_rock_candy", ["m:sugar", "m:sugar", "m:stick"]),
                          ("berry_rock_candy", ["m:sugar", "m:stick", "m:sweet_berries"]),
                          ("amber_rock_candy", ["m:sugar", "m:stick", "m:honey_bottle"])):
        processing("sugar_crystallizing", result, items, [(result, 2)], 400, fluid=fluid("minecraft:water", 250))
    processing("candy_coating", "jawbreaker", ["m:sugar", "m:sugar", "m:purple_dye"], [("jawbreaker", 2)], 300)
    processing("chocolate_moulding", "gummy_worms", ["gummy_worm_mould", "m:sugar"], [("gummy_worms", 3)], 100,
               fluid=fluid("berry_juice", 250))
    for result, juice in (("apple_jelly", "apple_juice"), ("grape_gumdrop", "grape_juice")):
        processing("chocolate_moulding", result, ["jelly_mould", "m:sugar"], [(result, 2)], 100, fluid=fluid(juice, 250))

    shaped("cotton_candy_spinner", ["SBS", " M ", "ACA"], {"S": "m:stick", "B": "m:bowl", "M": "andesite_mechanism",
                                                           "A": "c:andesite_alloy", "C": "c:andesite_casing"}, "cotton_candy_spinner")
    shaped("taffy_puller", ["I I", "IMI", "ACA"], {"I": "m:iron_ingot", "M": "andesite_mechanism", "A": "c:andesite_alloy",
                                                   "C": "c:andesite_casing"}, "taffy_puller")
    shaped("rock_candy_crystallizer", ["GSG", "GMG", "ACA"], {"G": "m:glass_pane", "S": "m:stick", "M": "andesite_mechanism",
                                                              "A": "c:andesite_alloy", "C": "c:andesite_casing"},
           "rock_candy_crystallizer")
    shaped("jawbreaker_drum", ["BBB", "BPB", " C "], {"B": "c:brass_sheet", "P": "c:precision_mechanism", "C": "c:brass_casing"},
           "jawbreaker_drum")
    shaped("gummy_worm_mould", ["I I", "SIS"], {"I": "m:iron_nugget", "S": "m:sugar"}, "gummy_worm_mould")
    shaped("jelly_mould", ["I I", "III"], {"I": "m:iron_nugget"}, "jelly_mould")


def tags():
    append_tag(DATA / "minecraft/tags/block/mineable/pickaxe.json", [mod(s[0]) for s in CANDY_STATIONS])


def lang():
    L = {"item.%s.%s" % (MOD, d[0]): title(d[0]) for d in CANDY_DISHES}
    L["item.%s.gummy_worm_mould" % MOD] = "Gummy Worm Mould"
    L["item.%s.jelly_mould" % MOD] = "Jelly Mould"

    def tooltip(sid, summary, c1, b1, c2, b2):
        key = "block.%s.%s" % (MOD, sid)
        L[key] = dict((s[0], s[1]) for s in CANDY_STATIONS)[sid]
        L[key + ".tooltip.summary"] = summary
        L[key + ".tooltip.condition1"], L[key + ".tooltip.behaviour1"] = c1, b1
        L[key + ".tooltip.condition2"], L[key + ".tooltip.behaviour2"] = c2, b2

    tooltip("cotton_candy_spinner", "A heated bowl that spins _Cotton Candy_.",
            "When it spins", "It needs _heat_ like the Brick Oven. A stick of floss takes 4 seconds at 16 RPM.",
            "When it is fed", "Funnels and arms feed the 3 slots and take the 3 outputs.")
    tooltip("taffy_puller", "Two arms that pull _Taffy_ and twist _Candy Canes_.",
            "When it pulls", "Caramel, Butter and a flavour make 3 taffy in 8 seconds at 16 RPM.",
            "When it is fed", "Funnels and arms feed the 3 slots and take the 3 outputs.")
    tooltip("rock_candy_crystallizer", "Grows _Rock Candy_ on a stick in sugar water.",
            "When it crystallizes", "250 mB of Water make 2 rock candy in 20 seconds at 16 RPM.",
            "When it is fed", "Pipes fill the 2000 mB water tank; funnels and arms feed the 3 slots.")
    tooltip("jawbreaker_drum", "A tumbling drum that coats _Jawbreakers_ layer by layer.",
            "When it tumbles", "Sugar and Purple Dye make 2 jawbreakers in 15 seconds at 16 RPM.",
            "When it is fed", "Funnels and arms feed the 3 slots and take the 3 outputs.")
    for kind, name in (("cotton_spinning", "Cotton Candy Spinning"), ("taffy_pulling", "Taffy Pulling"),
                       ("sugar_crystallizing", "Sugar Crystallizing"), ("candy_coating", "Candy Coating")):
        L["createevenmorerecipes.recipe." + kind] = name
    info = "createevenmorerecipes.info.culinary."
    L[info + "cotton_candy_spinner"] = ("Needs heat at its back or above. 2 Sugar with Pink Dye, Light Blue Dye or a Honey Bottle "
                                        "make Cotton Candy.")
    L[info + "taffy_puller"] = "Caramel, Butter and Vanilla Extract, Sweet Berries or Cocoa Powder make taffy; 2 Sugar and Mint make candy canes."
    L[info + "rock_candy_crystallizer"] = ("Water and Sugar. 2 Sugar and a Stick grow clear rock candy; 1 Sugar, a Stick and Sweet "
                                           "Berries or a Honey Bottle grow berry or amber.")
    L[info + "jawbreaker_drum"] = "2 Sugar and Purple Dye tumble into 2 jawbreakers."
    L[info + "candy_sweets"] = "A candy works sweet. It fits a Candy Jar, a Dessert Display Case and a Dessert Vending Machine."
    L[info + "gummy_worm_mould"] = "Used by the Chocolate Moulder, never used up: Sugar and 250 mB of Berry Juice make 3 Gummy Worms."
    L[info + "jelly_mould"] = "Used by the Chocolate Moulder, never used up: Sugar and 250 mB of Apple Juice make 2 Apple Jelly, with Grape Juice 2 Grape Gumdrops."
    write_lang(L)


def main():
    textures()
    models()
    recipes()
    tags()
    lang()
    print("Candy: %d sweets" % len(CANDY_DISHES))


if __name__ == "__main__":
    main()

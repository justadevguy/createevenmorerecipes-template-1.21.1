#!/usr/bin/env python3
"""The frozen parlour (culinary/frozen): the Gelato Freezer, Soft Serve Machine, Cone Iron and Ice Shaver, gelato, soft serve, cones,
shaved ice, ice cream sandwiches and bars (needs Pillow; a rerun leaves git status clean).

Usage (repo root): python3 tools/culinary/gen_culinary_frozen.py   (then gen_culinary_twins.py, gen_culinary_advancements.py,
gen_culinary_showpieces.py and tools/culinary2/gen_culinary2_dining.py)

Writes the textures, models, blockstates, loot tables, recipes (gelato_freezing / soft_serve / cone_baking / ice_shaving / enrobing /
crafting), the cone and frozen treat tags, pickaxe entries and lang. The table is culinary_frozen_table.py. Times are ticks at
16 RPM (gelato 200, sandwich 100, soft serve 60, cones 80, shaved ice 60), copied into the lang text below.
"""

import sys
from pathlib import Path

sys.path.insert(0, str(Path(__file__).resolve().parent))
from culinary_common import DATA, MOD, MODID_DATA, append_tag, asset, mod, write_json, write_lang  # noqa: E402
from culinary_frozen_table import FROZEN_DISHES, FROZEN_STATIONS, FROZEN_TREATS  # noqa: E402
from culinary_table import title  # noqa: E402
from gen_culinary_kitchen import processing, shaped, station_model  # noqa: E402
from gen_culinary_mithai import ball, faces, flat, fluid, image, rect, shade  # noqa: E402
from workshop_common import box, save_texture  # noqa: E402

# ---- Textures ------------------------------------------------------------------------------------------------------


def cone(img, colour, accent, top):
    for y in range(top, 16):
        w = max(0, (15 - y) // 2 + 1)
        rect(img, 8 - w, y, 7 + w, y, colour if y % 3 else accent)


def item_art(ident, shape, cols):
    base, accent = cols
    img = image()
    if shape == "gelato":
        ball(img, 7.5, 6, 4, base)
        rect(img, 3, 8, 12, 13, accent)
        rect(img, 3, 10, 12, 10, shade(base, 0.8))
    elif shape == "softserve":
        for y, w in ((2, 1), (3, 2), (4, 2), (5, 3), (6, 3), (7, 4), (8, 4)):
            rect(img, 8 - w, y, 7 + w, y, base if y % 2 else shade(base, 0.85))
        cone(img, accent, shade(accent, 0.75), 9)
    elif shape == "cone":
        cone(img, base, accent, 3)
        if ident == "chocolate_cone":
            rect(img, 1, 3, 14, 5, accent)
    elif shape == "shaved":
        ball(img, 7.5, 7, 5, accent)
        rect(img, 4, 3, 11, 6, base)
        rect(img, 2, 10, 13, 11, (170, 180, 196))
        rect(img, 4, 12, 11, 13, (140, 150, 168))
    elif shape == "sandwich":
        rect(img, 2, 4, 13, 6, accent)
        rect(img, 2, 7, 13, 9, base)
        rect(img, 2, 10, 13, 12, accent)
    else:  # stick
        rect(img, 4, 1, 11, 10, base)
        rect(img, 9, 1, 11, 3, accent)
        rect(img, 7, 11, 8, 15, (206, 170, 112))
    return img


METALS = {"gelato_freezer": (188, 214, 226), "soft_serve_machine": (222, 170, 186), "cone_iron": (84, 84, 94), "ice_shaver": (148, 196, 214)}


def station_texture(sid, face):
    base = METALS[sid]
    img = flat(base, len(sid))
    rect(img, 0, 0, 15, 1, shade(base, 1.25))
    rect(img, 0, 14, 15, 15, shade(base, 0.6))
    if face == "top":
        rect(img, 2, 2, 13, 13, shade(base, 0.7))
        if sid == "gelato_freezer":
            for x, c in ((3, (246, 232, 184)), (7, (214, 88, 130)), (11, (112, 68, 42))):
                rect(img, x, 3, x + 1, 12, c)
        elif sid == "cone_iron":
            for p in range(3, 13, 3):
                rect(img, p, 3, p, 12, (196, 140, 72))
                rect(img, 3, p, 12, p, (196, 140, 72))
        elif sid == "ice_shaver":
            ball(img, 7.5, 7.5, 4, (226, 246, 253))
        else:
            ball(img, 7.5, 7.5, 3, (250, 240, 208))
    else:
        for x in (2, 13):
            for y in (3, 11):
                img.putpixel((x, y), shade(base, 1.4) + (255,))
        if face == "front":
            rect(img, 4, 4, 11, 11, (54, 56, 70))
            if sid == "soft_serve_machine":
                for x, c in ((5, (250, 240, 208)), (9, (130, 80, 50))):
                    rect(img, x, 5, x + 1, 8, c)
            elif sid == "cone_iron":
                rect(img, 5, 9, 10, 10, (232, 116, 40))
            else:
                rect(img, 5, 6, 10, 7, (200, 232, 248))
    return img


def textures():
    for sid in METALS:
        for face in ("front", "side", "top"):
            save_texture("block/culinary/%s_%s" % (sid, face), station_texture(sid, face))
    for d in FROZEN_DISHES:
        save_texture("item/culinary/" + d[0], item_art(d[0], d[3], d[4]))


# ---- Models --------------------------------------------------------------------------------------------------------

STATION_BOXES = {
    "gelato_freezer": [([0, 3, 0], [16, 11, 16], "base"), ([1, 11, 1], [15, 13, 15], "tubs"), ([1, 13, 12], [15, 16, 15], "lid")],
    "soft_serve_machine": [([2, 3, 2], [14, 9, 14], "base"), ([3, 9, 6], [13, 16, 15], "tower"), ([5, 11, 3], [7, 13, 6], "tap"),
                           ([9, 11, 3], [11, 13, 6], "tap2")],
    "cone_iron": [([1, 3, 1], [15, 8, 15], "base"), ([2, 8, 2], [14, 10, 14], "lower"), ([2, 11, 2], [14, 13, 14], "upper"),
                  ([6, 13, 0], [10, 15, 4], "handle")],
    "ice_shaver": [([1, 3, 1], [15, 6, 15], "base"), ([2, 6, 11], [14, 16, 15], "back"), ([4, 12, 3], [12, 16, 11], "head"),
                   ([5, 6, 4], [11, 7, 10], "bowl")],
}


def models():
    for sid, boxes in STATION_BOXES.items():
        station_model(sid, [box(a, b, faces(), name=n) for a, b, n in boxes])
    for d in FROZEN_DISHES:
        asset("models/item/%s.json" % d[0], {"parent": "minecraft:item/generated", "textures": {"layer0": mod("item/culinary/" + d[0])}})


# ---- Recipes -------------------------------------------------------------------------------------------------------

def milk():
    return fluid("minecraft:milk", 250)


def recipes():
    for flavour, extra in (("vanilla", "vanilla_extract"), ("chocolate", "cocoa_powder"), ("stracciatella", "dark_chocolate_bar"),
                           ("berry", "m:sweet_berries"), ("matcha", "matcha_powder"), ("caramel", "caramel")):
        processing("gelato_freezing", flavour + "_gelato", ["m:sugar", extra], [(flavour + "_gelato", 2)], 200, fluid=milk())
    for flavour, biscuit in (("vanilla", "sugar_cookie"), ("chocolate", "chocolate_chip_cookie")):
        result = flavour + "_ice_cream_sandwich"
        processing("gelato_freezing", result, [biscuit, biscuit, flavour + "_ice_cream"], [(result, 1)], 100)
    cones = "#%s:ice_cream_cones" % MOD
    for flavour, extra in (("vanilla", ["m:sugar"]), ("chocolate", ["cocoa_powder"]), ("swirl", ["m:sugar", "cocoa_powder"]),
                           ("matcha", ["matcha_powder"])):
        result = flavour + "_soft_serve"
        processing("soft_serve", result, [cones] + extra, [(result, 1)], 60, fluid=milk())
    processing("cone_baking", "waffle_cone", ["c:dough", "m:sugar"], [("waffle_cone", 3)], 80, heat="heated")
    for name, topping in (("berry", "m:sweet_berries"), ("melon", "m:melon_slice"), ("caramel", "caramel"), ("matcha", "matcha_powder")):
        result = name + "_shaved_ice"
        processing("ice_shaving", result, ["m:ice", topping], [(result, 2)], 60)
    for result, centre, kind in (("chocolate_cone", "waffle_cone", "dark"), ("choc_ice", "vanilla_ice_cream", "milk"),
                                 ("berry_choc_bar", "berry_ice_cream", "ruby")):
        processing("enrobing", result, [centre], [(result, 1)], 60, fluid=fluid("tempered_%s_chocolate" % kind, 125))

    shaped("gelato_freezer", ["BFB", "TPT", "CLC"], {"B": "c:brass_sheet", "F": "c:fluid_tank", "T": "m:snow_block",
                                                     "P": "c:precision_mechanism", "C": "c:brass_casing", "L": "cold_plate"},
           "gelato_freezer")
    shaped("soft_serve_machine", ["FBF", "BPB", " L "], {"F": "c:fluid_tank", "B": "c:brass_sheet", "P": "c:precision_mechanism",
                                                         "L": "cold_plate"}, "soft_serve_machine")
    shaped("cone_iron", ["III", " M ", "ACA"], {"I": "m:iron_ingot", "M": "andesite_mechanism", "A": "c:andesite_alloy",
                                                "C": "c:andesite_casing"}, "cone_iron")
    shaped("ice_shaver", [" I ", "AMA", "CLC"], {"I": "m:iron_ingot", "A": "c:andesite_alloy", "M": "andesite_mechanism",
                                                 "C": "c:andesite_casing", "L": "cold_plate"}, "ice_shaver")


# ---- Tags and lang -------------------------------------------------------------------------------------------------

def tags():
    write_json(MODID_DATA / "tags/item/ice_cream_cones.json", {"values": [mod("waffle_cone"), mod("chocolate_cone")]})
    write_json(MODID_DATA / "tags/item/culinary_frozen_treats.json", {"values": [mod(t) for t in FROZEN_TREATS]})
    append_tag(DATA / "minecraft/tags/block/mineable/pickaxe.json", [mod(s[0]) for s in FROZEN_STATIONS])


def lang():
    L = {}
    for d in FROZEN_DISHES:
        L["item.%s.%s" % (MOD, d[0])] = title(d[0])
    L["effect.%s.refreshed" % MOD] = "Refreshed"

    def tooltip(sid, summary, c1, b1, c2, b2):
        key = "block.%s.%s" % (MOD, sid)
        L[key] = dict((s[0], s[1]) for s in FROZEN_STATIONS)[sid]
        L[key + ".tooltip.summary"] = summary
        L[key + ".tooltip.condition1"], L[key + ".tooltip.behaviour1"] = c1, b1
        L[key + ".tooltip.condition2"], L[key + ".tooltip.behaviour2"] = c2, b2

    tooltip("gelato_freezer", "A chilled counter that _churns gelato_ and packs ice cream sandwiches.",
            "When it freezes", "It needs a _Cold Plate_ beside it. Two gelato take 250 mB of Milk and 10 seconds at 16 RPM.",
            "When it is fed", "Pipes fill the 2000 mB milk tank; funnels and arms feed the 3 slots.")
    tooltip("soft_serve_machine", "Pulls _soft serve_ into a cone.",
            "When it pours", "It needs a _Cold Plate_ beside it. A cone takes 250 mB of Milk and 3 seconds at 16 RPM.",
            "When it is fed", "Pipes fill the 2000 mB milk tank; funnels and arms feed cones and flavours.")
    tooltip("cone_iron", "A hot iron that bakes _Waffle Cones_.",
            "When it bakes", "It needs _heat_ like the Brick Oven. Dough and Sugar make 3 cones in 4 seconds at 16 RPM.",
            "When it is fed", "Funnels and arms feed the 2 slots and take the 3 outputs.")
    tooltip("ice_shaver", "A spinning blade that turns ice into _shaved ice_.",
            "When it shaves", "It needs a _Cold Plate_ beside it. Ice and a topping make 2 in 3 seconds at 16 RPM.",
            "When it is fed", "Funnels and arms feed the 2 slots and take the 3 outputs.")
    for kind, name in (("gelato_freezing", "Gelato Freezing"), ("soft_serve", "Soft Serve"), ("cone_baking", "Cone Baking"),
                       ("ice_shaving", "Ice Shaving")):
        L["createevenmorerecipes.recipe." + kind] = name
    info = "createevenmorerecipes.info.culinary."
    L[info + "gelato_freezer"] = ("Needs a Cold Plate. 250 mB of Milk, Sugar and a flavour make 2 gelato: Vanilla Extract, Cocoa "
                                  "Powder, a Dark Chocolate Bar (stracciatella), Sweet Berries, Matcha Powder or Caramel. Two "
                                  "cookies around an ice cream make a sandwich, without Milk.")
    L[info + "soft_serve_machine"] = ("Needs a Cold Plate. A cone and 250 mB of Milk with Sugar (vanilla), Cocoa Powder "
                                      "(chocolate), both (swirl) or Matcha Powder.")
    L[info + "cone_iron"] = "Needs heat at its back or above. Dough and Sugar make 3 Waffle Cones; an Enrober dips them in dark chocolate."
    L[info + "ice_shaver"] = "Needs a Cold Plate. Ice with Sweet Berries, a Melon Slice, Caramel or Matcha Powder makes 2 shaved ice."
    L[info + "frozen_treats"] = ("Eating a frozen treat puts out fire and gives 30 seconds of Refreshed: fire on you goes out "
                                 "within half a second. An Enrober turns Vanilla Ice Cream into a Choc Ice and Berry Ice Cream "
                                 "into a Berry Choc Bar.")
    write_lang(L)


def main():
    textures()
    models()
    recipes()
    tags()
    lang()
    print("Frozen: %d foods" % len(FROZEN_DISHES))


if __name__ == "__main__":
    main()

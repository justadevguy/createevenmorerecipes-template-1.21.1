#!/usr/bin/env python3
"""Bean to bar (culinary/chocolate): the Cocoa Conche, Tempering Table and Chocolate Moulder, cocoa mass / butter / powder, the four
tempered chocolate fluids, the moulds, the bars and the four giant placeable bars (needs Pillow; a rerun leaves git status clean).

Usage (repo root): python3 tools/culinary/gen_culinary_chocolate.py   (then gen_culinary_core.py, gen_culinary_twins.py,
gen_culinary_advancements.py and tools/fluids/gen_fluid_textures.py)

Writes the textures, models, blockstates, loot tables, recipes (conching / chocolate_tempering / chocolate_moulding / tea_pressing /
compacting / cutting / crafting), the moulds tag, fluid tags, pickaxe entries and lang. The table is culinary_chocolate_table.py.
Times are ticks at 16 RPM (conching 200, tempering 200, a bar 100, a giant bar 300), copied into the lang text below.
"""

import sys
from pathlib import Path

sys.path.insert(0, str(Path(__file__).resolve().parent))
from culinary_common import ASSETS, DATA, MOD, MODID_DATA, append_tag, asset, mod, write_json, write_lang  # noqa: E402
from culinary_candy_table import CANDY_MOULDS  # noqa: E402
from culinary_chocolate_table import (BOX_ORDER, CHOCOLATE_DISHES, CHOCOLATE_FLUIDS, CHOCOLATE_INGREDIENTS,  # noqa: E402
                                      CHOCOLATE_STATIONS, CHOCOLATES, ENROBED, FILLED, GIANT_BARS, MOULDS, SCULPTURES,
                                      SCULPTURE_COLOURS)
from culinary_table import title  # noqa: E402
from gen_culinary_kitchen import RECIPES, ing, out, processing, shaped, station_model  # noqa: E402
from gen_culinary_mithai import ball, faces, flat, fluid, image, rect, shade  # noqa: E402
from workshop_common import box, save_texture  # noqa: E402

# Recipes that share a grid get their signature item back when this script exits (tools/recipe_variants.py).
sys.path.insert(0, str(Path(__file__).resolve().parents[1]))
import recipe_variants  # noqa: E402,F401

# ---- Textures ------------------------------------------------------------------------------------------------------


def item_art(shape, cols):
    base, accent = cols
    img = image()
    if shape == "bar":
        rect(img, 3, 2, 12, 13, shade(base, 0.55))
        for y in (3, 7, 11):
            for x in (4, 8):
                rect(img, x, y, x + 3, min(y + 2, 12), base)
                rect(img, x, y, x + 3, y, shade(base, 1.3))
    elif shape == "mass":
        rect(img, 3, 7, 12, 12, base)
        rect(img, 3, 7, 12, 7, shade(base, 1.35))
        rect(img, 3, 12, 12, 12, accent)
        for p in ((5, 9), (9, 10), (11, 8)):
            img.putpixel(p, accent + (255,))
    elif shape == "butter":
        rect(img, 2, 8, 13, 12, base)
        rect(img, 4, 6, 13, 7, shade(base, 1.08))
        rect(img, 2, 12, 13, 12, accent)
    elif shape == "powder":
        for y, w in enumerate((1, 2, 3, 5, 6, 7)):
            rect(img, 8 - w, 7 + y, 7 + w, 7 + y, base)
        for p in ((6, 10), (9, 11), (8, 8), (4, 12), (11, 12)):
            img.putpixel(p, accent + (255,))
    elif shape == "praline":
        ball(img, 7.5, 9, 5, base)
        rect(img, 5, 6, 10, 6, accent)
        rect(img, 6, 8, 9, 8, accent)
    elif shape == "enrobed":
        rect(img, 4, 5, 11, 12, accent)
        rect(img, 3, 4, 12, 8, base)
        for x, y in ((3, 9), (6, 9), (7, 10), (10, 9)):
            img.putpixel((x, y), base + (255,))
        rect(img, 4, 4, 11, 4, shade(base, 1.35))
    elif shape == "egg":
        for y, w in zip(range(3, 14), (1, 2, 3, 4, 4, 5, 5, 5, 4, 3, 1)):
            rect(img, 8 - w, y, 7 + w, y, base)
        for x in range(3, 13):
            img.putpixel((x, 8 + x % 2), accent + (255,))
    return img


def mould_art(giant, kind=None):
    steel, hole = (176, 186, 196), (92, 100, 110)
    img = image()
    rect(img, 2, 3, 13, 12, steel)
    rect(img, 2, 3, 13, 3, shade(steel, 1.25))
    rect(img, 2, 12, 13, 12, shade(steel, 0.65))
    if kind == "praline_mould":
        for x in (3, 7, 11):
            for y in (5, 9):
                rect(img, x, y, x + 1, y + 1, hole)
    elif kind == "egg_mould":
        ball(img, 7.5, 7.5, 3.5, hole)
    elif kind == "sculpture_mould":
        rect(img, 6, 4, 9, 11, hole)
        rect(img, 4, 8, 11, 11, hole)
    elif giant:
        rect(img, 4, 5, 11, 10, hole)
        rect(img, 7, 5, 8, 10, steel)
    else:
        for x in (4, 9):
            rect(img, x, 5, x + 2, 10, hole)
    return img


METALS = {"cocoa_conche": (150, 100, 70), "tempering_table": (214, 206, 196), "chocolate_moulder": (168, 176, 188), "enrober": (184, 150, 120)}
CHOC = (96, 54, 32)


def station_texture(sid, face):
    base = METALS[sid]
    img = flat(base, len(sid))
    rect(img, 0, 0, 15, 1, shade(base, 1.25))
    rect(img, 0, 14, 15, 15, shade(base, 0.6))
    if face == "top":
        rect(img, 2, 2, 13, 13, shade(base, 0.7))
        if sid == "enrober":
            rect(img, 3, 3, 12, 12, (110, 116, 126))
            for x in (4, 7, 10):
                rect(img, x, 3, x + 1, 12, CHOC)
        elif sid == "cocoa_conche":
            rect(img, 3, 3, 12, 12, CHOC)
            ball(img, 7.5, 7.5, 3, (132, 132, 140))
        elif sid == "tempering_table":
            rect(img, 3, 3, 12, 12, (232, 230, 226))
            for y in (5, 8, 10):
                rect(img, 4, y, 11, y, CHOC)
        else:
            for x in (3, 9):
                for y in (3, 9):
                    rect(img, x, y, x + 3, y + 3, CHOC)
    else:
        for x in (2, 13):
            for y in (3, 11):
                img.putpixel((x, y), shade(base, 1.4) + (255,))
        if face == "front":
            rect(img, 4, 5, 11, 11, (60, 44, 40))
            rect(img, 5, 8, 10, 10, CHOC)
    return img


def textures():
    for sid in METALS:
        for face in ("front", "side", "top"):
            save_texture("block/culinary/%s_%s" % (sid, face), station_texture(sid, face))
    for d in CHOCOLATE_DISHES:
        save_texture("item/culinary/" + d[0], item_art(d[3], d[4]))
    for ident, shape, cols, _ in CHOCOLATE_INGREDIENTS:
        save_texture("item/culinary/" + ident, item_art(shape, cols))
    save_texture("item/culinary/chocolate_bar_mould", mould_art(False))
    save_texture("item/culinary/giant_bar_mould", mould_art(True))
    for ident in ("praline_mould", "egg_mould", "sculpture_mould"):
        save_texture("item/culinary/" + ident, mould_art(False, ident))
    for ident, colour in SCULPTURE_COLOURS.items():
        save_texture("block/culinary/" + ident, flat(colour, 3))
        save_texture("block/culinary/%s_trim" % ident, flat(shade(colour, 1.2), 7))
    save_texture("block/culinary/assortment_box", flat((150, 34, 48), 4))
    save_texture("block/culinary/assortment_gold", flat((226, 184, 80), 6))
    save_texture("block/culinary/fondue_pot", flat((184, 100, 60), 9))
    for ident, (kind, _) in {"dark": ("dark", 0), "milk": ("milk", 0), "white": ("white", 0), "ruby": ("ruby", 0)}.items():
        colour = [f[2] for f in CHOCOLATE_FLUIDS if f[0] == "tempered_%s_chocolate" % ident][0]
        save_texture("block/culinary/fondue_" + ident, flat(tuple(int(colour[i:i + 2], 16) for i in (0, 2, 4)), 1))
    for d in CHOCOLATE_DISHES:
        if d[0] in BOX_ORDER:
            save_texture("block/culinary/box_" + d[0], flat(d[4][0], 8))
    for ident, (_, _, colour) in GIANT_BARS.items():
        save_texture("block/culinary/" + ident, flat(colour, 2))
        save_texture("block/culinary/%s_square" % ident, flat(shade(colour, 1.18), 5))


# ---- Models --------------------------------------------------------------------------------------------------------

STATION_BOXES = {
    "cocoa_conche": [([1, 3, 1], [15, 5, 15], "base"), ([0, 5, 0], [16, 11, 16], "trough"), ([3, 11, 3], [13, 13, 13], "lid"),
                     ([6, 13, 6], [10, 16, 10], "hub")],
    "tempering_table": [([1, 3, 1], [4, 11, 4], "leg"), ([12, 3, 1], [15, 11, 4], "leg"), ([1, 3, 12], [4, 11, 15], "leg"),
                        ([12, 3, 12], [15, 11, 15], "leg"), ([3, 5, 3], [13, 11, 13], "heater"), ([0, 11, 0], [16, 14, 16], "slab")],
    "enrober": [([1, 3, 1], [15, 7, 15], "base"), ([0, 7, 0], [16, 9, 16], "belt"), ([1, 9, 1], [3, 15, 3], "post"),
                ([13, 9, 1], [15, 15, 3], "post"), ([1, 9, 13], [3, 15, 15], "post"), ([13, 9, 13], [15, 15, 15], "post"),
                ([1, 13, 5], [15, 16, 11], "curtain")],
    "chocolate_moulder": [([1, 3, 1], [15, 6, 15], "base"), ([2, 6, 2], [14, 9, 14], "tray"), ([1, 9, 1], [4, 15, 4], "post"),
                          ([12, 9, 12], [15, 15, 15], "post"), ([3, 13, 3], [13, 16, 13], "hopper")],
}


def bar_elements(ident, bites):
    elements = []
    for col in range(bites, 7):
        x = 1 + 2 * col
        elements.append(box([x, 0, 2], [x + 2, 2, 14], faces("#bar", "#bar", "#bar"), name="square"))
        for z0 in (2.5, 6.5, 10.5):
            elements.append(box([x + 0.25, 2, z0], [x + 1.75, 3, z0 + 3], faces("#top", "#top", "#top"), name="stud"))
    return elements


def loot(ident, conditions):
    write_json(MODID_DATA / ("loot_table/blocks/%s.json" % ident), {
        "type": "minecraft:block",
        "pools": [{"rolls": 1.0, "bonus_rolls": 0.0, "entries": [{"type": "minecraft:item", "name": mod(ident)}],
                   "conditions": conditions}],
        "random_sequence": mod("blocks/" + ident)})


def block_model(path, textures_, elements):
    asset("models/block/%s.json" % path, {"parent": "minecraft:block/block", "textures": textures_, "elements": elements})


def drop_self(ident):
    loot(ident, [{"condition": "minecraft:survives_explosion"}])


def sculpture_boxes(ident):
    a, b = faces("#main", "#main", "#main"), faces("#trim", "#trim", "#trim")
    base = [([3, 0, 3], [13, 2, 13], b)]
    figure = {
        "chocolate_bunny": [([5, 2, 5], [11, 8, 12], a), ([5, 7, 3], [11, 11, 8], a), ([5, 11, 5], [7, 15, 6], b),
                            ([9, 11, 5], [11, 15, 6], b), ([7, 4, 12], [9, 6, 13], b)],
        "chocolate_swan": [([5, 2, 5], [11, 6, 13], a), ([7, 6, 4], [9, 13, 6], a), ([7, 12, 3], [9, 14, 5], a),
                           ([7, 12, 2], [9, 13, 3], b), ([4, 4, 7], [5, 8, 13], b), ([11, 4, 7], [12, 8, 13], b)],
        "chocolate_castle": [([5, 2, 5], [11, 8, 11], a), ([3, 2, 3], [6, 11, 6], a), ([10, 2, 3], [13, 11, 6], a),
                             ([3, 2, 10], [6, 11, 13], a), ([10, 2, 10], [13, 11, 13], a), ([4, 11, 4], [5, 13, 5], b),
                             ([11, 11, 4], [12, 13, 5], b), ([4, 11, 11], [5, 13, 12], b), ([11, 11, 11], [12, 13, 12], b)],
        "chocolate_heart": [([7, 2, 7], [9, 5, 9], a), ([5, 5, 7], [11, 8, 9], a), ([3, 8, 7], [13, 11, 9], a),
                            ([4, 11, 7], [7, 13, 9], b), ([9, 11, 7], [12, 13, 9], b)],
    }[ident]
    return [box(f, t, tex) for f, t, tex in base + figure]


def chocolatier_models():
    for ident in SCULPTURES:
        tex_ = {"main": mod("block/culinary/" + ident), "trim": mod("block/culinary/%s_trim" % ident),
                "particle": mod("block/culinary/" + ident)}
        block_model(ident + "/block", tex_, sculpture_boxes(ident))
        asset("blockstates/%s.json" % ident, {"variants": {
            "facing=" + facing: dict({"model": mod("block/%s/block" % ident)}, **({"y": y} if y else {}))
            for facing, y in (("north", 0), ("east", 90), ("south", 180), ("west", 270))}})
        asset("models/item/%s.json" % ident, {"parent": mod("block/%s/block" % ident)})
        drop_self(ident)

    ident = "chocolate_assortment_box"
    gold = faces("#gold", "#gold", "#gold")
    for bites in range(7):
        tex_ = {"box": mod("block/culinary/assortment_box"), "gold": mod("block/culinary/assortment_gold"),
                "particle": mod("block/culinary/assortment_box")}
        elements = [box([1, 0, 2], [15, 1, 14], faces("#box", "#box", "#box")), box([1, 1, 2], [15, 3, 3], gold),
                    box([1, 1, 13], [15, 3, 14], gold), box([1, 1, 3], [2, 3, 13], gold), box([14, 1, 3], [15, 3, 13], gold)]
        for col in range(bites, 7):
            tex_["c%d" % col] = mod("block/culinary/box_" + BOX_ORDER[col])
            piece = faces("#c%d" % col, "#c%d" % col, "#c%d" % col)
            x = 2 + 12 * col / 7
            for z in (4, 9):
                elements.append(box([round(x + 0.2, 2), 1, z], [round(x + 1.5, 2), 4, z + 3], piece))
        block_model("%s/bites%d" % (ident, bites), tex_, elements)
    asset("blockstates/%s.json" % ident, {"variants": {"bites=%d" % b: {"model": mod("block/%s/bites%d" % (ident, b))}
                                                      for b in range(7)}})
    asset("models/item/%s.json" % ident, {"parent": mod("block/%s/bites0" % ident)})
    loot(ident, [{"condition": "minecraft:block_state_property", "block": mod(ident), "properties": {"bites": "0"}},
                 {"condition": "minecraft:survives_explosion"}])

    ident = "chocolate_fondue_pot"
    pot = faces("#pot", "#pot", "#pot")
    body = [box([2, 1, 2], [14, 3, 14], pot), box([2, 3, 2], [14, 8, 4], pot), box([2, 3, 12], [14, 8, 14], pot),
            box([2, 3, 4], [4, 8, 12], pot), box([12, 3, 4], [14, 8, 12], pot), box([3, 0, 3], [5, 1, 5], pot),
            box([11, 0, 3], [13, 1, 5], pot), box([3, 0, 11], [5, 1, 13], pot), box([11, 0, 11], [13, 1, 13], pot)]
    tex_ = {"pot": mod("block/culinary/fondue_pot"), "particle": mod("block/culinary/fondue_pot")}
    block_model(ident + "/empty", tex_, body)
    variants = {}
    for kind in ("dark", "milk", "white", "ruby"):
        for height, name_ in ((4, "low"), (6, "half"), (7, "full")):
            block_model("%s/%s_%s" % (ident, kind, name_), dict(tex_, choc=mod("block/culinary/fondue_" + kind)),
                        body + [box([4, 3, 4], [12, height, 12], faces("#choc", "#choc", "#choc"))])
        for dips in range(9):
            name_ = "empty" if dips == 0 else "%s_%s" % (kind, "low" if dips <= 2 else "half" if dips <= 5 else "full")
            variants["dips=%d,flavour=%s" % (dips, kind)] = {"model": mod("block/%s/%s" % (ident, name_))}
    asset("blockstates/%s.json" % ident, {"variants": variants})
    asset("models/item/%s.json" % ident, {"parent": mod("block/%s/empty" % ident)})
    drop_self(ident)


def models():
    chocolatier_models()
    for sid, boxes in STATION_BOXES.items():
        station_model(sid, [box(a, b, faces(), name=n) for a, b, n in boxes])
    for ident in GIANT_BARS:
        bar, top = mod("block/culinary/" + ident), mod("block/culinary/%s_square" % ident)
        for bites in range(7):
            asset("models/block/%s/bites%d.json" % (ident, bites),
                  {"parent": "minecraft:block/block", "textures": {"bar": bar, "top": top, "particle": bar},
                   "elements": bar_elements(ident, bites)})
        asset("blockstates/%s.json" % ident, {"variants": {"bites=%d" % b: {"model": mod("block/%s/bites%d" % (ident, b))}
                                                          for b in range(7)}})
        asset("models/item/%s.json" % ident, {"parent": mod("block/%s/bites0" % ident)})
        loot(ident, [{"condition": "minecraft:block_state_property", "block": mod(ident), "properties": {"bites": "0"}},
                     {"condition": "minecraft:survives_explosion"}])
    for ident in [d[0] for d in CHOCOLATE_DISHES] + [i[0] for i in CHOCOLATE_INGREDIENTS] + MOULDS:
        asset("models/item/%s.json" % ident, {"parent": "minecraft:item/generated", "textures": {"layer0": mod("item/culinary/" + ident)}})


# ---- Recipes -------------------------------------------------------------------------------------------------------

def milk():
    return fluid("minecraft:milk", 250)


def tempering(name, ingredients, mb, extra=None):
    recipe = {"type": mod("chocolate_tempering"), "heat_requirement": "heated", "processing_time": 200,
              "ingredients": [ing(i) for i in ingredients] + ([extra] if extra else []),
              "results": [{"amount": mb, "id": mod("tempered_%s_chocolate" % name)}]}
    write_json(RECIPES / ("chocolate_tempering/culinary/tempered_%s_chocolate.json" % name), recipe)


def moulding(result, mould, fluid_id, mb, time):
    processing("chocolate_moulding", result, [mould], [(result, 1)], time, fluid=fluid(fluid_id, mb))


def chocolate(kind, mb):
    return fluid("tempered_%s_chocolate" % kind, mb)


def chocolatier_recipes():
    for result, (filling, kind) in FILLED.items():
        processing("chocolate_moulding", result, ["praline_mould", filling], [(result, 2)], 100, fluid=chocolate(kind, 250))
    for result, (centre, kind) in ENROBED.items():
        processing("enrobing", result, [centre], [(result, 1)], 60, fluid=chocolate(kind, 125))
    processing("chocolate_moulding", "chocolate_surprise_egg", ["egg_mould", "m:sugar"], [("chocolate_surprise_egg", 1)], 100,
               fluid=chocolate("milk", 250))
    for result, kind in SCULPTURES.items():
        processing("chocolate_moulding", result, ["sculpture_mould"], [(result, 1)], 200, fluid=chocolate(kind, 1000))
    # the sculpture recipes share one mould; the Moulder picks by the chocolate in its tank
    shaped("enrober", ["B B", "TPT", "CMC"], {"B": "c:brass_sheet", "T": "c:fluid_tank", "P": "c:precision_mechanism",
                                              "C": "c:brass_casing", "M": "m:dried_kelp"}, "enrober")
    shaped("praline_mould", ["AAA", "AAA"], {"A": "c:andesite_alloy"}, "praline_mould")
    shaped("egg_mould", [" A ", "A A", " A "], {"A": "c:andesite_alloy"}, "egg_mould")
    shaped("sculpture_mould", ["AAA", "A A", "AAA"], {"A": "c:andesite_alloy"}, "sculpture_mould")
    shaped("chocolate_fondue_pot", ["C C", "CCC", " S "], {"C": "m:copper_ingot", "S": "m:campfire"}, "chocolate_fondue_pot")
    write_json(RECIPES / "crafting/culinary/chocolate_assortment_box.json", {
        "type": "minecraft:crafting_shapeless", "category": "misc",
        "ingredients": [ing(i) for i in BOX_ORDER] + [ing("m:paper"), ing("m:red_dye")],
        "result": {"count": 1, "id": mod("chocolate_assortment_box")}})


# prize, weight, most of it
PRIZES = [("hard_candy", 10, 3), ("lollipop", 8, 2), ("gummy_bears", 8, 3), ("toffee", 6, 2), ("m:cookie", 8, 4),
          ("m:firework_rocket", 3, 2), ("m:red_dye", 3, 2), ("m:lapis_lazuli", 1, 1), ("m:name_tag", 1, 1)]


def prizes():
    entries = [{"type": "minecraft:item", "name": "minecraft:" + n[2:] if n.startswith("m:") else mod(n), "weight": w,
                "functions": [{"function": "minecraft:set_count", "count": {"type": "minecraft:uniform", "min": 1, "max": m}}]}
               for n, w, m in PRIZES]
    write_json(MODID_DATA / "loot_table/gameplay/surprise_egg.json", {
        "type": "minecraft:gift", "pools": [{"rolls": 1.0, "bonus_rolls": 0.0, "entries": entries}],
        "random_sequence": mod("gameplay/surprise_egg")})


def recipes():
    chocolatier_recipes()
    processing("conching", "cocoa_mass_from_beans", ["m:cocoa_beans"] * 2, [("cocoa_mass", 1)], 200)
    processing("conching", "cocoa_mass_from_nibs", ["cocoa_nibs"] * 2, [("cocoa_mass", 2)], 200)
    write_json(RECIPES / "compacting/culinary/cocoa_butter.json", {
        "type": "create:compacting", "ingredients": [ing("cocoa_mass")] * 2,
        "results": [out("cocoa_butter", 2), out("cocoa_powder", 2)]})
    tempering("dark", ["cocoa_mass", "cocoa_butter", "m:sugar"], 1000)
    tempering("milk", ["cocoa_mass", "cocoa_butter", "m:sugar"], 1250, milk())
    tempering("white", ["cocoa_butter", "cocoa_butter", "m:sugar"], 1000, milk())
    tempering("ruby", ["cocoa_butter", "m:sugar", "m:sweet_berries"], 1000, milk())
    for f in CHOCOLATE_FLUIDS:
        moulding(f[9], "chocolate_bar_mould", f[0], 250, 100)
    for ident, (fluid_id, square, _) in GIANT_BARS.items():
        moulding(ident, "giant_bar_mould", fluid_id, 1750, 300)
        write_json(RECIPES / ("cutting/culinary/%s.json" % ident), {
            "type": "create:cutting", "ingredients": [ing(ident)], "processing_time": 50, "results": [out(square, 7)]})
    processing("tea_pressing", "hot_chocolate_from_powder", ["cocoa_powder", "m:sugar"], [], 100, heat="heated", fluid=milk())
    path = RECIPES / "tea_pressing/culinary/hot_chocolate_from_powder.json"
    import json
    recipe = json.loads(path.read_text(encoding="utf-8"))
    recipe["results"] = [{"amount": 250, "id": mod("hot_chocolate")}]
    write_json(path, recipe)

    shaped("cocoa_conche", ["S S", "SCS", "AMA"], {"S": "m:stone", "C": "m:cauldron", "A": "c:andesite_casing",
                                                   "M": "andesite_mechanism"}, "cocoa_conche")
    shaped("tempering_table", ["QQQ", "CPC", "BTB"], {"Q": "m:smooth_stone_slab", "C": "m:copper_ingot",
                                                      "P": "c:precision_mechanism", "B": "c:brass_sheet",
                                                      "T": "c:fluid_tank"}, "tempering_table")
    shaped("chocolate_moulder", ["A A", "ATA", "CMC"], {"A": "c:andesite_alloy", "T": "c:fluid_tank",
                                                        "C": "c:andesite_casing", "M": "andesite_mechanism"}, "chocolate_moulder")
    shaped("chocolate_bar_mould", ["A A", "AAA"], {"A": "c:andesite_alloy"}, "chocolate_bar_mould")
    shaped("giant_bar_mould", ["A A", "A A", "AAA"], {"A": "c:andesite_alloy"}, "giant_bar_mould")


# ---- Tags and lang -------------------------------------------------------------------------------------------------

def tags():
    write_json(MODID_DATA / "tags/item/culinary_chocolates.json", {"values": [mod(c) for c in CHOCOLATES]})
    append_tag(DATA / "minecraft/tags/block/mineable/pickaxe.json", [mod("chocolate_fondue_pot")])
    prizes()
    write_json(MODID_DATA / "tags/item/chocolate_moulds.json", {"values": [mod(m) for m in MOULDS + CANDY_MOULDS]})
    append_tag(DATA / "minecraft/tags/block/mineable/pickaxe.json", [mod(s[0]) for s in CHOCOLATE_STATIONS])
    for f in CHOCOLATE_FLUIDS:
        append_tag(MODID_DATA / "tags/fluid/viscous.json", [mod(f[0]), mod("flowing_" + f[0])])
        append_tag(MODID_DATA / "tags/item/fluid_expansion_buckets.json", [mod(f[0] + "_bucket")])


def lang():
    L = {}
    for d in CHOCOLATE_DISHES:
        L["item.%s.%s" % (MOD, d[0])] = title(d[0])
    for ident, _, _, how in CHOCOLATE_INGREDIENTS:
        L["item.%s.%s" % (MOD, ident)] = title(ident)
        L["item.%s.%s.tooltip.summary" % (MOD, ident)] = "A chocolate ingredient. " + how
    for f in CHOCOLATE_FLUIDS:
        for prefix in ("fluid_type", "fluid"):
            L["%s.%s.%s" % (prefix, MOD, f[0])] = f[6]
        L["item.%s.%s_bucket" % (MOD, f[0])] = f[6] + " Bucket"
        L["createevenmorerecipes.info.fluids." + f[0]] = "%s. Made by: %s. Used by: %s." % (f[6], f[7], f[8])
    for ident, name in (("chocolate_bar_mould", "Chocolate Bar Mould"), ("giant_bar_mould", "Giant Bar Mould"), ("praline_mould", "Praline Mould"),
                        ("egg_mould", "Egg Mould"), ("sculpture_mould", "Sculpture Mould")):
        L["item.%s.%s" % (MOD, ident)] = name
        L["item.%s.%s.tooltip.summary" % (MOD, ident)] = "Put it in a _Chocolate Moulder_. It is never used up."
    for ident in GIANT_BARS:
        L["block.%s.%s" % (MOD, ident)] = title(ident)
        L["block.%s.%s.tooltip.summary" % (MOD, ident)] = ("Seven squares of chocolate: eat one with an empty hand or cut one off "
                                                          "with a _Cake Knife_.")

    for ident in SCULPTURES:
        L["block.%s.%s" % (MOD, ident)] = title(ident)
        L["block.%s.%s.tooltip.summary" % (MOD, ident)] = "A chocolate figure to set out. Decoration only."
    for ident, summary in (("chocolate_assortment_box", "Seven different chocolates: eat one with an empty hand or lift one out "
                                                        "with a _Cake Knife_."),
                           ("chocolate_fondue_pot", "Pour in a bucket of _tempered chocolate_, then dip food by hand: 8 dips a "
                                                    "bucket, the same treats as the _Enrober_.")):
        L["block.%s.%s" % (MOD, ident)] = title(ident)
        L["block.%s.%s.tooltip.summary" % (MOD, ident)] = summary
    L["effect.%s.chocolate_bliss" % MOD] = "Chocolate Bliss"

    def tooltip(sid, summary, c1, b1, c2, b2):
        key = "block.%s.%s" % (MOD, sid)
        L[key] = dict((s[0], s[1]) for s in CHOCOLATE_STATIONS)[sid]
        L[key + ".tooltip.summary"] = summary
        L[key + ".tooltip.condition1"], L[key + ".tooltip.behaviour1"] = c1, b1
        L[key + ".tooltip.condition2"], L[key + ".tooltip.behaviour2"] = c2, b2

    tooltip("cocoa_conche", "A stone trough that _grinds_ cocoa into cocoa mass.",
            "When it grinds", "At 16 RPM a batch takes 10 seconds. Cocoa Nibs give twice as much as raw Cocoa Beans.",
            "When it is fed", "Funnels and arms feed the 2 slots and take the 3 outputs.")
    tooltip("tempering_table", "A heated stone slab that _tempers_ chocolate and pours it into its tank.",
            "When it tempers", "It needs _heat_ like the Brick Oven. Cocoa Mass, Cocoa Butter and Sugar make Dark Chocolate; add "
                               "Milk for Milk Chocolate.",
            "When it is fed", "Pipes fill the milk tank and drain the chocolate; funnels and arms feed the 3 slots.")
    tooltip("chocolate_moulder", "Sets tempered chocolate into bars in a _mould_.",
            "When it sets", "A bar takes 250 mB and 5 seconds, a giant bar 1750 mB and 15 seconds. The mould stays in.",
            "When it is fed", "Pipes fill the 2000 mB chocolate tank; put one kind of mould in the slots.")
    tooltip("enrober", "A belt under a _curtain_ of chocolate.", "When it coats",
            "Each item takes 125 mB of tempered chocolate and 3 seconds at 16 RPM.",
            "When it is fed", "Pipes fill the 2000 mB chocolate tank; funnels and arms feed the 2 slots.")
    L["createevenmorerecipes.recipe.enrobing"] = "Enrobing"
    L["createevenmorerecipes.recipe.conching"] = "Conching"
    L["createevenmorerecipes.recipe.chocolate_tempering"] = "Tempering"
    L["createevenmorerecipes.recipe.chocolate_moulding"] = "Chocolate Moulding"
    info = "createevenmorerecipes.info.culinary."
    L[info + "cocoa_conche"] = ("Grinds 2 Cocoa Beans into 1 Cocoa Mass, or 2 Cocoa Nibs into 2 Cocoa Mass. Press 2 Cocoa Mass in "
                                "a Basin for 2 Cocoa Butter and 2 Cocoa Powder.")
    L[info + "tempering_table"] = ("Needs heat at its back or above. Dark: Cocoa Mass + Cocoa Butter + Sugar (1000 mB). Milk: the "
                                   "same with 250 mB of Milk (1250 mB). White: 2 Cocoa Butter + Sugar + Milk (1000 mB). Ruby: Cocoa "
                                   "Butter + Sugar + Sweet Berries + Milk (1000 mB).")
    L[info + "chocolate_moulder"] = ("Sets tempered chocolate. The Chocolate Bar Mould makes one bar from 250 mB, the Giant Bar Mould "
                                     "one giant bar from 1750 mB. The mould is never used up; keep only one kind of mould in it.")
    L[info + "bean_to_bar"] = ("Bean to bar: grind cocoa in a Cocoa Conche, press the mass for butter, temper it on a Tempering Table "
                               "and set it in a Chocolate Moulder. Milk Chocolate is the Chocolate Bar. A giant bar is placed and "
                               "eaten or cut square by square, seven bars in all.")
    L[info + "enrober"] = ("Coats one item in 125 mB of tempered chocolate. Dark: Marshmallow or Toffee. Milk: Shortbread. "
                           "Ruby: Apple. Chocolate treats give 30 seconds of Chocolate Bliss (+1 Luck, 2 more blocks of safe fall).")
    L[info + "pralines"] = ("The Praline Mould, a filling and 250 mB make 2 pralines: Toffee or Honeycomb with Milk, Sweet Berries "
                            "with Dark, Matcha Powder with White. Craft 4 pralines and 3 coated treats with Paper and Red Dye into "
                            "an Assortment Box.")
    L[info + "chocolate_surprise_egg"] = ("Moulded in the Egg Mould from Sugar and 250 mB of Milk Chocolate. Eating it also gives "
                                          "one small prize.")
    L[info + "chocolate_sculptures"] = ("The Sculpture Mould takes 1000 mB: Milk makes a Bunny, White a Swan, Dark a Castle, "
                                        "Ruby a Heart.")
    L[info + "chocolate_fondue_pot"] = ("Use a bucket of tempered chocolate on it, then use a Marshmallow, Toffee, Shortbread or "
                                        "Apple on it. A bucket is 8 dips; breaking the pot loses the rest.")
    write_lang(L)


def main():
    textures()
    models()
    recipes()
    tags()
    lang()
    print("Chocolate: %d foods, %d ingredients" % (len(CHOCOLATE_DISHES), len(CHOCOLATE_INGREDIENTS)))


if __name__ == "__main__":
    main()

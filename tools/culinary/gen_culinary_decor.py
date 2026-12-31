#!/usr/bin/env python3
"""Culinary chat 5, dining decor and pantry (plus the four baker decor blocks of Bakery chat 4): assets, recipes, lang and the generated Java shape table.

DINING DECOR: twelve decorative blocks (Dining Table, Dining Chair, Bar Stool, Bistro Table, Plate Setting, Bakery Counter, Market
Stall, Striped Awning and, from Bakery chat 4, Bread Basket, Baker's Rack, Flour Sack, Pastry Shelf). Each is a list of boxes (x0,y0,z0,x1,y1,z1 in 1/16 blocks, authored facing NORTH) with a texture key. The same
boxes feed the model (`models/block/culinary/decor/<id>.json`, UV worked out per face) AND the collision / selection shape: this script
writes `culinary/decor/DiningPieces.java` (never hand-edit it) and `DiningBlock` builds its VoxelShapes from it, so model and shape
cannot drift. Facing pieces get a blockstate with y 0/90/180/270; the others a single variant.

PANTRY: the Pantry Cabinet (orientable cube, GUI) and the Food Display Case (glass case) of `culinary/pantry/Pantry.java`: textures,
models, blockstates, loot tables, recipes and lang.

Writes: textures `textures/block/culinary/decor/*.png` (PIL), models, blockstates, item models, loot tables, `recipe/crafting/culinary/decor/`,
the pickaxe / axe entries and the lang. Run it with the other culinary generators (no ordering needs). A rerun leaves git status clean.
"""

import random
import sys
from pathlib import Path

from PIL import Image

sys.path.insert(0, str(Path(__file__).resolve().parent))
from culinary_common import ASSETS, MOD, MODID_DATA, ROOT, append_tag, asset, mod, write_json, write_lang  # noqa: E402

TEX = ASSETS / "textures/block/culinary/decor"
PICKAXE = ROOT / "src/main/resources/data/minecraft/tags/block/mineable/pickaxe.json"
AXE = ROOT / "src/main/resources/data/minecraft/tags/block/mineable/axe.json"
JAVA = ROOT / "src/main/java/com/more_recipes/even_more_recipes/culinary/decor/DiningPieces.java"

GLASS = "minecraft:block/glass"

# id: (name, facing, ceramic, boxes[(x0,y0,z0,x1,y1,z1,texture key)], blurb)
PIECES = {
    "dining_table": ("Dining Table", False, False, [
        (0, 13, 0, 16, 16, 16, "wood"),
        (1, 0, 1, 3, 13, 3, "dark"), (13, 0, 1, 15, 13, 3, "dark"), (1, 0, 13, 3, 13, 15, "dark"), (13, 0, 13, 15, 13, 15, "dark")],
        "A wooden table for the dining room."),
    "dining_chair": ("Dining Chair", True, False, [
        (3, 8, 3, 13, 10, 13, "wood"),
        (3, 0, 3, 5, 8, 5, "dark"), (11, 0, 3, 13, 8, 5, "dark"), (3, 0, 11, 5, 8, 13, "dark"), (11, 0, 11, 13, 8, 13, "dark"),
        (3, 10, 11, 5, 16, 13, "dark"), (11, 10, 11, 13, 16, 13, "dark"), (5, 11, 11.5, 11, 15, 12.5, "wood")],
        "A chair; its back is on the side away from where you looked when you placed it."),
    "bar_stool": ("Bar Stool", False, False, [
        (3, 12, 3, 13, 14, 13, "cloth"), (3, 11, 3, 13, 12, 13, "dark"),
        (7, 1, 7, 9, 11, 9, "dark"), (4, 0, 4, 12, 1, 12, "dark")],
        "A round-topped stool with a gingham cushion."),
    "bistro_table": ("Bistro Table", False, False, [
        (1, 13, 1, 15, 14, 15, "cloth"), (0, 12, 0, 16, 13, 16, "dark"),
        (7, 1, 7, 9, 12, 9, "dark"), (4, 0, 4, 12, 1, 12, "dark")],
        "A small table with a gingham cloth."),
    "plate_setting": ("Plate Setting", False, True, [
        (4, 0, 4, 12, 1, 12, "ceramic"), (5, 1, 5, 11, 1.5, 11, "plate"),
        (1.5, 0, 4, 3.5, 0.5, 12, "cloth"), (12.5, 0, 4, 13.5, 0.5, 12, "dark")],
        "A plate, a napkin and cutlery, laid out for a meal."),
    "bakery_counter": ("Bakery Counter", True, False, [
        (0, 0, 0, 16, 9, 16, "wood"), (0, 9, 0, 16, 10, 16, "ceramic"),
        (1, 10, 3, 15, 16, 14, "glass"), (0, 9, 15, 16, 16, 16, "wood")],
        "A shop counter with a glass display on top."),
    "market_stall": ("Market Stall", True, False, [
        (1, 0, 2, 15, 6, 14, "wood"), (0, 6, 1, 16, 8, 15, "cloth"),
        (0, 8, 1, 2, 12, 3, "dark"), (14, 8, 1, 16, 12, 3, "dark"), (0, 8, 13, 2, 14, 15, "dark"), (14, 8, 13, 16, 14, 15, "dark"),
        (0, 14, 4, 16, 16, 16, "stripes"), (0, 12, 0, 16, 14, 4, "stripes")],
        "A stall with a striped awning that slopes down towards the front."),
    "striped_awning": ("Striped Awning", True, False, [
        (0, 13, 11, 16, 16, 16, "stripes"), (0, 11, 6, 16, 14, 11, "stripes"), (0, 9, 1, 16, 12, 6, "stripes"),
        (0, 7, 0, 16, 9, 1, "stripes")],
        "A stepped, striped shop awning; it slopes down away from the wall."),
    # Bakery chat 4: the baker decor set (a bread basket, a rack, a sack of flour and a pastry shelf)
    "bread_basket": ("Bread Basket", False, False, [
        (2, 0, 3, 14, 5, 13, "wicker"), (3, 5, 4, 13, 6, 12, "bread"), (3, 6, 5, 8, 7, 11, "bread"),
        (2, 5, 7, 3, 10, 9, "wicker"), (13, 5, 7, 14, 10, 9, "wicker"), (2, 10, 7, 14, 11, 9, "wicker")],
        "A wicker basket heaped with loaves."),
    "bakers_rack": ("Baker's Rack", False, False, [
        (1, 0, 1, 3, 16, 3, "dark"), (13, 0, 1, 15, 16, 3, "dark"), (1, 0, 13, 3, 16, 15, "dark"), (13, 0, 13, 15, 16, 15, "dark"),
        (3, 2, 2, 13, 3, 14, "wood"), (3, 7, 2, 13, 8, 14, "wood"), (3, 12, 2, 13, 13, 14, "wood"),
        (4, 3, 4, 8, 5, 8, "bread"), (9, 3, 8, 12, 4, 12, "bread"), (4, 8, 8, 9, 10, 12, "bread"), (9, 8, 4, 12, 9, 7, "bread"),
        (5, 13, 5, 11, 15, 11, "bread")],
        "A tall rack of trays loaded with fresh bread."),
    "flour_sack": ("Flour Sack", False, False, [
        (3, 0, 3, 13, 11, 13, "sack"), (4, 11, 4, 12, 13, 12, "sack"), (5, 13, 5, 11, 14, 11, "sack"), (4, 12, 4, 12, 12.5, 12, "dark")],
        "A plump sack of flour with its neck tied shut."),
    "pastry_shelf": ("Pastry Shelf", True, False, [
        (0, 0, 0, 16, 2, 16, "wood"), (0, 2, 13, 16, 16, 16, "wood"), (0, 7, 3, 16, 8, 13, "wood"), (0, 12, 3, 16, 13, 13, "wood"),
        (0, 2, 3, 1, 12, 13, "dark"), (15, 2, 3, 16, 12, 13, "dark"),
        (2, 2, 5, 7, 5, 11, "bread"), (9, 2, 5, 14, 4, 11, "stripes"), (2, 8, 5, 6, 10, 9, "bread"), (8, 8, 6, 14, 10, 11, "ceramic")],
        "A shop shelf of trays and plates for pastries; its back is on the wall side."),
}
BAKER_PIECES = ("bread_basket", "bakers_rack", "flour_sack", "pastry_shelf")

# recipes: id -> (count, pattern, key) or shapeless list
PLANKS = {"tag": "minecraft:planks"}
RECIPES = {
    "dining_table": (1, ["PPP", "S S", "S S"], {"P": PLANKS, "S": {"item": "minecraft:stick"}}),
    "dining_chair": (2, ["P  ", "PPP", "S S"], {"P": PLANKS, "S": {"item": "minecraft:stick"}}),
    "bar_stool": (2, ["WWW", " S ", "SSS"], {"W": {"item": "minecraft:white_wool"}, "S": {"item": "minecraft:stick"}}),
    "bistro_table": (2, ["RWR", " S ", "SSS"], {"R": {"item": "minecraft:red_wool"}, "W": {"item": "minecraft:white_wool"},
                                                "S": {"item": "minecraft:stick"}}),
    "plate_setting": (1, None, [{"item": MOD + ":dinner_plate"}, {"item": "minecraft:stick"}, {"item": "minecraft:paper"}]),
    "bakery_counter": (1, ["GGG", "TTT", "PPP"], {"G": {"item": "minecraft:glass"}, "T": {"item": "minecraft:white_terracotta"}, "P": PLANKS}),
    "market_stall": (1, ["RWR", "S S", "PPP"], {"R": {"item": "minecraft:red_wool"}, "W": {"item": "minecraft:white_wool"},
                                                "S": {"item": "minecraft:stick"}, "P": PLANKS}),
    "striped_awning": (3, ["RWR"], {"R": {"item": "minecraft:red_wool"}, "W": {"item": "minecraft:white_wool"}}),
    "bread_basket": (1, ["W W", "WWW"], {"W": {"item": "minecraft:wheat"}}),
    "bakers_rack": (1, ["SPS", "SPS", "SPS"], {"S": {"item": "minecraft:stick"}, "P": PLANKS}),
    "flour_sack": (1, None, [{"item": "create:wheat_flour"}, {"item": "create:wheat_flour"}, {"item": "minecraft:white_wool"},
                             {"item": "minecraft:string"}]),
    "pastry_shelf": (1, ["PPP", "D D", "PPP"], {"P": PLANKS, "D": {"item": MOD + ":dinner_plate"}}),
    "pantry_cabinet": (1, ["PPP", "DCD", "PPP"], {"P": PLANKS, "D": {"item": MOD + ":dinner_plate"}, "C": {"item": "minecraft:chest"}}),
    "food_display_case": (1, ["GGG", "D D", "PPP"], {"G": {"item": "minecraft:glass"}, "D": {"item": MOD + ":dinner_plate"}, "P": PLANKS}),
}


# ---- Textures ---------------------------------------------------------------------------------------------------------

def img():
    return Image.new("RGBA", (16, 16), (0, 0, 0, 0))


def px(im, x, y, c):
    if 0 <= x < 16 and 0 <= y < 16:
        im.putpixel((x, y), tuple(c[:3]) + (255,))


def shade(c, f):
    return tuple(max(0, min(255, round(v * f))) for v in c[:3])


def planks(base, name, line):
    im, rnd = img(), random.Random(name)
    for y in range(16):
        for x in range(16):
            f = 0.94 + rnd.random() * 0.12
            c = shade(base, f)
            if y % 4 == 3:
                c = shade(base, line)
            px(im, x, y, c)
    for y in (0, 4, 8, 12):  # plank ends
        px(im, (y * 5) % 16, y + 1, shade(base, 0.8))
        px(im, (y * 5) % 16, y + 2, shade(base, 0.8))
    return im


def cloth():
    im = img()
    red, pink, white = (198, 46, 44), (226, 150, 144), (240, 234, 224)
    for y in range(16):
        for x in range(16):
            a, b = (x // 4) % 2, (y // 4) % 2
            px(im, x, y, pink if a and b else (red if a or b else white))
            if (x + y) % 4 == 0:
                px(im, x, y, shade(im.getpixel((x, y)), 0.95))
    return im


def ceramic():
    im, rnd = img(), random.Random("ceramic")
    for y in range(16):
        for x in range(16):
            c = (238, 237, 230)
            if x % 8 == 0 or y % 8 == 0:
                c = (208, 206, 198)
            px(im, x, y, shade(c, 0.97 + rnd.random() * 0.05))
    return im


def stripes():
    im = img()
    for y in range(16):
        for x in range(16):
            band = (x // 4) % 2
            c = (190, 40, 40) if band == 0 else (242, 238, 228)
            if x % 4 == 0:
                c = shade(c, 0.88)
            if y % 8 == 7:
                c = shade(c, 0.92)
            px(im, x, y, c)
    return im


def plate():
    im = img()
    for y in range(16):
        for x in range(16):
            d = ((x - 7.5) ** 2 + (y - 7.5) ** 2) ** 0.5
            c = (250, 248, 240) if d < 6.5 else (232, 230, 220)
            if 5.2 < d < 6.5:
                c = (214, 190, 120)
            px(im, x, y, c)
    return im


def cabinet_front():
    im = planks((176, 134, 84), "pantry_front", 0.82)
    edge, door = (110, 76, 42), (150, 112, 68)
    for i in range(16):
        for c in ((i, 0), (i, 15), (0, i), (15, i)):
            px(im, c[0], c[1], edge)
    for y in range(2, 14):
        px(im, 7, y, shade(edge, 0.8))
        px(im, 8, y, edge)
    for x0 in (2, 9):  # two raised door panels
        for x in range(x0, x0 + 5):
            for y in (3, 12):
                px(im, x, y, shade(door, 0.8))
        for y in range(3, 13):
            for x in (x0, x0 + 4):
                px(im, x, y, shade(door, 0.8))
    for y in (7, 8, 9):  # brass handles
        px(im, 6, y, (230, 188, 80))
        px(im, 9, y, (230, 188, 80))
    return im


def wicker():
    im = img()
    for y in range(16):
        for x in range(16):
            weave = ((x // 2 + y // 2) % 2 == 0)
            c = (196, 150, 84) if weave else (166, 122, 64)
            if x % 2 == 0 and weave:
                c = shade(c, 1.1)
            if y % 4 == 3:
                c = shade(c, 0.86)
            px(im, x, y, c)
    return im


def sack():
    im, rnd = img(), random.Random("sack")
    for y in range(16):
        for x in range(16):
            c = (232, 218, 188)
            if (x + y) % 5 == 0:
                c = shade(c, 0.9)
            if (x * 3 + y * 7) % 11 == 0:
                c = (250, 248, 240)  # flour dust
            px(im, x, y, shade(c, 0.97 + rnd.random() * 0.06))
    return im


def bread():
    im, rnd = img(), random.Random("bread")
    for y in range(16):
        for x in range(16):
            c = (206, 146, 72)
            if y % 5 == 2 or (x + y) % 7 == 0:
                c = (232, 186, 112)  # scored crust
            if y % 8 >= 6:
                c = shade(c, 0.82)
            px(im, x, y, shade(c, 0.95 + rnd.random() * 0.1))
    return im


def save(name, im):
    TEX.mkdir(parents=True, exist_ok=True)
    im.save(TEX / (name + ".png"))


def textures():
    save("dining_wood", planks((196, 152, 96), "wood", 0.84))
    save("dining_dark", planks((96, 62, 40), "dark", 0.8))
    save("dining_cloth", cloth())
    save("dining_ceramic", ceramic())
    save("dining_stripes", stripes())
    save("dining_plate", plate())
    save("dining_wicker", wicker())
    save("dining_sack", sack())
    save("dining_bread", bread())
    save("pantry_cabinet_front", cabinet_front())
    save("pantry_cabinet_side", planks((176, 134, 84), "pantry_side", 0.84))
    save("pantry_cabinet_top", planks((196, 152, 96), "pantry_top", 0.86))


TEXTURE_OF = {"wood": "dining_wood", "dark": "dining_dark", "cloth": "dining_cloth", "ceramic": "dining_ceramic",
              "stripes": "dining_stripes", "plate": "dining_plate", "wicker": "dining_wicker", "sack": "dining_sack",
              "bread": "dining_bread"}


def tex_ref(key):
    return GLASS if key == "glass" else mod("block/culinary/decor/" + TEXTURE_OF[key])


# ---- Models -----------------------------------------------------------------------------------------------------------

def fmt(v):
    return int(v) if float(v) == int(v) else v


def faces(x0, y0, z0, x1, y1, z1, key):
    ref = "#" + key
    return {
        "north": {"uv": [16 - x1, 16 - y1, 16 - x0, 16 - y0], "texture": ref},
        "south": {"uv": [x0, 16 - y1, x1, 16 - y0], "texture": ref},
        "east": {"uv": [16 - z1, 16 - y1, 16 - z0, 16 - y0], "texture": ref},
        "west": {"uv": [z0, 16 - y1, z1, 16 - y0], "texture": ref},
        "up": {"uv": [x0, z0, x1, z1], "texture": ref},
        "down": {"uv": [x0, 16 - z1, x1, 16 - z0], "texture": ref},
    }


def element(box):
    x0, y0, z0, x1, y1, z1, key = box
    return {"from": [fmt(x0), fmt(y0), fmt(z0)], "to": [fmt(x1), fmt(y1), fmt(z1)], "faces": faces(*[fmt(v) for v in box[:6]], key)}


def model(elements_boxes, particle_key):
    keys = sorted({b[-1] for b in elements_boxes})
    model = {"parent": "minecraft:block/block", "textures": {k: tex_ref(k) for k in keys}, "elements": [element(b) for b in elements_boxes]}
    model["textures"]["particle"] = tex_ref(particle_key)
    if "glass" in keys:
        model["render_type"] = "minecraft:cutout"
    return model


def facing_state(model_id):
    return {"variants": {"facing=%s" % f: ({"model": model_id} if y == 0 else {"model": model_id, "y": y})
                         for f, y in (("north", 0), ("east", 90), ("south", 180), ("west", 270))}}


def survives():
    return [{"condition": "minecraft:survives_explosion"}]


def loot(block):
    write_json(MODID_DATA / ("loot_table/blocks/%s.json" % block), {
        "type": "minecraft:block", "random_sequence": mod("blocks/%s" % block),
        "pools": [{"rolls": 1.0, "bonus_rolls": 0.0, "conditions": survives(),
                   "entries": [{"type": "minecraft:item", "name": mod(block)}]}]})


def assets():
    for pid, (name, facing, ceramic_flag, boxes, _) in PIECES.items():
        write_json(ASSETS / ("models/block/culinary/decor/%s.json" % pid), model(boxes, boxes[0][-1]))
        model_id = mod("block/culinary/decor/" + pid)
        asset("blockstates/%s.json" % pid, facing_state(model_id) if facing else {"variants": {"": {"model": model_id}}})
        asset("models/item/%s.json" % pid, {"parent": model_id})
        loot(pid)
    # pantry cabinet: the orientable cube
    asset("models/block/culinary/decor/pantry_cabinet.json", {
        "parent": "minecraft:block/orientable",
        "textures": {"front": mod("block/culinary/decor/pantry_cabinet_front"), "side": mod("block/culinary/decor/pantry_cabinet_side"),
                     "top": mod("block/culinary/decor/pantry_cabinet_top")}})
    asset("blockstates/pantry_cabinet.json", facing_state(mod("block/culinary/decor/pantry_cabinet")))
    asset("models/item/pantry_cabinet.json", {"parent": mod("block/culinary/decor/pantry_cabinet")})
    loot("pantry_cabinet")
    # food display case: wood base, plate, glass box with a frame ring on top
    case = [(0, 0, 0, 16, 3, 16, "wood"), (1, 3, 1, 15, 3.5, 15, "ceramic"), (1, 3.5, 1, 15, 12, 15, "glass"),
            (0, 12, 0, 16, 14, 2, "wood"), (0, 12, 14, 16, 14, 16, "wood"), (0, 12, 2, 2, 14, 14, "wood"), (14, 12, 2, 16, 14, 14, "wood")]
    write_json(ASSETS / "models/block/culinary/decor/food_display_case.json", model(case, "wood"))
    asset("blockstates/food_display_case.json", {"variants": {"": {"model": mod("block/culinary/decor/food_display_case")}}})
    asset("models/item/food_display_case.json", {"parent": mod("block/culinary/decor/food_display_case")})
    loot("food_display_case")


# ---- Recipes ----------------------------------------------------------------------------------------------------------

def recipes():
    for rid, (count, pattern, key) in RECIPES.items():
        if pattern is None:
            data = {"type": "minecraft:crafting_shapeless", "category": "misc", "ingredients": key,
                    "result": {"count": count, "id": mod(rid)}}
        else:
            data = {"type": "minecraft:crafting_shaped", "category": "misc", "pattern": pattern, "key": key,
                    "result": {"count": count, "id": mod(rid)}}
        write_json(MODID_DATA / ("recipe/crafting/culinary/decor/%s.json" % rid), data)


# ---- Java -------------------------------------------------------------------------------------------------------------

def java():
    lines = []
    for pid, (name, facing, ceramic_flag, boxes, _) in PIECES.items():
        rows = ",\n".join("            {%s}" % ", ".join(str(fmt(v)) for v in b[:6]) for b in boxes)
        lines.append('        new Piece("%s", %s, %s, new double[][] {\n%s})' % (
            pid, str(facing).lower(), str(ceramic_flag).lower(), rows))
    text = '''package com.more_recipes.even_more_recipes.culinary.decor;

import java.util.List;

/**
 * GENERATED by tools/culinary/gen_culinary_decor.py (never hand-edit): the boxes of the dining decor, in 1/16 blocks, facing north.
 * The same boxes are the models, so the collision shape and the picture cannot drift. {@code facing} pieces get a facing property.
 */
public final class DiningPieces {

    /** One piece: its block id, whether it faces, whether it breaks like ceramic (pickaxe, stone sound), and its boxes (x0,y0,z0,x1,y1,z1). */
    public record Piece(String id, boolean facing, boolean ceramic, double[][] boxes) {}

    public static final List<Piece> ALL = List.of(
%s);

    private DiningPieces() {}
}
''' % ",\n".join(lines)
    JAVA.parent.mkdir(parents=True, exist_ok=True)
    JAVA.write_text(text, encoding="utf-8")


# ---- Lang -------------------------------------------------------------------------------------------------------------

def lang():
    entries = {}
    for pid, (name, facing, ceramic_flag, boxes, blurb) in PIECES.items():
        key = "block.%s.%s" % (MOD, pid)
        entries[key] = name
        entries[key + ".tooltip.summary"] = "%s _Decoration only_: it has no recipe use and nothing sits on it." % blurb
        entries[key + ".tooltip.condition1"] = "When placed"
        entries[key + ".tooltip.behaviour1"] = ("It faces away from you." if facing else "It stands on any block.") + (
            " Part of the baker decor set." if pid in BAKER_PIECES else " Part of the dining decor set.")
    entries["createevenmorerecipes.info.culinary.dining_decor"] = (
        "The dining decor set: Dining Table, Dining Chair, Bar Stool, Bistro Table, Plate Setting, Bakery Counter, Market Stall and "
        "Striped Awning. Pure decoration made from planks, sticks, wool, glass and terracotta (the Plate Setting uses a Dinner Plate): "
        "the chairs and stools cannot be sat on. The baker decor set adds a Bread Basket (wheat), a Baker's Rack (sticks and planks), a "
        "Flour Sack (Wheat Flour, wool and string) and a Pastry Shelf (planks and Dinner Plates).")
    key = "block.%s.pantry_cabinet" % MOD
    entries[key] = "Pantry Cabinet"
    entries[key + ".tooltip.summary"] = "A cabinet with a GUI for _food_ (36 slots; anything edible, kitchen ingredients, drinks and spices)."
    entries[key + ".tooltip.condition1"] = "When used"
    entries[key + ".tooltip.behaviour1"] = "Right click to open it. Hoppers and pipes fill and empty it; a comparator reads how full it is."
    key = "block.%s.food_display_case" % MOD
    entries[key] = "Food Display Case"
    entries[key + ".tooltip.summary"] = "A glass case that shows up to _four foods_, one per slot, on a plate."
    entries[key + ".tooltip.condition1"] = "When used"
    entries[key + ".tooltip.behaviour1"] = ("Right click with a food to put one in, with an empty hand to take the last one out. "
                                            "Hoppers and pipes work too.")
    entries["createevenmorerecipes.info.culinary.pantry_cabinet"] = (
        "Stores 36 stacks of food and nothing else: anything with a food value, plus items of the Culinary tags (ingredients such as "
        "flour and dough, drinks, spices). Right click for the GUI; hoppers, pipes and chutes reach it from every side, and a comparator "
        "reads how full it is. A Display Link shows its used slots and item count. Breaking it drops everything.")
    entries["createevenmorerecipes.info.culinary.food_display_case"] = (
        "Shows up to four foods lying on a plate under glass. Right click with a food to put one in (one per slot), with an empty hand "
        "to take the last one out. Hoppers and pipes can fill and empty it, and a comparator reads how many slots are used. It takes "
        "the same foods as the Pantry Cabinet.")
    entries["createevenmorerecipes.display_source.pantry"] = "Pantry Cabinet"
    entries["createevenmorerecipes.display_source.pantry.fill"] = "Pantry: %s/%s slots, %s items"
    write_lang(entries)


def main():
    textures()
    assets()
    recipes()
    java()
    append_tag(AXE, [mod(p) for p, v in PIECES.items() if not v[2]] + [mod("pantry_cabinet"), mod("food_display_case")])
    append_tag(PICKAXE, [mod(p) for p, v in PIECES.items() if v[2]])
    lang()
    print("ok: %d dining pieces, the Pantry Cabinet and the Food Display Case" % len(PIECES))


if __name__ == "__main__":
    main()

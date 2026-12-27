#!/usr/bin/env python3
"""Trades update (Workshop Machines), chat 5 (food, forest and fowl): six Andesite-tier Workshop-base benches - the Cane Crusher
(sugar, Bagasse, paper), the Silage Clamp (Silage from Chaff, Bran and Kelp), the Sap Boiler (Tree Sap to Maple Sugar), the Dovecote
(Feathers, Eggs and Pigeon Droppings from seed), the Flour Bolter (White Flour and Bran from Wheat Flour) and the Fish Weir (fish for bait)
- plus a Hay Baler sink (Silage Bale), crafting sinks (White Flour to Bread, Maple Sugar to Sugar, the storage blocks), compost and fuel
entries and four decor blocks. Writes textures (Pillow, seeded), models, blockstates, loot, every recipe, tags, lang and the
advancements `trades/`. Never hand-edit what it writes. A rerun leaves git status clean.

Usage (from the repo root): python3 tools/trades/gen_trades_forage.py   (after gen_trades_fibre.py / _leather.py / _clay.py / _farm.py)
Numbers below are quoted in lang, JEI and the guide and mirrored by `trades/forage/Foragecraft.java`: change both.
"""

import json
import random
import sys
from pathlib import Path

HERE = Path(__file__).resolve().parent
sys.path.insert(0, str(HERE))
sys.path.insert(0, str(HERE.parent / "frontier"))
sys.path.insert(0, str(HERE.parent / "workshop"))
from trades_common import (ASSETS, DATA, MOD, MODID_DATA, append_tag, asset, build_advancements, fluid, item, mod,  # noqa: E402
                           processing, recipe, result, write_json, write_lang)
import gen_tanning as tan  # noqa: E402
import gen_andesite_decor as dec  # noqa: E402
from workshop_common import box  # noqa: E402
from gen_trades_leather import box_block, canvas, fill, put, save, shade  # noqa: E402
from gen_trades_farm import bale_side, bale_top  # noqa: E402

# Recipes that share a grid get their signature item back when this script exits (tools/recipe_variants.py).
sys.path.insert(0, str(Path(__file__).resolve().parents[1]))
import recipe_variants  # noqa: E402,F401

# ---- The numbers (quoted in lang, JEI and the guide) -------------------------------------------------------------------
STRESS, HEAVY_STRESS = 4, 6  # SU per RPM (Foragecraft: the Cane Crusher is heavy)
# Cane Crusher (2000 mB water tank): id -> (inputs [(item, count)], [(result id, count)], water mB, ticks)
CRUSH_WATER = 50
CANE = {
    "sugar": ([("minecraft:sugar_cane", 3)], [("minecraft:sugar", 4), ("bagasse", 1)], CRUSH_WATER, 80),
    "paper": ([("bagasse", 4)], [("minecraft:paper", 3)], CRUSH_WATER, 60),
    "bagasse_from_bamboo": ([("minecraft:bamboo", 4)], [("bagasse", 1)], 0, 60),
}
# Silage Clamp (2000 mB water tank)
SILAGE_WATER = 100
SILAGE = {
    "silage_from_chaff": ([("chaff", 6)], [("silage", 4)], SILAGE_WATER, 200),
    "silage_from_bran": ([("bran", 6)], [("silage", 4)], SILAGE_WATER, 200),
    "silage_from_kelp": ([("minecraft:kelp", 6)], [("silage", 4)], SILAGE_WATER, 200),
}
# Sap Boiler (4000 mB of Tree Sap)
SAP = {
    "maple_sugar": ([("bagasse", 1)], [("maple_sugar", 2)], 500, 200),
    "maple_sugar_charcoal": ([("minecraft:charcoal", 1)], [("maple_sugar", 3)], 500, 300),
}
# Dovecote (1000 mB water tank)
DOVE_WATER = 50
DOVE = {
    "feathers_from_wheat_seeds": ([("minecraft:wheat_seeds", 4)], [("minecraft:feather", 2), ("pigeon_droppings", 1)], DOVE_WATER, 200),
    "eggs_from_beetroot_seeds": ([("minecraft:beetroot_seeds", 4)], [("minecraft:egg", 1), ("pigeon_droppings", 1)], DOVE_WATER, 200),
    "squab_run_from_fodder": ([("fodder", 2)], [("minecraft:feather", 2), ("minecraft:egg", 1)], DOVE_WATER, 250),
}
# Flour Bolter (no tank)
BOLT = {
    "white_flour": ([("create:wheat_flour", 2)], [("white_flour", 1), ("bran", 1)], 0, 80),
}
# Fish Weir (4000 mB water tank): the bait is the input
WEIR_WATER = 200
WEIR = {
    "cod_from_chaff": ([("chaff", 2)], [("minecraft:cod", 1)], WEIR_WATER, 400),
    "salmon_from_bran": ([("bran", 2)], [("minecraft:salmon", 1)], WEIR_WATER, 400),
    "tropical_fish_from_kelp": ([("minecraft:kelp", 3)], [("minecraft:tropical_fish", 1)], WEIR_WATER, 400),
    "catch_from_silage": ([("silage", 2)], [("minecraft:cod", 1), ("minecraft:salmon", 1)], 300, 500),
}
# Crafting: 3 White Flour -> 2 Bread (vanilla: 3 Wheat -> 1 Bread; White Flour costs 2 Wheat Flour per 1)
BREAD_FLOUR, BREAD_OUT = 3, 2
# Hay Baler sink (generator-owned): 6 Silage -> Silage Bale, 100 ticks
SILAGE_BALE_COUNT, SILAGE_BALE_TICKS = 6, 80
# Compost chances (the Composter Drum reads the data map) and furnace fuel (ticks)
COMPOST = {"bagasse": 0.3, "silage": 0.5, "bran": 0.3, "pigeon_droppings": 0.5}
FUEL = {"bagasse": 200, "bagasse_block": 1800}

ITEMS = ["bagasse", "maple_sugar", "silage", "white_flour", "bran", "pigeon_droppings"]
MACHINES = ["cane_crusher", "silage_clamp", "sap_boiler", "dovecote", "flour_bolter", "fish_weir"]
DECOR = ["silage_bale", "bagasse_block", "maple_sugar_block", "weir_stakes"]
BLOCKS = MACHINES + DECOR

TEX = ASSETS / "textures"


# ---- Pixel art -------------------------------------------------------------------------------------------------------------

def bagasse_item():
    img = canvas()
    rnd = random.Random(1001)
    for _ in range(90):                                   # a tangle of crushed cane fibre
        x, y = rnd.randint(2, 13), rnd.randint(4, 13)
        if (x - 7.5) ** 2 / 38 + (y - 8.5) ** 2 / 22 <= 1:
            put(img, [(x, y), (x + 1, y)], shade(rnd.choice([(196, 176, 118), (170, 150, 96), (214, 198, 140)]), rnd.uniform(0.9, 1.08)))
    return img


def maple_sugar_item():
    img = canvas()
    rnd = random.Random(1002)
    for cx, cy in ((5, 9), (10, 8), (7, 5)):              # three amber crystal lumps
        for y in range(-2, 3):
            for x in range(-2, 3):
                if abs(x) + abs(y) <= 3:
                    put(img, [(cx + x, cy + y)], shade((206, 128, 44), 1 + rnd.uniform(-0.12, 0.12) + (0.12 if x + y < 0 else 0)))
    return img


def silage_item():
    img = canvas()
    rnd = random.Random(1003)
    for _ in range(75):                                   # damp green-brown fermented fodder
        x, y = rnd.randint(2, 13), rnd.randint(5, 13)
        if (x - 7.5) ** 2 / 36 + (y - 9.5) ** 2 / 16 <= 1:
            put(img, [(x, y), (x + 1, y)], shade(rnd.choice([(108, 130, 56), (140, 140, 66), (88, 108, 48)]), rnd.uniform(0.85, 1.05)))
    return img


def white_flour_item():
    img = canvas()
    rnd = random.Random(1004)
    for y in range(6, 14):                                # a mound of fine white flour
        half = 1 + (y - 6) * 0.8
        for x in range(16):
            if abs(x - 7.5) <= half:
                put(img, [(x, y)], shade((246, 244, 236), 1 + rnd.uniform(-0.04, 0.02)))
    put(img, [(7, 5), (8, 5)], (236, 234, 224))
    return img


def bran_item():
    img = canvas()
    rnd = random.Random(1005)
    for _ in range(40):                                   # brown husk flakes
        x, y = rnd.randint(2, 13), rnd.randint(4, 13)
        put(img, [(x, y), (x + 1, y)], shade(rnd.choice([(176, 128, 72), (150, 106, 58), (196, 150, 92)]), rnd.uniform(0.9, 1.1)))
    return img


def droppings_item():
    img = canvas()
    rnd = random.Random(1006)
    for _ in range(60):                                   # a grey-and-white splatter
        x, y = rnd.randint(3, 12), rnd.randint(6, 12)
        if (x - 7.5) ** 2 / 24 + (y - 9) ** 2 / 9 <= 1:
            put(img, [(x, y)], shade(rnd.choice([(214, 212, 204), (150, 146, 138), (236, 234, 226)]), rnd.uniform(0.9, 1.05)))
    return img


def bagasse_tex():
    img = fill((190, 170, 112), 1010, 0.09)
    rnd = random.Random(1011)
    for _ in range(40):
        put(img, [(rnd.randint(0, 15), rnd.randint(0, 15))], shade((150, 130, 82), rnd.uniform(0.9, 1.1)))
    return img


def sugar_block_tex():
    img = fill((204, 130, 50), 1012, 0.08)
    for k in range(16):
        put(img, [(k, 0), (k, 15), (0, k), (15, k)], (170, 100, 36))
    rnd = random.Random(1013)
    for _ in range(14):
        put(img, [(rnd.randint(2, 13), rnd.randint(2, 13))], (236, 176, 96))
    return img


def silage_tex():
    return fill((106, 124, 54), 1014, 0.06)


def textures():
    save("item/trades/bagasse", bagasse_item())
    save("item/trades/maple_sugar", maple_sugar_item())
    save("item/trades/silage", silage_item())
    save("item/trades/white_flour", white_flour_item())
    save("item/trades/bran", bran_item())
    save("item/trades/pigeon_droppings", droppings_item())
    save("block/trades/silage_bale", bale_side((112, 136, 62), (84, 100, 48), 1020))
    save("block/trades/silage_bale_top", bale_top((120, 144, 70), (84, 100, 48), 1022))
    save("block/trades/bagasse_block", bagasse_tex())
    save("block/trades/maple_sugar_block", sugar_block_tex())
    save("block/trades/silage_fill", silage_tex())


# ---- Models, blockstates, loot ----------------------------------------------------------------------------------------------

def item_models():
    for i in ITEMS:
        asset("models/item/%s.json" % i, {"parent": "minecraft:item/generated", "textures": {"layer0": mod("item/trades/" + i)}})


def cube(bid, tex_id):
    dec.model("block/" + bid, {"parent": "minecraft:block/cube_all", "textures": {"all": tex_id}})
    dec.blockstate(bid, {"variants": {"": {"model": dec.mdl(bid)}}})
    dec.item_model(bid, dec.mdl(bid))
    dec.loot(bid)


def decor_assets():
    bale = "silage_bale"                                  # a rotated pillar like the vanilla hay block
    side, end = mod("block/trades/" + bale), mod("block/trades/%s_top" % bale)
    dec.model("block/" + bale, {"parent": "minecraft:block/cube_column", "textures": {"end": end, "side": side}})
    dec.model("block/%s_horizontal" % bale, {"parent": "minecraft:block/cube_column_horizontal", "textures": {"end": end, "side": side}})
    dec.blockstate(bale, {"variants": {"axis=y": {"model": dec.mdl(bale)},
                                       "axis=z": {"model": dec.mdl(bale + "_horizontal"), "x": 90},
                                       "axis=x": {"model": dec.mdl(bale + "_horizontal"), "x": 90, "y": 90}}})
    dec.item_model(bale, dec.mdl(bale))
    dec.loot(bale)
    cube("bagasse_block", mod("block/trades/bagasse_block"))
    cube("maple_sugar_block", mod("block/trades/maple_sugar_block"))
    # Weir Stakes: a row of tall stakes tied with a cross rope rail
    stakes = [box([1 + 3 * k, 0, 2 + (k % 2) * 8], [3 + 3 * k, 14, 4 + (k % 2) * 8], "#w", name="stake_%d" % k) for k in range(5)]
    box_block("weir_stakes", stakes + [box([1, 8, 3], [14, 9, 4], "#r", name="rail_a"), box([1, 6, 11], [14, 7, 12], "#r", name="rail_b")],
              {"w": "minecraft:block/spruce_log", "r": "minecraft:block/hay_block_side", "particle": "minecraft:block/spruce_log"})
    for m in MACHINES:
        tan.loot_table(m)


# ---- Machines --------------------------------------------------------------------------------------------------------------

def tex(wood, log, extra=None):
    t = {"casing": "create:block/andesite_casing", "wood": "minecraft:block/" + wood, "log": "minecraft:block/" + log,
         "iron": "minecraft:block/iron_block", "axis": "create:block/axis", "axis_top": "create:block/axis_top",
         "hay": "minecraft:block/hay_block_side", "stone": "minecraft:block/smooth_stone", "dark": "minecraft:block/dark_oak_planks",
         "cane": "minecraft:block/bamboo_stalk", "silage": mod("block/trades/silage_fill"), "copper": "minecraft:block/copper_block",
         "sap": "minecraft:block/honey_block_top", "white": "minecraft:block/white_terracotta", "roof": "minecraft:block/terracotta",
         "flour": "minecraft:block/snow", "cloth": "minecraft:block/white_wool", "water": "minecraft:block/light_blue_terracotta",
         "particle": "minecraft:block/" + wood}
    t.update(extra or {})
    return t


def plinth():
    return box([0, 0, 0], [16, 3, 16], "#casing", name="plinth")


def legs(top=8, tag="wood"):
    return [box([1, 3, 1], [3, top, 3], "#" + tag, name="leg_a"), box([13, 3, 1], [15, top, 3], "#" + tag, name="leg_b"),
            box([1, 3, 13], [3, top, 15], "#" + tag, name="leg_c"), box([13, 3, 13], [15, top, 15], "#" + tag, name="leg_d")]


def walls(y0, y1, key, name):
    return [box([1, y0, 1], [15, y1, 2], "#" + key, name=name + "_n"), box([1, y0, 14], [15, y1, 15], "#" + key, name=name + "_s"),
            box([1, y0, 2], [2, y1, 14], "#" + key, name=name + "_w"), box([14, y0, 2], [15, y1, 14], "#" + key, name=name + "_e")]


def crusher_frame():
    return [plinth(), box([1, 3, 1], [15, 4, 15], "#wood", name="floor")] + walls(4, 9, "wood", "trough") + [
        box([2, 4, 2], [14, 6, 14], "#cane", name="cane_bed"),
        box([1, 9, 6], [3, 15, 10], "#log", name="post_a"), box([13, 9, 6], [15, 15, 10], "#log", name="post_b"),
        box([0, 14, 5], [16, 16, 11], "#log", name="beam")]


def crusher_rollers():
    return [tan.shaft([6, 3, 6], [10, 14, 10]),
            box([2, 6, 3], [6, 11, 13], "#iron", name="roller_a"), box([10, 6, 3], [14, 11, 13], "#iron", name="roller_b"),
            box([6, 8, 7], [10, 9, 9], "#log", name="yoke")]


def clamp_frame():
    return [plinth()] + walls(3, 12, "wood", "pit") + [
        box([2, 3, 2], [14, 10, 14], "#silage", name="silage"), box([1, 12, 1], [15, 13, 15], "#dark", name="cover"),
        box([2, 13, 2], [5, 15, 5], "#stone", name="ballast_a"), box([11, 13, 11], [14, 15, 14], "#stone", name="ballast_b")]


def clamp_screw():
    return [tan.shaft([6, 3, 6], [10, 15, 10]),
            box([3, 13, 7], [13, 14, 9], "#log", name="bar"), box([6, 10, 6], [10, 13, 10], "#iron", name="collar")]


def boiler_frame():
    return [plinth()] + legs(5, "stone") + walls(5, 11, "copper", "pan") + [
        box([2, 5, 2], [14, 9, 14], "#sap", name="sap"), box([11, 11, 11], [15, 16, 15], "#stone", name="chimney"),
        box([0, 11, 0], [16, 12, 2], "#copper", name="rim_n"), box([0, 11, 14], [16, 12, 16], "#copper", name="rim_s"),
        box([12, 4, 6], [16, 7, 10], "#log", name="spile")]


def boiler_paddle():
    return [tan.shaft([6, 3, 6], [10, 14, 10]),
            box([3, 8, 7.5], [13, 9.5, 8.5], "#log", name="paddle_x"), box([7.5, 8, 3], [8.5, 9.5, 13], "#log", name="paddle_z")]


def dove_frame():
    return [plinth(), box([1, 3, 1], [15, 4, 15], "#wood", name="floor")] + walls(4, 9, "white", "loft") + [
        box([1, 9, 1], [3, 15, 3], "#log", name="post_a"), box([13, 9, 1], [15, 15, 3], "#log", name="post_b"),
        box([1, 9, 13], [3, 15, 15], "#log", name="post_c"), box([13, 9, 13], [15, 15, 15], "#log", name="post_d"),
        box([0, 15, 0], [16, 16, 16], "#roof", name="roof"), box([6, 5, 14], [10, 6, 16], "#wood", name="perch_a"),
        box([6, 7, 0], [10, 8, 2], "#wood", name="perch_b")]


def dove_feeder():
    return [tan.shaft([6, 3, 6], [10, 14, 10]),
            box([3, 9, 3], [13, 10, 13], "#wood", name="tray"), box([7, 10, 7], [9, 12, 9], "#hay", name="seed_pile")]


def bolter_frame():
    return [plinth()] + legs(7) + walls(7, 13, "wood", "bin") + [
        box([2, 7, 2], [14, 11, 14], "#flour", name="flour"), box([6, 3, 0], [10, 6, 3], "#wood", name="chute")]


def bolter_drum():
    return [tan.shaft([6, 3, 6], [10, 14, 10]),
            box([3, 8, 3], [13, 12, 13], "#cloth", name="sieve"), box([3, 8, 3], [13, 9, 13], "#log", name="ring_a"),
            box([3, 11, 3], [13, 12, 13], "#log", name="ring_b")]


def weir_frame():
    return [plinth()] + walls(3, 11, "wood", "tank") + [
        box([2, 3, 2], [14, 9, 14], "#water", name="water"),
        box([2, 11, 0], [4, 15, 2], "#log", name="stake_a"), box([6, 11, 0], [8, 16, 2], "#log", name="stake_b"),
        box([10, 11, 0], [12, 15, 2], "#log", name="stake_c"), box([1, 13, 0], [15, 14, 1], "#hay", name="rail")]


def weir_wheel():
    return [tan.shaft([6, 3, 6], [10, 14, 10]),
            box([2, 6, 7.5], [14, 9, 8.5], "#log", name="paddle_x"), box([7.5, 6, 2], [8.5, 9, 14], "#log", name="paddle_z")]


def machines():
    tan.machine("cane_crusher", tex("jungle_planks", "stripped_jungle_log"), crusher_frame(), ("casing", "wood", "cane", "log"),
                "rollers", crusher_rollers(), ("axis", "axis_top", "iron", "log"))
    tan.machine("silage_clamp", tex("oak_planks", "stripped_oak_log"), clamp_frame(), ("casing", "wood", "silage", "dark", "stone"),
                "screw", clamp_screw(), ("axis", "axis_top", "log", "iron"))
    tan.machine("sap_boiler", tex("birch_planks", "stripped_birch_log"), boiler_frame(), ("casing", "stone", "copper", "sap", "log"),
                "paddle", boiler_paddle(), ("axis", "axis_top", "log"))
    tan.machine("dovecote", tex("spruce_planks", "stripped_spruce_log"), dove_frame(), ("casing", "wood", "white", "log", "roof"),
                "feeder", dove_feeder(), ("axis", "axis_top", "wood", "hay"))
    tan.machine("flour_bolter", tex("acacia_planks", "stripped_acacia_log"), bolter_frame(), ("casing", "wood", "flour"),
                "drum", bolter_drum(), ("axis", "axis_top", "cloth", "log"))
    tan.machine("fish_weir", tex("dark_oak_planks", "stripped_dark_oak_log"), weir_frame(), ("casing", "wood", "water", "log", "hay"),
                "wheel", weir_wheel(), ("axis", "axis_top", "log"))
    append_tag(DATA / "minecraft/tags/block/mineable/pickaxe.json", [mod(m) for m in MACHINES] + [mod("maple_sugar_block")])
    append_tag(DATA / "minecraft/tags/block/mineable/axe.json", [mod("weir_stakes")])
    append_tag(DATA / "minecraft/tags/block/mineable/hoe.json", [mod("silage_bale"), mod("bagasse_block")])


# ---- Recipes ---------------------------------------------------------------------------------------------------------------

def entries(inputs):
    out = []
    for i, n in inputs:
        out += [item(i) for _ in range(n)]
    return out


def shaped(path, pattern, key, out, count=1, category="misc"):
    recipe("crafting/trades/" + path, {"type": "minecraft:crafting_shaped", "category": category, "pattern": pattern,
                                       "key": {k: item(v) for k, v in key.items() if any(k in row for row in pattern)},
                                       "result": result(out, count)})


def shapeless(path, ingredients, out, count=1):
    recipe("crafting/trades/" + path, {"type": "minecraft:crafting_shapeless", "category": "misc",
                                       "ingredients": [item(i) for i in ingredients], "result": result(out, count)})


def bench(rtype, table, tank=None):
    for rid, (inputs, outs, water, ticks) in table.items():
        ing = entries(inputs)
        if water:
            ing.append(fluid(tank or "minecraft:water", water))
        processing(mod(rtype), "%s/trades/%s" % (rtype, rid), ing, [result(o, c) for o, c in outs], ticks)


def recipes():
    common = {"M": "andesite_mechanism", "S": "create:shaft", "C": "create:andesite_casing", "P": "#c:plates/iron"}
    for machine, x in (("cane_crusher", "minecraft:sugar_cane"), ("silage_clamp", "minecraft:barrel"), ("sap_boiler", "minecraft:cauldron"),
                       ("dovecote", "minecraft:feather"), ("flour_bolter", "minecraft:string"), ("fish_weir", "minecraft:fishing_rod")):
        shaped(machine, ["XMX", "SCS", "P P"], {**common, "X": x}, machine)
    bench("cane_crushing", CANE)
    bench("ensiling", SILAGE)
    bench("sap_boiling", SAP, "createevenmorerecipes:tree_sap")
    bench("pigeon_keeping", DOVE)
    bench("bolting", BOLT)
    bench("weiring", WEIR)
    # Sinks: Hay Baler (Silage Bale), crafting (Bread, Sugar, storage blocks)
    processing(mod("hay_baling"), "hay_baling/trades/silage_bale", entries([("silage", SILAGE_BALE_COUNT)]), [result("silage_bale")],
               SILAGE_BALE_TICKS)
    shaped("bread_from_white_flour", ["FFF"], {"F": "white_flour"}, "minecraft:bread", BREAD_OUT, "food")
    shapeless("sugar_from_maple_sugar", ["maple_sugar"], "minecraft:sugar")
    shaped("maple_sugar_block", ["SSS", "SSS", "SSS"], {"S": "maple_sugar"}, "maple_sugar_block")
    shapeless("maple_sugar_from_block", ["maple_sugar_block"], "maple_sugar", 9)
    shaped("bagasse_block", ["SSS", "SSS", "SSS"], {"S": "bagasse"}, "bagasse_block")
    shapeless("bagasse_from_block", ["bagasse_block"], "bagasse", 9)


# ---- Tags and data maps ----------------------------------------------------------------------------------------------------

def tags():
    append_tag(MODID_DATA / "tags/item/trades_items.json", [mod(i) for i in ITEMS + MACHINES + DECOR])
    path = DATA / "neoforge/data_maps/item/compostables.json"
    data = json.loads(path.read_text(encoding="utf-8"))
    for k, chance in COMPOST.items():
        data["values"].setdefault(mod(k), {"chance": chance})
    write_json(path, data)
    path = DATA / "neoforge/data_maps/item/furnace_fuels.json"
    data = json.loads(path.read_text(encoding="utf-8"))
    for k, ticks in FUEL.items():
        data["values"][mod(k)] = {"burn_time": ticks}
    write_json(path, data)


# ---- Advancements ----------------------------------------------------------------------------------------------------------

TREE = [
    ("cane_crusher", "root", "place", "cane_crusher", "task", "Sweet and Sour Cane", "Place a Cane Crusher"),
    ("bagasse", "cane_crusher", "own", ["bagasse"], "task", "Pressed for Time", "Crush Sugar Cane into Bagasse"),
    ("silage_clamp", "root", "place", "silage_clamp", "task", "Clamp Down", "Place a Silage Clamp"),
    ("silage", "silage_clamp", "own", ["silage", "silage_bale"], "task", "Pit Stop", "Ferment Silage"),
    ("sap_boiler", "root", "place", "sap_boiler", "task", "Maple Leaf Forever", "Place a Sap Boiler"),
    ("maple_sugar", "sap_boiler", "own", ["maple_sugar"], "goal", "Boiled Down", "Boil Tree Sap into Maple Sugar"),
    ("dovecote", "root", "place", "dovecote", "task", "Bird Brained", "Place a Dovecote"),
    ("droppings", "dovecote", "own", ["pigeon_droppings"], "task", "Fowl Play", "Collect Pigeon Droppings"),
    ("flour_bolter", "root", "place", "flour_bolter", "task", "Bolt From the Blue", "Place a Flour Bolter"),
    ("white_flour", "flour_bolter", "own", ["white_flour"], "goal", "Fine and Dandy", "Bolt White Flour from Wheat Flour"),
    ("fish_weir", "root", "place", "fish_weir", "task", "Gone Fishing", "Place a Fish Weir"),
]


# ---- Lang ------------------------------------------------------------------------------------------------------------------

def lang():
    L = {}

    def tip(prefix, summary, cond=None, beh=None):
        L[prefix + ".tooltip.summary"] = summary
        for n, (c, b) in enumerate(zip(cond or [], beh or []), 1):
            L[prefix + ".tooltip.condition%d" % n] = c
            L[prefix + ".tooltip.behaviour%d" % n] = b

    B, I = "block." + MOD + ".", "item." + MOD + "."
    for k, v in {"bagasse": "Bagasse", "maple_sugar": "Maple Sugar", "silage": "Silage", "white_flour": "White Flour", "bran": "Bran",
                 "pigeon_droppings": "Pigeon Droppings"}.items():
        L[I + k] = v
    names = {"cane_crusher": "Cane Crusher", "silage_clamp": "Silage Clamp", "sap_boiler": "Sap Boiler", "dovecote": "Dovecote",
             "flour_bolter": "Flour Bolter", "fish_weir": "Fish Weir", "silage_bale": "Silage Bale", "bagasse_block": "Bagasse Block",
             "maple_sugar_block": "Maple Sugar Block", "weir_stakes": "Weir Stakes"}
    for k, v in names.items():
        L[B + k] = v

    bench = ["When powered from below", "When its output is full"]
    stall = "It _stalls_ until there is room."
    three = "It has 3 input slots and 9 output slots."
    water = lambda mb: "Water comes in through pipes on any side but the shaft (%s mB tank)." % format(mb, ",")  # noqa: E731

    tip(B + "cane_crusher", "Crushes _Sugar Cane_ into Sugar and Bagasse, and Bagasse into Paper.", bench,
        ["Crushes what is put in, faster the faster it turns. " + three + " " + water(2000), stall])
    tip(B + "silage_clamp", "Ferments _Chaff_, Bran and Kelp into Silage under a weighted cover.", bench,
        ["Presses what is put in, faster the faster it turns. " + three + " " + water(2000), stall])
    tip(B + "sap_boiler", "Boils _Tree Sap_ with a fuel into Maple Sugar.", bench,
        ["Boils what is put in, faster the faster it turns. " + three + " Tree Sap comes in through pipes on any side but the shaft (4,000 mB tank).",
         stall])
    tip(B + "dovecote", "Keeps pigeons that turn _seeds_ and Fodder into Feathers, Eggs and Pigeon Droppings.", bench,
        ["Feeds what is put in, faster the faster it turns. " + three + " " + water(1000), stall])
    tip(B + "flour_bolter", "Sifts _Wheat Flour_ into White Flour and Bran.", bench,
        ["Sifts what is put in, faster the faster it turns. " + three, stall])
    tip(B + "fish_weir", "Traps fish with bait: _Chaff_, Bran, Kelp or Silage in a weir of water.", bench,
        ["Works what is put in, faster the faster it turns. " + three + " " + water(4000), stall])

    tip(I + "bagasse", "Crushed cane fibre. It burns, makes Paper and fuels the Sap Boiler.")
    tip(I + "maple_sugar", "Boiled maple sugar. Craft it into Sugar or a Maple Sugar Block.")
    tip(I + "silage", "Fermented fodder. Right-click an animal: an adult that can breed goes into love mode, a baby grows up faster.")
    tip(I + "white_flour", "Finely bolted flour. 3 make 2 Bread.")
    tip(I + "bran", "The husks bolted from flour. It ferments into Silage, baits the Fish Weir and composts.")
    tip(I + "pigeon_droppings", "Dovecote droppings. They compost well.")
    tip(B + "silage_bale", "A bale of silage. It softens a fall like a hay bale.")
    tip(B + "bagasse_block", "Nine Bagasse pressed into a block. It burns.")
    tip(B + "maple_sugar_block", "Nine Maple Sugar in one block.")
    tip(B + "weir_stakes", "Stakes driven into the stream bed and tied with rope.")

    for k, v in {"cane_crushing": "Cane Crushing", "ensiling": "Ensiling", "sap_boiling": "Sap Boiling", "pigeon_keeping": "Pigeon Keeping",
                 "bolting": "Bolting", "weiring": "Weiring"}.items():
        L["createevenmorerecipes.recipe." + k] = v
    K = "createevenmorerecipes.info.trades."
    c = CANE
    L[K + "cane_crusher"] = ("The Cane Crusher presses 3 Sugar Cane and %d mB of water into 4 Sugar and a Bagasse (%d ticks), 4 Bagasse and %d mB into 3 Paper (%d) "
                             "and 4 Bamboo into a Bagasse (%d)." %
                             (CRUSH_WATER, c["sugar"][3], CRUSH_WATER, c["paper"][3], c["bagasse_from_bamboo"][3]))
    L[K + "bagasse"] = ("Crushed at the Cane Crusher. It burns for %d ticks (a Bagasse Block %d), fuels the Sap Boiler, makes Paper at the Cane Crusher and composts." %
                        (FUEL["bagasse"], FUEL["bagasse_block"]))
    s = SILAGE
    L[K + "silage_clamp"] = ("The Silage Clamp ferments 6 Chaff, 6 Bran or 6 Kelp with %d mB of water into 4 Silage (%d ticks). 6 Silage press into a Silage Bale at the "
                             "Hay Baler." % (SILAGE_WATER, s["silage_from_chaff"][3]))
    L[K + "silage"] = ("Fermented at the Silage Clamp. Right-click an animal with it: an adult that can breed goes into love mode, a baby grows up faster. One Silage is "
                       "used per animal. It baits the Fish Weir and composts.")
    p = SAP
    L[K + "sap_boiler"] = ("The Sap Boiler boils 500 mB of Tree Sap with a Bagasse into 2 Maple Sugar (%d ticks), or with a Charcoal into 3 (%d). It holds 4,000 mB of "
                           "Tree Sap." % (p["maple_sugar"][3], p["maple_sugar_charcoal"][3]))
    L[K + "maple_sugar"] = "Boiled at the Sap Boiler. 1 makes a Sugar; 9 make a Maple Sugar Block."
    d = DOVE
    L[K + "dovecote"] = ("The Dovecote turns 4 Wheat Seeds and %d mB of water into 2 Feathers and Pigeon Droppings (%d ticks), 4 Beetroot Seeds into an Egg and Droppings (%d) "
                         "and 2 Fodder into 2 Feathers and an Egg (%d)." %
                         (DOVE_WATER, d["feathers_from_wheat_seeds"][3], d["eggs_from_beetroot_seeds"][3], d["squab_run_from_fodder"][3]))
    L[K + "pigeon_droppings"] = "Left by the Dovecote's pigeons. It composts."
    b = BOLT
    L[K + "flour_bolter"] = ("The Flour Bolter sifts 2 Wheat Flour into a White Flour and a Bran (%d ticks). 3 White Flour craft into %d Bread." %
                             (b["white_flour"][3], BREAD_OUT))
    L[K + "white_flour"] = "Sifted at the Flour Bolter. 3 craft into %d Bread." % BREAD_OUT
    L[K + "bran"] = "Sifted at the Flour Bolter. 6 ferment into 4 Silage; 2 bait a Salmon at the Fish Weir. It composts."
    w = WEIR
    L[K + "fish_weir"] = ("The Fish Weir takes bait and %d mB of water: 2 Chaff catch a Cod (%d ticks), 2 Bran a Salmon (%d), 3 Kelp a Tropical Fish (%d) and 2 Silage a Cod and a "
                          "Salmon (%d, 300 mB). It holds 4,000 mB of water." %
                          (WEIR_WATER, w["cod_from_chaff"][3], w["salmon_from_bran"][3], w["tropical_fish_from_kelp"][3], w["catch_from_silage"][3]))
    L[K + "forage_decor"] = "Silage Bales break a fall like hay bales. Bagasse Blocks (9 Bagasse) burn for %d ticks." % FUEL["bagasse_block"]
    L.update(build_advancements(TREE))
    return L


def main():
    textures()
    item_models()
    decor_assets()
    machines()
    recipes()
    tags()
    write_lang(lang())
    print("trades chat 5: food, forest and fowl assets, recipes, tags, lang and advancements written")


if __name__ == "__main__":
    main()

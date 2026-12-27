#!/usr/bin/env python3
"""Trades update (Workshop Machines), chat 4 (bone and farm): five Andesite-tier Workshop-base benches - the Bone Mill (bone meal,
Bone Char, Bone Glue, black dye), the Horner's Bench (Bone Buttons, Hooks and Combs, Bone Inlay, Coat Rack), the Thresher (Straw and
seeds from wheat, hay and dead bushes), the Chaff Cutter (Chaff and Animal Fodder) and the Hay Baler (Straw and Fodder Bales, Thatch,
Feed Sack) - and one Bronze bench, the Bronze Rendering Vat (bones, fat scraps and rotten flesh to Tallow and Bone Glue), plus a Mixer
sink (Bone Glue -> Hide Glue), the compost entries and eight decor blocks. Writes textures (Pillow, seeded), models, blockstates,
loot, every recipe, tags, lang and the advancements `trades/`. Never hand-edit what it writes. A rerun leaves git status clean.

Usage (from the repo root): python3 tools/trades/gen_trades_farm.py   (after gen_trades_fibre.py / _leather.py / _clay.py: it reuses their tools)
Numbers below are quoted in lang, JEI and the guide and mirrored by `trades/farm/Farmcraft.java`: change both.
"""

import json
import random
import sys
from pathlib import Path

HERE = Path(__file__).resolve().parent
sys.path.insert(0, str(HERE))
sys.path.insert(0, str(HERE.parent / "frontier"))
sys.path.insert(0, str(HERE.parent / "workshop"))
from trades_common import (ASSETS, DATA, MOD, MODID_DATA, append_tag, asset, build_advancements, fluid, fresult, item, mod,  # noqa: E402
                           processing, recipe, result, write_json, write_lang)
import gen_tanning as tan  # noqa: E402
import gen_andesite_decor as dec  # noqa: E402
from workshop_common import box  # noqa: E402
from gen_trades_leather import box_block, canvas, fill, put, save, shade  # noqa: E402

# Recipes that share a grid get their signature item back when this script exits (tools/recipe_variants.py).
sys.path.insert(0, str(Path(__file__).resolve().parents[1]))
import recipe_variants  # noqa: E402,F401

# ---- The numbers (quoted in lang, JEI and the guide) -------------------------------------------------------------------
STRESS, HEAVY_STRESS, BRONZE_STRESS = 4, 6, 8  # SU per RPM (Farmcraft: the Bone Mill and Hay Baler are heavy, the Bronze vat heaviest)
# Bone Mill (2000 mB water tank): id -> (inputs [(item, count)], result id, count, water mB, ticks)
GLUE_WATER, DYE_WATER = 100, 50
BONE_MILL = {
    "bone_meal": ([("minecraft:bone", 1)], "minecraft:bone_meal", 4, 0, 60),
    "bone_char": ([("minecraft:bone_meal", 2), ("minecraft:charcoal", 1)], "bone_char", 2, 0, 80),
    "bone_glue": ([("minecraft:bone_meal", 4)], "bone_glue", 1, GLUE_WATER, 100),
    "black_dye": ([("bone_char", 1)], "minecraft:black_dye", 2, DYE_WATER, 60),
}
# Horner's Bench: id -> (inputs, result id, count, ticks)
HORNER = {
    "bone_button": ([("minecraft:bone", 1), ("minecraft:flint", 1)], "bone_button", 4, 40),
    "bone_hook": ([("minecraft:bone", 1), ("#c:nuggets/iron", 1)], "bone_hook", 2, 60),
    "bone_comb": ([("minecraft:bone", 2), ("minecraft:stick", 1)], "bone_comb", 1, 60),
    "bone_inlay": ([("bone_button", 4)], "bone_inlay", 2, 80),
    "coat_rack": ([("bone_hook", 2), ("bone_comb", 1), ("minecraft:stick", 2)], "coat_rack", 1, 100),
}
# Thresher: id -> (inputs, [(result id, count)], ticks)
THRESH = {
    "straw_from_wheat": ([("minecraft:wheat", 2)], [("straw", 3), ("minecraft:wheat_seeds", 1)], 60),
    "straw_from_hay": ([("minecraft:hay_block", 1)], [("straw", 6), ("minecraft:wheat_seeds", 2)], 80),
    "straw_from_dead_bush": ([("minecraft:dead_bush", 3)], [("straw", 2)], 50),
}
# Chaff Cutter
CHAFF = {
    "chaff_from_straw": ([("straw", 2)], "chaff", 3, 40),
    "chaff_from_hay": ([("minecraft:hay_block", 1)], "chaff", 8, 60),
    "fodder_carrot": ([("chaff", 3), ("minecraft:carrot", 1)], "fodder", 3, 80),
    "fodder_beetroot": ([("chaff", 3), ("minecraft:beetroot", 1)], "fodder", 3, 80),
    "fodder_apple": ([("chaff", 3), ("minecraft:apple", 1)], "fodder", 3, 80),
}
# Hay Baler
BALER = {
    "straw_bale": ([("straw", 6)], "straw_bale", 1, 80),
    "fodder_bale": ([("fodder", 6)], "fodder_bale", 1, 80),
    "thatch": ([("straw", 4), ("wicker_strip", 2)], "thatch", 4, 100),  # Thatch is the Frontier 2 block (Woodworks.THATCH)
    "feed_sack": ([("fodder", 4), ("hemp_twine", 1)], "feed_sack", 1, 100),
}
# Bronze Rendering Vat (4000 mB water tank): id -> (inputs, [(result id, count)], water mB, ticks)
VAT_WATER = 200
VAT = {
    "tallow_from_bone": ([("minecraft:bone", 4)], [("tallow", 3), ("bone_glue", 1)], VAT_WATER, 120),
    "tallow_from_fat_scrap": ([("fat_scrap", 6)], [("tallow", 4)], VAT_WATER, 100),
    "tallow_from_flesh": ([("minecraft:rotten_flesh", 8)], [("tallow", 3)], VAT_WATER, 100),
}
# Sink on the Mixer (heated): 2 Bone Glue + 250 mB water -> 250 mB Hide Glue
GLUE_PER_BATCH, GLUE_BATCH_WATER, GLUE_BATCH_OUT = 2, 250, 250
# Compost chances (the Composter Drum reads the data map)
COMPOST = {"straw": 0.3, "chaff": 0.3, "fodder": 0.5, "bone_char": 0.3}

ITEMS = ["bone_char", "bone_glue", "bone_button", "bone_hook", "bone_comb", "straw", "chaff", "fodder"]
MACHINES = ["bone_mill", "horners_bench", "thresher", "chaff_cutter", "hay_baler", "bronze_rendering_vat"]
BALES = ["straw_bale", "fodder_bale"]
DECOR = BALES + ["bone_inlay", "coat_rack", "feed_sack"]
BLOCKS = MACHINES + DECOR

TEX = ASSETS / "textures"


# ---- Pixel art -------------------------------------------------------------------------------------------------------------

def bone_char_item():
    img = canvas()
    rnd = random.Random(901)
    for y in range(5, 12):                                # three charred bone chunks
        for x in range(3, 13):
            if abs(x - 7.5) + abs(y - 8) * 1.3 <= 5.5:
                put(img, [(x, y)], shade((44, 40, 40), 1 + rnd.uniform(-0.25, 0.25)))
    for _ in range(8):
        put(img, [(rnd.randint(4, 11), rnd.randint(6, 10))], (96, 92, 88))
    return img


def glue_item():
    img = canvas()
    rnd = random.Random(902)
    for y in range(7, 14):                                # a stoneware pot of amber glue
        for x in range(4, 12):
            if (x in (4, 11)) and y in (7, 13):
                continue
            put(img, [(x, y)], shade((168, 124, 92), 1 + rnd.uniform(-0.05, 0.05)))
    for x in range(5, 11):
        put(img, [(x, 7), (x, 8)], shade((204, 144, 52), 1 + rnd.uniform(-0.08, 0.08)))
    put(img, [(5, 5), (6, 5), (9, 5), (10, 5), (6, 6), (9, 6)], (150, 112, 80))
    return img


def button_item():
    img = canvas()
    for cx, cy in ((4, 4), (11, 4), (4, 11), (11, 11)):
        for y in range(-2, 3):
            for x in range(-2, 3):
                if x * x + y * y <= 5:
                    put(img, [(cx + x, cy + y)], (232, 226, 206) if x * x + y * y > 1 else (190, 182, 160))
        put(img, [(cx - 1, cy), (cx + 1, cy)], (150, 142, 122))
    return img


def hook_item():
    img = canvas()
    rnd = random.Random(903)
    pts = [(5, 2), (5, 3), (5, 4), (5, 5), (5, 6), (5, 7), (5, 8), (6, 9), (7, 10), (8, 11), (9, 11), (10, 10), (11, 9), (11, 8)]
    for x, y in pts:
        put(img, [(x, y), (x + 1, y)], shade((226, 220, 200), 1 + rnd.uniform(-0.05, 0.05)))
    put(img, [(4, 2), (6, 2), (5, 1)], (190, 182, 160))
    return img


def comb_item():
    img = canvas()
    rnd = random.Random(904)
    for y in range(3, 8):                                 # the spine
        for x in range(2, 14):
            put(img, [(x, y)], shade((226, 220, 200), 1 + rnd.uniform(-0.05, 0.05)))
    for x in range(2, 14, 2):                             # the teeth
        for y in range(8, 13):
            put(img, [(x, y)], shade((214, 208, 186), 1 + rnd.uniform(-0.04, 0.04)))
    return img


def straw_item():
    img = canvas()
    rnd = random.Random(905)
    for k in range(7):                                    # a loose bundle of golden stalks
        x0 = 3 + k * 2
        for y in range(2 + (k % 3), 14 - (k % 2)):
            put(img, [(x0 + (y // 6) % 2, y)], shade((222, 190, 84), 1 + rnd.uniform(-0.12, 0.1)))
    put(img, [(x, 8) for x in range(3, 14)], (140, 100, 56))
    return img


def chaff_item():
    img = canvas()
    rnd = random.Random(906)
    for _ in range(60):
        x, y = rnd.randint(2, 13), rnd.randint(7, 13)
        if (x - 7.5) ** 2 / 36 + (y - 11) ** 2 / 12 <= 1:
            put(img, [(x, y), (x + 1, y)], shade((226, 200, 110), rnd.uniform(0.8, 1.1)))
    return img


def fodder_item():
    img = canvas()
    rnd = random.Random(907)
    for _ in range(70):
        x, y = rnd.randint(2, 13), rnd.randint(6, 13)
        if (x - 7.5) ** 2 / 36 + (y - 10) ** 2 / 14 <= 1:
            c = rnd.choice([(226, 200, 110), (136, 170, 74), (200, 120, 52), (226, 200, 110)])
            put(img, [(x, y), (x + 1, y)], shade(c, rnd.uniform(0.85, 1.05)))
    return img


def bale_side(base, band, seed):
    img = fill(base, seed, 0.1)
    rnd = random.Random(seed + 1)
    for y in range(16):                                   # horizontal straw lines
        if y % 3 == 0:
            for x in range(16):
                put(img, [(x, y)], shade(base, 0.82 + rnd.uniform(-0.04, 0.04)))
    for x in (3, 12):                                     # two binding cords
        for y in range(16):
            put(img, [(x, y)], band)
    return img


def bale_top(base, band, seed):
    img = fill(base, seed, 0.1)
    rnd = random.Random(seed + 1)
    for y in range(16):
        for x in range(16):
            if (x + y * 3) % 5 == 0:
                put(img, [(x, y)], shade(base, 0.8 + rnd.uniform(-0.05, 0.05)))
    for x in range(16):
        put(img, [(x, 3), (x, 12)], band)
    return img


def inlay_tex():
    img = fill((226, 220, 200), 912, 0.05)
    for k in range(16):                                   # a border and four buttons set in the ivory
        put(img, [(k, 0), (k, 15), (0, k), (15, k)], (176, 168, 146))
    for cx, cy in ((4, 4), (11, 4), (4, 11), (11, 11)):
        for y in range(-2, 3):
            for x in range(-2, 3):
                if x * x + y * y <= 4:
                    put(img, [(cx + x, cy + y)], (246, 242, 228) if x + y < 0 else (196, 188, 164))
        put(img, [(cx, cy)], (150, 142, 122))
    return img


def sack_tex():
    img = fill((196, 172, 120), 913, 0.07)
    for y in range(0, 16, 2):                             # burlap weave
        for x in range(0, 16, 2):
            put(img, [(x, y)], (172, 148, 98))
    for x in range(16):
        put(img, [(x, 1)], (110, 80, 50))
    return img


def tallow_tex():
    return fill((232, 224, 186), 914, 0.04)


def textures():
    save("item/trades/bone_char", bone_char_item())
    save("item/trades/bone_glue", glue_item())
    save("item/trades/bone_button", button_item())
    save("item/trades/bone_hook", hook_item())
    save("item/trades/bone_comb", comb_item())
    save("item/trades/straw", straw_item())
    save("item/trades/chaff", chaff_item())
    save("item/trades/fodder", fodder_item())
    save("block/trades/straw_bale", bale_side((214, 180, 82), (150, 108, 60), 920))
    save("block/trades/straw_bale_top", bale_top((222, 190, 96), (150, 108, 60), 922))
    save("block/trades/fodder_bale", bale_side((170, 168, 78), (120, 84, 52), 924))
    save("block/trades/fodder_bale_top", bale_top((178, 176, 90), (120, 84, 52), 926))
    save("block/trades/bone_inlay", inlay_tex())
    save("block/trades/feed_sack", sack_tex())
    save("block/trades/vat_tallow", tallow_tex())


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
    for bale in BALES:                                    # rotated pillars like the vanilla hay block
        side, end = mod("block/trades/" + bale), mod("block/trades/%s_top" % bale)
        dec.model("block/" + bale, {"parent": "minecraft:block/cube_column", "textures": {"end": end, "side": side}})
        dec.model("block/%s_horizontal" % bale, {"parent": "minecraft:block/cube_column_horizontal", "textures": {"end": end, "side": side}})
        dec.blockstate(bale, {"variants": {"axis=y": {"model": dec.mdl(bale)},
                                           "axis=z": {"model": dec.mdl(bale + "_horizontal"), "x": 90},
                                           "axis=x": {"model": dec.mdl(bale + "_horizontal"), "x": 90, "y": 90}}})
        dec.item_model(bale, dec.mdl(bale))
        dec.loot(bale)
    cube("bone_inlay", mod("block/trades/bone_inlay"))
    # Coat Rack: a post on a foot with three bone hooks and a comb hanging from the top arm
    box_block("coat_rack", [
        box([3, 0, 3], [13, 2, 13], "#w", name="foot"), box([7, 2, 7], [9, 15, 9], "#w", name="post"),
        box([3, 13, 7], [13, 15, 9], "#w", name="arm"),
        box([2, 10, 7], [4, 14, 9], "#b", name="hook_a"), box([12, 10, 7], [14, 14, 9], "#b", name="hook_b"),
        box([6, 9, 9], [10, 10, 10], "#b", name="hook_c"), box([7, 5, 9], [9, 9, 10], "#b", name="comb")],
        {"w": "minecraft:block/oak_planks", "b": "minecraft:block/bone_block_side", "particle": "minecraft:block/oak_planks"})
    # Feed Sack: a tied burlap sack
    box_block("feed_sack", [
        box([3, 0, 3], [13, 9, 13], "#s", name="body"), box([4, 9, 4], [12, 11, 12], "#s", name="neck"),
        box([5, 11, 5], [11, 12, 11], "#s", name="tuft")], {"s": mod("block/trades/feed_sack"), "particle": mod("block/trades/feed_sack")})
    for m in MACHINES:
        tan.loot_table(m)


# ---- Machines --------------------------------------------------------------------------------------------------------------

def tex(wood, log, extra=None):
    t = {"casing": "create:block/andesite_casing", "wood": "minecraft:block/" + wood, "log": "minecraft:block/" + log,
         "iron": "minecraft:block/iron_block", "axis": "create:block/axis", "axis_top": "create:block/axis_top",
         "bone": "minecraft:block/bone_block_side", "hay": "minecraft:block/hay_block_side", "stone": "minecraft:block/smooth_stone",
         "bronze": mod("block/bronze_sheet_block"), "tallow": mod("block/trades/vat_tallow"), "dark": "minecraft:block/dark_oak_planks",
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


def mill_frame():
    return [plinth(), box([1, 3, 1], [15, 4, 15], "#wood", name="floor")] + walls(4, 10, "bone", "bowl") + [
        box([2, 4, 2], [14, 7, 14], "#stone", name="ground_bone")]


def mill_pestle():
    return [tan.shaft([6, 3, 6], [10, 14, 10]),
            box([7.5, 11, 3], [8.5, 12.5, 13], "#log", name="arm"), box([5, 5, 9], [8, 12, 12], "#bone", name="pestle")]


def horner_frame():
    return [plinth()] + legs(8) + [
        box([0, 8, 0], [16, 10, 16], "#log", name="top"), box([1, 10, 10], [5, 14, 14], "#iron", name="vice"),
        box([10, 10, 2], [14, 12, 6], "#bone", name="horn_block")]


def horner_file():
    return [tan.shaft([6, 3, 6], [10, 13, 10]),
            box([4, 10, 4], [12, 11, 12], "#stone", name="wheel"), box([6, 11, 6], [10, 12, 10], "#iron", name="hub")]


def thresher_frame():
    return [plinth(), box([1, 3, 1], [3, 14, 3], "#wood", name="post_a"), box([13, 3, 1], [15, 14, 3], "#wood", name="post_b"),
            box([1, 3, 13], [3, 14, 15], "#wood", name="post_c"), box([13, 3, 13], [15, 14, 15], "#wood", name="post_d"),
            box([1, 3, 1], [15, 5, 15], "#hay", name="straw_bed"),
            box([1, 12, 1], [15, 14, 3], "#log", name="rail_n"), box([1, 12, 13], [15, 14, 15], "#log", name="rail_s")]


def thresher_flail():
    return [tan.shaft([6, 3, 6], [10, 14, 10]),
            box([2, 7, 7.5], [14, 9, 8.5], "#log", name="beam_x"), box([7.5, 9, 2], [8.5, 11, 14], "#log", name="beam_z"),
            box([1, 5, 7], [3, 9, 9], "#wood", name="flail_a"), box([13, 5, 7], [15, 9, 9], "#wood", name="flail_b")]


def chaff_frame():
    return [plinth()] + legs(7) + [
        box([0, 7, 0], [16, 9, 16], "#wood", name="table"),
        box([1, 9, 1], [15, 12, 2], "#log", name="chute_n"), box([1, 9, 14], [15, 12, 15], "#log", name="chute_s"),
        box([1, 9, 2], [2, 12, 14], "#log", name="chute_w"), box([14, 9, 2], [15, 12, 14], "#log", name="chute_e"),
        box([2, 9, 2], [14, 11, 14], "#hay", name="straw_heap")]


def chaff_blade():
    return [tan.shaft([6, 3, 6], [10, 14, 10]),
            box([2, 9, 7.5], [14, 10.5, 8.5], "#iron", name="blade_x"), box([7.5, 9, 2], [8.5, 10.5, 14], "#iron", name="blade_z"),
            box([5, 8, 5], [11, 9, 11], "#iron", name="hub")]


def baler_frame():
    return [plinth()] + walls(3, 13, "wood", "chamber") + [
        box([2, 3, 2], [14, 9, 14], "#hay", name="hay"), box([0, 13, 0], [16, 15, 16], "#log", name="head"),
        box([4, 3, 0], [12, 5, 1], "#iron", name="bale_door")]


def baler_plunger():
    return [tan.shaft([6, 3, 6], [10, 15, 10]),
            box([3, 9, 3], [13, 11, 13], "#log", name="platen"), box([5, 11, 5], [11, 12, 11], "#iron", name="collar")]


def vat_frame():
    return [plinth()] + legs(5, "casing") + walls(3, 12, "bronze", "vat") + [
        box([2, 3, 2], [14, 10, 14], "#tallow", name="melt"),
        box([0, 12, 0], [16, 14, 2], "#casing", name="rim_n"), box([0, 12, 14], [16, 14, 16], "#casing", name="rim_s"),
        box([0, 12, 2], [2, 14, 14], "#casing", name="rim_w"), box([14, 12, 2], [16, 14, 14], "#casing", name="rim_e"),
        box([12, 3, 7], [16, 6, 9], "#bronze", name="spout")]


def vat_stirrer():
    return [tan.shaft([6, 3, 6], [10, 15, 10]),
            box([3, 5, 7.5], [13, 7, 8.5], "#bronze", name="paddle_x"), box([7.5, 8, 3], [8.5, 10, 13], "#bronze", name="paddle_z")]


def machines():
    tan.machine("bone_mill", tex("spruce_planks", "stripped_spruce_log"), mill_frame(), ("casing", "wood", "bone", "stone"),
                "pestle", mill_pestle(), ("axis", "axis_top", "log", "bone"))
    tan.machine("horners_bench", tex("birch_planks", "stripped_birch_log"), horner_frame(), ("casing", "wood", "log", "iron", "bone"),
                "file", horner_file(), ("axis", "axis_top", "stone", "iron"))
    tan.machine("thresher", tex("oak_planks", "stripped_oak_log"), thresher_frame(), ("casing", "wood", "log", "hay"),
                "flail", thresher_flail(), ("axis", "axis_top", "log", "wood"))
    tan.machine("chaff_cutter", tex("acacia_planks", "stripped_acacia_log"), chaff_frame(), ("casing", "wood", "log", "hay"),
                "blade", chaff_blade(), ("axis", "axis_top", "iron"))
    tan.machine("hay_baler", tex("dark_oak_planks", "stripped_dark_oak_log"), baler_frame(), ("casing", "wood", "log", "hay", "iron"),
                "plunger", baler_plunger(), ("axis", "axis_top", "log", "iron"))
    tan.machine("bronze_rendering_vat", tex("spruce_planks", "stripped_spruce_log", {"casing": mod("block/infrastructure/bronze_casing")}),
                vat_frame(), ("casing", "bronze", "tallow"), "stirrer", vat_stirrer(), ("axis", "axis_top", "bronze"))
    pick = [mod(m) for m in MACHINES] + [mod(b) for b in ["bone_inlay"]]
    append_tag(DATA / "minecraft/tags/block/mineable/pickaxe.json", pick)
    append_tag(DATA / "minecraft/tags/block/mineable/axe.json", [mod(b) for b in ["coat_rack"]])
    append_tag(DATA / "minecraft/tags/block/mineable/hoe.json", [mod(b) for b in BALES + ["feed_sack"]])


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


def stonecut(src, out, count):
    recipe("stonecutting/trades/%s_from_%s" % (out, src), {"type": "minecraft:stonecutting", "ingredient": item(src),
                                                           "result": result(out, count)})


def recipes():
    common = {"M": "andesite_mechanism", "S": "create:shaft", "C": "create:andesite_casing", "P": "#c:plates/iron"}
    for machine, x in (("bone_mill", "minecraft:bone"), ("horners_bench", "minecraft:flint"), ("thresher", "minecraft:wooden_hoe"),
                       ("chaff_cutter", "minecraft:shears"), ("hay_baler", "minecraft:hay_block")):
        shaped(machine, ["XMX", "SCS", "P P"], {**common, "X": x}, machine)
    # The one Bronze bench: Thermal Mechanism + gated bronze plates + the Rendering Vat it replaces
    shaped("bronze_rendering_vat", ["PMP", "SRS", "PCP"],
           {"P": "#createevenmorerecipes:gated/plates/bronze", "M": "thermal_mechanism", "S": "create:shaft", "R": "rendering_vat",
            "C": "bronze_casing"}, "bronze_rendering_vat")

    for rtype, table in (("horn_working", HORNER), ("hay_baling", BALER), ("chaff_cutting", CHAFF)):
        for rid, (inputs, out, count, ticks) in table.items():
            processing(mod(rtype), "%s/trades/%s" % (rtype, rid), entries(inputs), [result(out, count)], ticks)
    for rid, (inputs, out, count, water, ticks) in BONE_MILL.items():
        ing = entries(inputs) + ([fluid("minecraft:water", water)] if water else [])
        processing(mod("bone_milling"), "bone_milling/trades/" + rid, ing, [result(out, count)], ticks)
    for rid, (inputs, outs, ticks) in THRESH.items():
        processing(mod("threshing"), "threshing/trades/" + rid, entries(inputs), [result(o, c) for o, c in outs], ticks)
    for rid, (inputs, outs, water, ticks) in VAT.items():
        processing(mod("bronze_rendering"), "bronze_rendering/trades/" + rid, entries(inputs) + [fluid("minecraft:water", water)],
                   [result(o, c) for o, c in outs], ticks)
    # Mixer sink: Bone Glue -> Hide Glue (the Plywood glue of Frontier 2)
    processing("create:mixing", "mixing/trades/hide_glue_from_bone_glue",
               entries([("bone_glue", GLUE_PER_BATCH)]) + [fluid("minecraft:water", GLUE_BATCH_WATER)],
               [fresult("hide_glue", GLUE_BATCH_OUT)], None, "heated")


# ---- Tags and data maps ----------------------------------------------------------------------------------------------------

def tags():
    append_tag(MODID_DATA / "tags/item/trades_items.json", [mod(i) for i in ITEMS + MACHINES + DECOR])
    path = DATA / "neoforge/data_maps/item/compostables.json"
    data = json.loads(path.read_text(encoding="utf-8"))
    for k, chance in COMPOST.items():
        data["values"].setdefault(mod(k), {"chance": chance})
    write_json(path, data)


# ---- Advancements ----------------------------------------------------------------------------------------------------------

TREE = [
    ("bone_mill", "root", "place", "bone_mill", "task", "Bone Appetit", "Place a Bone Mill"),
    ("bone_char", "bone_mill", "own", ["bone_char"], "task", "Charred to the Bone", "Burn bone meal into Bone Char"),
    ("bone_glue", "bone_mill", "own", ["bone_glue"], "task", "Sticking Point", "Boil Bone Meal down to Bone Glue"),
    ("horners_bench", "root", "place", "horners_bench", "task", "Horn of Plenty", "Place a Horner's Bench"),
    ("bone_fittings", "horners_bench", "own", ["bone_button", "bone_hook", "bone_comb"], "task", "Buttoned Up",
     "Make a Bone Button, Hook or Comb"),
    ("coat_rack", "bone_fittings", "own", ["coat_rack"], "goal", "Hang It Up", "Make a Coat Rack"),
    ("thresher", "root", "place", "thresher", "task", "Flail Safe", "Place a Thresher"),
    ("straw", "thresher", "own", ["straw"], "task", "Straw Poll", "Thresh some Straw"),
    ("chaff_cutter", "root", "place", "chaff_cutter", "task", "Wheat From the Chaff", "Place a Chaff Cutter"),
    ("fodder", "chaff_cutter", "own", ["fodder"], "task", "Feed the Need", "Mix Animal Fodder"),
    ("hay_baler", "root", "place", "hay_baler", "task", "Make Hay", "Place a Hay Baler"),
    ("bales", "hay_baler", "own", ["straw_bale", "fodder_bale", "thatch"], "goal", "Thatch That", "Bale straw or press Thatch"),
    ("bronze_rendering_vat", "root", "place", "bronze_rendering_vat", "goal", "Boiling Point", "Place a Bronze Rendering Vat"),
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
    for k, v in {"bone_char": "Bone Char", "bone_glue": "Bone Glue", "bone_button": "Bone Button", "bone_hook": "Bone Hook",
                 "bone_comb": "Bone Comb", "straw": "Straw", "chaff": "Chaff", "fodder": "Animal Fodder"}.items():
        L[I + k] = v
    names = {"bone_mill": "Bone Mill", "horners_bench": "Horner's Bench", "thresher": "Thresher", "chaff_cutter": "Chaff Cutter",
             "hay_baler": "Hay Baler", "bronze_rendering_vat": "Bronze Rendering Vat", "straw_bale": "Straw Bale",
             "fodder_bale": "Fodder Bale",
             "bone_inlay": "Bone Inlay", "coat_rack": "Coat Rack", "feed_sack": "Feed Sack"}
    for k, v in names.items():
        L[B + k] = v

    bench = ["When powered from below", "When its output is full"]
    stall = "It _stalls_ until there is room."
    water = "Water comes in through pipes on any side but the shaft (2,000 mB tank)."
    three = "It has 3 input slots and 9 output slots."

    tip(B + "bone_mill", "Grinds _Bones_ into Bone Meal, Bone Char, Bone Glue and black dye.", bench,
        ["Grinds what is put in, faster the faster it turns. " + three + " " + water, stall])
    tip(B + "horners_bench", "Works _Bones_ into Buttons, Hooks and Combs, and sets them into Bone Inlay and Coat Racks.", bench,
        ["Works what is put in, faster the faster it turns. " + three, stall])
    tip(B + "thresher", "Beats _Wheat_, Hay and Dead Bushes into Straw and seeds.", bench,
        ["Threshes what is put in, faster the faster it turns. " + three, stall])
    tip(B + "chaff_cutter", "Chops _Straw_ and Hay into Chaff, and mixes Chaff and a crop into Animal Fodder.", bench,
        ["Chops what is put in, faster the faster it turns. " + three, stall])
    tip(B + "hay_baler", "Presses _Straw_ and Fodder into bales, Thatch and Feed Sacks.", bench,
        ["Presses what is put in, faster the faster it turns. " + three, stall])
    tip(B + "bronze_rendering_vat", "Boils _Bones_, Fat Scraps and Rotten Flesh down to Tallow, with its own jacket heat.",
        ["When powered from below", "When its output is full"],
        ["Renders what is put in, faster the faster it turns, and needs no fire under it. It has 3 input slots and 9 output slots. "
         "Water comes in through pipes on any side but the shaft (4,000 mB tank).", stall])

    tip(I + "bone_char", "Bones burnt black. Ground at the Bone Mill into black dye.")
    tip(I + "bone_glue", "A pot of boiled bone glue. 2 Glue and water in a heated Mixer make Hide Glue.")
    tip(I + "bone_button", "A turned bone button. 4 are set into 2 Bone Inlay blocks at the Horner's Bench.")
    tip(I + "bone_hook", "A bone coat hook. 2 Hooks, a Comb and 2 Sticks make a Coat Rack at the Horner's Bench.")
    tip(I + "bone_comb", "A fine bone comb. It hangs on a Coat Rack.")
    tip(I + "straw", "Threshed stalks. 6 are pressed into a Straw Bale; it chops into Chaff and composts.")
    tip(I + "chaff", "Chopped straw. 3 Chaff and a crop make 3 Animal Fodder at the Chaff Cutter.")
    tip(I + "fodder", "Animal Fodder. Right-click an animal: an adult that can breed goes into love mode, a baby grows up faster.")
    tip(B + "straw_bale", "A bale of straw. It softens a fall like a hay bale.")
    tip(B + "fodder_bale", "A bale of fodder. It softens a fall like a hay bale.")
    tip(B + "bone_inlay", "Ivory tiles set with bone buttons.")
    tip(B + "coat_rack", "A wooden stand with bone hooks and a comb.")
    tip(B + "feed_sack", "A burlap sack of animal fodder.")

    for k, v in {"bone_milling": "Bone Milling", "horn_working": "Horn Working", "threshing": "Threshing",
                 "chaff_cutting": "Chaff Cutting", "hay_baling": "Hay Baling", "bronze_rendering": "Bronze Rendering"}.items():
        L["createevenmorerecipes.recipe." + k] = v
    K = "createevenmorerecipes.info.trades."
    m = BONE_MILL
    L[K + "bone_mill"] = ("The Bone Mill grinds 1 Bone into 4 Bone Meal (%d ticks), 2 Bone Meal and a Charcoal into 2 Bone Char (%d), 4 Bone Meal and %d mB of "
                          "water into 1 Bone Glue (%d) and 1 Bone Char and %d mB of water into 2 Black Dye (%d)." %
                          (m["bone_meal"][4], m["bone_char"][4], GLUE_WATER, m["bone_glue"][4], DYE_WATER, m["black_dye"][4]))
    L[K + "bone_char"] = "Ground at the Bone Mill from Bone Meal and Charcoal. A Bone Char and a little water grind to 2 Black Dye."
    L[K + "bone_glue"] = ("Boiled at the Bone Mill from 4 Bone Meal and %d mB of water. In a heated Mixer, %d Bone Glue and %d mB of water make %d mB of "
                          "Hide Glue for Plywood." % (GLUE_WATER, GLUE_PER_BATCH, GLUE_BATCH_WATER, GLUE_BATCH_OUT))
    h = HORNER
    L[K + "horners_bench"] = ("The Horner's Bench cuts 1 Bone and a Flint into 4 Bone Buttons (%d ticks), 1 Bone and an Iron Nugget into 2 Bone Hooks (%d) and "
                              "2 Bones and a Stick into a Bone Comb (%d). 4 Buttons make 2 Bone Inlay (%d); 2 Hooks, a Comb and 2 Sticks a Coat Rack (%d)." %
                              (h["bone_button"][3], h["bone_hook"][3], h["bone_comb"][3], h["bone_inlay"][3], h["coat_rack"][3]))
    L[K + "bone_fittings"] = "Cut at the Horner's Bench from Bones. Buttons set into Bone Inlay; Hooks and a Comb make a Coat Rack."
    t = THRESH
    L[K + "thresher"] = ("The Thresher beats 2 Wheat into 3 Straw and a Wheat Seeds (%d ticks), a Hay Block into 6 Straw and 2 Seeds (%d) and 3 Dead Bushes "
                         "into 2 Straw (%d)." % (t["straw_from_wheat"][2], t["straw_from_hay"][2], t["straw_from_dead_bush"][2]))
    L[K + "straw"] = "Threshed at the Thresher. Chop it into Chaff, press 6 into a Straw Bale, or lay 4 and 2 Wicker Strips into Thatch. It composts."
    c = CHAFF
    L[K + "chaff_cutter"] = ("The Chaff Cutter chops 2 Straw into 3 Chaff (%d ticks) and a Hay Block into 8 (%d). 3 Chaff and a Carrot, Beetroot or Apple make "
                             "3 Animal Fodder (%d)." % (c["chaff_from_straw"][3], c["chaff_from_hay"][3], c["fodder_carrot"][3]))
    L[K + "chaff"] = "Chopped at the Chaff Cutter. 3 Chaff and a crop make 3 Animal Fodder. It composts."
    L[K + "fodder"] = ("Mixed at the Chaff Cutter. Right-click an animal with it: an adult that can breed goes into love mode, a baby grows up faster. One "
                       "Fodder is used per animal. 6 make a Fodder Bale. It composts.")
    b = BALER
    L[K + "hay_baler"] = ("The Hay Baler presses 6 Straw into a Straw Bale (%d ticks), 6 Fodder into a Fodder Bale (%d), 4 Straw and 2 Wicker Strips into 4 Thatch (%d) "
                          "and 4 Fodder and a Hemp Twine into a Feed Sack (%d)." %
                          (b["straw_bale"][3], b["fodder_bale"][3], b["thatch"][3], b["feed_sack"][3]))
    L[K + "bales"] = "Straw and Fodder Bales from the Hay Baler. Both break a fall like a hay bale."
    v = VAT
    L[K + "bronze_rendering_vat"] = ("The Bronze Rendering Vat boils 4 Bones and %d mB of water into 3 Tallow and a Bone Glue (%d ticks), 6 Fat Scraps into 4 "
                                     "Tallow (%d) and 8 Rotten Flesh into 3 Tallow (%d). It heats itself and holds 4,000 mB of water; the Rendering Vat needs "
                                     "a fire under it and gives less." %
                                     (VAT_WATER, v["tallow_from_bone"][3], v["tallow_from_fat_scrap"][3], v["tallow_from_flesh"][3]))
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
    print("trades chat 4: bone and farm assets, recipes, tags, lang and advancements written")


if __name__ == "__main__":
    main()

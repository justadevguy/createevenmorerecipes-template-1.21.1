#!/usr/bin/env python3
"""Trades update (Workshop Machines), chat 3 (clay and stone): six Andesite-tier Workshop-base benches - the Potter's Wheel (unfired
Pot / Urn / Jug), the Glaze Mill (Clay Slip, Glass Frit, Celadon / Cobalt / Ash Glaze), the Brick Press (green bricks and roof tiles),
the Cob Mixer (Cob Lump, Cob, Wattle and Daub), the Mosaic Tile Cutter (tesserae and four mosaic blocks) and the Stone Carver (Stone
Column, Carved Relief, Gargoyle, Stone Baluster from Ashlar), plus the Pottery Kiln sinks (`kiln_firing/trades/`) and 25 decor blocks.
Writes textures (Pillow, seeded), models, blockstates, loot, every recipe, tags, lang and the advancements `trades/`. Never hand-edit
what it writes. A rerun leaves git status clean.

Usage (from the repo root): python3 tools/trades/gen_trades_clay.py   (after gen_trades_fibre.py / gen_trades_leather.py: it reuses their tools)
Numbers below are quoted in lang, JEI and the guide and mirrored by `trades/clay/Claycraft.java`: change both.
"""

import random
import sys
from pathlib import Path

HERE = Path(__file__).resolve().parent
sys.path.insert(0, str(HERE))
sys.path.insert(0, str(HERE.parent / "frontier"))
sys.path.insert(0, str(HERE.parent / "workshop"))
from trades_common import (ASSETS, DATA, MOD, MODID_DATA, append_tag, asset, build_advancements, fluid, item, mod,  # noqa: E402
                           processing, recipe, result, write_lang)
import gen_tanning as tan  # noqa: E402
import gen_andesite_decor as dec  # noqa: E402
from workshop_common import box  # noqa: E402
from gen_trades_leather import box_block, canvas, fill, put, save, shade  # noqa: E402

# ---- The numbers (quoted in lang, JEI and the guide) -------------------------------------------------------------------
STRESS, HEAVY_STRESS = 4, 6                   # SU per RPM (Claycraft.STRESS / HEAVY_STRESS: the Brick Press and Stone Carver are heavy)
# Potter's Wheel: id -> (inputs [(item, count)], result id, count, ticks)
POTTING = {
    "unfired_pot": ([("minecraft:clay_ball", 3)], "unfired_pot", 1, 80),
    "unfired_urn": ([("minecraft:clay_ball", 5)], "unfired_urn", 1, 120),
    "unfired_jug": ([("minecraft:clay_ball", 2), ("clay_slip", 1)], "unfired_jug", 1, 80),
}
# Glaze Mill (2000 mB water tank): id -> (inputs, result id, count, water mB or 0, ticks)
GLAZE_WATER = 100
GLAZING = {
    "clay_slip": ([("minecraft:clay_ball", 1)], "clay_slip", 2, 100, 50),
    "glass_frit": ([("minecraft:glass", 1)], "glass_frit", 2, 0, 60),
    "glaze_celadon": ([("glass_frit", 2), ("minecraft:moss_block", 1)], "glaze_celadon", 4, GLAZE_WATER, 100),
    "glaze_cobalt": ([("glass_frit", 2), ("minecraft:lapis_lazuli", 1)], "glaze_cobalt", 4, GLAZE_WATER, 100),
    "glaze_ash": ([("glass_frit", 2), ("minecraft:bone_meal", 2)], "glaze_ash", 4, GLAZE_WATER, 100),
}
# Brick Press
PRESSING = {
    "green_brick": ([("minecraft:clay_ball", 3)], "green_brick", 4, 60),
    "green_firebrick": ([("fireclay_ball", 3)], "green_firebrick", 4, 80),
    "green_roof_tile": ([("minecraft:clay_ball", 2), ("clay_slip", 1)], "green_roof_tile", 4, 60),
    "clay_roof_tiles": ([("roof_tile", 4)], "clay_roof_tiles", 2, 60),
}
# Pottery Kiln sinks (100 ticks like the other kiln recipes): unfired ware (+ glaze) -> fired ware; green bricks -> bricks
KILN_TICKS = 100
KILN_SINKS = {"green_brick": "minecraft:brick", "green_firebrick": "firebrick", "green_roof_tile": "roof_tile"}
SHAPES = ["pot", "urn", "jug"]
FINISHES = {"clay": None, "celadon": "glaze_celadon", "cobalt": "glaze_cobalt", "ash": "glaze_ash"}
# Cob Mixer (2000 mB water tank)
COB_WATER, WATTLE_WATER = 200, 100
COBBING = {
    "cob_lump": ([("minecraft:clay_ball", 3), ("#c:sands", 2), ("minecraft:wheat", 2)], "cob_lump", 4, COB_WATER, 80),
    "cob": ([("cob_lump", 4)], "cob", 2, 0, 60),
    "wattle_and_daub": ([("cob_lump", 2), ("wicker_strip", 2)], "wattle_and_daub", 2, WATTLE_WATER, 80),
}
# Mosaic Tile Cutter
MOSAIC = {
    "terracotta_tesserae": ([("minecraft:terracotta", 1)], "terracotta_tesserae", 4, 60),
    "ceramic_tesserae": ([("ceramic_tile", 1)], "ceramic_tesserae", 4, 60),
    "smalti": ([("minecraft:glass", 1)], "smalti", 4, 60),
    "terracotta_mosaic": ([("terracotta_tesserae", 4)], "terracotta_mosaic", 2, 80),
    "ceramic_mosaic": ([("ceramic_tesserae", 4)], "ceramic_mosaic", 2, 80),
    "smalti_mosaic": ([("smalti", 4)], "smalti_mosaic", 2, 80),
    "harlequin_mosaic": ([("ceramic_tesserae", 2), ("smalti", 2)], "harlequin_mosaic", 2, 100),
}
# Stone Carver (all from Ashlar, the Stone Dresser's output)
CARVING = {
    "stone_column": ([("ashlar", 2)], "stone_column", 2, 80),
    "carved_relief": ([("ashlar", 1), ("minecraft:charcoal", 1)], "carved_relief", 1, 100),
    "gargoyle": ([("ashlar", 3), ("minecraft:flint", 2)], "gargoyle", 1, 160),
    "stone_baluster": ([("ashlar", 1), ("minecraft:stick", 1)], "stone_baluster", 4, 60),
}

ITEMS = ["unfired_pot", "unfired_urn", "unfired_jug", "clay_slip", "glass_frit", "glaze_celadon", "glaze_cobalt", "glaze_ash",
         "green_brick", "green_firebrick", "green_roof_tile", "roof_tile", "cob_lump", "terracotta_tesserae", "ceramic_tesserae", "smalti"]
MACHINES = ["potters_wheel", "glaze_mill", "brick_press", "cob_mixer", "mosaic_tile_cutter", "stone_carver"]
WARE = ["%s_%s" % (f, s) for f in FINISHES for s in SHAPES]
ROOF = ["clay_roof_tiles", "clay_roof_tile_stairs", "clay_roof_tile_slab"]
MOSAICS = ["terracotta_mosaic", "ceramic_mosaic", "smalti_mosaic", "harlequin_mosaic"]
COBS = ["cob", "wattle_and_daub"]
CARVED = ["stone_column", "carved_relief", "gargoyle", "stone_baluster"]
DECOR = WARE + ROOF + COBS + MOSAICS + CARVED
BLOCKS = MACHINES + DECOR

TEX = ASSETS / "textures"
ASHLAR = mod("block/frontier2/ashlar")


# ---- Pixel art -------------------------------------------------------------------------------------------------------------

def profile_item(rows, base, seed, handle=None):
    """A piece of ware drawn from rows of half-widths (top row first, starting at y = 2); optional (x, y) handle pixels."""
    img = canvas()
    rnd = random.Random(seed)
    for k, hw in enumerate(rows):
        y = 2 + k
        for x in range(16):
            if abs(x - 7.5) <= hw:
                edge = abs(x - 7.5) > hw - 1
                put(img, [(x, y)], shade(base, (0.82 if edge else 1.0) + rnd.uniform(-0.05, 0.05)))
    for x, y in handle or []:
        put(img, [(x, y)], shade(base, 0.9))
    put(img, [(5, 7), (5, 8)], shade(base, 1.2))
    return img


def brick_item(base, seed):
    img = canvas()
    rnd = random.Random(seed)
    for y in range(5, 12):
        for x in range(2, 14):
            edge = y in (5, 11) or x in (2, 13)
            put(img, [(x, y)], shade(base, (0.84 if edge else 1.0) + rnd.uniform(-0.05, 0.05)))
    put(img, [(4, 7), (5, 7), (9, 9), (10, 9)], shade(base, 0.8))
    return img


def tile_item(base, seed):
    """A curved roof tile: rows of a gentle scallop."""
    img = canvas()
    rnd = random.Random(seed)
    for y in range(3, 13):
        for x in range(2, 14):
            f = 1.08 if y % 4 in (0, 1) else 0.88
            put(img, [(x, y)], shade(base, f + rnd.uniform(-0.04, 0.04)))
    return img


def cob_lump_item():
    img = canvas()
    rnd = random.Random(851)
    for y in range(16):
        for x in range(16):
            if (x - 7.5) ** 2 + (y - 8) ** 2 <= 30:
                put(img, [(x, y)], shade((166, 128, 84), 1 + rnd.uniform(-0.1, 0.1)))
    for _ in range(10):
        x, y = rnd.randint(4, 11), rnd.randint(4, 12)
        put(img, [(x, y), (x + 1, y)], (226, 196, 106))
    return img


def slip_item():
    img = canvas()
    rnd = random.Random(852)
    for y in range(8, 14):                                # a bowl with a rim, filled with grey-brown paste
        hw = 6 - max(0, y - 11)
        for x in range(16):
            if abs(x - 7.5) <= hw:
                put(img, [(x, y)], shade((118, 92, 66), 1 + rnd.uniform(-0.05, 0.05)))
    for x in range(2, 14):
        put(img, [(x, 7)], (150, 120, 88))
    for y in (5, 6):
        for x in range(3, 13):
            put(img, [(x, y)], shade((176, 160, 150), 1 + rnd.uniform(-0.06, 0.06)))
    return img


def frit_item():
    img = canvas()
    rnd = random.Random(853)
    for _ in range(40):
        x, y = rnd.randint(3, 12), rnd.randint(6, 13)
        if (x - 7.5) ** 2 / 36 + (y - 10) ** 2 / 16 <= 1:
            put(img, [(x, y)], shade((226, 238, 244), rnd.uniform(0.85, 1.05)))
    return img


def jar_item(colour, seed):
    img = canvas()
    rnd = random.Random(seed)
    for y in range(6, 14):
        for x in range(4, 12):
            if (x in (4, 11)) and y in (6, 13):
                continue
            put(img, [(x, y)], shade((178, 134, 98), 1 + rnd.uniform(-0.05, 0.05)))
    for y in range(8, 13):                                # the glaze band
        for x in range(4, 12):
            put(img, [(x, y)], shade(colour, 1 + rnd.uniform(-0.06, 0.06)))
    for x in range(6, 10):
        put(img, [(x, 4), (x, 5)], (150, 112, 80))
    put(img, [(5, 3), (6, 3), (7, 3), (8, 3), (9, 3), (10, 3)], (196, 160, 118))
    return img


def tesserae_item(colours, seed):
    img = canvas()
    rnd = random.Random(seed)
    for k, (ox, oy) in enumerate(((1, 1), (8, 1), (1, 8), (8, 8))):
        for y in range(oy, oy + 6):
            for x in range(ox, ox + 6):
                edge = y in (oy, oy + 5) or x in (ox, ox + 5)
                put(img, [(x, y)], shade(colours[k % len(colours)], (0.8 if edge else 1.0) + rnd.uniform(-0.04, 0.04)))
    return img


def ware_tex(base, band, seed):
    img = fill(base, seed, 0.05)
    for y in (3, 4, 11, 12):                              # two glaze bands
        for x in range(16):
            put(img, [(x, y)], shade(band, 1.0 + ((x + y) % 2) * 0.06))
    return img


def roof_tex():
    base = (186, 98, 66)
    img = canvas()
    rnd = random.Random(861)
    for y in range(16):
        for x in range(16):
            row, off = y // 4, (2 if (y // 4) % 2 else 0)
            f = 0.82 if y % 4 == 3 else (1.12 if y % 4 == 0 else 1.0)
            if (x + off) % 4 == 0:
                f *= 0.9
            put(img, [(x, y)], shade(base, f + rnd.uniform(-0.04, 0.04)))
    return img


def cob_tex(daub=False):
    rnd = random.Random(862 if not daub else 863)
    img = fill((176, 140, 96) if not daub else (214, 196, 158), 862 if not daub else 863, 0.07)
    if not daub:
        for _ in range(14):
            x, y = rnd.randint(0, 14), rnd.randint(0, 15)
            put(img, [(x, y), (x + 1, y)], (228, 200, 112))
    else:
        for i in (0, 5, 10):                              # the wattle: sticks showing through the daub in a lattice
            for k in range(16):
                put(img, [(k, i + 1), (i + 1, k)], (126, 92, 56))
        put(img, [(x, 15) for x in range(16)] + [(15, y) for y in range(16)], (190, 170, 130))
    return img


def mosaic_tex(colours, seed):
    img = canvas()
    rnd = random.Random(seed)
    for cy in range(4):
        for cx in range(4):
            c = colours[(cx + cy * 2 + rnd.randint(0, 2)) % len(colours)]
            for y in range(4):
                for x in range(4):
                    grout = x == 3 or y == 3
                    put(img, [(cx * 4 + x, cy * 4 + y)], (188, 184, 172) if grout else shade(c, 1 + rnd.uniform(-0.08, 0.08)))
    return img


def column_tex(top):
    img = canvas()
    rnd = random.Random(871 if top else 872)
    base = (186, 184, 176)
    for y in range(16):
        for x in range(16):
            if top:
                d = max(abs(x - 7.5), abs(y - 7.5))
                f = 0.84 if d > 6.5 else (1.06 if int(d) % 3 == 0 else 0.96)
            else:
                f = 0.84 if x % 5 == 0 else (1.08 if x % 5 in (2, 3) else 1.0)
            put(img, [(x, y)], shade(base, f + rnd.uniform(-0.03, 0.03)))
    return img


def relief_tex():
    img = fill((184, 182, 174), 873, 0.04)
    for k in range(16):                                   # a border and a four-petal flower in relief
        put(img, [(k, 0), (k, 15), (0, k), (15, k)], (148, 146, 138))
        put(img, [(k, 1), (1, k)], (206, 204, 196))
    for dx, dy in ((0, -2), (0, 2), (-2, 0), (2, 0)):
        put(img, [(8 + dx, 8 + dy), (7 + dx, 7 + dy), (8 + dx, 7 + dy), (7 + dx, 8 + dy)], (210, 208, 200))
    put(img, [(7, 7), (8, 7), (7, 8), (8, 8)], (140, 138, 130))
    return img


def textures():
    save("item/trades/unfired_pot", profile_item([4, 5, 5, 5, 5, 5, 5, 5, 4, 3, 3], (158, 148, 140), 841))
    save("item/trades/unfired_urn", profile_item([3, 2, 2, 3, 5, 6, 6, 5, 4, 3, 3], (158, 148, 140), 842, [(2, 7), (13, 7)]))
    save("item/trades/unfired_jug", profile_item([2, 2, 2, 3, 4, 5, 5, 5, 5, 4, 3], (158, 148, 140), 843, [(12, 6), (13, 7), (13, 8), (12, 9)]))
    save("item/trades/clay_slip", slip_item())
    save("item/trades/glass_frit", frit_item())
    save("item/trades/glaze_celadon", jar_item((150, 190, 164), 844))
    save("item/trades/glaze_cobalt", jar_item((52, 86, 176), 845))
    save("item/trades/glaze_ash", jar_item((186, 184, 174), 846))
    save("item/trades/green_brick", brick_item((156, 146, 136), 847))
    save("item/trades/green_firebrick", brick_item((196, 182, 144), 848))
    save("item/trades/green_roof_tile", tile_item((156, 146, 136), 849))
    save("item/trades/roof_tile", tile_item((186, 98, 66), 850))
    save("item/trades/cob_lump", cob_lump_item())
    save("item/trades/terracotta_tesserae", tesserae_item([(172, 98, 70), (150, 84, 60)], 854))
    save("item/trades/ceramic_tesserae", tesserae_item([(238, 236, 228), (206, 204, 196)], 855))
    save("item/trades/smalti", tesserae_item([(48, 120, 168), (60, 150, 140), (36, 92, 140)], 856))
    clay = (176, 104, 74)
    for finish, band in (("clay", (140, 78, 54)), ("celadon", (150, 190, 164)), ("cobalt", (52, 86, 176)), ("ash", (186, 184, 174))):
        save("block/trades/ware_" + finish, ware_tex(clay if finish == "clay" else (224, 214, 196), band, 860 + len(finish)))
    save("block/trades/clay_roof_tiles", roof_tex())
    save("block/trades/cob", cob_tex())
    save("block/trades/wattle_and_daub", cob_tex(True))
    save("block/trades/terracotta_mosaic", mosaic_tex([(172, 98, 70), (150, 84, 60), (196, 120, 84)], 864))
    save("block/trades/ceramic_mosaic", mosaic_tex([(238, 236, 228), (214, 212, 204), (190, 200, 210)], 865))
    save("block/trades/smalti_mosaic", mosaic_tex([(48, 120, 168), (60, 150, 140), (36, 92, 140)], 866))
    save("block/trades/harlequin_mosaic", mosaic_tex([(48, 120, 168), (238, 236, 228), (60, 150, 140), (214, 212, 204)], 867))
    save("block/trades/stone_column", column_tex(False))
    save("block/trades/stone_column_top", column_tex(True))
    save("block/trades/carved_relief", relief_tex())


# ---- Models, blockstates, loot ----------------------------------------------------------------------------------------------

def item_models():
    for i in ITEMS:
        asset("models/item/%s.json" % i, {"parent": "minecraft:item/generated", "textures": {"layer0": mod("item/trades/" + i)}})


def cube(bid, tex):
    dec.model("block/" + bid, {"parent": "minecraft:block/cube_all", "textures": {"all": tex}})
    dec.blockstate(bid, {"variants": {"": {"model": dec.mdl(bid)}}})
    dec.item_model(bid, dec.mdl(bid))
    dec.loot(bid)


def ware_boxes(shape):
    if shape == "pot":
        return [box([3, 0, 3], [13, 7, 13], "#w", name="body"), box([2.5, 7, 2.5], [13.5, 9, 13.5], "#w", name="rim"),
                box([4, 9, 4], [12, 9.5, 12], "#dark", name="mouth")]
    if shape == "urn":
        return [box([5, 0, 5], [11, 2, 11], "#w", name="foot"), box([3, 2, 3], [13, 10, 13], "#w", name="belly"),
                box([5, 10, 5], [11, 13, 11], "#w", name="neck"), box([4, 13, 4], [12, 15, 12], "#w", name="lip"),
                box([1.5, 6, 7], [3, 11, 9], "#w", name="handle_w"), box([13, 6, 7], [14.5, 11, 9], "#w", name="handle_e")]
    return [box([4, 0, 4], [12, 9, 12], "#w", name="body"), box([6, 9, 6], [10, 13, 10], "#w", name="neck"),
            box([5.5, 13, 5.5], [10.5, 14, 10.5], "#w", name="lip"), box([11.5, 5, 7], [14, 12, 9], "#w", name="handle")]



def decor_assets():
    for finish in FINISHES:
        t = mod("block/trades/ware_" + finish)
        for shape in SHAPES:
            box_block("%s_%s" % (finish, shape), ware_boxes(shape), {"w": t, "dark": "minecraft:block/dark_oak_planks", "particle": t})
    roof = mod("block/trades/clay_roof_tiles")
    cube("clay_roof_tiles", roof)
    tt = {"bottom": roof, "top": roof, "side": roof}
    dec.model("block/clay_roof_tile_stairs", {"parent": "minecraft:block/stairs", "textures": tt})
    dec.model("block/clay_roof_tile_stairs_inner", {"parent": "minecraft:block/inner_stairs", "textures": tt})
    dec.model("block/clay_roof_tile_stairs_outer", {"parent": "minecraft:block/outer_stairs", "textures": tt})
    dec.stairs_blockstate("clay_roof_tile_stairs")
    dec.item_model("clay_roof_tile_stairs", dec.mdl("clay_roof_tile_stairs"))
    dec.loot("clay_roof_tile_stairs")
    dec.model("block/clay_roof_tile_slab", {"parent": "minecraft:block/slab", "textures": tt})
    dec.model("block/clay_roof_tile_slab_top", {"parent": "minecraft:block/slab_top", "textures": tt})
    dec.blockstate("clay_roof_tile_slab", {"variants": {"type=bottom": {"model": dec.mdl("clay_roof_tile_slab")},
                                                         "type=double": {"model": dec.mdl("clay_roof_tiles")},
                                                         "type=top": {"model": dec.mdl("clay_roof_tile_slab_top")}}})
    dec.item_model("clay_roof_tile_slab", dec.mdl("clay_roof_tile_slab"))
    dec.loot("clay_roof_tile_slab", double_slab=True)
    for b in COBS + MOSAICS + ["carved_relief"]:
        cube(b, mod("block/trades/" + b))
    # Stone Column: a rotated pillar
    side, end = mod("block/trades/stone_column"), mod("block/trades/stone_column_top")
    dec.model("block/stone_column", {"parent": "minecraft:block/cube_column", "textures": {"end": end, "side": side}})
    dec.model("block/stone_column_horizontal", {"parent": "minecraft:block/cube_column_horizontal", "textures": {"end": end, "side": side}})
    dec.blockstate("stone_column", {"variants": {"axis=y": {"model": dec.mdl("stone_column")},
                                                  "axis=z": {"model": dec.mdl("stone_column_horizontal"), "x": 90},
                                                  "axis=x": {"model": dec.mdl("stone_column_horizontal"), "x": 90, "y": 90}}})
    dec.item_model("stone_column", dec.mdl("stone_column"))
    dec.loot("stone_column")
    # Gargoyle: a crouching beast on a plinth, wings folded back
    box_block("gargoyle", [
        box([3, 0, 3], [13, 3, 13], "#s", name="plinth"), box([4, 3, 5], [12, 8, 12], "#s", name="body"),
        box([5, 8, 3], [11, 13, 8], "#s", name="head"), box([6, 9, 1.5], [10, 11, 3], "#s", name="snout"),
        box([4, 12, 4], [6, 15, 6], "#s", name="horn_a"), box([10, 12, 4], [12, 15, 6], "#s", name="horn_b"),
        box([2, 5, 8], [4, 12, 14], "#s", name="wing_a"), box([12, 5, 8], [14, 12, 14], "#s", name="wing_b")],
        {"s": ASHLAR, "particle": ASHLAR})
    # Stone Baluster: a turned post
    box_block("stone_baluster", [
        box([4, 0, 4], [12, 2, 12], "#s", name="foot"), box([5, 2, 5], [11, 5, 11], "#s", name="swell_a"),
        box([6, 5, 6], [10, 9, 10], "#s", name="shaft"), box([5, 9, 5], [11, 12, 11], "#s", name="swell_b"),
        box([4, 12, 4], [12, 16, 12], "#s", name="cap")], {"s": ASHLAR, "particle": ASHLAR})
    for m in MACHINES:
        tan.loot_table(m)


# ---- Machines --------------------------------------------------------------------------------------------------------------

def tex(wood, log, extra=None):
    t = {"casing": "create:block/andesite_casing", "wood": "minecraft:block/" + wood, "log": "minecraft:block/" + log,
         "iron": "minecraft:block/iron_block", "axis": "create:block/axis", "axis_top": "create:block/axis_top",
         "clay": "minecraft:block/clay", "stone": "minecraft:block/smooth_stone", "brick": "minecraft:block/bricks",
         "mud": "minecraft:block/mud", "terracotta": "minecraft:block/terracotta", "water": "minecraft:block/water_still",
         "ashlar": ASHLAR, "tile": mod("block/trades/ceramic_mosaic"), "particle": "minecraft:block/" + wood}
    t.update(extra or {})
    return t


def plinth():
    return box([0, 0, 0], [16, 3, 16], "#casing", name="plinth")


def potter_frame():
    return [
        plinth(),
        box([1, 3, 1], [3, 9, 3], "#wood", name="leg_a"), box([13, 3, 1], [15, 9, 3], "#wood", name="leg_b"),
        box([1, 3, 13], [3, 9, 15], "#wood", name="leg_c"), box([13, 3, 13], [15, 9, 15], "#wood", name="leg_d"),
        box([1, 9, 1], [15, 10, 15], "#log", name="top"), box([2, 10, 2], [6, 12, 6], "#clay", name="clay_block"),
    ]


def potter_disc():
    return [
        tan.shaft([6, 3, 6], [10, 11, 10]),
        box([4, 10, 4], [12, 11, 12], "#log", name="wheel_head"), box([6, 11, 6], [10, 14, 10], "#clay", name="clay_lump"),
    ]


def glaze_frame():
    return [
        plinth(),
        box([1, 3, 1], [15, 4, 15], "#wood", name="floor"),
        box([1, 4, 1], [15, 10, 2], "#wood", name="wall_n"), box([1, 4, 14], [15, 10, 15], "#wood", name="wall_s"),
        box([1, 4, 2], [2, 10, 14], "#wood", name="wall_w"), box([14, 4, 2], [15, 10, 14], "#wood", name="wall_e"),
        box([2, 4, 2], [14, 8, 14], "#clay", name="slip"),
    ]


def glaze_stone():
    return [
        tan.shaft([6, 3, 6], [10, 14, 10]),
        box([3, 8, 3], [13, 10, 13], "#stone", name="runner"), box([7.5, 10, 2], [8.5, 11, 14], "#log", name="arm"),
    ]


def press_frame():
    return [
        plinth(),
        box([2, 3, 2], [14, 7, 14], "#brick", name="mould"), box([4, 7, 4], [12, 8, 12], "#clay", name="clay_bed"),
        box([1, 3, 1], [3, 16, 3], "#wood", name="post_a"), box([13, 3, 1], [15, 16, 3], "#wood", name="post_b"),
        box([1, 14, 1], [15, 16, 3], "#log", name="head"),
    ]


def press_ram():
    return [
        tan.shaft([6, 3, 6], [10, 14, 10]),
        box([4, 8, 4], [12, 10, 12], "#iron", name="platen"), box([5, 10, 5], [11, 11, 11], "#log", name="collar"),
    ]


def cob_frame():
    return [
        plinth(),
        box([1, 3, 1], [15, 4, 15], "#wood", name="floor"),
        box([1, 4, 1], [15, 11, 2], "#log", name="wall_n"), box([1, 4, 14], [15, 11, 15], "#log", name="wall_s"),
        box([1, 4, 2], [2, 11, 14], "#log", name="wall_w"), box([14, 4, 2], [15, 11, 14], "#log", name="wall_e"),
        box([2, 4, 2], [14, 9, 14], "#mud", name="cob"),
    ]


def cob_paddle():
    return [
        tan.shaft([6, 3, 6], [10, 15, 10]),
        box([3, 9, 7.5], [13, 11, 8.5], "#wood", name="paddle_x"), box([7.5, 7, 3], [8.5, 9, 13], "#wood", name="paddle_z"),
    ]


def mosaic_frame():
    return [
        plinth(),
        box([1, 3, 1], [3, 8, 3], "#wood", name="leg_a"), box([13, 3, 1], [15, 8, 3], "#wood", name="leg_b"),
        box([1, 3, 13], [3, 8, 15], "#wood", name="leg_c"), box([13, 3, 13], [15, 8, 15], "#wood", name="leg_d"),
        box([0, 8, 0], [16, 10, 16], "#stone", name="table"), box([2, 10, 2], [8, 12, 8], "#tile", name="tile_stack"),
        box([10, 10, 10], [14, 11, 14], "#terracotta", name="offcut"),
    ]


def mosaic_saw():
    return [
        tan.shaft([6, 3, 6], [10, 13, 10]),
        box([3, 11, 7.5], [13, 12.5, 8.5], "#iron", name="saw_x"), box([7.5, 11, 3], [8.5, 12.5, 13], "#iron", name="saw_z"),
        box([5, 10, 5], [11, 11, 11], "#iron", name="arbor"),
    ]


def carver_frame():
    return [
        plinth(),
        box([1, 3, 1], [15, 6, 15], "#wood", name="bench"),
        box([3, 6, 3], [13, 11, 13], "#ashlar", name="block"), box([1, 6, 12], [3, 9, 15], "#iron", name="mallet_rest"),
    ]


def carver_chisel():
    return [
        tan.shaft([6, 3, 6], [10, 14, 10]),
        box([3, 12, 7.5], [13, 13, 8.5], "#iron", name="arm_x"), box([7.5, 12, 3], [8.5, 13, 13], "#log", name="arm_z"),
        box([3, 8, 7], [5, 13, 9], "#iron", name="chisel"), box([11, 8, 7], [13, 13, 9], "#iron", name="hammer"),
    ]


def machines():
    tan.machine("potters_wheel", tex("jungle_planks", "stripped_jungle_log"), potter_frame(), ("casing", "wood", "log", "clay"),
                "disc", potter_disc(), ("axis", "axis_top", "log", "clay"))
    tan.machine("glaze_mill", tex("spruce_planks", "stripped_spruce_log"), glaze_frame(), ("casing", "wood", "clay"),
                "stone", glaze_stone(), ("axis", "axis_top", "stone", "log"))
    tan.machine("brick_press", tex("dark_oak_planks", "stripped_dark_oak_log"), press_frame(), ("casing", "wood", "log", "brick", "clay"),
                "ram", press_ram(), ("axis", "axis_top", "iron", "log"))
    tan.machine("cob_mixer", tex("oak_planks", "stripped_oak_log"), cob_frame(), ("casing", "wood", "log", "mud"),
                "paddle", cob_paddle(), ("axis", "axis_top", "wood"))
    tan.machine("mosaic_tile_cutter", tex("birch_planks", "stripped_birch_log"), mosaic_frame(),
                ("casing", "wood", "stone", "tile", "terracotta"), "saw", mosaic_saw(), ("axis", "axis_top", "iron"))
    tan.machine("stone_carver", tex("acacia_planks", "stripped_acacia_log"), carver_frame(), ("casing", "wood", "ashlar", "iron"),
                "chisel", carver_chisel(), ("axis", "axis_top", "iron", "log"))
    stone = [mod(m) for m in MACHINES] + [mod(b) for b in WARE + ROOF + MOSAICS + CARVED]
    append_tag(DATA / "minecraft/tags/block/mineable/pickaxe.json", stone)
    append_tag(DATA / "minecraft/tags/block/mineable/shovel.json", [mod(b) for b in COBS])
    for kind, ids in (("stairs", [mod("clay_roof_tile_stairs")]), ("slabs", [mod("clay_roof_tile_slab")])):
        append_tag(DATA / ("minecraft/tags/block/%s.json" % kind), ids)
        append_tag(DATA / ("minecraft/tags/item/%s.json" % kind), ids)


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
    for machine, x in (("potters_wheel", "minecraft:clay_ball"), ("glaze_mill", "minecraft:bowl"), ("brick_press", "minecraft:brick"),
                       ("cob_mixer", "minecraft:mud"), ("mosaic_tile_cutter", "minecraft:amethyst_shard"),
                       ("stone_carver", "minecraft:stone_bricks")):
        shaped(machine, ["XMX", "SCS", "P P"], {**common, "X": x}, machine)

    for rtype, table in (("potting", POTTING), ("brick_pressing", PRESSING), ("mosaic_cutting", MOSAIC), ("stone_carving", CARVING)):
        for rid, (inputs, out, count, ticks) in table.items():
            processing(mod(rtype), "%s/trades/%s" % (rtype, rid), entries(inputs), [result(out, count)], ticks)
    for rtype, table in (("glaze_milling", GLAZING), ("cob_mixing", COBBING)):
        for rid, (inputs, out, count, water, ticks) in table.items():
            ing = entries(inputs) + ([fluid("minecraft:water", water)] if water else [])
            processing(mod(rtype), "%s/trades/%s" % (rtype, rid), ing, [result(out, count)], ticks)
    # Pottery Kiln sinks: ware (plain or with a glaze) and the green bricks
    for shape in SHAPES:
        for finish, glaze in FINISHES.items():
            ing = [item("unfired_" + shape)] + ([item(glaze)] if glaze else [])
            processing(mod("kiln_firing"), "kiln_firing/trades/%s_%s" % (finish, shape), ing, [result("%s_%s" % (finish, shape))], KILN_TICKS)
    for green, fired in KILN_SINKS.items():
        processing(mod("kiln_firing"), "kiln_firing/trades/" + green, [item(green)], [result(fired)], KILN_TICKS)
    # Roof tile blocks
    shaped("clay_roof_tile_stairs", ["S  ", "SS ", "SSS"], {"S": "clay_roof_tiles"}, "clay_roof_tile_stairs", 4, "building")
    shaped("clay_roof_tile_slab", ["SSS"], {"S": "clay_roof_tiles"}, "clay_roof_tile_slab", 6, "building")
    stonecut("clay_roof_tiles", "clay_roof_tile_stairs", 1)
    stonecut("clay_roof_tiles", "clay_roof_tile_slab", 2)


# ---- Tags ------------------------------------------------------------------------------------------------------------------

def tags():
    append_tag(MODID_DATA / "tags/item/trades_items.json", [mod(i) for i in ITEMS + MACHINES + DECOR])


# ---- Advancements ----------------------------------------------------------------------------------------------------------

TREE = [
    ("potters_wheel", "root", "place", "potters_wheel", "task", "Wheel of Fortune", "Place a Potter's Wheel"),
    ("unfired_ware", "potters_wheel", "own", ["unfired_pot", "unfired_urn", "unfired_jug"], "task", "Raw Talent",
     "Throw a Pot, an Urn or a Jug on the Potter's Wheel"),
    ("fired_ware", "unfired_ware", "own", ["clay_pot", "clay_urn", "clay_jug"], "task", "Fired Up", "Fire a piece of ware in the Pottery Kiln"),
    ("glaze_mill", "root", "place", "glaze_mill", "task", "Slip of the Tongue", "Place a Glaze Mill"),
    ("special_glaze", "glaze_mill", "own", ["glaze_celadon", "glaze_cobalt", "glaze_ash"], "task", "Glaze Craze",
     "Grind a Celadon, Cobalt or Ash Glaze"),
    ("glazed_ware", "special_glaze", "own", ["celadon_pot", "celadon_urn", "celadon_jug", "cobalt_pot", "cobalt_urn", "cobalt_jug",
                                             "ash_pot", "ash_urn", "ash_jug"], "goal", "Glazed and Confused", "Fire glazed ware in the Pottery Kiln"),
    ("brick_press", "root", "place", "brick_press", "task", "Pressed Into Service", "Place a Brick Press"),
    ("green_brick", "brick_press", "own", ["green_brick", "green_firebrick"], "task", "Green Thumb", "Press green bricks"),
    ("roof_tiles", "brick_press", "own", ["clay_roof_tiles"], "goal", "Tiled Roof", "Press Clay Roof Tiles"),
    ("cob_mixer", "root", "place", "cob_mixer", "task", "Mud Pie", "Place a Cob Mixer"),
    ("wattle", "cob_mixer", "own", ["wattle_and_daub", "cob"], "task", "Wattle Do", "Mix Cob or Wattle and Daub"),
    ("mosaic_tile_cutter", "root", "place", "mosaic_tile_cutter", "task", "Piece Work", "Place a Mosaic Tile Cutter"),
    ("mosaic", "mosaic_tile_cutter", "own", MOSAICS, "goal", "Tessellation Station", "Lay a mosaic block"),
    ("stone_carver", "root", "place", "stone_carver", "task", "Chip Shot", "Place a Stone Carver"),
    ("gargoyle", "stone_carver", "own", ["gargoyle"], "goal", "Gargoyle Guardian", "Carve a Gargoyle"),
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
    for k, v in {"unfired_pot": "Unfired Pot", "unfired_urn": "Unfired Urn", "unfired_jug": "Unfired Jug", "clay_slip": "Clay Slip",
                 "glass_frit": "Glass Frit", "glaze_celadon": "Celadon Glaze", "glaze_cobalt": "Cobalt Glaze", "glaze_ash": "Ash Glaze",
                 "green_brick": "Green Brick", "green_firebrick": "Green Firebrick", "green_roof_tile": "Green Roof Tile",
                 "roof_tile": "Roof Tile", "cob_lump": "Cob Lump", "terracotta_tesserae": "Terracotta Tesserae",
                 "ceramic_tesserae": "Ceramic Tesserae", "smalti": "Smalti"}.items():
        L[I + k] = v
    names = {"potters_wheel": "Potter's Wheel", "glaze_mill": "Glaze Mill", "brick_press": "Brick Press", "cob_mixer": "Cob Mixer",
             "mosaic_tile_cutter": "Mosaic Tile Cutter", "stone_carver": "Stone Carver",
             "clay_roof_tiles": "Clay Roof Tiles", "clay_roof_tile_stairs": "Clay Roof Tile Stairs", "clay_roof_tile_slab": "Clay Roof Tile Slab",
             "cob": "Cob", "wattle_and_daub": "Wattle and Daub", "terracotta_mosaic": "Terracotta Mosaic", "ceramic_mosaic": "Ceramic Mosaic",
             "smalti_mosaic": "Smalti Mosaic", "harlequin_mosaic": "Harlequin Mosaic", "stone_column": "Stone Column",
             "carved_relief": "Carved Relief", "gargoyle": "Gargoyle", "stone_baluster": "Stone Baluster"}
    for finish in FINISHES:
        for shape in SHAPES:
            names["%s_%s" % (finish, shape)] = "%s %s" % (finish.capitalize(), shape.capitalize())
    for k, v in names.items():
        L[B + k] = v

    bench = ["When powered from below", "When its output is full"]
    stall = "It _stalls_ until there is room."
    water = "Water comes in through pipes on any side but the shaft (2,000 mB tank)."
    three = "It has 3 input slots and 9 output slots."

    tip(B + "potters_wheel", "Throws _Clay Balls_ into unfired Pots, Urns and Jugs for the Pottery Kiln.", bench,
        ["Throws what funnels, chutes, belts or arms put in, faster the faster it turns. " + three, stall])
    tip(B + "glaze_mill", "Grinds _Clay_ into Slip and _Glass_ into Frit, and mixes Frit into Celadon, Cobalt and Ash Glazes.", bench,
        ["Grinds what is put in, faster the faster it turns. " + three + " " + water, stall])
    tip(B + "brick_press", "Presses _Clay Balls_ and Fireclay into green bricks and roof tiles for the Pottery Kiln.", bench,
        ["Presses what is put in, faster the faster it turns. " + three, stall])
    tip(B + "cob_mixer", "Treads _Clay_, sand and straw into Cob, and Cob into Wattle and Daub.", bench,
        ["Mixes what is put in, faster the faster it turns. " + three + " " + water, stall])
    tip(B + "mosaic_tile_cutter", "Cuts _Terracotta_, Ceramic Tiles and Glass into tesserae and sets them as mosaics.", bench,
        ["Cuts what is put in, faster the faster it turns. " + three, stall])
    tip(B + "stone_carver", "Carves _Ashlar_ into columns, reliefs, gargoyles and balusters.", bench,
        ["Carves what is put in, faster the faster it turns. " + three, stall])

    tip(I + "unfired_pot", "A thrown pot, still soft. Fire it in the Pottery Kiln, with a Celadon, Cobalt or Ash Glaze to glaze it.")
    tip(I + "unfired_urn", "A thrown urn, still soft. Fire it in the Pottery Kiln, with a Celadon, Cobalt or Ash Glaze to glaze it.")
    tip(I + "unfired_jug", "A thrown jug, still soft. Fire it in the Pottery Kiln, with a Celadon, Cobalt or Ash Glaze to glaze it.")
    tip(I + "clay_slip", "A thin paste of clay for handles and joints. Used in Jugs and Roof Tiles.")
    tip(I + "glass_frit", "Ground glass. Two Frit and a mineral make 4 glazes at the Glaze Mill.")
    tip(I + "glaze_celadon", "A pale green glaze. Fire it with unfired ware in the Pottery Kiln.")
    tip(I + "glaze_cobalt", "A deep blue glaze. Fire it with unfired ware in the Pottery Kiln.")
    tip(I + "glaze_ash", "A soft grey glaze. Fire it with unfired ware in the Pottery Kiln.")
    tip(I + "green_brick", "A pressed brick, still soft. Fire it in the Pottery Kiln for a Brick.")
    tip(I + "green_firebrick", "A pressed firebrick, still soft. Fire it in the Pottery Kiln for a Firebrick.")
    tip(I + "green_roof_tile", "A pressed roof tile, still soft. Fire it in the Pottery Kiln for a Roof Tile.")
    tip(I + "roof_tile", "A fired roof tile. 4 are set into 2 Clay Roof Tiles blocks at the Brick Press.")
    tip(I + "cob_lump", "Clay, sand and straw trodden together. Sets into Cob and Wattle and Daub at the Cob Mixer.")
    tip(I + "terracotta_tesserae", "Cut terracotta chips. 4 are set into 2 Terracotta Mosaic blocks.")
    tip(I + "ceramic_tesserae", "Cut ceramic chips. 4 are set into 2 Ceramic Mosaic blocks.")
    tip(I + "smalti", "Cut glass chips. 4 are set into 2 Smalti Mosaic blocks.")
    for k in WARE:
        tip(B + k, "A piece of fired pottery for show.")
    tip(B + "clay_roof_tiles", "Overlapping fired roof tiles.")
    tip(B + "clay_roof_tile_stairs", "A stair of clay roof tiles.")
    tip(B + "clay_roof_tile_slab", "A slab of clay roof tiles.")
    tip(B + "cob", "Trodden clay, sand and straw.")
    tip(B + "wattle_and_daub", "Cob set on a lattice of sticks.")
    tip(B + "terracotta_mosaic", "A mosaic of terracotta chips.")
    tip(B + "ceramic_mosaic", "A mosaic of white ceramic chips.")
    tip(B + "smalti_mosaic", "A mosaic of blue and green glass chips.")
    tip(B + "harlequin_mosaic", "A mosaic of ceramic and glass chips.")
    tip(B + "stone_column", "A fluted column. Lies down when placed sideways.")
    tip(B + "carved_relief", "A stone panel carved with a flower.")
    tip(B + "gargoyle", "A crouching stone beast with folded wings.")
    tip(B + "stone_baluster", "A turned stone post.")

    for k, v in {"potting": "Potting", "glaze_milling": "Glaze Milling", "brick_pressing": "Brick Pressing", "cob_mixing": "Cob Mixing",
                 "mosaic_cutting": "Mosaic Cutting", "stone_carving": "Stone Carving"}.items():
        L["createevenmorerecipes.recipe." + k] = v
    K = "createevenmorerecipes.info.trades."
    p = POTTING
    L[K + "potters_wheel"] = ("The Potter's Wheel throws 3 Clay Balls into an Unfired Pot (%d ticks), 5 into an Unfired Urn (%d) and 2 Clay Balls and a "
                              "Clay Slip into an Unfired Jug (%d). The Pottery Kiln fires them into a Clay Pot, Urn or Jug; with a Celadon, Cobalt or "
                              "Ash Glaze in its glaze slot they come out glazed (%d ticks each)." %
                              (p["unfired_pot"][3], p["unfired_urn"][3], p["unfired_jug"][3], KILN_TICKS))
    L[K + "unfired_ware"] = ("Thrown at the Potter's Wheel. The Pottery Kiln fires it in %d ticks; put a Celadon, Cobalt or Ash Glaze in the glaze slot for "
                             "glazed ware." % KILN_TICKS)
    g = GLAZING
    L[K + "glaze_mill"] = ("The Glaze Mill grinds 1 Clay Ball and %d mB of water into 2 Clay Slip (%d ticks) and 1 Glass into 2 Glass Frit (%d). Mixed with "
                           "%d mB of water, 2 Frit and a Moss Block make 4 Celadon Glaze, 2 Frit and a Lapis Lazuli 4 Cobalt Glaze and 2 Frit and 2 Bone "
                           "Meal 4 Ash Glaze (%d ticks each)." %
                           (g["clay_slip"][3], g["clay_slip"][4], g["glass_frit"][4], GLAZE_WATER, g["glaze_celadon"][4]))
    L[K + "clay_slip"] = "Ground from a Clay Ball and water at the Glaze Mill (1 Ball makes 2). Jugs and Roof Tiles need it."
    L[K + "glass_frit"] = "Ground from Glass at the Glaze Mill (1 Glass makes 2). 2 Frit and a mineral make 4 glazes."
    L[K + "special_glazes"] = ("Celadon (2 Frit + Moss Block), Cobalt (2 Frit + Lapis Lazuli) and Ash Glaze (2 Frit + 2 Bone Meal) come from the Glaze Mill "
                               "(4 per batch, %d mB of water). Put one in the Pottery Kiln's glaze slot with unfired ware." % GLAZE_WATER)
    b = PRESSING
    L[K + "brick_press"] = ("The Brick Press presses 3 Clay Balls into 4 Green Bricks (%d ticks), 3 Fireclay Balls into 4 Green Firebricks (%d) and 2 Clay "
                            "Balls and a Clay Slip into 4 Green Roof Tiles (%d), and sets 4 fired Roof Tiles into 2 Clay Roof Tiles blocks (%d). "
                            "The Pottery Kiln fires the green pieces (%d ticks)." %
                            (b["green_brick"][3], b["green_firebrick"][3], b["green_roof_tile"][3], b["clay_roof_tiles"][3], KILN_TICKS))
    L[K + "green_bricks"] = "Pressed at the Brick Press (3 clay make 4). The Pottery Kiln fires them into Bricks, Firebricks or Roof Tiles."
    L[K + "roof_tile"] = "Fired from a Green Roof Tile. 4 Roof Tiles are set into 2 Clay Roof Tiles blocks at the Brick Press; stairs and slabs by crafting or stonecutter."
    c = COBBING
    L[K + "cob_mixer"] = ("The Cob Mixer treads 3 Clay Balls, 2 sand, 2 Wheat and %d mB of water into 4 Cob Lumps (%d ticks), sets 4 Lumps into 2 Cob "
                          "(%d) and 2 Lumps, 2 Wicker Strips and %d mB of water into 2 Wattle and Daub (%d)." %
                          (COB_WATER, c["cob_lump"][4], c["cob"][4], WATTLE_WATER, c["wattle_and_daub"][4]))
    L[K + "cob_lump"] = "Trodden at the Cob Mixer from clay, sand, wheat and water. Sets into Cob and Wattle and Daub there."
    m = MOSAIC
    L[K + "mosaic_tile_cutter"] = ("The Mosaic Tile Cutter cuts 1 Terracotta, Ceramic Tile or Glass into 4 tesserae (%d ticks) and sets 4 of one kind into "
                                   "2 mosaic blocks (%d); 2 Ceramic Tesserae and 2 Smalti make 2 Harlequin Mosaic (%d)." %
                                   (m["terracotta_tesserae"][3], m["terracotta_mosaic"][3], m["harlequin_mosaic"][3]))
    L[K + "tesserae"] = "Cut from Terracotta, Ceramic Tiles or Glass at the Mosaic Tile Cutter (1 makes 4). Set 4 into 2 mosaic blocks there."
    s = CARVING
    L[K + "stone_carver"] = ("The Stone Carver carves 2 Ashlar into 2 Stone Columns (%d ticks), 1 Ashlar and a Charcoal into a Carved Relief (%d), 1 Ashlar and a "
                             "Stick into 4 Stone Balusters (%d) and 3 Ashlar and 2 Flint into a Gargoyle (%d). Ashlar comes from the Stone Dresser." %
                             (s["stone_column"][3], s["carved_relief"][3], s["stone_baluster"][3], s["gargoyle"][3]))
    L[K + "clay_ware"] = "Pots, Urns and Jugs from the Pottery Kiln: plain clay, or glazed Celadon, Cobalt or Ash. Thrown at the Potter's Wheel."
    L[K + "mosaics"] = "Mosaic blocks from the Mosaic Tile Cutter: Terracotta, Ceramic, Smalti and Harlequin."
    L[K + "cob_blocks"] = "Cob and Wattle and Daub from the Cob Mixer."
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
    print("trades chat 3: clay and stone assets, recipes, tags, lang and advancements written")


if __name__ == "__main__":
    main()

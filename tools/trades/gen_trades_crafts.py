#!/usr/bin/env python3
"""Trades update (Workshop Machines), chat 6 (crafts): five Andesite-tier Workshop-base benches - the Candle Dipper (candles from
Tallow, Beeswax, Rendered Tallow and Paraffin Wax), the Wax Press (Beeswax from Honeycomb, waxed copper), the Tincture Press (Herbal
Tincture, poultices and salves), the Toolwright's Bench (Scythe, Billhook, Pitchfork) and the Scribe's Desk (Parchment, Quill, Ink Pot,
Scroll, Book and Quill) - and one Brass bench, the Watchmaker's Bench (Watch Movement, Pocket Watch, Clock, Clockwork Timer). Also the
Clockwork Timer (a kinetic redstone clock), three decor blocks (Beeswax Block, Hanging Scroll, Tool Rack) and the crafting sinks.
Writes textures (Pillow, seeded), models, blockstates, loot, every recipe, tags, lang and the advancements `trades/`. Never hand-edit
what it writes. A rerun leaves git status clean.

Usage (from the repo root): python3 tools/trades/gen_trades_crafts.py   (after gen_trades_fibre.py / _leather.py / _clay.py / _farm.py /
_forage.py)
Numbers below are quoted in lang, JEI and the guide and mirrored by `trades/crafts/Handicrafts.java` and the item / timer classes:
change both.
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

# Recipes that share a grid get their signature item back when this script exits (tools/recipe_variants.py).
sys.path.insert(0, str(Path(__file__).resolve().parents[1]))
import recipe_variants  # noqa: E402,F401

# ---- The numbers (quoted in lang, JEI and the guide) -------------------------------------------------------------------
STRESS, HEAVY_STRESS, WATCH_STRESS, TIMER_STRESS = 4, 6, 2, 1   # SU per RPM (Handicrafts)
# Candle Dipper (no tank): id -> (inputs [(item, count)], [(result id, count)], water mB, ticks)
DIP = {
    "tallow_candles": ([("rendered_tallow", 2), ("minecraft:string", 1)], [("tallow_candle", 5)], 0, 80),
    "candles_from_tallow": ([("tallow", 2), ("minecraft:string", 1)], [("minecraft:candle", 5)], 0, 80),
    "candles_from_beeswax": ([("beeswax", 2), ("minecraft:string", 1)], [("minecraft:candle", 5)], 0, 80),
    "paraffin_candles": ([("paraffin_wax", 2), ("minecraft:string", 1)], [("paraffin_candle", 9)], 0, 100),
}
# Wax Press (no tank)
WAX = {
    "beeswax": ([("minecraft:honeycomb", 2)], [("beeswax", 3)], 0, 80),
    "beeswax_from_block": ([("minecraft:honeycomb_block", 1)], [("beeswax", 6)], 0, 100),
}
# Waxing: 4 copper blocks + 1 Beeswax -> 4 waxed (vanilla: 1 Honeycomb per block)
WAX_BLOCKS, WAX_TICKS = 4, 60
COPPER_STAGES = ["", "exposed_", "weathered_", "oxidized_"]
for _stage in COPPER_STAGES:
    _block = (_stage + "copper") if _stage else "copper_block"
    WAX["waxed_" + _block] = ([("minecraft:" + _block, WAX_BLOCKS), ("beeswax", 1)], [("minecraft:waxed_" + _block, WAX_BLOCKS)], 0, WAX_TICKS)
    _cut = _stage + "cut_copper"
    WAX["waxed_" + _cut] = ([("minecraft:" + _cut, WAX_BLOCKS), ("beeswax", 1)], [("minecraft:waxed_" + _cut, WAX_BLOCKS)], 0, WAX_TICKS)
# Tincture Press (2000 mB water tank)
TINCT_WATER = 100
TINCT = {
    "tincture_from_herbs": ([("dried_herbs", 4)], [("herbal_tincture", 2)], TINCT_WATER, 100),
    "tincture_from_flowers": ([("#minecraft:small_flowers", 4)], [("herbal_tincture", 1)], TINCT_WATER, 120),
    "poultice": ([("herbal_tincture", 1), ("rendered_tallow", 1)], [("herbal_poultice", 3)], 0, 80),
    "salve": ([("herbal_tincture", 1), ("minecraft:glow_berries", 2), ("beeswax", 1)], [("miners_salve", 3)], 0, 100),
}
# Toolwright's Bench: copper ingots, sticks and a lashing
TOOLS = {
    "scythe": ([("#c:ingots/copper", 3), ("minecraft:stick", 2), ("hemp_twine", 1)], [("scythe", 1)], 0, 120),
    "billhook": ([("#c:ingots/copper", 2), ("minecraft:stick", 1), ("leather_strap", 1)], [("billhook", 1)], 0, 100),
    "pitchfork": ([("#c:ingots/copper", 3), ("minecraft:stick", 2), ("rope", 1)], [("pitchfork", 1)], 0, 100),
}
# Scribe's Desk
SCRIBE = {
    "parchment": ([("scraped_hide", 1)], [("parchment", 2)], 0, 60),
    "quill": ([("minecraft:feather", 1)], [("quill", 1)], 0, 40),
    "ink_pot_from_dye": ([("minecraft:glass_bottle", 1), ("minecraft:black_dye", 2)], [("ink_pot", 1)], 0, 60),
    "ink_pot_from_sac": ([("minecraft:glass_bottle", 1), ("minecraft:ink_sac", 1)], [("ink_pot", 2)], 0, 60),
    "scroll": ([("parchment", 2), ("minecraft:stick", 1), ("ink_pot", 1)], [("scroll", 2)], 0, 80),
    "book_and_quill": ([("parchment", 3), ("quill", 1), ("ink_pot", 1)], [("minecraft:writable_book", 1)], 0, 140),
}
# Brass Watchmaker's Bench
WATCH = {
    "watch_movement": ([("brass_gear", 2), ("create:brass_nugget", 2)], [("watch_movement", 1)], 0, 160),
    "pocket_watch": ([("watch_movement", 1), ("create:brass_sheet", 1), ("minecraft:glass_pane", 1)], [("pocket_watch", 1)], 0, 120),
    "clock": ([("watch_movement", 1), ("minecraft:gold_ingot", 1), ("minecraft:redstone", 1)], [("minecraft:clock", 1)], 0, 100),
    "clockwork_timer": ([("watch_movement", 1), ("create:brass_casing", 1), ("minecraft:redstone", 2)], [("clockwork_timer", 1)], 0, 160),
}
# Clockwork Timer (ClockworkTimerBlockEntity): period = BASE_PERIOD / RPM ticks (at least MIN_PERIOD), a PULSE-tick signal
TIMER_BASE, TIMER_MIN, TIMER_PULSE = 1280, 4, 2
# Pocket Watch cooldown (PocketWatchItem), scythe radius (ScytheItem), billhook / pitchfork speeds
WATCH_COOLDOWN, SCYTHE_SIZE, HEDGE_SPEED, HAY_SPEED = 20, 3, 8, 10

ITEMS = ["beeswax", "herbal_tincture", "parchment", "quill", "ink_pot", "scroll", "watch_movement", "pocket_watch"]
TOOL_ITEMS = ["scythe", "billhook", "pitchfork"]
MACHINES = ["candle_dipper", "wax_press", "tincture_press", "toolwrights_bench", "scribes_desk", "watchmakers_bench"]
DECOR = ["clockwork_timer", "beeswax_block", "hanging_scroll", "tool_rack"]
BLOCKS = MACHINES + DECOR

TEX = ASSETS / "textures"


# ---- Pixel art -------------------------------------------------------------------------------------------------------------

def line(img, a, b, colour):
    """A Bresenham line from a to b."""
    (x0, y0), (x1, y1) = a, b
    dx, dy = abs(x1 - x0), -abs(y1 - y0)
    sx, sy = (1 if x0 < x1 else -1), (1 if y0 < y1 else -1)
    err = dx + dy
    while True:
        put(img, [(x0, y0)], colour)
        if (x0, y0) == (x1, y1):
            return
        e2 = 2 * err
        if e2 >= dy:
            err += dy
            x0 += sx
        if e2 <= dx:
            err += dx
            y0 += sy


def beeswax_item():
    img = canvas()
    rnd = random.Random(1101)
    for cx, cy in ((5, 9), (10, 8), (8, 5)):              # three pale honey-yellow lumps
        for y in range(-2, 3):
            for x in range(-2, 3):
                if abs(x) + abs(y) <= 3:
                    put(img, [(cx + x, cy + y)], shade((238, 200, 84), 1 + rnd.uniform(-0.08, 0.06) + (0.1 if x + y < 0 else 0)))
    return img


def tincture_item():
    img = canvas()
    glass, liquid = (200, 220, 224), (84, 150, 70)
    put(img, [(7, 2), (8, 2), (7, 3), (8, 3)], (150, 110, 70))      # cork
    put(img, [(6, 4), (9, 4), (6, 5), (9, 5)], glass)
    put(img, [(7, 4), (8, 4), (7, 5), (8, 5)], liquid)
    for y in range(6, 14):
        half = 2 + min(3, (y - 6))
        for x in range(8 - half, 8 + half):
            edge = x in (8 - half, 7 + half) or y == 13
            put(img, [(x, y)], glass if edge else shade(liquid, 1.0 + (0.08 if x < 8 else -0.05) + (0.06 if y > 11 else 0)))
    return img


def parchment_item():
    img = canvas()
    rnd = random.Random(1102)
    for y in range(3, 14):
        for x in range(3, 13):
            put(img, [(x, y)], shade((232, 214, 168), 1 + rnd.uniform(-0.05, 0.05)))
    for x in range(3, 13):                                # curled top and bottom edges
        put(img, [(x, 3), (x, 13)], (196, 170, 118))
    for k, y in enumerate((6, 8, 10)):                    # a few faint lines of writing
        put(img, [(x, y) for x in range(5, 11 - k % 2)], (170, 142, 98))
    return img


def quill_item():
    img = canvas()
    line(img, (3, 13), (9, 7), (60, 56, 56))              # the nib and shaft
    for k in range(10):                                   # the feather vane, wider in the middle
        x, y = 8 + k * 0.6, 8 - k * 0.8
        for w in range(-1, 2 if k < 4 or k > 7 else 3):
            put(img, [(round(x + w), round(y - abs(w) * 0.2))], shade((240, 240, 232), 1.0 - 0.06 * abs(w)))
    line(img, (8, 8), (14, 2), (200, 200, 190))
    put(img, [(3, 14)], (30, 30, 34))
    return img


def ink_pot_item():
    img = canvas()
    glass, ink = (96, 104, 126), (28, 30, 52)
    for y in range(7, 14):
        half = 3 + (1 if y > 8 else 0)
        for x in range(8 - half, 8 + half):
            edge = x in (8 - half, 7 + half) or y == 13
            put(img, [(x, y)], glass if edge else shade(ink, 1.0 + (0.4 if (x, y) == (6, 9) else 0)))
    put(img, [(6, 5), (7, 5), (8, 5), (9, 5), (6, 6), (9, 6)], glass)
    put(img, [(7, 6), (8, 6)], ink)
    put(img, [(7, 3), (8, 3), (7, 4), (8, 4)], (150, 110, 70))
    return img


def scroll_item():
    img = canvas()
    rnd = random.Random(1103)
    for y in range(5, 12):
        for x in range(3, 13):
            put(img, [(x, y)], shade((226, 208, 160), 1 + rnd.uniform(-0.05, 0.05) + (0.06 if y < 7 else -0.06 if y > 9 else 0)))
    put(img, [(2, y) for y in range(4, 13)] + [(13, y) for y in range(4, 13)], (122, 84, 50))   # the two rollers
    put(img, [(7, y) for y in range(5, 12)] + [(8, y) for y in range(5, 12)], (168, 44, 40))    # the ribbon
    return img


def movement_item():
    img = canvas()
    for cx, cy, r, col in ((6, 8, 4, (214, 172, 70)), (11, 5, 2, (186, 146, 52)), (11, 11, 2, (230, 192, 96))):
        for y in range(-r, r + 1):
            for x in range(-r, r + 1):
                d = x * x + y * y
                if d <= r * r + 1:
                    put(img, [(cx + x, cy + y)], shade(col, 0.7 if d <= 1 else 1.0 + 0.05 * (x - y) / max(1, r)))
        for ang in range(8):                              # teeth
            tx, ty = cx + round((r + 1) * (1 if ang in (0, 1, 7) else -1 if ang in (3, 4, 5) else 0)), \
                cy + round((r + 1) * (1 if ang in (1, 2, 3) else -1 if ang in (5, 6, 7) else 0))
            put(img, [(tx, ty)], shade(col, 0.85))
    return img


def pocket_watch_item():
    img = canvas()
    gold = (222, 178, 66)
    for y in range(-5, 6):                                # the round case with a white face
        for x in range(-5, 6):
            d = x * x + y * y
            if d <= 30:
                put(img, [(8 + x, 9 + y)], shade(gold, 0.85 + 0.03 * (x - y)) if d >= 20 else (240, 238, 228))
    line(img, (8, 9), (8, 6), (40, 40, 44))               # hands
    line(img, (8, 9), (10, 9), (40, 40, 44))
    put(img, [(7, 3), (8, 3), (7, 2), (8, 2)], gold)      # crown and loop
    put(img, [(6, 1), (9, 1), (6, 0), (9, 0), (7, 0), (8, 0)], shade(gold, 0.8))
    return img


COPPER, COPPER_LIGHT, HANDLE = (184, 115, 62), (226, 160, 104), (118, 84, 52)


def scythe_item():
    img = canvas()
    line(img, (2, 14), (10, 5), HANDLE)
    put(img, [(5, 10)], shade(HANDLE, 1.15))
    for p in ((9, 3), (10, 2), (11, 2), (12, 3), (13, 4), (13, 5), (12, 5), (11, 4), (10, 4)):   # the curved blade
        put(img, [p], COPPER)
    put(img, [(10, 2), (11, 2), (12, 3), (13, 4)], COPPER_LIGHT)
    put(img, [(9, 4), (10, 5)], shade(COPPER, 0.8))
    return img


def billhook_item():
    img = canvas()
    line(img, (2, 14), (9, 7), HANDLE)
    for p in ((9, 6), (10, 5), (11, 4), (12, 4), (13, 5), (13, 6), (12, 7), (11, 7), (12, 6), (11, 5), (10, 6)):   # the hooked blade
        put(img, [p], COPPER)
    put(img, [(10, 5), (11, 4), (12, 4)], COPPER_LIGHT)
    put(img, [(9, 8)], shade(COPPER, 0.75))
    return img


def pitchfork_item():
    img = canvas()
    line(img, (2, 14), (10, 6), HANDLE)
    line(img, (9, 4), (12, 7), COPPER)                    # the cross bar
    for a, b in (((9, 4), (12, 1)), ((10, 5), (13, 2)), ((11, 6), (14, 3))):
        line(img, a, b, COPPER_LIGHT)
    put(img, [(9, 5), (10, 6), (11, 7)], shade(COPPER, 0.8))
    return img


def beeswax_block_tex():
    img = fill((230, 188, 66), 1110, 0.06)
    for k in range(16):
        put(img, [(k, 0), (k, 15), (0, k), (15, k)], (200, 156, 42))
    rnd = random.Random(1111)
    for _ in range(16):
        put(img, [(rnd.randint(2, 13), rnd.randint(2, 13))], (250, 222, 120))
    return img


def paper_tex():
    img = fill((230, 212, 164), 1112, 0.05)
    for y in (3, 6, 9, 12):                               # faint writing lines
        put(img, [(x, y) for x in range(2, 14)], (196, 172, 120))
    return img


def textures():
    save("item/trades/beeswax", beeswax_item())
    save("item/trades/herbal_tincture", tincture_item())
    save("item/trades/parchment", parchment_item())
    save("item/trades/quill", quill_item())
    save("item/trades/ink_pot", ink_pot_item())
    save("item/trades/scroll", scroll_item())
    save("item/trades/watch_movement", movement_item())
    save("item/trades/pocket_watch", pocket_watch_item())
    save("item/trades/scythe", scythe_item())
    save("item/trades/billhook", billhook_item())
    save("item/trades/pitchfork", pitchfork_item())
    save("block/trades/beeswax_block", beeswax_block_tex())
    save("block/trades/scroll_paper", paper_tex())


# ---- Models, blockstates, loot ----------------------------------------------------------------------------------------------

def item_models():
    for i in ITEMS:
        asset("models/item/%s.json" % i, {"parent": "minecraft:item/generated", "textures": {"layer0": mod("item/trades/" + i)}})
    for i in TOOL_ITEMS:
        asset("models/item/%s.json" % i, {"parent": "minecraft:item/handheld", "textures": {"layer0": mod("item/trades/" + i)}})


def timer_assets():
    """The Clockwork Timer: a brass body with gold face plates, the shaft (drawn by the renderer) through the facing axis, a lamp on top."""
    tex_keys = {"body": "create:block/brass_casing", "gold": "minecraft:block/gold_block", "particle": "create:block/brass_casing"}
    for state, lamp in (("off", "minecraft:block/redstone_lamp"), ("on", "minecraft:block/redstone_block")):
        els = [box([3, 3, 3], [13, 13, 13], "#body", name="body"), box([4, 4, 2], [12, 12, 3], "#gold", name="plate_a"),
               box([4, 4, 13], [12, 12, 14], "#gold", name="plate_b"), box([6.5, 13, 6.5], [9.5, 15, 9.5], "#lamp", name="lamp"),
               box([5, 2, 5], [11, 3, 11], "#body", name="foot")]
        dec.model("block/clockwork_timer_" + state, {"parent": "minecraft:block/block", "textures": {**tex_keys, "lamp": lamp}, "elements": els})
    variants = {}
    for facing, rot in (("north", 0), ("south", 0), ("east", 90), ("west", 90)):
        for powered, state in (("false", "off"), ("true", "on")):
            v = {"model": dec.mdl("clockwork_timer_" + state)}
            if rot:
                v["y"] = rot
            variants["facing=%s,powered=%s" % (facing, powered)] = v
    dec.blockstate("clockwork_timer", {"variants": variants})
    dec.item_model("clockwork_timer", dec.mdl("clockwork_timer_off"))
    dec.loot("clockwork_timer")


def decor_assets():
    dec.model("block/beeswax_block", {"parent": "minecraft:block/cube_all", "textures": {"all": mod("block/trades/beeswax_block")}})
    dec.blockstate("beeswax_block", {"variants": {"": {"model": dec.mdl("beeswax_block")}}})
    dec.item_model("beeswax_block", dec.mdl("beeswax_block"))
    dec.loot("beeswax_block")
    # Hanging Scroll: a rolled sheet on two rods against the back of the block (fixed shape, like the Weir Stakes)
    box_block("hanging_scroll", [box([2, 14, 14], [14, 15, 16], "#r", name="rod_top"), box([2, 1, 14], [14, 2, 16], "#r", name="rod_bottom"),
                                 box([3, 2, 14.5], [13, 14, 15.5], "#p", name="sheet"), box([7, 3, 14], [9, 13, 14.5], "#c", name="ribbon")],
              {"r": "minecraft:block/dark_oak_planks", "p": mod("block/trades/scroll_paper"), "c": "minecraft:block/red_wool",
               "particle": mod("block/trades/scroll_paper")})
    # Tool Rack: two rails on the back with iron pegs
    box_block("tool_rack", [box([0, 11, 12], [16, 13, 16], "#w", name="rail_top"), box([0, 5, 12], [16, 7, 16], "#w", name="rail_bottom"),
                            box([2, 5, 10], [3, 13, 12], "#i", name="peg_a"), box([7.5, 5, 10], [8.5, 13, 12], "#i", name="peg_b"),
                            box([13, 5, 10], [14, 13, 12], "#i", name="peg_c")],
              {"w": "minecraft:block/spruce_planks", "i": "minecraft:block/iron_block", "particle": "minecraft:block/spruce_planks"})
    timer_assets()
    for m in MACHINES:
        tan.loot_table(m)


# ---- Machines --------------------------------------------------------------------------------------------------------------

def tex(wood, log, extra=None):
    t = {"casing": "create:block/andesite_casing", "wood": "minecraft:block/" + wood, "log": "minecraft:block/" + log,
         "iron": "minecraft:block/iron_block", "axis": "create:block/axis", "axis_top": "create:block/axis_top",
         "stone": "minecraft:block/smooth_stone", "copper": "minecraft:block/copper_block", "cloth": "minecraft:block/white_wool",
         "wax": mod("block/trades/beeswax_block"), "comb": "minecraft:block/honeycomb_block", "herb": "minecraft:block/moss_block",
         "paper": mod("block/trades/scroll_paper"), "dark": "minecraft:block/dark_oak_planks", "brass": "create:block/brass_casing",
         "gold": "minecraft:block/gold_block", "grind": "minecraft:block/stone", "ink": "minecraft:block/black_concrete",
         "tallow": mod("block/trades/vat_tallow"), "glass": "minecraft:block/light_blue_stained_glass",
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


def dipper_frame():
    return [plinth()] + legs(5, "stone") + walls(5, 10, "copper", "vat") + [
        box([2, 5, 2], [14, 9, 14], "#tallow", name="tallow"), box([0, 10, 0], [16, 11, 2], "#copper", name="rim_n"),
        box([0, 10, 14], [16, 11, 16], "#copper", name="rim_s"), box([1, 10, 6], [3, 16, 10], "#log", name="post_a"),
        box([13, 10, 6], [15, 16, 10], "#log", name="post_b")]


def dipper_rack():
    out = [tan.shaft([6, 3, 6], [10, 15, 10]), box([3, 13, 7.5], [13, 14, 8.5], "#log", name="bar")]
    for k, x in enumerate((4, 6.5, 9, 11.5)):             # four candles hanging from the bar on their wicks
        out.append(box([x, 6, 7.5], [x + 1.5, 13, 8.5], "#cloth", name="candle_%d" % k))
    return out


def wax_frame():
    return [plinth()] + legs(4) + walls(4, 10, "wood", "bed") + [
        box([2, 4, 2], [14, 8, 14], "#comb", name="comb"), box([1, 10, 1], [3, 15, 3], "#log", name="post_a"),
        box([13, 10, 1], [15, 15, 3], "#log", name="post_b"), box([1, 10, 13], [3, 15, 15], "#log", name="post_c"),
        box([13, 10, 13], [15, 15, 15], "#log", name="post_d"), box([0, 15, 0], [16, 16, 16], "#wood", name="head"),
        box([4, 3, 14], [12, 5, 16], "#wax", name="cake")]


def wax_screw():
    return [tan.shaft([6, 3, 6], [10, 15, 10]), box([3, 9, 3], [13, 10, 13], "#iron", name="plate"),
            box([3, 11, 7], [13, 12, 9], "#log", name="bar")]


def tincture_frame():
    return [plinth()] + legs(5, "log") + walls(5, 11, "wood", "tub") + [
        box([2, 5, 2], [14, 9, 14], "#herb", name="herb"), box([11, 11, 11], [15, 14, 15], "#glass", name="bottle_a"),
        box([1, 11, 11], [4, 13, 14], "#glass", name="bottle_b"), box([0, 11, 0], [16, 12, 2], "#copper", name="rim_n"),
        box([0, 11, 14], [16, 12, 16], "#copper", name="rim_s")]


def tincture_screw():
    return [tan.shaft([6, 3, 6], [10, 15, 10]), box([3, 9, 3], [13, 10, 13], "#wood", name="plate"),
            box([3, 11, 7], [13, 12, 9], "#iron", name="bar")]


def toolwright_frame():
    return [plinth()] + legs(8, "log") + [box([0, 8, 0], [16, 10, 16], "#wood", name="top"),
                                          box([11, 10, 2], [15, 14, 6], "#iron", name="vise"), box([1, 10, 11], [6, 12, 15], "#iron", name="anvil"),
                                          box([1, 12, 12], [9, 13, 14], "#iron", name="horn"), box([9, 10, 9], [15, 11, 15], "#dark", name="tray")]


def toolwright_stone():
    return [tan.shaft([6, 3, 6], [10, 15, 10]), box([4, 10, 4], [12, 13, 12], "#grind", name="stone"),
            box([5, 13, 6], [11, 14, 10], "#iron", name="guard")]


def desk_frame():
    return [plinth()] + legs(8) + [box([0, 8, 0], [16, 9, 16], "#wood", name="top"), box([2, 9, 2], [14, 10, 14], "#paper", name="sheet"),
                                   box([1, 9, 12], [5, 14, 15], "#log", name="rest"), box([11, 9, 11], [14, 12, 14], "#ink", name="inkwell"),
                                   box([6, 3, 12], [10, 8, 15], "#dark", name="drawer")]


def desk_wheel():
    return [tan.shaft([6, 3, 6], [10, 15, 10]), box([3, 10, 7], [13, 12, 9], "#log", name="roller"),
            box([7.5, 10, 3], [8.5, 11, 13], "#cloth", name="quill_arm")]


def watch_frame():
    return [plinth(), box([1, 3, 1], [15, 4, 15], "#brass", name="floor")] + walls(4, 10, "brass", "case") + [
        box([2, 4, 2], [14, 8, 14], "#gold", name="movement"), box([1, 10, 1], [3, 14, 3], "#brass", name="post_a"),
        box([13, 10, 1], [15, 14, 3], "#brass", name="post_b"), box([1, 10, 13], [3, 14, 15], "#brass", name="post_c"),
        box([13, 10, 13], [15, 14, 15], "#brass", name="post_d"), box([1, 14, 1], [15, 15, 15], "#glass", name="cover")]


def watch_escapement():
    return [tan.shaft([6, 3, 6], [10, 13, 10]), box([3, 8, 3], [13, 9, 13], "#gold", name="gear_a"),
            box([5, 10, 5], [11, 11, 11], "#brass", name="gear_b"), box([7.5, 11, 3], [8.5, 12, 13], "#gold", name="balance")]


def machines():
    tan.machine("candle_dipper", tex("birch_planks", "stripped_birch_log"), dipper_frame(), ("casing", "stone", "copper", "tallow", "log"),
                "rack", dipper_rack(), ("axis", "axis_top", "log", "cloth"))
    tan.machine("wax_press", tex("oak_planks", "stripped_oak_log"), wax_frame(), ("casing", "wood", "comb", "log", "wax"),
                "screw", wax_screw(), ("axis", "axis_top", "iron", "log"))
    tan.machine("tincture_press", tex("jungle_planks", "stripped_jungle_log"), tincture_frame(),
                ("casing", "wood", "log", "herb", "glass", "copper"), "screw", tincture_screw(), ("axis", "axis_top", "wood", "iron"),
                clear="glass")
    tan.machine("toolwrights_bench", tex("spruce_planks", "stripped_spruce_log"), toolwright_frame(),
                ("casing", "wood", "log", "iron", "dark"), "stone", toolwright_stone(), ("axis", "axis_top", "grind", "iron"))
    tan.machine("scribes_desk", tex("dark_oak_planks", "stripped_dark_oak_log"), desk_frame(),
                ("casing", "wood", "log", "paper", "ink", "dark"), "wheel", desk_wheel(), ("axis", "axis_top", "log", "cloth"))
    tan.machine("watchmakers_bench", tex("birch_planks", "stripped_birch_log", {"casing": "create:block/brass_casing"}), watch_frame(),
                ("casing", "brass", "gold", "glass"), "escapement", watch_escapement(), ("axis", "axis_top", "gold", "brass"),
                clear="glass")
    append_tag(DATA / "minecraft/tags/block/mineable/pickaxe.json", [mod(m) for m in MACHINES] + [mod("clockwork_timer"), mod("beeswax_block")])
    append_tag(DATA / "minecraft/tags/block/mineable/axe.json", [mod("tool_rack")])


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
    for machine, x in (("candle_dipper", "minecraft:candle"), ("wax_press", "minecraft:honeycomb"), ("tincture_press", "minecraft:glass_bottle"),
                       ("toolwrights_bench", "minecraft:grindstone"), ("scribes_desk", "minecraft:book")):
        shaped(machine, ["XMX", "SCS", "P P"], {**common, "X": x}, machine)
    # The one Brass bench: Create's Precision Mechanism + brass plates + a Brass Casing (no Bronze, no Thermal Mechanism)
    shaped("watchmakers_bench", ["BMB", "SXS", "BCB"], {"B": "#c:plates/brass", "M": "create:precision_mechanism", "S": "create:shaft",
                                                       "X": "minecraft:clock", "C": "create:brass_casing"}, "watchmakers_bench")
    bench("candle_dipping", DIP)
    bench("wax_pressing", WAX)
    bench("tincture_pressing", TINCT)
    bench("toolwrighting", TOOLS)
    bench("scribing", SCRIBE)
    bench("watchmaking", WATCH)
    # Sinks and decor
    shaped("beeswax_block", ["WWW", "WWW", "WWW"], {"W": "beeswax"}, "beeswax_block")
    shapeless("beeswax_from_block", ["beeswax_block"], "beeswax", 9)
    shapeless("hanging_scroll", ["scroll", "scroll", "minecraft:stick"], "hanging_scroll")
    shaped("tool_rack", ["SSS", "P P"], {"S": "minecraft:stick", "P": "#minecraft:planks"}, "tool_rack")


# ---- Tags and data maps ----------------------------------------------------------------------------------------------------

def tags():
    append_tag(MODID_DATA / "tags/item/trades_items.json", [mod(i) for i in ITEMS + TOOL_ITEMS + MACHINES + DECOR])
    append_tag(DATA / "minecraft/tags/item/hoes.json", [mod("scythe")])
    append_tag(DATA / "minecraft/tags/item/axes.json", [mod("billhook")])
    append_tag(DATA / "minecraft/tags/item/shovels.json", [mod("pitchfork")])


# ---- Advancements ----------------------------------------------------------------------------------------------------------

TREE = [
    ("candle_dipper", "root", "place", "candle_dipper", "task", "Light Work", "Place a Candle Dipper"),
    ("dipped", "candle_dipper", "own", ["tallow_candle", "paraffin_candle"], "task", "Dipped in Tradition", "Dip a Tallow or Paraffin Candle"),
    ("wax_press", "root", "place", "wax_press", "task", "Sweet Pressure", "Place a Wax Press"),
    ("beeswax", "wax_press", "own", ["beeswax"], "task", "Comb Over", "Press Honeycomb into Beeswax"),
    ("tincture_press", "root", "place", "tincture_press", "task", "Essence of Green", "Place a Tincture Press"),
    ("tincture", "tincture_press", "own", ["herbal_tincture"], "task", "Take Two Drops", "Press a Herbal Tincture"),
    ("toolwrights_bench", "root", "place", "toolwrights_bench", "task", "Tool Time", "Place a Toolwright's Bench"),
    ("farm_tools", "toolwrights_bench", "own", ["scythe", "billhook", "pitchfork"], "goal", "Grim Harvest",
     "Make a Scythe, Billhook or Pitchfork"),
    ("scribes_desk", "root", "place", "scribes_desk", "task", "Pen Pusher", "Place a Scribe's Desk"),
    ("parchment", "scribes_desk", "own", ["parchment", "quill", "ink_pot"], "task", "Write Stuff", "Make Parchment, a Quill or an Ink Pot"),
    ("watchmakers_bench", "root", "place", "watchmakers_bench", "goal", "Tick Tock", "Place a Brass Watchmaker's Bench"),
    ("pocket_watch", "watchmakers_bench", "own", ["pocket_watch"], "goal", "Time Is Brass", "Make a Pocket Watch"),
    ("clockwork_timer", "watchmakers_bench", "place", "clockwork_timer", "task", "Beat the Clock", "Place a Clockwork Timer"),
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
    for k, v in {"beeswax": "Beeswax", "herbal_tincture": "Herbal Tincture", "parchment": "Parchment", "quill": "Quill", "ink_pot": "Ink Pot",
                 "scroll": "Scroll", "watch_movement": "Watch Movement", "pocket_watch": "Pocket Watch", "scythe": "Scythe",
                 "billhook": "Billhook", "pitchfork": "Pitchfork"}.items():
        L[I + k] = v
    names = {"candle_dipper": "Candle Dipper", "wax_press": "Wax Press", "tincture_press": "Tincture Press",
             "toolwrights_bench": "Toolwright's Bench", "scribes_desk": "Scribe's Desk", "watchmakers_bench": "Brass Watchmaker's Bench",
             "clockwork_timer": "Clockwork Timer", "beeswax_block": "Beeswax Block", "hanging_scroll": "Hanging Scroll", "tool_rack": "Tool Rack"}
    for k, v in names.items():
        L[B + k] = v

    bench = ["When powered from below", "When its output is full"]
    stall = "It _stalls_ until there is room."
    three = "It has 3 input slots and 9 output slots."
    water = lambda mb: "Water comes in through pipes on any side but the shaft (%s mB tank)." % format(mb, ",")  # noqa: E731

    tip(B + "candle_dipper", "Dips wicks into _Tallow_, Beeswax or Paraffin Wax for rows of candles.", bench,
        ["Dips what is put in, faster the faster it turns. " + three, stall])
    tip(B + "wax_press", "Presses _Honeycomb_ into Beeswax and waxes copper blocks.", bench,
        ["Presses what is put in, faster the faster it turns. " + three, stall])
    tip(B + "tincture_press", "Presses _herbs_ and flowers into Herbal Tincture, then into poultices and salves.", bench,
        ["Presses what is put in, faster the faster it turns. " + three + " " + water(2000), stall])
    tip(B + "toolwrights_bench", "Makes the farm tools: _Scythe_, Billhook and Pitchfork, with copper heads.", bench,
        ["Works what is put in, faster the faster it turns. " + three, stall])
    tip(B + "scribes_desk", "Makes _Parchment_, Quills, Ink Pots, Scrolls and the Book and Quill.", bench,
        ["Writes what is put in, faster the faster it turns. " + three, stall])
    tip(B + "watchmakers_bench", "A _Brass_ bench for Watch Movements, Pocket Watches, Clocks and Clockwork Timers.", bench,
        ["Assembles what is put in, faster the faster it turns. " + three, stall])
    tip(B + "clockwork_timer", "A _kinetic_ redstone clock. Faster rotation, faster pulses.",
        ["When a shaft turns it", "A comparator"],
        ["Pulses redstone every %d / RPM ticks (at least %d), each pulse %d ticks long." % (TIMER_BASE, TIMER_MIN, TIMER_PULSE),
         "Reads how far the next pulse is (0 to 15)."])

    tip(I + "beeswax", "Pressed from Honeycomb. Dips into candles, binds salves and waxes copper.")
    tip(I + "herbal_tincture", "A pressed herbal extract. It goes into poultices and Miners Salve.")
    tip(I + "parchment", "Scraped hide pressed flat. It becomes Scrolls and the Book and Quill.")
    tip(I + "quill", "A cut feather for writing.")
    tip(I + "ink_pot", "A small pot of ink for the Scribe's Desk.")
    tip(I + "scroll", "A written scroll. Two make a Hanging Scroll.")
    tip(I + "watch_movement", "A hand-assembled brass clockwork. It goes into watches, clocks and timers.")
    tip(I + "pocket_watch", "Right-click for the day and the time of day.")
    tip(I + "scythe", "A copper-tier hoe. Right-click a ripe crop to cut and replant the %d x %d around it." % (SCYTHE_SIZE, SCYTHE_SIZE))
    tip(I + "billhook", "A light copper axe that trims leaves and vines fast.")
    tip(I + "pitchfork", "A copper shovel that forks hay, straw and silage bales fast.")
    tip(B + "beeswax_block", "Nine Beeswax in one block.")
    tip(B + "hanging_scroll", "A scroll hung on the wall.")
    tip(B + "tool_rack", "A rack of pegs for farm tools.")
    L["createevenmorerecipes.trades.pocket_watch"] = "Day %s, %s"

    for k, v in {"candle_dipping": "Candle Dipping", "wax_pressing": "Wax Pressing", "tincture_pressing": "Tincture Pressing",
                 "toolwrighting": "Toolwrighting", "scribing": "Scribing", "watchmaking": "Watchmaking"}.items():
        L["createevenmorerecipes.recipe." + k] = v
    K = "createevenmorerecipes.info.trades."
    d = DIP
    L[K + "candle_dipper"] = ("The Candle Dipper dips a String wick: 2 Rendered Tallow into 5 Tallow Candles (%d ticks), 2 Tallow or 2 Beeswax into 5 Candles (%d) and "
                              "2 Paraffin Wax into 9 Paraffin Candles (%d)." %
                              (d["tallow_candles"][3], d["candles_from_tallow"][3], d["paraffin_candles"][3]))
    w = WAX
    L[K + "wax_press"] = ("The Wax Press presses 2 Honeycomb into 3 Beeswax (%d ticks) or a Honeycomb Block into 6 (%d). 4 copper blocks (plain or cut, any "
                          "stage) and a Beeswax are waxed into 4 waxed blocks (%d)." %
                          (w["beeswax"][3], w["beeswax_from_block"][3], WAX_TICKS))
    L[K + "beeswax"] = "Pressed at the Wax Press. It dips into candles at the Candle Dipper, binds Miners Salve and waxes copper. 9 craft into a Beeswax Block."
    t = TINCT
    L[K + "tincture_press"] = ("The Tincture Press turns 4 Dried Herbs with %d mB of water into 2 Herbal Tincture (%d ticks) or 4 small flowers into 1 (%d). "
                               "A Tincture and a Rendered Tallow make 3 Herbal Poultices (%d); a Tincture, 2 Glow Berries and a Beeswax make 3 Miners Salve (%d). "
                               "It holds 2,000 mB of water." %
                               (TINCT_WATER, t["tincture_from_herbs"][3], t["tincture_from_flowers"][3], t["poultice"][3], t["salve"][3]))
    L[K + "herbal_tincture"] = "Pressed at the Tincture Press. It makes Herbal Poultices and Miners Salve there."
    k = TOOLS
    L[K + "toolwrights_bench"] = ("The Toolwright's Bench makes a Scythe from 3 Copper Ingots, 2 Sticks and Hemp Twine (%d ticks), a Billhook from 2 Ingots, a Stick and a "
                                  "Leather Strap (%d) and a Pitchfork from 3 Ingots, 2 Sticks and a Rope (%d)." %
                                  (k["scythe"][3], k["billhook"][3], k["pitchfork"][3]))
    L[K + "scythe"] = ("A copper-tier hoe made at the Toolwright's Bench. Right-click a ripe crop to cut every ripe crop in the %d x %d around it and replant them "
                       "(1 durability per crop). Anything else is tilled like a hoe." % (SCYTHE_SIZE, SCYTHE_SIZE))
    L[K + "billhook"] = "A copper-tier axe made at the Toolwright's Bench. It cuts leaves and vines at mining speed %d." % HEDGE_SPEED
    L[K + "pitchfork"] = "A copper-tier shovel made at the Toolwright's Bench. It breaks hay, straw, fodder and silage bales at mining speed %d." % HAY_SPEED
    s = SCRIBE
    L[K + "scribes_desk"] = ("The Scribe's Desk presses a Scraped Hide into 2 Parchment (%d ticks), a Feather into a Quill (%d), a Glass Bottle with 2 Black Dye or an Ink "
                             "Sac into Ink Pots (%d), 2 Parchment, a Stick and an Ink Pot into 2 Scrolls (%d) and 3 Parchment, a Quill and an Ink Pot into a Book and "
                             "Quill (%d)." %
                             (s["parchment"][3], s["quill"][3], s["ink_pot_from_dye"][3], s["scroll"][3], s["book_and_quill"][3]))
    L[K + "parchment"] = "Made at the Scribe's Desk from a Scraped Hide (the Hide Scraper's output). It goes into Scrolls and the Book and Quill."
    L[K + "quill"] = "Cut from a Feather at the Scribe's Desk."
    L[K + "ink_pot"] = "Made at the Scribe's Desk from a Glass Bottle and Black Dye or an Ink Sac."
    L[K + "scroll"] = "Written at the Scribe's Desk. 2 craft with a Stick into a Hanging Scroll."
    z = WATCH
    L[K + "watchmakers_bench"] = ("The Brass Watchmaker's Bench (Create's Precision Mechanism, no Bronze) assembles a Watch Movement from 2 Brass Gears and 2 Brass "
                                  "Nuggets (%d ticks), a Pocket Watch from a Movement, a Brass Sheet and a Glass Pane (%d), a Clock from a Movement, a Gold Ingot and "
                                  "Redstone (%d) and a Clockwork Timer from a Movement, a Brass Casing and 2 Redstone (%d)." %
                                  (z["watch_movement"][3], z["pocket_watch"][3], z["clock"][3], z["clockwork_timer"][3]))
    L[K + "watch_movement"] = "Assembled at the Brass Watchmaker's Bench. It goes into Pocket Watches, Clocks and Clockwork Timers."
    L[K + "pocket_watch"] = "Made at the Brass Watchmaker's Bench. Right-click for the day count and the time of day (%d tick cooldown)." % WATCH_COOLDOWN
    L[K + "clockwork_timer"] = ("A shaft through the block turns it. It pulses redstone every %d / RPM ticks (never faster than every %d), each pulse %d ticks long: "
                                "16 RPM gives a pulse every %d ticks. A comparator reads how far the next pulse is, 0 to 15. It adds %d SU per RPM of stress." %
                                (TIMER_BASE, TIMER_MIN, TIMER_PULSE, TIMER_BASE // 16, TIMER_STRESS))
    L[K + "craft_decor"] = "Beeswax Blocks (9 Beeswax), Hanging Scrolls (2 Scrolls and a Stick) and Tool Racks (3 Sticks and 2 planks) are decor."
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
    print("trades chat 6: crafts assets, recipes, tags, lang and advancements written")


if __name__ == "__main__":
    main()

#!/usr/bin/env python3
"""Trades update (Workshop Machines), chat 2 (leather and woodcraft): six Andesite-tier Workshop-base benches - the Saddler's Bench
(Leather Horse Armor, Name Tag, Saddle Rack), the Hide Scraper (Scraped Hide + Fat Scrap, feeding the Tanning Vat and the Rendering
Vat), the Basket Weaver's Bench (Wicker Strips, Wicker Weave, Wicker Basket), the Brush Maker (Bristle Tufts, Brush, Broom, Bristle
Mat), the Wheelwright's Bench (Wooden and Shod Wheels, Cart Wheel, Wheelbarrow) and the Lampwright's Bench (Lantern, Soul Lantern,
Paper Lantern, Candle Lantern). Writes textures (Pillow, seeded), models, blockstates, loot, every recipe, tags, lang and the
advancements `trades/`. Never hand-edit what it writes. A rerun leaves git status clean.

Usage (from the repo root): python3 tools/trades/gen_trades_leather.py   (after gen_trades_fibre.py: it reuses its tools)
Numbers below are quoted in lang, JEI and the guide and mirrored by `trades/leather/Leathercraft.java`: change both.
"""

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

from PIL import Image  # noqa: E402

# Recipes that share a grid get their signature item back when this script exits (tools/recipe_variants.py).
sys.path.insert(0, str(Path(__file__).resolve().parents[1]))
import recipe_variants  # noqa: E402,F401

# ---- The numbers (quoted in lang, JEI and the guide) -------------------------------------------------------------------
STRESS, SCRAPER_STRESS = 4, 6                 # SU per RPM (Leathercraft.STRESS / SCRAPER_STRESS)
# Saddler's Bench: id -> (inputs [(item, count)], result id, count, ticks)
SADDLE = {
    "leather_horse_armor": ([("minecraft:leather", 3), ("leather_strap", 4)], "minecraft:leather_horse_armor", 1, 120),
    "name_tag": ([("leather_strap", 1), ("minecraft:paper", 1), ("minecraft:ink_sac", 1)], "minecraft:name_tag", 1, 60),
    "saddle_rack": ([("minecraft:leather", 2), ("minecraft:stick", 4), ("leather_strap", 1)], "saddle_rack", 1, 100),
}
# Hide Scraper: 1 Rabbit Hide -> 1 Scraped Hide + 1 Fat Scrap
SCRAPE_TICKS = 50
HIDE_TANNIN = 50                              # Tanning Vat: 1 Scraped Hide + 50 mB Tannin -> 1 Leather (a Rabbit Hide alone needs 2)
HIDE_TAN_TICKS = 80
SCRAP_PER_TALLOW, SCRAP_WATER, SCRAP_TICKS = 2, 100, 100  # Rendering Vat (heated): 2 Fat Scrap + 100 mB water -> 1 Tallow
# Basket Weaver's Bench
WICKER = {
    "wicker_strip": ([("minecraft:bamboo", 3)], "wicker_strip", 4, 60),
    "wicker_weave": ([("wicker_strip", 4)], "wicker_weave", 2, 80),
    "wicker_basket": ([("wicker_strip", 5), ("minecraft:string", 1)], "wicker_basket", 1, 120),
}
# Brush Maker
BRUSH = {
    "bristle_tuft": ([("hemp_twine", 3)], "bristle_tuft", 2, 40),
    "brush": ([("bristle_tuft", 1), ("#c:ingots/copper", 1), ("minecraft:stick", 1)], "minecraft:brush", 1, 80),
    "broom": ([("bristle_tuft", 3), ("minecraft:stick", 2)], "broom", 1, 100),
    "bristle_mat": ([("bristle_tuft", 4), ("minecraft:string", 2)], "bristle_mat", 2, 80),
}
# Wheelwright's Bench
WHEEL = {
    "wooden_wheel": ([("#minecraft:planks", 4), ("minecraft:stick", 2)], "wooden_wheel", 1, 100),
    "shod_wheel": ([("wooden_wheel", 1), ("#c:nuggets/iron", 2)], "shod_wheel", 1, 80),
    "cart_wheel": ([("wooden_wheel", 1), ("minecraft:stick", 2)], "cart_wheel", 1, 80),
    "wheelbarrow": ([("shod_wheel", 1), ("#c:plates/iron", 2), ("minecraft:stick", 3)], "wheelbarrow", 1, 140),
}
# Lampwright's Bench
LAMP = {
    "lantern": ([("minecraft:torch", 1), ("#c:nuggets/iron", 4), ("minecraft:glass_pane", 1)], "minecraft:lantern", 1, 80),
    "soul_lantern": ([("minecraft:soul_torch", 1), ("#c:nuggets/iron", 4), ("minecraft:glass_pane", 1)], "minecraft:soul_lantern", 1, 80),
    "paper_lantern": ([("minecraft:paper", 3), ("tallow_candle", 1), ("minecraft:stick", 1)], "paper_lantern", 2, 100),
    "candle_lantern": ([("tallow_candle", 1), ("#c:nuggets/iron", 4), ("minecraft:glass_pane", 1)], "candle_lantern", 1, 100),
}
PAPER_LIGHT, CANDLE_LIGHT = 14, 12            # light levels of the two lantern blocks

ITEMS = ["wicker_strip", "bristle_tuft", "scraped_hide", "fat_scrap", "wooden_wheel", "shod_wheel"]
MACHINES = ["saddlers_bench", "hide_scraper", "basket_weavers_bench", "brush_maker", "wheelwrights_bench", "lampwrights_bench"]
DECOR = ["wicker_weave", "wicker_basket", "bristle_mat", "broom", "cart_wheel", "saddle_rack", "hide_rack", "paper_lantern", "candle_lantern"]
BLOCKS = MACHINES + DECOR

TEX = ASSETS / "textures"


# ---- Pixel art -------------------------------------------------------------------------------------------------------------

def shade(c, f):
    return tuple(max(0, min(255, round(v * f))) for v in c)


def canvas():
    return Image.new("RGBA", (16, 16), (0, 0, 0, 0))


def save(path, img):
    out = TEX / (path + ".png")
    out.parent.mkdir(parents=True, exist_ok=True)
    img.save(out)


def fill(base, seed, spread=0.07):
    rnd = random.Random(seed)
    img = canvas()
    for y in range(16):
        for x in range(16):
            img.putpixel((x, y), shade(base, 1 + rnd.uniform(-spread, spread)) + (255,))
    return img


def put(img, pts, colour):
    for x, y in pts:
        if 0 <= x < 16 and 0 <= y < 16:
            img.putpixel((x, y), tuple(colour) + (255,))


def wicker_strip_item():
    img = canvas()
    rnd = random.Random(801)
    base = (196, 160, 98)
    for k, off in enumerate((0, 3, 6)):                   # three flat strips laid diagonally
        for i in range(13):
            x, y = 1 + i, 12 - i - off + 3
            for dx, dy in ((0, 0), (1, 0)):
                put(img, [(x + dx, y + dy)], shade(base, rnd.uniform(0.86, 1.1)))
    return img


def bristle_item():
    img = canvas()
    rnd = random.Random(802)
    for x in range(4, 12):                                # a tied tuft: bristles fanning out of a string band
        for y in range(2, 9):
            if rnd.random() < 0.8 - (11 - y) * 0.02:
                put(img, [(x, y)], shade((122, 96, 62), rnd.uniform(0.8, 1.15)))
    for x in range(5, 11):
        for y in range(9, 13):
            put(img, [(x, y)], shade((158, 126, 80), rnd.uniform(0.9, 1.05)))
    put(img, [(x, 9) for x in range(5, 11)] + [(x, 10) for x in range(5, 11)], (214, 196, 150))
    put(img, [(7, 13), (8, 13), (7, 14), (8, 14)], (112, 86, 52))
    return img


def scraped_hide_item():
    img = canvas()
    rnd = random.Random(803)
    for y in range(3, 14):
        for x in range(2, 14):
            if (x in (2, 13) and y in (3, 13)):
                continue
            edge = x in (2, 13) or y in (3, 13)
            put(img, [(x, y)], shade((214, 188, 148), (0.84 if edge else 1.0) + rnd.uniform(-0.05, 0.05)))
    put(img, [(5, 6), (9, 9), (7, 11), (10, 5)], (232, 210, 174))
    return img


def fat_scrap_item():
    img = canvas()
    rnd = random.Random(804)
    for cx, cy, r in ((5, 6, 3), (10, 5, 2), (9, 10, 3), (4, 11, 2)):
        for y in range(16):
            for x in range(16):
                if (x - cx) ** 2 + (y - cy) ** 2 <= r * r:
                    put(img, [(x, y)], shade((238, 228, 200), rnd.uniform(0.86, 1.04)))
    put(img, [(5, 5), (10, 4), (9, 9)], (250, 244, 224))
    return img


def wheel_item(rim_colour):
    img = canvas()
    wood, dark = (150, 110, 62), (104, 74, 40)
    cx = cy = 7.5
    for y in range(16):
        for x in range(16):
            d = ((x - cx) ** 2 + (y - cy) ** 2) ** 0.5
            if 5.6 <= d <= 7.2:
                put(img, [(x, y)], shade(rim_colour, 1.1 if (x + y) % 2 else 0.9))
            elif d < 5.6 and (abs(x - cx) < 0.9 or abs(y - cy) < 0.9 or abs((x - cx) - (y - cy)) < 0.8 or abs((x - cx) + (y - cy)) < 0.8):
                put(img, [(x, y)], shade(wood, 1.05 if (x + y) % 2 else 0.92))
    for x, y in ((7, 7), (8, 7), (7, 8), (8, 8)):
        put(img, [(x, y)], dark)
    return img


def wicker_tex():
    """Basket weave: 4 px cells alternating over and under."""
    base = (190, 152, 92)
    img = canvas()
    rnd = random.Random(811)
    for y in range(16):
        for x in range(16):
            horizontal = ((x // 4) + (y // 4)) % 2 == 0
            lane = (y % 4) if horizontal else (x % 4)
            f = 1.12 if lane in (1, 2) else 0.84
            put(img, [(x, y)], shade(base, f + rnd.uniform(-0.04, 0.04)))
    return img


def mat_tex():
    img = canvas()
    rnd = random.Random(812)
    for y in range(16):
        for x in range(16):
            f = 1.0 + rnd.uniform(-0.12, 0.12) + (0.1 if x % 2 else -0.06)
            put(img, [(x, y)], shade((128, 100, 64), f))
    for i in range(16):
        put(img, [(i, 0), (i, 15), (0, i), (15, i)], (86, 66, 40))
    return img


def paper_tex():
    img = fill((240, 214, 156), 813, 0.04)
    for x in (0, 5, 10, 15):                              # ribs
        for y in range(16):
            put(img, [(x, y)], (178, 142, 92))
    for y in (0, 15):
        for x in range(16):
            put(img, [(x, y)], (154, 118, 74))
    return img


def candle_tex():
    """Glass pane in an iron frame with a candle in it, on transparent."""
    img = canvas()
    iron, glass, wax = (78, 78, 84), (214, 226, 232), (240, 232, 206)
    for y in range(16):
        for x in range(16):
            if x in (0, 15) or y in (0, 15) or x in (7, 8):
                put(img, [(x, y)], shade(iron, 1.0 + ((x + y) % 2) * 0.1))
            else:
                put(img, [(x, y)], shade(glass, 1.0))
                img.putpixel((x, y), shade(glass, 1.0) + (110,))
    for y in range(8, 15):
        put(img, [(6, y), (7, y), (8, y), (9, y)], wax)
    put(img, [(7, 6), (8, 6), (7, 7), (8, 7)], (250, 204, 74))
    put(img, [(7, 5), (8, 5)], (255, 236, 150))
    return img


def textures():
    save("item/trades/wicker_strip", wicker_strip_item())
    save("item/trades/bristle_tuft", bristle_item())
    save("item/trades/scraped_hide", scraped_hide_item())
    save("item/trades/fat_scrap", fat_scrap_item())
    save("item/trades/wooden_wheel", wheel_item((150, 110, 62)))
    save("item/trades/shod_wheel", wheel_item((96, 100, 108)))
    save("block/trades/wicker_weave", wicker_tex())
    save("block/trades/bristle_mat", mat_tex())
    save("block/trades/paper_lantern", paper_tex())
    save("block/trades/candle_lantern", candle_tex())


# ---- Models, blockstates, loot ----------------------------------------------------------------------------------------------

def item_models():
    for i in ITEMS:
        asset("models/item/%s.json" % i, {"parent": "minecraft:item/generated", "textures": {"layer0": mod("item/trades/" + i)}})


def box_block(bid, elements, textures, cutout=False, clear=False):
    """A decor block drawn from boxes: model, blockstate, item model and loot table. `textures` maps keys to ids; needs "particle".
    `clear`: it shows stained glass (translucent layer; put those boxes last)."""
    data = {"parent": "minecraft:block/block", "textures": textures, "elements": elements}
    if cutout:
        data["render_type"] = "minecraft:cutout"
    if clear:
        data["render_type"] = "minecraft:translucent"
    dec.model("block/" + bid, data)
    dec.blockstate(bid, {"variants": {"": {"model": dec.mdl(bid)}}})
    dec.item_model(bid, dec.mdl(bid))
    dec.loot(bid)


def wheel_rim(y0, y1):
    """A square-ish ring with rounded corners, the shape of a cart wheel seen from above."""
    return [
        box([4, y0, 0.5], [12, y1, 2.5], "#wood", name="rim_n"), box([4, y0, 13.5], [12, y1, 15.5], "#wood", name="rim_s"),
        box([0.5, y0, 4], [2.5, y1, 12], "#wood", name="rim_w"), box([13.5, y0, 4], [15.5, y1, 12], "#wood", name="rim_e"),
        box([2.5, y0, 2.5], [4.5, y1, 4.5], "#wood", name="rim_nw"), box([11.5, y0, 2.5], [13.5, y1, 4.5], "#wood", name="rim_ne"),
        box([2.5, y0, 11.5], [4.5, y1, 13.5], "#wood", name="rim_sw"), box([11.5, y0, 11.5], [13.5, y1, 13.5], "#wood", name="rim_se"),
    ]


def decor_assets():
    wicker, planks, log = mod("block/trades/wicker_weave"), "minecraft:block/spruce_planks", "minecraft:block/stripped_spruce_log"
    dark, iron = "minecraft:block/dark_oak_planks", "minecraft:block/iron_block"
    leather, bristle = "minecraft:block/brown_wool", "minecraft:block/hay_block_side"
    # Wicker Weave: a plain cube
    dec.model("block/wicker_weave", {"parent": "minecraft:block/cube_all", "textures": {"all": wicker}})
    dec.blockstate("wicker_weave", {"variants": {"": {"model": dec.mdl("wicker_weave")}}})
    dec.item_model("wicker_weave", dec.mdl("wicker_weave"))
    dec.loot("wicker_weave")
    # Wicker Basket: a round body with a rim and a handle
    box_block("wicker_basket", [
        box([3, 0, 3], [13, 7, 13], "#wicker", name="body"), box([2, 7, 2], [14, 8, 14], "#wicker", name="rim"),
        box([4, 8, 7.5], [12, 11, 8.5], "#wicker", name="handle_a"), box([4, 11, 7.5], [12, 12, 8.5], "#wicker", name="handle_b")],
        {"wicker": wicker, "particle": wicker})
    # Bristle Mat: the vanilla carpet shape
    dec.model("block/bristle_mat", {"parent": "minecraft:block/carpet", "textures": {"wool": mod("block/trades/bristle_mat")}})
    dec.blockstate("bristle_mat", {"variants": {"": {"model": dec.mdl("bristle_mat")}}})
    dec.item_model("bristle_mat", dec.mdl("bristle_mat"))
    dec.loot("bristle_mat")
    # Broom: a handle and a head of bristles
    box_block("broom", [
        box([7, 4, 7], [9, 16, 9], "#wood", name="handle"), box([5, 0, 5], [11, 5, 11], "#bristle", name="head"),
        box([5.5, 5, 5.5], [10.5, 6, 10.5], "#log", name="binding")],
        {"wood": planks, "log": log, "bristle": bristle, "particle": bristle})
    # Cart Wheel: a spoked wheel lying flat
    box_block("cart_wheel", wheel_rim(0, 3) + [
        box([2, 0.5, 7], [14, 2.5, 9], "#wood", name="spoke_x"), box([7, 0.5, 2], [9, 2.5, 14], "#wood", name="spoke_z"),
        box([6, 0, 6], [10, 3.5, 10], "#iron", name="hub")],
        {"wood": dark, "iron": iron, "particle": dark})
    # Saddle Rack: a two-post stand with a saddle over the bar
    box_block("saddle_rack", [
        box([1, 0, 6], [3, 12, 10], "#wood", name="post_a"), box([13, 0, 6], [15, 12, 10], "#wood", name="post_b"),
        box([1, 10, 6.5], [15, 12, 9.5], "#log", name="bar"), box([3, 12, 4.5], [13, 14, 11.5], "#leather", name="seat"),
        box([3, 8, 4.5], [4.5, 12, 11.5], "#leather", name="flap_a"), box([11.5, 8, 4.5], [13, 12, 11.5], "#leather", name="flap_b"),
        box([3, 14, 6.5], [5, 16, 9.5], "#leather", name="pommel")],
        {"wood": planks, "log": log, "leather": leather, "particle": planks})
    # Hide Rack: a frame with a hide stretched across it
    box_block("hide_rack", [
        box([1, 0, 7], [3, 16, 9], "#wood", name="post_a"), box([13, 0, 7], [15, 16, 9], "#wood", name="post_b"),
        box([1, 13, 7], [15, 16, 9], "#log", name="top"), box([1, 2, 7], [15, 4, 9], "#log", name="bottom"),
        box([3, 4, 7.5], [13, 13, 8.5], "#leather", name="hide")],
        {"wood": planks, "log": log, "leather": "minecraft:block/light_gray_wool", "particle": planks})
    # Paper Lantern: ribbed paper between two wooden caps
    p = mod("block/trades/paper_lantern")
    box_block("paper_lantern", [
        box([5, 0, 5], [11, 1, 11], "#wood", name="base"), box([4, 1, 4], [12, 11, 12], "#paper", name="body"),
        box([5, 11, 5], [11, 12, 11], "#wood", name="cap"), box([7.5, 12, 7.5], [8.5, 14, 8.5], "#wood", name="hook")],
        {"wood": dark, "paper": p, "particle": p})
    # Candle Lantern: an iron cage of glass round a candle
    c = mod("block/trades/candle_lantern")
    box_block("candle_lantern", [
        box([5, 0, 5], [11, 1, 11], "#iron", name="base"), box([5.5, 1, 5.5], [10.5, 8, 10.5], "#glass", name="cage"),
        box([5, 8, 5], [11, 9, 11], "#iron", name="top"), box([7.5, 9, 7.5], [8.5, 11, 8.5], "#iron", name="hook")],
        {"iron": iron, "glass": c, "particle": c}, cutout=True)
    for m in MACHINES:
        tan.loot_table(m)


# ---- Machines --------------------------------------------------------------------------------------------------------------

def tex(wood, log, extra=None):
    t = {"casing": "create:block/andesite_casing", "wood": "minecraft:block/" + wood, "log": "minecraft:block/" + log,
         "iron": "minecraft:block/iron_block", "axis": "create:block/axis", "axis_top": "create:block/axis_top",
         "leather": "minecraft:block/brown_wool", "wicker": mod("block/trades/wicker_weave"),
         "bristle": "minecraft:block/hay_block_side", "lamp": "minecraft:block/glowstone", "particle": "minecraft:block/" + wood}
    t.update(extra or {})
    return t


def plinth():
    return box([0, 0, 0], [16, 3, 16], "#casing", name="plinth")


def saddler_frame():
    return [
        plinth(),
        box([1, 3, 5], [3, 9, 11], "#wood", name="trestle_a"), box([13, 3, 5], [15, 9, 11], "#wood", name="trestle_b"),
        box([1, 8, 6], [15, 10, 10], "#log", name="beam"),
        box([3, 10, 5], [9, 13, 11], "#leather", name="saddle_seat"), box([3, 13, 6.5], [5, 15, 9.5], "#leather", name="pommel"),
        box([10, 10, 6], [14, 11, 10], "#wood", name="tool_tray"),
    ]


def saddler_awl():
    return [
        tan.shaft([6, 3, 6], [10, 14, 10]),
        box([3, 12, 7.5], [13, 13, 8.5], "#iron", name="awl_x"), box([7.5, 12, 3], [8.5, 13, 13], "#iron", name="awl_z"),
        box([5, 11, 5], [11, 12, 11], "#log", name="hub"),
    ]


def scraper_frame():
    return [
        plinth(),
        box([2, 3, 12], [14, 6, 15], "#wood", name="step_a"), box([2, 6, 9], [14, 9, 12], "#wood", name="step_b"),
        box([2, 9, 6], [14, 12, 9], "#wood", name="step_c"),
        box([3, 12, 6.5], [13, 13, 8.5], "#leather", name="hide"),
        box([1, 3, 1], [3, 7, 3], "#log", name="foot_a"), box([13, 3, 1], [15, 7, 3], "#log", name="foot_b"),
    ]


def scraper_blade():
    return [
        tan.shaft([6, 3, 6], [10, 12, 10]),
        box([3, 8, 7.5], [13, 9.5, 8.5], "#iron", name="blade_x"), box([7.5, 9, 3], [8.5, 10.5, 13], "#iron", name="blade_z"),
        box([5, 7, 5], [11, 8, 11], "#log", name="hub"),
    ]


def basket_frame():
    return [
        plinth(),
        box([2, 3, 2], [14, 5, 14], "#wood", name="base"),
        box([3, 5, 3], [13, 11, 4], "#wicker", name="wall_n"), box([3, 5, 12], [13, 11, 13], "#wicker", name="wall_s"),
        box([3, 5, 4], [4, 11, 12], "#wicker", name="wall_w"), box([12, 5, 4], [13, 11, 12], "#wicker", name="wall_e"),
        box([2.5, 11, 2.5], [13.5, 12, 13.5], "#log", name="rim"),
    ]


def basket_spokes():
    return [
        tan.shaft([6, 3, 6], [10, 14, 10]),
        box([4, 12, 7.5], [12, 13, 8.5], "#log", name="withy_x"), box([7.5, 12, 4], [8.5, 13, 12], "#log", name="withy_z"),
        box([5.5, 11, 5.5], [10.5, 12, 10.5], "#wood", name="hub"),
    ]


def brush_frame():
    return [
        plinth(),
        box([1, 3, 1], [15, 8, 15], "#wood", name="bench"),
        box([10, 8, 2], [14, 12, 6], "#log", name="vise"), box([3, 8, 3], [7, 11, 7], "#bristle", name="bundle"),
        box([9, 8, 9], [14, 10, 14], "#leather", name="pad"),
    ]


def brush_tufter():
    return [
        tan.shaft([6, 3, 6], [10, 13, 10]),
        box([3, 10, 7.5], [13, 11, 8.5], "#iron", name="arm_x"), box([7.5, 10, 4], [8.5, 11, 12], "#iron", name="arm_z"),
        box([3, 7.5, 7], [5, 11, 9], "#iron", name="punch"), box([5, 9, 5], [11, 10, 11], "#log", name="ring"),
    ]


def wheelwright_frame():
    return [
        plinth(),
        box([1, 3, 1], [3, 8, 3], "#wood", name="leg_a"), box([13, 3, 1], [15, 8, 3], "#wood", name="leg_b"),
        box([1, 3, 13], [3, 8, 15], "#wood", name="leg_c"), box([13, 3, 13], [15, 8, 15], "#wood", name="leg_d"),
        box([0, 8, 0], [16, 9, 16], "#log", name="top"),
        box([1, 9, 13], [15, 15, 15], "#wood", name="felloes"), box([2, 9, 2], [6, 11, 6], "#iron", name="band"),
    ]


def wheelwright_wheel():
    return [
        tan.shaft([6, 3, 6], [10, 11, 10]),
        *wheel_rim(10, 12),
        box([2, 10, 7.5], [14, 12, 8.5], "#log", name="spoke_x"), box([7.5, 10, 2], [8.5, 12, 14], "#log", name="spoke_z"),
        box([5.5, 9.5, 5.5], [10.5, 12.5, 10.5], "#iron", name="hub"),
    ]


def lampwright_frame():
    return [
        plinth(),
        box([1, 3, 1], [15, 9, 15], "#wood", name="bench"),
        box([10, 9, 10], [14, 10, 14], "#iron", name="burner"), box([10.5, 10, 10.5], [13.5, 14, 13.5], "#lamp", name="lamp"),
        box([2, 9, 2], [6, 11, 6], "#iron", name="tongs_rest"),
    ]


def lampwright_shade():
    return [
        tan.shaft([6, 3, 6], [10, 14, 10]),
        box([4, 11, 4], [12, 12, 12], "#log", name="turntable"), box([6, 12, 6], [10, 15, 10], "#lamp", name="glass_blank"),
        box([7.5, 9, 3], [8.5, 11, 13], "#iron", name="guide"),
    ]


def machines():
    tan.machine("saddlers_bench", tex("dark_oak_planks", "stripped_dark_oak_log"), saddler_frame(), ("casing", "wood", "log", "leather"),
                "awl", saddler_awl(), ("axis", "axis_top", "iron", "log"))
    tan.machine("hide_scraper", tex("spruce_planks", "stripped_spruce_log"), scraper_frame(), ("casing", "wood", "log", "leather"),
                "blade", scraper_blade(), ("axis", "axis_top", "iron", "log"))
    tan.machine("basket_weavers_bench", tex("bamboo_planks", "stripped_bamboo_block"), basket_frame(), ("casing", "wood", "log", "wicker"),
                "spokes", basket_spokes(), ("axis", "axis_top", "wood", "log"))
    tan.machine("brush_maker", tex("birch_planks", "stripped_birch_log"), brush_frame(), ("casing", "wood", "log", "bristle", "leather"),
                "tufter", brush_tufter(), ("axis", "axis_top", "iron", "log"))
    tan.machine("wheelwrights_bench", tex("oak_planks", "stripped_oak_log"), wheelwright_frame(), ("casing", "wood", "log", "iron"),
                "wheel", wheelwright_wheel(), ("axis", "axis_top", "iron", "log", "wood"))
    tan.machine("lampwrights_bench", tex("acacia_planks", "stripped_acacia_log"), lampwright_frame(), ("casing", "wood", "log", "iron", "lamp"),
                "shade", lampwright_shade(), ("axis", "axis_top", "iron", "log", "lamp"))
    append_tag(DATA / "minecraft/tags/block/mineable/pickaxe.json", [mod(m) for m in MACHINES])
    append_tag(DATA / "minecraft/tags/block/mineable/axe.json", [mod(b) for b in DECOR])


# ---- Recipes ---------------------------------------------------------------------------------------------------------------

def entries(inputs):
    out = []
    for i, n in inputs:
        out += [item(i) for _ in range(n)]
    return out


def shaped(path, pattern, key, out, count=1):
    recipe("crafting/trades/" + path, {"type": "minecraft:crafting_shaped", "category": "misc", "pattern": pattern,
                                       "key": {k: item(v) for k, v in key.items() if any(k in row for row in pattern)},
                                       "result": result(out, count)})


def recipes():
    common = {"M": "andesite_mechanism", "S": "create:shaft", "C": "create:andesite_casing", "P": "#c:plates/iron"}
    for machine, x in (("saddlers_bench", "minecraft:leather"), ("hide_scraper", "minecraft:flint"),
                       ("basket_weavers_bench", "minecraft:bamboo"), ("brush_maker", "minecraft:feather"),
                       ("wheelwrights_bench", "minecraft:barrel"), ("lampwrights_bench", "minecraft:glass_pane")):
        shaped(machine, ["XMX", "SCS", "P P"], {**common, "X": x}, machine)

    for rtype, table in (("saddlery", SADDLE), ("basket_weaving", WICKER), ("brush_making", BRUSH), ("wheelwrighting", WHEEL),
                         ("lampwrighting", LAMP)):
        for rid, (inputs, out, count, ticks) in table.items():
            processing(mod(rtype), "%s/trades/%s" % (rtype, rid), entries(inputs), [result(out, count)], ticks)
    # Hide Scraper and its two sinks
    processing(mod("fleshing"), "fleshing/trades/scraped_hide", [item("minecraft:rabbit_hide")],
               [result("scraped_hide"), result("fat_scrap")], SCRAPE_TICKS)
    processing(mod("tanning"), "tanning/trades/leather_from_scraped_hide",
               [item("scraped_hide"), fluid("createevenmorerecipes:tannin", HIDE_TANNIN)], [result("minecraft:leather")], HIDE_TAN_TICKS)
    processing(mod("rendering"), "rendering/trades/tallow_from_fat_scrap",
               entries([("fat_scrap", SCRAP_PER_TALLOW)]) + [fluid("minecraft:water", SCRAP_WATER)], [result("tallow")], SCRAP_TICKS,
               heat="heated")


# ---- Tags ------------------------------------------------------------------------------------------------------------------

def tags():
    append_tag(MODID_DATA / "tags/item/trades_items.json", [mod(i) for i in ITEMS + MACHINES + DECOR])


# ---- Advancements ----------------------------------------------------------------------------------------------------------

TREE = [
    ("saddlers_bench", "root", "place", "saddlers_bench", "task", "Tack Room", "Place a Saddler's Bench"),
    ("tack", "saddlers_bench", "own", ["minecraft:leather_horse_armor", "minecraft:name_tag", "saddle_rack"], "task", "Horse Sense",
     "Make Leather Horse Armor, a Name Tag or a Saddle Rack at the Saddler's Bench"),
    ("hide_scraper", "root", "place", "hide_scraper", "task", "Fleshing Out", "Place a Hide Scraper"),
    ("scraped_hide", "hide_scraper", "own", ["scraped_hide"], "task", "Clean Slate", "Scrape a Rabbit Hide into Scraped Hide"),
    ("basket_weavers_bench", "root", "place", "basket_weavers_bench", "task", "Basket Case", "Place a Basket Weaver's Bench"),
    ("wicker", "basket_weavers_bench", "own", ["wicker_strip"], "task", "Withy and Wise", "Split Bamboo into Wicker Strips"),
    ("wicker_goods", "wicker", "own", ["wicker_weave", "wicker_basket"], "goal", "Hamper Hero", "Weave a Wicker Basket or a Wicker Weave block"),
    ("brush_maker", "root", "place", "brush_maker", "task", "Brush Strokes", "Place a Brush Maker"),
    ("clean_sweep", "brush_maker", "own", ["broom", "bristle_mat", "minecraft:brush"], "task", "Clean Sweep",
     "Make a Brush, a Broom or a Bristle Mat"),
    ("wheelwrights_bench", "root", "place", "wheelwrights_bench", "task", "Spoke Too Soon", "Place a Wheelwright's Bench"),
    ("shod_wheel", "wheelwrights_bench", "own", ["shod_wheel"], "goal", "Reinvent the Wheel", "Shoe a Wooden Wheel with iron"),
    ("wheelbarrow", "shod_wheel", "own", ["wheelbarrow"], "task", "Barrow Load", "Build a Wheelbarrow at the Wheelwright's Bench"),
    ("lampwrights_bench", "root", "place", "lampwrights_bench", "task", "Bright Idea", "Place a Lampwright's Bench"),
    ("lanterns", "lampwrights_bench", "own", ["paper_lantern", "candle_lantern"], "goal", "Lantern Jaw",
     "Make a Paper Lantern or a Candle Lantern"),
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
    for k, v in {"wicker_strip": "Wicker Strip", "bristle_tuft": "Bristle Tuft", "scraped_hide": "Scraped Hide", "fat_scrap": "Fat Scrap",
                 "wooden_wheel": "Wooden Wheel", "shod_wheel": "Shod Wheel"}.items():
        L[I + k] = v
    names = {"saddlers_bench": "Saddler's Bench", "hide_scraper": "Hide Scraper", "basket_weavers_bench": "Basket Weaver's Bench",
             "brush_maker": "Brush Maker", "wheelwrights_bench": "Wheelwright's Bench", "lampwrights_bench": "Lampwright's Bench",
             "wicker_weave": "Wicker Weave", "wicker_basket": "Wicker Basket", "bristle_mat": "Bristle Mat", "broom": "Broom",
             "cart_wheel": "Cart Wheel", "saddle_rack": "Saddle Rack", "hide_rack": "Hide Rack", "paper_lantern": "Paper Lantern",
             "candle_lantern": "Candle Lantern"}
    for k, v in names.items():
        L[B + k] = v

    bench = ["When powered from below", "When its output is full"]
    stall = "It _stalls_ until there is room."
    water = "Water comes in through pipes on any side but the shaft (2,000 mB tank)."
    three = "It has 3 input slots and 9 output slots."

    tip(B + "saddlers_bench", "Stitches _Leather_ and Leather Straps into Leather Horse Armor, Name Tags and Saddle Racks.", bench,
        ["Stitches what funnels, chutes, belts or arms put in, faster the faster it turns. " + three, stall])
    tip(B + "hide_scraper", "Scrapes a _Rabbit Hide_ into a _Scraped Hide_ and a _Fat Scrap_.", bench,
        ["Scrapes what is put in, faster the faster it turns. It has 1 input slot and 9 output slots.", stall])
    tip(B + "basket_weavers_bench", "Splits _Bamboo_ into Wicker Strips and weaves them into wicker goods.", bench,
        ["Weaves what is put in, faster the faster it turns. " + three, stall])
    tip(B + "brush_maker", "Ties _Hemp Twine_ into Bristle Tufts and sets them into brushes, brooms and mats.", bench,
        ["Sets what is put in, faster the faster it turns. " + three, stall])
    tip(B + "wheelwrights_bench", "Builds Wooden and Shod Wheels, Cart Wheels and Wheelbarrows.", bench,
        ["Turns what is put in, faster the faster it turns. " + three, stall])
    tip(B + "lampwrights_bench", "Assembles lanterns: iron, glass, a flame and paper.", bench,
        ["Assembles what is put in, faster the faster it turns. " + three, stall])

    tip(I + "wicker_strip", "A flat strip split from bamboo. Weave it at the Basket Weaver's Bench.")
    tip(I + "bristle_tuft", "A tied tuft of fibre bristles. Sets into a Brush, a Broom or a Bristle Mat at the Brush Maker.")
    tip(I + "scraped_hide", "A cleaned hide. The Tanning Vat tans 1 into a Leather with %d mB of Tannin." % HIDE_TANNIN)
    tip(I + "fat_scrap", "Fat scraped off a hide. %d render with %d mB of water into a Tallow in a heated Rendering Vat." %
        (SCRAP_PER_TALLOW, SCRAP_WATER))
    tip(I + "wooden_wheel", "A spoked wheel. Shoe it with iron at the Wheelwright's Bench, or mount it as a Cart Wheel.")
    tip(I + "shod_wheel", "A wooden wheel with an iron tyre. A Wheelbarrow needs one.")
    tip(B + "wicker_weave", "A solid block of woven wicker.")
    tip(B + "wicker_basket", "A woven basket for show.")
    tip(B + "bristle_mat", "A stiff mat of bristles that lies flat like a carpet.")
    tip(B + "broom", "A broom standing on its bristles.")
    tip(B + "cart_wheel", "A big spoked wheel lying flat.")
    tip(B + "saddle_rack", "A stand with a saddle over its bar.")
    tip(B + "hide_rack", "A frame with a hide stretched in it.")
    tip(B + "paper_lantern", "A ribbed paper lantern. Gives off light level %d." % PAPER_LIGHT)
    tip(B + "candle_lantern", "A candle in an iron and glass cage. Gives off light level %d." % CANDLE_LIGHT)

    for k, v in {"saddlery": "Saddlery", "fleshing": "Fleshing", "basket_weaving": "Basket Weaving", "brush_making": "Brush Making",
                 "wheelwrighting": "Wheelwrighting", "lampwrighting": "Lampwrighting"}.items():
        L["createevenmorerecipes.recipe." + k] = v
    K = "createevenmorerecipes.info.trades."
    s = SADDLE
    L[K + "saddlers_bench"] = ("The Saddler's Bench stitches 3 Leather and 4 Leather Straps into Leather Horse Armor (%d ticks), a Leather Strap, Paper and an "
                               "Ink Sac into a Name Tag (%d) and 2 Leather, 4 Sticks and a Strap into a Saddle Rack (%d). A Saddle itself comes from the "
                               "Tanning Vat." % (s["leather_horse_armor"][3], s["name_tag"][3], s["saddle_rack"][3]))
    L[K + "hide_scraper"] = ("The Hide Scraper scrapes 1 Rabbit Hide into 1 Scraped Hide and 1 Fat Scrap (%d ticks). The Tanning Vat tans a Scraped Hide into "
                             "a Leather with %d mB of Tannin (%d ticks); %d Fat Scrap and %d mB of water render into a Tallow in a heated Rendering Vat "
                             "(%d ticks)." % (SCRAPE_TICKS, HIDE_TANNIN, HIDE_TAN_TICKS, SCRAP_PER_TALLOW, SCRAP_WATER, SCRAP_TICKS))
    L[K + "scraped_hide"] = ("Scraped from a Rabbit Hide at the Hide Scraper. 1 Scraped Hide and %d mB of Tannin make a Leather in the Tanning Vat, where a "
                             "plain Rabbit Hide needs 2 for the same Leather." % HIDE_TANNIN)
    L[K + "fat_scrap"] = ("A by-product of scraping a hide. %d Fat Scrap and %d mB of water make a Tallow in a heated Rendering Vat." %
                          (SCRAP_PER_TALLOW, SCRAP_WATER))
    w = WICKER
    L[K + "basket_weavers_bench"] = ("The Basket Weaver's Bench splits 3 Bamboo into 4 Wicker Strips (%d ticks), weaves 4 Strips into 2 Wicker Weave (%d) and "
                                     "5 Strips and a String into a Wicker Basket (%d)." % (w["wicker_strip"][3], w["wicker_weave"][3], w["wicker_basket"][3]))
    L[K + "wicker_strip"] = "Split from 3 Bamboo (4 strips) at the Basket Weaver's Bench. Weave them into wicker blocks and baskets there."
    b = BRUSH
    L[K + "brush_maker"] = ("The Brush Maker ties 3 Hemp Twine into 2 Bristle Tufts (%d ticks), sets 1 Tuft, a Copper Ingot and a Stick into a Brush (%d), "
                            "3 Tufts and 2 Sticks into a Broom (%d) and 4 Tufts and 2 Strings into 2 Bristle Mats (%d)." %
                            (b["bristle_tuft"][3], b["brush"][3], b["broom"][3], b["bristle_mat"][3]))
    L[K + "bristle_tuft"] = "Tied from Hemp Twine at the Brush Maker (3 Twine make 2 Tufts). Sets into brushes, brooms and mats there."
    h = WHEEL
    L[K + "wheelwrights_bench"] = ("The Wheelwright's Bench builds a Wooden Wheel from 4 Planks and 2 Sticks (%d ticks), shoes it with 2 Iron Nuggets into a "
                                   "Shod Wheel (%d), mounts a Wheel and 2 Sticks as a Cart Wheel (%d) and builds a Wheelbarrow from a Shod Wheel, 2 Iron "
                                   "Plates and 3 Sticks (%d)." % (h["wooden_wheel"][3], h["shod_wheel"][3], h["cart_wheel"][3], h["wheelbarrow"][3]))
    L[K + "wooden_wheel"] = "Built from 4 planks and 2 sticks at the Wheelwright's Bench. Shoe it with iron nuggets there, or mount it as a Cart Wheel."
    L[K + "shod_wheel"] = "A Wooden Wheel with 2 Iron Nuggets, shod at the Wheelwright's Bench. A Wheelbarrow needs one."
    lp = LAMP
    L[K + "lampwrights_bench"] = ("The Lampwright's Bench assembles a Torch, 4 Iron Nuggets and a Glass Pane into a Lantern (%d ticks), a Soul Torch the same way "
                                  "into a Soul Lantern (%d), 3 Paper, a Tallow Candle and a Stick into 2 Paper Lanterns (%d) and a Tallow Candle, 4 Iron "
                                  "Nuggets and a Glass Pane into a Candle Lantern (%d)." % (lp["lantern"][3], lp["soul_lantern"][3],
                                                                                              lp["paper_lantern"][3], lp["candle_lantern"][3]))
    L[K + "paper_lanterns"] = ("The Paper Lantern gives off light level %d and the Candle Lantern light level %d. Both come from the Lampwright's Bench." %
                               (PAPER_LIGHT, CANDLE_LIGHT))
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
    print("trades chat 2: leather and woodcraft assets, recipes, tags, lang and advancements written")


if __name__ == "__main__":
    main()

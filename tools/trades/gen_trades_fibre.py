#!/usr/bin/env python3
"""Trades update (Workshop Machines), chat 1 (fibre): six Andesite-tier Workshop-base benches - the Wool Carder (Wool Roving), the Fulling
Mill (Felt), the Knitting Frame (Knit Cap, Scarf, Knit Socks), the Dye Trough (bulk dyed wool and felt), the Sailmaker's Bench (sails,
tents, awnings, tarps) and the Net Maker (Fishing Net, Cargo Net, Safety Net) - plus Felt blocks in 16 colours. Writes textures (Pillow,
seeded), models, blockstates, loot, every recipe, tags, lang and the advancements `trades/`. Never hand-edit what it writes. A rerun leaves
git status clean.

Usage (from the repo root): python3 tools/trades/gen_trades_fibre.py   (after gen_f2_textile.py: it only reads item ids of earlier systems)
Numbers below are quoted in lang, JEI and the guide and mirrored by `trades/fibre/Fibrecraft.java`, `FishingNetItem.java` and
`SafetyNetBlock.java`: change both.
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
STRESS, FULLING_STRESS = 4, 6                 # SU per RPM (Fibrecraft.STRESS / FULLING_STRESS)
ROVING_PER_WOOL, CARD_TICKS = 4, 60           # Wool Carder: 1 wool -> 4 Wool Roving
ROVING_TO_YARN, ROVING_SPIN_TICKS = 1, 40     # Spinning Wheel: 1 Wool Roving -> 1 Wool Yarn (a wool spun directly gives 2)
WATER = 100                                   # mB of Water per Fulling Mill run
FELT_PER_CLOTH, CLOTH_TICKS = 2, 80           # 1 Wool Cloth + water -> 2 Felt
ROVING_PER_FELT, ROVING_FELT_TICKS = 2, 60    # 2 Wool Roving + water -> 1 Felt
FELT_BLOCKS_PER_CRAFT = 4                     # 2x2 Felt -> 4 White Felt
# Knitting Frame: id -> (inputs [(item, count)], result, ticks)
KNIT = {
    "knit_cap": ([("wool_yarn", 3), ("felt", 1)], "knit_cap", 80),
    "scarf": ([("wool_yarn", 4), ("minecraft:string", 1)], "scarf", 100),
    "knit_socks": ([("wool_yarn", 2), ("leather_strap", 1)], "knit_socks", 60),
}
DYE_BATCH, DYE_WATER, DYE_TICKS = 8, 250, 100  # Dye Trough: 8 white wool / felt + 1 dye + 250 mB water -> 8 coloured
# Sailmaker's Bench: id -> (inputs, result id, count, ticks)
SAIL = {
    "white_sail": ([("sailcloth", 2), ("rope", 1)], "create:white_sail", 4, 100),
    "canvas_tent": ([("waterproof_canvas", 4), ("minecraft:stick", 2)], "canvas_tent", 4, 120),
    "canvas_awning": ([("waterproof_canvas", 2), ("minecraft:string", 1)], "canvas_awning", 6, 80),
    "canvas_windmill_sail": ([("canvas", 2), ("minecraft:stick", 2)], "canvas_windmill_sail", 6, 80),
    "canvas_tarp": ([("canvas", 2), ("tarred_rope", 1)], "canvas_tarp", 4, 60),
}
# Net Maker: id -> (inputs, result id, count, ticks)
NETS = {
    "netting": ([("hemp_twine", 3)], "netting", 4, 60),
    "fishing_net": ([("netting", 4), ("rope", 2)], "fishing_net", 1, 100),
    "cargo_net": ([("rope", 6)], "cargo_net", 4, 80),
    "safety_net": ([("netting", 6), ("tarred_rope", 2)], "safety_net", 1, 140),
}
NET_DURABILITY, NET_COOLDOWN = 64, 40         # FishingNetItem
SAFETY_FALL_PERCENT = 20                      # SafetyNetBlock: takes 20% of the fall damage

DYES = {  # vanilla dye colours (the colour of the wool in game), in DyeColor order
    "white": (249, 255, 254), "orange": (249, 128, 29), "magenta": (199, 78, 189), "light_blue": (58, 179, 218),
    "yellow": (254, 216, 61), "lime": (128, 199, 31), "pink": (243, 139, 170), "gray": (71, 79, 82),
    "light_gray": (157, 157, 151), "cyan": (22, 156, 156), "purple": (137, 50, 184), "blue": (60, 68, 170),
    "brown": (131, 84, 50), "green": (94, 124, 22), "red": (176, 46, 38), "black": (29, 29, 33),
}
FELTS = [d + "_felt" for d in DYES]
ITEMS = ["wool_roving", "felt", "knit_cap", "scarf", "knit_socks", "fishing_net"]
MACHINES = ["wool_carder", "fulling_mill", "knitting_frame", "dye_trough", "sailmakers_bench", "net_maker"]
DECOR = ["canvas_tarp", "cargo_net", "safety_net"]
BLOCKS = MACHINES + FELTS + DECOR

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


def felt_tex(name, base):
    """Dense, slightly fuzzy pressed wool: noise plus a faint diagonal weave."""
    seed = 700 + list(DYES).index(name)
    img = fill(base, seed, 0.06)
    rnd = random.Random(seed + 100)
    for _ in range(40):
        x, y = rnd.randint(0, 15), rnd.randint(0, 15)
        img.putpixel((x, y), shade(base, rnd.choice((0.9, 1.08))) + (255,))
    for i in range(16):
        x = (i * 3) % 16
        img.putpixel((x, i), shade(base, 0.95) + (255,))
    return img


def roving_item():
    img = canvas()
    rnd = random.Random(751)
    for i in range(14):                                   # a loose twisted strand running diagonally
        x, y = 1 + i, 13 - i
        for dx, dy in ((0, 0), (1, 0), (0, 1), (-1, 0)):
            c = shade((236, 232, 222), rnd.uniform(0.86, 1.04))
            put(img, [(x + dx, y + dy)], tuple(round(v) for v in c))
    for _ in range(10):                                   # fluff
        put(img, [(rnd.randint(1, 14), rnd.randint(1, 14))], (246, 244, 238))
    return img


def felt_item():
    img = canvas()
    rnd = random.Random(752)
    for y in range(3, 13):
        for x in range(2, 14):
            edge = x in (2, 13) or y in (3, 12)
            c = shade((198, 192, 178), (0.86 if edge else 1.0) + rnd.uniform(-0.04, 0.04))
            put(img, [(x, y)], tuple(round(v) for v in c))
    put(img, [(5, 6), (9, 8), (7, 10), (11, 5)], (222, 216, 202))
    return img


def cap_item():
    img = canvas()
    red, white = (178, 52, 44), (236, 232, 222)
    for y in range(5, 12):                                # dome
        half = 6 - max(0, 4 - (y - 5)) // 1
        for x in range(8 - half, 8 + half):
            put(img, [(x, y)], shade(red, 0.9 + ((x + y) % 2) * 0.12))
    for x in range(2, 14):                                # ribbed cuff
        for y in (12, 13):
            put(img, [(x, y)], shade(white, 0.92 + (x % 2) * 0.1))
    put(img, [(7, 3), (8, 3), (7, 4), (8, 4), (6, 4), (9, 4)], white)  # bobble
    return img


def scarf_item():
    img = canvas()
    cols = [(178, 52, 44), (236, 232, 222)]
    for y in range(3, 13):                                # a hanging scarf, striped
        for x in range(3, 13):
            put(img, [(x, y)], shade(cols[(y // 2) % 2], 0.92 + (x % 2) * 0.1))
    for x in (3, 5, 7, 9, 11):                            # fringe
        put(img, [(x, 13), (x, 14)], (226, 220, 206))
    return img


def socks_item():
    img = canvas()
    grey, white = (110, 116, 122), (236, 232, 222)
    for y in range(2, 11):                                # leg
        for x in range(4, 9):
            put(img, [(x, y)], shade(grey, 0.92 + (y % 2) * 0.1))
    for y in range(9, 14):                                # foot
        for x in range(4, 13):
            put(img, [(x, y)], shade(grey, 0.92 + (x % 2) * 0.1))
    for x in range(4, 9):
        put(img, [(x, 2), (x, 3)], white)                 # cuff
    put(img, [(11, 11), (12, 11), (11, 12), (12, 12)], white)  # toe
    return img


def fishing_net_item():
    img = canvas()
    rope, wood = (150, 118, 72), (112, 82, 46)
    cx = cy = 7.0
    for y in range(16):
        for x in range(16):
            d = ((x - cx) ** 2 + (y - cy) ** 2) ** 0.5
            if 4.4 <= d <= 5.8:
                put(img, [(x, y)], shade(wood, 1.1 if (x + y) % 2 else 0.9))
            elif d < 4.4 and ((x + y) % 3 == 0 or (x - y) % 3 == 0):
                put(img, [(x, y)], shade(rope, 1.0))
    for i in range(6):                                    # handle
        put(img, [(11 + i // 2, 11 + i // 2 + (i % 2)), (12 + i // 2, 11 + i // 2 + (i % 2))], wood)
    return img


def tarp_tex():
    img = fill((196, 178, 142), 761, 0.05)
    for y in range(16):                                   # canvas weave
        for x in range(16):
            if (x + y) % 4 == 0:
                img.putpixel((x, y), shade((196, 178, 142), 0.9) + (255,))
    for x, y in ((1, 1), (14, 1), (1, 14), (14, 14)):     # grommets
        put(img, [(x, y)], (92, 84, 70))
    for x in range(16):
        put(img, [(x, 0), (x, 15)], shade((196, 178, 142), 0.82))
    return img


def net_tex(border):
    """A net of rope on transparent: a 4 px lattice; `border` adds a heavier edge rope (the Safety Net's)."""
    img = canvas()
    rope = (150, 118, 72)
    for y in range(16):
        for x in range(16):
            if x % 4 == 0 or y % 4 == 0:
                put(img, [(x, y)], shade(rope, 0.9 + ((x + y) % 2) * 0.16))
    for k in range(0, 16, 4):                             # knots
        for j in range(0, 16, 4):
            put(img, [(k, j)], (96, 72, 42))
    if border:
        for i in range(16):
            for e in (0, 1, 14, 15):
                put(img, [(i, e), (e, i)], shade((124, 96, 56), 0.9 + (i % 2) * 0.14))
    return img


def textures():
    save("item/trades/wool_roving", roving_item())
    save("item/trades/felt", felt_item())
    save("item/trades/knit_cap", cap_item())
    save("item/trades/scarf", scarf_item())
    save("item/trades/knit_socks", socks_item())
    save("item/trades/fishing_net", fishing_net_item())
    for name, rgb in DYES.items():
        save("block/trades/%s_felt" % name, felt_tex(name, rgb))
    save("block/trades/canvas_tarp", tarp_tex())
    save("block/trades/cargo_net", net_tex(False))
    save("block/trades/safety_net", net_tex(True))


# ---- Models, blockstates, loot ----------------------------------------------------------------------------------------------

def mref(path):
    return "%s:%s" % (MOD, path)


def item_models():
    for i in ITEMS:
        asset("models/item/%s.json" % i, {"parent": "minecraft:item/generated", "textures": {"layer0": mod("item/trades/" + i)}})


def decor_assets():
    for f in FELTS:
        t = mod("block/trades/" + f)
        dec.model("block/" + f, {"parent": "minecraft:block/cube_all", "textures": {"all": t}})
        dec.blockstate(f, {"variants": {"": {"model": dec.mdl(f)}}})
        dec.item_model(f, dec.mdl(f))
        dec.loot(f)
    # Canvas Tarp: the vanilla carpet shape
    dec.model("block/canvas_tarp", {"parent": "minecraft:block/carpet", "textures": {"wool": mod("block/trades/canvas_tarp")}})
    dec.blockstate("canvas_tarp", {"variants": {"": {"model": dec.mdl("canvas_tarp")}}})
    dec.item_model("canvas_tarp", dec.mdl("canvas_tarp"))
    dec.loot("canvas_tarp")
    # Cargo Net: the vanilla ladder model with a net texture
    t = mod("block/trades/cargo_net")
    dec.model("block/cargo_net", {"parent": "minecraft:block/ladder", "render_type": "minecraft:cutout",
                                  "textures": {"particle": t, "texture": t}})
    facing = {"north": 0, "east": 90, "south": 180, "west": 270}
    dec.blockstate("cargo_net", {"variants": {"facing=%s" % f: ({"model": dec.mdl("cargo_net")} | ({"y": y} if y else {}))
                                              for f, y in facing.items()}})
    asset("models/item/cargo_net.json", {"parent": "minecraft:item/generated", "textures": {"layer0": t}})
    dec.loot("cargo_net")
    # Safety Net: a low sheet of rope net with a solid heavy edge
    n = mod("block/trades/safety_net")
    dec.model("block/safety_net", {"parent": "minecraft:block/block", "render_type": "minecraft:cutout",
                                   "textures": {"net": n, "particle": n},
                                   "elements": [box([0, 0, 0], [16, 6, 16], "#net", name="net")]})
    dec.blockstate("safety_net", {"variants": {"": {"model": dec.mdl("safety_net")}}})
    dec.item_model("safety_net", dec.mdl("safety_net"))
    dec.loot("safety_net")
    for m in MACHINES:
        tan.loot_table(m)


# ---- Machines --------------------------------------------------------------------------------------------------------------

def tex(wood, log, extra=None):
    t = {"casing": "create:block/andesite_casing", "wood": "minecraft:block/" + wood, "log": "minecraft:block/" + log,
         "iron": "minecraft:block/iron_block", "axis": "create:block/axis", "axis_top": "create:block/axis_top",
         "wool": "minecraft:block/white_wool", "particle": "minecraft:block/" + wood}
    t.update(extra or {})
    return t


def posts(y0, y1, size=2, inset=0):
    out = []
    for i, (x, z) in enumerate([(inset, inset), (16 - inset - size, inset), (inset, 16 - inset - size), (16 - inset - size, 16 - inset - size)]):
        out.append(box([x, y0, z], [x + size, y1, z + size], "#log", name="post%d" % i))
    return out


def trough(top, liquid, key):
    """A square trough: four walls, a floor and a liquid surface."""
    return [
        box([0, 0, 0], [16, 3, 16], "#casing", name="plinth"),
        box([0, 3, 0], [16, top, 2], "#wood", name="wall_n"),
        box([0, 3, 14], [16, top, 16], "#wood", name="wall_s"),
        box([0, 3, 2], [2, top, 14], "#wood", name="wall_w"),
        box([14, 3, 2], [16, top, 14], "#wood", name="wall_e"),
        box([2, 3, 2], [14, 4, 14], "#log", name="floor"),
        box([2, liquid, 2], [14, liquid + 0.5, 14], "#" + key, name="liquid"),
    ]


def carder_frame():
    return [
        box([0, 0, 0], [16, 3, 16], "#casing", name="plinth"),
        box([1, 3, 1], [15, 7, 15], "#wood", name="table"),
        box([1, 7, 1], [15, 14, 3], "#log", name="board"),
        box([2, 8, 3], [14, 13, 3.5], "#iron", name="teeth"),
        box([3, 7, 5], [13, 9, 13], "#wool", name="tuft"),
    ]


def carder_drum():
    return [
        tan.shaft([6, 3, 6], [10, 12, 10]),
        box([3, 9, 7.5], [13, 10.5, 8.5], "#iron", name="card_x"),
        box([7.5, 11, 3], [8.5, 12.5, 13], "#iron", name="card_z"),
        box([5, 7.5, 5], [11, 8.5, 11], "#log", name="hub"),
    ]


def fulling_frame():
    return trough(10, 8, "wool")


def fulling_stocks():
    return [
        tan.shaft([6, 4, 6], [10, 14, 10]),
        box([2, 9, 7], [14, 11, 9], "#log", name="arm_x"),
        box([1, 6, 6.5], [3.5, 12, 9.5], "#wood", name="stock_a"),
        box([12.5, 6, 6.5], [15, 12, 9.5], "#wood", name="stock_b"),
        box([7, 9, 2], [9, 11, 14], "#log", name="arm_z"),
    ]


def knitting_frame():
    return [
        box([0, 0, 0], [16, 3, 16], "#casing", name="plinth"),
        *posts(3, 13),
        box([0, 13, 0], [16, 15, 2], "#log", name="rail_n"),
        box([0, 13, 14], [16, 15, 16], "#log", name="rail_s"),
        box([0, 13, 2], [2, 15, 14], "#log", name="rail_w"),
        box([14, 13, 2], [16, 15, 14], "#log", name="rail_e"),
        box([2, 5, 2], [14, 6, 14], "#wood", name="shelf"),
        box([3, 6, 3], [8, 9, 8], "#wool", name="basket"),
    ]


def knitting_needles():
    return [
        tan.shaft([6, 3, 6], [10, 15, 10]),
        box([2, 11, 7.5], [14, 12, 8.5], "#iron", name="needle_x"),
        box([7.5, 11, 2], [8.5, 12, 14], "#iron", name="needle_z"),
        box([5, 10, 5], [11, 11, 11], "#log", name="ring"),
    ]


def dye_frame():
    return trough(10, 8.5, "dye")


def dye_paddle():
    return [
        tan.shaft([6, 4, 6], [10, 15, 10]),
        box([3, 6, 7.5], [13, 12, 8.5], "#wood", name="blade_x"),
        box([7.5, 6, 3], [8.5, 12, 13], "#wood", name="blade_z"),
        box([5, 12, 5], [11, 13, 11], "#log", name="hub"),
    ]


def sail_frame():
    e = [box([0, 0, 0], [16, 3, 16], "#casing", name="plinth")]
    for i, (x, z) in enumerate([(1, 2), (13, 2), (1, 12), (13, 12)]):
        e.append(box([x, 3, z], [x + 2, 9, z + 2], "#wood", name="leg%d" % i))
    e += [
        box([0, 9, 1], [16, 11, 15], "#wood", name="top"),
        box([2, 11, 3], [14, 14, 13], "#wool", name="canvas_roll"),
        box([1, 11, 7.5], [2, 15, 8.5], "#log", name="spar_a"),
        box([14, 11, 7.5], [15, 15, 8.5], "#log", name="spar_b"),
    ]
    return e


def sail_reel():
    return [
        tan.shaft([6, 3, 6], [10, 9, 10]),
        box([3, 4, 7.5], [13, 5, 8.5], "#iron", name="spoke_x"),
        box([7.5, 4, 3], [8.5, 5, 13], "#iron", name="spoke_z"),
        box([5, 5, 5], [11, 7, 11], "#log", name="roller"),
    ]


def net_frame():
    return [
        box([0, 0, 0], [16, 3, 16], "#casing", name="plinth"),
        *posts(3, 15),
        box([0, 14, 0], [16, 16, 2], "#log", name="beam_n"),
        box([0, 14, 14], [16, 16, 16], "#log", name="beam_s"),
        box([2, 6, 13.5], [14, 14, 14], "#net", name="net_hanging"),
        box([2, 3, 2], [14, 5, 14], "#wood", name="bed"),
    ]


def net_shuttle():
    return [
        tan.shaft([6, 5, 6], [10, 13, 10]),
        box([3, 8, 7.5], [13, 9, 8.5], "#iron", name="arm_x"),
        box([7.5, 10, 3], [8.5, 11, 13], "#iron", name="arm_z"),
        box([2, 7.5, 7], [4, 9.5, 9], "#log", name="shuttle_a"),
        box([12, 7.5, 7], [14, 9.5, 9], "#log", name="shuttle_b"),
    ]


def machines():
    n = mod("block/trades/safety_net")
    tan.machine("wool_carder", tex("spruce_planks", "stripped_spruce_log"), carder_frame(), ("casing", "wood", "log", "iron", "wool"),
                "drum", carder_drum(), ("axis", "axis_top", "iron", "log"))
    tan.machine("fulling_mill", tex("oak_planks", "stripped_oak_log"), fulling_frame(), ("casing", "wood", "log", "wool"),
                "stocks", fulling_stocks(), ("axis", "axis_top", "wood", "log"))
    tan.machine("knitting_frame", tex("birch_planks", "stripped_birch_log"), knitting_frame(), ("casing", "wood", "log", "wool"),
                "needles", knitting_needles(), ("axis", "axis_top", "iron", "log"))
    tan.machine("dye_trough", tex("dark_oak_planks", "stripped_dark_oak_log", {"dye": "minecraft:block/blue_wool"}), dye_frame(),
                ("casing", "wood", "log", "dye"), "paddle", dye_paddle(), ("axis", "axis_top", "wood", "log"))
    tan.machine("sailmakers_bench", tex("oak_planks", "stripped_oak_log"), sail_frame(), ("casing", "wood", "log", "wool"),
                "reel", sail_reel(), ("axis", "axis_top", "iron", "log"))
    tan.machine("net_maker", tex("jungle_planks", "stripped_jungle_log", {"net": n}), net_frame(), ("casing", "wood", "log", "net"),
                "shuttle", net_shuttle(), ("axis", "axis_top", "iron", "log"), render_type="minecraft:cutout")
    append_tag(DATA / "minecraft/tags/block/mineable/pickaxe.json", [mod(m) for m in MACHINES])
    append_tag(DATA / "minecraft/tags/block/climbable.json", [mod("cargo_net")])
    append_tag(DATA / "minecraft/tags/item/freeze_immune_wearables.json", [mod(i) for i in ("knit_cap", "scarf", "knit_socks")])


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


def shapeless(path, ingredients, out, count=1):
    recipe("crafting/trades/" + path, {"type": "minecraft:crafting_shapeless", "category": "misc",
                                       "ingredients": [item(i) for i in ingredients], "result": result(out, count)})


def recipes():
    common = {"M": "andesite_mechanism", "S": "create:shaft", "C": "create:andesite_casing", "P": "#c:plates/iron"}
    for machine, x in (("wool_carder", "minecraft:shears"), ("fulling_mill", "minecraft:cauldron"),
                       ("knitting_frame", "minecraft:iron_bars"), ("dye_trough", "minecraft:bucket"),
                       ("sailmakers_bench", "canvas"), ("net_maker", "netting")):
        shaped(machine, ["XMX", "SCS", "P P"], {**common, "X": x}, machine)

    # Wool Carder and the Spinning Wheel
    processing(mod("carding"), "carding/trades/wool_roving", [item("#minecraft:wool")], [result("wool_roving", ROVING_PER_WOOL)], CARD_TICKS)
    processing(mod("spinning"), "spinning/trades/wool_roving", [item("wool_roving")], [result("wool_yarn", ROVING_TO_YARN)],
               ROVING_SPIN_TICKS)
    # Fulling Mill
    processing(mod("fulling"), "fulling/trades/felt_from_cloth", [item("wool_cloth"), fluid("minecraft:water", WATER)],
               [result("felt", FELT_PER_CLOTH)], CLOTH_TICKS)
    processing(mod("fulling"), "fulling/trades/felt_from_roving", entries([("wool_roving", ROVING_PER_FELT)]) + [fluid("minecraft:water", WATER)],
               [result("felt")], ROVING_FELT_TICKS)
    shaped("white_felt", ["FF", "FF"], {"F": "felt"}, "white_felt", FELT_BLOCKS_PER_CRAFT)
    # Knitting Frame
    for rid, (inputs, out, ticks) in KNIT.items():
        processing(mod("knitting"), "knitting/trades/" + rid, entries(inputs), [result(out)], ticks)
    # Dye Trough: 15 coloured wools and 15 coloured felts
    for dye in DYES:
        if dye == "white":
            continue
        processing(mod("dyeing"), "dyeing/trades/%s_wool" % dye,
                   entries([("minecraft:white_wool", DYE_BATCH), ("minecraft:%s_dye" % dye, 1)]) + [fluid("minecraft:water", DYE_WATER)],
                   [result("minecraft:%s_wool" % dye, DYE_BATCH)], DYE_TICKS)
        processing(mod("dyeing"), "dyeing/trades/%s_felt" % dye,
                   entries([("white_felt", DYE_BATCH), ("minecraft:%s_dye" % dye, 1)]) + [fluid("minecraft:water", DYE_WATER)],
                   [result("%s_felt" % dye, DYE_BATCH)], DYE_TICKS)
        shapeless("%s_felt" % dye, ["white_felt", "minecraft:%s_dye" % dye], "%s_felt" % dye)
    # Sailmaker's Bench and Net Maker
    for rid, (inputs, out, count, ticks) in SAIL.items():
        processing(mod("sailmaking"), "sailmaking/trades/" + rid, entries(inputs), [result(out, count)], ticks)
    for rid, (inputs, out, count, ticks) in NETS.items():
        processing(mod("net_making"), "net_making/trades/" + rid, entries(inputs), [result(out, count)], ticks)


# ---- Tags ------------------------------------------------------------------------------------------------------------------

def tags():
    append_tag(MODID_DATA / "tags/item/trades_items.json", [mod(i) for i in ITEMS + MACHINES + FELTS + DECOR])


# ---- Advancements ----------------------------------------------------------------------------------------------------------

TREE = [
    ("root", None, "own", MACHINES, "task", "Trade Secrets", "Get a bench of the fibre trades: Wool Carder, Fulling Mill, Knitting Frame, "
                                                              "Dye Trough, Sailmaker's Bench or Net Maker"),
    ("wool_carder", "root", "place", "wool_carder", "task", "Card Carrying", "Place a Wool Carder"),
    ("wool_roving", "wool_carder", "own", ["wool_roving"], "task", "Fluff Piece", "Card wool into Wool Roving"),
    ("fulling_mill", "wool_roving", "place", "fulling_mill", "task", "Full Measure", "Place a Fulling Mill"),
    ("felt", "fulling_mill", "own", ["felt"], "task", "Pressed for Warmth", "Full wool cloth or roving into Felt"),
    ("knitting_frame", "felt", "place", "knitting_frame", "task", "Knit One", "Place a Knitting Frame"),
    ("knitwear", "knitting_frame", "own", ["knit_cap", "scarf", "knit_socks"], "goal", "Warm Front",
     "Knit a Knit Cap, Scarf or Knit Socks"),
    ("dye_trough", "root", "place", "dye_trough", "task", "Dye Hard", "Place a Dye Trough"),
    ("true_colours", "dye_trough", "own", [f for f in FELTS if f != "white_felt"], "goal", "True Colours", "Dye felt in any colour"),
    ("sailmakers_bench", "root", "place", "sailmakers_bench", "task", "Shipshape", "Place a Sailmaker's Bench"),
    ("canvas_goods", "sailmakers_bench", "own", ["create:white_sail", "canvas_tent", "canvas_awning", "canvas_windmill_sail", "canvas_tarp"],
     "task", "Wind in the Sails", "Sew a sail, tent, awning or tarp"),
    ("net_maker", "root", "place", "net_maker", "task", "Net Gain", "Place a Net Maker"),
    ("fishing_net", "net_maker", "own", ["fishing_net"], "goal", "Cast Your Net", "Make a Fishing Net"),
    ("safety_net", "net_maker", "own", ["safety_net", "cargo_net"], "task", "Safety Net", "Make a Safety Net or a Cargo Net"),
]


# ---- Lang ------------------------------------------------------------------------------------------------------------------

def title(i):
    return i.replace("_", " ").title()


def lang():
    L = {}

    def tip(prefix, summary, cond=None, beh=None):
        L[prefix + ".tooltip.summary"] = summary
        for n, (c, b) in enumerate(zip(cond or [], beh or []), 1):
            L[prefix + ".tooltip.condition%d" % n] = c
            L[prefix + ".tooltip.behaviour%d" % n] = b

    B, I = "block." + MOD + ".", "item." + MOD + "."
    for k, v in {"wool_roving": "Wool Roving", "felt": "Felt", "knit_cap": "Knit Cap", "scarf": "Scarf", "knit_socks": "Knit Socks",
                 "fishing_net": "Fishing Net"}.items():
        L[I + k] = v
    names = {"wool_carder": "Wool Carder", "fulling_mill": "Fulling Mill", "knitting_frame": "Knitting Frame", "dye_trough": "Dye Trough",
             "sailmakers_bench": "Sailmaker's Bench", "net_maker": "Net Maker", "canvas_tarp": "Canvas Tarp", "cargo_net": "Cargo Net",
             "safety_net": "Safety Net"}
    for d in DYES:
        names[d + "_felt"] = title(d) + " Felt"
    for k, v in names.items():
        L[B + k] = v

    bench = ["When powered from below", "When its output is full"]
    stall = "It _stalls_ until there is room."
    water = "Water comes in through pipes on any side but the shaft (2,000 mB tank)."

    tip(B + "wool_carder", "Combs any wool into _%d Wool Roving_." % ROVING_PER_WOOL, bench,
        ["Cards what funnels, chutes, belts or arms put in, faster the faster it turns. It has 2 input slots and 9 output slots.", stall])
    tip(B + "fulling_mill", "Fulls _Wool Cloth_ or _Wool Roving_ with water into dense _Felt_.", bench + ["When it has no water"],
        ["Stamps what is put in, faster the faster it turns. It has 3 input slots and 9 output slots. " + water, stall,
         "It waits for %d mB of Water per run." % WATER])
    tip(B + "knitting_frame", "Knits _Wool Yarn_ into a Knit Cap, a Scarf or Knit Socks.", bench,
        ["Knits what is put in, faster the faster it turns. It has 3 input slots and 9 output slots.", stall])
    tip(B + "dye_trough", "Dyes %d White Wool or White Felt at once with one dye and water." % DYE_BATCH, bench + ["When it has no water"],
        ["Steeps what is put in, faster the faster it turns. It has 3 input slots and 9 output slots. " + water, stall,
         "It waits for %d mB of Water per run." % DYE_WATER])
    tip(B + "sailmakers_bench", "Sews _Sailcloth_ and _Canvas_ into sails, tents, awnings and tarps.", bench,
        ["Sews what is put in, faster the faster it turns. It has 3 input slots and 9 output slots.", stall])
    tip(B + "net_maker", "Knots _Hemp Twine_, Netting and Rope into nets.", bench,
        ["Knots what is put in, faster the faster it turns. It has 3 input slots and 9 output slots.", stall])

    tip(I + "wool_roving", "Combed wool, ready to spin: the Spinning Wheel makes 1 Wool Yarn from each, or full %d with water into a Felt." % ROVING_PER_FELT)
    tip(I + "felt", "Dense pressed wool. %d make %d White Felt blocks; knit it into a Knit Cap." % (4, FELT_BLOCKS_PER_CRAFT))
    tip(I + "knit_cap", "Warm knitwear for the head. Stops powder snow from freezing you. Right-click to wear it.")
    tip(I + "scarf", "Warm knitwear for the chest. Stops powder snow from freezing you. Right-click to wear it.")
    tip(I + "knit_socks", "Warm knitwear for the feet. Stops powder snow from freezing you. Right-click to wear it.")
    tip(I + "fishing_net", "Right-click water to sweep it for a catch (fish, junk or treasure, like a bait-less Mechanical Fisher). "
        "Lasts %d casts, one cast every %d ticks." % (NET_DURABILITY, NET_COOLDOWN))
    tip(B + "canvas_tarp", "A tarp of canvas that lies flat like a carpet.")
    tip(B + "cargo_net", "A net hung on a wall: climb it like a ladder.")
    tip(B + "safety_net", "A low net of rope. You take only _%d percent_ of the fall damage when you land on it." % SAFETY_FALL_PERCENT)
    for d in DYES:
        tip(B + d + "_felt", "Pressed wool in a solid colour.")

    for k, v in {"carding": "Carding", "fulling": "Fulling", "knitting": "Knitting", "dyeing": "Dyeing", "sailmaking": "Sailmaking",
                 "net_making": "Net Making"}.items():
        L["createevenmorerecipes.recipe." + k] = v
    K = "createevenmorerecipes.info.trades."
    L[K + "wool_carder"] = ("The Wool Carder combs 1 wool of any colour into %d Wool Roving (%d ticks). The Spinning Wheel spins each Roving into 1 Wool "
                            "Yarn (%d ticks), so carding first gives %d Yarn from a wool instead of 2." % (ROVING_PER_WOOL, CARD_TICKS,
                                                                                                            ROVING_SPIN_TICKS, ROVING_PER_WOOL))
    L[K + "wool_roving"] = ("Carded from any wool at the Wool Carder. Spin it into Wool Yarn at the Spinning Wheel, or full %d Roving with %d mB of Water "
                            "into a Felt at the Fulling Mill." % (ROVING_PER_FELT, WATER))
    L[K + "fulling_mill"] = ("The Fulling Mill stamps %d mB of Water into Wool Cloth (%d Felt, %d ticks) or into %d Wool Roving (1 Felt, %d ticks)." %
                             (WATER, FELT_PER_CLOTH, CLOTH_TICKS, ROVING_PER_FELT, ROVING_FELT_TICKS))
    L[K + "felt"] = ("Pressed wool from the Fulling Mill. Craft 4 into %d White Felt blocks, or knit one into a Knit Cap at the Knitting Frame." %
                     FELT_BLOCKS_PER_CRAFT)
    L[K + "felt_blocks"] = ("White Felt is crafted from 4 Felt. Another colour is 1 White Felt and a dye, or %d White Felt, 1 dye and %d mB of Water "
                            "in the Dye Trough." % (DYE_BATCH, DYE_WATER))
    L[K + "knitting_frame"] = ("The Knitting Frame knits Wool Yarn: 3 Yarn and a Felt make a Knit Cap (%d ticks), 4 Yarn and a String a Scarf (%d), 2 "
                               "Yarn and a Leather Strap Knit Socks (%d)." % (KNIT["knit_cap"][2], KNIT["scarf"][2], KNIT["knit_socks"][2]))
    L[K + "knitwear"] = ("Wear it in its armor slot (right-click): no armor value, but powder snow cannot freeze you. The Knit Cap goes on the head, the "
                         "Scarf on the chest and the Socks on the feet.")
    L[K + "dye_trough"] = ("The Dye Trough dyes %d White Wool or %d White Felt with 1 dye and %d mB of Water into %d of the colour (%d ticks): 15 "
                           "colours each." % (DYE_BATCH, DYE_BATCH, DYE_WATER, DYE_BATCH, DYE_TICKS))
    L[K + "sailmakers_bench"] = ("The Sailmaker's Bench sews 2 Sailcloth and a Rope into 4 White Sails, 4 Waterproof Canvas and 2 Sticks into 4 Canvas "
                                 "Tents, 2 Waterproof Canvas and a String into 6 Awnings, 2 Canvas and 2 Sticks into 6 Windmill Sails and 2 Canvas and a "
                                 "Tarred Rope into 4 Canvas Tarps.")
    L[K + "canvas_tarp"] = "Sewn from 2 Canvas and a Tarred Rope (4 tarps) at the Sailmaker's Bench. It lies flat like a carpet."
    L[K + "net_maker"] = ("The Net Maker knots 3 Hemp Twine into 4 Netting (%d ticks), 4 Netting and 2 Rope into a Fishing Net (%d), 6 Rope into 4 Cargo "
                          "Nets (%d) and 6 Netting and 2 Tarred Rope into a Safety Net (%d)." % (NETS["netting"][3], NETS["fishing_net"][3],
                                                                                                  NETS["cargo_net"][3], NETS["safety_net"][3]))
    L[K + "fishing_net"] = ("Right-click water to sweep it: one catch from the Mechanical Fisher's bait-less table (85 percent fish, 10 percent junk, 5 percent treasure) per "
                            "cast, %d casts in all, %d ticks apart." % (NET_DURABILITY, NET_COOLDOWN))
    L[K + "cargo_net"] = "6 Rope make 4 Cargo Nets at the Net Maker. Hang one on a wall and climb it."
    L[K + "safety_net"] = ("A Safety Net takes %d percent of the fall damage of whoever lands on it. 6 Netting and 2 Tarred Rope make one at the Net Maker." %
                           SAFETY_FALL_PERCENT)
    L.update(build_advancements(TREE, "minecraft:textures/block/white_wool.png"))
    return L


def main():
    textures()
    item_models()
    decor_assets()
    machines()
    recipes()
    tags()
    write_lang(lang())
    print("trades chat 1: fibre assets, recipes, tags, lang and advancements written")


if __name__ == "__main__":
    main()

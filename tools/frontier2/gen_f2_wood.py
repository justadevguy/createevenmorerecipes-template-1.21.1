#!/usr/bin/env python3
"""Frontier + Workshop expansion, chat 4 (woodworks and masonry): the Wood Chipper (Wood Chips, Chip Briquettes), the Planer (Veneer,
Glued Veneer, Plywood), the Cooper's Bench (Barrel Staves, Iron Hoops, the Wooden Barrel), the Stone Dresser (Ashlar, Ashlar Bricks) and
the decor (Thatch, Timber-Frame, Plywood, Ashlar with stairs and slabs). Writes textures (Pillow, seeded), models, blockstates, loot, every
recipe, tags, lang and the advancements of the chat. Never hand-edit what it writes. A rerun leaves git status clean.

Usage (from the repo root): python3 tools/frontier2/gen_f2_wood.py   (after gen_f2_core.py, gen_f2_fibre.py, gen_f2_textile.py and
gen_f2_gear.py: it appends to `frontier2_items`, which gen_f2_fibre.py writes)
Numbers below are quoted in lang, JEI and the guide and mirrored by `frontier2/wood/Woodworks.java` and `WoodenBarrelBlockEntity.java`:
change both.
"""

import random
import sys
from pathlib import Path

HERE = Path(__file__).resolve().parent
sys.path.insert(0, str(HERE))
sys.path.insert(0, str(HERE.parent / "frontier"))
sys.path.insert(0, str(HERE.parent / "workshop"))
from f2_common import (ASSETS, DATA, MOD, MODID_DATA, append_tag, asset, build_advancements, fluid, item, mod,  # noqa: E402
                       processing, recipe, result, write_json, write_lang)
import gen_tanning as tan  # noqa: E402
import gen_andesite_decor as dec  # noqa: E402
from workshop_common import box  # noqa: E402

from PIL import Image  # noqa: E402

# Recipes that share a grid get their signature item back when this script exits (tools/recipe_variants.py).
sys.path.insert(0, str(Path(__file__).resolve().parents[1]))
import recipe_variants  # noqa: E402,F401

# ---- The numbers (quoted in lang, JEI and the guide) -------------------------------------------------------------------
BARREL_CAPACITY = 4000      # mB
BARREL_MAX_TEMP = 450       # K (water 300, lava 1300)
GLUE_PER_VENEER = 25        # mB of Hide Glue
# Chipper recipes: id -> (inputs [(item, count)], chips, ticks)
CHIP = {
    "logs": ([("#minecraft:logs", 1)], 6, 80),
    "planks": ([("#minecraft:planks", 1)], 2, 40),
    "leaves": ([("#minecraft:leaves", 1)], 1, 30),
    "sticks": ([("minecraft:stick", 4)], 1, 40),
}
BRIQUETTE_CHIPS, BRIQUETTE_COKE_TIME, BRIQUETTE_CREOSOTE = 6, 300, 150
PULP_CHIPS, PULP_WATER, PULP_OUT = 4, 250, 2
COMPOST_CHANCE = 0.3
VENEER_PER_PLANK, PLANER_CHIPS, PLANER_TICKS = 4, 1, 60
SHEETS_PER_CRAFT = 3
STAVES_PER_PLANK, HOOP_NUGGETS, BARREL_STAVES, BARREL_HOOPS = 2, 3, 6, 2
# Cooper recipes: id -> (inputs, result id, count, ticks)
COOPER = {
    "barrel_stave": ([("#minecraft:planks", 1)], "barrel_stave", STAVES_PER_PLANK, 60),
    "iron_hoop": ([("#c:nuggets/iron", HOOP_NUGGETS)], "iron_hoop", 1, 60),
    "wooden_barrel": ([("barrel_stave", BARREL_STAVES), ("iron_hoop", BARREL_HOOPS)], "wooden_barrel", 1, 140),
}
# Stone Dresser recipes: id -> (inputs, result id, ticks)
DRESS = {
    "ashlar_from_stone": ([("minecraft:stone", 1)], "ashlar", 60),
    "ashlar_from_cobblestone": ([("#c:cobblestones", 1)], "ashlar", 100),
    "ashlar_bricks": ([("ashlar", 1)], "ashlar_bricks", 60),
}

ITEMS = ["wood_chips", "chip_briquette", "veneer", "glued_veneer", "plywood_sheet", "barrel_stave", "iron_hoop"]
MACHINES = ["wood_chipper", "planer", "coopers_bench", "stone_dresser"]
# decor families: base -> (has stairs + slab, tool tag)
FAMILIES = ["thatch", "plywood", "ashlar", "ashlar_bricks"]
STAIR_ID = {"thatch": "thatch_stairs", "plywood": "plywood_stairs", "ashlar": "ashlar_stairs", "ashlar_bricks": "ashlar_brick_stairs"}
SLAB_ID = {"thatch": "thatch_slab", "plywood": "plywood_slab", "ashlar": "ashlar_slab", "ashlar_bricks": "ashlar_brick_slab"}
FRAMES = ["timber_frame", "timber_frame_cross", "timber_frame_post"]
DECOR = [x for f in FAMILIES for x in (f, STAIR_ID[f], SLAB_ID[f])] + FRAMES
BLOCKS = MACHINES + ["wooden_barrel"] + DECOR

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
            img.putpixel((x, y), colour + (255,))


def thatch_tex():
    img = fill((196, 164, 82), 401, 0.09)
    rnd = random.Random(402)
    for x in range(16):                                   # vertical straw streaks
        for y in range(16):
            if rnd.random() < 0.3:
                img.putpixel((x, y), shade((226, 196, 112), 1 + rnd.uniform(-0.06, 0.06)) + (255,))
    for y in (3, 7, 11, 15):                              # binding rows, a darker line
        for x in range(16):
            img.putpixel((x, y), shade((142, 112, 52), 1 + (x % 3) * 0.04) + (255,))
    return img


def plywood_tex():
    img = fill((214, 184, 132), 411, 0.04)
    rnd = random.Random(412)
    for y in range(16):                                   # grain, alternating layers
        for x in range(16):
            if (y // 2) % 2 == 0 and rnd.random() < 0.35:
                img.putpixel((x, y), shade((186, 152, 100), 1 + rnd.uniform(-0.05, 0.05)) + (255,))
    for y in (0, 8):
        for x in range(16):
            img.putpixel((x, y), shade((150, 118, 74), 1.0) + (255,))
    return img


def ashlar_tex(bricks):
    rnd = random.Random(421 + bricks)
    img = fill((150, 150, 146), 421 + bricks, 0.035)
    rows = 4 if bricks else 2
    h = 16 // rows
    for r in range(rows):
        y0 = r * h
        for x in range(16):
            img.putpixel((x, y0), shade((104, 104, 100), 1.0) + (255,))
        offset = 8 if r % 2 else 0
        for x0 in ((offset, offset + 8) if bricks else (0,)):
            for y in range(y0, y0 + h):
                img.putpixel((x0 % 16, y), shade((104, 104, 100), 1.0) + (255,))
        for x in range(16):                               # a lit upper edge under every joint
            if y0 + 1 < 16:
                img.putpixel((x, y0 + 1), shade((176, 176, 170), 1 + rnd.uniform(-0.02, 0.02)) + (255,))
    return img


def frame_tex(kind):
    img = fill((226, 218, 196), 431, 0.025)               # lime plaster
    beam, dark = (92, 62, 36), (66, 42, 24)
    for i in range(16):
        for t in (0, 1, 14, 15):                           # the frame, 2 px
            put(img, [(i, t), (t, i)], beam if t in (1, 14) else dark)
    if kind == "timber_frame_cross":
        for i in range(2, 14):
            put(img, [(i, i), (i, 15 - i), (i + 1, i), (i + 1, 15 - i)], beam)
    if kind == "timber_frame_post":
        for y in range(2, 14):
            put(img, [(7, y), (8, y)], beam)
    return img


def barrel_side():
    img = fill((158, 112, 60), 441, 0.05)
    for x in (0, 3, 7, 11, 15):                           # stave joints
        for y in range(16):
            img.putpixel((x, y), shade((96, 64, 32), 1.0) + (255,))
    for y in (3, 4, 11, 12):                              # iron hoops
        for x in range(16):
            img.putpixel((x, y), shade((96, 100, 108), 1.0 if y in (3, 11) else 0.8) + (255,))
    return img


def barrel_top():
    img = fill((170, 124, 70), 442, 0.05)
    for i in range(16):
        for t in (0, 15):
            put(img, [(i, t), (t, i)], (96, 100, 108))
    for x in (4, 8, 12):
        for y in range(1, 15):
            img.putpixel((x, y), shade((110, 76, 38), 1.0) + (255,))
    put(img, [(7, 7), (8, 7), (7, 8), (8, 8)], (70, 46, 24))
    return img


def wood_chips_item():
    img = canvas()
    rnd = random.Random(451)
    for _ in range(26):
        x, y = rnd.randint(2, 12), rnd.randint(5, 13)
        c = shade((190, 142, 82), rnd.uniform(0.75, 1.15))
        put(img, [(x, y), (x + 1, y), (x, y + 1)], tuple(round(v) for v in c))
    return img


def briquette_item():
    img = canvas()
    for y in range(6, 12):
        for x in range(3, 13):
            f = 1.1 if y == 6 else 0.8 if y == 11 else 1.0
            f += 0.06 if x == 3 else -0.06 if x == 12 else 0.0
            img.putpixel((x, y), shade((112, 78, 44), f) + (255,))
    rnd = random.Random(452)
    for _ in range(10):
        put(img, [(rnd.randint(4, 11), rnd.randint(7, 10))], (170, 128, 78))
    return img


def veneer_item(glue=False):
    img = canvas()
    for i in range(10):
        for x in range(3 + i // 2, 13):
            y = 4 + i
            if y < 14:
                base = (226, 198, 148) if not glue else (214, 168, 84)
                img.putpixel((x, y), shade(base, 1.06 if i % 2 == 0 else 0.94) + (255,))
    if glue:
        put(img, [(5, 6), (7, 8), (9, 10), (6, 7), (8, 9)], (244, 214, 130))
    return img


def plywood_sheet_item():
    img = canvas()
    for y in range(5, 12):                                # a thick sheet seen from the edge: alternating layers
        for x in range(2, 14):
            img.putpixel((x, y), shade((218, 188, 136) if (y % 2) else (176, 142, 92), 1.0) + (255,))
    for x in range(2, 14):
        img.putpixel((x, 4), shade((226, 198, 150), 1.05) + (255,))
    return img


def stave_item():
    img = canvas()
    for i in range(11):
        x = 4 + i // 3
        for dx in range(3):
            put(img, [(x + dx + (1 if 3 < i < 8 else 0), 2 + i)], tuple(round(v) for v in shade((160, 112, 62), 1.1 if dx == 0 else 0.84 if dx == 2 else 1.0)))
    put(img, [(6, 4), (7, 11)], (96, 64, 32))
    return img


def hoop_item():
    img = canvas()
    cx = cy = 7.5
    for y in range(16):
        for x in range(16):
            d = ((x - cx) ** 2 + (y - cy) ** 2) ** 0.5
            if 4.6 <= d <= 6.6:
                img.putpixel((x, y), shade((112, 116, 124), 1.15 if (x + y) < 15 else 0.82) + (255,))
    return img


def textures():
    save("item/frontier2/wood_chips", wood_chips_item())
    save("item/frontier2/chip_briquette", briquette_item())
    save("item/frontier2/veneer", veneer_item())
    save("item/frontier2/glued_veneer", veneer_item(glue=True))
    save("item/frontier2/plywood_sheet", plywood_sheet_item())
    save("item/frontier2/barrel_stave", stave_item())
    save("item/frontier2/iron_hoop", hoop_item())
    save("block/frontier2/thatch", thatch_tex())
    save("block/frontier2/plywood", plywood_tex())
    save("block/frontier2/ashlar", ashlar_tex(False))
    save("block/frontier2/ashlar_bricks", ashlar_tex(True))
    for f in FRAMES:
        save("block/frontier2/" + f, frame_tex(f))
    save("block/frontier2/wooden_barrel_side", barrel_side())
    save("block/frontier2/wooden_barrel_top", barrel_top())
    save("block/frontier2/wooden_barrel_bottom", barrel_top())


# ---- Models, blockstates, loot ----------------------------------------------------------------------------------------------

def item_models():
    for i in ITEMS:
        asset("models/item/%s.json" % i, {"parent": "minecraft:item/generated", "textures": {"layer0": mod("item/frontier2/" + i)}})


def decor_assets():
    for fam in FAMILIES:
        tex = mod("block/frontier2/" + fam)
        dec.model("block/" + fam, {"parent": "minecraft:block/cube_all", "textures": {"all": tex}})
        dec.blockstate(fam, {"variants": {"": {"model": dec.mdl(fam)}}})
        dec.item_model(fam, dec.mdl(fam))
        dec.loot(fam)
        t = {"bottom": tex, "top": tex, "side": tex}
        sid, lid = STAIR_ID[fam], SLAB_ID[fam]
        dec.model("block/" + sid, {"parent": "minecraft:block/stairs", "textures": t})
        dec.model("block/" + sid + "_inner", {"parent": "minecraft:block/inner_stairs", "textures": t})
        dec.model("block/" + sid + "_outer", {"parent": "minecraft:block/outer_stairs", "textures": t})
        dec.stairs_blockstate(sid)
        dec.item_model(sid, dec.mdl(sid))
        dec.loot(sid)
        dec.model("block/" + lid, {"parent": "minecraft:block/slab", "textures": t})
        dec.model("block/" + lid + "_top", {"parent": "minecraft:block/slab_top", "textures": t})
        dec.blockstate(lid, {"variants": {"type=bottom": {"model": dec.mdl(lid)}, "type=double": {"model": dec.mdl(fam)},
                                           "type=top": {"model": dec.mdl(lid + "_top")}}})
        dec.item_model(lid, dec.mdl(lid))
        dec.loot(lid, double_slab=True)
    for f in FRAMES:
        dec.model("block/" + f, {"parent": "minecraft:block/cube_all", "textures": {"all": mod("block/frontier2/" + f)}})
        dec.blockstate(f, {"variants": {"": {"model": dec.mdl(f)}}})
        dec.item_model(f, dec.mdl(f))
        dec.loot(f)
    # the Wooden Barrel: the Steel Drum's rounded 14x16x14 shape; its loot table keeps the fluid on the item
    side, top, bottom = (mod("block/frontier2/wooden_barrel_" + n) for n in ("side", "top", "bottom"))
    faces = lambda *skip: {f: {"texture": "#top" if f == "up" else "#bottom" if f == "down" else "#side"}  # noqa: E731
                           for f in ("north", "east", "south", "west", "up", "down") if f not in skip}
    dec.model("block/wooden_barrel", {
        "parent": "minecraft:block/block",
        "textures": {"side": side, "top": top, "bottom": bottom, "particle": side},
        "elements": [{"from": [1, 0, 2], "to": [15, 16, 14], "faces": faces()},
                     {"from": [2, 0, 1], "to": [14, 16, 2], "faces": faces("south")},
                     {"from": [2, 0, 14], "to": [14, 16, 15], "faces": faces("north")}]})
    dec.blockstate("wooden_barrel", {"variants": {"": {"model": dec.mdl("wooden_barrel")}}})
    dec.item_model("wooden_barrel", dec.mdl("wooden_barrel"))
    write_json(MODID_DATA / "loot_table/blocks/wooden_barrel.json", {
        "type": "minecraft:block",
        "pools": [{"rolls": 1, "entries": [{"type": "minecraft:item", "name": mod("wooden_barrel"), "functions": [
            {"function": "minecraft:copy_components", "source": "block_entity", "include": [mod("fluid_content")]}]}],
                   "conditions": [{"condition": "minecraft:survives_explosion"}]}]})
    for m in MACHINES:
        tan.loot_table(m)


# ---- Machines --------------------------------------------------------------------------------------------------------------

def tex(wood, log, extra=None):
    t = {"casing": "create:block/andesite_casing", "wood": "minecraft:block/" + wood, "log": "minecraft:block/" + log,
         "iron": "minecraft:block/iron_block", "axis": "create:block/axis", "axis_top": "create:block/axis_top",
         "particle": "minecraft:block/" + wood}
    t.update(extra or {})
    return t


def chipper_frame():
    return [
        box([0, 0, 0], [16, 3, 16], "#casing", name="plinth"),
        box([0, 3, 0], [16, 13, 2], "#wood", name="wall_n"),
        box([0, 3, 14], [16, 13, 16], "#wood", name="wall_s"),
        box([0, 3, 2], [2, 13, 14], "#wood", name="wall_w"),
        box([14, 3, 2], [16, 13, 14], "#wood", name="wall_e"),
        box([2, 3, 2], [14, 4, 14], "#log", name="floor"),
        box([0, 13, 0], [16, 14, 2], "#log", name="rim_n"),
        box([0, 13, 14], [16, 14, 16], "#log", name="rim_s"),
        box([5, 4, 13.5], [11, 8, 14], "#iron", name="chute"),
    ]


def chipper_drum():
    return [
        tan.shaft([6, 4, 6], [10, 12, 10]),
        box([3, 7, 7.5], [13, 8.5, 8.5], "#iron", name="blade_x"),
        box([7.5, 9, 3], [8.5, 10.5, 13], "#iron", name="blade_z"),
        box([5, 5.5, 5], [11, 6.5, 11], "#iron", name="hub"),
    ]


def planer_frame():
    return [
        box([0, 0, 0], [16, 3, 16], "#casing", name="plinth"),
        box([0, 3, 0], [16, 8, 16], "#wood", name="bed"),
        box([0, 8, 0], [16, 9, 2], "#log", name="rail_n"),
        box([0, 8, 14], [16, 9, 16], "#log", name="rail_s"),
        box([0, 8, 2], [2, 16, 4], "#casing", name="post_a"),
        box([14, 8, 2], [16, 16, 4], "#casing", name="post_b"),
        box([0, 8, 12], [2, 16, 14], "#casing", name="post_c"),
        box([14, 8, 12], [16, 16, 14], "#casing", name="post_d"),
        box([0, 14, 4], [2, 16, 12], "#casing", name="beam_w"),
        box([14, 14, 4], [16, 16, 12], "#casing", name="beam_e"),
    ]


def planer_cutter():
    return [
        tan.shaft([6, 9, 6], [10, 16, 10]),
        box([3, 10, 3], [13, 11, 13], "#iron", name="head"),
        box([2, 9.2, 7.5], [14, 10, 8.5], "#iron", name="knife_x"),
        box([7.5, 9.2, 2], [8.5, 10, 14], "#iron", name="knife_z"),
    ]


def cooper_frame():
    e = [box([0, 0, 0], [16, 3, 16], "#casing", name="plinth")]
    for i, (x, z) in enumerate([(1, 2), (13, 2), (1, 12), (13, 12)]):
        e.append(box([x, 3, z], [x + 2, 9, z + 2], "#wood", name="leg%d" % i))
    e += [
        box([0, 9, 1], [16, 11, 15], "#wood", name="top"),
        # a half-raised barrel: a ring of staves held by two hoops
        box([4, 11, 3], [12, 16, 4], "#log", name="stave_n"),
        box([4, 11, 12], [12, 16, 13], "#log", name="stave_s"),
        box([3, 11, 4], [4, 16, 12], "#log", name="stave_w"),
        box([12, 11, 4], [13, 16, 12], "#log", name="stave_e"),
        box([3.5, 12, 2.5], [12.5, 13, 3], "#iron", name="hoop_n"),
        box([3.5, 12, 13], [12.5, 13, 13.5], "#iron", name="hoop_s"),
    ]
    return e


def cooper_wheel():
    return [
        tan.shaft([6, 3, 6], [10, 9, 10]),
        box([3, 4, 7.5], [13, 5, 8.5], "#iron", name="spoke_x"),
        box([7.5, 4, 3], [8.5, 5, 13], "#iron", name="spoke_z"),
        box([5, 4.2, 5], [11, 4.8, 11], "#log", name="hub"),
    ]


def dresser_frame():
    return [
        box([0, 0, 0], [16, 3, 16], "#casing", name="plinth"),
        box([2, 3, 2], [14, 10, 14], "#stone", name="block"),
        box([0, 3, 0], [2, 16, 2], "#casing", name="post_a"),
        box([14, 3, 0], [16, 16, 2], "#casing", name="post_b"),
        box([0, 3, 14], [2, 16, 16], "#casing", name="post_c"),
        box([14, 3, 14], [16, 16, 16], "#casing", name="post_d"),
        box([0, 14, 0], [16, 16, 2], "#log", name="beam_n"),
        box([0, 14, 14], [16, 16, 16], "#log", name="beam_s"),
    ]


def dresser_chisel():
    return [
        tan.shaft([6, 10, 6], [10, 15, 10]),
        box([4, 10, 4], [12, 11, 12], "#iron", name="disc"),
        box([7, 9, 7], [9, 10, 9], "#iron", name="point_a"),
        box([5, 9.5, 7.5], [11, 10, 8.5], "#iron", name="point_b"),
    ]


def machines():
    tan.machine("wood_chipper", tex("spruce_planks", "stripped_spruce_log"), chipper_frame(), ("casing", "wood", "log", "iron"),
                "drum", chipper_drum(), ("axis", "axis_top", "iron"))
    tan.machine("planer", tex("oak_planks", "stripped_oak_log"), planer_frame(), ("casing", "wood", "log"),
                "cutter", planer_cutter(), ("axis", "axis_top", "iron"))
    tan.machine("coopers_bench", tex("oak_planks", "stripped_oak_log"), cooper_frame(), ("casing", "wood", "log", "iron"),
                "wheel", cooper_wheel(), ("axis", "axis_top", "iron", "log"))
    tan.machine("stone_dresser", tex("dark_oak_planks", "stripped_dark_oak_log", {"stone": "minecraft:block/smooth_stone"}),
                dresser_frame(), ("casing", "log", "stone"), "chisel", dresser_chisel(), ("axis", "axis_top", "iron"))
    append_tag(DATA / "minecraft/tags/block/mineable/pickaxe.json",
               [mod(m) for m in MACHINES] + [mod(x) for f in ("ashlar", "ashlar_bricks") for x in (f, STAIR_ID[f], SLAB_ID[f])])
    append_tag(DATA / "minecraft/tags/block/mineable/axe.json",
               [mod(x) for x in ["wooden_barrel", "plywood", STAIR_ID["plywood"], SLAB_ID["plywood"]] + FRAMES])
    append_tag(DATA / "minecraft/tags/block/mineable/hoe.json", [mod(x) for x in ("thatch", STAIR_ID["thatch"], SLAB_ID["thatch"])])
    stairs = [mod(STAIR_ID[f]) for f in FAMILIES]
    slabs = [mod(SLAB_ID[f]) for f in FAMILIES]
    for kind, ids in (("stairs", stairs), ("slabs", slabs)):
        append_tag(DATA / ("minecraft/tags/block/%s.json" % kind), ids)
        append_tag(DATA / ("minecraft/tags/item/%s.json" % kind), ids)


# ---- Recipes ---------------------------------------------------------------------------------------------------------------

def entries(inputs):
    out = []
    for i, n in inputs:
        out += [item(i) for _ in range(n)]
    return out


def shaped(path, pattern, key, out, count=1):
    recipe("crafting/frontier2/" + path, {"type": "minecraft:crafting_shaped", "category": "building", "pattern": pattern,
                                          "key": {k: item(v) for k, v in key.items() if any(k in row for row in pattern)},
                                          "result": result(out, count)})


def shapeless(path, ingredients, out, count=1):
    recipe("crafting/frontier2/" + path, {"type": "minecraft:crafting_shapeless", "category": "building",
                                          "ingredients": [item(i) for i in ingredients], "result": result(out, count)})


def stonecut(src, out, count):
    recipe("stonecutting/frontier2/%s_from_%s" % (out, src), {"type": "minecraft:stonecutting", "ingredient": item(src),
                                                              "result": result(out, count)})


def recipes():
    common = {"M": "andesite_mechanism", "S": "create:shaft", "C": "create:andesite_casing", "P": "#c:plates/iron"}
    shaped("wood_chipper", ["AMA", "SCS", "P P"], {**common, "A": "minecraft:iron_axe"}, "wood_chipper")
    shaped("planer", ["IMI", "SCS", "P P"], {**common, "I": "minecraft:iron_ingot"}, "planer")
    shaped("coopers_bench", ["BMB", "SCS", "P P"], {**common, "B": "minecraft:barrel"}, "coopers_bench")
    shaped("stone_dresser", ["HMH", "SCS", "P P"], {**common, "H": "minecraft:iron_pickaxe"}, "stone_dresser")

    for rid, (inputs, chips, ticks) in CHIP.items():
        processing(mod("chipping"), "chipping/frontier2/" + rid, entries(inputs), [result("wood_chips", chips)], ticks)
    processing("create:mixing", "mixing/frontier2/wood_pulp_from_chips",
               entries([("wood_chips", PULP_CHIPS)]) + [fluid("minecraft:water", PULP_WATER)], [result("wood_pulp", PULP_OUT)])
    processing("create:compacting", "compacting/frontier2/chip_briquette", entries([("wood_chips", BRIQUETTE_CHIPS)]),
               [result("chip_briquette")])
    processing(mod("coking"), "coking/frontier2/chip_briquette", [item("chip_briquette")],
               [result("minecraft:charcoal"), {"id": mod("creosote"), "amount": BRIQUETTE_CREOSOTE}], BRIQUETTE_COKE_TIME)

    processing(mod("planing"), "planing/frontier2/veneer", entries([("#minecraft:planks", 1)]),
               [result("veneer", VENEER_PER_PLANK), result("wood_chips", PLANER_CHIPS)], PLANER_TICKS)
    recipe("filling/frontier2/glued_veneer", {"type": "create:filling", "ingredients": [item("veneer"), fluid("hide_glue", GLUE_PER_VENEER)],
                                              "results": [result("glued_veneer")]})
    shaped("plywood_sheet", ["GG", "GG"], {"G": "glued_veneer"}, "plywood_sheet", SHEETS_PER_CRAFT)
    shaped("plywood", ["SS", "SS"], {"S": "plywood_sheet"}, "plywood", 2)

    for rid, (inputs, out, count, ticks) in COOPER.items():
        processing(mod("coopering"), "coopering/frontier2/" + rid, entries(inputs), [result(out, count)], ticks)
    for rid, (inputs, out, ticks) in DRESS.items():
        processing(mod("dressing"), "dressing/frontier2/" + rid, entries(inputs), [result(out)], ticks)

    shaped("thatch", ["FF", "FF"], {"F": "plant_fibre"}, "thatch", 2)
    plaster = "white_painted_plaster"
    shapeless("timber_frame", [plaster, plaster, "veneer", "veneer"], "timber_frame", 4)
    shapeless("timber_frame_cross", ["timber_frame", "veneer", "veneer"], "timber_frame_cross")
    shapeless("timber_frame_post", ["timber_frame", "veneer"], "timber_frame_post")
    for fam in FAMILIES:
        shaped(STAIR_ID[fam], ["S  ", "SS ", "SSS"], {"S": fam}, STAIR_ID[fam], 4)
        shaped(SLAB_ID[fam], ["SSS"], {"S": fam}, SLAB_ID[fam], 6)
    for fam in ("ashlar", "ashlar_bricks"):
        stonecut(fam, STAIR_ID[fam], 1)
        stonecut(fam, SLAB_ID[fam], 2)


# ---- Tags and data maps ---------------------------------------------------------------------------------------------------

def tags():
    ids = ITEMS + MACHINES + ["wooden_barrel"] + DECOR
    append_tag(MODID_DATA / "tags/item/frontier2_items.json", [mod(i) for i in ids])
    # Wood Chips compost (the Composter Drum reads this data map)
    path = DATA / "neoforge/data_maps/item/compostables.json"
    import json
    data = json.loads(path.read_text(encoding="utf-8"))
    data["values"].setdefault(mod("wood_chips"), {"chance": COMPOST_CHANCE})
    write_json(path, data)


# ---- Advancements ----------------------------------------------------------------------------------------------------------

TREE = [
    ("wood_chipper", "root", "place", "wood_chipper", "task", "Chip Off the Old Block", "Place a Wood Chipper"),
    ("chip_briquette", "wood_chipper", "own", ["chip_briquette"], "task", "Pressed for Time", "Compact Wood Chips into a Chip Briquette"),
    ("planer", "wood_chipper", "place", "planer", "task", "Smooth Operator", "Place a Planer"),
    ("plywood", "planer", "own", ["plywood_sheet", "plywood"], "task", "Many Layers", "Glue Veneer into Plywood"),
    ("coopers_bench", "planer", "place", "coopers_bench", "task", "Hoop Dreams", "Place a Cooper's Bench"),
    ("wooden_barrel", "coopers_bench", "own", ["wooden_barrel"], "goal", "Roll Out the Barrel", "Raise a Wooden Barrel at the Cooper's Bench"),
    ("thatch", "wood_chipper", "own", ["thatch"], "task", "Straw Roof", "Craft Thatch from Plant Fibre"),
    ("timber_frame", "plywood", "own", FRAMES, "task", "Half-Timbered", "Craft a Timber-Frame block"),
    ("stone_dresser", "planer", "place", "stone_dresser", "task", "Mason's Mark", "Place a Stone Dresser"),
    ("ashlar", "stone_dresser", "own", ["ashlar", "ashlar_bricks"], "goal", "Fine Ashlar", "Dress stone into Ashlar"),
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
    names = {"wood_chips": "Wood Chips", "chip_briquette": "Chip Briquette", "veneer": "Veneer", "glued_veneer": "Glued Veneer",
             "plywood_sheet": "Plywood Sheet", "barrel_stave": "Barrel Stave", "iron_hoop": "Iron Hoop"}
    for k, v in names.items():
        L[I + k] = v
    block_names = {"wood_chipper": "Wood Chipper", "planer": "Planer", "coopers_bench": "Cooper's Bench", "stone_dresser": "Stone Dresser",
                   "wooden_barrel": "Wooden Barrel", "thatch": "Thatch", "thatch_stairs": "Thatch Stairs", "thatch_slab": "Thatch Slab",
                   "plywood": "Plywood", "plywood_stairs": "Plywood Stairs", "plywood_slab": "Plywood Slab", "ashlar": "Ashlar",
                   "ashlar_stairs": "Ashlar Stairs", "ashlar_slab": "Ashlar Slab", "ashlar_bricks": "Ashlar Bricks",
                   "ashlar_brick_stairs": "Ashlar Brick Stairs", "ashlar_brick_slab": "Ashlar Brick Slab",
                   "timber_frame": "Timber-Frame", "timber_frame_cross": "Timber-Frame Cross", "timber_frame_post": "Timber-Frame Post"}
    for k, v in block_names.items():
        L[B + k] = v

    bench = ["When powered from below", "When its output is full"]
    stall = "It _stalls_ until there is room."
    tip(B + "wood_chipper", "Chops wood into _Wood Chips_: %d from a log, %d from a plank, 1 from leaves or 4 sticks." %
        (CHIP["logs"][1], CHIP["planks"][1]), bench,
        ["Chips what funnels, chutes, belts or arms put in, faster the faster it turns. It has 2 input slots and 9 output slots.", stall])
    tip(B + "planer", "Shaves planks into _%d Veneer_ and %d Wood Chip." % (VENEER_PER_PLANK, PLANER_CHIPS), bench,
        ["Planes what is put in, faster the faster it turns. It has 2 input slots and 9 output slots.", stall])
    tip(B + "coopers_bench", "Cuts _Barrel Staves_ from planks, forms _Iron Hoops_ from Iron Nuggets and raises them into Wooden Barrels.",
        bench, ["Works what is put in, faster the faster it turns. It has 4 input slots and 9 output slots.", stall])
    tip(B + "stone_dresser", "Dresses Stone and Cobblestone into smooth _Ashlar_, and Ashlar into Ashlar Bricks.", bench,
        ["Chisels what is put in, faster the faster it turns. It has 2 input slots and 9 output slots.", stall])
    tip(B + "wooden_barrel", "A barrel of oak and iron that holds _%s mB_ of a liquid, reachable from every side. It refuses gases and fluids hotter "
        "than %d K (lava, molten metal)." % (format(BARREL_CAPACITY, ","), BARREL_MAX_TEMP),
        ["Broken", "Comparator or Display Link"],
        ["The fluid stays _on the item_ and comes back when the barrel is placed again.",
         "Gives a _redstone signal_ from its fill level (0 to 15). A Display Link shows the fluid and amount, or the fill percentage."])
    L["tooltip.createevenmorerecipes.wooden_barrel.contents"] = "%s: %s / %s mB"
    L["tooltip.createevenmorerecipes.wooden_barrel.empty"] = "Empty (%s mB)"
    D = "createevenmorerecipes.display_source.wooden_barrel"
    L[D] = "Wooden Barrel"
    L[D + ".mode"] = "Show"
    L[D + ".mode.amount"] = "Fluid and amount"
    L[D + ".mode.percent"] = "Fill percentage"
    L[D + ".amount"] = "%s: %s / %s mB"
    L[D + ".percent"] = "%s%%"
    L[D + ".empty"] = "Empty"

    tip(I + "wood_chips", "Chipped wood: _compost_ in the Composter Drum, _%d_ mixed with water make Wood Pulp, or press them into Briquettes." % PULP_CHIPS)
    tip(I + "chip_briquette", "Pressed Wood Chips: coke them in the Coke Oven for _Charcoal_ and Creosote.")
    tip(I + "veneer", "A paper-thin sheet of wood from the Planer. Glue it with Hide Glue, or use it for Timber-Frame blocks.")
    tip(I + "glued_veneer", "Veneer wet with Hide Glue: %d make 3 Plywood Sheets." % 4)
    tip(I + "plywood_sheet", "Crossed layers of glued veneer: strong and flat. 4 make 2 Plywood blocks.")
    tip(I + "barrel_stave", "A curved plank of a barrel. 6 and 2 Iron Hoops raise a Wooden Barrel at the Cooper's Bench.")
    tip(I + "iron_hoop", "A ring of iron that binds a barrel. Formed from %d Iron Nuggets at the Cooper's Bench." % HOOP_NUGGETS)
    for b, summary in (("thatch", "A roof of bound straw. It burns readily."), ("plywood", "Smooth layered wood."),
                       ("ashlar", "Smooth dressed stone."), ("ashlar_bricks", "Dressed stone in small courses."),
                       ("timber_frame", "Lime plaster in an oak frame."), ("timber_frame_cross", "Plaster between oak beams with a cross brace."),
                       ("timber_frame_post", "Plaster with a standing oak post.")):
        tip(B + b, summary)
    for fam in FAMILIES:
        tip(B + STAIR_ID[fam], "Stairs of %s." % block_names[fam].lower())
        tip(B + SLAB_ID[fam], "A slab of %s." % block_names[fam].lower())

    L["createevenmorerecipes.recipe.chipping"] = "Chipping"
    L["createevenmorerecipes.recipe.planing"] = "Planing"
    L["createevenmorerecipes.recipe.coopering"] = "Coopering"
    L["createevenmorerecipes.recipe.dressing"] = "Dressing"
    K = "createevenmorerecipes.info.frontier2."
    L[K + "wood_chipper"] = ("The Wood Chipper chops wood into Wood Chips: %d from a log (80 ticks), %d from a plank, 1 from leaves, 1 from 4 sticks. "
                             "Chips are compost, %d Chips and %d mB of Water mix into %d Wood Pulp, and %d Chips press into a Chip Briquette."
                             % (CHIP["logs"][1], CHIP["planks"][1], PULP_CHIPS, PULP_WATER, PULP_OUT, BRIQUETTE_CHIPS))
    L[K + "wood_chips"] = ("Compost in the Composter Drum (like Sawdust, compost chance %s), mix %d with %d mB of Water for %d Wood Pulp, or compact %d "
                           "into a Chip Briquette." % (COMPOST_CHANCE, PULP_CHIPS, PULP_WATER, PULP_OUT, BRIQUETTE_CHIPS))
    L[K + "chip_briquette"] = ("%d Wood Chips compacted in a Basin under the Press. The Coke Oven turns one into 1 Charcoal and %d mB of Creosote "
                               "(%d ticks)." % (BRIQUETTE_CHIPS, BRIQUETTE_CREOSOTE, BRIQUETTE_COKE_TIME))
    L[K + "planer"] = ("The Planer shaves one plank into %d Veneer and %d Wood Chip (%d ticks). Fill Veneer with %d mB of Hide Glue (Spout) for Glued "
                       "Veneer; 4 Glued Veneer craft %d Plywood Sheets, 4 Sheets craft 2 Plywood." %
                       (VENEER_PER_PLANK, PLANER_CHIPS, PLANER_TICKS, GLUE_PER_VENEER, SHEETS_PER_CRAFT))
    L[K + "veneer"] = "Planed from planks. Spout %d mB of Hide Glue onto it for Glued Veneer, or craft Timber-Frame blocks with it." % GLUE_PER_VENEER
    L[K + "plywood"] = "Plywood blocks, stairs and slabs from Plywood Sheets (4 sheets, 2 blocks). The sheets come from Glued Veneer."
    L[K + "coopers_bench"] = ("The Cooper's Bench cuts %d Barrel Staves from a plank, forms an Iron Hoop from %d Iron Nuggets, and raises %d Staves and %d "
                              "Hoops into a Wooden Barrel (140 ticks)." % (STAVES_PER_PLANK, HOOP_NUGGETS, BARREL_STAVES, BARREL_HOOPS))
    L[K + "wooden_barrel"] = ("Holds %s mB of one liquid, from every side, and keeps it on the item when broken. It refuses gases and fluids hotter than "
                              "%d K." % (format(BARREL_CAPACITY, ","), BARREL_MAX_TEMP))
    L[K + "barrel_parts"] = "Barrel Staves come from planks, Iron Hoops from Iron Nuggets, both at the Cooper's Bench."
    L[K + "stone_dresser"] = ("The Stone Dresser dresses Stone (60 ticks) or Cobblestone (100) into Ashlar and Ashlar into Ashlar Bricks (60). "
                              "Stairs and slabs by crafting or stonecutter.")
    L[K + "ashlar"] = "Dressed stone from the Stone Dresser; Ashlar Bricks, stairs and slabs of both."
    L[K + "thatch"] = "Crafted from 4 Plant Fibre (2 Thatch). It burns, so keep torches away."
    L[K + "timber_frame"] = "2 White Painted Plaster and 2 Veneer make 4 Timber-Frame; a Veneer or two more make the Post and Cross."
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
    print("frontier2 chat 4: woodworks assets, recipes, tags, lang and advancements written")


if __name__ == "__main__":
    main()

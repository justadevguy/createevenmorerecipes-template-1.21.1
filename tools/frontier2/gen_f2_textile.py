#!/usr/bin/env python3
"""Frontier + Workshop expansion, chat 2 (textiles and cobbler): cloth (Linen, Hemp, Wool, Sailcloth), the Rope Walk with Rope Coil
and Tarred Rope, the Rope Ladder, the textile decor (16 Curtains, 16 Rugs, Hammock, Bunting), the Cobbler's Bench with Leather
Strap and Leather Belt, Hardened Leather and its armor set. Writes textures (Pillow, seeded; vanilla leather art recoloured from the
client jar), models, blockstates, loot tables, every recipe, tags, lang and the advancements of the chat. Never hand-edit what it
writes. A rerun leaves git status clean.

Usage (from the repo root): python3 tools/frontier2/gen_f2_textile.py   (after gen_f2_core.py and gen_f2_fibre.py: it appends to
`frontier2_items`, which gen_f2_fibre.py writes)
Numbers below are quoted in lang, JEI and the guide: change them in both.
"""

import json
import random
import sys
from pathlib import Path

HERE = Path(__file__).resolve().parent
sys.path.insert(0, str(HERE))
sys.path.insert(0, str(HERE.parent / "frontier"))
sys.path.insert(0, str(HERE.parent / "workshop"))
from f2_common import (ASSETS, DATA, MOD, MODID_DATA, append_tag, asset, build_advancements, fluid, fresult, item,  # noqa: E402
                       item_tag, mod, processing, recipe, result, write_json, write_lang)
import gen_tanning as tan  # noqa: E402
from workshop_common import box, minecraft_texture, recolour, write_model  # noqa: E402

from PIL import Image  # noqa: E402

# Recipes that share a grid get their signature item back when this script exits (tools/recipe_variants.py).
sys.path.insert(0, str(Path(__file__).resolve().parents[1]))
import recipe_variants  # noqa: E402,F401

# ---- The numbers (quoted in lang, JEI and the guide) -------------------------------------------------------------------
THREAD_PER_CLOTH = 2         # Linen Thread or Hemp Twine per Linen / Hemp Cloth (Loom, 40 ticks)
YARN_PER_CLOTH = 3           # Wool Yarn per Wool Cloth (Loom, 50 ticks)
SAIL_CLOTH, SAIL_OIL = 2, 100   # Hemp Cloth and mB Linseed Oil per Sailcloth (Loom, 80 ticks)
WALK_TWINE, WALK_ROPE = 3, 4    # Rope Walk: Hemp Twine in, Rope out (80 ticks); the Loom gives 4 Rope for 4 Twine
COIL_ROPE = 8                # Rope per Rope Coil (Rope Walk, 100 ticks; crafting gives them back)
TAR_ROPE, TAR_PITCH = 4, 100    # Rope and mB Pine Pitch per 4 Tarred Rope (Rope Walk, 160 ticks)
LADDER_ROPE, LADDER_OUT = 7, 3  # Rope per 3 Rope Ladders (crafting)
STRAPS_PER_LEATHER = 4       # Cobbler: 1 Leather -> 4 Leather Straps (60 ticks)
BELT_STRAPS = 2              # Cobbler: 2 Leather Straps + 1 Iron Nugget -> Leather Belt (80 ticks)
HARDEN_LIQUOR = 100          # Tanning Vat: Leather + 100 mB Tannin Liquor -> Hardened Leather (160 ticks)
BANDAGES_PER_CLOTH = 2       # Compounding: Linen Cloth + 50 mB Antiseptic -> 2 Bandages
# piece -> (Hardened Leather, Leather Straps, lining item, lining count, ticks)
ARMOR = {
    "helmet": (5, 1, "linen_cloth", 1, 200),
    "chestplate": (8, 2, "wool_cloth", 2, 240),
    "leggings": (7, 2, "linen_cloth", 1, 220),
    "boots": (4, 1, "wool_cloth", 1, 160),
}
ARMOR_STATS = "helmet 2, chestplate 5, leggings 4, boots 2 armor points; durability factor 14 (iron 15, leather 5)"

DYES = ["white", "orange", "magenta", "light_blue", "yellow", "lime", "pink", "gray", "light_gray", "cyan", "purple", "blue", "brown",
        "green", "red", "black"]
RGB = {  # vanilla dye colours
    "white": (249, 255, 254), "orange": (249, 128, 29), "magenta": (199, 78, 189), "light_blue": (58, 179, 218),
    "yellow": (254, 216, 61), "lime": (128, 199, 31), "pink": (243, 139, 170), "gray": (71, 79, 82), "light_gray": (157, 157, 151),
    "cyan": (22, 156, 156), "purple": (137, 50, 184), "blue": (60, 68, 170), "brown": (131, 84, 50), "green": (94, 124, 22),
    "red": (176, 46, 38), "black": (29, 29, 33),
}

ITEMS = ["linen_cloth", "hemp_cloth", "wool_cloth", "sailcloth", "tarred_rope", "leather_strap", "leather_belt", "hardened_leather"]
ARMOR_ITEMS = ["hardened_leather_" + p for p in ARMOR]
MACHINES = ["rope_walk", "cobbler_bench"]
BLOCKS = ["rope_coil", "rope_ladder", "hammock", "bunting"] + [d + "_curtain" for d in DYES] + [d + "_rug" for d in DYES]

TEX = ASSETS / "textures"
HL_RAMP = [(0.0, (30, 19, 14)), (0.5, (84, 55, 35)), (1.0, (140, 98, 64))]  # Hardened Leather: dark, oiled brown


# ---- Pixel art ----------------------------------------------------------------------------------------------------------

def shade(c, f):
    return tuple(max(0, min(255, int(v * f))) for v in c)


def canvas():
    return Image.new("RGBA", (16, 16), (0, 0, 0, 0))


def save(path, img):
    out = TEX / (path + ".png")
    out.parent.mkdir(parents=True, exist_ok=True)
    img.save(out)


def cloth_item(base, seed, stripe=None, tar=False):
    """A folded cloth swatch: woven checker, a lifted corner, an optional stripe."""
    rnd = random.Random(seed)
    img = canvas()
    for y in range(4, 13):
        for x in range(2, 14):
            f = 1.0 + (0.07 if (x + y) % 2 else -0.05) + rnd.uniform(-0.03, 0.03)
            if y >= 11:
                f *= 0.86
            c = stripe if (stripe and y in (7, 8)) else base
            img.putpixel((x, y), shade(c, f) + (255,))
    for i in range(3):  # the folded corner, lighter
        for j in range(3 - i):
            img.putpixel((13 - j, 4 + i), shade(base, 1.18) + (255,))
    if tar:
        for y in range(4, 13):
            img.putpixel((2, y), (58, 44, 34, 255))
            img.putpixel((3, y), (74, 56, 42, 255))
    return img


def coil_item(base, dark, seed):
    rnd = random.Random(seed)
    img = canvas()
    for y in range(16):
        for x in range(16):
            d = ((x - 7.5) ** 2 + (y - 7.5) ** 2) ** 0.5
            if 2.8 <= d <= 6.2:
                img.putpixel((x, y), shade(base, 0.9 + (0.16 if (x + y) % 2 else 0) + rnd.uniform(-0.04, 0.04)) + (255,))
            elif d < 2.8 and d > 1.6:
                img.putpixel((x, y), dark + (255,))
    for x, y in ((12, 3), (13, 3), (13, 4), (14, 5)):  # the loose end
        img.putpixel((x, y), shade(base, 0.8) + (255,))
    return img


def strap_item():
    img = canvas()
    for i in range(14):
        x, y = 1 + i, 14 - i
        for dx, dy in ((0, 0), (1, 0), (0, -1)):
            if 0 <= x + dx < 16 and 0 <= y + dy < 16:
                img.putpixel((x + dx, y + dy), shade((150, 98, 56), 1.0 + (0.1 if dx == 0 and dy == 0 else -0.08)) + (255,))
        if i % 2 == 0 and 0 <= x < 16 and 0 <= y < 16:
            img.putpixel((x, y), (214, 180, 140, 255))
    return img


def belt_item():
    img = canvas()
    for x in range(1, 12):
        for y in (6, 7, 8, 9):
            img.putpixel((x, y), shade((124, 80, 46), 1.0 + (0.1 if y == 6 else -0.1 if y == 9 else 0)) + (255,))
    for x in (3, 5, 7, 9):
        img.putpixel((x, 7), (44, 28, 18, 255))
    for x, y in [(11, y) for y in range(5, 11)] + [(14, y) for y in range(5, 11)] + [(x, 5) for x in range(11, 15)] + \
            [(x, 10) for x in range(11, 15)]:
        img.putpixel((x, y), (196, 196, 204, 255))
    for x in (12, 13):
        img.putpixel((x, 7), (150, 150, 158, 255))
    return img


def curtain_tex(color, seed):
    rnd = random.Random(seed)
    img = Image.new("RGBA", (16, 16), (0, 0, 0, 0))
    folds = [1.06, 0.98, 0.86, 0.96]
    for y in range(16):
        for x in range(16):
            if y < 2:
                img.putpixel((x, y), shade((88, 62, 38), 1.0 + (0.12 if y == 0 else -0.1)) + (255,))
                continue
            f = folds[x % 4] + rnd.uniform(-0.03, 0.03)
            if y >= 14:
                f *= 0.85
            img.putpixel((x, y), shade(color, f) + (255,))
    for x in (1, 5, 9, 13):  # rings on the rod
        img.putpixel((x, 2), (190, 190, 198, 255))
    return img


def rug_tex(color, seed):
    rnd = random.Random(seed)
    img = Image.new("RGBA", (16, 16), (0, 0, 0, 255))
    for y in range(16):
        for x in range(16):
            edge = min(x, y, 15 - x, 15 - y)
            d = abs(x - 7.5) + abs(y - 7.5)
            f = 1.0 + rnd.uniform(-0.04, 0.04)
            if edge <= 1:
                f *= 0.78
            elif edge == 2:
                f *= 1.14
            elif 3.5 <= d <= 5:
                f *= 1.12
            elif (x + y) % 2 and d < 3:
                f *= 0.94
            img.putpixel((x, y), shade(color, f) + (255,))
    return img


def hammock_tex():
    rnd = random.Random(404)
    img = Image.new("RGBA", (16, 16), (0, 0, 0, 255))
    for y in range(16):
        for x in range(16):
            stripe = (x // 4) % 2 == 0
            base = (232, 226, 208) if stripe else (92, 122, 160)
            img.putpixel((x, y), shade(base, 0.93 + (0.08 if (x + y) % 2 else 0) + rnd.uniform(-0.03, 0.03)) + (255,))
    return img


def tar_strand():
    rnd = random.Random(7)
    img = Image.new("RGBA", (16, 16), (0, 0, 0, 255))
    for y in range(16):
        for x in range(16):
            twill = 1.0 + (0.16 if (x + y) % 4 < 2 else -0.12)
            img.putpixel((x, y), shade((62, 48, 36), twill + rnd.uniform(-0.04, 0.04)) + (255,))
    return img


def bunting_tex():
    img = canvas()
    for x in range(16):
        img.putpixel((x, 0), (124, 94, 58, 255))
        img.putpixel((x, 1), (84, 62, 38, 255))
    colours = [(190, 52, 44), (240, 200, 60), (58, 100, 170), (84, 150, 70)]
    for n, col in enumerate(colours):
        for r in range(8):
            half = 2.0 - r * 0.25
            for x in range(16):
                if abs(x - (n * 4 + 1.5)) <= half:
                    img.putpixel((x, 2 + r), shade(col, 1.0 - r * 0.02) + (255,))
    return img


def ladder_tex():
    rnd = random.Random(31)
    img = canvas()
    rope = (150, 118, 72)
    for y in range(16):
        for x in (2, 3, 12, 13):
            img.putpixel((x, y), shade(rope, 0.9 + (0.16 if (y + (x % 2)) % 2 else 0) + rnd.uniform(-0.03, 0.03)) + (255,))
    for y in (1, 2, 5, 6, 9, 10, 13, 14):
        for x in range(4, 12):
            img.putpixel((x, y), shade(rope, 0.8 + (0.14 if x % 2 else 0)) + (255,))
    for y in (0, 4, 8, 12):  # knots
        for x in (2, 3, 12, 13):
            img.putpixel((x, y), (96, 72, 42, 255))
    return img


def coil_side():
    rnd = random.Random(55)
    img = Image.new("RGBA", (16, 16), (0, 0, 0, 255))
    for y in range(16):
        for x in range(16):
            band = y % 4 == 3
            f = 0.62 if band else 0.95 + (0.14 if (x + y) % 2 else 0) + rnd.uniform(-0.03, 0.03)
            img.putpixel((x, y), shade((150, 118, 72), f) + (255,))
    return img


def coil_top():
    rnd = random.Random(56)
    img = Image.new("RGBA", (16, 16), (0, 0, 0, 255))
    for y in range(16):
        for x in range(16):
            d = ((x - 7.5) ** 2 + (y - 7.5) ** 2) ** 0.5
            if d < 2:
                img.putpixel((x, y), (46, 34, 24, 255))
            else:
                f = 0.6 if int(d) % 3 == 2 else 0.98 + (0.12 if (x + y) % 2 else 0) + rnd.uniform(-0.03, 0.03)
                img.putpixel((x, y), shade((150, 118, 72), f) + (255,))
    return img


def armor_item(piece):
    base = recolour(minecraft_texture("item/leather_" + piece), HL_RAMP)
    overlay = minecraft_texture("item/leather_%s_overlay" % piece)
    return Image.alpha_composite(base, overlay)


def armor_layer(n):
    base = recolour(minecraft_texture("models/armor/leather_layer_%d" % n), HL_RAMP)
    overlay = minecraft_texture("models/armor/leather_layer_%d_overlay" % n)
    return Image.alpha_composite(base, overlay)


def textures():
    save("item/frontier2/linen_cloth", cloth_item((226, 212, 176), 11))
    save("item/frontier2/hemp_cloth", cloth_item((160, 150, 94), 12))
    save("item/frontier2/wool_cloth", cloth_item((226, 224, 216), 13))
    save("item/frontier2/sailcloth", cloth_item((238, 234, 220), 14, stripe=(64, 92, 140), tar=True))
    save("item/frontier2/tarred_rope", coil_item((70, 54, 40), (30, 22, 16), 15))
    save("item/frontier2/leather_strap", strap_item())
    save("item/frontier2/leather_belt", belt_item())
    save("item/frontier2/hardened_leather", recolour(minecraft_texture("item/leather"), HL_RAMP))
    for piece in ARMOR:
        save("item/frontier2/hardened_leather_" + piece, armor_item(piece))
    for n in (1, 2):
        out = TEX / ("models/armor/hardened_leather_layer_%d.png" % n)
        out.parent.mkdir(parents=True, exist_ok=True)
        armor_layer(n).save(out)
    for n, dye in enumerate(DYES):
        save("block/frontier2/%s_curtain" % dye, curtain_tex(RGB[dye], 100 + n))
        save("block/frontier2/%s_rug" % dye, rug_tex(RGB[dye], 200 + n))
    save("block/frontier2/hammock", hammock_tex())
    save("block/frontier2/tarred_strand", tar_strand())
    save("block/frontier2/bunting", bunting_tex())
    save("block/frontier2/rope_ladder", ladder_tex())
    save("block/frontier2/rope_coil_side", coil_side())
    save("block/frontier2/rope_coil_top", coil_top())


# ---- Models, blockstates, loot -------------------------------------------------------------------------------------------

def mref(path):
    return "%s:%s" % (MOD, path)


def item_models():
    for i in ITEMS + ARMOR_ITEMS:
        asset("models/item/%s.json" % i, {"parent": "minecraft:item/generated", "textures": {"layer0": mod("item/frontier2/" + i)}})
    for d in DYES:
        asset("models/item/%s_curtain.json" % d, {"parent": "minecraft:item/generated",
                                                  "textures": {"layer0": mod("block/frontier2/%s_curtain" % d)}})
        asset("models/item/%s_rug.json" % d, {"parent": mref("block/frontier2/%s_rug" % d)})
    asset("models/item/rope_ladder.json", {"parent": "minecraft:item/generated", "textures": {"layer0": mod("block/frontier2/rope_ladder")}})
    asset("models/item/bunting.json", {"parent": "minecraft:item/generated", "textures": {"layer0": mod("block/frontier2/bunting")}})
    asset("models/item/hammock.json", {"parent": mref("block/frontier2/hammock_x")})
    asset("models/item/rope_coil.json", {"parent": mref("block/frontier2/rope_coil")})


def decor_assets():
    cut = "minecraft:cutout"
    # Curtain: a 2 px panel on the north side; the blockstate turns it
    face = lambda t, uv: {"uv": uv, "texture": t}  # noqa: E731
    write_model("block/frontier2/curtain", {
        "parent": "minecraft:block/block", "render_type": cut,
        "elements": [{"from": [0, 0, 0], "to": [16, 16, 2], "faces": {
            "north": face("#curtain", [0, 0, 16, 16]), "south": face("#curtain", [0, 0, 16, 16]),
            "east": face("#curtain", [0, 0, 2, 16]), "west": face("#curtain", [14, 0, 16, 16]),
            "up": face("#curtain", [0, 0, 16, 2]), "down": face("#curtain", [0, 14, 16, 16])}}]})
    facing = {"north": 0, "east": 90, "south": 180, "west": 270}
    for d in DYES:
        t = mod("block/frontier2/%s_curtain" % d)
        write_model("block/frontier2/%s_curtain" % d, {"parent": mref("block/frontier2/curtain"), "render_type": cut,
                                                       "textures": {"curtain": t, "particle": t}})
        asset("blockstates/%s_curtain.json" % d, {"variants": {
            "facing=%s" % f: ({"model": mref("block/frontier2/%s_curtain" % d)} | ({"y": y} if y else {})) for f, y in facing.items()}})
        write_model("block/frontier2/%s_rug" % d, {"parent": "minecraft:block/carpet", "textures": {"wool": mod("block/frontier2/%s_rug" % d)}})
        asset("blockstates/%s_rug.json" % d, {"variants": {"": {"model": mref("block/frontier2/%s_rug" % d)}}})

    # Rope Ladder: the vanilla ladder model with our texture
    t = mod("block/frontier2/rope_ladder")
    write_model("block/frontier2/rope_ladder", {"parent": "minecraft:block/ladder", "render_type": cut,
                                                "textures": {"particle": t, "texture": t}})
    asset("blockstates/rope_ladder.json", {"variants": {
        "facing=%s" % f: ({"model": mref("block/frontier2/rope_ladder")} | ({"y": y} if y else {})) for f, y in facing.items()}})

    # Rope Coil
    write_model("block/frontier2/rope_coil", {
        "parent": "minecraft:block/block", "textures": {"side": mod("block/frontier2/rope_coil_side"),
                                                        "top": mod("block/frontier2/rope_coil_top"),
                                                        "particle": mod("block/frontier2/rope_coil_side")},
        "elements": [box([2, 0, 2], [14, 10, 14], {"north": "#side", "east": "#side", "south": "#side", "west": "#side",
                                                      "up": "#top", "down": "#top"})]})
    asset("blockstates/rope_coil.json", {"variants": {"": {"model": mref("block/frontier2/rope_coil")}}})

    # Hammock (runs along X; the blockstate turns it for Z): a sling with raised ends tied off with tarred rope
    cloth, rope = mod("block/frontier2/hammock"), mod("block/frontier2/tarred_strand")
    write_model("block/frontier2/hammock_x", {
        "parent": "minecraft:block/block", "textures": {"cloth": cloth, "rope": rope, "particle": cloth},
        "elements": [
            box([2, 5, 3], [14, 6, 13], "#cloth", name="sling"),
            box([1, 6, 3.5], [2, 8, 12.5], "#cloth", name="lift_a"),
            box([14, 6, 3.5], [15, 8, 12.5], "#cloth", name="lift_b"),
            box([0, 7, 7.5], [2, 8, 8.5], "#rope", name="tie_a"),
            box([14, 7, 7.5], [16, 8, 8.5], "#rope", name="tie_b"),
            box([0, 8, 7.5], [1, 9, 8.5], "#rope", name="knot_a"),
            box([15, 8, 7.5], [16, 9, 8.5], "#rope", name="knot_b")]})
    asset("blockstates/hammock.json", {"variants": {
        "axis=x": {"model": mref("block/frontier2/hammock_x")}, "axis=z": {"model": mref("block/frontier2/hammock_x"), "y": 90}}})

    # Bunting: one thin plane of pennants (runs along X)
    write_model("block/frontier2/bunting_x", {
        "parent": "minecraft:block/block", "render_type": cut,
        "textures": {"flags": mod("block/frontier2/bunting"), "particle": mod("block/frontier2/bunting")},
        "elements": [{"from": [0, 8, 7.5], "to": [16, 16, 8.5], "faces": {
            "north": face("#flags", [16, 0, 0, 8]), "south": face("#flags", [0, 0, 16, 8])}}]})
    asset("blockstates/bunting.json", {"variants": {
        "axis=x": {"model": mref("block/frontier2/bunting_x")}, "axis=z": {"model": mref("block/frontier2/bunting_x"), "y": 90}}})

    for b in BLOCKS:
        tan.loot_table(b)
    append_tag(DATA / "minecraft/tags/block/mineable/axe.json", [mod("rope_coil"), mod("rope_ladder")])
    append_tag(DATA / "minecraft/tags/block/climbable.json", [mod("rope_ladder")])


# ---- Machines ------------------------------------------------------------------------------------------------------------

WALK_TEXTURES = {
    "casing": "create:block/andesite_casing", "wood": "minecraft:block/spruce_planks", "log": "minecraft:block/stripped_spruce_log",
    "rope": mod("block/frontier2/tarred_strand"), "axis": "create:block/axis", "axis_top": "create:block/axis_top",
    "particle": "minecraft:block/spruce_planks",
}
COBBLER_TEXTURES = {
    "casing": "create:block/andesite_casing", "wood": "minecraft:block/dark_oak_planks", "log": "minecraft:block/stripped_dark_oak_log",
    "hide": "minecraft:block/brown_wool", "iron": "minecraft:block/iron_block", "axis": "create:block/axis",
    "axis_top": "create:block/axis_top", "particle": "minecraft:block/dark_oak_planks",
}


def walk_frame():
    return [
        box([0, 0, 0], [16, 3, 16], "#casing", name="plinth"),
        box([1, 3, 6], [3, 14, 10], "#wood", name="post_a"),
        box([13, 3, 6], [15, 14, 10], "#wood", name="post_b"),
        box([3, 12, 7], [13, 14, 9], "#log", name="rail"),
        box([4, 3, 2], [12, 5, 5], "#wood", name="tray_a"),
        box([4, 3, 11], [12, 5, 14], "#wood", name="tray_b"),
        box([3, 9, 7.5], [13, 10, 8.5], "#rope", name="strand_a"),
        box([3, 7, 7.5], [13, 8, 8.5], "#rope", name="strand_b"),
    ]


def walk_part():
    return [
        tan.shaft([6, 3, 6], [10, 13, 10]),
        box([4, 10.5, 7], [12, 11.5, 9], "#log", name="crank"),
        box([4, 8.5, 7], [5, 11.5, 9], "#log", name="hook_a"),
        box([11, 8.5, 7], [12, 11.5, 9], "#log", name="hook_b"),
    ]


def cobbler_frame():
    return [
        box([0, 0, 0], [16, 3, 16], "#casing", name="plinth"),
        box([1, 3, 3], [3, 8, 5], "#wood", name="leg_a"),
        box([13, 3, 3], [15, 8, 5], "#wood", name="leg_b"),
        box([1, 3, 11], [3, 8, 13], "#wood", name="leg_c"),
        box([13, 3, 11], [15, 8, 13], "#wood", name="leg_d"),
        box([0, 8, 2], [16, 11, 14], "#wood", name="top"),
        box([10, 11, 6], [14, 14, 10], "#hide", name="last"),
        box([2, 11, 11], [3, 15, 12], "#iron", name="awl"),
        box([4, 11, 11], [5, 14, 12], "#log", name="hammer_handle"),
        box([3.5, 14, 10.5], [5.5, 15, 12.5], "#iron", name="hammer_head"),
    ]


def cobbler_part():
    return [
        tan.shaft([6, 3, 6], [10, 12, 10]),
        box([4, 11, 7.5], [12, 12, 8.5], "#iron", name="wheel_x"),
        box([7.5, 11, 4], [8.5, 12, 12], "#iron", name="wheel_z"),
        box([6, 11.2, 6], [10, 11.8, 10], "#hide", name="wheel_hub"),
    ]


def machines():
    tan.machine("rope_walk", WALK_TEXTURES, walk_frame(), ("casing", "wood", "log", "rope"),
                "hook", walk_part(), ("axis", "axis_top", "log"))
    tan.machine("cobbler_bench", COBBLER_TEXTURES, cobbler_frame(), ("casing", "wood", "log", "hide", "iron"),
                "stitcher", cobbler_part(), ("axis", "axis_top", "iron", "hide"))
    for m in MACHINES:
        tan.loot_table(m)
    append_tag(DATA / "minecraft/tags/block/mineable/pickaxe.json", [mod(m) for m in MACHINES])


# ---- Recipes -------------------------------------------------------------------------------------------------------------

def many(i, n):
    return [item(i) for _ in range(n)]


def shaped(path, pattern, key, out, count=1):
    recipe("crafting/frontier2/" + path, {"type": "minecraft:crafting_shaped", "category": "misc", "pattern": pattern,
                                          "key": {k: item(v) for k, v in key.items()}, "result": result(out, count)})


def shapeless(path, ingredients, out, count=1):
    recipe("crafting/frontier2/" + path, {"type": "minecraft:crafting_shapeless", "category": "misc",
                                          "ingredients": [item(i) for i in ingredients], "result": result(out, count)})


def recipes():
    # Machines (pre-Bronze: Andesite Mechanism, Create's Andesite Casing)
    shaped("rope_walk", ["RMR", "SCS", "P P"], {"R": "rope", "M": "andesite_mechanism", "S": "create:shaft", "C": "create:andesite_casing",
                                                 "P": "#c:plates/iron"}, "rope_walk")
    shaped("cobbler_bench", ["LML", "SCS", "P P"], {"L": "minecraft:leather", "M": "andesite_mechanism", "S": "create:shaft",
                                                     "C": "create:andesite_casing", "P": "#c:plates/iron"}, "cobbler_bench")

    # Loom: cloth. Wool Yarn finally has a sink
    processing(mod("weaving"), "weaving/frontier2/linen_cloth", many("linen_thread", THREAD_PER_CLOTH), [result("linen_cloth")], 40)
    processing(mod("weaving"), "weaving/frontier2/hemp_cloth", many("hemp_twine", THREAD_PER_CLOTH), [result("hemp_cloth")], 40)
    processing(mod("weaving"), "weaving/frontier2/wool_cloth", many("wool_yarn", YARN_PER_CLOTH), [result("wool_cloth")], 50)
    processing(mod("weaving"), "weaving/frontier2/sailcloth", many("hemp_cloth", SAIL_CLOTH) + [fluid("linseed_oil", SAIL_OIL)],
               [result("sailcloth")], 80)

    # Bandages from linen
    processing(mod("compounding"), "compounding/frontier2/bandage_linen", [fluid("antiseptic", 50), item("linen_cloth")],
               [result("bandage", BANDAGES_PER_CLOTH)], 100)

    # Rope Walk
    processing(mod("rope_walking"), "rope_walking/frontier2/rope", many("hemp_twine", WALK_TWINE), [result("rope", WALK_ROPE)], 80)
    processing(mod("rope_walking"), "rope_walking/frontier2/rope_coil", many("rope", COIL_ROPE), [result("rope_coil")], 100)
    processing(mod("rope_walking"), "rope_walking/frontier2/tarred_rope", many("rope", TAR_ROPE) + [fluid("pine_pitch", TAR_PITCH)],
               [result("tarred_rope", TAR_ROPE)], 160)
    shapeless("rope_from_coil", ["rope_coil"], "rope", COIL_ROPE)
    shaped("rope_ladder", ["R R", "RRR", "R R"], {"R": "rope"}, "rope_ladder", LADDER_OUT)

    # Decor
    shaped("white_curtain", ["CC", "CC", "CC"], {"C": "linen_cloth"}, "white_curtain", 3)
    shaped("white_rug", ["WWW"], {"W": "wool_cloth"}, "white_rug", 2)
    shaped("hammock", ["T T", "SSS"], {"T": "tarred_rope", "S": "sailcloth"}, "hammock")
    shaped("bunting", ["TLT"], {"T": "hemp_twine", "L": "linen_cloth"}, "bunting", 2)
    for d in DYES[1:]:
        shapeless("%s_curtain_dyed" % d, ["#%s:curtains" % MOD, "minecraft:%s_dye" % d], "%s_curtain" % d)
        shapeless("%s_rug_dyed" % d, ["#%s:rugs" % MOD, "minecraft:%s_dye" % d], "%s_rug" % d)

    # Cobbler's Bench and Tanning Vat
    processing(mod("cobbling"), "cobbling/frontier2/leather_strap", [item("minecraft:leather")], [result("leather_strap", STRAPS_PER_LEATHER)], 60)
    processing(mod("cobbling"), "cobbling/frontier2/leather_belt", many("leather_strap", BELT_STRAPS) + [item("#c:nuggets/iron")],
               [result("leather_belt")], 80)
    processing(mod("tanning"), "tanning/frontier2/hardened_leather", [item("minecraft:leather"), fluid("tannin_liquor", HARDEN_LIQUOR)],
               [result("hardened_leather")], 160)
    for piece, (leather, straps, lining, lining_n, ticks) in ARMOR.items():
        processing(mod("cobbling"), "cobbling/frontier2/hardened_leather_" + piece,
                   many("hardened_leather", leather) + many("leather_strap", straps) + many(lining, lining_n),
                   [result("hardened_leather_" + piece)], ticks)


# ---- Tags ----------------------------------------------------------------------------------------------------------------

def tags():
    append_tag(MODID_DATA / "tags/item/frontier2_items.json", [mod(i) for i in ITEMS + ARMOR_ITEMS + MACHINES + BLOCKS])
    item_tag("curtains", [mod(d + "_curtain") for d in DYES])
    item_tag("rugs", [mod(d + "_rug") for d in DYES])
    # vanilla's armor tags list vanilla items only: enchanting and trims need ours added
    for slot, piece in (("head", "helmet"), ("chest", "chestplate"), ("leg", "leggings"), ("foot", "boots")):
        append_tag(DATA / ("minecraft/tags/item/enchantable/%s_armor.json" % slot), [mod("hardened_leather_" + piece)])
    append_tag(DATA / "minecraft/tags/item/trimmable_armor.json", [mod(i) for i in ARMOR_ITEMS])


# ---- Advancements --------------------------------------------------------------------------------------------------------

TREE = [
    ("cloth", "thread", "own", ["linen_cloth", "hemp_cloth", "wool_cloth"], "task", "Woven Goods",
     "Weave Linen, Hemp or Wool Cloth in the Mechanical Loom"),
    ("sailcloth", "cloth", "own", ["sailcloth"], "task", "Wind in the Cloth", "Weave Sailcloth from Hemp Cloth and Linseed Oil"),
    ("hammock", "sailcloth", "own", ["hammock"], "goal", "Lazy Afternoon", "Craft a Hammock from Sailcloth and Tarred Rope"),
    ("curtains", "cloth", "own", ["white_curtain", "white_rug", "bunting"], "task", "Home Comforts", "Craft a Curtain, a Rug or Bunting"),
    ("rope_walk", "thread", "place", "rope_walk", "task", "Walking the Rope", "Place a Rope Walk"),
    ("rope_goods", "rope_walk", "own", ["rope_coil", "tarred_rope", "rope_ladder"], "task", "Know the Ropes",
     "Make a Rope Coil, Tarred Rope or a Rope Ladder"),
    ("cobbler_bench", "thread", "place", "cobbler_bench", "task", "Sole Purpose", "Place a Cobbler's Bench"),
    ("leather_goods", "cobbler_bench", "own", ["leather_strap", "leather_belt"], "task", "Strapped In",
     "Cut a Leather Strap or stitch a Leather Belt"),
    ("hardened_leather", "leather_goods", "own", ["hardened_leather"], "task", "Case Hardened",
     "Harden Leather with Tannin Liquor in the Tanning Vat"),
    ("hardened_armor", "hardened_leather", "own", ARMOR_ITEMS, "goal", "Tough as Old Boots",
     "Stitch a piece of Hardened Leather armor at the Cobbler's Bench"),
]


# ---- Lang ----------------------------------------------------------------------------------------------------------------

def title(d):
    return d.replace("_", " ").title()


def lang():
    L = {}

    def tip(prefix, summary, cond=None, beh=None):
        L[prefix + ".tooltip.summary"] = summary
        for n, (c, b) in enumerate(zip(cond or [], beh or []), 1):
            L[prefix + ".tooltip.condition%d" % n] = c
            L[prefix + ".tooltip.behaviour%d" % n] = b

    B, I = "block." + MOD + ".", "item." + MOD + "."
    for k, v in {"linen_cloth": "Linen Cloth", "hemp_cloth": "Hemp Cloth", "wool_cloth": "Wool Cloth", "sailcloth": "Sailcloth",
                 "tarred_rope": "Tarred Rope", "leather_strap": "Leather Strap", "leather_belt": "Leather Belt",
                 "hardened_leather": "Hardened Leather", "hardened_leather_helmet": "Hardened Leather Cap",
                 "hardened_leather_chestplate": "Hardened Leather Jerkin", "hardened_leather_leggings": "Hardened Leather Breeches",
                 "hardened_leather_boots": "Hardened Leather Boots"}.items():
        L[I + k] = v
    for k, v in {"rope_walk": "Rope Walk", "cobbler_bench": "Cobbler's Bench", "rope_coil": "Rope Coil", "rope_ladder": "Rope Ladder",
                 "hammock": "Hammock", "bunting": "Bunting"}.items():
        L[B + k] = v
    for d in DYES:
        L[B + d + "_curtain"] = title(d) + " Curtain"
        L[B + d + "_rug"] = title(d) + " Rug"
        tip(B + d + "_curtain", "A thin hanging panel you can walk through. Dye any curtain with a dye to change its colour.")
        tip(B + d + "_rug", "A thin woven rug. Dye any rug with a dye to change its colour.")

    tip(I + "linen_cloth", "Woven from %d Linen Thread in the Mechanical Loom. Makes _Curtains_, _Bunting_ and, with Antiseptic, %d _Bandages_; "
        "it lines hardened armor." % (THREAD_PER_CLOTH, BANDAGES_PER_CLOTH))
    tip(I + "hemp_cloth", "Woven from %d Hemp Twine in the Mechanical Loom. %d of it and %d mB of Linseed Oil weave a _Sailcloth_." %
        (THREAD_PER_CLOTH, SAIL_CLOTH, SAIL_OIL))
    tip(I + "wool_cloth", "Woven from %d Wool Yarn in the Mechanical Loom. Makes _Rugs_ and lines hardened armor." % YARN_PER_CLOTH)
    tip(I + "sailcloth", "Tough, oiled cloth. A _Hammock_ is made of it.")
    tip(I + "tarred_rope", "Rope soaked in Pine Pitch at the Rope Walk. A _Hammock_ hangs from it.")
    tip(I + "leather_strap", "Cut from Leather at the Cobbler's Bench: %d per Leather. Belts and hardened armor are stitched with it." %
        STRAPS_PER_LEATHER)
    tip(I + "leather_belt", "Stitched from %d Leather Straps and an Iron Nugget at the Cobbler's Bench." % BELT_STRAPS)
    tip(I + "hardened_leather", "Leather soaked in _Tannin Liquor_ (%d mB each) in the Tanning Vat. The Cobbler's Bench stitches it into armor." %
        HARDEN_LIQUOR)
    for piece in ARMOR:
        leather, straps, lining, lining_n, ticks = ARMOR[piece]
        tip(I + "hardened_leather_" + piece, "Stitched at the Cobbler's Bench from %d Hardened Leather, %d Leather Straps and %d %s. "
            "Between leather and iron: %s." % (leather, straps, lining_n, title(lining), ARMOR_STATS))
    tip(B + "rope_coil", "%d Rope wound into a bundle; it turns back into %d Rope when crafted." % (COIL_ROPE, COIL_ROPE))
    tip(B + "rope_ladder", "A ladder of rope: climb it like any ladder. Hangs on a wall.")
    tip(B + "hammock", "A sling of sailcloth. Decor.")
    tip(B + "bunting", "A string of pennants for fairs and ships. Runs along the way you face.")

    tip(B + "rope_walk", "Twists _Hemp Twine_ into _Rope_ and winds it into coils; _Pine Pitch_ makes it _Tarred Rope_.",
        ["When powered from below", "When pipes are attached", "When its output is full"],
        ["Walks what funnels, chutes, belts or arms put in, faster the faster it turns. It has 3 input slots, a _2 bucket_ input tank and 9 output slots.",
         "It takes only the fluid a recipe uses (Pine Pitch), from any side but the bottom.",
         "It _stalls_ until there is room."])
    tip(B + "cobbler_bench", "Cuts _Leather_ into straps and belts and stitches _Hardened Leather_ armor.",
        ["When powered from below", "When its output is full"],
        ["Stitches what funnels, chutes, belts or arms put in, faster the faster it turns. It has 4 input slots and 9 output slots.",
         "It _stalls_ until there is room."])

    L["createevenmorerecipes.recipe.rope_walking"] = "Rope Walking"
    L["createevenmorerecipes.recipe.cobbling"] = "Cobbling"

    K = "createevenmorerecipes.info.frontier2."
    L[K + "rope_walk"] = ("The Rope Walk twists %d Hemp Twine into %d Rope (80 ticks at 16 RPM; the Loom needs 4 Twine for 4 Rope), winds %d Rope into a Rope Coil "
                          "(100 ticks) and soaks %d Rope in %d mB of Pine Pitch into %d Tarred Rope (160 ticks)." %
                          (WALK_TWINE, WALK_ROPE, COIL_ROPE, TAR_ROPE, TAR_PITCH, TAR_ROPE))
    L[K + "cobbler_bench"] = ("The Cobbler's Bench cuts 1 Leather into %d Leather Straps, stitches %d Straps and an Iron Nugget into a Belt and sews "
                              "Hardened Leather, Straps and a Linen or Wool Cloth lining into armor. Harden the leather first: Leather and %d mB of "
                              "Tannin Liquor in the Tanning Vat." % (STRAPS_PER_LEATHER, BELT_STRAPS, HARDEN_LIQUOR))
    L[K + "cloth"] = ("Cloth is woven in the Mechanical Loom: %d Linen Thread, %d Hemp Twine or %d Wool Yarn make one piece. Linen Cloth also makes %d "
                      "Bandages with 50 mB of Antiseptic. Curtains, Rugs, Bunting and armor linings are sewn from it." %
                      (THREAD_PER_CLOTH, THREAD_PER_CLOTH, YARN_PER_CLOTH, BANDAGES_PER_CLOTH))
    L[K + "sailcloth"] = "%d Hemp Cloth and %d mB of Linseed Oil weave one Sailcloth in the Mechanical Loom. A Hammock is made of it." % (SAIL_CLOTH, SAIL_OIL)
    L[K + "tarred_rope"] = "%d Rope and %d mB of Pine Pitch make %d Tarred Rope at the Rope Walk. A Hammock hangs from it." % (TAR_ROPE, TAR_PITCH, TAR_ROPE)
    L[K + "rope_coil"] = "%d Rope wound at the Rope Walk. Crafting it gives the %d Rope back." % (COIL_ROPE, COIL_ROPE)
    L[K + "rope_ladder"] = "%d Rope in a ladder pattern make %d Rope Ladders. They climb like ladders." % (LADDER_ROPE, LADDER_OUT)
    L[K + "curtain"] = ("6 Linen Cloth make 3 White Curtains. Any curtain plus a dye recolours it. A curtain is a thin panel on the side of its block "
                        "that you can walk through.")
    L[K + "rug"] = "3 Wool Cloth make 2 White Rugs. Any rug plus a dye recolours it."
    L[K + "hammock"] = "2 Tarred Rope and 3 Sailcloth make a Hammock. Decor."
    L[K + "bunting"] = "2 Hemp Twine and 1 Linen Cloth make 2 Bunting."
    L[K + "leather_strap"] = "%d Leather Straps per Leather at the Cobbler's Bench." % STRAPS_PER_LEATHER
    L[K + "leather_belt"] = "%d Leather Straps and an Iron Nugget stitch a Leather Belt at the Cobbler's Bench." % BELT_STRAPS
    L[K + "hardened_leather"] = ("Leather and %d mB of Tannin Liquor harden in the Tanning Vat (160 ticks at 16 RPM). Armor: helmet 5, chestplate 8, leggings 7, "
                                 "boots 4 Hardened Leather, stitched at the Cobbler's Bench with Straps and cloth. %s." % (HARDEN_LIQUOR, ARMOR_STATS.capitalize()))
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
    print("frontier2 chat 2: textile assets, recipes, tags, lang and advancements written")


if __name__ == "__main__":
    main()

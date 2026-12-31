#!/usr/bin/env python3
"""Generates Vanilla+ Logistics (Postal) chat 3's assets and data (never hand-edit them): Long-Tongue Frogports (Bronze / Steel /
Titanium), Relay Frogport, the 16 Painted Frogports, Frog Pond, Frog Statues (stone, mossy, copper, golden), Frog Perches
(wooden, brass) and the Frogport Whistle: textures, models, blockstates, loot tables, recipes in `recipe/crafting/postal/` and
`recipe/stonecutting/postal/`, the `painted_frogports` item tag and the `postal/*` advancements of this chat.

Usage (from the repo root, needs Pillow, Create's jar and the Minecraft client jar in the Gradle cache):

    python3 tools/postal/gen_postal_chat3.py

Every frogport skin is Create's frog texture (`create:block/port`) recoloured by luminance onto a ramp (`textures/block/<skin>/port.png`)
with child models of Create's body / head / goggled head (the partials `PostalFrogPartials` swaps in) and item model; the base,
tongue and placed block keep Create's `port2` and block model. Statues and perches use vanilla / Create textures directly; the pond's
water and lily pad are vanilla textures tinted here (no block colour handler). Deterministic, so a rerun leaves `git status`
clean. Lang keys are not written here (tools/lang_add.py once, then hand-edited).
"""

import sys
from pathlib import Path

from PIL import Image

sys.path.insert(0, str(Path(__file__).resolve().parent.parent / "logistics2"))
sys.path.insert(0, str(Path(__file__).resolve().parent))
from gen_logistics2_chat1 import (ASSETS, DATA, MOD, item, jar_image, lerp, loot, recolour, save, tag, write_json)  # noqa: E402
from gen_postal_chat2 import vanilla_image, element  # noqa: E402

TEX = ASSETS / "textures"
FACING_Y = {"north": 0, "east": 90, "south": 180, "west": 270}


def lg(name):
    return "%s:%s" % (MOD, name)


# ---- Frogport skins: (dark, light) ramps ----
TIERS = {
    "bronze_long_tongue_frogport": ((70, 36, 14), (236, 166, 92)),
    "steel_long_tongue_frogport": ((36, 40, 46), (206, 214, 224)),
    "titanium_long_tongue_frogport": ((46, 52, 74), (226, 232, 252)),
    "stainless_long_tongue_frogport": ((60, 70, 80), (236, 242, 246)),
}
RELAY = {"relay_frogport": ((34, 16, 58), (206, 156, 255))}
# Vanilla DyeColor texture diffuse colours.
DYES = {
    "white": 0xF9FFFE, "orange": 0xF9801D, "magenta": 0xC74EBD, "light_blue": 0x3AB3DA, "yellow": 0xFED83D, "lime": 0x80C71F,
    "pink": 0xF38BAA, "gray": 0x474F52, "light_gray": 0x9D9D97, "cyan": 0x169C9C, "purple": 0x8932B8, "blue": 0x3C44AA,
    "brown": 0x835432, "green": 0x5E7C16, "red": 0xB02E26, "black": 0x1D1D21,
}


def dye_ramp(rgb):
    c = ((rgb >> 16) & 255, (rgb >> 8) & 255, rgb & 255)
    if sum(c) < 120:  # black: a little lift so the frog keeps its shading
        return (10, 10, 12), (96, 96, 108)
    return tuple(round(v * 0.28) for v in c), lerp(c, (255, 255, 255), 0.3)


def skins():
    out = dict(TIERS)
    out.update(RELAY)
    for dye, rgb in DYES.items():
        out["%s_frogport" % dye] = dye_ramp(rgb)
    return out


def gen_frogports():
    port = jar_image("assets/create/textures/block/port.png")
    for skin, (dark, light) in skins().items():
        save(recolour(port, dark, light), TEX / "block" / skin / "port.png")
        own = "%s:block/%s/port" % (MOD, skin)
        for part in ("body", "head", "head_goggles"):
            textures = {"0": "create:block/port2", "1": own, "particle": "create:block/port2"}
            if part == "head_goggles":
                textures["2"] = "create:block/froggles"
            write_json(ASSETS / "models/block" / skin / ("%s.json" % part),
                       {"parent": "create:block/package_frogport/%s" % part, "textures": textures})
        write_json(ASSETS / "models/item" / ("%s.json" % skin),
                   {"parent": "create:block/package_frogport/item",
                    "textures": {"0": "create:block/port2", "1": own, "particle": "create:block/vault/vault_top_small"}})
        write_json(ASSETS / "blockstates" / ("%s.json" % skin), {"variants": {"": {"model": "create:block/package_frogport/block"}}})
        loot(skin)
    write_json(DATA / "tags/item/painted_frogports.json", {"values": [lg("%s_frogport" % d) for d in DYES]})


# ---- Frog Pond ----
def tint(img, colour):
    """Multiply a greyscale vanilla texture by a colour (what the biome tint would do)."""
    out = Image.new("RGBA", img.size)
    src, dst = img.load(), out.load()
    for y in range(img.size[1]):
        for x in range(img.size[0]):
            r, g, b, a = src[x, y]
            dst[x, y] = (r * colour[0] // 255, g * colour[1] // 255, b * colour[2] // 255, a)
    return out


def gen_pond():
    water = vanilla_image("assets/minecraft/textures/block/water_still.png").crop((0, 0, 16, 16))
    save(tint(water, (63, 118, 228)), TEX / "block/frog_pond/water.png")
    save(tint(vanilla_image("assets/minecraft/textures/block/lily_pad.png"), (32, 128, 48)), TEX / "block/frog_pond/lily_pad.png")
    wall = {"*": "wall"}
    elements = [
        element([0, 0, 0], [16, 2, 16], {"up": "floor", "*": "wall"}),
        element([0, 2, 0], [16, 8, 2], wall), element([0, 2, 14], [16, 8, 16], wall),
        element([0, 2, 2], [2, 8, 14], wall), element([14, 2, 2], [16, 8, 14], wall),
        {"from": [2, 6.5, 2], "to": [14, 6.5, 14], "faces": {"up": {"uv": [2, 2, 14, 14], "texture": "#water"}}},
        {"from": [4, 6.6, 5], "to": [11, 6.6, 12], "faces": {"up": {"uv": [0, 0, 16, 16], "texture": "#lily"}}},
    ]
    write_json(ASSETS / "models/block/frog_pond.json", {
        "parent": "minecraft:block/block", "render_type": "minecraft:cutout",
        "textures": {"wall": "minecraft:block/mud_bricks", "floor": "minecraft:block/packed_mud",
                     "water": lg("block/frog_pond/water"), "lily": lg("block/frog_pond/lily_pad"),
                     "particle": "minecraft:block/mud_bricks"},
        "elements": elements})
    write_json(ASSETS / "blockstates/frog_pond.json", {"variants": {"": {"model": lg("block/frog_pond")}}})
    write_json(ASSETS / "models/item/frog_pond.json", {"parent": lg("block/frog_pond")})
    loot("frog_pond")


# ---- Statues and perches (drawn facing north, like FrogStatueBlock's shapes) ----
STATUES = {
    "stone_frog_statue": "minecraft:block/smooth_stone",
    "mossy_frog_statue": "minecraft:block/mossy_cobblestone",
    "copper_frog_statue": "minecraft:block/copper_block",
    "golden_frog_statue": "minecraft:block/gold_block",
}
PERCHES = {
    "wooden_frog_perch": "minecraft:block/oak_log",
    "brass_frog_perch": "create:block/brass_block",
}


def facing_state(name):
    write_json(ASSETS / "blockstates" / ("%s.json" % name), {"variants": {
        "facing=%s" % f: ({"model": lg("block/%s" % name), "y": y} if y else {"model": lg("block/%s" % name)})
        for f, y in FACING_Y.items()}})
    write_json(ASSETS / "models/item" / ("%s.json" % name), {"parent": lg("block/%s" % name)})
    loot(name)


def gen_decor():
    for name, texture in STATUES.items():
        write_json(ASSETS / "models/block" / ("%s.json" % name), {
            "parent": "minecraft:block/block",
            "textures": {"body": texture, "eye": "minecraft:block/black_concrete", "particle": texture},
            "elements": [
                element([3, 0, 3], [13, 6, 14], {"*": "body"}),       # body
                element([4, 6, 2], [12, 9, 10], {"*": "body"}),       # head
                element([4, 9, 3], [6, 10, 5], {"*": "eye"}),         # eyes
                element([10, 9, 3], [12, 10, 5], {"*": "eye"}),
                element([2, 0, 2], [5, 1, 6], {"*": "body"}),         # front feet
                element([11, 0, 2], [14, 1, 6], {"*": "body"}),
            ]})
        facing_state(name)
    for name, texture in PERCHES.items():
        write_json(ASSETS / "models/block" / ("%s.json" % name), {
            "parent": "minecraft:block/block", "render_type": "minecraft:cutout",
            "textures": {"post": texture, "lily": lg("block/frog_pond/lily_pad"), "particle": texture},
            "elements": [
                element([6, 0, 6], [10, 13, 10], {"*": "post"}),
                element([2, 13, 2], [14, 14, 14], {"up": "lily", "down": "lily", "*": "post"}),
            ]})
        facing_state(name)


# ---- Frogport Whistle: a copper whistle on a green cord ----
def gen_whistle():
    img = Image.new("RGBA", (16, 16), (0, 0, 0, 0))
    px = img.load()
    copper, shade, light, dark, cord = (196, 108, 72), (140, 72, 46), (236, 160, 120), (52, 28, 20), (88, 156, 64)
    for x in range(4, 13):
        for y in range(7, 11):
            px[x, y] = (shade if y == 10 else light if y == 7 else copper) + (255,)
    for x in range(13, 15):
        for y in range(8, 10):
            px[x, y] = copper + (255,)
    px[7, 7] = dark + (255,)
    px[8, 7] = dark + (255,)
    for i, (x, y) in enumerate([(3, 8), (2, 7), (1, 6), (1, 5), (2, 4), (3, 3), (4, 3), (5, 4)]):
        px[x, y] = cord + (255,)
    save(img, TEX / "item/frogport_whistle.png")
    write_json(ASSETS / "models/item/frogport_whistle.json",
               {"parent": "minecraft:item/generated", "textures": {"layer0": lg("item/frogport_whistle")}})


# ---- Recipes ----
def shaped(pattern, key, result, count=1):
    return {"type": "minecraft:crafting_shaped", "category": "misc", "pattern": pattern, "key": key,
            "result": {"count": count, "id": lg(result)}}


def shapeless(ingredients, result, count=1):
    return {"type": "minecraft:crafting_shapeless", "category": "misc", "ingredients": ingredients,
            "result": {"count": count, "id": lg(result)}}


def tier(plate, frog, result):
    return shaped(["PTP", " X "], {"P": tag("%s:gated/plates/%s" % (MOD, plate)), "T": item(lg("thermal_mechanism")), "X": item(frog)}, result)


RECIPES = {
    # Upper tiers: gated sheets and a Thermal Mechanism, each on top of the tier below.
    "bronze_long_tongue_frogport": tier("bronze", lg("compressed_frogport"), "bronze_long_tongue_frogport"),
    "steel_long_tongue_frogport": tier("steel", lg("bronze_long_tongue_frogport"), "steel_long_tongue_frogport"),
    "stainless_long_tongue_frogport": tier("stainless_steel", lg("steel_long_tongue_frogport"), "stainless_long_tongue_frogport"),
    "titanium_long_tongue_frogport": tier("titanium", lg("steel_long_tongue_frogport"), "titanium_long_tongue_frogport"),
    # Mid block: the Logistics Mechanism.
    "relay_frogport": shaped(["E", "X", "M"], {"E": item("minecraft:ender_pearl"), "X": item(lg("compressed_frogport")),
                                               "M": item(lg("logistics_mechanism"))}, "relay_frogport"),
    # Core: vanilla items.
    "frog_pond": shaped([" L ", "MCM"], {"L": item("minecraft:lily_pad"), "M": item("minecraft:mud_bricks"),
                                         "C": item("minecraft:cauldron")}, "frog_pond"),
    "frogport_whistle": shaped(["CSC"], {"C": item("minecraft:copper_ingot"), "S": tag("c:slime_balls")}, "frogport_whistle"),
    "wooden_frog_perch": shaped(["L", "S", "S"], {"L": item("minecraft:lily_pad"), "S": item("minecraft:stick")}, "wooden_frog_perch", 2),
    "brass_frog_perch": shaped(["L", "B"], {"L": item("minecraft:lily_pad"), "B": item("create:brass_sheet")}, "brass_frog_perch", 2),
}
for _dye in DYES:
    RECIPES["%s_frogport" % _dye] = shapeless(
        [[item("create:package_frogport"), tag(lg("painted_frogports"))], tag("c:dyes/%s" % _dye)], "%s_frogport" % _dye)

STONECUTTING = {
    "stone_frog_statue": "minecraft:smooth_stone",
    "mossy_frog_statue": "minecraft:mossy_cobblestone",
    "copper_frog_statue": "minecraft:copper_block",
    "golden_frog_statue": "minecraft:gold_block",
}


def advancements():
    def adv(name, icon, items, parent, frame_type="task"):
        write_json(DATA / "advancement/postal" / ("%s.json" % name), {
            "display": {
                "icon": {"id": lg(icon)},
                "title": {"translate": "advancements.%s.postal.%s.title" % (MOD, name)},
                "description": {"translate": "advancements.%s.postal.%s.description" % (MOD, name)},
                "frame": frame_type, "show_toast": True, "announce_to_chat": True, "hidden": False,
            },
            "parent": parent,
            "criteria": {i: {"trigger": "minecraft:inventory_changed", "conditions": {"items": [{"items": lg(i)}]}} for i in items},
            "requirements": [items],
        })
    adv("frog_chorus", "frog_pond", ["frog_pond", "frogport_whistle"], lg("postal/special_delivery"))
    adv("relay_race", "relay_frogport", ["relay_frogport"], lg("postal/frog_chorus"))
    adv("long_tongue", "titanium_long_tongue_frogport", ["titanium_long_tongue_frogport"], lg("postal/frog_chorus"), "goal")


def main():
    gen_frogports()
    gen_pond()
    gen_decor()
    gen_whistle()
    for name, recipe in RECIPES.items():
        write_json(DATA / "recipe/crafting/postal" / ("%s.json" % name), recipe)
    for name, source in STONECUTTING.items():
        write_json(DATA / "recipe/stonecutting/postal" / ("%s.json" % name),
                   {"type": "minecraft:stonecutting", "ingredient": item(source), "result": {"count": 1, "id": lg(name)}})
    advancements()
    print("Wrote the Postal chat 3 assets and data.")


if __name__ == "__main__":
    main()

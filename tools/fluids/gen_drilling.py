#!/usr/bin/env python3
"""Generates the Oil Expansion chat 1 (drilling) assets, recipes, loot, tags, lang and advancements. Never hand-edit them.

Usage (from the repo root, needs Pillow): python3 tools/fluids/gen_drilling.py

The Java is fluids/drilling/; the Spent Mud bucket and fluid textures come from gen_fluid_textures.py.
"""

import random
import sys
from pathlib import Path

from PIL import Image

sys.path.insert(0, str(Path(__file__).resolve().parents[1]))
import genlib as g

B = "block.%s." % g.MOD
I = "item.%s." % g.MOD
K = "%s.fluids." % g.MOD

GREY = ((0x2E, 0x31, 0x36), (0x4A, 0x4F, 0x57), (0x5C, 0x62, 0x6B), (0x7C, 0x83, 0x8D))
STEEL = ((0x55, 0x5B, 0x66), (0x8B, 0x93, 0xA0), (0x9E, 0xA6, 0xB2), (0xC9, 0xD0, 0xDA))
TITANIUM = ((0x6E, 0x74, 0x86), (0xAC, 0xB2, 0xC6), (0xBE, 0xC4, 0xD6), (0xE4, 0xE8, 0xF4))
MUD = (0x6B, 0x50, 0x38)


# ---- Textures -------------------------------------------------------------------------------------------------------

def plate(ramp, seed):
    rng = random.Random(seed)
    img = Image.new("RGBA", (16, 16))
    px = img.load()
    for y in range(16):
        for x in range(16):
            c = ramp[1] if rng.random() < 0.8 else ramp[2]
            if x == 0 or y == 0:
                c = ramp[3]
            elif x == 15 or y == 15:
                c = ramp[0]
            px[x, y] = c + (255,)
    for x, y in ((2, 2), (13, 2), (2, 13), (13, 13)):
        px[x, y] = ramp[3] + (255,)
    return img


def rotary_top():
    img = plate(GREY, "rotary_top")
    px = img.load()
    for y in range(16):
        for x in range(16):
            d = ((x - 7.5) ** 2 + (y - 7.5) ** 2) ** 0.5
            if d < 2.5:
                px[x, y] = (0x14, 0x14, 0x14, 255)
            elif d < 6.5:
                teeth = (x + y) % 3 == 0 and d > 5
                px[x, y] = (STEEL[0] if teeth else STEEL[1] if d > 4 else STEEL[2]) + (255,)
    return img


def lattice():
    """Cut-out X bracing with corner posts."""
    img = Image.new("RGBA", (16, 16), (0, 0, 0, 0))
    px = img.load()
    for y in range(16):
        for x in range(16):
            post = x < 2 or x > 13
            rail = y < 1
            brace = abs(x - y) < 1.5 or abs(x - (15 - y)) < 1.5
            if post or rail or brace:
                px[x, y] = GREY[3 if x in (0, 14) else 2 if post else 1] + (255,)
    return img


def screen():
    img = Image.new("RGBA", (16, 16))
    px = img.load()
    rng = random.Random("screen")
    for y in range(16):
        for x in range(16):
            if x in (0, 15) or y in (0, 15):
                c = GREY[0]
            elif (x + y) % 2:
                c = STEEL[1]
            else:
                c = MUD if rng.random() < 0.5 else GREY[1]
            px[x, y] = c + (255,)
    return img


def item_art(rows, colours):
    img = Image.new("RGBA", (16, 16), (0, 0, 0, 0))
    px = img.load()
    for y, row in enumerate(rows):
        for x, ch in enumerate(row):
            if ch != ".":
                px[x, y] = colours[ch] + (255,)
    return img


BIT = [
    "................",
    "......dddd......",
    "......bccb......",
    "......bccb......",
    ".....abccba.....",
    "....aabccbaa....",
    "...abbbccbbba...",
    "...abcbbbbcba...",
    "...abccbbccba...",
    "...aabbccbbaa...",
    "....ab.cc.ba....",
    "....ab.bb.ba....",
    ".....a.aa.a.....",
    ".......aa.......",
    "................",
    "................",
]
PIPE = [
    "................",
    "............aa..",
    "...........abbc.",
    "..........abbc..",
    ".........abbc...",
    "........abbc....",
    ".......abbc.....",
    "......abbc......",
    ".....abbc.......",
    "....abbc........",
    "...abbc.........",
    "..abbc..........",
    ".abbc...........",
    "..cc............",
    "................",
    "................",
]
SAMPLER = [
    "................",
    ".....eeeeee.....",
    ".....a....a.....",
    "......abba......",
    "......abca......",
    "......abca......",
    "......affa......",
    "......agga......",
    "......affa......",
    "......agga......",
    "......abca......",
    "......abca......",
    "......a..a......",
    "......d..d......",
    "................",
    "................",
]
CUTTINGS = [
    "................",
    "................",
    "................",
    "................",
    "................",
    ".......bb.......",
    "......bccb......",
    "....aabccbb.....",
    "...abbaabbccb...",
    "..abccbabcccbb..",
    "..abccbbaabbaa..",
    ".aabbbccbbccbba.",
    ".aaaaaaaaaaaaaa.",
    "................",
    "................",
    "................",
]


def ramp_colours(ramp):
    return {"a": ramp[0], "b": ramp[1], "c": ramp[2], "d": ramp[3]}


def textures():
    block = g.ASSETS / "textures/block/oil_expansion"
    item = g.ASSETS / "textures/item/oil_expansion"
    block.mkdir(parents=True, exist_ok=True)
    item.mkdir(parents=True, exist_ok=True)
    for name, img in (("rotary_side", plate(GREY, "rotary_side")), ("rotary_top", rotary_top()), ("derrick", lattice()),
                      ("shaker_side", plate(GREY, "shaker_side")), ("shaker_screen", screen()),
                      ("shaker_side_compressed", plate(STEEL, "shaker_compressed"))):
        img.save(block / (name + ".png"))
    wood = {"e": (0x7A, 0x55, 0x30), "f": (0xB0, 0x8A, 0x58), "g": MUD}
    for name, img in (("cast_iron_drill_bit", item_art(BIT, ramp_colours(GREY))),
                      ("hardened_steel_drill_bit", item_art(BIT, ramp_colours(STEEL))),
                      ("titanium_drill_bit", item_art(BIT, ramp_colours(TITANIUM))),
                      ("drill_pipe", item_art(PIPE, ramp_colours(STEEL))),
                      ("core_sampler", item_art(SAMPLER, {**ramp_colours(STEEL), **wood})),
                      ("drill_cuttings", item_art(CUTTINGS, {"a": (0x4A, 0x40, 0x36), "b": (0x74, 0x66, 0x55),
                                                             "c": (0x9A, 0x8C, 0x78)}))):
        img.save(item / (name + ".png"))
        g.flat_item(name, "%s:item/oil_expansion/%s" % (g.MOD, name))


# ---- Models, blockstates, loot, tags --------------------------------------------------------------------------------

def tex(name):
    return "%s:block/oil_expansion/%s" % (g.MOD, name)


def faces(side, top):
    return {f: top if f in ("up", "down") else side for f in ("north", "east", "south", "west", "up", "down")}


def models():
    g.write_model("block/rotary_table/block", {
        "parent": "minecraft:block/block", "textures": {"side": tex("rotary_side"), "top": tex("rotary_top"),
                                                        "particle": tex("rotary_side")},
        "elements": [
            g.box((0, 0, 0), (16, 3, 16), "#side"),
            g.box((0, 3, 0), (16, 11, 4), "#side"),
            g.box((0, 3, 12), (16, 11, 16), "#side"),
            g.box((0, 11, 0), (16, 14, 16), faces("#side", "#top")),
        ]})
    # Blockstate: the model's shaft gap runs along x (facing east/west); turn it for north/south.
    g.write_json(g.ASSETS / "blockstates/rotary_table.json", {"variants": {
        "facing=%s" % side: ({"model": "%s:block/rotary_table/block" % g.MOD, "y": y} if y
                             else {"model": "%s:block/rotary_table/block" % g.MOD})
        for side, y in (("north", 90), ("east", 0), ("south", 90), ("west", 0))}})

    posts = [g.box((x, 0, z), (x + 2, 16, z + 2), "#tex") for x in (1, 13) for z in (1, 13)]
    sides = [g.box((1, 0, 1.5), (15, 16, 1.5), "#tex", faces=("north", "south")),
             g.box((1, 0, 14.5), (15, 16, 14.5), "#tex", faces=("north", "south")),
             g.box((1.5, 0, 1), (1.5, 16, 15), "#tex", faces=("east", "west")),
             g.box((14.5, 0, 1), (14.5, 16, 15), "#tex", faces=("east", "west"))]
    g.write_model("block/derrick_mast/block", {
        "parent": "minecraft:block/block", "render_type": "minecraft:cutout",
        "textures": {"tex": tex("derrick"), "particle": tex("derrick")}, "elements": posts + sides})
    g.cube_blockstate("derrick_mast")

    for block, side in (("shale_shaker", "shaker_side"), ("compressed_shale_shaker", "shaker_side_compressed")):
        g.write_model("block/%s/block" % block, {
            "parent": "minecraft:block/block",
            "textures": {"side": tex(side), "screen": tex("shaker_screen"), "particle": tex(side)},
            "elements": [
                g.box((0, 0, 0), (16, 8, 16), "#side"),
                g.box((0, 8, 0), (2, 12, 16), "#side"),
                g.box((14, 8, 0), (16, 12, 16), "#side"),
                g.box((2, 8, 0), (14, 10, 16), faces("#side", "#screen")),
                g.box((2, 10, 14), (14, 16, 16), "#side"),
            ]})
        g.cube_blockstate(block)
    for block in ("rotary_table", "derrick_mast", "shale_shaker", "compressed_shale_shaker"):
        g.block_item(block)
        g.loot(block)
        g.tag("minecraft:block/mineable/pickaxe", [block])
    g.tag("fluid/viscous", ["spent_mud", "flowing_spent_mud"])


# ---- Recipes --------------------------------------------------------------------------------------------------------

CI = "#%s:gated/plates/cast_iron" % g.MOD
HS = "#%s:gated/plates/hardened_steel" % g.MOD
TI = "#%s:gated/plates/titanium" % g.MOD
CRAFT = "crafting/oil_expansion/"


def recipes():
    g.shapeless(CRAFT + "core_sampler", ["minecraft:spyglass", "drill_pipe", "create:precision_mechanism", CI], "core_sampler")
    g.shaped(CRAFT + "drill_pipe", ["P", "P", "P"], {"P": CI}, "drill_pipe", 4)
    g.shapeless(CRAFT + "cast_iron_drill_bit", [CI, CI, CI, "drill_pipe", "minecraft:flint", "minecraft:flint"],
                "cast_iron_drill_bit")
    g.shapeless(CRAFT + "hardened_steel_drill_bit", ["cast_iron_drill_bit", HS, HS, HS], "hardened_steel_drill_bit")
    g.shapeless(CRAFT + "titanium_drill_bit", ["hardened_steel_drill_bit", TI, TI, TI, "minecraft:diamond"],
                "titanium_drill_bit")
    g.shaped(CRAFT + "rotary_table", ["PGP", "SMS", "PPP"],
             {"P": CI, "G": "create:large_cogwheel", "S": "create:shaft", "M": "thermal_mechanism"}, "rotary_table")
    g.shaped(CRAFT + "derrick_mast", ["P P", " P ", "P P"], {"P": CI}, "derrick_mast", 4)
    g.shaped(CRAFT + "shale_shaker", ["PWP", "SMS", "PPP"],
             {"P": CI, "W": "minecraft:iron_bars", "S": "create:shaft", "M": "thermal_mechanism"}, "shale_shaker")
    g.shaped(CRAFT + "compressed_shale_shaker", ["GMG", "SBS", "GSG"],
             {"G": "#%s:gated/gears/cast_iron" % g.MOD, "M": "thermal_mechanism", "S": "cast_iron_sheet_block",
              "B": "shale_shaker"}, "compressed_shale_shaker")

    g.processing("shale_shaking", "shale_shaking/spent_mud", [g.fluid("spent_mud", 500)],
                 [g.fluid_out("drilling_mud", 400), ("drill_cuttings", 1), g.out("drill_cuttings", chance=0.5)], time=100)
    g.processing("create:splashing", "splashing/oil_expansion/drill_cuttings", ["drill_cuttings"],
                 [g.out("minecraft:gravel", chance=0.6), g.out("minecraft:sand", chance=0.4)])


# ---- Advancements and lang ------------------------------------------------------------------------------------------

ADVANCEMENTS = [
    ("core_sample", "core_sampler", "createevenmorerecipes:oilworks/gas_wellhead", "Core Sample",
     "Make a Core Sampler and see what lies under the chunk"),
    ("drill_deeper", "rotary_table", "createevenmorerecipes:oil_expansion/core_sample", "Drill Deeper",
     "Build a Rotary Table to drill your own well"),
    ("waste_not", "shale_shaker", "createevenmorerecipes:oil_expansion/drill_deeper", "Waste Not",
     "Build a Shale Shaker to win your Drilling Mud back"),
]


def advancements():
    lang = {}
    for name, icon, parent, title, description in ADVANCEMENTS:
        key = "advancements.%s.oil_expansion.%s." % (g.MOD, name)
        g.write_json(g.DATA / ("advancement/oil_expansion/%s.json" % name), {
            "display": {"icon": {"id": g.ref(icon)}, "title": {"translate": key + "title"},
                        "description": {"translate": key + "description"}, "frame": "task", "show_toast": True,
                        "announce_to_chat": True, "hidden": False},
            "parent": parent,
            "criteria": {"done": {"trigger": "minecraft:inventory_changed",
                                  "conditions": {"items": [{"items": [g.ref(icon)]}]}}},
            "requirements": [["done"]]})
        lang[key + "title"] = title
        lang[key + "description"] = description
    return lang


def lang(extra):
    names = {
        B + "rotary_table": "Rotary Table", B + "derrick_mast": "Derrick Mast", B + "shale_shaker": "Shale Shaker",
        B + "compressed_shale_shaker": "Compressed Shale Shaker",
        I + "core_sampler": "Core Sampler", I + "cast_iron_drill_bit": "Cast Iron Drill Bit",
        I + "hardened_steel_drill_bit": "Hardened Steel Drill Bit", I + "titanium_drill_bit": "Titanium Drill Bit",
        I + "drill_pipe": "Drill Pipe", I + "drill_cuttings": "Drill Cuttings",
        I + "spent_mud_bucket": "Spent Mud Bucket", "fluid_type.%s.spent_mud" % g.MOD: "Spent Mud",
        "%s.recipe.shale_shaking" % g.MOD: "Shale Shaking",
        K + "drilling.bit": "Reaches %s m, %s m of wear left",
        K + "core_sampler.shallow_sweet": "Shallow oil at %s m: %s of %s buckets left",
        K + "core_sampler.shallow_sour": "Shallow sour oil at %s m: %s of %s buckets left",
        K + "core_sampler.shallow_none": "No shallow oil",
        K + "core_sampler.deep_sweet": "Deep reservoir at %s m, %s bar: %s of %s buckets left",
        K + "core_sampler.deep_sour": "Deep sour reservoir at %s m, %s bar: %s of %s buckets left",
        K + "core_sampler.deep_none": "No deep reservoir",
        K + "core_sampler.drilled": "Already drilled to %s m",
        K + "rotary_table.depth": "Depth: %s / %s m",
        K + "rotary_table.bit": "%s: %s m of wear left",
        K + "rotary_table.pipes": "Drill Pipe: %s",
        K + "rotary_table.mud": "Drilling Mud %s mB, Spent Mud %s mB (of %s)",
        K + "wellhead.drilled": "Drilled well: %s m",
        K + "wellhead.drilled_deep": "Drilled well: %s m, deep reservoir",
    }
    for status, text in (("idle", "Idle"), ("drilling", "Drilling"), ("slow", "Needs at least 32 RPM"),
                         ("no_derrick", "Needs 3 Derrick Masts stacked above"), ("no_oil", "No oil below this chunk"),
                         ("done", "Hole finished: case it, or swap in a Pumpjack"), ("no_bit", "Needs a Drill Bit"),
                         ("too_short", "Bit cannot reach deeper"), ("no_pipe", "Out of Drill Pipe"),
                         ("no_mud", "Out of Drilling Mud"), ("spent_full", "Spent Mud tank is full")):
        names[K + "rotary_table.status." + status] = text
    info = "%s.info.fluids." % g.MOD
    names[info + "core_sampler"] = (
        "Use on the ground to sample the chunk: shallow oil, deep reservoir, depths, pressure and how deep it has been "
        "drilled. 64 uses. About 1 chunk in 10 (1 in 4 in oil-rich biomes) has a deep reservoir of 300 to 1500 buckets "
        "at 80 to 220 m.")
    names[info + "rotary_table"] = (
        "Set it on a Wellhead where the Pumpjack would go, with 3 Derrick Masts stacked above, and drive it at 32 RPM or "
        "more (64 RPM drills 1 m/s). Insert a Drill Bit and Drill Pipe and pipe in Drilling Mud: each metre wears the bit "
        "by 1 and turns 25 mB of mud into Spent Mud, each pipe lasts 5 m. Bits reach 100, 160 or 220 m. A finished well "
        "keeps its depth: replace the table with a Pumpjack. A drilled well pumps 1.25x faster and gets 1.2x the oil "
        "from each bucket taken (boosts from mud, fracking and drilling are capped at 3.5x together). A well drilled into "
        "a deep reservoir pumps that first, once it is cased and perforated.")
    names[info + "shale_shaker"] = (
        "Screens 500 mB of Spent Mud back into 400 mB of Drilling Mud plus Drill Cuttings. Wash the cuttings with a fan "
        "for gravel and sand.")
    for block, summary, pairs in (
            ("rotary_table", "_Drills_ a deeper well from a _Wellhead_.",
             [("When powered with 3 Derrick Masts above", "Drills with a _Drill Bit_, _Drill Pipe_ and _Drilling Mud_.")]),
            ("derrick_mast", "Lattice tower section for the _Rotary Table_.", []),
            ("shale_shaker", "Screens _Spent Mud_ back into _Drilling Mud_.",
             [("When powered", "Also gives _Drill Cuttings_.")]),
            ("compressed_shale_shaker", "A _faster_ Shale Shaker with _bigger_ tanks.",
             [("When powered", "Needs 8x the stress.")])):
        names.update(g.tooltip(B + block, summary, *pairs))
    g.lang({**names, **extra})


if __name__ == "__main__":
    textures()
    models()
    recipes()
    lang(advancements())

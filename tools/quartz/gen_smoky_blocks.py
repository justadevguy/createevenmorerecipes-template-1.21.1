#!/usr/bin/env python3
"""Generates the Quartz stage Q5 (Smoky) assets: Heat Sight Glass, Thermocouple and Quartz Refractory Lining. Never hand-edit the output; rerun this.

Usage (from the repo root, needs Pillow):

    python3 tools/quartz/gen_smoky_blocks.py

Heat Sight Glass: a 12x12 graphite plate (the Pyrometer's palette) with a smoked-glass window; the flame inside grows with the
HEAT blockstate (0 none, 1 smouldering embers, 2 kindled, 3 seething, 4 ultra in purple). Faces of levels 1-4 are emissive.
Thermocouple: the mod's Cast Iron casing texture with a copper band (sides), a copper probe plate holding a smoky crystal (front,
the face that touches the host) and the casing's opening (back, where the shaft comes out).
Quartz Refractory Lining: the Refractory Lining with its buff bricks recoloured to the smoky quartz ramp, plus a sparkle.

Output (assets/createevenmorerecipes, data/createevenmorerecipes):
    textures/block/quartz/heat_sight_glass/{side,front_<level>}.png, textures/block/quartz/thermocouple/{side,front}.png,
    textures/item/quartz/{heat_sight_glass,quartz_refractory_lining}.png
    models/block/{heat_sight_glass_<level>,thermocouple}.json, models/item/{heat_sight_glass,thermocouple,quartz_refractory_lining}.json,
    blockstates/{heat_sight_glass,thermocouple}.json, loot_table/blocks/{heat_sight_glass,thermocouple}.json
"""

import json
import random
from pathlib import Path

from PIL import Image

ROOT = Path(__file__).resolve().parent.parent.parent
RES = ROOT / "src/main/resources"
ASSETS = RES / "assets/createevenmorerecipes"
DATA = RES / "data/createevenmorerecipes"
MOD = "createevenmorerecipes"

GRAPHITE = [(0x1E, 0x1F, 0x22), (0x3B, 0x3D, 0x42), (0x55, 0x58, 0x5E), (0x7A, 0x7E, 0x86)]
SMOKY = (0x5E, 0x52, 0x4B)
COPPER = [(0x7A, 0x42, 0x28), (0xB0, 0x66, 0x3C), (0xCF, 0x84, 0x56), (0xE8, 0xA6, 0x78)]

LEVELS = ["none", "smouldering", "kindled", "seething", "ultra"]
# Emissive block light of the front face per level (the plate glows from smouldering up).
GLOW_LIGHT = [0, 5, 10, 14, 15]

GLASS = (0x24, 0x1E, 0x1C)
GLASS_HIGHLIGHT = (0x4A, 0x40, 0x3B)
# (outer, core) flame colours per level, and how far the glass picks up their colour.
FLAME = [None,
         ((0x8C, 0x28, 0x14), (0xC8, 0x46, 0x19)),
         ((0xE6, 0x64, 0x14), (0xFF, 0xBE, 0x3C)),
         ((0xFF, 0x96, 0x1E), (0xFF, 0xEB, 0x96)),
         ((0x96, 0x46, 0xE6), (0xF0, 0xD2, 0xFF))]
TINT = [0.0, 0.08, 0.18, 0.30, 0.30]

FLAMES = [
    None,
    ["........",
     "........",
     "........",
     "........",
     "........",
     "...#.#..",
     "..##.##.",
     ".#######"],
    ["........",
     "........",
     "...#....",
     "...##...",
     "..####..",
     "..####..",
     ".######.",
     "..####.."],
    ["....#...",
     "...##...",
     "...###..",
     "..####..",
     ".#####..",
     ".######.",
     ".######.",
     "..####.."],
]
FLAMES.append(FLAMES[3])


def mix(a, b, f):
    return tuple(round(x + (y - x) * f) for x, y in zip(a, b))


def lerp_ramp(stops, t):
    t = max(0.0, min(1.0, t))
    for (p0, c0), (p1, c1) in zip(stops, stops[1:]):
        if t <= p1:
            return mix(c0, c1, (t - p0) / (p1 - p0) if p1 > p0 else 0.0)
    return stops[-1][1]


SMOKY_RAMP = [(0.0, (0x1C, 0x18, 0x16)), (0.72, SMOKY), (1.0, (0xE2, 0xD8, 0xCE))]


def write_json(path, data):
    path.parent.mkdir(parents=True, exist_ok=True)
    path.write_text(json.dumps(data, indent=2) + "\n")


def save(img, path):
    path.parent.mkdir(parents=True, exist_ok=True)
    img.save(path, optimize=False)


# ---------------------------------------------------------------------------------------------------------------------
# Heat Sight Glass
# ---------------------------------------------------------------------------------------------------------------------

def plate(img, lo, hi, rng):
    px = img.load()
    for y in range(lo, hi):
        for x in range(lo, hi):
            c = GRAPHITE[1] if rng.random() < 0.8 else GRAPHITE[2]
            if x == lo or y == lo:
                c = GRAPHITE[3]
            elif x == hi - 1 or y == hi - 1:
                c = GRAPHITE[0]
            px[x, y] = c + (255,)


def front(level, lo=2, hi=14):
    """The window face for one heat level. lo..hi is the plate in pixels (2..14 on a block texture, 0..16 for the item)."""
    img = Image.new("RGBA", (16, 16), (0, 0, 0, 0))
    plate(img, lo, hi, random.Random(91))
    px = img.load()
    size = hi - lo
    margin = round(size * 2 / 12)
    wx0, wx1 = lo + margin, hi - margin
    ww = wx1 - wx0
    flame = FLAMES[level]
    for y in range(wy0 := wx0, wx1):
        for x in range(wx0, wx1):
            u, v = x - wx0, y - wy0
            # glass: a darker rim, a lighter diagonal streak top-left, and the tint of the flame behind it
            c = GLASS
            if u == 0 or v == 0 or u == ww - 1 or v == ww - 1:
                c = mix(GLASS, (0, 0, 0), 0.5)
            elif (u + v) in (ww // 2 - 1, ww // 2):
                c = GLASS_HIGHLIGHT
            if level:
                tint = FLAME[level][0]
                c = mix(c, tint, TINT[level] * (0.4 + 0.6 * v / max(1, ww - 1)))
            if flame is not None:
                fu, fv = u * 8 // ww, v * 8 // ww
                if flame[fv][fu] == "#":
                    inside = all(0 <= fu + dx < 8 and 0 <= fv + dy < 8 and flame[fv + dy][fu + dx] == "#"
                                 for dx, dy in ((1, 0), (-1, 0), (0, 1), (0, -1)))
                    c = FLAME[level][1] if inside else FLAME[level][0]
            px[x, y] = c + (255,)
    if level == 4:
        # ultra: a couple of white sparks over the flame
        for fx, fy in ((2, 1), (5, 3)):
            x = wx0 + fx * ww // 8
            y = wx0 + fy * ww // 8
            if wx0 < x < wx1 - 1 and wx0 < y < wx1 - 1:
                px[x, y] = (255, 255, 255, 255)
    return img


def side():
    img = Image.new("RGBA", (16, 16))
    rng = random.Random(92)
    px = img.load()
    for y in range(16):
        for x in range(16):
            px[x, y] = (GRAPHITE[1] if rng.random() < 0.75 else GRAPHITE[2]) + (255,)
    return img


def sight_glass_model(level):
    face = {"uv": [2, 2, 14, 14], "texture": "#front"}
    if GLOW_LIGHT[level]:
        face["neoforge_data"] = {"block_light": GLOW_LIGHT[level], "sky_light": 0}
    return {
        "parent": "minecraft:block/block",
        "textures": {
            "particle": MOD + ":block/quartz/heat_sight_glass/side",
            "side": MOD + ":block/quartz/heat_sight_glass/side",
            "front": MOD + ":block/quartz/heat_sight_glass/front_" + LEVELS[level],
        },
        "elements": [{
            "from": [2, 2, 14],
            "to": [14, 14, 16],
            "faces": {
                "north": face,
                "south": {"uv": [2, 2, 14, 14], "texture": "#side", "cullface": "south"},
                "up": {"uv": [2, 14, 14, 16], "texture": "#side"},
                "down": {"uv": [2, 14, 14, 16], "texture": "#side"},
                "west": {"uv": [14, 2, 16, 14], "texture": "#side"},
                "east": {"uv": [0, 2, 2, 14], "texture": "#side"},
            },
        }],
    }


def facing_variants(model_for):
    variants = {}
    for facing, rot in (("north", {}), ("east", {"y": 90}), ("south", {"y": 180}), ("west", {"y": 270}),
                        ("up", {"x": 270}), ("down", {"x": 90})):
        for key, model in model_for(facing):
            variants["facing=%s%s" % (facing, key)] = dict({"model": model}, **rot)
    return variants


def loot(item_id):
    return {
        "type": "minecraft:block",
        "pools": [{
            "rolls": 1,
            "entries": [{"type": "minecraft:item", "name": MOD + ":" + item_id}],
            "conditions": [{"condition": "minecraft:survives_explosion"}],
        }],
    }


def gen_sight_glass():
    tex = ASSETS / "textures/block/quartz/heat_sight_glass"
    save(side(), tex / "side.png")
    for i, name in enumerate(LEVELS):
        save(front(i), tex / ("front_%s.png" % name))
        write_json(ASSETS / "models/block" / ("heat_sight_glass_%s.json" % name), sight_glass_model(i))
    save(front(3, 0, 16), ASSETS / "textures/item/quartz/heat_sight_glass.png")
    write_json(ASSETS / "models/item/heat_sight_glass.json",
               {"parent": "minecraft:item/generated", "textures": {"layer0": MOD + ":item/quartz/heat_sight_glass"}})
    write_json(ASSETS / "blockstates/heat_sight_glass.json", {"variants": facing_variants(
        lambda facing: [(",heat=%d" % i, MOD + ":block/heat_sight_glass_" + name) for i, name in enumerate(LEVELS)])})
    write_json(DATA / "loot_table/blocks/heat_sight_glass.json", loot("heat_sight_glass"))


# ---------------------------------------------------------------------------------------------------------------------
# Thermocouple
# ---------------------------------------------------------------------------------------------------------------------

def casing():
    return Image.open(ASSETS / "textures/block/cast_iron_casing.png").convert("RGBA")


def thermocouple_side():
    img = casing()
    px = img.load()
    # a copper band across the middle, riveted at both ends
    for x in range(16):
        px[x, 6] = COPPER[2] + (255,)
        px[x, 7] = COPPER[1] + (255,)
        px[x, 8] = COPPER[1] + (255,)
        px[x, 9] = COPPER[0] + (255,)
    for x in (1, 14):
        px[x, 7] = COPPER[3] + (255,)
    return img


def thermocouple_front():
    img = casing()
    px = img.load()
    # a copper probe plate (10x10) with bolts in the corners, holding a smoky crystal
    for y in range(3, 13):
        for x in range(3, 13):
            c = COPPER[1]
            if x == 3 or y == 3:
                c = COPPER[3]
            elif x == 12 or y == 12:
                c = COPPER[0]
            px[x, y] = c + (255,)
    for x, y in ((4, 4), (11, 4), (4, 11), (11, 11)):
        px[x, y] = COPPER[0] + (255,)
    # recessed dark well and the crystal diamond
    for y in range(5, 11):
        for x in range(5, 11):
            px[x, y] = (0x24, 0x1E, 0x1C, 255)
    diamond = [(7, 5), (8, 5), (6, 6), (7, 6), (8, 6), (9, 6), (5, 7), (6, 7), (7, 7), (8, 7), (9, 7), (10, 7),
               (5, 8), (6, 8), (7, 8), (8, 8), (9, 8), (10, 8), (6, 9), (7, 9), (8, 9), (9, 9), (7, 10), (8, 10)]
    for x, y in diamond:
        t = 0.35 + 0.1 * (y - 5) - 0.04 * (x - 5)
        px[x, y] = lerp_ramp(SMOKY_RAMP, t) + (255,)
    px[7, 6] = (0xE2, 0xD8, 0xCE, 255)
    px[6, 7] = (0xC8, 0xBC, 0xB0, 255)
    return img


def gen_thermocouple():
    tex = ASSETS / "textures/block/quartz/thermocouple"
    save(thermocouple_side(), tex / "side.png")
    save(thermocouple_front(), tex / "front.png")
    write_json(ASSETS / "models/block/thermocouple.json", {
        "parent": "minecraft:block/cube",
        "textures": {
            "particle": MOD + ":block/quartz/thermocouple/side",
            "north": MOD + ":block/quartz/thermocouple/front",
            "south": MOD + ":block/cast_iron_casing_opening",
            "east": MOD + ":block/quartz/thermocouple/side",
            "west": MOD + ":block/quartz/thermocouple/side",
            "up": MOD + ":block/quartz/thermocouple/side",
            "down": MOD + ":block/quartz/thermocouple/side",
        },
    })
    write_json(ASSETS / "models/item/thermocouple.json", {"parent": MOD + ":block/thermocouple"})
    write_json(ASSETS / "blockstates/thermocouple.json", {"variants": facing_variants(
        lambda facing: [("", MOD + ":block/thermocouple")])})
    write_json(DATA / "loot_table/blocks/thermocouple.json", loot("thermocouple"))


# ---------------------------------------------------------------------------------------------------------------------
# Quartz Refractory Lining
# ---------------------------------------------------------------------------------------------------------------------

def quartz_lining():
    img = Image.open(ASSETS / "textures/item/refractory_lining.png").convert("RGBA")
    px = img.load()
    lums = []
    for y in range(16):
        for x in range(16):
            r, g, b, a = px[x, y]
            if a and r - b > 14:
                lums.append((0.299 * r + 0.587 * g + 0.114 * b, x, y))
    if lums:
        lo = min(l for l, _, _ in lums)
        hi = max(l for l, _, _ in lums)
        for l, x, y in lums:
            t = (l - lo) / (hi - lo) if hi > lo else 0.5
            px[x, y] = lerp_ramp(SMOKY_RAMP, 0.35 + 0.6 * t) + (255,)
    # a sparkle on the brightest brick
    if lums:
        _, bx, by = max(lums)
        px[bx, by] = (255, 255, 255, 255)
    return img


def gen_lining():
    save(quartz_lining(), ASSETS / "textures/item/quartz/quartz_refractory_lining.png")
    write_json(ASSETS / "models/item/quartz_refractory_lining.json",
               {"parent": "minecraft:item/generated", "textures": {"layer0": MOD + ":item/quartz/quartz_refractory_lining"}})


def main():
    gen_sight_glass()
    gen_thermocouple()
    gen_lining()


if __name__ == "__main__":
    main()

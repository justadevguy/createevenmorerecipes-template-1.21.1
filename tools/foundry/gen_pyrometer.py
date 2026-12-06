#!/usr/bin/env python3
"""Generates the Pyrometer textures, models, blockstate and loot table (Foundry stage F10). Never hand-edit the output; rerun this.

Usage (from the repo root, needs Pillow):

    python3 tools/foundry/gen_pyrometer.py

A 12x12 graphite cast iron plate (spec ramp) with a round cream dial in a metal rim. A coloured arc (blue -> yellow -> white)
runs round the dial and a red needle points at the middle of the current temperature band (the BAND blockstate value 0..4 =
cold, warm, hot, blasting, white_hot). A lamp in the lower-right corner glows from Hot upwards (emissive model faces).
Output (assets/createevenmorerecipes, data/createevenmorerecipes):
    textures/block/pyrometer/{side,front_<band>}.png, textures/item/pyrometer.png
    models/block/pyrometer_<band>.json, models/item/pyrometer.json, blockstates/pyrometer.json, loot_table/blocks/pyrometer.json
"""

import json
import math
import random
from pathlib import Path

from PIL import Image

ROOT = Path(__file__).resolve().parent.parent.parent
ASSETS = ROOT / "src/main/resources/assets/createevenmorerecipes"
DATA = ROOT / "src/main/resources/data/createevenmorerecipes"

GRAPHITE = [(0x1E, 0x1F, 0x22), (0x3B, 0x3D, 0x42), (0x55, 0x58, 0x5E), (0x7A, 0x7E, 0x86)]
FACE = (0xD9, 0xCE, 0xAC)
FACE_SHADE = (0xC4, 0xB8, 0x94)
NEEDLE = (0xB3, 0x1B, 0x1B)

BANDS = ["cold", "warm", "hot", "blasting", "white_hot"]
# Temperature the needle points at per band (middle of the band; MAX 1700, see Temperature.java).
BAND_TEMPS = [200, 600, 950, 1250, 1550]
MAX_TEMP = 1700
# Arc colour stops (fraction of the scale, colour): blue -> cyan -> yellow -> orange -> white.
ARC = [(0.0, (0x2F, 0x5F, 0xE0)), (0.3, (0x35, 0xB5, 0xD6)), (0.55, (0xF2, 0xD0, 0x2E)),
       (0.8, (0xF0, 0x7A, 0x1A)), (1.0, (0xFF, 0xFF, 0xFF))]
LAMP = {"cold": (0x2A, 0x2A, 0x2E), "warm": (0x4A, 0x32, 0x20), "hot": (0xFF, 0x9A, 0x2A),
        "blasting": (0xFF, 0xD0, 0x4D), "white_hot": (0xFF, 0xFF, 0xF0)}
GLOWING = {"hot", "blasting", "white_hot"}


def lerp(a, b, t):
    return tuple(round(a[i] + (b[i] - a[i]) * t) for i in range(3))


def arc_colour(frac):
    for (f0, c0), (f1, c1) in zip(ARC, ARC[1:]):
        if f0 <= frac <= f1:
            return lerp(c0, c1, (frac - f0) / (f1 - f0))
    return ARC[-1][1]


def angle_of(frac):
    """Dial angle in degrees: 225 (lower left) at 0, sweeping clockwise over the top to -45 (lower right) at 1."""
    return 225.0 - 270.0 * frac


def plate(img, lo, hi, rng):
    """Bevelled graphite plate over the pixel square lo..hi-1."""
    px = img.load()
    for y in range(lo, hi):
        for x in range(lo, hi):
            c = GRAPHITE[1] if rng.random() < 0.8 else GRAPHITE[2]
            if x == lo or y == lo:
                c = GRAPHITE[3]
            elif x == hi - 1 or y == hi - 1:
                c = GRAPHITE[0]
            px[x, y] = c + (255,)


def dial(band, lo=2, hi=14, size=16):
    """The front face for one band. lo..hi is the plate in pixels (2..14 on a block texture, 0..16 for the item)."""
    img = Image.new("RGBA", (size, size), (0, 0, 0, 0))
    rng = random.Random(77)
    plate(img, lo, hi, rng)
    px = img.load()
    s = (hi - lo) / 12.0
    cx = cy = (lo + hi) / 2.0
    for y in range(lo, hi):
        for x in range(lo, hi):
            dx, dy = (x + 0.5 - cx) / s, (y + 0.5 - cy) / s
            d = math.hypot(dx, dy)
            if d < 4.5:
                px[x, y] = (FACE if (dx + dy) < 1.5 else FACE_SHADE) + (255,)
            elif d < 5.4:
                px[x, y] = (GRAPHITE[3] if (dx + dy) < 0 else GRAPHITE[2]) + (255,)
            if 3.3 <= d < 4.4 and d < 4.5:
                theta = math.degrees(math.atan2(-dy, dx)) % 360.0
                frac = ((225.0 - theta) % 360.0) / 270.0
                if frac <= 1.0:
                    px[x, y] = arc_colour(frac) + (255,)
    # needle: pivot in the middle, tip 3.6 px (scaled) out
    ang = math.radians(angle_of(BAND_TEMPS[BANDS.index(band)] / MAX_TEMP))
    steps = 24
    for i in range(steps + 1):
        r = 3.6 * s * i / steps
        x = int(math.floor(cx + math.cos(ang) * r))
        y = int(math.floor(cy - math.sin(ang) * r))
        if lo <= x < hi and lo <= y < hi:
            px[x, y] = NEEDLE + (255,)
    for ox in (-1, 0):
        for oy in (-1, 0):
            px[int(cx) + ox, int(cy) + oy] = GRAPHITE[1] + (255,)
    # lamp in the lower-right corner of the plate
    lamp = LAMP[band]
    lx, ly = hi - 3, hi - 3
    for ox in range(2 if s > 1 else 1):
        for oy in range(2 if s > 1 else 1):
            px[lx + ox + (1 if s > 1 else 0), ly + oy + (1 if s > 1 else 0)] = lamp + (255,)
    return img


def side():
    img = Image.new("RGBA", (16, 16))
    rng = random.Random(78)
    px = img.load()
    for y in range(16):
        for x in range(16):
            px[x, y] = (GRAPHITE[1] if rng.random() < 0.75 else GRAPHITE[2]) + (255,)
    return img


def write_json(path, data):
    path.parent.mkdir(parents=True, exist_ok=True)
    path.write_text(json.dumps(data, indent=2) + "\n")


def model(band):
    front = {"uv": [2, 2, 14, 14], "texture": "#front"}
    if band in GLOWING:
        front["neoforge_data"] = {"block_light": 12, "sky_light": 0}
    return {
        "parent": "minecraft:block/block",
        "textures": {
            "particle": "createevenmorerecipes:block/pyrometer/side",
            "side": "createevenmorerecipes:block/pyrometer/side",
            "front": "createevenmorerecipes:block/pyrometer/front_" + band,
        },
        "elements": [{
            "from": [2, 2, 14],
            "to": [14, 14, 16],
            "faces": {
                "north": front,
                "south": {"uv": [2, 2, 14, 14], "texture": "#side", "cullface": "south"},
                "up": {"uv": [2, 14, 14, 16], "texture": "#side"},
                "down": {"uv": [2, 14, 14, 16], "texture": "#side"},
                "west": {"uv": [14, 2, 16, 14], "texture": "#side"},
                "east": {"uv": [0, 2, 2, 14], "texture": "#side"},
            },
        }],
    }


def main():
    tex = ASSETS / "textures/block/pyrometer"
    tex.mkdir(parents=True, exist_ok=True)
    side().save(tex / "side.png", optimize=False)
    for band in BANDS:
        dial(band).save(tex / ("front_%s.png" % band), optimize=False)
        write_json(ASSETS / "models/block" / ("pyrometer_%s.json" % band), model(band))
    item = ASSETS / "textures/item"
    item.mkdir(parents=True, exist_ok=True)
    dial("hot", 0, 16).save(item / "pyrometer.png", optimize=False)
    write_json(ASSETS / "models/item/pyrometer.json",
               {"parent": "minecraft:item/generated", "textures": {"layer0": "createevenmorerecipes:item/pyrometer"}})

    variants = {}
    for facing, rot in (("north", {}), ("east", {"y": 90}), ("south", {"y": 180}), ("west", {"y": 270}),
                        ("up", {"x": 270}), ("down", {"x": 90})):
        for i, band in enumerate(BANDS):
            variants["facing=%s,band=%d" % (facing, i)] = dict(
                {"model": "createevenmorerecipes:block/pyrometer_" + band}, **rot)
    write_json(ASSETS / "blockstates/pyrometer.json", {"variants": variants})

    write_json(DATA / "loot_table/blocks/pyrometer.json", {
        "type": "minecraft:block",
        "pools": [{
            "rolls": 1,
            "entries": [{"type": "minecraft:item", "name": "createevenmorerecipes:pyrometer"}],
            "conditions": [{"condition": "minecraft:survives_explosion"}],
        }],
    })


if __name__ == "__main__":
    main()

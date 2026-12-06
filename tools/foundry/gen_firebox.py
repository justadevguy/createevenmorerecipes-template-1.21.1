#!/usr/bin/env python3
"""Generates the Coke Firebox textures, models and blockstate (Foundry stage F3). Never hand-edit the output; rerun this.

Usage (from the repo root, needs Pillow):

    python3 tools/foundry/gen_firebox.py

A firebrick box (buff ramp) with a cast iron (graphite ramp) door on the front. The door has a grate window that glows:
unlit (dark), lit (orange, KINDLED) and seething (blue-white, SEETHING). The top is a cast iron grate over the same glow.
Output (assets/createevenmorerecipes):
    textures/block/coke_firebox/{side,front,front_lit,front_seething,top,top_lit,top_seething}.png
    models/block/coke_firebox{,_lit,_seething}.json, models/item/coke_firebox.json, blockstates/coke_firebox.json
"""

import json
import random
from pathlib import Path

from PIL import Image

ROOT = Path(__file__).resolve().parent.parent.parent
ASSETS = ROOT / "src/main/resources/assets/createevenmorerecipes"
TEX = ASSETS / "textures/block/coke_firebox"

BRICK = [(0x8C, 0x6A, 0x45), (0xB8, 0x93, 0x5F), (0xD9, 0xBE, 0x8A), (0xEB, 0xD9, 0xAE)]
MORTAR = (0x6E, 0x5A, 0x44)
GRAPHITE = [(0x1E, 0x1F, 0x22), (0x3B, 0x3D, 0x42), (0x55, 0x58, 0x5E), (0x7A, 0x7E, 0x86)]

# Glow behind the grate, top to bottom, per state (None = unlit: nearly black with a hint of warm ash).
GLOW = {
    "unlit": [(0x12, 0x10, 0x0F), (0x1B, 0x16, 0x13)],
    "lit": [(0xFF, 0x7A, 0x1A), (0xFF, 0xC0, 0x4D)],
    "seething": [(0x8F, 0xCF, 0xFF), (0xF4, 0xFB, 0xFF)],
}


def glow(state, t):
    """Colour of the glow at height t (0 top .. 1 bottom)."""
    a, b = GLOW[state]
    return tuple(round(a[i] + (b[i] - a[i]) * t) for i in range(3))


def bricks(img, x0=0, y0=0, x1=16, y1=16):
    """Firebrick courses (3 px bricks, 1 px mortar, half-brick offset) over a region. Deterministic."""
    rng = random.Random(33)
    px = img.load()
    shades = {}
    for y in range(y0, y1):
        for x in range(x0, x1):
            row = y // 4
            off = 4 if row % 2 else 0
            if y % 4 == 3 or (x + off) % 8 == 7:
                px[x, y] = MORTAR + (255,)
                continue
            key = (row, (x + off) // 8)
            if key not in shades:
                shades[key] = rng.choice([1, 1, 2])
            s = shades[key]
            if y % 4 == 0:
                s = min(3, s + 1)  # lit top edge
            elif y % 4 == 2:
                s = max(0, s - 1)  # shaded lower edge
            px[x, y] = BRICK[s] + (255,)


def side():
    img = Image.new("RGBA", (16, 16))
    bricks(img)
    return img


def grate_pixels(img, state, x0, y0, x1, y1, vertical=True):
    """Fills a rectangle with bars over the glow."""
    px = img.load()
    h = max(1, y1 - y0)
    for y in range(y0, y1):
        for x in range(x0, x1):
            k = (x - x0) if vertical else (y - y0)
            if k % 3 == 0:
                px[x, y] = GRAPHITE[2] + (255,)
            else:
                px[x, y] = glow(state, (y - y0) / h) + (255,)
    # frame around the opening
    for x in range(x0 - 1, x1 + 1):
        px[x, y0 - 1] = GRAPHITE[0] + (255,)
        px[x, y1] = GRAPHITE[3] + (255,)
    for y in range(y0 - 1, y1 + 1):
        px[x0 - 1, y] = GRAPHITE[0] + (255,)
        px[x1, y] = GRAPHITE[3] + (255,)


def front(state):
    img = side()
    px = img.load()
    # cast iron door x1..14, y1..10 with bevel
    for y in range(1, 11):
        for x in range(1, 15):
            px[x, y] = GRAPHITE[1] + (255,)
    for x in range(1, 15):
        px[x, 1] = GRAPHITE[3] + (255,)
        px[x, 10] = GRAPHITE[0] + (255,)
    for y in range(1, 11):
        px[1, y] = GRAPHITE[3] + (255,)
        px[14, y] = GRAPHITE[0] + (255,)
    # rivets
    for rx, ry in ((2, 2), (13, 2), (2, 9), (13, 9)):
        px[rx, ry] = GRAPHITE[2] + (255,)
    # hinge on the left, handle on the right
    for y in (4, 7):
        px[2, y] = GRAPHITE[0] + (255,)
        px[3, y] = GRAPHITE[0] + (255,)
    for y in (4, 5, 6):
        px[13, y] = GRAPHITE[3] + (255,)
    px[12, 4] = GRAPHITE[3] + (255,)
    px[12, 6] = GRAPHITE[3] + (255,)
    # grate window x4..11, y3..8
    grate_pixels(img, state, 4, 3, 12, 8)
    # ash vent under the door: y12..13 slits
    for x in range(3, 13):
        for y in (12, 13):
            if x % 2 == 0:
                px[x, y] = GRAPHITE[0] + (255,)
            else:
                dim = glow(state, 1.0) if state != "unlit" else GLOW["unlit"][0]
                px[x, y] = (tuple(c // 2 for c in dim) if state != "unlit" else dim) + (255,)
    return img


def top(state):
    img = Image.new("RGBA", (16, 16))
    bricks(img)
    px = img.load()
    # 2 px graphite rim, grate inside x3..12
    for y in range(1, 15):
        for x in range(1, 15):
            px[x, y] = GRAPHITE[1] + (255,)
    for i in range(1, 15):
        px[i, 1] = GRAPHITE[3] + (255,)
        px[1, i] = GRAPHITE[3] + (255,)
        px[i, 14] = GRAPHITE[0] + (255,)
        px[14, i] = GRAPHITE[0] + (255,)
    grate_pixels(img, state, 3, 3, 13, 13)
    return img


def write_json(path, data):
    path.parent.mkdir(parents=True, exist_ok=True)
    path.write_text(json.dumps(data, indent=2) + "\n")


def model(state):
    suffix = {"unlit": "", "lit": "_lit", "seething": "_seething"}[state]
    glowing = state != "unlit"

    def face(texture, cull, emissive=False):
        f = {"uv": [0, 0, 16, 16], "texture": "#" + texture, "cullface": cull}
        if emissive:
            f["neoforge_data"] = {"block_light": 15, "sky_light": 15}
        return f

    return {
        "textures": {
            "particle": "createevenmorerecipes:block/coke_firebox/side",
            "side": "createevenmorerecipes:block/coke_firebox/side",
            "front": "createevenmorerecipes:block/coke_firebox/front" + suffix,
            "top": "createevenmorerecipes:block/coke_firebox/top" + suffix,
        },
        "elements": [{
            "from": [0, 0, 0],
            "to": [16, 16, 16],
            "faces": {
                "down": face("side", "down"),
                "up": face("top", "up", glowing),
                "north": face("front", "north", glowing),
                "south": face("side", "south"),
                "west": face("side", "west"),
                "east": face("side", "east"),
            },
        }],
    }, suffix


def main():
    TEX.mkdir(parents=True, exist_ok=True)
    side().save(TEX / "side.png", optimize=False)
    for state in GLOW:
        suffix = {"unlit": "", "lit": "_lit", "seething": "_seething"}[state]
        front(state).save(TEX / ("front%s.png" % suffix), optimize=False)
        top(state).save(TEX / ("top%s.png" % suffix), optimize=False)
        data, suffix = model(state)
        write_json(ASSETS / "models/block" / ("coke_firebox%s.json" % suffix), data)
    write_json(ASSETS / "models/item/coke_firebox.json", {"parent": "createevenmorerecipes:block/coke_firebox"})

    # blockstate: facing (the door side) x blaze (none / smouldering / fading -> unlit, kindled -> lit, seething)
    models = {"none": "coke_firebox", "smouldering": "coke_firebox", "fading": "coke_firebox",
              "kindled": "coke_firebox_lit", "seething": "coke_firebox_seething"}
    variants = {}
    for facing, y in (("north", 0), ("east", 90), ("south", 180), ("west", 270)):
        for blaze, name in models.items():
            v = {"model": "createevenmorerecipes:block/" + name}
            if y:
                v["y"] = y
            variants["facing=%s,blaze=%s" % (facing, blaze)] = v
    write_json(ASSETS / "blockstates/coke_firebox.json", {"variants": variants})


if __name__ == "__main__":
    main()

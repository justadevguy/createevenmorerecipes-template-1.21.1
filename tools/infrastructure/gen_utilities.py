#!/usr/bin/env python3
"""Generates the textures, models, item models and blockstates of Infrastructure stage I5 (Cast Iron Utilities):
Floor Drain, Cast Iron Anvil, Incinerator, Steam Vent. Never hand-edit the output; rerun this.

Usage (from the repo root, needs Pillow):

    python3 tools/infrastructure/gen_utilities.py

Output (assets/createevenmorerecipes):
    textures/block/infrastructure/{floor_drain_side,floor_drain_top,cast_iron_anvil_body,cast_iron_anvil_top,
        incinerator_side,incinerator_side_lit,incinerator_top,incinerator_top_lit,
        steam_vent_side,steam_vent_top,steam_vent_top_active}.png
    models/block/{floor_drain,cast_iron_anvil,incinerator,incinerator_lit,steam_vent,steam_vent_active}.json
    models/item/<the four ids>.json, blockstates/<the four ids>.json
Loot tables, tags and lang are hand-written.
"""

import json
import random
from pathlib import Path

from PIL import Image

ROOT = Path(__file__).resolve().parent.parent.parent
ASSETS = ROOT / "src/main/resources/assets/createevenmorerecipes"
TEX = ASSETS / "textures/block/infrastructure"
NS = "createevenmorerecipes:block/infrastructure/"

CAST = [(0x1E, 0x1F, 0x22), (0x3B, 0x3D, 0x42), (0x55, 0x58, 0x5E), (0x7A, 0x7E, 0x86)]
BRONZE = [(0x5D, 0x33, 0x0F), (0x75, 0x41, 0x12), (0xA4, 0x59, 0x16), (0xD6, 0x94, 0x5A), (0xD5, 0xB0, 0x8F)]
GLOW = [(0xFF, 0x7A, 0x1A), (0xFF, 0xC0, 0x4D)]
STEAM = [(0xC8, 0xD4, 0xDC), (0xF2, 0xF7, 0xFA)]


def rgba(c):
    return tuple(c) + (255,)


def plate(ramp, seed, rivets=True):
    """A riveted metal plate: bevelled edge, speckled face."""
    rng = random.Random(seed)
    img = Image.new("RGBA", (16, 16))
    px = img.load()
    for y in range(16):
        for x in range(16):
            px[x, y] = rgba(ramp[1] if rng.random() < 0.7 else ramp[2])
    for i in range(16):
        px[i, 0] = rgba(ramp[3] if len(ramp) == 4 else ramp[4])
        px[0, i] = rgba(ramp[3] if len(ramp) == 4 else ramp[4])
        px[i, 15] = rgba(ramp[0])
        px[15, i] = rgba(ramp[0])
    if rivets:
        for x, y in ((2, 2), (13, 2), (2, 13), (13, 13)):
            px[x, y] = rgba(ramp[-1] if len(ramp) == 4 else ramp[3])
            px[x + (1 if x < 8 else -1), y + (1 if y < 8 else -1)] = rgba(ramp[0])
    return img


def grate(ramp, seed, behind, x0=2, y0=2, x1=14, y1=14):
    """A plate with a bar grate in the middle; `behind` is the colour seen through the slots (or a function of y)."""
    img = plate(ramp, seed, rivets=False)
    px = img.load()
    hi = ramp[3] if len(ramp) == 4 else ramp[4]
    for y in range(y0, y1):
        for x in range(x0, x1):
            if (x - x0) % 3 == 2:
                px[x, y] = rgba(ramp[2])
                px[x, y] = rgba(hi if y == y0 else ramp[2])
            else:
                col = behind(y) if callable(behind) else behind
                px[x, y] = rgba(col)
    for x in range(x0 - 1, x1 + 1):
        px[x, y0 - 1] = rgba(ramp[0])
        px[x, y1] = rgba(hi)
    for y in range(y0 - 1, y1 + 1):
        px[x0 - 1, y] = rgba(ramp[0])
        px[x1, y] = rgba(hi)
    return img


def mix(a, b, t):
    return tuple(round(a[i] + (b[i] - a[i]) * t) for i in range(3))


def floor_drain_side():
    img = plate(CAST, 11)
    px = img.load()
    # a row of drain slits under the top edge
    for x in range(3, 13):
        if x % 2 == 1:
            px[x, 4] = rgba(CAST[0])
            px[x, 5] = rgba(CAST[0])
    return img


def floor_drain_top():
    return grate(CAST, 12, CAST[0], 2, 2, 14, 14)


def anvil_body():
    """Same layout as the vanilla anvil texture: base rows at the bottom, waist in the middle, the top slab above."""
    rng = random.Random(21)
    img = Image.new("RGBA", (16, 16))
    px = img.load()
    for y in range(16):
        for x in range(16):
            t = 1 if y < 6 else 2
            c = CAST[t] if rng.random() < 0.65 else CAST[min(3, t + 1)] if rng.random() < 0.5 else CAST[t - 1]
            px[x, y] = rgba(c)
    for x in range(16):
        px[x, 0] = rgba(CAST[3])
        px[x, 6] = rgba(CAST[3])
        px[x, 7] = rgba(CAST[0])
        px[x, 11] = rgba(CAST[3])
        px[x, 15] = rgba(CAST[0])
    for y in range(16):
        px[0, y] = rgba(CAST[0])
    return img


def anvil_top():
    rng = random.Random(22)
    img = Image.new("RGBA", (16, 16))
    px = img.load()
    for y in range(16):
        for x in range(16):
            px[x, y] = rgba(CAST[2] if rng.random() < 0.75 else CAST[3])
    for y in range(16):
        for x in (3, 12):
            px[x, y] = rgba(CAST[3])
        for x in (4, 11):
            px[x, y] = rgba(CAST[1])
    for x in range(3, 13):
        px[x, 0] = rgba(CAST[3])
        px[x, 15] = rgba(CAST[1])
    # the work-face groove
    for x in range(6, 10):
        for y in range(3, 13):
            px[x, y] = rgba(CAST[1] if x in (6, 9) else CAST[0])
    return img


def incinerator_side(lit):
    img = plate(CAST, 31)
    px = img.load()
    # a wide ash door at the bottom with vent slits
    for y in range(9, 14):
        for x in range(3, 13):
            px[x, y] = rgba(CAST[0])
    for x in range(3, 13):
        px[x, 8] = rgba(CAST[3])
        px[x, 14] = rgba(CAST[3])
    for x in range(4, 12, 2):
        for y in range(10, 13):
            px[x, y] = rgba(mix(GLOW[0], GLOW[1], (y - 10) / 2) if lit else CAST[1])
    # a heat mark (scorch) under the rim
    for x in range(2, 14):
        px[x, 3] = rgba(CAST[0] if not lit else mix(CAST[0], GLOW[0], 0.35))
    return img


def incinerator_top(lit):
    behind = (lambda y: mix(GLOW[0], GLOW[1], (y - 2) / 12)) if lit else CAST[0]
    return grate(CAST, 32, behind, 2, 2, 14, 14)


def vent_side():
    img = plate(BRONZE, 41)
    px = img.load()
    # a pipe band around the middle
    for x in range(1, 15):
        px[x, 6] = rgba(BRONZE[4])
        px[x, 7] = rgba(BRONZE[3])
        px[x, 8] = rgba(BRONZE[2])
        px[x, 9] = rgba(BRONZE[0])
    for y in range(6, 10):
        for x in (1, 14):
            px[x, y] = rgba(BRONZE[0])
    return img


def vent_top(active):
    behind = (lambda y: mix(STEAM[0], STEAM[1], (y - 2) / 12)) if active else BRONZE[0]
    return grate(BRONZE, 42, behind, 2, 2, 14, 14)


def write_json(path, data):
    path.parent.mkdir(parents=True, exist_ok=True)
    path.write_text(json.dumps(data, indent=2) + "\n")


def cube(textures, emissive=(), parent_particle="side"):
    """A full cube; `textures` maps down/up/side to a texture key's file; faces in `emissive` glow."""
    def face(key, cull, name):
        f = {"uv": [0, 0, 16, 16], "texture": "#" + key, "cullface": cull}
        if name in emissive:
            f["neoforge_data"] = {"block_light": 15, "sky_light": 15}
        return f

    return {
        "textures": dict(textures, particle=textures[parent_particle]),
        "elements": [{
            "from": [0, 0, 0],
            "to": [16, 16, 16],
            "faces": {
                "down": face("side", "down", "side"),
                "up": face("top", "up", "top"),
                "north": face("side", "north", "side"),
                "south": face("side", "south", "side"),
                "west": face("side", "west", "side"),
                "east": face("side", "east", "side"),
            },
        }],
    }


def main():
    TEX.mkdir(parents=True, exist_ok=True)
    images = {
        "floor_drain_side": floor_drain_side(), "floor_drain_top": floor_drain_top(),
        "cast_iron_anvil_body": anvil_body(), "cast_iron_anvil_top": anvil_top(),
        "incinerator_side": incinerator_side(False), "incinerator_side_lit": incinerator_side(True),
        "incinerator_top": incinerator_top(False), "incinerator_top_lit": incinerator_top(True),
        "steam_vent_side": vent_side(), "steam_vent_top": vent_top(False), "steam_vent_top_active": vent_top(True),
    }
    for name, img in images.items():
        img.save(TEX / (name + ".png"), optimize=False)

    models = ASSETS / "models/block"
    write_json(models / "floor_drain.json", cube({"side": NS + "floor_drain_side", "top": NS + "floor_drain_top"}))
    write_json(models / "incinerator.json", cube({"side": NS + "incinerator_side", "top": NS + "incinerator_top"}))
    write_json(models / "incinerator_lit.json",
               cube({"side": NS + "incinerator_side_lit", "top": NS + "incinerator_top_lit"}, emissive=("top",)))
    write_json(models / "steam_vent.json", cube({"side": NS + "steam_vent_side", "top": NS + "steam_vent_top"}))
    write_json(models / "steam_vent_active.json",
               cube({"side": NS + "steam_vent_side", "top": NS + "steam_vent_top_active"}))
    write_json(models / "cast_iron_anvil.json", {
        "parent": "minecraft:block/template_anvil",
        "textures": {"particle": NS + "cast_iron_anvil_body", "body": NS + "cast_iron_anvil_body",
                     "top": NS + "cast_iron_anvil_top"},
    })

    for block in ("floor_drain", "cast_iron_anvil", "incinerator", "steam_vent"):
        write_json(ASSETS / "models/item" / (block + ".json"),
                   {"parent": "createevenmorerecipes:block/" + block})

    def model(name, y=0):
        v = {"model": "createevenmorerecipes:block/" + name}
        if y:
            v["y"] = y
        return v

    write_json(ASSETS / "blockstates/floor_drain.json", {"variants": {"": model("floor_drain")}})
    write_json(ASSETS / "blockstates/steam_vent.json", {"variants": {
        "active=false": model("steam_vent"), "active=true": model("steam_vent_active")}})
    # same rotations as the vanilla anvil blockstate
    write_json(ASSETS / "blockstates/cast_iron_anvil.json", {"variants": {
        "facing=south": model("cast_iron_anvil"), "facing=west": model("cast_iron_anvil", 90),
        "facing=north": model("cast_iron_anvil", 180), "facing=east": model("cast_iron_anvil", 270)}})
    variants = {}
    for blaze, name in (("none", "incinerator"), ("smouldering", "incinerator"), ("fading", "incinerator"),
                        ("kindled", "incinerator_lit"), ("seething", "incinerator_lit")):
        variants["blaze=" + blaze] = model(name)
    write_json(ASSETS / "blockstates/incinerator.json", {"variants": variants})


if __name__ == "__main__":
    main()

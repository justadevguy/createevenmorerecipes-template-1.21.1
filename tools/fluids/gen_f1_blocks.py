#!/usr/bin/env python3
"""Generates the Fluid Expansion F1b assets (Pipe Heater and Cold Plate). Never hand-edit them.

Usage (from the repo root, needs Pillow):

    python3 tools/fluids/gen_f1_blocks.py

Owns (all under src/main/resources/ ):
  assets/createevenmorerecipes/textures/block/pipe_heater/{side,side_lit,end,tube}.png: Cast Iron graphite ramp (the
      ramp of tools/foundry/gen_fluid_tier_textures.py) with rivets; the side has a firebox window, glowing when lit
  assets/createevenmorerecipes/textures/block/cold_plate/{none,chilled,frozen,cryogenic,absolute}.png: a steel plate with three
      vent slots whose colour and frost grow with the cold level
  assets/createevenmorerecipes/models/block/pipe_heater/{unlit,lit}.json, models/block/cold_plate/<level>.json,
      models/item/{pipe_heater,cold_plate}.json, blockstates/{pipe_heater,cold_plate}.json
  data/createevenmorerecipes/loot_table/blocks/{pipe_heater,cold_plate}.json

No random: noise comes from hashes, so a rerun leaves git status clean.
"""

import hashlib
import json
from pathlib import Path

from PIL import Image

ROOT = Path(__file__).resolve().parent.parent.parent
ASSETS = ROOT / "src/main/resources/assets/createevenmorerecipes"
DATA = ROOT / "src/main/resources/data/createevenmorerecipes"
MOD = "createevenmorerecipes"

# Cast Iron graphite ramp (Foundry tier textures) and a bluish steel ramp.
GRAPHITE = [(0.0, (0x1E, 0x1F, 0x22)), (1 / 3, (0x3B, 0x3D, 0x42)), (2 / 3, (0x55, 0x58, 0x5E)), (1.0, (0x7A, 0x7E, 0x86))]
STEEL = [(0.0, (0x2A, 0x2E, 0x36)), (0.4, (0x4A, 0x50, 0x5C)), (0.75, (0x6C, 0x74, 0x84)), (1.0, (0x9A, 0xA4, 0xB4))]


def h(*parts):
    return hashlib.sha256("|".join(str(p) for p in parts).encode()).digest()


def noise(name, x, y):
    return h(name, x, y)[0] / 255.0


def ramp(r, t):
    t = max(0.0, min(1.0, t))
    for (p0, c0), (p1, c1) in zip(r, r[1:]):
        if t <= p1:
            f = (t - p0) / (p1 - p0)
            return tuple(round(a + (b - a) * f) for a, b in zip(c0, c1))
    return r[-1][1]


def mix(a, b, f):
    return tuple(round(x + (y - x) * f) for x, y in zip(a, b))


def plate(name, r, size=16):
    """A bevelled, speckled metal plate in the ramp, with rivets in the four corners."""
    img = Image.new("RGBA", (size, size))
    px = img.load()
    for y in range(size):
        for x in range(size):
            t = 0.45 + (noise(name, x, y) - 0.5) * 0.18
            edge = min(x, y, size - 1 - x, size - 1 - y)
            if edge == 0:
                t = 0.22 + (noise(name, x, y) - 0.5) * 0.08
            elif edge == 1:
                t += 0.14 if (x == 1 or y == 1) and x + y < size else -0.08
            px[x, y] = ramp(r, t) + (255,)
    for cx, cy in ((3, 3), (size - 4, 3), (3, size - 4), (size - 4, size - 4)):
        px[cx, cy] = ramp(r, 0.95) + (255,)
        px[cx + 1, cy + 1] = ramp(r, 0.12) + (255,)
    return img


# ---- Pipe Heater ------------------------------------------------------------------------------------------------------

def pipe_heater_side(lit):
    img = plate("heater_side", GRAPHITE)
    px = img.load()
    x0, x1, y0, y1 = 4, 11, 5, 10  # the firebox window
    for y in range(y0 - 1, y1 + 2):
        for x in range(x0 - 1, x1 + 2):
            px[x, y] = ramp(GRAPHITE, 0.08) + (255,)  # frame
    for y in range(y0, y1 + 1):
        for x in range(x0, x1 + 1):
            if lit:
                heat = 1.0 - (y - y0) / (y1 - y0)  # brighter at the top, where the flame is
                n = noise("flame", x, y) * 0.25
                col = mix((0xC8, 0x3C, 0x0C), (0xFF, 0xD8, 0x60), max(0.0, min(1.0, heat * 0.8 + n)))
            else:
                col = ramp(GRAPHITE, 0.03 + noise("cold", x, y) * 0.05)
            if (x - x0) % 2 == 1:  # grate bars
                col = ramp(GRAPHITE, 0.35 + noise("bar", x, y) * 0.1)
            px[x, y] = col + (255,)
    if lit:  # a faint glow on the plate under the window
        for x in range(x0 - 1, x1 + 2):
            p = px[x, y1 + 2]
            px[x, y1 + 2] = mix(p[:3], (0xE0, 0x70, 0x20), 0.35) + (255,)
    return img


def pipe_heater_end():
    img = plate("heater_end", GRAPHITE)
    px = img.load()
    for y in range(16):
        for x in range(16):
            d = ((x - 7.5) ** 2 + (y - 7.5) ** 2) ** 0.5
            if d < 3.2:
                px[x, y] = ramp(GRAPHITE, 0.04 + noise("hole", x, y) * 0.04) + (255,)
            elif d < 4.4:
                px[x, y] = ramp(GRAPHITE, 0.62 + noise("ring", x, y) * 0.1) + (255,)
    return img


def pipe_heater_tube():
    img = Image.new("RGBA", (16, 16))
    px = img.load()
    for y in range(16):
        for x in range(16):
            t = 0.5 + (noise("tube", x, y) - 0.5) * 0.1 + (0.2 if x in (1, 2) else -0.15 if x in (13, 14) else 0.0)
            if y in (3, 4, 11, 12):
                t -= 0.18  # bands
            px[x, y] = ramp(GRAPHITE, t) + (255,)
    return img


# ---- Cold Plate -------------------------------------------------------------------------------------------------------

VENT = {
    "none": (0x16, 0x1A, 0x20),
    "chilled": (0x5C, 0xE0, 0xF0),
    "frozen": (0x98, 0xD8, 0xF0),
    "cryogenic": (0xE8, 0xFA, 0xFF),
    # Liquid Helium (Cryosteel): violet-white vents, heavy frost
    "absolute": (0xD8, 0xD0, 0xFF),
}
FROST = {"none": 0.0, "chilled": 0.0, "frozen": 0.06, "cryogenic": 0.14, "absolute": 0.26}


def cold_plate(level):
    img = plate("cold_plate", STEEL)
    px = img.load()
    vent = VENT[level]
    for row in (3, 7, 11):
        for y in (row, row + 1):
            for x in range(3, 13):
                if level == "none":
                    px[x, y] = vent + (255,)
                else:
                    glow = 0.75 + noise("vent", x, y) * 0.25 if y == row else 0.55
                    px[x, y] = mix((0x16, 0x1A, 0x20), vent, glow) + (255,)
    # frost creeping in from the edges
    frost = FROST[level]
    if frost:
        for y in range(16):
            for x in range(16):
                edge = min(x, y, 15 - x, 15 - y)
                if noise("frost", x, y) < frost * (1.0 - edge / 6.0) * 2.4 and edge < 6:
                    px[x, y] = mix(px[x, y][:3], (0xF0, 0xFA, 0xFF), 0.7) + (255,)
    return img


# ---- Output -----------------------------------------------------------------------------------------------------------

def write_png(path, img):
    path.parent.mkdir(parents=True, exist_ok=True)
    img.save(path)


def write_json(path, data):
    path.parent.mkdir(parents=True, exist_ok=True)
    path.write_text(json.dumps(data, indent=2) + "\n")


def face(texture, uv):
    return {"uv": uv, "texture": texture}


def pipe_heater_model(side):
    return {
        "textures": {
            "side": f"{MOD}:block/pipe_heater/{side}",
            "end": f"{MOD}:block/pipe_heater/end",
            "tube": f"{MOD}:block/pipe_heater/tube",
            "particle": f"{MOD}:block/pipe_heater/{side}",
        },
        "elements": [
            {  # the pipe through the block: 8 wide, rims are added at its ends by the pipe attachment model
                "name": "tube", "from": [4, 0, 4], "to": [12, 16, 12],
                "faces": {d: face("#tube", [4, 0, 12, 16]) for d in ("north", "east", "south", "west")},
            },
            {  # the firebox
                "name": "body", "from": [2, 3, 2], "to": [14, 13, 14],
                "faces": {
                    **{d: face("#side", [0, 3, 16, 13]) for d in ("north", "east", "south", "west")},
                    "up": face("#end", [0, 0, 16, 16]), "down": face("#end", [0, 0, 16, 16]),
                },
            },
        ],
    }


def loot(block):
    return {
        "type": "minecraft:block",
        "pools": [{
            "rolls": 1.0, "bonus_rolls": 0.0,
            "entries": [{"type": "minecraft:item", "name": f"{MOD}:{block}"}],
            "conditions": [{"condition": "minecraft:survives_explosion"}],
        }],
        "random_sequence": f"{MOD}:blocks/{block}",
    }


def main():
    tex = ASSETS / "textures/block"
    write_png(tex / "pipe_heater/side.png", pipe_heater_side(False))
    write_png(tex / "pipe_heater/side_lit.png", pipe_heater_side(True))
    write_png(tex / "pipe_heater/end.png", pipe_heater_end())
    write_png(tex / "pipe_heater/tube.png", pipe_heater_tube())
    for level in VENT:
        write_png(tex / f"cold_plate/{level}.png", cold_plate(level))

    models = ASSETS / "models"
    write_json(models / "block/pipe_heater/unlit.json", pipe_heater_model("side"))
    write_json(models / "block/pipe_heater/lit.json", pipe_heater_model("side_lit"))
    write_json(models / "item/pipe_heater.json", {"parent": f"{MOD}:block/pipe_heater/unlit"})
    rotations = {"y": {}, "x": {"x": 90, "y": 90}, "z": {"x": 90}}
    states = {}
    for axis, rot in rotations.items():
        for lit in ("false", "true"):
            states[f"axis={axis},lit={lit}"] = {
                "model": f"{MOD}:block/pipe_heater/{'lit' if lit == 'true' else 'unlit'}", **rot}
    write_json(ASSETS / "blockstates/pipe_heater.json", {"variants": states})
    write_json(DATA / "loot_table/blocks/pipe_heater.json", loot("pipe_heater"))

    for level in VENT:
        write_json(models / f"block/cold_plate/{level}.json", {
            "parent": "minecraft:block/cube_all", "textures": {"all": f"{MOD}:block/cold_plate/{level}"}})
    write_json(models / "item/cold_plate.json", {"parent": f"{MOD}:block/cold_plate/none"})
    write_json(ASSETS / "blockstates/cold_plate.json", {
        "variants": {f"cold={level}": {"model": f"{MOD}:block/cold_plate/{level}"} for level in VENT}})
    write_json(DATA / "loot_table/blocks/cold_plate.json", loot("cold_plate"))
    print("wrote the Pipe Heater and Cold Plate assets")


if __name__ == "__main__":
    main()

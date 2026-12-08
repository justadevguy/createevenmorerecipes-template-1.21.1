#!/usr/bin/env python3
"""Generates the Cinnabar Retort's assets (R1 of the Redstone Synthesis update; needs Pillow, reuses
tools/workshop/workshop_common.py).

Usage (from the repo root): python3 tools/redstone/gen_cinnabar_retort.py

A squat cast-iron (0x3A3A3E) retort: a firebox base with a front door, a bulb vessel with brass bands on top and a
long stepped neck running down towards the back (the condenser pipe) ending in a brass collar. The model faces SOUTH
(door at +Z); the blockstate rotates it by FACING like the Bessemer Converter's. Two models: unlit (cold door) and lit
(the door glows, ember grate on top of the firebox). Also writes the item model (the unlit one) and the loot table.
textures/block/cinnabar_retort/: iron, pipe, band, brass, door, door_lit. All opaque (no cutout needed).
A run is repeatable (hash noise, no randomness). The mineable tag, the item tag and the lang entries are plain edits.
"""

import json
import sys
from pathlib import Path

sys.path.insert(0, str(Path(__file__).resolve().parent.parent / "workshop"))
from workshop_common import ASSETS, MOD, ROOT, box, save_texture, write_model  # noqa: E402

BLOCK_ID = "cinnabar_retort"
DIR = "block/%s" % BLOCK_ID

IRON = [(0x22, 0x22, 0x25), (0x3A, 0x3A, 0x3E), (0x50, 0x50, 0x56), (0x6C, 0x6C, 0x74)]
PIPE = [(0x2C, 0x2C, 0x30), (0x46, 0x46, 0x4C), (0x5E, 0x5E, 0x66), (0x80, 0x80, 0x88)]
BRASS = [(92, 64, 20), (150, 110, 40), (200, 160, 62), (236, 204, 110)]
EMBER = [(0x5A, 0x14, 0x06), (0xB0, 0x38, 0x0C), (0xF0, 0x7A, 0x1C), (0xFF, 0xD0, 0x58)]


def noise(x, y, seed):
    """A repeatable 0..1 hash of a pixel."""
    n = (x * 374761393 + y * 668265263 + seed * 1274126177) & 0xFFFFFFFF
    n = ((n ^ (n >> 13)) * 1274126177) & 0xFFFFFFFF
    return ((n ^ (n >> 16)) & 0xFFFF) / 65535.0


def new_image():
    from PIL import Image
    return Image.new("RGBA", (16, 16), (0, 0, 0, 255))


def speckled(ramp, seed):
    img = new_image()
    px = img.load()
    for y in range(16):
        for x in range(16):
            v = noise(x, y, seed)
            i = 0 if v < 0.18 else 1 if v < 0.62 else 2 if v < 0.92 else 3
            if x == 0 or y == 0:
                i = min(3, i + 1)
            if x == 15 or y == 15:
                i = max(0, i - 1)
            px[x, y] = ramp[i] + (255,)
    return img


def iron_texture():
    img = speckled(IRON, 61)
    px = img.load()
    for x, y in ((3, 3), (12, 3), (3, 12), (12, 12)):  # rivets
        px[x, y] = IRON[3] + (255,)
        px[x + 1, y] = IRON[0] + (255,)
        px[x, y + 1] = IRON[0] + (255,)
    return img


def band_texture():
    img = new_image()
    px = img.load()
    for y in range(16):
        for x in range(16):
            c = IRON[0] if noise(x, y, 67) < 0.55 else IRON[1]
            if y in (0, 15):
                c = IRON[2]
            px[x, y] = c + (255,)
    return img


def door_texture(lit):
    """An iron door with a horizontal grate slit; lit, the slit and the frame edge glow."""
    img = speckled(IRON, 71)
    px = img.load()
    for y in range(16):
        for x in range(16):
            if x in (0, 15) or y in (0, 15):
                px[x, y] = IRON[3 if lit and y == 15 else 0] + (255,)
    for y in range(5, 11):
        for x in range(3, 13):
            if y % 2 == 1:
                px[x, y] = (EMBER[2 if noise(x, y, 73) > 0.3 else 3] if lit else IRON[0]) + (255,)
            else:
                px[x, y] = (EMBER[1] if lit else IRON[1]) + (255,)
    return img


# ---- Models ---------------------------------------------------------------------------------------------------------

def elements(lit):
    door = "#door_lit" if lit else "#door"
    parts = [
        box([1, 0, 1], [15, 6, 15], "#iron", name="firebox"),
        box([0.5, 5, 0.5], [15.5, 6, 15.5], "#band", name="firebox_rim"),
        box([4, 1, 15], [12, 5, 15.4], {"south": door, "north": "#iron", "east": "#iron", "west": "#iron",
                                         "up": "#iron", "down": "#iron"}, name="door"),
        box([11, 2.5, 15.4], [12, 3.5, 16], "#brass", name="door_handle"),
        box([4, 6, 4], [12, 8, 12], "#iron", name="belly_low"),
        box([3.5, 8, 3.5], [12.5, 11, 12.5], "#iron", name="belly"),
        box([3.3, 9, 3.3], [12.7, 10, 12.7], "#brass", name="belly_band"),
        box([4.5, 11, 4.5], [11.5, 13, 11.5], "#iron", name="shoulder"),
        box([6, 13, 6], [10, 14, 10], "#iron", name="neck_base"),
        # The long angled neck: three steps rising then falling towards the back (-Z).
        box([6.5, 13, 4.5], [9.5, 16, 8], "#pipe", name="neck_1"),
        box([6.5, 12.5, 2], [9.5, 15.5, 5], "#pipe", name="neck_2"),
        box([6.5, 10, 0], [9.5, 13, 3], "#pipe", name="neck_3"),
        box([6, 9.5, 0], [10, 13.5, 1.2], "#brass", name="collar"),
        box([5.8, 14.8, 4.3], [10.2, 15.2, 8.2], "#brass", name="neck_band"),
    ]
    if lit:
        parts.append(box([5, 6.02, 5], [11, 6.04, 11], "#door_lit", faces=("up",), uv=[0, 0, 16, 16], name="embers"))
    return parts


def model(lit):
    textures = {k: "%s:%s/%s" % (MOD, DIR, k) for k in ("iron", "pipe", "band", "brass", "door")}
    if lit:
        textures["door_lit"] = "%s:%s/door_lit" % (MOD, DIR)
    textures["particle"] = textures["iron"]
    return {"parent": "minecraft:block/block", "textures": textures, "elements": elements(lit)}


def write_json(path, data):
    path.parent.mkdir(parents=True, exist_ok=True)
    path.write_text(json.dumps(data, indent=2) + "\n")


def main():
    save_texture(DIR + "/iron", iron_texture())
    save_texture(DIR + "/pipe", speckled(PIPE, 63))
    save_texture(DIR + "/band", band_texture())
    save_texture(DIR + "/brass", speckled(BRASS, 65))
    save_texture(DIR + "/door", door_texture(False))
    save_texture(DIR + "/door_lit", door_texture(True))
    write_model(DIR + "/unlit", model(False))
    write_model(DIR + "/lit", model(True))
    rotations = {"south": 0, "west": 90, "north": 180, "east": 270}
    variants = {}
    for facing, y in rotations.items():
        for lit in ("false", "true"):
            entry = {"model": "%s:%s/%s" % (MOD, DIR, "lit" if lit == "true" else "unlit")}
            if y:
                entry["y"] = y
            variants["facing=%s,lit=%s" % (facing, lit)] = entry
    write_json(ASSETS / "blockstates" / (BLOCK_ID + ".json"), {"variants": variants})
    write_json(ASSETS / "models" / "item" / (BLOCK_ID + ".json"), {"parent": "%s:%s/unlit" % (MOD, DIR)})
    write_json(ROOT / "src/main/resources/data" / MOD / "loot_table" / "blocks" / (BLOCK_ID + ".json"), {
        "type": "minecraft:block",
        "pools": [{
            "rolls": 1.0,
            "bonus_rolls": 0.0,
            "entries": [{"type": "minecraft:item", "name": "%s:%s" % (MOD, BLOCK_ID)}],
            "conditions": [{"condition": "minecraft:survives_explosion"}],
        }],
        "random_sequence": "%s:blocks/%s" % (MOD, BLOCK_ID),
    })
    print("Wrote the Cinnabar Retort models, textures, blockstate, item model and loot table.")


if __name__ == "__main__":
    main()

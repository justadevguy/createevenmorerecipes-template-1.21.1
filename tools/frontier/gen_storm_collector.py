#!/usr/bin/env python3
"""Generates the Storm Collector (FR16) assets and the Fulgurite item texture.

Usage (from the repo root, needs Pillow): python3 tools/frontier/gen_storm_collector.py

Models (models/block/storm_collector_<0..4>.json, one per CHARGE_LEVEL; the item model parents level 4): a Create copper
casing base, a drum wound with copper wire (a banded cylinder-ish box), a plate on top and a contact post for the
Lightning Rod, and on each of the four sides a small window whose glowing bars show the charge level. Textures
(textures/block/storm_collector/): coil.png (the wire windings) and window_<0..4>.png (the lit bars; the top half of each
16x16 is used, the window is 2:1). textures/item/fulgurite.png: a glassy, tan-white branching tube. Also writes the
blockstate (charge_level), the item models and the loot table. The rest uses Create's and vanilla's copper textures.
"""

import json
import sys
from pathlib import Path

sys.path.insert(0, str(Path(__file__).resolve().parent.parent / "workshop"))
from workshop_common import (ASSETS, MOD, ROOT, box, ramp_colour, save_texture, write_model)

ID = "storm_collector"
DATA = ROOT / "src/main/resources/data/createevenmorerecipes"
COPPER = [(0.0, (60, 30, 18)), (0.4, (150, 84, 52)), (0.75, (200, 120, 78)), (1.0, (236, 170, 124))]
SIDES = ("north", "east", "south", "west")


def textures(level):
    return {
        "casing": "create:block/copper_casing",
        "coil": "%s:block/%s/coil" % (MOD, ID),
        "lid": "minecraft:block/cut_copper",
        "window": "%s:block/%s/window_%d" % (MOD, ID, level),
        "particle": "create:block/copper_casing",
    }


def elements():
    e = []
    e.append(box([0, 0, 0], [16, 5, 16], "#casing", name="base"))
    e.append(box([2, 5, 2], [14, 13, 14], {"north": "#coil", "east": "#coil", "south": "#coil", "west": "#coil",
                                           "up": "#lid", "down": "#lid"}, name="drum"))
    e.append(box([1.5, 5, 1.5], [14.5, 6.5, 14.5], "#lid", name="ring_bottom"))
    e.append(box([1.5, 11.5, 1.5], [14.5, 13, 14.5], "#lid", name="ring_top"))
    e.append(box([3, 13, 3], [13, 14, 13], "#lid", name="plate"))
    e.append(box([6, 14, 6], [10, 16, 10], "#lid", name="contact"))
    # The charge window on each side (only its outward face is drawn; the top half of the texture, 2:1).
    wuv = [0, 0, 16, 8]
    e.append(box([4, 7, 1.6], [12, 11, 2], "#window", faces=("north",), uv=wuv, name="window_north"))
    e.append(box([4, 7, 14], [12, 11, 14.4], "#window", faces=("south",), uv=wuv, name="window_south"))
    e.append(box([1.6, 7, 4], [2, 11, 12], "#window", faces=("west",), uv=wuv, name="window_west"))
    e.append(box([14, 7, 4], [14.4, 11, 12], "#window", faces=("east",), uv=wuv, name="window_east"))
    return e


def model(level):
    return {"parent": "minecraft:block/block", "textures": textures(level), "elements": elements()}


def coil_texture():
    """Copper wire wound in rows: a bright top edge, a mid body and a dark gap, with a few worn pixels."""
    from PIL import Image
    img = Image.new("RGBA", (16, 16))
    rows = (0.95, 0.7, 0.45, 0.1)
    for y in range(16):
        for x in range(16):
            t = rows[y % 4]
            if (x * 3 + y * 5) % 11 == 0:
                t = min(1.0, t + 0.2)
            elif (x * 7 + y * 2) % 13 == 0:
                t = max(0.0, t - 0.15)
            img.putpixel((x, y), ramp_colour(COPPER, t) + (255,))
    return img


def window_texture(level):
    """The window frame (dark copper) and four bars, the first `level` of them glowing."""
    from PIL import Image
    img = Image.new("RGBA", (16, 16), (0, 0, 0, 0))
    frame, inner = (58, 32, 20, 255), (14, 26, 30, 255)
    for y in range(8):
        for x in range(16):
            img.putpixel((x, y), frame if x in (0, 15) or y in (0, 7) else inner)
    for bar in range(4):
        x0 = 2 + bar * 3
        lit = bar < level
        for x in range(x0, x0 + 2):
            for y in range(2, 6):
                if lit:
                    img.putpixel((x, y), (255, 255, 255, 255) if x == x0 and y in (2, 3) else (120, 236, 255, 255))
                else:
                    img.putpixel((x, y), (30, 52, 58, 255))
    return img


def fulgurite_texture():
    """A glassy, tan-white fused-sand tube with branches, shaded from the top left."""
    from PIL import Image
    paths = [
        [(2, 13), (5, 10), (8, 8), (11, 5), (13, 2)],
        [(5, 10), (4, 7), (3, 4)],
        [(8, 8), (11, 10), (13, 12)],
        [(11, 5), (9, 3)],
    ]
    shape = set()
    for path in paths:
        for (x0, y0), (x1, y1) in zip(path, path[1:]):
            steps = max(abs(x1 - x0), abs(y1 - y0))
            for i in range(steps + 1):
                x = round(x0 + (x1 - x0) * i / steps)
                y = round(y0 + (y1 - y0) * i / steps)
                shape.add((x, y))
                shape.add((x + 1, y))
    highlight, light, mid, shadow = (252, 247, 228), (234, 224, 190), (208, 194, 154), (160, 146, 108)
    outline = (104, 90, 62)
    img = Image.new("RGBA", (16, 16), (0, 0, 0, 0))
    ok = lambda p: 0 <= p[0] < 16 and 0 <= p[1] < 16
    for (x, y) in shape:
        up_left = (x - 1, y - 1) not in shape or (x, y - 1) not in shape
        down_right = (x + 1, y + 1) not in shape or (x, y + 1) not in shape
        c = mid
        if up_left and not down_right:
            c = highlight if (x + y) % 3 == 0 else light
        elif down_right and not up_left:
            c = shadow
        elif (x + y) % 4 == 0:
            c = light
        img.putpixel((x, y), c + (255,))
    for (x, y) in list(shape):
        for dx, dy in ((1, 0), (-1, 0), (0, 1), (0, -1)):
            p = (x + dx, y + dy)
            if p not in shape and ok(p):
                img.putpixel(p, outline + (255,))
    # The hollow tube openings at the two ends of the main branch.
    img.putpixel((2, 13), (74, 64, 44, 255))
    img.putpixel((13, 2), (74, 64, 44, 255))
    return img


def write_json(path, data):
    path.parent.mkdir(parents=True, exist_ok=True)
    path.write_text(json.dumps(data, indent=2) + "\n")


def main():
    for level in range(5):
        write_model("block/%s_%d" % (ID, level), model(level))
        save_texture("block/%s/window_%d" % (ID, level), window_texture(level))
    save_texture("block/%s/coil" % ID, coil_texture())
    save_texture("item/fulgurite", fulgurite_texture())
    write_json(ASSETS / "models/item" / (ID + ".json"), {"parent": "%s:block/%s_4" % (MOD, ID)})
    write_json(ASSETS / "models/item/fulgurite.json",
               {"parent": "minecraft:item/generated", "textures": {"layer0": "%s:item/fulgurite" % MOD}})
    write_json(ASSETS / "blockstates" / (ID + ".json"), {
        "variants": {"charge_level=%d" % level: {"model": "%s:block/%s_%d" % (MOD, ID, level)} for level in range(5)}})
    write_json(DATA / "loot_table/blocks" / (ID + ".json"), {
        "type": "minecraft:block",
        "pools": [{
            "rolls": 1.0,
            "bonus_rolls": 0.0,
            "entries": [{"type": "minecraft:item", "name": "%s:%s" % (MOD, ID)}],
            "conditions": [{"condition": "minecraft:survives_explosion"}],
        }],
        "random_sequence": "%s:blocks/%s" % (MOD, ID),
    })
    print("Wrote the Storm Collector models, textures, blockstate, loot table and the Fulgurite texture.")


if __name__ == "__main__":
    main()

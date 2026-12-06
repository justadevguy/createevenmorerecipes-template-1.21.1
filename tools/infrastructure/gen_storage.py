#!/usr/bin/env python3
"""Generates the Steel Drum and Steel Silo textures, models, blockstates, item models and loot tables (Infrastructure stage I7).
Never hand-edit the output; rerun this.

Usage (from the repo root, needs Pillow):

    python3 tools/infrastructure/gen_storage.py

Steel palette (spec ramp). The Silo side is a 4x4 Create RECTANGLE connected-texture sheet (index x + y * 4 with
x: left and right joined = 2, left only = 3, right only = 1, none = 0; y: up and down joined = 1, up only = 2, down only = 0,
none = 3), so a wide, tall silo reads as one riveted steel cylinder with welded rings.
Output (assets/createevenmorerecipes, data/createevenmorerecipes):
    textures/block/infrastructure/steel_silo_{side,side_connected,end,lid,hopper,outlet}.png,
    textures/block/infrastructure/steel_drum_{side,top,bottom}.png
    models/block/infrastructure/steel_drum.json, steel_silo_{single,bottom,middle,top}.json, models/item/steel_{drum,silo}.json,
    blockstates/steel_{drum,silo}.json, loot_table/blocks/steel_{drum,silo}.json
"""

import json
import math
import random
from pathlib import Path

from PIL import Image

ROOT = Path(__file__).resolve().parent.parent.parent
ASSETS = ROOT / "src/main/resources/assets/createevenmorerecipes"
DATA = ROOT / "src/main/resources/data/createevenmorerecipes"
TEX = ASSETS / "textures/block/infrastructure"

S0 = (0x20, 0x22, 0x26)
S1 = (0x35, 0x39, 0x3F)
S2 = (0x45, 0x4A, 0x52)
S3 = (0x83, 0x8D, 0x9C)
S4 = (0x9A, 0xA6, 0xB8)


def mix(a, b, t):
    return tuple(round(a[i] + (b[i] - a[i]) * t) for i in range(3))


def steel(img, box, seed, lo=S2, hi=S3, strength=0.18):
    """Brushed steel: vertical streaks in a mid grey-blue."""
    rng = random.Random(seed)
    x0, y0, x1, y1 = box
    streak = [rng.random() for _ in range(x1 - x0)]
    for x in range(x0, x1):
        for y in range(y0, y1):
            t = streak[x - x0] * strength + rng.random() * strength * 0.5
            img.putpixel((x, y), mix(lo, hi, t))


def rivet(img, x, y):
    img.putpixel((x, y), S4)
    img.putpixel((x + 1, y), S3)
    img.putpixel((x, y + 1), S3)
    img.putpixel((x + 1, y + 1), S0)


def tile(left, right, up, down, seed):
    """One 16x16 silo side tile; a True flag means the neighbour in that direction is part of the silo."""
    img = Image.new("RGBA", (16, 16), (0, 0, 0, 255))
    steel(img, (0, 0, 16, 16), seed)
    # Welded ring seam through the middle of every tile.
    for x in range(16):
        img.putpixel((x, 7), S0)
        img.putpixel((x, 8), S3)
    # Borders where the silo ends.
    for i in range(16):
        if not up:
            img.putpixel((i, 0), S0)
            img.putpixel((i, 1), S3)
        if not down:
            img.putpixel((i, 15), S0)
            img.putpixel((i, 14), S1)
        if not left:
            img.putpixel((0, i), S0)
            img.putpixel((1, i), S3)
        if not right:
            img.putpixel((15, i), S0)
            img.putpixel((14, i), S1)
    # Rivets on the seam, away from the edges.
    for x in (3, 11):
        rivet(img, x, 4)
        rivet(img, x, 11)
    return img


def side_sheet():
    sheet = Image.new("RGBA", (64, 64), (0, 0, 0, 255))
    for y in range(4):
        for x in range(4):
            left = x in (2, 3)
            right = x in (1, 2)
            up = y in (1, 2)
            down = y in (0, 1)
            sheet.paste(tile(left, right, up, down, 1000 + x * 4 + y), (x * 16, y * 16))
    return sheet


def end_plate():
    img = Image.new("RGBA", (16, 16), (0, 0, 0, 255))
    steel(img, (0, 0, 16, 16), 11, lo=S1, hi=S2)
    for i in range(16):
        for edge in (0, 15):
            img.putpixel((i, edge), S0)
            img.putpixel((edge, i), S0)
        img.putpixel((i, 1), S3)
        img.putpixel((1, i), S3)
    for x, y in ((3, 3), (11, 3), (3, 11), (11, 11)):
        rivet(img, x, y)
    return img


def disc(img, cx, cy, r, colour):
    for x in range(16):
        for y in range(16):
            if (x + 0.5 - cx) ** 2 + (y + 0.5 - cy) ** 2 <= r * r:
                img.putpixel((x, y), colour)


def lid():
    img = end_plate()
    disc(img, 8, 8, 5.2, S0)
    disc(img, 8, 8, 4.4, S3)
    disc(img, 8, 8, 3.2, S2)
    for i in range(-3, 4):  # hatch wheel: a cross of bars with a hub
        img.putpixel((8 + i, 8), S4)
        img.putpixel((8, 8 + i), S4)
    disc(img, 8, 8, 1.2, S1)
    return img


def outlet():
    img = end_plate()
    disc(img, 8, 8, 5.4, S0)
    disc(img, 8, 8, 4.4, S1)
    for i in range(-4, 5):  # grate bars
        img.putpixel((8 + i, 8), S3)
        img.putpixel((8 + i, 6), S0)
        img.putpixel((8 + i, 10), S0)
    for i in (-2, 0, 2):
        for j in range(-4, 5):
            if (i * i + j * j) <= 20:
                img.putpixel((8 + i, 8 + j), S2 if j % 2 else S0)
    return img


def hopper():
    """Side of the bottom block: rings above, then plates narrowing towards the outlet."""
    img = Image.new("RGBA", (16, 16), (0, 0, 0, 255))
    steel(img, (0, 0, 16, 16), 21)
    for x in range(16):
        img.putpixel((x, 0), S0)
        img.putpixel((x, 1), S3)
    for y in range(2, 16):
        shade = (y - 2) / 13.0
        for x in range(16):
            base = img.getpixel((x, y))[:3]
            img.putpixel((x, y), mix(base, S1, shade * 0.75))
        # converging side plates: the visible silhouette narrows by one pixel on each side every two rows
        inset = (y - 2) // 2
        for x in range(0, min(inset, 7)):
            img.putpixel((x, y), S0 if x == inset - 1 else (0x14, 0x15, 0x17))
            img.putpixel((15 - x, y), S0 if x == inset - 1 else (0x14, 0x15, 0x17))
    for x, y in ((3, 4), (12, 4)):
        rivet(img, x, y)
    for x in (0, 15):
        for y in range(16):
            img.putpixel((x, y), S0)
    return img


def drum_side():
    img = Image.new("RGBA", (16, 16), (0, 0, 0, 255))
    steel(img, (0, 0, 16, 16), 31, lo=S2, hi=S3)
    for y in range(16):  # rolled rims top and bottom
        pass
    for y, (a, b) in {0: (S0, S3), 1: (S3, S4), 14: (S1, S2), 15: (S0, S0)}.items():
        for x in range(16):
            img.putpixel((x, y), a if (x + y) % 2 else b)
    for y0 in (4, 10):  # raised ribs
        for x in range(16):
            img.putpixel((x, y0), S4)
            img.putpixel((x, y0 + 1), S1)
            img.putpixel((x, y0 + 2), S0)
    for x in range(16):  # shaded edges: the barrel turns away
        for y in range(16):
            if x in (0, 15):
                px = img.getpixel((x, y))[:3]
                img.putpixel((x, y), mix(px, S0, 0.55))
            elif x in (1, 14):
                px = img.getpixel((x, y))[:3]
                img.putpixel((x, y), mix(px, S0, 0.25))
    return img


def drum_top():
    img = Image.new("RGBA", (16, 16), (0, 0, 0, 255))
    steel(img, (0, 0, 16, 16), 41, lo=S1, hi=S2)
    disc(img, 8, 8, 7.8, S0)
    disc(img, 8, 8, 7.0, S3)
    disc(img, 8, 8, 6.0, S2)
    disc(img, 8, 8, 5.2, S1)
    steel(img, (5, 5, 11, 11), 42, lo=S1, hi=S2)
    for cx, cy in ((5.5, 5.5), (10.5, 10.5)):  # two bungs
        disc(img, cx, cy, 2.2, S0)
        disc(img, cx, cy, 1.6, S3)
        disc(img, cx, cy, 0.8, S1)
    return img


def drum_bottom():
    img = Image.new("RGBA", (16, 16), (0, 0, 0, 255))
    steel(img, (0, 0, 16, 16), 51, lo=S1, hi=S2)
    disc(img, 8, 8, 7.6, S0)
    disc(img, 8, 8, 6.6, S2)
    disc(img, 8, 8, 4.0, S1)
    return img


def write_json(path, obj):
    path.parent.mkdir(parents=True, exist_ok=True)
    path.write_text(json.dumps(obj, indent=2) + "\n")


def tex(name):
    return f"createevenmorerecipes:block/infrastructure/{name}"


def silo_model(name, top, bottom, side):
    write_json(ASSETS / f"models/block/infrastructure/{name}.json", {
        "parent": "minecraft:block/cube_bottom_top",
        "textures": {"top": tex(top), "bottom": tex(bottom), "side": tex(side), "particle": tex("steel_silo_side")},
    })


def drum_model():
    def face(t, cull=None):
        f = {"texture": f"#{t}"}
        if cull:
            f["cullface"] = cull
        return f

    elements = [
        {"from": [1, 0, 2], "to": [15, 16, 14],
         "faces": {"north": face("side"), "south": face("side"), "east": face("side"), "west": face("side"),
                   "up": face("top"), "down": face("bottom")}},
        {"from": [2, 0, 1], "to": [14, 16, 2],
         "faces": {"north": face("side"), "east": face("side"), "west": face("side"),
                   "up": face("top"), "down": face("bottom")}},
        {"from": [2, 0, 14], "to": [14, 16, 15],
         "faces": {"south": face("side"), "east": face("side"), "west": face("side"),
                   "up": face("top"), "down": face("bottom")}},
    ]
    write_json(ASSETS / "models/block/infrastructure/steel_drum.json", {
        "parent": "minecraft:block/block",
        "textures": {"side": tex("steel_drum_side"), "top": tex("steel_drum_top"), "bottom": tex("steel_drum_bottom"),
                     "particle": tex("steel_drum_side")},
        "elements": elements,
    })


def loot(block_id, components=False):
    entry = {"type": "minecraft:item", "name": f"createevenmorerecipes:{block_id}"}
    if components:
        entry["functions"] = [{"function": "minecraft:copy_components", "source": "block_entity",
                               "include": ["createevenmorerecipes:fluid_content"]}]
    write_json(DATA / f"loot_table/blocks/{block_id}.json", {
        "type": "minecraft:block",
        "pools": [{"rolls": 1, "entries": [entry], "conditions": [{"condition": "minecraft:survives_explosion"}]}],
    })


def main():
    TEX.mkdir(parents=True, exist_ok=True)
    side_sheet().save(TEX / "steel_silo_side_connected.png")
    tile(False, False, False, False, 1000 + 3).save(TEX / "steel_silo_side.png")
    end_plate().save(TEX / "steel_silo_end.png")
    lid().save(TEX / "steel_silo_lid.png")
    hopper().save(TEX / "steel_silo_hopper.png")
    outlet().save(TEX / "steel_silo_outlet.png")
    drum_side().save(TEX / "steel_drum_side.png")
    drum_top().save(TEX / "steel_drum_top.png")
    drum_bottom().save(TEX / "steel_drum_bottom.png")

    drum_model()
    silo_model("steel_silo_single", "steel_silo_lid", "steel_silo_outlet", "steel_silo_side")
    silo_model("steel_silo_bottom", "steel_silo_end", "steel_silo_outlet", "steel_silo_hopper")
    silo_model("steel_silo_middle", "steel_silo_end", "steel_silo_end", "steel_silo_side")
    silo_model("steel_silo_top", "steel_silo_lid", "steel_silo_end", "steel_silo_side")

    write_json(ASSETS / "blockstates/steel_drum.json",
               {"variants": {"": {"model": "createevenmorerecipes:block/infrastructure/steel_drum"}}})
    write_json(ASSETS / "blockstates/steel_silo.json", {"variants": {
        f"part={p}": {"model": f"createevenmorerecipes:block/infrastructure/steel_silo_{p if p != 'single' else 'single'}"}
        for p in ("single", "bottom", "middle", "top")}})
    write_json(ASSETS / "models/item/steel_drum.json",
               {"parent": "createevenmorerecipes:block/infrastructure/steel_drum"})
    write_json(ASSETS / "models/item/steel_silo.json",
               {"parent": "createevenmorerecipes:block/infrastructure/steel_silo_single"})
    loot("steel_drum", components=True)
    loot("steel_silo")


if __name__ == "__main__":
    main()

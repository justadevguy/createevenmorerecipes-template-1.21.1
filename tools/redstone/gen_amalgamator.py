#!/usr/bin/env python3
"""Generates the Amalgamator (R3) assets: textures, models (body, stirrer partial, item), blockstate and loot table.

Usage (from the repo root, needs Pillow): python3 tools/redstone/gen_amalgamator.py

A steel vat (the mod's steel casing texture) with four glass-windowed walls through which a silver liquid shows, and a
stirrer (shaft plus paddles, the partial that spins) on a vertical shaft entering through the lid. Output:
    textures/block/amalgamator/{window,silver}.png
    models/block/amalgamator/{block,stirrer,item}.json, models/item/amalgamator.json, blockstates/amalgamator.json
    loot_table/blocks/amalgamator.json
The window texture has transparent pixels, so the body model has the cutout render type. Deterministic.
"""

import json
import random
import sys
from pathlib import Path

sys.path.insert(0, str(Path(__file__).resolve().parent.parent / "workshop"))
from workshop_common import ASSETS, MOD, ROOT, box, save_texture, write_model  # noqa: E402

from PIL import Image  # noqa: E402

DATA = ROOT / "src/main/resources/data/createevenmorerecipes"
BASE = "amalgamator"

STEEL = [(0x3A, 0x3F, 0x47), (0x55, 0x5B, 0x65), (0x76, 0x7D, 0x88)]
SILVER = [(0xA9, 0xAE, 0xB8), (0xC9, 0xCD, 0xD4), (0xED, 0xEF, 0xF3), (0xFF, 0xFF, 0xFF)]


def window():
    """Steel frame, a glass pane in the middle (transparent above, silver liquid in the lower half)."""
    rng = random.Random(3030)
    img = Image.new("RGBA", (16, 16))
    px = img.load()
    for y in range(16):
        for x in range(16):
            edge = min(x, y, 15 - x, 15 - y)
            if edge < 3:
                shade = 2 if (x == 0 or y == 0) else (0 if edge == 0 else 1)
                px[x, y] = STEEL[shade] + (255,)
            elif y >= 8:
                base = SILVER[1] if y > 8 else SILVER[3]
                if rng.random() < 0.25:
                    base = SILVER[rng.randrange(3)]
                px[x, y] = base + (255,)
            else:
                px[x, y] = (0, 0, 0, 0)
    # Rivets in the frame corners.
    for x, y in ((1, 1), (14, 1), (1, 14), (14, 14)):
        px[x, y] = STEEL[2] + (255,)
    return img


def silver():
    rng = random.Random(3031)
    img = Image.new("RGBA", (16, 16))
    px = img.load()
    for y in range(16):
        for x in range(16):
            v = SILVER[1]
            r = rng.random()
            if r < 0.18:
                v = SILVER[0]
            elif r < 0.30:
                v = SILVER[2]
            elif r < 0.33:
                v = SILVER[3]
            px[x, y] = v + (255,)
    return img


def body():
    side = ["north", "east", "south", "west"]
    full = [0, 0, 16, 16]
    els = [
        box([0, 0, 0], [16, 2, 16], "#steel", name="base"),
        box([0, 13, 0], [16, 15, 16], "#steel", name="lid"),
        # Four walls, the outer and inner faces show the window, the rims steel.
        box([0, 2, 0], [16, 13, 2], {**{f: "#window" for f in side}, "up": "#steel", "down": "#steel"},
            uv={f: full for f in side}, name="wall_n"),
        box([0, 2, 14], [16, 13, 16], {**{f: "#window" for f in side}, "up": "#steel", "down": "#steel"},
            uv={f: full for f in side}, name="wall_s"),
        box([0, 2, 2], [2, 13, 14], {**{f: "#window" for f in side}, "up": "#steel", "down": "#steel"},
            uv={f: full for f in side}, name="wall_w"),
        box([14, 2, 2], [16, 13, 14], {**{f: "#window" for f in side}, "up": "#steel", "down": "#steel"},
            uv={f: full for f in side}, name="wall_e"),
        # The liquid the stirrer works.
        box([2, 2, 2], [14, 8, 14], "#silver", name="liquid"),
        # Corner posts.
        box([0, 2, 0], [2, 13, 2], "#steel", name="post_nw"),
        box([14, 2, 0], [16, 13, 2], "#steel", name="post_ne"),
        box([0, 2, 14], [2, 13, 16], "#steel", name="post_sw"),
        box([14, 2, 14], [16, 13, 16], "#steel", name="post_se"),
    ]
    return {
        "parent": "minecraft:block/block",
        "render_type": "minecraft:cutout",
        "textures": {
            "steel": "%s:block/steel_casing" % MOD,
            "window": "%s:block/%s/window" % (MOD, BASE),
            "silver": "%s:block/%s/silver" % (MOD, BASE),
            "particle": "%s:block/steel_casing" % MOD,
        },
        "elements": els,
    }


def stirrer():
    side = ["north", "east", "south", "west"]
    axis = {**{f: "#axis" for f in side}, "up": "#axis_top", "down": "#axis_top"}
    return {
        "parent": "minecraft:block/block",
        "textures": {
            "axis": "create:block/axis",
            "axis_top": "create:block/axis_top",
            "steel": "%s:block/steel_casing" % MOD,
            "particle": "%s:block/steel_casing" % MOD,
        },
        "elements": [
            box([6, 3, 6], [10, 16, 10], axis,
                uv={**{f: [6, 0, 10, 16] for f in side}, "up": [6, 6, 10, 10], "down": [6, 6, 10, 10]}, name="shaft"),
            # Two paddle pairs: one in the liquid, one above it.
            box([3.5, 4, 7.5], [12.5, 6, 8.5], "#steel", name="blade_low_x"),
            box([7.5, 4, 3.5], [8.5, 6, 12.5], "#steel", name="blade_low_z"),
            box([4.5, 9, 7.5], [11.5, 11, 8.5], "#steel", name="blade_high_x"),
            box([7.5, 9, 4.5], [8.5, 11, 11.5], "#steel", name="blade_high_z"),
        ],
    }


def write_json(path, data):
    path.parent.mkdir(parents=True, exist_ok=True)
    path.write_text(json.dumps(data, indent=2) + "\n")


def main():
    save_texture("block/%s/window" % BASE, window())
    save_texture("block/%s/silver" % BASE, silver())
    write_model("block/%s/block" % BASE, body())
    write_model("block/%s/stirrer" % BASE, stirrer())
    item = body()
    item["elements"] = item["elements"] + stirrer()["elements"]
    item["textures"] = {**item["textures"], "axis": "create:block/axis", "axis_top": "create:block/axis_top"}
    write_model("block/%s/item" % BASE, item)
    write_json(ASSETS / "blockstates" / (BASE + ".json"), {"variants": {"": {"model": "%s:block/%s/block" % (MOD, BASE)}}})
    write_json(ASSETS / "models/item" / (BASE + ".json"), {"parent": "%s:block/%s/item" % (MOD, BASE)})
    write_json(DATA / "loot_table/blocks" / (BASE + ".json"), {
        "type": "minecraft:block",
        "pools": [{
            "rolls": 1.0,
            "bonus_rolls": 0.0,
            "entries": [{"type": "minecraft:item", "name": "%s:%s" % (MOD, BASE)}],
            "conditions": [{"condition": "minecraft:survives_explosion"}],
        }],
        "random_sequence": "%s:blocks/%s" % (MOD, BASE),
    })
    print("Wrote the Amalgamator textures, models, blockstate, item model and loot table.")


if __name__ == "__main__":
    main()

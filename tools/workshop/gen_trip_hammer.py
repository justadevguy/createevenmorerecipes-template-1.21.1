#!/usr/bin/env python3
"""Generates the Trip Anvil and Trip Hammer models and textures, and the forged part item textures.

Usage (from the repo root): python3 tools/workshop/gen_trip_hammer.py

Models (models/block/):
  trip_anvil/block.json     a Depot-height block: bronze plinth, iron anvil waist and face (13 px tall, so items sit
                            where they sit on a Depot); the item model is the block model.
  trip_anvil/belt_insert    the small anvil drawn inside a flat belt segment (partial, modelled for a belt along Z,
                            in the gap between the belt's top and bottom bands: x 3..13, y 6..10).
  trip_hammer/block.json    Create's Mechanical Press frame (child model) in bronze.
  trip_hammer/head.json     the partial that drops: the press pole in bronze and an iron hammer head.
  trip_hammer/item.json     Create's press item model in the same textures.
Textures (textures/block/trip_anvil/, textures/block/trip_hammer/): bronze recolours of Create's depot and press
textures. Item textures (textures/item/): rods recoloured from the vanilla stick; nails, rivets and gears drawn here.
Needs Pillow.
"""

import math
import sys
from pathlib import Path

sys.path.insert(0, str(Path(__file__).resolve().parent))
from workshop_common import (BRONZE, MOD, box, create_texture, minecraft_texture, recolour, save_texture,
                             write_model)

IRON = [(0.0, (46, 46, 50)), (0.45, (128, 128, 134)), (1.0, (236, 236, 236))]
STEEL = [(0.0, (30, 34, 42)), (0.5, (98, 106, 120)), (1.0, (192, 201, 213))]
ANVIL = "minecraft:block/anvil"
ANVIL_TOP = "minecraft:block/anvil_top"


# ---- Models ---------------------------------------------------------------------------------------------------------

def trip_anvil():
    side_uv = {f: [0, 11, 16, 16] for f in ("north", "east", "south", "west")}
    e = [
        box([0, 0, 0], [16, 5, 16], {"north": "#side", "east": "#side", "south": "#side", "west": "#side",
                                     "up": "#base", "down": "#base"}, uv=side_uv, name="plinth"),
        box([4, 5, 3.5], [12, 8, 12.5], "#anvil", faces=("north", "east", "south", "west"), name="waist"),
        box([1, 8, 2], [15, 13, 14], {"north": "#anvil", "east": "#anvil", "south": "#anvil", "west": "#anvil",
                                      "up": "#anvil_top", "down": "#anvil"},
            uv={"up": [3, 1, 13, 15]}, name="face"),  # the drawn part of the vanilla texture; the rest is see-through (black)
        # Bronze corner bolts on the plinth.
    ]
    for i, (x, z) in enumerate([(1, 1), (13, 1), (1, 13), (13, 13)]):
        e.append(box([x, 5, z], [x + 2, 6, z + 2], "#base", faces=("north", "east", "south", "west", "up"),
                     name="bolt%d" % i))
    write_model("block/trip_anvil/block", {
        "parent": "block/block",
        "textures": {"side": "%s:block/trip_anvil/side" % MOD, "base": "%s:block/trip_anvil/base" % MOD,
                     "anvil": ANVIL, "anvil_top": ANVIL_TOP, "particle": "%s:block/trip_anvil/base" % MOD},
        "elements": e,
    })
    write_model("block/trip_anvil/belt_insert", {
        "textures": {"anvil": ANVIL, "anvil_top": ANVIL_TOP, "particle": ANVIL},
        "elements": [
            box([4, 6, 2], [12, 7, 14], "#anvil", name="foot"),
            box([6, 7, 4], [10, 8.5, 12], "#anvil", faces=("north", "east", "south", "west"), name="waist"),
            box([3.25, 8.5, 1], [12.75, 9.98, 15], {"north": "#anvil", "east": "#anvil", "south": "#anvil",
                                                    "west": "#anvil", "up": "#anvil_top", "down": "#anvil"},
                name="face"),
        ],
    })


def trip_hammer():
    tex = {
        "4": "%s:block/trip_hammer/side" % MOD,
        "particle": "%s:block/trip_hammer/side" % MOD,
        "mechanical_press_top": "%s:block/trip_hammer/top" % MOD,
        "mechanical_press_bottom": "%s:block/trip_hammer/bottom" % MOD,
    }
    write_model("block/trip_hammer/block", {"parent": "create:block/mechanical_press/block", "textures": tex})
    write_model("block/trip_hammer/item", {"parent": "create:block/mechanical_press/item", "textures": {
        "8": tex["4"], "particle": tex["particle"], "mechanical_press_top": tex["mechanical_press_top"],
        "mechanical_press_bottom": tex["mechanical_press_bottom"],
        "mechanical_press_pole": "%s:block/trip_hammer/pole" % MOD, "mechanical_press_head": ANVIL,
    }})
    pole = "#pole"
    e = [
        box([5.995, 4, 6], [10.005, 14, 10], pole, faces=("east", "west"), uv=[6, 6, 10, 16], name="pole1_core"),
        box([5.995, 14, 6], [10.005, 26.995, 10], pole, faces=("east", "west", "up"),
            uv={"east": [6, 0, 10, 13], "west": [6, 0, 10, 13], "up": [11, 1, 15, 5]}, name="pole2_core"),
        box([5, 6, 5], [11, 14, 6], pole, faces=("north", "east", "south", "west"),
            uv={"north": [0, 6, 6, 14], "south": [0, 6, 6, 14], "east": [0, 6, 1, 14], "west": [5, 6, 6, 14]},
            name="pole1_side_n"),
        box([5, 6, 10], [11, 14, 11], pole, faces=("north", "east", "south", "west"),
            uv={"north": [0, 6, 6, 14], "south": [0, 6, 6, 14], "east": [0, 6, 1, 14], "west": [5, 6, 6, 14]},
            name="pole1_side_s"),
        box([5, 14, 5], [11, 26.995, 6], pole, faces=("north", "east", "south", "west", "up"),
            uv={"north": [0, 0, 6, 13], "south": [0, 0, 6, 13], "east": [0, 0, 1, 13], "west": [5, 0, 6, 13],
                "up": [10, 5, 16, 6]}, name="pole2_side_n"),
        box([5, 14, 10], [11, 26.995, 11], pole, faces=("north", "east", "south", "west", "up"),
            uv={"north": [0, 0, 6, 13], "south": [0, 0, 6, 13], "east": [0, 0, 1, 13], "west": [5, 0, 6, 13],
                "up": [10, 0, 16, 1]}, name="pole2_side_s"),
        # Bronze collar where the pole meets the head, then the iron head: long along the shaft (x), striking face below.
        box([4.5, 5, 4.5], [11.5, 6, 11.5], "#collar", name="collar"),
        box([1.5, 0, 4], [14.5, 5, 12], {"north": "#head", "east": "#head", "south": "#head", "west": "#head",
                                         "up": "#head", "down": "#face"}, name="head"),
    ]
    write_model("block/trip_hammer/head", {
        "textures": {"pole": "%s:block/trip_hammer/pole" % MOD, "collar": "%s:block/trip_hammer/top" % MOD,
                     "head": ANVIL, "face": "minecraft:block/iron_block", "particle": ANVIL},
        "elements": e,
    })


# ---- Textures -------------------------------------------------------------------------------------------------------

def block_textures():
    save_texture("block/trip_anvil/side", recolour(create_texture("block/depot_side"), BRONZE))
    save_texture("block/trip_anvil/base", recolour(create_texture("block/andesite_casing"), BRONZE))
    for name in ("side", "top", "bottom", "pole"):
        save_texture("block/trip_hammer/" + name, recolour(create_texture("block/mechanical_press_" + name), BRONZE))


def _image():
    from PIL import Image
    return Image.new("RGBA", (16, 16), (0, 0, 0, 0))


def _shade(img, ramp):
    """Paints a luminance map (alpha = coverage, red = brightness 0..255) through a ramp."""
    from workshop_common import ramp_colour
    from PIL import Image
    out = Image.new("RGBA", img.size)
    src, px = img.load(), out.load()
    for y in range(img.height):
        for x in range(img.width):
            r, _, _, a = src[x, y]
            px[x, y] = (0, 0, 0, 0) if a == 0 else ramp_colour(ramp, r / 255.0) + (255,)
    return out


def _put(px, x, y, lum):
    if 0 <= x < 16 and 0 <= y < 16:
        px[x, y] = (int(lum * 255), 0, 0, 255)


def nails():
    img = _image()
    px = img.load()
    # Three nails pointing down-left, side by side: a head bar across the shaft, the shaft with a shadow, a point.
    for hx, hy in ((6, 2), (10, 4), (14, 6)):
        for d in (-1, 0, 1):
            _put(px, hx + d, hy + d, 0.95 if d < 0 else 0.75 if d == 0 else 0.45)
        for i in range(1, 9):
            x, y = hx - i, hy + i
            _put(px, x, y + 1, 0.2)
            _put(px, x, y, 0.85 if i < 6 else 0.6 if i < 8 else 0.4)
    return _shade(img, IRON)


def rivets():
    img = _image()
    px = img.load()
    for cx, cy in ((4, 4), (11, 3), (3, 11), (10, 10), (7, 7)):
        # Shank below the dome, then the dome (bright top-left, dark rim).
        _put(px, cx, cy + 2, 0.3)
        _put(px, cx, cy + 3, 0.25)
        for dx in (-1, 0, 1):
            for dy in (-1, 0, 1):
                lum = 0.9 if (dx, dy) == (-1, -1) else 0.7 if dx + dy < 0 else 0.5 if dx + dy == 0 else 0.25
                _put(px, cx + dx, cy + dy, lum)
    return _shade(img, BRONZE)


def gear():
    img = _image()
    px = img.load()
    c = 7.5
    for y in range(16):
        for x in range(16):
            dx, dy = x - c, y - c
            r = math.hypot(dx, dy)
            angle = (math.degrees(math.atan2(dy, dx)) + 360 + 11.25) % 45
            outer = 7.6 if angle < 22.5 else 5.6
            if r > outer or r < 1.6:
                continue
            light = 0.55 - (dx + dy) / 30.0  # lit from the top left
            if r > outer - 1.0 or r < 2.6:
                light -= 0.25  # rim and hole edge
            elif 3.6 < r < 4.6:
                light -= 0.12  # hub ring
            _put(px, x, y, max(0.0, min(1.0, light)))
    return img


def item_textures():
    stick = minecraft_texture("item/stick")
    for metal, ramp in (("iron", IRON), ("bronze", BRONZE), ("steel", STEEL)):
        save_texture("item/%s_rod" % metal, recolour(stick, ramp))
        save_texture("item/%s_gear" % metal, _shade(gear(), ramp))
    save_texture("item/iron_nails", nails())
    save_texture("item/bronze_rivets", rivets())


def item_models():
    import json
    from workshop_common import MODELS
    for name in ("iron_rod", "bronze_rod", "steel_rod", "iron_nails", "bronze_rivets", "iron_gear", "bronze_gear",
                 "steel_gear"):
        out = MODELS / "item" / (name + ".json")
        out.write_text(json.dumps({"parent": "minecraft:item/handheld" if name.endswith("_rod")
                                   else "minecraft:item/generated",
                                   "textures": {"layer0": "%s:item/%s" % (MOD, name)}}, indent=2) + "\n")
    for name, parent in (("trip_anvil", "block/trip_anvil/block"), ("trip_hammer", "block/trip_hammer/item")):
        out = MODELS / "item" / (name + ".json")
        out.write_text(json.dumps({"parent": "%s:%s" % (MOD, parent)}, indent=2) + "\n")


if __name__ == "__main__":
    trip_anvil()
    trip_hammer()
    block_textures()
    item_textures()
    item_models()
    print("Trip Anvil / Trip Hammer assets written.")

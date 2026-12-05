#!/usr/bin/env python3
"""Generates the Grinding Wheel's models and item texture (Workshop stage 11).

Usage (from the repo root): python3 tools/workshop/gen_grinding_wheel.py

Models (models/block/trip_hammer/): the head partials the Trip Hammer swaps in when a Grinding Wheel is fitted.
  grinding_head.json   pole (clipped above the yoke, same pole texture as head.json), a brass cross bar and two yoke
                       plates, and the axle. Drops with the stroke like head.json. The axle is at y 5.5 (model units).
  grinding_wheel.json  the stone wheel, modelled centred in the block (axle at y 8, along Z = the hammer's shaft axis)
                       so the renderer can rotate it about the block centre; it is lowered by GrindingClient.WHEEL_DROP
                       (2.5 / 16) onto the yoke. Four squares at 0/22.5/45/-22.5 degrees make a rounded wheel.
Item model: models/item/grinding_wheel.json (generated); texture textures/item/grinding_wheel.png (needs Pillow).
"""

import json
import math
import sys
from pathlib import Path

sys.path.insert(0, str(Path(__file__).resolve().parent))
from workshop_common import MODELS, MOD, box, save_texture, write_model

STONE = [(0.0, (62, 62, 66)), (0.5, (128, 128, 132)), (1.0, (196, 196, 198))]
BRASS = [(0.0, (88, 58, 20)), (0.5, (176, 130, 48)), (1.0, (240, 214, 120))]
SIDES = ("north", "east", "south", "west")


def head_model():
    pole = "#pole"
    e = [
        # Pole (the press's, clipped to y 13.5 and up so nothing pokes into the wheel).
        box([5.995, 13.5, 6], [10.005, 14, 10], pole, faces=("east", "west"), uv=[6, 6, 10, 6.5], name="pole1_core"),
        box([5.995, 14, 6], [10.005, 26.995, 10], pole, faces=("east", "west", "up"),
            uv={"east": [6, 0, 10, 13], "west": [6, 0, 10, 13], "up": [11, 1, 15, 5]}, name="pole2_core"),
        box([5, 13.5, 5], [11, 14, 6], pole, faces=SIDES,
            uv={"north": [0, 6, 6, 6.5], "south": [0, 6, 6, 6.5], "east": [0, 6, 1, 6.5], "west": [5, 6, 6, 6.5]},
            name="pole1_side_n"),
        box([5, 13.5, 10], [11, 14, 11], pole, faces=SIDES,
            uv={"north": [0, 6, 6, 6.5], "south": [0, 6, 6, 6.5], "east": [0, 6, 1, 6.5], "west": [5, 6, 6, 6.5]},
            name="pole1_side_s"),
        box([5, 14, 5], [11, 26.995, 6], pole, faces=SIDES + ("up",),
            uv={"north": [0, 0, 6, 13], "south": [0, 0, 6, 13], "east": [0, 0, 1, 13], "west": [5, 0, 6, 13],
                "up": [10, 5, 16, 6]}, name="pole2_side_n"),
        box([5, 14, 10], [11, 26.995, 11], pole, faces=SIDES + ("up",),
            uv={"north": [0, 0, 6, 13], "south": [0, 0, 6, 13], "east": [0, 0, 1, 13], "west": [5, 0, 6, 13],
                "up": [10, 0, 16, 1]}, name="pole2_side_s"),
        # Brass yoke: a bar across the top and a plate on each side of the wheel, with the axle between them.
        box([6, 11.5, 3], [10, 13.5, 13], "#brass", name="yoke_bar"),
        box([6, 4, 3], [10, 11.5, 5], "#brass", name="yoke_plate_n"),
        box([6, 4, 11], [10, 11.5, 13], "#brass", name="yoke_plate_s"),
        box([7, 4.5, 5], [9, 6.5, 11], "#brass", faces=("up", "down"), name="axle"),
    ]
    write_model("block/trip_hammer/grinding_head", {
        "textures": {"pole": "%s:block/trip_hammer/pole" % MOD, "brass": "create:block/brass_casing",
                     "particle": "create:block/brass_casing"},
        "elements": e,
    })


def wheel_model():
    h = 3.9
    e = []
    for i, angle in enumerate((0, 22.5, 45, -22.5)):
        inset = 0.01 * i
        el = box([8 - h, 8 - h, 5 + inset], [8 + h, 8 + h, 11 - inset],
                 {"north": "#face", "south": "#face", "east": "#rim", "west": "#rim", "up": "#rim", "down": "#rim"},
                 uv={"north": [2, 2, 14, 14], "south": [2, 2, 14, 14], "east": [0, 0, 16, 6], "west": [0, 0, 16, 6],
                     "up": [0, 0, 16, 6], "down": [0, 0, 16, 6]}, name="wheel%d" % i)
        if angle:
            el["rotation"] = {"angle": angle, "axis": "z", "origin": [8, 8, 8]}
        e.append(el)
    e.append(box([7, 7, 4.5], [9, 9, 11.5], "#hub", faces=("north", "south"), uv=[6, 6, 10, 10], name="hub"))
    write_model("block/trip_hammer/grinding_wheel", {
        "textures": {"face": "minecraft:block/grindstone_side", "rim": "minecraft:block/grindstone_round",
                     "hub": "create:block/brass_casing", "particle": "minecraft:block/grindstone_side"},
        "elements": e,
    })


def item_texture():
    from PIL import Image
    from workshop_common import ramp_colour
    img = Image.new("RGBA", (16, 16), (0, 0, 0, 0))
    px = img.load()
    c = 7.5
    for y in range(16):
        for x in range(16):
            dx, dy = x - c, y - c
            r = math.hypot(dx, dy)
            if r > 7.2:
                continue
            light = 0.55 - (dx + dy) / 26.0
            if r > 6.2:
                light -= 0.28  # rim shadow
            elif 4.6 < r < 5.2:
                light -= 0.12  # groove
            if (x * 7 + y * 13) % 11 == 0 and r > 2.8:
                light -= 0.08  # grit
            if r <= 2.6:
                light = 0.8 - (dx + dy) / 8.0
                if r < 1.0:
                    px[x, y] = (30, 24, 20, 255)
                    continue
                px[x, y] = ramp_colour(BRASS, light) + (255,)
                continue
            px[x, y] = ramp_colour(STONE, light) + (255,)
    save_texture("item/grinding_wheel", img)


def item_model():
    out = MODELS / "item" / "grinding_wheel.json"
    out.write_text(json.dumps({"parent": "minecraft:item/generated",
                               "textures": {"layer0": "%s:item/grinding_wheel" % MOD}}, indent=2) + "\n")


if __name__ == "__main__":
    head_model()
    wheel_model()
    item_texture()
    item_model()
    print("Grinding Wheel assets written.")

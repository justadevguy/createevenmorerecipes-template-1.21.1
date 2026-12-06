#!/usr/bin/env python3
"""Generates the Copper Kettle (FR6) assets.

Usage (from the repo root, needs Pillow): python3 tools/frontier/gen_copper_kettle.py

Models (models/block/): copper_kettle.json and copper_kettle_lit.json (the same model, the lit one with the glowing
firebox front): a Create copper casing firebox with a door in front, and on it a round copper kettle (an octagon built
from two boxes and a box turned 45 degrees), a lid with a knob, a spout on the front and a pressure gauge on the right
side. The model is 13 deep so the shaft (Create's half shaft, drawn by the block entity's renderer / visual) sticks out
of the back. The item model parents the block model. Textures (textures/block/copper_kettle/): front.png and
front_lit.png (a furnace front recoloured to copper; the lit one keeps the flames) and gauge.png (a drawn dial). Also
writes the blockstate (facing, lit) and the loot table. The rest uses Create's and vanilla's own copper textures.
"""

import json
import sys
from pathlib import Path

sys.path.insert(0, str(Path(__file__).resolve().parent.parent / "workshop"))
from workshop_common import (ASSETS, MOD, ROOT, box, minecraft_texture, ramp_colour, save_texture, write_model)

ID = "copper_kettle"
DATA = ROOT / "src/main/resources/data/createevenmorerecipes"
COPPER = [(0.0, (46, 24, 16)), (0.45, (146, 82, 52)), (1.0, (224, 150, 106))]


def textures(lit):
    return {
        "front": "%s:block/%s/%s" % (MOD, ID, "front_lit" if lit else "front"),
        "casing": "create:block/copper_casing",
        "body": "minecraft:block/copper_block",
        "lid": "minecraft:block/cut_copper",
        "gauge": "%s:block/%s/gauge" % (MOD, ID),
        "particle": "create:block/copper_casing",
    }


def elements():
    e = []
    # Firebox: the door on the front (north), casing elsewhere. 13 deep: the shaft pokes out of the back.
    e.append(box([0, 0, 0], [16, 6, 13], {"north": "#front", "east": "#casing", "south": "#casing", "west": "#casing",
                                         "up": "#casing", "down": "#casing"}, name="firebox"))
    # The kettle body: a cross of two boxes and a box turned 45 degrees make an octagon.
    e.append(box([1.5, 6, 3.5], [14.5, 13, 9.5], "#body", name="body_x"))
    e.append(box([3.5, 6, 0], [12.5, 13, 13], "#body", name="body_z"))
    turned = box([3.5, 6, 2], [12.5, 13, 11], "#body", name="body_turned")
    turned["rotation"] = {"angle": 45, "axis": "y", "origin": [8, 6, 6.5]}
    e.append(turned)
    # Lid and knob.
    e.append(box([3, 13, 1.5], [13, 14, 11.5], "#lid", name="lid_x"))
    e.append(box([2, 13, 2.5], [14, 14, 10.5], "#lid", name="lid_z"))
    e.append(box([7, 14, 5.5], [9, 15.5, 7.5], "#lid", name="knob"))
    # Spout on the front.
    e.append(box([6.5, 9.5, -0.5], [9.5, 11.5, 1], "#lid", name="spout_base"))
    e.append(box([7, 11, -2], [9, 12.5, -0.5], "#lid", name="spout_tip"))
    # Pressure gauge on the right side (east when the door faces north): the dial on its outer face.
    gauge = box([14, 8, 4.5], [16, 12, 8.5], "#lid", name="gauge")
    gauge["faces"]["east"] = {"uv": [0, 0, 16, 16], "texture": "#gauge"}
    e.append(gauge)
    return e


def model(lit):
    return {"parent": "minecraft:block/block", "textures": textures(lit), "elements": elements()}


def front_textures():
    """The furnace front in copper; the lit one keeps the flame pixels of the furnace's lit front."""
    from PIL import Image
    off = minecraft_texture("block/furnace_front")
    on = minecraft_texture("block/furnace_front_on")
    lums = [0.299 * p[0] + 0.587 * p[1] + 0.114 * p[2] for p in off.getdata()]
    lo, hi = min(lums), max(lums)
    unlit = Image.new("RGBA", off.size)
    lit = Image.new("RGBA", off.size)
    for y in range(off.height):
        for x in range(off.width):
            p = off.getpixel((x, y))
            t = (0.299 * p[0] + 0.587 * p[1] + 0.114 * p[2] - lo) / ((hi - lo) or 1)
            c = ramp_colour(COPPER, t) + (255,)
            unlit.putpixel((x, y), c)
            q = on.getpixel((x, y))
            lit.putpixel((x, y), q if q[:3] != p[:3] else c)
    return unlit, lit


def gauge_texture():
    """A round pressure gauge: copper bezel, cream dial with ticks, a red needle."""
    from PIL import Image
    img = Image.new("RGBA", (16, 16))
    cx = cy = 7.5
    for y in range(16):
        for x in range(16):
            d = ((x - cx) ** 2 + (y - cy) ** 2) ** 0.5
            if d <= 3.6:
                c = (236, 226, 196, 255)
            elif d <= 5.2:
                c = (96, 52, 30, 255)
            elif d <= 7.4:
                c = (176, 100, 64, 255)
            else:
                c = (146, 82, 52, 255)
            img.putpixel((x, y), c)
    for x, y in ((7, 5), (8, 5), (5, 6), (10, 6), (4, 8), (11, 8)):
        img.putpixel((x, y), (60, 40, 30, 255))
    for x, y in ((8, 8), (9, 7), (10, 6)):
        img.putpixel((x, y), (200, 30, 24, 255))
    img.putpixel((7, 8), (40, 40, 40, 255))
    return img


def write_json(path, data):
    path.parent.mkdir(parents=True, exist_ok=True)
    path.write_text(json.dumps(data, indent=2) + "\n")


def main():
    write_model("block/" + ID, model(False))
    write_model("block/%s_lit" % ID, model(True))
    write_json(ASSETS / "models/item" / (ID + ".json"), {"parent": "%s:block/%s" % (MOD, ID)})

    unlit, lit = front_textures()
    save_texture("block/%s/front" % ID, unlit)
    save_texture("block/%s/front_lit" % ID, lit)
    save_texture("block/%s/gauge" % ID, gauge_texture())

    variants = {}
    for facing, y in (("north", 0), ("east", 90), ("south", 180), ("west", 270)):
        for is_lit in (False, True):
            entry = {"model": "%s:block/%s%s" % (MOD, ID, "_lit" if is_lit else "")}
            if y:
                entry["y"] = y
            variants["facing=%s,lit=%s" % (facing, str(is_lit).lower())] = entry
    write_json(ASSETS / "blockstates" / (ID + ".json"), {"variants": variants})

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
    print("Wrote the Copper Kettle models, textures, blockstate and loot table.")


if __name__ == "__main__":
    main()

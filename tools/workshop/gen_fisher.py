#!/usr/bin/env python3
"""Generates the Mechanical Fisher and Compressed Mechanical Fisher models, blockstates and textures.

Usage (from the repo root): python3 tools/workshop/gen_fisher.py

Models (models/block/mechanical_fisher/), drawn for the shaft entering from the NORTH face (FACING = south; the
blockstate turns it) and, for a shaft on top, `block_top` (FACING = down):
  block.json      the static frame: casing roof, back plate, cheeks, front plate and a wooden floor with a hole
  block_top.json  the same frame for a shaft on top (four posts, roof, floor)
  spool.json      the partial that spins with the shaft: a drum with string wound on it between two flanges and a Create
                  shaft stub toward SOUTH (the renderer and the Flywheel visual turn it to the shaft side)
  line.json       a one-block fishing line (its top at y = 16), squashed to length by the renderer
  net.json        the net bag at the end of the line, bobbing in the pool
  item.json       frame and spool, for the item and the JEI icon
models/block/compressed_mechanical_fisher/ are children that swap textures: dark copper casing, dark oak, bronze flanges.
"""

import sys
from pathlib import Path

sys.path.insert(0, str(Path(__file__).resolve().parent))
from workshop_common import (BRONZE, DARK_COPPER, MOD, box, child_model, create_texture, recolour, save_texture,
                             write_model)

BASE = "mechanical_fisher"
COMP = "compressed_mechanical_fisher"

TEXTURES = {
    "casing": "create:block/andesite_casing",
    "wood": "minecraft:block/spruce_planks",
    "flange": "create:block/andesite_casing",
    "spool": "%s:block/%s/spool" % (MOD, BASE),
    "line": "%s:block/%s/line" % (MOD, BASE),
    "net": "%s:block/%s/net" % (MOD, BASE),
    "axis": "create:block/axis",
    "axis_top": "create:block/axis_top",
}


def floor():
    """A wooden floor with a 3x3 pixel hole in the middle for the line."""
    return [
        box([3, 3, 3], [13, 4, 6.5], "#wood", name="floor_n"),
        box([3, 3, 9.5], [13, 4, 13], "#wood", name="floor_s"),
        box([3, 3, 6.5], [6.5, 4, 9.5], "#wood", name="floor_w"),
        box([9.5, 3, 6.5], [13, 4, 9.5], "#wood", name="floor_e"),
    ]


def frame_side():
    return [
        box([0, 12, 0], [16, 16, 16], "#casing", name="roof"),
        box([2, 3, 0.1], [14, 12, 3], "#casing", name="back_plate"),
        box([0, 3, 3], [2, 12, 13], "#casing", name="cheek_w"),
        box([14, 3, 3], [16, 12, 13], "#casing", name="cheek_e"),
        box([2, 3, 13], [14, 12, 16], "#casing", name="front_plate"),
    ] + floor()


def frame_top():
    e = [box([0, 12, 0], [16, 15.9, 16], "#casing", name="roof")]
    for i, (x, z) in enumerate([(0, 0), (13, 0), (0, 13), (13, 13)]):
        e.append(box([x, 3, z], [x + 3, 12, z + 3], "#casing", name="post%d" % i))
    return e + floor()


def spool():
    return [
        box([7, 7, 8], [9, 9, 16], {f: "#axis" for f in ("north", "east", "south", "west")}
            | {"up": "#axis", "down": "#axis"},
            uv={"north": [7, 7, 9, 9], "south": [7, 7, 9, 9], "east": [0, 7, 8, 9], "west": [0, 7, 8, 9],
                "up": [0, 7, 8, 9], "down": [0, 7, 8, 9]}, name="stub"),
        box([5.5, 5.5, 5.5], [10.5, 10.5, 10.5], "#spool", name="string"),
        box([4, 4, 4], [12, 12, 5.5], "#flange", name="flange_back"),
        box([4, 4, 10.5], [12, 12, 12], "#flange", name="flange_front"),
    ]


def line():
    return [box([7.5, 0, 7.5], [8.5, 16, 8.5], "#line", name="line")]


def net():
    return [
        box([7.5, -2, 7.5], [8.5, 1, 8.5], "#line", name="knot"),
        box([5.5, -7, 5.5], [10.5, -2, 10.5], "#net", name="bag"),
    ]


def model(elements, keys, cutout=False):
    m = {"parent": "minecraft:block/block", "textures": {k: TEXTURES[k] for k in keys} | {"particle": TEXTURES["casing"]}}
    if cutout:
        m["render_type"] = "minecraft:cutout"
    m["elements"] = elements
    return m


def string_texture():
    from PIL import Image
    img = Image.new("RGBA", (16, 16))
    px = img.load()
    for y in range(16):
        for x in range(16):
            wound = (x + (y % 2)) % 4 == 0
            px[x, y] = (196, 192, 180, 255) if wound else (232, 230, 220, 255)
    return img


def line_texture():
    from PIL import Image
    img = Image.new("RGBA", (16, 16))
    px = img.load()
    for y in range(16):
        for x in range(16):
            px[x, y] = (226, 224, 214, 255) if (x + y) % 3 else (200, 198, 188, 255)
    return img


def net_texture(tint=None):
    from PIL import Image
    img = Image.new("RGBA", (16, 16), (0, 0, 0, 0))
    px = img.load()
    for y in range(16):
        for x in range(16):
            if (x + y) % 4 == 0 or (x - y) % 4 == 0:
                c = (196, 164, 104, 255)
                if tint:
                    c = tuple(min(255, int(v * t)) for v, t in zip(c, tint)) + (255,)
                px[x, y] = c
    return img


def blockstate(name):
    side = "%s:block/%s/block" % (MOD, name)
    top = "%s:block/%s/block_top" % (MOD, name)
    return {"variants": {
        "facing=south": {"model": side},
        "facing=west": {"model": side, "y": 90},
        "facing=north": {"model": side, "y": 180},
        "facing=east": {"model": side, "y": 270},
        "facing=down": {"model": top},
        "facing=up": {"model": top, "x": 180},
    }}


def main():
    import json
    from workshop_common import ASSETS
    base_keys = ("casing", "wood", "flange")
    write_model("block/%s/block" % BASE, model(frame_side(), base_keys))
    write_model("block/%s/block_top" % BASE, model(frame_top(), base_keys))
    write_model("block/%s/spool" % BASE, model(spool(), ("axis", "flange", "spool")))
    write_model("block/%s/line" % BASE, model(line(), ("line",)))
    write_model("block/%s/net" % BASE, model(net(), ("line", "net"), cutout=True))
    write_model("block/%s/item" % BASE, model(frame_side() + spool(), base_keys + ("axis", "spool")))

    comp_tex = {
        "casing": "%s:block/%s/casing" % (MOD, COMP),
        "wood": "minecraft:block/dark_oak_planks",
        "flange": "%s:block/%s/flange" % (MOD, COMP),
        "particle": "%s:block/%s/casing" % (MOD, COMP),
    }
    for part in ("block", "block_top", "item"):
        write_model("block/%s/%s" % (COMP, part), child_model("%s:block/%s/%s" % (MOD, BASE, part), comp_tex))
    write_model("block/%s/spool" % COMP, child_model("%s:block/%s/spool" % (MOD, BASE),
                                                     {"flange": comp_tex["flange"], "particle": comp_tex["casing"]}))
    write_model("block/%s/line" % COMP, child_model("%s:block/%s/line" % (MOD, BASE), {"particle": comp_tex["casing"]}))
    write_model("block/%s/net" % COMP, child_model("%s:block/%s/net" % (MOD, BASE),
                                                   {"net": "%s:block/%s/net" % (MOD, COMP), "particle": comp_tex["casing"]}))

    states = ASSETS / "blockstates"
    for name in (BASE, COMP):
        (states / (name + ".json")).write_text(json.dumps(blockstate(name), indent=2) + "\n")
        item = ASSETS / "models/item" / (name + ".json")
        item.write_text(json.dumps({"parent": "%s:block/%s/item" % (MOD, name)}, indent=2) + "\n")

    save_texture("block/%s/spool" % BASE, string_texture())
    save_texture("block/%s/line" % BASE, line_texture())
    save_texture("block/%s/net" % BASE, net_texture())
    save_texture("block/%s/casing" % COMP, recolour(create_texture("block/andesite_casing"), DARK_COPPER))
    save_texture("block/%s/flange" % COMP, recolour(create_texture("block/copper_casing"), BRONZE))
    save_texture("block/%s/net" % COMP, net_texture((1.0, 1.1, 1.3)))
    print("Wrote the Mechanical Fisher models, blockstates and textures.")


if __name__ == "__main__":
    main()

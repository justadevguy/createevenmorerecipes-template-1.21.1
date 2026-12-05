#!/usr/bin/env python3
"""Generates the Bellows models (standard library only).

Usage (from the repo root): python3 tools/workshop/gen_bellows.py

Everything is modelled with the nozzle pointing SOUTH (+Z), like Create's own directional partials (the Flywheel
visual and CachedBuffers.partialFacing turn it to the block's facing). models/block/bellows/:
  block.json  the static frame drawn by the game (back plate on the shaft, four guide rails), turned by the blockstate
  body.json   the leather body and its pleats, squashed along Z by the renderer (anchored at the back plate)
  head.json   the front plate and nozzle, slid towards the back by the renderer
  item.json   all three at rest, for the item and the JEI icon
"""

import sys
from pathlib import Path

sys.path.insert(0, str(Path(__file__).resolve().parent))
from workshop_common import box, write_model

TEXTURES = {
    "casing": "create:block/andesite_casing",
    "planks": "minecraft:block/spruce_planks",
    "leather": "minecraft:block/brown_wool",
    "particle": "create:block/andesite_casing",
}


def frame():
    e = [box([1, 1, 2], [15, 15, 5], "#casing", name="back_plate")]
    for i, (x, y) in enumerate([(1.5, 1.5), (12, 1.5), (1.5, 12), (12, 12)]):
        e.append(box([x, y, 5], [x + 2.5, y + 2.5, 14], "#planks", name="rail%d" % i))
    return e


def body():
    e = [box([3.5, 3.5, 5], [12.5, 12.5, 13], "#leather", name="leather")]
    # Three wooden pleat rings around the leather: they squash with it.
    for i, z in enumerate((6, 8.5, 11)):
        e.append(box([3, 3, z], [13, 13, z + 1], "#planks", name="pleat%d" % i))
    return e


def head():
    return [
        box([1, 1, 13], [15, 15, 15], "#planks", name="plate"),
        box([5.5, 5.5, 15], [10.5, 10.5, 16], "#casing", name="nozzle"),
    ]


def model(elements, keys):
    return {
        "parent": "minecraft:block/block",
        "textures": {k: TEXTURES[k] for k in keys} | {"particle": TEXTURES["particle"]},
        "elements": elements,
    }


def main():
    write_model("block/bellows/block", model(frame(), ("casing", "planks")))
    write_model("block/bellows/body", model(body(), ("leather", "planks")))
    write_model("block/bellows/head", model(head(), ("casing", "planks")))
    write_model("block/bellows/item", model(frame() + body() + head(), ("casing", "planks", "leather")))
    print("Wrote the Bellows models.")


if __name__ == "__main__":
    main()

#!/usr/bin/env python3
"""Generates the Pot Still and Compressed Pot Still assets and the Spent Grain texture (Frontier FR7).

Usage (from the repo root): python3 tools/frontier/gen_pot_still.py

Writes:
- models/block/<id>/block.json: a copper pot (an octagonal belly, a stepped shoulder and a neck) on a copper-casing
  base, with a swan-neck pipe that leaves the neck and points north (the blockstate turns it with `facing`). The
  Compressed model is a child that swaps the textures for the bronze-recoloured ones written below.
- textures/block/compressed_pot_still/{casing,copper,band}.png: Create's casing in the Compressed machines' dark copper,
  vanilla copper blocks in bronze.
- blockstates/<id>.json (four `facing` variants), loot_table/blocks/<id>.json, models/item/<id>.json.
- textures/item/spent_grain.png and models/item/spent_grain.json.
The shared lists (`mineable/pickaxe`, `frontier_items`) are edited by hand, not here.
"""

import json
import random
import sys
from pathlib import Path

sys.path.insert(0, str(Path(__file__).resolve().parent.parent / "workshop"))
from workshop_common import (ASSETS, BRONZE, DARK_COPPER, MOD, ROOT, box, child_model, create_texture,
                             minecraft_texture, recolour, save_texture, write_model)

DATA = ROOT / "src/main/resources/data" / MOD
STILL = "pot_still"
COMPRESSED = "compressed_pot_still"

TEXTURES = {
    "casing": "create:block/copper_casing",
    "copper": "minecraft:block/copper_block",
    "band": "minecraft:block/cut_copper",
    "particle": "minecraft:block/copper_block",
}
COMPRESSED_TEXTURES = {k: "%s:block/%s/%s" % (MOD, COMPRESSED, k) for k in ("casing", "copper", "band")}
COMPRESSED_TEXTURES["particle"] = COMPRESSED_TEXTURES["copper"]


def octagon(y0, y1, inset, tex, name):
    """A rounded (octagonal) slab: two crossing boxes and a middle one, `inset` units in from the 16x16 edge."""
    i, j = inset, inset + 2
    return [
        box([i, y0, j], [16 - i, y1, 16 - j], tex, name=name + "_x"),
        box([j, y0, i], [16 - j, y1, 16 - i], tex, name=name + "_z"),
        box([i + 1, y0, i + 1], [15 - i, y1, 15 - i], tex, name=name + "_mid"),
    ]


def pot():
    e = [box([0, 0, 0], [16, 3, 16], "#casing", name="base")]
    # Fire collar: a darker band between the base and the belly.
    e.append(box([2, 3, 2], [14, 4, 14], "#band", name="collar"))
    e += octagon(4, 9, 1, "#copper", "belly")
    e += octagon(9, 11, 3, "#band", "shoulder")
    e.append(box([5, 11, 5], [11, 13, 11], "#copper", name="dome"))
    e.append(box([6.5, 13, 6.5], [9.5, 14.5, 9.5], "#band", name="neck"))
    # Swan neck: up from the neck, out to the north edge and down into a little cap (north is -z).
    e.append(box([7, 14.5, 7], [9, 16, 9], "#copper", name="swan_riser"))
    e.append(box([7, 14, 0], [9, 16, 9], "#copper", name="swan_arm"))
    e.append(box([6.5, 13.5, 0], [9.5, 16.5, 1.5], "#band", name="swan_collar"))
    e.append(box([7, 10, 0], [9, 13.5, 2], "#copper", name="swan_drop"))
    return e


def model():
    return {"parent": "minecraft:block/block", "textures": TEXTURES, "elements": pot()}


def spent_grain_texture():
    from PIL import Image
    rng = random.Random(7)
    img = Image.new("RGBA", (16, 16), (0, 0, 0, 0))
    px = img.load()
    palette = [(0x6B, 0x55, 0x30), (0x8A, 0x73, 0x40), (0xB5, 0x9A, 0x5B), (0xD4, 0xBC, 0x7E)]
    # A damp mound of husks: an ellipse of dark pixels, lit from the top left.
    for y in range(16):
        for x in range(16):
            dx, dy = (x - 7.5) / 6.5, (y - 10) / 4.2
            if dx * dx + dy * dy <= 1.0 and y >= 5:
                lit = 2 - min(2, int(dy + 1.4) + (1 if dx > 0.4 else 0)) + rng.randint(-1, 1)
                px[x, y] = palette[max(0, min(3, 1 + lit))] + (255,)
    # Loose husks on top.
    for _ in range(9):
        x, y = rng.randint(3, 12), rng.randint(5, 9)
        px[x, y] = palette[rng.randint(1, 3)] + (255,)
        if x + 1 < 16:
            px[x + 1, y] = palette[rng.randint(0, 2)] + (255,)
    # Dark outline underneath.
    for y in range(15, 0, -1):
        for x in range(16):
            if px[x, y][3] == 0 and px[x, y - 1][3] > 0:
                px[x, y] = (0x3E, 0x30, 0x1A, 255)
    return img


def write_json(path, data):
    path.parent.mkdir(parents=True, exist_ok=True)
    path.write_text(json.dumps(data, indent=2) + "\n")


def blockstate(block_id):
    turns = {"north": 0, "east": 90, "south": 180, "west": 270}
    variants = {}
    for facing, y in turns.items():
        v = {"model": "%s:block/%s/block" % (MOD, block_id)}
        if y:
            v["y"] = y
        variants["facing=" + facing] = v
    return {"variants": variants}


def loot(block_id):
    return {
        "type": "minecraft:block",
        "pools": [{
            "rolls": 1.0,
            "bonus_rolls": 0.0,
            "entries": [{"type": "minecraft:item", "name": "%s:%s" % (MOD, block_id)}],
            "conditions": [{"condition": "minecraft:survives_explosion"}],
        }],
        "random_sequence": "%s:blocks/%s" % (MOD, block_id),
    }


def main():
    write_model("block/%s/block" % STILL, model())
    write_model("block/%s/block" % COMPRESSED, child_model("%s:block/%s/block" % (MOD, STILL), COMPRESSED_TEXTURES))
    save_texture("block/%s/casing" % COMPRESSED, recolour(create_texture("block/copper_casing"), DARK_COPPER))
    save_texture("block/%s/copper" % COMPRESSED, recolour(minecraft_texture("block/copper_block"), BRONZE))
    save_texture("block/%s/band" % COMPRESSED, recolour(minecraft_texture("block/cut_copper"), BRONZE))
    for block_id in (STILL, COMPRESSED):
        write_json(ASSETS / "blockstates" / (block_id + ".json"), blockstate(block_id))
        write_json(DATA / "loot_table/blocks" / (block_id + ".json"), loot(block_id))
        write_json(ASSETS / "models/item" / (block_id + ".json"), {"parent": "%s:block/%s/block" % (MOD, block_id)})
    save_texture("item/spent_grain", spent_grain_texture())
    write_json(ASSETS / "models/item/spent_grain.json",
               {"parent": "minecraft:item/generated", "textures": {"layer0": "%s:item/spent_grain" % MOD}})
    print("Wrote the Pot Still, Compressed Pot Still and Spent Grain assets.")


if __name__ == "__main__":
    main()

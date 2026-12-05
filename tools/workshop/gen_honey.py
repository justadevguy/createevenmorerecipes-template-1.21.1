#!/usr/bin/env python3
"""Generates the Honey Extractor models and textures and the two Apiary Frame item textures.

Usage (from the repo root): python3 tools/workshop/gen_honey.py

Models (models/block/honey_extractor/): block.json is the static frame drawn by the game (bronze plinth, a vat with a
honey pool, a lid ring with an opening and a spigot on the south side), drum.json the partial that spins with the
shaft (a Create shaft with a honeycomb drum and bronze plates), item.json both together. Textures
(textures/block/honey_extractor/): bronze recolours of Create's andesite and copper casings; the drum uses vanilla's
honeycomb block directly. Items (textures/item/): the empty Apiary Frame is oak planks around a string lattice, the
Full one has honeycomb filling it and a drip.
"""

import sys
from pathlib import Path

sys.path.insert(0, str(Path(__file__).resolve().parent))
from workshop_common import (BRONZE, MOD, box, create_texture, minecraft_texture, recolour,
                             save_texture, write_model)

BASE = "honey_extractor"
DARK_BRONZE = [(0.0, (48, 26, 10)), (0.5, (104, 60, 22)), (1.0, (168, 112, 60))]

TEXTURE_KEYS = {
    "casing": "%s:block/%s/casing" % (MOD, BASE),
    "vessel": "%s:block/%s/vessel" % (MOD, BASE),
    "honey": "minecraft:block/honey_block_top",
    "drum": "minecraft:block/honeycomb_block",
    "plate": "%s:block/%s/casing" % (MOD, BASE),
    "axis": "create:block/axis",
    "axis_top": "create:block/axis_top",
    "particle": "%s:block/%s/vessel" % (MOD, BASE),
}


def frame():
    e = [box([0, 0, 0], [16, 4, 16], "#casing", name="plinth")]
    # The vat: four walls on the plinth with a honey pool inside.
    e += [
        box([1, 4, 1], [15, 13, 2.5], "#vessel", name="vat_n"),
        box([1, 4, 13.5], [15, 13, 15], "#vessel", name="vat_s"),
        box([1, 4, 2.5], [2.5, 13, 13.5], "#vessel", name="vat_w"),
        box([13.5, 4, 2.5], [15, 13, 13.5], "#vessel", name="vat_e"),
        box([2.5, 4, 2.5], [13.5, 5.5, 13.5], {"up": "#honey", "north": "#honey", "south": "#honey", "east": "#honey",
                                              "west": "#honey", "down": "#honey"}, name="pool"),
    ]
    # Lid ring with a 10x10 opening over the drum.
    e += [
        box([0, 13, 0], [16, 15, 3], "#casing", name="lid_n"),
        box([0, 13, 13], [16, 15, 16], "#casing", name="lid_s"),
        box([0, 13, 3], [3, 15, 13], "#casing", name="lid_w"),
        box([13, 13, 3], [16, 15, 13], "#casing", name="lid_e"),
    ]
    # Spigot on the south side, just above the plinth.
    e += [
        box([6, 5, 15], [10, 8, 16.5], "#casing", name="spigot"),
        box([7, 4.2, 15.5], [9, 5, 16.2], "#honey", name="drip"),
    ]
    return e


def drum():
    side = [6, 0, 10, 16]
    end = [6, 6, 10, 10]
    return [
        # Shaft from the plinth up to the lid.
        box([7, 4, 7], [9, 15, 9], {f: "#axis" for f in ("north", "east", "south", "west")} | {"up": "#axis_top", "down": "#axis_top"},
            uv={"north": [7, 0, 9, 16], "east": [7, 0, 9, 16], "south": [7, 0, 9, 16], "west": [7, 0, 9, 16],
                "up": [7, 7, 9, 9], "down": [7, 7, 9, 9]}, name="shaft"),
        # The honeycomb drum: two crossed blocks make a fat cross, an eight-sided look in the vat.
        box([3, 6, 5], [13, 12, 11], "#drum", name="drum_x"),
        box([5, 6, 3], [11, 12, 13], "#drum", name="drum_z"),
        # Bronze end plates.
        box([3, 12, 5], [13, 12.8, 11], "#plate", name="top_x"),
        box([5, 12, 3], [11, 12.8, 13], "#plate", name="top_z"),
        box([3, 5.2, 5], [13, 6, 11], "#plate", name="bottom_x"),
        box([5, 5.2, 3], [11, 6, 13], "#plate", name="bottom_z"),
    ]


def model(elements, keys):
    return {
        "parent": "minecraft:block/block",
        "textures": {k: TEXTURE_KEYS[k] for k in keys} | {"particle": TEXTURE_KEYS["particle"]},
        "elements": elements,
    }


def item_textures():
    from PIL import Image
    planks = minecraft_texture("block/oak_planks")
    comb = minecraft_texture("block/honeycomb_block")
    string = (232, 232, 232, 255)
    shade = (170, 170, 170, 255)

    def outline(img):
        px = img.load()
        for y in range(16):
            for x in range(16):
                border = x < 2 or x > 13 or y < 2 or y > 13
                if border:
                    px[x, y] = planks.getpixel((x, y))
        # Darker outer edge so the frame reads at 16px.
        for i in range(16):
            for x, y in ((i, 0), (i, 15), (0, i), (15, i)):
                r, g, b, a = px[x, y]
                px[x, y] = (int(r * .72), int(g * .72), int(b * .72), a)

    empty = Image.new("RGBA", (16, 16), (0, 0, 0, 0))
    outline(empty)
    px = empty.load()
    for x in (5, 10):                            # string, strung both ways
        for y in range(2, 14):
            px[x, y] = string
    for y in (5, 10):
        for x in range(2, 14):
            px[x, y] = string if px[x, y][3] == 0 else shade
    save_texture("item/apiary_frame", empty)

    full = Image.new("RGBA", (16, 16), (0, 0, 0, 0))
    outline(full)
    px = full.load()
    for y in range(2, 14):
        for x in range(2, 14):
            px[x, y] = comb.getpixel((x, y))
    for x, y in ((4, 14), (4, 15), (11, 14), (10, 15), (11, 15)):   # honey dripping out below
        px[x, y] = (236, 160, 20, 255) if y == 14 else (250, 196, 56, 255)
    save_texture("item/full_apiary_frame", full)


def main():
    frame_keys = ("casing", "vessel", "honey")
    drum_keys = ("axis", "axis_top", "drum", "plate")
    write_model("block/%s/block" % BASE, model(frame(), frame_keys))
    write_model("block/%s/drum" % BASE, model(drum(), drum_keys))
    write_model("block/%s/item" % BASE, model(frame() + drum(), frame_keys + drum_keys))
    save_texture("block/%s/casing" % BASE, recolour(create_texture("block/andesite_casing"), DARK_BRONZE))
    save_texture("block/%s/vessel" % BASE, recolour(create_texture("block/copper_casing"), BRONZE))
    item_textures()
    print("Wrote the Honey Extractor models, textures and the Apiary Frame item textures.")


if __name__ == "__main__":
    main()

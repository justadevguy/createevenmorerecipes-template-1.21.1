#!/usr/bin/env python3
"""Generates the Kinetic Sifter and Compressed Kinetic Sifter models, their textures and the six mesh item textures (String, Netting, Iron, Bronze, Steel, Blazesteel) and the Steel Wire icon.

Usage (from the repo root): python3 tools/workshop/gen_sifter.py

Models (models/block/kinetic_sifter/): block.json is the static frame drawn by the game (andesite plinth with a catch
tray, four spruce posts and a top rim), sieve.json the partial that spins with the shaft (a Create shaft, an octagonal
mesh tray with a rim and a hub), item.json both together. The Compressed models are children that swap in the textures
written to textures/block/compressed_kinetic_sifter/ (dark copper casing, bronze frame and mesh). The base sifter uses
Create's andesite casing and vanilla spruce; only the woven tray texture (textures/block/kinetic_sifter/mesh.png) is
drawn. Items (textures/item/): the six meshes, steel_wire, a wooden/metal frame around a woven grid.
"""

import sys
from pathlib import Path

sys.path.insert(0, str(Path(__file__).resolve().parent))
from workshop_common import (BRONZE, DARK_COPPER, MOD, box, child_model, create_texture, recolour, save_texture,
                             write_model)

BASE = "kinetic_sifter"
COMPRESSED = "compressed_kinetic_sifter"
TEXTURES = {
    "casing": "create:block/andesite_casing",
    "frame": "minecraft:block/stripped_spruce_log",
    "mesh": "%s:block/%s/mesh" % (MOD, BASE),
    "axis": "create:block/axis",
    "axis_top": "create:block/axis_top",
    "particle": "create:block/andesite_casing",
}
COMPRESSED_TEXTURES = {
    "casing": "%s:block/%s/casing" % (MOD, COMPRESSED),
    "frame": "%s:block/%s/frame" % (MOD, COMPRESSED),
    "mesh": "%s:block/%s/mesh" % (MOD, COMPRESSED),
    "particle": "%s:block/%s/casing" % (MOD, COMPRESSED),
}


def frame():
    e = [box([0, 0, 0], [16, 4, 16], "#casing", name="plinth")]
    # Catch tray: a low rim round the plinth top, so the sifted items land inside.
    e += [
        box([1, 4, 1], [15, 5, 2], "#casing", name="tray_n"),
        box([1, 4, 14], [15, 5, 15], "#casing", name="tray_s"),
        box([1, 4, 2], [2, 5, 14], "#casing", name="tray_w"),
        box([14, 4, 2], [15, 5, 14], "#casing", name="tray_e"),
    ]
    # Four posts and a top rim with an open middle for the material.
    for i, (x, z) in enumerate([(0, 0), (14, 0), (0, 14), (14, 14)]):
        e.append(box([x, 4, z], [x + 2, 13, z + 2], "#frame", name="post%d" % i))
    e += [
        box([0, 13, 0], [16, 16, 2], "#frame", name="rim_n"),
        box([0, 13, 14], [16, 16, 16], "#frame", name="rim_s"),
        box([0, 13, 2], [2, 16, 14], "#frame", name="rim_w"),
        box([14, 13, 2], [16, 16, 14], "#frame", name="rim_e"),
    ]
    return e


def sieve():
    side = [7, 0, 9, 16]
    end = [7, 7, 9, 9]
    return [
        # The shaft up through the tray to just under the rim.
        box([7, 4, 7], [9, 13, 9], {f: "#axis" for f in ("north", "east", "south", "west")} | {"up": "#axis_top", "down": "#axis_top"},
            uv={"north": side, "east": side, "south": side, "west": side, "up": end, "down": end}, name="shaft"),
        # Octagonal woven tray: two overlapping rectangles, a thin rim and a hub on the shaft.
        box([3, 8, 4.5], [13, 9, 11.5], "#mesh", name="tray_x"),
        box([4.5, 8, 3], [11.5, 9, 13], "#mesh", name="tray_z"),
        box([3, 9, 4.5], [13, 10, 5.3], "#frame", name="rim_n"),
        box([3, 9, 10.7], [13, 10, 11.5], "#frame", name="rim_s"),
        box([3, 9, 5.3], [3.8, 10, 10.7], "#frame", name="rim_w"),
        box([12.2, 9, 5.3], [13, 10, 10.7], "#frame", name="rim_e"),
        box([6, 8, 6], [10, 10, 10], "#casing", name="hub"),
    ]


def model(elements, keys):
    return {
        "parent": "minecraft:block/block",
        "textures": {k: TEXTURES[k] for k in keys} | {"particle": TEXTURES["particle"]},
        "elements": elements,
    }


# ---- Textures --------------------------------------------------------------------------------------------------------

def weave(thread, gap, thread2):
    """A 16x16 opaque woven grid: threads every 4 pixels both ways, over a darker gap colour."""
    from PIL import Image
    img = Image.new("RGBA", (16, 16), gap + (255,))
    px = img.load()
    for y in range(16):
        for x in range(16):
            if x % 4 in (0, 1) and y % 4 in (2, 3) or x % 4 in (2, 3) and y % 4 in (0, 1):
                px[x, y] = thread + (255,)       # over
            elif x % 4 in (0, 1) or y % 4 in (0, 1):
                px[x, y] = thread2 + (255,)      # under
    return img


def item_mesh(name, frame_colour, frame_dark, wire, wire_dark):
    """A 16x16 mesh: a 2px frame around a lattice (transparent gaps), darker outer edge."""
    from PIL import Image
    img = Image.new("RGBA", (16, 16), (0, 0, 0, 0))
    px = img.load()
    for y in range(16):
        for x in range(16):
            if x < 2 or x > 13 or y < 2 or y > 13:
                px[x, y] = (frame_dark if x in (0, 15) or y in (0, 15) else frame_colour) + (255,)
    for i in range(2, 14):
        for k in (4, 8, 11):
            px[k, i] = (wire if i % 2 else wire_dark) + (255,)
            px[i, k] = (wire_dark if i % 2 else wire) + (255,)
    save_texture("item/" + name, img)


def item_wire(name, light, dark):
    """A 16x16 bundle of wire: a diagonal band of tight turns (alternating light and dark bands) with loose ends."""
    from PIL import Image
    img = Image.new("RGBA", (16, 16), (0, 0, 0, 0))
    px = img.load()
    edge = tuple(max(0, c - 70) for c in dark)
    for y in range(16):
        for x in range(16):
            d = x + y - 15           # distance from the anti-diagonal
            along = x - y            # position along the band
            if abs(along) > 11:
                continue
            if abs(d) <= 1:
                px[x, y] = (light if (along // 2) % 2 == 0 else dark) + (255,)
            elif abs(d) == 2:
                px[x, y] = edge + (255,)
    # Loose ends sticking out of both tips.
    for x, y, colour in ((2, 12, light), (1, 13, dark), (13, 2, light), (14, 1, dark)):
        px[x, y] = colour + (255,)
    save_texture("item/" + name, img)


def write_item_model(name):
    import json
    from workshop_common import MODELS
    out = MODELS / "item" / (name + ".json")
    out.write_text(json.dumps({"parent": "minecraft:item/generated",
                               "textures": {"layer0": "%s:item/%s" % (MOD, name)}}, indent=2) + "\n")


def main():
    frame_keys = ("casing", "frame")
    sieve_keys = ("axis", "axis_top", "mesh", "frame", "casing")
    write_model("block/%s/block" % BASE, model(frame(), frame_keys))
    write_model("block/%s/sieve" % BASE, model(sieve(), sieve_keys))
    write_model("block/%s/item" % BASE, model(frame() + sieve(), frame_keys + tuple(k for k in sieve_keys if k not in frame_keys)))

    def swap(keys):
        return {k: COMPRESSED_TEXTURES[k] for k in keys if k in COMPRESSED_TEXTURES} | {"particle": COMPRESSED_TEXTURES["particle"]}

    for part, keys in (("block", frame_keys), ("sieve", sieve_keys), ("item", frame_keys + sieve_keys)):
        write_model("block/%s/%s" % (COMPRESSED, part), child_model("%s:block/%s/%s" % (MOD, BASE, part), swap(keys)))

    save_texture("block/%s/mesh" % BASE, weave((196, 184, 150), (58, 48, 36), (150, 138, 108)))
    save_texture("block/%s/mesh" % COMPRESSED, weave((210, 150, 70), (50, 30, 12), (150, 96, 40)))
    save_texture("block/%s/casing" % COMPRESSED, recolour(create_texture("block/andesite_casing"), DARK_COPPER))
    save_texture("block/%s/frame" % COMPRESSED, recolour(create_texture("block/andesite_casing"), BRONZE))

    wood, wood_dark = (140, 104, 60), (96, 68, 36)
    item_mesh("string_mesh", wood, wood_dark, (236, 236, 232), (170, 170, 166))
    item_mesh("netting_mesh", wood, wood_dark, (206, 176, 120), (150, 122, 78))
    item_mesh("iron_mesh", (150, 150, 156), (96, 96, 104), (216, 216, 222), (140, 140, 148))
    item_mesh("bronze_mesh", (176, 100, 36), (112, 62, 20), (232, 170, 90), (160, 96, 34))
    # Sifter metals update: Steel (blue-grey wire, grey frame), Blazesteel (hot orange-red wire, dark frame), Steel Wire.
    item_mesh("steel_mesh", (122, 132, 148), (62, 70, 84), (206, 216, 230), (118, 130, 148))
    item_mesh("blazesteel_mesh", (58, 38, 34), (30, 18, 16), (255, 128, 40), (190, 52, 22))
    item_wire("steel_wire", (206, 216, 230), (96, 108, 126))
    for name in ("steel_mesh", "blazesteel_mesh", "steel_wire"):
        write_item_model(name)
    print("Wrote the Kinetic Sifter models, textures and the six mesh item textures, plus the Steel Wire icon.")


if __name__ == "__main__":
    main()

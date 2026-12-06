#!/usr/bin/env python3
"""Generates the Glassworks and Compressed Glassworks assets (Frontier FR14).

Usage (from the repo root): python3 tools/frontier/gen_glassworks.py

The Glassworks is a brass-casing furnace turned by a shaft through two opposite sides (blockstate `axis`, x or z).
Models are drawn for axis=z (models/block/glassworks/):
  block.json  the static furnace: a hollow casing box with a glory hole (a glowing opening) on each of the two sides
              that are not on the shaft, a glowing hearth inside and a collar with the shaft hole on each shaft side;
  wheel.json  the partial that spins with the shaft: Create's shaft through the furnace and four glass-blowing
              pipes (iron rods, a glowing gather of glass at the tip) on a hub. Modelled along Z like Create's half
              shaft; the renderer and the Flywheel visual turn it to the block's axis;
  item.json   both together.
Compressed Glassworks models are children that swap in the textures written here (textures/block/compressed_glassworks/:
the casing in the compressed machines' dark copper, the rim and pipes in bronze). The base machine uses Create's brass
casing and axis textures directly; its glowing opening and dark furnace lining are written to
textures/block/glassworks/. Also written: both blockstates (axis=x is the axis=z model turned 90 degrees), loot
tables and item models. Tags (mineable/pickaxe, frontier_items) are hand-listed.
"""

import json
import sys
from pathlib import Path

sys.path.insert(0, str(Path(__file__).resolve().parent.parent / "workshop"))
from workshop_common import (BRONZE, DARK_COPPER, MOD, ROOT, ASSETS, box, child_model, create_texture, minecraft_texture,
                             ramp_colour, recolour, save_texture, write_model)

BASE = "glassworks"
COMPRESSED = "compressed_glassworks"
DATA = ROOT / "src/main/resources/data" / MOD

TEXTURES = {
    "casing": "create:block/brass_casing",
    "rim": "create:block/brass_casing",
    "inner": "%s:block/%s/inner" % (MOD, BASE),
    "glow": "%s:block/%s/glow" % (MOD, BASE),
    "axis": "create:block/axis",
    "axis_top": "create:block/axis_top",
    "rod": "minecraft:block/iron_block",
    "particle": "create:block/brass_casing",
}
COMPRESSED_TEXTURES = {
    "casing": "%s:block/%s/casing" % (MOD, COMPRESSED),
    "rim": "%s:block/%s/rim" % (MOD, COMPRESSED),
    "inner": "%s:block/%s/inner" % (MOD, COMPRESSED),
    "rod": "%s:block/%s/rod" % (MOD, COMPRESSED),
    "particle": "%s:block/%s/casing" % (MOD, COMPRESSED),
}
FRAME_KEYS = ("casing", "rim", "inner", "glow")
WHEEL_KEYS = ("axis", "axis_top", "rod", "glow")


def part(frm, to, tex, name, **faces):
    """A box whose faces use `tex`, except the faces given as keyword arguments (face=texture key)."""
    mapping = {f: faces.get(f, tex) for f in ("north", "east", "south", "west", "up", "down")}
    return box(frm, to, mapping, name=name)


def frame():
    e = []
    # Floor and roof of the chamber (full width, between the shaft collars).
    e.append(part([0, 0, 2], [16, 2, 14], "#casing", "floor", up="#inner"))
    e.append(part([0, 14, 2], [16, 16, 14], "#casing", "roof", down="#inner"))
    # The two side walls, each with an 8x8 glory hole (y 4..12, z 4..12) lined with the rim texture.
    for name, x0, x1, inward in (("west", 0, 2, "east"), ("east", 14, 16, "west")):
        e.append(part([x0, 2, 2], [x1, 4, 14], "#casing", name + "_low", **{inward: "#inner"}))
        e.append(part([x0, 12, 2], [x1, 14, 14], "#casing", name + "_high", **{inward: "#inner"}))
        e.append(part([x0, 4, 2], [x1, 12, 4], "#casing", name + "_front", **{inward: "#inner"}))
        e.append(part([x0, 4, 12], [x1, 12, 14], "#casing", name + "_back", **{inward: "#inner"}))
    # Collars on the shaft sides: a full face with the 4x4 shaft hole.
    for name, z0, z1 in (("north", 0, 2), ("south", 14, 16)):
        e.append(part([0, 0, z0], [16, 6, z1], "#rim", name + "_collar_low"))
        e.append(part([0, 10, z0], [16, 16, z1], "#rim", name + "_collar_high"))
        e.append(part([0, 6, z0], [6, 10, z1], "#rim", name + "_collar_left"))
        e.append(part([10, 6, z0], [16, 10, z1], "#rim", name + "_collar_right"))
    # The glowing hearth on the floor, seen through the glory holes.
    e.append(box([2, 2, 2], [14, 3, 14], "#glow", faces=("up",), name="hearth"))
    return e


def wheel():
    side = [6, 0, 10, 16]
    end = [6, 6, 10, 10]
    shaft = box([6, 6, 0], [10, 10, 16],
                {"north": "#axis_top", "south": "#axis_top", "east": "#axis", "west": "#axis", "up": "#axis", "down": "#axis"},
                uv={"north": end, "south": end, "east": side, "west": side, "up": side, "down": side}, name="shaft")
    # The shaft texture's lines run up the texture: turn it on the faces whose long edge is horizontal.
    for face in ("east", "west"):
        shaft["faces"][face]["rotation"] = 90
    e = [shaft, part([5, 5, 6.5], [11, 11, 9.5], "#rod", "hub")]
    # Four glass-blowing pipes (x and y) with a glowing gather of glass on the tip.
    e += [
        part([7.5, 11, 7.5], [8.5, 12, 8.5], "#rod", "pipe_up"),
        part([7.5, 4, 7.5], [8.5, 5, 8.5], "#rod", "pipe_down"),
        part([11, 7.5, 7.5], [12, 8.5, 8.5], "#rod", "pipe_right"),
        part([4, 7.5, 7.5], [5, 8.5, 8.5], "#rod", "pipe_left"),
        part([7, 12, 7], [9, 14, 9], "#glow", "gather_up"),
        part([7, 2, 7], [9, 4, 9], "#glow", "gather_down"),
        part([12, 7, 7], [14, 9, 9], "#glow", "gather_right"),
        part([2, 7, 7], [4, 9, 9], "#glow", "gather_left"),
    ]
    return e


def model(elements, keys):
    return {
        "parent": "minecraft:block/block",
        "textures": {k: TEXTURES[k] for k in keys} | {"particle": TEXTURES["particle"]},
        "elements": elements,
    }


def hash01(x, y):
    n = (x * 73856093) ^ (y * 19349663) ^ 0x5bd1e995
    n = (n ^ (n >> 13)) * 1274126177 & 0xFFFFFFFF
    return ((n ^ (n >> 16)) & 0xFFFF) / 65535.0


def glow_texture():
    from PIL import Image
    ramp = [(0.0, (150, 40, 8)), (0.45, (232, 104, 18)), (0.75, (255, 176, 52)), (1.0, (255, 236, 140))]
    img = Image.new("RGBA", (16, 16))
    for y in range(16):
        for x in range(16):
            d = ((x - 7.5) ** 2 + (y - 7.5) ** 2) ** 0.5 / 10.6
            t = 1.0 - d * 0.55 + (hash01(x, y) - 0.5) * 0.55
            img.putpixel((x, y), ramp_colour(ramp, t) + (255,))
    return img


def write_json(path, data):
    path.parent.mkdir(parents=True, exist_ok=True)
    path.write_text(json.dumps(data, indent=2) + "\n")


def blockstate(block_id):
    model_id = "%s:block/%s/block" % (MOD, block_id)
    return {"variants": {"axis=z": {"model": model_id}, "axis=x": {"model": model_id, "y": 90}}}


def loot_table(block_id):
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
    write_model("block/%s/block" % BASE, model(frame(), FRAME_KEYS))
    write_model("block/%s/wheel" % BASE, model(wheel(), WHEEL_KEYS))
    write_model("block/%s/item" % BASE, model(frame() + wheel(), FRAME_KEYS + WHEEL_KEYS))

    def swap(keys):
        return {k: COMPRESSED_TEXTURES[k] for k in keys if k in COMPRESSED_TEXTURES} | {"particle": COMPRESSED_TEXTURES["particle"]}

    for name, keys in (("block", FRAME_KEYS), ("wheel", WHEEL_KEYS), ("item", FRAME_KEYS + WHEEL_KEYS)):
        write_model("block/%s/%s" % (COMPRESSED, name), child_model("%s:block/%s/%s" % (MOD, BASE, name), swap(keys)))

    brass = create_texture("block/brass_casing")
    lining = [(0.0, (22, 14, 10)), (1.0, (74, 56, 42))]
    save_texture("block/%s/glow" % BASE, glow_texture())
    save_texture("block/%s/inner" % BASE, recolour(brass, lining))
    save_texture("block/%s/casing" % COMPRESSED, recolour(brass, DARK_COPPER))
    save_texture("block/%s/rim" % COMPRESSED, recolour(brass, BRONZE))
    save_texture("block/%s/inner" % COMPRESSED, recolour(brass, [(0.0, (26, 12, 8)), (1.0, (84, 46, 28))]))
    save_texture("block/%s/rod" % COMPRESSED, recolour(minecraft_texture("block/iron_block"), BRONZE))

    for block_id in (BASE, COMPRESSED):
        write_json(ASSETS / "blockstates" / (block_id + ".json"), blockstate(block_id))
        write_json(DATA / "loot_table" / "blocks" / (block_id + ".json"), loot_table(block_id))
        write_json(ASSETS / "models" / "item" / (block_id + ".json"), {"parent": "%s:block/%s/item" % (MOD, block_id)})
    print("Wrote the Glassworks and Compressed Glassworks models, textures, blockstates, loot tables and item models.")


if __name__ == "__main__":
    main()

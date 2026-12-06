#!/usr/bin/env python3
"""Generates the Galvanizing Vat's textures, models, blockstate and loot table (Frontier stage FR10). Never hand-edit
the output; rerun this.

Usage (from the repo root, needs Pillow):

    python3 tools/frontier/gen_galvanizing_vat.py

An open iron tub with riveted bands on a short andesite frame (Create's andesite casing for the four legs). Output
(assets/createevenmorerecipes, data/createevenmorerecipes):
    textures/block/galvanizing_vat/{body,band,rim,inside}.png
    models/block/galvanizing_vat/block.json, models/item/galvanizing_vat.json, blockstates/galvanizing_vat.json
    loot_table/blocks/galvanizing_vat.json
The tag entries (mineable/pickaxe, frontier_items) are hand-appended lines, not written here. Everything is opaque, so
no cutout render type is needed.
"""

import json
import random
import sys
from pathlib import Path

sys.path.insert(0, str(Path(__file__).resolve().parent.parent / "workshop"))
from workshop_common import ASSETS, ROOT, box, save_texture, write_model  # noqa: E402

from PIL import Image  # noqa: E402

DATA = ROOT / "src/main/resources/data/createevenmorerecipes"

# Iron ramp (dark to light) and the pale zinc spangle of the bath's crust.
IRON = [(0x2E, 0x30, 0x35), (0x45, 0x48, 0x4E), (0x5F, 0x63, 0x6B), (0x7C, 0x81, 0x8A), (0x9C, 0xA2, 0xAB)]
SOOT = [(0x1C, 0x1B, 0x1C), (0x28, 0x26, 0x27), (0x34, 0x31, 0x32)]
ZINC = [(0x7D, 0x8C, 0x94), (0xA4, 0xB4, 0xBC), (0xCF, 0xDA, 0xDF)]


def body():
    """Vertical iron staves, 4 px wide, with a seam, a lit left edge and a little wear."""
    rng = random.Random(1010)
    img = Image.new("RGBA", (16, 16))
    px = img.load()
    for x in range(16):
        stave = x // 4
        base = 2 + (stave * 7 % 3 - 1)
        for y in range(16):
            shade = base
            if x % 4 == 0:
                shade += 1
            elif x % 4 == 3:
                shade -= 1
            if rng.random() < 0.12:
                shade += rng.choice((-1, 1))
            px[x, y] = IRON[max(0, min(4, shade))] + (255,)
    for y in range(16):
        for x in (3, 7, 11, 15):
            px[x, y] = IRON[0] + (255,)
    return img


def band():
    """A riveted iron band: highlight on the top row, shadow on the bottom row, rivets every 4 px on row 1."""
    img = Image.new("RGBA", (16, 16))
    px = img.load()
    for y in range(16):
        for x in range(16):
            colour = IRON[3] if y > 1 else IRON[4]
            if y == 15 or y == 2:
                colour = IRON[1]
            px[x, y] = colour + (255,)
    for x in range(2, 16, 4):
        px[x, 1] = IRON[1] + (255,)
        px[x, 0] = IRON[2] + (255,)
    return img


def rim():
    """The rolled rim: light with a dark lip, so the top reads as a rolled edge."""
    img = Image.new("RGBA", (16, 16))
    px = img.load()
    for y in range(16):
        for x in range(16):
            edge = min(x, y, 15 - x, 15 - y)
            px[x, y] = (IRON[1] if edge == 0 else IRON[3] if edge == 1 else IRON[4]) + (255,)
    return img


def inside():
    """Sooty iron with a crust of pale zinc spangles."""
    rng = random.Random(77)
    img = Image.new("RGBA", (16, 16))
    px = img.load()
    for y in range(16):
        for x in range(16):
            px[x, y] = rng.choice(SOOT) + (255,)
    for _ in range(26):
        x, y = rng.randrange(16), rng.randrange(16)
        px[x, y] = rng.choice(ZINC) + (255,)
        if rng.random() < 0.4:
            px[(x + 1) % 16, y] = ZINC[0] + (255,)
    return img


def faces(side=None, up=None, down=None, **explicit):
    """Face -> texture key dict for box(): `side` for the four sides, then up/down, then explicit overrides."""
    out = {}
    for f in ("north", "east", "south", "west"):
        out[f] = side
    out["up"] = up if up else side
    out["down"] = down if down else side
    out.update(explicit)
    return out


def band_box(frm, to, name):
    """A 0.5 px strip around the tub: the long outer face gets the band texture along its width."""
    w = max(to[0] - frm[0], to[2] - frm[2])
    h = to[1] - frm[1]
    el = box(frm, to, "#band", name=name, uv={"north": [0, 0, w, h], "south": [0, 0, w, h], "east": [0, 0, w, h],
                                              "west": [0, 0, w, h], "up": [0, 0, w, 0.5], "down": [0, 0, w, 0.5]})
    return el


def model():
    els = []
    # Four andesite legs and the base plate.
    for x0, z0 in ((0, 0), (13, 0), (0, 13), (13, 13)):
        els.append(box((x0, 0, z0), (x0 + 3, 4, z0 + 3), "#frame", name="leg"))
    els.append(box((3, 2, 3), (13, 4, 13), "#frame", name="plate"))
    # The tub: floor, then four walls (outside the stave texture, inside the sooty one).
    els.append(box((0.5, 4, 0.5), (15.5, 5, 15.5), faces("#body", up="#inside"), name="floor"))
    els.append(box((0.5, 4, 0.5), (15.5, 14, 2), faces("#body", south="#inside"), name="wall_north"))
    els.append(box((0.5, 4, 14), (15.5, 14, 15.5), faces("#body", north="#inside"), name="wall_south"))
    els.append(box((0.5, 4, 2), (2, 14, 14), faces("#body", east="#inside"), name="wall_west"))
    els.append(box((14, 4, 2), (15.5, 14, 14), faces("#body", west="#inside"), name="wall_east"))
    # Two riveted bands (strips just outside the walls).
    for y0, y1 in ((6, 8), (11, 13)):
        els.append(band_box((0, y0, 0), (16, y1, 0.5), "band_north"))
        els.append(band_box((0, y0, 15.5), (16, y1, 16), "band_south"))
        els.append(band_box((0, y0, 0.5), (0.5, y1, 15.5), "band_west"))
        els.append(band_box((15.5, y0, 0.5), (16, y1, 15.5), "band_east"))
    # The rolled rim on top.
    rim_faces = faces("#rim")
    els.append(box((0, 14, 0), (16, 15, 2), rim_faces, name="rim_north"))
    els.append(box((0, 14, 14), (16, 15, 16), rim_faces, name="rim_south"))
    els.append(box((0, 14, 2), (2, 15, 14), rim_faces, name="rim_west"))
    els.append(box((14, 14, 2), (16, 15, 14), rim_faces, name="rim_east"))
    return {
        "parent": "minecraft:block/block",
        "textures": {
            "frame": "create:block/andesite_casing",
            "body": "createevenmorerecipes:block/galvanizing_vat/body",
            "band": "createevenmorerecipes:block/galvanizing_vat/band",
            "rim": "createevenmorerecipes:block/galvanizing_vat/rim",
            "inside": "createevenmorerecipes:block/galvanizing_vat/inside",
            "particle": "createevenmorerecipes:block/galvanizing_vat/body",
        },
        "elements": els,
    }


def write_json(path, data):
    path.parent.mkdir(parents=True, exist_ok=True)
    path.write_text(json.dumps(data, indent=2) + "\n")


def main():
    for name, img in (("body", body()), ("band", band()), ("rim", rim()), ("inside", inside())):
        save_texture("block/galvanizing_vat/" + name, img)
    write_model("block/galvanizing_vat/block", model())
    write_model("item/galvanizing_vat", {"parent": "createevenmorerecipes:block/galvanizing_vat/block"})
    write_json(ASSETS / "blockstates/galvanizing_vat.json",
               {"variants": {"": {"model": "createevenmorerecipes:block/galvanizing_vat/block"}}})
    write_json(DATA / "loot_table/blocks/galvanizing_vat.json", {
        "type": "minecraft:block",
        "pools": [{
            "rolls": 1.0,
            "bonus_rolls": 0.0,
            "entries": [{"type": "minecraft:item", "name": "createevenmorerecipes:galvanizing_vat"}],
            "conditions": [{"condition": "minecraft:survives_explosion"}],
        }],
        "random_sequence": "createevenmorerecipes:blocks/galvanizing_vat",
    })


if __name__ == "__main__":
    main()

#!/usr/bin/env python3
"""Generates the Hot Blast Stove's assets (Pillow + standard library, deterministic).

Usage (from the repo root): python3 tools/foundry/gen_hot_blast_stove.py

Writes:
  textures/block/hot_blast_stove_{brick,brick_lit,band,outlet,outlet_lit}.png
  models/block/hot_blast_stove{,_lit}.json   (outlet on the NORTH face; the blockstate turns it)
  models/item/hot_blast_stove.json
  blockstates/hot_blast_stove.json           (six facings x lit)
  data/.../loot_table/blocks/hot_blast_stove.json
  (the block also needs: lang block, recipe, tags: those are hand-written files)

The stove is a firebrick octagonal tower (buff ramp) with graphite cast-iron bands (graphite ramp), a graphite dome
on top and a round outlet flange on its front. Lit: embers glow in the mortar and the outlet.
"""

import json
import random
import sys
from pathlib import Path

sys.path.insert(0, str(Path(__file__).resolve().parent.parent / "workshop"))
from workshop_common import ASSETS, MOD, ROOT, TEXTURES, box, ramp_colour, save_texture, write_model  # noqa: E402

from PIL import Image  # noqa: E402

BUFF = [(0.0, (0x6E, 0x5A, 0x44)), (0.25, (0x8C, 0x6A, 0x45)), (0.55, (0xB8, 0x93, 0x5F)),
        (0.8, (0xD9, 0xBE, 0x8A)), (1.0, (0xEB, 0xD9, 0xAE))]
GRAPHITE = [(0.0, (0x1E, 0x1F, 0x22)), (0.35, (0x3B, 0x3D, 0x42)), (0.7, (0x55, 0x58, 0x5E)), (1.0, (0x7A, 0x7E, 0x86))]
MORTAR = (0x6E, 0x5A, 0x44)
EMBER = [(0.0, (0x6E, 0x2A, 0x10)), (0.5, (0xD9, 0x5A, 0x1C)), (1.0, (0xFF, 0xB0, 0x40))]


def brick(lit):
    """Courses of firebrick 4 px tall, 8 px long bricks, staggered; mortar lines (glowing when lit)."""
    rng = random.Random(7)
    img = Image.new("RGBA", (16, 16))
    px = img.load()
    for y in range(16):
        row = y // 4
        offset = 0 if row % 2 == 0 else 4
        for x in range(16):
            horizontal = y % 4 == 3
            vertical = (x + offset) % 8 == 7
            if horizontal or vertical:
                if lit and rng.random() < 0.55:
                    colour = ramp_colour(EMBER, 0.35 + rng.random() * 0.4)
                else:
                    colour = MORTAR
            else:
                t = 0.3 + rng.random() * 0.45 + (0.08 if y % 4 == 0 else 0.0)
                colour = ramp_colour(BUFF, t)
            px[x, y] = colour + (255,)
    return img


def band():
    """A riveted graphite cast-iron band."""
    rng = random.Random(11)
    img = Image.new("RGBA", (16, 16))
    px = img.load()
    for y in range(16):
        for x in range(16):
            t = 0.35 + rng.random() * 0.2
            if y in (0, 15):
                t = 0.08
            elif y in (1, 2):
                t += 0.25
            px[x, y] = ramp_colour(GRAPHITE, t) + (255,)
    for x in (2, 7, 12):
        px[x, 7] = ramp_colour(GRAPHITE, 0.95) + (255,)
        px[x, 8] = ramp_colour(GRAPHITE, 0.1) + (255,)
    return img


def outlet(lit):
    """The round outlet seen from the front: a graphite flange around a dark (or glowing) bore."""
    rng = random.Random(13)
    img = Image.new("RGBA", (16, 16))
    px = img.load()
    for y in range(16):
        for x in range(16):
            d = ((x - 7.5) ** 2 + (y - 7.5) ** 2) ** 0.5
            if d <= 4.5:
                if lit:
                    colour = ramp_colour(EMBER, 1.0 - d / 5.0 + rng.random() * 0.1)
                else:
                    colour = ramp_colour(GRAPHITE, 0.0 + d * 0.015)
            elif d <= 6.5:
                colour = ramp_colour(GRAPHITE, 0.75 - (d - 4.5) * 0.15 + rng.random() * 0.08)
            else:
                colour = ramp_colour(GRAPHITE, 0.3 + rng.random() * 0.15)
            px[x, y] = colour + (255,)
    return img


def octagon(frm_y, to_y, grow, tex, name):
    """An octagonal prism (corners cut by 2 px) from three boxes that do not overlap; `grow` widens it (bands)."""
    lo, hi = 1 - grow, 15 + grow
    cut = 2.0
    wing_lo, wing_hi = lo + cut, hi - cut
    centre = box([wing_lo, frm_y, lo], [wing_hi, to_y, hi], tex, name=name + "_core")
    # The wings' inner faces would sit inside the core: leave them out.
    west = box([lo, frm_y, wing_lo], [wing_lo, to_y, wing_hi], tex, faces=("north", "south", "west", "up", "down"), name=name + "_west")
    east = box([wing_hi, frm_y, wing_lo], [hi, to_y, wing_hi], tex, faces=("north", "south", "east", "up", "down"), name=name + "_east")
    return [centre, west, east]


def stove_model(lit):
    suffix = "_lit" if lit else ""
    textures = {
        "brick": "%s:block/hot_blast_stove_brick%s" % (MOD, suffix),
        "band": "%s:block/hot_blast_stove_band" % MOD,
        "outlet": "%s:block/hot_blast_stove_outlet%s" % (MOD, suffix),
        "particle": "%s:block/hot_blast_stove_brick" % MOD,
    }
    elements = []
    elements += octagon(0, 14, 0, "#brick", "tower")
    # Three graphite bands around the tower, slightly proud of it (the top one stops just under the tower's top
    # face so the two do not share a plane).
    for i, (y0, y1) in enumerate(((1, 3), (6.5, 8.5), (12, 13.95))):
        elements += octagon(y0, y1, 0.4, "#band", "band%d" % i)
    # Domed graphite cap.
    elements.append(box([4, 14, 4], [12, 16, 12], "#band", name="dome"))
    # The outlet flange on the north face, its round face drawn by the outlet texture.
    elements.append(box([4, 4, 0], [12, 12, 1], {
        "north": "#outlet", "south": "#band", "east": "#band", "west": "#band", "up": "#band", "down": "#band"},
        uv={"north": [0, 0, 16, 16]}, name="outlet"))
    return {"parent": "minecraft:block/block", "textures": textures, "elements": elements}


def blockstate():
    rotations = {
        "north": {},
        "east": {"y": 90},
        "south": {"y": 180},
        "west": {"y": 270},
        "up": {"x": 270},
        "down": {"x": 90},
    }
    variants = {}
    for facing, rotation in rotations.items():
        for lit in ("false", "true"):
            variants["facing=%s,lit=%s" % (facing, lit)] = {
                "model": "%s:block/hot_blast_stove%s" % (MOD, "_lit" if lit == "true" else "")} | rotation
    return {"variants": variants}


def loot_table():
    return {
        "type": "minecraft:block",
        "pools": [{
            "rolls": 1.0,
            "bonus_rolls": 0.0,
            "entries": [{"type": "minecraft:item", "name": "%s:hot_blast_stove" % MOD}],
            "conditions": [{"condition": "minecraft:survives_explosion"}],
        }],
        "random_sequence": "%s:blocks/hot_blast_stove" % MOD,
    }


def write_json(path, data):
    path.parent.mkdir(parents=True, exist_ok=True)
    path.write_text(json.dumps(data, indent=2) + "\n")


def main():
    save_texture("block/hot_blast_stove_brick", brick(False))
    save_texture("block/hot_blast_stove_brick_lit", brick(True))
    save_texture("block/hot_blast_stove_band", band())
    save_texture("block/hot_blast_stove_outlet", outlet(False))
    save_texture("block/hot_blast_stove_outlet_lit", outlet(True))
    write_model("block/hot_blast_stove", stove_model(False))
    write_model("block/hot_blast_stove_lit", stove_model(True))
    write_model("item/hot_blast_stove", {"parent": "%s:block/hot_blast_stove" % MOD})
    write_json(ASSETS / "blockstates/hot_blast_stove.json", blockstate())
    write_json(ROOT / "src/main/resources/data" / MOD / "loot_table/blocks/hot_blast_stove.json", loot_table())
    print("Wrote the Hot Blast Stove assets.")


if __name__ == "__main__":
    main()

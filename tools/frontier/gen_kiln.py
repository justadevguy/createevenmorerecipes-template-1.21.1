#!/usr/bin/env python3
"""Generates the assets of Frontier FR4: the Pottery Kiln, the Compressed Pottery Kiln and the 16 glazes.

Usage (from the repo root): python3 tools/frontier/gen_kiln.py   (needs Pillow)

Models (models/block/<id>/): `block.json` (unlit) and `block_lit.json` (door glowing): an andesite-casing plinth, a
brick body with the arched firing door on its north face (the blockstate turns it to `facing`), a casing band, a
stepped roof and a chimney. The Compressed models are children that swap textures to the ones written here
(textures/block/compressed_pottery_kiln/: dark-copper casing, darker bricks, a bronze band and door frame). The base
kiln uses Create's andesite casing and vanilla bricks. Also written: both kilns' blockstates (`facing` x `lit`), loot
tables and item models, and the 16 glaze item models and textures (a clay jar dipped in the dye colour).
"""

import json
import random
import sys
from pathlib import Path

sys.path.insert(0, str(Path(__file__).resolve().parent.parent / "workshop"))
from workshop_common import (ASSETS, BRONZE, DARK_COPPER, MOD, ROOT, box, child_model, create_texture, minecraft_texture,
                             recolour, save_texture, write_model)

DATA = ROOT / "src/main/resources/data" / MOD
BASE = "pottery_kiln"
COMPRESSED = "compressed_pottery_kiln"
# Darker, redder bricks for the Compressed kiln.
DARK_BRICK = [(0.0, (52, 26, 20)), (0.5, (104, 56, 40)), (1.0, (158, 98, 70))]

# Vanilla dye colours (DyeColor textureDiffuseColor), in DyeColor order.
DYES = {
    "white": (249, 255, 254), "orange": (249, 128, 29), "magenta": (199, 78, 189), "light_blue": (58, 179, 218),
    "yellow": (254, 216, 61), "lime": (128, 199, 31), "pink": (243, 139, 170), "gray": (71, 79, 82),
    "light_gray": (157, 157, 151), "cyan": (22, 156, 156), "purple": (137, 50, 184), "blue": (60, 68, 170),
    "brown": (131, 84, 50), "green": (94, 124, 22), "red": (176, 46, 38), "black": (29, 29, 33),
}

TEXTURES = {
    "bricks": "minecraft:block/bricks",
    "casing": "create:block/andesite_casing",
    "trim": "create:block/andesite_casing",
    "front": "%s:block/%s/front" % (MOD, BASE),
    "particle": "minecraft:block/bricks",
}
COMPRESSED_TEXTURES = {
    "bricks": "%s:block/%s/bricks" % (MOD, COMPRESSED),
    "casing": "%s:block/%s/casing" % (MOD, COMPRESSED),
    "trim": "%s:block/%s/trim" % (MOD, COMPRESSED),
    "front": "%s:block/%s/front" % (MOD, COMPRESSED),
    "particle": "%s:block/%s/bricks" % (MOD, COMPRESSED),
}


def elements():
    e = [box([0, 0, 0], [16, 3, 16], "#casing", name="plinth")]
    body_tex = {"north": "#front", "east": "#bricks", "south": "#bricks", "west": "#bricks", "up": "#bricks", "down": "#bricks"}
    e.append(box([1, 3, 1], [15, 12, 15], body_tex, name="body"))
    e.append(box([0.5, 12, 0.5], [15.5, 13, 15.5], "#trim", name="band"))
    e.append(box([2.5, 13, 2.5], [13.5, 14.5, 13.5], "#bricks", name="roof"))
    e.append(box([6, 14.5, 6], [10, 16, 10], "#bricks", name="chimney"))
    return e


# ---- Front texture --------------------------------------------------------------------------------------------------

def opening():
    """The arched door in texture coordinates (the body's north face covers rows 4..12, columns 1..14)."""
    cells = set()
    for row in range(6, 13):
        if row == 6:
            cols = range(6, 10)
        elif row == 7:
            cols = range(5, 11)
        else:
            cols = range(4, 12)
        cells.update((c, row) for c in cols)
    return cells


def draw_front(bricks, frame_colour, lit, seed):
    from PIL import Image
    img = bricks.copy()
    px = img.load()
    hole = opening()
    # Frame: one pixel around the door, inside the face.
    for (c, r) in list(hole):
        for dc in (-1, 0, 1):
            for dr in (-1, 0, 1):
                n = (c + dc, r + dr)
                if n not in hole and 1 <= n[0] <= 14 and 4 <= n[1] <= 12:
                    px[n] = frame_colour + (255,)
    rnd = random.Random(seed)
    for (c, r) in hole:
        if lit:
            t = (r - 6) / 6.0  # 0 at the top of the door, 1 at the sill
            if t < 0.35:
                col = (150 + rnd.randint(0, 25), 40 + rnd.randint(0, 15), 14)
            elif t < 0.75:
                col = (236 + rnd.randint(0, 14), 120 + rnd.randint(0, 30), 26)
            else:
                col = (255, 205 + rnd.randint(0, 30), 90 + rnd.randint(0, 30))
        else:
            col = (22 + rnd.randint(0, 6), 15 + rnd.randint(0, 5), 13)
            if r == 12:
                col = (48 + rnd.randint(0, 8), 38, 34)  # ash on the sill
        px[(c, r)] = col + (255,)
    return img


# ---- Glaze texture --------------------------------------------------------------------------------------------------

def shade(colour, delta):
    return tuple(max(0, min(255, v + delta)) for v in colour)


def glaze_texture(dye):
    from PIL import Image
    img = Image.new("RGBA", (16, 16), (0, 0, 0, 0))
    px = img.load()
    widths = {4: (5, 10), 5: (4, 11), 6: (3, 12), 7: (3, 12), 8: (3, 12), 9: (3, 12), 10: (3, 12), 11: (3, 12),
              12: (4, 11), 13: (5, 10)}
    jar = {(c, r) for r, (lo, hi) in widths.items() for c in range(lo, hi + 1)}
    lid = {(c, r) for r in (2, 3) for c in range(5, 11)}
    cells = jar | lid
    outline = (58, 40, 32)
    clay = (206, 166, 130)
    wood = (150, 108, 68)
    drips = {4, 7, 11}
    for (c, r) in cells:
        edge = any((c + dc, r + dr) not in cells for dc, dr in ((1, 0), (-1, 0), (0, 1), (0, -1)))
        if edge:
            colour = outline
        elif (c, r) in lid:
            colour = shade(wood, 12 if c < 8 else -14)
        else:
            glazed = r <= 9 or (r <= 11 and c in drips)
            base = dye if glazed else clay
            if c <= 5:
                colour = shade(base, 22)
            elif c >= 10:
                colour = shade(base, -30)
            else:
                colour = base
            # A highlight on the shoulder.
            if (c, r) in ((5, 6), (5, 7), (6, 6)):
                colour = shade(colour, 36)
        px[(c, r)] = colour + (255,)
    return img


# ---- Blockstates, loot, items ---------------------------------------------------------------------------------------

def write_json(path, data):
    path.parent.mkdir(parents=True, exist_ok=True)
    path.write_text(json.dumps(data, indent=2) + "\n")


def blockstate(block_id):
    variants = {}
    for facing, y in (("north", 0), ("east", 90), ("south", 180), ("west", 270)):
        for lit in ("false", "true"):
            variant = {"model": "%s:block/%s/%s" % (MOD, block_id, "block_lit" if lit == "true" else "block")}
            if y:
                variant["y"] = y
            variants["facing=%s,lit=%s" % (facing, lit)] = variant
    return {"variants": variants}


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
    write_model("block/%s/block" % BASE, {"parent": "minecraft:block/block", "textures": TEXTURES, "elements": elements()})
    write_model("block/%s/block_lit" % BASE, child_model("%s:block/%s/block" % (MOD, BASE),
                                                         {"front": "%s:block/%s/front_lit" % (MOD, BASE)}))
    write_model("block/%s/block" % COMPRESSED, child_model("%s:block/%s/block" % (MOD, BASE), COMPRESSED_TEXTURES))
    write_model("block/%s/block_lit" % COMPRESSED, child_model("%s:block/%s/block" % (MOD, BASE),
                                                               COMPRESSED_TEXTURES | {"front": "%s:block/%s/front_lit" % (MOD, COMPRESSED)}))

    bricks = minecraft_texture("block/bricks")
    casing = create_texture("block/andesite_casing")
    dark_bricks = recolour(bricks, DARK_BRICK)
    save_texture("block/%s/front" % BASE, draw_front(bricks, (118, 116, 110), False, 11))
    save_texture("block/%s/front_lit" % BASE, draw_front(bricks, (118, 116, 110), True, 12))
    save_texture("block/%s/bricks" % COMPRESSED, dark_bricks)
    save_texture("block/%s/casing" % COMPRESSED, recolour(casing, DARK_COPPER))
    save_texture("block/%s/trim" % COMPRESSED, recolour(casing, BRONZE))
    save_texture("block/%s/front" % COMPRESSED, draw_front(dark_bricks, (164, 89, 22), False, 13))
    save_texture("block/%s/front_lit" % COMPRESSED, draw_front(dark_bricks, (164, 89, 22), True, 14))

    for block_id in (BASE, COMPRESSED):
        write_json(ASSETS / "blockstates" / (block_id + ".json"), blockstate(block_id))
        write_json(DATA / "loot_table/blocks" / (block_id + ".json"), loot_table(block_id))
        write_json(ASSETS / "models/item" / (block_id + ".json"), {"parent": "%s:block/%s/block" % (MOD, block_id)})

    for colour, dye in DYES.items():
        item = "glaze_" + colour
        write_json(ASSETS / "models/item" / (item + ".json"),
                   {"parent": "minecraft:item/generated", "textures": {"layer0": "%s:item/%s" % (MOD, item)}})
        save_texture("item/" + item, glaze_texture(dye))
    print("Wrote the Pottery Kiln models, blockstates, loot tables, textures and the 16 glazes.")


if __name__ == "__main__":
    main()

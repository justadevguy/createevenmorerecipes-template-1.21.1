#!/usr/bin/env python3
"""Generates the Quartz update's Q8 (Storm) assets: Piezo Generator, Tesla Coil, Storm Engine. Never hand-edit them.

Usage (from the repo root, needs Pillow): python3 tools/quartz/gen_storm_blocks.py

All three are Create-style encased shafts: their model parents `create:block/encased_shaft/block` (the item model
`.../item`) with a `casing` texture drawn here (textures/block/quartz_storm/<id>_side.png) and an `opening` texture
(Create's gearbox for the Piezo Generator, this mod's steel casing opening for the other two). Textures are composed from
Create's andesite casing (Piezo Generator) and this mod's steel casing (Tesla Coil, Storm Engine) plus drawn parts in
the Storm Quartz blue (0x6C8FE0), brass rivets and copper wire. Also writes the blockstates (`axis`: the Piezo Generator
is horizontal only), item models and loot tables. No random: a rerun leaves git status clean.
"""

import json
import sys
from pathlib import Path

sys.path.insert(0, str(Path(__file__).resolve().parent.parent / "workshop"))
from PIL import Image
from workshop_common import ASSETS, MOD, ROOT, create_texture, save_texture, write_model

DATA = ROOT / "src/main/resources/data/createevenmorerecipes"
STORM = (0x6C, 0x8F, 0xE0)
STORM_DARK = (0x2A, 0x3C, 0x78)
STORM_MID = (0x4A, 0x68, 0xC0)
STORM_LIGHT = (0xB8, 0xCC, 0xFF)
WHITE = (255, 255, 255)
BRASS = (214, 176, 70)
BRASS_DARK = (110, 80, 20)
COPPER = [(120, 62, 36), (176, 98, 60), (222, 140, 94), (240, 180, 130)]

written = []


def put(img, x, y, c):
    if 0 <= x < 16 and 0 <= y < 16:
        img.putpixel((x, y), tuple(c) + (255,))


def rivets(img, inset=1):
    for x, y in ((inset, inset), (15 - inset, inset), (inset, 15 - inset), (15 - inset, 15 - inset)):
        put(img, x, y, BRASS)


def diamond(img, cx, cy, r, ramp):
    """A faceted crystal: a diamond of radius r lit from the top left. ramp = (dark, mid, light, outline)."""
    dark, mid, light, outline = ramp
    for dy in range(-r, r + 1):
        for dx in range(-r, r + 1):
            d = abs(dx) + abs(dy)
            if d > r:
                continue
            if d == r:
                c = outline
            elif dx + dy < -r // 2:
                c = light
            elif dx + dy > r // 3:
                c = dark
            else:
                c = mid
            put(img, cx + dx, cy + dy, c)
    put(img, cx - r // 2, cy - r // 2, WHITE)


def piezo_side():
    img = create_texture("block/andesite_casing").copy()
    rivets(img)
    # A polished Storm Quartz plate held in a brass frame, with a small spark.
    for x in range(4, 12):
        for y in range(4, 12):
            edge = x in (4, 11) or y in (4, 11)
            put(img, x, y, BRASS_DARK if edge else STORM_DARK)
    diamond(img, 8, 8, 3, (STORM_MID, STORM, STORM_LIGHT, STORM_DARK))
    put(img, 8, 8, STORM_LIGHT)
    return img


def tesla_side():
    img = Image.open(ASSETS / "textures/block/steel_casing.png").convert("RGBA").copy()
    rivets(img)
    # Copper wire wound in three bands around the middle, a bright top edge on each turn.
    for band_y in (3, 7, 11):
        for x in range(2, 14):
            put(img, x, band_y, COPPER[3] if x % 4 == 0 else COPPER[2])
            put(img, x, band_y + 1, COPPER[1])
            put(img, x, band_y + 2, COPPER[0])
    # Spark dots between the bands.
    for x, y in ((3, 6), (9, 6), (6, 10), (12, 10), (4, 14), (11, 14)):
        put(img, x, y, STORM_LIGHT)
    for x, y in ((8, 2), (5, 2)):
        put(img, x, y, STORM)
    return img


def engine_side():
    img = Image.open(ASSETS / "textures/block/steel_casing.png").convert("RGBA").copy()
    rivets(img)
    # A big flawless Storm crystal in a dark inset, white lightning forking out of it.
    for x in range(3, 13):
        for y in range(3, 13):
            put(img, x, y, (14, 18, 38))
    diamond(img, 8, 8, 4, (STORM_MID, STORM, STORM_LIGHT, STORM_DARK))
    for x, y in ((8, 8), (7, 7), (9, 7), (8, 6), (7, 8)):
        put(img, x, y, WHITE if (x, y) == (8, 8) else STORM_LIGHT)
    for path in (((8, 3), (7, 2), (8, 1)), ((12, 8), (13, 9), (14, 8)), ((8, 12), (9, 13), (8, 14)), ((4, 8), (3, 7), (2, 8))):
        for x, y in path:
            put(img, x, y, STORM_LIGHT)
    return img


def write_json(path, data):
    path.parent.mkdir(parents=True, exist_ok=True)
    path.write_text(json.dumps(data, indent=2) + "\n")
    written.append(path)


def loot(block_id):
    return {
        "type": "minecraft:block",
        "pools": [{
            "rolls": 1.0, "bonus_rolls": 0.0,
            "entries": [{"type": "minecraft:item", "name": "%s:%s" % (MOD, block_id)}],
            "conditions": [{"condition": "minecraft:survives_explosion"}],
        }],
        "random_sequence": "%s:blocks/%s" % (MOD, block_id),
    }


def blockstate(model, axes):
    variants = {
        "axis=x": {"model": model, "uvlock": True, "x": 90, "y": 90},
        "axis=y": {"model": model, "uvlock": True},
        "axis=z": {"model": model, "uvlock": True, "x": 90, "y": 180},
    }
    return {"variants": {"axis=%s" % a: variants["axis=%s" % a] for a in axes}}


def main():
    blocks = [
        ("piezo_generator", piezo_side(), "create:block/gearbox", "xz"),
        ("tesla_coil", tesla_side(), "%s:block/steel_casing_opening" % MOD, "xyz"),
        ("storm_engine", engine_side(), "%s:block/steel_casing_opening" % MOD, "xyz"),
    ]
    for block_id, side, opening, axes in blocks:
        tex = "block/quartz_storm/%s_side" % block_id
        save_texture(tex, side)
        textures = {"casing": "%s:%s" % (MOD, tex), "opening": opening, "particle": "%s:%s" % (MOD, tex)}
        write_model("block/%s" % block_id, {"parent": "create:block/encased_shaft/block", "textures": textures})
        write_model("item/%s" % block_id, {"parent": "create:block/encased_shaft/item",
                                           "textures": {"casing": textures["casing"], "opening": opening}})
        write_json(ASSETS / ("blockstates/%s.json" % block_id), blockstate("%s:block/%s" % (MOD, block_id), axes))
        write_json(DATA / ("loot_table/blocks/%s.json" % block_id), loot(block_id))
    print("wrote Q8 Storm assets for %d blocks" % len(blocks))


if __name__ == "__main__":
    main()

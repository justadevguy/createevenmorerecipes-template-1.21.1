#!/usr/bin/env python3
"""Generates the Mercury Still assets (Redstone Synthesis R2).

Usage (from the repo root): python3 tools/redstone/gen_mercury_still.py

Writes:
- textures/block/mercury_still/{base,glass,coil,quicksilver,quicksilver_lit}.png: cast iron plating (0x3A3A3E), a pale
  see-through glass, a silver condenser coil, and the quicksilver in the alembic (dull, and a bright bubbling one).
- models/block/mercury_still/{block,block_lit}.json: a cast-iron base with a glass alembic, a swan-neck arm and a
  silver coil around the neck; the lit model fills the alembic with bubbling quicksilver. Transparent pixels, so cutout.
- blockstates/mercury_still.json (`distilling=false/true`), models/item/mercury_still.json, loot_table/blocks/mercury_still.json.
The shared lists (`mineable/pickaxe`, `redstone_synthesis_items`) are edited by hand, not here.
"""

import json
import random
import sys
from pathlib import Path

sys.path.insert(0, str(Path(__file__).resolve().parent.parent / "workshop"))
from workshop_common import ASSETS, MOD, ROOT, box, save_texture, write_model

DATA = ROOT / "src/main/resources/data" / MOD
ID = "mercury_still"
TEX = "%s:block/%s/" % (MOD, ID)
# R11b tiers: id -> (base colour, rivet colour, extra band colour or None). Each tier gets its own textures and models
# (same shape as the base Still); the Parallel / Routed rows share one model between master and lane, which only
# differ by blockstate (`axis` for the master, `axis` + `positive` for the lane).
TIERS = {
    "compressed_mercury_still": ((0x24, 0x24, 0x2A), (0xC0, 0x9A, 0x4A), (0xC0, 0x9A, 0x4A)),
    "parallel_mercury_still": ((0x8A, 0x2A, 0x2A), (0xE0, 0x8A, 0x80), None),
    "routed_mercury_still": ((0x8A, 0x2A, 0x7A), (0xE0, 0x80, 0xD0), None),
}
ROWS = {"parallel_mercury_still": "parallel_mercury_still_lane", "routed_mercury_still": "routed_mercury_still_lane"}


def noisy(base, spread, seed, alpha=255, edge=None):
    from PIL import Image
    rng = random.Random(seed)
    img = Image.new("RGBA", (16, 16))
    px = img.load()
    for y in range(16):
        for x in range(16):
            d = rng.randint(-spread, spread)
            c = tuple(max(0, min(255, v + d)) for v in base)
            if edge and (x in (0, 15) or y in (0, 15)):
                c = tuple(max(0, min(255, v + edge)) for v in base)
            px[x, y] = c + (alpha,)
    return img


def base_texture(colour=(0x3A, 0x3A, 0x3E), rivet=(0x6A, 0x6A, 0x70), band=None):
    # Cast iron 0x3A3A3E with riveted corners (tiers: recoloured, the Compressed one with two brass bands).
    img = noisy(colour, 4, 11, edge=-10)
    px = img.load()
    if band:
        for y in (5, 10):
            for x in range(1, 15):
                px[x, y] = band + (255,)
    for x, y in ((2, 2), (13, 2), (2, 13), (13, 13)):
        px[x, y] = rivet + (255,)
    return img


def glass_texture():
    from PIL import Image
    img = Image.new("RGBA", (16, 16), (0, 0, 0, 0))
    px = img.load()
    for y in range(16):
        for x in range(16):
            if x in (0, 15) or y in (0, 15):
                px[x, y] = (0xD8, 0xEC, 0xF2, 200)
            elif x in (2, 3) and 2 <= y <= 9:
                px[x, y] = (0xFF, 0xFF, 0xFF, 120)
            else:
                px[x, y] = (0xB8, 0xDA, 0xE6, 70)
    return img


def coil_texture():
    img = noisy((0xC9, 0xCC, 0xD1), 6, 5)
    px = img.load()
    for y in range(0, 16, 4):
        for x in range(16):
            px[x, y] = (0x8A, 0x8E, 0x96, 255)
    return img


def quicksilver_texture(lit):
    from PIL import Image
    rng = random.Random(23 if lit else 29)
    base = (0xE4, 0xF2, 0xFF) if lit else (0xA8, 0xAB, 0xB2)
    img = noisy(base, 10 if lit else 5, 3 if lit else 4)
    px = img.load()
    if lit:
        for _ in range(7):
            x, y = rng.randint(1, 14), rng.randint(1, 14)
            px[x, y] = (0xFF, 0xFF, 0xFF, 255)
            px[x + 1 if x < 15 else x, y] = (0xB8, 0xD8, 0xF4, 255)
    return img


def still(lit, ident=ID):
    tex = "%s:block/%s/" % (MOD, ident)
    e = [box([0, 0, 0], [16, 4, 16], "#base", name="base")]
    e.append(box([1, 4, 1], [15, 6, 15], "#base", name="firebox_collar"))
    e.append(box([2, 6, 2], [14, 7, 14], "#base", name="rim"))
    # The glass alembic: a bulb, a shoulder and a neck.
    e.append(box([3, 7, 3], [13, 12, 13], "#glass", name="bulb"))
    e.append(box([5, 12, 5], [11, 14, 11], "#glass", name="shoulder"))
    e.append(box([6.5, 14, 6.5], [9.5, 16, 9.5], "#glass", name="neck"))
    if lit:
        e.append(box([4, 7.5, 4], [12, 11, 12], "#quicksilver_lit", name="liquid"))
    else:
        e.append(box([4, 7.5, 4], [12, 8.5, 12], "#quicksilver", name="liquid"))
    # The silver condenser coil: three turns round the neck, and an arm to the north side.
    for i, y in enumerate((14.2, 14.9, 15.6)):
        e.append(box([6, y, 6], [10, y + 0.5, 10], "#coil", name="coil_%d" % i))
    e.append(box([7, 12, 0], [9, 13.5, 8], "#coil", name="arm"))
    return {"parent": "minecraft:block/block", "render_type": "minecraft:cutout",
            "textures": {"base": tex + "base", "glass": tex + "glass", "coil": tex + "coil",
                         "quicksilver": tex + "quicksilver", "quicksilver_lit": tex + "quicksilver_lit",
                         "particle": tex + "base"},
            "elements": e}


def write_json(path, data):
    path.parent.mkdir(parents=True, exist_ok=True)
    path.write_text(json.dumps(data, indent=2) + "\n")


def tier_assets(ident, colour, rivet, band):
    save_texture("block/%s/base" % ident, base_texture(colour, rivet, band))
    save_texture("block/%s/glass" % ident, glass_texture())
    save_texture("block/%s/coil" % ident, coil_texture())
    save_texture("block/%s/quicksilver" % ident, quicksilver_texture(False))
    save_texture("block/%s/quicksilver_lit" % ident, quicksilver_texture(True))
    write_model("block/%s/block" % ident, still(False, ident))
    write_model("block/%s/block_lit" % ident, still(True, ident))
    write_json(ASSETS / "models/item" / (ident + ".json"), {"parent": "%s:block/%s/block" % (MOD, ident)})
    m = "%s:block/%s/" % (MOD, ident)
    if ident in ROWS:
        def variants(extra, lane):
            out = {}
            for axis, rot in (("x", {}), ("z", {"y": 90})):
                for lit, model in (("false", "block"), ("true", "block_lit")):
                    for pos in (("false", "true") if lane else (None,)):
                        key = "axis=%s,distilling=%s" % (axis, lit)
                        if pos is not None:
                            key = "axis=%s,distilling=%s,positive=%s" % (axis, lit, pos)
                        out[key] = dict({"model": m + model}, **rot)
            return out
        write_json(ASSETS / "blockstates" / (ident + ".json"), {"variants": variants(None, False)})
        write_json(ASSETS / "blockstates" / (ROWS[ident] + ".json"), {"variants": variants(None, True)})
    else:
        write_json(ASSETS / "blockstates" / (ident + ".json"), {"variants": {
            "distilling=false": {"model": m + "block"}, "distilling=true": {"model": m + "block_lit"}}})
    write_json(DATA / "loot_table/blocks" / (ident + ".json"), {
        "type": "minecraft:block",
        "pools": [{"rolls": 1.0, "bonus_rolls": 0.0,
                   "entries": [{"type": "minecraft:item", "name": "%s:%s" % (MOD, ident)}],
                   "conditions": [{"condition": "minecraft:survives_explosion"}]}],
        "random_sequence": "%s:blocks/%s" % (MOD, ident)})


def main():
    for ident, (colour, rivet, band) in TIERS.items():
        tier_assets(ident, colour, rivet, band)
    save_texture("block/%s/base" % ID, base_texture())
    save_texture("block/%s/glass" % ID, glass_texture())
    save_texture("block/%s/coil" % ID, coil_texture())
    save_texture("block/%s/quicksilver" % ID, quicksilver_texture(False))
    save_texture("block/%s/quicksilver_lit" % ID, quicksilver_texture(True))
    write_model("block/%s/block" % ID, still(False))
    write_model("block/%s/block_lit" % ID, still(True))
    write_json(ASSETS / "blockstates" / (ID + ".json"), {"variants": {
        "distilling=false": {"model": "%s:block/%s/block" % (MOD, ID)},
        "distilling=true": {"model": "%s:block/%s/block_lit" % (MOD, ID)}}})
    write_json(ASSETS / "models/item" / (ID + ".json"), {"parent": "%s:block/%s/block" % (MOD, ID)})
    write_json(DATA / "loot_table/blocks" / (ID + ".json"), {
        "type": "minecraft:block",
        "pools": [{"rolls": 1.0, "bonus_rolls": 0.0,
                   "entries": [{"type": "minecraft:item", "name": "%s:%s" % (MOD, ID)}],
                   "conditions": [{"condition": "minecraft:survives_explosion"}]}],
        "random_sequence": "%s:blocks/%s" % (MOD, ID)})
    print("Wrote the Mercury Still assets.")


if __name__ == "__main__":
    main()

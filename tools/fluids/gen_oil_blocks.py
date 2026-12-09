#!/usr/bin/env python3
"""Generates the Fluid Expansion F2 (oil deposits) assets. Never hand-edit the output; rerun this.

Usage (from the repo root, needs Pillow):

    python3 tools/fluids/gen_oil_blocks.py

Blocks: Seismic Surveyor, Wellhead, Pumpjack + Steel Pumpjack (lower block, upper frame block and the rocking beam
partial model), Mud Pump; item: Seismic Charge. Cast Iron uses the graphite ramp of the Foundry update, the Steel Pumpjack
recolours it to steel grey. Output (assets/createevenmorerecipes, data/createevenmorerecipes):
    textures/block/oil/*.png, textures/item/seismic_charge.png
    models/block/oil/*.json, models/block/{pumpjack,steel_pumpjack}/beam.json, models/item/<id>.json, blockstates/<id>.json
    loot_table/blocks/<id>.json (the two upper frame blocks drop nothing: their lower block drops the Pumpjack)
No random state outside seeded generators, so a rerun leaves git status clean.
"""

import json
import random
import sys
from pathlib import Path

from PIL import Image

ROOT = Path(__file__).resolve().parent.parent.parent
sys.path.insert(0, str(ROOT / "tools/workshop"))
from workshop_common import box  # noqa: E402

ASSETS = ROOT / "src/main/resources/assets/createevenmorerecipes"
DATA = ROOT / "src/main/resources/data/createevenmorerecipes"
MOD = "createevenmorerecipes"

GRAPHITE = [(0x1E, 0x1F, 0x22), (0x3B, 0x3D, 0x42), (0x55, 0x58, 0x5E), (0x7A, 0x7E, 0x86)]
STEEL = [(0x2A, 0x30, 0x38), (0x52, 0x5A, 0x66), (0x76, 0x80, 0x8E), (0xA4, 0xAE, 0xBC)]
HAZARD = [(0xE8, 0xB8, 0x20), (0x20, 0x20, 0x20)]
RUST = (0xA0, 0x52, 0x1C)
MUD = (0x6B, 0x50, 0x38)
MUD_DARK = (0x4A, 0x36, 0x24)


def save(path, img):
    out = ASSETS / path
    out.parent.mkdir(parents=True, exist_ok=True)
    img.save(out)


def write_json(path, data):
    path.parent.mkdir(parents=True, exist_ok=True)
    path.write_text(json.dumps(data, indent=2) + "\n")


def plate(ramp, seed, rivets=True):
    """16x16 bevelled metal plate with speckle and corner rivets."""
    rng = random.Random(seed)
    img = Image.new("RGBA", (16, 16))
    px = img.load()
    for y in range(16):
        for x in range(16):
            c = ramp[1] if rng.random() < 0.8 else ramp[2]
            if x == 0 or y == 0:
                c = ramp[3]
            elif x == 15 or y == 15:
                c = ramp[0]
            px[x, y] = c + (255,)
    if rivets:
        for x, y in ((2, 2), (13, 2), (2, 13), (13, 13)):
            px[x, y] = ramp[3] + (255,)
            px[x + 1 if x < 8 else x - 1, y + 1 if y < 8 else y - 1] = ramp[0] + (255,)
    return img


def band(img, y0, y1, colour, shade):
    px = img.load()
    for y in range(y0, y1):
        for x in range(16):
            px[x, y] = (colour if y != y1 - 1 else shade) + (255,)
    return img


def hazard():
    img = Image.new("RGBA", (16, 16))
    px = img.load()
    for y in range(16):
        for x in range(16):
            px[x, y] = HAZARD[((x + y) // 4) % 2] + (255,)
    for i in range(16):
        for xy in ((i, 0), (i, 15), (0, i), (15, i)):
            px[xy] = (0x20, 0x20, 0x20, 255)
    return img


def disc(ramp, seed, inner):
    """A plate with a round recessed port in the middle (top faces)."""
    img = plate(ramp, seed)
    px = img.load()
    for y in range(16):
        for x in range(16):
            d = ((x - 7.5) ** 2 + (y - 7.5) ** 2) ** 0.5
            if d < 5.5:
                px[x, y] = (ramp[3] if d > 4.5 else inner) + (255,)
    return img


def grille(ramp, seed):
    img = plate(ramp, seed)
    px = img.load()
    for y in range(4, 12, 2):
        for x in range(3, 13):
            px[x, y] = ramp[0] + (255,)
    return img


def charge():
    img = Image.new("RGBA", (16, 16), (0, 0, 0, 0))
    px = img.load()
    for y in range(5, 14):
        for x in range(6, 10):
            px[x, y] = ((0xB0, 0x22, 0x1C) if x < 8 else (0x8A, 0x18, 0x14)) + (255,)
    for x in range(6, 10):
        px[x, 5] = (0xD8, 0x4A, 0x3A, 255)
        px[x, 9] = (0x30, 0x30, 0x34, 255)
    px[7, 4] = (0xC8, 0xB8, 0x90, 255)
    px[7, 3] = (0xC8, 0xB8, 0x90, 255)
    px[8, 2] = (0xFF, 0xB0, 0x20, 255)
    px[8, 3] = (0xFF, 0x70, 0x10, 255)
    return img


def textures():
    seeds = {"": 11, "steel_": 12}
    for prefix, ramp in (("", GRAPHITE), ("steel_", STEEL)):
        s = seeds[prefix]
        save("textures/block/oil/%splate.png" % prefix, plate(ramp, s))
        save("textures/block/oil/%sgearbox.png" % prefix, grille(ramp, s + 10))
        save("textures/block/oil/%stop.png" % prefix, disc(ramp, s + 20, ramp[0]))
        save("textures/block/oil/%sbeam.png" % prefix, band(plate(ramp, s + 30), 6, 8, HAZARD[0], HAZARD[1]))
    save("textures/block/oil/surveyor_hazard.png", hazard())
    save("textures/block/oil/surveyor_top.png", disc(GRAPHITE, 41, (0xE0, 0x8A, 0x20)))
    ring = band(plate(GRAPHITE, 51), 6, 10, RUST, (0x6A, 0x32, 0x10))
    save("textures/block/oil/wellhead_ring.png", ring)
    save("textures/block/oil/wellhead_top.png", plate(GRAPHITE, 52))
    tank = band(plate(GRAPHITE, 61), 3, 13, MUD, MUD_DARK)
    save("textures/block/oil/mud_pump_tank.png", tank)
    save("textures/block/oil/mud_pump_top.png", disc(GRAPHITE, 62, MUD_DARK))
    save("textures/item/seismic_charge.png", charge())


def model(textures_, elements, particle):
    return {"textures": {**textures_, "particle": particle}, "elements": elements}


def tex(name):
    return "%s:block/oil/%s" % (MOD, name)


def models():
    out = ASSETS / "models/block/oil"

    # Seismic Surveyor
    write_json(out / "seismic_surveyor.json", model(
        {"plate": tex("plate"), "hazard": tex("surveyor_hazard"), "top": tex("surveyor_top")},
        [box((0, 0, 0), (16, 5, 16), "#plate"),
         box((3, 5, 3), (13, 11, 13), {"north": "#hazard", "east": "#hazard", "south": "#hazard", "west": "#hazard",
                                       "up": "#plate", "down": "#plate"}),
         box((1, 11, 1), (15, 14, 15), {"north": "#plate", "east": "#plate", "south": "#plate", "west": "#plate",
                                        "up": "#top", "down": "#plate"}),
         box((6, 14, 6), (10, 16, 10), "#hazard")], tex("plate")))

    # Wellhead: flat top so a Pumpjack sits on it
    write_json(out / "wellhead.json", model(
        {"plate": tex("wellhead_top"), "ring": tex("wellhead_ring")},
        [box((0, 0, 0), (16, 3, 16), "#plate"),
         box((2, 3, 2), (14, 13, 14), "#ring"),
         box((0, 13, 0), (16, 16, 16), "#plate")], tex("wellhead_top")))

    # Mud Pump (shaft along the facing axis, drawn by Create)
    write_json(out / "mud_pump.json", model(
        {"tank": tex("mud_pump_tank"), "plate": tex("plate"), "top": tex("mud_pump_top")},
        [box((2, 0, 2), (14, 12, 14), "#tank"),
         box((1, 12, 1), (15, 14, 15), {"north": "#plate", "east": "#plate", "south": "#plate", "west": "#plate",
                                         "up": "#top", "down": "#plate"}),
         box((6, 14, 6), (10, 16, 10), "#plate"),
         box((1, 0, 1), (15, 2, 15), "#plate")], tex("plate")))

    for prefix in ("", "steel_"):
        name = prefix + "pumpjack"
        t = {"plate": tex(prefix + "plate"), "gearbox": tex(prefix + "gearbox"), "top": tex(prefix + "top"),
             "beam": tex(prefix + "beam")}
        # Lower block: base, gearbox (the shaft passes through it along z), post up into the frame block
        write_json(out / (name + ".json"), model(t, [
            box((1, 0, 1), (15, 2, 15), "#plate"),
            box((3, 2, 3), (13, 12, 13), {"north": "#plate", "south": "#plate", "east": "#gearbox", "west": "#gearbox",
                                           "up": "#plate", "down": "#plate"}),
            box((5, 12, 5), (11, 16, 11), "#plate")], t["plate"]))
        # Upper block: the A-frame the beam rocks on
        write_json(out / (name + "_top.json"), model(t, [
            box((3, 0, 3), (13, 2, 13), "#plate"),
            box((3, 2, 6), (5, 11, 10), "#plate"),
            box((11, 2, 6), (13, 11, 10), "#plate"),
            box((5, 7, 7), (6, 9, 9), "#beam"),
            box((10, 7, 7), (11, 9, 9), "#beam")], t["plate"]))
        # The beam (partial, written for a head pointing south, pivot at the block centre)
        write_json(ASSETS / ("models/block/%s/beam.json" % name), {
            "textures": {"beam": tex(prefix + "beam"), "plate": tex(prefix + "plate"), "particle": tex(prefix + "plate")},
            "elements": [
                box((6, 7, -4), (10, 9, 20), "#beam", uv=(2, 2, 14, 14)),
                box((5, 3, 18), (11, 11, 22), "#plate", uv=(2, 2, 14, 14)),
                box((4, 4, -8), (12, 10, -3), "#plate", uv=(2, 2, 14, 14))]})


def blockstates():
    def rotated(model_id):
        return {"variants": {"facing=%s" % f: ({"model": model_id} if y == 0 else {"model": model_id, "y": y})
                             for f, y in (("north", 0), ("east", 90), ("south", 180), ("west", 270))}}

    bs = ASSETS / "blockstates"
    m = lambda n: "%s:block/oil/%s" % (MOD, n)
    write_json(bs / "seismic_surveyor.json", {"variants": {"powered=false": {"model": m("seismic_surveyor")},
                                                           "powered=true": {"model": m("seismic_surveyor")}}})
    write_json(bs / "wellhead.json", {"variants": {"": {"model": m("wellhead")}}})
    write_json(bs / "mud_pump.json", rotated(m("mud_pump")))
    for prefix in ("", "steel_"):
        write_json(bs / (prefix + "pumpjack.json"), rotated(m(prefix + "pumpjack")))
        write_json(bs / (prefix + "pumpjack_top.json"), rotated(m(prefix + "pumpjack_top")))


def items_and_loot():
    for block in ("seismic_surveyor", "wellhead", "pumpjack", "steel_pumpjack", "mud_pump"):
        parent = "%s:block/oil/%s" % (MOD, block)
        write_json(ASSETS / ("models/item/%s.json" % block), {"parent": parent})
    write_json(ASSETS / "models/item/seismic_charge.json", {"parent": "minecraft:item/generated",
                                                             "textures": {"layer0": "%s:item/seismic_charge" % MOD}})
    for block in ("seismic_surveyor", "wellhead", "pumpjack", "steel_pumpjack", "mud_pump"):
        write_json(DATA / ("loot_table/blocks/%s.json" % block), {
            "type": "minecraft:block",
            "pools": [{"rolls": 1, "entries": [{"type": "minecraft:item", "name": "%s:%s" % (MOD, block)}],
                       "conditions": [{"condition": "minecraft:survives_explosion"}]}]})
    for block in ("pumpjack_top", "steel_pumpjack_top"):
        write_json(DATA / ("loot_table/blocks/%s.json" % block), {"type": "minecraft:block", "pools": []})


if __name__ == "__main__":
    textures()
    models()
    blockstates()
    items_and_loot()
    print("ok")

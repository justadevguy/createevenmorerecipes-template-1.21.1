#!/usr/bin/env python3
"""Generates the textures, models, blockstates, item models and loot tables of Millworks M5a Water.

Usage (from the repo root, needs Pillow):

    python3 tools/millworks/gen_water.py

Blocks: water_tower, compressed_water_tower (stackable tank on legs: part single / bottom / middle / top), pitcher_pump,
hydraulic_ram, bilge_pump. Textures are drawn from scratch with a fixed hash for the grain, so a rerun is byte-identical.
"""

import json
import sys
from pathlib import Path

sys.path.insert(0, str(Path(__file__).resolve().parent.parent / "workshop"))
from workshop_common import ASSETS, MOD, box, write_model  # noqa: E402

from PIL import Image  # noqa: E402

ROOT = Path(__file__).resolve().parent.parent.parent
DATA = ROOT / "src/main/resources/data/createevenmorerecipes"
TEX = ASSETS / "textures/block/millworks"
TEXREF = MOD + ":block/millworks/"


def shaft_uv(length):
    """UVs of a shaft stub along Z: only x 6..10 of Create's axis texture is drawn, the rest is see-through."""
    return {"east": [6, 0, 6 + min(length, 4), 4], "west": [6, 0, 6 + min(length, 4), 4], "up": [6, 0, 10, length], "down": [6, 0, 10, length],
            "north": [6, 0, 10, 4], "south": [6, 0, 10, 4]}


def hexc(h):
    return tuple(int(h[i:i + 2], 16) for i in (1, 3, 5)) + (255,)


BRONZE = [hexc(c) for c in ("#5D330F", "#754112", "#A45916", "#D6945A", "#D5B08F")]
STEEL = [hexc(c) for c in ("#202226", "#35393F", "#454A52", "#838D9C", "#9AA6B8")]
GRAPHITE = [hexc(c) for c in ("#1E1F22", "#3B3D42", "#55585E", "#7A7E86")]


def grain(x, y, seed):
    h = (x * 73856093) ^ (y * 19349663) ^ (seed * 83492791)
    h = (h ^ (h >> 13)) * 1274126177 & 0xFFFFFFFF
    return (h >> 16) & 3


def clamp(ramp, i):
    return ramp[max(0, min(len(ramp) - 1, i))]


def plate(ramp, seed, base=None):
    """A shaded plate: light from the top left, a one pixel dark frame, a little grain."""
    n = len(ramp)
    base = (2 if n == 5 else 1) if base is None else base
    img = Image.new("RGBA", (16, 16))
    px = img.load()
    for y in range(16):
        for x in range(16):
            shade = base + (1 if (x + y) < 10 else 0) - (1 if (x + y) > 21 else 0)
            g = grain(x, y, seed)
            if g == 0:
                shade -= 1
            elif g == 3:
                shade += 1
            if x in (0, 15) or y in (0, 15):
                shade = 0 if (x + y) > 15 else 1
            px[x, y] = clamp(ramp, shade)
    return img


def rivets(img, ramp, points):
    px = img.load()
    for x, y in points:
        px[x, y] = ramp[-1]
        px[x + 1, y + 1] = ramp[0]


def hoop(img, ramp, y0, y1):
    px = img.load()
    for y in range(y0, y1 + 1):
        for x in range(0, 16):
            px[x, y] = ramp[1] if y == y0 else (ramp[0] if y == y1 else clamp(ramp, 3 if len(ramp) == 5 else 2))


def staves(img, ramp):
    """Vertical joints every four pixels, like a stave tank."""
    px = img.load()
    for y in range(16):
        for x in (4, 8, 12):
            px[x, y] = clamp(ramp, 1)


def tower_side(ramp, seed, hoops):
    img = plate(ramp, seed)
    staves(img, ramp)
    for y0 in hoops:
        hoop(img, ramp, y0, y0 + 1)
        rivets(img, ramp, [(2, y0), (10, y0)])
    return img


def tower_top(ramp, seed):
    img = plate(ramp, seed)
    px = img.load()
    for y in range(3, 13):
        for x in range(3, 13):
            if x in (3, 12) or y in (3, 12):
                px[x, y] = clamp(ramp, 1)
    for x, y in ((7, 7), (8, 7), (7, 8), (8, 8)):
        px[x, y] = ramp[-1]
    return img


def leg(ramp, seed):
    img = plate(ramp, seed, base=1)
    px = img.load()
    for y in range(16):
        px[7, y] = clamp(ramp, 0)
    return img


def bars(img, ramp):
    px = img.load()
    for y in range(2, 14):
        for x in (3, 6, 9, 12):
            px[x, y] = ramp[0]
            px[x + 1, y] = clamp(ramp, 1)
    return img


def save(img, name):
    TEX.mkdir(parents=True, exist_ok=True)
    img.save(TEX / (name + ".png"))


def textures():
    save(tower_side(GRAPHITE, 11, (3, 11)), "water_tower_side")
    save(tower_top(GRAPHITE, 12), "water_tower_top")
    save(leg(GRAPHITE, 13), "water_tower_leg")
    save(tower_side(STEEL, 21, (2, 7, 12)), "compressed_water_tower_side")
    save(tower_top(STEEL, 22), "compressed_water_tower_top")
    save(leg(STEEL, 23), "compressed_water_tower_leg")

    img = plate(GRAPHITE, 31)
    rivets(img, GRAPHITE, [(3, 3), (11, 3), (3, 11), (11, 11)])
    save(img, "pitcher_pump")
    img = plate(GRAPHITE, 32, base=1)
    hoop(img, GRAPHITE, 6, 7)
    save(img, "pitcher_pump_handle")

    img = plate(BRONZE, 41)
    hoop(img, BRONZE, 7, 8)
    rivets(img, BRONZE, [(3, 3), (11, 3), (3, 11), (11, 11)])
    save(img, "hydraulic_ram")
    img = plate(BRONZE, 42, base=3)
    rivets(img, BRONZE, [(3, 3), (11, 3), (3, 11), (11, 11)])
    save(img, "hydraulic_ram_chamber")

    img = plate(BRONZE, 51)
    hoop(img, BRONZE, 3, 4)
    rivets(img, BRONZE, [(3, 8), (11, 8)])
    save(img, "bilge_pump")
    save(bars(plate(BRONZE, 52, base=1), BRONZE), "bilge_pump_grate")


# ---- models -------------------------------------------------------------------------------------------------------

def all_faces(tex):
    return tex


def cube(frm, to, tex):
    return box(frm, to, tex)


def tower_model(prefix, part):
    side, top, leg_t = "#side", "#top", "#leg"
    faces = {"north": side, "south": side, "east": side, "west": side, "up": top, "down": top}
    elements = []
    base = 0
    if part in ("single", "bottom"):
        for x in (1, 13):
            for z in (1, 13):
                elements.append(box([x, 0, z], [x + 2, 4, z + 2], leg_t))
        base = 4
    upper = 14 if part in ("single", "top") else 16
    elements.append(box([1, base, 1], [15, upper, 15], faces))
    if upper == 14:
        elements.append(box([3, 14, 3], [13, 16, 13], top))
    write_model("block/millworks/%s_%s" % (prefix, part), {
        "textures": {
            "side": TEXREF + prefix + "_side", "top": TEXREF + prefix + "_top", "leg": TEXREF + prefix + "_leg",
            "particle": TEXREF + prefix + "_side"},
        "elements": elements})


def pitcher_pump_model():
    elements = [
        box([3, 0, 3], [13, 2, 13], "#metal"),
        box([5, 2, 5], [11, 9, 11], "#metal"),
        box([6, 5, 0], [10, 7, 5], "#metal"),
        box([7, 9, 6], [9, 11, 8], "#handle"),
        box([7, 11, 2], [9, 13, 12], "#handle"),
        box([6, 6, 11], [10, 10, 16], "#shaft", uv=shaft_uv(5)),
    ]
    write_model("block/millworks/pitcher_pump", {
        "textures": {"metal": TEXREF + "pitcher_pump", "handle": TEXREF + "pitcher_pump_handle",
                     "shaft": "create:block/axis", "particle": TEXREF + "pitcher_pump"},
        "elements": elements})


def hydraulic_ram_model():
    elements = [
        box([4, 0, 3], [12, 7, 13], "#metal"),
        box([5, 1, 13], [11, 6, 16], "#metal"),
        box([6, 2, 0], [10, 5, 3], "#metal"),
        box([5, 7, 5], [11, 13, 11], "#chamber"),
        box([6, 13, 6], [10, 16, 10], "#chamber"),
    ]
    write_model("block/millworks/hydraulic_ram", {
        "textures": {"metal": TEXREF + "hydraulic_ram", "chamber": TEXREF + "hydraulic_ram_chamber",
                     "particle": TEXREF + "hydraulic_ram"},
        "elements": elements})


def bilge_pump_model():
    elements = [
        box([3, 3, 3], [13, 13, 13], "#metal"),
        box([2, 2, 5], [14, 14, 7], "#metal"),
        box([5, 5, 0], [11, 11, 3], "#grate"),
        box([6, 6, 13], [10, 10, 16], "#shaft", uv=shaft_uv(3)),
    ]
    write_model("block/millworks/bilge_pump", {
        "textures": {"metal": TEXREF + "bilge_pump", "grate": TEXREF + "bilge_pump_grate",
                     "shaft": "create:block/axis", "particle": TEXREF + "bilge_pump"},
        "elements": elements})


def write_json(path, data):
    path.parent.mkdir(parents=True, exist_ok=True)
    path.write_text(json.dumps(data, indent=2) + "\n")


def blockstate(name, data):
    write_json(ASSETS / "blockstates" / (name + ".json"), data)


def item_model(name, parent):
    write_json(ASSETS / "models/item" / (name + ".json"), {"parent": parent})


def loot(name):
    write_json(DATA / "loot_table/blocks" / (name + ".json"), {
        "type": "minecraft:block",
        "pools": [{"rolls": 1, "entries": [{"type": "minecraft:item", "name": "%s:%s" % (MOD, name)}],
                   "conditions": [{"condition": "minecraft:survives_explosion"}]}]})


def models_and_states():
    for prefix in ("water_tower", "compressed_water_tower"):
        for part in ("single", "bottom", "middle", "top"):
            tower_model(prefix, part)
        blockstate(prefix, {"variants": {
            "part=%s" % part: {"model": "%s:block/millworks/%s_%s" % (MOD, prefix, part)}
            for part in ("single", "bottom", "middle", "top")}})
        item_model(prefix, "%s:block/millworks/%s_single" % (MOD, prefix))
        loot(prefix)

    pitcher_pump_model()
    hydraulic_ram_model()
    bilge_pump_model()
    horizontal = {"north": 0, "east": 90, "south": 180, "west": 270}
    for name in ("pitcher_pump", "hydraulic_ram"):
        model = "%s:block/millworks/%s" % (MOD, name)
        blockstate(name, {"variants": {
            "facing=%s" % d: ({"model": model, "y": y} if y else {"model": model}) for d, y in horizontal.items()}})
        item_model(name, model)
        loot(name)
    model = "%s:block/millworks/bilge_pump" % MOD
    states = {"north": {}, "east": {"y": 90}, "south": {"y": 180}, "west": {"y": 270},
              "up": {"x": 270}, "down": {"x": 90}}
    blockstate("bilge_pump", {"variants": {"facing=%s" % d: dict({"model": model}, **rot) for d, rot in states.items()}})
    item_model("bilge_pump", model)
    loot("bilge_pump")


def main():
    textures()
    models_and_states()


if __name__ == "__main__":
    main()

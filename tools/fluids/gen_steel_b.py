#!/usr/bin/env python3
"""Generates the Fluid Expansion F5b assets (Hydrotreater, Steam Cracker, Polymerizer, Prilling Tower + Segment,
Cooling Tower + Segment). Never hand-edit them.

Usage (from the repo root, needs Pillow): python3 tools/fluids/gen_steel_b.py

Owns (all under src/main/resources/):
  assets/createevenmorerecipes/textures/block/steel_b/<name>_{side,top,bottom,cap}.png: the Steel casing recoloured per
      machine plus a hash-placed accent band and rivets
  assets/createevenmorerecipes/models/block/steel_b/*.json (machines: cube_bottom_top; tower segments: single / bottom /
      middle / top shapes joined like the Distillation Segment), blockstates/<id>.json, models/item/<id>.json
  data/createevenmorerecipes/loot_table/blocks/<id>.json

No random: noise comes from hashes, so a rerun leaves git status clean.
"""

import hashlib
import json
import sys
from pathlib import Path

from PIL import Image

sys.path.insert(0, str(Path(__file__).resolve().parent.parent / "workshop"))
from workshop_common import ASSETS, box, recolour, save_texture, write_model  # noqa: E402

ROOT = Path(__file__).resolve().parent.parent.parent
DATA = ROOT / "src/main/resources/data/createevenmorerecipes"
MOD = "createevenmorerecipes"


def hexc(s):
    return tuple(int(s[i:i + 2], 16) for i in (0, 2, 4))


def ramp(*cols):
    n = len(cols) - 1
    return [(i / n, hexc(c)) for i, c in enumerate(cols)]


def hv(*parts):
    return hashlib.sha256("|".join(str(p) for p in parts).encode()).digest()


# name -> (casing ramp dark..light, accent colour hex)
MACHINES = {
    "hydrotreater": (ramp("2A2C30", "4A4E56", "6E7480", "9AA0AC"), "D8902A"),
    "steam_cracker": (ramp("1E1F22", "393B40", "55585E", "7A7E86"), "E0502A"),
    "polymerizer": (ramp("2C3030", "4E5656", "74807E", "A4B4B0"), "58C8A8"),
    "prilling_tower": (ramp("2A2C30", "4A4E56", "6E7480", "9AA0AC"), "E8E8D8"),
    "cooling_tower": (ramp("26303A", "44566A", "6A86A4", "9CC0DC"), "5CE0F0"),
}
TOWERS = ("prilling_tower", "cooling_tower")


def casing():
    return Image.open(ASSETS / "textures/block/steel_casing.png").convert("RGBA")


def band(img, key, accent, rows):
    """Accent band on the given rows with hash-placed lighter rivets."""
    img = img.copy()
    px = img.load()
    base = hexc(accent)
    for y in rows:
        for x in range(img.width):
            d = (hv(key, x, y)[0] / 255.0 - 0.5) * 24
            px[x, y] = tuple(max(0, min(255, int(c + d))) for c in base) + (255,)
    for x in range(1, img.width, 4):
        y = rows[0] - 1
        px[x, y] = (230, 230, 230, 255)
        px[x, rows[-1] + 1] = (230, 230, 230, 255)
    return img


def ring(img, accent):
    """Circle in the middle of a top texture."""
    img = img.copy()
    px = img.load()
    col = hexc(accent) + (255,)
    for y in range(16):
        for x in range(16):
            r = ((x - 7.5) ** 2 + (y - 7.5) ** 2) ** 0.5
            if 4.2 <= r <= 5.4:
                px[x, y] = col
            elif r < 2.2:
                px[x, y] = (40, 42, 46, 255)
    return img


def segment_side(img, accent):
    """A pipe with three hoops."""
    img = img.copy()
    px = img.load()
    for y in (2, 3, 8, 12, 13):
        for x in range(16):
            px[x, y] = tuple(min(255, c + 36) for c in px[x, y][:3]) + (255,)
    for y in (4, 9):
        for x in range(16):
            px[x, y] = tuple(int(c * 0.6) for c in px[x, y][:3]) + (255,)
    for x in (3, 12):
        for y in range(16):
            px[x, y] = tuple(int(c * 0.8) for c in px[x, y][:3]) + (255,)
    return img


def write_json(path, data):
    path.parent.mkdir(parents=True, exist_ok=True)
    path.write_text(json.dumps(data, indent=2) + "\n")


def tex(name):
    return "%s:block/steel_b/%s" % (MOD, name)


def textures():
    base = casing()
    for name, (rmp, accent) in MACHINES.items():
        body = recolour(base, rmp)
        save_texture("block/steel_b/%s_side" % name, band(body, name + "side", accent, (6, 7, 8, 9)))
        save_texture("block/steel_b/%s_top" % name, ring(body, accent))
        save_texture("block/steel_b/%s_bottom" % name, body)
        if name in TOWERS:
            save_texture("block/steel_b/%s_segment_side" % name, segment_side(body, accent))
            save_texture("block/steel_b/%s_segment_cap" % name, band(body, name + "cap", accent, (6, 7, 8, 9)))


def segment_models(name):
    side = tex(name + "_segment_side")
    cap = tex(name + "_segment_cap")
    for shape in ("single", "bottom", "middle", "top"):
        elems = [box((2, 0, 2), (14, 16, 14), "#side", faces=("north", "east", "south", "west"))]
        full = {f: "#cap" for f in ("north", "east", "south", "west", "up", "down")}
        if shape in ("single", "bottom"):
            elems.append(box((1, 0, 1), (15, 3, 15), full))
        if shape in ("single", "top"):
            elems.append(box((1, 13, 1), (15, 16, 15), full))
        if shape == "middle":
            elems.append(box((1, 7, 1), (15, 9, 15), full))
        write_model("block/steel_b/%s_segment_%s" % (name, shape), {
            "parent": "minecraft:block/block",
            "textures": {"particle": side, "side": side, "cap": cap},
            "elements": elems,
        })
    write_json(ASSETS / ("blockstates/%s_segment.json" % name), {"variants": {
        "shape=%s" % s: {"model": "%s:block/steel_b/%s_segment_%s" % (MOD, name, s)}
        for s in ("single", "bottom", "middle", "top")}})
    write_json(ASSETS / ("models/item/%s_segment.json" % name),
               {"parent": "%s:block/steel_b/%s_segment_single" % (MOD, name)})


def machine_models(name):
    write_model("block/steel_b/%s" % name, {
        "parent": "minecraft:block/cube_bottom_top",
        "textures": {"side": tex(name + "_side"), "top": tex(name + "_top"), "bottom": tex(name + "_bottom"),
                     "particle": tex(name + "_side")},
    })
    write_json(ASSETS / ("blockstates/%s.json" % name), {"variants": {"": {"model": "%s:block/steel_b/%s" % (MOD, name)}}})
    write_json(ASSETS / ("models/item/%s.json" % name), {"parent": "%s:block/steel_b/%s" % (MOD, name)})


def loot(block_id):
    write_json(DATA / ("loot_table/blocks/%s.json" % block_id), {
        "type": "minecraft:block",
        "pools": [{"rolls": 1.0, "bonus_rolls": 0.0,
                   "entries": [{"type": "minecraft:item", "name": "%s:%s" % (MOD, block_id)}],
                   "conditions": [{"condition": "minecraft:survives_explosion"}]}],
        "random_sequence": "%s:blocks/%s" % (MOD, block_id),
    })


def main():
    textures()
    ids = []
    for name in MACHINES:
        machine_models(name)
        ids.append(name)
        if name in TOWERS:
            segment_models(name)
            ids.append(name + "_segment")
    for i in ids:
        loot(i)
    print("wrote %d blocks" % len(ids))


if __name__ == "__main__":
    main()

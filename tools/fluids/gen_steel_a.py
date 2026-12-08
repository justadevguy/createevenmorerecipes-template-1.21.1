#!/usr/bin/env python3
"""Generates the Fluid Expansion F5a assets (Chemical Reactor and Electrolyzer). Never hand-edit them.

Usage (from the repo root, needs Pillow): python3 tools/fluids/gen_steel_a.py

Owns (all under src/main/resources/):
  assets/createevenmorerecipes/textures/block/fluid_expansion/{reactor,electrolyzer}_*.png
  assets/createevenmorerecipes/models/block/fluid_expansion/{chemical_reactor,electrolyzer}.json
  assets/createevenmorerecipes/blockstates/{chemical_reactor,electrolyzer}.json
  assets/createevenmorerecipes/models/item/{chemical_reactor,electrolyzer}.json
  data/createevenmorerecipes/loot_table/blocks/{chemical_reactor,electrolyzer}.json

The Reactor's shaft comes out of the top (Create's half shaft, drawn by its renderer / visual); the Electrolyzer is a
Workshop machine (shaft from below, like the Cryo Chiller). No random: noise comes from hashes, so a rerun leaves git
status clean.
"""

import hashlib
import json
import sys
from pathlib import Path

from PIL import Image

sys.path.insert(0, str(Path(__file__).resolve().parent.parent / "workshop"))
from workshop_common import box, recolour  # noqa: E402

ROOT = Path(__file__).resolve().parent.parent.parent
ASSETS = ROOT / "src/main/resources/assets/createevenmorerecipes"
DATA = ROOT / "src/main/resources/data/createevenmorerecipes"
MOD = "createevenmorerecipes"
TEX = ASSETS / "textures/block/fluid_expansion"


def hexc(s):
    return tuple(int(s[i:i + 2], 16) for i in (0, 2, 4))


def ramp(*cols):
    n = len(cols) - 1
    return [(i / n, hexc(c)) for i, c in enumerate(cols)]


def noise(*parts):
    return hashlib.sha512("|".join(str(p) for p in parts).encode()).digest()


def steel():
    return Image.open(ASSETS / "textures/block/steel_casing.png").convert("RGBA")


def rivets(img, key, colour, rows):
    """Dots along the given pixel rows, every 4 pixels."""
    img = img.copy()
    px = img.load()
    for y in rows:
        for x in range(2, 16, 4):
            px[x, y] = colour + (255,)
    return img


def speckle(img, key, light, dark, n=14):
    img = img.copy()
    px = img.load()
    h = noise(key)
    for i in range(n):
        x, y = h[i * 2] % 16, h[i * 2 + 1] % 16
        px[x, y] = (light if h[i + 40] % 2 else dark) + (255,)
    return img


def save(name, img):
    TEX.mkdir(parents=True, exist_ok=True)
    img.save(TEX / (name + ".png"))


def textures():
    # Reactor: a blue-grey glass-lined vessel with dark steel bands.
    vessel = recolour(steel(), ramp("2C4652", "3F6270", "5E8796", "8FB4C2"))
    save("reactor_vessel", speckle(vessel, "reactor_vessel", hexc("A8CAD6"), hexc("22363F")))
    band = recolour(steel(), ramp("1E2226", "34393F", "50565D", "767D86"))
    save("reactor_band", rivets(band, "reactor_band", hexc("9AA2AB"), (3, 11)))
    top = recolour(steel(), ramp("2B3036", "454B53", "666E78", "8D96A1"))
    save("reactor_top", speckle(top, "reactor_top", hexc("B0B8C2"), hexc("1E2226"), 10))
    # Electrolyzer: plain steel body, a cyan cell window, copper electrodes.
    body = recolour(steel(), ramp("2A2F35", "444A52", "656D77", "8C95A0"))
    save("electrolyzer_body", rivets(body, "electrolyzer_body", hexc("A4ACB6"), (2, 13)))
    cell = Image.new("RGBA", (16, 16))
    px = cell.load()
    for y in range(16):
        for x in range(16):
            edge = x in (0, 15) or y in (0, 15)
            if edge:
                px[x, y] = hexc("23282D") + (255,)
            else:
                shade = 0.55 + 0.35 * (y / 15)
                base = hexc("5FD0E0")
                px[x, y] = tuple(round(c * shade) for c in base) + (255,)
    for i in range(8):
        h = noise("cell", i)
        px[1 + h[0] % 14, 1 + h[1] % 14] = hexc("D8FAFF") + (255,)
    save("electrolyzer_cell", cell)
    copper = recolour(steel(), ramp("5A2A14", "8A4A26", "B8693A", "E39C6A"))
    save("electrolyzer_electrode", copper)


def model(elements, tex_keys, particle):
    return {"parent": "minecraft:block/block",
            "textures": {**{k: "%s:block/%s" % (MOD, v) for k, v in tex_keys.items()},
                         "particle": "%s:block/%s" % (MOD, particle)},
            "elements": elements}


def write(path, j):
    p = ASSETS / path
    p.parent.mkdir(parents=True, exist_ok=True)
    p.write_text(json.dumps(j, indent=2) + "\n")


def reactor_model():
    e = [
        box([1, 0, 1], [15, 3, 15], "#band", name="base"),
        box([2, 3, 2], [14, 12, 14], "#vessel", name="vessel"),
        box([1.5, 4.5, 1.5], [14.5, 6, 14.5], "#band", name="band_low"),
        box([1.5, 8.5, 1.5], [14.5, 10, 14.5], "#band", name="band_high"),
        box([1, 12, 1], [15, 14, 15], "#top", name="cap"),
        box([6, 14, 6], [10, 15, 10], "#band", name="collar"),
        # inlet and outlet stubs on the sides
        box([0, 5, 6], [2, 8, 10], "#band", name="inlet_w"),
        box([14, 5, 6], [16, 8, 10], "#band", name="inlet_e"),
        box([6, 5, 0], [10, 8, 2], "#band", name="inlet_n"),
    ]
    return model(e, {"vessel": "fluid_expansion/reactor_vessel", "band": "fluid_expansion/reactor_band",
                     "top": "fluid_expansion/reactor_top"}, "fluid_expansion/reactor_band")


def electrolyzer_model():
    e = [
        box([0, 0, 0], [16, 3, 16], "#body", name="plinth"),
        box([1, 3, 1], [15, 13, 15], "#body", name="body"),
        {"name": "window_n", **box([3, 5, 0.5], [13, 11, 1], {"north": "#cell"}, faces=("north",), uv=[0, 0, 16, 16])},
        {"name": "window_s", **box([3, 5, 15], [13, 11, 15.5], {"south": "#cell"}, faces=("south",), uv=[0, 0, 16, 16])},
        box([0, 13, 0], [16, 14, 16], "#body", name="lid"),
        box([4, 14, 4], [6, 16, 6], "#electrode", name="electrode_a"),
        box([10, 14, 4], [12, 16, 6], "#electrode", name="electrode_b"),
        box([4, 14, 10], [6, 16, 12], "#electrode", name="electrode_c"),
        box([10, 14, 10], [12, 16, 12], "#electrode", name="electrode_d"),
    ]
    return model(e, {"body": "fluid_expansion/electrolyzer_body", "cell": "fluid_expansion/electrolyzer_cell",
                     "electrode": "fluid_expansion/electrolyzer_electrode"}, "fluid_expansion/electrolyzer_body")


def loot(block):
    return {
        "type": "minecraft:block",
        "pools": [{"rolls": 1.0, "bonus_rolls": 0.0,
                   "entries": [{"type": "minecraft:item", "name": "%s:%s" % (MOD, block)}],
                   "conditions": [{"condition": "minecraft:survives_explosion"}]}],
        "random_sequence": "%s:blocks/%s" % (MOD, block),
    }


def block(block_id, model_json):
    write("models/block/fluid_expansion/%s.json" % block_id, model_json)
    write("blockstates/%s.json" % block_id,
          {"variants": {"": {"model": "%s:block/fluid_expansion/%s" % (MOD, block_id)}}})
    write("models/item/%s.json" % block_id, {"parent": "%s:block/fluid_expansion/%s" % (MOD, block_id)})
    out = DATA / ("loot_table/blocks/%s.json" % block_id)
    out.parent.mkdir(parents=True, exist_ok=True)
    out.write_text(json.dumps(loot(block_id), indent=2) + "\n")


def main():
    textures()
    block("chemical_reactor", reactor_model())
    block("electrolyzer", electrolyzer_model())
    print("Wrote the Chemical Reactor and Electrolyzer assets.")


if __name__ == "__main__":
    main()

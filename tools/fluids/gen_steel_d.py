#!/usr/bin/env python3
"""Generates the Fluid Expansion F6a assets (Air Intake, Gas Compressor, Gas Cylinder, Compressed Gas Cylinder).

Usage (from the repo root, needs Pillow): python3 tools/fluids/gen_steel_d.py

Owns (all under src/main/resources/):
  assets/createevenmorerecipes/textures/block/fluid_expansion/{air_intake_grate,compressor_body,compressor_top,
      cylinder_body,cylinder_cap,compressed_cylinder_body}.png
  assets/createevenmorerecipes/models/block/{air_intake/block,fluid_expansion/{gas_compressor,gas_cylinder,
      compressed_gas_cylinder}}.json
  assets/createevenmorerecipes/blockstates/{air_intake,gas_compressor,gas_cylinder,compressed_gas_cylinder}.json
  assets/createevenmorerecipes/models/item/{air_intake,gas_compressor,gas_cylinder,compressed_gas_cylinder}.json
  data/createevenmorerecipes/loot_table/blocks/{air_intake,gas_compressor,gas_cylinder,compressed_gas_cylinder}.json
    (the cylinders' loot copies the fluid_content component of the block entity)

The Air Intake model is the Seawater Intake's with Steel textures (read from the F3a generator's output).
No random: noise comes from hashes, so a rerun leaves git status clean.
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


STEEL = ramp("2A2F35", "444A52", "656D77", "8C95A0")


def save(name, img):
    TEX.mkdir(parents=True, exist_ok=True)
    img.save(TEX / (name + ".png"))


def textures():
    # Air Intake grate: dark louvres on steel.
    grate = recolour(steel(), STEEL)
    px = grate.load()
    for y in range(16):
        for x in range(16):
            if y % 3 == 1:
                px[x, y] = hexc("14171A") + (255,)
            elif y % 3 == 2:
                px[x, y] = hexc("5B636D") + (255,)
    save("air_intake_grate", grate)
    # Compressor body and top (with a cylinder bay).
    body = recolour(steel(), STEEL)
    px = body.load()
    for y in (2, 13):
        for x in range(2, 16, 4):
            px[x, y] = hexc("A4ACB6") + (255,)
    save("compressor_body", body)
    top = recolour(steel(), ramp("1F2328", "353B42", "555C66", "7A838E"))
    px = top.load()
    for y in range(4, 12):
        for x in range(4, 12):
            px[x, y] = hexc("0F1215") + (255,)
    save("compressor_top", top)
    # Cylinders: a steel bottle with a coloured band (grey-blue; green for the Compressed one).
    for name, band in (("cylinder_body", "6FA8C8"), ("compressed_cylinder_body", "5FB070")):
        img = recolour(steel(), ramp("3A4048", "59616B", "7C8691", "A9B3BE"))
        px = img.load()
        for y in (5, 6, 7):
            for x in range(16):
                shade = 0.8 + 0.2 * ((x % 4) / 3)
                px[x, y] = tuple(round(c * shade) for c in hexc(band)) + (255,)
        h = noise(name)
        for i in range(6):
            px[h[i * 2] % 16, 9 + h[i * 2 + 1] % 7] = hexc("C8D0D8") + (255,)
        save(name, img)
    save("cylinder_cap", recolour(steel(), ramp("1E2226", "34393F", "50565D", "767D86")))


def model(elements, tex_keys, particle):
    return {"parent": "minecraft:block/block",
            "textures": {**{k: "%s:block/%s" % (MOD, v) for k, v in tex_keys.items()},
                         "particle": "%s:block/%s" % (MOD, particle)},
            "elements": elements}


def write(path, j):
    p = ASSETS / path
    p.parent.mkdir(parents=True, exist_ok=True)
    p.write_text(json.dumps(j, indent=2) + "\n")


def air_intake_model():
    src = json.loads((ASSETS / "models/block/seawater_intake/block.json").read_text())
    src["textures"] = {
        "casing": "%s:block/steel_casing" % MOD,
        "grate": "%s:block/fluid_expansion/air_intake_grate" % MOD,
        "metal": "%s:block/steel_sheet_block" % MOD,
        "particle": "%s:block/steel_casing" % MOD,
    }
    return src


def compressor_model():
    e = [
        box([0, 0, 0], [16, 3, 16], "#body", name="plinth"),
        box([1, 3, 1], [15, 12, 15], "#body", name="body"),
        box([0, 12, 0], [16, 14, 16], "#top", name="lid"),
        box([5, 14, 5], [11, 16, 11], "#body", name="bay"),
        box([14, 5, 6], [16, 9, 10], "#body", name="outlet_e"),
        box([0, 5, 6], [2, 9, 10], "#body", name="inlet_w"),
    ]
    return model(e, {"body": "fluid_expansion/compressor_body", "top": "fluid_expansion/compressor_top"},
                 "fluid_expansion/compressor_body")


def cylinder_model(body_tex):
    e = [
        box([5, 0, 5], [11, 11, 11], "#body", name="bottle"),
        box([4.5, 0, 4.5], [11.5, 1, 11.5], "#cap", name="foot"),
        box([6, 11, 6], [10, 13, 10], "#body", name="shoulder"),
        box([7, 13, 7], [9, 15, 9], "#cap", name="neck"),
        box([5.5, 14, 7.5], [10.5, 15, 8.5], "#cap", name="valve"),
    ]
    return model(e, {"body": "fluid_expansion/" + body_tex, "cap": "fluid_expansion/cylinder_cap"},
                 "fluid_expansion/cylinder_cap")


def loot(block, copy=False):
    entry = {"type": "minecraft:item", "name": "%s:%s" % (MOD, block)}
    if copy:
        entry["functions"] = [{"function": "minecraft:copy_components", "source": "block_entity",
                               "include": ["%s:fluid_content" % MOD]}]
    return {
        "type": "minecraft:block",
        "pools": [{"rolls": 1.0, "bonus_rolls": 0.0, "entries": [entry],
                   "conditions": [{"condition": "minecraft:survives_explosion"}]}],
        "random_sequence": "%s:blocks/%s" % (MOD, block),
    }


def write_loot(block, copy=False):
    out = DATA / ("loot_table/blocks/%s.json" % block)
    out.parent.mkdir(parents=True, exist_ok=True)
    out.write_text(json.dumps(loot(block, copy), indent=2) + "\n")


def simple(block_id, model_json, copy=False):
    write("models/block/fluid_expansion/%s.json" % block_id, model_json)
    write("blockstates/%s.json" % block_id,
          {"variants": {"": {"model": "%s:block/fluid_expansion/%s" % (MOD, block_id)}}})
    write("models/item/%s.json" % block_id, {"parent": "%s:block/fluid_expansion/%s" % (MOD, block_id)})
    write_loot(block_id, copy)


def main():
    textures()
    write("models/block/air_intake/block.json", air_intake_model())
    rot = {"north": {}, "east": {"y": 90}, "south": {"y": 180}, "west": {"y": 270}, "up": {"x": 270}, "down": {"x": 90}}
    write("blockstates/air_intake.json", {"variants": {
        "facing=" + f: {"model": "%s:block/air_intake/block" % MOD, **r} for f, r in rot.items()}})
    write("models/item/air_intake.json", {"parent": "%s:block/air_intake/block" % MOD})
    write_loot("air_intake")
    simple("gas_compressor", compressor_model())
    simple("gas_cylinder", cylinder_model("cylinder_body"), copy=True)
    simple("compressed_gas_cylinder", cylinder_model("compressed_cylinder_body"), copy=True)
    print("Wrote the Air Intake, Gas Compressor and Gas Cylinder assets.")


if __name__ == "__main__":
    main()

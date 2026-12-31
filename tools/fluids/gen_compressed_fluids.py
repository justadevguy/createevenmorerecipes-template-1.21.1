#!/usr/bin/env python3
"""Generates the Fluid Expansion F10a assets (the six Compressed machines). Never hand-edit them.

Usage (from the repo root, needs Pillow): python3 tools/fluids/gen_compressed_fluids.py

Compressed Fermentation Vat, Dip Tank, Pyrolysis Retort, Chemical Reactor, Electrolyzer, Polymerizer, Steam Cracker, Hydrotreater, Prilling Tower. Each is its base
machine's model with every mod texture recoloured (darker, tinted toward the material's compressed steel-blue, with a
lighter rivet row on the top and bottom edge). Writes, under src/main/resources/:
  assets/createevenmorerecipes/textures/block/compressed_fluids/<id>/<key>.png
  assets/createevenmorerecipes/models/block/compressed_fluids/<id>.json, models/item/<id>.json, blockstates/<id>.json
  data/createevenmorerecipes/loot_table/blocks/<id>.json
Textures that are not ours (vanilla barrel) stay as they are. The crafting recipes, lang, tags are plain edits.
"""

import json
from pathlib import Path

from PIL import Image

ROOT = Path(__file__).resolve().parent.parent.parent
RES = ROOT / "src/main/resources"
ASSETS = RES / "assets/createevenmorerecipes"
DATA = RES / "data/createevenmorerecipes"
MOD = "createevenmorerecipes"

# id, base id, base model (under models/block), base blockstate id
MACHINES = (
    ("compressed_fermentation_vat", "fermentation_vat", "fermentation_vat/block"),
    ("compressed_dip_tank", "dip_tank", "dip_tank/block"),
    ("compressed_pyrolysis_retort", "pyrolysis_retort", "pyrolysis_retort"),
    ("compressed_chemical_reactor", "chemical_reactor", "fluid_expansion/chemical_reactor"),
    ("compressed_electrolyzer", "electrolyzer", "fluid_expansion/electrolyzer"),
    ("compressed_polymerizer", "polymerizer", "steel_b/polymerizer"),
    ("compressed_steam_cracker", "steam_cracker", "steel_b/steam_cracker"),
    ("compressed_hydrotreater", "hydrotreater", "steel_b/hydrotreater"),
    ("compressed_prilling_tower", "prilling_tower", "steel_b/prilling_tower"),
    ("compressed_gas_compressor", "gas_compressor", "fluid_expansion/gas_compressor"),
)
# Textures shared with other blocks that should stay as they are (the cast iron underside is plain).
KEEP = {"createevenmorerecipes:block/fluid_expansion/cast_iron_bottom"}

TINT = (0x38, 0x4A, 0x66)


def recolour(img):
    img = img.convert("RGBA")
    px = img.load()
    w, h = img.size
    for y in range(h):
        for x in range(w):
            r, g, b, a = px[x, y]
            if a == 0:
                continue
            r, g, b = (int(c * 0.74 * 0.78 + t * 0.22) for c, t in zip((r, g, b), TINT))
            px[x, y] = (r, g, b, a)
    # rivet row: every 4th pixel on the second row from the top and bottom, a notch lighter
    for y in (1, h - 2):
        for x in range(1, w - 1, 4):
            r, g, b, a = px[x, y]
            if a:
                px[x, y] = (min(255, r + 38), min(255, g + 42), min(255, b + 52), a)
    return img


def write_json(path, data):
    path.parent.mkdir(parents=True, exist_ok=True)
    path.write_text(json.dumps(data, indent=2) + "\n")


def main():
    for new_id, base_id, model in MACHINES:
        base = json.loads((ASSETS / "models/block" / (model + ".json")).read_text())
        textures = base.get("textures", {})
        cache = {}
        for key, ref in list(textures.items()):
            if not ref.startswith(MOD + ":") or ref in KEEP:
                continue
            if ref not in cache:
                src = ASSETS / "textures" / (ref.split(":", 1)[1] + ".png")
                name = "%s_%s" % (key, src.stem) if key != src.stem else key
                out = ASSETS / "textures/block/compressed_fluids" / new_id / (name + ".png")
                out.parent.mkdir(parents=True, exist_ok=True)
                recolour(Image.open(src)).save(out)
                cache[ref] = "%s:block/compressed_fluids/%s/%s" % (MOD, new_id, name)
            textures[key] = cache[ref]
        write_json(ASSETS / "models/block/compressed_fluids" / (new_id + ".json"), base)
        # blockstate: the base's, pointing at the new model
        state = json.loads((ASSETS / "blockstates" / (base_id + ".json")).read_text())
        old = "%s:block/%s" % (MOD, model)
        for variant in state["variants"].values():
            assert variant["model"] == old, (base_id, variant)
            variant["model"] = "%s:block/compressed_fluids/%s" % (MOD, new_id)
        write_json(ASSETS / "blockstates" / (new_id + ".json"), state)
        write_json(ASSETS / "models/item" / (new_id + ".json"),
                   {"parent": "%s:block/compressed_fluids/%s" % (MOD, new_id)})
        write_json(DATA / "loot_table/blocks" / (new_id + ".json"), {
            "type": "minecraft:block",
            "pools": [{
                "rolls": 1.0, "bonus_rolls": 0.0,
                "entries": [{"type": "minecraft:item", "name": "%s:%s" % (MOD, new_id)}],
                "conditions": [{"condition": "minecraft:survives_explosion"}],
            }],
            "random_sequence": "%s:blocks/%s" % (MOD, new_id),
        })


if __name__ == "__main__":
    main()

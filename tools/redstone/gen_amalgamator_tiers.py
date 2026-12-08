#!/usr/bin/env python3
"""Generates the Amalgamator tiers' (R11c) assets: Compressed, Parallel and Routed Amalgamator (and the two lanes).

Usage (from the repo root, needs Pillow): python3 tools/redstone/gen_amalgamator_tiers.py

Run after tools/redstone/gen_amalgamator.py: the bodies and stirrers are that script's models with the steel texture
swapped for the tier's casing (the window and silver textures are the Amalgamator's). Output per tier id:
    textures/block/<id>/casing.png   (Compressed: darkened steel casing; Parallel / Routed: a copy of the
                                      parallel_kinetics / routed_parallel_kinetics andesite casing, the red / magenta look)
    models/block/<id>/{block,stirrer,item}.json, models/item/<id>.json, blockstates/<id>.json, loot_table/blocks/<id>.json
    blockstates/<parallel|routed>_amalgamator_lane.json (same model as the master, rotated with the row axis)
Deterministic.
"""

import importlib.util
import json
import sys
from pathlib import Path

sys.path.insert(0, str(Path(__file__).resolve().parent.parent / "workshop"))
from workshop_common import ASSETS, MOD, ROOT, TEXTURES, save_texture, write_model  # noqa: E402

from PIL import Image  # noqa: E402

spec = importlib.util.spec_from_file_location("gen_amalgamator", Path(__file__).resolve().parent / "gen_amalgamator.py")
base = importlib.util.module_from_spec(spec)
spec.loader.exec_module(base)

DATA = ROOT / "src/main/resources/data/createevenmorerecipes"
TIERS = (
    ("compressed_amalgamator", None, False),
    ("parallel_amalgamator", "block/parallel_kinetics/andesite_casing.png", True),
    ("routed_amalgamator", "block/routed_parallel_kinetics/andesite_casing.png", True),
)


def dark_steel():
    img = Image.open(TEXTURES / "block/steel_casing.png").convert("RGBA")
    px = img.load()
    for y in range(img.height):
        for x in range(img.width):
            r, g, b, a = px[x, y]
            px[x, y] = (round(r * 0.55), round(g * 0.55), round(b * 0.62), a)
    return img


def retex(model, name):
    """The base model with the steel texture replaced by this tier's casing."""
    casing = "%s:block/%s/casing" % (MOD, name)
    model["textures"] = {k: (casing if v.endswith("steel_casing") else v) for k, v in model["textures"].items()}
    return model


def write_json(path, data):
    path.parent.mkdir(parents=True, exist_ok=True)
    path.write_text(json.dumps(data, indent=2) + "\n")


def main():
    for name, casing_src, row in TIERS:
        if casing_src:
            save_texture("block/%s/casing" % name, Image.open(TEXTURES / casing_src).convert("RGBA"))
        else:
            save_texture("block/%s/casing" % name, dark_steel())
        write_model("block/%s/block" % name, retex(base.body(), name))
        write_model("block/%s/stirrer" % name, retex(base.stirrer(), name))
        item = retex(base.body(), name)
        item["elements"] = item["elements"] + base.stirrer()["elements"]
        item["textures"] = {**item["textures"], "axis": "create:block/axis", "axis_top": "create:block/axis_top"}
        write_model("block/%s/item" % name, item)
        model = "%s:block/%s/block" % (MOD, name)
        if row:
            variants = {"axis=x": {"model": model}, "axis=z": {"model": model, "y": 90}}
            lane = {}
            for axis, extra in (("x", {}), ("z", {"y": 90})):
                for positive in ("false", "true"):
                    lane["axis=%s,positive=%s" % (axis, positive)] = {"model": model, **extra}
            write_json(ASSETS / "blockstates" / (name.replace("_amalgamator", "_amalgamator_lane") + ".json"), {"variants": lane})
        else:
            variants = {"": {"model": model}}
        write_json(ASSETS / "blockstates" / (name + ".json"), {"variants": variants})
        write_json(ASSETS / "models/item" / (name + ".json"), {"parent": "%s:block/%s/item" % (MOD, name)})
        write_json(DATA / "loot_table/blocks" / (name + ".json"), {
            "type": "minecraft:block",
            "pools": [{
                "rolls": 1.0,
                "bonus_rolls": 0.0,
                "entries": [{"type": "minecraft:item", "name": "%s:%s" % (MOD, name)}],
                "conditions": [{"condition": "minecraft:survives_explosion"}],
            }],
            "random_sequence": "%s:blocks/%s" % (MOD, name),
        })
    print("Wrote the Amalgamator tier textures, models, blockstates, item models and loot tables.")


if __name__ == "__main__":
    main()

#!/usr/bin/env python3
"""Generates the Crystal Growth Chambers' assets (Quartz update, Q1). Needs Pillow for the textures.

Usage (from the repo root): python3 tools/quartz/gen_growth_chamber.py

For each of crystal_growth_chamber (Create's brass casing), compressed_crystal_growth_chamber (the same casing
recoloured steel grey, with two bands round the vessel) and parallel_crystal_growth_chamber (the red Parallel andesite
casing of parallel_kinetics):
  models/block/<id>/block.json  the static vessel: a footing, four corner posts, four glass panes (vanilla glass, cutout),
                                a seed stand, an intake port on the west face and the lid the shaft comes out of
  models/block/<id>/stub.json   the partial that spins with the shaft: a shaft stub (Create's axis textures) and a flange
  models/block/<id>/item.json   the block plus the stub
  textures/block/<id>/casing.png
  models/item/<id>.json, blockstates/<id>.json, loot_table/blocks/<id>.json
and blockstates/parallel_crystal_growth_chamber_lane.json (the lane reuses the Parallel model; it has no item model and
no loot table, see NO_ITEM / NO_LOOT in tools/check_assets.py).
The fluid box and the seed crystal are drawn by the block entity renderer. Everything is deterministic (no random), so a
run leaves `git status` clean.
"""

import json
import sys
from pathlib import Path

HERE = Path(__file__).resolve().parent
sys.path.insert(0, str(HERE.parent / "workshop"))
from workshop_common import (ASSETS, MOD, ROOT, TEXTURES, box, create_texture, recolour, save_texture,  # noqa: E402
                             write_model)

DATA = ROOT / "src/main/resources/data" / MOD

STEEL = [(0.0, (30, 32, 38)), (0.5, (92, 98, 110)), (1.0, (168, 176, 188))]
SIDES = ("north", "east", "south", "west")

IDS = ("crystal_growth_chamber", "compressed_crystal_growth_chamber", "parallel_crystal_growth_chamber")


def textures(block_id):
    return {
        "casing": "%s:block/%s/casing" % (MOD, block_id),
        "glass": "minecraft:block/glass",
        "axis": "create:block/axis",
        "axis_top": "create:block/axis_top",
        "particle": "%s:block/%s/casing" % (MOD, block_id),
    }


def frame(bands):
    e = [
        box([0, 0, 0], [16, 3, 16], "#casing", name="footing"),
        # Corner posts and the glass panes between them (a pane is drawn on both of its faces).
        box([2, 3, 2], [3.5, 13, 3.5], "#casing", name="post_nw"),
        box([12.5, 3, 2], [14, 13, 3.5], "#casing", name="post_ne"),
        box([2, 3, 12.5], [3.5, 13, 14], "#casing", name="post_sw"),
        box([12.5, 3, 12.5], [14, 13, 14], "#casing", name="post_se"),
        box([3.5, 3, 2.5], [12.5, 13, 3], "#glass", name="pane_n", uv=[0, 0, 16, 16]),
        box([3.5, 3, 13], [12.5, 13, 13.5], "#glass", name="pane_s", uv=[0, 0, 16, 16]),
        box([2.5, 3, 3.5], [3, 13, 12.5], "#glass", name="pane_w", uv=[0, 0, 16, 16]),
        box([13, 3, 3.5], [13.5, 13, 12.5], "#glass", name="pane_e", uv=[0, 0, 16, 16]),
        # The stand the seed crystal floats over, and the intake port pipes connect to.
        box([7.25, 3, 7.25], [8.75, 6.5, 8.75], "#casing", name="stand"),
        box([0, 6, 6], [2.5, 10, 10], "#casing", name="port"),
        # The lid the shaft comes out of.
        box([2, 13, 2], [14, 14, 14], "#casing", name="lid"),
    ]
    if bands:
        e += [
            box([1.75, 7, 1.75], [14.25, 8, 2.5], "#casing", name="band_n"),
            box([1.75, 7, 13.5], [14.25, 8, 14.25], "#casing", name="band_s"),
            box([1.75, 7, 2.5], [2.5, 8, 13.5], "#casing", name="band_w"),
            box([13.5, 7, 2.5], [14.25, 8, 13.5], "#casing", name="band_e"),
        ]
    return e


def stub():
    """The spinning part: Create's axis textures on a 4x4 shaft stub, and a flange over the lid."""
    side = [6, 0, 10, 2]
    end = [6, 6, 10, 10]
    axis = {f: "#axis" for f in SIDES} | {"up": "#axis_top", "down": "#axis_top"}
    return [
        box([6, 14, 6], [10, 16, 10], axis, uv={"north": side, "east": side, "south": side, "west": side,
                                                  "up": end, "down": end}, name="shaft"),
        box([4.5, 14, 4.5], [11.5, 15, 11.5], "#casing", name="flange"),
    ]


def model(block_id, elements):
    return {"parent": "minecraft:block/block", "render_type": "minecraft:cutout", "textures": textures(block_id),
            "elements": elements}


def write_json(path, data):
    path.parent.mkdir(parents=True, exist_ok=True)
    path.write_text(json.dumps(data, indent=2) + "\n")


def casing(block_id):
    if block_id == "crystal_growth_chamber":
        return create_texture("block/brass_casing")
    if block_id == "compressed_crystal_growth_chamber":
        return recolour(create_texture("block/brass_casing"), STEEL)
    from PIL import Image
    img = Image.open(TEXTURES / "block/parallel_kinetics/andesite_casing.png")
    img.load()
    return img.convert("RGBA")


def loot(block_id):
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
    for block_id in IDS:
        bands = block_id.startswith("compressed")
        write_model("block/%s/block" % block_id, model(block_id, frame(bands)))
        write_model("block/%s/stub" % block_id, model(block_id, stub()))
        write_model("block/%s/item" % block_id, model(block_id, frame(bands) + stub()))
        write_json(ASSETS / "models/item" / (block_id + ".json"), {"parent": "%s:block/%s/item" % (MOD, block_id)})
        save_texture("block/%s/casing" % block_id, casing(block_id))
        write_json(DATA / "loot_table/blocks" / (block_id + ".json"), loot(block_id))
        block_model = "%s:block/%s/block" % (MOD, block_id)
        if block_id.startswith("parallel"):
            row = {"axis=x": {"model": block_model}, "axis=z": {"model": block_model, "y": 90}}
            lane = {"axis=%s,positive=%s" % (a, p): dict(row["axis=" + a]) for a in ("x", "z") for p in ("false", "true")}
            write_json(ASSETS / "blockstates" / (block_id + ".json"), {"variants": row})
            write_json(ASSETS / "blockstates" / (block_id + "_lane.json"), {"variants": lane})
        else:
            write_json(ASSETS / "blockstates" / (block_id + ".json"), {"variants": {"": {"model": block_model}}})
    print("Wrote the Crystal Growth Chamber models, textures, blockstates and loot tables.")


if __name__ == "__main__":
    main()

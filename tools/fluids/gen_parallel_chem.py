#!/usr/bin/env python3
"""Generates the Fluid Expansion F10b assets: the Parallel and Routed Chemical Reactor and Electrolyzer. Never hand-edit them.

Usage (from the repo root, needs Pillow; run tools/fluids/gen_steel_a.py first): python3 tools/fluids/gen_parallel_chem.py

Owns (all under src/main/resources/):
  assets/createevenmorerecipes/textures/block/fluid_expansion/{parallel,routed}_{reactor_band,reactor_top,electrolyzer_body}.png
  assets/createevenmorerecipes/models/block/fluid_expansion/{parallel,routed}_{chemical_reactor,electrolyzer}.json
  assets/createevenmorerecipes/blockstates/{parallel,routed}_{chemical_reactor,electrolyzer}{,_lane}.json
  assets/createevenmorerecipes/models/item/{parallel,routed}_{chemical_reactor,electrolyzer}.json
  data/createevenmorerecipes/loot_table/blocks/{parallel,routed}_{chemical_reactor,electrolyzer}.json (lanes have none)

The tier models are children of the base machines' models with the band / top (Reactor) or body (Electrolyzer) texture
recoloured red (Parallel) or magenta (Routed), like the Stabilizing Bath tiers. The lanes reuse the master's model.
Deterministic: a rerun leaves git status clean.
"""

import json
import sys
from pathlib import Path

from PIL import Image

sys.path.insert(0, str(Path(__file__).resolve().parent.parent / "workshop"))
from workshop_common import recolour  # noqa: E402

ROOT = Path(__file__).resolve().parent.parent.parent
ASSETS = ROOT / "src/main/resources/assets/createevenmorerecipes"
DATA = ROOT / "src/main/resources/data/createevenmorerecipes"
MOD = "createevenmorerecipes"
TEX = ASSETS / "textures/block/fluid_expansion"

RED = [(0.0, (40, 10, 10)), (0.5, (140, 36, 32)), (1.0, (214, 96, 84))]
MAGENTA = [(0.0, (40, 10, 38)), (0.5, (136, 40, 130)), (1.0, (210, 100, 200))]
TIERS = {"parallel": RED, "routed": MAGENTA}
# base id -> (model name under models/block/fluid_expansion, [(texture key, base texture name)], particle key)
MACHINES = {
    "chemical_reactor": ("reactor", [("band", "reactor_band"), ("top", "reactor_top")], "band"),
    "electrolyzer": ("electrolyzer", [("body", "electrolyzer_body")], "body"),
}


def write(path, j):
    p = ASSETS / path
    p.parent.mkdir(parents=True, exist_ok=True)
    p.write_text(json.dumps(j, indent=2) + "\n")


def loot(block):
    return {
        "type": "minecraft:block",
        "pools": [{"rolls": 1.0, "bonus_rolls": 0.0,
                   "entries": [{"type": "minecraft:item", "name": "%s:%s" % (MOD, block)}],
                   "conditions": [{"condition": "minecraft:survives_explosion"}]}],
        "random_sequence": "%s:blocks/%s" % (MOD, block),
    }


def main():
    for tier, ramp in TIERS.items():
        for base, (_, textures, particle) in MACHINES.items():
            block_id = "%s_%s" % (tier, base)
            tex = {}
            for key, name in textures:
                img = Image.open(TEX / (name + ".png")).convert("RGBA")
                out = "%s_%s" % (tier, name)
                recolour(img, ramp).save(TEX / (out + ".png"))
                tex[key] = "%s:block/fluid_expansion/%s" % (MOD, out)
            tex["particle"] = tex[particle]
            model = "%s:block/fluid_expansion/%s" % (MOD, block_id)
            write("models/block/fluid_expansion/%s.json" % block_id,
                  {"parent": "%s:block/fluid_expansion/%s" % (MOD, base), "textures": tex})
            write("models/item/%s.json" % block_id, {"parent": model})
            master = {"axis=x": {"model": model}, "axis=z": {"model": model, "y": 90}}
            write("blockstates/%s.json" % block_id, {"variants": master})
            lane = {}
            for axis, extra in (("x", {}), ("z", {"y": 90})):
                for positive in ("true", "false"):
                    lane["axis=%s,positive=%s" % (axis, positive)] = {"model": model, **extra}
            write("blockstates/%s_lane.json" % block_id, {"variants": lane})
            out = DATA / ("loot_table/blocks/%s.json" % block_id)
            out.parent.mkdir(parents=True, exist_ok=True)
            out.write_text(json.dumps(loot(block_id), indent=2) + "\n")
    print("Wrote the Parallel / Routed Chemical Reactor and Electrolyzer assets.")


if __name__ == "__main__":
    main()

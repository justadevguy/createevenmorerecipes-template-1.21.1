#!/usr/bin/env python3
"""Generates the Dispatch Core's assets (Quartz update, Q14): texture, block model, blockstate, item model and loot
table. Never hand-edit them.

Usage (from the repo root, needs Pillow):

    python3 tools/quartz/gen_dispatch_core.py

The texture is the Network Monitor's committed one (textures/block/network_monitor.png) recoloured onto the Prismatic
Quartz ramp of gen_quartz_assets.py (luminance onto dark -> colour -> near-white, the hue cycling along the image
diagonal), so the desk keeps the monitor's shading with a prismatic accent. The model is a child of Create's
`block/stock_ticker`, like the Network Monitor's. Deterministic (no random), so a rerun leaves `git status` clean.
"""

import json
import sys
from pathlib import Path

from PIL import Image

sys.path.insert(0, str(Path(__file__).resolve().parent))
import gen_quartz_assets as qa  # noqa: E402  (ramps and recolour; importing writes nothing)

ROOT = Path(__file__).resolve().parent.parent.parent
RES = ROOT / "src/main/resources"
ASSETS = RES / "assets/createevenmorerecipes"
DATA = RES / "data/createevenmorerecipes"
MOD = "createevenmorerecipes"
ID = "dispatch_core"
SOURCE = ASSETS / "textures/block/network_monitor.png"


def write_json(path, obj):
    path.parent.mkdir(parents=True, exist_ok=True)
    path.write_text(json.dumps(obj, indent=2) + "\n")


def main():
    prismatic = next(t for t in qa.TYPES if t.key == "prismatic")
    texture = qa.recolour(Image.open(SOURCE), qa.ramp_for(prismatic, lift=0.0))
    out = ASSETS / ("textures/block/%s.png" % ID)
    out.parent.mkdir(parents=True, exist_ok=True)
    texture.save(out)

    write_json(ASSETS / ("models/block/%s.json" % ID), {
        "parent": "create:block/stock_ticker",
        "render_type": "minecraft:cutout",
        "textures": {"0": "%s:block/%s" % (MOD, ID), "particle": "create:block/andesite_casing"},
    })
    write_json(ASSETS / ("models/item/%s.json" % ID), {"parent": "%s:block/%s" % (MOD, ID)})
    model = "%s:block/%s" % (MOD, ID)
    write_json(ASSETS / ("blockstates/%s.json" % ID), {"variants": {
        "facing=east": {"model": model, "y": 90},
        "facing=north": {"model": model},
        "facing=south": {"model": model, "y": 180},
        "facing=west": {"model": model, "y": 270},
    }})
    write_json(DATA / ("loot_table/blocks/%s.json" % ID), {
        "type": "minecraft:block",
        "pools": [{
            "bonus_rolls": 0.0,
            "conditions": [{"condition": "minecraft:survives_explosion"}],
            "entries": [{"type": "minecraft:item", "name": "%s:%s" % (MOD, ID)}],
            "rolls": 1.0,
        }],
        "random_sequence": "%s:blocks/%s" % (MOD, ID),
    })
    print("Wrote the Dispatch Core assets.")


if __name__ == "__main__":
    main()

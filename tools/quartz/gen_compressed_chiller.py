#!/usr/bin/env python3
"""Generates the Compressed Cryo Chiller's assets (Quartz update, Q6 Frost): textures, models, blockstate, item model and
loot table. Never hand-edit them.

Usage (from the repo root, needs Pillow):

    python3 tools/quartz/gen_compressed_chiller.py

The textures are recolours of the Cryo Chiller's own committed ones (textures/block/cryo_chiller/, written by
tools/gen_industry_textures.py), like every other Compressed machine: the frame (casing) in the dark copper of the
Compressed machines, the vessel and the impeller blade in a deeper, frost-quartz-tinted ice. The models are child JSONs
that swap the textures of the Cryo Chiller's `block`, `impeller` and `item` models. Deterministic (no random), so a
rerun leaves `git status` clean.
"""

import json
import sys
from pathlib import Path

sys.path.insert(0, str(Path(__file__).resolve().parent.parent / "workshop"))
from workshop_common import (ASSETS, DARK_COPPER, MOD, ROOT, child_model, recolour, save_texture,  # noqa: E402
                             write_model)

from PIL import Image  # noqa: E402

SRC = ASSETS / "textures/block/cryo_chiller"
ID = "compressed_cryo_chiller"
# Deeper ice than the base Chiller's vessel, leaning toward the Frost Quartz colour (0x9FDDF0) at the highlights.
DEEP_ICE = [(0.0, (22, 54, 96)), (0.5, (74, 134, 190)), (1.0, (168, 224, 240))]

TEXTURES = {
    "casing": (DARK_COPPER, "casing"),
    "vessel": (DEEP_ICE, "vessel"),
    "blade": (DEEP_ICE, "blade"),
}


def main():
    keys = {}
    for key, (ramp, src) in TEXTURES.items():
        save_texture("block/%s/%s" % (ID, key), recolour(Image.open(SRC / (src + ".png")), ramp))
        keys[key] = "%s:block/%s/%s" % (MOD, ID, key)
    keys["particle"] = keys["casing"]
    for part in ("block", "impeller", "item"):
        write_model("block/%s/%s" % (ID, part), child_model("%s:block/cryo_chiller/%s" % (MOD, part), keys))

    (ASSETS / "blockstates").mkdir(parents=True, exist_ok=True)
    (ASSETS / ("blockstates/%s.json" % ID)).write_text(json.dumps(
        {"variants": {"": {"model": "%s:block/%s/block" % (MOD, ID)}}}, indent=2) + "\n")
    write_model("item/" + ID, {"parent": "%s:block/%s/item" % (MOD, ID)})

    loot = ROOT / "src/main/resources/data" / MOD / "loot_table/blocks"
    loot.mkdir(parents=True, exist_ok=True)
    (loot / (ID + ".json")).write_text(json.dumps({
        "type": "minecraft:block",
        "pools": [{
            "rolls": 1.0, "bonus_rolls": 0.0,
            "entries": [{"type": "minecraft:item", "name": "%s:%s" % (MOD, ID)}],
            "conditions": [{"condition": "minecraft:survives_explosion"}],
        }],
        "random_sequence": "%s:blocks/%s" % (MOD, ID),
    }, indent=2) + "\n")
    print("Wrote the Compressed Cryo Chiller assets.")


if __name__ == "__main__":
    main()

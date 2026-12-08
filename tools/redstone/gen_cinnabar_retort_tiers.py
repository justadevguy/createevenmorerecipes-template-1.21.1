#!/usr/bin/env python3
"""Generates the Cinnabar Retort tiers' assets (R11a of the Redstone Synthesis update; needs Pillow, reuses
tools/redstone/gen_cinnabar_retort.py for the shapes and tools/workshop/workshop_common.py).

Usage (from the repo root): python3 tools/redstone/gen_cinnabar_retort_tiers.py

Three tiers, each the base retort's models recoloured: compressed_cinnabar_retort (dark blue steel with dark copper
fittings and a second reinforcing band on the vessel), parallel_cinnabar_retort (red-tinted iron) and
routed_cinnabar_retort (magenta-tinted iron). Per tier: textures/block/<id>/{iron,pipe,band,brass,door,door_lit}.png,
models/block/<id>/{unlit,lit}.json, the blockstate (the row masters add the `axis` key, the lane blockstates add
`axis` and `positive`), the item model and, for the three item blocks, the loot table. A lane has no item and no loot.
A run is repeatable. The mineable / non_movable tags, the item tag and the lang entries are plain edits.
"""

import sys
from pathlib import Path

sys.path.insert(0, str(Path(__file__).resolve().parent))
import gen_cinnabar_retort as base  # noqa: E402
from workshop_common import ASSETS, MOD, ROOT, box, save_texture, write_model  # noqa: E402

STEEL = [(0x14, 0x18, 0x20), (0x28, 0x30, 0x3C), (0x40, 0x4C, 0x5C), (0x68, 0x78, 0x8C)]
STEEL_PIPE = [(0x1C, 0x22, 0x2C), (0x34, 0x3E, 0x4C), (0x50, 0x5E, 0x70), (0x78, 0x8A, 0xA0)]
DARK_COPPER = [(60, 30, 18), (110, 60, 36), (150, 90, 60), (190, 130, 96)]
RED = [(0x2A, 0x14, 0x14), (0x52, 0x24, 0x24), (0x7A, 0x34, 0x34), (0xA6, 0x52, 0x52)]
RED_PIPE = [(0x34, 0x1A, 0x1A), (0x5C, 0x2C, 0x2C), (0x84, 0x3E, 0x3E), (0xB0, 0x60, 0x60)]
MAGENTA = [(0x2A, 0x14, 0x2A), (0x52, 0x24, 0x52), (0x7A, 0x34, 0x7A), (0xA6, 0x52, 0xA6)]
MAGENTA_PIPE = [(0x34, 0x1A, 0x34), (0x5C, 0x2C, 0x5C), (0x84, 0x3E, 0x84), (0xB0, 0x60, 0xB0)]

# id, iron ramp, pipe ramp, brass ramp, extra reinforcing band, row axis in the blockstate, lane id
TIERS = (
    ("compressed_cinnabar_retort", STEEL, STEEL_PIPE, DARK_COPPER, True, False, None),
    ("parallel_cinnabar_retort", RED, RED_PIPE, base.BRASS, False, True, "parallel_cinnabar_retort_lane"),
    ("routed_cinnabar_retort", MAGENTA, MAGENTA_PIPE, base.BRASS, False, True, "routed_cinnabar_retort_lane"),
)
ROTATIONS = {"south": 0, "west": 90, "north": 180, "east": 270}


def tier_elements(lit, reinforced):
    parts = base.elements(lit)
    if reinforced:
        parts.append(box([3.3, 8.2, 3.3], [12.7, 8.8, 12.7], "#brass", name="belly_band_low"))
        parts.append(box([0.4, 0, 0.4], [15.6, 1, 15.6], "#band", name="firebox_plinth"))
    return parts


def variants(model_dir, axis, positive):
    out = {}
    axes = ("x", "z") if axis else (None,)
    for ax in axes:
        for pos in ("false", "true") if positive else (None,):
            for facing, y in ROTATIONS.items():
                for lit in ("false", "true"):
                    key = ",".join(p for p in (
                        "axis=%s" % ax if ax else None, "facing=%s" % facing, "lit=%s" % lit,
                        "positive=%s" % pos if pos else None) if p)
                    entry = {"model": "%s:%s/%s" % (MOD, model_dir, "lit" if lit == "true" else "unlit")}
                    if y:
                        entry["y"] = y
                    out[key] = entry
    return out


def main():
    for block_id, iron, pipe, brass, reinforced, row, lane in TIERS:
        base.IRON, base.PIPE, base.BRASS = iron, pipe, brass
        base.BLOCK_ID = block_id
        base.DIR = "block/%s" % block_id
        d = base.DIR
        save_texture(d + "/iron", base.iron_texture())
        save_texture(d + "/pipe", base.speckled(pipe, 63))
        save_texture(d + "/band", base.band_texture())
        save_texture(d + "/brass", base.speckled(brass, 65))
        save_texture(d + "/door", base.door_texture(False))
        save_texture(d + "/door_lit", base.door_texture(True))
        for lit in (False, True):
            m = base.model(lit)
            m["elements"] = tier_elements(lit, reinforced)
            write_model(d + ("/lit" if lit else "/unlit"), m)
        base.write_json(ASSETS / "blockstates" / (block_id + ".json"), {"variants": variants(d, row, False)})
        if lane:
            base.write_json(ASSETS / "blockstates" / (lane + ".json"), {"variants": variants(d, True, True)})
        base.write_json(ASSETS / "models" / "item" / (block_id + ".json"), {"parent": "%s:%s/unlit" % (MOD, d)})
        base.write_json(ROOT / "src/main/resources/data" / MOD / "loot_table" / "blocks" / (block_id + ".json"), {
            "type": "minecraft:block",
            "pools": [{
                "rolls": 1.0,
                "bonus_rolls": 0.0,
                "entries": [{"type": "minecraft:item", "name": "%s:%s" % (MOD, block_id)}],
                "conditions": [{"condition": "minecraft:survives_explosion"}],
            }],
            "random_sequence": "%s:blocks/%s" % (MOD, block_id),
        })
    print("Wrote the Cinnabar Retort tier textures, models, blockstates, item models and loot tables.")


if __name__ == "__main__":
    main()

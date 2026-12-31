#!/usr/bin/env python3
"""Frontier FR24: blockstates, models, item models and loot tables for Calloy and new Compressed tiers.

Usage: python3 tools/frontier/gen_calloy_tiers.py
"""

import json
import sys
from pathlib import Path

HERE = Path(__file__).resolve().parent
sys.path.insert(0, str(HERE.parent / "workshop"))
from workshop_common import ASSETS, write_model  # noqa: E402

ROOT = HERE.parent.parent
DATA = ROOT / "src/main/resources/data/createevenmorerecipes"
MOD = "createevenmorerecipes"


def write_json(path, obj):
    path.parent.mkdir(parents=True, exist_ok=True)
    path.write_text(json.dumps(obj, indent=2) + "\n")


def loot(block_id):
    return {
        "type": "minecraft:block",
        "pools": [{"rolls": 1.0, "bonus_rolls": 0.0,
                   "entries": [{"type": "minecraft:item", "name": "%s:%s" % (MOD, block_id)}],
                   "conditions": [{"condition": "minecraft:survives_explosion"}]}],
        "random_sequence": "%s:blocks/%s" % (MOD, block_id),
    }


def bs_single(block_id, model_path):
    write_json(ASSETS / "blockstates" / (block_id + ".json"),
               {"variants": {"": {"model": "%s:%s" % (MOD, model_path)}}})


def bs_facing(block_id, model_path):
    rot = {"north": 0, "east": 90, "south": 180, "west": 270}
    variants = {}
    for f, y in rot.items():
        v = {"model": "%s:%s" % (MOD, model_path)}
        if y:
            v["y"] = y
        variants["facing=" + f] = v
    write_json(ASSETS / "blockstates" / (block_id + ".json"), {"variants": variants})


def bs_facing_lit(block_id, model_off, model_on):
    rot = {"north": 0, "east": 90, "south": 180, "west": 270}
    variants = {}
    for f, y in rot.items():
        for lit, m in (("false", model_off), ("true", model_on)):
            v = {"model": "%s:%s" % (MOD, m)}
            if y:
                v["y"] = y
            variants["facing=%s,lit=%s" % (f, lit)] = v
    write_json(ASSETS / "blockstates" / (block_id + ".json"), {"variants": variants})


def child(target, parent):
    write_model(target, {"parent": "%s:%s" % (MOD, parent)})


def main():
    # 1. calloy_jaw_crusher
    child("block/calloy_jaw_crusher/block", "block/jaw_crusher/block")
    child("block/calloy_jaw_crusher/rotor", "block/jaw_crusher/rotor")
    child("block/calloy_jaw_crusher/item", "block/jaw_crusher/item")
    bs_single("calloy_jaw_crusher", "block/calloy_jaw_crusher/block")
    write_json(ASSETS / "models/item/calloy_jaw_crusher.json", {"parent": "%s:block/calloy_jaw_crusher/item" % MOD})
    write_json(DATA / "loot_table/blocks/calloy_jaw_crusher.json", loot("calloy_jaw_crusher"))

    # 2. calloy_pottery_kiln
    child("block/calloy_pottery_kiln/block", "block/pottery_kiln/block")
    child("block/calloy_pottery_kiln/block_lit", "block/pottery_kiln/block_lit")
    bs_facing_lit("calloy_pottery_kiln", "block/calloy_pottery_kiln/block", "block/calloy_pottery_kiln/block_lit")
    write_json(ASSETS / "models/item/calloy_pottery_kiln.json", {"parent": "%s:block/calloy_pottery_kiln/block" % MOD})
    write_json(DATA / "loot_table/blocks/calloy_pottery_kiln.json", loot("calloy_pottery_kiln"))

    # 3. calloy_pot_still
    child("block/calloy_pot_still/block", "block/pot_still/block")
    bs_facing("calloy_pot_still", "block/calloy_pot_still/block")
    write_json(ASSETS / "models/item/calloy_pot_still.json", {"parent": "%s:block/calloy_pot_still/block" % MOD})
    write_json(DATA / "loot_table/blocks/calloy_pot_still.json", loot("calloy_pot_still"))

    # 4. calloy_item_vacuum
    child("block/calloy_item_vacuum/block", "block/galvanized_item_vacuum/block")
    child("block/calloy_item_vacuum/fan", "block/galvanized_item_vacuum/fan")
    child("block/calloy_item_vacuum/item", "block/galvanized_item_vacuum/item")
    bs_single("calloy_item_vacuum", "block/calloy_item_vacuum/block")
    write_json(ASSETS / "models/item/calloy_item_vacuum.json", {"parent": "%s:block/calloy_item_vacuum/item" % MOD})
    write_json(DATA / "loot_table/blocks/calloy_item_vacuum.json", loot("calloy_item_vacuum"))

    # 5. calloy_horse_gin & compressed_horse_gin
    for prefix in ("calloy_horse_gin", "compressed_horse_gin"):
        child("block/%s/block" % prefix, "block/horse_gin/block")
        child("block/%s/item" % prefix, "block/horse_gin/item")
        bs_single(prefix, "block/%s/block" % prefix)
        write_json(ASSETS / ("models/item/%s.json" % prefix), {"parent": "%s:block/%s/item" % (MOD, prefix)})
        write_json(DATA / ("loot_table/blocks/%s.json" % prefix), loot(prefix))

    # 6. calloy_copper_kettle & compressed_copper_kettle
    for prefix in ("calloy_copper_kettle", "compressed_copper_kettle"):
        child("block/%s" % prefix, "block/copper_kettle")
        child("block/%s_lit" % prefix, "block/copper_kettle_lit")
        bs_facing_lit(prefix, "block/%s" % prefix, "block/%s_lit" % prefix)
        write_json(ASSETS / ("models/item/%s.json" % prefix), {"parent": "%s:block/%s" % (MOD, prefix)})
        write_json(DATA / ("loot_table/blocks/%s.json" % prefix), loot(prefix))

    # 7. calloy_irrigation_sprinkler & compressed_irrigation_sprinkler
    for prefix in ("calloy_irrigation_sprinkler", "compressed_irrigation_sprinkler"):
        child("block/%s/block" % prefix, "block/irrigation_sprinkler/block")
        child("block/%s/head" % prefix, "block/irrigation_sprinkler/head")
        child("block/%s/item" % prefix, "block/irrigation_sprinkler/item")
        bs_single(prefix, "block/%s/block" % prefix)
        write_json(ASSETS / ("models/item/%s.json" % prefix), {"parent": "%s:block/%s/item" % (MOD, prefix)})
        write_json(DATA / ("loot_table/blocks/%s.json" % prefix), loot(prefix))

    print("wrote calloy tier assets")


if __name__ == "__main__":
    main()

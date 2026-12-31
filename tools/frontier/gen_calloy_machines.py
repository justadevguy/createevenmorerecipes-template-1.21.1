#!/usr/bin/env python3
"""Frontier FR25: blockstates, models, item models and loot tables for the 7 new Calloy machines.

Usage: python3 tools/frontier/gen_calloy_machines.py
"""

import json
import sys
from pathlib import Path

HERE = Path(__file__).resolve().parent
sys.path.insert(0, str(HERE.parent / "workshop"))
from workshop_common import ASSETS, box, write_model  # noqa: E402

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


def bs_axis(block_id, model_path):
    rot = {"x": {"x": 90, "y": 90}, "y": {}, "z": {"x": 90, "y": 180}}
    write_json(ASSETS / "blockstates" / (block_id + ".json"), {
        "variants": {"axis=%s" % a: {"model": "%s:%s" % (MOD, model_path), **r} for a, r in rot.items()}
    })


def main():
    casing = "%s:block/calloy_casing" % MOD
    sheet = "%s:block/calloy_sheet_block" % MOD
    block = "%s:block/calloy_block" % MOD
    all_faces = lambda t: {f: t for f in ("north", "south", "east", "west", "up", "down")}  # noqa: E731

    # 1. calloy_torque_converter
    write_model("block/calloy_torque_converter/block", {
        "parent": "minecraft:block/block",
        "textures": {"particle": casing},
        "elements": [
            box([2, 2, 0], [14, 14, 16], all_faces(casing)),
            box([1, 4, 4], [15, 12, 12], all_faces(sheet)),
        ],
    })
    bs_axis("calloy_torque_converter", "block/calloy_torque_converter/block")
    write_json(ASSETS / "models/item/calloy_torque_converter.json",
               {"parent": "%s:block/calloy_torque_converter/block" % MOD})
    write_json(DATA / "loot_table/blocks/calloy_torque_converter.json", loot("calloy_torque_converter"))

    # 2. calloy_hopper_sorter
    write_model("block/calloy_hopper_sorter/block", {
        "parent": "minecraft:block/block",
        "textures": {"particle": casing},
        "elements": [
            box([0, 10, 0], [16, 16, 16], all_faces(casing)),
            box([4, 4, 4], [12, 10, 12], all_faces(sheet)),
            box([5, 0, 5], [11, 4, 11], all_faces(block)),
            box([5, 5, 0], [11, 10, 4], all_faces(sheet)),
        ],
    })
    bs_facing("calloy_hopper_sorter", "block/calloy_hopper_sorter/block")
    write_json(ASSETS / "models/item/calloy_hopper_sorter.json",
               {"parent": "%s:block/calloy_hopper_sorter/block" % MOD})
    write_json(DATA / "loot_table/blocks/calloy_hopper_sorter.json", loot("calloy_hopper_sorter"))

    # 3. calloy_rolling_mill
    write_model("block/calloy_rolling_mill/block", {
        "parent": "minecraft:block/block",
        "textures": {"particle": casing},
        "elements": [
            box([0, 0, 0], [16, 4, 16], all_faces(casing)),
            box([1, 4, 1], [4, 14, 15], all_faces(sheet)),
            box([12, 4, 1], [15, 14, 15], all_faces(sheet)),
        ],
    })
    write_model("block/calloy_rolling_mill/roller", {
        "parent": "create:block/shaft_half",
        "textures": {"0": "create:block/axis", "1": "create:block/axis_top", "particle": "create:block/axis"},
    })
    bs_single("calloy_rolling_mill", "block/calloy_rolling_mill/block")
    write_json(ASSETS / "models/item/calloy_rolling_mill.json",
               {"parent": "%s:block/calloy_rolling_mill/block" % MOD})
    write_json(DATA / "loot_table/blocks/calloy_rolling_mill.json", loot("calloy_rolling_mill"))

    # 4. calloy_ore_washer
    write_model("block/calloy_ore_washer/block", {
        "parent": "minecraft:block/block",
        "textures": {"particle": casing},
        "elements": [
            box([0, 0, 0], [16, 3, 16], all_faces(casing)),
            box([1, 3, 1], [15, 14, 3], all_faces(sheet)),
            box([1, 3, 13], [15, 14, 15], all_faces(sheet)),
            box([1, 3, 3], [3, 14, 13], all_faces(sheet)),
            box([13, 3, 3], [15, 14, 13], all_faces(sheet)),
        ],
    })
    write_model("block/calloy_ore_washer/impeller", {
        "parent": "create:block/shaft_half",
        "textures": {"0": "create:block/axis", "1": "create:block/axis_top", "particle": "create:block/axis"},
    })
    bs_single("calloy_ore_washer", "block/calloy_ore_washer/block")
    write_json(ASSETS / "models/item/calloy_ore_washer.json",
               {"parent": "%s:block/calloy_ore_washer/block" % MOD})
    write_json(DATA / "loot_table/blocks/calloy_ore_washer.json", loot("calloy_ore_washer"))

    # 5. calloy_auto_planter
    write_model("block/calloy_auto_planter/block", {
        "parent": "minecraft:block/block",
        "textures": {"particle": casing},
        "elements": [
            box([1, 0, 1], [15, 10, 15], all_faces(casing)),
            box([3, 10, 3], [13, 15, 13], all_faces(sheet)),
        ],
    })
    write_model("block/calloy_auto_planter/rotor", {
        "parent": "create:block/shaft_half",
        "textures": {"0": "create:block/axis", "1": "create:block/axis_top", "particle": "create:block/axis"},
    })
    bs_single("calloy_auto_planter", "block/calloy_auto_planter/block")
    write_json(ASSETS / "models/item/calloy_auto_planter.json",
               {"parent": "%s:block/calloy_auto_planter/block" % MOD})
    write_json(DATA / "loot_table/blocks/calloy_auto_planter.json", loot("calloy_auto_planter"))

    # 6. calloy_tool_forge
    write_model("block/calloy_tool_forge/block", {
        "parent": "minecraft:block/block",
        "textures": {"particle": block},
        "elements": [
            box([2, 0, 2], [14, 4, 14], all_faces(casing)),
            box([4, 4, 4], [12, 10, 12], all_faces(sheet)),
            box([1, 10, 3], [15, 15, 13], all_faces(block)),
        ],
    })
    bs_facing("calloy_tool_forge", "block/calloy_tool_forge/block")
    write_json(ASSETS / "models/item/calloy_tool_forge.json",
               {"parent": "%s:block/calloy_tool_forge/block" % MOD})
    write_json(DATA / "loot_table/blocks/calloy_tool_forge.json", loot("calloy_tool_forge"))

    # 7. calloy_pressure_valve (copy bronze_fluid_valve blockstate & models)
    valve_bs = json.loads((ASSETS / "blockstates/bronze_fluid_valve.json").read_text())
    for v in valve_bs["variants"].values():
        v["model"] = v["model"].replace("bronze_fluid_valve", "calloy_pressure_valve")
    write_json(ASSETS / "blockstates/calloy_pressure_valve.json", valve_bs)
    for m in ("block_horizontal_closed", "block_vertical_closed", "block_horizontal_open", "block_vertical_open", "item"):
        write_model("block/calloy_pressure_valve/" + m, {"parent": "%s:block/bronze_fluid_valve/%s" % (MOD, m)})
    write_json(ASSETS / "models/item/calloy_pressure_valve.json",
               {"parent": "%s:block/calloy_pressure_valve/item" % MOD})
    write_json(DATA / "loot_table/blocks/calloy_pressure_valve.json", loot("calloy_pressure_valve"))

    print("wrote calloy machine assets")


if __name__ == "__main__":
    main()

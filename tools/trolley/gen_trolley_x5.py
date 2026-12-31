#!/usr/bin/env python3
"""Trolley Expansion chat 5 (junctions + monitoring): textures, models, blockstates, item models, loot tables, recipes
and the `trolley_junctions` / `trolley_monitoring` advancements of the Overflow Switch, Ratio Switch, Merge Gate, Cargo
Detector and Line Monitor (never hand-edit them; guide/systems/trolley.md "Trolley Expansion chat 5").

Usage (from the repo root, needs Pillow):

    python3 tools/trolley/gen_trolley_x5.py

Reuses the chat 1 helpers (`gen_trolley_chat1.py`), the lamp tile of chat 2 (`gen_trolley_chat2.py`) and the advancement
helper of expansion chat 1 (`gen_trolley_x1.py`). Writes `textures/block/trolley/{overflow,ratio}_*`, `{merge,cargo,monitor}_{off,on}`,
`models/block/trolley/`, `blockstates/<id>.json`, `models/item/<id>.json`, `loot_table/blocks/<id>.json`,
`recipe/crafting/trolley/<id>.json` and `advancement/kinetic/{trolley_junctions,trolley_monitoring}.json`. Deterministic: a
rerun leaves `git status` clean. Lang keys are not written here (tools/lang_add.py once, then hand-edited).
"""

import sys
from pathlib import Path

HERE = Path(__file__).resolve().parent
sys.path.insert(0, str(HERE))
from gen_trolley_chat1 import (  # noqa: E402
    ASSETS, B, DATA, DIRS, MECH, RAIL_TEX, TEX_BLOCK, arm, arrow, bm, box, item, lg, loot, model, panel, part, ref, save,
    write_json)
from gen_trolley_chat2 import lamp  # noqa: E402
from gen_trolley_x1 import advancement  # noqa: E402

# Switch families: kind -> (block id, hub colours, marker colours, marker arrow colour)
SWITCHES = {
    "overflow": ("overflow_switch", ((40, 84, 96), (120, 176, 190)), ((30, 120, 170), (90, 190, 240), (6, 40, 70)), (230, 100, 20)),
    "ratio": ("ratio_switch", ((88, 70, 40), (190, 160, 100)), ((150, 40, 130), (230, 110, 210), (60, 8, 50)), (40, 130, 60)),
}
# Control lamps: kind -> (off hub, on hub, lamp off, lamp on, glyph)
LAMPS = {
    "merge": (((70, 62, 54), (160, 148, 130)), ((90, 80, 64), (210, 190, 150)), (130, 110, 60), (250, 220, 90), 1),
    "cargo": (((50, 70, 50), (130, 170, 130)), ((64, 92, 64), (160, 220, 160)), (70, 130, 70), (120, 255, 130), 2),
    "monitor": (((56, 56, 88), (140, 140, 190)), ((70, 70, 112), (180, 180, 250)), (80, 90, 150), (150, 200, 255), 3),
}
CONTROL_IDS = {"merge": "merge_gate", "cargo": "cargo_detector", "monitor": "line_monitor"}


def textures():
    for n, (kind, (bid, hub, mark, closed)) in enumerate(SWITCHES.items()):
        save(panel(*hub, 240 + n * 3, border=tuple(c // 2 for c in hub[0]), rivets=True), TEX_BLOCK / (kind + "_hub.png"))
        save(arrow(panel(mark[0], mark[1], 241 + n * 3, border=mark[2]), mark[2]), TEX_BLOCK / (kind + "_output.png"))
        save(arrow(panel((120, 20, 16), (220, 64, 52), 242 + n * 3, border=(60, 8, 6)), (40, 4, 4)), TEX_BLOCK / (kind + "_closed.png"))
    for n, (kind, (off, lit, lamp_off, lamp_on, glyph)) in enumerate(LAMPS.items()):
        save(lamp(off, lamp_off, 250 + n * 2, glyph), TEX_BLOCK / ("%s_off.png" % kind))
        save(lamp(lit, lamp_on, 251 + n * 2, glyph), TEX_BLOCK / ("%s_on.png" % kind))


def models():
    for kind in SWITCHES:
        stex = dict(RAIL_TEX, hub=B + kind + "_hub", mark=B + kind + "_output", closed=B + kind + "_closed")
        bm(kind + "_core", model([box((3, 3, 3), (13, 13, 13), "#hub")], stex, "#hub"))
        for d in DIRS:
            bm("%s_output_%s" % (kind, d), model([part(d, (5, 5, 2.5), (11, 11, 3), "#mark", skip=("south",))], stex, "#mark"))
            bm("%s_forced_%s" % (kind, d), model([part(d, (5, 5, 2.5), (11, 11, 3), "#closed", skip=("south",))], stex, "#closed"))
        bm(kind + "_item", model([box((3, 3, 3), (13, 13, 13), "#hub")] + arm("north") + arm("south")
                                 + [part("east", (5, 5, 2.5), (11, 11, 3), "#mark", skip=("south",))], stex, "#hub"))
    for kind in LAMPS:
        for state in ("off", "on"):
            ctex = dict(RAIL_TEX, hub=B + kind + "_" + state)
            bm("control_%s_%s" % (kind, state), model([box((3, 3, 3), (13, 13, 13), "#hub")], ctex, "#hub"))
        ctex = dict(RAIL_TEX, hub=B + kind + "_off")
        bm("control_%s_item" % kind, model([box((3, 3, 3), (13, 13, 13), "#hub")] + arm("east") + arm("west"), ctex, "#hub"))


def blockstates():
    states = ASSETS / "blockstates"

    def arms():
        return [{"when": {d: "true"}, "apply": {"model": ref("rail_arm_" + d)}} for d in DIRS]

    for kind, (bid, *_rest) in SWITCHES.items():
        parts = [{"apply": {"model": ref(kind + "_core")}}]
        for d in DIRS:
            parts.append({"when": {"output": d, "powered": "false"}, "apply": {"model": ref("%s_output_%s" % (kind, d))}})
            parts.append({"when": {"output": d, "powered": "true"}, "apply": {"model": ref("%s_forced_%s" % (kind, d))}})
        write_json(states / (bid + ".json"), {"multipart": parts + arms()})
    for kind, bid in CONTROL_IDS.items():
        write_json(states / (bid + ".json"), {"multipart": [
            {"when": {"lit": "false"}, "apply": {"model": ref("control_%s_off" % kind)}},
            {"when": {"lit": "true"}, "apply": {"model": ref("control_%s_on" % kind)}}] + arms()})


BLOCK_IDS = {"overflow_switch": "overflow_item", "ratio_switch": "ratio_item", "merge_gate": "control_merge_item",
             "cargo_detector": "control_cargo_item", "line_monitor": "control_monitor_item"}


def items_and_loot():
    for bid, item_model in BLOCK_IDS.items():
        write_json(ASSETS / "models/item" / (bid + ".json"), {"parent": ref(item_model)})
        loot(bid)


def shapeless(result, *ingredients):
    return {"type": "minecraft:crafting_shapeless", "category": "misc", "ingredients": [item(i) for i in ingredients],
            "result": {"count": 1, "id": lg(result)}}


# All Frontier (no Bronze, Steel or Thermal Mechanism): built from the Rail Switch, Signal Block or Trolley Detector.
RECIPES = {
    "overflow_switch": shapeless("overflow_switch", lg("rail_switch"), "minecraft:hopper", MECH),
    "ratio_switch": shapeless("ratio_switch", lg("rail_switch"), "minecraft:repeater", MECH),
    "merge_gate": shapeless("merge_gate", lg("signal_block"), lg("rail_switch"), MECH),
    "cargo_detector": shapeless("cargo_detector", lg("trolley_detector"), "create:filter", "create:iron_sheet"),
    "line_monitor": shapeless("line_monitor", lg("trolley_detector"), "minecraft:comparator", "minecraft:clock"),
}


def main():
    textures()
    models()
    blockstates()
    items_and_loot()
    for name, recipe in RECIPES.items():
        write_json(DATA / "recipe/crafting/trolley" / ("%s.json" % name), recipe)
    advancement("trolley_junctions", "overflow_switch", ["overflow_switch", "ratio_switch", "merge_gate"])
    advancement("trolley_monitoring", "line_monitor", ["cargo_detector", "line_monitor"])
    print("Wrote the Trolley Expansion chat 5 assets and data.")


if __name__ == "__main__":
    main()

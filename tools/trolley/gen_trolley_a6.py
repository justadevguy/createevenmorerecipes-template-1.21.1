#!/usr/bin/env python3
"""Trolley Automation chat 6 (supply chains): textures, models, blockstates, loot tables, recipes and the `trolley_supply`
advancement of the Gauge Station, Batch Station, Cross-dock, Overflow Warehouse, Shortage Alarm and Return Stamp (never
hand-edit them; guide/systems/trolley.md "Trolley Automation chat 6").

Usage (from the repo root, needs Pillow):

    python3 tools/trolley/gen_trolley_a6.py

Reuses the helpers of `gen_trolley_chat1.py`, `gen_trolley_x1.py`, `gen_trolley_a2.py` and `gen_trolley_a5.py`.
Deterministic: a rerun leaves `git status` clean. Lang keys are not written here (tools/lang_add.py).
"""

import sys
from pathlib import Path

HERE = Path(__file__).resolve().parent
sys.path.insert(0, str(HERE))
from gen_trolley_chat1 import (  # noqa: E402
    ASSETS, B, DATA, DIRS, I, MECH, RAIL_TEX, TEX_BLOCK, TEX_ITEM, arm, arrow, bm, box, lg, loot, model, panel, ref,
    save, write_json)
from gen_trolley_x1 import advancement, icon  # noqa: E402
from gen_trolley_a2 import shapeless  # noqa: E402
from gen_trolley_a5 import CORE, station_models  # noqa: E402

STAMP = [
    "                ",
    "                ",
    "      kkkk      ",
    "      kwwk      ",
    "      kwwk      ",
    "       kk       ",
    "      kwwk      ",
    "   kkkkkkkkkk   ",
    "   kwwwwwwwwk   ",
    "   kkkkkkkkkk   ",
    "   kggggggggk   ",
    "   kggggggggk   ",
    "    k  gg  k    ",
    "                ",
    "                ",
    "                ",
]
STAMP_PALETTE = {"k": (66, 44, 26), "w": (168, 118, 66), "g": (86, 156, 90)}

STATIONS = {  # block id: (model name, hub colours, flange colours, arrow up, seed)
    "gauge_station": ("gauge_station", (36, 108, 116), (100, 190, 196), True, 800),
    "batch_station": ("batch_station", (58, 96, 150), (130, 176, 228), False, 804),
    "overflow_warehouse": ("warehouse", (80, 84, 92), (150, 156, 168), True, 808),
}


def textures():
    save(icon(STAMP, STAMP_PALETTE), TEX_ITEM / "return_stamp.png")
    for name, dark, light, up, seed in STATIONS.values():
        save(panel(dark, light, seed, border=(30, 30, 36), rivets=True), TEX_BLOCK / (name + "_hub.png"))
        save(arrow(panel(dark, light, seed + 1, border=(150, 84, 36)), (20, 24, 30), up=up), TEX_BLOCK / (name + "_flange.png"))
    save(panel((120, 46, 110), (206, 110, 190), 812, border=(62, 20, 58), rivets=True, stripes=3), TEX_BLOCK / "cross_dock.png")
    save(panel((120, 40, 36), (190, 80, 70), 813, border=(64, 18, 16), rivets=True), TEX_BLOCK / "alarm.png")
    save(panel((196, 36, 24), (255, 148, 80), 814, border=(120, 24, 12), rivets=True), TEX_BLOCK / "alarm_lit.png")


def rail_part(name, parts, tex):
    bm(name, model(parts, tex, "#hub"))
    bm(name + "_item", model(parts + arm("east") + arm("west"), tex, "#hub"))


def models():
    write_json(ASSETS / "models/item/return_stamp.json", {"parent": "minecraft:item/generated", "textures": {"layer0": I + "return_stamp"}})
    for name, *_ in STATIONS.values():
        station_models(name, name + "_hub", name + "_flange")
    rail_part("cross_dock", [box((2, 2, 2), (14, 14, 14), "#hub"), box((5, 14, 5), (11, 16, 11), "#beam")],
              dict(RAIL_TEX, hub=B + "cross_dock"))
    for name, texture in (("shortage_alarm", "alarm"), ("shortage_alarm_lit", "alarm_lit")):
        rail_part(name, [box(*CORE, "#hub"), box((5, 13, 5), (11, 16, 11), "#hub")], dict(RAIL_TEX, hub=B + texture))


def block_files():
    arms = [{"when": {d: "true"}, "apply": {"model": ref("rail_arm_" + d)}} for d in DIRS]
    states = ASSETS / "blockstates"
    for bid, (name, *_) in STATIONS.items():
        write_json(states / (bid + ".json"), {"multipart": [
            {"when": {"facing": d}, "apply": {"model": ref("%s_%s" % (name, d))}} for d in DIRS] + arms})
    write_json(states / "cross_dock.json", {"multipart": [{"apply": {"model": ref("cross_dock")}}] + arms})
    write_json(states / "shortage_alarm.json", {"multipart": [
        {"when": {"lit": "false"}, "apply": {"model": ref("shortage_alarm")}},
        {"when": {"lit": "true"}, "apply": {"model": ref("shortage_alarm_lit")}}] + arms})
    items = {bid: name + "_item" for bid, (name, *_) in STATIONS.items()}
    items.update(cross_dock="cross_dock_item", shortage_alarm="shortage_alarm_item")
    for bid, item_model in items.items():
        write_json(ASSETS / "models/item" / (bid + ".json"), {"parent": ref(item_model)})
        loot(bid)


# Pre-Bronze (Frontier).
RECIPES = {
    "gauge_station": shapeless("gauge_station", lg("loading_station"), "create:factory_gauge", "minecraft:observer"),
    "batch_station": shapeless("batch_station", lg("loading_station"), "minecraft:comparator", "create:iron_sheet", MECH),
    "cross_dock": shapeless("cross_dock", lg("rail_switch"), lg("loading_station"), "create:package_filter"),
    "overflow_warehouse": shapeless("overflow_warehouse", lg("loading_station"), "minecraft:barrel", "create:andesite_casing"),
    "shortage_alarm": shapeless("shortage_alarm", lg("overhead_rail"), "create:stock_link", "minecraft:note_block"),
    "return_stamp": shapeless("return_stamp", "create:iron_sheet", "create:andesite_alloy", "minecraft:green_dye",
                              "minecraft:stick"),
}


def main():
    textures()
    models()
    block_files()
    for name, recipe in RECIPES.items():
        write_json(DATA / "recipe/crafting/trolley" / ("%s.json" % name), recipe)
    advancement("trolley_supply", "gauge_station", list(RECIPES))
    print("Wrote the Trolley Automation chat 6 assets and data.")


if __name__ == "__main__":
    main()

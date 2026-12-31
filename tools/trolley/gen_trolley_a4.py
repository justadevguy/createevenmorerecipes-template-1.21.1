#!/usr/bin/env python3
"""Trolley Automation chat 4 (smart dispatch): textures, models, blockstates, loot tables, recipes and the `trolley_dispatch`
advancement of the Dispatch Controller, Demand Station, Parking Yard, Dispatch Monitor and Priority Tag (never hand-edit
them; guide/systems/trolley.md "Trolley Automation chat 4").

Usage (from the repo root, needs Pillow):

    python3 tools/trolley/gen_trolley_a4.py

Reuses the helpers of `gen_trolley_chat1.py`, `gen_trolley_chat2.py` (lamp), `gen_trolley_x1.py` (icons, advancement) and
`gen_trolley_a2.py` (shapeless). Deterministic: a rerun leaves `git status` clean. Lang keys are not written here
(tools/lang_add.py).
"""

import sys
from pathlib import Path

HERE = Path(__file__).resolve().parent
sys.path.insert(0, str(HERE))
from gen_trolley_chat1 import (  # noqa: E402
    ASSETS, B, DATA, DIRS, I, MECH, RAIL_TEX, TEX_BLOCK, TEX_ITEM, arm, arrow, bm, box, lg, loot, model, panel, part, ref,
    save, write_json)
from gen_trolley_x1 import advancement, icon  # noqa: E402
from gen_trolley_a2 import shapeless  # noqa: E402

TAG = [
    "                ",
    "                ",
    "   kkkkkkkkk    ",
    "  kyyyyyyyyyk   ",
    "  kyhyyyyyyyyk  ",
    "  kyyyyyrryyyyk ",
    "  kyyyyyrryyyyk ",
    "  kyyyyyrryyyyk ",
    "  kyyyyyyyyyyyk ",
    "  kyyyyyrryyyk  ",
    "  kyyyyyyyyyk   ",
    "   kkkkkkkkk    ",
    "                ",
    "                ",
    "                ",
    "                ",
]
TAG_PALETTE = {"k": (70, 48, 10), "y": (232, 184, 60), "h": (90, 70, 30), "r": (176, 40, 32)}


def textures():
    save(icon(TAG, TAG_PALETTE), TEX_ITEM / "priority_tag.png")
    save(panel((76, 52, 110), (158, 120, 196), 600, border=(38, 26, 58), rivets=True), TEX_BLOCK / "dispatch_hub.png")
    mast = panel((60, 60, 70), (130, 130, 146), 601, border=(30, 30, 36), stripes=3)
    for x in range(5, 11):
        mast.putpixel((x, 2), (255, 160, 40, 255))
        mast.putpixel((x, 3), (200, 90, 20, 255))
    save(mast, TEX_BLOCK / "dispatch_mast.png")
    save(panel((150, 84, 36), (228, 148, 80), 602, border=(78, 42, 16), rivets=True), TEX_BLOCK / "demand_hub.png")
    save(arrow(panel((44, 110, 56), (110, 190, 120), 603, border=(150, 84, 36)), (14, 40, 18), up=False), TEX_BLOCK / "demand_load.png")
    save(arrow(panel((130, 84, 36), (214, 160, 90), 604, border=(150, 84, 36)), (60, 34, 10), up=True), TEX_BLOCK / "demand_unload.png")
    yard = panel((30, 100, 108), (100, 180, 190), 605, border=(14, 52, 58), rivets=True, stripes=5)
    for x in range(4, 12):
        for y in (5, 10):
            yard.putpixel((x, y), (240, 236, 228, 255))
    save(yard, TEX_BLOCK / "parking_body.png")
    monitor = panel((52, 40, 72), (112, 90, 146), 606, border=(28, 20, 40))
    for x, h in ((4, 3), (6, 6), (8, 4), (10, 8)):
        for y in range(13 - h, 13):
            monitor.putpixel((x, y), (100, 230, 130, 255))
            monitor.putpixel((x + 1, y), (70, 180, 100, 255))
    save(monitor, TEX_BLOCK / "dispatch_monitor.png")


CORE = ((3, 3, 3), (13, 13, 13))


def models():
    write_json(ASSETS / "models/item/priority_tag.json", {"parent": "minecraft:item/generated", "textures": {"layer0": I + "priority_tag"}})
    tex = dict(RAIL_TEX, hub=B + "dispatch_hub", mast=B + "dispatch_mast")
    parts = [box(*CORE, "#hub"), box((7, 13, 7), (9, 16, 9), "#mast"), box((5, 14, 7), (7, 15, 9), "#mast"),
             box((9, 14, 7), (11, 15, 9), "#mast")]
    bm("dispatch", model(parts, tex, "#hub"))
    bm("dispatch_item", model(parts + arm("east") + arm("west"), tex, "#hub"))
    for mode in ("load", "unload"):
        ltex = dict(RAIL_TEX, hub=B + "demand_hub", flange_mode=B + "demand_" + mode)
        for d in DIRS:
            bm("demand_%s_%s" % (mode, d), model([box(*CORE, "#hub"), part(d, (4, 4, 2), (12, 12, 3), "#beam"),
                                                  part(d, (2, 2, 0), (14, 14, 2), "#flange_mode")], ltex, "#flange_mode"))
    ltex = dict(RAIL_TEX, hub=B + "demand_hub", flange_mode=B + "demand_load")
    bm("demand_item", model([box(*CORE, "#hub"), part("down", (4, 4, 2), (12, 12, 3), "#beam"),
                             part("down", (2, 2, 0), (14, 14, 2), "#flange_mode")] + arm("east") + arm("west"), ltex, "#flange_mode"))
    ytex = dict(RAIL_TEX, body=B + "parking_body")
    bm("parking", model([box((1, 1, 1), (15, 15, 15), "#body")], ytex, "#body"))
    bm("parking_item", model([box((1, 1, 1), (15, 15, 15), "#body")] + arm("east") + arm("west"), ytex, "#body"))
    mtex = dict(RAIL_TEX, hub=B + "dispatch_monitor")
    bm("dispatch_monitor", model([box(*CORE, "#hub")], mtex, "#hub"))
    bm("dispatch_monitor_item", model([box(*CORE, "#hub")] + arm("east") + arm("west"), mtex, "#hub"))


def block_files():
    arms = [{"when": {d: "true"}, "apply": {"model": ref("rail_arm_" + d)}} for d in DIRS]
    states = ASSETS / "blockstates"
    write_json(states / "dispatch_controller.json", {"multipart": [{"apply": {"model": ref("dispatch")}}] + arms})
    write_json(states / "demand_station.json", {"multipart": [
        {"when": {"facing": d, "mode": mode}, "apply": {"model": ref("demand_%s_%s" % (mode, d))}}
        for mode in ("load", "unload") for d in DIRS] + arms})
    write_json(states / "parking_yard.json", {"multipart": [{"apply": {"model": ref("parking")}}] + arms})
    write_json(states / "dispatch_monitor.json", {"multipart": [{"apply": {"model": ref("dispatch_monitor")}}] + arms})
    for bid, item_model in (("dispatch_controller", "dispatch_item"), ("demand_station", "demand_item"),
                            ("parking_yard", "parking_item"), ("dispatch_monitor", "dispatch_monitor_item")):
        write_json(ASSETS / "models/item" / (bid + ".json"), {"parent": ref(item_model)})
        loot(bid)


# Pre-Bronze (Frontier): dispatch logic is Brass (Precision Mechanism); the yard is Andesite.
RECIPES = {
    "dispatch_controller": shapeless("dispatch_controller", lg("trolley_detector"), "create:precision_mechanism",
                                     "create:andesite_casing", "minecraft:redstone_torch"),
    "demand_station": shapeless("demand_station", lg("loading_station"), "minecraft:comparator", "minecraft:redstone",
                                "create:iron_sheet"),
    "parking_yard": shapeless("parking_yard", lg("trolley_depot"), lg("trolley_depot"), "create:iron_sheet",
                              "create:iron_sheet", MECH),
    "dispatch_monitor": shapeless("dispatch_monitor", lg("line_monitor"), "create:precision_mechanism"),
    "priority_tag": shapeless("priority_tag", "minecraft:paper", "create:iron_sheet", "minecraft:red_dye", count=2),
}


def main():
    textures()
    models()
    block_files()
    for name, recipe in RECIPES.items():
        write_json(DATA / "recipe/crafting/trolley" / ("%s.json" % name), recipe)
    advancement("trolley_dispatch", "dispatch_controller", list(RECIPES))
    print("Wrote the Trolley Automation chat 4 assets and data.")


if __name__ == "__main__":
    main()

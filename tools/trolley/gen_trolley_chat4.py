#!/usr/bin/env python3
"""Overhead Trolleys chat 4 (decor): textures, models, blockstates, item models, loot tables, recipes and the
`trolley_decor` advancement of the Gantry Support, Platform Canopy, Station Sign and Hanging Lantern (never hand-edit
them; guide/systems/trolley.md).

Usage (from the repo root, needs Pillow):

    python3 tools/trolley/gen_trolley_chat4.py

Reuses the chat 1 helpers (`gen_trolley_chat1.py`). Writes `textures/block/trolley/decor_*.png`,
`models/block/trolley/`, `models/item/<id>.json`, `blockstates/<id>.json`, `loot_table/blocks/<id>.json`,
`recipe/crafting/trolley/<id>.json` and `advancement/kinetic/trolley_decor.json`. Deterministic: a rerun leaves
`git status` clean. Lang keys are not written here (tools/lang_add.py once, then hand-edited).
"""

import sys
from pathlib import Path

HERE = Path(__file__).resolve().parent
sys.path.insert(0, str(HERE))
from gen_trolley_chat1 import (  # noqa: E402
    ASSETS, B, DATA, DIRS, TEX_BLOCK, bm, box, item, lg, loot, model, panel, part, ref, save, write_json)

# Recipes that share a grid get their signature item back when this script exits (tools/recipe_variants.py).
sys.path.insert(0, str(Path(__file__).resolve().parents[1]))
import recipe_variants  # noqa: E402,F401

HORIZONTAL = ["north", "east", "south", "west"]


def textures():
    save(panel((52, 58, 66), (128, 138, 152), 90, border=(28, 32, 38), rivets=True, stripes=4), TEX_BLOCK / "decor_frame.png")
    save(panel((62, 94, 120), (132, 170, 196), 91, border=(30, 48, 64), stripes=2), TEX_BLOCK / "decor_roof.png")
    sign = panel((30, 70, 130), (60, 120, 196), 92, border=(210, 214, 220), rivets=True)
    for x in range(3, 13):  # a white destination bar with a dark arrow-like notch
        sign.putpixel((x, 7), (236, 238, 242, 255))
        sign.putpixel((x, 8), (236, 238, 242, 255))
    for k in range(3):
        sign.putpixel((10 + k, 6 - k + 1), (236, 238, 242, 255))
        sign.putpixel((10 + k, 9 + k - 1), (236, 238, 242, 255))
    save(sign, TEX_BLOCK / "decor_sign.png")
    save(panel((40, 44, 50), (96, 102, 112), 93, border=(24, 26, 30)), TEX_BLOCK / "decor_sign_edge.png")
    save(panel((255, 196, 80), (255, 244, 170), 94, border=(214, 140, 30), rivets=False), TEX_BLOCK / "decor_glow.png")
    save(panel((34, 36, 40), (82, 86, 94), 95, border=(18, 20, 22), stripes=3), TEX_BLOCK / "decor_chain.png")


def models():
    frame = {"frame": B + "decor_frame"}
    posts = [box((0, 0, 0), (3, 13, 3), "#frame"), box((13, 0, 0), (16, 13, 3), "#frame"),
             box((0, 0, 13), (3, 13, 16), "#frame"), box((13, 0, 13), (16, 13, 16), "#frame"),
             box((0, 13, 0), (16, 16, 16), "#frame")]
    bm("gantry_support", model(posts, frame, "#frame"))
    bm("platform_canopy", model([box((0, 12, 0), (16, 16, 16), "#roof"), box((0, 11, 0), (16, 12, 2), "#frame"),
                                 box((0, 11, 14), (16, 12, 16), "#frame")], dict(frame, roof=B + "decor_roof"), "#roof"))
    stex = {"face": B + "decor_sign", "edge": B + "decor_sign_edge"}
    for d in HORIZONTAL:
        faces = {f: "#edge" for f in DIRS}
        faces["north"] = "#face"
        bm("station_sign_" + d, model([part(d, (0, 4, 14), (16, 12, 16), faces)], stex, "#edge"))
    ltex = {"glow": B + "decor_glow", "frame": B + "decor_frame", "chain": B + "decor_chain"}
    bm("hanging_lantern", model([box((4, 3, 4), (12, 11, 12), "#glow"), box((3, 11, 3), (13, 12, 13), "#frame"),
                                 box((3, 2, 3), (13, 3, 13), "#frame"), box((7, 12, 7), (9, 16, 9), "#chain")], ltex, "#glow"))


def blockstates():
    states = ASSETS / "blockstates"
    for bid in ("gantry_support", "platform_canopy", "hanging_lantern"):
        write_json(states / (bid + ".json"), {"variants": {"": {"model": ref(bid)}}})
    write_json(states / "station_sign.json", {"variants": {"facing=" + d: {"model": ref("station_sign_" + d)} for d in HORIZONTAL}})


def items_and_loot():
    for bid, m in (("gantry_support", "gantry_support"), ("platform_canopy", "platform_canopy"),
                   ("station_sign", "station_sign_north"), ("hanging_lantern", "hanging_lantern")):
        write_json(ASSETS / "models/item" / (bid + ".json"), {"parent": ref(m)})
        loot(bid)


SHEET = item("create:iron_sheet")
ALLOY = item("create:andesite_alloy")
RECIPES = {
    "gantry_support": {"type": "minecraft:crafting_shaped", "category": "misc", "pattern": ["SAS", " A ", "SAS"],
                       "key": {"S": SHEET, "A": ALLOY}, "result": {"count": 2, "id": lg("gantry_support")}},
    "platform_canopy": {"type": "minecraft:crafting_shaped", "category": "misc", "pattern": ["SSS", "AAA"],
                        "key": {"S": SHEET, "A": ALLOY}, "result": {"count": 3, "id": lg("platform_canopy")}},
    "station_sign": {"type": "minecraft:crafting_shapeless", "category": "misc",
                     "ingredients": [SHEET, SHEET, item("minecraft:blue_dye")], "result": {"count": 2, "id": lg("station_sign")}},
    "hanging_lantern": {"type": "minecraft:crafting_shapeless", "category": "misc",
                        "ingredients": [SHEET, item("minecraft:lantern"), item("minecraft:chain")],
                        "result": {"count": 1, "id": lg("hanging_lantern")}},
}


def advancement():
    items = list(RECIPES)
    write_json(DATA / "advancement/kinetic/trolley_decor.json", {
        "display": {
            "icon": {"id": lg("hanging_lantern")},
            "title": {"translate": "advancements.createevenmorerecipes.kinetic.trolley_decor.title"},
            "description": {"translate": "advancements.createevenmorerecipes.kinetic.trolley_decor.description"},
            "frame": "task", "show_toast": True, "announce_to_chat": True, "hidden": False,
        },
        "parent": lg("kinetic/overhead_line"),
        "criteria": {i: {"trigger": "minecraft:inventory_changed", "conditions": {"items": [{"items": lg(i)}]}} for i in items},
        "requirements": [items],
    })


def main():
    textures()
    models()
    blockstates()
    items_and_loot()
    for name, recipe in RECIPES.items():
        write_json(DATA / "recipe/crafting/trolley" / ("%s.json" % name), recipe)
    advancement()
    print("Wrote the Overhead Trolleys chat 4 assets and data.")


if __name__ == "__main__":
    main()

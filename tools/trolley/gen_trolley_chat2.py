#!/usr/bin/env python3
"""Overhead Trolleys chat 2 (logistics): textures, models, blockstates, item models, loot tables, recipes and the
`rail_control` advancement of the Addressed Station, Package Stop, Trolley Buffer, Signal Block, Rail Booster, Rail Brake
and Trolley Detector (never hand-edit them; guide/systems/trolley.md).

Usage (from the repo root, needs Pillow):

    python3 tools/trolley/gen_trolley_chat2.py

Reuses the chat 1 helpers (`gen_trolley_chat1.py`). Writes `textures/block/trolley/*.png`, `models/block/trolley/`,
`blockstates/<id>.json`, `models/item/<id>.json`, `loot_table/blocks/<id>.json`, `recipe/crafting/trolley/<id>.json`
and `advancement/kinetic/rail_control.json`. Deterministic: a rerun leaves `git status` clean. Lang keys are not written
here (tools/lang_add.py once, then hand-edited).
"""

import sys
from pathlib import Path

HERE = Path(__file__).resolve().parent
sys.path.insert(0, str(HERE))
from gen_trolley_chat1 import (  # noqa: E402
    ASSETS, B, DATA, DIRS, IRON, MECH, RAIL_TEX, TEX_BLOCK, arm, arrow, bm, box, item, lg, loot, model, panel, part, ref, save,
    write_json)

CONTROLS = {  # kind: (block id, off colours, lit colours, lamp off, lamp on)
    "signal": ("signal_block", ((58, 66, 60), (140, 156, 144)), ((92, 40, 36), (176, 100, 90)), (60, 200, 80), (240, 50, 40)),
    "booster": ("rail_booster", ((50, 70, 84), (120, 160, 190)), ((40, 90, 110), (110, 210, 230)), (70, 110, 130), (120, 240, 255)),
    "brake": ("rail_brake", ((84, 66, 40), (180, 150, 100)), ((110, 60, 30), (230, 140, 70)), (130, 90, 40), (255, 150, 40)),
    "detector": ("trolley_detector", ((62, 58, 84), (150, 144, 190)), ((70, 66, 110), (190, 184, 250)), (90, 86, 140), (250, 250, 120)),
}


def lamp(colours, colour, seed, glyph):
    """A hub tile with a 6x6 lamp in the middle; {@code glyph} draws a mark in it (0 none, 1 chevron, 2 bars, 3 ring)."""
    img = panel(*colours, seed, border=(30, 32, 38), rivets=True)
    px = img.load()
    for y in range(5, 11):
        for x in range(5, 11):
            px[x, y] = colour + (255,)
    dark = tuple(int(c * 0.45) for c in colour) + (255,)
    for i in range(5, 11):
        for x, y in ((i, 5), (i, 10), (5, i), (10, i)):
            px[x, y] = dark
    if glyph == 1:
        for k in range(3):
            px[6 + k, 6 + k] = dark
            px[6 + k, 9 - k] = dark
    elif glyph == 2:
        for y in (7, 8):
            for x in range(6, 10):
                px[x, y] = dark
    elif glyph == 3:
        for x, y in ((7, 7), (8, 7), (7, 8), (8, 8)):
            px[x, y] = dark
    return img


def textures():
    for n, (kind, (bid, off, lit, lamp_off, lamp_on)) in enumerate(CONTROLS.items()):
        glyph = {"signal": 0, "booster": 1, "brake": 2, "detector": 3}[kind]
        save(lamp(off, lamp_off, 20 + n, glyph), TEX_BLOCK / ("%s_off.png" % kind))
        save(lamp(lit, lamp_on, 30 + n, glyph), TEX_BLOCK / ("%s_on.png" % kind))
    save(panel((96, 44, 36), (200, 120, 100), 40, border=(52, 20, 16), rivets=True, stripes=4), TEX_BLOCK / "buffer_manual.png")
    auto = panel((96, 44, 36), (200, 120, 100), 41, border=(52, 20, 16), rivets=True, stripes=4)
    for x in range(4, 12):
        auto.putpixel((x, 7), (70, 220, 90, 255))
        auto.putpixel((x, 8), (40, 150, 60, 255))
    save(auto, TEX_BLOCK / "buffer_auto.png")
    save(panel((58, 80, 112), (130, 164, 206), 42, border=(26, 38, 60), rivets=True), TEX_BLOCK / "addressed_hub.png")
    save(panel((84, 100, 60), (170, 190, 130), 43, border=(40, 50, 28), rivets=True), TEX_BLOCK / "package_hub.png")
    for kind, hub_seed in (("addressed", 44), ("package", 46)):
        base = ((58, 80, 112), (130, 164, 206)) if kind == "addressed" else ((84, 100, 60), (170, 190, 130))
        save(arrow(panel(*base, hub_seed, border=(26, 34, 40)), (14, 40, 18), up=False), TEX_BLOCK / ("%s_load.png" % kind))
        save(arrow(panel(*base, hub_seed + 1, border=(26, 34, 40)), (60, 34, 10), up=True), TEX_BLOCK / ("%s_unload.png" % kind))


def models():
    for kind, (bid, *_rest) in CONTROLS.items():
        for state in ("off", "on"):
            ctex = dict(RAIL_TEX, hub=B + "%s_%s" % (kind, state))
            bm("control_%s_%s" % (kind, state), model([box((3, 3, 3), (13, 13, 13), "#hub")], ctex, "#hub"))
        ctex = dict(RAIL_TEX, hub=B + "%s_off" % kind)
        bm("control_%s_item" % kind, model([box((3, 3, 3), (13, 13, 13), "#hub")] + arm("east") + arm("west"), ctex, "#hub"))
    for name in ("manual", "auto"):
        btex = dict(RAIL_TEX, body=B + "buffer_" + name)
        bm("buffer_" + name, model([box((3, 3, 3), (13, 13, 13), "#body"), box((2, 5, 5), (3, 11, 11), "#body"),
                                    box((13, 5, 5), (14, 11, 11), "#body")], btex, "#body"))
    btex = dict(RAIL_TEX, body=B + "buffer_manual")
    bm("buffer_item", model([box((3, 3, 3), (13, 13, 13), "#body")] + arm("east") + arm("west"), btex, "#body"))
    for kind in ("addressed", "package"):
        for mode in ("load", "unload"):
            ltex = dict(RAIL_TEX, hub=B + kind + "_hub", flange_mode=B + "%s_%s" % (kind, mode))
            for d in DIRS:
                elements = [box((3, 3, 3), (13, 13, 13), "#hub"), part(d, (4, 4, 2), (12, 12, 3), "#beam"),
                            part(d, (2, 2, 0), (14, 14, 2), "#flange_mode")]
                bm("%s_%s_%s" % (kind, mode, d), model(elements, ltex, "#flange_mode"))
        ltex = dict(RAIL_TEX, hub=B + kind + "_hub", flange_mode=B + kind + "_load")
        bm("%s_item" % kind, model([box((3, 3, 3), (13, 13, 13), "#hub"), part("down", (4, 4, 2), (12, 12, 3), "#beam"),
                                    part("down", (2, 2, 0), (14, 14, 2), "#flange_mode")] + arm("up") + arm("east"),
                                   ltex, "#flange_mode"))


def blockstates():
    states = ASSETS / "blockstates"

    def arms():
        return [{"when": {d: "true"}, "apply": {"model": ref("rail_arm_" + d)}} for d in DIRS]

    for kind, (bid, *_rest) in CONTROLS.items():
        write_json(states / (bid + ".json"), {"multipart": [
            {"when": {"lit": "false"}, "apply": {"model": ref("control_%s_off" % kind)}},
            {"when": {"lit": "true"}, "apply": {"model": ref("control_%s_on" % kind)}}] + arms()})
    write_json(states / "trolley_buffer.json", {"multipart": [
        {"when": {"auto": "false"}, "apply": {"model": ref("buffer_manual")}},
        {"when": {"auto": "true"}, "apply": {"model": ref("buffer_auto")}}] + arms()})
    for kind, bid in (("addressed", "addressed_station"), ("package", "package_stop")):
        station = []
        for mode in ("load", "unload"):
            for d in DIRS:
                station.append({"when": {"facing": d, "mode": mode}, "apply": {"model": ref("%s_%s_%s" % (kind, mode, d))}})
        write_json(states / (bid + ".json"), {"multipart": station + arms()})


BLOCK_IDS = {"addressed_station": "addressed_item", "package_stop": "package_item", "trolley_buffer": "buffer_item",
             "signal_block": "control_signal_item", "rail_booster": "control_booster_item",
             "rail_brake": "control_brake_item", "trolley_detector": "control_detector_item"}


def items_and_loot():
    for bid, item_model in BLOCK_IDS.items():
        write_json(ASSETS / "models/item" / (bid + ".json"), {"parent": ref(item_model)})
        loot(bid)


RAIL = item(lg("overhead_rail"))
RECIPES = {
    # Frontier tier: no Bronze, Steel or Thermal Mechanism; the stations build on the Loading Station (Brass).
    "addressed_station": {"type": "minecraft:crafting_shapeless", "category": "misc",
                          "ingredients": [item(lg("loading_station")), item("create:package_filter")],
                          "result": {"count": 1, "id": lg("addressed_station")}},
    "package_stop": {"type": "minecraft:crafting_shapeless", "category": "misc",
                     "ingredients": [item(lg("loading_station")), item("create:package_filter"), item("create:cardboard_block")],
                     "result": {"count": 1, "id": lg("package_stop")}},
    "trolley_buffer": {"type": "minecraft:crafting_shapeless", "category": "misc",
                    "ingredients": [RAIL, item("create:andesite_casing"), item("create:iron_sheet"), item("create:andesite_alloy")],
                    "result": {"count": 1, "id": lg("trolley_buffer")}},
    "signal_block": {"type": "minecraft:crafting_shapeless", "category": "misc",
                     "ingredients": [RAIL, item("minecraft:redstone_torch"), item(MECH)],
                     "result": {"count": 1, "id": lg("signal_block")}},
    "rail_booster": {"type": "minecraft:crafting_shapeless", "category": "misc",
                     "ingredients": [RAIL, item("create:cogwheel"), item("minecraft:redstone"), item("create:andesite_alloy")],
                     "result": {"count": 1, "id": lg("rail_booster")}},
    "rail_brake": {"type": "minecraft:crafting_shapeless", "category": "misc",
                   "ingredients": [RAIL, item("create:iron_sheet"), item("create:iron_sheet"), item("minecraft:iron_bars")],
                   "result": {"count": 1, "id": lg("rail_brake")}},
    "trolley_detector": {"type": "minecraft:crafting_shapeless", "category": "misc",
                         "ingredients": [RAIL, item("minecraft:comparator"), item("create:andesite_alloy")],
                         "result": {"count": 1, "id": lg("trolley_detector")}},
}


def advancement():
    items = list(BLOCK_IDS)
    write_json(DATA / "advancement/kinetic/rail_control.json", {
        "display": {
            "icon": {"id": lg("signal_block")},
            "title": {"translate": "advancements.%s.kinetic.rail_control.title" % "createevenmorerecipes"},
            "description": {"translate": "advancements.%s.kinetic.rail_control.description" % "createevenmorerecipes"},
            "frame": "task", "show_toast": True, "announce_to_chat": True, "hidden": False,
        },
        "parent": lg("kinetic/overhead_line"),
        "criteria": {i: {"trigger": "minecraft:inventory_changed",
                         "conditions": {"items": [{"items": lg(i)}]}} for i in items},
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
    print("Wrote the Overhead Trolleys chat 2 assets and data.")


if __name__ == "__main__":
    main()

#!/usr/bin/env python3
"""Trolley Expansion chat 2 (Route Cards): textures, models, blockstates, item models, loot tables, recipes and the
`trolley_routes` / `trolley_timetable` advancements of the Route Card, Waypoint Post, Timetable Depot and Rail Call Button
(never hand-edit them; guide/systems/trolley.md "Trolley Expansion chat 2").

Usage (from the repo root, needs Pillow):

    python3 tools/trolley/gen_trolley_x2.py

Reuses the chat 1 helpers (`gen_trolley_chat1.py`) and the chat 1 expansion helpers (`gen_trolley_x1.py`). Writes
`textures/block/trolley/{waypoint_post,timetable_*,call_button_*}.png`, `textures/item/trolley/route_card.png`,
`models/block/trolley/`, `blockstates/<id>.json`, `models/item/<id>.json`, `loot_table/blocks/<id>.json`,
`recipe/crafting/trolley/<id>.json` and `advancement/kinetic/{trolley_routes,trolley_timetable}.json`. Deterministic: a
rerun leaves `git status` clean. Lang keys are not written here (tools/lang_add.py once, then hand-edited).
"""

import sys
from pathlib import Path

HERE = Path(__file__).resolve().parent
sys.path.insert(0, str(HERE))
from gen_trolley_chat1 import (  # noqa: E402
    ASSETS, B, DATA, DIRS, MECH, RAIL_TEX, TEX_BLOCK, TEX_ITEM, arm, bm, box, item, lg, loot, model, panel, ref, save,
    write_json)
from gen_trolley_x1 import advancement, icon  # noqa: E402

# Recipes that share a grid get their signature item back when this script exits (tools/recipe_variants.py).
sys.path.insert(0, str(Path(__file__).resolve().parents[1]))
import recipe_variants  # noqa: E402,F401

CARD_PALETTE = {"o": (60, 44, 30), "W": (236, 228, 200), "b": (70, 120, 196), "r": (206, 60, 50), "d": (120, 104, 84)}


def card_rows():
    inner = [
        "bbbbbbbbbbbb", "bbbbbbbbbbbb", "WWWWWWWWWWWW", "WrrWWWWWWWWW", "WrrWWWWWWWWW", "WWdWWWWWWWWW", "WWWddddWWWWW",
        "WWWWWWWdWWWW", "WWWWWWWdrrWW", "WWWWWWWWrrWW", "WWWWWWWWWWWW", "WWWWWWWWWWWW"]
    rows = ["                ", " oooooooooooooo "]
    rows += [" o%so " % r for r in inner]
    rows += [" oooooooooooooo ", "                "]
    assert len(rows) == 16 and all(len(r) == 16 for r in rows), [len(r) for r in rows]
    return rows


def textures():
    save(icon(card_rows(), CARD_PALETTE), TEX_ITEM / "route_card.png")
    post = panel((150, 40, 40), (232, 120, 104), 120, border=(70, 20, 20), rivets=True)
    for x, y in ((7, 5), (8, 5), (6, 6), (7, 6), (8, 6), (9, 6), (5, 7), (6, 7), (7, 7), (8, 7), (9, 7), (10, 7), (6, 8), (7, 8),
                 (8, 8), (9, 8), (7, 9), (8, 9)):
        post.putpixel((x, y), (250, 244, 232, 255))
    save(post, TEX_BLOCK / "waypoint_post.png")
    for name, seed in (("manual", 121), ("auto", 122)):
        img = panel((36, 84, 92), (110, 190, 196), seed, border=(14, 40, 46), rivets=True, stripes=4)
        for x in range(4, 12):
            img.putpixel((x, 7), (70, 220, 90, 255) if name == "auto" else (200, 200, 200, 255))
            img.putpixel((x, 8), (40, 150, 60, 255) if name == "auto" else (130, 130, 130, 255))
        save(img, TEX_BLOCK / ("timetable_%s.png" % name))
    save(panel((40, 110, 120), (140, 220, 226), 123, border=(14, 44, 50)), TEX_BLOCK / "timetable_clock.png")
    save(panel((90, 94, 106), (170, 176, 190), 124, border=(40, 44, 54), rivets=True), TEX_BLOCK / "call_button_plate.png")
    for name, (dark, light) in (("off", ((196, 150, 40), (250, 214, 110))), ("on", ((120, 200, 80), (200, 250, 160)))):
        save(panel(dark, light, 125, border=(70, 50, 14)), TEX_BLOCK / ("call_button_%s.png" % name))


def models():
    ptex = dict(RAIL_TEX, hub=B + "waypoint_post")
    bm("waypoint_core", model([box((3, 3, 3), (13, 13, 13), "#hub")], ptex, "#hub"))
    bm("waypoint_item", model([box((3, 3, 3), (13, 13, 13), "#hub")] + arm("east") + arm("west"), ptex, "#hub"))
    for name in ("manual", "auto"):
        ttex = dict(RAIL_TEX, body=B + "timetable_" + name, clock=B + "timetable_clock")
        bm("timetable_" + name, model([box((2, 2, 2), (14, 12, 14), "#body"), box((4, 12, 4), (12, 14, 12), "#clock")], ttex, "#body"))
    ttex = dict(RAIL_TEX, body=B + "timetable_manual", clock=B + "timetable_clock")
    bm("timetable_item", model([box((2, 2, 2), (14, 12, 14), "#body"), box((4, 12, 4), (12, 14, 12), "#clock")]
                                + arm("east") + arm("west"), ttex, "#body"))
    # The call button points up; the blockstate turns it.
    for state, height in (("off", 3), ("on", 2)):
        ctex = {"plate": B + "call_button_plate", "cap": B + "call_button_" + state}
        bm("call_button_" + state, model([box((4, 0, 4), (12, 1, 12), "#plate"), box((5, 1, 5), (11, height, 11), "#cap")], ctex, "#plate"))


# The model points up; blockstate x / y rotations turn it to each FACING (x=90 turns up to north).
CALL_ROTATIONS = {"up": {}, "down": {"x": 180}, "north": {"x": 90}, "east": {"x": 90, "y": 90},
                  "south": {"x": 90, "y": 180}, "west": {"x": 90, "y": 270}}


def blockstates():
    states = ASSETS / "blockstates"

    def arms():
        return [{"when": {d: "true"}, "apply": {"model": ref("rail_arm_" + d)}} for d in DIRS]

    write_json(states / "waypoint_post.json", {"multipart": [{"apply": {"model": ref("waypoint_core")}}] + arms()})
    write_json(states / "timetable_depot.json", {"multipart": [
        {"when": {"auto": "false"}, "apply": {"model": ref("timetable_manual")}},
        {"when": {"auto": "true"}, "apply": {"model": ref("timetable_auto")}}] + arms()})
    variants = {}
    for facing, rot in CALL_ROTATIONS.items():
        for powered in ("false", "true"):
            variants["facing=%s,powered=%s" % (facing, powered)] = dict(
                {"model": ref("call_button_" + ("on" if powered == "true" else "off"))}, **rot)
    write_json(states / "rail_call_button.json", {"variants": variants})


BLOCK_IDS = {"waypoint_post": "waypoint_item", "timetable_depot": "timetable_item", "rail_call_button": "call_button_off"}


def items_and_loot():
    for bid, item_model in BLOCK_IDS.items():
        write_json(ASSETS / "models/item" / (bid + ".json"), {"parent": ref(item_model)})
        loot(bid)
    write_json(ASSETS / "models/item/route_card.json",
               {"parent": "minecraft:item/generated", "textures": {"layer0": "createevenmorerecipes:item/trolley/route_card"}})


# Frontier tier: no Bronze, Steel, Blazesteel or Thermal Mechanism; the machines use the Andesite Mechanism.
RECIPES = {
    "route_card": {"type": "minecraft:crafting_shapeless", "category": "misc",
                   "ingredients": [item("minecraft:paper"), item("minecraft:paper"), item("create:iron_sheet"), item("create:andesite_alloy")],
                   "result": {"count": 2, "id": lg("route_card")}},
    "waypoint_post": {"type": "minecraft:crafting_shapeless", "category": "misc",
                      "ingredients": [item(lg("overhead_rail")), item(MECH), item("minecraft:paper")],
                      "result": {"count": 1, "id": lg("waypoint_post")}},
    "timetable_depot": {"type": "minecraft:crafting_shapeless", "category": "misc",
                        "ingredients": [item(lg("trolley_depot")), item(lg("route_card")), item(MECH)],
                        "result": {"count": 1, "id": lg("timetable_depot")}},
    "rail_call_button": {"type": "minecraft:crafting_shapeless", "category": "misc",
                         "ingredients": [item("minecraft:stone_button"), item("create:iron_sheet"), item(MECH), item("minecraft:redstone")],
                         "result": {"count": 1, "id": lg("rail_call_button")}},
}


def main():
    textures()
    models()
    blockstates()
    items_and_loot()
    for name, recipe in RECIPES.items():
        write_json(DATA / "recipe/crafting/trolley" / ("%s.json" % name), recipe)
    advancement("trolley_routes", "route_card", ["route_card", "waypoint_post"])
    advancement("trolley_timetable", "timetable_depot", ["timetable_depot", "rail_call_button"])
    print("Wrote the Trolley Expansion chat 2 assets and data.")


if __name__ == "__main__":
    main()

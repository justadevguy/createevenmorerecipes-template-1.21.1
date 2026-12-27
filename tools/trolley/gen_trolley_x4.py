#!/usr/bin/env python3
"""Trolley Expansion chat 4 (stations): textures, models, blockstates, item models, loot tables, recipes and the
`trolley_stations` / `trolley_fast_loading` advancements of the Filtered Station, Transshipment Dock, Bronze / Steel /
Titanium Loading Stations, Trolley Hangar and Fill Detector (never hand-edit them; guide/systems/trolley.md "Trolley
Expansion chat 4").

Usage (from the repo root, needs Pillow):

    python3 tools/trolley/gen_trolley_x4.py

Reuses the chat 1 helpers (`gen_trolley_chat1.py`), the lamp tile of chat 2 (`gen_trolley_chat2.py`) and the advancement
helper of expansion chat 1 (`gen_trolley_x1.py`). Writes `textures/block/trolley/{filtered,bronze,steel,titanium}_*`,
`hangar_*`, `dock_*`, `fill_*`, `models/block/trolley/`, `blockstates/<id>.json`, `models/item/<id>.json`,
`loot_table/blocks/<id>.json`, `recipe/crafting/trolley/<id>.json` and `advancement/kinetic/{trolley_stations,
trolley_fast_loading}.json`. Deterministic: a rerun leaves `git status` clean. Lang keys are not written here
(tools/lang_add.py once, then hand-edited).
"""

import sys
from pathlib import Path

HERE = Path(__file__).resolve().parent
sys.path.insert(0, str(HERE))
from gen_trolley_chat1 import (  # noqa: E402
    ASSETS, B, DATA, DIRS, MECH, RAIL_TEX, TEX_BLOCK, arm, arrow, bm, box, item, lg, loot, model, panel, part, ref, save,
    write_json)
from gen_trolley_chat2 import lamp  # noqa: E402
from gen_trolley_x1 import advancement, plates  # noqa: E402

# Recipes that share a grid get their signature item back when this script exits (tools/recipe_variants.py).
sys.path.insert(0, str(Path(__file__).resolve().parents[1]))
import recipe_variants  # noqa: E402,F401

# Station families: kind -> (block id, hub colours, load colours, unload colours)
STATIONS = {
    "filtered": ("filtered_station", ((40, 96, 96), (110, 182, 176))),
    "bronze": ("bronze_loading_station", ((120, 70, 30), (216, 148, 84))),
    "steel": ("steel_loading_station", ((74, 80, 90), (170, 180, 194))),
    "titanium": ("titanium_loading_station", ((60, 100, 130), (150, 200, 232))),
}
LOAD = ((44, 110, 56), (110, 190, 120), (20, 56, 28), (14, 40, 18))
UNLOAD = ((130, 84, 36), (214, 160, 90), (70, 42, 14), (60, 34, 10))


def textures():
    for n, (kind, (bid, hub)) in enumerate(STATIONS.items()):
        save(panel(*hub, 200 + n * 3, border=tuple(c // 2 for c in hub[0]), rivets=True), TEX_BLOCK / (kind + "_hub.png"))
        for k, (mode, colours, up) in enumerate((("load", LOAD, False), ("unload", UNLOAD, True))):
            base = panel(colours[0], colours[1], 201 + n * 3 + k, border=colours[2])
            save(arrow(base, colours[3], up=up), TEX_BLOCK / ("%s_%s.png" % (kind, mode)))
    # Trolley Hangar: a titanium-blue depot with a green stripe when automatic.
    save(panel((52, 90, 120), (140, 188, 220), 220, border=(24, 44, 62), rivets=True, stripes=3), TEX_BLOCK / "hangar_manual.png")
    auto = panel((52, 90, 120), (140, 188, 220), 221, border=(24, 44, 62), rivets=True, stripes=3)
    for x in range(4, 12):
        auto.putpixel((x, 7), (70, 220, 90, 255))
        auto.putpixel((x, 8), (40, 150, 60, 255))
    save(auto, TEX_BLOCK / "hangar_auto.png")
    # Transshipment Dock: an orange body and two dark slots (source, target) on top.
    save(panel((130, 82, 36), (222, 160, 90), 222, border=(72, 42, 14), rivets=True, stripes=4), TEX_BLOCK / "dock_body.png")
    save(panel((34, 30, 28), (70, 62, 54), 223, border=(18, 14, 12)), TEX_BLOCK / "dock_slot.png")
    # Fill Detector: a teal lamp tile with level bars.
    for state, colours, colour in (("off", ((40, 76, 84), (120, 170, 178)), (70, 130, 140)),
                                   ("on", ((52, 100, 108), (150, 220, 226)), (120, 250, 240))):
        save(lamp(colours, colour, 224 if state == "off" else 225, 2), TEX_BLOCK / ("fill_%s.png" % state))


def models():
    for kind, (bid, _hub) in STATIONS.items():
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
    for name in ("manual", "auto"):
        htex = dict(RAIL_TEX, body=B + "hangar_" + name)
        bm("hangar_" + name, model([box((2, 2, 2), (14, 14, 14), "#body"), box((1, 6, 1), (15, 8, 15), "#body")], htex, "#body"))
    htex = dict(RAIL_TEX, body=B + "hangar_manual")
    bm("hangar_item", model([box((2, 2, 2), (14, 14, 14), "#body"), box((1, 6, 1), (15, 8, 15), "#body")]
                            + arm("east") + arm("west"), htex, "#body"))
    dtex = dict(RAIL_TEX, body=B + "dock_body", slot=B + "dock_slot")
    dock = [box((2, 2, 2), (14, 14, 14), "#body"), box((3, 14, 3), (7, 14.5, 13), "#slot"), box((9, 14, 3), (13, 14.5, 13), "#slot")]
    bm("dock", model(dock, dtex, "#body"))
    bm("dock_item", model(dock + arm("east") + arm("west"), dtex, "#body"))
    for state in ("off", "on"):
        ctex = dict(RAIL_TEX, hub=B + "fill_" + state)
        bm("control_fill_" + state, model([box((3, 3, 3), (13, 13, 13), "#hub")], ctex, "#hub"))
    ctex = dict(RAIL_TEX, hub=B + "fill_off")
    bm("control_fill_item", model([box((3, 3, 3), (13, 13, 13), "#hub")] + arm("east") + arm("west"), ctex, "#hub"))


def blockstates():
    states = ASSETS / "blockstates"

    def arms():
        return [{"when": {d: "true"}, "apply": {"model": ref("rail_arm_" + d)}} for d in DIRS]

    for kind, (bid, _hub) in STATIONS.items():
        station = []
        for mode in ("load", "unload"):
            for d in DIRS:
                station.append({"when": {"facing": d, "mode": mode}, "apply": {"model": ref("%s_%s_%s" % (kind, mode, d))}})
        write_json(states / (bid + ".json"), {"multipart": station + arms()})
    write_json(states / "trolley_hangar.json", {"multipart": [
        {"when": {"auto": "false"}, "apply": {"model": ref("hangar_manual")}},
        {"when": {"auto": "true"}, "apply": {"model": ref("hangar_auto")}}] + arms()})
    write_json(states / "transshipment_dock.json", {"multipart": [{"apply": {"model": ref("dock")}}] + arms()})
    write_json(states / "fill_detector.json", {"multipart": [
        {"when": {"lit": "false"}, "apply": {"model": ref("control_fill_off")}},
        {"when": {"lit": "true"}, "apply": {"model": ref("control_fill_on")}}] + arms()})


BLOCK_IDS = {"filtered_station": "filtered_item", "bronze_loading_station": "bronze_item", "steel_loading_station": "steel_item",
             "titanium_loading_station": "titanium_item", "trolley_hangar": "hangar_item", "transshipment_dock": "dock_item",
             "fill_detector": "control_fill_item"}


def items_and_loot():
    for bid, item_model in BLOCK_IDS.items():
        write_json(ASSETS / "models/item" / (bid + ".json"), {"parent": ref(item_model)})
        loot(bid)


THERMAL = item(lg("thermal_mechanism"))


def faster(new, old, metal):
    """The next Loading Station tier: the one below, 2 plates of the new metal (gated tag) and a Thermal Mechanism."""
    return {"type": "minecraft:crafting_shapeless", "category": "misc",
            "ingredients": [item(lg(old)), plates(metal), plates(metal), THERMAL],
            "result": {"count": 1, "id": lg(new)}}


RECIPES = {
    # Filtered Station, Dock and Fill Detector are Frontier (no Bronze, Steel or Thermal Mechanism); Bronze and up are gated.
    "filtered_station": {"type": "minecraft:crafting_shapeless", "category": "misc",
                         "ingredients": [item(lg("loading_station")), item("create:filter"), item(MECH)],
                         "result": {"count": 1, "id": lg("filtered_station")}},
    "transshipment_dock": {"type": "minecraft:crafting_shapeless", "category": "misc",
                           "ingredients": [item(lg("loading_station")), item(lg("loading_station")),
                                           item("create:precision_mechanism"), item("create:andesite_casing")],
                           "result": {"count": 1, "id": lg("transshipment_dock")}},
    "fill_detector": {"type": "minecraft:crafting_shapeless", "category": "misc",
                      "ingredients": [item(lg("trolley_detector")), item("minecraft:comparator"), item("create:iron_sheet")],
                      "result": {"count": 1, "id": lg("fill_detector")}},
    "bronze_loading_station": faster("bronze_loading_station", "loading_station", "bronze"),
    "steel_loading_station": faster("steel_loading_station", "bronze_loading_station", "steel"),
    "titanium_loading_station": faster("titanium_loading_station", "steel_loading_station", "titanium"),
    "trolley_hangar": {"type": "minecraft:crafting_shaped", "category": "misc", "pattern": ["PDP", "DMD", "PDP"],
                       "key": {"P": plates("titanium"), "D": item(lg("trolley_depot")), "M": THERMAL},
                       "result": {"count": 1, "id": lg("trolley_hangar")}},
}


def main():
    textures()
    models()
    blockstates()
    items_and_loot()
    for name, recipe in RECIPES.items():
        write_json(DATA / "recipe/crafting/trolley" / ("%s.json" % name), recipe)
    advancement("trolley_stations", "filtered_station", ["filtered_station", "transshipment_dock", "fill_detector"])
    advancement("trolley_fast_loading", "titanium_loading_station",
                ["bronze_loading_station", "steel_loading_station", "titanium_loading_station", "trolley_hangar"])
    print("Wrote the Trolley Expansion chat 4 assets and data.")


if __name__ == "__main__":
    main()

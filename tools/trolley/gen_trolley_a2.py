#!/usr/bin/env python3
"""Trolley Automation chat 2 (servicing): textures, models, blockstates, loot tables, recipes and the `trolley_service`
advancement of the Service Bay, Lubricator Arm, Wear Detector, Maintenance Kit and Sealed Bearing (never hand-edit them;
guide/systems/trolley.md "Trolley Automation chat 2").

Usage (from the repo root, needs Pillow):

    python3 tools/trolley/gen_trolley_a2.py

Reuses the helpers of `gen_trolley_chat1.py`, `gen_trolley_chat2.py` (lamp), `gen_trolley_x1.py` (icons, plates,
advancement) and `gen_trolley_a1.py` (the bearing drawing). Deterministic: a rerun leaves `git status` clean. Lang keys are
not written here (tools/lang_add.py).
"""

import sys
from pathlib import Path

HERE = Path(__file__).resolve().parent
sys.path.insert(0, str(HERE))
from gen_trolley_chat1 import (  # noqa: E402
    ASSETS, B, DATA, DIRS, I, MECH, RAIL_TEX, TEX_BLOCK, TEX_ITEM, arm, bm, box, item, lg, loot, model, panel, part, ref,
    save, write_json)
from gen_trolley_chat2 import lamp  # noqa: E402
from gen_trolley_x1 import BEARING, BEARING_PALETTE, advancement, icon, plates  # noqa: E402

# Recipes that share a grid get their signature item back when this script exits (tools/recipe_variants.py).
sys.path.insert(0, str(Path(__file__).resolve().parents[1]))
import recipe_variants  # noqa: E402,F401

KIT = [
    "                ",
    "                ",
    "     kkkkkk     ",
    "     k    k     ",
    " kkkkkkkkkkkkkk ",
    " krrrrrrrrrrrrk ",
    " krrrrrwwrrrrrk ",
    " krrrrrwwrrrrrk ",
    " krrwwwwwwwwrrk ",
    " krrwwwwwwwwrrk ",
    " krrrrrwwrrrrrk ",
    " krrrrrwwrrrrrk ",
    " krrrrrrrrrrrrk ",
    " kkkkkkkkkkkkkk ",
    "                ",
    "                ",
]
KIT_PALETTE = {"k": (38, 20, 20), "r": (176, 52, 44), "w": (240, 236, 228)}
# The Sealed Bearing: the bearing drawing in bronze with dark rubber seals.
SEALED_RING = dict(BEARING_PALETTE, o=(40, 24, 12), O=(188, 128, 70), d=(34, 34, 38), L=(232, 184, 120))


def textures():
    save(icon(KIT, KIT_PALETTE), TEX_ITEM / "trolley_maintenance_kit.png")
    save(icon(BEARING, SEALED_RING), TEX_ITEM / "sealed_bearing.png")
    save(panel((52, 100, 66), (130, 190, 140), 500, border=(24, 52, 34), rivets=True), TEX_BLOCK / "service_hub.png")
    for name, colour in (("due", (232, 120, 60)), ("preventive", (90, 210, 110))):
        flange = panel((52, 100, 66), (130, 190, 140), 501, border=(24, 52, 34))
        for i in range(4, 12):
            for y in (7, 8):
                flange.putpixel((i, y), colour + (255,))
                flange.putpixel((y, i), colour + (255,))
        save(flange, TEX_BLOCK / ("service_%s.png" % name))
    save(panel((130, 104, 40), (216, 184, 90), 502, border=(70, 54, 16), rivets=True, stripes=3), TEX_BLOCK / "lubricator_hub.png")
    save(panel((60, 44, 18), (120, 92, 40), 503, border=(30, 22, 8)), TEX_BLOCK / "lubricator_nozzle.png")
    save(lamp(((70, 66, 70), (160, 150, 156)), (110, 100, 60), 504, 2), TEX_BLOCK / "wear_off.png")
    save(lamp(((96, 56, 48), (200, 128, 100)), (255, 96, 60), 505, 2), TEX_BLOCK / "wear_on.png")


MODES = {"load": "due", "unload": "preventive"}  # block state (StationMode) -> bay mode
CORE = ((3, 3, 3), (13, 13, 13))


def models():
    for uid in ("trolley_maintenance_kit", "sealed_bearing"):
        write_json(ASSETS / "models/item" / (uid + ".json"), {"parent": "minecraft:item/generated", "textures": {"layer0": I + uid}})
    for name in MODES.values():
        tex = dict(RAIL_TEX, hub=B + "service_hub", flange_mode=B + "service_" + name)
        for d in DIRS:
            bm("service_%s_%s" % (name, d), model([box(*CORE, "#hub"), part(d, (4, 4, 2), (12, 12, 3), "#beam"),
                                                   part(d, (2, 2, 0), (14, 14, 2), "#flange_mode")], tex, "#hub"))
    tex = dict(RAIL_TEX, hub=B + "service_hub", flange_mode=B + "service_due")
    bm("service_item", model([box(*CORE, "#hub"), part("down", (4, 4, 2), (12, 12, 3), "#beam"),
                              part("down", (2, 2, 0), (14, 14, 2), "#flange_mode")] + arm("east") + arm("west"), tex, "#hub"))
    # Lubricator Arm: an oil cup on the core with a nozzle reaching down to the trolley's wheels.
    tex = dict(RAIL_TEX, hub=B + "lubricator_hub", nozzle=B + "lubricator_nozzle")
    arm_parts = [box(*CORE, "#hub"), box((5, 13, 5), (11, 16, 11), "#hub"), box((7, 0, 2), (9, 3, 4), "#nozzle"),
                 box((7, 2, 4), (9, 3, 6), "#nozzle"), box((7, 1, 12), (9, 3, 14), "#nozzle")]
    bm("lubricator", model(arm_parts, tex, "#hub"))
    bm("lubricator_item", model(arm_parts + arm("east") + arm("west"), tex, "#hub"))
    for state in ("off", "on"):
        tex = dict(RAIL_TEX, hub=B + "wear_" + state)
        bm("wear_" + state, model([box(*CORE, "#hub")], tex, "#hub"))
    bm("wear_item", model([box(*CORE, "#hub")] + arm("east") + arm("west"), dict(RAIL_TEX, hub=B + "wear_off"), "#hub"))


def block_files():
    arms = [{"when": {d: "true"}, "apply": {"model": ref("rail_arm_" + d)}} for d in DIRS]
    states = ASSETS / "blockstates"
    write_json(states / "trolley_service_bay.json", {"multipart": [
        {"when": {"facing": d, "mode": mode}, "apply": {"model": ref("service_%s_%s" % (name, d))}}
        for mode, name in MODES.items() for d in DIRS] + arms})
    write_json(states / "lubricator_arm.json", {"multipart": [{"apply": {"model": ref("lubricator")}}] + arms})
    write_json(states / "wear_detector.json", {"multipart": [
        {"when": {"lit": "false"}, "apply": {"model": ref("wear_off")}},
        {"when": {"lit": "true"}, "apply": {"model": ref("wear_on")}}] + arms})
    for bid, item_model in (("trolley_service_bay", "service_item"), ("lubricator_arm", "lubricator_item"), ("wear_detector", "wear_item")):
        write_json(ASSETS / "models/item" / (bid + ".json"), {"parent": ref(item_model)})
        loot(bid)


def shapeless(result, *ingredients, count=1):
    return {"type": "minecraft:crafting_shapeless", "category": "misc",
            "ingredients": [item(i) if isinstance(i, str) else i for i in ingredients],
            "result": {"count": count, "id": lg(result)}}


# Base servicing is pre-Bronze (Andesite Mechanism; the Bay holds a Loading Station, so Precision Mechanism). The Sealed
# Bearing is Thermal gated.
RECIPES = {
    "trolley_maintenance_kit": shapeless("trolley_maintenance_kit", "create:iron_sheet", "create:andesite_alloy",
                                         "minecraft:iron_nugget", "minecraft:iron_nugget", count=2),
    "trolley_service_bay": shapeless("trolley_service_bay", lg("loading_station"), lg("trolley_maintenance_kit"), MECH),
    "lubricator_arm": shapeless("lubricator_arm", lg("overhead_rail"), "create:fluid_tank", "create:copper_sheet",
                                "create:copper_sheet", MECH),
    "wear_detector": shapeless("wear_detector", lg("trolley_detector"), "create:iron_sheet", "minecraft:comparator"),
    "sealed_bearing": shapeless("sealed_bearing", lg("thermal_mechanism"), plates("bronze"), plates("bronze"),
                                "minecraft:slime_ball", "create:shaft"),
}


def main():
    textures()
    models()
    block_files()
    for name, recipe in RECIPES.items():
        write_json(DATA / "recipe/crafting/trolley" / ("%s.json" % name), recipe)
    advancement("trolley_service", "trolley_service_bay", list(RECIPES))
    print("Wrote the Trolley Automation chat 2 assets and data.")


if __name__ == "__main__":
    main()

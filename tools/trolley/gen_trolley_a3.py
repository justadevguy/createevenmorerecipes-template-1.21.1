#!/usr/bin/env python3
"""Trolley Automation chat 3 (workshop automation): textures, models, blockstates, loot tables, recipes and the
`trolley_workshop` advancement of the seven workshop machines (never hand-edit them; guide/systems/trolley.md
"Trolley Automation chat 3"). Usage (repo root, needs Pillow): python3 tools/trolley/gen_trolley_a3.py
"""

import sys
from pathlib import Path

sys.path.insert(0, str(Path(__file__).resolve().parent))
from gen_trolley_chat1 import (  # noqa: E402
    ASSETS, B, DATA, DIRS, I, MECH, RAIL_TEX, TEX_BLOCK, arm, bm, box, item, lg, loot, model, panel, part, ref, save,
    write_json)
from gen_trolley_x1 import advancement, plates  # noqa: E402

# id: (hub colours dark/light/border, flange mark colour)
MACHINES = {
    "trolley_assembler": ((128, 78, 30), (214, 142, 62), (66, 38, 12), (240, 220, 160)),
    "auto_painter": ((104, 52, 100), (184, 108, 176), (52, 22, 50), (250, 220, 80)),
    "route_programmer": ((44, 88, 120), (100, 164, 204), (18, 44, 66), (240, 240, 232)),
    "cargo_dumper": ((112, 40, 36), (196, 84, 70), (58, 16, 14), (250, 200, 60)),
    "bulk_loader": ((40, 56, 112), (88, 116, 196), (16, 26, 62), (120, 220, 120)),
    "trolley_inserter": ((48, 100, 60), (108, 176, 116), (20, 50, 28), (232, 240, 200)),
    "trolley_ejector": ((90, 68, 48), (158, 124, 90), (46, 32, 20), (240, 130, 80)),
}
CORE = ((3, 3, 3), (13, 13, 13))


def textures():
    for n, (uid, (dark, light, border, mark)) in enumerate(MACHINES.items()):
        save(panel(dark, light, 600 + n, border=border, rivets=True), TEX_BLOCK / (uid + "_hub.png"))
        flange = panel(dark, light, 620 + n, border=border)
        for i in range(4, 12):  # a different mark per machine: bars picked by its number
            for y in (5, 8, 11):
                if (n + 1) >> ((y - 5) // 3) & 1:
                    flange.putpixel((i, y), mark + (255,))
        save(flange, TEX_BLOCK / (uid + "_flange.png"))


def block_files():
    arms = [{"when": {d: "true"}, "apply": {"model": ref("rail_arm_" + d)}} for d in DIRS]
    for uid in MACHINES:
        tex = dict(RAIL_TEX, hub=B + uid + "_hub", flange=B + uid + "_flange")
        for d in DIRS:
            bm("%s_%s" % (uid, d), model([box(*CORE, "#hub"), part(d, (4, 4, 2), (12, 12, 3), "#beam"),
                                          part(d, (2, 2, 0), (14, 14, 2), "#flange")], tex, "#hub"))
        bm(uid + "_item", model([box(*CORE, "#hub"), part("down", (4, 4, 2), (12, 12, 3), "#beam"),
                                 part("down", (2, 2, 0), (14, 14, 2), "#flange")] + arm("east") + arm("west"), tex, "#hub"))
        write_json(ASSETS / "blockstates" / (uid + ".json"), {"multipart": [
            {"when": {"facing": d}, "apply": {"model": ref("%s_%s" % (uid, d))}} for d in DIRS] + arms})
        write_json(ASSETS / "models/item" / (uid + ".json"), {"parent": ref(uid + "_item")})
        loot(uid)


def shapeless(result, *ingredients):
    return {"type": "minecraft:crafting_shapeless", "category": "misc",
            "ingredients": [item(i) if isinstance(i, str) else i for i in ingredients],
            "result": {"count": 1, "id": lg(result)}}


STATION = lg("loading_station")
BRONZE = plates("bronze")
RECIPES = {
    "trolley_assembler": shapeless("trolley_assembler", STATION, "create:mechanical_crafter", MECH),
    "auto_painter": shapeless("auto_painter", STATION, lg("trolley_painter"), MECH),
    "route_programmer": shapeless("route_programmer", STATION, lg("route_copier"), MECH),
    "cargo_dumper": shapeless("cargo_dumper", STATION, "minecraft:hopper", BRONZE, BRONZE, lg("thermal_mechanism")),
    "bulk_loader": shapeless("bulk_loader", STATION, "create:chute", BRONZE, BRONZE, lg("thermal_mechanism")),
    "trolley_inserter": shapeless("trolley_inserter", lg("overhead_rail"), "create:andesite_funnel", MECH),
    "trolley_ejector": shapeless("trolley_ejector", lg("overhead_rail"), "create:chute", MECH),
}


def main():
    textures()
    block_files()
    for name, recipe in RECIPES.items():
        write_json(DATA / "recipe/crafting/trolley" / ("%s.json" % name), recipe)
    advancement("trolley_workshop", "trolley_assembler", list(RECIPES))
    print("Wrote the Trolley Automation chat 3 assets and data.")


if __name__ == "__main__":
    main()

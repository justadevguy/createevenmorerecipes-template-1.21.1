#!/usr/bin/env python3
"""Trolley Automation chat 1 (upgrades): textures, models, blockstate, loot table, recipes and the `trolley_tuning` /
`trolley_workbench` advancements of the Trolley Bearing II / III, Trolley Rack II / III, Address Plate, Cargo Filter,
Self-Drive Motor, Upgrade Template and Upgrade Bench (never hand-edit them; guide/systems/trolley.md "Trolley Automation
chat 1").

Usage (from the repo root, needs Pillow):

    python3 tools/trolley/gen_trolley_a1.py

Reuses the chat 1 helpers (`gen_trolley_chat1.py`) and the icons, plates and advancement helper of expansion chat 1
(`gen_trolley_x1.py`). Writes `textures/item/trolley/<item id>.png`, `textures/block/trolley/bench_*.png`,
`models/block/trolley/bench_*.json`, `blockstates/upgrade_bench.json`, `models/item/<id>.json`,
`loot_table/blocks/upgrade_bench.json`, `recipe/crafting/trolley/<id>.json` and
`advancement/kinetic/{trolley_tuning,trolley_workbench}.json`. Deterministic: a rerun leaves `git status` clean. Lang keys
are not written here (tools/lang_add.py once, then hand-edited).
"""

import sys
from pathlib import Path

HERE = Path(__file__).resolve().parent
sys.path.insert(0, str(HERE))
from gen_trolley_chat1 import (  # noqa: E402
    ASSETS, B, DATA, DIRS, I, MECH, RAIL_TEX, TEX_BLOCK, TEX_ITEM, arm, arrow, bm, box, item, lg, loot, model, panel, part, ref,
    save, write_json)
from gen_trolley_x1 import BEARING, BEARING_PALETTE, PALETTE, RACK, advancement, icon, plates  # noqa: E402

ADDRESS = [
    "                ",
    "                ",
    "                ",
    " kkkkkkkkkkkkkk ",
    " kbbbbbbbbbbbbk ",
    " kbkbwwwwwwbkbk ",
    " kbbbwkkkkwbbbk ",
    " kbbbwwwwwwbbbk ",
    " kbbbwkkkwwbbbk ",
    " kbkbwwwwwwbkbk ",
    " kbbbbbbbbbbbbk ",
    " kkkkkkkkkkkkkk ",
    "                ",
    "                ",
    "                ",
    "                ",
]
FILTER = [
    "                ",
    " kkkkkkkkkkkkkk ",
    " kyyyyyyyyyyyyk ",
    " kbgbgbgbgbgbgk ",
    "  kgbgbgbgbgbk  ",
    "   kgbgbgbgbk   ",
    "    kgbgbgbk    ",
    "     kgbgbk     ",
    "      kgbk      ",
    "      kbgk      ",
    "      kgbk      ",
    "      kbgk      ",
    "      kyyk      ",
    "      kkkk      ",
    "                ",
    "                ",
]
MOTOR = [
    "                ",
    "                ",
    "   oooooooooo   ",
    "  oOOOOOOOOOOo  ",
    "  oLdLdLdLdLOo  ",
    "  oLdLdLdLdLOokk",
    "  oLdLdLdLdLOkgg",
    "  oLdLdLdLdLOkgg",
    "  oLdLdLdLdLOkgg",
    "  oLdLdLdLdLOokk",
    "  oOOOOOOOOOOo  ",
    "   oooooooooo   ",
    "   kk      kk   ",
    "  kkkk    kkkk  ",
    "                ",
    "                ",
]
TEMPLATE = [
    "                ",
    "  nnnnnnnnnnnn  ",
    "  nttttttttttn  ",
    "  ntwwwttwwwtn  ",
    "  ntwtwttwtwtn  ",
    "  ntwwwttwwwtn  ",
    "  nttttttttttn  ",
    "  ntwwwwwwwwtn  ",
    "  nttttttttttn  ",
    "  ntwwwwwttttn  ",
    "  nttttttttttn  ",
    "  ntwwwwwwwttn  ",
    "  nttttttttttn  ",
    "  nnnnnnnnnnnn  ",
    "                ",
    "                ",
]
WRENCH = [(4, 4), (4, 5), (5, 6), (6, 6), (7, 7), (8, 8), (9, 9), (10, 10), (11, 11), (6, 4), (6, 5), (5, 7), (10, 11), (11, 10)]
MORE = dict(PALETTE, w=(244, 246, 250), n=(20, 44, 92), t=(52, 104, 178))
# Bearing and Rack tiers: the tier I drawing in the colours of the metal (Steel, Titanium; Bronze, Titanium).
STEEL_RING = dict(BEARING_PALETTE, o=(34, 38, 46), O=(120, 128, 142), d=(70, 76, 88), L=(182, 192, 206))
TITANIUM_RING = dict(BEARING_PALETTE, o=(20, 44, 66), O=(96, 150, 190), d=(52, 96, 132), L=(170, 216, 244))
BRONZE_RACK = dict(PALETTE, i=(74, 40, 14), g=(208, 142, 78))
TITANIUM_RACK = dict(PALETTE, i=(20, 44, 66), g=(150, 200, 232))
HUB = ((74, 50, 104), (158, 126, 196))
ICONS = {
    "trolley_bearing_ii": (BEARING, STEEL_RING), "trolley_bearing_iii": (BEARING, TITANIUM_RING),
    "trolley_rack_ii": (RACK, BRONZE_RACK), "trolley_rack_iii": (RACK, TITANIUM_RACK),
    "trolley_address_plate": (ADDRESS, MORE), "trolley_cargo_filter": (FILTER, MORE),
    "self_drive_motor": (MOTOR, MORE), "upgrade_template": (TEMPLATE, MORE),
}


def textures():
    for uid, (rows, palette) in ICONS.items():
        save(icon(rows, palette), TEX_ITEM / (uid + ".png"))
    hub = panel(*HUB, 300, border=(38, 24, 56), rivets=True)
    for x, y in WRENCH:
        hub.putpixel((x, y), (236, 226, 246, 255))
    save(hub, TEX_BLOCK / "bench_hub.png")
    save(arrow(panel((44, 110, 56), (110, 190, 120), 301, border=(20, 56, 28)), (14, 40, 18), up=False), TEX_BLOCK / "bench_install.png")
    save(arrow(panel((130, 84, 36), (214, 160, 90), 302, border=(70, 42, 14)), (60, 34, 10), up=True), TEX_BLOCK / "bench_remove.png")


MODES = {"load": "install", "unload": "remove"}  # block state (StationMode) -> bench mode


def models():
    for uid in ICONS:
        write_json(ASSETS / "models/item" / (uid + ".json"),
                   {"parent": "minecraft:item/generated", "textures": {"layer0": I + uid}})
    core = box((3, 3, 3), (13, 13, 13), "#hub")
    for name in MODES.values():
        tex = dict(RAIL_TEX, hub=B + "bench_hub", flange_mode=B + "bench_" + name)
        for d in DIRS:
            bm("bench_%s_%s" % (name, d), model([core, part(d, (4, 4, 2), (12, 12, 3), "#beam"),
                                                 part(d, (2, 2, 0), (14, 14, 2), "#flange_mode")], tex, "#hub"))
    tex = dict(RAIL_TEX, hub=B + "bench_hub", flange_mode=B + "bench_install")
    bm("bench_item", model([core, part("down", (4, 4, 2), (12, 12, 3), "#beam"), part("down", (2, 2, 0), (14, 14, 2), "#flange_mode")]
                           + arm("east") + arm("west"), tex, "#hub"))


def block_files():
    parts = [{"when": {"facing": d, "mode": mode}, "apply": {"model": ref("bench_%s_%s" % (name, d))}}
             for mode, name in MODES.items() for d in DIRS]
    arms = [{"when": {d: "true"}, "apply": {"model": ref("rail_arm_" + d)}} for d in DIRS]
    write_json(ASSETS / "blockstates/upgrade_bench.json", {"multipart": parts + arms})
    write_json(ASSETS / "models/item/upgrade_bench.json", {"parent": ref("bench_item")})
    loot("upgrade_bench")


def shapeless(result, *ingredients):
    return {"type": "minecraft:crafting_shapeless", "category": "misc",
            "ingredients": [item(i) if isinstance(i, str) else i for i in ingredients], "result": {"count": 1, "id": lg(result)}}


def tier(result, below, metal):
    """The next tier of an upgrade: the one below, two plates of the metal (gated tag) and a Thermal Mechanism."""
    return shapeless(result, lg(below), plates(metal), plates(metal), lg("thermal_mechanism"))


# Tiers and the motor: Thermal gate. Address Plate, Cargo Filter, Template and Bench: Frontier (the Bench holds a Loading
# Station, so Create's Precision Mechanism).
RECIPES = {
    "trolley_bearing_ii": tier("trolley_bearing_ii", "trolley_bearing", "steel"),
    "trolley_bearing_iii": tier("trolley_bearing_iii", "trolley_bearing_ii", "titanium"),
    "trolley_rack_ii": tier("trolley_rack_ii", "trolley_rack", "bronze"),
    "trolley_rack_iii": tier("trolley_rack_iii", "trolley_rack_ii", "titanium"),
    "self_drive_motor": shapeless("self_drive_motor", lg("thermal_mechanism"), plates("bronze"), plates("bronze"),
                                  "create:electron_tube", "create:cogwheel", "create:shaft"),
    "trolley_address_plate": shapeless("trolley_address_plate", "create:iron_sheet", "create:andesite_alloy", "minecraft:black_dye"),
    "trolley_cargo_filter": shapeless("trolley_cargo_filter", "create:filter", "create:iron_sheet", MECH),
    "upgrade_template": shapeless("upgrade_template", "minecraft:paper", "minecraft:paper", "create:iron_sheet", "minecraft:blue_dye"),
    "upgrade_bench": shapeless("upgrade_bench", lg("loading_station"), "minecraft:crafting_table", MECH),
}


def main():
    textures()
    models()
    block_files()
    for name, recipe in RECIPES.items():
        write_json(DATA / "recipe/crafting/trolley" / ("%s.json" % name), recipe)
    advancement("trolley_tuning", "self_drive_motor", ["trolley_bearing_ii", "trolley_bearing_iii", "trolley_rack_ii",
                                                       "trolley_rack_iii", "self_drive_motor"])
    advancement("trolley_workbench", "upgrade_bench", ["upgrade_bench", "upgrade_template", "trolley_address_plate",
                                                       "trolley_cargo_filter"])
    print("Wrote the Trolley Automation chat 1 assets and data.")


if __name__ == "__main__":
    main()

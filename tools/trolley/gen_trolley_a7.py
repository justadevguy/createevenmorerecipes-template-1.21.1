#!/usr/bin/env python3
"""Trolley Automation chat 7 (bulk freight): textures, models, blockstates, loot tables, recipes and the `trolley_bulk`
advancement of the Vault Docks, Fluid Dock, Floor Grabber, Freight Trolley and Hopper Trolley (never hand-edit them;
guide/systems/trolley.md "Trolley Automation chat 7").

Usage (from the repo root, needs Pillow):

    python3 tools/trolley/gen_trolley_a7.py

Reuses the helpers of `gen_trolley_chat1.py`, `gen_trolley_x1.py`, `gen_trolley_a2.py` and `gen_trolley_a5.py`.
Deterministic: a rerun leaves `git status` clean. Lang keys are not written here (tools/lang_add.py).
"""

import sys
from pathlib import Path

HERE = Path(__file__).resolve().parent
sys.path.insert(0, str(HERE))
from gen_trolley_chat1 import (  # noqa: E402
    ASSETS, B, DATA, DIRS, I, MECH, TEX_BLOCK, TEX_ITEM, arrow, box, lg, loot, paint_band, panel, ref, save, write_json)
from gen_trolley_x1 import DISPLAY, advancement, plates  # noqa: E402
from gen_trolley_a2 import shapeless  # noqa: E402
from gen_trolley_a5 import station_models  # noqa: E402

STATIONS = {  # block id: (model name, hub colours, flange colours, arrow up, seed)
    "vault_dock": ("vault_dock", (58, 96, 116), (132, 184, 204), False, 900),
    "compressed_vault_dock": ("compressed_dock", (30, 52, 92), (84, 122, 190), False, 904),
    "fluid_dock": ("fluid_dock", (28, 104, 100), (96, 196, 188), False, 908),
    "floor_grabber": ("floor_grabber", (104, 74, 40), (190, 146, 90), True, 912),
}
TROLLEYS = {  # id: (texture prefix, body box, body colours, plate colours, seed)
    "freight_trolley": ("freight", ((0.5, 0, 1.5), (15.5, 10, 14.5)), ((70, 82, 100), (166, 184, 208)),
                        ((148, 164, 190), (214, 226, 244)), 920),
    "hopper_trolley": ("hopper", ((2.5, 3, 3), (13.5, 10, 13)), ((66, 68, 72), (132, 136, 144)),
                       ((150, 104, 40), (226, 172, 80)), 930),
}


def textures():
    for name, dark, light, up, seed in STATIONS.values():
        save(panel(dark, light, seed, border=(30, 30, 36), rivets=True, stripes=5), TEX_BLOCK / (name + "_hub.png"))
        save(arrow(panel(dark, light, seed + 1, border=(150, 84, 36)), (20, 24, 30), up=up), TEX_BLOCK / (name + "_flange.png"))
    for prefix, _, (dark, light), (pdark, plight), seed in TROLLEYS.values():
        save(panel(dark, light, seed, border=(30, 34, 44), rivets=True, stripes=3), TEX_ITEM / (prefix + "_body.png"))
        save(panel(pdark, plight, seed + 1, border=(60, 50, 40), stripes=2), TEX_ITEM / (prefix + "_plate.png"))


def trolley_model(tid, prefix, lo, hi):
    tex = {"body": I + prefix + "_body", "plate": I + prefix + "_plate", "wheel": I + "trolley_wheel",
           "particle": I + prefix + "_body", "paint": I + "trolley_paint"}
    elements = [box(lo, hi, "#body"), paint_band(lo, hi),
                box((4.5, 9, 4), (6, 15, 12), "#plate"), box((10, 9, 4), (11.5, 15, 12), "#plate")]
    for x in (3.5, 11.5):
        for z in (4.5, 9):
            elements.append(box((x, 12, z), (x + 1, 15, z + 2.5), "#wheel"))
    if tid == "hopper_trolley":  # a funnel under the body
        elements += [box((4.5, 1.5, 5), (11.5, 3, 11), "#plate"), box((6, 0, 6.5), (10, 1.5, 9.5), "#body")]
    write_json(ASSETS / "models/item" / (tid + ".json"),
               {"parent": "minecraft:block/block", "textures": tex, "elements": elements, "display": DISPLAY})


def block_files():
    arms = [{"when": {d: "true"}, "apply": {"model": ref("rail_arm_" + d)}} for d in DIRS]
    for bid, (name, *_) in STATIONS.items():
        station_models(name, name + "_hub", name + "_flange")
        write_json(ASSETS / "blockstates" / (bid + ".json"), {"multipart": [
            {"when": {"facing": d}, "apply": {"model": ref("%s_%s" % (name, d))}} for d in DIRS] + arms})
        write_json(ASSETS / "models/item" / (bid + ".json"), {"parent": ref(name + "_item")})
        loot(bid)


TI = plates("titanium")
TM = lg("thermal_mechanism")
# Docks and the Freight Trolley are Titanium, the Hopper Trolley Steel (all Thermal gated); the Floor Grabber is Brass.
RECIPES = {
    "vault_dock": shapeless("vault_dock", lg("titanium_loading_station"), "create:item_vault", TI, TI, TM),
    "compressed_vault_dock": shapeless("compressed_vault_dock", lg("vault_dock"), lg("vault_dock"), TI, TI, TM),
    "fluid_dock": shapeless("fluid_dock", lg("fluid_station"), "create:fluid_tank", TI, TI, TM),
    "floor_grabber": shapeless("floor_grabber", lg("loading_station"), "create:chute", "create:precision_mechanism",
                               "create:iron_sheet", "create:iron_sheet"),
    "freight_trolley": shapeless("freight_trolley", lg("compressed_trolley"), lg("compressed_trolley"), TI, TI, TI, TI, TM),
    "hopper_trolley": shapeless("hopper_trolley", lg("trolley"), "minecraft:hopper", plates("steel"), plates("steel"), TM),
}


def main():
    textures()
    for tid, (prefix, (lo, hi), *_) in TROLLEYS.items():
        trolley_model(tid, prefix, lo, hi)
    block_files()
    for name, recipe in RECIPES.items():
        write_json(DATA / "recipe/crafting/trolley" / ("%s.json" % name), recipe)
    advancement("trolley_bulk", "vault_dock", list(RECIPES))
    print("Wrote the Trolley Automation chat 7 assets and data.")


if __name__ == "__main__":
    main()

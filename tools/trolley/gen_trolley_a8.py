#!/usr/bin/env python3
"""Trolley Automation chat 8 (trolley trains): textures, models, blockstates, loot tables, recipes and the `trolley_trains`
advancement of the Tractor Trolley, Coupler, Decoupling Yard, Train Station, Train Signal and Train Board (never
hand-edit them; guide/systems/trolley.md "Trolley Automation chat 8").

Usage (from the repo root, needs Pillow):

    python3 tools/trolley/gen_trolley_a8.py

Reuses the helpers of `gen_trolley_chat1.py`, `gen_trolley_chat2.py` (lamp), `gen_trolley_x1.py`, `gen_trolley_a2.py`,
`gen_trolley_a5.py` and `gen_trolley_a7.py`. Deterministic: a rerun leaves `git status` clean. Lang keys are not written
here (tools/lang_add.py).
"""

import sys
from pathlib import Path

HERE = Path(__file__).resolve().parent
sys.path.insert(0, str(HERE))
from gen_trolley_chat1 import (  # noqa: E402
    ASSETS, B, DATA, DIRS, RAIL_TEX, TEX_BLOCK, TEX_ITEM, arm, arrow, bm, box, lg, loot, model, panel, ref, save,
    write_json)
from gen_trolley_chat2 import lamp  # noqa: E402
from gen_trolley_x1 import advancement  # noqa: E402
from gen_trolley_a2 import shapeless  # noqa: E402
from gen_trolley_a5 import station_models  # noqa: E402
from gen_trolley_a7 import trolley_model  # noqa: E402

YARDS = {  # block id: (dark, light, seed, arrow up)
    "trolley_coupler": ((110, 88, 30), (214, 180, 80), 940, False),
    "decoupling_yard": ((112, 62, 28), (220, 140, 70), 944, True),
}
CONTROLS = {  # block id: (off colours, lit colours, lamp off, lamp on, lamp glyph)
    "train_signal": (((70, 64, 40), (168, 156, 104)), ((96, 40, 34), (186, 100, 86)), (60, 200, 80), (240, 50, 40), 3),
    "train_board": (((40, 58, 72), (104, 142, 170)), ((48, 80, 100), (130, 190, 220)), (70, 100, 120), (250, 230, 120), 2),
}


def textures():
    for bid, (dark, light, seed, up) in YARDS.items():
        save(arrow(panel(dark, light, seed, border=(44, 36, 20), rivets=True, stripes=4), (30, 26, 16), up=up),
             TEX_BLOCK / (bid + ".png"))
    for n, (bid, (off, lit, lamp_off, lamp_on, glyph)) in enumerate(CONTROLS.items()):
        save(lamp(off, lamp_off, 950 + n, glyph), TEX_BLOCK / (bid + "_off.png"))
        save(lamp(lit, lamp_on, 955 + n, glyph), TEX_BLOCK / (bid + "_on.png"))
    save(panel((110, 88, 30), (214, 180, 80), 960, border=(44, 36, 20), rivets=True, stripes=5),
         TEX_BLOCK / "train_station_hub.png")
    save(arrow(panel((110, 88, 30), (214, 180, 80), 961, border=(150, 84, 36)), (30, 26, 16), up=False),
         TEX_BLOCK / "train_station_flange.png")
    save(panel((100, 40, 34), (190, 92, 74), 964, border=(44, 20, 18), rivets=True, stripes=3), TEX_ITEM / "tractor_body.png")
    save(panel((140, 110, 44), (226, 190, 96), 965, border=(60, 46, 20), stripes=2), TEX_ITEM / "tractor_plate.png")


def block_files():
    arms = [{"when": {d: "true"}, "apply": {"model": ref("rail_arm_" + d)}} for d in DIRS]
    states = ASSETS / "blockstates"
    core = box((2, 2, 2), (14, 14, 14), "#hub")
    for bid in YARDS:
        tex = dict(RAIL_TEX, hub=B + bid)
        hooks = [box((0, 6, 6), (2, 10, 10), "#beam"), box((14, 6, 6), (16, 10, 10), "#beam")]
        bm(bid, model([core], tex, "#hub"))
        bm(bid + "_item", model([core] + hooks, tex, "#hub"))
        write_json(states / (bid + ".json"), {"multipart": [{"apply": {"model": ref(bid)}}] + arms})
        write_json(ASSETS / "models/item" / (bid + ".json"), {"parent": ref(bid + "_item")})
        loot(bid)
    small = box((3, 3, 3), (13, 13, 13), "#hub")
    for bid in CONTROLS:
        for state in ("off", "on"):
            bm("%s_%s" % (bid, state), model([small], dict(RAIL_TEX, hub=B + "%s_%s" % (bid, state)), "#hub"))
        bm(bid + "_item", model([small] + arm("east") + arm("west"), dict(RAIL_TEX, hub=B + bid + "_off"), "#hub"))
        write_json(states / (bid + ".json"), {"multipart": [
            {"when": {"lit": "false"}, "apply": {"model": ref(bid + "_off")}},
            {"when": {"lit": "true"}, "apply": {"model": ref(bid + "_on")}}] + arms})
        write_json(ASSETS / "models/item" / (bid + ".json"), {"parent": ref(bid + "_item")})
        loot(bid)
    station_models("train_station", "train_station_hub", "train_station_flange")
    write_json(states / "train_station.json", {"multipart": [
        {"when": {"facing": d}, "apply": {"model": ref("train_station_%s" % d)}} for d in DIRS] + arms})
    write_json(ASSETS / "models/item/train_station.json", {"parent": ref("train_station_item")})
    loot("train_station")


PM = "create:precision_mechanism"
BRASS = "create:brass_sheet"
RECIPES = {  # Brass tier (Create's Precision Mechanism)
    "tractor_trolley": shapeless("tractor_trolley", lg("trolley"), PM, BRASS, BRASS, "create:shaft"),
    "trolley_coupler": shapeless("trolley_coupler", lg("overhead_rail"), PM, "create:iron_sheet", "create:iron_sheet"),
    "decoupling_yard": shapeless("decoupling_yard", lg("trolley_coupler"), PM, "minecraft:piston"),
    "train_station": shapeless("train_station", lg("loading_station"), PM, BRASS, BRASS),
    "train_signal": shapeless("train_signal", lg("signal_block"), PM, "create:iron_sheet"),
    "train_board": shapeless("train_board", lg("trolley_detector"), PM, "create:display_board"),
}


def main():
    textures()
    trolley_model("tractor_trolley", "tractor", (2, 0, 1.5), (14, 10, 14.5))
    block_files()
    for name, recipe in RECIPES.items():
        write_json(DATA / "recipe/crafting/trolley" / ("%s.json" % name), recipe)
    advancement("trolley_trains", "tractor_trolley", list(RECIPES))
    print("Wrote the Trolley Automation chat 8 assets and data.")


if __name__ == "__main__":
    main()

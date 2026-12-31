#!/usr/bin/env python3
"""Trolley Expansion chat 6 (Tanker Trolleys, fluids): textures, models, blockstates, item models, loot tables, recipes and
the `trolley_tankers` / `trolley_fluid_stations` advancements of the Tanker, Compressed Tanker and Insulated Tanker Trolleys and
the Fluid Station and Addressed Fluid Station (never hand-edit them; guide/systems/trolley.md "Trolley Expansion chat 6").

Usage (from the repo root, needs Pillow):

    python3 tools/trolley/gen_trolley_x6.py

Reuses the chat 1 helpers (`gen_trolley_chat1.py`) and the advancement helper of expansion chat 1 (`gen_trolley_x1.py`). Writes
`textures/item/trolley/tanker_*`, `tank_window`, `textures/block/trolley/fluid_*`, `models/block/trolley/`,
`models/item/<id>.json`, `blockstates/<id>.json`, `loot_table/blocks/<id>.json`, `recipe/crafting/trolley/<id>.json` and
`advancement/kinetic/{trolley_tankers,trolley_fluid_stations}.json`. Deterministic: a rerun leaves `git status` clean. Lang keys are
not written here (tools/lang_add.py once, then hand-edited).
"""

import sys
from pathlib import Path

HERE = Path(__file__).resolve().parent
sys.path.insert(0, str(HERE))
from gen_trolley_chat1 import (  # noqa: E402
    ASSETS, B, DATA, DIRS, I, MECH, RAIL_TEX, TEX_BLOCK, TEX_ITEM, arm, arrow, bm, box, item, lg, loot, model, paint_band, panel, part,
    ref, save, write_json)
from gen_trolley_x1 import DISPLAY, advancement, plates  # noqa: E402
from PIL import Image  # noqa: E402

# Tanker bodies: id -> (texture prefix, dark, light, seed)
TANKERS = {
    "tanker_trolley": ("tanker", (122, 74, 34), (214, 150, 84), 120),
    "compressed_tanker_trolley": ("compressed_tanker", (60, 100, 130), (150, 200, 232), 121),
    "insulated_tanker_trolley": ("insulated_tanker", (170, 178, 190), (240, 246, 252), 122),
}
# Fluid stations: kind -> (block id, hub colours)
STATIONS = {
    "fluid": ("fluid_station", ((50, 104, 128), (120, 190, 214))),
    "addressed_fluid": ("addressed_fluid_station", ((62, 80, 130), (140, 160, 224))),
}
LOAD = ((44, 110, 56), (110, 190, 120), (20, 56, 28), (14, 40, 18))
UNLOAD = ((130, 84, 36), (214, 160, 90), (70, 42, 14), (60, 34, 10))


def textures():
    for _vid, (prefix, dark, light, seed) in TANKERS.items():
        save(panel(dark, light, seed, border=tuple(c // 2 for c in dark), rivets=True, stripes=4), TEX_ITEM / (prefix + "_body.png"))
        save(panel(tuple(int(c * 0.8) for c in dark), tuple(int(c * 0.9) for c in light), seed + 10,
                   border=tuple(c // 2 for c in dark), stripes=2), TEX_ITEM / (prefix + "_plate.png"))
    # The tank window: a white-grey glass tile with a darker frame, tinted with the fluid's colour on the client (tint index 1).
    img = Image.new("RGBA", (16, 16), (236, 236, 236, 255))
    px = img.load()
    for i in range(16):
        for x, y in ((i, 0), (i, 15), (0, i), (15, i)):
            px[x, y] = (150, 150, 150, 255)
    for y in range(2, 14, 3):
        for x in range(2, 14):
            px[x, y] = (214, 214, 214, 255)
    save(img, TEX_ITEM / "tank_window.png")
    for n, (kind, (_bid, hub)) in enumerate(STATIONS.items()):
        save(panel(*hub, 230 + n * 3, border=tuple(c // 2 for c in hub[0]), rivets=True, stripes=4), TEX_BLOCK / (kind + "_hub.png"))
        for k, (mode, colours, up) in enumerate((("load", LOAD, False), ("unload", UNLOAD, True))):
            base = panel(colours[0], colours[1], 231 + n * 3 + k, border=colours[2])
            save(arrow(base, colours[3], up=up), TEX_BLOCK / ("%s_%s.png" % (kind, mode)))


def models():
    # Tanker trolleys: clamp plates, wheels, a long cylinder-like body with a window strip (tint 1) on both sides and a paint band.
    for vid, (prefix, _d, _l, _s) in TANKERS.items():
        ttex = {"body": I + prefix + "_body", "plate": I + prefix + "_plate", "wheel": I + "trolley_wheel", "particle": I + prefix + "_body",
                "paint": I + "trolley_paint", "tank": I + "tank_window"}
        lo, hi = (2, 1, 2.5), (14, 10, 13.5)
        window = box((lo[0] - 0.1, lo[1] + 4.5, lo[2] + 2.5), (hi[0] + 0.1, lo[1] + 8, hi[2] - 2.5), "#tank", faces=("east", "west"))
        for face in window["faces"].values():
            face["tintindex"] = 1
        elements = [
            box(lo, hi, "#body"),
            paint_band(lo, hi),
            window,
            box((4.5, 9, 4), (6, 15, 12), "#plate"),
            box((10, 9, 4), (11.5, 15, 12), "#plate"),
            box((3.5, 12, 4.5), (4.5, 15, 7), "#wheel"),
            box((3.5, 12, 9), (4.5, 15, 11.5), "#wheel"),
            box((11.5, 12, 4.5), (12.5, 15, 7), "#wheel"),
            box((11.5, 12, 9), (12.5, 15, 11.5), "#wheel"),
        ]
        write_json(ASSETS / "models/item" / (vid + ".json"),
                   {"parent": "minecraft:block/block", "textures": ttex, "elements": elements, "display": DISPLAY})
    for kind, (_bid, _hub) in STATIONS.items():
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
    arms = [{"when": {d: "true"}, "apply": {"model": ref("rail_arm_" + d)}} for d in DIRS]
    for kind, (bid, _hub) in STATIONS.items():
        station = []
        for mode in ("load", "unload"):
            for d in DIRS:
                station.append({"when": {"facing": d, "mode": mode}, "apply": {"model": ref("%s_%s_%s" % (kind, mode, d))}})
        write_json(states / (bid + ".json"), {"multipart": station + arms})


def items_and_loot():
    for kind, (bid, _hub) in STATIONS.items():
        write_json(ASSETS / "models/item" / (bid + ".json"), {"parent": ref(kind + "_item")})
        loot(bid)


THERMAL = item(lg("thermal_mechanism"))

# Bronze and up: every recipe holds a Thermal Mechanism and gated plates (or an already gated input).
RECIPES = {
    "tanker_trolley": {"type": "minecraft:crafting_shapeless", "category": "misc",
                       "ingredients": [item(lg("trolley")), item("create:fluid_tank"), plates("bronze"), plates("bronze"), THERMAL],
                       "result": {"count": 1, "id": lg("tanker_trolley")}},
    "compressed_tanker_trolley": {"type": "minecraft:crafting_shapeless", "category": "misc",
                                  "ingredients": [item(lg("tanker_trolley")), item(lg("compressed_trolley")), plates("titanium"),
                                                  plates("titanium"), THERMAL],
                                  "result": {"count": 1, "id": lg("compressed_tanker_trolley")}},
    "insulated_tanker_trolley": {"type": "minecraft:crafting_shapeless", "category": "misc",
                                 "ingredients": [item(lg("tanker_trolley")), item(lg("cryo_dewar")), plates("steel"), plates("steel"), THERMAL],
                                 "result": {"count": 1, "id": lg("insulated_tanker_trolley")}},
    "fluid_station": {"type": "minecraft:crafting_shapeless", "category": "misc",
                      "ingredients": [item(lg("loading_station")), item("create:fluid_pipe"), plates("bronze"), plates("bronze"), THERMAL],
                      "result": {"count": 1, "id": lg("fluid_station")}},
    "addressed_fluid_station": {"type": "minecraft:crafting_shapeless", "category": "misc",
                                "ingredients": [item(lg("fluid_station")), item("create:package_filter"), THERMAL],
                                "result": {"count": 1, "id": lg("addressed_fluid_station")}},
}


def main():
    textures()
    models()
    blockstates()
    items_and_loot()
    for name, recipe in RECIPES.items():
        write_json(DATA / "recipe/crafting/trolley" / ("%s.json" % name), recipe)
    advancement("trolley_tankers", "tanker_trolley", ["tanker_trolley", "compressed_tanker_trolley", "insulated_tanker_trolley"])
    advancement("trolley_fluid_stations", "fluid_station", ["fluid_station", "addressed_fluid_station"])
    print("Wrote the Trolley Expansion chat 6 assets and data.")


if __name__ == "__main__":
    main()

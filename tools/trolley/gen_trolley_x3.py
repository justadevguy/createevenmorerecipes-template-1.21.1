#!/usr/bin/env python3
"""Trolley Expansion chat 3 (painter, sorting, conditions): textures, models, blockstates, item models, loot tables, recipes
and the `trolley_painting` / `trolley_signals` advancements of the Trolley Painter, Colour Sorter, Route Copier and Station
Bell (never hand-edit them; guide/systems/trolley.md "Trolley Expansion chat 3").

Usage (from the repo root, needs Pillow):

    python3 tools/trolley/gen_trolley_x3.py

Reuses the chat 1 helpers (`gen_trolley_chat1.py`), the chat 1 expansion helpers (`gen_trolley_x1.py`) and the call button
rotations of chat 2 (`gen_trolley_x2.py`). Writes `textures/block/trolley/{painter_*,sorter_*,copier_*,bell_*}.png`,
`models/block/trolley/`, `blockstates/<id>.json`, `models/item/<id>.json`, `loot_table/blocks/<id>.json`,
`recipe/crafting/trolley/<id>.json` and `advancement/kinetic/{trolley_painting,trolley_signals}.json`. The paint band on every
trolley model is written by the chat 1, 3 and expansion 1 generators (`paint_band`). Deterministic: a rerun leaves `git status`
clean. Lang keys are not written here (tools/lang_add.py once, then hand-edited).
"""

import sys
from pathlib import Path

HERE = Path(__file__).resolve().parent
sys.path.insert(0, str(HERE))
from gen_trolley_chat1 import (  # noqa: E402
    ASSETS, B, DATA, DIRS, MECH, RAIL_TEX, TEX_BLOCK, arm, bm, box, item, lg, loot, model, panel, part, ref, save, write_json)
from gen_trolley_x1 import advancement  # noqa: E402
from gen_trolley_x2 import CALL_ROTATIONS  # noqa: E402

RAINBOW = [(214, 52, 48), (240, 140, 40), (240, 214, 60), (80, 180, 70), (60, 150, 220), (130, 80, 200)]


def textures():
    # Painter: a blue-grey bench with a tray of six paints and a brush.
    save(panel((60, 76, 96), (140, 160, 184), 130, border=(30, 38, 50), rivets=True, stripes=5), TEX_BLOCK / "painter_base.png")
    tray = panel((54, 56, 62), (110, 114, 124), 131, border=(30, 32, 38))
    for i, colour in enumerate(RAINBOW):
        x0, y0 = 2 + (i % 3) * 4, 3 + (i // 3) * 6
        for x in range(x0, x0 + 3):
            for y in range(y0, y0 + 4):
                tray.putpixel((x, y), colour + (255,))
    save(tray, TEX_BLOCK / "painter_tray.png")
    save(panel((150, 108, 60), (210, 170, 110), 132, border=(80, 56, 28), stripes=3), TEX_BLOCK / "painter_brush.png")
    # Colour Sorter: a violet hub, and a ring of colour on the exits that are set.
    hub = panel((84, 60, 110), (170, 142, 196), 133, border=(44, 30, 60), rivets=True)
    for i, colour in enumerate(RAINBOW):
        hub.putpixel((4 + i * 1, 7), colour + (255,))
        hub.putpixel((4 + i * 1, 8), colour + (255,))
    save(hub, TEX_BLOCK / "sorter_hub.png")
    mark = panel((230, 230, 236), (255, 255, 255), 134, border=(130, 100, 170))
    for i, colour in enumerate(RAINBOW):
        for y in range(16):
            mark.putpixel((2 + i * 2, y) if y % 4 else (3 + i * 2, y), colour + (255,))
    save(mark, TEX_BLOCK / "sorter_mark.png")
    # Route Copier: a brown press with a paper bed.
    save(panel((110, 78, 48), (190, 150, 104), 135, border=(60, 40, 22), rivets=True, stripes=4), TEX_BLOCK / "copier_body.png")
    save(panel((236, 230, 208), (252, 250, 238), 136, border=(176, 160, 120)), TEX_BLOCK / "copier_paper.png")
    save(panel((40, 34, 30), (70, 62, 54), 137, border=(20, 16, 14)), TEX_BLOCK / "copier_slot.png")
    # Station Bell: a gold bell on an iron plate.
    save(panel((70, 72, 80), (140, 144, 156), 138, border=(36, 38, 44), rivets=True), TEX_BLOCK / "bell_plate.png")
    for name, (dark, light) in (("off", ((196, 150, 40), (250, 214, 90))), ("on", ((230, 190, 60), (255, 244, 170)))):
        save(panel(dark, light, 139, border=(110, 78, 14), stripes=4), TEX_BLOCK / ("bell_%s.png" % name))


def models():
    # Painter: a bench, a paint tray and a brush stood in a corner.
    ptex = {"base": B + "painter_base", "tray": B + "painter_tray", "brush": B + "painter_brush"}
    painter = [box((0, 0, 0), (16, 8, 16), "#base"), box((1, 8, 1), (15, 10, 15), {
        "north": "#base", "south": "#base", "east": "#base", "west": "#base", "up": "#tray", "down": "#base"}),
        box((11, 10, 2), (13, 14, 4), "#brush")]
    bm("painter", model(painter, ptex, "#base"))
    # Colour Sorter: the Sorting Yard's shape with its own hub and marker.
    stex = dict(RAIL_TEX, hub=B + "sorter_hub", mark=B + "sorter_mark")
    bm("sorter_core", model([box((3, 3, 3), (13, 13, 13), "#hub")], stex, "#hub"))
    for d in DIRS:
        bm("sorter_mark_" + d, model([part(d, (4.5, 4.5, 2.2), (11.5, 11.5, 3.2), "#mark", skip=("south",))], stex, "#mark"))
    bm("sorter_item", model([box((3, 3, 3), (13, 13, 13), "#hub")] + arm("north") + arm("south") + arm("east")
                            + [part("east", (4.5, 4.5, 2.2), (11.5, 11.5, 3.2), "#mark", skip=("south",))], stex, "#hub"))
    # Route Copier: with the master card on the bed or an empty slot.
    for name, bed in (("empty", "#slot"), ("filled", "#paper")):
        ctex = {"body": B + "copier_body", "paper": B + "copier_paper", "slot": B + "copier_slot"}
        bm("copier_" + name, model([box((1, 0, 1), (15, 8, 15), "#body"), box((3, 8, 3), (13, 8.6, 13), bed),
                                    box((1, 8, 1), (15, 10, 3), "#body")], ctex, "#body"))
    # Station Bell: points up; the blockstate turns it.
    for state in ("off", "on"):
        btex = {"plate": B + "bell_plate", "bell": B + "bell_" + state}
        clapper = (7, 1.5, 7) if state == "off" else (6.5, 1.5, 7)
        bm("bell_" + state, model([box((3, 0, 3), (13, 2, 13), "#plate"), box((5, 2, 5), (11, 9, 11), "#bell"),
                                   box(clapper, (clapper[0] + 2, 3, clapper[2] + 2), "#plate")], btex, "#bell"))


def blockstates():
    states = ASSETS / "blockstates"
    write_json(states / "trolley_painter.json", {"variants": {"": {"model": ref("painter")}}})
    arms = [{"when": {d: "true"}, "apply": {"model": ref("rail_arm_" + d)}} for d in DIRS]
    marks = [{"when": {"sorted_" + d: "true"}, "apply": {"model": ref("sorter_mark_" + d)}} for d in DIRS]
    write_json(states / "colour_sorter.json", {"multipart": [{"apply": {"model": ref("sorter_core")}}] + arms + marks})
    write_json(states / "route_copier.json", {"variants": {"filled=false": {"model": ref("copier_empty")},
                                                          "filled=true": {"model": ref("copier_filled")}}})
    variants = {}
    for facing, rot in CALL_ROTATIONS.items():
        for powered in ("false", "true"):
            variants["facing=%s,powered=%s" % (facing, powered)] = dict(
                {"model": ref("bell_" + ("on" if powered == "true" else "off"))}, **rot)
    write_json(states / "station_bell.json", {"variants": variants})


BLOCK_IDS = {"trolley_painter": "painter", "colour_sorter": "sorter_item", "route_copier": "copier_empty", "station_bell": "bell_off"}


def items_and_loot():
    for bid, item_model in BLOCK_IDS.items():
        write_json(ASSETS / "models/item" / (bid + ".json"), {"parent": ref(item_model)})
        loot(bid)


# Frontier tier: no Bronze, Steel, Blazesteel or Thermal Mechanism; machines use the Andesite Mechanism or Create's Precision Mechanism.
RECIPES = {
    "trolley_painter": {"type": "minecraft:crafting_shapeless", "category": "misc",
                        "ingredients": [item("create:andesite_casing"), item("minecraft:brush"), item(MECH), item("create:iron_sheet")],
                        "result": {"count": 1, "id": lg("trolley_painter")}},
    "colour_sorter": {"type": "minecraft:crafting_shapeless", "category": "misc",
                      "ingredients": [item(lg("rail_switch")), item("minecraft:red_dye"), item("minecraft:blue_dye"),
                                      item("minecraft:yellow_dye"), item("create:precision_mechanism"), item("create:andesite_casing")],
                      "result": {"count": 1, "id": lg("colour_sorter")}},
    "route_copier": {"type": "minecraft:crafting_shapeless", "category": "misc",
                     "ingredients": [item(lg("route_card")), item("minecraft:paper"), item("create:andesite_casing"), item(MECH)],
                     "result": {"count": 1, "id": lg("route_copier")}},
    "station_bell": {"type": "minecraft:crafting_shapeless", "category": "misc",
                     "ingredients": [item("minecraft:bell"), item("create:iron_sheet"), item(MECH)],
                     "result": {"count": 1, "id": lg("station_bell")}},
}


def main():
    textures()
    models()
    blockstates()
    items_and_loot()
    for name, recipe in RECIPES.items():
        write_json(DATA / "recipe/crafting/trolley" / ("%s.json" % name), recipe)
    advancement("trolley_painting", "trolley_painter", ["trolley_painter", "colour_sorter"])
    advancement("trolley_signals", "station_bell", ["route_copier", "station_bell"])
    print("Wrote the Trolley Expansion chat 3 assets and data.")


if __name__ == "__main__":
    main()

#!/usr/bin/env python3
"""Trolley Expansion chat 7 (fluid detector + decor II): textures, models, blockstates, item models, loot tables, recipes
and the `trolley_platforms` / `trolley_fluid_watch` advancements of the Fluid Detector, Compressed Overhead Rail, Platform
Floor / Edge / Railing, Rail Cover, Wall Hatch and Trolley Display Stand (never hand-edit them; guide/systems/trolley.md
"Trolley Expansion chat 7").

Usage (from the repo root, needs Pillow):

    python3 tools/trolley/gen_trolley_x7.py

Reuses the chat 1 helpers (`gen_trolley_chat1.py`), the lamp tile of chat 2 (`gen_trolley_chat2.py`) and the advancement
helper of expansion chat 1 (`gen_trolley_x1.py`). Writes `textures/block/trolley/{fluid_*,compressed_*,platform_*,cover_*,
hatch_*,stand_*}`, `models/block/trolley/`, `blockstates/<id>.json`, `models/item/<id>.json`, `loot_table/blocks/<id>.json`,
`recipe/crafting/trolley/<id>.json` and `advancement/kinetic/{trolley_platforms,trolley_fluid_watch}.json`. Deterministic: a
rerun leaves `git status` clean. Lang keys are not written here (tools/lang_add.py once, then hand-edited).
"""

import sys
from pathlib import Path

HERE = Path(__file__).resolve().parent
sys.path.insert(0, str(HERE))
from gen_trolley_chat1 import (  # noqa: E402
    ASSETS, B, DATA, DIRS, MECH, RAIL_TEX, TEX_BLOCK, arm, bm, box, item, lg, loot, model, panel, part, ref, save, write_json)
from gen_trolley_chat2 import lamp  # noqa: E402
from gen_trolley_x1 import advancement, plates  # noqa: E402

HORIZONTAL = ["north", "east", "south", "west"]
YAW = {"north": 0, "east": 90, "south": 180, "west": 270}
YELLOW = (236, 196, 40, 255)
BLACK = (34, 34, 38, 255)

# Compressed Overhead Rail: beam colours, border, flange colours, flange border (a deep steel blue with a gold collar).
COMPRESSED = (((58, 74, 98), (146, 172, 204)), (26, 36, 52), ((202, 170, 70), (250, 226, 130)), (110, 84, 20))


def textures():
    # Fluid Detector: a blue-green lamp tile with a ring glyph.
    for state, colours, colour, seed in (("off", ((36, 70, 96), (110, 160, 190)), (60, 120, 160), 270),
                                         ("on", ((48, 92, 124), (140, 210, 240)), (110, 230, 255), 271)):
        save(lamp(colours, colour, seed, 3), TEX_BLOCK / ("fluid_%s.png" % state))
    # Compressed Overhead Rail.
    beam, border, flange, fborder = COMPRESSED
    save(panel(*beam, 272, border=border, stripes=4), TEX_BLOCK / "compressed_beam.png")
    save(panel(*flange, 273, border=fborder), TEX_BLOCK / "compressed_flange.png")
    save(panel(*beam, 274, border=border, rivets=True), TEX_BLOCK / "compressed_core.png")
    # Platform set: a deck with tactile dots; the edge has a yellow-and-black warning strip on its north side.
    floor = panel((92, 96, 102), (148, 152, 158), 275, border=(66, 70, 76))
    px = floor.load()
    for y in range(3, 16, 4):
        for x in range(3, 16, 4):
            px[x, y] = (186, 190, 196, 255)
    save(floor, TEX_BLOCK / "platform_floor.png")
    top = floor.copy()
    tp = top.load()
    for y in range(0, 3):
        for x in range(16):
            tp[x, y] = YELLOW if (x // 2 + y) % 2 == 0 else BLACK
    save(top, TEX_BLOCK / "platform_edge_top.png")
    side = panel((92, 96, 102), (148, 152, 158), 276, border=(66, 70, 76))
    sp = side.load()
    for y in range(0, 3):
        for x in range(16):
            sp[x, y] = YELLOW if (x // 2 + y) % 2 == 0 else BLACK
    save(side, TEX_BLOCK / "platform_edge_side.png")
    save(panel((44, 48, 54), (112, 118, 128), 277, border=(24, 26, 30), rivets=True), TEX_BLOCK / "platform_railing.png")
    # Rail Cover, Wall Hatch and Trolley Display Stand.
    save(panel((68, 76, 88), (150, 160, 176), 278, border=(32, 38, 48), rivets=True, stripes=4), TEX_BLOCK / "cover_casing.png")
    save(panel((60, 66, 76), (120, 128, 142), 279, border=(28, 32, 38), stripes=2), TEX_BLOCK / "cover_sleeve.png")
    save(panel((96, 98, 102), (166, 168, 174), 280, border=(60, 62, 66), rivets=True, stripes=8), TEX_BLOCK / "hatch_wall.png")
    save(panel((40, 56, 76), (96, 130, 170), 281, border=(20, 30, 44), rivets=True), TEX_BLOCK / "stand_base.png")
    save(panel((196, 164, 64), (250, 224, 128), 282, border=(110, 84, 20)), TEX_BLOCK / "stand_plate.png")


def models():
    # Fluid Detector (a control lamp like the Fill Detector's).
    for state in ("off", "on"):
        ctex = dict(RAIL_TEX, hub=B + "fluid_" + state)
        bm("control_fluid_" + state, model([box((3, 3, 3), (13, 13, 13), "#hub")], ctex, "#hub"))
    ctex = dict(RAIL_TEX, hub=B + "fluid_off")
    bm("control_fluid_item", model([box((3, 3, 3), (13, 13, 13), "#hub")] + arm("east") + arm("west"), ctex, "#hub"))
    # Compressed Overhead Rail (same geometry as the tier rails).
    tex = dict(beam=B + "compressed_beam", flange=B + "compressed_flange", core=B + "compressed_core")

    def tier_arm(d):
        return [part(d, (6, 6, 0), (10, 10, 5), "#beam", skip=("south",)), part(d, (5, 5, 0), (11, 11, 1), "#flange", skip=("south",))]

    for d in DIRS:
        bm("compressed_rail_arm_" + d, model(tier_arm(d), tex, "#beam"))
    bm("compressed_rail_core", model([box((5, 5, 5), (11, 11, 11), "#core")], tex, "#core"))
    bm("compressed_rail_item", model([box((5, 5, 5), (11, 11, 11), "#core")] + tier_arm("east") + tier_arm("west"), tex, "#core"))
    # Platform set.
    deck = {"north": "#floor", "east": "#floor", "south": "#floor", "west": "#floor", "up": "#floor", "down": "#floor"}
    bm("platform_floor", model([part("north", (0, 0, 0), (16, 16, 16), "#floor")], {"floor": B + "platform_floor"}, "#floor"))
    edge = dict(deck, up="#top", north="#side")
    bm("platform_edge", model([part("north", (0, 0, 0), (16, 16, 16), edge)],
                              {"floor": B + "platform_floor", "top": B + "platform_edge_top", "side": B + "platform_edge_side"}, "#floor"))
    rtex = {"bar": B + "platform_railing"}
    bm("platform_railing", model([part("north", (0, 12, 0), (16, 14, 2), "#bar"), part("north", (0, 0, 0), (2, 12, 2), "#bar"),
                                  part("north", (14, 0, 0), (16, 12, 2), "#bar"), part("north", (7, 0, 0.5), (9, 12, 1.5), "#bar"),
                                  part("north", (2, 6, 0.5), (14, 8, 1.5), "#bar")], rtex, "#bar"))
    # Rail Cover: a casing box with thick sleeves.
    ctex = dict(casing=B + "cover_casing", sleeve=B + "cover_sleeve")

    def cover_arm(d):
        return [part(d, (3, 3, 0), (13, 13, 3), "#sleeve", skip=("south",)), part(d, (4, 4, 3), (12, 12, 5), "#sleeve", skip=("south",))]

    bm("cover_core", model([box((3, 3, 3), (13, 13, 13), "#casing")], ctex, "#casing"))
    for d in DIRS:
        bm("cover_arm_" + d, model(cover_arm(d), ctex, "#casing"))
    bm("cover_item", model([box((3, 3, 3), (13, 13, 13), "#casing")] + cover_arm("east") + cover_arm("west"), ctex, "#casing"))
    # Wall Hatch: two piers and a lintel; the opening runs along z or x.
    htex = dict(RAIL_TEX, wall=B + "hatch_wall")
    bm("hatch_z", model([box((0, 0, 0), (2, 16, 16), "#wall"), box((14, 0, 0), (16, 16, 16), "#wall"),
                         box((2, 12, 0), (14, 16, 16), "#wall")], htex, "#wall"))
    bm("hatch_x", model([box((0, 0, 0), (16, 16, 2), "#wall"), box((0, 0, 14), (16, 16, 16), "#wall"),
                         box((0, 12, 2), (16, 16, 14), "#wall")], htex, "#wall"))
    bm("hatch_item", model([box((0, 0, 0), (2, 16, 16), "#wall"), box((14, 0, 0), (16, 16, 16), "#wall"),
                            box((2, 12, 0), (14, 16, 16), "#wall")] + arm("north") + arm("south"), htex, "#wall"))
    # Trolley Display Stand: base plate, column, top plate.
    stex = {"base": B + "stand_base", "plate": B + "stand_plate"}
    bm("display_stand", model([box((2, 0, 2), (14, 2, 14), "#base"), box((6, 2, 6), (10, 10, 10), "#base"),
                               box((3, 10, 3), (13, 12, 13), "#plate")], stex, "#base"))


def blockstates():
    states = ASSETS / "blockstates"
    arms = [{"when": {d: "true"}, "apply": {"model": ref("rail_arm_" + d)}} for d in DIRS]
    write_json(states / "fluid_detector.json", {"multipart": [
        {"when": {"lit": "false"}, "apply": {"model": ref("control_fluid_off")}},
        {"when": {"lit": "true"}, "apply": {"model": ref("control_fluid_on")}}] + arms})
    write_json(states / "compressed_overhead_rail.json", {"multipart": [{"apply": {"model": ref("compressed_rail_core")}}] + [
        {"when": {d: "true"}, "apply": {"model": ref("compressed_rail_arm_" + d)}} for d in DIRS]})
    write_json(states / "platform_floor.json", {"variants": {"": {"model": ref("platform_floor")}}})
    for bid in ("platform_edge", "platform_railing"):
        write_json(states / (bid + ".json"), {"variants": {
            "facing=" + d: ({"model": ref(bid)} if YAW[d] == 0 else {"model": ref(bid), "y": YAW[d]}) for d in HORIZONTAL}})
    write_json(states / "rail_cover.json", {"multipart": [{"apply": {"model": ref("cover_core")}}] + [
        {"when": {d: "true"}, "apply": {"model": ref("cover_arm_" + d)}} for d in DIRS]})
    write_json(states / "wall_hatch.json", {"multipart": [
        {"when": {"axis": "z"}, "apply": {"model": ref("hatch_z")}},
        {"when": {"axis": "x"}, "apply": {"model": ref("hatch_x")}}] + arms})
    write_json(states / "trolley_display_stand.json", {"variants": {"": {"model": ref("display_stand")}}})


BLOCK_ITEMS = {"fluid_detector": "control_fluid_item", "compressed_overhead_rail": "compressed_rail_item",
               "platform_floor": "platform_floor", "platform_edge": "platform_edge", "platform_railing": "platform_railing",
               "rail_cover": "cover_item", "wall_hatch": "hatch_item", "trolley_display_stand": "display_stand"}


def items_and_loot():
    for bid, item_model in BLOCK_ITEMS.items():
        write_json(ASSETS / "models/item" / (bid + ".json"), {"parent": ref(item_model)})
        loot(bid)


def shapeless(result, count, *ingredients):
    return {"type": "minecraft:crafting_shapeless", "category": "misc", "ingredients": [item(i) for i in ingredients],
            "result": {"count": count, "id": lg(result)}}


SHEET = item("create:iron_sheet")
# Frontier decor and the Fluid Detector (no Bronze, Steel or Thermal Mechanism); the Compressed Rail is Titanium + Thermal gated.
RECIPES = {
    "fluid_detector": shapeless("fluid_detector", 1, lg("fill_detector"), "create:fluid_pipe", MECH),
    "compressed_overhead_rail": {"type": "minecraft:crafting_shaped", "category": "misc", "pattern": ["PRP", "RTR", "PRP"],
                                 "key": {"P": plates("titanium"), "R": item(lg("titanium_overhead_rail")),
                                         "T": item(lg("thermal_mechanism"))},
                                 "result": {"count": 4, "id": lg("compressed_overhead_rail")}},
    "platform_floor": {"type": "minecraft:crafting_shaped", "category": "misc", "pattern": ["CC", "CI"],
                       "key": {"C": item("minecraft:smooth_stone"), "I": SHEET}, "result": {"count": 4, "id": lg("platform_floor")}},
    "platform_edge": shapeless("platform_edge", 2, lg("platform_floor"), lg("platform_floor"), "minecraft:yellow_dye"),
    "platform_railing": {"type": "minecraft:crafting_shaped", "category": "misc", "pattern": ["SSS", "S S"],
                         "key": {"S": SHEET}, "result": {"count": 3, "id": lg("platform_railing")}},
    "rail_cover": shapeless("rail_cover", 2, lg("overhead_rail"), "create:andesite_casing", "create:iron_sheet"),
    "wall_hatch": shapeless("wall_hatch", 2, lg("overhead_rail"), "create:andesite_casing", "minecraft:stone_bricks",
                            "minecraft:stone_bricks"),
    "trolley_display_stand": {"type": "minecraft:crafting_shaped", "category": "misc", "pattern": ["SSS", " A ", "SSS"],
                              "key": {"S": SHEET, "A": item("create:andesite_alloy")},
                              "result": {"count": 1, "id": lg("trolley_display_stand")}},
}


def main():
    textures()
    models()
    blockstates()
    items_and_loot()
    for name, recipe in RECIPES.items():
        write_json(DATA / "recipe/crafting/trolley" / ("%s.json" % name), recipe)
    advancement("trolley_platforms", "platform_edge", ["platform_floor", "platform_edge", "platform_railing", "rail_cover",
                                                       "wall_hatch", "trolley_display_stand"])
    advancement("trolley_fluid_watch", "fluid_detector", ["fluid_detector", "compressed_overhead_rail"])
    print("Wrote the Trolley Expansion chat 7 assets and data.")


if __name__ == "__main__":
    main()

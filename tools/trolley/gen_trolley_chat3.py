#!/usr/bin/env python3
"""Overhead Trolleys chat 3 (tiers and variants): textures, models, blockstates, item models, loot tables, recipes and the
`rail_tiers` advancement of the Bronze / Steel / Titanium / Blazesteel Overhead Rails, the Express / Cargo Crate / Compressed
Trolleys and the Sorting Yard (never hand-edit them; guide/systems/trolley.md).

Usage (from the repo root, needs Pillow):

    python3 tools/trolley/gen_trolley_chat3.py

Reuses the chat 1 helpers (`gen_trolley_chat1.py`). Writes `textures/block/trolley/*.png`, `textures/item/trolley/*.png`,
`models/block/trolley/`, `models/item/<id>.json`, `blockstates/<id>.json`, `loot_table/blocks/<id>.json`,
`recipe/crafting/trolley/<id>.json` and `advancement/kinetic/rail_tiers.json`. Deterministic: a rerun leaves `git status`
clean. Lang keys are not written here (tools/lang_add.py once, then hand-edited).
"""

import sys
from pathlib import Path

HERE = Path(__file__).resolve().parent
sys.path.insert(0, str(HERE))
from gen_trolley_chat1 import (  # noqa: E402
    ASSETS, B, DATA, DIRS, I, MECH, RAIL_TEX, TEX_BLOCK, TEX_ITEM, arm, bm, box, item, lg, loot, model, paint_band, panel, part, ref,
    save, tag, write_json)

# tier: (block id, beam colours, beam border, flange colours, flange border, plate tag metal, previous rail)
TIERS = {
    "bronze": ("bronze_overhead_rail", ((110, 62, 24), (212, 142, 72)), (60, 32, 10), ((160, 100, 50), (236, 180, 120)), (84, 48, 18)),
    "steel": ("steel_overhead_rail", ((74, 82, 96), (184, 194, 210)), (34, 40, 50), ((110, 118, 130), (206, 214, 226)), (50, 56, 66)),
    "titanium": ("titanium_overhead_rail", ((84, 100, 118), (192, 212, 230)), (38, 50, 64), ((130, 160, 190), (220, 236, 250)), (54, 72, 92)),
    "blazesteel": ("blazesteel_overhead_rail", ((116, 40, 22), (252, 156, 64)), (70, 18, 8), ((250, 190, 80), (255, 236, 150)), (130, 60, 16)),
    "cryosteel": ("cryosteel_overhead_rail", ((70, 120, 156), (186, 232, 250)), (28, 54, 78), ((176, 226, 248), (240, 252, 255)), (60, 104, 140)),
}
ORDER = ["overhead_rail"] + [t[0] for t in TIERS.values()]


def tier_tex(name):
    return dict(beam=B + "%s_beam" % name, flange=B + "%s_flange" % name, core=B + "%s_core" % name)


def tier_arm(name, d):
    return [part(d, (6, 6, 0), (10, 10, 5), "#beam", skip=("south",)), part(d, (5, 5, 0), (11, 11, 1), "#flange", skip=("south",))]


def textures():
    for n, (name, (bid, beam, border, flange, fborder)) in enumerate(TIERS.items()):
        save(panel(*beam, 50 + n, border=border, stripes=4), TEX_BLOCK / ("%s_beam.png" % name))
        save(panel(*flange, 60 + n, border=fborder), TEX_BLOCK / ("%s_flange.png" % name))
        save(panel(*beam, 70 + n, border=border, rivets=True), TEX_BLOCK / ("%s_core.png" % name))
    # Sorting Yard hub (violet) and the address marker on a sorted exit (white-green).
    save(panel((70, 52, 96), (170, 140, 206), 80, border=(34, 24, 50), rivets=True, stripes=4), TEX_BLOCK / "yard_hub.png")
    save(panel((40, 140, 90), (150, 236, 180), 81, border=(16, 70, 40)), TEX_BLOCK / "yard_mark.png")
    # Trolley variants: body, plate (wheels are the chat 1 texture).
    save(panel((170, 40, 36), (250, 120, 90), 82, border=(80, 16, 14), rivets=True), TEX_ITEM / "express_body.png")
    save(panel((200, 160, 60), (255, 226, 130), 83, border=(100, 76, 20), stripes=3), TEX_ITEM / "express_plate.png")
    save(panel((130, 92, 52), (206, 164, 108), 84, border=(70, 46, 22), rivets=True, stripes=5), TEX_ITEM / "crate_body.png")
    save(panel((62, 70, 82), (150, 160, 176), 85, border=(30, 34, 42), stripes=3), TEX_ITEM / "crate_plate.png")
    save(panel((54, 60, 72), (130, 142, 160), 86, border=(24, 28, 36), rivets=True, stripes=4), TEX_ITEM / "compressed_body.png")
    save(panel((90, 108, 128), (188, 210, 232), 87, border=(36, 48, 62), stripes=2), TEX_ITEM / "compressed_plate.png")


def models():
    for name in TIERS:
        tex = tier_tex(name)
        for d in DIRS:
            bm("%s_rail_arm_%s" % (name, d), model(tier_arm(name, d), tex, "#beam"))
        bm("%s_rail_core" % name, model([box((5, 5, 5), (11, 11, 11), "#core")], tex, "#core"))
        bm("%s_rail_item" % name, model([box((5, 5, 5), (11, 11, 11), "#core")] + tier_arm(name, "east") + tier_arm(name, "west"),
                                        tex, "#core"))
    # Sorting Yard: a hub and a collar on each exit that has an address.
    ytex = dict(RAIL_TEX, hub=B + "yard_hub", mark=B + "yard_mark")
    bm("yard_core", model([box((3, 3, 3), (13, 13, 13), "#hub")], ytex, "#hub"))
    for d in DIRS:
        bm("yard_mark_" + d, model([part(d, (4.5, 4.5, 2.2), (11.5, 11.5, 3.2), "#mark", skip=("south",))], ytex, "#mark"))
    bm("yard_item", model([box((3, 3, 3), (13, 13, 13), "#hub")] + arm("north") + arm("south") + arm("east")
                          + [part("east", (4.5, 4.5, 2.2), (11.5, 11.5, 3.2), "#mark", skip=("south",))], ytex, "#hub"))
    # Trolley variants: the chat 1 shape with a different body.
    display = {
        "gui": {"rotation": [30, 225, 0], "translation": [0, 1, 0], "scale": [0.8, 0.8, 0.8]},
        "ground": {"rotation": [0, 0, 0], "translation": [0, 0, 0], "scale": [1, 1, 1]},
        "fixed": {"rotation": [0, 90, 0], "translation": [0, 0, 0], "scale": [0.8, 0.8, 0.8]},
        "thirdperson_righthand": {"rotation": [75, 45, 0], "translation": [0, 2.5, 0], "scale": [0.5, 0.5, 0.5]},
        "firstperson_righthand": {"rotation": [0, 45, 0], "translation": [0, 3, 0], "scale": [0.55, 0.55, 0.55]},
        "firstperson_lefthand": {"rotation": [0, 225, 0], "translation": [0, 3, 0], "scale": [0.55, 0.55, 0.55]},
    }
    variants = {  # id: (texture prefix, body box (from, to))
        "express_trolley": ("express", ((5, 5, 2), (11, 10, 14))),
        "cargo_crate_trolley": ("crate", ((3, 2, 2), (13, 10, 14))),
        "compressed_trolley": ("compressed", ((2.5, 1, 2), (13.5, 10, 14))),
    }
    for vid, (prefix, (lo, hi)) in variants.items():
        ttex = {"body": I + prefix + "_body", "plate": I + prefix + "_plate", "wheel": I + "trolley_wheel", "particle": I + prefix + "_body",
                "paint": I + "trolley_paint"}
        elements = [
            box(lo, hi, "#body"),
            paint_band(lo, hi),
            box((4.5, 9, 4), (6, 15, 12), "#plate"),
            box((10, 9, 4), (11.5, 15, 12), "#plate"),
            box((3.5, 12, 4.5), (4.5, 15, 7), "#wheel"),
            box((3.5, 12, 9), (4.5, 15, 11.5), "#wheel"),
            box((11.5, 12, 4.5), (12.5, 15, 7), "#wheel"),
            box((11.5, 12, 9), (12.5, 15, 11.5), "#wheel"),
        ]
        write_json(ASSETS / "models/item" / (vid + ".json"),
                   {"parent": "minecraft:block/block", "textures": ttex, "elements": elements, "display": display})


def blockstates():
    states = ASSETS / "blockstates"
    for name, (bid, *_rest) in TIERS.items():
        arms = [{"when": {d: "true"}, "apply": {"model": ref("%s_rail_arm_%s" % (name, d))}} for d in DIRS]
        write_json(states / (bid + ".json"), {"multipart": [{"apply": {"model": ref(name + "_rail_core")}}] + arms})
    arms = [{"when": {d: "true"}, "apply": {"model": ref("rail_arm_" + d)}} for d in DIRS]
    marks = [{"when": {"sorted_" + d: "true"}, "apply": {"model": ref("yard_mark_" + d)}} for d in DIRS]
    write_json(states / "sorting_yard.json", {"multipart": [{"apply": {"model": ref("yard_core")}}] + arms + marks})


def items_and_loot():
    for name, (bid, *_rest) in TIERS.items():
        write_json(ASSETS / "models/item" / (bid + ".json"), {"parent": ref(name + "_rail_item")})
        loot(bid)
    write_json(ASSETS / "models/item/sorting_yard.json", {"parent": ref("yard_item")})
    loot("sorting_yard")


def plates(metal):
    return tag("createevenmorerecipes:gated/plates/" + metal)


def upgrade(new, old, metal, mechanism="thermal_mechanism"):
    """4 rails of the next tier: 4 rails of the one below, 4 plates of the new metal around a Thermal Mechanism (Cryo Mechanism for Cryosteel)."""
    return {"type": "minecraft:crafting_shaped", "category": "misc", "pattern": ["PRP", "RTR", "PRP"],
            "key": {"P": plates(metal), "R": item(lg(old)), "T": item(lg(mechanism))},
            "result": {"count": 4, "id": lg(new)}}


RECIPES = {
    "bronze_overhead_rail": upgrade("bronze_overhead_rail", "overhead_rail", "bronze"),
    "steel_overhead_rail": upgrade("steel_overhead_rail", "bronze_overhead_rail", "steel"),
    "titanium_overhead_rail": upgrade("titanium_overhead_rail", "steel_overhead_rail", "titanium"),
    "blazesteel_overhead_rail": upgrade("blazesteel_overhead_rail", "titanium_overhead_rail", "blazesteel"),
    "cryosteel_overhead_rail": upgrade("cryosteel_overhead_rail", "blazesteel_overhead_rail", "cryosteel", "cryo_mechanism"),
    "express_trolley": {"type": "minecraft:crafting_shapeless", "category": "misc",
                        "ingredients": [item(lg("trolley")), plates("bronze"), plates("bronze"), item(lg("thermal_mechanism")),
                                        item("create:shaft")],
                        "result": {"count": 1, "id": lg("express_trolley")}},
    "cargo_crate_trolley": {"type": "minecraft:crafting_shapeless", "category": "misc",
                            "ingredients": [item(lg("trolley")), plates("steel"), plates("steel"), item(lg("thermal_mechanism")),
                                            item("create:cardboard_block"), item("create:cardboard_block")],
                            "result": {"count": 1, "id": lg("cargo_crate_trolley")}},
    "compressed_trolley": {"type": "minecraft:crafting_shaped", "category": "misc", "pattern": ["TPT", "PMP", "TPT"],
                           "key": {"T": item(lg("trolley")), "P": plates("titanium"), "M": item(lg("thermal_mechanism"))},
                           "result": {"count": 1, "id": lg("compressed_trolley")}},
    "sorting_yard": {"type": "minecraft:crafting_shapeless", "category": "misc",
                     "ingredients": [item(lg("rail_switch")), item("create:package_filter"), item("create:precision_mechanism"),
                                     item("create:andesite_casing")],
                     "result": {"count": 1, "id": lg("sorting_yard")}},
}


def advancement():
    items = ORDER[1:] + ["express_trolley", "cargo_crate_trolley", "compressed_trolley", "sorting_yard"]
    write_json(DATA / "advancement/kinetic/rail_tiers.json", {
        "display": {
            "icon": {"id": lg("steel_overhead_rail")},
            "title": {"translate": "advancements.createevenmorerecipes.kinetic.rail_tiers.title"},
            "description": {"translate": "advancements.createevenmorerecipes.kinetic.rail_tiers.description"},
            "frame": "task", "show_toast": True, "announce_to_chat": True, "hidden": False,
        },
        "parent": lg("kinetic/rail_control"),
        "criteria": {i: {"trigger": "minecraft:inventory_changed", "conditions": {"items": [{"items": lg(i)}]}} for i in items},
        "requirements": [items],
    })


def main():
    textures()
    models()
    blockstates()
    items_and_loot()
    for name, recipe in RECIPES.items():
        write_json(DATA / "recipe/crafting/trolley" / ("%s.json" % name), recipe)
    advancement()
    print("Wrote the Overhead Trolleys chat 3 assets and data.")


if __name__ == "__main__":
    main()

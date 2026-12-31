#!/usr/bin/env python3
"""Fast Travel chat 3 (ropeways): textures, models, blockstates, loot, recipes, tags, advancements and lang of the Drive
Station, the Support Tower and the four carriers (never hand-edit them; guide/systems/fast-travel.md).

Usage (from the repo root, needs Pillow):  python3 tools/travel/gen_travel_chat3.py
Deterministic: a rerun leaves `git status` clean. Numbers in the lang text come from CarrierTier, Ropeways and
RopewayDriveBlockEntity.
"""

import sys
from pathlib import Path

sys.path.insert(0, str(Path(__file__).resolve().parents[1]))
sys.path.insert(0, str(Path(__file__).resolve().parent))
from genlib import (ASSETS, MOD, block_item, box, lang, loot, ref, save_texture, shapeless, tag, tooltip,  # noqa: E402
                    write_json, write_model)
from gen_travel_chat1 import advancement, panel, tex  # noqa: E402

BLOCKS = ("ropeway_drive_station", "support_tower")
CARRIERS = {"chairlift": ((150, 108, 40), (226, 184, 86)), "gondola": ((134, 40, 34), (208, 84, 68)),
            "cargo_bucket": ((74, 80, 90), (150, 158, 170)), "express_gondola": ((92, 110, 140), (196, 214, 238))}


def textures():
    for n, (name, (dark, light)) in enumerate(CARRIERS.items()):
        save_texture("block/travel/" + name, panel(dark, light, 320 + n, tuple(c // 2 for c in dark)))
    save_texture("block/travel/sheave", panel((150, 104, 40), (232, 192, 96), 324, (90, 60, 24)))


def model(name, textures_, elements):
    return {"parent": "minecraft:block/block", "textures": dict(textures_, particle=next(iter(textures_.values()))),
            "elements": elements}


def carrier_elements(name):
    """16 units = 2 blocks in the world: the cable runs along the top, the riders sit at the bottom."""
    iron = "#iron"
    hanger = [box((7, 14, 6), (9, 16, 10), iron), box((7.5, 12, 7.5), (8.5, 14, 8.5), iron)]
    if name == "chairlift":
        return hanger + [box((7.5, 8, 4), (8.5, 12, 5), iron), box((3, 11, 4), (13, 12, 5), iron),
                         box((3, 3, 3), (4, 12, 4), iron), box((12, 3, 3), (13, 12, 4), iron),
                         box((3, 2, 3), (13, 3, 10), "#body"), box((3, 3, 3), (13, 9, 4), "#body")]
    if name == "cargo_bucket":
        return hanger + [box((3, 11, 7.5), (13, 12, 8.5), iron), box((3, 6, 7.5), (4, 11, 8.5), iron),
                         box((12, 6, 7.5), (13, 11, 8.5), iron), box((3, 1, 4), (13, 2, 12), "#body"),
                         box((3, 2, 4), (4, 7, 12), "#body"), box((12, 2, 4), (13, 7, 12), "#body"),
                         box((4, 2, 4), (12, 7, 5), "#body"), box((4, 2, 11), (12, 7, 12), "#body")]
    cabin = [box((1, 0, 1), (15, 1, 15), "#body"), box((1, 12, 1), (15, 13, 15), "#body"),
             box((7, 13, 7), (9, 14, 9), iron), box((1, 1, 1), (15, 4, 2), "#body"),
             box((1, 1, 14), (15, 4, 15), "#body"), box((1, 1, 2), (2, 4, 14), "#body"),
             box((14, 1, 2), (15, 4, 14), "#body")]
    cabin += [box((x, 4, z), (x + 1, 12, z + 1), iron) for x in (1, 14) for z in (1, 14)]
    if name == "express_gondola":
        cabin += [box((3, 13, 3), (13, 14, 4), "#body"), box((3, 13, 12), (13, 14, 13), "#body")]
    return hanger + cabin


def models():
    for name in CARRIERS:
        write_model("item/" + name, model(name, {"body": tex(name), "iron": tex("iron")}, carrier_elements(name)))

    write_model("block/ropeway_drive_station/block", model("ropeway_drive_station",
                {"wood": tex("winch"), "iron": tex("iron"), "wheel": tex("sheave")},
                [box((1, 0, 1), (15, 4, 15), "#wood"), box((1, 4, 1), (4, 12, 15), "#iron"),
                 box((12, 4, 1), (15, 12, 15), "#iron"), box((4, 12, 4), (12, 13, 12), "#iron"),
                 box((1, 13, 1), (15, 16, 15), "#wheel")]))
    block_item("ropeway_drive_station")
    write_json(ASSETS / "blockstates/ropeway_drive_station.json", {"variants": {
        "facing=%s" % side: {"model": ref("block/ropeway_drive_station/block"), **({"y": y} if y else {})}
        for side, y in (("north", 0), ("east", 90), ("south", 180), ("west", 270))}})

    # The cable runs through the block's centre, over the sheave.
    write_model("block/support_tower/block", model("support_tower", {"iron": tex("iron"), "wheel": tex("sheave")},
                [box((3, 0, 3), (13, 2, 13), "#iron"), box((6, 2, 6), (10, 6, 10), "#iron"),
                 box((2, 5, 7), (14, 6, 9), "#iron"), box((7, 6, 5), (9, 7.5, 11), "#wheel"),
                 box((5, 6, 7), (6, 11, 9), "#iron"), box((10, 6, 7), (11, 11, 9), "#iron")]))
    block_item("support_tower")
    write_json(ASSETS / "blockstates/support_tower.json",
               {"variants": {"": {"model": ref("block/support_tower/block")}}})
    for block in BLOCKS:
        loot(block)


def recipes():
    mech, brass = "create:precision_mechanism", "create:brass_sheet"
    titanium = "#%s:gated/plates/titanium" % MOD
    base = "crafting/travel/"
    shapeless(base + "ropeway_drive_station", [mech, "create:brass_casing", "create:large_cogwheel", "rope_cable"],
              "ropeway_drive_station")
    shapeless(base + "support_tower", [mech, "cable_anchor", "cable_anchor", "create:metal_girder"], "support_tower", 2)
    shapeless(base + "chairlift", [mech, brass, "minecraft:leather", "minecraft:chain"], "chairlift", 2)
    shapeless(base + "gondola", ["chairlift", brass, brass, "minecraft:glass"], "gondola")
    shapeless(base + "cargo_bucket", [mech, "create:iron_sheet", "create:iron_sheet", "minecraft:chain"],
              "cargo_bucket", 2)
    shapeless(base + "express_gondola", ["gondola", titanium, titanium, "thermal_mechanism"], "express_gondola")


TEXT = "createevenmorerecipes.ropeway."


def lang_entries():
    entries = {"item.%s.%s" % (MOD, i): n for i, n in (
        ("chairlift", "Chairlift"), ("gondola", "Gondola"), ("cargo_bucket", "Cargo Bucket"),
        ("express_gondola", "Express Gondola"))}
    entries.update({"block.%s.%s" % (MOD, i): n for i, n in (
        ("ropeway_drive_station", "Ropeway Drive Station"), ("support_tower", "Support Tower"))})
    entries.update({
        "entity.%s.ropeway_car" % MOD: "Ropeway Car",
        TEXT + "no_line": "No line: place it beside the end Support Tower of a cable.",
        TEXT + "no_cars": "No carriers hung. R-Click with one.",
        TEXT + "cargo_only": "Cargo Buckets carry items, not riders.",
        TEXT + "needs_steel": "The Express Gondola needs Steel Zipline Cable on every span.",
        TEXT + "stopped": "The ropeway is not turning (16 RPM or more).",
        TEXT + "waiting": "Waiting for the next car, stay by the tower.",
        TEXT + "one_type": "A ropeway runs one kind of carrier.",
        TEXT + "full": "The line has no room for another carrier.",
        TEXT + "hung": "Carriers on the line: %s.",
        TEXT + "goggles_line": "Line: %s towers, %s blocks.",
        TEXT + "goggles_cars": "%s x %s",
        "advancements.%s.kinetic.ropeways.title" % MOD: "Going Up",
        "advancements.%s.kinetic.ropeways.description" % MOD: "Make a Ropeway Drive Station",
        "advancements.%s.kinetic.express_ropeway.title" % MOD: "Summit Express",
        "advancements.%s.kinetic.express_ropeway.description" % MOD: "Make an Express Gondola",
    })
    info = "createevenmorerecipes.info.travel."
    entries.update({
        info + "ropeway_drive_station": "Place it beside the end Support Tower of a cable line and turn its shaft (16 RPM "
                                        "or more, stress 8). Hang carriers on it with R-Click (16, one per 4 blocks of "
                                        "loop): they circle the line at RPM / 64 blocks per tick. R-Click with an empty "
                                        "hand to board the next car; sneak-click takes everything back.",
        info + "support_tower": "A Cable Anchor that can carry a ropeway: every point of the line must be one (up to 33, 65 on a "
                                "Compressed Drive Station). "
                                "String them with rope or steel cable. R-Click a tower with an empty hand to board; in the "
                                "middle of a line you go the way you look. Sneak off to leave a car early.",
        info + "chairlift": "A seat for one rider, up to half a block per tick.",
        info + "gondola": "A cabin for four riders, up to 0.6 blocks per tick.",
        info + "cargo_bucket": "Carries items from the Drive Station (funnel them into it) to any inventory beside the far "
                               "tower, up to 0.75 blocks per tick. A redstone signal on the station stops loading.",
        info + "express_gondola": "A cabin for four riders, up to 1.5 blocks per tick. Every span needs Steel Zipline Cable.",
    })
    for item, summary, pairs in (
            ("block.%s.ropeway_drive_station", "Runs a ropeway.", (("R-Click with a carrier", "Hang it."),
                                                                 ("R-Click", "Board."), ("Sneak R-Click", "Take down."))),
            ("block.%s.support_tower", "Carries a ropeway cable.", (("R-Click", "Board."),
                                                                  ("Sneak R-Click", "Take the cables down."))),
            ("item.%s.chairlift", "Ropeway seat for one.", (("R-Click a Drive Station", "Hang it."),)),
            ("item.%s.gondola", "Ropeway cabin for four.", (("R-Click a Drive Station", "Hang it."),)),
            ("item.%s.cargo_bucket", "Ropeway item carrier.", (("R-Click a Drive Station", "Hang it."),)),
            ("item.%s.express_gondola", "Fast cabin for four.", (("R-Click a Drive Station", "Hang it on steel cable."),))):
        entries.update(tooltip(item % MOD, summary, *pairs))
    return entries


def main():
    textures()
    models()
    recipes()
    tag("minecraft:block/mineable/pickaxe", list(BLOCKS))
    advancement("ropeways", "ziplines", "ropeway_drive_station", ["ropeway_drive_station"])
    advancement("express_ropeway", "ropeways", "express_gondola", ["express_gondola"])
    lang(lang_entries())
    print("Wrote the Fast Travel chat 3 assets and data.")


if __name__ == "__main__":
    main()

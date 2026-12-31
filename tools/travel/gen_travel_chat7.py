#!/usr/bin/env python3
"""Fast Travel chat 7 (deeper lines): textures, models, blockstates, loot, recipes, tags, advancements and lang of the Rider
Switch, Tandem Seat, Cable Junction, Ropeway Mid-Station and Compressed Ropeway Drive Station (never hand-edit them;
guide/systems/fast-travel.md). The Tandem Seat's place in `item/rider_seats` is written by gen_travel_chat1.py.

Usage (from the repo root, needs Pillow):  python3 tools/travel/gen_travel_chat7.py
Deterministic: a rerun leaves `git status` clean. Numbers in the lang text come from SeatTier, Journeys, CableJunctionBlock,
CompressedRopewayDriveBlock and Ropeways.
"""

import sys
from pathlib import Path

sys.path.insert(0, str(Path(__file__).resolve().parents[1]))
sys.path.insert(0, str(Path(__file__).resolve().parent))
from genlib import (ASSETS, MOD, block_item, box, lang, loot, ref, save_texture, shapeless, tag, tooltip,  # noqa: E402
                    write_json, write_model)
from gen_travel_chat1 import advancement, panel, tex  # noqa: E402

BLOCKS = ("rider_switch", "cable_junction", "ropeway_mid_station", "compressed_ropeway_drive_station")


def textures():
    save_texture("block/travel/switch", panel((150, 96, 30), (236, 182, 76), 370, (84, 50, 14)))
    save_texture("block/travel/junction", panel((92, 40, 104), (178, 112, 196), 371, (48, 18, 56)))
    save_texture("block/travel/mid_station", panel((40, 110, 70), (96, 190, 128), 372, (18, 58, 34)))
    save_texture("block/travel/compressed_drive", panel((74, 46, 30), (140, 96, 64), 373, (34, 20, 12)))
    save_texture("block/travel/tandem_seat", panel((96, 40, 52), (170, 80, 96), 374, (48, 18, 26)))


def seat():
    """Like the single seats (gen_travel_chat1), but twice as wide."""
    elements = [box((-4, 6, 3), (20, 8, 13), "#seat"), box((-4, 8, 11), (20, 14, 13), "#seat"),
                box((-4, 8, 7), (-3, 30, 9), "#strap"), box((19, 8, 7), (20, 30, 9), "#strap"),
                box((-4, 29, 7), (20, 30, 9), "#strap"), box((5, 30, 6), (11, 32, 10), "#brass")]
    write_model("item/tandem_seat", {
        "textures": {"seat": tex("tandem_seat"), "strap": tex("strap"), "brass": tex("brass"),
                     "particle": tex("tandem_seat")},
        "elements": elements,
        "display": {
            "gui": {"rotation": [30, 225, 0], "translation": [0, -3, 0], "scale": [0.36, 0.36, 0.36]},
            "ground": {"scale": [0.25, 0.25, 0.25]},
            "fixed": {"translation": [0, -3, 0], "scale": [0.36, 0.36, 0.36]},
            "thirdperson_righthand": {"rotation": [75, 45, 0], "scale": [0.25, 0.25, 0.25]},
            "firstperson_righthand": {"rotation": [0, 45, 0], "scale": [0.25, 0.25, 0.25]}}})


def block_model(name, textures_, elements):
    textures_ = dict(textures_, particle=next(iter(textures_.values())))
    write_model("block/%s/block" % name, {"parent": "minecraft:block/block", "textures": textures_, "elements": elements})
    block_item(name)
    loot(name)


def facing_states(name, sides):
    write_json(ASSETS / ("blockstates/%s.json" % name), {"variants": {
        "facing=%s" % side: {"model": ref("block/%s/block" % name), **turn} for side, turn in sides.items()}})


def models():
    seat()
    # A rail junction: the same arms as the Boarding Station's, round a brass hub with an arrow plate on top.
    write_model("block/rider_switch/block", {
        "parent": "minecraft:block/block",
        "textures": {"body": tex("switch"), "brass": tex("brass"), "particle": tex("switch")},
        "elements": [box((4, 4, 4), (12, 12, 12), "#body"), box((6, 12, 6), (10, 13, 10), "#brass"),
                     box((7, 13, 3), (9, 14, 13), "#brass"), box((3, 13, 7), (13, 14, 9), "#brass")]})
    block_item("rider_switch")
    loot("rider_switch")
    arms = [{"when": {d: "true"}, "apply": {"model": ref("block/boarding_station/arm"), "uvlock": True, **turn}}
            for d, turn in (("north", {}), ("east", {"y": 90}), ("south", {"y": 180}), ("west", {"y": 270}),
                            ("up", {"x": 270}), ("down", {"x": 90}))]
    write_json(ASSETS / "blockstates/rider_switch.json",
               {"multipart": [{"apply": {"model": ref("block/rider_switch/block")}}] + arms})

    # Drawn for facing=up; the cables meet at the block's centre.
    block_model("cable_junction", {"iron": tex("iron"), "hub": tex("junction")},
                [box((3, 0, 3), (13, 2, 13), "#iron"), box((7, 2, 7), (9, 6, 9), "#iron"),
                 box((5, 6, 5), (11, 10, 11), "#hub"), box((3, 7, 7), (13, 9, 9), "#iron"),
                 box((7, 7, 3), (9, 9, 13), "#iron"), box((7, 10, 7), (9, 12, 9), "#iron")])
    facing_states("cable_junction", {"up": {}, "down": {"x": 180}, "north": {"x": 90}, "south": {"x": 90, "y": 180},
                                     "east": {"x": 90, "y": 90}, "west": {"x": 90, "y": 270}})

    block_model("ropeway_mid_station", {"iron": tex("iron"), "deck": tex("mid_station"), "wheel": tex("sheave")},
                [box((1, 0, 1), (15, 3, 15), "#deck"), box((6, 3, 6), (10, 6, 10), "#iron"),
                 box((2, 5, 7), (14, 6, 9), "#iron"), box((7, 6, 5), (9, 7.5, 11), "#wheel"),
                 box((5, 6, 7), (6, 11, 9), "#iron"), box((10, 6, 7), (11, 11, 9), "#iron")])
    write_json(ASSETS / "blockstates/ropeway_mid_station.json",
               {"variants": {"": {"model": ref("block/ropeway_mid_station/block")}}})

    block_model("compressed_ropeway_drive_station",
                {"wood": tex("compressed_drive"), "iron": tex("iron"), "wheel": tex("sheave")},
                [box((0, 0, 0), (16, 5, 16), "#wood"), box((0, 5, 0), (4, 12, 16), "#iron"),
                 box((12, 5, 0), (16, 12, 16), "#iron"), box((4, 12, 3), (12, 13, 13), "#iron"),
                 box((0, 13, 0), (16, 16, 16), "#wheel")])
    facing_states("compressed_ropeway_drive_station",
                  {side: ({"y": y} if y else {}) for side, y in (("north", 0), ("east", 90), ("south", 180), ("west", 270))})


def recipes():
    base = "crafting/travel/"
    steel = "#%s:gated/plates/steel" % MOD
    andesite, mech, brass = "andesite_mechanism", "create:precision_mechanism", "create:brass_sheet"
    shapeless(base + "rider_switch", ["overhead_rail", andesite, "create:andesite_casing", "minecraft:lever"],
              "rider_switch", 2)
    shapeless(base + "tandem_seat", ["trolley_seat", "trolley_seat", "create:iron_sheet", "minecraft:leather"],
              "tandem_seat")
    shapeless(base + "cable_junction", ["cable_anchor", "cable_anchor", andesite, "create:iron_sheet"], "cable_junction")
    shapeless(base + "ropeway_mid_station", ["support_tower", mech, brass, "minecraft:lever"], "ropeway_mid_station")
    shapeless(base + "compressed_ropeway_drive_station",
              ["ropeway_drive_station", "ropeway_drive_station", "thermal_mechanism", steel, steel],
              "compressed_ropeway_drive_station")


def lang_entries():
    entries = {"item.%s.tandem_seat" % MOD: "Tandem Seat"}
    entries.update({"block.%s.%s" % (MOD, i): n for i, n in (
        ("rider_switch", "Rider Switch"), ("cable_junction", "Cable Junction"),
        ("ropeway_mid_station", "Ropeway Mid-Station"),
        ("compressed_ropeway_drive_station", "Compressed Ropeway Drive Station"))})
    travel = "createevenmorerecipes.travel."
    entries.update({
        travel + "switch_ahead": "Rider Switch ahead: look the way you want to go.",
        travel + "picker_row_change": "%s (%s m, changes: %s)",
        travel + "changing": "Changing lines.",
        travel + "walk_there": "That station is only a short walk away.",
        "createevenmorerecipes.zipline.junction_ahead": "Cable Junction ahead: look at the cable you want.",
        "advancements.%s.kinetic.rider_switch.title" % MOD: "Your Own Way",
        "advancements.%s.kinetic.rider_switch.description" % MOD: "Make a Rider Switch or a Cable Junction",
        "advancements.%s.kinetic.compressed_ropeway.title" % MOD: "Mass Transit",
        "advancements.%s.kinetic.compressed_ropeway.description" % MOD: "Make a Compressed Ropeway Drive Station",
    })
    info = "createevenmorerecipes.info.travel."
    entries.update({
        info + "rider_switch": "A rail junction for riders. A free ride stops planning here: as your seat reaches it, look "
                               "down the branch you want and you carry on that way (never back). Rides to a chosen station "
                               "and trolleys pass straight through.",
        info + "tandem_seat": "A seat for two, up to 1.5 blocks per tick. When you set off, the nearest player within 4 "
                              "blocks rides along; with nobody there, an animal you hold on a lead does. It goes back to its "
                              "owner or station like any seat.",
        info + "cable_junction": "An anchor for up to 8 cables. A zipline rider pauses here and takes the cable closest to "
                                 "the way they look, never the one they came by. An Arrival Brake beside it ends the ride "
                                 "there instead. Parcels carry straight on.",
        info + "ropeway_mid_station": "A Support Tower in the middle of a ropeway: riders boarding elsewhere get off here, "
                                      "so a long line has stops. A redstone signal lets cars run through (checked when you "
                                      "board). Click it with an empty hand to board here.",
        info + "compressed_ropeway_drive_station": "A Drive Station for big lines: up to 32 carriers (one per 4 blocks of "
                                                   "loop) on up to 64 spans, stress 16. It works like the normal one.",
    })
    for item, summary, pairs in (
            ("item.%s.tandem_seat", "A seat for two.", (("R-Click on a rail", "Ride the way you look."),
                                                        ("R-Click on a Boarding Station", "Pick a destination."))),
            ("block.%s.rider_switch", "Riders choose their branch here.", (("Riding up to it", "Look where to go."),)),
            ("block.%s.cable_junction", "Holds up to 8 cables.", (("Riding up to it", "Look at the next cable."),
                                                                 ("Sneak R-Click", "Take the cables down."))),
            ("block.%s.ropeway_mid_station", "A stop along a ropeway.", (("R-Click", "Board."),
                                                                        ("When powered", "Cars run through."))),
            ("block.%s.compressed_ropeway_drive_station", "Runs a big ropeway.",
             (("R-Click with a carrier", "Hang it."), ("R-Click", "Board."), ("Sneak R-Click", "Take down.")))):
        entries.update(tooltip(item % MOD, summary, *pairs))
    return entries


def main():
    textures()
    models()
    recipes()
    tag("minecraft:block/mineable/pickaxe", list(BLOCKS))
    advancement("rider_switch", "rider_trolleys", "rider_switch", ["rider_switch", "cable_junction"])
    advancement("compressed_ropeway", "ropeways", "compressed_ropeway_drive_station", ["compressed_ropeway_drive_station"])
    lang(lang_entries())
    print("Wrote the Fast Travel chat 7 assets and data.")


if __name__ == "__main__":
    main()

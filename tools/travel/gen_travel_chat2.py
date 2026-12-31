#!/usr/bin/env python3
"""Fast Travel chat 2 (ziplines): textures, models, blockstates, loot, recipes, tags, advancements and lang of the Cable
Anchor, the two cables, the Powered Pulley, the Motorised Winch, the Arrival Brake and the Package Runner (never
hand-edit them; guide/systems/fast-travel.md).

Usage (from the repo root, needs Pillow):  python3 tools/travel/gen_travel_chat2.py
Deterministic: a rerun leaves `git status` clean. Numbers in the lang text come from CableMath, CableRoute,
PoweredPulleyItem and Ziplines.
"""

import sys
from pathlib import Path

sys.path.insert(0, str(Path(__file__).resolve().parents[1]))
sys.path.insert(0, str(Path(__file__).resolve().parent))
from genlib import (ASSETS, MOD, block_item, box, flat_item, loot, lang, ref, save_texture, shapeless, tag,  # noqa: E402
                    tooltip, write_json, write_model)
from gen_travel_chat1 import advancement, panel, tex  # noqa: E402
from PIL import Image  # noqa: E402

BLOCKS = ("cable_anchor", "motorised_winch", "arrival_brake", "package_runner")


def cable(dark, light, twist):
    """Tiles along u: diagonal strands."""
    img = Image.new("RGBA", (16, 16))
    for x in range(16):
        for y in range(16):
            img.putpixel((x, y), (light if (x + y // 2) % twist < twist // 2 else dark) + (255,))
    return img


def coil(dark, light):
    img = Image.new("RGBA", (16, 16), (0, 0, 0, 0))
    for x in range(16):
        for y in range(16):
            r = ((x - 7.5) ** 2 + (y - 7.5) ** 2) ** 0.5
            if 3 <= r <= 7:
                img.putpixel((x, y), (light if int(r * 1.3 + (x + y) / 3) % 2 else dark) + (255,))
    for n in range(4):
        img.putpixel((12 + n, 12 + n), dark + (255,))
    return img


def powered_pulley():
    img = Image.new("RGBA", (16, 16), (0, 0, 0, 0))
    brass, edge, iron, motor = (222, 178, 84), (110, 76, 30), (150, 154, 162), (58, 100, 90)
    for x in range(16):
        for y in range(16):
            r = ((x - 7.5) ** 2 + (y - 4) ** 2) ** 0.5
            if r <= 3.6:
                img.putpixel((x, y), (edge if r > 2.5 or r < 1 else brass) + (255,))
    for y in range(7, 12):
        for x in (6, 9):
            img.putpixel((x, y), iron + (255,))
    for x in range(3, 13):
        for y in range(11, 15):
            img.putpixel((x, y), (edge if x in (3, 12) or y in (11, 14) else motor) + (255,))
    return img


def textures():
    save_texture("block/travel/rope_cable", cable((112, 84, 46), (178, 142, 88), 6))
    save_texture("block/travel/steel_cable", cable((70, 76, 86), (168, 176, 188), 4))
    save_texture("block/travel/iron", panel((74, 76, 84), (158, 162, 172), 311, (40, 42, 48)))
    save_texture("block/travel/winch", panel((92, 64, 40), (168, 124, 76), 312, (48, 32, 20)))
    save_texture("block/travel/brake_pad", panel((124, 34, 28), (196, 70, 54), 313, (62, 16, 12)))
    save_texture("block/travel/runner", panel((138, 100, 56), (204, 164, 104), 314, (78, 52, 28)))
    save_texture("item/rope_cable", coil((112, 84, 46), (178, 142, 88)))
    save_texture("item/steel_zip_cable", coil((70, 76, 86), (168, 176, 188)))
    save_texture("item/powered_pulley", powered_pulley())


def block_model(name, textures_, elements):
    textures_ = dict(textures_, particle=next(iter(textures_.values())))
    write_model("block/%s/block" % name, {"parent": "minecraft:block/block", "textures": textures_, "elements": elements})
    block_item(name)
    loot(name)


def models():
    # Drawn for facing=up (on the floor): the eye's centre is the block's centre, where the cables attach.
    block_model("cable_anchor", {"iron": tex("iron")},
                [box((4, 0, 4), (12, 2, 12), "#iron"), box((7, 2, 7), (9, 6, 9), "#iron"),
                 box((5, 6, 7), (11, 8, 9), "#iron"), box((5, 8, 7), (7, 10, 9), "#iron"),
                 box((9, 8, 7), (11, 10, 9), "#iron"), box((5, 10, 7), (11, 11, 9), "#iron")])
    turns = {"up": {}, "down": {"x": 180}, "north": {"x": 90}, "south": {"x": 90, "y": 180},
             "east": {"x": 90, "y": 90}, "west": {"x": 90, "y": 270}}
    write_json(ASSETS / "blockstates/cable_anchor.json", {"variants": {
        "facing=%s" % side: {"model": ref("block/cable_anchor/block"), **turn} for side, turn in turns.items()}})

    # The shaft runs along z at facing north/south; the drum is the kinetic visual's shaft inside an open frame.
    block_model("motorised_winch", {"wood": tex("winch"), "iron": tex("iron")},
                [box((1, 0, 1), (15, 4, 15), "#wood"), box((1, 4, 1), (4, 14, 15), "#iron"),
                 box((12, 4, 1), (15, 14, 15), "#iron"), box((4, 12, 6), (12, 14, 10), "#wood")])
    write_json(ASSETS / "blockstates/motorised_winch.json", {"variants": {
        "facing=%s" % side: {"model": ref("block/motorised_winch/block"), **({"y": y} if y else {})}
        for side, y in (("north", 0), ("east", 90), ("south", 180), ("west", 270))}})

    block_model("arrival_brake", {"iron": tex("iron"), "pad": tex("brake_pad")},
                [box((2, 0, 2), (14, 5, 14), "#iron"), box((5, 5, 5), (11, 9, 11), "#iron"),
                 box((3, 9, 3), (13, 13, 13), "#pad")])
    block_model("package_runner", {"crate": tex("runner"), "iron": tex("iron")},
                [box((2, 0, 2), (14, 10, 14), "#crate"), box((4, 10, 7), (6, 15, 9), "#iron"),
                 box((10, 10, 7), (12, 15, 9), "#iron"), box((4, 14, 7), (12, 16, 9), "#iron")])
    for block in ("arrival_brake", "package_runner"):
        write_json(ASSETS / ("blockstates/%s.json" % block),
                   {"variants": {"": {"model": ref("block/%s/block" % block)}}})
    for item in ("rope_cable", "steel_zip_cable", "powered_pulley"):
        flat_item(item)


def recipes():
    mech = "andesite_mechanism"
    steel = "#%s:gated/plates/steel" % MOD
    base = "crafting/travel/"
    shapeless(base + "cable_anchor", [mech, "create:iron_sheet", "minecraft:iron_ingot"], "cable_anchor", 2)
    shapeless(base + "rope_cable", ["rope", "rope", "rope", "minecraft:iron_nugget"], "rope_cable", 4)
    shapeless(base + "steel_zip_cable", ["rope_cable", "rope_cable", steel, steel], "steel_zip_cable", 4)
    shapeless(base + "powered_pulley", ["zipline_pulley", "create:precision_mechanism", "create:cogwheel",
                                        "create:brass_sheet"], "powered_pulley")
    shapeless(base + "motorised_winch", [mech, "create:andesite_casing", "create:shaft", "rope"], "motorised_winch")
    shapeless(base + "arrival_brake", [mech, "create:iron_sheet", "minecraft:leather", "minecraft:redstone"],
              "arrival_brake")
    shapeless(base + "package_runner", [mech, "create:andesite_casing", "create:belt_connector", "rope"],
              "package_runner")


TEXT = "createevenmorerecipes.zipline."


def lang_entries():
    entries = {"item.%s.%s" % (MOD, i): n for i, n in (
        ("rope_cable", "Rope Cable"), ("steel_zip_cable", "Steel Zipline Cable"), ("powered_pulley", "Powered Pulley"))}
    entries.update({"block.%s.%s" % (MOD, i): n for i, n in (
        ("cable_anchor", "Cable Anchor"), ("motorised_winch", "Motorised Winch"), ("arrival_brake", "Arrival Brake"),
        ("package_runner", "Package Runner"))})
    entries.update({
        "entity.%s.zipline_ride" % MOD: "Zipline Ride",
        TEXT + "first": "Now click a second anchor (up to %s blocks away).",
        TEXT + "strung": "Cable strung (%s used).",
        TEXT + "linked": "Those anchors are already joined.",
        TEXT + "frame": "A cable cannot join a moving structure to anything outside it.",
        TEXT + "too_long": "Too far for this cable.",
        TEXT + "full": "An anchor has no room for another cable.",
        TEXT + "short": "This span needs %s cable.",
        TEXT + "blocked": "Something is in the way.",
        TEXT + "cut": "Cables taken down (%s returned).",
        TEXT + "links": "Cables: %s / %s. Sneak to take them down.",
        TEXT + "no_ride": "No cable runs down from here: add a Motorised Winch at the far end or use a Powered Pulley.",
        "advancements.%s.kinetic.ziplines.title" % MOD: "Line Rigger",
        "advancements.%s.kinetic.ziplines.description" % MOD: "Make a Cable Anchor",
        "advancements.%s.kinetic.parcel_lines.title" % MOD: "Air Mail",
        "advancements.%s.kinetic.parcel_lines.description" % MOD: "Make a Package Runner",
    })
    cable_text = ("Click one Cable Anchor, then another up to %s blocks away. One cable covers 8 blocks of the span, and comes "
                  "back when the line is taken down.%s")
    info = "createevenmorerecipes.info.travel."
    entries.update({
        info + "cable_anchor": "Cables run between anchors (4 per anchor). Click one with a Zipline Pulley to ride the cable "
                               "you are looking along. Gravity carries you if the cable drops at least 1 block in 32; the ride "
                               "carries on through further anchors. Sneak to let go. Sneak-click with an empty hand to take "
                               "the cables down.",
        info + "rope_cable": cable_text % (32, " Rides reach 1 block per tick."),
        info + "steel_zip_cable": cable_text % (96, " It sags less and rides reach 1.5 blocks per tick."),
        info + "powered_pulley": "A motorised pulley: rides any cable, uphill or level, at half a block per tick or faster. A "
                                 "worn Copper Backtank pays for the rides instead of its durability (100 per tank).",
        info + "motorised_winch": "Place it beside a Cable Anchor and turn its shaft (16 RPM or more): riders and parcels are "
                                  "hauled towards that anchor, even uphill, at RPM / 64 blocks per tick, up to 2.",
        info + "arrival_brake": "Place it beside the anchor where a ride ends. It slows the last 6 blocks, sets you down "
                                "safely and gives a redstone pulse. Without it a fast ride throws you onward.",
        info + "package_runner": "Place it beside a Cable Anchor. It sends one package a second down a cable that runs away "
                                 "(downhill, or towards a winch) to the next Package Runner or the end of the line. Arrivals "
                                 "wait in it for a funnel or your hand. A redstone signal holds it.",
    })
    for item, summary, pairs in (
            ("item.%s.rope_cable", "Strings a short zipline.", (("R-Click two anchors", "Join them."),)),
            ("item.%s.steel_zip_cable", "Strings a long zipline.", (("R-Click two anchors", "Join them."),)),
            ("item.%s.powered_pulley", "Rides cables, even uphill.", (("R-Click a Cable Anchor", "Ride the way you look."),)),
            ("block.%s.cable_anchor", "Holds up to 4 cables.", (("R-Click with a pulley", "Ride."),
                                                               ("Sneak R-Click", "Take the cables down."))),
            ("block.%s.motorised_winch", "Hauls riders to the anchor beside it.", (("When powered", "Allows uphill rides."),)),
            ("block.%s.arrival_brake", "Soft landings.", (("Beside the last anchor", "Slows and sets down riders."),)),
            ("block.%s.package_runner", "Parcels by cable.", (("Beside an anchor", "Sends and receives packages."),
                                                            ("When redstone powered", "Holds them.")))):
        entries.update(tooltip(item % MOD, summary, *pairs))
    return entries


def main():
    textures()
    models()
    recipes()
    tag("minecraft:block/mineable/pickaxe", list(BLOCKS))
    advancement("ziplines", "rider_trolleys", "cable_anchor", ["cable_anchor"])
    advancement("parcel_lines", "ziplines", "package_runner", ["package_runner"])
    lang(lang_entries())
    print("Wrote the Fast Travel chat 2 assets and data.")


if __name__ == "__main__":
    main()

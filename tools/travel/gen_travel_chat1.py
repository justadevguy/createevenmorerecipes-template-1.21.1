#!/usr/bin/env python3
"""Fast Travel chat 1 (rider seats): textures, models, blockstates, loot, recipes, tags, advancements and lang of the three
seats, the Boarding Station and the Rider Call Button (never hand-edit them; guide/systems/fast-travel.md).

Usage (from the repo root, needs Pillow):  python3 tools/travel/gen_travel_chat1.py
Deterministic: a rerun leaves `git status` clean. Numbers in the lang text come from SeatTier and
BoardingStationBlockEntity.CAPACITY.
"""

import random
import sys
from pathlib import Path

sys.path.insert(0, str(Path(__file__).resolve().parents[1]))
from genlib import (ASSETS, DATA, MOD, block_item, box, loot, lang, own_tag, ref, save_texture, shapeless, tag,  # noqa: E402
                    tooltip, write_json, write_model)
from PIL import Image  # noqa: E402

# Recipes that share a grid get their signature item back when this script exits (tools/recipe_variants.py).
sys.path.insert(0, str(Path(__file__).resolve().parents[1]))
import recipe_variants  # noqa: E402,F401

SEATS = {"trolley_seat": ((104, 72, 46), (156, 112, 72)),
         "express_seat": ((64, 72, 84), (150, 162, 178)),
         "titanium_seat": ((58, 100, 132), (158, 204, 234))}


def panel(dark, light, seed, border=None):
    rng = random.Random(seed)
    img = Image.new("RGBA", (16, 16))
    for x in range(16):
        for y in range(16):
            t = rng.random() * 0.5 + (0.3 if (x + y) % 7 == 0 else 0.15)
            c = tuple(int(d + (l - d) * t) for d, l in zip(dark, light))
            if border and (x in (0, 15) or y in (0, 15)):
                c = border
            img.putpixel((x, y), c + (255,))
    return img


def textures():
    for n, (seat, (dark, light)) in enumerate(SEATS.items()):
        save_texture("block/travel/" + seat, panel(dark, light, 300 + n, tuple(c // 2 for c in dark)))
    save_texture("block/travel/strap", panel((36, 36, 40), (90, 90, 98), 303))
    save_texture("block/travel/brass", panel((150, 112, 40), (232, 196, 96), 304, (92, 66, 24)))
    body = panel((40, 90, 72), (100, 170, 136), 305, (20, 48, 38))
    for x in range(4, 12):
        for y in (6, 9):
            body.putpixel((x, y), (240, 214, 90, 255))
    save_texture("block/travel/boarding", body)
    button = panel((120, 30, 30), (220, 80, 70), 306, (60, 14, 14))
    save_texture("block/travel/call_button", button)


def tex(name):
    return ref("block/travel/" + name)


def elements():
    """The seat hanging from the rail: plate, two straps up to a wheel carriage (y 32 = 1.5 blocks above the plate)."""
    return [box((2, 6, 3), (14, 8, 13), "#seat"), box((2, 8, 11), (14, 14, 13), "#seat"),
            box((2, 8, 7), (3, 30, 9), "#strap"), box((13, 8, 7), (14, 30, 9), "#strap"),
            box((2, 29, 7), (14, 30, 9), "#strap"), box((5, 30, 6), (11, 32, 10), "#brass")]


def seats():
    for seat in SEATS:
        write_model("item/" + seat, {
            "textures": {"seat": tex(seat), "strap": tex("strap"), "brass": tex("brass"), "particle": tex(seat)},
            "elements": elements(),
            "display": {
                "gui": {"rotation": [30, 225, 0], "translation": [0, -3, 0], "scale": [0.45, 0.45, 0.45]},
                "ground": {"scale": [0.25, 0.25, 0.25]},
                "fixed": {"translation": [0, -3, 0], "scale": [0.45, 0.45, 0.45]},
                "thirdperson_righthand": {"rotation": [75, 45, 0], "scale": [0.3, 0.3, 0.3]},
                "firstperson_righthand": {"rotation": [0, 45, 0], "scale": [0.3, 0.3, 0.3]}}})


def station_and_button():
    brass = tex("brass")
    core = [box((3, 3, 3), (13, 13, 13), "#body"), box((1, 13, 6), (15, 14, 10), "#brass")]
    textures_ = {"body": tex("boarding"), "brass": brass, "particle": tex("boarding")}
    write_model("block/boarding_station/block", {"parent": "minecraft:block/block", "textures": textures_, "elements": core})
    arms = []
    for direction, rotation in (("north", {}), ("east", {"y": 90}), ("south", {"y": 180}), ("west", {"y": 270}),
                                ("up", {"x": 270}), ("down", {"x": 90})):
        arms.append({"when": {direction: "true"},
                     "apply": {"model": ref("block/boarding_station/arm"), "uvlock": True, **rotation}})
    write_model("block/boarding_station/arm", {"textures": {"beam": tex("strap"), "particle": tex("strap")},
                                               "elements": [box((6, 6, 0), (10, 10, 3), "#beam")]})
    write_json(ASSETS / "blockstates/boarding_station.json",
               {"multipart": [{"apply": {"model": ref("block/boarding_station/block")}}] + arms})
    write_model("block/rider_call_button/block", {
        "parent": "minecraft:block/block",
        "textures": {"plate": tex("strap"), "cap": tex("call_button"), "particle": tex("strap")},
        # Drawn for facing=up (on the floor), rotated by the blockstate.
        "elements": [box((4, 0, 4), (12, 2, 12), "#plate"), box((6, 2, 6), (10, 3, 10), "#cap")]})
    turns = {"up": {}, "down": {"x": 180}, "north": {"x": 90}, "south": {"x": 90, "y": 180},
             "east": {"x": 90, "y": 90}, "west": {"x": 90, "y": 270}}
    write_json(ASSETS / "blockstates/rider_call_button.json", {"variants": {
        "facing=%s" % side: {"model": ref("block/rider_call_button/block"), **turn} for side, turn in turns.items()}})
    block_item("boarding_station")
    block_item("rider_call_button")
    for block in ("boarding_station", "rider_call_button"):
        loot(block)


def recipes():
    mech = "andesite_mechanism"
    base = "crafting/travel/"
    shapeless(base + "trolley_seat", [mech, "create:iron_sheet", "create:iron_sheet", "minecraft:leather", "minecraft:chain"],
              "trolley_seat")
    shapeless(base + "express_seat", ["trolley_seat", "#%s:gated/plates/steel" % MOD, "#%s:gated/plates/steel" % MOD,
                                      "thermal_mechanism"], "express_seat")
    shapeless(base + "titanium_seat", ["express_seat", "#%s:gated/plates/titanium" % MOD, "#%s:gated/plates/titanium" % MOD,
                                       "thermal_mechanism"], "titanium_seat")
    shapeless(base + "boarding_station", ["overhead_rail", "create:package_filter", mech, "create:andesite_casing"],
              "boarding_station")
    shapeless(base + "rider_call_button", ["create:iron_sheet", "minecraft:stone_button", "minecraft:redstone", mech],
              "rider_call_button")


def advancement(name, parent, icon, items):
    write_json(DATA / "advancement/kinetic" / (name + ".json"), {
        "display": {"icon": {"id": ref(icon)},
                    "title": {"translate": "advancements.%s.kinetic.%s.title" % (MOD, name)},
                    "description": {"translate": "advancements.%s.kinetic.%s.description" % (MOD, name)},
                    "frame": "task", "show_toast": True, "announce_to_chat": True, "hidden": False},
        "parent": ref("kinetic/" + parent),
        "criteria": {i: {"trigger": "minecraft:inventory_changed", "conditions": {"items": [{"items": ref(i)}]}} for i in items},
        "requirements": [items]})


TEXT = "createevenmorerecipes.travel."


def lang_entries():
    entries = {
        "item.%s.trolley_seat" % MOD: "Trolley Seat",
        "item.%s.express_seat" % MOD: "Express Seat",
        "item.%s.titanium_seat" % MOD: "Titanium Seat",
        "block.%s.boarding_station" % MOD: "Boarding Station",
        "block.%s.rider_call_button" % MOD: "Rider Call Button",
        "entity.%s.rider_seat" % MOD: "Rider Seat",
        "%s.display_source.departure_board" % MOD: "Departure Board",
        TEXT + "board.head": "%s - %s seats",
        TEXT + "board.last": "Last: %s",
        TEXT + "board.row": "> %s (%s m)",
        TEXT + "picker": "Depart from %s",
        TEXT + "picker_row": "%s (%s m)",
        TEXT + "goggle_name": "Station: %s",
        TEXT + "goggle_seats": "Spare seats: %s / %s",
        TEXT + "no_route": "No rail leads there.",
        TEXT + "no_power": "The line has no power: add a Drive Wheel or ride downhill.",
        TEXT + "no_seat": "You need a seat, and this station has none to lend.",
        TEXT + "no_destinations": "No other Boarding Station is on this line.",
        TEXT + "no_station": "Place the button next to a Boarding Station.",
        TEXT + "no_spare_seat": "No station on this line can send a seat.",
        TEXT + "seat_waiting": "A seat is already waiting here.",
        TEXT + "called": "A seat is on its way from %s.",
        TEXT + "stored": "Seat stored (%s / %s).",
        TEXT + "station_full": "The station's seat rack is full.",
        "advancements.%s.kinetic.rider_trolleys.title" % MOD: "All Aboard",
        "advancements.%s.kinetic.rider_trolleys.description" % MOD: "Hang a seat under an Overhead Rail",
        "advancements.%s.kinetic.express_riders.title" % MOD: "Express Passenger",
        "advancements.%s.kinetic.express_riders.description" % MOD: "Get a faster rider seat",
    }
    info = "createevenmorerecipes.info.travel."
    seat_text = ("A seat that hangs under an Overhead Rail, up to %s blocks per tick (the slowest rail on the way also caps it). "
                 "Click a rail to ride the way you look, or a Boarding Station to pick a destination. Needs a Drive Wheel on the "
                 "line, or a downhill route. Sneak to get off; sneak-click a station to leave the seat there.")
    for seat, speed in (("trolley_seat", 1), ("express_seat", 2), ("titanium_seat", 4)):
        entries[info + seat] = seat_text % speed
    entries[info + "boarding_station"] = (
        "A rail part you board at. Put a Package Filter on top to name it. Click it with an empty hand or a seat to pick a "
        "destination on the same line. It keeps 8 spare seats to lend (sneak-click with a seat to store one, empty hand to take "
        "one). A Display Link reads it as a departure board. Trolleys pass through it. Stations within 10 blocks of each "
        "other are an interchange: the picker offers destinations on their lines too (up to 3 changes).")
    entries[info + "rider_call_button"] = (
        "Place it next to a Boarding Station. Pressing it sends an empty seat over from the nearest station that has a spare one.")
    for seat, summary in (("trolley_seat", "Ride the Overhead Rail."), ("express_seat", "A faster rider seat."),
                          ("titanium_seat", "The fastest rider seat.")):
        entries.update(tooltip("item.%s.%s" % (MOD, seat), summary, ("R-Click on a rail", "Ride the way you look."),
                               ("R-Click on a Boarding Station", "Pick a destination.")))
    entries.update(tooltip("block.%s.boarding_station" % MOD, "Board rider seats here.",
                           ("R-Click", "Pick a destination."), ("Sneak R-Click with a seat", "Store it for others.")))
    entries.update(tooltip("block.%s.rider_call_button" % MOD, "Calls a spare seat to the station beside it.",
                           ("R-Click", "Call a seat.")))
    return entries


def main():
    textures()
    seats()
    station_and_button()
    recipes()
    tag("minecraft:block/mineable/pickaxe", ["boarding_station", "rider_call_button"])
    own_tag("item/rider_seats", list(SEATS) + ["tandem_seat"])  # the Tandem Seat comes from gen_travel_chat7.py
    advancement("rider_trolleys", "overhead_line", "trolley_seat", ["trolley_seat"])
    advancement("express_riders", "rider_trolleys", "express_seat", ["express_seat", "titanium_seat"])
    lang(lang_entries())
    print("Wrote the Fast Travel chat 1 assets and data.")


if __name__ == "__main__":
    main()

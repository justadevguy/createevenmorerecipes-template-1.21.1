#!/usr/bin/env python3
"""Fast Travel chat 11 (network and stations): models, textures, blockstates, loot, recipes, tags, advancements and lang of
the Route Map Table, Waypoint Signpost, tickets, Turnstile and Station Announcer (never hand-edit them;
guide/systems/fast-travel.md). The station decor blocks come from tools/decor/gen_decor.py.

Usage (from the repo root, needs Pillow):  python3 tools/travel/gen_travel_chat11.py
Deterministic: a rerun leaves `git status` clean. Numbers in the lang text come from StationAnnouncerBlock,
TurnstileBlock, WaypointSignpostBlock and Journeys.
"""

import sys
from pathlib import Path

from PIL import Image, ImageDraw

sys.path.insert(0, str(Path(__file__).resolve().parents[1]))
sys.path.insert(0, str(Path(__file__).resolve().parent))
import genlib as g  # noqa: E402
from gen_travel_chat1 import advancement  # noqa: E402

# Recipes that share a grid get their signature item back when this script exits (tools/recipe_variants.py).
sys.path.insert(0, str(Path(__file__).resolve().parents[1]))
import recipe_variants  # noqa: E402,F401

OUTLINE = (38, 34, 34, 255)
PAPER = (232, 217, 174, 255)
WOOD = "minecraft:block/spruce_planks"
POST = "minecraft:block/stripped_oak_log"
BOARD = "minecraft:block/oak_planks"
IRON = "minecraft:block/iron_block"
BRASS = "create:block/brass_block"
COPPER = "minecraft:block/copper_block"
RED = "minecraft:block/red_concrete"
GREEN = "minecraft:block/lime_concrete"
DARK = "minecraft:block/blackstone"
FACINGS = (("north", 0), ("east", 90), ("south", 180), ("west", 270))


def icon():
    img = Image.new("RGBA", (16, 16), (0, 0, 0, 0))
    return img, ImageDraw.Draw(img)


def ticket(punched):
    img, d = icon()
    d.rectangle([2, 4, 13, 11], fill=PAPER, outline=OUTLINE)
    d.line([(4, 6), (10, 6)], fill=(150, 90, 60, 255))
    d.line([(4, 8), (8, 8)], fill=(150, 90, 60, 255))
    if punched:
        d.ellipse([10, 8, 12, 10], fill=(0, 0, 0, 0), outline=OUTLINE)
    return img


def season_pass():
    img, d = icon()
    d.rectangle([2, 3, 13, 12], fill=(200, 150, 58, 255), outline=OUTLINE)
    d.rectangle([3, 4, 12, 5], fill=(242, 204, 104, 255))
    d.rectangle([4, 7, 7, 10], fill=(60, 123, 214, 255), outline=OUTLINE)
    d.line([(9, 8), (11, 8)], fill=OUTLINE)
    d.line([(9, 10), (11, 10)], fill=OUTLINE)
    return img


def punch():
    img, d = icon()
    d.line([(2, 14), (8, 8)], fill=(146, 100, 60, 255), width=2)
    d.line([(6, 15), (10, 9)], fill=(96, 62, 36, 255), width=2)
    d.line([(8, 8), (13, 3)], fill=(216, 220, 226, 255), width=2)
    d.line([(10, 9), (14, 6)], fill=(150, 154, 162, 255), width=2)
    d.ellipse([11, 2, 13, 4], fill=OUTLINE)
    return img


def model(block, name, textures, elements):
    textures = dict(textures, particle=list(textures.values())[0])
    g.write_model("block/%s/%s" % (block, name), {"parent": "minecraft:block/block", "textures": textures,
                                                 "elements": elements})


def turned(block, name, facing, angle):
    state = {"model": "%s:block/%s/%s" % (g.MOD, block, name)}
    if angle:
        state["y"] = angle
    return state


def map_table():
    elements = [g.box((1, 0, 1), (4, 11, 4), "#wood"), g.box((12, 0, 1), (15, 11, 4), "#wood"),
                g.box((1, 0, 12), (4, 11, 15), "#wood"), g.box((12, 0, 12), (15, 11, 15), "#wood"),
                g.box((0, 11, 0), (16, 13, 16), "#wood"),
                g.box((1, 13, 1), (15, 13.5, 15), "#paper"), g.box((3, 13.5, 7), (13, 14, 8), "#line"),
                g.box((8, 13.5, 4), (9, 14, 12), "#line"), g.box((2, 13.5, 6), (4, 14.5, 9), "#stop"),
                g.box((12, 13.5, 6), (14, 14.5, 9), "#stop")]
    model("route_map_table", "block", {"wood": WOOD, "paper": "minecraft:block/birch_planks", "line": RED, "stop": BRASS},
          elements)
    g.write_json(g.ASSETS / "blockstates/route_map_table.json",
                 {"variants": {"": {"model": "%s:block/route_map_table/block" % g.MOD}}})


def signpost():
    model("waypoint_signpost", "block", {"post": POST, "board": BOARD, "cap": BRASS}, [
        g.box((7, 0, 7), (9, 9, 9), "#post"), g.box((1, 9, 7), (15, 15, 9), "#board"),
        g.box((7, 15, 7), (9, 16, 9), "#cap")])
    g.write_json(g.ASSETS / "blockstates/waypoint_signpost.json", {"variants": {
        "facing=%s" % side: turned("waypoint_signpost", "block", side, angle) for side, angle in FACINGS}})


def turnstile():
    posts = [g.box((0, 0, 6), (2, 16, 10), "#post"), g.box((14, 0, 6), (16, 16, 10), "#post"),
             g.box((0, 16, 6), (2, 17, 10), "#cap"), g.box((14, 16, 6), (16, 17, 10), "#cap")]
    bars = [g.box((2, y, 7), (14, y + 1.5, 9), "#bar") for y in (4, 9, 14)]
    arms = [g.box((2, y, 9), (3.5, y + 1.5, 16), "#bar") for y in (4, 9, 14)]
    for name, extra, cap in (("closed", bars, RED), ("open", arms, GREEN)):
        model("turnstile", name, {"post": IRON, "bar": BRASS, "cap": cap}, posts + extra)
    g.write_json(g.ASSETS / "blockstates/turnstile.json", {"variants": {
        "facing=%s,open=%s" % (side, str(opened).lower()): turned("turnstile", "open" if opened else "closed", side, angle)
        for side, angle in FACINGS for opened in (False, True)}})


def announcer():
    model("station_announcer", "block", {"body": COPPER, "horn": BRASS, "base": DARK}, [
        g.box((4, 0, 4), (12, 2, 12), "#base"), g.box((7, 2, 7), (9, 8, 9), "#base"),
        g.box((5, 8, 7), (11, 13, 11), "#body"), g.box((4, 7, 5), (12, 14, 7), "#horn"),
        g.box((3, 6, 3), (13, 15, 5), "#horn")])
    g.write_json(g.ASSETS / "blockstates/station_announcer.json", {"variants": {
        "facing=%s,powered=%s" % (side, str(on).lower()): turned("station_announcer", "block", side, angle)
        for side, angle in FACINGS for on in (False, True)}})


def recipes():
    base = "crafting/travel/"
    andesite, precision = "andesite_mechanism", "create:precision_mechanism"
    g.shapeless(base + "route_map_table",
                [andesite, "create:andesite_casing", "minecraft:map", "minecraft:paper", "#minecraft:planks"],
                "route_map_table")
    g.shaped(base + "waypoint_signpost", ["PPP", " A ", " S "],
             {"P": "#minecraft:planks", "A": "create:andesite_alloy", "S": "minecraft:stick"}, "waypoint_signpost", count=2)
    g.shapeless(base + "ticket", ["minecraft:paper", "minecraft:paper", "minecraft:paper"], "ticket", count=8)
    g.shapeless(base + "ticket_punch", [andesite, "create:iron_sheet", "create:iron_sheet", "minecraft:iron_nugget"],
                "ticket_punch")
    g.shapeless(base + "season_pass", [precision, "#c:plates/brass", "#c:plates/brass", "minecraft:paper"], "season_pass")
    g.shapeless(base + "turnstile",
                [andesite, "create:andesite_casing", "minecraft:iron_bars", "create:iron_sheet"], "turnstile")
    g.shapeless(base + "station_announcer",
                [andesite, "minecraft:note_block", "create:copper_sheet", "minecraft:redstone"], "station_announcer")


def lang():
    mod = g.MOD
    text = "createevenmorerecipes.station."
    info = "createevenmorerecipes.info.travel."
    blocks = {
        "route_map_table": ("Route Map Table", "A map of the lines around it.", ("R-Click", "Show the map."),
            "Place it within 10 blocks of a Boarding Station and click it for a north-up map of every station you can reach "
            "from there, coloured by line changes (up to 48)."),
        "waypoint_signpost": ("Waypoint Signpost", "Shows the way to other posts.", ("R-Click", "List the nearest posts."),
            "R-Click it with a named Name Tag to name it. Click it with an empty hand to list the 6 nearest other named posts "
            "with their direction and distance."),
        "turnstile": ("Turnstile", "A gate for ticket holders.", ("R-Click with a pass", "Open it for 2 seconds."),
            "Too high to jump. A punched ticket (used up) or a punched Season Pass opens it for 2 seconds. R-Click it with a "
            "Ticket Punch to accept only that punch's line (an unnamed punch accepts any). A redstone signal holds it open; "
            "a comparator reads 15 while open."),
        "station_announcer": ("Station Announcer", "Calls out arrivals.", ("Trolley or rider arrives beside it", "Announce it."),
            "Announces to everyone within 16 blocks on a redstone pulse, or when a trolley or rider arrives at a rail part "
            "beside it. It names the Boarding Station beside it, or says what you wrote on a Name Tag."),
    }
    items = {
        "ticket": ("Ticket", "Blank.", ("Hold in off hand, use a Ticket Punch", "Punch the stack."),
            "Punch it with a Ticket Punch, then use it on a Turnstile."),
        "punched_ticket": ("Punched Ticket", "One ride.", ("R-Click a Turnstile", "Pay your way."),
            "Opens a Turnstile once. It carries the line of the Ticket Punch that stamped it."),
        "season_pass": ("Season Pass", "Rides for ever.", ("R-Click a Turnstile", "Pass through."),
            "A pass that is never used up. Stamp it with a Ticket Punch (in the other hand) before it works."),
        "ticket_punch": ("Ticket Punch", "Stamps tickets and passes.", ("Use with a ticket in the other hand", "Punch it."),
            "Stamps the Tickets or Season Pass in your other hand. Rename it on an anvil to make a line: its tickets only "
            "open Turnstiles set to that line, or set to any."),
    }
    entries = {}
    for kind, table in (("block", blocks), ("item", items)):
        for name, (title, summary, pair, detail) in table.items():
            key = "%s.%s.%s" % (kind, mod, name)
            entries[key] = title
            entries.update(g.tooltip(key, summary, pair))
            entries[info + name] = detail
    entries.update({
        text + "no_station": "No Boarding Station within %s blocks.",
        text + "map": "Route Map",
        text + "map_row": "%s m by rail, %s changes",
        text + "no_posts": "No other named signposts yet.",
        text + "posts": "Signposts:",
        text + "post_row": "- %s: %s m %s",
        text + "nothing_to_punch": "Hold a Ticket or Season Pass in your other hand.",
        text + "unpunched": "Not punched yet.",
        text + "any_line": "Valid on any line.",
        text + "line": "Line: %s",
        text + "gate_any": "This Turnstile now accepts any line.",
        text + "gate_line": "This Turnstile now accepts line %s.",
        text + "wrong_line": "This Turnstile only accepts line %s.",
        text + "need_ticket": "You need a punched ticket.",
        text + "arriving_at": "Now arriving at %s.",
        text + "arriving": "Now arriving.",
        text + "goggle_post": "Signpost: %s",
        text + "goggle_post_blank": "Unnamed signpost",
        text + "goggle_line": "Accepts line: %s",
        text + "goggle_line_blank": "Accepts any line",
        text + "goggle_message": "Message: %s",
        text + "goggle_message_blank": "Announces the station beside it",
        "advancements.%s.kinetic.wayfinding.title" % mod: "Wayfinding",
        "advancements.%s.kinetic.wayfinding.description" % mod: "Make a Route Map Table or a Waypoint Signpost",
        "advancements.%s.kinetic.fare_please.title" % mod: "Fare, Please",
        "advancements.%s.kinetic.fare_please.description" % mod: "Make a Ticket Punch or a Turnstile",
    })
    compass = {"n": "north", "ne": "north-east", "e": "east", "se": "south-east", "s": "south", "sw": "south-west",
               "w": "west", "nw": "north-west"}
    for key, word in compass.items():
        entries[text + "compass." + key] = word
    g.lang(entries)


def main():
    for name, img in (("ticket", ticket(False)), ("punched_ticket", ticket(True)), ("season_pass", season_pass()),
                      ("ticket_punch", punch())):
        g.save_texture("item/" + name, img)
        g.flat_item(name)
    map_table()
    signpost()
    turnstile()
    announcer()
    for block, variant in (("route_map_table", "block"), ("waypoint_signpost", "block"), ("turnstile", "closed"),
                           ("station_announcer", "block")):
        g.block_item(block, "%s:block/%s/%s" % (g.MOD, block, variant))
        g.loot(block)
    g.tag("minecraft:block/mineable/pickaxe", ["turnstile", "station_announcer"])
    g.tag("minecraft:block/mineable/axe", ["route_map_table", "waypoint_signpost"])
    recipes()
    advancement("wayfinding", "rider_trolleys", "waypoint_signpost", ["route_map_table", "waypoint_signpost"])
    advancement("fare_please", "wayfinding", "ticket_punch", ["ticket_punch", "turnstile"])
    lang()
    print("Wrote the Fast Travel chat 11 assets and data.")


if __name__ == "__main__":
    main()

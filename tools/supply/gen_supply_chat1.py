#!/usr/bin/env python3
"""Generates Supply Chain chat 1's assets and data (never hand-edit them): Fluid Stock Link, Fluid Marker, the fluid
stand-in's item model, Dispensing Tap, Tank Farm Board, their recipes, loot, the `fluid_network` advancement, the
mineable tags and lang keys.

Usage (from the repo root, needs Pillow and Create's jar in the Gradle cache):

    python3 tools/supply/gen_supply_chat1.py
"""

import sys
from pathlib import Path

from PIL import Image

TOOLS = Path(__file__).resolve().parents[1]
sys.path[:0] = [str(TOOLS), str(TOOLS / "logistics2")]
import genlib as g  # noqa: E402
from gen_logistics2_chat1 import gen_link  # noqa: E402

# Recipes that share a grid get their signature item back when this script exits (tools/recipe_variants.py).
sys.path.insert(0, str(Path(__file__).resolve().parents[1]))
import recipe_variants  # noqa: E402,F401

MOD = g.MOD
ID = "%s:" % MOD
TEAL = [(0.0, (8, 34, 48)), (0.5, (30, 118, 132)), (1.0, (140, 232, 228))]
COPPER = [(0.0, (60, 30, 18)), (0.5, (168, 98, 66)), (1.0, (244, 186, 150))]
DARK = [(0.0, (10, 12, 16)), (0.6, (38, 46, 56)), (1.0, (84, 100, 116))]


def textures():
    casing = g.create_texture("block/copper_casing")
    g.save_texture("block/dispensing_tap/body", g.recolour(casing, COPPER))
    g.save_texture("block/dispensing_tap/trim", g.recolour(casing, TEAL))
    g.save_texture("block/tank_farm_board/frame", g.recolour(casing, COPPER))
    screen = g.recolour(casing, DARK)
    px = screen.load()
    # Three fluid bars on the screen: water, lava and a third, at different fills.
    for x, top, colour in ((3, 6, (64, 128, 232, 255)), (7, 3, (232, 120, 40, 255)), (11, 9, (120, 210, 110, 255))):
        for y in range(2, 14):
            for dx in range(3):
                px[x + dx, y] = colour if y >= top else (16, 20, 26, 255)
    g.save_texture("block/tank_farm_board/screen", screen)

    # Marker: a tag with a drop on it.
    img = Image.new("RGBA", (16, 16))
    px = img.load()
    for y in range(3, 14):
        for x in range(4, 13):
            edge = x in (4, 12) or y in (3, 13)
            px[x, y] = (96, 64, 30, 255) if edge else (222, 196, 140, 255)
    for x, y in ((8, 6), (7, 7), (8, 7), (9, 7), (7, 8), (8, 8), (9, 8), (7, 9), (8, 9), (9, 9), (8, 10)):
        px[x, y] = (56, 132, 224, 255)
    px[8, 4] = (60, 40, 20, 255)
    g.save_texture("item/fluid_marker", img)


def tap():
    t = {"body": ID + "block/dispensing_tap/body", "trim": ID + "block/dispensing_tap/trim",
         "particle": ID + "block/dispensing_tap/body"}
    g.write_model("block/dispensing_tap/block", {"parent": "minecraft:block/block", "textures": t, "elements": [
        g.box((3, 0, 3), (13, 2, 13), "#body"),
        g.box((6, 2, 9), (10, 14, 13), "#body"),
        g.box((6, 10, 4), (10, 13, 9), "#trim"),
        g.box((7, 8, 4), (9, 10, 6), "#trim"),
        g.box((5, 14, 8), (11, 15, 14), "#trim"),
    ]})
    g.facing_blockstate("dispensing_tap")
    g.block_item("dispensing_tap")


def board():
    t = {"frame": ID + "block/tank_farm_board/frame", "screen": ID + "block/tank_farm_board/screen",
         "particle": ID + "block/tank_farm_board/frame"}
    faces = {f: "#frame" for f in ("north", "east", "south", "west", "up", "down")}
    g.write_model("block/tank_farm_board/block", {"parent": "minecraft:block/block", "textures": t, "elements": [
        g.box((0, 1, 14), (16, 15, 16), faces),
        g.box((1, 2, 13), (15, 14, 14), dict(faces, north="#screen"), uv={"north": [1, 1, 15, 15]}),
    ]})
    g.facing_blockstate("tank_farm_board")
    g.block_item("tank_farm_board")


def recipes():
    def craft(name, ingredients):
        g.shapeless("crafting/supply/%s" % name, ingredients, name)

    craft("fluid_stock_link", ["create:stock_link", "create:fluid_pipe", "logistics_mechanism"])
    craft("fluid_marker", ["minecraft:paper", "create:electron_tube"])
    craft("dispensing_tap", ["create:copper_casing", "create:fluid_pipe", "create:electron_tube", "logistics_mechanism"])
    craft("tank_farm_board", ["create:copper_casing", "create:display_board", "create:electron_tube",
                              "logistics_mechanism"])


def advancement():
    names = ["fluid_stock_link", "dispensing_tap", "tank_farm_board"]
    g.write_json(g.DATA / "advancement/kinetic/fluid_network.json", {
        "display": {
            "icon": {"id": ID + "fluid_stock_link"},
            "title": {"translate": "advancements.%s.kinetic.fluid_network.title" % MOD},
            "description": {"translate": "advancements.%s.kinetic.fluid_network.description" % MOD},
            "frame": "task", "show_toast": True, "announce_to_chat": True, "hidden": False},
        "parent": ID + "kinetic/liquid_logistics",
        "criteria": {n: {"trigger": "minecraft:inventory_changed",
                         "conditions": {"items": [{"items": ID + n}]}} for n in names},
        "requirements": [names]})


LANG = {
    "block.%s.fluid_stock_link" % MOD: "Fluid Stock Link",
    "block.%s.dispensing_tap" % MOD: "Dispensing Tap",
    "block.%s.tank_farm_board" % MOD: "Tank Farm Board",
    "item.%s.fluid_stock_link" % MOD: "Fluid Stock Link",
    "item.%s.fluid_marker" % MOD: "Fluid Marker",
    "item.%s.fluid_stock" % MOD: "Fluid",
    "tooltip.%s.fluid_stock" % MOD: "Fluid in the network's tanks (amounts in buckets)",
    "tooltip.%s.fluid_marker" % MOD: "Right-click a tank (or hold a container in the other hand) to choose a fluid",
    "createevenmorerecipes.fluid_marker.name": "%s (%s)",
    "createevenmorerecipes.fluid_marker.set": "Marked: %s",
    "createevenmorerecipes.dispensing_tap.set": "Tap set to %s",
    "createevenmorerecipes.dispensing_tap.cleared": "Tap filter cleared",
    "createevenmorerecipes.dispensing_tap.empty": "No fluid on this network",
    "createevenmorerecipes.dispensing_tap.pick": "Several fluids: set the tap with a Fluid Marker",
    "createevenmorerecipes.dispensing_tap.none": "Not enough of that fluid, or the container can't take it",
    "createevenmorerecipes.tank_farm_board.line": "%s: %s / %s",
    "createevenmorerecipes.tank_farm_board.none": "No fluid on this network",
    "advancements.%s.kinetic.fluid_network.title" % MOD: "Liquid Assets",
    "advancements.%s.kinetic.fluid_network.description" % MOD: "Put your tanks on the logistics network",
    "createevenmorerecipes.info.supply.fluid_stock_link":
        "Place on a Fluid Packager that is on a tank. The tank joins the network as fluid stock: order it in buckets "
        "from a Stock Keeper (1 B a click, 10 B with Ctrl, 16 B with Shift) and the packager fills its empty Canisters.",
    "createevenmorerecipes.info.supply.fluid_marker":
        "Right-click a tank, or hold a filled container in the other hand, to mark a fluid. Put it in a Factory Gauge to "
        "keep that fluid stocked (amounts in buckets; a restocker on a Fluid Packager or Tank Port fills its tank), or "
        "use it on a Dispensing Tap.",
    "createevenmorerecipes.info.supply.dispensing_tap":
        "Tune to a network, then right-click with a Canister or bucket to fill it straight from the network's tanks. "
        "Mark it with a Fluid Marker to fix the fluid.",
    "createevenmorerecipes.info.supply.tank_farm_board":
        "Tune to a network: lists every fluid its Fluid Stock Links report, on goggles, right-click and Display Links. "
        "A comparator reads how full the tanks are.",
}
LANG.update(g.tooltip("block.%s.fluid_stock_link" % MOD, "Puts the _tank_ behind a Fluid Packager on the network as "
                      "_fluid stock_.", ("On a Fluid Packager", "Tuned like a Stock Link. Orders are packed into the "
                                         "packager's _empty Canisters_.")))
LANG.update(g.tooltip("block.%s.dispensing_tap" % MOD, "Fills your _container_ from the network's tanks.",
                      ("When right-clicked", "With a Canister or bucket: fills it. With a _Fluid Marker_: sets the "
                       "fluid.")))
LANG.update(g.tooltip("block.%s.tank_farm_board" % MOD, "Shows _every fluid_ the network holds.",
                      ("When right-clicked", "Lists the totals. A comparator reads the fill level.")))


def main():
    textures()
    gen_link("fluid_stock_link", {"dark": (8, 34, 48), "light": (140, 232, 228), "item": "fluid_stock_link"})
    tap()
    board()
    g.flat_item("fluid_marker")
    g.write_json(g.ASSETS / "models/item/fluid_stock.json", {"parent": "builtin/entity", "gui_light": "front"})
    for name in ("fluid_stock_link", "dispensing_tap", "tank_farm_board"):
        g.loot(name)
    g.tag("minecraft:block/mineable/pickaxe", ["fluid_stock_link", "dispensing_tap", "tank_farm_board"])
    recipes()
    advancement()
    g.lang(LANG)
    print("Wrote the Supply Chain chat 1 assets and data.")


if __name__ == "__main__":
    main()

#!/usr/bin/env python3
"""Generates Supply Chain chat 4's assets and data (never hand-edit them): Stock Alarm Panel, Order Scheduler and
Network Remote (textures, models, recipes, loot, the `control_centre` advancement, mineable tags, lang keys).

Usage (from the repo root, needs Pillow and Create's jar in the Gradle cache):

    python3 tools/supply/gen_supply_chat4.py
"""

import sys
from pathlib import Path

from PIL import Image

TOOLS = Path(__file__).resolve().parents[1]
sys.path.insert(0, str(TOOLS))
import genlib as g  # noqa: E402

# Recipes that share a grid get their signature item back when this script exits (tools/recipe_variants.py).
sys.path.insert(0, str(Path(__file__).resolve().parents[1]))
import recipe_variants  # noqa: E402,F401

MOD = g.MOD
ID = "%s:" % MOD
BRASS = [(0.0, (62, 44, 16)), (0.5, (188, 142, 62)), (1.0, (252, 224, 140))]
DARK = [(0.0, (10, 12, 16)), (0.6, (38, 46, 56)), (1.0, (84, 100, 116))]


def rect(px, x0, y0, x1, y1, colour):
    for y in range(y0, y1):
        for x in range(x0, x1):
            px[x, y] = colour


def textures():
    casing = g.create_texture("block/copper_casing")
    body = g.recolour(casing, BRASS)
    for name in ("stock_alarm_panel", "order_scheduler"):
        g.save_texture("block/%s/body" % name, body)

    face = g.recolour(casing, DARK)
    px = face.load()
    for x, colour in ((3, (232, 76, 60, 255)), (7, (240, 200, 70, 255)), (11, (96, 208, 96, 255))):
        rect(px, x, 3, x + 2, 5, colour)
    for y in (8, 10, 12):
        rect(px, 3, y, 13, y + 1, (110, 232, 206, 255))
    g.save_texture("block/stock_alarm_panel/front", face)

    face = g.recolour(casing, DARK)
    px = face.load()
    rect(px, 4, 3, 12, 11, (232, 224, 200, 255))
    rect(px, 7, 4, 9, 8, (30, 30, 34, 255))
    rect(px, 8, 7, 11, 8, (30, 30, 34, 255))
    for x in (3, 7, 11):
        rect(px, x, 12, x + 2, 14, (96, 208, 96, 255))
    g.save_texture("block/order_scheduler/front", face)

    img = Image.new("RGBA", (16, 16))
    px = img.load()
    rect(px, 10, 0, 12, 3, (170, 176, 184, 255))
    rect(px, 3, 2, 13, 15, (92, 66, 28, 255))
    rect(px, 4, 3, 12, 14, (206, 164, 84, 255))
    rect(px, 5, 4, 11, 9, (20, 34, 40, 255))
    for x, top in ((6, 7), (8, 5), (10, 6)):
        rect(px, x - 1, top, x, 8, (110, 232, 206, 255))
    for x in (5, 7, 9):
        rect(px, x, 10, x + 1, 11, (92, 66, 28, 255))
        rect(px, x, 12, x + 1, 13, (92, 66, 28, 255))
    g.save_texture("item/network_remote", img)


def panel(name):
    """A shallow cabinet facing the player, on a narrower foot."""
    body = "%sblock/%s/body" % (ID, name)
    faces = {f: "#body" for f in ("east", "south", "west", "up", "down")}
    g.write_model("block/%s/block" % name, {"parent": "minecraft:block/block", "textures": {
        "body": body, "front": "%sblock/%s/front" % (ID, name), "particle": body}, "elements": [
        g.box((3, 0, 4), (13, 2, 12), "#body"),
        g.box((0, 2, 3), (16, 16, 13), dict(faces, north="#front")),
    ]})
    g.facing_blockstate(name)
    g.block_item(name)


def recipes():
    def craft(name, ingredients):
        g.shapeless("crafting/supply/%s" % name, ingredients, name)

    craft("stock_alarm_panel", ["create:brass_casing", "create:electron_tube", "minecraft:redstone_lamp",
                                "logistics_mechanism"])
    craft("order_scheduler", ["create:brass_casing", "create:electron_tube", "minecraft:clock", "logistics_mechanism"])
    craft("network_remote", ["create:brass_sheet", "create:electron_tube", "create:transmitter",
                             "logistics_mechanism"])


def advancement():
    names = ["stock_alarm_panel", "order_scheduler", "network_remote"]
    g.write_json(g.DATA / "advancement/kinetic/control_centre.json", {
        "display": {
            "icon": {"id": ID + "network_remote"},
            "title": {"translate": "advancements.%s.kinetic.control_centre.title" % MOD},
            "description": {"translate": "advancements.%s.kinetic.control_centre.description" % MOD},
            "frame": "task", "show_toast": True, "announce_to_chat": True, "hidden": False},
        "parent": ID + "kinetic/fluid_network",
        "criteria": {n: {"trigger": "minecraft:inventory_changed",
                         "conditions": {"items": [{"items": ID + n}]}} for n in names},
        "requirements": [names]})


C = "createevenmorerecipes."
LANG = {
    "item.%s.network_remote" % MOD: "Network Remote",
    "block.%s.stock_alarm_panel" % MOD: "Stock Alarm Panel",
    "block.%s.order_scheduler" % MOD: "Order Scheduler",
    C + "control.locked": "This network is locked",
    C + "control.not_added": "No free row, already listed, or a blank marker",
    C + "control.goggle_row": "%s: %s",
    C + "control.search": "Search",
    C + "control.pick": "Pick a stack",
    C + "control.reserve": "Reserve",
    C + "control.release": "Release",
    C + "control.order": "Order",
    C + "control.address": "Address",
    C + "control.watch": "Graph it",
    C + "control.no_stock": "Nothing in stock",
    C + "control.peak": "Peak %s per 10s",
    C + "control.count": "Order",
    C + "control.min": "Min",
    C + "control.max": "Max",
    C + "control.send_now": "Send now",
    C + "control.add_hint": "Right-click the block with an item",
    C + "network_monitor.throughput": "%s items/min in, %s out",
    C + "network_remote.tuned": "Tuned to a logistics network",
    C + "network_remote.blank": "Right-click a Stock Link to tune",
    C + "stock_alarm.ok": "%s: %s",
    C + "stock_alarm.low": "%s: LOW (%s)",
    C + "stock_alarm.high": "%s: OVER (%s)",
    C + "order_scheduler.to": "To: %s",
    C + "order_scheduler.status.never": "Nothing sent yet",
    C + "order_scheduler.status.sent": "Order sent",
    C + "order_scheduler.status.sent_partial": "Sent in part",
    C + "order_scheduler.status.not_in_stock": "Not in stock or packagers busy",
    C + "order_scheduler.status.empty": "Nothing to order",
    C + "order_scheduler.interval.0": "Timer off",
    C + "order_scheduler.interval.1": "30 s",
    C + "order_scheduler.interval.2": "1 min",
    C + "order_scheduler.interval.3": "5 min",
    C + "order_scheduler.interval.4": "10 min",
    C + "order_scheduler.interval.5": "30 min",
    C + "display_source.stock_alarm_panel": "Stock Alarms",
    C + "display_source.order_scheduler": "Next Order",
    C + "display_source.network_monitor.mode.throughput": "Throughput",
    C + "display_source.network_monitor.arrived": "items arrived per minute",
    C + "display_source.network_monitor.left": "items left per minute",
    "advancements.%s.kinetic.control_centre.title" % MOD: "Mission Control",
    "advancements.%s.kinetic.control_centre.description" % MOD: "Watch over your network",
    C + "info.supply.network_monitor":
        "Right-click to see the network's stock. Reserve keeps an amount back: orders, Redstone Requesters, gauges and "
        "Dispensing Taps cannot take it (an order with crafting recipes that would cut into it is not sent). Order sends "
        "a stack to an address. The graph shows half an hour of items arriving (green), leaving (red) and the level of "
        "one watched stack (white).",
    C + "info.supply.stock_alarm_panel":
        "Right-click with an item or Fluid Marker to add a row, up to 6. Empty-handed, set a minimum and a maximum by "
        "scrolling over them. A row outside them gives a redstone signal; the comparator reads how many are.",
    C + "info.supply.order_scheduler":
        "Right-click with items (or a filled Order Slip) to list what to order, empty-handed to set counts, address and "
        "timer (30 seconds to 30 minutes). A redstone pulse also sends the order.",
    C + "info.supply.network_remote":
        "Right-click a Stock Link or control block to tune it, then use it anywhere to see that network's stock, "
        "reserve from it and order from it.",
}
LANG.update(g.tooltip("item.%s.network_remote" % MOD, "A network's _stock_ in your pocket.",
                      ("When right-clicked", "Stock, _reservations_ and orders.")))
LANG.update(g.tooltip("block.%s.stock_alarm_panel" % MOD, "Signals when stock leaves its _limits_.",
                      ("When right-clicked", "With an item: adds a row. Empty hand: the limits.")))
LANG.update(g.tooltip("block.%s.order_scheduler" % MOD, "Orders from the network on a _timer_ or pulse.",
                      ("When right-clicked", "With an item: adds it. Empty hand: the order.")))


def main():
    textures()
    panel("stock_alarm_panel")
    panel("order_scheduler")
    g.flat_item("network_remote")
    for name in ("stock_alarm_panel", "order_scheduler"):
        g.loot(name)
    g.tag("minecraft:block/mineable/pickaxe", ["stock_alarm_panel", "order_scheduler"])
    recipes()
    advancement()
    g.lang(LANG)
    print("Wrote the Supply Chain chat 4 assets and data.")


if __name__ == "__main__":
    main()

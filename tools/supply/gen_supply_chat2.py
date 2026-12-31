#!/usr/bin/env python3
"""Generates Supply Chain chat 2's assets and data (never hand-edit them): Scan Post, Lost Package Office and
Tracking Tablet (textures, models, recipes, loot, the `package_tracking` advancement, mineable tags, lang keys).

Usage (from the repo root, needs Pillow and Create's jar in the Gradle cache):

    python3 tools/supply/gen_supply_chat2.py
"""

import sys
from pathlib import Path

from PIL import Image

TOOLS = Path(__file__).resolve().parents[1]
sys.path.insert(0, str(TOOLS))
import genlib as g  # noqa: E402

MOD = g.MOD
ID = "%s:" % MOD
BRASS = [(0.0, (62, 44, 16)), (0.5, (188, 142, 62)), (1.0, (252, 224, 140))]
BROWN = [(0.0, (34, 20, 12)), (0.5, (110, 74, 46)), (1.0, (192, 152, 108))]
DARK = [(0.0, (10, 12, 16)), (0.6, (38, 46, 56)), (1.0, (84, 100, 116))]


def rect(px, x0, y0, x1, y1, colour):
    for y in range(y0, y1):
        for x in range(x0, x1):
            px[x, y] = colour


def textures():
    casing = g.create_texture("block/copper_casing")
    g.save_texture("block/scan_post/post", g.recolour(casing, BRASS))
    head = g.recolour(casing, DARK)
    px = head.load()
    rect(px, 3, 6, 13, 10, (20, 30, 34, 255))
    rect(px, 4, 7, 12, 9, (90, 230, 190, 255))
    g.save_texture("block/scan_post/head", head)

    g.save_texture("block/lost_package_office/body", g.recolour(casing, BROWN))
    front = g.recolour(casing, BROWN)
    px = front.load()
    rect(px, 2, 2, 14, 6, (222, 196, 140, 255))
    for x in (4, 7, 10):
        rect(px, x, 3, x + 2, 5, (90, 60, 34, 255))
    rect(px, 3, 8, 13, 14, (18, 14, 10, 255))
    rect(px, 5, 10, 11, 14, (176, 128, 74, 255))
    rect(px, 7, 10, 9, 14, (214, 172, 108, 255))
    g.save_texture("block/lost_package_office/front", front)

    img = Image.new("RGBA", (16, 16))
    px = img.load()
    rect(px, 3, 1, 13, 15, (92, 66, 28, 255))
    rect(px, 4, 2, 12, 14, (206, 164, 84, 255))
    rect(px, 5, 3, 11, 11, (20, 34, 40, 255))
    for y, wide in ((4, 5), (6, 3), (8, 4)):
        rect(px, 6, y, 6 + wide - 1, y + 1, (110, 232, 206, 255))
    rect(px, 7, 12, 9, 13, (92, 66, 28, 255))
    g.save_texture("item/tracking_tablet", img)


def scan_post():
    t = {"post": ID + "block/scan_post/post", "head": ID + "block/scan_post/head",
         "particle": ID + "block/scan_post/post"}
    faces = {f: "#post" for f in ("north", "east", "south", "west", "up", "down")}
    g.write_model("block/scan_post/block", {"parent": "minecraft:block/block", "textures": t, "elements": [
        g.box((2, 0, 2), (14, 3, 14), "#post"),
        g.box((0, 3, 5), (2, 14, 11), "#post"),
        g.box((14, 3, 5), (16, 14, 11), "#post"),
        g.box((0, 14, 5), (16, 16, 11), dict(faces, down="#head", north="#head", south="#head")),
    ]})
    g.facing_blockstate("scan_post")
    g.block_item("scan_post")


def office():
    t = {"body": ID + "block/lost_package_office/body", "front": ID + "block/lost_package_office/front",
         "particle": ID + "block/lost_package_office/body"}
    faces = {f: "#body" for f in ("east", "south", "west", "up", "down")}
    g.write_model("block/lost_package_office/block", {"parent": "minecraft:block/block", "textures": t, "elements": [
        g.box((0, 0, 0), (16, 14, 16), dict(faces, north="#front")),
        g.box((0, 14, 1), (16, 16, 15), "#body"),
    ]})
    g.facing_blockstate("lost_package_office")
    g.block_item("lost_package_office")


def recipes():
    def craft(name, ingredients):
        g.shapeless("crafting/supply/%s" % name, ingredients, name)

    craft("tracking_tablet", ["create:brass_sheet", "create:electron_tube", "create:display_board",
                              "logistics_mechanism"])
    craft("scan_post", ["create:brass_casing", "create:electron_tube", "minecraft:redstone", "logistics_mechanism"])
    craft("lost_package_office", ["create:brass_casing", "minecraft:barrel", "create:package_frogport",
                                  "logistics_mechanism"])


def advancement():
    names = ["tracking_tablet", "scan_post", "lost_package_office"]
    g.write_json(g.DATA / "advancement/kinetic/package_tracking.json", {
        "display": {
            "icon": {"id": ID + "tracking_tablet"},
            "title": {"translate": "advancements.%s.kinetic.package_tracking.title" % MOD},
            "description": {"translate": "advancements.%s.kinetic.package_tracking.description" % MOD},
            "frame": "task", "show_toast": True, "announce_to_chat": True, "hidden": False},
        "parent": ID + "kinetic/fluid_network",
        "criteria": {n: {"trigger": "minecraft:inventory_changed",
                         "conditions": {"items": [{"items": ID + n}]}} for n in names},
        "requirements": [names]})


C = "createevenmorerecipes."
LANG = {
    "item.%s.tracking_tablet" % MOD: "Tracking Tablet",
    "block.%s.scan_post" % MOD: "Scan Post",
    "block.%s.lost_package_office" % MOD: "Lost Package Office",
    C + "tracking.none": "No packages yet",
    C + "tracking.rules": "Priority rules (address pattern, * allowed)",
    C + "tracking.pattern": "Address, e.g. factory*",
    C + "tracking.add": "Add",
    C + "tracking.queue": "Packager queue",
    C + "tracking.queue_empty": "Nothing waiting",
    C + "tracking.released": "Package taken out of the queue",
    C + "tracking.status.in_transit": "In transit",
    C + "tracking.status.overdue": "Overdue",
    C + "tracking.status.delivered": "Delivered",
    C + "tracking.status.recovered": "Recovered",
    C + "tracking.status.released": "Taken out",
    C + "tracking.event.packed": "%s min ago: packed",
    C + "tracking.event.scanned": "%s min ago: scanned",
    C + "tracking.event.unpacked": "%s min ago: unpacked",
    C + "tracking.event.opened": "%s min ago: opened by",
    C + "tracking.event.recovered": "%s min ago: recovered",
    C + "tracking.event.released": "%s min ago: taken out by",
    C + "scan_post.scanned": "Scanned package #%s",
    C + "scan_post.count": "%s scans",
    C + "scan_post.last": "Last: #%s %s",
    C + "lost_office.held": "%s / %s packages held",
    C + "lost_office.overdue": "%s shipments overdue",
    "advancements.%s.kinetic.package_tracking.title" % MOD: "Where Is It Now?",
    "advancements.%s.kinetic.package_tracking.description" % MOD: "Follow your packages",
    C + "info.supply.tracking_tablet":
        "Every package a Packager makes for an order or an address gets a tracking number. Right-click to see shipments and their history (hold a "
        "package in the other hand to jump to it) and to set priority rules by address. Sneak-right-click a Packager "
        "to reorder, prioritise or take out what waits in its queue.",
    C + "info.supply.scan_post":
        "Put it in a belt, chute or funnel line: every tracked package passing is logged under its name (set with a "
        "Name Tag). Right-click with a package to scan and number it by hand.",
    C + "info.supply.lost_package_office":
        "Picks up packages left lying within 12 blocks for 30 seconds and keeps up to 18. Take them with a hopper or "
        "an empty hand. Goggles and Display Links list shipments with no news for 10 minutes.",
}
LANG.update(g.tooltip("item.%s.tracking_tablet" % MOD, "Follows your _packages_ and sets their _priority_.",
                      ("When right-clicked", "Opens the shipment list. _Sneaking_ on a Packager: its queue.")))
LANG.update(g.tooltip("block.%s.scan_post" % MOD, "Logs every _tracked package_ that passes.",
                      ("In a belt or chute line", "Records each package. Name it with a _Name Tag_.")))
LANG.update(g.tooltip("block.%s.lost_package_office" % MOD, "Gathers _packages left lying_ around it.",
                      ("When right-clicked", "With an empty hand: takes one back out.")))


def main():
    textures()
    scan_post()
    office()
    g.flat_item("tracking_tablet")
    for name in ("scan_post", "lost_package_office"):
        g.loot(name)
    g.tag("minecraft:block/mineable/pickaxe", ["scan_post", "lost_package_office"])
    recipes()
    advancement()
    g.lang(LANG)
    print("Wrote the Supply Chain chat 2 assets and data.")


if __name__ == "__main__":
    main()

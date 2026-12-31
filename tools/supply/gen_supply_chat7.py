#!/usr/bin/env python3
"""Generates Supply Chain chat 7's assets and data (never hand-edit them): Player Order Board, Company Ledger and Sealed Crate
(textures, models, recipes, loot, advancement, lang). The new contracts are in tools/tables/contracts_table.py.

Usage (from the repo root, needs Pillow and Create's jar in the Gradle cache):

    python3 tools/supply/gen_supply_chat7.py
"""

import gen_supply_chat6 as c6
from PIL import Image

g, rect = c6.g, c6.rect
BLOCKS = ["player_order_board", "company_ledger"]


def textures():
    casing = g.create_texture("block/copper_casing")
    for name in BLOCKS:
        g.save_texture("block/%s/body" % name, g.recolour(casing, c6.WOOD))
    paper, ink, gold = (232, 224, 200, 255), (60, 50, 40, 255), (240, 200, 70, 255)

    face = g.recolour(casing, c6.WOOD)
    px = face.load()
    rect(px, 1, 1, 15, 10, (40, 56, 92, 255))
    for x, y in ((2, 2), (7, 3), (11, 2)):
        rect(px, x, y, x + 3, y + 5, paper)
        rect(px, x + 1, y + 1, x + 2, y + 2, ink)
        rect(px, x, y + 3, x + 3, y + 4, ink)
    rect(px, 2, 11, 14, 15, (16, 18, 22, 255))  # the payment tray: the lower six pixels
    for x in (3, 7, 10):
        rect(px, x, 12, x + 3, 14, gold)
    g.save_texture("block/player_order_board/front", face)

    face = g.recolour(casing, c6.DARK)
    px = face.load()
    rect(px, 2, 1, 14, 15, (120, 60, 120, 255))
    rect(px, 4, 2, 12, 14, paper)
    for i, width in enumerate((6, 5, 4, 3, 2)):
        rect(px, 5, 4 + i * 2, 5 + width, 5 + i * 2, ink)
    rect(px, 10, 3, 12, 5, gold)
    g.save_texture("block/company_ledger/front", face)

    img = Image.new("RGBA", (16, 16))
    px = img.load()
    rect(px, 2, 3, 14, 14, (96, 66, 32, 255))
    rect(px, 3, 4, 13, 13, (164, 122, 72, 255))
    for x in (2, 13):
        rect(px, x, 3, x + 1, 14, (62, 44, 16, 255))
    rect(px, 7, 3, 9, 14, (170, 40, 40, 255))
    rect(px, 2, 7, 14, 9, (170, 40, 40, 255))
    rect(px, 6, 6, 10, 10, gold)
    g.save_texture("item/sealed_crate", img)


def models():
    faces = {f: "#body" for f in ("east", "south", "west", "up", "down")}
    front = dict(faces, north="#front")
    for name in BLOCKS:
        c6.cabinet(name, [g.box((0, 0, 13), (16, 16, 16), front)])
    g.flat_item("sealed_crate")


def data():
    for name, ingredients in (
            ("player_order_board", ["create:andesite_casing", "create:clipboard", "minecraft:barrel", "logistics_mechanism"]),
            ("company_ledger", ["create:andesite_casing", "create:display_board", "minecraft:writable_book",
                                "logistics_mechanism"])):
        g.shapeless("crafting/supply/%s" % name, ingredients, name)
        g.loot(name)
    g.tag("minecraft:block/mineable/pickaxe", BLOCKS)


def lang():
    k = "%s.contract." % g.MOD
    p = "%s.player_order." % g.MOD
    entries = {
        "item.%s.sealed_crate" % g.MOD: "Sealed Crate",
        "block.%s.player_order_board" % g.MOD: "Player Order Board",
        "block.%s.company_ledger" % g.MOD: "Company Ledger",
        k + "tag.rush": "[Rush %s min]", k + "tag.standing": "[Standing]", k + "tag.courier": "[Courier %s m]",
        k + "time_left": "%s minutes left", k + "crate_from": "Sealed at %s, %s",
        k + "courier_from": "The crate must have come %s blocks",
        k + "companies": "Company Ledger", k + "no_companies": "Nobody has filled a contract yet",
        k + "company_row": "%s. %s - %s, %s reputation, %s contracts",
        p + "of": "%s's order", p + "empty": "Nothing asked for yet", p + "pays": "Pays %s x %s",
        p + "courier": "Courier: %s", p + "ready": "Filled: right-click to collect",
        p + "done": "%s's order was filled by %s", p + "not_wanted": "The order does not want that",
        p + "not_yours": "Sneak with an empty hand to take this job", p + "locked": "%s is working on this order",
        p + "paid": "Payment put up", p + "full": "No room on the board", p + "asked": "Asking for %s x %s",
        p + "cancelled": "Order cancelled", p + "quit": "You gave the job back", p + "taken": "%s already has this job",
        p + "not_ready": "The order needs wanted items and a payment", p + "accepted": "Job taken: deliver by hand or funnel",
    }
    entries.update(g.tooltip("block.%s.player_order_board" % g.MOD, "Post your own order with held payment"))
    entries.update(g.tooltip("block.%s.company_ledger" % g.MOD, "Ranks every player by freight reputation"))
    entries.update(g.info("player_order_board", "Right-click the upper half with items to ask for them and the lower half "
                          "to hold them as payment. Another player sneaks with an empty hand to take the job and delivers by "
                          "hand, funnel or package. Once filled, you collect the goods and they collect the payment."))
    entries.update(g.info("company_ledger", "Lists every player who filled a freight contract, best reputation first. "
                          "Comparators read the leader's level and a Display Link shows the ranking."))
    entries.update(g.info("sealed_crate", "Handed out with a courier contract. Carry it far enough and put it into the "
                          "Delivery Dock that holds the contract clipboard."))
    entries.update(g.advancement("kinetic/player_orders", "player_order_board", "kinetic/freight_contracts",
                                 "Open for Business", "Craft a Player Order Board"))
    g.lang(entries)


if __name__ == "__main__":
    textures()
    models()
    data()
    lang()

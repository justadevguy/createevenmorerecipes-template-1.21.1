#!/usr/bin/env python3
"""Generates Supply Chain chat 6's assets and data (never hand-edit them): Freight Office, Delivery Dock, Contract
Board, Contract Clipboard, Freight Voucher (textures, models, recipes, loot, the two advancements, mineable tags, lang)
and every datapack contract (`data/.../freight_contract`) and voucher exchange offer (`freight_exchange`).

Usage (from the repo root, needs Pillow and Create's jar in the Gradle cache):

    python3 tools/supply/gen_supply_chat6.py
"""

import json
import sys
from pathlib import Path

from PIL import Image

TOOLS = Path(__file__).resolve().parents[1]
sys.path.insert(0, str(TOOLS))
import genlib as g  # noqa: E402

MOD = g.MOD
ID = "%s:" % MOD
BRASS = [(0.0, (62, 44, 16)), (0.5, (188, 142, 62)), (1.0, (252, 224, 140))]
DARK = [(0.0, (10, 12, 16)), (0.6, (38, 46, 56)), (1.0, (84, 100, 116))]
WOOD = [(0.0, (48, 30, 14)), (0.5, (128, 88, 46)), (1.0, (196, 156, 100))]
BLOCKS = ["freight_office", "delivery_dock", "contract_board"]

# id: (level, title, [(item or #tag, count)], [(fluid, mB)], vouchers, reputation)
CONTRACTS = {
    "village_bakery": (1, "Village Bakery", [("minecraft:bread", 64), ("minecraft:sugar", 32)], [], 4, 10),
    "timber_yard": (1, "Timber Yard", [("#minecraft:logs", 128)], [], 4, 10),
    "grain_barge": (1, "Grain Barge", [("minecraft:wheat", 128)], [], 4, 10),
    "quarry_refill": (1, "Quarry Refill", [("minecraft:cobblestone", 192), ("minecraft:gravel", 64)], [], 4, 10),
    "glazier": (1, "Glazier's Order", [("minecraft:glass", 64)], [], 5, 10),
    "stables": (1, "Stable Supplies", [("minecraft:hay_block", 32), ("minecraft:carrot", 64)], [], 5, 12),
    "cardboard_run": (2, "Cardboard Run", [("create:cardboard", 32)], [], 8, 16),
    "andesite_works": (2, "Andesite Works", [("create:andesite_alloy", 64), ("create:andesite_casing", 16)], [], 10, 20),
    "water_tower": (2, "Water Tower", [], [("minecraft:water", 16000)], 7, 15),
    "iron_sheets": (2, "Roofing Sheets", [("create:iron_sheet", 48)], [], 10, 18),
    "fisher_guild": (2, "Fishers' Guild", [("minecraft:cooked_cod", 48), ("minecraft:cooked_salmon", 48)], [], 9, 18),
    "brass_fittings": (3, "Brass Fittings", [("create:brass_casing", 16), ("create:electron_tube", 16)], [], 16, 30),
    "foundry_feed": (3, "Foundry Feed", [("minecraft:coal", 128)], [("minecraft:lava", 8000)], 16, 32),
    "festival": (3, "Town Festival", [("minecraft:cake", 8), ("minecraft:pumpkin_pie", 32)], [], 18, 35),
    "dairy": (3, "Dairy Order", [], [("minecraft:milk", 8000)], 14, 28),
    "clockmakers": (4, "Clockmakers", [("create:precision_mechanism", 8), ("create:brass_sheet", 32)], [], 28, 55),
    "steel_order": (4, "Steel Order", [("#createevenmorerecipes:gated/plates/steel", 32)], [], 30, 60),
    "signal_yard": (4, "Signal Yard", [("create:track", 64), ("create:track_signal", 8)], [], 26, 55),
    "rail_magnate": (5, "Rail Magnate", [("create:track", 256), ("create:railway_casing", 16)], [], 45, 100),
    "tinkerer": (5, "Master Tinkerer", [("createevenmorerecipes:logistics_mechanism", 8),
                                         ("create:precision_mechanism", 16)], [], 55, 110),
    "grand_banquet": (5, "Grand Banquet", [("minecraft:golden_carrot", 64), ("minecraft:cake", 16)], [], 45, 90),
}
# id: (item, count, cost, level). Only comforts and decoration: see FORBIDDEN.
EXCHANGE = {
    "cookie": ("minecraft:cookie", 16, 2, 1),
    "lead": ("minecraft:lead", 4, 3, 1),
    "painting": ("minecraft:painting", 4, 2, 1),
    "honey_bottle": ("minecraft:honey_bottle", 8, 3, 1),
    "slime_ball": ("minecraft:slime_ball", 8, 6, 2),
    "glow_ink_sac": ("minecraft:glow_ink_sac", 8, 6, 2),
    "sea_lantern": ("minecraft:sea_lantern", 8, 10, 2),
    "name_tag": ("minecraft:name_tag", 1, 8, 2),
    "saddle": ("minecraft:saddle", 1, 16, 3),
    "experience_bottle": ("minecraft:experience_bottle", 8, 12, 3),
    "music_disc": ("minecraft:music_disc_cat", 1, 30, 4),
    "nautilus_shell": ("minecraft:nautilus_shell", 2, 20, 4),
    "sponge": ("minecraft:sponge", 4, 30, 5),
}
FORBIDDEN = ("ingot", "nugget", "ore", "raw_", "dust", "block_of", "steel", "bronze", "iron", "gold", "copper", "zinc",
             "brass", "titanium", "diamond", "emerald", "netherite", "mechanism", "crystal", "quartz", "redstone")


def check_exchange():
    gates = json.dumps(json.loads((TOOLS / "gates.json").read_text()))
    for item, *_ in EXCHANGE.values():
        assert item.startswith("minecraft:"), "exchange offers stay vanilla: %s" % item
        assert not any(w in item.split(":")[1] for w in FORBIDDEN), "no metal or gated vouchers: %s" % item
        assert '"%s"' % item not in gates, "gated: %s" % item


def rect(px, x0, y0, x1, y1, colour):
    for y in range(y0, y1):
        for x in range(x0, x1):
            px[x, y] = colour


def textures():
    casing = g.create_texture("block/copper_casing")
    for name, ramp in (("freight_office", WOOD), ("delivery_dock", BRASS), ("contract_board", WOOD)):
        g.save_texture("block/%s/body" % name, g.recolour(casing, ramp))
    paper, ink, green = (232, 224, 200, 255), (60, 50, 40, 255), (96, 208, 96, 255)

    face = g.recolour(casing, DARK)
    px = face.load()
    for x, y in ((3, 3), (9, 3), (3, 9), (9, 9)):
        rect(px, x, y, x + 4, y + 5, paper)
        rect(px, x + 1, y + 1, x + 3, y + 2, ink)
        rect(px, x + 1, y + 3, x + 3, y + 4, ink)
    g.save_texture("block/freight_office/front", face)

    face = g.recolour(casing, DARK)
    px = face.load()
    rect(px, 2, 4, 14, 14, (16, 18, 22, 255))
    for x in range(2, 14, 4):
        rect(px, x, 2, x + 2, 4, (240, 200, 70, 255))
    rect(px, 6, 6, 10, 10, (188, 142, 62, 255))
    rect(px, 7, 10, 9, 13, (110, 232, 206, 255))
    g.save_texture("block/delivery_dock/front", face)

    face = g.recolour(casing, WOOD)
    px = face.load()
    rect(px, 1, 1, 15, 15, (38, 70, 52, 255))
    for y in (3, 7, 11):
        rect(px, 3, y, 7, y + 3, paper)
        rect(px, 8, y + 1, 12, y + 2, paper)
        px[13, y + 1] = green
    g.save_texture("block/contract_board/front", face)

    img = Image.new("RGBA", (16, 16))
    px = img.load()
    rect(px, 3, 2, 13, 15, (128, 88, 46, 255))
    rect(px, 4, 4, 12, 14, paper)
    rect(px, 6, 1, 10, 4, (170, 176, 184, 255))
    for y in (6, 8, 10):
        rect(px, 5, y, 11, y + 1, ink)
    rect(px, 8, 12, 11, 13, green)
    g.save_texture("item/contract_clipboard", img)

    img = Image.new("RGBA", (16, 16))
    px = img.load()
    rect(px, 1, 4, 15, 12, (188, 142, 62, 255))
    rect(px, 2, 5, 14, 11, (252, 224, 140, 255))
    for y in (7, 8):
        px[1, y] = px[14, y] = (0, 0, 0, 0)
    rect(px, 5, 6, 11, 10, (188, 142, 62, 255))
    rect(px, 6, 7, 10, 9, (252, 224, 140, 255))
    g.save_texture("item/freight_voucher", img)


def cabinet(name, elements):
    body = "%sblock/%s/body" % (ID, name)
    g.write_model("block/%s/block" % name, {"parent": "minecraft:block/block", "textures": {
        "body": body, "front": "%sblock/%s/front" % (ID, name), "particle": body}, "elements": elements})
    g.facing_blockstate(name)
    g.block_item(name)


def models():
    faces = {f: "#body" for f in ("east", "south", "west", "up", "down")}
    front = dict(faces, north="#front")
    cabinet("freight_office", [g.box((0, 0, 2), (16, 12, 16), front),
                               g.box((1, 12, 6), (15, 16, 14), "#body")])
    cabinet("delivery_dock", [g.box((0, 0, 0), (16, 16, 16), front)])
    cabinet("contract_board", [g.box((0, 0, 13), (16, 16, 16), front)])
    g.flat_item("contract_clipboard")
    g.flat_item("freight_voucher")


def recipes():
    def craft(name, ingredients):
        g.shapeless("crafting/supply/%s" % name, ingredients, name)

    craft("freight_office", ["create:brass_casing", "minecraft:lectern", "create:electron_tube",
                             "logistics_mechanism"])
    craft("delivery_dock", ["create:brass_casing", "create:chute", "create:electron_tube", "logistics_mechanism"])
    craft("contract_board", ["create:andesite_casing", "create:display_board", "minecraft:paper",
                             "logistics_mechanism"])


def datapack():
    for name, (level, _, items, fluids, vouchers, reputation) in CONTRACTS.items():
        data = {"level": level, "vouchers": vouchers, "reputation": reputation}
        if items:
            data["items"] = [{"tag": i[1:], "count": n} if i.startswith("#") else {"item": i, "count": n}
                             for i, n in items]
        if fluids:
            data["fluids"] = [{"fluid": f, "amount": mb} for f, mb in fluids]
        g.write_json(g.DATA / ("freight_contract/%s.json" % name), data)
    for name, (item, count, cost, level) in EXCHANGE.items():
        g.write_json(g.DATA / ("freight_exchange/%s.json" % name),
                     {"item": item, "count": count, "cost": cost, "level": level})


def advancement():
    def write(name, icon, parent, items):
        g.write_json(g.DATA / ("advancement/kinetic/%s.json" % name), {
            "display": {
                "icon": {"id": ID + icon},
                "title": {"translate": "advancements.%s.kinetic.%s.title" % (MOD, name)},
                "description": {"translate": "advancements.%s.kinetic.%s.description" % (MOD, name)},
                "frame": "task", "show_toast": True, "announce_to_chat": True, "hidden": False},
            "parent": ID + parent,
            "criteria": {n: {"trigger": "minecraft:inventory_changed",
                             "conditions": {"items": [{"items": ID + n}]}} for n in items},
            "requirements": [items]})

    write("freight_contracts", "freight_office", "kinetic/control_centre", ["freight_office", "delivery_dock"])
    write("first_voucher", "freight_voucher", "kinetic/freight_contracts", ["freight_voucher"])


C = "createevenmorerecipes."
LANG = {
    "item.%s.contract_clipboard" % MOD: "Contract Clipboard",
    "item.%s.freight_voucher" % MOD: "Freight Voucher",
    "block.%s.freight_office" % MOD: "Freight Office",
    "block.%s.delivery_dock" % MOD: "Delivery Dock",
    "block.%s.contract_board" % MOD: "Contract Board",
    C + "contract.reward": "%s vouchers, %s reputation",
    C + "contract.closed": "Contract closed",
    C + "contract.dropped": "Contract dropped",
    C + "contract.not_yours": "Someone else took this contract",
    C + "contract.full": "No free contract slot, or the offer is gone",
    C + "contract.poor": "Not enough vouchers",
    C + "contract.dock_busy": "The dock already has a clipboard",
    C + "contract.dock_empty": "Right-click with a Contract Clipboard",
    C + "contract.waiting_vouchers": "%s vouchers waiting",
    C + "contract.done": "Contract filled: %s (%s vouchers at the dock, +%s reputation)",
    C + "contract.level_up": "Your freight reputation is now: %s",
    C + "contract.level.1": "Courier",
    C + "contract.level.2": "Hauler",
    C + "contract.level.3": "Shipper",
    C + "contract.level.4": "Freighter",
    C + "contract.level.5": "Magnate",
    C + "contract.board_of": "Contracts of %s",
    C + "contract.none": "No open contracts",
    C + "contract.header": "%s | Reputation %s | Vouchers %s",
    C + "contract.tab.offers": "Offers",
    C + "contract.tab.active": "Taken",
    C + "contract.tab.exchange": "Exchange",
    C + "contract.take": "Take",
    C + "contract.drop": "Drop",
    C + "contract.buy": "Buy",
    C + "contract.reroll": "New offers (%s)",
    C + "contract.new_in": "New offers within %s min",
    C + "contract.slots": "%s of %s taken",
    C + "contract.price": "%s vouchers",
    C + "contract.needs_level": "Needs %s",
    C + "contract.empty.0": "No offers until the next delivery list",
    C + "contract.empty.1": "No contracts taken",
    C + "contract.empty.2": "Nothing to exchange",
    C + "display_source.contract_board": "Open Contracts",
    C + "display_source.delivery_dock": "Contract Progress",
    "advancements.%s.kinetic.freight_contracts.title" % MOD: "Open for Business",
    "advancements.%s.kinetic.freight_contracts.description" % MOD: "Set up a Freight Office or a Delivery Dock",
    "advancements.%s.kinetic.first_voucher.title" % MOD: "Paid in Paper",
    "advancements.%s.kinetic.first_voucher.description" % MOD: "Fill a contract and collect your Freight Vouchers",
    C + "info.supply.freight_office":
        "Right-click for contract offers. Taking one gives a Contract Clipboard. Offers change every 10 minutes (or "
        "for 2 vouchers). Filled contracts earn reputation (Courier, Hauler 50, Shipper 150, Freighter 350, Magnate "
        "700): higher levels get bigger contracts, more contract slots and more to exchange vouchers for. A clipboard "
        "used on the office drops its contract.",
    C + "info.supply.delivery_dock":
        "Right-click with a Contract Clipboard, then feed it by belt, funnel, Packager or pipe. It takes only what the "
        "contract still lacks, and a package only when all of its contents are wanted. Vouchers wait inside "
        "(empty hand or hopper); sneak with an empty hand takes the clipboard back. Comparator: progress, 15 when "
        "vouchers wait.",
    C + "info.supply.contract_board":
        "Shows the open contracts of whoever placed it: goggles, right-click, Display Link. The comparator reads how "
        "many there are.",
    C + "info.supply.contract_clipboard":
        "A taken contract. Use it on a Delivery Dock, or on an Order Scheduler with an address to list what is still "
        "missing.",
    C + "info.supply.freight_voucher":
        "Pay from a filled contract. Exchange it at the Freight Office for comforts and decorations, never for metals "
        "or machine parts.",
}
for name, (_, title, *_rest) in CONTRACTS.items():
    LANG["contract.%s.%s" % (MOD, name)] = title
LANG.update(g.tooltip("block.%s.freight_office" % MOD, "Hands out _delivery contracts_.",
                      ("When right-clicked", "Offers, your contracts and the _voucher exchange_.")))
LANG.update(g.tooltip("block.%s.delivery_dock" % MOD, "Fills a _contract_ with what arrives.",
                      ("When right-clicked", "With a clipboard: starts it. Empty hand: vouchers.")))
LANG.update(g.tooltip("block.%s.contract_board" % MOD, "Your open _contracts_ on the wall.",
                      ("When right-clicked", "Lists them.")))


def main():
    check_exchange()
    textures()
    models()
    for name in BLOCKS:
        g.loot(name)
    g.tag("minecraft:block/mineable/pickaxe", BLOCKS)
    recipes()
    datapack()
    advancement()
    g.lang(LANG)
    print("Wrote %d contracts, %d exchange offers and the Supply Chain chat 6 assets." % (len(CONTRACTS), len(EXCHANGE)))


if __name__ == "__main__":
    main()

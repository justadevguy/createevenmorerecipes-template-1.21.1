#!/usr/bin/env python3
"""Generates Vanilla+ Logistics (Postal) chat 4's assets and data (never hand-edit them): Shop Counter, Vending Machine, Price
Board, Order Lectern, Till, Stock Catalog and Receipt: textures, models, blockstates, loot tables, recipes in
`recipe/crafting/postal/` and the `postal/*` advancements of this chat.

Usage (from the repo root, needs Pillow):

    python3 tools/postal/gen_postal_chat4.py

Everything is drawn here (no vanilla textures are read). Deterministic, so a rerun leaves `git status` clean. Lang keys are not
written here (tools/lang_add.py once, then hand-edited). The helpers come from chat 2's generator.
"""

import sys
from pathlib import Path

from PIL import Image

sys.path.insert(0, str(Path(__file__).resolve().parent))
sys.path.insert(0, str(Path(__file__).resolve().parent.parent / "logistics2"))
from gen_logistics2_chat1 import (ASSETS, DATA, MOD, item, loot, save, tag, write_json)  # noqa: E402
from gen_postal_chat2 import (TEX, blank, element, frame, item_model, lg, rect, rotated_variants, shaped, shapeless, solid)  # noqa: E402

FACING_Y = {"north": 0, "east": 90, "south": 180, "west": 270}


def wood(base, dark, vertical=False):
    """Plank texture: four boards with a darker seam and a few grain pixels."""
    img = Image.new("RGBA", (16, 16))
    px = img.load()
    for y in range(16):
        for x in range(16):
            along, across = (y, x) if vertical else (x, y)
            colour = base if (across // 4) % 2 == 0 else tuple(c - 10 for c in base)
            if (along * 3 + across * 7) % 17 == 0:
                colour = dark
            px[x, y] = colour + (255,)
    for i in range(16):
        for seam in (3, 7, 11, 15):
            px[(seam, i) if vertical else (i, seam)] = dark + (255,)
    return img


def coin(img, cx, cy, colour):
    for dx, dy in ((0, 0), (1, 0), (0, 1), (1, 1), (-1, 0), (0, -1), (-1, 1), (1, -1), (2, 0), (0, 2), (2, 1), (1, 2)):
        x, y = cx + dx, cy + dy
        if 0 <= x < 16 and 0 <= y < 16:
            img.putpixel((x, y), colour + (255,))


# ---- Shop Counter ----
def gen_counter():
    save(frame(wood((190, 146, 90), (130, 92, 50)), (110, 76, 40)), TEX / "block/shop_counter_top.png")
    side = frame(wood((160, 118, 70), (110, 76, 40), vertical=True), (96, 66, 34))
    save(side, TEX / "block/shop_counter_side.png")
    front = side.copy()
    rect(front, 3, 3, 12, 12, (126, 90, 50))
    rect(front, 4, 4, 11, 11, (146, 106, 60))
    coin(front, 6, 5, (240, 200, 60))
    rect(front, 5, 10, 10, 10, (96, 66, 34))              # coin slot
    save(front, TEX / "block/shop_counter_front.png")
    tex = {"top": lg("block/shop_counter_top"), "side": lg("block/shop_counter_side"),
           "front": lg("block/shop_counter_front"), "particle": lg("block/shop_counter_side")}
    write_json(ASSETS / "models/block/shop_counter.json", {
        "textures": tex,
        "elements": [
            element([1, 0, 1], [15, 13, 15], {"north": "front", "*": "side"}),
            element([0, 13, 0], [16, 16, 16], {"up": "top", "*": "top"}),
        ],
    })
    rotated_variants("shop_counter", {"": lg("block/shop_counter")})
    write_json(ASSETS / "models/item/shop_counter.json", {"parent": lg("block/shop_counter")})
    loot("shop_counter")


# ---- Vending Machine ----
def gen_vending():
    side = frame(solid((176, 52, 44), ((196, 70, 58), 11)), (110, 30, 26))
    save(side, TEX / "block/vending_machine_side.png")
    save(frame(solid((120, 36, 32), ((136, 46, 40), 9)), (80, 22, 20)), TEX / "block/vending_machine_top.png")
    front = frame(solid((176, 52, 44), ((196, 70, 58), 11)), (110, 30, 26))
    rect(front, 2, 2, 11, 10, (30, 40, 56))                 # window
    rect(front, 3, 3, 10, 9, (60, 84, 112))
    for x, y, colour in ((3, 4, (230, 190, 60)), (6, 4, (120, 200, 120)), (9, 4, (220, 90, 80)),
                         (3, 7, (120, 200, 120)), (6, 7, (230, 190, 60)), (9, 7, (150, 150, 230))):
        rect(front, x, y, x + 1, y + 1, colour)
    rect(front, 13, 3, 13, 9, (50, 50, 56))                 # coin column
    rect(front, 12, 4, 14, 5, (30, 30, 34))
    coin(front, 12, 7, (240, 200, 60))
    rect(front, 3, 12, 12, 14, (40, 24, 22))                # delivery tray
    rect(front, 4, 13, 11, 13, (20, 12, 12))
    save(front, TEX / "block/vending_machine_front.png")
    write_json(ASSETS / "models/block/vending_machine.json", {
        "parent": "minecraft:block/orientable",
        "textures": {"front": lg("block/vending_machine_front"), "side": lg("block/vending_machine_side"),
                     "top": lg("block/vending_machine_top"), "particle": lg("block/vending_machine_side")},
    })
    rotated_variants("vending_machine", {"": lg("block/vending_machine")})
    write_json(ASSETS / "models/item/vending_machine.json", {"parent": lg("block/vending_machine")})
    loot("vending_machine")


# ---- Price Board ----
def gen_board():
    board = frame(solid((38, 54, 46), ((46, 64, 54), 7)), (150, 108, 60))
    rect(board, 1, 1, 14, 1, (110, 76, 40))
    rect(board, 1, 14, 14, 14, (110, 76, 40))
    save(board, TEX / "block/price_board_face.png")
    save(frame(wood((150, 108, 60), (100, 68, 34)), (96, 66, 34)), TEX / "block/price_board_wood.png")
    write_json(ASSETS / "models/block/price_board.json", {
        "textures": {"face": lg("block/price_board_face"), "wood": lg("block/price_board_wood"), "particle": lg("block/price_board_wood")},
        "elements": [element([1, 2, 14], [15, 14, 16], {"north": "face", "*": "wood"})],
    })
    rotated_variants("price_board", {"": lg("block/price_board")})
    write_json(ASSETS / "models/item/price_board.json", {"parent": lg("block/price_board")})
    loot("price_board")


# ---- Order Lectern ----
def gen_lectern():
    save(frame(wood((172, 128, 76), (118, 82, 44)), (100, 68, 36)), TEX / "block/order_lectern_wood.png")
    slips = frame(solid((236, 232, 216)), (170, 166, 150))
    for y in (3, 6, 9, 12):
        rect(slips, 2, y, 13, y, (150, 160, 190))
    rect(slips, 11, 2, 13, 4, (200, 90, 70))                # stamp
    save(slips, TEX / "block/order_lectern_slips.png")
    base = [
        element([2, 0, 2], [14, 2, 14], {"*": "wood"}),
        element([6, 2, 6], [10, 11, 10], {"*": "wood"}),
    ]
    tilt = {"origin": [8, 12, 8], "axis": "x", "angle": 22.5}
    board = dict(element([1, 11, 3], [15, 13, 13], {"*": "wood"}), rotation=tilt)
    paper = dict(element([3, 13.1, 4], [13, 13.2, 12], {"up": "slips"}), rotation=tilt)
    tex = {"wood": lg("block/order_lectern_wood"), "slips": lg("block/order_lectern_slips"), "particle": lg("block/order_lectern_wood")}
    write_json(ASSETS / "models/block/order_lectern.json", {"textures": tex, "elements": base + [board]})
    write_json(ASSETS / "models/block/order_lectern_filled.json", {"textures": tex, "elements": base + [board, paper]})
    variants = {}
    for facing, y in FACING_Y.items():
        for filled, model in (("false", "order_lectern"), ("true", "order_lectern_filled")):
            v = {"model": lg("block/" + model)}
            if y:
                v["y"] = y
            variants["facing=%s,filled=%s" % (facing, filled)] = v
    write_json(ASSETS / "blockstates/order_lectern.json", {"variants": variants})
    write_json(ASSETS / "models/item/order_lectern.json", {"parent": lg("block/order_lectern_filled")})
    loot("order_lectern")


# ---- Till ----
def gen_till():
    side = frame(solid((92, 98, 108), ((108, 114, 124), 7)), (48, 52, 60))
    save(side, TEX / "block/till_side.png")
    top = frame(solid((112, 118, 128), ((126, 132, 142), 9)), (56, 60, 70))
    for y in (4, 7, 10):
        for x in range(3, 13, 2):
            top.putpixel((x, y), (60, 66, 76, 255))
    save(top, TEX / "block/till_top.png")
    front = side.copy()
    rect(front, 2, 3, 13, 12, (60, 64, 74))
    rect(front, 3, 4, 12, 11, (150, 156, 168))
    rect(front, 6, 7, 9, 8, (60, 64, 74))                   # drawer handle
    coin(front, 3, 12, (240, 200, 60))
    save(front, TEX / "block/till_front.png")
    screen = frame(solid((30, 54, 40)), (20, 24, 28))
    rect(screen, 3, 4, 12, 6, (96, 220, 120))
    rect(screen, 3, 9, 8, 10, (96, 220, 120))
    save(screen, TEX / "block/till_screen.png")
    write_json(ASSETS / "models/block/till.json", {
        "textures": {"front": lg("block/till_front"), "side": lg("block/till_side"), "top": lg("block/till_top"),
                     "screen": lg("block/till_screen"), "particle": lg("block/till_side")},
        "elements": [
            element([1, 0, 2], [15, 7, 14], {"north": "front", "up": "top", "*": "side"}),
            element([3, 7, 8], [13, 12, 10], {"north": "screen", "*": "side"}),
        ],
    })
    rotated_variants("till", {"": lg("block/till")})
    write_json(ASSETS / "models/item/till.json", {"parent": lg("block/till")})
    loot("till")


# ---- Items ----
def gen_items():
    book = blank()
    rect(book, 3, 1, 12, 14, (60, 36, 20))                  # outline
    rect(book, 4, 2, 11, 13, (118, 74, 44))
    rect(book, 4, 2, 5, 13, (84, 52, 30))                   # spine
    rect(book, 12, 3, 12, 12, (236, 228, 200))              # page edge
    rect(book, 8, 1, 9, 5, (60, 110, 190))                  # ribbon
    for y in (7, 9, 11):
        rect(book, 6, y, 10, y, (222, 200, 150))
    save(book, TEX / "item/stock_catalog.png")
    item_model("stock_catalog")
    receipt = blank()
    rect(receipt, 4, 1, 11, 14, (196, 192, 180))            # outline
    rect(receipt, 5, 2, 10, 13, (244, 240, 228))
    for x in (5, 7, 9):                                     # torn bottom
        receipt.putpixel((x, 14), (244, 240, 228, 255))
    for y in (3, 5, 7, 9):
        rect(receipt, 6, y, 9, y, (120, 124, 140))
    rect(receipt, 8, 11, 9, 11, (70, 150, 80))              # total
    save(receipt, TEX / "item/receipt.png")
    item_model("receipt")


# ---- Recipes ----
RECIPES = {
    # Core blocks: vanilla items, cardboard and Create's Package Filter, no mechanism.
    "shop_counter": shaped(["SSS", "PCP"], {"S": tag("minecraft:wooden_slabs"), "P": tag("minecraft:planks"), "C": item("create:cardboard")}, "shop_counter"),
    "price_board": shapeless([tag("minecraft:signs"), item("create:cardboard"), item("minecraft:gold_nugget")], "price_board"),
    "till": shaped(["IRI", "CHC"], {"I": item("minecraft:iron_ingot"), "R": item("minecraft:redstone"), "C": item("create:cardboard"),
                                    "H": item("minecraft:hopper")}, "till"),
    "stock_catalog": shapeless([item("minecraft:book"), item("create:package_filter"), item("create:cardboard")], "stock_catalog"),
    # Mid blocks: the Logistics Mechanism.
    "vending_machine": shaped(["IGI", "FMF", "IHI"],
                              {"I": item("minecraft:iron_ingot"), "G": item("minecraft:glass_pane"), "F": item("create:package_filter"),
                               "M": item(lg("logistics_mechanism")), "H": item("minecraft:hopper")}, "vending_machine"),
    "order_lectern": shapeless([item("minecraft:lectern"), item(lg("logistics_mechanism")), item(lg("order_slip"))], "order_lectern"),
}


def advancements():
    def adv(name, icon, items, parent, frame_type="task"):
        write_json(DATA / "advancement/postal" / ("%s.json" % name), {
            "display": {
                "icon": {"id": lg(icon)},
                "title": {"translate": "advancements.%s.postal.%s.title" % (MOD, name)},
                "description": {"translate": "advancements.%s.postal.%s.description" % (MOD, name)},
                "frame": frame_type, "show_toast": True, "announce_to_chat": True, "hidden": False,
            },
            "parent": parent,
            "criteria": {i: {"trigger": "minecraft:inventory_changed", "conditions": {"items": [{"items": lg(i)}]}} for i in items},
            "requirements": [items],
        })
    adv("open_for_business", "shop_counter", ["shop_counter", "vending_machine", "price_board"], lg("postal/special_delivery"))
    adv("cashier", "till", ["till", "receipt"], lg("postal/open_for_business"))
    adv("order_up", "order_lectern", ["order_lectern", "stock_catalog"], lg("postal/open_for_business"), "goal")


def main():
    gen_counter()
    gen_vending()
    gen_board()
    gen_lectern()
    gen_till()
    gen_items()
    for name, recipe in RECIPES.items():
        write_json(DATA / "recipe/crafting/postal" / ("%s.json" % name), recipe)
    advancements()
    print("Wrote the Postal chat 4 assets and data.")


if __name__ == "__main__":
    main()

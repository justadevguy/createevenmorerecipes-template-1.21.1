#!/usr/bin/env python3
"""Trolley Automation chat 5 (stock orders): textures, models, blockstates, loot tables, recipes and the `trolley_orders`
advancement of the Freight Requester, Stock Loading Station, Restock Station, Freight Board, Address Switch and Order
Ticket (never hand-edit them; guide/systems/trolley.md "Trolley Automation chat 5").

Usage (from the repo root, needs Pillow):

    python3 tools/trolley/gen_trolley_a5.py

Reuses the helpers of `gen_trolley_chat1.py`, `gen_trolley_x1.py` (icons, advancement) and `gen_trolley_a2.py`
(shapeless). The Address Switch reuses the Rail Switch's arm models. Deterministic: a rerun leaves `git status` clean.
Lang keys are not written here (tools/lang_add.py).
"""

import sys
from pathlib import Path

HERE = Path(__file__).resolve().parent
sys.path.insert(0, str(HERE))
from gen_trolley_chat1 import (  # noqa: E402
    ASSETS, B, DATA, DIRS, I, MECH, RAIL_TEX, TEX_BLOCK, TEX_ITEM, arm, arrow, bm, box, lg, loot, model, panel, part, ref,
    save, write_json)
from gen_trolley_x1 import advancement, icon  # noqa: E402
from gen_trolley_a2 import shapeless  # noqa: E402

TICKET = [
    "                ",
    "                ",
    "                ",
    "  kkkkkkkkkkkk  ",
    "  kppppppppppk  ",
    "  kprrrrrrrppk  ",
    "  kppppppppppk  ",
    "   kprrrrrppk   ",
    "  kppppppppppk  ",
    "  kprrrrpppbbk  ",
    "  kpppppppppbk  ",
    "  kkkkkkkkkkkk  ",
    "                ",
    "                ",
    "                ",
    "                ",
]
TICKET_PALETTE = {"k": (90, 66, 30), "p": (240, 226, 186), "r": (110, 84, 40), "b": (60, 110, 180)}


def textures():
    save(icon(TICKET, TICKET_PALETTE), TEX_ITEM / "order_ticket.png")
    save(panel((96, 60, 130), (176, 134, 210), 700, border=(48, 28, 66), rivets=True, stripes=4), TEX_BLOCK / "requester_hub.png")
    mast = panel((60, 60, 70), (130, 130, 146), 701, border=(30, 30, 36))
    for x in range(4, 12):
        mast.putpixel((x, 3), (240, 210, 90, 255))
        mast.putpixel((x, 6), (240, 210, 90, 255))
    save(mast, TEX_BLOCK / "requester_mast.png")
    save(panel((150, 84, 36), (228, 148, 80), 702, border=(78, 42, 16), rivets=True), TEX_BLOCK / "stock_hub.png")
    save(arrow(panel((66, 70, 130), (124, 140, 214), 703, border=(150, 84, 36)), (20, 24, 62), up=False), TEX_BLOCK / "stock_flange.png")
    save(panel((44, 100, 60), (108, 180, 122), 704, border=(20, 56, 30), rivets=True), TEX_BLOCK / "restock_hub.png")
    save(arrow(panel((130, 84, 36), (214, 160, 90), 705, border=(30, 80, 44)), (60, 34, 10), up=True), TEX_BLOCK / "restock_flange.png")
    board = panel((60, 42, 28), (116, 84, 54), 706, border=(34, 22, 12))
    for y in (4, 7, 10):
        for x in range(3, 13 - (y % 3)):
            board.putpixel((x, y), (232, 228, 206, 255))
    save(board, TEX_BLOCK / "freight_board.png")
    save(panel((130, 110, 40), (214, 190, 92), 707, border=(70, 56, 14), rivets=True, stripes=5), TEX_BLOCK / "address_hub.png")


CORE = ((3, 3, 3), (13, 13, 13))


def station_models(name, hub, flange):
    tex = dict(RAIL_TEX, hub=B + hub, flange_mode=B + flange)
    for d in DIRS:
        bm("%s_%s" % (name, d), model([box(*CORE, "#hub"), part(d, (4, 4, 2), (12, 12, 3), "#beam"),
                                       part(d, (2, 2, 0), (14, 14, 2), "#flange_mode")], tex, "#flange_mode"))
    bm(name + "_item", model([box(*CORE, "#hub"), part("down", (4, 4, 2), (12, 12, 3), "#beam"),
                              part("down", (2, 2, 0), (14, 14, 2), "#flange_mode")] + arm("east") + arm("west"), tex, "#flange_mode"))


def models():
    write_json(ASSETS / "models/item/order_ticket.json", {"parent": "minecraft:item/generated", "textures": {"layer0": I + "order_ticket"}})
    tex = dict(RAIL_TEX, hub=B + "requester_hub", mast=B + "requester_mast")
    parts = [box(*CORE, "#hub"), box((6, 13, 6), (10, 15, 10), "#mast"), box((4, 15, 4), (12, 16, 12), "#mast")]
    bm("requester", model(parts, tex, "#hub"))
    bm("requester_item", model(parts + arm("east") + arm("west"), tex, "#hub"))
    station_models("stock_station", "stock_hub", "stock_flange")
    station_models("restock_station", "restock_hub", "restock_flange")
    btex = dict(RAIL_TEX, hub=B + "freight_board")
    slab = [box((2, 2, 5), (14, 14, 11), "#hub")]
    bm("freight_board", model(slab, btex, "#hub"))
    bm("freight_board_item", model(slab + arm("east") + arm("west"), btex, "#hub"))
    stex = dict(RAIL_TEX, hub=B + "address_hub")
    bm("address_switch_core", model([box(*CORE, "#hub")], stex, "#hub"))
    bm("address_switch_item", model([box(*CORE, "#hub")] + arm("east") + arm("west"), stex, "#hub"))


def block_files():
    arms = [{"when": {d: "true"}, "apply": {"model": ref("rail_arm_" + d)}} for d in DIRS]
    states = ASSETS / "blockstates"
    write_json(states / "freight_requester.json", {"multipart": [{"apply": {"model": ref("requester")}}] + arms})
    write_json(states / "freight_board.json", {"multipart": [{"apply": {"model": ref("freight_board")}}] + arms})
    for bid, name in (("stock_loading_station", "stock_station"), ("restock_station", "restock_station")):
        write_json(states / (bid + ".json"), {"multipart": [
            {"when": {"facing": d}, "apply": {"model": ref("%s_%s" % (name, d))}} for d in DIRS] + arms})
    write_json(states / "address_switch.json", {"multipart": [{"apply": {"model": ref("address_switch_core")}}] + [
        {"when": {"output": d, "powered": powered}, "apply": {"model": ref("switch_%s_%s" % (kind, d))}}
        for d in DIRS for powered, kind in (("false", "output"), ("true", "forced"))] + arms})
    for bid, item_model in (("freight_requester", "requester_item"), ("stock_loading_station", "stock_station_item"),
                            ("restock_station", "restock_station_item"), ("freight_board", "freight_board_item"),
                            ("address_switch", "address_switch_item")):
        write_json(ASSETS / "models/item" / (bid + ".json"), {"parent": ref(item_model)})
        loot(bid)


# Pre-Bronze (Frontier): stock networks are Brass (Stock Link / Precision Mechanism).
RECIPES = {
    "order_ticket": shapeless("order_ticket", "minecraft:paper", "create:iron_sheet", "minecraft:yellow_dye"),
    "freight_requester": shapeless("freight_requester", lg("overhead_rail"), "create:stock_link", "create:precision_mechanism"),
    "stock_loading_station": shapeless("stock_loading_station", lg("loading_station"), "create:stock_link", "minecraft:comparator"),
    "restock_station": shapeless("restock_station", lg("loading_station"), "create:stock_link", "minecraft:observer"),
    "freight_board": shapeless("freight_board", lg("trolley_detector"), "create:precision_mechanism", "minecraft:paper"),
    "address_switch": shapeless("address_switch", lg("rail_switch"), "create:package_filter", MECH),
}


def main():
    textures()
    models()
    block_files()
    for name, recipe in RECIPES.items():
        write_json(DATA / "recipe/crafting/trolley" / ("%s.json" % name), recipe)
    advancement("trolley_orders", "order_ticket", list(RECIPES))
    print("Wrote the Trolley Automation chat 5 assets and data.")


if __name__ == "__main__":
    main()

#!/usr/bin/env python3
"""Generates Vanilla+ Logistics (Postal) chat 1's assets and data (never hand-edit them): Package Bag, Bronze / Steel /
Titanium Courier Bag, Package Crate, Address Stamp, Address Book, Delivery Bell, their recipes and the `postal/*` advancements.

Usage (from the repo root, needs Pillow):

    python3 tools/postal/gen_postal_chat1.py

Writes item textures + models (`textures/item/<id>.png`, `models/item/<id>.json`), the crate's textures / block model / blockstate /
item model / loot table (copies its contents with `copy_components`), the bell's two textures + two block models / blockstate /
item model / loot table, `recipe/crafting/postal/<id>.json` and `advancement/postal/*.json`. Deterministic, so a rerun leaves
`git status` clean. Lang keys are not written here (tools/lang_add.py once, then hand-edited).
"""

import sys
from pathlib import Path

from PIL import Image

sys.path.insert(0, str(Path(__file__).resolve().parent.parent / "logistics2"))
from gen_logistics2_chat1 import (ASSETS, DATA, MOD, item, lerp, loot, save, tag, write_json)  # noqa: E402

TEX = ASSETS / "textures"


def lg(name):
    return "%s:%s" % (MOD, name)


def rect(img, x0, y0, x1, y1, colour):
    px = img.load()
    for y in range(y0, y1 + 1):
        for x in range(x0, x1 + 1):
            px[x, y] = colour + (255,)


def blank():
    return Image.new("RGBA", (16, 16), (0, 0, 0, 0))


def item_model(name, parent="minecraft:item/generated"):
    write_json(ASSETS / "models/item" / ("%s.json" % name), {"parent": parent, "textures": {"layer0": "%s:item/%s" % (MOD, name)}})


# ---- Bags: a satchel with a flap, a strap and a buckle; the tier changes the leather and buckle colours ----
BAGS = {
    "package_bag": {"body": (150, 104, 62), "dark": (98, 64, 36), "buckle": (214, 196, 150)},
    "bronze_courier_bag": {"body": (170, 106, 52), "dark": (108, 62, 28), "buckle": (232, 168, 84)},
    "steel_courier_bag": {"body": (112, 118, 130), "dark": (66, 72, 84), "buckle": (214, 220, 230)},
    "titanium_courier_bag": {"body": (96, 112, 146), "dark": (52, 62, 92), "buckle": (176, 214, 255)},
}


def gen_bag(name, spec):
    img = blank()
    rect(img, 2, 4, 13, 14, spec["dark"])            # outline
    rect(img, 3, 5, 12, 13, spec["body"])            # body
    rect(img, 3, 5, 12, 8, lerp(spec["body"], (255, 255, 255), 0.18))  # flap
    rect(img, 3, 9, 12, 9, spec["dark"])             # flap edge
    rect(img, 5, 1, 6, 4, spec["dark"])              # strap, left
    rect(img, 9, 1, 10, 4, spec["dark"])             # strap, right
    rect(img, 5, 1, 10, 2, spec["dark"])
    rect(img, 7, 8, 8, 10, spec["buckle"])           # buckle
    rect(img, 11, 11, 12, 13, lerp(spec["body"], spec["dark"], 0.5))  # shading, bottom right
    save(img, TEX / "item" / ("%s.png" % name))
    item_model(name)


def gen_stamp():
    img = blank()
    rect(img, 6, 1, 9, 7, (122, 78, 44))             # wooden handle
    rect(img, 7, 2, 8, 6, (160, 108, 62))
    rect(img, 4, 8, 11, 9, (70, 70, 78))             # metal collar
    rect(img, 3, 10, 12, 13, (186, 52, 46))          # rubber face
    rect(img, 3, 10, 12, 10, (222, 92, 80))
    rect(img, 3, 14, 12, 14, (230, 226, 210))        # ink mark on the paper
    rect(img, 5, 14, 10, 14, (186, 52, 46))
    save(img, TEX / "item/address_stamp.png")
    item_model("address_stamp")


def gen_book():
    img = blank()
    rect(img, 3, 1, 12, 14, (70, 40, 24))            # cover outline
    rect(img, 4, 2, 12, 13, (140, 52, 40))           # cover
    rect(img, 3, 1, 4, 14, (96, 30, 24))             # spine
    rect(img, 5, 2, 12, 2, (176, 78, 60))
    rect(img, 6, 5, 11, 9, (232, 214, 150))          # label plate
    rect(img, 7, 6, 10, 6, (96, 70, 40))             # lines of an address
    rect(img, 7, 8, 9, 8, (96, 70, 40))
    rect(img, 11, 10, 11, 13, (230, 226, 210))       # page edges
    save(img, TEX / "item/address_book.png")
    item_model("address_book")


# ---- Package Crate: cardboard-and-timber box ----
def gen_crate():
    side = Image.new("RGBA", (16, 16))
    px = side.load()
    for y in range(16):
        for x in range(16):
            base = (196, 150, 96) if (x + y) % 7 else (184, 138, 86)
            px[x, y] = base + (255,)
    for i in range(16):                               # timber frame
        for edge in (0, 15):
            px[i, edge] = (112, 76, 40, 255)
            px[edge, i] = (112, 76, 40, 255)
    for i in range(1, 15):
        px[i, 1] = (150, 104, 62, 255)
        px[1, i] = (150, 104, 62, 255)
    rect(side, 6, 6, 9, 9, (230, 226, 210))          # address label
    rect(side, 7, 7, 8, 7, (96, 88, 74))
    save(side, TEX / "block/package_crate_side.png")
    top = side.copy()
    rect(top, 6, 6, 9, 9, (196, 150, 96))
    rect(top, 2, 7, 13, 8, (214, 170, 118))          # tape strip
    save(top, TEX / "block/package_crate_top.png")
    write_json(ASSETS / "models/block/package_crate.json", {
        "parent": "minecraft:block/cube_column",
        "textures": {"end": "%s:block/package_crate_top" % MOD, "side": "%s:block/package_crate_side" % MOD},
    })
    write_json(ASSETS / "blockstates/package_crate.json", {"variants": {"": {"model": "%s:block/package_crate" % MOD}}})
    write_json(ASSETS / "models/item/package_crate.json", {"parent": "%s:block/package_crate" % MOD})
    write_json(DATA / "loot_table/blocks/package_crate.json", {
        "type": "minecraft:block",
        "pools": [{
            "bonus_rolls": 0.0,
            "conditions": [{"condition": "minecraft:survives_explosion"}],
            "entries": [{
                "type": "minecraft:item", "name": lg("package_crate"),
                "functions": [{"function": "minecraft:copy_components", "source": "block_entity", "include": ["minecraft:container"]}],
            }],
            "rolls": 1.0,
        }],
        "random_sequence": "%s:blocks/package_crate" % MOD,
    })


# ---- Delivery Bell ----
def gen_bell():
    for suffix, body, light in (("", (214, 168, 52), (255, 226, 120)), ("_powered", (255, 214, 92), (255, 250, 190))):
        img = Image.new("RGBA", (16, 16))
        px = img.load()
        for y in range(16):
            for x in range(16):
                t = (x / 15) * 0.6 + (y / 15) * 0.2
                px[x, y] = lerp(light, body, t) + (255,)
        for i in range(16):
            px[i, 15] = lerp(body, (90, 60, 10), 0.6) + (255,)
        save(img, TEX / ("block/delivery_bell%s.png" % suffix))
        faces = lambda: {d: {"texture": "#bell"} for d in ("north", "south", "east", "west", "up", "down")}
        write_json(ASSETS / "models/block" / ("delivery_bell%s.json" % suffix), {
            "textures": {"bell": "%s:block/delivery_bell%s" % (MOD, suffix), "particle": "%s:block/delivery_bell%s" % (MOD, suffix)},
            "elements": [
                {"from": [4, 0, 4], "to": [12, 3, 12], "faces": faces()},     # lip
                {"from": [5, 3, 5], "to": [11, 10, 11], "faces": faces()},    # body
                {"from": [6, 10, 6], "to": [10, 13, 10], "faces": faces()},   # shoulder
                {"from": [7, 13, 7], "to": [9, 14, 9], "faces": faces()},     # loop
                {"from": [7, 1, 7], "to": [9, 4, 9], "faces": faces()},       # clapper
            ],
        })
    write_json(ASSETS / "blockstates/delivery_bell.json", {"variants": {
        "powered=false": {"model": "%s:block/delivery_bell" % MOD},
        "powered=true": {"model": "%s:block/delivery_bell_powered" % MOD},
    }})
    write_json(ASSETS / "models/item/delivery_bell.json", {"parent": "%s:block/delivery_bell" % MOD})
    loot("delivery_bell")


# ---- Recipes ----
def shaped(pattern, key, result, count=1):
    return {"type": "minecraft:crafting_shaped", "category": "misc", "pattern": pattern, "key": key,
            "result": {"count": count, "id": lg(result)}}


def shapeless(ingredients, result, count=1):
    return {"type": "minecraft:crafting_shapeless", "category": "misc", "ingredients": ingredients,
            "result": {"count": count, "id": lg(result)}}


def tier(metal, plates):
    # Cardboard + leather + string like the plain bag, with gated sheets and a Thermal Mechanism for the tier.
    return shaped(["SPS", "LTL", "CPC" if plates == 2 else "PCP"],
                  {"S": item("minecraft:string"), "L": item("minecraft:leather"), "C": item("create:cardboard"),
                   "P": tag("%s:gated/plates/%s" % (MOD, metal)), "T": item(lg("thermal_mechanism"))},
                  "%s_courier_bag" % metal)


RECIPES = {
    "package_bag": shaped([" S ", "CLC", "CCC"],
                          {"S": item("minecraft:string"), "L": item("minecraft:leather"), "C": item("create:cardboard")}, "package_bag"),
    "bronze_courier_bag": tier("bronze", 2),
    "steel_courier_bag": tier("steel", 3),
    "titanium_courier_bag": tier("titanium", 3),
    "package_crate": shapeless([item("minecraft:barrel")] + [item("create:cardboard")] * 4, "package_crate"),
    "address_stamp": shapeless([item("minecraft:name_tag"), item("minecraft:ink_sac"), item("minecraft:stick"),
                                item("minecraft:copper_ingot")], "address_stamp"),
    "address_book": shapeless([item("minecraft:book"), item("minecraft:ink_sac"), item("create:package_filter")], "address_book"),
    "delivery_bell": shapeless([item("minecraft:bell"), item("minecraft:redstone"), item("create:package_filter")], "delivery_bell"),
}


def advancements():
    def adv(name, icon, items, parent, frame="task"):
        write_json(DATA / "advancement/postal" / ("%s.json" % name), {
            "display": {
                "icon": {"id": lg(icon)},
                "title": {"translate": "advancements.%s.postal.%s.title" % (MOD, name)},
                "description": {"translate": "advancements.%s.postal.%s.description" % (MOD, name)},
                "frame": frame, "show_toast": True, "announce_to_chat": True, "hidden": False,
            },
            "parent": parent,
            "criteria": {i: {"trigger": "minecraft:inventory_changed", "conditions": {"items": [{"items": lg(i)}]}} for i in items},
            "requirements": [items],
        })
    adv("special_delivery", "package_bag", ["package_bag", "package_crate"], lg("kinetic/parcel_service"))
    adv("courier_career", "steel_courier_bag", ["bronze_courier_bag", "steel_courier_bag", "titanium_courier_bag"], lg("postal/special_delivery"))
    adv("return_to_sender", "address_stamp", ["address_stamp", "address_book", "delivery_bell"], lg("postal/special_delivery"))


def main():
    for name, spec in BAGS.items():
        gen_bag(name, spec)
    gen_stamp()
    gen_book()
    gen_crate()
    gen_bell()
    for name, recipe in RECIPES.items():
        write_json(DATA / "recipe/crafting/postal" / ("%s.json" % name), recipe)
    advancements()
    print("Wrote the Postal chat 1 assets and data.")


if __name__ == "__main__":
    main()

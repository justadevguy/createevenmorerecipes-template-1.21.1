#!/usr/bin/env python3
"""Generates Vanilla+ Logistics (Postal) chat 2's assets and data (never hand-edit them): Mailbox, Mail Slot, Parcel Cart,
Freight Cart, Cart Stop Rail, Cart Dock and Package Shelf: textures, models, blockstates, loot tables, recipes in
`recipe/crafting/postal/` and the `postal/*` advancements of this chat.

Usage (from the repo root, needs Pillow and the Minecraft client jar in the Gradle cache):

    python3 tools/postal/gen_postal_chat2.py

The cart entity textures and the rail textures are the vanilla minecart / powered rail textures recoloured by luminance. Block
and item textures are drawn here. Deterministic, so a rerun leaves `git status` clean. Lang keys are not written here
(tools/lang_add.py once, then hand-edited). The Package Crate shown inside the carts is chat 1's.
"""

import io
import os
import sys
import zipfile
from pathlib import Path

from PIL import Image

sys.path.insert(0, str(Path(__file__).resolve().parent.parent / "logistics2"))
from gen_logistics2_chat1 import (ASSETS, DATA, MOD, item, lerp, loot, recolour, save, tag, write_json)  # noqa: E402

TEX = ASSETS / "textures"
CLIENT_JAR = Path(os.path.expanduser("~/.gradle/caches/neoformruntime/artifacts/minecraft_1.21.1_client.jar"))
FACING_Y = {"north": 0, "east": 90, "south": 180, "west": 270}


def lg(name):
    return "%s:%s" % (MOD, name)


def vanilla_image(path):
    if not CLIENT_JAR.exists():
        raise SystemExit("the Minecraft client jar is not in the Gradle cache; run ./gradlew compileJava first")
    with zipfile.ZipFile(CLIENT_JAR) as z:
        return Image.open(io.BytesIO(z.read(path))).convert("RGBA")


def vanilla_json(path):
    import json
    with zipfile.ZipFile(CLIENT_JAR) as z:
        return json.loads(z.read(path))


def rect(img, x0, y0, x1, y1, colour):
    px = img.load()
    for y in range(y0, y1 + 1):
        for x in range(x0, x1 + 1):
            px[x, y] = colour + (255,)


def blank():
    return Image.new("RGBA", (16, 16), (0, 0, 0, 0))


def solid(colour, noise=None):
    """A 16x16 plate of one colour; `noise` = (colour, step) speckles every `step`-th diagonal."""
    img = Image.new("RGBA", (16, 16), colour + (255,))
    if noise:
        px = img.load()
        for y in range(16):
            for x in range(16):
                if (x * 3 + y * 5) % noise[1] == 0:
                    px[x, y] = noise[0] + (255,)
    return img


def frame(img, edge):
    for i in range(16):
        for e in (0, 15):
            img.putpixel((i, e), edge + (255,))
            img.putpixel((e, i), edge + (255,))
    return img


def item_model(name, parent="minecraft:item/generated", tex=None):
    write_json(ASSETS / "models/item" / ("%s.json" % name), {"parent": parent, "textures": {"layer0": "%s:%s" % (MOD, tex or "item/" + name)}})


def element(frm, to, textures):
    """A box; `textures` maps a face name to a texture variable, or "*" for the rest."""
    default = textures.get("*")
    faces = {}
    for face in ("north", "south", "east", "west", "up", "down"):
        t = textures.get(face, default)
        if t:
            faces[face] = {"texture": "#" + t}
    return {"from": frm, "to": to, "faces": faces}


def rotated_variants(prefix, models):
    """Blockstate variants for FACING (y rotation) over each key of `models` (state string -> model id)."""
    variants = {}
    for facing, y in FACING_Y.items():
        for state, model in models.items():
            key = "facing=%s%s" % (facing, "," + state if state else "")
            variants[key] = {"model": model, "y": y} if y else {"model": model}
    write_json(ASSETS / "blockstates" / ("%s.json" % prefix), {"variants": variants})


# ---- Mailbox ----
def gen_mailbox():
    body = frame(solid((176, 52, 44), ((196, 70, 58), 11)), (110, 30, 26))
    save(body, TEX / "block/mailbox_body.png")
    front = body.copy()
    rect(front, 3, 5, 12, 6, (60, 24, 22))                 # letter slot
    rect(front, 6, 10, 9, 11, (230, 196, 90))             # handle
    save(front, TEX / "block/mailbox_front.png")
    save(frame(solid((70, 62, 56), ((86, 76, 68), 9)), (40, 36, 32)), TEX / "block/mailbox_pole.png")
    save(frame(solid((240, 200, 40)), (170, 130, 20)), TEX / "block/mailbox_flag.png")
    for suffix, flag_box in (("", ([13, 6, 6], [14, 10, 10])), ("_flag", ([13, 12, 6], [14, 16, 10]))):
        tex = {"body": "%s:block/mailbox_body" % MOD, "front": "%s:block/mailbox_front" % MOD,
               "pole": "%s:block/mailbox_pole" % MOD, "flag": "%s:block/mailbox_flag" % MOD,
               "particle": "%s:block/mailbox_body" % MOD}
        write_json(ASSETS / "models/block" / ("mailbox%s.json" % suffix), {
            "textures": tex,
            "elements": [
                element([7, 0, 7], [9, 8, 9], {"*": "pole"}),
                element([3, 8, 3], [13, 15, 13], {"north": "front", "*": "body"}),
                element([13, 10, 7], [14, 12, 9], {"*": "flag"}),
                element(*flag_box, {"*": "flag"}),
            ],
        })
    variants = {}
    for facing, y in FACING_Y.items():
        for flag, model in (("false", "mailbox"), ("true", "mailbox_flag")):
            v = {"model": lg("block/" + model)}
            if y:
                v["y"] = y
            variants["facing=%s,flag=%s" % (facing, flag)] = v
    write_json(ASSETS / "blockstates/mailbox.json", {"variants": variants})
    write_json(ASSETS / "models/item/mailbox.json", {"parent": lg("block/mailbox_flag")})
    loot("mailbox")


# ---- Mail Slot ----
def gen_mail_slot():
    side = frame(solid((196, 160, 70), ((214, 178, 88), 11)), (120, 90, 30))
    save(side, TEX / "block/mail_slot_side.png")
    front = side.copy()
    rect(front, 2, 6, 13, 9, (40, 30, 20))               # the slot
    rect(front, 2, 6, 13, 6, (24, 18, 12))
    for x, y in ((1, 1), (14, 1), (1, 14), (14, 14)):     # rivets
        front.putpixel((x, y), (250, 230, 150, 255))
    save(front, TEX / "block/mail_slot_front.png")
    write_json(ASSETS / "models/block/mail_slot.json", {
        "textures": {"front": lg("block/mail_slot_front"), "side": lg("block/mail_slot_side"), "particle": lg("block/mail_slot_side")},
        "elements": [element([2, 4, 12], [14, 12, 16], {"north": "front", "*": "side"})],
    })
    rotated_variants("mail_slot", {"": lg("block/mail_slot")})
    write_json(ASSETS / "models/item/mail_slot.json", {"parent": lg("block/mail_slot")})
    loot("mail_slot")


# ---- Package Shelf ----
def gen_shelf():
    wood = Image.new("RGBA", (16, 16))
    px = wood.load()
    for y in range(16):
        for x in range(16):
            base = (176, 134, 80) if (y // 4) % 2 == 0 else (164, 122, 72)
            if (x + y * 3) % 13 == 0:
                base = (146, 106, 62)
            px[x, y] = base + (255,)
    for i in range(16):
        px[i, 3] = px[i, 7] = px[i, 11] = px[i, 15] = (120, 84, 44, 255)
    save(wood, TEX / "block/package_shelf.png")
    write_json(ASSETS / "models/block/package_shelf.json", {
        "textures": {"wood": lg("block/package_shelf"), "particle": lg("block/package_shelf")},
        "elements": [
            element([0, 0, 12], [16, 16, 16], {"*": "wood"}),           # back panel
            element([0, 0, 4], [16, 2, 12], {"*": "wood"}),             # bottom board
            element([0, 8, 4], [16, 10, 12], {"*": "wood"}),            # middle board
            element([0, 2, 4], [1, 16, 12], {"*": "wood"}),             # left upright
            element([15, 2, 4], [16, 16, 12], {"*": "wood"}),           # right upright
        ],
    })
    rotated_variants("package_shelf", {"": lg("block/package_shelf")})
    write_json(ASSETS / "models/item/package_shelf.json", {"parent": lg("block/package_shelf")})
    loot("package_shelf")


# ---- Cart Dock ----
def arrow(img, up, colour):
    for i in range(5):                                    # head
        for x in range(7 - i, 9 + i):
            y = 3 + i if up else 12 - i
            img.putpixel((x, y), colour + (255,))
    rect(img, 7, 8, 8, 12, colour) if up else rect(img, 7, 3, 8, 7, colour)


def gen_dock():
    side = frame(solid((92, 98, 108), ((108, 114, 124), 7)), (48, 52, 60))
    save(side, TEX / "block/cart_dock_side.png")
    top = frame(solid((112, 118, 128), ((126, 132, 142), 9)), (56, 60, 70))
    rect(top, 5, 5, 10, 10, (70, 76, 86))
    save(top, TEX / "block/cart_dock_top.png")
    for name, colour, up in (("unload", (96, 214, 120), False), ("load", (238, 168, 64), True)):
        front = frame(solid((60, 64, 74)), (36, 38, 46))
        rect(front, 2, 2, 13, 13, (44, 48, 56))
        arrow(front, up, colour)
        save(front, TEX / ("block/cart_dock_front_%s.png" % name))
        write_json(ASSETS / "models/block" / ("cart_dock_%s.json" % name), {
            "parent": "minecraft:block/orientable",
            "textures": {"front": lg("block/cart_dock_front_%s" % name), "side": lg("block/cart_dock_side"),
                         "top": lg("block/cart_dock_top"), "particle": lg("block/cart_dock_side")},
        })
    variants = {}
    for facing, y in FACING_Y.items():
        for load, model in (("false", "cart_dock_unload"), ("true", "cart_dock_load")):
            v = {"model": lg("block/" + model)}
            if y:
                v["y"] = y
            variants["facing=%s,load=%s" % (facing, load)] = v
    write_json(ASSETS / "blockstates/cart_dock.json", {"variants": variants})
    write_json(ASSETS / "models/item/cart_dock.json", {"parent": lg("block/cart_dock_unload")})
    loot("cart_dock")


# ---- Cart Stop Rail: the vanilla Powered Rail recoloured (red when stopping, green when passing) ----
def gen_rail():
    for suffix, dark, light in (("", (60, 14, 14), (230, 90, 70)), ("_on", (14, 56, 28), (110, 236, 130))):
        src = vanilla_image("assets/minecraft/textures/block/powered_rail%s.png" % suffix)
        save(recolour(src, dark, light), TEX / ("block/cart_stop_rail%s.png" % suffix))
    models = {"": "minecraft:block/rail_flat", "_raised_ne": "minecraft:block/template_rail_raised_ne",
              "_raised_sw": "minecraft:block/template_rail_raised_sw"}
    for on in ("", "_on"):
        for suffix, parent in models.items():
            write_json(ASSETS / "models/block" / ("cart_stop_rail%s%s.json" % (on, suffix)),
                       {"parent": parent, "render_type": "minecraft:cutout",
                        "textures": {"rail": lg("block/cart_stop_rail%s" % on)}})
    variants = {}
    vanilla = vanilla_json("assets/minecraft/blockstates/powered_rail.json")["variants"]
    for key, value in vanilla.items():
        model = value["model"].replace("minecraft:block/powered_rail", lg("block/cart_stop_rail"))
        variants[key] = dict(value, model=model)
    write_json(ASSETS / "blockstates/cart_stop_rail.json", {"variants": variants})
    write_json(ASSETS / "models/item/cart_stop_rail.json", {"parent": "minecraft:item/generated", "textures": {"layer0": lg("block/cart_stop_rail")}})
    loot("cart_stop_rail")


# ---- Carts: entity textures from the minecart, item icons drawn ----
def gen_carts():
    minecart = vanilla_image("assets/minecraft/textures/entity/minecart.png")
    save(recolour(minecart, (70, 44, 24), (214, 168, 104)), TEX / "entity/parcel_cart.png")
    save(recolour(minecart, (30, 36, 52), (150, 176, 214)), TEX / "entity/freight_cart.png")
    for name, body, trim, crate in (("parcel_cart", (120, 120, 126), (80, 80, 88), (196, 150, 96)),
                                    ("freight_cart", (92, 106, 140), (54, 64, 92), (150, 170, 210))):
        img = blank()
        rect(img, 1, 9, 14, 13, trim)                     # cart tub outline
        rect(img, 2, 10, 13, 12, body)
        rect(img, 3, 3, 12, 8, (70, 50, 30) if name == "parcel_cart" else (40, 50, 74))  # crate outline
        rect(img, 4, 4, 11, 7, crate)
        rect(img, 4, 5, 11, 5, lerp(crate, (255, 255, 255), 0.25))
        rect(img, 7, 4, 8, 7, lerp(crate, (60, 40, 20), 0.35))   # tape
        rect(img, 3, 14, 5, 15, (44, 44, 50))             # wheels
        rect(img, 10, 14, 12, 15, (44, 44, 50))
        save(img, TEX / ("item/%s.png" % name))
        item_model(name)


# ---- Recipes ----
def shaped(pattern, key, result, count=1):
    return {"type": "minecraft:crafting_shaped", "category": "misc", "pattern": pattern, "key": key,
            "result": {"count": count, "id": lg(result)}}


def shapeless(ingredients, result, count=1):
    return {"type": "minecraft:crafting_shapeless", "category": "misc", "ingredients": ingredients,
            "result": {"count": count, "id": lg(result)}}


RECIPES = {
    # Core blocks: vanilla items, cardboard and Create's Package Filter, no mechanism.
    "mailbox": shaped([" R ", "CFC", " I "],
                      {"R": item("minecraft:red_dye"), "C": item("create:cardboard"), "F": item("create:package_filter"),
                       "I": item("minecraft:iron_ingot")}, "mailbox"),
    "mail_slot": shaped(["ICI", "IFI"],
                        {"I": item("minecraft:iron_ingot"), "C": item("create:cardboard"), "F": item("create:package_filter")}, "mail_slot"),
    "package_shelf": shaped(["SSS", "C C"], {"S": tag("minecraft:wooden_slabs"), "C": item("create:cardboard")}, "package_shelf"),
    "parcel_cart": shapeless([item("minecraft:minecart"), item(lg("package_crate"))], "parcel_cart"),
    "cart_stop_rail": shapeless([item("minecraft:powered_rail"), item("minecraft:redstone_torch")], "cart_stop_rail"),
    # Mid block: the Logistics Mechanism.
    "cart_dock": shaped([" M ", "BHB", "SSS"],
                        {"M": item(lg("logistics_mechanism")), "B": item("create:brass_ingot"), "H": item("minecraft:hopper"),
                         "S": item("minecraft:stone")}, "cart_dock"),
    # Upper tier: gated Steel sheets and a Thermal Mechanism, on top of a Parcel Cart.
    "freight_cart": shaped(["PTP", "CXC"],
                           {"P": tag("%s:gated/plates/steel" % MOD), "T": item(lg("thermal_mechanism")),
                            "C": item("create:cardboard"), "X": item(lg("parcel_cart"))}, "freight_cart"),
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
    adv("you_have_mail", "mailbox", ["mailbox", "mail_slot", "package_shelf"], lg("postal/special_delivery"))
    adv("rail_post", "parcel_cart", ["parcel_cart", "cart_stop_rail", "cart_dock"], lg("postal/special_delivery"))
    adv("freight_forward", "freight_cart", ["freight_cart"], lg("postal/rail_post"), "goal")


def main():
    gen_mailbox()
    gen_mail_slot()
    gen_shelf()
    gen_dock()
    gen_rail()
    gen_carts()
    for name, recipe in RECIPES.items():
        write_json(DATA / "recipe/crafting/postal" / ("%s.json" % name), recipe)
    advancements()
    print("Wrote the Postal chat 2 assets and data.")


if __name__ == "__main__":
    main()

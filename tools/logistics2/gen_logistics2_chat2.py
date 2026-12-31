#!/usr/bin/env python3
"""Generates Logistics II chat 2's assets and data (never hand-edit them): Address Relabeler, Package Scanner, Order Reader,
Parcel Locker, Order Slip, Order Remote and the `parcel_service` advancement.

Usage (from the repo root, needs Pillow and Create's jar in the Gradle cache):

    python3 tools/logistics2/gen_logistics2_chat2.py

Writes, per inline block (relabeler, scanner, reader): textures (Create's casing recoloured, an arrow on top, a port on the
front and an inlet on the back), block model, blockstate (facing, and powered for the scanner), item model and loot table;
for the Parcel Locker: copies of the Compressed Frogport's models and recoloured textures; for the two items: texture and
item model; `recipe/crafting/logistics2/<id>.json`; `advancement/kinetic/parcel_service.json`. Deterministic, so a rerun leaves
`git status` clean. Lang keys are not written here (tools/lang_add.py once, then hand-edited).
"""

import json
import sys
from pathlib import Path

from PIL import Image

sys.path.insert(0, str(Path(__file__).resolve().parent))
from gen_logistics2_chat1 import (ASSETS, DATA, MOD, item, jar_image, loot, lerp, recolour, save,  # noqa: E402
                                  write_json)


def px_rect(img, x0, y0, x1, y1, colour):
    """Fills x0..x1, y0..y1 inclusive."""
    px = img.load()
    for y in range(y0, y1 + 1):
        for x in range(x0, x1 + 1):
            px[x, y] = colour + (255,)


def arrow(img, colour):
    """An arrow pointing up (the front of the block) on a 16x16 top texture."""
    px_rect(img, 7, 7, 8, 13, colour)
    for row, half in enumerate((0, 1, 2, 3)):
        px_rect(img, 7 - half, 3 + row, 8 + half, 3 + row, colour)


def port(img, rim, hole, slit=False):
    """A dark opening in the middle of a face with a rim: square, or a wide slit for slips."""
    if slit:
        x0, x1, y0, y1 = 3, 12, 6, 9
    else:
        x0, x1, y0, y1 = 5, 10, 5, 10
    px = img.load()
    for y in range(y0, y1 + 1):
        for x in range(x0, x1 + 1):
            edge = x in (x0, x1) or y in (y0, y1)
            px[x, y] = (rim if edge else hole) + (255,)


# id -> ramp of the casing, accent colour of the arrow and rim, slit-shaped ports, extra powered lens
INLINE = {
    "address_relabeler": {"dark": (58, 30, 8), "light": (240, 170, 90), "accent": (255, 214, 92), "slit": False, "powered": False},
    "package_scanner": {"dark": (10, 44, 52), "light": (120, 205, 220), "accent": (120, 235, 245), "slit": False, "powered": True},
    "order_reader": {"dark": (40, 22, 60), "light": (190, 150, 235), "accent": (255, 190, 255), "slit": True, "powered": False},
}


def gen_inline(name, spec):
    casing = jar_image("assets/create/textures/block/andesite_casing.png")
    side = recolour(casing, spec["dark"], spec["light"])
    tex = ASSETS / "textures/block"
    save(side, tex / ("%s_side.png" % name))

    top = side.copy()
    arrow(top, spec["accent"])
    save(top, tex / ("%s_top.png" % name))

    back = side.copy()
    port(back, lerp(spec["dark"], spec["light"], 0.75), (14, 12, 12), spec["slit"])
    save(back, tex / ("%s_back.png" % name))

    for suffix, glow in (("", False), ("_powered", True)):
        if glow and not spec["powered"]:
            continue
        front = side.copy()
        port(front, spec["accent"] if not glow else (255, 255, 255), (14, 12, 12) if not glow else spec["accent"], spec["slit"])
        save(front, tex / ("%s_front%s.png" % (name, suffix)))

    for suffix in ("", "_powered") if spec["powered"] else ("",):
        write_json(ASSETS / "models/block" / ("%s%s.json" % (name, suffix)), {
            "parent": "minecraft:block/block",
            "textures": {
                "side": "%s:block/%s_side" % (MOD, name),
                "top": "%s:block/%s_top" % (MOD, name),
                "back": "%s:block/%s_back" % (MOD, name),
                "front": "%s:block/%s_front%s" % (MOD, name, suffix),
                "particle": "%s:block/%s_side" % (MOD, name),
            },
            "elements": [{
                "from": [0, 0, 0], "to": [16, 16, 16],
                "faces": {
                    "north": {"uv": [0, 0, 16, 16], "texture": "#front", "cullface": "north"},
                    "south": {"uv": [0, 0, 16, 16], "texture": "#back", "cullface": "south"},
                    "east": {"uv": [0, 0, 16, 16], "texture": "#side", "cullface": "east"},
                    "west": {"uv": [0, 0, 16, 16], "texture": "#side", "cullface": "west"},
                    "up": {"uv": [0, 0, 16, 16], "texture": "#top", "cullface": "up"},
                    "down": {"uv": [0, 0, 16, 16], "texture": "#side", "cullface": "down"},
                },
            }],
        })

    variants = {}
    for facing, y in (("north", 0), ("east", 90), ("south", 180), ("west", 270)):
        for powered in (("false", "true") if spec["powered"] else (None,)):
            model = "%s:block/%s%s" % (MOD, name, "_powered" if powered == "true" else "")
            entry = {"model": model}
            if y:
                entry["y"] = y
            key = "facing=%s" % facing + ("" if powered is None else ",powered=%s" % powered)
            variants[key] = entry
    write_json(ASSETS / "blockstates" / ("%s.json" % name), {"variants": variants})
    write_json(ASSETS / "models/item" / ("%s.json" % name), {"parent": "%s:block/%s" % (MOD, name)})
    loot(name)


def gen_locker():
    src = ASSETS / "models/block/compressed_frogport"
    for part in ("block", "body", "head", "head_goggles", "tongue"):
        text = (src / ("%s.json" % part)).read_text().replace("compressed_frogport", "parcel_locker")
        write_json(ASSETS / "models/block/parcel_locker" / ("%s.json" % part), json.loads(text))
    for name in ("port", "port2"):
        img = Image.open(ASSETS / "textures/block/compressed_frogport" / ("%s.png" % name)).convert("RGBA")
        save(recolour(img, (14, 48, 28), (146, 224, 120)), ASSETS / "textures/block/parcel_locker" / ("%s.png" % name))
    write_json(ASSETS / "blockstates/parcel_locker.json", {"variants": {"": {"model": "%s:block/parcel_locker/block" % MOD}}})
    text = (ASSETS / "models/item/compressed_frogport.json").read_text().replace("compressed_frogport", "parcel_locker")
    write_json(ASSETS / "models/item/parcel_locker.json", json.loads(text))
    loot("parcel_locker")


def gen_slip():
    img = Image.new("RGBA", (16, 16), (0, 0, 0, 0))
    px_rect(img, 3, 1, 12, 14, (150, 138, 112))      # outline
    px_rect(img, 4, 2, 11, 13, (244, 238, 218))      # paper
    for y in (4, 6, 8):                               # printed lines
        px_rect(img, 5, y, 9, y, (96, 88, 74))
    px_rect(img, 5, 10, 7, 10, (96, 88, 74))
    px_rect(img, 9, 10, 10, 12, (214, 96, 60))       # stamp
    px_rect(img, 10, 11, 10, 11, (255, 210, 150))
    save(img, ASSETS / "textures/item/order_slip.png")
    write_json(ASSETS / "models/item/order_slip.json", {
        "parent": "minecraft:item/generated",
        "textures": {"layer0": "%s:item/order_slip" % MOD},
    })


def gen_remote():
    src = Image.open(ASSETS / "textures/item/portable_stock_ticker.png").convert("RGBA")
    save(recolour(src, (40, 20, 70), (205, 160, 255)), ASSETS / "textures/item/order_remote.png")
    write_json(ASSETS / "models/item/order_remote.json", {
        "parent": "minecraft:item/handheld",
        "textures": {"layer0": "%s:item/order_remote" % MOD},
    })


def lg(name):
    return "%s:%s" % (MOD, name)


RECIPES = {
    # Two Package Filters (the rule's two addresses) around a casing and a Logistics Mechanism.
    "address_relabeler": {"type": "minecraft:crafting_shapeless", "category": "misc",
                          "ingredients": [item("create:brass_casing"), item("create:package_filter"), item("create:package_filter"),
                                          item(lg("logistics_mechanism"))],
                          "result": {"count": 1, "id": lg("address_relabeler")}},
    "package_scanner": {"type": "minecraft:crafting_shapeless", "category": "misc",
                        "ingredients": [item("create:brass_casing"), item("minecraft:comparator"), item("create:package_filter"),
                                        item("create:electron_tube")],
                        "result": {"count": 1, "id": lg("package_scanner")}},
    "order_slip": {"type": "minecraft:crafting_shapeless", "category": "misc",
                   "ingredients": [item("minecraft:paper"), item("minecraft:paper"), item("minecraft:ink_sac")],
                   "result": {"count": 4, "id": lg("order_slip")}},
    "order_reader": {"type": "minecraft:crafting_shapeless", "category": "misc",
                     "ingredients": [item("create:stock_link"), item("create:brass_funnel"), item(lg("logistics_mechanism"))],
                     "result": {"count": 1, "id": lg("order_reader")}},
    "order_remote": {"type": "minecraft:crafting_shapeless", "category": "misc",
                     "ingredients": [item(lg("portable_stock_ticker")), item(lg("logistics_mechanism")), item("create:clipboard")],
                     "result": {"count": 1, "id": lg("order_remote")}},
    "parcel_locker": {"type": "minecraft:crafting_shapeless", "category": "misc",
                      "ingredients": [item("create:package_frogport"), item("create:brass_casing"), item("minecraft:tripwire_hook"),
                                      item("create:package_filter")],
                      "result": {"count": 1, "id": lg("parcel_locker")}},
}


def advancement():
    items = ["address_relabeler", "package_scanner", "parcel_locker", "order_slip", "order_reader", "order_remote"]
    write_json(DATA / "advancement/kinetic/parcel_service.json", {
        "display": {
            "icon": {"id": lg("parcel_locker")},
            "title": {"translate": "advancements.%s.kinetic.parcel_service.title" % MOD},
            "description": {"translate": "advancements.%s.kinetic.parcel_service.description" % MOD},
            "frame": "task", "show_toast": True, "announce_to_chat": True, "hidden": False,
        },
        "parent": lg("kinetic/stock_awareness"),
        "criteria": {i: {"trigger": "minecraft:inventory_changed",
                         "conditions": {"items": [{"items": lg(i)}]}} for i in items},
        "requirements": [items],
    })


def main():
    for name, spec in INLINE.items():
        gen_inline(name, spec)
    gen_locker()
    gen_slip()
    gen_remote()
    for name, recipe in RECIPES.items():
        write_json(DATA / "recipe/crafting/logistics2" / ("%s.json" % name), recipe)
    advancement()
    print("Wrote the Logistics II chat 2 assets and data.")


if __name__ == "__main__":
    main()

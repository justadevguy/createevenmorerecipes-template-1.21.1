#!/usr/bin/env python3
"""Generates Vanilla+ Logistics (Postal) chat 5's assets and data (never hand-edit them): Recipe Card, Gauge Copier, Stock Link
Compass (32 needle frames recoloured from the vanilla compass), the Gauge Status Frame and Link Lantern plates (Logistics
Extensions models, `models/block/logext/`), the eight Postal Decor blocks: textures, models, blockstates, loot tables, recipes in
`recipe/crafting/postal/` and the `postal/*` advancements of this chat.

Usage (from the repo root, needs Pillow and the Minecraft client jar in the Gradle cache):

    python3 tools/postal/gen_postal_chat5.py

Deterministic, so a rerun leaves `git status` clean. Lang keys and the mineable tags are not written here (tools/lang_add.py,
tools/tag_add.py). The helpers come from chat 2's and chat 4's generators.
"""

import sys
from pathlib import Path

from PIL import Image

sys.path.insert(0, str(Path(__file__).resolve().parent))
sys.path.insert(0, str(Path(__file__).resolve().parent.parent / "logistics2"))
from gen_logistics2_chat1 import (ASSETS, DATA, MOD, item, loot, save, tag, write_json)  # noqa: E402
from gen_postal_chat2 import (TEX, blank, element, frame, item_model, lg, rect, rotated_variants, shaped, shapeless, solid,  # noqa: E402
                              vanilla_image, vanilla_json)
from gen_postal_chat4 import wood  # noqa: E402

BRASS = (214, 160, 72)
BRASS_DARK = (138, 94, 38)
PLATE_ROT = {"north": {}, "east": {"y": 90}, "south": {"y": 180}, "west": {"y": 270}, "up": {"x": 270}, "down": {"x": 90}}


def plate_model(name, front):
    write_json(ASSETS / ("models/block/logext/%s.json" % name), {
        "parent": lg("block/logext/block"),
        "textures": {"front": lg("block/logext/%s" % front), "side": "create:block/brass_casing", "particle": "create:block/brass_casing"},
    })


def plate_blockstate(bid, prop, models):
    """FACING (six ways, host to the north in the model) x one property; `models` maps the property value to a model name."""
    variants = {}
    for facing, rot in PLATE_ROT.items():
        for value, model in models.items():
            variants["facing=%s,%s=%s" % (facing, prop, value)] = dict({"model": lg("block/logext/" + model)}, **rot)
    write_json(ASSETS / ("blockstates/%s.json" % bid), {"variants": variants})


def brass_plate():
    img = solid((60, 56, 64), ((70, 66, 74), 9))
    return frame(img, BRASS_DARK)


# ---- Gauge Status Frame ----
STATUS = {"off": ((70, 70, 78), (96, 96, 104)), "red": ((200, 40, 34), (255, 120, 100)),
          "amber": ((220, 140, 20), (255, 210, 110)), "green": ((60, 190, 60), (170, 255, 150))}


def gen_status_frame():
    for status, (dark, light) in STATUS.items():
        img = brass_plate()
        rect(img, 1, 1, 14, 14, dark)                      # the glowing border
        rect(img, 2, 2, 13, 2, light)
        rect(img, 2, 2, 2, 13, light)
        rect(img, 3, 3, 12, 12, (34, 32, 40))               # the frame's inside
        rect(img, 4, 4, 11, 11, (48, 46, 56))
        rect(img, 6, 7, 9, 8, BRASS)                        # a small gauge dial
        rect(img, 7, 5, 8, 6, BRASS)
        img.putpixel((8, 9), light + (255,))
        img.putpixel((9, 10), light + (255,))
        save(img, TEX / ("block/logext/gauge_status_frame_%s.png" % status))
        plate_model("gauge_status_frame_" + status, "gauge_status_frame_" + status)
    plate_blockstate("gauge_status_frame", "status", {s: "gauge_status_frame_" + s for s in STATUS})
    write_json(ASSETS / "models/item/gauge_status_frame.json", {"parent": lg("block/logext/gauge_status_frame_green")})
    loot("gauge_status_frame")


# ---- Link Lantern ----
def gen_lantern():
    for lit, glass, glow in (("false", (70, 84, 96), (96, 110, 120)), ("true", (255, 190, 70), (255, 240, 170))):
        img = brass_plate()
        rect(img, 6, 1, 9, 2, (40, 40, 46))                 # hook and cap
        rect(img, 4, 3, 11, 4, (52, 52, 60))
        rect(img, 4, 5, 11, 11, (52, 52, 60))               # cage
        rect(img, 5, 5, 10, 11, glass)
        rect(img, 7, 6, 8, 10, glow)                        # flame
        rect(img, 4, 12, 11, 13, (52, 52, 60))
        rect(img, 5, 14, 10, 14, BRASS)
        name = "link_lantern" + ("_lit" if lit == "true" else "")
        save(img, TEX / ("block/logext/%s.png" % name))
        plate_model(name, name)
    plate_blockstate("link_lantern", "lit", {"false": "link_lantern", "true": "link_lantern_lit"})
    write_json(ASSETS / "models/item/link_lantern.json", {"parent": lg("block/logext/link_lantern_lit")})
    loot("link_lantern")


# ---- Items ----
def gen_items():
    card = blank()
    rect(card, 2, 2, 13, 13, (180, 170, 150))
    rect(card, 3, 3, 12, 12, (240, 234, 214))
    for x in (4, 6, 8):                                     # the 3x3 grid
        for y in (4, 6, 8):
            rect(card, x, y, x, y, (120, 110, 160))
    rect(card, 10, 6, 11, 6, (200, 80, 60))                 # arrow to the result
    card.putpixel((11, 5, ), (200, 80, 60, 255))
    card.putpixel((11, 7), (200, 80, 60, 255))
    rect(card, 4, 11, 11, 11, BRASS)
    save(card, TEX / "item/recipe_card.png")
    item_model("recipe_card")

    copier = blank()
    rect(copier, 3, 2, 12, 14, (90, 60, 34))                # board
    rect(copier, 4, 3, 11, 13, (200, 196, 186))
    rect(copier, 6, 1, 9, 3, BRASS)                         # clip
    rect(copier, 5, 5, 10, 10, (52, 60, 70))                # a gauge face
    rect(copier, 6, 6, 9, 9, (150, 200, 230))
    rect(copier, 7, 7, 8, 8, BRASS)
    rect(copier, 5, 12, 10, 12, (120, 124, 140))
    save(copier, TEX / "item/gauge_copier.png")
    item_model("gauge_copier")


def brassify(img):
    """The vanilla compass with a brass body and a teal needle (the red needle pixels become teal)."""
    out = img.copy()
    px = out.load()
    for y in range(out.height):
        for x in range(out.width):
            r, g, b, a = px[x, y]
            if a == 0:
                continue
            if r > g + 40 and r > b + 40:                   # needle
                px[x, y] = (40, 200 if r > 150 else 140, 190 if r > 150 else 130, a)
                continue
            lum = (r * 3 + g * 6 + b) / 2550.0
            px[x, y] = (int(BRASS_DARK[0] + (250 - BRASS_DARK[0]) * lum), int(BRASS_DARK[1] + (214 - BRASS_DARK[1]) * lum),
                        int(BRASS_DARK[2] + (130 - BRASS_DARK[2]) * lum), a)
    return out


def gen_compass():
    for i in range(32):
        frame_name = "stock_link_compass_%02d" % i
        save(brassify(vanilla_image("assets/minecraft/textures/item/compass_%02d.png" % i)), TEX / ("item/%s.png" % frame_name))
        item_model(frame_name)
    base = vanilla_json("assets/minecraft/models/item/compass.json")
    overrides = []
    for o in base["overrides"]:
        tail = o["model"].rsplit("_", 1)
        number = tail[1] if len(tail) == 2 else "16"               # "item/compass" itself is frame 16
        overrides.append({"predicate": o["predicate"], "model": lg("item/stock_link_compass_" + number)})
    write_json(ASSETS / "models/item/stock_link_compass.json", {
        "parent": "minecraft:item/generated",
        "textures": {"layer0": lg("item/stock_link_compass_16")},
        "overrides": overrides,
    })


# ---- Postal Decor ----
RED = (176, 40, 36)
RED_LIGHT = (214, 70, 60)
POST_GREEN = (40, 76, 52)


def envelope(img, x0, y0):
    rect(img, x0, y0, x0 + 5, y0 + 3, (236, 232, 216))
    for i in range(3):
        img.putpixel((x0 + i, y0 + i), (150, 140, 120, 255))
        img.putpixel((x0 + 5 - i, y0 + i), (150, 140, 120, 255))


def decor_block(bid, textures, elements, item_parent=None):
    textures = dict(textures)
    textures.setdefault("particle", next(iter(textures.values())))
    write_json(ASSETS / ("models/block/%s.json" % bid), {"textures": textures, "elements": elements})
    rotated_variants(bid, {"": lg("block/" + bid)})
    write_json(ASSETS / ("models/item/%s.json" % bid), {"parent": item_parent or lg("block/" + bid)})
    loot(bid)


def gen_decor():
    plank = wood((176, 130, 78), (120, 84, 44))
    save(frame(plank.copy(), (100, 68, 36)), TEX / "block/postal_wood.png")
    top = frame(wood((196, 150, 92), (130, 92, 50)), (110, 76, 40))
    save(top, TEX / "block/postal_wood_top.png")

    # Counter: wood with a red front panel and a letter slot
    front = frame(wood((160, 118, 70), (110, 76, 40), vertical=True), (96, 66, 34))
    rect(front, 2, 3, 13, 12, RED)
    rect(front, 3, 4, 12, 11, RED_LIGHT)
    rect(front, 4, 6, 11, 6, (40, 20, 18))                  # slot
    envelope(front, 5, 8)
    save(front, TEX / "block/postal_counter_front.png")
    decor_block("postal_counter", {"front": lg("block/postal_counter_front"), "side": lg("block/postal_wood"),
                                   "top": lg("block/postal_wood_top")},
                [element([0, 0, 1], [16, 13, 16], {"north": "front", "up": "top", "*": "side"}),
                 element([0, 13, 0], [16, 16, 16], {"*": "top"})])

    # Pigeonholes: 3 x 3 cubbies, some with letters
    holes = frame(wood((150, 108, 62), (100, 68, 34)), (96, 66, 34))
    for i, (cx, cy) in enumerate((cx, cy) for cy in (1, 6, 11) for cx in (1, 6, 11)):
        rect(holes, cx, cy, cx + 3, cy + 3, (40, 28, 18))
        if i % 3 != 1:
            rect(holes, cx, cy + 2, cx + 3, cy + 3, (236, 232, 216) if i % 2 else (220, 200, 150))
    save(holes, TEX / "block/pigeonholes_front.png")
    decor_block("pigeonholes", {"front": lg("block/pigeonholes_front"), "side": lg("block/postal_wood"),
                                "top": lg("block/postal_wood_top")},
                [element([0, 0, 0], [16, 16, 16], {"north": "front", "up": "top", "down": "top", "*": "side"})])

    # Postal Sign: a post with a red board and an envelope
    board = frame(solid(RED, (RED_LIGHT, 7)), (120, 26, 22))
    envelope(board, 5, 6)
    save(board, TEX / "block/postal_sign_board.png")
    decor_block("postal_sign", {"post": "minecraft:block/stripped_dark_oak_log", "board": lg("block/postal_sign_board")},
                [element([7, 0, 7], [9, 16, 9], {"*": "post"}),
                 element([1, 7, 6.5], [15, 15, 9.5], {"north": "board", "south": "board", "*": "post"})])

    # Sorting Table: a top with letters on it, four legs
    table = top.copy()
    envelope(table, 2, 3)
    envelope(table, 8, 9)
    rect(table, 10, 2, 13, 5, (190, 150, 100))              # a small parcel
    rect(table, 11, 2, 11, 5, (150, 110, 70))
    save(table, TEX / "block/sorting_table_top.png")
    legs = [element([x, 0, z], [x + 2, 13, z + 2], {"*": "side"}) for x in (1, 13) for z in (1, 13)]
    decor_block("sorting_table", {"top": lg("block/sorting_table_top"), "side": lg("block/postal_wood")},
                [element([0, 13, 0], [16, 16, 16], {"up": "top", "*": "side"})] + legs
                + [element([2, 4, 2], [14, 5, 14], {"*": "side"})])

    # Parcel Scale: base, post, plate (brass) and a dial on the front
    dial = frame(solid((230, 226, 210)), BRASS_DARK)
    rect(dial, 7, 3, 8, 8, (40, 40, 46))
    rect(dial, 3, 11, 12, 12, BRASS)
    save(dial, TEX / "block/parcel_scale_dial.png")
    decor_block("parcel_scale", {"metal": "create:block/brass_block", "dial": lg("block/parcel_scale_dial")},
                [element([3, 0, 3], [13, 2, 13], {"*": "metal"}),
                 element([7, 2, 7], [9, 8, 9], {"*": "metal"}),
                 element([5, 2, 5.5], [11, 6, 6.5], {"north": "dial", "*": "metal"}),
                 element([2, 8, 2], [14, 9, 14], {"*": "metal"})])

    # Postal Lamp Post: a green post and a glowing lamp
    metal = frame(solid(POST_GREEN, ((52, 94, 66), 6)), (26, 50, 34))
    save(metal, TEX / "block/postal_lamp_metal.png")
    glass = frame(solid((255, 214, 120), ((255, 240, 190), 5)), POST_GREEN)
    save(glass, TEX / "block/postal_lamp_glass.png")
    decor_block("postal_lamp_post", {"metal": lg("block/postal_lamp_metal"), "glass": lg("block/postal_lamp_glass")},
                [element([6, 0, 6], [10, 10, 10], {"*": "metal"}),
                 element([5, 10, 5], [11, 15, 11], {"up": "metal", "down": "metal", "*": "glass"}),
                 element([4, 15, 4], [12, 16, 12], {"*": "metal"})])

    # Mail Sack: burlap with a red stripe and a tie
    sack = solid((168, 140, 96), ((150, 122, 80), 4))
    rect(sack, 0, 6, 15, 7, RED)
    envelope(sack, 5, 9)
    save(sack, TEX / "block/mail_sack.png")
    tie = solid((120, 96, 60), ((100, 80, 50), 3))
    save(tie, TEX / "block/mail_sack_tie.png")
    decor_block("mail_sack", {"sack": lg("block/mail_sack"), "tie": lg("block/mail_sack_tie")},
                [element([3, 0, 3], [13, 10, 13], {"*": "sack"}),
                 element([5, 10, 5], [11, 11, 11], {"*": "tie"}),
                 element([6, 11, 6], [10, 13, 10], {"*": "sack"})])

    # Notice Board: cork with pinned notes
    cork = frame(solid((176, 124, 76), ((150, 104, 60), 3)), (110, 76, 40))
    for x0, y0, colour in ((2, 2, (236, 232, 216)), (9, 3, (240, 220, 140)), (3, 9, (200, 220, 240)), (9, 9, (236, 232, 216))):
        rect(cork, x0, y0, x0 + 4, y0 + 3, colour)
        cork.putpixel((x0 + 2, y0), (200, 40, 40, 255))
        rect(cork, x0 + 1, y0 + 2, x0 + 3, y0 + 2, (120, 120, 130))
    save(cork, TEX / "block/notice_board_front.png")
    decor_block("notice_board", {"front": lg("block/notice_board_front"), "side": lg("block/postal_wood")},
                [element([0, 1, 14], [16, 15, 16], {"north": "front", "*": "side"})])


# ---- Recipes ----
MECH = item(lg("logistics_mechanism"))
RECIPES = {
    "recipe_card": shapeless([item("minecraft:paper"), item("create:cardboard"), item("minecraft:crafting_table")], "recipe_card"),
    "gauge_copier": shapeless([MECH, item("create:factory_gauge"), item("create:clipboard")], "gauge_copier"),
    "stock_link_compass": shapeless([item("minecraft:compass"), item("create:transmitter"), MECH], "stock_link_compass"),
    "gauge_status_frame": shapeless([MECH, item("create:brass_casing"), item("minecraft:item_frame"), item("minecraft:glowstone_dust")],
                                    "gauge_status_frame"),
    "link_lantern": shapeless([MECH, item("create:brass_casing"), item("minecraft:lantern"), item("create:electron_tube")], "link_lantern"),
    # Decor: vanilla items and cardboard.
    "postal_counter": shaped(["SSS", "PBP"], {"S": tag("minecraft:wooden_slabs"), "P": tag("minecraft:planks"), "B": item("minecraft:barrel")},
                             "postal_counter"),
    "pigeonholes": shaped(["PPP", "CCC", "PPP"], {"P": tag("minecraft:planks"), "C": item("create:cardboard")}, "pigeonholes", 2),
    "postal_sign": shapeless([tag("minecraft:signs"), item("minecraft:red_dye"), item("create:cardboard")], "postal_sign"),
    "sorting_table": shapeless([item("minecraft:crafting_table"), item("create:cardboard"), tag("minecraft:wooden_slabs")], "sorting_table"),
    "parcel_scale": shapeless([item("minecraft:heavy_weighted_pressure_plate"), item("minecraft:iron_ingot"), item("create:cardboard")],
                              "parcel_scale"),
    "postal_lamp_post": shaped(["L", "B", "B"], {"L": item("minecraft:lantern"), "B": item("minecraft:iron_bars")}, "postal_lamp_post"),
    "mail_sack": shapeless([tag("minecraft:wool"), item("minecraft:string"), item("create:cardboard"), item("minecraft:paper")], "mail_sack"),
    "notice_board": shapeless([tag("minecraft:planks"), item("minecraft:paper"), item("minecraft:paper"), item("minecraft:iron_nugget")],
                              "notice_board"),
}

DECOR = ["postal_counter", "pigeonholes", "postal_sign", "sorting_table", "parcel_scale", "postal_lamp_post", "mail_sack", "notice_board"]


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
    adv("recipe_for_success", "recipe_card", ["recipe_card", "gauge_copier"], lg("postal/special_delivery"))
    adv("status_report", "gauge_status_frame", ["gauge_status_frame", "link_lantern"], lg("postal/recipe_for_success"))
    adv("true_north", "stock_link_compass", ["stock_link_compass"], lg("postal/status_report"), "goal")
    adv("post_office", "pigeonholes", DECOR, lg("postal/special_delivery"))


def main():
    gen_status_frame()
    gen_lantern()
    gen_items()
    gen_compass()
    gen_decor()
    for name, recipe in RECIPES.items():
        write_json(DATA / "recipe/crafting/postal" / ("%s.json" % name), recipe)
    advancements()
    print("Wrote the Postal chat 5 assets and data.")


if __name__ == "__main__":
    main()

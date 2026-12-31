#!/usr/bin/env python3
"""The Milk Tea Bar and Cup Sealer (culinary/boba, Dessert Expansion chat 8).

Usage (repo root): python3 tools/culinary/gen_culinary_boba.py   (the foods are gen_foods.py's, the crops gen_crops.py's)

Writes the textures, models, blockstates, loot tables, crafting recipes, the milk tea tags, pickaxe entries and lang. Numbers in
the lang text are copied from MilkTeaItem and Boba.
"""

import random
import sys
from pathlib import Path

sys.path.insert(0, str(Path(__file__).resolve().parents[1]))

import genlib as g  # noqa: E402
from culinary_boba_table import BOBA_PEARLS, BOBA_TEAS  # noqa: E402

BLOCKS = ["milk_tea_bar", "cup_sealer"]


def canvas(colour, speckle, seed):
    from PIL import Image
    rng = random.Random(seed)
    img = Image.new("RGBA", (16, 16))
    for x in range(16):
        for y in range(16):
            d = rng.randint(-speckle, speckle)
            img.putpixel((x, y), tuple(max(0, min(255, c + d)) for c in colour) + (255,))
    return img


def fill(img, x0, y0, x1, y1, colour):
    for x in range(x0, x1):
        for y in range(y0, y1):
            img.putpixel((x, y), tuple(colour) + (255,))


def textures():
    top = canvas((206, 164, 108), 7, 11)
    for y in (0, 5, 10, 15):
        fill(top, 0, y, 16, y + 1, (164, 124, 76))
    side = canvas((118, 156, 82), 6, 12)
    for x in range(1, 16, 4):
        fill(side, x, 3, x + 2, 16, (206, 176, 112))
    fill(side, 0, 0, 16, 3, (150, 112, 70))
    metal = canvas((150, 156, 166), 5, 13)
    fill(metal, 0, 0, 16, 2, (196, 202, 212))
    front = metal.copy()
    fill(front, 3, 3, 13, 13, (54, 60, 74))
    fill(front, 4, 5, 12, 6, (224, 96, 96))
    fill(front, 6, 7, 10, 12, (236, 232, 222))
    for name, img in (("bar_top", top), ("bar_side", side), ("sealer_side", metal), ("sealer_front", front)):
        g.save_texture("block/boba/" + name, img)

    from PIL import Image
    for name, sealed in (("milk_tea", False), ("sealed_milk_tea", True)):
        img = Image.new("RGBA", (16, 16))
        for y in range(4, 15):
            half = 5 - (y - 4) // 5
            fill(img, 8 - half, y, 8 + half, y + 1, (206, 160, 116))
        for x, y in ((6, 13), (8, 12), (10, 13), (7, 11), (9, 14)):
            fill(img, x, y, x + 1, y + 1, (52, 34, 30))
        fill(img, 3, 3, 13, 5, (224, 96, 96) if sealed else (246, 242, 232))
        fill(img, 9, 0, 11, 3, (80, 168, 120))
        g.save_texture("item/culinary/" + name, img)


def tex(name):
    return "%s:block/boba/%s" % (g.MOD, name)


def faces(side, top):
    return {"north": side, "south": side, "east": side, "west": side, "up": top, "down": top}


def block_model(block, textures_map, elements):
    g.write_model("block/%s/block" % block, {"parent": "minecraft:block/block", "textures": textures_map, "elements": elements})
    g.block_item(block)


def models():
    block_model("milk_tea_bar", {"side": tex("bar_side"), "top": tex("bar_top"), "particle": tex("bar_side")},
                [g.box([1, 0, 1], [15, 10, 15], faces("#side", "#top")), g.box([0, 10, 0], [16, 12, 16], faces("#top", "#top"))])
    block_model("cup_sealer", {"side": tex("sealer_side"), "front": tex("sealer_front"), "particle": tex("sealer_side")},
                [g.box([0, 0, 0], [16, 8, 16], faces("#side", "#side")),
                 g.box([2, 8, 2], [14, 15, 14], dict(faces("#side", "#side"), north="#front"))])
    g.cube_blockstate("milk_tea_bar")
    g.facing_blockstate("cup_sealer")
    for item in ("milk_tea", "sealed_milk_tea"):
        g.flat_item(item, "%s:item/culinary/%s" % (g.MOD, item))


def data():
    g.shaped("crafting/culinary/milk_tea_bar", ["SSS", "PMP", "P P"],
             {"S": "#minecraft:wooden_slabs", "P": "minecraft:bamboo", "M": "andesite_mechanism"}, "milk_tea_bar")
    g.shaped("crafting/culinary/cup_sealer", [" I ", "PMP", "AKA"],
             {"I": "create:mechanical_press", "P": "#c:plates/iron", "M": "andesite_mechanism", "A": "create:andesite_alloy",
              "K": "create:shaft"}, "cup_sealer")
    for block in BLOCKS:
        g.loot(block)
    g.tag("minecraft:block/mineable/pickaxe", BLOCKS)
    g.own_tag("item/tea_cups", ["tea_cup"])
    g.own_tag("item/cup_lids", ["cup_lid"])
    g.own_tag("item/milk_tea_teas", BOBA_TEAS)
    g.own_tag("item/milk_tea_milks", ["minecraft:milk_bucket"])
    g.own_tag("item/milk_tea_pearls", BOBA_PEARLS)
    g.own_tag("item/milk_tea_sweeteners", ["minecraft:sugar", "minecraft:honey_bottle", "caramel"])


def lang():
    mod = g.MOD
    entries = {"block.%s.milk_tea_bar" % mod: "Milk Tea Bar", "block.%s.cup_sealer" % mod: "Cup Sealer",
               "item.%s.milk_tea" % mod: "Milk Tea", "item.%s.sealed_milk_tea" % mod: "Sealed Milk Tea"}
    entries.update(g.tooltip("block.%s.milk_tea_bar" % mod, "Builds _milk teas_ by hand."))
    entries.update(g.tooltip("block.%s.cup_sealer" % mod, "Puts a _Cup Lid_ on a _Milk Tea_ so it stacks."))
    entries.update(g.info("milk_tea_bar",
        "Right click with a Tea Cup, then a mug of tea or matcha, a Milk Bucket, up to two pearls or taro balls and a sweetener "
        "(Sugar, Honey Bottle or Caramel). An empty hand serves it and returns the mug and bucket; sneaking takes back the last "
        "part. It fills the tea's food plus 2 for the milk, 2 per different topping and 1 for the sweetener, 16 at most, and keeps "
        "the tea's effects. Two different toppings with a sweetener make it Perfect."))
    entries.update(g.info("cup_sealer",
        "Feed it Milk Teas and Cup Lids and turn its shaft (2 SU per RPM). A cup takes 2 seconds at 32 RPM. Sealed cups stack to "
        "16 and are drunk faster."))
    entries.update(g.info("milk_tea", "Made on a Milk Tea Bar. It keeps the tea's effects and gives Sugar Rush."))
    entries.update(g.info("sealed_milk_tea", "A Milk Tea closed by a Cup Sealer. Stacks to 16 and drinks faster."))
    entries.update({
        "createevenmorerecipes.device.part.cups": "Milk Teas",
        "createevenmorerecipes.device.part.lids": "Lids",
        "createevenmorerecipes.device.part.sealed": "Sealed",
        "createevenmorerecipes.milk_tea.no_room": "That does not fit: a cup first, then tea, milk, two toppings and a sweetener.",
        "createevenmorerecipes.milk_tea.sealed": "Sealed",
        "createevenmorerecipes.milk_tea.perfect": "Perfect Blend",
    })
    g.lang(entries)


def main():
    textures()
    models()
    data()
    lang()


if __name__ == "__main__":
    main()

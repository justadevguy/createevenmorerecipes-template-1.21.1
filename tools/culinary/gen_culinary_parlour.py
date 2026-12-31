#!/usr/bin/env python3
"""The parlour and shop (culinary/parlour, Dessert Expansion chat 4): Sundae Counter, Sundae Glass / Sundae / Banana Split,
Dessert Display Case, Candy Jar, Vending Machine, and the banana drop from jungle leaves.

Usage (repo root): python3 tools/culinary/gen_culinary_parlour.py   (the foods are gen_foods.py's, the floats
gen_culinary_drinks.py's; advancements gen_culinary_advancements.py)

Writes the textures, models, blockstates, loot tables, crafting recipes, the sundae / banana / candy tags, pickaxe entries, the
banana loot modifier and lang. Numbers in the lang text are copied from SundaeItem and Parlour.
"""

import random
import sys
from pathlib import Path

sys.path.insert(0, str(Path(__file__).resolve().parents[1]))

import json  # noqa: E402

import genlib as g  # noqa: E402
from culinary_candy_table import CANDY_DISHES  # noqa: E402

SCOOPS = [f + "_ice_cream" for f in ("vanilla", "chocolate", "berry", "caramel", "honey")] + [
    f + "_gelato" for f in ("vanilla", "chocolate", "stracciatella", "berry", "matcha", "caramel")]
TOPPINGS = ["cream_dollop", "sprinkles", "candied_cherry", "caramel", "cocoa_powder", "matcha_powder", "chocolate_bar",
            "toffee", "marshmallow", "honeycomb_crunch", "minecraft:cookie", "minecraft:sweet_berries"]
CANDIES = ["hard_candy", "lollipop", "toffee", "fudge", "chocolate_truffle", "marshmallow", "gummy_bears", "caramel",
           "honeycomb_crunch", "caramel_praline", "honey_praline", "berry_praline", "matcha_praline", "candied_cherry"]
CANDIES += [d[0] for d in CANDY_DISHES]
BLOCKS = ["sundae_counter", "dessert_display_case", "candy_jar", "dessert_vending_machine"]


# ---- Textures -------------------------------------------------------------------------------------------------------

def canvas(colour, speckle=0, seed=1):
    from PIL import Image
    rng = random.Random(seed)
    img = Image.new("RGBA", (16, 16))
    for x in range(16):
        for y in range(16):
            d = rng.randint(-speckle, speckle)
            img.putpixel((x, y), tuple(max(0, min(255, c + d)) for c in colour) + (255,))
    return img


def fill(img, x0, y0, x1, y1, colour, alpha=255):
    for x in range(x0, x1):
        for y in range(y0, y1):
            img.putpixel((x, y), tuple(colour) + (alpha,))


def glass(frame):
    img = canvas((0, 0, 0))
    fill(img, 0, 0, 16, 16, (210, 236, 244), 40)
    for a, b, c, d in ((0, 0, 16, 1), (0, 15, 16, 16), (0, 0, 1, 16), (15, 0, 16, 16)):
        fill(img, a, b, c, d, frame)
    for i in range(3, 8):
        img.putpixel((i, 10 - i), (255, 255, 255, 160))
    return img


def textures():
    top = canvas((236, 232, 226), 6, 2)
    fill(top, 0, 0, 16, 1, (184, 178, 170))
    fill(top, 0, 15, 16, 16, (184, 178, 170))
    side = canvas((226, 120, 148), 5, 3)
    for x in range(0, 16, 4):
        fill(side, x, 3, x + 2, 16, (248, 236, 232))
    fill(side, 0, 0, 16, 3, (228, 222, 214))
    base = canvas((132, 80, 58), 6, 4)
    fill(base, 0, 0, 16, 2, (176, 116, 82))
    lid = canvas((196, 60, 74), 5, 5)
    fill(lid, 2, 2, 14, 14, (222, 92, 104))
    red = canvas((184, 40, 46), 4, 6)
    front = red.copy()
    fill(front, 1, 1, 15, 12, (30, 32, 44))
    fill(front, 1, 6, 15, 7, (150, 154, 166))
    fill(front, 7, 1, 9, 12, (150, 154, 166))
    fill(front, 3, 13, 13, 15, (44, 26, 30))
    fill(front, 13, 12, 14, 13, (240, 210, 90))
    for name, img in (("marble", top), ("counter_side", side), ("case_base", base), ("case_glass", glass((214, 178, 96))),
                      ("jar_glass", glass((168, 204, 214))), ("jar_lid", lid), ("vending_side", red), ("vending_front", front)):
        g.save_texture("block/parlour/" + name, img)

    from PIL import Image
    cup = Image.new("RGBA", (16, 16))
    for y in range(4, 11):
        half = 6 - (y - 4) // 2
        fill(cup, 8 - half, y, 8 + half, y + 1, (196, 228, 240), 190)
    fill(cup, 2, 3, 14, 4, (240, 250, 255))
    fill(cup, 7, 11, 9, 14, (176, 212, 228))
    fill(cup, 5, 14, 11, 15, (222, 240, 248))
    g.save_texture("item/culinary/sundae_glass", cup)

    for name, split in (("sundae", False), ("banana_split", True)):
        img = Image.new("RGBA", (16, 16))
        if split:
            for x in range(1, 15):
                y = 10 + (1 if 3 < x < 12 else 0)
                fill(img, x, y, x + 1, y + 3, (246, 214, 70))
                img.putpixel((x, y + 2), (196, 150, 36, 255))
            centres = [(4, 8, (250, 240, 208)), (8, 7, (112, 68, 42)), (12, 8, (228, 112, 162))]
        else:
            img.alpha_composite(cup)
            centres = [(6, 6, (250, 240, 208)), (10, 6, (228, 112, 162)), (8, 4, (112, 68, 42))]
        for cx, cy, colour in centres:
            for x in range(cx - 2, cx + 3):
                for y in range(cy - 2, cy + 3):
                    if (x - cx) ** 2 + (y - cy) ** 2 <= 5:
                        img.putpixel((x, y), colour + (255,))
        top_y = min(c[1] for c in centres) - 3
        fill(img, 7, top_y, 9, top_y + 2, (200, 24, 52))
        g.save_texture("item/culinary/" + name, img)


# ---- Models ---------------------------------------------------------------------------------------------------------

def tex(name):
    return "%s:block/parlour/%s" % (g.MOD, name)


def block_model(block, textures_map, elements, render_type=None):
    model = {"parent": "minecraft:block/block", "textures": textures_map, "elements": elements}
    if render_type:
        model["render_type"] = render_type
    g.write_model("block/%s/block" % block, model)
    g.block_item(block)


def faces(side, top, bottom=None):
    return {"north": side, "south": side, "east": side, "west": side, "up": top, "down": bottom or top}


def models():
    block_model("sundae_counter", {"side": tex("counter_side"), "top": tex("marble"), "particle": tex("counter_side")},
                [g.box([1, 0, 1], [15, 10, 15], faces("#side", "#top")),
                 g.box([0, 10, 0], [16, 12, 16], faces("#top", "#top"))])
    block_model("dessert_display_case", {"base": tex("case_base"), "glass": tex("case_glass"), "particle": tex("case_base")},
                [g.box([1, 0, 1], [15, 2, 15], faces("#base", "#base")),
                 g.box([1, 9, 1], [15, 10, 15], faces("#base", "#base")),
                 g.box([1, 2, 1], [15, 16, 15], faces("#glass", "#glass"))], "minecraft:translucent")
    block_model("candy_jar", {"glass": tex("jar_glass"), "lid": tex("jar_lid"), "particle": tex("jar_glass")},
                [g.box([4, 0, 4], [12, 11, 12], faces("#glass", "#glass")),
                 g.box([5, 11, 5], [11, 13, 11], faces("#lid", "#lid"))], "minecraft:translucent")
    block_model("dessert_vending_machine", {"side": tex("vending_side"), "front": tex("vending_front"), "particle": tex("vending_side")},
                [g.box([0, 0, 0], [16, 16, 16], dict(faces("#side", "#side"), north="#front"))])
    for block in ("sundae_counter", "dessert_display_case", "candy_jar"):
        g.cube_blockstate(block)
    g.facing_blockstate("dessert_vending_machine")
    for item in ("sundae_glass", "sundae", "banana_split"):
        g.flat_item(item, "%s:item/culinary/%s" % (g.MOD, item))


# ---- Recipes, loot, tags --------------------------------------------------------------------------------------------

def data():
    g.shaped("crafting/culinary/sundae_glass", ["G G", " G ", " G "], {"G": "minecraft:glass_pane"}, "sundae_glass", 4)
    g.shaped("crafting/culinary/sundae_counter", ["QQQ", "PMP", "P P"],
             {"Q": "minecraft:smooth_quartz_slab", "P": "#minecraft:planks", "M": "andesite_mechanism"}, "sundae_counter")
    g.shaped("crafting/culinary/dessert_display_case", ["GGG", "GMG", "SIS"],
             {"G": "minecraft:glass_pane", "M": "andesite_mechanism", "S": "#minecraft:wooden_slabs", "I": "minecraft:gold_ingot"},
             "dessert_display_case")
    g.shaped("crafting/culinary/candy_jar", [" S ", "G G", "GGG"],
             {"S": "#minecraft:wooden_slabs", "G": "minecraft:glass_pane"}, "candy_jar", 2)
    g.shaped("crafting/culinary/dessert_vending_machine", ["IGI", "IMI", "IHI"],
             {"I": "#c:ingots/iron", "G": "minecraft:glass", "M": "create:precision_mechanism", "H": "minecraft:hopper"},
             "dessert_vending_machine")
    for block in BLOCKS:
        g.loot(block)
    g.tag("minecraft:block/mineable/pickaxe", BLOCKS)
    g.own_tag("item/sundae_scoops", SCOOPS)
    g.own_tag("item/sundae_toppings", TOPPINGS)
    g.own_tag("item/culinary_candies", CANDIES)
    g.own_tag("item/bananas", ["banana"])

    # Jungle leaves drop a banana now and then (not when the leaves themselves are kept: shears or Silk Touch)
    g.write_json(g.DATA / "loot_table/gameplay/banana.json", {
        "type": "minecraft:generic",
        "pools": [{"rolls": 1, "entries": [{"type": "minecraft:item", "name": g.ref("banana")}]}]})
    g.write_json(g.DATA / "loot_modifiers/banana.json", {
        "type": "neoforge:add_table",
        "conditions": [
            {"condition": "neoforge:loot_table_id", "loot_table_id": "minecraft:blocks/jungle_leaves"},
            {"condition": "minecraft:random_chance", "chance": 0.03},
            {"condition": "minecraft:inverted", "term": {"condition": "minecraft:any_of", "terms": [
                {"condition": "minecraft:match_tool", "predicate": {"items": "minecraft:shears"}},
                {"condition": "minecraft:match_tool", "predicate": {"predicates": {"minecraft:enchantments": [
                    {"enchantments": "minecraft:silk_touch", "levels": {"min": 1}}]}}}]}}],
        "table": "%s:gameplay/banana" % g.MOD})
    modifiers = g.RES_DATA / "neoforge/loot_modifiers/global_loot_modifiers.json"
    listed = json.loads(modifiers.read_text(encoding="utf-8"))
    if g.ref("banana") not in listed["entries"]:
        listed["entries"].append(g.ref("banana"))
        g.write_json(modifiers, listed)


# ---- Lang -----------------------------------------------------------------------------------------------------------

def lang():
    entries = {}
    mod = g.MOD
    for key, name in (("block.%s.sundae_counter", "Sundae Counter"), ("block.%s.dessert_display_case", "Dessert Display Case"),
                      ("block.%s.candy_jar", "Candy Jar"), ("block.%s.dessert_vending_machine", "Dessert Vending Machine"),
                      ("item.%s.sundae_glass", "Sundae Glass"), ("item.%s.sundae", "Sundae"),
                      ("item.%s.banana_split", "Banana Split")):
        entries[key % mod] = name
    for key, summary in (
            ("block.%s.sundae_counter", "Builds _sundaes_ and _banana splits_ by hand."),
            ("block.%s.dessert_display_case", "Shows up to _eight desserts_ under glass."),
            ("block.%s.candy_jar", "Keeps _four stacks_ of _one kind of sweet_."),
            ("block.%s.dessert_vending_machine", "Sells its owner's _food_ to players, _four_ kinds at once."),
            ("item.%s.sundae_glass", "Put it on a _Sundae Counter_ to start a sundae.")):
        entries.update(g.tooltip(key % mod, summary))
    info = "createevenmorerecipes.info.culinary."
    entries.update({
        info + "sundae_counter":
            "Right click with a Sundae Glass or a Banana, then with up to three scoops (ice cream or gelato) and up to three "
            "toppings. An empty hand serves it; sneaking takes back the last part. A banana split needs all three scoops. It fills "
            "two thirds of the scoops' food, plus 2 per different topping and 3 for the banana, 18 at most. Three different "
            "scoops with two different toppings make it Perfect, which keeps you full longer.",
        info + "sundae_glass": "The dish of a sundae. Eating a sundae gives it back.",
        info + "sundae": "Built on a Sundae Counter. It puts out fire and gives Sugar Rush.",
        info + "banana_split": "Built on a Sundae Counter from a Banana and three scoops.",
        info + "banana": "Jungle leaves drop bananas now and then (not when sheared or cut with Silk Touch).",
        info + "dessert_display_case":
            "Right click with a dessert, frozen treat or sweet to set it on a shelf; an empty hand takes the last one. Pipes, "
            "hoppers and arms can fill and empty it, comparators and Display Links read it.",
        info + "candy_jar":
            "Right click with a sweet to drop the stack in; it holds four stacks of one kind. An empty hand takes one out, a "
            "sneaking hand a whole stack. Pipes, hoppers and arms can fill and empty it.",
        info + "dessert_vending_machine":
            "The front has four selections. The owner stocks one by right clicking it with food, and sets its price by sneaking "
            "and right clicking with the items asked for (a stack of 3 emeralds means 3 emeralds). Others pay by right clicking "
            "with the price in hand. The owner's empty hand collects the earnings; sneaking takes the stock back. Hoppers can "
            "restock but never take anything out, and only the owner can break it.",
        "createevenmorerecipes.sundae.perfect": "Perfect Sundae",
        "createevenmorerecipes.sundae.no_room": "That does not fit: a vessel first, then up to 3 scoops, then up to 3 toppings.",
        "createevenmorerecipes.sundae.split_needs": "A banana split needs three scoops.",
        "createevenmorerecipes.vending.price_set": "Price set: %1$s x %2$s",
        "createevenmorerecipes.vending.food_only": "A Vending Machine sells only food.",
        "createevenmorerecipes.vending.other_food": "This selection holds %1$s.",
        "createevenmorerecipes.vending.sold_out": "Sold out.",
        "createevenmorerecipes.vending.no_price": "%1$s: %2$s in stock, no price set.",
        "createevenmorerecipes.vending.offer": "%1$s for %2$s x %3$s (%4$s left)",
        "createevenmorerecipes.vending.full": "The machine cannot take more money.",
        "createevenmorerecipes.vending.no_earnings": "No earnings to collect.",
        "createevenmorerecipes.display_source.parlour": "Parlour Stock",
        "createevenmorerecipes.display_source.parlour.shelf": "%1$s sweets",
        "createevenmorerecipes.display_source.parlour.unpriced": "%1$s x%2$s",
        "createevenmorerecipes.display_source.parlour.selection": "%1$s x%2$s: %3$s %4$s",
    })
    g.lang(entries)


def main():
    textures()
    models()
    data()
    lang()


if __name__ == "__main__":
    main()

#!/usr/bin/env python3
"""Custards and meringue (culinary/custard): the Custard Pot, the wobbling Flan, Chocolate Pudding and Panna Cotta, the Kitchen
Torch and Creme Brulee. Tables: culinary_custard_table.py; the other dishes are lines of foods_table.py (gen_foods.py).

Usage (repo root): python3 tools/culinary/gen_culinary_custard.py
"""

import sys
from pathlib import Path

sys.path.insert(0, str(Path(__file__).resolve().parent))
from culinary_common import DATA, MOD, append_tag, asset, mod, write_json, write_lang  # noqa: E402
from culinary_custard_table import CUSTARD_BLOCKS, CUSTARD_DISHES, CUSTARD_STATIONS  # noqa: E402
from culinary_table import title  # noqa: E402
from gen_culinary_kitchen import RECIPES, shaped, station_model  # noqa: E402
from gen_culinary_mithai import ball, faces, flat, image, rect, shade  # noqa: E402
from workshop_common import box, save_texture  # noqa: E402

# Recipes that share a grid get their signature item back when this script exits (tools/recipe_variants.py).
sys.path.insert(0, str(Path(__file__).resolve().parents[1]))
import recipe_variants  # noqa: E402,F401

COPPER = (214, 162, 82)
PLATE = (232, 232, 238)
# (x scale, y scale) of the dessert at wobble steps 0 (rest) to 5
WOBBLES = [(1.0, 1.0), (0.97, 1.05), (1.05, 0.93), (0.94, 1.1), (1.09, 0.86), (0.9, 1.16)]


def station_texture(face):
    img = flat(COPPER, 11)
    rect(img, 0, 0, 15, 1, shade(COPPER, 1.25))
    rect(img, 0, 14, 15, 15, shade(COPPER, 0.6))
    if face == "top":
        rect(img, 2, 2, 13, 13, shade(COPPER, 0.7))
        ball(img, 7.5, 7.5, 4.5, (246, 214, 104))
    elif face == "front":
        rect(img, 4, 5, 11, 11, (54, 56, 70))
        rect(img, 5, 9, 10, 10, (240, 130, 50))
    return img


def item_art(shape, colour, top):
    img = image()
    if shape == "ramekin":
        rect(img, 2, 8, 13, 13, (236, 236, 240))
        rect(img, 3, 13, 12, 13, (190, 190, 200))
        rect(img, 3, 6, 12, 8, colour)
        for x, y in ((4, 6), (7, 7), (10, 6), (11, 7)):
            img.putpixel((x, y), top + (255,))
    else:
        rect(img, 1, 13, 14, 14, (210, 212, 222))
        rect(img, 3, 8, 12, 12, colour)
        rect(img, 4, 5, 11, 8, colour)
        rect(img, 4, 4, 11, 5, top)
        rect(img, 5, 8, 6, 11, shade(colour, 1.2))
    return img


def torch_art():
    img = image()
    rect(img, 5, 7, 9, 14, (188, 60, 52))
    rect(img, 6, 5, 8, 6, (170, 176, 188))
    rect(img, 8, 4, 12, 5, (170, 176, 188))
    rect(img, 12, 1, 13, 4, (80, 150, 250))
    rect(img, 10, 9, 11, 11, (60, 62, 74))
    return img


def textures():
    for face in ("front", "side", "top"):
        save_texture("block/culinary/custard_pot_%s" % face, station_texture(face))
    for ident, _, _, shape, (colour, top) in CUSTARD_DISHES:
        save_texture("item/culinary/" + ident, item_art(shape, colour, top))
        if ident in CUSTARD_BLOCKS:
            for part, base in (("body", colour), ("top", top)):
                img = flat(base, len(ident))
                rect(img, 0, 0, 15, 0, shade(base, 1.2))
                save_texture("block/culinary/%s_%s" % (ident, part), img)
    plate = flat(PLATE, 3)
    save_texture("block/culinary/dessert_plate", plate)
    save_texture("item/culinary/kitchen_torch", torch_art())


def dessert_boxes(wide, tall):
    def span(half, y0, y1):
        h = round(half * wide, 2)
        return [8 - h, round(1 + (y0 - 1) * tall, 2), 8 - h], [8 + h, round(1 + (y1 - 1) * tall, 2), 8 + h]
    return [box([2, 0, 2], [14, 1, 14], faces("#plate", "#plate", "#plate"), name="plate"),
            box(*span(4.5, 1, 4), faces("#body", "#body", "#body"), name="base"),
            box(*span(3.5, 4, 7), faces("#body", "#body", "#body"), name="middle"),
            box(*span(3.6, 7, 8), faces("#top", "#top", "#top"), name="topping")]


def models():
    station_model("custard_pot", [box(a, b, faces(), name=n) for a, b, n in (
        ([1, 3, 1], [15, 8, 15], "base"), ([2, 8, 2], [14, 14, 14], "pot"), ([1, 14, 1], [15, 15, 15], "rim"))])
    for ident in CUSTARD_BLOCKS:
        textures_ = {"body": mod("block/culinary/%s_body" % ident), "top": mod("block/culinary/%s_top" % ident),
                     "plate": mod("block/culinary/dessert_plate"), "particle": mod("block/culinary/%s_body" % ident)}
        variants = {}
        for step, (wide, tall) in enumerate(WOBBLES):
            name = ident if step == 0 else "%s_%d" % (ident, step)
            asset("models/block/dessert/%s.json" % name, {"parent": "minecraft:block/block", "textures": textures_,
                                                          "elements": dessert_boxes(wide, tall)})
            variants["wobble=%d" % step] = {"model": mod("block/dessert/" + name)}
        asset("blockstates/%s.json" % ident, {"variants": variants})
        write_json(DATA / MOD / ("loot_table/blocks/%s.json" % ident), {
            "type": "minecraft:block", "pools": [{"rolls": 1, "entries": [{"type": "minecraft:item", "name": mod(ident)}],
                                                  "conditions": [{"condition": "minecraft:survives_explosion"}]}]})
    for ident in [d[0] for d in CUSTARD_DISHES] + ["kitchen_torch"]:
        parent = "minecraft:item/handheld" if ident == "kitchen_torch" else "minecraft:item/generated"
        asset("models/item/%s.json" % ident, {"parent": parent, "textures": {"layer0": mod("item/culinary/" + ident)}})


def recipes():
    from gen_culinary_kitchen import processing
    from gen_culinary_mithai import fluid
    milk = lambda: fluid("minecraft:milk", 250)
    processing("custard_cooking", "flan", ["m:egg", "caramel"], [("flan", 1)], 200, heat="heated", fluid=milk())
    processing("custard_cooking", "chocolate_pudding", ["cocoa_powder", "m:sugar"], [("chocolate_pudding", 1)], 200, heat="heated",
               fluid=milk())
    processing("custard_cooking", "panna_cotta", ["cream_dollop", "m:sugar", "m:sweet_berries"], [("panna_cotta", 1)], 200,
               heat="heated", fluid=milk())
    write_json(RECIPES / "deploying/culinary/creme_brulee.json", {
        "type": "create:deploying", "ingredients": [{"item": mod("untorched_creme_brulee")}, {"item": mod("kitchen_torch")}],
        "keep_held_item": True, "results": [{"id": mod("creme_brulee")}]})
    write_json(RECIPES / "crafting/culinary/creme_brulee.json", {
        "type": "minecraft:crafting_shapeless", "category": "misc",
        "ingredients": [{"item": mod("untorched_creme_brulee")}, {"item": mod("kitchen_torch")}],
        "result": {"count": 1, "id": mod("creme_brulee")}})
    shaped("custard_pot", ["I I", "IMI", "ACA"], {"I": "m:copper_ingot", "M": "andesite_mechanism", "A": "c:andesite_alloy",
                                                  "C": "c:andesite_casing"}, "custard_pot")
    shaped("kitchen_torch", [" N", "IF"], {"N": "m:iron_nugget", "I": "m:iron_ingot", "F": "m:flint_and_steel"}, "kitchen_torch")


def lang():
    L = {"block.%s.%s" % (MOD, i): title(i) for i in CUSTARD_BLOCKS}
    L["item.%s.creme_brulee" % MOD] = "Creme Brulee"
    L["item.%s.kitchen_torch" % MOD] = "Kitchen Torch"
    key = "block.%s.custard_pot" % MOD
    L[key] = "Custard Pot"
    L[key + ".tooltip.summary"] = "A heated copper pot that sets _custards_ with _Milk_."
    L[key + ".tooltip.condition1"] = "When it cooks"
    L[key + ".tooltip.behaviour1"] = "It needs _heat_ like the Brick Oven. A dessert takes 10 seconds at 16 RPM and 250 mB of Milk."
    L[key + ".tooltip.condition2"] = "When it is fed"
    L[key + ".tooltip.behaviour2"] = "Pipes fill the 2000 mB tank; funnels and arms feed the 3 slots."
    L["createevenmorerecipes.recipe.custard_cooking"] = "Custard Cooking"
    info = "createevenmorerecipes.info.culinary."
    L[info + "custard_pot"] = "Needs heat at its back or above. Milk and eggs, cocoa or cream make custards, flan, puddings and mousse."
    L[info + "kitchen_torch"] = ("Torches an Untorched Creme Brulee: craft them together (the torch stays, 64 uses) or give it to "
                                 "a Deployer.")
    L[info + "wobble_desserts"] = "Place it and it wobbles. Sneak-click to poke it, click to eat it."
    write_lang(L)


def main():
    textures()
    models()
    recipes()
    append_tag(DATA / "minecraft/tags/block/mineable/pickaxe.json", [mod(s[0]) for s in CUSTARD_STATIONS])
    lang()
    print("Custard: %d dishes" % len(CUSTARD_DISHES))


if __name__ == "__main__":
    main()

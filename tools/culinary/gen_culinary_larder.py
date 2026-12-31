#!/usr/bin/env python3
"""Culinary chat 3, Sweets, dairy and preserves: the Confectionery Kettle, Ice Cream Churn, Cheese Cave, Pickling Crock and Canning
Line, and the sweets, ice creams, cheeses, pickles, cans and jams they make (needs Pillow; a rerun leaves git status clean).

Usage (repo root): python3 tools/culinary/gen_culinary_larder.py   (then gen_culinary_core.py for the culinary_foods tag)

Writes:
- textures/block/culinary/<machine>_{front,side,top}.png, textures/item/culinary/<food or ingredient>.png (art: culinary_larder_art.py)
- models/block/<machine>/{block,shaft,item}.json, models/item/<machine | food | ingredient>.json, blockstates/<machine>.json,
  loot_table/blocks/<machine>.json
- recipe/{confectionery,ice_cream_churning,cheese_aging,pickling,canning}/culinary/ (the machines' own types), recipe/crafting/culinary/
  <machine> and empty_can
- tags: appends the machines to mineable/pickaxe (the foods go into item/culinary_foods through gen_culinary_core, the ingredients
  into item/culinary_ingredients through gen_culinary_kitchen)
- lang: names, tooltips, JEI titles and info pages of everything above
The table is tools/culinary/culinary_table.py (LARDER_DISHES, LARDER_INGREDIENTS, LARDER_STATIONS); the Java mirrors are
culinary/larder/LarderFoods.java and the last five rows of culinary/kitchen/Station.java. Processing times (ticks at 16 RPM) are
copied by hand into the lang text below and the guide: confectionery 120, ice cream churning 200, cheese aging 600 (cured meat 1200),
pickling 400, canning 160.
"""

import sys
from pathlib import Path

sys.path.insert(0, str(Path(__file__).resolve().parent))
from culinary_larder_art import draw_larder_dish, draw_larder_ingredient, larder_textures  # noqa: E402
from culinary_art import draw_ingredient  # noqa: E402
from culinary_common import DATA, MOD, append_tag, asset, mod, write_json, write_lang  # noqa: E402
from culinary_table import LARDER_DISHES, LARDER_INGREDIENTS, LARDER_STATIONS, title  # noqa: E402
from gen_culinary_kitchen import RECIPES, ing, out, processing, shaped, station_model, water  # noqa: E402
from workshop_common import box, save_texture  # noqa: E402

NAMES = {"gummy_bears": "Gummy Bears", "empty_can": "Empty Can"}


def name(ident):
    return NAMES.get(ident) or title(ident)


# ---- Textures ------------------------------------------------------------------------------------------------------

def textures():
    for tex, img in larder_textures().items():
        save_texture("block/culinary/" + tex, img)
    for dish in LARDER_DISHES:
        save_texture("item/culinary/" + dish[0], draw_larder_dish(dish[3], dish[4]))
    for ident, shape, cols, _ in LARDER_INGREDIENTS:
        if shape == "can":
            save_texture("item/culinary/" + ident, draw_larder_ingredient(shape, cols))
        else:
            save_texture("item/culinary/" + ident, draw_ingredient(shape, cols))


# ---- Models --------------------------------------------------------------------------------------------------------

def faces(front="#front", side="#side", top="#top"):
    return {"north": front, "east": side, "south": side, "west": side, "up": top, "down": side}


def larder_elements(sid):
    if sid == "confectionery_kettle":
        return [box([1, 3, 1], [15, 8, 15], faces(), name="stove"),
                box([0, 8, 0], [16, 12, 16], faces("#side", "#side", "#top"), name="pot"),
                box([14, 9, 6], [16, 11, 10], faces("#side", "#side", "#side"), name="handle")]
    if sid == "ice_cream_churn":
        return [box([2, 3, 2], [14, 13, 14], faces(), name="drum"),
                box([1, 13, 1], [15, 14, 15], faces("#top", "#top", "#top"), name="lid"),
                box([7, 14, 7], [9, 16, 9], faces("#side", "#side", "#side"), name="crank")]
    if sid == "cheese_cave":
        return [box([0, 3, 0], [16, 12, 16], faces(), name="cellar"),
                box([1, 12, 1], [15, 14, 15], faces("#side", "#side", "#top"), name="roof")]
    if sid == "pickling_crock":
        return [box([3, 3, 3], [13, 11, 13], faces(), name="crock"),
                box([2, 11, 2], [14, 12, 14], faces("#top", "#side", "#top"), name="rim"),
                box([4, 12, 4], [12, 13, 12], faces("#side", "#side", "#top"), name="lid"),
                box([7, 13, 7], [9, 15, 9], faces("#side", "#side", "#side"), name="knob")]
    if sid == "canning_line":
        return [box([0, 3, 0], [16, 8, 16], faces(), name="belt"),
                box([2, 8, 2], [14, 13, 14], faces(), name="hood"),
                box([6, 13, 6], [10, 15, 10], faces("#side", "#side", "#top"), name="chute")]
    raise ValueError(sid)


def models():
    for sid, *_ in LARDER_STATIONS:
        station_model(sid, larder_elements(sid))
    for ident in [d[0] for d in LARDER_DISHES] + [i[0] for i in LARDER_INGREDIENTS]:
        asset("models/item/%s.json" % ident, {"parent": "minecraft:item/generated", "textures": {"layer0": mod("item/culinary/" + ident)}})


# ---- Recipes -------------------------------------------------------------------------------------------------------

def milk(amount):
    return {"type": "neoforge:single", "fluid": "minecraft:milk", "amount": amount}


# name, ingredients (at most 3 entries; a repeat is a count), results, ticks
KETTLE = [
    ("caramel", ["m:sugar", "m:sugar", "butter"], [("caramel", 2)], 120),
    ("chocolate_bar", ["m:cocoa_beans", "m:cocoa_beans", "m:sugar"], [("chocolate_bar", 2)], 120),
    ("white_chocolate_bar", ["butter", "m:sugar", "vanilla_extract"], [("white_chocolate_bar", 2)], 120),
    ("hard_candy", ["m:sugar", "m:sugar", "m:sweet_berries"], [("hard_candy", 3)], 120),
    ("lollipop", ["m:sugar", "m:sweet_berries", "m:stick"], [("lollipop", 2)], 120),
    ("toffee", ["caramel", "caramel", "salt"], [("toffee", 3)], 120),
    ("caramel_apple", ["m:apple", "caramel", "m:stick"], [("caramel_apple", 1)], 120),
    ("fudge", ["chocolate_bar", "butter", "m:sugar"], [("fudge", 3)], 120),
    ("chocolate_truffle", ["chocolate_bar", "caramel"], [("chocolate_truffle", 3)], 120),
    ("marshmallow", ["m:sugar", "m:sugar", "m:egg"], [("marshmallow", 4)], 120),
    ("gummy_bears", ["m:honey_bottle", "m:sugar", "m:sweet_berries"], [("gummy_bears", 4), ("m:glass_bottle", 1)], 120),
    ("berry_jam", ["m:sweet_berries", "m:sweet_berries", "m:sugar"], [("berry_jam", 1)], 120),
    ("grape_jelly", ["grapes", "grapes", "m:sugar"], [("grape_jelly", 1)], 120),
    ("apple_jam", ["m:apple", "m:apple", "m:sugar"], [("apple_jam", 1)], 120),
]

# name, ingredients, fluid, results, ticks
CHURN = [
    ("vanilla_ice_cream", ["vanilla_extract", "m:sugar", "m:egg"], milk(250), [("vanilla_ice_cream", 2)], 200),
    ("chocolate_ice_cream", ["m:cocoa_beans", "m:cocoa_beans", "m:sugar"], milk(250), [("chocolate_ice_cream", 2)], 200),
    ("berry_ice_cream", ["berry_jam", "m:sugar", "m:egg"], milk(250), [("berry_ice_cream", 2)], 200),
    ("caramel_ice_cream", ["caramel", "m:egg"], milk(250), [("caramel_ice_cream", 2)], 200),
    ("honey_ice_cream", ["m:honey_bottle", "m:egg"], milk(250), [("honey_ice_cream", 2), ("m:glass_bottle", 1)], 200),
    ("popsicle", ["grape_jelly", "m:stick"], water(250), [("popsicle", 2)], 200),
    ("sorbet", ["m:sweet_berries", "m:sweet_berries", "m:sugar"], water(250), [("sorbet", 2)], 200),
]

CAVE = [
    ("aged_cheddar", ["cheese", "salt"], [("aged_cheddar", 1)], 600),
    ("gouda", ["cheese", "m:sugar"], [("gouda", 1)], 600),
    ("blue_cheese", ["cheese", "m:brown_mushroom", "salt"], [("blue_cheese", 1)], 600),
    ("garlic_herb_cheese", ["cheese", "garlic_powder", "black_pepper"], [("garlic_herb_cheese", 1)], 600),
    ("pepper_jack", ["cheese", "chili_powder"], [("pepper_jack", 1)], 600),
    ("salami", ["m:porkchop", "salt", "black_pepper"], [("salami", 2)], 1200),
    ("cured_ham", ["m:porkchop", "salt"], [("cured_ham", 1)], 1200),
]

CROCK = [
    ("pickles", ["cucumber", "cucumber", "salt"], [("pickles", 2)], 400),
    ("kimchi", ["lettuce", "chili_powder", "garlic_powder"], [("kimchi", 2)], 400),
    ("sauerkraut", ["lettuce", "lettuce", "salt"], [("sauerkraut", 2)], 400),
    ("pickled_onions", ["onion", "onion", "salt"], [("pickled_onions", 2)], 400),
    ("pickled_peppers", ["chili_pepper", "chili_pepper", "salt"], [("pickled_peppers", 2)], 400),
    ("pickled_carrots", ["m:carrot", "m:carrot", "salt"], [("pickled_carrots", 2)], 400),
    ("pickled_herring", ["m:cod", "m:cod", "salt"], [("pickled_herring", 2)], 400),
]

CANNING = [
    ("canned_tomatoes", ["empty_can", "tomato", "tomato"], [("canned_tomatoes", 1)], 160),
    ("canned_corn", ["empty_can", "corn_cob", "corn_cob"], [("canned_corn", 1)], 160),
    ("canned_fish", ["empty_can", "m:cod", "salt"], [("canned_fish", 1)], 160),
    ("canned_tomato_soup", ["empty_can", "tomato_sauce", "onion"], [("canned_tomato_soup", 1)], 160),
    ("canned_chili", ["empty_can", "chili_pepper", "m:beef"], [("canned_chili", 1)], 160),
    ("canned_fruit", ["empty_can", "apple_jam", "m:sweet_berries"], [("canned_fruit", 1)], 160),
]


def recipes():
    for name_, ings, results, time in KETTLE:
        processing("confectionery", name_, ings, results, time, heat="heated")
    for name_, ings, fluid, results, time in CHURN:
        processing("ice_cream_churning", name_, ings, results, time, fluid=fluid)
    for name_, ings, results, time in CAVE:
        processing("cheese_aging", name_, ings, results, time)
    for name_, ings, results, time in CROCK:
        processing("pickling", name_, ings, results, time, fluid=water(250))
    for name_, ings, results, time in CANNING:
        processing("canning", name_, ings, results, time, heat="heated")
    shaped("confectionery_kettle", ["BMB", "BKB", "BCB"],
           {"B": "#createevenmorerecipes:gated/plates/bronze", "M": "c:precision_mechanism", "K": "c:basin", "C": "c:copper_casing"},
           "confectionery_kettle")
    shaped("ice_cream_churn", ["IMI", "TFT", "BCB"],
           {"I": "#c:ingots/iron", "M": "c:precision_mechanism", "T": "c:fluid_tank", "F": "cold_plate", "B": "c:brass_sheet",
            "C": "c:brass_casing"}, "ice_cream_churn")
    shaped("cheese_cave", ["SSS", "BMB", "SCS"],
           {"S": "m:stone_bricks", "B": "m:barrel", "M": "andesite_mechanism", "C": "c:andesite_casing"}, "cheese_cave")
    shaped("pickling_crock", ["TTT", "TMT", "TAT"],
           {"T": "m:terracotta", "M": "andesite_mechanism", "A": "c:andesite_casing"}, "pickling_crock")
    shaped("canning_line", ["CMC", "PAP", "CCC"],
           {"C": "#createevenmorerecipes:gated/plates/cast_iron", "M": "c:precision_mechanism", "P": "c:mechanical_press",
            "A": "c:brass_casing"}, "canning_line")
    write_json(RECIPES / "crafting/culinary/empty_can.json", {
        "type": "minecraft:crafting_shapeless", "category": "misc",
        "ingredients": [ing("m:iron_nugget")] * 3, "result": out("empty_can", 2)})


# ---- Tags ----------------------------------------------------------------------------------------------------------

def tags():
    append_tag(DATA / "minecraft/tags/block/mineable/pickaxe.json", [mod(s[0]) for s in LARDER_STATIONS])


# ---- Lang ----------------------------------------------------------------------------------------------------------

FED = ("When it is fed", "Funnels, belts and arms fill the 3 input slots and take the 3 outputs.")

STATION_TEXT = {
    "confectionery_kettle": (
        "A Bronze kettle that _cooks sugar_ into caramel, chocolate, candy, marshmallows and jam.",
        "When it cooks", "It needs _heat_: a Blaze Burner or Brazier against its back, or above it (the shaft takes the bottom). "
                         "At 16 RPM a batch takes 6 seconds.", *FED),
    "ice_cream_churn": (
        "A frosty churn that turns milk, eggs and sugar into _ice cream_, sorbet and popsicles.",
        "When it churns", "It needs a _Cold Plate_ at Chilled or colder against any side but the bottom; the plate only drains while "
                          "a batch is waiting. At 16 RPM a batch takes 10 seconds.",
        "When it is fed", "Pipes fill the 2000 mB tank with Milk or Water; funnels and arms feed the 3 slots and take the 3 outputs."),
    "cheese_cave": (
        "A cool stone cellar where _cheese ages_ and meat cures, slowly.",
        "When turned", "A shaft from below at 16 RPM ages cheese in 30 seconds and cures meat in 60; no heat or cold is needed.", *FED),
    "pickling_crock": (
        "A clay crock that _pickles_ vegetables and fish in brine.",
        "When turned", "A shaft from below at 16 RPM finishes a batch in 20 seconds and uses 250 mB of Water.",
        "When it is fed", "Pipes fill the 2000 mB water tank; funnels and arms feed the 3 slots and take the 3 outputs."),
    "canning_line": (
        "A Cast Iron line that seals cooked food into _cans_.",
        "When it seals", "It needs _heat_ like the Confectionery Kettle. At 16 RPM a batch takes 8 seconds and uses up one Empty Can.",
        *FED),
}

INFO = {
    "confectionery_kettle": "Cooks sugar into Caramel, Chocolate Bars, Hard Candy, Lollipops, Toffee, Caramel Apples, Fudge, Truffles, "
                            "Marshmallows and Gummy Bears, and fruit into Berry Jam, Grape Jelly and Apple Jam. It needs heat from a "
                            "Blaze Burner or Brazier at its back or above it.",
    "ice_cream_churn": "Churns 250 mB of Milk (or Water, for sorbet and popsicles) with sugar, eggs and flavours into ice creams. It "
                       "makes no progress until a Cold Plate at Chilled or colder touches it; the plate only drains while a batch waits.",
    "cheese_cave": "Ages Cheese with salt, sugar, mushroom, garlic or chili into Aged Cheddar, Gouda, Blue Cheese, Garlic Herb Cheese "
                   "and Pepper Jack, and cures Porkchops into Cured Ham and Salami. Aging is slow: 30 seconds for cheese, 60 for meat.",
    "pickling_crock": "Pickles cucumbers, onions, peppers, carrots and cod in 250 mB of Water and Salt, and lettuce into Sauerkraut or "
                      "Kimchi. A batch takes 20 seconds and gives two jars.",
    "canning_line": "Seals tomatoes, corn, cod, tomato soup, chili and fruit into cans. Each batch uses an Empty Can (three Iron Nuggets "
                    "make two) and heat from a Blaze Burner or Brazier at its back or above it.",
    "larder": "A larder ingredient: caramel and the jams come from the Confectionery Kettle, Empty Cans from three Iron Nuggets. "
              "Nothing turns a food back into an ingredient.",
}

RECIPE_TITLES = {"confectionery": "Confectionery", "ice_cream_churning": "Ice Cream Churning", "cheese_aging": "Cheese Aging",
                 "pickling": "Pickling", "canning": "Canning"}


def lang():
    L = {"createevenmorerecipes.kitchen.needs_cold": "Needs a Cold Plate"}
    for sid, sname, *_ in LARDER_STATIONS:
        L["block.%s.%s" % (MOD, sid)] = sname
        summary, c1, b1, c2, b2 = STATION_TEXT[sid]
        k = "block.%s.%s.tooltip." % (MOD, sid)
        L[k + "summary"] = summary
        L[k + "condition1"], L[k + "behaviour1"] = c1, b1
        L[k + "condition2"], L[k + "behaviour2"] = c2, b2
        L["createevenmorerecipes.info.culinary." + sid] = INFO[sid]
    for dish in LARDER_DISHES:
        L["item.%s.%s" % (MOD, dish[0])] = name(dish[0])
    for ident, _, _, how in LARDER_INGREDIENTS:
        L["item.%s.%s" % (MOD, ident)] = name(ident)
        L["item.%s.%s.tooltip.summary" % (MOD, ident)] = "A larder ingredient. " + how
    for kind, text in RECIPE_TITLES.items():
        L["createevenmorerecipes.recipe.%s" % kind] = text
    L["createevenmorerecipes.info.culinary.larder"] = INFO["larder"]
    write_lang(L)


def main():
    textures()
    models()
    recipes()
    tags()
    lang()
    print("Culinary larder: %d foods, %d ingredients, %d machines" % (len(LARDER_DISHES), len(LARDER_INGREDIENTS), len(LARDER_STATIONS)))


if __name__ == "__main__":
    main()

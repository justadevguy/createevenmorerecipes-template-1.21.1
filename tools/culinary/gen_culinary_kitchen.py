#!/usr/bin/env python3
"""Culinary chat 2, Bakery and kitchen: the Proofing Cabinet, Brick Oven, Deep Fryer, Noodle Press and Plating Station, the
dishes and ingredients they make (needs Pillow; a rerun leaves git status clean).

Usage (repo root): python3 tools/culinary/gen_culinary_kitchen.py

Writes:
- textures/block/culinary/<station>_{front,side,top}.png, textures/item/culinary/<dish or ingredient>.png (art: culinary_art.py)
- models/block/<station>/{block,shaft,item}.json, models/item/<station | dish | ingredient>.json, blockstates/<station>.json,
  loot_table/blocks/<station>.json
- recipe/{proofing,baking,frying,noodle_pressing,dish_plating,pressure_cooking}/culinary/ (the machines' own types; the Pressure
  Cooker cooks the noodles, rice, dumplings and Tomato Sauce), recipe/pressing/culinary/ (Pizza Base, Pie Crust), recipe/smelting/
  culinary/dinner_plate, recipe/crafting/culinary/<station>
- tags: (the dishes go into item/culinary_foods through gen_culinary_core) writes item/culinary_ingredients, appends the stations to mineable/pickaxe
- lang: names, tooltips, JEI titles and info pages of everything above
The table is tools/culinary/culinary_table.py (DISHES, INGREDIENTS, STATIONS); the Java mirrors are culinary/kitchen/Dishes.java and
Station.java. Processing times (ticks at 16 RPM) are copied by hand into the lang text below and the guide: proofing 200, baking
160 (pizza and pies 200), frying 100, noodle pressing 100, plating 60.
"""

import sys
from pathlib import Path

sys.path.insert(0, str(Path(__file__).resolve().parent))
from culinary_art import draw_dish, draw_ingredient, machine_textures  # noqa: E402
from culinary_common import ASSETS, DATA, MOD, MODID_DATA, append_tag, asset, item_tag, mod, write_json, write_lang  # noqa: E402
from culinary_table import ALL_INGREDIENTS, DISHES, INGREDIENTS, STATIONS, STATION_RECIPE_TYPES, title  # noqa: E402
from workshop_common import box, save_texture, write_model  # noqa: E402

RECIPES = MODID_DATA / "recipe"

NAMES = {
    "fish_and_chips": "Fish and Chips", "raw_ramen": "Raw Ramen Noodles", "raw_pasta": "Raw Pasta",
    "raw_rice_noodles": "Raw Rice Noodles", "chicken_pot_pie": "Chicken Pot Pie", "plating_station": "Plating Station",
}


def name(ident):
    return NAMES.get(ident) or title(ident)


# ---- Textures ------------------------------------------------------------------------------------------------------

def textures():
    for tex, img in machine_textures().items():
        save_texture("block/culinary/" + tex, img)
    for dish in DISHES:
        save_texture("item/culinary/" + dish[0], draw_dish(dish[3], dish[4]))
    for ing in INGREDIENTS:
        save_texture("item/culinary/" + ing[0], draw_ingredient(ing[1], ing[2]))


# ---- Models, blockstates, loot -------------------------------------------------------------------------------------

def tex(name_):
    return "%s:block/culinary/%s" % (MOD, name_)


SHAFT = {"axis": "create:block/axis", "axis_top": "create:block/axis_top"}
TURNS = {"north": 0, "east": 90, "south": 180, "west": 270}


def shaft_elements():
    return [box([6, 0, 6], [10, 3, 10], {"north": "#axis", "east": "#axis", "south": "#axis", "west": "#axis",
                                          "up": "#axis_top", "down": "#axis_top"},
                uv={"north": [6, 0, 10, 16], "east": [6, 0, 10, 16], "south": [6, 0, 10, 16], "west": [6, 0, 10, 16],
                    "up": [6, 6, 10, 10], "down": [6, 6, 10, 10]}, name="shaft")]


def faces(front="#front", side="#side", top="#top"):
    return {"north": front, "east": side, "south": side, "west": side, "up": top, "down": side}


def station_elements(sid):
    if sid == "proofing_cabinet":
        return [box([1, 3, 1], [15, 13, 15], faces(), name="cabinet"),
                box([0, 13, 0], [16, 15, 16], faces("#top", "#side", "#top"), name="top"),
                box([2, 15, 6], [6, 16, 10], faces("#side", "#side", "#side"), name="tray")]
    if sid == "brick_oven":
        return [box([0, 3, 0], [16, 11, 16], faces(), name="base"),
                box([2, 11, 2], [14, 15, 14], faces("#side", "#side", "#top"), name="dome"),
                box([10, 15, 10], [13, 16, 13], faces("#side", "#side", "#top"), name="chimney")]
    if sid == "deep_fryer":
        return [box([1, 3, 1], [15, 10, 15], faces("#front", "#side", "#side"), name="tub"),
                box([1, 10, 1], [15, 11, 15], {"north": "#side", "east": "#side", "south": "#side", "west": "#side",
                                                 "up": "#top", "down": "#side"}, name="oil"),
                box([6, 11, 0], [10, 13, 1], faces("#side", "#side", "#side"), name="handle")]
    if sid == "noodle_press":
        return [box([2, 3, 2], [14, 11, 14], faces(), name="body"),
                box([0, 11, 3], [16, 15, 13], faces("#side", "#top", "#top"), name="press"),
                box([5, 15, 6], [11, 16, 10], faces("#side", "#side", "#side"), name="crank")]
    if sid == "plating_station":
        return [box([0, 3, 0], [16, 10, 16], faces(), name="counter"),
                box([1, 10, 1], [15, 11, 15], faces("#top", "#top", "#top"), name="plate"),
                box([5, 11, 5], [11, 15, 11], faces("#side", "#side", "#side"), name="cloche")]
    raise ValueError(sid)


def station_model(sid, elements):
    """Block, shaft and item models, blockstate and loot table of one machine (the kitchen's and the larder's)."""
    textures_ = {"front": tex(sid + "_front"), "side": tex(sid + "_side"), "top": tex(sid + "_top"), "particle": tex(sid + "_side")}
    write_model("block/%s/block" % sid, {"parent": "minecraft:block/block", "textures": textures_, "elements": elements})
    write_model("block/%s/shaft" % sid, {"parent": "minecraft:block/block", "textures": {**SHAFT, "particle": textures_["particle"]},
                                          "elements": shaft_elements()})
    write_model("block/%s/item" % sid, {"parent": "minecraft:block/block", "textures": {**textures_, **SHAFT},
                                        "elements": elements + shaft_elements()})
    write_model("item/%s" % sid, {"parent": "%s:block/%s/item" % (MOD, sid)})
    variants = {}
    for facing, y in TURNS.items():
        v = {"model": "%s:block/%s/block" % (MOD, sid)}
        if y:
            v["y"] = y
        variants["facing=" + facing] = v
    write_json(ASSETS / ("blockstates/%s.json" % sid), {"variants": variants})
    write_json(DATA / MOD / ("loot_table/blocks/%s.json" % sid), {
        "type": "minecraft:block",
        "pools": [{"rolls": 1.0, "bonus_rolls": 0.0, "entries": [{"type": "minecraft:item", "name": mod(sid)}],
                   "conditions": [{"condition": "minecraft:survives_explosion"}]}],
        "random_sequence": mod("blocks/" + sid)})


def models():
    for sid, *_ in STATIONS:
        station_model(sid, station_elements(sid))
    for ident in [d[0] for d in DISHES] + [i[0] for i in INGREDIENTS]:
        asset("models/item/%s.json" % ident, {"parent": "minecraft:item/generated", "textures": {"layer0": mod("item/culinary/" + ident)}})


# ---- Recipes -------------------------------------------------------------------------------------------------------

def ref(n):
    """'m:x' is minecraft, 'c:x' is create, anything else is ours."""
    if n.startswith(("m:", "c:")):
        prefix, rest = n.split(":", 1)
        return {"m": "minecraft", "c": "create"}[prefix] + ":" + rest
    return mod(n)


def ing(n):
    if n.startswith("#"):
        return {"tag": n[1:]}
    return {"item": ref(n)}


def out(n, count=1):
    r = {"id": ref(n)}
    if count != 1:
        r["count"] = count
    return r


def water(amount):
    return {"type": "neoforge:single", "fluid": "minecraft:water", "amount": amount}


def oil(amount):
    return {"type": "neoforge:single", "fluid": mod("plant_oil"), "amount": amount}


def processing(kind, name_, ingredients, results, time, heat=None, fluid=None, folder=None):
    recipe = {"type": ("%s:%s" % (MOD, kind)) if ":" not in kind else kind}
    if heat:
        recipe["heat_requirement"] = heat
    recipe["processing_time"] = time
    recipe["ingredients"] = [ing(i) for i in ingredients] + ([fluid] if fluid else [])
    recipe["results"] = [out(*r) if isinstance(r, tuple) else out(r) for r in results]
    write_json(RECIPES / ("%s/culinary/%s.json" % (folder or kind, name_)), recipe)


# name, ingredients, (result, count), ticks
PROOFING = [
    ("risen_dough", ["c:dough"], ("risen_dough", 1)),
    ("sweet_dough", ["c:dough", "m:sugar"], ("sweet_dough", 1)),
    ("rich_dough", ["c:dough", "m:egg"], ("rich_dough", 1)),
    ("cinnamon_dough", ["c:dough", "cinnamon_stick"], ("cinnamon_dough", 1)),
]

BAKING = [
    ("baguette", ["risen_dough"], ("baguette", 2), 160),
    ("croissant", ["rich_dough"], ("croissant", 3), 160),
    ("garlic_bread", ["risen_dough", "garlic_powder"], ("garlic_bread", 2), 160),
    ("cinnamon_roll", ["cinnamon_dough"], ("cinnamon_roll", 3), 160),
    ("berry_muffin", ["sweet_dough", "m:sweet_berries", "m:sweet_berries"], ("berry_muffin", 3), 160),
    ("chocolate_muffin", ["sweet_dough", "m:cocoa_beans", "m:cocoa_beans"], ("chocolate_muffin", 3), 160),
    ("vanilla_cupcake", ["sweet_dough", "vanilla_extract", "m:egg"], ("vanilla_cupcake", 3), 160),
    ("carrot_cake_slice", ["sweet_dough", "m:carrot", "m:carrot"], ("carrot_cake_slice", 3), 160),
    ("flatbread", ["pizza_base"], ("flatbread", 2), 160),
    ("pretzel", ["risen_dough", "salt"], ("pretzel", 3), 160),
    ("cornbread", ["sweet_dough", "corn_cob", "corn_cob"], ("cornbread", 3), 160),
    ("pizza_margherita", ["pizza_base", "tomato", "cheese"], ("pizza_margherita", 1), 200),
    ("meat_pizza", ["pizza_base", "cheese", "m:cooked_porkchop"], ("meat_pizza", 1), 200),
    ("veggie_pizza", ["pizza_base", "onion", "m:brown_mushroom"], ("veggie_pizza", 1), 200),
    ("apple_pie", ["pie_crust", "m:apple", "m:apple"], ("apple_pie", 1), 200),
    ("berry_pie", ["pie_crust", "m:sweet_berries", "m:sweet_berries"], ("berry_pie", 1), 200),
    ("chicken_pot_pie", ["pie_crust", "m:cooked_chicken", "onion"], ("chicken_pot_pie", 1), 200),
]

FRYING = [
    ("french_fries", ["m:potato", "m:potato"], ("french_fries", 3), 100),
    ("onion_rings", ["onion", "c:wheat_flour"], ("onion_rings", 2), 100),
    ("fried_chicken", ["m:chicken"], ("fried_chicken", 1), 100),
    ("spicy_fried_chicken", ["m:chicken", "chili_powder"], ("spicy_fried_chicken", 1), 100),
    ("fried_cod", ["m:cod"], ("fried_fish", 1), 100),
    ("fried_salmon", ["m:salmon"], ("fried_fish", 1), 100),
    ("tempura_vegetables", ["m:carrot", "onion", "c:wheat_flour"], ("tempura_vegetables", 3), 100),
    ("doughnut", ["sweet_dough"], ("doughnut", 3), 100),
    ("churro", ["sweet_dough", "cinnamon_stick"], ("churro", 4), 100),
    ("corn_fritter", ["corn_cob", "c:wheat_flour"], ("corn_fritter", 3), 100),
    ("spring_roll", ["dumpling_wrapper", "lettuce", "m:carrot"], ("spring_roll", 2), 100),
    ("gyoza", ["dumpling_wrapper", "m:porkchop"], ("gyoza", 2), 100),
]

NOODLES = [
    ("raw_pasta", ["c:dough"], ("raw_pasta", 2)),
    ("raw_ramen", ["c:dough", "salt"], ("raw_ramen", 3)),
    ("raw_rice_noodles", ["rice", "rice", "rice"], ("raw_rice_noodles", 2)),
    ("dumpling_wrapper", ["c:wheat_flour", "c:wheat_flour"], ("dumpling_wrapper", 6)),
]

COOKING = [
    ("pasta", ["raw_pasta"] * 3, 100, ("pasta", 3), 60),
    ("ramen_noodles", ["raw_ramen"] * 3, 100, ("ramen_noodles", 3), 60),
    ("rice_noodles", ["raw_rice_noodles"] * 2, 100, ("rice_noodles", 2), 60),
    ("cooked_rice", ["rice"] * 3, 250, ("cooked_rice", 3), 80),
    ("steamed_dumpling", ["dumpling_wrapper", "m:porkchop"], 100, ("steamed_dumpling", 2), 80),
    ("tomato_sauce", ["tomato", "tomato", "onion"], 100, ("tomato_sauce", 2), 80),
]

PLATING = [
    ("spaghetti_bolognese", ["pasta", "pasta", "tomato_sauce", "m:cooked_beef"]),
    ("ramen_bowl", ["ramen_noodles", "m:cooked_chicken", "m:egg", "onion"]),
    ("fish_and_chips", ["french_fries", "french_fries", "fried_fish"]),
    ("burger", ["baguette", "m:cooked_beef", "lettuce", "tomato"]),
    ("fried_rice", ["cooked_rice", "cooked_rice", "m:egg", "onion"]),
    ("sushi_platter", ["cooked_rice", "m:salmon", "cucumber", "m:kelp"]),
    ("chicken_salad", ["lettuce", "lettuce", "m:cooked_chicken"]),
    ("garden_salad", ["lettuce", "tomato", "cucumber", "onion"]),
    ("chicken_curry", ["cooked_rice", "m:cooked_chicken", "curry_powder", "m:potato"]),
    ("roast_dinner", ["m:cooked_beef", "m:baked_potato", "m:carrot", "onion"]),
    ("full_breakfast", ["m:egg", "m:cooked_porkchop", "baguette", "tomato"]),
    ("dumpling_platter", ["steamed_dumpling", "steamed_dumpling", "chili_powder"]),
]


def shaped(name_, pattern, key, result):
    write_json(RECIPES / ("crafting/culinary/%s.json" % name_), {
        "type": "minecraft:crafting_shaped", "category": "misc", "pattern": pattern,
        "key": {k: ing(v) for k, v in key.items()}, "result": {"count": 1, "id": mod(result)}})


def recipes():
    for name_, ings, (res, n) in PROOFING:
        processing("proofing", name_, ings, [(res, n)], 200)
    for name_, ings, (res, n), time in BAKING:
        processing("baking", name_, ings, [(res, n)], time, heat="heated")
    for name_, ings, (res, n), time in FRYING:
        processing("frying", name_, ings, [(res, n)], time, heat="heated", fluid=oil(50))
    for name_, ings, (res, n) in NOODLES:
        processing("noodle_pressing", name_, ings, [(res, n)], 100)
    for name_, ings, mb, (res, n), time in COOKING:
        processing("pressure_cooking", name_, ings, [(res, n)], time, heat="heated", fluid=water(mb))
    for name_, ings in PLATING:
        processing("dish_plating", name_, ["dinner_plate"] + ings, [(name_, 1)], 60)
    for src, dst in (("risen_dough", "pizza_base"), ("sweet_dough", "pie_crust")):
        write_json(RECIPES / ("pressing/culinary/%s.json" % dst), {
            "type": "create:pressing", "ingredients": [ing(src)], "results": [out(dst)]})
    write_json(RECIPES / "smelting/culinary/dinner_plate.json", {
        "type": "minecraft:smelting", "category": "misc", "cookingtime": 200, "experience": 0.1,
        "ingredient": ing("unfired_plate"), "result": out("dinner_plate")})
    shaped("proofing_cabinet", ["PGP", "GMG", "PCP"],
           {"P": "#minecraft:planks", "G": "m:glass_pane", "M": "andesite_mechanism", "C": "c:andesite_casing"}, "proofing_cabinet")
    shaped("brick_oven", ["BBB", "BFB", "BMB"], {"B": "m:bricks", "F": "m:furnace", "M": "andesite_mechanism"}, "brick_oven")
    shaped("noodle_press", ["M", "P", "C"],
           {"M": "andesite_mechanism", "P": "c:mechanical_press", "C": "c:andesite_casing"}, "noodle_press")
    shaped("plating_station", ["SMS", "SCS"],
           {"S": "c:brass_sheet", "M": "c:precision_mechanism", "C": "c:brass_casing"}, "plating_station")
    shaped("deep_fryer", ["IPI", "CTC", "CKC"],
           {"I": "m:iron_bars", "P": "c:fluid_pipe", "C": "#createevenmorerecipes:gated/plates/cast_iron",
            "T": "c:fluid_tank", "K": "c:basin"}, "deep_fryer")


# ---- Tags ----------------------------------------------------------------------------------------------------------

def tags():
    item_tag("culinary_ingredients", [mod(i[0]) for i in ALL_INGREDIENTS])  # chat 3 adds its own
    append_tag(DATA / "minecraft/tags/block/mineable/pickaxe.json", [mod(s[0]) for s in STATIONS])


# ---- Lang ----------------------------------------------------------------------------------------------------------

STATION_TEXT = {
    "proofing_cabinet": (
        "A warm wooden cabinet where _dough rises_: Dough becomes Risen, Sweet, Rich or Cinnamon Dough.",
        "When turned", "A shaft from below at 16 RPM finishes a batch in 10 seconds; no heat is needed.",
        "When it is fed", "Funnels, belts and arms fill the 2 input slots and take the 4 outputs."),
    "brick_oven": (
        "A brick oven that _bakes_ bread, muffins, pizzas and pies from proofed dough.",
        "When it bakes", "It needs _heat_: a Blaze Burner or Brazier against its back, or above it (the shaft takes the bottom). "
                         "At 16 RPM a batch of bread takes 8 seconds, a pizza or pie 10.",
        "When it is fed", "Funnels, belts and arms fill the 3 input slots and take the 4 outputs."),
    "deep_fryer": (
        "A Cast Iron fryer that _deep fries_ potatoes, chicken, fish, vegetables and dough in Plant Oil.",
        "When it fries", "It needs _heat_ like the Brick Oven, and 50 mB of Plant Oil per batch. At 16 RPM a batch takes 5 seconds.",
        "When it is fed", "Pipes fill the 2000 mB oil tank; funnels and arms feed the 3 slots and take the 4 outputs."),
    "noodle_press": (
        "A stone press that squeezes dough into _noodles_ and cuts _dumpling wrappers_ from flour.",
        "When turned", "A shaft from below at 16 RPM finishes a batch in 5 seconds; no heat is needed. Cook the noodles in a Pressure Cooker.",
        "When it is fed", "Funnels, belts and arms fill the 2 input slots and take the 4 outputs."),
    "plating_station": (
        "A brass counter where a _Dinner Plate_ and up to four ingredients are plated into a _meal_.",
        "When turned", "A shaft from below at 16 RPM plates a meal in 3 seconds; the plate is used up.",
        "When it is fed", "Funnels, belts and arms fill the 5 input slots and take the 2 outputs."),
}

INFO = {
    "proofing_cabinet": "Proofing turns one Dough into one proofed dough, never more: plain Dough into Risen Dough, Dough and Sugar "
                        "into Sweet Dough, Dough and an Egg into Rich Dough, Dough and a Cinnamon Stick into Cinnamon Dough. Press "
                        "Risen Dough into a Pizza Base and Sweet Dough into a Pie Crust in a Mechanical Press.",
    "brick_oven": "Bakes Risen, Rich, Sweet and Cinnamon Dough, Pizza Bases and Pie Crusts, with a few extra ingredients, into "
                  "breads, muffins, cakes, pizzas and pies. It needs heat from a Blaze Burner or Brazier at its back or above it; "
                  "the recipe with the most ingredients wins when two fit.",
    "deep_fryer": "Fries food in 50 mB of Plant Oil per batch (pipe it into the tank; a Seed Oil Press makes it). It needs heat "
                  "from a Blaze Burner or Brazier at its back or above it. Potatoes, chicken, fish, onions, carrots, corn and "
                  "sweet dough all fry.",
    "noodle_press": "Presses Dough into Raw Pasta (with Salt: Raw Ramen), Rice into Raw Rice Noodles, and Wheat Flour into "
                    "Dumpling Wrappers. Cook the noodles in a Pressure Cooker with water, or fry the wrappers.",
    "plating_station": "Plates a meal from a Dinner Plate (smelt an Unfired Plate) and up to four ingredients. Every meal is a Feast "
                       "(10 or more hunger) for the Well Fed bonus; the JEI page shows each recipe.",
    "dinner_plate": "A plate for the Plating Station. Craft three Clay Balls in a row for Unfired Plates and smelt those; every meal uses one up.",
    "dishes": "A dish from the kitchen. Foods of 10 hunger or more are a Feast for the Well Fed variety bonus; eat different "
              "dishes in a row to keep it high. Nothing turns a dish back into an ingredient.",
    "dough": "A kitchen ingredient made in the bakery and noodle machines; see the JEI recipe pages of the Proofing Cabinet, "
             "Noodle Press and Pressure Cooker.",
}

RECIPE_TITLES = {"proofing": "Proofing", "baking": "Baking", "frying": "Deep Frying", "noodle_pressing": "Noodle Pressing",
                 "dish_plating": "Plating"}


def lang():
    L = {}
    for sid, sname, *_ in STATIONS:
        L["block.%s.%s" % (MOD, sid)] = sname
        summary, c1, b1, c2, b2 = STATION_TEXT[sid]
        k = "block.%s.%s.tooltip." % (MOD, sid)
        L[k + "summary"] = summary
        L[k + "condition1"], L[k + "behaviour1"] = c1, b1
        L[k + "condition2"], L[k + "behaviour2"] = c2, b2
        L["createevenmorerecipes.info.culinary." + sid] = INFO[sid]
    for dish in DISHES:
        L["item.%s.%s" % (MOD, dish[0])] = name(dish[0])
    for ident, _, _, how in INGREDIENTS:
        L["item.%s.%s" % (MOD, ident)] = name(ident)
        L["item.%s.%s.tooltip.summary" % (MOD, ident)] = "A kitchen ingredient. " + how
    for kind, text in RECIPE_TITLES.items():
        L["createevenmorerecipes.recipe.%s" % kind] = text
    for key in ("dinner_plate", "dishes", "dough"):
        L["createevenmorerecipes.info.culinary." + key] = INFO[key]
    write_lang(L)


def main():
    textures()
    models()
    recipes()
    tags()
    lang()
    print("Culinary kitchen: %d dishes, %d ingredients, %d machines" % (len(DISHES), len(INGREDIENTS), len(STATIONS)))


if __name__ == "__main__":
    main()

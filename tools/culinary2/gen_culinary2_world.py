#!/usr/bin/env python3
"""Culinary II chat 4, World Cuisines: the Tortilla Press, Tandoor Oven, Sushi Counter, Sandwich Station and Steamer, the 6 ingredients and 59
dishes of the chat (assets, lang, recipes), the Corn Masa milling and the Nori drying recipe, and the 25 Plating Station meals of chats 3 and 4.
Never hand-edit what it writes. Needs Pillow; a rerun leaves git status clean.

Usage (repo root): python3 tools/culinary2/gen_culinary2_world.py   (then gen_culinary_core.py and gen_culinary_kitchen.py for the shared
tags `culinary_foods` / `culinary_ingredients`, which read this update's rows through `culinary_table.py`)

Writes:
- textures/block/culinary/<machine>_{front,side,top}.png, textures/item/culinary/<food, ingredient>.png
- models/block/<machine>/{block,shaft,item}.json, models/item/*, blockstates/<machine>.json, loot_table/blocks/<machine>.json
- recipe/{tortilla_pressing,tandoor,sushi_rolling,stacking,steaming}/culinary2/ (the machines' own types), recipe/dish_plating/culinary2/ (the
  25 meals), recipe/milling/culinary2/corn_masa, recipe/drying/culinary2/nori (Bulk Drying, 1 for 1), recipe/crafting/culinary/<machine>
- tags: mineable/pickaxe (appended)
- lang: the machines, tooltips, JEI titles and info pages, the foods and ingredients
The Java mirrors: culinary2/world/World.java (+ the last five rows of culinary/kitchen/Station.java), culinary2/world/WorldFoods.java.
Numbers copied by hand into lang and the guide: tortilla pressing 5 s, tandoor 10 s, sushi rolling 5 s, stacking 3 s, steaming 10 s with 100 mB of
Water, plating 3 s.
"""

import sys
from pathlib import Path

HERE = Path(__file__).resolve().parent
sys.path.insert(0, str(HERE))
sys.path.insert(0, str(HERE.parent / "culinary"))
sys.path.insert(0, str(HERE.parent / "workshop"))
sys.path.insert(0, str(HERE.parent / "fluids2"))
from culinary_common import DATA, MOD, append_tag, asset, mod, write_json, write_lang  # noqa: E402
from culinary2_table import WORLD_DISHES, WORLD_INGREDIENTS, WORLD_STATIONS  # noqa: E402
from culinary_art import blob, dots, draw_ingredient, line, metal, rect, ring, shade  # noqa: E402
from gen_culinary2_pressing import dish_art, faces, processing, title  # noqa: E402
from gen_culinary_kitchen import RECIPES, ing, out, shaped, station_model, water  # noqa: E402
from workshop_common import box, save_texture  # noqa: E402

TAGS = DATA / MOD / "tags"
STEAM = 100  # mB of Water per steamed batch


# ---- Textures ------------------------------------------------------------------------------------------------------------

def machine_textures():
    out_ = {}
    wood, clay, bamboo, white, pine = (170, 124, 72), (190, 104, 62), (186, 170, 90), (226, 226, 218), (214, 176, 120)

    # Tortilla Press: a wooden press with a flat plate and a long lever.
    out_["tortilla_press_side"] = metal(wood, 201)
    front = metal(wood, 202)
    rect(front, 3, 4, 12, 7, shade(wood, 0.62))
    rect(front, 4, 9, 11, 10, (236, 200, 110))
    rect(front, 6, 12, 9, 13, (96, 96, 102))
    out_["tortilla_press_front"] = front
    top = metal(shade(wood, 1.08), 203)
    blob(top, 8, 8, 5.8, 5.8, (196, 198, 204), outline=False, lit=False)
    blob(top, 8, 8, 3.6, 3.6, (236, 200, 110), outline=False, lit=False)
    rect(top, 2, 7, 5, 8, (96, 60, 36))
    out_["tortilla_press_top"] = top

    # Tandoor Oven: a round clay jar with a glowing mouth.
    out_["tandoor_oven_side"] = metal(clay, 211)
    front = metal(clay, 212)
    rect(front, 4, 3, 11, 5, shade(clay, 0.7))
    blob(front, 8, 9, 3.4, 2.8, (60, 30, 24), outline=False, lit=False)
    dots(front, [(7, 10), (9, 10), (8, 9)], (244, 150, 50))
    out_["tandoor_oven_front"] = front
    top = metal(shade(clay, 1.1), 213)
    ring(top, 8, 8, 6.4, 4.6, shade(clay, 0.75), outline=False)
    blob(top, 8, 8, 3.8, 3.8, (50, 26, 22), outline=False, lit=False)
    dots(top, [(7, 7), (9, 8), (8, 9)], (244, 150, 50))
    out_["tandoor_oven_top"] = top

    # Sushi Counter: a pale wood counter with a bamboo mat and a roll on it.
    out_["sushi_counter_side"] = metal(pine, 221)
    front = metal(pine, 222)
    rect(front, 3, 3, 12, 6, shade(pine, 0.7))
    for x in (4, 7, 10):
        line(front, x, 4, x, 5, shade(pine, 0.5))
    rect(front, 5, 9, 10, 11, (250, 250, 240))
    rect(front, 6, 10, 9, 10, (246, 132, 92))
    out_["sushi_counter_front"] = front
    top = metal(shade(pine, 1.1), 223)
    rect(top, 3, 3, 12, 12, bamboo)
    for x in range(4, 12, 2):
        line(top, x, 3, x, 12, shade(bamboo, 0.7))
    rect(top, 3, 6, 12, 9, (32, 62, 46))
    rect(top, 3, 7, 12, 8, (250, 250, 240))
    out_["sushi_counter_top"] = top

    # Sandwich Station: a steel counter with a stack of bread, filling and bread.
    out_["sandwich_station_side"] = metal(white, 231)
    front = metal(white, 232)
    rect(front, 3, 3, 12, 5, shade(white, 0.7))
    rect(front, 4, 8, 11, 9, (228, 186, 112))
    rect(front, 4, 10, 11, 10, (96, 160, 64))
    rect(front, 4, 11, 11, 11, (210, 56, 44))
    rect(front, 4, 12, 11, 13, (228, 186, 112))
    out_["sandwich_station_front"] = front
    top = metal(shade(white, 1.04), 233)
    rect(top, 3, 3, 12, 12, (228, 186, 112))
    rect(top, 4, 4, 11, 11, (240, 204, 136))
    dots(top, [(6, 6), (9, 8), (7, 9)], (200, 150, 84))
    out_["sandwich_station_top"] = top

    # Steamer: stacked bamboo baskets with a lid.
    out_["steamer_side"] = metal(bamboo, 241)
    front = metal(bamboo, 242)
    for y in (4, 8, 12):
        rect(front, 2, y, 13, y, shade(bamboo, 0.6))
    for x in (4, 8, 11):
        line(front, x, 5, x, 7, shade(bamboo, 0.7))
        line(front, x, 9, x, 11, shade(bamboo, 0.7))
    out_["steamer_front"] = front
    top = metal(shade(bamboo, 1.1), 243)
    ring(top, 8, 8, 6.4, 5.4, shade(bamboo, 0.65), outline=False)
    blob(top, 8, 8, 1.8, 1.8, shade(bamboo, 0.5), outline=False, lit=False)
    out_["steamer_top"] = top
    return out_


def textures():
    for tex, img in machine_textures().items():
        save_texture("block/culinary/" + tex, img)
    for dish in WORLD_DISHES:
        save_texture("item/culinary/" + dish[0], dish_art(dish[3], dish[4]))
    for ident, shape, cols, _ in WORLD_INGREDIENTS:
        save_texture("item/culinary/" + ident, draw_ingredient(shape, cols))


# ---- Models --------------------------------------------------------------------------------------------------------------

def elements(sid):
    if sid == "tortilla_press":
        return [box([2, 3, 2], [14, 7, 14], faces(), name="base"),
                box([3, 7, 3], [13, 8, 13], faces("#side", "#side", "#top"), name="plate"),
                box([6, 8, 11], [10, 15, 13], faces("#side", "#side", "#side"), name="post"),
                box([3, 13, 4], [13, 15, 10], faces("#side", "#side", "#top"), name="arm"),
                box([13, 12, 6], [16, 13, 8], faces("#side", "#side", "#side"), name="lever")]
    if sid == "tandoor_oven":
        return [box([3, 3, 3], [13, 11, 13], faces(), name="body"),
                box([4, 11, 4], [12, 13, 12], faces("#side", "#side", "#top"), name="shoulder"),
                box([5, 13, 5], [11, 15, 11], faces("#side", "#side", "#top"), name="rim"),
                box([1, 3, 6], [3, 8, 10], faces("#side", "#side", "#side"), name="handle_west"),
                box([13, 3, 6], [15, 8, 10], faces("#side", "#side", "#side"), name="handle_east")]
    if sid == "sushi_counter":
        return [box([1, 3, 1], [15, 8, 15], faces(), name="cabinet"),
                box([0, 8, 0], [16, 10, 16], faces("#side", "#side", "#top"), name="counter"),
                box([3, 10, 3], [13, 11, 13], faces("#side", "#side", "#top"), name="mat"),
                box([4, 11, 6], [12, 13, 10], faces("#side", "#side", "#top"), name="roll")]
    if sid == "sandwich_station":
        return [box([1, 3, 1], [15, 8, 15], faces(), name="cabinet"),
                box([0, 8, 0], [16, 10, 16], faces("#side", "#side", "#top"), name="counter"),
                box([3, 10, 3], [13, 12, 13], faces("#side", "#side", "#top"), name="bread"),
                box([4, 12, 4], [12, 13, 12], faces("#side", "#side", "#side"), name="filling"),
                box([3, 13, 3], [13, 15, 13], faces("#side", "#side", "#top"), name="slice")]
    if sid == "steamer":
        return [box([2, 3, 2], [14, 7, 14], faces(), name="pot"),
                box([2, 7, 2], [14, 10, 14], faces("#side", "#side", "#top"), name="basket_low"),
                box([2, 10, 2], [14, 13, 14], faces("#side", "#side", "#top"), name="basket_high"),
                box([3, 13, 3], [13, 14, 13], faces("#side", "#side", "#top"), name="lid"),
                box([7, 14, 7], [9, 16, 9], faces("#side", "#side", "#side"), name="knob")]
    raise ValueError(sid)


def models():
    for sid, *_ in WORLD_STATIONS:
        station_model(sid, elements(sid))
    for ident in [d[0] for d in WORLD_DISHES] + [i[0] for i in WORLD_INGREDIENTS]:
        asset("models/item/%s.json" % ident, {"parent": "minecraft:item/generated", "textures": {"layer0": mod("item/culinary/" + ident)}})


# ---- Recipes -------------------------------------------------------------------------------------------------------------

# Tortilla Press: name, items, results, ticks
TORTILLA = [
    ("corn_tortilla", ["corn_masa", "corn_masa", "salt"], [("corn_tortilla", 4)], 100),
    ("flour_tortilla", ["c:wheat_flour", "c:wheat_flour", "salt"], [("flour_tortilla", 4)], 100),
    ("taco_shell", ["corn_tortilla", "corn_tortilla", "butter"], [("taco_shell", 2)], 100),
    ("tostada", ["corn_tortilla", "corn_tortilla", "salt"], [("tostada", 2)], 100),
    ("tortilla_chips", ["corn_tortilla", "corn_tortilla", "corn_tortilla"], [("tortilla_chips", 3)], 100),
]

# Tandoor Oven (heated): name, items, results, ticks
TANDOOR = [
    ("naan", ["risen_dough", "butter"], [("naan", 2)], 200),
    ("garlic_naan", ["risen_dough", "butter", "garlic"], [("garlic_naan", 2)], 200),
    ("tandoori_chicken", ["chicken_strips", "chicken_strips", "curry_powder"], [("tandoori_chicken", 2)], 200),
    ("chicken_tikka", ["chicken_strips", "curry_powder", "tomato_sauce"], [("chicken_tikka", 2)], 200),
    ("seekh_kebab", ["ground_lamb", "ground_lamb", "curry_powder"], [("seekh_kebab", 2)], 200),
    ("shish_kebab", ["beef_strips", "bell_pepper", "onion"], [("shish_kebab", 2)], 200),
    ("samosa", ["dumpling_wrapper", "m:potato", "curry_powder"], [("samosa", 2)], 200),
    ("tandoori_fish", ["fish_fillet", "fish_fillet", "curry_powder"], [("tandoori_fish", 2)], 200),
]

# Sushi Counter: name, items, results, ticks
SUSHI = [
    ("cucumber_maki", ["nori", "cooked_rice", "cucumber"], [("cucumber_maki", 2)], 100),
    ("salmon_maki", ["nori", "cooked_rice", "fish_fillet"], [("salmon_maki", 2)], 100),
    ("california_roll", ["nori", "cooked_rice", "cucumber", "m:carrot"], [("california_roll", 2)], 100),
    ("nigiri", ["cooked_rice", "fish_fillet"], [("nigiri", 2)], 100),
    ("tamago_nigiri", ["cooked_rice", "m:egg", "nori"], [("tamago_nigiri", 2)], 100),
    ("onigiri", ["cooked_rice", "cooked_rice", "nori"], [("onigiri", 2)], 100),
    ("temaki", ["nori", "cooked_rice", "fish_fillet", "cucumber"], [("temaki", 2)], 100),
    ("inari_sushi", ["cooked_rice", "fried_tofu"], [("inari_sushi", 2)], 100),
]

# Sandwich Station: name, items, results, ticks
STACKING = [
    ("club_sandwich", ["m:bread", "bacon", "m:cooked_chicken", "lettuce"], [("club_sandwich", 1)], 60),
    ("blt", ["m:bread", "bacon", "lettuce", "tomato"], [("blt", 1)], 60),
    ("ham_sandwich", ["m:bread", "cured_ham", "cheese", "lettuce"], [("ham_sandwich", 2)], 60),
    ("sub_sandwich", ["baguette", "salami", "cheese", "tomato"], [("sub_sandwich", 2)], 60),
    ("cheeseburger", ["brioche", "beef_patty", "cheese", "lettuce"], [("cheeseburger", 1)], 60),
    ("bacon_burger", ["brioche", "beef_patty", "bacon", "tomato"], [("bacon_burger", 1)], 60),
    ("chicken_sandwich", ["brioche", "fried_chicken", "lettuce", "tomato"], [("chicken_sandwich", 1)], 60),
    ("reuben", ["rye_bread", "salami", "sauerkraut", "cheese"], [("reuben", 1)], 60),
    ("breakfast_sandwich", ["bagel", "scrambled_eggs", "bacon", "cheese"], [("breakfast_sandwich", 1)], 60),
    ("pb_and_j", ["m:bread", "peanut_butter", "berry_jam"], [("pb_and_j", 2)], 60),
]

# Steamer (heated, 100 mB Water): name, items, results, ticks
STEAMING = [
    ("pork_bao", ["risen_dough", "ground_pork", "cabbage"], [("pork_bao", 2)], 200),
    ("veggie_bao", ["risen_dough", "cabbage", "m:carrot"], [("veggie_bao", 2)], 200),
    ("mantou", ["risen_dough", "m:sugar"], [("mantou", 2)], 200),
    ("siu_mai", ["dumpling_wrapper", "ground_pork", "ginger"], [("siu_mai", 3)], 200),
    ("rice_roll", ["raw_rice_noodles", "chicken_strips", "spinach"], [("rice_roll", 2)], 200),
    ("steamed_fish", ["fish_fillet", "fish_fillet", "ginger"], [("steamed_fish", 2)], 200),
    ("steamed_egg", ["m:egg", "m:egg", "soy_sauce"], [("steamed_egg", 2)], 200),
]

# Plating Station (dish_plating, a Dinner Plate plus up to four ingredients, one meal): chat 3 and chat 4 foods
PLATING = [
    ("beef_taco", ["taco_shell", "taco_shell", "m:cooked_beef", "tomato"], 2),
    ("fish_taco", ["taco_shell", "taco_shell", "smoked_fillet", "cabbage"], 2),
    ("chicken_burrito", ["flour_tortilla", "m:cooked_chicken", "cooked_rice", "cheese"], 1),
    ("veggie_burrito", ["flour_tortilla", "cooked_rice", "bell_pepper", "cheese"], 1),
    ("nachos", ["tortilla_chips", "cheese", "chili_pepper", "tomato"], 1),
    ("enchiladas", ["corn_tortilla", "m:cooked_chicken", "cheese", "tomato_sauce"], 1),
    ("chicken_tostada", ["tostada", "m:cooked_chicken", "lettuce", "tomato"], 1),
    ("butter_chicken", ["chicken_tikka", "tomato_sauce", "butter", "naan"], 1),
    ("kebab_platter", ["seekh_kebab", "shish_kebab", "cooked_rice", "pickled_onions"], 1),
    ("biryani", ["cooked_rice", "tandoori_chicken", "onion", "curry_powder"], 1),
    ("tandoori_feast", ["tandoori_chicken", "naan", "cooked_rice", "pickled_peppers"], 1),
    ("sushi_combo", ["salmon_maki", "cucumber_maki", "nigiri", "tamago_nigiri"], 1),
    ("chirashi_bowl", ["cooked_rice", "fish_fillet", "cucumber", "nori"], 1),
    ("poke_bowl", ["cooked_rice", "fish_fillet", "cucumber", "pickled_ginger"], 1),
    ("bento_box", ["onigiri", "teriyaki_chicken", "gyoza", "pickled_ginger"], 1),
    ("dim_sum_basket", ["pork_bao", "siu_mai", "rice_roll", "steamed_dumpling"], 1),
    ("teriyaki_bowl", ["cooked_rice", "teriyaki_chicken", "cabbage", "toasted_sesame"], 1),
    ("mapo_rice", ["cooked_rice", "mapo_tofu", "spinach"], 1),
    ("bbq_platter", ["smoked_brisket", "smoked_sausage", "cornbread", "pickles"], 1),
    ("bangers_and_mash", ["grilled_bratwurst", "grilled_bratwurst", "m:baked_potato", "butter"], 1),
    ("steak_frites", ["m:cooked_beef", "french_fries", "butter", "garlic"], 1),
    ("breakfast_platter", ["bacon", "fried_eggs", "hash_browns", "m:bread"], 1),
    ("cobb_salad", ["bacon", "m:cooked_chicken", "lettuce", "tomato"], 1),
    ("chili_cheese_fries", ["french_fries", "cheese", "chili_pepper", "beef_patty"], 1),
    ("loaded_hash", ["hash_browns", "bacon", "cheese", "scrambled_eggs"], 1),
]


def recipes():
    for name_, ings, results, time in TORTILLA:
        processing("tortilla_pressing", name_, ings, results, time)
    for name_, ings, results, time in TANDOOR:
        processing("tandoor", name_, ings, results, time, heat="heated")
    for name_, ings, results, time in SUSHI:
        processing("sushi_rolling", name_, ings, results, time)
    for name_, ings, results, time in STACKING:
        processing("stacking", name_, ings, results, time)
    for name_, ings, results, time in STEAMING:
        processing("steaming", name_, ings, results, time, heat="heated", fluid=water(STEAM))
    for name_, ings, count in PLATING:
        processing("dish_plating", name_, ["dinner_plate"] + ings, [(name_, count)], 60)
    write_json(RECIPES / "milling/culinary2/corn_masa.json", {
        "type": "create:milling", "ingredients": [ing("corn_cob")], "processing_time": 100, "results": [out("corn_masa")]})
    write_json(RECIPES / "drying/culinary2/nori.json", {
        "type": "%s:drying" % MOD, "ingredients": [ing("m:dried_kelp")], "results": [out("nori")]})
    shaped("tortilla_press", ["IPI", "LML"],
           {"I": "m:iron_ingot", "P": "m:piston", "L": "#minecraft:logs", "M": "andesite_mechanism"}, "tortilla_press")
    shaped("tandoor_oven", ["TTT", "BMB", "BBB"],
           {"T": "m:terracotta", "B": "m:bricks", "M": "andesite_mechanism"}, "tandoor_oven")
    shaped("sushi_counter", ["SBS", "SMS", "SCS"],
           {"S": "c:brass_sheet", "B": "m:bamboo", "M": "c:precision_mechanism", "C": "c:brass_casing"}, "sushi_counter")
    shaped("sandwich_station", ["BBB", "SMS", "SCS"],
           {"B": "m:bread", "S": "c:brass_sheet", "M": "c:precision_mechanism", "C": "c:brass_casing"}, "sandwich_station")
    shaped("steamer", ["BBB", "IKI", "BMB"],
           {"B": "m:bamboo", "I": "m:iron_bars", "K": "m:cauldron", "M": "andesite_mechanism"}, "steamer")


# ---- Tags ----------------------------------------------------------------------------------------------------------------

def tags():
    append_tag(DATA / "minecraft/tags/block/mineable/pickaxe.json", [mod(s[0]) for s in WORLD_STATIONS])


# ---- Lang ----------------------------------------------------------------------------------------------------------------

HEAT = "It needs _heat_ like the Brick Oven: a Blaze Burner or Brazier against its back or above it."

STATION_TEXT = {
    "tortilla_press": (
        "A wooden press that flattens _masa_ and _flour_ into tortillas, taco shells, tostadas and chips.",
        "When turned", "A shaft from below at 16 RPM finishes a batch in 5 seconds; no heat is needed. Mill Corn Cobs into Corn Masa in a Millstone.",
        "When it is fed", "Funnels, belts and arms fill the 3 input slots and take the 2 outputs."),
    "tandoor_oven": (
        "A clay oven that bakes _naan_ on its walls and roasts _tikka_, kebabs and samosas.",
        "When it roasts", HEAT + " A batch takes 10 seconds.",
        "When it is fed", "Funnels, belts and arms fill the 3 input slots and take the 2 outputs."),
    "sushi_counter": (
        "A bamboo-matted counter where _rice_, _nori_ and fish are rolled into maki, nigiri and onigiri.",
        "When turned", "A shaft from below at 16 RPM finishes a batch in 5 seconds; no heat is needed.",
        "When it is fed", "Funnels, belts and arms fill the 4 input slots and take the 2 outputs."),
    "sandwich_station": (
        "A steel counter that _stacks_ bread, fillings and sauces into sandwiches and burgers.",
        "When turned", "A shaft from below at 16 RPM finishes a sandwich in 3 seconds; no heat is needed.",
        "When it is fed", "Funnels, belts and arms fill the 4 input slots and take the 2 outputs."),
    "steamer": (
        "A stack of bamboo baskets that _steams_ bao, dumplings, rice rolls and fish.",
        "When it steams", HEAT + " Every batch uses 100 mB of Water and takes 10 seconds.",
        "When it is fed", "Pipes fill the 2000 mB Water tank; funnels and arms feed the 3 slots and take the 2 outputs."),
}

INFO = {
    "tortilla_press": "Presses Corn Masa (milled from Corn Cobs) or Wheat Flour, with Salt, into Corn and Flour Tortillas; Corn Tortillas "
                      "with Butter, Salt or each other into Taco Shells, Tostadas and Tortilla Chips. Plate them into tacos, burritos, "
                      "nachos and more in a Plating Station.",
    "tandoor_oven": "Bakes Risen Dough and Butter into Naan, and roasts chicken, lamb, beef, fish and potatoes with Curry Powder into "
                    "Tandoori Chicken, Tikka, Kebabs, Samosas and Tandoori Fish. It needs heat from a Blaze Burner or Brazier at its back "
                    "or above it.",
    "sushi_counter": "Rolls Nori (Dried Kelp, bulk dried by a fan behind a Hay Block), Cooked Rice and fillings of Fish Fillet, Cucumber, Carrot, Egg or Fried "
                     "Tofu into maki, California rolls, nigiri, onigiri, temaki and inari.",
    "sandwich_station": "Stacks bread, fillings, cheese and vegetables into club sandwiches, BLTs, subs, burgers, a reuben, a breakfast "
                        "sandwich and a PB&J.",
    "steamer": "Steams Risen Dough, Ground Pork, vegetables, wrappers, fish and eggs into bao, mantou, siu mai, rice rolls, steamed fish "
               "and steamed egg, with 100 mB of Water per batch. It needs heat from a Blaze Burner or Brazier at its back or above it.",
    "world_ingredient": "An ingredient of the world kitchens. Corn Masa is milled from Corn Cobs; Nori is Dried Kelp bulk dried by a fan behind a Hay Block; the tortilla "
                        "line is made in a Tortilla Press. The JEI recipe pages show each one.",
}

RECIPE_TITLES = {"tortilla_pressing": "Tortilla Pressing", "tandoor": "Tandoor", "sushi_rolling": "Sushi Rolling",
                 "stacking": "Sandwich Stacking", "steaming": "Steaming"}


def lang():
    L = {}
    for sid, sname, *_ in WORLD_STATIONS:
        L["block.%s.%s" % (MOD, sid)] = sname
        summary, c1, b1, c2, b2 = STATION_TEXT[sid]
        k = "block.%s.%s.tooltip." % (MOD, sid)
        L[k + "summary"] = summary
        L[k + "condition1"], L[k + "behaviour1"] = c1, b1
        L[k + "condition2"], L[k + "behaviour2"] = c2, b2
        L["createevenmorerecipes.info.culinary2." + sid] = INFO[sid]
    for dish in WORLD_DISHES:
        L["item.%s.%s" % (MOD, dish[0])] = title(dish[0])
    for ident, _, _, how in WORLD_INGREDIENTS:
        L["item.%s.%s" % (MOD, ident)] = title(ident)
        L["item.%s.%s.tooltip.summary" % (MOD, ident)] = "A kitchen ingredient. " + how
    for kind, text in RECIPE_TITLES.items():
        L["createevenmorerecipes.recipe.%s" % kind] = text
    L["createevenmorerecipes.info.culinary2.world_ingredient"] = INFO["world_ingredient"]
    write_lang(L)


def main():
    textures()
    models()
    recipes()
    tags()
    lang()
    print("Culinary II world: %d dishes, %d ingredients, %d machines, %d plated meals" % (
        len(WORLD_DISHES), len(WORLD_INGREDIENTS), len(WORLD_STATIONS), len(PLATING)))


if __name__ == "__main__":
    main()

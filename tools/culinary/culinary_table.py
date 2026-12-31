"""The Culinary update's shared table (standard library only): every crop, spice and name the generators and
`tools/check_food.py` need. The Java mirrors are `culinary/crops/CulinaryCrops.java` (CROPS) and `culinary/spices/Spices.java`;
`check_food.py` compares them. Later chats append their own tables to this file (machines, drinks, ...).
"""

import sys
from pathlib import Path

MOD = "createevenmorerecipes"

# id, seed id (== produce id when the produce is planted), produce id, nutrition, saturation, slowdown, ripe height (px), kind,
# stem colour, leaf colours, ripe colour, unripe colour
CROPS = [
    ("tomato", "tomato_seeds", "tomato", 2, 0.3, 1, 14, "vine", (86, 96, 46), [(44, 100, 40), (62, 130, 52), (88, 158, 66)], (214, 46, 36), (140, 168, 70)),
    ("rice", "rice", "rice", 0, 0.0, 1, 14, "grass", (120, 150, 60), [(98, 140, 56), (128, 168, 70), (160, 190, 90)], (226, 196, 96), (150, 176, 76)),
    ("corn", "corn_kernels", "corn_cob", 3, 0.4, 2, 16, "tall", (96, 138, 52), [(60, 118, 44), (84, 148, 58), (116, 176, 76)], (240, 202, 64), (160, 180, 80)),
    ("onion", "onion", "onion", 0, 0.0, 1, 10, "bulb", (70, 130, 52), [(56, 118, 44), (84, 152, 62), (118, 184, 84)], (226, 196, 150), (200, 190, 140)),
    ("chili", "chili_seeds", "chili_pepper", 1, 0.1, 1, 12, "vine", (84, 100, 44), [(40, 96, 36), (58, 126, 46), (82, 150, 60)], (200, 32, 28), (96, 160, 60)),
    ("lettuce", "lettuce_seeds", "lettuce", 2, 0.3, 1, 8, "rosette", (100, 150, 60), [(76, 150, 56), (110, 184, 76), (156, 214, 104)], (140, 206, 92), (110, 176, 70)),
    ("garlic", "garlic", "garlic", 0, 0.0, 1, 10, "bulb", (86, 130, 60), [(70, 120, 52), (98, 150, 70), (136, 180, 96)], (238, 232, 218), (210, 206, 190)),
    ("cucumber", "cucumber_seeds", "cucumber", 2, 0.3, 1, 14, "vine", (80, 110, 50), [(40, 100, 44), (60, 130, 54), (84, 156, 68)], (62, 130, 50), (130, 176, 80)),
    ("vanilla", "vanilla_cuttings", "vanilla_pod", 0, 0.0, 3, 16, "orchid", (84, 120, 56), [(48, 110, 52), (70, 140, 66), (98, 168, 84)], (70, 44, 28), (140, 156, 70)),
    ("pepper", "peppercorns", "peppercorns", 0, 0.0, 2, 14, "vine", (96, 84, 50), [(40, 96, 44), (58, 122, 54), (82, 148, 68)], (176, 40, 36), (120, 150, 64)),
]

# Names of the plant blocks and items that are not just the id title-cased.
NAMES = {
    "corn_kernels": "Corn Kernels", "corn_cob": "Corn Cob", "chili_pepper": "Chili Pepper", "vanilla_pod": "Vanilla Pod",
    "vanilla_cuttings": "Vanilla Cuttings", "peppercorns": "Peppercorns",
}

# Items that sit in `culinary_foods` (edible produce); later chats append their foods here.
PERENNIALS = [
    # id, cuttings, produce, edible
    ("tea_bush", "tea_cuttings", "tea_leaves", False),
    ("grape_trellis", "grape_cuttings", "grapes", True),
    ("cardamom_bush", "cardamom_cuttings", "cardamom", False),
]

# id, colour of the spice, how the player gets it (lang tooltip)
SPICES = [
    ("black_pepper", (54, 50, 48), "Mill _Peppercorns_ in a Millstone."),
    ("chili_powder", (196, 54, 30), "Mill a _Chili Pepper_ in a Millstone: 2 powder each."),
    ("garlic_powder", (226, 214, 176), "Mill _Garlic_ in a Millstone: 2 powder each."),
    ("cinnamon_stick", (150, 88, 44), "Debark _Jungle Logs_ in a Debarker."),
    ("vanilla_extract", (96, 54, 26), "Mix _Vanilla Pods_ with Sugar."),
    ("curry_powder", (216, 160, 34), "Mix Chili and Garlic Powder with Pepper, Cinnamon and a Dandelion."),
]


def title(ident):
    return NAMES.get(ident, ident.replace("_", " ").title())


def seed_ids():
    return [c[1] for c in CROPS] + [p[1] for p in PERENNIALS] + seed_ids2() + CROP_SEEDS


def edible_ids():
    out = [c[2] for c in CROPS if c[3] > 0]
    out += [p[2] for p in PERENNIALS if p[3]]
    return out + edible_ids2() + CROP_FOODS


# ---- Chat 2: Bakery and kitchen ------------------------------------------------------------------------------------
# Mirrors `culinary/kitchen/Dishes.java` (DISHES, INGREDIENTS) and `culinary/kitchen/Kitchen.java` (STATIONS).

# Dishes (foods): id, nutrition, saturation, shape, (base, accent, topping) colours, group. Group: baked (Brick Oven), fried
# (Deep Fryer), noodle (Pressure Cooker), meal (Plating Station).
DISHES = [
    ("baguette", 5, 0.6, "loaf", ((214, 160, 82), (240, 204, 128), (150, 98, 40)), "baked"),
    ("croissant", 4, 0.5, "crescent", ((226, 164, 78), (246, 206, 130), (156, 100, 40)), "baked"),
    ("garlic_bread", 6, 0.7, "loaf", ((220, 168, 90), (246, 220, 150), (96, 150, 60)), "baked"),
    ("cinnamon_roll", 6, 0.6, "swirl", ((210, 150, 84), (150, 84, 40), (246, 240, 226)), "baked"),
    ("berry_muffin", 5, 0.4, "muffin", ((214, 160, 90), (150, 98, 44), (120, 44, 120)), "baked"),
    ("chocolate_muffin", 6, 0.5, "muffin", ((110, 66, 38), (70, 40, 22), (60, 34, 20)), "baked"),
    ("vanilla_cupcake", 5, 0.5, "muffin", ((240, 222, 170), (190, 150, 100), (250, 244, 232)), "baked"),
    ("carrot_cake_slice", 7, 0.6, "slice", ((214, 130, 56), (250, 244, 230), (232, 140, 40)), "baked"),
    ("flatbread", 4, 0.5, "flat", ((232, 202, 142), (190, 140, 78), (96, 60, 30)), "baked"),
    ("pretzel", 3, 0.4, "pretzel", ((176, 108, 52), (120, 70, 30), (250, 246, 240)), "baked"),
    ("cornbread", 6, 0.6, "square", ((236, 196, 84), (196, 150, 50), (250, 226, 130)), "baked"),
    ("pizza_margherita", 10, 0.8, "pizza", ((232, 192, 120), (200, 48, 40), (250, 246, 226)), "baked"),
    ("meat_pizza", 12, 0.8, "pizza", ((232, 192, 120), (196, 44, 36), (150, 70, 50)), "baked"),
    ("veggie_pizza", 10, 0.8, "pizza", ((232, 192, 120), (86, 150, 60), (150, 70, 120)), "baked"),
    ("apple_pie", 8, 0.7, "pie", ((222, 168, 92), (150, 98, 44), (196, 60, 50)), "baked"),
    ("berry_pie", 8, 0.7, "pie", ((222, 168, 92), (150, 98, 44), (110, 40, 120)), "baked"),
    ("chicken_pot_pie", 10, 0.8, "pie", ((226, 176, 100), (150, 98, 44), (240, 220, 160)), "baked"),
    ("french_fries", 5, 0.4, "fries", ((246, 206, 84), (210, 160, 50), (196, 40, 36)), "fried"),
    ("onion_rings", 4, 0.4, "ring", ((226, 170, 80), (170, 110, 44), (246, 214, 140)), "fried"),
    ("fried_chicken", 8, 0.8, "drumstick", ((200, 130, 50), (140, 80, 30), (240, 230, 214)), "fried"),
    ("spicy_fried_chicken", 9, 0.8, "drumstick", ((196, 100, 40), (130, 56, 24), (240, 230, 214)), "fried"),
    ("fried_fish", 7, 0.7, "fillet", ((222, 160, 70), (160, 100, 40), (250, 236, 200)), "fried"),
    ("tempura_vegetables", 5, 0.5, "fries", ((240, 200, 120), (200, 150, 70), (220, 120, 40)), "fried"),
    ("doughnut", 5, 0.5, "ring", ((226, 166, 90), (150, 90, 40), (250, 220, 232)), "fried"),
    ("churro", 5, 0.5, "stick", ((220, 156, 76), (160, 100, 44), (250, 240, 226)), "fried"),
    ("corn_fritter", 4, 0.4, "blob", ((228, 176, 70), (170, 120, 40), (250, 214, 100)), "fried"),
    ("spring_roll", 6, 0.5, "stick", ((226, 170, 84), (170, 110, 44), (96, 160, 64)), "fried"),
    ("gyoza", 7, 0.6, "crescent", ((236, 204, 140), (190, 140, 70), (140, 90, 40)), "fried"),
    ("pasta", 4, 0.5, "noodles", ((244, 220, 140), (214, 180, 96), (250, 240, 200)), "noodle"),
    ("ramen_noodles", 5, 0.5, "noodles", ((246, 226, 150), (216, 186, 100), (250, 240, 200)), "noodle"),
    ("rice_noodles", 4, 0.5, "noodles", ((244, 240, 226), (210, 206, 190), (250, 250, 244)), "noodle"),
    ("cooked_rice", 4, 0.5, "rice", ((250, 250, 244), (216, 214, 202), (244, 240, 226)), "noodle"),
    ("steamed_dumpling", 6, 0.6, "crescent", ((246, 240, 226), (210, 200, 180), (200, 190, 170)), "noodle"),
    ("spaghetti_bolognese", 14, 0.8, "plate_noodles", ((244, 220, 140), (190, 44, 36), (96, 150, 60)), "meal"),
    ("ramen_bowl", 14, 0.8, "plate_noodles", ((246, 226, 150), (186, 120, 60), (96, 160, 64)), "meal"),
    ("fish_and_chips", 14, 0.8, "plate_fries", ((246, 206, 84), (222, 160, 70), (96, 150, 60)), "meal"),
    ("burger", 14, 0.8, "plate_burger", ((214, 160, 82), (110, 60, 36), (96, 170, 64)), "meal"),
    ("fried_rice", 12, 0.8, "plate_mound", ((236, 214, 150), (230, 190, 60), (96, 160, 64)), "meal"),
    ("sushi_platter", 12, 0.8, "plate_rolls", ((244, 244, 238), (232, 120, 90), (60, 90, 60)), "meal"),
    ("chicken_salad", 11, 0.7, "plate_mound", ((110, 180, 80), (226, 170, 110), (210, 56, 44)), "meal"),
    ("garden_salad", 10, 0.7, "plate_mound", ((110, 190, 84), (210, 56, 44), (120, 190, 110)), "meal"),
    ("chicken_curry", 15, 0.9, "plate_mound", ((226, 168, 40), (250, 250, 244), (196, 110, 40)), "meal"),
    ("roast_dinner", 16, 0.9, "plate_roast", ((150, 80, 50), (232, 190, 110), (226, 130, 40)), "meal"),
    ("full_breakfast", 14, 0.8, "plate_roast", ((250, 244, 226), (196, 70, 60), (226, 170, 80)), "meal"),
    ("dumpling_platter", 12, 0.7, "plate_dumplings", ((246, 240, 226), (210, 200, 180), (196, 44, 36)), "meal"),
]

# Ingredients (not edible): id, shape, (base, accent), tooltip (how the player gets it).
INGREDIENTS = [
    ("risen_dough", "lump", ((244, 226, 184), (214, 188, 140)), "Proof _Dough_ in a Proofing Cabinet."),
    ("sweet_dough", "lump", ((248, 224, 176), (220, 184, 130)), "Proof _Dough_ with Sugar in a Proofing Cabinet."),
    ("rich_dough", "lump", ((250, 226, 150), (222, 186, 100)), "Proof _Dough_ with an Egg in a Proofing Cabinet."),
    ("cinnamon_dough", "lump", ((236, 200, 150), (180, 120, 70)), "Proof _Dough_ with a Cinnamon Stick in a Proofing Cabinet."),
    ("pizza_base", "flat", ((240, 214, 160), (206, 170, 110)), "Press _Risen Dough_ in a Mechanical Press."),
    ("pie_crust", "dish", ((236, 200, 140), (190, 140, 80)), "Press _Sweet Dough_ in a Mechanical Press."),
    ("raw_pasta", "noodles", ((240, 218, 150), (210, 182, 110)), "Press _Dough_ in a Noodle Press, then cook it in a Pressure Cooker."),
    ("raw_ramen", "noodles", ((244, 224, 130), (214, 190, 96)), "Press _Dough_ and Salt in a Noodle Press, then cook it."),
    ("raw_rice_noodles", "noodles", ((244, 240, 226), (214, 210, 196)), "Press _Rice_ in a Noodle Press, then cook it."),
    ("dumpling_wrapper", "flat", ((250, 246, 236), (220, 214, 200)), "Press _Wheat Flour_ in a Noodle Press."),
    ("tomato_sauce", "jar", ((200, 40, 32), (150, 24, 20)), "Cook _Tomatoes_ and an Onion in a Pressure Cooker."),
    ("dinner_plate", "plate", ((250, 250, 246), (196, 200, 210)), "Smelt a _Clay Ball_."),
]

# The five machines: id, name, heated, stress per RPM, input slots, output slots, input tank (mB), map colour, kind.
STATIONS = [
    ("proofing_cabinet", "Proofing Cabinet", False, 2, 2, 4, 0, "wood"),
    ("brick_oven", "Brick Oven", True, 4, 3, 4, 0, "brick"),
    ("deep_fryer", "Deep Fryer", True, 4, 3, 4, 2000, "iron"),
    ("noodle_press", "Noodle Press", False, 4, 2, 4, 0, "stone"),
    ("plating_station", "Plating Station", False, 2, 5, 2, 0, "brass"),
]
STATION_RECIPE_TYPES = {
    "proofing_cabinet": "proofing", "brick_oven": "baking", "deep_fryer": "frying", "noodle_press": "noodle_pressing",
    "plating_station": "dish_plating",
}


# ---- Chat 3: Sweets, dairy, preserves ------------------------------------------------------------------------------
# Mirrors `culinary/larder/LarderFoods.java` (the foods and ingredients) and the last five rows of `culinary/kitchen/Station.java`.

# Foods: id, nutrition, saturation, shape, (base, accent, topping) colours, group. Group: sweet (Confectionery Kettle), frozen (Ice Cream
# Churn), aged (Cheese Cave), pickled (Pickling Crock), canned (Canning Line).
LARDER_DISHES = [
    ("chocolate_bar", 4, 0.4, "bar", ((98, 58, 34), (66, 38, 22), (136, 86, 52)), "sweet"),
    ("white_chocolate_bar", 4, 0.4, "bar", ((244, 232, 196), (214, 196, 150), (252, 246, 226)), "sweet"),
    ("hard_candy", 2, 0.2, "candy", ((214, 60, 84), (246, 124, 144), (250, 222, 228)), "sweet"),
    ("lollipop", 3, 0.2, "lollipop", ((226, 70, 156), (116, 66, 176), (246, 232, 164)), "sweet"),
    ("toffee", 4, 0.3, "cube", ((198, 126, 46), (150, 90, 30), (238, 180, 88)), "sweet"),
    ("caramel_apple", 6, 0.5, "applestick", ((204, 46, 46), (178, 112, 52), (132, 86, 42)), "sweet"),
    ("fudge", 5, 0.4, "cube", ((112, 66, 38), (80, 46, 26), (152, 98, 62)), "sweet"),
    ("chocolate_truffle", 4, 0.5, "truffle", ((92, 52, 30), (62, 34, 20), (250, 244, 230)), "sweet"),
    ("marshmallow", 3, 0.2, "cube", ((250, 246, 240), (226, 220, 212), (255, 255, 255)), "sweet"),
    ("gummy_bears", 4, 0.3, "bears", ((226, 52, 62), (82, 192, 72), (250, 202, 52)), "sweet"),
    ("vanilla_ice_cream", 5, 0.5, "scoop", ((250, 240, 202), (226, 190, 120), (252, 250, 236)), "frozen"),
    ("chocolate_ice_cream", 6, 0.5, "scoop", ((112, 68, 42), (226, 190, 120), (154, 98, 62)), "frozen"),
    ("berry_ice_cream", 5, 0.5, "scoop", ((228, 112, 162), (226, 190, 120), (250, 172, 202)), "frozen"),
    ("caramel_ice_cream", 6, 0.5, "scoop", ((214, 152, 72), (226, 190, 120), (246, 198, 112)), "frozen"),
    ("honey_ice_cream", 6, 0.5, "scoop", ((246, 202, 72), (226, 190, 120), (252, 228, 132)), "frozen"),
    ("popsicle", 3, 0.3, "popsicle", ((222, 62, 92), (242, 132, 152), (224, 192, 142)), "frozen"),
    ("sorbet", 4, 0.4, "cupscoop", ((250, 164, 84), (236, 240, 250), (252, 204, 144)), "frozen"),
    ("aged_cheddar", 5, 0.6, "wedge", ((238, 152, 42), (202, 112, 22), (250, 198, 92)), "aged"),
    ("gouda", 5, 0.6, "wedge", ((244, 202, 96), (206, 150, 52), (250, 226, 150)), "aged"),
    ("blue_cheese", 5, 0.5, "wedge", ((244, 240, 226), (92, 122, 172), (62, 92, 142)), "aged"),
    ("garlic_herb_cheese", 5, 0.6, "wedge", ((250, 244, 216), (82, 152, 62), (232, 228, 202)), "aged"),
    ("pepper_jack", 5, 0.6, "wedge", ((250, 238, 172), (198, 52, 38), (82, 152, 62)), "aged"),
    ("salami", 7, 0.8, "sausage", ((178, 62, 62), (122, 38, 38), (246, 222, 212)), "aged"),
    ("cured_ham", 7, 0.8, "ham", ((216, 122, 112), (246, 228, 216), (152, 72, 66)), "aged"),
    ("pickles", 3, 0.3, "jarfood", ((110, 162, 72), (198, 216, 226), (82, 122, 52)), "pickled"),
    ("kimchi", 4, 0.4, "jarfood", ((212, 72, 42), (198, 216, 226), (248, 232, 192)), "pickled"),
    ("sauerkraut", 3, 0.3, "jarfood", ((198, 216, 152), (198, 216, 226), (232, 242, 202)), "pickled"),
    ("pickled_onions", 3, 0.3, "jarfood", ((238, 192, 212), (198, 216, 226), (250, 238, 246)), "pickled"),
    ("pickled_peppers", 3, 0.3, "jarfood", ((212, 62, 38), (198, 216, 226), (246, 192, 62)), "pickled"),
    ("pickled_carrots", 3, 0.3, "jarfood", ((238, 132, 38), (198, 216, 226), (252, 182, 92)), "pickled"),
    ("pickled_herring", 6, 0.7, "jarfood", ((178, 192, 208), (198, 216, 226), (232, 238, 246)), "pickled"),
    ("canned_tomatoes", 4, 0.5, "can", ((208, 52, 42), (192, 198, 208), (252, 232, 222)), "canned"),
    ("canned_corn", 4, 0.5, "can", ((242, 202, 62), (192, 198, 208), (252, 238, 162)), "canned"),
    ("canned_fish", 6, 0.7, "can", ((92, 142, 202), (192, 198, 208), (232, 242, 252)), "canned"),
    ("canned_tomato_soup", 6, 0.6, "can", ((222, 72, 52), (192, 198, 208), (252, 242, 228)), "canned"),
    ("canned_chili", 8, 0.7, "can", ((152, 52, 32), (192, 198, 208), (238, 192, 82)), "canned"),
    ("canned_fruit", 5, 0.5, "can", ((228, 152, 72), (192, 198, 208), (252, 228, 192)), "canned"),
]

# Ingredients (not edible): id, shape, (base, accent), tooltip.
LARDER_INGREDIENTS = [
    ("caramel", "jar", ((206, 138, 52), (150, 90, 30)), "Cook _Sugar_ and Butter in a Confectionery Kettle."),
    ("berry_jam", "jar", ((148, 36, 80), (210, 80, 120)), "Cook _Sweet Berries_ and Sugar in a Confectionery Kettle."),
    ("grape_jelly", "jar", ((110, 44, 150), (170, 100, 200)), "Cook _Grapes_ and Sugar in a Confectionery Kettle."),
    ("apple_jam", "jar", ((214, 150, 50), (236, 196, 100)), "Cook _Apples_ and Sugar in a Confectionery Kettle."),
    ("empty_can", "can", ((190, 196, 208), (120, 126, 140)), "Craft three _Iron Nuggets_; the Canning Line fills it."),
]

# The larder machines, same columns as STATIONS.
LARDER_STATIONS = [
    ("confectionery_kettle", "Confectionery Kettle", True, 4, 3, 3, 0, "orange"),
    ("ice_cream_churn", "Ice Cream Churn", False, 4, 3, 3, 2000, "snow"),
    ("cheese_cave", "Cheese Cave", False, 1, 3, 3, 0, "deepslate"),
    ("pickling_crock", "Pickling Crock", False, 2, 3, 3, 2000, "terracotta"),
    ("canning_line", "Canning Line", True, 6, 3, 3, 0, "metal"),
]
STATION_RECIPE_TYPES.update({
    "confectionery_kettle": "confectionery", "ice_cream_churn": "ice_cream_churning", "cheese_cave": "cheese_aging",
    "pickling_crock": "pickling", "canning_line": "canning",
})

# ---- Chat 4: Drinks ------------------------------------------------------------------------------------------------
# Mirrors `culinary/drinks/Drinks.java` (machines, ingredients) and the last six rows of `culinary/kitchen/Station.java`. The drinks
# (fluids, items, effects) are in `culinary_drinks_table.py`; they write the generated `CulinaryFluids.java` / `CulinaryDrinkTable.java`.

# Ingredients (not edible): id, shape, (base, accent), tooltip.
DRINK_INGREDIENTS = [
    ("withered_tea_leaves", "leaves", ((120, 148, 72), (86, 112, 50)), "Wither _Tea Leaves_ on a Withering Rack."),
    ("black_tea_leaves", "leaves", ((86, 52, 34), (58, 34, 22)), "Wither Tea Leaves on a Withering Rack, twice."),
    ("dried_herbs", "leaves", ((150, 160, 84), (190, 120, 150)), "Dry _Dandelions_ or Ferns on a Withering Rack."),
    ("matcha_powder", "powder", ((104, 164, 72), (146, 204, 104)), "Mill _Withered Tea Leaves_ in a Millstone."),
    ("light_roast_beans", "beans", ((140, 92, 56), (100, 62, 36)), "Roast _Coffee Beans_ in a Coffee Roaster."),
    ("dark_roast_beans", "beans", ((70, 42, 28), (44, 26, 18)), "Roast Light Roast Beans again in a Coffee Roaster."),
    ("cocoa_nibs", "beans", ((110, 66, 40), (78, 44, 26)), "Roast _Cocoa Beans_ in a Coffee Roaster."),
]

# The drink machines, same columns as STATIONS (the Station enum puts the tanks in `MachineLayout`: output tank 2000 mB on the four
# that pour a drink).
DRINK_STATIONS = [
    ("tea_press", "Tea Press", True, 2, 3, 0, 2000, "green"),
    ("withering_rack", "Withering Rack", False, 1, 3, 3, 0, "wood"),
    ("coffee_roaster", "Coffee Roaster", True, 4, 3, 3, 0, "brown"),
    ("espresso_machine", "Espresso Machine", True, 4, 3, 0, 2000, "brass"),
    ("cocktail_shaker", "Cocktail Shaker", False, 2, 3, 0, 2000, "metal"),
    ("soda_fountain", "Soda Fountain", False, 2, 2, 0, 2000, "red"),
]
STATION_RECIPE_TYPES.update({
    "tea_press": "tea_pressing", "withering_rack": "withering", "coffee_roaster": "roasting", "espresso_machine": "espresso",
    "cocktail_shaker": "shaking", "soda_fountain": "soda_dispensing",
})

# ---- Bakery chat 1: Cakes ------------------------------------------------------------------------------------------
# The bakery tables are in `culinary_bakery_table.py` (cakes, frostings, batters, sponges, toppings, the Decorating Station).
from culinary_bakery_table import (BAKERY_DISHES, BAKERY_INGREDIENTS, BAKERY_STATION_RECIPE_TYPES, BAKERY_STATIONS,  # noqa: E402
                                   PASTRY_DISHES, PASTRY_INGREDIENTS, PASTRY_STATIONS, SHOWPIECE_DISHES, SHOWPIECE_INGREDIENTS,
                                   CHOC_DISHES, CHOC_STATIONS)

STATION_RECIPE_TYPES.update(BAKERY_STATION_RECIPE_TYPES)

ALL_DISHES = DISHES + LARDER_DISHES + BAKERY_DISHES + PASTRY_DISHES + SHOWPIECE_DISHES + CHOC_DISHES
ALL_INGREDIENTS = INGREDIENTS + LARDER_INGREDIENTS + DRINK_INGREDIENTS + BAKERY_INGREDIENTS + PASTRY_INGREDIENTS + SHOWPIECE_INGREDIENTS
ALL_STATIONS = STATIONS + LARDER_STATIONS + DRINK_STATIONS + BAKERY_STATIONS + PASTRY_STATIONS + CHOC_STATIONS

# ---- Gulab jamun: the table is culinary_mithai_table.py ----
from culinary_mithai_table import MITHAI_DISHES, MITHAI_INGREDIENTS, MITHAI_STATIONS  # noqa: E402

STATION_RECIPE_TYPES["syrup_vat"] = "syrup_soaking"
ALL_DISHES += MITHAI_DISHES
ALL_INGREDIENTS += MITHAI_INGREDIENTS
ALL_STATIONS += MITHAI_STATIONS

# ---- Dessert Expansion chat 1, bean to bar: the table is culinary_chocolate_table.py ----
from culinary_chocolate_table import (CHOCOLATE_DISHES, CHOCOLATE_INGREDIENTS, CHOCOLATE_RECIPE_TYPES,  # noqa: E402
                                      CHOCOLATE_STATIONS)

STATION_RECIPE_TYPES.update(CHOCOLATE_RECIPE_TYPES)
ALL_DISHES += CHOCOLATE_DISHES
ALL_INGREDIENTS += CHOCOLATE_INGREDIENTS
ALL_STATIONS += CHOCOLATE_STATIONS

# ---- Dessert Expansion chat 3, the frozen parlour: the table is culinary_frozen_table.py ----
from culinary_frozen_table import FROZEN_DISHES, FROZEN_RECIPE_TYPES, FROZEN_STATIONS  # noqa: E402

STATION_RECIPE_TYPES.update(FROZEN_RECIPE_TYPES)
ALL_DISHES += FROZEN_DISHES
ALL_STATIONS += FROZEN_STATIONS

# ---- Dessert Expansion chat 5, the candy works: the table is culinary_candy_table.py ----
from culinary_candy_table import CANDY_DISHES, CANDY_RECIPE_TYPES, CANDY_STATIONS  # noqa: E402

STATION_RECIPE_TYPES.update(CANDY_RECIPE_TYPES)
ALL_DISHES += CANDY_DISHES
ALL_STATIONS += CANDY_STATIONS

# ---- Dessert Expansion chat 6, custards: the table is culinary_custard_table.py ----
from culinary_custard_table import CUSTARD_DISHES, CUSTARD_RECIPE_TYPES, CUSTARD_STATIONS  # noqa: E402

STATION_RECIPE_TYPES.update(CUSTARD_RECIPE_TYPES)
ALL_DISHES += CUSTARD_DISHES
ALL_STATIONS += CUSTARD_STATIONS

# ---- Dessert Expansion chat 7, world desserts: the table is culinary_worldsweets_table.py ----
from culinary_worldsweets_table import WORLD_SWEETS_DISHES, WORLD_SWEETS_RECIPE_TYPES, WORLD_SWEETS_STATIONS  # noqa: E402

STATION_RECIPE_TYPES.update(WORLD_SWEETS_RECIPE_TYPES)
ALL_DISHES += WORLD_SWEETS_DISHES
ALL_STATIONS += WORLD_SWEETS_STATIONS

# ---- Culinary II: the table is tools/culinary2/culinary2_table.py (one hook; its crops, bushes and spices have their own lists there) ----
sys.path.insert(0, str(Path(__file__).resolve().parent.parent / "culinary2"))
from culinary2_table import DISHES2_ALL, INGREDIENTS2_ALL, STATION_RECIPE_TYPES2, STATIONS2, edible_ids2, seed_ids2  # noqa: E402

ALL_DISHES += DISHES2_ALL
ALL_INGREDIENTS += INGREDIENTS2_ALL
ALL_STATIONS += STATIONS2
STATION_RECIPE_TYPES.update(STATION_RECIPE_TYPES2)

# ---- One-line foods: the table is foods_table.py (gen_foods.py) ----
from foods_table import FOOD_DISHES, FOOD_INGREDIENTS  # noqa: E402

ALL_DISHES += FOOD_DISHES
ALL_INGREDIENTS += FOOD_INGREDIENTS

# ---- Crops and bushes of tools/tables/crops_table.py (gen_crops.py) ----
sys.path.insert(0, str(Path(__file__).resolve().parent.parent / "tables"))
from crops_table import CROP_FOODS, CROP_SEEDS  # noqa: E402


def dish_ids():
    return [d[0] for d in ALL_DISHES]


def ingredient_ids():
    return [i[0] for i in ALL_INGREDIENTS]

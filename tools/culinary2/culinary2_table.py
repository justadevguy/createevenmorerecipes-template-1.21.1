"""Culinary II table (standard library only): the single source of the Culinary II generators (`gen_culinary2_*.py`) and of
`tools/check_food2.py`. `culinary_table.py` imports the food / ingredient / spice rows from here (one hook line) so the shared tags
(`culinary_foods`, `culinary_ingredients`, `culinary_seeds`, `culinary_spices`) stay written whole by their own generators.
The Java mirrors are `culinary2/farm/FarmCrops.java`, `FarmBushes.java`, `FarmSpices.java`, `FarmFoods.java` and the generated
`FarmPieces.java`; `check_food2.py` compares them. Later Culinary II chats append their own tables here.
Never import `culinary_table` from this file (it imports this one).
"""

# ---- Chat 1: Farm -------------------------------------------------------------------------------------------------------

# Ten crops (the same 12 fields as `culinary_table.CROPS`): id, seed id (== produce id when the produce is planted), produce id,
# nutrition (0: not edible), saturation, slowdown, ripe height (px), art kind, stem colour, leaf colours, ripe colour, unripe colour.
# Registered through `CulinaryCrops.crop(...)`, so grass seed drops, the creative tab and Create's harvesters treat them like chat 1's.
CROPS2 = [
    ("soybean", "soybeans", "soybeans", 0, 0.0, 1, 12, "vine", (84, 120, 56), [(58, 112, 48), (76, 138, 58), (104, 164, 76)],
     (196, 190, 110), (140, 168, 80)),
    ("ginger", "ginger", "ginger", 0, 0.0, 2, 12, "tall", (92, 136, 58), [(62, 118, 46), (84, 148, 60), (118, 178, 80)],
     (214, 176, 108), (170, 176, 96)),
    ("sesame", "sesame_seeds", "sesame_seeds", 0, 0.0, 1, 16, "tall", (110, 140, 62), [(76, 128, 50), (104, 156, 64), (140, 182, 86)],
     (232, 222, 186), (160, 176, 84)),
    ("bell_pepper", "bell_pepper_seeds", "bell_pepper", 2, 0.3, 1, 12, "vine", (84, 108, 50),
     [(44, 104, 40), (64, 132, 52), (90, 158, 66)], (214, 52, 40), (98, 160, 60)),
    ("eggplant", "eggplant_seeds", "eggplant", 2, 0.2, 1, 14, "vine", (84, 100, 52), [(50, 104, 48), (70, 132, 58), (96, 160, 72)],
     (92, 42, 110), (110, 150, 70)),
    ("cabbage", "cabbage_seeds", "cabbage", 2, 0.3, 1, 8, "rosette", (100, 150, 70), [(88, 150, 70), (118, 180, 86), (156, 210, 112)],
     (150, 206, 110), (112, 170, 76)),
    ("spinach", "spinach_seeds", "spinach", 2, 0.3, 1, 8, "rosette", (70, 120, 50), [(40, 100, 44), (58, 128, 54), (80, 152, 66)],
     (52, 132, 54), (92, 150, 64)),
    ("zucchini", "zucchini_seeds", "zucchini", 2, 0.3, 1, 12, "vine", (84, 110, 52), [(48, 108, 46), (68, 136, 56), (92, 160, 70)],
     (66, 128, 56), (120, 164, 76)),
    ("sweet_potato", "sweet_potato", "sweet_potato", 2, 0.3, 1, 10, "bulb", (106, 130, 58),
     [(70, 124, 52), (96, 152, 66), (132, 180, 86)], (196, 110, 70), (150, 150, 80)),
    ("peanut", "peanuts", "peanuts", 1, 0.1, 2, 8, "bulb", (88, 128, 54), [(60, 116, 48), (84, 146, 62), (118, 176, 82)],
     (214, 176, 120), (180, 170, 96)),
]

# Item art of the crop produce / seeds: produce id -> (template shape, colour override or None)
PRODUCE_ART2 = {
    "soybeans": ("pile", (196, 190, 110)), "ginger": ("bulb", (214, 176, 108)), "sesame_seeds": ("pile", (232, 222, 186)),
    "bell_pepper": ("round", None), "eggplant": ("long", None), "cabbage": ("leaf", None), "spinach": ("leaf", None),
    "zucchini": ("long", None), "sweet_potato": ("long", (200, 112, 72)), "peanuts": ("pile", (214, 176, 120)),
}

# Names that are not just the id title-cased.
NAMES2 = {"large_spice_rack": "Large Spice Rack", "toasted_sesame": "Toasted Sesame"}

# Bushes (the same 4 fields as `culinary_table.PERENNIALS`): block id, cuttings id, produce id, edible. A `PerennialBlock`: right click
# a ripe plant, it grows back from stage 1. Berries are foods (2 / 0.3); herbs are not (they are kept in a Spice Rack).
BERRY_FOOD2 = (2, 0.3)
PERENNIALS2 = [
    ("strawberry_bush", "strawberry_cuttings", "strawberry", True),
    ("blueberry_bush", "blueberry_cuttings", "blueberries", True),
    ("raspberry_bush", "raspberry_cuttings", "raspberries", True),
    ("basil_bush", "basil_cuttings", "basil", False),
    ("mint_bush", "mint_cuttings", "mint", False),
    ("rosemary_bush", "rosemary_cuttings", "rosemary", False),
    ("thyme_bush", "thyme_cuttings", "thyme", False),
]
# bush id -> (art kind, leaf colours, fruit or flower colour); kind "berry" bears fruit from stage 2, "herb" flowers at stage 3
BUSH_ART2 = {
    "strawberry_bush": ("berry", [(46, 112, 44), (66, 140, 56), (92, 166, 70)], (214, 36, 52)),
    "blueberry_bush": ("berry", [(40, 92, 52), (58, 116, 64), (84, 142, 82)], (60, 72, 176)),
    "raspberry_bush": ("berry", [(48, 108, 46), (70, 134, 58), (96, 160, 72)], (196, 40, 92)),
    "basil_bush": ("herb", [(44, 122, 48), (62, 148, 60), (92, 176, 78)], (240, 240, 236)),
    "mint_bush": ("herb", [(50, 140, 70), (72, 164, 88), (104, 192, 112)], (190, 150, 220)),
    "rosemary_bush": ("herb", [(60, 96, 70), (80, 120, 88), (108, 146, 112)], (130, 150, 230)),
    "thyme_bush": ("herb", [(70, 110, 56), (92, 134, 72), (122, 160, 94)], (236, 170, 206)),
}
# produce / cuttings leaf colour for the item art of a bush
BUSH_ITEM_COLOUR2 = {"strawberry": (214, 36, 52), "blueberries": (60, 72, 176), "raspberries": (196, 40, 92), "basil": (52, 140, 56),
                     "mint": (64, 172, 92), "rosemary": (84, 118, 96), "thyme": (100, 132, 70)}

# Spices (the same 3 fields as `culinary_table.SPICES`): id, colour, how the player gets it. Herbs also sit in the spice tag
# (the Spice Rack and the Pantry take them) but are bush produce, not spices.
SPICES2 = [
    ("ginger_powder", (214, 170, 96), "Mill _Ginger_ in a Millstone: 2 powder each."),
    ("paprika", (196, 64, 30), "Mill a _Bell Pepper_ in a Millstone: 2 paprika each."),
    ("turmeric_powder", (224, 160, 20), "Mix Ginger Powder, Black Pepper and a Dandelion in a Mixer."),
    ("toasted_sesame", (156, 106, 52), "Toast _Sesame Seeds_ in a Furnace, Smoker or Campfire."),
]
HERBS2 = [p[2] for p in PERENNIALS2 if not p[3]]

# Ingredients (not edible), the same 4 fields as `culinary_table.INGREDIENTS`: id, shape, (base, accent), tooltip
INGREDIENTS2 = [
    ("soy_flour", "flour", ((226, 214, 150), (190, 176, 110)), "Mill _Soybeans_ in a Millstone."),
    ("sweet_potato_flour", "flour", ((236, 170, 110), (200, 120, 70)), "Mill a _Sweet Potato_ in a Millstone."),
    ("peanut_butter", "jar", ((196, 140, 76), (150, 100, 50)), "Mix _3 Peanuts and Salt_ in a Mixer."),
    ("tahini", "jar", ((214, 184, 126), (170, 136, 84)), "Mix _3 Toasted Sesame and Water_ in a Mixer."),
]

# Dishes (foods) of Culinary II: the same shape as `culinary_table.DISHES` (id, nutrition, saturation, shape, colours, group).
# Chat 1 has none of its own (berries and the new produce are foods through the crop tables above).
DISHES2 = []

# Rank in the recipe graph checked by `check_food.py` (food-loop): nothing may turn a higher rank into a lower one.
# 0 seed / cutting, 1 produce, 2 spice / staple, 3 prepared food.
RANKS2 = {}
for _c in CROPS2:
    RANKS2[_c[1]] = 0
    RANKS2[_c[2]] = 1
for _p in PERENNIALS2:
    RANKS2[_p[1]] = 0
    RANKS2[_p[2]] = 1
for _s in SPICES2:
    RANKS2[_s[0]] = 2
for _i in INGREDIENTS2:
    RANKS2[_i[0]] = 2

# ---- Farm decor and the Large Spice Rack --------------------------------------------------------------------------------
# id, name, boxes (x0, y0, z0, x1, y1, z1, texture key), blurb. The boxes are both model and collision shape (generated `FarmPieces.java`).
DECOR2 = {
    "compost_bin": ("Compost Bin", [
        (1, 0, 1, 15, 1, 15, "dark"), (1, 1, 1, 15, 12, 2, "wood"), (1, 1, 14, 15, 12, 15, "wood"),
        (1, 1, 2, 2, 12, 14, "wood"), (14, 1, 2, 15, 12, 14, "wood"), (2, 1, 2, 14, 9, 14, "soil"), (3, 9, 3, 13, 10.5, 13, "leaf")],
     "A slatted wooden bin of rich compost and green scraps."),
    "produce_crate": ("Produce Crate", [
        (1, 0, 1, 15, 1, 15, "wood"), (1, 1, 1, 15, 7, 2, "wood"), (1, 1, 14, 15, 7, 15, "wood"),
        (1, 1, 2, 2, 7, 14, "wood"), (14, 1, 2, 15, 7, 14, "wood"), (2, 1, 2, 14, 6, 14, "produce")],
     "A wooden crate heaped with fresh vegetables."),
    "garden_trough": ("Garden Trough", [
        (0, 0, 3, 16, 6, 4, "wood"), (0, 0, 12, 16, 6, 13, "wood"), (0, 0, 4, 1, 6, 12, "wood"), (15, 0, 4, 16, 6, 12, "wood"),
        (1, 0, 4, 15, 1, 12, "dark"), (1, 1, 4, 15, 5, 12, "soil"), (2, 5, 5, 6, 8, 11, "leaf"), (9, 5, 5, 14, 7, 11, "leaf")],
     "A long wooden trough of soil and greens."),
    "herb_planter": ("Herb Planter", [
        (3, 0, 3, 13, 6, 13, "wood"), (4, 5, 4, 12, 6.5, 12, "soil"), (4.5, 6.5, 4.5, 11.5, 10, 11.5, "leaf"),
        (6, 10, 6, 10, 12, 10, "leaf")],
     "A small wooden planter bristling with herbs."),
}
DECOR_RECIPES2 = {
    "compost_bin": (2, ["PPP", "PCP", "PPP"], {"P": {"tag": "minecraft:planks"}, "C": {"item": "minecraft:composter"}}),
    "produce_crate": (2, ["PSP", "S S", "PSP"], {"P": {"tag": "minecraft:planks"}, "S": {"item": "minecraft:stick"}}),
    "garden_trough": (2, ["P P", "PDP", "PPP"], {"P": {"tag": "minecraft:planks"}, "D": {"item": "minecraft:dirt"}}),
    "herb_planter": (1, ["PFP", "PPP"], {"P": {"tag": "minecraft:planks"}, "F": {"item": "minecraft:flower_pot"}}),
}

SPICE_RACK_SLOTS = 9
LARGE_RACK_SLOTS = 18


def seed_ids2():
    return [c[1] for c in CROPS2] + [p[1] for p in PERENNIALS2]


def edible_ids2():
    out = [c[2] for c in CROPS2 if c[3] > 0]
    out += [p[2] for p in PERENNIALS2 if p[3]]
    out += [t[2] for t in TREES2]
    return out


def spice_tag_ids2():
    """Ids of the item tag `culinary_spices` that Culinary II adds: its spices and its herbs."""
    return [s[0] for s in SPICES2] + HERBS2


# ---- Chat 2: Orchard and Pressing ----------------------------------------------------------------------------------------
# Four fruit trees: id, name, fruit id, nutrition, saturation, fruit count (min, max), leaf colours, ripe fruit colour, trunk base height,
# extra random height, foliage height. Block ids `<id>_sapling` / `<id>_leaves` (a `FruitLeavesBlock` with a `ripe` state); the grown tree
# is the configured feature `<id>_tree` (oak log trunk). Saplings only from trades (farmers level 4 and 5, the Wandering Trader) and a rare
# leaf drop; the fruit is picked by right click and the leaf ripens again by random tick.
TREES2 = [
    ("lemon", "Lemon", "lemon", 1, 0.1, (1, 2), [(52, 120, 46), (72, 146, 58), (98, 172, 72)], (246, 222, 60), 4, 2, 3),
    ("orange", "Orange", "orange", 3, 0.3, (1, 2), [(44, 108, 44), (64, 136, 54), (90, 164, 68)], (244, 150, 34), 4, 2, 3),
    ("olive", "Olive", "olives", 1, 0.1, (1, 3), [(96, 124, 84), (122, 150, 104), (150, 176, 128)], (86, 98, 52), 3, 1, 2),
    ("peach", "Peach", "peach", 3, 0.3, (1, 2), [(60, 130, 52), (84, 158, 66), (112, 182, 82)], (248, 170, 124), 3, 2, 3),
]
FRUIT_RIPEN_ODDS = 8  # a random tick ripens an unripe leaf 1 time in this many

TREE_FRUIT_ART = {  # produce id -> (item template, colour, extra)
    "lemon": ("round", (246, 222, 60)), "orange": ("round", (244, 150, 34)), "olives": ("pile", (86, 98, 52)),
    "peach": ("round", (248, 170, 124)),
}

NAMES2.update({"olives": "Olives", "orange_marmalade": "Orange Marmalade", "peach_jam": "Peach Jam", "citrus_zest": "Citrus Zest",
               "soy_sauce": "Soy Sauce", "rice_vinegar": "Rice Vinegar", "olive_oil": "Olive Oil", "sesame_oil": "Sesame Oil",
               "soy_milk": "Soy Milk", "cold_press": "Cold Press", "culturing_crock": "Culturing Crock",
               "tempeh_rice_bowl": "Tempeh Rice Bowl"})

# Ingredients (not edible), the same 4 fields as `culinary_table.INGREDIENTS`: id, shape, (base, accent), tooltip
ORCHARD_INGREDIENTS = [
    ("tofu", "lump", ((246, 242, 224), (214, 206, 176)), "Culture _Soy Milk_ with a Lemon in a Culturing Crock."),
    ("tempeh", "lump", ((214, 190, 130), (160, 132, 84)), "Culture _Soybeans_ and Rice Vinegar in a Culturing Crock."),
    ("miso", "jar", ((196, 150, 84), (140, 100, 50)), "Culture _Soybeans, Rice_ and Salt in a Culturing Crock."),
    ("soy_sauce", "jar", ((64, 36, 22), (110, 70, 40)), "Culture _Soybeans, Wheat_ and Salt with Water in a Culturing Crock."),
    ("rice_vinegar", "jar", ((236, 224, 170), (190, 170, 110)), "Culture _Rice_ and Sugar with Water in a Culturing Crock."),
    ("citrus_zest", "lump", ((246, 190, 60), (250, 224, 120)), "A by-product of pressing _Lemons or Oranges_ in a Cold Press."),
    ("orange_marmalade", "jar", ((240, 140, 30), (252, 190, 80)), "Cook _Oranges_ and Sugar in a Confectionery Kettle."),
    ("peach_jam", "jar", ((244, 150, 90), (252, 200, 140)), "Cook _Peaches_ and Sugar in a Confectionery Kettle."),
    ("preserved_lemon", "jar", ((240, 214, 70), (198, 216, 226)), "Pickle _Lemons_ and Salt in a Pickling Crock."),
    ("pesto", "jar", ((84, 150, 60), (150, 190, 100)), "Mix _Basil, Peanuts_, Garlic Powder and Olive Oil in a Mixer."),
    ("vinaigrette", "jar", ((226, 200, 96), (160, 170, 70)), "Mix _Olive Oil, Rice Vinegar_ and Salt in a Mixer."),
]

# Dishes (foods), the shape of `culinary_table.DISHES`: id, nutrition, saturation, shape, (base, accent, topping), group
ORCHARD_DISHES = [
    ("candied_citrus", 3, 0.3, "candy", ((248, 170, 40), (252, 214, 100), (255, 240, 200)), "sweet"),
    ("lemon_curd", 4, 0.4, "jarfood", ((248, 224, 80), (198, 216, 226), (255, 244, 170)), "sweet"),
    ("lemon_sorbet", 4, 0.4, "cupscoop", ((250, 236, 120), (236, 240, 250), (255, 248, 190)), "frozen"),
    ("orange_sorbet", 4, 0.4, "cupscoop", ((250, 160, 56), (236, 240, 250), (252, 200, 120)), "frozen"),
    ("peach_ice_cream", 6, 0.5, "scoop", ((250, 200, 150), (236, 170, 120), (255, 230, 200)), "frozen"),
    ("pickled_olives", 3, 0.3, "jarfood", ((104, 120, 56), (198, 216, 226), (150, 160, 84)), "pickled"),
    ("pickled_ginger", 3, 0.3, "jarfood", ((248, 200, 200), (198, 216, 226), (255, 226, 226)), "pickled"),
    ("canned_peaches", 5, 0.5, "can", ((250, 170, 110), (190, 196, 208), (255, 210, 160)), "canned"),
    ("olive_pizza", 8, 0.7, "pizza", ((236, 196, 120), (96, 108, 52), (250, 240, 200)), "baked"),
    ("natto", 4, 0.4, "blob", ((176, 140, 84), (120, 90, 50), (220, 200, 160)), "fermented"),
    ("sweet_potato_fries", 5, 0.5, "fries", ((236, 150, 60), (250, 190, 100), (200, 110, 40)), "fried"),
    ("zucchini_fritters", 5, 0.5, "blob", ((120, 170, 80), (226, 196, 90), (250, 240, 150)), "fried"),
    ("fried_tofu", 5, 0.5, "square", ((232, 176, 84), (250, 222, 150), (196, 130, 50)), "fried"),
    ("raisins", 3, 0.3, "truffle", ((90, 40, 96), (60, 24, 66), (140, 80, 140)), "dried"),
    ("dried_citrus_wheels", 3, 0.3, "ring", ((250, 190, 50), (252, 226, 130), (255, 244, 200)), "dried"),
    ("dried_peaches", 3, 0.3, "slice", ((246, 170, 90), (226, 130, 60), (255, 210, 150)), "dried"),
    ("fruit_leather", 4, 0.4, "flat", ((200, 60, 90), (150, 36, 66), (230, 110, 130)), "dried"),
    ("tofu_scramble", 10, 0.7, "plate_mound", ((250, 226, 120), (120, 190, 84), (196, 120, 60)), "meal"),
    ("eggplant_parmesan", 12, 0.8, "plate_mound", ((120, 60, 110), (210, 56, 44), (250, 236, 170)), "meal"),
    ("stuffed_peppers", 11, 0.8, "plate_mound", ((214, 52, 40), (240, 224, 170), (250, 240, 200)), "meal"),
    ("greek_salad", 10, 0.7, "plate_mound", ((110, 190, 84), (210, 56, 44), (104, 110, 52)), "meal"),
    ("lemon_herb_chicken", 13, 0.8, "plate_roast", ((226, 176, 96), (248, 226, 84), (96, 160, 64)), "meal"),
    ("orange_glazed_salmon", 13, 0.8, "plate_roast", ((232, 130, 96), (250, 160, 40), (96, 160, 64)), "meal"),
    ("candied_yams", 10, 0.7, "plate_mound", ((226, 120, 50), (250, 190, 110), (150, 70, 30)), "meal"),
    ("cabbage_rolls", 11, 0.7, "plate_rolls", ((150, 206, 110), (210, 56, 44), (240, 220, 160)), "meal"),
    ("miso_glazed_tofu", 11, 0.7, "plate_mound", ((236, 206, 150), (150, 100, 50), (250, 246, 230)), "meal"),
    ("peanut_noodles", 12, 0.8, "plate_noodles", ((246, 226, 150), (196, 140, 76), (96, 160, 64)), "meal"),
    ("pesto_pasta", 12, 0.8, "plate_noodles", ((244, 220, 140), (86, 150, 60), (250, 244, 220)), "meal"),
    ("tempeh_rice_bowl", 12, 0.8, "plate_mound", ((250, 248, 236), (150, 110, 60), (96, 160, 64)), "meal"),
]

# The two chat 2 machines (`STATIONS2` below adds chat 3's), the same columns as `culinary_table.STATIONS`: id, name, heated, stress per RPM, input slots, output slots,
# input tank (mB), map colour. The Cold Press also has an output tank (2000 mB) and takes one fluid in / makes one fluid out.
PRESS_STATIONS = [
    ("cold_press", "Cold Press", False, 3, 3, 1, 2000, "green"),
    ("culturing_crock", "Culturing Crock", False, 2, 3, 3, 2000, "yellow"),
]
STATION_RECIPE_TYPES2 = {"cold_press": "cold_pressing", "culturing_crock": "culturing"}

# Fluids pressed by the Cold Press, the shape of `culinary_drinks_table.FLUIDS`: id, kind, tint, flags, temperature, light, title,
# made by, used by. Four are drinks (a bottle, a filling recipe, the Beverage Tap), two are cooking oils.
PRESS_DRINKS = [
    # id, title, tint, nutrition, saturation, effect (MobEffects constant, seconds, amplifier), kind, flags
    ("lemon_juice", "Lemon Juice", "F4E050", 2, 0.2, ("JUMP", 60, 0), "WATERY", ""),
    ("orange_juice", "Orange Juice", "F2962A", 3, 0.3, ("ABSORPTION", 90, 0), "WATERY", ""),
    ("peach_juice", "Peach Juice", "F6B07A", 3, 0.3, ("MOVEMENT_SPEED", 60, 0), "WATERY", ""),
    ("soy_milk", "Soy Milk", "E6DEB8", 3, 0.3, ("DAMAGE_RESISTANCE", 45, 0), "OILY", "V2"),
]
PRESS_OILS = [
    ("olive_oil", "Olive Oil", "9CA040", "OILY", "V2"),
    ("sesame_oil", "Sesame Oil", "C8923C", "OILY", "V2"),
]
PRESS_FLUID_USE = {
    "lemon_juice": ("Cold Press (3 Lemons)", "Beverage Tap, Spout"),
    "orange_juice": ("Cold Press (3 Oranges)", "Beverage Tap, Spout"),
    "peach_juice": ("Cold Press (3 Peaches)", "Beverage Tap, Spout"),
    "soy_milk": ("Cold Press (3 Soybeans + Water)", "Beverage Tap, Spout, Culturing Crock (Tofu)"),
    "olive_oil": ("Cold Press (4 Olives)", "Mixer (Pesto, Vinaigrette)"),
    "sesame_oil": ("Cold Press (3 Toasted Sesame)", "Mixer"),
}
FLUIDS2 = ([(d[0], d[6], d[2], d[7], 0, -1, d[1], PRESS_FLUID_USE[d[0]][0], PRESS_FLUID_USE[d[0]][1]) for d in PRESS_DRINKS]
           + [(o[0], o[3], o[2], o[4], 0, -1, o[1], PRESS_FLUID_USE[o[0]][0], PRESS_FLUID_USE[o[0]][1]) for o in PRESS_OILS])


def press_item(drink_id):
    return "%s_bottle" % drink_id


# ---- Chat 3: Meat and Wok ------------------------------------------------------------------------------------------------
# Six machines (same columns as `PRESS_STATIONS`). The Butcher's Block also pours Bone Stock into a 2000 mB output tank; the Wok, Soup Pot
# and Butcher's Block take a fluid in. Heated ones (BBQ Smoker, Wok, Soup Pot, Griddle) read heat like the Brick Oven.
MEAT_STATIONS = [
    ("butchers_block", "Butcher's Block", False, 3, 3, 3, 2000, "red"),
    ("sausage_stuffer", "Sausage Stuffer", False, 3, 3, 3, 0, "pink"),
    ("bbq_smoker", "BBQ Smoker", True, 4, 3, 2, 0, "brown"),
    ("wok_station", "Wok Station", True, 4, 3, 2, 2000, "gray"),
    ("soup_pot", "Soup Pot", True, 3, 3, 1, 2000, "orange"),
    ("griddle", "Griddle", True, 3, 3, 2, 0, "black"),
]
STATIONS2 = PRESS_STATIONS + MEAT_STATIONS
STATION_RECIPE_TYPES2.update({"butchers_block": "butchering", "sausage_stuffer": "stuffing", "bbq_smoker": "bbq_smoking",
                              "wok_station": "stir_frying", "soup_pot": "simmering", "griddle": "griddling"})

NAMES2.update({"butchers_block": "Butcher's Block", "bbq_smoker": "BBQ Smoker", "bbq_rub": "BBQ Rub", "bone_stock": "Bone Stock"})

# Ingredients (not edible), the same 4 fields as `culinary_table.INGREDIENTS`: id, shape, (base, accent), tooltip. The cuts come from the
# Butcher's Block, which never gives back bones or leather; nothing turns a food back into a cut.
MEAT_INGREDIENTS = [
    ("ground_beef", "lump", ((190, 80, 70), (150, 50, 44)), "Grind _raw Beef_ in a Butcher's Block."),
    ("ground_pork", "lump", ((232, 150, 150), (196, 110, 110)), "Grind a _raw Porkchop_ in a Butcher's Block."),
    ("ground_lamb", "lump", ((200, 100, 90), (160, 70, 64)), "Grind _raw Mutton_ in a Butcher's Block."),
    ("pork_belly", "flat", ((236, 150, 140), (246, 226, 210)), "Cut a _raw Porkchop_ in a Butcher's Block. Smoke it into Bacon."),
    ("beef_brisket", "lump", ((150, 56, 50), (214, 120, 100)), "Cut 2 _raw Beef_ in a Butcher's Block. Smoke it in a BBQ Smoker."),
    ("beef_strips", "flat", ((196, 84, 76), (232, 130, 120)), "Slice _raw Beef_ in a Butcher's Block."),
    ("chicken_strips", "flat", ((244, 210, 190), (224, 170, 150)), "Slice _raw Chicken_ in a Butcher's Block."),
    ("fish_fillet", "flat", ((246, 170, 130), (250, 210, 180)), "Fillet _raw Cod or Salmon_ in a Butcher's Block."),
    ("sausage_casing", "flat", ((240, 226, 200), (210, 190, 150)), "Cut _Dried Kelp_ in a Butcher's Block."),
    ("raw_sausage", "lump", ((226, 130, 120), (190, 90, 84)), "Stuff _Ground Pork_, a Casing and Salt in a Sausage Stuffer."),
    ("raw_bratwurst", "lump", ((236, 168, 140), (200, 120, 96)), "Stuff _Ground Pork and Beef_ with a Casing in a Sausage Stuffer."),
    ("raw_hot_dog", "lump", ((234, 120, 110), (196, 80, 76)), "Stuff _Ground Beef_, a Casing and Paprika in a Sausage Stuffer."),
    ("bbq_rub", "jar", ((178, 84, 40), (120, 50, 24)), "Mix _Paprika, Sugar, Black Pepper_ and Salt in a Mixer."),
    ("stir_fry_sauce", "jar", ((70, 40, 24), (150, 100, 50)), "Mix _Soy Sauce, Ginger Powder_ and Sugar with Sesame Oil in a Mixer."),
    ("teriyaki_sauce", "jar", ((96, 52, 28), (190, 130, 60)), "Mix _Soy Sauce, Ginger Powder, Sugar_ and Rice Vinegar in a Mixer."),
]

# Dishes (foods), the shape of `culinary_table.DISHES`: id, nutrition, saturation, shape, (base, accent, topping), group. The soups are bowls
# (a `soup(...)` row in `MeatFoods.java`: eating one gives the bowl back).
MEAT_DISHES = [
    # BBQ Smoker
    ("bacon", 4, 0.5, "flat", ((196, 70, 60), (240, 200, 180), (150, 40, 36)), "smoked"),
    ("smoked_sausage", 7, 0.7, "sausage", ((150, 70, 50), (110, 50, 36), (200, 120, 90)), "smoked"),
    ("beef_jerky", 5, 0.5, "stick", ((110, 56, 40), (150, 90, 66), (80, 40, 30)), "smoked"),
    ("smoked_fillet", 6, 0.6, "fillet", ((214, 140, 80), (240, 190, 130), (170, 100, 56)), "smoked"),
    ("smoked_brisket", 11, 0.8, "ham", ((126, 60, 44), (190, 110, 84), (90, 40, 30)), "smoked"),
    # Wok Station
    ("beef_stir_fry", 9, 0.7, "plate_mound", ((150, 70, 52), (210, 56, 44), (96, 160, 64)), "wok"),
    ("chicken_stir_fry", 9, 0.7, "plate_mound", ((236, 196, 130), (120, 190, 84), (210, 120, 50)), "wok"),
    ("veggie_stir_fry", 8, 0.6, "plate_mound", ((120, 190, 84), (240, 140, 40), (210, 56, 44)), "wok"),
    ("teriyaki_chicken", 11, 0.8, "plate_roast", ((170, 90, 44), (226, 176, 96), (250, 244, 220)), "wok"),
    ("kung_pao_chicken", 11, 0.8, "plate_mound", ((200, 100, 50), (230, 190, 120), (200, 40, 36)), "wok"),
    ("chow_mein", 10, 0.7, "plate_noodles", ((220, 170, 90), (120, 190, 84), (180, 90, 44)), "wok"),
    ("mapo_tofu", 10, 0.7, "plate_mound", ((200, 60, 40), (246, 242, 224), (96, 160, 64)), "wok"),
    # Soup Pot (bowls)
    ("chicken_noodle_soup", 9, 0.7, "bowl", ((236, 200, 110), (250, 240, 200), (244, 150, 60)), "soup"),
    ("tomato_soup", 7, 0.6, "bowl", ((214, 64, 44), (250, 230, 200), (96, 160, 64)), "soup"),
    ("vegetable_soup", 7, 0.6, "bowl", ((200, 140, 70), (120, 190, 84), (244, 150, 60)), "soup"),
    ("beef_stew", 11, 0.8, "bowl", ((130, 76, 44), (196, 84, 76), (226, 190, 110)), "soup"),
    ("onion_soup", 8, 0.7, "bowl", ((190, 130, 60), (250, 230, 150), (226, 190, 110)), "soup"),
    ("miso_soup", 6, 0.5, "bowl", ((196, 150, 84), (246, 242, 224), (96, 160, 64)), "soup"),
    ("fish_chowder", 10, 0.8, "bowl", ((244, 236, 214), (246, 170, 130), (226, 190, 110)), "soup"),
    # Griddle
    ("fried_eggs", 4, 0.5, "blob", ((250, 250, 244), (250, 200, 40), (240, 220, 160)), "griddled"),
    ("scrambled_eggs", 5, 0.5, "blob", ((250, 220, 90), (250, 240, 160), (236, 190, 60)), "griddled"),
    ("omelette", 8, 0.7, "crescent", ((246, 214, 90), (250, 244, 200), (96, 160, 64)), "griddled"),
    ("hash_browns", 4, 0.5, "square", ((226, 176, 84), (250, 222, 150), (196, 130, 50)), "griddled"),
    ("grilled_cheese", 8, 0.7, "square", ((220, 160, 70), (250, 214, 90), (180, 110, 44)), "griddled"),
    ("quesadilla", 8, 0.7, "crescent", ((226, 180, 100), (250, 214, 90), (210, 56, 44)), "griddled"),
    ("breakfast_sausage", 6, 0.6, "sausage", ((190, 100, 70), (150, 70, 50), (226, 150, 110)), "griddled"),
    ("grilled_bratwurst", 7, 0.7, "sausage", ((200, 120, 80), (150, 80, 50), (240, 180, 130)), "griddled"),
    ("hot_dog", 6, 0.6, "sausage", ((210, 90, 70), (160, 60, 50), (240, 160, 130)), "griddled"),
    ("beef_patty", 6, 0.6, "flat", ((140, 76, 52), (96, 48, 34), (190, 110, 80)), "griddled"),
]

# The Butcher's Block's own fluid: id, kind, tint, flags, temperature, light, title, made by, used by (the `FLUIDS2` shape)
MEAT_FLUIDS = [("bone_stock", "WATERY", "D8C79A", "", 0, -1, "Bone Stock", "Butcher's Block (3 Bones + Water)", "Soup Pot")]
ALL_FLUIDS2 = FLUIDS2 + MEAT_FLUIDS  # every fluid of the update (textures, buckets); FLUIDS2 alone are the chat 2 press fluids

# ---- Chat 4: World Cuisines ----------------------------------------------------------------------------------------------
# Five machines (same columns as `PRESS_STATIONS`). The Tandoor Oven and the Steamer are heated; the Steamer also takes Water into a 2000 mB tank.
WORLD_STATIONS = [
    ("tortilla_press", "Tortilla Press", False, 3, 3, 2, 0, "yellow"),
    ("tandoor_oven", "Tandoor Oven", True, 4, 3, 2, 0, "orange"),
    ("sushi_counter", "Sushi Counter", False, 2, 4, 2, 0, "white"),
    ("sandwich_station", "Sandwich Station", False, 2, 4, 2, 0, "tan"),
    ("steamer", "Steamer", True, 3, 3, 2, 2000, "white"),
]
STATIONS2 = STATIONS2 + WORLD_STATIONS
STATION_RECIPE_TYPES2.update({"tortilla_press": "tortilla_pressing", "tandoor_oven": "tandoor", "sushi_counter": "sushi_rolling",
                              "sandwich_station": "stacking", "steamer": "steaming"})
NAMES2.update({"blt": "BLT", "bbq_platter": "BBQ Platter", "pb_and_j": "PB&J", "siu_mai": "Siu Mai", "pork_bao": "Pork Bao", "veggie_bao": "Veggie Bao",
               "california_roll": "California Roll", "sub_sandwich": "Submarine Sandwich", "poke_bowl": "Poke Bowl", "bento_box": "Bento Box"})

# Ingredients, the shape of `MEAT_INGREDIENTS`. Corn Masa comes from milling Corn Cobs, Nori from bulk drying Dried Kelp (a fan behind a Hay Block, 1 for 1).
WORLD_INGREDIENTS = [
    ("corn_masa", "lump", ((232, 200, 110), (196, 156, 64)), "Mill _Corn Cobs_ in a Millstone."),
    ("flour_tortilla", "flat", ((240, 226, 190), (214, 180, 120)), "Press _Wheat Flour_ and Salt in a Tortilla Press."),
    ("corn_tortilla", "flat", ((236, 200, 110), (200, 152, 60)), "Press _Corn Masa_ and Salt in a Tortilla Press."),
    ("taco_shell", "flat", ((224, 172, 70), (176, 120, 40)), "Press _Corn Tortillas_ and Butter in a Tortilla Press."),
    ("tostada", "flat", ((214, 172, 92), (168, 120, 52)), "Press _Corn Tortillas_ and Salt in a Tortilla Press."),
    ("nori", "flat", ((32, 62, 46), (64, 104, 74)), "Bulk dry _Dried Kelp_: a fan behind a Hay Block."),
]

# Dishes, the shape of `MEAT_DISHES` (the last field is the group: the machine, or `plated`).
WORLD_DISHES = [
    # Tortilla Press
    ("tortilla_chips", 4, 0.4, "fries", ((232, 184, 76), (200, 140, 50), (250, 214, 110)), "mexican"),
    # Tandoor Oven (heated)
    ("naan", 5, 0.5, "flat", ((240, 222, 172), (206, 156, 84), (130, 84, 44)), "tandoor"),
    ("garlic_naan", 6, 0.6, "flat", ((240, 222, 172), (206, 156, 84), (96, 160, 64)), "tandoor"),
    ("tandoori_chicken", 9, 0.7, "drumstick", ((206, 76, 44), (156, 44, 32), (240, 150, 80)), "tandoor"),
    ("chicken_tikka", 8, 0.7, "stick", ((214, 96, 44), (240, 172, 92), (126, 52, 32)), "tandoor"),
    ("seekh_kebab", 8, 0.7, "stick", ((172, 82, 52), (210, 130, 84), (120, 56, 36)), "tandoor"),
    ("shish_kebab", 9, 0.7, "stick", ((192, 100, 60), (210, 56, 44), (96, 160, 64)), "tandoor"),
    ("samosa", 6, 0.6, "crescent", ((214, 162, 84), (240, 202, 124), (152, 102, 44)), "tandoor"),
    ("tandoori_fish", 8, 0.7, "fillet", ((228, 112, 62), (250, 172, 112), (170, 72, 42)), "tandoor"),
    # Sushi Counter
    ("cucumber_maki", 5, 0.5, "ring", ((32, 62, 46), (250, 250, 240), (96, 160, 64)), "sushi"),
    ("salmon_maki", 6, 0.6, "ring", ((32, 62, 46), (250, 250, 240), (246, 132, 92)), "sushi"),
    ("california_roll", 7, 0.6, "ring", ((32, 62, 46), (250, 250, 240), (244, 150, 60)), "sushi"),
    ("nigiri", 6, 0.6, "fillet", ((250, 250, 240), (246, 132, 92), (222, 92, 62)), "sushi"),
    ("tamago_nigiri", 5, 0.5, "fillet", ((250, 250, 240), (250, 214, 90), (32, 62, 46)), "sushi"),
    ("onigiri", 5, 0.5, "slice", ((250, 250, 240), (32, 62, 46), (200, 200, 190)), "sushi"),
    ("temaki", 6, 0.6, "crescent", ((32, 62, 46), (250, 250, 240), (246, 132, 92)), "sushi"),
    ("inari_sushi", 6, 0.6, "square", ((206, 140, 60), (250, 250, 240), (150, 96, 40)), "sushi"),
    # Sandwich Station
    ("club_sandwich", 11, 0.8, "square", ((228, 186, 112), (238, 112, 102), (96, 160, 64)), "sandwich"),
    ("blt", 9, 0.7, "square", ((228, 186, 112), (198, 72, 62), (120, 190, 84)), "sandwich"),
    ("ham_sandwich", 8, 0.7, "square", ((228, 186, 112), (238, 152, 152), (250, 214, 90)), "sandwich"),
    ("sub_sandwich", 10, 0.8, "loaf", ((222, 172, 92), (202, 82, 72), (96, 160, 64)), "sandwich"),
    ("cheeseburger", 12, 0.8, "plate_burger", ((214, 162, 86), (142, 78, 54), (250, 214, 90)), "sandwich"),
    ("bacon_burger", 13, 0.8, "plate_burger", ((214, 162, 86), (152, 62, 52), (200, 72, 60)), "sandwich"),
    ("chicken_sandwich", 10, 0.8, "square", ((228, 186, 112), (238, 202, 132), (120, 190, 84)), "sandwich"),
    ("reuben", 11, 0.8, "square", ((152, 112, 72), (238, 112, 102), (250, 214, 90)), "sandwich"),
    ("breakfast_sandwich", 9, 0.7, "square", ((242, 228, 192), (250, 222, 92), (202, 72, 62)), "sandwich"),
    ("pb_and_j", 7, 0.6, "square", ((228, 186, 112), (192, 62, 82), (202, 152, 92)), "sandwich"),
    # Steamer (heated, Water)
    ("pork_bao", 8, 0.7, "blob", ((250, 246, 236), (236, 226, 210), (214, 150, 140)), "steamer"),
    ("veggie_bao", 7, 0.6, "blob", ((250, 246, 236), (236, 226, 210), (120, 190, 84)), "steamer"),
    ("mantou", 5, 0.5, "blob", ((250, 246, 236), (236, 226, 210), (214, 204, 186)), "steamer"),
    ("siu_mai", 7, 0.7, "plate_dumplings", ((238, 202, 122), (246, 152, 62), (202, 162, 62)), "steamer"),
    ("rice_roll", 7, 0.6, "plate_rolls", ((246, 244, 236), (226, 152, 122), (96, 160, 64)), "steamer"),
    ("steamed_fish", 9, 0.7, "fillet", ((246, 238, 222), (250, 202, 162), (96, 160, 64)), "steamer"),
    ("steamed_egg", 5, 0.5, "bowl", ((250, 232, 122), (250, 242, 172), (96, 160, 64)), "steamer"),
    # Plating Station (chats 3 and 4): every meal is a Feast (10 hunger or more)
    ("beef_taco", 11, 0.8, "crescent", ((224, 172, 70), (150, 70, 52), (96, 160, 64)), "plated"),
    ("fish_taco", 10, 0.8, "crescent", ((224, 172, 70), (246, 172, 132), (120, 190, 84)), "plated"),
    ("chicken_burrito", 13, 0.8, "plate_rolls", ((240, 226, 190), (236, 196, 130), (96, 160, 64)), "plated"),
    ("veggie_burrito", 11, 0.8, "plate_rolls", ((240, 226, 190), (120, 190, 84), (210, 56, 44)), "plated"),
    ("nachos", 10, 0.8, "plate_fries", ((232, 184, 76), (250, 214, 90), (210, 56, 44)), "plated"),
    ("enchiladas", 13, 0.8, "plate_mound", ((210, 82, 52), (250, 214, 90), (96, 160, 64)), "plated"),
    ("chicken_tostada", 11, 0.8, "plate_mound", ((214, 172, 92), (236, 200, 132), (120, 190, 84)), "plated"),
    ("butter_chicken", 14, 0.9, "plate_mound", ((216, 112, 44), (250, 232, 202), (240, 202, 122)), "plated"),
    ("kebab_platter", 14, 0.9, "plate_roast", ((172, 82, 52), (202, 102, 62), (96, 160, 64)), "plated"),
    ("biryani", 14, 0.9, "plate_mound", ((232, 192, 102), (192, 112, 52), (244, 150, 60)), "plated"),
    ("tandoori_feast", 16, 0.9, "plate_roast", ((202, 72, 42), (242, 222, 172), (96, 160, 64)), "plated"),
    ("sushi_combo", 14, 0.9, "plate_rolls", ((32, 62, 46), (246, 132, 92), (250, 250, 240)), "plated"),
    ("chirashi_bowl", 12, 0.8, "rice", ((250, 250, 240), (246, 132, 92), (96, 160, 64)), "plated"),
    ("poke_bowl", 12, 0.8, "rice", ((250, 250, 240), (226, 112, 72), (120, 190, 84)), "plated"),
    ("bento_box", 15, 0.9, "plate_roast", ((250, 250, 240), (172, 92, 46), (96, 160, 64)), "plated"),
    ("dim_sum_basket", 14, 0.9, "plate_dumplings", ((246, 236, 220), (238, 192, 112), (202, 162, 62)), "plated"),
    ("teriyaki_bowl", 13, 0.8, "rice", ((250, 250, 240), (172, 92, 46), (96, 160, 64)), "plated"),
    ("mapo_rice", 12, 0.8, "rice", ((250, 250, 240), (202, 62, 42), (246, 242, 224)), "plated"),
    ("bbq_platter", 16, 0.9, "plate_roast", ((126, 62, 44), (192, 82, 62), (228, 192, 112)), "plated"),
    ("bangers_and_mash", 13, 0.8, "plate_mound", ((246, 236, 202), (202, 122, 82), (96, 160, 64)), "plated"),
    ("steak_frites", 15, 0.9, "plate_fries", ((228, 178, 86), (142, 62, 46), (250, 244, 222)), "plated"),
    ("breakfast_platter", 13, 0.8, "plate_mound", ((250, 222, 92), (198, 72, 62), (228, 178, 86)), "plated"),
    ("cobb_salad", 12, 0.8, "plate_mound", ((120, 190, 84), (210, 56, 44), (250, 222, 92)), "plated"),
    ("chili_cheese_fries", 12, 0.8, "plate_fries", ((228, 178, 86), (250, 214, 90), (202, 58, 42)), "plated"),
    ("loaded_hash", 12, 0.8, "plate_mound", ((228, 178, 86), (198, 72, 62), (250, 214, 90)), "plated"),
]

# ---- Orchard decor: the farm decor's DiningBlock pattern (boxes are model and collision shape; generated `OrchardPieces.java`) ----
ORCHARD_DECOR2 = {
    "fruit_crate": ("Fruit Crate", [
        (1, 0, 1, 15, 1, 15, "wood"), (1, 1, 1, 15, 7, 2, "wood"), (1, 1, 14, 15, 7, 15, "wood"),
        (1, 1, 2, 2, 7, 14, "wood"), (14, 1, 2, 15, 7, 14, "wood"), (2, 1, 2, 14, 6, 14, "fruit")],
     "A wooden crate heaped with lemons, oranges and peaches."),
    "orchard_ladder": ("Orchard Ladder", [
        (3, 0, 5, 5, 16, 6, "wood"), (11, 0, 5, 13, 16, 6, "wood"), (5, 2, 5, 11, 3, 6, "wood"), (5, 6, 5, 11, 7, 6, "wood"),
        (5, 10, 5, 11, 11, 6, "wood"), (5, 14, 5, 11, 15, 6, "wood"), (3, 0, 10, 5, 12, 11, "wood"), (11, 0, 10, 13, 12, 11, "wood")],
     "A tall wooden stepladder for picking fruit."),
    "picking_basket": ("Picking Basket", [
        (3, 0, 3, 13, 1, 13, "straw"), (3, 1, 3, 13, 6, 4, "straw"), (3, 1, 12, 13, 6, 13, "straw"), (3, 1, 4, 4, 6, 12, "straw"),
        (12, 1, 4, 13, 6, 12, "straw"), (4, 1, 4, 12, 5, 12, "fruit"), (3, 6, 7.5, 13, 11, 8.5, "straw")],
     "A woven basket for carrying the harvest."),
}
ORCHARD_DECOR_RECIPES2 = {
    "fruit_crate": (2, ["PSP", "S S", "PSP"], {"P": {"tag": "minecraft:planks"}, "S": {"item": "minecraft:stick"}}),
    "orchard_ladder": (1, ["S S", "SSS", "S S"], {"S": {"item": "minecraft:stick"}}),
    "picking_basket": (1, ["S S", "SSS"], {"S": {"item": "minecraft:sugar_cane"}}),
}

# ---- Chat 5: Dining and Feasts --------------------------------------------------------------------------------------------
# Six placeable Feast blocks (`FeastBlock`, `servings` 1..6, no block entity). A Plating Station makes one from a Dinner Plate and four
# ingredients; an empty hand eats a serving (the serving dish's food), a Dinner Plate takes one as an item. The servings are dishes
# (the shape of `MEAT_DISHES`, group `feast`) that no recipe makes: only a Feast block gives them (`NOT_CRAFTED2`).
FEAST_SERVINGS = 6
FEAST_DISHES = [
    ("sliced_turkey", 12, 0.8, "plate_roast", ((200, 140, 80), (242, 222, 172), (96, 160, 64)), "feast"),
    ("pot_roast_plate", 13, 0.8, "plate_roast", ((126, 70, 46), (228, 148, 60), (238, 230, 170)), "feast"),
    ("paella_portion", 12, 0.8, "plate_mound", ((240, 200, 80), (210, 70, 50), (96, 160, 64)), "feast"),
    ("hot_pot_bowl", 12, 0.8, "bowl", ((202, 62, 42), (240, 222, 172), (96, 160, 64)), "feast"),
    ("fondue_skewer", 10, 0.8, "stick", ((250, 214, 90), (222, 172, 92), (210, 56, 44)), "feast"),
    ("sushi_sampler", 12, 0.8, "plate_rolls", ((32, 62, 46), (246, 132, 92), (250, 250, 240)), "feast"),
]
NOT_CRAFTED2 = {d[0] for d in FEAST_DISHES}

# Feast blocks: block id, name, serving dish, Plating Station ingredients (after the Dinner Plate; "m:" is minecraft), blurb.
FEASTS = [
    ("roast_turkey", "Roast Turkey", "sliced_turkey", ["m:cooked_chicken", "m:cooked_chicken", "roast_dinner", "butter"],
     "A whole roast bird on a platter with greens and drumsticks."),
    ("pot_roast", "Pot Roast", "pot_roast_plate", ["m:cooked_beef", "m:cooked_beef", "beef_stew", "m:baked_potato"],
     "A cast pot of slow roast beef in a rich gravy."),
    ("paella_pan", "Paella Pan", "paella_portion", ["cooked_rice", "m:cooked_chicken", "smoked_sausage", "bell_pepper"],
     "A wide pan of saffron-coloured rice, sausage and peppers."),
    ("hot_pot", "Hot Pot", "hot_pot_bowl", ["beef_strips", "tofu", "cabbage", "miso_soup"],
     "A bubbling copper pot of red broth with meat and vegetables."),
    ("fondue_set", "Fondue Set", "fondue_skewer", ["gouda", "aged_cheddar", "baguette", "m:apple"],
     "A pot of melted cheese over a little burner, with long skewers."),
    ("sushi_boat", "Sushi Boat", "sushi_sampler", ["sushi_combo", "california_roll", "nigiri", "temaki"],
     "A wooden boat loaded with rolls and nigiri."),
]
FEAST_RANK = 6  # above every ingredient (Bakery breads are rank 5)

# Feast art: per block, the colours of each part ("key": (main colour, accent colour, pattern)); the boxes are drawn by the generator.
FEAST_ART = {
    "roast_turkey": {"plate": ((238, 236, 226), (214, 210, 196), "plain"), "meat": ((196, 126, 62), (232, 170, 90), "ridges"),
                     "green": ((86, 150, 62), (130, 190, 90), "dots")},
    "pot_roast": {"pot": ((58, 56, 64), (86, 84, 94), "plain"), "stew": ((126, 78, 44), (176, 112, 60), "dots"),
                  "meat": ((150, 84, 52), (196, 120, 74), "ridges"), "veg": ((232, 144, 52), (250, 180, 90), "dots")},
    "paella_pan": {"pan": ((70, 68, 76), (104, 102, 112), "plain"), "rice": ((240, 200, 84), (250, 224, 130), "dots"),
                   "topping": ((204, 66, 46), (96, 160, 64), "dots")},
    "hot_pot": {"pot": ((184, 112, 62), (222, 146, 84), "plain"), "broth": ((196, 54, 38), (232, 92, 56), "dots"),
                "veg": ((96, 164, 66), (150, 200, 100), "dots"), "meat": ((226, 150, 140), (248, 190, 180), "ridges")},
    "fondue_set": {"pot": ((190, 50, 44), (226, 84, 70), "plain"), "cheese": ((250, 212, 90), (252, 234, 150), "dots"),
                   "stand": ((150, 108, 62), (186, 140, 84), "ridges"), "skewer": ((200, 164, 100), (226, 196, 140), "plain")},
    "sushi_boat": {"wood": ((170, 118, 66), (206, 154, 94), "ridges"), "rice": ((248, 248, 238), (222, 222, 210), "dots"),
                   "fish": ((240, 124, 86), (252, 168, 130), "dots"), "nori": ((30, 60, 44), (60, 96, 70), "plain")},
}

# ---- Chat 5: containers, journal, balanced diet --------------------------------------------------------------------------
# Container items (`PackedFoodItem`, rows of 9 in the vanilla `container` component; sneak + right click opens the box, a plain right
# click eats the first food inside): id, name, rows, accepts ("food", "drink" or "both").
PACKED = [
    ("lunch_box", "Lunch Box", 1, "food", "A tin lunch box: one row of food."),
    ("thermos", "Thermos", 1, "drink", "A steel flask rack: one row of drinks."),
    ("picnic_basket", "Picnic Basket", 2, "both", "A wicker basket: two rows of food and drinks."),
]
JOURNAL_MILESTONES = [25, 50, 100, 150, 200]  # foods in the Food Journal that give a message; the Chef's Hat comes at HAT_MILESTONE
HAT_MILESTONE = 100
# Balanced Diet: 4+ of these groups among the last 8 foods. Tags `createevenmorerecipes:food_group/<id>` (written by gen_culinary2_dining.py).
FOOD_GROUPS = ["fruit", "vegetable", "grain", "protein", "dairy", "sweets"]
BALANCED_MIN_GROUPS = 4
BALANCED_TICKS = 6000

# ---- Chat 6: Industrial Kitchen ------------------------------------------------------------------------------------------
# The Dishwasher (same columns as `PRESS_STATIONS`): 2 input / 2 output slots, a 2000 mB Water tank, no heat. A Dirty Plate (given back when a
# plated meal is eaten, `PLATED_MEALS` tag) goes in with Water and a Dinner Plate comes out, so the cycle makes plates only, never food.
KITCHEN_STATIONS = [("dishwasher", "Dishwasher", False, 3, 2, 2, 2000, "metal")]
STATIONS2 = STATIONS2 + KITCHEN_STATIONS
STATION_RECIPE_TYPES2.update({"dishwasher": "dishwashing"})
# name, ingredients (the Dirty Plate, then Water in mB), Dinner Plates out, ticks
DISHWASHING = [("wash_plate", 1, 50, 1, 60), ("wash_plates", 2, 100, 2, 80)]
REFRIGERATOR_SLOTS = 27
# Kitchen decor II: the farm decor's DiningBlock pattern (boxes are model and collision shape; generated `IndustrialPieces.java`).
# id: (name, facing, metal, boxes (x0, y0, z0, x1, y1, z1, texture key), blurb). Boxes of facing pieces are authored facing NORTH.
KITCHEN_DECOR2 = {
    "range_hood": ("Range Hood", True, True, [
        (1, 10, 2, 15, 12, 15, "steel"), (3, 12, 4, 13, 14, 15, "steel"), (5, 14, 8, 11, 16, 15, "steel"),
        (3, 9.5, 4, 13, 10, 13, "light"), (1, 8, 2, 15, 10, 3, "dark")],
     "A steel hood with a work light, for above a stove."),
    "stove": ("Stove", True, True, [
        (0, 0, 1, 16, 14, 16, "steel"), (0, 14, 0, 16, 15, 16, "dark"), (1, 1, 0, 15, 10, 1, "glass"), (3, 11, 0, 13, 12, 1, "dark"),
        (2, 12, 0, 4, 13, 1, "dark"), (12, 12, 0, 14, 13, 1, "dark"),
        (2.5, 15, 2.5, 7, 15.6, 7, "burner"), (9, 15, 2.5, 13.5, 15.6, 7, "burner"),
        (2.5, 15, 9, 7, 15.6, 13.5, "burner"), (9, 15, 9, 13.5, 15.6, 13.5, "burner")],
     "A four-burner stove with an oven door. It does not heat anything."),
    "prep_counter": ("Prep Counter", False, False, [
        (1, 0, 1, 15, 12, 15, "wood"), (0, 12, 0, 16, 14, 16, "board"), (3, 14, 3, 11, 14.5, 13, "steel"), (11.5, 14, 5, 13.5, 15, 7, "copper")],
     "A wooden counter with a butcher-block top and a cutting board."),
    "hanging_pot_rack": ("Hanging Pot Rack", False, True, [
        (1, 14, 7, 15, 15, 9, "iron"), (3, 9.5, 7.5, 4, 14, 8.5, "iron"), (12, 9.5, 7.5, 13, 14, 8.5, "iron"),
        (1.5, 5.5, 6, 5.5, 9.5, 10, "copper"), (10.5, 6, 6, 14.5, 9, 10, "copper"), (7, 9, 7.5, 8, 14, 8.5, "iron"), (6, 4.5, 6.5, 9, 9, 9.5, "iron")],
     "A rail of hooks with copper pots and a pan hanging from it."),
}
# id: (count, pattern, key). "m:" is minecraft, "c:" create; the Dishwasher and the Refrigerator are in `KITCHEN_CRAFTED`.
KITCHEN_DECOR_RECIPES2 = {
    "range_hood": (1, ["III", " B ", " I "], {"I": {"item": "minecraft:iron_ingot"}, "B": {"item": "minecraft:iron_bars"}}),
    "stove": (1, ["III", "IFI", "III"], {"I": {"item": "minecraft:iron_ingot"}, "F": {"item": "minecraft:furnace"}}),
    "prep_counter": (1, ["SSS", "PPP", "P P"], {"S": {"item": "minecraft:smooth_stone_slab"}, "P": {"tag": "minecraft:planks"}}),
    "hanging_pot_rack": (1, ["BBB", "N N"], {"B": {"item": "minecraft:iron_bars"}, "N": {"item": "minecraft:iron_nugget"}}),
}

# ---- Rows added to the shared tables (see the hook at the end of `culinary_table.py`) ----
DISHES2_ALL = DISHES2 + ORCHARD_DISHES + MEAT_DISHES + WORLD_DISHES + FEAST_DISHES
INGREDIENTS2_ALL = INGREDIENTS2 + ORCHARD_INGREDIENTS + MEAT_INGREDIENTS + WORLD_INGREDIENTS
for _t in TREES2:
    RANKS2[_t[0] + "_sapling"] = 0
    RANKS2[_t[2]] = 1
for _i in ORCHARD_INGREDIENTS:
    RANKS2[_i[0]] = 2
for _i in MEAT_INGREDIENTS:
    RANKS2[_i[0]] = 2
for _i in WORLD_INGREDIENTS:
    RANKS2[_i[0]] = 2
# Sandwiches on a Bakery bread (brioche, rye bread, bagel) sit above those breads (rank 5, see `BAKERY_RANKS`), so food never turns back into bread
for _d in ("cheeseburger", "bacon_burger", "chicken_sandwich", "reuben", "breakfast_sandwich"):
    RANKS2[_d] = 5
for _f in FEASTS:
    RANKS2[_f[0]] = FEAST_RANK

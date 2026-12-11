"""Fluid Expansion II drink table (X1b): fluid id -> (item id, container id). Source of fluids2/drinks/Fluids2Drinks.java's
fluid-to-item map; X7 (Pharmacy / Tavern) imports DRINK_ITEMS to build recipes with the drink items.

Containers: minecraft:glass_bottle for the bottles, createevenmorerecipes:mug for coffee and broth (a drink item
returns its container when drunk and a Beverage Tap fills one from a `drinks` fluid, 250 mB per serving).
"""

BOTTLE = "minecraft:glass_bottle"
MUG = "createevenmorerecipes:mug"

DRINK_ITEMS = {
    "beer": ("beer_bottle", BOTTLE),
    "ale": ("ale_bottle", BOTTLE),
    "stout": ("stout_bottle", BOTTLE),
    "berry_wine": ("berry_wine_bottle", BOTTLE),
    "glow_wine": ("glow_wine_bottle", BOTTLE),
    "dandelion_wine": ("dandelion_wine_bottle", BOTTLE),
    "whiskey": ("whiskey_bottle", BOTTLE),
    "rum": ("rum_bottle", BOTTLE),
    "vodka": ("vodka_bottle", BOTTLE),
    "apple_juice": ("apple_juice_bottle", BOTTLE),
    "carrot_juice": ("carrot_juice_bottle", BOTTLE),
    "berry_juice": ("berry_juice_bottle", BOTTLE),
    "melon_juice": ("melon_juice_bottle", BOTTLE),
    "glow_berry_juice": ("glow_berry_juice_bottle", BOTTLE),
    "soda_pop": ("soda_pop_bottle", BOTTLE),
    "sparkling_water": ("sparkling_water_bottle", BOTTLE),
    "mineral_water": ("mineral_water_bottle", BOTTLE),
    "coffee": ("mug_of_coffee", MUG),
    "broth": ("mug_of_broth", MUG),
}

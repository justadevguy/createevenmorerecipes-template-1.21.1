#!/usr/bin/env python3
"""Culinary II: the advancement tree `culinary2/` (data/createevenmorerecipes/advancement/culinary2/*.json) and its lang keys
(`advancements.createevenmorerecipes.culinary2.<id>.title` / `.description`). Same kinds as `gen_culinary_advancements.py`
(`place`, `own`, `all`, `stack`); later chats append rows to TREE. A run leaves git status clean (needs no Pillow).
"""
import json
import sys
from pathlib import Path

HERE = Path(__file__).resolve().parent
sys.path.insert(0, str(HERE))
sys.path.insert(0, str(HERE.parent / "culinary"))
from culinary_common import MOD, MODID_DATA, write_lang  # noqa: E402
from culinary2_table import CROPS2, FEASTS, FEAST_DISHES, INGREDIENTS2, MEAT_DISHES, PERENNIALS2, TREES2, WORLD_DISHES, seed_ids2  # noqa: E402
from gen_culinary_advancements import criteria, jid  # noqa: E402

OUT = MODID_DATA / "advancement/culinary2"

PRODUCE2 = [c[2] for c in CROPS2]
BERRY_BUSHES = [p[0] for p in PERENNIALS2 if p[3]]
BERRIES2 = [p[2] for p in PERENNIALS2 if p[3]]
HERBS2 = [p[2] for p in PERENNIALS2 if not p[3]]
HERB_BUSHES = [p[0] for p in PERENNIALS2 if not p[3]]
ICON_OF_BLOCK = {p[0]: p[1] for p in PERENNIALS2}  # a planted bush has no item: show its cuttings

# id, parent (or None), kind, items (str or list), frame, title, description
TREE = [
    ("root", None, "own", seed_ids2(), "task", "Second Harvest", "Find a new seed or cutting: farmers sell them and tall grass drops them rarely"),
    ("berry_patch", "root", "place", BERRY_BUSHES, "task", "Berry Patch", "Plant a Strawberry, Blueberry or Raspberry bush"),
    ("herb_garden", "root", "place", HERB_BUSHES, "task", "Herb Garden", "Plant Basil, Mint, Rosemary or Thyme"),
    ("large_spice_rack", "herb_garden", "place", "large_spice_rack", "task", "Spice Hoarder", "Place a Large Spice Rack with room for 18 stacks"),
    ("pantry_staples", "root", "own", [i[0] for i in INGREDIENTS2], "goal", "Pantry Staples",
     "Mill a flour, or mix Peanut Butter or Tahini"),
    ("farm_decor", "root", "own", ["compost_bin", "produce_crate", "garden_trough", "herb_planter"], "task", "Down on the Farm",
     "Craft a piece of farm decor"),
    ("rainbow_harvest", "pantry_staples", "all", PRODUCE2, "challenge", "Rainbow Harvest",
     "Hold every Culinary II crop at once: soybeans, ginger, sesame, bell pepper, eggplant, cabbage, spinach, zucchini, sweet potato and peanuts"),
    # chat 2: orchard and pressing
    ("fruit_tree", "root", "own", [t[0] + "_sapling" for t in TREES2], "task", "Orchard Starter",
     "Buy a Lemon, Orange, Olive or Peach Sapling from a farmer or the Wandering Trader (or find one in the leaves)"),
    ("first_fruit", "fruit_tree", "own", [t[2] for t in TREES2], "goal", "Fruit of the Tree",
     "Pick a ripe Lemon, Orange, Olives or Peach from a fruiting leaf block"),
    ("cold_press", "pantry_staples", "place", "cold_press", "task", "Cold Pressed", "Place a Cold Press and press olive oil, juice or soy milk"),
    ("culturing_crock", "cold_press", "place", "culturing_crock", "task", "Cultured Taste",
     "Place a Culturing Crock to make tofu, miso, soy sauce, tempeh, vinegar and natto"),
    ("tofu_maker", "culturing_crock", "own", ["tofu", "tempeh", "miso", "soy_sauce"], "goal", "Soy Master", "Make tofu, tempeh, miso or soy sauce"),
    ("orchard_decor", "fruit_tree", "own", ["fruit_crate", "orchard_ladder", "picking_basket"], "task", "Orchard Keeper",
     "Craft a Fruit Crate, Orchard Ladder or Picking Basket"),
    # chat 3: meat and wok
    ("butchers_block", "root", "place", "butchers_block", "task", "Butcher Shop", "Place a Butcher's Block to cut, grind and fillet meat"),
    ("sausage_stuffer", "butchers_block", "place", "sausage_stuffer", "task", "Link by Link", "Place a Sausage Stuffer to make sausages, bratwurst and hot dogs"),
    ("bbq_smoker", "butchers_block", "place", "bbq_smoker", "task", "Low and Slow", "Place a BBQ Smoker to smoke bacon, jerky and brisket"),
    ("wok_station", "butchers_block", "place", "wok_station", "task", "Wok This Way", "Place a Wok Station to stir fry with Sesame Oil"),
    ("soup_pot", "butchers_block", "place", "soup_pot", "task", "Simmer Down", "Place a Soup Pot to simmer soups and stews"),
    ("griddle", "butchers_block", "place", "griddle", "task", "Sizzle and Flip", "Place a Griddle for eggs, hash browns and grilled cheese"),
    ("souper_bowl", "soup_pot", "all", [d[0] for d in MEAT_DISHES if d[5] == "soup"], "challenge", "Souper Bowl",
     "Hold every soup and stew at once: chicken noodle, tomato, vegetable, beef stew, onion, miso and fish chowder"),
    # chat 4: world cuisines
    ("tortilla_press", "pantry_staples", "place", "tortilla_press", "task", "Press Play", "Place a Tortilla Press to flatten tortillas, taco shells and chips"),
    ("tandoor_oven", "tortilla_press", "place", "tandoor_oven", "task", "Clay Oven Classic", "Place a Tandoor Oven to bake naan and roast tikka and kebabs"),
    ("sushi_counter", "tortilla_press", "place", "sushi_counter", "task", "Roll With It", "Place a Sushi Counter to roll maki, nigiri and onigiri"),
    ("sandwich_station", "tortilla_press", "place", "sandwich_station", "task", "Stack Attack", "Place a Sandwich Station to stack sandwiches and burgers"),
    ("steamer", "tortilla_press", "place", "steamer", "task", "Steam Team", "Place a Steamer to steam bao, siu mai and rice rolls"),
    ("nori_sheets", "sushi_counter", "own", "nori", "task", "Seaweed Sheets", "Bulk dry Dried Kelp into Nori with a fan behind a Hay Block"),
    ("taco_night", "tortilla_press", "own", ["beef_taco", "fish_taco", "chicken_burrito", "veggie_burrito", "nachos", "enchiladas", "chicken_tostada"], "goal",
     "Taco Night", "Plate a taco, burrito, nachos, enchiladas or a tostada"),
    ("around_the_world", "steamer", "all", ["beef_taco", "butter_chicken", "sushi_combo", "dim_sum_basket", "bbq_platter", "cheeseburger"], "challenge",
     "Around the World", "Hold a taco, butter chicken, a sushi combo, a dim sum basket, a BBQ platter and a cheeseburger at once"),
    ("full_menu", "around_the_world", "all", [d[0] for d in WORLD_DISHES if d[5] == "plated"], "challenge", "The Full Menu",
     "Hold all 25 plated meals of the world kitchens at once"),
    # Chat 5: Dining and Feasts
    ("feast_table", "root", "place", [f[0] for f in FEASTS], "goal", "Set the Table",
     "Plate a Feast (a Dinner Plate and four dishes in a Plating Station) and place it"),
    ("second_helping", "feast_table", "own", [d[0] for d in FEAST_DISHES], "task", "Second Helping",
     "Take a serving from a Feast with a Dinner Plate"),
    ("packed_lunch", "root", "own", ["lunch_box", "thermos", "picnic_basket"], "task", "Packed Lunch",
     "Craft a Lunch Box, a Thermos or a Picnic Basket"),
    ("food_journal", "root", "own", "food_journal", "task", "Dear Diary", "Craft a Food Journal from a Book, a Dinner Plate and an Ink Sac"),
    ("chefs_hat", "food_journal", "own", "chefs_hat", "challenge", "Toque of Honour",
     "Eat 100 different foods of this mod: the Food Journal gives a Chef's Hat"),
    ("balanced_diet", "food_journal", "balanced", "balanced_diet", "goal", "A Balanced Plate",
     "Eat from four food groups within your last eight foods to get Balanced Diet"),
    ("feast_hall", "feast_table", "all", [f[0] for f in FEASTS], "challenge", "Feast Hall", "Hold all six Feasts at once"),
    # Chat 6: Industrial Kitchen
    ("dairy_cannery_plant", "root", "place", "dairy_cannery_plant_controller", "goal", "Industrial Dairy",
     "Build a Dairy & Cannery Plant: a Steel Grand Multiblock that scales up cheese, culturing, canning, pickling and pressing"),
    ("compressed_kitchen", "butchers_block", "place", ["compressed_" + n for n in ("cold_press", "culturing_crock", "butchers_block", "sausage_stuffer", "bbq_smoker", "wok_station", "soup_pot", "griddle", "tortilla_press", "tandoor_oven", "sushi_counter", "sandwich_station", "steamer")],
     "task", "Twice the Kitchen", "Place a Compressed twin of a Culinary II kitchen machine"),
    ("dishwasher", "feast_table", "place", "dishwasher", "task", "Clean Plate Club", "Place a Dishwasher: it washes the Dirty Plates left by plated meals into Dinner Plates"),
    ("refrigerator", "root", "place", "refrigerator", "task", "Cold Storage", "Place a Refrigerator: it keeps 27 stacks of food, but only takes them while a Cold Plate chills it"),
    ("kitchen_decor_ii", "refrigerator", "own", ["range_hood", "stove", "prep_counter", "hanging_pot_rack"], "task", "Pro Kitchen",
     "Craft a Range Hood, Stove, Prep Counter or Hanging Pot Rack"),
    # Chat 7: collections and cuisine goals
    ("berry_basket", "berry_patch", "all", BERRIES2, "challenge", "Berry Basket", "Hold Strawberries, Blueberries and Raspberries at once"),
    ("fresh_herbs", "herb_garden", "all", HERBS2, "challenge", "Fresh Herbs", "Hold Basil, Mint, Rosemary and Thyme at once"),
    ("fruit_salad", "first_fruit", "all", [t[2] for t in TREES2], "challenge", "Fruit Salad", "Hold a Lemon, an Orange, Olives and a Peach at once"),
    ("stocked_pantry", "pantry_staples", "all", [i[0] for i in INGREDIENTS2], "goal", "Stocked Pantry",
     "Hold Soy Flour, Sweet Potato Flour, Peanut Butter and Tahini at once"),
    ("charcuterie", "bbq_smoker", "all", ["bacon", "smoked_sausage", "beef_jerky", "smoked_brisket"], "goal", "Charcuterie Board",
     "Hold Bacon, Smoked Sausage, Beef Jerky and Smoked Brisket at once"),
    ("stir_fry_night", "wok_station", "own", ["beef_stir_fry", "chicken_stir_fry", "veggie_stir_fry", "teriyaki_chicken", "kung_pao_chicken", "chow_mein", "mapo_tofu"],
     "task", "Hot Wok", "Stir fry a dish in the Wok Station"),
    ("breakfast_club", "griddle", "all", ["fried_eggs", "scrambled_eggs", "omelette", "hash_browns"], "goal", "Breakfast Club",
     "Hold Fried Eggs, Scrambled Eggs, an Omelette and Hash Browns at once"),
    ("sushi_chef", "sushi_counter", "all", ["salmon_maki", "nigiri", "california_roll", "temaki"], "goal", "Sushi Chef",
     "Hold Salmon Maki, Nigiri, a California Roll and a Temaki at once"),
    ("dim_sum", "steamer", "all", ["pork_bao", "siu_mai", "mantou", "rice_roll"], "goal", "Dim Sum Cart", "Hold Pork Bao, Siu Mai, Mantou and a Rice Roll at once"),
    ("tandoori_night", "tandoor_oven", "all", ["naan", "chicken_tikka", "seekh_kebab", "samosa"], "goal", "Tandoori Night",
     "Hold Naan, Chicken Tikka, Seekh Kebab and a Samosa at once"),
    ("burger_flipper", "sandwich_station", "own", ["cheeseburger", "bacon_burger"], "task", "Burger Flipper", "Stack a Cheeseburger or a Bacon Burger"),
    ("supercompressed_kitchen", "compressed_kitchen", "place",
     ["supercompressed_" + n for n in ("cold_press", "culturing_crock", "butchers_block", "sausage_stuffer", "bbq_smoker", "wok_station", "soup_pot", "griddle", "tortilla_press", "tandoor_oven", "sushi_counter", "sandwich_station", "steamer")],
     "goal", "Industrial Gourmet", "Place a Supercompressed twin of a Culinary II kitchen machine"),
]


def main():
    OUT.mkdir(parents=True, exist_ok=True)
    lang = {}
    for adv_id, parent, kind, items, frame, title, desc in TREE:
        if kind == "balanced":
            crit = {"balanced_diet": {"trigger": "minecraft:effects_changed", "conditions": {"effects": {jid("balanced_diet"): {}}}}}
            icon = "food_journal"
        else:
            crit = criteria(kind, items)
            icon = (items if isinstance(items, list) else [items])[0]
        icon = ICON_OF_BLOCK.get(icon, icon)
        data = {
            "display": {
                "icon": {"id": jid(icon)},
                "title": {"translate": "advancements.%s.culinary2.%s.title" % (MOD, adv_id)},
                "description": {"translate": "advancements.%s.culinary2.%s.description" % (MOD, adv_id)},
                "frame": frame, "show_toast": True, "announce_to_chat": True, "hidden": False,
            },
            "criteria": crit,
            "requirements": [[k] for k in crit] if kind == "all" else [list(crit)],
        }
        if parent:
            data["parent"] = "%s:culinary2/%s" % (MOD, parent)
        else:
            data["display"]["background"] = "minecraft:textures/block/hay_block_side.png"
        (OUT / ("%s.json" % adv_id)).write_text(json.dumps(data, indent=2) + "\n")
        lang["advancements.%s.culinary2.%s.title" % (MOD, adv_id)] = title
        lang["advancements.%s.culinary2.%s.description" % (MOD, adv_id)] = desc
    write_lang(lang)
    print("Culinary II advancements: %d" % len(TREE))


if __name__ == "__main__":
    main()

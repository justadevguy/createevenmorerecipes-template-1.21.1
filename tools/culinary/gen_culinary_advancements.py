#!/usr/bin/env python3
"""Culinary update: the advancement tree `culinary/` (data/createevenmorerecipes/advancement/culinary/*.json) and its lang keys
(`advancements.createevenmorerecipes.culinary.<id>.title` / `.description`, written through culinary_common.write_lang).

Each advancement is a `place` (placed_block), an `own` (inventory_changed holding one of the items), an `all` (holding
every one of the items), a `stack` (64 of one of the items), an `effect` (effects_changed with Well Fed at a minimum
amplifier) or a `rush` (effects_changed with Sugar Rush). Ids never change, only parents. Later chats append their rows to TREE.
A run leaves git status clean.
"""
import json
import sys
from pathlib import Path

sys.path.insert(0, str(Path(__file__).resolve().parent))
from culinary_common import MOD, MODID_DATA, write_lang  # noqa: E402
from culinary_table import CROPS, PERENNIALS, seed_ids  # noqa: E402
from culinary_bakery_table import BAKER_DECOR, CAKES, CHOC_DISHES, PASTRY_DISHES  # noqa: E402

BAKERY_CAKES = [c[0] for c in CAKES]
SEASONAL = [d[0] for d in PASTRY_DISHES if d[5] == "seasonal"]
BAKERY_TWINS = ["compressed_" + n for n in ("decorating_station", "pastry_sheeter", "glazing_rack", "sourdough_crock", "cooling_rack", "chocolate_fountain")]
NUMBER_CANDLES = ["number_candle_%d" % d for d in range(10)]

OUT = MODID_DATA / "advancement/culinary"
PRODUCE = [c[2] for c in CROPS if c[3] > 0 or c[1] == c[2] and c[0] in ("rice", "onion", "garlic")]

ICON_OF_BLOCK = {"cardamom_bush": "cardamom_cuttings", "tea_bush": "tea_cuttings", "grape_trellis": "grape_cuttings"}

# id, parent (or None), kind, items (str or list), frame, title, description
TREE = [
    ("root", None, "own", [c[1] for c in CROPS] + [p[1] for p in PERENNIALS], "task", "Seeds of Flavour",
     "Find a new seed: tall grass drops them rarely and farmers sell them"),
    ("first_harvest", "root", "own", PRODUCE, "task", "Fresh Produce", "Harvest a new crop: tomatoes, corn, rice, onions and more"),
    ("tea_bush", "root", "place", "tea_bush", "task", "Tea Time", "Plant Tea Cuttings and grow a Tea Bush"),
    ("tea_leaves", "tea_bush", "own", "tea_leaves", "goal", "A Fresh Flush", "Pick Tea Leaves from a ripe Tea Bush: it bears again and again"),
    ("grape_trellis", "root", "place", "grape_trellis", "task", "Grape Expectations", "Plant Grape Cuttings and grow a Grape Trellis"),
    ("spice_rack", "first_harvest", "place", "spice_rack", "task", "Spice of Life", "Place a Spice Rack for the kitchen"),
    ("curry_powder", "spice_rack", "own", "curry_powder", "goal", "Hot Stuff",
     "Mix Chili Powder, Garlic Powder, Pepper, Cinnamon and a Dandelion into Curry Powder"),
    ("proofing_cabinet", "first_harvest", "place", "proofing_cabinet", "task", "Let It Rise",
     "Place a Proofing Cabinet and proof some Dough"),
    ("brick_oven", "proofing_cabinet", "place", "brick_oven", "task", "Hot Out of the Oven",
     "Place a Brick Oven and heat it with a Blaze Burner"),
    ("pizza_night", "brick_oven", "own", ["pizza_margherita", "meat_pizza", "veggie_pizza"], "goal", "Pizza Night",
     "Bake a pizza from a Pizza Base, cheese and toppings"),
    ("deep_fryer", "brick_oven", "place", "deep_fryer", "task", "Deep Fried", "Place a Deep Fryer and fill it with Plant Oil"),
    ("noodle_press", "proofing_cabinet", "place", "noodle_press", "task", "Noodle Around", "Place a Noodle Press"),
    ("plating_station", "noodle_press", "place", "plating_station", "task", "Fine Dining",
     "Place a Plating Station and smelt a Dinner Plate for it"),
    ("chefs_special", "plating_station", "own",
     ["spaghetti_bolognese", "ramen_bowl", "fish_and_chips", "burger", "fried_rice", "sushi_platter", "chicken_salad",
      "garden_salad", "chicken_curry", "roast_dinner", "full_breakfast", "dumpling_platter"], "goal", "Chef's Special",
     "Plate a full meal at the Plating Station"),
    ("confectionery_kettle", "brick_oven", "place", "confectionery_kettle", "task", "Sweet Tooth",
     "Place a Confectionery Kettle and heat it with a Blaze Burner"),
    ("chocolate_bar", "confectionery_kettle", "own", ["chocolate_bar", "white_chocolate_bar"], "goal", "Cocoa Cooked",
     "Cook a Chocolate Bar from cocoa beans and sugar"),
    ("ice_cream_churn", "confectionery_kettle", "place", "ice_cream_churn", "task", "Cold Comfort",
     "Place an Ice Cream Churn and put a Cold Plate beside it"),
    ("ice_cream", "ice_cream_churn", "own",
     ["vanilla_ice_cream", "chocolate_ice_cream", "berry_ice_cream", "caramel_ice_cream", "honey_ice_cream"], "goal", "Brain Freeze",
     "Churn a scoop of ice cream"),
    # Dessert Expansion chat 3, the frozen parlour
    ("gelato_freezer", "ice_cream", "place", "gelato_freezer", "task", "La Dolce Vita", "Place a Gelato Freezer"),
    ("gelato", "gelato_freezer", "own", [f + "_gelato" for f in ("vanilla", "chocolate", "stracciatella", "berry", "matcha", "caramel")],
     "task", "One Scoop or Two", "Freeze a gelato"),
    ("cone_iron", "ice_cream", "place", "cone_iron", "task", "Iron Chef", "Place a Cone Iron"),
    ("soft_serve_machine", "cone_iron", "place", "soft_serve_machine", "task", "Pull the Lever", "Place a Soft Serve Machine"),
    ("soft_serve", "soft_serve_machine", "all", [f + "_soft_serve" for f in ("vanilla", "chocolate", "swirl", "matcha")], "goal",
     "Every Swirl", "Hold every flavour of soft serve at once"),
    ("ice_shaver", "ice_cream", "place", "ice_shaver", "task", "Snow Day", "Place an Ice Shaver"),
    ("shaved_ice", "ice_shaver", "own", [f + "_shaved_ice" for f in ("berry", "melon", "caramel", "matcha")], "task", "Brain Chill",
     "Shave some ice"),
    ("ice_cream_sandwich", "gelato_freezer", "own", ["vanilla_ice_cream_sandwich", "chocolate_ice_cream_sandwich"], "task",
     "Sandwiched", "Make an ice cream sandwich"),
    # Dessert Expansion chat 4, the parlour and shop
    ("sundae_counter", "ice_cream", "place", "sundae_counter", "task", "Build Your Own", "Place a Sundae Counter"),
    ("sundae", "sundae_counter", "own", ["sundae"], "task", "With a Cherry on Top", "Serve a sundae"),
    ("banana_split", "sundae", "own", ["banana_split"], "goal", "Splitting Up", "Serve a banana split"),
    ("float", "sundae_counter", "own", [f + "_float_bottle" for f in ("cola", "cream_soda", "berry", "apple")], "task",
     "Floating Along", "Pour a float at the Soda Fountain"),
    ("dessert_display_case", "sundae_counter", "place", "dessert_display_case", "task", "Window Shopping",
     "Place a Dessert Display Case"),
    ("candy_jar", "sundae_counter", "place", "candy_jar", "task", "Hands Off the Jar", "Place a Candy Jar"),
    ("dessert_vending_machine", "dessert_display_case", "place", "dessert_vending_machine", "goal", "Exact Change Only",
     "Place a Dessert Vending Machine"),
    # Dessert Expansion chat 5, the candy works
    ("cotton_candy_spinner", "candy_jar", "place", "cotton_candy_spinner", "task", "Spun Sugar", "Place a Cotton Candy Spinner"),
    ("taffy_puller", "candy_jar", "place", "taffy_puller", "task", "Pull Your Weight", "Place a Taffy Puller"),
    ("rock_candy_crystallizer", "candy_jar", "place", "rock_candy_crystallizer", "task", "Grow Your Own", "Place a Rock Candy Crystallizer"),
    ("jawbreaker_drum", "candy_jar", "place", "jawbreaker_drum", "task", "Round and Round", "Place a Jawbreaker Drum"),
    ("sweet_shop", "cotton_candy_spinner", "all", ["pink_cotton_candy", "blue_cotton_candy", "golden_cotton_candy", "vanilla_taffy", "berry_taffy", "chocolate_taffy", "candy_cane", "clear_rock_candy", "berry_rock_candy", "amber_rock_candy", "jawbreaker", "gummy_worms", "apple_jelly", "grape_gumdrop"], "challenge",
     "Sweet Shop", "Make every candy works sweet"),
    # Dessert Expansion chat 6, custards and meringue
    ("custard_pot", "candy_jar", "place", "custard_pot", "task", "Low and Slow", "Place a Custard Pot"),
    ("dessert_trolley", "custard_pot", "all", ["flan", "chocolate_pudding", "panna_cotta", "creme_brulee", "chocolate_mousse", "tiramisu",
                                              "meringue", "vanilla_macaron", "berry_macaron", "chocolate_macaron", "chocolate_souffle",
                                              "trifle"], "challenge",
     "Dessert Trolley", "Make every custard and meringue dessert"),
    # Dessert Expansion chat 7, world desserts
    ("waffle_iron", "candy_jar", "place", "waffle_iron", "task", "Crisp Squares", "Place a Waffle Iron"),
    ("crepe_griddle", "waffle_iron", "place", "crepe_griddle", "task", "Paper Thin", "Place a Crepe Griddle"),
    ("mochi_mortar", "waffle_iron", "place", "mochi_mortar", "task", "Pound for Pound", "Place a Mochi Mortar"),
    ("world_tour", "mochi_mortar", "all", ["waffle", "crepe", "mochi", "dango", "dorayaki", "daifuku", "kulfi", "funnel_cake",
                                          "banana_fritter", "fried_ice_cream", "chocolate_churro"], "challenge",
     "Dessert World Tour", "Taste your way around the world's desserts"),
    ("cheese_cave", "proofing_cabinet", "place", "cheese_cave", "task", "Aged to Perfection", "Place a Cheese Cave"),
    ("aged_cheese", "cheese_cave", "own", ["aged_cheddar", "gouda", "blue_cheese", "garlic_herb_cheese", "pepper_jack"], "goal",
     "Say Cheese", "Age a cheese in the Cheese Cave"),
    ("pickling_crock", "first_harvest", "place", "pickling_crock", "task", "In a Pickle", "Place a Pickling Crock and fill it with Water"),
    ("canning_line", "pickling_crock", "place", "canning_line", "task", "Tin Can Alley", "Place a Canning Line"),
    ("syrup_vat", "deep_fryer", "place", "syrup_vat", "task", "Soaked Through", "Place a Syrup Vat"),
    ("gulab_jamun", "syrup_vat", "own", ["gulab_jamun", "kala_jamun", "stuffed_gulab_jamun"], "goal", "Sweet Celebration",
     "Soak a fried jamun in Gulab Syrup"),
    ("jamun_bowl", "gulab_jamun", "place", "gulab_jamun_bowl", "task", "Help Yourself", "Set out a Gulab Jamun Bowl"),
    ("canned_goods", "canning_line", "own",
     ["canned_tomatoes", "canned_corn", "canned_fish", "canned_tomato_soup", "canned_chili", "canned_fruit"], "goal",
     "Pantry Stocked", "Seal food in an Empty Can"),
    ("cocoa_conche", "chocolate_bar", "place", "cocoa_conche", "task", "Bean Grinder", "Place a Cocoa Conche"),
    ("tempering_table", "cocoa_conche", "place", "tempering_table", "task", "Good Temper",
     "Place a Tempering Table and heat it with a Blaze Burner"),
    ("chocolate_moulder", "tempering_table", "place", "chocolate_moulder", "task", "Breaking the Mould", "Place a Chocolate Moulder"),
    ("bean_to_bar", "chocolate_moulder", "own", ["dark_chocolate_bar", "ruby_chocolate_bar"], "goal", "Bean to Bar",
     "Mould a Dark or Ruby Chocolate Bar"),
    ("giant_bar", "bean_to_bar", "own",
     ["giant_dark_chocolate_bar", "giant_milk_chocolate_bar", "giant_white_chocolate_bar", "giant_ruby_chocolate_bar"], "goal",
     "Go Big", "Mould a Giant Chocolate Bar"),
    ("enrober", "bean_to_bar", "place", "enrober", "task", "Under the Curtain", "Place an Enrober"),
    ("pralines", "enrober", "own", ["caramel_praline", "honey_praline", "berry_praline", "matcha_praline"], "goal",
     "Soft Centre", "Mould a filled praline"),
    ("assortment_box", "pralines", "own", "chocolate_assortment_box", "goal", "Life Is Like...",
     "Pack seven chocolates into an Assortment Box"),
    ("surprise_egg", "bean_to_bar", "own", "chocolate_surprise_egg", "task", "What's Inside?", "Mould a Chocolate Surprise Egg"),
    ("sculpture", "bean_to_bar", "own", ["chocolate_bunny", "chocolate_swan", "chocolate_castle", "chocolate_heart"], "goal",
     "Edible Art", "Mould a chocolate sculpture"),
    ("fondue_pot", "bean_to_bar", "place", "chocolate_fondue_pot", "task", "Dip In", "Set out a Chocolate Fondue Pot"),
    ("tea_press", "tea_bush", "place", "tea_press", "task", "Steep Success", "Place a Tea Press and heat it with a Blaze Burner"),
    ("cuppa", "tea_press", "own", ["mug_of_green_tea", "mug_of_black_tea", "mug_of_herbal_tea", "mug_of_matcha", "mug_of_chai_tea"],
     "goal", "A Proper Cuppa", "Steep a tea and pour it with a Beverage Tap or a Spout"),
    ("withering_rack", "tea_press", "place", "withering_rack", "task", "Wilt and Wither", "Place a Withering Rack for Tea Leaves"),
    ("coffee_roaster", "brick_oven", "place", "coffee_roaster", "task", "Fresh Roast", "Place a Coffee Roaster and roast some Coffee Beans"),
    ("espresso_machine", "coffee_roaster", "place", "espresso_machine", "task", "Under Pressure", "Place an Espresso Machine"),
    ("barista", "espresso_machine", "own", ["mug_of_espresso", "mug_of_latte", "mug_of_cappuccino", "mug_of_mocha"], "goal", "Barista",
     "Pull an espresso, latte, cappuccino or mocha and pour it into a Mug"),
    ("cocktail_shaker", "espresso_machine", "place", "cocktail_shaker", "task", "Shaken, Not Stirred", "Place a Cocktail Shaker"),
    ("happy_hour", "cocktail_shaker", "own",
     ["old_fashioned_bottle", "bloody_mary_bottle", "white_russian_bottle", "mug_of_irish_coffee", "berry_daiquiri_bottle",
      "apple_martini_bottle"], "goal", "Happy Hour", "Shake a cocktail and bottle it"),
    ("soda_fountain", "cocktail_shaker", "place", "soda_fountain", "task", "Fizzy Business",
     "Place a Soda Fountain and put a Cold Plate beside it"),
    ("soda_jerk", "soda_fountain", "own", ["cola_bottle", "cream_soda_bottle", "berry_soda_bottle", "apple_soda_bottle"], "goal",
     "Soda Jerk", "Bottle a soda from the Soda Fountain"),
    ("compressed_twin", "brick_oven", "own", ["compressed_" + t for t in ("brick_oven", "deep_fryer", "noodle_press", "confectionery_kettle",
                                                                            "ice_cream_churn", "tea_press", "coffee_roaster")],
     "task", "Double Batch", "Craft a Compressed twin of a kitchen machine"),
    ("food_factory", "compressed_twin", "place", "food_factory_controller", "goal", "Food Factory",
     "Build a Food Factory, the Steel Grand Multiblock that bakes, fries and presses in bulk"),
    ("dining_decor", "spice_rack", "own", ["dining_table", "dining_chair", "bar_stool", "bistro_table", "plate_setting", "bakery_counter",
                                           "market_stall", "striped_awning"], "task", "Table for Two", "Craft a piece of the dining decor"),
    ("pantry_cabinet", "first_harvest", "place", "pantry_cabinet", "task", "Well Stocked", "Place a Pantry Cabinet for your food"),
    ("food_display_case", "pantry_cabinet", "place", "food_display_case", "goal", "On Display", "Place a Food Display Case and show off a dish"),
    ("well_fed", "first_harvest", "effect", 0, "task", "Variety Is the Spice", "Eat three different foods for the Well Fed bonus"),
    ("well_fed_2", "well_fed", "effect", 1, "task", "Seconds, Please", "Reach Well Fed II: five different foods in a row"),
    ("well_fed_3", "well_fed_2", "effect", 2, "goal", "Hearty Appetite", "Reach Well Fed III: seven different foods in a row"),
    ("well_fed_max", "well_fed_3", "effect", 3, "challenge", "Gourmand", "Reach Well Fed IV: eat many different foods, with a Feast among them"),
    # chat 6: collections and "make it" goals
    ("harvest_festival", "first_harvest", "all", PRODUCE, "challenge", "Harvest Festival",
     "Hold every new crop at once: tomato, rice, corn, onion, chili, lettuce, garlic and cucumber"),
    ("spice_collector", "curry_powder", "all", ["black_pepper", "chili_powder", "garlic_powder", "cinnamon_stick", "vanilla_extract", "curry_powder"],
     "goal", "Well-Stocked Spice Rack", "Hold all six spices at once"),
    ("daily_bread", "brick_oven", "own", ["baguette", "croissant", "pretzel", "flatbread", "cornbread"], "task", "Daily Bread",
     "Bake a loaf or a flatbread in the Brick Oven"),
    ("easy_as_pie", "brick_oven", "own", ["apple_pie", "berry_pie", "chicken_pot_pie"], "task", "Easy as Pie", "Bake a pie"),
    ("golden_crispy", "deep_fryer", "own", ["french_fries", "onion_rings", "fried_chicken", "spicy_fried_chicken", "fried_fish",
                                            "tempura_vegetables", "doughnut", "churro"], "task", "Golden and Crispy", "Fry something in the Deep Fryer"),
    ("slurp", "noodle_press", "own", ["pasta", "ramen_noodles", "rice_noodles"], "task", "Slurp!", "Press pasta or noodles"),
    ("sticky_fingers", "confectionery_kettle", "own", ["caramel", "toffee", "caramel_apple"], "task", "Sticky Fingers",
     "Cook caramel, toffee or a caramel apple"),
    ("jam_session", "confectionery_kettle", "own", ["berry_jam", "grape_jelly", "apple_jam"], "task", "Jam Session", "Boil down a jam or jelly"),
    ("candy_store", "chocolate_bar", "all", ["hard_candy", "lollipop", "toffee", "caramel_apple", "fudge", "chocolate_truffle", "marshmallow",
                                             "gummy_bears"], "challenge", "Candy Store", "Hold every sweet from the Confectionery Kettle at once"),
    ("sour_power", "pickling_crock", "own", ["pickles", "kimchi", "sauerkraut", "pickled_onions", "pickled_peppers", "pickled_carrots",
                                             "pickled_herring"], "task", "Sour Power", "Pickle something in the Pickling Crock"),
    ("charcuterie", "cheese_cave", "own", ["salami", "cured_ham"], "task", "Charcuterie", "Cure a salami or a ham"),
    ("wake_up", "coffee_roaster", "own", ["light_roast_beans", "dark_roast_beans"], "task", "Wake Up and Smell the Coffee", "Roast Coffee Beans"),
    ("matcha_made", "tea_press", "own", "matcha_powder", "task", "Matcha Made in Heaven", "Grind Matcha Powder"),
    ("pearl_diver", "tea_press", "own", ["tapioca_pearls", "berry_popping_pearls", "melon_popping_pearls", "honey_popping_pearls"], "task",
     "Pearl Diver", "Cook tapioca or popping pearls"),
    ("bubble_tea", "pearl_diver", "own", ["milk_tea", "sealed_milk_tea"], "task", "Bubble Trouble", "Make a Milk Tea at the Milk Tea Bar"),
    ("cup_sealer", "bubble_tea", "place", "cup_sealer", "task", "Lid On", "Place a Cup Sealer"),
    ("sealed_deal", "cup_sealer", "own", "sealed_milk_tea", "goal", "Sealed the Deal", "Seal a Milk Tea in the Cup Sealer"),
    ("tea_ceremony", "bubble_tea", "all", ["matcha_mousse", "matcha_macaron", "matcha_waffle", "matcha_crepe", "matcha_tiramisu",
                                           "matcha_mochi"], "challenge", "Tea Ceremony", "Hold every matcha dessert at once"),
    ("blended", "cuppa", "own", ["berry_smoothie_bottle", "green_smoothie_bottle"], "task", "Blended", "Blend a smoothie and bottle it"),
    ("mothers_ruin", "happy_hour", "own", "gin_bottle", "task", "Mother's Ruin", "Distil and bottle a gin"),
    ("master_mixologist", "happy_hour", "all", ["old_fashioned_bottle", "bloody_mary_bottle", "white_russian_bottle", "mug_of_irish_coffee",
                                                "berry_daiquiri_bottle", "apple_martini_bottle"], "challenge", "Master Mixologist",
     "Hold every cocktail of the Cocktail Shaker at once"),
    ("supercompressed_kitchen", "compressed_twin", "own", ["supercompressed_" + t for t in ("brick_oven", "deep_fryer", "noodle_press",
                                                          "confectionery_kettle", "ice_cream_churn", "tea_press", "coffee_roaster")],
     "goal", "Industrial Kitchen", "Craft a Supercompressed twin of a kitchen machine"),
    ("mass_production", "food_factory", "stack", ["baguette", "pizza_margherita", "meat_pizza", "veggie_pizza", "french_fries", "pasta",
                                                  "hard_candy", "chocolate_bar"], "challenge", "Mass Production",
     "Hold a full stack of a food the Food Factory turns out"),
    ("market_day", "dining_decor", "place", "market_stall", "task", "Market Day", "Place a Market Stall"),
    # Bakery chat 1, Cakes
    ("decorating_station", "brick_oven", "place", "decorating_station", "task", "Icing on the Cake", "Place a Decorating Station"),
    ("layer_cake", "decorating_station", "own", ["vanilla_sponge", "chocolate_sponge", "carrot_sponge", "red_velvet_sponge", "honey_sponge"],
     "task", "Layer Cake", "Bake sponge layers from a batter in the Brick Oven"),
    ("first_cake", "decorating_station", "own", BAKERY_CAKES, "task", "Let Them Eat Cake",
     "Decorate a cake in the Decorating Station"),
    ("cake_knife", "first_cake", "own", "cake_knife", "task", "A Cut Above", "Craft a Cake Knife and cut a slice from a placed cake"),
    ("bake_sale", "cake_knife", "all", BAKERY_CAKES, "challenge", "Bake Sale", "Hold every flavour of cake at once"),
    # Bakery chat 2, Pastry
    ("pastry_sheeter", "brick_oven", "place", "pastry_sheeter", "task", "Flaky Business", "Place a Pastry Sheeter"),
    ("laminated", "pastry_sheeter", "own", ["laminated_dough", "danish_dough"], "task", "Layers upon Layers",
     "Fold Dough and Butter into laminated or Danish dough"),
    ("patisserie", "laminated", "all", ["pain_au_chocolat", "palmier", "cinnamon_twist", "cheese_danish", "berry_danish", "apple_turnover",
                                        "ham_and_cheese_croissant"], "challenge", "Patisserie", "Hold every laminated pastry at once"),
    ("cookie_jar", "brick_oven", "all", ["chocolate_chip_cookie", "oatmeal_raisin_cookie", "sugar_cookie", "snickerdoodle", "shortbread",
                                         "gingerbread_cookie", "brownie", "blondie", "biscotti", "honey_flapjack"], "challenge",
     "Cookie Jar", "Hold every cookie and bar at once"),
    ("glazing_rack", "brick_oven", "place", "glazing_rack", "task", "Glazed and Amazed", "Place a Glazing Rack"),
    ("donut_shop", "glazing_rack", "all", ["glazed_doughnut", "chocolate_doughnut", "sprinkle_doughnut", "caramel_doughnut",
                                           "glazed_cinnamon_roll"], "challenge", "Donut Shop", "Hold every glazed doughnut and roll at once"),
    ("sourdough_crock", "brick_oven", "place", "sourdough_crock", "task", "Mother Dough", "Place a Sourdough Crock"),
    ("alive", "sourdough_crock", "own", "sourdough_starter", "task", "It's Alive!", "Ferment a Sourdough Starter from flour and water"),
    ("artisan_bakery", "alive", "all", ["sourdough_loaf", "rye_bread", "brioche", "bagel", "focaccia"], "challenge", "Artisan Bakery",
     "Hold every sourdough bread at once"),
    ("filled_pastry", "decorating_station", "own", ["eclair", "cream_puff", "cannoli", "fruit_tart", "chocolate_tart", "apple_strudel",
                                                    "baklava"], "task", "Filled to the Brim", "Fill a pastry or tart in the Decorating Station"),
    # Bakery chat 3, Showpieces
    ("wedding_cake", "first_cake", "own", "wedding_cake", "goal", "Here Comes the Cake", "Decorate a Wedding Cake and stack its tiers"),
    ("birthday_cake", "first_cake", "own", "birthday_cake", "task", "Make a Wish",
     "Decorate a Birthday Cake, stand a Number Candle on it, light it and cut the first slice"),
    ("number_candle", "birthday_cake", "own", NUMBER_CANDLES, "task", "Another Year Older", "Cut a Candle into a Number Candle in a Stonecutter"),
    ("every_age", "number_candle", "all", NUMBER_CANDLES, "challenge", "Every Age", "Hold all ten Number Candles at once"),
    ("sugar_rush", "first_cake", "rush", 0, "task", "Sugar Rush", "Eat a dessert and feel the rush"),
    ("cake_stand", "first_cake", "place", "cake_stand", "task", "Centrepiece", "Place a Cake Stand"),
    ("cake_dome", "cake_stand", "own", "cake_dome", "task", "Under Glass", "Craft a Cake Dome and cover a cake with it"),
    ("cupcake_tower", "first_cake", "place", "cupcake_tower", "task", "Tower of Treats", "Place a Cupcake Tower and fill it with cupcakes"),
    # Bakery chat 4, Chocolatier
    ("cooling_rack", "brick_oven", "place", "cooling_rack", "task", "Cool Down", "Place a Cooling Rack"),
    ("iced_treats", "cooling_rack", "own", ["iced_sugar_cookie", "iced_gingerbread_cookie", "chocolate_biscotti", "fudge_brownie",
                                            "caramel_shortbread", "petit_four", "ganache_bonbon"], "task", "Just Set",
     "Set a glaze or chocolate coat on the Cooling Rack"),
    ("chocolate_fountain", "decorating_station", "place", "chocolate_fountain", "task", "Fondue Night", "Place a Chocolate Fountain"),
    ("dipped_treats", "chocolate_fountain", "all", [d[0] for d in CHOC_DISHES if d[5] == "dipped"], "challenge", "Dip Everything",
     "Hold every treat of the Chocolate Fountain at once"),
    ("gingerbread_house", "first_cake", "own", "gingerbread_house", "goal", "Hansel and Gretel",
     "Decorate a Gingerbread House in the Decorating Station"),
    ("pinata", "first_cake", "place", "pinata", "task", "Party Time", "Place a Pinata and hit it with a Stick"),
    ("baker_decor", "dining_decor", "own", BAKER_DECOR, "task", "Baker's Corner", "Craft a piece of the baker decor"),
    # Bakery chat 5, Tiers and extras
    ("compressed_bakery", "decorating_station", "place", BAKERY_TWINS, "task", "Double Batch",
     "Place a Compressed twin of a Bakery machine"),
    ("holiday_baking", "brick_oven", "own", SEASONAL, "task", "Deck the Halls", "Bake a seasonal treat: a pie, bun, fruitcake, stollen, panettone, Yule Log or Gingerbread Man"),
    ("holiday_spread", "holiday_baking", "all", SEASONAL, "challenge", "Holiday Spread", "Hold every seasonal bake at once"),
]


def jid(i):
    return i if ":" in i else "%s:%s" % (MOD, i)


def criteria(kind, items):
    if kind == "effect":
        return {"well_fed": {"trigger": "minecraft:effects_changed", "conditions": {"effects": {
            jid("well_fed"): {"amplifier": {"min": items}}}}}}
    if kind == "rush":
        return {"sugar_rush": {"trigger": "minecraft:effects_changed", "conditions": {"effects": {jid("sugar_rush"): {}}}}}
    items = items if isinstance(items, list) else [items]
    if kind == "stack":
        return {item: {"trigger": "minecraft:inventory_changed", "conditions": {"items": [{"items": jid(item), "count": {"min": 64}}]}}
                for item in items}
    out = {}
    for item in items:
        if kind == "place":
            out[item] = {"trigger": "minecraft:placed_block", "conditions": {"location": [
                {"condition": "minecraft:block_state_property", "block": jid(item)}]}}
        else:
            out[item] = {"trigger": "minecraft:inventory_changed", "conditions": {"items": [{"items": jid(item)}]}}
    return out


def main():
    OUT.mkdir(parents=True, exist_ok=True)
    lang = {}
    for adv_id, parent, kind, items, frame, title, desc in TREE:
        crit = criteria(kind, items)
        icon = {"effect": "tomato", "rush": "sprinkles"}.get(kind) or (items if isinstance(items, list) else [items])[0]
        icon = ICON_OF_BLOCK.get(icon, icon)  # a planted block has no item: show its cuttings
        data = {
            "display": {
                "icon": {"id": jid(icon)},
                "title": {"translate": "advancements.%s.culinary.%s.title" % (MOD, adv_id)},
                "description": {"translate": "advancements.%s.culinary.%s.description" % (MOD, adv_id)},
                "frame": frame, "show_toast": True, "announce_to_chat": True, "hidden": False,
            },
            "criteria": crit,
            "requirements": [[k] for k in crit] if kind == "all" else [list(crit)],
        }
        if parent:
            data["parent"] = "%s:culinary/%s" % (MOD, parent)
        else:
            data["display"]["background"] = "minecraft:textures/block/hay_block_side.png"
        (OUT / ("%s.json" % adv_id)).write_text(json.dumps(data, indent=2) + "\n")
        lang["advancements.%s.culinary.%s.title" % (MOD, adv_id)] = title
        lang["advancements.%s.culinary.%s.description" % (MOD, adv_id)] = desc
    write_lang(lang)


if __name__ == "__main__":
    main()

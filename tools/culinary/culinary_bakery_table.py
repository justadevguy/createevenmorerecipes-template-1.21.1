"""Bakery & Cakes table (Bakery chat 1, Cakes; standard library only): the single source of `culinary/bakery/BakeryFluids.java`
(generated), the bakery foods / ingredients in `culinary_table.ALL_*` and the generator `gen_culinary_bakery.py`.
The Java mirrors are `culinary/bakery/BakeryFoods.java` (slices, batters, sponges, toppings), `BakeryCakes.java` (cake blocks) and the
last row of `culinary/kitchen/Station.java`; `tools/check_food.py` compares them. Later Bakery chats append their own tables here.
"""

# ---- Frosting fluids (made in a Create Mixer, used by the Decorating Station) ----------------------------------------
# id, title, tint RRGGBB, kind (WATERY | OILY), flags (V = viscous), made by, used by
FROSTINGS = [
    ("buttercream", "Buttercream", "F6E8B0", "OILY", "V2", "Mixer (Butter, 2 Sugar and Cream)", "Decorating Station (Vanilla Cake)"),
    ("chocolate_ganache", "Chocolate Ganache", "4A2A18", "OILY", "V2", "Heated Mixer (2 Chocolate Bars and Cream)",
     "Decorating Station (Chocolate Cake)"),
    ("cream_cheese_frosting", "Cream Cheese Frosting", "F8F0E0", "OILY", "V2", "Mixer (Cheese, Sugar and Cream)",
     "Decorating Station (Carrot Cake, Red Velvet Cake, Cheesecake)"),
    ("whipped_cream", "Whipped Cream", "FFFFF4", "OILY", "V1", "Mixer (Cream and Sugar)",
     "Decorating Station (Strawberry Cake, Black Forest Cake)"),
    ("fondant", "Fondant", "F8F4F0", "OILY", "V3", "Mixer (3 Sugar and Water)", "Decorating Station (Fondant Flower)"),
    ("sugar_glaze", "Sugar Glaze", "F4F0E8", "WATERY", "V1", "Mixer (2 Sugar and Water)", "Decorating Station (Honey Cake)"),
    ("caramel_sauce", "Caramel Sauce", "C07A28", "OILY", "V2", "Heated Mixer (2 Caramel and Cream)",
     "Decorating Station (Honeycomb Crunch)"),
]

# Rows in the shape tools/fluids/gen_fluid_textures.py wants: (id, kind, tint, flags, temp, light, title, made, used)
FLUIDS = [(f[0], f[3], f[2], f[4], 0, -1, f[1], f[5], f[6]) for f in FROSTINGS]

# ---- Ingredients (not edible): id, shape, (base, accent), tooltip ---------------------------------------------------
# Batters (Create Mixer), sponge layers (Brick Oven), toppings (Confectionery Kettle, Mechanical Saw, Decorating Station).
BAKERY_INGREDIENTS = [
    ("vanilla_batter", "batter", ((248, 232, 178), (226, 200, 130)), "Mix _Flour, Sugar, an Egg, Butter and Vanilla Extract_ in a Mixer."),
    ("chocolate_batter", "batter", ((112, 68, 44), (76, 44, 28)), "Mix _Flour, Sugar, an Egg, Butter and a Chocolate Bar_ in a Mixer."),
    ("carrot_batter", "batter", ((232, 168, 84), (200, 120, 48)), "Mix _Flour, Sugar, an Egg, Butter and 2 Carrots_ in a Mixer."),
    ("red_velvet_batter", "batter", ((176, 44, 52), (126, 28, 36)), "Mix _Flour, Sugar, an Egg, Butter, a Beetroot and Cocoa Beans_ in a Mixer."),
    ("honey_batter", "batter", ((236, 190, 80), (204, 148, 40)), "Mix _Flour, Sugar, an Egg, Butter and Honey_ in a Mixer."),
    ("vanilla_sponge", "sponge", ((244, 214, 140), (222, 184, 104)), "Bake _Vanilla Batter_ in a Brick Oven: 2 layers."),
    ("chocolate_sponge", "sponge", ((100, 60, 38), (70, 40, 24)), "Bake _Chocolate Batter_ in a Brick Oven: 2 layers."),
    ("carrot_sponge", "sponge", ((222, 150, 70), (188, 108, 40)), "Bake _Carrot Batter_ in a Brick Oven: 2 layers."),
    ("red_velvet_sponge", "sponge", ((168, 40, 48), (122, 26, 34)), "Bake _Red Velvet Batter_ in a Brick Oven: 2 layers."),
    ("honey_sponge", "sponge", ((232, 178, 66), (198, 136, 34)), "Bake _Honey Batter_ in a Brick Oven: 2 layers."),
    ("sprinkles", "sprinkles", ((250, 120, 170), (120, 190, 250)), "Cook _Sugar and a Pink Dye_ in a Confectionery Kettle."),
    ("candied_berry", "berry", ((206, 40, 56), (250, 130, 140)), "Cook _Sweet Berries and Honey_ in a Confectionery Kettle."),
    ("fondant_flower", "flower", ((250, 238, 244), (244, 150, 180)), "Shape _a Poppy and Sugar_ with Fondant in a Decorating Station."),
    ("chocolate_shavings", "shavings", ((110, 66, 40), (160, 106, 70)), "Cut a _Chocolate Bar_ with a Mechanical Saw."),
    ("cinnamon_sugar", "sugar", ((222, 176, 120), (170, 106, 54)), "Cook _a Cinnamon Stick and Sugar_ in a Confectionery Kettle."),
    ("honeycomb_crunch", "crunch", ((232, 166, 42), (178, 108, 24)), "Coat _Honeycomb and Sugar_ with Caramel Sauce in a Decorating Station."),
]

# ---- Cakes ---------------------------------------------------------------------------------------------------------
# id, title, slice item id, (sponge, frosting, topping) colours of the art, topping kind, nutrition and saturation of one slice
# (the same food when you eat a bite of the placed cake), slice_new (False: the slice item already exists)
CAKES = [
    ("vanilla_cake", "Vanilla Cake", "vanilla_cake_slice", ((244, 214, 140), (250, 236, 184), (250, 120, 170)), "sprinkles", 4, 0.4, True),
    ("chocolate_cake", "Chocolate Cake", "chocolate_cake_slice", ((100, 60, 38), (78, 44, 28), (150, 100, 66)), "shavings", 4, 0.4, True),
    ("carrot_cake", "Carrot Cake", "carrot_cake_slice", ((222, 150, 70), (248, 240, 224), (214, 140, 56)), "stripes", 7, 0.6, False),
    ("red_velvet_cake", "Red Velvet Cake", "red_velvet_cake_slice", ((168, 40, 48), (248, 240, 224), (244, 150, 180)), "flower", 4, 0.4, True),
    ("honey_cake", "Honey Cake", "honey_cake_slice", ((232, 178, 66), (244, 236, 214), (232, 166, 42)), "crunch", 4, 0.4, True),
    ("cheesecake", "Cheesecake", "cheesecake_slice", ((226, 192, 128), (252, 246, 230), (206, 40, 56)), "berry", 4, 0.4, True),
    ("strawberry_cake", "Strawberry Cake", "strawberry_cake_slice", ((244, 214, 140), (252, 250, 240), (206, 40, 56)), "berry", 4, 0.4, True),
    ("black_forest_cake", "Black Forest Cake", "black_forest_cake_slice", ((100, 60, 38), (252, 250, 240), (206, 40, 56)), "berry_shavings",
     5, 0.5, True),
]

# New slice foods in the shape of `culinary_table.DISHES`: id, nutrition, saturation, shape, colours, group
BAKERY_DISHES = [(c[2], c[5], c[6], "slice", c[3], "slice") for c in CAKES if c[7]]

# The Cake Knife and the cake blocks have no table rows of their own: the knife is `cake_knife`, the blocks are the CAKES ids.
CAKE_KNIFE = "cake_knife"

# ---- Decorating Station --------------------------------------------------------------------------------------------
# id, name, heated, stress per RPM, input slots, output slots, input tank (mB), map colour (mirrors the last row of Station.java)
BAKERY_STATIONS = [
    ("decorating_station", "Decorating Station", False, 2, 4, 1, 2000, "pink"),
]
BAKERY_STATION_RECIPE_TYPES = {"decorating_station": "cake_decorating"}

# Rank in the recipe graph checked by `check_food.py` (food-loop): nothing may turn a higher rank into a lower one. A Chocolate Bar
# is a rank-3 food, so batters and toppings made from it sit at 4, sponge layers at 5, cakes at 6, slices at 7 (the Brick Oven's
# carrot_cake_slice too, because the Carrot Cake is cut into it).
BAKERY_RANKS = {"carrot_cake_slice": 7}
for _i in BAKERY_INGREDIENTS:
    BAKERY_RANKS[_i[0]] = 5 if _i[1] == "sponge" else 4
for _c in CAKES:
    BAKERY_RANKS[_c[0]] = 6
    BAKERY_RANKS[_c[2]] = 7


# ---- Bakery chat 2: Pastry -------------------------------------------------------------------------------------------
# Three Frontier machines (Andesite Mechanism), no heat: the Pastry Sheeter (`laminating`), the Glazing Rack (`glazing`, a glaze
# in its tank) and the Sourdough Crock (`sourdough`, water or Plant Oil in its tank). Baking happens in the existing Brick Oven,
# frying in the Deep Fryer, filling in the Decorating Station. Mirrors: `culinary/bakery/BakeryPastryFoods.java` (generated by
# `gen_culinary_pastry.py`) and the last three rows of `culinary/kitchen/Station.java`.

# Ingredients (not edible): id, shape, (base, accent), tooltip. Rank 4 (a Chocolate Bar is a rank-3 food: bakes of it are rank 5).
PASTRY_INGREDIENTS = [
    ("laminated_dough", "layers", ((246, 224, 160), (232, 196, 96)), "Fold _Dough and Butter_ in a Pastry Sheeter: 2 sheets."),
    ("danish_dough", "layers", ((250, 230, 176), (238, 200, 120)), "Fold _Sweet Dough and Butter_ in a Pastry Sheeter: 2 sheets."),
    ("cookie_dough", "lump", ((236, 202, 144), (190, 140, 84)), "Mix _Flour, Sugar, Butter and an Egg_ in a Mixer: 2 balls."),
    ("sourdough_starter", "jar", ((226, 206, 160), (170, 140, 90)), "Ferment _2 Wheat Flour and Water_ in a Sourdough Crock."),
    ("sourdough_dough", "lump", ((232, 206, 160), (186, 150, 100)), "Ferment _a Starter, Flour and Water_ in a Sourdough Crock: 2 doughs."),
    ("rye_dough", "lump", ((190, 150, 104), (136, 98, 60)), "Ferment _a Starter, Flour, Wheat and Water_ in a Sourdough Crock: 2 doughs."),
    ("brioche_dough", "lump", ((250, 220, 130), (226, 180, 80)), "Work _Rich Dough, Butter and Sugar_ in a Sourdough Crock: 2 doughs."),
    ("bagel_dough", "lump", ((236, 208, 164), (196, 156, 110)), "Proof _Sourdough Dough and Sugar_ with Water in a Sourdough Crock."),
    ("focaccia_dough", "flat", ((240, 216, 150), (200, 168, 90)), "Proof _Sourdough Dough and Salt_ with Plant Oil in a Sourdough Crock."),
    ("choux_shell", "shell", ((238, 196, 120), (190, 140, 70)), "Bake _Rich Dough and an Egg_ in a Brick Oven: 4 shells."),
    ("cannoli_shell", "tube", ((226, 170, 84), (170, 110, 44)), "Fry _2 Dumpling Wrappers and Sugar_ in a Deep Fryer: 2 shells."),
]

# Foods: id, nutrition, saturation, shape, (base, accent, topping) colours, group. Group: pastry (laminated, Brick Oven), cookie (Brick
# Oven), glazed (Glazing Rack), sourdough (Brick Oven), filled (Decorating Station). All rank 5.
PASTRY_DISHES = [
    ("pain_au_chocolat", 5, 0.5, "pain", ((226, 164, 78), (96, 56, 34), (246, 206, 130)), "pastry"),
    ("palmier", 4, 0.4, "palmier", ((228, 170, 84), (170, 110, 48), (250, 236, 200)), "pastry"),
    ("cinnamon_twist", 5, 0.5, "twist", ((226, 164, 78), (158, 92, 44), (246, 232, 206)), "pastry"),
    ("cheese_danish", 5, 0.5, "danish", ((232, 180, 96), (250, 224, 110), (252, 244, 214)), "pastry"),
    ("berry_danish", 5, 0.5, "danish", ((232, 180, 96), (170, 40, 90), (212, 84, 130)), "pastry"),
    ("apple_turnover", 5, 0.5, "turnover", ((226, 166, 80), (196, 70, 50), (250, 226, 170)), "pastry"),
    ("ham_and_cheese_croissant", 7, 0.7, "crescent", ((226, 164, 78), (246, 206, 130), (214, 120, 112)), "pastry"),
    ("chocolate_chip_cookie", 2, 0.2, "cookie", ((226, 178, 104), (84, 48, 30), (246, 214, 150)), "cookie"),
    ("oatmeal_raisin_cookie", 2, 0.2, "cookie", ((214, 168, 100), (96, 40, 90), (240, 208, 150)), "cookie"),
    ("sugar_cookie", 2, 0.2, "cookie", ((240, 214, 156), (250, 244, 232), (252, 250, 240)), "cookie"),
    ("snickerdoodle", 2, 0.2, "cookie", ((220, 170, 100), (160, 96, 48), (240, 200, 140)), "cookie"),
    ("shortbread", 2, 0.3, "bar", ((240, 208, 140), (214, 176, 108), (250, 230, 176)), "cookie"),
    ("gingerbread_cookie", 3, 0.3, "cookie", ((176, 108, 56), (250, 244, 232), (200, 140, 84)), "cookie"),
    ("brownie", 4, 0.4, "bar", ((98, 58, 36), (70, 40, 24), (136, 90, 58)), "cookie"),
    ("blondie", 4, 0.4, "bar", ((226, 180, 104), (190, 140, 76), (244, 214, 150)), "cookie"),
    ("biscotti", 2, 0.3, "biscotti", ((226, 186, 116), (170, 120, 64), (96, 60, 36)), "cookie"),
    ("honey_flapjack", 3, 0.3, "bar", ((222, 168, 70), (186, 126, 36), (244, 206, 110)), "cookie"),
    ("glazed_doughnut", 6, 0.5, "ring", ((226, 166, 90), (250, 244, 232), (252, 248, 240)), "glazed"),
    ("chocolate_doughnut", 7, 0.6, "ring", ((226, 166, 90), (96, 56, 34), (86, 48, 30)), "glazed"),
    ("sprinkle_doughnut", 7, 0.6, "ring", ((226, 166, 90), (250, 120, 170), (252, 248, 240)), "glazed"),
    ("caramel_doughnut", 7, 0.6, "ring", ((226, 166, 90), (230, 170, 70), (200, 124, 40)), "glazed"),
    ("glazed_cinnamon_roll", 8, 0.7, "swirl", ((210, 150, 84), (150, 84, 40), (252, 248, 240)), "glazed"),
    ("sourdough_loaf", 6, 0.6, "boule", ((206, 150, 84), (150, 96, 44), (246, 226, 184)), "sourdough"),
    ("rye_bread", 6, 0.6, "loaf", ((150, 104, 64), (110, 72, 40), (200, 156, 104)), "sourdough"),
    ("brioche", 6, 0.6, "boule", ((236, 180, 80), (190, 128, 40), (250, 220, 140)), "sourdough"),
    ("bagel", 5, 0.5, "ring", ((206, 150, 84), (150, 100, 48), (230, 190, 130)), "sourdough"),
    ("focaccia", 6, 0.6, "flat", ((232, 192, 108), (86, 150, 60), (250, 244, 226)), "sourdough"),
    ("eclair", 6, 0.5, "eclair", ((232, 184, 104), (84, 48, 30), (252, 244, 226)), "filled"),
    ("cream_puff", 5, 0.5, "puff", ((232, 184, 104), (252, 250, 240), (250, 244, 232)), "filled"),
    ("cannoli", 5, 0.5, "cannoli", ((214, 150, 70), (250, 244, 226), (96, 56, 34)), "filled"),
    ("fruit_tart", 6, 0.5, "pie", ((226, 180, 100), (170, 120, 60), (206, 40, 56)), "filled"),
    ("chocolate_tart", 6, 0.5, "pie", ((226, 180, 100), (170, 120, 60), (84, 48, 30)), "filled"),
    ("apple_strudel", 7, 0.6, "stick", ((226, 170, 90), (250, 240, 220), (214, 86, 60)), "filled"),
    ("baklava", 7, 0.6, "baklava", ((232, 180, 70), (246, 210, 110), (176, 110, 30)), "filled"),
    # Bakery chat 5, seasonal bakes (Brick Oven; the Yule Log and the Gingerbread Man are decorated in the Decorating Station)
    ("spiced_pumpkin_pie", 8, 0.7, "pie", ((226, 172, 92), (150, 98, 44), (214, 130, 40)), "seasonal"),
    ("hot_cross_bun", 5, 0.5, "boule", ((214, 156, 88), (250, 244, 232), (246, 228, 190)), "seasonal"),
    ("fruitcake", 7, 0.6, "loaf", ((120, 70, 40), (206, 60, 56), (230, 190, 90)), "seasonal"),
    ("stollen", 6, 0.6, "loaf", ((226, 178, 100), (252, 250, 244), (160, 70, 90)), "seasonal"),
    ("panettone", 7, 0.6, "boule", ((236, 190, 100), (246, 214, 140), (150, 90, 160)), "seasonal"),
    ("mince_pie", 5, 0.5, "pie", ((226, 176, 100), (170, 120, 60), (110, 56, 48)), "seasonal"),
    ("yule_log", 7, 0.6, "log", ((96, 56, 34), (252, 244, 226), (60, 150, 70)), "seasonal"),
    ("gingerbread_man", 4, 0.4, "man", ((176, 108, 56), (252, 250, 244), (206, 40, 56)), "seasonal"),
]

# id, name, heated, stress per RPM, input slots, output slots, input tank (mB), map colour
PASTRY_STATIONS = [
    ("pastry_sheeter", "Pastry Sheeter", False, 2, 3, 2, 0, "yellow"),
    ("glazing_rack", "Glazing Rack", False, 1, 2, 3, 2000, "light_blue"),
    ("sourdough_crock", "Sourdough Crock", False, 1, 3, 3, 2000, "terracotta_yellow"),
]
BAKERY_STATION_RECIPE_TYPES.update({"pastry_sheeter": "laminating", "glazing_rack": "glazing", "sourdough_crock": "sourdough"})

for _i in PASTRY_INGREDIENTS:
    BAKERY_RANKS[_i[0]] = 4
for _d in PASTRY_DISHES:
    BAKERY_RANKS[_d[0]] = 5


# ---- Bakery chat 3: Showpieces ---------------------------------------------------------------------------------------
# No new machine. The Wedding Cake (up to 3 tiers), the Birthday Cake (lightable candles) and the Cake Stand / Cake Dome / Cupcake
# Tower are hand-written blocks (`BakeryShowpieces.java`); the foods are generated into `BakeryShowpieceFoods.java` by
# `gen_culinary_showpieces.py`. Sugar Rush (`SugarRush.java`) is given by every item of the tag `culinary_desserts`.

# The two showpiece cakes: id, title, slice id, (sponge, frosting, topping) colours, topping kind, slice nutrition and saturation.
# The Wedding Cake slice is a Feast-sized 8 hunger (a normal cake slice is 4).
SHOWPIECE_CAKES = [
    ("wedding_cake", "Wedding Cake", "wedding_cake_slice", ((250, 240, 222), (252, 250, 246), (244, 150, 180)), "flower", 8, 0.8),
    ("birthday_cake", "Birthday Cake", "birthday_cake_slice", ((244, 214, 140), (246, 150, 186), (250, 220, 90)), "sprinkles", 5, 0.5),
]

# Number Candles: digit 0-9, (candle colour, digit colour). A Candle cut in a Stonecutter.
NUMBER_CANDLE_COLOURS = [
    ((240, 120, 160), (120, 36, 70)), ((120, 190, 250), (34, 72, 130)), ((250, 214, 90), (130, 92, 20)), ((130, 220, 150), (30, 90, 50)),
    ((250, 160, 90), (130, 66, 20)), ((190, 140, 250), (80, 40, 130)), ((250, 120, 120), (130, 30, 30)), ((120, 226, 220), (24, 96, 92)),
    ((236, 236, 120), (110, 110, 20)), ((250, 250, 250), (90, 90, 110)),
]
SHOWPIECE_INGREDIENTS = [("number_candle_%d" % d, "number_candle", NUMBER_CANDLE_COLOURS[d],
                          "Cut _a Candle_ in a Stonecutter. Stand it on a Birthday Cake and light it.") for d in range(10)]

# Frosted cupcakes (Decorating Station: 3 plain Vanilla Cupcakes + a topping + 250 mB of frosting -> 3): id, frosting, topping
FROSTED_CUPCAKES = [
    ("buttercream_cupcake", "buttercream", "sprinkles"),
    ("ganache_cupcake", "chocolate_ganache", "chocolate_shavings"),
    ("cream_cheese_cupcake", "cream_cheese_frosting", "cinnamon_sugar"),
    ("strawberry_cupcake", "whipped_cream", "candied_berry"),
]

# Foods in the shape of `culinary_table.DISHES`: id, nutrition, saturation, shape, colours, group
SHOWPIECE_DISHES = [(c[2], c[5], c[6], "slice", c[3], "slice") for c in SHOWPIECE_CAKES] + [
    ("buttercream_cupcake", 6, 0.6, "muffin", ((240, 222, 170), (190, 150, 100), (250, 236, 184)), "cupcake"),
    ("ganache_cupcake", 6, 0.6, "muffin", ((240, 222, 170), (190, 150, 100), (96, 56, 34)), "cupcake"),
    ("cream_cheese_cupcake", 6, 0.6, "muffin", ((240, 222, 170), (190, 150, 100), (248, 240, 224)), "cupcake"),
    ("strawberry_cupcake", 6, 0.6, "muffin", ((240, 222, 170), (190, 150, 100), (252, 150, 170)), "cupcake"),
]

# Ranks: candle 4 (topping), frosted cupcake 5 (a plain cupcake is rank 3), cakes 6, slices 7.
for _i in SHOWPIECE_INGREDIENTS:
    BAKERY_RANKS[_i[0]] = 4
for _c in SHOWPIECE_CAKES:
    BAKERY_RANKS[_c[0]] = 6
    BAKERY_RANKS[_c[2]] = 7
for _c in FROSTED_CUPCAKES:
    BAKERY_RANKS[_c[0]] = 5

# Every dessert that gives Sugar Rush besides the tables above: the existing Brick Oven / fryer sweets and the plain cupcake.
OLD_DESSERTS = ["carrot_cake_slice", "vanilla_cupcake", "berry_muffin", "chocolate_muffin", "doughnut", "cinnamon_roll", "churro"]


# ---- Bakery chat 4: Chocolatier, decor, seasonal ------------------------------------------------------------------------
# Two machines on the kitchen's `Station` table, no heat, both take a frosting fluid in a 2000 mB tank and up to 4 item entries (a
# repeat is a count) and make one stack: the Cooling Rack (`bakery_cooling`, Frontier: Andesite Mechanism) sets glazes and chocolate on
# cookies, bars and sponge; the Chocolate Fountain (`chocolate_dipping`, Brass: Create's Precision Mechanism) dips fruit, pretzels and
# marshmallows. The Gingerbread House (Decorating Station, a block you eat piece by piece) and the Pinata (a block you hit with a
# stick) are hand-written (`BakeryChocolatier.java`, `GingerbreadHouseBlock`, `PinataBlock`); the foods are generated into
# `BakeryChocolatierFoods.java` by `gen_culinary_chocolatier.py`. The four baker decor blocks live in `gen_culinary_decor.py` (`PIECES`).

# id, name, heated, stress per RPM, input slots, output slots, input tank (mB), map colour
CHOC_STATIONS = [
    ("cooling_rack", "Cooling Rack", False, 1, 4, 3, 2000, "white"),
    ("chocolate_fountain", "Chocolate Fountain", False, 2, 4, 3, 2000, "brown"),
]
BAKERY_STATION_RECIPE_TYPES.update({"cooling_rack": "bakery_cooling", "chocolate_fountain": "chocolate_dipping"})

# Foods: id, nutrition, saturation, shape, (base, accent, top) colours, group (cooling = Cooling Rack, dipped = Chocolate Fountain,
# slice = one piece of the Gingerbread House). Cooling rank 6 (made from rank-5 cookies and sponge), dipped rank 5, piece rank 7.
CHOC_DISHES = [
    ("iced_sugar_cookie", 4, 0.4, "iced", ((240, 214, 156), (250, 120, 170), (252, 250, 244)), "cooling"),
    ("iced_gingerbread_cookie", 5, 0.5, "iced", ((176, 108, 56), (250, 244, 232), (252, 252, 248)), "cooling"),
    ("chocolate_biscotti", 4, 0.4, "dipbar", ((226, 186, 116), (170, 120, 64), (84, 48, 30)), "cooling"),
    ("fudge_brownie", 6, 0.6, "fudge", ((98, 58, 36), (70, 40, 24), (60, 34, 22)), "cooling"),
    ("caramel_shortbread", 4, 0.4, "carbar", ((240, 208, 140), (214, 176, 108), (200, 124, 40)), "cooling"),
    ("petit_four", 3, 0.3, "petit", ((244, 214, 140), (250, 190, 210), (252, 250, 244)), "cooling"),
    ("ganache_bonbon", 3, 0.4, "bonbon", ((74, 42, 24), (110, 66, 40), (230, 188, 80)), "cooling"),
    ("chocolate_strawberry", 4, 0.4, "dipberry", ((206, 40, 56), (84, 48, 30), (250, 130, 140)), "dipped"),
    ("chocolate_pretzel", 5, 0.5, "dippretzel", ((200, 140, 70), (84, 48, 30), (250, 244, 232)), "dipped"),
    ("caramel_pretzel", 5, 0.5, "dippretzel", ((200, 140, 70), (200, 124, 40), (250, 244, 232)), "dipped"),
    ("chocolate_marshmallow", 4, 0.3, "dipmarsh", ((252, 248, 240), (84, 48, 30), (232, 226, 216)), "dipped"),
    ("chocolate_apple_slice", 4, 0.4, "dipapple", ((240, 232, 190), (84, 48, 30), (200, 50, 50)), "dipped"),
    ("gingerbread_house_piece", 3, 0.3, "ginger_piece", ((176, 108, 56), (252, 250, 244), (206, 40, 56)), "slice"),
]

# Gingerbread House: Decorating Station, 2 Gingerbread Cookies + Candied Berry + Sprinkles + 250 mB Sugar Glaze. Pinata: crafted.
GINGERBREAD_HOUSE = "gingerbread_house"
GINGERBREAD_HOUSE_COLOURS = ((176, 108, 56), (252, 250, 244), (206, 40, 56))
PINATA = "pinata"

# The four baker decor blocks (generated by `gen_culinary_decor.py`, listed here for the checks and the advancement)
BAKER_DECOR = ["bread_basket", "bakers_rack", "flour_sack", "pastry_shelf"]

for _d in CHOC_DISHES:
    BAKERY_RANKS[_d[0]] = {"cooling": 6, "dipped": 5, "slice": 7}[_d[5]]
BAKERY_RANKS[GINGERBREAD_HOUSE] = 6

# Chocolatier desserts (Sugar Rush): every food of the table above
CHOC_DESSERTS = [d[0] for d in CHOC_DISHES]

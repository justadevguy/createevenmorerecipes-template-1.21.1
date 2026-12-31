"""World desserts (culinary/worldsweets, Dessert Expansion chat 7). Mirrors three rows of kitchen/Station.java. The dishes are lines of
foods_table.py; Kulfi is a gelato (Gelato Freezer), written by gen_culinary_worldsweets.py."""

WORLD_SWEETS_STATIONS = [("waffle_iron", "Waffle Iron", True, 2, 3, 3, 0, "gray"),
                         ("crepe_griddle", "Crepe Griddle", True, 2, 3, 3, 2000, "black"),
                         ("mochi_mortar", "Mochi Mortar", False, 3, 3, 3, 2000, "wood")]
WORLD_SWEETS_RECIPE_TYPES = {"waffle_iron": "waffle_ironing", "crepe_griddle": "crepe_griddling", "mochi_mortar": "mochi_pounding"}
WORLD_SWEETS_DISHES = [("kulfi", 7, 0.5, "gelato", ((236, 214, 150), (232, 236, 240)))]
WORLD_SWEETS_DESSERTS = ["kulfi", "waffle", "chocolate_waffle", "cinnamon_waffle", "berry_waffle", "crepe", "chocolate_crepe", "berry_crepe",
                         "banana_crepe", "dorayaki", "mochi", "dango", "mitarashi_dango", "hanami_dango", "matcha_mochi", "daifuku",
                         "berry_daifuku", "ice_cream_mochi", "banana_fritter", "funnel_cake", "fried_ice_cream", "chocolate_churro",
                         "caramel_churro"]
# check_food food-loop ranks: above whatever each is made from
WORLD_SWEETS_RANKS = dict({i: 7 for i in WORLD_SWEETS_DESSERTS}, waffle=4, crepe=4, mochi=4, dango=4)

"""Custards and meringue (culinary/custard, Dessert Expansion chat 6). Mirrors Custard.java and one row of kitchen/Station.java.
The other dishes of the chat are lines of foods_table.py."""

# id, nutrition, saturation, shape, colours: the hand-registered foods
_SHAPES = [("flan", 6, 0.5, "mould", (232, 176, 74), (150, 84, 30)), ("chocolate_pudding", 6, 0.5, "mould", (112, 68, 44), (70, 40, 26)),
           ("panna_cotta", 7, 0.5, "mould", (246, 240, 222), (200, 40, 70)), ("creme_brulee", 8, 0.6, "ramekin", (232, 160, 50), (150, 80, 30))]
CUSTARD_DISHES = [(i, n, s, shape, (c, t)) for i, n, s, shape, c, t in _SHAPES]
CUSTARD_BLOCKS = ["flan", "chocolate_pudding", "panna_cotta"]

CUSTARD_STATIONS = [("custard_pot", "Custard Pot", True, 2, 3, 3, 2000, "yellow")]
CUSTARD_RECIPE_TYPES = {"custard_pot": "custard_cooking"}
# The plain foods of foods_table.py that are desserts
_TABLE = ["custard", "untorched_creme_brulee", "chocolate_mousse", "tiramisu", "trifle", "ladyfinger", "meringue", "vanilla_macaron",
          "berry_macaron", "chocolate_macaron", "chocolate_souffle"]
CUSTARD_DESSERTS = [d[0] for d in CUSTARD_DISHES] + _TABLE
# made from another food of this chat
CUSTARD_RANKS = {"creme_brulee": 7, "tiramisu": 7, "trifle": 7}

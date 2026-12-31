"""The candy works (culinary/candy, Dessert Expansion chat 5). Mirrors CandyFoods.java and four rows of kitchen/Station.java."""

# id, nutrition, saturation, shape of the texture, colours
_SHAPES = [
    ("pink_cotton_candy", 3, 0.2, "floss", (246, 150, 196)), ("blue_cotton_candy", 3, 0.2, "floss", (140, 196, 246)),
    ("golden_cotton_candy", 4, 0.3, "floss", (246, 204, 96)), ("vanilla_taffy", 4, 0.3, "wrapped", (240, 224, 170)),
    ("berry_taffy", 4, 0.3, "wrapped", (214, 80, 130)), ("chocolate_taffy", 5, 0.3, "wrapped", (122, 76, 48)),
    ("candy_cane", 3, 0.2, "cane", (206, 36, 52)), ("clear_rock_candy", 3, 0.2, "crystal", (214, 236, 248)),
    ("berry_rock_candy", 4, 0.3, "crystal", (222, 88, 140)), ("amber_rock_candy", 4, 0.3, "crystal", (230, 160, 50)),
    ("jawbreaker", 4, 0.4, "ball", (110, 90, 220)), ("gummy_worms", 3, 0.3, "worm", (120, 200, 70)),
    ("apple_jelly", 4, 0.4, "jelly", (206, 214, 80)), ("grape_gumdrop", 4, 0.4, "jelly", (130, 60, 160))]
CANDY_DISHES = [(i, n, s, shape, (c, (255, 248, 236))) for i, n, s, shape, c in _SHAPES]

CANDY_STATIONS = [("cotton_candy_spinner", "Cotton Candy Spinner", True, 2, 3, 3, 0, "pink"),
                  ("taffy_puller", "Taffy Puller", False, 3, 3, 3, 0, "yellow"),
                  ("rock_candy_crystallizer", "Rock Candy Crystallizer", False, 2, 3, 3, 2000, "light_blue"),
                  ("jawbreaker_drum", "Jawbreaker Drum", False, 4, 3, 3, 0, "red")]
CANDY_RECIPE_TYPES = {"cotton_candy_spinner": "cotton_spinning", "taffy_puller": "taffy_pulling", "rock_candy_crystallizer": "sugar_crystallizing", "jawbreaker_drum": "candy_coating"}
CANDY_MOULDS = ["gummy_worm_mould", "jelly_mould"]
CANDY_RANKS = {d[0]: 7 for d in CANDY_DISHES}
CANDY_DESSERTS = [d[0] for d in CANDY_DISHES]

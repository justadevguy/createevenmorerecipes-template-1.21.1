"""The frozen parlour (culinary/frozen, Dessert Expansion chat 3): the Gelato Freezer, Soft Serve Machine, Cone Iron and Ice Shaver
and their foods. Mirrors Frozen.java, FrozenFoods.java and four rows of kitchen/Station.java."""

# id, nutrition, saturation, shape of the texture, colours (same columns as culinary_table.DISHES)
_CONE = (214, 160, 88)
FROZEN_DISHES = [(i + "_gelato", n, 0.5, "gelato", (c, (232, 236, 240))) for i, n, c in (
    ("vanilla", 5, (246, 232, 184)), ("chocolate", 6, (112, 68, 42)), ("stracciatella", 7, (240, 236, 224)),
    ("berry", 5, (214, 88, 130)), ("matcha", 6, (140, 186, 96)), ("caramel", 6, (214, 152, 72)))]
FROZEN_DISHES += [(i + "_soft_serve", n, 0.5, "softserve", (c, _CONE)) for i, n, c in (
    ("vanilla", 6, (250, 240, 208)), ("chocolate", 7, (130, 80, 50)), ("swirl", 8, (200, 160, 112)), ("matcha", 7, (156, 196, 110)))]
FROZEN_DISHES += [("waffle_cone", 2, 0.4, "cone", (_CONE, (170, 116, 54))), ("chocolate_cone", 4, 0.4, "cone", (_CONE, (70, 40, 26)))]
FROZEN_DISHES += [(i + "_shaved_ice", n, 0.3, "shaved", (c, (222, 244, 252))) for i, n, c in (
    ("berry", 3, (206, 52, 90)), ("melon", 3, (232, 92, 80)), ("caramel", 4, (214, 152, 72)), ("matcha", 4, (130, 180, 80)))]
FROZEN_DISHES += [("vanilla_ice_cream_sandwich", 9, 0.6, "sandwich", ((250, 240, 208), (196, 140, 80))),
                  ("chocolate_ice_cream_sandwich", 10, 0.6, "sandwich", ((130, 80, 50), (170, 112, 62))),
                  ("choc_ice", 7, 0.5, "stick", ((116, 70, 42), (250, 240, 208))),
                  ("berry_choc_bar", 7, 0.5, "stick", ((206, 104, 128), (236, 150, 186)))]

FROZEN_STATIONS = [("gelato_freezer", "Gelato Freezer", False, 4, 3, 3, 2000, "snow"),
                   ("soft_serve_machine", "Soft Serve Machine", False, 3, 3, 3, 2000, "pink"),
                   ("cone_iron", "Cone Iron", True, 2, 2, 3, 0, "brown"),
                   ("ice_shaver", "Ice Shaver", False, 2, 2, 3, 0, "light_blue")]
FROZEN_RECIPE_TYPES = {"gelato_freezer": "gelato_freezing", "soft_serve_machine": "soft_serve", "cone_iron": "cone_baking",
                       "ice_shaver": "ice_shaving"}

# everything that puts fire out (Refreshed); the cones themselves are not frozen. The first seven are the larder's.
FROZEN_TREATS = (["vanilla_ice_cream", "chocolate_ice_cream", "berry_ice_cream", "caramel_ice_cream", "honey_ice_cream", "popsicle",
                  "sorbet"] + [d[0] for d in FROZEN_DISHES if not d[0].endswith("_cone")] + ["sundae", "banana_split", "kulfi", "ice_cream_mochi"])
FROZEN_DESSERTS = [d[0] for d in FROZEN_DISHES if d[0] != "waffle_cone"]
# check_food food-loop ranks: above anything a treat is made from
FROZEN_RANKS = dict({d[0]: 7 for d in FROZEN_DISHES}, waffle_cone=3, chocolate_cone=4)

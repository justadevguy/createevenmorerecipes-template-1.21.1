"""Boba and tea house (culinary/boba, Dessert Expansion chat 8). The foods are lines of foods_table.py, the Milk Tea Bar and Cup Sealer
assets are gen_culinary_boba.py's."""

BOBA_DESSERTS = ["milk_tea", "sealed_milk_tea", "taro_balls", "tapioca_pudding", "matcha_mousse", "matcha_macaron", "matcha_waffle",
                 "matcha_crepe", "matcha_tiramisu", "taro_daifuku"]
BOBA_TEAS = ["mug_of_green_tea", "mug_of_black_tea", "mug_of_herbal_tea", "mug_of_chai_tea", "mug_of_matcha"]
BOBA_PEARLS = ["tapioca_pearls", "berry_popping_pearls", "melon_popping_pearls", "honey_popping_pearls", "taro_balls"]
# check_food food-loop ranks: above whatever each is made from
BOBA_RANKS = dict({i: 7 for i in BOBA_DESSERTS}, taro_balls=4, matcha_waffle=4)

"""
Crops and bushes, one entry each: run tools/tables/gen_crops.py after editing. An entry gives the plant (four stages, harvester and planter
friendly), its seed and produce items, drops, art, names, tooltips, JEI pages, tags and compost value; and a wild plant and trades when asked.

An entry is a dict:
  id      "cassava"
  grows   "crop"   a field crop on farmland: sown again after each harvest (a Crop Harvester keeps one seed)
          "bush"   a berry or herb bush on dirt: picked again and again
  seed    "cassava_seeds"; a crop whose produce is planted itself names the produce again. A bush: its cuttings
  gives   "cassava"
  look    (plant shape, leaf RGB, produce RGB, item shape)
          plant shapes: crop vine grass tall bulb rosette orchid; bush berry herb.  Item shapes: round long bulb leaf pile
  info    what it is for, in a sentence
Optional:
  food    (hunger, saturation); left out: it cannot be eaten raw
  height  12    pixels of the ripe crop; slow  2    a crop grows half as fast (3: a third)
  wild    {"in": "#minecraft:is_jungle", "one_in": 24}   wild plants: a biome or biome tag, a patch in one of so many chunks
  trades  [("farmer", 1, "buys", 20, 1), ("wanderer", 1, "sells", 2, 1)]   who, level, they sell the seed or buy the produce, how many,
          emeralds
  name    shown name of the produce (default: the id in words)

Example:
  {"id": "cassava", "grows": "crop", "seed": "cassava_cuttings", "gives": "cassava", "height": 15, "slow": 2,
   "look": ("tall", (70, 132, 62), (150, 104, 70), "long"), "wild": {"in": "#minecraft:is_jungle", "one_in": 24},
   "trades": [("farmer", 1, "buys", 20, 1)], "info": "A starchy root, milled into tapioca."},

Where a seed comes from: every crop joins the seeds that tall grass drops; a bush needs "wild" or a trade that sells it. Never a recipe.
Recipes that use the produce go in recipes_table.py. By hand: trees, trellises, crops in water, a plant with its own effect.
"""

CROPS = [
    # Dessert Expansion chat 8: tapioca and taro
    {"id": "cassava", "grows": "crop", "seed": "cassava_cuttings", "gives": "cassava", "height": 15, "slow": 2,
     "look": ("tall", (70, 132, 62), (150, 104, 70), "long"), "wild": {"in": "#minecraft:is_jungle", "one_in": 24},
     "trades": [("farmer", 1, "buys", 20, 1), ("wanderer", 1, "sells", 2, 1)], "info": "A starchy root, milled into tapioca starch."},
    {"id": "taro", "grows": "crop", "seed": "taro", "gives": "taro", "height": 12,
     "look": ("bulb", (60, 140, 90), (150, 122, 168), "bulb"), "wild": {"in": "minecraft:swamp", "one_in": 16},
     "trades": [("farmer", 2, "buys", 20, 1), ("wanderer", 1, "sells", 2, 1)], "info": "A purple root, pounded into taro paste."},
    # Bad Omen chat 1
    {"id": "gloomroot", "grows": "crop", "seed": "gloomroot_seeds", "gives": "gloomroot", "height": 13,
     "look": ("bulb", (62, 82, 78), (104, 62, 124), "bulb"), "wild": {"in": "#minecraft:has_structure/pillager_outpost", "one_in": 14},
     "trades": [("wanderer", 1, "sells", 2, 1)], "info": "A bitter root that grows wild around pillager outposts. Mill it into Gloom Pulp."},
    # Dread Trials III chat 3: the warding herb
    {"id": "warding_herb", "grows": "bush", "seed": "warding_herb_cuttings", "gives": "warding_herb",
     "look": ("herb", (86, 128, 110), (196, 168, 240), "leaf"), "wild": {"in": "#minecraft:is_forest", "one_in": 40},
     "trades": [("wanderer", 1, "sells", 2, 2), ("farmer", 3, "buys", 18, 1)],
     "info": "A pale herb that the Dread's creatures shy from. Cooked into warding foods; a Warded Hound is bound with it."},
]

# For tools/culinary/culinary_table.py: the food and seed tags are written whole
CROP_FOODS = [c["gives"] for c in CROPS if "food" in c]
CROP_SEEDS = [c["seed"] for c in CROPS]
# Blocks without an item of their own (tools/check_assets.py)
CROP_PLANTS = {c["id"] + ("_plant" if c["grows"] == "crop" else "_bush") for c in CROPS} | \
              {"wild_%s_plant" % c["id"] for c in CROPS if "wild" in c and c["grows"] == "crop"}

"""
Hand-worked benches (food stations and the like, no shaft), one entry each: run tools/tables/gen_benches.py after editing. A player lays up
to 4 ingredients on the bench by right-clicking, then right-clicks it (empty hand, or with the bench's tool) until the job is done. Gives
block, model, loot, recipe types, recipe files, names, tooltip and JEI page and category. No Java.

An entry is a dict:
  id      "sushi_bench"      also the recipe type: a dish of culinary/foods_table.py with this kind is cooked here
  look    (top texture, side texture): block textures, e.g. ("minecraft:block/smooth_stone", "minecraft:block/spruce_planks")
  craft   (pattern, key) of the bench. Keep the gates: guide/rules.md
  info    what it is for, in a sentence
Optional:
  strokes 4                  right-clicks a job takes
  tool    "#c:tools/shear"   an item or item tag a stroke needs (it loses a durability point); default: bare hands
  recipes [("name", [ingredients], [results])]   jobs that are not foods; genlib specs ("flour", "minecraft:sugar", "#c:eggs",
                             results also ("name", count)); at most 4 of each
  name    shown name (default: the id in words)
  map     MapColor constant (default WOOD)

Example:
  {"id": "leather_bench", "look": ("minecraft:block/stripped_oak_log_top", "minecraft:block/oak_planks"), "strokes": 6,
   "tool": "minecraft:shears", "recipes": [("strap", ["minecraft:leather"], [("minecraft:string", 4)])],
   "craft": (["SS", "PP"], {"S": "minecraft:smooth_stone_slab", "P": "#minecraft:planks"}), "info": "Cuts hides by hand."},

By hand: a finished item made of whatever was put in (the Milk Tea Bar), heat or time without strokes, a Ponder scene.
"""

BENCHES = []

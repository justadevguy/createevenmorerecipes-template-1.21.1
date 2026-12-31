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

BENCHES = [
    # War Ruins III chat 1
    {"id": "war_salvage_bench", "name": "War Salvage Bench", "look": ("minecraft:block/smithing_table_top", "minecraft:block/dark_oak_planks"), "strokes": 6, "map": "COLOR_GREEN",
     "craft": (["III", "PCP", "P P"], {"I": "#c:ingots/iron", "P": "#minecraft:planks", "C": "minecraft:crafting_table"}),
     "info": "Rebuilds salvage from war machines into war parts.",
     "recipes": [("war_barrel", ["salvaged_gun_tube", "#createevenmorerecipes:gated/plates/steel", "#createevenmorerecipes:gated/plates/steel"], ["war_barrel"]),
                 ("war_drive", ["salvaged_gearbox", "salvaged_gearbox", "#c:ingots/iron"], ["war_drive"]),
                 ("war_sight", ["salvaged_optic", "minecraft:redstone", "minecraft:glass_pane"], ["war_sight"]),
                 ("arc_coil", ["war_drive", "war_sight", "#c:plates/copper", "combustion_mechanism"], ["arc_coil"]),
                 ("war_drill", ["salvaged_drill_bit", "#createevenmorerecipes:gated/plates/steel", "#createevenmorerecipes:gated/plates/steel"], ["war_drill"]),
                 ("war_lens", ["salvaged_lamp", "minecraft:redstone", "minecraft:glass_pane"], ["war_lens"]),
                 ("war_filter", ["salvaged_canister", "minecraft:charcoal", "minecraft:paper"], ["war_filter"]),
                 ("war_rotor", ["salvaged_rotor", "salvaged_rotor", "#c:ingots/iron"], ["war_rotor"]),
                 ("war_canvas", ["salvaged_wingcloth", "salvaged_wingcloth", "minecraft:string"], ["war_canvas"]),
                 ("war_gyro", ["salvaged_altimeter", "minecraft:redstone", "#c:plates/copper"], ["war_gyro"])]},
]

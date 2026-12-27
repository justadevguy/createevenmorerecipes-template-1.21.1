"""
New sifting gravels, one entry each: run tools/tables/gen_sift_gravels.py after editing. You get the block (art from its stone, loot,
shovel tag), the recipe that makes it (milled and crushed ones also go in the Rock Breaker), every sifting recipe and its shift
tooltip, the Gravel Bin and gravel tags, the Rock Collection advancement and Ponder lists.

An entry is a dict:
  id      "gabbro_gravel"       ends in _gravel
  stone   "create:block/palettes/stone_types/limestone"   the texture the pebbles take their colours from (minecraft: or create:)
  dust    0x6B6D63              colour of the falling dust
  from    ("milling", "minecraft:tuff")     "milling" or "crushing" a stone (check that Create does not already use it), or
                                ("compacting", "minecraft:flint", "minecraft:flint", "minecraft:green_dye")
  metals  [("iron", 1, 5)]      (metal, nuggets, percent on the Iron Mesh); iron copper zinc gold tin lead silver nickel aluminum
                                uranium osmium. Nuggets only, 4 per item at most
Optional:
  drops   [("minecraft:flint", 45, 65, 85, 100)]          by-products: percent on the iron, bronze, steel and blazesteel meshes
  mesh    "iron"                the weakest mesh that sifts it (iron bronze steel)
  time    100                   ticks on the string mesh
  lava    False                 True: takes the lava hot wash
  map     "STONE"               MapColor constant
  name    shown name (default: the id in words)

Example:
  {"id": "gabbro_gravel", "stone": "minecraft:block/smooth_basalt", "dust": 0x48484C, "from": ("milling", "minecraft:smooth_basalt"),
   "metals": [("nickel", 1, 6), ("iron", 1, 4)], "drops": [("minecraft:flint", 45, 65, 85, 100)]},
"""

GRAVELS = [
]

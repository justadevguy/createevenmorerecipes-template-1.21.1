"""
Blocks that keep items and may show them (crates, cabinets, museum cases, racks, plinths), one entry each: run tools/tables/gen_storage.py
after editing. Gives code, art, recipe, loot, names, tooltip, JEI page; funnels, belts and arms work with it, a comparator reads how full it is.

An entry is a dict:
  id        "relic_case"
  slots     with a window: 9, 18, ... 54. Without one: any number up to 54
  shape     "crate"    a full block, items flat on its front
            "case"     glass on four sides, items inside
            "shelf"    open at the front, items inside, a board under each row
            "plinth"   items on top
            "rack"     a Racking Bay: lanes of one item type each, far more than 54 stacks. Takes only id, shape, craft, info,
                       name, map and: lanes (1-16), depth (stacks a lane, 1-64), colour (RGB)
  look      (material, accent RGB); materials: cast_iron bronze steel titanium carbon_steel blazesteel cryosteel, or an RGB of your own (wood, stone)
  craft     (pattern, key[, count]). Keep the gates: guide/rules.md
  info      what it is for, in a sentence. The rest is added to the tooltip and JEI page
Optional:
  window    True: opens like a chest. Default: a click puts the held item in, an empty hand takes the last one out
  shows     (columns, rows) of shown items; a window block shows its first ones. Default for case, shelf, plinth: one place a slot
  only      "#c:gems" or "minecraft:book": the one item or tag it takes
  limit     most items in a slot (64; 1 for a display)
  tool      "pickaxe" (default) or "axe"
  name      shown name (default: the id in words)
  map       MapColor constant (default METAL)
  code      own behaviour: (package under ours, block class extending StorageBlock, entity class extending StorageBlockEntity)
  ponder    False: no automatic Ponder scene (ponder_tables.py; a block in a scene of scenes_table.py gets none anyway)

Example:
  {"id": "relic_case", "slots": 4, "shape": "case", "shows": (2, 2), "limit": 1, "look": ((110, 74, 44), (200, 160, 60)), "tool": "axe",
   "craft": (["GGG", "GSG", "PPP"], {"G": "minecraft:glass", "S": "minecraft:stick", "P": "#minecraft:planks"}), "info": "Shows your finds."},

By hand: more than 54 slots (other than a rack), connected blocks (transport_sets_table.py has vaults), fluids, items that keep their contents when broken.
"""

STORAGE = [
    {"id": "museum_case", "slots": 4, "shape": "case", "shows": (2, 2), "limit": 1, "look": ((110, 74, 44), (200, 160, 60)), "tool": "axe",
     "only": "#createevenmorerecipes:museum_pieces",
     "craft": (["GGG", "G G", "PPP"], {"G": "minecraft:glass", "P": "#minecraft:planks"}), "info": "A glass case for four finds."},
    {"id": "museum_plinth", "slots": 1, "shape": "plinth", "limit": 1, "look": ((168, 164, 156), (200, 160, 60)),
     "only": "#createevenmorerecipes:museum_pieces",
     "craft": (["SSS", " S ", "SSS"], {"S": "minecraft:smooth_stone_slab"}), "info": "A stone plinth for one find worth a look."},
    {"id": "offcut_bin", "slots": 18, "shape": "shelf", "shows": (4, 3), "look": ("steel", (90, 120, 80)), "only": "#createevenmorerecipes:scrap",
     "craft": (["P P", "PCP", "PPP"], {"P": "#createevenmorerecipes:gated/plates/galvanized_iron", "C": "createevenmorerecipes:galvanized_bracket"}),
     "info": "Holds Offcuts and Scrap Bales."},
    {"id": "parts_bin", "slots": 36, "window": True, "shape": "crate", "shows": (3, 3), "look": ("steel", (70, 110, 160)),
     "craft": (["S S", "SCS", "SSS"], {"S": "createevenmorerecipes:galvanized_strip", "C": "createevenmorerecipes:steel_channel"}),
     "info": "A bin of small parts that opens like a chest."},
    {"id": "sheet_locker", "slots": 27, "window": True, "shape": "case", "shows": (2, 2), "look": ("steel", (110, 130, 150)),
     "craft": (["TCT", "T T", "TCT"], {"T": "createevenmorerecipes:stainless_trim", "C": "createevenmorerecipes:steel_channel"}),
     "info": "A tall glazed locker that opens like a chest."},
    # Dread trials
    {"id": "dread_plinth", "slots": 1, "limit": 1, "shape": "plinth", "look": ((96, 68, 128), (200, 150, 250)),
     "craft": (["A", "S", "D"], {"A": "minecraft:amethyst_shard", "S": "createevenmorerecipes:dreadstone_slab",
                                  "D": "createevenmorerecipes:dreadstone"}), "info": "A dreadstone plinth that shows off one trophy."},
    {"id": "ammo_crate", "slots": 27, "window": True, "shape": "crate", "shows": (3, 3), "look": ((86, 94, 52), (200, 160, 60)),
     "only": "tacz:ammo", "tool": "axe", "code": ("tacz.ammobox", "AmmoCrateBlock", "AmmoCrateBlockEntity"),
     "craft": (["PPP", "IBI", "PPP"], {"P": "#minecraft:planks", "I": "create:iron_sheet", "B": "create:brass_casing"}),
     "info": "Holds TaCZ ammo, feeds Deployers next to it and fills an Ammo Box clicked on it."},
    {"id": "attachment_rack", "slots": 18, "window": True, "limit": 1, "shape": "shelf", "shows": (3, 3), "look": ((96, 100, 108), (200, 160, 60)),
     "only": "tacz:attachment", "craft": (["SBS", "S S", "SBS"], {"S": "create:iron_sheet", "B": "create:andesite_alloy"}),
     "info": "Keeps eighteen gun attachments on show. A Deployer holding one fits it to a gun on a belt or depot."},
]

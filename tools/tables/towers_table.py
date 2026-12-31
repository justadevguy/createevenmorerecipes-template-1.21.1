"""
Connected tanks and stores (equal blocks join into one, like Create's Fluid Tank), one entry each: run tools/tables/gen_towers.py
after editing. An entry gives the block with its own block entity type, art, crafting recipe, loot, tags, name, tooltip, JEI page,
goggle lines, comparator signal and a Ponder scene.

An entry is a dict:
  id         "brine_tank"
  kind       "fluid" (one shared tank) or "items" (one shared inventory)
  holds      "any", or a string of ids and #tags separated by spaces; fluids also "gas" or "liquid"
  per_block  mB (fluid, 1000 to 64000) or slots (items, 1 to 27) each block adds
  size       (width, height): the largest footprint (1 to 3, square) and height (1 to 16)
  look       (metal, "RRGGBB" accent); metals: tables_common.METALS
  craft      (pattern, {letter: item}[, count])
  info       what it is, in a sentence (no double quotes)
Optional:
  resistance 1200  blast resistance (stone 6, obsidian 1200)
  name       shown name (default: the id in words)
  colour     map colour, a MapColor constant (default "METAL")
  ponder     False: no scene

Example:
  {"id": "brine_tank", "kind": "fluid", "holds": "minecraft:water #c:brine", "per_block": 8000, "size": (3, 8), "look": ("steel", "4FA3C7"),
   "craft": (["P P", "PTP", "P P"], {"P": "#createevenmorerecipes:gated/plates/steel", "T": "create:fluid_tank"}, 2),
   "info": "A tall tank for brine."},

A pipe, pump and single tank set: fluid_sets_table.py. One-block crates and shelves: storage_table.py. By hand: a shape that is not a
square column, ports on certain faces only, or processing (frames_table.py towers).
"""

TOWERS = [
    {"id": "floating_roof_tank", "kind": "fluid", "per_block": 16000, "size": (3, 6), "look": ("steel", "D8D8D0"),
     "holds": " ".join("createevenmorerecipes:" + f for f in
                       ("crude_oil", "heavy_crude", "desalted_crude", "sour_crude", "synthetic_crude", "blended_crude",
                        "bunker_fuel", "heavy_marine_diesel"))
              + " #createevenmorerecipes:jerrycan_fuels",
     "craft": (["P P", "PTP", "PPP"], {"P": "#createevenmorerecipes:gated/plates/steel", "T": "create:fluid_tank"}, 2),
     "info": "A wide tank farm tank for crude and fuel. A yellow band rides its walls at the level of the floating roof."},
    {"id": "armoured_vault", "kind": "items", "holds": "any", "per_block": 27, "size": (3, 6), "look": ("steel", "87937A"), "resistance": 1200,
     "craft": (["PTP", "PVP", "PPP"], {"P": "#createevenmorerecipes:gated/plates/armour_steel", "T": "createevenmorerecipes:thermal_mechanism",
               "V": "create:item_vault"}, 2),
     "info": "A vault that no blast can open."},
    # Fluid Expansion V chat 2
    {"id": "cistern", "kind": "fluid", "holds": "#createevenmorerecipes:water_main", "per_block": 32000, "size": (3, 4), "look": ("cast_iron", "4A7FA8"),
     "craft": (["P P", "PTP", "PPP"], {"P": "minecraft:bricks", "T": "create:fluid_tank"}),
     "info": "A great cheap store for fresh water."},
    {"id": "brine_tank", "kind": "fluid", "holds": "#createevenmorerecipes:brines", "per_block": 16000, "size": (3, 6), "look": ("bronze", "4FB0A0"),
     "craft": (["P P", "PTP", "PPP"], {"P": "#createevenmorerecipes:gated/plates/bronze", "T": "create:fluid_tank"}, 2),
     "info": "A lined tank for brine, seawater and other salt water."},
    {"id": "gas_holder", "kind": "fluid", "holds": "gas", "per_block": 16000, "size": (3, 6), "look": ("steel", "C9A24A"),
     "craft": (["P P", "PTP", "PPP"], {"P": "#createevenmorerecipes:gated/plates/steel", "T": "create:fluid_tank"}, 2),
     "info": "A tall holder for gases only."},
    # Industry V chat 4
    {"id": "composite_tank", "kind": "fluid", "holds": "any", "per_block": 32000, "size": (3, 8), "look": ("carbon_steel", "3A3E4C"),
     "craft": (["ESE", "STS", "ESE"], {"E": "createevenmorerecipes:composite_end_fitting", "S": "createevenmorerecipes:composite_tank_shell", "T": "create:fluid_tank"}, 2),
     "info": "A light, strong tank of wound carbon that holds twice as much as most. Takes any fluid or gas."},
]

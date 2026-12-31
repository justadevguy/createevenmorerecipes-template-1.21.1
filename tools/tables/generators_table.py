"""Power sources, one entry each: run tools/tables/gen_generators.py after editing. An entry gives a block that burns items or a fluid,
or runs on heat, wind or water, and turns a shaft at its back, plus its Compressed version (4x the stress capacity, fuel use and tank): code, art,
recipes, loot, names, JEI page, Ponder scene. A redstone signal stops it, a comparator reads its fuel, goggles show it.

An entry is a dict:
  id, rpm, su   "peat_engine", 32, 64    speed, and stress capacity in SU per RPM (compare the Stirling Engine: 16, 48; the
                Gas Engine: 32, 96)
  fuel          one or a list of: ("#minecraft:coals", 400)      item or tag, ticks one lasts
                                  ("any", 4)                     every furnace fuel, its burn time divided by 4
                                  ("fluid", "diesel", 20)        fluid or tag, mB a second
                                  "heat"                         the block below: heated 1x speed, superheated 2x
                                  "wind"                         open sky; still at Y 64, faster up high, x1.5 in rain, x2 in a storm. "rpm"
                                                                 is its best (as the Anemometer: 48 there)
                                  "water"                        the block below: flowing water full speed, still water half
                "submerged"                    under water: flowing, ocean or river full speed, else half
                heat, wind and water stand alone or beside burned fuels, never two of them
  look          (metal, accent RGB); metals: cast_iron bronze steel titanium carbon_steel blazesteel cryosteel
  craft         (pattern, key) of the plain block. Keep the gates: guide/rules.md
  info          what it is, in a sentence. Numbers and fuels are added to the JEI text by the generator
Optional:
  name          shown name (default: the id in words)
  tank          mB (default 4000 with a fluid)
  exhaust       ("exhaust_gas_id", 10)   a fluid it gives while it burns, mB a second; its tank full (4000 mB), it stops
  ash           ("slag", 0.25)           an item it leaves after a share of the items it burns; 64 of them inside, it stops
  mechanism     of the Compressed recipe (default "thermal_mechanism")
  map           MapColor constant (default METAL)

Example:
  {"id": "peat_engine", "rpm": 32, "su": 32, "fuel": ("any", 4), "look": ("cast_iron", (150, 90, 50)),
   "craft": (["PPP", "PMS", "PPP"], {"P": "#gated/plates/cast_iron", "M": "thermal_mechanism", "S": "create:shaft"}),
   "info": "A small engine for any furnace fuel."},

  ponder        False for no scene

By hand: engines of several blocks, turning sails and wheels, output that changes with the biome or the moon (Tide Mill).
"""

GENERATORS = [
  {"id": "current_turbine", "rpm": 32, "su": 24, "fuel": "submerged", "look": ("bronze", (60, 160, 190)),
   "craft": (["PSP", "BTB", "PMP"], {"P": "#gated/plates/bronze", "S": "create:propeller", "B": "#gated/plates/bronze", "T": "create:shaft",
                                     "M": "thermal_mechanism"}),
   "info": "A bladed wheel that sits in a current."},
  {"id": "tesla_turbine", "rpm": 128, "su": 8, "fuel": [("fluid", "steam", 100), ("fluid", "superheated_steam", 50)],
   "look": ("steel", (200, 200, 210)),
   "craft": (["PDP", "DSD", "PMP"], {"P": "#gated/plates/steel", "D": "#gated/plates/bronze", "S": "create:shaft", "M": "thermal_mechanism"}),
   "info": "Smooth discs with no blades, dragged round by steam. Fast and light."},
]

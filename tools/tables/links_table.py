"""
Links between two points (hoses, buried pipes, item tubes, signal cables), one entry each: run tools/tables/gen_links.py after editing. An
entry gives the end block, placed against the block it serves, and the line item that joins two of them: code, art, recipes, loot, names,
tooltips, JEI pages, the hanging line in the world. The ends may stand on two Sable contraptions; pulled too far apart, the line tears off.

An entry is a dict:
  id        "hose_coupling": the end block
  carries   ("fluid", 100)     from the tank behind one end to the tank behind the other, mB a tick
            ("items", 16)      from inventory to inventory, items every 8 ticks
            "redstone"         the strongest signal at one end comes out of the other
  range     longest distance in blocks
  line      the item: {"id": "rubber_hose", "covers": blocks one item reaches, "look": (shape, base RGB, accent RGB) as in items_table.py,
                       "craft": (pattern, key[, count])}
  shown     RGB of the hanging line, or None: buried, nobody sees it
  look      (metal, accent RGB) of the end block; metals: cast_iron bronze steel titanium carbon_steel blazesteel cryosteel
  craft     (pattern, key[, count]) of the end block (a link takes two). Keep the gates: guide/rules.md
  info      what it is for, in a sentence. Numbers are added to the tooltips and JEI pages
Optional:
  name      shown name of the end block (default: the id in words); "name" in "line" likewise
  map       MapColor constant (default METAL)
  ponder    False: no automatic Ponder scene (ponder_tables.py; a block in a scene of scenes_table.py gets none anyway)

Example:
  {"id": "hose_coupling", "carries": ("fluid", 100), "range": 24, "shown": (40, 40, 44), "look": ("steel", (200, 160, 60)),
   "line": {"id": "rubber_hose", "covers": 4, "look": ("roll", (40, 40, 44)), "craft": (["RRR"], {"R": "rubber_sheet"}, 4)},
   "craft": (["PPP", "FMF"], {"P": "#gated/plates/steel", "F": "create:fluid_pipe", "M": "thermal_mechanism"}, 2),
   "info": "Fills tanks on a moving build."},

Both ends must be loaded. Assembling a contraption that takes an end along cuts the link; the line drops. By hand: rotation (Rope Drive Pulley), more
than two ends, a Compressed version (a second entry crafted from the first).
"""

LINKS = [
    {"id": "trunk_station", "carries": ("fluid", 500), "range": 192, "shown": None, "look": ("steel", (120, 90, 60)),
     "line": {"id": "trunk_pipe", "covers": 16, "look": ("roll", (70, 66, 60), (160, 110, 60)),
              "craft": (["PPP"], {"P": "#gated/plates/steel"}, 6)},
     "craft": (["PPP", "FMF"], {"P": "#gated/plates/steel", "F": "create:fluid_pipe", "M": "thermal_mechanism"}, 2),
     "info": "A buried trunk line: two stations far apart move fluid without a pipe to be seen. Both ends must be loaded."},
    # Fluid Expansion V chat 2: lines and storage
    {"id": "braided_coupling", "carries": ("fluid", 100), "range": 32, "shown": (150, 110, 80), "look": ("bronze", (190, 150, 90)),
     "line": {"id": "braided_hose", "covers": 4, "look": ("roll", (90, 70, 60), (200, 120, 60)), "craft": (["CC", "HH"], {"C": "copper_wire", "H": "hose"}, 2)},
     "craft": (["PPP", "FMF"], {"P": "#gated/plates/bronze", "F": "create:fluid_pipe", "M": "thermal_mechanism"}, 2),
     "info": "A braided hose, longer and faster than a Hose Reel."},
    {"id": "reinforced_coupling", "carries": ("fluid", 250), "range": 64, "shown": (110, 115, 120), "look": ("steel", (170, 175, 180)),
     "line": {"id": "reinforced_hose", "covers": 8, "look": ("roll", (70, 75, 80), (180, 185, 190)),
              "craft": (["SS", "HH"], {"S": "steel_wire", "H": "braided_hose"}, 2)},
     "craft": (["PPP", "CMC"], {"P": "#gated/plates/steel", "C": "braided_coupling", "M": "thermal_mechanism"}, 2),
     "info": "A steel-wound hose for long, heavy transfers."},
    {"id": "quick_coupling", "carries": ("fluid", 400), "range": 6, "shown": (60, 60, 64), "look": ("bronze", (220, 180, 70)),
     "line": {"id": "quick_hose", "covers": 6, "look": ("roll", (50, 50, 54), (220, 180, 70)),
              "craft": (["HGH"], {"H": "braided_hose", "G": "rubber_gasket"}, 2)},
     "craft": (["PBP", "FMF"], {"P": "#gated/plates/bronze", "B": "create:brass_sheet", "F": "create:fluid_pipe", "M": "thermal_mechanism"}, 2),
     "info": "A short, fast coupling to fuel or drain one moving build from another alongside it."},
]

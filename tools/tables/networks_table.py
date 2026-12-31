"""Conduit networks, one entry each (a conduit that joins up and a port that serves a block): run tools/tables/gen_networks.py after
editing. Code, art, recipes, loot, names, tooltips and JEI pages are written. A port is placed against a block and takes from it; a
wrench turns it into a giving port. Every taking port hands what it takes to the giving ports of its network in turn.

An entry is a dict:
  id         "ore_duct": the conduit
  port       "ore_duct_port": the end
  carries    ("items", 8)     up to 8 items a move, a move every 8 ticks per taking port
             ("fluid", 100)   mB a tick per taking port
             "redstone"       giving ports repeat the strongest signal any taking port reads
             "heat"           a conduit and a vent ("port"): the vent heats like the burner under the other end. "reach" 1 to 64;
                              optional "superheat": pieces superheat survives (default: half the reach). The Heat Conduit is 16 and 8
             "cold"           one block that carries a cold source's level along, no "port" or "port_craft". "reach" 1 to 32 blocks
                              (the Cold Manifold is 8)
  reach      most conduit pieces a network is followed over (1 to 256; heat and cold: see above)
  look       (metal, accent RGB); metals: cast_iron bronze steel titanium carbon_steel blazesteel cryosteel brass
  craft      (pattern, key[, count]) of the conduit
  port_craft (pattern, key[, count]) of the port. Keep the gates: guide/rules.md
  info       what it is for, in a sentence. Numbers are added to the tooltips and JEI pages
  ponder     optional: False for no Ponder scene (write your own in scenes_table.py)
Optional:
  only       (fluid) a fluid tag id: nothing else is carried
  name, port_name   shown names (default: the ids in words)
  map               MapColor constant (default METAL)

Example:
  {"id": "brine_duct", "port": "brine_duct_port", "carries": ("fluid", 100), "reach": 64, "look": ("bronze", (90, 170, 160)),
   "craft": (["PPP"], {"P": "#gated/plates/bronze"}, 8), "port_craft": (["P", "C"], {"P": "create:fluid_pipe", "C": "brine_duct"}),
   "info": "Feeds a row of vats from one tank."},

A network never loads chunks. A redstone signal at a taking item or fluid port stops it. Two ends only, or a free-hanging line:
links_table.py. By hand: tubes that carry things you can see (trolleys, packages, riders), sorting at the ports.
"""

NETWORKS = [
    # Fluid Expansion V chat 2
    {"id": "water_main", "port": "water_main_port", "carries": ("fluid", 200), "reach": 256, "only": "createevenmorerecipes:water_main",
     "look": ("cast_iron", (70, 130, 190)), "craft": (["PPP"], {"P": "#gated/plates/cast_iron"}, 12),
     "port_craft": (["F", "C"], {"F": "create:fluid_pipe", "C": "water_main"}),
     "info": "A long-reach main for fresh water. It carries no other fluid."},
]

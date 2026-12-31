"""Trolley parts, one entry each: run tools/tables/gen_trolleys.py after editing. Code, art, recipe, loot, names, tooltips and JEI pages
are written; the rails, routing, upgrades, paint and Route Cards of the Overhead Trolleys work with them as with the built-in ones.

An entry is a dict:
  id      "ore_sorter"
  kind    "station"  a Loading Station of its own speed: "interval" (ticks between two rounds) and "stacks" (moved per round)
          "sorter"   a junction: trolleys the "rule" accepts leave by the wrench-marked side, all others pass it
          "control"  a piece of rail with a "rule" and what it "does" to those trolleys:
                       "pulse" a redstone pulse   "hold" keeps them until a redstone signal
                       "brake" slows them         "boost" speeds them up (a redstone signal switches both off)
                       "scan" adds a tracking event for every package in them
          "trolley"  a new trolley item: "slots", "tier" (the slowest rail it runs on: frontier bronze steel titanium blazesteel
                     cryosteel), "speed" (1.0 is a plain Trolley); optional "only": "#c:ores" or "minecraft:coal", the only cargo
  rule    any  powered (the part has a redstone signal)  empty  full  fluid (a tanker)  packages  painted  priority  addressed
          "minecraft:coal" or "#c:ingots" (in its cargo)  "trolley:hopper_trolley" (that kind); "!" in front turns a rule round
  look    (metal, accent RGB); metals: cast_iron bronze steel titanium carbon_steel blazesteel cryosteel brass
  craft   (pattern, key[, count]). Keep the gates: guide/rules.md
  info    what it is for, in a sentence. Numbers and the rule are added to the tooltips and JEI pages
Optional:
  ponder  False: no Ponder scene (write your own in scenes_table.py); without it one is written
  name    shown name (default: the id in words)
  map     MapColor constant (default METAL)

Example:
  {"id": "coal_sorter", "kind": "sorter", "rule": "minecraft:coal", "look": ("bronze", (60, 60, 60)),
   "craft": (["R", "C"], {"R": "rail_switch", "C": "minecraft:coal"}), "info": "Turns coal off to the boiler."},

By hand: a station with its own behaviour (Demand, Gauge, Batch), a part with a screen or a filter slot, a trolley that carries fluid.
"""

TROLLEYS = [
    {"id": "tracking_checkpoint", "kind": "control", "rule": "packages", "does": "scan", "look": ("brass", (96, 208, 232)),
     "craft": (["E", "R"], {"E": "create:electron_tube", "R": "overhead_rail"}),
     "info": "Put it in a line to follow packages as they ride past."},
]

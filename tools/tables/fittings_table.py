"""
Fittings and wearing parts, one entry each: run tools/tables/gen_fittings.py after editing. A part is an item a player right-clicks into a
machine (sneak with an empty hand takes it out): rotors, meshes, catalysts, filters. Works on every Workshop machine, every device with
a work cycle (devices_table.py's fluid devices and other SmartDevice / KineticDevice ones) and every area device.
(upgrades_table.py is for Workshop-only boosts: stress, minimum speed, item pushing, keeping on through a power cut.)

An entry is a dict:
  id      "steel_rotor"
  slot    "rotor"          any word; a machine holds one part of each slot
  fits    ["kinetic_sifter", "water_monitor"]   the machines it goes into (their Compressed versions too)
  look    (shape, base RGB, accent RGB); shapes of items_table.py
  craft   (pattern, key[, count]). Keep the gates: guide/rules.md
  info    what it is, in a sentence. Its numbers are added to the tooltip and JEI page
Optional:
  uses    512              finished runs before it breaks (one run of a machine is one use); without it, it never wears out
  speed   1.25             the machine works 25% faster
  yield   1.2              by-products are 20% likelier (Workshop machines; never on a recipe that gives metal)
  required True            those machines do not work at all without a part in this slot (give one entry per tier of part)
  name    shown name (default: the id in words)

Example:
  {"id": "acid_filter", "slot": "filter", "fits": ["water_monitor"], "uses": 256, "speed": 1.25, "look": ("gear", (200, 200, 180), (90, 140, 90)),
   "info": "A packed filter cartridge.", "craft": (["P", "W", "P"], {"P": "#gated/plates/steel", "W": "minecraft:white_wool"})},

By hand: an effect that is not one of these numbers.
"""

FITTINGS = []

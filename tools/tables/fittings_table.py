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
  info    what it is, in a sentence. Its numbers are added to the tooltip and JEI page
Optional:
  craft   (pattern, key[, count]). Keep the gates: guide/rules.md. Without one it is loot only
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

FITTINGS = [
    # Dread trials: loot only (the purple vault and the Dread Guardian)
    {"id": "dread_rotor", "slot": "rotor", "fits": ["kinetic_sifter", "rotary_screen", "shaker_table", "drop_press"], "uses": 2048, "speed": 1.6,
     "look": ("gear", (120, 72, 168), (232, 190, 255)), "info": "A rotor out of the Dread Sanctum, light and very fast."},
    {"id": "dread_catalyst", "slot": "catalyst", "fits": ["kinetic_sifter", "rotary_screen", "shaker_table"], "uses": 1024, "yield": 1.25,
     "look": ("powder", (140, 80, 200), (232, 190, 255)), "info": "A purple crystal charge that shakes more by-products loose."},
    # Dread Trials III chat 3: loot only (Dread rooms in the trial chambers)
    {"id": "dread_whetstone", "slot": "whetstone", "fits": ["surface_grinder", "riveting_press", "press_brake"], "uses": 1024, "speed": 1.5,
     "look": ("lump", (96, 56, 140), (232, 190, 255)), "info": "A stone from the Dread's forges that keeps an edge keen."},
    {"id": "dread_ram", "slot": "ram", "fits": ["drop_press", "membrane_press", "wheel_press"], "uses": 1024, "speed": 1.4,
     "look": ("plate", (84, 48, 122), (150, 232, 200)), "info": "A purple ram head that falls harder than it weighs."},
]

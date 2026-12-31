"""Instruments and wall panels, one entry each: run tools/tables/gen_instruments.py after editing. Code, art, recipe, loot, names,
tooltips and JEI pages are written; all of them drive a comparator, goggles and Display Links like the Measuring Blocks.

An entry is a dict:
  id      "tank_dial"
  mount   "wall"   a panel on a wall. reads one thing of the block BEHIND it:
                     signal fluid items speed stress heat cold running light players monsters dropped_items weather (0 to 15,
                     as in sensors_table.py), or of up to 4 instruments linked with the Calibration Key: highest lowest average
          "shaft"  a block on a shaft, reading its kinetic network: speed (RPM) stress (%) used (su) capacity (su) spare (su);
                   "full": the value at the end of the dial
  look    accent RGB of the dial
  craft   (pattern, key[, count]). Keep the gates: guide/rules.md
  info    what it is for, in a sentence. What it reads is added to the tooltip and JEI page
Optional:
  ponder  False: no Ponder scene (write your own in scenes_table.py); without it one is written
  name    shown name (default: the id in words)
  alarm   ("from", 12) lamp and redstone from 12 of 15 of the dial on; ("upto", 3) up to 3
  digits  True: a number instead of a needle (wall only)
  range   blocks, for players, monsters and dropped_items (default 8)

Example:
  {"id": "tank_dial", "mount": "wall", "reads": "fluid", "alarm": ("upto", 3), "look": (60, 130, 200),
   "craft": (["G", "C", "P"], {"G": "minecraft:glass_pane", "C": "minecraft:comparator", "P": "andesite_mechanism"}),
   "info": "Shows the tank behind the wall and warns before it runs dry."},

By hand: settings on the block, history (peak hold, rate, totals), a panel wider than one block, several readings at once.
"""

INSTRUMENTS = [
    {"id": "water_level_dial", "mount": "wall", "reads": "fluid", "alarm": ("upto", 3), "look": (60, 130, 200),
     "craft": (["G", "C", "P"], {"G": "minecraft:glass_pane", "C": "minecraft:comparator", "P": "andesite_mechanism"}),
     "info": "Shows the water in the tank behind the wall and warns before it runs dry."},
]

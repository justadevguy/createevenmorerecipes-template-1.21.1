"""Drives and transmissions between two shafts, one entry each: run tools/tables/gen_drives.py after editing. Code, art, recipe, loot,
names, tooltips, JEI page, goggles and a Ponder scene are written. A shaft goes in one end and out of the other; goggles show both speeds.

An entry is a dict:
  id      "overdrive"
  mode    "ratio"    multiplies the speed by the "values" (several: picked on its value box). "redstone" says what a signal does:
                     "reverse" (default), "stop" or "none"
          "governor" never lets the output run faster than the limit, in RPM, picked from "values"
          "clutch"   opens (the output stops) by its "rule":
                       "powered"  "!powered"   with / without a redstone signal
                       ("faster", 128)  ("slower", 32)   while the input runs above / below that many RPM
                       ("overloaded", 90)   once the network's stress reaches 90 %; a redstone pulse closes it again
  look    (metal, accent RGB); metals: cast_iron bronze steel titanium carbon_steel blazesteel cryosteel brass
  craft   (pattern, key[, count]). Keep the gates: guide/rules.md
  info    what it is for, in a sentence. What it does is added to the tooltip and JEI page
Optional:
  name, map (MapColor constant, default METAL), ponder (False: no scene, or write your own in scenes_table.py)

Example:
  {"id": "mill_overdrive", "mode": "ratio", "values": [2, 3], "redstone": "stop", "look": ("steel", (200, 120, 60)),
   "craft": (["P", "G", "P"], {"P": "#gated/plates/steel", "G": "create:gearbox"}), "info": "Drives a mill faster than its line."},

By hand: more than two shaft ends, drives that reach across a gap, speeds that change by themselves over time, stored stress.
"""

DRIVES = [
]

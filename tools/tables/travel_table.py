"""
Fast Travel parts, one entry each: run tools/tables/gen_travel.py after editing. An entry gives the block or item: code, art,
recipe, names, tooltip, JEI page, tags (the ones its sibling is in). Gliders, jetpacks, skates and climbing boots are
entries of gear_table.py ("glide", "flight", "skates", "climb").

An entry is a dict:
  id      "bronze_speed_rail"
  kind    ("speed_rail", top speed, speed added a tick)     powered rail; vanilla top speed is 0.4 blocks a tick
          ("brake_rail", crawl speed)                       holds carts to a crawl while unpowered
          ("station_rail", s1, s2, s3, s4)                  stops a cart for one of four times, in seconds
          ("roller", blocks a tick)                                  gravity roller, an unpowered downhill conveyor
          "dispenser_rail"  "catcher_rail"                  same work as the Cart Dispenser and Catcher Rails
          ("walkway", speed: rpm a block a tick, top speed, stress per rpm)      ("escalator", the same three)
          ("cannon", range, top speed, stress per rpm)      throws riders at a Launch Marker
          ("pad", (sideways, up), (sideways, up), (sideways, up))                the speeds of the pad's three strengths
          ("seat", blocks a tick, riders 1 or 2)            rides an Overhead Rail
          ("carrier", top speed, seats, "steel"?, "cargo"?) hangs on a ropeway; "steel": steel cable only, "cargo": no riders
  colour  (r, g, b): the look is the sibling's, repainted
  craft   (pattern, key[, count]). Keep the gates: guide/rules.md
  info    what it is for, in a sentence. The numbers are added to the tooltip and JEI page
Optional:
  name    shown name (default: the id in words)

Example:
  {"id": "bronze_speed_rail", "kind": ("speed_rail", 1.0, 0.07), "colour": (190, 120, 60), "info": "A quicker powered rail.",
   "craft": (["P P", "PSP", "PRP"], {"P": "#gated/plates/bronze", "S": "minecraft:stick", "R": "minecraft:redstone"}, 6)},
"""

TRAVEL = [
]

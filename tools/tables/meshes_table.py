"""
New Kinetic Sifter meshes, one entry each: run tools/tables/gen_meshes.py after editing. A mesh is a new tier or a side-grade; both
read one rung of the old ladder and change it, so the old drop tables stay as they are. You get the item (tooltip, JEI page, art),
the spinning tray, crafting recipe, repair and all Mesh Loom upkeep recipes, every sifting recipe, tags and Ponder lists.

An entry is a dict:
  id      "obsidian_mesh"       ends in _mesh
  uses    32000                 items it lasts
  reads   "cryosteel"           the rung it works from: string netting iron bronze cast_iron steel titanium blazesteel cryosteel
  time    0.12                  time factor (string 1.0, iron 0.6, steel 0.3, cryosteel 0.15)
  craft   (frame, wire) or (frame, wire, middle): four frames in the corners, wires in a plus, middle (default: wire) in the centre.
                                Keep the gates: guide/rules.md
  repair  "iron_nails"          the Trip Anvil part that repairs it
  look    (style, wire, under-wire, gap): style plain sparse net tight, colours RGB
  info    what it is, in a sentence. Speed, finds and uses are added to the tooltip and JEI page
Optional:
  organics 1.0                  by-products times this
  keep    "all"                 which by-products: "all", "no_minerals" (Fine), "rare" (Silk), or a list of item ids ([] = none)
  metals  "all"                 which metal nuggets: "all", a list such as ("gold", "silver"), or () for none
  mult    (that of `reads`)     metal factor: iron 1.0, steel 2.0, cryosteel 3.2. With all metals, 3.2 is the most the
                                4-nugget cap allows; gen_sifter_recipes fails above it
  sherds  0.006                 pottery sherd chance from sand, red sand and gravel (default: that of `reads`)
  lava    False                 True: takes the lava hot wash
  hand    False                 True: also works in the Hand Sieve
  fireproof False
  rim     (frame colour of the item picture; default: the under-wire colour)
  name    shown name (default: the id in words)
  advancement ("Title", "Description")

Example:
  {"id": "obsidian_mesh", "uses": 32000, "reads": "cryosteel", "time": 0.12, "organics": 1.1, "craft": ("minecraft:obsidian", "steel_wire"),
   "repair": "steel_wire", "look": ("tight", (80, 60, 110), (40, 30, 60), (10, 8, 16)), "info": "A heavy mesh of black glass wire."},
"""

MESHES = [
]

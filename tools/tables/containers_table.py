"""Items that keep items (bags, pouches, kits, lunch boxes; ContainerKit), one entry each: run tools/tables/gen_containers.py after
editing. One entry gives the item, its chest window (1-6 rows), art, crafting, JEI page and creative tab.

An entry is a dict:
  id          "lunch_tin"
  rows        1..6 rows of 9 slots
  art         (shape, body colour, trim colour): shapes: bag pouch box case tin roll
  craft       (pattern, key), e.g. (["LSL", "L L", "LLL"], {"L": "minecraft:leather", "S": "minecraft:string"})
  info        what it is for, in a sentence. Slots and behaviour are added to the JEI text by the generator
Optional:
  name        shown name (default: the id in words)
  holds       item ids and "#tags" it takes (the item tag containers/<id>); "food" among them: anything edible. Default: anything
  eats        True: using it while hungry eats the most filling food inside (sneak to open). Needs food in `holds`
  collects    True: matching items picked up go into it (one that takes anything: only what it already holds)
  refills     True: a held stack that runs out by use is refilled from it
  advancement (path, parent, title, description[, frame]), done on holding it

Example:
  {"id": "lunch_tin", "rows": 1, "art": ("tin", "8A97A8", "C8553D"), "holds": ["food"], "eats": True, "collects": True,
   "craft": (["III", "I I", "III"], {"I": "#c:ingots/iron"}), "info": "Keeps your meals together."},
"""

CONTAINERS = [
]

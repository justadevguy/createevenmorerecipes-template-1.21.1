"""
Trigger blocks, one entry each: run tools/tables/gen_triggers.py after editing. A block that does something when a player comes
near, uses it, powers it, breaks it, steps on it or shoots it: alarm bells, braziers, levers, puzzle stones, mortars, traps.
It writes the registration (GeneratedTriggers.java), box model, blockstate, loot, tags, text and JEI page. No Java.

  id, name, about     about: tooltip and JEI page
  boxes               the model: [((x1,y1,z1), (x2,y2,z2), texture)] in sixteenths, texture "minecraft:block/..." or ours.
                      on_boxes: the model while it is on (default: the same)
  when                ("near", range)  ("use",)  ("use", "item id" | "#item tag")  ("redstone",)  ("break",)  ("step",)  ("shot",)
  reach               how far "do" looks for players (default: the near range, or 6)
  do                  actions (tools/tables/acts.py) on those players, at the block
  delay, warn         seconds (may be a fraction) before "do", and actions that warn at once
  cooldown            seconds before it can go off again (default 1)
  once                stays on, never goes off again
  resets              seconds after which an "on" block turns off again
  group, done         reach, actions: once every block of this id within reach is on, "done" runs (levers)
  sequence, wrong     True: they must be set off in the order of their block state "order" 1-4; a wrong one resets them all and
                      runs "wrong" (needs group; a layout sets it: "createevenmorerecipes:<id>[order=2]")
  call                {"mobs": [ids], "each": 2, "alive": 4, "budget": 8, "refill": 1800}: calls them near the block; an emptied
                      one is quiet for "refill" seconds. A layout's b.trigger(..., mobs=[...]) overrides "mobs"
  shell               (radius, damage): marks where the nearest player stands, a shell lands after "delay"
  consume             True: a "use" item is used up (durability for tools)
  light               light level while on
  sound               block sound: "stone" (default), "wood", "metal", "copper", "glass", "anvil"
  strength            (hardness, blast resistance); default (50, 1200): for ruins. breakable True also drops itself
  craft               (pattern, key) as in gear_table.py

A structure layout places one with b.trigger(x, y, z, id, order=1, mobs=[...]).

Example:
  {"id": "watch_gong", "name": "Watch Gong", "about": "Rings soldiers out while players are near. Break it to stop them.",
   "boxes": [((2, 0, 7), (4, 16, 9), "minecraft:block/spruce_log"), ((12, 0, 7), (14, 16, 9), "minecraft:block/spruce_log"),
             ((4, 3, 7), (12, 13, 9), "minecraft:block/gold_block")],
   "when": ("near", 16), "cooldown": 15, "do": [("sound", "minecraft:block.bell.use", 4.0, 0.6)],
   "call": {"mobs": ["createevenmorerecipes:legion_marksman"], "each": 2, "alive": 4, "budget": 8, "refill": 1800},
   "sound": "metal"},
"""

TRIGGERS = [
    # Evoker's Court chat 1
    {"id": "magisters_lectern", "name": "Magister's Lectern",
     "about": "Lay a Magister's Writ on it to call the Court Magister. Make room first.",
     "boxes": [((2, 0, 2), (14, 3, 14), "minecraft:block/polished_blackstone"), ((6, 3, 6), (10, 12, 10), "minecraft:block/dark_oak_log"),
               ((1, 12, 3), (15, 15, 13), "minecraft:block/crying_obsidian")],
     "when": ("use", "createevenmorerecipes:magister_writ"), "consume": True, "cooldown": 30, "reach": 16, "delay": 3,
     "warn": [("say", "Something answers the writ..."), ("sound", "minecraft:entity.evoker.prepare_summon", 2.0, 0.6),
              ("particles", "minecraft:witch", 60)],
     "do": [("summon", "createevenmorerecipes:court_magister", 1)], "breakable": True, "strength": (3, 6), "light": 7,
     "craft": ([" C ", "PFP", "SSS"], {"C": "minecraft:crying_obsidian", "P": "minecraft:paper", "F": "fire_mechanism",
                                       "S": "minecraft:polished_blackstone"})},
    # War Ruins III chat 2: what the Mine Layer leaves behind
    {"id": "legion_mine", "name": "Legion Mine", "about": "A live mine. Sneak over it, or break it.",
     "boxes": [((4, 0, 4), (12, 2, 12), "minecraft:block/polished_blackstone"), ((6, 2, 6), (10, 3, 10), "minecraft:block/redstone_block")],
     "when": ("step",), "reach": 3, "strength": (0.5, 0.5), "sound": "metal", "once": True,
     "do": [("explode", 1.2), ("blocks", "createevenmorerecipes:legion_mine", "minecraft:air", 0)]},
]

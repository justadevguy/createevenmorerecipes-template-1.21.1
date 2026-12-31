"""
Wave and trial events, one entry each: run tools/tables/gen_events.py after editing. An entry is a block; right-click it and it
fights what the line says, around itself. No Java (eventkit/EventBlockEntity). Put the block in a structure layout with
b.put(x, y, z, "createevenmorerecipes:<id>") (or "event" of prefabs.py), or craft it. Village sieges: sieges_table.py.

  id, name, about   the block; `about` is its tooltip and JEI page
  waves             [[(entity id, how many), ...], ...]: ids are full; ours are lines of enemies_table.py
  reward            [(item, min, max) | (item, min, max, chance)]: won once, popped at the block
  goal              left out: beat every wave
                    ("hold", seconds)     the waves loop; live that long
                    ("defend", health)    mobs go for the block; each near it takes 1 health twice a second
                    "endless"             waves loop, +25% each turn; ends when nobody is left (see "milestones")
  per_player        True: the reward goes to every player near, not onto the floor
  milestones        (every N rounds, reward list): paid to each player near ("endless")
  champion          (every Nth wave, health x, damage x): the wave's first mob, glowing, with all the affixes
  affixes           ([effect ids], every N rounds one more, at most 3): permanent effects on the mobs
  pacts             [(item, {"rolls": 1, "health": 0.5, "damage": 0.25, "do": [actions]})]: used on the block before the
                    start; mobs gain that share of health and damage, the actions run on the players each wave, extra rolls
  start wave win lose   action lists (tools/tables/acts.py), at the block on the players near ("drop", "explode", "summon",
                    ("blocks", ...) for a tide, ("advancement", "tree/id") on a win)
  key               item the block takes to start (handed back if the fight is left)
  bar "red"  reach 32 (who counts)  spawn (6, 12) (how far out mobs appear)  rest 30 (minutes after a win)
  break_ 3 (seconds between waves)  scale 0.0 (share of a wave added for each player after the first)
  look              {"boxes": [((x1,y1,z1), (x2,y2,z2), texture)], "art": {...}} as in triggers_table.py; left out: a plinth
  craft             (pattern, key) as in gear_table.py; left out: not craftable and unbreakable (found in a structure)
Example:
  {"id": "ash_beacon", "name": "Ash Beacon", "about": "Hold the beacon against the dead.", "goal": ("defend", 60),
   "waves": [[("minecraft:zombie", 4)], [("minecraft:husk", 3), ("minecraft:skeleton", 2)]], "bar": "yellow",
   "reward": [("minecraft:emerald", 4, 8), ("minecraft:golden_apple", 1, 1, 0.5)]},
"""

EVENTS = [
    # Trial Chambers IV chat 2
    {"id": "overheat_boiler", "name": "Overheating Boiler", "bar": "red", "reach": 24, "spawn": (3, 8), "goal": ("hold", 90),
     "per_player": True,
     "about": "Right-click to start the furnaces. Hold the hall for 90 seconds against the foundry's folk and its bursts of heat.",
     "waves": [[("createevenmorerecipes:cinder_husk", 3)], [("createevenmorerecipes:soot_weaver", 2), ("minecraft:blaze", 1)],
               [("createevenmorerecipes:forge_sentry", 2), ("createevenmorerecipes:ember_breeze", 1)]],
     "reward": [("createevenmorerecipes:furnace_key_shard", 1, 2), ("minecraft:emerald", 4, 10), ("minecraft:experience_bottle", 4, 8),
                ("minecraft:golden_apple", 1, 1, 0.5), ("createevenmorerecipes:overheat_trophy", 1, 1)],
     "start": [("say", "The boiler starts to rattle: hold the hall"), ("sound", "minecraft:block.blastfurnace.fire_crackle", 2.0, 0.6),
               ("blocks", "minecraft:gilded_blackstone", "minecraft:magma_block", 9)],
     "wave": [("damage", 2), ("say", "A burst of heat!"), ("sound", "minecraft:item.firecharge.use", 1.5, 0.6),
              ("particles", "minecraft:flame", 20)],
     "win": [("say", "The boiler cools"), ("sound", "minecraft:block.fire.extinguish", 2.0, 0.8),
             ("blocks", "minecraft:magma_block", "minecraft:gilded_blackstone", 9)],
     "lose": [("blocks", "minecraft:magma_block", "minecraft:gilded_blackstone", 9)],
     "look": {"boxes": [((2, 0, 2), (14, 4, 14), "minecraft:block/polished_blackstone_bricks"),
                        ((4, 4, 4), (12, 12, 12), "minecraft:block/copper_block"),
                        ((6, 12, 6), (10, 16, 10), "minecraft:block/magma")]}},
]

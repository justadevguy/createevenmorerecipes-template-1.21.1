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
    # Dread Trials III chat 1
    {"id": "rift_tear", "name": "Rift Tear", "about": "A wound in the air. Right-click it and hold out until it closes.",
     "goal": ("hold", 90), "bar": "purple", "rest": 45, "reach": 32, "scale": 0.4,
     "look": {"boxes": [((3, 0, 3), (13, 2, 13), "minecraft:block/crying_obsidian"), ((6, 2, 7), (10, 14, 9), "minecraft:block/purpur_pillar"),
                        ((7, 4, 5), (9, 11, 11), "minecraft:block/amethyst_block")]},
     "waves": [[("createevenmorerecipes:dread_hound", 2), ("createevenmorerecipes:dread_sapper", 1)],
               [("createevenmorerecipes:dread_howler", 1), ("createevenmorerecipes:dread_hound", 3)],
               [("createevenmorerecipes:dread_priest", 1), ("createevenmorerecipes:dread_sapper", 2), ("minecraft:husk", 2)]],
     "start": [("say", "The tear screams open. Hold your ground!"), ("sound", "minecraft:entity.wither.spawn", 0.8, 0.7),
               ("particles", "minecraft:witch", 80)],
     "win": [("say", "The tear closes."), ("advancement", "dread/tear")],
     "reward": [("createevenmorerecipes:dread_splinter", 4, 8), ("minecraft:emerald", 6, 12), ("minecraft:experience_bottle", 4, 8),
                ("createevenmorerecipes:howler_horn", 1, 1, 0.35)]},
    {"id": "dread_beacon", "name": "Dread Beacon", "about": "Calls the Dread to where you set it. Right-click and defend it.",
     "goal": ("defend", 90), "bar": "red", "rest": 30, "reach": 32, "scale": 0.4, "spawn": (10, 18),
     "look": {"boxes": [((2, 0, 2), (14, 3, 14), "minecraft:block/polished_blackstone"), ((5, 3, 5), (11, 11, 11), "minecraft:block/crying_obsidian"),
                        ((6, 11, 6), (10, 15, 10), "minecraft:block/amethyst_block")]},
     "waves": [[("createevenmorerecipes:dread_hound", 3), ("minecraft:husk", 2)],
               [("createevenmorerecipes:dread_sapper", 2), ("createevenmorerecipes:dread_howler", 1), ("minecraft:skeleton", 2)],
               [("createevenmorerecipes:dread_priest", 2), ("createevenmorerecipes:dread_hound", 3), ("createevenmorerecipes:dread_brute", 1)],
               [("createevenmorerecipes:dread_siege_brute", 1), ("createevenmorerecipes:dread_howler", 2)]],
     "start": [("say", "The beacon burns. Something has seen it."), ("sound", "minecraft:entity.wither.spawn", 0.8, 0.5)],
     "win": [("say", "The beacon holds. The Dread draws back."), ("advancement", "dread/beacon")],
     "lose": [("say", "The beacon gutters out.")],
     "reward": [("createevenmorerecipes:dread_splinter", 6, 10), ("minecraft:emerald", 12, 24), ("minecraft:experience_bottle", 8, 16),
                ("minecraft:golden_apple", 2, 4), ("createevenmorerecipes:hollow_idol", 1, 1, 0.25)],
     "craft": ([" S ", "CNC", "BBB"], {"S": "dread_splinter", "C": "minecraft:crying_obsidian", "N": "minecraft:note_block",
                                       "B": "minecraft:polished_blackstone"})},
]

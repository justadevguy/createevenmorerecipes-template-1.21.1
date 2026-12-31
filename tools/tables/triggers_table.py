"""
Trigger blocks, one entry each: run tools/tables/gen_triggers.py after editing. A block that does something when a player comes
near, uses it, powers it, breaks it, steps on it or shoots it: alarm bells, braziers, levers, puzzle stones, mortars, traps.
It writes the registration (GeneratedTriggers.java), box model, its own textures, blockstate, loot, tags, text
and JEI page. No Java. Mines, wire, tank traps and charges to defend are entries too.

  id, name, about     about: tooltip and JEI page
  boxes               the model: [((x1,y1,z1), (x2,y2,z2), texture)] in sixteenths, texture "minecraft:block/..." or ours.
                      on_boxes: the model while it is on (default: the same)
  art                 own textures (blockart.py): {name: paint}, used as "art:name"
  cross               instead of boxes: an X-shaped model like a plant or wire, its texture ("art:name")
  facing              True: it turns to face whoever places it (boxes are drawn facing north)
  collide             "solid" (default), "none" (walk through; default of "touch") or "tall" (too high to step or path over)
  who                 whom near / step / touch notice and "do" lands on: "player" (default), "enemy" (hostile mobs), "any"
  slow                0 to 1: those "who" inside it move at that share of their speed (wire, tar)
  wears               with delay (the time to hold out): that many hits of hostile mobs within 3 blocks, one each per second,
                      wreck it first: it breaks and "wrong" runs. "call" sends its mobs during the wait
  when                ("near", range)  ("use",)  ("use", "item id" | "#item tag")  ("redstone",)  ("break",)  ("step",)  ("shot",)  ("touch",)
                      touch: someone "who" is inside it (give "do" a ("near", r, [...]) for a burst)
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
    # Evoker's Court chat 2: rite altars, the Hex Library's runes, vex cages and bone piles
    {"id": "rite_altar", "name": "Rite Altar",
     "about": "Strengthens the Court's people near it while you are about. Break it to end the rite.",
     "boxes": [((1, 0, 1), (15, 4, 15), "minecraft:block/polished_blackstone"), ((4, 4, 4), (12, 10, 12), "minecraft:block/crying_obsidian"),
               ((2, 10, 2), (14, 13, 14), "minecraft:block/chiseled_polished_blackstone"), ((6, 13, 6), (10, 16, 10), "minecraft:block/amethyst_block")],
     "when": ("near", 20), "cooldown": 4, "strength": (6, 8), "light": 10,
     "do": [("allies", "#createevenmorerecipes:court", "minecraft:strength", 6, 0, 16),
            ("allies", "#createevenmorerecipes:court", "minecraft:resistance", 6, 0, 16),
            ("particles", "minecraft:witch", 12)]},
    {"id": "hex_rune", "name": "Hex Rune",
     "about": "Wake the runes in the order of their candles, one to four. A wrong one wakes the wardens.",
     "boxes": [((3, 0, 3), (13, 3, 13), "minecraft:block/polished_blackstone"), ((5, 3, 5), (11, 11, 11), "minecraft:block/chiseled_deepslate")],
     "on_boxes": [((3, 0, 3), (13, 3, 13), "minecraft:block/polished_blackstone"), ((5, 3, 5), (11, 11, 11), "minecraft:block/crying_obsidian")],
     "when": ("use",), "group": 12, "sequence": True, "reach": 14,
     "wrong": [("say", "The runes reject you"), ("sound", "minecraft:entity.evoker.prepare_attack"), ("summon", "minecraft:vex", 2)],
     "do": [("sound", "minecraft:block.enchantment_table.use", 1.0, 0.7)],
     "done": [("say", "The library gives way"), ("sound", "minecraft:block.iron_door.open", 2.0, 0.6),
              ("blocks", "minecraft:dark_oak_fence", "minecraft:air", 16)]},
    {"id": "vex_latch", "name": "Vex Latch", "about": "Opens the vex cages when you come close.",
     "boxes": [((6, 0, 6), (10, 8, 10), "minecraft:block/polished_blackstone")],
     "when": ("near", 4), "once": True, "sound": "metal",
     "do": [("sound", "minecraft:entity.vex.charge", 1.5, 0.8), ("summon", "minecraft:vex", 3)]},
    {"id": "bone_pile", "name": "Bone Pile", "about": "Something under it wakes when trodden on.",
     "boxes": [((1, 0, 1), (15, 3, 15), "minecraft:block/bone_block_side")],
     "when": ("step",), "once": True,
     "do": [("sound", "minecraft:entity.skeleton.death", 1.0, 0.5), ("particles", "minecraft:poof", 20),
            ("summon", "createevenmorerecipes:dug_up_soldier", 2)]},
    # Evoker's Court chat 3: the Manor's cells
    {"id": "captive_latch", "name": "Captive Latch", "about": "Opens the cell and frees the villager inside.",
     "boxes": [((5, 0, 5), (11, 2, 11), "minecraft:block/polished_blackstone"), ((7, 2, 7), (9, 9, 9), "minecraft:block/iron_block")],
     "on_boxes": [((5, 0, 5), (11, 2, 11), "minecraft:block/polished_blackstone"), ((7, 2, 7), (9, 4, 9), "minecraft:block/iron_block")],
     "when": ("use",), "once": True, "reach": 8, "sound": "metal",
     "do": [("sound", "minecraft:block.iron_door.open", 1.0, 1.0), ("blocks", "minecraft:iron_bars", "minecraft:air", 2),
            ("say", "The bars swing open"), ("summon", "minecraft:villager", 1), ("advancement", "court/liberator")]},
    {"id": "allay_latch", "name": "Allay Latch", "about": "Opens the cage and frees the allay inside.",
     "boxes": [((5, 0, 5), (11, 2, 11), "minecraft:block/polished_blackstone"), ((7, 2, 7), (9, 9, 9), "minecraft:block/iron_block")],
     "on_boxes": [((5, 0, 5), (11, 2, 11), "minecraft:block/polished_blackstone"), ((7, 2, 7), (9, 4, 9), "minecraft:block/iron_block")],
     "when": ("use",), "once": True, "reach": 8, "sound": "metal",
     "do": [("sound", "minecraft:block.iron_door.open", 1.0, 1.0), ("blocks", "minecraft:iron_bars", "minecraft:air", 2),
            ("say", "The bars swing open"), ("summon", "minecraft:allay", 1), ("advancement", "court/liberator")]},
    # War Ruins IV chat 1
    {"id": "placed_breaching_charge", "name": "Placed Breaching Charge",
     "about": "A charge set on the floor. It goes off when a hostile mob comes close, stunning them, and hurts no player.",
     "boxes": [((4, 0, 4), (12, 4, 12), "minecraft:block/blackstone"), ((6, 4, 6), (10, 6, 10), "minecraft:block/redstone_block")],
     "collide": "none", "who": "enemy", "when": ("near", 3), "delay": 0.5, "once": True,
     "warn": [("sound", "minecraft:block.tripwire.click_on", 1.0, 1.4)],
     "do": [("near", 4, [("damage", 16, "explosion"), ("effect", "minecraft:slowness", 5, 4), ("effect", "minecraft:weakness", 6, 1)]),
            ("particles", "minecraft:explosion", 8), ("sound", "minecraft:entity.generic.explode", 1.2, 1.2),
            ("blocks", "createevenmorerecipes:placed_breaching_charge", "minecraft:air", 0)],
     "breakable": True, "strength": (1, 2), "sound": "metal",
     "craft": ([" B ", " R "], {"B": "breaching_charge", "R": "minecraft:redstone"})},
    # Village Siege chat 1
    {"id": "village_alarm_bell", "name": "Village Alarm Bell",
     "about": "Stand by it during a village siege and it rings out which side the next wave comes from.",
     "boxes": [((2, 0, 7), (4, 14, 9), "minecraft:block/spruce_log"), ((12, 0, 7), (14, 14, 9), "minecraft:block/spruce_log"),
               ((2, 14, 7), (14, 16, 9), "minecraft:block/spruce_planks"), ((5, 6, 5), (11, 12, 11), "minecraft:block/gold_block"),
               ((4, 5, 4), (12, 7, 12), "minecraft:block/gold_block"), ((7, 12, 7), (9, 14, 9), "minecraft:block/iron_block")],
     "when": ("near", 8), "cooldown": 6, "resets": 2, "do": [("siege_warning",)], "facing": True, "breakable": True,
     "strength": (3, 6), "sound": "metal",
     "craft": ([" G ", "WFW", "W W"], {"G": "minecraft:gold_ingot", "F": "fire_mechanism", "W": "#minecraft:logs"})},
    # Village Siege chat 2: the war camps
    {"id": "captain_standard", "name": "Captain's Standard",
     "about": "Stands in a warband camp. Pull it down and the Camp Captain comes for you. Make room first.",
     "boxes": [((6, 0, 6), (10, 2, 10), "minecraft:block/spruce_planks"), ((7, 2, 7), (9, 16, 9), "minecraft:block/stripped_spruce_log"),
               ((3, 9, 7), (13, 15, 9), "minecraft:block/red_wool")],
     "on_boxes": [((6, 0, 6), (10, 2, 10), "minecraft:block/spruce_planks"), ((7, 2, 7), (9, 8, 9), "minecraft:block/stripped_spruce_log")],
     "when": ("use",), "once": True, "reach": 16, "delay": 2,
     "warn": [("say", "The captain is coming!"), ("sound", "minecraft:entity.pillager.celebrate", 2.0, 0.7)],
     "do": [("summon", "createevenmorerecipes:warband_captain", 1)]},
    {"id": "war_table", "name": "War Table", "about": "The camp's plans. Use it for a map to another war camp.",
     "boxes": [((1, 0, 1), (3, 10, 3), "minecraft:block/spruce_log"), ((13, 0, 1), (15, 10, 3), "minecraft:block/spruce_log"),
               ((1, 0, 13), (3, 10, 15), "minecraft:block/spruce_log"), ((13, 0, 13), (15, 10, 15), "minecraft:block/spruce_log"),
               ((0, 10, 0), (16, 12, 16), "minecraft:block/spruce_planks"), ((2, 12, 3), (14, 13, 13), "minecraft:block/cartography_table_top")],
     "when": ("use",), "cooldown": 600, "reach": 8,
     "do": [("say", "You copy the camp's plans"), ("sound", "minecraft:ui.cartography_table.take_result", 1.0, 1.0),
            ("loot", "createevenmorerecipes:ruins/camp_map")]},
    {"id": "prisoner_latch", "name": "Prisoner Latch",
     "about": "Opens a camp cage. The freed villager spreads the word, and villagers trade with you at a discount for a while.",
     "boxes": [((5, 0, 5), (11, 2, 11), "minecraft:block/spruce_planks"), ((7, 2, 7), (9, 9, 9), "minecraft:block/iron_block")],
     "on_boxes": [((5, 0, 5), (11, 2, 11), "minecraft:block/spruce_planks"), ((7, 2, 7), (9, 4, 9), "minecraft:block/iron_block")],
     "when": ("use",), "once": True, "reach": 8, "sound": "metal",
     "do": [("sound", "minecraft:block.iron_door.open", 1.0, 1.0), ("blocks", "minecraft:iron_bars", "minecraft:air", 2),
            ("say", "You free a prisoner"), ("summon", "minecraft:villager", 1),
            ("effect", "minecraft:hero_of_the_village", 600, 0), ("advancement", "village_siege/liberator")]},
    # Drowned Vaults chat 1: tide levers, sluice seals, the vent lever and the tide traps
    {"id": "tide_flood_lever", "name": "Tide Flood Lever", "about": "Lets the tide into the basin beside it.",
     "boxes": [((4, 0, 4), (12, 3, 12), "minecraft:block/dark_prismarine"), ((7, 3, 7), (9, 13, 9), "minecraft:block/iron_block"),
               ((6, 13, 6), (10, 16, 10), "minecraft:block/prismarine_bricks")],
     "when": ("use",), "cooldown": 5, "sound": "metal",
     "do": [("sound", "minecraft:block.iron_trapdoor.open", 2.0, 0.6), ("say", "The tide comes in"),
            ("blocks", "minecraft:light", "minecraft:water", 5)]},
    {"id": "tide_drain_lever", "name": "Tide Drain Lever", "about": "Draws the water out of the basin beside it.",
     "boxes": [((4, 0, 4), (12, 3, 12), "minecraft:block/dark_prismarine"), ((7, 3, 7), (9, 13, 9), "minecraft:block/iron_block"),
               ((6, 13, 6), (10, 16, 10), "minecraft:block/oxidized_cut_copper")],
     "when": ("use",), "cooldown": 5, "sound": "metal",
     "do": [("sound", "minecraft:item.bucket.empty", 2.0, 0.5), ("say", "The water drains away"),
            ("blocks", "minecraft:water", "minecraft:light", 5)]},
    {"id": "strongroom_lever", "name": "Strongroom Lever", "about": "Drains the strongroom and lets its sluice seals fall.",
     "boxes": [((4, 0, 4), (12, 3, 12), "minecraft:block/dark_prismarine"), ((7, 3, 7), (9, 13, 9), "minecraft:block/iron_block"),
               ((6, 13, 6), (10, 16, 10), "minecraft:block/gold_block")],
     "when": ("use",), "once": True, "sound": "metal",
     "do": [("sound", "minecraft:block.iron_door.open", 2.0, 0.5), ("say", "The seals fall and the water drains"),
            ("blocks", "createevenmorerecipes:sluice_seal", "minecraft:air", 10), ("blocks", "minecraft:water", "minecraft:light", 5)]},
    {"id": "pump_crank", "name": "Pump Crank", "about": "Restarts a pump. With every pump near running, the water drains away.",
     "boxes": [((4, 0, 4), (12, 3, 12), "minecraft:block/dark_prismarine"), ((7, 3, 7), (9, 11, 9), "minecraft:block/iron_block"),
               ((3, 11, 7), (13, 13, 9), "minecraft:block/oxidized_cut_copper")],
     "when": ("use",), "group": 20, "once": True, "sound": "metal",
     "do": [("sound", "minecraft:block.piston.extend", 1.5, 0.5), ("say", "A pump thumps back to life")],
     "done": [("say", "The pumps roar: the water drains and the seals fall"), ("sound", "minecraft:block.iron_door.open", 2.0, 0.5),
              ("blocks", "createevenmorerecipes:sluice_seal", "minecraft:air", 16), ("blocks", "minecraft:water", "minecraft:light", 5)]},
    {"id": "sluice_latch", "name": "Sluice Latch", "about": "Opens the grates near it.",
     "boxes": [((5, 0, 5), (11, 3, 11), "minecraft:block/dark_prismarine"), ((7, 3, 7), (9, 9, 9), "minecraft:block/iron_block")],
     "when": ("use",), "once": True, "sound": "metal",
     "do": [("sound", "minecraft:block.iron_door.open", 2.0, 0.6), ("say", "A grate swings open above"),
            ("blocks", "minecraft:iron_bars", "minecraft:air", 6)]},
    {"id": "tide_valve", "name": "Tide Valve", "about": "Fills its gauge. Open them from the lowest gold mark to the highest.",
     "boxes": [((6, 0, 6), (10, 6, 10), "minecraft:block/iron_block"), ((4, 6, 4), (12, 9, 12), "minecraft:block/oxidized_cut_copper"),
               ((7, 9, 7), (9, 13, 9), "minecraft:block/gold_block")],
     "when": ("use",), "group": 20, "sequence": True, "cooldown": 1, "sound": "metal",
     "do": [("sound", "minecraft:item.bucket.fill", 1.0, 0.8), ("blocks", "minecraft:light", "minecraft:water", 3)],
     "wrong": [("say", "The valves slam shut and the gauges empty"), ("sound", "minecraft:block.anvil.land", 1.0, 0.6),
               ("blocks", "minecraft:water", "minecraft:light", 20)],
     "done": [("say", "The water stands at every mark: the seals fall"), ("sound", "minecraft:block.iron_door.open", 2.0, 0.5),
              ("blocks", "createevenmorerecipes:sluice_seal", "minecraft:air", 14)]},
    {"id": "vent_lever", "name": "Vent Lever", "about": "Lights the bubble vents: their columns give breath to a diver.",
     "boxes": [((5, 0, 5), (11, 3, 11), "minecraft:block/dark_prismarine"), ((7, 3, 7), (9, 11, 9), "minecraft:block/iron_block"),
               ((6, 11, 6), (10, 14, 10), "minecraft:block/sea_lantern")],
     "when": ("use",), "once": True, "sound": "metal", "light": 7,
     "do": [("sound", "minecraft:block.bubble_column.upwards_ambient", 2.0, 1.0), ("say", "The vents wake"),
            ("blocks", "createevenmorerecipes:capped_vent", "minecraft:soul_sand", 12)]},
    {"id": "sluice_seal", "name": "Sluice Seal", "about": "Riveted shut. It only falls when the room is drained.",
     "boxes": [((0, 0, 0), (16, 16, 16), "minecraft:block/dark_prismarine")], "when": ("redstone",), "sound": "metal",
     "do": [("sound", "minecraft:block.iron_door.close", 1.0, 0.5)]},
    {"id": "snapping_clam", "name": "Snapping Clam", "about": "Snaps shut on whoever swims into it.",
     "boxes": [((2, 0, 2), (14, 3, 14), "minecraft:block/dead_brain_coral_block"), ((5, 3, 5), (11, 5, 11), "minecraft:block/sea_lantern"),
               ((2, 5, 10), (14, 10, 14), "minecraft:block/dead_brain_coral_block")],
     "when": ("touch",), "cooldown": 3, "strength": (3, 6),
     "do": [("sound", "minecraft:block.iron_trapdoor.close", 1.5, 0.6), ("damage", 6), ("effect", "minecraft:slowness", 4, 4)]},
    {"id": "depth_charge", "name": "Depth Charge", "about": "Goes off when you swim close. Keep your distance, or break it.",
     "boxes": [((4, 4, 4), (12, 12, 12), "minecraft:block/polished_blackstone"), ((7, 12, 7), (9, 15, 9), "minecraft:block/redstone_block"),
               ((7, 0, 7), (9, 4, 9), "minecraft:block/iron_block")],
     "when": ("near", 3), "reach": 4, "delay": 1.5, "strength": (0.5, 0.5), "sound": "metal", "once": True,
     "warn": [("sound", "minecraft:block.note_block.pling", 2.0, 2.0)],
     "do": [("explode", 2.0), ("blocks", "createevenmorerecipes:depth_charge", "minecraft:water", 0)]},
    # Dread Trials II chat 2: the Spire's puzzle floor
    {"id": "dread_rune", "name": "Dread Rune", "about": "Wake the four runes in order: the lanterns beside each count it. A wrong one wakes what sleeps.",
     "boxes": [((3, 0, 3), (13, 4, 13), "minecraft:block/polished_blackstone"), ((5, 4, 5), (11, 12, 11), "minecraft:block/amethyst_block")],
     "on_boxes": [((3, 0, 3), (13, 4, 13), "minecraft:block/polished_blackstone"), ((5, 4, 5), (11, 12, 11), "minecraft:block/crying_obsidian")],
     "when": ("use",), "group": 16, "sequence": True, "reach": 16, "light": 7,
     "wrong": [("say", "The runes reject you"), ("sound", "minecraft:entity.evoker.prepare_attack"),
               ("summon", "createevenmorerecipes:dread_stalker", 2)],
     "do": [("sound", "minecraft:block.enchantment_table.use", 1.0, 0.7)],
     "done": [("say", "The stair is open"), ("sound", "minecraft:block.iron_door.open", 2.0, 0.6),
              ("blocks", "createevenmorerecipes:dread_grate", "minecraft:air", 16)]},
    # War Ruins IV chat 2: rockfall in the Legion's tunnels
    {"id": "cracked_prop", "name": "Cracked Prop", "about": "The roof above it is loose. Come near and rock falls where you stand.",
     "boxes": [((5, 0, 5), (11, 7, 11), "minecraft:block/stripped_spruce_log"), ((6, 7, 7), (12, 14, 13), "minecraft:block/stripped_spruce_log"),
               ((3, 14, 3), (13, 16, 13), "minecraft:block/cobblestone")],
     "when": ("near", 3), "delay": 1.5, "cooldown": 10, "shell": (2.5, 8), "sound": "wood", "strength": (2, 3),
     "warn": [("sound", "minecraft:block.gravel.break", 2.0, 0.5), ("particles", "minecraft:dust_plume", 40)],
     "do": [("sound", "minecraft:block.gravel.fall", 2.0, 0.6)]},

    # Village Siege chat 3
    {"id": "caltrop_strip", "name": "Caltrop Strip", "about": "Iron spikes on the ground. Hostile mobs that walk in are slowed and cut; players pass.",
     "boxes": [((x, 0, z), (x + 2, 1, z + 2), "minecraft:block/iron_block") for x, z in ((2, 2), (11, 4), (6, 9), (12, 12), (2, 12))]
              + [((x, 1, z), (x + 1, 4, z + 1), "minecraft:block/netherite_block") for x, z in ((2, 2), (12, 5), (7, 9), (12, 13), (3, 12))],
     "when": ("touch",), "who": "enemy", "reach": 1, "slow": 0.5, "cooldown": 1, "strength": (0.8, 1.0), "breakable": True, "sound": "metal",
     "do": [("damage", 2, "owner"), ("effect", "minecraft:slowness", 2, 1)],
     "craft": (["N N", " F ", "N N"], {"N": "minecraft:iron_ingot", "F": "fire_mechanism"}, 12)},
    # Dread Trials II chat 3
    {"id": "warlord_echo", "name": "Warlord Echo",
     "about": "Set it down in open ground and use it: it calls the Dread version of its boss. It is used up.",
     "boxes": [((2, 0, 2), (14, 3, 14), "minecraft:block/polished_blackstone"),
               ((5, 3, 5), (11, 11, 11), "minecraft:block/crying_obsidian"),
               ((6, 11, 6), (10, 14, 10), "minecraft:block/gold_block")],
     "when": ("use",), "once": True, "reach": 24, "delay": 3, "sound": "stone", "strength": (2.0, 6.0),
     "warn": [("say", "The echo stirs..."), ("sound", "minecraft:entity.wither.spawn", 0.8, 0.6)],
     "do": [("particles", "minecraft:witch", 60), ("summon", "createevenmorerecipes:dread_warlord", 1)],
     "craft": ([" T ", "SKS", "BBB"], {"T": "warlord_sigil", "S": "dreadite_shard", "K": "dread_key", "B": "minecraft:polished_blackstone"})},
    {"id": "rimewarden_echo", "name": "Rimewarden Echo",
     "about": "Set it down in open ground and use it: it calls the Dread version of its boss. It is used up.",
     "boxes": [((2, 0, 2), (14, 3, 14), "minecraft:block/polished_blackstone"),
               ((5, 3, 5), (11, 11, 11), "minecraft:block/crying_obsidian"),
               ((6, 11, 6), (10, 14, 10), "minecraft:block/packed_ice")],
     "when": ("use",), "once": True, "reach": 24, "delay": 3, "sound": "stone", "strength": (2.0, 6.0),
     "warn": [("say", "The echo stirs..."), ("sound", "minecraft:entity.wither.spawn", 0.8, 0.6)],
     "do": [("particles", "minecraft:witch", 60), ("summon", "createevenmorerecipes:dread_rimewarden", 1)],
     "craft": ([" T ", "SKS", "BBB"], {"T": "rimewarden_core", "S": "dreadite_shard", "K": "dread_key", "B": "minecraft:polished_blackstone"})},
    {"id": "arch_echo", "name": "Arch Echo",
     "about": "Set it down in open ground and use it: it calls the Dread version of its boss. It is used up.",
     "boxes": [((2, 0, 2), (14, 3, 14), "minecraft:block/polished_blackstone"),
               ((5, 3, 5), (11, 11, 11), "minecraft:block/crying_obsidian"),
               ((6, 11, 6), (10, 14, 10), "minecraft:block/amethyst_block")],
     "when": ("use",), "once": True, "reach": 24, "delay": 3, "sound": "stone", "strength": (2.0, 6.0),
     "warn": [("say", "The echo stirs..."), ("sound", "minecraft:entity.wither.spawn", 0.8, 0.6)],
     "do": [("particles", "minecraft:witch", 60), ("summon", "createevenmorerecipes:dread_archevoker", 1)],
     "craft": ([" T ", "SKS", "BBB"], {"T": "arch_sigil", "S": "dreadite_shard", "K": "dread_key", "B": "minecraft:polished_blackstone"})},
    {"id": "rift_vent", "name": "Rift Vent", "about": "A crack in the Rift that breathes wither when you come near.",
     "boxes": [((2, 0, 2), (14, 2, 14), "minecraft:block/soul_soil"), ((6, 2, 6), (10, 3, 10), "minecraft:block/sculk")],
     "when": ("near", 2), "cooldown": 8, "sound": "stone",
     "warn": [("sound", "minecraft:block.fire.extinguish", 1.0, 0.6), ("particles", "minecraft:smoke", 20)], "delay": 1,
     "do": [("cloud", "minecraft:wither", 2, 3)]},
    {"id": "rift_crust", "name": "Rift Crust", "about": "Cracked stone over the chasm. It gives way a moment after a foot lands on it.",
     "boxes": [((0, 0, 0), (16, 16, 16), "minecraft:block/cracked_deepslate_bricks")],
     "when": ("step",), "once": True, "delay": 0.7, "sound": "stone", "strength": (1.5, 6.0),
     "warn": [("sound", "minecraft:block.deepslate.break", 1.0, 0.5)],
     "do": [("blocks", "createevenmorerecipes:rift_crust", "minecraft:air", 1)]},
    # Village Siege chat 4
    {"id": "warlord_gong", "name": "Warlord's Gong", "about": "Stands in a warband stronghold. Strike it and the Warlord answers. Once only.",
     "boxes": [((1, 0, 6), (4, 16, 10), "minecraft:block/dark_oak_log"), ((12, 0, 6), (15, 16, 10), "minecraft:block/dark_oak_log"),
               ((4, 3, 7), (12, 13, 9), "minecraft:block/gold_block")],
     "when": ("use",), "once": True, "reach": 24, "delay": 3, "sound": "metal",
     "warn": [("say", "The Warlord is coming!"), ("sound", "minecraft:block.bell.use", 4.0, 0.5),
              ("sound", "minecraft:item.goat_horn.sound.0", 4.0, 0.6)],
     "do": [("summon", "createevenmorerecipes:warband_warlord", 1)]},
    {"id": "village_ward_banner", "name": "Banner of Protection",
     "about": "A village's thanks. Set it down: players, villagers and the town watch nearby take less harm.",
     "boxes": [((6, 0, 6), (10, 2, 10), "minecraft:block/spruce_planks"), ((7, 2, 7), (9, 16, 9), "minecraft:block/stripped_spruce_log"),
               ((3, 7, 7), (13, 15, 9), "minecraft:block/blue_wool")],
     "when": ("near", 10), "cooldown": 4, "resets": 3, "reach": 12, "strength": (1.0, 3.0), "breakable": True, "sound": "wood",
     "do": [("allies", "#createevenmorerecipes:town_folk", "minecraft:resistance", 6, 0, 12)]},
    # War Ruins V chat 1
    {"id": "barrage_balloon", "name": "Barrage Balloon", "about": "A tethered balloon: flyers that come within 10 blocks snag its cable, slow down and are thrown off their dive.",
     "art": {"cloth": (128, 132, 100), "cable": (60, 62, 68)},
     "boxes": [((2, 6, 2), (14, 16, 14), "art:cloth"), ((4, 4, 4), (12, 6, 12), "art:cloth"), ((7, 0, 7), (9, 4, 9), "art:cable")],
     "when": ("near", 10), "who": "enemy", "reach": 10, "cooldown": 0.5,
     "do": [("flyers", 10, [("effect", "minecraft:slowness", 3, 2), ("knock", "away", 0.8)])],
     "craft": (["VVV", "VCV", " H "], {"V": "war_canvas", "C": "combustion_mechanism", "H": "minecraft:chain"})},
]

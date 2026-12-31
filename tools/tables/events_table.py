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
                    ("protect", mob, count[, health x])  those mobs stand near the block; keep one alive through the waves
                    ("escort", mob, count, blocks[, health x])  they walk that far the way you face; waves loop; get one there
                    "endless"             waves loop, +25% each turn; ends when nobody is left (see "milestones")
  per_player        True: the reward goes to every player near, not onto the floor
  milestones        (every N rounds, reward list): paid to each player near ("endless")
  once              True: each milestone round pays each player only the first time they ever reach it; pacts add rolls
  champion          (every Nth wave, health x, damage x): the wave's first mob, glowing, with all the affixes
  affixes           ([effect ids], every N rounds one more, at most 3): permanent effects on the mobs
  pacts             [(item, {"rolls": 1, "health": 0.5, "damage": 0.25, "do": [actions]})]: used on the block before the
                    start; mobs gain that share of health and damage, the actions run on the players each wave, extra rolls
  start wave win lose   action lists (tools/tables/acts.py), at the block on the players near ("drop", "explode", "summon",
                    ("blocks", ...) for a tide, ("advancement", "tree/id") on a win)
  key               item the block takes to start (handed back if the fight is left)
  bar "red"  reach 32 (who counts)  spawn (6, 12) (how far out mobs appear)  rest 30 (minutes after a win, or an endless fight that beat a full round)
  break_ 3 (seconds between waves)  scale 0.0 (share of a wave added for each player after the first)
  look              {"boxes": [((x1,y1,z1), (x2,y2,z2), texture)], "art": {...}} as in triggers_table.py; left out: a plinth
  craft             (pattern, key) as in gear_table.py; left out: not craftable and unbreakable (found in a structure)
Example:
  {"id": "ash_beacon", "name": "Ash Beacon", "about": "Hold the beacon against the dead.", "goal": ("defend", 60),
   "waves": [[("minecraft:zombie", 4)], [("minecraft:husk", 3), ("minecraft:skeleton", 2)]], "bar": "yellow",
   "reward": [("minecraft:emerald", 4, 8), ("minecraft:golden_apple", 1, 1, 0.5)]},
"""

M = "createevenmorerecipes:"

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
    # Village Siege II chat 1: the occupied hamlets
    {"id": "hamlet_banner", "name": "Occupied Hamlet Banner", "about": "Right-click to raise the hamlet. Its three villagers stand by the banner: keep at least one alive through the warband.",
     "goal": ("protect", "minecraft:villager", 3, 3), "rest": 60, "bar": "green", "spawn": (9, 15),
     "waves": [[("minecraft:pillager", 4), (M + "warband_skirmisher", 1)], [(M + "warband_torchbearer", 2), ("minecraft:vindicator", 2), (M + "warband_hound", 2)],
               [(M + "warband_sergeant", 1), (M + "warband_shield_bearer", 2), ("minecraft:pillager", 3)]],
     "reward": [("minecraft:emerald", 8, 14), ("minecraft:bread", 4, 10), (M + "rally_flask", 1, 2), (M + "liberators_standard", 1, 1, 0.35)],
     "win": [("advancement", "village_siege/hamlet_freed"), ("sound", "minecraft:block.bell.use", 3.0, 1.0)],
     "look": {"boxes": [((6, 0, 6), (10, 16, 10), "minecraft:block/stripped_oak_log"), ((3, 8, 7), (13, 15, 9), "minecraft:block/green_wool")]}},
    {"id": "supply_caravan", "name": "Supply Caravan Post", "about": "Face the way the caravan should go and right-click. Stay near the trader for 48 blocks while raiders attack.",
     "goal": ("escort", "minecraft:wandering_trader", 1, 48, 4), "rest": 45, "bar": "yellow", "spawn": (8, 14),
     "waves": [[("minecraft:pillager", 3)], [(M + "warband_skirmisher", 2), (M + "warband_hound", 2)], [(M + "warband_torchbearer", 1), ("minecraft:vindicator", 2)]],
     "reward": [("minecraft:emerald", 6, 12), ("minecraft:cooked_beef", 3, 8), ("minecraft:arrow", 8, 24), (M + "field_dressing", 1, 2, 0.5)],
     "win": [("advancement", "village_siege/safe_passage")],
     "look": {"boxes": [((1, 2, 3), (15, 8, 13), "minecraft:block/barrel_side"), ((2, 8, 4), (14, 12, 12), "minecraft:block/white_wool"),
                        ((2, 0, 2), (5, 3, 4), "minecraft:block/spruce_planks"), ((11, 0, 12), (14, 3, 14), "minecraft:block/spruce_planks")]},
     "craft": ([" W ", "PFP", "L L"], {"W": "minecraft:white_wool", "P": "#minecraft:planks", "F": "fire_mechanism", "L": "#minecraft:logs"})},
    {"id": "baggage_train", "name": "Warband Baggage Train Marker", "about": "Right-click to ambush the warband's baggage train. Beat its escort to take the loot.",
     "rest": 45, "bar": "red", "spawn": (7, 13),
     "waves": [[(M + "warband_skirmisher", 2), ("minecraft:pillager", 3)], [(M + "warband_sergeant", 1), (M + "warband_shield_bearer", 2), (M + "warband_torchbearer", 1)]],
     "reward": [("minecraft:emerald", 6, 14), ("minecraft:cooked_porkchop", 3, 8), ("minecraft:gunpowder", 2, 6), (M + "rally_flask", 1, 1, 0.5)],
     "look": {"boxes": [((2, 0, 2), (14, 6, 14), "minecraft:block/barrel_side"), ((4, 6, 4), (12, 10, 12), "minecraft:block/hay_block_side"),
                        ((7, 10, 7), (9, 16, 9), "minecraft:block/red_wool")]},
     "craft": ([" R ", "PFP", " L "], {"R": "minecraft:red_wool", "P": "#minecraft:planks", "F": "fire_mechanism", "L": "#minecraft:logs"})},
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
    # Village Siege II chat 2: the gladiator pit
    {"id": "pit_gate", "name": "Gladiator Pit Gate", "about": "Right-click to open the pit. Keep a prisoner alive through the fights.",
     "goal": ("protect", "minecraft:villager", 3, 3), "rest": 60, "bar": "red", "spawn": (7, 11), "champion": (3, 3.0, 1.4),
     "waves": [[(M + "warband_hound", 3), ("minecraft:vindicator", 1)], [(M + "warband_shield_bearer", 2), (M + "warband_skirmisher", 3)],
               [("minecraft:vindicator", 1), (M + "warband_torchbearer", 2), (M + "warband_sergeant", 1)]],
     "reward": [(M + "pit_seal", 1, 1), ("minecraft:emerald", 8, 16), (M + "rally_flask", 1, 2), ("minecraft:golden_apple", 1, 2, 0.6)],
     "win": [("advancement", "village_siege/pit_cleared"), ("sound", "minecraft:block.bell.use", 3.0, 0.8)],
     "look": {"boxes": [((1, 0, 7), (3, 16, 9), "minecraft:block/iron_block"), ((13, 0, 7), (15, 16, 9), "minecraft:block/iron_block"),
                        ((3, 13, 7), (13, 16, 9), "minecraft:block/polished_blackstone"), ((5, 0, 7), (6, 13, 9), "minecraft:block/netherite_block"),
                        ((10, 0, 7), (11, 13, 9), "minecraft:block/netherite_block")]}},
    # Village Siege II chat 3: holding what you took
    {"id": "counter_siege_post", "name": "Counter-Siege Post", "goal": "endless", "rest": 45, "bar": "red", "spawn": (10, 16), "reach": 40,
     "about": "Set it in a freed hamlet and right-click: the warband comes back, wave after wave, ever stronger. Every third wave held pays the defenders. Once a full round is beaten it must rest.",
     "waves": [[("minecraft:pillager", 3), (M + "warband_skirmisher", 2)], [(M + "warband_hound", 2), ("minecraft:vindicator", 2), (M + "warband_torchbearer", 1)],
               [(M + "warband_shield_bearer", 2), (M + "warband_sergeant", 1), ("minecraft:pillager", 3)]],
     "reward": [],
     "milestones": (3, [("minecraft:emerald", 4, 8), ("minecraft:bread", 3, 6), (M + "swivel_shot", 2, 4), (M + "rally_flask", 1, 1, 0.5)]),
     "look": {"boxes": [((6, 0, 6), (10, 14, 10), "minecraft:block/stripped_oak_log"), ((2, 9, 7), (14, 13, 9), "minecraft:block/red_wool"),
                        ((3, 0, 3), (13, 3, 13), "minecraft:block/cobblestone")]},
     "craft": ([" R ", "PFP", "CCC"], {"R": "minecraft:red_wool", "P": "#minecraft:planks", "F": "fire_mechanism", "C": "minecraft:cobblestone"})},
    # Village Siege II chat 4: the last fight
    {"id": "usurpers_banner", "name": "Usurper's Banner", "key": M + "usurpers_writ", "bar": "red", "rest": 90, "reach": 40,
     "spawn": (7, 11), "scale": 0.4, "champion": (2, 2.5, 1.3), "affixes": (["minecraft:resistance", "minecraft:speed", "minecraft:strength"], 2),
     "about": "Use a Usurper's Writ on it. Three waves of the warband, then the Usurper. Offer a toll coin or a pit token first for a harder fight and richer pay.",
     "pacts": [(M + "toll_coin", {"rolls": 1, "health": 0.5, "do": [("effect", "minecraft:slowness", 4, 0)]}),
               (M + "pit_token", {"rolls": 1, "damage": 0.3, "do": [("damage", 3, "magic")]})],
     "waves": [[("minecraft:pillager", 4), (M + "warband_skirmisher", 2)], [(M + "warband_shield_bearer", 2), (M + "warband_hound", 3), (M + "warband_torchbearer", 1)],
               [(M + "warband_sergeant", 2), ("minecraft:vindicator", 3), (M + "warband_brute", 1)], [(M + "usurper", 1)]],
     "start": [("say", "The keep wakes. The Usurper is coming."), ("sound", "minecraft:item.goat_horn.sound.2", 3.0, 0.7)],
     "win": [("say", "The land is yours again."), ("sound", "minecraft:block.bell.use", 3.0, 1.0), ("advancement", "village_siege/peace")],
     "reward": [(M + "peace_banner", 1, 1), ("minecraft:emerald", 16, 32), ("minecraft:golden_apple", 2, 4), (M + "rally_flask", 2, 3),
                (M + "liberators_standard", 1, 1, 0.5)],
     "look": {"boxes": [((6, 0, 6), (10, 16, 10), "minecraft:block/polished_blackstone"), ((3, 6, 7), (13, 15, 9), "minecraft:block/red_wool"),
                        ((5, 15, 5), (11, 16, 11), "minecraft:block/gold_block")]}},
    # Dread Trials III chat 4: the endless Bastion siege
    {"id": "bastion_siege", "name": "Bastion Siege Stone", "goal": "endless", "rest": 30, "bar": "purple", "spawn": (10, 18), "reach": 40,
     "about": "Right-click in a Bastion's yard: the court comes, wave after wave. Every fifth round pays each defender once. Swear pacts on it first for extra rolls.",
     "waves": [[(M + "dread_hound", 3), (M + "dread_stalker", 2)], [(M + "dread_sapper", 2), (M + "dread_arbalist", 2), (M + "dread_howler", 1)],
               [(M + "dread_priest", 2), (M + "dread_brute", 2)], [(M + "dread_siege_brute", 1), (M + "dread_howler", 1), (M + "dread_stalker", 2)]],
     "reward": [], "once": True,
     "milestones": (5, [("minecraft:emerald", 8, 16), ("minecraft:experience_bottle", 6, 12), ("minecraft:golden_apple", 1, 2),
                        ("minecraft:diamond", 1, 2, 0.5)]),
     "pacts": [(M + "howler_horn", {"rolls": 1, "damage": 0.3, "do": [("effect", "minecraft:weakness", 6, 0)]}),
               (M + "hollow_idol", {"rolls": 1, "health": 0.5}),
               (M + "dread_splinter", {"rolls": 1, "do": [("summon", M + "dread_sapper", 1)]})],
     "affixes": (["minecraft:speed", "minecraft:resistance", "minecraft:strength"], 4),
     "look": {"boxes": [((2, 0, 2), (14, 3, 14), "minecraft:block/polished_blackstone"), ((4, 3, 4), (12, 9, 12), "minecraft:block/crying_obsidian"),
                        ((6, 9, 6), (10, 16, 10), "minecraft:block/gold_block")]}},
    # War Ruins V chat 3: holding out against the air force
    {"id": "air_raid_post", "name": "Air Raid Post", "goal": ("defend", 80), "rest": 45, "bar": "yellow", "spawn": (12, 18), "reach": 40,
     "about": "Right-click to sound the raid. Keep the Legion's flyers and troopers off the post through four waves.",
     "waves": [[(M + "paratrooper", 3)], [(M + "scout_kite", 1), (M + "gunship_drone", 2), (M + "paratrooper", 2)],
               [(M + "legion_bomber", 2), (M + "rocket_trooper", 2)],
               [(M + "balloon_spotter", 1), (M + "gunship_drone", 2), (M + "rocket_trooper", 2)]],
     "start": [("say", "The siren winds up: planes over the ridge!"), ("sound", "minecraft:block.bell.use", 3.0, 0.6)],
     "reward": [(M + "flight_map_scrap", 1, 1), (M + "salvaged_rotor", 2, 4), (M + "salvaged_wingcloth", 2, 4),
                ("minecraft:emerald", 6, 12), (M + "salvaged_altimeter", 1, 2, 0.5)],
     "win": [("advancement", "war_ruins/raid_held")],
     "look": {"boxes": [((3, 0, 3), (13, 3, 13), "minecraft:block/spruce_planks"), ((6, 3, 6), (10, 11, 10), "minecraft:block/iron_block"),
                        ((4, 11, 4), (12, 15, 12), "minecraft:block/copper_block")]},
     "craft": ([" B ", "PFP", "SSS"], {"B": "minecraft:bell", "P": "#createevenmorerecipes:gated/plates/steel", "F": "combustion_mechanism",
                                       "S": "sandbags"})},
    {"id": "radio_mast", "name": "Radio Mast Post", "goal": ("hold", 150), "rest": 60, "bar": "red", "spawn": (9, 16), "reach": 40,
     "about": "Right-click to call the fleet down on the mast and hold for two and a half minutes. Every third wave brings a champion.",
     "champion": (3, 2.5, 1.3), "affixes": (["minecraft:speed", "minecraft:resistance", "minecraft:fire_resistance"], 2),
     "per_player": True,
     "pacts": [("minecraft:redstone_block", {"rolls": 1, "health": 0.4, "do": [("say", "Jamming raised: tougher foes, better spoils")]}),
               ("minecraft:gold_block", {"rolls": 2, "damage": 0.35, "do": [("say", "A bounty is called: harder hits, far better spoils")]})],
     "waves": [[(M + "paratrooper", 3)], [(M + "gunship_drone", 2), (M + "rocket_trooper", 1)], [(M + "legion_bomber", 1), (M + "paratrooper", 2)],
               [(M + "balloon_spotter", 1), (M + "rocket_trooper", 2)]],
     "start": [("say", "The mast starts to broadcast"), ("sound", "minecraft:block.beacon.activate", 2.0, 0.7)],
     "reward": [(M + "flight_map_scrap", 1, 2), (M + "salvaged_altimeter", 1, 3), (M + "salvaged_rotor", 2, 4),
                ("minecraft:emerald", 8, 16), ("minecraft:golden_apple", 1, 1, 0.5)],
     "win": [("advancement", "war_ruins/signal_held")],
     "look": {"boxes": [((5, 0, 5), (11, 4, 11), "minecraft:block/polished_deepslate"), ((7, 4, 7), (9, 16, 9), "minecraft:block/iron_block"),
                        ((3, 12, 7), (13, 14, 9), "minecraft:block/redstone_block")]}},
]

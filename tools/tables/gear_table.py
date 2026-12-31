"""
Tools, sprayers, throwables and worn gear, one entry each: run tools/tables/gen_gear.py after editing. An entry gives the item: code, art,
recipe, names, tooltip, JEI page.

An entry is a dict:
  id        "foam_pistol"
  kind      "tool"            a click turns one block into another ("changes")
            "drink"           drunk: works on the drinker ("does"), one item each, leaves a Glass Bottle
            "cast"            right-click: "does" works on the holder (a staff, a jar)
            "charm"           held: saves from one death with 2 hearts, then "does"; used up (a weaker Totem of Undying)
            ("spray", 6)      right-click: hits everything in a line of 6 blocks ("does")
            ("throw", 3)      thrown, one item each: hits everything within 3 blocks ("does")
            ("wear", "head")  head chest legs feet: works on the wearer once a second ("does")
            ("tank", "chest") worn: fills held gear that runs on the same fluid; its "runs" is ("fluid", id, tank, mB moved a second)
  changes   [("minecraft:stone", "minecraft:cobblestone"), ("#minecraft:logs", "minecraft:oak_log")]   block or tag -> block. No metal or
            other value out of nothing: the world pays for each change
  does      a list of  ("damage", 4)  ("heal", 2)  ("burn", 5) seconds, and lights the ground  "douse" puts out fires  ("push", 1.0)  ("pull", 0.5)
                       ("cure", "minecraft:bad_omen") takes an effect off
                       ("fangs", 12) a line of Evoker Fangs  ("ward", 5) throws back and wards  ("guards", 2, 20) bound vexes, seconds
                       ("bane", 12) extra damage to the Court, casters and vexes
                       ("effect", "minecraft:slowness", 10, 1)   seconds, level from 1. Worn: 15 seconds or more, else it flickers
  runs      ("uses", 250)                   durability; worn gear takes one a second
            ("fluid", "diesel", 2000, 25)   fluid or tag, tank mB, mB a use; filled by a Spout or by clicking a tank
            not for "throw"; a "drink" with a fluid is a flask that is refilled, not used up; left out: it never wears out
  look      (shape, base RGB, accent RGB); shapes: pistol nozzle handle bomb mask vest boots, or any of items_table.py
  craft     (pattern, key[, count]). Keep the gates: guide/rules.md
  info      what it is for, in a sentence. What it does and runs on is added to the tooltip and JEI page
Optional:
  name      shown name (default: the id in words)
  cooldown  ticks between two uses (default 10)
  self      True: a thrown item also hits its thrower when in reach
  hostile   True: a thrown item only hits hostile mobs, never players or pets
  (more "does": ("sense", 24) pings moving hostile mobs, ("lamp", 12) outlines those in the dark, ("crush", 8) war machines only)

Travel gear (travel/TravelKit) has "colour": (r, g, b) instead of "look" (it looks like its sibling, repainted), no
"does"/"runs", and these kinds:
  ("glide", seconds of flight, speed kept a tick (0.985 canvas, 1.0 steel), top speed, repair item)
  ("flight", tank mB, lift a tick (over 0.08), top climb speed, sideways push, top speed, hovers, armour)   burns fuel
  ("skates", durability, speed bonus on roads, on other ground, step height added)
  ("climb", durability, climb speed, "#block tag" it grips or "" for any wall)

Example:
  {"id": "foam_pistol", "kind": ("spray", 6), "does": ["douse", ("push", 0.4)], "runs": ("fluid", "minecraft:water", 1000, 50),
   "look": ("pistol", (150, 60, 50), (220, 220, 220)), "info": "Puts out small fires.",
   "craft": ([" PP", "TM "], {"P": "#gated/plates/bronze", "T": "create:fluid_tank", "M": "thermal_mechanism"})},

Worn gear shows on the body only in the head slot. By hand: armour points, a model in the hand, sights, charging, a screen.
"""

GEAR = [
    # Industry V chat 2
    {"id": "riveting_hammer", "kind": "tool",
     "changes": [("createevenmorerecipes:steel_plating", "createevenmorerecipes:riveted_steel_plate"),
                 ("createevenmorerecipes:armour_steel_plating", "createevenmorerecipes:riveted_armour_plate"),
                 ("createevenmorerecipes:weathering_steel_plating", "createevenmorerecipes:riveted_weathering_facade")],
     "runs": ("uses", 500), "cooldown": 4, "look": ("handle", (110, 116, 128), (210, 160, 60)),
     "craft": ([" PP", " RP", "R  "], {"P": "#gated/plates/steel", "R": "#gated/rods/steel"}),
     "info": "Rivets steel, armour and weathering plating in place with a click."},
    # Fluid Expansion V: pressure and hydraulics
    {"id": "pressure_washer", "kind": "tool",
     "changes": [("minecraft:mossy_cobblestone", "minecraft:cobblestone"), ("minecraft:mossy_stone_bricks", "minecraft:stone_bricks"),
                 ("minecraft:exposed_copper", "minecraft:copper_block"), ("minecraft:weathered_copper", "minecraft:exposed_copper"),
                 ("minecraft:oxidized_copper", "minecraft:weathered_copper")],
     "runs": ("fluid", "minecraft:water", 1000, 50), "cooldown": 4, "look": ("pistol", (60, 120, 190), (230, 200, 60)),
     "craft": ([" PP", "TM "], {"P": "#gated/plates/bronze", "T": "create:fluid_pipe", "M": "thermal_mechanism"}),
     "info": "Blasts moss off stone and tarnish off copper with a click."},
    {"id": "washer_backpack", "kind": ("tank", "chest"), "runs": ("fluid", "minecraft:water", 8000, 100),
     "look": ("vest", (50, 90, 150), (200, 210, 220)), "info": "A water tank on your back that keeps a Pressure Washer or other water gear full.",
     "craft": (["PTP", "LML", "PTP"], {"P": "#gated/plates/bronze", "T": "create:fluid_tank", "L": "minecraft:leather", "M": "thermal_mechanism"})},
    # Fluid Expansion V chat 5: diving
    {"id": "surface_diving_helmet", "kind": ("wear", "head"), "does": [("effect", "minecraft:night_vision", 15, 1)], "runs": ("uses", 3600),
     "look": ("mask", (176, 130, 60), (120, 200, 220)), "info": "A lamp helmet for divers. Near a running Diving Air Pump you breathe under water.",
     "craft": (["PGP", "PMP"], {"P": "#gated/plates/bronze", "G": "minecraft:glass_pane", "M": "thermal_mechanism"})},
    {"id": "diving_flippers", "kind": ("wear", "feet"), "does": [("effect", "minecraft:dolphins_grace", 15, 1)], "runs": ("uses", 3600),
     "look": ("boots", (40, 110, 90), (220, 190, 60)), "info": "Swim much faster.",
     "craft": (["R R", "RMR"], {"R": "rubber", "M": "thermal_mechanism"})},
    # Industry V chat 4
    {"id": "carbon_glider", "kind": ("glide", 1800, 1.0, 2.2, "createevenmorerecipes:carbon_composite_sheet"), "colour": (48, 52, 64),
     "info": "A stiff carbon wing that glides faster and further than steel.",
     "craft": (["TST", "S S", "T T"], {"T": "composite_tube", "S": "carbon_composite_sheet"})},
    # War Ruins chat 3: thrown combat consumables, also found in the ruins
    {"id": "frag_charge", "kind": ("throw", 3), "does": [("damage", 10), ("push", 0.6)], "look": ("bomb", (70, 82, 60), (190, 170, 80)),
     "info": "A thrown charge that hurts and scatters everything near it. It breaks no blocks.",
     "craft": ([" I ", "IGI", " I "], {"I": "minecraft:iron_nugget", "G": "minecraft:gunpowder"}, 2)},
    {"id": "flash_charge", "kind": ("throw", 4), "does": [("effect", "minecraft:blindness", 6, 1), ("effect", "minecraft:slowness", 6, 3),
                                                      ("effect", "minecraft:weakness", 6, 1)], "look": ("bomb", (180, 184, 196), (250, 250, 210)),
     "info": "A blinding flash that leaves mobs slow and weak. Stand clear.",
     "craft": ([" P ", "PDP", " P "], {"P": "minecraft:paper", "D": "minecraft:glowstone_dust"}, 2)},
    {"id": "rally_flask", "self": True, "kind": ("throw", 3), "does": [("effect", "minecraft:strength", 30, 1), ("effect", "minecraft:speed", 30, 1),
                                                     ("effect", "minecraft:resistance", 15, 1)], "look": ("handle", (150, 50, 40), (230, 200, 90)),
     "info": "Break it at your feet: you and everyone near fight harder for a while.",
     "craft": ([" S ", "GBG", " G "], {"S": "minecraft:sugar", "G": "minecraft:glass_pane", "B": "minecraft:blaze_powder"}, 2)},
    {"id": "field_dressing", "self": True, "kind": ("throw", 2), "does": [("heal", 8), ("effect", "minecraft:regeneration", 10, 2)],
     "look": ("vest", (214, 208, 196), (190, 40, 40)), "info": "A medic's bundle. Burst it at your feet to patch up whoever is close.",
     "craft": (["PWP"], {"P": "minecraft:paper", "W": "#minecraft:wool"}, 2)},
    # Trial Chambers expansion chat 2
    {"id": "gale_flask", "self": True, "kind": ("throw", 3), "does": [("effect", "minecraft:speed", 20, 2), ("effect", "minecraft:jump_boost", 20, 2),
                                                    ("effect", "minecraft:slow_falling", 20, 1)],
     "look": ("bomb", (130, 190, 210), (236, 248, 255)), "info": "A bottled gust: you and everyone near run, leap and land softly.",
     "craft": ([" W ", "GWG", " G "], {"W": "minecraft:wind_charge", "G": "minecraft:glass_pane"}, 2)},
    {"id": "verdigris_bomb", "kind": ("throw", 3), "does": [("damage", 6), ("effect", "minecraft:weakness", 10, 1),
                                                        ("effect", "minecraft:slowness", 8, 2)],
     "look": ("bomb", (78, 150, 126), (214, 128, 90)), "info": "A shell of green copper that bursts into a weakening cloud.",
     "craft": ([" C ", "CGC", " C "], {"C": "minecraft:copper_ingot", "G": "minecraft:gunpowder"}, 2)},
    {"id": "copper_tonic", "self": True, "kind": ("throw", 2), "does": [("heal", 6), ("effect", "minecraft:absorption", 45, 2)],
     "look": ("handle", (214, 128, 90), (246, 214, 160)), "info": "A warm coppery draught: heals and shields whoever is near.",
     "craft": ([" H ", "CBC"], {"H": "minecraft:honey_bottle", "C": "minecraft:copper_ingot", "B": "minecraft:glass_bottle"}, 2)},
    {"id": "wind_boots", "kind": ("wear", "feet"), "does": [("effect", "minecraft:jump_boost", 15, 2), ("effect", "minecraft:speed", 15, 1)],
     "runs": ("uses", 900), "look": ("boots", (110, 176, 190), (222, 132, 88)), "info": "Boots with a breeze caught in the soles.",
     "craft": (["W W", "LOL"], {"W": "minecraft:wind_charge", "L": "minecraft:leather", "O": "overseer_core"}, 1)},
    # Bad Omen chat 2
    {"id": "omen_flask", "self": True, "kind": ("throw", 3), "does": [("effect", "minecraft:bad_omen", 6000, 1)],
     "look": ("bomb", (61, 106, 98), (180, 230, 210)), "info": "Marks you and every player near with Bad Omen when it bursts.",
     "craft": ([" G ", "GOG", " P "], {"G": "minecraft:glass_pane", "O": "omen_extract_bucket", "P": "minecraft:gunpowder"}, 4)},
    {"id": "dire_omen_flask", "self": True, "kind": ("throw", 3), "does": [("effect", "minecraft:bad_omen", 6000, 5)],
     "look": ("bomb", (85, 18, 90), (232, 140, 220)), "info": "Marks you and every player near with the worst Bad Omen when it bursts.",
     "craft": ([" G ", "GOG", " P "], {"G": "minecraft:glass_pane", "O": "dire_omen_extract_bucket", "P": "minecraft:gunpowder"}, 4)},
    {"id": "lingering_omen_tonic", "kind": "drink", "does": [("effect", "minecraft:bad_omen", 36000, 1)],
     "look": ("handle", (70, 120, 108), (232, 180, 70)), "info": "A syrupy omen that stays for ten hours, unless milk or death takes it.",
     "craft": (["BHB", "BOB"], {"B": "minecraft:glass_bottle", "H": "minecraft:honey_block", "O": "omen_extract_bucket"}, 4)},
    {"id": "omen_antidote", "kind": "drink",
     "does": [("cure", "minecraft:bad_omen"), ("cure", "minecraft:raid_omen"), ("cure", "minecraft:trial_omen")],
     "look": ("handle", (230, 226, 210), (110, 200, 120)), "info": "Clears Bad Omen before you walk into a village.",
     "craft": (["BHB", " C "], {"B": "minecraft:glass_bottle", "H": "minecraft:honey_bottle", "C": "minecraft:golden_carrot"}, 2)},
    # Frozen Vaults chat 3
    {"id": "rime_cleats", "kind": ("wear", "feet"), "does": [("effect", "minecraft:speed", 15, 1)], "runs": ("uses", 3600),
     "look": ("boots", (150, 176, 196), (236, 246, 255)), "info": "Spikes under the soles: ice is as sure to walk on as stone.",
     "craft": (["L L", "NEN"], {"L": "minecraft:leather", "N": "minecraft:iron_nugget", "E": "everfrost_shard"}, 1)},
    {"id": "thermal_flask", "kind": "drink", "does": ["warm", ("heal", 4), ("effect", "minecraft:regeneration", 5, 1)],
     "runs": ("fluid", "createevenmorerecipes:broth", 1000, 250), "look": ("can", (120, 128, 140), (220, 120, 60)),
     "info": "Keeps broth hot. A swig takes the frost off you.",
     "craft": ([" I ", "IWI", " I "], {"I": "minecraft:iron_ingot", "W": "#minecraft:wool"}, 1)},
    {"id": "icicle_bomb", "kind": ("throw", 3), "does": [("damage", 8), ("chill", 6)],
     "look": ("bomb", (130, 180, 220), (240, 250, 255)), "info": "A burst of ice needles: it cuts and freezes what is near. It breaks no blocks.",
     "craft": ([" G ", "GIG", " P "], {"G": "minecraft:glass_pane", "I": "minecraft:packed_ice", "P": "minecraft:gunpowder"}, 4)},
    {"id": "thaw_tonic", "self": True, "kind": ("throw", 3), "does": ["warm", ("heal", 4), ("effect", "minecraft:fire_resistance", 20, 1)],
     "look": ("bomb", (222, 120, 50), (255, 210, 130)), "info": "Break it at your feet: you and everyone near thaw out.",
     "craft": ([" H ", "GBG", " G "], {"H": "minecraft:honey_bottle", "B": "minecraft:blaze_powder", "G": "minecraft:glass_pane"}, 2)},
    # Drowned Vaults chat 3
    {"id": "ballast_boots", "kind": ("wear", "feet"), "does": [("cure", "minecraft:levitation")], "runs": ("uses", 3600),
     "look": ("boots", (70, 80, 90), (190, 150, 70)),
     "info": "Lead-weighted boots: you sink, walk the floor at a good pace and currents and jets cannot shift you.",
     "craft": (["L L", "NPN"], {"L": "minecraft:leather", "N": "#c:ingots/copper", "P": "brine_pearl"}, 1)},
    {"id": "air_flask", "kind": "cast", "does": ["air"], "runs": ("uses", 16), "cooldown": 100,
     "look": ("can", (60, 130, 140), (220, 250, 255)), "info": "A copper flask of pressed air. A breath from it fills your lungs.",
     "craft": ([" C ", "CGC", " P "], {"C": "#c:ingots/copper", "G": "minecraft:glass_bottle", "P": "brine_pearl"}, 1)},
    {"id": "depth_bomb", "kind": ("throw", 4), "does": [("damage", 9), ("push", 1.0), ("effect", "minecraft:slowness", 4, 3)],
     "look": ("bomb", (50, 70, 90), (120, 220, 210)), "info": "A thrown charge whose shock wave hurts, shoves and slows. It breaks no blocks.",
     "craft": ([" S ", "PGP", " P "], {"S": "minecraft:prismarine_shard", "G": "minecraft:gunpowder", "P": "minecraft:copper_ingot"}, 4)},
    {"id": "breath_tonic", "self": True, "kind": ("throw", 3), "does": ["air", ("heal", 2), ("effect", "minecraft:water_breathing", 45, 1)],
     "look": ("bomb", (80, 190, 200), (230, 255, 250)), "info": "Break it at your feet: you and everyone near breathe again, even under water.",
     "craft": ([" K ", "GBG", " G "], {"K": "minecraft:dried_kelp", "B": "minecraft:prismarine_crystals", "G": "minecraft:glass_pane"}, 2)},
    # Drowned Vaults chat 4: the second boss's reward
    {"id": "harpoon_launcher", "kind": ("spray", 14), "does": [("damage", 9), ("pull", 1.4)],
     "runs": ("uses", 500), "cooldown": 30, "look": ("pistol", (40, 110, 116), (224, 186, 100)),
     "info": "Fires a harpoon down a line of fourteen blocks: what it hits is hurt and reeled in to you.",
     "craft": ([" PP", "EH ", "E  "], {"P": "#gated/plates/steel", "H": "leviathan_heart", "E": "brine_pearl"}, 1)},
    # Frozen Vaults chat 4: the second boss's reward
    {"id": "hoarfrost_cannon", "kind": ("spray", 10), "does": [("damage", 6), ("chill", 6), ("push", 0.6)],
     "runs": ("uses", 500), "cooldown": 30, "look": ("pistol", (110, 170, 200), (220, 250, 255)),
     "info": "A blast of hoarfrost down a line of ten blocks: it cuts, shoves and freezes everything in it.",
     "craft": ([" PP", "EH ", "E  "], {"P": "#gated/plates/steel", "H": "hoarfrost_heart", "E": "everfrost_shard"}, 1)},
    # Evoker's Court chat 4
    {"id": "fang_staff", "kind": "cast", "does": [("fangs", 12)], "runs": ("uses", 120), "cooldown": 60,
     "look": ("nozzle", (90, 60, 130), (232, 224, 200)), "info": "A delver's relic staff: it calls fangs from the ground.",
     "craft": ([" CS", " RC", "M  "], {"C": "court_shard", "S": "relic_seal", "R": "minecraft:stick", "M": "fire_mechanism"}, 1)},
    {"id": "ward_staff", "kind": "cast", "does": [("ward", 5)], "runs": ("uses", 80), "cooldown": 300,
     "look": ("nozzle", (60, 90, 150), (170, 240, 255)), "info": "Raises the Court's ward round its bearer.",
     "craft": ([" CC", " RC", "M  "], {"C": "court_shard", "R": "minecraft:stick", "M": "fire_mechanism"}, 1)},
    {"id": "vex_staff", "kind": "cast", "does": [("guards", 3, 30)], "runs": ("uses", 60), "cooldown": 600,
     "look": ("nozzle", (120, 40, 70), (150, 240, 220)), "info": "The Magister's staff, bent to your will.",
     "craft": ([" CS", " RC", "M  "], {"C": "court_shard", "S": "magister_signet", "R": "minecraft:stick", "M": "fire_mechanism"}, 1)},
    {"id": "bound_vex_jar", "name": "Bound Vex Jar", "kind": "cast", "does": [("guards", 1, 300)], "runs": ("uses", 3), "cooldown": 200,
     "look": ("can", (150, 170, 190), (150, 220, 255)), "info": "A vex sealed in glass. Let it out and it guards you.",
     "craft": (["CGC", "GSG", "CMC"], {"C": "court_shard", "G": "minecraft:glass_pane", "S": "minecraft:soul_sand", "M": "fire_mechanism"}, 1)},
    {"id": "warding_totem", "kind": "charm", "does": [("effect", "minecraft:regeneration", 8, 2), ("effect", "minecraft:absorption", 5, 1)],
     "look": ("mask", (130, 90, 180), (150, 240, 120)), "info": "Court wards knotted into a charm. Weaker than a Totem of Undying.",
     "craft": ([" C ", "CMC", " C "], {"C": "court_shard", "M": "fire_mechanism"}, 1)},
    {"id": "salt_bomb", "kind": ("throw", 3), "does": [("damage", 2), ("bane", 12), ("effect", "minecraft:weakness", 6, 1)],
     "look": ("bomb", (200, 200, 205), (245, 245, 250)), "info": "Salt and blaze powder: casters and vexes cannot bear it. It breaks no blocks.",
     "craft": ([" S ", "SPS", " M "], {"S": "court_shard", "P": "minecraft:blaze_powder", "M": "fire_mechanism"}, 8)},
    {"id": "warding_tonic", "kind": "drink",
     "does": [("cure", "minecraft:poison"), ("cure", "minecraft:weakness"), ("cure", "minecraft:blindness"), ("cure", "minecraft:nausea"),
              ("effect", "minecraft:resistance", 30, 1)],
     "look": ("can", (90, 70, 140), (240, 200, 90)), "info": "Washes off a hex and steels you for the next one.",
     "craft": ([" C ", "GHG", " M "], {"C": "court_shard", "H": "minecraft:honey_bottle", "G": "minecraft:glowstone_dust", "M": "fire_mechanism"}, 8)},
    # War Ruins IV chat 1: the tunnel war kit
    {"id": "seismic_listener", "kind": "cast", "does": [("sense", 32)], "runs": ("uses", 200), "cooldown": 80,
     "look": ("handle", (96, 100, 110), (230, 190, 80)),
     "craft": ([" L ", "PCP", " D "], {"L": "war_lens", "P": "#c:plates/copper", "C": "combustion_mechanism", "D": "war_drill"}),
     "info": "Listens to the rock. Right-click to hear who is moving nearby."},
    {"id": "tunnel_helmet", "kind": ("wear", "head"),
     "does": [("cure", "minecraft:poison"), ("cure", "minecraft:nausea"), ("cure", "minecraft:blindness"), ("lamp", 14)],
     "look": ("mask", (112, 104, 62), (250, 225, 130)),
     "craft": ([" L ", "PCP", " F "], {"L": "war_lens", "P": "#gated/plates/steel", "C": "combustion_mechanism", "F": "war_filter"}),
     "info": "A miner's helmet with a lamp and a gas filter. Gas cannot choke you in it."},
    {"id": "breaching_charge", "kind": ("throw", 4), "hostile": True,
     "does": [("damage", 8), ("crush", 14), ("effect", "minecraft:slowness", 5, 5), ("effect", "minecraft:weakness", 6, 2)],
     "look": ("bomb", (84, 76, 66), (220, 90, 40)),
     "craft": ([" T ", "TCT", " S "], {"T": "minecraft:tnt", "C": "combustion_mechanism", "S": "#gated/plates/steel"}, 8),
     "info": "Stuns enemies and wrecks war machines. It never breaks blocks."},
    {"id": "gas_canister", "kind": ("throw", 4), "hostile": True,
     "does": [("damage", 3), ("effect", "minecraft:poison", 8, 2), ("effect", "minecraft:wither", 5, 1), ("effect", "minecraft:weakness", 8, 1)],
     "look": ("bomb", (108, 122, 70), (190, 200, 80)),
     "craft": ([" P ", "SCS", " P "], {"P": "#gated/plates/steel", "S": "minecraft:fermented_spider_eye", "C": "combustion_mechanism"}, 8),
     "info": "Bursts into choking gas. It harms no player or pet."},
    {"id": "cave_flare", "kind": ("throw", 10), "hostile": True, "does": [("effect", "minecraft:glowing", 20, 1)],
     "look": ("handle", (190, 44, 36), (255, 190, 90)),
     "craft": ([" G ", " C ", " P "], {"G": "minecraft:glowstone_dust", "C": "combustion_mechanism", "P": "minecraft:paper"}, 16),
     "info": "A thrown flare: every enemy near it shows through the dark and the rock."},
    # Village Siege chat 3
    {"id": "rally_horn", "kind": "cast", "does": [("effect", "minecraft:absorption", 20, 1)], "runs": ("uses", 40), "cooldown": 900,
     "look": ("nozzle", (60, 90, 150), (216, 190, 120)), "info": "Sound it to steel yourself and the town watch: guards, golems and ballistas near hit harder.",
     "hooks": {"use": [("allies", "#createevenmorerecipes:town_watch", "minecraft:strength", 20, 0, 24),
                       ("sound", "minecraft:item.goat_horn.sound.1", 4.0, 1.0)]},
     "craft": ([" BB", " FB", "L  "], {"B": "#c:plates/brass", "F": "fire_mechanism", "L": "minecraft:leather"}, 1)},
    # Dread Trials II chat 3
    {"id": "rift_step_relic", "name": "Relic of the Rift Step", "kind": "cast", "does": [("effect", "minecraft:slow_falling", 4, 1)],
     "runs": ("uses", 150), "cooldown": 100, "look": ("mask", (60, 24, 90), (120, 240, 240)),
     "hooks": {"use": [("blink", 10), ("sound", "minecraft:entity.enderman.teleport", 1.0, 1.2)]},
     "info": "An old relic that steps you ten blocks where you look.",
     "craft": ([" S ", "SHS", " S "], {"S": "dreadite_shard", "H": "rift_heart"}, 1)},
    {"id": "warding_relic", "name": "Relic of Warding", "kind": "cast", "does": [("ward", 7)], "runs": ("uses", 80), "cooldown": 400,
     "look": ("mask", (100, 60, 150), (240, 220, 140)), "info": "An old relic that hurls foes back and shields you.",
     "craft": ([" S ", "SHS", " G "], {"S": "dreadite_shard", "H": "rift_heart", "G": "minecraft:gold_ingot"}, 1)},
    {"id": "soul_relic", "name": "Relic of Souls", "kind": "cast", "does": [("guards", 3, 40)], "runs": ("uses", 60), "cooldown": 900,
     "look": ("can", (50, 36, 80), (150, 240, 250)), "info": "An old relic that calls bound souls to fight for you.",
     "craft": ([" S ", "SHS", " L "], {"S": "dreadite_shard", "H": "rift_heart", "L": "minecraft:soul_lantern"}, 1)},
    {"id": "dread_blade", "name": "Dread Throwing Blade", "kind": "cast", "does": [("effect", "minecraft:speed", 3, 1)], "runs": ("uses", 300),
     "cooldown": 30, "look": ("handle", (50, 20, 80), (232, 190, 255)),
     "hooks": {"use": [("aim", 20, [("damage", 10, "owner"), ("effect", "minecraft:wither", 3, 0), ("particles", "minecraft:witch", 24)]),
                       ("sound", "minecraft:item.trident.throw", 1.0, 1.5)]},
     "info": "Flung at whoever you look at, it cuts and withers, then flies back.",
     "craft": (["  I", " I ", "H  "], {"I": "#createevenmorerecipes:gated/ingots/dreadite", "H": "rift_heart"}, 1)},
    {"id": "dreadite_wings", "name": "Dreadite Wings", "kind": ("glide", 2400, 1.0, 2.6, "createevenmorerecipes:dreadite_shard"),
     "colour": (110, 50, 160), "info": "Dreadite wings: the longest, fastest glide there is.",
     "craft": (["IHI", "M M", "I I"], {"I": "#createevenmorerecipes:gated/ingots/dreadite", "H": "rift_heart", "M": "minecraft:phantom_membrane"})},
    # Village Siege II chat 1
    {"id": "liberators_standard", "name": "Liberator's Standard", "kind": "cast", "does": [("effect", "minecraft:strength", 20, 1)],
     "runs": ("uses", 20), "cooldown": 1800, "look": ("handle", (50, 130, 70), (240, 200, 90)),
     "info": "Raise it to lift a village's heart: you hit harder and trade kindly for a while, and villagers, golems and guards near recover.",
     "hooks": {"use": [("allies", "#createevenmorerecipes:town_folk", "minecraft:regeneration", 15, 1, 24),
                       ("self_effect", "minecraft:hero_of_the_village", 60, 0),
                       ("sound", "minecraft:block.bell.resonate", 3.0, 1.0)]},
     "craft": ([" WW", " FW", "S  "], {"W": "minecraft:green_wool", "F": "fire_mechanism", "S": "minecraft:stick"}, 1)},
    # Trial Chambers IV chat 3
    {"id": "ember_tongs", "name": "Forge Tongs", "kind": ("spray", 8), "does": [("pull", 1.4), ("damage", 3), ("burn", 2)],
     "runs": ("uses", 300), "cooldown": 30, "look": ("nozzle", (70, 60, 58), (255, 140, 50)),
     "info": "Long hot tongs: what they reach within eight blocks is burned and dragged to you.",
     "craft": (["P P", " E ", "S S"], {"P": "#gated/plates/bronze", "E": "forge_ember", "S": "minecraft:stick"}, 1)},
    {"id": "quench_flask", "kind": "drink", "does": ["douse", ("effect", "minecraft:fire_resistance", 15, 1)],
     "runs": ("fluid", "minecraft:water", 1000, 250), "cooldown": 200, "look": ("can", (110, 90, 70), (120, 190, 240)),
     "info": "A lined flask of quench water: a drink puts you out and keeps fire off for a short while.",
     "craft": ([" C ", "CGC", " E "], {"C": "#c:ingots/copper", "G": "minecraft:glass_bottle", "E": "forge_ember"}, 1)},
    {"id": "quench_bomb", "kind": ("throw", 4), "does": ["douse", ("damage", 8), ("effect", "minecraft:slowness", 5, 3)], "hostile": True,
     "look": ("bomb", (60, 100, 150), (200, 232, 255)), "info": "A thrown charge of quench water: it hurts and stiffens hostile mobs and puts out fires.",
     "craft": ([" S ", "GBG", " G "], {"S": "minecraft:snowball", "B": "minecraft:water_bucket", "G": "minecraft:glass_pane"}, 4)},
    {"id": "coal_tonic", "kind": "drink", "does": [("effect", "minecraft:haste", 60, 2), ("effect", "minecraft:speed", 30, 1)],
     "look": ("bottle", (60, 52, 48), (255, 160, 60)), "info": "A black, bitter shot for a long shift: you work and walk faster.",
     "craft": ([" C ", "SBS"], {"C": "minecraft:charcoal", "S": "minecraft:sugar", "B": "minecraft:glass_bottle"}, 2)},
    {"id": "slag_launcher", "kind": ("spray", 14), "does": [("damage", 8), ("burn", 5), ("push", 1.2)],
     "runs": ("fluid", "minecraft:lava", 4000, 100), "cooldown": 30, "look": ("pistol", (92, 62, 52), (255, 140, 40)),
     "info": "Flings a gob of slag down a line of fourteen blocks. It runs on lava from a Spout or tank.",
     "craft": (["PPC", " FH", "  S"], {"P": "#gated/plates/steel", "C": "create:copper_casing", "F": "fire_mechanism",
                                      "H": "crucible_heart", "S": "minecraft:stick"}, 1)},
    # War Ruins V chat 1
    {"id": "harpoon_winch", "kind": "cast", "runs": ("uses", 100), "cooldown": 100, "look": ("pistol", (86, 92, 70), (190, 190, 200)),
     "hooks": {"use": [("aim", 40, [("damage", 4, "owner"), ("ground", 8), ("particles", "minecraft:crit", 12)]),
                       ("sound", "minecraft:item.trident.throw", 1.0, 0.6)]},
     "info": "Fires a barbed line at the flyer you look at (40 blocks) and winches it to the ground for 8 seconds.",
     "craft": ([" R ", "WCH", " P "], {"R": "war_rotor", "W": "minecraft:chain", "C": "combustion_mechanism", "H": "minecraft:tripwire_hook",
                                       "P": "#createevenmorerecipes:gated/plates/steel"}, 1)},
    # Village Siege II chat 3
    {"id": "signal_brazier", "name": "Signal Brazier", "kind": "cast", "does": [("effect", "minecraft:resistance", 15, 1)],
     "runs": ("uses", 12), "cooldown": 2400, "look": ("handle", (60, 56, 60), (255, 150, 50)),
     "info": "Light it to signal the militia: two iron defenders answer and fight for you for a short while. They drop nothing.",
     "hooks": {"use": [("guard", "minecraft:iron_golem", 2, 30), ("sound", "minecraft:item.firecharge.use", 1.5, 0.8),
                       ("particles", "minecraft:flame", 24)]},
     "craft": ([" B ", "IFI", " S "], {"B": "minecraft:blaze_powder", "I": "minecraft:iron_ingot", "F": "fire_mechanism", "S": "minecraft:stick"}, 1)},
    # Dread Trials III chat 2
    {"id": "dread_throwing_knife", "name": "Dread Throwing Knife", "kind": ("throw", 1.5), "hostile": True, "cooldown": 8,
     "does": [("damage", 9), ("effect", "minecraft:wither", 3, 1)], "look": ("handle", (60, 30, 96), (232, 190, 255)),
     "info": "A thrown knife that cuts and withers one foe.",
     "craft": ([" N ", " N ", " S "], {"N": "#createevenmorerecipes:gated/nuggets/dreadite", "S": "minecraft:stick"}, 8)},
    {"id": "dread_death_charm", "name": "Dread Death Charm", "kind": "charm",
     "does": [("effect", "minecraft:resistance", 8, 3), ("effect", "minecraft:regeneration", 8, 2), ("push", 2.0)],
     "look": ("mask", (70, 30, 100), (255, 120, 200)), "info": "Held, it cheats death once and throws foes back, then crumbles.",
     "craft": (["S S", " H ", "S S"], {"S": "dreadite_shard", "H": "rift_heart"}, 1)},
    {"id": "banishing_horn", "name": "Banishing Horn", "kind": "cast", "does": [("ward", 6)], "runs": ("uses", 40), "cooldown": 700,
     "look": ("nozzle", (60, 24, 90), (240, 220, 140)), "info": "Sound it to sear and scatter every foe around you.",
     "hooks": {"use": [("near", 10, [("damage", 8, "owner"), ("effect", "minecraft:weakness", 8, 1), ("effect", "minecraft:glowing", 8, 0)]),
                       ("sound", "minecraft:item.goat_horn.sound.6", 4.0, 0.8), ("particles", "minecraft:end_rod", 80)]},
     "craft": ([" SS", " HS", "L  "], {"S": "dreadite_shard", "H": "minecraft:goat_horn", "L": "dread_splinter"}, 1)},
    {"id": "shadow_cloak", "name": "Shadow Cloak", "kind": ("wear", "chest"), "does": [("effect", "minecraft:invisibility", 15, 1)],
     "runs": ("uses", 1200), "look": ("vest", (22, 14, 36), (110, 70, 160)),
     "info": "A cloak of shadow: you are not seen while it lasts.",
     "craft": (["M M", "MSM", "MHM"], {"M": "minecraft:phantom_membrane", "S": "dread_splinter", "H": "rift_heart"}, 1)},
    {"id": "banishing_bomb", "name": "Banishing Bomb", "kind": ("throw", 4), "hostile": True, "cooldown": 30,
     "does": [("damage", 12), ("push", 1.4)], "look": ("bomb", (80, 40, 120), (240, 220, 140)),
     "info": "A thrown bomb that hurls Dread and all other foes away.",
     "craft": ([" S ", "PGP", " P "], {"S": "dread_splinter", "P": "minecraft:paper", "G": "minecraft:gunpowder"}, 6)},
    {"id": "binding_ward", "name": "Binding Ward", "kind": ("throw", 5), "hostile": True, "cooldown": 30,
     "does": [("effect", "minecraft:slowness", 8, 4), ("effect", "minecraft:weakness", 8, 2), ("effect", "minecraft:glowing", 8, 1)],
     "look": ("disc", (120, 90, 180), (255, 240, 180)), "info": "A thrown ward that roots and saps every foe it reaches.",
     "craft": ([" A ", "ASA", " A "], {"A": "minecraft:amethyst_shard", "S": "dread_splinter"}, 4)},
]

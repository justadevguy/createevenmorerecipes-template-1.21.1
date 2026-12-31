"""
Machines and guns the player owns, one entry each: run tools/tables/gen_owned.py after editing. Companions that walk, drones
that hover, turrets, and guns loaded and fired by hand. It writes the registration (GeneratedOwned.java), model, textures, item
icon, loot, recipe, text and JEI page. No Java.

  id, name, about     about: tooltip and JEI page (say how to use it and what it does)
  kind                "walker" (follows you, fights in melee), "guard" (holds the post it is told to stay at, range blocks round it), "hover" (flies beside you), "turret" (stays where unfolded; hangs if used on a ceiling),
                      "gun" (a block: right-click with a round to load, again to fire)
  craft               (pattern, key) as in gear_table.py. Hostile mobs only are ever its targets.

walker / hover / turret (the item unfolds it; right-click: stay / follow, with "repair" mends, sneak: fold up):
  cubes, colors       the model (boxmodel.py)
  size                (width, height) of the hitbox in blocks
  health, armor, damage, speed      damage and speed matter for a walker
  repair              item id that mends it (default "minecraft:iron_ingot")
  every, does         seconds (may be a fraction) and actions (acts.py) on the hostile mobs it sees; ("damage", n, "owner")
                      counts as its owner's kill
  range               how far it sees (16)          all  True: every one in range, not the nearest
  only                turret: "#entity tag" it shoots at and nothing else
  beam                a particle drawn from it to each target
  fly                 hover: height over you (2.6)

gun:
  boxes, art          the block model, pointing north (blockart.py)
  lobbed              True: a mortar (sneak and right-click changes range), else it fires flat the way you look
  reload              seconds (2)
  ammo                {item id: {"does": [actions on each hostile mob in the burst], "radius": 3, "particle": "minecraft:explosion"}}
                      the rounds themselves are items_table.py lines or any item

Example:
  {"id": "spark_sentry", "name": "Spark Sentry", "about": "A small turret that shocks the nearest hostile mob. ...",
   "kind": "turret", "size": (0.8, 1.0), "health": 30, "armor": 4, "every": 1.5, "range": 14, "beam": "minecraft:electric_spark",
   "does": [("damage", 5, "owner"), ("sound", "minecraft:entity.bee.sting", 0.6, 1.8)],
   "colors": {"plate": (70, 76, 86), "glow": (90, 220, 255)},
   "cubes": [("base", (-6, 0, -6), (12, 3, 12), "plate"), ("post", (-2, 3, -2), (4, 7, 4), "plate"),
             ("head", (-4, 10, -4), (8, 6, 8), "plate", "head"), ("eye", (-2, 12, 4), (4, 2, 1), "glow", "head")],
   "craft": ([" C ", "PMP", " P "], {"C": "create:electron_tube", "P": "create:iron_sheet", "M": "create:precision_mechanism"})},
"""

OWNED = [
    # War Ruins IV chat 1
    {"id": "tunnel_sentry", "name": "Tunnel Sentry", "kind": "turret", "size": (0.7, 0.7), "health": 30, "armor": 8, "every": 1.2, "range": 14,
     "about": "A low sentry for tunnels: use it on a floor or a ceiling. It shoots hostile mobs it can see. Iron ingots mend it.",
     "does": [("damage", 5, "owner"), ("sound", "minecraft:entity.blaze.shoot", 0.4, 1.8)], "beam": "minecraft:crit",
     "colors": {"plate": (82, 84, 92), "trim": (176, 132, 60), "eye": (255, 90, 60)},
     "cubes": [("base", (-6, 0, -6), (12, 2, 12), "trim"), ("post", (-2, 2, -2), (4, 2, 4), "plate"),
               ("head", (-4, 4, -4), (8, 5, 8), "plate", "head"), ("barrel", (-1, 5, 4), (2, 2, 6), "trim", "head"),
               ("eye", (-2, 7, 4), (4, 1, 1), "eye", "head")],
     "craft": ([" S ", "PCP", "PDP"], {"S": "war_sight", "P": "#createevenmorerecipes:gated/plates/steel", "C": "combustion_mechanism",
                                       "D": "war_drive"})},
    # Village Siege chat 3
    {"id": "village_guard", "name": "Village Guard", "kind": "guard", "size": (0.6, 1.95), "health": 44, "armor": 10, "damage": 7,
     "speed": 0.32, "range": 16, "repair": "minecraft:bread",
     "about": "A hired defender. Use it on the ground to post it: it fights hostile mobs near its post and walks back after. "
              "Right-click to have it follow you, again to post it where it stands. Sneak and right-click to dismiss it. Bread mends it.",
     "colors": {"skin": (189, 139, 114), "coat": (52, 86, 140), "plate": (150, 156, 166), "leather": (84, 58, 40), "eye": (30, 40, 30)},
     "cubes": [("leg_l", (0, 0, -2), (4, 12, 4), "leather", "leg_l"), ("leg_r", (-4, 0, -2), (4, 12, 4), "leather", "leg_r"),
               ("body", (-4, 12, -2), (8, 12, 4), "coat"), ("breast", (-4, 16, 2), (8, 7, 1), "plate"),
               ("arm_l", (4, 12, -2), (3, 12, 4), "coat", "arm_l"), ("arm_r", (-7, 12, -2), (3, 12, 4), "coat", "arm_r"),
               ("head", (-4, 24, -4), (8, 8, 8), "skin", "head"), ("nose", (-1, 24, 4), (2, 4, 2), "skin", "head"),
               ("helm", (-5, 30, -5), (10, 3, 10), "plate", "head"), ("eye", (-3, 28, 4), (2, 1, 1), "eye", "head"),
               ("eye", (1, 28, 4), (2, 1, 1), "eye", "head")],
     "craft": ([" E ", "EFE", " S "], {"E": "minecraft:emerald", "F": "fire_mechanism", "S": "minecraft:iron_sword"})},
    {"id": "watch_ballista", "name": "Watch Ballista", "kind": "turret", "size": (0.9, 1.1), "health": 36, "armor": 6, "every": 2.5,
     "range": 22, "about": "A wooden ballista for the town watch: use it to set it down. It looses heavy bolts at hostile mobs it can see. Iron ingots mend it.",
     "does": [("damage", 9, "owner"), ("sound", "minecraft:item.crossbow.shoot", 1.0, 0.6)], "beam": "minecraft:crit",
     "colors": {"wood": (108, 80, 48), "dark": (70, 52, 32), "iron": (150, 154, 162), "cord": (206, 190, 150)},
     "cubes": [("foot", (-7, 0, -1), (14, 2, 2), "dark"), ("foot2", (-1, 0, -7), (2, 2, 14), "dark"), ("post", (-2, 2, -2), (4, 8, 4), "wood"),
               ("stock", (-2, 10, -7), (4, 3, 15), "wood", "head"), ("bow", (-11, 11, 5), (22, 2, 2), "dark", "head"),
               ("cord", (-10, 12, -1), (20, 1, 1), "cord", "head"), ("bolt", (-1, 13, -2), (2, 1, 12), "iron", "head")],
     "craft": ([" B ", "LFL", " L "], {"B": "minecraft:crossbow", "L": "#minecraft:logs", "F": "fire_mechanism"})},
    # Dread Trials II chat 3
    {"id": "dread_sentry", "name": "Dread Sentry", "kind": "turret", "size": (0.8, 1.2), "health": 50, "armor": 10, "every": 1.5, "range": 18,
     "about": "A sentry of Dreadite: use it to set it down. It blasts hostile mobs it can see and leaves them withering. Dreadite Shards mend it.",
     "repair": "createevenmorerecipes:dreadite_shard",
     "does": [("damage", 7, "owner"), ("effect", "minecraft:wither", 3, 0), ("sound", "minecraft:entity.shulker.shoot", 0.6, 1.2)],
     "beam": "minecraft:witch", "colors": {"stone": (44, 24, 60), "metal": (130, 70, 180), "eye": (240, 170, 255)},
     "cubes": [("base", (-6, 0, -6), (12, 3, 12), "stone"), ("post", (-2, 3, -2), (4, 8, 4), "metal"),
               ("head", (-5, 11, -5), (10, 7, 10), "stone", "head"), ("eye", (-2, 13, 5), (4, 2, 1), "eye", "head"),
               ("spike", (-1, 18, -1), (2, 4, 2), "metal", "head")],
     "craft": ([" K ", "ISI", "BBB"], {"K": "dread_key", "I": "#createevenmorerecipes:gated/ingots/dreadite", "S": "rift_heart",
                                       "B": "minecraft:polished_blackstone"})},
    {"id": "soul_wisp", "name": "Soul Wisp", "kind": "hover", "size": (0.6, 0.6), "health": 24, "armor": 2, "every": 2.0, "range": 12, "fly": 2.2,
     "about": "A soul in a lantern: use it to let it out. It floats beside you and burns at nearby hostile mobs. Dreadite Shards mend it.",
     "repair": "createevenmorerecipes:dreadite_shard",
     "does": [("damage", 3, "owner"), ("fire", 2), ("sound", "minecraft:entity.allay.hurt", 0.4, 1.6)], "beam": "minecraft:soul_fire_flame",
     "colors": {"frame": (60, 40, 80), "soul": (120, 240, 240)},
     "cubes": [("core", (-3, 1, -3), (6, 6, 6), "soul"), ("cap", (-4, 7, -4), (8, 2, 8), "frame"), ("foot", (-4, -1, -4), (8, 2, 8), "frame"),
               ("eye", (-2, 4, 3), (4, 2, 1), "frame")],
     "craft": (["SHS", " L ", " S "], {"S": "dreadite_shard", "H": "rift_heart", "L": "minecraft:soul_lantern"})},
    # War Ruins V chat 1: anti-air
    {"id": "flak_turret", "name": "Flak Turret", "kind": "turret", "size": (1.0, 1.2), "health": 40, "armor": 8, "every": 2.0, "range": 32,
     "only": "#createevenmorerecipes:flyers",
     "about": "Only shoots at flyers, far up: each shot bursts round its target. Use it on open ground. Iron ingots mend it.",
     "does": [("burst", 4, [("damage", 8, "owner"), ("particles", "minecraft:explosion", 2)]), ("sound", "minecraft:entity.firework_rocket.blast", 1.2, 0.7)],
     "beam": "minecraft:smoke", "colors": {"plate": (88, 96, 72), "dark": (52, 56, 48), "brass": (196, 156, 72), "eye": (255, 110, 50)},
     "cubes": [("foot", (-8, 0, -8), (16, 2, 16), "dark"), ("post", (-2, 2, -2), (4, 7, 4), "plate"),
               ("cradle", (-5, 9, -5), (10, 5, 9), "plate", "head"), ("barrel_l", (-4, 11, 4), (2, 2, 12), "dark", "head"),
               ("barrel_r", (2, 11, 4), (2, 2, 12), "dark", "head"), ("drum", (-6, 9, -7), (3, 6, 6), "brass", "head"),
               ("sight", (-1, 14, -1), (2, 3, 2), "eye", "head")],
     "craft": ([" G ", "RBR", "PCP"], {"G": "war_gyro", "R": "war_rotor", "B": "war_barrel",
                                       "P": "#createevenmorerecipes:gated/plates/steel", "C": "combustion_mechanism"})},
    {"id": "flak_cannon", "name": "Flak Cannon", "kind": "gun", "reload": 1.5,
     "about": "Right-click with a round to load it, again to fire the way you look. Flak Rounds burst in the air near flyers; Net Rounds drag them down.",
     "boxes": [((2, 0, 2), (14, 3, 14), "art:dark"), ((6, 3, 7), (10, 9, 11), "art:plate"), ((5, 8, 4), (11, 13, 13), "art:plate"),
               ((6, 9, -6), (10, 12, 4), "art:dark")],
     "art": {"plate": (88, 96, 72), "dark": (52, 56, 48)},
     "ammo": {"createevenmorerecipes:flak_round": {"radius": 4, "particle": "minecraft:explosion",
                                                   "does": [("damage", 12, "owner"), ("sound", "minecraft:entity.generic.explode", 0.8, 1.4)]},
              "createevenmorerecipes:net_round": {"radius": 3, "particle": "minecraft:poof",
                                                  "does": [("ground", 8), ("damage", 2, "owner"), ("sound", "minecraft:entity.fishing_bobber.throw", 1.0, 0.5)]}},
     "craft": ([" B ", "RGR", "PCP"], {"B": "war_barrel", "R": "war_rotor", "G": "war_gyro",
                                       "P": "#createevenmorerecipes:gated/plates/steel", "C": "combustion_mechanism"})},
    # Village Siege II chat 3: the militia
    {"id": "militia_pikeman", "name": "Militia Pikeman", "kind": "guard", "size": (0.6, 1.95), "health": 52, "armor": 12, "damage": 9,
     "speed": 0.28, "range": 12, "repair": "minecraft:bread",
     "about": "A pikeman of the freed hamlets. Use it on the ground to post it: tough and slow, it strikes what comes near its post. "
              "Right-click to have it follow you, again to post it. Sneak and right-click to dismiss it. Bread mends it.",
     "colors": {"skin": (176, 128, 100), "coat": (54, 116, 70), "plate": (150, 156, 166), "leather": (84, 58, 40), "wood": (120, 86, 50), "eye": (30, 40, 30)},
     "cubes": [("leg_l", (0, 0, -2), (4, 12, 4), "leather", "leg_l"), ("leg_r", (-4, 0, -2), (4, 12, 4), "leather", "leg_r"),
               ("body", (-4, 12, -2), (8, 12, 4), "coat"), ("breast", (-4, 16, 2), (8, 7, 1), "plate"),
               ("arm_l", (4, 12, -2), (3, 12, 4), "coat", "arm_l"), ("arm_r", (-7, 12, -2), (3, 12, 4), "coat", "arm_r"),
               ("shaft", (-9, 0, 1), (2, 36, 2), "wood"), ("point", (-9, 36, 1), (2, 5, 2), "plate"),
               ("head", (-4, 24, -4), (8, 8, 8), "skin", "head"), ("helm", (-5, 30, -5), (10, 3, 10), "plate", "head"),
               ("eye", (-3, 28, 4), (2, 1, 1), "eye", "head"), ("eye", (1, 28, 4), (2, 1, 1), "eye", "head")],
     "craft": ([" I ", "EFE", " I "], {"E": "minecraft:emerald", "F": "fire_mechanism", "I": "minecraft:iron_ingot"})},
    {"id": "militia_crossbowman", "name": "Militia Crossbowman", "kind": "guard", "size": (0.6, 1.95), "health": 34, "armor": 6, "damage": 3,
     "speed": 0.3, "range": 18, "every": 2.5, "repair": "minecraft:bread", "beam": "minecraft:crit",
     "does": [("damage", 7, "owner"), ("sound", "minecraft:item.crossbow.shoot", 1.0, 1.0)],
     "about": "A crossbowman of the freed hamlets. Use it on the ground to post it: it shoots hostile mobs it can see. "
              "Right-click to have it follow you, again to post it. Sneak and right-click to dismiss it. Bread mends it.",
     "colors": {"skin": (189, 139, 114), "coat": (146, 108, 52), "plate": (110, 116, 126), "leather": (70, 50, 36), "wood": (120, 86, 50), "eye": (30, 40, 30)},
     "cubes": [("leg_l", (0, 0, -2), (4, 12, 4), "leather", "leg_l"), ("leg_r", (-4, 0, -2), (4, 12, 4), "leather", "leg_r"),
               ("body", (-4, 12, -2), (8, 12, 4), "coat"),
               ("arm_l", (4, 12, -2), (3, 12, 4), "coat", "arm_l"), ("arm_r", (-7, 12, -2), (3, 12, 4), "coat", "arm_r"),
               ("stock", (-2, 17, 2), (3, 3, 10), "wood"), ("bow", (-7, 18, 9), (13, 1, 2), "plate"),
               ("head", (-4, 24, -4), (8, 8, 8), "skin", "head"), ("cap", (-5, 30, -5), (10, 3, 10), "leather", "head"),
               ("eye", (-3, 28, 4), (2, 1, 1), "eye", "head"), ("eye", (1, 28, 4), (2, 1, 1), "eye", "head")],
     "craft": ([" C ", "EFE", " S "], {"E": "minecraft:emerald", "F": "fire_mechanism", "C": "minecraft:crossbow", "S": "minecraft:stick"})},
    {"id": "swivel_gun", "name": "Swivel Gun", "kind": "gun", "reload": 3,
     "about": "A small gun on a post. Right-click with Swivel Shot to load it, right-click again to fire the way you look.",
     "boxes": [((3, 0, 3), (13, 2, 13), "minecraft:block/spruce_planks"), ((6, 2, 6), (10, 9, 10), "minecraft:block/stripped_spruce_log"),
               ((5, 9, 0), (11, 15, 12), "minecraft:block/anvil"), ((4, 10, 11), (12, 14, 14), "minecraft:block/anvil")],
     "ammo": {"createevenmorerecipes:swivel_shot": {"does": [("damage", 14, "owner"), ("knock", "away", 1.0)], "radius": 3, "particle": "minecraft:explosion"}},
     "craft": (["PPF", " S ", "LLL"], {"P": "#createevenmorerecipes:gated/plates/bronze", "F": "fire_mechanism", "S": "minecraft:stick", "L": "#minecraft:logs"})},
    # Dread Trials III chat 2: the arsenal
    {"id": "dread_arbalest", "name": "Dread Arbalest", "kind": "turret", "size": (0.9, 1.1), "health": 44, "armor": 8, "every": 3.0, "range": 28,
     "about": "A long-sighted Dread bow: use it to set it down. It drives one heavy bolt into a far hostile mob and drags at it. Dreadite Shards mend it.",
     "repair": "createevenmorerecipes:dreadite_shard",
     "does": [("damage", 16, "owner"), ("effect", "minecraft:slowness", 3, 1), ("sound", "minecraft:item.crossbow.shoot", 1.0, 0.5)],
     "beam": "minecraft:witch", "colors": {"stone": (38, 22, 52), "metal": (130, 70, 180), "cord": (232, 190, 255)},
     "cubes": [("foot", (-7, 0, -1), (14, 2, 2), "stone"), ("foot2", (-1, 0, -7), (2, 2, 14), "stone"), ("post", (-2, 2, -2), (4, 8, 4), "metal"),
               ("stock", (-2, 10, -7), (4, 3, 15), "stone", "head"), ("bow", (-12, 11, 5), (24, 2, 2), "metal", "head"),
               ("cord", (-11, 12, -1), (22, 1, 1), "cord", "head"), ("bolt", (-1, 13, -2), (2, 1, 13), "cord", "head")],
     "craft": ([" B ", "ISI", " K "], {"B": "minecraft:crossbow", "I": "#createevenmorerecipes:gated/ingots/dreadite", "S": "dread_splinter",
                                       "K": "dread_key"})},
    {"id": "dread_pylon", "name": "Dread Pylon", "kind": "turret", "size": (0.7, 1.5), "health": 40, "armor": 8, "every": 2.5, "range": 9, "all": True,
     "about": "A humming spire: use it to set it down. It lashes every hostile mob close by at once and weakens them. Dreadite Shards mend it.",
     "repair": "createevenmorerecipes:dreadite_shard",
     "does": [("damage", 3, "owner"), ("effect", "minecraft:weakness", 3, 0), ("sound", "minecraft:block.amethyst_block.chime", 0.6, 0.6)],
     "beam": "minecraft:soul_fire_flame", "colors": {"stone": (44, 24, 60), "glow": (210, 140, 255)},
     "cubes": [("base", (-6, 0, -6), (12, 2, 12), "stone"), ("shaft", (-3, 2, -3), (6, 14, 6), "stone"), ("ring", (-4, 16, -4), (8, 2, 8), "glow"),
               ("shard", (-2, 19, -2), (4, 6, 4), "glow", "head")],
     "craft": ([" A ", "ISI", "BBB"], {"A": "minecraft:amethyst_shard", "I": "#createevenmorerecipes:gated/ingots/dreadite", "S": "dread_splinter",
                                       "B": "minecraft:polished_blackstone"})},
    {"id": "sworn_revenant", "name": "Sworn Revenant", "kind": "guard", "size": (0.6, 1.95), "health": 60, "armor": 12, "damage": 9,
     "speed": 0.3, "range": 18, "repair": "createevenmorerecipes:dreadite_shard",
     "about": "A dead knight bound to a post. Use it on the ground to post it: it fights hostile mobs near the post and walks back after. "
              "Right-click to have it follow you, again to post it. Sneak and right-click to dismiss it. Dreadite Shards mend it.",
     "colors": {"bone": (190, 184, 200), "plate": (60, 34, 90), "trim": (150, 90, 200), "eye": (240, 170, 255)},
     "cubes": [("leg_l", (0, 0, -2), (4, 12, 4), "plate", "leg_l"), ("leg_r", (-4, 0, -2), (4, 12, 4), "plate", "leg_r"),
               ("body", (-4, 12, -2), (8, 12, 4), "plate"), ("breast", (-3, 16, 2), (6, 6, 1), "trim"),
               ("arm_l", (4, 12, -2), (3, 12, 4), "bone", "arm_l"), ("arm_r", (-7, 12, -2), (3, 12, 4), "bone", "arm_r"),
               ("head", (-4, 24, -4), (8, 8, 8), "bone", "head"), ("crest", (-1, 32, -4), (2, 3, 8), "trim", "head"),
               ("eye", (-3, 28, 4), (2, 1, 1), "eye", "head"), ("eye", (1, 28, 4), (2, 1, 1), "eye", "head")],
     "craft": ([" K ", "ISI", " W "], {"K": "dread_key", "I": "#createevenmorerecipes:gated/ingots/dreadite", "S": "minecraft:skeleton_skull",
                                       "W": "minecraft:iron_sword"})},
    # Dread Trials III chat 3: the hound companion
    {"id": "warded_hound", "name": "Warded Hound", "kind": "walker", "size": (0.8, 0.9), "health": 40, "armor": 6, "damage": 6,
     "speed": 0.36, "range": 14, "repair": "createevenmorerecipes:warded_jerky",
     "about": "A Dread Hound's collar, bound over with warding herb. Use it on the ground to call the hound: it follows you and bites what is hostile. "
              "Right-click to have it stay or follow. Sneak and right-click to fold it away. Warded Jerky mends it.",
     "colors": {"hide": (58, 38, 78), "mane": (30, 18, 44), "collar": (120, 172, 140), "tooth": (224, 214, 196), "eye": (190, 100, 255)},
     "cubes": [("leg_fl", (2, 0, 3), (3, 7, 3), "mane", "leg_l"), ("leg_fr", (-5, 0, 3), (3, 7, 3), "mane", "leg_r"),
               ("leg_bl", (2, 0, -8), (3, 7, 3), "mane", "leg_r"), ("leg_br", (-5, 0, -8), (3, 7, 3), "mane", "leg_l"),
               ("body", (-5, 7, -9), (10, 7, 13), "hide"), ("ruff", (-6, 7, 1), (12, 9, 5), "mane"),
               ("tail", (-1, 11, -14), (2, 2, 5), "mane"), ("collar", (-4, 10, 6), (8, 6, 1), "collar"),
               ("head", (-4, 9, 6), (8, 7, 6), "hide", "head"), ("muzzle", (-2, 9, 12), (4, 3, 4), "hide", "head"),
               ("fang", (-2, 8, 15), (1, 1, 1), "tooth", "head"), ("fang", (1, 8, 15), (1, 1, 1), "tooth", "head"),
               ("ear", (-4, 16, 7), (2, 3, 1), "mane", "head"), ("ear", (2, 16, 7), (2, 3, 1), "mane", "head"),
               ("eye", (-3, 13, 12), (2, 1, 1), "eye", "head"), ("eye", (1, 13, 12), (2, 1, 1), "eye", "head")],
     "craft": ([" J ", "SHS", " B "], {"J": "warded_jerky", "S": "dread_splinter", "H": "warding_herb", "B": "minecraft:bone_block"})},
    # War Ruins V chat 4: built from the Leviathan's plating
    {"id": "skyguard_turret", "name": "Skyguard Turret", "kind": "turret", "size": (1.0, 1.4), "health": 70, "armor": 14, "every": 1.5, "range": 40,
     "only": "#createevenmorerecipes:flyers",
     "about": "The Flak Turret, rebuilt: it reaches further, fires faster, hits harder and drags flyers down. Use it on open ground. Iron ingots mend it.",
     "does": [("burst", 5, [("damage", 12, "owner"), ("ground", 3), ("particles", "minecraft:explosion", 2)]), ("sound", "minecraft:entity.firework_rocket.large_blast", 1.4, 0.7)],
     "beam": "minecraft:electric_spark", "colors": {"plate": (70, 76, 90), "dark": (42, 40, 48), "brass": (208, 164, 76), "eye": (90, 220, 255)},
     "cubes": [("foot", (-9, 0, -9), (18, 3, 18), "dark"), ("post", (-3, 3, -3), (6, 7, 6), "plate"),
               ("cradle", (-6, 10, -6), (12, 6, 11), "plate", "head"), ("barrel_a", (-5, 11, 5), (2, 2, 13), "dark", "head"),
               ("barrel_b", (-1, 13, 5), (2, 2, 13), "dark", "head"), ("barrel_c", (3, 11, 5), (2, 2, 13), "dark", "head"),
               ("drum", (-8, 10, -8), (3, 7, 7), "brass", "head"), ("drum2", (5, 10, -8), (3, 7, 7), "brass", "head"),
               ("sight", (-1, 16, -2), (2, 4, 2), "eye", "head")],
     "craft": ([" G ", "PTP", "PCP"], {"G": "war_gyro", "T": "flak_turret", "P": "flagship_plating", "C": "combustion_mechanism"})},
    {"id": "escort_drone", "name": "Escort Drone", "kind": "hover", "size": (0.7, 0.6), "health": 36, "armor": 8, "every": 1.0, "range": 20, "fly": 2.8,
     "about": "A small gunship of your own: use it to launch it. It flies beside you and shoots hostile mobs. Iron ingots mend it.",
     "does": [("damage", 5, "owner"), ("sound", "minecraft:entity.blaze.shoot", 0.3, 1.9)], "beam": "minecraft:crit",
     "colors": {"hull": (96, 104, 118), "dark": (46, 44, 48), "brass": (208, 164, 76), "eye": (90, 220, 255)},
     "cubes": [("hull", (-5, 1, -5), (10, 6, 10), "hull"), ("eye", (-3, 3, 5), (6, 2, 1), "eye"),
               ("gun_l", (5, 1, -1), (2, 2, 8), "dark"), ("gun_r", (-7, 1, -1), (2, 2, 8), "dark"),
               ("mast", (-1, 7, -1), (2, 2, 2), "dark"), ("rotor", (-9, 9, -1), (18, 1, 2), "brass", "spin")],
     "craft": ([" R ", "PCP", " G "], {"R": "war_rotor", "P": "flagship_plating", "C": "combustion_mechanism", "G": "war_gyro"})},
]

"""
Melee weapons and tool sets, one entry each: run tools/tables/gen_weapons.py after editing. It writes the items
(GeneratedWeapons.java), art, models, recipes, tags, text and JEI pages. No Java.

  set       id stem: the items are <set>_<piece>
  name      "Ember" -> "Ember Sword"
  material  item id (a bare one is ours) or "#tag": the head of every recipe, and what repairs it
  pieces    any of "sword", "cleaver" (slow, heavy), "hammer" (slowest, hardest), "shield" (blocks), "dagger" (fast), "pickaxe", "axe", "shovel", "hoe";
            or "shape:piece" ("spear:dagger"): a new item <set>_<shape> drawn as that shape of icons_table.py that
            fights and crafts like the piece (named "<name> <Shape>")
  durability, speed (mining), bonus (added attack damage), enchant (enchantability)
  colours   (dark, light) of the head, (r, g, b)
  names     {piece: shown name} where "<name> <Piece>" reads wrong
  optional  mines "iron" | "diamond" (default) | "netherite"; fireproof; stick (the handle item); craft False (loot only)
  on_hit    ("effect", effect id, seconds, level) ("knockback", strength) ("fire", seconds) ("chill", seconds: frozen solid) ("lifesteal", health)
            ("bonus", "#entity type tag", extra damage)
  about     the JEI page and the tooltip line

Example:
  {"set": "ember", "name": "Ember", "material": "minecraft:blaze_rod", "pieces": ["sword", "pickaxe"], "durability": 600,
   "speed": 7.0, "bonus": 2.0, "enchant": 12, "colours": ((140, 50, 10), (255, 180, 60)), "on_hit": [("fire", 4)],
   "about": "Sets what it hits alight."},
"""

SETS = [
    # War Ruins II chat 3
    {"set": "warlord", "name": "Warlord", "material": "warlord_sigil", "pieces": ["hammer"], "durability": 1800, "speed": 7.0, "bonus": 5.0,
     "enchant": 16, "colours": ((110, 24, 24), (232, 188, 72)), "on_hit": [("lifesteal", 2), ("knockback", 0.8)],
     "about": "The Warlord's own maul. Every blow gives a heart back."},
    # Trial Chambers expansion chat 2
    {"set": "gale", "name": "Gale", "material": "overseer_core", "pieces": ["hammer"], "durability": 900, "speed": 6.0, "bonus": 3.0,
     "enchant": 14, "colours": ((70, 140, 150), (196, 240, 232)), "on_hit": [("knockback", 1.6)],
     "about": "Heavy and slow. What it hits is thrown far back."},
    {"set": "copper", "name": "Copper", "material": "#c:ingots/copper", "pieces": ["shield"], "durability": 500, "speed": 1.0, "bonus": 0.0,
     "enchant": 14, "colours": ((138, 74, 50), (222, 132, 88)), "on_hit": [],
     "about": "A shield of hammered copper. Lasts longer than an iron-bound one."},
    # Village Siege chat 3
    {"set": "pavise", "name": "Pavise", "material": "#createevenmorerecipes:gated/plates/bronze", "pieces": ["shield"], "durability": 900,
     "speed": 1.0, "bonus": 0.0, "enchant": 10, "colours": ((40, 62, 104), (188, 150, 90)), "stick": "minecraft:spruce_log",
     "hooks": {"held": [("self_effect", "minecraft:resistance", 2, 0), ("self_effect", "minecraft:slowness", 2, 0)]},
     "about": "A tall siege shield in the town's colours. Behind it you take less harm, but walk slower."},
    # Frozen Vaults chat 3
    {"set": "rimebreaker", "name": "Rimebreaker", "material": "everfrost_shard", "pieces": ["hammer"], "durability": 1100, "speed": 6.0,
     "bonus": 3.5, "enchant": 14, "colours": ((74, 120, 168), (208, 240, 255)),
     "on_hit": [("chill", 5), ("bonus", "#minecraft:freeze_hurts_extra_types", 5.0)],
     "about": "Freezes what it hits solid, and shatters creatures of fire."},
    # Evoker's Court chat 4
    {"set": "hexbane", "name": "Hexbane", "material": "court_shard", "pieces": ["sword"], "durability": 900, "speed": 7.0, "bonus": 2.0,
     "enchant": 16, "stick": "fire_mechanism", "colours": ((70, 40, 110), (170, 250, 150)),
     "on_hit": [("bonus", "#createevenmorerecipes:hexbane", 7.0)], "about": "A blade cut from Court wards. It bites casters and vexes hard."},

    # Drowned Vaults chat 3
    {"set": "anchor", "name": "Anchor", "material": "brine_pearl", "pieces": ["flail"], "durability": 900, "speed": 6.0, "bonus": 3.0,
     "enchant": 14, "colours": ((48, 62, 72), (150, 182, 186)), "on_hit": [("effect", "minecraft:slowness", 4, 2)],
     "hooks": {"hit": [("knock", "toward", 1.0), ("sound", "minecraft:block.chain.hit", 1.0, 0.7)]},
     "about": "A swung anchor. What it hits is dragged toward you and slowed."},

    # War Ruins III chat 3
    {"set": "arc", "name": "Arc", "material": "arc_coil", "pieces": ["sword", "dagger", "hammer"], "durability": 1400, "speed": 6.0,
     "bonus": 3.0, "enchant": 16, "colours": ((34, 80, 130), (170, 236, 255)), "on_hit": [],
     "hooks": {"hit": [("chance", 0.35, [("arc", 6, 5, 3), ("sound", "minecraft:block.respawn_anchor.deplete", 0.6, 1.8)])]},
     "about": "Now and then a blow arcs on to three more hostile mobs nearby."},
    # War Ruins IV chat 1
    {"set": "pneumatic", "name": "Pneumatic", "material": "war_drill", "pieces": ["pickaxe"], "durability": 1500, "speed": 11.0, "bonus": 3.0,
     "enchant": 14, "stick": "combustion_mechanism", "mines": "netherite", "colours": ((70, 76, 90), (196, 204, 220)), "on_hit": [],
     "hooks": {"hit": [("damage", 5, "magic"), ("sound", "minecraft:block.piston.extend", 0.6, 1.6)]},
     "about": "A driven pick: each blow punches through armour and knocks shields down."},
    # War Ruins IV chat 3
    {"set": "borer", "name": "Borer", "names": {"pickaxe": "Borer Drill"}, "material": "borer_drill_bit", "pieces": ["pickaxe"],
     "durability": 2600, "speed": 16.0, "bonus": 6.0, "enchant": 16, "stick": "combustion_mechanism", "mines": "netherite",
     "fireproof": True, "colours": ((82, 88, 100), (236, 170, 60)), "on_hit": [],
     "hooks": {"hit": [("damage", 6, "magic"), ("sound", "minecraft:block.grindstone.use", 0.8, 1.4)],
               "use": [("cooldown", 6), ("dash", 1.6), ("sound", "minecraft:block.piston.extend", 0.8, 0.7)]},
     "about": "The Borer's own drill. Blows punch through armour; use it to lunge forward."},
    # Dread Trials II chat 3
    {"set": "dread", "name": "Dread", "material": "#createevenmorerecipes:gated/ingots/dreadite", "pieces": ["scythe", "shield"],
     "durability": 2200, "speed": 8.0, "bonus": 4.0, "enchant": 18, "mines": "netherite", "fireproof": True, "colours": ((48, 18, 80), (210, 150, 255)),
     "on_hit": [("effect", "minecraft:wither", 3, 1), ("lifesteal", 1)],
     "about": "The scythe withers and drinks life. The shield blocks as well as any."},
    # Village Siege chat 4
    {"set": "warchief", "name": "Warchief", "material": "createevenmorerecipes:warband_pennant", "pieces": ["hammer"], "craft": False,
     "durability": 1200, "speed": 7.0, "bonus": 3.0, "enchant": 16, "colours": ((60, 14, 14), (224, 184, 80)),
     "on_hit": [("knockback", 1.0)], "hooks": {"use": [("cooldown", 12), ("ward", 6), ("sound", "minecraft:entity.ravager.roar", 1.5, 1.2)]},
     "about": "The Warlord's maul. Use it to throw back everything around you and brace yourself."},
    # Trial Chambers IV chat 3
    {"set": "slag", "name": "Slag", "names": {"hammer": "Slag Maul"}, "material": "forge_ember", "pieces": ["hammer"], "durability": 1100,
     "speed": 6.0, "bonus": 3.5, "enchant": 14, "fireproof": True, "colours": ((92, 40, 28), (255, 150, 50)), "on_hit": [("fire", 5)],
     "hooks": {"hit": [("chance", 0.3, [("near", 3, [("knock", "up", 0.6), ("damage", 4, "owner"), ("fire", 3)]),
                                        ("particles", "minecraft:lava", 12), ("sound", "minecraft:block.anvil.land", 0.5, 0.7)])]},
     "about": "Sets what it hits alight. Now and then a blow slams the floor and throws up every hostile mob close by."},
    # Village Siege II chat 3
    {"set": "militia", "name": "Militia", "material": "#createevenmorerecipes:gated/plates/steel", "pieces": ["halberd:cleaver", "flail"],
     "names": {"flail": "Militia War Flail"}, "durability": 1100, "speed": 5.0, "bonus": 2.5, "enchant": 12, "stick": "minecraft:spruce_log",
     "colours": ((70, 78, 90), (200, 206, 214)), "on_hit": [("knockback", 0.8)],
     "about": "The militia's long arms. Each blow drives the foe back."},
    # Village Siege II chat 4
    {"set": "usurper", "name": "Usurper's", "material": "usurpers_sigil", "pieces": ["sword"], "craft": False, "names": {"sword": "Usurper's Blade"},
     "durability": 1800, "speed": 8.0, "bonus": 4.5, "enchant": 18, "fireproof": True, "colours": ((74, 20, 48), (232, 190, 74)),
     "on_hit": [("effect", "minecraft:weakness", 4, 0)],
     "hooks": {"use": [("cooldown", 10), ("dash", 1.4), ("sound", "minecraft:entity.player.attack.sweep", 1.0, 0.7)],
               "kill": [("effect", "minecraft:strength", 5, 0)]},
     "about": "The blade of a stolen crown. Use it to dash forward; every kill makes you stronger for a moment."},
    # Dread Trials III chat 2
    {"set": "gloam", "name": "Gloam", "material": "#createevenmorerecipes:gated/ingots/dreadite", "pieces": ["glaive:sword", "flail"],
     "durability": 2000, "speed": 7.0, "bonus": 4.0, "enchant": 18, "fireproof": True, "stick": "minecraft:breeze_rod", "colours": ((28, 22, 66), (150, 190, 255)),
     "on_hit": [("effect", "minecraft:slowness", 3, 1)],
     "hooks": {"hit": [("chance", 0.3, [("arc", 4, 4, 2), ("sound", "minecraft:block.amethyst_block.hit", 1.0, 0.5)])]},
     "about": "Twilight steel. What it hits is slowed, and now and then the dusk leaps to two foes nearby."},
    # War Ruins V chat 3
    {"set": "sky", "name": "Sky", "material": "#createevenmorerecipes:gated/plates/bronze", "stick": "combustion_mechanism",
     "pieces": ["lance:sword"], "durability": 1200, "speed": 5.0, "bonus": 3.0, "enchant": 14, "colours": ((60, 80, 110), (180, 214, 236)),
     "on_hit": [("bonus", "#createevenmorerecipes:flyers", 8), ("knockback", 0.6)],
     "about": "A long pike for what flies too low. Flyers take far more from it."},
    {"set": "boarding", "name": "Boarding", "material": "#createevenmorerecipes:gated/plates/steel", "stick": "combustion_mechanism",
     "pieces": ["axe:cleaver"], "durability": 1400, "speed": 6.0, "bonus": 3.5, "enchant": 12, "colours": ((74, 76, 82), (208, 160, 96)),
     "on_hit": [("bonus", "#createevenmorerecipes:war_machines", 6)],
     "about": "A heavy boarding axe that splits war machines open."},
    # War Ruins V chat 4
    {"set": "flagship", "name": "Flagship", "material": "flagship_plating", "pieces": ["cannon:hammer"], "craft": False,
     "names": {"cannon": "Leviathan Cannon"}, "durability": 1500, "speed": 4.0, "bonus": 2.0, "enchant": 16,
     "colours": ((60, 66, 80), (232, 188, 90)), "on_hit": [],
     "hooks": {"use": [("cooldown", 4), ("aim", 48, [("burst", 4, [("damage", 14, "owner"), ("ground", 4), ("particles", "minecraft:explosion", 2)])]),
                       ("sound", "minecraft:entity.generic.explode", 1.0, 0.8)]},
     "about": "The flagship's deck gun, cut down to carry. Use it on a mob you look at: a shell bursts round it and drags flyers down."},
]

"""
Finds: fossils, relics, coins, lost parts. One entry each: run tools/tables/gen_treasure.py after editing. An entry gives the item, where it
turns up, who trades it, art, names, tooltip and a JEI page that tells where to look.

An entry is a dict:
  id      "trilobite_fossil"
  rarity  "common" "uncommon" "rare" "epic": the colour of its name
  look    (shape, base RGB, accent RGB); shapes: fossil bone coin tablet vase, or any of items_table.py
  found   a list of  (kind, where, chance[, most at once])   chance 0.05 = 5%
          "chest"  "simple_dungeon"         any chest table of the game (chests/...): abandoned_mineshaft, village/village_mason, ...
          "dig"    "desert_pyramid"         brushing suspicious sand and gravel (archaeology/...); takes the place of what lay there
          "fish"   "treasure"               a rod's catch (gameplay/fishing/...: fish junk treasure); takes the place of the catch
          "mob"    "zombie"                 killed by a player
          "block"  "minecraft:deepslate"    breaking it. Only blocks that cannot be placed and broken again and again: stone, not gravel
          "sift"   "gravel"                 the Kinetic Sifter, with metal meshes; groups of tools/workshop/gen_sifter_recipes.py
          Our own tables: "createevenmorerecipes:name"
  info    what it is and what it is good for, in a sentence
Optional:
  trades  [("mason", 3, "buys", 1, 4)]    who, level, "buys" or "sells", how many, emeralds
  stack   16      most in one slot (default 64)
  name    shown name (default: the id in words)

Example:
  {"id": "trilobite_fossil", "rarity": "uncommon", "look": ("fossil", (150, 136, 116), (92, 78, 62)),
   "found": [("block", "minecraft:deepslate", 0.004), ("dig", "trail_ruins_rare", 0.1), ("chest", "abandoned_mineshaft", 0.15, 2)],
   "trades": [("cartographer", 2, "buys", 1, 3)], "info": "A creature of an old sea, pressed into stone."},

Never let a recipe turn a sifted or traded find into metal (guide/rules.md "No infinite metal"). Finds that open like a chest, maps, a museum:
by hand. Showing them off: storage_table.py ("show") has cases and plinths.

SPARES: loot, trades and a JEI "ways to get it" page for an item that exists already (Create's parts). Nothing is registered.
  item    "create:shaft"
  info    how to get it, in a sentence or two; the found and trade places are added to it
  found, trades   as above ("chest" and "mob" finds are the usual ones; "sift", "dig" and "fish" do not work here)
"""

TREASURE = [
    # ---- Sifting Industry chat 7 ----
    {"id": "ammonite_fossil", "rarity": "uncommon", "look": ("fossil", (150, 136, 116), (92, 78, 62)),
     "found": [("block", "minecraft:stone", 0.001), ("dig", "trail_ruins_common", 0.08)], "info": "A coiled shell pressed into stone."},
    {"id": "trilobite_fossil", "rarity": "uncommon", "look": ("fossil", (120, 112, 108), (70, 62, 58)),
     "found": [("block", "minecraft:deepslate", 0.002), ("sift", "deepslate_gravel", 0.003)], "info": "A creature of an old sea."},
    {"id": "fern_fossil", "rarity": "common", "look": ("tablet", (96, 96, 90), (130, 140, 100)),
     "found": [("sift", "tuff_gravel", 0.004), ("sift", "mud", 0.004)], "info": "A leaf print in slate."},
    {"id": "raptor_bone", "rarity": "rare", "look": ("bone", (214, 204, 176), (150, 136, 110)),
     "found": [("dig", "desert_pyramid", 0.1), ("sift", "sand", 0.001), ("sift", "soul_soil", 0.002)], "info": "The bone of some quick hunter."},
    {"id": "clay_idol", "rarity": "uncommon", "look": ("vase", (176, 106, 72), (230, 190, 120)),
     "found": [("sift", "clay", 0.002), ("chest", "abandoned_mineshaft", 0.12)], "info": "A little figure somebody prayed to."},
    {"id": "old_coin", "rarity": "common", "look": ("coin", (120, 128, 104), (84, 90, 70)),
     "found": [("sift", "sand", 0.003), ("chest", "simple_dungeon", 0.2, 3)], "info": "Money of a lost town, too corroded to spend or smelt."},
    {"id": "silver_coin", "rarity": "uncommon", "look": ("coin", (190, 196, 204), (130, 136, 150)),
     "found": [("sift", "calcite_gravel", 0.002), ("chest", "shipwreck_treasure", 0.25, 2)], "info": "A bright coin with a worn face. It cannot be smelted."},
    {"id": "crown_coin", "rarity": "rare", "look": ("coin", (224, 184, 70), (150, 110, 40)),
     "found": [("chest", "buried_treasure", 0.3)], "info": "A king's coin, worth more whole than melted."},
    {"id": "rune_tablet", "rarity": "epic", "look": ("tablet", (130, 124, 140), (120, 220, 210)),
     "found": [("chest", "stronghold_library", 0.25), ("sift", "deepslate_gravel", 0.0004)], "info": "Carved with letters nobody reads."},
    {"id": "crusted_relic", "rarity": "common", "look": ("vase", (150, 128, 100), (104, 90, 72)),
     "found": [("sift", "gravel", 0.008), ("sift", "sand", 0.008), ("sift", "dirt", 0.006)], "info": "Something old under a crust. An Appraisal Bench cleans it."},
    {"id": "map_corner", "rarity": "uncommon", "look": ("tablet", (212, 188, 140), (150, 110, 70)),
     "found": [("sift", "sand", 0.002), ("sift", "red_sand", 0.002), ("chest", "shipwreck_map", 0.4, 2)], "info": "A torn corner of a map. Four make a Treasure Map."},
    # Frozen Vaults chat 3
    {"id": "everfrost_shard", "name": "Everfrost Shard", "rarity": "rare", "look": ("crystal", (150, 206, 238), (232, 250, 255)),
     "found": [("chest", "igloo_chest", 0.5, 2), ("chest", "ancient_city_ice_box", 0.4, 2)],
     "info": "Ice that never melts, from the Frozen Vaults and other cold places. The Rimebreaker, Rimeweave armour and cleats use it."},
    {"id": "rime_amber", "name": "Rime Amber", "rarity": "uncommon", "look": ("coin", (214, 150, 60), (255, 222, 140)),
     "found": [("chest", "igloo_chest", 0.3, 1), ("dig", "trail_ruins_rare", 0.05)],
     "trades": [("cleric", 3, "buys", 1, 5)], "info": "A drop of resin that froze with a fly in it. Clerics pay well."},
    {"id": "frostbound_tablet", "name": "Frostbound Tablet", "rarity": "epic", "look": ("tablet", (120, 160, 190), (220, 244, 255)),
     "found": [("chest", "ancient_city_ice_box", 0.1, 1)], "trades": [("librarian", 4, "buys", 1, 20)],
     "info": "The log of the wardens who sealed the vaults. It is found best in a Frozen Vaults ominous vault."},
    # Drowned Vaults chat 3
    {"id": "brine_pearl", "name": "Brine Pearl", "rarity": "uncommon", "look": ("coin", (90, 170, 170), (214, 244, 236)),
     "found": [("chest", "shipwreck_treasure", 0.25, 2), ("chest", "underwater_ruin_big", 0.15, 1)],
     "info": "A pearl grown in the Drowned Vaults' brine, found in their chests and vaults. The Anchor Flail, Tidewrought armour and diving kit use it."},
    # Village Siege chat 4
    {"id": "village_deed", "rarity": "uncommon", "look": ("tablet", (206, 188, 140), (120, 40, 36)),
     "found": [("chest", "village/village_weaponsmith", 0.05)],
     "trades": [("cartographer", 2, "buys", 1, 8), ("mason", 3, "buys", 1, 8)],
     "info": "A village's written thanks for holding it. Cartographers and masons pay well for one."},
    # Village Siege II chat 2: the captains' hoards
    {"id": "toll_coin", "rarity": "common", "look": ("coin", (184, 150, 80), (110, 84, 40)),
     "found": [("mob", "createevenmorerecipes:warband_skirmisher", 0.12, 2), ("mob", "createevenmorerecipes:warband_sergeant", 0.5, 3)],
     "trades": [("toolsmith", 2, "buys", 4, 3), ("cartographer", 2, "buys", 3, 3)],
     "info": "Money the Iron Quartermaster squeezed from travellers. Villagers are glad to have it back."},
    {"id": "smugglers_ledger", "rarity": "uncommon", "look": ("tablet", (120, 92, 64), (220, 204, 168)),
     "found": [("mob", "createevenmorerecipes:warband_beastmaster", 1.0, 2), ("mob", "createevenmorerecipes:warband_hound", 0.05)],
     "trades": [("cartographer", 3, "buys", 1, 6), ("librarian", 3, "buys", 1, 6)],
     "info": "Who was paid, and for what. A cartographer or librarian will buy it."},
    {"id": "pit_token", "rarity": "uncommon", "look": ("coin", (150, 160, 170), (176, 72, 56)),
     "found": [("mob", "createevenmorerecipes:warband_shield_bearer", 0.2, 2)],
     "trades": [("weaponsmith", 2, "buys", 1, 3), ("butcher", 2, "buys", 2, 3)],
     "info": "A fighter's tally from the pit. Smiths and butchers pay for them."},
    # Dread Trials III chat 1: what the incursion leaves behind
    {"id": "dread_splinter", "name": "Dread Splinter", "rarity": "uncommon", "look": ("crystal", (120, 50, 170), (230, 180, 255)),
     "found": [("chest", "pillager_outpost", 0.15, 2)], "trades": [("cleric", 2, "buys", 2, 3)],
     "info": "A sliver of the tear the Dread came through. Incursion mobs, camps and Rift Tears leave them; a Dread Beacon and a Ward Brazier are made of them."},
    {"id": "howler_horn", "name": "Howler Horn", "rarity": "rare", "look": ("bone", (190, 150, 205), (110, 60, 130)),
     "found": [("chest", "pillager_outpost", 0.08, 1)], "trades": [("cartographer", 3, "buys", 1, 6)],
     "info": "Taken from Dread Howlers and Rift Marshals. Cartographers pay for proof of where they were."},
    {"id": "hollow_idol", "rarity": "epic", "name": "Hollow Idol", "look": ("vase", (60, 30, 80), (200, 120, 240)),
     "found": [("chest", "pillager_outpost", 0.03, 1)], "trades": [("librarian", 4, "buys", 1, 16)],
     "info": "A crowned figure the Dread's priests carry. Found in the vaults of their camps and watch towers."},
    # Trial Chambers IV chat 3
    {"id": "forge_ember", "name": "Forge Ember", "rarity": "uncommon", "look": ("lump", (170, 60, 24), (255, 190, 80)),
     "found": [("chest", "nether_bridge", 0.25, 2), ("chest", "bastion_other", 0.2, 2), ("chest", "ruined_portal", 0.15, 1),
               ("chest", "trial_chambers/reward", 0.05), ("chest", "trial_chambers/reward_ominous", 0.12, 2)],
     "info": "A coal that never burns out, from the Ember Foundry and the Nether's old halls. The Slag Maul, Foundry armour and Forge Tongs use it."},
    # Trial Chambers IV chat 4: finds in the vanilla chambers
    {"id": "ember_idol", "rarity": "rare", "look": ("vase", (150, 64, 30), (255, 180, 70)),
     "found": [("chest", "trial_chambers/reward", 0.04), ("chest", "trial_chambers/reward_ominous", 0.15)],
     "trades": [("librarian", 4, "buys", 1, 18)], "info": "A little smith of burnt clay. Somebody in the Foundry prayed to it."},
    {"id": "stoker_medal", "rarity": "uncommon", "look": ("coin", (196, 118, 50), (120, 66, 30)),
     "found": [("chest", "trial_chambers/supply", 0.08), ("chest", "trial_chambers/intersection", 0.05)],
     "trades": [("cartographer", 3, "buys", 1, 7)], "info": "A copper medal for a long shift at the furnaces."},
  # War Ruins V chat 1: air salvage (from flyers), worked on the War Salvage Bench
  {"id": "salvaged_rotor", "rarity": "common", "look": ("gear", (122, 128, 140), (176, 132, 60)),
   "found": [("mob", "phantom", 0.3, 2), ("mob", "blaze", 0.1)], "info": "A bent rotor torn from something that flew. Work it on a War Salvage Bench."},
  {"id": "salvaged_wingcloth", "rarity": "common", "look": ("plate", (170, 156, 128), (96, 80, 60)),
   "found": [("mob", "phantom", 0.5, 2), ("mob", "ghast", 0.5)], "info": "Tough cloth from a flyer's wing. Work it on a War Salvage Bench."},
  {"id": "salvaged_altimeter", "rarity": "uncommon", "look": ("coin", (196, 164, 80), (60, 70, 90)),
   "found": [("mob", "phantom", 0.15), ("mob", "ghast", 0.3), ("mob", "vex", 0.2)], "info": "A cracked height gauge from a flyer. Work it on a War Salvage Bench."},
    # Village Siege II chat 4: what the Usurper leaves
    {"id": "usurpers_sigil", "name": "Usurper's Sigil", "rarity": "epic", "look": ("coin", (220, 180, 62), (132, 28, 36)),
     "found": [("mob", "createevenmorerecipes:usurper", 1.0)], "trades": [("weaponsmith", 3, "buys", 1, 20)],
     "info": "The mark of a stolen crown. A Gun Smith Table makes a muzzle of it; a weaponsmith pays dearly."},
]

SPARES = [
    # ---- Small Parts chat 2 ----
    {"item": "create:shaft", "info": "Andesite Alloy makes it at the workbench or the Saw, 40 at a time by Mechanical Crafting. A Basin compacts stripped logs and iron nuggets into it, a Gear Bench cuts more, and a Salvager gets it back from machines.",
     "found": [("chest", "abandoned_mineshaft", 0.35, 8), ("chest", "village/village_toolsmith", 0.4, 6), ("chest", "simple_dungeon", 0.2, 6)],
     "trades": [("toolsmith", 1, "sells", 8, 1), ("wanderer", 1, "sells", 6, 1)]},
    {"item": "create:cogwheel", "info": "A shaft and planks make it; Basins, Gear Benches and Mechanical Crafting make it in batches, and a Salvager gets it back from machines.",
     "found": [("chest", "abandoned_mineshaft", 0.3, 6), ("chest", "village/village_toolsmith", 0.35, 4), ("chest", "simple_dungeon", 0.15, 4)],
     "trades": [("toolsmith", 2, "sells", 6, 1), ("wanderer", 1, "sells", 4, 1)]},
    {"item": "create:large_cogwheel", "info": "A shaft and two planks make it, or a cogwheel and planks; Basins, Gear Benches and Mechanical Crafting make it in batches.",
     "found": [("chest", "abandoned_mineshaft", 0.15, 4), ("chest", "village/village_toolsmith", 0.2, 3)],
     "trades": [("toolsmith", 3, "sells", 4, 1)]},
    {"item": "create:electron_tube", "info": "Polished Rose Quartz on an iron sheet makes it. The Glassworks, Vacuum Sealer, Tube Works and Mechanical Crafting make more for the material.",
     "found": [("chest", "abandoned_mineshaft", 0.08, 2), ("chest", "stronghold_crossing", 0.3, 3), ("chest", "woodland_mansion", 0.2, 3)],
     "trades": [("cleric", 3, "sells", 1, 3), ("wanderer", 2, "sells", 2, 7)]},
    {"item": "create:andesite_alloy", "info": "Andesite and iron or zinc nuggets make it, in a crafting grid or a Mixer. Heated mixing also takes diorite, granite, tuff, deepslate, basalt, blackstone or molten metal.",
     "found": [("chest", "village/village_toolsmith", 0.3, 8), ("chest", "abandoned_mineshaft", 0.25, 8)],
     "trades": [("mason", 2, "sells", 8, 2)]},
    {"item": "create:belt_connector", "info": "Dried Kelp makes it, and so do rubber, leather or hemp cloth.",
     "found": [("chest", "abandoned_mineshaft", 0.15, 3), ("chest", "village/village_toolsmith", 0.2, 2)],
     "trades": [("leatherworker", 3, "sells", 2, 2)]},
    {"item": "create:super_glue", "info": "Slime, iron sheet and iron nuggets make it; a Spout fills an iron sheet with hide glue, and a Mixer takes pine pitch.",
     "found": [("chest", "shipwreck_supply", 0.15, 1)],
     "trades": [("cartographer", 3, "sells", 1, 4)]},
    {"item": "create:propeller", "info": "Iron sheets and Andesite Alloy make it; the Stamping Press and the Extruder make more for the metal.",
     "found": [("chest", "shipwreck_supply", 0.15, 2), ("chest", "village/village_toolsmith", 0.15, 1)],
     "trades": [("toolsmith", 3, "sells", 1, 3)]},
    {"item": "create:whisk", "info": "Iron sheets and Andesite Alloy make it; the Extruder makes more for the metal.",
     "found": [("chest", "village/village_toolsmith", 0.15, 1), ("chest", "simple_dungeon", 0.08, 1)],
     "trades": [("butcher", 3, "sells", 1, 3)]},
    {"item": "create:brass_hand", "info": "Brass sheets and Andesite Alloy make it; the Stamping Press and the Extruder make more for the metal.",
     "found": [("chest", "stronghold_crossing", 0.15, 1), ("chest", "woodland_mansion", 0.15, 1)],
     "trades": [("toolsmith", 4, "sells", 1, 6)]},
    {"item": "createevenmorerecipes:rally_flask", "info": "Liberators drink to it: freed villagers sell it.", "found": [],
     "trades": [("cleric", 4, "sells", 1, 8)]},
    {"item": "createevenmorerecipes:field_dressing", "info": "Freed villagers sell dressings.", "found": [],
     "trades": [("leatherworker", 3, "sells", 2, 6)]},
    {"item": "createevenmorerecipes:peace_banner", "info": "The peace banner flies where a land is free: beat the Usurper, or buy one.", "found": [],
     "trades": [("cartographer", 4, "sells", 1, 16)]},
    {"item": "createevenmorerecipes:hamlet_bunting", "info": "Freed villagers sell bunting for the feast.", "found": [],
     "trades": [("mason", 2, "sells", 4, 3)]},
    # Trial Chambers IV chat 4
    {"item": "createevenmorerecipes:furnace_key_shard", "info": "A shard of the Forgemaster's key, from the Ember Foundry and, rarely, any trial chamber.",
     "found": [("chest", "trial_chambers/supply", 0.1, 2), ("chest", "trial_chambers/reward", 0.04)]},
    # Dread Trials III chat 3: charts to the surface incursions
    {"item": "createevenmorerecipes:gatehouse_chart", "info": "Use it for a map to the nearest Dread Gatehouse. Cartographers sell it, and incursion camps and watch towers keep them.",
     "found": [("chest", "pillager_outpost", 0.2, 1), ("chest", "village/village_cartographer", 0.15, 1)],
     "trades": [("cartographer", 3, "sells", 1, 8), ("wanderer", 2, "sells", 1, 10)]},
    {"item": "createevenmorerecipes:incursion_chart", "info": "Use it for a map to the nearest Dread Incursion Camp or Watch Tower. Cartographers sell it, and pillager outposts hold them.",
     "found": [("chest", "pillager_outpost", 0.2, 1), ("chest", "village/village_cartographer", 0.15, 1)],
     "trades": [("cartographer", 2, "sells", 1, 6)]},
    # Dread Trials III chat 4
    {"item": "createevenmorerecipes:bastion_chart", "info": "Use it for a map to the nearest Dread Bastion. Cartographers sell it, and Dread camps and watch towers sometimes keep one.",
     "found": [("chest", "village/village_cartographer", 0.08, 1), ("chest", "stronghold_library", 0.15, 1)],
     "trades": [("cartographer", 4, "sells", 1, 14), ("wanderer", 2, "sells", 1, 18)]},
]

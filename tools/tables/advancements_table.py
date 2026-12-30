"""
Advancements, one line each: run tools/tables/gen_advancements.py after editing.

A line is (id, icon, parent, title, description[, options]):
  id       "sifting/first_relic": the update's folder and a name. "sifting/root" with parent None starts a tab of its own
  icon     item or block id (a bare one is ours); "tacz:attachment@ns:id" (also in "get") is one TaCZ attachment
  parent   id of the advancement before it
  options  {"get": [items or "#tags"]}    to own one of them (default: the icon)
           {"get": [...], "every": True}  to own all of them
           {"place": "block id"}          to place it
           {"effect": "minecraft:..."}    to have the effect
           {"enter": "structure id" | "#tag" | [ids]}   to set foot in it (a list: in every one)
           {"kill": "entity id" | "#tag" | [ids]}       to kill one (a list: one of each)
           {"frame": "goal" | "challenge"}, {"xp": 100} experience, {"hidden": True}
           {"background": "minecraft:textures/block/stone.png"}   needed for a root

Example:
  ("sifting/root", "wood_sieve", None, "Sifting", "Shake things loose", {"background": "minecraft:textures/block/gravel.png"}),
  ("sifting/deck", "deck_sifter", "sifting/root", "Three Decks", "Place a Deck Sifter", {"place": "deck_sifter", "frame": "goal"}),

By hand: triggers of our own (guide/adding_blocks.md).
"""

ADVANCEMENTS = [
    # Steel Variants chat 10
    ('steel_variants/cip_washer', 'cip_washer', 'steel_variants/hygienic_mixer', 'Squeaky Clean', 'Build a CIP Washer'),
    ('steel_variants/pickling_bath', 'pickling_bath', 'steel_variants/cip_washer', 'In a Pickle', 'Build a Pickling Bath'),
    ('steel_variants/billet_heater', 'induction_billet_heater', 'steel_variants/electrical_steel', 'Red Hot Billet', 'Build an Induction Billet Heater'),
    ('steel_variants/jaw_crusher', 'white_iron_jaw_crusher', 'steel_variants/white_iron', 'Jaws of Iron', 'Build a White Iron Jaw Crusher'),
    ('steel_variants/alloy_tools', 'armour_flywheel_kit', 'steel_variants/armour_steel', 'Kitted Out', 'Get an alloy upgrade kit', {'get': ['createevenmorerecipes:stainless_kit', 'createevenmorerecipes:electrical_lens_kit', 'createevenmorerecipes:weathering_seal_kit', 'createevenmorerecipes:armour_flywheel_kit', 'createevenmorerecipes:white_iron_gear_kit', 'createevenmorerecipes:silal_bearing_kit']}),
    ('steel_variants/armoured_crate', 'armoured_crate_packager', 'steel_variants/armour_steel', 'Special Delivery', 'Build an Armoured Crate Packager'),
    ('steel_variants/full_armour', 'armour_steel_chestplate', 'steel_variants/armour_steel', 'Walking Tank', 'Wear a full set of Armour Steel', {'get': ['createevenmorerecipes:armour_steel_helmet', 'createevenmorerecipes:armour_steel_chestplate', 'createevenmorerecipes:armour_steel_leggings', 'createevenmorerecipes:armour_steel_boots'], 'every': True, 'frame': 'goal'}),
  # Fluid Expansion V chat 2
  ("fluid5/braided_coupling", "braided_coupling", "fluid5/hose_crimper", "Long Reach", "Place a Braided Coupling", {"place": "braided_coupling"}),
  ("fluid5/reinforced_coupling", "reinforced_coupling", "fluid5/braided_coupling", "Under Pressure", "Place a Reinforced Coupling",
   {"place": "reinforced_coupling"}),
  ("fluid5/water_main", "water_main", "fluid5/membrane_press", "Mains Supply", "Lay a Water Main", {"place": "water_main"}),
  ("fluid5/dosing_valve", "dosing_valve", "fluid5/membrane_press", "By the Spoonful", "Place a Dosing Valve", {"place": "dosing_valve"}),
  ("fluid5/gas_holder", "gas_holder", "fluid5/membrane_press", "Hold Your Breath", "Place a Gas Holder", {"place": "gas_holder"}),
    # Culinary III chat 1
    ("culinary3/spit_and_skewer", "rotisserie_chicken", "culinary/root", "Over the Coals", "Own a Rotisserie Chicken and a Souvlaki",
     {"get": ["rotisserie_chicken", "souvlaki"], "every": True}),
    ("culinary3/world_tour", "lamb_tagine", "culinary3/spit_and_skewer", "Around the World in Eight Pots",
     "Own a dish from every hands-on station: ceviche, doner, satay, hummus, schnitzel, pierogi, risotto and tagine",
     {"get": ["ceviche", "doner_kebab", "satay", "hummus", "schnitzel", "pierogi", "risotto", "lamb_tagine"], "every": True, "frame": "challenge", "xp": 100}),
    # Fluid Expansion V: pressure and hydraulics
    ("fluid5/intensifier_pump", "intensifier_pump", "fluid5/membrane_press", "Squeeze Play", "Build an Intensifier Pump"),
    ("fluid5/hydraulic_jack", "hydraulic_jack", "fluid5/intensifier_pump", "Jacked Up", "Place a Hydraulic Jack", {"place": "hydraulic_jack"}),
    ("fluid5/water_monitor", "water_monitor", "fluid5/intensifier_pump", "Crowd Control", "Place a Water Monitor", {"place": "water_monitor"}),
    ("fluid5/pressure_washer", "pressure_washer", "fluid5/membrane_press", "Good Clean Fun", "Get a Pressure Washer"),
    # Culinary III chat 2
    ("culinary3/full_house", "mixed_grill_platter", "culinary/root", "Full House", "Own a Mixed Grill Platter and a Bistro Platter",
     {"get": ["mixed_grill_platter", "bistro_platter"], "every": True}),
    ("culinary3/grand_feast", "whole_roast", "culinary3/full_house", "Invite Everyone", "Own all six Culinary III feasts",
     {"get": ["whole_roast", "taco_platter", "charcuterie_board", "lasagna_tray", "seafood_tower", "barbecue_spread"], "every": True, "frame": "challenge", "xp": 100}),
    # Fluid Expansion V chat 5
    ('fluid5/diving', 'surface_diving_helmet', 'fluid5/membrane_press', 'Deep Breath', 'Make a Surface Diving Helmet'),
    ('fluid5/air_pump', 'diving_air_pump', 'fluid5/diving', 'On the Line', 'Build a Diving Air Pump'),
    ('fluid5/item_flume', 'item_flume', 'fluid5/membrane_press', 'Down the Chute', 'Make an Item Flume'),
    ('fluid5/district_radiator', 'district_radiator', 'fluid5/membrane_press', 'Central Heating', 'Build a District Radiator'),
    ('fluid5/snow_gun', 'snow_gun', 'fluid5/ice_maker', 'Let It Snow', 'Build a Snow Gun'),
    # Small Parts chat 1
    ('small_parts/moving_parts', 'create:propeller', 'fabrication/stamping_press', 'Moving Parts', 'Own a Propeller, a Whisk and a Brass Hand',
     {'get': ['create:propeller', 'create:whisk', 'create:brass_hand'], 'every': True}),
    # Dread trials
    ('dread/root', 'bottle_of_dread', None, 'Dread', 'Brew a Bottle of Dread from the spoils of an ominous trial', {'background': 'minecraft:textures/block/tuff_bricks.png'}),
    ('dread/omen', 'dread_trial_spawner', 'dread/root', 'Marked', 'Carry the Dread Omen into a trial chamber', {'effect': 'createevenmorerecipes:dread_omen'}),
    ('dread/key', 'dread_key', 'dread/omen', 'Purple Key', 'Win a Dread Key from a Dread trial', {'frame': 'goal', 'xp': 100}),
    ('dread/chart', 'dread_chart', 'dread/key', 'X Marks the Spot', 'Get a Dread Chart to a Dread Sanctum'),
    ('dread/guardian', 'guardian_skull', 'dread/chart', 'Guardian Down', 'Take the skull of the Dread Guardian', {'frame': 'challenge', 'xp': 200}),
    ('dread/dreadite', 'dreadite_ingot', 'dread/key', 'Purple Metal', 'Make a Dreadite Ingot'),
    ('dread/ward', 'dread_ward', 'dread/key', 'Ward Off', 'Make a Dread Ward'),
    ('dread/trophies', 'dread_plinth', 'dread/guardian', 'Trophy Room', 'Own all three Dread trophies',
     {'get': ['guardian_skull', 'champion_sigil', 'sanctum_idol'], 'every': True, 'frame': 'goal'}),
    # War Ruins II chat 1: the Iron Legion
    ("war_ruins/legion_sweep", "legion_grenadier_spawn_egg", "war_ruins/root", "Know Your Enemy",
     "Kill one of every Iron Legion soldier, hound and turret", {"kill": ["createevenmorerecipes:legion_grenadier", "createevenmorerecipes:legion_marksman", "createevenmorerecipes:legion_hookman", "createevenmorerecipes:war_hound", "createevenmorerecipes:standard_bearer", "createevenmorerecipes:sentry_turret"], "frame": "goal"}),
    ("war_ruins/siege_walker", "siege_walker_spawn_egg", "war_ruins/legion_sweep", "Walker Down", "Destroy a Siege Walker",
     {"kill": "createevenmorerecipes:siege_walker", "frame": "challenge", "xp": 100}),
    ("war_ruins/warlord", "legion_warlord_spawn_egg", "war_ruins/legion_sweep", "Cut Off the Head", "Defeat the Warlord",
     {"kill": "createevenmorerecipes:legion_warlord", "frame": "challenge", "xp": 100}),
    # War Ruins II chat 3: sieges at home
    ("war_ruins/call_to_arms", "war_horn", "war_ruins/root", "Call to Arms", "Make a War Horn"),
    ("war_ruins/skirmish_held", "skirmish_trophy", "war_ruins/call_to_arms", "Doorstep Skirmish", "Hold a skirmish at your own base",
     {"frame": "goal"}),
    ("war_ruins/siege_held", "siege_trophy", "war_ruins/skirmish_held", "Under Siege", "Hold a siege", {"frame": "goal"}),
    ("war_ruins/great_siege_held", "great_siege_trophy", "war_ruins/siege_held", "Not One Step Back", "Hold a great siege",
     {"frame": "challenge", "xp": 200}),
    ("war_ruins/war_sentry", "war_sentry", "war_ruins/call_to_arms", "Standing Watch", "Make a War Sentry"),
    # Trial Chambers expansion chat 2
    ("trial_rooms/root", "overseer_key_fragment", None, "Deeper Chambers", "Find a piece of the Overseer's key",
     {"background": "minecraft:textures/block/tuff_bricks.png"}),
    ("trial_rooms/key", "overseer_key", "trial_rooms/root", "Four Pieces", "Put an Overseer Key together"),
    ("trial_rooms/inhabitants", "copper_sentry_spawn_egg", "trial_rooms/root", "Who Lives Here", "Kill a Copper Sentry, a Rust Crawler and a Gale Shade",
     {"kill": ["createevenmorerecipes:copper_sentry", "createevenmorerecipes:rust_crawler", "createevenmorerecipes:gale_shade"], "frame": "goal"}),
    ("trial_rooms/overseer", "overseer_core", "trial_rooms/key", "Dismissed", "Defeat the Overseer",
     {"kill": "createevenmorerecipes:overseer", "frame": "challenge", "xp": 100}),
    ("trial_rooms/gale_hammer", "gale_hammer", "trial_rooms/overseer", "Hammer of the Gale", "Forge a Gale Hammer", {"frame": "goal"}),
    # Frozen Vaults chat 2
    ("trial_rooms/shard", "rime_key_shard", "trial_rooms/root", "Cold Iron", "Find a shard of the Rimewarden's key"),
    ("trial_rooms/rime_key", "rime_key", "trial_rooms/shard", "Key of Frost", "Put a Rime Key together"),
    ("trial_rooms/frozen_folk", "rime_husk_spawn_egg", "trial_rooms/shard", "Cold Company",
     "Kill a Rime Husk, an Icebound Sentry, a Frost Weaver and a Sleet Breeze",
     {"kill": ["createevenmorerecipes:rime_husk", "createevenmorerecipes:icebound_sentry", "createevenmorerecipes:frost_weaver",
               "createevenmorerecipes:sleet_breeze"], "frame": "goal"}),
    ("trial_rooms/rimebound", "rimebound_trophy", "trial_rooms/shard", "Unthawed", "Win the Frozen Gauntlet", {"frame": "goal"}),
    ("trial_rooms/rimewarden", "rimewarden_core", "trial_rooms/rime_key", "Spring Comes", "Defeat the Rimewarden",
     {"kill": "createevenmorerecipes:rimewarden", "frame": "challenge", "xp": 100}),
    # Frozen Vaults chat 4
    ("trial_rooms/deep_key", "deep_vault_key", "trial_rooms/rimewarden", "Deeper Still", "Make a Deep Vault Key"),
    ("trial_rooms/hoarfrost_engine", "hoarfrost_heart", "trial_rooms/deep_key", "Shut It Down", "Defeat the Hoarfrost Engine",
     {"kill": "createevenmorerecipes:hoarfrost_engine", "frame": "challenge", "xp": 150}),
    ("trial_rooms/hoarfrost_cannon", "hoarfrost_cannon", "trial_rooms/hoarfrost_engine", "Winter in Your Hands",
     "Build a Hoarfrost Cannon", {"frame": "goal"}),
    # Drowned Vaults chat 2
    ("trial_rooms/tide_shard", "tide_key_shard", "trial_rooms/root", "Salt and Brass", "Find a shard of the Harbourmaster's key"),
    ("trial_rooms/tide_key", "tide_key", "trial_rooms/tide_shard", "Key of the Tide", "Put a Tide Key together"),
    ("trial_rooms/drowned_folk", "brine_husk_spawn_egg", "trial_rooms/tide_shard", "Deck Hands",
     "Kill a Brine Husk, a Sluice Sentry, a Kelp Weaver and a Riptide Breeze",
     {"kill": ["createevenmorerecipes:brine_husk", "createevenmorerecipes:sluice_sentry", "createevenmorerecipes:kelp_weaver",
               "createevenmorerecipes:riptide_breeze"], "frame": "goal"}),
    ("trial_rooms/sluice_champion", "sluice_champion_trophy", "trial_rooms/tide_shard", "Above the Waterline", "Win the Flooding Gauntlet", {"frame": "goal"}),
    ("trial_rooms/harbourmaster", "harbourmaster_core", "trial_rooms/tide_key", "Dock Closed", "Defeat the Drowned Harbourmaster",
     {"kill": "createevenmorerecipes:drowned_harbourmaster", "frame": "challenge", "xp": 100}),
    # Drowned Vaults chat 3
    ("trial_rooms/pearl", "brine_pearl", "trial_rooms/tide_shard", "Brine Pearl", "Find a Brine Pearl"),
    ("trial_rooms/anchor", "anchor_flail", "trial_rooms/pearl", "Anchors Aweigh", "Forge an Anchor Flail", {"frame": "goal"}),
    ("trial_rooms/tidewrought", "tidewrought_chestplate", "trial_rooms/pearl", "Scales of the Deep", "Wear the whole Tidewrought set",
     {"get": ["createevenmorerecipes:tidewrought_%s" % p for p in ("helmet", "chestplate", "leggings", "boots")], "every": True, "frame": "goal"}),
    ("trial_rooms/ballast", "ballast_boots", "trial_rooms/pearl", "Walking the Floor", "Make Ballast Boots"),
    ("trial_rooms/breath", "air_flask", "trial_rooms/pearl", "Deep Breath", "Make an Air Flask"),
    # Trial Chambers expansion chat 3
    ("trial_rooms/archivist", "archivist_trophy", "trial_rooms/root", "Overdue", "Recover the Archivist Trophy from an Archive"),
    ("trial_rooms/broodkeeper", "broodkeeper_trophy", "trial_rooms/root", "Mind the Pens", "Recover the Broodkeeper Trophy from a Menagerie"),
    ("trial_rooms/forgehand", "forgehand_trophy", "trial_rooms/root", "Still Warm", "Recover the Forgehand Trophy from a Forge"),
    ("trial_rooms/curator", "forgehand_trophy", "trial_rooms/forgehand", "Curator", "Own all three chamber trophies",
     {"get": ["createevenmorerecipes:archivist_trophy", "createevenmorerecipes:broodkeeper_trophy",
              "createevenmorerecipes:forgehand_trophy"], "every": True, "frame": "challenge"}),
    # Bad Omen chat 1
    ('omen/root', 'gloomroot', None, 'Bad Seeds', 'Find Gloomroot near a pillager outpost', {'background': 'minecraft:textures/block/dark_oak_planks.png', 'get': ['gloomroot', 'gloomroot_seeds']}),
    ('omen/pulp', 'gloom_pulp', 'omen/root', 'Bitter Mash', 'Mill Gloomroot into Gloom Pulp'),
    ('omen/extract', 'omen_extract_bucket', 'omen/pulp', 'Distilled Dread', 'Mix Omen Extract over a Blaze Burner'),
    ('omen/bottle', 'minecraft:ominous_bottle', 'omen/extract', 'Bottled Trouble', 'Get an Ominous Bottle'),
    ('omen/dire', 'dire_omen_extract_bucket', 'omen/bottle', 'The Worst Omen', 'Concentrate the extract all the way to level V', {'frame': 'challenge', 'xp': 100}),
    ('omen/collector', 'omen_collector', 'omen/root', 'Harvesting Fear', 'Place an Omen Collector', {'place': 'omen_collector'}),
    ('omen/essence', 'omen_essence', 'omen/collector', 'Raw Menace', 'Collect Omen Essence', {'frame': 'goal', 'xp': 50}),
    # Bad Omen chat 2
    ('omen/censer', 'omen_censer', 'omen/bottle', 'Marked on Demand', 'Place an Omen Censer', {'place': 'omen_censer'}),
    ('omen/sensor', 'omen_sensor', 'omen/censer', 'Watching the Signs', 'Place an Omen Sensor', {'place': 'omen_sensor'}),
    ('omen/siren', 'raid_siren', 'omen/sensor', 'Sound the Horn', 'Place a Raid Siren', {'place': 'raid_siren'}),
    ('omen/flask', 'omen_flask', 'omen/bottle', 'Catch This', 'Make an omen flask', {'get': ['omen_flask', 'dire_omen_flask']}),
    ('omen/antidote', 'omen_antidote', 'omen/bottle', 'Second Thoughts', 'Brew an Omen Antidote'),
    ('omen/marked', 'minecraft:ominous_bottle', 'omen/bottle', 'Asking for It', 'Carry Bad Omen', {'effect': 'minecraft:bad_omen'}),
    ('omen/shrine', 'ominous_idol', 'omen/bottle', 'Unwholesome Decor', 'Carve an Ominous Idol'),
    # Frozen Vaults chat 3
    ("trial_rooms/everfrost", "everfrost_shard", "trial_rooms/shard", "Never Melts", "Find an Everfrost Shard"),
    ("trial_rooms/rimebreaker", "rimebreaker_hammer", "trial_rooms/everfrost", "Rimebreaker", "Forge the Rimebreaker", {"frame": "goal"}),
    ("trial_rooms/rimeweave", "rime_chestplate", "trial_rooms/everfrost", "Warm to the Bone", "Own all four pieces of Rimeweave armour",
     {"get": ["createevenmorerecipes:rime_helmet", "createevenmorerecipes:rime_chestplate", "createevenmorerecipes:rime_leggings",
              "createevenmorerecipes:rime_boots"], "every": True, "frame": "goal"}),
    ("trial_rooms/flask", "thermal_flask", "trial_rooms/root", "Hot Drink", "Make a Thermal Flask"),
    ("trial_rooms/tablet", "frostbound_tablet", "trial_rooms/everfrost", "The Wardens' Log", "Recover a Frostbound Tablet",
     {"frame": "challenge", "xp": 100}),
    # TaCZ attachments chat 3
    ("tacz_mods/root", "tacz:attachment@createevenmorerecipes:bronze_dot_sight", None, "Gunsmith's Bench", "Get a TaCZ attachment",
     {"get": ["tacz:attachment"], "background": "minecraft:textures/block/smooth_stone.png"}),
    ("tacz_mods/dot", "tacz:attachment@createevenmorerecipes:steel_holo_sight", "tacz_mods/root", "Red Dot", "Get one of the dot sights",
     {'get': ['tacz:attachment@createevenmorerecipes:bronze_dot_sight', 'tacz:attachment@createevenmorerecipes:steel_holo_sight', 'tacz:attachment@createevenmorerecipes:red_alloy_quick_sight', 'tacz:attachment@createevenmorerecipes:titanium_micro_dot']}),
    ("tacz_mods/eagle_eye", "tacz:attachment@createevenmorerecipes:cryosteel_8x_scope", "tacz_mods/dot", "Eagle Eye", "Get an 8x scope",
     {'get': ['tacz:attachment@createevenmorerecipes:hardened_steel_8x_scope', 'tacz:attachment@createevenmorerecipes:cryosteel_8x_scope'], 'frame': 'goal'}),
    ("tacz_mods/light_show", "tacz:attachment@createevenmorerecipes:titanium_violet_laser", "tacz_mods/root", "Light Show", "Own all four coloured lasers",
     {'get': ['tacz:attachment@createevenmorerecipes:bronze_green_laser', 'tacz:attachment@createevenmorerecipes:red_alloy_red_laser', 'tacz:attachment@createevenmorerecipes:steel_blue_laser', 'tacz:attachment@createevenmorerecipes:titanium_violet_laser'], 'every': True, 'frame': 'goal'}),
    ("tacz_mods/rare_find", "tacz:attachment@createevenmorerecipes:warlord_reflex_sight", "tacz_mods/root", "Not for Sale", "Find an attachment that cannot be made",
     {'get': ['tacz:attachment@createevenmorerecipes:legion_marksman_scope', 'tacz:attachment@createevenmorerecipes:warlord_reflex_sight', 'tacz:attachment@createevenmorerecipes:sentinel_laser', 'tacz:attachment@createevenmorerecipes:dreadnought_compensator', 'tacz:attachment@createevenmorerecipes:overseers_stock'], 'frame': 'goal'}),
    ("tacz_mods/rack", "attachment_rack", "tacz_mods/root", "A Place for Everything", "Place an Attachment Rack",
     {"place": "attachment_rack"}),
    # War Ruins III chat 1
    ("war_ruins/salvage", "salvaged_gearbox", "war_ruins/root", "Spoils of Iron", "Pull salvage from a war machine",
     {"get": ["salvaged_gearbox", "salvaged_gun_tube", "salvaged_optic"]}),
    ("war_ruins/field_gun", "field_cannon", "war_ruins/salvage", "Our Own Guns", "Build a Field Cannon or a Field Mortar",
     {"get": ["field_cannon", "field_mortar"], "frame": "goal"}),
    ("war_ruins/war_machine", "walker_companion", "war_ruins/salvage", "Friendly Iron", "Build a Walker Companion", {"frame": "goal"}),
    ("war_ruins/scout", "scout_drone", "war_ruins/salvage", "Eyes Above", "Build a Scout Drone"),
    # Evoker's Court chat 1
    ("court/root", "torn_court_page", None, "The Evoker's Court", "Take a page from the Court's people",
     {"background": "minecraft:textures/block/dark_oak_planks.png"}),
    ("court/sweep", "court_shard", "court/root", "Know Your Enemy", "Kill every kind of the Court's people",
     {"kill": ["createevenmorerecipes:hex_acolyte", "createevenmorerecipes:bone_binder", "createevenmorerecipes:lantern_keeper", "createevenmorerecipes:relic_delver", "createevenmorerecipes:mirror_illusionist", "createevenmorerecipes:court_guard", "createevenmorerecipes:relic_beast"], "frame": "goal"}),
    ("court/writ", "magister_writ", "court/root", "By Summons", "Put a Magister's Writ together"),
    ("court/magister", "magister_signet", "court/writ", "Court Adjourned", "Defeat the Court Magister",
     {"kill": "createevenmorerecipes:court_magister", "frame": "challenge", "xp": 100}),
    # Evoker's Court chat 2
    ("court/relic", "relic_seal", "court/root", "Old War, New Masters", "Find one of the war relics",
     {"get": ["createevenmorerecipes:relic_medal", "createevenmorerecipes:relic_seal", "createevenmorerecipes:relic_standard", "createevenmorerecipes:relic_charm"]}),
    ("court/ledger", "court_ledger", "court/relic", "Read Between the Lines", "Piece a Court Ledger together",
     {"get": ["createevenmorerecipes:court_ledger"], "frame": "goal"}),
    ("court/key", "court_key", "court/root", "Invitation", "Find a Court Key",
     {"get": ["createevenmorerecipes:court_key"]}),
    # War Ruins III chat 3
    ("war_ruins/colossus", "colossus_trophy", "war_ruins/war_machine", "Giant Killer", "Bring down the Colossus",
     {"kill": ["createevenmorerecipes:colossus"], "frame": "challenge"}),
    ("war_ruins/assault", "assault_trophy", "war_ruins/salvage", "Held to the Last", "Hold a Demolition Charge until it blows",
     {"get": ["createevenmorerecipes:assault_trophy"], "frame": "goal"}),
    ("war_ruins/exosuit", "exosuit_chestplate", "war_ruins/salvage", "Man and Machine", "Put together a full Exosuit",
     {"get": ["createevenmorerecipes:exosuit_helmet", "createevenmorerecipes:exosuit_chestplate", "createevenmorerecipes:exosuit_leggings", "createevenmorerecipes:exosuit_boots"]}),
    ("war_ruins/arc", "arc_sword", "war_ruins/salvage", "Live Wire", "Make an Arc Coil", {"get": ["createevenmorerecipes:arc_coil"]}),
    ("court/herald", "court_shard", "court/root", "Silence the Horn", "Defeat the Herald of the Court",
     {"kill": "createevenmorerecipes:court_herald", "frame": "goal"}),
    ("court/arch", "arch_sigil", "court/root", "Court Dissolved", "Defeat the Arch-Evoker",
     {"kill": "createevenmorerecipes:arch_evoker", "frame": "challenge", "xp": 200}),
    # Evoker's Court chat 4
    ("court/staff", "fang_staff", "court/relic", "Borrowed Power", "Make one of the Court's staves",
     {"get": ["createevenmorerecipes:fang_staff", "createevenmorerecipes:ward_staff", "createevenmorerecipes:vex_staff"]}),
    ("court/hexbane", "hexbane_sword", "court/sweep", "Fight Fire With Fire", "Forge a Hexbane Sword",
     {"get": ["createevenmorerecipes:hexbane_sword"]}),
    ("court/robes", "court_chestplate", "court/sweep", "Court Dress", "Own the full Court Robe",
     {"get": ["createevenmorerecipes:court_helmet", "createevenmorerecipes:court_chestplate", "createevenmorerecipes:court_leggings",
              "createevenmorerecipes:court_boots"], "every": True, "frame": "goal"}),
    ("court/totem", "warding_totem", "court/sweep", "Knock on Wood", "Make a Warding Totem", {"get": ["createevenmorerecipes:warding_totem"]}),
    ("court/lantern", "warding_lantern", "court/sweep", "Not on My Lawn", "Place a Warding Lantern",
     {"place": "warding_lantern", "frame": "goal"}),
    ("court/vex", "bound_vex_jar", "court/sweep", "Turncoat", "Seal a vex in a jar", {"get": ["createevenmorerecipes:bound_vex_jar"]}),
    ("court/trophy", "arch_trophy", "court/arch", "Mantelpiece", "Set up the Arch-Evoker's Trophy", {"place": "arch_trophy"}),
    # War Ruins IV chat 1
    ("war_ruins/tunnel_salvage", "salvaged_drill_bit", "war_ruins/salvage", "Down the Hole", "Pull salvage from a Legion digger",
     {"get": ["createevenmorerecipes:salvaged_drill_bit", "createevenmorerecipes:salvaged_lamp", "createevenmorerecipes:salvaged_canister"]}),
    ("war_ruins/listener", "seismic_listener", "war_ruins/tunnel_salvage", "Ear to the Rock", "Build a Seismic Listener",
     {"get": ["createevenmorerecipes:seismic_listener"]}),
    ("war_ruins/pick", "pneumatic_pickaxe", "war_ruins/tunnel_salvage", "Through the Plate", "Build a Pneumatic Pickaxe",
     {"get": ["createevenmorerecipes:pneumatic_pickaxe"]}),
    ("war_ruins/tunnel_sentry", "tunnel_sentry", "war_ruins/tunnel_salvage", "Hold the Line Below", "Build a Tunnel Sentry",
     {"get": ["createevenmorerecipes:tunnel_sentry"], "frame": "goal"}),
    # War Ruins IV chat 2
    ("war_ruins/foreman", "legion_foreman_spawn_egg", "war_ruins/tunnel_salvage", "Shift's Over", "Bring down the Legion Foreman",
     {"kill": "createevenmorerecipes:legion_foreman", "frame": "goal", "xp": 100}),
    ("war_ruins/diggers", "drill_crawler_spawn_egg", "war_ruins/tunnel_salvage", "Pest Control", "Kill one of every Legion digger and sapper",
     {"kill": ["createevenmorerecipes:" + n for n in ("legion_tunneler", "legion_gas_trooper", "legion_powder_sapper", "legion_lurker", "drill_crawler")],
      "frame": "goal"}),
    # Dread Trials II chat 1
    ('dread/omen3', 'bottle_of_dread_3', 'dread/key', 'Third Omen', 'Brew a Bottle of Dread III', {'frame': 'goal'}),
    ('dread/sigil', 'sigil_embers', 'dread/key', 'Marked Steel', 'Find a sigil', {'get': ['createevenmorerecipes:sigil_%s' % n for n in ('embers', 'frost', 'leech', 'storm', 'bulwark', 'vigor', 'swiftness', 'delving')]}),
    # Village Siege chat 1
    ("village_siege/root", "warband_horn", None, "Village Siege", "Lay hands on a Warband War Horn",
     {"background": "minecraft:textures/block/spruce_planks.png"}),
    ("village_siege/bell", "village_alarm_bell", "village_siege/root", "Ring the Alarm", "Set up a Village Alarm Bell",
     {"place": "village_alarm_bell"}),
    ("village_siege/held", "warband_pennant", "village_siege/root", "Not This Village", "Hold a village through a warband siege",
     {"frame": "challenge", "xp": 100}),
    ("village_siege/sweep", "minecraft:bell", "village_siege/root", "Broken Warband", "Kill every kind of the warband",
     {"kill": ["createevenmorerecipes:warband_skirmisher", "createevenmorerecipes:warband_shield_bearer", "createevenmorerecipes:warband_brute", "createevenmorerecipes:war_drummer", "createevenmorerecipes:warband_houndmaster", "createevenmorerecipes:warband_hound"], "frame": "goal"}),
    # Dread Trials II chat 2
    ('dread/spire_chart', 'spire_chart', 'dread/dread_shrine', 'Higher Ground', 'Get a Spire Chart from a shrine'),
    ('dread/warden', 'minecraft:chain', 'dread/dread_spire', 'Unchained', 'Beat the Chain Warden', {'kill': 'createevenmorerecipes:chain_warden'}),
    ('dread/sovereign', 'champion_sigil', 'dread/warden', 'Long Live Nobody', 'Beat the Dread Sovereign', {'kill': 'createevenmorerecipes:dread_sovereign', 'frame': 'challenge', 'xp': 300}),
    ('dread/gauntlet', 'dread_gauntlet', 'dread/chart', 'Endless', 'Set foot in a Dread Sanctum, where the Gauntlet waits', {'enter': 'createevenmorerecipes:dread_sanctum'}),
    ('dread/monitor', 'dread_monitor', 'dread/gauntlet', 'Keeping Score', 'Make a Dread Monitor'),
    # Village Siege chat 2
    ("village_siege/captain", "warband_horn", "village_siege/root", "Cut Off the Head", "Defeat a Warband Camp Captain",
     {"kill": "createevenmorerecipes:warband_captain", "frame": "goal"}),
    ("village_siege/banner", "warband_war_banner", "village_siege/root", "Their Colours", "Take the War Banner from a Supply Depot",
     {"get": ["createevenmorerecipes:warband_war_banner"]}),
    ("village_siege/camps", "war_table", "village_siege/root", "Scouted", "Find all three kinds of war camp",
     {"enter": ["createevenmorerecipes:forward_camp", "createevenmorerecipes:supply_depot", "createevenmorerecipes:siege_yard"],
      "frame": "challenge"}),
    # Village Siege chat 3
    ("village_siege/guard", "village_guard", "village_siege/root", "Hired Help", "Hire a Village Guard",
     {"get": ["createevenmorerecipes:village_guard"]}),
    ("village_siege/walls", "palisade_gate", "village_siege/root", "Behind the Palisade", "Set a Palisade Gate",
     {"place": "palisade_gate"}),
    ("village_siege/kitchen", "field_kitchen", "village_siege/guard", "Feed the Watch", "Set up a Field Kitchen",
     {"place": "field_kitchen"}),
    ("village_siege/watch", "town_watch_chestplate", "village_siege/guard", "Of the Town Watch", "Get a Town Watch Chestplate",
     {"get": ["createevenmorerecipes:town_watch_chestplate"], "frame": "goal"}),
]

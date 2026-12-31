"""
Armour sets, one entry each: run tools/tables/gen_armor_sets.py after editing. An entry gives the four pieces (<id>_helmet, _chestplate,
_leggings, _boots), their look in the hand and on the body, recipes, enchanting tags, names, tooltips and a JEI page.

An entry is a dict:
  id         "steel"
  points     (3, 7, 6, 3)   armour of helmet, chestplate, leggings, boots (iron 2 6 5 2, diamond 3 8 6 3)
  durability 25             iron 15, diamond 33
  look       ("2A2E33", "5A626B", "9AA3AD", "D8DEE4")   colours from dark to light
  repair     "#gated/plates/steel"   item or tag, for the anvil
  craft      {"P": "#gated/plates/steel"}   P: the armour's plates; with a "C" as well, one core in each piece. Keep the gates: guide/rules.md
  info       what it is, in a sentence. Its bonuses are added to the tooltip and JEI page
Optional:
  tough      2.0            toughness (diamond 2, netherite 3); knockback  0.1  resistance per piece (netherite 0.1); enchant  9  (default 10)
  resists    [("#minecraft:is_fire", 0.6)]    60% less damage of a type or tag with all four on, a quarter of that for each piece
  blocks     ["minecraft:poison"]             all four on: these effects cannot take hold
  does       [("effect", "minecraft:fire_resistance", 15, 1)]   all four on: once a second on the wearer, as in gear_table.py
  name       shown name of the set (default: the id in words)
  names      {piece: shown name} for a piece where "<name> <Piece>" reads wrong
  hooks      {"worn" | "hurt": actions} on the helmet (item_hooks.py): what a set does beyond effects on the wearer

Example (Gas Suit):
  {"id": "gas_suit", "points": (1, 3, 2, 1), "durability": 12, "look": ("2A2A20", "6E6A30", "C8B848", "F0E8A0"),
   "repair": "rubberised_fabric", "craft": {"P": "rubberised_fabric", "C": "thermal_mechanism"}, "blocks": ["minecraft:poison", "minecraft:wither"],
   "info": "Keeps gas and acid off the skin."},

A tank on the back, goggles, boots that push: gear_table.py. By hand: a set with its own model, a jetpack, armour that needs power or fluid.
"""

ARMOR_SETS = [
    {"id": "armour_steel", "points": (3, 8, 6, 3), "durability": 34, "look": ("22261E", "4C5644", "87937A", "C4CDB6"), "tough": 2.5, "knockback": 0.1,
     "repair": "#createevenmorerecipes:gated/plates/armour_steel", "craft": {"P": "armour_plate", "C": "ballistic_plate"},
     "resists": [("#minecraft:is_explosion", 0.6), ("#minecraft:is_projectile", 0.3)], "name": "Armour Steel",
     "info": "Heavy plate that shrugs off blasts and shot."},
    # Industry V chat 2
    {"id": "welder", "points": (2, 6, 5, 2), "durability": 26, "look": ("1E2226", "3A4550", "66788A", "C8A060"), "tough": 1.0,
     "repair": "#createevenmorerecipes:gated/plates/steel", "craft": {"P": "#gated/plates/steel", "C": "minecraft:leather"},
     "resists": [("#minecraft:is_fire", 0.6)], "blocks": ["minecraft:blindness", "minecraft:darkness"],
     "info": "A welder's mask and leathers: fire and glare do little to it."},
    {"id": "rigger", "points": (2, 5, 4, 3), "durability": 24, "look": ("3A2A10", "A86A18", "E8A428", "F4E0A0"), "knockback": 0.15,
     "repair": "#createevenmorerecipes:gated/plates/steel", "craft": {"P": "#gated/plates/steel", "C": "create:belt_connector"},
     "resists": [("#minecraft:is_fall", 0.8)], "does": [("effect", "minecraft:jump_boost", 15, 1)],
     "info": "A rigger's harness and hard hat for work up in the steel."},
    # Industry V chat 4
    {"id": "carbon_composite", "points": (3, 8, 6, 3), "durability": 38, "look": ("0E0F14", "262A36", "424858", "8A93A8"), "tough": 3.0, "knockback": 0.05,
     "repair": "carbon_composite_sheet", "craft": {"P": "carbon_composite_sheet", "C": "carbon_cloth"},
     "resists": [("#minecraft:is_projectile", 0.5), ("#minecraft:is_fall", 0.4)],
     "info": "Light, stiff composite armour that turns shot and takes a landing."},
    # Dread trials chat 3
    {"id": "dreadite", "points": (3, 8, 6, 3), "durability": 40, "look": ("1E0A30", "54288C", "9C48D8", "E8BEFF"), "tough": 3.0,
     "knockback": 0.1, "enchant": 18, "repair": "#createevenmorerecipes:gated/ingots/dreadite",
     "craft": {"P": "#createevenmorerecipes:gated/ingots/dreadite"},
     "resists": [("#minecraft:witch_resistant_to", 0.6)], "blocks": ["minecraft:wither", "minecraft:darkness"],
     "info": "Purple armor from the Dread trials that shrugs off magic, wither and darkness."},
    # War Ruins chat 3
    {"id": "warforged", "points": (3, 8, 6, 3), "durability": 36, "look": ("24201E", "56443C", "8A6A58", "C8A890"), "tough": 2.5,
     "knockback": 0.1, "repair": "warforged_plate", "craft": {"P": "warforged_plate"},
     "resists": [("#minecraft:is_projectile", 0.5), ("#minecraft:is_explosion", 0.5)], "blocks": ["minecraft:weakness"],
     "does": [("effect", "minecraft:strength", 15, 1)],
     "info": "Old soldiers' plate from the ruins: it turns shot and blasts, and the whole set lends strength."},
    # War Ruins II chat 3: the spoils of sieges
    {"id": "legion_officer", "name": "Officer's", "points": (3, 7, 6, 3), "durability": 34, "look": ("141416", "34303A", "8A2A28", "D8B040"),
     "tough": 2.0, "knockback": 0.05, "repair": "legion_insignia", "craft": {"P": "legion_insignia"},
     "resists": [("#minecraft:is_fire", 0.4), ("#minecraft:is_fall", 0.5)], "blocks": ["minecraft:slowness"],
     "does": [("effect", "minecraft:speed", 15, 1)],
     "info": "A Legion officer's coat and helm: light on the feet, hard to burn, and nothing slows the wearer."},
    # Frozen Vaults chat 3
    {"id": "rime", "name": "Rimeweave", "points": (3, 7, 5, 3), "durability": 26, "look": ("1E2E46", "3E6890", "8CC0DC", "E4F8FF"),
     "tough": 1.0, "enchant": 12, "repair": "everfrost_shard", "craft": {"P": "minecraft:leather", "C": "everfrost_shard"},
     "resists": [("#minecraft:is_freezing", 0.6)], "does": ["warm"],
     "info": "Lined with Everfrost, which holds the cold outside: a full set cannot freeze, and its boots grip ice."},
    # Evoker's Court chat 4
    {"id": "court", "name": "Court Robe", "points": (2, 6, 5, 2), "durability": 28, "look": ("160C24", "3A1C58", "6E3C9C", "C8A0F0"),
     "tough": 1.0, "enchant": 20, "repair": "court_shard", "craft": {"P": "court_shard", "C": "fire_mechanism"},
     "resists": [("#minecraft:witch_resistant_to", 0.6)],
     "info": "The Court's own robes, stitched with wards: magic and fangs do far less."},

    # War Ruins III chat 3
    {"id": "exosuit", "points": (3, 8, 6, 3), "durability": 40, "look": ("1C222A", "46505C", "8090A0", "F0A828"), "tough": 3.0,
     "knockback": 0.1, "repair": "war_drive", "craft": {"P": "#createevenmorerecipes:gated/plates/steel", "C": "combustion_mechanism"},
     "resists": [("#minecraft:is_fall", 0.9), ("#minecraft:is_projectile", 0.4)],
     "does": [("effect", "minecraft:speed", 15, 0), ("effect", "minecraft:jump_boost", 15, 1), ("effect", "minecraft:haste", 15, 0)],
     "info": "A powered frame driven by a combustion heart: faster, stronger of leg, and falls barely hurt."},
    # Drowned Vaults chat 3
    {"id": "tidewrought", "points": (3, 7, 5, 3), "durability": 28, "look": ("0C2A2C", "1C5A5A", "3E9C90", "C8F0DC"),
     "tough": 1.0, "enchant": 14, "repair": "brine_pearl", "craft": {"P": "minecraft:prismarine_shard", "C": "brine_pearl"},
     "does": [("effect", "minecraft:conduit_power", 15, 1)],
     "info": "Scales and pearls from the Drowned Vaults: the full set breathes under water and mines as fast there as on land."},
    # Village Siege chat 3
    {"id": "town_watch", "name": "Town Watch", "points": (2, 6, 5, 2), "durability": 26, "look": ("141C2E", "2C4470", "5C7CB0", "D8BC78"),
     "tough": 1.0, "knockback": 0.05, "repair": "#createevenmorerecipes:gated/plates/bronze",
     "craft": {"P": "#createevenmorerecipes:gated/plates/bronze", "C": "fire_mechanism"},
     "resists": [("#minecraft:is_projectile", 0.4)],
     "info": "The watch's blue and brass: arrows and javelins do far less."},
    # War Ruins IV chat 3
    {"id": "deepguard", "points": (3, 8, 6, 3), "durability": 38, "look": ("14201E", "2C4A46", "5C8880", "E0A848"), "tough": 2.5,
     "knockback": 0.1, "repair": "borer_scale", "craft": {"P": "#createevenmorerecipes:gated/plates/steel", "C": "deepguard_core"},
     "resists": [("#minecraft:is_explosion", 0.7), ("#minecraft:is_fire", 0.3)], "blocks": ["minecraft:poison", "minecraft:nausea", "minecraft:wither"],
     "info": "Plate made for the deep: it takes the blast out of a charge and keeps the gas out."},
    # Trial Chambers IV chat 3
    {"id": "foundry", "name": "Foundry", "points": (3, 8, 5, 3), "durability": 30, "look": ("1C1614", "4A342C", "8A5C44", "FFA040"),
     "tough": 1.0, "knockback": 0.05, "enchant": 10, "repair": "forge_ember",
     "craft": {"P": "#createevenmorerecipes:gated/plates/bronze", "C": "forge_ember"},
     "resists": [("#minecraft:is_fire", 0.8)],
     "info": "A smelter's apron in iron: fire and lava do far less. It does nothing against a furnace's heat bursts."},
    # Village Siege II chat 3
    {"id": "liberator", "points": (2, 6, 5, 2), "durability": 28, "look": ("14301C", "2E6A3C", "68A860", "F0C85A"), "tough": 1.0,
     "repair": "create:brass_sheet", "craft": {"P": "create:brass_sheet", "C": "fire_mechanism"},
     "resists": [("#minecraft:is_projectile", 0.35)], "does": [("effect", "minecraft:hero_of_the_village", 15, 1)],
     "info": "The colours of the freed hamlets: arrows count for less and villagers trade kindly."},
    # Dread Trials III chat 2
    {"id": "nightveil", "name": "Nightveil", "points": (3, 6, 5, 3), "durability": 34, "look": ("0C0A1E", "1E2458", "3E5CA8", "A8C8FF"),
     "tough": 1.5, "enchant": 18, "repair": "dreadite_shard", "craft": {"P": "dreadite_shard", "C": "minecraft:phantom_membrane"},
     "resists": [("#minecraft:is_fall", 0.7), ("#minecraft:is_projectile", 0.3)], "blocks": ["minecraft:slowness"],
     "does": [("effect", "minecraft:speed", 15, 1), ("effect", "minecraft:night_vision", 16, 1)],
     "info": "Stalker's weave of the Dread: fleet, quiet-footed, and it sees in the dark."},
    # War Ruins V chat 3
    {"id": "aviator", "names": {"helmet": "Flight Goggles"}, "points": (2, 6, 5, 3), "durability": 28,
     "look": ("181C24", "3A4458", "76869E", "E8C060"), "tough": 1.0, "enchant": 14, "repair": "salvaged_wingcloth",
     "craft": {"P": "salvaged_wingcloth", "C": "combustion_mechanism"},
     "resists": [("#minecraft:is_fall", 0.8), ("#minecraft:is_explosion", 0.6)],
     "hooks": {"worn": [("flyers", 48, [("effect", "minecraft:glowing", 3, 0)])]},
     "info": "Flight leathers. The Flight Goggles make every flyer within 48 blocks glow; falls and blasts hurt far less."},
]

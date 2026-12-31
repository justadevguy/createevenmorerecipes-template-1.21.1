"""
Village sieges, one entry each: run tools/tables/gen_sieges.py after editing. An entry is a war horn that calls a siege on the
village it is blown in, its waves and its reward. It writes the horn (registration, icon, recipe, text, JEI page), the reward
loot table and siege/GeneratedSieges.java. No Java. The event itself is siege/Sieges.java; guide/systems/village-siege.md.

  id        the horn's item id
  name      the horn's name
  siege     the siege's name, on the boss bar
  about     tooltip and JEI page
  bar       boss bar colour: "red" | "purple" | "white" | "yellow" | "green" | "blue" | "pink"
  horn      (dark RGB, light RGB): the vanilla goat horn, recoloured; or instead
  banner    (cloth RGB, trim RGB): a war banner icon
  craft     (pattern, key) as in gear_table.py; left out: no recipe (the horn is found)
  break_    seconds between two waves (default 20)
  rest      minutes before the same village can be besieged again (default 60)
  waves     [[(entity id, how many), ...], ...]: ids are full; ours are lines of enemies_table.py
  reward    [(item, min, max) | (item, min, max, chance)]: the chest the village leaves. Never ore or metal, never a totem
"""
M = "createevenmorerecipes:"

SIEGES = [
    {"id": "warband_horn", "name": "Warband War Horn", "siege": "Warband Siege", "bar": "yellow",
     "about": "Blow it inside a village to call the warband down on it. Four waves; hold the village for its thanks.",
     "horn": ((60, 34, 24), (206, 168, 104)),
     "craft": ([" B ", "BFL", " L "], {"B": "#c:plates/brass", "F": "fire_mechanism", "L": "minecraft:leather"}),
     "waves": [
         [("minecraft:pillager", 3), (M + "warband_skirmisher", 2)],
         [("minecraft:vindicator", 2), (M + "warband_shield_bearer", 2), ("minecraft:pillager", 2)],
         [(M + "warband_houndmaster", 1), (M + "warband_hound", 4), (M + "warband_brute", 1), (M + "warband_skirmisher", 2)],
         [(M + "war_drummer", 1), (M + "warband_shield_bearer", 2), (M + "warband_brute", 2), (M + "warband_skirmisher", 3),
          ("minecraft:vindicator", 2)],
     ],
     "reward": [("minecraft:emerald", 10, 20), ("minecraft:experience_bottle", 4, 8), ("minecraft:arrow", 16, 32),
                ("minecraft:bread", 8, 16), ("warband_pennant", 1, 1), ("minecraft:saddle", 1, 1, 0.35),
                ("minecraft:name_tag", 1, 1, 0.35)]},
    # Village Siege chat 2: taken from a war camp's depot, a harder siege with a richer reward
    {"id": "warband_war_banner", "name": "Warband War Banner", "siege": "Siege of the Banner", "bar": "red",
     "about": "Taken from a war camp. Raise it inside a village and the warband comes for it: five waves, a richer thanks.",
     "banner": ((168, 44, 36), (232, 196, 90)),
     "waves": [
         [(M + "warband_skirmisher", 3), ("minecraft:pillager", 3)],
         [(M + "warband_shield_bearer", 3), ("minecraft:vindicator", 3)],
         [(M + "warband_houndmaster", 2), (M + "warband_hound", 4), (M + "warband_skirmisher", 2)],
         [(M + "warband_brute", 3), (M + "warband_shield_bearer", 2), (M + "war_drummer", 1)],
         [(M + "war_drummer", 2), (M + "warband_brute", 2), (M + "warband_shield_bearer", 3), (M + "warband_skirmisher", 3),
          ("minecraft:ravager", 1)],
     ],
     "reward": [("minecraft:emerald", 20, 32), ("minecraft:experience_bottle", 8, 16), ("minecraft:golden_apple", 2, 4),
                ("minecraft:golden_carrot", 4, 8), ("warband_pennant", 1, 1), ("minecraft:saddle", 1, 1, 0.5),
                ("minecraft:name_tag", 1, 1, 0.5), ("minecraft:enchanted_golden_apple", 1, 1, 0.1)]},
    # Village Siege chat 4: the hardest siege, with engines
    {"id": "warband_great_horn", "name": "Great War Horn", "siege": "The Great Siege", "bar": "purple", "rest": 90, "break_": 30,
     "about": "The warband's last muster: six waves with rams and catapults. Bring walls, guards and friends.",
     "horn": ((40, 14, 14), (224, 184, 80)),
     "craft": ([" B ", "HFH", " B "], {"B": "#c:plates/brass", "F": "fire_mechanism", "H": "warband_war_banner"}),
     "waves": [
         [(M + "warband_skirmisher", 4), (M + "warband_shield_bearer", 2), ("minecraft:pillager", 3)],
         [(M + "siege_ram", 1), (M + "warband_brute", 2), ("minecraft:vindicator", 3)],
         [(M + "warband_houndmaster", 2), (M + "warband_hound", 6), (M + "war_drummer", 1)],
         [(M + "field_catapult", 2), (M + "warband_shield_bearer", 3), (M + "warband_skirmisher", 3)],
         [(M + "siege_ram", 2), (M + "warband_brute", 3), (M + "war_drummer", 2), ("minecraft:ravager", 1)],
         [(M + "siege_ram", 1), (M + "field_catapult", 2), (M + "warband_captain", 1), (M + "warband_shield_bearer", 3),
          (M + "warband_skirmisher", 4)],
     ],
     "reward": [("minecraft:emerald", 32, 48), ("minecraft:experience_bottle", 12, 24), ("minecraft:golden_apple", 3, 5),
                ("warband_siege_trophy", 1, 1), ("village_deed", 2, 4), ("village_ward_banner", 1, 1),
                ("minecraft:enchanted_golden_apple", 1, 1, 0.3)]},
    # Dread Trials III chat 3: the Dread comes for the village
    {"id": "dread_siege_horn", "name": "Dread Siege Horn", "siege": "Dread Siege", "bar": "purple", "rest": 90, "break_": 25,
     "about": "Blow it inside a village and the Dread comes for it: five waves out of the dark.",
     "horn": ((34, 14, 52), (168, 96, 232)),
     "craft": ([" S ", "SHS", " S "], {"S": "dread_splinter", "H": "minecraft:goat_horn"}),
     "waves": [
         [(M + "dread_hound", 4), (M + "dread_stalker", 3)],
         [(M + "dread_sapper", 3), (M + "dread_arbalist", 3), (M + "dread_stalker", 2)],
         [(M + "dread_howler", 2), (M + "dread_hound", 5), (M + "dread_brute", 1)],
         [(M + "dread_priest", 2), (M + "dread_brute", 2), (M + "dread_sapper", 3), (M + "dread_arbalist", 2)],
         [(M + "dread_siege_brute", 1), (M + "dread_priest", 2), (M + "dread_howler", 2), (M + "dread_hound", 4)],
     ],
     "reward": [("minecraft:emerald", 16, 28), ("minecraft:experience_bottle", 8, 16), ("minecraft:golden_apple", 1, 3),
                ("warding_bread", 4, 8), ("hallow_biscuit", 4, 8), ("warding_herb_cuttings", 2, 4), ("dread_splinter", 4, 8),
                ("minecraft:enchanted_golden_apple", 1, 1, 0.1)]},
]

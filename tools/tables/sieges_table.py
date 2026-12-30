"""
Village sieges, one entry each: run tools/tables/gen_sieges.py after editing. An entry is a war horn that calls a siege on the
village it is blown in, its waves and its reward. It writes the horn (registration, icon, recipe, text, JEI page), the reward
loot table and siege/GeneratedSieges.java. No Java. The event itself is siege/Sieges.java; guide/systems/village-siege.md.

  id        the horn's item id
  name      the horn's name
  siege     the siege's name, on the boss bar
  about     tooltip and JEI page
  bar       boss bar colour: "red" | "purple" | "white" | "yellow" | "green" | "blue" | "pink"
  horn      (dark RGB, light RGB): the vanilla goat horn, recoloured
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
]

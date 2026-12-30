"""
Machines and guns the player owns, one entry each: run tools/tables/gen_owned.py after editing. Companions that walk, drones
that hover, turrets, and guns loaded and fired by hand. It writes the registration (GeneratedOwned.java), model, textures, item
icon, loot, recipe, text and JEI page. No Java.

  id, name, about     about: tooltip and JEI page (say how to use it and what it does)
  kind                "walker" (follows you, fights in melee), "hover" (flies beside you), "turret" (stays where unfolded; hangs if used on a ceiling),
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
]

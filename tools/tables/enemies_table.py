"""
Enemies, one entry each: run tools/tables/gen_enemies.py after editing. It writes the registration (GeneratedMobs.java), the
spawn egg, the texture, loot, entity tags, text and JEI page. No Java.

  id, name, about (the JEI page: what it does and how to beat it)
  base      "zombie" | "husk" | "skeleton" | "stray" | "bogged" | "spider" | "breeze" | "pillager" | "vindicator" | "caster" | "wolf" |
            "walker" | "turret"
            It moves, fights and looks like that mob ("caster": an evoker that keeps its distance and only uses "does"; "walker": a big slow-turning war
            machine; "turret": never moves, needs the "turret" power. Those two are painted with "body", "studs", "eyes").
  health; optional armor, speed, damage (0 or left out: the base's), knockback (resistance 0-1), scale, xp
  holds     item id in its hand ("" for none); a banner is worn on the head. Left out: what the base usually carries
  boss      "red" | "purple" | "white" | "yellow" | "green" | "blue" | "pink": a boss bar; never despawns
  egg       (shell colour, spot colour)
  paint     what to paint on the base's texture, colours as (r, g, b). All optional:
            "body": (dark, light) and "legs": (dark, light) recolour; "helmet", "chest", "belt", "sash", "shoulders", "boots",
            "eyes": colour; "studs": colour (rivets; a speckle on spider and breeze, which only take "body" and "studs").
  loot      [(item, min, max)] or [(item, min, max, chance)]  (a chance also asks for a player's kill). Never ore or metal.
  does      a list of powers (distances in blocks, times in ticks unless said):
    ("slam", range, damage, cooldown)          ground slam that throws players up
    ("pull", range, cooldown)                  winds up, then drags players toward itself
    ("lob", "blast", power, cooldown)          throws a charge that bursts (never breaks blocks); a pillager needs "holds"
    ("lob", "cloud:minecraft:poison", radius, cooldown)   ... or leaves a cloud of an effect
    ("arrows", "minecraft:slowness")           its arrows leave a small cloud where they land (bow and crossbow bases)
    ("chill", seconds)                         its hits, shots included, freeze solid as powder snow does (leather protects)
    ("web", range, cooldown)                   a cobweb appears where its target stands
    ("nova", range, damage, cooldown)          2 s warning, then a wave of cold; a lit Rime Brazier shelters and gutters out
    ("on_hit", effect, seconds, level)         its melee hits give an effect (level 0 is I)
    ("lifesteal", share)                       heals this share of the damage it does
    ("buff", radius, effect, level)            gives nearby enemies an effect every 5 seconds
    ("heal", radius, amount, cooldown)         heals nearby enemies
    ("rally", health_share)                    once below that health: nearby enemies get strength and resistance
    ("enrage", health_share)                   once below that health: faster and stronger itself
    ("summon", entity id, count, cooldown)     calls help while few allies are near
    ("blink", cooldown) ("leap", cooldown)     teleports behind its target / jumps at it
    ("mortar", radius, damage, cooldown)       marks the ground under its target, a shell lands 1.5 s later
    ("beam", range, damage, cooldown)          aiming line for 2 s, then a heavy shot; not within 6 blocks
    ("hook", range, cooldown)                  chains one player and drags them in
    ("turret", range, damage, cooldown)        turns slowly and shoots what is in front of it
    ("front_armor", front share, back share)   damage it takes from the front / side and from behind
    ("below", health share, kind, values...)   another ticking power that only starts once that hurt (boss phases)
      A pillager with "mortar" or "beam" keeps its distance instead of shooting its crossbow.
    ("shield",)                                vindicator only: stops hits from the front until it swings or an axe hits it
    ("resist", "projectile"|"fire"|"explosion"|"magic", share of the damage it still takes)
    ("thorns", damage)                         hurts whoever hits it in melee
    ("death_blast", power) ("death_spawn", entity id, count)
    ("custom", name)                           a hand-written one: MobPowers.CUSTOM.put(name, ...)
    ("attack", {...})                          a composed attack: a shape marked on the ground, then actions for who is in it
        shape    "circle" (around itself) "ring" (circle with a safe middle, "inner") "cone" ("angle" 60) "line" ("width" 2)
                 "target" (circle where the target stands) "rain" ("count" 5 circles within "spread" 6 of the target)
        size     radius, or length of a cone or line
        warn 1, every 6 (seconds); range (starts when the target is this near; default: size, or 24 for target and rain), min
        hit      actions, tools/tables/acts.py ("damage", "effect", "knock", "chill", "fire", "summon", "cloud", "blocks" ...)
        warn_sound, sound, particle (ids); hold False: keeps walking while it warns
    Several attacks take turns: a mob warns one at a time.
  phases    [(health share, "line said once" or None, [ticking powers, "attack" included])]: what joins in below that health
A structure's spawner loadouts and arenas name these enemies by their id (structures_table.py).

Example:
  {"id": "ash_guard", "name": "Ash Guard", "base": "vindicator", "health": 40, "armor": 4, "egg": (0x333333, 0xff6600),
   "holds": "minecraft:iron_axe", "paint": {"body": ((30, 20, 20), (130, 80, 60)), "helmet": (90, 90, 100)},
   "does": [("shield",), ("on_hit", "minecraft:weakness", 4, 0)], "loot": [("minecraft:emerald", 0, 2)],
   "about": "Stops hits from the front. Get behind it."},
"""

ENEMIES = [
    # War Ruins II chat 1: the Iron Legion
    {"id": "legion_grenadier", "name": "Legion Grenadier", "base": "pillager", "health": 28, "holds": "minecraft:fire_charge",
     "egg": (0x3b3f46, 0xe08a1e), "paint": {"body": ((28, 30, 34), (112, 116, 108)), "helmet": (70, 74, 82), "sash": (200, 110, 30)},
     "does": [("mortar", 2.5, 9, 90)], "loot": [("minecraft:gunpowder", 0, 2), ("minecraft:emerald", 0, 1)],
     "about": "Marks the ground where you stand, then drops a shell on it. Keep moving, and rush it: it cannot fire up close."},
    {"id": "legion_marksman", "name": "Legion Marksman", "base": "pillager", "health": 22, "holds": "minecraft:spyglass",
     "egg": (0x3b3f46, 0xd03028), "paint": {"body": ((24, 34, 28), (96, 118, 88)), "helmet": (60, 76, 56), "eyes": (230, 40, 30)},
     "does": [("beam", 32, 14, 100)], "loot": [("minecraft:arrow", 1, 4), ("minecraft:emerald", 0, 1)],
     "about": "A red line shows where it aims. Break line of sight or raise a shield. It cannot aim at anything close."},
    {"id": "legion_hookman", "name": "Legion Hookman", "base": "vindicator", "health": 36, "armor": 4,
     "holds": "minecraft:iron_hoe", "egg": (0x3b3f46, 0x8a8f99),
     "paint": {"body": ((34, 28, 24), (124, 104, 84)), "belt": (130, 134, 142), "shoulders": (100, 104, 112)},
     "does": [("hook", 16, 100)], "loot": [("minecraft:chain", 0, 2), ("minecraft:emerald", 0, 1)],
     "about": "Throws a chain and drags you out of cover. Get behind a wall while the chain is drawn."},
    {"id": "war_hound", "name": "War Hound", "base": "wolf", "health": 14, "speed": 0.36, "damage": 4,
     "egg": (0x2c2c30, 0xb02822), "paint": {"body": ((14, 12, 14), (116, 92, 84)), "studs": (160, 40, 32)},
     "does": [("leap", 50)], "loot": [("minecraft:bone", 0, 2), ("minecraft:leather", 0, 1)],
     "about": "Fast, leaps, and hunts in packs. Fight them in a doorway."},
    {"id": "standard_bearer", "name": "Standard Bearer", "base": "vindicator", "health": 44, "armor": 6,
     "holds": "minecraft:red_banner", "egg": (0x8c2420, 0xd8b040),
     "paint": {"body": ((60, 14, 14), (172, 52, 44)), "helmet": (200, 164, 60), "sash": (216, 176, 64)},
     "does": [("buff", 12, "minecraft:strength", 0), ("buff", 12, "minecraft:resistance", 0), ("buff", 12, "minecraft:speed", 0)],
     "loot": [("minecraft:emerald", 1, 3), ("createevenmorerecipes:rally_flask", 1, 1, 0.3)],
     "about": "Every soldier near it hits harder, moves faster and takes less damage. Kill it first."},
    {"id": "sentry_turret", "name": "Sentry Turret", "base": "turret", "health": 50, "armor": 8, "knockback": 1,
     "egg": (0x5a5e66, 0xe03020), "paint": {"body": ((36, 38, 44), (128, 134, 144)), "eyes": (240, 60, 30)},
     "does": [("turret", 20, 5, 12), ("front_armor", 0.3, 2.0), ("death_blast", 1.5)],
     "loot": [("minecraft:redstone", 1, 3), ("minecraft:arrow", 2, 6), ("createevenmorerecipes:salvaged_gun_tube", 1, 1),
              ("createevenmorerecipes:salvaged_gearbox", 1, 2), ("createevenmorerecipes:salvaged_optic", 0, 1)],
     "about": "Deadly and armoured in front but slow to turn. Circle behind it: the vent on its back takes double damage."},
    {"id": "siege_walker", "name": "Siege Walker", "base": "walker", "health": 300, "armor": 10, "speed": 0.22, "damage": 12,
     "knockback": 1, "boss": "yellow", "egg": (0x40444c, 0xffa020),
     "paint": {"body": ((30, 34, 30), (110, 122, 100)), "studs": (196, 160, 70), "eyes": (255, 150, 30)},
     "does": [("front_armor", 0.35, 1.5), ("slam", 5, 10, 120), ("mortar", 3.5, 12, 100),
              ("below", 0.5, "summon", "createevenmorerecipes:legion_grenadier", 2, 400), ("enrage", 0.25),
              ("death_blast", 3)],
     "loot": [("createevenmorerecipes:salvaged_gun_tube", 2, 3), ("createevenmorerecipes:salvaged_gearbox", 3, 5),
              ("createevenmorerecipes:salvaged_optic", 1, 2), ("minecraft:emerald", 8, 16), ("createevenmorerecipes:warforged_plate", 1, 2),
              ("createevenmorerecipes:field_dressing", 2, 4)],
     "about": "A walking war machine. Its armour turns most hits; the glowing core on its back does not. It turns slowly."},
    {"id": "legion_warlord", "name": "The Warlord", "base": "vindicator", "health": 350, "armor": 12, "damage": 9,
     "knockback": 0.9, "scale": 1.4, "boss": "red", "holds": "minecraft:netherite_axe", "egg": (0x1c1c20, 0xd8b040),
     "paint": {"body": ((14, 12, 16), (96, 30, 30)), "legs": ((16, 16, 20), (70, 70, 80)), "helmet": (216, 176, 64),
               "sash": (216, 176, 64), "shoulders": (200, 164, 60), "eyes": (255, 70, 20), "studs": (230, 190, 80)},
     "does": [("slam", 5, 9, 140), ("rally", 0.66), ("below", 0.66, "summon", "createevenmorerecipes:war_hound", 3, 300),
              ("below", 0.66, "mortar", 3, 10, 120), ("below", 0.33, "leap", 60), ("below", 0.33, "hook", 16, 90),
              ("enrage", 0.33)],
     "loot": [("minecraft:emerald", 16, 32), ("createevenmorerecipes:warforged_plate", 2, 4),
              ("minecraft:totem_of_undying", 1, 1), ("createevenmorerecipes:warlord_sigil", 1, 1)],
     "about": "Commander of the Iron Legion, in three phases: the axe and ground slam, then hounds and shells, then a "
              "frenzy of leaps and chains."},
    # Trial Chambers expansion chat 2: the chambers' inhabitants and the Overseer
    {"id": "copper_sentry", "name": "Copper Sentry", "base": "vindicator", "health": 34, "armor": 8, "holds": "minecraft:iron_axe",
     "egg": (0xc06c4a, 0x4aa58c), "paint": {"body": ((110, 58, 40), (214, 128, 90)), "helmet": (78, 160, 134), "shoulders": (90, 150, 128),
                                          "studs": (232, 170, 120), "eyes": (120, 255, 200)},
     "does": [("shield",), ("resist", "projectile", 0.4)], "loot": [("minecraft:redstone", 0, 2), ("minecraft:emerald", 0, 1),
                                                                     ("createevenmorerecipes:copper_sentry_trophy", 1, 1, 0.02)],
     "about": "A walking copper guard. It turns arrows and stops hits from the front. Strike when it swings, or use an axe."},
    {"id": "rust_crawler", "name": "Rust Crawler", "base": "spider", "health": 18, "armor": 4, "damage": 3, "scale": 0.8,
     "egg": (0x8a4a28, 0x3b6b5a), "paint": {"body": ((80, 40, 20), (178, 104, 62)), "studs": (86, 162, 134)},
     "does": [("on_hit", "minecraft:weakness", 5, 0), ("death_blast", 1.0)], "loot": [("minecraft:string", 0, 2), ("minecraft:redstone", 0, 2)],
     "about": "A small rusted spider that saps your strength and bursts when it dies. Kill it from a step away."},
    {"id": "gale_shade", "name": "Gale Shade", "base": "stray", "health": 24, "holds": "minecraft:bow", "egg": (0x9fc4d0, 0x35506a),
     "paint": {"body": ((40, 66, 92), (168, 206, 220)), "eyes": (230, 250, 255)},
     "does": [("arrows", "minecraft:levitation"), ("blink", 140)],
     "loot": [("minecraft:wind_charge", 0, 2), ("minecraft:breeze_rod", 0, 1, 0.25), ("createevenmorerecipes:gale_shade_trophy", 1, 1, 0.02)],
     "about": "Flickers behind you, and its arrows leave clouds that lift you into the air. Do not stand still."},
    {"id": "overseer", "name": "The Overseer", "base": "vindicator", "health": 320, "armor": 10, "damage": 9, "knockback": 0.9,
     "scale": 1.5, "boss": "green", "holds": "minecraft:netherite_axe", "egg": (0x2f5d50, 0xe0884e),
     "paint": {"body": ((30, 66, 56), (112, 188, 158)), "legs": ((96, 52, 36), (190, 112, 76)), "helmet": (222, 132, 88),
               "sash": (232, 190, 110), "shoulders": (214, 128, 84), "eyes": (170, 255, 220), "studs": (240, 190, 130)},
     "does": [("slam", 5, 9, 130), ("pull", 12, 160), ("below", 0.66, "summon", "createevenmorerecipes:rust_crawler", 3, 300),
              ("below", 0.66, "lob", "cloud:minecraft:poison", 2.5, 110), ("below", 0.33, "leap", 70),
              ("below", 0.33, "summon", "createevenmorerecipes:copper_sentry", 2, 500), ("enrage", 0.25), ("death_blast", 2)],
     "loot": [("createevenmorerecipes:overseer_core", 1, 2), ("minecraft:emerald", 12, 24), ("minecraft:totem_of_undying", 1, 1, 0.25)],
     "about": "Master of the chambers, woken with an Overseer Key. Slams and pulls, then calls crawlers and throws poison, then "
              "leaps and calls sentries."},
# Frozen Vaults chat 2: the wing's inhabitants and the Rimewarden
    {"id": "rime_husk", "name": "Rime Husk", "base": "husk", "health": 28, "armor": 4, "egg": (0xbfe6f2, 0x4a6e8a),
     "paint": {"body": ((58, 92, 116), (186, 222, 236)), "legs": ((46, 66, 90), (120, 160, 184)), "eyes": (200, 250, 255), "studs": (236, 250, 255)},
     "does": [("chill", 3), ("on_hit", "minecraft:slowness", 3, 0)],
     "loot": [("minecraft:snowball", 0, 3), ("minecraft:ice", 0, 2)],
     "about": "A husk the cold kept. Its blows freeze you solid and slow you. Wear leather, or stand by a brazier."},
    {"id": "icebound_sentry", "name": "Icebound Sentry", "base": "vindicator", "health": 34, "armor": 8,
     "holds": "minecraft:iron_axe", "egg": (0x8fb8d0, 0x2c4a66),
     "paint": {"body": ((38, 66, 92), (134, 184, 208)), "helmet": (196, 232, 244), "shoulders": (170, 214, 232),
               "studs": (232, 250, 255), "eyes": (150, 235, 255)},
     "does": [("shield",), ("chill", 3), ("resist", "projectile", 0.4)],
     "loot": [("minecraft:emerald", 0, 2), ("minecraft:blue_ice", 0, 1, 0.3)],
     "about": "A guard frozen at its post. It stops hits from the front until it swings, and its axe freezes."},
    {"id": "frost_weaver", "name": "Frost Weaver", "base": "spider", "health": 22, "armor": 2, "egg": (0xd8f2fa, 0x5a86a8),
     "paint": {"body": ((96, 132, 156), (214, 242, 250)), "studs": (250, 254, 255)},
     "does": [("web", 12, 140), ("chill", 2)], "loot": [("minecraft:string", 0, 3), ("minecraft:snowball", 0, 2)],
     "about": "Spins a web where you stand, then comes for you. Cut free with a sword; its bite freezes."},
    {"id": "sleet_breeze", "name": "Sleet Breeze", "base": "breeze", "health": 30, "egg": (0xe4f6fc, 0x6a9cc4),
     "paint": {"body": ((70, 110, 150), (220, 244, 252)), "studs": (246, 254, 255)},
     "does": [("chill", 4)], "loot": [("minecraft:wind_charge", 0, 3), ("minecraft:breeze_rod", 0, 1, 0.3)],
     "about": "Its wind charges carry sleet that freezes whoever they hit. It turns arrows away: get in close."},
    {"id": "rimewarden", "name": "The Rimewarden", "base": "vindicator", "health": 360, "armor": 10, "damage": 9,
     "knockback": 0.9, "scale": 1.6, "boss": "blue", "holds": "minecraft:diamond_axe", "egg": (0x1f4a66, 0xaee6f8),
     "paint": {"body": ((26, 54, 84), (122, 180, 212)), "legs": ((40, 60, 80), (110, 150, 176)), "helmet": (210, 244, 255),
               "sash": (130, 220, 245), "shoulders": (188, 232, 248), "eyes": (120, 255, 255), "studs": (240, 252, 255)},
     "does": [("chill", 3), ("slam", 5, 8, 130), ("nova", 14, 8, 280),
              ("below", 0.66, "summon", "createevenmorerecipes:rime_husk", 3, 320), ("below", 0.66, "mortar", 2.5, 7, 100),
              ("below", 0.33, "leap", 70), ("below", 0.33, "summon", "createevenmorerecipes:icebound_sentry", 2, 500),
              ("enrage", 0.25), ("death_blast", 2)],
     "loot": [("createevenmorerecipes:rimewarden_core", 1, 2), ("minecraft:emerald", 12, 24),
              ("minecraft:totem_of_undying", 1, 1, 0.25)],
     "about": "Keeper of the Frozen Vaults, woken with a Rime Key. Light the braziers: stand by one when it draws breath, or "
              "the cold takes you. It later calls husks and drops ice from above, then leaps and calls sentries."},
    # Frozen Vaults chat 4: the second boss
    {"id": "hoarfrost_engine", "name": "The Hoarfrost Engine", "base": "walker", "health": 420, "armor": 12, "speed": 0.2,
     "damage": 11, "knockback": 1, "boss": "white", "egg": (0x2a3c52, 0x9ff0ff),
     "paint": {"body": ((28, 44, 64), (128, 170, 196)), "studs": (214, 244, 255), "eyes": (110, 250, 255)},
     "does": [("front_armor", 0.45, 1.5), ("chill", 4), ("slam", 5, 10, 130), ("beam", 32, 12, 120),
              ("below", 0.66, "turret", 24, 6, 14), ("below", 0.66, "mortar", 3, 9, 110),
              ("below", 0.33, "nova", 14, 9, 260), ("below", 0.33, "summon", "createevenmorerecipes:icebound_sentry", 2, 500),
              ("enrage", 0.25), ("death_blast", 3)],
     "loot": [("createevenmorerecipes:salvaged_gun_tube", 1, 2), ("createevenmorerecipes:salvaged_gearbox", 2, 4),
              ("createevenmorerecipes:salvaged_optic", 1, 2), ("createevenmorerecipes:hoarfrost_heart", 1, 2), ("minecraft:emerald", 16, 28),
              ("minecraft:totem_of_undying", 1, 1, 0.5)],
     "about": "A war machine the ice kept, woken with a Deep Vault Key. Its front turns blows: get behind it. Break sight when "
              "the red line shows. Hurt, it turns a turret on you and drops shells; near death it breathes cold, so keep a "
              "brazier lit."},
]

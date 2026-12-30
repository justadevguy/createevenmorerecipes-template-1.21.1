"""
Enemies, one entry each: run tools/tables/gen_enemies.py after editing. It writes the registration (GeneratedMobs.java), the
spawn egg, the texture, loot, entity tags, text and JEI page. No Java.

  id, name, about (the JEI page: what it does and how to beat it)
  base      "zombie" | "husk" | "skeleton" | "stray" | "bogged" | "spider" | "breeze" | "pillager" | "vindicator" | "caster" | "illusioner" | "ravager" | "wolf" |
            "walker" | "turret" | "drone" | "body"
            "body": a model and weak points of its own, see "body" below
            It moves, fights and looks like that mob ("caster": an evoker that keeps its distance and only uses "does"; "walker": a big slow-turning war
            machine; "turret": never moves, needs the "turret" power; "drone": flies over the nearest war machine or its target. Those three are painted with "body", "studs", "eyes").
  health; optional armor, speed, damage (0 or left out: the base's), knockback (resistance 0-1), scale, xp
  holds     item id in its hand ("" for none); a banner is worn on the head. Left out: what the base usually carries
  boss      "red" | "purple" | "white" | "yellow" | "green" | "blue" | "pink": a boss bar; never despawns
  egg       (shell colour, spot colour)
  paint     what to paint on the base's texture, colours as (r, g, b). All optional:
            "body": (dark, light) and "legs": (dark, light) recolour; "helmet", "chest", "belt", "sash", "shoulders", "boots",
            "eyes": colour; "studs": colour (rivets; a speckle on spider and breeze, which only take "body" and "studs").
  loot      [(item, min, max)] or [(item, min, max, chance)]  (a chance also asks for a player's kill). Never ore or metal.
  body      with base "body": a boss (or any mob) with its own box model and weak points (boxmodel.py: cubes, colours, anims)
              "size": (width, height) of the hitbox in blocks     "cubes": [...]   "colors": {name: (r, g, b)}
              "fly": height it keeps over its target (default 0: it walks)     "shadow": radius
              "guarded": share of damage the body takes while a part holds (0.3)
              "parts": [{"at": (left, up, forward) blocks from the feet, "size": (w, h), "health": hp,
                         "cubes": [names hidden when broken], "stops": "beam" | "mortar" | "summon" | any power of "does",
                         "drops": [item ids], "say": "shown to players near when it breaks"}]
            "walk" speed is "speed" (0: it stands). "paint" is not used.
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
    ("death_blast", power) ("death_spawn", entity id, count)   (vexes so called fade after 45 s)
    ("burrow", radius, damage, cooldown)       digs in (unharmed) and bursts up under its target, the spot marked first
    ("mines", range, cooldown)                 drops a Legion Mine (triggers_table.py) behind it (needs mob griefing)
    ("aegis", radius, share)                   war machines that near take only this share of damage
    ("warded", ally id, radius, share)         while such an ally lives that near, only this share of damage gets through
    ("bodyguard", radius)                      stands between the nearest spellcaster and its enemy and lends it resistance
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
    # Evoker's Court chat 1: the Court's people and the Magister
    {"id": "hex_acolyte", "name": "Hex Acolyte", "base": "caster", "health": 26, "egg": (0x2a1640, 0x8fe060),
     "paint": {"body": ((34, 18, 52), (122, 84, 158)), "sash": (130, 220, 80), "eyes": (150, 255, 90)},
     "does": [("attack", {"shape": "target", "size": 2.5, "warn": 1.5, "every": 6, "range": 18, "particle": "minecraft:witch",
                          "warn_sound": "minecraft:entity.evoker.prepare_attack", "sound": "minecraft:entity.evoker.cast_spell",
                          "hit": [("damage", 6, "magic"), ("effect", "minecraft:weakness", 6, 0),
                                  ("effect", "minecraft:slowness", 4, 1), ("cloud", "minecraft:poison", 2.5, 4)]})],
     "loot": [("createevenmorerecipes:court_shard", 0, 1), ("minecraft:emerald", 0, 1),
              ("createevenmorerecipes:torn_court_page", 1, 1, 0.25)],
     "about": "Curses the ground you stand on: step off the ring before it closes, or be slowed and weakened."},
    {"id": "dug_up_soldier", "name": "Dug-Up Soldier", "base": "skeleton", "health": 18, "armor": 4,
     "holds": "minecraft:iron_sword", "egg": (0x6e6252, 0x3b3f46),
     "paint": {"body": ((66, 56, 42), (178, 162, 130)), "helmet": (74, 80, 72), "belt": (110, 70, 40)},
     "does": [("resist", "projectile", 0.6)], "loot": [("minecraft:bone", 0, 2)],
     "about": "A soldier of the old war, raised by a Bone Binder. Arrows mostly pass between its ribs."},
    {"id": "bone_binder", "name": "Bone Binder", "base": "caster", "health": 30, "egg": (0x2a1640, 0xd8d0b8),
     "paint": {"body": ((40, 30, 34), (150, 134, 120)), "sash": (222, 214, 190), "shoulders": (200, 192, 170), "eyes": (240, 240, 200)},
     "does": [("summon", "createevenmorerecipes:dug_up_soldier", 2, 300)],
     "loot": [("createevenmorerecipes:court_shard", 0, 1), ("minecraft:bone", 1, 3),
              ("createevenmorerecipes:torn_court_page", 1, 1, 0.25)],
     "about": "Raises Dug-Up Soldiers for as long as it lives. Get past them and cut it down."},
    {"id": "lantern_keeper", "name": "Lantern Keeper", "base": "caster", "health": 28, "egg": (0x2a1640, 0x60e8e0),
     "paint": {"body": ((14, 40, 52), (70, 140, 156)), "helmet": (40, 90, 104), "sash": (120, 240, 232), "eyes": (170, 255, 250)},
     "does": [("buff", 10, "minecraft:resistance", 0), ("buff", 10, "minecraft:regeneration", 0),
              ("death_spawn", "minecraft:vex", 3)],
     "loot": [("createevenmorerecipes:court_shard", 0, 2), ("minecraft:glowstone_dust", 0, 2),
              ("createevenmorerecipes:torn_court_page", 1, 1, 0.25)],
     "about": "Wards everything near it, and its lantern lets out three vexes when it breaks. Kill it first, then deal with them."},
    {"id": "relic_delver", "name": "Relic Delver", "base": "pillager", "health": 26, "armor": 2, "holds": "minecraft:brush",
     "egg": (0x2a1640, 0xc08a40), "paint": {"body": ((52, 36, 20), (160, 122, 78)), "helmet": (170, 140, 70), "belt": (96, 50, 120)},
     "does": [("lob", "blast", 1.6, 70)],
     "loot": [("minecraft:gunpowder", 0, 2), ("createevenmorerecipes:court_shard", 0, 1),
              ("createevenmorerecipes:torn_court_page", 1, 1, 0.25)],
     "about": "Throws the old charges it digs up. They never break blocks. Close in: it cannot throw at arm's length."},
    {"id": "mirror_illusionist", "name": "Mirror Illusionist", "base": "illusioner", "health": 36, "egg": (0x2a1640, 0xd070e0),
     "paint": {"body": ((56, 14, 60), (170, 84, 176)), "sash": (230, 230, 250), "eyes": (240, 150, 255)},
     "does": [("blink", 160), ("on_hit", "minecraft:nausea", 5, 0)],
     "loot": [("createevenmorerecipes:court_shard", 0, 2), ("minecraft:arrow", 0, 4),
              ("createevenmorerecipes:torn_court_page", 1, 1, 0.35)],
     "about": "Splits into mirror images, blinds you and shoots from behind. The images shimmer in step: the real one is hidden."},
    {"id": "court_guard", "name": "Court Guard", "base": "vindicator", "health": 40, "armor": 8, "holds": "minecraft:iron_sword",
     "egg": (0x2a1640, 0xb0b8c0),
     "paint": {"body": ((30, 24, 46), (96, 86, 130)), "helmet": (168, 176, 188), "shoulders": (150, 158, 172), "chest": (90, 60, 130)},
     "does": [("shield",), ("bodyguard", 14)],
     "loot": [("createevenmorerecipes:court_shard", 0, 1), ("minecraft:emerald", 0, 2),
              ("createevenmorerecipes:torn_court_page", 1, 1, 0.25)],
     "about": "Keeps its shield between you and the nearest spellcaster. Get the caster on its own, or use an axe."},
    {"id": "relic_beast", "name": "Relic Beast", "base": "ravager", "health": 140, "armor": 10, "egg": (0x3a3036, 0xb08040),
     "paint": {"body": ((28, 22, 30), (112, 96, 104)), "helmet": (112, 118, 108), "chest": (134, 96, 56), "studs": (214, 184, 100)},
     "does": [("front_armor", 0.5, 1.3), ("slam", 4, 8, 160)],
     "loot": [("createevenmorerecipes:court_shard", 1, 3), ("minecraft:leather", 1, 3),
              ("createevenmorerecipes:torn_court_page", 1, 1, 0.5)],
     "about": "A ravager hung with salvaged armour plate. Its front turns blows: strike its flanks and rear."},
    {"id": "court_magister", "name": "The Court Magister", "base": "caster", "health": 260, "armor": 8, "knockback": 0.8,
     "scale": 1.3, "boss": "purple", "egg": (0x180830, 0xf0c040),
     "paint": {"body": ((28, 8, 46), (112, 56, 150)), "helmet": (216, 176, 64), "sash": (240, 196, 80), "shoulders": (200, 160, 60),
               "eyes": (255, 220, 90), "studs": (240, 200, 90)},
     "does": [("warded", "createevenmorerecipes:lantern_keeper", 20, 0.15), ("blink", 200),
              ("attack", {"shape": "target", "size": 3, "warn": 1.5, "every": 5, "range": 24, "particle": "minecraft:witch",
                          "warn_sound": "minecraft:entity.evoker.prepare_attack", "sound": "minecraft:entity.evoker.cast_spell",
                          "hit": [("damage", 8, "magic"), ("effect", "minecraft:weakness", 6, 0), ("effect", "minecraft:slowness", 4, 1)]})],
     "phases": [
         (0.66, "The lanterns answer the Magister!", [("summon", "createevenmorerecipes:lantern_keeper", 2, 600)]),
         (0.33, "The Magister rains hexes!", [
             ("attack", {"shape": "rain", "size": 2, "count": 6, "spread": 7, "warn": 1.5, "every": 8, "range": 28,
                         "particle": "minecraft:witch", "warn_sound": "minecraft:entity.evoker.prepare_summon",
                         "sound": "minecraft:entity.generic.explode", "hit": [("damage", 8, "magic"), ("effect", "minecraft:wither", 4, 0)]}),
             ("attack", {"shape": "ring", "size": 9, "inner": 4, "warn": 2, "every": 9, "particle": "minecraft:soul_fire_flame",
                         "warn_sound": "minecraft:entity.evoker.prepare_wololo", "sound": "minecraft:entity.evoker_fangs.attack",
                         "hit": [("damage", 9, "magic"), ("knock", "away", 1.0)]})])],
     "loot": [("createevenmorerecipes:magister_signet", 1, 1), ("createevenmorerecipes:court_shard", 4, 8),
              ("minecraft:emerald", 10, 20), ("minecraft:experience_bottle", 4, 8)],
     "about": "First of the Court's masters, called at a Magister's Lectern. It hexes the ground you stand on. Hurt, it calls "
              "Lantern Keepers, and their light wards it: break them first. Near death it rains hexes."},
    # War Ruins III chat 2: the war machines that wake up
    {"id": "burrower", "name": "Burrower", "base": "spider", "health": 40, "armor": 8, "knockback": 0.5, "scale": 1.2,
     "egg": (0x6a5232, 0xff9020), "paint": {"body": ((44, 34, 24), (150, 128, 94)), "studs": (230, 140, 40)},
     "does": [("burrow", 2.5, 10, 140)],
     "loot": [("createevenmorerecipes:salvaged_gearbox", 0, 2), ("minecraft:redstone", 0, 2),
              ("createevenmorerecipes:salvaged_drill_bit", 1, 2), ("createevenmorerecipes:salvaged_lamp", 1, 1, 0.5),
              ("createevenmorerecipes:salvaged_canister", 1, 1, 0.5)],
     "about": "Digs in and bursts up under you. A ring marks the spot: step out of it, then strike while it is above ground."},
    {"id": "flame_strider", "name": "Flame Strider", "base": "walker", "health": 90, "armor": 8, "speed": 0.3, "damage": 6,
     "knockback": 0.7, "scale": 0.75, "egg": (0x4a2a20, 0xff5a10),
     "paint": {"body": ((48, 24, 18), (160, 92, 60)), "studs": (220, 150, 60), "eyes": (255, 90, 20)},
     "does": [("resist", "fire", 0.1), ("front_armor", 0.6, 1.5), ("death_blast", 2),
              ("attack", {"shape": "cone", "size": 7, "angle": 70, "warn": 1.2, "every": 5, "particle": "minecraft:flame",
                          "warn_sound": "minecraft:block.blastfurnace.fire_crackle", "sound": "minecraft:item.firecharge.use",
                          "hit": [("damage", 6, "fire"), ("fire", 5)]})],
     "loot": [("createevenmorerecipes:salvaged_gun_tube", 1, 2), ("createevenmorerecipes:salvaged_gearbox", 0, 2),
              ("minecraft:blaze_powder", 0, 2)],
     "about": "Long-legged and quick, with a flamethrower. The flames fill a cone ahead of it: get to its side or back."},
    {"id": "aegis_drone", "name": "Aegis Drone", "base": "drone", "health": 24, "armor": 6, "egg": (0x2a3a52, 0x50c8ff),
     "paint": {"body": ((24, 34, 56), (100, 134, 180)), "eyes": (80, 210, 255)},
     "does": [("aegis", 10, 0.35)],
     "loot": [("createevenmorerecipes:salvaged_optic", 1, 1), ("minecraft:amethyst_shard", 0, 2)],
     "about": "Shields nearby war machines: they take about a third of the damage. Shoot it down first."},
    {"id": "repair_drone", "name": "Repair Drone", "base": "drone", "health": 20, "armor": 4, "egg": (0x2e4a34, 0x60e070),
     "paint": {"body": ((24, 48, 30), (108, 160, 112)), "eyes": (90, 240, 110)},
     "does": [("heal", 10, 8, 60)],
     "loot": [("createevenmorerecipes:salvaged_gearbox", 1, 1), ("minecraft:glowstone_dust", 0, 2)],
     "about": "Welds its side back together. A fight goes on for ever until it is destroyed."},
    {"id": "mine_layer", "name": "Mine Layer", "base": "walker", "health": 70, "armor": 8, "speed": 0.26, "damage": 5,
     "knockback": 0.6, "scale": 0.65, "egg": (0x40463a, 0xd0b030),
     "paint": {"body": ((34, 40, 28), (122, 132, 96)), "studs": (210, 180, 50), "eyes": (240, 210, 60)},
     "does": [("mines", 16, 90), ("front_armor", 0.6, 1.5), ("death_blast", 2)],
     "loot": [("createevenmorerecipes:salvaged_gearbox", 1, 2), ("createevenmorerecipes:salvaged_gun_tube", 0, 1),
              ("minecraft:gunpowder", 1, 4)],
     "about": "Scatters mines behind it while it stalks you. Sneak across them, or lure it onto open ground."},
    # War Ruins III chat 3: the Colossus
    {"id": "colossus", "name": "The Colossus", "base": "colossus", "health": 500, "armor": 10, "speed": 0.2, "damage": 14,
     "knockback": 1, "boss": "red", "egg": (0x34363c, 0xff4020),
     "paint": {"body": ((36, 28, 26), (130, 104, 90)), "studs": (210, 170, 70), "eyes": (255, 80, 20)},
     "does": [("slam", 7, 12, 140), ("mortar", 4, 12, 100), ("beam", 32, 12, 140),
              ("below", 0.66, "summon", "createevenmorerecipes:burrower", 2, 500), ("enrage", 0.25), ("death_blast", 4)],
     "loot": [("createevenmorerecipes:salvaged_gun_tube", 3, 5), ("createevenmorerecipes:salvaged_gearbox", 4, 8),
              ("createevenmorerecipes:salvaged_optic", 2, 3), ("createevenmorerecipes:warforged_plate", 2, 3),
              ("createevenmorerecipes:colossus_trophy", 1, 1), ("minecraft:totem_of_undying", 1, 1, 0.5)],
     "about": "A war machine the size of a house. Its armour turns blows while a weak point holds. Break the two shoulder guns "
              "and the reactor on its back: each one takes an attack with it."},
    # Evoker's Court chat 3: the Herald (last wave of a Court raid) and the Arch-Evoker (the manor's summoning hall)
    {"id": "court_herald", "name": "Herald of the Court", "base": "vindicator", "health": 180, "armor": 8, "knockback": 0.7,
     "scale": 1.2, "boss": "white", "holds": "minecraft:iron_axe", "egg": (0x501828, 0xf0c040),
     "paint": {"body": ((52, 14, 28), (148, 52, 76)), "helmet": (216, 176, 64), "sash": (240, 196, 80), "shoulders": (190, 150, 60),
               "eyes": (255, 220, 90)},
     "does": [("buff", 14, "minecraft:speed", 0), ("buff", 14, "minecraft:resistance", 0), ("rally", 0.5),
              ("attack", {"shape": "cone", "size": 8, "angle": 70, "warn": 1.2, "every": 6, "particle": "minecraft:witch",
                          "warn_sound": "minecraft:item.goat_horn.sound.0", "sound": "minecraft:entity.evoker_fangs.attack",
                          "hit": [("damage", 8, "magic"), ("knock", "away", 1.2), ("effect", "minecraft:weakness", 5, 0)]})],
     "phases": [(0.5, "The Herald calls the Court to arms!", [("summon", "createevenmorerecipes:court_guard", 2, 500), ("enrage", 0.5)])],
     "loot": [("createevenmorerecipes:court_shard", 3, 6), ("minecraft:emerald", 6, 12), ("minecraft:experience_bottle", 3, 6)],
     "about": "Leads the last wave of a Court raid and drives the others on. Its horn blows a cone of fangs: get round it."},
    {"id": "arch_evoker", "name": "The Arch-Evoker", "base": "caster", "health": 420, "armor": 10, "knockback": 0.9,
     "scale": 1.45, "boss": "red", "egg": (0x200818, 0xff6030),
     "paint": {"body": ((20, 4, 14), (132, 30, 72)), "helmet": (240, 200, 80), "sash": (255, 120, 40), "shoulders": (230, 190, 70),
               "eyes": (255, 130, 50), "studs": (250, 210, 100)},
     "does": [("blink", 160),
              ("attack", {"shape": "target", "size": 3, "warn": 1.5, "every": 5, "range": 24, "particle": "minecraft:witch",
                          "warn_sound": "minecraft:entity.evoker.prepare_attack", "sound": "minecraft:entity.evoker.cast_spell",
                          "hit": [("damage", 9, "magic"), ("effect", "minecraft:weakness", 6, 0), ("effect", "minecraft:slowness", 4, 1)]}),
              ("attack", {"shape": "line", "size": 16, "width": 2, "warn": 1.5, "every": 8, "particle": "minecraft:crit",
                          "warn_sound": "minecraft:entity.evoker.prepare_attack", "sound": "minecraft:entity.evoker_fangs.attack",
                          "hit": [("damage", 10, "magic"), ("knock", "up", 0.7)]})],
     "phases": [
         (0.66, "The Court answers its master!", [
             ("summon", "createevenmorerecipes:court_guard", 2, 500),
             ("attack", {"shape": "ring", "size": 10, "inner": 4, "warn": 2, "every": 10, "particle": "minecraft:soul_fire_flame",
                         "warn_sound": "minecraft:entity.evoker.prepare_wololo", "sound": "minecraft:entity.evoker_fangs.attack",
                         "hit": [("damage", 10, "magic"), ("knock", "away", 1.0)]})]),
         (0.33, "The Arch-Evoker unmakes the hall!", [
             ("summon", "minecraft:vex", 3, 400), ("enrage", 0.33),
             ("attack", {"shape": "rain", "size": 2, "count": 8, "spread": 9, "warn": 1.5, "every": 7, "range": 32,
                         "particle": "minecraft:witch", "warn_sound": "minecraft:entity.evoker.prepare_summon",
                         "sound": "minecraft:entity.generic.explode",
                         "hit": [("damage", 9, "magic"), ("effect", "minecraft:wither", 4, 1)]})])],
     "loot": [("createevenmorerecipes:arch_sigil", 1, 1), ("createevenmorerecipes:court_shard", 6, 12),
              ("minecraft:emerald", 20, 32), ("minecraft:experience_bottle", 10, 16)],
     "about": "The master of the Court, waiting at the end of the hall in its manor. It hexes, cuts lines of fangs and, "
              "when hurt, calls guards and rings of fire. Near death the hall rains hexes: keep moving."},
    # Dread Trials II chat 1: the painted elites of a Dread wave
    {"id": "dread_stalker", "name": "Dread Stalker", "base": "husk", "health": 30, "egg": (0x1a0a2a, 0x9040d0),
     "paint": {"body": ((30, 10, 46), (124, 70, 168)), "eyes": (240, 160, 255), "sash": (190, 90, 230)},
     "does": [("blink", 140), ("on_hit", "minecraft:wither", 3, 0)], "loot": [("minecraft:amethyst_shard", 0, 2)],
     "about": "Steps behind you and its blows wither. Keep your back to a wall."},
    {"id": "dread_arbalist", "name": "Dread Arbalist", "base": "pillager", "health": 26, "egg": (0x1a0a2a, 0x40c0d0),
     "paint": {"body": ((24, 14, 44), (90, 74, 150)), "helmet": (60, 36, 90), "eyes": (130, 240, 255)},
     "does": [("arrows", "minecraft:slowness"), ("lob", "cloud:minecraft:weakness", 2.5, 140)], "holds": "minecraft:crossbow",
     "loot": [("minecraft:arrow", 1, 5)], "about": "Its bolts slow and it lobs weakness. Rush it between shots."},
    {"id": "dread_brute", "name": "Dread Brute", "base": "vindicator", "health": 56, "armor": 8, "knockback": 0.6, "scale": 1.2,
     "egg": (0x1a0a2a, 0xd04080), "holds": "minecraft:iron_axe",
     "paint": {"body": ((40, 8, 34), (140, 50, 110)), "helmet": (84, 70, 100), "shoulders": (110, 92, 130)},
     "does": [("front_armor", 0.4, 1.3), ("attack", {"shape": "circle", "size": 3.5, "warn": 1.2, "every": 7, "particle": "minecraft:witch",
                          "sound": "minecraft:entity.generic.explode", "hit": [("damage", 7, "magic"), ("knock", "up", 0.7)]})],
     "loot": [("minecraft:emerald", 0, 2)], "about": "Armoured in front. It slams the ground around it: step out, then strike its back."},
    # Village Siege chat 1: the warband (sieges_table.py sends them; spawn eggs until chat 2's camps)
    {"id": "warband_skirmisher", "name": "Warband Skirmisher", "base": "pillager", "health": 24, "holds": "minecraft:trident",
     "egg": (0x6a4424, 0xd8b060), "paint": {"body": ((52, 30, 18), (150, 104, 62)), "sash": (200, 160, 60), "eyes": (60, 120, 60)},
     "does": [("attack", {"shape": "line", "size": 16, "width": 1.5, "warn": 1.5, "every": 4, "particle": "minecraft:crit",
                          "warn_sound": "minecraft:item.crossbow.loading_middle", "sound": "minecraft:item.trident.throw",
                          "hit": [("damage", 7)]})],
     "loot": [("minecraft:arrow", 0, 3), ("minecraft:emerald", 0, 1)],
     "about": "Hangs back and throws javelins along a line marked on the ground. Step off the line, then close in."},
    {"id": "warband_shield_bearer", "name": "Warband Shield Bearer", "base": "vindicator", "health": 44, "armor": 10,
     "holds": "minecraft:iron_axe", "egg": (0x6a4424, 0xb0b8c0),
     "paint": {"body": ((40, 28, 20), (120, 92, 66)), "helmet": (150, 156, 168), "shoulders": (132, 140, 154), "chest": (150, 56, 40)},
     "does": [("shield",), ("buff", 6, "minecraft:resistance", 0)],
     "loot": [("minecraft:emerald", 0, 2)],
     "about": "Its shield stops blows from the front, and those beside it take less harm. Use an axe or get behind it."},
    {"id": "warband_brute", "name": "Battering Brute", "base": "vindicator", "health": 60, "armor": 4, "knockback": 0.7, "scale": 1.3,
     "holds": "minecraft:stone_axe", "egg": (0x6a4424, 0xa03828),
     "paint": {"body": ((58, 22, 16), (156, 70, 48)), "helmet": (88, 80, 76), "chest": (74, 52, 34), "studs": (190, 190, 196)},
     "does": [("attack", {"shape": "line", "size": 9, "width": 3, "warn": 2, "every": 8, "min": 3, "particle": "minecraft:cloud",
                          "warn_sound": "minecraft:entity.ravager.roar", "sound": "minecraft:entity.ravager.attack",
                          "hit": [("damage", 9), ("knock", "away", 1.6), ("dash", 1.6)]})],
     "loot": [("minecraft:emerald", 0, 3), ("minecraft:leather", 0, 2)],
     "about": "Lowers its shoulder and charges the marked lane, throwing everyone in it. Move aside, then strike as it recovers."},
    {"id": "war_drummer", "name": "War Drummer", "base": "caster", "health": 30, "egg": (0x6a4424, 0xe0c890),
     "paint": {"body": ((70, 40, 22), (176, 128, 72)), "helmet": (196, 64, 44), "sash": (236, 220, 180)},
     "does": [("buff", 14, "minecraft:strength", 0), ("buff", 14, "minecraft:speed", 0)],
     "loot": [("minecraft:emerald", 1, 3), ("minecraft:leather", 0, 2)],
     "about": "Its beat makes the whole line hit harder and march faster. Reach it first."},
    {"id": "warband_houndmaster", "name": "Warband Houndmaster", "base": "pillager", "health": 40, "armor": 4,
     "egg": (0x6a4424, 0x2c2c30), "paint": {"body": ((34, 30, 22), (108, 98, 70)), "helmet": (110, 84, 52), "sash": (170, 40, 30)},
     "does": [("summon", "createevenmorerecipes:warband_hound", 2, 300), ("buff", 10, "minecraft:speed", 0)],
     "loot": [("minecraft:bone", 1, 3), ("minecraft:emerald", 0, 2)],
     "about": "Brings war hounds and whistles up more while few of the warband are left beside it."},
    {"id": "warband_hound", "name": "Warband Hound", "base": "wolf", "health": 14, "speed": 0.36, "damage": 4,
     "egg": (0x4a3020, 0xc07030), "paint": {"body": ((40, 24, 14), (150, 104, 62)), "studs": (200, 160, 60)},
     "does": [("leap", 50)], "loot": [("minecraft:bone", 0, 1)],
     "about": "Fast and leaps. It goes for players, not villagers: keep your back to a wall."},
    # Village Siege chat 2: the war camps
    {"id": "warband_captain", "name": "Warband Camp Captain", "base": "vindicator", "health": 170, "armor": 8, "knockback": 0.7,
     "scale": 1.25, "boss": "red", "xp": 60, "holds": "minecraft:iron_axe", "egg": (0x6a4424, 0xf0c040),
     "paint": {"body": ((52, 22, 16), (150, 60, 44)), "helmet": (214, 176, 70), "shoulders": (150, 158, 172), "chest": (74, 52, 34),
               "sash": (236, 220, 180), "studs": (240, 200, 90)},
     "does": [("buff", 12, "minecraft:speed", 0), ("rally", 0.5), ("summon", "createevenmorerecipes:warband_skirmisher", 1, 400),
              ("attack", {"shape": "cone", "size": 7, "angle": 80, "warn": 1.4, "every": 6, "particle": "minecraft:crit",
                          "warn_sound": "minecraft:entity.vindicator.celebrate", "sound": "minecraft:entity.player.attack.sweep",
                          "hit": [("damage", 10), ("knock", "away", 1.2)]})],
     "loot": [("createevenmorerecipes:warband_horn", 1, 1), ("minecraft:emerald", 6, 12), ("createevenmorerecipes:rally_flask", 1, 2)],
     "about": "Leads a war camp. Step out of the marked sweep, and be ready for its last stand. It carries the Warband War Horn."},
    # Village Siege chat 4: the engines and the Warlord
    {"id": "siege_ram", "name": "Warband Siege Ram", "base": "body", "health": 220, "armor": 8, "knockback": 1, "speed": 0.2,
     "damage": 8, "egg": (0x6a4424, 0x505860),
     "body": {"size": (2.2, 2.0), "guarded": 0.6,
              "colors": {"wood": (120, 82, 46), "dark": (78, 52, 30), "iron": (128, 132, 140), "hide": (140, 60, 44)},
              "cubes": [("wheel", (13, 0, 8), (5, 12, 12), "dark"), ("wheel", (-18, 0, 8), (5, 12, 12), "dark"),
                        ("wheel", (13, 0, -20), (5, 12, 12), "dark"), ("wheel", (-18, 0, -20), (5, 12, 12), "dark"),
                        ("frame", (9, 8, -22), (4, 4, 44), "wood"), ("frame", (-13, 8, -22), (4, 4, 44), "wood"),
                        ("post", (10, 12, 14), (3, 18, 3), "wood"), ("post", (-13, 12, 14), (3, 18, 3), "wood"),
                        ("post", (10, 12, -18), (3, 18, 3), "wood"), ("post", (-13, 12, -18), (3, 18, 3), "wood"),
                        ("roof", (-16, 30, -22), (32, 4, 42), "hide"),
                        ("beam", (-4, 15, -20), (8, 8, 42), "dark", "bob"), ("head", (-7, 12, 22), (14, 14, 10), "iron", "bob"),
                        ("crew", (-6, 14, -26), (12, 14, 4), "hide")],
              "parts": [{"at": (0, 1.2, 1.7), "size": (0.9, 0.9), "health": 60, "cubes": ["head"], "stops": "attack",
                         "say": "The ram's head splinters off: it can charge no more."},
                        {"at": (0, 1.3, -1.6), "size": (0.8, 0.9), "health": 40, "cubes": ["crew"], "stops": "summon",
                         "say": "The ram's crew is gone."}]},
     "does": [("front_armor", 0.5, 1.5),
              ("attack", {"shape": "line", "size": 8, "width": 2.5, "warn": 2, "every": 8, "particle": "minecraft:cloud",
                          "warn_sound": "minecraft:entity.ravager.roar", "sound": "minecraft:entity.generic.explode",
                          "hit": [("damage", 12), ("knock", "away", 1.8)]}),
              ("below", 0.5, "summon", "createevenmorerecipes:warband_skirmisher", 2, 600), ("resist", "projectile", 0.5)],
     "loot": [("minecraft:emerald", 2, 5), ("minecraft:stick", 3, 8), ("minecraft:leather", 2, 4)],
     "about": "A roofed battering engine. Arrows do little and its front is hard: get behind it, or break the head to end its charge."},
    {"id": "field_catapult", "name": "Warband Field Catapult", "base": "body", "health": 130, "armor": 4, "knockback": 1, "speed": 0.14,
     "egg": (0x6a4424, 0x8a8a80),
     "body": {"size": (2.0, 1.6), "guarded": 0.7,
              "colors": {"wood": (132, 92, 52), "dark": (84, 58, 34), "stone": (140, 140, 134), "rope": (188, 164, 110)},
              "cubes": [("wheel", (12, 0, 7), (4, 11, 11), "dark"), ("wheel", (-16, 0, 7), (4, 11, 11), "dark"),
                        ("wheel", (12, 0, -18), (4, 11, 11), "dark"), ("wheel", (-16, 0, -18), (4, 11, 11), "dark"),
                        ("frame", (-12, 7, -20), (24, 5, 38), "wood"), ("post", (7, 12, 2), (3, 16, 4), "wood"),
                        ("post", (-10, 12, 2), (3, 16, 4), "wood"), ("axle", (-10, 24, 3), (20, 3, 3), "rope"),
                        ("arm", (-2, 22, -16), (4, 4, 32), "dark", "bob"), ("cup", (-6, 24, -24), (12, 4, 10), "wood", "bob"),
                        ("shot", (-4, 28, -23), (8, 8, 8), "stone", "bob"), ("weight", (-6, 14, 12), (12, 12, 8), "stone")],
              "parts": [{"at": (0, 1.8, -1.2), "size": (0.9, 0.9), "health": 45, "cubes": ["cup", "shot", "arm"], "stops": "attack",
                         "say": "The throwing arm snaps."}]},
     "does": [("attack", {"shape": "rain", "size": 2.5, "count": 3, "spread": 5, "warn": 2.5, "every": 7, "range": 32, "min": 5,
                          "hold": True, "particle": "minecraft:large_smoke", "warn_sound": "minecraft:block.piston.extend",
                          "sound": "minecraft:entity.generic.explode", "hit": [("damage", 9, "explosion"), ("knock", "up", 0.6)]})],
     "loot": [("minecraft:emerald", 1, 4), ("minecraft:stick", 2, 6), ("minecraft:string", 1, 4)],
     "about": "Lobs stones onto circles marked on the ground. Leave the circle, then rush it: up close it cannot fire."},
    {"id": "warband_warlord", "name": "The Warband Warlord", "base": "body", "health": 520, "armor": 10, "knockback": 1,
     "speed": 0.26, "damage": 12, "boss": "red", "xp": 250, "egg": (0x1c0c0c, 0xd8b040),
     "body": {"size": (2.2, 3.4), "guarded": 0.65,
              "colors": {"beast": (86, 76, 72), "dark": (44, 36, 34), "iron": (120, 124, 134), "tusk": (226, 214, 180),
                         "red": (150, 34, 30), "gold": (214, 176, 64), "skin": (150, 156, 150), "glow_eye": (255, 110, 30)},
              "cubes": [("foreleg", (7, 0, 9), (8, 16, 8), "dark", "leg_l"), ("foreleg", (-15, 0, 9), (8, 16, 8), "dark", "leg_r"),
                        ("hindleg", (7, 0, -18), (8, 16, 8), "dark", "leg_r"), ("hindleg", (-15, 0, -18), (8, 16, 8), "dark", "leg_l"),
                        ("body", (-13, 14, -20), (26, 18, 38), "beast"), ("barding", (-14, 24, -12), (28, 9, 22), "iron"),
                        ("head", (-9, 16, 18), (18, 16, 14), "beast", "head"), ("tusk", (8, 14, 28), (3, 8, 8), "tusk", "head"),
                        ("tusk", (-11, 14, 28), (3, 8, 8), "tusk", "head"), ("eye", (4, 26, 32), (3, 2, 1), "glow_eye", "head"),
                        ("eye", (-7, 26, 32), (3, 2, 1), "glow_eye", "head"),
                        ("saddle", (-9, 32, -10), (18, 4, 18), "red"), ("torso", (-6, 36, -6), (12, 14, 8), "iron"),
                        ("rider", (-4, 50, -5), (8, 8, 8), "skin", "head"), ("crown", (-5, 57, -6), (10, 3, 10), "gold", "head"),
                        ("arm", (6, 36, -5), (4, 14, 5), "red", "arm_l"), ("arm", (-10, 36, -5), (4, 14, 5), "red", "arm_r"),
                        ("pole", (-1, 32, -20), (2, 36, 2), "dark"), ("flag", (-10, 52, -20), (20, 14, 1), "red")],
              "parts": [{"at": (0, 3.6, -1.2), "size": (1.0, 1.0), "health": 60, "cubes": ["pole", "flag"], "stops": "summon",
                         "say": "The Warlord's banner falls: no one else will answer."},
                        {"at": (0, 1.3, 1.9), "size": (1.2, 0.8), "health": 80, "cubes": ["tusk"], "stops": "leap",
                         "say": "The beast's tusks break: it cannot leap."}]},
     "does": [("buff", 14, "minecraft:strength", 0),
              ("attack", {"shape": "cone", "size": 8, "angle": 90, "warn": 1.4, "every": 6, "particle": "minecraft:crit",
                          "warn_sound": "minecraft:entity.vindicator.celebrate", "sound": "minecraft:entity.player.attack.sweep",
                          "hit": [("damage", 12), ("knock", "away", 1.2)]})],
     "phases": [
         (0.66, "The Warlord sounds the muster!", [
             ("summon", "createevenmorerecipes:warband_skirmisher", 3, 500), ("leap", 160),
             ("attack", {"shape": "line", "size": 14, "width": 3, "warn": 1.8, "every": 9, "min": 4, "particle": "minecraft:cloud",
                         "warn_sound": "minecraft:entity.ravager.roar", "sound": "minecraft:entity.ravager.attack",
                         "hit": [("damage", 14), ("knock", "away", 1.6), ("dash", 1.4)]})]),
         (0.33, "The Warlord will take this ground with their own hands!", [
             ("enrage", 0.33),
             ("attack", {"shape": "rain", "size": 2.5, "count": 7, "spread": 8, "warn": 1.6, "every": 8, "range": 32,
                         "particle": "minecraft:flame", "warn_sound": "minecraft:item.goat_horn.sound.0",
                         "sound": "minecraft:entity.generic.explode", "hit": [("damage", 9, "explosion"), ("fire", 3)]}),
             ("attack", {"shape": "ring", "size": 9, "inner": 3.5, "warn": 2, "every": 11, "particle": "minecraft:flame",
                         "warn_sound": "minecraft:entity.ravager.roar", "sound": "minecraft:entity.generic.explode",
                         "hit": [("damage", 11), ("knock", "up", 0.8)]})])],
     "loot": [(("createevenmorerecipes:warchief_hammer"), 1, 1), ("createevenmorerecipes:warband_warlord_trophy", 1, 1),
              ("minecraft:emerald", 24, 40), ("minecraft:experience_bottle", 12, 20), ("minecraft:enchanted_golden_apple", 1, 1)],
     "about": "Master of the warband, riding a war beast in a stronghold. Three phases: a sweeping blade, then javelin-men, leaps "
              "and charges, then fire and rings. Break the banner to stop the calls and the tusks to stop the leaps."},
]

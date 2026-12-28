"""
Enemies, one entry each: run tools/tables/gen_enemies.py after editing. It writes the registration (GeneratedMobs.java), the
spawn egg, the texture, loot, entity tags, text and JEI page. No Java.

  id, name, about (the JEI page: what it does and how to beat it)
  base      "zombie" | "husk" | "skeleton" | "stray" | "bogged" | "spider" | "breeze" | "pillager" | "vindicator" | "caster"
            It moves, fights and looks like that mob ("caster": an evoker that keeps its distance and only uses "does").
  health; optional armor, speed, damage (0 or left out: the base's), knockback (resistance 0-1), scale, xp
  holds     item id in its hand ("" for none). Left out: what the base usually carries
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
    ("on_hit", effect, seconds, level)         its melee hits give an effect (level 0 is I)
    ("lifesteal", share)                       heals this share of the damage it does
    ("buff", radius, effect, level)            gives nearby enemies an effect every 5 seconds
    ("heal", radius, amount, cooldown)         heals nearby enemies
    ("rally", health_share)                    once below that health: nearby enemies get strength and resistance
    ("enrage", health_share)                   once below that health: faster and stronger itself
    ("summon", entity id, count, cooldown)     calls help while few allies are near
    ("blink", cooldown) ("leap", cooldown)     teleports behind its target / jumps at it
    ("shield",)                                vindicator only: stops hits from the front until it swings or an axe hits it
    ("resist", "projectile"|"fire"|"explosion"|"magic", share of the damage it still takes)
    ("thorns", damage)                         hurts whoever hits it in melee
    ("death_blast", power) ("death_spawn", entity id, count)
    ("custom", name)                           a hand-written one: MobPowers.CUSTOM.put(name, ...)
A structure's spawner loadouts and arenas name these enemies by their id (structures_table.py).

Example:
  {"id": "ash_guard", "name": "Ash Guard", "base": "vindicator", "health": 40, "armor": 4, "egg": (0x333333, 0xff6600),
   "holds": "minecraft:iron_axe", "paint": {"body": ((30, 20, 20), (130, 80, 60)), "helmet": (90, 90, 100)},
   "does": [("shield",), ("on_hit", "minecraft:weakness", 4, 0)], "loot": [("minecraft:emerald", 0, 2)],
   "about": "Stops hits from the front. Get behind it."},
"""

ENEMIES = [
]

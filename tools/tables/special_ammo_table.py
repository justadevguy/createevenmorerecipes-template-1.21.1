"""Special rounds any gun can load in its own caliber. Run tools/tables/gen_special_ammo.py after editing.

One entry in ROUNDS makes that round for every caliber of CALIBERS (ids `<id>_<caliber>`), with icon, Gun Smith Table
recipe (the standard round's materials plus `extra`), lang, JEI page and advancement.
  id, name     round type
  extra        [(ingredient, count)] added to the standard recipe: "ns:item" or "#tag"
  color        icon tint and tracer colour
  desc         item tooltip and JEI page (what it does; quote the numbers)
  damage       damage multiplier                armor    added armour ignore        pierce   added pierce
  burn         seconds on fire                  tracer   every round leaves a trail  knockback  multiplier
  unarmored    damage multiplier on targets with under 5 armour points (replaces `damage` there)
  effects      [(mob effect, seconds, level from 1)]
  arc          (damage, reach in blocks, targets)   freeze   ticks of powder-snow freezing
  bane         damage multiplier on the Court, casters and vexes (entity tag hexbane)
  only         calibers it exists for (default all); skip   calibers it does not
A new caliber is one line in CALIBERS. A new behaviour needs tacz/specialammo/RoundEffects.java.
"""

CALIBERS = ["9mm", "45acp", "46x30", "57x28", "357mag", "50ae", "500mag", "22wmr", "762x25", "545x39", "556x45", "58x42",
            "300blk", "762x39", "68x51fury", "308", "30_06", "762x54", "792x57", "45_70", "338", "50bmg", "12g", "rivet"]

# Calibers that are our own ammo (guns_table.AMMO), not TaCZ's: id -> name. Run gen_guns.py first.
OWN_CALIBERS = {"rivet": "Rivet"}

# Older one-gun rounds, now loadable by any gun of the caliber too: ammo id -> caliber
LEGACY = {"subsonic_9mm": "9mm", "incendiary_12g": "12g", "ap_556x45": "556x45"}

ROUNDS = [
    {"id": "hollow_point", "name": "Hollow Point", "color": (214, 120, 62), "extra": [("#c:plates/copper", 1)],
     "damage": 0.75, "unarmored": 1.4, "armor": -0.2,
     "desc": "Deals 40% more damage to targets with little armour (under 5 points), 25% less to armoured ones."},
    {"id": "armor_piercing", "name": "Armor Piercing", "color": (90, 108, 160),
     "extra": [("#createevenmorerecipes:gated/rods/tool_steel", 1)], "damage": 0.9, "armor": 0.3, "pierce": 1,
     "skip": ["556x45"], "desc": "Ignores 30% more armour and goes through one more target. 10% less damage."},
    {"id": "incendiary", "name": "Incendiary", "color": (232, 96, 36), "extra": [("minecraft:blaze_powder", 2)],
     "damage": 0.9, "burn": 5, "skip": ["12g"], "desc": "Sets the target on fire for 5 seconds. 10% less damage."},
    {"id": "dragons_breath", "name": "Dragon's Breath", "color": (255, 170, 30), "extra": [("minecraft:blaze_powder", 4)],
     "damage": 0.7, "burn": 10, "tracer": True, "only": ["12g"],
     "desc": "A shower of burning pellets: 10 seconds on fire, 30% less damage."},
    {"id": "cryo", "name": "Cryo", "color": (150, 222, 244), "extra": [("#createevenmorerecipes:gated/ingots/cryosteel", 1)],
     "damage": 0.9, "freeze": 200, "effects": [("slowness", 4, 3)],
     "desc": "Freezes the target: Slowness III for 4 seconds. Puts out fire. 10% less damage."},
    {"id": "shock", "name": "Shock", "color": (226, 52, 72), "extra": [("#createevenmorerecipes:gated/wires/red_alloy", 2)],
     "damage": 0.85, "arc": (4, 4, 2), "effects": [("slowness", 1.5, 4), ("weakness", 3, 1)],
     "desc": "Stuns briefly and arcs 4 damage to 2 more mobs within 4 blocks. 15% less damage."},
    {"id": "tracer", "name": "Tracer", "color": (86, 224, 92), "extra": [("minecraft:glowstone_dust", 1)],
     "damage": 1.0, "tracer": True, "effects": [("glowing", 10, 1)],
     "desc": "Every round leaves a bright trail, and the target glows for 10 seconds."},
    {"id": "rubber", "name": "Rubber", "color": (72, 72, 78), "extra": [("minecraft:slime_ball", 1)],
     "damage": 0.2, "knockback": 2.0, "effects": [("slowness", 3, 4), ("weakness", 5, 2), ("nausea", 5, 1)],
     "desc": "A less-lethal round: 80% less damage, but it staggers, weakens and dazes the target."},
    # Evoker's Court chat 4
    {"id": "hexbreaker", "name": "Hexbreaker", "color": (150, 250, 120), "extra": [("createevenmorerecipes:court_shard", 1)],
     "damage": 0.85, "bane": 2.0, "effects": [("weakness", 4, 1)],
     "desc": "Ward-splinter tips: double damage to casters, the Court and vexes, and Weakness for 4 seconds. 15% less damage."},
    # Dread Trials II chat 4: a Dread round for every caliber
    {"id": "dreadtip", "name": "Dreadtip", "color": (150, 90, 220), "extra": [("#createevenmorerecipes:gated/nuggets/dreadite", 1)],
     "damage": 1.0, "armor": 0.1, "effects": [("wither", 4, 1)],
     "desc": "Dreadite tips: the target withers for 4 seconds, and 10% more armour is ignored."},
]

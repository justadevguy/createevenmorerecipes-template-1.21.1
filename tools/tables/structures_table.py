"""
Ruins: structures with trial spawners, vaults, chests and field maps. Run tools/tables/gen_structures.py after editing.

LOADOUTS[name] = spawner config ("reward": which REWARDS, default "ruin"; "per_player": extra mobs per player, default 2). "normal" / "ominous": [(mob, weight)] (a bare id is vanilla, a mob of ours is its id in MODS).
  "total", "at_once": mobs per wave and at a time (ominous: "ominous_total", "ominous_at_once", default +50%).
CHESTS[name] = (rolls, [(item, min, max, weight)]) a chest or barrel table. VAULTS[name]: same, a war chest (opened with KEY),
  with an optional third part: an item it always gives (the ruin's trophy). TaCZ: "tacz:ammo@9mm", "tacz:attachment@sight_uh1".
ARENAS[name] = {"waves": [[(mob, count)], ...], "reward": as VAULTS} what a war drum (Builder.drum) fights and pays.
REWARDS[name] = {"normal": (items, key chance), "ominous": (items, key chance)} what a beaten spawner throws out.
STRUCTURES: one dict per ruin:
  id, name, about (the advancement line), icon
  where    "surface" | "buried" | "underground"; "depth": blocks the floor sits under the ground (surface 1, buried n),
           or "heights": (min, max) absolute y for underground
  size     (x, y, z), at most 48 each. spacing / separation / salt: random spread placement, kept off trial chambers
  biomes   biome ids or "#tags"
  build    function(b): draws the layout with the Builder below. Cells it never touches keep the world's own block,
           so say "air" where the inside has to be empty. Ready-made rooms, corridors, arenas and towers: rooms.py.
TRIAL_ROOMS: rooms added to the vanilla trial chambers (new chambers only), one dict each:
  id, size, build (as above; b.entrance(room) on the room at z 0, b.way_on(room) if the chamber goes on behind it),
  weight   against the vanilla pieces of the pool (hallway: a chamber is 150, a plain hallway piece 1 to 10)
  pool     "hallway" (default), or e.g. "chamber/addon" with its own b.jigsaw(...)
  Example:
    def guard_post(b):
        r = b.room(0, 0, 11, 11, theme="trial")
        b.entrance(r)
        r.spawner("camp_yard").chest("camp").lights()
    TRIAL_ROOMS = [{"id": "guard_post", "size": (11, 7, 11), "weight": 40, "build": guard_post}]
Enemies of enemies_table.py can be named in loadouts and arenas by their id.

Builder: put(x,y,z,block) fill((x1,y1,z1),(x2,y2,z2),block) walls(a,b,block) (four sides only) column(x,z,y1,y2,block)
ladder(x,z,y1,y2,facing) spawner(x,y,z,loadout) chest(x,y,z,facing,table) barrel(x,y,z,table) vault(x,y,z,facing,table)
drum(x,y,z,arena) trap(x,y,z,kind,facing) (a ruin trap of area_devices_table.py; "up" if left out).
A block is "stone" or "stone|mossy_cobblestone" (a fixed pseudo-random mix, ruined look) with "[axis=y,lit=true]" states.
"""

KEY = "createevenmorerecipes:war_chest_key"
MODS = ("sapper", "bulwark", "mire_stalker", "squall_trooper", "field_artificer", "iron_marshal")
ADVANCEMENT_ROOT = ("war_ruins/root", "War Ruins", "Find one of the ruins of an old war")

LOADOUTS = {
    "camp_yard": {"normal": [("pillager", 4), ("vindicator", 1), ("zombie", 2), ("sapper", 1)],
                  "ominous": [("pillager", 3), ("vindicator", 2), ("sapper", 2), ("bulwark", 1)], "total": 6, "at_once": 2},
    "camp_lookout": {"normal": [("pillager", 4), ("skeleton", 2)],
                     "ominous": [("pillager", 2), ("sapper", 2), ("mire_stalker", 1)], "total": 4, "at_once": 2},
    "trench_line": {"normal": [("pillager", 3), ("sapper", 3), ("skeleton", 2)],
                    "ominous": [("sapper", 3), ("pillager", 2), ("mire_stalker", 2), ("field_artificer", 1)], "total": 8, "at_once": 3},
    "trench_bunker": {"normal": [("bogged", 3), ("stray", 2), ("mire_stalker", 2)],
                      "ominous": [("mire_stalker", 3), ("bogged", 2), ("bulwark", 1)], "total": 6, "at_once": 2},
    "foundry_floor": {"normal": [("vindicator", 3), ("husk", 2), ("bulwark", 2)],
                      "ominous": [("vindicator", 2), ("bulwark", 3), ("field_artificer", 1)], "total": 8, "at_once": 3},
    "foundry_forge": {"normal": [("sapper", 3), ("breeze", 1), ("field_artificer", 1), ("husk", 2)],
                      "ominous": [("sapper", 2), ("squall_trooper", 1), ("field_artificer", 1), ("breeze", 2)], "total": 8, "at_once": 3},
    "foundry_vault": {"normal": [("bulwark", 2), ("squall_trooper", 1), ("field_artificer", 1), ("vindicator", 3)],
                      "ominous": [("bulwark", 2), ("squall_trooper", 2), ("field_artificer", 2), ("sapper", 2)], "total": 8, "at_once": 3},
    "proving_gate": {"normal": [("pillager", 4), ("vindicator", 2), ("sapper", 1)],
                     "ominous": [("vindicator", 2), ("sapper", 2), ("bulwark", 2)], "total": 6, "at_once": 2},
    "citadel_yard": {"normal": [("pillager", 4), ("vindicator", 2), ("sapper", 2), ("zombie", 1)],
                     "ominous": [("bulwark", 2), ("sapper", 2), ("vindicator", 3), ("field_artificer", 1)], "total": 10, "at_once": 3},
    "citadel_barracks": {"normal": [("vindicator", 3), ("husk", 2), ("bulwark", 2), ("mire_stalker", 2)],
                         "ominous": [("bulwark", 3), ("mire_stalker", 2), ("field_artificer", 1), ("vindicator", 2)],
                         "total": 8, "at_once": 3},
    "citadel_armory": {"normal": [("sapper", 3), ("pillager", 3), ("breeze", 1), ("bogged", 2)],
                       "ominous": [("sapper", 2), ("squall_trooper", 1), ("mire_stalker", 2), ("breeze", 2)], "total": 8, "at_once": 3},
    "citadel_hall": {"normal": [("bulwark", 2), ("field_artificer", 1), ("squall_trooper", 1), ("vindicator", 2)],
                     "ominous": [("bulwark", 3), ("field_artificer", 2), ("squall_trooper", 2)], "total": 8, "at_once": 3},
    "citadel_marshal": {"normal": [("iron_marshal", 1)], "ominous": [("iron_marshal", 1)], "total": 1, "at_once": 1,
                        "ominous_total": 1, "ominous_at_once": 1, "per_player": 0, "reward": "marshal"},
    # vanilla trial chamber rooms: spawners pay like vanilla's ("reward": "trial")
    "trial_works": {"normal": [("copper_sentry", 1), ("rust_crawler", 2), ("zombie", 3), ("husk", 2), ("skeleton", 2)],
                    "ominous": [("copper_sentry", 2), ("rust_crawler", 2), ("husk", 3), ("skeleton", 2), ("sapper", 1)], "total": 6, "at_once": 2, "reward": "trial"},
    "trial_cistern": {"normal": [("rust_crawler", 1), ("drowned", 4), ("bogged", 2)],
                      "ominous": [("rust_crawler", 2), ("drowned", 3), ("bogged", 3), ("mire_stalker", 1)], "total": 6, "at_once": 2, "reward": "trial"},
    "trial_wind": {"normal": [("gale_shade", 1), ("breeze", 1)], "ominous": [("gale_shade", 2), ("breeze", 1)], "total": 2, "at_once": 1, "per_player": 1,
                   "reward": "trial"},
    "trial_hall": {"normal": [("copper_sentry", 1), ("gale_shade", 1), ("stray", 2), ("skeleton", 3), ("spider", 2)],
                   "ominous": [("copper_sentry", 2), ("gale_shade", 1), ("stray", 3), ("bogged", 2), ("spider", 2)], "total": 4, "at_once": 2, "reward": "trial"},
    "trial_archive": {"normal": [("skeleton", 3), ("stray", 2), ("gale_shade", 1)],
                      "ominous": [("stray", 3), ("gale_shade", 2), ("copper_sentry", 1)], "total": 5, "at_once": 2, "reward": "trial"},
    "trial_nest": {"normal": [("spider", 3), ("cave_spider", 2)],
                   "ominous": [("spider", 2), ("cave_spider", 4), ("bogged", 1)], "total": 5, "at_once": 2, "reward": "trial"},
    "trial_burrow": {"normal": [("silverfish", 4), ("rust_crawler", 2)],
                     "ominous": [("silverfish", 3), ("rust_crawler", 4)], "total": 8, "at_once": 3, "reward": "trial"},
    "trial_forge": {"normal": [("husk", 3), ("blaze", 2), ("copper_sentry", 1)],
                    "ominous": [("husk", 2), ("blaze", 3), ("copper_sentry", 2), ("sapper", 1)], "total": 6, "at_once": 2, "reward": "trial"},
    "trial_atrium": {"normal": [("copper_sentry", 2), ("breeze", 1), ("skeleton", 3), ("zombie", 2)],
                     "ominous": [("copper_sentry", 3), ("breeze", 1), ("gale_shade", 2), ("stray", 2)], "total": 8, "at_once": 3, "reward": "trial"},
}

MAP = "createevenmorerecipes:ruins/field_map"
CHART = "createevenmorerecipes:ruins/chamber_chart"
_SIGHT = "tacz:attachment@createevenmorerecipes:overseers_optic"
_MUZZLE = "tacz:attachment@createevenmorerecipes:gale_muzzle"
_PIECE = "createevenmorerecipes:overseer_key_fragment"
_GALE, _BOMB, _TONIC = ("createevenmorerecipes:gale_flask", "createevenmorerecipes:verdigris_bomb",
                       "createevenmorerecipes:copper_tonic")
PLATE = "createevenmorerecipes:warforged_plate"
TROPHY = "createevenmorerecipes:%s_trophy"
_FRAG, _FLASH, _RALLY, _DRESS = ("createevenmorerecipes:" + n for n in ("frag_charge", "flash_charge", "rally_flask", "field_dressing"))
_ATTACHMENTS = ["sight_uh1", "sight_rmr_dot", "grip_vertical_military", "laser_compact", "extended_mag_1", "muzzle_brake_pioneer",
                "scope_retro_2x", "muzzle_silencer_ursus", "stock_tactical_ar"]
# Supplies only: no ore, no metal, nothing that skips a gate.
CHESTS = {
    "camp": (5, [("bread", 2, 5, 8), ("arrow", 4, 12, 8), ("gunpowder", 1, 4, 5), ("leather", 2, 4, 4), ("emerald", 1, 3, 3), (CHART, 1, 1, 1),
                 ("torch", 4, 8, 4), ("cooked_porkchop", 1, 3, 4), (_DRESS, 1, 2, 3), (MAP, 1, 1, 2)]),
    "trench": (6, [("arrow", 6, 16, 8), ("gunpowder", 2, 6, 6), ("cooked_beef", 2, 4, 5), ("bone", 2, 5, 4), ("spyglass", 1, 1, 1),
                   ("emerald", 2, 4, 3), ("tnt", 1, 2, 2), ("name_tag", 1, 1, 1), (_FRAG, 1, 3, 3), (_DRESS, 1, 2, 3), (MAP, 1, 1, 2)]),
    "foundry": (6, [("coal", 4, 12, 6), ("gunpowder", 2, 6, 5), ("blaze_powder", 1, 3, 3), ("magma_cream", 1, 3, 3),
                    ("golden_carrot", 2, 4, 3), ("emerald", 2, 6, 4), ("experience_bottle", 2, 5, 3), ("saddle", 1, 1, 1),
                    (_FLASH, 1, 2, 3), (PLATE, 1, 1, 1), (MAP, 1, 1, 2)]),
    "proving": (5, [("bread", 2, 5, 6), ("cooked_beef", 2, 5, 5), ("arrow", 8, 20, 6), ("emerald", 2, 5, 4), (_FRAG, 1, 3, 4),
                    (_FLASH, 1, 2, 4), (_DRESS, 1, 3, 4), (_RALLY, 1, 1, 2), (MAP, 1, 1, 2)]),
    "citadel": (6, [("cooked_porkchop", 2, 6, 5), ("arrow", 8, 24, 6), ("emerald", 3, 8, 5), ("golden_carrot", 2, 5, 4),
                    ("experience_bottle", 3, 6, 3), (_DRESS, 1, 3, 4), (_RALLY, 1, 2, 3), (PLATE, 1, 2, 3), (MAP, 1, 1, 1)]),
    # Trial chamber rooms. Supplies only, like the ruins.
    "trial_works": (5, [("bread", 2, 4, 5), ("arrow", 6, 14, 6), ("gunpowder", 2, 5, 4), ("emerald", 1, 4, 4), ("wind_charge", 2, 6, 3),
                        ("golden_carrot", 2, 4, 3), ("breeze_rod", 1, 2, 1), ("create:shaft", 4, 8, 2), (_PIECE, 1, 1, 3),
                        (_BOMB, 1, 2, 2)]),
    "trial_cistern": (5, [("cooked_cod", 2, 5, 6), ("arrow", 6, 14, 4), ("emerald", 2, 5, 4), ("nautilus_shell", 1, 1, 1),
                          ("golden_carrot", 2, 4, 3), ("experience_bottle", 1, 3, 2), (_PIECE, 1, 1, 3), (_TONIC, 1, 2, 2)]),
    "trial_wind": (5, [("wind_charge", 4, 10, 6), ("emerald", 3, 6, 4), ("experience_bottle", 2, 4, 3), ("breeze_rod", 1, 2, 2),
                       ("golden_apple", 1, 1, 1), (_PIECE, 1, 1, 3), (_GALE, 1, 2, 2)]),
    "trial_hall": (4, [("bread", 2, 4, 5), ("arrow", 6, 12, 5), ("cooked_beef", 2, 4, 4), ("emerald", 1, 3, 4),
                       ("wind_charge", 2, 4, 2), (_PIECE, 1, 1, 2), (_TONIC, 1, 1, 1)]),
    "trial_treasury": (5, [("emerald", 4, 10, 6), ("experience_bottle", 3, 6, 4), ("golden_apple", 1, 2, 3), ("name_tag", 1, 1, 2),
                           ("book+enchant", 1, 1, 3), ("ender_pearl", 1, 3, 2), (_PIECE, 1, 2, 6), (CHART, 1, 1, 2)]),
    "trial_archive": (5, [("book", 2, 5, 6), ("paper", 3, 9, 5), ("book+enchant", 1, 1, 3), ("experience_bottle", 2, 4, 3),
                          ("emerald", 2, 4, 4), ("candle", 1, 3, 2), (_PIECE, 1, 1, 3), (CHART, 1, 1, 3),
                          ("createevenmorerecipes:archivist_trophy", 1, 1, 1)]),
    "trial_menagerie": (5, [("string", 3, 8, 6), ("spider_eye", 1, 4, 4), ("lead", 1, 2, 3), ("name_tag", 1, 1, 1),
                            ("bone", 2, 6, 4), ("emerald", 2, 4, 3), ("cooked_chicken", 2, 4, 3), (_PIECE, 1, 1, 3),
                            (_TONIC, 1, 2, 2), ("createevenmorerecipes:broodkeeper_trophy", 1, 1, 1)]),
    "trial_forge": (5, [("coal", 4, 12, 6), ("blaze_powder", 1, 4, 3), ("magma_cream", 1, 3, 3), ("gunpowder", 2, 6, 3),
                        ("flint", 2, 6, 3), ("emerald", 2, 5, 4), ("cooked_beef", 2, 4, 3), ("fire_charge", 2, 5, 2),
                        (_PIECE, 1, 1, 3), (_BOMB, 1, 2, 2), ("createevenmorerecipes:forgehand_trophy", 1, 1, 1)]),
    "trial_charts": (3, [("paper", 3, 8, 5), ("compass", 1, 1, 2), ("spyglass", 1, 1, 1), ("emerald", 1, 4, 3),
                         ("bread", 2, 4, 3), (CHART, 1, 1, 8)]),
    # TaCZ rounds and simple attachments (no rockets or grenades), in the supply caches of every ruin
    "ammo_cache": (5, [("tacz:ammo@9mm", 12, 30, 8), ("tacz:ammo@45acp", 10, 24, 6), ("tacz:ammo@556x45", 12, 30, 7),
                       ("tacz:ammo@762x39", 12, 30, 6), ("tacz:ammo@12g", 6, 16, 5), ("tacz:ammo@308", 6, 12, 3),
                       ("gunpowder", 2, 6, 4), (_FRAG, 1, 2, 2)] + [("tacz:attachment@" + a, 1, 1, 1) for a in _ATTACHMENTS]),
}
VAULTS = {
    "camp": (4, [("emerald", 4, 10, 6), ("experience_bottle", 3, 8, 5), ("golden_carrot", 3, 6, 4), ("name_tag", 1, 1, 2),
                 ("book+enchant", 1, 1, 4), ("wind_charge", 4, 8, 3), (PLATE, 1, 2, 4), (_RALLY, 1, 2, 2),
                 ("music_disc_otherside", 1, 1, 1)], TROPHY % "watchtower"),
    "trench": (5, [("emerald", 6, 14, 6), ("experience_bottle", 4, 10, 5), ("golden_apple", 1, 2, 3), ("ender_pearl", 2, 4, 3),
                   ("book+enchant", 1, 1, 6), ("tnt", 2, 5, 3), (PLATE, 2, 3, 5), ("tacz:attachment@sight_uh1", 1, 1, 2),
                   ("spyglass", 1, 1, 1), ("music_disc_pigstep", 1, 1, 1)], TROPHY % "trench"),
    "foundry": (6, [("emerald", 8, 18, 6), ("experience_bottle", 6, 14, 5), ("golden_apple", 1, 3, 4), ("ender_pearl", 2, 5, 3),
                    ("book+enchant", 1, 2, 7), (PLATE, 2, 4, 6), ("totem_of_undying", 1, 1, 1), ("saddle", 1, 1, 1),
                    ("heart_of_the_sea", 1, 1, 1)], TROPHY % "foundry"),
    "citadel": (7, [("emerald", 10, 22, 6), ("experience_bottle", 8, 16, 5), ("golden_apple", 2, 4, 4), ("book+enchant", 1, 2, 7),
                    (PLATE, 3, 6, 8), ("diamond", 1, 3, 2), ("totem_of_undying", 1, 1, 2), ("enchanted_golden_apple", 1, 1, 1),
                    (_RALLY, 2, 3, 3)], TROPHY % "citadel"),
    "trial_treasury": (3, [("emerald", 6, 14, 6), ("experience_bottle", 4, 8, 4), ("golden_apple", 1, 2, 3), ("book+enchant", 1, 2, 5),
                           ("diamond", 1, 2, 2), ("wind_charge", 6, 12, 3), (_PIECE, 1, 2, 5), (_SIGHT, 1, 1, 2),
                           (_MUZZLE, 1, 1, 2)]),
}
ARENAS = {"gauntlet": {
    "block": "gauntlet_lever", "per_player": True,
    "waves": [
        [("zombie", 4)],
        [("skeleton", 3), ("husk", 2)],
        [("vindicator", 2), ("stray", 2)],
        [("breeze", 1), ("bogged", 2), ("pillager", 2)],
    ],
    "reward": (5, [("emerald", 3, 8, 6), ("experience_bottle", 3, 8, 5), ("golden_apple", 1, 1, 3), ("wind_charge", 3, 8, 4),
                   ("golden_carrot", 2, 5, 3), ("book+enchant", 1, 1, 4), (_PIECE, 1, 2, 5)]),
}, "overseer": {
    # the boss wing: its lever takes an Overseer Key
    "block": "gauntlet_lever", "per_player": True, "key": "createevenmorerecipes:overseer_key",
    "waves": [[("overseer", 1)]],
    "reward": (6, [("emerald", 8, 16, 6), ("experience_bottle", 8, 16, 5), ("golden_apple", 1, 3, 4), ("book+enchant", 1, 2, 6),
                   ("diamond", 1, 3, 3), (_GALE, 2, 3, 3), (_TONIC, 2, 3, 3), (_BOMB, 2, 3, 3),
                   (_SIGHT, 1, 1, 3), (_MUZZLE, 1, 1, 3)],
               "createevenmorerecipes:overseer_trophy"),
}, "proving": {
    "waves": [
        [("pillager", 3), ("zombie", 2)],
        [("vindicator", 2), ("sapper", 2), ("skeleton", 2)],
        [("bulwark", 2), ("mire_stalker", 2), ("pillager", 2)],
        [("squall_trooper", 1), ("breeze", 1), ("field_artificer", 1), ("vindicator", 3)],
        [("bulwark", 2), ("sapper", 2), ("field_artificer", 2), ("vindicator", 2), ("squall_trooper", 1)],
    ],
    "reward": (8, [("emerald", 6, 14, 6), ("experience_bottle", 6, 12, 5), ("golden_apple", 1, 2, 4), ("book+enchant", 1, 1, 5),
                   (PLATE, 2, 4, 8), ("tacz:ammo@556x45", 20, 40, 4), (_RALLY, 1, 2, 3), (_DRESS, 2, 4, 3)], TROPHY % "proving"),
}}
_SUPPLIES = [("bread", 2, 4, 5), ("arrow", 4, 10, 5), ("cooked_beef", 1, 3, 4), ("gunpowder", 1, 3, 3), ("emerald", 1, 3, 3),
             ("experience_bottle", 1, 2, 2), (_DRESS, 1, 1, 2), (_FRAG, 1, 2, 2)]
_OMINOUS = [("golden_carrot", 3, 6, 4), ("emerald", 3, 8, 5), ("experience_bottle", 3, 6, 4), ("golden_apple", 1, 1, 2),
            ("ender_pearl", 1, 2, 2), (PLATE, 1, 1, 2)]
_MARSHAL = [("emerald", 8, 16, 4), ("golden_apple", 1, 2, 3), (PLATE, 2, 4, 6), (_RALLY, 1, 2, 2), ("experience_bottle", 8, 14, 3)]
REWARDS = {"ruin": {"normal": (_SUPPLIES, 0.4), "ominous": (_OMINOUS, 1.0)},
           "marshal": {"normal": (_MARSHAL, 1.0), "ominous": (_MARSHAL, 1.0)}}


# ---- layouts ----------------------------------------------------------------------------------------------------------

def watchtower(b):
    W, _, D = b.size
    cx, cz = W // 2, D // 2
    # trampled yard with the corners left to the landscape, and clear air above it
    for x in range(W):
        for z in range(D):
            if (x - cx) ** 2 + (z - cz) ** 2 <= (cx + 0.5) ** 2:
                b.put(x, 0, z, "coarse_dirt|coarse_dirt|gravel|dirt_path")
                b.column(x, z, 1, b.size[1] - 1, "air")
    # broken palisade, open to the south
    for x in range(W):
        for z in range(D):
            d = ((x - cx) ** 2 + (z - cz) ** 2) ** 0.5
            if cx - 1.5 < d <= cx - 0.4 and not (z > cz and abs(x - cx) <= 2) and b.chance(x, 1, z) < 0.85:
                b.column(x, z, 1, 2 + int(b.chance(x, 2, z) * 2), "spruce_log[axis=y]|stripped_spruce_log[axis=y]")
    # the tower: stone foot, timber lookout
    tx, tz = cx - 3, 4
    b.fill((tx, 0, tz), (tx + 6, 0, tz + 6), "cobblestone|mossy_cobblestone")
    b.walls((tx, 1, tz), (tx + 6, 5, tz + 6), "stone_bricks|stone_bricks|mossy_stone_bricks|cracked_stone_bricks|cobblestone")
    b.fill((tx + 2, 1, tz + 6), (tx + 4, 3, tz + 6), "air")  # doorway
    for x in (tx, tx + 6):
        for z in (tz, tz + 6):
            b.column(x, z, 1, 14, "stripped_spruce_log[axis=y]")
    b.fill((tx - 1, 9, tz - 1), (tx + 7, 9, tz + 7), "spruce_planks")
    for x in range(tx - 1, tx + 8):
        for z in (tz - 1, tz + 7):
            b.put(x, 10, z, "spruce_fence[east=true,west=true]")
    for z in range(tz - 1, tz + 8):
        for x in (tx - 1, tx + 7):
            b.put(x, 10, z, "spruce_fence[north=true,south=true]")
    b.fill((tx, 14, tz), (tx + 6, 14, tz + 6), "dark_oak_slab[type=bottom]")
    b.fill((tx + 2, 15, tz + 2), (tx + 4, 15, tz + 4), "dark_oak_slab[type=bottom]")
    # inside: a floor halfway (it holds the ladder's lookout), the war chest and the ladder up
    b.ladder(tx + 1, tz + 1, 1, 9, "south")
    b.column(tx + 1, tz, 6, 8, "stripped_spruce_log[axis=y]")
    b.vault(tx + 4, 1, tz + 1, "south", "camp")
    b.put(tx + 5, 4, tz + 1, "soul_lantern[hanging=false]")
    b.barrel(tx + 5, 1, tz + 1, "camp")
    b.put(tx + 5, 3, tz + 1, "spruce_planks")
    # tents
    for ox, wool in ((3, "brown_wool|brown_wool|green_wool"), (W - 8, "green_wool|green_wool|brown_wool")):
        for z in range(cz + 1, cz + 6):
            for x, y in ((0, 1), (1, 2), (2, 3), (3, 2), (4, 1)):
                b.put(ox + x, y, z, wool)
        b.chest(ox + 2, 1, cz + 1, "south", "camp")
    b.put(cx, 1, cz + 3, "campfire[lit=true]")
    for dx, dz in ((-2, 2), (2, 4), (-2, 5)):
        b.put(cx + dx, 1, cz + dz, "spruce_log[axis=x]|hay_block[axis=y]")
    b.barrel(tx + 2, 1, tz + 1, "ammo_cache")
    for x, z in ((cx - 4, cz + 4), (cx - 3, cz + 4), (cx + 6, cz + 1)):
        b.put(x, 1, z, "createevenmorerecipes:war_crate|createevenmorerecipes:sandbags")
    b.put(cx + 4, 1, cz + 6, "createevenmorerecipes:war_brazier")
    b.spawner(cx, 1, cz + 6, "camp_yard")
    b.spawner(cx + 1, 10, tz + 3, "camp_lookout")


def bunker(b):
    W, _, D = b.size
    floor, wall = "cobbled_deepslate|cobbled_deepslate|tuff|gravel", "stone_bricks|stone_bricks|mossy_stone_bricks|cracked_stone_bricks"
    top = 5  # ground level
    # the trench: open to the sky, four deep, a firing step along the outer side, stairs at the west end
    b.fill((1, 0, 1), (W - 2, 0, 6), floor)
    b.fill((1, 1, 2), (W - 2, 9, 5), "air")
    b.walls((0, 1, 1), (W - 1, top, 6), "packed_mud|mud_bricks|packed_mud|spruce_planks")
    b.fill((1, 1, 2), (W - 2, 1, 2), "mud_bricks")
    for x in range(1, W - 1, 3):
        b.column(x, 1, 1, top, "stripped_spruce_log[axis=y]")
    b.fill((0, top + 1, 1), (W - 1, top + 1, 1), "createevenmorerecipes:sandbags|createevenmorerecipes:sandbags_slab[type=bottom]|air")
    b.fill((0, top + 1, 2), (W - 1, 9, 6), "air")
    for step in range(5):  # down from the surface at the west end
        x = 1 + step
        b.fill((x, 1, 3), (x, 5 - step, 4), "cobbled_deepslate")
    b.fill((0, 6, 3), (0, 8, 4), "air")
    # the bunker behind it
    b.fill((3, 0, 7), (W - 4, 0, D - 2), floor)
    b.fill((3, 1, 7), (W - 4, 4, D - 2), "air")
    b.walls((2, 1, 6), (W - 3, 4, D - 1), wall)
    b.fill((2, 5, 6), (W - 3, 5, D - 1), "coarse_dirt|coarse_dirt|mossy_cobblestone|cobblestone")
    for x in (7, W - 8):  # two doorways into the trench
        b.fill((x, 1, 6), (x + 1, 3, 6), "air")
    for x in (4, 12, 16, W - 5):  # arrow slits
        b.put(x, 3, 6, "air")
    b.walls((W - 11, 1, 6), (W - 11, 4, D - 1), wall)  # the officer's room in the east
    b.fill((W - 11, 1, 11), (W - 11, 3, 12), "air")
    for x in (6, 12, W - 7):
        b.put(x, 4, 10, "soul_lantern[hanging=true]")
    b.put(2 + W // 3, 4, D - 3, "soul_lantern[hanging=true]")
    for x in (4, 6, 8):  # bunks
        b.put(x, 1, D - 2, "brown_wool")
        b.put(x, 1, D - 3, "white_wool|brown_wool")
    b.chest(11, 1, D - 2, "north", "trench")
    b.barrel(3, 1, 8, "trench")
    b.chest(W - 4, 1, D - 4, "west", "trench")
    b.vault(W - 6, 1, D - 2, "north", "trench")
    b.put(W - 8, 1, D - 2, "lectern[facing=north]")
    b.put(W - 4, 1, 8, "cartography_table")
    b.barrel(W - 9, 1, D - 2, "ammo_cache")
    b.put(3, 1, D - 2, "createevenmorerecipes:war_crate")
    b.put(W - 3, 1, 9, "createevenmorerecipes:spent_shells")
    b.trap(2, 1, 12, "ruin_dart_slot", "east")
    b.trap(W // 2 - 6, 0, 4, "ruin_spike_plate")
    b.spawner(W // 2, 1, 4, "trench_line")
    b.spawner(11, 1, 11, "trench_bunker")
    b.spawner(W - 7, 1, 10, "trench_line")


def foundry(b):
    W, H, D = b.size
    brick = "deepslate_bricks|deepslate_bricks|cracked_deepslate_bricks|deepslate_tiles"
    b.fill((0, 0, 0), (W - 1, 0, D - 1), "deepslate_tiles|cobbled_deepslate")
    b.fill((0, 1, 0), (W - 1, 1, D - 1), "polished_blackstone_bricks|cracked_polished_blackstone_bricks|blackstone")
    b.fill((1, 2, 1), (W - 2, H - 2, D - 2), "air")
    b.walls((0, 2, 0), (W - 1, H - 2, D - 1), brick)
    b.fill((0, H - 1, 0), (W - 1, H - 1, D - 1), brick)
    cx = W // 2
    # two casting channels of lava with three bridges, and magma around the furnaces
    for x in (9, W - 10):
        b.fill((x, 1, 3), (x + 0, 1, D - 4), "lava")
        for z in (7, D // 2, D - 8):
            b.put(x, 1, z, "polished_blackstone_bricks")
    # furnace hearths along both side walls
    for z in (5, 13, 21):
        for x, face, inward in ((1, "east", 1), (W - 2, "west", -1)):
            b.fill((x, 2, z - 1), (x, 4, z + 1), "blackstone|polished_blackstone_bricks")
            b.put(x + inward, 2, z, "campfire[lit=true,facing=%s]" % face)
            b.put(x, 3, z, "magma_block")
            b.column(x, z, 5, H - 2, "polished_blackstone_wall[up=true]")
            for dz in (-2, 2):
                b.put(x + inward, 1, z + dz, "magma_block")
    # pillars and hanging crucibles
    for x in (6, W - 7):
        for z in (8, 16, 24):
            b.column(x, z, 2, H - 2, "polished_basalt[axis=y]")
    for z in (10, 20):
        b.fill((cx - 1, H - 4, z - 1), (cx + 1, H - 3, z + 1), "blackstone")
        b.put(cx, H - 3, z, "lava")
        b.column(cx, z, H - 2, H - 2, "polished_blackstone_wall[up=true]")
        for dx in (-1, 1):
            b.put(cx + dx, H - 5, z, "soul_lantern[hanging=true]")
    for x in (3, W - 4):
        for z in (3, D - 4, 9, 17):
            b.put(x, 2, z, "cobweb|air")
    # the war chest dais at the north end
    b.fill((cx - 5, 2, 1), (cx + 5, 2, 5), "polished_deepslate")
    b.fill((cx - 1, 2, 5), (cx + 1, 2, 5), "polished_deepslate_stairs[facing=north]")
    for x in (cx - 3, cx + 3):
        b.vault(x, 3, 2, "south", "foundry")
        b.column(x + (2 if x > cx else -2), 2, 3, H - 2, "polished_basalt[axis=y]")
    b.chest(cx, 3, 1, "south", "foundry")
    b.chest(2, 2, D - 2, "north", "foundry")
    b.barrel(W - 3, 2, D - 2, "foundry")
    b.barrel(2, 2, 2, "ammo_cache")
    b.trap(0, 2, 9, "ruin_flame_vent", "east")
    b.trap(W - 1, 2, 23, "ruin_flame_vent", "west")
    b.trap(cx, 1, D // 2, "ruin_gas_vent")
    for x, z in ((3, 5), (W - 4, D - 6)):
        b.put(x, 2, z, "createevenmorerecipes:rusted_plating")
    b.spawner(cx, 2, D - 6, "foundry_floor")
    b.spawner(4, 2, 17, "foundry_forge")
    b.spawner(W - 5, 2, 17, "foundry_forge")
    b.spawner(cx, 2, 8, "foundry_vault")


def proving(b):
    W, H, D = b.size
    cx, cz = W // 2, D // 2
    for x in range(W):
        for z in range(D):
            d = ((x - cx) ** 2 + (z - cz) ** 2) ** 0.5
            if d > cx + 0.3:
                continue
            gate = abs(x - cx) <= 2
            b.put(x, 0, z, "coarse_dirt|coarse_dirt|sand|gravel" if d <= 12 else "createevenmorerecipes:scorched_brick|cobblestone")
            b.column(x, z, 1, H - 1, "air")
            if gate:
                continue
            if 12 < d <= 13:  # the arena wall
                b.column(x, z, 1, 4, "createevenmorerecipes:scorched_brick|createevenmorerecipes:scorched_brick|mossy_stone_bricks")
                b.put(x, 5, z, "createevenmorerecipes:sandbags|createevenmorerecipes:sandbags_slab[type=bottom]")
            elif 13 < d <= 14:  # stands, stepping down outward
                b.column(x, z, 1, 3, "cobblestone|mossy_cobblestone")
            elif d > 14:
                b.column(x, z, 1, 1 + int(b.chance(x, 3, z) * 2), "cobblestone|mossy_cobblestone")
    for dx, dz in ((0, -12), (9, -9), (-9, -9), (12, 0), (-12, 0), (9, 9), (-9, 9)):
        b.column(cx + dx, cz + dz, 1, 5, "createevenmorerecipes:scorched_brick")
        b.put(cx + dx, 6, cz + dz, "createevenmorerecipes:war_brazier")
    for x in (cx - 3, cx + 3):  # gate posts
        for z in (cz - 12, cz + 12):
            b.column(x, z, 1, 6, "createevenmorerecipes:rusted_plating")
    b.fill((cx - 2, 0, cz - 2), (cx + 2, 0, cz + 2), "createevenmorerecipes:rusted_plating")
    b.drum(cx, 1, cz, "proving")
    b.vault(cx, 1, cz - 14, "south", "camp")
    b.chest(cx - 2, 1, cz - 14, "south", "proving")
    b.barrel(cx + 2, 1, cz - 14, "ammo_cache")
    b.put(cx - 4, 1, cz + 14, "createevenmorerecipes:war_crate")
    b.barrel(cx - 3, 1, cz + 14, "ammo_cache")
    b.trap(cx - 3, 2, cz + 11, "ruin_flame_vent", "east")
    b.spawner(cx, 1, cz + 14, "proving_gate")


def citadel(b):
    W, H, D = b.size
    cx = W // 2
    brick = "createevenmorerecipes:scorched_brick|stone_bricks|stone_bricks|cracked_stone_bricks|mossy_stone_bricks"
    wing = "stone_bricks|stone_bricks|mossy_stone_bricks|cracked_stone_bricks"
    floor = "cobblestone|cobblestone|mossy_cobblestone|coarse_dirt|gravel"
    b.fill((0, 0, 0), (W - 1, 0, D - 1), floor)
    b.fill((1, 1, 1), (W - 2, H - 1, D - 2), "air")
    # curtain wall with a walk on top, merlons, and a south gate
    for inset in (1, 2):
        b.walls((inset, 1, inset), (W - 1 - inset, 6, D - 1 - inset), brick)
    for x in range(1, W - 1, 2):
        b.put(x, 7, 1, brick)
        b.put(x, 7, D - 2, brick)
    for z in range(1, D - 1, 2):
        b.put(1, 7, z, brick)
        b.put(W - 2, 7, z, brick)
    b.fill((cx - 2, 1, D - 3), (cx + 2, 4, D - 2), "air")
    for x in (cx - 4, cx + 3):
        b.fill((x, 1, D - 4), (x + 1, 10, D - 1), "createevenmorerecipes:rusted_plating")
        b.put(x + (1 if x < cx else 0), 11, D - 2, "createevenmorerecipes:war_brazier")
    # corner towers
    for tx in (0, W - 7):
        for tz in (0, D - 7):
            b.walls((tx, 1, tz), (tx + 6, 12, tz + 6), brick)
            b.fill((tx + 1, 1, tz + 1), (tx + 5, 11, tz + 5), "air")
            b.fill((tx, 12, tz), (tx + 6, 12, tz + 6), "createevenmorerecipes:scorched_brick")
            for x, z in ((tx, tz), (tx + 6, tz), (tx, tz + 6), (tx + 6, tz + 6)):
                b.put(x, 13, z, "createevenmorerecipes:war_brazier")
            door_x = tx + 6 if tx == 0 else tx
            b.fill((door_x, 1, tz + 3), (door_x, 3, tz + 3), "air")
    b.barrel(2, 1, 2, "ammo_cache")
    b.chest(W - 3, 1, 3, "west", "citadel")
    b.barrel(2, 1, D - 3, "ammo_cache")
    b.barrel(W - 3, 1, D - 3, "proving")
    # the barracks (west) and the armory (east)
    for x0, door, inner in ((4, 15, 14), (31, 31, 32)):
        b.walls((x0, 1, 23), (x0 + 11, 5, 38), wing)
        b.fill((x0, 6, 23), (x0 + 11, 6, 38), "dark_oak_slab[type=bottom]|createevenmorerecipes:rusted_plating_slab[type=bottom]")
        b.fill((door, 1, 29), (door, 3, 31), "air")
        b.put(x0 + 5, 5, 30, "soul_lantern[hanging=true]")
    for z in (25, 28, 33, 36):  # bunks
        b.put(5, 1, z, "brown_wool")
        b.put(6, 1, z, "white_wool|brown_wool")
    b.chest(8, 1, 37, "north", "citadel")
    b.chest(10, 1, 24, "south", "citadel")
    b.spawner(9, 1, 30, "citadel_barracks")
    for z in (25, 27, 34, 36):
        b.put(41, 1, z, "createevenmorerecipes:war_crate")
        b.put(41, 2, z, "createevenmorerecipes:spent_shells|air")
    b.barrel(33, 1, 24, "ammo_cache")
    b.barrel(33, 1, 37, "ammo_cache")
    b.vault(40, 1, 31, "west", "trench")
    b.trap(31, 2, 34, "ruin_dart_slot", "east")
    b.spawner(37, 1, 30, "citadel_armory")
    # the yard
    for x, z in ((19, 36), (27, 36), (19, 26), (27, 26)):
        b.column(x, z, 1, 3, "createevenmorerecipes:rusted_plating_wall[up=true]")
        b.put(x, 4, z, "createevenmorerecipes:war_brazier")
    for x in range(cx - 6, cx + 7, 4):
        b.put(x, 1, 33, "createevenmorerecipes:sandbags")
        b.put(x + 1, 1, 33, "createevenmorerecipes:sandbags")
    b.trap(cx - 1, 0, 40, "ruin_spike_plate")
    b.trap(cx + 1, 0, 40, "ruin_spike_plate")
    b.spawner(cx, 1, 30, "citadel_yard")
    # the keep: an antechamber with traps, then the hall where the Marshal waits
    b.walls((9, 1, 4), (W - 10, 9, 20), brick)
    b.fill((9, 10, 4), (W - 10, 10, 20), "createevenmorerecipes:scorched_brick")
    b.fill((10, 0, 5), (W - 11, 0, 19), "polished_deepslate|deepslate_tiles")
    b.fill((cx - 1, 1, 20), (cx + 1, 4, 20), "air")
    b.walls((10, 1, 14), (W - 11, 9, 14), brick)
    b.fill((cx - 1, 1, 14), (cx + 1, 4, 14), "air")
    b.trap(9, 2, 17, "ruin_flame_vent", "east")
    b.trap(W - 10, 2, 17, "ruin_flame_vent", "west")
    b.trap(cx, 0, 17, "ruin_gas_vent")
    for x in (13, W - 14):
        for z in (7, 11):
            b.column(x, z, 1, 9, "polished_basalt[axis=y]")
            b.put(x + (1 if x < cx else -1), 6, z, "soul_lantern[hanging=false]")
            b.put(x + (1 if x < cx else -1), 5, z, "createevenmorerecipes:rusted_plating")
    b.fill((cx - 4, 0, 5), (cx + 4, 0, 6), "createevenmorerecipes:rusted_plating")
    b.put(cx, 1, 5, "createevenmorerecipes:war_brazier")
    b.vault(cx - 3, 1, 5, "south", "citadel")
    b.vault(cx + 3, 1, 5, "south", "citadel")
    b.chest(11, 1, 5, "south", "citadel")
    b.barrel(W - 12, 1, 5, "ammo_cache")
    b.spawner(cx, 1, 9, "citadel_marshal")
    b.spawner(cx - 7, 1, 17, "citadel_hall")


_SURFACE = ["#minecraft:is_forest", "#minecraft:is_taiga", "#minecraft:is_savanna", "#minecraft:is_hill", "minecraft:plains",
            "minecraft:snowy_plains", "minecraft:meadow", "minecraft:sunflower_plains"]

STRUCTURES = [
    {"id": "watchtower_camp", "name": "Watchtower Camp", "about": "Find an abandoned watchtower camp", "icon": "spyglass",
     "where": "surface", "depth": 1, "size": (25, 17, 25), "spacing": 34, "separation": 14, "salt": 571120317,
     "biomes": _SURFACE, "build": watchtower},
    {"id": "trench_bunker", "name": "Trench Bunker", "about": "Find a trench and its bunker", "icon": "mud_bricks",
     "where": "buried", "depth": 6, "size": (27, 10, 21), "spacing": 40, "separation": 16, "salt": 812004591,
     "biomes": _SURFACE, "build": bunker},
    {"id": "ruined_foundry", "name": "Ruined Foundry", "about": "Find the foundry under the ground", "icon": "blackstone",
     "where": "underground", "heights": (-36, -8), "size": (27, 12, 31), "spacing": 44, "separation": 18, "salt": 339845027,
     "biomes": ["#minecraft:is_overworld"], "build": foundry},
    {"id": "proving_grounds", "name": "Proving Grounds", "about": "Find the arena where soldiers were tested", "icon": "goat_horn",
     "where": "surface", "depth": 1, "size": (31, 12, 31), "spacing": 48, "separation": 20, "salt": 902714553,
     "biomes": _SURFACE, "build": proving},
    {"id": "siege_citadel", "name": "Siege Citadel", "about": "Find the citadel the Iron Marshal holds", "icon": "crossbow",
     "where": "surface", "depth": 1, "size": (47, 16, 47), "spacing": 64, "separation": 28, "salt": 447120938,
     "biomes": _SURFACE, "build": citadel},
]

# ---- rooms of the vanilla trial chambers -------------------------------------------------------------------------------

def gearworks(b):
    r = b.room(0, 0, 21, 21, h=10, theme="trial")
    b.entrance(r)
    b.way_on(r)
    y = r.feet
    # catwalks of grate along the two side walls, reached by ladders, over the floor machinery
    for x1, x2, ladder, at in ((1, 3, "east", 1), (17, 19, "west", 19)):
        b.fill((x1, y + 3, 1), (x2, y + 3, 19), "waxed_copper_grate")
        for z in range(y, y + 4):
            b.put(at, z, 10, "ladder[facing=%s]" % ladder)
    # four presses hanging from the roof on copper columns
    for x, z in ((7, 7), (13, 7), (7, 13), (13, 13)):
        b.column(x, z, y + 4, 8, "waxed_cut_copper")
        b.trap(x, y + 3, z, "ruin_press", "down")
    # cog pillars and chains
    for x, z in ((10, 4), (10, 16)):
        b.column(x, z, y, 8, "waxed_copper_block|waxed_exposed_copper|waxed_oxidized_copper")
    for x, z in ((5, 10), (15, 10)):
        b.column(x, z, 6, 8, "chain[axis=y]")
    r.lights()
    r.spawner("trial_works", -5, -5).spawner("trial_works", 5, 5)
    b.vault(1, y + 4, 2, "east", "trial")
    b.vault(19, y + 4, 18, "west", "trial_ominous")
    r.barrel("trial_works", "sw")


def cistern(b):
    r = b.room(0, 0, 21, 21, h=13, theme="trial", deck=4)
    y = r.y
    b.fill((1, y + 2, 1), (19, y + 5, 19), "water")
    b.entrance(r)
    b.way_on(r)
    deck = y + 5  # walkway blocks; you stand one above
    # ledge before each door, a bridge between them, a cross bridge and a platform at each end of it
    b.fill((8, deck, 1), (12, deck, 3), "waxed_cut_copper")
    b.fill((8, deck, 17), (12, deck, 19), "waxed_cut_copper")
    b.fill((9, deck, 4), (11, deck, 16), "waxed_copper_grate")
    b.fill((5, deck, 10), (15, deck, 10), "waxed_copper_grate")
    for x1 in (2, 15):
        b.fill((x1, deck, 8), (x1 + 3, deck, 12), "waxed_oxidized_cut_copper")
    # ways out of the water
    for x, facing in ((1, "east"), (19, "west")):
        for yy in range(y + 2, deck + 1):
            b.put(x, yy, 5, "ladder[facing=%s,waterlogged=true]" % facing)
        b.put(x, deck, 5, "ladder[facing=%s]" % facing)
    for x, z in ((4, 4), (16, 4), (4, 16), (16, 16)):
        b.column(x, z, y + 2, 11, "waxed_oxidized_copper")
    r.lights()
    b.spawner(3, deck + 1, 10, "trial_cistern")
    b.spawner(17, deck + 1, 10, "trial_cistern")
    b.vault(2, deck + 1, 8, "south", "trial")
    b.vault(18, deck + 1, 12, "north", "trial_ominous")
    b.chest(2, deck + 1, 12, "north", "trial_cistern")


def wind_shaft(b):
    r = b.room(0, 0, 17, 17, h=22, theme="trial")
    b.entrance(r)
    y = r.feet
    # ledges up the walls, a fan in the floor beside each
    for height, x1, z1, x2, z2 in ((y + 5, 1, 9, 4, 15), (y + 8, 8, 12, 15, 15), (y + 11, 12, 1, 15, 8)):
        b.fill((x1, height, z1), (x2, height, z2), "waxed_copper_grate")
    for x, z in ((3, 6), (10, 9), (10, 3), (8, 3)):
        b.trap(x, r.y + 1, z, "ruin_updraft")
    b.fill((1, y + 14, 1), (6, y + 14, 5), "waxed_cut_copper")
    b.spawner(2, y + 6, 12, "trial_wind")
    b.spawner(13, y + 12, 4, "trial_wind")
    r.lights()
    b.vault(2, y + 15, 2, "south", "trial")
    b.chest(5, y + 15, 1, "south", "trial_wind")
    b.vault(12, y + 9, 14, "north", "trial_ominous")


def gauntlet(b):
    r = b.room(0, 0, 25, 25, h=10, theme="trial")
    b.entrance(r)
    b.way_on(r)
    y = r.feet
    for x in (4, 20):
        for z in (4, 20):
            b.column(x, z, y, 8, "waxed_copper_block|waxed_chiseled_copper")
    # the fighting ring, marked in the floor
    for x in range(1, 24):
        for z in range(1, 24):
            if 10.5 <= ((x - 12) ** 2 + (z - 12) ** 2) ** 0.5 < 11.5:
                b.put(x, r.y + 1, z, "waxed_cut_copper")
    r.lights()
    for x in (8, 16):
        for z in (8, 16):
            b.put(x, 9, z, "waxed_copper_bulb[lit=true,powered=false]")
    b.drum(12, y, 12, "gauntlet")


def treasury(b):
    hall = b.room(0, 0, 9, 13, theme="trial")
    b.entrance(hall)
    b.way_on(hall)
    side = b.room(8, 2, 8, 9, theme="trial")
    y = side.feet
    b.fill((8, y, 6), (8, y + 1, 7), "createevenmorerecipes:cracked_tuff_bricks")
    hall.lights()
    b.put(11, side.y + side.h - 1, 6, "waxed_copper_bulb[lit=true,powered=false]")
    b.vault(13, y, 6, "west", "trial_treasury")
    side.chest("trial_treasury", "ne").barrel("trial_treasury", "se")


def crossing(b):
    r = b.room(0, 0, 11, 17, theme="trial")
    b.entrance(r)
    b.way_on(r)
    y = r.feet
    for z, x, facing in ((4, 1, "east"), (7, 9, "west"), (10, 1, "east"), (13, 9, "west")):
        b.trap(x, y, z, "ruin_dart_slot", facing)
    for x, z in ((5, 6), (4, 9), (6, 12), (3, 13), (7, 3)):
        b.trap(x, r.y + 1, z, "ruin_spike_plate")
    r.lights()
    b.chest(1, y, 15, "north", "trial_hall")


def parkour(b):
    r = b.room(0, 0, 11, 21, h=11, theme="trial", deck=3)
    b.entrance(r)
    b.way_on(r)
    ledge = r.feet - 1
    b.fill((1, r.y + 1, 1), (9, r.y + 1, 19), "magma_block|tuff_bricks|tuff_bricks")
    for z1, z2 in ((1, 3), (17, 19)):
        b.fill((1, r.y + 2, z1), (9, ledge, z2), "tuff_bricks")
    # stepping stones, two blocks of air between them
    for x, z in ((5, 6), (3, 9), (5, 12), (7, 14)):
        b.column(x, z, r.y + 2, ledge, "waxed_cut_copper")
    b.put(8, ledge, 10, "waxed_cut_copper")
    b.column(8, 10, r.y + 2, ledge, "waxed_cut_copper")
    # ladder back up at the start
    b.ladder(1, 4, r.y + 2, ledge, "south")
    r.lights()
    b.chest(8, r.feet, 19, "north", "trial_hall")
    b.spawner(5, r.feet, 18, "trial_hall")


def bulb_vault(b):
    r = b.room(0, 0, 15, 13, theme="trial")
    b.entrance(r)
    b.way_on(r)
    y = r.feet
    # the lamps to set, on the west wall, under the pattern to copy
    for i, z in enumerate((2, 4, 6, 8, 10)):
        b.put(1, y, z, "waxed_copper_bulb[lit=false,powered=false]")
        b.put(2, y, z, "stone_button[face=wall,facing=east]")
        b.put(1, y + 2, z, "waxed_copper_bulb[lit=%s,powered=false]" % ("true" if i in (0, 2, 3) else "false"))
    b.put(4, y, 6, "createevenmorerecipes:bulb_lock")
    # the vault behind bars on the east side
    for yy in range(y, y + 4):
        for z in range(1, 12):
            b.put(10, yy, z, "iron_bars[north=true,south=true]")
    r.lights()
    b.vault(13, y, 6, "west", "trial_treasury")
    b.chest(13, y, 2, "west", "trial_treasury")


def overseer_wing(b):
    r = b.room(0, 0, 25, 25, h=12, theme="trial")
    b.entrance(r)
    y = r.feet
    for x in (5, 19):
        for z in (5, 12, 19):
            b.column(x, z, y, 9, "waxed_oxidized_copper|createevenmorerecipes:verdigris_column")
    # the Overseer's ring, then the lever that wakes it
    for x in range(1, 24):
        for z in range(1, 24):
            if 9.5 <= ((x - 12) ** 2 + (z - 12) ** 2) ** 0.5 < 10.5:
                b.put(x, r.y + 1, z, "createevenmorerecipes:verdigris_tile")
    # a throne of copper against the far wall
    b.fill((9, y, 22), (15, y, 23), "waxed_cut_copper")
    b.fill((11, y + 1, 23), (13, y + 4, 23), "createevenmorerecipes:copper_cog_panel")
    r.lights()
    for x in (6, 12, 18):
        for z in (6, 18):
            b.put(x, 11, z, "createevenmorerecipes:gale_lamp")
    b.drum(12, y, 12, "overseer")
    b.chest(2, y, 2, "south", "trial_treasury")
    b.barrel(22, y, 2, "trial_works")


def archive(b):
    r = b.room(0, 0, 21, 21, h=11, theme="trial")
    b.entrance(r)
    b.way_on(r)
    y = r.feet
    # the stacks: rows of shelves either side of the middle aisle
    shelf = "bookshelf|bookshelf|bookshelf|chiseled_bookshelf"
    for z in (4, 8, 12, 16):
        for x1, x2 in ((5, 8), (12, 15)):
            b.fill((x1, y, z), (x2, y + 2, z), shelf)
            for x in range(x1, x2 + 1):
                if b.chance(x, y + 3, z) < 0.35:
                    b.put(x, y + 3, z, "cobweb")
    # a gallery down both long walls, a ladder up to each
    deck = y + 3
    for x1, x2, edge, post, facing in ((1, 3, 3, 4, "east"), (17, 19, 17, 16, "west")):
        b.fill((x1, deck, 1), (x2, deck, 19), "waxed_cut_copper")
        for z in (1, 7, 13, 19):
            b.column(edge, z, y, deck - 1, "waxed_copper_block")
        for z in range(1, 20):
            if z != 2:
                b.put(edge, deck + 1, z, "iron_bars[north=true,south=true]")
        b.column(edge, 2, y, deck - 1, "waxed_copper_block")
        b.ladder(post, 2, y, deck, facing)
    b.vault(1, deck + 1, 16, "east", "trial")
    b.vault(19, deck + 1, 16, "west", "trial_ominous")
    b.chest(1, deck + 1, 7, "east", "trial_archive")
    b.chest(19, deck + 1, 7, "west", "trial_archive")
    b.put(8, y, 19, "lectern[facing=north]")
    b.put(12, y, 19, "lectern[facing=north]")
    r.lights()
    for z in (6, 14):
        b.put(10, 10, z, "createevenmorerecipes:gale_lamp")
    b.spawner(10, y, 6, "trial_archive")
    b.spawner(10, y, 14, "trial_archive")


def menagerie(b):
    r = b.room(0, 0, 21, 21, h=9, theme="trial")
    b.entrance(r)
    b.way_on(r)
    y = r.feet
    pens = {(1, 1): "trial_nest", (14, 1): "trial_burrow", (1, 14): "trial_burrow", (14, 14): "trial_nest"}
    for (px, pz), loadout in pens.items():
        inner_x = px + 6 if px == 1 else px - 1
        inner_z = pz + 6 if pz == 1 else pz - 1
        for yy in range(y, y + 4):
            for x in range(px, px + 6):
                if not (yy < y + 3 and x in (px + 2, px + 3)):
                    b.put(x, yy, inner_z, "iron_bars[east=true,west=true]")
            for z in range(pz, pz + 6):
                b.put(inner_x, yy, z, "iron_bars[north=true,south=true]")
            b.put(inner_x, yy, inner_z, "waxed_copper_block")
        for x in range(px, px + 6):
            for z in range(pz, pz + 6):
                roll = b.chance(x, y, z)
                if loadout == "trial_nest":
                    b.put(x, r.y + 1, z, "moss_block|tuff_bricks")
                    if roll < 0.18:
                        b.put(x, y + int(roll * 100) % 4, z, "cobweb")
                else:
                    b.put(x, r.y + 1, z, "infested_deepslate|tuff|tuff")
                    if roll < 0.12:
                        b.put(x, y, z, "infested_cobblestone|cobblestone")
        b.spawner(px + 3, y, pz + 3, loadout)
    b.vault(19, y, 2, "west", "trial")
    b.vault(1, y, 18, "east", "trial_ominous")
    b.chest(1, y, 2, "east", "trial_menagerie")
    b.chest(19, y, 18, "west", "trial_menagerie")
    r.lights()
    for x, z in ((10, 6), (10, 14), (6, 10), (14, 10)):
        b.put(x, 8, z, "createevenmorerecipes:gale_lamp")


def forge(b):
    r = b.room(0, 0, 23, 21, h=10, theme="trial")
    b.entrance(r)
    b.way_on(r)
    y = r.feet
    # two casting channels with a crossing in the middle
    for x in (6, 16):
        for z in range(3, 18):
            if z not in (9, 10, 11):
                b.put(x, r.y + 1, z, "lava")
    # furnace banks and their chimneys along the side walls
    for z in (4, 7, 13, 16):
        for x, facing in ((1, "east"), (21, "west")):
            b.put(x, y, z, "blast_furnace[facing=%s,lit=false]" % facing)
            b.column(x, z, y + 1, 8, "tuff_brick_wall")
    for x, z in ((9, 10), (13, 10)):
        b.put(x, y, z, "anvil[facing=north]")
    for x, z in ((3, 6), (3, 14), (19, 6), (19, 14), (11, 14)):
        b.trap(x, r.y + 1, z, "ruin_flame_vent")
    b.put(9, y, 19, "smithing_table")
    b.put(13, y, 19, "cauldron")
    r.lights()
    for x in (6, 16):
        b.put(x, 9, 10, "createevenmorerecipes:gale_lamp")
    b.spawner(4, y, 10, "trial_forge")
    b.spawner(18, y, 10, "trial_forge")
    b.vault(1, y, 10, "east", "trial")
    b.vault(21, y, 10, "west", "trial_ominous")
    b.chest(2, y, 19, "north", "trial_forge")
    b.barrel(20, y, 19, "trial_forge")


def atrium(b):
    """In place of vanilla's atrium: walk in on the floor, leave from the balcony."""
    r = b.room(0, 0, 25, 25, h=18, theme="trial")
    r.door("n")
    b.jigsaw(r.cx, r.y + 1, 0, "north_up", name="atrium", final="tuff_bricks")
    y, deck = r.feet, 8
    # stairs up the west wall
    for i in range(7):
        z = 5 + i
        if i:
            b.fill((1, y, z), (3, y + i - 1, z), "tuff_bricks")
        b.fill((1, y + i, z), (3, y + i, z), "tuff_brick_stairs[facing=south]")
    # balconies: west from the stair head, south, east
    for a, c in (((1, 12), (4, 23)), ((5, 19), (19, 23)), ((20, 12), (23, 23))):
        b.fill((a[0], deck, a[1]), (c[0], deck, c[1]), "waxed_oxidized_cut_copper")
    rail = deck + 1
    for z in range(12, 19):
        b.put(4, rail, z, "iron_bars[north=true,south=true]")
        b.put(20, rail, z, "iron_bars[north=true,south=true]")
    for x in range(5, 20):
        b.put(x, rail, 19, "iron_bars[east=true,west=true]")
    for x in range(21, 24):
        b.put(x, rail, 12, "iron_bars[east=true,west=true]")
    for x in (4, 20):
        for z in (12, 19):
            b.column(x, z, y, deck - 1, "waxed_copper_block|waxed_chiseled_copper")
    # the way on, from the south balcony
    for x in (11, 12, 13):
        for yy in range(rail, rail + 3):
            b.put(x, yy, 24, "air")
    b.jigsaw(r.cx, deck, 24, "south_up", target="entrance", pool="trial_chambers/corridor", final="tuff_bricks")
    # a great copper column with gale lamps in the middle of the hall
    b.fill((11, y, 9), (13, 16, 11), "waxed_oxidized_copper|createevenmorerecipes:verdigris_column|waxed_copper_block")
    for yy in (5, 10, 15):
        for x, z in ((12, 9), (12, 11), (11, 10), (13, 10)):
            b.put(x, yy, z, "createevenmorerecipes:gale_lamp")
    # cog reliefs on the north and east walls
    for cx in (5, 19):
        for dx, dy in ((0, 0), (1, 0), (-1, 0), (0, 1), (0, -1), (2, 2), (-2, 2), (2, -2), (-2, -2)):
            b.put(cx + dx, 10 + dy, 0, "createevenmorerecipes:copper_cog_panel")
    r.lights()
    for x in (2, 22):
        b.put(x, y + 3, 2, "createevenmorerecipes:gale_lamp")
    b.spawner(7, y, 15, "trial_atrium")
    b.spawner(17, y, 15, "trial_atrium")
    b.vault(23, rail, 17, "west", "trial_ominous")
    b.vault(23, rail, 21, "west", "trial")
    b.chest(1, rail, 21, "east", "trial_treasury")
    b.barrel(22, y, 2, "trial_works")


def flame_gallery(b):
    r = b.room(0, 0, 11, 19, theme="trial")
    b.entrance(r)
    b.way_on(r)
    y = r.feet
    for i, z in enumerate((4, 7, 10, 13)):
        for x in ((2, 3, 4, 5, 6) if i % 2 == 0 else (4, 5, 6, 7, 8)):
            b.trap(x, r.y + 1, z, "ruin_flame_vent")
    r.lights()
    b.chest(1, y, 17, "north", "trial_forge")


def gas_cellar(b):
    r = b.room(0, 0, 13, 13, theme="trial")
    b.entrance(r)
    b.way_on(r)
    y = r.feet
    for x, z in ((3, 4), (9, 4), (6, 6), (3, 9), (9, 9)):
        b.trap(x, r.y + 1, z, "ruin_gas_vent")
    for x in (1, 11):
        for z in (3, 4, 8, 9):
            b.put(x, y, z, "barrel[facing=up,open=false]|composter|decorated_pot|air")
    r.lights()
    b.barrel(1, y, 11, "trial_works")
    b.chest(11, y, 11, "north", "trial_cistern")


def web_tunnel(b):
    r = b.room(0, 0, 9, 17, theme="trial")
    b.entrance(r)
    b.way_on(r)
    y = r.feet
    for x in range(1, 8):
        for z in range(3, 15):
            for dy in range(3):
                if b.chance(x, y + dy, z) < (0.3 if x in (1, 2, 6, 7) else 0.07):
                    b.put(x, y + dy, z, "cobweb")
    r.lights()
    b.spawner(2, y, 8, "trial_nest")
    b.chest(7, y, 8, "west", "trial_menagerie")


def chart_room(b):
    r = b.room(0, 0, 11, 11, theme="trial")
    b.entrance(r)
    b.way_on(r)
    y = r.feet
    b.put(2, y, 5, "cartography_table")
    b.put(8, y, 5, "lectern[facing=west]")
    for z in (2, 3, 7, 8):
        b.column(1, z, y, y + 1, "bookshelf")
        b.column(9, z, y, y + 1, "bookshelf")
    r.lights()
    b.chest(2, y, 4, "east", "trial_charts")


TRIAL_ROOMS = [
    {"id": "copper_gearworks", "size": (21, 10, 21), "weight": 60, "build": gearworks},
    {"id": "flooded_cistern", "size": (21, 13, 21), "weight": 80, "build": cistern},
    {"id": "wind_shaft", "size": (17, 22, 17), "weight": 60, "build": wind_shaft},
    {"id": "gauntlet_arena", "size": (25, 10, 25), "weight": 80, "build": gauntlet},
    {"id": "hidden_treasury", "size": (16, 7, 13), "weight": 5, "build": treasury},
    {"id": "trapped_crossing", "size": (11, 7, 17), "weight": 6, "build": crossing},
    {"id": "parkour_hallway", "size": (11, 11, 21), "weight": 8, "build": parkour},
    {"id": "bulb_vault", "size": (15, 7, 13), "weight": 6, "build": bulb_vault},
    {"id": "overseer_wing", "size": (25, 12, 25), "weight": 40, "build": overseer_wing},
    {"id": "archive", "size": (21, 11, 21), "weight": 40, "build": archive},
    {"id": "menagerie", "size": (21, 9, 21), "weight": 40, "build": menagerie},
    {"id": "forge", "size": (23, 10, 21), "weight": 40, "build": forge},
    {"id": "flame_gallery", "size": (11, 7, 19), "weight": 6, "build": flame_gallery},
    {"id": "gas_cellar", "size": (13, 7, 13), "weight": 5, "build": gas_cellar},
    {"id": "web_tunnel", "size": (9, 7, 17), "weight": 6, "build": web_tunnel},
    {"id": "chart_room", "size": (11, 7, 11), "weight": 5, "build": chart_room},
    # in place of vanilla's atrium, which weighs 1 among the corridor pieces
    {"id": "copper_atrium", "size": (25, 18, 25), "weight": 1, "pool": "corridor", "build": atrium},
]

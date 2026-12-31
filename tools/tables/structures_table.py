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
  where    "surface" | "buried" | "sea" | "underground" | "nether"; "depth": blocks the floor sits under the ground or
           the water (surface 1, buried n), or "heights": (min, max) absolute y for underground and nether
  size     (x, y, z), at most 48 each. spacing / separation / salt: random spread placement, kept off trial chambers
  biomes   biome ids or "#tags"
  group    "battle" for War Ruins II (its own "every one" advancement); "own_map": True keeps it off Field Maps
  build    function(b): draws the layout with the Builder below. Cells it never touches keep the world's own block,
           so say "air" where the inside has to be empty. Ready-made rooms, corridors, arenas and towers: rooms.py.
PREFABS (bottom of this file): whole structures from one line, no layout code (prefabs.py). Use them before drawing by hand.
TRIAL_ROOMS: rooms added to the vanilla trial chambers (new chambers only), one dict each:
  id, size, build (as above; b.entrance(room) on the room at z 0, b.way_on(room) if the chamber goes on behind it),
  weight   against the vanilla pieces of the pool (hallway: a chamber is 150, a plain hallway piece 1 to 10)
  pool     "hallway" (default), or e.g. "chamber/addon" with its own b.jigsaw(...); "ns:path" is a pool of our own, written as
           worldgen JSON (POOL_FALLBACKS: what it ends in), which b.way_on(room, side, pool) of another room leads into
  Example:
    def guard_post(b):
        r = b.room(0, 0, 11, 11, theme="trial")
        b.entrance(r)
        r.spawner("camp_yard").chest("camp").lights()
    TRIAL_ROOMS = [{"id": "guard_post", "size": (11, 7, 11), "weight": 40, "build": guard_post}]
Enemies of enemies_table.py can be named in loadouts and arenas by their id.

Builder: put(x,y,z,block) fill((x1,y1,z1),(x2,y2,z2),block) walls(a,b,block) (four sides only) column(x,z,y1,y2,block)
ladder(x,z,y1,y2,facing) spawner(x,y,z,loadout) chest(x,y,z,facing,table) barrel(x,y,z,table) vault(x,y,z,facing,table)
drum(x,y,z,arena) trap(x,y,z,kind,facing) (a ruin trap of area_devices_table.py; "up" if left out) bell(x,y,z,mobs) mortar(x,y,z) dump(x,y,z) (Legion objectives).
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
    # War Ruins II: the Iron Legion
    "ship_hold": {"normal": [("legion_grenadier", 2), ("pillager", 3), ("war_hound", 2)],
                  "ominous": [("legion_grenadier", 3), ("war_hound", 3), ("legion_hookman", 2)], "total": 8, "at_once": 3},
    "ship_mid": {"normal": [("vindicator", 3), ("legion_hookman", 2), ("standard_bearer", 1)],
                 "ominous": [("legion_hookman", 3), ("standard_bearer", 1), ("bulwark", 2)], "total": 7, "at_once": 3},
    "ship_deck": {"normal": [("legion_marksman", 2), ("pillager", 3)],
                  "ominous": [("legion_marksman", 3), ("legion_grenadier", 2)], "total": 5, "at_once": 2},
    "dock_pier": {"normal": [("war_hound", 3), ("legion_marksman", 1), ("pillager", 2)],
                  "ominous": [("war_hound", 3), ("legion_marksman", 2), ("legion_hookman", 2)], "total": 7, "at_once": 3},
    "dock_house": {"normal": [("legion_hookman", 2), ("vindicator", 2), ("legion_grenadier", 1)],
                   "ominous": [("legion_hookman", 3), ("standard_bearer", 1), ("bulwark", 2)], "total": 7, "at_once": 2},
    "fort_yard": {"normal": [("legion_grenadier", 2), ("standard_bearer", 1), ("vindicator", 3)],
                  "ominous": [("legion_grenadier", 3), ("standard_bearer", 1), ("bulwark", 2), ("sapper", 2)],
                  "total": 8, "at_once": 3},
    "fort_wall": {"normal": [("legion_marksman", 2), ("pillager", 3), ("sentry_turret", 1)],
                  "ominous": [("legion_marksman", 3), ("sentry_turret", 2), ("pillager", 2)], "total": 5, "at_once": 2},
    "fort_walker": {"normal": [("siege_walker", 1)], "ominous": [("siege_walker", 1)], "total": 1, "at_once": 1,
                    "ominous_total": 1, "ominous_at_once": 1, "per_player": 0, "reward": "marshal"},
    "depot_platform": {"normal": [("pillager", 3), ("legion_hookman", 2), ("sapper", 2), ("war_hound", 2)],
                       "ominous": [("legion_hookman", 3), ("legion_grenadier", 2), ("standard_bearer", 1), ("bulwark", 2)],
                       "total": 8, "at_once": 3},
    "depot_train": {"normal": [("sentry_turret", 1), ("vindicator", 2), ("legion_marksman", 2)],
                    "ominous": [("sentry_turret", 2), ("legion_marksman", 3), ("standard_bearer", 1)], "total": 6, "at_once": 2},
    "nether_camp": {"normal": [("war_hound", 3), ("piglin_brute", 1), ("legion_grenadier", 2), ("blaze", 1)],
                    "ominous": [("war_hound", 4), ("legion_grenadier", 2), ("standard_bearer", 1), ("blaze", 2)],
                    "total": 8, "at_once": 3},
    "nether_siege": {"normal": [("legion_hookman", 2), ("standard_bearer", 1), ("wither_skeleton", 2)],
                     "ominous": [("legion_hookman", 3), ("standard_bearer", 1), ("wither_skeleton", 3), ("sapper", 2)],
                     "total": 7, "at_once": 2},
    "hold_gate": {"normal": [("vindicator", 2), ("bulwark", 2), ("standard_bearer", 1), ("war_hound", 2)],
                  "ominous": [("bulwark", 3), ("standard_bearer", 1), ("war_hound", 3), ("legion_hookman", 2)],
                  "total": 10, "at_once": 3},
    "hold_court": {"normal": [("sentry_turret", 1), ("legion_grenadier", 2), ("legion_marksman", 2)],
                   "ominous": [("sentry_turret", 2), ("legion_grenadier", 3), ("legion_marksman", 2)], "total": 8, "at_once": 3},
    "hold_guard": {"normal": [("bulwark", 2), ("legion_hookman", 2), ("field_artificer", 1), ("squall_trooper", 1)],
                   "ominous": [("bulwark", 3), ("legion_hookman", 2), ("field_artificer", 2), ("standard_bearer", 1)],
                   "total": 8, "at_once": 3},
    "hold_warlord": {"normal": [("legion_warlord", 1)], "ominous": [("legion_warlord", 1)], "total": 1, "at_once": 1,
                     "ominous_total": 1, "ominous_at_once": 1, "per_player": 0, "reward": "warlord"},
    # vanilla trial chamber rooms: spawners pay like vanilla's ("reward": "trial")
    "trial_works": {"normal": [("copper_sentry", 1), ("rust_crawler", 2), ("zombie", 3), ("husk", 2), ("skeleton", 2)],
                    "ominous": [("copper_sentry", 2), ("rust_crawler", 2), ("husk", 3), ("skeleton", 2), ("sapper", 1)], "total": 6, "at_once": 2, "reward": "trial"},
    "trial_cistern": {"normal": [("rust_crawler", 1), ("drowned", 4), ("bogged", 2)],
                      "ominous": [("rust_crawler", 2), ("drowned", 3), ("bogged", 3), ("mire_stalker", 1)], "total": 6, "at_once": 2, "reward": "trial"},
    "trial_frost_gate": {"normal": [("stray", 3), ("skeleton", 2), ("rime_husk", 2)],
                         "ominous": [("stray", 3), ("rime_husk", 2), ("icebound_sentry", 1)], "total": 4, "at_once": 2, "reward": "trial"},
    "trial_glacier": {"normal": [("stray", 2), ("frost_weaver", 2), ("sleet_breeze", 1)],
                      "ominous": [("stray", 2), ("frost_weaver", 3), ("sleet_breeze", 2)], "total": 4, "at_once": 2, "reward": "trial"},
    "trial_frozen_cistern": {"normal": [("drowned", 4), ("rime_husk", 1)], "ominous": [("drowned", 4), ("icebound_sentry", 2)],
                             "total": 4, "at_once": 2, "reward": "trial"},
    # War Ruins III chat 2: the works
    "graveyard_field": {"normal": [("burrower", 2), ("repair_drone", 1), ("sapper", 2), ("zombie", 2)],
                        "ominous": [("burrower", 3), ("repair_drone", 2), ("sentry_turret", 1), ("sapper", 2)], "total": 6, "at_once": 2},
    "graveyard_wrecks": {"normal": [("burrower", 2), ("repair_drone", 1), ("aegis_drone", 1)],
                         "ominous": [("burrower", 3), ("repair_drone", 1), ("aegis_drone", 1), ("sentry_turret", 1)], "total": 5, "at_once": 2},
    "factory_floor": {"normal": [("flame_strider", 1), ("repair_drone", 1), ("husk", 3), ("sapper", 2)],
                      "ominous": [("flame_strider", 2), ("repair_drone", 1), ("aegis_drone", 1), ("sapper", 2)], "total": 6, "at_once": 2},
    "factory_line": {"normal": [("mine_layer", 1), ("aegis_drone", 1), ("sentry_turret", 2), ("vindicator", 2)],
                     "ominous": [("mine_layer", 2), ("aegis_drone", 1), ("flame_strider", 1), ("sentry_turret", 2)], "total": 6, "at_once": 2},
    "airfield_apron": {"normal": [("mine_layer", 1), ("aegis_drone", 1), ("pillager", 3), ("legion_marksman", 1)],
                       "ominous": [("mine_layer", 2), ("aegis_drone", 1), ("repair_drone", 1), ("legion_marksman", 2)], "total": 7, "at_once": 2},
    "airfield_hangar": {"normal": [("flame_strider", 1), ("burrower", 1), ("repair_drone", 1), ("vindicator", 2)],
                        "ominous": [("flame_strider", 1), ("burrower", 2), ("repair_drone", 1), ("mine_layer", 1)], "total": 5, "at_once": 2},
    "trial_puzzle": {"normal": [("frost_weaver", 2), ("rime_husk", 2), ("icebound_sentry", 1)],
                     "ominous": [("frost_weaver", 2), ("rime_husk", 2), ("icebound_sentry", 2), ("sleet_breeze", 1)],
                     "total": 4, "at_once": 2, "reward": "trial"},
    "trial_engine": {"normal": [("rime_husk", 3), ("icebound_sentry", 2)],
                     "ominous": [("rime_husk", 3), ("icebound_sentry", 3), ("sleet_breeze", 1)], "total": 5, "at_once": 2, "reward": "trial"},
    "trial_rime_archive": {"normal": [("stray", 3), ("frost_weaver", 2)],
                           "ominous": [("stray", 3), ("frost_weaver", 2), ("sleet_breeze", 2)], "total": 4, "at_once": 2, "reward": "trial"},
    "trial_barracks": {"normal": [("stray", 2), ("rime_husk", 3), ("icebound_sentry", 1)],
                       "ominous": [("rime_husk", 3), ("icebound_sentry", 3), ("stray", 2)], "total": 6, "at_once": 2, "reward": "trial"},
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
    # War Ruins IV chat 2: underground, the Legion's diggers
    "tunnel_run": {"normal": [("legion_tunneler", 3), ("legion_gas_trooper", 2), ("legion_powder_sapper", 2), ("pillager", 2)],
                   "ominous": [("legion_tunneler", 3), ("legion_gas_trooper", 3), ("legion_powder_sapper", 2), ("bulwark", 1)],
                   "total": 7, "at_once": 3},
    "tunnel_face": {"normal": [("drill_crawler", 2), ("legion_lurker", 2), ("legion_tunneler", 2)],
                    "ominous": [("drill_crawler", 3), ("legion_lurker", 3), ("legion_tunneler", 2)], "total": 6, "at_once": 2},
    "mine_shafts": {"normal": [("legion_lurker", 3), ("drill_crawler", 2), ("legion_powder_sapper", 2), ("legion_gas_trooper", 1)],
                    "ominous": [("legion_lurker", 3), ("drill_crawler", 3), ("legion_gas_trooper", 2), ("legion_powder_sapper", 2)],
                    "total": 7, "at_once": 3},
    "mine_foreman": {"normal": [("legion_foreman", 1)], "ominous": [("legion_foreman", 1)], "total": 1, "at_once": 1,
                     "ominous_total": 1, "ominous_at_once": 1, "per_player": 0},
    # War Ruins IV chat 3: the command complex and the foundry
    "command_guard": {"normal": [("legion_tunneler", 2), ("legion_powder_sapper", 2), ("legion_gas_trooper", 2), ("bulwark", 1)],
                      "ominous": [("legion_tunneler", 3), ("legion_powder_sapper", 2), ("legion_gas_trooper", 2), ("bulwark", 2)],
                      "total": 7, "at_once": 3},
    "command_works": {"normal": [("drill_crawler", 2), ("legion_lurker", 2), ("field_artificer", 1), ("legion_tunneler", 2)],
                      "ominous": [("drill_crawler", 3), ("legion_lurker", 3), ("field_artificer", 1), ("legion_tunneler", 2)],
                      "total": 6, "at_once": 2},
    "foundry_line": {"normal": [("drill_crawler", 3), ("legion_powder_sapper", 2), ("field_artificer", 1), ("legion_tunneler", 1)],
                     "ominous": [("drill_crawler", 4), ("legion_powder_sapper", 2), ("field_artificer", 1), ("legion_tunneler", 2)],
                     "total": 7, "at_once": 3},
    "borer_dock": {"normal": [("borer", 1)], "ominous": [("borer", 1)], "total": 1, "at_once": 1, "ominous_total": 1,
                   "ominous_at_once": 1, "per_player": 0},
}

MAP = "createevenmorerecipes:ruins/field_map"
CHART = "createevenmorerecipes:ruins/chamber_chart"
FROST_CHART = "createevenmorerecipes:ruins/frost_chart"
DROWNED_CHART = "createevenmorerecipes:ruins/drowned_chart"
EMBER_CHART = "createevenmorerecipes:ruins/ember_chart"
_SIGHT = "tacz:attachment@createevenmorerecipes:overseers_optic"
_MUZZLE = "tacz:attachment@createevenmorerecipes:gale_muzzle"
_PIECE = "createevenmorerecipes:overseer_key_fragment"
_SHARD = "createevenmorerecipes:rime_key_shard"
_GALE, _BOMB, _TONIC = ("createevenmorerecipes:gale_flask", "createevenmorerecipes:verdigris_bomb",
                       "createevenmorerecipes:copper_tonic")
_EVER, _AMBER, _TABLET, _THAW, _ICE_BOMB = ("createevenmorerecipes:" + n for n in
                                             ("everfrost_shard", "rime_amber", "frostbound_tablet", "thaw_tonic", "icicle_bomb"))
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
    "trial_frost_gate": (4, [("bread", 2, 4, 5), ("cooked_salmon", 2, 4, 4), ("arrow", 6, 12, 4), ("snowball", 4, 12, 3), (_SHARD, 1, 1, 3), (_THAW, 1, 2, 2),
                          ("createevenmorerecipes:pepper_pasty", 1, 3, 3)],
                         "minecraft:flint_and_steel"),
    "trial_frost": (4, [("cooked_salmon", 2, 5, 5), ("arrow", 6, 14, 4), ("emerald", 2, 5, 4), ("snowball", 4, 12, 3),
                        ("blue_ice", 1, 4, 2), ("experience_bottle", 1, 3, 2), (_TONIC, 1, 2, 2), (_PIECE, 1, 1, 1), (_SHARD, 1, 1, 4),
                        (_EVER, 1, 1, 2), (_THAW, 1, 2, 2), (_ICE_BOMB, 1, 3, 2), ("createevenmorerecipes:ginger_snap", 2, 4, 3), (FROST_CHART, 1, 1, 1)]),
    "trial_rime_archive": (5, [("paper", 3, 8, 6), ("book", 1, 4, 5), ("book+enchant", 1, 1, 4), ("experience_bottle", 2, 4, 3),
                               ("emerald", 2, 5, 4), (FROST_CHART, 1, 1, 5), (_SHARD, 1, 2, 4), (_TABLET, 1, 1, 1), (_EVER, 1, 2, 3)]),
    "trial_barracks": (4, [("cooked_salmon", 2, 5, 5), ("arrow", 6, 16, 5), ("emerald", 2, 4, 3), ("name_tag", 1, 1, 1),
                           (_SHARD, 1, 2, 4), (_THAW, 1, 2, 3), (_ICE_BOMB, 1, 3, 3), (FROST_CHART, 1, 1, 1),
                           ("createevenmorerecipes:ember_dumpling", 2, 4, 3)]),
    # an extra roll for every ominous frozen vault
    "frost_bonus": (1, [(_EVER, 2, 5, 6), (_TABLET, 1, 1, 1), (_AMBER, 1, 3, 3), ("diamond", 1, 3, 3), (_SHARD, 2, 3, 3),
                        (FROST_CHART, 1, 1, 2), ("golden_apple", 1, 2, 2)]),
    "trial_reliquary": (5, [("emerald", 4, 10, 6), ("experience_bottle", 3, 6, 4), ("diamond", 1, 2, 2), ("golden_apple", 1, 2, 3),
                            ("enchanted_golden_apple", 1, 1, 1),
                            (_SHARD, 1, 2, 6), (_EVER, 1, 2, 4), (_AMBER, 1, 2, 3)]),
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
    # War Ruins II battlefields
    "battle": (6, [("cooked_porkchop", 2, 5, 5), ("arrow", 8, 24, 7), ("gunpowder", 2, 6, 5), ("emerald", 2, 6, 4),
                   ("golden_carrot", 2, 4, 3), (_FRAG, 1, 3, 4), (_FLASH, 1, 2, 3), (_DRESS, 1, 3, 4), (_RALLY, 1, 1, 2),
                   (PLATE, 1, 2, 2), (MAP, 1, 1, 2)]),
    # War Ruins IV underground
    "tunnel": (6, [("cooked_beef", 2, 5, 5), ("torch", 4, 12, 6), ("coal", 3, 9, 5), ("gunpowder", 2, 6, 5), ("emerald", 2, 5, 4),
                   ("arrow", 8, 20, 4), ("createevenmorerecipes:cave_flare", 1, 3, 4), ("createevenmorerecipes:gas_canister", 1, 2, 2),
                   ("createevenmorerecipes:breaching_charge", 1, 2, 2), (_DRESS, 1, 3, 3), (PLATE, 1, 1, 2), (MAP, 1, 1, 2),
                   ("createevenmorerecipes:command_map_scrap", 1, 1, 3)]),
    "dump": (3, [("gunpowder", 2, 5, 5), ("emerald", 1, 3, 3), ("tacz:ammo@556x45", 6, 12, 2), (_FRAG, 1, 2, 2)]),
}
# Each battlefield's war chest always gives its piece of intel; the five make the War Dossier.
_INTEL = "createevenmorerecipes:intel_%s"
_SCRAP = "createevenmorerecipes:command_map_scrap"
_BATTLE_VAULT = [("emerald", 8, 18, 6), ("experience_bottle", 6, 12, 5), ("golden_apple", 1, 3, 4), ("ender_pearl", 2, 4, 3),
                 ("book+enchant", 1, 2, 6), (PLATE, 3, 5, 6), (_RALLY, 1, 2, 3), ("tacz:attachment@scope_retro_2x", 1, 1, 2),
                 ("tacz:attachment@createevenmorerecipes:legion_marksman_scope", 1, 1, 1),
                 ("tacz:ammo@308", 12, 24, 3), ("diamond", 1, 2, 1),
                 ("table:createevenmorerecipes:ruins/war_journal", 1, 1, 4)]
VAULTS = {
    # the Frozen Vaults' own vaults (Trial Key / Ominous Trial Key)
    "trial_frozen": (3, [("emerald", 4, 12, 6), ("experience_bottle", 3, 6, 4), ("golden_apple", 1, 2, 3), ("book+enchant", 1, 1, 4),
                         (_EVER, 1, 3, 6), (_AMBER, 1, 2, 3), (_THAW, 1, 3, 3), (_ICE_BOMB, 2, 4, 3), (_SHARD, 1, 2, 3)]),
    "trial_frozen_ominous": (4, [("emerald", 8, 18, 5), ("experience_bottle", 6, 12, 4), ("diamond", 1, 3, 3),
                                 ("enchanted_golden_apple", 1, 1, 1), ("book+enchant", 1, 2, 5), (_EVER, 2, 4, 7), (_TABLET, 1, 1, 2),
                                 (_AMBER, 2, 3, 3)], "table:createevenmorerecipes:ruins/chest/frost_bonus"),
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
                    (_RALLY, 2, 3, 3), ("tacz:attachment@createevenmorerecipes:warlord_reflex_sight", 1, 1, 1)], TROPHY % "citadel"),
    **{name: (6, _BATTLE_VAULT, _INTEL % intel) for name, intel in (
        ("airship", "flight_log"), ("dock", "manifest"), ("fort", "firing_orders"), ("depot", "timetable"),
        ("nether_siege", "dispatch"))},
    "stronghold": (9, _BATTLE_VAULT + [("totem_of_undying", 1, 1, 3), ("enchanted_golden_apple", 1, 1, 2),
                                     ("tacz:attachment@createevenmorerecipes:dreadnought_compensator", 1, 1, 2),
                                     ("tacz:attachment@createevenmorerecipes:warlord_reflex_sight", 1, 1, 1)], PLATE),
    **{name: (6, _BATTLE_VAULT, TROPHY % trophy) for name, trophy in (
        ("graveyard", "graveyard"), ("factory", "factory"), ("airfield", "airfield"))},
    "tunnels": (6, _BATTLE_VAULT, TROPHY % "tunnel", _SCRAP),
    "deep_foundry": (7, _BATTLE_VAULT + [("createevenmorerecipes:deep_charge", 1, 1, 3)], TROPHY % "deepforge", _SCRAP),
    "command": (9, _BATTLE_VAULT + [("totem_of_undying", 1, 1, 3), ("createevenmorerecipes:borer_scale", 1, 2, 3),
                                    ("createevenmorerecipes:warforged_plate", 2, 4, 5)], TROPHY % "command"),
    "trial_treasury": (3, [("emerald", 6, 14, 6), ("experience_bottle", 4, 8, 4), ("golden_apple", 1, 2, 3), ("book+enchant", 1, 2, 5),
                           ("diamond", 1, 2, 2), ("wind_charge", 6, 12, 3), (_PIECE, 1, 2, 5), (_SIGHT, 1, 1, 2),
                           (_MUZZLE, 1, 1, 2), ("tacz:attachment@createevenmorerecipes:sentinel_laser", 1, 1, 1)]),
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
                   (_SIGHT, 1, 1, 3), (_MUZZLE, 1, 1, 3),
                   ("tacz:attachment@createevenmorerecipes:overseers_stock", 1, 1, 2), ("tacz:attachment@createevenmorerecipes:sentinel_laser", 1, 1, 2)],
               "createevenmorerecipes:overseer_trophy"),
}, "frozen_gauntlet": {
    "block": "gauntlet_lever", "per_player": True,
    "waves": [
        [("rime_husk", 4)],
        [("frost_weaver", 3), ("stray", 2)],
        [("icebound_sentry", 2), ("rime_husk", 3)],
        [("sleet_breeze", 2), ("icebound_sentry", 2), ("frost_weaver", 2)],
    ],
    "reward": (5, [("emerald", 3, 8, 6), ("experience_bottle", 3, 8, 5), ("golden_apple", 1, 1, 3), ("blue_ice", 2, 6, 2),
                   ("book+enchant", 1, 1, 4), (_SHARD, 1, 2, 6)], "createevenmorerecipes:rimebound_trophy"),
}, "rimewarden": {
    # the boss hall: its lever takes a Rime Key
    "block": "gauntlet_lever", "per_player": True, "key": "createevenmorerecipes:rime_key",
    "waves": [[("rimewarden", 1)]],
    "reward": (6, [("emerald", 8, 16, 6), ("experience_bottle", 8, 16, 5), ("golden_apple", 1, 3, 4), ("book+enchant", 1, 2, 6),
                   ("diamond", 1, 3, 3), ("enchanted_golden_apple", 1, 1, 1), (_TONIC, 2, 3, 3)],
               "createevenmorerecipes:rimewarden_trophy"),
}, "hoarfrost_engine": {
    # the deep vault: its lever takes a Deep Vault Key
    "block": "gauntlet_lever", "per_player": True, "key": "createevenmorerecipes:deep_vault_key",
    "waves": [[("hoarfrost_engine", 1)]],
    "reward": (7, [("emerald", 10, 20, 6), ("experience_bottle", 10, 18, 5), ("golden_apple", 2, 4, 4), ("book+enchant", 1, 2, 7),
                   ("diamond", 2, 4, 3), ("enchanted_golden_apple", 1, 1, 1), (_EVER, 3, 6, 4), (_TABLET, 1, 1, 2),
                   (FROST_CHART, 1, 1, 1)], "createevenmorerecipes:hoarfrost_trophy"),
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
_WARLORD = [("emerald", 16, 32, 4), ("golden_apple", 2, 4, 3), (PLATE, 4, 8, 4), (_RALLY, 2, 3, 2),
            ("experience_bottle", 16, 24, 3)]
REWARDS = {"warlord": {"normal": (_WARLORD, 1.0), "ominous": (_WARLORD, 1.0)},
           "ruin": {"normal": (_SUPPLIES, 0.4), "ominous": (_OMINOUS, 1.0)},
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


def _ground(b, block, air_from=1):
    """A round patch of trampled ground with clear air above it; the corners stay the landscape's."""
    W, H, D = b.size
    for x in range(W):
        for z in range(D):
            if ((x - W // 2) / (W / 2)) ** 2 + ((z - D // 2) / (D / 2)) ** 2 <= 1.02:
                b.put(x, 0, z, block)
                b.column(x, z, air_from, H - 1, "air")


def dreadnought(b):
    W, H, D = b.size
    cz = D // 2
    hull = "createevenmorerecipes:rusted_plating|createevenmorerecipes:rusted_plating|createevenmorerecipes:scorched_brick"
    _ground(b, "coarse_dirt|gravel|coarse_dirt|blackstone")
    half = {x: max(2, round(8 * (1 - ((x - 23) / 22) ** 2) ** 0.5)) for x in range(3, W - 3)}
    for x, w in half.items():
        torn = 21 <= x <= 24  # the hull broke here: the way in
        for z in range(cz - w, cz + w + 1):
            b.put(x, 0, z, "spruce_planks|spruce_planks|dark_oak_planks")
            if b.chance(x, 6, z) < (0.35 if torn else 0.93) and abs(z - cz) <= w - 1:
                b.put(x, 6, z, "spruce_planks|dark_oak_planks")
        for side in (-w, w):
            if not torn:
                b.column(x, cz + side, 1, 6, hull)
                b.put(x, 7, cz + side, "dark_oak_fence[east=true,west=true]|air")
    for x in (3, W - 4):
        b.fill((x, 1, cz - half[x]), (x, 6, cz + half[x]), hull)
    # the ribs of the burst envelope, with what is left of its cloth
    for x in range(7, W - 6, 1):
        rib = x % 5 == 2
        for dz in range(-8, 9):
            y = 8 + round(9 * max(0.0, 1 - (dz / 8.5) ** 2) ** 0.5)
            if rib:
                b.column(x, cz + dz, y - 1 if abs(dz) < 7 else 7, y, "createevenmorerecipes:rusted_plating_wall[up=true]")
            elif x < 19 and b.chance(x, y, dz + 8) < 0.55:
                b.put(x, y, cz + dz, "gray_wool|light_gray_wool|black_wool")
    # stern: the bridge, a cabin on the deck, reached by a ladder from the hold
    b.walls((33, 7, cz - 4), (40, 10, cz + 4), "stripped_spruce_log[axis=y]|spruce_planks")
    b.fill((33, 11, cz - 4), (40, 11, cz + 4), "dark_oak_slab[type=bottom]")
    b.fill((33, 7, cz - 1), (33, 9, cz + 1), "air")
    b.put(39, 7, cz - 3, "cartography_table")
    b.put(39, 7, cz + 3, "lectern[facing=west]")
    b.chest(39, 7, cz, "west", "battle")
    b.put(37, 10, cz, "soul_lantern[hanging=true]")
    b.column(30, cz - 3, 1, 6, "spruce_planks")
    b.ladder(29, cz - 3, 1, 7, "west")
    for x in (10, 18, 27, 35):
        b.put(x, 5, cz, "lantern[hanging=true]")
    b.vault(W - 6, 1, cz, "west", "airship")
    b.barrel(W - 7, 1, cz - 3, "battle")
    b.barrel(W - 7, 1, cz + 3, "ammo_cache")
    for x, z in ((8, cz - 3), (9, cz - 3), (8, cz + 3), (31, cz + 4)):
        b.dump(x, 1, z)
    b.bell(27, 7, cz + 3, ["pillager", "legion_grenadier", "war_hound"])
    b.spawner(12, 1, cz, "ship_hold")
    b.spawner(31, 1, cz, "ship_mid")
    b.spawner(14, 7, cz, "ship_deck")


def dock(b):
    W, H, D = b.size
    plank = "spruce_planks|spruce_planks|dark_oak_planks"
    # piers on piles: one along the shore side, two out to the gunboat
    for x1, z1, x2, z2 in ((2, 9, 28, 13), (4, 14, 8, 22), (22, 14, 26, 22)):
        b.fill((x1, 6, z1), (x2, 9, z2), "air")
        b.fill((x1, 5, z1), (x2, 5, z2), plank)
        for x in (x1, x2):
            for z in range(z1, z2 + 1, 4):
                b.column(x, z, 0, 4, "stripped_spruce_log[axis=y]")
                b.put(x, 6, z, "spruce_fence")
    # the gunboat, settled on the bottom with her deck awash
    for x in range(3, 29):
        w = 3 if 6 <= x <= 25 else (2 if 4 <= x <= 27 else 1)
        for z in range(26 - w, 26 + w + 1):
            b.column(x, z, 2, 4, "createevenmorerecipes:rusted_plating")
            b.put(x, 5, z, "createevenmorerecipes:rusted_plating|dark_oak_planks")
            b.column(x, z, 6, 11, "air")
    b.walls((11, 6, 24), (18, 9, 28), "createevenmorerecipes:rusted_plating|createevenmorerecipes:scorched_brick")
    b.fill((11, 10, 24), (18, 10, 28), "createevenmorerecipes:rusted_plating_slab[type=bottom]")
    b.fill((13, 6, 24), (14, 8, 24), "air")
    b.chest(17, 6, 26, "west", "battle")
    b.column(20, 26, 6, 12, "polished_basalt[axis=y]")
    b.put(20, 13, 26, "createevenmorerecipes:war_brazier")
    b.mortar(6, 6, 26)
    b.dump(23, 6, 27)
    b.dump(24, 6, 27)
    # the warehouse on its own platform at the shore end
    b.fill((10, 0, 0), (10, 4, 0), "stripped_spruce_log[axis=y]")
    r = b.room(8, 0, 15, 10, h=7, theme="stone", y=4, doors="s")
    for x in (8, 22):
        for z in (0, 9):
            b.column(x, z, 0, 3, "stripped_spruce_log[axis=y]")
    r.lights()
    r.vault("dock", "n").chest("battle", "nw").barrel("ammo_cache", "ne")
    for x in (10, 11, 19, 20):
        b.put(x, 6, 7, "createevenmorerecipes:war_crate|barrel[facing=up]")
    b.spawner(15, 6, 4, "dock_house")
    b.spawner(15, 6, 11, "dock_pier")
    b.bell(3, 6, 10, ["pillager", "war_hound", "legion_marksman"])
    b.barrel(27, 6, 10, "ammo_cache")


def artillery_fort(b):
    W, H, D = b.size
    cx = W // 2
    stone = "stone_bricks|stone_bricks|cracked_stone_bricks|andesite|cobblestone"
    b.fill((0, 0, 0), (W - 1, 0, D - 1), "cobblestone|gravel|andesite")
    b.fill((0, 1, 0), (W - 1, H - 1, D - 1), "air")
    b.walls((2, 1, 2), (W - 3, 5, D - 3), stone)
    for x in range(2, W - 2, 2):
        for z in (2, D - 3):
            b.put(x, 6, z, stone)
    for z in range(2, D - 2, 2):
        for x in (2, W - 3):
            b.put(x, 6, z, stone)
    b.fill((cx - 2, 1, D - 3), (cx + 2, 4, D - 3), "air")
    # gun platforms in the corners, each with a ladder; three still hold their mortars
    for i, (tx, tz) in enumerate(((0, 0), (W - 7, 0), (0, D - 7), (W - 7, D - 7))):
        b.walls((tx, 1, tz), (tx + 6, 7, tz + 6), stone)
        b.fill((tx + 1, 1, tz + 1), (tx + 5, 6, tz + 5), "air")
        b.fill((tx, 8, tz), (tx + 6, 8, tz + 6), "polished_andesite")
        for x in range(tx, tx + 7):
            for z in range(tz, tz + 7):
                if (x in (tx, tx + 6) or z in (tz, tz + 6)) and (x + z) % 2 == 0:
                    b.put(x, 9, z, "createevenmorerecipes:sandbags")
        door_x = tx + 6 if tx == 0 else tx
        b.fill((door_x, 1, tz + 3), (door_x, 3, tz + 3), "air")
        lx = tx + 1 if tx == 0 else tx + 5
        b.ladder(lx, tz + 3, 1, 8, "east" if tx == 0 else "west")
        if i < 3:
            b.mortar(tx + 3, 9, tz + 3)
        else:
            b.put(tx + 3, 9, tz + 3, "createevenmorerecipes:war_crate")
        b.barrel(tx + 3, 1, tz + 1, "ammo_cache")
    # the command bunker against the north wall
    r = b.room(cx - 7, 3, 15, 10, h=6, theme="stone", y=0, doors="s")
    r.lights()
    r.vault("fort", "n").chest("battle", "nw").chest("battle", "ne")
    r.spawner("fort_wall", -4)
    # the magazine: sandbagged stacks of shells
    for x in (8, 9, 10):
        for z in (17, 18):
            b.dump(x, 1, z)
    for x in range(7, 12):
        b.put(x, 1, 20, "createevenmorerecipes:sandbags")
    for x in range(cx - 4, cx + 5):
        if abs(x - cx) > 1:
            b.put(x, 1, D - 6, "createevenmorerecipes:sandbags")
    b.bell(W - 9, 1, 17, ["pillager", "legion_grenadier", "vindicator"])
    b.spawner(cx, 1, 17, "fort_walker")
    b.spawner(cx - 6, 1, 24, "fort_yard")
    b.spawner(cx + 6, 1, 24, "fort_wall")


def rail_depot(b):
    W, H, D = b.size
    brick = "deepslate_bricks|deepslate_bricks|cracked_deepslate_bricks|deepslate_tiles"
    b.fill((0, 0, 0), (W - 1, 0, D - 1), "cobbled_deepslate|gravel")
    b.fill((1, 1, 1), (W - 2, H - 2, D - 2), "air")
    b.walls((0, 1, 0), (W - 1, H - 2, D - 1), brick)
    b.fill((0, H - 1, 0), (W - 1, H - 1, D - 1), brick)
    b.fill((1, 1, 1), (W - 2, 1, 7), "polished_andesite|andesite")  # the platform
    for x in range(1, W - 1):
        for z in (11, 14):
            b.put(x, 1, z, "rail[shape=east_west]")
        b.put(x, 0, 12, "spruce_planks|gravel")
    for x in range(6, W - 4, 8):
        b.column(x, 7, 2, H - 2, "polished_basalt[axis=y]")
        b.put(x, H - 2, 4, "soul_lantern[hanging=true]")
        b.put(x + 3, H - 2, 15, "soul_lantern[hanging=true]")
    # the armoured train: an engine and two cars, doors toward the platform
    armour = "createevenmorerecipes:rusted_plating|createevenmorerecipes:rusted_plating|blackstone"
    for x0, length in ((4, 10), (16, 12), (30, 12)):
        x1 = x0 + length - 1
        b.fill((x0, 2, 10), (x1, 2, 15), "polished_blackstone")
        b.walls((x0, 3, 10), (x1, 5, 15), armour)
        b.fill((x0, 6, 10), (x1, 6, 15), "createevenmorerecipes:rusted_plating_slab[type=bottom]")
        b.fill((x0 + length // 2 - 1, 3, 10), (x0 + length // 2, 5, 10), "air")
        b.fill((x0 + length // 2 - 1, 1, 9), (x0 + length // 2, 1, 9), "polished_andesite_slab[type=top]")
        for x in range(x0 + 2, x1, 3):
            b.put(x, 4, 15, "iron_bars[east=true,west=true]")
        for x in (x0 + 1, x1 - 1):
            for z in (11, 14):
                b.put(x, 1, z, "polished_blackstone")
    b.column(5, 12, 7, 8, "polished_blackstone_wall[up=true]")
    b.mortar(8, 7, 12)
    b.vault(40, 3, 12, "west", "depot")
    b.chest(17, 3, 14, "north", "battle")
    b.barrel(26, 3, 14, "ammo_cache")
    b.chest(2, 2, 1, "south", "battle")
    b.barrel(W - 3, 2, 1, "ammo_cache")
    for x, z in ((12, 2), (13, 2), (12, 3), (33, 2), (34, 2)):
        b.dump(x, 2, z)
    for x in (20, 21, 22):
        b.put(x, 2, 2, "createevenmorerecipes:war_crate")
    b.bell(W - 6, 2, 4, ["pillager", "legion_hookman", "sapper"])
    b.spawner(12, 2, 5, "depot_platform")
    b.spawner(30, 2, 5, "depot_platform")
    b.spawner(34, 3, 12, "depot_train")


def nether_camp(b):
    W, H, D = b.size
    cx, cz = W // 2, D // 2
    _ground(b, "blackstone|polished_blackstone_bricks|soul_soil|blackstone")
    for x in range(W):
        for z in range(D):
            d = ((x - cx) ** 2 + (z - cz) ** 2) ** 0.5
            if cx - 1.6 < d <= cx - 0.4 and not (z > cz and abs(x - cx) <= 2) and b.chance(x, 1, z) < 0.9:
                b.column(x, z, 1, 3 + int(b.chance(x, 2, z) * 2), "polished_basalt[axis=y]|basalt[axis=y]")
    for ox, oz in ((5, cz - 3), (W - 10, cz - 3), (cx - 2, 4)):  # tents
        for z in range(oz, oz + 6):
            for x, y in ((0, 1), (1, 2), (2, 3), (3, 2), (4, 1)):
                b.put(ox + x, y, z, "red_wool|black_wool|red_wool")
    for dx in (-6, 6):  # two siege engines, half built
        for z in (cz + 5, cz + 8):
            b.column(cx + dx, z, 1, 4, "crimson_stem[axis=y]")
        b.fill((cx + dx, 4, cz + 5), (cx + dx, 4, cz + 8), "crimson_planks")
        b.fill((cx + dx - 1, 5, cz + 6), (cx + dx + 1, 5, cz + 6), "crimson_slab[type=bottom]")
    for dx, dz in ((-9, -8), (9, -8), (-9, 8), (9, 8)):
        b.column(cx + dx, cz + dz, 1, 3, "polished_blackstone_wall[up=true]")
        b.put(cx + dx, 4, cz + dz, "createevenmorerecipes:war_brazier")
    b.vault(cx, 1, 5, "south", "nether_siege")
    b.chest(7, 1, cz - 2, "south", "battle")
    b.barrel(W - 8, 1, cz - 2, "ammo_cache")
    b.mortar(cx, 1, cz)
    for x in (cx - 1, cx, cx + 1):
        b.dump(x, 1, cz - 4)
    b.bell(cx + 3, 1, cz + 2, ["piglin_brute", "war_hound", "legion_grenadier"])
    b.spawner(cx - 4, 1, cz + 2, "nether_camp")
    b.spawner(cx + 4, 1, cz - 2, "nether_camp")
    b.spawner(cx, 1, cz + 8, "nether_siege")


def stronghold(b):
    W, H, D = b.size
    cx = W // 2
    black = "polished_blackstone_bricks|polished_blackstone_bricks|cracked_polished_blackstone_bricks|createevenmorerecipes:scorched_brick"
    b.fill((0, 0, 0), (W - 1, 0, D - 1), "blackstone|coarse_dirt|gravel|cobbled_deepslate")
    b.fill((0, 1, 0), (W - 1, H - 1, D - 1), "air")
    for inset in (1, 2):
        b.walls((inset, 1, inset), (W - 1 - inset, 7, D - 1 - inset), black)
    for x in range(1, W - 1, 2):
        b.put(x, 8, 1, black)
        b.put(x, 8, D - 2, black)
    for z in range(1, D - 1, 2):
        b.put(1, 8, z, black)
        b.put(W - 2, 8, z, black)
    b.fill((cx - 2, 1, D - 3), (cx + 2, 5, D - 2), "air")
    for tx in (0, W - 7):
        for tz in (0, D - 7):
            b.walls((tx, 1, tz), (tx + 6, 12, tz + 6), black)
            b.fill((tx + 1, 1, tz + 1), (tx + 5, 11, tz + 5), "air")
            b.fill((tx, 12, tz), (tx + 6, 12, tz + 6), "createevenmorerecipes:rusted_plating")
            door_x = tx + 6 if tx == 0 else tx
            b.fill((door_x, 1, tz + 3), (door_x, 3, tz + 3), "air")
            b.barrel(tx + 3, 1, tz + 1, "ammo_cache")
            lx = tx + 1 if tx == 0 else tx + 5
            b.ladder(lx, tz + 3, 1, 12, "east" if tx == 0 else "west")
            if tz:
                b.mortar(tx + 3, 13, tz + 3)
            else:
                b.put(tx + 3, 13, tz + 3, "createevenmorerecipes:war_brazier")
    # banners on the gate towers
    for x in (cx - 4, cx + 3):
        b.fill((x, 1, D - 4), (x + 1, 11, D - 1), black)
        b.column(x if x < cx else x + 1, D - 1, 12, 14, "red_wool")
    # the keep and its throne hall
    b.walls((11, 1, 4), (W - 12, 14, 26), black)
    b.walls((12, 15, 5), (W - 13, 15, 25), "polished_blackstone_wall[up=true]")
    b.fill((11, 14, 4), (W - 12, 14, 26), "createevenmorerecipes:scorched_brick")
    b.fill((12, 0, 5), (W - 13, 0, 25), "polished_blackstone|gilded_blackstone|polished_blackstone|polished_blackstone")
    b.fill((cx - 2, 1, 26), (cx + 2, 5, 26), "air")
    b.fill((cx - 2, 0, 9), (cx + 2, 0, 25), "nether_bricks|red_nether_bricks")
    for x in (15, W - 16):
        for z in (9, 15, 21):
            b.column(x, z, 1, 13, "polished_basalt[axis=y]")
            b.put(x + (1 if x < cx else -1), 8, z, "soul_lantern[hanging=false]")
            b.put(x + (1 if x < cx else -1), 7, z, "createevenmorerecipes:rusted_plating")
    b.fill((cx - 3, 1, 5), (cx + 3, 1, 8), "polished_blackstone_bricks")
    b.put(cx, 2, 6, "polished_blackstone_brick_stairs[facing=north]")
    b.column(cx, 5, 2, 5, "gilded_blackstone")
    b.vault(cx - 3, 2, 6, "south", "stronghold")
    b.vault(cx + 3, 2, 6, "south", "stronghold")
    b.chest(13, 1, 6, "south", "battle")
    b.chest(W - 14, 1, 6, "south", "battle")
    b.spawner(cx, 1, 13, "hold_warlord")
    b.spawner(cx - 6, 1, 22, "hold_guard")
    b.spawner(cx + 6, 1, 22, "hold_guard")
    # the court before the keep
    for x in range(cx - 10, cx + 11, 2):
        if abs(x - cx) > 2:
            b.put(x, 1, 33, "createevenmorerecipes:sandbags")
    for x in (7, 8, 9):
        for z in (15, 16):
            b.dump(x, 1, z)
            b.dump(W - 1 - x, 1, z)
    b.bell(cx - 8, 1, 30, ["vindicator", "legion_hookman", "war_hound"])
    b.bell(cx + 8, 1, 30, ["pillager", "legion_grenadier", "bulwark"])
    b.spawner(cx, 1, 39, "hold_gate")
    b.spawner(8, 1, 28, "hold_court")
    b.spawner(W - 9, 1, 28, "hold_court")


# War Ruins III chat 2: the works, where the machines wake up
def _wreck(b, x, z):
    """A walker that fell where it stood: two legs, a torso tipped over them, a cold core."""
    plate = "createevenmorerecipes:rusted_plating"
    for dx in (0, 4):
        b.column(x + dx, z, 1, 3, "iron_bars")
        b.put(x + dx, 1, z + 1, "iron_block")
    b.fill((x, 4, z - 1), (x + 4, 5, z + 1), plate)
    b.fill((x + 1, 6, z - 1), (x + 3, 6, z), plate)
    b.put(x + 2, 5, z + 2, "redstone_lamp[lit=false]")
    b.put(x + 5, 4, z, "iron_bars")


def graveyard(b):
    W, H, D = b.size
    cx = W // 2
    _ground(b, "coarse_dirt|coarse_dirt|gravel|podzol")
    for x, z in ((3, 7), (21, 5), (6, 24), (22, 22)):
        _wreck(b, x, z)
    for x, z in ((12, 6), (9, 14), (25, 14), (15, 27), (27, 18), (5, 17)):
        b.column(x, z, 1, 2, "createevenmorerecipes:rusted_plating")
        b.put(x + 1, 1, z, "iron_bars")
    # the scrap shed where the salvage was stacked
    r = b.room(cx - 5, 11, 11, 9, h=6, theme="stone", y=0, doors="sw")
    r.lights()
    r.vault("graveyard", "n").chest("battle", "nw").barrel("ammo_cache", "ne")
    b.spawner(cx - 7, 1, 7, "graveyard_wrecks")
    b.spawner(cx + 8, 1, 23, "graveyard_field")
    b.spawner(cx - 6, 1, 23, "graveyard_field")
    b.bell(cx + 3, 1, 23, ["legion_hookman", "vindicator"])


def factory(b):
    W, H, D = b.size
    cx = W // 2
    brick = "bricks|bricks|cracked_stone_bricks|stone_bricks"
    b.fill((0, 0, 0), (W - 1, 0, D - 1), "stone|andesite|gravel")
    b.fill((0, 1, 0), (W - 1, H - 1, D - 1), "air")
    b.walls((1, 1, 1), (W - 2, 8, D - 2), brick)
    for x in range(1, W - 1, 4):
        b.column(x, 1, 9, 10, "bricks")
        b.put(x, 11, 1, "campfire[lit=true,signal_fire=true]")
    b.fill((1, 9, 2), (W - 2, 9, 4), "createevenmorerecipes:rusted_plating")
    b.fill((cx - 2, 1, D - 2), (cx + 2, 4, D - 2), "air")
    # the two lines: furnaces still lit, presses still falling
    for x in (6, W - 7):
        for z in range(6, D - 8, 3):
            b.put(x - 2 if x < cx else x + 2, 1, z, "blast_furnace[facing=%s,lit=true]" % ("east" if x < cx else "west"))
            b.put(x, 1, z, "polished_andesite")
        b.fill((x, 6, 5), (x, 6, D - 9), "createevenmorerecipes:rusted_plating")
        for z in (8, 14, 20):
            b.column(x, z, 7, 8, "chain[axis=y]")
            b.trap(x, 5, z, "ruin_press", "down")
    for z in (10, 18):
        b.trap(1 + 1, 2, z, "ruin_flame_vent", "east")
        b.trap(W - 3, 2, z, "ruin_flame_vent", "west")
    b.fill((cx - 1, 0, 4), (cx + 1, 0, D - 6), "smooth_stone")
    for x in (3, W - 4):
        for z in (4, 12, 22):
            b.put(x, 4, z, "lantern[hanging=true]")
            b.column(x, z, 5, 8, "chain[axis=y]")
    b.vault(cx, 1, 3, "south", "factory")
    b.chest(3, 1, 2, "south", "battle")
    b.chest(W - 4, 1, 2, "south", "battle")
    b.barrel(3, 1, D - 3, "ammo_cache")
    b.barrel(W - 4, 1, D - 3, "ammo_cache")
    for x in (cx - 4, cx + 4):
        b.dump(x, 1, 5)
    b.spawner(cx, 1, 8, "factory_line")
    b.spawner(cx - 5, 1, 18, "factory_floor")
    b.spawner(cx + 5, 1, 18, "factory_floor")


def airfield(b):
    W, H, D = b.size
    cz = D // 2
    b.fill((0, 0, 0), (W - 1, 0, D - 1), "coarse_dirt|grass_block|gravel")
    b.fill((0, 1, 0), (W - 1, H - 1, D - 1), "air")
    b.fill((1, 0, cz - 3), (W - 2, 0, cz + 3), "stone|andesite|smooth_stone|gravel")
    for x in range(3, W - 3, 4):
        b.fill((x, 0, cz), (x + 1, 0, cz), "white_concrete")
    # the plane that never got up: a broken fuselage and one wing across the runway
    plate = "createevenmorerecipes:rusted_plating"
    b.fill((14, 1, cz - 1), (28, 3, cz + 1), plate)
    b.fill((15, 2, cz), (27, 2, cz), "air")
    b.fill((20, 1, cz - 1), (21, 3, cz + 1), "air")
    b.fill((17, 2, cz - 7), (19, 2, cz + 6), plate)
    b.fill((14, 4, cz), (15, 6, cz), plate)
    b.put(29, 2, cz, "iron_bars")
    b.chest(16, 1, cz, "east", "battle")
    # control tower and hangar
    b.tower(2, 1, 6, 9, theme="stone")
    b.put(4, 1, 8, "createevenmorerecipes:war_crate")
    r = b.room(W - 17, 0, 15, 10, h=7, theme="stone", y=0, doors="sw")
    r.lights()
    r.vault("airfield", "n").chest("battle", "ne").barrel("ammo_cache", "nw")
    r.spawner("airfield_hangar", 3)
    for x in range(10, W - 6, 6):
        for z in (cz - 5, cz + 5):
            b.column(x, z, 1, 2, "cobblestone_wall")
            b.put(x, 3, z, "createevenmorerecipes:war_brazier")
    b.dump(10, 1, D - 4)
    b.dump(11, 1, D - 4)
    b.bell(8, 1, cz + 6, ["pillager", "legion_grenadier"])
    b.spawner(10, 1, cz - 5, "airfield_apron")
    b.spawner(33, 1, cz + 6, "airfield_apron")


_TUNNEL_ROCK = "stone|stone|andesite|cobblestone|tuff"
_TUNNEL_FLOOR = "gravel|cobblestone|packed_mud|coarse_dirt"


def _drift(b, x1, z1, x2, z2):
    """A timbered tunnel, 3 wide and 3 high, standing at y 2 like the rooms; (x1, z1)-(x2, z2) is its middle line."""
    along = "x" if z1 == z2 else "z"
    for i in range((x2 - x1 if along == "x" else z2 - z1) + 1):
        for j in range(-2, 3):
            x, z = (x1 + i, z1 + j) if along == "x" else (x1 + j, z1 + i)
            b.put(x, 0, z, _TUNNEL_ROCK)  # gravel may not lie on nothing
            b.put(x, 1, z, _TUNNEL_FLOOR)
            if abs(j) == 2:
                b.fill((x, 2, z), (x, 4, z), _TUNNEL_ROCK)
            else:
                b.fill((x, 2, z), (x, 4, z), "air")
            b.put(x, 5, z, _TUNNEL_ROCK)
        if i % 4 == 2:  # a timber set
            for j in (-1, 1):
                x, z = (x1 + i, z1 + j) if along == "x" else (x1 + j, z1 + i)
                b.fill((x, 2, z), (x, 4, z), "createevenmorerecipes:shoring_beam[axis=y]")
            x, z = (x1 + i, z1) if along == "x" else (x1, z1 + i)
            b.put(x, 4, z, "createevenmorerecipes:shoring_beam[axis=%s]" % ("z" if along == "x" else "x"))


def sapper_tunnels(b):
    wall = {"floor": _TUNNEL_FLOOR, "wall": _TUNNEL_ROCK, "trim": "createevenmorerecipes:bunker_shoring", "roof": _TUNNEL_ROCK,
            "pillar": "createevenmorerecipes:shoring_beam[axis=y]", "light": "lantern[hanging=true]"}
    entry = b.room(0, 14, 11, 11, h=7, theme=wall, doors="e")
    hub = b.room(15, 15, 9, 9, h=7, theme=wall, doors="nsew")
    powder = b.room(14, 0, 11, 11, h=7, theme=wall, doors="s")
    barracks = b.room(14, 28, 11, 11, h=7, theme=wall, doors="n")
    face = b.room(28, 13, 11, 13, h=7, theme=wall, doors="w")
    for r in (entry, hub, powder, barracks, face):
        b.fill((r.x1, 0, r.z1), (r.x2, 0, r.z2), _TUNNEL_ROCK)
    for x1, z1, x2, z2 in ((10, 19, 15, 19), (23, 19, 28, 19), (19, 10, 19, 15), (19, 23, 19, 28)):
        _drift(b, x1, z1, x2, z2)
    for r in (entry, hub, powder, barracks, face):
        r.lights()
    entry.barrel("ammo_cache", "nw").chest("tunnel", "sw")
    entry.spawner("tunnel_run", -1)
    hub.spawner("tunnel_run")
    powder.chest("tunnel", "nw").barrel("ammo_cache", "ne")
    powder.spawner("tunnel_face", 0, 1)
    for x, z in ((17, 3), (18, 3), (20, 3), (17, 4)):
        b.dump(x, 2, z)
    barracks.furnish("barracks").chest("tunnel", "se")
    barracks.spawner("tunnel_run", 0, -1)
    face.vault("tunnels", "e").chest("tunnel", "ne").barrel("tunnel", "se")
    face.spawner("tunnel_face", -2, -3).spawner("tunnel_face", -2, 3)
    b.fill((37, 2, 15), (37, 4, 16), "gravel|cobblestone|iron_ore|stone")  # the working face
    for x, z in ((13, 19), (25, 19), (19, 12), (19, 26)):
        b.put(x, 1, z, "gravel")
        b.trigger(x, 2, z - 1 if x == 19 else z, "legion_mine")
    b.trap(21, 1, 19, "ruin_gas_vent")
    b.trap(19, 1, 33, "ruin_gas_vent")
    b.trigger(26, 2, 18, "cracked_prop")
    b.trigger(20, 2, 25, "cracked_prop")
    b.bell(22, 2, 30, ["pillager", "legion_tunneler", "legion_powder_sapper"])


def collapsed_mine(b):
    W, H, D = b.size
    b.fill((0, 0, 0), (W - 1, H - 1, D - 1), _TUNNEL_ROCK)
    b.fill((0, 1, 0), (W - 1, 1, D - 1), _TUNNEL_FLOOR)
    b.fill((0, 0, 0), (W - 1, 0, D - 1), _TUNNEL_ROCK)
    # the worked-out cavern, its roof ragged
    for x in range(2, W - 14):
        for z in range(3, D - 3):
            top = 7 + int(b.chance(x // 3, 0, z // 3) * 4)
            if min(x - 2, W - 15 - x, z - 3, D - 4 - z) == 0:
                top -= 2
            b.fill((x, 2, z), (x, top, z), "air")
    for x in range(4, W - 14):  # the haulage line, broken here and there
        if b.chance(x, 2, 16) > 0.18:
            b.put(x, 2, D // 2, "rail[shape=east_west]")
    for x in range(5, W - 15, 6):  # timber sets, one in three fallen
        for z in (D // 2 - 3, D // 2 + 3):
            b.fill((x, 2, z), (x, 5 if b.chance(x, 1, z) > 0.3 else 3, z), "createevenmorerecipes:shoring_beam[axis=y]")
        if b.chance(x, 3, 0) > 0.3:
            b.fill((x, 6, D // 2 - 3), (x, 6, D // 2 + 3), "createevenmorerecipes:shoring_beam[axis=z]")
            b.put(x, 5, D // 2, "lantern[hanging=true]")
    for x, z in ((8, 6), (15, 25), (22, 7), (11, 23), (19, 11), (6, 20)):  # rock falls
        for dx in range(-2, 3):
            for dz in range(-2, 3):
                height = 3 - max(abs(dx), abs(dz)) - int(b.chance(x + dx, 4, z + dz) * 2)
                if height > 0:
                    b.fill((x + dx, 2, z + dz), (x + dx, 1 + height, z + dz), "cobblestone|cobblestone|stone|gravel|tuff")
    # the north gallery, a ladder up to it
    b.fill((6, 5, 3), (20, 5, 6), "spruce_planks|spruce_planks|createevenmorerecipes:bunker_shoring")
    b.fill((6, 6, 3), (20, 8, 6), "air")
    b.ladder(13, 7, 2, 5, "south")
    b.column(13, 6, 2, 4, "createevenmorerecipes:shoring_beam[axis=y]")
    b.chest(7, 6, 3, "south", "tunnel")
    b.barrel(20, 6, 3, "ammo_cache")
    b.chest(3, 2, D - 4, "north", "tunnel")
    for x, z in ((9, D // 2 + 2), (17, D // 2 - 2), (24, D // 2 + 1)):
        b.trigger(x, 2, z, "cracked_prop")
    b.trigger(21, 2, D // 2, "legion_mine")
    b.spawner(12, 2, 11, "mine_shafts")
    b.spawner(18, 2, 22, "mine_shafts")
    b.spawner(13, 6, 4, "mine_shafts")
    # the Foreman's office at the far end of the line
    hall = b.room(W - 15, 6, 15, 21, h=9, theme={"floor": _TUNNEL_FLOOR, "wall": _TUNNEL_ROCK,
                  "trim": "createevenmorerecipes:bunker_shoring", "roof": _TUNNEL_ROCK,
                  "pillar": "createevenmorerecipes:shoring_beam[axis=y]", "light": "lantern[hanging=true]"}, doors="w")
    b.fill((hall.x1, 0, hall.z1), (hall.x2, 0, hall.z2), _TUNNEL_ROCK)
    hall.pillars(3).lights()
    hall.vault("tunnels", "e").chest("tunnel", "ne").barrel("ammo_cache", "se")
    hall.spawner("mine_foreman", 2)


def _bunker_theme():
    return {"floor": "polished_andesite|polished_andesite|gravel|cracked_stone_bricks", "wall": "stone_bricks|cracked_stone_bricks|" + _TUNNEL_ROCK,
            "trim": "createevenmorerecipes:bunker_shoring", "roof": "stone_bricks|" + _TUNNEL_ROCK,
            "pillar": "createevenmorerecipes:shoring_beam[axis=y]", "light": "lantern[hanging=true]"}


def buried_command(b):
    wall = _bunker_theme()
    dock = b.room(14, 14, 19, 19, h=11, theme=wall, doors="nsew")
    war = b.room(17, 0, 13, 9, h=7, theme=wall, doors="s")
    barracks = b.room(17, 38, 13, 9, h=7, theme=wall, doors="n")
    armoury = b.room(0, 16, 9, 15, h=7, theme=wall, doors="nes")
    works = b.room(38, 16, 9, 15, h=7, theme=wall, doors="nsw")
    corners = [b.room(x, z, 9, 11, h=7, theme=wall, doors=d) for x, z, d in ((0, 0, "s"), (38, 0, "s"), (0, 36, "n"), (38, 36, "n"))]
    rooms = [dock, war, barracks, armoury, works] + corners
    for r in rooms:
        b.fill((r.x1, 0, r.z1), (r.x2, 0, r.z2), _TUNNEL_ROCK)
    for x1, z1, x2, z2 in ((23, 8, 23, 14), (23, 32, 23, 38), (8, 23, 14, 23), (32, 23, 38, 23), (4, 10, 4, 16), (4, 30, 4, 36),
                           (42, 10, 42, 16), (42, 30, 42, 36)):
        _drift(b, x1, z1, x2, z2)
    for r in rooms:
        r.lights()
    dock.pillars(2)
    dock.spawner("borer_dock")
    b.chest(16, 2, 16, "south", "tunnel")
    b.barrel(30, 2, 30, "ammo_cache")
    war.vault("command", "n").chest("tunnel", "nw").barrel("tunnel", "ne")
    for x in (20, 21, 25, 26):  # the plotting table
        b.put(x, 2, 4, "cartography_table")
    barracks.furnish("barracks").chest("tunnel", "se")
    barracks.spawner("command_guard")
    armoury.furnish("armory").chest("battle", "nw").barrel("ammo_cache", "sw")
    armoury.spawner("command_guard", 1, 0)
    works.furnish("forge").chest("tunnel", "ne").barrel("ammo_cache", "se")
    works.spawner("command_works", -1, 0)
    corners[0].furnish("storage").chest("tunnel", "nw")
    corners[1].furnish("cell").chest("battle", "ne")
    corners[1].spawner("command_works", 0, 2)
    corners[2].furnish("storage").barrel("ammo_cache", "sw")
    corners[2].spawner("command_guard", 0, -1)
    corners[3].furnish("library").chest("tunnel", "se")
    for x, z in ((23, 11), (23, 35), (11, 23), (35, 23)):
        b.put(x, 1, z, "gravel")
        b.trigger(x, 2, z, "legion_mine")
    for x, z in ((4, 13), (42, 33)):
        b.trigger(x, 2, z, "cracked_prop")
    b.trap(23, 1, 37, "ruin_gas_vent")
    b.bell(27, 2, 44, ["legion_tunneler", "legion_powder_sapper", "bulwark"])


def deep_foundry(b):
    wall = dict(_bunker_theme(), floor="polished_blackstone_bricks|cracked_polished_blackstone_bricks|blackstone",
                wall="deepslate_bricks|cracked_deepslate_bricks|blackstone", roof="deepslate_tiles|deepslate")
    hall = b.room(0, 0, 29, 31, h=12, theme=wall, doors="we")
    office = b.room(28, 9, 13, 13, h=7, theme=wall, doors="w")
    for r in (hall, office):
        b.fill((r.x1, 0, r.z1), (r.x2, 0, r.z2), "deepslate|blackstone")
    hall.channel("lava", "z", -9, 2).channel("lava", "z", 9, 2)
    for x in (4, 5, 6, 22, 23, 24):  # the plank-wide crossings
        b.put(x, hall.y + 1, 15, "polished_blackstone_bricks")
    hall.pillars(2).lights()
    office.lights()
    # the half-built second Borer on its blocks
    b.fill((11, 2, 9), (12, 3, 21), "polished_blackstone")
    b.fill((16, 2, 9), (17, 3, 21), "polished_blackstone")
    b.fill((11, 4, 11), (17, 6, 19), "waxed_exposed_cut_copper|iron_block|waxed_weathered_cut_copper")
    b.fill((13, 7, 17), (15, 7, 19), "waxed_copper_block")
    b.fill((12, 4, 10), (16, 6, 10), "iron_block")
    b.fill((13, 4, 9), (15, 6, 9), "iron_bars[east=true,west=true]")
    b.put(14, 5, 8, "grindstone[face=wall,facing=north]")
    for x, z in ((10, 9), (18, 21), (10, 21), (18, 9)):
        b.column(x, z, 2, 8, "chain")
    for x, z, block in ((3, 4, "blast_furnace[facing=south,lit=true]"), (4, 4, "blast_furnace[facing=south,lit=true]"),
                        (3, 26, "anvil"), (25, 4, "smithing_table"), (25, 26, "blast_furnace[facing=north,lit=true]")):
        b.put(x, 2, z, block)
    hall.spawner("foundry_line", -7, -9).spawner("foundry_line", 7, 9).spawner("command_works", 0, 10)
    hall.chest("tunnel", "nw").barrel("ammo_cache", "se")
    office.vault("deep_foundry", "e").chest("battle", "ne").barrel("tunnel", "se")
    b.trap(8, 1, 15, "ruin_flame_vent")
    b.trap(20, 1, 15, "ruin_flame_vent")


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
    # War Ruins II: the battlefields of the Iron Legion
    {"id": "crashed_dreadnought", "name": "Crashed Dreadnought", "about": "Find the Legion's fallen airship", "icon": "elytra",
     "where": "surface", "depth": 1, "size": (47, 19, 23), "spacing": 52, "separation": 22, "salt": 615204839,
     "biomes": _SURFACE + ["#minecraft:is_badlands", "minecraft:desert"], "build": dreadnought, "group": "battle"},
    {"id": "drowned_dock", "name": "Drowned Dock", "about": "Find the dock and its wrecked gunboat", "icon": "oak_boat",
     "where": "sea", "depth": 5, "size": (31, 15, 31), "spacing": 40, "separation": 16, "salt": 228971456,
     "biomes": ["#minecraft:is_ocean"], "build": dock, "group": "battle"},
    {"id": "artillery_fort", "name": "Artillery Fort", "about": "Find the fort that shells the mountain passes", "icon": "tnt",
     "where": "surface", "depth": 1, "size": (33, 16, 33), "spacing": 32, "separation": 12, "salt": 770432118,
     "biomes": ["#minecraft:is_mountain", "#minecraft:is_hill"], "build": artillery_fort, "group": "battle"},
    {"id": "rail_depot", "name": "Rail Depot", "about": "Find the armoured train under the ground", "icon": "rail",
     "where": "underground", "heights": (-28, 8), "size": (47, 10, 19), "spacing": 46, "separation": 18, "salt": 183355902,
     "biomes": ["#minecraft:is_overworld"], "build": rail_depot, "group": "battle"},
    {"id": "nether_siege_camp", "name": "Nether Siege Camp", "about": "Find the Legion's camp in the Nether", "icon": "blaze_rod",
     "where": "nether", "heights": (38, 70), "size": (31, 12, 31), "spacing": 30, "separation": 12, "salt": 964120377,
     "biomes": ["#minecraft:is_nether"], "build": nether_camp, "group": "battle", "own_map": True},
    {"id": "warlord_stronghold", "name": "Warlord's Stronghold", "about": "Reach the seat of the Warlord", "icon": "netherite_axe",
     "where": "surface", "depth": 1, "size": (47, 18, 47), "spacing": 90, "separation": 40, "salt": 301884725,
     "biomes": _SURFACE + ["#minecraft:is_badlands", "#minecraft:is_mountain"], "build": stronghold, "group": "battle",
     "own_map": True},
    # War Ruins III: the works, where older machines wake up
    {"id": "walker_graveyard", "name": "Walker Graveyard", "about": "Find where the old walkers fell", "icon": "iron_block",
     "where": "surface", "depth": 1, "size": (33, 12, 33), "spacing": 48, "separation": 20, "salt": 519283746,
     "biomes": _SURFACE + ["#minecraft:is_badlands", "minecraft:desert", "minecraft:swamp"], "build": graveyard, "group": "works"},
    {"id": "munitions_factory", "name": "Munitions Factory", "about": "Find the factory that never stopped", "icon": "blast_furnace",
     "where": "surface", "depth": 1, "size": (31, 14, 31), "spacing": 56, "separation": 24, "salt": 643019872,
     "biomes": _SURFACE, "build": factory, "group": "works"},
    {"id": "crashed_airfield", "name": "Crashed Airfield", "about": "Find the airfield and the plane that never left it", "icon": "feather",
     "where": "surface", "depth": 1, "size": (47, 14, 31), "spacing": 60, "separation": 26, "salt": 180745523,
     "biomes": ["minecraft:plains", "minecraft:sunflower_plains", "minecraft:snowy_plains", "minecraft:meadow",
                "minecraft:desert", "#minecraft:is_savanna"], "build": airfield, "group": "works"},
    # War Ruins IV: under the old battlefields
    {"id": "sapper_tunnels", "name": "Sapper Tunnels", "about": "Find the Legion's tunnels under the battlefields", "icon": "iron_pickaxe",
     "where": "underground", "heights": (-24, 12), "size": (39, 7, 39), "spacing": 44, "separation": 18, "salt": 273905514,
     "biomes": ["#minecraft:is_overworld"], "build": sapper_tunnels, "group": "tunnels"},
    {"id": "collapsed_mine", "name": "Collapsed Mine", "about": "Find the mine the Foreman still works", "icon": "rail",
     "where": "underground", "heights": (-40, -4), "size": (43, 13, 33), "spacing": 52, "separation": 22, "salt": 861540327,
     "biomes": ["#minecraft:is_overworld"], "build": collapsed_mine, "group": "tunnels"},
    {"id": "deep_foundry", "name": "Deep Foundry", "about": "Find the foundry where the digger was built", "icon": "lava_bucket",
     "where": "underground", "heights": (-54, -40), "size": (41, 14, 31), "spacing": 56, "separation": 24, "salt": 508177263,
     "biomes": ["#minecraft:is_overworld"], "build": deep_foundry, "group": "tunnels"},
    {"id": "buried_command", "name": "Buried Command Complex", "about": "Reach the Legion's command complex", "icon": "netherite_pickaxe",
     "where": "underground", "heights": (-44, -20), "size": (47, 13, 47), "spacing": 90, "separation": 40, "salt": 720491538,
     "biomes": ["#minecraft:is_overworld"], "build": buried_command, "group": "tunnels", "own_map": True},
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


# ---- the Frozen Vaults: the Frost Gate (a hallway room) and the wing behind it, in pools of our own ----------------------

_VAULTS_POOL = "createevenmorerecipes:frozen_vaults/"
_THIN = "createevenmorerecipes:thin_rime_ice"
_SEAL = "createevenmorerecipes:rime_seal"
_BRAZIER = "createevenmorerecipes:rime_brazier[lit=false]"


def frost_gate(b):
    r = b.room(0, 0, 21, 21, h=9, theme="frost")
    b.entrance(r)
    b.way_on(r, "s", _VAULTS_POOL + "galleries")
    b.way_on(r, "e", _VAULTS_POOL + "cistern")
    b.way_on(r, "w", _VAULTS_POOL + "reliquary")
    y = r.feet
    # the gate itself: an arch of blue ice across the hall
    for x in (6, 14):
        b.column(x, 7, y, y + 4, "blue_ice")
    b.fill((6, y + 5, 7), (14, y + 5, 7), "blue_ice|packed_ice|blue_ice")
    for x in (7, 13):
        b.put(x, y + 4, 7, "packed_ice")
    for x, z in ((8, 10), (12, 10)):
        b.put(x, y, z, _BRAZIER)
    for x, z in ((10, 9), (7, 14), (13, 14)):
        b.trap(x, r.y + 1, z, "ruin_frost_plate")
    r.lights()
    r.spawner("trial_frost_gate", -5, 4).spawner("trial_frost_gate", 5, 4)
    r.chest("trial_frost_gate", "nw")
    b.vault(19, y, 2, "west", "trial_frozen")


def glacier_galleries(b):
    r = b.room(0, 0, 21, 21, h=17, theme="frost", deck=4)
    y = r.y
    b.fill((1, y + 2, 1), (19, y + 3, 19), "powder_snow")
    b.entrance(r)
    b.way_on(r, pool=_VAULTS_POOL + "gauntlet")
    deck = y + 5  # ledge blocks; you stand one above
    b.fill((7, deck, 1), (13, deck, 3), "packed_ice")
    b.fill((7, deck, 17), (13, deck, 19), "packed_ice")
    for x, z in ((10, 6), (7, 8), (10, 10), (13, 12), (10, 14)):  # slippery stepping stones
        b.column(x, z, y + 2, deck, "blue_ice")
    for x, z in ((10, 10), (13, 12)):  # icicles over them
        b.column(x, z, 12, 15, "packed_ice")
        b.trap(x, 11, z, "ruin_icicle_drop", "down")
    # the west gallery: up the slope of ice to a vault
    for x, z, top in ((5, 10, deck), (3, 11, deck + 1)):
        b.column(x, z, y + 2, top, "blue_ice")
    b.fill((1, deck + 2, 13), (4, deck + 2, 16), "packed_ice")
    # the east gallery: a ledge with the spawner
    b.fill((15, deck, 5), (19, deck, 9), "packed_ice")
    # ladders out of the snow, up to each end
    for z, facing, at in ((4, "south", 9), (16, "north", 11)):
        for yy in range(y + 2, deck + 1):
            b.put(at, yy, z, "ladder[facing=%s]" % facing)
    r.lights()
    b.spawner(17, deck + 1, 7, "trial_glacier")
    b.vault(2, deck + 3, 15, "east", "trial_frozen")
    b.chest(18, deck + 1, 5, "west", "trial_frost")


def frozen_cistern(b):
    r = b.room(0, 0, 21, 21, h=13, theme="frost", deck=4)
    y = r.y
    deck = y + 5
    b.fill((1, y + 2, 1), (19, y + 4, 19), "water")
    b.fill((1, deck, 1), (19, deck, 19), _THIN)
    b.entrance(r)
    b.way_on(r, pool=_VAULTS_POOL + "puzzle")
    b.fill((8, deck, 1), (12, deck, 2), "polished_tuff")
    b.fill((8, deck, 18), (12, deck, 19), "polished_tuff")
    # a crooked line of sound ice across, and two islands out on the thin
    for x, z in ((10, z) for z in range(3, 7)):
        b.put(x, deck, z, "packed_ice")
    b.fill((6, deck, 7), (10, deck, 7), "packed_ice")
    b.fill((6, deck, 8), (6, deck, 12), "packed_ice")
    b.fill((6, deck, 12), (14, deck, 12), "packed_ice")
    b.fill((14, deck, 13), (14, deck, 15), "packed_ice")
    b.fill((10, deck, 15), (14, deck, 15), "packed_ice")
    b.fill((10, deck, 16), (10, deck, 17), "packed_ice")
    for x1 in (2, 16):
        b.fill((x1, deck, 9), (x1 + 2, deck, 11), "polished_tuff")
    # ways out of the water
    for x, facing in ((1, "east"), (19, "west")):
        for yy in range(y + 2, deck + 1):
            b.put(x, yy, 5, "ladder[facing=%s,waterlogged=%s]" % (facing, "true" if yy < deck else "false"))
    for x, z in ((4, 4), (16, 4), (4, 16), (16, 16)):
        b.column(x, z, y + 2, 11, "createevenmorerecipes:frost_quartz_pillar")
    r.lights()
    b.spawner(5, y + 2, 14, "trial_frozen_cistern")
    b.spawner(15, y + 2, 6, "trial_frozen_cistern")
    b.vault(2, deck + 1, 10, "east", "trial_frozen")
    b.vault(18, deck + 1, 10, "west", "trial_frozen_ominous")
    b.chest(3, deck + 1, 9, "south", "trial_frost")


def icebound_reliquary(b):
    r = b.room(0, 0, 13, 15, theme="frost")
    b.entrance(r)
    y = r.feet
    b.fill((1, y, 9), (11, r.y + r.h - 2, 9), _SEAL)
    for x in (3, 9):
        b.put(x, y, 7, _BRAZIER)
    b.trap(6, r.y + 1, 5, "ruin_frost_plate")
    r.lights()
    b.vault(3, y, 13, "north", "trial_frozen")
    b.vault(9, y, 13, "north", "trial_frozen_ominous")
    b.chest(6, y, 13, "north", "trial_reliquary")


def frost_alcove(b):
    """The end of a branch with no room for more."""
    r = b.room(0, 0, 7, 5, theme="frost")
    b.entrance(r)
    b.put(1, r.feet, 3, _BRAZIER)
    b.barrel(5, r.feet, 3, "trial_frost")
    b.put(3, r.y + r.h - 1, 2, "createevenmorerecipes:frost_quartz_block")


def snowdrift_passage(b):
    r = b.room(0, 0, 11, 17, theme="frost")
    b.entrance(r)
    b.way_on(r)
    y = r.feet
    for x, z in ((3, 3), (4, 3), (4, 4), (7, 7), (6, 7), (7, 8), (3, 11), (3, 12), (4, 12), (6, 13)):
        b.put(x, r.y + 1, z, "powder_snow")
    for x, z in ((1, 2), (2, 7), (9, 4), (8, 11), (1, 14), (9, 14)):
        b.put(x, y, z, "snow[layers=2]|snow[layers=4]|snow[layers=6]")
    for z, x, facing in ((5, 1, "east"), (10, 9, "west")):
        b.trap(x, y, z, "ruin_rime_vent", facing)
    b.put(9, y, 8, _BRAZIER)
    r.lights()
    b.chest(1, y, 15, "north", "trial_frost")


def ice_bridge(b):
    r = b.room(0, 0, 11, 21, h=11, theme="frost", deck=3)
    b.entrance(r)
    b.way_on(r)
    ledge = r.feet - 1
    b.fill((1, r.y + 2, 1), (9, r.y + 2, 19), "powder_snow")
    for z1, z2 in ((1, 3), (17, 19)):
        b.fill((1, r.y + 2, z1), (9, ledge, z2), "tuff_bricks")
    b.fill((5, ledge, 4), (5, ledge, 16), "blue_ice")
    for z in (8, 12):
        b.put(5, 9, z, "packed_ice")
        b.trap(5, 8, z, "ruin_icicle_drop", "down")
    b.ladder(1, 4, r.y + 2, ledge, "south")
    r.lights()
    b.chest(8, r.feet, 19, "north", "trial_frost")
    b.spawner(5, r.feet, 18, "trial_glacier")


def frozen_gauntlet(b):
    r = b.room(0, 0, 21, 21, h=10, theme="frost")
    b.entrance(r)
    b.way_on(r)
    y = r.feet
    for x in (4, 16):
        for z in (4, 16):
            b.column(x, z, y, r.y + r.h - 2, "blue_ice")
    for x, z in ((6, 10), (14, 10)):
        b.put(x, y, z, _BRAZIER)
    for x in range(1, 20):
        for z in range(1, 20):
            if 6.5 <= ((x - 10) ** 2 + (z - 10) ** 2) ** 0.5 < 7.5:
                b.put(x, r.y + 1, z, "blue_ice")
    r.lights()
    b.drum(10, y, 10, "frozen_gauntlet")
    r.chest("trial_frost", "nw")


def thaw_puzzle(b):
    r = b.room(0, 0, 17, 19, h=8, theme="frost")
    b.entrance(r)
    b.way_on(r)
    y = r.feet
    # heat them from the shallowest drift to the deepest: each drift stands as high as its crystal's turn
    for x, z, order in ((2, 4, 3), (14, 4, 1), (2, 8, 2), (14, 8, 4)):
        b.put(x, y, z, "createevenmorerecipes:thaw_crystal[order=%d,thawed=false]" % order)
        wall = 1 if x < 8 else 15
        b.fill((wall, y, z), (wall, y + order - 1, z), "snow_block")
    b.fill((1, y, 13), (15, r.y + r.h - 2, 13), _SEAL)
    b.put(8, y, 3, _BRAZIER)
    r.lights()
    b.spawner(8, y, 8, "trial_puzzle")
    b.vault(2, y, 16, "east", "trial_frozen")
    b.vault(14, y, 16, "west", "trial_frozen_ominous")
    b.chest(2, y, 17, "north", "trial_reliquary")


def rimewarden_hall(b):
    r = b.room(0, 0, 21, 21, h=12, theme="frost")
    b.entrance(r)
    y = r.feet
    for x, z in ((4, 6), (16, 6), (4, 11), (16, 11), (6, 16), (14, 16)):
        b.put(x, y, z, _BRAZIER)
    for x in (3, 17):
        for z in (3, 17):
            b.column(x, z, y, r.y + r.h - 2, "blue_ice|packed_ice")
    for x in range(1, 20):
        for z in range(1, 20):
            if 7.5 <= ((x - 10) ** 2 + (z - 11) ** 2) ** 0.5 < 8.5:
                b.put(x, r.y + 1, z, "createevenmorerecipes:frost_quartz_bricks")
    # a throne of ice against the far wall
    b.fill((7, y, 18), (13, y, 19), "packed_ice")
    b.fill((9, y + 1, 19), (11, y + 4, 19), "blue_ice")
    r.lights()
    b.drum(10, y, 11, "rimewarden")
    b.chest(1, y, 1, "south", "trial_frost_gate")


def buried_engine(b):
    r = b.room(0, 0, 21, 21, h=12, theme="frost")
    b.entrance(r)
    b.way_on(r)
    y = r.feet
    # the engine: a frozen drum of copper and iron in the middle, three levers round it
    b.fill((8, y, 9), (12, y + 2, 13), "waxed_weathered_copper|waxed_oxidized_copper|packed_ice")
    b.fill((9, y + 3, 10), (11, y + 4, 12), "copper_grate|waxed_oxidized_copper_grate")
    for x, z in ((8, 9), (12, 9), (8, 13), (12, 13)):
        b.column(x, z, y, r.y + r.h - 2, "iron_bars[east=false,west=false,north=false,south=false]")
    for x in (2, 18):
        for z in range(3, 19, 3):
            b.column(x, z, y, r.y + r.h - 2, "waxed_oxidized_copper")
    for x, z in ((4, 5), (16, 5), (10, 16)):
        b.put(x, y, z, "createevenmorerecipes:frost_engine_lever[pulled=false]")
    for x, z in ((6, 11), (14, 11)):
        b.put(x, y, z, _BRAZIER)
    # the seals over the side stores
    for x1, x2 in ((1, 4), (16, 19)):
        b.fill((x1, y, 17), (x2, y + 3, 17), _SEAL)
    b.fill((5, y, 17), (5, y + 3, 19), "polished_tuff")
    b.fill((15, y, 17), (15, y + 3, 19), "polished_tuff")
    b.fill((1, y + 4, 17), (5, y + 4, 19), "polished_tuff")
    b.fill((15, y + 4, 17), (19, y + 4, 19), "polished_tuff")
    for x, z in ((10, 6), (6, 15), (14, 15)):
        b.trap(x, r.y + 1, z, "ruin_frost_plate")
    r.lights()
    b.spawner(6, y, 8, "trial_engine")
    b.spawner(14, y, 8, "trial_engine")
    b.vault(2, y, 19, "north", "trial_frozen")
    b.vault(18, y, 19, "north", "trial_frozen_ominous")
    b.chest(3, y, 19, "north", "trial_reliquary")


def frozen_archive(b):
    r = b.room(0, 0, 17, 21, h=11, theme="frost")
    b.entrance(r)
    b.way_on(r)
    y = r.feet
    shelf = "bookshelf|bookshelf|chiseled_bookshelf|packed_ice"
    for z in (5, 9, 13):
        for x1, x2 in ((3, 6), (10, 13)):
            b.fill((x1, y, z), (x2, y + 2, z), shelf)
            for x in range(x1, x2 + 1):
                if b.chance(x, y + 3, z) < 0.4:
                    b.put(x, y + 3, z, "snow[layers=2]|snow[layers=3]")
    # a gallery along the far wall, up a ladder
    deck = y + 3
    b.fill((1, deck, 17), (15, deck, 19), "polished_tuff")
    b.ladder(1, 16, y, deck, "north")
    for x in (5, 11):
        b.column(x, 17, y, deck - 1, "blue_ice")
    for x in (8,):
        b.put(x, y, 2, "lectern[facing=south]")
    b.put(8, y, 11, _BRAZIER)
    b.trap(8, 8, 9, "ruin_icicle_drop", "down")
    b.put(8, 9, 9, "packed_ice")
    r.lights()
    b.spawner(8, y, 15, "trial_rime_archive")
    b.chest(2, deck + 1, 19, "north", "trial_rime_archive")
    b.chest(14, deck + 1, 19, "north", "trial_rime_archive")
    b.vault(8, deck + 1, 19, "north", "trial_frozen")


def hoarfrost_barracks(b):
    r = b.room(0, 0, 17, 21, h=8, theme="frost")
    b.entrance(r)
    b.way_on(r)
    y = r.feet
    # bunks down both walls, drifted over
    for z in (3, 7, 11, 15):
        for head, foot in ((1, 2), (15, 14)):
            b.put(head, y, z, "white_wool")
            b.put(foot, y, z, "light_blue_wool|blue_wool")
            b.put(head, y, z + 1, "snow[layers=2]|snow[layers=4]|air")
            b.put(foot, y, z + 1, "spruce_slab[type=bottom]")
    b.fill((6, y, 9), (10, y, 11), "spruce_slab[type=top]")
    for x, z in ((8, 5), (8, 15)):
        b.put(x, y, z, _BRAZIER)
    for x, z in ((5, 13), (11, 7)):
        b.put(x, r.y + 1, z, "powder_snow")
    b.trap(1, y, 18, "ruin_rime_vent", "east")
    r.lights()
    b.spawner(5, y, 9, "trial_barracks")
    b.spawner(11, y, 13, "trial_barracks")
    b.barrel(2, y, 19, "trial_barracks")
    b.chest(14, y, 19, "north", "trial_barracks")
    b.vault(15, y, 18, "west", "trial_frozen")


def deep_vault(b):
    # the antechamber, then the engine hall behind it; the boss wakes only to a Deep Vault Key
    r = b.room(0, 0, 21, 13, h=9, theme="frost")
    hall = b.room(0, 12, 21, 23, h=12, theme="frost")
    b.entrance(r)
    y = r.feet
    b.fill((8, y, 12), (12, y + 3, 12), "air")
    for x in (7, 13):
        b.column(x, 11, y, y + 4, "blue_ice")
    b.fill((7, y + 5, 11), (13, y + 5, 11), "blue_ice|packed_ice")
    for x in (4, 16):
        b.put(x, y, 6, _BRAZIER)
    b.trap(10, r.y + 1, 8, "ruin_frost_plate")
    r.lights()
    b.vault(1, y, 9, "east", "trial_frozen")
    b.vault(19, y, 9, "west", "trial_frozen_ominous")
    b.chest(1, y, 2, "east", "trial_reliquary")
    b.barrel(19, y, 2, "trial_frost")
    for x, z in ((4, 17), (16, 17), (4, 24), (16, 24), (6, 30), (14, 30)):
        b.put(x, y, z, _BRAZIER)
    for x in (3, 17):
        for z in (15, 31):
            b.column(x, z, y, hall.y + hall.h - 2, "waxed_oxidized_copper|blue_ice")
    for x in range(1, 20):
        for z in range(13, 34):
            if 7.5 <= ((x - 10) ** 2 + (z - 23) ** 2) ** 0.5 < 8.5:
                b.put(x, hall.y + 1, z, "createevenmorerecipes:frost_quartz_bricks")
    b.fill((8, y, 32), (12, y + 1, 33), "waxed_weathered_copper|packed_ice")
    b.fill((9, y + 2, 33), (11, y + 5, 33), "copper_grate|blue_ice")
    hall.lights()
    b.drum(10, y, 23, "hoarfrost_engine")


# a branch of the wing whose room does not fit ends in the alcove
POOL_FALLBACKS = {_VAULTS_POOL + b: _VAULTS_POOL + "end" for b in ("galleries", "cistern", "reliquary", "gauntlet", "puzzle")}

TRIAL_ROOMS = [
    {"id": "frost_gate", "size": (21, 9, 21), "weight": 80, "build": frost_gate},
    {"id": "glacier_galleries", "size": (21, 17, 21), "weight": 1, "pool": _VAULTS_POOL + "galleries", "build": glacier_galleries},
    {"id": "frozen_cistern", "size": (21, 13, 21), "weight": 1, "pool": _VAULTS_POOL + "cistern", "build": frozen_cistern},
    {"id": "icebound_reliquary", "size": (13, 7, 15), "weight": 1, "pool": _VAULTS_POOL + "reliquary", "build": icebound_reliquary},
    {"id": "frozen_gauntlet", "size": (21, 10, 21), "weight": 1, "pool": _VAULTS_POOL + "gauntlet", "build": frozen_gauntlet},
    {"id": "thaw_puzzle", "size": (17, 8, 19), "weight": 1, "pool": _VAULTS_POOL + "puzzle", "build": thaw_puzzle},
    {"id": "rimewarden_hall", "size": (21, 12, 21), "weight": 60, "build": rimewarden_hall},
    {"id": "buried_engine", "size": (21, 12, 21), "weight": 30, "build": buried_engine},
    {"id": "frozen_archive", "size": (17, 11, 21), "weight": 30, "build": frozen_archive},
    {"id": "hoarfrost_barracks", "size": (17, 8, 21), "weight": 30, "build": hoarfrost_barracks},
    {"id": "deep_vault", "size": (21, 12, 35), "weight": 60, "build": deep_vault},
    {"id": "frost_alcove", "size": (7, 7, 5), "weight": 1, "pool": _VAULTS_POOL + "end", "build": frost_alcove},
    {"id": "snowdrift_passage", "size": (11, 7, 17), "weight": 6, "build": snowdrift_passage},
    {"id": "ice_bridge", "size": (11, 11, 21), "weight": 6, "build": ice_bridge},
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

from rooms import THEMES  # noqa: E402

# ---- the Evoker's Court (chat 2): digs and rites ------------------------------------------------------------------------
# Kept at the end of the file, added to the tables above, so that other updates' entries do not collide with these.

_RELICS = ["createevenmorerecipes:relic_" + n for n in ("medal", "seal", "standard", "charm")]
_COURT_KEY, _COURT_SHARD = "createevenmorerecipes:court_key", "createevenmorerecipes:court_shard"
_ALTAR, _RUNE = "createevenmorerecipes:rite_altar", "createevenmorerecipes:hex_rune"
# old war relics turn up in the war's own ruins and in the trial chamber rooms
for _name in ("camp", "trench", "foundry", "proving", "citadel", "battle",
              "trial_works", "trial_cistern", "trial_hall", "trial_archive", "trial_forge", "trial_treasury"):
    CHESTS[_name] = (CHESTS[_name][0], CHESTS[_name][1] + [(r, 1, 1, 1) for r in _RELICS]) + CHESTS[_name][2:]

CHESTS.update({
    "court_camp": (5, [("bread", 2, 4, 5), ("arrow", 6, 16, 5), ("emerald", 2, 5, 4), ("paper", 2, 6, 3), ("candle", 1, 3, 2),
                       ("experience_bottle", 1, 3, 2), (_COURT_SHARD, 1, 2, 4), (_COURT_KEY, 1, 1, 2)] + [(r, 1, 1, 2) for r in _RELICS]),
    "court_dig": (6, [("bone", 2, 6, 5), ("gunpowder", 2, 6, 4), ("cooked_beef", 2, 4, 4), ("emerald", 2, 6, 4),
                      ("experience_bottle", 2, 5, 3), ("golden_carrot", 2, 4, 3), ("spyglass", 1, 1, 1), (_COURT_SHARD, 1, 3, 4),
                      (_COURT_KEY, 1, 1, 2)] + [(r, 1, 1, 3) for r in _RELICS]),
    "trial_court": (5, [("bread", 2, 4, 4), ("arrow", 6, 14, 4), ("emerald", 2, 5, 4), ("book+enchant", 1, 1, 2), ("candle", 1, 3, 2),
                        (_COURT_SHARD, 1, 2, 4), (_COURT_KEY, 1, 1, 3)] + [(r, 1, 1, 2) for r in _RELICS]),
})
VAULTS.update({
    "court": (5, [("emerald", 6, 14, 6), ("experience_bottle", 4, 10, 5), ("golden_apple", 1, 2, 3), ("book+enchant", 1, 1, 6),
                  ("ender_pearl", 2, 4, 3), (_COURT_SHARD, 2, 4, 4)] + [(r, 1, 1, 2) for r in _RELICS], _COURT_KEY),
    "trial_court": (3, [("emerald", 6, 14, 6), ("experience_bottle", 4, 8, 4), ("golden_apple", 1, 2, 3), ("book+enchant", 1, 2, 5),
                        ("diamond", 1, 2, 2), (_COURT_SHARD, 2, 4, 4)] + [(r, 1, 1, 2) for r in _RELICS]),
})
REWARDS["court"] = {"normal": (_SUPPLIES + [(_COURT_SHARD, 1, 1, 3)], 0.4), "ominous": (_OMINOUS + [(_COURT_SHARD, 1, 2, 3)], 1.0)}
LOADOUTS.update({
    "court_camp": {"normal": [("pillager", 3), ("hex_acolyte", 2), ("relic_delver", 2), ("court_guard", 1)],
                   "ominous": [("hex_acolyte", 2), ("relic_delver", 2), ("court_guard", 2), ("lantern_keeper", 1)],
                   "total": 6, "at_once": 2, "reward": "court"},
    "court_dig": {"normal": [("dug_up_soldier", 3), ("relic_delver", 2), ("bone_binder", 1), ("vindicator", 1)],
                  "ominous": [("dug_up_soldier", 3), ("bone_binder", 2), ("relic_delver", 2), ("relic_beast", 1)],
                  "total": 7, "at_once": 3, "reward": "court"},
    "trial_court": {"normal": [("hex_acolyte", 2), ("dug_up_soldier", 3), ("court_guard", 1), ("vex", 1)],
                    "ominous": [("hex_acolyte", 2), ("bone_binder", 1), ("mirror_illusionist", 1), ("court_guard", 2)],
                    "total": 6, "at_once": 2, "reward": "trial"},
})
ARENAS["summoning_circle"] = {
    "block": "gauntlet_lever", "per_player": True, "key": _COURT_KEY,
    "waves": [
        [("dug_up_soldier", 4)],
        [("hex_acolyte", 2), ("court_guard", 1), ("dug_up_soldier", 2)],
        [("bone_binder", 1), ("relic_delver", 2), ("lantern_keeper", 1)],
        [("mirror_illusionist", 1), ("relic_beast", 1), ("court_guard", 2)],
    ],
    "reward": (6, [("emerald", 6, 14, 6), ("experience_bottle", 6, 12, 5), ("golden_apple", 1, 2, 3), ("book+enchant", 1, 2, 5),
                   ("diamond", 1, 2, 2), (_COURT_SHARD, 3, 6, 5)] + [(r, 1, 1, 2) for r in _RELICS], "createevenmorerecipes:magister_signet")}


def _bar_run(b, a, z, y1, y2, along):
    """A run of iron bars, joined along its axis."""
    state = "[east=true,west=true]" if along == "x" else "[north=true,south=true]"
    for y in range(y1, y2 + 1):
        b.put(a, y, z, "iron_bars" + state)


def court_dig_camp(b):
    W, H, D = b.size
    _ground(b, "coarse_dirt|gravel|coarse_dirt|dirt_path")
    # the broken war works the camp sits beside
    wreck = "createevenmorerecipes:rusted_plating|createevenmorerecipes:scorched_brick|cobblestone"
    b.walls((2, 1, 3), (11, 5, 12), wreck)
    b.decay((2, 1, 3), (11, 5, 12), 0.6)
    for x, z in ((3, 14), (13, 4), (12, 9), (4, 2)):
        b.put(x, 1, z, "createevenmorerecipes:rusted_plating|createevenmorerecipes:sandbags")
    # the dig trench, braced, with what has come up so far
    b.fill((13, 0, 14), (25, 0, 22), "coarse_dirt|packed_mud")
    for x in range(13, 26, 4):
        for z in (14, 22):
            b.column(x, z, 1, 3, "spruce_fence")
    b.fill((14, 1, 15), (16, 1, 16), "bone_block[axis=x]|packed_mud|gravel")
    b.fill((22, 1, 20), (24, 1, 21), "createevenmorerecipes:rusted_plating|gravel|bone_block[axis=z]")
    for x, z in ((18, 17), (20, 19), (15, 20)):
        b.put(x, 1, z, "skeleton_skull[rotation=6]")
    # tents, a fire and the rite
    b.tent(17, 3, 5, 6, cloth="purple_wool", y=-1)
    b.tent(23, 8, 5, 6, cloth="black_wool", y=-1)
    b.put(14, 1, 8, "soul_campfire[lit=true]")
    b.trigger(19, 1, 18, "rite_altar")
    for x, z in ((17, 16), (21, 16), (17, 20), (21, 20)):
        b.put(x, 1, z, "purple_candle[candles=3,lit=true]")
    b.chest(19, 1, 5, "south", "court_camp")
    b.chest(25, 1, 10, "west", "court_camp")
    b.barrel(4, 1, 5, "ammo_cache")
    b.vault(6, 1, 8, "south", "court")
    b.spawner(16, 1, 11, "court_camp")
    b.spawner(19, 1, 25, "court_camp")


def relic_excavation(b):
    W, H, D = b.size
    # a mud room with nothing under it that can fall: gravel only lies on top of the floor
    r = b.room(0, 0, 33, 33, h=12, theme=dict(THEMES["mud"], floor="packed_mud|packed_mud|coarse_dirt",
                                              surface="packed_mud|coarse_dirt|gravel"))
    y = r.feet
    # the buried battlefield: wrecks and bones still half in the floor
    for x, z in ((5, 6), (25, 7), (8, 24), (24, 25), (14, 5), (6, 15)):
        b.fill((x, y, z), (x + 2, y, z + 1), "createevenmorerecipes:rusted_plating|bone_block[axis=x]|gravel|air")
        b.put(x + 1, y + 1, z, "createevenmorerecipes:rusted_plating_wall[up=true]|air")
    for x, z in ((3, 11), (29, 13), (12, 28), (21, 4), (27, 29), (4, 28)):
        b.put(x, y, z, "skeleton_skull[rotation=3]|bone_block[axis=y]")
    # the diggers' scaffold along the far wall, up a ladder
    b.fill((2, y + 3, 28), (30, y + 3, 30), "spruce_planks")
    for x in range(2, 31, 7):
        b.column(x, 28, y, y + 2, "stripped_spruce_log[axis=y]")
    b.ladder(15, 27, y, y + 3, "north")
    for x in (8, 24):
        for z in (8, 20):
            b.column(x, z, y, y + 8, "stripped_spruce_log[axis=y]")
            b.put(x, y + 9, z, "soul_lantern[hanging=false]")
    r.lights()
    # the rite in the middle of it all
    b.trigger(16, y, 16, "rite_altar")
    for x, z in ((13, 16), (19, 16), (16, 13), (16, 19)):
        b.put(x, y, z, "purple_candle[candles=4,lit=true]")
    for x, z in ((2, 2), (30, 2)):
        b.trigger(x, y, z, "bone_pile")
    b.trigger(29, y, 22, "magisters_lectern")
    b.chest(2, y, 20, "east", "court_dig")
    b.chest(30, y, 17, "west", "court_dig")
    b.chest(3, y + 4, 29, "north", "court_dig")
    b.barrel(29, y + 4, 29, "ammo_cache")
    b.vault(16, y + 4, 30, "north", "court")
    b.spawner(9, y, 12, "court_dig")
    b.spawner(23, y, 12, "court_dig")
    b.spawner(16, y, 24, "court_dig")


def summoning_circle(b):
    r = b.room(0, 0, 25, 25, h=10, theme="trial")
    b.entrance(r)
    b.way_on(r)
    y = r.feet
    for x in (4, 20):
        for z in (4, 20):
            b.column(x, z, y, 8, "waxed_oxidized_copper|polished_blackstone_bricks")
    # the circle, chalked in the floor
    for x in range(1, 24):
        for z in range(1, 24):
            d = ((x - 12) ** 2 + (z - 12) ** 2) ** 0.5
            if 9.5 <= d < 10.5:
                b.put(x, r.y + 1, z, "crying_obsidian")
            elif 4.5 <= d < 5.5:
                b.put(x, r.y + 1, z, "polished_blackstone")
    for x, z in ((12, 3), (3, 12), (21, 12)):
        b.put(x, y, z, "purple_candle[candles=4,lit=true]")
    b.trigger(4, y, 12, "rite_altar")
    b.trigger(20, y, 12, "rite_altar")
    r.lights()
    b.drum(12, y, 12, "summoning_circle")


def hex_library(b):
    r = b.room(0, 0, 21, 17, h=8, theme="trial")
    b.entrance(r)
    b.way_on(r)
    y = r.feet
    for x in (2, 6):
        for z in (4, 8, 12):
            b.column(x, z, y, y + 2, "bookshelf|bookshelf|chiseled_bookshelf|cobweb")
    # four runes; the candles beside each one give the order
    for x, z, n in ((4, 3, 3), (4, 7, 1), (4, 11, 4), (4, 14, 2)):
        b.trigger(x, y, z, "hex_rune", order=n)
        b.put(x - 1, y, z, "purple_candle[candles=%d,lit=true]" % n)
    # the vault behind a screen of dark oak on the east side
    for yy in range(y, r.y + r.h - 1):
        for z in range(1, 16):
            b.put(14, yy, z, "dark_oak_fence[north=true,south=true]")
    r.lights()
    b.vault(19, y, 8, "west", "trial_court")
    b.chest(19, y, 3, "west", "trial_court")
    b.put(17, y, 13, "lectern[facing=west]")
    b.spawner(10, y, 8, "trial_court")


def vex_cages(b):
    r = b.room(0, 0, 11, 17, h=8, theme="trial")
    b.entrance(r)
    b.way_on(r)
    y = r.feet
    for x in (3, 7):
        for z in range(3, 14):
            _bar_run(b, x, z, y, y + 3, "z")
    for x, z in ((2, 5), (8, 8), (2, 11)):
        b.put(x, y, z, "soul_lantern[hanging=false]")
    b.put(1, y, 8, "cobweb")
    b.put(9, y, 4, "skeleton_skull[rotation=12]")
    b.trigger(5, y, 8, "vex_latch")
    r.lights()
    b.chest(9, y, 15, "north", "trial_court")


def ossuary_passage(b):
    r = b.room(0, 0, 11, 17, h=7, theme="trial")
    b.entrance(r)
    b.way_on(r)
    y = r.feet
    for z in range(2, 15, 3):
        for x in (1, 9):
            b.column(x, z, y, y + 2, "bone_block[axis=y]")
            b.put(x, y + 1, z + 1, "skeleton_skull[rotation=%d]" % (12 if x == 1 else 4))
            b.put(x, y, z + 1, "bone_block[axis=z]")
    for x, z in ((5, 4), (4, 9), (6, 13)):
        b.trigger(x, y, z, "bone_pile")
    r.lights()
    b.chest(1, y, 15, "north", "trial_court")


STRUCTURES += [
    {"id": "court_dig_camp", "name": "Court Dig Camp", "about": "Find the Court digging beside the old war works", "icon": "soul_campfire",
     "where": "surface", "depth": 1, "size": (29, 14, 29), "spacing": 44, "separation": 18, "salt": 519377204,
     "biomes": _SURFACE + ["#minecraft:is_badlands"], "build": court_dig_camp, "group": "court", "own_map": True, "tree": "court"},
    {"id": "relic_excavation", "name": "Relic Excavation", "about": "Find the dig into a buried battlefield", "icon": "bone",
     "where": "underground", "heights": (-24, 20), "size": (33, 13, 33), "spacing": 48, "separation": 20, "salt": 702114865,
     "biomes": ["#minecraft:is_overworld"], "build": relic_excavation, "group": "court", "own_map": True, "tree": "court"},
]
TRIAL_ROOMS += [
    {"id": "summoning_circle", "size": (25, 10, 25), "weight": 50, "build": summoning_circle},
    {"id": "hex_library", "size": (21, 8, 17), "weight": 30, "build": hex_library},
    {"id": "vex_cages", "size": (11, 8, 17), "weight": 5, "build": vex_cages},
    {"id": "ossuary_passage", "size": (11, 7, 17), "weight": 5, "build": ossuary_passage},
]


# ---- the Evoker's Court (chat 3): raid thank-you chests and the Arch-Evoker's Manor -----------------------------------------

_SIGNET = "createevenmorerecipes:magister_signet"
CHESTS.update({
    "court_thanks": (6, [("emerald", 8, 20, 6), ("experience_bottle", 6, 12, 4), ("golden_apple", 1, 3, 3), ("bread", 4, 10, 3),
                         ("book+enchant", 1, 1, 4), ("saddle", 1, 1, 1), ("name_tag", 1, 1, 2), (_COURT_SHARD, 2, 5, 4),
                         (_COURT_KEY, 1, 1, 2)]),
    "court_thanks_dread": (9, [("emerald", 16, 32, 6), ("experience_bottle", 10, 20, 4), ("golden_apple", 2, 4, 3),
                               ("diamond", 1, 4, 3), ("book+enchant", 1, 2, 5), ("enchanted_golden_apple", 1, 1, 1),
                               (_COURT_SHARD, 4, 8, 4), (_COURT_KEY, 1, 2, 3)]),
    "court_manor": (6, [("emerald", 4, 10, 5), ("arrow", 6, 16, 4), ("golden_carrot", 2, 5, 3), ("experience_bottle", 2, 6, 3),
                        ("book+enchant", 1, 1, 2), ("paper", 2, 6, 2), ("candle", 1, 3, 2), (_COURT_SHARD, 1, 3, 4),
                        (_COURT_KEY, 1, 1, 2)] + [(r, 1, 1, 2) for r in _RELICS]),
})
LOADOUTS["court_manor"] = {
    "normal": [("court_guard", 2), ("hex_acolyte", 2), ("bone_binder", 1), ("vindicator", 1), ("mirror_illusionist", 1)],
    "ominous": [("court_guard", 2), ("hex_acolyte", 2), ("lantern_keeper", 1), ("mirror_illusionist", 2), ("relic_beast", 1)],
    "total": 7, "at_once": 3, "reward": "court"}
ARENAS["arch_hall"] = {
    "block": "gauntlet_lever", "per_player": True, "key": _COURT_KEY,
    "waves": [
        [("court_guard", 2), ("hex_acolyte", 2)],
        [("bone_binder", 1), ("relic_delver", 2), ("lantern_keeper", 1)],
        [("mirror_illusionist", 2), ("relic_beast", 1), ("court_guard", 2)],
        [("arch_evoker", 1)],
    ],
    "reward": (8, [("emerald", 10, 24, 6), ("experience_bottle", 10, 20, 5), ("golden_apple", 1, 3, 3), ("book+enchant", 1, 2, 6),
                   ("diamond", 1, 4, 3), ("enchanted_golden_apple", 1, 1, 1), (_COURT_SHARD, 6, 12, 5)], _SIGNET)}

_COURT_THEME = {"floor": "polished_blackstone|dark_oak_planks", "wall": "dark_oak_planks|dark_oak_planks|stripped_dark_oak_log[axis=y]|cobbled_deepslate",
                "trim": "dark_oak_log[axis=y]", "roof": "dark_oak_planks|deepslate_tiles", "pillar": "dark_oak_log[axis=y]",
                "light": "soul_lantern[hanging=true]"}


def _cell(b, x0, front, back, y, latch):
    """A prison cell five wide: stone sides, bars across the front at z = front, the latch just outside."""
    out = 1 if front > back else -1
    for z in range(min(front, back), max(front, back) + 1):
        for x in (x0, x0 + 4):
            b.column(x, z, y, y + 4, "deepslate_bricks")
    for x in range(x0 + 1, x0 + 4):
        _bar_run(b, x, front, y, y + 2, "x")
        b.column(x, front, y + 3, y + 4, "deepslate_bricks")
    b.put(x0 + 1, y, back, "hay_block[axis=y]")
    b.put(x0 + 3, y, back, "skeleton_skull[rotation=4]|air")
    b.trigger(x0 + 2, y, front + out, latch)


def arch_manor(b):
    _ground(b, "podzol|coarse_dirt|grass_block")
    entry = b.room(16, 0, 15, 9, theme=_COURT_THEME)
    middle = b.room(16, 8, 15, 15, theme=_COURT_THEME)
    prison = b.room(0, 8, 17, 15, theme=_COURT_THEME)
    library = b.room(30, 8, 17, 15, theme=_COURT_THEME)
    hall = b.room(11, 22, 25, 24, h=12, theme=_COURT_THEME)
    for room, sides in ((entry, "ns"), (middle, "nswe"), (prison, "e"), (library, "w"), (hall, "n")):
        for side in sides:
            room.door(side)
    for x in (0, 40):
        b.tower(x, 0, 7, 9, theme=_COURT_THEME)
    y = entry.feet
    for room in (entry, middle, prison, library, hall):
        room.lights()
    # tall purple windows along the outer walls
    for x, z, axis in ([(19, 0, "x"), (27, 0, "x"), (4, 8, "x"), (12, 8, "x"), (34, 8, "x"), (42, 8, "x")]
                       + [(0, zz, "z") for zz in (12, 19)] + [(46, zz, "z") for zz in (12, 19)]
                       + [(xx, 45, "x") for xx in (15, 19, 27, 31)] + [(xx, zz, "z") for xx in (11, 35) for zz in (27, 34, 40)]):
        state = "[east=true,west=true]" if axis == "x" else "[north=true,south=true]"
        for yy in (y + 1, y + 2):
            b.put(x, yy, z, "purple_stained_glass_pane" + state)
    for x in (18, 28):
        b.put(x, y, 2, "purple_candle[candles=3,lit=true]")
    entry.chest("court_manor", "sw")
    # the middle hall: two altars' worth of the Court, a long carpet to the summoning hall
    for z in range(10, 22):
        b.put(middle.cx, y, z, "red_carpet")
    for x in (19, 27):
        for z in (11, 19):
            b.column(x, z, y, y + 4, "dark_oak_log[axis=y]")
    b.trigger(19, y, 15, "rite_altar")
    b.spawner(26, y, 17, "court_manor")
    # the prison wing: two cells on each side of the aisle, villagers on one side, allays on the other
    for x0 in (2, 9):
        _cell(b, x0, 12, 9, y, "captive_latch")
        _cell(b, x0, 18, 21, y, "allay_latch")
    b.spawner(8, y, 15, "court_manor")
    # the library: shelves, the Magister's own lectern and the war chest with a key for the hall
    for x in (33, 37, 41):
        for z in (10, 11, 12, 18, 19, 20):
            b.column(x, z, y, y + 2, "bookshelf|bookshelf|chiseled_bookshelf")
    b.trigger(43, y, 15, "magisters_lectern")
    b.vault(45, y, 12, "west", "court")
    library.chest("court_manor", "se").barrel("ammo_cache", "ne")
    b.spawner(35, y, 15, "court_manor")
    # the summoning hall
    cx, cz = hall.cx, hall.cz
    for x in range(12, 35):
        for z in range(23, 45):
            d = ((x - cx) ** 2 + (z - cz) ** 2) ** 0.5
            if 8.5 <= d < 9.5:
                b.put(x, 1, z, "crying_obsidian")
            elif 4.5 <= d < 5.5:
                b.put(x, 1, z, "polished_blackstone")
    for x in (13, 33):
        for z in (25, 42):
            b.column(x, z, y, y + 8, "dark_oak_log[axis=y]")
            b.put(x + (1 if x < cx else -1), y, z, "purple_candle[candles=4,lit=true]")
    b.trigger(13, y, cz, "rite_altar")
    b.trigger(33, y, cz, "rite_altar")
    b.drum(cx, y, cz, "arch_hall")


STRUCTURES += [
    {"id": "arch_manor", "name": "Arch-Evoker's Manor", "about": "Find where the Court's master lives", "icon": "dark_oak_door",
     "where": "surface", "depth": 1, "size": (47, 16, 46), "spacing": 60, "separation": 24, "salt": 860213377,
     "biomes": ["minecraft:dark_forest", "#minecraft:is_forest", "#minecraft:is_taiga", "minecraft:swamp"],
     "build": arch_manor, "group": "court", "own_map": True, "tree": "court"},
]


# ---- Village Siege (chat 2): the warband's war camps -------------------------------------------------------------------------

_DRESSING, _RALLYING, _CHARGE = _DRESS, _RALLY, _FRAG
_CAMP_MAP = "table:createevenmorerecipes:ruins/camp_map"
_PALISADE = "spruce_log[axis=y]|stripped_spruce_log[axis=y]"
_POST = "stripped_spruce_log[axis=y]"
CHESTS.update({
    "warcamp": (5, [("bread", 2, 5, 8), ("arrow", 6, 16, 8), ("cooked_porkchop", 2, 4, 4), ("emerald", 1, 4, 4), ("leather", 2, 5, 3),
                    ("torch", 4, 8, 3), (_DRESSING, 1, 2, 3), (_CAMP_MAP, 1, 1, 2)]),
    "warcamp_stores": (6, [("bread", 3, 8, 6), ("cooked_beef", 2, 6, 5), ("arrow", 8, 24, 6), ("emerald", 2, 6, 4),
                           ("golden_carrot", 2, 4, 3), ("saddle", 1, 1, 1), ("name_tag", 1, 1, 1), (_CHARGE, 1, 3, 3),
                           (_RALLYING, 1, 1, 2)]),
    # found in vanilla pillager outposts
    "warcamp_outpost": (2, [("emerald", 2, 6, 5), ("arrow", 4, 12, 5), (_DRESSING, 1, 2, 3), (_RALLYING, 1, 1, 2), (_CHARGE, 1, 2, 2)]),
})
VAULTS.update({
    "warcamp_depot": (5, [("emerald", 6, 14, 6), ("experience_bottle", 4, 8, 4), ("golden_apple", 1, 2, 3), ("book+enchant", 1, 1, 4),
                          (_RALLYING, 1, 2, 3)], "createevenmorerecipes:warband_war_banner"),
    "warcamp_yard": (5, [("emerald", 6, 14, 6), ("experience_bottle", 4, 8, 4), ("golden_apple", 1, 2, 3), ("book+enchant", 1, 1, 4),
                         ("diamond", 1, 2, 1), (_CHARGE, 2, 4, 3)]),
})
LOADOUTS.update({
    "warcamp_pickets": {"normal": [("pillager", 3), ("warband_skirmisher", 2), ("warband_hound", 2)],
                        "ominous": [("warband_skirmisher", 3), ("warband_shield_bearer", 2), ("warband_houndmaster", 1)],
                        "total": 6, "at_once": 2},
    "warcamp_guard": {"normal": [("vindicator", 2), ("warband_shield_bearer", 2), ("war_drummer", 1), ("pillager", 2)],
                      "ominous": [("warband_brute", 2), ("warband_shield_bearer", 2), ("war_drummer", 1), ("warband_skirmisher", 2)],
                      "total": 6, "at_once": 3},
    "warcamp_workers": {"normal": [("warband_brute", 1), ("vindicator", 2), ("pillager", 3), ("warband_skirmisher", 1)],
                        "ominous": [("warband_brute", 3), ("war_drummer", 1), ("warband_shield_bearer", 2)],
                        "total": 7, "at_once": 3},
})


def _camp_ground(b):
    """A round patch of trampled ground, two layers so the feet stand at y 2 (as in the rooms), clear air above."""
    W, H, D = b.size
    for x in range(W):
        for z in range(D):
            if ((x - W // 2) / (W / 2)) ** 2 + ((z - D // 2) / (D / 2)) ** 2 <= 1.02:
                b.column(x, z, 0, 1, "coarse_dirt|coarse_dirt|gravel|dirt_path")
                b.column(x, z, 2, H - 1, "air")


def _palisade(b, x1, z1, x2, z2, gate=5):
    """A sharpened log wall with a gap in the south side."""
    for x in range(x1, x2 + 1):
        for z in range(z1, z2 + 1):
            if (x in (x1, x2) or z in (z1, z2)) and not (z == z2 and abs(x - (x1 + x2) // 2) <= gate // 2):
                b.column(x, z, 2, 4 + int(b.chance(x, 3, z) * 2), _PALISADE)
    for x in ((x1 + x2) // 2 - gate // 2 - 1, (x1 + x2) // 2 + gate // 2 + 1):
        b.column(x, z2, 2, 6, _POST)
        b.put(x, 7, z2, "soul_lantern[hanging=false]")


def _cage(b, x, z):
    """A prisoner cage 5 by 4, bars in front (south), its latch just outside."""
    for dx in range(5):
        for dz in range(4):
            edge = dx in (0, 4) or dz in (0, 3)
            if dx in (0, 4) and dz in (0, 3):
                b.column(x + dx, z + dz, 2, 4, _POST)
            elif edge:
                state = "[east=true,west=true]" if dz in (0, 3) else "[north=true,south=true]"
                b.column(x + dx, z + dz, 2, 4, "iron_bars" + state)
            b.put(x + dx, 5, z + dz, "spruce_slab[type=bottom]")
    b.put(x + 1, 2, z + 1, "hay_block[axis=y]")
    b.trigger(x + 2, 2, z + 4, "prisoner_latch")


def _command_tent(b, x, z, cloth="red_wool|red_wool|brown_wool"):
    """A wide tent with the War Table inside and the captain's standard in front."""
    b.tent(x, z, 7, 7, cloth=cloth)
    b.put(x + 3, 2, z + 2, "createevenmorerecipes:war_table")
    b.chest(x + 1, 2, z + 4, "east", "warcamp")
    b.trigger(x + 3, 2, z + 8, "captain_standard")


def _fire(b, x, z):
    b.put(x, 2, z, "campfire[lit=true]")
    for dx, dz in ((-2, 0), (2, 0), (0, 2)):
        b.put(x + dx, 2, z + dz, "spruce_log[axis=%s]" % ("z" if dx else "x"))


def forward_camp(b):
    W, _, D = b.size
    _camp_ground(b)
    _palisade(b, 4, 4, W - 5, D - 5)
    _command_tent(b, 12, 6)
    for x in (6, W - 11):
        b.tent(x, 16, 5, 6, cloth="brown_wool|brown_wool|white_wool")
        b.barrel(x + 2, 2, 17, "warcamp")
    _fire(b, W // 2, 19)
    _cage(b, 6, 7)
    b.put(W - 8, 2, 8, "createevenmorerecipes:war_crate")
    b.barrel(W - 7, 2, 8, "ammo_cache")
    b.spawner(W // 2 - 2, 2, 23, "warcamp_pickets")
    b.spawner(W - 8, 2, 12, "warcamp_pickets")


def supply_depot(b):
    W, _, D = b.size
    _camp_ground(b)
    _palisade(b, 3, 3, W - 4, D - 4)
    store = b.room(11, 5, 13, 11, h=8, theme="mud")
    store.door("s")
    store.lights().furnish("storage")
    b.vault(store.x1 + 1, 2, store.cz, "east", "warcamp_depot")
    b.chest(store.x2 - 1, 2, store.cz, "west", "warcamp_stores")
    b.barrel(store.x2 - 1, 2, store.cz + 2, "warcamp_stores")
    b.spawner(store.cx, 2, store.cz + 1, "warcamp_guard")
    _command_tent(b, 23, 17)
    _cage(b, 5, 7)
    for x, z in ((6, 17), (7, 17), (6, 18), (9, 21), (10, 21), (26, 7), (27, 7), (27, 8)):
        b.column(x, z, 2, 2 + int(b.chance(x, 4, z) * 2), "createevenmorerecipes:war_crate|hay_block[axis=y]|barrel[facing=up,open=false]")
    _fire(b, 12, 21)
    b.barrel(8, 2, 17, "ammo_cache")
    b.spawner(16, 2, 21, "warcamp_guard")
    b.spawner(7, 2, 23, "warcamp_pickets")


def _wheel(b, x, z):
    b.column(x, z, 2, 3, "stripped_dark_oak_log[axis=z]")


def siege_yard(b):
    W, _, D = b.size
    _camp_ground(b)
    _palisade(b, 3, 3, W - 4, D - 4, gate=9)
    # a half-built ram under its roof
    for x in (8, 11, 14):
        for z in (19, 23):
            _wheel(b, x, z)
    for x in range(7, 17):
        b.put(x, 3, 21, "stripped_oak_log[axis=x]")
    b.put(17, 3, 21, "iron_block")
    for x in range(8, 15):
        for z in range(20, 23):
            if b.chance(x, 5, z) < 0.75:
                b.put(x, 5, z, "spruce_slab[type=bottom]")
    for x in (8, 14):
        b.column(x, 20, 2, 4, "spruce_fence")
        b.column(x, 22, 2, 4, "spruce_fence")
    # a catapult frame with its arm up
    for x in (26, 30):
        for z in (19, 23):
            _wheel(b, x, z)
    for z in (19, 23):
        for x in range(26, 31):
            b.put(x, 4, z, "oak_log[axis=x]")
    for z in range(19, 24):
        b.put(28, 5, z, "oak_log[axis=z]")
    for i in range(5):
        b.put(28 - i // 2, 5 + i, 21, "spruce_fence")
    b.put(26, 10, 21, "cauldron")
    # the smithy, the command tent, the cages and the stores
    b.tent(6, 7, 7, 6, cloth="gray_wool|gray_wool|brown_wool")
    b.put(8, 2, 9, "anvil[facing=east]")
    b.put(9, 2, 8, "smithing_table")
    b.put(10, 2, 9, "cauldron")
    b.chest(8, 2, 7, "south", "warcamp_stores")
    _command_tent(b, 17, 5)
    _cage(b, 27, 7)
    _cage(b, 31, 13)
    b.vault(W - 7, 2, 24, "west", "warcamp_yard")
    b.barrel(W - 7, 2, 23, "ammo_cache")
    for x, z in ((5, 16), (6, 16), (5, 17), (33, 25), (32, 26)):
        b.put(x, 2, z, "createevenmorerecipes:war_crate|spruce_log[axis=x]|createevenmorerecipes:sandbags")
    _fire(b, 20, 17)
    b.spawner(11, 2, 17, "warcamp_workers")
    b.spawner(28, 2, 27, "warcamp_workers")
    b.spawner(20, 2, 25, "warcamp_guard")


_CAMP = {"where": "surface", "depth": 1, "biomes": _SURFACE, "group": "warcamp", "own_map": True, "tree": "village_siege"}
STRUCTURES += [
    dict(_CAMP, id="forward_camp", name="Forward Camp", about="Find a warband's forward camp", icon="campfire",
         size=(29, 10, 29), spacing=32, separation=12, salt=190233761, build=forward_camp),
    dict(_CAMP, id="supply_depot", name="Supply Depot", about="Find where the warband keeps its stores", icon="barrel",
         size=(35, 11, 31), spacing=48, separation=18, salt=384461029, build=supply_depot),
    dict(_CAMP, id="siege_yard", name="Siege Yard", about="Find where the warband builds its engines", icon="smithing_table",
         size=(41, 13, 33), spacing=56, separation=22, salt=927150683, build=siege_yard),
]
# Village Siege chat 4: the Warlord's Stronghold
CHESTS["warcamp_hall"] = (6, [("bread", 3, 8, 6), ("cooked_beef", 3, 8, 5), ("arrow", 12, 32, 6), ("emerald", 4, 10, 4),
                              ("golden_apple", 1, 2, 2), (_DRESSING, 2, 4, 3), (_RALLYING, 1, 2, 2), (_CHARGE, 2, 4, 2)])
VAULTS["warcamp_stronghold"] = (6, [("emerald", 10, 20, 6), ("experience_bottle", 8, 14, 5), ("golden_apple", 2, 3, 3),
                                    ("book+enchant", 1, 1, 4), ("diamond", 2, 3, 2),
                                    ("tacz:attachment@createevenmorerecipes:warlord_compensator", 1, 1, 2)],
                                "createevenmorerecipes:village_ward_banner")


def warband_stronghold(b):
    W, _, D = b.size
    _camp_ground(b)
    _palisade(b, 3, 3, W - 4, D - 4, gate=7)
    # corner watch platforms
    for x in (5, W - 8):
        for z in (5, D - 8):
            for dx, dz in ((0, 0), (2, 0), (0, 2), (2, 2)):
                b.column(x + dx, z + dz, 2, 6, _POST)
            b.fill((x, 7, z), (x + 2, 7, z + 2), "spruce_planks")
            b.put(x + 1, 8, z + 1, "soul_lantern[hanging=false]")
    # the Warlord's hall, open to the south, across the back
    mid = W // 2
    for x in (mid - 7, mid + 7):
        for z in (6, 10, 14):
            b.column(x, z, 2, 8, "stripped_dark_oak_log[axis=y]")
    b.fill((mid - 7, 9, 6), (mid + 7, 9, 10), "dark_oak_slab[type=bottom]|dark_oak_slab[type=bottom]|red_wool")
    b.fill((mid - 3, 2, 6), (mid + 3, 2, 8), "polished_blackstone")
    b.chest(mid - 2, 3, 7, "south", "warcamp_hall")
    b.chest(mid + 2, 3, 7, "south", "warcamp_hall")
    b.vault(mid, 3, 6, "south", "warcamp_stronghold")
    for x in (mid - 5, mid + 5):
        b.column(x, 7, 2, 5, "red_wool")
    # the arena in front of the hall stays clear; the gong stands at its head
    b.trigger(mid, 2, 17, "warlord_gong")
    # low cover in the arena, against the catapult-like rain of the last phase
    for x, z in ((14, 21), (15, 21), (14, 22), (31, 21), (32, 21), (32, 22), (18, 29), (19, 29), (27, 29), (28, 29), (22, 34), (24, 34)):
        b.column(x, z, 2, 2 + int(b.chance(x, 6, z) * 2), "createevenmorerecipes:war_crate|createevenmorerecipes:sandbags|hay_block[axis=y]")
    for x in (7, W - 13):
        b.tent(x, 15, 6, 7, cloth="gray_wool|brown_wool|red_wool")
        b.barrel(x + 2, 2, 17, "warcamp_stores")
    _cage(b, 6, 29)
    _cage(b, W - 11, 29)
    _fire(b, 12, 36)
    _fire(b, W - 13, 36)
    b.spawner(9, 2, 26, "warcamp_guard")
    b.spawner(W - 10, 2, 26, "warcamp_guard")
    b.spawner(mid - 8, 2, 37, "warcamp_workers")
    b.spawner(mid + 8, 2, 37, "warcamp_pickets")


STRUCTURES.append(dict(_CAMP, id="warband_stronghold", name="Warlord's Stronghold", about="Find the Warlord's stronghold",
                       icon="netherite_axe", size=(47, 13, 47), spacing=72, separation=28, salt=518273649, build=warband_stronghold))


# ---- the Drowned Vaults (Trial Chambers III chat 1): the Sluice Gate (a hallway room) and the flooded wing behind it ----
# Water never reaches a door: flooded rooms have their doors on a deck above it (gen_structures.py checks that it cannot run).

_DROWNED_POOL = "createevenmorerecipes:drowned_vaults/"
_DRY = "light[level=0]"  # a cell a Tide Flood Lever fills
_TIDE = "createevenmorerecipes:tide_key_shard"
_PEARL, _DEPTH, _BREATH, _FLASK = ("createevenmorerecipes:" + n for n in ("brine_pearl", "depth_bomb", "breath_tonic", "air_flask"))
_VENT = "createevenmorerecipes:capped_vent"
_SLUICE = "createevenmorerecipes:sluice_seal[on=false,order=1,waterlogged=false]"

LOADOUTS.update({
    "trial_sluice_gate": {"normal": [("drowned", 3), ("skeleton", 2), ("bogged", 2)],
                          "ominous": [("drowned", 3), ("bogged", 3), ("brine_husk", 2), ("mire_stalker", 1)], "total": 4, "at_once": 2, "reward": "trial"},
    "trial_flooded": {"normal": [("drowned", 1)], "ominous": [("drowned", 1)], "total": 4, "at_once": 2, "reward": "trial"},
    "trial_tide": {"normal": [("drowned", 3), ("bogged", 2), ("kelp_weaver", 1)], "ominous": [("drowned", 3), ("bogged", 3), ("sluice_sentry", 2)],
                   "total": 5, "at_once": 2, "reward": "trial"},
    "trial_valves": {"normal": [("kelp_weaver", 2), ("brine_husk", 2), ("sluice_sentry", 1)],
                     "ominous": [("kelp_weaver", 2), ("brine_husk", 2), ("sluice_sentry", 2), ("riptide_breeze", 1)],
                     "total": 4, "at_once": 2, "reward": "trial"},
})
ARENAS.update({
    "drowned_gauntlet": {
        "block": "gauntlet_lever", "per_player": True, "tide": 3,
        "waves": [[("brine_husk", 4)], [("kelp_weaver", 3), ("drowned", 2)], [("sluice_sentry", 2), ("brine_husk", 3)],
                  [("riptide_breeze", 2), ("sluice_sentry", 2), ("drowned", 3)]],
        "reward": (5, [("emerald", 3, 8, 6), ("experience_bottle", 3, 8, 5), ("golden_apple", 1, 1, 3), ("prismarine_shard", 3, 8, 2),
                       ("book+enchant", 1, 1, 4), (_TIDE, 1, 2, 6)], "createevenmorerecipes:sluice_champion_trophy"),
    },
    "harbourmaster": {
        "block": "gauntlet_lever", "per_player": True, "key": "createevenmorerecipes:tide_key",
        "waves": [[("drowned_harbourmaster", 1)]],
        "reward": (6, [("emerald", 8, 16, 6), ("experience_bottle", 8, 16, 5), ("golden_apple", 1, 3, 4), ("book+enchant", 1, 2, 6),
                       ("diamond", 1, 3, 3), ("enchanted_golden_apple", 1, 1, 1), ("heart_of_the_sea", 1, 1, 1), (_TONIC, 2, 3, 3)],
                   "createevenmorerecipes:harbourmaster_trophy"),
    },
})
CHESTS.update({
    "trial_drowned": (4, [("cooked_cod", 2, 5, 6), ("arrow", 6, 14, 4), ("emerald", 2, 5, 4), ("prismarine_shard", 2, 6, 3),
                          ("nautilus_shell", 1, 1, 1), ("experience_bottle", 1, 3, 2), (_TONIC, 1, 2, 2), (_TIDE, 1, 2, 3),
                          (_PEARL, 1, 2, 3), (_DEPTH, 1, 3, 2), (_BREATH, 1, 2, 2), (_FLASK, 1, 1, 1),
                          ("createevenmorerecipes:kelp_wrap", 2, 4, 3)]),
    # barrels hold the stores: food, glass and the odd pearl
    "trial_drowned_barrel": (4, [("cooked_salmon", 2, 5, 5), ("createevenmorerecipes:diver_pasty", 1, 3, 4), ("createevenmorerecipes:sea_salt_taffy", 2, 4, 3),
                                 ("dried_kelp", 3, 8, 4), ("glass_bottle", 1, 4, 2), (_DEPTH, 1, 2, 2), (_PEARL, 1, 1, 1)]),
})
VAULTS.update({
    "trial_drowned": (3, [("emerald", 4, 12, 6), ("experience_bottle", 3, 6, 4), ("golden_apple", 1, 2, 3), ("book+enchant", 1, 1, 4),
                          ("nautilus_shell", 1, 2, 2), ("prismarine_crystals", 3, 8, 3), (_TIDE, 1, 2, 4), (_PEARL, 1, 3, 5), (_BREATH, 1, 3, 3)]),
    "trial_drowned_ominous": (4, [("emerald", 8, 18, 5), ("experience_bottle", 6, 12, 4), ("diamond", 1, 3, 3),
                                  ("enchanted_golden_apple", 1, 1, 1), ("book+enchant", 1, 2, 5), ("heart_of_the_sea", 1, 1, 1),
                                  ("trident", 1, 1, 1), (_PEARL, 3, 5, 6), (_FLASK, 1, 1, 2)], "table:createevenmorerecipes:ruins/chest/drowned_bonus"),
})


def sluice_gate(b):
    r = b.room(0, 0, 21, 21, h=9, theme="drowned")
    b.entrance(r)
    b.way_on(r, "s", _DROWNED_POOL + "galleries")
    b.way_on(r, "e", _DROWNED_POOL + "tide")
    b.way_on(r, "w", _DROWNED_POOL + "strongroom")
    y = r.feet
    # the gate: a raised sluice of copper across the hall
    for x in (6, 14):
        b.column(x, 7, y, y + 4, "waxed_oxidized_copper")
    b.fill((6, y + 5, 7), (14, y + 5, 7), "waxed_oxidized_cut_copper")
    b.fill((7, y + 4, 7), (13, y + 4, 7), "waxed_copper_grate")
    for x1, z1 in ((3, 10), (15, 10), (6, 15), (12, 3)):  # standing water in the sunken floor
        b.fill((x1, r.y + 1, z1), (x1 + 2, r.y + 1, z1 + 2), "water")
    r.lights()
    r.spawner("trial_sluice_gate", -5, 4).spawner("trial_sluice_gate", 5, 4)
    r.chest("trial_drowned", "nw")
    b.vault(19, y, 2, "west", "trial_drowned")


def flooded_galleries(b):
    """Three dry compartments on a deck; the only way from one to the next is under it."""
    r = b.room(0, 0, 21, 21, h=13, theme="drowned", deck=4)
    y, deck = r.y, r.y + 5
    b.fill((1, y + 2, 1), (19, deck, 19), "prismarine_bricks|prismarine_bricks|dark_prismarine")
    b.entrance(r)
    b.way_on(r, "s", _DROWNED_POOL + "gauntlet")
    for z in (7, 14):
        b.fill((1, deck + 1, z), (19, r.y + r.h - 2, z), "prismarine_bricks|dark_prismarine")
    # the tunnels, and the holes down into them
    for a, c in (((3, 3), (17, 4)), ((15, 5), (17, 11)), ((3, 10), (5, 17)), ((6, 16), (17, 17))):
        b.fill((a[0], y + 2, a[1]), (c[0], y + 4, c[1]), "water")
    for x, z in ((3, 3), (15, 10), (3, 10), (15, 16)):
        b.fill((x, deck, z), (x + 2, deck, z + 1), "water")
    for x, z in ((10, 3), (16, 7), (4, 14), (10, 17)):  # lamps under the water
        b.put(x, y + 1, z, "sea_lantern")
    for x, z in ((8, 4), (16, 6), (8, 16)):  # bubble vents, dead until a lever wakes them
        b.put(x, y + 1, z, _VENT)
    b.trigger(12, y + 2, 3, "snapping_clam", wet=True)
    b.trigger(4, y + 2, 13, "snapping_clam", wet=True)
    b.trigger(16, y + 3, 8, "depth_charge", wet=True)
    b.trap(12, y + 3, 15, "ruin_current_jet", "south")
    b.put(12, y + 2, 15, "prismarine_bricks")
    b.trigger(9, r.feet, 5, "vent_lever")
    b.trigger(9, r.feet, 9, "vent_lever")
    r.lights()
    b.spawner(10, r.feet, 11, "trial_flooded")
    b.vault(10, r.feet, 19, "north", "trial_drowned")
    b.chest(1, r.feet, 19, "north", "trial_drowned")


def tide_chamber(b):
    """A dry basin too wide to jump: flood it to cross, then dive for the latch that opens the grate on the far side."""
    r = b.room(0, 0, 21, 21, h=13, theme="drowned", deck=4)
    y, deck = r.y, r.y + 5
    b.fill((1, y + 2, 1), (19, deck, 4), "prismarine_bricks")
    b.fill((1, y + 2, 16), (19, deck, 19), "prismarine_bricks")
    b.fill((1, y + 2, 5), (19, deck, 15), _DRY)
    b.entrance(r)
    b.way_on(r, "s", _DROWNED_POOL + "puzzle")
    for yy in range(y + 2, deck + 1):  # out of the dry basin, on the near side only
        b.put(2, yy, 5, "ladder[facing=south]")
    b.fill((1, r.feet, 17), (19, r.y + r.h - 2, 17), "iron_bars[east=true,west=true]")
    for x, z in ((5, 10), (15, 10)):
        b.column(x, z, y + 2, y + 3, "waxed_weathered_copper")
    for x, z in ((10, 8), (6, 13), (14, 13)):
        b.put(x, y + 1, z, "sea_lantern")
    b.trigger(8, r.feet, 3, "tide_flood_lever")
    b.trigger(12, r.feet, 16, "tide_drain_lever")
    b.trigger(10, y + 2, 15, "sluice_latch")
    b.trigger(8, y + 2, 9, "snapping_clam")
    b.trigger(13, y + 2, 11, "snapping_clam")
    r.lights()
    b.spawner(10, y + 2, 10, "trial_tide")
    b.chest(17, y + 2, 14, "west", "trial_drowned")
    b.vault(1, r.feet, 2, "east", "trial_drowned")


def sunken_strongroom(b):
    """Vaults behind sluice seals at the bottom of a flooded pit."""
    r = b.room(0, 0, 17, 19, h=13, theme="drowned", deck=4)
    y, deck = r.y, r.y + 5
    b.fill((1, y + 2, 1), (15, deck, 4), "prismarine_bricks")
    b.fill((1, y + 2, 5), (15, deck, 12), "water")
    # the strongroom: walled and roofed, its own water behind the seals
    b.fill((1, y + 2, 13), (15, deck, 17), "dark_prismarine")
    b.fill((3, y + 2, 14), (13, y + 4, 17), "water")
    b.fill((1, deck + 1, 13), (15, r.y + r.h - 2, 13), "dark_prismarine|prismarine_bricks")
    b.fill((6, y + 2, 13), (10, y + 4, 13), _SLUICE)
    b.entrance(r)
    for yy in range(y + 2, deck + 1):
        b.put(2, yy, 5, "ladder[facing=south,waterlogged=%s]" % ("true" if yy <= deck else "false"))
    for x, z in ((4, 8), (12, 8), (8, 11)):
        b.put(x, y + 1, z, "sea_lantern")
    b.put(8, y + 1, 8, _VENT)
    b.trigger(8, r.feet, 3, "strongroom_lever")
    b.trigger(5, r.feet, 3, "vent_lever")
    b.trigger(5, y + 2, 10, "snapping_clam", wet=True)
    b.trigger(11, y + 2, 7, "snapping_clam", wet=True)
    b.trigger(8, y + 3, 10, "depth_charge", wet=True)
    b.trap(1, y + 3, 9, "ruin_current_jet", "east")
    r.lights()
    b.spawner(12, y + 2, 11, "trial_flooded")
    b.vault(5, y + 2, 16, "north", "trial_drowned")
    b.vault(11, y + 2, 16, "north", "trial_drowned_ominous")
    b.put(8, y + 2, 16, "chest[facing=north,waterlogged=true]", nbt={"id": "minecraft:chest",
                                                                      "LootTable": "createevenmorerecipes:ruins/chest/trial_drowned"})
    b.chest(14, r.feet, 2, "west", "trial_drowned")


def drowned_alcove(b):
    """The end of a branch with no room for more."""
    r = b.room(0, 0, 7, 5, theme="drowned")
    b.entrance(r)
    b.fill((1, r.y + 1, 2), (2, r.y + 1, 2), "water")
    b.barrel(5, r.feet, 3, "trial_drowned_barrel")
    b.put(3, r.y + r.h - 1, 2, "sea_lantern")


def leaking_passage(b):
    r = b.room(0, 0, 11, 17, theme="drowned")
    b.entrance(r)
    b.way_on(r)
    y = r.feet
    for x1, z1, x2, z2 in ((2, 2, 4, 4), (6, 7, 8, 9), (2, 11, 4, 13)):
        b.fill((x1, r.y + 1, z1), (x2, r.y + 1, z2), "water")
    for z, x, facing in ((5, 1, "east"), (10, 9, "west")):
        b.trap(x, y, z, "ruin_current_jet", facing)
    for x, z in ((3, 3), (7, 8), (3, 12)):  # drips out of the roof
        b.put(x, r.y + r.h - 2, z, "pointed_dripstone[vertical_direction=down,thickness=tip]")
    r.lights()
    b.chest(1, y, 15, "north", "trial_drowned")


def grate_bridge(b):
    r = b.room(0, 0, 11, 21, h=11, theme="drowned", deck=3)
    b.entrance(r)
    b.way_on(r)
    y, deck = r.y, r.y + 4
    for z1, z2 in ((1, 3), (17, 19)):
        b.fill((1, y + 2, z1), (9, deck, z2), "prismarine_bricks")
    b.fill((1, y + 2, 4), (9, y + 3, 16), "water")
    b.fill((4, deck, 4), (6, deck, 16), "waxed_copper_grate")
    for yy in range(y + 2, deck + 1):
        b.put(1, yy, 4, "ladder[facing=south,waterlogged=%s]" % ("true" if yy < deck else "false"))
    for x, z in ((2, 8), (8, 12), (5, 10)):
        b.put(x, y + 1, z, "sea_lantern")
    b.trigger(2, y + 2, 10, "snapping_clam", wet=True)
    b.trigger(8, y + 2, 7, "snapping_clam", wet=True)
    b.trigger(5, y + 2, 13, "depth_charge", wet=True)
    r.lights()
    b.chest(8, r.feet, 19, "north", "trial_drowned")
    b.barrel(7, r.feet, 19, "trial_drowned_barrel")
    b.spawner(5, r.feet, 18, "trial_sluice_gate")


def flooding_gauntlet(b):
    """A pit that fills wave by wave (the lever floods it); the doors stay on the deck above the water."""
    r = b.room(0, 0, 21, 21, h=13, theme="drowned", deck=4)
    y, deck = r.y, r.y + 5
    b.fill((1, y + 2, 1), (19, deck, 4), "prismarine_bricks")
    b.fill((1, y + 2, 16), (19, deck, 19), "prismarine_bricks")
    b.fill((1, y + 2, 5), (19, y + 4, 15), _DRY)
    b.entrance(r)
    b.way_on(r)
    for x, z in ((5, 8), (15, 8), (5, 12), (15, 12)):  # air pockets: piers that stand out of the water
        b.fill((x - 1, y + 2, z), (x, y + 4, z), "waxed_oxidized_copper|dark_prismarine")
    for x in (2, 18):
        for yy in range(y + 2, deck + 1):
            b.put(x, yy, 5, "ladder[facing=south]")
            b.put(x, yy, 15, "ladder[facing=north]")
    for x, z in ((10, 7), (10, 13), (4, 10), (16, 10)):
        b.put(x, y + 1, z, "sea_lantern")
    r.lights()
    b.drum(10, y + 2, 10, "drowned_gauntlet")
    b.chest(17, r.feet, 18, "north", "trial_drowned")
    b.barrel(16, r.feet, 18, "trial_drowned_barrel")


def valve_puzzle(b):
    """Four gauges, each with a gold mark at its own height: fill them from the lowest mark to the highest."""
    r = b.room(0, 0, 17, 19, h=8, theme="drowned")
    b.entrance(r)
    b.way_on(r)
    y = r.feet
    for x, z, order in ((1, 4, 3), (15, 4, 1), (1, 9, 2), (15, 9, 4)):
        inward = 1 if x < 8 else -1
        for dy in range(order):
            b.put(x, y + dy, z, _DRY)
            for dx, dz in ((inward, 0), (0, 1), (0, -1)):
                b.put(x + dx, y + dy, z + dz, "glass")
        b.put(x, y - 1, z, "dark_prismarine")
        b.put(x + inward, y + order - 1, z + 1, "gold_block")
        b.trigger(x + 2 * inward, y, z, "tide_valve", order=order)
    b.fill((1, y, 13), (15, r.y + r.h - 2, 13), _SLUICE)
    r.lights()
    b.spawner(8, y, 8, "trial_valves")
    b.vault(2, y, 16, "east", "trial_drowned")
    b.vault(14, y, 16, "west", "trial_drowned_ominous")
    b.chest(2, y, 17, "north", "trial_drowned")


def harbourmaster_hall(b):
    r = b.room(0, 0, 21, 21, h=12, theme="drowned")
    b.entrance(r)
    y = r.feet
    for x1, z1 in ((3, 5), (15, 5), (3, 14), (15, 14)):  # shallow pools in the sunken floor
        b.fill((x1, r.y + 1, z1), (x1 + 2, r.y + 1, z1 + 2), "water")
    for x in (3, 17):
        for z in (3, 11, 17):
            b.column(x, z, y, r.y + r.h - 2, "waxed_oxidized_copper|dark_prismarine")
    # the harbour desk and the great wheel against the far wall
    b.fill((7, y, 18), (13, y, 18), "dark_prismarine")
    b.fill((8, y + 1, 19), (12, y + 5, 19), "waxed_oxidized_cut_copper")
    b.fill((9, y + 2, 19), (11, y + 4, 19), "sea_lantern")
    r.lights()
    b.drum(10, y, 11, "harbourmaster")
    b.chest(1, y, 1, "south", "trial_drowned")


# Trial Chambers III chat 4: the deep works, the Abyssal Lock and the Clockwork Leviathan
_LOCK_KEY = "createevenmorerecipes:abyssal_key"
_PUMP_POOL = "createevenmorerecipes:pump_crank[on=false,order=1,waterlogged=false]"

LOADOUTS.update({
    "trial_pumps": {"normal": [("drowned", 3), ("brine_husk", 2)], "ominous": [("drowned", 3), ("brine_husk", 2), ("sluice_sentry", 2)],
                    "total": 5, "at_once": 2, "reward": "trial"},
    "trial_sunken_archive": {"normal": [("drowned", 2), ("kelp_weaver", 2), ("sluice_sentry", 1)],
                             "ominous": [("kelp_weaver", 2), ("sluice_sentry", 2), ("riptide_breeze", 1)], "total": 5, "at_once": 2, "reward": "trial"},
    "trial_divers": {"normal": [("brine_husk", 3), ("drowned", 2)], "ominous": [("brine_husk", 3), ("sluice_sentry", 2), ("mire_stalker", 1)],
                     "total": 6, "at_once": 2, "reward": "trial"},
})
ARENAS["clockwork_leviathan"] = {
    "block": "gauntlet_lever", "per_player": True, "key": _LOCK_KEY,
    "waves": [[("clockwork_leviathan", 1)]],
    "reward": (7, [("emerald", 10, 20, 6), ("experience_bottle", 10, 18, 5), ("golden_apple", 2, 4, 4), ("book+enchant", 1, 2, 7),
                   ("diamond", 2, 4, 3), ("enchanted_golden_apple", 1, 1, 1), ("heart_of_the_sea", 1, 2, 2), (_PEARL, 3, 6, 4),
                   (DROWNED_CHART, 1, 1, 1)], "createevenmorerecipes:leviathan_trophy"),
}
CHESTS.update({
    "trial_sunken_archive": (5, [("paper", 3, 8, 6), ("book", 1, 4, 5), ("book+enchant", 1, 1, 4), ("experience_bottle", 2, 4, 3),
                                 ("emerald", 2, 5, 4), (DROWNED_CHART, 1, 1, 5), (_TIDE, 1, 2, 4), (_PEARL, 1, 2, 3), ("nautilus_shell", 1, 1, 1)]),
    "trial_divers": (4, [("cooked_salmon", 2, 5, 5), ("arrow", 6, 16, 5), ("emerald", 2, 4, 3), ("name_tag", 1, 1, 1),
                         (_TIDE, 1, 2, 4), (_FLASK, 1, 1, 2), (_BREATH, 1, 3, 3), (_DEPTH, 1, 3, 3), (DROWNED_CHART, 1, 1, 1),
                         ("createevenmorerecipes:diver_pasty", 2, 4, 3)]),
    # an extra roll for every ominous drowned vault
    "drowned_bonus": (1, [(_PEARL, 3, 6, 6), (_TIDE, 2, 3, 4), ("diamond", 1, 3, 3), (_FLASK, 1, 1, 2),
                          (DROWNED_CHART, 1, 1, 2), ("golden_apple", 1, 2, 2), ("heart_of_the_sea", 1, 1, 1)]),
})


def pump_works(b):
    """A flooded machine hall: three pump cranks on piers; with all three running the water drains and the cage seals fall."""
    r = b.room(0, 0, 21, 21, h=13, theme="drowned", deck=4)
    y, deck = r.y, r.y + 5
    b.fill((1, y + 2, 1), (19, deck, 4), "prismarine_bricks")
    b.fill((1, y + 2, 16), (19, deck, 19), "prismarine_bricks")
    b.fill((1, y + 2, 5), (19, deck, 15), "water")
    # the cage under the far deck, behind sluice seals
    b.fill((6, y + 2, 17), (14, y + 4, 18), "water")
    b.fill((8, y + 2, 16), (12, y + 4, 16), _SLUICE)
    b.entrance(r)
    b.way_on(r)
    for x, z in ((4, 9), (16, 9), (10, 13)):
        b.fill((x - 1, y + 2, z - 1), (x + 1, deck, z + 1), "waxed_weathered_copper|dark_prismarine")
        b.trigger(x, r.feet, z, "pump_crank")
    for yy in range(y + 2, deck + 1):  # ladders out of the basin
        for x, z, facing in ((2, 5, "south"), (18, 15, "north")):
            b.put(x, yy, z, "ladder[facing=%s,waterlogged=true]" % facing)
    for x, z in ((10, 7), (6, 13), (14, 13)):
        b.put(x, y + 1, z, "sea_lantern")
    b.put(10, y + 1, 9, _VENT)
    b.trigger(9, r.feet, 3, "vent_lever")
    b.trigger(7, y + 2, 9, "snapping_clam", wet=True)
    b.trigger(13, y + 2, 9, "snapping_clam", wet=True)
    b.trigger(10, y + 3, 6, "depth_charge", wet=True)
    r.lights()
    b.spawner(10, y + 2, 10, "trial_pumps")
    b.vault(8, y + 2, 18, "north", "trial_drowned")
    b.vault(12, y + 2, 18, "north", "trial_drowned_ominous")
    b.chest(17, r.feet, 18, "north", "trial_drowned")
    b.barrel(2, r.feet, 2, "trial_drowned_barrel")


def sunken_archive(b):
    r = b.room(0, 0, 17, 21, h=11, theme="drowned")
    b.entrance(r)
    b.way_on(r)
    y = r.feet
    shelf = "bookshelf|bookshelf|chiseled_bookshelf|prismarine_bricks"
    for z in (5, 9, 13):
        for x1, x2 in ((3, 6), (10, 13)):
            b.fill((x1, y, z), (x2, y + 2, z), shelf)
            for x in range(x1, x2 + 1):
                if b.chance(x, y + 3, z) < 0.4:
                    b.put(x, y + 3, z, "cobweb")
    for x1, z1 in ((7, 3), (1, 15), (13, 16)):  # seepage in the sunken floor
        b.fill((x1, r.y + 1, z1), (x1 + 2, r.y + 1, z1 + 2), "water")
    # a gallery across the far end, up two ladders
    deck = y + 3
    b.fill((1, deck, 17), (15, deck, 19), "waxed_oxidized_cut_copper")
    for x in (1, 15):
        b.ladder(x, 16, y, deck, "north")
    b.trap(1, y, 7, "ruin_current_jet", "east")
    r.lights()
    b.spawner(8, y, 7, "trial_sunken_archive")
    b.spawner(8, y, 12, "trial_sunken_archive")
    b.chest(2, deck + 1, 19, "north", "trial_sunken_archive")
    b.chest(14, deck + 1, 19, "north", "trial_sunken_archive")
    b.vault(8, deck + 1, 19, "north", "trial_drowned")


def divers_barracks(b):
    r = b.room(0, 0, 17, 21, h=8, theme="drowned")
    b.entrance(r)
    b.way_on(r)
    y = r.feet
    # hammocks down both walls, a moon pool in the middle
    for z in (3, 7, 11, 15):
        for head, foot in ((1, 2), (15, 14)):
            b.put(head, y, z, "white_wool")
            b.put(foot, y, z, "cyan_wool|blue_wool")
            b.put(foot, y, z + 1, "spruce_slab[type=bottom]")
    b.fill((6, r.y + 1, 8), (10, r.y + 1, 12), "water")
    b.put(8, r.y + 1, 10, _VENT)
    b.trigger(8, y, 5, "vent_lever")
    for x, z in ((5, 16), (11, 16)):
        b.put(x, y, z, "barrel[facing=up,open=false]")
    b.trap(1, y, 18, "ruin_current_jet", "east")
    b.trigger(7, r.y + 1, 9, "snapping_clam", wet=True)
    r.lights()
    b.spawner(4, y, 9, "trial_divers")
    b.spawner(12, y, 13, "trial_divers")
    b.barrel(2, y, 19, "trial_drowned_barrel")
    b.chest(14, y, 19, "north", "trial_divers")
    b.vault(15, y, 18, "west", "trial_drowned")


def abyssal_lock(b):
    # the antechamber, then the lock hall behind it; the Leviathan wakes only to an Abyssal Key
    r = b.room(0, 0, 21, 13, h=9, theme="drowned")
    hall = b.room(0, 12, 21, 23, h=12, theme="drowned")
    b.entrance(r)
    y = r.feet
    b.fill((8, y, 12), (12, y + 3, 12), "air")
    for x in (7, 13):
        b.column(x, 11, y, y + 4, "waxed_oxidized_copper")
    b.fill((7, y + 5, 11), (13, y + 5, 11), "waxed_oxidized_cut_copper")
    for x1 in (3, 16):
        b.fill((x1, r.y + 1, 4), (x1 + 1, r.y + 1, 7), "water")
    b.trap(10, r.y + 1, 8, "ruin_current_jet", "north")
    b.put(10, r.y, 8, "prismarine_bricks")
    r.lights()
    b.vault(1, y, 9, "east", "trial_drowned")
    b.vault(19, y, 9, "west", "trial_drowned_ominous")
    b.chest(1, y, 2, "east", "trial_divers")
    b.barrel(19, y, 2, "trial_drowned_barrel")
    for x1, z1 in ((4, 17), (15, 17), (4, 27), (15, 27)):  # shallow pools to fight round
        b.fill((x1, hall.y + 1, z1), (x1 + 2, hall.y + 1, z1 + 2), "water")
    for x in (3, 17):
        for z in (15, 23, 31):
            b.column(x, z, y, hall.y + hall.h - 2, "waxed_oxidized_copper|dark_prismarine")
    for x in range(1, 20):
        for z in range(13, 34):
            if 7.5 <= ((x - 10) ** 2 + (z - 23) ** 2) ** 0.5 < 8.5:
                b.put(x, hall.y + 1, z, "createevenmorerecipes:riveted_prismarine")
    # the great lock gates against the far wall
    b.fill((6, y, 33), (14, y + 6, 33), "waxed_weathered_cut_copper|waxed_oxidized_copper")
    b.fill((10, y, 33), (10, y + 6, 33), "sea_lantern")
    hall.lights()
    b.drum(10, y, 23, "clockwork_leviathan")


POOL_FALLBACKS.update({_DROWNED_POOL + n: _DROWNED_POOL + "end" for n in ("galleries", "tide", "strongroom", "gauntlet", "puzzle")})
TRIAL_ROOMS.extend([
    {"id": "sluice_gate", "size": (21, 9, 21), "weight": 70, "build": sluice_gate},
    {"id": "flooded_galleries", "size": (21, 13, 21), "weight": 1, "pool": _DROWNED_POOL + "galleries", "build": flooded_galleries},
    {"id": "tide_chamber", "size": (21, 13, 21), "weight": 1, "pool": _DROWNED_POOL + "tide", "build": tide_chamber},
    {"id": "sunken_strongroom", "size": (17, 13, 19), "weight": 1, "pool": _DROWNED_POOL + "strongroom", "build": sunken_strongroom},
    {"id": "drowned_alcove", "size": (7, 7, 5), "weight": 1, "pool": _DROWNED_POOL + "end", "build": drowned_alcove},
    {"id": "leaking_passage", "size": (11, 7, 17), "weight": 6, "build": leaking_passage},
    {"id": "grate_bridge", "size": (11, 11, 21), "weight": 6, "build": grate_bridge},
    {"id": "flooding_gauntlet", "size": (21, 13, 21), "weight": 1, "pool": _DROWNED_POOL + "gauntlet", "build": flooding_gauntlet},
    {"id": "valve_puzzle", "size": (17, 8, 19), "weight": 1, "pool": _DROWNED_POOL + "puzzle", "build": valve_puzzle},
    {"id": "harbourmaster_hall", "size": (21, 12, 21), "weight": 60, "build": harbourmaster_hall},
    {"id": "pump_works", "size": (21, 13, 21), "weight": 40, "build": pump_works},
    {"id": "sunken_archive", "size": (17, 11, 21), "weight": 40, "build": sunken_archive},
    {"id": "divers_barracks", "size": (17, 8, 21), "weight": 30, "build": divers_barracks},
    {"id": "abyssal_lock", "size": (21, 12, 35), "weight": 60, "build": abyssal_lock},
])


# ---- Dread Trials II chat 2: the Dread Spire and the shrines that lead to it ------------------------------------------
_DREAD = "createevenmorerecipes:"
_SPIRE_THEME = {"floor": _DREAD + "dreadstone", "wall": _DREAD + "dread_bricks", "trim": _DREAD + "chiseled_dreadstone",
                "roof": _DREAD + "dread_bricks", "pillar": _DREAD + "dread_pillar[axis=y]", "light": _DREAD + "dread_lantern"}
_GRATE = _DREAD + "dread_grate[east=true,north=true,south=true,waterlogged=false,west=true]"
_SIGILS = [(_DREAD + "sigil_" + n, 1, 1, 1) for n in ("embers", "frost", "leech", "storm", "bulwark", "vigor", "swiftness", "delving")]

LOADOUTS.update({
    "shrine_guard": {"normal": [("skeleton", 2), ("zombie", 3)], "ominous": [("skeleton", 2), ("husk", 3)], "total": 4, "at_once": 2},
    "spire_gate": {"reward": "dread", "normal": [("zombie", 3), ("skeleton", 2), ("husk", 2), ("dread_stalker", 1)],
                   "ominous": [("zombie", 3), ("skeleton", 2), ("dread_stalker", 1)], "total": 9, "at_once": 3},
    "spire_traps": {"reward": "dread", "normal": [("stray", 2), ("bogged", 2), ("dread_arbalist", 2)],
                    "ominous": [("stray", 2), ("dread_arbalist", 2)], "total": 8, "at_once": 2},
    "spire_high": {"reward": "dread", "normal": [("dread_brute", 2), ("dread_stalker", 2), ("dread_arbalist", 2), ("wither_skeleton", 1)],
                   "ominous": [("dread_brute", 2), ("dread_stalker", 2), ("breeze", 1)], "total": 10, "at_once": 3},
})
CHESTS.update({
    "spire": (6, [("minecraft:emerald", 4, 10, 6), ("minecraft:experience_bottle", 4, 8, 4), ("minecraft:golden_carrot", 3, 6, 4),
                  ("minecraft:diamond", 1, 2, 2), ("book+enchant", 1, 1, 3), (_DREAD + "dreadite_shard", 1, 2, 1),
                  (_DREAD + "dread_ward", 1, 2, 2), (_DREAD + "rift_chart", 1, 1, 2)]),
    "spire_shrine": (3, [("minecraft:emerald", 2, 6, 5), ("minecraft:experience_bottle", 2, 5, 3), ("minecraft:candle", 2, 4, 3),
                         ("minecraft:golden_apple", 1, 1, 1)], _DREAD + "spire_chart"),
})
ARENAS["chain_warden"] = {"block": "dread_seal", "waves": [[("chain_warden", 1)]], "per_player": True,
                          "reward": (4, [("minecraft:diamond", 2, 4, 4), ("minecraft:experience_bottle", 6, 12, 3),
                                         (_DREAD + "dreadite_shard", 2, 4, 3), ("book+enchant", 1, 1, 3)] + _SIGILS)}
ARENAS["dread_sovereign"] = {"block": "dread_seal", "waves": [[("dread_sovereign", 1)]], "per_player": True,
                             "key": _DREAD + "dread_key",
                             "reward": (7, [("minecraft:diamond", 3, 6, 4), ("minecraft:echo_shard", 1, 2, 2),
                                            (_DREAD + "dreadite_shard", 3, 6, 4), ("minecraft:enchanted_golden_apple", 1, 1, 1),
                                            ("book+enchant", 1, 2, 4)] + _SIGILS)}


def spire(b):
    """Six floors, each 7 high: the gate, traps, the rune puzzle, the Chain Warden, the high hall and the Sovereign."""
    W = b.size[0]
    cx = cz = W // 2
    floors = []
    for i in range(6):
        r = b.room(2, 2, W - 4, W - 4, h=12 if i == 5 else 7, theme=_SPIRE_THEME, y=i * 7, doors="s" if i == 0 else "")
        r.pillars(inset=5).lights()
        floors.append(r)
    # a ladder through every ceiling, on the west wall, then the east, and so on
    for i, r in enumerate(floors[:5]):
        x, facing = (r.x1 + 1, "east") if i % 2 == 0 else (r.x2 - 1, "west")
        b.ladder(x, cz, r.feet, r.feet + 6, facing)
    gate, traps, puzzle, warden, high, top = floors

    gate.spawner("spire_gate", -5, -3).spawner("spire_gate", 5, -3).chest("spire", "nw")

    y = traps.y
    for dx in (-6, -3, 0, 3, 6):
        b.trap(cx + dx, y + 1, cz, "ruin_spike_plate")
        b.trap(cx + dx // 2, y + 1, cz + 4, "ruin_spike_plate")
    for z in (cz - 6, cz + 6):
        b.trap(traps.x1, traps.feet, z, "ruin_flame_vent", "east")
        b.trap(traps.x2, traps.feet, z, "ruin_dart_slot", "west")
    traps.spawner("spire_traps", 0, -5).chest("spire", "sw")

    # the runes: the lanterns beside each count its place; grates shut the ladder until all four are awake
    y = puzzle.feet
    for order, dx, dz in ((3, -5, -5), (1, 5, -5), (4, 5, 5), (2, -5, 5)):
        b.trigger(cx + dx, y, cz + dz, "dread_rune", order=order)
        for n in range(order):
            b.put(cx + dx - 1 + n if dx < 0 else cx + dx + 1 - n, y, cz + dz + (-1 if dz < 0 else 1), _DREAD + "dread_lantern")
    ladder_x = puzzle.x1 + 1
    for x, z in ((ladder_x + 1, cz), (ladder_x, cz - 1), (ladder_x, cz + 1), (ladder_x + 1, cz - 1), (ladder_x + 1, cz + 1)):
        b.column(x, z, y, y + 3, _GRATE)
    puzzle.chest("spire", "ne")

    b.drum(cx, warden.feet, cz, "chain_warden")
    for dx in (-6, 6):
        for dz in (-6, 6):
            b.column(cx + dx, cz + dz, warden.feet + 2, warden.feet + 3, "chain[axis=y]")

    high.spawner("spire_high", -5, 0).spawner("spire_high", 5, 0).chest("spire", "sw")
    b.put(cx, high.feet, high.z1 + 1, _DREAD + "dread_vault[facing=south,ominous=true,vault_state=inactive]")

    b.drum(cx, top.feet, cz, "dread_sovereign")
    b.chest(top.x1 + 1, top.feet, top.z1 + 1, "south", "spire")
    # a crown round the roof
    edge = top.y + top.h - 1
    for x in range(2, W - 2, 3):
        for z in (2, W - 3):
            b.column(x, z, edge, edge + 1, _DREAD + "dread_bricks")
            b.column(z, x, edge, edge + 1, _DREAD + "dread_bricks")


def spire_shrine(b):
    W = b.size[0]
    c = W // 2
    b.fill((0, 0, 0), (W - 1, 0, W - 1), _DREAD + "dreadstone")
    b.fill((0, 1, 0), (W - 1, b.size[1] - 1, W - 1), "air")
    for x, z in ((1, 1), (1, W - 2), (W - 2, 1), (W - 2, W - 2)):
        b.column(x, z, 1, 4, _DREAD + "dread_pillar[axis=y]")
        b.put(x, 5, z, _DREAD + "dread_lantern")
    b.fill((c - 1, 1, c - 1), (c + 1, 1, c + 1), _DREAD + "chiseled_dreadstone")
    b.put(c, 2, c, "crying_obsidian")
    b.put(c, 3, c, "amethyst_cluster[facing=up,waterlogged=false]")
    b.chest(c, 1, c - 2, "north", "spire_shrine")
    b.spawner(c, 1, c + 3, "shrine_guard")


STRUCTURES += [
    {"id": "dread_spire", "name": "Dread Spire", "about": "Find the Dread Spire", "icon": "amethyst_block",
     "where": "surface", "depth": 1, "size": (27, 48, 27), "spacing": 72, "separation": 30, "salt": 731904186,
     "biomes": _SURFACE + ["#minecraft:is_badlands", "minecraft:desert"], "build": spire, "tree": "dread",
     "group": "dread", "own_map": True},
    {"id": "dread_shrine", "name": "Dread Shrine", "about": "Find a shrine that points to the Spire", "icon": "crying_obsidian",
     "where": "surface", "depth": 1, "size": (9, 7, 9), "spacing": 30, "separation": 12, "salt": 1184720563,
     "biomes": _SURFACE + ["#minecraft:is_badlands", "minecraft:desert"], "build": spire_shrine, "tree": "dread",
     "group": "dread", "own_map": True},
]


# Dread Trials II chat 3: the Dread Rift, a chasm deep underground
LOADOUTS["rift_ledge"] = {"reward": "dread", "normal": [("dread_stalker", 2), ("dread_arbalist", 2), ("stray", 1)],
                          "ominous": [("dread_stalker", 2), ("dread_brute", 2), ("breeze", 1)], "total": 8, "at_once": 2}
CHESTS["rift"] = (6, [("minecraft:emerald", 4, 10, 6), ("minecraft:diamond", 1, 3, 3), ("minecraft:experience_bottle", 4, 8, 4),
                      (_DREAD + "dreadite_shard", 1, 3, 2), (_DREAD + "rift_heart", 1, 1, 2), ("book+enchant", 1, 1, 2),
                      (_DREAD + "dread_ward", 1, 2, 2)] + _SIGILS)
ARENAS["ascended_guardian"] = {"block": "dread_seal", "waves": [[("ascended_guardian", 1)]], "per_player": True, "key": _DREAD + "dread_key",
                               "reward": (6, [("minecraft:diamond", 3, 6, 4), ("minecraft:echo_shard", 1, 2, 2),
                                              (_DREAD + "rift_heart", 1, 2, 4), (_DREAD + "dreadite_shard", 3, 6, 3)] + _SIGILS)}


def dread_rift(b):
    """A long cleft: ledges down both walls, cracked bridges over lava, and the Guardian's floor at the far end."""
    W, H, D = b.size
    rock = "deepslate|cobbled_deepslate|" + _DREAD + "dreadstone"
    b.fill((0, 0, 0), (W - 1, H - 1, D - 1), rock)
    b.fill((2, 1, 3), (W - 3, H - 3, D - 4), "air")
    # the floor of the cleft
    b.fill((2, 1, 3), (W - 14, 1, D - 4), "soul_sand|magma_block|soul_soil|blackstone")
    for z in (8, 9, 12):
        b.fill((8, 1, z), (W - 16, 1, z), "lava[level=0]")
    ledge = 10
    for z1, z2 in ((3, 5), (D - 6, D - 4)):
        b.fill((2, ledge, z1), (W - 14, ledge, z2), _DREAD + "dread_bricks")
    b.fill((2, ledge, 6), (6, ledge, D - 7), _DREAD + "dread_bricks")  # the way in
    for x, z, facing in ((2, 5, "east"), (2, D - 6, "east")):
        b.ladder(x + 0, z, 2, ledge, facing)
        b.column(x - 1, z, 2, ledge, _DREAD + "dreadstone")
    # cracked bridges: stone at the ends, crust in the middle
    for x in (13, 24):
        for z in range(6, D - 6):
            b.put(x, ledge, z, _DREAD + ("rift_crust" if 7 <= z <= D - 8 and z % 3 else "dread_bricks"))
    for x in (10, 18, 28):
        b.trigger(x, ledge + 1, 4, "rift_vent")
        b.trigger(x + 3, ledge + 1, D - 5, "rift_vent")
    for x in (16, 26):
        b.trap(x, ledge + 1, 3, "ruin_flame_vent", "south")
        b.trap(x, ledge + 1, D - 4, "ruin_dart_slot", "north")
    b.spawner(20, ledge + 1, 4, "rift_ledge")
    b.spawner(20, ledge + 1, D - 5, "rift_ledge")
    b.spawner(W - 18, 2, D // 2, "rift_ledge")
    b.chest(12, ledge + 1, 3, "south", "rift")
    b.chest(W - 16, ledge + 1, D - 4, "north", "rift")
    # the Guardian's floor: a high terrace across the far end, with the ledges running on to it
    b.fill((W - 13, 1, 3), (W - 3, ledge, D - 4), _DREAD + "dreadstone")
    b.fill((W - 12, ledge, 4), (W - 4, ledge, D - 5), _DREAD + "chiseled_dreadstone|" + _DREAD + "dread_bricks")
    b.drum(W - 8, ledge + 1, D // 2, "ascended_guardian")
    for z in (4, D - 5):
        for x in (W - 12, W - 4):
            b.column(x, z, ledge + 1, ledge + 4, _DREAD + "dread_pillar[axis=y]")
            b.put(x, ledge + 5, z, _DREAD + "dread_lantern")
    b.chest(W - 4, ledge + 1, D // 2 - 2, "west", "rift")
    b.chest(W - 4, ledge + 1, D // 2 + 2, "west", "rift")
    b.put(W - 4, ledge + 1, D // 2, _DREAD + "dread_vault[facing=west,ominous=true,vault_state=inactive]")
    for x in range(8, W - 14, 7):
        b.put(x, H - 4, D // 2, "chain[axis=y]")
        b.put(x, H - 3, D // 2, "chain[axis=y]")
        b.put(x, H - 5, D // 2, "soul_lantern[hanging=true]")


STRUCTURES.append(
    {"id": "dread_rift", "name": "Dread Rift", "about": "Find the Dread Rift", "icon": "crying_obsidian", "where": "underground",
     "heights": (-50, -20), "size": (45, 24, 21), "spacing": 56, "separation": 24, "salt": 918273645,
     "biomes": _SURFACE + ["#minecraft:is_badlands", "minecraft:desert"], "build": dread_rift, "tree": "dread",
     "group": "dread", "own_map": True})


# Ready-made structures (tools/tables/prefabs.py): one line each, no layout code. Keep this block last.
# ---- Dread Trials III chat 4: the Dread Bastion, the Hollow King's surface citadel ----------------------
_HOLLOW_THEME = {"floor": _DREAD + "hollow_stone", "wall": _DREAD + "hollow_bricks", "trim": _DREAD + "chiseled_hollow_stone",
                 "roof": _DREAD + "hollow_bricks", "pillar": _DREAD + "hollow_pillar[axis=y]", "light": _DREAD + "hollow_lamp"}
_BARS = _DREAD + "hollow_bars[east=true,north=true,south=true,waterlogged=false,west=true]"

LOADOUTS.update({
    "bastion_yard": {"reward": "dread", "normal": [("dread_hound", 3), ("skeleton", 2), ("dread_stalker", 1), ("dread_sapper", 1)],
                     "ominous": [("dread_hound", 3), ("dread_stalker", 2), ("dread_howler", 1)], "total": 8, "at_once": 3},
    "bastion_halls": {"reward": "dread", "normal": [("dread_brute", 2), ("dread_arbalist", 2), ("dread_priest", 1), ("wither_skeleton", 1)],
                      "ominous": [("dread_brute", 2), ("dread_arbalist", 2), ("dread_priest", 2)], "total": 9, "at_once": 3},
})
CHESTS["bastion"] = (6, [("minecraft:emerald", 4, 12, 6), ("minecraft:experience_bottle", 4, 8, 4), ("minecraft:golden_carrot", 3, 6, 4),
                         ("minecraft:diamond", 1, 3, 2), ("book+enchant", 1, 1, 3), (_DREAD + "dreadite_shard", 1, 2, 1),
                         (_DREAD + "dread_ward", 1, 2, 2), (_DREAD + "dread_splinter", 2, 5, 4)])
_HALL = (4, [("minecraft:diamond", 1, 3, 4), ("minecraft:experience_bottle", 6, 12, 3), ("book+enchant", 1, 1, 3),
             (_DREAD + "dread_ward", 1, 2, 2), ("minecraft:golden_apple", 1, 2, 3)])
for _keeper in ("hollow_steward", "hollow_executioner"):
    ARENAS[_keeper] = {"block": "dread_seal", "waves": [[(_keeper, 1)]], "per_player": True, "reward": _HALL}
ARENAS["hollow_king"] = {"block": "dread_seal", "waves": [[("hollow_king", 1)]], "per_player": True,
                         "key": _DREAD + "hollow_key",
                         "reward": (6, [("minecraft:diamond", 3, 6, 4), ("minecraft:enchanted_golden_apple", 1, 1, 1),
                                        ("minecraft:echo_shard", 1, 2, 2), ("book+enchant", 1, 1, 3),
                                        (_DREAD + "dreadite_shard", 2, 4, 2)] + _SIGILS)}


def dread_bastion(b):
    """Curtain walls, a gate to the south, the two keepers' halls in the yard and a three floor keep at the back."""
    W = b.size[0]
    c = W // 2
    b.yard(0, 0, W, W, ground=_DREAD + "hollow_stone|" + _DREAD + "dreadstone|minecraft:blackstone", air=14)
    b.fort(1, 1, W - 2, W - 2, height=5, tower=7, theme=_HOLLOW_THEME, gate="s")
    for z in (27, 33, 39):  # the lamps of the way in
        for x in (c - 3, c + 3):
            b.column(x, z, 1, 3, _DREAD + "hollow_pillar[axis=y]")
            b.put(x, 4, z, _DREAD + "hollow_lamp")
    for x, z in ((c - 8, 42), (c + 8, 42)):
        b.spawner(x, 1, z, "bastion_yard")
    for x, z in ((c - 7, 28), (c + 7, 28)):
        b.trigger(x, 1, z, "hollow_censer")
    b.put(c, 1, 33, _DREAD + "bastion_siege")

    # the keepers: the Steward west, the Executioner east
    for x, door, keeper in ((3, "e", "hollow_steward"), (W - 14, "w", "hollow_executioner")):
        r = b.room(x, 17, 11, 19, h=8, theme=_HOLLOW_THEME, doors=door)
        r.pillars(inset=3).lights()
        b.drum(r.cx, r.feet, r.cz, keeper)
        r.chest("bastion", "nw").chest("bastion", "sw")

    # the keep: traps below, candles above them, the throne on top
    floors = []
    for i, h in enumerate((7, 7, 11)):
        r = b.room(c - 8, 4, 17, 19, h=h, theme=_HOLLOW_THEME, y=i * 7, doors="s" if i == 0 else "")
        r.pillars(inset=4).lights()
        floors.append(r)
    traps, candles, throne = floors
    for i, r in enumerate(floors[:2]):
        x, facing = (r.x1 + 1, "east") if i % 2 == 0 else (r.x2 - 1, "west")
        b.ladder(x, r.cz, r.feet, r.feet + 6, facing)

    for dx, dz in ((-2, 6), (2, 6), (-4, 2), (0, 2), (4, 2), (-6, -1), (-5, 0), (-6, 1), (2, -3), (-2, -3)):
        b.trigger(traps.cx + dx, traps.feet, traps.cz + dz, "hollow_maw")
    for z in (traps.cz - 5, traps.cz + 5):
        b.trap(traps.x1, traps.feet, z, "ruin_flame_vent", "east")
        b.trap(traps.x2, traps.feet, z, "ruin_dart_slot", "west")
    traps.spawner("bastion_halls", 0, -5).chest("bastion", "ne")

    y = candles.feet
    for order, dx, dz in ((2, -5, -6), (4, 5, -6), (1, 5, 6), (3, -5, 6)):
        b.trigger(candles.cx + dx, y, candles.cz + dz, "hollow_candle", order=order)
        for n in range(order):
            b.put(candles.cx + dx + (n + 1 if dx < 0 else -n - 1), y, candles.cz + dz + (-1 if dz < 0 else 1), _DREAD + "hollow_lamp")
    # bars round the second ladder (on the east wall) until the candles burn
    x = candles.x2 - 1
    for px, pz in ((x - 1, candles.cz), (x, candles.cz - 1), (x, candles.cz + 1), (x - 1, candles.cz - 1), (x - 1, candles.cz + 1)):
        b.column(px, pz, y, y + 3, _BARS)
    candles.spawner("bastion_halls", 0, 0).chest("bastion", "sw")

    # the throne: a dais on the north wall, the seal before it
    b.draw({"#": _DREAD + "chiseled_hollow_stone", "g": "gold_block", "p": _DREAD + "hollow_pillar[axis=y]", "l": _DREAD + "hollow_lamp"},
           """
           p#####p
           p#####p
           """, """
           p.ggg.p
           p.....p
           """, """
           p..g..p
           p.....p
           """, """
           l..g..l
           .......
           """, at=(c - 3, throne.feet, throne.z1 + 1))
    b.drum(c, throne.feet, throne.cz + 1, "hollow_king")
    b.put(c - 6, throne.feet, throne.z1 + 1, _DREAD + "dread_vault[facing=south,ominous=true,vault_state=inactive]")
    b.chest(c + 6, throne.feet, throne.z1 + 1, "south", "bastion")
    edge = throne.y + throne.h - 1
    for x in range(c - 8, c + 9, 2):  # the crown of the keep
        for z in (4, 22):
            b.column(x, z, edge + 1, edge + 2, _DREAD + "hollow_bricks")


STRUCTURES.append(
    {"id": "dread_bastion", "name": "Dread Bastion", "about": "Find the Hollow King's Dread Bastion", "icon": "gilded_blackstone",
     "where": "surface", "depth": 1, "size": (47, 32, 47), "spacing": 80, "separation": 32, "salt": 915530271,
     "biomes": _SURFACE + ["#minecraft:is_badlands", "minecraft:desert"], "build": dread_bastion, "tree": "dread",
     "group": "dread", "own_map": True})


PREFABS = [
    # War Ruins V chat 4: where the flagship moors
    {"id": "leviathan_airfield", "name": "Leviathan Airfield", "piece": "flagship", "theme": "stone", "boss": [[("rocket_trooper", 3),
     ("paratrooper", 4)], [("gunship_drone", 2), ("legion_bomber", 2)], [("sky_leviathan", 1)]], "spacing": 72,
     "mobs": [("paratrooper", 3), ("rocket_trooper", 3), ("legion_marksman", 2)], "elites": [("gunship_drone", 1)],
     "total": 10, "at_once": 3, "prize": "createevenmorerecipes:war_gyro", "about": "Find the Leviathan Airfield",
     "loot": [("createevenmorerecipes:salvaged_rotor", 2, 4, 4), ("createevenmorerecipes:salvaged_wingcloth", 2, 4, 4),
              ("createevenmorerecipes:salvaged_altimeter", 1, 3, 3), ("minecraft:emerald", 4, 12, 4), ("minecraft:gunpowder", 3, 8, 3),
              ("createevenmorerecipes:flak_round", 8, 16, 3), ("createevenmorerecipes:net_round", 4, 8, 2), ("minecraft:golden_apple", 1, 2, 1)]},
    # War Ruins V chat 3: the Legion's airfields
    {"id": "legion_airfield", "name": "Legion Airfield", "piece": "airfield", "theme": "stone", "boss": [[("rocket_trooper", 2),
     ("paratrooper", 3)], [("gunship_drone", 3), ("legion_bomber", 1)], [("air_marshal", 1)]], "spacing": 56,
     "mobs": [("paratrooper", 3), ("rocket_trooper", 2), ("legion_marksman", 1)], "elites": [("gunship_drone", 1)],
     "total": 8, "at_once": 3, "prize": "createevenmorerecipes:war_gyro", "about": "Find a Legion Airfield",
     "loot": [("createevenmorerecipes:salvaged_rotor", 1, 3, 4), ("createevenmorerecipes:salvaged_wingcloth", 1, 3, 4),
              ("createevenmorerecipes:salvaged_altimeter", 1, 2, 2), ("minecraft:emerald", 2, 8, 4), ("minecraft:gunpowder", 2, 6, 3),
              ("createevenmorerecipes:flak_round", 4, 8, 3), ("createevenmorerecipes:flight_map_scrap", 1, 1, 3), ("minecraft:golden_apple", 1, 1, 1)]},
    {"id": "flak_tower", "name": "Flak Tower", "piece": "tower", "theme": "stone", "boss": [[("rocket_trooper", 2), ("legion_marksman", 2)],
     [("paratrooper", 4), ("rocket_trooper", 2)]], "spacing": 52, "about": "Find a Legion Flak Tower",
     "mobs": [("legion_marksman", 3), ("paratrooper", 2)], "elites": [("rocket_trooper", 1)], "prize": "createevenmorerecipes:war_rotor",
     "loot": [("createevenmorerecipes:salvaged_rotor", 1, 3, 4), ("createevenmorerecipes:salvaged_wingcloth", 1, 3, 4),
              ("createevenmorerecipes:salvaged_altimeter", 1, 2, 2), ("minecraft:emerald", 2, 8, 4), ("minecraft:gunpowder", 2, 6, 3),
              ("createevenmorerecipes:flak_round", 4, 8, 3), ("createevenmorerecipes:flight_map_scrap", 1, 1, 2), ("createevenmorerecipes:net_round", 4, 8, 2)]},
    {"id": "mooring_mast", "name": "Mooring Mast", "piece": "mast", "theme": "stone", "event": "radio_mast", "spacing": 52,
     "about": "Find a Legion Mooring Mast", "mobs": [("paratrooper", 3), ("rocket_trooper", 1)], "elites": [("balloon_spotter", 1)],
     "prize": "createevenmorerecipes:war_gyro", "loot": [("createevenmorerecipes:salvaged_rotor", 1, 3, 4), ("createevenmorerecipes:salvaged_wingcloth", 1, 3, 4),
              ("createevenmorerecipes:salvaged_altimeter", 1, 2, 2), ("minecraft:emerald", 2, 8, 4), ("minecraft:gunpowder", 2, 6, 3),
              ("createevenmorerecipes:flak_round", 4, 8, 3), ("createevenmorerecipes:flight_map_scrap", 1, 1, 3), ("minecraft:golden_apple", 1, 1, 1)]},
    # War Ruins V chat 2: where one of the Legion's airships came down
    {"id": "downed_zeppelin", "name": "Downed Zeppelin", "piece": "wreck", "boss": [[("rocket_trooper", 2), ("paratrooper", 2)],
     [("air_marshal", 1), ("scout_kite", 1)]], "mobs": [("paratrooper", 3), ("rocket_trooper", 2), ("legion_marksman", 1)],
     "elites": [("gunship_drone", 1)], "prize": "createevenmorerecipes:war_gyro", "spacing": 48,
     "loot": [("createevenmorerecipes:salvaged_rotor", 1, 3, 4), ("createevenmorerecipes:salvaged_wingcloth", 1, 3, 4),
              ("createevenmorerecipes:salvaged_altimeter", 1, 2, 2), ("minecraft:emerald", 2, 8, 4), ("minecraft:gunpowder", 2, 6, 3),
              ("createevenmorerecipes:flight_map_scrap", 1, 1, 2), ("minecraft:golden_apple", 1, 1, 1)],
     "about": "Find the Downed Zeppelin"},
    # Dread Trials III chat 1: the incursion on the surface
    {"id": "dread_gatehouse", "name": "Dread Gatehouse", "piece": "gatehouse", "theme": "blackstone", "event": "dread_waygate",
     "mobs": [("dread_hound", 3), ("dread_priest", 1), ("dread_sapper", 2)], "elites": [("dread_howler", 1)], "traps": ["dread_snare"],
     "loot": [("createevenmorerecipes:dread_splinter", 1, 3, 6), ("minecraft:emerald", 2, 8, 5), ("minecraft:golden_apple", 1, 1, 1),
              ("minecraft:ominous_trial_key", 1, 1, 1)],
     "prize": "createevenmorerecipes:hollow_idol", "tree": "dread", "group": "dread", "spacing": 48, "about": "Find a Dread Gatehouse"},
    {"id": "rift_tear_site", "name": "Rift Tear Site", "piece": "crater", "event": "rift_tear",
     "mobs": [("dread_hound", 2), ("dread_howler", 1)], "traps": ["dread_pyre"],
     "loot": [("createevenmorerecipes:dread_splinter", 1, 4, 6), ("minecraft:amethyst_shard", 2, 6, 3), ("minecraft:ender_pearl", 1, 2, 2)],
     "tree": "dread", "group": "dread", "spacing": 40, "about": "Find a Rift Tear"},
    {"id": "dread_camp", "name": "Dread Incursion Camp", "piece": "camp", "theme": "blackstone", "boss": "dread_rift_marshal",
     "mobs": [("dread_hound", 3), ("dread_sapper", 2), ("dread_howler", 1)], "elites": [("dread_priest", 1)],
     "traps": ["dread_snare", "dread_pyre"],
     "loot": [("createevenmorerecipes:gatehouse_chart", 1, 1, 1), ("createevenmorerecipes:bastion_chart", 1, 1, 1), ("createevenmorerecipes:dread_splinter", 1, 4, 6), ("minecraft:emerald", 2, 8, 5), ("minecraft:golden_carrot", 2, 5, 3),
              ("minecraft:arrow", 8, 16, 3), ("createevenmorerecipes:howler_horn", 1, 1, 1)],
     "prize": "createevenmorerecipes:hollow_idol", "tree": "dread", "group": "dread", "spacing": 44, "about": "Find a Dread Incursion Camp"},
    {"id": "dread_watch", "name": "Dread Watch Tower", "piece": "tower", "theme": "blackstone", "boss": "dread_tear_caller",
     "mobs": [("dread_priest", 2), ("dread_sapper", 2), ("skeleton", 1)], "elites": [("dread_howler", 1)], "traps": ["dread_snare"],
     "loot": [("createevenmorerecipes:gatehouse_chart", 1, 1, 1), ("createevenmorerecipes:bastion_chart", 1, 1, 1), ("createevenmorerecipes:dread_splinter", 1, 3, 6), ("minecraft:experience_bottle", 2, 6, 4), ("minecraft:ominous_bottle", 1, 1, 1),
              ("minecraft:diamond", 1, 2, 2)],
     "prize": "createevenmorerecipes:hollow_idol", "tree": "dread", "group": "dread", "spacing": 56, "about": "Find a Dread Watch Tower"},
    # Village Siege II chat 1
    {"id": "occupied_hamlet", "name": "Occupied Hamlet", "piece": "hamlet", "theme": "mud", "event": "hamlet_banner", "tree": "village_siege", "group": "reclaim",
     "about": "Find a hamlet the warband holds", "mobs": [("pillager", 3), ("warband_skirmisher", 2), ("warband_hound", 1)],
     "elites": [("warband_sergeant", 1), ("warband_torchbearer", 2)], "spacing": 48,
     "loot": [("minecraft:emerald", 2, 8, 5), ("minecraft:bread", 3, 8, 6), ("minecraft:arrow", 8, 24, 4),
              ("minecraft:golden_apple", 1, 1, 1)]},
    # Village Siege II chat 2: the captains' three holds
    {"id": "captains_toll_tower", "name": "Captain's Toll Tower", "piece": "tower", "theme": "stone", "boss": "warband_quartermaster",
     "tree": "village_siege", "group": "reclaim", "about": "Find the toll tower of the Iron Quartermaster", "spacing": 56,
     "mobs": [("pillager", 3), ("warband_skirmisher", 2), ("warband_shield_bearer", 1)], "elites": [("warband_sergeant", 1)],
     "loot": [("minecraft:emerald", 3, 10, 5), ("minecraft:arrow", 8, 24, 4), ("createevenmorerecipes:field_dressing", 1, 2, 2),
              ("createevenmorerecipes:toll_coin", 1, 4, 3), ("minecraft:golden_apple", 1, 1, 1)],
     # the toll gate across the door, a snare behind it
     "traps": [("barred_gate", x, y, 13) for x in (6, 7, 8) for y in (2, 3, 4)] + [("trip_wire_snare", x, 2, 11) for x in (6, 7, 8)]},
    {"id": "smugglers_tunnel", "name": "Smuggler Tunnel", "piece": "tunnel", "theme": "mud", "boss": "warband_beastmaster",
     "tree": "village_siege", "group": "reclaim", "about": "Find the smugglers' tunnel under the warband's land", "spacing": 52,
     "mobs": [("warband_hound", 3), ("warband_skirmisher", 2), ("pillager", 2)], "elites": [("warband_torchbearer", 1)],
     "loot": [("minecraft:emerald", 2, 8, 5), ("minecraft:gunpowder", 2, 6, 3), ("minecraft:lead", 1, 2, 2),
              ("createevenmorerecipes:rally_flask", 1, 1, 1), ("createevenmorerecipes:smugglers_ledger", 1, 1, 2)],
     "traps": [("trip_wire_snare", 4, 2, z) for z in (9, 10, 11)] + [("alarm_gong", 18, 2, 9)]
              + [("barred_gate", 32, y, z) for y in (2, 3, 4) for z in (9, 10, 11)]},
    {"id": "gladiator_pit", "name": "Gladiator Pit", "piece": "arena", "theme": "blackstone", "event": "pit_gate",
     "tree": "village_siege", "group": "reclaim", "about": "Find the pit where the warband holds its prisoners", "spacing": 56,
     "mobs": [("vindicator", 2), ("warband_hound", 2), ("warband_skirmisher", 2)], "elites": [("warband_shield_bearer", 1)],
     "loot": [("minecraft:emerald", 2, 8, 5), ("minecraft:cooked_beef", 3, 8, 4), ("minecraft:iron_sword", 1, 1, 2),
              ("createevenmorerecipes:pit_token", 1, 2, 3), ("minecraft:golden_apple", 1, 1, 1)],
     "traps": [("trip_wire_snare", x, 2, 23) for x in (12, 13, 14)] + [("alarm_gong", 10, 2, 21)]},
    # Village Siege II chat 4: the road to the keep, and the keep
    {"id": "fortified_pass", "name": "Fortified Pass", "piece": "pass", "theme": "stone", "boss": "war_wagon",
     "tree": "village_siege", "group": "reclaim", "about": "Find the pass where the War Wagon bars the road", "spacing": 64,
     "mobs": [("pillager", 3), ("warband_skirmisher", 2), ("warband_shield_bearer", 1)], "elites": [("warband_sergeant", 1)],
     "loot": [("minecraft:emerald", 3, 10, 5), ("minecraft:arrow", 8, 24, 4), ("createevenmorerecipes:swivel_shot", 2, 4, 2),
              ("createevenmorerecipes:field_dressing", 1, 2, 2), ("minecraft:golden_apple", 1, 1, 1)],
     "traps": [("barred_gate", x, y, 24) for x in (10, 11, 13, 14) for y in (2, 3)] + [("trip_wire_snare", x, 2, 27) for x in (11, 12, 13)]},
    {"id": "usurpers_keep", "name": "Usurper's Keep", "piece": "keep", "theme": "blackstone", "event": "usurpers_banner",
     "tree": "village_siege", "group": "reclaim", "about": "Reach the keep of the Usurper", "spacing": 72,
     "mobs": [("vindicator", 2), ("warband_skirmisher", 2), ("warband_shield_bearer", 1)], "elites": [("warband_brute", 1), ("warband_sergeant", 1)],
     "loot": [("minecraft:emerald", 4, 12, 5), ("minecraft:golden_apple", 1, 2, 2), ("minecraft:diamond", 1, 2, 2),
              ("createevenmorerecipes:rally_flask", 1, 2, 2), ("createevenmorerecipes:toll_coin", 1, 4, 3), ("createevenmorerecipes:pit_token", 1, 2, 2)],
     "traps": [("alarm_gong", 14, 2, 30), ("trip_wire_snare", 16, 2, 29), ("trip_wire_snare", 17, 2, 29)]},
]
from prefabs import expand  # noqa: E402

expand(PREFABS, globals())


# ---- the Ember Foundry (Trial Chambers IV chat 1): the Furnace Gate (a hallway room) and the molten wing behind it ----
# Lava is sealed inside its piece like water (gen_structures.py check_sealed). A drained channel is left as light[level=0].

_EMBER_POOL = "createevenmorerecipes:ember_foundry/"
_EMBER_SHARD = "createevenmorerecipes:furnace_key_shard"
_CINDER = "createevenmorerecipes:cinder_seal[on=false,order=1,waterlogged=false]"
_FURNACE = "blast_furnace[facing=south,lit=true]"

LOADOUTS.update({
    "trial_furnace_gate": {"normal": [("husk", 2), ("cinder_husk", 2), ("skeleton", 1)],
                           "ominous": [("cinder_husk", 3), ("blaze", 2), ("forge_sentry", 1)], "total": 4, "at_once": 2, "reward": "trial"},
    "trial_slag": {"normal": [("magma_cube", 1), ("cinder_husk", 2), ("soot_weaver", 1)], "ominous": [("blaze", 2), ("ember_breeze", 2)],
                   "total": 4, "at_once": 2, "reward": "trial"},
    "trial_dampers": {"normal": [("cinder_husk", 2), ("soot_weaver", 2), ("forge_sentry", 1)],
                      "ominous": [("cinder_husk", 2), ("ember_breeze", 2), ("forge_sentry", 2)], "total": 5, "at_once": 2, "reward": "trial"},
    "trial_melt": {"normal": [("forge_sentry", 2), ("ember_breeze", 1), ("skeleton", 1)],
                   "ominous": [("forge_sentry", 3), ("ember_breeze", 2)], "total": 4, "at_once": 2, "reward": "trial"},
})
CHESTS.update({
    "trial_ember": (4, [("cooked_beef", 2, 5, 6), ("arrow", 6, 14, 4), ("emerald", 2, 5, 4), ("magma_cream", 1, 3, 3),
                        ("fire_charge", 2, 5, 2), ("experience_bottle", 1, 3, 2), ("golden_carrot", 2, 4, 2), ("book+enchant", 1, 1, 1),
                        (_EMBER_SHARD, 1, 2, 3),
                        ("createevenmorerecipes:forge_ember", 1, 2, 3), ("createevenmorerecipes:quench_bomb", 1, 3, 3)]),
    "trial_ember_barrel": (4, [("bread", 2, 5, 5), ("charcoal", 3, 8, 4), ("baked_potato", 2, 4, 3), ("glass_bottle", 1, 4, 2),
                               ("magma_cream", 1, 2, 2),
                        ("createevenmorerecipes:forge_flatbread", 1, 3, 4), ("createevenmorerecipes:cinder_skewer", 1, 2, 3), ("createevenmorerecipes:furnace_toffee", 2, 4, 3), ("createevenmorerecipes:coal_tonic", 1, 2, 2)]),
})
VAULTS.update({
    "trial_ember": (3, [("emerald", 4, 12, 6), ("experience_bottle", 3, 6, 4), ("golden_apple", 1, 2, 3), ("book+enchant", 1, 1, 4),
                        ("magma_cream", 2, 4, 3), (_EMBER_SHARD, 1, 2, 4),
                        ("createevenmorerecipes:forge_ember", 1, 3, 4), ("createevenmorerecipes:ember_tongs", 1, 1, 1), ("createevenmorerecipes:quench_flask", 1, 1, 2)]),
    "trial_ember_ominous": (4, [("emerald", 8, 18, 5), ("experience_bottle", 6, 12, 4), ("diamond", 1, 3, 3),
                                ("enchanted_golden_apple", 1, 1, 1), ("book+enchant", 1, 2, 5), ("golden_apple", 1, 3, 4),
                        ("createevenmorerecipes:forge_ember", 2, 4, 4), ("createevenmorerecipes:slag_hammer", 1, 1, 2), ("createevenmorerecipes:foundry_chestplate", 1, 1, 1), ("createevenmorerecipes:foundry_boots", 1, 1, 1)]),
})


def furnace_gate(b):
    r = b.room(0, 0, 21, 21, h=9, theme="ember")
    b.entrance(r)
    b.way_on(r, "s", _EMBER_POOL + "galleries")
    b.way_on(r, "e", _EMBER_POOL + "dampers")
    b.way_on(r, "w", _EMBER_POOL + "store")
    y = r.feet
    for x in (3, 16):  # casting troughs in the floor
        b.fill((x, r.y + 1, 14), (x + 1, r.y + 1, 17), "lava")
    for x in (4, 16):  # the furnace stacks
        b.column(x, 5, y, y + 1, _FURNACE)
        b.column(x, 5, y + 2, y + 5, "polished_basalt[axis=y]")
    b.fill((6, y + 4, 7), (14, y + 4, 7), "waxed_oxidized_cut_copper")
    for x in (6, 14):  # the gate across the hall
        b.column(x, 7, y, y + 3, "polished_blackstone_bricks")
    r.lights()
    r.spawner("trial_furnace_gate", -5, 2).spawner("trial_furnace_gate", 5, 2)
    r.chest("trial_ember", "nw")
    b.vault(19, y, 2, "west", "trial_ember")


def slag_galleries(b):
    """A lava lake crossed on a zigzag of solid slag; the short cuts are crust that gives way."""
    r = b.room(0, 0, 21, 21, h=13, theme="ember", deck=3)
    y, deck = r.y, r.y + 4
    for z1, z2 in ((1, 4), (16, 19)):
        b.fill((1, y + 2, z1), (19, deck, z2), "polished_blackstone_bricks")
    b.fill((1, y + 2, 5), (19, y + 2, 15), "lava")
    b.entrance(r)
    b.way_on(r, "s", _EMBER_POOL + "gauntlet")
    for a, c in (((7, 5), (7, 8)), ((8, 8), (13, 8)), ((13, 9), (13, 12)), ((7, 12), (12, 12)), ((7, 13), (7, 15))):
        b.fill((a[0], deck, a[1]), (c[0], deck, c[1]), "polished_blackstone")
    for x, z in ((9, 5), (9, 10), (15, 9), (4, 9), (10, 14)):  # crust, in separate pieces
        b.fill((x, deck, z), (x + 1, deck, z + 1), "createevenmorerecipes:cracking_crust[on=false,order=1,waterlogged=false]")
    for yy in range(y + 2, deck + 1):  # out of the lake, on the near side
        b.put(2, yy, 5, "ladder[facing=south]")
    b.trap(1, r.feet, 10, "ruin_flame_jet", "east")
    b.trap(10, r.y + r.h - 2, 8, "ruin_slag_drop", "down")
    b.trigger(4, r.feet, 3, "foundry_bellows")
    r.lights()
    b.spawner(10, r.feet, 17, "trial_slag")
    b.vault(19, r.feet, 18, "west", "trial_ember")
    b.chest(1, r.feet, 19, "north", "trial_ember")


def damper_hall(b):
    """Two dampers on the near side drain the channel, choke the jets and open the far store."""
    r = b.room(0, 0, 21, 21, h=12, theme="ember")
    y = r.feet
    b.fill((1, r.y + 1, 8), (19, r.y + 1, 12), "lava")
    b.entrance(r)
    b.way_on(r, "s", _EMBER_POOL + "puzzle")
    b.trap(1, y, 10, "ruin_flame_jet", "east")
    b.trap(19, y, 9, "ruin_flame_jet", "west")
    b.trap(10, y, 15, "ruin_flame_jet", "north")
    b.fill((1, y, 16), (19, r.y + r.h - 2, 16), "polished_blackstone_bricks|deepslate_tiles")
    b.fill((8, y, 16), (12, y + 2, 16), _CINDER)
    for x in (3, 17):
        b.column(x, 14, y, y + 1, _FURNACE)
        b.trigger(x, y, 4, "damper_lever")
    b.trigger(14, y, 2, "foundry_bellows")
    r.lights()
    b.spawner(10, y, 5, "trial_dampers")
    b.vault(19, y, 17, "west", "trial_ember")
    b.chest(1, y, 19, "north", "trial_ember")
    b.barrel(19, y, 19, "trial_ember_barrel")


def sealed_melt_store(b):
    """Vaults behind seals, past a melt pit: both cooling valves have to be opened."""
    r = b.room(0, 0, 17, 19, h=11, theme="ember")
    y = r.feet
    b.fill((1, r.y + 1, 6), (15, r.y + 1, 9), "lava")
    b.fill((7, r.y + 1, 6), (9, r.y + 1, 9), "polished_blackstone")
    b.fill((5, r.y + 1, 11), (11, r.y + 1, 12), "magma_block")
    b.entrance(r)
    b.fill((1, y, 13), (15, r.y + r.h - 2, 13), "polished_blackstone_bricks|deepslate_tiles")
    b.fill((6, y, 13), (10, y + 2, 13), _CINDER)
    b.trap(1, y, 8, "ruin_flame_jet", "east")
    b.trap(15, y, 7, "ruin_flame_jet", "west")
    b.trigger(2, y, 3, "cooling_valve")
    b.trigger(14, y, 11, "cooling_valve")
    b.trigger(13, y, 2, "foundry_bellows")
    r.lights()
    b.spawner(4, y, 11, "trial_melt")
    b.vault(5, y, 16, "north", "trial_ember")
    b.vault(11, y, 16, "north", "trial_ember_ominous")
    b.chest(8, y, 17, "north", "trial_ember")


def ember_alcove(b):
    """The end of a branch with no room for more."""
    r = b.room(0, 0, 7, 5, theme="ember")
    b.entrance(r)
    b.fill((1, r.y + 1, 2), (1, r.y + 1, 3), "lava")
    b.barrel(5, r.feet, 3, "trial_ember_barrel")
    b.put(3, r.y + r.h - 1, 2, "shroomlight")


def overflow_passage(b):
    r = b.room(0, 0, 11, 17, theme="ember")
    b.entrance(r)
    b.way_on(r)
    y = r.feet
    for x1, z1, x2, z2 in ((2, 2, 4, 4), (6, 7, 8, 9), (2, 11, 4, 13)):
        b.fill((x1, r.y + 1, z1), (x2, r.y + 1, z2), "lava")
    for z, x, facing in ((5, 1, "east"), (10, 9, "west")):
        b.trap(x, y, z, "ruin_flame_jet", facing)
    r.lights()
    b.chest(1, y, 15, "north", "trial_ember")


def chain_bridge(b):
    r = b.room(0, 0, 11, 21, h=11, theme="ember", deck=3)
    b.entrance(r)
    b.way_on(r)
    y, deck = r.y, r.y + 4
    for z1, z2 in ((1, 3), (17, 19)):
        b.fill((1, y + 2, z1), (9, deck, z2), "polished_blackstone_bricks")
    b.fill((1, y + 2, 4), (9, y + 2, 16), "lava")
    b.fill((4, deck, 4), (6, deck, 16), "polished_blackstone")
    for x1, z1, x2 in ((4, 7, 6), (5, 12, 5)):
        b.fill((x1, deck, z1), (x2, deck, z1 + 1), "createevenmorerecipes:cracking_crust[on=false,order=1,waterlogged=false]")
    for z in (6, 10, 14):
        for x in (3, 7):
            b.column(x, z, deck, r.y + r.h - 2, "chain[axis=y]")
    for yy in range(y + 2, deck + 1):
        b.put(1, yy, 4, "ladder[facing=south]")
    b.trap(5, r.y + r.h - 2, 10, "ruin_slag_drop", "down")
    r.lights()
    b.chest(8, r.feet, 19, "north", "trial_ember")


POOL_FALLBACKS.update({_EMBER_POOL + n: _EMBER_POOL + "end" for n in ("galleries", "dampers", "store")})
TRIAL_ROOMS.extend([
    {"id": "furnace_gate", "size": (21, 9, 21), "weight": 70, "build": furnace_gate},
    {"id": "slag_galleries", "size": (21, 13, 21), "weight": 1, "pool": _EMBER_POOL + "galleries", "build": slag_galleries},
    {"id": "damper_hall", "size": (21, 12, 21), "weight": 1, "pool": _EMBER_POOL + "dampers", "build": damper_hall},
    {"id": "sealed_melt_store", "size": (17, 11, 19), "weight": 1, "pool": _EMBER_POOL + "store", "build": sealed_melt_store},
    {"id": "ember_alcove", "size": (7, 7, 5), "weight": 1, "pool": _EMBER_POOL + "end", "build": ember_alcove},
    {"id": "overflow_passage", "size": (11, 7, 17), "weight": 6, "build": overflow_passage},
    {"id": "chain_bridge", "size": (11, 11, 21), "weight": 6, "build": chain_bridge},
])


# ---- Trial Chambers IV chat 2: the Overheat Yard, the Mould Floor and the Forgemaster's Hall ----

LOADOUTS.update({
    "trial_moulds": {"normal": [("cinder_husk", 2), ("soot_weaver", 2), ("forge_sentry", 1)],
                     "ominous": [("cinder_husk", 2), ("forge_sentry", 2), ("ember_breeze", 2)], "total": 4, "at_once": 2, "reward": "trial"},
})
ARENAS.update({
    "forgemaster": {
        "block": "gauntlet_lever", "per_player": True, "key": "createevenmorerecipes:furnace_key",
        "waves": [[("forgemaster", 1)]],
        "reward": (6, [("emerald", 8, 16, 6), ("experience_bottle", 8, 16, 5), ("golden_apple", 1, 3, 4), ("book+enchant", 1, 2, 6),
                       ("diamond", 1, 3, 3), ("enchanted_golden_apple", 1, 1, 1), ("magma_cream", 3, 8, 3)],
                   "createevenmorerecipes:forgemaster_trophy"),
    },
})


def overheat_yard(b):
    """An open floor round the boiler; the gilded plates glow once it is started."""
    r = b.room(0, 0, 21, 21, h=11, theme="ember")
    b.entrance(r)
    b.way_on(r, "s", _EMBER_POOL + "hoist")
    y = r.feet
    for x, z in ((5, 6), (14, 6), (5, 13), (14, 13), (9, 4), (9, 15)):  # the plates
        b.fill((x, r.y + 1, z), (x + 1, r.y + 1, z + 1), "gilded_blackstone")
    for x in (2, 18):
        b.column(x, 10, y, y + 1, _FURNACE)
        b.column(x, 10, y + 2, r.y + r.h - 2, "polished_basalt[axis=y]")
    for x, z in ((6, 10), (14, 10)):  # cover
        b.column(x, z, y, y + 1, "polished_blackstone_bricks")
    r.lights()
    b.put(10, y, 10, "createevenmorerecipes:overheat_boiler")
    b.chest(1, y, 19, "north", "trial_ember")


def mould_floor(b):
    """Four moulds sunk in the floor, each longer than the last: cast them from the smallest up."""
    r = b.room(0, 0, 17, 19, h=8, theme="ember")
    b.entrance(r)
    b.way_on(r)
    y = r.feet
    for x, z, order in ((2, 4, 3), (14, 4, 1), (2, 10, 2), (14, 9, 4)):
        for dz in range(order):
            b.put(x, r.y + 1, z + dz - 1, _DRY)
        inward = 1 if x < 8 else -1
        b.trigger(x + 2 * inward, y, z, "casting_ladle", order=order)
    b.fill((1, y, 14), (15, r.y + r.h - 2, 14), _CINDER)
    r.lights()
    b.spawner(8, y, 8, "trial_moulds")
    b.vault(3, y, 16, "east", "trial_ember")
    b.vault(13, y, 16, "west", "trial_ember_ominous")
    b.chest(8, y, 17, "north", "trial_ember")


def forgemaster_hall(b):
    r = b.room(0, 0, 21, 21, h=12, theme="ember")
    b.entrance(r)
    y = r.feet
    for x in (2, 16):  # casting troughs
        for z in (4, 14):
            b.fill((x, r.y + 1, z), (x + 2, r.y + 1, z + 2), "lava")
    for x in (3, 17):
        for z in (2, 10, 18):
            b.column(x, z, y, r.y + r.h - 2, "polished_basalt[axis=y]")
    # the great furnace and its anvil against the far wall
    b.fill((7, y, 19), (13, y + 4, 19), "polished_blackstone_bricks")
    b.fill((9, y, 19), (11, y + 2, 19), _FURNACE)
    b.fill((8, y + 5, 19), (12, y + 5, 19), "waxed_oxidized_cut_copper")
    b.put(8, y, 17, "anvil[facing=east]")
    r.lights()
    b.drum(10, y, 11, "forgemaster")
    b.chest(1, y, 1, "south", "trial_ember")


POOL_FALLBACKS.update({_EMBER_POOL + n: _EMBER_POOL + "end" for n in ("gauntlet", "puzzle")})
TRIAL_ROOMS.extend([
    {"id": "overheat_yard", "size": (21, 11, 21), "weight": 1, "pool": _EMBER_POOL + "gauntlet", "build": overheat_yard},
    {"id": "mould_floor", "size": (17, 8, 19), "weight": 1, "pool": _EMBER_POOL + "puzzle", "build": mould_floor},
    {"id": "forgemaster_hall", "size": (21, 12, 21), "weight": 60, "build": forgemaster_hall},
])


# ---- Trial Chambers IV chat 4: the deep works and the Crucible Engine ----

_CAGE = "createevenmorerecipes:hoist_cage[facing=north,on=false,order=1,waterlogged=false]"
LOADOUTS.update({
    "trial_hoist": {"normal": [("forge_sentry", 2), ("cinder_husk", 2), ("soot_weaver", 1)],
                    "ominous": [("forge_sentry", 3), ("ember_breeze", 2), ("cinder_husk", 2)], "total": 6, "at_once": 2, "reward": "trial"},
    "trial_loft": {"normal": [("soot_weaver", 2), ("skeleton", 2)],
                   "ominous": [("soot_weaver", 3), ("ember_breeze", 2)], "total": 5, "at_once": 2, "reward": "trial"},
    "trial_barracks_ember": {"normal": [("cinder_husk", 3), ("forge_sentry", 1)],
                             "ominous": [("cinder_husk", 3), ("forge_sentry", 2), ("blaze", 1)], "total": 6, "at_once": 3, "reward": "trial"},
})
ARENAS.update({
    "crucible_engine": {
        "block": "gauntlet_lever", "per_player": True, "key": "createevenmorerecipes:crucible_key",
        "waves": [[("crucible_engine", 1)]],
        "reward": (7, [("emerald", 12, 24, 6), ("experience_bottle", 12, 20, 5), ("golden_apple", 2, 4, 4), ("book+enchant", 2, 3, 6),
                       ("diamond", 2, 4, 4), ("enchanted_golden_apple", 1, 1, 2), ("createevenmorerecipes:forge_ember", 2, 4, 4),
                       (EMBER_CHART, 1, 1, 1)]),
    },
})
CHESTS["trial_ember"][1].append((EMBER_CHART, 1, 1, 1))


def ore_hoist(b):
    """The great hoist over a lava shaft: two cranks lift the cages off the far store."""
    r = b.room(0, 0, 19, 19, h=12, theme="ember")
    b.entrance(r)
    b.way_on(r, "s", _EMBER_POOL + "loft")
    y = r.feet
    b.fill((7, r.y + 1, 7), (11, r.y + 1, 11), "lava")
    for x, z in ((6, 6), (12, 6), (6, 12), (12, 12)):
        b.column(x, z, y, r.y + r.h - 2, "polished_blackstone_bricks")
    b.column(9, 9, r.y + 5, r.y + r.h - 2, "chain[axis=y]")
    b.put(9, r.y + 4, 9, "createevenmorerecipes:foundry_plating")
    b.trigger(2, y, 4, "hoist_crank")
    b.trigger(16, y, 4, "hoist_crank")
    b.fill((1, y, 14), (17, r.y + r.h - 2, 14), "polished_blackstone_bricks|deepslate_tiles")
    b.fill((7, y, 14), (11, y + 2, 14), _CAGE)
    b.trigger(13, y, 2, "foundry_bellows")
    r.lights()
    b.spawner(4, y, 9, "trial_hoist")
    b.spawner(14, y, 9, "trial_hoist")
    b.vault(1, y, 16, "east", "trial_ember")
    b.vault(17, y, 16, "west", "trial_ember_ominous")
    b.barrel(5, y, 17, "trial_ember_barrel")


def pattern_loft(b):
    """Casting patterns stacked on a loft, up a ladder."""
    r = b.room(0, 0, 13, 17, h=10, theme="ember")
    b.entrance(r)
    b.way_on(r)
    y = r.feet
    loft = y + 3
    b.fill((1, loft, 10), (11, loft, 15), "waxed_oxidized_cut_copper")
    for yy in range(y, loft + 1):
        b.put(2, yy, 9, "ladder[facing=north]")
    for x in (3, 6, 9):
        b.fill((x, y, 12), (x, y + 1, 13), "polished_basalt[axis=y]")
    for x, z in ((3, 14), (5, 14), (9, 13)):
        b.put(x, loft + 1, z, "createevenmorerecipes:foundry_plating")
    r.lights()
    b.spawner(6, y, 5, "trial_loft")
    b.chest(11, loft + 1, 15, "north", "trial_ember")
    b.vault(1, loft + 1, 13, "east", "trial_ember")


def stokers_barracks(b):
    r = b.room(0, 0, 13, 15, h=7, theme="ember")
    b.entrance(r)
    b.way_on(r)
    y = r.feet
    r.furnish("barracks")
    r.lights()
    b.spawner(6, y, 7, "trial_barracks_ember")
    b.barrel(11, y, 13, "trial_ember_barrel")


def crucible_antechamber(b):
    """The Crucible Lock: two dampers on either side drop the seals across the way to the Engine."""
    r = b.room(0, 0, 17, 17, h=9, theme="ember")
    b.entrance(r)
    b.way_on(r, "s", _EMBER_POOL + "crucible")
    y = r.feet
    for x in (2, 13):
        b.fill((x, r.y + 1, 6), (x + 1, r.y + 1, 9), "lava")
    b.fill((1, y, 11), (15, r.y + r.h - 2, 11), "polished_blackstone_bricks|deepslate_tiles")
    b.fill((6, y, 11), (10, y + 2, 11), _CINDER)
    b.trigger(2, y, 3, "damper_lever")
    b.trigger(14, y, 3, "damper_lever")
    b.trigger(13, y, 2, "foundry_bellows")
    r.lights()
    b.chest(1, y, 15, "north", "trial_ember")


def crucible_hall(b):
    """The Engine's hall: a ring of channels around the lever that takes the Crucible Key."""
    r = b.room(0, 0, 23, 23, h=14, theme="ember")
    b.entrance(r)
    y = r.feet
    for x in (3, 18):
        b.fill((x, r.y + 1, 5), (x + 1, r.y + 1, 17), "lava")
    for z in (3, 19):
        b.fill((7, r.y + 1, z), (15, r.y + 1, z), "lava")
    for x in (2, 20):
        for z in (2, 11, 20):
            b.column(x, z, y, r.y + r.h - 2, "polished_basalt[axis=y]")
    b.fill((8, y, 21), (14, y + 5, 21), "polished_blackstone_bricks")
    b.fill((10, y, 21), (12, y + 2, 21), _FURNACE)
    b.fill((9, y + 6, 21), (13, y + 6, 21), "waxed_oxidized_cut_copper")
    r.lights()
    b.drum(11, y, 11, "crucible_engine")
    b.chest(1, y, 1, "south", "trial_ember")


POOL_FALLBACKS.update({_EMBER_POOL + n: _EMBER_POOL + "end" for n in ("hoist", "loft", "crucible")})
TRIAL_ROOMS.extend([
    {"id": "ore_hoist", "size": (19, 12, 19), "weight": 1, "pool": _EMBER_POOL + "hoist", "build": ore_hoist},
    {"id": "pattern_loft", "size": (13, 10, 17), "weight": 1, "pool": _EMBER_POOL + "loft", "build": pattern_loft},
    {"id": "stokers_barracks", "size": (13, 7, 15), "weight": 6, "build": stokers_barracks},
    {"id": "crucible_antechamber", "size": (17, 9, 17), "weight": 45, "build": crucible_antechamber},
    {"id": "crucible_hall", "size": (23, 14, 23), "weight": 1, "pool": _EMBER_POOL + "crucible", "build": crucible_hall},
])


# ---- Dread Trials III chat 3: Dread breaches in the trial chambers ----

_D = "createevenmorerecipes:"
LOADOUTS.update({
    "trial_dread": {"normal": [("dread_hound", 3), ("dread_stalker", 2), ("dread_sapper", 1)],
                    "ominous": [("dread_hound", 2), ("dread_howler", 1), ("dread_priest", 2), ("dread_brute", 1)],
                    "total": 4, "at_once": 2, "reward": "trial"},
})
CHESTS.update({
    "trial_dread": (4, [("cooked_beef", 2, 5, 5), ("arrow", 6, 14, 4), ("emerald", 2, 5, 4), ("amethyst_shard", 2, 5, 3),
                        ("experience_bottle", 1, 3, 2), (_D + "dread_splinter", 1, 2, 3), (_D + "warding_bread", 1, 3, 4),
                        (_D + "warded_jerky", 1, 3, 3), (_D + "warding_herb_cuttings", 1, 2, 3)]),
})
VAULTS.update({
    "trial_dread": (3, [("emerald", 4, 12, 6), ("experience_bottle", 3, 6, 4), ("golden_apple", 1, 2, 3), ("book+enchant", 1, 1, 4),
                        (_D + "dread_splinter", 2, 4, 4), (_D + "dread_whetstone", 1, 1, 2), (_D + "dread_ram", 1, 1, 2),
                        (_D + "dread_flywheel", 1, 1, 1), (_D + "dread_bearing", 1, 1, 1), (_D + "hallow_biscuit", 2, 4, 3)]),
    "trial_dread_ominous": (4, [("emerald", 8, 18, 5), ("experience_bottle", 6, 12, 4), ("diamond", 1, 3, 3), ("book+enchant", 1, 2, 5),
                                ("enchanted_golden_apple", 1, 1, 1), ("golden_apple", 1, 3, 4), (_D + "dread_flywheel", 1, 1, 3),
                                (_D + "dread_bearing", 1, 1, 3), (_D + "dread_whetstone", 1, 1, 2), (_D + "dread_ram", 1, 1, 2)]),
})


def dread_breach(b):
    """A corridor torn open: the tear still hangs over a floor of blackstone and crying obsidian."""
    r = b.room(0, 0, 11, 17, h=8, theme="blackstone")
    b.entrance(r)
    b.way_on(r)
    y = r.feet
    b.fill((1, r.y + 1, 1), (9, r.y + 1, 15), "polished_blackstone_bricks|cracked_polished_blackstone_bricks")  # no gravel: it would fall
    for x, z in ((2, 4), (3, 5), (7, 10), (8, 11), (5, 8), (4, 12), (6, 4)):
        b.put(x, r.y + 1, z, "crying_obsidian")
    for x, z, top in ((2, 8, 3), (8, 6, 2), (8, 13, 4)):
        b.column(x, z, y, y + top, "polished_blackstone_bricks")
        b.put(x, y + top + 1, z, "amethyst_cluster[facing=up,waterlogged=false]")
    b.column(5, 8, r.y + r.h - 3, r.y + r.h - 2, "chain[axis=y]")
    b.put(5, r.y + r.h - 4, 8, "soul_lantern[hanging=true,waterlogged=false]")
    r.lights()
    b.spawner(5, y, 11, "trial_dread")
    b.chest(1, y, 15, "north", "trial_dread")


def dread_reliquary(b):
    """A sealed side chapel the Dread took over: two spawners guard a vault."""
    r = b.room(0, 0, 17, 17, h=8, theme="blackstone")
    b.entrance(r)
    b.way_on(r)
    y = r.feet
    b.fill((1, r.y + 1, 1), (15, r.y + 1, 15), "polished_blackstone_bricks|cracked_polished_blackstone_bricks")  # no gravel: it would fall
    b.fill((5, r.y + 1, 5), (11, r.y + 1, 11), "polished_blackstone")
    b.put(8, r.y + 1, 8, "crying_obsidian")
    for x, z in ((4, 4), (12, 4), (4, 12), (12, 12)):
        b.column(x, z, y, y + 3, "polished_blackstone_bricks")
        b.put(x, y + 4, z, "soul_lantern[hanging=false,waterlogged=false]")
    r.lights()
    b.spawner(3, y, 8, "trial_dread")
    b.spawner(13, y, 8, "trial_dread")
    b.chest(1, y, 15, "north", "trial_dread")
    b.vault(15, y, 8, "west", "trial_dread")


TRIAL_ROOMS.extend([
    {"id": "dread_breach", "size": (11, 8, 17), "weight": 5, "build": dread_breach},
    {"id": "dread_reliquary", "size": (17, 8, 17), "weight": 3, "build": dread_reliquary},
])

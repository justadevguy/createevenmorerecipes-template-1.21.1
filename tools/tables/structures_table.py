"""
Ruins: structures with trial spawners, vaults, chests and field maps. Run tools/tables/gen_structures.py after editing.

LOADOUTS[name] = spawner config. "normal" / "ominous": [(mob, weight)] (a bare id is vanilla, a mob of ours is its id in MODS).
  "total", "at_once": mobs per wave and at a time (ominous: "ominous_total", "ominous_at_once", default +50%).
CHESTS[name] = (rolls, [(item, min, max, weight)]) a chest or barrel table. VAULTS[name]: same, a war chest (opened with KEY).
REWARDS[name] = {"normal": (items, key chance), "ominous": (items, key chance)} what a beaten spawner throws out.
STRUCTURES: one dict per ruin:
  id, name, about (the advancement line), icon
  where    "surface" | "buried" | "underground"; "depth": blocks the floor sits under the ground (surface 1, buried n),
           or "heights": (min, max) absolute y for underground
  size     (x, y, z), at most 48 each. spacing / separation / salt: random spread placement, kept off trial chambers
  biomes   biome ids or "#tags"
  build    function(b): draws the layout with the Builder below. Cells it never touches keep the world's own block,
           so say "air" where the inside has to be empty.

Builder: put(x,y,z,block) fill((x1,y1,z1),(x2,y2,z2),block) walls(a,b,block) (four sides only) column(x,z,y1,y2,block)
ladder(x,z,y1,y2,facing) spawner(x,y,z,loadout) chest(x,y,z,facing,table) barrel(x,y,z,table) vault(x,y,z,facing,table).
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
}

MAP = "createevenmorerecipes:ruins/field_map"
# Supplies only: no ore, no metal, nothing that skips a gate.
CHESTS = {
    "camp": (5, [("bread", 2, 5, 8), ("arrow", 4, 12, 8), ("gunpowder", 1, 4, 5), ("leather", 2, 4, 4), ("emerald", 1, 3, 3),
                 ("torch", 4, 8, 4), ("cooked_porkchop", 1, 3, 4), (MAP, 1, 1, 2)]),
    "trench": (6, [("arrow", 6, 16, 8), ("gunpowder", 2, 6, 6), ("cooked_beef", 2, 4, 5), ("bone", 2, 5, 4), ("spyglass", 1, 1, 1),
                   ("emerald", 2, 4, 3), ("tnt", 1, 2, 2), ("name_tag", 1, 1, 1), (MAP, 1, 1, 2)]),
    "foundry": (6, [("coal", 4, 12, 6), ("gunpowder", 2, 6, 5), ("blaze_powder", 1, 3, 3), ("magma_cream", 1, 3, 3),
                    ("golden_carrot", 2, 4, 3), ("emerald", 2, 6, 4), ("experience_bottle", 2, 5, 3), ("saddle", 1, 1, 1),
                    (MAP, 1, 1, 2)]),
}
VAULTS = {
    "camp": (4, [("emerald", 4, 10, 6), ("experience_bottle", 3, 8, 5), ("golden_carrot", 3, 6, 4), ("name_tag", 1, 1, 2),
                 ("book+enchant", 1, 1, 4), ("wind_charge", 4, 8, 3), ("music_disc_otherside", 1, 1, 1)]),
    "trench": (5, [("emerald", 6, 14, 6), ("experience_bottle", 4, 10, 5), ("golden_apple", 1, 2, 3), ("ender_pearl", 2, 4, 3),
                   ("book+enchant", 1, 1, 6), ("tnt", 2, 5, 3), ("spyglass", 1, 1, 1), ("music_disc_pigstep", 1, 1, 1)]),
    "foundry": (6, [("emerald", 8, 18, 6), ("experience_bottle", 6, 14, 5), ("golden_apple", 1, 3, 4), ("ender_pearl", 2, 5, 3),
                    ("book+enchant", 1, 2, 7), ("totem_of_undying", 1, 1, 1), ("saddle", 1, 1, 1), ("heart_of_the_sea", 1, 1, 1)]),
}
_SUPPLIES = [("bread", 2, 4, 5), ("arrow", 4, 10, 5), ("cooked_beef", 1, 3, 4), ("gunpowder", 1, 3, 3), ("emerald", 1, 3, 3),
             ("experience_bottle", 1, 2, 2)]
_OMINOUS = [("golden_carrot", 3, 6, 4), ("emerald", 3, 8, 5), ("experience_bottle", 3, 6, 4), ("golden_apple", 1, 1, 2),
            ("ender_pearl", 1, 2, 2)]
REWARDS = {"ruin": {"normal": (_SUPPLIES, 0.4), "ominous": (_OMINOUS, 1.0)}}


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
    b.fill((0, top + 1, 1), (W - 1, top + 1, 1), "mud_bricks|mud_brick_slab[type=bottom]|air")  # sandbags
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
    b.spawner(cx, 2, D - 6, "foundry_floor")
    b.spawner(4, 2, 17, "foundry_forge")
    b.spawner(W - 5, 2, 17, "foundry_forge")
    b.spawner(cx, 2, 8, "foundry_vault")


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
]

"""
Ready-made structures: one dict each in PREFABS of structures_table.py, then run gen_structures.py. Layout, spawner
loadouts, chest / vault / arena loot, worldgen and the advancement are all written from the one line. Rooms drawn by hand
(rooms.py) are only needed for what no piece covers.

  id, name   the structure (and the name of its loadout, chest, vault and arena)
  piece      "camp"   a palisade ring with four tents, a watchtower and a fire (29 x 29, open air)
             "tower"  three floors with a ladder, vault at the top (15 x 15)
             "tunnel" a buried gallery with two side chambers and an end hall (45 x 21, underground)
             "hamlet" three cottages, a well and a banner round a square for an "event" (29 x 29)
             "pass"   a road between rock walls, towers at a barred gap (25 x 33, open air)
             "keep"   a walled court with four towers and a throne dais (33 x 33, open air)
             "arena"  a walled round floor with pillars (27 x 27)
             "hall"   a room added to the vanilla trial chambers (17 x 17)
             "gatehouse"  two towers and an arch around the event block (21 x 17, open air)
             "crater" a scorched ring with spikes around the event block (21 x 21)
             "wreck"  a downed airship: broken gondola, envelope ribs and torn cloth (29 x 29, open air)
             "airfield" runway, two hangars, control tower, sandbag rim (45 x 31, open air)
             "mast"   a mooring mast with a crew hut and room for an "event" at its foot (25 x 25, open air)
  mobs       [(mob, weight)]: the spawners (bare id: vanilla, or an enemies_table.py id). elites: added when ominous
  loot       [(item, min, max, weight)]: chests, vault and boss all draw from it
  prize      item the vault always gives (the trophy)
  boss       a mob id, or waves [[(mob, count)], ...]: a war drum in the middle fights it ("hall": not used)
  event      instead of boss: the id of an events_table.py block
  theme      a rooms.THEMES name (default "stone"; "hall" is always "trial")
  optional   traps: [trigger ids] set on the floor (not "tunnel" or "hall"), or [(trigger id, x, y, z)] laid anywhere (gates,
             wires, gongs); total 6 / at_once 2 (spawner waves), about, icon, biomes, spacing 40, separation, weight ("hall", 20),
             heights (tunnel, (-30, 20)), own_map (default True: off the Field Maps), group, tree
Example:
  {"id": "ash_camp", "name": "Ash Camp", "piece": "camp", "theme": "blackstone", "boss": "husk",
   "mobs": [("zombie", 3), ("husk", 2), ("skeleton", 2)], "prize": "createevenmorerecipes:war_crate",
   "loot": [("minecraft:emerald", 2, 8, 5), ("minecraft:golden_apple", 1, 1, 1)]},
"""
import zlib

from rooms import theme_of

SURFACE = ["#minecraft:is_forest", "#minecraft:is_taiga", "#minecraft:is_savanna", "#minecraft:is_hill", "minecraft:plains",
           "minecraft:meadow", "minecraft:snowy_plains", "#minecraft:is_badlands", "minecraft:desert"]
M = "createevenmorerecipes:"
ICONS = {"pass": "cobblestone_wall", "keep": "red_banner", "hamlet": "hay_block", "camp": "campfire", "gatehouse": "crying_obsidian", "crater": "amethyst_block", "tower": "stone_bricks",
         "tunnel": "lantern", "arena": "iron_sword", "wreck": "campfire", "airfield": "gray_concrete", "mast": "lightning_rod", "flagship": "red_wool"}
SIZES = {"pass": (25, 14, 33), "keep": (33, 16, 33), "hamlet": (29, 14, 29), "camp": (29, 14, 29), "gatehouse": (21, 14, 17), "crater": (21, 10, 21), "tower": (15, 26, 15),
         "tunnel": (45, 10, 21), "arena": (27, 10, 27), "hall": (17, 8, 17), "wreck": (29, 14, 29), "airfield": (45, 18, 31), "mast": (25, 26, 25), "flagship": (45, 27, 31)}
KEYS = {"id", "name", "piece", "mobs", "elites", "loot", "prize", "boss", "event", "theme", "total", "at_once", "about", "icon",
        "biomes", "spacing", "separation", "weight", "heights", "own_map", "group", "tree", "traps"}


def heart(b, p, x, y, z):
    """The boss drum or the event block of a piece."""
    if p.get("event"):
        b.put(x, y, z, M + p["event"])
    elif p.get("boss"):
        b.drum(x, y, z, p["id"])


def camp(b, p, t):
    n = p["id"]
    b.yard(0, 0, 29, 29, air=12)
    for a, z in (((1, 1), (27, 1)), ((1, 1), (1, 27)), ((27, 1), (27, 27)), ((1, 27), (11, 27)), ((17, 27), (27, 27))):
        b.wall_run(a, z, 3, t)
    for x, z in ((3, 3), (21, 3), (3, 19), (21, 19)):
        b.tent(x, z)
        b.chest(x + 2, 2, z + 1, "south", n)
    b.tower(11, 3, 7, 6, t)
    b.put(14, 2, 15, "campfire[facing=north,lit=true,signal_fire=false,waterlogged=false]")
    b.spawner(7, 2, 14, n)
    b.spawner(21, 2, 14, n)
    b.spawner(14, 2, 5, n)
    b.vault(14, 7, 5, "south", n)  # on the watchtower roof
    heart(b, p, 14, 2, 20)


def tower(b, p, t):
    n = p["id"]
    floors = []
    for i in range(3):
        r = b.room(1, 1, 13, 13, h=7, theme=t, y=i * 7, doors="s" if i == 0 else "")
        r.lights()
        floors.append(r)
    for i, r in enumerate(floors[:2]):
        x, facing = (r.x1 + 1, "east") if i % 2 == 0 else (r.x2 - 1, "west")
        b.ladder(x, r.cz, r.feet, r.feet + 6, facing)
    floors[0].spawner(n, -3, -3).chest(n, "ne")
    floors[1].pillars(3).spawner(n, 3, -3).spawner(n, -3, 3).chest(n, "sw")
    floors[2].vault(n, "n").chest(n, "se")
    heart(b, p, floors[2].cx, floors[2].feet, floors[2].cz)
    for x in range(1, 14, 2):
        for z in (1, 13):
            b.put(x, 21, z, t["wall"])
            b.put(z, 21, x, t["wall"])


def tunnel(b, p, t):
    n = p["id"]
    b.fill((0, 0, 0), (44, 9, 20), "stone|cobblestone|andesite")
    b.corridor(0, 8, 35, theme=t)
    for x, z, door, corner in ((8, 0, "s", "nw"), (20, 12, "n", "sw")):
        r = b.room(x, z, 9, 9, theme=t, doors=door)
        r.lights().spawner(n).chest(n, corner)
    end = b.room(32, 4, 13, 13, h=8, theme=t, doors="w")
    end.pillars(3).lights().vault(n, "e").chest(n, "ne")
    if not (p.get("boss") or p.get("event")):
        end.spawner(n)
    heart(b, p, end.cx, end.feet, end.cz)


def arena(b, p, t):
    n = p["id"]
    b.arena(13, 13, 12, theme=t, h=7)
    for y in range(2, 5):
        for x in (12, 13, 14):
            b.put(x, y, 25, "air")
    for x, z in ((7, 7), (19, 7), (7, 19), (19, 19)):
        b.column(x, z, 2, 6, t["pillar"])
        b.put(x, 7, z, "lantern[hanging=false]")
    b.spawner(6, 2, 13, n)
    b.spawner(20, 2, 13, n)
    b.chest(13, 2, 2, "south", n)
    b.vault(13, 2, 3, "south", n)
    heart(b, p, 13, 2, 13)


def hall(b, p, t):
    n = p["id"]
    r = b.room(0, 0, 17, 17, h=8, theme="trial")
    b.entrance(r)
    r.pillars(4).lights().spawner(n, -4, 2).spawner(n, 4, 2).vault(n, "s").chest(n, "sw")
    heart(b, p, r.cx, r.feet, r.cz)


def house(b, x, z, t):
    r = b.room(x, z, 7, 7, theme=t, doors="s")  # tall: waves must not land on the roofs
    r.lights()
    return r


def hamlet(b, p, t):
    """Three cottages round a well, a banner and the event in the square."""
    n = p["id"]
    b.yard(0, 0, 29, 29, air=10, ground="grass_block")
    b.fill((12, 1, 6), (16, 1, 28), "dirt_path")
    b.fill((6, 1, 13), (22, 1, 16), "dirt_path")
    west, east, north = house(b, 3, 6, t), house(b, 19, 6, t), house(b, 11, 2, t)
    west.chest(n, "nw")
    east.chest(n, "ne")
    north.vault(n, "n")
    b.fill((5, 1, 19), (9, 1, 23), t["wall"])
    b.fill((6, 1, 20), (8, 1, 22), "water")
    for x, z in ((5, 19), (9, 19), (5, 23), (9, 23)):
        b.column(x, z, 2, 4, "oak_fence")
    b.fill((5, 5, 19), (9, 5, 23), "spruce_slab")
    for x, z in ((20, 20), (21, 20), (22, 21)):
        b.put(x, 2, z, "hay_block[axis=y]")
    b.put(14, 2, 12, "red_banner[rotation=0]")
    b.tent(18, 19)
    b.spawner(4, 2, 16, n)
    b.spawner(24, 2, 16, n)
    heart(b, p, 14, 2, 18)


def gatehouse(b, p, t):
    """A walled gate court: two towers, an arch over the middle where the event block stands."""
    n = p["id"]
    b.yard(0, 0, 21, 17, air=12)
    b.fill((1, 1, 1), (19, 1, 15), t["floor"])
    for x in (1, 15):
        b.tower(x, 6, 5, 8, t)
        for y in (2, 3, 4):
            b.put(x + 2, y, 10, "air")
    b.wall_run((6, 9), (8, 9), 6, t)
    b.wall_run((12, 9), (14, 9), 6, t)
    b.fill((9, 6, 9), (11, 7, 9), t["wall"])
    for x in (8, 12):
        b.put(x, 8, 9, "lantern[hanging=false]")
        b.column(x, 10, 2, 4, t["pillar"])
    b.spawner(4, 2, 3, n)
    b.spawner(16, 2, 3, n)
    b.chest(3, 2, 8, "south", n)
    b.vault(17, 2, 8, "south", n)
    heart(b, p, 10, 2, 9)


def crater(b, p, t):
    """A scorched ring around the event block, with crystal spikes."""
    n = p["id"]
    _scorch(b, 10, 10, 10)
    for x, z, h in ((5, 5, 4), (15, 4, 3), (16, 15, 5), (4, 14, 3), (10, 3, 2), (10, 17, 3)):
        b.column(x, z, 2, 1 + h, "crying_obsidian")
        b.put(x, 2 + h, z, "amethyst_cluster[facing=up,waterlogged=false]")
    b.spawner(4, 2, 10, n)
    b.chest(16, 2, 10, "west", n)
    heart(b, p, 10, 2, 10)


def _scorch(b, cx, cz, radius):
    for x in range(cx - radius, cx + radius + 1):
        for z in range(cz - radius, cz + radius + 1):
            d = ((x - cx) ** 2 + (z - cz) ** 2) ** 0.5
            if d <= radius + 0.5:
                b.put(x, 0, z, "blackstone|soul_soil|coarse_dirt")
                b.put(x, 1, z, "soul_soil|blackstone|gravel|coarse_dirt" if d > 3 else "crying_obsidian|blackstone")
                b.column(x, z, 2, 9, "air")


def pass_road(b, p, t):
    """A road between two rock walls, barred by a palisade with towers at the gap; the event or boss stands in the open."""
    n = p["id"]
    b.yard(0, 0, 25, 33, air=12, ground="coarse_dirt|gravel")
    b.fill((10, 1, 0), (14, 1, 32), "dirt_path")
    for x in range(4):
        for z in range(33):
            for side in (x, 24 - x):
                b.column(side, z, 2, 9 - 2 * x + zlib.crc32(b"%d,%d" % (side, z)) % 3, "stone|cobblestone|andesite")
    b.wall_run((4, 24), (8, 24), 4, t)
    b.wall_run((16, 24), (20, 24), 4, t)
    for x in (4, 16):
        b.tower(x, 18, 5, 7, t)
        b.chest(x + 2, 2, 20, "south", n)
    b.vault(6, 2, 19, "south", n)
    b.spawner(7, 2, 8, n)
    b.spawner(17, 2, 8, n)
    heart(b, p, 12, 2, 12)


def keep(b, p, t):
    """A walled court with four corner towers, a gate to the south and a dais with a throne to the north."""
    n = p["id"]
    b.yard(0, 0, 33, 33, air=14, ground="coarse_dirt|gravel")
    b.fill((1, 1, 1), (31, 1, 31), t["floor"])
    for a, z in (((1, 1), (31, 1)), ((1, 1), (1, 31)), ((31, 1), (31, 31)), ((1, 31), (13, 31)), ((19, 31), (31, 31))):
        b.wall_run(a, z, 6, t)
    for x, z in ((1, 1), (25, 1), (1, 25), (25, 25)):
        b.tower(x, z, 7, 9, t)
        if z > 16:  # a tower's door is on its south face: turn it into the court
            for y in range(2, 5):
                b.put(x + 3, y, z + 6, t["wall"])
                b.put(x + 3, y, z, "air")
        b.chest(x + 3, 2, z + 3, "south", n)
    b.fill((11, 2, 2), (21, 2, 6), t["wall"])
    for x in (12, 20):
        b.column(x, 4, 3, 7, t["pillar"])
        b.put(x, 8, 4, "lantern[hanging=false]")
    b.put(16, 3, 3, "gold_block")
    b.put(15, 3, 3, "red_banner[rotation=0]")
    b.put(17, 3, 3, "red_banner[rotation=0]")
    b.vault(16, 3, 5, "south", n)
    for x, z in ((8, 10), (24, 10), (8, 22), (24, 22)):
        b.column(x, z, 2, 4, t["pillar"])
        b.put(x, 5, z, "lantern[hanging=false]")
    b.spawner(5, 2, 16, n)
    b.spawner(27, 2, 16, n)
    heart(b, p, 16, 2, 17)


def wreck(b, p, t):
    """A downed airship: the broken gondola in a scorched furrow, the ribs of its envelope behind, torn cloth about."""
    n = p["id"]
    b.yard(0, 0, 29, 29, ground="coarse_dirt|gravel|soul_soil", air=12)
    _scorch(b, 14, 14, 9)
    b.hull(4, 11, 21, beam=7, plank="spruce_planks|dark_oak_planks", height=4, keep=0.75)
    for x in (6, 11, 16, 21):  # the envelope's ribs, each leaning its own way
        h = 5 + (x // 5) % 3
        for z in (4, 9):
            b.column(x, z, 2, 1 + h - (z == 9) * 2, "iron_bars[east=false,north=false,south=false,waterlogged=false,west=false]")
        for z in range(4, 8):
            b.put(x, 1 + h, z, "white_wool|light_gray_wool|red_wool|air")
    for x, z in ((3, 6), (9, 2), (18, 3), (24, 7), (25, 20), (5, 22), (12, 25), (20, 23)):
        b.put(x, 2, z, "white_wool|light_gray_wool")
    for x, z in ((8, 8), (22, 19), (3, 17)):
        b.put(x, 2, z, "campfire[facing=north,lit=true,signal_fire=true,waterlogged=false]")
    b.spawner(7, 2, 20, n)
    b.spawner(21, 2, 7, n)
    b.spawner(12, 4, 14, n)
    b.chest(9, 3, 14, "east", n)
    b.chest(19, 3, 14, "west", n)
    b.vault(22, 3, 14, "west", n)
    heart(b, p, 14, 2, 23)


def airfield(b, p, t):
    """A runway between two open hangars and a control tower, sandbags round the edge."""
    n = p["id"]
    bags = M + "sandbags"
    b.yard(0, 0, 45, 31, air=12)
    b.fill((1, 1, 17), (43, 1, 23), "gray_concrete|gray_concrete|light_gray_concrete")
    for x in range(3, 43, 6):
        b.fill((x, 1, 20), (x + 2, 1, 20), "white_concrete")
    for x0 in (3, 18):  # the hangars, open to the runway
        b.fill((x0, 2, 3), (x0 + 11, 6, 3), t["wall"])
        for x in (x0, x0 + 11):
            b.fill((x, 2, 3), (x, 6, 11), t["wall"])
        b.fill((x0, 7, 3), (x0 + 11, 7, 11), "spruce_planks|dark_oak_planks")
        b.fill((x0 + 2, 8, 3), (x0 + 9, 8, 11), "spruce_planks|dark_oak_planks")
        for x in (x0 + 2, x0 + 9):
            b.put(x, 6, 7, "lantern[hanging=true]")
        b.chest(x0 + 1, 2, 4, "south", n)
        b.put(x0 + 9, 2, 4, "barrel[facing=up,open=false]")
        b.put(x0 + 10, 2, 4, "barrel[facing=up,open=false]")
        b.spawner(x0 + 5, 2, 6, n)
    for x in (34, 40):  # the control tower: four legs, a glass room on top
        for z in (3, 9):
            b.column(x, z, 2, 8, t["pillar"])
    b.fill((34, 9, 3), (40, 9, 9), t["floor"])
    b.walls((34, 10, 3), (40, 11, 9), "glass")
    b.fill((34, 12, 3), (40, 12, 9), t["floor"])
    b.column(37, 6, 13, 15, "lightning_rod[facing=up,powered=false,waterlogged=false]")
    b.put(37, 8, 6, "lantern[hanging=true]")
    b.vault(37, 2, 4, "south", n)
    b.chest(38, 2, 4, "south", n)
    for x in range(1, 44):
        for z in (1, 29):
            if x % 7 > 1:
                b.put(x, 2, z, bags)
    for x, z in ((5, 26), (39, 26)):
        b.put(x, 2, z, "campfire[facing=north,lit=true,signal_fire=true,waterlogged=false]")
    b.spawner(8, 2, 26, n)
    b.spawner(36, 2, 14, n)
    heart(b, p, 22, 2, 20)


def flagship(b, p, t):
    """The airfield with the flagship's own mooring mast, its banners and blinking runway lamps."""
    airfield(b, p, t)
    for x in range(3, 43, 4):
        for z in (16, 24):
            b.put(x, 1, z, M + "runway_lamp")
    b.column(42, 26, 2, 22, "iron_block")
    for x, z in ((41, 25), (43, 25), (41, 27), (43, 27)):
        b.column(x, z, 2, 14, "iron_bars[east=false,north=false,south=false,waterlogged=false,west=false]")
    b.fill((40, 16, 24), (44, 16, 28), "spruce_slab[type=bottom,waterlogged=false]")
    b.put(42, 16, 26, "iron_block")
    b.column(42, 26, 23, 25, "lightning_rod[facing=up,powered=false,waterlogged=false]")
    for x in (4, 13, 19, 28):
        b.put(x, 6, 11, M + "legion_air_banner[facing=south]")
    for x, z in ((2, 14), (31, 14)):
        b.put(x, 2, z, M + "windsock[facing=south]")


def mast(b, p, t):
    """A tall mooring mast with a gantry, a crew hut and sandbagged ground for the event at its foot."""
    n = p["id"]
    bags = M + "sandbags"
    b.yard(0, 0, 25, 25, air=22)
    for x, z in ((11, 11), (13, 11), (11, 13), (13, 13)):
        b.column(x, z, 2, 15, "iron_bars[east=false,north=false,south=false,waterlogged=false,west=false]")
    b.column(12, 12, 2, 19, "iron_block")
    for y in (8, 15):
        b.fill((9, y, 9), (15, y, 15), "spruce_slab[type=bottom,waterlogged=false]")
        b.put(12, y, 12, "iron_block")
    b.column(12, 12, 20, 22, "lightning_rod[facing=up,powered=false,waterlogged=false]")
    b.put(12, 16, 9, "lantern[hanging=false]")
    r = b.room(1, 1, 8, 8, theme=t, doors="s")
    r.lights().chest(n, "nw").vault(n, "n")
    for x in range(3, 22):
        if x % 6 > 1:
            b.put(x, 2, 22, bags)
            b.put(22, 2, x, bags)
    b.chest(21, 2, 3, "south", n)
    b.spawner(4, 2, 18, n)
    b.spawner(20, 2, 8, n)
    heart(b, p, 12, 2, 18)


# where "traps" go, per piece (block on the floor)
TRAP_SPOTS = {"camp": ((9, 9), (19, 9), (9, 19), (19, 19), (14, 25), (14, 11)), "tower": ((5, 8), (9, 6), (7, 10)),
              "gatehouse": ((9, 4), (11, 5), (10, 2)), "crater": ((8, 6), (13, 13), (7, 13)), "arena": ((10, 10), (16, 16))}


PIECES = {"pass": pass_road, "keep": keep, "hamlet": hamlet, "gatehouse": gatehouse, "crater": crater, "camp": camp, "tower": tower, "tunnel": tunnel, "arena": arena,
          "hall": hall, "wreck": wreck,
          "airfield": airfield, "mast": mast, "flagship": flagship}


def expand(prefabs, tables):
    """Adds each prefab to the tables of structures_table.py (its globals)."""
    for p in prefabs:
        uid, piece = p.get("id"), p.get("piece")
        if set(p) - KEYS or piece not in PIECES or any(k not in p for k in ("id", "name", "mobs", "loot")) \
                or (p.get("boss") and p.get("event")):
            raise SystemExit("PREFABS %s: piece is %s; needs id, name, mobs, loot; boss or event, not both; takes %s"
                             % (uid, "/".join(PIECES), ", ".join(sorted(KEYS))))
        if any(uid in tables[t] for t in ("LOADOUTS", "CHESTS", "VAULTS", "ARENAS")):
            raise SystemExit("PREFABS %s: the id is taken by a loadout, chest, vault or arena" % uid)
        mobs, loot = list(p["mobs"]), list(p["loot"])
        tables["LOADOUTS"][uid] = {"normal": mobs, "ominous": mobs + list(p.get("elites", [])),
                                   "total": p.get("total", 6), "at_once": p.get("at_once", 2)}
        tables["CHESTS"][uid] = (4, loot)
        tables["VAULTS"][uid] = (5, loot, p["prize"]) if p.get("prize") else (5, loot)
        boss = p.get("boss")
        if boss:
            tables["ARENAS"][uid] = {"waves": [[(boss, 1)]] if isinstance(boss, str) else boss, "reward": (6, loot), "per_player": True}
        t = theme_of(p.get("theme", "stone"))

        def build(b, p=p, t=t, piece=piece):
            PIECES[piece](b, p, t)
            traps = p.get("traps", [])
            spots = TRAP_SPOTS.get(piece, ()) if traps and isinstance(traps[0], str) else ()
            for i, (x, z) in enumerate(spots):
                b.trigger(x, 2, z, traps[i % len(traps)])
            for block, x, y, z in (() if spots else traps):
                b.trigger(x, y, z, block)

        if piece == "hall":
            tables["TRIAL_ROOMS"].append({"id": uid, "size": SIZES[piece], "weight": p.get("weight", 20), "build": build, "prefab": p})
            continue
        under = piece == "tunnel"
        spacing = p.get("spacing", 40)
        entry = {"id": uid, "name": p["name"], "about": p.get("about", "Find the " + p["name"]), "icon": p.get("icon", ICONS[piece]),
                 "where": "underground" if under else "surface", "size": SIZES[piece], "spacing": spacing,
                 "separation": p.get("separation", spacing // 2), "salt": zlib.crc32(uid.encode()) % 2000000000,
                 "biomes": p.get("biomes", SURFACE), "build": build, "own_map": p.get("own_map", True), "prefab": p}
        if under:
            entry["heights"] = p.get("heights", (-30, 20))
        else:
            entry["depth"] = 1
        for key in ("group", "tree"):
            if key in p:
                entry[key] = p[key]
        tables["STRUCTURES"].append(entry)

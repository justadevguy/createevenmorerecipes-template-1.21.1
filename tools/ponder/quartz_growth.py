"""Ponder structures of the Quartz update, group 1: growth and heat / light (read by tools/gen_ponder_structures.py).

Scenes: quartz/ponder/scenes/QuartzGrowthScenes. Every structure name starts with `quartz_growth_`, so the files are
`ponder/quartz_growth_<name>.nbt`. Each holds the finished build; the scene shows it piece by piece and sets what
Ponder cannot run (heat, light, temperature, machine state, redstone) by hand.
"""

from gen_ponder_structures import Structure, motor, ours, pipe, shaft, tank


def _drive_stack(s):
    """A shaft on top of the chamber at (2, 2, 2) and a motor above it pushing down (the chamber is turned from above)."""
    s.put(2, 3, 2, "create:shaft", axis="y")
    motor(s, 2, 4, 2, "down")


def _side_tank(s):
    """A casing pillar at x = 4 with a tank on it, piped to the machine at x = 2, y = 2."""
    s.put(4, 1, 2, "create:andesite_casing")
    tank(s, 4, 2, 2)
    pipe(s, 3, 2, 2, "west", "east")


def budding():
    """A Budding Smoky Quartz block with a small bud on four faces (the scene grows them, and mines the top one)."""
    s = Structure("quartz_growth_budding", 5, 4, 5)
    s.put(2, 1, 2, ours("budding_smoky_quartz"))
    for pos, facing in (((2, 2, 2), "up"), ((3, 1, 2), "east"), ((1, 1, 2), "west"), ((2, 1, 1), "north")):
        s.put(*pos, ours("small_smoky_quartz_bud"), facing=facing, waterlogged=False)
    return s


def chamber():
    """A Blaze Burner under a Crystal Growth Chamber, a shaft and a motor on top, a pillar-mounted tank piped in."""
    s = Structure("quartz_growth_chamber", 5, 5, 5)
    s.put(2, 1, 2, "create:blaze_burner", facing="south", blaze="kindled")
    s.put(2, 2, 2, ours("crystal_growth_chamber"))
    _drive_stack(s)
    _side_tank(s)
    return s


def compressed():
    """An Ultra Extreme Blaze Burner under a Compressed chamber, driven from above, a tank piped in."""
    s = Structure("quartz_growth_compressed", 5, 5, 5)
    s.put(2, 1, 2, ours("extreme_blaze_burner"), facing="south", blaze="seething", ultra=True)
    s.put(2, 2, 2, ours("compressed_crystal_growth_chamber"))
    _drive_stack(s)
    _side_tank(s)
    return s


def parallel():
    """A Parallel chamber row along X: the master in the middle (shaft and motor on top), a lane each side, a Blaze
    Burner under each of the three."""
    s = Structure("quartz_growth_parallel", 5, 5, 5)
    for x in (1, 2, 3):
        s.put(x, 1, 2, "create:blaze_burner", facing="south", blaze="kindled")
    s.put(1, 2, 2, ours("parallel_crystal_growth_chamber_lane"), axis="x", positive=False)
    s.put(2, 2, 2, ours("parallel_crystal_growth_chamber"), axis="x")
    s.put(3, 2, 2, ours("parallel_crystal_growth_chamber_lane"), axis="x", positive=True)
    _drive_stack(s)
    return s


def tuning():
    """A Seed Oil Press on a motor set into the base plate with a pipe and tank east of it, a lever on its north
    face, and a Comparator (reading the press) with a lamp on its south face."""
    s = Structure("quartz_growth_tuning", 5, 3, 5)
    motor(s, 2, 0, 2, "up")
    s.put(2, 1, 2, ours("seed_oil_press"))
    pipe(s, 3, 1, 2, "west", "east")
    tank(s, 4, 1, 2)
    s.put(2, 1, 1, "minecraft:lever", face="floor", facing="north", powered=False)
    # A comparator's facing points at the block it reads (its input side): north is the press.
    s.put(2, 1, 3, "minecraft:comparator", facing="north", mode="compare", powered=False)
    s.put(2, 1, 4, "minecraft:redstone_lamp", lit=False)
    return s


def fan_boosters():
    """Two Encased Fans blowing east from motors (x = 0, 1): a Bulk Growing row at z = 1 (sapling in the current with
    a Verdant Quartz Block on it) and a Bulk Freezing row at z = 5 (powder snow with a Frost Quartz Block on it), two
    depots set into the floor behind each catalyst."""
    s = Structure("quartz_growth_fan_boosters", 9, 3, 9)
    for z, catalyst, props, booster in ((1, "minecraft:oak_sapling", {"stage": 0}, "verdant_quartz_block"),
                                        (5, "minecraft:powder_snow", {}, "frost_quartz_block")):
        motor(s, 0, 1, z, "east")
        s.put(1, 1, z, "create:encased_fan", facing="east")
        s.put(3, 1, z, catalyst, **props)
        s.put(3, 2, z, ours(booster))
        s.put(4, 0, z, "create:depot")
        s.put(5, 0, z, "create:depot")
    return s


def heat_sight_glass():
    """A Blaze Burner with a Heat Sight Glass on its east face, a Comparator reading the glass and a lamp; a Basin
    on the burner with a second glass on its east face (the scene shows the Basin late)."""
    s = Structure("quartz_growth_heat_sight_glass", 7, 4, 7)
    s.put(2, 1, 3, "create:blaze_burner", facing="south", blaze="none")
    s.put(3, 1, 3, ours("heat_sight_glass"), facing="east", heat=0)
    # The comparator reads the block it faces (west: the glass) and outputs east into the lamp.
    s.put(4, 1, 3, "minecraft:comparator", facing="west", mode="compare", powered=False)
    s.put(5, 1, 3, "minecraft:redstone_lamp", lit=False)
    s.put(2, 2, 3, "create:basin")
    s.put(3, 2, 3, ours("heat_sight_glass"), facing="east", heat=0)
    return s


def thermocouple():
    """A Hot Blast Stove with a Thermocouple on its east face (looking west at it), a shaft out of the Thermocouple's
    back and a Mechanical Drill on it, facing a stone."""
    s = Structure("quartz_growth_thermocouple", 7, 3, 7)
    s.put(2, 1, 3, ours("hot_blast_stove"), facing="north", lit=False)
    s.put(3, 1, 3, ours("thermocouple"), facing="west")
    shaft(s, 4, 1, 3)
    s.put(5, 1, 3, "create:mechanical_drill", facing="east")
    s.put(6, 1, 3, "minecraft:stone")
    return s


def photocell():
    """A Photocell lying on the base plate (sensor up) with a redstone lamp beside it."""
    s = Structure("quartz_growth_photocell", 5, 3, 5)
    s.put(2, 1, 2, ours("photocell"), facing="up")
    s.put(3, 1, 2, "minecraft:redstone_lamp", lit=False)
    return s


def solar_concentrator():
    """A Solar Concentrator under a Basin and a Mixer (motor beside it), as the Coke Firebox scene builds it."""
    s = Structure("quartz_growth_solar_concentrator", 5, 5, 5)
    s.put(2, 1, 2, ours("solar_concentrator"), blaze="none")
    s.put(2, 2, 2, "create:basin")
    s.put(2, 4, 2, "create:mechanical_mixer", axis="x")
    motor(s, 3, 4, 2, "west")
    return s


def solar_tower():
    """A Solar Receiver on a two-block casing pillar at the middle of the plate with a Basin on top, and eight
    Heliostats on the ground around it (all within 16 blocks, all lower than the receiver)."""
    s = Structure("quartz_growth_solar_tower", 9, 6, 9)
    s.put(4, 1, 4, "create:andesite_casing")
    s.put(4, 2, 4, "create:andesite_casing")
    s.put(4, 3, 4, ours("solar_receiver"), blaze="none")
    s.put(4, 4, 4, "create:basin")
    for pos in ((1, 1, 4), (7, 1, 4), (4, 1, 1), (4, 1, 7), (2, 1, 2), (6, 1, 2), (2, 1, 6), (6, 1, 6)):
        s.put(*pos, ours("heliostat"))
    return s


STRUCTURES = [budding, chamber, compressed, parallel, tuning, fan_boosters, heat_sight_glass, thermocouple,
              photocell, solar_concentrator, solar_tower]

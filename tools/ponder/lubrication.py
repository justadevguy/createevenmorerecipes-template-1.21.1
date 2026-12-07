"""Ponder structures of the Lubrication update (read by tools/gen_ponder_structures.py).

Scenes: lubrication/ponder/scenes/LubricationScenes. Every scene shows its finished build piece by piece; the oil
level, the oiled state and the held grease are set by the scene (Ponder runs no server logic).
"""

from gen_ponder_structures import Structure, motor, ours, pipe, shaft, tank


def drip_oiler():
    """A Millstone on a motor set into the base plate, a Drip Oiler on its east face (facing east, away from the
    machine). Oil comes in from a tank north-east through a pipe at the oiler's cup; Spent Oil leaves on its south
    face through a pipe into a second tank."""
    s = Structure("lubrication/drip_oiler", 5, 3, 5)
    motor(s, 2, 0, 2, "up")
    s.put(2, 1, 2, "create:millstone")
    s.put(3, 1, 2, ours("drip_oiler"), facing="east")
    pipe(s, 4, 1, 2, "west", "north")
    tank(s, 4, 1, 1)
    pipe(s, 3, 1, 3, "north", "south")
    tank(s, 3, 1, 4)
    return s


def compressed_drip_oiler():
    """A Compressed Drip Oiler with a Millstone (west), a Drill (north) and a Saw (east) touching it. Oil comes in
    through a pipe on top from a tank over the Drill; Spent Oil leaves south through a pipe into a tank."""
    s = Structure("lubrication/compressed_drip_oiler", 5, 3, 5)
    s.put(2, 1, 2, ours("compressed_drip_oiler"))
    # Millstone on the west, driven from below.
    motor(s, 1, 0, 2, "up")
    s.put(1, 1, 2, "create:millstone")
    # Drill on the north, facing west into a stone, driven from the east.
    s.put(2, 1, 1, "create:mechanical_drill", facing="west")
    motor(s, 3, 1, 1, "west")
    s.put(1, 1, 1, "minecraft:stone")
    # Saw on the east facing up, driven along Z from the south.
    s.put(3, 1, 2, "create:mechanical_saw", facing="up", axis_along_first=False)
    motor(s, 3, 1, 3, "north")
    # Oil in: pipe on top, tank over the Drill. Spent Oil out: pipe south, tank beyond it.
    pipe(s, 2, 2, 2, "down", "north")
    tank(s, 2, 2, 1)
    pipe(s, 2, 1, 3, "north", "south")
    tank(s, 2, 1, 4)
    return s


def oil_can_grease():
    """A Mechanical Press over a Depot (casing pillar and motor behind it, as in the Frontier scenes) and a Deployer
    on its east side, facing west, driven by a motor on its own pillar. The scene fills the Deployer's hand. A tank in
    the corner shows how a can is refilled."""
    s = Structure("lubrication/oil_can_grease", 5, 4, 5)
    s.put(2, 1, 2, "create:depot")
    for x in (2, 3):
        s.put(x, 1, 3, "create:andesite_casing")
        s.put(x, 2, 3, "create:andesite_casing")
    motor(s, 2, 3, 3, "north")
    s.put(2, 3, 2, "create:mechanical_press", facing="north")
    motor(s, 3, 3, 3, "north")
    s.put(3, 3, 2, "create:deployer", facing="west", axis_along_first=False)
    tank(s, 4, 1, 1)
    return s


def central_lubricator():
    """One shaft line along X (z = 3): motor, shaft, Central Lubricator, Deployer, Saw, Drill, stone. Oil comes in
    from a tank south of the Lubricator, Spent Oil leaves to a tank north of it."""
    s = Structure("lubrication/central_lubricator", 7, 3, 7)
    motor(s, 6, 1, 3, "west")
    shaft(s, 5, 1, 3)
    s.put(4, 1, 3, ours("central_lubricator"), axis="x", oiled=False)
    s.put(3, 1, 3, "create:deployer", facing="up", axis_along_first=True)
    s.put(2, 1, 3, "create:mechanical_saw", facing="up", axis_along_first=True)
    s.put(1, 1, 3, "create:mechanical_drill", facing="west")
    s.put(0, 1, 3, "minecraft:stone")
    pipe(s, 4, 1, 4, "north", "south")
    tank(s, 4, 1, 5)
    pipe(s, 4, 1, 2, "south", "north")
    tank(s, 4, 1, 1)
    return s


def mounted_oiler():
    """A Mechanical Bearing on a motor, a platform of two planks, a Drill at its end and a Drip Oiler on top of the
    second plank (the scene shows the platform as a moving section)."""
    s = Structure("lubrication/mounted_oiler", 5, 5, 5)
    motor(s, 2, 1, 2, "up")
    s.put(2, 2, 2, "create:mechanical_bearing", facing="up")
    s.put(2, 3, 2, "minecraft:oak_planks")
    s.put(3, 3, 2, "minecraft:oak_planks")
    s.put(4, 3, 2, "create:mechanical_drill", facing="south")
    s.put(3, 4, 2, ours("drip_oiler"), facing="up")
    return s


STRUCTURES = [drip_oiler, compressed_drip_oiler, oil_can_grease, central_lubricator, mounted_oiler]

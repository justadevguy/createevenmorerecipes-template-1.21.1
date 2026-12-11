"""Ponder structures of the Fluid Expansion II chemistry and hydraulics scenes (read by tools/gen_ponder_structures.py).

Scenes: fluids2/ponder/scenes/ChemistryScenes (ids `fluids2/<name>`; the structure is `ponder/fluids2/<name>.nbt`).
States that the real blocks only reach on the server (a run, a cold plate level, a hydraulic network) are set by the
scene, since Ponder runs no server logic. Structure blocks get no neighbour updates, so the arms of the Hydraulic
Lines and of the Neon Tubes are written out here.
"""

from gen_ponder_structures import Structure, burner, motor, ours, pipe, shaft, tank

OPPOSITE = {"west": "east", "east": "west", "north": "south", "south": "north"}
STEP = {"west": (-1, 0), "east": (1, 0), "north": (0, -1), "south": (0, 1)}


def _fed_tank(s, x, y, z, side, length=1):
    """A Create tank `length` pipes away from (x, y, z) towards `side`, on casing when it is above the floor."""
    dx, dz = STEP[side]
    for n in range(1, length + 1):
        pipe(s, x + dx * n, y, z + dz * n, side, OPPOSITE[side])
    tx, tz = x + dx * (length + 1), z + dz * (length + 1)
    for cy in range(1, y):
        s.put(tx, cy, tz, "create:andesite_casing")
    tank(s, tx, y, tz)


def _line(s, x, y, z, *links):
    """A Hydraulic Line with `link` on the named sides and `none` on the others."""
    props = {d: ("link" if d in links else "none") for d in ("north", "east", "south", "west", "up", "down")}
    s.put(x, y, z, ours("hydraulic_line"), **props)


def nitrator_cold():
    """A Nitrator (3, 1, 3) with a motor on its top shaft, a Cold Plate (4, 1, 3) east of it fed from a tank at
    (6, 1, 3), and three input tanks: west (1, 1, 3), north (3, 1, 1) and south (3, 1, 5)."""
    s = Structure("fluids2/nitrator_cold", 8, 4, 7)
    s.put(3, 1, 3, ours("nitrator"))
    motor(s, 3, 2, 3, "down")
    s.put(4, 1, 3, ours("cold_plate"), cold="none")
    _fed_tank(s, 4, 1, 3, "east")
    _fed_tank(s, 3, 1, 3, "west")
    _fed_tank(s, 3, 1, 3, "north")
    _fed_tank(s, 3, 1, 3, "south")
    return s


def soul_mending():
    """Left: a Blaze Burner (3, 1, 3) under a Soul Still (3, 2, 3) with a Soul Oil tank east of it at (5, 2, 3).
    Right: a Mending Bath (8, 1, 3) facing south with a Depot in front of it (8, 1, 4) and a Liquid Experience tank
    east of it at (10, 1, 3)."""
    s = Structure("fluids2/soul_mending", 12, 4, 7)
    burner(s, 3, 1, 3, "north")
    s.put(3, 2, 3, ours("soul_still"))
    _fed_tank(s, 3, 2, 3, "east")
    s.put(8, 1, 3, ours("mending_bath"), facing="south")
    s.put(8, 1, 4, "create:depot")
    _fed_tank(s, 8, 1, 3, "east")
    return s


def pharmacy():
    """A Pharmacy Reactor (3, 1, 3) with a motor on its top shaft, one input tank west (1, 1, 3) and one south
    (3, 1, 5)."""
    s = Structure("fluids2/pharmacy", 8, 4, 7)
    s.put(3, 1, 3, ours("pharmacy_reactor"))
    motor(s, 3, 2, 3, "down")
    _fed_tank(s, 3, 1, 3, "west")
    _fed_tank(s, 3, 1, 3, "south")
    return s


def noble_neon():
    """A Cold Plate (3, 1, 3) fed from a tank west, under a Distillation Column base (3, 2, 3) with eight segments
    (levels 1-8, y 3-10), an Argon feed tank south on casing (3, 2, 5), a stair of output tanks east for the levels
    2, 4, 6 (Neon, Krypton, Xenon) and a Cryo Dewar for the returned Argon at level 8, and a row of Neon Tubes at
    z = 1."""
    s = Structure("fluids2/noble_neon", 11, 12, 7)
    s.put(3, 1, 3, ours("cold_plate"), cold="none")
    _fed_tank(s, 3, 1, 3, "west")
    s.put(3, 2, 3, ours("distillation_column"))
    for y in range(3, 11):
        s.put(3, y, 3, ours("distillation_segment"), shape="bottom" if y == 3 else "top" if y == 10 else "middle")
    s.put(3, 1, 5, "create:andesite_casing")
    tank(s, 3, 2, 5)
    pipe(s, 3, 2, 4, "north", "south")
    for level, x in ((2, 5), (4, 6), (6, 7), (8, 8)):
        y = 2 + level
        for px in range(4, x):
            pipe(s, px, y, 3, "west", "east")
        for cy in range(1, y):
            s.put(x, cy, 3, "create:andesite_casing")
        if level == 8:
            s.put(x, y, 3, ours("cryo_dewar"), part="single")
        else:
            tank(s, x, y, 3)
    tubes = ["white", "krypton", "xenon", "red", "blue"]
    for i, name in enumerate(tubes):
        s.put(5 + i, 1, 1, ours(f"neon_tube_{name}"), east=i < len(tubes) - 1, west=i > 0)
    return s


def hydraulic_line():
    """Along z = 3: a Creative Motor (1, 1, 3), a shaft, a Hydraulic Power Unit (3, 1, 3), Lines at (4, 1, 3) and
    (5, 1, 3), a Hydraulic Motor (6, 1, 3) and two shafts. North of the junction an Accumulator (5, 1, 2). South of
    it a Line branch (5, 1, 4), (5, 1, 5), (5, 2, 5), (5, 3, 5) to a Hydrostatic Press (6, 3, 5) over a Depot
    (6, 1, 5)."""
    s = Structure("fluids2/hydraulic_line", 11, 5, 7)
    motor(s, 1, 1, 3, "east")
    shaft(s, 2, 1, 3, "x")
    s.put(3, 1, 3, ours("hydraulic_power_unit"), axis="x")
    _line(s, 4, 1, 3, "west", "east")
    _line(s, 5, 1, 3, "west", "east", "north", "south")
    s.put(6, 1, 3, ours("hydraulic_motor"), axis="x")
    shaft(s, 7, 1, 3, "x")
    shaft(s, 8, 1, 3, "x")
    s.put(5, 1, 2, ours("hydraulic_accumulator"))
    _line(s, 5, 1, 4, "north", "south")
    _line(s, 5, 1, 5, "north", "up")
    _line(s, 5, 2, 5, "down", "up")
    _line(s, 5, 3, 5, "down", "east")
    s.put(6, 1, 5, "create:depot")
    s.put(6, 3, 5, ours("hydrostatic_press"), facing="north")
    return s


STRUCTURES = [nitrator_cold, soul_mending, pharmacy, noble_neon, hydraulic_line]

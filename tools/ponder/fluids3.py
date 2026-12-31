"""Ponder structures of the Fluid Expansion III scenes (read by tools/gen_ponder_structures.py).

Scenes: fluids3/ponder/scenes/ (Fluids3EarthScenes, Fluids3PowerScenes, Fluids3ChemScenes; ids `fluids3/<name>`). Structure
names carry the `fluids3/` folder, so the files are `ponder/fluids3/<name>.nbt`. Every scene shows its finished build
piece by piece, so a structure holds the finished machine; states the real blocks only reach on the server (a fill, a
run, a status) are set by the scene, since Ponder runs no server logic.

Conventions: machine fronts face west or north (towards the default Ponder camera); a Create Mechanical Pump sits in an
east-west pipe line with its Creative Motor on the south side (the layout the Infrastructure scenes use); a generator
has its intake on the front (`facing`) and its shaft on the back.
"""

from gen_ponder_structures import Structure, motor, ours, pipe, shaft, tank


def pump_line(s, x, y, z):
    """A Mechanical Pump facing east at (x, y, z) with its motor on the south side."""
    s.put(x, y, z, "create:mechanical_pump", facing="east")
    motor(s, x, y, z + 1, "north")


def stress_x(s, x, y, z):
    s.put(x, y, z, "create:stressometer", facing="up", axis_along_first=True)


def stress_z(s, x, y, z):
    s.put(x, y, z, "create:stressometer", facing="up", axis_along_first=False)


def steel_pipe(s, x, y, z, *sides):
    props = {d: (d in sides) for d in ("up", "down", "north", "south", "east", "west")}
    s.put(x, y, z, ours("steel_fluid_pipe"), **props)


def steel_tank(s, x, y, z):
    s.put(x, y, z, ours("steel_fluid_tank"), top=True, bottom=True, shape="window")


def ptfe_pipe(s, x, y, z, *sides):
    props = {d: (d in sides) for d in ("up", "down", "north", "south", "east", "west")}
    s.put(x, y, z, ours("ptfe_fluid_pipe"), **props)


def ptfe_tank(s, x, y, z):
    s.put(x, y, z, ours("ptfe_fluid_tank"), top=True, bottom=True, shape="window")


def fed_tank(s, x, y, z, side, length=1):
    """A Create tank `length` pipes away from (x, y, z) towards `side`, on a casing when it is above the plate."""
    dx, dz = {"west": (-1, 0), "east": (1, 0), "north": (0, -1), "south": (0, 1)}[side]
    opposite = {"west": "east", "east": "west", "north": "south", "south": "north"}[side]
    for n in range(1, length + 1):
        pipe(s, x + dx * n, y, z + dz * n, side, opposite)
    tx, tz = x + dx * (length + 1), z + dz * (length + 1)
    if y > 1:
        s.put(tx, y - 1, tz, "create:andesite_casing")
    tank(s, tx, y, tz)


def earth_wells():
    """A Seismic Surveyor (1, 1, 1). Aquifer row (z = 3): a second Aquifer Well (1, 1, 3) beside the first (2, 1, 3), a
    pump (3, 1, 3) with its motor, pipes and a tank (7, 1, 3). Geothermal row (z = 6): well (2, 1, 6), pump (3, 1, 6), pipes,
    tank (7, 1, 6)."""
    s = Structure("fluids3/earth_wells", 9, 4, 9)
    s.put(1, 1, 1, ours("seismic_surveyor"), powered=False)
    s.put(1, 1, 3, ours("aquifer_well"))
    s.put(2, 1, 3, ours("aquifer_well"))
    pump_line(s, 3, 1, 3)
    for x in (4, 5, 6):
        pipe(s, x, 1, 3, "west", "east")
    tank(s, 7, 1, 3)
    s.put(2, 1, 6, ours("geothermal_well"))
    pump_line(s, 3, 1, 6)
    for x in (4, 5, 6):
        pipe(s, x, 1, 6, "west", "east")
    tank(s, 7, 1, 6)
    return s


def water_collectors():
    """Rain row (z = 1): Rain Catcher (1, 1, 1), pump (2, 1, 1) with its motor, pipes, tank (5, 1, 1). Atmospheric Water
    Generator (3, 1, 6) on an east-west shaft from a motor at (1, 1, 6), a Cold Plate (3, 1, 5) fed by a pipe from a tank
    (3, 1, 3), and an output pipe (3, 1, 7) to a tank (3, 1, 8)."""
    s = Structure("fluids3/water_collectors", 9, 5, 9)
    s.put(1, 1, 1, ours("rain_catcher"))
    pump_line(s, 2, 1, 1)
    for x in (3, 4):
        pipe(s, x, 1, 1, "west", "east")
    tank(s, 5, 1, 1)
    motor(s, 1, 1, 6, "east")
    shaft(s, 2, 1, 6, "x")
    s.put(3, 1, 6, ours("atmospheric_water_generator"), facing="east")
    s.put(3, 1, 5, ours("cold_plate"), cold="none")
    pipe(s, 3, 1, 4, "north", "south")
    tank(s, 3, 1, 3)
    pipe(s, 3, 1, 7, "north", "south")
    tank(s, 3, 1, 8)
    return s


def turbines():
    """Hydro row (z = 2): tank (0, 1, 2), pipe, Hydro Turbine (2, 1, 2) facing west, shaft and stressometer to the east, a
    drain pipe (2, 1, 3) to a tank (2, 1, 4). Binary-Cycle row (z = 6): the same with a Binary-Cycle Turbine (2, 1, 6),
    drain pipe (2, 1, 7), tank (2, 1, 8)."""
    s = Structure("fluids3/turbines", 9, 5, 9)
    for z, block in ((2, "hydro_turbine"), (6, "binary_cycle_turbine")):
        tank(s, 0, 1, z)
        pipe(s, 1, 1, z, "west", "east")
        s.put(2, 1, z, ours(block), facing="west", lit=False)
        shaft(s, 3, 1, z, "x")
        stress_x(s, 4, 1, z)
        pipe(s, 2, 1, z + 1, "north", "south")
        tank(s, 2, 1, z + 2)
    return s


def redox_battery():
    """Charger (2, 1, 2) on a shaft from a motor at (0, 1, 2); a feed tank (2, 1, 0) north of it and a Charged tank
    (2, 1, 4) south of it. A pipe (2, 1, 5) leads from that tank into the Discharger (2, 1, 6) facing north; its shaft and
    stressometer go south, and a pipe (3, 1, 6) takes the spent electrolyte to a tank (4, 1, 6)."""
    s = Structure("fluids3/redox_battery", 9, 5, 9)
    motor(s, 0, 1, 2, "east")
    shaft(s, 1, 1, 2, "x")
    s.put(2, 1, 2, ours("redox_charger"), facing="east")
    pipe(s, 2, 1, 1, "north", "south")
    tank(s, 2, 1, 0)
    pipe(s, 2, 1, 3, "north", "south")
    tank(s, 2, 1, 4)
    pipe(s, 2, 1, 5, "north", "south")
    s.put(2, 1, 6, ours("redox_discharger"), facing="north", lit=False)
    shaft(s, 2, 1, 7, "z")
    stress_z(s, 2, 1, 8)
    pipe(s, 3, 1, 6, "west", "east")
    tank(s, 4, 1, 6)
    return s


def heat_pump():
    """Heat Pump (3, 1, 3) on a shaft from a motor at (1, 1, 3), a Basin (3, 2, 3) on top, a source tank (3, 1, 1) with its
    pipe to the north and a pipe line south to a Cold Plate (3, 1, 7)."""
    s = Structure("fluids3/heat_pump", 9, 5, 9)
    motor(s, 1, 1, 3, "east")
    shaft(s, 2, 1, 3, "x")
    s.put(3, 1, 3, ours("heat_pump"), facing="east", blaze="none")
    s.put(3, 2, 3, "create:basin", facing="down")
    pipe(s, 3, 1, 2, "north", "south")
    tank(s, 3, 1, 1)
    for z in (4, 5, 6):
        pipe(s, 3, 1, z, "north", "south")
    s.put(3, 1, 7, ours("cold_plate"), cold="none")
    return s


def titanium_reactor():
    """A Blaze Burner (4, 1, 3) under the Titanium Chemical Reactor (4, 2, 3) with a motor on top, an input tank west
    (x = 1), another north (z = 1) and the output tank east (x = 7), all on casings."""
    s = Structure("fluids3/titanium_reactor", 9, 5, 7)
    s.put(4, 1, 3, "create:blaze_burner", facing="north", blaze="kindled")
    s.put(4, 2, 3, ours("titanium_chemical_reactor"))
    motor(s, 4, 3, 3, "down")
    fed_tank(s, 4, 2, 3, "west", 2)
    fed_tank(s, 4, 2, 3, "north", 1)
    fed_tank(s, 4, 2, 3, "east", 2)
    return s


def ozone_generator():
    """Ozone Generator (3, 1, 3) on a shaft from a motor at (1, 1, 3), a Cold Plate (3, 2, 3) on top, an Oxygen tank
    (3, 1, 1) north and an Ozone tank (3, 1, 5) south, each through one pipe."""
    s = Structure("fluids3/ozone_generator", 9, 5, 9)
    motor(s, 1, 1, 3, "east")
    shaft(s, 2, 1, 3, "x")
    s.put(3, 1, 3, ours("ozone_generator"), facing="east")
    s.put(3, 2, 3, ours("cold_plate"), cold="none")
    pipe(s, 3, 1, 2, "north", "south")
    tank(s, 3, 1, 1)
    pipe(s, 3, 1, 4, "north", "south")
    tank(s, 3, 1, 5)
    return s


def ptfe():
    """Row A (z = 2): Steel tank, three Steel pipes (the middle one is (2, 1, 2)), Steel tank. Row B (z = 6): the same in
    PTFE."""
    s = Structure("fluids3/ptfe", 7, 4, 9)
    steel_tank(s, 0, 1, 2)
    for x in (1, 2, 3):
        steel_pipe(s, x, 1, 2, "west", "east")
    steel_tank(s, 4, 1, 2)
    ptfe_tank(s, 0, 1, 6)
    for x in (1, 2, 3):
        ptfe_pipe(s, x, 1, 6, "west", "east")
    ptfe_tank(s, 4, 1, 6)
    return s


def spa_bath():
    """A Spa Bath (3, 1, 3) with a Create tank (1, 1, 3) and a pipe (2, 1, 3) leading into it."""
    s = Structure("fluids3/spa_bath", 7, 4, 7)
    tank(s, 1, 1, 3)
    pipe(s, 2, 1, 3, "west", "east")
    s.put(3, 1, 3, ours("spa_bath"), fill=0)
    return s


STRUCTURES = [earth_wells, water_collectors, turbines, redox_battery, heat_pump, titanium_reactor, ozone_generator,
              ptfe, spa_bath]

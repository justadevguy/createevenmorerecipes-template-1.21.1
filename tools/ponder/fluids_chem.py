"""Ponder structures of the Fluid Expansion's chemistry scenes (read by tools/gen_ponder_structures.py).

Scenes: fluids/ponder/scenes/ChemScenes, ChemGasScenes (ids `fluids/<name>`). Every structure name starts with
`fluids_chem_`, so the files are `ponder/fluids_chem_<name>.nbt`. Each scene shows its finished build piece by piece;
states that the real blocks only reach on the server (a burn, a run, a fill) are set by the scene, since Ponder runs
no server logic.
"""

from gen_ponder_structures import Structure, burner, motor, ours, pipe, tank


def _fed_tank(s, x, y, z, side, length=1):
    """A Create tank `length` pipes away from (x, y, z) towards `side`, on a casing when it is above the plate."""
    dx, dz = {"west": (-1, 0), "east": (1, 0), "north": (0, -1), "south": (0, 1)}[side]
    opposite = {"west": "east", "east": "west", "north": "south", "south": "north"}[side]
    for n in range(1, length + 1):
        pipe(s, x + dx * n, y, z + dz * n, side, opposite)
    tx, tz = x + dx * (length + 1), z + dz * (length + 1)
    if y > 1:
        s.put(tx, y - 1, tz, "create:andesite_casing")
    tank(s, tx, y, tz)


def sulfur_burner():
    """The Sulfur Burner (3, 1, 3) with a Basin on top, a Molten Sulfur tank west, an Oxygen tank south and a tank for
    the Sulfur Dioxide east."""
    s = Structure("fluids_chem_sulfur_burner", 9, 5, 9)
    s.put(3, 1, 3, ours("sulfur_burner"), blaze="none")
    s.put(3, 2, 3, "create:basin")
    _fed_tank(s, 3, 1, 3, "west")
    _fed_tank(s, 3, 1, 3, "east")
    _fed_tank(s, 3, 1, 3, "south", 2)
    return s


def glass_tank_furnace():
    """A Blaze Burner (3, 1, 3) under the Glass Tank Furnace (3, 2, 3) and a tank east of it on a casing."""
    s = Structure("fluids_chem_glass_tank_furnace", 9, 5, 7)
    burner(s, 3, 1, 3, "north")
    s.put(3, 2, 3, ours("glass_tank_furnace"), lit=False)
    _fed_tank(s, 3, 2, 3, "east")
    return s


def concrete_mixer():
    """A Concrete Mixer (3, 1, 3) on a motor set into the plate, a water tank south, and a pipe line east to a
    Formwork (7, 1, 3)."""
    s = Structure("fluids_chem_concrete_mixer", 11, 4, 7)
    motor(s, 3, 0, 3, "up")
    s.put(3, 1, 3, ours("concrete_mixer"))
    _fed_tank(s, 3, 1, 3, "south")
    for x in (4, 5, 6):
        pipe(s, x, 1, 3, "west", "east")
    s.put(7, 1, 3, ours("formwork"))
    return s


def thermal_store():
    """A three block Molten Salt Thermal Store column at (3, 1..3, 3) with a Glass Tank Furnace on top, a Solar
    Receiver touching its middle block and a tank west of the bottom block."""
    s = Structure("fluids_chem_thermal_store", 9, 6, 7)
    for y, part in ((1, "bottom"), (2, "middle"), (3, "top")):
        s.put(3, y, 3, ours("molten_salt_thermal_store"), part=part, blaze="none")
    s.put(3, 4, 3, ours("glass_tank_furnace"), lit=False)
    s.put(4, 2, 3, ours("solar_receiver"), blaze="none")
    _fed_tank(s, 3, 1, 3, "west")
    return s


def chemical_reactor():
    """A Blaze Burner (4, 1, 3) under the Chemical Reactor (4, 2, 3) with a motor on top, a Sulfur Dioxide tank west
    (x = 1), a water tank north (z = 0) and the output tank east (x = 7), all on casings."""
    s = Structure("fluids_chem_chemical_reactor", 9, 5, 7)
    burner(s, 4, 1, 3, "north")
    s.put(4, 2, 3, ours("chemical_reactor"))
    motor(s, 4, 3, 3, "down")
    _fed_tank(s, 4, 2, 3, "west", 2)
    _fed_tank(s, 4, 2, 3, "north", 1)
    _fed_tank(s, 4, 2, 3, "east", 2)
    return s


def electrolyzer():
    """An Electrolyzer (3, 1, 3) on a motor set into the plate with a Cold Plate above it, an input tank west and three
    output tanks (east, north, south)."""
    s = Structure("fluids_chem_electrolyzer", 9, 4, 7)
    motor(s, 3, 0, 3, "up")
    s.put(3, 1, 3, ours("electrolyzer"))
    s.put(3, 2, 3, ours("cold_plate"), cold="none")
    _fed_tank(s, 3, 1, 3, "west")
    _fed_tank(s, 3, 1, 3, "east")
    _fed_tank(s, 3, 1, 3, "north")
    _fed_tank(s, 3, 1, 3, "south")
    return s


def steam_cracker():
    """A Blaze Burner (3, 1, 3) under the Steam Cracker (3, 2, 3): inputs west and north, outputs east and south."""
    s = Structure("fluids_chem_steam_cracker", 9, 5, 7)
    burner(s, 3, 1, 3, "north")
    s.put(3, 2, 3, ours("steam_cracker"))
    _fed_tank(s, 3, 2, 3, "west")
    _fed_tank(s, 3, 2, 3, "north")
    _fed_tank(s, 3, 2, 3, "east")
    _fed_tank(s, 3, 2, 3, "south")
    return s


def polymerizer():
    """A Blaze Burner (3, 1, 3) under the Polymerizer (3, 2, 3) with a motor on top, an input tank west and north."""
    s = Structure("fluids_chem_polymerizer", 9, 5, 7)
    burner(s, 3, 1, 3, "north")
    s.put(3, 2, 3, ours("polymerizer"))
    motor(s, 3, 3, 3, "down")
    _fed_tank(s, 3, 2, 3, "west")
    _fed_tank(s, 3, 2, 3, "north")
    return s


def gas_storage():
    """Along X: a motor (3, 1, 3) driving an Air Intake (3, 1, 2) whose grate faces north, pipes east to a Gas Compressor
    (7, 1, 2) on a motor set into the plate, pipes on to a 2 x 2 x 2 block of Horton Sphere blocks (10..11, 1..2, 1..2),
    with a branch south to a Gas Cylinder (9, 1, 4)."""
    s = Structure("fluids_chem_gas_storage", 13, 5, 7)
    motor(s, 3, 1, 3, "north")
    s.put(3, 1, 2, ours("air_intake"), facing="north")
    for x in (4, 5, 6):
        pipe(s, x, 1, 2, "west", "east")
    motor(s, 7, 0, 2, "up")
    s.put(7, 1, 2, ours("gas_compressor"))
    pipe(s, 8, 1, 2, "west", "east")
    pipe(s, 9, 1, 2, "west", "east", "south")
    pipe(s, 9, 1, 3, "north", "south")
    s.put(9, 1, 4, ours("gas_cylinder"))
    for y in (1, 2):
        for x in (10, 11):
            for z in (1, 2):
                s.put(x, y, z, ours("horton_sphere"), part="single", column="single", facing="north")
    return s


def loading_arm():
    """A track along X at z = 3 (set into the plate) with three Rail Tanks on it, a Fluid Loading Arm (4, 1..2, 5) facing
    the track and a tank east of it."""
    s = Structure("fluids_chem_loading_arm", 11, 4, 8)
    for x in range(1, 10):
        s.put(x, 0, 3, "create:track", shape="xo", turn=False, waterlogged=False)
    for x in (3, 4, 5):
        s.put(x, 1, 3, ours("rail_tank"), axis="x")
    s.put(4, 1, 5, ours("fluid_loading_arm"), facing="north", part="bottom", mode="load")
    s.put(4, 2, 5, ours("fluid_loading_arm"), facing="north", part="top", mode="load")
    _fed_tank(s, 4, 1, 5, "east", 2)
    return s


def oxy_hydrogen_burner():
    """An Encased Fan (1, 1, 3) with a motor blowing east through the Oxy-Hydrogen Burner (3, 1, 3) onto two depots set
    into the plate (4 and 5), a Basin on the burner, a Dry Hydrogen tank north and a Liquid Oxygen tank south."""
    s = Structure("fluids_chem_oxy_hydrogen_burner", 9, 4, 7)
    motor(s, 0, 1, 3, "east")
    s.put(1, 1, 3, "create:encased_fan", facing="east")
    s.put(3, 1, 3, ours("oxy_hydrogen_burner"), blaze="none", ultra=False)
    s.put(3, 2, 3, "create:basin")
    s.put(4, 0, 3, "create:depot")
    s.put(5, 0, 3, "create:depot")
    _fed_tank(s, 3, 1, 3, "north")
    _fed_tank(s, 3, 1, 3, "south")
    return s


STRUCTURES = [sulfur_burner, glass_tank_furnace, concrete_mixer, thermal_store, chemical_reactor, electrolyzer,
              steam_cracker, polymerizer, gas_storage, loading_arm, oxy_hydrogen_burner]

"""Ponder structures of the Fluid Expansion update, part A (F12a): corrosion, viscosity, cold, oil deposits, Tree Tap,
Fermentation Vat, Evaporation Pan (+ Seawater Intake), Settling Tank, Dip Tank, Vulcanizer, Pyrolysis Retort
(read by tools/gen_ponder_structures.py).

Scenes: fluids/ponder/scenes/Fluid*Scenes. Structure names carry the `fluids/` folder, so the files are
`ponder/fluids/<name>.nbt` (the other Fluid Expansion module, fluids_b, uses names starting `chem_`).
"""

from gen_ponder_structures import Structure, burner, motor, ours, pipe, shaft, tank


def tpipe(s, x, y, z, block, *sides):
    """A tiered pipe of ours (same connection properties as Create's fluid pipe)."""
    props = {d: (d in sides) for d in ("up", "down", "north", "south", "east", "west")}
    s.put(x, y, z, ours(block), **props)


def line(s, x0, x1, y, z, block=None):
    """A straight east-west run of pipes from x0 to x1 inclusive."""
    for x in range(x0, x1 + 1):
        if block is None:
            pipe(s, x, y, z, "west", "east")
        else:
            tpipe(s, x, y, z, block, "west", "east")


def corrosion():
    """Row A (z = 2): tank, three Create copper pipes, tank. Row B (z = 6): the same in Steel pipes. The middle copper
    pipe is (2, 1, 2); a spare tank sits at (2, 1, 4) between the rows."""
    s = Structure("fluids/corrosion", 7, 4, 9)
    tank(s, 0, 1, 2)
    line(s, 1, 3, 1, 2)
    tank(s, 4, 1, 2)
    tank(s, 0, 1, 6)
    line(s, 1, 3, 1, 6, "steel_fluid_pipe")
    tank(s, 4, 1, 6)
    return s


def viscosity():
    """Line W (z = 2): tank, seven Create pipes, tank. Line B (z = 6): the same in Cast Iron pipes with an unlit Pipe
    Heater at x = 4."""
    s = Structure("fluids/viscosity", 11, 4, 9)
    tank(s, 0, 1, 2)
    line(s, 1, 7, 1, 2)
    tank(s, 8, 1, 2)
    tank(s, 0, 1, 6)
    line(s, 1, 7, 1, 6, "cast_iron_fluid_pipe")
    s.put(4, 1, 6, ours("pipe_heater"), axis="x", lit=False)
    tank(s, 8, 1, 6)
    return s


def cold():
    """Left: a Cold Plate (2, 1, 3) fed from a tank on the south through a pipe, a Polymerizer north of it and an
    Electrolyzer east of it, each with a motor on its top shaft. Right: a Distillation Column base on a second Cold Plate
    (8, 1, 2) with six segments (levels 1-6), a feed tank south, a tank east at level 1 and one west at level 6."""
    s = Structure("fluids/cold", 11, 10, 6)
    tank(s, 2, 1, 5)
    pipe(s, 2, 1, 4, "north", "south")
    s.put(2, 1, 3, ours("cold_plate"), cold="none")
    s.put(2, 1, 2, ours("polymerizer"))
    shaft(s, 2, 2, 2, "y")
    motor(s, 2, 3, 2, "down")
    s.put(3, 1, 3, ours("electrolyzer"))
    shaft(s, 3, 2, 3, "y")
    motor(s, 3, 3, 3, "down")
    # The column.
    s.put(8, 1, 2, ours("cold_plate"), cold="none")
    s.put(8, 2, 2, ours("distillation_column"))
    for y in range(3, 9):
        s.put(8, y, 2, ours("distillation_segment"), shape="bottom" if y == 3 else "top" if y == 8 else "middle")
    tank(s, 8, 1, 4)
    pipe(s, 8, 1, 3, "up", "south")
    pipe(s, 8, 2, 3, "down", "north")
    pipe(s, 9, 3, 2, "west", "east")
    pipe(s, 10, 3, 2, "west", "down")
    pipe(s, 10, 2, 2, "up", "down")
    tank(s, 10, 1, 2)
    pipe(s, 7, 8, 2, "east", "west")
    pipe(s, 6, 8, 2, "east", "down")
    for y in (7, 6, 5, 4, 3, 2):
        pipe(s, 6, y, 2, "up", "down")
    tank(s, 6, 1, 2)
    return s


def oil_deposits():
    """Pumpjack rig: a Wellhead (5, 1, 3) with the Cast Iron Pumpjack (5, 2, 3) and its frame (5, 3, 3), facing north,
    on a shaft and a motor from the south over two casings; a Mud Pump (4, 1, 3) on its own shaft and motor; a pipe east
    into a tank (7, 1, 3). A Seismic Surveyor stands apart at (1, 1, 6)."""
    s = Structure("fluids/oil_deposits", 9, 6, 9)
    s.put(5, 1, 3, ours("wellhead"))
    s.put(5, 2, 3, ours("pumpjack"), facing="north")
    s.put(5, 3, 3, ours("pumpjack_top"), facing="north")
    s.put(5, 1, 4, "create:andesite_casing")
    s.put(5, 1, 5, "create:andesite_casing")
    shaft(s, 5, 2, 4, "z")
    motor(s, 5, 2, 5, "north")
    s.put(4, 1, 3, ours("mud_pump"), facing="north")
    shaft(s, 4, 1, 4, "z")
    motor(s, 4, 1, 5, "north")
    pipe(s, 6, 1, 3, "west", "east")
    tank(s, 7, 1, 3)
    s.put(1, 1, 6, ours("seismic_surveyor"), powered=False)
    return s


def drilling_rig():
    """A Wellhead (3, 1, 3) carrying a Rotary Table (3, 2, 3, shaft along x) with three Derrick Masts above; a shaft and a
    motor from the west over two casings; a Shale Shaker (6, 1, 3) with a motor on top."""
    s = Structure("fluids/drilling_rig", 9, 7, 7)
    s.put(3, 1, 3, ours("wellhead"))
    s.put(3, 2, 3, ours("rotary_table"), facing="east")
    for y in (3, 4, 5):
        s.put(3, y, 3, ours("derrick_mast"))
    s.put(1, 1, 3, "create:andesite_casing")
    s.put(2, 1, 3, "create:andesite_casing")
    shaft(s, 2, 2, 3, "x")
    motor(s, 1, 2, 3, "east")
    s.put(6, 1, 3, ours("shale_shaker"))
    motor(s, 6, 2, 3, "down")
    return s


def well_control():
    """A Wellhead (3, 1, 3) with its Rotary Table and masts, a Blowout Preventer west of it and a Well Logger south; a
    second Wellhead (6, 1, 3) carries a Production Choke with a tank piped to it."""
    s = Structure("fluids/well_control", 9, 7, 7)
    s.put(3, 1, 3, ours("wellhead"))
    s.put(3, 2, 3, ours("rotary_table"), facing="north")
    for y in (3, 4, 5):
        s.put(3, y, 3, ours("derrick_mast"))
    s.put(2, 1, 3, ours("blowout_preventer"))
    s.put(3, 1, 2, ours("well_logger"))
    s.put(6, 1, 3, ours("wellhead"))
    s.put(6, 2, 3, ours("production_choke"))
    pipe(s, 7, 1, 3, "west", "east")
    tank(s, 8, 1, 3)
    return s


def well_recovery():
    """A Wellhead (3, 1, 3) with its Pumpjack and a Gas Lift Valve west of it; pipes east into a Three-Phase Separator
    (5, 1, 3), then a Produced Water Treater (7, 1, 3); an Injection Well (3, 1, 6)."""
    s = Structure("fluids/well_recovery", 9, 5, 9)
    s.put(3, 1, 3, ours("wellhead"))
    s.put(3, 2, 3, ours("pumpjack"), facing="east")
    s.put(2, 1, 3, ours("gas_lift_valve"))
    pipe(s, 4, 1, 3, "west", "east")
    s.put(5, 1, 3, ours("three_phase_separator"))
    motor(s, 5, 2, 3, "down")
    pipe(s, 6, 1, 3, "west", "east")
    s.put(7, 1, 3, ours("produced_water_treater"))
    motor(s, 7, 2, 3, "down")
    s.put(3, 1, 6, ours("injection_well"))
    motor(s, 3, 2, 6, "down")
    return s


def tree_tap():
    """An oak with leaves (log x = 9, z = 3, y 1-5) carrying a Tree Tap at (10, 2, 3) facing east, a pipe and a tank beside
    it; a bare log at (1, 1-3, 7) with a second tap at (2, 2, 7), more than 7 blocks away so no leaf is in range."""
    s = Structure("fluids/tree_tap", 12, 8, 9)
    tx, tz = 9, 3
    for y in range(1, 6):
        s.put(tx, y, tz, "minecraft:oak_log", axis="y")
    for y, r in ((4, 2), (5, 2), (6, 1)):
        for dx in range(-r, r + 1):
            for dz in range(-r, r + 1):
                if abs(dx) == r and abs(dz) == r and r == 2:
                    continue
                if (dx, dz) == (0, 0) and y <= 5:
                    continue
                s.put(tx + dx, y, tz + dz, "minecraft:oak_leaves", distance=1, persistent=False, waterlogged=False)
    s.put(tx + 1, 2, tz, ours("tree_tap"), facing="east")
    pipe(s, tx + 2, 2, tz, "west", "down")
    tank(s, tx + 2, 1, tz)
    for y in range(1, 4):
        s.put(1, y, 7, "minecraft:oak_log", axis="y")
    s.put(2, 2, 7, ours("tree_tap"), facing="east")
    return s


def fermentation_vat():
    """A Fermentation Vat (3, 1, 2): a water tank and pipe in from the west, a pipe and a tank out to the east."""
    s = Structure("fluids/fermentation_vat", 7, 4, 5)
    tank(s, 0, 1, 2)
    pipe(s, 1, 1, 2, "west", "east")
    pipe(s, 2, 1, 2, "west", "east")
    s.put(3, 1, 2, ours("fermentation_vat"))
    pipe(s, 4, 1, 2, "west", "east")
    tank(s, 5, 1, 2)
    return s


def evaporation_pan():
    """A Seawater Intake (2, 1, 2) over a pool (the water at y = 0), its shaft and motor to the south, two pipes east
    into an Evaporation Pan (5, 1, 2). The floor under the pan (5, 0, 2) is where the Blaze Burner appears."""
    s = Structure("fluids/evaporation_pan", 8, 4, 5)
    for x in (1, 2, 3):
        for z in (1, 2):
            s.put(x, 0, z, "minecraft:water", level=0)
    s.put(2, 1, 2, ours("seawater_intake"), facing="north")
    shaft(s, 2, 1, 3, "z")
    motor(s, 2, 1, 4, "north")
    pipe(s, 3, 1, 2, "west", "east")
    pipe(s, 4, 1, 2, "west", "east")
    s.put(5, 1, 2, ours("evaporation_pan"), salt=0)
    return s


def settling_tank():
    """A Settling Tank (3, 1, 2) fed from a tank on the west, a pipe and a tank to the east."""
    s = Structure("fluids/settling_tank", 7, 4, 5)
    tank(s, 0, 1, 2)
    pipe(s, 1, 1, 2, "west", "east")
    pipe(s, 2, 1, 2, "west", "east")
    s.put(3, 1, 2, ours("settling_tank"))
    pipe(s, 4, 1, 2, "west", "east")
    tank(s, 5, 1, 2)
    return s


def dip_tank():
    """A Dip Tank (3, 1, 3) facing east, fed by a pipe and tank from the south, a Depot (4, 1, 3) in front of it."""
    s = Structure("fluids/dip_tank", 8, 4, 7)
    s.put(3, 1, 3, ours("dip_tank"), facing="east")
    pipe(s, 3, 1, 4, "north", "south")
    tank(s, 3, 1, 5)
    s.put(4, 1, 3, "create:depot")
    return s


def vulcanizer():
    """A Vulcanizer (3, 1, 2) on a lit Blaze Burner set into the floor, a Latex tank and pipe from the west."""
    s = Structure("fluids/vulcanizer", 7, 4, 5)
    burner(s, 3, 0, 2, "north")
    tank(s, 0, 1, 2)
    pipe(s, 1, 1, 2, "west", "east")
    pipe(s, 2, 1, 2, "west", "east")
    s.put(3, 1, 2, ours("vulcanizer"))
    return s


def pyrolysis_retort():
    """A Pyrolysis Retort (3, 1, 2) on a Blaze Burner in the floor; a pipe and tank east for the liquid, a pipe and tank
    north for the gas."""
    s = Structure("fluids/pyrolysis_retort", 7, 4, 5)
    burner(s, 3, 0, 2, "south")
    s.put(3, 1, 2, ours("pyrolysis_retort"))
    pipe(s, 4, 1, 2, "west", "east")
    tank(s, 5, 1, 2)
    pipe(s, 3, 1, 1, "north", "south")
    tank(s, 3, 1, 0)
    return s


STRUCTURES = [corrosion, viscosity, cold, oil_deposits, drilling_rig, well_control, well_recovery, tree_tap, fermentation_vat, evaporation_pan, settling_tank,
              dip_tank, vulcanizer, pyrolysis_retort]

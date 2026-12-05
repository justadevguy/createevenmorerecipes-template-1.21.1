"""Ponder structures of the Workshop update, group A: oil and fuel (read by tools/gen_ponder_structures.py).

Seed Oil Press, liquid Blaze Burner fuel, Bellows, Coke Oven, Treated Wood. Scenes: workshop/ponder/scenes/OilScenes.
"""

from gen_ponder_structures import Structure, ours, pipe, tank, motor, shaft


def seed_oil_press():
    """A press on a motor set into the base plate, a pipe east into a tank."""
    s = Structure("seed_oil_press", 5, 3, 5)
    motor(s, 1, 0, 2, "up")
    s.put(1, 1, 2, ours("seed_oil_press"))
    pipe(s, 2, 1, 2, "west", "east")
    tank(s, 3, 1, 2)
    return s


def blaze_burner_liquid_fuel():
    """A Blaze Burner under a Basin, fed by a pipe from a tank (a pump would move the oil in the real game)."""
    s = Structure("blaze_burner_liquid_fuel", 5, 3, 5)
    s.put(1, 1, 2, "create:blaze_burner", facing="south", blaze="none")
    s.put(1, 2, 2, "create:basin")
    pipe(s, 2, 1, 2, "west", "east")
    tank(s, 3, 1, 2)
    return s


def bellows():
    """Furnace, Bellows and motor in a row along X (the nozzle points west); a pipe and a tank feed the Bellows' tank."""
    s = Structure("bellows", 5, 3, 5)
    s.put(1, 1, 2, "minecraft:furnace", facing="south", lit=False)
    s.put(2, 1, 2, ours("bellows"), facing="west")
    motor(s, 3, 1, 2, "west")
    pipe(s, 2, 1, 1, "north", "south")
    tank(s, 2, 1, 0)
    return s


def _oven(name, compressed):
    """The finished oven (unformed controller): a cube of bricks, the controller in the middle of the north face
    (door facing north, the cube extends south), a valve low on each side face with a pipe and a tank, and a Bellows
    with its motor in front of the controller."""
    n = 5 if compressed else 3
    half = n // 2
    prefix = "compressed_" if compressed else ""
    size = n + 4
    s = Structure(name, size, n + 2, size)
    c = 2 + half  # centre column / controller x
    y0, z0 = 1, 2
    cy = y0 + half
    bricks = ours(prefix + "coke_oven_bricks")
    valve = ours(prefix + "coke_oven_valve")
    for x in range(2, 2 + n):
        for y in range(y0, y0 + n):
            for z in range(z0, z0 + n):
                shell = x in (2, 1 + n) or y in (y0, y0 + n - 1) or z in (z0, z0 + n - 1)
                if shell:
                    s.put(x, y, z, bricks)
    s.put(c, cy, z0, ours(prefix + "coke_oven_controller"), facing="north", formed=False, lit=False)
    zv = z0 + half
    # East valve (Creosote out) and west valve (Plant Oil in), each with a pipe and a tank on the outside.
    s.put(1 + n, y0, zv, valve)
    pipe(s, 2 + n, y0, zv, "west", "east")
    tank(s, 3 + n, y0, zv)
    s.put(2, y0, zv, valve)
    pipe(s, 1, y0, zv, "west", "east")
    tank(s, 0, y0, zv)
    s.put(c, cy, z0 - 1, ours("bellows"), facing="south")
    motor(s, c, cy, z0 - 2, "south")
    return s


def coke_oven():
    return _oven("coke_oven", False)


def compressed_coke_oven():
    return _oven("compressed_coke_oven", True)


def treated_wood():
    """Three work areas on one plate: a Spout over a Depot (x = 1), a Mixer over a Basin (x = 4) and a Saw (x = 7);
    a Treated Planks block at (4, 1, 1) for the casing."""
    s = Structure("treated_wood", 9, 5, 9)
    # Spout filling a plank on a depot; a tank and pipes feed the spout from the side.
    s.put(1, 1, 3, "create:depot")
    s.put(1, 3, 3, "create:spout")
    pipe(s, 1, 3, 4, "north", "south")
    pipe(s, 1, 3, 5, "north", "down")
    pipe(s, 1, 2, 5, "up", "down")
    tank(s, 1, 1, 5)
    # Mixer over a basin on a casing; the motor drives the mixer from the east.
    s.put(4, 1, 3, "create:andesite_casing")
    s.put(4, 2, 3, "create:basin")
    s.put(4, 4, 3, "create:mechanical_mixer", axis="x")
    motor(s, 5, 4, 3, "west")
    # An upward-facing saw driven along Z.
    s.put(7, 1, 3, "create:mechanical_saw", facing="up", axis_along_first=False)
    shaft(s, 7, 1, 4, "z")
    motor(s, 7, 1, 5, "north")
    # A block of Treated Planks that becomes the casing.
    s.put(4, 1, 1, ours("treated_planks"))
    return s


STRUCTURES = [seed_oil_press, blaze_burner_liquid_fuel, bellows, coke_oven, compressed_coke_oven, treated_wood]

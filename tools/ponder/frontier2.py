"""Ponder structures of the Frontier + Workshop expansion (read by tools/gen_ponder_structures.py).

Scenes: frontier2/ponder/scenes/Frontier2Scenes and Frontier2MoreScenes (ids `frontier2/<name>`), files `ponder/frontier2/<name>.nbt`.
Every scene shows its finished build piece by piece; states the blocks only reach on the server (a running recipe, a filled tank,
a lit lamp) are set by the scene. Workshop machines are shaft-driven from below: a motor set into the plate (y = 0) under each
one, as in the Culinary scenes; they have no facing. A machine that takes a fluid has a pipe east of it and a tank behind that.

fibre_line: farmland (1-4, 1, 1-2) with Flax (x 1-2) and Hemp (x 3-4) at y = 2; Retting Tank (2, 1, 5) with a pipe (3, 1, 5) and a water
  tank (4, 1, 5); Spinning Wheel (9, 1, 5).
cloth_rope: Mechanical Loom (2, 1, 3) with a pipe (3, 1, 3) and an oil tank (4, 1, 3); a stone brick wall (7, 1-3, 4) with Rope Ladders
  (7, 1-3, 3); Rope Walk (10, 1, 3) with a pipe (11, 1, 3) and a pitch tank (12, 1, 3).
cobbler_leather: Cobbler's Bench (2, 1, 3); Tanning Vat (6, 1, 3) with a pipe (7, 1, 3) and a Tannin Liquor tank (8, 1, 3).
fletcher_gear: Fletcher's Bench (2, 1, 3); a pond of one Water source (9, 1, 3) in a stone brick ring (x 8-10, z 2-4).
chipper_planer: Wood Chipper (2, 1, 3) and Planer (8, 1, 3).
cooper_dresser: Cooper's Bench (2, 1, 3), Wooden Barrel (5, 1, 3) and Stone Dresser (9, 1, 3).
mine_lamps: Mine Timber frame (posts x = 2 and 8, y 1-3, z = 3, a Beam across at y = 4), Safety Lamp (5, 1, 3), a stone wall at
  z = 5 (x 1-9, y 1-3) with an iron ore (3, 2, 5), a coal ore (5, 3, 5) and a diamond ore (7, 1, 5).
quarry_charge: a stone block (x 3-9, y 1-3, z 1-5) with a coal ore (4, 1, 3) and a diamond ore (6, 2, 3) in the line of the shaft
  (x 3-8, y 1-3, z 2-4); a stone block (2, 1, 3) with a Quarry Charge (2, 2, 3) facing east on it.
tier_twins: Mechanical Loom (2, 1, 3), Calloy Mechanical Loom (7, 1, 3), Compressed (12, 1, 3), Supercompressed (17, 1, 3).
"""

from gen_ponder_structures import Structure, motor, ours, pipe, tank


def machine(s, x, z, block, y=1):
    """A Workshop machine on a motor set into the plate."""
    motor(s, x, y - 1, z, "up")
    s.put(x, y, z, ours(block))


def fluid_rig(s, x, z):
    """A pipe east of the machine at x and a tank behind the pipe."""
    pipe(s, x + 1, 1, z, "west", "east")
    tank(s, x + 2, 1, z)


def fibre_line():
    s = Structure("frontier2/fibre_line", 13, 4, 8)
    for z in (1, 2):
        for x in range(1, 5):
            s.put(x, 1, z, "minecraft:farmland", moisture=7)
            s.put(x, 2, z, ours("flax_plant" if x <= 2 else "hemp_plant"), age=3 if (x + z) % 2 == 0 else 1)
    machine(s, 2, 5, "retting_tank")
    fluid_rig(s, 2, 5)
    machine(s, 9, 5, "spinning_wheel")
    return s


def cloth_rope():
    s = Structure("frontier2/cloth_rope", 15, 4, 6)
    machine(s, 2, 3, "mechanical_loom")
    fluid_rig(s, 2, 3)
    for y in (1, 2, 3):
        s.put(7, y, 4, "minecraft:stone_bricks")
        s.put(7, y, 3, ours("rope_ladder"), facing="north")
    machine(s, 10, 3, "rope_walk")
    fluid_rig(s, 10, 3)
    return s


def cobbler_leather():
    s = Structure("frontier2/cobbler_leather", 11, 4, 7)
    machine(s, 2, 3, "cobbler_bench")
    machine(s, 6, 3, "tanning_vat")
    fluid_rig(s, 6, 3)
    return s


def fletcher_gear():
    s = Structure("frontier2/fletcher_gear", 13, 4, 7)
    machine(s, 2, 3, "fletchers_bench")
    for x in (8, 9, 10):
        for z in (2, 3, 4):
            if (x, z) != (9, 3):
                s.put(x, 1, z, "minecraft:stone_bricks")
    s.put(9, 1, 3, "minecraft:water", level=0)
    return s


def chipper_planer():
    s = Structure("frontier2/chipper_planer", 11, 4, 7)
    machine(s, 2, 3, "wood_chipper")
    machine(s, 8, 3, "planer")
    return s


def cooper_dresser():
    s = Structure("frontier2/cooper_dresser", 13, 4, 7)
    machine(s, 2, 3, "coopers_bench")
    s.put(5, 1, 3, ours("wooden_barrel"))
    machine(s, 9, 3, "stone_dresser")
    return s


def mine_lamps():
    s = Structure("frontier2/mine_lamps", 11, 5, 7)
    for y in (1, 2, 3):
        s.put(2, y, 3, ours("mine_timber"), axis="y")
        s.put(8, y, 3, ours("mine_timber"), axis="y")
    for x in range(2, 9):
        s.put(x, 4, 3, ours("mine_timber_beam"), axis="x")
    s.put(5, 1, 3, ours("safety_lamp"), lit=False)
    for x in range(1, 10):
        for y in (1, 2, 3):
            s.put(x, y, 5, "minecraft:stone")
    s.put(3, 2, 5, "minecraft:iron_ore")
    s.put(5, 3, 5, "minecraft:coal_ore")
    s.put(7, 1, 5, "minecraft:diamond_ore")
    return s


def quarry_charge():
    s = Structure("frontier2/quarry_charge", 11, 5, 7)
    for x in range(3, 10):
        for y in (1, 2, 3):
            for z in range(1, 6):
                s.put(x, y, z, "minecraft:stone")
    s.put(4, 1, 3, "minecraft:coal_ore")
    s.put(6, 2, 3, "minecraft:diamond_ore")
    s.put(2, 1, 3, "minecraft:stone")
    s.put(2, 2, 3, ours("quarry_charge"), facing="east")
    return s


def tier_twins():
    s = Structure("frontier2/tier_twins", 19, 4, 7)
    machine(s, 2, 3, "mechanical_loom")
    machine(s, 7, 3, "calloy_mechanical_loom")
    machine(s, 12, 3, "compressed_mechanical_loom")
    machine(s, 17, 3, "supercompressed_mechanical_loom")
    return s


STRUCTURES = [fibre_line, cloth_rope, cobbler_leather, fletcher_gear, chipper_planer, cooper_dresser, mine_lamps, quarry_charge,
              tier_twins]

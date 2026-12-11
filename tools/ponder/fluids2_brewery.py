"""Ponder structures of Fluid Expansion II's Brewery and Finishes scenes (read by tools/gen_ponder_structures.py).

Scenes: fluids2/ponder/scenes/BreweryScenes (ids `fluids2/brewing_aging`, `fluids2/juice_carbonator`,
`fluids2/polymers_layup`, `fluids2/spray_painter`), files `ponder/fluids2/<name>.nbt`. Each scene shows its finished
build piece by piece; states the real blocks only reach on the server (a brew, a fill, a repaint) are set by the scene.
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


def brewing_aging():
    """A Blaze Burner (2, 1, 3) under the Brewing Kettle (2, 2, 3) with a motor on top and a water tank north (z = 1);
    a pipe line east at y = 2 ends in a corner above an Oak Cask (7, 1, 3) with a Beverage Tap (7, 1, 4) on its south
    face (the tap faces south, away from the cask)."""
    s = Structure("fluids2/brewing_aging", 11, 5, 7)
    burner(s, 2, 1, 3, "north")
    s.put(2, 2, 3, ours("brewing_kettle"))
    motor(s, 2, 3, 3, "down")
    _fed_tank(s, 2, 2, 3, "north")
    for x in (3, 4, 5, 6):
        pipe(s, x, 2, 3, "west", "east")
    pipe(s, 7, 2, 3, "west", "down")
    s.put(7, 1, 3, ours("oak_cask"))
    s.put(7, 1, 4, ours("beverage_tap"), facing="south")
    return s


def juice_carbonator():
    """A Juice Press (2, 1, 3) on a motor set into the plate with a tank east (4, 1, 3); a Carbonator (8, 1, 3) with a
    motor on top, a Soda Syrup tank north, a Carbon Dioxide tank south and the Soda Pop tank east (10, 1, 3)."""
    s = Structure("fluids2/juice_carbonator", 11, 3, 7)
    motor(s, 2, 0, 3, "up")
    s.put(2, 1, 3, ours("juice_press"))
    _fed_tank(s, 2, 1, 3, "east")
    s.put(8, 1, 3, ours("carbonator"))
    motor(s, 8, 2, 3, "down")
    _fed_tank(s, 8, 1, 3, "north")
    _fed_tank(s, 8, 1, 3, "south")
    _fed_tank(s, 8, 1, 3, "east")
    return s


def polymers_layup():
    """An Injection Molder (2, 1, 3) with a motor on top and a melt tank north; a Fiberglass Layup Table (8, 1, 3) with a
    motor on top, a resin tank north and a hardener tank south."""
    s = Structure("fluids2/polymers_layup", 11, 3, 7)
    s.put(2, 1, 3, ours("injection_molder"))
    motor(s, 2, 2, 3, "down")
    _fed_tank(s, 2, 1, 3, "north")
    s.put(8, 1, 3, ours("fiberglass_layup_table"))
    motor(s, 8, 2, 3, "down")
    _fed_tank(s, 8, 1, 3, "north")
    _fed_tank(s, 8, 1, 3, "south")
    return s


def spray_painter():
    """A Spray Painter (3, 3, 3) facing east on a two-block casing pillar, a paint tank north on casings (3, 3, 1), and a
    5 x 5 wall at x = 4 (y 1-5, z 1-5): wool below, concrete above."""
    s = Structure("fluids2/spray_painter", 9, 6, 7)
    for y in (1, 2):
        s.put(3, y, 3, "create:andesite_casing")
    s.put(3, 3, 3, ours("spray_painter"), facing="east")
    _fed_tank(s, 3, 3, 3, "north")
    for y in range(1, 6):
        for z in range(1, 6):
            s.put(4, y, z, "minecraft:white_wool" if y <= 3 else "minecraft:white_concrete")
    return s


STRUCTURES = [brewing_aging, juice_carbonator, polymers_layup, spray_painter]

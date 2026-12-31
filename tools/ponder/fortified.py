"""Ponder structures of Fortified Steel (read by tools/gen_ponder_structures.py).

Scenes: fortified/ponder/scenes/FortifiedScenes. Structure names carry the `fortified/` folder, so the files are
`ponder/fortified/<name>.nbt`.

nitriding: a Tempering Bath (2,1,2) turned from the west by a motor (0,1,2) and a shaft (1,1,2), with a tank (2,1,4)
piped in at (2,1,3) (the Ammonia).
decor: a motor (1,0,1) under two shafts (1,1,1) and (1,2,1) (the scene encases the upper one), a Fortified Steel Casing
(3,1,1), a door (5,1,1) and, in the row at z = 3, plating, slab, stairs, catwalk, grating, bars and lamp.
"""

from gen_ponder_structures import Structure, motor, ours, pipe, tank


def nitriding():
    s = Structure("fortified/nitriding", 5, 3, 5)
    motor(s, 0, 1, 2, "east")
    s.put(1, 1, 2, "create:shaft", axis="x")
    s.put(2, 1, 2, ours("tempering_bath"), horizontal_axis="x")
    tank(s, 2, 1, 4)
    pipe(s, 2, 1, 3, "north", "south")
    return s


def decor():
    s = Structure("fortified/decor", 7, 3, 5)
    motor(s, 1, 0, 1, "up")
    s.put(1, 1, 1, "create:shaft", axis="y")
    s.put(1, 2, 1, "create:shaft", axis="y")
    s.put(3, 1, 1, ours("fortified_steel_casing"))
    for half in ("lower", "upper"):
        s.put(5, 1 if half == "lower" else 2, 1, ours("fortified_steel_door"), facing="south", half=half, hinge="left",
              open=False, powered=False)
    s.put(0, 1, 3, ours("fortified_steel_plating"))
    s.put(1, 1, 3, ours("fortified_steel_plating_slab"), type="bottom", waterlogged=False)
    s.put(2, 1, 3, ours("fortified_steel_plating_stairs"), facing="east", half="bottom", shape="straight", waterlogged=False)
    s.put(3, 1, 3, ours("fortified_steel_catwalk"))
    s.put(4, 1, 3, ours("fortified_steel_grating"))
    s.put(5, 1, 3, ours("fortified_steel_bars"), north=False, south=False, east=False, west=False, waterlogged=False)
    s.put(6, 1, 3, ours("fortified_steel_lamp"))
    return s


STRUCTURES = [nitriding, decor]

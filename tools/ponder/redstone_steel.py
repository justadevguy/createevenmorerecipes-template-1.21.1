"""Ponder structures of the Redstone Synthesis update, Steel group (read by tools/gen_ponder_structures.py).

Scenes: redstone/ponder/scenes/SteelScenes (amalgamator, charge_infuser, stabilizing_bath). Structure names carry the
`redstone/` folder, so the files are `ponder/redstone/<name>.nbt`.

Amalgamator: the machine at (2, 3, 2) with its shaft on top (shaft (2, 4, 2), a motor at (2, 5, 2) facing down), a tank
on a casing pillar west of it with a pipe in, an inserting funnel east, and a chute and a depot below for the output.

Charge Infuser: the machine at (2, 3, 2) with its axis along X, a motor at (0, 3, 2) and a shaft (1, 3, 2) from the
west, an inserting funnel north, a chute and a depot below, a comparator south at (2, 3, 3) reading it and a lamp at
(2, 3, 4).

Stabilizing Bath: the bath at (3, 1, 3), Refined Quicksilver tank (0, 1, 3) piped from the west, Coolant tank (3, 1, 0)
piped from the north, a Spent Quicksilver tank (6, 1, 3) piped away east; 7x3x7 plate.
"""

from gen_ponder_structures import Structure, motor, ours, pipe, tank


def amalgamator():
    s = Structure("redstone/amalgamator", 5, 6, 5)
    motor(s, 2, 5, 2, "down")
    s.put(2, 4, 2, "create:shaft", axis="y")
    s.put(2, 3, 2, ours("amalgamator"))
    s.put(1, 3, 2, "create:fluid_pipe", **{d: d in ("west", "east") for d in ("up", "down", "north", "south", "east", "west")})
    s.put(0, 2, 2, "create:andesite_casing")
    s.put(0, 1, 2, "create:andesite_casing")
    tank(s, 0, 3, 2)
    s.put(3, 3, 2, "create:andesite_funnel", facing="east", extracting=False)
    s.put(2, 2, 2, "create:chute")
    s.put(2, 1, 2, "create:depot")
    return s


def charge_infuser():
    s = Structure("redstone/charge_infuser", 5, 6, 5)
    motor(s, 0, 3, 2, "east")
    s.put(1, 3, 2, "create:shaft", axis="x")
    s.put(2, 3, 2, ours("charge_infuser"), axis="x")
    s.put(2, 3, 1, "create:andesite_funnel", facing="north", extracting=False)
    s.put(2, 2, 2, "create:chute")
    s.put(2, 1, 2, "create:depot")
    s.put(2, 3, 3, "minecraft:comparator", facing="north", mode="compare", powered=False)
    s.put(2, 3, 4, "minecraft:redstone_lamp", lit=False)
    return s


def stabilizing_bath():
    s = Structure("redstone/stabilizing_bath", 7, 3, 7)
    s.put(3, 1, 3, ours("stabilizing_bath"))
    tank(s, 0, 1, 3)
    pipe(s, 1, 1, 3, "west", "east")
    pipe(s, 2, 1, 3, "west", "east")
    tank(s, 3, 1, 0)
    pipe(s, 3, 1, 1, "north", "south")
    pipe(s, 3, 1, 2, "north", "south")
    pipe(s, 4, 1, 3, "west", "east")
    pipe(s, 5, 1, 3, "west", "east")
    tank(s, 6, 1, 3)
    return s


STRUCTURES = [amalgamator, charge_infuser, stabilizing_bath]

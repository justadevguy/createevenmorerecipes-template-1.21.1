"""Ponder structures of the Fluid Expansion IV scenes (read by tools/gen_ponder_structures.py).

Scenes: fluids4/ponder/scenes/ (Fluids4AirScenes; ids `fluids4/<name>`), structure files `ponder/fluids4/<name>.nbt`. The frame machines
and Grand Multiblocks of the update need no scene of their own: Industry III's three shape scenes and the Grand Multiblock shell scene
are registered on every controller. A structure holds the finished build; fills and statuses are set by the scene (Ponder runs no
server logic).
"""

from gen_ponder_structures import Structure, ours, pipe, tank


def gas_beds():
    """Row A (z = 2): feed tank (0, 1, 2), pipes (1-2), Air Prepurifier (3, 1, 2), an output pipe and tank east (4-5) and another north
    ((3, 1, 1) pipe, (3, 1, 0) tank). Row B (z = 6): the same with a Noble Gas Adsorber (3, 1, 6), its second output tank south
    ((3, 1, 7) pipe, (3, 1, 8) tank)."""
    s = Structure("fluids4/gas_beds", 9, 4, 9)
    tank(s, 0, 1, 2)
    for x in (1, 2):
        pipe(s, x, 1, 2, "west", "east")
    s.put(3, 1, 2, ours("air_prepurifier"))
    pipe(s, 4, 1, 2, "west", "east")
    tank(s, 5, 1, 2)
    pipe(s, 3, 1, 1, "north", "south")
    tank(s, 3, 1, 0)

    tank(s, 0, 1, 6)
    for x in (1, 2):
        pipe(s, x, 1, 6, "west", "east")
    s.put(3, 1, 6, ours("noble_gas_adsorber"))
    pipe(s, 4, 1, 6, "west", "east")
    tank(s, 5, 1, 6)
    pipe(s, 3, 1, 7, "north", "south")
    tank(s, 3, 1, 8)
    return s


STRUCTURES = [gas_beds]

"""Ponder structures of the Distillation update (read by tools/gen_ponder_structures.py).

The advanced tower: Condenser Segment, Draw-off Valve Segment, cracking on a Heat Exchanger, the Compressed Column.
Scenes: industry/ponder/scenes/IndustryScenes (`distillationAdvanced`).
"""

from gen_ponder_structures import Structure, ours, pipe, tank


def distillation_advanced():
    """A tower of eight levels on a Heat Exchanger, Creosote in from the south, Fuel Oil / Fuel Gas for the exchanger
    from the west, Coolant for the Condenser (level 2) from the north, and a tank on a pedestal east of the Draw-off
    Valve (level 1, facing east)."""
    s = Structure("distillation_advanced", 7, 11, 5)
    # Heat Exchanger under the base, fed from a tank in the west.
    s.put(3, 1, 2, ours("heat_exchanger"), blaze="none")
    tank(s, 0, 1, 2)
    pipe(s, 1, 1, 2, "west", "east")
    pipe(s, 2, 1, 2, "west", "east")
    s.put(3, 2, 2, ours("distillation_column"))
    # Creosote in from the south.
    tank(s, 3, 1, 4)
    pipe(s, 3, 1, 3, "up", "south")
    pipe(s, 3, 2, 3, "down", "north")
    # Level 1: the Draw-off Valve (front east); level 2: the Condenser; levels 3-8: plain segments.
    s.put(3, 3, 2, ours("distillation_valve"), shape="bottom", facing="east")
    s.put(3, 4, 2, ours("distillation_condenser"), shape="middle")
    for y in range(5, 11):
        s.put(3, y, 2, ours("distillation_segment"), shape="top" if y == 10 else "middle")
    # The valve pushes into a tank on a pedestal in front of it.
    s.put(4, 1, 2, "create:andesite_casing")
    s.put(4, 2, 2, "create:andesite_casing")
    tank(s, 4, 3, 2)
    # Coolant for the Condenser, from a tank on a pedestal in the north.
    for y in (1, 2, 3):
        s.put(3, y, 0, "create:andesite_casing")
    tank(s, 3, 4, 0)
    pipe(s, 3, 4, 1, "north", "south")
    return s


STRUCTURES = [distillation_advanced]

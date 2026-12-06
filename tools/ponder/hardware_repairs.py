"""Ponder structure of the Hardware update: repairs at the Trip Anvil (read by tools/gen_ponder_structures.py).

Scene: hardware/ponder/scenes/RepairScenes. Same rig as the Workshop's trip_hammer structure: a Trip Anvil with a Trip
Hammer two blocks above it, the motor behind the hammer on a two-block casing pillar.
"""

from gen_ponder_structures import Structure, motor, ours


def repairs():
    s = Structure("hardware/repairs", 5, 4, 5)
    s.put(2, 1, 2, ours("trip_anvil"))
    for y in (1, 2):
        s.put(2, y, 3, "create:andesite_casing")
    motor(s, 2, 3, 3, "north")
    s.put(2, 3, 2, ours("trip_hammer"), facing="north")
    return s


STRUCTURES = [repairs]

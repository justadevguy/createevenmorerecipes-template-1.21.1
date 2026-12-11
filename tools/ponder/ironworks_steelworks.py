"""Ponder structures of Iron Works and Steel Works (read by tools/gen_ponder_structures.py).

The scenes (IronWorksPonder, SteelWorksPonder) place their own blocks on a bare 5 x 5 base plate, so each structure
is only the checkered plate with some headroom.
"""

from gen_ponder_structures import Structure


def _plate(name):
    return lambda: Structure(name, 5, 5, 5)


NAMES = ["ironworks/compressed_furnace", "ironworks/napalm_sprayer", "steelworks/power_and_hydraulics",
         "steelworks/pressure_and_heat", "steelworks/welding_and_safety"]

STRUCTURES = [_plate(n) for n in NAMES]

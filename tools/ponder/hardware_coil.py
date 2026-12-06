"""Ponder structure of the Hardware update: Coil Winder (read by tools/gen_ponder_structures.py).

Scene: hardware/ponder/scenes/CoilWinderScenes. The structure is `ponder/hardware/coil_winder.nbt`.

The winder stands at y = 2 in the middle (x = 2, z = 2), turned by a shaft from below (motor in the base plate, shaft
at y = 1), like the Gear Hobber. An inserting funnel sits west of it; an extracting funnel east of it with a depot in
front (on a casing pillar). The scene shows the funnels only when it needs them.
"""

from gen_ponder_structures import Structure, motor, ours


def coil_winder():
    s = Structure("hardware/coil_winder", 5, 4, 5)
    motor(s, 2, 0, 2, "up")
    s.put(2, 1, 2, "create:shaft", axis="y")
    s.put(2, 2, 2, ours("coil_winder"))
    s.put(1, 2, 2, "create:andesite_funnel", facing="west", extracting=False)
    s.put(3, 2, 2, "create:andesite_funnel", facing="east", extracting=True)
    s.put(4, 1, 2, "create:andesite_casing")
    s.put(4, 2, 2, "create:depot")
    return s


STRUCTURES = [coil_winder]

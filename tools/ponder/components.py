"""Ponder structures of the Small Items (components) update (read by tools/gen_ponder_structures.py).

Scenes: components/ponder/scenes/ComponentScenes.java. The structures are `ponder/components/<name>.nbt`.

- component_machines: a Component Assembler at y = 2 in the middle on a motor and shaft from below; the scene swaps the block for
  the other component machines and a Compressed twin.
- handheld_readers, servo_governor_kits: a Component Assembler at y = 1 on a motor below (controls and text only).
"""

from gen_ponder_structures import Structure, motor, ours


def component_machines():
    s = Structure("components/component_machines", 5, 4, 5)
    motor(s, 2, 0, 2, "up")
    s.put(2, 1, 2, "create:shaft", axis="y")
    s.put(2, 2, 2, ours("component_assembler"))
    return s


def handheld_readers():
    s = Structure("components/handheld_readers", 5, 3, 5)
    motor(s, 2, 0, 2, "up")
    s.put(2, 1, 2, ours("component_assembler"))
    return s


def servo_governor_kits():
    s = Structure("components/servo_governor_kits", 5, 3, 5)
    motor(s, 2, 0, 2, "up")
    s.put(2, 1, 2, ours("component_assembler"))
    return s


STRUCTURES = [component_machines, handheld_readers, servo_governor_kits]

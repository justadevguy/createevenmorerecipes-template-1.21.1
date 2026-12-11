"""Ponder structures for the Industrial Revolution update (read by tools/gen_ponder_structures.py)."""

from gen_ponder_structures import Structure, burner, motor, ours, shaft


def rotary_kiln():
    s = Structure("revolution/rotary_kiln", 5, 3, 5)
    burner(s, 2, 1, 2)
    s.put(2, 2, 2, ours("rotary_kiln"), facing="north")
    s.put(2, 2, 1, ours("rotary_kiln_drum"), facing="north")
    motor(s, 2, 2, 3, "north")
    return s


def cnc_mill():
    s = Structure("revolution/cnc_mill", 5, 3, 5)
    s.put(1, 1, 2, ours("drafting_table"), facing="south")
    s.put(3, 1, 2, ours("cnc_mill"), facing="south")
    motor(s, 3, 1, 3, "north")
    return s


def compound_turbine():
    s = Structure("revolution/compound_turbine", 5, 3, 5)
    s.put(2, 1, 1, ours("compound_turbine"), facing="north")
    s.put(2, 1, 2, ours("turbine_stage"), facing="north")
    s.put(2, 1, 3, ours("turbine_stage"), facing="north")
    shaft(s, 2, 1, 0, "z")
    return s


def indexing_table():
    s = Structure("revolution/indexing_table", 5, 3, 5)
    motor(s, 2, 0, 2, "up")
    s.put(2, 1, 2, ours("indexing_table"))
    return s


STRUCTURES = [rotary_kiln, cnc_mill, compound_turbine, indexing_table]

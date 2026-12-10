"""Ponder structures for Fluid Expansion Uses scenes (discovered by tools/gen_ponder_structures.py)."""

from gen_ponder_structures import Structure, burner, motor, ours


def reformer():
    s = Structure("fluids_uses_reformer", 7, 6, 7)
    burner(s, 3, 1, 3, "north")
    s.put(3, 2, 3, ours("catalytic_reformer"))
    s.put(3, 3, 3, "create:shaft", axis="y")
    s.put(3, 4, 3, "create:creative_motor", facing="down")
    return s


def turbine():
    s = Structure("fluids_uses_turbine", 7, 4, 7)
    s.put(3, 1, 3, ours("gas_turbine"), facing="west", lit=True)
    s.put(4, 1, 3, "create:shaft", axis="x")
    s.put(5, 1, 3, "create:stressometer", axis="x")
    return s


def oxygen_injector():
    s = Structure("fluids_uses_oxygen_injector", 7, 5, 7)
    burner(s, 3, 1, 3, "north")
    s.put(3, 2, 3, ours("steel_crucible"))
    s.put(3, 2, 2, ours("oxygen_injector"), facing="south", lit=True)
    return s


def sprayer():
    s = Structure("fluids_uses_sprayer", 7, 4, 7)
    s.put(3, 1, 2, ours("liquid_sprayer"), facing="south")
    return s


def etcher():
    s = Structure("fluids_uses_etcher", 7, 4, 7)
    s.put(3, 1, 3, ours("acid_etcher"), facing="north")
    return s


def cryo_quench():
    s = Structure("fluids_uses_cryo_quench", 7, 4, 7)
    motor(s, 3, 0, 3, "up")
    s.put(3, 1, 3, ours("cryo_quench_chamber"))
    s.put(2, 1, 3, ours("cold_plate"), cold="frozen")
    return s


def extractor():
    s = Structure("fluids_uses_extractor", 7, 6, 7)
    burner(s, 3, 1, 3, "north")
    s.put(3, 2, 3, ours("solvent_extractor"))
    s.put(3, 3, 3, "create:shaft", axis="y")
    s.put(3, 4, 3, "create:creative_motor", facing="down")
    return s


def utilities():
    s = Structure("fluids_uses_utilities", 7, 4, 7)
    s.put(2, 1, 3, ours("greenhouse_diffuser"), lit=True)
    s.put(3, 1, 3, ours("discharge_lamp"), face="floor", facing="north", gas="argon", lit=True)
    s.put(4, 1, 3, ours("cryo_diffuser"), lit=True)
    return s


STRUCTURES = [reformer, turbine, oxygen_injector, sprayer, etcher, cryo_quench, extractor, utilities]

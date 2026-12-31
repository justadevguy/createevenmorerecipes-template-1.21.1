"""Ponder structures of the Booster Fluids update (read by tools/gen_ponder_structures.py).

Scenes: maintenance/ponder/scenes/BoosterScenes (they sit in the Maintenance Ponder tag). Every scene shows its
finished build piece by piece; buffs, tank levels and block states are set by the scene (Ponder runs no server logic).
"""

from gen_ponder_structures import Structure, lever, motor, ours, pipe, shaft, tank


def injector():
    """A Millstone (on a motor) with a Booster Injector on its north face, a Steel Heat Sink on its east face; a tank
    feeds the Injector through a pipe."""
    s = Structure("booster/injector", 5, 3, 5)
    motor(s, 1, 0, 2, "up")
    s.put(1, 1, 2, "create:millstone")
    s.put(1, 1, 1, ours("booster_injector"), facing="north")
    pipe(s, 1, 1, 0, "south", "west")
    tank(s, 0, 1, 0)
    s.put(2, 1, 2, ours("steel_heat_sink"))
    return s


def hyper():
    """The Injector structure again (a scene's structure is named after the scene)."""
    s = injector()
    s.name = "booster/hyper"
    return s


def assist():
    """A Mechanical Press over a Depot (casing pillar and motor behind it) with a Booster Injector on its north face; the
    tank sits on a casing column in the corner."""
    s = Structure("booster/assist", 5, 4, 5)
    s.put(2, 1, 2, "create:depot")
    s.put(2, 1, 3, "create:andesite_casing")
    s.put(2, 2, 3, "create:andesite_casing")
    motor(s, 2, 3, 3, "north")
    s.put(2, 3, 2, "create:mechanical_press", facing="north")
    s.put(2, 3, 1, ours("booster_injector"), facing="north")
    for y in (1, 2):
        s.put(1, y, 0, "create:andesite_casing")
        s.put(2, y, 0, "create:andesite_casing")
    pipe(s, 2, 3, 0, "south", "west")
    tank(s, 1, 3, 0)
    return s


def catalysis():
    """A Centrifuge with a motor on top and a Booster Injector on its north face, fed from a tank."""
    s = Structure("booster/catalysis", 5, 3, 5)
    s.put(2, 1, 2, ours("centrifuge"))
    motor(s, 2, 2, 2, "down")
    s.put(2, 1, 1, ours("booster_injector"), facing="north")
    pipe(s, 2, 1, 0, "south", "west")
    tank(s, 1, 1, 0)
    return s


def afterburner():
    """An Afterburner between two Millstones (each on a motor), a lever on top of it and a tank behind it."""
    s = Structure("booster/afterburner", 5, 3, 5)
    s.put(2, 1, 2, ours("afterburner"), powered=False)
    for x in (1, 3):
        motor(s, x, 0, 2, "up")
        s.put(x, 1, 2, "create:millstone")
    lever(s, 2, 2, 2)
    pipe(s, 2, 1, 1, "south", "north")
    tank(s, 2, 1, 0)
    return s


def bay():
    """One shaft line along X (z = 3): motor, Booster Bay, shaft, Saw (blade up), Drill (facing west), stone. A tank
    south of the bay feeds it through a pipe."""
    s = Structure("booster/bay", 7, 3, 7)
    motor(s, 6, 1, 3, "west")
    s.put(5, 1, 3, ours("booster_bay"), axis="x")
    shaft(s, 4, 1, 3)
    s.put(3, 1, 3, "create:mechanical_saw", facing="up", axis_along_first=True)
    s.put(2, 1, 3, "create:mechanical_drill", facing="west")
    s.put(1, 1, 3, "minecraft:stone")
    pipe(s, 5, 1, 4, "north", "south")
    tank(s, 5, 1, 5)
    return s


STRUCTURES = [injector, hyper, assist, catalysis, afterburner, bay]

"""Ponder structures of the Fabrication update: Stamping Press, Parallel / Routed Stamping Press and Extruder (read by tools/gen_ponder_structures.py).

Scenes: fabrication/ponder/scenes/PressScenes and ParallelPressScenes. The Hobber and Caster structures live in their own module.
"""

from gen_ponder_structures import Int, Structure, burner, motor, ours, pipe, tank


def _pillar(s, x, z):
    """Two casing blocks the motor stands on."""
    s.put(x, 1, z, "create:andesite_casing")
    s.put(x, 2, z, "create:andesite_casing")


def _belt(s, y, z, x0, x1):
    """A flat belt along +X from x0 (start) to x1 (end), with the controller block entity data Create saves."""
    length = x1 - x0 + 1
    for i, x in enumerate(range(x0, x1 + 1)):
        part = "start" if x == x0 else ("end" if x == x1 else "middle")
        nbt = {"id": "create:belt", "Length": Int(length), "Index": Int(i)}
        if i == 0:
            nbt["IsController"] = True
        else:
            nbt["Controller"] = {"X": Int(x0), "Y": Int(y), "Z": Int(z)}
        s.put(x, y, z, "create:belt", nbt=nbt, facing="east", part=part, slope="horizontal", casing=False)


def _press_over(s, x, z):
    """A Stamping Press at y = 3 facing north, with its motor behind it on a casing pillar."""
    _pillar(s, x, z + 1)
    motor(s, x, 3, z + 1, "north")
    s.put(x, 3, z, ours("stamping_press"), facing="north")


def fabrication_stamping_press():
    """Left: a Depot under a press. Right: a five-segment belt (motor at its start) with a press over its middle."""
    s = Structure("fabrication_stamping_press", 8, 4, 5)
    s.put(1, 1, 2, "create:depot")
    _press_over(s, 1, 2)
    _belt(s, 1, 2, 3, 7)
    motor(s, 3, 1, 3, "north")
    _press_over(s, 5, 2)
    return s


def fabrication_stamping_depot():
    """One Depot under a Stamping Press; motor behind it."""
    s = Structure("fabrication_stamping_depot", 5, 4, 5)
    s.put(2, 1, 2, "create:depot")
    _press_over(s, 2, 2)
    return s


def fabrication_parallel_stamping_press():
    """Three Depots in a row under a Parallel Stamping Press (master at x = 3, a lane part on each side), motor behind it.

    The scene swaps the master for the Routed tier. The press faces north, so its shaft runs along Z and the row along X.
    """
    s = Structure("fabrication_parallel_stamping_press", 7, 4, 5)
    for x in (2, 3, 4):
        s.put(x, 1, 2, "create:depot")
    _pillar(s, 3, 3)
    motor(s, 3, 3, 3, "north")
    s.put(3, 3, 2, ours("parallel_stamping_press"), facing="north")
    s.put(2, 3, 2, ours("parallel_machine_part"), axis="x", positive=False)
    s.put(4, 3, 2, ours("parallel_machine_part"), axis="x", positive=True)
    return s


def fabrication_extruder():
    """A Blaze Burner under an Extruder, a shaft and motor on top; a tank and pipe on its east side for oil."""
    s = Structure("fabrication_extruder", 6, 5, 5)
    burner(s, 2, 1, 2, "south")
    s.put(2, 2, 2, ours("extruder"))
    s.put(2, 3, 2, "create:shaft", axis="y")
    motor(s, 2, 4, 2, "down")
    s.put(4, 1, 2, "create:andesite_casing")
    tank(s, 4, 2, 2)
    pipe(s, 3, 2, 2, "west", "east")
    return s


STRUCTURES = [fabrication_stamping_press, fabrication_stamping_depot, fabrication_parallel_stamping_press,
              fabrication_extruder]

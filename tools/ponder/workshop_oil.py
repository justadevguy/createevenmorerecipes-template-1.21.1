"""Ponder structures of the Workshop update, group A: oil and fuel (read by tools/gen_ponder_structures.py).

Seed Oil Press, liquid Blaze Burner fuel, Bellows, Coke Oven, Treated Wood. Scenes: workshop/ponder/scenes/OilScenes.
"""

from gen_ponder_structures import Structure, ours, pipe, tank, motor


def seed_oil_press():
    """A press on a motor set into the base plate, a pipe east into a tank."""
    s = Structure("seed_oil_press", 5, 3, 5)
    motor(s, 1, 0, 2, "up")
    s.put(1, 1, 2, ours("seed_oil_press"))
    pipe(s, 2, 1, 2, "west", "east")
    tank(s, 3, 1, 2)
    return s


STRUCTURES = [seed_oil_press]

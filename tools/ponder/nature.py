"""Ponder structures of the Nature update (read by tools/gen_ponder_structures.py).

Scenes: nature/ponder/scenes/NatureScenes (crop_machines, genetics, sawmill, animals).
"""

from gen_ponder_structures import Structure, ours, motor


def crop_machines():
    """An 11 x 11 plate: a Crop Planter (2, 1, 5) and a Crop Harvester (8, 1, 5) on motors set into the plate, and a field of
    ripe wheat on farmland between them (x 4-6, z 3-7)."""
    s = Structure("nature/crop_machines", 11, 4, 11)
    motor(s, 2, 0, 5, "up")
    s.put(2, 1, 5, ours("crop_planter"))
    motor(s, 8, 0, 5, "up")
    s.put(8, 1, 5, ours("crop_harvester"))
    for x in (4, 5, 6):
        for z in (3, 4, 5, 6, 7):
            s.put(x, 1, z, "minecraft:farmland", moisture=7)
            s.put(x, 2, z, "minecraft:wheat", age=7)
    return s


def genetics():
    """A Seed Sorter (2, 1, 4) and a Cross-breeder (6, 1, 4), each on a motor set into the plate."""
    s = Structure("nature/genetics", 9, 3, 9)
    motor(s, 2, 0, 4, "up")
    s.put(2, 1, 4, ours("seed_sorter"))
    motor(s, 6, 0, 4, "up")
    s.put(6, 1, 4, ours("cross_breeder"))
    return s


def sawmill():
    """A Sawmill in the middle on a motor set into the plate."""
    s = Structure("nature/sawmill", 5, 3, 5)
    motor(s, 2, 0, 2, "up")
    s.put(2, 1, 2, ours("sawmill"))
    return s


def animals():
    """An Apiary (4, 1, 4) on a motor set into the plate and a Beehive (7, 1, 4) three blocks east of it."""
    s = Structure("nature/animals", 9, 3, 9)
    motor(s, 4, 0, 4, "up")
    s.put(4, 1, 4, ours("apiary"))
    s.put(7, 1, 4, "minecraft:beehive", facing="west", honey_level=0)
    return s


STRUCTURES = [crop_machines, genetics, sawmill, animals]

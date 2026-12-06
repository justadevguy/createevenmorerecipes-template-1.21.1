"""Ponder structure of the Hardware update: Machine Upgrades (read by tools/gen_ponder_structures.py).

Scene: hardware/ponder/scenes/UpgradeScenes. A Seed Oil Press on a motor set into the base plate with a pipe and tank
east of it (as in the Workshop's seed_oil_press), a chest on its south face (the Spring Loader's output) and a barrel
on its north face (the Advanced Spring Loader's input). The scene shows the chest and barrel only after the loader is
fitted on that face.
"""

from gen_ponder_structures import Structure, motor, ours, pipe, tank


def machine_upgrades():
    s = Structure("hardware/machine_upgrades", 5, 3, 5)
    motor(s, 2, 0, 2, "up")
    s.put(2, 1, 2, ours("seed_oil_press"))
    pipe(s, 3, 1, 2, "west", "east")
    tank(s, 4, 1, 2)
    s.put(2, 1, 3, "minecraft:chest", facing="south", type="single", waterlogged=False)
    s.put(2, 1, 1, "minecraft:barrel", facing="up", open=False)
    return s


STRUCTURES = [machine_upgrades]

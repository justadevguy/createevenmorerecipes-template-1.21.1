"""Ponder structures of the Armory update (read by tools/gen_ponder_structures.py).

Scenes: tacz/armory/ponder/scenes/ArmoryScenes. Structure names carry the `armory/` folder, so the files are
`ponder/armory/<name>.nbt`.

The shaft-driven machines (Rifling Bench, Ordnance Filling Station) stand at y = 2 over a shaft and a motor in the base
plate, like the Gear Hobber; the filling station has a pillar-mounted tank at x = 4 with a pipe. The Forge-Fold Anvil
stands on a lit Blaze Burner and is turned by a shaft and motor on top.
"""

from gen_ponder_structures import Structure, motor, pipe, tank, burner


def _bench(name, machine, with_tank=False):
    s = Structure(name, 5, 4, 5)
    motor(s, 2, 0, 2, "up")
    s.put(2, 1, 2, "create:shaft", axis="y")
    s.put(2, 2, 2, machine)
    if with_tank:
        s.put(4, 1, 2, "create:andesite_casing")
        tank(s, 4, 2, 2)
        pipe(s, 3, 2, 2, "west", "east")
    return s


def rifling_bench():
    return _bench("armory/rifling_bench", "createevenmorerecipes:rifling_bench")


def forge_fold_anvil():
    s = Structure("armory/forge_fold_anvil", 5, 5, 5)
    burner(s, 2, 1, 2)
    s.put(2, 2, 2, "createevenmorerecipes:forge_fold_anvil")
    s.put(2, 3, 2, "create:shaft", axis="y")
    motor(s, 2, 4, 2, "down")
    return s


def ordnance_filling():
    return _bench("armory/ordnance_filling", "createevenmorerecipes:ordnance_filling_station", with_tank=True)


def weapon_rack():
    s = Structure("armory/weapon_rack", 5, 3, 5)
    for x in (1, 2, 3):
        for y in (1, 2):
            s.put(x, y, 3, "create:andesite_casing")
    s.put(2, 1, 2, "createevenmorerecipes:weapon_rack", facing="north")
    return s


def armory_workbench():
    s = Structure("armory/armory_workbench", 5, 3, 5)
    s.put(2, 1, 2, "createevenmorerecipes:armory_workbench")
    return s


STRUCTURES = [rifling_bench, forge_fold_anvil, ordnance_filling, weapon_rack, armory_workbench]

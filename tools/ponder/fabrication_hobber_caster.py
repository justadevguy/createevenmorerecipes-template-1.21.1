"""Ponder structures of the Fabrication update: Gear Hobber and Die Caster (read by tools/gen_ponder_structures.py).

Scenes: fabrication/ponder/scenes/HobberCasterScenes. Structure names carry the `fabrication/` folder, so the files are
`ponder/fabrication/<name>.nbt`.

Both machines stand at y = 2 in the middle (x = 2, z = 2) with a pillar-mounted tank at x = 4 and a pipe between them
(the scenes show the tank only when they need it). The Hobber is turned by a shaft from below (motor in the base
plate, shaft at y = 1); the Die Caster by a shaft on top (motor at y = 4 facing down) over an Extreme Blaze Burner
(superheated, not yet Ultra: the scene lights it with a Blaze Cake).
"""

from gen_ponder_structures import Structure, motor, pipe, tank


def _side_tank(s):
    """A casing pillar at x = 4 with a tank on it, piped to the machine at x = 2, y = 2."""
    s.put(4, 1, 2, "create:andesite_casing")
    tank(s, 4, 2, 2)
    pipe(s, 3, 2, 2, "west", "east")


def _hobber(name):
    s = Structure(name, 5, 4, 5)
    motor(s, 2, 0, 2, "up")
    s.put(2, 1, 2, "create:shaft", axis="y")
    s.put(2, 2, 2, "createevenmorerecipes:gear_hobber")
    _side_tank(s)
    return s


def _caster(name):
    s = Structure(name, 5, 5, 5)
    s.put(2, 1, 2, "createevenmorerecipes:extreme_blaze_burner", facing="south", blaze="seething", ultra=False)
    s.put(2, 2, 2, "createevenmorerecipes:die_caster")
    s.put(2, 3, 2, "create:shaft", axis="y")
    motor(s, 2, 4, 2, "down")
    _side_tank(s)
    return s


def gear_hobber():
    return _hobber("fabrication/gear_hobber")


def hob_wear():
    return _hobber("fabrication/hob_wear")


def die_caster():
    return _caster("fabrication/die_caster")


def die_casting_parts():
    return _caster("fabrication/die_casting_parts")


STRUCTURES = [gear_hobber, hob_wear, die_caster, die_casting_parts]

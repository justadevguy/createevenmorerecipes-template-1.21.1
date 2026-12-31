"""Ponder structures of the Bakery update (read by tools/gen_ponder_structures.py).

Scenes: culinary/ponder/scenes/CulinaryBakeryScenes (ids `culinary/<name>`), files `ponder/culinary/<name>.nbt`. Machines are
laid out like tools/ponder/culinary.py: facing south on a motor set into the plate (y = 0), a Fluid Tank piped in from the east.

decorating: Decorating Station (2, 1, 3) with a frosting tank (4, 1, 3) piped in at (3, 1, 3).
pastry: Pastry Sheeter (2, 1, 3); Glazing Rack (7, 1, 3) with a tank (9, 1, 3) piped in at (8, 1, 3).
sourdough: Sourdough Crock (2, 1, 3) with a tank (4, 1, 3) piped in at (3, 1, 3).
chocolatier: Cooling Rack (2, 1, 3) with a tank (4, 1, 3) at (3, 1, 3); Chocolate Fountain (8, 1, 3) with a tank (10, 1, 3) at (9, 1, 3).
cakes: a Cake Stand (2, 1, 3) under a Vanilla Cake (2, 2, 3); a Chocolate Cake (5, 1, 3); a one-tier Wedding Cake (8, 1, 3).
showpieces: Birthday Cake (2, 1, 3) without a candle; Cupcake Tower (6, 1, 3); Gingerbread House (9, 1, 3); Pinata (12, 1, 3).
"""

from gen_ponder_structures import Structure, ours, pipe, tank
from ponder.culinary import machine


def rig(s, x, z):
    """A frosting tank at (x + 2, 1, z) piped into the east face of the machine at (x, 1, z)."""
    pipe(s, x + 1, 1, z, "west", "east")
    tank(s, x + 2, 1, z)


def decorating():
    s = Structure("culinary/decorating", 9, 4, 7)
    machine(s, 2, 3, "decorating_station")
    rig(s, 2, 3)
    return s


def pastry():
    s = Structure("culinary/pastry", 12, 4, 7)
    machine(s, 2, 3, "pastry_sheeter")
    machine(s, 7, 3, "glazing_rack")
    rig(s, 7, 3)
    return s


def sourdough():
    s = Structure("culinary/sourdough", 9, 4, 7)
    machine(s, 2, 3, "sourdough_crock")
    rig(s, 2, 3)
    return s


def chocolatier():
    s = Structure("culinary/chocolatier", 13, 4, 7)
    machine(s, 2, 3, "cooling_rack")
    rig(s, 2, 3)
    machine(s, 8, 3, "chocolate_fountain")
    rig(s, 8, 3)
    return s


def cakes():
    s = Structure("culinary/cakes", 11, 5, 7)
    s.put(2, 1, 3, ours("cake_stand"), domed=False)
    s.put(2, 2, 3, ours("vanilla_cake"), bites=0)
    s.put(5, 1, 3, ours("chocolate_cake"), bites=0)
    s.put(8, 1, 3, ours("wedding_cake"), tiers=1, bites=0)
    return s


def showpieces():
    s = Structure("culinary/showpieces", 15, 5, 7)
    s.put(2, 1, 3, ours("birthday_cake"), bites=0, digit=10, lit=False)
    s.put(6, 1, 3, ours("cupcake_tower"), fill=0)
    s.put(9, 1, 3, ours("gingerbread_house"), bites=0)
    s.put(12, 1, 3, ours("pinata"), hits=0)
    return s


STRUCTURES = [decorating, pastry, sourdough, chocolatier, cakes, showpieces]

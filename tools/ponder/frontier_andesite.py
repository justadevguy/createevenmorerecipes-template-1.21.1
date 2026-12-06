"""Ponder structures of the Frontier update's Andesite scenes (read by tools/gen_ponder_structures.py).

Andesite Mechanism line, Jaw Crusher, Debarker, Tanning Vat, Pottery Kiln, Horse Gin. Scenes: frontier/ponder/scenes/AndesiteScenes.
Structure names carry the `frontier/` folder, so the files are `ponder/frontier/<name>.nbt`. Every structure is a square
plate (the scenes call configureBasePlate with its size) and a Workshop-base machine stands on a creative motor set into
the base plate, shaft from below, like the Sifter's.
"""

from gen_ponder_structures import Structure, motor, ours, pipe, tank


def _funnel(s, x, y, z, facing, extracting):
    """An Andesite Funnel on the wall of a machine: `facing` points away from the machine."""
    s.put(x, y, z, "create:andesite_funnel", facing=facing, extracting=extracting)


def _machine_row(s, name):
    """A machine on a motor in the middle of a 7x7 plate: an inserting funnel west of it, an extracting funnel east of
    it with a depot in front."""
    motor(s, 3, 0, 3, "up")
    s.put(3, 1, 3, ours(name))
    _funnel(s, 2, 1, 3, "west", False)
    _funnel(s, 4, 1, 3, "east", True)
    s.put(5, 1, 3, "create:depot")


def andesite_mechanism():
    """A sequenced assembly line along X on a 7x7 plate: four Depots (x = 1..4, z = 2); a Deployer over each of the
    first three (facing down) and a Mechanical Press over the fourth, every one with a motor behind it (z = 3) on a
    casing pillar."""
    s = Structure("frontier/andesite_mechanism", 7, 5, 7)
    for x in range(1, 5):
        s.put(x, 1, 2, "create:depot")
        s.put(x, 1, 3, "create:andesite_casing")
        s.put(x, 2, 3, "create:andesite_casing")
        motor(s, x, 3, 3, "north")
    for x in range(1, 4):
        s.put(x, 3, 2, "create:deployer", facing="down", axis_along_first=False)
    s.put(4, 3, 2, "create:mechanical_press", facing="north")
    return s


def jaw_crusher():
    """The Jaw Crusher on a motor, a funnel in on the west and out on the east with a depot."""
    s = Structure("frontier/jaw_crusher", 7, 3, 7)
    _machine_row(s, "jaw_crusher")
    return s


def debarking():
    """The Debarker on a motor with funnels and a depot, and the uses of Bark on the row behind it (z = 5, shown
    later): a Furnace (x = 1) and a block of Bark Mulch (x = 5)."""
    s = Structure("frontier/debarking", 7, 3, 7)
    _machine_row(s, "debarker")
    s.put(1, 1, 5, "minecraft:furnace", facing="south", lit=False)
    s.put(5, 1, 5, ours("bark_mulch"))
    return s


def tanning_vat():
    """The Tanning Vat on a motor (funnel in on the west, funnel out on the east with a depot). Behind it (north, z = 1)
    a Tannin supply: a Basin under a Mechanical Mixer (motor beside it) at x = 5, a pipe west into a tank at x = 3, and
    a pipe south from that tank into the vat."""
    s = Structure("frontier/tanning_vat", 7, 5, 7)
    _machine_row(s, "tanning_vat")
    pipe(s, 3, 1, 2, "north", "south")
    tank(s, 3, 1, 1)
    pipe(s, 4, 1, 1, "west", "east")
    s.put(5, 1, 1, "create:basin")
    s.put(5, 3, 1, "create:mechanical_mixer", axis="x")
    motor(s, 6, 3, 1, "west")
    return s


def pottery_kiln():
    """A Pottery Kiln (door north) on the plate. West: a pipe and a tank feeding the fuel tank. East: a Bellows
    blowing west into it with its motor behind. South: a pipe and a tank taking the Creosote."""
    s = Structure("frontier/pottery_kiln", 7, 3, 7)
    s.put(3, 1, 3, ours("pottery_kiln"), facing="north", lit=False)
    pipe(s, 2, 1, 3, "west", "east")
    tank(s, 1, 1, 3)
    s.put(4, 1, 3, ours("bellows"), facing="west")
    motor(s, 5, 1, 3, "west")
    pipe(s, 3, 1, 4, "north", "south")
    tank(s, 3, 1, 5)
    return s


def horse_gin():
    """The Horse Gin in the middle of a 9x9 plate (room for the animal's 3 block circle), with a shaft out of its top."""
    s = Structure("frontier/horse_gin", 9, 4, 9)
    s.put(4, 1, 4, ours("horse_gin"))
    s.put(4, 2, 4, "create:shaft", axis="y")
    s.put(4, 3, 4, "create:shaft", axis="y")
    return s


STRUCTURES = [andesite_mechanism, jaw_crusher, debarking, tanning_vat, pottery_kiln, horse_gin]

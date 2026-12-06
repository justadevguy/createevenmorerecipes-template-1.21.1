"""Ponder structures of the Workshop update, group B: textiles and farming (read by tools/gen_ponder_structures.py).

Mechanical Loom, Rope, Bulk Drying, Composter Drum, Rich Compost. Scenes: workshop/ponder/scenes/FarmScenes.
"""

from gen_ponder_structures import Structure, ours, pipe, tank, motor


def mechanical_loom():
    """A loom on a motor set into the base plate, a pipe east into a tank (the Plant Oil for Waterproof Canvas)."""
    s = Structure("mechanical_loom", 5, 3, 5)
    motor(s, 1, 0, 2, "up")
    s.put(1, 1, 2, ours("mechanical_loom"))
    pipe(s, 2, 1, 2, "west", "east")
    tank(s, 3, 1, 2)
    return s


def rope():
    """A pillar with a ledge, a strand of rope hanging from the ledge (x = 2), and a pool of water around its foot.

    The strand is four long; the scene shows its top two, then adds the others one by one.
    """
    s = Structure("rope", 5, 6, 5)
    for y in range(1, 6):
        s.put(0, y, 2, "minecraft:stone_bricks")
    s.put(1, 5, 2, "minecraft:stone_bricks")
    s.put(2, 5, 2, "minecraft:stone_bricks")
    for y in (4, 3, 2, 1):
        s.put(2, y, 2, ours("rope"), waterlogged=False)
    for x in (1, 2, 3):
        for z in (1, 2, 3):
            if (x, z) != (2, 2):
                s.put(x, 1, z, "minecraft:water", level=0)
    return s


def bulk_drying():
    """An Encased Fan blowing east (x = 1) from a motor, a Hay Block in the current (x = 3), two depots set into the floor."""
    s = Structure("bulk_drying", 7, 3, 7)
    motor(s, 0, 1, 3, "east")
    s.put(1, 1, 3, "create:encased_fan", facing="east")
    s.put(3, 1, 3, "minecraft:hay_block", axis="y")
    s.put(4, 0, 3, "create:depot")
    s.put(5, 0, 3, "create:depot")
    return s


def composter_drum():
    """A drum on a motor set into the base plate, a pipe east into a tank, and a pipe on from the tank to a Blaze Burner."""
    s = Structure("composter_drum", 5, 3, 5)
    motor(s, 1, 0, 2, "up")
    s.put(1, 1, 2, ours("composter_drum"))
    pipe(s, 2, 1, 2, "west", "east")
    tank(s, 3, 1, 2)
    pipe(s, 3, 1, 3, "north", "east")
    s.put(4, 1, 3, "create:blaze_burner", facing="west", blaze="smouldering")
    return s


def rich_compost():
    """A drum at the back (x = 1, z = 1) and a row of beds in front (z = 3): dirt, grass, wheat with a dispenser."""
    s = Structure("rich_compost", 9, 4, 5)
    motor(s, 1, 0, 1, "up")
    s.put(1, 1, 1, ours("composter_drum"))
    s.put(2, 1, 3, "minecraft:dirt")
    s.put(2, 2, 3, "minecraft:oak_sapling", stage=0)
    s.put(4, 1, 3, "minecraft:grass_block", snowy=False)
    s.put(6, 1, 3, "minecraft:farmland", moisture=7)
    s.put(6, 2, 3, "minecraft:wheat", age=2)
    s.put(7, 1, 3, "minecraft:stone_bricks")
    s.put(7, 2, 3, "minecraft:dispenser", facing="west", triggered=False)
    return s


STRUCTURES = [mechanical_loom, rope, bulk_drying, composter_drum, rich_compost]

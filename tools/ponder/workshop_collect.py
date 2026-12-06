"""Ponder structures of the Workshop update, group D: collection (read by tools/gen_ponder_structures.py).

Kinetic Sifter, Honey Extractor, Apiary Frames, Item Vacuums, Mechanical Fisher.
Scenes: workshop/ponder/scenes/CollectionScenes.
"""

from gen_ponder_structures import Structure, ours, pipe, tank, motor


def _funnel(s, x, y, z, facing, extracting):
    """An Andesite Funnel on the wall of a machine: `facing` points away from the machine."""
    s.put(x, y, z, "create:andesite_funnel", facing=facing, extracting=extracting)


def kinetic_sifter():
    """A sifter on a motor set into the base plate; an inserting funnel west of it, an extracting funnel east of it
    with a depot in front."""
    s = Structure("kinetic_sifter", 7, 3, 7)
    motor(s, 3, 0, 3, "up")
    s.put(3, 1, 3, ours("kinetic_sifter"))
    _funnel(s, 2, 1, 3, "west", False)
    _funnel(s, 4, 1, 3, "east", True)
    s.put(5, 1, 3, "create:depot")
    return s


def honey_extractor():
    """An extractor in the middle of a 9x9 plate on a motor set into the base plate; a pipe and a tank south of it for
    the honey. Hives at growing distances, all at honey level 5: two within the starting reach of 2 (east and north,
    the north one on a log), one 3 away (on a log), a bee nest 4 away."""
    s = Structure("honey_extractor", 9, 5, 9)
    motor(s, 4, 0, 4, "up")
    s.put(4, 1, 4, ours("honey_extractor"))
    pipe(s, 4, 1, 5, "north", "south")
    tank(s, 4, 1, 6)
    s.put(6, 1, 4, "minecraft:beehive", facing="south", honey_level=5)
    s.put(4, 1, 2, "minecraft:oak_log", axis="y")
    s.put(4, 2, 2, "minecraft:beehive", facing="south", honey_level=5)
    s.put(7, 1, 4, "minecraft:oak_log", axis="y")
    s.put(7, 2, 4, "minecraft:beehive", facing="south", honey_level=5)
    s.put(0, 1, 1, "minecraft:bee_nest", facing="south", honey_level=5)
    return s


def apiary_frame():
    """Row z = 2: a bee nest and a beehive on logs (the frame demonstration) and an extractor on a motor, two blocks
    east of the hive. Row z = 6: an Encased Fan blowing west through sugar cane into a hive, with a Fan Extension on
    its north side and the motors."""
    s = Structure("apiary_frame", 9, 4, 9)
    # Nest and hive on logs.
    s.put(1, 1, 2, "minecraft:oak_log", axis="y")
    s.put(1, 2, 2, "minecraft:bee_nest", facing="south", honey_level=5)
    s.put(3, 1, 2, "minecraft:oak_log", axis="y")
    s.put(3, 2, 2, "minecraft:beehive", facing="south", honey_level=5)
    # The extractor, 2 blocks from the hive.
    motor(s, 5, 0, 2, "up")
    s.put(5, 1, 2, ours("honey_extractor"))
    # Fan row.
    s.put(3, 1, 6, "minecraft:beehive", facing="east", honey_level=2)
    s.put(5, 1, 6, "minecraft:sugar_cane", age=0)
    s.put(7, 1, 6, "create:encased_fan", facing="west")
    motor(s, 8, 1, 6, "west")
    s.put(7, 1, 5, ours("fan_extension"), facing="south")
    motor(s, 7, 1, 4, "south")
    return s


def item_vacuum():
    """A vacuum in the middle of a 9x9 plate on a motor set into the base plate; an extracting funnel east of it with
    a depot in front."""
    s = Structure("item_vacuum", 9, 5, 9)
    motor(s, 4, 0, 4, "up")
    s.put(4, 1, 4, ours("andesite_item_vacuum"))
    _funnel(s, 5, 1, 4, "east", True)
    s.put(6, 1, 4, "create:depot")
    return s


def mechanical_fisher():
    """A 7x7 slab with a pool: the middle 3x3 is water, the ring around it (mud bricks) is dug out later for the
    Compressed Fisher's 5x5. The Fisher hangs above the middle with a motor on top; a pipe and a tank east of it feed
    Molten Blaze."""
    s = Structure("mechanical_fisher", 7, 5, 7)
    for x in range(7):
        for z in range(7):
            outer = x in (0, 6) or z in (0, 6)
            inner_ring = not outer and (x in (1, 5) or z in (1, 5))
            if outer:
                s.put(x, 1, z, "minecraft:stone_bricks")
            elif inner_ring:
                s.put(x, 1, z, "minecraft:mud_bricks")
            else:
                s.put(x, 1, z, "minecraft:water", level=0)
    s.put(3, 2, 3, ours("mechanical_fisher"), facing="down")
    motor(s, 3, 3, 3, "down")
    pipe(s, 4, 2, 3, "west", "east")
    pipe(s, 5, 2, 3, "west", "east")
    tank(s, 6, 2, 3)
    return s


STRUCTURES = [kinetic_sifter, honey_extractor, apiary_frame, item_vacuum, mechanical_fisher]

"""Ponder structures of the Frontier update's Copper tier: Copper Kettle, Pot Still, Bulk Weathering, Irrigation
Sprinkler, Storm Collector (read by tools/gen_ponder_structures.py).

Scenes: frontier/ponder/scenes/CopperScenes (copper_kettle, pot_still, bulk_weathering, irrigation_sprinkler, storm_collector). Structure
names carry the `frontier/` folder, so the files are `ponder/frontier/<name>.nbt`.
"""

from gen_ponder_structures import Structure, burner, motor, ours, pipe, shaft, speedometer, tank


def copper_kettle():
    """The Kettle (door north, shaft out of the back to the south) with a speedometer at the end of its shaft line,
    a water tank east on a pipe, a Plant Oil tank above on a pipe, and a Bellows with its motor west (shown late)."""
    s = Structure("frontier/copper_kettle", 9, 5, 9)
    s.put(3, 1, 3, ours("copper_kettle"), facing="north", lit=False)
    shaft(s, 3, 1, 4, "z")
    shaft(s, 3, 1, 5, "z")
    speedometer(s, 3, 1, 6, "z")
    pipe(s, 4, 1, 3, "west", "east")
    tank(s, 5, 1, 3)
    pipe(s, 3, 2, 3, "up", "down")
    tank(s, 3, 3, 3)
    s.put(2, 1, 3, ours("bellows"), facing="east")
    motor(s, 1, 1, 3, "east")
    return s


def pot_still():
    """A Basin under a Mechanical Mixer (motor beside it) on the left, a pipe into the Pot Still at x = 5 which sits on
    a Blaze Burner, and a pipe out to a tank on the right. The Still faces north."""
    s = Structure("frontier/pot_still", 9, 6, 9)
    s.put(1, 1, 3, "create:andesite_casing")
    s.put(1, 2, 3, "create:basin")
    s.put(1, 4, 3, "create:mechanical_mixer", axis="x")
    motor(s, 2, 4, 3, "west")
    pipe(s, 2, 2, 3, "west", "east")
    pipe(s, 3, 2, 3, "west", "east")
    pipe(s, 4, 2, 3, "west", "east")
    burner(s, 5, 1, 3, "north")
    s.put(5, 2, 3, ours("pot_still"), facing="north")
    pipe(s, 6, 2, 3, "west", "east")
    s.put(7, 1, 3, "create:andesite_casing")
    tank(s, 7, 2, 3)
    return s


def bulk_weathering():
    """An Encased Fan blowing east (x = 1) from a motor, an Oxidized Copper Grate in the current (x = 3), two depots set
    into the floor (x = 4 and 5)."""
    s = Structure("frontier/bulk_weathering", 7, 3, 7)
    motor(s, 0, 1, 3, "east")
    s.put(1, 1, 3, "create:encased_fan", facing="east")
    s.put(3, 1, 3, "minecraft:oxidized_copper_grate", waterlogged=False)
    s.put(4, 0, 3, "create:depot")
    s.put(5, 0, 3, "create:depot")
    return s


def irrigation_sprinkler():
    """A 15 x 15 plate with the Sprinkler in the middle (7, 1, 7) on a motor set into the plate, a pipe and a tank west
    of it, three dry farmland rows of wheat east of it at distance 2 (x = 9), 4 (x = 11) and 7 (x = 14), and two fires
    south of it at distance 3 (z = 10) and 6 (z = 13)."""
    s = Structure("frontier/irrigation_sprinkler", 15, 4, 15)
    motor(s, 7, 0, 7, "up")
    s.put(7, 1, 7, ours("irrigation_sprinkler"))
    pipe(s, 6, 1, 7, "west", "east")
    tank(s, 5, 1, 7)
    for x in (9, 11, 14):
        for z in (6, 7, 8):
            s.put(x, 1, z, "minecraft:farmland", moisture=0)
            s.put(x, 2, z, "minecraft:wheat", age=0)
    for z in (10, 13):
        s.put(7, 1, z, "minecraft:fire", age=0, north=False, south=False, east=False, west=False, up=False)
    return s


def storm_collector():
    """The Storm Collector in the middle (4, 1, 4) with a Lightning Rod standing up on it, a Comparator north of it
    (facing away from it) into a Redstone Lamp, and on the west and east sides a Funnel each (input facing west,
    output facing east) with a Depot beyond it."""
    s = Structure("frontier/storm_collector", 9, 6, 9)
    s.put(4, 1, 4, ours("storm_collector"), charge_level=0)
    s.put(4, 2, 4, "minecraft:lightning_rod", facing="up", powered=False, waterlogged=False)
    s.put(4, 1, 3, "minecraft:comparator", facing="north", mode="compare", powered=False)
    s.put(4, 1, 2, "minecraft:redstone_lamp", lit=False)
    s.put(3, 1, 4, "create:andesite_funnel", facing="west", extracted=False, powered=False, waterlogged=False)
    s.put(2, 1, 4, "create:depot")
    s.put(5, 1, 4, "create:andesite_funnel", facing="east", extracted=True, powered=False, waterlogged=False)
    s.put(6, 1, 4, "create:depot")
    return s


STRUCTURES = [copper_kettle, pot_still, bulk_weathering, irrigation_sprinkler, storm_collector]

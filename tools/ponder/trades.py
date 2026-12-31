"""Ponder structures of the Trades (Workshop Machines) update (read by tools/gen_ponder_structures.py).

Scenes: trades/ponder/scenes/TradesScenes (ids `trades/<name>`), files `ponder/trades/<name>.nbt`. A structure holds the finished
build; the scene shows it piece by piece and sets what only the server would do. Benches are turned from below by a motor set
into the plate and have no facing. Grilles of the portcullis are placed by the scene, not stored here.
"""

from gen_ponder_structures import Structure, lever, motor, ours, pipe, tank


def bench(s, x, z, block):
    motor(s, x, 0, z, "up")
    s.put(x, 1, z, ours(block))


def wire(s, x, y, z, power=0):
    s.put(x, y, z, "minecraft:redstone_wire", east="side", west="side", north="none", south="none", power=power)


def comparator(s, x, y, z, facing):
    s.put(x, y, z, "minecraft:comparator", facing=facing, mode="compare", powered=False)


def lamp(s, x, y, z):
    s.put(x, y, z, "minecraft:redstone_lamp", lit=False)


def powered_bench():
    s = Structure("trades/powered_bench", 11, 3, 7)
    bench(s, 2, 3, "thresher")
    bench(s, 5, 3, "compressed_thresher")
    bench(s, 8, 3, "supercompressed_thresher")
    return s


def minecart_station():
    s = Structure("trades/minecart_station", 9, 3, 7)
    for x in range(9):
        s.put(x, 1, 3, "minecraft:rail", shape="east_west")
    s.put(4, 1, 4, ours("minecart_station"), facing="north", unload=False)
    s.put(4, 1, 5, "minecraft:chest", facing="north")
    lever(s, 3, 1, 4)
    return s


def archimedes_screw():
    s = Structure("trades/archimedes_screw", 5, 5, 5)
    for x, z in ((1, 1), (2, 1), (3, 1), (1, 2), (3, 2), (1, 3), (2, 3), (3, 3)):
        s.put(x, 1, z, "minecraft:glass")
    s.put(2, 1, 2, "minecraft:water", level=0)
    s.put(2, 2, 2, ours("archimedes_screw"), facing="east")
    motor(s, 3, 2, 2, "west")
    tank(s, 2, 3, 2)
    return s


def water_clock():
    s = Structure("trades/water_clock", 7, 3, 7)
    s.put(3, 1, 3, ours("water_clock"), powered=False)
    comparator(s, 2, 1, 3, "east")
    wire(s, 4, 1, 3)
    lamp(s, 5, 1, 3)
    return s


def portcullis_winch():
    s = Structure("trades/portcullis_winch", 9, 6, 7)
    for y in (1, 2, 3):
        s.put(3, y, 3, "minecraft:stone_bricks")
        s.put(5, y, 3, "minecraft:stone_bricks")
    s.put(4, 4, 3, ours("portcullis_winch"), facing="east")
    motor(s, 5, 4, 3, "west")
    lever(s, 3, 4, 3)
    return s


def sand_filter():
    s = Structure("trades/sand_filter", 7, 3, 7)
    bench(s, 2, 3, "sand_filter_bed")
    pipe(s, 3, 1, 3, "west", "east")
    tank(s, 4, 1, 3)
    return s


def heliograph():
    s = Structure("trades/heliograph", 11, 3, 7)
    lever(s, 0, 1, 3)
    s.put(1, 1, 3, ours("heliograph"), facing="east", sending=False, receiving=False)
    s.put(8, 1, 3, ours("heliograph"), facing="west", sending=False, receiving=False)
    lamp(s, 9, 1, 3)
    return s


def barrel_organ():
    s = Structure("trades/barrel_organ", 9, 3, 7)
    bench(s, 2, 3, "roll_punch")
    s.put(5, 1, 3, ours("barrel_organ"), facing="east")
    motor(s, 6, 1, 3, "west")
    lever(s, 5, 1, 2)
    return s


def locksmith():
    s = Structure("trades/locksmith", 11, 4, 7)
    bench(s, 2, 3, "locksmiths_bench")
    for y in (1, 2):
        s.put(6, y, 3, "minecraft:stone_bricks")
        s.put(8, y, 3, "minecraft:stone_bricks")
    s.put(7, 1, 3, ours("locked_gate"), axis="x", open=False)
    s.put(7, 2, 3, "minecraft:stone_bricks")
    return s


def tree_feller():
    s = Structure("trades/tree_feller", 7, 7, 7)
    s.put(2, 1, 3, ours("tree_feller"), facing="east")
    motor(s, 2, 1, 2, "south")
    for x in (3, 4, 5):
        for z in (2, 3, 4):
            for y in (4, 5):
                if y == 4 or (x, z) != (3, 2):
                    s.put(x, y, z, "minecraft:oak_leaves", distance=1, persistent=False, waterlogged=False)
    for y in (2, 3, 4):
        s.put(3, y, 3, "minecraft:oak_log", axis="y")
    s.put(3, 1, 3, "minecraft:oak_log", axis="y")
    return s


def carillon():
    s = Structure("trades/carillon", 7, 3, 7)
    s.put(3, 1, 3, ours("carillon"), power=0)
    wire(s, 4, 1, 3)
    lever(s, 5, 1, 3)
    return s


def tally_counter():
    s = Structure("trades/tally_counter", 7, 3, 7)
    lever(s, 1, 1, 3)
    s.put(2, 1, 3, ours("tally_counter"), count=0, powered=False)
    comparator(s, 3, 1, 3, "west")
    wire(s, 4, 1, 3)
    return s


def telescope():
    s = Structure("trades/telescope", 5, 3, 5)
    s.put(2, 1, 2, ours("telescope"))
    return s


def clockwork_timer():
    s = Structure("trades/clockwork_timer", 7, 3, 7)
    s.put(3, 1, 3, ours("clockwork_timer"), facing="east", powered=False)
    motor(s, 4, 1, 3, "west")
    comparator(s, 2, 1, 3, "east")
    s.put(3, 1, 2, "minecraft:redstone_wire", north="side", south="side", east="none", west="none", power=0)
    lamp(s, 3, 1, 1)
    return s


STRUCTURES = [powered_bench, minecart_station, archimedes_screw, water_clock, portcullis_winch, sand_filter, heliograph,
              barrel_organ, locksmith, tree_feller, carillon, tally_counter, telescope, clockwork_timer]

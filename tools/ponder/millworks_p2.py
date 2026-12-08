"""Ponder structures of the Millworks update, group P2: logistics, railway, kinetics, instruments (read by
tools/gen_ponder_structures.py).

Scenes: millworks/ponder/scenes/MillworksLogisticsScenes. Structure names carry the `millworks/` folder, so the files are
`ponder/millworks/<name>.nbt`. Every scene shows its structure piece by piece, so a structure holds the finished build.

pneumatic_tubes: z = 3 row: chest (0), extract endpoint (1), tubes (2, 3), junction (4, output north), tubes (5, 6),
  insert endpoint (7), chest (8); a north branch endpoint (4,1,2) + chest (4,1,1); an Encased Fan (3,1,4) with a motor
  behind it; an Air Compressor (6,1,4) with a motor behind it (its tube connection is added by the scene).
bucket_elevator: motor + shaft along x at z = 2, a four-high column at x = 2 (outlet south), chest in front of the top,
  hopper + chest feeding the bottom from the east, Item Counter on top of the output chest.
semaphore_signal: Andesite track along x at z = 3, a Semaphore at (2,1,2), a Railway Crossing Gate at (5,1,2), a Buffer
  Stop at the east end.
water_crane: tank, pump, Water Crane (facing east) and a stand-in carriage (casing, fluid tank, casing) on a track.
bronze_bushing: motor, shafts, two bushings and a stressometer along x at z = 2.
scissor_lift: motor + shaft into a Scissor Lift (axis x) carrying a 3x3 stone brick platform with a chest.
engine_telegraph: two telegraphs facing south at z = 2 and a lamp next to the receiver.
"""

from gen_ponder_structures import Structure, motor, ours, shaft, stressometer, tank


def tube(s, x, y, z, *sides):
    props = {d: (d in sides) for d in ("up", "down", "north", "south", "east", "west")}
    s.put(x, y, z, ours("pneumatic_tube"), **props)


def junction(s, x, y, z, output, *sides):
    props = {d: (d in sides) for d in ("up", "down", "north", "south", "east", "west")}
    s.put(x, y, z, ours("pneumatic_tube_junction"), output=output, **props)


def endpoint(s, x, y, z, facing, mode, *sides):
    props = {d: (d in sides) for d in ("up", "down", "north", "south", "east", "west")}
    s.put(x, y, z, ours("pneumatic_tube_endpoint"), facing=facing, mode=mode, **props)


def chest(s, x, y, z, facing):
    s.put(x, y, z, "minecraft:chest", facing=facing, type="single", waterlogged=False)


def pneumatic_tubes():
    s = Structure("millworks/pneumatic_tubes", 9, 4, 6)
    chest(s, 0, 1, 3, "east")
    endpoint(s, 1, 1, 3, "west", "extract", "east")
    tube(s, 2, 1, 3, "west", "east")
    tube(s, 3, 1, 3, "west", "east")
    junction(s, 4, 1, 3, "north", "west", "east", "north")
    tube(s, 5, 1, 3, "west", "east")
    tube(s, 6, 1, 3, "west", "east")
    endpoint(s, 7, 1, 3, "east", "insert", "west")
    chest(s, 8, 1, 3, "west")
    endpoint(s, 4, 1, 2, "north", "insert", "south")
    chest(s, 4, 1, 1, "south")
    s.put(3, 1, 4, "create:encased_fan", facing="north")
    motor(s, 3, 1, 5, "north")
    s.put(6, 1, 4, ours("air_compressor"), facing="north")
    motor(s, 6, 1, 5, "north")
    return s


def bucket_elevator():
    s = Structure("millworks/bucket_elevator", 6, 7, 5)
    motor(s, 0, 1, 2, "east")
    shaft(s, 1, 1, 2, "x")
    s.put(2, 1, 2, ours("bucket_elevator"), facing="south", part="bottom")
    s.put(2, 2, 2, ours("bucket_elevator"), facing="south", part="middle")
    s.put(2, 3, 2, ours("bucket_elevator"), facing="south", part="middle")
    s.put(2, 4, 2, ours("bucket_elevator"), facing="south", part="top")
    chest(s, 2, 4, 3, "north")
    s.put(2, 5, 3, ours("item_counter"), facing="down", powered=False)
    s.put(3, 1, 2, "minecraft:hopper", facing="west", enabled=True)
    chest(s, 3, 2, 2, "west")
    return s


def track(s, x, y, z, shape):
    s.put(x, y, z, "create:track", shape=shape, has_be=False, waterlogged=False)


def semaphore_signal():
    s = Structure("millworks/semaphore_signal", 9, 5, 6)
    for x in range(8):
        track(s, x, 1, 3, "xo")
    s.put(2, 1, 2, ours("semaphore_signal"), half="lower", facing="south", aspect="stop")
    s.put(2, 2, 2, ours("semaphore_signal"), half="upper", facing="south", aspect="stop")
    s.put(5, 1, 2, ours("railway_crossing_gate"), facing="south", closed=False, lit=False)
    s.put(8, 1, 3, ours("buffer_stop"), facing="west")
    return s


def water_crane():
    s = Structure("millworks/water_crane", 8, 6, 7)
    tank(s, 0, 1, 3)
    s.put(1, 1, 3, "create:mechanical_pump", facing="east")
    motor(s, 1, 1, 4, "north")
    s.put(2, 1, 3, ours("water_crane"), part="bottom", facing="east", filling=False)
    s.put(2, 2, 3, ours("water_crane"), part="middle", facing="east", filling=False)
    s.put(2, 3, 3, ours("water_crane"), part="top", facing="east", filling=False)
    for z in range(1, 6):
        track(s, 5, 1, z, "zo")
    s.put(5, 2, 2, "create:railway_casing")
    s.put(5, 2, 3, "create:fluid_tank", top=True, bottom=True, shape="window")
    s.put(5, 2, 4, "create:railway_casing")
    return s


def bronze_bushing():
    s = Structure("millworks/bronze_bushing", 9, 3, 5)
    motor(s, 0, 1, 2, "east")
    shaft(s, 1, 1, 2, "x")
    s.put(2, 1, 2, ours("bronze_shaft_bushing"), axis="x", greased=False)
    shaft(s, 3, 1, 2, "x")
    s.put(4, 1, 2, ours("bronze_shaft_bushing"), axis="x", greased=False)
    shaft(s, 5, 1, 2, "x")
    stressometer(s, 6, 1, 2)
    shaft(s, 7, 1, 2, "x")
    return s


def scissor_lift():
    s = Structure("millworks/scissor_lift", 7, 9, 5)
    motor(s, 1, 1, 2, "east")
    shaft(s, 2, 1, 2, "x")
    s.put(3, 1, 2, ours("scissor_lift"), axis="x")
    for x in (2, 3, 4):
        for z in (1, 2, 3):
            s.put(x, 2, z, "minecraft:stone_bricks")
    chest(s, 3, 3, 2, "south")
    return s


def engine_telegraph():
    s = Structure("millworks/engine_telegraph", 9, 4, 5)
    s.put(1, 1, 2, ours("engine_order_telegraph"), facing="south")
    s.put(7, 1, 2, ours("engine_order_telegraph"), facing="south")
    s.put(8, 1, 2, "minecraft:redstone_lamp", lit=False)
    return s


STRUCTURES = [pneumatic_tubes, bucket_elevator, semaphore_signal, water_crane, bronze_bushing, scissor_lift,
              engine_telegraph]

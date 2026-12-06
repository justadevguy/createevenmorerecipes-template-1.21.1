"""Ponder structures of the Infrastructure update, group P1: fluid instruments and the Faucet (read by
tools/gen_ponder_structures.py).

Scenes: infrastructure/ponder/scenes/InstrumentScenes (pressure_gauge, flow_meter, relief_valve, fluid_manifold, faucet).
Structure names carry the `infrastructure/` folder, so the files are `ponder/infrastructure/<name>.nbt`. Every scene
shows its structure piece by piece, so the structure holds the finished build.

Pressure gauge: a tank at (3,1,2) with a gauge on its south face (3,1,3), a comparator + lamp east of the gauge and a Display
Link on top of it; below that a Create pump line (z = 6) with a gauge on the south side of the pipe at (3,1,6).
Flow meter: x row at z = 2: Steel tank, Steel pump (motor on its south side), Steel pipes, the meter at (4,1,2), Steel tank.
Relief valve: x row at z = 2: Steel tank, valve (facing east) at (2,1,2), Steel pump (3,1,2), pipe, overflow tank.
Manifold: Steel tank -> pump -> pipes -> manifold at (4,1,3) (input face west) with four Create tanks around it.
Faucet: two tanks on pedestals at y = 2, a Faucet south of each, a Basin and a Cauldron below them, a redstone block.
"""

from gen_ponder_structures import Structure, ours, motor, pipe, tank


def steel_pipe(s, x, y, z, *sides):
    props = {d: (d in sides) for d in ("up", "down", "north", "south", "east", "west")}
    s.put(x, y, z, ours("steel_fluid_pipe"), **props)


def steel_tank(s, x, y, z):
    s.put(x, y, z, ours("steel_fluid_tank"), top=True, bottom=True, shape="window")


def pressure_gauge():
    s = Structure("infrastructure/pressure_gauge", 9, 4, 9)
    # Tank with a gauge, a comparator and lamp, and a Display Link.
    tank(s, 3, 1, 2)
    s.put(3, 1, 3, ours("pressure_gauge"), facing="south", reading=0)
    s.put(4, 1, 3, "minecraft:comparator", facing="west", mode="compare", powered=False)
    s.put(5, 1, 3, "minecraft:redstone_lamp", lit=False)
    s.put(3, 2, 3, "create:display_link", facing="up")
    # A pump line: tank, pump (motor on its south side), pipes with a gauge, tank.
    tank(s, 0, 1, 6)
    s.put(1, 1, 6, "create:mechanical_pump", facing="east")
    motor(s, 1, 1, 7, "north")
    for x in (2, 3, 4, 5):
        pipe(s, x, 1, 6, "west", "east")
    s.put(3, 1, 7, ours("pressure_gauge"), facing="south", reading=0)
    tank(s, 6, 1, 6)
    return s


def flow_meter():
    s = Structure("infrastructure/flow_meter", 8, 4, 5)
    steel_tank(s, 0, 1, 2)
    s.put(1, 1, 2, ours("steel_mechanical_pump"), facing="east")
    motor(s, 1, 1, 3, "north")
    steel_pipe(s, 2, 1, 2, "west", "east")
    steel_pipe(s, 3, 1, 2, "west", "east")
    s.put(4, 1, 2, ours("flow_meter"), axis="x", reading=0)
    steel_pipe(s, 5, 1, 2, "west", "east")
    steel_pipe(s, 6, 1, 2, "west", "east")
    steel_tank(s, 7, 1, 2)
    return s


def relief_valve():
    s = Structure("infrastructure/relief_valve", 8, 4, 5)
    steel_tank(s, 0, 1, 2)
    s.put(1, 1, 2, ours("relief_valve"), facing="east", open=False)
    s.put(2, 1, 2, ours("steel_mechanical_pump"), facing="east")
    motor(s, 2, 1, 3, "north")
    steel_pipe(s, 3, 1, 2, "west", "east")
    steel_pipe(s, 4, 1, 2, "west", "east")
    steel_pipe(s, 5, 1, 2, "west", "east")
    steel_tank(s, 6, 1, 2)
    return s


def fluid_manifold():
    s = Structure("infrastructure/fluid_manifold", 8, 4, 7)
    steel_tank(s, 0, 1, 3)
    s.put(1, 1, 3, ours("steel_mechanical_pump"), facing="east")
    motor(s, 1, 1, 4, "north")
    steel_pipe(s, 2, 1, 3, "west", "east")
    steel_pipe(s, 3, 1, 3, "west", "east")
    s.put(4, 1, 3, ours("fluid_manifold"), facing="west")
    tank(s, 4, 1, 2)
    tank(s, 4, 1, 4)
    tank(s, 5, 1, 3)
    tank(s, 4, 2, 3)
    return s


def faucet():
    s = Structure("infrastructure/faucet", 8, 5, 6)
    for x in (2, 5):
        s.put(x, 1, 2, "create:andesite_casing")
        tank(s, x, 2, 2)
        s.put(x, 2, 3, ours("faucet"), facing="south", open=False, powered=False)
    s.put(2, 1, 3, "create:basin", facing="down")
    s.put(5, 1, 3, "minecraft:cauldron")
    s.put(6, 2, 3, "minecraft:redstone_block")
    return s


STRUCTURES = [pressure_gauge, flow_meter, relief_valve, fluid_manifold, faucet]

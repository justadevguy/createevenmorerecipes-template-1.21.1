"""Ponder structures of the Infrastructure update, group P2: Sprinkler, fire safety, Steam Vent, Incinerator, E-Stop
(read by tools/gen_ponder_structures.py).

Scenes: infrastructure/ponder/scenes/SafetyScenes (sprinkler, fire_safety, steam_vent, incinerator, emergency_stop).
Structure names carry the `infrastructure/` folder, so the files are `ponder/infrastructure/<name>.nbt`.
Everything the scene reveals later (fires, power, water, heat) is a blockstate the scene sets by hand; the structure
holds the finished machine in its idle state.
"""

from gen_ponder_structures import Structure, lever, motor, ours, pipe, shaft, speedometer, tank


def sprinkler():
    """9x6x9. A ceiling beam (y 5, x 1..4, z 4) with the Sprinkler hanging under its end at (4, 4, 4), a pipe along
    y 4 to a Fluid Tank on a pillar at (1, 4, 4), and a 5x5 wheat field on farmland (x, z 2..6) below."""
    s = Structure("infrastructure/sprinkler", 9, 6, 9)
    for x in range(1, 5):
        s.put(x, 5, 4, "minecraft:stone_bricks")
    s.put(4, 4, 4, ours("sprinkler"), facing="down", powered=False, active=False)
    pipe(s, 3, 4, 4, "east", "west")
    pipe(s, 2, 4, 4, "east", "west")
    tank(s, 1, 4, 4)
    for y in (1, 2, 3):
        s.put(1, y, 4, "minecraft:stone_bricks")
    for x in range(2, 7):
        for z in range(2, 7):
            s.put(x, 1, z, "minecraft:farmland", moisture=0)
            s.put(x, 2, z, "minecraft:wheat", age=0)
    return s


def fire_safety():
    """8x6x8. A low ceiling beam (y 4, x 2..4, z 1) with the Smoke Detector at (2, 3, 1) and a Factory Siren hanging
    at (3, 3, 1); redstone dust steps down from the detector (2, 3, 2) -> (2, 2, 3) -> (2, 1, 4) to a Fire Hydrant at
    (2, 1, 5) facing east, fed by a pipe (1, 1, 5) and a tank (1, 2, 5); a campfire at (5, 1, 5) in its spray."""
    s = Structure("infrastructure/fire_safety", 8, 6, 8)
    for x in range(2, 5):
        s.put(x, 4, 1, "minecraft:stone_bricks")
    for y in (1, 2, 3):
        s.put(4, y, 1, "minecraft:stone_bricks")
    s.put(2, 3, 1, ours("smoke_detector"), face="ceiling", facing="north", alarm=0)
    s.put(3, 3, 1, ours("factory_siren"), facing="down", powered=False)
    s.put(2, 1, 2, "minecraft:stone_bricks")
    s.put(2, 2, 2, "minecraft:stone_bricks")
    s.put(2, 1, 3, "minecraft:stone_bricks")
    s.put(2, 3, 2, "minecraft:redstone_wire", north="side", south="side", east="none", west="none", power=0)
    s.put(2, 2, 3, "minecraft:redstone_wire", north="up", south="side", east="none", west="none", power=0)
    s.put(2, 1, 4, "minecraft:redstone_wire", north="up", south="none", east="none", west="none", power=0)
    s.put(2, 1, 5, ours("fire_hydrant"), facing="east", powered=False, active=False)
    pipe(s, 1, 1, 5, "east", "up")
    tank(s, 1, 2, 5)
    s.put(5, 1, 5, "minecraft:campfire", facing="north", lit=False, signal_fire=False, waterlogged=False)
    return s


def steam_vent():
    """7x16x7. A Blaze Burner (3, 1, 3) with the Steam Vent on it (3, 2, 3), fed by a pipe (2, 2, 3) from a tank
    (1, 2, 3) on a pillar, and a lever (4, 2, 3) beside the vent. Tall enough for the 12 block column."""
    s = Structure("infrastructure/steam_vent", 7, 16, 7)
    s.put(3, 1, 3, "create:blaze_burner", facing="south", blaze="kindled")
    s.put(3, 2, 3, ours("steam_vent"), active=False)
    pipe(s, 2, 2, 3, "east", "west")
    tank(s, 1, 2, 3)
    s.put(1, 1, 3, "minecraft:stone_bricks")
    s.put(4, 1, 3, "minecraft:stone_bricks")
    lever(s, 4, 2, 3)
    return s


def incinerator():
    """7x6x7. The Incinerator (3, 1, 3) with a Basin above it and a Mixer on top (the Coke Firebox rig); a chest
    (2, 2, 3) over a hopper (2, 1, 3) feeding it from the west, and a pipe (4, 1, 3) and tank (5, 1, 3) east."""
    s = Structure("infrastructure/incinerator", 7, 6, 7)
    s.put(3, 1, 3, ours("incinerator"), blaze="none")
    s.put(3, 2, 3, "create:basin")
    s.put(3, 4, 3, "create:mechanical_mixer", axis="x")
    motor(s, 4, 4, 3, "west")
    s.put(2, 1, 3, "minecraft:hopper", facing="east", enabled=True)
    s.put(2, 2, 3, "minecraft:chest", facing="south", type="single", waterlogged=False)
    pipe(s, 4, 1, 3, "west", "east")
    tank(s, 5, 1, 3)
    return s


def emergency_stop():
    """9x6x9. A Creative Motor (0, 1, 4) and a Water Wheel (5, 1, 4) on one shaft line with a Speedometer (3, 1, 4),
    and an E-Stop on the wall block (3, 2, 7), at (3, 2, 6) facing north."""
    s = Structure("infrastructure/emergency_stop", 9, 6, 9)
    motor(s, 0, 1, 4, "east")
    shaft(s, 1, 1, 4)
    shaft(s, 2, 1, 4)
    speedometer(s, 3, 1, 4)
    shaft(s, 4, 1, 4)
    s.put(5, 1, 4, "create:water_wheel", axis="x")
    for y in (1, 2, 3):
        s.put(3, y, 7, "minecraft:stone_bricks")
    s.put(3, 2, 6, ours("emergency_stop"), face="wall", facing="north", stopped=False)
    return s


STRUCTURES = [sprinkler, fire_safety, steam_vent, incinerator, emergency_stop]

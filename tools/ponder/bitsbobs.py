"""Ponder structures of the Bits & Bobs update (read by tools/gen_ponder_structures.py).

Scenes: bitsbobs/ponder/scenes/*. The structures are `ponder/bitsbobs/<name>.nbt`.

- parts_machines: a Cold Header at y = 2 in the middle (x = 2, z = 2) on a motor and shaft from below (like the Coil
  Winder). The scene swaps the block for other Bits & Bobs machines.
- worm_drive: a line along X at y = 1, z = 2: motor (0), shaft (1), speedometer (2), Worm Drive (3, its worm end faces
  west), shaft (4), speedometer (5), shaft (6), second motor (7, facing west, only shown for the jam).
- screw_jack: the Steel piston rig (steel_piston) with Create's piston; the scene swaps in the Screw Jack.
- fastener_deployer: the piston rig with a head, a barrel and a Fastener Deployer facing NORTH (sideways to the travel) on row
  z = 1 (slid onto the piston's row z = 3 by the scene) and a wall of two rows of stone bricks (z = 1..2) at x = 0..2 beside the
  track for it to glue (its nozzle starts one block east of the wall's end).
- sprocket_chain_drive: two Sprocket Chain Drives (axis y) four blocks apart, each on a shaft with a speedometer above;
  the scene writes the link between them from Java (the structure writer has no long arrays).
- machine_upgrades: a Cold Header on a motor and shaft from below.
"""

from gen_ponder_structures import Structure, motor, ours, shaft, speedometer


def parts_machines():
    s = Structure("bitsbobs/parts_machines", 5, 4, 5)
    motor(s, 2, 0, 2, "up")
    s.put(2, 1, 2, "create:shaft", axis="y")
    s.put(2, 2, 2, ours("cold_header"))
    return s


def worm_drive():
    s = Structure("bitsbobs/worm_drive", 8, 3, 5)
    motor(s, 0, 1, 2, "east")
    shaft(s, 1, 1, 2, "x")
    speedometer(s, 2, 1, 2, "x")
    s.put(3, 1, 2, ours("worm_drive"), facing="west")
    shaft(s, 4, 1, 2, "x")
    speedometer(s, 5, 1, 2, "x")
    shaft(s, 6, 1, 2, "x")
    motor(s, 7, 1, 2, "west")
    return s


def screw_jack():
    """The Steel piston rig with Create's piston; the scene swaps the Screw Jack in."""
    s = Structure("bitsbobs/screw_jack", 7, 3, 7)
    motor(s, 6, 1, 5, "north")
    shaft(s, 6, 1, 4, "z")
    s.put(6, 1, 3, "create:mechanical_piston", facing="west", axis_along_first=False, state="moving")
    s.put(5, 1, 1, "create:mechanical_piston_head", facing="west", type="normal")
    s.put(4, 1, 1, "minecraft:oak_planks")
    for x in (5, 4, 3):
        s.put(x, 1, 0, "create:piston_extension_pole", facing="west")
    return s


def fastener_deployer():
    s = Structure("bitsbobs/fastener_deployer", 7, 3, 7)
    motor(s, 6, 1, 5, "north")
    shaft(s, 6, 1, 4, "z")
    s.put(6, 1, 3, "create:mechanical_piston", facing="west", axis_along_first=False, state="moving")
    s.put(5, 1, 1, "create:mechanical_piston_head", facing="west", type="normal")
    s.put(4, 1, 1, "minecraft:barrel", facing="up", open=False)
    s.put(3, 1, 1, ours("fastener_deployer"), facing="north")
    for x in (5, 4, 3):
        s.put(x, 1, 0, "create:piston_extension_pole", facing="west")
    for x in (0, 1, 2):
        for z in (1, 2):
            s.put(x, 1, z, "minecraft:stone_bricks")
    return s


def sprocket_chain_drive():
    s = Structure("bitsbobs/sprocket_chain_drive", 7, 4, 5)
    for x in (1, 5):
        s.put(x, 1, 2, "create:shaft", axis="y")
        s.put(x, 2, 2, ours("sprocket_chain_drive"), axis="y")
        speedometer(s, x, 3, 2, "y")
    motor(s, 1, 0, 2, "up")
    return s


def machine_upgrades():
    s = Structure("bitsbobs/machine_upgrades", 5, 3, 5)
    motor(s, 2, 0, 2, "up")
    s.put(2, 1, 2, ours("cold_header"))
    return s


STRUCTURES = [parts_machines, worm_drive, screw_jack, fastener_deployer, sprocket_chain_drive, machine_upgrades]

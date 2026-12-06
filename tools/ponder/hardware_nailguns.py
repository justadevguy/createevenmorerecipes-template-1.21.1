"""Ponder structure of the Hardware update: Nail Guns (read by tools/gen_ponder_structures.py).

Scene: hardware/ponder/scenes/NailGunScenes.
West (x = 0..2): a 3 wide, 3 high, 5 deep stone brick wall (z = 1..5) the guns are clicked on from the south.
East (x = 6..9): the piston rig of the Steel piston scene moved east: motor (9,1,5), shaft (9,1,4), Create's piston
(9,1,3) facing west, and on row z = 1 a head (8,1,1) pushing a plank (7,1,1) with a second plank (7,2,1) on top
that only rides along because of the glue. The scene slides that row onto the piston's row (z = 3), as Create's own
piston scene does, and shows the poles (row z = 0) one by one.
"""

from gen_ponder_structures import Structure, motor, shaft


def nail_guns():
    s = Structure("hardware/nail_guns", 10, 4, 7)
    for x in range(3):
        for y in range(1, 4):
            for z in range(1, 6):
                s.put(x, y, z, "minecraft:stone_bricks")
    motor(s, 9, 1, 5, "north")
    shaft(s, 9, 1, 4, "z")
    s.put(9, 1, 3, "create:mechanical_piston", facing="west", axis_along_first=False, state="moving")
    s.put(8, 1, 1, "create:mechanical_piston_head", facing="west", type="normal")
    s.put(7, 1, 1, "minecraft:oak_planks")
    s.put(7, 2, 1, "minecraft:oak_planks")
    for x in (8, 7):
        s.put(x, 1, 0, "create:piston_extension_pole", facing="west")
    return s


STRUCTURES = [nail_guns]

"""Ponder structures of Industry III, the expandable framework multiblocks (read by tools/gen_ponder_structures.py).

Scenes: industry3/ponder/scenes/FrameScenes (industry3/tower, industry3/line, industry3/hall), one per shape. The
files are `ponder/industry3_tower.nbt`, `industry3_line.nbt` and `industry3_hall.nbt`; each holds the finished machine
and the scene shows it piece by piece.

Tower: Cracking Tower. A Blaze Burner under the controller (2,2,2), three Reactor Sections and a Catalyst Bed stacked
on it, a Relief Hatch at the top and a Smokestack column above the structure.
Line: Coke Battery. The controller faces north at (2,2,1) on a Blaze Burner; the line runs south behind it: four Coke
Chambers, a Quench Car and a Relief Hatch. A Control Console sits east of the controller with a lever on top of it.
The Smokestack column stands on the controller.
Hall: Reverberatory Smelter. The controller at (3,2,3) on a Blaze Burner; Hearths spread over the layer around it with a
Flux Hopper, a Relief Hatch and a Smokestack on the controller.
"""

from gen_ponder_structures import Structure, burner, ours


def column(s, x, y, z, count):
    """A smokestack column of `count` blocks from (x, y, z) upwards."""
    for i in range(count):
        shape = "single" if count == 1 else "bottom" if i == 0 else "top" if i == count - 1 else "middle"
        s.put(x, y + i, z, ours("smokestack"), shape=shape)


def tower():
    s = Structure("industry3_tower", 5, 11, 5)
    burner(s, 2, 1, 2, "north")
    s.put(2, 2, 2, ours("cracking_tower_controller"), facing="north")
    for y in (3, 4, 5):
        s.put(2, y, 2, ours("cracking_tower_body"))
    s.put(2, 6, 2, ours("cracking_tower_special"))
    s.put(2, 7, 2, ours("relief_hatch"))
    column(s, 2, 8, 2, 3)
    return s


def line():
    s = Structure("industry3_line", 5, 7, 8)
    burner(s, 2, 1, 1, "north")
    s.put(2, 2, 1, ours("coke_battery_controller"), facing="north")
    for z in (2, 3, 4, 5):
        s.put(2, 2, z, ours("coke_battery_body"))
    s.put(2, 2, 6, ours("coke_battery_special"))
    s.put(2, 2, 7, ours("relief_hatch"))
    s.put(3, 2, 1, ours("control_console"))
    s.put(3, 3, 1, "minecraft:lever", face="floor", facing="east", powered=False)
    column(s, 2, 3, 1, 3)
    return s


def hall():
    s = Structure("industry3_hall", 7, 7, 7)
    burner(s, 3, 1, 3, "north")
    s.put(3, 2, 3, ours("reverb_smelter_controller"), facing="north")
    for x, z in ((2, 3), (4, 3), (3, 2), (3, 4), (2, 2), (4, 2), (2, 4), (4, 4), (1, 3), (5, 3)):
        s.put(x, 2, z, ours("reverb_smelter_body"))
    s.put(3, 2, 1, ours("reverb_smelter_special"))
    s.put(3, 2, 5, ours("relief_hatch"))
    column(s, 3, 3, 3, 3)
    return s


STRUCTURES = [tower, line, hall]

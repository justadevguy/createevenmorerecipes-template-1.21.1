"""Ponder structures of the Millworks update, group P1: steam, gas, kitchen, mills and water (read by
tools/gen_ponder_structures.py).

Scenes: millworks/ponder/scenes/MillworksIndustryScenes. Structure names carry the `millworks/` folder, so the files are
`ponder/millworks/<name>.nbt`. Every scene shows its structure piece by piece, so a structure holds the finished build.

boiler_hammer: x row at z = 2. A Vertical Boiler (lower half (1,3,2)) on a two-block stone pillar with a Steam Hammer east
  of it at (2,3,2) (head cell (3,3,2), a Depot below at (3,1,2)); on the right a Blaze Burner (6,1,2), a Fluid Tank
  (6,2,2) and a Steam Hammer (7,2,2) whose head cell (8,2,2) has the base plate under it (items lie on the ground).
steam_turbine: Blaze Burner (4,1,2), Fluid Tank (4,2,2); Steam Turbine east (5,2,2) with shafts and a speedometer; a
  Create Steam Engine on the west wall.
gas_lamps: a Gasometer column (0,1..3,3), a pipe line along x at z = 3 (x = 1..7) into a Gas Street Light (8,1..3,3), three
  Gas Lamps on the floor at z = 2 (x = 2, 4, 6) that the pipes feed.
brazier: left a Brazier (2,1,3) under a Basin (2,2,3); right a Brazier (6,1,3) under a Coal Bunker (6,2,3).
cooking_range: Blaze Burner (2,1,3) under a Cooking Range (2,2,3), a Vertical Boiler (5,2,3) on stone as the second heat.
pressure_cooker: motors in the base plate under a Pressure Cooker (2,1,3) (Blaze Burner behind it) and a Rendering Vat
  (5,1,3) (Blaze Burner above it).
edge_runner: a motor under an Edge Runner Mill (2,1,2).
pug_tumbler: motors under a Pug Mill (2,1,2) and a Tumbler (5,1,2).
water_tower: a Water Tower (3,4,2) between stone pillars, pipes down to (3,1,2), east to a Fluid Tank (6,1,2).
bilge_pump: motor + shaft into a Bilge Pump (2,1,3) facing a flooded pit of stone bricks (x = 3..7).
"""

from gen_ponder_structures import Structure, ours, motor, pipe, shaft, speedometer, tank


def brick(s, x, y, z):
    s.put(x, y, z, "minecraft:stone_bricks")


def boiler_hammer():
    s = Structure("millworks/boiler_hammer", 10, 6, 5)
    brick(s, 1, 1, 2)
    brick(s, 1, 2, 2)
    s.put(1, 3, 2, ours("vertical_boiler"), facing="north", half="lower", lit=False)
    s.put(1, 4, 2, ours("vertical_boiler"), facing="north", half="upper", lit=False)
    s.put(2, 3, 2, ours("steam_hammer"), face="wall", facing="east")
    s.put(3, 1, 2, "create:depot")
    s.put(6, 1, 2, "create:blaze_burner", facing="south", blaze="kindled")
    tank(s, 6, 2, 2)
    s.put(7, 2, 2, ours("steam_hammer"), face="wall", facing="east")
    return s


def steam_turbine():
    s = Structure("millworks/steam_turbine", 9, 4, 5)
    s.put(4, 1, 2, "create:blaze_burner", facing="south", blaze="kindled")
    tank(s, 4, 2, 2)
    s.put(3, 2, 2, "create:steam_engine", face="wall", facing="west", waterlogged=False)
    s.put(5, 2, 2, ours("steam_turbine"), face="wall", facing="east")
    shaft(s, 6, 2, 2)
    shaft(s, 7, 2, 2)
    speedometer(s, 8, 2, 2)
    return s


def gas_lamps():
    s = Structure("millworks/gas_lamps", 10, 5, 5)
    s.put(0, 1, 3, ours("gasometer"), part="bottom")
    s.put(0, 2, 3, ours("gasometer"), part="middle")
    s.put(0, 3, 3, ours("gasometer"), part="top")
    for x in range(1, 8):
        sides = ["west", "east"]
        if x in (2, 4, 6):
            sides.append("north")
        pipe(s, x, 1, 3, *sides)
    for x in (2, 4, 6):
        s.put(x, 1, 2, ours("gas_lamp"), face="floor", facing="south", lit=False, leaking=False, waterlogged=False)
    for y, part in ((1, "bottom"), (2, "middle"), (3, "top")):
        s.put(8, y, 3, ours("gas_street_light"), part=part, lit=False)
    return s


def brazier():
    s = Structure("millworks/brazier", 9, 5, 6)
    s.put(2, 1, 3, ours("brazier"), blaze="none")
    s.put(2, 2, 3, "create:basin")
    s.put(6, 1, 3, ours("brazier"), blaze="none")
    s.put(6, 2, 3, ours("coal_bunker"))
    return s


def cooking_range():
    s = Structure("millworks/cooking_range", 9, 5, 6)
    s.put(2, 1, 3, "create:blaze_burner", facing="north", blaze="kindled")
    s.put(2, 2, 3, ours("cooking_range"), facing="north", lit=False)
    brick(s, 5, 1, 3)
    s.put(5, 2, 3, ours("vertical_boiler"), facing="north", half="lower", lit=False)
    s.put(5, 3, 3, ours("vertical_boiler"), facing="north", half="upper", lit=False)
    s.put(6, 2, 3, ours("cooking_range"), facing="north", lit=False)
    return s


def pressure_cooker():
    s = Structure("millworks/pressure_cooker", 9, 5, 6)
    motor(s, 2, 0, 3, "up")
    s.put(2, 1, 3, ours("pressure_cooker"), facing="south")
    s.put(2, 1, 2, "create:blaze_burner", facing="south", blaze="kindled")
    motor(s, 6, 0, 3, "up")
    s.put(6, 1, 3, ours("rendering_vat"), facing="south")
    s.put(6, 2, 3, "create:blaze_burner", facing="south", blaze="kindled")
    return s


def edge_runner():
    s = Structure("millworks/edge_runner", 5, 4, 5)
    motor(s, 2, 0, 2, "up")
    s.put(2, 1, 2, ours("edge_runner_mill"))
    return s


def pug_tumbler():
    s = Structure("millworks/pug_tumbler", 8, 4, 5)
    motor(s, 2, 0, 2, "up")
    s.put(2, 1, 2, ours("pug_mill"))
    motor(s, 5, 0, 2, "up")
    s.put(5, 1, 2, ours("tumbler"))
    return s


def water_tower():
    s = Structure("millworks/water_tower", 8, 6, 5)
    for y in (1, 2, 3, 4):
        brick(s, 3, y, 1)
        brick(s, 3, y, 3)
    s.put(3, 5, 2, ours("water_tower"), part="single")
    pipe(s, 3, 2, 2, "up", "down")
    pipe(s, 3, 1, 2, "up", "east")
    pipe(s, 4, 1, 2, "west", "east")
    pipe(s, 5, 1, 2, "west", "east")
    tank(s, 6, 1, 2)
    return s


def bilge_pump():
    s = Structure("millworks/bilge_pump", 10, 5, 7)
    motor(s, 0, 1, 3, "east")
    shaft(s, 1, 1, 3)
    s.put(2, 1, 3, ours("bilge_pump"), facing="east")
    for x in range(2, 9):
        brick(s, x, 1, 1)
        brick(s, x, 1, 5)
    for z in (2, 4):
        brick(s, 2, 1, z)
    for z in range(1, 6):
        brick(s, 9, 1, z)
    for x in range(3, 9):
        for z in (2, 3, 4):
            s.put(x, 1, z, "minecraft:water", level=0)
    pipe(s, 2, 2, 3, "down", "up")
    tank(s, 2, 3, 3)
    return s


STRUCTURES = [boiler_hammer, steam_turbine, gas_lamps, brazier, cooking_range, pressure_cooker, edge_runner,
              pug_tumbler, water_tower, bilge_pump]

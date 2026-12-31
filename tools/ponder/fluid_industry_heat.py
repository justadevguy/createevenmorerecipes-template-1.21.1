"""Ponder structure of Fluid and Industry chat 3 (read by tools/gen_ponder_structures.py). Scene:
fluidindustry/ponder/scenes/HeatLoopScenes.

heat_loop: a row at z = 2. Blaze Burner (1,1,2), Thermal Oil Heater (1,2,2), Expansion Tank (1,3,2), pipe (2,2,2),
  Mechanical Pump (3,2,2), pipe (4,2,2), Heat Jacket (5,2,2) with a Basin (5,3,2) and a Heat Meter (5,2,1).
"""

from gen_ponder_structures import Structure, ours, pipe, burner


def heat_loop():
    s = Structure("fluid_industry/heat_loop", 7, 5, 5)
    burner(s, 1, 1, 2)
    s.put(1, 2, 2, ours("thermal_oil_heater"), lagged=False)
    s.put(1, 3, 2, ours("expansion_tank"))
    pipe(s, 2, 2, 2, "east", "west")
    s.put(3, 2, 2, "create:mechanical_pump", facing="east", waterlogged=False)
    pipe(s, 4, 2, 2, "east", "west")
    s.put(5, 1, 2, "minecraft:stone_bricks")
    s.put(5, 2, 2, ours("heat_jacket"), lagged=False, blaze="none")
    s.put(5, 3, 2, "create:basin")
    s.put(5, 2, 1, ours("heat_meter"), facing="north")
    return s


STRUCTURES = [heat_loop]

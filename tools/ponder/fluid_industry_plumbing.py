"""Ponder structures of Fluid and Industry chat 1 (read by tools/gen_ponder_structures.py). Scenes:
fluidindustry/ponder/scenes/PlumbingScenes.

straining: a row at z = 2. Water (0,2,2), River Intake (1,2,2), Mechanical Pump (2,2,2), pipe (3,2,2), Strainer (4,2,2)
  on a motor (4,1,2).
dosing: z = 2. Tank (0,1,2), Flow Regulator (1,1,2), Tank (2,1,2); Hand Transfer Pump (4,1,2) with a Tank either side;
  a Drip Feeder (7,2,2) on a Tank (7,1,2).
"""

from gen_ponder_structures import Structure, ours, motor, pipe, tank


def straining():
    s = Structure("fluid_industry/straining", 7, 4, 5)
    for x in range(4):
        s.put(x, 1, 2, "minecraft:stone_bricks")
    s.put(0, 2, 2, "minecraft:water", level=0)
    s.put(1, 2, 2, ours("river_intake"))
    s.put(2, 2, 2, "create:mechanical_pump", facing="east", waterlogged=False)
    pipe(s, 3, 2, 2, "east", "west")
    motor(s, 4, 1, 2, "up")
    s.put(4, 2, 2, ours("strainer"))
    return s


def dosing():
    s = Structure("fluid_industry/dosing", 9, 4, 5)
    tank(s, 0, 1, 2)
    s.put(1, 1, 2, ours("flow_regulator"), facing="east", powered=False)
    tank(s, 2, 1, 2)
    tank(s, 3, 1, 2)
    s.put(4, 1, 2, ours("hand_transfer_pump"), facing="east")
    tank(s, 5, 1, 2)
    tank(s, 7, 1, 2)
    s.put(7, 2, 2, ours("drip_feeder"), facing="down", powered=False)
    return s


STRUCTURES = [straining, dosing]

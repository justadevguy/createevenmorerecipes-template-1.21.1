"""Ponder structures of the Smart Mechanical Pump (read by tools/gen_ponder_structures.py).

Scenes: smart_pump/ponder/scenes/SmartPumpScenes (smart_pump/filtering, smart_pump/modes). The files are
`ponder/smart_pump_filtering.nbt` and `ponder/smart_pump_modes.nbt`. Both show their structure piece by piece, so each
holds the finished build. The pump line sits at y = 2 on andesite casings, with the drive below it (a Creative Motor
and a cogwheel under the pump, like a Create pump driven by a cog).

Filtering: two source tanks at (0,2,2) and (0,2,4) joined by pipes at x = 1 into one line, the Smart Mechanical Pump at
(2,2,3) facing east, pipes to an output tank at (6,2,3). A Comparator at (2,2,2) reads the pump into a lamp at (2,2,1).
Modes: one source tank (0,2,3), the pump at (2,2,3), the output tank (6,2,3). North of the pump a stone block (2,2,2)
carries a button on its north face and a lever on its east face (the redstone rig, hidden by the scene when not
needed); a Stock Link stands on the floor at (5,1,1).
"""

from gen_ponder_structures import Structure, ours, pipe, tank


def pump_line_base(s, source_tanks):
    """The drive (motor at x = 1, cogwheel under the pump) and the output tank with its casing."""
    s.put(1, 1, 3, "create:creative_motor", facing="east")
    s.put(2, 1, 3, "create:cogwheel", axis="x")
    s.put(2, 2, 3, ours("smart_mechanical_pump"), facing="east")
    for x in (3, 4, 5):
        pipe(s, x, 2, 3, "west", "east")
    s.put(6, 1, 3, "create:andesite_casing")
    tank(s, 6, 2, 3)
    for z in source_tanks:
        s.put(0, 1, z, "create:andesite_casing")
        tank(s, 0, 2, z)


def smart_pump_filtering():
    s = Structure("smart_pump_filtering", 8, 4, 6)
    pump_line_base(s, (2, 4))
    # The two source pipes join into the pump's input pipe.
    pipe(s, 1, 2, 2, "west", "south")
    pipe(s, 1, 2, 3, "north", "south", "east")
    pipe(s, 1, 2, 4, "west", "north")
    # A Comparator reads the pump (input from the south), a lamp lights at its output.
    s.put(2, 1, 2, "create:andesite_casing")
    s.put(2, 1, 1, "create:andesite_casing")
    s.put(2, 2, 2, "minecraft:comparator", facing="south", mode="compare", powered=False)
    s.put(2, 2, 1, "minecraft:redstone_lamp", lit=False)
    return s


def smart_pump_modes():
    s = Structure("smart_pump_modes", 8, 4, 6)
    pump_line_base(s, (3,))
    pipe(s, 1, 2, 3, "west", "east")
    # The redstone rig north of the pump: stone, a button on its north face, a lever on its east face.
    s.put(2, 2, 2, "minecraft:stone")
    s.put(2, 2, 1, "minecraft:stone_button", face="wall", facing="north", powered=False)
    s.put(3, 2, 2, "minecraft:lever", face="wall", facing="east", powered=False)
    # A Stock Link for the Stock Demand mode.
    s.put(5, 1, 1, "create:stock_link", face="floor", facing="north", powered=False)
    return s


STRUCTURES = [smart_pump_filtering, smart_pump_modes]

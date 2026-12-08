"""Ponder structures of the Redstone Synthesis update, group R12c: Mercury Tilt Switch, Capacitor Bank, Signal Amplifier
(read by tools/gen_ponder_structures.py).

Scenes: redstone/ponder/scenes/GadgetScenes. Structure names carry the `redstone/` folder, so the files are
`ponder/redstone/<name>.nbt`. Ponder runs no server logic, so the structures hold the idle machine (everything off,
dust at power 0) and the scenes set every power, tilt and charge by hand.
"""

from gen_ponder_structures import Structure, lever, ours


def dust(s, x, y, z, **sides):
    props = dict(north="none", south="none", east="none", west="none", power=0)
    props.update(sides)
    s.put(x, y, z, "minecraft:redstone_wire", **props)


def tilt_switch():
    """8x4x7. Three rows (z 1, 3, 5), each a Mercury Tilt Switch at x 2, two dust at x 3..4 and a lamp at x 5: row 1
    upright (facing up), row 2 on its side (facing east, on a block at (1, 1, 3)), row 3 upside down (facing down,
    under a block at (2, 2, 5))."""
    s = Structure("redstone/mercury_tilt_switch", 8, 4, 7)
    s.put(2, 1, 1, ours("mercury_tilt_switch"), facing="up", tilt=0)
    s.put(1, 1, 3, "minecraft:stone_bricks")
    s.put(2, 1, 3, ours("mercury_tilt_switch"), facing="east", tilt=0)
    s.put(2, 2, 5, "minecraft:stone_bricks")
    s.put(2, 1, 5, ours("mercury_tilt_switch"), facing="down", tilt=0)
    for z in (1, 3, 5):
        dust(s, 3, 1, z, east="side", west="side")
        dust(s, 4, 1, z, east="side", west="side")
        s.put(5, 1, z, "minecraft:redstone_lamp", lit=False)
    return s


def capacitor_bank():
    """9x4x7. A Capacitor Bank at (4, 1, 3) facing west (its back, the input, is west): a lever (1, 1, 3) and dust
    (2..3, 1, 3) feed the back, dust (5..6, 1, 3) and a lamp (7, 1, 3) leave the front, a side lever at (4, 1, 2)
    discharges it, and a comparator (4, 1, 4) facing south reads it into dust (4, 1, 5)."""
    s = Structure("redstone/capacitor_bank", 9, 4, 7)
    lever(s, 1, 1, 3)
    dust(s, 2, 1, 3, east="side", west="side")
    dust(s, 3, 1, 3, east="side", west="side")
    s.put(4, 1, 3, ours("capacitor_bank"), facing="west", charge=0)
    dust(s, 5, 1, 3, east="side", west="side")
    dust(s, 6, 1, 3, east="side", west="side")
    s.put(7, 1, 3, "minecraft:redstone_lamp", lit=False)
    lever(s, 4, 1, 2)
    s.put(4, 1, 4, "minecraft:comparator", facing="south", mode="compare", powered=False)
    dust(s, 4, 1, 5, north="side", south="side")
    return s


def signal_amplifier():
    """15x4x5. A lever (0, 1, 2), a long dust line (1..9, 1, 2), a Signal Amplifier (10, 1, 2) facing west (input
    west), two dust (11..12, 1, 2) and a lamp (13, 1, 2)."""
    s = Structure("redstone/signal_amplifier", 15, 4, 5)
    lever(s, 0, 1, 2)
    for x in range(1, 10):
        dust(s, x, 1, 2, east="side", west="side")
    s.put(10, 1, 2, ours("signal_amplifier"), facing="west", powered=False)
    dust(s, 11, 1, 2, east="side", west="side")
    dust(s, 12, 1, 2, east="side", west="side")
    s.put(13, 1, 2, "minecraft:redstone_lamp", lit=False)
    return s


STRUCTURES = [tilt_switch, capacitor_bank, signal_amplifier]

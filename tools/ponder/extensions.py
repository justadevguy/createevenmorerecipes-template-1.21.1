"""Ponder structures of the Extensions update (read by tools/gen_ponder_structures.py).

Scenes: extension/ponder/scenes/ExtensionScenes. Each scene shows its finished build piece by piece; kinetic speeds and
block states are set by the scene (Ponder runs no server logic).
"""

from gen_ponder_structures import Structure, lever, motor, ours


def basics():
    """A Millstone on a motor set into the base plate, a Millstone Extension on its east face (facing west) and a motor
    behind the extension (facing west, into its shaft input)."""
    s = Structure("extensions/basics", 5, 3, 5)
    motor(s, 2, 0, 2, "up")
    s.put(2, 1, 2, "create:millstone")
    s.put(3, 1, 2, ours("millstone_extension"), facing="west")
    motor(s, 4, 1, 2, "west")
    return s


def compressed():
    """A Compressed Extension facing north (shaft input from the south, motor at z = 3) with a Millstone on its west
    and east sides (each on a motor in the base plate) and a Drill on its north side (facing west into a stone, driven
    by a motor on its east)."""
    s = Structure("extensions/compressed", 5, 3, 5)
    s.put(2, 1, 2, ours("compressed_extension"), facing="north")
    motor(s, 2, 1, 3, "north")
    for x in (1, 3):
        motor(s, x, 0, 2, "up")
        s.put(x, 1, 2, "create:millstone")
    s.put(2, 1, 1, "create:mechanical_drill", facing="west")
    motor(s, 3, 1, 1, "west")
    s.put(1, 1, 1, "minecraft:stone")
    return s


def clutch_gauge():
    """The basics build with an Extension Clutch on top of the extension (no signal: stage 0) and a lever on top of the
    clutch; an Extension Gauge on the Millstone's north face (facing north)."""
    s = Structure("extensions/clutch_gauge", 5, 4, 5)
    motor(s, 2, 0, 2, "up")
    s.put(2, 1, 2, "create:millstone")
    s.put(3, 1, 2, ours("millstone_extension"), facing="west")
    motor(s, 4, 1, 2, "west")
    s.put(3, 2, 2, ours("extension_clutch"), stage=0)
    lever(s, 3, 3, 2)
    s.put(2, 1, 1, ours("extension_gauge"), facing="north", powered=False)
    return s


STRUCTURES = [basics, compressed, clutch_gauge]

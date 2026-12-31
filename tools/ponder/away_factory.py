"""Ponder structure of the Away Factory (read by tools/gen_ponder_structures.py). Scene: logext/ponder/scenes/AwayScenes."""

from gen_ponder_structures import Int, Structure, motor, ours


def _belt(s, x0):
    """A two-segment belt along +X at y = 1 (controller at x0) with a motor behind its start."""
    for i, x in enumerate((x0, x0 + 1)):
        nbt = {"id": "create:belt", "Length": Int(2), "Index": Int(i)}
        if i == 0:
            nbt["IsController"] = True
        else:
            nbt["Controller"] = {"X": Int(x0), "Y": Int(1), "Z": Int(2)}
        s.put(x, 1, 2, "create:belt", nbt=nbt, facing="east", part="start" if i == 0 else "end",
              slope="horizontal", casing=False)
    motor(s, x0, 1, 3, "north")


def _funnel(s, x, facing):
    """An Andesite Funnel on a belt, on the `facing` side of the barrel or Millstone behind it."""
    s.put(x, 2, 2, "create:andesite_belt_funnel", facing=facing, shape="retracted", powered=False, waterlogged=False)


def factory():
    """Barrel, funnel, belt, funnel, Millstone on a motor, funnel, belt, funnel, barrel: the line that does the work.
    An Input and an Output Dock sit on the front of the barrels (docks face their storage), and the Factory Ledger
    stands in front."""
    s = Structure("away_factory/ledger", 7, 3, 5)
    for x, dock in ((0, "factory_input_dock"), (6, "factory_output_dock")):
        s.put(x, 1, 2, "create:andesite_casing")
        s.put(x, 2, 2, "minecraft:barrel", facing="up", open=False)
        s.put(x, 2, 1, ours(dock), facing="south")
    _belt(s, 1)
    _belt(s, 4)
    motor(s, 3, 1, 2, "up")
    s.put(3, 2, 2, "create:millstone")
    for x, facing in ((1, "east"), (2, "west"), (4, "east"), (5, "west")):
        _funnel(s, x, facing)
    s.put(3, 1, 0, ours("factory_ledger"), facing="north")
    return s


STRUCTURES = [factory]

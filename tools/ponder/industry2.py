"""Ponder structures of Industry II (read by tools/gen_ponder_structures.py).

Scenes: industry2/ponder/scenes/Industry2Scenes (`columnLevels`, `heatPipes`, `enchantmentPress`).
"""

from gen_ponder_structures import Structure, motor, ours, pipe, tank


def column_levels():
    """Heat Exchanger and a column base, five special levels (y 3-7: Side-Draw, Pump-Around, Packed Bed, Reboiler,
    Controller with a redstone block beside it) and two plain levels. Fuel tank west, feed tank south."""
    s = Structure("column_levels", 7, 10, 5)
    s.put(3, 1, 2, ours("heat_exchanger"), blaze="none")
    tank(s, 0, 1, 2)
    pipe(s, 1, 1, 2, "west", "east")
    pipe(s, 2, 1, 2, "west", "east")
    s.put(3, 2, 2, ours("distillation_column"))
    tank(s, 3, 1, 4)
    pipe(s, 3, 1, 3, "up", "south")
    pipe(s, 3, 2, 3, "down", "north")
    for y, name in ((3, "distillation_side_draw"), (4, "distillation_pump_around"), (5, "distillation_packed_bed"),
                    (6, "distillation_reboiler"), (7, "distillation_controller")):
        s.put(3, y, 2, ours(name), shape="middle")
    s.put(3, 8, 2, ours("distillation_segment"), shape="middle")
    s.put(3, 9, 2, ours("distillation_segment"), shape="top")
    s.put(4, 7, 2, "minecraft:redstone_block")
    return s


def heat_pipes():
    """Fuel tank, Heat Exchanger, a pipe stack up to y 4, and two manifolds branching east and west under basins."""
    s = Structure("heat_pipes", 7, 7, 5)
    tank(s, 0, 1, 2)
    pipe(s, 1, 1, 2, "west", "east")
    pipe(s, 2, 1, 2, "west", "east")
    s.put(3, 1, 2, ours("heat_exchanger"), blaze="none")
    for y in (2, 3, 4):
        s.put(3, y, 2, ours("heat_pipe"), blaze="none")
    s.put(4, 4, 2, ours("heat_manifold"), facing="east", blaze="none")
    s.put(2, 4, 2, ours("heat_manifold"), facing="west", blaze="none")
    s.put(4, 5, 2, "create:basin")
    s.put(2, 5, 2, "create:basin")
    return s


def enchantment_press():
    s = Structure("enchantment_press", 5, 3, 5)
    motor(s, 2, 0, 2, "up")
    s.put(2, 1, 2, ours("enchantment_press"))
    return s


STRUCTURES = [column_levels, heat_pipes, enchantment_press]

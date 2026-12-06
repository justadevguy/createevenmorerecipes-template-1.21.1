"""Ponder structures of the Foundry update: Bessemer Converter and Sand Caster (read by tools/gen_ponder_structures.py).

Scenes: foundry/ponder/scenes/ConverterCasterScenes (bessemer, sand_caster). Structure names carry the `foundry/`
folder, so the files are `ponder/foundry/<name>.nbt`.

Bessemer: the converter at (4, 2, 4) on a Hot Blast Stove (4, 1, 4) blowing up, with a Bellows and its motor on each of
its four horizontal sides (y = 2), a Bellows for the Stove behind it (4, 1, 5), and a pipe and tank on its top face (the
Molten Cast Iron). Its Bellows rows are shown one by one by the scene.

Sand Caster: a Blaze Burner (Heated) at (2, 1, 2), the Caster above it at y = 2, a shaft on top from a motor at y = 4,
and a tank west of it (pipe between), like the Die Caster's.
"""

from gen_ponder_structures import Structure, burner, motor, ours, pipe, tank


def bessemer():
    s = Structure("foundry/bessemer", 9, 6, 9)
    s.put(4, 1, 4, ours("hot_blast_stove"), facing="up", lit=False)
    s.put(4, 2, 4, ours("bessemer_converter"), facing="north")
    # Four Bellows on the sides of the converter (blowing in), each with a motor right behind it.
    for (x, z, facing, mx, mz) in ((3, 4, "east", 2, 4), (5, 4, "west", 6, 4), (4, 3, "south", 4, 2), (4, 5, "north", 4, 6)):
        s.put(x, 2, z, ours("bellows"), facing=facing)
        motor(s, mx, 2, mz, facing)
    # The Stove's own Bellows, one layer below the converter's back Bellows.
    s.put(4, 1, 5, ours("bellows"), facing="north")
    motor(s, 4, 1, 6, "north")
    # Molten Cast Iron comes in from a tank on top.
    pipe(s, 4, 3, 4, "up", "down")
    tank(s, 4, 4, 4)
    return s


def sand_caster():
    s = Structure("foundry/sand_caster", 5, 5, 5)
    burner(s, 2, 1, 2, "south")
    s.put(2, 2, 2, ours("sand_caster"))
    s.put(2, 3, 2, "create:shaft", axis="y")
    motor(s, 2, 4, 2, "down")
    pipe(s, 1, 2, 2, "west", "east")
    s.put(0, 1, 2, "create:andesite_casing")
    tank(s, 0, 2, 2)
    return s


STRUCTURES = [bessemer, sand_caster]

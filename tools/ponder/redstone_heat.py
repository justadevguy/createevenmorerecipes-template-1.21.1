"""Ponder structures of the Redstone Synthesis heat machines: Cinnabar Retort, Mercury Still (read by
tools/gen_ponder_structures.py).

Scenes: redstone/ponder/scenes/HeatScenes (redstone/cinnabar_retort, redstone/mercury_still, redstone/heat_tiers).
Structure names carry the `redstone/` folder, so the files are `ponder/redstone/<name>.nbt`.
"""

from gen_ponder_structures import Structure, burner, motor, ours, pipe, tank


def cinnabar_retort():
    """The Retort at (4, 1, 4), door north. West: a Bellows blowing east with its motor behind. East: a Hot Blast Stove
    blowing west with its own Bellows and motor behind. On top: a Pyrometer (facing up). On its back: a wall Lever
    (shown late)."""
    s = Structure("redstone/cinnabar_retort", 9, 4, 9)
    s.put(4, 1, 4, ours("cinnabar_retort"), facing="north", lit=False)
    s.put(3, 1, 4, ours("bellows"), facing="east")
    motor(s, 2, 1, 4, "east")
    s.put(5, 1, 4, ours("hot_blast_stove"), facing="west", lit=False)
    s.put(6, 1, 4, ours("bellows"), facing="west")
    motor(s, 7, 1, 4, "west")
    s.put(4, 2, 4, ours("pyrometer"), facing="up", band=0)
    s.put(4, 1, 5, "minecraft:lever", face="wall", facing="south", powered=False)
    return s


def mercury_still():
    """A tank (with a casing under it) on a pipe into the Still at x = 5, which sits on a Blaze Burner, and a pipe out
    to a second tank on the right."""
    s = Structure("redstone/mercury_still", 9, 5, 9)
    s.put(1, 1, 3, "create:andesite_casing")
    tank(s, 1, 2, 3)
    pipe(s, 2, 2, 3, "west", "east")
    pipe(s, 3, 2, 3, "west", "east")
    pipe(s, 4, 2, 3, "west", "east")
    burner(s, 5, 1, 3, "north")
    s.put(5, 2, 3, ours("mercury_still"), distilling=False)
    pipe(s, 6, 2, 3, "west", "east")
    s.put(7, 1, 3, "create:andesite_casing")
    tank(s, 7, 2, 3)
    return s


def heat_tiers():
    """A Retort on the left and a Still on a Blaze Burner on the right, plain base blocks."""
    s = Structure("redstone/heat_tiers", 9, 4, 7)
    s.put(2, 1, 3, ours("cinnabar_retort"), facing="north", lit=False)
    burner(s, 6, 1, 3, "north")
    s.put(6, 2, 3, ours("mercury_still"), distilling=False)
    return s


STRUCTURES = [cinnabar_retort, mercury_still, heat_tiers]

"""Ponder structures of the Foundry update: Blast Furnace, hot blast, Coke Firebox, Pyrometer (read by
tools/gen_ponder_structures.py).

Scenes: foundry/ponder/scenes/FurnaceScenes (blast_furnace, hot_blast, coke_firebox, pyrometer). Structure names carry
the `foundry/` folder, so the files are `ponder/foundry/<name>.nbt`.

The furnace is the normal 3x3x4 Blast Furnace on a 9x9 plate: shell x 3..5, y 1..4, z 3..5, the Controller in the middle
of the north face at (4, 2, 3) (door facing north, towards the default Ponder camera), a hollow 1x1x2 centre at
(4, 2..3, 4). Shell blocks on a face that are not edges may be a Tuyere or a Tap:
  west face  (3, 2, 4) and (3, 3, 4)   east face  (5, 2, 4) and (5, 3, 4)   back face  (4, 2, 5) and (4, 3, 5).
The scenes show the shell in layers, so a Tuyere / Tap position holds a Firebrick where it is not used.
"""

from gen_ponder_structures import Structure, motor, ours, pipe, tank

CX, FZ = 4, 3  # centre column and front row of the furnace


def furnace(s, parts=None, formed=False):
    """The shell and the Controller. `parts` maps a shell position to (block id, facing) for Tuyeres and Taps."""
    parts = parts or {}
    brick = ours("firebricks")
    for x in range(CX - 1, CX + 2):
        for y in range(1, 5):
            for z in range(FZ, FZ + 3):
                if (x, y, z) == (CX, 2, FZ) or (x == CX and z == FZ + 1 and y in (2, 3)):
                    continue  # the controller and the hollow centre
                if (x, y, z) in parts:
                    block, facing = parts[(x, y, z)]
                    s.put(x, y, z, ours(block), facing=facing)
                else:
                    s.put(x, y, z, brick)
    s.put(CX, 2, FZ, ours("blast_furnace_controller"), facing="north", formed=formed, lit=False)


def bellows_rig(s, x, y, z, facing):
    """A Bellows at (x, y, z) blowing along `facing`, its motor right behind it."""
    back = {"east": (-1, 0), "west": (1, 0), "south": (0, -1), "north": (0, 1)}[facing]
    s.put(x, y, z, ours("bellows"), facing=facing)
    motor(s, x + back[0], y, z + back[1], facing)


def blast_furnace():
    """Tuyere + Bellows on the west face, a Tap on the east face and Slag Wool on the back wall (z = 6, shown late)."""
    s = Structure("foundry/blast_furnace", 9, 6, 9)
    furnace(s, {(3, 2, 4): ("blast_furnace_tuyere", "west"), (5, 2, 4): ("blast_furnace_tap", "east")})
    bellows_rig(s, 2, 2, 4, "east")
    for x in range(3, 6):  # Slag Wool on the back wall (shown late)
        for y in range(1, 5):
            s.put(x, y, 6, ours("slag_wool"))
    return s


def hot_blast():
    """The furnace already running on a Bellows (west Tuyere), a Tap + pipe + tank east, a Hot Blast Stove behind it
    blowing into the back Tuyere (4, 2, 5), with its own Bellows and motor behind and a Fuel Gas tank on its east side."""
    s = Structure("foundry/hot_blast", 9, 6, 9)
    furnace(s, {(3, 2, 4): ("blast_furnace_tuyere", "west"), (5, 2, 4): ("blast_furnace_tap", "east"),
                (4, 2, 5): ("blast_furnace_tuyere", "south")}, formed=True)
    bellows_rig(s, 2, 2, 4, "east")
    pipe(s, 6, 2, 4, "west", "east")
    s.put(7, 1, 4, "create:andesite_casing")
    tank(s, 7, 2, 4)
    s.put(4, 2, 6, ours("hot_blast_stove"), facing="north", lit=False)
    bellows_rig(s, 4, 2, 7, "north")
    pipe(s, 5, 2, 6, "west", "east")
    s.put(6, 1, 6, "create:andesite_casing")
    tank(s, 6, 2, 6)
    return s


def coke_firebox():
    """A Coke Firebox (door north) under a Basin and a Mixer; a Hot Blast Stove east of the Firebox blowing west into
    it with a Bellows and motor behind, and a Fuel Gas tank north of the Stove."""
    s = Structure("foundry/coke_firebox", 7, 6, 7)
    s.put(3, 1, 3, ours("coke_firebox"), facing="north", blaze="none")
    s.put(3, 2, 3, "create:basin")
    s.put(3, 4, 3, "create:mechanical_mixer", axis="x")
    motor(s, 4, 4, 3, "west")
    s.put(4, 1, 3, ours("hot_blast_stove"), facing="west", lit=False)
    bellows_rig(s, 5, 1, 3, "west")
    pipe(s, 4, 1, 2, "north", "south")
    tank(s, 4, 1, 1)
    return s


def pyrometer():
    """The furnace with a Pyrometer on the outer face of its upper west Tuyere, a Comparator after it and a lamp."""
    s = Structure("foundry/pyrometer", 9, 6, 9)
    furnace(s, {(3, 3, 4): ("blast_furnace_tuyere", "west")}, formed=True)
    s.put(2, 3, 4, ours("pyrometer"), facing="west", band=0)
    s.put(1, 2, 4, "create:andesite_casing")
    s.put(1, 3, 4, "minecraft:comparator", facing="west", mode="compare", powered=False)
    s.put(0, 3, 4, "minecraft:redstone_lamp", lit=False)
    return s


STRUCTURES = [blast_furnace, hot_blast, coke_firebox, pyrometer]

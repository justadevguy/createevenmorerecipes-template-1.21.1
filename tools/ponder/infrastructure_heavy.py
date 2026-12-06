"""Ponder structures of the Infrastructure update, group P3: Smokestacks, Blast Door, Steel Silo, Steel Drum,
Weighbridge (read by tools/gen_ponder_structures.py).

Scenes: infrastructure/ponder/scenes/HeavyScenes. Structure names carry the `infrastructure/` folder, so the files are
`ponder/infrastructure/<name>.nbt`.
"""

from gen_ponder_structures import Int, Structure, burner, motor, ours, pipe, tank


def column(s, x, y, z, count, block="smokestack"):
    """A smokestack column of `count` blocks from (x, y, z) upwards, each with the shape its place in the column gives."""
    for i in range(count):
        if count == 1:
            shape = "single"
        elif i == 0:
            shape = "bottom"
        elif i == count - 1:
            shape = "top"
        else:
            shape = "middle"
        s.put(x, y + i, z, ours(block), shape=shape)


def shell(s, ox, oz, controller, brick):
    """A 3x3x4 furnace shell (y 1..4) at x ox..ox+2, z oz..oz+2, Controller in the middle of the north face on layer 2."""
    for x in range(ox, ox + 3):
        for y in range(1, 5):
            for z in range(oz, oz + 3):
                if (x, y, z) == (ox + 1, 2, oz) or (x == ox + 1 and z == oz + 1 and y in (2, 3)):
                    continue
                s.put(x, y, z, ours(brick))
    s.put(ox + 1, 2, oz, ours(controller), facing="north", formed=True, lit=False)


def smokestack():
    """A Blast Furnace with an eight-block column on top, a Coke Firebox under a Basin with a column beside it, and a
    Steel Crucible on a Heat Exchanger with a column above."""
    s = Structure("infrastructure/smokestack", 11, 14, 8)
    shell(s, 0, 3, "blast_furnace_controller", "firebricks")
    column(s, 1, 5, 4, 8)
    s.put(5, 1, 4, ours("coke_firebox"), facing="north", blaze="none")
    s.put(5, 2, 4, "create:basin")
    column(s, 6, 1, 4, 4)
    s.put(9, 1, 4, ours("heat_exchanger"), blaze="none")
    s.put(9, 2, 4, ours("steel_crucible"))
    column(s, 9, 3, 4, 6)
    return s


def smokestack_boiler():
    """A lit Blaze Burner under a one-block Fluid Tank, an eight-block column above the tank."""
    s = Structure("infrastructure/smokestack_boiler", 7, 12, 7)
    burner(s, 3, 1, 3, "south")
    tank(s, 3, 2, 3)
    column(s, 3, 3, 3, 8)
    return s


def compressed_smokestack():
    """A Compressed Steel Crucible on a Heat Exchanger with a sixteen-block Compressed Smokestack column above."""
    s = Structure("infrastructure/compressed_smokestack", 7, 21, 7)
    s.put(3, 1, 3, ours("heat_exchanger"), blaze="none")
    s.put(3, 2, 3, ours("compressed_steel_crucible"))
    column(s, 3, 3, 3, 16, "compressed_smokestack")
    return s


def blast_door():
    """A brick wall along X (z = 3) with a 3x3 gap at x 3..5, y 1..3 where the door goes (facing north, controller at
    (4, 1, 3)), a lever on the wall beside the gap. The nine parts are laid out in the same structure so the scene can
    show them with a section."""
    s = Structure("infrastructure/blast_door", 9, 6, 6)
    for x in range(9):
        for y in range(1, 5):
            if 3 <= x <= 5 and y <= 3:
                continue
            s.put(x, y, 3, "minecraft:stone_bricks")
    for part in range(9):
        col, row = divmod(part, 3)
        s.put(5 - col, 1 + row, 3, ours("blast_door"), part=part, facing="north", open=False, moving=False)
    s.put(2, 2, 2, "minecraft:lever", face="wall", facing="north", powered=False)
    return s


def steel_silo():
    """A 2x2 Steel Silo four layers tall (y 2..5) on stilts of stone so a chest fits under its middle block (4, 1, 4),
    a Chute on top (3, 6, 3), a stone pad with a lever on the east, a Comparator and lamp on the west."""
    s = Structure("infrastructure/steel_silo", 8, 9, 8)
    for layer, part in enumerate(("bottom", "middle", "middle", "top")):
        for x in (3, 4):
            for z in (3, 4):
                s.put(x, 2 + layer, z, ours("steel_silo"), part=part)
    s.put(4, 1, 4, "minecraft:chest", facing="north", type="single", waterlogged=False)
    s.put(3, 1, 3, "minecraft:stone")
    s.put(3, 1, 4, "minecraft:stone")
    s.put(4, 1, 3, "minecraft:stone")
    s.put(3, 6, 3, "create:chute")
    s.put(5, 2, 4, "minecraft:stone")
    s.put(6, 2, 4, "minecraft:lever", face="wall", facing="east", powered=False)
    s.put(2, 2, 4, "minecraft:comparator", facing="east", mode="compare", powered=False)
    s.put(1, 2, 4, "minecraft:redstone_lamp", lit=False)
    return s


def steel_drum():
    """A tank and pipe feeding a Steel Drum on the left, a second Drum (hidden until placed) on the right, and a Create
    Mechanical Bearing in the back with a platform and a third Drum for the contraption part."""
    s = Structure("infrastructure/steel_drum", 11, 5, 8)
    tank(s, 0, 1, 2)
    pipe(s, 1, 1, 2, "west", "east")
    s.put(2, 1, 2, ours("steel_drum"))
    s.put(6, 1, 2, ours("steel_drum"))
    motor(s, 8, 1, 5, "up")
    s.put(8, 2, 5, "create:mechanical_bearing", facing="up")
    for x in (7, 8, 9):
        s.put(x, 3, 5, "minecraft:oak_planks")
    s.put(8, 4, 5, ours("steel_drum"))
    return s


def weighbridge():
    """A Weighbridge in the middle; a Comparator and a lamp on its east side, a Display Link on its south side feeding
    three Nixie tubes."""
    s = Structure("infrastructure/weighbridge", 7, 4, 7)
    s.put(2, 1, 2, ours("weighbridge"))
    s.put(3, 1, 2, "minecraft:comparator", facing="west", mode="compare", powered=False)
    s.put(4, 1, 2, "minecraft:redstone_lamp", lit=False)
    s.put(2, 1, 3, "create:display_link", facing="south", powered=False,
          nbt={"id": "create:display_link", "TargetLine": Int(0),
               "TargetOffset": {"X": Int(0), "Y": Int(0), "Z": Int(1)}})
    for x, index in ((3, 0), (2, 1), (1, 2)):
        s.put(x, 1, 4, "create:nixie_tube", double_face="floor", facing="west",
              nbt={"id": "create:nixie_tube", "CustomText": '{"text":"      "}',
                   "CustomTextIndex": Int(index), "RawCustomText": "      "})
    return s


STRUCTURES = [smokestack, smokestack_boiler, compressed_smokestack, blast_door, steel_silo, steel_drum, weighbridge]

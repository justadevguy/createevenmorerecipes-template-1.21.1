"""Ponder structures of the Frontier update, Zinc and Brass group (read by tools/gen_ponder_structures.py).

Scenes: frontier/ponder/scenes/ZincBrassScenes (galvanizing_vat, galvanized_fluids, glassworks, brass_lathe, crafting_bench). Structure
names carry the `frontier/` folder, so the files are `ponder/frontier/<name>.nbt`.

Galvanizing Vat: a Blaze Burner (Heated) at (2, 1, 3) with the Vat above it at y = 2, a pipe west of it into a tank (on
a casing, like the Sand Caster's) for the Molten Zinc, and a stripped oak log at (5, 1, 3) for the casing step.

Galvanized fluids: a row at z = 2: tank (0), pipe (1), pump facing east (2), pipe (3), tank (4), a motor north of the
pump at (2, 1, 1). Everything is a Galvanized block.

Glassworks: two rows, z = 2 (Glassworks) and z = 6 (Compressed Glassworks, shown later). Each is a Blaze Burner at
(4, 1, z), the machine above it at (4, 2, z) with its shaft along X, a shaft at (3, 2, z) and a motor at (2, 2, z).

Brass Lathe: the Lathe at (2, 1, 2) on a motor set into the base plate.

Brass Crafting Bench: the bench at (3, 1, 3) on a motor, an inserting Andesite Funnel west of it (2, 1, 3), an extracting
one east (4, 1, 3) with a depot in front (5, 1, 3), on a 7x7 plate.
"""

from gen_ponder_structures import Structure, burner, motor, ours, pipe, tank


def galvanizing_vat():
    s = Structure("frontier/galvanizing_vat", 7, 4, 7)
    burner(s, 2, 1, 3, "south")
    s.put(2, 2, 3, ours("galvanizing_vat"))
    pipe(s, 1, 2, 3, "west", "east")
    s.put(0, 1, 3, "create:andesite_casing")
    tank(s, 0, 2, 3)
    s.put(5, 1, 3, "minecraft:stripped_oak_log", axis="y")
    return s


def _galvanized_pipe(s, x, y, z, *sides):
    props = {d: (d in sides) for d in ("up", "down", "north", "south", "east", "west")}
    s.put(x, y, z, ours("galvanized_fluid_pipe"), **props)


def _galvanized_tank(s, x, y, z):
    s.put(x, y, z, ours("galvanized_fluid_tank"), top=True, bottom=True, shape="window")


def galvanized_fluids():
    s = Structure("frontier/galvanized_fluids", 5, 3, 5)
    _galvanized_tank(s, 0, 1, 2)
    _galvanized_pipe(s, 1, 1, 2, "west", "east")
    s.put(2, 1, 2, ours("galvanized_mechanical_pump"), facing="east")
    _galvanized_pipe(s, 3, 1, 2, "west", "east")
    _galvanized_tank(s, 4, 1, 2)
    motor(s, 2, 1, 1, "south")
    return s


def glassworks():
    s = Structure("frontier/glassworks", 9, 4, 9)
    for z, block in ((2, "glassworks"), (6, "compressed_glassworks")):
        burner(s, 4, 1, z, "south")
        s.put(4, 2, z, ours(block), axis="x")
        s.put(3, 2, z, "create:shaft", axis="x")
        motor(s, 2, 2, z, "east")
    return s


def brass_lathe():
    s = Structure("frontier/brass_lathe", 5, 3, 5)
    motor(s, 2, 0, 2, "up")
    s.put(2, 1, 2, ours("brass_lathe"))
    return s


def crafting_bench():
    s = Structure("frontier/crafting_bench", 7, 3, 7)
    motor(s, 3, 0, 3, "up")
    s.put(3, 1, 3, ours("brass_crafting_bench"))
    s.put(2, 1, 3, "create:andesite_funnel", facing="west", extracting=False)
    s.put(4, 1, 3, "create:andesite_funnel", facing="east", extracting=True)
    s.put(5, 1, 3, "create:depot")
    return s


STRUCTURES = [galvanizing_vat, galvanized_fluids, glassworks, brass_lathe, crafting_bench]

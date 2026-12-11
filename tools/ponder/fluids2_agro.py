"""Ponder structures of Fluid Expansion II's Agrochemistry and Biorefinery scenes (read by tools/gen_ponder_structures.py).

Scenes: fluids2/ponder/scenes/AgroScenes (ids `fluids2/sewage_biogas`, `fluids2/algae_bioreactor`), files
`ponder/fluids2/<name>.nbt`. Each scene shows its finished build piece by piece; states the real blocks only reach on the
server (a digester run, a spun batch, crops growing) are set by the scene.
"""

from gen_ponder_structures import Structure, burner, motor, ours, pipe, tank


def _casing_tank(s, x, y, z):
    """A Create tank at (x, y, z), on an Andesite Casing when it is above the plate."""
    if y > 1:
        s.put(x, y - 1, z, "create:andesite_casing")
    tank(s, x, y, z)


def sewage_biogas():
    """Septic Inlet (1, 2, 2) on a casing, two pipes east to a Sewage Digester (4, 2, 2) over a Blaze Burner
    with a motor on top; Biogas east through two pipes to a Gas Turbine (7, 2, 2, facing west, unlit) with a shaft; Digestate
    south through a pipe to a tank (4, 2, 4). A farm to the south east: a Soil Conditioner tank (8, 2, 6), two pipes and a
    Fertigation Manifold (11, 2, 6) among wheat on a 5 x 5 patch of farmland (x 9-13, z 4-8) with a water source (13, 1, 6)."""
    s = Structure("fluids2/sewage_biogas", 14, 5, 9)
    s.put(1, 1, 2, "create:andesite_casing")
    s.put(1, 2, 2, ours("septic_inlet"))
    for x in (2, 3):
        pipe(s, x, 2, 2, "west", "east")
    burner(s, 4, 1, 2, "north")
    s.put(4, 2, 2, ours("sewage_digester"))
    motor(s, 4, 3, 2, "down")
    pipe(s, 4, 2, 3, "north", "south")
    _casing_tank(s, 4, 2, 4)
    for x in (5, 6):
        pipe(s, x, 2, 2, "west", "east")
    s.put(7, 1, 2, "create:andesite_casing")
    s.put(7, 2, 2, ours("gas_turbine"), facing="west", lit=False)
    s.put(8, 2, 2, "create:shaft", axis="x")
    # The farm.
    _casing_tank(s, 8, 2, 6)
    for x in (9, 10):
        pipe(s, x, 2, 6, "west", "east")
    s.put(11, 2, 6, ours("fertigation_manifold"))
    for x in range(9, 14):
        for z in range(4, 9):
            s.put(x, 1, z, "minecraft:farmland", moisture=2)
            if (x, z) not in ((9, 6), (10, 6), (11, 6), (13, 6)):
                s.put(x, 2, z, "minecraft:wheat", age=1)
    s.put(13, 1, 6, "minecraft:water", level=0)
    return s


def algae_bioreactor():
    """An Algae Bioreactor (2, 1, 3) with Glowstone on top (2, 2, 3), a Water tank north, a Carbon Dioxide tank south and an
    NPK tank west; Algae Slurry east through two pipes to a Centrifuge (5, 1, 3) with a motor on top; its output rises through
    a corner pair to a Hydrotreater (8, 2, 3) over an Extreme Blaze Burner with a motor on top and a Crude Hydrogen tank north
    (8, 2, 1); Bio Jet Fuel east through two pipes to a tank (11, 2, 3)."""
    s = Structure("fluids2/algae_bioreactor", 13, 5, 7)
    s.put(2, 1, 3, ours("algae_bioreactor"))
    s.put(2, 2, 3, "minecraft:glowstone")
    pipe(s, 2, 1, 2, "north", "south")
    tank(s, 2, 1, 1)
    pipe(s, 2, 1, 4, "north", "south")
    tank(s, 2, 1, 5)
    pipe(s, 1, 1, 3, "west", "east")
    tank(s, 0, 1, 3)
    for x in (3, 4):
        pipe(s, x, 1, 3, "west", "east")
    s.put(5, 1, 3, ours("centrifuge"))
    motor(s, 5, 2, 3, "down")
    pipe(s, 6, 1, 3, "west", "up")
    pipe(s, 6, 2, 3, "down", "east")
    pipe(s, 7, 2, 3, "west", "east")
    burner(s, 8, 1, 3, "north", ultra=True)
    s.put(8, 2, 3, ours("hydrotreater"))
    motor(s, 8, 3, 3, "down")
    pipe(s, 8, 2, 2, "north", "south")
    _casing_tank(s, 8, 2, 1)
    for x in (9, 10):
        pipe(s, x, 2, 3, "west", "east")
    _casing_tank(s, 11, 2, 3)
    return s


STRUCTURES = [sewage_biogas, algae_bioreactor]

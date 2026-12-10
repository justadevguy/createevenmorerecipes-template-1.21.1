"""Ponder structures for the Oil Works scenes (discovered by tools/gen_ponder_structures.py)."""

from gen_ponder_structures import Structure, burner, motor, ours, pipe


def fcc():
    s = Structure("oilworks_fcc", 7, 6, 7)
    burner(s, 3, 1, 3, "north", ultra=True)
    s.put(3, 2, 3, ours("fluid_catalytic_cracker"))
    s.put(3, 3, 3, "create:shaft", axis="y")
    s.put(3, 4, 3, "create:creative_motor", facing="down")
    return s


def coker():
    s = Structure("oilworks_coker", 9, 5, 7)
    burner(s, 2, 1, 3, "north", ultra=True)
    s.put(2, 2, 3, ours("delayed_coker"))
    s.put(6, 2, 3, ours("vacuum_segment"))
    s.put(5, 1, 3, ours("vacuum_pump"))
    motor(s, 5, 0, 3, "up")
    return s


def desalter():
    s = Structure("oilworks_desalter", 9, 6, 7)
    s.put(2, 1, 3, ours("desalter"))
    s.put(2, 2, 3, "create:shaft", axis="y")
    s.put(2, 3, 3, "create:creative_motor", facing="down")
    burner(s, 6, 1, 3, "north")
    s.put(6, 2, 3, ours("amine_treater"))
    return s


def gas():
    s = Structure("oilworks_gas", 9, 4, 7)
    s.put(2, 1, 3, ours("gas_wellhead"))
    for x in (5, 6, 7):
        for z in (2, 3, 4):
            s.put(x, 1, z, ours("tar_sand"))
    s.put(6, 2, 3, ours("tar_sand"))
    return s


def offshore():
    s = Structure("oilworks_offshore", 9, 8, 9)
    for x in range(1, 8):
        for z in range(1, 8):
            for y in (1, 2, 3):
                s.put(x, y, z, "minecraft:water", level=0)
    for y in (1, 2, 3):
        s.put(4, y, 4, ours("platform_riser"))
    for x in (3, 4, 5):
        for z in (3, 4, 5):
            s.put(x, 4, z, ours("platform_deck"))
    s.put(4, 5, 4, ours("offshore_wellhead"))
    s.put(1, 4, 1, ours("oil_boom"))
    s.put(7, 4, 7, ours("oil_boom"))
    s.put(1, 4, 7, ours("oil_boom"))
    s.put(7, 4, 1, ours("oil_boom"))
    return s


def safety():
    s = Structure("oilworks_safety", 9, 4, 7)
    pipe(s, 1, 1, 3, "east")
    pipe(s, 2, 1, 3, "west", "east")
    pipe(s, 3, 1, 3, "west", "east")
    s.put(0, 1, 3, ours("pig_launcher"), facing="east", pigs=3)
    s.put(5, 1, 3, ours("gas_detector"), power=0)
    s.put(7, 1, 3, "minecraft:campfire", lit=True)
    return s


STRUCTURES = [fcc, coker, desalter, gas, offshore, safety]

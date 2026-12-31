"""Ponder structures of Cryosteel (read by tools/gen_ponder_structures.py).

Scenes: industry4/ponder/scenes/CryosteelScenes. Structure names carry the `cryosteel/` folder, so the files are
`ponder/cryosteel/<name>.nbt`.

absolute_cold: a Cold Plate (2,2,2) beside a Cryo Chiller (3,2,2) turned from below (motor (3,0,2), shaft (3,1,2)).
cryo_forge: the Cryo Forge (Blazesteel tier, 5x4x5): controller (3,1,1) facing north, shell of Cryo Forge Casing x 1..5, y 1..4,
z 1..5, a Cold Plate in front of the controller (3,1,0), an item input hatch (2,2,1), a fluid input hatch (4,2,1), an item
output hatch (2,3,1) and a Kinetic Input Port on top (3,4,3) turned by a shaft (3,5,3) and a motor (3,6,3).
cryo_works_a: Cryogenic Treater (1,2,2) with a tank south of it (1,2,4) piped in at (1,2,3) and a Cold Plate (0,2,2); Cryo Shatter
Mill (4,2,2) with a Cold Plate (5,2,2); both turned from below.
cryo_works_b: Superconductor Winder (1,2,2) and Freeze Dryer (4,2,2) with a Cold Plate (3,2,2) and a Vacuum Pump (5,2,2), all
turned from below.
decor: like industry4/decor with the Cryosteel set and, in the row at z = 3 after the lamp, Frost Glass (7,1,3) and a pane (8,1,3).
"""

from gen_ponder_structures import Structure, motor, ours
from ponder.industry4 import _from_below, _tanked
from ponder.multiblocks import hatch, put_shell


def absolute_cold():
    s = Structure("cryosteel/absolute_cold", 7, 4, 5)
    s.put(2, 2, 2, ours("cold_plate"), cold="none")
    _from_below(s, 3, 2, ours("cryo_chiller"))
    return s


def cryo_forge():
    s = Structure("cryosteel/cryo_forge", 7, 8, 8)
    put_shell(s, 3, 1, 1, 5, 4, 5, "cryo_forge_casing", "cryo_forge_controller")
    s.put(3, 1, 0, ours("cold_plate"), cold="none")
    hatch(s, 2, 2, 1, "gm_item_input_hatch", "blazesteel")
    hatch(s, 4, 2, 1, "gm_fluid_input_hatch", "blazesteel")
    hatch(s, 2, 3, 1, "gm_item_output_hatch", "blazesteel")
    s.put(3, 4, 3, ours("gm_kinetic_input_port"), axis="y", tier="blazesteel")
    s.put(3, 5, 3, "create:shaft", axis="y")
    motor(s, 3, 6, 3, "down")
    return s


def cryo_works_a():
    s = Structure("cryosteel/cryo_works_a", 7, 5, 5)
    _tanked(s, 1, "cryogenic_treater")
    s.put(0, 2, 2, ours("cold_plate"), cold="none")
    _from_below(s, 4, 2, ours("cryo_shatter_mill"))
    s.put(5, 2, 2, ours("cold_plate"), cold="none")
    return s


def cryo_works_b():
    s = Structure("cryosteel/cryo_works_b", 7, 4, 5)
    _from_below(s, 1, 2, ours("superconductor_winder"))
    s.put(3, 2, 2, ours("cold_plate"), cold="none")
    _from_below(s, 4, 2, ours("freeze_dryer"))
    _from_below(s, 5, 2, ours("vacuum_pump"))
    return s


def decor():
    """A motor (1,0,1) under two shafts (1,1,1) and (1,2,1) (the scene encases the upper one), a Cryosteel Casing (3,1,1), a door
    (5,1,1) and, in the row at z = 3, plating, slab, stairs, catwalk, grating, bars, lamp, Frost Glass and a Frost Glass Pane."""
    s = Structure("cryosteel/decor", 9, 3, 5)
    motor(s, 1, 0, 1, "up")
    s.put(1, 1, 1, "create:shaft", axis="y")
    s.put(1, 2, 1, "create:shaft", axis="y")
    s.put(3, 1, 1, ours("cryosteel_casing"))
    for half in ("lower", "upper"):
        s.put(5, 1 if half == "lower" else 2, 1, ours("cryosteel_door"), facing="south", half=half, hinge="left",
              open=False, powered=False)
    s.put(0, 1, 3, ours("cryosteel_plating"))
    s.put(1, 1, 3, ours("cryosteel_plating_slab"), type="bottom", waterlogged=False)
    s.put(2, 1, 3, ours("cryosteel_plating_stairs"), facing="east", half="bottom", shape="straight", waterlogged=False)
    s.put(3, 1, 3, ours("cryosteel_catwalk"))
    s.put(4, 1, 3, ours("cryosteel_grating"))
    s.put(5, 1, 3, ours("cryosteel_bars"), north=False, south=False, east=False, west=False, waterlogged=False)
    s.put(6, 1, 3, ours("cryosteel_lamp"))
    s.put(7, 1, 3, ours("frost_glass"))
    s.put(8, 1, 3, ours("frost_glass_pane"), north=False, south=False, east=False, west=False, waterlogged=False)
    return s


STRUCTURES = [absolute_cold, cryo_forge, cryo_works_a, cryo_works_b, decor]

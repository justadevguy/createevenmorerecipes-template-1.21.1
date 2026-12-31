"""Ponder structures of Deep Freeze (read by tools/gen_ponder_structures.py).

Scenes: deepfreeze/ponder/scenes/DeepFreezeScenes. Structure names carry the `deepfreeze/` folder.
Cold machines take their shaft from the TOP (Industry4MachineBlock); the Cold Plate stands right beside them.
"""

from gen_ponder_structures import Structure, motor, ours, pipe, shaft, stressometer, tank
from ponder.multiblocks import hatch, put_shell


def _plate(s, x, z, block="cold_plate"):
    s.put(x, 1, z, ours(block), cold="none")


def _top_driven(s, x, z, block):
    s.put(x, 1, z, ours(block))
    s.put(x, 2, z, "create:shaft", axis="y")
    motor(s, x, 3, z, "down")


def ladder():
    s = Structure("deepfreeze/ladder", 7, 2, 5)
    for x in (1, 3, 5):
        s.put(x, 1, 2, "create:depot")
    return s


def network():
    s = Structure("deepfreeze/network", 7, 4, 6)
    _plate(s, 0, 2)
    for x in (1, 2, 3):
        s.put(x, 1, 2, ours("cold_manifold"), cold="none", hops=0)
    _top_driven(s, 4, 2, "flash_freezer")
    s.put(2, 1, 1, ours("frost_sensor"), sensed="none")
    _plate(s, 1, 4, "ice_chest")
    _plate(s, 4, 4, "compressed_cold_plate")
    return s


def _cold_machine(name, block):
    s = Structure(name, 5, 4, 5)
    _plate(s, 1, 2)
    _top_driven(s, 2, 2, block)
    return s


def flash_freezer():
    return _cold_machine("deepfreeze/flash_freezer", "flash_freezer")


def crystallizer():
    return _cold_machine("deepfreeze/crystallizer", "cryo_crystallizer")


def deposition():
    s = _cold_machine("deepfreeze/deposition", "vacuum_deposition_chamber")
    motor(s, 3, 0, 2, "up")
    s.put(3, 1, 2, ours("vacuum_pump"))
    return s


def arsenal():
    s = Structure("deepfreeze/arsenal", 5, 4, 5)
    motor(s, 2, 0, 2, "up")
    s.put(2, 1, 2, "create:shaft", axis="y")
    s.put(2, 2, 2, ours("ordnance_filling_station"))
    s.put(4, 1, 2, "create:andesite_casing")
    tank(s, 4, 2, 2)
    pipe(s, 3, 2, 2, "west", "east")
    return s


def _grand(name, height, depth, wall, controller, tier):
    top = height  # the roof layer (the shell starts at y = 1)
    s = Structure(name, 7, top + 3, depth + 2)
    put_shell(s, 3, 1, 1, 5, height, depth, wall, controller)
    _plate(s, 3, 0)
    hatch(s, 2, 2, 1, "gm_item_input_hatch", tier)
    hatch(s, 4, 2, 1, "gm_item_output_hatch", tier)
    hatch(s, 2, 3, 1, "gm_fluid_input_hatch", tier)
    s.put(3, top, 3, ours("gm_kinetic_input_port"), axis="y", tier=tier)
    s.put(3, top + 1, 3, "create:shaft", axis="y")
    motor(s, 3, top + 2, 3, "down")
    return s


def foundry():
    return _grand("deepfreeze/foundry", 5, 5, "superconductor_casing", "superconductor_foundry_controller", "cryosteel")


def hall():
    return _grand("deepfreeze/hall", 4, 7, "deep_freeze_casing", "deep_freeze_hall_controller", "titanium")


def turbine():
    s = Structure("deepfreeze/turbine", 5, 3, 5)
    tank(s, 0, 1, 2)
    pipe(s, 1, 1, 2, "west", "east")
    s.put(2, 1, 2, ours("boil_off_turbine"), facing="west", lit=False)
    shaft(s, 3, 1, 2, "x")
    stressometer(s, 4, 1, 2)
    pipe(s, 2, 1, 3, "north", "south")
    tank(s, 2, 1, 4)
    return s


def collector():
    s = Structure("deepfreeze/collector", 7, 3, 7)
    s.put(3, 1, 3, ours("magnetic_collector"))
    s.put(2, 1, 3, "minecraft:chest", facing="north", type="single", waterlogged=False)
    return s


def decor():
    s = Structure("deepfreeze/decor", 9, 3, 7)
    for x, block in enumerate(("frosted_cobble", "permafrost", "rime_bricks", "glacial_bricks")):
        s.put(x + 1, 1, 1, ours(block))
    s.put(5, 1, 1, ours("glacial_brick_stairs"), facing="east", half="bottom", shape="straight", waterlogged=False)
    s.put(6, 1, 1, ours("glacial_brick_slab"), type="bottom", waterlogged=False)
    s.put(1, 1, 3, ours("cryo_insulation_casing"))
    s.put(2, 1, 3, ours("cryo_insulation_panel_block"))
    for half, y in (("lower", 1), ("upper", 2)):
        s.put(4, y, 3, ours("cryo_hatch_door"), facing="south", half=half, hinge="left", open=False, powered=False)
    s.put(6, 1, 3, ours("cryo_lamp"))
    s.put(1, 1, 5, ours("rime_crystal_cluster"))
    s.put(2, 1, 5, ours("rime_lantern"))
    for x, block in ((4, "insulated_glass_pane"), (5, "mirror_glass_pane")):
        s.put(x, 1, 5, ours(block), north=False, south=False, east=True, west=True, waterlogged=False)
    s.put(7, 1, 5, ours("frost_vent"))
    return s


STRUCTURES = [ladder, network, flash_freezer, crystallizer, deposition, arsenal, foundry, hall, turbine, collector, decor]

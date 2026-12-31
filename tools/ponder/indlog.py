"""Ponder structures of the Industrial Logistics update (read by tools/gen_ponder_structures.py).

Scenes: indlog/ponder/scenes/IndLogScenes. Structure files are `ponder/indlog/<name>.nbt`. Every structure is a row of the
blocks a scene explains on a Create base plate, one block per two cells (so the scene can point at each), shown one by one.

- line_production (7): Line Feeder, Fluid Production Port, Production Planner at (1|3|5, 1, 3).
- line_monitoring (7): Line Efficiency Meter, Andon Tower, Shift Timer.
- freight (9): Container Packager, Pallet Wrapper, Freight Frogport, Freight Postbox at x = 1, 3, 5, 7.
- bulk (9): Canister Rack, Cylinder Rack, Fluid Router, Pumping Station.
- gravity_rollers (7): the three Gravity Rollers.
- freight_lift (5): two Freight Lifts at (2, 1, 2) and (2, 5, 2) on a vertical shaft.
- warehouse (11): Racking Bay, Heavy and Compressed Racking Bay, Picking Display, Cross-Dock Gate.
- twin_tiers (7): z = 1 Line Feeders, z = 3 Container Packagers, z = 5 Pumping Stations; x = 1 plain, 3 Compressed, 5 Supercompressed.
"""

from gen_ponder_structures import Structure, ours, shaft


def row(name, size, blocks):
    s = Structure("indlog/" + name, size, 3, size)
    for i, block in enumerate(blocks):
        s.put(1 + 2 * i, 1, size // 2, ours(block))
    return s


def line_production():
    return row("line_production", 7, ["line_feeder", "fluid_production_port", "production_planner"])


def line_monitoring():
    return row("line_monitoring", 7, ["line_efficiency_meter", "andon_tower", "shift_timer"])


def freight():
    return row("freight", 9, ["container_packager", "pallet_wrapper", "freight_frogport", "freight_postbox"])


def bulk():
    return row("bulk", 9, ["canister_rack", "cylinder_rack", "fluid_router", "pumping_station"])


def gravity_rollers():
    return row("gravity_rollers", 7, ["gravity_roller", "steel_gravity_roller", "blazesteel_gravity_roller"])


def freight_lift():
    s = Structure("indlog/freight_lift", 5, 7, 5)
    s.put(2, 1, 2, ours("freight_lift"))
    for y in (2, 3, 4):
        shaft(s, 2, y, 2, "y")
    s.put(2, 5, 2, ours("freight_lift"))
    return s


def warehouse():
    return row("warehouse", 11, ["racking_bay", "heavy_racking_bay", "compressed_racking_bay", "picking_display", "cross_dock_gate"])


def twin_tiers():
    s = Structure("indlog/twin_tiers", 7, 3, 7)
    for z, base in ((1, "line_feeder"), (3, "container_packager"), (5, "pumping_station")):
        for x, prefix in ((1, ""), (3, "compressed_"), (5, "supercompressed_")):
            s.put(x, 1, z, ours(prefix + base))
    return s


STRUCTURES = [line_production, line_monitoring, freight, bulk, gravity_rollers, freight_lift, warehouse, twin_tiers]

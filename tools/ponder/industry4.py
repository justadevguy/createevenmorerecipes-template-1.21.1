"""Ponder structures of Industry IV (read by tools/gen_ponder_structures.py).

Scenes: industry4/ponder/scenes/Industry4Scenes. Structure names carry the `industry4/` folder, so the files are
`ponder/industry4/<name>.nbt`.

chain: the Carbon Steel chain in a row along x. The Vacuum Arc Remelter (1,2,2) is turned from below and has a Vacuum
Pump (0,2,2, also turned from below) on its west side; the Cementation Furnace (4,2,2) stands on a Superheated Blaze
Burner and the Quench & Temper Line (7,2,2) on a Heated one, both turned by a shaft and motor on top.
mills: Rail Mill (1,2,2), Rebar Mill (3,2,2) and Spring Coiler (5,2,2), each over a shaft and a motor.
fluid_machines: Gun Barrel Drill (1,2,2) with a tank south of it (1,2,4) piped in at (1,2,3), Edge Grinder (3,2,2) and
Wire Rope Walk (5,2,2) over shafts, and the Case-Hardening Bath (7,2,2) on a Heated Blaze Burner, turned from the top.
foundry_line: Core Oven (1,2,2) on a Heated Blaze Burner, Pattern Shop Bench (3,2,2), Casting Conveyor (5,2,2) with a tank
south of it (5,2,4) piped in at (5,2,3), Sand Reclaimer (7,2,2); all but the oven turned from below.
finishing: Belt Grinder (1,2,2) and Drill Press (3,2,2) with a tank (3,2,4) piped in at (3,2,3), turned from below.
steel_line: Wire Drawing Bench (1,2,2) with a tank south of it (1,2,4) piped in at (1,2,3), Shot Peening Cabinet (3,2,2), Tube Mill
(5,2,2) with a tank (5,2,4) piped in at (5,2,3), all turned from below.
inspection: Ultrasonic Flaw Detector (1,2,2) with a tank (1,2,4) piped in at (1,2,3), turned from below; the Isothermal Forge (4,2,2)
on a Superheated Blaze Burner, turned from the top.
titanium_line: Anodizing Bath (1,2,2), Plate Heat Exchanger (3,2,2) and Electrical Discharge Machine (5,2,2), each with a tank
south of it (x,2,4) piped in at (x,2,3), turned from below.
blazesteel_line: Radiant Heat Wall (1,2,2) and Soaking Pit (4,2,2) on Superheated Blaze Burners, turned from the top.
forge_line: Drop Forge (1,2,2) turned from below; Plasma Arc Furnace (3,2,2) on a Superheated Blaze Burner, turned from the top, with a
tank (3,2,4) piped in at (3,2,3); Casting Pit (5,2,2) with a tank (5,2,4) piped in at (5,2,3), turned from below; Vacuum Pump (7,2,2)
and Mass Driver (8,2,2), both turned from below.
"""

from gen_ponder_structures import Structure, motor, ours, pipe, tank


def _from_below(s, x, z, block):
    motor(s, x, 0, z, "up")
    s.put(x, 1, z, "create:shaft", axis="y")
    s.put(x, 2, z, block)


def _on_burner(s, x, z, block, blaze):
    s.put(x, 1, z, "create:blaze_burner", facing="south", blaze=blaze)
    s.put(x, 2, z, block)
    s.put(x, 3, z, "create:shaft", axis="y")
    motor(s, x, 4, z, "down")


def chain():
    s = Structure("industry4/chain", 9, 5, 5)
    _from_below(s, 0, 2, ours("vacuum_pump"))
    _from_below(s, 1, 2, ours("vacuum_arc_remelter"))
    _on_burner(s, 4, 2, ours("cementation_furnace"), "seething")
    _on_burner(s, 7, 2, ours("quench_temper_line"), "kindled")
    return s


def mills():
    s = Structure("industry4/mills", 7, 3, 5)
    for x, machine in ((1, "rail_mill"), (3, "rebar_mill"), (5, "spring_coiler")):
        _from_below(s, x, 2, ours(machine))
    return s


def fluid_machines():
    s = Structure("industry4/fluid_machines", 9, 5, 5)
    _from_below(s, 1, 2, ours("gun_barrel_drill"))
    s.put(1, 1, 4, "create:andesite_casing")
    tank(s, 1, 2, 4)
    pipe(s, 1, 2, 3, "north", "south")
    _from_below(s, 3, 2, ours("edge_grinder"))
    _from_below(s, 5, 2, ours("wire_rope_walk"))
    _on_burner(s, 7, 2, ours("case_hardening_bath"), "kindled")
    return s


def foundry_line():
    s = Structure("industry4/foundry_line", 9, 5, 5)
    _on_burner(s, 1, 2, ours("core_oven"), "kindled")
    _from_below(s, 3, 2, ours("pattern_shop_bench"))
    _from_below(s, 5, 2, ours("casting_conveyor"))
    s.put(5, 1, 4, "create:andesite_casing")
    tank(s, 5, 2, 4)
    pipe(s, 5, 2, 3, "north", "south")
    _from_below(s, 7, 2, ours("sand_reclaimer"))
    return s


def finishing():
    s = Structure("industry4/finishing", 5, 5, 5)
    _from_below(s, 1, 2, ours("belt_grinder"))
    _from_below(s, 3, 2, ours("drill_press"))
    s.put(3, 1, 4, "create:andesite_casing")
    tank(s, 3, 2, 4)
    pipe(s, 3, 2, 3, "north", "south")
    return s


def _tanked(s, x, machine):
    _from_below(s, x, 2, ours(machine))
    s.put(x, 1, 4, "create:andesite_casing")
    tank(s, x, 2, 4)
    pipe(s, x, 2, 3, "north", "south")


def steel_line():
    s = Structure("industry4/steel_line", 7, 5, 5)
    _tanked(s, 1, "wire_drawing_bench")
    _from_below(s, 3, 2, ours("shot_peening_cabinet"))
    _tanked(s, 5, "tube_mill")
    return s


def inspection():
    s = Structure("industry4/inspection", 7, 5, 5)
    _tanked(s, 1, "ultrasonic_flaw_detector")
    _on_burner(s, 4, 2, ours("isothermal_forge"), "seething")
    return s


def titanium_line():
    s = Structure("industry4/titanium_line", 7, 5, 5)
    _tanked(s, 1, "anodizing_bath")
    _tanked(s, 3, "plate_heat_exchanger")
    _tanked(s, 5, "electrical_discharge_machine")
    return s


def blazesteel_line():
    s = Structure("industry4/blazesteel_line", 7, 5, 5)
    _on_burner(s, 1, 2, ours("radiant_heat_wall"), "seething")
    _on_burner(s, 4, 2, ours("soaking_pit"), "seething")
    return s


def forge_line():
    s = Structure("industry4/forge_line", 9, 5, 5)
    _from_below(s, 1, 2, ours("drop_forge"))
    _on_burner(s, 3, 2, ours("plasma_arc_furnace"), "seething")
    s.put(3, 1, 4, "create:andesite_casing")
    tank(s, 3, 2, 4)
    pipe(s, 3, 2, 3, "north", "south")
    _tanked(s, 5, "casting_pit")
    _from_below(s, 7, 2, ours("vacuum_pump"))
    _from_below(s, 8, 2, ours("mass_driver"))
    return s


def decor():
    """Chat 7: a motor (1,0,1) under two shafts (1,1,1) and (1,2,1) (the scene encases the upper one), a Carbon Steel Casing
    (3,1,1), a door (5,1,1) and, in the row at z = 3, plating, slab, stairs, catwalk, grating, bars and lamp."""
    s = Structure("industry4/decor", 7, 3, 5)
    motor(s, 1, 0, 1, "up")
    s.put(1, 1, 1, "create:shaft", axis="y")
    s.put(1, 2, 1, "create:shaft", axis="y")
    s.put(3, 1, 1, ours("carbon_steel_casing"))
    for half in ("lower", "upper"):
        s.put(5, 1 if half == "lower" else 2, 1, ours("carbon_steel_door"), facing="south", half=half, hinge="left",
              open=False, powered=False)
    s.put(0, 1, 3, ours("carbon_steel_plating"))
    s.put(1, 1, 3, ours("carbon_steel_plating_slab"), type="bottom", waterlogged=False)
    s.put(2, 1, 3, ours("carbon_steel_plating_stairs"), facing="east", half="bottom", shape="straight", waterlogged=False)
    s.put(3, 1, 3, ours("carbon_steel_catwalk"))
    s.put(4, 1, 3, ours("carbon_steel_grating"))
    s.put(5, 1, 3, ours("carbon_steel_bars"), north=False, south=False, east=False, west=False, waterlogged=False)
    s.put(6, 1, 3, ours("carbon_steel_lamp"))
    return s


STRUCTURES = [chain, mills, fluid_machines, foundry_line, finishing, steel_line, inspection, titanium_line, blazesteel_line, forge_line, decor]

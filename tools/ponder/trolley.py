"""Ponder structures of the Overhead Trolley update (read by tools/gen_ponder_structures.py).

Scenes: trolley/ponder/scenes/TrolleyScenes. Structure files are `ponder/trolley/<name>.nbt`. Every scene shows its
structure piece by piece, so a structure holds the finished build. Connection flags are set by hand (Ponder runs no
placement logic).

overhead_line (9x5x6): Trolley Depot (0,3,2); rails along x at y = 3 up to (4,3,2), which turns down into (4,2,2); rails
  (5..6,2,2); an Unload Loading Station (7,2,2) facing east into a chest (8,2,2). A Drive Wheel (3,3,3) faces north
  against the rail (3,3,2), with a Creative Motor (3,3,4) behind it.
stations (10x3x5): chest (0,1,2), a Load station (1,1,2) facing west, rails, an Addressed Station (4,1,2) facing north into
  a chest (4,1,1), a rail, a Package Stop (6,1,2) facing north into a chest (6,1,1), a rail, a Trolley Buffer (8,1,2).
signals (11x4x5): Trolley Depot (0,1,2), rail, a Rail Switch (2,1,2) with output north, a branch rail + Buffer north, then
  east: rail, Signal Block (4), Rail Booster (5), Rail Brake (6), Trolley Detector (7), rail (8), Buffer (9).
sorting_yard (7x3x5): a Sorting Yard (3,1,2) with sorted east, north and west, a rail and a Trolley Depot on all four sides.

Trolley Expansion (scenes in TrolleyExpansionScenes):
upgrades (12x3x5): Anvil (1,1,2), Trolley Painter (3,1,2), Trolley Display Stand (5,1,2); a Colour Sorter (9,1,2) with
  painted exits east, north and west, a rail and a Trolley Depot on all four sides (depots at 7, 11, (9,1,0), (9,1,4)).
routes (9x4x5): Timetable Depot (0,1,2), rails, a Waypoint Post (3,1,2), rails, an unload Loading Station (6,1,2) facing
  north into a chest (6,1,1) with a Station Bell on top (6,2,2) and a Rail Call Button (6,1,3) on its south face; a
  filled Route Copier (1,1,4).
junctions (12x4x6): a line along x at z = 3: Depot (0), rail, Overflow Switch (2), rail, Ratio Switch (4) (each with a
  rail + Buffer branch north), rail, Fill Detector (6), Cargo Detector (7), Line Monitor (8), Merge Gate (9, second input
  from a rail + Depot south), rail, Buffer (11).
tankers (10x3x5): Fluid Tank (0,1,2), Fluid Station (1,1,2) facing west (Load), rails, Fluid Detector (4,1,2), rail, an
  Addressed Fluid Station (6,1,2) facing north into a Fluid Tank (6,1,1), rail, Trolley Depot (8,1,2).

Trolley Automation (scenes in TrolleyAutomationScenes): tuning, workshop, dispatch, orders, freight, trains are straight
lines at y = 1 built by line(): a part every second x, its inventory one block north.
"""

from gen_ponder_structures import Structure, motor, ours

SIDES = ("up", "down", "north", "south", "east", "west")


def conn(*sides):
    return {d: (d in sides) for d in SIDES}


def put(s, x, y, z, name, *sides, **props):
    s.put(x, y, z, ours(name), **conn(*sides), **props)


def chest(s, x, y, z, facing):
    s.put(x, y, z, "minecraft:chest", facing=facing, type="single", waterlogged=False)


def overhead_line():
    s = Structure("trolley/overhead_line", 9, 5, 6)
    put(s, 0, 3, 2, "trolley_depot", "east", auto=False)
    put(s, 1, 3, 2, "overhead_rail", "west", "east")
    put(s, 2, 3, 2, "overhead_rail", "west", "east")
    put(s, 3, 3, 2, "overhead_rail", "west", "east", "south")
    put(s, 4, 3, 2, "overhead_rail", "west", "down")
    put(s, 4, 2, 2, "overhead_rail", "up", "east")
    put(s, 5, 2, 2, "overhead_rail", "west", "east")
    put(s, 6, 2, 2, "overhead_rail", "west", "east")
    put(s, 7, 2, 2, "loading_station", "west", facing="east", mode="unload")
    chest(s, 8, 2, 2, "west")
    s.put(3, 3, 3, ours("drive_wheel"), facing="north")
    motor(s, 3, 3, 4, "north")
    return s


def stations():
    s = Structure("trolley/stations", 10, 3, 5)
    chest(s, 0, 1, 2, "east")
    put(s, 1, 1, 2, "loading_station", "east", facing="west", mode="load")
    put(s, 2, 1, 2, "overhead_rail", "west", "east")
    put(s, 3, 1, 2, "overhead_rail", "west", "east")
    put(s, 4, 1, 2, "addressed_station", "west", "east", facing="north", mode="unload")
    chest(s, 4, 1, 1, "south")
    put(s, 5, 1, 2, "overhead_rail", "west", "east")
    put(s, 6, 1, 2, "package_stop", "west", "east", facing="north", mode="unload")
    chest(s, 6, 1, 1, "south")
    put(s, 7, 1, 2, "overhead_rail", "west", "east")
    put(s, 8, 1, 2, "trolley_buffer", "west", auto=False)
    return s


def signals():
    s = Structure("trolley/signals", 11, 4, 5)
    put(s, 0, 1, 2, "trolley_depot", "east", auto=False)
    put(s, 1, 1, 2, "overhead_rail", "west", "east")
    put(s, 2, 1, 2, "rail_switch", "west", "east", "north", output="north", powered=False)
    put(s, 2, 1, 1, "overhead_rail", "south", "north")
    put(s, 2, 1, 0, "trolley_buffer", "south", auto=False)
    put(s, 3, 1, 2, "overhead_rail", "west", "east")
    put(s, 4, 1, 2, "signal_block", "west", "east", powered=False, lit=False)
    put(s, 5, 1, 2, "rail_booster", "west", "east", powered=False, lit=False)
    put(s, 6, 1, 2, "rail_brake", "west", "east", powered=False, lit=False)
    put(s, 7, 1, 2, "trolley_detector", "west", "east", powered=False, lit=False)
    put(s, 8, 1, 2, "overhead_rail", "west", "east")
    put(s, 9, 1, 2, "trolley_buffer", "west", auto=False)
    return s


def sorting_yard():
    s = Structure("trolley/sorting_yard", 7, 3, 5)
    s.put(3, 1, 2, ours("sorting_yard"), **conn("west", "east", "north", "south"),
          sorted_north=True, sorted_east=True, sorted_west=True, sorted_south=False, sorted_up=False, sorted_down=False)
    put(s, 2, 1, 2, "overhead_rail", "west", "east")
    put(s, 1, 1, 2, "trolley_depot", "east", auto=False)
    put(s, 4, 1, 2, "overhead_rail", "west", "east")
    put(s, 5, 1, 2, "trolley_depot", "west", auto=False)
    put(s, 3, 1, 1, "overhead_rail", "south", "north")
    put(s, 3, 1, 0, "trolley_depot", "south", auto=False)
    put(s, 3, 1, 3, "overhead_rail", "south", "north")
    put(s, 3, 1, 4, "trolley_depot", "north", auto=False)
    return s


def upgrades():
    s = Structure("trolley/upgrades", 12, 3, 5)
    s.put(1, 1, 2, "minecraft:anvil", facing="north")
    s.put(3, 1, 2, ours("trolley_painter"))
    s.put(5, 1, 2, ours("trolley_display_stand"))
    put(s, 7, 1, 2, "trolley_depot", "east", auto=False)
    put(s, 8, 1, 2, "overhead_rail", "west", "east")
    s.put(9, 1, 2, ours("colour_sorter"), **conn("west", "east", "north", "south"),
          sorted_north=True, sorted_east=True, sorted_west=True, sorted_south=False, sorted_up=False, sorted_down=False)
    put(s, 10, 1, 2, "overhead_rail", "west", "east")
    put(s, 11, 1, 2, "trolley_depot", "west", auto=False)
    put(s, 9, 1, 1, "overhead_rail", "south", "north")
    put(s, 9, 1, 0, "trolley_depot", "south", auto=False)
    put(s, 9, 1, 3, "overhead_rail", "south", "north")
    put(s, 9, 1, 4, "trolley_depot", "north", auto=False)
    return s


def routes():
    s = Structure("trolley/routes", 9, 4, 5)
    put(s, 0, 1, 2, "timetable_depot", "east", auto=False)
    put(s, 1, 1, 2, "overhead_rail", "west", "east")
    put(s, 2, 1, 2, "overhead_rail", "west", "east")
    put(s, 3, 1, 2, "waypoint_post", "west", "east")
    put(s, 4, 1, 2, "overhead_rail", "west", "east")
    put(s, 5, 1, 2, "overhead_rail", "west", "east")
    put(s, 6, 1, 2, "loading_station", "west", facing="north", mode="unload")
    chest(s, 6, 1, 1, "south")
    s.put(6, 2, 2, ours("station_bell"), facing="up", powered=False)
    s.put(6, 1, 3, ours("rail_call_button"), facing="south", powered=False)
    s.put(1, 1, 4, ours("route_copier"), filled=True)
    return s


def junctions():
    s = Structure("trolley/junctions", 12, 4, 6)
    put(s, 0, 1, 3, "trolley_depot", "east", auto=False)
    put(s, 1, 1, 3, "overhead_rail", "west", "east")
    put(s, 2, 1, 3, "overflow_switch", "west", "east", "north", output="north", powered=False)
    put(s, 2, 1, 2, "overhead_rail", "south", "north")
    put(s, 2, 1, 1, "trolley_buffer", "south", auto=False)
    put(s, 3, 1, 3, "overhead_rail", "west", "east")
    put(s, 4, 1, 3, "ratio_switch", "west", "east", "north", output="north", powered=False)
    put(s, 4, 1, 2, "overhead_rail", "south", "north")
    put(s, 4, 1, 1, "trolley_buffer", "south", auto=False)
    put(s, 5, 1, 3, "overhead_rail", "west", "east")
    put(s, 6, 1, 3, "fill_detector", "west", "east", powered=False, lit=False)
    put(s, 7, 1, 3, "cargo_detector", "west", "east", powered=False, lit=False)
    put(s, 8, 1, 3, "line_monitor", "west", "east", powered=False, lit=False)
    put(s, 9, 1, 3, "merge_gate", "west", "east", "south", powered=False, lit=False)
    put(s, 9, 1, 4, "overhead_rail", "south", "north")
    put(s, 9, 1, 5, "trolley_depot", "north", auto=False)
    put(s, 10, 1, 3, "overhead_rail", "west", "east")
    put(s, 11, 1, 3, "trolley_buffer", "west", auto=False)
    return s


def tankers():
    s = Structure("trolley/tankers", 10, 3, 5)
    s.put(0, 1, 2, "create:fluid_tank", top=True, bottom=True, shape="window")
    put(s, 1, 1, 2, "fluid_station", "east", facing="west", mode="load")
    put(s, 2, 1, 2, "overhead_rail", "west", "east")
    put(s, 3, 1, 2, "overhead_rail", "west", "east")
    put(s, 4, 1, 2, "fluid_detector", "west", "east", powered=False, lit=False)
    put(s, 5, 1, 2, "overhead_rail", "west", "east")
    put(s, 6, 1, 2, "addressed_fluid_station", "west", "east", facing="north", mode="unload")
    s.put(6, 1, 1, "create:fluid_tank", top=True, bottom=True, shape="window")
    put(s, 7, 1, 2, "overhead_rail", "west", "east")
    put(s, 8, 1, 2, "trolley_depot", "west", auto=False)
    return s


# ---- Trolley Automation (scenes in TrolleyAutomationScenes) ---------------------------------------------------------

def line(s, z, parts):
    """One straight line along x at y = 1: parts[i] sits at x = 2i. Each entry is (name, what is behind it, props);
    the block behind (a chest, vault or tank) stands at z - 1 and the part faces north into it."""
    for i, (name, behind, props) in enumerate(parts):
        x = 2 * i
        ends = (("west",) if i else ()) + (("east",) if i < len(parts) - 1 else ())
        if behind:
            props = dict(props, facing="north")
        put(s, x, 1, z, name, *ends, **props)
        if behind == "chest":
            chest(s, x, 1, z - 1, "south")
        elif behind == "vault":
            s.put(x, 1, z - 1, "create:item_vault", axis="x", large=False)
        elif behind == "tank":
            s.put(x, 1, z - 1, "create:fluid_tank", top=True, bottom=True, shape="window")
        if i < len(parts) - 1:
            put(s, x + 1, 1, z, "overhead_rail", "west", "east")


LIT = dict(lit=False)


def tuning():
    s = Structure("trolley/tuning", 11, 3, 5)
    line(s, 2, [("trolley_depot", None, dict(auto=False)), ("upgrade_bench", "chest", dict(mode="load")),
                ("trolley_service_bay", "chest", dict(mode="load")), ("lubricator_arm", None, {}),
                ("wear_detector", None, LIT), ("trolley_buffer", None, dict(auto=False))])
    s.put(0, 1, 4, "minecraft:anvil", facing="north")
    return s


def workshop():
    s = Structure("trolley/workshop", 13, 3, 5)
    line(s, 2, [("trolley_inserter", "chest", {}), ("trolley_assembler", "chest", {}), ("auto_painter", "chest", {}),
                ("route_programmer", "chest", {}), ("cargo_dumper", "chest", {}), ("bulk_loader", "chest", {}),
                ("trolley_ejector", "chest", {})])
    return s


def dispatch():
    s = Structure("trolley/dispatch", 9, 3, 5)
    line(s, 2, [("parking_yard", None, {}), ("dispatch_controller", None, {}),
                ("demand_station", "chest", dict(mode="load")), ("dispatch_monitor", None, LIT),
                ("trolley_buffer", None, dict(auto=False))])
    return s


def orders():
    s = Structure("trolley/orders", 11, 3, 6)
    line(s, 1, [("freight_requester", None, {}), ("stock_loading_station", "chest", {}),
                ("restock_station", "chest", {}), ("freight_board", None, {}),
                ("shortage_alarm", None, LIT), ("trolley_buffer", None, dict(auto=False))])
    line(s, 4, [("gauge_station", "chest", {}), ("batch_station", "chest", {}), ("cross_dock", None, {}),
                ("overflow_warehouse", "chest", {}), ("address_switch", None, dict(output="north", powered=False)),
                ("trolley_buffer", None, dict(auto=False))])
    return s


def freight():
    s = Structure("trolley/freight", 9, 5, 5)
    line(s, 2, [("vault_dock", "vault", {}), ("compressed_vault_dock", "vault", {}), ("fluid_dock", "tank", {}),
                ("floor_grabber", "chest", {}), ("trolley_buffer", None, dict(auto=False))])
    return s


def trains():
    s = Structure("trolley/trains", 11, 3, 5)
    line(s, 2, [("trolley_coupler", None, {}), ("train_signal", None, LIT), ("train_board", None, LIT),
                ("train_station", "chest", {}), ("decoupling_yard", None, {}), ("trolley_depot", None, dict(auto=False))])
    return s


STRUCTURES = [overhead_line, stations, signals, sorting_yard, upgrades, routes, junctions, tankers,
              tuning, workshop, dispatch, orders, freight, trains]

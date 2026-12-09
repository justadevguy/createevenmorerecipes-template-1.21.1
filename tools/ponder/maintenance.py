"""Ponder structures of the Maintenance update (read by tools/gen_ponder_structures.py).

Scenes: maintenance/ponder/scenes/MaintenanceScenes. Every scene shows its finished build piece by piece; buffs, tank
levels and held items are set by the scene (Ponder runs no server logic).
"""

from gen_ponder_structures import Structure, burner, lever, motor, ours, pipe, shaft, tank


def buff_items():
    """A Millstone on a motor set into the base plate, a Deployer east of it facing west (driven by a motor south of
    it) for the automated part."""
    s = Structure("maintenance/buff_items", 5, 3, 5)
    motor(s, 2, 0, 2, "up")
    s.put(2, 1, 2, "create:millstone")
    s.put(3, 1, 2, "create:deployer", facing="west", axis_along_first=False)
    motor(s, 3, 1, 3, "north")
    return s


def attachments():
    """A Millstone (west) with a Coolant Jacket on its north face, a Saw (east, blade up, driven from the south) with a
    Cutting Fluid Nozzle on its east face; tanks feed both through pipes."""
    s = Structure("maintenance/attachments", 5, 3, 5)
    motor(s, 1, 0, 2, "up")
    s.put(1, 1, 2, "create:millstone")
    s.put(1, 1, 1, ours("coolant_jacket"), facing="north")
    pipe(s, 1, 1, 0, "south", "west")
    tank(s, 0, 1, 0)
    s.put(3, 1, 2, "create:mechanical_saw", facing="up", axis_along_first=False)
    motor(s, 3, 1, 3, "north")
    s.put(4, 1, 2, ours("cutting_fluid_nozzle"), facing="east")
    pipe(s, 4, 1, 1, "south", "north")
    tank(s, 4, 1, 0)
    return s


def fuel_economy():
    """A Blaze Burner under a Basin."""
    s = Structure("maintenance/fuel_economy", 5, 3, 5)
    burner(s, 2, 1, 2)
    s.put(2, 2, 2, "create:basin")
    return s


def overdrive_coil():
    """An Overdrive Coil between two Millstones (each on a motor), a lever on top of the coil."""
    s = Structure("maintenance/overdrive_coil", 5, 3, 5)
    s.put(2, 1, 2, ours("overdrive_coil"), powered=False)
    for x in (1, 3):
        motor(s, x, 0, 2, "up")
        s.put(x, 1, 2, "create:millstone")
    lever(s, 2, 2, 2)
    return s


def speed_cap():
    """One shaft line along X (z = 3): motor, shaft, Overclock Governor, Saw (blade up), Drill (facing west) and a
    stone. A Bronze Heat Sink touches the Saw (north), a Cast Iron one the Drill (north) and a Steel one the Drill
    (south)."""
    s = Structure("maintenance/speed_cap", 7, 3, 7)
    motor(s, 6, 1, 3, "west")
    shaft(s, 5, 1, 3)
    s.put(4, 1, 3, ours("overclock_governor"), axis="x")
    s.put(3, 1, 3, "create:mechanical_saw", facing="up", axis_along_first=True)
    s.put(2, 1, 3, "create:mechanical_drill", facing="west")
    s.put(1, 1, 3, "minecraft:stone")
    s.put(3, 1, 2, ours("bronze_heat_sink"))
    s.put(2, 1, 2, ours("cast_iron_heat_sink"))
    s.put(2, 1, 4, ours("steel_heat_sink"))
    return s


def service_bay():
    """One shaft line along X (z = 3): motor, Service Bay, shaft, Saw (blade up), Drill (facing west), stone. A tank
    south of the bay feeds it through a pipe; a Service Gauge sits on the Drill's north face."""
    s = Structure("maintenance/service_bay", 7, 3, 7)
    motor(s, 6, 1, 3, "west")
    s.put(5, 1, 3, ours("service_bay"), axis="x")
    shaft(s, 4, 1, 3)
    s.put(3, 1, 3, "create:mechanical_saw", facing="up", axis_along_first=True)
    s.put(2, 1, 3, "create:mechanical_drill", facing="west")
    s.put(1, 1, 3, "minecraft:stone")
    s.put(2, 1, 2, ours("service_gauge"), facing="north", powered=False)
    pipe(s, 5, 1, 4, "north", "south")
    tank(s, 5, 1, 5)
    return s


STRUCTURES = [buff_items, attachments, fuel_economy, overdrive_coil, speed_cap, service_bay]

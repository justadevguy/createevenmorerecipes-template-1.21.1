"""Ponder structures of the Pyro update (read by tools/gen_ponder_structures.py).

Scenes: pyro/ponder/scenes/PyroScenes (ids `pyro/<name>`), files `ponder/pyro/<name>.nbt`. An engine's facing is its
firebox; its shaft leaves from the back.
"""

from gen_ponder_structures import Structure, lever, motor, ours, shaft, speedometer


def fire(s, x, y, z, name):
    s.put(x, y, z, ours(name), facing="north", lit=False)


def engine(s, x, y, z, name, **props):
    s.put(x, y, z, ours(name), facing="north", lit=False, **props)


def press():
    s = Structure("pyro/press", 7, 4, 7)
    motor(s, 2, 1, 3, "up")
    s.put(2, 2, 3, ours("fuel_briquette_press"))
    s.put(4, 1, 3, ours("ash_pan"))
    s.put(4, 2, 3, "create:blaze_burner", blaze="smouldering")
    return s


def open_fire():
    s = Structure("pyro/open_fire", 7, 7, 7)
    s.put(2, 1, 3, ours("ash_pan"))
    fire(s, 2, 2, 3, "fire_pit")
    for y in (3, 4, 5):
        s.put(2, y, 3, ours("flue_pipe"))
    fire(s, 4, 1, 3, "bonfire")
    fire(s, 6, 1, 3, "fireplace")
    return s


def fireworks():
    s = Structure("pyro/fireworks", 7, 4, 7)
    for x, name in ((1, "star_roller"), (3, "rocket_roller")):
        motor(s, x, 1, 2, "up")
        s.put(x, 2, 2, ours(name))
    s.put(5, 1, 2, ours("mortar_tube"), s0=False, s1=False, s2=False, s3=False)
    s.put(5, 1, 4, ours("mortar_rack"), s0=False, s1=False, s2=False, s3=False)
    s.put(4, 1, 4, ours("firing_board"), power=0)
    return s


def demolition():
    s = Structure("pyro/demolition", 9, 3, 7)
    s.put(1, 1, 1, ours("plunger_detonator"), facing="north", powered=False)
    s.put(3, 1, 1, ours("trench_charge"), facing="south")
    s.put(5, 1, 1, ours("terrace_charge"))
    s.put(7, 1, 1, ours("dynamite_stick"))
    s.put(5, 1, 4, ours("blast_blanket"))
    motor(s, 2, 1, 5, "north")
    s.put(2, 2, 5, ours("dynamite_roller"))
    return s


def engines():
    s = Structure("pyro/engines", 7, 4, 7)
    s.put(1, 1, 2, "create:blaze_burner", blaze="smouldering")
    engine(s, 1, 2, 2, "stirling_engine")
    engine(s, 4, 1, 2, "two_stroke_engine")
    for x, y in ((1, 2), (4, 1)):
        shaft(s, x, y, 3, "z")
        speedometer(s, x, y, 4, "z")
    s.put(5, 1, 2, ours("throttle_valve"), setting=8)
    return s


def tank_engines():
    s = Structure("pyro/tank_engines", 7, 4, 7)
    engine(s, 1, 1, 2, "gas_engine")
    engine(s, 3, 1, 2, "rotary_engine")
    engine(s, 5, 1, 2, "cogeneration_unit", blaze="none")
    s.put(5, 2, 2, "create:basin")
    for x in (1, 3, 5):
        shaft(s, x, 1, 3, "z")
        speedometer(s, x, 1, 4, "z")
    return s


def burners():
    s = Structure("pyro/burners", 7, 6, 7)
    s.put(1, 1, 3, ours("ash_pan"))
    s.put(1, 2, 3, ours("pellet_burner"), facing="north", blaze="smouldering")
    s.put(1, 3, 3, ours("heat_conduit"), down=True, east=True, up=False, north=False, south=False, west=False)
    s.put(2, 3, 3, ours("heat_conduit"), west=True, east=True, up=False, down=False, north=False, south=False)
    s.put(3, 3, 3, ours("heat_conduit"), west=True, up=True, down=False, east=False, north=False, south=False)
    s.put(3, 4, 3, ours("heat_vent"), blaze="smouldering")
    s.put(3, 5, 3, "create:basin")
    s.put(5, 1, 3, ours("gas_burner"), facing="north", blaze="smouldering")
    s.put(6, 1, 3, ours("oil_burner"), facing="north", blaze="smouldering")
    return s


def storage():
    s = Structure("pyro/storage", 7, 5, 7)
    s.put(3, 1, 3, ours("pellet_burner"), facing="north", blaze="smouldering")
    s.put(3, 2, 3, ours("storage_heater"), blaze="none")
    s.put(3, 3, 3, "create:basin")
    s.put(2, 2, 3, ours("burner_gauge"), facing="west")
    return s


def safety():
    s = Structure("pyro/safety", 9, 3, 9)
    s.put(1, 1, 3, ours("heat_detector"), face="floor", facing="north", power=0, hot=False)
    s.put(3, 1, 3, ours("fire_control_panel"), facing="north", alarm=False)
    s.put(5, 1, 3, ours("factory_siren"))
    s.put(7, 1, 3, ours("firebreak"))
    for x in (6, 7, 8):
        s.put(x, 1, 6, "minecraft:oak_planks")
    return s


def traps():
    s = Structure("pyro/traps", 9, 3, 9)
    s.put(1, 1, 5, ours("steel_flame_jet_trap"), facing="north", powered=False)
    lever(s, 1, 1, 6)
    s.put(3, 1, 4, ours("incendiary_mine"), armed=True)
    s.put(5, 1, 4, ours("ember_bed"), lit=False)
    s.put(7, 1, 4, ours("napalm_pit"), lit=False)
    s.put(5, 1, 7, ours("smoke_screen_generator"))
    lever(s, 4, 1, 7)
    return s


def upgrades():
    s = Structure("pyro/upgrades", 7, 4, 7)
    s.put(3, 1, 3, ours("ash_pan"))
    engine(s, 3, 2, 3, "two_stroke_engine")
    s.put(2, 2, 3, ours("turbocharger"))
    s.put(4, 2, 3, ours("nitrous_injector"))
    s.put(5, 1, 3, "minecraft:stone")
    lever(s, 5, 2, 3)
    s.put(3, 3, 3, ours("exhaust_recuperator"), blaze="smouldering")
    s.put(3, 2, 2, ours("catalytic_converter"))
    shaft(s, 3, 2, 4, "z")
    speedometer(s, 3, 2, 5, "z")
    return s


STRUCTURES = [press, open_fire, fireworks, demolition, engines, tank_engines, burners, storage, safety, traps, upgrades]

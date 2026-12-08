"""Ponder structures of the Quartz update's device scenes (read by tools/gen_ponder_structures.py).

Scenes: quartz/ponder/scenes/QuartzDeviceScenes. Every structure name starts with `quartz_devices_`. Each scene shows
its finished build piece by piece; states that the real blocks only reach on the server (a pulse, a lit lamp, a crop's
age, a collector's charge) are set by the scene, since Ponder runs no server logic.
"""

from gen_ponder_structures import Int, Structure, motor, ours, shaft, speedometer


def _wire(s, x, y, z):
    s.put(x, y, z, "minecraft:redstone_wire", north="none", east="side", south="none", west="side", power=0)


def oscillator():
    """Three rows along X (z = 1, 3, 5): an Oscillator facing west (its back, the input, is west; the output is
    east) with a Redstone Lamp in front of it. Row 3 is the same period as row 1 (the scene places it later), row 5
    has a period of 40 ticks."""
    s = Structure("quartz_devices_oscillator", 7, 3, 7)
    for z, period in ((1, 20), (3, 20), (5, 40)):
        s.put(1, 1, z, ours("quartz_oscillator"), facing="west", powered=False,
              nbt={"id": ours("quartz_oscillator"), "ScrollValue": Int(period)})
        s.put(2, 1, z, "minecraft:redstone_lamp", lit=False)
    return s


def sequencer():
    """Oscillator -> Sequencer -> three pieces of redstone dust -> lamp, all along X at z = 2, facing west."""
    s = Structure("quartz_devices_sequencer", 8, 3, 8)
    s.put(1, 1, 2, ours("quartz_oscillator"), facing="west", powered=False,
          nbt={"id": ours("quartz_oscillator"), "ScrollValue": Int(20)})
    s.put(2, 1, 2, ours("quartz_sequencer"), facing="west", powered=False)
    for x in (3, 4, 5):
        _wire(s, x, 1, 2)
    s.put(6, 1, 2, "minecraft:redstone_lamp", lit=False)
    return s


def piezo():
    """A Piezo Generator (shaft along X) under a Mechanical Press two blocks above it (an air gap between). The press
    is driven by a motor on a casing pillar behind it; speedometers sit on both sides of the generator's shafts."""
    s = Structure("quartz_devices_piezo", 7, 4, 7)
    s.put(3, 1, 2, ours("piezo_generator"), axis="x")
    shaft(s, 2, 1, 2)
    speedometer(s, 1, 1, 2, "x")
    shaft(s, 4, 1, 2)
    speedometer(s, 5, 1, 2, "x")
    for y in (1, 2):
        s.put(3, y, 3, "create:andesite_casing")
    motor(s, 3, 3, 3, "north")
    s.put(3, 3, 2, "create:mechanical_press", facing="north")
    return s


def tesla():
    """A motor and a shaft into a Tesla Coil (shaft along X) on the west; a zombie and a sheep (added by the scene)
    stand east of it."""
    s = Structure("quartz_devices_tesla", 9, 3, 9)
    motor(s, 0, 1, 3, "east")
    shaft(s, 1, 1, 3)
    s.put(2, 1, 3, ours("tesla_coil"), axis="x")
    return s


def storm_engine():
    """A Storm Engine (shaft along X) with a Storm Collector on its north and on its south side, each with a
    Lightning Rod standing up on it; a shaft and a speedometer lead east."""
    s = Structure("quartz_devices_storm_engine", 7, 4, 7)
    s.put(3, 1, 2, ours("storm_engine"), axis="x")
    shaft(s, 2, 1, 2)
    speedometer(s, 1, 1, 2, "x")
    shaft(s, 4, 1, 2)
    speedometer(s, 5, 1, 2, "x")
    for z in (1, 3):
        s.put(3, 1, z, ours("storm_collector"), charge_level=0)
        s.put(3, 2, z, "minecraft:lightning_rod", facing="up", powered=False, waterlogged=False)
    return s


def growth_crystal():
    """A Growth Crystal in the middle of a 7 x 7 field (farmland at y = 0, wheat on it; the plate is replaced). The
    box the crystal reaches is the whole structure: 7 x 3 x 7."""
    s = Structure("quartz_devices_growth_crystal", 7, 3, 7)
    for x in range(7):
        for z in range(7):
            if (x, z) == (3, 3):
                s.put(x, 0, z, "minecraft:dirt")
            else:
                s.put(x, 0, z, "minecraft:farmland", moisture=7)
                s.put(x, 1, z, "minecraft:wheat", age=0)
    s.put(3, 1, 3, ours("growth_crystal"))
    return s


def greenhouse():
    """A 3 x 3 room (farmland at y = 0 with wheat on it, two blocks of air height) inside a ring of stone bricks, a
    glass roof at y = 3 and the Greenhouse Controller in the south wall facing north (into the room), with a motor
    behind it."""
    s = Structure("quartz_devices_greenhouse", 7, 4, 7)
    for x in range(2, 5):
        for z in range(2, 5):
            s.put(x, 0, z, "minecraft:farmland", moisture=7)
            s.put(x, 1, z, "minecraft:wheat", age=0)
    for x in range(1, 6):
        for z in range(1, 6):
            if x in (1, 5) or z in (1, 5):
                for y in (1, 2):
                    s.put(x, y, z, "minecraft:stone_bricks")
            s.put(x, 3, z, "minecraft:glass")
    s.put(3, 1, 5, ours("greenhouse_controller"), facing="north")
    s.put(3, 1, 6, "create:creative_motor", facing="north")
    return s


def sound_dampener():
    """A Note Block and a Sound Dampener two blocks apart."""
    s = Structure("quartz_devices_sound_dampener", 5, 3, 5)
    s.put(1, 1, 2, "minecraft:note_block", instrument="harp", note=0, powered=False)
    s.put(3, 1, 2, ours("sound_dampener"))
    return s


def onyx_ward():
    """An Onyx Ward in the middle of a small plate."""
    s = Structure("quartz_devices_onyx_ward", 7, 3, 7)
    s.put(3, 1, 3, ours("onyx_ward"))
    return s


def null_field():
    """A Null Field Generator (shaft along Y) on a motor set into the plate, a stone brick wall east of it and a
    block of TNT in front of the wall."""
    s = Structure("quartz_devices_null_field", 9, 4, 9)
    motor(s, 2, 0, 3, "up")
    s.put(2, 1, 3, ours("null_field_generator"), axis="y")
    for z in range(1, 6):
        for y in (1, 2):
            s.put(7, y, z, "minecraft:stone_bricks")
    s.put(6, 1, 3, "minecraft:tnt", unstable=False)
    return s


def prism_lamp():
    """Three Prism Lamps in a row (z = 1), each with a place for a Redstone Block behind it (z = 2) that the scene
    places and removes."""
    s = Structure("quartz_devices_prism_lamp", 7, 3, 7)
    for x in (1, 3, 5):
        s.put(x, 1, 1, ours("prism_lamp"), lit=False, color=0)
    return s


def crystal_chimes():
    """An Encased Fan blowing east on a motor, Crystal Chimes hanging from a stone block in its current, and a
    Comparator on the chimes' south side into a lamp."""
    s = Structure("quartz_devices_crystal_chimes", 8, 3, 8)
    motor(s, 0, 1, 2, "east")
    s.put(1, 1, 2, "create:encased_fan", facing="east")
    s.put(4, 2, 2, "minecraft:stone")
    s.put(4, 1, 2, ours("crystal_chimes"), ringing=False)
    s.put(4, 1, 3, "minecraft:comparator", facing="south", mode="compare", powered=False)
    s.put(4, 1, 4, "minecraft:redstone_lamp", lit=False)
    return s


def dispatch_core():
    """A Dispatch Core on the west (facing east, as a desk) and two Production Ports on the east: one against a
    Millstone, one against a Furnace, each with a Package Frogport on top."""
    s = Structure("quartz_devices_dispatch_core", 7, 4, 7)
    s.put(1, 1, 2, ours("dispatch_core"), facing="east")
    motor(s, 4, 0, 1, "up")
    s.put(4, 1, 1, "create:millstone")
    s.put(5, 1, 1, ours("production_port"), facing="east", linked=True, powered=False)
    s.put(5, 2, 1, "create:package_frogport")
    s.put(4, 1, 3, "minecraft:furnace", facing="east", lit=False)
    s.put(5, 1, 3, ours("production_port"), facing="east", linked=True, powered=False)
    s.put(5, 2, 3, "create:package_frogport")
    return s


def ender_receptacle():
    """A Jaw Crusher on a motor set into the plate (west), an Ender Receptacle four blocks east of it and an
    extracting Andesite Funnel on the receptacle's east side with a barrel in front (the scene shows the funnel and
    barrel late)."""
    s = Structure("quartz_devices_ender_receptacle", 9, 4, 9)
    motor(s, 1, 0, 4, "up")
    s.put(1, 1, 4, ours("jaw_crusher"))
    s.put(6, 1, 4, ours("ender_receptacle"))
    s.put(7, 1, 4, "create:andesite_funnel", facing="east", extracting=True)
    s.put(8, 1, 4, "minecraft:barrel", facing="up", open=False)
    return s


def ender_relay():
    """Two Ender Relays on row z = 5, each with a chest on its working side (west and east ends), its own shaft and a
    creative motor (x = 3 turning west, x = 7 turning east). The scene lays a Redstone Block on the west relay
    (1,2,5) and turns both chests into tanks later."""
    s = Structure("quartz_devices_ender_relay", 11, 4, 11)
    s.put(0, 1, 5, "minecraft:chest", facing="east", type="single", waterlogged=False)
    s.put(1, 1, 5, ours("ender_relay"), facing="west")
    shaft(s, 2, 1, 5)
    motor(s, 3, 1, 5, "west")
    motor(s, 7, 1, 5, "east")
    shaft(s, 8, 1, 5)
    s.put(9, 1, 5, ours("ender_relay"), facing="east")
    s.put(10, 1, 5, "minecraft:chest", facing="west", type="single", waterlogged=False)
    return s


def ender_upgrades():
    """An Andesite Item Vacuum on a motor set into the plate (north west) and a wireless row on z = 6: motor,
    Kinetic Transmitter, shafts, Kinetic Receiver (x = 6) and a shaft."""
    s = Structure("quartz_devices_ender_upgrades", 9, 4, 9)
    motor(s, 2, 0, 2, "up")
    s.put(2, 1, 2, ours("andesite_item_vacuum"))
    motor(s, 0, 1, 6, "east")
    s.put(1, 1, 6, ours("kinetic_transmitter"), axis="x", linked=False)
    shaft(s, 2, 1, 6)
    shaft(s, 3, 1, 6)
    shaft(s, 4, 1, 6)
    shaft(s, 5, 1, 6)
    s.put(6, 1, 6, ours("kinetic_receiver"), axis="x", linked=False)
    shaft(s, 7, 1, 6)
    shaft(s, 8, 1, 6)
    return s


STRUCTURES = [oscillator, sequencer, piezo, tesla, storm_engine, growth_crystal, greenhouse, sound_dampener,
              onyx_ward, null_field, prism_lamp, crystal_chimes, dispatch_core, ender_receptacle, ender_relay,
              ender_upgrades]

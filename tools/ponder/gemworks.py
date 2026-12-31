"""Ponder structures of the Gemworks system (read by tools/gen_ponder_structures.py).

Scenes: gemworks/ponder/scenes/GemworksScenes (ids `gemworks/<name>`), files `ponder/gemworks/<name>.nbt`.
Gemworks machines (GemMachineBlock) are turned from the TOP and heated from BELOW: a burner under the machine (y = 1), the
machine at y = 2 and a Creative Motor on top of it facing down (y = 3). The Lapidary Bench needs no heat: machine y = 1, motor
y = 2. They have no `facing`. A machine that takes a fluid has a pipe east of it and a tank behind that (on a casing).

hpht_line: Blaze Burner (kindled, 2, 1, 3), HPHT Press (2, 2, 3), motor (2, 3, 3); Block of Graphite (5, 1, 3).
cvd_reactor: Blaze Burner (seething, 2, 1, 3), CVD Reactor (2, 2, 3), motor (2, 3, 3); pipe (3, 2, 3), tank (4, 2, 3) on a casing; pipe
  (5, 2, 3), Basin (6, 2, 3) on a casing, Mechanical Mixer (6, 4, 3) driven by a motor (6, 5, 3).
verneuil_furnace: Extreme Blaze Burner (2, 1, 3), Verneuil Furnace (2, 2, 3), motor (2, 3, 3).
lapidary_bench: Lapidary Bench (2, 1, 3) with a motor (2, 2, 3); Ruby Gem Lamp (6, 1, 3), Sapphire Gem Glass (8, 1, 3).
tier_twins: Lapidary Bench (2), Compressed (6) and Supercompressed (10) Lapidary Bench, Compressed HPHT Press (14) over a Blaze
  Burner, Compressed CVD Reactor (18) over a seething burner, Compressed Verneuil Furnace (22) over an Extreme Blaze Burner.
"""

from gen_ponder_structures import Structure, burner, motor, ours, pipe, tank


def hot(s, x, z, block, heat="kindled", ultra=False):
    """A machine at y = 2 over a burner, with a motor on top facing down."""
    if ultra:
        burner(s, x, 1, z, ultra=True)
    else:
        s.put(x, 1, z, "create:blaze_burner", facing="south", blaze=heat)
    s.put(x, 2, z, ours(block))
    motor(s, x, 3, z, "down")


def cold(s, x, z, block):
    """A machine at y = 1 with a motor on top facing down."""
    s.put(x, 1, z, ours(block))
    motor(s, x, 2, z, "down")


def hpht_line():
    s = Structure("gemworks/hpht_line", 9, 5, 7)
    hot(s, 2, 3, "hpht_press")
    s.put(5, 1, 3, ours("graphite_block"))
    return s


def cvd_reactor():
    s = Structure("gemworks/cvd_reactor", 11, 7, 7)
    hot(s, 2, 3, "cvd_reactor", heat="seething")
    pipe(s, 3, 2, 3, "west", "east")
    s.put(4, 1, 3, "create:andesite_casing")
    tank(s, 4, 2, 3)
    pipe(s, 5, 2, 3, "west", "east")
    s.put(6, 1, 3, "create:andesite_casing")
    s.put(6, 2, 3, "create:basin")
    s.put(6, 4, 3, "create:mechanical_mixer")
    motor(s, 6, 5, 3, "down")
    return s


def verneuil_furnace():
    s = Structure("gemworks/verneuil_furnace", 9, 5, 7)
    hot(s, 2, 3, "verneuil_furnace", ultra=True)
    return s


def lapidary_bench():
    s = Structure("gemworks/lapidary_bench", 11, 4, 7)
    cold(s, 2, 3, "lapidary_bench")
    s.put(6, 1, 3, ours("ruby_lamp"))
    s.put(8, 1, 3, ours("sapphire_glass"))
    return s


def tier_twins():
    s = Structure("gemworks/tier_twins", 25, 5, 7)
    cold(s, 2, 3, "lapidary_bench")
    cold(s, 6, 3, "compressed_lapidary_bench")
    cold(s, 10, 3, "supercompressed_lapidary_bench")
    hot(s, 14, 3, "compressed_hpht_press")
    hot(s, 18, 3, "compressed_cvd_reactor", heat="seething")
    hot(s, 22, 3, "compressed_verneuil_furnace", ultra=True)
    return s


STRUCTURES = [hpht_line, cvd_reactor, verneuil_furnace, lapidary_bench, tier_twins]

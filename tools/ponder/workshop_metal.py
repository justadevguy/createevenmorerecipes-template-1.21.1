"""Ponder structures of the Workshop update, group C: metalwork (read by tools/gen_ponder_structures.py).

Trip Anvil, Trip Hammer (and its Compressed / Parallel / Routed / Compressed Parallel tiers), Grinding Wheel.
Scenes: workshop/ponder/scenes/MetalworkScenes.

Every hammer here faces north or south, so its shaft runs along Z and a Parallel row runs along X (across the
screen). The motor sits behind the hammer on a two-block casing pillar, as the Steel Crucible structure does it.
"""

from gen_ponder_structures import Int, Structure, ours, pipe, tank, motor


def _pillar(s, x, z):
    """Two casing blocks the motor stands on."""
    s.put(x, 1, z, "create:andesite_casing")
    s.put(x, 2, z, "create:andesite_casing")


def _belt(s, y, z, x0, x1):
    """A flat belt along +X from x0 (start) to x1 (end), with the controller block entity data Create saves."""
    length = x1 - x0 + 1
    for i, x in enumerate(range(x0, x1 + 1)):
        part = "start" if x == x0 else ("end" if x == x1 else "middle")
        nbt = {"id": "create:belt", "Length": Int(length), "Index": Int(i)}
        if i == 0:
            nbt["IsController"] = True
        else:
            nbt["Controller"] = {"X": Int(x0), "Y": Int(y), "Z": Int(z)}
        s.put(x, y, z, "create:belt", nbt=nbt, facing="east", part=part, slope="horizontal", casing=False)


def trip_anvil():
    """A standalone Trip Anvil, and a five-segment belt (start, three middles, end) driven by a motor at its start."""
    s = Structure("trip_anvil", 5, 3, 5)
    s.put(2, 1, 1, ours("trip_anvil"))
    _belt(s, 1, 3, 0, 4)
    motor(s, 0, 1, 4, "north")
    return s


def trip_hammer():
    """A Trip Hammer over a Trip Anvil; motor behind it; a tank and pipe on its east side for Plant Oil."""
    s = Structure("trip_hammer", 5, 4, 5)
    s.put(2, 1, 2, ours("trip_anvil"))
    _pillar(s, 2, 3)
    motor(s, 2, 3, 3, "north")
    s.put(2, 3, 2, ours("trip_hammer"), facing="north")
    _pillar(s, 4, 2)
    tank(s, 4, 3, 2)
    pipe(s, 3, 3, 2, "east", "west")
    return s


def trip_hammer_tiers():
    """Left: a Compressed Trip Hammer. Right: a Parallel Trip Hammer row (master and two parts, three anvils)."""
    s = Structure("trip_hammer_tiers", 7, 4, 7)
    # Compressed, one lane at x = 1.
    s.put(1, 1, 3, ours("trip_anvil"))
    _pillar(s, 1, 4)
    motor(s, 1, 3, 4, "north")
    s.put(1, 3, 3, ours("compressed_trip_hammer"), facing="north")
    # Parallel row at x = 3..5, master at x = 4; the scene swaps the master for the Routed and Compressed ones.
    for x in (3, 4, 5):
        s.put(x, 1, 3, ours("trip_anvil"))
    _pillar(s, 4, 4)
    motor(s, 4, 3, 4, "north")
    s.put(4, 3, 3, ours("parallel_trip_hammer"), facing="north")
    s.put(3, 3, 3, ours("parallel_machine_part"), axis="x", positive=False)
    s.put(5, 3, 3, ours("parallel_machine_part"), axis="x", positive=True)
    return s


def grinding_wheel():
    """A Trip Hammer over a Trip Anvil, motor behind it."""
    s = Structure("grinding_wheel", 5, 4, 5)
    s.put(2, 1, 2, ours("trip_anvil"))
    _pillar(s, 2, 3)
    motor(s, 2, 3, 3, "north")
    s.put(2, 3, 2, ours("trip_hammer"), facing="north")
    return s


STRUCTURES = [trip_anvil, trip_hammer, trip_hammer_tiers, grinding_wheel]

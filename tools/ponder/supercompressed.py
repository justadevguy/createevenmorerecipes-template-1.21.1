"""Ponder structure of the Supercompressed tier (read by tools/gen_ponder_structures.py).

One scene, `supercompressed_tier` (workshop/ponder/scenes/TierScenes): a Compressed Millstone on the left and a
Supercompressed one on the right, each on a motor set into the base plate.
"""

from gen_ponder_structures import Structure, ours, motor


def supercompressed_tier():
    """Two Millstones side by side on a 7x7 plate: Compressed (west) and Supercompressed (east)."""
    s = Structure("supercompressed_tier", 7, 4, 7)
    motor(s, 1, 0, 3, "up")
    s.put(1, 1, 3, ours("compressed_millstone"))
    motor(s, 5, 0, 3, "up")
    s.put(5, 1, 3, ours("supercompressed_millstone"))
    return s


STRUCTURES = [supercompressed_tier]

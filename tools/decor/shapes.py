"""Stock shapes of gen_decor.py: how each turns, and its boxes (from, to, texture number) in pixels, front to the north, back to the south.
turns: "none", "facing" (front to the player, back to the wall) or "axis" (laid like a log). Add one here when two blocks need it; a single
odd one goes into its own line as {"boxes": [...], "turns": ...} with the shape "boxes"."""


def _ring(lo, hi, wall, y0, y1, tex):
    """A square tube: outer edges lo..hi, `wall` thick."""
    return [((lo, y0, lo), (hi, y1, lo + wall), tex), ((lo, y0, hi - wall), (hi, y1, hi), tex),
            ((lo, y0, lo + wall), (lo + wall, y1, hi - wall), tex), ((hi - wall, y0, lo + wall), (hi, y1, hi - wall), tex)]


def _four(size, near, far, y0, y1, tex):
    """Four upright blocks of one size, 2 by 2."""
    return [((x, y0, z), (x + size, y1, z + size), tex) for x in (near, far) for z in (near, far)]


SHAPES = {
    # walkways
    "catwalk": ("none", [((0, 14, 0), (16, 16, 16), 0), ((0, 12, 0), (16, 14, 2), 1), ((0, 12, 14), (16, 14, 16), 1)]),
    "railing": ("facing", [((0, 0, 14), (2, 16, 16), 0), ((14, 0, 14), (16, 16, 16), 0), ((2, 14, 14), (14, 16, 16), 0), ((2, 7, 14.5), (14, 8.5, 15.5), 1)]),
    # pipes and chimneys
    "pipe": ("axis", [((4, 0, 4), (12, 16, 12), 0)]),
    "flanged_pipe": ("axis", [((4, 2, 4), (12, 14, 12), 0), ((2, 0, 2), (14, 2, 14), 1), ((2, 14, 2), (14, 16, 14), 1)]),
    "chimney": ("none", _ring(2, 14, 3, 0, 16, 0)),
    "chimney_cap": ("none", _ring(2, 14, 3, 0, 10, 0) + _ring(1, 15, 4, 10, 14, 1)),
    "drainpipe": ("facing", [((5, 0, 10), (11, 16, 16), 0), ((4, 7, 9), (12, 9, 16), 1)]),
    "gutter": ("facing", [((0, 8, 8), (16, 10, 16), 0), ((0, 10, 8), (16, 16, 10), 0), ((0, 10, 14), (16, 16, 16), 0)]),
    # lights
    "lamp": ("none", [((5, 1, 5), (11, 9, 11), 0), ((4, 9, 4), (12, 11, 12), 1), ((4, 0, 4), (12, 1, 12), 1), ((7, 11, 7), (9, 16, 9), 1)]),
    "wall_lamp": ("facing", [((5, 3, 5), (11, 9, 11), 0), ((4, 9, 4), (12, 11, 12), 1), ((7, 9, 12), (9, 11, 14), 1), ((6, 4, 14), (10, 13, 16), 1)]),
    # openings
    "porthole": ("facing", [((0, 0, 0), (16, 4, 16), 0), ((0, 12, 0), (16, 16, 16), 0), ((0, 4, 0), (4, 12, 16), 0), ((12, 4, 0), (16, 12, 16), 0),
                            ((4, 4, 7), (12, 12, 9), 1)]),
    # stacks
    "barrels": ("none", _four(6, 1, 9, 0, 14, 0) + _four(5, 1.5, 9.5, 14, 15, 1)),
    "cylinders": ("none", _four(5, 2, 9, 0, 12, 0) + _four(2, 3.5, 10.5, 12, 15, 1)),
    # things to put about
    "plinth": ("none", [((1, 0, 1), (15, 3, 15), 1), ((3, 3, 3), (13, 13, 13), 0), ((1, 13, 1), (15, 16, 15), 1)]),
    "statue": ("facing", [((2, 0, 2), (14, 3, 14), 1), ((5, 3, 6), (11, 8, 10), 0), ((4, 8, 5.5), (12, 13, 10.5), 0), ((6, 13, 6), (10, 16, 10), 0)]),
    "table": ("none", [((0, 13, 0), (16, 16, 16), 0), ((6, 2, 6), (10, 13, 10), 1), ((3, 0, 3), (13, 2, 13), 1)]),
}

#!/usr/bin/env python3
"""Generates the Condenser Segment's block textures from the Distillation Segment's.

Usage (from the repo root, needs Pillow):

    python3 tools/gen_distillation_condenser_textures.py

  condenser_side / condenser_cap / condenser_top  from block/distillation/segment_{side,cap,top}.png: the steel
                                                  shading mapped onto a cold blue-steel ramp, with cyan Coolant coil
                                                  bands wrapped around the side (two bands, a bright and a dark row
                                                  each) and a fixed pattern of frost specks near the cap edges.

The sources are committed PNGs of this mod and every choice is fixed (no randomness), so a run is repeatable; the
outputs are committed too.
"""

from pathlib import Path

from PIL import Image

ROOT = Path(__file__).resolve().parent.parent
DIR = ROOT / "src/main/resources/assets/createevenmorerecipes/textures/block/distillation"

# Cold steel (position 0..1 of the source's own luminance range, (r, g, b)).
COLD = [(0.0, (22, 30, 40)), (0.3, (50, 74, 92)), (0.65, (104, 148, 174)), (1.0, (196, 232, 246))]
COIL_BRIGHT = (70, 214, 238)   # Coolant's cyan
COIL_DARK = (30, 120, 150)
FROST = (232, 246, 252)

# Coil bands on the side texture: row -> colour (rows 5/6 and 10/11 of the 16x16 side).
COIL_ROWS = {5: COIL_BRIGHT, 6: COIL_DARK, 10: COIL_BRIGHT, 11: COIL_DARK}
# Frost specks as (x, y) per texture.
FROST_SPECKS = {
    "side": [(3, 0), (5, 2), (11, 1), (12, 14), (4, 13), (10, 3)],
    "cap": [(2, 0), (9, 0), (14, 4), (5, 3), (12, 7), (3, 8), (8, 12)],
    "top": [(1, 0), (6, 0), (13, 2), (2, 7), (14, 10), (7, 15)],
}


def luminance(rgb):
    r, g, b = rgb[:3]
    return (0.299 * r + 0.587 * g + 0.114 * b) / 255.0


def ramp_colour(t):
    t = max(0.0, min(1.0, t))
    for (p0, c0), (p1, c1) in zip(COLD, COLD[1:]):
        if t <= p1:
            f = (t - p0) / (p1 - p0) if p1 > p0 else 0.0
            return tuple(round(a + (b - a) * f) for a, b in zip(c0, c1))
    return COLD[-1][1]


def mix(a, b, f):
    return tuple(round(x + (y - x) * f) for x, y in zip(a, b))


def make(name):
    src_img = Image.open(DIR / f"segment_{name}.png").convert("RGBA")
    lums = [luminance(p) for p in src_img.getdata() if p[3] > 0]
    lo, hi = min(lums), max(lums)
    span = (hi - lo) or 1.0
    out = Image.new("RGBA", src_img.size)
    src, px = src_img.load(), out.load()
    for y in range(src_img.height):
        for x in range(src_img.width):
            p = src[x, y]
            if p[3] == 0:
                px[x, y] = (0, 0, 0, 0)
                continue
            c = ramp_colour((luminance(p) - lo) / span)
            if name == "side" and y in COIL_ROWS and 3 <= x <= 12:
                c = mix(c, COIL_ROWS[y], 0.85)
            px[x, y] = c + (p[3],)
    for x, y in FROST_SPECKS[name]:
        r, g, b, a = px[x, y]
        if a > 0:
            px[x, y] = mix((r, g, b), FROST, 0.7) + (a,)
    out.save(DIR / f"condenser_{name}.png")


if __name__ == "__main__":
    for n in ("side", "cap", "top"):
        make(n)

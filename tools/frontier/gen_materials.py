#!/usr/bin/env python3
"""Generates the Frontier update's FR1 material textures (needs Pillow; Create's jar and the client jar in the Gradle cache).

Usage (from the repo root):

    python3 tools/frontier/gen_materials.py

Writes:
  item/andesite_mechanism            Create's precision mechanism in andesite alloy grey, with a small iron gear in the centre
  item/incomplete_andesite_mechanism Create's incomplete precision mechanism in the same grey (the empty housing)
  item/galvanized_iron_sheet         Create's iron sheet in the Galvanized ramp with a crystalline spangle
  block/galvanized_sheet_block       this mod's iron sheet block in the Galvanized ramp with a crystalline spangle

Galvanized Iron is spangled pale steel-blue, ramp #4F5862 > #7D8792 > #A9B3BC > #D3DAE0. The spangle is a set of
Voronoi cells (fixed seed points, no random) whose brightness is nudged, like the crystal grains of a zinc coat. A
rerun leaves git status clean.
"""

import sys
from pathlib import Path

sys.path.insert(0, str(Path(__file__).resolve().parent.parent / "workshop"))
from workshop_common import TEXTURES, create_texture, luminance, ramp_colour, recolour, save_texture  # noqa: E402

from PIL import Image  # noqa: E402


def hexc(s):
    s = s.lstrip("#")
    return tuple(int(s[i:i + 2], 16) for i in (0, 2, 4))


def evenly(*colours):
    n = len(colours) - 1
    return [(i / n, hexc(c)) for i, c in enumerate(colours)]


GALVANIZED = evenly("#4F5862", "#7D8792", "#A9B3BC", "#D3DAE0")
# Create's andesite alloy item colours (dark to light)
ANDESITE = [(0.0, (43, 54, 53)), (0.3, (74, 84, 81)), (0.6, (130, 151, 137)), (0.85, (201, 202, 186)), (1.0, (230, 230, 219))]
IRON = evenly("#3A3C40", "#6F7378", "#A4A8AD", "#D8DCE0")

# Fixed grain seed points (x, y) on the 16 px tile, and each grain's brightness shift on the ramp.
SEEDS = [(2, 2), (7, 1), (13, 3), (4, 7), (10, 6), (15, 9), (1, 11), (7, 12), (12, 14), (3, 15), (9, 9), (14, 0)]
SHIFTS = [0.00, 0.10, -0.06, 0.07, -0.09, 0.04, -0.04, 0.11, -0.07, 0.03, 0.08, -0.03]


def grain_shift(x, y, wrap=False):
    """The brightness shift of the grain (nearest seed point) covering pixel (x, y); `wrap` tiles the cells."""
    best, best_d = 0, 1e9
    for i, (sx, sy) in enumerate(SEEDS):
        for ox in ((-16, 0, 16) if wrap else (0,)):
            for oy in ((-16, 0, 16) if wrap else (0,)):
                d = (x - sx - ox) ** 2 + (y - sy - oy) ** 2
                if d < best_d:
                    best, best_d = i, d
    return SHIFTS[best]


def galvanize(img, wrap=False):
    """Recolours to the Galvanized ramp (keeping the source's shading) and adds the grain spangle on mid and light tones."""
    img = img.convert("RGBA")
    src = img.load()
    lums = [luminance(src[x, y]) for y in range(img.height) for x in range(img.width) if src[x, y][3] > 0]
    lo, hi = min(lums), max(lums)
    span = (hi - lo) or 1.0
    out = Image.new("RGBA", img.size, (0, 0, 0, 0))
    px = out.load()
    for y in range(img.height):
        for x in range(img.width):
            p = src[x, y]
            if p[3] == 0:
                continue
            t = (luminance(p) - lo) / span
            if t > 0.3:                       # leave the dark outline and shadow lines alone
                t += grain_shift(x, y, wrap)
            px[x, y] = ramp_colour(GALVANIZED, t) + (p[3],)
    return out


def gear(px, cx, cy):
    """A tiny iron gear: a 3x3 plus-shaped body with a dark hub and four light teeth at the diagonals."""
    for dx, dy in ((-1, 0), (1, 0), (0, -1), (0, 1)):
        px[cx + dx, cy + dy] = ramp_colour(IRON, 0.62) + (255,)
    for dx, dy in ((-1, -1), (1, -1), (-1, 1), (1, 1)):
        px[cx + dx, cy + dy] = ramp_colour(IRON, 0.9 if dx + dy < 1 else 0.35) + (255,)
    px[cx, cy] = ramp_colour(IRON, 0.0) + (255,)


def andesite_mechanism():
    img = recolour(create_texture("item/precision_mechanism"), ANDESITE)
    px = img.load()
    gear(px, 6, 7)
    return img


def incomplete_andesite_mechanism():
    return recolour(create_texture("item/incomplete_precision_mechanism"), ANDESITE)


def main():
    save_texture("item/andesite_mechanism", andesite_mechanism())
    save_texture("item/incomplete_andesite_mechanism", incomplete_andesite_mechanism())
    save_texture("item/galvanized_iron_sheet", galvanize(create_texture("item/iron_sheet")))
    iron_block = Image.open(TEXTURES / "block/iron_sheet_block.png")
    save_texture("block/galvanized_sheet_block", galvanize(iron_block, wrap=True))
    print("wrote 4 textures")


if __name__ == "__main__":
    main()

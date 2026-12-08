#!/usr/bin/env python3
"""Generates the Quartz Q11 (Ember) item assets: Ember Lining and Ember Core.

Usage (from the repo root; needs Pillow): python3 tools/quartz/gen_ember_items.py

Writes (a rerun leaves git status clean; nothing here is random):
- textures/item/quartz/ember_lining.png (+ models/item/ember_lining.json): a curved firebrick plate (this mod's
  Firebrick colours) with a seam of glowing Ember Quartz.
- textures/item/quartz/ember_core.png (+ models/item/ember_core.json): an Ember Quartz crystal held in a Blazesteel
  (dark red-brown, blaze orange) cage.
"""

import sys
from pathlib import Path

sys.path.insert(0, str(Path(__file__).resolve().parent))
import gen_quartz_assets as g  # noqa: E402  (its main() only runs when it is executed itself)
from PIL import Image  # noqa: E402

EMBER = g.hexc("#E2622B")
RAMP = g.make_ramp(EMBER)


def ember(t):
    return g.ramp_colour(RAMP, t) + (255,)


def lining_texture():
    img = Image.new("RGBA", (16, 16), (0, 0, 0, 0))
    px = img.load()
    brick = [(140, 106, 69, 255), (163, 128, 83, 255), (203, 172, 120, 255), (229, 209, 163, 255)]
    mortar, outline = (84, 62, 44, 255), (46, 30, 22, 255)
    # A curved plate: a wide arch, three brick courses with staggered joints.
    for y in range(2, 14):
        # Half-width of the arch at each row (rounded top, flat bottom).
        half = (4, 5, 6, 6, 7, 7, 7, 7, 7, 7, 7, 7)[y - 2]
        for x in range(8 - half, 8 + half + 1):
            edge = x in (8 - half, 8 + half) or y in (2, 13)
            if edge:
                px[x, y] = outline
                continue
            course = (y - 3) // 3
            joint = (y - 3) % 3 == 2
            offset = 4 if course % 2 else 0
            vjoint = (x + offset) % 5 == 0
            if joint or vjoint:
                px[x, y] = mortar
            else:
                shade = 3 if y == 3 else (2 if (y - 3) % 3 == 0 else 1)
                if (x + course) % 4 == 0:
                    shade = max(0, shade - 1)
                px[x, y] = brick[shade]
    # An Ember Quartz seam glowing through the lower left.
    for x, y, t in ((4, 11, 0.5), (5, 11, 0.72), (6, 12, 0.72), (7, 12, 0.9), (8, 12, 0.72), (9, 12, 0.5), (10, 11, 0.35)):
        px[x, y] = ember(t)
    px[7, 11] = ember(1.0)
    return img


def core_texture():
    img = Image.new("RGBA", (16, 16), (0, 0, 0, 0))
    px = img.load()
    cage_dark, cage, cage_light, cage_hi = (36, 22, 26, 255), (80, 42, 36, 255), (132, 56, 33, 255), (244, 143, 50, 255)
    # Diamond crystal body.
    rows = {2: (7, 8), 3: (6, 9), 4: (5, 10), 5: (4, 11), 6: (4, 11), 7: (3, 12), 8: (3, 12), 9: (4, 11),
            10: (4, 11), 11: (5, 10), 12: (6, 9), 13: (7, 8)}
    for y, (x0, x1) in rows.items():
        for x in range(x0, x1 + 1):
            if x in (x0, x1) and y not in (2, 13):
                px[x, y] = ember(0.35 if x == x1 else 0.72)
            else:
                t = 0.72 - 0.25 * (x - 3) / 9 + 0.18 * (1 - abs(y - 7.5) / 6)
                px[x, y] = ember(t)
    # Highlight and a hot centre.
    for x, y in ((6, 4), (5, 5), (5, 6)):
        px[x, y] = ember(1.0)
    for x, y in ((7, 7), (8, 7), (7, 8), (8, 8)):
        px[x, y] = ember(0.95)
    # Blazesteel cage: outline of the diamond and four corner braces.
    for y, (x0, x1) in rows.items():
        for x in (x0 - 1, x1 + 1):
            if 0 <= x < 16 and px[x, y][3] == 0:
                px[x, y] = cage_dark
    for x in (7, 8):
        px[x, 1] = cage_dark
        px[x, 14] = cage_dark
    for x, y in ((6, 2), (9, 2), (6, 13), (9, 13), (3, 6), (12, 6), (3, 9), (12, 9)):
        px[x, y] = cage_light
    for x, y in ((2, 7), (2, 8), (13, 7), (13, 8)):
        px[x, y] = cage
    for x, y in ((7, 0), (8, 0), (7, 15), (8, 15)):
        px[x, y] = cage_hi if y == 0 else cage_light
    for x, y in ((6, 1), (9, 1), (6, 14), (9, 14)):
        px[x, y] = cage
    return img


def main():
    g.item_texture("ember_lining", lining_texture())
    g.item_texture("ember_core", core_texture())


if __name__ == "__main__":
    main()

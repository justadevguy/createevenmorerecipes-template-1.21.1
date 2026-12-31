#!/usr/bin/env python3
"""Writes every food icon of food_art_table.py and every food block face of foodblocks.py (the food art kit, foodart.py).

    python3 tools/culinary/gen_food_art.py

These textures have this one writer: workshop_common.save_texture skips them when another generator offers its older art.
"""

import sys
from pathlib import Path

HERE = Path(__file__).resolve().parent
sys.path[:0] = [str(HERE.parent), str(HERE)]
import genlib as g  # noqa: E402
import foodart  # noqa: E402
import foodblocks  # noqa: E402
from food_art_table import ART, texture_path  # noqa: E402


def main():
    for name, line in ART.items():
        g.save_png(g.ASSETS / ("textures/%s.png" % texture_path(name)), foodart.render(*line))
    blocks = foodblocks.textures()
    for path, image in blocks.items():
        g.save_png(g.ASSETS / ("textures/%s.png" % path), image)
    print("%d food icons, %d food block textures" % (len(ART), len(blocks)))


if __name__ == "__main__":
    main()

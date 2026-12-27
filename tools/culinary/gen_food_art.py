#!/usr/bin/env python3
"""Writes textures/item/culinary/<id>.png for every line of food_art_table.py (the food art kit, foodart.py).

    python3 tools/culinary/gen_food_art.py

These ids have this one writer: workshop_common.save_texture skips them when another generator offers its older art.
"""

import sys
from pathlib import Path

HERE = Path(__file__).resolve().parent
sys.path[:0] = [str(HERE.parent), str(HERE)]
import genlib as g  # noqa: E402
import foodart  # noqa: E402
from food_art_table import ART  # noqa: E402


def main():
    for name, line in ART.items():
        g.save_png(g.ASSETS / ("textures/item/culinary/%s.png" % name), foodart.render(*line))
    print("%d food icons" % len(ART))


if __name__ == "__main__":
    main()

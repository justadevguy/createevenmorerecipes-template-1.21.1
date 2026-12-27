#!/usr/bin/env python3
"""Every culinary item icon is either drawn by the food art table or still waiting for its restyle, and no two look alike.

tools/culinary/food_art_table.py lists the redrawn ids (tools/culinary/gen_food_art.py writes them),
tools/culinary/food_art_pending.txt the ones not redrawn yet. An icon in neither is unlisted: give new food a table line.

Usage (repo root):  python3 tools/check_food_art.py [--only s] [--changed] [--no-warn]

Errors: food-art
"""

import sys
from pathlib import Path

from _check_common import cli

NAME = "check_food_art"
PREFIXES = ("food-art",)
TOOLS = Path(__file__).resolve().parent
ICONS = TOOLS.parent / "src/main/resources/assets/createevenmorerecipes/textures/item/culinary"


def pattern(image):
    """The icon with its colours numbered in order of appearance: equal for two icons that are only recolours."""
    seen, data = {}, image.tobytes()
    return tuple(0 if data[i + 3] == 0 else seen.setdefault(data[i:i + 4], len(seen) + 1) for i in range(0, len(data), 4))


def run(ctx):
    try:
        from PIL import Image
    except ImportError:
        print("check_food_art: Pillow is missing, skipped")
        return
    sys.path.insert(0, str(TOOLS / "culinary"))
    import foodart
    from food_art_table import ART

    pending = set((TOOLS / "culinary/food_art_pending.txt").read_text().split())
    icons = {p.stem: p for p in ICONS.glob("*.png")}
    for name in sorted(set(icons) - set(ART) - pending):
        ctx.error("food-art", "item/culinary/%s.png is unlisted: add a line to tools/culinary/food_art_table.py" % name)
    for name in sorted(pending & set(ART)):
        ctx.error("food-art", "%s is redrawn: remove it from tools/culinary/food_art_pending.txt" % name)
    for name in sorted(pending - set(icons)):
        ctx.error("food-art", "%s in food_art_pending.txt has no icon" % name)

    looks = {}
    for name, line in ART.items():
        if name not in icons:
            ctx.error("food-art", "%s has a table line but no icon (run tools/culinary/gen_food_art.py, or drop the line)" % name)
            continue
        drawn = foodart.render(*line)
        with Image.open(icons[name]) as on_disk:
            if on_disk.convert("RGBA").tobytes() != drawn.tobytes():
                ctx.error("food-art", "%s.png is not what its table line draws (run tools/culinary/gen_food_art.py)" % name)
        key = pattern(drawn)
        if key in looks:
            ctx.error("food-art", "%s and %s are the same picture in other colours: give one its own detail" % (looks[key], name))
        looks[key] = name


if __name__ == "__main__":
    sys.exit(cli(NAME, run))

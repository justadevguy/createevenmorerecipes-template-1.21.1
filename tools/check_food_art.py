#!/usr/bin/env python3
"""Every food texture is what the food art kit draws, every culinary icon has a table line, and no two icons look alike.

tools/culinary/food_art_table.py lists the icons and tools/culinary/foodblocks.py the block faces (tools/culinary/gen_food_art.py
writes both). An unlisted culinary icon is an error: give new food a table line.

Usage (repo root):  python3 tools/check_food_art.py [--only s] [--changed] [--no-warn]

Errors: food-art
"""

import sys
from pathlib import Path

from _check_common import cli

NAME = "check_food_art"
PREFIXES = ("food-art",)
TOOLS = Path(__file__).resolve().parent
TEXTURES = TOOLS.parent / "src/main/resources/assets/createevenmorerecipes/textures"
ICONS = TEXTURES / "item/culinary"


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
    import foodblocks
    from food_art_table import ART, texture_path

    for name in sorted({p.stem for p in ICONS.glob("*.png")} - set(ART)):
        ctx.error("food-art", "item/culinary/%s.png is unlisted: add a line to tools/culinary/food_art_table.py" % name)

    def stale(path, drawn):
        file = TEXTURES / (path + ".png")
        if not file.exists():
            ctx.error("food-art", "%s.png is missing (run tools/culinary/gen_food_art.py, or drop its line)" % path)
            return
        with Image.open(file) as on_disk:
            if on_disk.convert("RGBA").tobytes() != drawn.tobytes():
                ctx.error("food-art", "%s.png is not what the food art kit draws (run tools/culinary/gen_food_art.py)" % path)

    for path, drawn in foodblocks.textures().items():
        stale(path, drawn)

    looks = {}
    for name, line in ART.items():
        drawn = foodart.render(*line)
        stale(texture_path(name), drawn)
        key = pattern(drawn)
        if key in looks:
            ctx.error("food-art", "%s and %s are the same picture in other colours: give one its own detail" % (looks[key], name))
        looks[key] = name


if __name__ == "__main__":
    sys.exit(cli(NAME, run))

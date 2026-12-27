#!/usr/bin/env python3
"""Before / after contact sheets of the food icons in tools/culinary/food_art_table.py (needs Pillow).

    python3 tools/food_sheet.py [--ref origin/main] [--out build/food_sheets] [group ...]

One PNG per group of the table: every icon as it is at --ref (left) next to how it is in the working tree (right).
"""

import io
import subprocess
import sys
from pathlib import Path

from PIL import Image, ImageDraw

ROOT = Path(__file__).resolve().parent.parent
sys.path.insert(0, str(ROOT / "tools/culinary"))
from food_art_table import GROUPS  # noqa: E402

TEXTURES = "src/main/resources/assets/createevenmorerecipes/textures/item/culinary"
CELL, COLUMNS = (176, 100), 6


def before(ref, name):
    shown = subprocess.run(["git", "show", "%s:%s/%s.png" % (ref, TEXTURES, name)], cwd=ROOT, capture_output=True)
    return None if shown.returncode else Image.open(io.BytesIO(shown.stdout)).convert("RGBA")


def sheet(ids, ref):
    rows = (len(ids) + COLUMNS - 1) // COLUMNS
    image = Image.new("RGBA", (CELL[0] * COLUMNS, CELL[1] * rows), (139, 139, 139, 255))
    draw = ImageDraw.Draw(image)
    for n, name in enumerate(ids):
        x, y = n % COLUMNS * CELL[0], n // COLUMNS * CELL[1]
        for i, icon in enumerate((before(ref, name), Image.open(ROOT / TEXTURES / (name + ".png")).convert("RGBA"))):
            if icon is not None:
                image.alpha_composite(icon.resize((80, 80), Image.NEAREST), (x + 4 + i * 86, y + 2))
        draw.text((x + 4, y + 85), name, fill=(0, 0, 0, 255))
        draw.line((x, y, x, y + CELL[1]), fill=(90, 90, 90, 255))
    return image


def main(argv):
    ref, out = "origin/main", ROOT / "build/food_sheets"
    wanted = []
    args = iter(argv)
    for arg in args:
        if arg == "--ref":
            ref = next(args)
        elif arg == "--out":
            out = Path(next(args))
        elif arg.startswith("-"):
            print(__doc__)
            return 2
        else:
            wanted.append(arg)
    out.mkdir(parents=True, exist_ok=True)
    for group, lines in GROUPS:
        if not wanted or group in wanted:
            path = out / (group + ".png")
            sheet(list(lines), ref).save(path)
            print(path)
    return 0


if __name__ == "__main__":
    sys.exit(main(sys.argv[1:]))

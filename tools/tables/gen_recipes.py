#!/usr/bin/env python3
"""Writes the recipe JSON of every line of recipes_table.py (format there) and deletes those of removed lines.
--list prints what the table expands to, without writing."""

import sys
from pathlib import Path

HERE = Path(__file__).resolve().parent
sys.path[:0] = [str(HERE)]
from recipe_lines import expand, write  # noqa: E402
from recipes_table import RECIPES  # noqa: E402
from tables_common import Owned  # noqa: E402


def main():
    lines = expand(RECIPES)
    if "--list" in sys.argv:
        for line in lines:
            print(*line[:4], sep="  ")
        return
    owned = Owned(HERE / "generated_recipes.json", __file__, HERE / "recipe_lines.py")
    for line in lines:
        kind, name = line[:2]
        owned.new("%s_%s" % (kind.replace(":", "_"), name), line, None)
        write(owned, line)
    print("%d recipe lines, %d removed" % (len(lines), owned.finish()))


if __name__ == "__main__":
    main()

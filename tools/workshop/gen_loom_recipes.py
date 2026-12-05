#!/usr/bin/env python3
"""Generates the Mechanical Loom's 16-colour weaving recipes. NEVER hand-edit the generated files.

Usage (from the repo root): python3 tools/workshop/gen_loom_recipes.py

Owns recipe/weaving/carpet_<colour>.json (1 wool -> 2 carpets), banner_<colour>.json (5 wool + 1 stick -> banner) and
bed_<colour>.json (2 wool + 3 planks of any kind -> bed). Every other weaving recipe (canvas, netting, rope, ...) is
hand-written next to them. A run rewrites its files and deletes stale ones, so it must leave `git status` clean.
"""

import json
from pathlib import Path

ROOT = Path(__file__).resolve().parent.parent.parent
OUT = ROOT / "src/main/resources/data/createevenmorerecipes/recipe/weaving"
COLOURS = ["white", "orange", "magenta", "light_blue", "yellow", "lime", "pink", "gray",
           "light_gray", "cyan", "purple", "blue", "brown", "green", "red", "black"]
FAMILIES = ("carpet", "banner", "bed")


def item(i):
    return {"item": i}


def recipe(ingredients, result, count, time):
    return {
        "type": "createevenmorerecipes:weaving",
        "ingredients": ingredients,
        "results": [{"id": result, "count": count} if count > 1 else {"id": result}],
        "processing_time": time,
    }


def main():
    OUT.mkdir(parents=True, exist_ok=True)
    wanted = {}
    for c in COLOURS:
        wool = item("minecraft:%s_wool" % c)
        wanted["carpet_%s.json" % c] = recipe([wool], "minecraft:%s_carpet" % c, 2, 40)
        wanted["banner_%s.json" % c] = recipe([wool] * 5 + [{"tag": "c:rods/wooden"}], "minecraft:%s_banner" % c, 1, 120)
        wanted["bed_%s.json" % c] = recipe([wool] * 2 + [{"tag": "minecraft:planks"}] * 3, "minecraft:%s_bed" % c, 1, 140)
    for old in OUT.glob("*.json"):
        if old.name.split("_")[0] in FAMILIES and old.name not in wanted:
            old.unlink()
    for name, data in wanted.items():
        (OUT / name).write_text(json.dumps(data, indent=2) + "\n")
    print("Wrote %d weaving recipes." % len(wanted))


if __name__ == "__main__":
    main()

#!/usr/bin/env python3
"""Generates the Bulk Sanding copper recipes (standard library only).

Usage (from the repo root):

    python3 tools/gen_fan_recipes.py

Writes data/createevenmorerecipes/recipe/sanding/copper/*.json: every oxidisable copper block of vanilla and
Create goes back one oxidation stage (exposed -> plain, weathered -> exposed, oxidized -> weathered) and every
waxed block loses its wax (same stage). Idempotent: rewrites every file it owns and deletes stale ones.
"""

import json
from pathlib import Path

ROOT = Path(__file__).resolve().parent.parent
OUT = ROOT / "src/main/resources/data/createevenmorerecipes/recipe/sanding/copper"

STAGES = ["", "exposed_", "weathered_", "oxidized_"]  # prefix per oxidation stage, least to most oxidised


def family(namespace, name):
    """(namespace:id for each stage) of a block whose stage prefix goes in front of its name."""
    return [f"{namespace}:{stage}{name}" for stage in STAGES]


# Vanilla's full copper blocks name the stages differently: copper_block, exposed_copper, ...
FAMILIES = [
    [f"minecraft:{n}" for n in ("copper_block", "exposed_copper", "weathered_copper", "oxidized_copper")],
]
for name in ("cut_copper", "cut_copper_stairs", "cut_copper_slab", "chiseled_copper", "copper_grate",
             "copper_door", "copper_trapdoor", "copper_bulb"):
    FAMILIES.append(family("minecraft", name))
# Create's shingles and tiles use the same stage-first naming.
for name in ("copper_shingles", "copper_shingle_stairs", "copper_shingle_slab",
             "copper_tiles", "copper_tile_stairs", "copper_tile_slab"):
    FAMILIES.append(family("create", name))


def waxed(block_id):
    namespace, name = block_id.split(":")
    return f"{namespace}:waxed_{name}"


def recipe(source, result):
    return {
        "type": "createevenmorerecipes:sanding",
        "ingredients": [{"item": source}],
        "results": [{"id": result}],
    }


def main():
    recipes = {}
    for stages in FAMILIES:
        for i, block in enumerate(stages):
            if i > 0:
                recipes[block] = recipe(block, stages[i - 1])
            recipes[waxed(block)] = recipe(waxed(block), block)

    OUT.mkdir(parents=True, exist_ok=True)
    wanted = set()
    for source, data in recipes.items():
        filename = source.replace(":", "_") + ".json"
        wanted.add(filename)
        (OUT / filename).write_text(json.dumps(data, indent=2) + "\n")
    for old in OUT.glob("*.json"):
        if old.name not in wanted:
            old.unlink()
    print(f"{len(recipes)} recipes")


if __name__ == "__main__":
    main()

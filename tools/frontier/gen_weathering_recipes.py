#!/usr/bin/env python3
"""Writes the Bulk Weathering (FR8) recipes into recipe/weathering/.

Owns that directory: stale .json files are deleted first, so a rerun leaves git status unchanged.
Each recipe is one input -> one output (standard processing JSON, like recipe/drying/).
Run from anywhere: python3 tools/frontier/gen_weathering_recipes.py
"""
import json
import os
from pathlib import Path

ROOT = Path(__file__).resolve().parents[2]
OUT = ROOT / "src/main/resources/data/createevenmorerecipes/recipe/weathering"
TYPE = "createevenmorerecipes:weathering"

recipes = []  # (input id, output id)


def chain(stages):
    """stages: ids from least to most oxidised; each one turns into the next."""
    for a, b in zip(stages, stages[1:]):
        recipes.append((a, b))


def copper_chain(name):
    # vanilla family: A -> exposed_A -> weathered_A -> oxidized_A
    chain([f"minecraft:{name}", f"minecraft:exposed_{name}",
           f"minecraft:weathered_{name}", f"minecraft:oxidized_{name}"])


# Vanilla copper blocks (unwaxed). copper_block is named differently in its ages.
chain(["minecraft:copper_block", "minecraft:exposed_copper",
       "minecraft:weathered_copper", "minecraft:oxidized_copper"])
for family in ["cut_copper", "cut_copper_stairs", "cut_copper_slab", "chiseled_copper",
               "copper_grate", "copper_door", "copper_trapdoor", "copper_bulb"]:
    copper_chain(family)

# Create copper shingles and tiles (blocks, stairs, slabs), unwaxed.
for family in ["copper_shingles", "copper_shingle_stairs", "copper_shingle_slab",
               "copper_tiles", "copper_tile_stairs", "copper_tile_slab"]:
    base = family.removeprefix("copper_")  # shingles / shingle_stairs / ...
    chain([f"create:copper_{base}", f"create:exposed_copper_{base}",
           f"create:weathered_copper_{base}", f"create:oxidized_copper_{base}"])

# Moss: stone to mossy stone, one step each.
for stone, mossy in [("cobblestone", "mossy_cobblestone"),
                     ("cobblestone_stairs", "mossy_cobblestone_stairs"),
                     ("cobblestone_slab", "mossy_cobblestone_slab"),
                     ("cobblestone_wall", "mossy_cobblestone_wall"),
                     ("stone_bricks", "mossy_stone_bricks"),
                     ("stone_brick_stairs", "mossy_stone_brick_stairs"),
                     ("stone_brick_slab", "mossy_stone_brick_slab"),
                     ("stone_brick_wall", "mossy_stone_brick_wall")]:
    recipes.append((f"minecraft:{stone}", f"minecraft:{mossy}"))

# Sponge soaks up the damp air.
recipes.append(("minecraft:sponge", "minecraft:wet_sponge"))


def main():
    OUT.mkdir(parents=True, exist_ok=True)
    for old in OUT.glob("*.json"):
        old.unlink()
    seen = set()
    for src, dst in recipes:
        path = dst.split(":", 1)[1]
        assert path not in seen, f"duplicate output {dst}"
        seen.add(path)
        data = {
            "type": TYPE,
            "ingredients": [{"item": src}],
            "results": [{"id": dst}],
        }
        (OUT / f"{path}.json").write_text(json.dumps(data, indent=2) + "\n")
    print(f"wrote {len(recipes)} recipes to {os.path.relpath(OUT, ROOT)}")


if __name__ == "__main__":
    main()

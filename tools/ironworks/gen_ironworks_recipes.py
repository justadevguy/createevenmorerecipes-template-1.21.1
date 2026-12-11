#!/usr/bin/env python3
"""Generate crafting, cupola_melting, and rolling recipes for Iron Works (I2-I5)."""

import json
from pathlib import Path

ROOT = Path(__file__).resolve().parents[2]
RECIPES = ROOT / "src/main/resources/data/createevenmorerecipes/recipe"


def write_json(path: Path, data: dict):
    path.parent.mkdir(parents=True, exist_ok=True)
    path.write_text(json.dumps(data, indent=2) + "\n")


def main():
    # Cupola Furnace (Thermal-gated via Cast Iron)
    write_json(
        RECIPES / "crafting/ironworks/cupola_furnace.json",
        {
            "type": "minecraft:crafting_shaped",
            "pattern": ["PFP", "P P", "BBB"],
            "key": {
                "P": {"tag": "createevenmorerecipes:gated/plates/cast_iron"},
                "F": {"tag": "createevenmorerecipes:gated/flanges/cast_iron"},
                "B": {"item": "createevenmorerecipes:firebricks"},
            },
            "result": {"id": "createevenmorerecipes:cupola_furnace", "count": 1},
        },
    )

    # Ladle
    write_json(
        RECIPES / "crafting/ironworks/ladle.json",
        {
            "type": "minecraft:crafting_shaped",
            "pattern": ["P P", "P P", " P "],
            "key": {"P": {"tag": "createevenmorerecipes:gated/plates/cast_iron"}},
            "result": {"id": "createevenmorerecipes:ladle", "count": 1},
        },
    )

    # Parallel Mold Row
    write_json(
        RECIPES / "crafting/ironworks/parallel_mold_row.json",
        {
            "type": "minecraft:crafting_shaped",
            "pattern": ["MMM", "PXP", " C "],
            "key": {
                "M": {"item": "createevenmorerecipes:sand_caster"},
                "P": {"tag": "createevenmorerecipes:gated/plates/cast_iron"},
                "X": {"item": "createevenmorerecipes:parallel_mechanism"},
                "C": {"item": "create:brass_casing"},
            },
            "result": {"id": "createevenmorerecipes:parallel_mold_row", "count": 1},
        },
    )

    # Routed Mold Row
    write_json(
        RECIPES / "crafting/ironworks/routed_mold_row.json",
        {
            "type": "minecraft:crafting_shapeless",
            "ingredients": [
                {"item": "createevenmorerecipes:parallel_mold_row"},
                {"item": "createevenmorerecipes:logistics_node"},
                {"item": "createevenmorerecipes:logistics_mechanism"},
            ],
            "result": {"id": "createevenmorerecipes:routed_mold_row", "count": 1},
        },
    )

    # Rolling Mill
    write_json(
        RECIPES / "crafting/ironworks/ingot_rolling_mill.json",
        {
            "type": "minecraft:crafting_shaped",
            "pattern": ["PSP", "F F", "PPP"],
            "key": {
                "P": {"tag": "createevenmorerecipes:gated/plates/cast_iron"},
                "F": {"tag": "createevenmorerecipes:gated/flanges/cast_iron"},
                "S": {"item": "create:shaft"},
            },
            "result": {"id": "createevenmorerecipes:ingot_rolling_mill", "count": 1},
        },
    )

    # Compressed Rolling Mill
    write_json(
        RECIPES / "crafting/ironworks/compressed_ingot_rolling_mill.json",
        {
            "type": "minecraft:crafting_shaped",
            "pattern": ["RRR", "RCR", "RRR"],
            "key": {
                "R": {"item": "createevenmorerecipes:ingot_rolling_mill"},
                "C": {"item": "create:sturdy_sheet"},
            },
            "result": {"id": "createevenmorerecipes:compressed_ingot_rolling_mill", "count": 1},
        },
    )

    # Cupola Melting: Cast Iron Offcuts -> 7 mB Molten Cast Iron (70% of a 10 mB nugget; an offcut is worth one nugget)
    write_json(
        RECIPES / "cupola_melting/cast_iron_offcuts.json",
        {
            "type": "createevenmorerecipes:cupola_melting",
            "ingredients": [{"item": "createevenmorerecipes:cast_iron_offcuts"}],
            "results": [{"id": "createevenmorerecipes:molten_cast_iron", "amount": 7}],
            "processing_time": 100,
            "heat_requirement": "heated",
        },
    )

    # Rolling Mill recipes
    for name, inp, out in [
        ("iron_sheet", "minecraft:iron_ingot", "create:iron_sheet"),
        ("copper_sheet", "minecraft:copper_ingot", "create:copper_sheet"),
        ("golden_sheet", "minecraft:gold_ingot", "create:golden_sheet"),
        ("cast_iron_sheet", "createevenmorerecipes:cast_iron_ingot", "createevenmorerecipes:cast_iron_sheet"),
    ]:
        write_json(
            RECIPES / "rolling" / f"{name}.json",
            {
                "type": "createevenmorerecipes:rolling",
                "ingredients": [{"item": inp}],
                "results": [{"id": out, "count": 1}],
                "processing_time": 100,
            },
        )

    print("Generated Iron Works recipes.")


if __name__ == "__main__":
    main()

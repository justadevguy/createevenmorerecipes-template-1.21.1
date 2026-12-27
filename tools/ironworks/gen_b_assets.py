#!/usr/bin/env python3
"""Deterministic asset, recipe, and tag generator for Iron Works B (I6-I9, I12-I14)."""

import json
import sys
from pathlib import Path
from PIL import Image, ImageDraw

sys.path.insert(0, str(Path(__file__).resolve().parent.parent / "workshop"))
from workshop_common import food_art_file  # noqa: E402

ROOT = Path(__file__).resolve().parents[2]
ASSETS = ROOT / "src/main/resources/assets/createevenmorerecipes"
DATA = ROOT / "src/main/resources/data/createevenmorerecipes"
MC_TAGS = ROOT / "src/main/resources/data/minecraft/tags/block/mineable"

BLOCKS = [
    ("cast_iron_trip_hammer", (68, 70, 76, 255)),
    ("slag_granulator", (78, 80, 86, 255)),
    ("slag_sand", (120, 118, 114, 255)),
    ("slag_insulation", (150, 146, 138, 255)),
    ("cast_iron_radiator", (62, 65, 72, 255)),
    ("pressure_cooker_boiler", (72, 74, 80, 255)),
    ("dutch_oven", (55, 57, 62, 255)),
    ("cast_iron_griddle", (52, 54, 59, 255)),
    ("cast_iron_kettle", (58, 60, 66, 255)),
    ("salvage_bench", (74, 72, 70, 255)),
    ("fluid_depot", (66, 70, 78, 255)),
]

FOOD_ITEMS = [
    ("cast_iron_stew", (168, 92, 54, 255)),
    ("griddled_steak", (142, 68, 52, 255)),
    ("spiced_tea", (184, 132, 64, 255)),
]


def write_json(path: Path, obj: dict) -> None:
    path.parent.mkdir(parents=True, exist_ok=True)
    path.write_text(json.dumps(obj, indent=2) + "\n", encoding="utf-8")


def make_block_texture(name: str, rgba: tuple[int, int, int, int], lit: bool = False) -> None:
    tex_dir = ASSETS / "textures/block/ironworks"
    tex_dir.mkdir(parents=True, exist_ok=True)
    img = Image.new("RGBA", (16, 16), rgba)
    draw = ImageDraw.Draw(img)
    border = (
        max(0, rgba[0] - 20),
        max(0, rgba[1] - 20),
        max(0, rgba[2] - 20),
        255,
    )
    highlight = (
        min(255, rgba[0] + 24),
        min(255, rgba[1] + 24),
        min(255, rgba[2] + 24),
        255,
    )
    draw.rectangle([0, 0, 15, 15], outline=border)
    draw.rectangle([2, 2, 13, 13], outline=highlight)
    if lit:
        draw.rectangle([5, 5, 10, 10], fill=(235, 110, 40, 255))
    suffix = "_lit" if lit else ""
    img.save(tex_dir / f"{name}{suffix}.png")


def make_item_texture(name: str, rgba: tuple[int, int, int, int]) -> None:
    tex_dir = ASSETS / "textures/item/ironworks"
    tex_dir.mkdir(parents=True, exist_ok=True)
    img = Image.new("RGBA", (16, 16), (0, 0, 0, 0))
    draw = ImageDraw.Draw(img)
    draw.ellipse([3, 3, 12, 12], fill=rgba, outline=(30, 30, 34, 255))
    if not food_art_file(tex_dir / f"{name}.png"):
        img.save(tex_dir / f"{name}.png")


def gen_blocks() -> None:
    for name, color in BLOCKS:
        make_block_texture(name, color, lit=False)
        if name == "cast_iron_radiator":
            make_block_texture(name, color, lit=True)
            write_json(
                ASSETS / f"blockstates/{name}.json",
                {
                    "variants": {
                        "lit=false": {"model": f"createevenmorerecipes:block/{name}"},
                        "lit=true": {"model": f"createevenmorerecipes:block/{name}_lit"},
                    }
                },
            )
            write_json(
                ASSETS / f"models/block/{name}_lit.json",
                {
                    "parent": "minecraft:block/cube_all",
                    "textures": {"all": f"createevenmorerecipes:block/ironworks/{name}_lit"},
                },
            )
        else:
            write_json(
                ASSETS / f"blockstates/{name}.json",
                {"variants": {"": {"model": f"createevenmorerecipes:block/{name}"}}},
            )

        write_json(
            ASSETS / f"models/block/{name}.json",
            {
                "parent": "minecraft:block/cube_all",
                "textures": {"all": f"createevenmorerecipes:block/ironworks/{name}"},
            },
        )
        write_json(
            ASSETS / f"models/item/{name}.json",
            {"parent": f"createevenmorerecipes:block/{name}"},
        )
        write_json(
            DATA / f"loot_table/blocks/{name}.json",
            {
                "type": "minecraft:block",
                "pools": [
                    {
                        "rolls": 1,
                        "bonus_rolls": 0,
                        "entries": [{"type": "minecraft:item", "name": f"createevenmorerecipes:{name}"}],
                        "conditions": [{"condition": "minecraft:survives_explosion"}],
                    }
                ],
            },
        )


def gen_items() -> None:
    for name, color in FOOD_ITEMS:
        make_item_texture(name, color)
        write_json(
            ASSETS / f"models/item/{name}.json",
            {
                "parent": "minecraft:item/generated",
                "textures": {"layer0": f"createevenmorerecipes:item/ironworks/{name}"},
            },
        )


def gen_recipes() -> None:
    recipes = {
        "cast_iron_trip_hammer": {
            "type": "minecraft:crafting_shaped",
            "pattern": [" P ", "ICI", " S "],
            "key": {
                "P": {"tag": "createevenmorerecipes:gated/plates/cast_iron"},
                "I": {"tag": "createevenmorerecipes:gated/ingots/cast_iron"},
                "C": {"item": "createevenmorerecipes:cast_iron_casing"},
                "S": {"item": "create:shaft"},
            },
            "result": {"id": "createevenmorerecipes:cast_iron_trip_hammer"},
        },
        "slag_granulator": {
            "type": "minecraft:crafting_shaped",
            "pattern": ["P P", "PCP", "P P"],
            "key": {
                "P": {"tag": "createevenmorerecipes:gated/plates/cast_iron"},
                "C": {"item": "create:fluid_tank"},
            },
            "result": {"id": "createevenmorerecipes:slag_granulator"},
        },
        "slag_insulation": {
            "type": "minecraft:crafting_shaped",
            "pattern": ["SS", "SS"],
            "key": {"S": {"item": "createevenmorerecipes:slag_sand"}},
            "result": {"id": "createevenmorerecipes:slag_insulation", "count": 2},
        },
        "cast_iron_radiator": {
            "type": "minecraft:crafting_shaped",
            "pattern": ["PPP", "PCP", "PPP"],
            "key": {
                "P": {"tag": "createevenmorerecipes:gated/plates/cast_iron"},
                "C": {"item": "create:fluid_pipe"},
            },
            "result": {"id": "createevenmorerecipes:cast_iron_radiator"},
        },
        "pressure_cooker_boiler": {
            "type": "minecraft:crafting_shaped",
            "pattern": [" P ", "PBP", "PPP"],
            "key": {
                "P": {"tag": "createevenmorerecipes:gated/plates/cast_iron"},
                "B": {"item": "create:fluid_tank"},
            },
            "result": {"id": "createevenmorerecipes:pressure_cooker_boiler"},
        },
        "dutch_oven": {
            "type": "minecraft:crafting_shaped",
            "pattern": ["I I", "I I", "PPP"],
            "key": {
                "I": {"tag": "createevenmorerecipes:gated/ingots/cast_iron"},
                "P": {"tag": "createevenmorerecipes:gated/plates/cast_iron"},
            },
            "result": {"id": "createevenmorerecipes:dutch_oven"},
        },
        "cast_iron_griddle": {
            "type": "minecraft:crafting_shaped",
            "pattern": ["PPP", "I I"],
            "key": {
                "I": {"tag": "createevenmorerecipes:gated/ingots/cast_iron"},
                "P": {"tag": "createevenmorerecipes:gated/plates/cast_iron"},
            },
            "result": {"id": "createevenmorerecipes:cast_iron_griddle"},
        },
        "cast_iron_kettle": {
            "type": "minecraft:crafting_shaped",
            "pattern": [" I ", "P P", "PPP"],
            "key": {
                "I": {"tag": "createevenmorerecipes:gated/ingots/cast_iron"},
                "P": {"tag": "createevenmorerecipes:gated/plates/cast_iron"},
            },
            "result": {"id": "createevenmorerecipes:cast_iron_kettle"},
        },
        "salvage_bench": {
            "type": "minecraft:crafting_shaped",
            "pattern": ["PPP", "ACA"],
            "key": {
                "P": {"tag": "createevenmorerecipes:gated/plates/cast_iron"},
                "A": {"item": "minecraft:anvil"},
                "C": {"item": "createevenmorerecipes:cast_iron_casing"},
            },
            "result": {"id": "createevenmorerecipes:salvage_bench"},
        },
        "fluid_depot": {
            "type": "minecraft:crafting_shaped",
            "pattern": [" P ", "PTP", " P "],
            "key": {
                "P": {"tag": "createevenmorerecipes:gated/plates/cast_iron"},
                "T": {"item": "create:fluid_tank"},
            },
            "result": {"id": "createevenmorerecipes:fluid_depot"},
        },
    }
    for name, data in recipes.items():
        write_json(DATA / f"recipe/crafting/ironworks/{name}.json", data)

    write_json(
        DATA / "recipe/mixing/ironworks/slag_sand.json",
        {
            "type": "create:mixing",
            "ingredients": [
                {"type": "neoforge:single", "fluid": "createevenmorerecipes:molten_slag", "amount": 250},
                {"type": "neoforge:single", "fluid": "minecraft:water", "amount": 250},
            ],
            "results": [{"id": "createevenmorerecipes:slag_sand"}],
        },
    )


def update_tags() -> None:
    pickaxe_path = MC_TAGS / "pickaxe.json"
    pickaxe = json.loads(pickaxe_path.read_text(encoding="utf-8"))
    vals = set(pickaxe["values"])
    for name, _ in BLOCKS:
        if name != "slag_sand":
            vals.add(f"createevenmorerecipes:{name}")
    pickaxe["values"] = sorted(vals)
    write_json(pickaxe_path, pickaxe)

    shovel_path = MC_TAGS / "shovel.json"
    shovel = json.loads(shovel_path.read_text(encoding="utf-8"))
    svals = set(shovel["values"])
    svals.add("createevenmorerecipes:slag_sand")
    shovel["values"] = sorted(svals)
    write_json(shovel_path, shovel)


if __name__ == "__main__":
    gen_blocks()
    gen_items()
    gen_recipes()
    update_tags()
    print("Generated Iron Works B assets, recipes, and tags.")

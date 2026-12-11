#!/usr/bin/env python3
"""Generate textures, blockstates, models, loot tables, and lang entries for Iron Works (I2-I5)."""

import json
from pathlib import Path
from PIL import Image, ImageDraw

ROOT = Path(__file__).resolve().parents[2]
ASSETS = ROOT / "src/main/resources/assets/createevenmorerecipes"
DATA = ROOT / "src/main/resources/data/createevenmorerecipes"
MC_DATA = ROOT / "src/main/resources/data/minecraft"

BLOCKS = [
    "cupola_furnace",
    "ladle",
    "parallel_mold_row",
    "routed_mold_row",
    "ingot_rolling_mill",
    "compressed_ingot_rolling_mill",
]
LANES = [
    "parallel_mold_row_lane",
    "routed_mold_row_lane",
]

COLORS = {
    "cupola_furnace": ((65, 67, 72, 255), (180, 90, 40, 255)),
    "ladle": ((80, 82, 88, 255), (140, 142, 148, 255)),
    "parallel_mold_row": ((150, 45, 45, 255), (85, 88, 94, 255)),
    "routed_mold_row": ((150, 45, 130, 255), (85, 88, 94, 255)),
    "parallel_mold_row_lane": ((130, 40, 40, 255), (75, 78, 84, 255)),
    "routed_mold_row_lane": ((130, 40, 110, 255), (75, 78, 84, 255)),
    "ingot_rolling_mill": ((85, 88, 94, 255), (120, 124, 132, 255)),
    "compressed_ingot_rolling_mill": ((45, 47, 52, 255), (100, 104, 112, 255)),
}


def write_json(path: Path, data: dict):
    path.parent.mkdir(parents=True, exist_ok=True)
    path.write_text(json.dumps(data, indent=2) + "\n")


def make_texture(name: str, base: tuple, accent: tuple):
    img = Image.new("RGBA", (16, 16), base)
    draw = ImageDraw.Draw(img)
    draw.rectangle([0, 0, 15, 15], outline=(30, 31, 34, 255))
    draw.rectangle([3, 3, 12, 12], fill=accent)
    out = ASSETS / "textures/block" / f"{name}.png"
    out.parent.mkdir(parents=True, exist_ok=True)
    img.save(out)


def main():
    for name, (base, accent) in COLORS.items():
        make_texture(name, base, accent)

    for name in BLOCKS + LANES:
        write_json(
            ASSETS / "models/block" / f"{name}.json",
            {
                "parent": "minecraft:block/cube_all",
                "textures": {"all": f"createevenmorerecipes:block/{name}"},
            },
        )
        if name == "cupola_furnace":
            write_json(
                ASSETS / "blockstates" / f"{name}.json",
                {
                    "variants": {
                        "lit=false": {"model": f"createevenmorerecipes:block/{name}"},
                        "lit=true": {"model": f"createevenmorerecipes:block/{name}"},
                    }
                },
            )
        elif name in ("parallel_mold_row", "routed_mold_row"):
            write_json(
                ASSETS / "blockstates" / f"{name}.json",
                {
                    "variants": {
                        "axis=x": {"model": f"createevenmorerecipes:block/{name}"},
                        "axis=z": {"model": f"createevenmorerecipes:block/{name}", "y": 90},
                    }
                },
            )
        elif name in LANES:
            write_json(
                ASSETS / "blockstates" / f"{name}.json",
                {
                    "variants": {
                        "axis=x,positive=false": {"model": f"createevenmorerecipes:block/{name}"},
                        "axis=x,positive=true": {"model": f"createevenmorerecipes:block/{name}"},
                        "axis=z,positive=false": {"model": f"createevenmorerecipes:block/{name}", "y": 90},
                        "axis=z,positive=true": {"model": f"createevenmorerecipes:block/{name}", "y": 90},
                    }
                },
            )
        else:
            write_json(
                ASSETS / "blockstates" / f"{name}.json",
                {"variants": {"": {"model": f"createevenmorerecipes:block/{name}"}}},
            )

    for name in BLOCKS:
        write_json(
            ASSETS / "models/item" / f"{name}.json",
            {"parent": f"createevenmorerecipes:block/{name}"},
        )
        write_json(
            DATA / "loot_table/blocks" / f"{name}.json",
            {
                "type": "minecraft:block",
                "pools": [
                    {
                        "rolls": 1,
                        "entries": [{"type": "minecraft:item", "name": f"createevenmorerecipes:{name}"}],
                        "conditions": [{"condition": "minecraft:survives_explosion"}],
                    }
                ],
            },
        )

    pickaxe_path = MC_DATA / "tags/block/mineable/pickaxe.json"
    pickaxe = json.loads(pickaxe_path.read_text())
    existing = set(pickaxe["values"])
    for name in BLOCKS + LANES:
        entry = f"createevenmorerecipes:{name}"
        if entry not in existing:
            pickaxe["values"].append(entry)
    write_json(pickaxe_path, pickaxe)

    lang_path = ASSETS / "lang/en_us.json"
    lang = json.loads(lang_path.read_text())
    ironworks_lang = {
        "block.createevenmorerecipes.cupola_furnace": "Cupola Furnace",
        "block.createevenmorerecipes.ladle": "Foundry Ladle",
        "block.createevenmorerecipes.parallel_mold_row": "Parallel Mold Row",
        "block.createevenmorerecipes.routed_mold_row": "Routed Mold Row",
        "block.createevenmorerecipes.parallel_mold_row_lane": "Parallel Mold Row Lane",
        "block.createevenmorerecipes.routed_mold_row_lane": "Routed Mold Row Lane",
        "block.createevenmorerecipes.ingot_rolling_mill": "Ingot Rolling Mill",
        "block.createevenmorerecipes.compressed_ingot_rolling_mill": "Compressed Ingot Rolling Mill",
        "createevenmorerecipes.tooltip.cupola_furnace.needs_heat": "Needs %s heat below",
        "createevenmorerecipes.tooltip.cupola_furnace.stalled": "Output tank full",
        "createevenmorerecipes.recipe.cupola_melting": "Cupola Melting",
        "createevenmorerecipes.recipe.rolling": "Rolling",
    }
    for k, v in ironworks_lang.items():
        lang[k] = v
    write_json(lang_path, lang)
    print("Generated Iron Works assets and lang.")


if __name__ == "__main__":
    main()

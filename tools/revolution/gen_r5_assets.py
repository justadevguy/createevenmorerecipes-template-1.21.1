#!/usr/bin/env python3
"""Deterministic asset, texture, recipe, tag, and lang generator for Industrial Revolution Stage R5 (Tiers)."""
import json
from pathlib import Path
from PIL import Image, ImageDraw

ROOT = Path(__file__).resolve().parents[2]
RES = ROOT / "src/main/resources"
ASSETS = RES / "assets/createevenmorerecipes"
DATA = RES / "data/createevenmorerecipes"

BLAZESTEEL_RAMP = [
    (0x22, 0x16, 0x18),
    (0x46, 0x24, 0x1E),
    (0x7A, 0x35, 0x20),
    (0xC8, 0x62, 0x24),
    (0xF5, 0xA8, 0x42),
]
PARALLEL_RAMP = [
    (0x28, 0x1E, 0x38),
    (0x46, 0x32, 0x64),
    (0x6E, 0x4C, 0x9A),
    (0xA4, 0x7A, 0xD8),
    (0xD8, 0xB8, 0xFF),
]

COMPRESSED = [
    ("compressed_cone_crusher", "cone_crusher", "Compressed Cone Crusher", "blazesteel_sheet_block", "steel_gear"),
    ("compressed_rotary_kiln", "rotary_kiln", "Compressed Rotary Kiln", "blazesteel_sheet_block", "steel_gear"),
    ("compressed_ball_mill", "ball_mill", "Compressed Ball Mill", "blazesteel_sheet_block", "steel_gear"),
    ("compressed_rolling_mill", "rolling_mill", "Compressed Rolling Mill", "blazesteel_sheet_block", "steel_gear"),
    ("compressed_cnc_mill", "cnc_mill", "Compressed CNC Milling Center", "blazesteel_sheet_block", "steel_gear"),
]
PARALLEL = [
    ("parallel_rolling_mill", "rolling_mill", "Parallel Rolling Mill"),
    ("parallel_cnc_mill", "cnc_mill", "Parallel CNC Milling Center"),
]


def make_textures(mid: str, ramp: list[tuple[int, int, int]]) -> None:
    out = ASSETS / "textures/block/revolution"
    out.mkdir(parents=True, exist_ok=True)
    for face in ("top", "side", "bottom"):
        img = Image.new("RGBA", (16, 16), ramp[1 if face != "top" else 2] + (255,))
        d = ImageDraw.Draw(img)
        d.rectangle([0, 0, 15, 15], outline=ramp[0] + (255,))
        d.rectangle([1, 1, 14, 14], outline=ramp[4] + (255,))
        if face == "top":
            d.rectangle([4, 4, 11, 11], fill=ramp[3] + (255,), outline=ramp[0] + (255,))
        elif face == "side":
            d.rectangle([3, 4, 12, 11], fill=ramp[2] + (255,), outline=ramp[4] + (255,))
        img.save(out / f"{mid}_{face}.png")


def write_json(path: Path, data: dict) -> None:
    path.parent.mkdir(parents=True, exist_ok=True)
    path.write_text(json.dumps(data, indent=2) + "\n")


def add_to_tag(path: Path, entries: list[str]) -> None:
    data = json.loads(path.read_text())
    for e in entries:
        if e not in data["values"]:
            data["values"].append(e)
    path.write_text(json.dumps(data, indent=2) + "\n")


def main() -> None:
    rev_items = []
    pickaxe_blocks = []
    lang_p = ASSETS / "lang/en_us.json"
    lang = json.loads(lang_p.read_text())

    for mid, base, name, block_id, gear_id in COMPRESSED:
        make_textures(mid, BLAZESTEEL_RAMP)
        write_json(ASSETS / f"models/block/{mid}.json", {
            "parent": "minecraft:block/cube_bottom_top",
            "textures": {
                "top": f"createevenmorerecipes:block/revolution/{mid}_top",
                "side": f"createevenmorerecipes:block/revolution/{mid}_side",
                "bottom": f"createevenmorerecipes:block/revolution/{mid}_bottom",
            },
        })
        write_json(ASSETS / f"models/item/{mid}.json", {"parent": f"createevenmorerecipes:block/{mid}"})
        write_json(ASSETS / f"blockstates/{mid}.json", {
            "variants": {
                "facing=north": {"model": f"createevenmorerecipes:block/{mid}"},
                "facing=south": {"model": f"createevenmorerecipes:block/{mid}", "y": 180},
                "facing=west": {"model": f"createevenmorerecipes:block/{mid}", "y": 270},
                "facing=east": {"model": f"createevenmorerecipes:block/{mid}", "y": 90},
            }
        })
        write_json(DATA / f"loot_table/blocks/{mid}.json", {
            "type": "minecraft:block",
            "pools": [{
                "bonus_rolls": 0.0,
                "conditions": [{"condition": "minecraft:survives_explosion"}],
                "entries": [{"type": "minecraft:item", "name": f"createevenmorerecipes:{mid}"}],
                "rolls": 1.0,
            }]
        })
        write_json(DATA / f"recipe/crafting/revolution/{mid}.json", {
            "type": "minecraft:crafting_shaped",
            "pattern": ["BBB", "GUG", " M "],
            "key": {
                "B": {"item": f"createevenmorerecipes:{block_id}"},
                "G": {"item": f"createevenmorerecipes:{gear_id}"},
                "U": {"item": f"createevenmorerecipes:{base}"},
                "M": {"item": "createevenmorerecipes:thermal_mechanism"},
            },
            "result": {"id": f"createevenmorerecipes:{mid}", "count": 1},
        })
        rev_items.append(f"createevenmorerecipes:{mid}")
        pickaxe_blocks.append(f"createevenmorerecipes:{mid}")
        lang[f"block.createevenmorerecipes.{mid}"] = name
        lang[f"block.createevenmorerecipes.{mid}.tooltip.summary"] = f"Compressed industrial tier of the {name.replace('Compressed ', '')}."
        lang[f"block.createevenmorerecipes.{mid}.tooltip.condition1"] = "When supplied with Rotational Force"
        lang[f"block.createevenmorerecipes.{mid}.tooltip.behaviour1"] = "Heavy-duty compressed variant."
        lang[f"createevenmorerecipes.info.revolution.{mid}"] = f"Compressed variant of {name.replace('Compressed ', '')} built with Blazesteel Sheet Blocks."

    for mid, base, name in PARALLEL:
        make_textures(mid, PARALLEL_RAMP)
        write_json(ASSETS / f"models/block/{mid}.json", {
            "parent": "minecraft:block/cube_bottom_top",
            "textures": {
                "top": f"createevenmorerecipes:block/revolution/{mid}_top",
                "side": f"createevenmorerecipes:block/revolution/{mid}_side",
                "bottom": f"createevenmorerecipes:block/revolution/{mid}_bottom",
            },
        })
        write_json(ASSETS / f"models/item/{mid}.json", {"parent": f"createevenmorerecipes:block/{mid}"})
        write_json(ASSETS / f"blockstates/{mid}.json", {
            "variants": {
                "facing=north": {"model": f"createevenmorerecipes:block/{mid}"},
                "facing=south": {"model": f"createevenmorerecipes:block/{mid}", "y": 180},
                "facing=west": {"model": f"createevenmorerecipes:block/{mid}", "y": 270},
                "facing=east": {"model": f"createevenmorerecipes:block/{mid}", "y": 90},
            }
        })
        write_json(DATA / f"loot_table/blocks/{mid}.json", {
            "type": "minecraft:block",
            "pools": [{
                "bonus_rolls": 0.0,
                "conditions": [{"condition": "minecraft:survives_explosion"}],
                "entries": [{"type": "minecraft:item", "name": f"createevenmorerecipes:{mid}"}],
                "rolls": 1.0,
            }]
        })
        write_json(DATA / f"recipe/crafting/revolution/{mid}.json", {
            "type": "minecraft:crafting_shaped",
            "pattern": ["UUU", " M "],
            "key": {
                "U": {"item": f"createevenmorerecipes:{base}"},
                "M": {"item": "createevenmorerecipes:parallel_mechanism"},
            },
            "result": {"id": f"createevenmorerecipes:{mid}", "count": 1},
        })
        rev_items.append(f"createevenmorerecipes:{mid}")
        pickaxe_blocks.append(f"createevenmorerecipes:{mid}")
        lang[f"block.createevenmorerecipes.{mid}"] = name
        lang[f"block.createevenmorerecipes.{mid}.tooltip.summary"] = f"Three-lane parallel tier of the {name.replace('Parallel ', '')}."
        lang[f"block.createevenmorerecipes.{mid}.tooltip.condition1"] = "When supplied with Rotational Force"
        lang[f"block.createevenmorerecipes.{mid}.tooltip.behaviour1"] = "Parallel variant."
        lang[f"createevenmorerecipes.info.revolution.{mid}"] = f"Parallel variant of {name.replace('Parallel ', '')} built with a Parallel Mechanism."

    add_to_tag(DATA / "tags/item/revolution_items.json", rev_items)
    add_to_tag(RES / "data/minecraft/tags/block/mineable/pickaxe.json", pickaxe_blocks)
    new_lang = json.dumps(lang, indent=2) + "\n"
    if lang_p.read_text() != new_lang:
        lang_p.write_text(new_lang)
    print("Generated R5 Tiers assets.")


if __name__ == "__main__":
    main()

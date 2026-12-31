#!/usr/bin/env python3
"""Generates blockstates, models, textures, loot tables, mineable tags, and lang for the 6 Utility Alloys machines.

Usage:
    python3 tools/alloys/gen_machine_assets.py
"""

import json
from pathlib import Path
from PIL import Image

ROOT = Path(__file__).resolve().parent.parent.parent
ASSETS = ROOT / "src/main/resources/assets/createevenmorerecipes"
DATA = ROOT / "src/main/resources/data/createevenmorerecipes"
DATA_MC = ROOT / "src/main/resources/data/minecraft"
TEX = ASSETS / "textures"
MOD = "createevenmorerecipes"


def write_json(path: Path, data):
    path.parent.mkdir(parents=True, exist_ok=True)
    path.write_text(json.dumps(data, indent=2) + "\n")


def merge_tag(path: Path, values: list[str]):
    data = json.loads(path.read_text()) if path.exists() else {"values": []}
    existing = set(data.get("values", []))
    for v in values:
        if v not in existing:
            data["values"].append(v)
            existing.add(v)
    write_json(path, data)


def simple_loot(block_id: str):
    return {
        "type": "minecraft:block",
        "pools": [{
            "rolls": 1,
            "bonus_rolls": 0,
            "entries": [{"type": "minecraft:item", "name": f"{MOD}:{block_id}"}],
            "conditions": [{"condition": "minecraft:survives_explosion"}],
        }],
    }


def tint_texture(src_rel: str, dst_rel: str, rgb_mult: tuple[float, float, float]):
    src = TEX / src_rel
    dst = TEX / dst_rel
    dst.parent.mkdir(parents=True, exist_ok=True)
    img = Image.open(src).convert("RGBA")
    px = img.load()
    mr, mg, mb = rgb_mult
    for y in range(img.height):
        for x in range(img.width):
            r, g, b, a = px[x, y]
            if a > 0:
                px[x, y] = (
                    min(255, round(r * mr)),
                    min(255, round(g * mg)),
                    min(255, round(b * mb)),
                    a,
                )
    img.save(dst)


def main():
    # Textures derived from existing casing/block textures
    tint_texture("block/cast_iron_casing.png", "block/alloy_hearth_side.png", (0.95, 0.78, 0.62))
    tint_texture("block/steel_casing.png", "block/compressed_alloy_hearth_side.png", (0.78, 0.80, 0.92))
    tint_texture("block/cast_iron_casing.png", "block/alloy_hearth_top.png", (0.85, 0.75, 0.70))
    tint_texture("block/steel_sheet_block.png", "block/compressed_alloy_hearth_top.png", (0.72, 0.75, 0.88))

    tint_texture("block/galvanized_casing.png", "block/tempering_bath_side.png", (0.78, 0.88, 0.96))
    tint_texture("block/steel_casing.png", "block/compressed_tempering_bath_side.png", (0.70, 0.84, 0.98))
    tint_texture("block/galvanized_casing.png", "block/tempering_bath_top.png", (0.65, 0.82, 0.98))
    tint_texture("block/steel_sheet_block.png", "block/compressed_tempering_bath_top.png", (0.68, 0.82, 0.96))

    tint_texture("block/silicon_bronze_sheet_block.png", "block/induction_heater_side.png", (1.05, 0.85, 0.72))
    tint_texture("block/steel_casing.png", "block/compressed_induction_heater_side.png", (0.95, 0.78, 0.68))
    tint_texture("block/nichrome_sheet_block.png", "block/induction_heater_top.png", (1.0, 0.92, 0.85))
    tint_texture("block/nichrome_sheet_block.png", "block/induction_heater_top_lit.png", (1.25, 0.85, 0.65))
    tint_texture("block/blazesteel_sheet_block.png", "block/compressed_induction_heater_top_lit.png", (0.90, 1.05, 1.25))

    # Alloy Hearths (no axis)
    for bid in ["alloy_hearth", "compressed_alloy_hearth"]:
        write_json(ASSETS / f"models/block/{bid}.json", {
            "parent": "minecraft:block/cube_bottom_top",
            "textures": {
                "top": f"{MOD}:block/{bid}_top",
                "bottom": f"{MOD}:block/{bid}_side",
                "side": f"{MOD}:block/{bid}_side",
            },
        })
        write_json(ASSETS / f"models/item/{bid}.json", {"parent": f"{MOD}:block/{bid}"})
        write_json(ASSETS / f"blockstates/{bid}.json", {"variants": {"": {"model": f"{MOD}:block/{bid}"}}})
        write_json(DATA / f"loot_table/blocks/{bid}.json", simple_loot(bid))

    # Tempering Baths (axis=x / axis=z)
    for bid in ["tempering_bath", "compressed_tempering_bath"]:
        write_json(ASSETS / f"models/block/{bid}.json", {
            "parent": "minecraft:block/cube_bottom_top",
            "textures": {
                "top": f"{MOD}:block/{bid}_top",
                "bottom": f"{MOD}:block/{bid}_side",
                "side": f"{MOD}:block/{bid}_side",
            },
        })
        write_json(ASSETS / f"models/item/{bid}.json", {"parent": f"{MOD}:block/{bid}"})
        write_json(ASSETS / f"blockstates/{bid}.json", {
            "variants": {
                "axis=x": {"model": f"{MOD}:block/{bid}", "y": 90},
                "axis=z": {"model": f"{MOD}:block/{bid}"},
            }
        })
        write_json(DATA / f"loot_table/blocks/{bid}.json", simple_loot(bid))

    # Induction Heaters (axis=x/z + Create's BlazeBurnerBlock.HEAT_LEVEL, whose property name is "blaze")
    heat_levels = ["none", "smouldering", "fading", "kindled", "seething"]
    for bid in ["induction_heater", "compressed_induction_heater"]:
        write_json(ASSETS / f"models/block/{bid}.json", {
            "parent": "minecraft:block/cube_bottom_top",
            "textures": {
                "top": f"{MOD}:block/induction_heater_top",
                "bottom": f"{MOD}:block/{bid}_side",
                "side": f"{MOD}:block/{bid}_side",
            },
        })
        write_json(ASSETS / f"models/block/{bid}_lit.json", {
            "parent": "minecraft:block/cube_bottom_top",
            "textures": {
                "top": f"{MOD}:block/{bid}_top_lit",
                "bottom": f"{MOD}:block/{bid}_side",
                "side": f"{MOD}:block/{bid}_side",
            },
        })
        write_json(ASSETS / f"models/item/{bid}.json", {"parent": f"{MOD}:block/{bid}"})
        variants = {}
        for axis in ["x", "z"]:
            for hl in heat_levels:
                lit = hl in ("kindled", "seething", "fading", "smouldering")
                model = f"{MOD}:block/{bid}_lit" if lit else f"{MOD}:block/{bid}"
                entry = {"model": model}
                if axis == "x":
                    entry["y"] = 90
                variants[f"axis={axis},blaze={hl}"] = entry
        write_json(ASSETS / f"blockstates/{bid}.json", {"variants": variants})
        write_json(DATA / f"loot_table/blocks/{bid}.json", simple_loot(bid))

    merge_tag(DATA_MC / "tags/block/mineable/pickaxe.json", [
        f"{MOD}:alloy_hearth",
        f"{MOD}:compressed_alloy_hearth",
        f"{MOD}:tempering_bath",
        f"{MOD}:compressed_tempering_bath",
        f"{MOD}:induction_heater",
        f"{MOD}:compressed_induction_heater",
    ])

    lang_path = ASSETS / "lang/en_us.json"
    lang = json.loads(lang_path.read_text())
    lang.update({
        f"block.{MOD}.induction_heater": "Kinetic Induction Heater",
        f"block.{MOD}.compressed_induction_heater": "Compressed Kinetic Induction Heater",
        f"block.{MOD}.alloy_hearth": "Alloy Hearth",
        f"block.{MOD}.compressed_alloy_hearth": "Compressed Alloy Hearth",
        f"block.{MOD}.tempering_bath": "Tempering Bath",
        f"block.{MOD}.compressed_tempering_bath": "Compressed Tempering Bath",
        f"{MOD}.induction_heater.status.idle": "Idle",
        f"{MOD}.induction_heater.status.too_slow": "Too slow (<64 RPM)",
        f"{MOD}.induction_heater.status.heated": "Heated",
        f"{MOD}.induction_heater.status.superheated": "Superheated",
        f"{MOD}.alloy_hearth.status.idle": "Idle",
        f"{MOD}.alloy_hearth.status.running": "Alloying: %s%%",
        f"{MOD}.alloy_hearth.status.too_slow": "Too slow (<32 RPM)",
        f"{MOD}.alloy_hearth.status.needs_heat": "Needs more heat",
        f"{MOD}.alloy_hearth.status.stalled": "Stalled: output full",
        f"{MOD}.tempering_bath.status.idle": "Idle",
        f"{MOD}.tempering_bath.status.running": "Tempering: %s%%",
        f"{MOD}.tempering_bath.status.too_slow": "Too slow (<32 RPM)",
        f"{MOD}.tempering_bath.status.stalled": "Stalled: output full",
        f"{MOD}.recipe.alloying": "Alloy Hearth",
        f"{MOD}.recipe.tempering": "Tempering Bath",
    })
    lang_path.write_text(json.dumps(lang, indent=2) + "\n")
    print("Generated machine assets and lang.")


if __name__ == "__main__":
    main()

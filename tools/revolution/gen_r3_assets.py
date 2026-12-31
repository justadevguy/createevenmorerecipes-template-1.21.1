#!/usr/bin/env python3
"""Deterministic asset, texture, recipe, tag, and lang generator for Industrial Revolution Stage R3 (Steel Mfg)."""
import json
from pathlib import Path
from PIL import Image, ImageDraw
import sys

# Recipes that share a grid get their signature item back when this script exits (tools/recipe_variants.py).
sys.path.insert(0, str(Path(__file__).resolve().parents[1]))
import recipe_variants  # noqa: E402,F401

ROOT = Path(__file__).resolve().parents[2]
RES = ROOT / "src/main/resources"
ASSETS = RES / "assets/createevenmorerecipes"
DATA = RES / "data/createevenmorerecipes"

STEEL_RAMP = [
    (0x20, 0x22, 0x26),
    (0x35, 0x39, 0x3F),
    (0x45, 0x4A, 0x52),
    (0x83, 0x8D, 0x9C),
    (0x9A, 0xA6, 0xB8),
]

MACHINES = [
    ("continuous_caster", "Continuous Caster", "Casts molten Bronze, Cast Iron, or Steel into ingots, sheets, or rods.", "When supplied with Coolant", "Doubles casting speed while conserving metal 1:1 (90 mB per part).",
     "Pours Molten Bronze, Cast Iron, or Steel into continuous ingots, sheets, or rods (90 mB each). Coolant doubles speed."),
    ("cnc_mill", "CNC Milling Center", "Programmable blueprint machine for one-step mechanism assembly.", "When loaded with an imprinted Machining Blueprint", "Assembles mechanisms in a single machine; benefits from Cutting Fluid.",
     "Insert an imprinted Machining Blueprint to assemble Thermal, Casting, Kinetic, or Industrial Mechanisms in one step."),
    ("plasma_cutter", "Laser / Plasma Cutter", "High-speed precision cutter powered by Fuel Gas or Producer Gas.", "When supplied with Fuel Gas or Producer Gas", "Processes cutting recipes at 3x speed.",
     "Cuts planks, sheets, and stone at 3x speed using Fuel Gas or Producer Gas."),
    ("welding_station", "Industrial Welding Station", "Welds steel casings, bulk pipes, and frames from blueprints.", "When supplied with Fuel Gas and a welding Blueprint", "Produces Steel Casings, Steel Fluid Pipes, and Steel Sheet Blocks.",
     "Uses Fuel Gas or Producer Gas with a welding Blueprint to fabricate casings, bulk pipes, and frames."),
]


def make_textures(mid: str, idx: int) -> None:
    out = ASSETS / "textures/block/revolution"
    out.mkdir(parents=True, exist_ok=True)
    for face in ("top", "side", "bottom"):
        img = Image.new("RGBA", (16, 16), STEEL_RAMP[1 if face != "top" else 2] + (255,))
        d = ImageDraw.Draw(img)
        d.rectangle([0, 0, 15, 15], outline=STEEL_RAMP[0] + (255,))
        d.rectangle([1, 1, 14, 14], outline=STEEL_RAMP[3] + (255,))
        if face == "top":
            if mid == "continuous_caster":
                d.rectangle([3, 5, 12, 10], fill=(0xE8, 0x7A, 0x20, 255), outline=STEEL_RAMP[4] + (255,))
            elif mid == "cnc_mill":
                d.rectangle([3, 3, 12, 12], fill=(0x1F, 0x4E, 0x8C, 255), outline=STEEL_RAMP[4] + (255,))
            elif mid == "plasma_cutter":
                d.line([3, 8, 12, 8], fill=(0x5C, 0xE0, 0xF0, 255), width=2)
            else:
                d.rectangle([4, 4, 11, 11], fill=(0xF2, 0xB2, 0x33, 255), outline=STEEL_RAMP[0] + (255,))
        elif face == "side":
            d.rectangle([3, 4, 12, 11], fill=STEEL_RAMP[2] + (255,), outline=STEEL_RAMP[0] + (255,))
            d.point((4 + (idx % 6), 7), fill=STEEL_RAMP[4] + (255,))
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

    for idx, (mid, name, summary, cond1, beh1, info) in enumerate(MACHINES):
        make_textures(mid, idx)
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
        rev_items.append(f"createevenmorerecipes:{mid}")
        pickaxe_blocks.append(f"createevenmorerecipes:{mid}")

    recipes = {
        "continuous_caster": (["PTP", "GMG", "PCP"], {"T": {"item": "createevenmorerecipes:steel_fluid_tank"}}),
        "cnc_mill": (["PBP", "GMG", "PCP"], {"B": {"item": "createevenmorerecipes:machining_blueprint"}}),
        "plasma_cutter": (["PSP", "GMG", "PCP"], {"S": {"item": "createevenmorerecipes:steel_saw"}}),
        "welding_station": (["PFP", "GMG", "PCP"], {"F": {"item": "createevenmorerecipes:steel_fluid_pipe"}}),
    }
    for mid, (pattern, extra) in recipes.items():
        key = {
            "P": {"tag": "createevenmorerecipes:gated/plates/steel"},
            "G": {"tag": "createevenmorerecipes:gated/gears/steel"},
            "M": {"item": "createevenmorerecipes:industrial_mechanism"},
            "C": {"item": "createevenmorerecipes:steel_casing"},
        }
        key.update(extra)
        write_json(DATA / f"recipe/crafting/revolution/{mid}.json", {
            "type": "minecraft:crafting_shaped",
            "pattern": pattern,
            "key": key,
            "result": {"id": f"createevenmorerecipes:{mid}", "count": 1},
        })

    add_to_tag(DATA / "tags/item/revolution_items.json", rev_items)
    add_to_tag(RES / "data/minecraft/tags/block/mineable/pickaxe.json", pickaxe_blocks)

    lang_p = ASSETS / "lang/en_us.json"
    lang = json.loads(lang_p.read_text())
    for mid, name, summary, cond1, beh1, info in MACHINES:
        lang[f"block.createevenmorerecipes.{mid}"] = name
        lang[f"block.createevenmorerecipes.{mid}.tooltip.summary"] = summary
        lang[f"block.createevenmorerecipes.{mid}.tooltip.condition1"] = cond1
        lang[f"block.createevenmorerecipes.{mid}.tooltip.behaviour1"] = beh1
        lang[f"createevenmorerecipes.info.revolution.{mid}"] = info
    lang["createevenmorerecipes.continuous_caster.mode"] = "Cast Output (0=Ingot, 1=Sheet, 2=Rod)"
    new_lang = json.dumps(lang, indent=2) + "\n"
    if lang_p.read_text() != new_lang:
        lang_p.write_text(new_lang)
    print("Generated R3 Steel Manufacturing assets.")


if __name__ == "__main__":
    main()

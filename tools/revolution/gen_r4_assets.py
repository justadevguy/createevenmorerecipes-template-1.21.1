#!/usr/bin/env python3
"""Deterministic asset, texture, recipe, tag, and lang generator for Industrial Revolution Stage R4 (Steel Power)."""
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
    ("compound_turbine", "Compound Steam Turbine", "Multi-stage axial steam and gas turbine generator.", "When supplied with Steam, Fuel Gas, or Producer Gas", "Generates 64 RPM and 128 SU/RPM per stage while condensing Distilled Water.",
     "Axial turbine generator (64 RPM). Chain up to 4 Turbine Stages behind it for up to 5x SU capacity."),
    ("turbine_stage", "Turbine Stage", "Axial expansion stage for the Compound Steam Turbine.", "When placed behind a Compound Steam Turbine", "Adds +128 SU/RPM capacity to the turbine (max 4 stages).",
     "Chain up to 4 Turbine Stages behind a Compound Steam Turbine to scale its SU output."),
    ("hrsg_boiler", "Waste-Heat Recovery Boiler", "Captures adjacent engine or furnace heat to heat boilers and distill water.", "When placed next to an engine, Blast Furnace, or Kiln", "Provides Heated status above and distills Water into Distilled Water.",
     "Recovers waste heat from Combustion Engines, Gas Turbines, Blast Furnaces, or Rotary Kilns."),
    ("induction_furnace", "Induction Arc Furnace", "High-speed fuel-free smelting powered purely by Rotational Force.", "When supplied with 64+ RPM", "Smelts and blasts items rapidly with zero fuel items.",
     "Electric-induction style kinetic furnace (32 SU/RPM, requires 64+ RPM). Smelts without fuel."),
    ("baghouse", "Baghouse Precipitator", "Scrubs Smokestack and kiln exhaust into Basic Slag and Sulfur.", "When mounted next to a Smokestack, Kiln, or Blast Furnace", "Collects Basic Slag and Sulfur into its extract-only buffer.",
     "Electrostatic precipitator that scrubs Smokestack and kiln exhaust into Basic Slag and Sulfur."),
    ("industrial_plc", "Industrial PLC", "Monitors adjacent tanks and kinetic blocks against a threshold.", "When tank fill or stress exceeds threshold", "Emits a full redstone signal.",
     "Programmable logic controller. Adjust threshold (10-100%%) to trigger redstone alarms or clutches."),
    ("optical_scanner", "Optical Quality Scanner", "Inspects items against a filter and outputs redstone on match.", "When the slotted item matches its filter", "Emits a full redstone signal.",
     "Set a Create filter on the scanner; emits redstone 15 whenever the slotted item matches."),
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
            if "turbine" in mid:
                d.ellipse([3, 3, 12, 12], fill=STEEL_RAMP[0] + (255,), outline=STEEL_RAMP[4] + (255,))
            elif mid == "hrsg_boiler":
                d.rectangle([4, 4, 11, 11], fill=(0xE8, 0x6A, 0x18, 255), outline=STEEL_RAMP[4] + (255,))
            elif mid == "induction_furnace":
                d.ellipse([4, 4, 11, 11], fill=(0x5C, 0xE0, 0xF0, 255), outline=STEEL_RAMP[0] + (255,))
            elif mid == "baghouse":
                for x in (4, 8, 11):
                    d.line([x, 3, x, 12], fill=STEEL_RAMP[4] + (255,))
            else:
                d.rectangle([5, 5, 10, 10], fill=(0x30, 0xC8, 0x70, 255), outline=STEEL_RAMP[4] + (255,))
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

        if mid in ("compound_turbine", "turbine_stage", "induction_furnace"):
            write_json(ASSETS / f"blockstates/{mid}.json", {
                "variants": {
                    "facing=north": {"model": f"createevenmorerecipes:block/{mid}"},
                    "facing=south": {"model": f"createevenmorerecipes:block/{mid}", "y": 180},
                    "facing=west": {"model": f"createevenmorerecipes:block/{mid}", "y": 270},
                    "facing=east": {"model": f"createevenmorerecipes:block/{mid}", "y": 90},
                }
            })
        elif mid == "hrsg_boiler":
            write_json(ASSETS / f"blockstates/{mid}.json", {
                "variants": {
                    "blaze=none": {"model": f"createevenmorerecipes:block/{mid}"},
                    "blaze=smouldering": {"model": f"createevenmorerecipes:block/{mid}"},
                    "blaze=fading": {"model": f"createevenmorerecipes:block/{mid}"},
                    "blaze=kindled": {"model": f"createevenmorerecipes:block/{mid}"},
                    "blaze=seething": {"model": f"createevenmorerecipes:block/{mid}"},
                }
            })
        elif mid in ("industrial_plc", "optical_scanner"):
            write_json(ASSETS / f"blockstates/{mid}.json", {
                "variants": {
                    "powered=false": {"model": f"createevenmorerecipes:block/{mid}"},
                    "powered=true": {"model": f"createevenmorerecipes:block/{mid}"},
                }
            })
        else:
            write_json(ASSETS / f"blockstates/{mid}.json", {
                "variants": {"": {"model": f"createevenmorerecipes:block/{mid}"}}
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
        "compound_turbine": (["PWP", "GMG", "PCP"], {"W": {"item": "createevenmorerecipes:steel_steam_engine"}}),
        "turbine_stage": (["PWP", "GCG", "PWP"], {"W": {"item": "create:propeller"}}),
        "hrsg_boiler": (["PTP", "GMG", "PCP"], {"T": {"item": "createevenmorerecipes:steel_fluid_tank"}}),
        "induction_furnace": (["PFP", "GMG", "PCP"], {"F": {"item": "createevenmorerecipes:friction_heater"}}),
        "baghouse": (["PFP", "GMG", "PCP"], {"F": {"item": "createevenmorerecipes:smokestack"}}),
        "industrial_plc": (["PRP", "GMG", "PCP"], {"R": {"item": "createevenmorerecipes:kinetic_monitor"}}),
        "optical_scanner": (["PLP", "GMG", "PCP"], {"L": {"item": "minecraft:observer"}}),
    }
    for mid, (pattern, extra) in recipes.items():
        key = {
            "P": {"tag": "createevenmorerecipes:gated/plates/steel"},
            "G": {"tag": "createevenmorerecipes:gated/gears/steel"},
            "C": {"item": "createevenmorerecipes:steel_casing"},
        }
        if mid != "turbine_stage":
            key["M"] = {"item": "createevenmorerecipes:industrial_mechanism"}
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
    lang["createevenmorerecipes.industrial_plc.threshold"] = "Trigger Threshold (%%)"
    new_lang = json.dumps(lang, indent=2) + "\n"
    if lang_p.read_text() != new_lang:
        lang_p.write_text(new_lang)
    print("Generated R4 Steel Power assets.")


if __name__ == "__main__":
    main()

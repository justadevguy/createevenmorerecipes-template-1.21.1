#!/usr/bin/env python3
"""Deterministic asset, texture, recipe, tag, and lang generator for Industrial Revolution Stage R1 (Bronze)."""
import json
from pathlib import Path
from PIL import Image, ImageDraw

ROOT = Path(__file__).resolve().parents[2]
RES = ROOT / "src/main/resources"
ASSETS = RES / "assets/createevenmorerecipes"
DATA = RES / "data/createevenmorerecipes"

BRONZE_RAMP = [
    (0x5D, 0x33, 0x0F),
    (0x75, 0x41, 0x12),
    (0xA4, 0x59, 0x16),
    (0xD6, 0x94, 0x5A),
    (0xD5, 0xB0, 0x8F),
]

MACHINES = [
    ("cone_crusher", "Cone Crusher", "Processes crushing and milling recipes in bulk.", "When supplied with Rotational Force", "Crushes up to 4 items per cycle based on fineness setting.",
     "Top-fed continuous bulk crusher. Processes Create crushing and milling recipes in bulk without Crushing Wheel spacing."),
    ("vibratory_classifier", "Vibratory Classifier", "Sorts mixed item streams into three output lanes.", "When supplied with Rotational Force", "Splits ores, dusts/grits, and other items into separate output slots.",
     "Shaking multi-deck screen that separates mixed items into Ores/Raw, Dusts/Grits, and Other lanes."),
    ("indexing_table", "Rotary Indexing Table", "Four-station turntable for compact multi-step assembly.", "When supplied with Rotational Force", "Rotates items 90 degrees per cycle past adjacent Deployers, Spouts, or Presses.",
     "Steps up to 4 items around its quadrants so adjacent machines can process them in sequence."),
    ("rolling_mill", "Rolling Mill", "Continuously rolls ingots into sheets and plates.", "When supplied with Coolant", "Doubles rolling speed while consuming 1 mB of Coolant per operation.",
     "Continuous sheet and plate roller using pressing recipes. Accepts Coolant to double throughput."),
    ("economizer", "Economizer", "Preheats feedwater using waste exhaust heat.", "When placed next to a Smokestack or Heat Exchanger", "Converts Water into Distilled Water with zero extra fuel.",
     "Recovers waste heat from adjacent Smokestacks, Heat Exchangers, or burners to distill incoming Water."),
    ("steam_condenser", "Steam Condenser", "Condenses steam and hot vapor back into Distilled Water.", "When supplied with steam or vapor", "Recovers Distilled Water into its extract-only output tank.",
     "Captures steam and vapor to recover clean Distilled Water for boilers and chemical lines."),
    ("batch_counter", "Mechanical Batch Counter", "Counts exact item batches before pulsing redstone.", "When the configured batch count passes through", "Emits a 10-tick redstone pulse and resets the counter.",
     "Inline batch counter (1-64 items). Emits a redstone pulse each time the target batch size passes through."),
]


def make_machine_textures(mid: str, idx: int) -> None:
    out = ASSETS / "textures/block/revolution"
    out.mkdir(parents=True, exist_ok=True)
    for face in ("top", "side", "bottom"):
        img = Image.new("RGBA", (16, 16), BRONZE_RAMP[1 if face != "top" else 2] + (255,))
        d = ImageDraw.Draw(img)
        d.rectangle([0, 0, 15, 15], outline=BRONZE_RAMP[0] + (255,))
        d.rectangle([1, 1, 14, 14], outline=BRONZE_RAMP[3] + (255,))
        # Distinct motif per machine
        if face == "top":
            if mid == "cone_crusher":
                d.ellipse([3, 3, 12, 12], fill=BRONZE_RAMP[0] + (255,), outline=BRONZE_RAMP[4] + (255,))
                d.ellipse([6, 6, 9, 9], fill=BRONZE_RAMP[3] + (255,))
            elif mid == "vibratory_classifier":
                for y in (4, 7, 10):
                    d.line([3, y, 12, y], fill=BRONZE_RAMP[4] + (255,))
            elif mid == "indexing_table":
                for cx, cy in ((4, 4), (11, 4), (4, 11), (11, 11)):
                    d.rectangle([cx - 1, cy - 1, cx + 1, cy + 1], fill=BRONZE_RAMP[4] + (255,))
            elif mid == "rolling_mill":
                d.rectangle([3, 4, 12, 6], fill=BRONZE_RAMP[4] + (255,))
                d.rectangle([3, 9, 12, 11], fill=BRONZE_RAMP[4] + (255,))
            elif mid == "economizer":
                for y in (4, 8, 11):
                    d.line([3, y, 12, y], fill=(0xD6, 0x60, 0x20, 255))
            elif mid == "steam_condenser":
                d.rectangle([4, 4, 11, 11], fill=(0x4A, 0x86, 0xC8, 255), outline=BRONZE_RAMP[4] + (255,))
            else:
                d.rectangle([5, 5, 10, 10], fill=(0xC8, 0x30, 0x30, 255), outline=BRONZE_RAMP[4] + (255,))
        elif face == "side":
            d.rectangle([3, 4, 12, 11], fill=BRONZE_RAMP[2] + (255,), outline=BRONZE_RAMP[0] + (255,))
            d.point((4 + (idx % 6), 7), fill=BRONZE_RAMP[4] + (255,))
        img.save(out / f"{mid}_{face}.png")


def write_json(path: Path, data: dict) -> None:
    path.parent.mkdir(parents=True, exist_ok=True)
    path.write_text(json.dumps(data, indent=2) + "\n")


def add_to_tag(path: Path, entries: list[str]) -> None:
    data = json.loads(path.read_text()) if path.exists() else {"replace": False, "values": []}
    for e in entries:
        if e not in data["values"]:
            data["values"].append(e)
    path.write_text(json.dumps(data, indent=2) + "\n")


def main() -> None:
    rev_items = []
    pickaxe_blocks = []

    for idx, (mid, name, summary, cond1, beh1, info) in enumerate(MACHINES):
        make_machine_textures(mid, idx)

        # Block model & item model
        write_json(ASSETS / f"models/block/{mid}.json", {
            "parent": "minecraft:block/cube_bottom_top",
            "textures": {
                "top": f"createevenmorerecipes:block/revolution/{mid}_top",
                "side": f"createevenmorerecipes:block/revolution/{mid}_side",
                "bottom": f"createevenmorerecipes:block/revolution/{mid}_bottom",
            },
        })
        write_json(ASSETS / f"models/item/{mid}.json", {
            "parent": f"createevenmorerecipes:block/{mid}"
        })

        # Blockstate
        if mid in ("cone_crusher", "vibratory_classifier", "rolling_mill"):
            write_json(ASSETS / f"blockstates/{mid}.json", {
                "variants": {
                    "facing=north": {"model": f"createevenmorerecipes:block/{mid}"},
                    "facing=south": {"model": f"createevenmorerecipes:block/{mid}", "y": 180},
                    "facing=west": {"model": f"createevenmorerecipes:block/{mid}", "y": 270},
                    "facing=east": {"model": f"createevenmorerecipes:block/{mid}", "y": 90},
                }
            })
        elif mid == "batch_counter":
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

        # Loot table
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

    # Recipes (all Thermal-gated + Bronze Bushing + gated/plates/bronze)
    recipes = {
        "cone_crusher": (["PWP", "UMU", "PCP"], {"W": {"item": "create:crushing_wheel"}}),
        "vibratory_classifier": (["PFP", "UMU", "PCP"], {"F": {"item": "create:brass_funnel"}}),
        "indexing_table": (["PTP", "UMU", "PCP"], {"T": {"item": "create:turntable"}}),
        "rolling_mill": (["PSP", "UMU", "PCP"], {"S": {"item": "create:shaft"}}),
        "economizer": (["PBP", "UMU", "PCP"], {"B": {"item": "create:fluid_pipe"}}),
        "steam_condenser": (["PTP", "UMU", "PCP"], {"T": {"item": "create:fluid_tank"}}),
        "batch_counter": (["PRP", "UMU", "PCP"], {"R": {"item": "minecraft:comparator"}}),
    }
    for mid, (pattern, extra) in recipes.items():
        key = {
            "P": {"tag": "createevenmorerecipes:gated/plates/bronze"},
            "U": {"item": "createevenmorerecipes:bronze_bushing"},
            "M": {"item": "createevenmorerecipes:thermal_mechanism"},
            "C": {"item": "createevenmorerecipes:bronze_casing"},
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
    lang["createevenmorerecipes.cone_crusher.fineness"] = "Fineness (1=Coarse, 2=Standard, 3=Fine)"
    lang["createevenmorerecipes.batch_counter.target"] = "Batch Target"
    new_lang = json.dumps(lang, indent=2) + "\n"
    if lang_p.read_text() != new_lang:
        lang_p.write_text(new_lang)
    print("Generated R1 Bronze assets.")


if __name__ == "__main__":
    main()

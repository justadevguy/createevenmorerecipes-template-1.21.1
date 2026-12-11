#!/usr/bin/env python3
"""Deterministic asset, texture, recipe, tag, and lang generator for Industrial Revolution Stage R2 (Cast Iron)."""
import json
from pathlib import Path
from PIL import Image, ImageDraw

ROOT = Path(__file__).resolve().parents[2]
RES = ROOT / "src/main/resources"
ASSETS = RES / "assets/createevenmorerecipes"
DATA = RES / "data/createevenmorerecipes"

CAST_IRON_RAMP = [
    (0x1E, 0x1F, 0x22),
    (0x3B, 0x3D, 0x42),
    (0x55, 0x58, 0x5E),
    (0x7A, 0x7E, 0x86),
]

MACHINES = [
    ("rotary_kiln", "Rotary Kiln", "Continuous inclined tube furnace for bulk smelting and calcining.", "When heated from below with Rotational Force", "Smelts and blasts items continuously; add up to 2 Kiln Drums in front for +50%% speed each.",
     "Continuous Cast Iron rotary furnace. Place up to 2 Rotary Kiln Drums in front of it for faster throughput."),
    ("rotary_kiln_drum", "Rotary Kiln Drum", "Extension drum for the Rotary Kiln.", "When placed in front of a Rotary Kiln", "Increases Rotary Kiln throughput by +50%% per drum (max 2).",
     "Extension segment for the Rotary Kiln. Up to 2 drums can be chained in front of the kiln."),
    ("ball_mill", "Ball Mill", "Rotating drum mill loaded with grinding balls.", "When loaded with Cast Iron or Steel Grinding Balls", "Grinds crushing and milling recipes at 1.5x or 2.0x speed while wearing media.",
     "High-throughput drum mill. Requires Cast Iron Grinding Balls (1.5x) or Steel Grinding Balls (2.0x)."),
    ("filter_press", "Filter Press", "Pressurizes wet feeds to extract pressed items and water filtrate.", "When supplied with Rotational Force", "Processes pressing recipes and recovers 25 mB of Water per cycle.",
     "Squeezes pressing recipes while recovering 25 mB of clean water filtrate per operation."),
    ("hydraulic_hammer", "Hydraulic Drop Hammer", "Fluid-assisted heavy forge for bulk pressing.", "When supplied with hydraulic fluid", "Processes up to 4 items per strike at 1.75x speed.",
     "Heavy Cast Iron drop hammer. Supply Water or Oil to pressurize it for 4x batch strikes."),
    ("parts_tumbler", "Parts Tumbler", "Tumbles sand and stone to recover Casting Sand and Basic Slag.", "When supplied with Rotational Force", "Tumbles Sand into Casting Sand and Gravel/Cobblestone into Basic Slag.",
     "Rotary tumbling barrel that refines Sand into Casting Sand and Gravel/Cobblestone into Basic Slag."),
    ("producer_gasifier", "Producer Gasifier", "Gasifies coal or charcoal with water into Producer Gas.", "When heated from below", "Converts 1 Coal/Charcoal + 100 mB Water into 250 mB Producer Gas.",
     "Cast Iron gasifier that turns Coal/Charcoal and Water into flammable Producer Gas when heated."),
    ("cam_sequencer", "Cam Sequencer", "Shaft-driven programmable mechanical cycle timer.", "When supplied with Rotational Force", "Steps through a 16-step cycle and powers redstone during its configured duty window.",
     "16-step rotating cam timer. Adjust the duty window (1-15) to synchronize belts, clutches, and burners."),
]


def make_textures(mid: str, idx: int) -> None:
    out = ASSETS / "textures/block/revolution"
    out.mkdir(parents=True, exist_ok=True)
    for face in ("top", "side", "bottom"):
        img = Image.new("RGBA", (16, 16), CAST_IRON_RAMP[1 if face != "top" else 2] + (255,))
        d = ImageDraw.Draw(img)
        d.rectangle([0, 0, 15, 15], outline=CAST_IRON_RAMP[0] + (255,))
        d.rectangle([1, 1, 14, 14], outline=CAST_IRON_RAMP[3] + (255,))
        if face == "top":
            if "kiln" in mid:
                d.ellipse([3, 3, 12, 12], fill=(0xD8, 0x5A, 0x18, 255), outline=CAST_IRON_RAMP[0] + (255,))
            elif mid == "ball_mill":
                d.ellipse([4, 4, 11, 11], fill=CAST_IRON_RAMP[0] + (255,), outline=CAST_IRON_RAMP[3] + (255,))
            elif mid == "producer_gasifier":
                d.rectangle([4, 4, 11, 11], fill=(0xD4, 0xC8, 0xA8, 255), outline=CAST_IRON_RAMP[0] + (255,))
            elif mid == "cam_sequencer":
                d.rectangle([5, 5, 10, 10], fill=(0xC8, 0x30, 0x30, 255), outline=CAST_IRON_RAMP[3] + (255,))
            else:
                d.rectangle([4, 4, 11, 11], fill=CAST_IRON_RAMP[3] + (255,), outline=CAST_IRON_RAMP[0] + (255,))
        elif face == "side":
            d.rectangle([3, 4, 12, 11], fill=CAST_IRON_RAMP[2] + (255,), outline=CAST_IRON_RAMP[0] + (255,))
            d.point((4 + (idx % 6), 7), fill=CAST_IRON_RAMP[3] + (255,))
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

        if mid == "cam_sequencer":
            variants = {}
            for f, y in (("north", 0), ("south", 180), ("west", 270), ("east", 90)):
                for p in ("false", "true"):
                    v = {"model": f"createevenmorerecipes:block/{mid}"}
                    if y:
                        v["y"] = y
                    variants[f"facing={f},powered={p}"] = v
            write_json(ASSETS / f"blockstates/{mid}.json", {"variants": variants})
        elif mid != "producer_gasifier":
            write_json(ASSETS / f"blockstates/{mid}.json", {
                "variants": {
                    "facing=north": {"model": f"createevenmorerecipes:block/{mid}"},
                    "facing=south": {"model": f"createevenmorerecipes:block/{mid}", "y": 180},
                    "facing=west": {"model": f"createevenmorerecipes:block/{mid}", "y": 270},
                    "facing=east": {"model": f"createevenmorerecipes:block/{mid}", "y": 90},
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
        "rotary_kiln": (["PFP", "GMG", "PCP"], {"F": {"item": "createevenmorerecipes:firebricks"}}),
        "rotary_kiln_drum": (["PFP", "FCF", "PFP"], {"F": {"item": "createevenmorerecipes:firebricks"}}),
        "ball_mill": (["PBP", "GMG", "PCP"], {"B": {"item": "createevenmorerecipes:cast_iron_balls"}}),
        "filter_press": (["PTP", "GMG", "PCP"], {"T": {"item": "createevenmorerecipes:cast_iron_fluid_tank"}}),
        "hydraulic_hammer": (["PHP", "GMG", "PCP"], {"H": {"item": "create:mechanical_press"}}),
        "parts_tumbler": (["PBP", "GMG", "PCP"], {"B": {"item": "minecraft:barrel"}}),
        "producer_gasifier": (["PFP", "GMG", "PCP"], {"F": {"item": "createevenmorerecipes:cast_iron_fluid_pipe"}}),
        "cam_sequencer": (["PRP", "GMG", "PCP"], {"R": {"item": "minecraft:repeater"}}),
    }
    for mid, (pattern, extra) in recipes.items():
        key = {
            "P": {"tag": "createevenmorerecipes:gated/plates/cast_iron"},
            "C": {"item": "createevenmorerecipes:cast_iron_casing"},
        }
        if mid != "rotary_kiln_drum":
            key["G"] = {"tag": "createevenmorerecipes:gated/gears/cast_iron"}
            key["M"] = {"item": "createevenmorerecipes:casting_mechanism"}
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
    lang["createevenmorerecipes.cam_sequencer.duty"] = "Active Window (steps / 16)"
    new_lang = json.dumps(lang, indent=2) + "\n"
    if lang_p.read_text() != new_lang:
        lang_p.write_text(new_lang)
    print("Generated R2 Cast Iron assets.")


if __name__ == "__main__":
    main()

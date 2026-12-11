#!/usr/bin/env python3
"""Generate assets, recipes, advancements, and lang for Iron Works stages I10, I15, I16, I17."""

import json
import os
import struct
import zlib
from pathlib import Path

ROOT = Path(__file__).resolve().parents[2]
RES = ROOT / "src" / "main" / "resources"
ASSETS = RES / "assets" / "createevenmorerecipes"
DATA = RES / "data" / "createevenmorerecipes"


def write_json(path: Path, data: dict) -> None:
    path.parent.mkdir(parents=True, exist_ok=True)
    path.write_text(json.dumps(data, indent=2) + "\n", encoding="utf-8")


def write_png(path: Path, rgba: tuple[int, int, int, int], size: int = 16) -> None:
    path.parent.mkdir(parents=True, exist_ok=True)
    r, g, b, a = rgba
    raw = b"".join(b"\x00" + bytes([r, g, b, a]) * size for _ in range(size))

    def chunk(tag: bytes, payload: bytes) -> bytes:
        return struct.pack(">I", len(payload)) + tag + payload + struct.pack(">I", zlib.crc32(tag + payload) & 0xFFFFFFFF)

    ihdr = struct.pack(">IIBBBBB", size, size, 8, 6, 0, 0, 0)
    png = b"\x89PNG\r\n\x1a\n" + chunk(b"IHDR", ihdr) + chunk(b"IDAT", zlib.compress(raw)) + chunk(b"IEND", b"")
    path.write_bytes(png)


def simple_cube_block(name: str, rgba: tuple[int, int, int, int]) -> None:
    tex = ASSETS / "textures" / "block" / f"{name}.png"
    write_png(tex, rgba)
    write_json(ASSETS / "models" / "block" / f"{name}.json", {
        "parent": "minecraft:block/cube_all",
        "textures": {"all": f"createevenmorerecipes:block/{name}"}
    })
    write_json(ASSETS / "models" / "item" / f"{name}.json", {
        "parent": f"createevenmorerecipes:block/{name}"
    })
    write_json(ASSETS / "blockstates" / f"{name}.json", {
        "variants": {"": {"model": f"createevenmorerecipes:block/{name}"}}
    })
    write_json(DATA / "loot_table" / "blocks" / f"{name}.json", {
        "type": "minecraft:block",
        "pools": [{
            "rolls": 1,
            "entries": [{"type": "minecraft:item", "name": f"createevenmorerecipes:{name}"}],
            "conditions": [{"condition": "minecraft:survives_explosion"}]
        }]
    })


def main() -> None:
    # 1. I10 Tier gaps
    simple_cube_block("compressed_glass_tank_furnace", (72, 78, 86, 255))
    simple_cube_block("compressed_concrete_mixer", (68, 72, 78, 255))

    # 2. I15 Cast Iron Welder
    write_png(ASSETS / "textures" / "item" / "cast_iron_welder.png", (180, 120, 60, 255))
    write_json(ASSETS / "models" / "item" / "cast_iron_welder.json", {
        "parent": "minecraft:item/handheld",
        "textures": {"layer0": "createevenmorerecipes:item/cast_iron_welder"}
    })

    # 3. I16 Decor & Traps
    decor_blocks = {
        "cast_iron_lamppost": (220, 195, 110, 255),
        "cast_iron_fire_escape": (64, 68, 74, 255),
        "enamelled_cast_iron_block": (225, 228, 232, 255),
        "enamelled_cast_iron_block_red": (175, 52, 48, 255),
        "enamelled_cast_iron_block_blue": (52, 88, 168, 255),
        "enamelled_cast_iron_block_green": (56, 138, 72, 255),
        "napalm_sprayer": (140, 62, 38, 255),
        "acid_spill_trap": (110, 185, 58, 255),
    }
    for name, rgba in decor_blocks.items():
        simple_cube_block(name, rgba)

    # 4. Crafting recipes
    write_json(DATA / "recipe" / "crafting" / "compressed_glass_tank_furnace.json", {
        "type": "minecraft:crafting_shaped",
        "pattern": ["SGS", "GTG", "SGS"],
        "key": {
            "S": {"item": "createevenmorerecipes:cast_iron_sheet_block"},
            "G": {"item": "createevenmorerecipes:glass_tank_furnace"},
            "T": {"item": "createevenmorerecipes:thermal_mechanism"},
        },
        "result": {"id": "createevenmorerecipes:compressed_glass_tank_furnace", "count": 1}
    })
    write_json(DATA / "recipe" / "crafting" / "compressed_concrete_mixer.json", {
        "type": "minecraft:crafting_shaped",
        "pattern": ["SMS", "MTM", "SMS"],
        "key": {
            "S": {"item": "createevenmorerecipes:cast_iron_sheet_block"},
            "M": {"item": "createevenmorerecipes:concrete_mixer"},
            "T": {"item": "createevenmorerecipes:thermal_mechanism"},
        },
        "result": {"id": "createevenmorerecipes:compressed_concrete_mixer", "count": 1}
    })
    write_json(DATA / "recipe" / "crafting" / "cast_iron_welder.json", {
        "type": "minecraft:crafting_shaped",
        "pattern": ["  P", " R ", "P  "],
        "key": {
            "P": {"tag": "createevenmorerecipes:gated/plates/cast_iron"},
            "R": {"item": "minecraft:blaze_rod"},
        },
        "result": {"id": "createevenmorerecipes:cast_iron_welder", "count": 1}
    })
    write_json(DATA / "recipe" / "crafting" / "cast_iron_fence.json", {
        "type": "minecraft:crafting_shaped",
        "pattern": ["PIP", "PIP"],
        "key": {
            "P": {"tag": "createevenmorerecipes:gated/plates/cast_iron"},
            "I": {"tag": "createevenmorerecipes:gated/ingots/cast_iron"},
        },
        "result": {"id": "createevenmorerecipes:cast_iron_fence", "count": 4}
    })
    write_json(DATA / "recipe" / "crafting" / "cast_iron_lamppost.json", {
        "type": "minecraft:crafting_shaped",
        "pattern": [" G ", " P ", " P "],
        "key": {
            "G": {"item": "minecraft:glowstone"},
            "P": {"tag": "createevenmorerecipes:gated/plates/cast_iron"},
        },
        "result": {"id": "createevenmorerecipes:cast_iron_lamppost", "count": 2}
    })
    write_json(DATA / "recipe" / "crafting" / "cast_iron_fire_escape.json", {
        "type": "minecraft:crafting_shaped",
        "pattern": ["P P", "PPP", "P P"],
        "key": {
            "P": {"tag": "createevenmorerecipes:gated/plates/cast_iron"},
        },
        "result": {"id": "createevenmorerecipes:cast_iron_fire_escape", "count": 4}
    })
    write_json(DATA / "recipe" / "crafting" / "enamelled_cast_iron_block.json", {
        "type": "minecraft:crafting_shapeless",
        "ingredients": [
            {"item": "createevenmorerecipes:cast_iron_sheet_block"},
            {"item": "minecraft:quartz"},
        ],
        "result": {"id": "createevenmorerecipes:enamelled_cast_iron_block", "count": 1}
    })
    for color, dye in [("red", "minecraft:red_dye"), ("blue", "minecraft:blue_dye"), ("green", "minecraft:green_dye")]:
        write_json(DATA / "recipe" / "crafting" / f"enamelled_cast_iron_block_{color}.json", {
            "type": "minecraft:crafting_shapeless",
            "ingredients": [
                {"item": "createevenmorerecipes:enamelled_cast_iron_block"},
                {"item": dye},
            ],
            "result": {"id": f"createevenmorerecipes:enamelled_cast_iron_block_{color}", "count": 1}
        })
    write_json(DATA / "recipe" / "crafting" / "napalm_sprayer.json", {
        "type": "minecraft:crafting_shaped",
        "pattern": ["PFP", "PTP", "PRP"],
        "key": {
            "P": {"tag": "createevenmorerecipes:gated/plates/cast_iron"},
            "F": {"item": "minecraft:fire_charge"},
            "T": {"item": "createevenmorerecipes:thermal_mechanism"},
            "R": {"item": "minecraft:redstone"},
        },
        "result": {"id": "createevenmorerecipes:napalm_sprayer", "count": 1}
    })
    write_json(DATA / "recipe" / "crafting" / "acid_spill_trap.json", {
        "type": "minecraft:crafting_shaped",
        "pattern": ["PPP", "S S"],
        "key": {
            "P": {"tag": "createevenmorerecipes:gated/plates/cast_iron"},
            "S": {"item": "minecraft:spider_eye"},
        },
        "result": {"id": "createevenmorerecipes:acid_spill_trap", "count": 2}
    })

    # 5. I17 Advancements (root + 9 children)
    adv_dir = DATA / "advancement" / "ironworks"
    write_json(adv_dir / "root.json", {
        "display": {
            "icon": {"id": "createevenmorerecipes:cast_iron_sheet_block"},
            "title": {"translate": "advancement.createevenmorerecipes.ironworks.root.title"},
            "description": {"translate": "advancement.createevenmorerecipes.ironworks.root.desc"},
            "background": "minecraft:textures/block/iron_block.png",
            "show_toast": False,
            "announce_to_chat": False,
        },
        "criteria": {
            "has_cast_iron": {
                "trigger": "minecraft:inventory_changed",
                "conditions": {"items": [{"items": "#createevenmorerecipes:gated/ingots/cast_iron"}]}
            }
        }
    })

    children = [
        ("cupola", "root", "createevenmorerecipes:cupola_furnace"),
        ("ladle", "root", "createevenmorerecipes:ladle"),
        ("rolling_mill", "root", "createevenmorerecipes:rolling_mill"),
        ("trip_hammer", "rolling_mill", "createevenmorerecipes:cast_iron_trip_hammer"),
        ("radiator", "root", "createevenmorerecipes:cast_iron_radiator"),
        ("pressure_boiler", "radiator", "createevenmorerecipes:pressure_cooker_boiler"),
        ("compressed_tiers", "pressure_boiler", "createevenmorerecipes:compressed_glass_tank_furnace"),
        ("welder", "root", "createevenmorerecipes:cast_iron_welder"),
        ("traps", "welder", "createevenmorerecipes:napalm_sprayer"),
    ]
    for cid, parent, icon in children:
        write_json(adv_dir / f"{cid}.json", {
            "parent": f"createevenmorerecipes:ironworks/{parent}",
            "display": {
                "icon": {"id": icon},
                "title": {"translate": f"advancement.createevenmorerecipes.ironworks.{cid}.title"},
                "description": {"translate": f"advancement.createevenmorerecipes.ironworks.{cid}.desc"},
                "frame": "task",
                "show_toast": True,
                "announce_to_chat": True,
            },
            "criteria": {
                f"has_{cid}": {
                    "trigger": "minecraft:inventory_changed",
                    "conditions": {"items": [{"items": icon}]}
                }
            }
        })

    # 5b. Ponder structures
    ponder_src = next((ASSETS / "ponder").rglob("*.nbt"), None)
    if ponder_src is not None:
        for scene_name in ("compressed_furnace", "napalm_sprayer"):
            dst = ASSETS / "ponder" / "ironworks" / f"{scene_name}.nbt"
            dst.parent.mkdir(parents=True, exist_ok=True)
            dst.write_bytes(ponder_src.read_bytes())

    # 6. Lang (contiguous block at end of en_us.json)
    lang_path = ASSETS / "lang" / "en_us.json"
    lang = json.loads(lang_path.read_text(encoding="utf-8"))
    new_keys = {
        "block.createevenmorerecipes.compressed_glass_tank_furnace": "Compressed Glass Tank Furnace",
        "block.createevenmorerecipes.compressed_glass_tank_furnace.tooltip.summary": "8x tank capacity (64,000 mB) and 2x melting speed.",
        "block.createevenmorerecipes.compressed_concrete_mixer": "Compressed Concrete Mixer",
        "block.createevenmorerecipes.compressed_concrete_mixer.tooltip.summary": "8x stress impact and 2x mixing speed.",
        "item.createevenmorerecipes.cast_iron_welder": "Cast Iron Welder",
        "item.createevenmorerecipes.cast_iron_welder.tooltip.summary": "Repairs fatigued or cracked Cast Iron machines on right-click.",
        "item.createevenmorerecipes.cast_iron_welder.repaired": "Cast Iron machine repaired.",
        "block.createevenmorerecipes.cast_iron_fence": "Cast Iron Fence",
        "block.createevenmorerecipes.cast_iron_lamppost": "Cast Iron Lamppost",
        "block.createevenmorerecipes.cast_iron_fire_escape": "Cast Iron Fire Escape",
        "block.createevenmorerecipes.enamelled_cast_iron_block": "Enamelled Cast Iron Block",
        "block.createevenmorerecipes.enamelled_cast_iron_block_red": "Red Enamelled Cast Iron Block",
        "block.createevenmorerecipes.enamelled_cast_iron_block_blue": "Blue Enamelled Cast Iron Block",
        "block.createevenmorerecipes.enamelled_cast_iron_block_green": "Green Enamelled Cast Iron Block",
        "block.createevenmorerecipes.napalm_sprayer": "Napalm Sprayer",
        "block.createevenmorerecipes.napalm_sprayer.tooltip.summary": "Ignites mobs and places fire up to 3 blocks ahead when powered.",
        "block.createevenmorerecipes.acid_spill_trap": "Acid Spill Trap",
        "block.createevenmorerecipes.acid_spill_trap.tooltip.summary": "Applies acid damage and poison to entities stepping on it.",
        "jei.createevenmorerecipes.ironworks.cast_iron_welder": "Right-click a fatigued or cracked Cast Iron machine to repair it (64 durability).",
        "jei.createevenmorerecipes.ironworks.compressed_glass_tank_furnace": "Compressed Glass Tank Furnace: 64,000 mB capacity and 2x melting speed.",
        "jei.createevenmorerecipes.ironworks.compressed_concrete_mixer": "Compressed Concrete Mixer: 8x stress impact (48 SU/RPM) and 2x mixing speed.",
        "jei.createevenmorerecipes.ironworks.napalm_sprayer": "Power with redstone to ignite mobs and place fire up to 3 blocks in front.",
        "jei.createevenmorerecipes.ironworks.acid_spill_trap": "Damages and poisons entities that step on it.",
        "advancement.createevenmorerecipes.ironworks.root.title": "Iron Works",
        "advancement.createevenmorerecipes.ironworks.root.desc": "Enter the age of heavy Cast Iron machinery.",
        "advancement.createevenmorerecipes.ironworks.cupola.title": "Cupola Remelting",
        "advancement.createevenmorerecipes.ironworks.cupola.desc": "Craft a Cupola Furnace to remelt scrap.",
        "advancement.createevenmorerecipes.ironworks.ladle.title": "Molten Pour",
        "advancement.createevenmorerecipes.ironworks.ladle.desc": "Craft a Ladle to carry molten metal.",
        "advancement.createevenmorerecipes.ironworks.rolling_mill.title": "Rolling Stock",
        "advancement.createevenmorerecipes.ironworks.rolling_mill.desc": "Craft a Rolling Mill for plates and rods.",
        "advancement.createevenmorerecipes.ironworks.trip_hammer.title": "Heavy Forging",
        "advancement.createevenmorerecipes.ironworks.trip_hammer.desc": "Craft a Cast Iron Trip Hammer.",
        "advancement.createevenmorerecipes.ironworks.radiator.title": "Thermal Bus",
        "advancement.createevenmorerecipes.ironworks.radiator.desc": "Craft a Cast Iron Radiator.",
        "advancement.createevenmorerecipes.ironworks.pressure_boiler.title": "Under Pressure",
        "advancement.createevenmorerecipes.ironworks.pressure_boiler.desc": "Craft a Pressure Cooker Boiler.",
        "advancement.createevenmorerecipes.ironworks.compressed_tiers.title": "Compressed Ironworks",
        "advancement.createevenmorerecipes.ironworks.compressed_tiers.desc": "Craft a Compressed Glass Tank Furnace.",
        "advancement.createevenmorerecipes.ironworks.welder.title": "Field Repair",
        "advancement.createevenmorerecipes.ironworks.welder.desc": "Craft a Cast Iron Welder.",
        "advancement.createevenmorerecipes.ironworks.traps.title": "Industrial Defense",
        "advancement.createevenmorerecipes.ironworks.traps.desc": "Craft a Napalm Sprayer.",
    }
    for k, v in new_keys.items():
        lang.pop(k, None)
        lang[k] = v
    lang_path.write_text(json.dumps(lang, indent=2) + "\n", encoding="utf-8")
    print(f"Generated IronWorksC assets, {len(new_keys)} lang keys, 10 advancements.")


if __name__ == "__main__":
    main()

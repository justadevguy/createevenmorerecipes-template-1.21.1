#!/usr/bin/env python3
"""Generate textures, models, blockstates, loot tables, crafting recipes, advancements, and lang for Steel Works."""
import json
from pathlib import Path
from PIL import Image, ImageDraw

ROOT = Path(__file__).resolve().parents[2]
MOD = "createevenmorerecipes"
ASSETS = ROOT / "src/main/resources/assets" / MOD
DATA = ROOT / "src/main/resources/data" / MOD
LANG_PATH = ASSETS / "lang/en_us.json"

# (id, display_name, base_rgb, accent_rgb, is_item_only, has_facing, tooltip)
ENTRIES = [
    # S1: Pressure & Heat Treatment
    ("steel_pressure_vessel", "Steel Pressure Vessel", (0x78, 0x82, 0x8E), (0xC0, 0xCA, 0xD4), False, True, "Stores high-pressure fluids and gases safely."),
    ("heat_treatment_furnace", "Heat Treatment Furnace", (0x5A, 0x62, 0x6E), (0xE0, 0x70, 0x30), False, True, "Heats and quenches steel parts into Tempered grade."),
    ("annealing_oven", "Annealing Oven", (0x68, 0x70, 0x7A), (0xD8, 0x88, 0x40), False, True, "Stress-relieves hardened steel assemblies."),
    # S2: Power & Pneumatics
    ("fuel_cell_stack", "Fuel Cell Stack", (0x80, 0x8A, 0x96), (0x40, 0xB8, 0xD8), False, True, "Converts Hydrogen and Oxygen into rotational SU and Water."),
    ("hydrogen_boiler", "Hydrogen Boiler", (0x70, 0x78, 0x84), (0x60, 0xC8, 0xE8), False, True, "Burns Dry Hydrogen to generate high-pressure Steam."),
    ("steam_accumulator", "Steam Accumulator", (0x74, 0x7C, 0x88), (0xD0, 0xD8, 0xE0), False, True, "Buffers rotational SU and Steam output."),
    ("compressed_air_receiver", "Compressed Air Receiver", (0x6C, 0x76, 0x82), (0x90, 0xC0, 0xE0), False, True, "Stores compressed air for pneumatic machinery."),
    ("pneumatic_drill_rig", "Pneumatic Drill Rig", (0x62, 0x6A, 0x76), (0xE0, 0xB0, 0x40), False, True, "High-speed pneumatic block breaker."),
    # S3: Hydraulics & Fire/Safety
    ("hydraulic_press", "Hydraulic Press", (0x60, 0x68, 0x74), (0xC8, 0x90, 0x30), False, True, "Gear Oil actuated heavy-duty metal press."),
    ("hydraulic_lift", "Hydraulic Lift", (0x6E, 0x76, 0x82), (0xC8, 0x90, 0x30), False, True, "Fluid-powered vertical industrial platform."),
    ("fire_suppression_sprinkler", "Fire Suppression Sprinkler", (0x88, 0x92, 0x9E), (0xD8, 0x40, 0x40), False, True, "Automatically extinguishes nearby fires."),
    ("foam_cannon", "Foam Cannon", (0x78, 0x82, 0x8E), (0xE8, 0xE8, 0xF0), False, True, "Redstone-triggered area-denial foam projector."),
    ("fractionating_tray", "Fractionating Tray", (0x7C, 0x86, 0x92), (0xB0, 0xB8, 0xC4), False, True, "Early steel distillation column tray."),
    # S4: Tier Gaps & Logistics
    ("compressed_steam_cracker", "Compressed Steam Cracker", (0x50, 0x58, 0x64), (0xE0, 0x80, 0x30), False, True, "High-throughput compressed steam cracker."),
    ("compressed_hydrotreater", "Compressed Hydrotreater", (0x50, 0x58, 0x64), (0x40, 0xA0, 0xD8), False, True, "High-throughput compressed hydrotreater."),
    ("compressed_gas_turbine", "Compressed Gas Turbine", (0x50, 0x58, 0x64), (0xD8, 0xB0, 0x40), False, True, "High-throughput compressed gas turbine."),
    ("compressed_prilling_tower", "Compressed Prilling Tower", (0x50, 0x58, 0x64), (0xB0, 0xD8, 0xA0), False, True, "High-throughput compressed prilling tower."),
    ("steel_pipe_bridge", "Steel Pipe Bridge", (0x78, 0x82, 0x8E), (0xA8, 0xB4, 0xC0), False, True, "Long-span corrosion-proof steel fluid pipe."),
    ("blast_hatch", "Blast Hatch", (0x58, 0x60, 0x6C), (0xD8, 0xA8, 0x30), False, False, "Reinforced steel airlock hatch; toggle with right-click or redstone."),
    ("steel_winch", "Steel Winch", (0x64, 0x6C, 0x78), (0x90, 0x98, 0xA4), False, True, "Heavy-duty steel winch for cables and hoists."),
    ("steel_cable", "Steel Cable", (0x58, 0x60, 0x6C), (0x88, 0x90, 0x9C), False, False, "High-tensile braided steel cable."),
    ("electroplating_bath", "Electroplating Bath", (0x6C, 0x76, 0x82), (0x50, 0xC0, 0xD8), False, True, "Applies corrosion-resistant metal finishes."),
    ("hot_rolling_line", "Hot Rolling Line", (0x64, 0x6C, 0x78), (0xE8, 0x68, 0x28), False, True, "Belt-fed continuous hot steel rolling mill."),
    ("smart_boiler_controller", "Smart Boiler Controller", (0x68, 0x70, 0x7C), (0xD8, 0x38, 0x38), False, True, "Redstone and comparator controller for industrial boilers."),
    # S5: Welding, Traps & Decor
    ("arc_welder", "Arc Welder", (0x5C, 0x64, 0x70), (0x60, 0xD0, 0xFF), False, True, "Consumes Welding Rods to join heavy steel assemblies."),
    ("welding_rod", "Welding Rod", (0x90, 0x98, 0xA4), (0xE0, 0xB0, 0x60), True, False, "Flux-coated steel electrode for the Arc Welder."),
    ("flamethrower", "Flamethrower", (0x60, 0x68, 0x74), (0xE8, 0x60, 0x20), True, False, "Projects a short-range jet of industrial flame."),
    ("chlorine_gas_trap", "Chlorine Gas Trap", (0x64, 0x6E, 0x68), (0xA8, 0xD8, 0x40), False, True, "Redstone-triggered toxic gas area-denial trap."),
    ("cryo_freezer_trap", "Cryo Freezer Trap", (0x64, 0x70, 0x7C), (0x70, 0xD8, 0xF8), False, True, "Redstone-triggered cryogenic freezing trap."),
    ("steel_spike_pit", "Steel Spike Pit", (0x58, 0x60, 0x6C), (0xC0, 0xC8, 0xD0), False, False, "Damages entities that step onto the spikes."),
    ("steel_girder", "Steel Girder", (0x6C, 0x74, 0x80), (0x8C, 0x94, 0xA0), False, False, "Structural steel I-beam girder."),
    ("steel_catwalk", "Steel Catwalk", (0x68, 0x70, 0x7C), (0x98, 0xA0, 0xAC), False, False, "Industrial grated steel walkway."),
    ("steel_scaffold", "Steel Scaffold", (0x70, 0x78, 0x84), (0xA0, 0xA8, 0xB4), False, False, "Lightweight modular steel scaffolding."),
    ("corrugated_steel_panel", "Corrugated Steel Panel", (0x78, 0x80, 0x8C), (0x98, 0xA0, 0xAC), False, False, "Ribbed industrial steel cladding."),
    ("enamelled_steel_block", "Enamelled Steel Block", (0xD8, 0xDE, 0xE4), (0xF0, 0xF4, 0xF8), False, False, "Clean white enamelled steel plating."),
    ("enamelled_steel_block_red", "Red Enamelled Steel Block", (0xB8, 0x38, 0x38), (0xE0, 0x58, 0x58), False, False, "Clean red enamelled steel plating."),
    ("enamelled_steel_block_blue", "Blue Enamelled Steel Block", (0x38, 0x60, 0xB0), (0x58, 0x88, 0xD8), False, False, "Clean blue enamelled steel plating."),
    ("enamelled_steel_block_green", "Green Enamelled Steel Block", (0x38, 0x88, 0x48), (0x58, 0xB0, 0x68), False, False, "Clean green enamelled steel plating."),
]


def write_json(path: Path, data):
    path.parent.mkdir(parents=True, exist_ok=True)
    path.write_text(json.dumps(data, indent=2) + "\n")


def make_texture(path: Path, base_rgb: tuple[int, int, int], accent_rgb: tuple[int, int, int], is_item: bool):
    path.parent.mkdir(parents=True, exist_ok=True)
    img = Image.new("RGBA", (16, 16), (0, 0, 0, 0) if is_item else (*base_rgb, 255))
    draw = ImageDraw.Draw(img)
    if is_item:
        draw.line([(3, 12), (12, 3)], fill=(*base_rgb, 255), width=3)
        draw.line([(10, 5), (13, 2)], fill=(*accent_rgb, 255), width=2)
    else:
        dark = tuple(max(0, c - 28) for c in base_rgb) + (255,)
        light = tuple(min(255, c + 24) for c in base_rgb) + (255,)
        draw.rectangle([0, 0, 15, 15], outline=dark)
        draw.line([(1, 1), (14, 1)], fill=light)
        draw.line([(1, 1), (1, 14)], fill=light)
        draw.rectangle([5, 5, 10, 10], fill=(*accent_rgb, 255), outline=dark)
    img.save(path)


def main():
    lang = json.loads(LANG_PATH.read_text())

    for entry_id, name, base_rgb, accent_rgb, is_item, has_facing, tooltip in ENTRIES:
        if is_item:
            make_texture(ASSETS / f"textures/item/{entry_id}.png", base_rgb, accent_rgb, True)
            write_json(ASSETS / f"models/item/{entry_id}.json", {
                "parent": "minecraft:item/generated",
                "textures": {"layer0": f"{MOD}:item/{entry_id}"}
            })
            lang[f"item.{MOD}.{entry_id}"] = name
            lang[f"item.{MOD}.{entry_id}.tooltip.summary"] = tooltip
        else:
            make_texture(ASSETS / f"textures/block/{entry_id}.png", base_rgb, accent_rgb, False)
            write_json(ASSETS / f"models/block/{entry_id}.json", {
                "parent": "minecraft:block/cube_all",
                "textures": {"all": f"{MOD}:block/{entry_id}"}
            })
            write_json(ASSETS / f"models/item/{entry_id}.json", {
                "parent": f"{MOD}:block/{entry_id}"
            })
            if has_facing:
                write_json(ASSETS / f"blockstates/{entry_id}.json", {
                    "variants": {
                        "facing=north": {"model": f"{MOD}:block/{entry_id}"},
                        "facing=east": {"model": f"{MOD}:block/{entry_id}", "y": 90},
                        "facing=south": {"model": f"{MOD}:block/{entry_id}", "y": 180},
                        "facing=west": {"model": f"{MOD}:block/{entry_id}", "y": 270},
                    }
                })
            elif entry_id == "blast_hatch":
                write_json(ASSETS / f"blockstates/{entry_id}.json", {
                    "variants": {
                        "open=false": {"model": f"{MOD}:block/{entry_id}"},
                        "open=true": {"model": f"{MOD}:block/{entry_id}"},
                    }
                })
            else:
                write_json(ASSETS / f"blockstates/{entry_id}.json", {
                    "variants": {"": {"model": f"{MOD}:block/{entry_id}"}}
                })
            write_json(DATA / f"loot_table/blocks/{entry_id}.json", {
                "type": "minecraft:block",
                "pools": [{
                    "rolls": 1,
                    "entries": [{"type": "minecraft:item", "name": f"{MOD}:{entry_id}"}],
                    "conditions": [{"condition": "minecraft:survives_explosion"}]
                }]
            })
            lang[f"block.{MOD}.{entry_id}"] = name
            lang[f"block.{MOD}.{entry_id}.tooltip.summary"] = tooltip

        # Thermal-gated crafting recipe using #c:plates/steel
        write_json(DATA / f"recipe/crafting/steelworks/{entry_id}.json", {
            "type": "minecraft:crafting_shaped",
            "pattern": ["PSP", "SMS", "PSP"],
            "key": {
                "P": {"tag": f"{MOD}:gated/plates/steel"},
                "S": {"tag": f"{MOD}:gated/ingots/steel"},
                "M": {"item": f"{MOD}:chemical_mechanism"},
            },
            "result": {"id": f"{MOD}:{entry_id}", "count": 1}
        })

    # JEI info lang keys
    jei_info = {
        "steel_pressure_vessel": "High-pressure steel vessel for storing gases and corrosive fluids.",
        "heat_treatment_furnace": "Heats and quenches steel components into Tempered grade.",
        "annealing_oven": "Stress-relieves hardened steel parts for precision machinery.",
        "fuel_cell_stack": "Generates rotational SU and Water from Hydrogen and Oxygen.",
        "hydrogen_boiler": "Burns Dry Hydrogen to produce high-pressure Steam.",
        "hydraulic_press": "Uses Gear Oil to form heavy steel plates and components.",
        "fire_suppression_sprinkler": "Automatically extinguishes fires within a 4-block radius.",
        "arc_welder": "Consumes Welding Rods to join heavy steel assemblies.",
        "flamethrower": "Projects a short-range jet of industrial flame on right-click.",
    }
    for k, v in jei_info.items():
        lang[f"{MOD}.info.steelworks.{k}"] = v

    # Advancements (root + 9 children)
    advs = [
        ("root", None, "steel_pressure_vessel", "task", "Steel Works", "Enter the high-pressure Steel era"),
        ("stainless_steel", "root", "stainless_steel_ingot", "task", "Stainless Alloy", "Alloy Stainless Steel in a superheated Alloy Hearth"),
        ("heat_treatment", "root", "heat_treatment_furnace", "task", "Heat Treatment", "Craft a Heat Treatment Furnace"),
        ("fuel_cell", "root", "fuel_cell_stack", "goal", "Clean Power", "Craft a Fuel Cell Stack"),
        ("hydraulics", "root", "hydraulic_press", "task", "Heavy Hydraulics", "Craft a Hydraulic Press"),
        ("fire_safety", "hydraulics", "fire_suppression_sprinkler", "task", "Industrial Safety", "Craft a Fire Suppression Sprinkler"),
        ("compressed_chem", "heat_treatment", "compressed_steam_cracker", "challenge", "Compressed Chemistry", "Craft a Compressed Steam Cracker"),
        ("arc_welding", "root", "arc_welder", "task", "Arc Welding", "Craft an Arc Welder"),
        ("flamethrower", "arc_welding", "flamethrower", "goal", "Industrial Torch", "Craft a Flamethrower"),
        ("steel_decor", "root", "enamelled_steel_block", "task", "Enamelled Steel", "Craft Enamelled Steel Blocks"),
    ]
    for adv_id, parent, icon, frame, title, desc in advs:
        t_key = f"advancements.{MOD}.steelworks.{adv_id}.title"
        d_key = f"advancements.{MOD}.steelworks.{adv_id}.description"
        lang[t_key] = title
        lang[d_key] = desc
        data = {
            "display": {
                "icon": {"id": f"{MOD}:{icon}"},
                "title": {"translate": t_key},
                "description": {"translate": d_key},
                "frame": frame,
                "show_toast": True,
                "announce_to_chat": adv_id != "root",
                "hidden": False,
            },
            "criteria": {
                "has_item": {
                    "trigger": "minecraft:inventory_changed",
                    "conditions": {"items": [{"items": f"{MOD}:{icon}"}]}
                }
            },
        }
        if parent is None:
            data["display"]["background"] = "minecraft:textures/block/iron_block.png"
        else:
            data["parent"] = f"{MOD}:steelworks/{parent}"
        write_json(DATA / f"advancement/steelworks/{adv_id}.json", data)

    LANG_PATH.write_text(json.dumps(lang, indent=2) + "\n")
    print(f"Generated Steel Works assets, recipes, advancements, and lang for {len(ENTRIES)} entries.")


if __name__ == "__main__":
    main()

#!/usr/bin/env python3
"""Generates textures/models/lang for the 4 Alloy Machine Upgrades and all recipes for the Utility Alloys update.

Usage (from repo root, needs Pillow):
    python3 tools/alloys/gen_alloy_recipes.py
"""

import json
from pathlib import Path
from PIL import Image

ROOT = Path(__file__).resolve().parent.parent.parent
ASSETS = ROOT / "src/main/resources/assets/createevenmorerecipes"
DATA = ROOT / "src/main/resources/data/createevenmorerecipes"
RECIPES = DATA / "recipe"
TEX = ASSETS / "textures"
MOD = "createevenmorerecipes"

METALS = [
    "wrought_iron",
    "pewter",
    "babbitt_metal",
    "brazing_alloy",
    "silicon_bronze",
    "spring_steel",
    "tool_steel",
    "ferrosilicon",
    "nichrome",
    "invar",
    "constantan",
    "titanium_carbide",
    "ductile_iron",
    "gunmetal",
    "stainless_steel",
    "carbon_steel",
    "fortified_steel",
    "cryosteel",
    "electrical_steel",
    "weathering_steel",
    "armour_steel",
    "white_iron",
    "silal",
]


def write_json(path: Path, data):
    path.parent.mkdir(parents=True, exist_ok=True)
    path.write_text(json.dumps(data, indent=2) + "\n")


def tint_item(src_name: str, dst_name: str, rgb_mult: tuple[float, float, float]):
    src = TEX / "item" / src_name
    dst = TEX / "item" / dst_name
    dst.parent.mkdir(parents=True, exist_ok=True)
    img = Image.open(src).convert("RGBA")
    px = img.load()
    mr, mg, mb = rgb_mult
    for y in range(img.height):
        for x in range(img.width):
            r, g, b, a = px[x, y]
            if a > 0:
                px[x, y] = (min(255, round(r * mr)), min(255, round(g * mg)), min(255, round(b * mb)), a)
    img.save(dst)


def gated(form: str, metal: str) -> dict:
    return {"tag": f"{MOD}:gated/{form}/{metal}"}


def item_ref(item_id: str) -> dict:
    if ":" in item_id:
        return {"item": item_id}
    return {"item": f"{MOD}:{item_id}"}


def result(item_id: str, count: int = 1) -> dict:
    fid = item_id if ":" in item_id else f"{MOD}:{item_id}"
    d = {"id": fid}
    if count != 1:
        d["count"] = count
    return d


def generate_upgrades():
    upgrades = [
        ("babbitt_bearing_kit", "Babbitt Bearing Kit", "bronze_bearing_kit.png", (1.10, 1.15, 1.25)),
        ("spring_steel_loader", "Spring Steel Loader", "spring_loader.png", (0.75, 0.85, 1.05)),
        ("invar_stabilizer", "Invar Stabilizer", "steel_gearset.png", (0.88, 0.96, 0.90)),
        ("carbide_cutting_tip", "Carbide Cutting Tip", "titanium_gearset.png", (0.65, 0.68, 0.78)),
    ]
    lang_path = ASSETS / "lang/en_us.json"
    lang = json.loads(lang_path.read_text())
    for uid, name, src_tex, mult in upgrades:
        tint_item(src_tex, f"{uid}.png", mult)
        write_json(ASSETS / f"models/item/{uid}.json", {
            "parent": "minecraft:item/generated",
            "textures": {"layer0": f"{MOD}:item/{uid}"},
        })
        lang[f"item.{MOD}.{uid}"] = name
    lang_path.write_text(json.dumps(lang, indent=2) + "\n")

    # Upgrade crafting recipes
    write_json(RECIPES / "crafting/alloys/babbitt_bearing_kit.json", {
        "type": "minecraft:crafting_shaped",
        "pattern": [" B ", "RSR", " B "],
        "key": {
            "B": gated("bushings", "babbitt_metal"),
            "R": gated("rods", "babbitt_metal"),
            "S": gated("plates", "babbitt_metal"),
        },
        "result": result("babbitt_bearing_kit"),
    })
    write_json(RECIPES / "crafting/alloys/spring_steel_loader.json", {
        "type": "minecraft:crafting_shaped",
        "pattern": [" S ", "RGR", " S "],
        "key": {
            "S": gated("springs", "spring_steel"),
            "R": gated("rods", "spring_steel"),
            "G": gated("gears", "spring_steel"),
        },
        "result": result("spring_steel_loader"),
    })
    write_json(RECIPES / "crafting/alloys/invar_stabilizer.json", {
        "type": "minecraft:crafting_shaped",
        "pattern": [" G ", "BMB", " G "],
        "key": {
            "G": gated("gears", "invar"),
            "B": gated("bolts", "invar"),
            "M": {"item": f"{MOD}:steel_gearset"},
        },
        "result": result("invar_stabilizer"),
    })
    write_json(RECIPES / "crafting/alloys/carbide_cutting_tip.json", {
        "type": "minecraft:crafting_shaped",
        "pattern": [" G ", "BMB", " G "],
        "key": {
            "G": gated("gears", "titanium_carbide"),
            "B": gated("bolts", "titanium_carbide"),
            "M": {"item": f"{MOD}:titanium_gearset"},
        },
        "result": result("carbide_cutting_tip"),
    })


def generate_machine_recipes():
    # Kinetic Induction Heater + Compressed
    write_json(RECIPES / "crafting/alloys/induction_heater.json", {
        "type": "minecraft:crafting_shaped",
        "pattern": ["NNN", "CTC", "RSR"],
        "key": {
            "N": gated("wires", "nichrome"),
            "C": {"item": "create:copper_casing"},
            "T": {"item": f"{MOD}:thermal_mechanism"},
            "R": gated("wires", "red_alloy"),
            "S": {"item": "create:shaft"},
        },
        "result": result("induction_heater"),
    })
    write_json(RECIPES / "crafting/alloys/compressed_induction_heater.json", {
        "type": "minecraft:crafting_shaped",
        "pattern": ["SSS", "GHG", " T "],
        "key": {
            "S": gated("storage_blocks", "nichrome"),
            "G": gated("gears", "invar"),
            "H": {"item": f"{MOD}:induction_heater"},
            "T": {"item": f"{MOD}:thermal_mechanism"},
        },
        "result": result("compressed_induction_heater"),
    })

    # Alloy Hearth + Compressed
    write_json(RECIPES / "crafting/alloys/alloy_hearth.json", {
        "type": "minecraft:crafting_shaped",
        "pattern": [" S ", "CBC", "FTF"],
        "key": {
            "S": {"item": "create:shaft"},
            "C": gated("plates", "bronze"),
            "B": {"item": "create:basin"},
            "F": {"item": f"{MOD}:firebricks"},
            "T": {"item": f"{MOD}:thermal_mechanism"},
        },
        "result": result("alloy_hearth"),
    })
    write_json(RECIPES / "crafting/alloys/compressed_alloy_hearth.json", {
        "type": "minecraft:crafting_shaped",
        "pattern": ["SSS", "GHG", " T "],
        "key": {
            "S": gated("storage_blocks", "steel"),
            "G": gated("gears", "tool_steel"),
            "H": {"item": f"{MOD}:alloy_hearth"},
            "T": {"item": f"{MOD}:thermal_mechanism"},
        },
        "result": result("compressed_alloy_hearth"),
    })

    # Tempering Bath + Compressed
    write_json(RECIPES / "crafting/alloys/tempering_bath.json", {
        "type": "minecraft:crafting_shaped",
        "pattern": ["P P", "GTG", "SMS"],
        "key": {
            "P": gated("plates", "galvanized_iron"),
            "G": gated("gears", "bronze"),
            "T": {"item": "create:fluid_tank"},
            "S": {"item": "create:shaft"},
            "M": {"item": f"{MOD}:thermal_mechanism"},
        },
        "result": result("tempering_bath"),
    })
    write_json(RECIPES / "crafting/alloys/compressed_tempering_bath.json", {
        "type": "minecraft:crafting_shaped",
        "pattern": ["SSS", "GHG", " T "],
        "key": {
            "S": gated("storage_blocks", "steel"),
            "G": gated("gears", "spring_steel"),
            "H": {"item": f"{MOD}:tempering_bath"},
            "T": {"item": f"{MOD}:thermal_mechanism"},
        },
        "result": result("compressed_tempering_bath"),
    })


def generate_alloy_production():
    # Wrought Iron (Frontier / early)
    write_json(RECIPES / "kiln_firing/wrought_iron_ingot.json", {
        "type": "createevenmorerecipes:kiln_firing",
        "processing_time": 120,
        "ingredients": [
            {"tag": "c:ingots/iron"},
            {"item": "minecraft:charcoal"},
        ],
        "results": [result("wrought_iron_ingot")],
    })
    write_json(RECIPES / "hammering/alloys/wrought_iron_ingot.json", {
        "type": "createevenmorerecipes:hammering",
        "processing_time": 4,
        "ingredients": [{"tag": "c:ingots/iron"}],
        "results": [result("wrought_iron_ingot")],
    })

    # Alloy Hearth recipes
    alloying = [
        ("pewter_ingot", [
            {"tag": "c:ingots/copper"}, {"tag": "c:ingots/copper"},
            {"tag": "c:ingots/zinc"}, {"item": "minecraft:coal"},
        ], [], "heated", 120, [result("pewter_ingot", 3)]),
        ("babbitt_metal_ingot", [
            {"tag": "c:ingots/copper"}, {"tag": "c:ingots/zinc"}, {"tag": "c:ingots/brass"},
        ], [{"type": "fluid_stack", "fluid": f"{MOD}:plant_oil", "amount": 250}], "heated", 140, [result("babbitt_metal_ingot", 3)]),
        ("brazing_alloy_ingot", [
            {"tag": "c:ingots/copper"}, {"tag": "c:ingots/copper"},
            {"tag": "c:ingots/zinc"}, gated("ingots", "red_alloy"),
            {"tag": f"{MOD}:flux"},
        ], [], "heated", 140, [result("brazing_alloy_ingot", 4)]),
        ("silicon_bronze_ingot", [
            {"tag": "c:ingots/copper"}, {"tag": "c:ingots/copper"}, {"tag": "c:ingots/copper"},
            {"tag": "c:gems/quartz"}, item_ref("coke"),
        ], [], "heated", 160, [result("silicon_bronze_ingot", 3)]),
        ("ferrosilicon_ingot", [
            {"tag": "c:ingots/iron"}, {"tag": "c:ingots/iron"},
            {"tag": "c:gems/quartz"}, {"tag": "c:gems/quartz"}, item_ref("coke"),
        ], [], "superheated", 180, [result("ferrosilicon_ingot", 2)]),
        ("nichrome_ingot", [
            gated("ingots", "steel"), {"tag": "c:ingots/copper"},
            {"tag": "c:gems/quartz"}, gated("ingots", "red_alloy"),
        ], [], "superheated", 180, [result("nichrome_ingot", 2)]),
        ("invar_ingot", [
            {"tag": "c:ingots/iron"}, {"tag": "c:ingots/iron"},
            gated("ingots", "steel"), item_ref("coke"),
        ], [], "superheated", 180, [result("invar_ingot", 3)]),
        ("constantan_ingot", [
            {"tag": "c:ingots/copper"}, {"tag": "c:ingots/copper"},
            gated("ingots", "steel"), {"tag": "c:gems/quartz"},
        ], [], "superheated", 180, [result("constantan_ingot", 3)]),
        # Iron Works: 3 Cast Iron + 1 Copper -> 3 (never more ingots than go in)
        ("ductile_iron_ingot", [
            gated("ingots", "cast_iron"), gated("ingots", "cast_iron"), gated("ingots", "cast_iron"),
            {"tag": "c:ingots/copper"},
        ], [], "superheated", 180, [result("ductile_iron_ingot", 3)]),
        # Iron Works: 3 Bronze + 1 Zinc -> 4
        ("gunmetal_ingot", [
            gated("ingots", "bronze"), gated("ingots", "bronze"), gated("ingots", "bronze"),
            {"tag": "c:ingots/zinc"},
        ], [], "heated", 140, [result("gunmetal_ingot", 4)]),
        # Steel Works: 2 Steel + 1 Copper + 1 Zinc -> 4
        ("stainless_steel_ingot", [
            gated("ingots", "steel"), gated("ingots", "steel"),
            {"tag": "c:ingots/copper"}, {"tag": "c:ingots/zinc"},
        ], [], "superheated", 180, [result("stainless_steel_ingot", 4)]),
        # Steel Variants: 3 + 1 -> 4 (never more ingots than go in; Nichrome stands in for Nickel, which the mod has no ingot of)
        ("electrical_steel_ingot", [
            gated("ingots", "steel"), gated("ingots", "steel"), gated("ingots", "steel"), gated("ingots", "ferrosilicon"),
        ], [], "superheated", 180, [result("electrical_steel_ingot", 4)]),
        ("weathering_steel_ingot", [
            gated("ingots", "steel"), gated("ingots", "steel"), gated("ingots", "steel"), {"tag": "c:ingots/copper"},
        ], [], "superheated", 180, [result("weathering_steel_ingot", 4)]),
        ("armour_steel_ingot", [
            gated("ingots", "steel"), gated("ingots", "steel"), gated("ingots", "steel"), gated("ingots", "nichrome"),
        ], [], "superheated", 180, [result("armour_steel_ingot", 4)]),
        ("white_iron_ingot", [
            gated("ingots", "cast_iron"), gated("ingots", "cast_iron"), gated("ingots", "cast_iron"), gated("ingots", "nichrome"),
        ], [], "superheated", 180, [result("white_iron_ingot", 4)]),
        ("silal_ingot", [
            gated("ingots", "cast_iron"), gated("ingots", "cast_iron"), gated("ingots", "cast_iron"), gated("ingots", "ferrosilicon"),
        ], [], "superheated", 180, [result("silal_ingot", 4)]),
    ]
    for name, ings, fluids, heat, time, res in alloying:
        data = {
            "type": f"{MOD}:alloying",
            "processing_time": time,
            "heat_requirement": heat,
            "ingredients": ings,
            "results": res,
        }
        if fluids:
            data["fluid_ingredients"] = fluids
        write_json(RECIPES / f"alloying/{name}.json", data)

    # Tempering Bath recipes
    tempering = [
        ("spring_steel_ingot", [gated("ingots", "steel"), item_ref("coke")],
         [{"type": "fluid_stack", "fluid": "minecraft:water", "amount": 250}], 140, [result("spring_steel_ingot")]),
        ("spring_steel_ingot_oil", [gated("ingots", "steel"), gated("ingots", "steel"), item_ref("coke")],
         [{"type": "fluid_stack", "fluid": f"{MOD}:plant_oil", "amount": 250}], 100, [result("spring_steel_ingot", 2)]),
        ("tool_steel_ingot", [gated("ingots", "cast_iron"), gated("ingots", "steel"), {"tag": "c:gems/quartz"}],
         [{"type": "fluid_stack", "fluid": "minecraft:water", "amount": 250}], 160, [result("tool_steel_ingot", 2)]),
        ("titanium_carbide_ingot", [gated("ingots", "titanium"), item_ref("coke"), item_ref("coke"), {"item": "minecraft:netherite_scrap"}],
         [{"type": "fluid_stack", "fluid": f"{MOD}:coolant", "amount": 250}], 200, [result("titanium_carbide_ingot")]),
        # Fortified Steel (gas nitriding): 1 Steel Ingot -> 1 ingot, never more; nothing turns it back into Steel.
        ("fortified_steel_ingot", [gated("ingots", "steel"), item_ref("salt")],
         [{"type": "fluid_stack", "fluid": f"{MOD}:ammonia", "amount": 250}], 140, [result("fortified_steel_ingot")]),
    ]
    for name, ings, fluids, time, res in tempering:
        write_json(RECIPES / f"tempering/{name}.json", {
            "type": f"{MOD}:tempering",
            "processing_time": time,
            "ingredients": ings,
            "fluid_ingredients": fluids,
            "results": res,
        })


def generate_metal_parts_and_storage(m: str):
    # Packing / unpacking
    pairs = [
        ("nuggets", f"{m}_nugget", "ingots", f"{m}_ingot"),
        ("ingots", f"{m}_ingot", "storage_blocks", f"{m}_sheet_block"),
    ]
    for small_form, small_id, big_form, big_id in pairs:
        write_json(RECIPES / f"crafting/alloys/{big_id}_pack.json", {
            "type": "minecraft:crafting_shaped",
            "pattern": ["XXX", "XXX", "XXX"],
            "key": {"X": gated(small_form, m)},
            "result": result(big_id),
        })
        write_json(RECIPES / f"crafting/alloys/{big_id}_unpack.json", {
            "type": "minecraft:crafting_shapeless",
            "ingredients": [gated(big_form, m)],
            "result": result(small_id, 9),
        })

    storage_pairs = [
        ("bolts", f"{m}_bolts", f"{m}_bolt_keg"),
        ("rods", f"{m}_rod", f"{m}_rod_bundle"),
        ("gears", f"{m}_gear", f"{m}_gear_crate"),
        ("springs", f"{m}_spring", f"{m}_spring_crate"),
        ("wires", f"{m}_wire", f"{m}_wire_spool"),
    ]
    for form, part_id, block_id in storage_pairs:
        write_json(RECIPES / f"crafting/alloys/{block_id}_pack.json", {
            "type": "minecraft:crafting_shaped",
            "pattern": ["XXX", "XXX", "XXX"],
            "key": {"X": gated(form, m)},
            "result": result(block_id),
        })
        write_json(RECIPES / f"crafting/alloys/{block_id}_unpack.json", {
            "type": "minecraft:crafting_shapeless",
            "ingredients": [{"item": f"{MOD}:{block_id}"}],
            "result": result(part_id, 9),
        })

    # Pressing: 1 ingot -> 1 sheet
    write_json(RECIPES / f"pressing/alloys/{m}_sheet.json", {
        "type": "create:pressing",
        "ingredients": [gated("ingots", m)],
        "results": [result(f"{m}_sheet")],
    })

    # Hammering parts (Trip Hammer)
    hammer_parts = [
        (f"{m}_rod", gated("ingots", m), 2, 3),
        (f"{m}_wire", gated("plates", m), 4, 3),
        (f"{m}_spring", gated("ingots", m), 2, 3),
        (f"{m}_bolts", gated("ingots", m), 6, 3),
        (f"{m}_bushing", gated("plates", m), 2, 3),
    ]
    for out_id, ing, cnt, strikes in hammer_parts:
        write_json(RECIPES / f"hammering/alloys/{out_id}.json", {
            "type": f"{MOD}:hammering",
            "processing_time": strikes,
            "ingredients": [ing],
            "results": [result(out_id, cnt)],
        })
    write_json(RECIPES / f"hammering/alloys/{m}_gear.json", {
        "type": f"{MOD}:hammering",
        "processing_time": 4,
        "ingredients": [gated("plates", m), gated("plates", m)],
        "results": [result(f"{m}_gear", 1)],
    })


def generate_alt_recipes():
    # 1. Wrought Iron: higher-yield nails, bars, chains
    write_json(RECIPES / "cutting/alloys_alt/wrought_iron_nails.json", {
        "type": "create:cutting",
        "processing_time": 80,
        "ingredients": [gated("ingots", "wrought_iron")],
        "results": [result("iron_nails", 16)],
    })
    write_json(RECIPES / "crafting/alloys_alt/wrought_iron_bars.json", {
        "type": "minecraft:crafting_shaped",
        "pattern": ["XXX", "XXX"],
        "key": {"X": gated("plates", "wrought_iron")},
        "result": result("minecraft:iron_bars", 24),
    })
    write_json(RECIPES / "crafting/alloys_alt/wrought_iron_chains.json", {
        "type": "minecraft:crafting_shaped",
        "pattern": ["N", "I", "N"],
        "key": {"N": gated("nuggets", "wrought_iron"), "I": gated("ingots", "wrought_iron")},
        "result": result("minecraft:chain", 3),
    })

    # 2. Pewter: Faucets & Kettle alt
    write_json(RECIPES / "crafting/alloys_alt/pewter_faucet.json", {
        "type": "minecraft:crafting_shaped",
        "pattern": ["PP", " P"],
        "key": {"P": gated("ingots", "pewter")},
        "result": result("faucet", 2),
    })

    # 3. Babbitt Metal: alt Bushings & Bearings
    write_json(RECIPES / "hammering/alloys_alt/babbitt_bushing.json", {
        "type": f"{MOD}:hammering",
        "processing_time": 2,
        "ingredients": [gated("plates", "babbitt_metal")],
        "results": [result("bronze_bushing", 3)],
    })
    write_json(RECIPES / "hammering/alloys_alt/babbitt_ball_bearing.json", {
        "type": f"{MOD}:hammering",
        "processing_time": 3,
        "ingredients": [gated("ingots", "babbitt_metal"), gated("ingots", "babbitt_metal")],
        "results": [result("steel_ball_bearing", 3)],
    })

    # 4. Brazing Alloy: 2x Electron Tube & 2x Pipe Patch
    write_json(RECIPES / "crafting/alloys_alt/brazing_electron_tube.json", {
        "type": "minecraft:crafting_shapeless",
        "ingredients": [
            gated("ingots", "brazing_alloy"),
            {"item": "create:polished_rose_quartz"},
        ],
        "result": result("create:electron_tube", 2),
    })
    write_json(RECIPES / "crafting/alloys_alt/brazing_pipe_patch.json", {
        "type": "minecraft:crafting_shapeless",
        "ingredients": [
            gated("plates", "brazing_alloy"),
            {"tag": "c:plates/copper"},
        ],
        "result": result("pipe_patch", 2),
    })

    # 5. Silicon Bronze: alt Bronze Fluid Pipe
    write_json(RECIPES / "crafting/alloys_alt/silicon_bronze_pipes.json", {
        "type": "minecraft:crafting_shaped",
        "pattern": ["PPP", "PSP", "PPP"],
        "key": {"P": {"item": "create:fluid_pipe"}, "S": gated("plates", "silicon_bronze")},
        "result": result("bronze_fluid_pipe", 8),
    })

    # 6. Spring Steel: 4x Steel Spring alt
    write_json(RECIPES / "hammering/alloys_alt/spring_steel_springs.json", {
        "type": f"{MOD}:hammering",
        "processing_time": 3,
        "ingredients": [gated("rods", "spring_steel")],
        "results": [result("steel_spring", 4)],
    })

    # 7. Tool Steel: Crushing Wheel alt
    write_json(RECIPES / "crafting/alloys_alt/tool_steel_crushing_wheel.json", {
        "type": "minecraft:crafting_shaped",
        "pattern": ["TTT", "TCT", "TTT"],
        "key": {"T": gated("gears", "tool_steel"), "C": {"item": "create:andesite_casing"}},
        "result": result("create:crushing_wheel", 2),
    })

    # 8. Ferrosilicon: boosted Steel output in Superheated Mixer
    write_json(RECIPES / "mixing/alloys_alt/ferrosilicon_steel.json", {
        "type": "create:mixing",
        "heat_requirement": "superheated",
        "ingredients": [
            {"tag": "c:ingots/iron"},
            {"tag": "c:ingots/iron"},
            gated("ingots", "ferrosilicon"),
            {"item": "minecraft:coal"},
        ],
        "results": [result("steel_ingot", 3)],
    })

    # 9. Nichrome: alt Pipe Heater
    write_json(RECIPES / "crafting/alloys_alt/nichrome_pipe_heater.json", {
        "type": "minecraft:crafting_shaped",
        "pattern": ["WNW", "NCN", "WNW"],
        "key": {
            "W": gated("wires", "nichrome"),
            "N": gated("plates", "nichrome"),
            "C": {"item": "create:copper_casing"},
        },
        "result": result("pipe_heater", 2),
    })

    # 10. Invar: alt Precision Mechanism
    write_json(RECIPES / "crafting/alloys_alt/invar_precision_mechanism.json", {
        "type": "minecraft:crafting_shaped",
        "pattern": ["IGI", "ETE", "IGI"],
        "key": {
            "I": gated("plates", "invar"),
            "G": {"item": "create:cogwheel"},
            "E": {"item": "create:electron_tube"},
            "T": gated("gears", "invar"),
        },
        "result": result("create:precision_mechanism", 2),
    })

    # 11. Constantan: alt Display Link
    write_json(RECIPES / "crafting/alloys_alt/constantan_display_link.json", {
        "type": "minecraft:crafting_shaped",
        "pattern": [" W ", "CRC", " B "],
        "key": {
            "W": gated("wires", "constantan"),
            "C": {"item": "create:copper_sheet"},
            "R": gated("wires", "red_alloy"),
            "B": {"item": "create:brass_casing"},
        },
        "result": result("create:display_link", 2),
    })

    # 12. Titanium Carbide: alt Blazesteel Hob (single unstackable output)
    write_json(RECIPES / "crafting/alloys_alt/carbide_hob.json", {
        "type": "minecraft:crafting_shaped",
        "pattern": [" C ", "CSC", " C "],
        "key": {
            "C": gated("plates", "titanium_carbide"),
            "S": gated("gears", "steel"),
        },
        "result": result("blazesteel_hob", 1),
    })


def main():
    generate_upgrades()
    generate_machine_recipes()
    generate_alloy_production()
    for m in METALS:
        generate_metal_parts_and_storage(m)
    generate_alt_recipes()
    print(f"Generated upgrades, machine recipes, production, parts, and alt recipes for {len(METALS)} metals.")


if __name__ == "__main__":
    main()

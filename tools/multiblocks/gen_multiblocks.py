#!/usr/bin/env python3
"""
Idempotent generator for Grand Multiblocks (package `multiblocks/`).
Writes textures, blockstates, block/item models, loot tables, mineable tags,
crafting recipes, grand_multiblock processing recipes, advancements, and lang keys.
"""
import json
import pathlib
import subprocess
import sys

from PIL import Image, ImageDraw

ROOT = pathlib.Path(__file__).resolve().parents[2]
RES = ROOT / "src/main/resources"
ASSETS = RES / "assets/createevenmorerecipes"
DATA = RES / "data/createevenmorerecipes"
MC_TAGS = RES / "data/minecraft/tags/block/mineable"

MOD = "createevenmorerecipes"

WALLS = {
    "kiln_brick_wall": ((142, 74, 58), (96, 48, 38), "brick"),
    "slatted_timber_wall": ((136, 98, 56), (92, 64, 34), "slat"),
    "refractory_drum_casing": ((88, 92, 98), (54, 58, 64), "rivet"),
    "cooling_concrete_shell": ((156, 158, 154), (118, 120, 116), "panel"),
    "silo_plate_wall": ((124, 128, 134), (82, 86, 92), "rib"),
    "vacuum_vessel_casing": ((98, 114, 132), (62, 74, 88), "rivet"),
    "fractionation_shell": ((82, 102, 118), (50, 66, 78), "rib"),
    "electrolytic_cell_block": ((74, 108, 124), (44, 68, 82), "panel"),
    "greenhouse_frame_glass": ((170, 218, 224), (82, 102, 108), "glass"),
    "cryo_coldbox_casing": ((150, 178, 194), (96, 122, 138), "panel"),
    "trommel_drum_casing": ((138, 154, 162), (88, 102, 110), "rib"),
    "fusion_sinter_casing": ((126, 70, 48), (74, 38, 26), "rivet"),
    "turbine_hall_casing": ((110, 78, 62), (66, 46, 36), "panel"),
    "derrick_steel_frame": ((96, 68, 56), (56, 38, 30), "truss"),
    "carbon_forge_casing": ((60, 76, 108), (34, 44, 66), "panel"),
    "lagging_panel": ((214, 204, 168), (150, 138, 104), "rib"),
    "salt_pan_wall": ((226, 224, 212), (168, 164, 148), "brick"),
    "tannery_wall": ((122, 88, 62), (82, 56, 38), "slat"),
    "sawmill_hall_casing": ((152, 114, 72), (98, 70, 40), "rib"),
    "foundry_floor_casing": ((72, 66, 64), (40, 36, 36), "rivet"),
    "desalination_casing": ((92, 134, 150), (54, 84, 98), "panel"),
    "polymer_reactor_casing": ((196, 132, 70), (128, 84, 40), "rivet"),
    "synthesis_loop_casing": ((92, 104, 116), (52, 62, 74), "truss"),
    "cleanroom_panel": ((226, 230, 234), (160, 168, 176), "panel"),
    "plasma_vitrifier_casing": ((118, 76, 150), (70, 42, 94), "rivet"),
    "cementation_hall_casing": ((88, 70, 66), (52, 40, 38), "brick"),
    "annealing_hall_casing": ((74, 98, 144), (44, 58, 92), "panel"),
    "isostatic_press_casing": ((70, 76, 88), (40, 44, 54), "rivet"),
    "heliostat_tower_casing": ((236, 212, 124), (164, 138, 72), "truss"),
    "cryo_forge_casing": ((168, 220, 240), (78, 132, 168), "rivet"),
    "biorefinery_casing": ((104, 148, 86), (58, 92, 52), "panel"),
    "semiconductor_casing": ((214, 222, 232), (126, 140, 160), "panel"),
    "float_glass_casing": ((178, 214, 214), (88, 128, 132), "panel"),
    "food_factory_casing": ((236, 232, 218), (150, 140, 120), "panel"),
    "dairy_plant_casing": ((206, 226, 236), (112, 142, 160), "rivet"),
    "superconductor_casing": ((196, 188, 236), (92, 84, 150), "rivet"),
    "deep_freeze_casing": ((190, 232, 244), (84, 134, 160), "panel"),
    "fountain_casing": ((176, 112, 54), (108, 68, 34), "rivet"),
}

HATCH_ROLES = [
    ("gm_item_input_hatch", "Item Input Hatch", (80, 150, 200)),
    ("gm_item_output_hatch", "Item Output Hatch", (210, 140, 60)),
    ("gm_fluid_input_hatch", "Fluid Input Hatch", (50, 160, 180)),
    ("gm_fluid_output_hatch", "Fluid Output Hatch", (190, 90, 140)),
    ("gm_maintenance_hatch", "Maintenance Hatch", (210, 180, 60)),
    ("gm_redstone_port", "Redstone Control Port", (180, 50, 50)),
    ("gm_parallel_hatch", "Parallel Hatch", (120, 200, 90)),
    ("gm_muffler_hatch", "Muffler Hatch", (170, 170, 180)),
    ("gm_heat_input_hatch", "Heat Input Hatch", (230, 120, 40)),
    ("gm_recipe_lock_hatch", "Recipe Lock Hatch", (170, 110, 220)),
    ("gm_link_bus", "Link Bus", (60, 220, 200)),
    ("gm_economizer_hatch", "Economizer Hatch", (230, 230, 240)),
    ("gm_catalyst_basket", "Catalyst Basket", (230, 190, 70)),
    ("gm_auto_feeder_hatch", "Auto-Feeder Hatch", (90, 200, 160)),
    ("gm_ash_trap", "Ash Trap", (140, 128, 120)),
    ("gm_supply_hatch", "Supply Hatch", (110, 220, 120)),
    ("gm_dispatch_hatch", "Dispatch Hatch", (235, 120, 70)),
    ("gm_fluid_supply_hatch", "Fluid Supply Hatch", (90, 170, 240)),
    ("gm_maintenance_bin", "Maintenance Supply Bin", (180, 120, 220)),
]

HATCH_TIERS = [
    ("cast_iron", "Cast Iron", (90, 94, 100)),
    ("steel", "Steel", (120, 136, 152)),
    ("titanium", "Titanium", (170, 192, 202)),
    ("carbon_steel", "Carbon Steel", (60, 76, 108)),
    ("blazesteel", "Blazesteel", (220, 104, 52)),
    ("cryosteel", "Cryosteel", (168, 220, 240)),
]

# (id, displayName, tier, w, h, d, wallId, summary)
MULTIBLOCKS = [
    ("charcoal_pit_mound", "Charcoal Pit Mound", "frontier", 3, 3, 3, "kiln_brick_wall",
     "Hollow dirt/brick mound that slowly turns logs into Charcoal, Wood Ash, and Creosote without fuel."),
    ("brick_lime_kiln", "Brick Lime Kiln", "frontier", 3, 4, 3, "kiln_brick_wall",
     "Arched brick chimney for bulk calcining limestone, calcite, and shells into Lime and CO2."),
    ("timber_dry_kiln", "Timber Dry-Kiln Shed", "frontier", 3, 3, 5, "slatted_timber_wall",
     "Slatted timber shed for bulk drying logs, clay, mud bricks, kelp, and plant bundles."),
    ("salt_pan_flats", "Salt Pan Flats", "frontier", 5, 2, 5, "salt_pan_wall",
     "Shallow open pans that bake Seawater and Brine into Salt under the sun, in bulk and without any fuel."),
    ("rendering_shed", "Rendering Shed", "frontier", 3, 3, 5, "tannery_wall",
     "Heated tannery shed rendering bones, meat and rotten flesh into Tallow, Bone Meal and Leather in bulk."),
    ("pitch_kiln", "Pitch Kiln", "frontier", 3, 5, 3, "kiln_brick_wall",
     "Tall brick retort that cooks logs into Charcoal and Tar; spruce gives the most pitch."),
    ("rotary_drum_kiln", "Rotary Drum Kiln", "cast_iron", 3, 3, 7, "refractory_drum_casing",
     "Inclined rotating cylinder for continuous cement/slag calcination and refractory brick firing."),
    ("cupola_melt_tower", "Cupola Melt Tower", "cast_iron", 3, 5, 3, "refractory_drum_casing",
     "Tall Cast Iron shaft furnace for 1:1 early-metal scrap remelting and slag tapping."),
    ("sawmill_hall", "Sawmill Hall", "cast_iron", 3, 4, 7, "sawmill_hall_casing",
     "Shaft-driven hall that saws logs into planks and sawdust by the stack."),
    ("boiler_house", "Boiler House", "cast_iron", 3, 4, 5, "refractory_drum_casing",
     "Fired boiler hall turning Water or Boiler Feedwater into Steam for the Turbine Hall; some is always lost."),
    ("foundry_casting_floor", "Foundry Casting Floor", "cast_iron", 7, 2, 5, "foundry_floor_casing",
     "Sand floor pouring Molten Cast Iron into Casting Sand in bulk, at exactly the Sand Caster's ratios."),
    ("hyperbolic_cooling_tower", "Hyperbolic Cooling Tower", "cast_iron", 5, 6, 5, "cooling_concrete_shell",
     "Tapered concrete condenser tower turning Hot Water and Geothermal Steam back into Water and Brine."),
    ("bulk_silo_complex", "Bulk Silo Complex", "cast_iron", 3, 6, 3, "silo_plate_wall",
     "High-capacity dry-bulk storage tower (54 slots) with bottom auger unloading and Comparator readout."),
    ("vacuum_degassing_chamber", "Vacuum Degassing Chamber", "steel", 3, 4, 3, "vacuum_vessel_casing",
     "Steel vacuum chamber for batch degassing Steel billets and recovering solvents and Argon."),
    ("fractionation_column", "Multi-Stage Fractionation Column", "steel", 3, 8, 3, "fractionation_shell",
     "Tall bubble-cap Steel column for heavy crude and biomass multi-draw fractionation."),
    ("electrolytic_tankhouse", "Electrolytic Tankhouse", "steel", 5, 3, 7, "electrolytic_cell_block",
     "Roofed hall of electrode cells for parallel brine, chlorine, oxygen, and water electrolysis."),
    ("greenhouse_dome", "Industrial Greenhouse Dome", "steel", 7, 5, 7, "greenhouse_frame_glass",
     "Climate-controlled glass arch dome for growing crops, saplings, kelp, and mushrooms on Liquid Fertilizer."),
    ("wastewater_basin", "Biological Wastewater Basin", "steel", 5, 2, 7, "cooling_concrete_shell",
     "Sunken aerated basin converting Sewage and Black Liquor into Water, Wood Ash, and Biogas."),
    ("desalination_plant", "Desalination Plant", "steel", 5, 3, 5, "desalination_casing",
     "Pumped membrane and flash-boil hall splitting Seawater and Brine into Water and Salt, at exactly the Osmosis and Evaporator ratios."),
    ("polymerization_reactor", "Polymerization Reactor", "steel", 3, 5, 3, "polymer_reactor_casing",
     "Tall heated reactor turning Ethylene or Naphtha into Polyethylene Pellets, Plastic Sheet and PVC Resin in bulk."),
    ("air_separation_plant", "Cryogenic Air Separation Plant", "titanium", 5, 7, 5, "cryo_coldbox_casing",
     "Insulated cold-box tower separating air into Liquid Oxygen, Liquid Nitrogen, and Argon."),
    ("beneficiation_trommel", "Rotary Ore Beneficiation Trommel", "titanium", 3, 3, 7, "trommel_drum_casing",
     "Sloped Titanium wash drum for high-throughput ore washing and tailings separation within the 10x cap."),
    ("pressure_autoclave_vat", "Pressure Autoclave Vat", "titanium", 3, 5, 3, "vacuum_vessel_casing",
     "Thick-walled Titanium vessel for high-pressure leaching, curing, and nitriding at scale."),
    ("ammonia_loop", "Ammonia Loop", "titanium", 3, 6, 3, "synthesis_loop_casing",
     "Superheated Haber loop turning Liquid Nitrogen from the Air Separation Plant and Crude Hydrogen into Ammonia."),
    ("cleanroom_fab", "Cleanroom Fab", "titanium", 5, 4, 5, "cleanroom_panel",
     "Sealed assembly hall fabricating Precision, Logistics and Thermal Mechanisms 1:1 from the same parts as the Mechanism Fabricator."),
    ("plasma_vitrifier", "Plasma Vitrifier", "titanium", 3, 4, 3, "plasma_vitrifier_casing",
     "Plasma-arc crucible melting Slag and Metallic Sludge into inert Slag Glass and Slag Gravel; returns no metal at all."),
    ("cementation_hall", "Cementation Hall", "carbon_steel", 3, 3, 7, "cementation_hall_casing",
     "Long Superheated hall packing Degassed Steel Billets in Coke or Carbon Black into Blister Steel Bars, one bar per billet."),
    ("argon_annealing_hall", "Argon Annealing Hall", "carbon_steel", 5, 4, 7, "annealing_hall_casing",
     "Heated shaft-driven hall quenching Blister Steel Bars into Carbon Steel and annealing Spring Steel under Argon, strictly 1:1."),
    ("hot_isostatic_press", "Hot Isostatic Press", "carbon_steel", 3, 5, 3, "isostatic_press_casing",
     "Argon-filled pressure vessel batch-forging Titanium, Hardened Steel Gears and nitrided blanks at Superheated, 1:1 with the single machines."),
    ("rotary_fusion_kiln", "Rotary Fusion Kiln", "blazesteel", 5, 4, 9, "fusion_sinter_casing",
     "Massive lined furnace for Ultra-heat Bulk Fluxing and high-throughput sintering (Blazesteel gate kept)."),
    ("steam_turbine_hall", "Large Steam Turbine Hall", "blazesteel", 3, 4, 9, "turbine_hall_casing",
     "Long casing hall converting Geothermal Steam into massive power output."),
    ("deep_core_rig", "Deep-Core Material Silo", "blazesteel", 5, 9, 5, "derrick_steel_frame",
     "Steel derrick rig consuming Drill Heads, Coolant, and heavy SU for deep rock, slag, brine, and crude (0 metal mult)."),
    ("solar_salt_tower", "Solar Salt Tower", "blazesteel", 5, 8, 5, "heliostat_tower_casing",
     "Heliostat tower that only works in open daylight: Water and Molten Salt become Superheated Steam for the Turbine Hall (never Ultra heat)."),
    # Cryosteel chat 1: the only machine that may consume a Cryosteel Blend (MultiblockDef.coldRequirement: ABSOLUTE)
    ("cryo_forge", "Cryo Forge", "blazesteel", 5, 4, 5, "cryo_forge_casing",
     "Helium-chilled, shaft-driven forge: the only machine that turns Cryosteel Blends into Cryosteel, 4 ingots per Blend. Needs Absolute cold: a Cold Plate with Liquid Helium under or in front of the controller, or beside a Heat Input Hatch."),
    # Fluid Expansion IV chat 2 (Biorefinery)
    ("biorefinery_complex", "Biorefinery Complex", "steel", 5, 5, 5, "biorefinery_casing",
     "Heated, shaft-driven plant chaining oil pressing, transesterification, fermentation and polycondensation: Plant Oil mix to Biodiesel and Glycerin, Glucose to Lactic Acid and Bioplastic, in bulk."),
    # Fluid Expansion IV chat 3 (Electronics chemistry)
    ("semiconductor_fab", "Semiconductor Fab", "titanium", 5, 4, 5, "semiconductor_casing",
     "Sealed Titanium fab: lithography, doping and epitaxy in bulk, and the only machine that dices doped wafers into Microchips and Logic Chips."),
    # Fluid Expansion IV chat 4 (Glass, ceramics and fibre)
    ("float_glass_plant", "Float Glass Plant", "steel", 5, 4, 5, "float_glass_casing",
     "Heated, shaft-driven plant that floats Molten Glass into Float Panes and draws it into glass filament by the thousand."),
    # Culinary chat 5: the kitchen's baking, frying, noodle, confectionery and drink machines in one big heated, shaft-driven batch
    ("food_factory", "Food Factory", "steel", 5, 4, 5, "food_factory_casing",
     "Heated, shaft-driven kitchen hall that bakes, fries, proofs, presses noodles, cooks sweets and steeps drinks in bulk: the same recipes and ratios as the single kitchen machines, up to four times a batch."),
    # Culinary II chat 6: the larder (cheese, pickles, cans) and the pressing / culturing stations in bulk
    ("dairy_cannery_plant", "Dairy & Cannery Plant", "steel", 5, 4, 5, "dairy_plant_casing",
     "Heated, shaft-driven plant that ages cheese and cured meats, cultures soy foods, pickles, cans and cold-presses oils and juices in bulk: the same recipes and ratios as the single machines, up to four times a batch."),
    # Deep Freeze chat 5: the first Cryosteel-tier structure and the bulk Flash Freezer
    ("superconductor_foundry", "Superconductor Foundry", "cryosteel", 5, 5, 5, "superconductor_casing",
     "Helium-chilled Cryosteel foundry: winds Superconducting Coils and builds Superconducting Magnets from Cryosteel Sheet Blocks, coils, an Ice Mechanism and a Cryo Mechanism. Needs Absolute cold from a Cold Plate with Liquid Helium."),
    ("deep_freeze_hall", "Deep Freeze Hall", "titanium", 5, 4, 7, "deep_freeze_casing",
     "Shaft-driven freezer hall: the Flash Freezer's recipes and ratios in bulk, up to eight times a batch at Titanium tier. Needs Cryogenic cold from a Cold Plate with Liquid Nitrogen (or Helium)."),
    ("fountain_works", "Fountain Works", "cast_iron", 5, 3, 5, "fountain_casing",
     "Shaft-driven Bronze water works: strains Silt Water and spins Bronze rings and sleeves in bulk."),
]

TIER_COLORS = {
    "frontier": ((156, 122, 84), (92, 68, 46)),
    "cast_iron": ((86, 91, 99), (52, 56, 62)),
    "steel": ((107, 119, 133), (64, 74, 86)),
    "titanium": ((157, 176, 184), (96, 116, 126)),
    "carbon_steel": ((60, 76, 108), (34, 44, 66)),
    "blazesteel": ((217, 100, 50), (120, 48, 22)),
    "cryosteel": ((168, 220, 240), (70, 126, 168)),
}


# New structures: multiblocks_table.py (one entry each), merged into the tables above
sys.path[:0] = [str(ROOT / "tools"), str(ROOT / "tools/tables"), str(pathlib.Path(__file__).resolve().parent)]
import tables_common as tc  # noqa: E402
from multiblocks_table import NEW_MULTIBLOCKS  # noqa: E402
from pathlib import Path

# Recipes that share a grid get their signature item back when this script exits (tools/recipe_variants.py).
sys.path.insert(0, str(Path(__file__).resolve().parents[1]))
import recipe_variants  # noqa: E402,F401

NEW_WALLS = {m["wall"]["id"]: m["wall"] for m in NEW_MULTIBLOCKS if isinstance(m["wall"], dict)}
WALLS.update({wid: (w["base"], w["dark"], w["style"]) for wid, w in NEW_WALLS.items()})


def wall_of(m):
    return m["wall"]["id"] if isinstance(m["wall"], dict) else m["wall"]


MULTIBLOCKS += [(m["id"], m["name"], m["tier"], *m["size"], wall_of(m), m["summary"]) for m in NEW_MULTIBLOCKS]


def write_json(path: pathlib.Path, data):
    path.parent.mkdir(parents=True, exist_ok=True)
    path.write_text(json.dumps(data, indent=2) + "\n")


def make_wall_texture(path: pathlib.Path, base, dark, style):
    path.parent.mkdir(parents=True, exist_ok=True)
    mode = "RGBA"
    img = Image.new(mode, (16, 16), (*base, 255) if style != "glass" else (*base, 110))
    d = ImageDraw.Draw(img)
    if style == "brick":
        for y in range(0, 16, 4):
            d.line([(0, y), (15, y)], fill=(*dark, 255))
            off = 4 if (y // 4) % 2 else 0
            for x in range(off, 16, 8):
                d.line([(x, y), (x, y + 3)], fill=(*dark, 255))
    elif style == "slat":
        for y in range(0, 16, 3):
            d.line([(0, y), (15, y)], fill=(*dark, 255))
    elif style == "rib":
        for x in (0, 5, 10, 15):
            d.line([(x, 0), (x, 15)], fill=(*dark, 255))
        d.rectangle([0, 0, 15, 15], outline=(*dark, 255))
    elif style == "rivet":
        d.rectangle([0, 0, 15, 15], outline=(*dark, 255))
        for p in ((2, 2), (13, 2), (2, 13), (13, 13)):
            d.point(p, fill=(220, 224, 228, 255))
    elif style == "panel":
        d.rectangle([0, 0, 15, 15], outline=(*dark, 255))
        d.rectangle([3, 3, 12, 12], outline=(*dark, 255))
    elif style == "glass":
        d.rectangle([0, 0, 15, 15], outline=(*dark, 255))
        d.line([(3, 12), (12, 3)], fill=(235, 250, 255, 190))
    elif style == "truss":
        d.rectangle([0, 0, 15, 15], outline=(*dark, 255))
        d.line([(0, 0), (15, 15)], fill=(*dark, 255))
        d.line([(15, 0), (0, 15)], fill=(*dark, 255))
    tc.g.save_png(path, img)


def make_hatch_texture(path: pathlib.Path, frame, accent):
    path.parent.mkdir(parents=True, exist_ok=True)
    img = Image.new("RGBA", (16, 16), (*frame, 255))
    d = ImageDraw.Draw(img)
    darker = tuple(max(0, c - 35) for c in frame)
    d.rectangle([0, 0, 15, 15], outline=(*darker, 255))
    d.rectangle([3, 3, 12, 12], fill=(38, 42, 48, 255), outline=(*accent, 255))
    d.rectangle([6, 6, 9, 9], fill=(*accent, 255))
    tc.g.save_png(path, img)


def make_controller_front(path: pathlib.Path, base, dark, state):
    path.parent.mkdir(parents=True, exist_ok=True)
    img = Image.new("RGBA", (16, 16), (*base, 255))
    d = ImageDraw.Draw(img)
    d.rectangle([0, 0, 15, 15], outline=(*dark, 255))
    d.rectangle([2, 2, 13, 9], fill=(28, 32, 38, 255), outline=(*dark, 255))
    lamp = (200, 50, 50, 255) if state == "off" else (240, 190, 50, 255) if state == "formed" else (70, 230, 110, 255)
    d.rectangle([4, 4, 11, 7], fill=lamp)
    d.rectangle([3, 11, 12, 13], fill=(*dark, 255))
    tc.g.save_png(path, img)


def make_item_texture(path: pathlib.Path, color, shape):
    path.parent.mkdir(parents=True, exist_ok=True)
    img = Image.new("RGBA", (16, 16), (0, 0, 0, 0))
    d = ImageDraw.Draw(img)
    dark = tuple(max(0, c - 50) for c in color)
    if shape == "link":
        d.rectangle([7, 2, 8, 13], fill=(70, 76, 84, 255), outline=(36, 40, 44, 255))
        d.rectangle([5, 1, 10, 4], fill=(60, 220, 200, 255), outline=(30, 120, 110, 255))
        d.line([(6, 13), (9, 13)], fill=(36, 40, 44, 255))
    elif shape == "projector":
        d.rectangle([4, 3, 11, 13], fill=(70, 76, 84, 255), outline=(36, 40, 44, 255))
        d.rectangle([5, 5, 10, 8], fill=(90, 220, 240, 255))
        d.line([(6, 1), (9, 1)], fill=(120, 240, 255, 255))
    else:
        d.rectangle([3, 3, 12, 12], fill=(*color, 255), outline=(*dark, 255))
        d.rectangle([6, 6, 9, 9], fill=(240, 246, 252, 255))
    tc.g.save_png(path, img)


def loot_table(block_id):
    write_json(DATA / f"loot_table/blocks/{block_id}.json", {
        "type": "minecraft:block",
        "pools": [{
            "rolls": 1,
            "bonus_rolls": 0,
            "entries": [{"type": "minecraft:item", "name": f"{MOD}:{block_id}"}],
            "conditions": [{"condition": "minecraft:survives_explosion"}],
        }],
    })


def gen_walls():
    pickaxe = []
    axe = []
    for wid, (base, dark, style) in WALLS.items():
        make_wall_texture(ASSETS / f"textures/block/multiblocks/{wid}.png", base, dark, style)
        write_json(ASSETS / f"blockstates/{wid}.json", {
            "variants": {"": {"model": f"{MOD}:block/multiblocks/{wid}"}}
        })
        model = {
            "parent": "minecraft:block/cube_all",
            "textures": {"all": f"{MOD}:block/multiblocks/{wid}"},
        }
        if style == "glass":
            model["render_type"] = "minecraft:translucent"
        write_json(ASSETS / f"models/block/multiblocks/{wid}.json", model)
        write_json(ASSETS / f"models/item/{wid}.json", {"parent": f"{MOD}:block/multiblocks/{wid}"})
        loot_table(wid)
        if style == "slat":
            axe.append(f"{MOD}:{wid}")
        else:
            pickaxe.append(f"{MOD}:{wid}")
    return pickaxe, axe


def gen_hatches():
    pickaxe = []
    for hid, _name, accent in HATCH_ROLES:
        variants = {}
        for tid, _tname, frame in HATCH_TIERS:
            tex_name = f"{hid}_{tid}"
            make_hatch_texture(ASSETS / f"textures/block/multiblocks/{tex_name}.png", frame, accent)
            write_json(ASSETS / f"models/block/multiblocks/{tex_name}.json", {
                "parent": "minecraft:block/cube_all",
                "textures": {"all": f"{MOD}:block/multiblocks/{tex_name}"},
            })
            variants[f"tier={tid}"] = {"model": f"{MOD}:block/multiblocks/{tex_name}"}
        write_json(ASSETS / f"blockstates/{hid}.json", {"variants": variants})
        write_json(ASSETS / f"models/item/{hid}.json", {"parent": f"{MOD}:block/multiblocks/{hid}_cast_iron"})
        loot_table(hid)
        pickaxe.append(f"{MOD}:{hid}")

    # Kinetic port
    variants = {}
    for tid, _tname, frame in HATCH_TIERS:
        tex_name = f"gm_kinetic_input_port_{tid}"
        make_hatch_texture(ASSETS / f"textures/block/multiblocks/{tex_name}.png", frame, (220, 180, 90))
        write_json(ASSETS / f"models/block/multiblocks/{tex_name}.json", {
            "parent": "minecraft:block/cube_all",
            "textures": {"all": f"{MOD}:block/multiblocks/{tex_name}"},
        })
        for axis in ("x", "y", "z"):
            rx = 90 if axis == "z" else 0
            ry = 90 if axis == "x" else 0
            variants[f"axis={axis},tier={tid}"] = {"model": f"{MOD}:block/multiblocks/{tex_name}", "x": rx, "y": ry}
    write_json(ASSETS / "blockstates/gm_kinetic_input_port.json", {"variants": variants})
    write_json(ASSETS / "models/item/gm_kinetic_input_port.json",
               {"parent": f"{MOD}:block/multiblocks/gm_kinetic_input_port_cast_iron"})
    loot_table("gm_kinetic_input_port")
    pickaxe.append(f"{MOD}:gm_kinetic_input_port")
    return pickaxe


def gen_controllers():
    pickaxe = []
    for mid, _name, tier, _w, _h, _d, wall_id, _summary in MULTIBLOCKS:
        cid = f"{mid}_controller"
        base, dark = TIER_COLORS[tier]
        for st in ("off", "formed", "active"):
            make_controller_front(ASSETS / f"textures/block/multiblocks/{cid}_{st}.png", base, dark, st)
            write_json(ASSETS / f"models/block/multiblocks/{cid}_{st}.json", {
                "parent": "minecraft:block/orientable",
                "textures": {
                    "top": f"{MOD}:block/multiblocks/{wall_id}",
                    "front": f"{MOD}:block/multiblocks/{cid}_{st}",
                    "side": f"{MOD}:block/multiblocks/{wall_id}",
                },
            })
        variants = {}
        for facing, ry in (("north", 0), ("east", 90), ("south", 180), ("west", 270)):
            for formed in ("false", "true"):
                for active in ("false", "true"):
                    st = "active" if active == "true" else "formed" if formed == "true" else "off"
                    variants[f"active={active},facing={facing},formed={formed}"] = {
                        "model": f"{MOD}:block/multiblocks/{cid}_{st}",
                        "y": ry,
                    }
        write_json(ASSETS / f"blockstates/{cid}.json", {"variants": variants})
        write_json(ASSETS / f"models/item/{cid}.json", {"parent": f"{MOD}:block/multiblocks/{cid}_off"})
        loot_table(cid)
        pickaxe.append(f"{MOD}:{cid}")
    return pickaxe


def gen_items():
    specs = [
        ("structure_projector", (90, 220, 240), "projector"),
        ("gm_link_tool", (60, 220, 200), "link"),
        ("steel_hatch_upgrade", (120, 136, 152), "kit"),
        ("titanium_hatch_upgrade", (170, 192, 202), "kit"),
        ("carbon_steel_hatch_upgrade", (60, 76, 108), "kit"),
        ("blazesteel_hatch_upgrade", (220, 104, 52), "kit"),
        ("cryosteel_hatch_upgrade", (168, 220, 240), "kit"),
    ]
    for iid, color, shape in specs:
        make_item_texture(ASSETS / f"textures/item/{iid}.png", color, shape)
        write_json(ASSETS / f"models/item/{iid}.json", {
            "parent": "minecraft:item/generated",
            "textures": {"layer0": f"{MOD}:item/{iid}"},
        })


def update_mineable_tag(filename, entries):
    path = MC_TAGS / filename
    data = json.loads(path.read_text()) if path.exists() else {"replace": False, "values": []}
    s = set(data["values"])
    s.update(entries)
    data["values"] = sorted(s)
    write_json(path, data)


def gen_crafting_recipes():
    # Walls (respecting Pre-Bronze Frontier & Thermal gate & gated metal tags)
    wall_recipes = {
        "kiln_brick_wall": (["BB", "BB"], {"B": {"item": "minecraft:bricks"}}, 4),
        "slatted_timber_wall": (["PS", "SP"], {"P": {"tag": "minecraft:planks"}, "S": {"item": "minecraft:stick"}}, 4),
        "refractory_drum_casing": (["CB", "BC"], {"C": {"tag": f"{MOD}:gated/plates/cast_iron"}, "B": {"item": "minecraft:bricks"}}, 4),
        "cooling_concrete_shell": (["CG", "GC"], {"C": {"tag": f"{MOD}:gated/plates/cast_iron"}, "G": {"item": "minecraft:gravel"}}, 4),
        "silo_plate_wall": (["CI", "IC"], {"C": {"tag": f"{MOD}:gated/plates/cast_iron"}, "I": {"item": "minecraft:iron_ingot"}}, 4),
        "vacuum_vessel_casing": (["SG", "GS"], {"S": {"tag": f"{MOD}:gated/plates/steel"}, "G": {"item": "minecraft:glass"}}, 4),
        "fractionation_shell": (["SP", "PS"], {"S": {"tag": f"{MOD}:gated/plates/steel"}, "P": {"item": "create:fluid_pipe"}}, 4),
        "electrolytic_cell_block": (["SC", "CS"], {"S": {"tag": f"{MOD}:gated/plates/steel"}, "C": {"item": "minecraft:copper_ingot"}}, 4),
        "greenhouse_frame_glass": (["SG", "GS"], {"S": {"tag": f"{MOD}:gated/ingots/steel"}, "G": {"item": "minecraft:tinted_glass"}}, 4),
        "cryo_coldbox_casing": (["TG", "GT"], {"T": {"tag": f"{MOD}:gated/plates/titanium"}, "G": {"item": "minecraft:packed_ice"}}, 4),
        "trommel_drum_casing": (["TI", "IT"], {"T": {"tag": f"{MOD}:gated/plates/titanium"}, "I": {"item": "minecraft:iron_bars"}}, 4),
        "fusion_sinter_casing": (["BN", "NB"], {"B": {"tag": f"{MOD}:gated/plates/blazesteel"}, "N": {"item": "minecraft:nether_bricks"}}, 4),
        "turbine_hall_casing": (["BC", "CB"], {"B": {"tag": f"{MOD}:gated/plates/blazesteel"}, "C": {"item": "create:copper_casing"}}, 4),
        "derrick_steel_frame": (["BS", "SB"], {"B": {"tag": f"{MOD}:gated/plates/blazesteel"}, "S": {"item": "create:metal_girder"}}, 4),
        "carbon_forge_casing": (["CB", "BC"], {"C": {"tag": f"{MOD}:gated/plates/carbon_steel"}, "B": {"item": "minecraft:blast_furnace"}}, 4),
        "fountain_casing": (["BS", "SB"], {"B": {"tag": f"{MOD}:gated/plates/bronze"}, "S": {"item": "minecraft:stone_bricks"}}, 4),
        "lagging_panel": (["CW", "WC"], {"C": {"tag": f"{MOD}:gated/plates/cast_iron"}, "W": {"tag": "minecraft:wool"}}, 4),
        "salt_pan_wall": (["SB", "BS"], {"S": {"item": f"{MOD}:salt_block"}, "B": {"item": "minecraft:bricks"}}, 4),
        "tannery_wall": (["PL", "LP"], {"P": {"tag": "minecraft:planks"}, "L": {"item": "minecraft:leather"}}, 4),
        "sawmill_hall_casing": (["CP", "PC"], {"C": {"tag": f"{MOD}:gated/plates/cast_iron"}, "P": {"tag": "minecraft:planks"}}, 4),
        "foundry_floor_casing": (["CS", "SC"], {"C": {"tag": f"{MOD}:gated/plates/cast_iron"}, "S": {"item": "minecraft:sand"}}, 4),
        "desalination_casing": (["SP", "PS"], {"S": {"tag": f"{MOD}:gated/plates/steel"}, "P": {"item": "minecraft:prismarine_bricks"}}, 4),
        "polymer_reactor_casing": (["ST", "TS"], {"S": {"tag": f"{MOD}:gated/plates/steel"}, "T": {"item": "minecraft:orange_terracotta"}}, 4),
        "synthesis_loop_casing": (["TP", "PT"], {"T": {"tag": f"{MOD}:gated/plates/titanium"}, "P": {"item": "create:fluid_pipe"}}, 4),
        "cleanroom_panel": (["TQ", "QT"], {"T": {"tag": f"{MOD}:gated/plates/titanium"}, "Q": {"item": "minecraft:quartz_block"}}, 4),
        "plasma_vitrifier_casing": (["TO", "OT"], {"T": {"tag": f"{MOD}:gated/plates/titanium"}, "O": {"item": "minecraft:obsidian"}}, 4),
        "cementation_hall_casing": (["CB", "BC"], {"C": {"tag": f"{MOD}:gated/plates/carbon_steel"}, "B": {"item": "minecraft:blackstone"}}, 4),
        "annealing_hall_casing": (["CT", "TC"], {"C": {"tag": f"{MOD}:gated/plates/carbon_steel"}, "T": {"item": "minecraft:blue_terracotta"}}, 4),
        "isostatic_press_casing": (["CA", "AC"], {"C": {"tag": f"{MOD}:gated/plates/carbon_steel"}, "A": {"item": "create:andesite_casing"}}, 4),
        "heliostat_tower_casing": (["BG", "GB"], {"B": {"tag": f"{MOD}:gated/plates/blazesteel"}, "G": {"item": "minecraft:glass"}}, 4),
        "cryo_forge_casing": (["BI", "IB"], {"B": {"tag": f"{MOD}:gated/plates/blazesteel"}, "I": {"item": "minecraft:blue_ice"}}, 4),
        "biorefinery_casing": (["SM", "MS"], {"S": {"tag": f"{MOD}:gated/plates/steel"}, "M": {"item": "minecraft:mossy_stone_bricks"}}, 4),
        "semiconductor_casing": (["TQ", "QT"], {"T": {"tag": f"{MOD}:gated/plates/titanium"}, "Q": {"item": "minecraft:smooth_quartz"}}, 4),
        "float_glass_casing": (["SG", "GS"], {"S": {"tag": f"{MOD}:gated/plates/steel"}, "G": {"item": "minecraft:glass"}}, 4),
        "food_factory_casing": (["ST", "TS"], {"S": {"tag": f"{MOD}:gated/plates/steel"}, "T": {"item": "minecraft:white_terracotta"}}, 4),
        "dairy_plant_casing": (["ST", "TS"], {"S": {"tag": f"{MOD}:gated/plates/steel"}, "T": {"item": "minecraft:light_blue_terracotta"}}, 4),
        # Deep Freeze chat 5: Cryosteel plates + Cryo Insulation Panels; Titanium plates + Insulated Glass (both cold-gated inputs)
        "superconductor_casing": (["CI", "IC"], {"C": {"tag": f"{MOD}:gated/plates/cryosteel"}, "I": {"item": f"{MOD}:cryo_insulation_panel"}}, 4),
        "deep_freeze_casing": (["TG", "GT"], {"T": {"tag": f"{MOD}:gated/plates/titanium"}, "G": {"item": f"{MOD}:insulated_glass"}}, 4),
        **{wid: (w["craft"][0], {k: tc.g.ing(tc.one(v)) for k, v in w["craft"][1].items()},
                 w["craft"][2] if len(w["craft"]) > 2 else 4) for wid, w in NEW_WALLS.items()},
    }
    for wid, (pat, key, count) in wall_recipes.items():
        write_json(DATA / f"recipe/crafting/multiblocks/{wid}.json", {
            "type": "minecraft:crafting_shaped",
            "pattern": pat,
            "key": key,
            "result": {"id": f"{MOD}:{wid}", "count": count},
        })

    # Shared hatches (Thermal-gated via Cast Iron plates & Thermal Mechanism)
    hatch_keys = {
        "gm_item_input_hatch": {"item": "minecraft:hopper"},
        "gm_item_output_hatch": {"item": "minecraft:barrel"},
        "gm_fluid_input_hatch": {"item": "create:fluid_pipe"},
        "gm_fluid_output_hatch": {"item": "create:fluid_tank"},
        "gm_maintenance_hatch": {"item": "create:wrench"},
        "gm_redstone_port": {"item": "minecraft:comparator"},
        "gm_kinetic_input_port": {"item": "create:shaft"},
        "gm_parallel_hatch": {"item": "minecraft:crafter"},
        "gm_muffler_hatch": {"item": "create:chute"},
        "gm_heat_input_hatch": {"item": f"{MOD}:heat_pipe"},
        "gm_recipe_lock_hatch": {"item": "minecraft:name_tag"},
        "gm_link_bus": {"item": "minecraft:ender_eye"},
        "gm_economizer_hatch": {"item": "minecraft:cauldron"},
        "gm_catalyst_basket": {"item": "minecraft:composter"},
        "gm_auto_feeder_hatch": {"item": "create:brass_funnel"},
        "gm_ash_trap": {"item": "minecraft:smoker"},
        "gm_supply_hatch": {"item": "create:package_filter"},
        "gm_dispatch_hatch": {"item": "create:package_frogport"},
        "gm_fluid_supply_hatch": {"item": "create:smart_fluid_pipe"},
        "gm_maintenance_bin": {"item": "create:item_vault"},
    }
    # Supply Chain chat 5: the ordering hatches also take a Logistics Mechanism in the bottom row
    logistics_hatches = ("gm_supply_hatch", "gm_dispatch_hatch", "gm_fluid_supply_hatch", "gm_maintenance_bin")
    for hid, center in hatch_keys.items():
        keys = {
            "P": {"tag": f"{MOD}:gated/plates/cast_iron"},
            "M": {"item": f"{MOD}:thermal_mechanism"},
            "C": center,
        }
        if hid in logistics_hatches:
            keys["L"] = {"item": f"{MOD}:logistics_mechanism"}
        write_json(DATA / f"recipe/crafting/multiblocks/{hid}.json", {
            "type": "minecraft:crafting_shaped",
            "pattern": ["PMP", "PCP", "PLP" if hid in logistics_hatches else "PPP"],
            "key": keys,
            "result": {"id": f"{MOD}:{hid}", "count": 2},
        })

    # Upgrade kits + Structure Projector
    write_json(DATA / "recipe/crafting/multiblocks/structure_projector.json", {
        "type": "minecraft:crafting_shaped",
        "pattern": [" G ", "RMR", " P "],
        "key": {
            "G": {"item": "minecraft:glass_pane"},
            "R": {"item": "minecraft:redstone"},
            "M": {"item": f"{MOD}:andesite_mechanism"},
            "P": {"tag": "c:plates/iron"},
        },
        "result": {"id": f"{MOD}:structure_projector", "count": 1},
    })
    write_json(DATA / "recipe/crafting/multiblocks/gm_link_tool.json", {
        "type": "minecraft:crafting_shaped",
        "pattern": [" E ", "RMR", " P "],
        "key": {
            "E": {"item": "minecraft:ender_eye"},
            "R": {"item": "minecraft:redstone"},
            "M": {"item": f"{MOD}:andesite_mechanism"},
            "P": {"tag": "c:plates/iron"},
        },
        "result": {"id": f"{MOD}:gm_link_tool", "count": 1},
    })
    write_json(DATA / "tags/item/gm_catalysts.json", {
        "replace": False,
        "values": ["minecraft:blaze_powder", "minecraft:glowstone_dust"],
    })
    for tid, metal in (("steel", "steel"), ("titanium", "titanium"), ("carbon_steel", "carbon_steel"),
                       ("blazesteel", "blazesteel"), ("cryosteel", "cryosteel")):
        write_json(DATA / f"recipe/crafting/multiblocks/{tid}_hatch_upgrade.json", {
            "type": "minecraft:crafting_shaped",
            "pattern": [" P ", "PMP", " P "],
            "key": {
                "P": {"tag": f"{MOD}:gated/plates/{metal}"},
                # the Cryosteel kit takes the Cryosteel gate item (chat 2); the others take a Thermal Mechanism
                "M": {"item": f"{MOD}:{'cryo' if tid == 'cryosteel' else 'thermal'}_mechanism"},
            },
            "result": {"id": f"{MOD}:{tid}_hatch_upgrade", "count": 1},
        })

    # Controllers (Frontier uses zero Bronze/Cast Iron/Steel/Thermal!)
    tier_sheet = {
        "frontier": {"item": "minecraft:bricks"},
        "cast_iron": {"item": f"{MOD}:cast_iron_sheet_block"},
        "steel": {"item": f"{MOD}:steel_sheet_block"},
        "titanium": {"item": f"{MOD}:titanium_sheet_block"},
        "carbon_steel": {"item": f"{MOD}:carbon_steel_sheet_block"},
        "blazesteel": {"item": f"{MOD}:blazesteel_sheet_block"},
        "cryosteel": {"item": f"{MOD}:cryosteel_sheet_block"},
    }
    # Deep Freeze chat 5: the cold structures take a cold mechanism instead of the Thermal Mechanism (both are built on one)
    controller_mech = {"superconductor_foundry": "cryo_mechanism", "deep_freeze_hall": "ice_mechanism",
                       **{m["id"]: m["mechanism"] for m in NEW_MULTIBLOCKS if "mechanism" in m}}
    for mid, _name, tier, _w, _h, _d, wall_id, _summary in MULTIBLOCKS:
        mech = f"{MOD}:andesite_mechanism" if tier == "frontier" else f"{MOD}:{controller_mech.get(mid, 'thermal_mechanism')}"
        write_json(DATA / f"recipe/crafting/multiblocks/{mid}_controller.json", {
            "type": "minecraft:crafting_shaped",
            "pattern": ["WSW", "SMS", "WSW"],
            "key": {
                "W": {"item": f"{MOD}:{wall_id}"},
                "S": tier_sheet[tier],
                "M": {"item": mech},
            },
            "result": {"id": f"{MOD}:{mid}_controller", "count": 1},
        })


def gm_recipe(machine, name, items=None, fluid_in=None, results=None, fluid_out=None, time=160, heat="none"):
    all_ingredients = list(items or [])
    for fi in (fluid_in or []):
        all_ingredients.append({
            "type": "neoforge:single",
            "fluid": fi["fluid"],
            "amount": fi["amount"],
        })
    all_results = list(results or [])
    for fo in (fluid_out or []):
        all_results.append(fo)
    data = {
        "type": f"{MOD}:grand_multiblock",
        "machine": machine,
        "ingredients": all_ingredients,
        "results": all_results,
        "processing_time": time,
        "heat_requirement": heat,
    }
    write_json(DATA / f"recipe/grand_multiblock/{machine}/{name}.json", data)


def scaled_copy(machine, src, name, factor, extra_fluids=None, heat=None, time=None):
    """A Grand recipe copied from a single-machine recipe `src` (relative to recipe/): every item entry repeated
    `factor` times, fluid amounts and result counts x factor, so the ratios are exactly the single machine's."""
    data = json.loads((DATA / f"recipe/{src}.json").read_text())
    ingredients = []
    fluids = []
    for ing in data["ingredients"]:
        if "fluid" in ing:
            fluids.append({**ing, "amount": ing["amount"] * factor})
        else:
            ingredients.extend([dict(ing) for _ in range(factor)])
    fluids.extend(extra_fluids or [])
    results = []
    for res in data["results"]:
        if "fluid" in res or "amount" in res:
            results.append({**res, "amount": res.get("amount", 0) * factor})
        else:
            results.append({**res, "count": res.get("count", 1) * factor} if "chance" not in res else dict(res))
    assert len(ingredients) <= 9 and len(fluids) <= 2, (src, len(ingredients), len(fluids))
    write_json(DATA / f"recipe/grand_multiblock/{machine}/{name}.json", {
        "type": f"{MOD}:grand_multiblock",
        "machine": machine,
        "ingredients": ingredients + fluids,
        "results": results,
        "processing_time": time if time is not None else data.get("processing_time", 100),
        "heat_requirement": heat if heat is not None else data.get("heat_requirement", "none"),
    })


def gen_processing_recipes():
    # Tier 1: Frontier
    gm_recipe("charcoal_pit_mound", "charcoal_from_logs",
              items=[{"tag": "minecraft:logs"}] * 4,
              results=[{"id": "minecraft:charcoal", "count": 4}, {"id": f"{MOD}:wood_ash", "chance": 0.5}],
              fluid_out=[{"id": f"{MOD}:creosote", "amount": 100}], time=240)
    gm_recipe("brick_lime_kiln", "calcite_to_slag_co2",
              items=[{"item": "minecraft:calcite"}] * 2,
              results=[{"id": f"{MOD}:wood_ash", "count": 2}],
              fluid_out=[{"id": f"{MOD}:carbon_dioxide", "amount": 250}], time=180, heat="heated")
    gm_recipe("timber_dry_kiln", "dry_kelp_bulk",
              items=[{"item": "minecraft:kelp"}] * 4,
              results=[{"id": "minecraft:dried_kelp", "count": 4}], time=160)
    gm_recipe("timber_dry_kiln", "dry_clay_bulk",
              items=[{"item": "minecraft:clay_ball"}] * 4,
              results=[{"id": "minecraft:brick", "count": 4}], time=180)

    # More Multiblocks chat 3: Frontier (ratios of the single machines, scaled x4; nothing is multiplied)
    # Salt Pan Flats: the same Salt per mB as the Evaporator (2 per 1000 Seawater, 4 per 1000 Brine), no fuel, bulk
    gm_recipe("salt_pan_flats", "bake_seawater",
              fluid_in=[{"type": "fluid_stack", "fluid": f"{MOD}:seawater", "amount": 4000}],
              results=[{"id": f"{MOD}:salt", "count": 8}], time=1200)
    gm_recipe("salt_pan_flats", "bake_brine",
              fluid_in=[{"type": "fluid_stack", "fluid": f"{MOD}:brine", "amount": 4000}],
              results=[{"id": f"{MOD}:salt", "count": 16}], time=1200)
    # Rendering Shed: the Rendering Vat recipes x4
    gm_recipe("rendering_shed", "tallow_from_bone_bulk",
              items=[{"item": "minecraft:bone"}] * 8,
              fluid_in=[{"type": "fluid_stack", "fluid": "minecraft:water", "amount": 400}],
              results=[{"id": f"{MOD}:tallow", "count": 4}, {"id": "minecraft:bone_meal", "count": 16}],
              time=240, heat="heated")
    for meat in ("beef", "porkchop", "mutton"):
        gm_recipe("rendering_shed", f"tallow_from_{meat}_bulk",
                  items=[{"item": f"minecraft:{meat}"}] * 8,
                  fluid_in=[{"type": "fluid_stack", "fluid": "minecraft:water", "amount": 400}],
                  results=[{"id": f"{MOD}:tallow", "count": 8}], time=200, heat="heated")
    gm_recipe("rendering_shed", "tallow_from_rotten_flesh_bulk",
              items=[{"item": "minecraft:rotten_flesh"}] * 8,
              fluid_in=[{"type": "fluid_stack", "fluid": "minecraft:water", "amount": 200}],
              results=[{"id": f"{MOD}:tallow", "count": 2}, {"id": "minecraft:leather", "chance": 0.5},
                       {"id": "minecraft:leather", "chance": 0.5}],
              time=320, heat="heated")
    # Pitch Kiln: logs trade half their Charcoal for Tar
    gm_recipe("pitch_kiln", "tar_from_logs",
              items=[{"tag": "minecraft:logs"}] * 8,
              results=[{"id": "minecraft:charcoal", "count": 4}, {"id": f"{MOD}:wood_ash", "chance": 0.5}],
              fluid_out=[{"id": f"{MOD}:tar", "amount": 250}], time=220, heat="heated")
    gm_recipe("pitch_kiln", "pine_pitch",
              items=[{"item": "minecraft:spruce_log"}] * 8,
              results=[{"id": "minecraft:charcoal", "count": 4}, {"id": f"{MOD}:wood_ash", "chance": 0.5}],
              fluid_out=[{"id": f"{MOD}:tar", "amount": 400}], time=260, heat="heated")

    # Tier 2: Cast Iron
    # Sawmill Hall: the Sawmill recipe x4 per wood type (1 log -> 6 planks + 2 Sawdust)
    for wood, planks in (("oak", "oak"), ("spruce", "spruce"), ("birch", "birch"), ("jungle", "jungle"),
                         ("acacia", "acacia"), ("dark_oak", "dark_oak"), ("cherry", "cherry"),
                         ("mangrove", "mangrove")):
        gm_recipe("sawmill_hall", f"saw_{wood}_logs",
                  items=[{"item": f"minecraft:{wood}_log"}] * 4,
                  results=[{"id": f"minecraft:{planks}_planks", "count": 24}, {"id": f"{MOD}:sawdust", "count": 8}],
                  time=100)
    # Boiler House: lossy on purpose (Boiler Feedwater 1:1, plain Water 80%), the Turbine Hall gives back 90% Water
    gm_recipe("boiler_house", "boil_feedwater",
              fluid_in=[{"type": "fluid_stack", "fluid": f"{MOD}:boiler_feedwater", "amount": 1000}],
              fluid_out=[{"id": f"{MOD}:steam", "amount": 1000}], time=120, heat="heated")
    gm_recipe("boiler_house", "boil_water",
              fluid_in=[{"type": "fluid_stack", "fluid": "minecraft:water", "amount": 1000}],
              fluid_out=[{"id": f"{MOD}:steam", "amount": 800}], time=120, heat="heated")
    # Fountain Works: eight Strainer runs at once (chances become the rounded-down expected count), and the Caster x4
    gm_recipe("fountain_works", "strain_silt_water",
              fluid_in=[{"type": "fluid_stack", "fluid": f"{MOD}:silt_water", "amount": 4000}],
              results=[{"id": "minecraft:sand", "count": 4}, {"id": "minecraft:clay_ball", "count": 3},
                       {"id": f"{MOD}:river_silt", "count": 2}],
              fluid_out=[{"id": "minecraft:water", "amount": 3600}], time=400)
    for part in ("bronze_ring", "bronze_sleeve"):
        scaled_copy("fountain_works", f"centrifugal_casting/{part}", f"spin_{part}", 4)
    # Foundry Casting Floor: the Sand Caster recipes of Cast Iron products, x4 sand and x4 metal, same ratio, nothing extra
    for name, metal, count in (("cast_iron_pillar", 360, 8), ("cast_iron_checker_plate", 360, 8),
                               ("cast_iron_flange", 760, 24), ("cast_iron_bollard", 720, 12)):
        gm_recipe("foundry_casting_floor", f"pour_{name}",
                  items=[{"item": f"{MOD}:casting_sand"}] * 4,
                  fluid_in=[{"type": "fluid_stack", "fluid": f"{MOD}:molten_cast_iron", "amount": metal}],
                  results=[{"id": f"{MOD}:{name}", "count": count}], time=160)
    gm_recipe("rotary_drum_kiln", "gravel_to_slag",
              items=[{"item": "minecraft:gravel"}] * 4,
              results=[{"id": f"{MOD}:slag", "count": 4}],
              fluid_out=[{"id": f"{MOD}:carbon_dioxide", "amount": 200}], time=160, heat="heated")
    gm_recipe("cupola_melt_tower", "iron_scrap_remelt",
              items=[{"item": "minecraft:iron_nugget"}] * 9,
              results=[{"id": "minecraft:iron_ingot", "count": 1}, {"id": f"{MOD}:slag", "chance": 0.35}],
              time=140, heat="heated")
    gm_recipe("hyperbolic_cooling_tower", "condense_steam",
              fluid_in=[{"type": "fluid_stack", "fluid": f"{MOD}:geothermal_steam", "amount": 1000}],
              fluid_out=[{"id": "minecraft:water", "amount": 1000}], time=80)
    gm_recipe("hyperbolic_cooling_tower", "condense_boiler_steam",
              fluid_in=[{"type": "fluid_stack", "fluid": f"{MOD}:steam", "amount": 1000}],
              fluid_out=[{"id": "minecraft:water", "amount": 900}], time=80)

    # Tier 3: Steel & Chemical
    gm_recipe("vacuum_degassing_chamber", "degas_steel_billet",
              items=[{"tag": f"{MOD}:gated/ingots/steel"}],
              fluid_in=[{"type": "fluid_stack", "fluid": f"{MOD}:argon", "amount": 25}],
              results=[{"id": f"{MOD}:degassed_steel_billet", "count": 1}], time=120)
    gm_recipe("fractionation_column", "fractionate_crude",
              fluid_in=[{"type": "fluid_stack", "fluid": f"{MOD}:crude_oil", "amount": 1000}],
              fluid_out=[{"id": f"{MOD}:naphtha", "amount": 400}, {"id": f"{MOD}:diesel", "amount": 400}],
              time=140, heat="heated")
    gm_recipe("electrolytic_tankhouse", "electrolyze_brine",
              fluid_in=[{"type": "fluid_stack", "fluid": f"{MOD}:brine", "amount": 1000}],
              fluid_out=[{"id": f"{MOD}:chlorine", "amount": 500}, {"id": f"{MOD}:oxygen", "amount": 250}],
              time=120)
    gm_recipe("greenhouse_dome", "grow_wheat_bulk",
              items=[{"item": "minecraft:wheat_seeds"}],
              fluid_in=[{"type": "fluid_stack", "fluid": f"{MOD}:liquid_fertilizer", "amount": 100}],
              results=[{"id": "minecraft:wheat", "count": 8}, {"id": "minecraft:wheat_seeds", "count": 2}],
              time=200)
    gm_recipe("wastewater_basin", "treat_sewage",
              fluid_in=[{"type": "fluid_stack", "fluid": f"{MOD}:sewage", "amount": 1000}],
              results=[{"id": f"{MOD}:wood_ash", "chance": 0.5}],
              fluid_out=[{"id": "minecraft:water", "amount": 750}, {"id": f"{MOD}:biogas", "amount": 250}],
              time=160)

    # More Multiblocks chat 4: Steel. Same ratios as the single machines (x4); nothing is multiplied.
    # Desalination Plant: Osmosis x4 (membranes still used up) and a pumped flash-boil that gives Water AND half the Evaporator's Salt
    gm_recipe("desalination_plant", "osmosis_seawater",
              items=[{"item": f"{MOD}:membrane"}] * 4,
              fluid_in=[{"type": "fluid_stack", "fluid": f"{MOD}:seawater", "amount": 4000}],
              fluid_out=[{"id": "minecraft:water", "amount": 2400}, {"id": f"{MOD}:brine", "amount": 1600}], time=300)
    gm_recipe("desalination_plant", "osmosis_brackish",
              items=[{"item": f"{MOD}:membrane"}] * 4,
              fluid_in=[{"type": "fluid_stack", "fluid": f"{MOD}:brackish_water", "amount": 4000}],
              fluid_out=[{"id": "minecraft:water", "amount": 3200}, {"id": f"{MOD}:brine", "amount": 800}], time=300)
    gm_recipe("desalination_plant", "crystallize_brine",
              fluid_in=[{"type": "fluid_stack", "fluid": f"{MOD}:brine", "amount": 2000}],
              results=[{"id": f"{MOD}:salt", "count": 12}, {"id": f"{MOD}:halite_crystal", "count": 1}], time=400, heat="heated")
    gm_recipe("desalination_plant", "flash_seawater",
              fluid_in=[{"type": "fluid_stack", "fluid": f"{MOD}:seawater", "amount": 4000}],
              results=[{"id": f"{MOD}:salt", "count": 4}],
              fluid_out=[{"id": "minecraft:water", "amount": 1200}], time=400)
    gm_recipe("desalination_plant", "flash_brine",
              fluid_in=[{"type": "fluid_stack", "fluid": f"{MOD}:brine", "amount": 4000}],
              results=[{"id": f"{MOD}:salt", "count": 8}],
              fluid_out=[{"id": "minecraft:water", "amount": 1600}], time=400)
    # Polymerization Reactor: Polyethylene x4, Plastic Sheet = pellets x2 (Plate Die stamping), PVC x4, Naphtha = steam-cracked Ethylene only
    gm_recipe("polymerization_reactor", "polyethylene_bulk",
              fluid_in=[{"type": "fluid_stack", "fluid": f"{MOD}:ethylene", "amount": 4000}],
              results=[{"id": f"{MOD}:polyethylene_pellets", "count": 16}], time=200, heat="heated")
    gm_recipe("polymerization_reactor", "plastic_sheet_bulk",
              fluid_in=[{"type": "fluid_stack", "fluid": f"{MOD}:ethylene", "amount": 4000}],
              results=[{"id": f"{MOD}:plastic_sheet", "count": 32}], time=240, heat="heated")
    gm_recipe("polymerization_reactor", "pvc_resin_bulk",
              fluid_in=[{"type": "fluid_stack", "fluid": f"{MOD}:ethylene", "amount": 2000},
                        {"type": "fluid_stack", "fluid": f"{MOD}:chlorine", "amount": 2000}],
              results=[{"id": f"{MOD}:pvc_resin", "count": 8}], time=200, heat="heated")
    gm_recipe("polymerization_reactor", "polyethylene_from_naphtha",
              fluid_in=[{"type": "fluid_stack", "fluid": f"{MOD}:naphtha", "amount": 10000}],
              results=[{"id": f"{MOD}:polyethylene_pellets", "count": 16}], time=280, heat="heated")

    # Tier 4: Titanium
    gm_recipe("air_separation_plant", "cryo_air_separation",
              fluid_in=[{"type": "fluid_stack", "fluid": f"{MOD}:liquid_air", "amount": 1000}],
              fluid_out=[{"id": f"{MOD}:liquid_nitrogen", "amount": 700}, {"id": f"{MOD}:liquid_oxygen", "amount": 200}],
              time=160)
    gm_recipe("air_separation_plant", "cryo_argon_trace",
              fluid_in=[{"type": "fluid_stack", "fluid": f"{MOD}:liquid_nitrogen", "amount": 500}],
              fluid_out=[{"id": f"{MOD}:argon", "amount": 250}],
              time=180)
    gm_recipe("beneficiation_trommel", "wash_cobble_tailings",
              items=[{"item": "minecraft:cobblestone"}] * 4,
              fluid_in=[{"type": "fluid_stack", "fluid": "minecraft:water", "amount": 250}],
              results=[{"id": "minecraft:gravel", "count": 4}, {"id": f"{MOD}:slag", "chance": 0.25}],
              time=100)
    gm_recipe("pressure_autoclave_vat", "nitride_fortified_bulk",
              items=[{"tag": f"{MOD}:gated/ingots/steel"}, {"item": "minecraft:sugar"}],
              fluid_in=[{"type": "fluid_stack", "fluid": f"{MOD}:ammonia", "amount": 250}],
              results=[{"id": f"{MOD}:fortified_steel_ingot", "count": 1}],
              time=120, heat="heated")

    # More Multiblocks chat 4: Titanium
    # Ammonia Loop: the Haber ratios x4 (500 N : 1500 H -> 1000 NH3), fed with the Liquid Nitrogen of the Air Separation Plant
    gm_recipe("ammonia_loop", "haber_liquid_nitrogen",
              fluid_in=[{"type": "fluid_stack", "fluid": f"{MOD}:liquid_nitrogen", "amount": 2000},
                        {"type": "fluid_stack", "fluid": f"{MOD}:crude_hydrogen", "amount": 6000}],
              fluid_out=[{"id": f"{MOD}:ammonia", "amount": 4000}], time=240, heat="superheated")
    # Cleanroom Fab: exactly the parts and results of the Mechanism Fabricator recipe (read from fabricating/), so nothing is cheaper
    for mech in ("precision_mechanism", "logistics_mechanism", "thermal_mechanism"):
        fab = json.loads((DATA / f"recipe/fabricating/{mech}.json").read_text())
        items = [i for i in fab["ingredients"] if "fluid" not in i]
        fluids = [i for i in fab["ingredients"] if "fluid" in i]
        assert len(items) <= 9 and len(fluids) <= 2, mech
        data = {"type": f"{MOD}:grand_multiblock", "machine": "cleanroom_fab", "ingredients": fab["ingredients"],
                "results": fab["results"], "processing_time": fab.get("processing_time", 100), "heat_requirement": "none"}
        write_json(DATA / f"recipe/grand_multiblock/cleanroom_fab/fab_{mech}.json", data)
    # Plasma Vitrifier: Slag Glass mixing x4, Slag Gravel compacting x4, plus a sludge disposal; no recipe returns any metal
    gm_recipe("plasma_vitrifier", "vitrify_slag_glass",
              items=[{"tag": "c:sands"}] * 4,
              fluid_in=[{"type": "fluid_stack", "fluid": f"{MOD}:molten_slag", "amount": 1000}],
              results=[{"id": f"{MOD}:slag_glass", "count": 8}], time=180, heat="superheated")
    gm_recipe("plasma_vitrifier", "compact_slag_gravel",
              items=[{"item": f"{MOD}:slag"}] * 8,
              results=[{"id": f"{MOD}:slag_gravel", "count": 2}], time=160, heat="heated")
    gm_recipe("plasma_vitrifier", "vitrify_metallic_sludge",
              items=[{"item": f"{MOD}:metallic_sludge"}] * 4 + [{"tag": "c:sands"}] * 4,
              results=[{"id": f"{MOD}:slag_glass", "count": 4}], time=200, heat="superheated")

    # More Multiblocks chat 5: Carbon Steel. Everything is the single machine's recipe copied at generation time (items repeated,
    # fluids and results scaled), so nothing is cheaper and no metal is multiplied: bars/ingots/blanks go in 1:1.
    for stem in ("coke", "petroleum_coke", "carbon_black"):
        scaled_copy("cementation_hall", f"cementation/blister_steel_bar_{stem}", f"blister_steel_bar_{stem}", 4)
    scaled_copy("cementation_hall", "cementation/blister_steel_bar_charcoal", "blister_steel_bar_charcoal", 2)
    for stem in ("coolant", "brine", "water", "base_oil"):
        scaled_copy("argon_annealing_hall", f"quench_tempering/carbon_steel_ingot_{stem}", f"carbon_steel_ingot_{stem}", 4)
    scaled_copy("argon_annealing_hall", "tempering/spring_steel_ingot", "spring_steel_argon_anneal", 4,
                extra_fluids=[{"type": "neoforge:single", "fluid": f"{MOD}:argon", "amount": 200}], heat="heated", time=160)
    for src, name in (("isothermal_forging/titanium_forging_argon", "titanium_forging_argon"),
                      ("isothermal_forging/titanium_forging_molten_salt", "titanium_forging_molten_salt"),
                      ("pressure_forging/hardened_steel_gear", "hardened_steel_gear"),
                      ("plasma_nitriding/nitrided_steel_blank_ammonia", "nitrided_steel_blank_ammonia"),
                      ("plasma_nitriding/nitrided_carbon_steel_blank_ammonia", "nitrided_carbon_steel_blank_ammonia")):
        scaled_copy("hot_isostatic_press", src, name, 4, heat="heated" if src.startswith("pressure") else None)
    # Solar Salt Tower: loses 10 percent of the water and burns the Molten Salt, and the Turbine Hall has no power output anyway
    gm_recipe("solar_salt_tower", "superheated_steam_water",
              fluid_in=[{"type": "fluid_stack", "fluid": "minecraft:water", "amount": 2000},
                        {"type": "fluid_stack", "fluid": f"{MOD}:molten_salt", "amount": 250}],
              fluid_out=[{"id": f"{MOD}:superheated_steam", "amount": 1800}], time=200)
    gm_recipe("solar_salt_tower", "superheated_steam_feedwater",
              fluid_in=[{"type": "fluid_stack", "fluid": f"{MOD}:boiler_feedwater", "amount": 2000},
                        {"type": "fluid_stack", "fluid": f"{MOD}:molten_salt", "amount": 250}],
              fluid_out=[{"id": f"{MOD}:superheated_steam", "amount": 1900}], time=200)

    # Tier 5: Blazesteel
    gm_recipe("rotary_fusion_kiln", "sinter_slag_glass",
              items=[{"id": f"{MOD}:slag"} if False else {"item": f"{MOD}:slag"}] * 4,
              results=[{"id": "minecraft:obsidian", "count": 2}],
              fluid_out=[{"id": f"{MOD}:fuel_gas", "amount": 250}],
              time=160, heat="superheated")
    gm_recipe("steam_turbine_hall", "condense_power_steam",
              fluid_in=[{"type": "fluid_stack", "fluid": f"{MOD}:geothermal_steam", "amount": 1000}],
              fluid_out=[{"id": "minecraft:water", "amount": 900}],
              time=60)
    gm_recipe("steam_turbine_hall", "condense_boiler_steam",
              fluid_in=[{"type": "fluid_stack", "fluid": f"{MOD}:steam", "amount": 1000}],
              fluid_out=[{"id": "minecraft:water", "amount": 900}],
              time=60)
    gm_recipe("steam_turbine_hall", "condense_superheated_steam",
              fluid_in=[{"type": "fluid_stack", "fluid": f"{MOD}:superheated_steam", "amount": 1000}],
              fluid_out=[{"id": "minecraft:water", "amount": 900}],
              time=60)
    # Cryo Forge (Cryosteel chat 1): the ONLY consumer of a Cryosteel Blend (tools/gates.json "cryosteel"). One Blend holds
    # 4 Blazesteel Ingots and gives 4 Cryosteel Ingots or Sheets: strictly 1:1, no metal gained. Liquid Nitrogen quenches and
    # boils off 1:2 (the Cold Plates give the Absolute cold, MultiblockDef.coldRequirement).
    blend = {"item": f"{MOD}:cryosteel_blend"}
    ln2 = {"type": "fluid_stack", "fluid": f"{MOD}:liquid_nitrogen", "amount": 1000}
    gm_recipe("cryo_forge", "cryosteel_ingots", items=[blend] * 4, fluid_in=[ln2],
              results=[{"id": f"{MOD}:cryosteel_ingot", "count": 16}],
              fluid_out=[{"id": f"{MOD}:nitrogen", "amount": 2000}], time=240)
    gm_recipe("cryo_forge", "cryosteel_sheets", items=[blend] * 4, fluid_in=[ln2],
              results=[{"id": f"{MOD}:cryosteel_sheet", "count": 16}],
              fluid_out=[{"id": f"{MOD}:nitrogen", "amount": 2000}], time=320)
    # Bulk casting: 4 sheet blocks from 3240 mB Molten Cryosteel (810 mB each, as in a Block Mold)
    gm_recipe("cryo_forge", "cryosteel_sheet_block_cast",
              fluid_in=[{"type": "fluid_stack", "fluid": f"{MOD}:molten_cryosteel", "amount": 3240},
                        {"type": "fluid_stack", "fluid": f"{MOD}:liquid_nitrogen", "amount": 500}],
              results=[{"id": f"{MOD}:cryosteel_sheet_block", "count": 4}],
              fluid_out=[{"id": f"{MOD}:nitrogen", "amount": 1000}], time=200)

    # Superconductor Foundry (Deep Freeze chat 5): Absolute cold. The coil is the Superconductor Winder's recipe unchanged (the tier's
    # batch does the bulk); the magnet holds the SAME inputs as the sequenced assembly (sheet block, 2 coils, 250 mB Helium, Ice
    # Mechanism, Cryo Mechanism), so the Foundry only automates it: nothing is cheaper and no metal is gained.
    scaled_copy("superconductor_foundry", "superconductor_winding/superconducting_coil", "superconducting_coil_wound", 1)
    gm_recipe("superconductor_foundry", "superconducting_magnet_built",
              items=[{"item": f"{MOD}:cryosteel_sheet_block"}, {"item": f"{MOD}:superconducting_coil"},
                     {"item": f"{MOD}:superconducting_coil"}, {"item": f"{MOD}:ice_mechanism"}, {"item": f"{MOD}:cryo_mechanism"}],
              fluid_in=[{"type": "fluid_stack", "fluid": f"{MOD}:liquid_helium", "amount": 250}],
              results=[{"id": f"{MOD}:superconducting_magnet", "count": 1}], time=500)
    # Deep Freeze Hall: every Flash Freezer recipe unchanged (the Titanium batch multiplies the runs)
    for src in sorted((DATA / "recipe/flash_freezing").glob("*.json")):
        scaled_copy("deep_freeze_hall", f"flash_freezing/{src.stem}", f"{src.stem}_bulk", 1)

    # 0 metal multiplication: consumes deep rock / coolant, yields stone/slag/brine/crude traces ONLY
    gm_recipe("deep_core_rig", "deep_core_extraction",
              items=[{"item": "minecraft:cobblestone"}] * 2,
              fluid_in=[{"type": "fluid_stack", "fluid": f"{MOD}:coolant", "amount": 250}],
              results=[{"id": "minecraft:deepslate", "count": 4}, {"id": f"{MOD}:slag", "count": 2}],
              fluid_out=[{"id": f"{MOD}:crude_oil", "amount": 250}, {"id": f"{MOD}:brine", "amount": 250}],
              time=200)

    # Biorefinery Complex (Fluid Expansion IV chat 2): the frame chain (Oil Expeller, Transesterifier, Distillation, Fermentation Hall,
    # Bioplastic Polymerizer) x4, with the Distillation steps folded in; nothing is multiplied and no metal is involved.
    # Biodiesel: 4 x (1300 mix -> 950 Biodiesel + 175 Glycerin). Tallow: 8 Tallow + 400 Methoxide -> 760 Biodiesel + 140 Glycerin
    # (the frame chain's 8 x (100 crude Biodiesel + 25 crude Glycerin), distilled). Seeds: one Oil Expeller batch (an item recipe holds 9 inputs).
    gm_recipe("biorefinery_complex", "biodiesel_bulk",
              fluid_in=[{"type": "fluid_stack", "fluid": f"{MOD}:oil_methoxide_mix", "amount": 5200}],
              fluid_out=[{"id": f"{MOD}:biodiesel", "amount": 3800}, {"id": f"{MOD}:glycerin", "amount": 700}],
              time=300, heat="heated")
    gm_recipe("biorefinery_complex", "tallow_biodiesel_bulk",
              items=[{"item": f"{MOD}:tallow"}] * 8,
              fluid_in=[{"type": "fluid_stack", "fluid": f"{MOD}:methoxide_solution", "amount": 400}],
              fluid_out=[{"id": f"{MOD}:biodiesel", "amount": 760}, {"id": f"{MOD}:glycerin", "amount": 140}],
              time=240, heat="heated")
    gm_recipe("biorefinery_complex", "seed_press_bulk",
              items=[{"tag": "c:seeds"}] * 8,
              results=[{"id": f"{MOD}:press_cake", "count": 2}],
              fluid_out=[{"id": f"{MOD}:plant_oil", "amount": 360}], time=120)
    gm_recipe("biorefinery_complex", "lactic_fermentation_bulk",
              fluid_in=[{"type": "fluid_stack", "fluid": f"{MOD}:glucose_solution", "amount": 4000}],
              fluid_out=[{"id": f"{MOD}:lactic_acid", "amount": 2400}, {"id": f"{MOD}:stillage", "amount": 1000}],
              time=400)
    gm_recipe("biorefinery_complex", "pla_bulk",
              fluid_in=[{"type": "fluid_stack", "fluid": f"{MOD}:lactic_acid", "amount": 4000}],
              results=[{"id": f"{MOD}:pla_pellets", "count": 32}], time=300, heat="heated")

    # Semiconductor Fab (Fluid Expansion IV chat 3): the frame chain (Coater, Lithography Cell, Wet Etch Bench, Doping Chamber) folded
    # into single steps at 8 wafers a batch, plus the only two chip recipes. No metal comes out (a golden sheet goes in).
    wafer = lambda n: [{"item": f"{MOD}:" + n}] * 8
    gm_recipe("semiconductor_fab", "lithography_bulk", items=wafer("silicon_wafer"),
              fluid_in=[{"type": "fluid_stack", "fluid": f"{MOD}:photoresist", "amount": 400},
                        {"type": "fluid_stack", "fluid": f"{MOD}:neon", "amount": 200}],
              results=[{"id": f"{MOD}:patterned_wafer", "count": 8}], time=300)
    gm_recipe("semiconductor_fab", "n_well_bulk", items=wafer("patterned_wafer"),
              fluid_in=[{"type": "fluid_stack", "fluid": f"{MOD}:buffered_oxide_etch", "amount": 400},
                        {"type": "fluid_stack", "fluid": f"{MOD}:phosphine", "amount": 200}],
              results=[{"id": f"{MOD}:n_doped_wafer", "count": 8}], time=400, heat="heated")
    gm_recipe("semiconductor_fab", "p_well_bulk", items=wafer("patterned_wafer"),
              fluid_in=[{"type": "fluid_stack", "fluid": f"{MOD}:buffered_oxide_etch", "amount": 400},
                        {"type": "fluid_stack", "fluid": f"{MOD}:diborane", "amount": 200}],
              results=[{"id": f"{MOD}:p_doped_wafer", "count": 8}], time=400, heat="heated")
    gm_recipe("semiconductor_fab", "epitaxy_bulk", items=wafer("silicon_wafer"),
              fluid_in=[{"type": "fluid_stack", "fluid": f"{MOD}:silane", "amount": 400}],
              results=[{"id": f"{MOD}:epitaxial_wafer", "count": 8}], time=400, heat="heated")
    gm_recipe("semiconductor_fab", "microchip_dicing",
              items=[{"item": f"{MOD}:n_doped_wafer"}] * 4 + [{"item": f"{MOD}:p_doped_wafer"}] * 4 + [{"item": "create:golden_sheet"}],
              fluid_in=[{"type": "fluid_stack", "fluid": f"{MOD}:argon", "amount": 300}],
              results=[{"id": f"{MOD}:microchip", "count": 16}], time=300)
    gm_recipe("semiconductor_fab", "logic_chip_dicing",
              items=[{"item": f"{MOD}:epitaxial_wafer"}] * 2 + [{"item": f"{MOD}:n_doped_wafer"}] * 3
              + [{"item": f"{MOD}:p_doped_wafer"}] * 3 + [{"item": "create:golden_sheet"}],
              fluid_in=[{"type": "fluid_stack", "fluid": f"{MOD}:argon", "amount": 300}],
              results=[{"id": f"{MOD}:logic_chip", "count": 4}], time=400)

    # Float Glass Plant (Fluid Expansion IV chat 4): the Float Glass Line and the Fibre Spinneret in bulk. Slightly under the frame rates
    # per bucket (nothing is multiplied); the Plant's gain is one big batch with no segments to build.
    mg = lambda fluid, amount: [{"type": "fluid_stack", "fluid": f"{MOD}:{fluid}", "amount": amount}]
    gm_recipe("float_glass_plant", "float_pane_bulk", fluid_in=mg("molten_glass", 8000),
              results=[{"id": f"{MOD}:float_pane", "count": 30}], time=300, heat="heated")
    gm_recipe("float_glass_plant", "glass_filament_bulk", fluid_in=mg("molten_glass", 4000),
              results=[{"id": f"{MOD}:glass_filament", "count": 40}], time=400, heat="heated")
    gm_recipe("float_glass_plant", "nylon_filament_bulk", fluid_in=mg("nylon_melt", 4000),
              results=[{"id": f"{MOD}:nylon_filament", "count": 40}], time=400, heat="heated")
    gm_recipe("float_glass_plant", "polyester_filament_bulk", fluid_in=mg("polyester_melt", 4000),
              results=[{"id": f"{MOD}:polyester_filament", "count": 40}], time=400, heat="heated")


    # Food Factory (Culinary chat 5): the single kitchen machines' own recipes copied with every item entry repeated (up to 9 items), fluids and
    # results scaled by the same factor, so the ratios are exactly the single machine's and nothing is multiplied. Heat as the source recipe.
    for src, factor in (
            ("proofing/culinary/risen_dough", 4), ("baking/culinary/baguette", 4), ("baking/culinary/croissant", 4),
            ("baking/culinary/garlic_bread", 4), ("baking/culinary/cinnamon_roll", 4), ("baking/culinary/cornbread", 3),
            ("baking/culinary/pretzel", 4), ("baking/culinary/pizza_margherita", 3), ("baking/culinary/meat_pizza", 3),
            ("frying/culinary/french_fries", 4), ("frying/culinary/doughnut", 4), ("frying/culinary/onion_rings", 4),
            ("frying/culinary/fried_chicken", 4), ("noodle_pressing/culinary/raw_pasta", 4),
            ("noodle_pressing/culinary/raw_rice_noodles", 3), ("confectionery/culinary/chocolate_bar", 3),
            ("confectionery/culinary/caramel", 3), ("confectionery/culinary/hard_candy", 3),
            ("tea_pressing/culinary/green_tea", 4), ("tea_pressing/culinary/hot_chocolate", 3)):
        name = src.split("/")[-1]
        scaled_copy("food_factory", src, name + "_bulk", factor)

    # Dairy & Cannery Plant (Culinary II chat 6): the same copy of the single machines' recipes (cheese cave, culturing crock, pickling crock,
    # canning line, cold press). 3 item entries -> x3 (9 items), 2 -> x4, 1 -> x4; nothing is multiplied, the Plant only saves runs.
    for src, factor in (
            [("cheese_aging/culinary/" + n, 4 if n in ("aged_cheddar", "cured_ham", "gouda", "pepper_jack") else 3)
             for n in ("aged_cheddar", "blue_cheese", "cured_ham", "garlic_herb_cheese", "gouda", "pepper_jack", "salami")]
            + [("culturing/culinary2/" + n, 4 if n == "tofu" else 3)
               for n in ("miso", "natto", "rice_vinegar", "soy_sauce", "tempeh", "tofu")]
            + [("canning/culinary/" + n, 3) for n in ("canned_chili", "canned_corn", "canned_fish", "canned_fruit",
                                                      "canned_tomato_soup", "canned_tomatoes")]
            + [("canning/culinary2/canned_peaches", 3)]
            + [("pickling/culinary/" + n, 3) for n in ("kimchi", "pickled_carrots", "pickled_herring", "pickled_onions",
                                                       "pickled_peppers", "pickles", "sauerkraut")]
            + [("pickling/culinary2/" + n, 3) for n in ("pickled_ginger", "pickled_olives", "preserved_lemon")]
            + [("cold_pressing/culinary2/" + n, 3) for n in ("lemon_juice", "olive_oil", "orange_juice", "peach_juice", "sesame_oil",
                                                              "soy_milk")]):
        name = src.split("/")[-1]
        scaled_copy("dairy_cannery_plant", src, name + "_bulk", factor)


def gen_advancements():
    write_json(DATA / "advancement/multiblocks/root.json", {
        "display": {
            "icon": {"id": f"{MOD}:structure_projector"},
            "title": {"translate": f"advancement.{MOD}.multiblocks.root"},
            "description": {"translate": f"advancement.{MOD}.multiblocks.root.desc"},
            "background": "minecraft:textures/block/bricks.png",
            "frame": "task",
            "show_toast": True,
            "announce_to_chat": True,
        },
        "criteria": {
            "has_projector": {
                "trigger": "minecraft:inventory_changed",
                "conditions": {"items": [{"items": [f"{MOD}:structure_projector"]}]},
            }
        },
    })
    for tier, icon, title_txt in (
        ("frontier", "charcoal_pit_mound_controller", "Frontier Landmarks"),
        ("cast_iron", "rotary_drum_kiln_controller", "Heavy Cast Iron Works"),
        ("steel", "fractionation_column_controller", "Chemical Giants"),
        ("titanium", "air_separation_plant_controller", "Cryogenic Titans"),
        ("carbon_steel", "argon_annealing_hall_controller", "Forge-Grade Works"),
        ("blazesteel", "deep_core_rig_controller", "Endgame Colossi"),
        ("cryosteel", "superconductor_foundry_controller", "Absolute Works"),
    ):
        tier_items = [f"{MOD}:{m[0]}_controller" for m in MULTIBLOCKS if m[2] == tier]
        write_json(DATA / f"advancement/multiblocks/{tier}.json", {
            "parent": f"{MOD}:multiblocks/root",
            "display": {
                "icon": {"id": f"{MOD}:{icon}"},
                "title": {"translate": f"advancement.{MOD}.multiblocks.{tier}"},
                "description": {"translate": f"advancement.{MOD}.multiblocks.{tier}.desc"},
                "frame": "goal",
                "show_toast": True,
                "announce_to_chat": True,
            },
            "criteria": {
                "has_any": {
                    "trigger": "minecraft:inventory_changed",
                    "conditions": {"items": [{"items": tier_items}]},
                }
            },
        })
    # Cryosteel chat 2: the Cryosteel tier has no structure yet, so its advancement is the top Hatch Upgrade Kit (10x).
    write_json(DATA / "advancement/multiblocks/cryosteel_kit.json", {
        "parent": f"{MOD}:multiblocks/blazesteel",
        "display": {
            "icon": {"id": f"{MOD}:cryosteel_hatch_upgrade"},
            "title": {"translate": f"advancement.{MOD}.multiblocks.cryosteel_kit"},
            "description": {"translate": f"advancement.{MOD}.multiblocks.cryosteel_kit.desc"},
            "frame": "goal",
            "show_toast": True,
            "announce_to_chat": True,
        },
        "criteria": {
            "has_kit": {
                "trigger": "minecraft:inventory_changed",
                "conditions": {"items": [{"items": [f"{MOD}:cryosteel_hatch_upgrade"]}]},
            }
        },
    })


def gen_lang():
    pairs = []
    for wid in WALLS:
        name = wid.replace("_", " ").title()
        pairs.append(f"block.{MOD}.{wid}={name}")
    for hid, name, _accent in HATCH_ROLES:
        pairs.append(f"block.{MOD}.{hid}={name}")
    pairs.append(f"block.{MOD}.gm_kinetic_input_port=Multiblock Kinetic Port")
    pairs.append(f"item.{MOD}.structure_projector=Structure Projector")
    pairs.append(f"item.{MOD}.steel_hatch_upgrade=Steel Hatch Upgrade Kit")
    pairs.append(f"item.{MOD}.titanium_hatch_upgrade=Titanium Hatch Upgrade Kit")
    pairs.append(f"item.{MOD}.carbon_steel_hatch_upgrade=Carbon Steel Hatch Upgrade Kit")
    pairs.append(f"item.{MOD}.blazesteel_hatch_upgrade=Blazesteel Hatch Upgrade Kit")
    pairs.append(f"item.{MOD}.cryosteel_hatch_upgrade=Cryosteel Hatch Upgrade Kit")
    pairs.append(f"{MOD}.recipe.grand_multiblock=Grand Multiblock")
    pairs.append(f"{MOD}.info.gm.hatches=Shared passive hatch for all {len(MULTIBLOCKS)} Grand Multiblocks. Right-click with an Upgrade Kit to raise its tier in place (Cast Iron 1x, Steel 2x, Titanium 4x, Carbon Steel 6x, Blazesteel 8x, Cryosteel 10x) without rebuilding the shell.")
    pairs.append(f"{MOD}.info.gm.hatch.gm_supply_hatch=Orders the item ingredients of the structure from a logistics network: right-click a Stock Link with it before placing, then give it an address with a named Name Tag or an Order Slip. It keeps one to two cycles of every ingredient, ordering only what the network has and what is not already on the way (an order that does not arrive within a minute is forgotten). The order arrives as packages, so put a Packager against the hatch and address the chain to it. A Packager with a Stock Link would also offer the structure's inputs back to the network, so use a plain one. Which recipe it orders for: the one picked with a Recipe Card, else the locked one, else the last one that ran. Comparator 15 while the network lacks something.")
    pairs.append(f"{MOD}.info.gm.hatch.gm_dispatch_hatch=Every 5 seconds packs up to nine stacks of the structure's outputs into one package with the hatch's address (Name Tag or Order Slip) and holds it until a Frogport, Funnel or Chute takes it (empty-hand right-click takes it too). Comparator 15 while a package waits. It takes the same outputs a Funnel on an output hatch would, so use one or the other.")
    pairs.append(f"{MOD}.info.gm.hatch.gm_fluid_supply_hatch=Orders the fluid ingredients of the structure from a logistics network (Fluid Stock Links on the tanks). Tune it on a Stock Link before placing and give it an address; a Fluid Packager against the hatch receives the canister packages. It keeps about one to two cycles, never more than the input tank holds.")
    pairs.append(f"{MOD}.info.gm.hatch.gm_maintenance_bin=Keeps the structure's Maintenance tank topped with the best lubricant on the network (ordered below 2 buckets, up to 4) and, if the shell has a Catalyst Basket, keeps Blaze Powder or Glowstone Dust in it (ordered below 8, up to 32). Tune it on a Stock Link before placing and give it an address; lubricant arrives through a Fluid Packager against the bin, catalyst through a Packager.")
    pairs.append(f"{MOD}.info.gm.hatch.gm_parallel_hatch=Adds extra runs to every cycle of the structure: 2 per hatch-tier multiplier (Cast Iron 2, Steel 4, Titanium 8, Carbon Steel 12, Blazesteel 16, Cryosteel 20), up to 4 Parallel Hatches, and each one makes the cycle 8%% longer. The run cap rises by 16 per hatch. Inputs are still used up one recipe per run, so nothing is multiplied for free.")
    pairs.append(f"{MOD}.info.gm.hatch.gm_muffler_hatch=Vents the gas outputs of a structure that has been stalled for 5 seconds, so a full gas tank (Carbon Dioxide, Biogas, Hydrogen and the rest of the gases tag) never jams the machine for good. Liquids and items are never vented.")
    pairs.append(f"{MOD}.info.gm.hatch.gm_heat_input_hatch=Gives the structure the heat of the block below the hatch: put it on top of a Heat Pipe (or a Blaze Burner) and the structure runs without a burner under the controller. The best of the controller's own heat and every Heat Input Hatch counts. A Heat Exchanger at the end of a Heat Pipe chain serves the structure like any heated machine; Ultra heat still needs an Extreme Blaze Burner or an Oxy-Hydrogen Burner directly below.")
    pairs.append(f"{MOD}.info.gm.hatch.gm_recipe_lock_hatch=Right-click with an empty hand while the structure is working on a recipe to lock it to that recipe, so other inputs in the hatches never switch it. Sneak with an empty hand to clear the lock. The lock does nothing without the hatch in the shell.")
    pairs.append(f"{MOD}.info.gm.hatch.gm_link_bus=Pair two Link Buses with the Link Tool (right-click one, then the other, within 48 blocks) and the first structure feeds its finished outputs, items and fluids, into the inputs of the second one every second: up to 8 items and 1000 mB per hatch-tier multiplier. Nothing is created, so chains of structures never multiply anything. Right-click an empty-handed Link Bus to see where it points; sneak with the Link Tool to cut it.")
    pairs.append(f"{MOD}.info.gm.hatch.gm_economizer_hatch=A heated structure (kilns, furnaces, autoclaves) gives its waste heat back as Steam: 5 mB per run into a drain-only tank of 4000 mB per hatch-tier multiplier. Take it with a pipe or hand it to a Steam Turbine Hall. It is far less than a boiler gives for the same fuel, and structures that need no heat make none.")
    pairs.append(f"{MOD}.info.gm.hatch.gm_catalyst_basket=One slot for Blaze Powder or Glowstone Dust. While a catalyst is inside the structure runs 25%% faster, and one item is used up every 8 finished cycles. It only ever speeds things up: the amount of output never changes. Flue Stack, Lagging Panels and the Catalyst together never give more than +60%% speed.")
    pairs.append(f"{MOD}.info.gm.hatch.gm_auto_feeder_hatch=Once a second pulls the items that one of the structure's recipes uses (16 per hatch-tier multiplier) out of any chest, barrel, silo or other item hatch touching it from outside the shell, and puts them into the structure's input slots. It never creates anything and ignores items no recipe of the structure uses, but a bin holding the parts of two different recipes can fill the nine input slots with a mix, so keep one recipe per bin.")
    pairs.append(f"{MOD}.info.gm.hatch.gm_ash_trap=A heated structure drops a little Wood Ash into this hatch: about one per eight runs, into four extract-only slots (a pipe or funnel empties them). The structure's own outputs never change; full slots simply lose the ash.")
    pairs.append(f"{MOD}.item.gm_link_tool.tooltip=Right-click two Link Buses in turn to pair them. Sneak and right-click a Link Bus to cut its link.")
    pairs.append(f"item.{MOD}.gm_link_tool=Link Tool")
    pairs.append(f"{MOD}.info.gm.lagging_panel=A shell block that fits any Grand Multiblock wall position (hatches and walls can sit around it). Each panel in the shell, up to 10, makes the structure 2%% faster. Together with the Flue Stack and the Catalyst Basket the bonus never passes +60%%.")
    pairs.append(f"{MOD}.info.gm.flue=Flue Stack: stand a column of Smokestacks on the top of a Frontier, kiln or other heated Grand Multiblock (a Compressed Smokestack column on a Blazesteel one) and the structure runs faster, +5%% per segment as on a Blast Furnace. Frontier structures count too. The goggles show the draft.")
    pairs.append(f"{MOD}.gm.link.first=First Link Bus selected: right-click the Link Bus of the other structure")
    pairs.append(f"{MOD}.gm.link.done=Linked: this structure now feeds the other one")
    pairs.append(f"{MOD}.gm.link.cut=Link cut")
    pairs.append(f"{MOD}.gm.link.same=That is the same Link Bus")
    pairs.append(f"{MOD}.gm.link.same_structure=Both Link Buses belong to the same structure")
    pairs.append(f"{MOD}.gm.link.lost=The first Link Bus is gone")
    pairs.append(f"{MOD}.gm.link.far=Too far apart (at most %s blocks)")
    pairs.append(f"{MOD}.gm.link.none=This Link Bus is not linked to anything")
    pairs.append(f"{MOD}.gm.link.to=Feeds the Link Bus at %s, %s, %s")
    pairs.append(f"{MOD}.gm.lock.set=Locked to: %s")
    pairs.append(f"{MOD}.gm.lock.cleared=Recipe lock cleared")
    pairs.append(f"{MOD}.gm.lock.nothing=Nothing to lock: load the inputs of a recipe first")
    pairs.append(f"{MOD}.gm.lock.unformed=The structure is not formed")
    pairs.append(f"{MOD}.info.gm.upgrades=Right-click any placed Grand Multiblock hatch or Kinetic Port to upgrade its tier in place, boosting batch size, tank capacity, and speed bonus.")
    pairs.append(f"{MOD}.info.gm.projector=Right-click any Grand Multiblock Controller to validate its structure immediately, show missing block counts, and mark missing shell blocks with particles.")
    pairs.append(f"advancement.{MOD}.multiblocks.root=Grand Multiblocks")
    pairs.append(f"advancement.{MOD}.multiblocks.root.desc=Craft a Structure Projector to build {len(MULTIBLOCKS)} distinct 3D multiblocks.")
    for tier, label in (
        ("frontier", "Frontier Landmarks"),
        ("cast_iron", "Heavy Cast Iron Works"),
        ("steel", "Chemical Giants"),
        ("titanium", "Cryogenic Titans"),
        ("carbon_steel", "Forge-Grade Works"),
        ("blazesteel", "Endgame Colossi"),
        ("cryosteel", "Absolute Works"),
    ):
        pairs.append(f"advancement.{MOD}.multiblocks.{tier}={label}")
        pairs.append(f"advancement.{MOD}.multiblocks.{tier}.desc=Craft a {tier.replace('_', ' ').title()}-tier Grand Multiblock Controller.")
    pairs.append(f"advancement.{MOD}.multiblocks.cryosteel_kit=Ten Times Over")
    pairs.append(f"advancement.{MOD}.multiblocks.cryosteel_kit.desc=Craft a Cryosteel Hatch Upgrade Kit: the 10x hatch and port tier, with a Cryo Mechanism.")
    for mid, name, tier, w, h, d, wall_id, summary in MULTIBLOCKS:
        pairs.append(f"block.{MOD}.{mid}_controller={name} Controller")
        pairs.append(f"{MOD}.info.gm.{mid}={summary} Dimensions: {w}x{h}x{d}. Shell: {wall_id.replace('_', ' ').title()} or shared hatches/ports.")

    subprocess.run([sys.executable, str(ROOT / "tools/lang_add.py"), *pairs], cwd=str(ROOT), check=True)


def table_files(m):
    """Every file one table entry owns (the generator writes them with the older structures' code)."""
    mid, wall = m["id"], wall_of(m) if isinstance(m["wall"], dict) else None
    found = list((DATA / f"recipe/grand_multiblock/{mid}").glob("*.json"))
    for name in [mid + "_controller"] + ([wall] if wall else []):
        found += [DATA / f"loot_table/blocks/{name}.json", DATA / f"recipe/crafting/multiblocks/{name}.json",
                  ASSETS / f"blockstates/{name}.json", ASSETS / f"models/item/{name}.json"]
        for folder in ("models/block/multiblocks", "textures/block/multiblocks"):
            found += (ASSETS / folder).glob(name + ".*")
    for folder in ("models/block/multiblocks", "textures/block/multiblocks"):
        found += (ASSETS / folder).glob(mid + "_controller_*")
    return sorted(set(found))


def table_java():
    """The table's MultiblockDef constants and wall ids, written between the // <table> marks."""
    defs, walls = "", ""
    for m in NEW_MULTIBLOCKS:
        w, h, d = m["size"]
        shell = w * h * d - max(0, w - 2) * max(0, h - 2) * max(0, d - 2) - 1
        flag = lambda value: "true" if value else "false"  # noqa: E731
        cold = f"ColdLevel.{m['cold']}, " if m.get("cold") else ""
        defs += (f'    {m["id"].upper()}("{m["id"]}", {json.dumps(m["name"])}, GrandTier.{m["tier"].upper()},\n'
                 f'        {w}, {h}, {d}, "{wall_of(m)}", {m.get("walls", shell // 2)}, {m["time"]}, {m.get("stress", 0)}, '
                 f'{flag(m.get("heat"))}, {flag(m.get("stress"))}, false, false, {cold}\n'.replace(", \n", ",\n")
                 + f'        {json.dumps(m["summary"], ensure_ascii=False)}),\n')
        if isinstance(m["wall"], dict):
            walls += f'        "{wall_of(m)}",\n'
    for name, indent, body in (("MultiblockDef", "    ", defs), ("GrandMultiblocks", "        ", walls)):
        path = tc.g.JAVA / f"multiblocks/{name}.java"
        text = path.read_text(encoding="utf-8")
        head, rest = text.split("// <table>", 1)
        first, rest = rest.split("\n", 1)
        tc.write_text(path, head + "// <table>" + first + "\n" + body + indent + "// </table>" + rest.split("// </table>", 1)[1])


def gen_table():
    """Recipes, Java and clean-up of multiblocks_table.py. The shared passes above already wrote the rest."""
    owned = tc.Owned(pathlib.Path(__file__).with_name("multiblocks_manifest.json"))
    keys = {"id", "name", "tier", "size", "wall", "time", "summary", "recipes", "stress", "heat", "cold", "walls", "mechanism"}
    for m in NEW_MULTIBLOCKS:
        mid = m["id"]
        if set(m) - keys or m["tier"] not in TIER_COLORS or not m["recipes"]:
            sys.exit(f"{mid}: bad entry (see the format in multiblocks_table.py)")
        for recipe in m["recipes"]:
            if recipe[0] == "copy":
                scaled_copy(mid, *recipe[1:])
                continue
            name, ins, outs, *extra = recipe
            opts = extra[0] if extra else {}
            gm_recipe(mid, name, items=tc.inputs(ins), results=tc.results(outs), time=opts.get("time", m["time"]),
                      heat=opts.get("heat", "heated" if m.get("heat") else "none"))
        owned.new(mid, m, None)  # check_new_ids() already looked for a clash
        owned.file(*table_files(m))
        owned.tag("minecraft:block/mineable/pickaxe", mid + "_controller")
        text = tc.names()
        mine = [f"block.{MOD}.{mid}_controller", f"{MOD}.info.gm.{mid}"]
        if isinstance(m["wall"], dict):
            wall = wall_of(m)
            mine.append(f"block.{MOD}.{wall}")
            owned.tag("minecraft:block/mineable/" + ("axe" if m["wall"]["style"] == "slat" else "pickaxe"), wall)
        owned.lang({k: text[k] for k in mine})
    table_java()
    owned.finish()


def check_new_ids():
    """Before anything is written: a new entry must not take an id the mod already has."""
    manifest = pathlib.Path(__file__).with_name("multiblocks_manifest.json")
    old = json.loads(manifest.read_text()) if manifest.exists() else {}
    known = tc.names()
    ids = [m[0] for m in MULTIBLOCKS]
    for m in NEW_MULTIBLOCKS:
        if ids.count(m["id"]) > 1 or m["id"] not in old and f"block.{MOD}.{m['id']}_controller" in known:
            sys.exit(f"{m['id']}: there is already a Grand Multiblock with this id")
        if isinstance(m["wall"], str) and m["wall"] not in WALLS:
            sys.exit(f"{m['id']}: no wall block {m['wall']}")
    # Claim new ids before writing, so a run that stops halfway can simply be repeated
    fresh = {m["id"]: {"hash": "", "files": [], "tags": [], "lang": []} for m in NEW_MULTIBLOCKS if m["id"] not in old}
    if fresh:
        write_json(manifest, {**old, **fresh})


def main():
    check_new_ids()
    p1, a1 = gen_walls()
    p2 = gen_hatches()
    p3 = gen_controllers()
    gen_items()
    update_mineable_tag("pickaxe.json", p1 + p2 + p3)
    update_mineable_tag("axe.json", a1)
    gen_crafting_recipes()
    gen_processing_recipes()
    gen_advancements()
    gen_lang()
    gen_table()
    print(f"Generated Grand Multiblocks assets/recipes/advancements/lang ({len(MULTIBLOCKS)} controllers, {len(WALLS)} walls, {len(HATCH_ROLES)+1} hatches/ports).")


if __name__ == "__main__":
    main()

#!/usr/bin/env python3
"""Industry IV generator: the Carbon Steel chain machines, their recipes, Molten Carbon Steel, advancements and lang.

Usage (repo root): python3 tools/industry4/gen_industry4.py     (needs Pillow; a rerun must leave `git status` clean)

The Carbon Steel part set itself (ingot, nugget, sheet, rod, gear, ... and their tags) comes from the alloy generators
(`UtilityMetal.CARBON_STEEL`, tools/alloys/gen_alloy_*.py); this script owns everything else of Industry IV chats 1-4:
  machines()     21 kinds x (base, Compressed): blockstates, block/item models, textures, loot, crafting, pickaxe tag, lang
  items()        Degassed Steel Billet, Blister Steel Bar, the 7 chat 2 parts (PARTS), the 6 chat 3 parts (CAST_PARTS) and the 9 chat 4 parts (STEEL_PARTS): textures, item models, lang,
                 and the item tag createevenmorerecipes:rebar (the Formwork's rebar slot)
  recipes()      recipe/<recipe dir>/ of every kind (RECIPE_NAMES; the whole dirs: stale files are deleted), plus
                 recipe/mixing/industry4/ and recipe/compacting/industry4/ (Molten Carbon Steel)
  advancements() advancement/industry4/
  lang           every key above, written through tools/lang_add.py (never parses en_us.json itself)
Numbers here are quoted by the lang below and by guide/systems/industry4.md: change all three together.
"""
from __future__ import annotations

import json
import subprocess
import sys
from pathlib import Path

HERE = Path(__file__).resolve().parent
ROOT = HERE.parent.parent
sys.path.insert(0, str(HERE.parent / "workshop"))
from workshop_common import MOD, TEXTURES, box, recolour, save_texture, write_model  # noqa: E402

RES = ROOT / "src/main/resources"
ASSETS = RES / "assets" / MOD
DATA = RES / "data" / MOD
REC = DATA / "recipe"
SIDES = ("north", "east", "south", "west")


def ramp(lo, mid, hi):
    return [(0.0, lo), (0.5, mid), (1.0, hi)]


TITANIUM = ramp((40, 44, 52), (132, 140, 152), (222, 228, 236))
CARBON = ramp((18, 22, 34), (60, 76, 108), (154, 174, 206))
DARK = ramp((10, 12, 18), (34, 40, 56), (96, 110, 138))
CAST = ramp((24, 24, 28), (80, 80, 88), (170, 170, 180))  # graphite grey, the Foundry's Cast Iron look
STEEL = ramp((34, 36, 42), (112, 116, 126), (198, 202, 212))  # plain steel grey
BLAZE = ramp((42, 16, 10), (146, 58, 30), (244, 168, 96))  # Blazesteel's scorched red-orange
ICE = ramp((14, 34, 54), (104, 164, 202), (222, 244, 255))  # Cryosteel's pale ice-blue

# id -> (name, casing ramp, accent rgb, top-centre ingredient of the base recipe, summary, condition, behaviour)
MACHINES = {
    "vacuum_arc_remelter": (
        "Vacuum Arc Remelter", TITANIUM, (120, 200, 255), {"item": f"{MOD}:graphite_electrode"},
        "Remelts _Steel Ingots_ under vacuum and argon into _Degassed Steel Billets_, the first step to Carbon Steel. Also refines Titanium Sponge.",
        "When powered from below, with a running Vacuum Pump beside it",
        "Without the _Vacuum Pump_ (32 RPM or more) nothing runs and nothing is used. Takes _Argon_ from pipes."),
    "cementation_furnace": (
        "Cementation Furnace", CARBON, (255, 130, 40), {"item": "minecraft:blast_furnace"},
        "Packs _Degassed Steel Billets_ in carbon (coke, charcoal, carbon black or petroleum coke) and bakes them into _Blister Steel Bars_.",
        "When powered from the top, with a Superheated block below",
        "Bakes up to _4 billets_ per cycle. Without heat nothing runs and nothing is used."),
    "quench_temper_line": (
        "Quench & Temper Line", CARBON, (90, 170, 230), {"item": "create:spout"},
        "Quenches _Blister Steel Bars_ in water, brine, oil or coolant and tempers them into _Carbon Steel Ingots_.",
        "When powered from the top, with a Heated block below",
        "Coolant quenches fastest, then brine, oil and water. Without heat nothing runs and nothing is used."),
    "rail_mill": (
        "Rail Mill", CARBON, (200, 200, 210), {"item": f"{MOD}:rolling_mill"},
        "Rolls _rails_, Create _train track_ and _girders_ from ingots and plate, far cheaper than the crafting table.",
        "When powered from below",
        "Set the _filter_ to pick the product when several recipes share an input."),
    # ---- chat 2: Carbon Steel II (all Carbon Steel machines)
    "rebar_mill": (
        "Rebar Mill", CARBON, (176, 120, 88), {"item": f"{MOD}:rail_mill"},
        "Rolls _Steel Ingots_ into _Rebar_ (4 each) for Reinforced Concrete, and Carbon Steel and every utility metal into _rods_ at 3 per ingot.",
        "When powered from below",
        "Also draws a Carbon Steel Rod into _2 wires_. Rolls up to _2 runs_ per cycle."),
    "spring_coiler": (
        "Spring Coiler", CARBON, (150, 200, 170), {"item": f"{MOD}:coil_winder"},
        "Coils one _rod_ into one _spring_ for Carbon Steel and every utility metal, and winds _Heavy Coil Springs_.",
        "When powered from below",
        "Coils up to _4 springs_ per cycle. Set the _filter_ to pick plain or heavy springs."),
    "edge_grinder": (
        "Edge Grinder", CARBON, (226, 228, 236), {"item": "minecraft:grindstone"},
        "Grinds _Carbon Steel Sheets_ into _Blades_ and _Saw Blades_ with flint, cooled by water or soluble oil.",
        "When powered from below",
        "_Soluble Oil_ grinds twice as fast as water. Set the _filter_ to pick the product."),
    "wire_rope_walk": (
        "Wire Rope Walk", CARBON, (204, 160, 100), {"item": f"{MOD}:mechanical_loom"},
        "Lays _Carbon Steel Wire_ into lubricated _Wire Rope_, and twists _String_ into Rope at 4 per 4.",
        "When powered from below",
        "Wire rope takes _Base Oil_ or _Synthetic Lubricant_ (faster) from pipes."),
    "case_hardening_bath": (
        "Case-Hardening Bath", CARBON, (255, 170, 60), {"item": f"{MOD}:galvanizing_vat"},
        "Case-hardens _Carbon Steel Gears_ and _Bushings_ in _Ammonia_, _Carbon Monoxide_ or _Molten Salt_.",
        "When powered from the top, with a Heated block below",
        "Hardens up to _4 parts_ per cycle; Molten Salt is fastest. Without heat nothing runs and nothing is used."),
    "gun_barrel_drill": (
        "Gun Barrel Drill", CARBON, (210, 90, 70), {"item": f"{MOD}:rifling_bench"},
        "Deep-hole drills _Carbon Steel Rods_ into _gun barrels_ and gas tubes without a die, cooled by cutting oil.",
        "When powered from below",
        "_Sulfurized Cutting Oil_ drills twice as fast as Soluble Oil. Set the _filter_ to pick the product."),
    # ---- chat 3: the Cast Iron foundry line
    "core_oven": (
        "Core Oven", CAST, (255, 150, 60), {"item": "minecraft:blast_furnace"},
        "Bakes _Casting Sand_ and a binder (Base Oil, Molasses or Starch Slurry) into _Sand Cores_ for hollow castings.",
        "When powered from the top, with a Heated block below",
        "Bakes up to _4 cores_ per cycle. Starch Slurry is fastest. Without heat nothing runs and nothing is used."),
    "sand_reclaimer": (
        "Sand Reclaimer", CAST, (200, 180, 120), {"item": f"{MOD}:kinetic_sifter"},
        "Washes and screens _Spent Foundry Sand_ back into _Casting Sand_, 3 into 2.",
        "When powered from below",
        "_Brine_ washes faster than water. Takes the fluid from pipes. Reclaims up to _4 batches_ per cycle."),
    "pattern_shop_bench": (
        "Pattern Shop Bench", CAST, (176, 128, 76), {"item": "minecraft:crafting_table"},
        "Cuts _Housing Patterns_ out of planks or logs and Andesite Alloy, for the Casting Conveyor.",
        "When powered from below",
        "A log makes _3 patterns_, two planks make 2. Cuts up to _2 batches_ per cycle."),
    "casting_conveyor": (
        "Casting Conveyor", CAST, (255, 120, 40), {"item": f"{MOD}:sand_caster"},
        "Pours _Molten Cast Iron_ into the Slag Molds for ingots, nuggets and sheets, and into _hollow housings_ with a pattern and a core.",
        "When powered from below",
        "Takes the molten metal from pipes. Gives the molds back. Casts up to _4 runs_ per cycle."),
    "belt_grinder": (
        "Belt Grinder", CAST, (170, 180, 190), {"item": "create:belt_connector"},
        "Grinds the fins off _Cast Iron Housings_, and polishes _Rose Quartz_.",
        "When powered from below",
        "Grinds up to _2 parts_ per cycle."),
    "drill_press": (
        "Drill Press", CAST, (120, 150, 190), {"item": "create:mechanical_drill"},
        "Bores _Ground Cast Iron Housings_ into _Machined Housings_ under cutting oil.",
        "When powered from below",
        "_Sulfurized Cutting Oil_ bores twice as fast as Soluble Oil. Takes the oil from pipes."),
    # ---- chat 4: the Steel line (Steel Casing) and the Isothermal Forge (Titanium)
    "wire_drawing_bench": (
        "Wire Drawing Bench", STEEL, (200, 200, 215), {"item": f"{MOD}:extruder"},
        "Draws _Steel Wire_ through a die under lubricant into _Fine Steel Wire_, 1 into 2.",
        "When powered from below",
        "_Synthetic Lubricant_ draws faster than Soluble Oil. Takes the lubricant from pipes. Draws up to _4 wires_ per cycle."),
    "shot_peening_cabinet": (
        "Shot Peening Cabinet", STEEL, (220, 140, 80), {"item": f"{MOD}:pressurized_nozzle"},
        "Blasts _Steel Gears_ and _Steel Springs_ with iron shot or grit into _Peened_ parts.",
        "When powered from below",
        "Iron Nuggets blast faster than Casting Sand. Set the _filter_ to pick gear or spring. Peens up to _4 parts_ per cycle."),
    "tube_mill": (
        "Tube Mill", STEEL, (150, 190, 220), {"item": f"{MOD}:stamping_press"},
        "Rolls _Steel_ and _Titanium Sheets_ into tubes, and pierces a _Steel Ingot_ into 2 seamless tubes under oil.",
        "When powered from below",
        "Set the _filter_ to pick the product. Seamless tubes take _Soluble Oil_ or Sulfurized Cutting Oil (faster) from pipes."),
    "ultrasonic_flaw_detector": (
        "Ultrasonic Flaw Detector", STEEL, (90, 230, 140), {"item": "minecraft:observer"},
        "Scans _Machined Cast Iron Housings_, _Steel Tubes_ and _Titanium Forgings_ under a couplant into _Certified_ parts.",
        "When powered from below",
        "_Base Oil_ couples twice as fast as water. Set the _filter_ to pick the part. Scans up to _4 parts_ per cycle."),
    "isothermal_forge": (
        "Isothermal Forge", TITANIUM, (255, 90, 40), {"item": f"{MOD}:steam_hammer"},
        "Forges a _Titanium Ingot_ under _Argon_ or Molten Salt in a hot die into a _Titanium Forging_.",
        "When powered from the top, with a Superheated block below",
        "_Argon_ is cleaner, _Molten Salt_ faster. Without heat nothing runs and nothing is used."),
    # ---- chat 5: Titanium (Titanium Casing) and Blazesteel (Blazesteel sheet blocks, Carbon Steel gears, Titanium Casing)
    "anodizing_bath": (
        "Anodizing Bath", TITANIUM, (170, 110, 240), {"item": "create:basin"},
        "Anodizes _Titanium Sheets_ and _Tubes_ in an acid electrolyte into hard, coloured _Anodized_ parts.",
        "When powered from below",
        "_Phosphoric Acid_ anodizes faster than Sulfuric Acid. Takes the acid from pipes. Set the _filter_ to pick sheet or tube. Anodizes up to _2 parts_ per cycle."),
    "plate_heat_exchanger": (
        "Plate Heat Exchanger", TITANIUM, (90, 190, 255), {"item": f"{MOD}:heat_exchanger"},
        "Stacks _Anodized Titanium Sheets_ between gaskets with a port tube and a clamp spring into a _Stacked Plate Pack_, pressure-tested with a fluid.",
        "When powered from below",
        "_Coolant_ tests twice as fast as water. Takes the fluid from pipes."),
    "electrical_discharge_machine": (
        "Electrical Discharge Machine", TITANIUM, (120, 255, 240), {"item": f"{MOD}:electrolyzer"},
        "Spark-erodes parts too hard to cut: a _Certified Titanium Forging_ into a _Forging Die Insert_, a _Titanium Carbide Bushing_ into a _Spark-Cut Nozzle_.",
        "When powered from below",
        "Runs in a bath of _Distilled Water_, or Base Oil at twice the speed, from pipes. Set the _filter_ to pick the product. Erodes up to _2 parts_ per cycle."),
    "radiant_heat_wall": (
        "Radiant Heat Wall", BLAZE, (255, 150, 50), {"item": "create:blaze_burner"},
        "Braze _Stacked Plate Packs_ solid into _Brazed Plate Packs_ with a Brazing Alloy or Silicon Bronze sheet, in the glow of a wall of heat.",
        "When powered from the top, with a Superheated block below",
        "Brazes up to _4 packs_ per cycle. Silicon Bronze is faster. Without heat nothing runs and nothing is used."),
    "soaking_pit": (
        "Soaking Pit", BLAZE, (255, 100, 40), {"item": f"{MOD}:extreme_blaze_burner"},
        "Soaks _Steel_ and _Carbon Steel Ingots_ in a Superheated pit until they are hot all the way through into _Soaked Billets_.",
        "When powered from the top, with a Superheated block below",
        "Soaks up to _4 ingots_ per cycle. Without heat nothing runs and nothing is used."),
    # ---- chat 6: Blazesteel (Titanium Casing, Blazesteel sheet blocks, Carbon Steel gears)
    "drop_forge": (
        "Drop Forge", BLAZE, (255, 90, 40), {"item": f"{MOD}:trip_hammer"},
        "Drops a heavy hammer on _Soaked Billets_ in a _Forging Die Insert_, striking them into dense _Drop-Forged Blanks_.",
        "When powered from below",
        "Takes _2 billets_ and a die insert per run; the die is used up. Steel and Carbon Steel billets give their own blank."),
    "plasma_arc_furnace": (
        "Plasma Arc Furnace", BLAZE, (210, 90, 255), {"item": f"{MOD}:arc_welder"},
        "Washes _Drop-Forged Blanks_ in a nitrogen plasma until the skin is _nitrided_ glass-hard.",
        "When powered from the top, with a Superheated block below",
        "Takes _Nitrogen_ from pipes; _Ammonia_ is cheaper and faster. Without heat nothing runs and nothing is used."),
    "casting_pit": (
        "Casting Pit", BLAZE, (255, 170, 60), {"item": f"{MOD}:casting_mechanism"},
        "Pours _Molten Carbon Steel_ from pipes into a sand mould of a _Housing Pattern_ and _Sand Cores_, casting a _Heavy Carbon Steel Casting_.",
        "When powered from below",
        "Holds a big tank. The mould breaks away as _Spent Foundry Sand_."),
    "mass_driver": (
        "Mass Driver", BLAZE, (120, 220, 255), {"item": "create:mechanical_piston"},
        "Accelerates a _Nitrided Blank_ down a vacuum tube into a _Brazed Plate Pack_ and a _Blazesteel Sheet_, impact-bonding an _Armor Plate_.",
        "When powered from below, with a running Vacuum Pump beside it",
        "Without a pump nothing runs and nothing is used."),
    # ---- Cryosteel chat 4: the Cryo Works (Cryo Forge Casing, Cryosteel sheet blocks and gears, a Cryo Mechanism)
    "cryogenic_treater": (
        "Cryogenic Treater", ICE, (150, 220, 255), {"item": f"{MOD}:cryo_chiller"},
        "Soaks _case-hardened parts_ and _Carbon Steel blades and springs_ in Liquid Nitrogen or Liquid Helium until the grain is stable: _Cryo-Treated parts_.",
        "When powered from the top, with a Cryogenic Cold Plate beside it",
        "Takes _Liquid Nitrogen_ or the faster _Liquid Helium_ from pipes. Without the cold nothing runs and nothing is used."),
    "superconductor_winder": (
        "Superconductor Winder", ICE, (120, 200, 255), {"item": f"{MOD}:coil_winder"},
        "Winds _Cryosteel Wire_ round a _Cryo-Treated Bearing Race_ in an insulating panel, cooled with Liquid Helium, into a _Superconducting Coil_.",
        "When powered from below",
        "Takes _Liquid Helium_ from pipes. One coil needs 4 wires, a race and an insulation panel."),
    "freeze_dryer": (
        "Freeze Dryer", ICE, (200, 235, 255), {"item": f"{MOD}:vacuum_pump"},
        "Sublimates the water out of _frozen things_ under vacuum: _sponges_, _kelp_ and _slime foam_ come out dry and light.",
        "When powered from the top, with a Frozen Cold Plate and a running Vacuum Pump beside it",
        "Without the cold or the pump nothing runs and nothing is used. Up to _4 batches_ per cycle."),
    "cryo_shatter_mill": (
        "Cryo Shatter Mill", ICE, (170, 235, 255), {"item": "create:crushing_wheel"},
        "Chills _brittle non-metal items_ to Cryogenic cold and shatters them: _ice_ into _Rime Dust_, _bone_ into _Bone Meal_.",
        "When powered from the top, with a Cryogenic Cold Plate beside it",
        "Works on non-metal items only. Without the cold nothing runs and nothing is used."),
    # ---- Deep Freeze chat 3: Cryo Works II (steel casing, steel sheet blocks and gears, a Chilled / Frozen / Ice Mechanism)
    "flash_freezer": (
        "Flash Freezer", ICE, (190, 235, 255), {"item": "create:encased_fan"},
        "Blasts raw food with freezing air at Chilled cold: _berries_, _fish_, _meat_, _vegetables_, _dough_ and _treats_ come out as _Frozen Foods_.",
        "When powered from the top, with a Chilled Cold Plate beside it",
        "Without the cold nothing runs and nothing is used. Up to _4 items_ per cycle; set the filter to pick the product."),
    "cryo_crystallizer": (
        "Cryo Crystallizer", ICE, (140, 205, 255), {"item": "minecraft:amethyst_block"},
        "Grows _Rime Crystals_ out of _Rime Dust_ in cold brine or Liquid Nitrogen at Frozen cold.",
        "When powered from the top, with a Frozen Cold Plate beside it",
        "Takes _Chilled Brine_ or the faster _Liquid Nitrogen_ from pipes. Without the cold nothing runs and nothing is used."),
    "vacuum_deposition_chamber": (
        "Vacuum Deposition Chamber", ICE, (205, 215, 255), {"item": f"{MOD}:vacuum_pump"},
        "Coats _glass_ with metal vapour into _Mirror Glass_, or seals a vacuum gap with a _Rime Crystal_ into _Insulated Glass_.",
        "When powered from the top, with an Absolute Cold Plate and a running Vacuum Pump beside it",
        "Without the cold or the pump nothing runs and nothing is used. Set the filter to pick the product."),
}
MACHINES.update({
    "lost_wax_bench": (
        "Lost-Wax Bench", ramp((60, 30, 12), (176, 112, 54), (232, 176, 110)), (240, 190, 70), {"item": "minecraft:crafting_table"},
        "Presses _honeycomb_ and clay into _Wax Moulds_, then pours _Molten Bronze_ into them for _Cast Bronze Fittings_.",
        "When powered from below", "Set the _filter_ to pick the product. Takes _Molten Bronze_ from pipes."),
    "bell_casting_pit": (
        "Bell Casting Pit", ramp((60, 30, 12), (176, 112, 54), (232, 176, 110)), (200, 150, 90), {"item": "minecraft:cauldron"},
        "Casts _Tuned Alarm Bells_ from Molten Bronze in a clay mould.",
        "When powered from below", "Takes _Molten Bronze_ from pipes."),
    "centrifugal_caster": (
        "Centrifugal Caster", ramp((60, 30, 12), (176, 112, 54), (232, 176, 110)), (255, 140, 60), {"item": "create:mechanical_bearing"},
        "Spins _Molten Bronze_ into _Bronze Rings_ and _Sleeves_.",
        "When powered from below", "Set the _filter_ to pick a ring or a sleeve."),
})
BRONZE = ("lost_wax_bench", "bell_casting_pit", "centrifugal_caster")
BRONZE_PARTS = ("wax_mould", "cast_bronze_fitting", "bronze_ring", "bronze_sleeve", "tuned_alarm_bell")
KINDS = list(MACHINES)
CHAT1 = ("vacuum_arc_remelter", "cementation_furnace", "quench_temper_line", "rail_mill")
CHAT3 = ("core_oven", "sand_reclaimer", "pattern_shop_bench", "casting_conveyor", "belt_grinder", "drill_press")
CHAT4_STEEL = ("wire_drawing_bench", "shot_peening_cabinet", "tube_mill", "ultrasonic_flaw_detector")
CHAT5_TITANIUM = ("anodizing_bath", "plate_heat_exchanger", "electrical_discharge_machine")
CHAT5_BLAZESTEEL = ("radiant_heat_wall", "soaking_pit")
CHAT6 = ("drop_forge", "plasma_arc_furnace", "casting_pit", "mass_driver")
CRYO = ("cryogenic_treater", "superconductor_winder", "freeze_dryer", "cryo_shatter_mill")
# Deep Freeze chat 3: Steel machines gated by the cold mechanisms (kind -> mechanism)
MECH = DEEP = {"flash_freezer": "chilled_mechanism", "cryo_crystallizer": "frozen_mechanism", "vacuum_deposition_chamber": "ice_mechanism"}
# Deep Freeze items and blocks the generated recipes name (their models are written by tools/deepfreeze/gen_cryo_works2.py)
DEEP_ITEMS = ("rime_crystal", "frozen_berries", "frozen_fish_fillet", "frozen_meat_cut", "frozen_vegetables", "frozen_dough",
              "frozen_treat", "mirror_glass", "insulated_glass")
# Industry4Kind.cold: a Cold Plate beside the machine, the shaft comes in from the top like a heated kind
COLD = {"cryogenic_treater": "cryogenic", "freeze_dryer": "frozen", "cryo_shatter_mill": "cryogenic",
        "flash_freezer": "chilled", "cryo_crystallizer": "frozen", "vacuum_deposition_chamber": "absolute"}
HEATED = ("cementation_furnace", "quench_temper_line", "case_hardening_bath", "core_oven", "isothermal_forge",
          "radiant_heat_wall", "soaking_pit", "plasma_arc_furnace")
# Industry4Kind.tankMb > 0
TANKED = ("vacuum_arc_remelter", "quench_temper_line", "edge_grinder", "wire_rope_walk", "case_hardening_bath", "gun_barrel_drill",
          "core_oven", "sand_reclaimer", "casting_conveyor", "drill_press", "wire_drawing_bench", "tube_mill",
          "ultrasonic_flaw_detector", "isothermal_forge", "anodizing_bath", "plate_heat_exchanger", "electrical_discharge_machine",
          "plasma_arc_furnace", "casting_pit", "lost_wax_bench", "bell_casting_pit", "centrifugal_caster", "cryogenic_treater", "superconductor_winder", "cryo_crystallizer")
# kind -> (recipe dir, JEI title)
RECIPE_NAMES = {"lost_wax_bench": ("lost_wax_casting", "Lost-Wax Casting"),
                "bell_casting_pit": ("bell_casting", "Bell Casting"),
                "centrifugal_caster": ("centrifugal_casting", "Centrifugal Casting"),
                "vacuum_arc_remelter": ("vacuum_arc_remelting", "Vacuum Arc Remelting"),
                "cementation_furnace": ("cementation", "Cementation"),
                "quench_temper_line": ("quench_tempering", "Quench & Tempering"),
                "rail_mill": ("rail_rolling", "Rail Rolling"),
                "rebar_mill": ("rebar_rolling", "Rebar Rolling"),
                "spring_coiler": ("spring_coiling", "Spring Coiling"),
                "edge_grinder": ("edge_grinding", "Edge Grinding"),
                "wire_rope_walk": ("rope_laying", "Rope Laying"),
                "case_hardening_bath": ("case_hardening", "Case Hardening"),
                "gun_barrel_drill": ("barrel_drilling", "Barrel Drilling"),
                "core_oven": ("core_baking", "Core Baking"),
                "sand_reclaimer": ("sand_reclaiming", "Sand Reclaiming"),
                "pattern_shop_bench": ("pattern_making", "Pattern Making"),
                "casting_conveyor": ("conveyor_casting", "Conveyor Casting"),
                "belt_grinder": ("belt_grinding", "Belt Grinding"),
                "drill_press": ("press_drilling", "Press Drilling"),
                "wire_drawing_bench": ("wire_drawing", "Wire Drawing"),
                "shot_peening_cabinet": ("shot_peening", "Shot Peening"),
                "tube_mill": ("tube_rolling", "Tube Rolling"),
                "ultrasonic_flaw_detector": ("flaw_detection", "Flaw Detection"),
                "isothermal_forge": ("isothermal_forging", "Isothermal Forging"),
                "anodizing_bath": ("anodizing", "Anodizing"),
                "plate_heat_exchanger": ("plate_stacking", "Plate Stacking"),
                "electrical_discharge_machine": ("spark_erosion", "Spark Erosion"),
                "radiant_heat_wall": ("radiant_heating", "Radiant Heating"),
                "soaking_pit": ("soaking", "Soaking"),
                "drop_forge": ("drop_forging", "Drop Forging"),
                "plasma_arc_furnace": ("plasma_nitriding", "Plasma Nitriding"),
                "casting_pit": ("pit_casting", "Pit Casting"),
                "mass_driver": ("mass_driving", "Mass Driving"),
                "cryogenic_treater": ("cryo_treating", "Cryo Treating"),
                "superconductor_winder": ("superconductor_winding", "Superconductor Winding"),
                "freeze_dryer": ("freeze_drying", "Freeze Drying"),
                "cryo_shatter_mill": ("cryo_shattering", "Cryo Shattering"),
                "flash_freezer": ("flash_freezing", "Flash Freezing"),
                "cryo_crystallizer": ("crystallizing", "Crystallizing"),
                "vacuum_deposition_chamber": ("vacuum_deposition", "Vacuum Deposition")}
# chat 2: the part 2 of which go into the kind's Compressed twin (instead of the bolts the chat 1 twins take)
SIGNATURE = {"rebar_mill": "case_hardened_gear", "spring_coiler": "heavy_coil_spring", "edge_grinder": "carbon_steel_saw_blade",
             "wire_rope_walk": "wire_rope", "case_hardening_bath": "case_hardened_bearing_race",
             "gun_barrel_drill": "carbon_steel_blade", "wire_drawing_bench": "fine_steel_wire",
             "shot_peening_cabinet": "peened_steel_gear", "tube_mill": "steel_tube", "ultrasonic_flaw_detector": "certified_steel_tube",
             "isothermal_forge": "titanium_forging", "anodizing_bath": "anodized_titanium_sheet",
             "plate_heat_exchanger": "stacked_plate_pack", "electrical_discharge_machine": "forging_die_insert",
             "radiant_heat_wall": "brazed_plate_pack", "soaking_pit": "soaked_carbon_steel_billet",
             "drop_forge": "drop_forged_carbon_steel_blank", "plasma_arc_furnace": "nitrided_carbon_steel_blank",
             "casting_pit": "heavy_carbon_steel_casting", "mass_driver": "impact_bonded_armor_plate",
             "cryogenic_treater": "cryo_treated_gear", "superconductor_winder": "superconducting_coil",
             "freeze_dryer": "cryo_insulation_panel", "cryo_shatter_mill": "supercooled_frost_quartz",
             "cryo_crystallizer": "cryo_insulation_panel", "vacuum_deposition_chamber": "cryo_treated_gear"} | {k: "machined_cast_iron_housing" for k in CHAT3}
# Industry IV chat 2 parts: id -> name
PARTS = {"rebar": "Rebar", "heavy_coil_spring": "Heavy Coil Spring", "carbon_steel_blade": "Carbon Steel Blade",
         "carbon_steel_saw_blade": "Carbon Steel Saw Blade", "wire_rope": "Wire Rope", "case_hardened_gear": "Case-Hardened Gear",
         "case_hardened_bearing_race": "Case-Hardened Bearing Race"}
# Industry IV chat 3 parts (the Cast Iron foundry line): id -> name
CAST_PARTS = {"sand_core": "Sand Core", "spent_foundry_sand": "Spent Foundry Sand", "housing_pattern": "Housing Pattern",
              "cast_iron_housing": "Cast Iron Housing", "ground_cast_iron_housing": "Ground Cast Iron Housing",
              "machined_cast_iron_housing": "Machined Cast Iron Housing"}
# Industry IV chat 4 parts (the Steel line and the Isothermal Forge): id -> name
STEEL_PARTS = {"fine_steel_wire": "Fine Steel Wire", "peened_steel_gear": "Peened Steel Gear", "peened_steel_spring": "Peened Steel Spring",
               "steel_tube": "Steel Tube", "titanium_tube": "Titanium Tube", "titanium_forging": "Titanium Forging",
               "certified_steel_tube": "Certified Steel Tube", "certified_cast_iron_housing": "Certified Cast Iron Housing",
               "certified_titanium_forging": "Certified Titanium Forging"}
# Industry IV chat 5 parts (Titanium and Blazesteel machines): id -> name
HEAVY_PARTS = {"anodized_titanium_sheet": "Anodized Titanium Sheet", "anodized_titanium_tube": "Anodized Titanium Tube",
               "stacked_plate_pack": "Stacked Plate Pack", "brazed_plate_pack": "Brazed Plate Pack",
               "forging_die_insert": "Forging Die Insert", "spark_cut_nozzle": "Spark-Cut Nozzle",
               "soaked_steel_billet": "Soaked Steel Billet", "soaked_carbon_steel_billet": "Soaked Carbon Steel Billet"}
# Industry IV chat 6 parts (Blazesteel forge machines): id -> name
FORGE_PARTS = {"drop_forged_steel_blank": "Drop-Forged Steel Blank", "drop_forged_carbon_steel_blank": "Drop-Forged Carbon Steel Blank",
               "nitrided_steel_blank": "Nitrided Steel Blank", "nitrided_carbon_steel_blank": "Nitrided Carbon Steel Blank",
               "heavy_carbon_steel_casting": "Heavy Carbon Steel Casting", "impact_bonded_armor_plate": "Impact-Bonded Armor Plate"}
# Cryosteel chat 4 parts (the Cryo Works): id -> name
CRYO_PARTS = {"cryo_treated_gear": "Cryo-Treated Gear", "cryo_treated_bearing_race": "Cryo-Treated Bearing Race",
              "cryo_treated_saw_blade": "Cryo-Treated Saw Blade", "cryo_treated_spring": "Cryo-Treated Spring",
              "cryo_insulation_panel": "Cryo Insulation Panel", "superconducting_coil": "Superconducting Coil"}
# UtilityMetal ids (utility_alloys/materials/UtilityMetal.java): rods and springs of each, gated/ tags for all of them
UTILITY_METALS = ("wrought_iron", "pewter", "babbitt_metal", "brazing_alloy", "silicon_bronze", "spring_steel", "tool_steel",
                  "ferrosilicon", "nichrome", "invar", "constantan", "titanium_carbide", "ductile_iron", "gunmetal",
                  "stainless_steel", "carbon_steel")

LANG: dict[str, str] = {}


def write_json(path: Path, obj) -> None:
    path.parent.mkdir(parents=True, exist_ok=True)
    text = json.dumps(obj, indent=2) + "\n"
    if not path.exists() or path.read_text() != text:
        path.write_text(text)


def merge_tag(path: Path, values) -> None:
    """Union-merges values into a tag file (keeps what other generators put there), sorted: the Industry II and
    Extensions generators sort mineable/pickaxe.json too, so every one of them must leave it sorted."""
    cur = json.loads(path.read_text()) if path.exists() else {"replace": False, "values": []}
    for v in values:
        if v not in cur["values"]:
            cur["values"].append(v)
    cur["values"].sort()
    write_json(path, cur)


def m(i):
    return f"{MOD}:{i}"


def item(i, n=1):
    return [{"item": i}] * n


def tag(t, n=1):
    return [{"tag": t}] * n


def fluid(f, amount):
    return [{"type": "neoforge:single", "fluid": f, "amount": amount}]


# ---------------------------------------------------------------- machines

def machine_models(kind_id: str):
    heat = kind_id in HEATED or kind_id in COLD  # a heater or Cold Plate below: the shaft is on top
    for compressed in (False, True):
        name = f"compressed_{kind_id}" if compressed else kind_id
        e = [box([0, 0, 0], [16, 3, 6], "#casing", faces=("north", "east", "west", "up", "down"), name="footing_n"),
             box([0, 0, 10], [16, 3, 16], "#casing", faces=("east", "south", "west", "up", "down"), name="footing_s"),
             box([0, 0, 6], [6, 3, 10], "#casing", faces=("north", "south", "west", "up", "down"), name="footing_w"),
             box([10, 0, 6], [16, 3, 10], "#casing", faces=("north", "south", "east", "up", "down"), name="footing_e")]
        for i, (x, z) in enumerate([(0, 0), (13, 0), (0, 13), (13, 13)]):
            e.append(box([x, 3, z], [x + 3, 13, z + 3], "#casing", name=f"post{i}"))
        e += [box([3, 3, 3], [13, 5, 13], "#casing", faces=SIDES + ("up",), name="table"),
              box([3, 3, 0], [13, 13, 2], "#panel", name="back_wall"),
              box([0, 13, 0], [16, 16, 3], "#casing", name="ring_n"), box([0, 13, 13], [16, 16, 16], "#casing", name="ring_s"),
              box([0, 13, 3], [3, 16, 13], "#casing", name="ring_w"), box([13, 13, 3], [16, 16, 13], "#casing", name="ring_e")]
        e += {
            # a bench top with a mould box and a pouring ladle
            "lost_wax_bench": [box([2, 5, 2], [14, 7, 14], "#panel", name="bench"), box([4, 7, 4], [9, 10, 12], "#casing", name="mould"),
                               box([10, 7, 6], [13, 11, 10], "#panel", name="ladle")],
            # a sunken bell mould
            "bell_casting_pit": [box([4, 5, 4], [12, 8, 12], "#panel", name="mould_base"),
                                 box([5, 8, 5], [11, 12, 11], "#casing", name="mould_top")],
            # a spinning drum lying between two bearings
            "centrifugal_caster": [box([4, 5, 4], [12, 12, 12], "#panel", name="drum"),
                                   box([1, 7, 7], [4, 10, 9], "#casing", name="bearing_w"),
                                   box([12, 7, 7], [15, 10, 9], "#casing", name="bearing_e")],
            # a sealed crucible with the electrode down its middle and a vacuum port out of the east side
            "vacuum_arc_remelter": [box([5, 5, 5], [11, 11, 11], "#panel", name="crucible"),
                                    box([7, 11, 7], [9, 13, 9], "#casing", name="electrode"),
                                    box([11, 7, 7], [16, 9, 9], "#panel", name="vacuum_port")],
            # a brick-lined box with a door on the south face
            "cementation_furnace": [box([4, 5, 4], [12, 12, 12], "#panel", name="chest"),
                                    box([5, 6, 12], [11, 11, 13], "#casing", name="door")],
            # a long quench trough with a tempering hood over one end
            "quench_temper_line": [box([3, 5, 4], [13, 8, 12], "#panel", name="trough"),
                                   box([8, 8, 5], [12, 12, 11], "#panel", name="hood")],
            # two stands of rolls
            "rail_mill": [box([2, 7, 5], [14, 9, 7], "#panel", name="roll_upper"),
                          box([2, 5, 9], [14, 7, 11], "#panel", name="roll_lower"),
                          box([2, 5, 5], [4, 11, 11], "#casing", name="stand_w"),
                          box([12, 5, 5], [14, 11, 11], "#casing", name="stand_e")],
            # a pair of grooved rolls between two stands, with an exit guide
            "rebar_mill": [box([2, 5, 4], [4, 11, 10], "#casing", name="stand_w"),
                           box([12, 5, 4], [14, 11, 10], "#casing", name="stand_e"),
                           box([4, 5, 6], [12, 7, 8], "#panel", name="roll_lower"),
                           box([4, 7, 6], [12, 9, 8], "#panel", name="roll_upper"),
                           box([6, 5, 10], [10, 6, 14], "#panel", name="guide")],
            # a mandrel between two bearings with four coils on it
            "spring_coiler": [box([2, 5, 7], [3, 8, 9], "#casing", name="bearing_w"),
                              box([13, 5, 7], [14, 8, 9], "#casing", name="bearing_e"),
                              box([2, 8, 7], [14, 9, 9], "#casing", name="mandrel")]
                             + [box([x, 6, 6], [x + 1, 11, 10], "#panel", name=f"coil{i}") for i, x in enumerate((4, 6, 8, 10))],
            # a grinding wheel standing in a coolant trough, on an axle
            "edge_grinder": [box([4, 5, 4], [12, 6, 12], "#casing", name="trough"),
                             box([7, 6, 4], [9, 13, 12], "#panel", name="wheel"),
                             box([4, 9, 7], [7, 10, 9], "#casing", name="axle_w"),
                             box([9, 9, 7], [12, 10, 9], "#casing", name="axle_e")],
            # a track with a spindle at one end and the twisting head at the other, three strands between
            "wire_rope_walk": [box([2, 5, 6], [14, 6, 10], "#casing", name="track"),
                               box([2, 6, 7], [4, 10, 9], "#casing", name="spindle"),
                               box([9, 6, 5], [13, 11, 11], "#panel", name="head"),
                               box([4, 7, 8], [9, 8, 9], "#panel", name="strand0"),
                               box([4, 8, 7], [9, 9, 8], "#panel", name="strand1"),
                               box([4, 9, 8], [9, 10, 9], "#panel", name="strand2")],
            # an open tank of hardening fluid with a hanging rack
            "case_hardening_bath": [box([3, 5, 3], [13, 11, 4], "#casing", name="wall_n"),
                                    box([3, 5, 12], [13, 11, 13], "#casing", name="wall_s"),
                                    box([3, 5, 4], [4, 11, 12], "#casing", name="wall_w"),
                                    box([12, 5, 4], [13, 11, 12], "#casing", name="wall_e"),
                                    box([4, 5, 4], [12, 9, 12], "#panel", name="bath"),
                                    box([7, 9, 7], [9, 13, 9], "#casing", name="hanger")],
            # a long barrel tube on two rests, the drill head at the front
            "gun_barrel_drill": [box([6, 5, 5], [10, 7, 7], "#casing", name="rest_n"),
                                 box([6, 5, 10], [10, 7, 12], "#casing", name="rest_s"),
                                 box([6, 7, 3], [10, 11, 12], "#panel", name="barrel"),
                                 box([5, 6, 12], [11, 12, 15], "#casing", name="head")],
            # a brick oven with a door and a flue
            "core_oven": [box([4, 5, 4], [12, 11, 12], "#panel", name="oven"),
                          box([5, 6, 12], [11, 10, 13], "#casing", name="door"),
                          box([6, 11, 6], [10, 13, 10], "#casing", name="flue")],
            # a tumbling drum under a hopper, with a screen chute
            "sand_reclaimer": [box([3, 5, 5], [13, 10, 11], "#panel", name="drum"),
                               box([5, 10, 5], [11, 13, 11], "#casing", name="hopper"),
                               box([2, 6, 7], [3, 9, 9], "#casing", name="bearing_w"),
                               box([13, 6, 7], [14, 9, 9], "#casing", name="bearing_e"),
                               box([4, 5, 11], [12, 6, 14], "#casing", name="chute")],
            # a bench with a vice and a pattern block on it
            "pattern_shop_bench": [box([2, 5, 3], [14, 7, 13], "#casing", name="bench"),
                                   box([11, 7, 4], [13, 11, 8], "#panel", name="vice"),
                                   box([4, 7, 6], [9, 10, 10], "#panel", name="pattern")],
            # a conveyor of moulds under a pouring ladle
            "casting_conveyor": [box([1, 5, 6], [15, 6, 10], "#casing", name="belt"),
                                 box([1, 6, 5], [3, 8, 11], "#casing", name="roller_w"),
                                 box([13, 6, 5], [15, 8, 11], "#casing", name="roller_e"),
                                 box([4, 6, 7], [6, 8, 9], "#panel", name="mould0"),
                                 box([10, 6, 7], [12, 8, 9], "#panel", name="mould1"),
                                 box([6, 8, 5], [10, 12, 11], "#panel", name="ladle")],
            # two pulleys and a belt
            "belt_grinder": [box([2, 5, 6], [5, 11, 10], "#casing", name="pulley_w"),
                             box([11, 5, 6], [14, 11, 10], "#casing", name="pulley_e"),
                             box([5, 10, 7], [11, 11, 9], "#panel", name="belt_top"),
                             box([5, 5, 7], [11, 6, 9], "#panel", name="belt_bottom")],
            # a column with an arm and a chuck over a table
            "drill_press": [box([6, 5, 10], [10, 13, 13], "#casing", name="column"),
                            box([5, 10, 5], [11, 12, 13], "#casing", name="arm"),
                            box([7, 6, 6], [9, 10, 8], "#panel", name="chuck")],
            # a bench with a die plate at one end and a draw spool at the other, the wire between
            "wire_drawing_bench": [box([2, 5, 5], [14, 7, 11], "#casing", name="bench"),
                                   box([4, 7, 6], [6, 11, 10], "#panel", name="die_plate"),
                                   box([10, 7, 5], [13, 12, 11], "#panel", name="spool"),
                                   box([6, 8, 7.5], [10, 9, 8.5], "#casing", name="wire")],
            # a blast cabinet with a window, a shot hopper on top and two glove ports
            "shot_peening_cabinet": [box([3, 5, 3], [13, 11, 13], "#panel", name="cabinet"),
                                     box([5, 6, 13], [11, 10, 14], "#casing", name="window"),
                                     box([6, 11, 6], [10, 13, 10], "#casing", name="hopper"),
                                     box([3, 7, 13], [5, 9, 15], "#casing", name="glove_w"),
                                     box([11, 7, 13], [13, 9, 15], "#casing", name="glove_e")],
            # two roll stands with a tube running through them
            "tube_mill": [box([4, 5, 4], [6, 11, 12], "#casing", name="stand_a"),
                          box([9, 5, 4], [11, 11, 12], "#casing", name="stand_b"),
                          box([1, 7, 6], [15, 10, 10], "#panel", name="tube"),
                          box([6, 6, 7], [9, 7, 9], "#casing", name="mandrel")],
            # a couplant tank with a scanned part in it and a probe arm over it
            "ultrasonic_flaw_detector": [box([3, 5, 4], [11, 9, 12], "#panel", name="tank"),
                                         box([11, 5, 7], [13, 13, 9], "#casing", name="column"),
                                         box([5, 11, 7], [13, 13, 9], "#casing", name="arm"),
                                         box([5, 9, 7], [7, 11, 9], "#panel", name="probe")],
            # a hot die set: a bottom die, the ram, a top die and two heater rods
            "isothermal_forge": [box([4, 5, 4], [12, 8, 12], "#panel", name="bottom_die"),
                                 box([5, 8, 5], [11, 10, 11], "#casing", name="workpiece"),
                                 box([4, 10, 4], [12, 12, 12], "#panel", name="top_die"),
                                 box([7, 12, 7], [9, 13, 9], "#casing", name="ram"),
                                 box([2, 8, 7], [4, 11, 9], "#casing", name="heater_w"),
                                 box([12, 8, 7], [14, 11, 9], "#casing", name="heater_e")],
            # an open electrolyte tank with a rack of plates hanging in it and two busbars on top
            "anodizing_bath": [box([3, 5, 3], [13, 6, 13], "#casing", name="floor"),
                               box([3, 6, 3], [13, 10, 4], "#casing", name="wall_n"),
                               box([3, 6, 12], [13, 10, 13], "#casing", name="wall_s"),
                               box([3, 6, 4], [4, 10, 12], "#casing", name="wall_w"),
                               box([12, 6, 4], [13, 10, 12], "#casing", name="wall_e"),
                               box([4, 6, 4], [12, 9, 12], "#panel", name="bath"),
                               box([5, 9, 6], [6, 13, 10], "#casing", name="plate_a"),
                               box([10, 9, 6], [11, 13, 10], "#casing", name="plate_b"),
                               box([4, 12, 7], [12, 13, 9], "#casing", name="busbar")],
            # a stack of thin plates between two frame plates, with four tie rods and a port on each side
            "plate_heat_exchanger": [box([4, 5, 4], [12, 6, 12], "#casing", name="frame_bottom")]
                                    + [box([5, 6 + i, 5], [11, 7 + i, 11], "#panel", name=f"plate{i}") for i in (0, 2, 4)]
                                    + [box([5, 7 + i, 5], [11, 8 + i, 11], "#casing", name=f"gasket{i}") for i in (0, 2, 4)]
                                    + [box([4, 12, 4], [12, 13, 12], "#casing", name="frame_top"),
                                       box([2, 7, 7], [5, 9, 9], "#casing", name="port_w"),
                                       box([11, 7, 7], [14, 9, 9], "#casing", name="port_e"),
                                       box([4, 6, 4], [5, 12, 5], "#casing", name="rod_a"),
                                       box([11, 6, 11], [12, 12, 12], "#casing", name="rod_b")],
            # a work tank with the part in it, an electrode head above and a power box on the side
            "electrical_discharge_machine": [box([3, 5, 4], [13, 8, 12], "#panel", name="tank"),
                                             box([6, 8, 7], [10, 9, 9], "#casing", name="workpiece"),
                                             box([7, 9, 7], [9, 12, 9], "#casing", name="electrode"),
                                             box([5, 12, 5], [11, 13, 11], "#casing", name="head"),
                                             box([11, 8, 4], [13, 12, 8], "#panel", name="power_box"),
                                             box([3, 8, 4], [5, 13, 6], "#casing", name="column")],
            # a tall radiant panel wall with a frame and three glowing rows
            "radiant_heat_wall": [box([2, 5, 10], [14, 13, 12], "#casing", name="frame"),
                                  box([3, 6, 9], [13, 8, 10], "#panel", name="row0"),
                                  box([3, 8, 9], [13, 10, 10], "#panel", name="row1"),
                                  box([3, 10, 9], [13, 12, 10], "#panel", name="row2"),
                                  box([2, 5, 6], [4, 13, 10], "#casing", name="side_w"),
                                  box([12, 5, 6], [14, 13, 10], "#casing", name="side_e"),
                                  box([5, 5, 6], [11, 7, 9], "#casing", name="shelf")],
            # a sunken pit with a heavy lid slid half open and ingots standing in the glow
            "soaking_pit": [box([3, 5, 3], [13, 7, 13], "#casing", name="rim"),
                            box([4, 7, 4], [12, 9, 12], "#panel", name="glow"),
                            box([4, 9, 4], [12, 11, 9], "#casing", name="lid"),
                            box([5, 9, 10], [6, 12, 11], "#casing", name="ingot_a"),
                            box([7, 9, 10], [8, 12, 11], "#casing", name="ingot_b"),
                            box([9, 9, 10], [10, 12, 11], "#casing", name="ingot_c")],
            # an anvil block under two guide columns with a heavy hammer head hung on top
            "drop_forge": [box([4, 5, 4], [12, 7, 12], "#casing", name="anvil"),
                           box([6, 7, 6], [10, 8, 10], "#panel", name="die"),
                           box([3, 7, 3], [5, 13, 5], "#casing", name="column_a"),
                           box([11, 7, 11], [13, 13, 13], "#casing", name="column_b"),
                           box([5, 10, 5], [11, 13, 11], "#panel", name="hammer"),
                           box([7, 13, 7], [9, 14, 9], "#casing", name="lug")],
            # a domed furnace shell with a plasma torch in the roof and a glowing hearth
            "plasma_arc_furnace": [box([3, 5, 3], [13, 6, 13], "#casing", name="hearth"),
                                   box([4, 6, 4], [12, 9, 12], "#panel", name="plasma"),
                                   box([3, 9, 3], [13, 11, 13], "#casing", name="dome_lower"),
                                   box([5, 11, 5], [11, 12, 11], "#casing", name="dome_upper"),
                                   box([7, 12, 7], [9, 14, 9], "#panel", name="torch"),
                                   box([13, 7, 7], [16, 9, 9], "#casing", name="gas_port")],
            # a wide open sand pit with a pouring spout and a pattern box in it
            "casting_pit": [box([2, 5, 2], [14, 6, 14], "#casing", name="floor"),
                            box([2, 6, 2], [14, 8, 3], "#casing", name="wall_n"),
                            box([2, 6, 13], [14, 8, 14], "#casing", name="wall_s"),
                            box([2, 6, 3], [3, 8, 13], "#casing", name="wall_w"),
                            box([13, 6, 3], [14, 8, 13], "#casing", name="wall_e"),
                            box([3, 6, 3], [13, 7, 13], "#panel", name="sand"),
                            box([5, 7, 5], [11, 8, 11], "#casing", name="mould"),
                            box([7, 8, 1], [9, 10, 5], "#panel", name="spout")],
            # a long launch tube on two stands, ringed with accelerator coils, ending in a target block
            "mass_driver": [box([2, 5, 3], [4, 8, 13], "#casing", name="stand_w"),
                            box([12, 5, 3], [14, 8, 13], "#casing", name="stand_e"),
                            box([4, 8, 7], [12, 10, 9], "#casing", name="tube")]
                           + [box([x, 7, 6], [x + 1, 11, 10], "#panel", name=f"coil{i}") for i, x in enumerate((5, 7, 9, 11))]
                           + [box([12, 6, 5], [14, 12, 11], "#panel", name="target")],
            # an insulated soak tank under a hinged lid with a frost-rimmed fill port on the south face
            "cryogenic_treater": [box([3, 5, 3], [13, 6, 13], "#casing", name="base"),
                                  box([4, 6, 4], [12, 11, 12], "#panel", name="dewar"),
                                  box([3, 11, 3], [13, 12, 13], "#casing", name="lid"),
                                  box([6, 8, 12], [10, 10, 15], "#casing", name="fill_port")],
            # a spool winder: two end plates, a core drum with a cold-wound coil and a feed arm
            "superconductor_winder": [box([2, 5, 5], [4, 12, 11], "#casing", name="plate_w"),
                                      box([12, 5, 5], [14, 12, 11], "#casing", name="plate_e"),
                                      box([4, 7, 6], [12, 10, 10], "#panel", name="coil"),
                                      box([7, 5, 3], [9, 12, 5], "#casing", name="feed_arm"),
                                      box([5, 10, 10], [11, 12, 13], "#casing", name="spool")],
            # a bell-jar vacuum chamber on a cold shelf with a pump port on the east face
            "freeze_dryer": [box([3, 5, 3], [13, 7, 13], "#casing", name="shelf"),
                             box([4, 7, 4], [12, 12, 12], "#panel", name="chamber"),
                             box([6, 12, 6], [10, 13, 10], "#casing", name="cap"),
                             box([12, 8, 7], [16, 10, 9], "#casing", name="pump_port")],
            # a hopper over a pair of shatter hammers in a frosted pit
            "cryo_shatter_mill": [box([3, 5, 3], [13, 8, 13], "#panel", name="pit"),
                                  box([5, 8, 5], [11, 11, 11], "#casing", name="hopper"),
                                  box([7, 11, 7], [9, 12, 9], "#panel", name="chute"),
                                  box([2, 8, 6], [5, 12, 10], "#casing", name="hammer_w"),
                                  box([11, 8, 6], [14, 12, 10], "#casing", name="hammer_e")],
            # a freezing tunnel: a belt floor, two walls, a roof with a blower on top
            "flash_freezer": [box([2, 5, 3], [14, 6, 13], "#casing", name="belt"),
                              box([2, 6, 3], [14, 11, 5], "#casing", name="wall_n"),
                              box([2, 6, 11], [14, 11, 13], "#casing", name="wall_s"),
                              box([2, 11, 3], [14, 12, 13], "#panel", name="roof"),
                              box([5, 12, 5], [11, 13, 11], "#casing", name="blower")],
            # a tall brine tank with a seed crystal rod and a feed pipe
            "cryo_crystallizer": [box([3, 5, 3], [13, 6, 13], "#casing", name="base"),
                                  box([4, 6, 4], [12, 12, 12], "#panel", name="tank"),
                                  box([6, 12, 6], [10, 13, 10], "#casing", name="rod_cap"),
                                  box([12, 7, 7], [15, 9, 9], "#casing", name="feed_pipe")],
            # a bell-jar deposition chamber over a vapour boat, with a pump port on the east face
            "vacuum_deposition_chamber": [box([3, 5, 3], [13, 7, 13], "#casing", name="stage"),
                                          box([5, 7, 5], [11, 8, 11], "#panel", name="boat"),
                                          box([4, 8, 4], [12, 12, 12], "#panel", name="jar"),
                                          box([3, 12, 3], [13, 13, 13], "#casing", name="lid"),
                                          box([12, 8, 7], [16, 10, 9], "#casing", name="pump_port")],
        }[kind_id]
        if compressed:
            for i, (x, z) in enumerate([(0.5, 0.5), (14.5, 0.5), (0.5, 14.5), (14.5, 14.5)]):
                e.append(box([x, 13, z], [x + 1, 16.5, z + 1], "#panel", name=f"stud{i}"))
        shaft_y = [13, 16] if heat else [0, 3]
        e.append(box([6, shaft_y[0], 6], [10, shaft_y[1], 10],
                     {f: "#axis" for f in SIDES} | {"up": "#axis_top", "down": "#axis_top"},
                     uv={s: [6, 0, 10, 16] for s in SIDES} | {"up": [6, 6, 10, 10], "down": [6, 6, 10, 10]}, name="shaft"))
        t = {"casing": f"{MOD}:block/{name}/casing", "panel": f"{MOD}:block/{name}/panel",
             "axis": "create:block/axis", "axis_top": "create:block/axis_top"}
        write_model(f"block/{name}/block", {"parent": "minecraft:block/block", "textures": t | {"particle": t["casing"]}, "elements": e})
        write_json(ASSETS / "blockstates" / f"{name}.json", {"variants": {"": {"model": f"{MOD}:block/{name}/block"}}})
        write_json(ASSETS / "models" / "item" / f"{name}.json", {"parent": f"{MOD}:block/{name}/block"})


def machine_textures(kind_id: str, casing_ramp, accent):
    from PIL import Image
    sheet = Image.open(TEXTURES / "block/steel_sheet_block.png").convert("RGBA")
    r, g, b = accent
    accent_ramp = ramp((r // 5, g // 5, b // 5), (r // 2, g // 2, b // 2), (min(255, r + 40), min(255, g + 40), min(255, b + 40)))
    for compressed in (False, True):
        name = f"compressed_{kind_id}" if compressed else kind_id
        save_texture(f"block/{name}/casing", recolour(sheet, DARK if compressed else casing_ramp))
        panel = recolour(sheet, accent_ramp)
        px = panel.load()
        for y in range(2, 6):
            for x in range(3, 13):
                px[x, y] = (8, 12, 20, 255) if (x + y) % 6 else accent + (255,)
        save_texture(f"block/{name}/panel", panel)


def machines():
    for kind_id in KINDS:
        name, casing_ramp, accent, centre, summary, cond, behaviour = MACHINES[kind_id]
        machine_textures(kind_id, casing_ramp, accent)
        machine_models(kind_id)
        metal = "bronze" if kind_id in BRONZE else ("cryosteel" if kind_id in CRYO else "steel" if kind_id in DEEP else "titanium" if kind_id in ("vacuum_arc_remelter", "isothermal_forge") + CHAT5_TITANIUM
                 else "blazesteel" if kind_id in CHAT5_BLAZESTEEL + CHAT6 else "cast_iron" if kind_id in CHAT3
                 else "steel" if kind_id in CHAT4_STEEL else "carbon_steel")
        gear_metal = "carbon_steel" if metal == "blazesteel" else metal  # no Blazesteel gear exists
        for compressed in (False, True):
            mid = f"compressed_{kind_id}" if compressed else kind_id
            write_json(DATA / "loot_table" / "blocks" / f"{mid}.json", {
                "type": "minecraft:block",
                "pools": [{"rolls": 1.0, "bonus_rolls": 0.0,
                           "entries": [{"type": "minecraft:item", "name": m(mid)}],
                           "conditions": [{"condition": "minecraft:survives_explosion"}]}],
                "random_sequence": f"{MOD}:blocks/{mid}"})
            if compressed:
                # chat 1 twins take 2 bolts; each chat 2 twin takes 2 of the part its kind (or a sibling) makes
                corner = {"item": m(SIGNATURE[kind_id])} if kind_id in SIGNATURE else {"item": m("bronze_rivets")} if kind_id in BRONZE else {"tag": f"{MOD}:gated/bolts/{metal}"}
                recipe = {"type": "minecraft:crafting_shaped", "category": "misc",
                          "pattern": ["GMG", "SXS", "BSB"],
                          "key": {"S": {"item": m(f"{metal}_sheet_block")}, "X": {"item": m(kind_id)},
                                  "M": {"item": m(MECH.get(kind_id, "cryo_mechanism" if kind_id in CRYO else "thermal_mechanism"))},
                                  "G": {"tag": f"{MOD}:gated/gears/{gear_metal}"}, "B": corner},
                          "result": {"count": 1, "id": m(mid)}}
            else:
                # The Cementation Furnace and the Quench & Temper Line come before the first Carbon Steel Ingot, so they
                # are Titanium machines like the Remelter; the Rail Mill and every later kind need Carbon Steel.
                metal_base = "bronze" if kind_id in BRONZE else ("cryosteel" if kind_id in CRYO else "steel" if kind_id in DEEP else "cast_iron" if kind_id in CHAT3 else "steel" if kind_id in CHAT4_STEEL
                              else "titanium" if kind_id in CHAT1 and kind_id != "rail_mill" or kind_id == "isothermal_forge"
                              or kind_id in CHAT5_TITANIUM else "blazesteel" if kind_id in CHAT5_BLAZESTEEL + CHAT6 else "carbon_steel")
                casing = "create:copper_casing" if kind_id in BRONZE else (m("cryo_forge_casing") if kind_id in CRYO else m("steel_casing") if kind_id in DEEP else "create:brass_casing" if kind_id in CHAT3 else m("steel_casing") if kind_id in CHAT4_STEEL
                          else m("titanium_casing"))
                recipe = {"type": "minecraft:crafting_shaped", "category": "misc",
                          "pattern": ["BRB", "GMG", "BCB"],
                          "key": {"B": {"item": m(f"{metal_base}_sheet_block")}, "R": centre,
                                  "G": {"tag": f"{MOD}:gated/gears/{'carbon_steel' if metal_base == 'blazesteel' else metal_base}"},
                                  "M": {"item": m(MECH.get(kind_id, "cryo_mechanism" if kind_id in CRYO else "thermal_mechanism"))},
                                  "C": {"item": casing}},
                          "result": {"count": 1, "id": m(mid)}}
            write_json(REC / "crafting" / "industry4" / f"{mid}.json", recipe)
            LANG[f"block.{MOD}.{mid}"] = ("Compressed " if compressed else "") + name
            LANG[f"block.{MOD}.{mid}.tooltip.summary"] = (
                f"A _{name}_ that works _twice as fast_, up to _16 runs_ per cycle, with 8x the stress"
                + (" and an 8x tank." if kind_id in TANKED else ".")
                if compressed else summary)
            LANG[f"block.{MOD}.{mid}.tooltip.condition1"] = cond
            LANG[f"block.{MOD}.{mid}.tooltip.behaviour1"] = behaviour if not compressed else f"Takes _8x_ the stress of a {name}."
    merge_tag(RES / "data" / "minecraft" / "tags" / "block" / "mineable" / "pickaxe.json",
              [m(f"{p}{k}") for k in KINDS for p in ("", "compressed_")])
    LANG[f"{MOD}.industry4.needs_heat"] = "Needs %s heat below"
    LANG[f"{MOD}.industry4.needs_vacuum"] = "Needs a running Vacuum Pump beside it"
    LANG[f"{MOD}.industry4.vacuum_on"] = "Vacuum: pump running"
    LANG[f"{MOD}.industry4.needs_cold"] = "Needs a %s Cold Plate beside it"
    LANG[f"{MOD}.industry4.cold"] = "Cold: %s (needs %s)"
    LANG[f"{MOD}.jei.industry4.cold"] = "Cold Plate: %s"
    LANG[f"{MOD}.industry4.heat.none"] = "no"
    LANG[f"{MOD}.industry4.heat.heated"] = "Heated"
    LANG[f"{MOD}.industry4.heat.superheated"] = "Superheated"
    LANG[f"{MOD}.jei.industry4.time"] = "%s s"
    for rn, title in RECIPE_NAMES.values():
        LANG[f"{MOD}.recipe.{rn}"] = title


# ---------------------------------------------------------------- items

def items():
    from PIL import Image
    ingot = Image.open(TEXTURES / "item/steel_ingot.png").convert("RGBA")
    save_texture("item/degassed_steel_billet", recolour(ingot, ramp((44, 48, 56), (150, 158, 170), (236, 240, 246))))
    bar = recolour(Image.open(TEXTURES / "item/carbon_steel_ingot.png").convert("RGBA"),
                   ramp((24, 20, 22), (78, 70, 74), (150, 140, 136)))
    px = bar.load()
    # the blisters: a few raised light spots on the opaque pixels
    for x, y in ((5, 7), (8, 6), (10, 9), (6, 10), (9, 11)):
        if px[x, y][3]:
            px[x, y] = (186, 176, 170, 255)
    save_texture("item/blister_steel_bar", bar)
    for i in ("degassed_steel_billet", "blister_steel_bar"):
        write_json(ASSETS / "models" / "item" / f"{i}.json", {"parent": "minecraft:item/generated", "textures": {"layer0": f"{MOD}:item/{i}"}})
    LANG[f"item.{MOD}.degassed_steel_billet"] = "Degassed Steel Billet"
    LANG[f"item.{MOD}.blister_steel_bar"] = "Blister Steel Bar"
    LANG[f"fluid_type.{MOD}.molten_carbon_steel"] = "Molten Carbon Steel"
    parts()


def saw_blade_texture():
    """A toothed disc with an arbor hole, shaded from the Carbon Steel ramp (no source texture to recolour)."""
    import math
    from PIL import Image
    img = Image.new("RGBA", (16, 16), (0, 0, 0, 0))
    px = img.load()
    for y in range(16):
        for x in range(16):
            dx, dy = x - 7.5, y - 7.5
            r = math.hypot(dx, dy)
            angle = math.atan2(dy, dx)
            tooth = (angle / (2 * math.pi) * 12) % 1.0  # 12 teeth
            edge = 6.0 + (1.5 if tooth < 0.45 else 0.0)
            if r > edge or r < 1.5:
                continue
            light = 0.5 + 0.35 * (-dx - dy) / 10.6  # lit from the top left
            if r > 5.6:
                light += 0.2  # the ground rim
            if abs(r - 3.5) < 0.5:
                light -= 0.25  # the hub ring
            light = max(0.0, min(1.0, light))
            lo, mid, hi = CARBON[0][1], CARBON[1][1], CARBON[2][1]
            a, b, t = (lo, mid, light * 2) if light < 0.5 else (mid, hi, light * 2 - 1)
            px[x, y] = tuple(int(a[i] + (b[i] - a[i]) * t) for i in range(3)) + (255,)
    return img


def parts():
    from PIL import Image

    def src(name):
        return Image.open(TEXTURES / f"item/{name}.png").convert("RGBA")

    rebar = recolour(src("steel_rod"), ramp((36, 26, 22), (104, 84, 74), (176, 160, 150)))
    px = rebar.load()
    for y in range(16):  # the ribs: every third opaque pixel along the diagonal a shade darker
        for x in range(16):
            r, g, b, a = px[x, y]
            if a and (x + y) % 3 == 0:
                px[x, y] = (r * 3 // 4, g * 3 // 4, b * 3 // 4, a)
    save_texture("item/rebar", rebar)
    save_texture("item/heavy_coil_spring", recolour(src("carbon_steel_spring"), ramp((10, 12, 22), (54, 70, 104), (190, 204, 230))))
    save_texture("item/carbon_steel_blade", recolour(src("folded_steel_blade"), ramp((18, 22, 34), (84, 100, 132), (226, 234, 248))))
    save_texture("item/carbon_steel_saw_blade", saw_blade_texture())
    save_texture("item/wire_rope", recolour(src("rope"), ramp((26, 30, 38), (96, 108, 126), (196, 206, 220))))
    temper = ramp((38, 26, 18), (150, 108, 58), (234, 206, 140))  # the straw-to-bronze skin of a hardened part
    save_texture("item/case_hardened_gear", recolour(src("carbon_steel_gear"), temper))
    save_texture("item/case_hardened_bearing_race", recolour(src("carbon_steel_bushing"), temper))
    for i, name in PARTS.items():
        write_json(ASSETS / "models" / "item" / f"{i}.json", {"parent": "minecraft:item/generated", "textures": {"layer0": f"{MOD}:item/{i}"}})
        LANG[f"item.{MOD}.{i}"] = name
    cast_parts()
    steel_parts()
    heavy_parts()
    forge_parts()
    cryo_parts()
    # The Formwork's rebar slot (FormworkBlockEntity.REBAR) takes a Steel Rod or a Rebar.
    write_json(DATA / "tags" / "item" / "rebar.json", {"replace": False, "values": [f"#{MOD}:gated/rods/steel", m("rebar")]})


def _blend(ramp_, t):
    lo, mid, hi = ramp_[0][1], ramp_[1][1], ramp_[2][1]
    a, b, f = (lo, mid, t * 2) if t < 0.5 else (mid, hi, t * 2 - 1)
    return tuple(int(a[i] + (b[i] - a[i]) * f) for i in range(3)) + (255,)


def housing_texture(stage: int):
    """A cast housing seen from the front: a block with a bore. Stage 0 rough (flash fins and a dull skin), 1 ground (clean,
    even skin), 2 machined (bright faces, a ringed bore)."""
    from PIL import Image
    img = Image.new("RGBA", (16, 16), (0, 0, 0, 0))
    px = img.load()
    for y in range(3, 14):
        for x in range(2, 14):
            light = 0.55 + 0.35 * (-(x - 7.5) - (y - 8)) / 14
            if stage == 0 and (x * 7 + y * 13) % 5 == 0:
                light -= 0.18  # rough skin
            if stage == 2:
                light += 0.12
            px[x, y] = _blend(CAST, max(0.0, min(1.0, light)))
    for y in range(6, 11):  # the bore
        for x in range(5, 11):
            d = (x - 7.5) ** 2 + (y - 8) ** 2
            if d < 7:
                px[x, y] = (10, 10, 14, 255)
            elif stage == 2 and d < 11:
                px[x, y] = _blend(CAST, 1.0)  # the chamfered ring
    if stage == 0:  # the flash fins along the top and the right side
        for x in (3, 6, 9, 12):
            px[x, 2] = _blend(CAST, 0.35)
        for y in (5, 8, 11):
            px[14, y] = _blend(CAST, 0.35)
    return img


def pattern_texture():
    """A wooden pattern: a block with a raised boss and a core print."""
    from PIL import Image
    img = Image.new("RGBA", (16, 16), (0, 0, 0, 0))
    px = img.load()
    wood = ramp((70, 44, 22), (156, 110, 60), (220, 176, 110))
    for y in range(4, 13):
        for x in range(2, 14):
            grain = 0.45 + 0.2 * (((x // 2) + y) % 3) / 2 + 0.25 * (-(x - 8) - (y - 8)) / 16
            px[x, y] = _blend(wood, max(0.0, min(1.0, grain)))
    for y in range(6, 11):  # the boss
        for x in range(6, 11):
            px[x, y] = _blend(wood, 0.9 if x + y < 15 else 0.3)
    for x in range(2, 14):  # a dark edge below
        px[x, 12] = _blend(wood, 0.05)
    return img


def cast_parts():
    from PIL import Image
    sand = Image.open(TEXTURES / "item/casting_sand.png").convert("RGBA")
    core = recolour(sand, ramp((70, 40, 20), (160, 104, 56), (222, 172, 108)))
    px = core.load()
    for x, y in ((4, 5), (9, 4), (7, 9), (11, 10), (5, 11)):  # baked-in binder specks
        if px[x, y][3]:
            px[x, y] = (60, 34, 18, 255)
    save_texture("item/sand_core", core)
    save_texture("item/spent_foundry_sand", recolour(sand, ramp((22, 22, 24), (74, 72, 70), (138, 132, 124))))
    save_texture("item/housing_pattern", pattern_texture())
    save_texture("item/cast_iron_housing", housing_texture(0))
    save_texture("item/ground_cast_iron_housing", housing_texture(1))
    save_texture("item/machined_cast_iron_housing", housing_texture(2))
    for i, name in CAST_PARTS.items():
        write_json(ASSETS / "models" / "item" / f"{i}.json", {"parent": "minecraft:item/generated", "textures": {"layer0": f"{MOD}:item/{i}"}})
        LANG[f"item.{MOD}.{i}"] = name


def certified(img):
    """Adds the green check stamp of a passed scan in the bottom right corner."""
    img = img.copy()
    px = img.load()
    for x, y in ((9, 12), (10, 13), (11, 12), (12, 11), (13, 10)):
        px[x, y] = (70, 230, 110, 255)
    for x, y in ((9, 13), (10, 14), (11, 13), (12, 12), (13, 11), (14, 10)):  # a dark underline so it reads on light parts
        if px[x, y][3] == 0 or px[x, y][:3] != (70, 230, 110):
            px[x, y] = (12, 60, 28, 255)
    return img


def steel_parts():
    from PIL import Image

    def src(name):
        return Image.open(TEXTURES / f"item/{name}.png").convert("RGBA")

    def dimpled(img):
        img = img.copy()
        px = img.load()
        for y in range(16):  # the peening dimples: a scatter of darker pixels over the opaque ones
            for x in range(16):
                r, g, b, a = px[x, y]
                if a and (x * 5 + y * 3) % 7 == 0:
                    px[x, y] = (r * 2 // 3, g * 2 // 3, b * 2 // 3, a)
        return img

    steel = ramp((40, 44, 52), (130, 136, 148), (214, 220, 232))
    save_texture("item/fine_steel_wire", recolour(src("steel_wire"), ramp((50, 54, 62), (170, 176, 190), (244, 248, 252))))
    save_texture("item/peened_steel_gear", dimpled(recolour(src("steel_gear"), ramp((46, 40, 36), (130, 124, 120), (206, 200, 196)))))
    save_texture("item/peened_steel_spring", dimpled(recolour(src("steel_spring"), ramp((46, 40, 36), (130, 124, 120), (206, 200, 196)))))
    steel_tube = recolour(src("scope_tube"), steel)
    save_texture("item/steel_tube", steel_tube)
    save_texture("item/titanium_tube", recolour(src("scope_tube"), TITANIUM))
    hot = ramp((56, 34, 28), (166, 120, 96), (236, 206, 178))  # the straw-brown of a fresh forging
    forging = recolour(src("titanium_ingot"), hot)
    save_texture("item/titanium_forging", forging)
    save_texture("item/certified_steel_tube", certified(steel_tube))
    save_texture("item/certified_cast_iron_housing", certified(housing_texture(2)))
    save_texture("item/certified_titanium_forging", certified(forging))
    for i, name in STEEL_PARTS.items():
        write_json(ASSETS / "models" / "item" / f"{i}.json", {"parent": "minecraft:item/generated", "textures": {"layer0": f"{MOD}:item/{i}"}})
        LANG[f"item.{MOD}.{i}"] = name


def heavy_parts():
    """Chat 5 parts: anodized titanium, the plate packs, the EDM parts and the soaked billets."""
    import math
    from PIL import Image

    def src(name):
        return Image.open(TEXTURES / f"item/{name}.png").convert("RGBA")

    anodized = ramp((30, 16, 70), (110, 70, 190), (120, 230, 230))  # the purple-to-teal of a thin oxide film
    save_texture("item/anodized_titanium_sheet", recolour(src("titanium_sheet"), anodized))
    save_texture("item/anodized_titanium_tube", recolour(src("scope_tube"), anodized))

    def pack(braze):
        img = Image.new("RGBA", (16, 16), (0, 0, 0, 0))
        px = img.load()
        for i, y in enumerate(range(3, 14)):  # alternating plates and gaskets
            plate = i % 2 == 0
            for x in range(2, 14):
                if plate:
                    t = 0.45 + 0.4 * (7.5 - x) / 12
                    px[x, y] = _blend(anodized, max(0.0, min(1.0, t)))
                else:
                    px[x, y] = (22, 22, 26, 255)
        for y in range(3, 14):  # the clamp plates, top and bottom, and the tie rods
            px[2, y] = px[13, y] = _blend(TITANIUM, 0.3 if y % 2 else 0.6)
        for x in range(2, 14):
            px[x, 3] = px[x, 13] = _blend(TITANIUM, 0.85)
        if braze:  # the brazed seams: a bright gold bead on every gasket line and a glint on the end
            for i, y in enumerate(range(3, 14)):
                if i % 2 == 1:
                    for x in range(2, 14):
                        px[x, y] = (214, 168, 70, 255) if (x + y) % 3 else (250, 220, 130, 255)
        return img

    save_texture("item/stacked_plate_pack", pack(False))
    save_texture("item/brazed_plate_pack", pack(True))

    die = Image.new("RGBA", (16, 16), (0, 0, 0, 0))
    px = die.load()
    for y in range(3, 14):
        for x in range(2, 14):
            px[x, y] = _blend(TITANIUM, max(0.0, min(1.0, 0.5 + 0.35 * (7.5 - x - (y - 8)) / 14)))
    for y in range(6, 11):  # the eroded cavity: a stepped pocket with a bright rim
        for x in range(5, 11):
            px[x, y] = (12, 14, 20, 255) if 6 < y < 10 and 5 < x < 10 else _blend(TITANIUM, 1.0)
    for x, y in ((3, 4), (12, 12), (12, 4), (3, 12)):  # the spark pits on the corners
        px[x, y] = (120, 255, 240, 255)
    save_texture("item/forging_die_insert", die)

    nozzle = Image.new("RGBA", (16, 16), (0, 0, 0, 0))
    px = nozzle.load()
    carbide = ramp((16, 18, 24), (70, 78, 96), (170, 184, 204))
    for y in range(2, 15):  # a cone narrowing to the throat at the bottom
        half = 6 - (y - 2) * 4 // 13
        for x in range(8 - half, 8 + half):
            px[x, y] = _blend(carbide, max(0.0, min(1.0, 0.55 + 0.4 * (7.5 - x) / 7)))
    for y in range(2, 15):  # the bore
        px[7, y] = px[8, y] = (6, 8, 12, 255)
    for x, y in ((4, 4), (11, 6), (5, 9)):  # a few spark-erosion pits
        px[x, y] = (120, 255, 240, 255)
    save_texture("item/spark_cut_nozzle", nozzle)

    glow = ramp((72, 22, 10), (214, 84, 32), (255, 226, 150))  # a billet soaked through: the whole bar glows orange
    save_texture("item/soaked_steel_billet", recolour(src("steel_ingot"), glow))
    save_texture("item/soaked_carbon_steel_billet", recolour(src("carbon_steel_ingot"), ramp((60, 14, 14), (190, 60, 40), (255, 190, 130))))
    for i, name in HEAVY_PARTS.items():
        write_json(ASSETS / "models" / "item" / f"{i}.json", {"parent": "minecraft:item/generated", "textures": {"layer0": f"{MOD}:item/{i}"}})
        LANG[f"item.{MOD}.{i}"] = name


def forge_parts():
    """Chat 6 parts: drop-forged and nitrided blanks, the heavy casting and the armor plate."""
    from PIL import Image

    def blank(ramp_, nitrided):
        img = Image.new("RGBA", (16, 16), (0, 0, 0, 0))
        px = img.load()
        for y in range(5, 12):  # a squat block, struck dense: flat top, a little flash on the sides
            for x in range(3, 13):
                px[x, y] = _blend(ramp_, max(0.0, min(1.0, 0.5 + 0.4 * (7.5 - x - (y - 8)) / 12)))
        for x in range(3, 13):
            px[x, 5] = _blend(ramp_, 0.95)
            px[x, 11] = _blend(ramp_, 0.2)
        for x, y in ((2, 8), (13, 7), (2, 9), (13, 8)):  # forging flash
            px[x, y] = _blend(ramp_, 0.45)
        for x, y in ((5, 7), (6, 7), (9, 9), (10, 9)):  # hammer dents
            px[x, y] = _blend(ramp_, 0.1)
        if nitrided:  # the glass-hard violet-blue skin along every edge
            skin = [(24, 18, 64, 255), (110, 90, 214, 255), (170, 210, 255, 255)]
            for x in range(3, 13):
                px[x, 5], px[x, 6], px[x, 11] = skin[2], skin[1], skin[0]
            for y in range(5, 12):
                px[3, y] = skin[1]
                px[12, y] = skin[1]
        return img

    save_texture("item/drop_forged_steel_blank", blank(STEEL, False))
    save_texture("item/drop_forged_carbon_steel_blank", blank(CARBON, False))
    save_texture("item/nitrided_steel_blank", blank(STEEL, True))
    save_texture("item/nitrided_carbon_steel_blank", blank(CARBON, True))

    cast = Image.new("RGBA", (16, 16), (0, 0, 0, 0))  # a big rough casting with two risers on top and a runner on the side
    px = cast.load()
    for y in range(4, 14):
        for x in range(2, 14):
            light = 0.5 + 0.35 * (7.5 - x - (y - 8)) / 14
            if (x * 7 + y * 11) % 6 == 0:
                light -= 0.16  # the rough sand-cast skin
            px[x, y] = _blend(CARBON, max(0.0, min(1.0, light)))
    for x in (5, 6, 10, 11):
        for y in (2, 3):
            px[x, y] = _blend(CARBON, 0.4)
    for x in (14, 15):
        px[x, 8] = px[x, 9] = _blend(CARBON, 0.3)
    for y in range(4, 14):
        px[2, y] = _blend(CARBON, 0.9)
    save_texture("item/heavy_carbon_steel_casting", cast)

    plate = Image.new("RGBA", (16, 16), (0, 0, 0, 0))  # a layered plate seen edge-on: Blazesteel face, brazed seam, nitrided core
    px = plate.load()
    for x in range(1, 15):
        for y in range(4, 8):
            px[x, y] = _blend(BLAZE, max(0.0, min(1.0, 0.45 + 0.35 * (7.5 - x) / 14 + (7 - y) * 0.06)))
        px[x, 8] = (214, 168, 70, 255) if (x + 8) % 3 else (250, 220, 130, 255)
        for y in range(9, 12):
            px[x, y] = _blend(CARBON, max(0.0, min(1.0, 0.45 + 0.35 * (7.5 - x) / 14)))
        px[x, 12] = (110, 90, 214, 255)
        px[x, 13] = (170, 210, 255, 255) if x % 2 else (24, 18, 64, 255)
    for x, y in ((3, 6), (8, 5), (12, 7), (6, 10), (10, 10)):  # the impact ripples
        px[x, y] = (255, 226, 150, 255)
    save_texture("item/impact_bonded_armor_plate", plate)
    for i, name in FORGE_PARTS.items():
        write_json(ASSETS / "models" / "item" / f"{i}.json", {"parent": "minecraft:item/generated", "textures": {"layer0": f"{MOD}:item/{i}"}})
        LANG[f"item.{MOD}.{i}"] = name


def cryo_parts():
    """Cryosteel chat 4 parts: the Cryo-Treated parts are the Carbon Steel originals recoloured pale ice-blue with frost
    flecks; the insulation panel and the coil are drawn."""
    from PIL import Image

    def frost(img, spots):
        px = img.load()
        for x, y in spots:
            if px[x, y][3]:
                px[x, y] = (236, 248, 255, 255)
        return img

    for src, dst, spots in (("case_hardened_gear", "cryo_treated_gear", ((4, 5), (9, 4), (11, 9), (6, 11), (3, 8))),
                            ("case_hardened_bearing_race", "cryo_treated_bearing_race", ((3, 6), (8, 3), (12, 8), (7, 12))),
                            ("carbon_steel_saw_blade", "cryo_treated_saw_blade", ((5, 5), (8, 8), (10, 4), (6, 10), (11, 11))),
                            ("heavy_coil_spring", "cryo_treated_spring", ((5, 4), (9, 7), (6, 11), (10, 12), (7, 8)))):
        img = recolour(Image.open(TEXTURES / f"item/{src}.png").convert("RGBA"), ICE)
        save_texture(f"item/{dst}", frost(img, spots))

    panel = Image.new("RGBA", (16, 16), (0, 0, 0, 0))  # a light, porous slab with a frosted rim
    px = panel.load()
    for y in range(4, 13):
        for x in range(2, 14):
            light = 0.62 + 0.3 * (7.5 - x - (y - 8)) / 14
            if (x * 5 + y * 9) % 7 == 0:
                light -= 0.22  # the pores
            px[x, y] = _blend(ICE, max(0.0, min(1.0, light)))
    for x in range(2, 14):
        px[x, 4] = (236, 248, 255, 255)
        px[x, 12] = _blend(ICE, 0.25)
    save_texture("item/cryo_insulation_panel", panel)

    coil = Image.new("RGBA", (16, 16), (0, 0, 0, 0))  # a wound ring seen at an angle, a cyan glow along the windings
    px = coil.load()
    import math
    for y in range(16):
        for x in range(16):
            dx, dy = (x - 7.5) / 6.5, (y - 7.5) / 5.0
            d = math.hypot(dx, dy)
            if 0.45 <= d <= 1.0:
                wind = (x + y) % 3
                px[x, y] = (120, 232, 255, 255) if wind == 0 else _blend(ICE, 0.35 + 0.4 * (1.0 - d) + 0.12 * wind)
    for x, y in ((7, 1), (8, 1), (7, 14), (8, 14)):
        px[x, y] = (236, 248, 255, 255)
    save_texture("item/superconducting_coil", coil)
    for i, name in CRYO_PARTS.items():
        write_json(ASSETS / "models" / "item" / f"{i}.json", {"parent": "minecraft:item/generated", "textures": {"layer0": f"{MOD}:item/{i}"}})
        LANG[f"item.{MOD}.{i}"] = name


# ---------------------------------------------------------------- recipes

def proc(rtype, ingredients, results, time=None, heat=None):
    d = {"type": rtype}
    if heat:
        d["heat_requirement"] = heat
    if time:
        d["processing_time"] = time
    d["ingredients"] = ingredients
    d["results"] = results
    return d


def out(i, n=1):
    return {"id": i} if n == 1 else {"id": i, "count": n}


#: recipe dir -> {file name: (ingredients, results, time, heat)}
def machine_recipes():
    steel, billet, bar = f"{MOD}:gated/ingots/steel", m("degassed_steel_billet"), m("blister_steel_bar")
    return {**bronze_recipes(), **{
        "vacuum_arc_remelting": {
            "degassed_steel_billet": (tag(steel) + fluid(m("argon"), 25), [out(billet)], 100, None),
            "titanium_ingot": (item(m("titanium_sponge")) + fluid(m("argon"), 100), [out(m("titanium_ingot"))], 100, None),
        },
        "cementation": {
            "blister_steel_bar_coke": (item(billet) + tag(f"{MOD}:coke"), [out(bar)], 400, "superheated"),
            "blister_steel_bar_charcoal": (item(billet) + item("minecraft:charcoal", 2), [out(bar)], 600, "superheated"),
            "blister_steel_bar_carbon_black": (item(billet) + item(m("carbon_black")), [out(bar)], 300, "superheated"),
            "blister_steel_bar_petroleum_coke": (item(billet) + item(m("petroleum_coke")), [out(bar)], 400, "superheated"),
        },
        "quench_tempering": {
            "carbon_steel_ingot_water": (item(bar) + fluid("minecraft:water", 100), [out(m("carbon_steel_ingot"))], 200, "heated"),
            "carbon_steel_ingot_brine": (item(bar) + fluid(m("brine"), 100), [out(m("carbon_steel_ingot"))], 100, "heated"),
            "carbon_steel_ingot_base_oil": (item(bar) + fluid(m("base_oil"), 50), [out(m("carbon_steel_ingot"))], 120, "heated"),
            "carbon_steel_ingot_coolant": (item(bar) + fluid(m("coolant"), 50), [out(m("carbon_steel_ingot"))], 80, "heated"),
        },
        "rail_rolling": {
            # every rail rate stays under the Salvager's return (rail 1 iron nugget, the others 4 nuggets): 9 nuggets in
            "rail": (tag("c:ingots/iron") + item("minecraft:stick"), [out("minecraft:rail", 5)], 60, None),
            "powered_rail": (tag("c:ingots/gold") + item("minecraft:redstone") + item("minecraft:stick"),
                             [out("minecraft:powered_rail", 2)], 80, None),
            "detector_rail": (tag("c:ingots/iron") + item("minecraft:redstone") + item("minecraft:stone_pressure_plate"),
                              [out("minecraft:detector_rail", 2)], 80, None),
            "activator_rail": (tag("c:ingots/iron") + item("minecraft:redstone_torch") + item("minecraft:stick"),
                               [out("minecraft:activator_rail", 2)], 80, None),
            "create_track": (tag("c:nuggets/iron") + tag("create:sleepers"), [out("create:track")], 40, None),
            "create_track_carbon_steel": (tag(f"{MOD}:gated/nuggets/carbon_steel") + tag("create:sleepers", 2),
                                          [out("create:track", 4)], 60, None),
            "metal_girder": (tag("c:plates/iron") + item("create:andesite_alloy"), [out("create:metal_girder", 4)], 60, None),
            "steel_girder": (tag(f"{MOD}:gated/plates/steel", 2) + tag(steel, 2), [out(m("steel_girder"))], 100, None),
        },
    } | chat2_recipes() | chat3_recipes() | chat4_recipes() | chat5_recipes() | chat6_recipes() | chat8_recipes() | chat9_recipes()}


def cooled(entries, name, ings, res, time, fluids, heat=None):
    """One recipe per (fluid, amount, time factor)."""
    for f, amount, factor in fluids:
        entries[f"{name}_{f.split(':')[1]}"] = (ings + fluid(f, amount), res, int(time * factor), heat)


def g(form, metal, n=1):
    return tag(f"{MOD}:gated/{form}/{metal}", n)


def chat2_recipes():
    """Carbon Steel II. Yields stay at or under 1.5x the Trip Hammer's (rod 2, spring 2, wire 4 per ingot), the way
    Hardware's alternatives do; steel/iron/titanium rods, chains and iron bars are left to their Fabrication machines.
    Nothing here turns a part back into metal."""
    cs = "carbon_steel"
    rebar = {"rebar": (g("ingots", "steel"), [out(m("rebar"), 4)], 60, None),
             "carbon_steel_wire": (g("rods", cs), [out(m("carbon_steel_wire"), 2)], 40, None)}
    for metal in UTILITY_METALS:
        rebar[f"{metal}_rod"] = (g("ingots", metal), [out(m(f"{metal}_rod"), 3)], 60, None)
    coil = {"heavy_coil_spring": (g("rods", cs, 2) + g("springs", cs), [out(m("heavy_coil_spring"))], 120, None)}
    for metal in UTILITY_METALS:
        coil[f"{metal}_spring"] = (g("rods", metal), [out(m(f"{metal}_spring"))], 40, None)

    grind = {}
    coolants = (("minecraft:water", 50, 1.0), (m("soluble_oil"), 25, 0.5))
    cooled(grind, "carbon_steel_blade", g("plates", cs) + item("minecraft:flint"), [out(m("carbon_steel_blade"), 2)], 160, coolants)
    cooled(grind, "carbon_steel_saw_blade", g("plates", cs, 2) + item("minecraft:flint"), [out(m("carbon_steel_saw_blade"))], 200, coolants)
    rope = {"rope": (item("minecraft:string", 4), [out(m("rope"), 4)], 40, None)}
    cooled(rope, "wire_rope", g("wires", cs, 6), [out(m("wire_rope"), 2)], 160,
           ((m("base_oil"), 25, 1.0), (m("synthetic_lubricant"), 10, 0.625)))
    harden = {}
    baths = ((m("ammonia"), 50, 1.0), (m("carbon_monoxide"), 100, 0.8), (m("molten_salt"), 50, 0.5))
    cooled(harden, "case_hardened_gear", g("gears", cs), [out(m("case_hardened_gear"))], 200, baths, "heated")
    cooled(harden, "case_hardened_bearing_race", g("bushings", cs), [out(m("case_hardened_bearing_race"))], 200, baths, "heated")
    drill = {}
    oils = ((m("soluble_oil"), 50, 1.0), (m("sulfurized_cutting_oil"), 50, 0.5))
    cooled(drill, "smoothbore_barrel", g("rods", cs), [out(m("smoothbore_barrel"))], 100, oils)
    cooled(drill, "short_rifled_barrel", g("rods", cs) + g("bolts", cs), [out(m("short_rifled_barrel"))], 120, oils)
    cooled(drill, "long_rifled_barrel", g("rods", cs, 2) + g("bushings", cs), [out(m("long_rifled_barrel"))], 200, oils)
    cooled(drill, "heavy_fluted_barrel", g("rods", cs, 2) + g("bushings", "titanium_carbide"),
           [out(m("heavy_fluted_barrel"))], 260, oils)
    cooled(drill, "gas_tube", g("rods", cs), [out(m("gas_tube"), 2)], 60, oils)
    return {"rebar_rolling": rebar, "spring_coiling": coil, "edge_grinding": grind, "rope_laying": rope,
            "case_hardening": harden, "barrel_drilling": drill}


def chat3_recipes():
    """Cast Iron foundry line. The only metal here is the Casting Conveyor's molten Cast Iron (90 mB an ingot, the Blast
    Furnace's own rate, 1:1); every other product is a new part, so nothing prices into the Salvager or a Fabrication ratio."""
    sand, core, spent, pattern = m("casting_sand"), m("sand_core"), m("spent_foundry_sand"), m("housing_pattern")
    housing, ground, machined = m("cast_iron_housing"), m("ground_cast_iron_housing"), m("machined_cast_iron_housing")
    molten = m("molten_cast_iron")
    bake = {}
    cooled(bake, "sand_core", item(sand, 2), [out(core, 2)], 200,
           ((m("base_oil"), 50, 1.0), (m("molasses"), 50, 0.8), (m("starch_slurry"), 50, 0.6)), "heated")
    reclaim = {}
    cooled(reclaim, "casting_sand", item(spent, 3), [out(sand, 2)], 100, (("minecraft:water", 50, 1.0), (m("brine"), 50, 0.6)))
    bench = {"housing_pattern_planks": (tag("minecraft:planks", 2) + item("create:andesite_alloy"), [out(pattern, 2)], 80, None),
             "housing_pattern_log": (tag("minecraft:logs") + item("create:andesite_alloy"), [out(pattern, 3)], 120, None)}
    conveyor = {
        "cast_iron_ingot": (item(m("ingot_mold")) + fluid(molten, 90), [out(m("cast_iron_ingot")), out(m("ingot_mold"))], 40, None),
        "cast_iron_nugget": (item(m("nugget_mold")) + fluid(molten, 10), [out(m("cast_iron_nugget")), out(m("nugget_mold"))], 20, None),
        "cast_iron_sheet": (item(m("sheet_mold")) + fluid(molten, 90), [out(m("cast_iron_sheet")), out(m("sheet_mold"))], 40, None),
        "cast_iron_housing": (item(pattern) + item(core) + fluid(molten, 270), [out(housing), out(spent)], 120, None)}
    belt = {"ground_cast_iron_housing": (item(housing), [out(ground)], 100, None),
            "polished_rose_quartz": (item("create:rose_quartz"), [out("create:polished_rose_quartz")], 60, None)}
    press = {}
    cooled(press, "machined_cast_iron_housing", item(ground), [out(machined)], 160,
           ((m("soluble_oil"), 25, 1.0), (m("sulfurized_cutting_oil"), 25, 0.5)))
    return {"core_baking": bake, "sand_reclaiming": reclaim, "pattern_making": bench, "conveyor_casting": conveyor,
            "belt_grinding": belt, "press_drilling": press}


def chat4_recipes():
    """The Steel line (Steel Wire, Gear, Spring, Sheet, Ingot) and the Isothermal Forge. Every product is a new part that no
    Salvager price or Fabrication ratio knows (the Extruder keeps Steel Wire, the Trip Hammer the rods); nothing gives metal back."""
    fine, tube, ti_tube, forging = m("fine_steel_wire"), m("steel_tube"), m("titanium_tube"), m("titanium_forging")
    cert_tube, cert_housing, cert_forging = m("certified_steel_tube"), m("certified_cast_iron_housing"), m("certified_titanium_forging")
    draw = {}
    cooled(draw, "fine_steel_wire", g("wires", "steel"), [out(fine, 2)], 80,
           ((m("soluble_oil"), 25, 1.0), (m("synthetic_lubricant"), 10, 0.625)))
    peen = {}
    for part, res in (("gears", "peened_steel_gear"), ("springs", "peened_steel_spring")):
        peen[f"{res}_iron_shot"] = (g(part, "steel") + tag("c:nuggets/iron"), [out(m(res))], 80, None)
        peen[f"{res}_grit"] = (g(part, "steel") + item(m("casting_sand")), [out(m(res))], 120, None)
    tubes = {"steel_tube": (g("plates", "steel"), [out(tube)], 60, None),
             "titanium_tube": (g("plates", "titanium"), [out(ti_tube)], 120, None)}
    cooled(tubes, "steel_tube_seamless", g("ingots", "steel"), [out(tube, 2)], 100,
           ((m("soluble_oil"), 25, 1.0), (m("sulfurized_cutting_oil"), 25, 0.5)))
    scan = {}
    couplants = (("minecraft:water", 10, 1.0), (m("base_oil"), 5, 0.5))
    cooled(scan, "certified_cast_iron_housing", item(m("machined_cast_iron_housing")), [out(cert_housing)], 80, couplants)
    cooled(scan, "certified_steel_tube", item(tube), [out(cert_tube)], 80, couplants)
    cooled(scan, "certified_titanium_forging", item(forging), [out(cert_forging)], 100, couplants)
    forge = {}
    cooled(forge, "titanium_forging", g("ingots", "titanium"), [out(forging)], 200,
           ((m("argon"), 50, 1.0), (m("molten_salt"), 100, 0.8)), "superheated")
    return {"wire_drawing": draw, "shot_peening": peen, "tube_rolling": tubes, "flaw_detection": scan,
            "isothermal_forging": forge}


def chat5_recipes():
    """Titanium (Anodizing Bath, Plate Heat Exchanger, EDM) and Blazesteel (Radiant Heat Wall, Soaking Pit). Every product is a
    new part no Salvager price or Fabrication ratio knows, 1:1 or fewer, and nothing gives metal back."""
    sheet, tube = m("anodized_titanium_sheet"), m("anodized_titanium_tube")
    stacked, brazed = m("stacked_plate_pack"), m("brazed_plate_pack")
    anodize = {}
    acids = ((m("sulfuric_acid"), 25, 1.0), (m("phosphoric_acid"), 25, 0.6))
    cooled(anodize, "anodized_titanium_sheet", g("plates", "titanium"), [out(sheet)], 200, acids)
    cooled(anodize, "anodized_titanium_tube", item(m("titanium_tube")), [out(tube)], 240, acids)
    stack = {}
    cooled(stack, "stacked_plate_pack", item(sheet, 4) + item(m("rubber_gasket"), 2) + item(m("titanium_tube")), [out(stacked)], 240,
           (("minecraft:water", 25, 1.0), (m("coolant"), 25, 0.5)))
    spark = {}
    dielectrics = ((m("distilled_water"), 10, 1.0), (m("base_oil"), 5, 0.5))
    cooled(spark, "forging_die_insert", item(m("certified_titanium_forging")), [out(m("forging_die_insert"))], 240, dielectrics)
    cooled(spark, "spark_cut_nozzle", g("bushings", "titanium_carbide"), [out(m("spark_cut_nozzle"))], 200, dielectrics)
    radiant = {"brazed_plate_pack_brazing_alloy": (item(stacked) + g("plates", "brazing_alloy"), [out(brazed)], 300, "superheated"),
               "brazed_plate_pack_silicon_bronze": (item(stacked) + g("plates", "silicon_bronze"), [out(brazed)], 200, "superheated")}
    soak = {"soaked_steel_billet": (g("ingots", "steel"), [out(m("soaked_steel_billet"))], 300, "superheated"),
            "soaked_carbon_steel_billet": (g("ingots", "carbon_steel"), [out(m("soaked_carbon_steel_billet"))], 400, "superheated")}
    return {"anodizing": anodize, "plate_stacking": stack, "spark_erosion": spark, "radiant_heating": radiant, "soaking": soak}


def chat6_recipes():
    """Blazesteel forge machines (Drop Forge, Plasma Arc Furnace, Casting Pit, Mass Driver). Every product is a new part no
    Salvager price or Fabrication ratio knows, 1:1 or fewer in metal, and nothing gives metal back. Nothing consumes a
    Blazesteel Blend or Crystal (only a Blazesteel Sheet in the Mass Driver)."""
    soaked_s, soaked_c, die = m("soaked_steel_billet"), m("soaked_carbon_steel_billet"), m("forging_die_insert")
    blank_s, blank_c = m("drop_forged_steel_blank"), m("drop_forged_carbon_steel_blank")
    nitrided_s, nitrided_c = m("nitrided_steel_blank"), m("nitrided_carbon_steel_blank")
    forge = {"drop_forged_steel_blank": (item(soaked_s, 2) + item(die), [out(blank_s, 2)], 200, None),
             "drop_forged_carbon_steel_blank": (item(soaked_c, 2) + item(die), [out(blank_c, 2)], 280, None)}
    plasma = {}
    gases = ((m("nitrogen"), 50, 1.0), (m("ammonia"), 25, 0.6))
    cooled(plasma, "nitrided_steel_blank", item(blank_s), [out(nitrided_s)], 300, gases, "superheated")
    cooled(plasma, "nitrided_carbon_steel_blank", item(blank_c), [out(nitrided_c)], 400, gases, "superheated")
    pit = {"heavy_carbon_steel_casting": (item(m("housing_pattern")) + item(m("sand_core"), 2) + fluid(m("molten_carbon_steel"), 810),
                                          [out(m("heavy_carbon_steel_casting")), out(m("spent_foundry_sand"), 2)], 240, None)}
    driver = {"impact_bonded_armor_plate": (item(nitrided_c) + item(m("brazed_plate_pack")) + g("plates", "blazesteel"),
                                            [out(m("impact_bonded_armor_plate"))], 400, None)}
    return {"drop_forging": forge, "plasma_nitriding": plasma, "pit_casting": pit, "mass_driving": driver}


def chat8_recipes():
    """The Cryo Works (Cryosteel chat 4). Every product is a NEW part no Salvager price or Fabrication ratio knows (nothing is
    in part_costs.ROUTE_DIRS), metal 1:1 or fewer, and nothing gives metal back. Nothing here consumes a Cryosteel Blend; the
    Shatter Mill and the Freeze Dryer take non-metal items only."""
    temper = {}
    coolants = ((m("liquid_nitrogen"), 50, 1.0), (m("liquid_helium"), 25, 0.5))
    cooled(temper, "cryo_treated_gear", item(m("case_hardened_gear")), [out(m("cryo_treated_gear"))], 300, coolants)
    cooled(temper, "cryo_treated_bearing_race", item(m("case_hardened_bearing_race")), [out(m("cryo_treated_bearing_race"))], 300, coolants)
    cooled(temper, "cryo_treated_saw_blade", item(m("carbon_steel_saw_blade")), [out(m("cryo_treated_saw_blade"))], 360, coolants)
    cooled(temper, "cryo_treated_spring", item(m("heavy_coil_spring")), [out(m("cryo_treated_spring"))], 360, coolants)
    # Deep Freeze chat 4: Armory tools (8192 runs, `Armory.CRYO_TREATED_*`), from a Carbide tool
    cooled(temper, "cryo_treated_rifling_die", item(m("carbide_rifling_die")), [out(m("cryo_treated_rifling_die"))], 400, coolants)
    cooled(temper, "cryo_treated_end_mill", item(m("carbide_end_mill")), [out(m("cryo_treated_end_mill"))], 400, coolants)
    winder = {"superconducting_coil": (tag(f"{MOD}:gated/wires/cryosteel", 4) + item(m("cryo_treated_bearing_race"))
                                       + item(m("cryo_insulation_panel")) + fluid(m("liquid_helium"), 100),
                                       [out(m("superconducting_coil"))], 400, None)}
    dryer = {"sponge": (item("minecraft:wet_sponge"), [out("minecraft:sponge")], 200, None),
             "dried_kelp": (item("minecraft:kelp", 4), [out("minecraft:dried_kelp", 4)], 160, None),
             "cryo_insulation_panel": (item("minecraft:slime_ball", 2), [out(m("cryo_insulation_panel"))], 300, None)}
    shatter = {"rime_dust_blue_ice": (item("minecraft:blue_ice"), [out(m("rime_dust"), 3)], 200, None),
               "rime_dust_packed_ice": (item("minecraft:packed_ice"), [out(m("rime_dust"), 2)], 160, None),
               "bone_meal": (item("minecraft:bone"), [out("minecraft:bone_meal", 4)], 120, None)}
    return {"cryo_treating": temper, "superconductor_winding": winder, "freeze_drying": dryer, "cryo_shattering": shatter}


def chat9_recipes():
    """Cryo Works II (Deep Freeze chat 3). Non-metal in, non-metal out: the Flash Freezer chills food 1:1, the Crystallizer grows
    a Rime Crystal from 2 Rime Dust, the Deposition Chamber turns glass into 1:1 Mirror / Insulated Glass (one iron nugget
    or one crystal for two panes, a sink: nothing here gives metal back)."""
    freezer = {}
    for name, ing, res, ticks in (
            ("frozen_berries_sweet_berries", "minecraft:sweet_berries", "frozen_berries", 80),
            ("frozen_berries_glow_berries", "minecraft:glow_berries", "frozen_berries", 80),
            ("frozen_fish_fillet_cod", "minecraft:cod", "frozen_fish_fillet", 100),
            ("frozen_fish_fillet_salmon", "minecraft:salmon", "frozen_fish_fillet", 100),
            ("frozen_meat_cut_beef", "minecraft:beef", "frozen_meat_cut", 120),
            ("frozen_meat_cut_porkchop", "minecraft:porkchop", "frozen_meat_cut", 120),
            ("frozen_meat_cut_mutton", "minecraft:mutton", "frozen_meat_cut", 120),
            ("frozen_meat_cut_chicken", "minecraft:chicken", "frozen_meat_cut", 100),
            ("frozen_vegetables_carrot", "minecraft:carrot", "frozen_vegetables", 100),
            ("frozen_vegetables_potato", "minecraft:potato", "frozen_vegetables", 100),
            ("frozen_vegetables_beetroot", "minecraft:beetroot", "frozen_vegetables", 100),
            ("frozen_dough", "create:dough", "frozen_dough", 80)):
        freezer[name] = (item(ing), [out(m(res))], ticks, None)
    freezer["frozen_treat_snowball"] = (item("minecraft:snowball") + item("minecraft:sugar"), [out(m("frozen_treat"))], 100, None)
    freezer["frozen_treat_honey"] = (item("minecraft:honey_bottle"), [out(m("frozen_treat")), out("minecraft:glass_bottle")], 100, None)
    crystal = {}
    cooled(crystal, "rime_crystal", item(m("rime_dust"), 2), [out(m("rime_crystal"))], 400,
           ((m("chilled_brine"), 100, 1.0), (m("liquid_nitrogen"), 50, 0.6)))
    deposition = {"mirror_glass": (item("minecraft:glass", 2) + tag("c:nuggets/iron"), [out(m("mirror_glass"), 2)], 300, None),
                  "insulated_glass": (item("minecraft:glass", 2) + item(m("rime_crystal")), [out(m("insulated_glass"), 2)], 400, None)}
    return {"flash_freezing": freezer, "crystallizing": crystal, "vacuum_deposition": deposition}


def check_inputs():
    """Every tag and item a recipe here names exists (a typo would only show as an empty JEI slot)."""
    missing = []
    for entries in machine_recipes().values():
        for ings, res, _t, _h in entries.values():
            for ing in ings:
                if "tag" in ing:
                    ns, path = ing["tag"].split(":")
                    if ns == MOD and not (RES / "data" / ns / "tags" / "item" / f"{path}.json").exists():
                        missing.append(ing["tag"])
            for r in res:
                ns, path = r["id"].split(":")
                if ns == MOD and path not in PARTS and path not in CAST_PARTS and path not in STEEL_PARTS and path not in HEAVY_PARTS and path not in FORGE_PARTS and path not in CRYO_PARTS and path not in DEEP_ITEMS and path not in BRONZE_PARTS and not (ASSETS / "models" / "item" / f"{path}.json").exists():
                    missing.append(r["id"])
    if missing:
        sys.exit("gen_industry4: missing tags/items: " + ", ".join(sorted(set(missing))))


def recipes():
    for rdir, entries in machine_recipes().items():
        base = REC / rdir
        kind_rtype = f"{MOD}:{rdir}"
        keep = set()
        for fname, (ings, res, time, heat) in entries.items():
            path = base / f"{fname}.json"
            keep.add(path)
            write_json(path, proc(kind_rtype, ings, res, time, heat))
        for stale in base.glob("*.json"):
            if stale not in keep:
                stale.unlink()
    # Molten Carbon Steel: remelt (superheated, like Molten Titanium) and the four Slag Mold casts.
    molten = m("molten_carbon_steel")
    write_json(REC / "mixing/industry4/carbon_steel_remelt.json",
               proc("create:mixing", tag(f"{MOD}:gated/ingots/carbon_steel"), [{"id": molten, "amount": 90}], heat="superheated"))
    for shape, mold, amt, res in (("ingot", "ingot_mold", 90, "carbon_steel_ingot"), ("nugget", "nugget_mold", 10, "carbon_steel_nugget"),
                                  ("sheet", "sheet_mold", 90, "carbon_steel_sheet"), ("block", "block_mold", 810, "carbon_steel_sheet_block")):
        write_json(REC / f"compacting/industry4/carbon_steel_cast_{shape}.json",
                   proc("create:compacting", item(m(mold)) + fluid(molten, amt), [out(m(res)), out(m(mold))]))


# ---------------------------------------------------------------- advancements

def advancements():
    def adv(name, icon, title, desc, items_, parent="root", frame="task", background=None):
        display = {"icon": {"id": m(icon)},
                   "title": {"translate": f"advancements.{MOD}.industry4.{name}.title"},
                   "description": {"translate": f"advancements.{MOD}.industry4.{name}.description"},
                   "frame": frame, "show_toast": True, "announce_to_chat": name != "root", "hidden": False}
        if background:
            display["background"] = background
        d = {"display": display,
             "criteria": {"has_item": {"trigger": "minecraft:inventory_changed",
                                       "conditions": {"items": [{"items": [m(i) for i in items_]}]}}}}
        if parent:
            d["parent"] = f"{MOD}:industry4/{parent}"
        write_json(DATA / "advancement" / "industry4" / f"{name}.json", d)
        LANG[f"advancements.{MOD}.industry4.{name}.title"] = title
        LANG[f"advancements.{MOD}.industry4.{name}.description"] = desc

    adv("root", "vacuum_arc_remelter", "Industry IV", "Build a Vacuum Arc Remelter: the Titanium gate to Carbon Steel.",
        ["vacuum_arc_remelter", "compressed_vacuum_arc_remelter"], parent=None, background="minecraft:textures/block/blue_terracotta.png")
    adv("degassed", "degassed_steel_billet", "Out Gassed", "Remelt a Steel Ingot under vacuum into a Degassed Steel Billet.",
        ["degassed_steel_billet"])
    adv("blister", "blister_steel_bar", "Blistering", "Bake a billet in carbon in the Cementation Furnace.",
        ["blister_steel_bar"], parent="degassed")
    adv("carbon_steel", "carbon_steel_ingot", "Carbon Copy", "Quench and temper a Blister Steel Bar into Carbon Steel.",
        ["carbon_steel_ingot"], parent="blister", frame="goal")
    adv("rail_mill", "rail_mill", "Rolling Stock", "Build a Rail Mill to roll rails, track and girders in bulk.",
        ["rail_mill", "compressed_rail_mill"], parent="carbon_steel")
    adv("compressed", "compressed_cementation_furnace", "Pressure Treated", "Build any Compressed Industry IV machine.",
        [f"compressed_{k}" for k in KINDS], parent="carbon_steel", frame="goal")
    # chat 2
    adv("rebar", "rebar", "Reinforcements", "Roll Steel into Rebar in a Rebar Mill.", ["rebar"], parent="rail_mill")
    adv("heavy_coil_spring", "heavy_coil_spring", "Wound Tight", "Wind a Heavy Coil Spring in a Spring Coiler.",
        ["heavy_coil_spring"], parent="carbon_steel")
    adv("blade", "carbon_steel_blade", "Cutting Edge", "Grind a Carbon Steel Blade or Saw Blade in an Edge Grinder.",
        ["carbon_steel_blade", "carbon_steel_saw_blade"], parent="carbon_steel")
    adv("wire_rope", "wire_rope", "Learning the Ropes", "Lay Carbon Steel Wire into Wire Rope.", ["wire_rope"], parent="carbon_steel")
    adv("case_hardened", "case_hardened_gear", "Hard Case", "Case-harden a Carbon Steel Gear or Bushing.",
        ["case_hardened_gear", "case_hardened_bearing_race"], parent="carbon_steel")
    adv("gun_barrel_drill", "gun_barrel_drill", "Bore Hole", "Build a Gun Barrel Drill: barrels without a die.",
        ["gun_barrel_drill", "compressed_gun_barrel_drill"], parent="blade")
    # chat 3: the Cast Iron foundry line
    adv("sand_core", "sand_core", "Core Values", "Bake a Sand Core in a Core Oven.", ["sand_core"], parent="root")
    adv("housing", "cast_iron_housing", "Hollow Victory", "Cast a hollow Cast Iron Housing with a pattern and a core.",
        ["cast_iron_housing"], parent="sand_core")
    adv("machined_housing", "machined_cast_iron_housing", "Tight Tolerances",
        "Grind and bore a housing into a Machined Cast Iron Housing.", ["machined_cast_iron_housing"], parent="housing", frame="goal")
    # chat 4: the Steel line and the Isothermal Forge
    adv("fine_wire", "fine_steel_wire", "Hair Thin", "Draw Steel Wire into Fine Steel Wire.", ["fine_steel_wire"], parent="root")
    adv("peened", "peened_steel_gear", "Shot Through", "Peen a Steel Gear or Spring in a Shot Peening Cabinet.",
        ["peened_steel_gear", "peened_steel_spring"], parent="root")
    adv("steel_tube", "steel_tube", "Hollow Promise", "Roll a Steel Tube in a Tube Mill.", ["steel_tube", "titanium_tube"], parent="root")
    adv("titanium_forging", "titanium_forging", "Hot Die", "Forge a Titanium Ingot in an Isothermal Forge.", ["titanium_forging"], parent="root")
    adv("certified", "certified_steel_tube", "Passed Inspection",
        "Scan a part in an Ultrasonic Flaw Detector into a Certified part.",
        ["certified_steel_tube", "certified_cast_iron_housing", "certified_titanium_forging"], parent="steel_tube", frame="goal")

    # chat 5: Titanium and Blazesteel machines
    adv("anodized", "anodized_titanium_sheet", "Colour Theory", "Anodize a Titanium Sheet or Tube in an Anodizing Bath.",
        ["anodized_titanium_sheet", "anodized_titanium_tube"], parent="titanium_forging")
    adv("stacked_pack", "stacked_plate_pack", "Stack Overflow", "Stack a Plate Pack in a Plate Heat Exchanger.",
        ["stacked_plate_pack"], parent="anodized")
    adv("brazed_pack", "brazed_plate_pack", "Fully Brazed", "Braze a Stacked Plate Pack solid in a Radiant Heat Wall.",
        ["brazed_plate_pack"], parent="stacked_pack", frame="goal")
    adv("die_insert", "forging_die_insert", "Spark of Genius", "Erode a Forging Die Insert or Spark-Cut Nozzle in an Electrical Discharge Machine.",
        ["forging_die_insert", "spark_cut_nozzle"], parent="certified")
    adv("soaked", "soaked_carbon_steel_billet", "Heat Soaked", "Soak a Steel or Carbon Steel Ingot through in a Soaking Pit.",
        ["soaked_steel_billet", "soaked_carbon_steel_billet"], parent="carbon_steel")

    # chat 6: Blazesteel forge machines
    adv("drop_forged", "drop_forged_carbon_steel_blank", "Heavy Metal", "Strike a Soaked Billet into a blank in a Drop Forge.",
        ["drop_forged_steel_blank", "drop_forged_carbon_steel_blank"], parent="soaked")
    adv("nitrided", "nitrided_carbon_steel_blank", "Case Closed", "Nitride a Drop-Forged Blank in a Plasma Arc Furnace.",
        ["nitrided_steel_blank", "nitrided_carbon_steel_blank"], parent="drop_forged")
    adv("heavy_casting", "heavy_carbon_steel_casting", "Pour One Out", "Cast a Heavy Carbon Steel Casting in a Casting Pit.",
        ["heavy_carbon_steel_casting"], parent="carbon_steel")
    adv("armor_plate", "impact_bonded_armor_plate", "Hypervelocity", "Impact-bond an Armor Plate in a Mass Driver.",
        ["impact_bonded_armor_plate"], parent="nitrided", frame="goal")

    # chat 7: decor, upgrades (their blocks and recipes: gen_carbon_steel_decor.py) and the frame tiers (gen_industry3_assets.py)
    adv("carbon_decor", "carbon_steel_casing", "Blued Finish", "Craft Carbon Steel Casing or industrial decor (plating, grating, catwalk, bars, door, lamp).",
        ["carbon_steel_casing", "carbon_steel_plating", "carbon_steel_grating", "carbon_steel_catwalk", "carbon_steel_bars",
         "carbon_steel_door", "carbon_steel_lamp"], parent="carbon_steel")
    adv("carbon_upgrade", "carbon_steel_gearset", "Case Hardened Drive", "Craft a Carbon Steel Bearing Kit or Gearset for your Workshop machines.",
        ["carbon_steel_bearing_kit", "carbon_steel_gearset"], parent="case_hardened", frame="goal")

    # Cryosteel chat 4: the Cryo Works (parents are the cryosteel advancements of gen_cryosteel.py)
    def cadv(name, icon, title, desc, items_, parent, frame="task"):
        display = {"icon": {"id": m(icon)},
                   "title": {"translate": f"advancements.{MOD}.cryosteel.{name}.title"},
                   "description": {"translate": f"advancements.{MOD}.cryosteel.{name}.description"},
                   "frame": frame, "show_toast": True, "announce_to_chat": True, "hidden": False}
        write_json(DATA / "advancement" / "cryosteel" / f"{name}.json", {
            "display": display, "parent": f"{MOD}:cryosteel/{parent}",
            "criteria": {"has_item": {"trigger": "minecraft:inventory_changed", "conditions": {"items": [{"items": [m(i) for i in items_]}]}}}})
        LANG[f"advancements.{MOD}.cryosteel.{name}.title"] = title
        LANG[f"advancements.{MOD}.cryosteel.{name}.description"] = desc

    cadv("cryo_treated", "cryo_treated_gear", "Cold Stabilised", "Soak a case-hardened part in a Cryogenic Treater into a Cryo-Treated part.",
         ["cryogenic_treater", "compressed_cryogenic_treater", "cryo_treated_gear", "cryo_treated_bearing_race", "cryo_treated_saw_blade",
          "cryo_treated_spring"], "cryo_mechanism")
    cadv("superconducting", "superconducting_coil", "Zero Resistance", "Wind a Superconducting Coil in a Superconductor Winder.",
         ["superconductor_winder", "compressed_superconductor_winder", "superconducting_coil"], "cryo_treated", frame="goal")
    cadv("freeze_dried", "freeze_dryer", "Dry as a Bone", "Build a Freeze Dryer and dry something under vacuum.",
         ["freeze_dryer", "compressed_freeze_dryer", "cryo_insulation_panel"], "cryo_mechanism")
    cadv("shattered", "cryo_shatter_mill", "Brittle Fracture", "Build a Cryo Shatter Mill.",
         ["cryo_shatter_mill", "compressed_cryo_shatter_mill"], "cryo_mechanism")

    # Deep Freeze chat 3: Cryo Works II (parents are the deepfreeze advancements of gen_deepfreeze.py)
    def dadv(name, icon, title, desc, items_, parent, frame="task"):
        write_json(DATA / "advancement" / "deepfreeze" / f"{name}.json", {
            "display": {"icon": {"id": m(icon)},
                        "title": {"translate": f"advancements.{MOD}.deepfreeze.{name}.title"},
                        "description": {"translate": f"advancements.{MOD}.deepfreeze.{name}.description"},
                        "frame": frame, "show_toast": True, "announce_to_chat": True, "hidden": False},
            "parent": f"{MOD}:deepfreeze/{parent}",
            "criteria": {"has_item": {"trigger": "minecraft:inventory_changed", "conditions": {"items": [{"items": [m(i) for i in items_]}]}}}})
        LANG[f"advancements.{MOD}.deepfreeze.{name}.title"] = title
        LANG[f"advancements.{MOD}.deepfreeze.{name}.description"] = desc

    dadv("flash_freezer", "flash_freezer", "Flash in the Pan", "Build a Flash Freezer and freeze your first food.",
         ["flash_freezer", "compressed_flash_freezer", "frozen_berries", "frozen_fish_fillet", "frozen_meat_cut", "frozen_vegetables",
          "frozen_dough", "frozen_treat"], "chilled_mechanism")
    dadv("cryo_crystallizer", "rime_crystal", "Crystal Clear", "Grow a Rime Crystal in a Cryo Crystallizer.",
         ["cryo_crystallizer", "compressed_cryo_crystallizer", "rime_crystal"], "frozen_mechanism")
    dadv("vacuum_deposition", "mirror_glass", "Mirror, Mirror", "Coat glass in a Vacuum Deposition Chamber at Absolute cold.",
         ["vacuum_deposition_chamber", "compressed_vacuum_deposition_chamber", "mirror_glass", "insulated_glass"], "cryo_crystallizer",
         frame="goal")


# ---------------------------------------------------------------- JEI info

def info():
    LANG[f"{MOD}.info.industry4.vacuum_arc_remelter"] = (
        "The Vacuum Arc Remelter remelts a Steel Ingot with 25 mB of Argon into a Degassed Steel Billet in 5 seconds at 16 RPM, "
        "and refines a Titanium Sponge with 100 mB of Argon into a Titanium Ingot. It only runs while a Vacuum Pump turning "
        "at 32 RPM or more sits right beside it; without one nothing is used.")
    LANG[f"{MOD}.info.industry4.cementation_furnace"] = (
        "The Cementation Furnace needs Superheated heat below (a Blaze Burner on Blaze Cake, or better). It bakes up to 4 "
        "Degassed Steel Billets per cycle into Blister Steel Bars, each with 1 Coke (20 s), 2 Charcoal (30 s), 1 Carbon Black "
        "(15 s) or 1 Petroleum Coke (20 s), times at 16 RPM.")
    LANG[f"{MOD}.info.industry4.quench_temper_line"] = (
        "The Quench & Temper Line needs Heated heat below. It hardens a Blister Steel Bar into a Carbon Steel Ingot with "
        "100 mB of Water (10 s), 100 mB of Brine (5 s), 50 mB of Base Oil (6 s) or 50 mB of Coolant (4 s), times at 16 RPM.")
    LANG[f"{MOD}.info.industry4.rail_mill"] = (
        "The Rail Mill rolls 1 Iron Ingot and a Stick into 5 Rails, Gold into 2 Powered Rails, Iron into 2 Detector or 2 "
        "Activator Rails, an Iron Nugget and a Sleeper into 1 Train Track, a Carbon Steel Nugget and 2 Sleepers into 4, an "
        "Iron Sheet and Andesite Alloy into 4 Metal Girders, and 2 Steel Sheets and 2 Steel Ingots into a Steel Girder. Set the "
        "filter to pick the product.")
    LANG[f"{MOD}.info.industry4.carbon_steel_chain"] = (
        "Carbon Steel sits between Titanium and Blazesteel; every Blazesteel Blend takes 4 Carbon Steel Ingots. One Steel Ingot "
        "makes one Carbon Steel Ingot: a Vacuum Arc Remelter degasses it into a billet, a Cementation Furnace carburizes the "
        "billet into a Blister Steel Bar, and a Quench & Temper Line hardens the bar into the ingot. Nothing turns it back. "
        "Carbon Steel melts (superheated) into Molten Carbon Steel and casts in the Slag Molds.")
    # chat 2 (times at 16 RPM)
    LANG[f"{MOD}.info.industry4.rebar_mill"] = (
        "The Rebar Mill rolls a Steel Ingot into 4 Rebar (3 s), and an ingot of Carbon Steel or any utility metal into 3 rods "
        "(3 s; the Trip Hammer makes 2). It also draws a Carbon Steel Rod into 2 Carbon Steel Wires (2 s). Up to 2 runs per "
        "cycle. Rebar reinforces a Formwork like a Steel Rod.")
    LANG[f"{MOD}.info.industry4.spring_coiler"] = (
        "The Spring Coiler coils 1 rod of Carbon Steel or any utility metal into 1 spring (2 s), up to 4 per cycle, and winds "
        "2 Carbon Steel Rods around a Carbon Steel Spring into a Heavy Coil Spring (6 s). Set the filter to pick plain or "
        "heavy springs.")
    LANG[f"{MOD}.info.industry4.edge_grinder"] = (
        "The Edge Grinder grinds a Carbon Steel Sheet and a Flint into 2 Carbon Steel Blades (8 s with 50 mB of Water, 4 s with "
        "25 mB of Soluble Oil), and 2 sheets and a Flint into a Carbon Steel Saw Blade (10 s with Water, 5 s with Soluble Oil). "
        "Set the filter to pick the product.")
    LANG[f"{MOD}.info.industry4.wire_rope_walk"] = (
        "The Wire Rope Walk lays 6 Carbon Steel Wires into 2 Wire Rope with 25 mB of Base Oil (8 s) or 10 mB of Synthetic "
        "Lubricant (5 s), and twists 4 String into 4 Rope (2 s; the Loom makes 3).")
    LANG[f"{MOD}.info.industry4.case_hardening_bath"] = (
        "The Case-Hardening Bath needs Heated heat below. It hardens a Carbon Steel Gear into a Case-Hardened Gear and a Carbon "
        "Steel Bushing into a Case-Hardened Bearing Race, up to 4 per cycle, with 50 mB of Ammonia (10 s), 100 mB of Carbon "
        "Monoxide (8 s) or 50 mB of Molten Salt (5 s).")
    LANG[f"{MOD}.info.industry4.gun_barrel_drill"] = (
        "The Gun Barrel Drill needs no die. With 50 mB of Soluble Oil (or Sulfurized Cutting Oil at twice the speed) it drills "
        "1 Carbon Steel Rod into a Smoothbore Barrel (5 s) or 2 Gas Tubes (3 s), a rod and a Carbon Steel Bolt into a Short "
        "Rifled Barrel (6 s), 2 rods and a Carbon Steel Bushing into a Long Rifled Barrel (10 s), and 2 rods and a Titanium "
        "Carbide Bushing into a Heavy Fluted Barrel (13 s). Set the filter to pick the product.")
    LANG[f"{MOD}.info.industry4.carbon_steel_parts"] = (
        "Carbon Steel parts of Industry IV. Rebar (Rebar Mill) reinforces a Formwork. The Heavy Coil Spring (Spring Coiler), "
        "Saw Blade (Edge Grinder), Wire Rope (Wire Rope Walk), Case-Hardened Bearing Race (Case-Hardening Bath) and Carbon "
        "Steel Blade (Edge Grinder) go 2 at a time into the Compressed Spring Coiler, Edge Grinder, Wire Rope Walk, "
        "Case-Hardening Bath and Gun Barrel Drill, and Case-Hardened Gears into the Compressed Rebar Mill. Later Industry IV "
        "machines build on them too.")


def info3():
    LANG[f"{MOD}.info.industry4.core_oven"] = (
        "The Core Oven needs Heated heat below. It bakes 2 Casting Sand with 50 mB of Base Oil (10 s), Molasses (8 s) or Starch "
        "Slurry (6 s) into 2 Sand Cores, up to 4 batches per cycle, times at 16 RPM.")
    LANG[f"{MOD}.info.industry4.sand_reclaimer"] = (
        "The Sand Reclaimer washes 3 Spent Foundry Sand with 50 mB of Water (5 s) or Brine (3 s) back into 2 Casting Sand, up to "
        "4 batches per cycle. The Casting Conveyor leaves the spent sand behind.")
    LANG[f"{MOD}.info.industry4.pattern_shop_bench"] = (
        "The Pattern Shop Bench cuts 2 Housing Patterns from 2 planks and an Andesite Alloy (4 s), or 3 from a log and an "
        "Andesite Alloy (6 s). The Casting Conveyor uses a pattern up with each housing.")
    LANG[f"{MOD}.info.industry4.casting_conveyor"] = (
        "The Casting Conveyor takes Molten Cast Iron from pipes. With a Slag Mold it casts an Ingot (90 mB, 2 s), a Nugget (10 mB, "
        "1 s) or a Sheet (90 mB, 2 s), one for one, and gives the mold back. With a Housing Pattern and a Sand Core it casts a "
        "hollow Cast Iron Housing from 270 mB (6 s) and leaves Spent Foundry Sand. Up to 4 runs per cycle.")
    LANG[f"{MOD}.info.industry4.belt_grinder"] = (
        "The Belt Grinder grinds the fins off a Cast Iron Housing into a Ground Cast Iron Housing (5 s), and polishes Rose "
        "Quartz into Polished Rose Quartz (3 s). Up to 2 per cycle.")
    LANG[f"{MOD}.info.industry4.drill_press"] = (
        "The Drill Press bores a Ground Cast Iron Housing into a Machined Cast Iron Housing with 25 mB of Soluble Oil (8 s), or "
        "25 mB of Sulfurized Cutting Oil at twice the speed (4 s). Up to 2 per cycle.")
    LANG[f"{MOD}.info.industry4.cast_iron_parts"] = (
        "The Cast Iron foundry line of Industry IV. A Core Oven bakes Sand Cores, a Pattern Shop Bench cuts Housing Patterns, and "
        "the Casting Conveyor casts a Cast Iron Housing from them with 270 mB of Molten Cast Iron. A Belt Grinder grinds it, a "
        "Drill Press bores it into a Machined Cast Iron Housing, and the Sand Reclaimer turns the leftover Spent Foundry Sand "
        "back into Casting Sand, 3 into 2. Two Machined Housings go into each Compressed twin of these six machines.")


def info4():
    LANG[f"{MOD}.info.industry4.wire_drawing_bench"] = (
        "The Wire Drawing Bench draws 1 Steel Wire into 2 Fine Steel Wire with 25 mB of Soluble Oil (4 s) or 10 mB of Synthetic "
        "Lubricant (2.5 s), up to 4 per cycle, times at 16 RPM. The Extruder still makes the Steel Wire.")
    LANG[f"{MOD}.info.industry4.shot_peening_cabinet"] = (
        "The Shot Peening Cabinet blasts a Steel Gear or a Steel Spring with an Iron Nugget (4 s) or Casting Sand (6 s) into a "
        "Peened Steel Gear or Spring, up to 4 per cycle. Set the filter to pick gear or spring.")
    LANG[f"{MOD}.info.industry4.tube_mill"] = (
        "The Tube Mill rolls a Steel Sheet into a Steel Tube (3 s) and a Titanium Sheet into a Titanium Tube (6 s). A Steel Ingot "
        "and 25 mB of Soluble Oil (5 s) or Sulfurized Cutting Oil (2.5 s) pierce 2 seamless Steel Tubes. Up to 2 runs per cycle; "
        "set the filter to pick the product.")
    LANG[f"{MOD}.info.industry4.ultrasonic_flaw_detector"] = (
        "The Ultrasonic Flaw Detector scans a Machined Cast Iron Housing or a Steel Tube (4 s with 10 mB of Water, 2 s with 5 mB "
        "of Base Oil) and a Titanium Forging (5 s, 2.5 s) into a Certified part, up to 4 per cycle. Set the filter to pick the part.")
    LANG[f"{MOD}.info.industry4.isothermal_forge"] = (
        "The Isothermal Forge needs Superheated heat below. It forges a Titanium Ingot with 50 mB of Argon (10 s) or 100 mB of "
        "Molten Salt (8 s) into a Titanium Forging, time at 16 RPM.")
    LANG[f"{MOD}.info.industry4.steel_line_parts"] = (
        "Parts of the Steel line and the Isothermal Forge. Fine Steel Wire (Wire Drawing Bench), Peened Steel Gear (Shot Peening "
        "Cabinet), Steel Tube (Tube Mill), Certified Steel Tube (Ultrasonic Flaw Detector) and Titanium Forging (Isothermal "
        "Forge) go 2 at a time into the Compressed twin of the machine that makes them. Peened Steel Spring, Titanium Tube and the "
        "Certified Cast Iron Housing are spare parts no recipe uses yet; the Certified Titanium Forging goes into the special "
        "segments of Titanium framework machines.")


def info5():
    LANG[f"{MOD}.info.industry4.anodizing_bath"] = (
        "The Anodizing Bath takes acid from pipes. It anodizes a Titanium Sheet into an Anodized Titanium Sheet (10 s with 25 mB of "
        "Sulfuric Acid, 6 s with Phosphoric Acid) and a Titanium Tube into an Anodized Titanium Tube (12 s, 7 s), up to 2 per "
        "cycle, times at 16 RPM. Set the filter to pick sheet or tube.")
    LANG[f"{MOD}.info.industry4.plate_heat_exchanger"] = (
        "The Plate Heat Exchanger stacks 4 Anodized Titanium Sheets, 2 Rubber Gaskets and a Titanium Tube into a Stacked Plate "
        "Pack, pressure-tested with 25 mB of Water (12 s) or Coolant (6 s) from pipes, time at 16 RPM.")
    LANG[f"{MOD}.info.industry4.electrical_discharge_machine"] = (
        "The Electrical Discharge Machine erodes parts too hard to cut in a bath of 10 mB of Distilled Water (12 s) or 5 mB of "
        "Base Oil (6 s): a Certified Titanium Forging into a Forging Die Insert, a Titanium Carbide Bushing into a Spark-Cut "
        "Nozzle (10 s, 5 s). Up to 2 per cycle; set the filter to pick the product.")
    LANG[f"{MOD}.info.industry4.radiant_heat_wall"] = (
        "The Radiant Heat Wall needs Superheated heat below. It brazes a Stacked Plate Pack with a Brazing Alloy Sheet (15 s) or a "
        "Silicon Bronze Sheet (10 s) into a Brazed Plate Pack, up to 4 per cycle, times at 16 RPM.")
    LANG[f"{MOD}.info.industry4.soaking_pit"] = (
        "The Soaking Pit needs Superheated heat below. It soaks a Steel Ingot (15 s) or a Carbon Steel Ingot (20 s) through into a "
        "Soaked Steel or Carbon Steel Billet, one for one, up to 4 per cycle, times at 16 RPM. Nothing turns a billet back.")
    LANG[f"{MOD}.info.industry4.heavy_parts"] = (
        "Parts of the Titanium and Blazesteel machines. Anodized Titanium Sheets (Anodizing Bath) stack into a Stacked Plate Pack "
        "(Plate Heat Exchanger), which the Radiant Heat Wall brazes into a Brazed Plate Pack. The Electrical Discharge Machine "
        "erodes Forging Die Inserts and Spark-Cut Nozzles, and the Soaking Pit makes Soaked Billets. Anodized Titanium Sheet, "
        "Stacked Plate Pack, Forging Die Insert, Brazed Plate Pack and Soaked Carbon Steel Billet go 2 at a time into the "
        "Compressed twin of the machine that makes them. Anodized Tube, Spark-Cut Nozzle and Soaked Steel Billet are spare parts no "
        "recipe uses yet.")


def info6():
    LANG[f"{MOD}.info.industry4.drop_forge"] = (
        "The Drop Forge strikes 2 Soaked Steel Billets (10 s) or 2 Soaked Carbon Steel Billets (14 s) in a Forging Die Insert "
        "into 2 Drop-Forged Blanks. The die is used up, so one insert makes 2 blanks; up to 2 runs per cycle, times at 16 RPM.")
    LANG[f"{MOD}.info.industry4.plasma_arc_furnace"] = (
        "The Plasma Arc Furnace needs Superheated heat below. It nitrides a Drop-Forged Steel Blank (15 s) or Carbon Steel Blank "
        "(20 s) with 50 mB of Nitrogen, or with 25 mB of Ammonia in three fifths of the time, into a Nitrided Blank, times at 16 RPM.")
    LANG[f"{MOD}.info.industry4.casting_pit"] = (
        "The Casting Pit pours 810 mB of Molten Carbon Steel from pipes into a Housing Pattern and 2 Sand Cores, making a Heavy "
        "Carbon Steel Casting and 2 Spent Foundry Sand in 12 s at 16 RPM. Nothing melts a casting back down.")
    LANG[f"{MOD}.info.industry4.mass_driver"] = (
        "The Mass Driver needs a running Vacuum Pump (32 RPM or more) beside it. It fires a Nitrided Carbon Steel Blank into a "
        "Brazed Plate Pack and a Blazesteel Sheet, impact-bonding an Impact-Bonded Armor Plate in 20 s at 16 RPM.")
    LANG[f"{MOD}.info.industry4.forge_parts"] = (
        "Parts of the Blazesteel forge machines. Soaked Billets (Soaking Pit) become Drop-Forged Blanks in the Drop Forge, which "
        "the Plasma Arc Furnace nitrides; the Mass Driver bonds a Nitrided Carbon Steel Blank, a Brazed Plate Pack and a Blazesteel "
        "Sheet into an Armor Plate. The Casting Pit makes the Heavy Carbon Steel Casting. Each machine's Compressed twin takes 2 "
        "of its Carbon Steel part: Drop-Forged Carbon Steel Blank, Nitrided Carbon Steel Blank, Heavy Casting or Armor Plate. "
        "The Heavy Casting is the body part and the Armor Plate the special part of Carbon Steel framework segments (Industry III); "
        "the Steel blanks are spare parts no recipe uses yet.")


def info7():
    LANG[f"{MOD}.info.industry4.cryogenic_treater"] = (
        "The Cryogenic Treater needs a Cryogenic (or Absolute) Cold Plate beside it and is turned from the top. It soaks a "
        "Case-Hardened Gear or Bearing Race (15 s with 50 mB of Liquid Nitrogen, 7.5 s with 25 mB of Liquid Helium) or a Carbon "
        "Steel Saw Blade or Heavy Coil Spring (18 s, 9 s) into the Cryo-Treated part, one for one, up to 2 per cycle, times at "
        "16 RPM. Set the filter to pick the product.")
    LANG[f"{MOD}.info.industry4.superconductor_winder"] = (
        "The Superconductor Winder winds 4 Cryosteel Wires round a Cryo-Treated Bearing Race with a Cryo Insulation Panel, cooled "
        "by 100 mB of Liquid Helium from pipes, into a Superconducting Coil in 20 s at 16 RPM. It needs no Cold Plate.")
    LANG[f"{MOD}.info.industry4.freeze_dryer"] = (
        "The Freeze Dryer needs a Frozen (or colder) Cold Plate beside it, a running Vacuum Pump (32 RPM or more) on a side, and is "
        "turned from the top. It dries a Wet Sponge into a Sponge (10 s), 4 Kelp into 4 Dried Kelp (8 s) and 2 Slime Balls into a "
        "Cryo Insulation Panel (15 s), up to 4 batches per cycle, times at 16 RPM. Set the filter to pick the product.")
    LANG[f"{MOD}.info.industry4.cryo_shatter_mill"] = (
        "The Cryo Shatter Mill needs a Cryogenic (or Absolute) Cold Plate beside it and is turned from the top. It shatters brittle "
        "non-metal items: Blue Ice into 3 Rime Dust (10 s), Packed Ice into 2 Rime Dust (8 s) and a Bone into 4 Bone Meal (6 s), "
        "up to 4 per cycle, times at 16 RPM. Metal is never shattered.")
    LANG[f"{MOD}.info.industry4.cryo_parts"] = (
        "Parts of the Cryo Works. The Cryogenic Treater makes the Cryo-Treated Gear, Bearing Race, Saw Blade and Spring; the "
        "Freeze Dryer makes the Cryo Insulation Panel; the Superconductor Winder winds a Superconducting Coil from Cryosteel Wire, "
        "a Cryo-Treated Bearing Race and a panel. The Compressed Treater takes 2 Cryo-Treated Gears, the Winder 2 Coils, the "
        "Dryer 2 panels and the Shatter Mill 2 Supercooled Frost Quartz. The other Cryo-Treated parts are spare parts for the "
        "machine upgrades of a later chat.")


def info8():
    LANG[f"{MOD}.info.industry4.flash_freezer"] = (
        "The Flash Freezer needs a Chilled (or colder) Cold Plate beside it and is turned from the top. It freezes Sweet or Glow "
        "Berries (4 s), Cod and Salmon (5 s), Beef, Porkchop and Mutton (6 s), Chicken (5 s), Carrots, Potatoes and Beetroots (5 s) "
        "and Create Dough (4 s) one for one into Frozen Foods, and a Snowball with Sugar or a Honey Bottle into a Frozen Treat "
        "(5 s), up to 4 per cycle, times at 16 RPM. Set the filter to pick the product.")
    LANG[f"{MOD}.info.industry4.cryo_crystallizer"] = (
        "The Cryo Crystallizer needs a Frozen (or colder) Cold Plate beside it and is turned from the top. It grows a Rime Crystal "
        "from 2 Rime Dust with 100 mB of Chilled Brine (20 s) or 50 mB of Liquid Nitrogen (12 s), up to 2 per cycle, times at "
        "16 RPM. Set the filter to pick the product.")
    LANG[f"{MOD}.info.industry4.vacuum_deposition_chamber"] = (
        "The Vacuum Deposition Chamber needs an Absolute Cold Plate (Liquid Helium) beside it, a running Vacuum Pump (32 RPM or "
        "more) on a side, and is turned from the top. It coats 2 Glass with an Iron Nugget into 2 Mirror Glass (15 s) or seals 2 "
        "Glass with a Rime Crystal into 2 Insulated Glass (20 s), times at 16 RPM. Set the filter to pick the product.")


def info_bronze():
    LANG[f"{MOD}.info.industry4.lost_wax_bench"] = (
        "The Lost-Wax Bench presses 1 Honeycomb and 2 Clay Balls into a Wax Mould (5 s at 16 RPM), then pours 180 mB of Molten "
        "Bronze into the mould for a Cast Bronze Fitting (10 s), up to 2 per cycle. Set the filter to pick the product.")
    LANG[f"{MOD}.info.industry4.bell_casting_pit"] = (
        "The Bell Casting Pit casts a Wax Mould, 2 Clay Balls, a Cast Bronze Fitting and 540 mB of Molten Bronze into a "
        "Tuned Alarm Bell in 30 s at 16 RPM.")
    LANG[f"{MOD}.info.industry4.centrifugal_caster"] = (
        "The Centrifugal Caster spins 90 mB of Molten Bronze into a Bronze Ring (3 s) or 180 mB into a Bronze Sleeve (5 s) "
        "at 16 RPM, up to 4 per cycle. Each casting also uses up 1 Sand as mould wash. "
        "Set the filter to pick the product.")


def bronze_recipes():
    """Bronze foundry: metal goes into new parts that nothing melts or salvages back."""
    bronze = m("molten_bronze")
    wax = {"wax_mould": (item("minecraft:honeycomb") + item("minecraft:clay_ball", 2), [out(m("wax_mould"))], 100, None),
           "cast_bronze_fitting": (item(m("wax_mould")) + fluid(bronze, 180), [out(m("cast_bronze_fitting"))], 200, None)}
    bell = {"tuned_alarm_bell": (item(m("wax_mould")) + item("minecraft:clay_ball", 2) + item(m("cast_bronze_fitting"))
                                 + fluid(bronze, 540), [out(m("tuned_alarm_bell"))], 600, None)}
    spin = {"bronze_ring": (item("minecraft:sand") + fluid(bronze, 90), [out(m("bronze_ring"))], 60, None),
            "bronze_sleeve": (item("minecraft:sand") + fluid(bronze, 180), [out(m("bronze_sleeve"))], 100, None)}
    return {"lost_wax_casting": wax, "bell_casting": bell, "centrifugal_casting": spin}


def write_lang():
    subprocess.run([sys.executable, str(ROOT / "tools" / "lang_add.py"), "-f", "-"],
                   input=json.dumps(LANG), text=True, check=True, cwd=ROOT, stdout=subprocess.DEVNULL)


def main():
    machines()
    items()
    check_inputs()
    recipes()
    advancements()
    info()
    info3()
    info4()
    info5()
    info6()
    info7()
    info8()
    info_bronze()
    write_lang()
    print(f"Generated Industry IV: {len(KINDS) * 2} machines, {sum(len(v) for v in machine_recipes().values())} machine recipes, "
          f"{len(LANG)} lang keys.")


if __name__ == "__main__":
    main()

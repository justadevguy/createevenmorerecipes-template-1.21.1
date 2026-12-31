#!/usr/bin/env python3
"""Gives a crafting recipe its own signature item, so that no two recipes take the same grid (check_recipe_conflicts.py).

    python3 tools/recipe_variants.py            apply every line of VARIANTS to the recipe files (safe to repeat)

The listed recipes are written by many generators. Each of those generators imports this module, which applies the table again when
the generator exits, so a rerun leaves the files as they are here. A generator that writes a newly listed recipe needs that import too.

A line is  "<recipe path under data/createevenmorerecipes/recipe>": (row, column, item)   the cell that holds the signature item
      or   "<shapeless recipe>": item                                                      one more ingredient
"""

import atexit
import json
from pathlib import Path

RECIPES = Path(__file__).resolve().parents[1] / "src/main/resources/data/createevenmorerecipes/recipe"

VARIANTS = {
    "crafting/casing_expansion/steel_packager": (0, 0, "minecraft:chest"),
    "crafting/casing_expansion/titanium_packager_drive": (0, 1, "minecraft:chest"),
    "crafting/concrete/concrete_barrier": (0, 1, "minecraft:smooth_stone_slab"),
    "crafting/culinary/chocolate_bar_mould": (0, 1, "minecraft:cocoa_beans"),
    "crafting/culinary/mochi_mortar": (0, 1, "minecraft:bowl"),
    "crafting/culinary/waffle_iron": (0, 1, "minecraft:wheat"),
    "crafting/culinary2/orchard_ladder": (0, 1, "minecraft:apple"),
    "crafting/culinary2/produce_crate": (1, 1, "minecraft:carrot"),
    "crafting/extensions/extension_gauge": "minecraft:paper",
    "crafting/frontier2/galvanized_iron_boots": (0, 1, "minecraft:leather"),
    "crafting/frontier2/mine_timber_planking": (1, 1, "minecraft:stick"),
    "crafting/gasworks/isomerisation_unit": (2, 1, "create:fluid_pipe"),
    "crafting/homestead/directional_milepost": (1, 0, "minecraft:paper"),
    "crafting/homestead/slate_shingle_roof": (0, 1, "minecraft:stick"),
    "crafting/homestead/solar_pan": (0, 1, "minecraft:glass_pane"),
    "crafting/homestead/split_rail_fence": (1, 1, "minecraft:iron_nugget"),
    "crafting/homestead/wood_shingle_roof": (0, 1, "minecraft:stick"),
    "crafting/industry2/castiron/pot_still": (1, 0, "minecraft:glass_bottle"),
    "crafting/industry3/chlor_alkali_hall_body": (1, 1, "minecraft:glass_bottle"),
    "crafting/industry3/coal_washery_body": (1, 1, "minecraft:coal"),
    "crafting/industry3/coke_battery_body": (1, 1, "minecraft:charcoal"),
    "crafting/industry3/composite_press_body": (1, 1, "minecraft:piston"),
    "crafting/industry3/contact_sulfuric_line_body": (1, 1, "minecraft:gunpowder"),
    "crafting/industry3/cracking_tower_body": (1, 1, "minecraft:blaze_powder"),
    "crafting/industry3/doping_chamber_body": (1, 1, "minecraft:redstone"),
    "crafting/industry3/dye_vat_body": (1, 1, "minecraft:white_dye"),
    "crafting/industry3/evaporation_hall_body": (1, 1, "minecraft:bucket"),
    "crafting/industry3/fermentation_hall_body": (1, 1, "minecraft:sugar"),
    "crafting/industry3/fibre_spinneret_body": (1, 1, "minecraft:string"),
    "crafting/industry3/fischer_tropsch_reactor_body": (1, 1, "minecraft:coal_block"),
    "crafting/industry3/float_glass_line_body": (1, 1, "minecraft:glass"),
    "crafting/industry3/gasifier_body": (1, 1, "minecraft:furnace"),
    "crafting/industry3/glaze_sprayer_body": (1, 1, "minecraft:clay_ball"),
    "crafting/industry3/hydroponics_hall_body": (1, 1, "minecraft:dirt"),
    "crafting/industry3/lithography_cell_body": (1, 1, "minecraft:amethyst_shard"),
    "crafting/industry3/oil_expeller_body": (1, 1, "minecraft:wheat_seeds"),
    "crafting/industry3/ostwald_nitric_tower_body": (1, 1, "minecraft:quartz"),
    "crafting/industry3/paper_mill_line_body": (1, 1, "minecraft:paper"),
    "crafting/industry3/photoresist_coater_body": (1, 1, "minecraft:lapis_lazuli"),
    "crafting/industry3/pickling_line_body": (1, 1, "minecraft:chain"),
    "crafting/industry3/recovery_boiler_body": (1, 1, "minecraft:cauldron"),
    "crafting/industry3/reverb_smelter_body": (1, 1, "minecraft:brick"),
    "crafting/industry3/rotary_calciner_body": (1, 1, "minecraft:bone_meal"),
    "crafting/industry3/scrubber_tower_body": (1, 1, "minecraft:dried_kelp"),
    "crafting/industry3/siemens_reactor_body": (1, 1, "minecraft:glowstone_dust"),
    "crafting/industry3/sintering_hall_body": (1, 1, "minecraft:flint"),
    "crafting/industry3/soap_works_body": (1, 1, "minecraft:honeycomb"),
    "crafting/industry3/solvay_soda_tower_body": (1, 1, "minecraft:sand"),
    "crafting/industry3/spray_dryer_tower_body": (1, 1, "minecraft:hopper"),
    "crafting/industry3/transesterifier_body": (1, 1, "minecraft:slime_ball"),
    "crafting/industry3/tunnel_kiln_body": (1, 1, "minecraft:bricks"),
    "crafting/industry3/water_treatment_tower_body": (1, 1, "minecraft:gravel"),
    "crafting/industry3/wet_etch_bench_body": (1, 1, "minecraft:glass_pane"),
    "crafting/infrastructure/decor/classic/cast_iron_checker_plate": (0, 0, "minecraft:flint"),
    "crafting/infrastructure/decor/modern/steel_door": (1, 1, "minecraft:glass_pane"),
    "crafting/infrastructure/decor/modern/steel_trapdoor": (0, 0, "minecraft:iron_bars"),
    "crafting/links/trunk_pipe": (0, 1, "create:fluid_pipe"),
    "crafting/machines/membrane_press": (0, 0, "minecraft:dried_kelp"),
    "crafting/machines/sulfur_recovery_unit": (0, 0, "minecraft:flint"),
    "crafting/multiblocks/boiler_shop_casing": (0, 1, "minecraft:copper_ingot"),
    "crafting/multiblocks/charcoal_pit_mound_controller": (0, 1, "minecraft:charcoal"),
    "crafting/multiblocks/cupola_melt_tower_controller": (0, 1, "minecraft:coal"),
    "crafting/multiblocks/petroleum_complex_casing": (0, 0, "minecraft:coal"),
    "crafting/multiblocks/pitch_kiln_controller": (0, 1, "minecraft:coal_block"),
    "crafting/multiblocks/rotary_drum_kiln_controller": (0, 1, "minecraft:flint"),
    "crafting/multiblocks/vacuum_vessel_casing": (0, 1, "create:iron_sheet"),
    "crafting/multiblocks/waterworks_casing": (0, 1, "minecraft:clay_ball"),
    "crafting/nature/shearer": (2, 0, "minecraft:white_wool"),
    "crafting/oil_expansion/tyre_press": (0, 0, "minecraft:black_dye"),
    "crafting/oil_expansion/tyre_shredder": (0, 0, "minecraft:flint"),
    "crafting/oilworks/paraffin_candle": (2, 0, "minecraft:stick"),
    "crafting/revolution/hrsg_boiler": (0, 0, "minecraft:copper_ingot"),
    "crafting/steel_crucible": (1, 0, "minecraft:bricks"),
    "crafting/steelworks/arc_welder": (0, 1, "minecraft:lightning_rod"),
    "crafting/steelworks/blast_hatch": (0, 1, "minecraft:tnt"),
    "crafting/steelworks/chlorine_gas_trap": (0, 1, "minecraft:slime_ball"),
    "crafting/steelworks/compressed_air_receiver": (0, 1, "minecraft:bucket"),
    "crafting/steelworks/corrugated_steel_panel": (0, 1, "minecraft:stick"),
    "crafting/steelworks/cryo_freezer_trap": (0, 1, "minecraft:snowball"),
    "crafting/steelworks/electroplating_bath": (0, 1, "minecraft:gold_ingot"),
    "crafting/steelworks/enamelled_steel_block": (0, 1, "minecraft:bone_meal"),
    "crafting/steelworks/enamelled_steel_block_blue": (0, 1, "minecraft:blue_dye"),
    "crafting/steelworks/enamelled_steel_block_green": (0, 1, "minecraft:green_dye"),
    "crafting/steelworks/enamelled_steel_block_red": (0, 1, "minecraft:red_dye"),
    "crafting/steelworks/fire_suppression_sprinkler": (0, 1, "minecraft:water_bucket"),
    "crafting/steelworks/flamethrower": (0, 1, "minecraft:flint_and_steel"),
    "crafting/steelworks/foam_cannon": (0, 1, "minecraft:snow_block"),
    "crafting/steelworks/fractionating_tray": (0, 1, "minecraft:iron_bars"),
    "crafting/steelworks/fuel_cell_stack": (0, 1, "minecraft:redstone"),
    "crafting/steelworks/heat_treatment_furnace": (0, 1, "minecraft:blaze_powder"),
    "crafting/steelworks/hot_rolling_line": (0, 1, "minecraft:piston"),
    "crafting/steelworks/hydraulic_lift": (0, 1, "minecraft:sticky_piston"),
    "crafting/steelworks/hydraulic_press": (0, 1, "minecraft:anvil"),
    "crafting/steelworks/hydrogen_boiler": (0, 1, "minecraft:cauldron"),
    "crafting/steelworks/pneumatic_drill_rig": (0, 1, "minecraft:iron_pickaxe"),
    "crafting/steelworks/smart_boiler_controller": (0, 1, "minecraft:comparator"),
    "crafting/steelworks/steam_accumulator": (0, 1, "minecraft:glass_bottle"),
    "crafting/steelworks/steel_cable": (0, 1, "minecraft:string"),
    "crafting/steelworks/steel_girder": (0, 1, "minecraft:iron_ingot"),
    "crafting/steelworks/steel_pipe_bridge": (0, 1, "minecraft:ladder"),
    "crafting/steelworks/steel_pressure_vessel": (0, 1, "minecraft:barrel"),
    "crafting/steelworks/steel_scaffold": (0, 1, "minecraft:scaffolding"),
    "crafting/steelworks/steel_spike_pit": (0, 1, "minecraft:flint"),
    "crafting/steelworks/steel_winch": (0, 1, "minecraft:tripwire_hook"),
    "crafting/steelworks/welding_rod": (0, 1, "minecraft:coal"),
    "crafting/supply/order_scheduler": "minecraft:paper",
    "crafting/supply/tank_farm_board": "minecraft:bucket",
    "crafting/titanium_decor/titanium_grating": (0, 1, "create:iron_sheet"),
    "crafting/towers/gas_holder": (0, 1, "minecraft:leather"),
    "crafting/trades/brush_maker": (2, 1, "minecraft:wheat"),
    "crafting/trades/dovecote": (2, 1, "minecraft:wheat_seeds"),
    "crafting/trades/dye_trough": (2, 1, "minecraft:red_dye"),
    "crafting/trades/horners_bench": (2, 1, "minecraft:bone"),
    "crafting/trades/mortar_mixer": (2, 1, "minecraft:sand"),
    "crafting/trades/saddlers_bench": (2, 1, "minecraft:string"),
    "crafting/trades/sap_boiler": (2, 1, "minecraft:oak_sapling"),
    "crafting/trades/silage_clamp": (2, 1, "minecraft:hay_block"),
    "crafting/trades/water_clock": (2, 1, "minecraft:clock"),
    "crafting/trades/wheelwrights_bench": (2, 1, "minecraft:stick"),
    "crafting/trades/wool_carder": (2, 1, "minecraft:white_wool"),
    "crafting/traps/cast_iron_barbed_wire": (1, 1, "minecraft:flint"),
    "crafting/travel/ticket": "minecraft:black_dye",
    "crafting/trolley/platform_canopy": (0, 1, "minecraft:white_wool"),
    "crafting/trolley/rail_call_button": "minecraft:rail",
    "crafting/trolley/wear_detector": "minecraft:flint",
    "crafting/worm_bin": (0, 1, "minecraft:bone_meal"),
    "drivetrain/wooden_shaft": (0, 0, "minecraft:string"),
}


def vary(recipe, spec):
    """The recipe with its signature item in place."""
    if isinstance(spec, str):
        if {"item": spec} not in recipe["ingredients"]:
            recipe["ingredients"].append({"item": spec})
        return recipe
    row, col, item = spec
    key = recipe["key"]
    pattern = [list(r) for r in recipe["pattern"]]
    width = max(len(pattern[0]), col + 1)
    pattern += [[] for _ in range(row + 1 - len(pattern))]
    pattern = [r + [" "] * (width - len(r)) for r in pattern]
    symbol = next((s for s, v in key.items() if v == {"item": item}), None)
    if symbol is None:
        symbol = next(s for s in "ZYXWVUQ" if s not in key)
        key[symbol] = {"item": item}
    pattern[row][col] = symbol
    recipe["pattern"] = ["".join(r) for r in pattern]
    recipe["key"] = {s: v for s, v in key.items() if any(s in r for r in recipe["pattern"])}
    return recipe


def apply_all():
    for name, spec in VARIANTS.items():
        path = RECIPES / (name + ".json")
        if not path.exists():
            continue
        text = path.read_text(encoding="utf-8")
        data = json.loads(text)
        new = vary(json.loads(text), spec)
        if new != data:
            path.write_text(json.dumps(new, indent=2) + "\n", encoding="utf-8")


atexit.register(apply_all)

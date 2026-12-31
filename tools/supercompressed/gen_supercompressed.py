#!/usr/bin/env python3
"""Generates the Supercompressed tier's data and assets (guide/systems/compressed.md, "Supercompressed tier").

Usage (repo root, needs Pillow):

    python3 tools/supercompressed/gen_supercompressed.py

A Supercompressed machine is the upgrade of a Compressed one (Java: `supercompressed/`). For every entry of MACHINES (and AUTO, and every MachineKit machine) this
derives everything from the Compressed machine's hand-written files, so the two never drift:
  * blockstate, block and item models: copies of the Compressed ones with every `createevenmorerecipes:block/compressed_*`
    model reference renamed and every texture swapped for a recoloured copy;
  * textures/block/supercompressed/<line>/*.png: the Compressed textures with their copper-red metal pixels recoloured to
    the line's metal (Titanium for the Bronze-graded machines, Blazesteel for the Steel-graded ones); greys, glass and
    other colours stay;
  * loot table (drops itself), the crafting recipe (the Compressed machine in the centre, four sheet blocks of the line's
    metal, and the mechanism of the Compressed machine's own recipe, so the Thermal gate is kept), the mineable/pickaxe
    entries, the `kinetic/supercompressed_machines` advancement, and the lang block (names, tooltips, tier lines).
Everything is deterministic: a rerun leaves `git status` clean. The numbers in the tooltips are copied from the Java
(CompressionTier.SUPER_*, SupercompressedSpoutBlockEntity / ItemDrain capacities, the millstone and crusher speeds):
change them together.
"""

import colorsys
import json
import subprocess
import sys
from pathlib import Path

from PIL import Image

ROOT = Path(__file__).resolve().parent.parent.parent
sys.path.insert(0, str(ROOT / "tools"))
sys.path.insert(0, str(ROOT / "tools/workshop"))
from workshop_common import save_png  # noqa: E402
from art import SUPER_LINE  # noqa: E402
from _check_common import Ctx  # noqa: E402

ASSETS = ROOT / "src/main/resources/assets/createevenmorerecipes"
DATA = ROOT / "src/main/resources/data"
MOD = "createevenmorerecipes"

# ---------------------------------------------------------------------------------------------------------------------
# The machines. `src` is the Compressed machine's id (its files are the template), `id` the new one.
#   dirs   model directories under models/block/ that are renamed as a whole (compressed_x/ -> supercompressed_x/)
#   files  single model files under models/block/ (compressed_x.json -> supercompressed_x.json)
#   loot   False for the invisible controller; item False for blocks without an item
# ---------------------------------------------------------------------------------------------------------------------

LINES = {
    # Titanium: the sheet block's own ramp (dark, mid, light) widened with in-between steps
    "titanium": {
        "sheet": MOD + ":titanium_sheet_block",
        "ramp": [(0.00, "#262935"), (0.20, "#3a3d4d"), (0.45, "#5b6076"), (0.70, "#727992"), (0.88, "#a9b0cc"),
                 (1.00, "#dfe4f6")],
    },
    # Blazesteel: dark maroon body with orange glints (the sheet block's ramp)
    "blazesteel": {
        "sheet": MOD + ":blazesteel_sheet_block",
        "ramp": [(0.00, "#1a0f12"), (0.20, "#24161a"), (0.40, "#492722"), (0.60, "#6b3224"), (0.80, "#b8581f"),
                 (0.92, "#f48f32"), (1.00, "#ffd070")],
    },
    # Cryosteel: the sheet block's pale ice blue, over the top tiers of the tables (Blazesteel and Cryosteel graded)
    "cryosteel": {
        "sheet": MOD + ":cryosteel_sheet_block",
        "ramp": [(0.00, "#142a3e"), (0.20, "#1e3a52"), (0.45, "#3f6d8e"), (0.70, "#5e94b5"), (0.90, "#d6f1fa"), (1.00, "#f4fcff")],
    },
    # Fortified Steel (chat 5c, the Cast Iron-graded machines): the teal nitrided-steel ramp of tools/alloys/gen_alloy_assets.py
    "fortified_steel": {
        "sheet": MOD + ":fortified_steel_sheet_block",
        "ramp": [(0.00, "#102022"), (0.25, "#204448"), (0.55, "#3e7a7a"), (0.80, "#6aa8a4"), (1.00, "#a6d4ce")],
    },
}

MACHINES = [
    {"src": "compressed_millstone", "line": "titanium", "name": "Supercompressed Millstone",
     "dirs": ["compressed_millstone"], "files": [],
     "summary": "A _Compressed Millstone_ upgraded with Titanium: grinds _1.5x faster_ again (_6x_ Create's) and costs "
                "_4x_ the stress. Still grinds up to a stack per cycle."},
    {"src": "compressed_spout", "line": "titanium", "name": "Supercompressed Spout",
     "dirs": ["compressed_spout"], "files": [],
     "summary": "A _Compressed Spout_ upgraded with Titanium: a _40,000 mB_ tank and fills _1.5x faster_ again."},
    {"src": "compressed_item_drain", "line": "titanium", "name": "Supercompressed Item Drain",
     "dirs": [], "files": ["compressed_item_drain"],
     "summary": "A _Compressed Item Drain_ upgraded with Titanium: a _64,000 mB_ tank and empties _1.5x faster_ again."},
    {"src": "compressed_crushing_wheel", "line": "blazesteel", "name": "Supercompressed Crushing Wheel",
     "dirs": ["compressed_crushing_wheel"], "files": [],
     "summary": "A pair of _Compressed Crushing Wheels_ upgraded with Blazesteel: crushes _1.5x faster_ again (_3x_ "
                "Create's), costs _4x_ the stress, and bonus outputs miss only a _quarter_ as often (75%% becomes "
                "93.75%%). Pairs only with other Supercompressed wheels."},
]

# Workshop-base machines (chat 2): everything is derived (line from the Compressed recipe's sheet block, name from the lang
# file, models found by following the blockstate), only the facts for the tooltip are listed. A name here is also a name
# in SupercompressedMachines.java.
AUTO = [
    # (compressed id, has tanks | the summary parts as text)
    ("compressed_sawmill", False), ("compressed_seed_oil_press", True), ("compressed_glassworks", True),
    ("compressed_dairy_churn", True), ("compressed_smokehouse", False), ("compressed_sluice_box", True),
    ("compressed_kinetic_sifter", True), ("compressed_deck_sifter", True), ("compressed_composter_drum", True), ("compressed_jaw_crusher", False),
    ("compressed_electrolyzer", True), ("compressed_gas_compressor", True), ("compressed_juice_press", True),
    ("compressed_cryo_chiller", True), ("compressed_cryo_quench_chamber", True), ("compressed_solvent_extractor", True),
    ("compressed_pot_still", True), ("compressed_pottery_kiln", True),
    ("compressed_amalgamator", True), ("compressed_charge_infuser", False), ("compressed_cinnabar_retort", True),
    ("compressed_coil_winder", False), ("compressed_crystal_growth_chamber", True),
    # their own block entities: the facts differ, so the summary parts are given (after "A _X_ upgraded with M: ")
    ("compressed_mechanical_fisher", "works _1.5x faster_ again (_3x_ Create's speed), makes _6_ rolls per catch, has _2x_ "
     "the output slots and holds _4x_ the Molten Blaze"),
    # chat 3 (SupercompressedMachines3): (id, summary parts, costs stress)
    ("compressed_catalytic_reformer", "works _1.5x faster_ again (_3x_ Create's speed) and holds _4x_ the fluid"),
    ("compressed_polymerizer", "works _1.5x faster_ again (_3x_ Create's speed), has _2x_ the output slots (36) and holds _4x_ "
     "the fluid"),
    ("compressed_steam_cracker", "works _1.5x faster_ again (_3x_ the plain speed), has _2x_ the output slots (36) and holds _4x_ "
     "the fluid", False),
    ("compressed_hydrotreater", "works _1.5x faster_ again (_3x_ the plain speed) and holds _4x_ the fluid"),
    ("compressed_prilling_tower", "works _1.5x faster_ again (_3x_ the plain speed), has _2x_ the output slots (36) and holds _4x_ "
     "the fluid", False),
    ("compressed_fluid_catalytic_cracker", "works _1.5x faster_ again (_3x_ Create's speed), has _2x_ the output slots (12) and "
     "holds _4x_ the fluid"),
    ("compressed_fuel_blending_tank", "works _1.5x faster_ again (_3x_ Create's speed) and holds _4x_ the fluid"),
    ("compressed_amine_treater", "works _1.5x faster_ again (_3x_ the plain speed) and holds _4x_ the fluid", False),
    ("compressed_chemical_reactor", "works _1.5x faster_ again (_3x_ Create's speed), finishes up to _32_ runs per cycle, has _2x_ "
     "the output slots (36) and holds _4x_ the fluid"),
    ("compressed_acid_etcher", "etches _1.5x faster_ again (_3x_ the plain speed), finishes up to _32_ runs per cycle, has _2x_ the "
     "output slots (36) and holds _4x_ the acid", False),
    ("compressed_brewing_kettle", "works _1.5x faster_ again (_6x_ the plain Kettle's speed), has _2x_ the output slots (16) and "
     "holds _4x_ the fluid"),
    ("compressed_pharmacy_reactor", "works _1.5x faster_ again (_6x_ the plain reactor's speed), has _2x_ the output slots (16) "
     "and holds _4x_ the fluid"),
    ("compressed_injection_molder", "works _1.5x faster_ again (_6x_ the plain Molder's speed), has _2x_ the output slots (16) and "
     "holds _4x_ the fluid"),
    ("compressed_reverse_osmosis_unit", "works _1.5x faster_ again (_6x_ the plain unit's speed), has _2x_ the output slots (16) "
     "and holds _4x_ the fluid"),
    ("compressed_algae_bioreactor", "works _1.5x faster_ again (_6x_ the plain bioreactor's speed), has _2x_ the output slots (4) "
     "and holds _4x_ the fluid"),
    ("compressed_cryo_dewar", "holds _512,000 mB_ per block (4x the Compressed Dewar)", False),
    ("compressed_centrifuge", "works _1.5x faster_ again (_3x_ Create's speed), finishes up to _32_ runs per cycle, has _2x_ the "
     "output slots (36) and holds _4x_ the fluid"),
    ("compressed_flotation_cell", "works _1.5x faster_ again (_3x_ the plain speed), finishes up to _32_ runs per cycle, has _2x_ "
     "the slots (16 in, 36 out) and holds _4x_ the fluid", False),
    ("compressed_stabilizing_bath", "dips _1.5x faster_ again (_3x_ the Steel bath), takes up to _8_ parts per cycle and holds "
     "_4x_ the fluid (32,000 mB)", False),
    ("compressed_water_tower", "holds _128,000 mB_ per block, rains _2x_ as much and feeds _2x_ as fast", False),
    ("compressed_copper_kettle", "turns at _48 RPM_ (Compressed 32), gives _2x_ the stress capacity per RPM of the Compressed one "
     "and holds _4x_ the water and fuel", False),
    ("compressed_horse_gin", "turns _12 RPM_ faster than its harness says (Compressed +8) and gives _2x_ the stress capacity per "
     "RPM of the Compressed one", False),
    ("compressed_solar_pan", "evaporates _1.5x faster_ again and holds _4x_ the water (64,000 mB)", False),
    ("compressed_gas_cylinder", "holds _128,000 mB_ of gas (4x the Compressed Cylinder)", False),
    ("compressed_hydrostatic_press", "presses _9x_ as fast as a Mechanical Press (Compressed 6x)", False),
    ("compressed_irrigation_sprinkler", "sprays _1.5x_ as often again and holds _4x_ the fluid"),
    ("compressed_dip_tank", "dips _1.5x faster_ again (_3x_ Create's speed) and holds _4x_ the fluid"),
    ("compressed_fermentation_vat", "ferments _1.5x faster_ again (_3x_ Create's speed) and holds _4x_ the fluid"),
    # chat 3b (SupercompressedMachines3b): Nature, Armory, Maintenance, Lubrication
    ("compressed_crop_harvester", "works _1.5x faster_ again (a pass every 13 ticks instead of 20), does _2x_ the jobs per pass (32) and has _2x_ the slots (18)"),
    ("compressed_crop_planter", "works _1.5x faster_ again (a pass every 13 ticks instead of 20), does _2x_ the jobs per pass (32) and has _2x_ the slots (18)"),
    ("compressed_tree_planter", "works _1.5x faster_ again (a pass every 13 ticks instead of 20), does _2x_ the jobs per pass (32) and has _2x_ the slots (18)"),
    ("compressed_cane_cutter", "works _1.5x faster_ again (a pass every 13 ticks instead of 20), does _2x_ the jobs per pass (32) and has _2x_ the slots (18)"),
    ("compressed_fertilizer_spreader", "works _1.5x faster_ again (a pass every 13 ticks instead of 20), does _2x_ the jobs per pass (32) and has _2x_ the slots (18)"),
    ("compressed_animal_breeder", "works _1.5x faster_ again (a pass every 13 ticks instead of 20), does _2x_ the jobs per pass (32) and has _2x_ the slots (18)"),
    ("compressed_shearer", "works _1.5x faster_ again (a pass every 13 ticks instead of 20), does _2x_ the jobs per pass (32) and has _2x_ the slots (18)"),
    ("compressed_egg_collector", "works _1.5x faster_ again (a pass every 13 ticks instead of 20), does _2x_ the jobs per pass (32) and has _2x_ the slots (18)"),
    ("compressed_apiary", "works _1.5x faster_ again (a pass every 13 ticks instead of 20), does _2x_ the jobs per pass (32) and has _2x_ the slots (18)"),
    ("compressed_milker", "works _1.5x faster_ again (a pass every 13 ticks instead of 20), milks up to _32_ animals per pass (2x) "
     "and holds _4x_ the milk (256,000 mB)"),
    ("compressed_irrigation_pump", "hydrates the farmland in reach _1.5x as often_ again (every 13 ticks instead of 20)"),
    ("compressed_mushroom_cellar", False),
    ("compressed_kelp_tank", True),
    ("compressed_seed_sorter", "works _1.5x faster_ again (_3x_ the plain speed), sorts up to _32_ seeds per cycle (2x) and has "
     "_2x_ the slots (8 in, 8 out)"),
    ("compressed_cross_breeder", "works _1.5x faster_ again (_3x_ the plain speed) and has _2x_ the slots (8 in, 8 out)"),
    ("compressed_rifling_bench", False), ("compressed_receiver_mill", False), ("compressed_furniture_press", True),
    ("compressed_optics_bench", True), ("compressed_ordnance_filling_station", True), ("compressed_forge_fold_anvil", False),
    ("compressed_coolant_jacket", "holds _4x_ the Compressed tanks (32,000 mB of coolant, 64,000 mB of return fluid) and checks "
     "its machines _1.5x as often_ (every 13 ticks instead of 20)", False),
    ("compressed_cutting_fluid_nozzle", "holds _4x_ the Compressed tanks (32,000 mB of cutting fluid, 64,000 mB of return fluid) and "
     "checks its machines _1.5x as often_ (every 13 ticks instead of 20)", False),
    ("compressed_oxygen_lance", "holds _4x_ the Compressed tank (32,000 mB of oxygen) and checks its machines _1.5x as often_ "
     "(every 13 ticks instead of 20)", False),
    ("compressed_drip_oiler", "holds _4x_ the Compressed tanks (32,000 mB of oil, 64,000 mB of Spent Oil) and checks its machines "
     "_1.5x as often_ (every 13 ticks instead of 20)", False),
    ("compressed_service_bay", "holds _4x_ the Compressed tanks (128,000 mB each, 256,000 mB of return fluid), has _2x_ the slots "
     "(54), services up to _256_ machines (2x) every _27_ ticks (1.5x as often); the range stays 32 blocks"),
    # chat 4 (SupercompressedMachines4 and ItemVacuums.SUPER): the Item Vacuum and the multiblock controllers
    ("compressed_item_vacuum", "pulls from _5 blocks_ at 16 RPM up to _20_ at 256 RPM (Compressed 4 to 16), has _54_ buffer slots "
     "(2x), swallows up to _24_ stacks per tick (1.5x) and takes loot up to _5 blocks_ away through walls"),
    ("compressed_coke_oven_controller", "bakes _1.5x faster_ again, takes up to _64_ items per cycle (2x), has _2x_ the output slots "
     "(36) and holds _4x_ the Plant Oil, Creosote and gas. It sits in the same 5x5x5 shell of Compressed Coke Oven Bricks and Valves",
     False),
    ("compressed_blast_furnace_controller", "works _1.5x faster_ again (3x the plain furnace), finishes up to _8_ runs per cycle (2x) "
     "and holds _64,000 mB_ of molten metal (4x). It sits in the same 5x5x6 shell as the Compressed one", False),
    # chat 4b (SupercompressedMachines4b): the Fluid Expansion III twins. Tanks 4x the Compressed ones, throughput 3x (1.5x speed times 2x
    # batch), stress 4x; the numbers below are the Compressed ones times 3 (fluids3/Tiered.SUPER_FLOW = 24 times the plain machine)
    ("compressed_hydro_turbine", "takes _2400 mB_ of water a second (3x the Compressed one), gives _3072 SU per RPM_ at 32 RPM "
     "(98,304 SU), returns _1800 mB_ a second and holds _4x_ the fluid (128,000 mB tanks)", False),
    ("compressed_binary_cycle_turbine", "takes _480 mB_ of Geothermal Brine (or _384 mB_ of steam) a second (3x the Compressed one), gives "
     "_2304 SU per RPM_ at 64 RPM (147,456 SU, 221,184 SU on steam) and holds _4x_ the fluid (128,000 mB tanks)", False),
    ("compressed_redox_discharger", "takes _2400 mB_ of Charged Electrolyte a second (3x the Compressed one), gives _1680 SU per RPM_ at 64 "
     "RPM (107,520 SU) and holds _4x_ the fluid (128,000 mB tanks)", False),
    ("compressed_redox_charger", "charges _3x_ as much per RPM as the Compressed one (24x the plain Charger) and holds _4x_ the fluid "
     "(128,000 mB tanks). Same minimum speed"),
    ("compressed_heat_pump", "moves _3x_ the heat per tick of the Compressed one (24x the plain pump) and holds _4x_ the fluid "
     "(128,000 mB tanks). Same minimum speed"),
    ("compressed_ozone_generator", "makes _3x_ the Ozone of the Compressed one (24x the plain generator) and holds _4x_ the fluid "
     "(128,000 mB tanks). Same minimum speed"),
    ("compressed_atmospheric_water_generator", "condenses _3x_ the water of the Compressed one (24x the plain generator) and holds _4x_ the "
     "fluid (128,000 mB tanks). Same minimum speed"),
    ("compressed_aquifer_well", "pumps _3x_ as fast as the Compressed well (up to _4800 mB_ a second at richness 1) into a _256,000 mB_ "
     "tank. Still only one active well of its kind per chunk (any other well of its kind in the chunk shares that claim)", False),
    ("compressed_geothermal_well", "pumps _3x_ as fast as the Compressed well (up to _2880 mB_ a second at richness 1) into a _256,000 mB_ "
     "tank. Still only one active well of its kind per chunk (any other well of its kind in the chunk shares that claim)", False),
    # chat 5c (SupercompressedMachines5c, Fortified Steel line): the Cast Iron-graded machines. Numbers are the Compressed ones times 4 (tanks),
    # 2 (output slots, runs), 1.5 (speed); the line comes from the Compressed recipe's Cast Iron Sheet Block
    ("compressed_delayed_coker", "works _1.5x faster_ again (_3x_ Create's speed), has _2x_ the output slots (16) and holds _4x_ the "
     "fluid (128,000 mB tanks)", False),
    ("compressed_desalter", "works _1.5x faster_ again (_3x_ Create's speed) and holds _4x_ the fluid (128,000 mB tanks). Same minimum "
     "speed (32 RPM)"),
    ("compressed_pyrolysis_retort", "works _1.5x faster_ again (_3x_ Create's speed), finishes up to _32_ runs per cycle (2x), has _36_ "
     "output slots (2x) and holds _4x_ the fluid (128,000 mB tanks)", False),
    ("compressed_soul_still", "distils _1.5x faster_ again (_6x_ the plain Soul Still), has _2x_ the output slots (16) and holds _4x_ the "
     "fluid (64,000 mB tanks)", False),
    ("compressed_sewage_digester", "digests _1.5x faster_ again (_6x_ the plain Digester), has _2x_ the output slots (16) and holds _4x_ "
     "the fluid (64,000 mB tanks)"),
    ("compressed_mercury_still", "works _1.5x faster_ again (_3x_ Create's speed), finishes _8 runs_ per cycle (2x) and holds _32,000 mB_ "
     "in each tank (4x)", False),
    ("compressed_concrete_mixer", "mixes at _3x_ Create's speed (1.5x the Compressed Mixer), holds _128,000 mB_ of water and _256,000 mB_ "
     "of Liquid Concrete and mixes up to _32_ runs per cycle, and costs _4x_ the stress of the Compressed one (192 SU per RPM)", True),
    ("compressed_glass_tank_furnace", "melts _1.5x faster_ again (_3x_ Create's speed) and holds _4x_ the Compressed tank (256,000 mB of "
     "Molten Glass)", False),
    # Industry IV chat 3's foundry twins: the generic text
    ("compressed_core_oven", True), ("compressed_sand_reclaimer", True), ("compressed_pattern_shop_bench", False),
    ("compressed_casting_conveyor", True), ("compressed_belt_grinder", False), ("compressed_drill_press", True),
    # Industry IV chat 8: the four Steel-line twins (Blazesteel)
    ("compressed_wire_drawing_bench", True), ("compressed_shot_peening_cabinet", False), ("compressed_tube_mill", True),
    ("compressed_ultrasonic_flaw_detector", True),
    # Culinary chat 5: the seven Compressed kitchen twins (Bronze-graded: Titanium; Steel-graded: Blazesteel). Their textures are the
    # plain kitchen textures with the gold frame: only the frame is recoloured (see FRAME_ONLY)
    ("compressed_brick_oven", False), ("compressed_noodle_press", False), ("compressed_confectionery_kettle", False),
    ("compressed_tea_press", True), ("compressed_deep_fryer", True), ("compressed_ice_cream_churn", True),
    ("compressed_coffee_roaster", False),
    # Culinary II chat 6: the thirteen Culinary II station twins (second value: whether the machine has tanks)
    ("compressed_cold_press", True), ("compressed_culturing_crock", True), ("compressed_butchers_block", True),
    ("compressed_sausage_stuffer", False), ("compressed_bbq_smoker", False), ("compressed_wok_station", True),
    ("compressed_soup_pot", True), ("compressed_griddle", False), ("compressed_tortilla_press", False),
    ("compressed_tandoor_oven", False), ("compressed_sushi_counter", False), ("compressed_sandwich_station", False),
    ("compressed_steamer", True),
    # Bakery chat 5: the six Bakery machine twins (second value: whether the machine has tanks)
    ("compressed_decorating_station", True), ("compressed_pastry_sheeter", False), ("compressed_glazing_rack", True),
    ("compressed_sourdough_crock", True), ("compressed_cooling_rack", True), ("compressed_chocolate_fountain", True),
    ("compressed_syrup_vat", True),
    # Dessert Expansion chat 1: bean to bar
    ("compressed_cocoa_conche", False), ("compressed_tempering_table", True), ("compressed_chocolate_moulder", True),
    ("compressed_enrober", True),
    ("compressed_gelato_freezer", True), ("compressed_soft_serve_machine", True), ("compressed_cone_iron", False),
    ("compressed_ice_shaver", False),
    ("compressed_custard_pot", True),
    ("compressed_waffle_iron", False), ("compressed_crepe_griddle", True), ("compressed_mochi_mortar", True),
    ("compressed_cotton_candy_spinner", False),
    ("compressed_taffy_puller", False),
    ("compressed_rock_candy_crystallizer", True),
    ("compressed_jawbreaker_drum", False),
    # Fluid Expansion IV chat 5 (SupercompressedMachines4b): the Compressed gas beds. 24x the plain flow (3x the Compressed one), 4x the Compressed tanks; no stress
    ("compressed_air_prepurifier", "does up to _24_ batches a second (3x the Compressed bed): _2400 mB_ of Compressed Air into _2040 mB_ "
     "of Dry Air and _120 mB_ of Carbon Dioxide, and holds _4x_ the fluid (128,000 mB tanks)", False),
    ("compressed_noble_gas_adsorber", "does up to _24_ batches a second (3x the Compressed bed): _1200 mB_ of a noble gas mix, and holds "
     "_4x_ the fluid (128,000 mB tanks)", False),
    # Frontier + Workshop chat 6: the Compressed twins of the early Workshop machines (Tiers.java; the textures are the plain ones with the
    # gold frame, so only the frame is recoloured)
    ("compressed_mechanical_loom", True), ("compressed_honey_extractor", True), ("compressed_tanning_vat", True),
    ("compressed_retting_tank", True), ("compressed_spinning_wheel", False), ("compressed_rope_walk", True),
    ("compressed_cobbler_bench", False), ("compressed_fletchers_bench", False), ("compressed_wood_chipper", False),
    ("compressed_planer", False), ("compressed_coopers_bench", False), ("compressed_stone_dresser", False),
    # gemworks chat 4 (GemTiers)
    ("compressed_hpht_press", False), ("compressed_cvd_reactor", True), ("compressed_verneuil_furnace", False),
    ("compressed_lapidary_bench", False),
    # trades chat 11 (TradeTiers): the Compressed twins of 20 Trades benches (plain textures + gold frame: only the frame is recoloured)
    ("compressed_alloy_annealer", True), ("compressed_pasteuriser", True), ("compressed_hygienic_mixer", True),
    ("compressed_cip_washer", True), ("compressed_pickling_bath", True), ("compressed_magnetic_separator", False),
    ("compressed_wool_carder", False), ("compressed_fulling_mill", True), ("compressed_knitting_frame", False),
    ("compressed_net_maker", False), ("compressed_hide_scraper", False), ("compressed_wheelwrights_bench", False),
    ("compressed_potters_wheel", False), ("compressed_glaze_mill", True), ("compressed_brick_press", False),
    ("compressed_cob_mixer", True), ("compressed_stone_carver", False), ("compressed_bone_mill", True), ("compressed_thresher",
    False), ("compressed_chaff_cutter", False), ("compressed_hay_baler", False), ("compressed_cane_crusher", True),
    ("compressed_flour_bolter", False), ("compressed_sap_boiler", True), ("compressed_wax_press", False),
    ("compressed_candle_dipper", False),
]
OLD_SHEETS = tuple(MOD + ":%s_sheet_block" % m for m in SUPER_LINE)
METAL = {"titanium": "Titanium", "blazesteel": "Blazesteel", "fortified_steel": "Fortified Steel",
         "cryosteel": "Cryosteel"}

# Invisible block (no item, no loot, no model) that belongs to a machine.
CONTROLLERS = [
    {"src": "compressed_crushing_wheel_controller", "name": "Supercompressed Crushing Wheel Controller"},
]


def find_recipe(src):
    """(path, kind) of the Compressed machine's recipe: crafting (shaped) or Create's mechanical_crafting."""
    for kind in ("crafting", "mechanical_crafting"):
        found = next((DATA / MOD / "recipe" / kind).rglob(src + ".json"), None)
        if found:
            return found, kind
    raise FileNotFoundError(src)


def lang_names():
    return json.loads((ASSETS / "lang/en_us.json").read_text(encoding="utf-8"))


def kit_machines():
    """AUTO rows of the MachineKit machines, read from their Java line: a new one needs no entry here."""
    rows = []
    for ident, _type, limits, path in Ctx().kit_machines():
        if limits is None:
            raise SystemExit("%s: write the MachineLayout of '%s' inside its MachineKit.machine(...) call" % (path, ident))
        rows.append(("compressed_" + ident, limits[2] + limits[3] > 0))
    return sorted(rows)


def table_machines():
    """AUTO rows of the table-made Compressed blocks (twins_table.py and farm_table.py), once their generator has written them."""
    sys.path.insert(0, str(ROOT / "tools/tables"))
    from twins_table import TWINS
    tanks = {t["id"] for t in TWINS if t.get("tanks")}
    rows = []
    for name in ("twins_manifest.json", "farm_manifest.json"):
        manifest = ROOT / "tools/tables" / name
        if manifest.exists():
            rows += [("compressed_" + i, i in tanks) for i in load(manifest)]
    return rows


def auto_machines():
    """MACHINES entries of the AUTO list and the MachineKit machines: the line, name and summary come from the Compressed machine's own files."""
    names = lang_names()
    out = []
    for entry in AUTO + kit_machines() + table_machines():
        src, tanks = entry[0], entry[1]
        stress = entry[2] if len(entry) > 2 else True
        recipe = load(find_recipe(src)[0])
        sheets = {v.get("item", "") for v in (recipe["key"].values() if "key" in recipe else recipe["ingredients"])}
        if not sheets & set(OLD_SHEETS):
            raise SystemExit("%s: its recipe needs a Sheet Block of %s, which picks the upgrade metal" % (src, " ".join(SUPER_LINE)))
        line = next(line for metal, line in SUPER_LINE.items() if "%s:%s_sheet_block" % (MOD, metal) in sheets)
        compressed_name = names["block.%s.%s" % (MOD, src)]
        base = compressed_name.replace("Compressed ", "", 1)
        if isinstance(tanks, str):
            body = tanks
        else:
            parts = ["works _1.5x faster_ again (_3x_ Create's speed)", "finishes up to _2x_ as many runs per cycle",
                     "has _2x_ the output slots"]
            if tanks:
                parts.append("holds _4x_ the fluid")
            body = ", ".join(parts)
        summary = "A _%s_ upgraded with %s: %s%s" % (compressed_name, METAL[line], body,
                                                      ", and costs _4x_ the stress." if stress else ".")
        out.append({
            "src": src, "line": line, "name": "Supercompressed " + base, "summary": summary,
            "dirs": [src] if (ASSETS / "models/block" / src).is_dir() else [],
            "files": [src] if (ASSETS / "models/block" / (src + ".json")).is_file() else [],
        })
    return out


def sid(src):
    return src.replace("compressed_", "supercompressed_", 1)


def write_json(path, data):
    path.parent.mkdir(parents=True, exist_ok=True)
    path.write_text(json.dumps(data, indent=2) + "\n", encoding="utf-8")


# ---------------------------------------------------------------------------------------------------------------------
# Textures
# ---------------------------------------------------------------------------------------------------------------------

def hexrgb(h):
    return tuple(int(h[i:i + 2], 16) for i in (1, 3, 5))


def ramp_colour(ramp, t):
    t = max(0.0, min(1.0, t))
    for (t0, c0), (t1, c1) in zip(ramp, ramp[1:]):
        if t <= t1:
            f = (t - t0) / (t1 - t0)
            a, b = hexrgb(c0), hexrgb(c1)
            return tuple(round(a[i] + (b[i] - a[i]) * f) for i in range(3))
    return hexrgb(ramp[-1][1])


def is_metal(r, g, b):
    """The Compressed textures' copper-red metal: warm hue (red to orange) with some saturation."""
    h, s, _ = colorsys.rgb_to_hsv(r / 255, g / 255, b / 255)
    return s >= 0.2 and (h <= 0.12 or h >= 0.92)


# The gold frame of the Fluid Expansion III Compressed twins (tools/fluids3/gen_fe3_tiers.py: light edge, dark edge, corner rivets):
# exact colours, because the light gold sits just outside is_metal's hue range. They map to fixed spots of the line's ramp.
GOLD_FRAME = {(0xF2, 0xCC, 0x6A): 0.85, (0x8E, 0x62, 0x18): 0.25, (0xFF, 0xEE, 0xA0): 1.0}


# Textures whose copper-red-looking pixels are the machine's own colours (bricks, terracotta, tea green): only the gold frame turns
# into the line's metal. Culinary chat 5's Compressed kitchen twins.
# The three Steel chemistry machines differ only in the colour of their band: it stays, and FRAMED below gives them the line's metal.
STEEL_CHEM = tuple("compressed_fluids/compressed_%s/" % m for m in ("steam_cracker", "hydrotreater", "prilling_tower"))
FRAME_ONLY = (*STEEL_CHEM, "machines/compressed_", "culinary/compressed_", "frontier2/tiers/compressed_", "gemworks/tiers/compressed_", "trades/tiers/compressed_")


def recolour(img, ramp, metal=True):
    img = img.convert("RGBA")
    out = img.copy()
    src, dst = img.load(), out.load()
    for y in range(img.height):
        for x in range(img.width):
            r, g, b, a = src[x, y]
            if a == 0:
                continue
            if (r, g, b) in GOLD_FRAME:
                dst[x, y] = ramp_colour(ramp, GOLD_FRAME[(r, g, b)]) + (a,)
                continue
            if not metal or not is_metal(r, g, b):
                continue
            lum = (0.2126 * r + 0.7152 * g + 0.0722 * b) / 255
            dst[x, y] = ramp_colour(ramp, (lum - 0.05) / 0.70) + (a,)
    return out


# Textures that get a 1-pixel frame in the line's metal on top of the recolour: the controllers of the multiblocks, whose other
# five faces are the shared Compressed shell, so the frame is the only thing that tells a Supercompressed controller apart.
FRAMED = ("compressed_coke_oven_controller_", "compressed_blast_furnace_controller_", *STEEL_CHEM)


# Parts of a Cast Iron machine that keep their look: see-through glass, the liquid, the coil
NO_FRAME = ("glass", "quicksilver", "coil")


# Textures that become the line's sheet block on the Supercompressed machine. First the machines whose art is vanilla or Create's.
SHEET_SWAP = {
    "compressed_horse_gin": ("create:block/andesite_casing",),
    "compressed_irrigation_sprinkler": ("create:block/copper_casing", "minecraft:block/copper_block"),
    "compressed_copper_kettle": ("create:block/copper_casing",),
    # their shapes hide most of a frame, so a part of them turns into the metal
    "compressed_injection_molder": (MOD + ":block/steel_sheet_block",),
    "compressed_solvent_extractor": (MOD + ":block/fluid_expansion/uses/comp_top",),
    "compressed_gas_cylinder": (MOD + ":block/fluid_expansion/cylinder_cap",),
    "compressed_chemical_reactor": (MOD + ":block/compressed_fluids/compressed_chemical_reactor/band_reactor_band",),
}


def frame(img, ramp):
    """A 1-pixel bevelled frame: light metal on the top and left edge, dark on the bottom and right (first frame of an animation)."""
    img = img.convert("RGBA")
    px = img.load()
    size = img.width
    light, dark = ramp_colour(ramp, 0.85) + (255,), ramp_colour(ramp, 0.25) + (255,)
    for i in range(size):
        px[i, 0] = light
        px[0, i] = light
    for i in range(size):
        px[i, size - 1] = dark
        px[size - 1, i] = dark
    px[0, size - 1] = px[size - 1, 0] = ramp_colour(ramp, 0.55) + (255,)
    return img


# ---------------------------------------------------------------------------------------------------------------------
# Models, blockstates, items
# ---------------------------------------------------------------------------------------------------------------------

TEX_PREFIX = MOD + ":block/"
written_textures = {}
written_models = set()
force_frame = False  # the machine being written would look like its Compressed twin: frame its own textures (looks_the_same)
swap = ()  # the SHEET_SWAP textures of the machine being written


def texture_for(rest, line):
    """The recoloured copy's reference for the texture `block/<rest>` (the original when nothing would change)."""
    src = ASSETS / "textures/block" / (rest + ".png")
    if not src.exists():
        return None
    out_rel = "supercompressed/%s/%s" % (line, rest.replace("/", "_"))
    forced = force_frame and any(seg.startswith(("compressed_", "comp_")) for seg in rest.split("/"))
    if forced:  # its own file: the plain copy of a shared texture may belong to a machine that needs no frame
        out_rel = "supercompressed/%s/framed_%s" % (line, rest.replace("/", "_"))
    key = (rest, line, forced)
    if key not in written_textures:
        original = Image.open(src).convert("RGBA")
        changed = recolour(original, LINES[line]["ramp"], not rest.startswith(FRAME_ONLY))
        # The Cast Iron-graded machines' textures are flat greys with no copper-red metal to recolour: their own square textures
        # (a `compressed_*` file or folder) get the frame instead, which is then the visual tell of a Fortified Steel machine
        framed = forced or rest.startswith(FRAMED) or (line == "fortified_steel" and any(seg.startswith("compressed_") for seg in rest.split("/"))
                                             and not any(w in rest for w in NO_FRAME))
        if framed and original.height == original.width:
            changed = frame(changed, LINES[line]["ramp"])
        if list(changed.getdata()) == list(original.getdata()):
            written_textures[key] = None
        else:
            out = ASSETS / "textures/block" / (out_rel + ".png")
            save_png(out, changed, optimize=True)
            mcmeta = Path(str(src) + ".mcmeta")
            if mcmeta.exists():
                (ASSETS / "textures/block" / (out_rel + ".png.mcmeta")).write_text(mcmeta.read_text())
            written_textures[key] = out_rel
    return written_textures[key]


def rename_path(path):
    """compressed_x/compressed_y -> supercompressed_x/supercompressed_y (every path segment that starts with it)."""
    return "/".join(("super" + seg) if seg.startswith("compressed_") else seg for seg in path.split("/"))


def inherited_textures(model):
    """The textures a model gets from its own mod's parents (the nearest parent wins)."""
    out = {}
    while str(model.get("parent", "")).startswith(MOD + ":"):
        model = load(ASSETS / "models" / (model["parent"].split(":", 1)[1] + ".json"))
        out = {**model.get("textures", {}), **out}
    return out


def converted_model(path, line):
    """The Supercompressed copy of a model file; SHEET_SWAP textures it only inherits are written into it."""
    model = load(path)
    textures = {k: v for k, v in inherited_textures(model).items() if v in swap}
    if textures:
        model["textures"] = {**textures, **model.get("textures", {})}
    return convert(model, line)


def model_ref(ref, line):
    """A model reference: our own models whose path has a compressed_ segment are copied under the renamed path (and
    converted in turn); everything else (vanilla, other mods, shared models) stays."""
    prefix = MOD + ":"
    if not ref.startswith(prefix):
        return ref
    folder, _, path = ref[len(prefix):].partition("/")
    if folder not in ("block", "item"):
        return ref
    renamed = rename_path(path)
    if renamed == path:
        return ref
    if (folder, path) not in written_models:
        written_models.add((folder, path))
        src = ASSETS / "models" / folder / (path + ".json")
        write_json(ASSETS / "models" / folder / (renamed + ".json"), converted_model(src, line))
    return "%s%s/%s" % (prefix, folder, renamed)


def convert(node, line, key=None):
    """Rewrites a model/blockstate JSON value: renamed models (keys `model`, `parent`), recoloured textures (inside
    `textures`)."""
    if isinstance(node, dict):
        return {k: convert(v, line, "textures_entry" if key == "textures" else k) for k, v in node.items()}
    if isinstance(node, list):
        return [convert(v, line, key) for v in node]
    if isinstance(node, str):
        if key in ("model", "parent"):
            return model_ref(node, line)
        if key == "textures_entry" and node in swap:
            return "%s:block/%s_sheet_block" % (MOD, line)
        if key == "textures_entry" and node.startswith(TEX_PREFIX):
            tex = texture_for(node[len(TEX_PREFIX):], line)
            return TEX_PREFIX + tex if tex else node
    return node


def load(path):
    return json.loads(path.read_text(encoding="utf-8"))


def looks_the_same(src, line):
    """Whether the recolour changes no texture of the block (its blockstate's models): then only a frame tells the two tiers apart."""
    seen, todo = set(), [load(ASSETS / "blockstates" / (src + ".json"))]
    while todo:
        node = todo.pop()
        for value in node.values() if isinstance(node, dict) else node:
            if isinstance(value, (dict, list)):
                todo.append(value)
            elif isinstance(value, str) and value.startswith(TEX_PREFIX) and value not in seen:
                seen.add(value)
                rest = value[len(TEX_PREFIX):]
                if texture_for(rest, line):
                    return False
                model = ASSETS / "models/block" / (rest + ".json")
                if model.exists() and rename_path(rest) != rest:  # a shared model is not copied, so its textures stay
                    todo.append(load(model))
    return True


def write_assets(machine):
    global force_frame, swap
    src, new, line = machine["src"], sid(machine["src"]), machine["line"]
    force_frame, swap = False, ()
    force_frame, swap = looks_the_same(src, line), SHEET_SWAP.get(src, ())
    write_json(ASSETS / "blockstates" / (new + ".json"), convert(load(ASSETS / "blockstates" / (src + ".json")), line))
    write_json(ASSETS / "models/item" / (new + ".json"), converted_model(ASSETS / "models/item" / (src + ".json"), line))
    # Whole directories and single files that Java refers to (partial models): copied even when no blockstate reaches them.
    for d in machine["dirs"]:
        for f in sorted((ASSETS / "models/block" / d).glob("*.json")):
            write_json(ASSETS / "models/block" / sid(d) / f.name, converted_model(f, line))
    for f in machine["files"]:
        write_json(ASSETS / "models/block" / (sid(f) + ".json"),
                   converted_model(ASSETS / "models/block" / (f + ".json"), line))


def write_controller(c):
    global force_frame, swap
    force_frame, swap = False, ()
    write_json(ASSETS / "blockstates" / (sid(c["src"]) + ".json"),
               convert(load(ASSETS / "blockstates" / (c["src"] + ".json")), "titanium"))


def write_loot(machine):
    new = sid(machine["src"])
    write_json(DATA / MOD / "loot_table/blocks" / (new + ".json"), {
        "type": "minecraft:block",
        "pools": [{
            "rolls": 1.0,
            "bonus_rolls": 0.0,
            "entries": [{"type": "minecraft:item", "name": "%s:%s" % (MOD, new)}],
            "conditions": [{"condition": "minecraft:survives_explosion"}],
        }],
        "random_sequence": "%s:blocks/%s" % (MOD, new),
    })


def write_recipe(machine):
    """The Compressed machine's recipe shape: its mechanism, four sheet blocks of the line's metal, and the Compressed
    machine itself where it had the base machine."""
    src = machine["src"]
    path, kind = find_recipe(src)
    old = load(path)
    if "ingredients" in old:  # shapeless (the Gas Cylinders): four of the Compressed item, the line's sheet block, the rest as before
        base = "%s:%s" % (MOD, src.replace("compressed_", "", 1))
        ingredients = []
        for ing in old["ingredients"]:
            if ing.get("item") == base:
                ing = {"item": "%s:%s" % (MOD, src)}
            elif ing.get("item") in OLD_SHEETS:
                ing = {"item": LINES[machine["line"]]["sheet"]}
            ingredients.append(ing)
        recipe = {k: v for k, v in old.items() if k not in ("ingredients", "result")}
        recipe.setdefault("category", "misc")
        recipe.update({"ingredients": ingredients, "result": {"count": 1, "id": "%s:%s" % (MOD, sid(src))}})
        write_json(DATA / MOD / "recipe" / kind / (sid(src) + ".json"), recipe)
        return
    key = dict(old["key"])
    pattern = list(old["pattern"])
    # the sheet block's letter is S in most recipes (B in the mechanical-crafting ones)
    letter = next(k for k, v in key.items() if v.get("item") in OLD_SHEETS)
    if letter != "S":
        assert "S" not in key, src
        key = {("S" if k == letter else k): v for k, v in key.items()}
        pattern = [row.replace(letter, "S") for row in pattern]
    # old: S = the Compressed line's sheet block, X (some recipes call it B) = the base machine, M (and anything else) =
    # the mechanism
    base = "%s:%s" % (MOD, src.replace("compressed_", "", 1))
    if "X" not in key and "".join(pattern).count(next(k for k, v in key.items() if v.get("item") == base)) > 1:
        # The Concrete Mixer and Glass Tank Furnace recipes use the base machine in four slots: four Compressed ones would be 16 base
        # machines, so the Supercompressed recipe is the plain frame (four sheet blocks, the mechanism, one Compressed machine)
        letter = next(k for k, v in key.items() if v.get("item") == base)
        others = [k for k in key if k not in ("S", letter)]
        assert len(others) == 1, src
        key = {"S": key["S"], others[0]: key[others[0]], letter: key[letter]}
        pattern = ["S%sS" % others[0], "S%sS" % letter]
    if "X" not in key:
        letter = next(k for k, v in key.items() if v.get("item") == base)
        key = {("X" if k == letter else k): v for k, v in key.items()}
        pattern = [row.replace(letter, "X") for row in pattern]
    key["S"] = {"item": LINES[machine["line"]]["sheet"]}
    key["X"] = {"item": "%s:%s" % (MOD, src)}
    if "".join(pattern).count("S") == 3 and len(pattern) == 3 and pattern[2][1] == "S" and pattern[2][0] == pattern[2][2] != "S":
        # the Workshop recipes' bottom row `RSR` (rivet, sheet, rivet) becomes `SRS`: four sheet blocks around the machine
        pattern[2] = "S" + pattern[2][0] + "S"
    elif "".join(pattern).count("S") == 3:
        # another recipe with three sheet blocks: the last repeated ingredient gives one slot to a sheet block
        flat = "".join(pattern)
        letter = next(c for c in reversed(flat) if c not in "SX " and flat.count(c) >= 2)
        row = max(i for i, r in enumerate(pattern) if letter in r)
        col = pattern[row].rindex(letter)
        pattern[row] = pattern[row][:col] + "S" + pattern[row][col + 1:]
    assert "".join(pattern).count("S") >= 4, src  # the Water Tower's recipe has six sheet blocks: all become the line's metal
    recipe = {k: v for k, v in old.items() if k not in ("pattern", "key", "result")}  # type, category, mechanical flags
    recipe.setdefault("category", "misc")
    recipe.update({"pattern": pattern, "key": key, "result": {"count": 1, "id": "%s:%s" % (MOD, sid(src))}})
    write_json(DATA / MOD / "recipe" / kind / (sid(src) + ".json"), recipe)


def write_tags():
    path = DATA / "minecraft/tags/block/mineable/pickaxe.json"
    data = load(path)
    for m in MACHINES:
        entry = "%s:%s" % (MOD, sid(m["src"]))
        if entry not in data["values"]:
            data["values"].append(entry)
    data["values"].sort()
    write_json(path, data)


def write_advancement():
    names = [sid(m["src"]) for m in MACHINES]
    write_json(DATA / MOD / "advancement/kinetic/supercompressed_machines.json", {
        "display": {
            "icon": {"id": "%s:%s" % (MOD, names[0])},
            "title": {"translate": "advancements.createevenmorerecipes.kinetic.supercompressed_machines.title"},
            "description": {"translate": "advancements.createevenmorerecipes.kinetic.supercompressed_machines.description"},
            "frame": "goal",
            "show_toast": True,
            "announce_to_chat": True,
            "hidden": False,
        },
        "parent": "%s:kinetic/compressed_machines" % MOD,
        "criteria": {n: {"trigger": "minecraft:inventory_changed",
                         "conditions": {"items": [{"items": "%s:%s" % (MOD, n)}]}} for n in sorted(names)},
        "requirements": [sorted(names)],
    })


def write_lang():
    lang = {
        "createevenmorerecipes.compression_tier.none": "Standard",
        "createevenmorerecipes.compression_tier.compressed": "Compressed",
        "createevenmorerecipes.compression_tier.supercompressed": "Supercompressed",
        "createevenmorerecipes.goggles.compression_tier": "Tier: %s",
        "advancements.createevenmorerecipes.kinetic.supercompressed_machines.title": "Supercompressed Processing",
        "advancements.createevenmorerecipes.kinetic.supercompressed_machines.description":
            "Craft any Supercompressed processing machine.",
    }
    for m in MACHINES:
        key = "block.%s.%s" % (MOD, sid(m["src"]))
        lang[key] = m["name"]
        lang[key + ".tooltip.summary"] = m["summary"]
        # JEI info page (compat/jei/SupercompressedInfo): the summary without its _emphasis_ marks, plus the shared upgrade facts
        lang["createevenmorerecipes.info.supercompressed." + sid(m["src"])] = m["summary"].replace("_", "") + " " + (
            "Craft it with the Compressed machine in the middle, four %s Sheet Blocks around it and the mechanism of the Compressed "
            "recipe. Against the Compressed machine it costs 4x the stress, holds 4x the fluid, has 2x the slots, works 1.5x faster "
            "and takes 2x the batch, wherever the machine has those; ranges, odds and recipes stay. Lubricating it costs 3x the oil."
            % METAL[m["line"]])
    for c in CONTROLLERS:
        lang["block.%s.%s" % (MOD, sid(c["src"]))] = c["name"]
    lang["item.%s.supercompressed_ultra_glue" % MOD] = "Supercompressed Ultra Glue"
    lang["createevenmorerecipes.info.supercompressed.supercompressed_ultra_glue"] = (
        "Super Glue with 5x the durability of an Ultra Glue (100 times Create's Super Glue): 9,900 uses. It works everywhere "
        "Super Glue does. Craft it with an Ultra Glue in the middle, four Titanium Sheet Blocks and four Slime Blocks.")
    subprocess.run([sys.executable, str(ROOT / "tools/lang_add.py"), "--after",
                    "block.createevenmorerecipes.compressed_crushing_wheel_controller", "-f", "-"],
                   input=json.dumps(lang), text=True, check=True, stdout=subprocess.DEVNULL)


def write_glue():
    """Supercompressed Ultra Glue (an item, not a machine): the Ultra Glue's texture with its purple turned to teal, the model,
    the upgrade recipe (Ultra Glue in the middle, four Titanium Sheet Blocks and four Slime Blocks) and the lang entries."""
    src = Image.open(ASSETS / "textures/item/ultra_glue.png").convert("RGBA")
    out = src.copy()
    px, dst = src.load(), out.load()
    for y in range(src.height):
        for x in range(src.width):
            r, g, b, a = px[x, y]
            h, sat, v = colorsys.rgb_to_hsv(r / 255, g / 255, b / 255)
            if a and sat >= 0.3 and 0.6 <= h <= 0.9:  # the purple glue
                nr, ng, nb = colorsys.hsv_to_rgb(h - 0.15, sat, v)
                dst[x, y] = (round(nr * 255), round(ng * 255), round(nb * 255), a)
    save_png(ASSETS / "textures/item/supercompressed_ultra_glue.png", out, optimize=True)
    write_json(ASSETS / "models/item/supercompressed_ultra_glue.json", {
        "parent": "minecraft:item/generated", "textures": {"layer0": MOD + ":item/supercompressed_ultra_glue"}})
    write_json(DATA / MOD / "recipe/crafting/supercompressed_ultra_glue.json", {
        "type": "minecraft:crafting_shaped", "category": "misc",
        "pattern": ["SAS", "AUA", "SAS"],
        "key": {"S": {"item": LINES["titanium"]["sheet"]}, "A": {"item": "minecraft:slime_block"},
                "U": {"item": MOD + ":ultra_glue"}},
        "result": {"count": 1, "id": MOD + ":supercompressed_ultra_glue"}})


def main():
    MACHINES.extend(auto_machines())
    for m in MACHINES:
        write_assets(m)
        write_loot(m)
        write_recipe(m)
    for c in CONTROLLERS:
        write_controller(c)
    write_glue()
    write_tags()
    write_advancement()
    write_lang()
    print("Supercompressed: %d machines, %d textures" % (len(MACHINES), sum(1 for v in written_textures.values() if v)))


if __name__ == "__main__":
    main()

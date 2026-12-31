"""Recipes, one line each: run tools/tables/gen_recipes.py after editing. No JSON files by hand: a deleted line takes its file along.

A line is (kind, name, inputs, result[, extra]). Specs ("4x minecraft:sand", "25% slag", "#gated/plates/steel", ("minecraft:water", 250)):
tables_common.py; a bare id or tag is ours. `inputs` and `result` are one spec or a list of them.
  Create kind    ("mixing", "wet_slag", ["2x slag", ("minecraft:water", 250)], ["wet_slag", "10% minecraft:flint"], {"heat": "heated"})
                 milling crushing mixing compacting pressing cutting filling emptying splashing haunting deploying item_application
                 sandpaper_polishing; any other bare kind is a type of ours (chem_mixing, a machine table type, ...)
  crafting       ("shaped", "name", (["AB", "BA"], {"A": "slag", "B": "#c:ingots/iron"}), "4x slag_bricks")
                 ("shapeless", "name", ["2x slag", "minecraft:clay_ball"], "slag_bricks"); "mechanical_crafting" is written like "shaped"
  cooking        ("smelting", "name", "raw_thing", "thing", {"xp": 0.35, "time": 200}); also blasting smoking campfire_cooking
  stonecutting   ("stonecutting", "name", "slag_bricks", "2x slag_brick_slab")
  both ways      ("pack", "slag", "slag", "slag_block")                    9 to 1 and 1 to 9
                 ("bottle", "syrup", ("syrup", 250), ("minecraft:glass_bottle", "syrup_bottle"))   Spout and Item Drain
  sequence       ("sequenced_assembly", "name", ("start_item", [("filling", ("minecraft:lava", 250)), ("deploying", "#gated/plates/steel"),
                 ("pressing",)]), "result", {"loops": 2, "via": "incomplete_thing"})
  extra          time (ticks), heat ("heated" | "superheated"), xp, "if": "modid" (only with that mod), "if_tag": "c:ingots/tin" (only when
                 the tag has items), "fields": {...} for any other JSON field of the type ("keep_held_item", "min_temperature", ...)

In bulk: a dict writes its recipes once per row, with {names} filled in anywhere (names, ids, tags, patterns, amounts):
  {"for": {"m": ["iron", "copper", "zinc"]}, "recipes": [
      ("pressing", "{m}_foil", "#c:plates/{m}", "2x {m}_foil"), ("mixing", "{m}_paste", ["{m}_dust", ("minecraft:water", 100)], "{m}_paste")]},
  "for": {"m": [...], "c": COLOURS} gives every combination; "for": [{"m": "iron", "mb": 90}, {"m": "zinc", "mb": 45}] only these rows
  (values that belong together; "{mb}" alone stays a number). COLOURS are the 16 dyes; WOODS has {wood} and {log} for the 11 vanilla woods.
  "skip": ["zinc_foil"] leaves single recipes out.

Files go to recipe/<kind>/table/<name>.json. The rules still hold: gates and "no infinite metal" in guide/rules.md (check_all looks).
"""

from recipe_lines import COLOURS, WOODS  # noqa: F401

RECIPES = [
    # the Compressed Steel chemistry machines (assets: tools/fluids/gen_compressed_fluids.py)
    {"for": {"id": ["steam_cracker", "hydrotreater", "prilling_tower"]}, "recipes": [
        ("shaped", "compressed_{id}", (["GMG", "SXS", "RSR"], {"G": "steel_gear", "M": "chemical_mechanism", "S": "steel_sheet_block",
                                                             "X": "{id}", "R": "steel_bolts"}), "compressed_{id}")]},
    # Away Factory (assets: tools/awayfactory/gen_away_factory.py)
    ("shaped", "factory_ledger", (["EPE", "SCS", "SBS"], {
        "E": "create:electron_tube", "P": "create:precision_mechanism", "S": "#c:plates/brass", "C": "create:brass_casing",
        "B": "minecraft:book"}), "factory_ledger"),
    ("shaped", "factory_input_dock", ([" E ", "SHS"], {
        "E": "create:electron_tube", "S": "#c:plates/brass", "H": "minecraft:hopper"}), "2x factory_input_dock"),
    ("shaped", "factory_output_dock", (["SHS", " E "], {
        "E": "create:electron_tube", "S": "#c:plates/brass", "H": "minecraft:hopper"}), "2x factory_output_dock"),
    ("shaped", "steel_factory_ledger", (["SPS", "TLT", "SCS"], {
        "P": "create:precision_mechanism", "T": "thermal_mechanism", "S": "#gated/plates/steel", "C": "steel_casing",
        "L": "factory_ledger"}), "steel_factory_ledger"),
    ("shaped", "titanium_factory_ledger", (["SPS", "TLT", "SCS"], {
        "P": "create:precision_mechanism", "T": "thermal_mechanism", "S": "#gated/plates/titanium", "C": "titanium_casing",
        "L": "steel_factory_ledger"}), "titanium_factory_ledger"),
    ("shaped", "factory_fluid_input_dock", ([" E ", "SHS"], {
        "E": "create:electron_tube", "S": "#c:plates/brass", "H": "create:fluid_pipe"}), "2x factory_fluid_input_dock"),
    ("shaped", "factory_fluid_output_dock", (["SHS", " E "], {
        "E": "create:electron_tube", "S": "#c:plates/brass", "H": "create:fluid_pipe"}), "2x factory_fluid_output_dock"),
    ("shaped", "factory_harvest_dock", (["SHS", " E "], {
        "E": "create:electron_tube", "S": "#c:plates/brass", "H": "minecraft:composter"}), "2x factory_harvest_dock"),
    ("shaped", "factory_survey_tool", ([" GE", " SG", "S  "], {
        "E": "create:electron_tube", "G": "#c:plates/brass", "S": "minecraft:stick"}), "factory_survey_tool"),
    # Industry V: scrap bales back to ingots (same 12 offcuts = 1 ingot rate as the loose offcuts)
    {"for": [{"m": "iron", "ingot": "minecraft:iron_ingot"}, {"m": "copper", "ingot": "minecraft:copper_ingot"},
             {"m": "gold", "ingot": "minecraft:gold_ingot"}, {"m": "brass", "ingot": "create:brass_ingot"},
             {"m": "cast_iron", "ingot": "cast_iron_ingot"}, {"m": "titanium", "ingot": "titanium_ingot"}], "recipes": [
        ("compacting", "{m}_bales", ["4x {m}_scrap_bale"], "3x {ingot}", {"heat": "heated"})]},
    # Fluid Expansion V: Quench Polymer goes further than the other quench media
    ("quench_tempering", "carbon_steel_ingot_polymer", ["blister_steel_bar", ("quench_polymer", 25)], "carbon_steel_ingot"),
    ("cryo_quenching", "hardened_steel_quench_polymer", ["red_hot_steel_sheet", ("quench_polymer", 50)], "hardened_steel_sheet"),
    # Small Parts chat 1: (1) wooden shafts and cogwheels (stripped logs PLUS iron nuggets, never wood alone)
    ("compacting", "shafts_from_logs", ["#c:stripped_logs", "#c:nuggets/iron"], "6x create:shaft"),
    ("compacting", "cogwheels_from_wood", ["4x create:shaft", "4x #minecraft:planks", "#c:nuggets/iron"], "10x create:cogwheel"),
    ("compacting", "large_cogwheels_from_wood", ["4x create:shaft", "8x #minecraft:planks", "#c:nuggets/iron"], "8x create:large_cogwheel"),
    # (2) andesite alloy from other stones and from molten metal
    {"for": {"s": ["diorite", "granite", "tuff", "cobbled_deepslate", "basalt", "blackstone"], "m": ["iron", "zinc"]}, "recipes": [
        ("mixing", "andesite_alloy_from_{s}_{m}", ["minecraft:{s}", "#c:nuggets/{m}"], "create:andesite_alloy", {"heat": "heated"})]},
    {"for": {"m": ["iron", "zinc"]}, "recipes": [
        ("mixing", "andesite_alloy_from_molten_{m}", ["8x minecraft:andesite", ("molten_{m}", 70)], "8x create:andesite_alloy", {"heat": "heated"})]},
    # (3) electron tubes in the Glassworks and the Vacuum Sealer
    ("glassblowing", "electron_tube", ["minecraft:glass", "2x create:polished_rose_quartz", ("molten_iron", 90)], "2x create:electron_tube", {"heat": "heated", "time": 100}),
    ("vacuum_sealing", "electron_tube", ["minecraft:glass_pane", "create:polished_rose_quartz", "#c:plates/iron", "copper_wire"], "2x create:electron_tube", {"time": 60}),
    # (4) more rose quartz to feed them
    ("mixing", "rose_quartz_batch", ["2x #c:gems/quartz", "12x #c:dusts/redstone"], "3x create:rose_quartz", {"heat": "heated"}),
    ("mixing", "rose_quartz_from_molten", [("molten_quartz", 125), "12x #c:dusts/redstone"], "3x create:rose_quartz", {"heat": "heated"}),
    ("compacting", "rose_quartz_from_blocks", ["minecraft:quartz_block", "3x minecraft:redstone_block"], "5x create:rose_quartz", {"heat": "heated"}),
    # (5) belt connectors and super glue
    ("shaped", "belt_connector_from_rubber", (["RRR", "RRR"], {"R": "rubber"}), "4x create:belt_connector"),
    ("shaped", "belt_connector_from_leather", (["LLL", "LLL"], {"L": "minecraft:leather"}), "3x create:belt_connector"),
    ("shaped", "belt_connector_from_hemp_cloth", (["HHH", "HHH"], {"H": "hemp_cloth"}), "3x create:belt_connector"),
    ("filling", "super_glue_from_hide_glue", ["#c:plates/iron", ("hide_glue", 250)], "create:super_glue"),
    ("mixing", "super_glue_from_pine_pitch", ["#c:plates/iron", "#c:nuggets/iron", ("pine_pitch", 250)], "create:super_glue", {"heat": "heated"}),
    # (7) sheets cast from molten metal (the Casting Conveyor's Slag Mold), brass pressed from molten copper and zinc
    {"for": [{"m": "iron", "sheet": "create:iron_sheet"}, {"m": "copper", "sheet": "create:copper_sheet"},
             {"m": "gold", "sheet": "create:golden_sheet"}], "recipes": [
        ("conveyor_casting", "{m}_sheet", ["sheet_mold", ("molten_{m}", 90)], ["{sheet}", "sheet_mold"], {"time": 40})]},
    ("compacting", "brass_sheets_from_molten", [("molten_copper", 90), ("molten_zinc", 90)], "2x create:brass_sheet", {"heat": "heated"}),
    # (8) bulk Mechanical Crafting
    ("mechanical_crafting", "bulk_shafts", (["A", "A", "A", "A", "A", "A", "A", "A"], {"A": "create:andesite_alloy"}), "40x create:shaft"),
    ("mechanical_crafting", "bulk_cogwheels", (["SPSP", "PSPS", "SPSP", "PSPS"], {"S": "create:shaft", "P": "#minecraft:planks"}), "10x create:cogwheel"),
    ("mechanical_crafting", "bulk_large_cogwheels", (["CPCP", "PCPC"], {"C": "create:cogwheel", "P": "#minecraft:planks"}), "5x create:large_cogwheel"),
    ("mechanical_crafting", "bulk_electron_tubes", (["QQQQ", "NNNN", "QQQQ", "NNNN"], {"Q": "create:polished_rose_quartz", "N": "#c:plates/iron"}), "10x create:electron_tube"),
    # Dread trials: only things an ominous trial gives
    ("shapeless", "bottle_of_dread", ["minecraft:ominous_bottle", "minecraft:ominous_trial_key"], "bottle_of_dread"),
    # Dread trials chat 3: Dreadite tools and the Dread Ward
    ("shaped", "dreadite_sword", (["D", "D", "S"], {"D": "#createevenmorerecipes:gated/ingots/dreadite", "S": "minecraft:stick"}), "dreadite_sword"),
    ("shaped", "dreadite_pickaxe", (["DDD", " S ", " S "], {"D": "#createevenmorerecipes:gated/ingots/dreadite", "S": "minecraft:stick"}), "dreadite_pickaxe"),
    ("shaped", "dreadite_axe", (["DD", "DS", " S"], {"D": "#createevenmorerecipes:gated/ingots/dreadite", "S": "minecraft:stick"}), "dreadite_axe"),
    ("shaped", "dreadite_shovel", (["D", "S", "S"], {"D": "#createevenmorerecipes:gated/ingots/dreadite", "S": "minecraft:stick"}), "dreadite_shovel"),
    ("shaped", "dreadite_hoe", (["DD", " S", " S"], {"D": "#createevenmorerecipes:gated/ingots/dreadite", "S": "minecraft:stick"}), "dreadite_hoe"),
    ("shapeless", "dread_ward", ["#createevenmorerecipes:gated/nuggets/dreadite", "minecraft:amethyst_shard", "minecraft:golden_carrot"], "2x dread_ward"),
    # Bad Omen chat 1: the omen line. No recipe turns a bottle back into extract (no loops); levels II-V are Centrifuge (Thermal) work
    ("mixing", "omen_extract", ["4x gloom_pulp", ("minecraft:water", 500), "omen_focus"], [("omen_extract", 250), "95% omen_focus"], {"heat": "heated"}),
    ("centrifuging", "dark_omen_extract", ("omen_extract", 400), ("dark_omen_extract", 250), {"time": 300}),
    ("centrifuging", "deep_omen_extract", ("dark_omen_extract", 400), ("deep_omen_extract", 250), {"time": 300}),
    ("centrifuging", "grim_omen_extract", ("deep_omen_extract", 400), ("grim_omen_extract", 250), {"time": 300}),
    ("centrifuging", "dire_omen_extract", ("grim_omen_extract", 400), ("dire_omen_extract", 250), {"time": 300}),
    ("mixing", "deep_omen_extract_from_essence", [("omen_extract", 250), "2x omen_essence", "tempered_omen_focus"],
     [("deep_omen_extract", 250), "95% tempered_omen_focus"], {"heat": "heated"}),
    ("mixing", "dire_omen_extract_from_essence", [("deep_omen_extract", 250), "4x omen_essence", "tempered_omen_focus"],
     [("dire_omen_extract", 250), "95% tempered_omen_focus"], {"heat": "heated"}),
    ("filling", "ominous_bottle_1", ["minecraft:glass_bottle", ("omen_extract", 250)], "minecraft:ominous_bottle",
     {"fields": {"results": [{"id": "minecraft:ominous_bottle", "components": {"minecraft:ominous_bottle_amplifier": 0}}]}}),
    ("filling", "ominous_bottle_2", ["minecraft:glass_bottle", ("dark_omen_extract", 250)], "minecraft:ominous_bottle",
     {"fields": {"results": [{"id": "minecraft:ominous_bottle", "components": {"minecraft:ominous_bottle_amplifier": 1}}]}}),
    ("filling", "ominous_bottle_3", ["minecraft:glass_bottle", ("deep_omen_extract", 250)], "minecraft:ominous_bottle",
     {"fields": {"results": [{"id": "minecraft:ominous_bottle", "components": {"minecraft:ominous_bottle_amplifier": 2}}]}}),
    ("filling", "ominous_bottle_4", ["minecraft:glass_bottle", ("grim_omen_extract", 250)], "minecraft:ominous_bottle",
     {"fields": {"results": [{"id": "minecraft:ominous_bottle", "components": {"minecraft:ominous_bottle_amplifier": 3}}]}}),
    ("filling", "ominous_bottle_5", ["minecraft:glass_bottle", ("dire_omen_extract", 250)], "minecraft:ominous_bottle",
     {"fields": {"results": [{"id": "minecraft:ominous_bottle", "components": {"minecraft:ominous_bottle_amplifier": 4}}]}}),
]

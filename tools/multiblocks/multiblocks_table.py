"""New Grand Multiblocks, one entry each; run tools/multiblocks/gen_multiblocks.py after editing. The structures from before this table
stay in that script and in MultiblockDef.java.

One entry gives the MultiblockDef constant, the controller and (if new) the shell block with art, loot, tags and crafting, the
grand_multiblock recipes, the texts, the tier advancement's item list, and through the shared code JEI and Ponder.

An entry is a dict:
  id, name     "boiler_shop", "Boiler Shop"
  tier         frontier cast_iron steel titanium carbon_steel blazesteel cryosteel
  size         (width, height, depth), odd width; hollow shell, controller in the middle of the front's bottom row
  wall         a wall block id, or a new one: {"id": "boiler_shop_casing", "base": RGB, "dark": RGB,
               "style": brick slat rib rivet panel truss glass, "craft": (pattern, key[, count 4])}   (glass needs Java by hand)
  time         ticks per run
  summary      what it does, one or two sentences (size and shell are added)
  recipes      [(name, inputs, results[, {"time": ticks, "heat": "heated"}])]   specs: tools/tables/tables_common.py
               or ("copy", "washing/x", name, factor): a single machine's recipe in bulk at the same ratios
Optional:
  stress       SU per RPM; given = it needs a Kinetic Port
  heat         True: needs heat below
  cold         ColdLevel constant, e.g. "ABSOLUTE"
  walls        least number of plain walls in the shell (default half of the shell)
  mechanism    of the controller, default thermal_mechanism (frontier: always the Andesite Mechanism)

Example:
  {"id": "boiler_shop", "name": "Boiler Shop", "tier": "steel", "size": (5, 4, 5), "time": 160, "stress": 24,
   "wall": {"id": "boiler_shop_casing", "base": (120, 124, 130), "dark": (70, 74, 80), "style": "rivet",
            "craft": (["SB", "BS"], {"S": "#gated/plates/steel", "B": "minecraft:bricks"})},
   "summary": "Rolls and rivets boiler plate in bulk.",
   "recipes": [("copy", "plate_rolling/machines/boiler_plate", "boiler_plate_bulk", 4)]},
"""

NEW_MULTIBLOCKS = [
    {"id": "petroleum_complex", "name": "Petroleum Complex", "tier": "steel", "size": (5, 6, 5), "time": 200, "stress": 32,
     "heat": True,
     "wall": {"id": "petroleum_complex_casing", "base": (108, 112, 104), "dark": (58, 60, 54), "style": "rib",
              "craft": (["SP", "PS"], {"S": "#gated/plates/steel", "P": "create:fluid_pipe"})},
     "mechanism": "chemical_mechanism",
     "summary": "Takes four cuts out of crude oil at once. Blended Crude from a Crude Assay Lab yields more.",
     "recipes": [("crude_cuts", [("crude_oil", 1000)],
                  [("gasoline", 250), ("kerosene", 200), ("diesel", 350), ("fuel_oil", 200), "25% paraffin_wax"],
                  {"heat": "heated"}),
                 ("blended_cuts", [("blended_crude", 1000)],
                  [("gasoline", 300), ("kerosene", 230), ("diesel", 400), ("fuel_oil", 220), "25% paraffin_wax"],
                  {"heat": "heated"})]},
    {"id": "grand_screening_plant", "name": "Grand Screening Plant", "tier": "titanium", "size": (5, 4, 5), "time": 160, "stress": 32,
     "wall": {"id": "screening_plant_casing", "base": (150, 154, 168), "dark": (86, 90, 104), "style": "slat",
              "craft": (["SB", "BS"], {"S": "titanium_screen_panel", "B": "#gated/plates/titanium"})},
     "summary": "Breaks, screens and washes aggregate eight at a time. No mesh, and no metal.",
     "recipes": [("break_stone_bulk", ["9x minecraft:cobblestone"], ["9x minecraft:gravel", "minecraft:flint"]),
                 ("mix_spoil_bulk", ["2x minecraft:dirt", "2x minecraft:gravel", "2x minecraft:sand", "2x minecraft:clay_ball"], ["8x mixed_spoil"]),
                 ("screen_spoil_bulk", ["8x mixed_spoil"], ["2x minecraft:gravel", "2x minecraft:sand", "2x minecraft:dirt", "2x minecraft:clay_ball"]),
                 ("wash_sand_bulk", ["8x minecraft:sand", ("minecraft:water", 800)], ["3x river_silt", "2x minecraft:clay_ball"]),
                 ("wash_gravel_bulk", ["8x minecraft:gravel", ("minecraft:water", 800)], ["3x minecraft:flint", "2x minecraft:sand"]),
                 ("wash_tailings_bulk", ["9x gravel_tailings", ("minecraft:water", 500)], ["2x river_silt", "minecraft:sand"])]},
    {"id": "grand_alloy_works", "name": "Grand Alloy Works", "tier": "steel", "size": (5, 4, 5), "time": 240, "stress": 32, "heat": True,
     "wall": {"id": "alloy_works_casing", "base": (128, 120, 112), "dark": (72, 66, 62), "style": "rivet",
              "craft": (["SB", "BS"], {"S": "#gated/plates/steel", "B": "minecraft:bricks"})},
     "summary": "Alloys and anneals the side-grade steels and irons in bulk, at the same ratios.",
     "recipes": [
        ("copy", "annealing/armour_plate", "armour_plate_bulk", 4),
        ("copy", "annealing/electrical_lamination", "electrical_lamination_bulk", 4),
        ("copy", "annealing/polished_stainless_sheet", "polished_stainless_sheet_bulk", 4),
        ("copy", "annealing/silal_grate_bar", "silal_grate_bar_bulk", 4),
        ("copy", "annealing/weathering_cladding_sheet", "weathering_cladding_sheet_bulk", 4),
        ("copy", "annealing/white_iron_grinding_ball", "white_iron_grinding_ball_bulk", 4),
        ("copy", "alloying/stainless_steel_ingot", "stainless_steel_bulk", 2),
        ("copy", "alloying/electrical_steel_ingot", "electrical_steel_bulk", 2),
        ("copy", "alloying/weathering_steel_ingot", "weathering_steel_bulk", 2),
        ("copy", "alloying/armour_steel_ingot", "armour_steel_bulk", 2),
        ("copy", "alloying/white_iron_ingot", "white_iron_bulk", 2),
        ("copy", "alloying/silal_ingot", "silal_bulk", 2),
     ]},
    {"id": "boiler_shop", "name": "Boiler Shop", "tier": "steel", "size": (5, 4, 5), "time": 160, "stress": 24,
     "wall": {"id": "boiler_shop_casing", "base": (120, 124, 130), "dark": (70, 74, 80), "style": "rivet",
              "craft": (["SB", "BS"], {"S": "#gated/plates/steel", "B": "minecraft:bricks"})},
     "summary": "Rolls and rivets boiler work in bulk, and builds Steel Fluid Tanks with one Thermal Mechanism for seven.",
     "recipes": [("boiler_rivets_bulk", ["4x #gated/rods/steel"], ["20x steel_rivets"]),
                 ("boiler_shells_bulk", ["4x steel_curved_plate", "4x steel_rivets"], ["2x boiler_shell"]),
                 ("boiler_ends_bulk", ["8x #gated/plates/steel"], ["5x steel_dished_end"]),
                 ("boiler_drums_bulk", ["2x boiler_shell", "4x steel_dished_end", "3x steel_rivets"], ["2x boiler_drum"]),
                 ("boiler_tanks_bulk", ["7x cast_iron_fluid_tank", "boiler_drum", "thermal_mechanism"], ["7x steel_fluid_tank"])]},
    {'id': 'restaurant_kitchen', 'name': 'Restaurant Kitchen', 'tier': 'cast_iron', 'size': (5, 4, 5), 'time': 200, 'stress': 16, 'heat': True, 'wall': {'id': 'restaurant_kitchen_casing', 'base': (208, 210, 214), 'dark': (130, 134, 142), 'style': 'panel', 'craft': (['SB', 'BS'], {'S': '#createevenmorerecipes:gated/plates/cast_iron', 'B': 'terracotta_kitchen_tile'})}, 'summary': 'Cooks dishes from the kitchen stations in bulk, at the same ratios.', 'recipes': [('rotisserie_chicken_bulk', ['4x marinated_chicken', '4x paprika'], ['4x rotisserie_chicken'], {'heat': 'heated'}), ('yakitori_bulk', ['3x chicken_strips', '3x soy_sauce', '3x minecraft:stick'], ['6x yakitori'], {'heat': 'heated'}), ('risotto_bulk', ['3x rice', '3x cheese', '3x butter', ('bone_stock', 750)], ['3x risotto'], {'heat': 'heated'}), ('boeuf_bourguignon_bulk', ['2x minecraft:beef', '2x minecraft:brown_mushroom', '2x onion', '2x grapes', ('bone_stock', 500)], ['2x boeuf_bourguignon'], {'heat': 'heated'}), ('potato_gratin_bulk', ['2x minecraft:potato', '2x cheese', '2x garlic', '2x minecraft:bowl', ('minecraft:milk', 500)], ['2x potato_gratin'], {'heat': 'heated'}), ('tonkotsu_ramen_bulk', ['2x minecraft:bowl', '2x ramen_noodles', '2x minecraft:cooked_porkchop', '2x #c:eggs', ('bone_stock', 500)], ['2x tonkotsu_ramen'], {'heat': 'heated'}), ('beef_pho_bulk', ['2x minecraft:bowl', '2x rice_noodles', '2x beef_strips', '2x basil', ('bone_stock', 500)], ['2x beef_pho'], {'heat': 'heated'}), ('sous_vide_steak_bulk', ['3x minecraft:beef', '3x rosemary', '3x butter', ('minecraft:water', 750)], ['3x sous_vide_steak'], {'heat': 'heated'}), ('mac_and_cheese_bulk', ['2x raw_pasta', '2x cheese', '2x butter', '2x minecraft:bowl', ('minecraft:milk', 500)], ['2x mac_and_cheese'], {'heat': 'heated'})]},
    # Fluid Expansion V chat 5: finale
    {"id": "municipal_waterworks", "name": "Municipal Waterworks", "tier": "steel", "size": (5, 4, 7), "time": 200, "stress": 24,
     "mechanism": "chemical_mechanism",
     "wall": {"id": "waterworks_casing", "base": (90, 140, 165), "dark": (50, 85, 105), "style": "rivet",
              "craft": (["SB", "BS"], {"S": "#gated/plates/steel", "B": "minecraft:bricks"})},
     "summary": "Treats a town's water in bulk: silt water, greywater, sewage and brackish water in, clean water out.",
     "recipes": [("copy", "flocculating/machines/silt_water", "silt_water_bulk", 4),
                 ("copy", "flocculating/machines/greywater", "greywater_bulk", 4),
                 ("copy", "flocculating/machines/sewage", "sewage_bulk", 4),
                 ("copy", "flocculating/machines/brackish_water", "brackish_water_bulk", 4),
                 ("potable", [("soft_water", 4000)], [("potable_water", 4000)], {"time": 200})]},
    # Industry V chat 4
    {"id": "composite_works", "name": "Composite Works", "tier": "carbon_steel", "size": (5, 4, 5), "time": 240, "stress": 32, "heat": True,
     "wall": {"id": "composite_works_casing", "base": (60, 64, 76), "dark": (30, 32, 40), "style": "panel",
              "craft": (["SB", "BS"], {"S": "#gated/plates/carbon_steel", "B": "minecraft:bricks"})},
     "summary": "Spins, bakes, winds and cures carbon composites in bulk, at the same ratios.",
     "recipes": [
                 ("copy", "wet_spinning/machines/precursor_fibre", "precursor_fibre_bulk", 4),
                 ("copy", "carbonising/machines/carbon_tow", "carbon_tow_bulk", 2),
                 ("copy", "carbonising/machines/carbon_tow_argon", "carbon_tow_argon_bulk", 2),
                 ("copy", "filament_winding/machines/tube_winding", "tube_winding_bulk", 2),
                 ("copy", "curing/machines/composite_sheet", "composite_sheet_bulk", 4),
                 ("copy", "curing/machines/tank_shell", "tank_shell_bulk", 4),
                 ("copy", "curing/machines/tube", "tube_bulk", 4)]},
]

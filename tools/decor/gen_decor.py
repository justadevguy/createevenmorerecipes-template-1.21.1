#!/usr/bin/env python3
"""Simple decor blocks from one line each. Add a line to BLOCKS, run, done.

    python3 tools/decor/gen_decor.py

Writes per block: blockstate, block and item models, loot table, stonecutting recipe, tags (mineable, and stairs / slabs /
walls), the lang name, a recoloured texture if asked for, and the registration in decor/GeneratedDecor.java (creative tab
included). Deleting or renaming a line removes what it wrote (tracked in tools/decor/manifest.json).

A line is (id, shape, source, texture, name[, options]):
  shape    cube | pillar | stairs | slab | wall | fence | gate | bars, or a family from one line:
           "partial" (or "set", the same): the cube with its _slab, _stairs and _wall
           "full": a whole family like Create's Scorchia, 19 blocks (below)
           a stock shape of shapes.py: catwalk railing pipe flanged_pipe chimney chimney_cap drainpipe gutter lamp wall_lamp
           porthole barrels cylinders plinth statue table; or "boxes" with the options "boxes" and "turns" (format in shapes.py)
  source   the stonecutter input: "minecraft:andesite", "create:..." or one of our block ids
  texture  "namespace:block/x" reuses a texture; "namespace:block/x@#rrggbb" writes a recoloured copy of a vanilla or
           Create one to textures/block/decor/. A pillar takes "side|end", a stock shape
           "main|second" (lamp: "light|metal", porthole: "frame|glass"), each written either way.
  options  {"like": "OAK_PLANKS", "tool": "axe"}: the vanilla Blocks constant whose properties are copied (default
           ANDESITE) and the mineable tag (default pickaxe)
           {"craft": (pattern, key[, count])}: a crafting recipe instead of stonecutting (`source` is then None)
           {"found": True}: no recipe at all (`source` is then None): loot gives it
           {"light": 15}, {"smoke": True} (smokes with air above), {"render": "cutout" | "translucent"} for see-through textures:
           these three for stock shapes and "boxes" only (bars are cutout by themselves)
           {"blink": 20}: the first texture (a lamp's light) flashes, 20 ticks on and 20 off; {"blink": [4, 4, 4, 30]} on, off, on, off
           for a double flash. Stock shapes and "boxes"; the block's "light" stays on.

"full": the id and name are the material ("cocoa", "Cocoa") and the texture is a Create stone type, recoloured if you like:
"scorchia@#7a5c48" (just "#7a5c48" means scorchia), "limestone", "andesite@#6b7280+rivets". Stone types: asurine crimsite
limestone ochrum scorchia scoria veridium andesite calcite deepslate diorite dripstone granite tuff. It makes, as Create does:
  X, layered_X, X_pillar                                    one block each (X itself has no slab, stairs or wall)
  polished_cut_X, cut_X, cut_X_bricks, small_X_bricks       each with slab, stairs and wall (cut_X_brick_slab, ...)
`source` (or "craft") makes X; X is stonecut into the six other full blocks, and each of those into its slab, stairs and wall.

Patterns: any texture may end in "+name" or "+name:#rrggbb" (more than one is fine), with or without "@#...":
rivets hazard stripes bands band frame grid checker slats tread dots chevron (patterns.py), e.g.
  "minecraft:block/iron_block@#8a9098+rivets:#c8c8d0"   "minecraft:block/yellow_concrete+hazard:#202020"

Example:
  ("slate_column", "pillar", "minecraft:andesite",
   "minecraft:block/quartz_pillar@#6b7280|minecraft:block/quartz_pillar_top@#6b7280", "Slate Column"),
  ("slate_tile", "partial", "minecraft:andesite", "minecraft:block/stone@#6b7280", "Slate Tile"),
  ("cocoa", "full", "minecraft:andesite", "scorchia@#7a5c48", "Cocoa"),
  ("steel_railing", "railing", "steel_plating", "minecraft:block/iron_block@#80868f|minecraft:block/iron_block@#c8a03c", "Steel Railing"),
  ("slate_column_slab", "slab", "slate_column", "createevenmorerecipes:block/decor/slate_column_end", "Slate Column Slab"),
"""

import json
import sys
from pathlib import Path

TOOLS = Path(__file__).resolve().parent.parent
sys.path[:0] = [str(TOOLS), str(TOOLS / "fluids"), str(TOOLS / "workshop"), str(TOOLS / "tables"),
                str(TOOLS / "decor")]
import lang_add  # noqa: E402
import patterns  # noqa: E402
import tag_add  # noqa: E402
import workshop_common as wc  # noqa: E402
from PIL import Image  # noqa: E402
from shapes import SHAPES as BOXES  # noqa: E402
from tables_common import g, one  # noqa: E402
from decor_common import ASSETS, DATA, MOD, ROOT, cutting, item_model, loot, write_json  # noqa: E402

BLOCKS = [
    ("ocean_sand", "cube", None, "minecraft:block/sand@#b8b49a", "Ocean Sand",
     {"craft": (["SK", "KS"], {"S": "minecraft:sand", "K": "minecraft:kelp"}, 4), "tool": "shovel", "like": "SAND"}),
    ("shell_bricks", "cube", None, "minecraft:block/stone_bricks@#e2bfa4", "Shell Bricks",
     {"craft": (["SS", "SS"], {"S": "createevenmorerecipes:scallop_shell"}, 4)}),
    ("mother_of_pearl", "cube", None, "minecraft:block/quartz_block_side@#d8d4ee", "Mother of Pearl",
     {"craft": (["SS", "SS"], {"S": "createevenmorerecipes:conch_shell"}, 4)}),
    ("shell_bricks_slab", "slab", "shell_bricks", "createevenmorerecipes:block/decor/shell_bricks", "Shell Brick Slab"),
    ("shell_bricks_stairs", "stairs", "shell_bricks", "createevenmorerecipes:block/decor/shell_bricks", "Shell Brick Stairs"),
    ("shell_bricks_wall", "wall", "shell_bricks", "createevenmorerecipes:block/decor/shell_bricks", "Shell Brick Wall"),
    ("mother_of_pearl_slab", "slab", "mother_of_pearl", "createevenmorerecipes:block/decor/mother_of_pearl", "Mother of Pearl Slab"),
    ("mother_of_pearl_stairs", "stairs", "mother_of_pearl", "createevenmorerecipes:block/decor/mother_of_pearl", "Mother of Pearl Stairs"),
    ("mother_of_pearl_wall", "wall", "mother_of_pearl", "createevenmorerecipes:block/decor/mother_of_pearl", "Mother of Pearl Wall"),
    ("pearl_lamp", "lamp", None, "minecraft:block/quartz_block_side@#f0ecf8|minecraft:block/iron_block@#c8a03c", "Pearl Lamp",
     {"craft": ([" P ", "IGI"], {"P": "createevenmorerecipes:pearl", "G": "minecraft:glowstone", "I": "minecraft:iron_nugget"}, 1), "light": 15}),
    ("fish_skeleton_display", "boxes", None, "minecraft:block/bone_block_side@#e0d6bc|minecraft:block/smooth_stone@#8c8880", "Fish Skeleton Display",
     {"craft": (["F F", " B ", "SSS"], {"F": "trilobite_fossil", "B": "minecraft:bone_block", "S": "minecraft:smooth_stone_slab"}), "turns": "facing",
      "boxes": [((1, 0, 4), (15, 2, 12), 1), ((3, 2, 7), (4, 6, 9), 1), ((12, 2, 7), (13, 6, 9), 1), ((2, 7, 7), (14, 8, 9), 0), ((1, 5, 7), (4, 10, 9), 0), ((6, 4, 7), (7, 11, 9), 0), ((8, 4, 7), (9, 11, 9), 0), ((10, 4, 7), (11, 11, 9), 0), ((13, 5, 7), (15, 6, 9), 0), ((13, 9, 7), (15, 10, 9), 0)]}),
    ("raptor_skeleton_display", "boxes", None, "minecraft:block/bone_block_side@#e0d6bc|minecraft:block/smooth_stone@#8c8880", "Raptor Skeleton Display",
     {"craft": (["F F", " B ", "SSS"], {"F": "raptor_bone", "B": "minecraft:bone_block", "S": "minecraft:smooth_stone_slab"}), "turns": "facing",
      "boxes": [((1, 0, 3), (15, 2, 13), 1), ((5, 2, 6), (7, 7, 8), 0), ((9, 2, 8), (11, 7, 10), 0), ((4, 7, 6), (12, 9, 10), 0), ((10, 9, 7), (12, 12, 9), 0), ((11, 12, 6), (15, 15, 10), 0), ((1, 8, 7), (4, 9, 9), 0), ((0, 9, 7), (2, 10, 9), 0), ((6, 5, 6), (7, 7, 10), 0), ((8, 5, 6), (9, 7, 10), 0)]}),
    ("depot_floor", "set", "minecraft:andesite", "minecraft:block/smooth_stone@#8a8f7c", "Depot Floor"),
    ("hazard_paving", "set", "minecraft:andesite", "minecraft:block/yellow_concrete_powder@#d8b02c", "Hazard Paving"),
    ("loading_dock_railing", "railing", "create:andesite_alloy", "minecraft:block/iron_block@#6a6f78|minecraft:block/iron_block@#d8b02c", "Loading Dock Railing"),
    ("depot_lamp", "lamp", "create:andesite_alloy", "minecraft:block/glowstone@#f4e2a0|minecraft:block/iron_block@#4a5058", "Depot Lamp", {"light": 15}),
    ("parcel_stack", "barrels", "minecraft:oak_planks", "minecraft:block/barrel_side@#c49a64|minecraft:block/barrel_top@#c49a64", "Parcel Stack", {"tool": "axe", "like": "OAK_PLANKS"}),
    ("shipping_crate_decor", "cube", "minecraft:oak_planks", "minecraft:block/barrel_top@#a8743c", "Shipping Crate", {"tool": "axe", "like": "OAK_PLANKS"}),
    ("voucher_coin_stacks", "cylinders", None, "minecraft:block/gold_block@#f0d070|minecraft:block/gold_block@#c09040", "Voucher Coin Stacks",
     {"craft": (["V", "S"], {"V": "createevenmorerecipes:freight_voucher", "S": "minecraft:smooth_stone_slab"})}),
    ("voucher_trophy", "statue", None, "minecraft:block/gold_block|minecraft:block/polished_blackstone", "Voucher Trophy",
     {"craft": (["VVV", "VSV", "PPP"], {"V": "createevenmorerecipes:freight_voucher", "S": "minecraft:gold_block", "P": "minecraft:polished_blackstone"})}),
    ("company_plaque", "plinth", None, "minecraft:block/gold_block@#d8b060|minecraft:block/polished_andesite", "Company Plaque",
     {"craft": (["V", "P"], {"V": "createevenmorerecipes:freight_voucher", "P": "minecraft:polished_andesite"})}),
    # Fluid Expansion V: crystals
    ("halite_block", "set", None, "minecraft:block/quartz_block_side@#e6f0fc", "Halite Block", {"craft": (["CC", "CC"], {"C": "createevenmorerecipes:halite_crystal"})}),
    ("rose_salt_block", "set", None, "minecraft:block/quartz_block_side@#e8948c", "Rose Salt Block", {"craft": (["CC", "CC"], {"C": "createevenmorerecipes:rose_salt_crystal"})}),
    ("epsom_salt_block", "set", None, "minecraft:block/calcite", "Epsom Salt Block", {"craft": (["CC", "CC"], {"C": "createevenmorerecipes:epsom_salt"})}),
    ("halite_lamp", "lamp", None, "minecraft:block/quartz_block_side@#f4f8ff|minecraft:block/iron_block@#8a9099", "Halite Lamp", {"craft": (["C", "T"], {"C": "createevenmorerecipes:halite_crystal", "T": "minecraft:torch"}), "light": 15}),
    ("rose_salt_lamp", "lamp", None, "minecraft:block/quartz_block_side@#ffb0a0|minecraft:block/iron_block@#8a9099", "Rose Salt Lamp", {"craft": (["C", "T"], {"C": "createevenmorerecipes:rose_salt_crystal", "T": "minecraft:torch"}), "light": 14}),
    ("mixed_spoil", "cube", None, "minecraft:block/coarse_dirt@#8a7c66", "Mixed Spoil",
     {"craft": (["DG", "SC"], {"D": "minecraft:dirt", "G": "minecraft:gravel", "S": "minecraft:sand", "C": "minecraft:clay_ball"}, 4),
      "tool": "shovel", "like": "GRAVEL"}),
    ("tatami_mat_block", "cube", "minecraft:hay_block", "minecraft:block/hay_block_top@#b9c27a", "Tatami Mat", {"tool": "hoe", "like": "HAY_BLOCK"}),
    ("riveted_armour_plate", "set", "createevenmorerecipes:armour_steel_plating", "minecraft:block/iron_block@#6f7a64", "Riveted Armour Plate"),
    ("blast_tile", "set", "createevenmorerecipes:armour_steel_plating", "minecraft:block/deepslate_tiles@#7c8770", "Blast Tile"),
    ("brushed_stainless_panel", "cube", "createevenmorerecipes:stainless_steel_plating", "createevenmorerecipes:block/steel_variants/brushed_stainless", "Brushed Stainless Panel"),
    ("brushed_stainless_panel_slab", "slab", "brushed_stainless_panel", "createevenmorerecipes:block/steel_variants/brushed_stainless", "Brushed Stainless Panel Slab"),
    ("brushed_stainless_panel_stairs", "stairs", "brushed_stainless_panel", "createevenmorerecipes:block/steel_variants/brushed_stainless", "Brushed Stainless Panel Stairs"),
    ("brushed_stainless_panel_wall", "wall", "brushed_stainless_panel", "createevenmorerecipes:block/steel_variants/brushed_stainless", "Brushed Stainless Panel Wall"),
    ("mirror_stainless_panel", "cube", "createevenmorerecipes:stainless_steel_plating", "createevenmorerecipes:block/steel_variants/mirror_stainless", "Mirror Stainless Panel"),
    ("mirror_stainless_panel_slab", "slab", "mirror_stainless_panel", "createevenmorerecipes:block/steel_variants/mirror_stainless", "Mirror Stainless Panel Slab"),
    ("mirror_stainless_panel_stairs", "stairs", "mirror_stainless_panel", "createevenmorerecipes:block/steel_variants/mirror_stainless", "Mirror Stainless Panel Stairs"),
    ("mirror_stainless_panel_wall", "wall", "mirror_stainless_panel", "createevenmorerecipes:block/steel_variants/mirror_stainless", "Mirror Stainless Panel Wall"),
    ("corrugated_weathering_facade", "cube", "createevenmorerecipes:weathering_steel_plating", "createevenmorerecipes:block/steel_variants/corrugated_facade", "Corrugated Weathering Facade"),
    ("corrugated_weathering_facade_slab", "slab", "corrugated_weathering_facade", "createevenmorerecipes:block/steel_variants/corrugated_facade", "Corrugated Weathering Facade Slab"),
    ("corrugated_weathering_facade_stairs", "stairs", "corrugated_weathering_facade", "createevenmorerecipes:block/steel_variants/corrugated_facade", "Corrugated Weathering Facade Stairs"),
    ("corrugated_weathering_facade_wall", "wall", "corrugated_weathering_facade", "createevenmorerecipes:block/steel_variants/corrugated_facade", "Corrugated Weathering Facade Wall"),
    ("riveted_weathering_facade", "cube", "createevenmorerecipes:weathering_steel_plating", "createevenmorerecipes:block/steel_variants/riveted_facade", "Riveted Weathering Facade"),
    ("riveted_weathering_facade_slab", "slab", "riveted_weathering_facade", "createevenmorerecipes:block/steel_variants/riveted_facade", "Riveted Weathering Facade Slab"),
    ("riveted_weathering_facade_stairs", "stairs", "riveted_weathering_facade", "createevenmorerecipes:block/steel_variants/riveted_facade", "Riveted Weathering Facade Stairs"),
    ("riveted_weathering_facade_wall", "wall", "riveted_weathering_facade", "createevenmorerecipes:block/steel_variants/riveted_facade", "Riveted Weathering Facade Wall"),
    ("cobbled_white_iron", "cube", "createevenmorerecipes:white_iron_plating", "createevenmorerecipes:block/steel_variants/cobbled_white_iron", "Cobbled White Iron"),
    ("cobbled_white_iron_slab", "slab", "cobbled_white_iron", "createevenmorerecipes:block/steel_variants/cobbled_white_iron", "Cobbled White Iron Slab"),
    ("cobbled_white_iron_stairs", "stairs", "cobbled_white_iron", "createevenmorerecipes:block/steel_variants/cobbled_white_iron", "Cobbled White Iron Stairs"),
    ("cobbled_white_iron_wall", "wall", "cobbled_white_iron", "createevenmorerecipes:block/steel_variants/cobbled_white_iron", "Cobbled White Iron Wall"),
    ("ribbed_white_iron_panel", "cube", "createevenmorerecipes:white_iron_plating", "createevenmorerecipes:block/steel_variants/ribbed_white_iron", "Ribbed White Iron Panel"),
    ("ribbed_white_iron_panel_slab", "slab", "ribbed_white_iron_panel", "createevenmorerecipes:block/steel_variants/ribbed_white_iron", "Ribbed White Iron Panel Slab"),
    ("ribbed_white_iron_panel_stairs", "stairs", "ribbed_white_iron_panel", "createevenmorerecipes:block/steel_variants/ribbed_white_iron", "Ribbed White Iron Panel Stairs"),
    ("ribbed_white_iron_panel_wall", "wall", "ribbed_white_iron_panel", "createevenmorerecipes:block/steel_variants/ribbed_white_iron", "Ribbed White Iron Panel Wall"),
    ("lagged_pipe_cladding", "pillar", "createevenmorerecipes:slag_wool", "minecraft:block/white_wool@#b6ae9c|minecraft:block/iron_block@#8d9197", "Lagged Pipe Cladding"),
    ("lagged_tank_cladding", "cube", "createevenmorerecipes:slag_wool", "minecraft:block/white_wool@#b6ae9c", "Lagged Tank Cladding"),
    ("lagged_tank_cladding_slab", "slab", "lagged_tank_cladding", "createevenmorerecipes:block/decor/lagged_tank_cladding", "Lagged Tank Cladding Slab"),
    ("lagged_tank_cladding_stairs", "stairs", "lagged_tank_cladding", "createevenmorerecipes:block/decor/lagged_tank_cladding", "Lagged Tank Cladding Stairs"),
    ("tailings_bricks", "cube", "createevenmorerecipes:gravel_tailings", "minecraft:block/stone_bricks@#857b69", "Tailings Bricks"),
    ("tailings_bricks_slab", "slab", "tailings_bricks", "createevenmorerecipes:block/decor/tailings_bricks", "Tailings Bricks Slab"),
    ("tailings_bricks_stairs", "stairs", "tailings_bricks", "createevenmorerecipes:block/decor/tailings_bricks", "Tailings Bricks Stairs"),
    ("tailings_bricks_wall", "wall", "tailings_bricks", "createevenmorerecipes:block/decor/tailings_bricks", "Tailings Bricks Wall"),
    ("tailings_concrete", "cube", "createevenmorerecipes:gravel_tailings", "minecraft:block/white_concrete_powder@#8d877b", "Tailings Concrete"),
    ("tailings_concrete_slab", "slab", "tailings_concrete", "createevenmorerecipes:block/decor/tailings_concrete", "Tailings Concrete Slab"),
    ("tailings_concrete_stairs", "stairs", "tailings_concrete", "createevenmorerecipes:block/decor/tailings_concrete", "Tailings Concrete Stairs"),
    ("silal_stovework", "cube", "createevenmorerecipes:silal_plating", "minecraft:block/polished_blackstone_bricks@#7a5c4c", "Silal Stovework"),
    ("silal_stovework_slab", "slab", "silal_stovework", "minecraft:block/polished_blackstone_bricks@#7a5c4c", "Silal Stovework Slab"),
    ("silal_stovework_stairs", "stairs", "silal_stovework", "minecraft:block/polished_blackstone_bricks@#7a5c4c", "Silal Stovework Stairs"),
    ("silal_stovework_wall", "wall", "silal_stovework", "minecraft:block/polished_blackstone_bricks@#7a5c4c", "Silal Stovework Wall"),
    ("silal_grille_panel", "cube", "createevenmorerecipes:silal_plating", "minecraft:block/chiseled_polished_blackstone@#7a5c4c", "Silal Grille Panel"),
    ("silal_grille_panel_slab", "slab", "silal_grille_panel", "minecraft:block/chiseled_polished_blackstone@#7a5c4c", "Silal Grille Panel Slab"),
    ("silal_grille_panel_stairs", "stairs", "silal_grille_panel", "minecraft:block/chiseled_polished_blackstone@#7a5c4c", "Silal Grille Panel Stairs"),
    ("silal_grille_panel_wall", "wall", "silal_grille_panel", "minecraft:block/chiseled_polished_blackstone@#7a5c4c", "Silal Grille Panel Wall"),
    ("station_tile", "cube", "minecraft:smooth_stone", "minecraft:block/smooth_stone@#aeb4b8", "Station Tile"),
    ("station_tile_slab", "slab", "station_tile", "createevenmorerecipes:block/decor/station_tile", "Station Tile Slab"),
    ("station_tile_stairs", "stairs", "station_tile", "createevenmorerecipes:block/decor/station_tile", "Station Tile Stairs"),
    ("hazard_tile", "cube", "minecraft:smooth_stone", "minecraft:block/smooth_stone@#e0b93c", "Hazard Platform Tile"),
    ("hazard_tile_slab", "slab", "hazard_tile", "createevenmorerecipes:block/decor/hazard_tile", "Hazard Platform Tile Slab"),
    ("station_brick", "cube", "minecraft:stone", "minecraft:block/stone_bricks@#8c5b43", "Station Bricks"),
    ("station_brick_slab", "slab", "station_brick", "createevenmorerecipes:block/decor/station_brick", "Station Brick Slab"),
    ("station_brick_stairs", "stairs", "station_brick", "createevenmorerecipes:block/decor/station_brick", "Station Brick Stairs"),
    ("station_brick_wall", "wall", "station_brick", "createevenmorerecipes:block/decor/station_brick", "Station Brick Wall"),
    ("platform_pillar", "pillar", "minecraft:smooth_stone", "minecraft:block/quartz_pillar@#4a6f63|minecraft:block/quartz_pillar_top@#4a6f63", "Platform Pillar"),
    ("station_railing", "railing", "minecraft:iron_ingot", "minecraft:block/iron_block@#4a6f63|minecraft:block/iron_block@#e0b93c", "Station Railing"),
    ("station_lamp", "lamp", "minecraft:iron_ingot", "minecraft:block/glowstone@#ffd98a|minecraft:block/iron_block@#4a6f63", "Station Lamp", {"light": 15}),
    ("station_bench", "boxes", "minecraft:smooth_stone", "minecraft:block/stripped_spruce_log@#8c5b43|minecraft:block/iron_block@#4a6f63", "Station Bench",
     {"boxes": [((1, 6, 5), (15, 8, 11), 0), ((1, 8, 11), (15, 15, 13), 0), ((2, 0, 6), (4, 6, 12), 1), ((12, 0, 6), (14, 6, 12), 1)], "turns": "facing"}),
    ("timetable_board", "boxes", "minecraft:smooth_stone", "minecraft:block/white_concrete@#e8e2cc|minecraft:block/iron_block@#4a6f63", "Timetable Board",
     {"boxes": [((1, 2, 14), (15, 14, 15), 0), ((0, 1, 15), (16, 15, 16), 1), ((0, 14, 13), (16, 15, 15), 1)], "turns": "facing"}),
    ("tower_lattice", "boxes", "minecraft:iron_ingot", "minecraft:block/iron_block@#4a6f63", "Tower Lattice",
     {"boxes": [((1, 0, 1), (3, 16, 3), 0), ((13, 0, 1), (15, 16, 3), 0), ((1, 0, 13), (3, 16, 15), 0), ((13, 0, 13), (15, 16, 15), 0),
                ((3, 7, 1), (13, 9, 3), 0), ((3, 7, 13), (13, 9, 15), 0), ((1, 7, 3), (3, 9, 13), 0), ((13, 7, 3), (15, 9, 13), 0)], "turns": "axis"}),
    ("tower_footing", "boxes", "minecraft:stone", "minecraft:block/smooth_stone@#8d9197|minecraft:block/iron_block@#4a6f63", "Tower Footing",
     {"boxes": [((0, 0, 0), (16, 6, 16), 0), ((3, 6, 3), (13, 10, 13), 0), ((5, 10, 5), (11, 16, 11), 1)]}),
    ("canopy_roof", "set", "minecraft:smooth_stone", "minecraft:block/iron_block@#5f8a7c", "Canopy Roof"),
    # Dessert Expansion chat 8: the tea house
    ("tea_house_lantern", "lamp", "minecraft:bamboo", "minecraft:block/ochre_froglight_side|minecraft:block/stripped_bamboo_block", "Tea House Lantern",
     {"light": 15, "like": "BAMBOO_PLANKS", "tool": "axe"}),
    ("tea_house_wall_lantern", "wall_lamp", "minecraft:bamboo", "minecraft:block/ochre_froglight_side|minecraft:block/stripped_bamboo_block",
     "Tea House Wall Lantern", {"light": 14, "like": "BAMBOO_PLANKS", "tool": "axe"}),
    ("tatami_mat", "set", "minecraft:hay_block", "minecraft:block/bamboo_mosaic@#a9b56a", "Tatami Mat", {"like": "BAMBOO_PLANKS", "tool": "axe"}),
    ("shoji_screen", "bars", "minecraft:bamboo_planks", "minecraft:block/birch_trapdoor", "Shoji Screen", {"like": "BAMBOO_PLANKS", "tool": "axe"}),
    ("tea_house_table", "table", "minecraft:bamboo_planks", "minecraft:block/bamboo_planks|minecraft:block/stripped_bamboo_block", "Tea House Table",
     {"like": "BAMBOO_PLANKS", "tool": "axe"}),
    # Industry V: dark steel finishes and sheet metal work
    ("dark_steel_plating", "set", None, "minecraft:block/iron_block@#3b3f47", "Dark Steel Plating", {"craft": (["PP", "PP"], {"P": "createevenmorerecipes:phosphated_steel_plate"}, 4)}),
    ("dark_steel_bars", "bars", "createevenmorerecipes:dark_steel_plating", "minecraft:block/iron_block@#3b3f47", "Dark Steel Bars"),
    ("dark_steel_railing", "railing", "createevenmorerecipes:dark_steel_plating", "minecraft:block/iron_block@#3b3f47|minecraft:block/iron_block@#8a8f99", "Dark Steel Railing"),
    ("dark_steel_catwalk", "catwalk", "createevenmorerecipes:dark_steel_plating", "minecraft:block/iron_block@#3b3f47|minecraft:block/iron_block@#8a8f99", "Dark Steel Catwalk"),
    ("sheet_metal_duct", "boxes", "createevenmorerecipes:galvanized_curved_plate", "minecraft:block/iron_block@#b0b8be", "Sheet Metal Duct",
     {"boxes": [((3, 0, 3), (13, 16, 4), 0), ((3, 0, 12), (13, 16, 13), 0), ((3, 0, 4), (4, 16, 12), 0), ((12, 0, 4), (13, 16, 12), 0)], "turns": "axis"}),
    ("duct_flange", "flanged_pipe", "createevenmorerecipes:galvanized_bracket", "minecraft:block/iron_block@#b0b8be|minecraft:block/iron_block@#80868f", "Duct Flange"),
    ("louvred_vent", "boxes", "createevenmorerecipes:galvanized_strip", "minecraft:block/iron_block@#b0b8be|minecraft:block/iron_block@#4a5058", "Louvred Vent",
     {"boxes": [((0, 0, 15), (16, 16, 16), 1), ((0, 2, 13), (16, 4, 15), 0), ((0, 6, 13), (16, 8, 15), 0), ((0, 10, 13), (16, 12, 15), 0), ((0, 14, 13), (16, 16, 15), 0)], "turns": "facing"}),
    ("pressure_hull", "set", "steel_plating", "minecraft:block/iron_block@#5c7480", "Pressure Hull"),
    ("pressure_porthole", "porthole", "steel_plating", "minecraft:block/iron_block@#5c7480|minecraft:block/blue_ice@#3a7090", "Hull Porthole",
     {"render": "translucent"}),
    ("hull_drainpipe", "drainpipe", "steel_plating", "minecraft:block/iron_block@#5c7480|minecraft:block/iron_block@#88a4ae", "Hull Drainpipe"),

    # Culinary III chat 1: kitchen decor
    ("terracotta_kitchen_tile", "set", "minecraft:terracotta", "minecraft:block/stone_bricks@#c8704a", "Terracotta Kitchen Tile"),
    ("butcher_block_counter", "cube", "minecraft:stripped_oak_log", "minecraft:block/stripped_oak_log_top@#d6a45c", "Butcher Block Counter", {"tool": "axe", "like": "OAK_PLANKS"}),
    ("copper_kitchen_lamp", "wall_lamp", "minecraft:copper_block", "minecraft:block/ochre_froglight_side|minecraft:block/copper_block", "Copper Kitchen Lamp", {"light": 14}),
    ("extractor_duct", "flanged_pipe", "create:andesite_casing", "minecraft:block/iron_block@#9aa0a8|minecraft:block/iron_block@#6c727a", "Extractor Duct"),
    # Culinary III chat 2: diner decor
    ("checkered_diner_tile", "set", "minecraft:quartz_block", "createevenmorerecipes:block/culinary/checkered_diner_tile", "Checkered Diner Tile"),
    ("chrome_diner_counter", "cube", "minecraft:iron_ingot", "minecraft:block/iron_block@#d6dce4", "Chrome Diner Counter"),
    ("noodle_bar_lantern", "wall_lamp", "minecraft:red_wool", "minecraft:block/shroomlight|minecraft:block/red_wool", "Noodle Bar Lantern", {"light": 14}),
    # Industry V chat 2: boiler shop and steelwork
    ("riveted_steel_plate", "set", "createevenmorerecipes:steel_plating", "createevenmorerecipes:block/industry5/riveted_steel", "Riveted Steel Plate"),
    ("riveted_steel_column", "pillar", "createevenmorerecipes:steel_plating",
     "createevenmorerecipes:block/industry5/riveted_column|createevenmorerecipes:block/industry5/riveted_column_end", "Riveted Steel Column"),
    ("riveted_box_beam", "pillar", "createevenmorerecipes:steel_plating",
     "createevenmorerecipes:block/industry5/box_beam|createevenmorerecipes:block/industry5/riveted_column_end", "Riveted Box Beam"),
    ("work_light", "lamp", None, "minecraft:block/glowstone|minecraft:block/iron_block@#c8a03c", "Work Light",
     {"craft": (["B", "G"], {"B": "createevenmorerecipes:galvanized_bracket", "G": "minecraft:glowstone"}, 2), "light": 15}),
    ("wall_work_light", "wall_lamp", None, "minecraft:block/glowstone|minecraft:block/iron_block@#c8a03c", "Wall Work Light",
     {"craft": (["GB"], {"B": "createevenmorerecipes:galvanized_bracket", "G": "minecraft:glowstone"}, 2), "light": 15}),
    # Industry V chat 4
    ("carbon_weave_panel", "set", None, "minecraft:block/black_wool@#262a36", "Carbon Weave Panel", {"craft": (["PP", "PP"], {"P": "createevenmorerecipes:carbon_composite_sheet"}, 8)}),
    ("carbon_tube_railing", "railing", "createevenmorerecipes:carbon_weave_panel", "minecraft:block/black_wool@#262a36|minecraft:block/iron_block@#8a8f99", "Carbon Tube Railing"),
    # Dread trials: the stonework of the Dread Sanctum
    ("dreadstone", "set", None, "minecraft:block/polished_tuff@#6a4a8c", "Dreadstone",
     {"craft": (["TTT", "TAT", "TTT"], {"T": "minecraft:tuff", "A": "minecraft:amethyst_shard"}, 8)}),
    ("dread_bricks", "set", "createevenmorerecipes:dreadstone", "minecraft:block/tuff_bricks@#6a4a8c", "Dread Bricks"),
    ("chiseled_dreadstone", "cube", "createevenmorerecipes:dreadstone", "minecraft:block/chiseled_tuff@#7a52a0", "Chiseled Dreadstone"),
    ("dread_pillar", "pillar", "createevenmorerecipes:dreadstone",
     "minecraft:block/quartz_pillar@#6a4a8c|minecraft:block/quartz_pillar_top@#6a4a8c", "Dread Pillar"),
    ("dread_lantern", "lamp", "createevenmorerecipes:dreadstone", "minecraft:block/shroomlight@#c890ff|minecraft:block/tuff_bricks@#6a4a8c", "Dread Lantern",
     {"light": 14}),
    ("dread_grate", "bars", "createevenmorerecipes:dreadstone", "minecraft:block/iron_bars@#8a62b8", "Dread Grate"),
    # Dread Trials II chat 4: the Sovereign's gilded stonework
    ("sovereign_bricks", "set", "createevenmorerecipes:dreadstone", "minecraft:block/deepslate_tiles@#4a2866+bands:#dcb45a", "Sovereign Bricks"),
    ("gilded_dreadstone", "cube", "createevenmorerecipes:dreadstone", "minecraft:block/polished_tuff@#4a2866+frame:#dcb45a", "Gilded Dreadstone"),
    ("sovereign_pillar", "pillar", "createevenmorerecipes:dreadstone",
     "minecraft:block/quartz_pillar@#4a2866+bands:#dcb45a|minecraft:block/quartz_pillar_top@#4a2866+frame:#dcb45a", "Sovereign Pillar"),
    ("sovereign_lamp", "lamp", "createevenmorerecipes:dreadstone", "minecraft:block/shroomlight@#f0a0ff|minecraft:block/gold_block@#dcb45a", "Sovereign Lamp",
     {"light": 15}),
    ("sovereign_railing", "railing", "createevenmorerecipes:dreadstone", "minecraft:block/gold_block@#dcb45a|minecraft:block/polished_tuff@#4a2866", "Sovereign Railing"),
    # Dread Trials III chat 4: the Hollow Bastion's black stone
    ("hollow_stone", "set", "createevenmorerecipes:dreadstone", "minecraft:block/polished_blackstone@#3c3458", "Hollow Stone"),
    ("hollow_bricks", "set", "createevenmorerecipes:dreadstone", "minecraft:block/polished_blackstone_bricks@#3c3458", "Hollow Bricks"),
    ("chiseled_hollow_stone", "cube", "createevenmorerecipes:dreadstone", "minecraft:block/chiseled_polished_blackstone@#5a4a80+frame:#b8a060", "Chiseled Hollow Stone"),
    ("hollow_pillar", "pillar", "createevenmorerecipes:dreadstone",
     "minecraft:block/quartz_pillar@#3c3458+bands:#b8a060|minecraft:block/quartz_pillar_top@#3c3458", "Hollow Pillar"),
    ("hollow_lamp", "lamp", "createevenmorerecipes:dreadstone", "minecraft:block/shroomlight@#8090ff|minecraft:block/polished_blackstone@#3c3458", "Hollow Lamp",
     {"light": 14}),
    ("hollow_bars", "bars", "createevenmorerecipes:dreadstone", "minecraft:block/iron_bars@#52486e", "Hollow Bars"),
    # War Ruins chat 3: ruin decor, and one trophy per ruin (found, never crafted)
    ("scorched_brick", "set", "minecraft:stone_bricks", "minecraft:block/bricks@#3e342e", "Scorched Brick"),
    ("rusted_plating", "set", "minecraft:smooth_stone", "minecraft:block/iron_block@#8c4e2c+rivets:#5a3020", "Rusted Plating"),
    ("sandbags", "set", "minecraft:sandstone", "minecraft:block/white_wool@#a89460+grid:#766640", "Sandbags"),
    ("war_crate", "cube", "minecraft:oak_planks", "minecraft:block/barrel_top@#66684a+bands:#30321e", "War Crate", {"tool": "axe", "like": "OAK_PLANKS"}),
    ("spent_shells", "cylinders", "minecraft:cobblestone", "minecraft:block/gold_block@#c09a48|minecraft:block/gold_block@#6a5426", "Spent Shells"),
    ("war_brazier", "lamp", "minecraft:blackstone", "minecraft:block/glowstone@#ff8a30|minecraft:block/polished_blackstone", "War Brazier", {"light": 15}),
    ("ruin_railing", "railing", "minecraft:cobbled_deepslate", "minecraft:block/cobbled_deepslate|minecraft:block/iron_block@#8c4e2c", "Ruin Railing"),
    ("tunnel_trophy", "statue", None, "minecraft:block/tuff|minecraft:block/spruce_log", "Tunnel Trophy", {"found": True}),
    ("deepforge_trophy", "statue", None, "minecraft:block/magma|minecraft:block/polished_blackstone_bricks", "Deep Foundry Trophy", {"found": True}),
    ("command_trophy", "statue", None, "minecraft:block/deepslate_tiles|minecraft:block/gold_block", "Command Trophy", {"found": True}),
    ("borer_trophy", "statue", None, "minecraft:block/iron_block@#60687a|minecraft:block/copper_block", "Borer Trophy", {"found": True}),
    ("deep_charge_trophy", "statue", None, "minecraft:block/tnt_side|minecraft:block/cobbled_deepslate", "Deep Charge Trophy", {"found": True}),
    ("watchtower_trophy", "statue", None, "minecraft:block/stripped_spruce_log|minecraft:block/cobblestone", "Watchtower Trophy", {"found": True}),
    ("trench_trophy", "statue", None, "minecraft:block/mud_bricks|minecraft:block/polished_andesite", "Trench Trophy", {"found": True}),
    ("foundry_trophy", "statue", None, "minecraft:block/magma|minecraft:block/polished_blackstone", "Foundry Trophy", {"found": True}),
    ("proving_trophy", "statue", None, "minecraft:block/copper_block|minecraft:block/smooth_stone", "Proving Grounds Trophy", {"found": True}),
    ("graveyard_trophy", "statue", None, "minecraft:block/iron_block@#8c4e2c|minecraft:block/coarse_dirt", "Walker Graveyard Trophy", {"found": True}),
    ("factory_trophy", "statue", None, "minecraft:block/blast_furnace_front_on|minecraft:block/bricks", "Munitions Trophy", {"found": True}),
    ("airfield_trophy", "statue", None, "minecraft:block/white_concrete|minecraft:block/smooth_stone", "Airfield Trophy", {"found": True}),
    ("citadel_trophy", "statue", None, "minecraft:block/gold_block|minecraft:block/polished_deepslate", "Citadel Trophy", {"found": True}),
    # Trial Chambers expansion chat 1: the hidden treasury's weak wall
    ("cracked_tuff_bricks", "cube", "minecraft:tuff_bricks", "minecraft:block/tuff_bricks+grid:#3a3d38", "Cracked Tuff Bricks"),
    # Trial Chambers expansion chat 2: copper and tuff
    ("verdigris_tile", "set", "minecraft:oxidized_copper", "minecraft:block/oxidized_cut_copper+grid:#2c4f44", "Verdigris Tile"),
    ("verdigris_column", "pillar", "minecraft:oxidized_copper",
     "minecraft:block/oxidized_copper+bands:#c06c4a|minecraft:block/oxidized_cut_copper+rivets:#d89070", "Verdigris Column"),
    ("copper_cog_panel", "cube", "minecraft:copper_block", "minecraft:block/cut_copper+rivets:#f0c090", "Copper Cog Panel"),
    ("riveted_tuff", "cube", "minecraft:tuff", "minecraft:block/polished_tuff+rivets:#d8885c", "Riveted Tuff"),
    ("gale_lamp", "lamp", "minecraft:copper_block", "minecraft:block/sea_lantern@#a8f0dc|minecraft:block/oxidized_copper", "Gale Lamp", {"light": 15}),
    ("copper_pipework", "railing", "minecraft:copper_block", "minecraft:block/copper_block|minecraft:block/oxidized_copper", "Copper Pipework"),
    ("archivist_trophy", "statue", None, "minecraft:block/bookshelf|minecraft:block/chiseled_copper", "Archivist Trophy", {"found": True}),
    ("broodkeeper_trophy", "statue", None, "minecraft:block/moss_block|minecraft:block/deepslate_bricks", "Broodkeeper Trophy", {"found": True}),
    ("forgehand_trophy", "statue", None, "minecraft:block/magma|minecraft:block/copper_block", "Forgehand Trophy", {"found": True}),
    ("rimebound_trophy", "statue", None, "minecraft:block/packed_ice|minecraft:block/polished_tuff", "Rimebound Trophy", {"found": True}),
    ("hoarfrost_trophy", "statue", None, "minecraft:block/blue_ice|minecraft:block/oxidized_copper", "Hoarfrost Trophy", {"found": True}),
    ("sluice_champion_trophy", "statue", None, "minecraft:block/prismarine_bricks|minecraft:block/oxidized_copper", "Sluice Champion Trophy", {"found": True}),
    ("harbourmaster_trophy", "statue", None, "minecraft:block/dark_prismarine|minecraft:block/gold_block", "Harbourmaster Trophy", {"found": True}),
    ("overheat_trophy", "statue", None, "minecraft:block/polished_blackstone_bricks|minecraft:block/copper_block", "Boiler Trophy", {"found": True}),
    ("forgemaster_trophy", "statue", None, "minecraft:block/chiseled_polished_blackstone|minecraft:block/magma", "Forgemaster Trophy", {"found": True}),
    ("leviathan_trophy", "statue", None, "minecraft:block/dark_prismarine|minecraft:block/diamond_block", "Leviathan Trophy", {"found": True}),
    ("rimewarden_trophy", "statue", None, "minecraft:block/blue_ice|minecraft:block/tuff_bricks", "Rimewarden Trophy", {"found": True}),
    ("overseer_trophy", "statue", None, "minecraft:block/oxidized_copper|minecraft:block/gold_block", "Overseer Trophy", {"found": True}),
    ("copper_sentry_trophy", "statue", None, "minecraft:block/copper_block|minecraft:block/polished_tuff", "Copper Sentry Trophy", {"found": True}),
    # War Ruins II chat 3: siege trophies and camp decor
    ("skirmish_trophy", "statue", None, "minecraft:block/copper_block|minecraft:block/spruce_planks", "Skirmish Trophy", {"found": True}),
    ("siege_trophy", "statue", None, "minecraft:block/gold_block|minecraft:block/stone_bricks", "Siege Trophy", {"found": True}),
    ("great_siege_trophy", "statue", None, "minecraft:block/redstone_block|minecraft:block/polished_blackstone", "Great Siege Trophy", {"found": True}),
    ("warband_siege_trophy", "statue", None, "minecraft:block/gold_block|minecraft:block/dark_oak_planks", "Village Defender Trophy", {"found": True}),
    ("warband_warlord_trophy", "statue", None, "minecraft:block/redstone_block|minecraft:block/dark_oak_log", "Warlord's Trophy", {"found": True}),
    ("legion_crate", "cube", "minecraft:barrel", "minecraft:block/barrel_side@#4a5240+band:#a03028", "Legion Crate", {"like": "OAK_PLANKS", "tool": "axe"}),
    ("legion_plating", "set", "minecraft:iron_block", "minecraft:block/iron_block@#4a4448+rivets:#c8a03c", "Legion Plating"),
    ("war_map_table", "table", "minecraft:cartography_table", "minecraft:block/dark_oak_planks|minecraft:block/stripped_dark_oak_log", "War Map Table", {"like": "OAK_PLANKS", "tool": "axe"}),
    ("war_memorial", "plinth", "minecraft:stone", "minecraft:block/polished_deepslate|minecraft:block/gold_block", "War Memorial"),
    ("gale_shade_trophy", "statue", None, "minecraft:block/packed_ice|minecraft:block/chiseled_tuff", "Gale Shade Trophy", {"found": True}),
    # Bad Omen chat 2: the ominous set, deepslate and raider cloth colours
    # Frozen Vaults chat 3: frost stone, lamps and grates
    ("hoar_tile", "set", "minecraft:packed_ice", "minecraft:block/packed_ice+grid:#5a86b4", "Hoar Tile"),
    ("carved_hoarstone", "cube", "minecraft:tuff", "minecraft:block/chiseled_tuff@#a9c6d8", "Carved Hoarstone"),
    ("icicle_lamp", "lamp", "minecraft:packed_ice", "minecraft:block/sea_lantern@#bfe8ff|minecraft:block/blue_ice", "Icicle Lamp", {"light": 14}),
    ("frosted_grate", "bars", "minecraft:iron_block", "minecraft:block/iron_bars@#bcd8ee", "Frosted Grate"),
    # Drowned Vaults chat 3
    ("brine_bricks", "set", "minecraft:prismarine_bricks", "minecraft:block/prismarine_bricks@#5a9c94", "Brine Brick"),
    ("riveted_prismarine", "set", "minecraft:dark_prismarine", "minecraft:block/dark_prismarine+rivets:#8ad8c8", "Riveted Prismarine"),
    ("porthole_lamp", "lamp", "minecraft:copper_block", "minecraft:block/sea_lantern@#a8ecec|minecraft:block/copper_block+rivets:#e0b080",
     "Porthole Lamp", {"light": 15}),
    ("sluice_grate", "bars", "minecraft:copper_block", "minecraft:block/iron_bars@#8ab8a8", "Sluice Grate"),
    ("ominous_masonry", "set", None, "minecraft:block/deepslate_bricks@#4a6a66", "Ominous Masonry",
     {"craft": (["DDD", "DGD", "DDD"], {"D": "minecraft:deepslate_bricks", "G": "createevenmorerecipes:gloom_pulp"}, 8)}),
    ("ominous_tile", "set", "createevenmorerecipes:ominous_masonry", "minecraft:block/deepslate_tiles@#55486e", "Ominous Tile"),
    ("chiseled_ominous_masonry", "cube", "createevenmorerecipes:ominous_masonry", "minecraft:block/chiseled_deepslate@#4a6a66",
     "Chiseled Ominous Masonry"),
    ("ominous_column", "pillar", "createevenmorerecipes:ominous_masonry",
     "minecraft:block/deepslate_tiles@#4a6a66+bands:#a8d8c0|minecraft:block/polished_deepslate@#4a6a66", "Ominous Column"),
    ("ominous_lantern", "lamp", "createevenmorerecipes:ominous_masonry",
     "minecraft:block/sea_lantern@#7fe0b8|minecraft:block/polished_deepslate@#4a6a66", "Ominous Lantern", {"light": 12}),
    ("ominous_bars", "bars", "createevenmorerecipes:ominous_masonry", "minecraft:block/iron_bars@#4a6a66", "Ominous Bars"),
    ("ominous_idol", "statue", "createevenmorerecipes:ominous_masonry",
     "minecraft:block/dark_oak_planks|minecraft:block/polished_deepslate@#4a6a66", "Ominous Idol"),
    # Evoker's Court chat 4
    ("court_brick", "set", "minecraft:deepslate", "minecraft:block/deepslate_bricks@#6a4a86", "Court Brick"),
    ("court_pillar", "pillar", "minecraft:deepslate", "minecraft:block/quartz_pillar@#5a3c78|minecraft:block/quartz_pillar_top@#5a3c78", "Court Pillar"),
    ("court_lamp", "lamp", "court_brick", "minecraft:block/sea_lantern@#c0a0f0|minecraft:block/deepslate_bricks@#4a3060", "Court Lamp", {"light": 15}),
    ("court_railing", "railing", "court_brick", "minecraft:block/deepslate_bricks@#4a3060|minecraft:block/iron_block@#a878d8", "Court Railing"),
    ("ward_tile", "cube", "minecraft:deepslate", "minecraft:block/deepslate_tiles@#4c3a6c+frame:#96fa78", "Ward Tile"),
    ("magister_trophy", "statue", None, "minecraft:block/deepslate_bricks@#6a4a86|minecraft:block/gold_block@#d0a040", "Magister's Trophy",
     {"craft": (["S", "B"], {"S": "magister_signet", "B": "court_brick"}, 1)}),
    ("arch_trophy", "plinth", None, "minecraft:block/gold_block@#f0c040|minecraft:block/deepslate_bricks@#701c44", "Arch-Evoker's Trophy",
     {"craft": (["S", "B"], {"S": "arch_sigil", "B": "court_brick"}, 1)}),

    # War Ruins III chat 3: war decor and trophies
    ("colossus_plating", "set", "minecraft:iron_block", "minecraft:block/iron_block@#54443c+rivets:#d0a040", "Colossus Plating"),
    ("shell_stack", "barrels", "minecraft:copper_block", "minecraft:block/copper_block@#b08830|minecraft:block/iron_block@#50545c", "Shell Stack"),
    ("war_searchlight", "lamp", "minecraft:iron_block", "minecraft:block/glowstone@#f0f4ff|minecraft:block/iron_block@#50545c", "War Searchlight", {"light": 15}),
    ("alarm_beacon", "lamp", "minecraft:iron_block", "minecraft:block/glowstone@#ff3020|minecraft:block/iron_block@#50545c", "Alarm Beacon", {"light": 10, "blink": 20}),
    ("colossus_trophy", "statue", None, "minecraft:block/netherite_block|minecraft:block/gold_block", "Colossus Trophy", {"found": True}),
    ("assault_trophy", "statue", None, "minecraft:block/tnt_side|minecraft:block/polished_blackstone", "Demolition Trophy", {"found": True}),

    # War Ruins IV chat 1: holding a tunnel (the Blast Door is HeavySteel's, the sandbags are above)
    ("bunker_shoring", "set", "minecraft:iron_block", "minecraft:block/spruce_planks+frame:#4a4e56+rivets:#9aa0ac", "Bunker Shoring"),
    ("shoring_beam", "pillar", "minecraft:iron_block",
     "minecraft:block/stripped_spruce_log@#8a6a44+bands:#4a4e56|minecraft:block/stripped_spruce_log_top@#8a6a44", "Shoring Beam"),
    ("shoring_brace", "boxes", "minecraft:iron_block", "minecraft:block/stripped_spruce_log@#8a6a44|minecraft:block/iron_block@#5a5e68", "Shoring Brace",
     {"boxes": [((1, 0, 5), (5, 14, 11), 0), ((11, 0, 5), (15, 14, 11), 0), ((0, 14, 4), (16, 16, 12), 1), ((0, 0, 4), (6, 1, 12), 1), ((10, 0, 4), (16, 1, 12), 1)],
      "turns": "facing"}),
    ("tunnel_barricade", "boxes", "minecraft:iron_block", "minecraft:block/iron_block@#62666e+hazard:#c8a02c|minecraft:block/iron_block@#4a4e56", "Tunnel Barricade",
     {"boxes": [((0, 3, 6), (16, 13, 10), 0), ((1, 0, 3), (4, 3, 13), 1), ((12, 0, 3), (15, 3, 13), 1), ((2, 13, 7), (4, 16, 9), 1), ((12, 13, 7), (14, 16, 9), 1)],
      "turns": "facing"}),
    ("tunnel_lamp", "wall_lamp", "minecraft:iron_block", "minecraft:block/glowstone@#ffd880|minecraft:block/iron_block@#50545c", "Tunnel Lamp", {"light": 14}),
    ("capped_vent", "cube", None, "minecraft:block/dark_prismarine+grid:#b0703a", "Capped Vent", {"found": True}),

    # Village Siege chat 3: fortifying a village
    ("palisade", "wall", "minecraft:spruce_log", "minecraft:block/stripped_spruce_log@#8a6a44+bands:#3c3028", "Palisade",
     {"like": "SPRUCE_PLANKS", "tool": "axe"}),
    ("palisade_gate", "gate", "minecraft:spruce_log", "minecraft:block/stripped_spruce_log@#8a6a44+bands:#50545c", "Palisade Gate",
     {"like": "SPRUCE_FENCE_GATE", "tool": "axe"}),
    ("palisade_timber", "pillar", "minecraft:spruce_log",
     "minecraft:block/spruce_log@#6e5236+bands:#50545c|minecraft:block/spruce_log_top@#8a6a44", "Palisade Timber", {"like": "SPRUCE_LOG", "tool": "axe"}),
    ("stake_barricade", "boxes", "minecraft:spruce_log", "minecraft:block/stripped_spruce_log@#8a6a44|minecraft:block/iron_block@#50545c", "Stake Barricade",
     {"like": "SPRUCE_PLANKS", "tool": "axe", "turns": "facing",
      "boxes": [((0, 5, 6), (16, 8, 10), 0)] + [((x, 0, 4), (x + 2, 14, 6), 0) for x in (1, 7, 13)] + [((x, 0, 10), (x + 2, 14, 12), 0) for x in (4, 10)]
               + [((x, 14, 4), (x + 2, 16, 6), 1) for x in (1, 7, 13)] + [((x, 14, 10), (x + 2, 16, 12), 1) for x in (4, 10)]}),
    ("watch_brazier", "boxes", "minecraft:spruce_log", "minecraft:block/iron_block@#50545c|minecraft:block/shroomlight", "Watch Brazier",
     {"light": 14, "turns": "none", "boxes": [((7, 0, 7), (9, 10, 9), 0), ((3, 0, 3), (13, 2, 13), 0), ((3, 10, 3), (13, 12, 13), 0), ((4, 12, 4), (12, 15, 12), 1)]}),
    # Trial Chambers IV chat 3: foundry decor
    ("ember_brick", "set", "minecraft:blackstone", "minecraft:block/polished_blackstone_bricks@#8a4c38", "Ember Brick"),
    ("foundry_plating", "set", "minecraft:iron_block", "minecraft:block/iron_block@#5a4a46+rivets:#c8884c", "Foundry Plating"),
    ("foundry_grate", "bars", "minecraft:iron_block", "minecraft:block/iron_bars@#c87848", "Foundry Grate"),
    ("furnace_lamp", "lamp", "minecraft:blackstone", "minecraft:block/shroomlight@#ffa050|minecraft:block/polished_blackstone+rivets:#c8884c",
     "Furnace Lamp", {"light": 15}),
    # War Ruins V chat 1: gun pits
    ("camouflage_netting", "boxes", None, "minecraft:block/moss_block+checker:#4a4a30", "Camouflage Netting",
     {"boxes": [((0, 14, 0), (16, 16, 16), 0)], "turns": "none", "render": "cutout", "craft": (["SVS", " S "], {"S": "minecraft:string", "V": "minecraft:vine"}, 4),
      "like": "OAK_LEAVES", "tool": "hoe"}),
    ("gun_pit_boards", "set", "minecraft:spruce_planks", "minecraft:block/spruce_planks@#6a5536+slats:#3a2e1c", "Gun Pit Boards", {"like": "OAK_PLANKS", "tool": "axe"}),
    # Village Siege II chat 3: a freed hamlet
    ("hamlet_bunting", "boxes", "minecraft:white_wool", "minecraft:block/green_wool|minecraft:block/yellow_wool", "Hamlet Bunting",
     {"render": "cutout", "turns": "facing", "like": "WHITE_WOOL", "boxes": [((0, 14, 7), (16, 15, 9), 1), ((1, 10, 7.5), (5, 14, 8.5), 0),
      ((2, 8, 7.5), (4, 10, 8.5), 0), ((6, 10, 7.5), (10, 14, 8.5), 1), ((7, 8, 7.5), (9, 10, 8.5), 1), ((11, 10, 7.5), (15, 14, 8.5), 0), ((12, 8, 7.5), (14, 10, 8.5), 0)]}),
    ("leaning_wheel", "boxes", "minecraft:oak_planks", "minecraft:block/stripped_spruce_log|minecraft:block/iron_block@#50545c", "Leaning Cart Wheel",
     {"tool": "axe", "like": "OAK_PLANKS", "turns": "facing", "boxes": [((2, 0, 12), (14, 2, 15), 1), ((2, 12, 12), (14, 14, 15), 1),
      ((0, 2, 12), (2, 12, 15), 1), ((14, 2, 12), (16, 12, 15), 1), ((7, 2, 13), (9, 12, 14), 0), ((2, 6, 13), (14, 8, 14), 0), ((6, 5, 11), (10, 9, 15), 0)]}),
    ("watch_lamp", "lamp", "minecraft:iron_ingot", "minecraft:block/glowstone@#ffd070|minecraft:block/stripped_spruce_log", "Watch Lamp", {"light": 15}),
    ("hamlet_barricade", "boxes", "minecraft:oak_planks", "minecraft:block/spruce_log|minecraft:block/spruce_planks", "Hamlet Barricade",
     {"tool": "axe", "like": "OAK_PLANKS", "turns": "facing", "boxes": [((1, 0, 7), (4, 14, 10), 0), ((12, 0, 7), (15, 14, 10), 0),
      ((0, 3, 5), (16, 6, 7), 1), ((0, 9, 5), (16, 12, 7), 1)]}),
    # War Ruins V chat 4: the flagship's hangars
    ("flagship_trophy", "statue", None, "minecraft:block/gold_block|minecraft:block/red_wool", "Leviathan Figurehead", {"found": True}),
    ("legion_air_banner", "boxes", "minecraft:red_wool", "minecraft:block/red_wool|minecraft:block/spruce_log|minecraft:block/gold_block", "Legion Air Banner",
     {"render": "cutout", "turns": "facing", "like": "WHITE_WOOL", "boxes": [((2, 14, 7), (14, 16, 9), 1), ((3, 2, 7.5), (13, 14, 8.5), 0),
      ((6, 7, 7), (10, 11, 9), 2), ((0, 8, 7.5), (3, 10, 8.5), 2), ((13, 8, 7.5), (16, 10, 8.5), 2)]}),
    ("hangar_sheeting", "set", "minecraft:iron_block", "minecraft:block/iron_block@#5c6658+rivets:#c8b07c", "Hangar Sheeting"),
    ("runway_lamp", "lamp", "minecraft:iron_ingot", "minecraft:block/glowstone@#ff9030|minecraft:block/iron_block@#4a4e56", "Runway Lamp", {"light": 15, "blink": 20}),
    ("windsock", "boxes", "minecraft:white_wool", "minecraft:block/spruce_log|minecraft:block/orange_wool|minecraft:block/white_wool", "Windsock",
     {"tool": "axe", "like": "OAK_PLANKS", "turns": "facing", "render": "cutout", "boxes": [((7, 0, 7), (9, 14, 9), 0), ((6, 11, 9), (10, 15, 12), 1),
      ((6.5, 11.5, 12), (9.5, 14.5, 14), 2), ((7, 12, 14), (9, 14, 16), 1)]}),
    # Village Siege II chat 4: trophies and the peace banner (found, never crafted)
    ("war_wagon_trophy", "statue", None, "minecraft:block/iron_block@#74788a|minecraft:block/spruce_planks", "War Wagon Trophy", {"found": True}),
    ("usurper_trophy", "statue", None, "minecraft:block/gold_block|minecraft:block/crying_obsidian", "Usurper's Trophy", {"found": True}),
    ("peace_banner", "boxes", None, "minecraft:block/white_wool|minecraft:block/spruce_log", "Banner of Peace",
     {"found": True, "turns": "facing", "like": "OAK_PLANKS", "tool": "axe",
      "boxes": [((7, 0, 13), (9, 16, 15), 1), ((1, 13, 13), (15, 15, 15), 1), ((2, 2, 12), (14, 13, 13), 0)]}),
    # User's Testing
    ("dark_scorchia", "full", "create:scorchia", "scorchia@#111111", "Dark Scorchia"),
    ("gray_scorchia", "full", "create:scorchia", "scorchia@#444444", "Gray Scorchia"),
    ("light_scorchia", "full", "create:scorchia", "scorchia@#aaaaaa", "Light Scorchia"),
    ("dark_scoria", "full", "create:scoria", "scoria@#111111", "Dark Scoria"),
    ("gray_scoria", "full", "create:scoria", "scoria@#444444", "Gray Scoria"),
    ("light_scoria", "full", "create:scoria", "scoria@#aaaaaa", "Light Scoria"),
]

SHAPES = {"cube": "Block::new", "pillar": "RotatedPillarBlock::new", "stairs": None, "slab": "SlabBlock::new",
          "wall": "WallBlock::new", "fence": "FenceBlock::new", "bars": "IronBarsBlock::new", "gate": "p -> new FenceGateBlock(WoodType.SPRUCE, p)"}
PLURAL = {"stairs": "stairs", "slab": "slabs", "wall": "walls", "fence": "fences", "gate": "fence_gates"}
SET = (("slab", "Slab"), ("stairs", "Stairs"), ("wall", "Wall"))
FAMILIES = ("set", "partial", "full")
# Create's stone types, with the texture of the untouched stone
STONE_TYPES = "create:block/palettes/stone_types/"
STONES = {**{s: STONE_TYPES + s for s in ("limestone", "scorchia", "scoria")},
          **{s: STONE_TYPES + "natural/%s_0" % s for s in ("asurine", "crimsite", "ochrum", "veridium")},
          **{s: "minecraft:block/" + s for s in ("andesite", "calcite", "deepslate", "diorite", "granite", "tuff")},
          "dripstone": "minecraft:block/dripstone_block"}
OPTIONS = {"like", "tool", "craft", "light", "smoke", "render", "boxes", "turns", "blink", "found"}
MANIFEST = Path(__file__).resolve().parent / "manifest.json"
JAVA = ROOT / "src/main/java/com/more_recipes/even_more_recipes/decor/GeneratedDecor.java"


def tags(shape, tool):
    out = [("block", "minecraft", "mineable/" + tool)]
    if shape in PLURAL:
        out += [(kind, "minecraft", PLURAL[shape]) for kind in ("block", "item")]
    return out


def tag_file(kind, ns, name):
    return str(ROOT / "src/main/resources/data" / ns / "tags" / kind / (name + ".json"))


def rgb(colour):
    return tuple(int(colour.lstrip("#")[i:i + 2], 16) for i in (0, 2, 4))


def texture(spec, bid, suffix, files, blink=None):
    """The model's texture id for `spec` ("ns:block/x[@#colour][+pattern[:#colour]]..."), writing the PNG if it asks for one."""
    if "@" not in spec and "+" not in spec and blink is None:
        return spec
    base, *marks = spec.split("+")
    source, colour = base.split("@") if "@" in base else (base, None)
    ns, path = source.split(":")
    load = {"minecraft": wc.minecraft_texture, "create": wc.create_texture,
            MOD: lambda p: Image.open(ASSETS / "textures/block" / (p + ".png"))}[ns]
    image = load(path)
    if colour:
        mid = rgb(colour)
        image = wc.recolour(image, [(0.0, tuple(c * 45 // 100 for c in mid)), (0.5, mid), (1.0, tuple(c + (255 - c) * 40 // 100 for c in mid))])
    for mark in marks:
        pattern, _, paint = mark.partition(":")
        if pattern not in patterns.PATTERNS:
            sys.exit("%s: unknown pattern %r (%s)" % (bid, pattern, " ".join(patterns.PATTERNS)))
        image = patterns.paint(image, pattern, rgb(paint or "#2a2c30"))
    name = "block/decor/" + bid + suffix
    png = ASSETS / "textures" / (name + ".png")
    wc.save_texture(name, patterns.blinking(image) if blink else image)
    files.append(png)
    if blink:
        meta = png.parent / (png.name + ".mcmeta")
        write_json(meta, patterns.animation(blink))
        files.append(meta)
    return "%s:%s" % (MOD, name)


def vanilla_state(shape, replacements):
    """A vanilla stone brick blockstate with its model ids swapped for ours."""
    text = wc.open_zip(wc.CLIENT_JAR).read("assets/minecraft/blockstates/stone_brick_%s.json" % shape).decode()
    for old, new in replacements:
        text = text.replace('"minecraft:block/%s' % old, '"' + new)
    return json.loads(text)


def vanilla_joined(name, ref):
    """The blockstate of a vanilla block that joins its neighbours, with our models."""
    text = wc.open_zip(wc.CLIENT_JAR).read("assets/minecraft/blockstates/%s.json" % name).decode()
    return json.loads(text.replace('"minecraft:block/%s' % name, '"' + ref))


def boxed(shape, opts):
    """(turns, boxes) of a stock shape or of a line's own boxes."""
    if shape != "boxes":
        return BOXES[shape]
    return opts.get("turns", "none"), opts["boxes"]


def parts(bid, name, tex, opts, slab_id=None, slab_name=None, side=None):
    """The slab, stairs and wall of the cube `bid`. `side` gives the slab a side texture of its own."""
    own = "%s:block/decor/%s" % (MOD, bid) if "@" in tex else tex
    child = {k: v for k, v in opts.items() if k != "craft"}
    for part, word in SET:
        slab = part == "slab"
        yield ("%s_%s" % (slab_id or bid, part), part, bid, "%s|%s" % (side, own) if slab and side else own,
               "%s %s" % (slab_name or name, word), child)


def full_family(bid, source, tex, name, opts):
    """Create's Scorchia family in one stone type and colour: see the docstring."""
    if tex.startswith("#"):
        tex = "scorchia@" + tex
    base, plus, marks = tex.partition("+")
    stone, at, colour = base.partition("@")
    if stone not in STONES:
        sys.exit('%s: "full" takes a stone type, not %r (%s)' % (bid, stone, " ".join(STONES)))
    paint = at + colour + plus + marks
    child = {k: v for k, v in opts.items() if k != "craft"}

    def look(folder, end=""):
        return "%s%s/%s_cut%s%s" % (STONE_TYPES, folder, stone, end, paint)

    def made(block_id):
        return "%s:block/decor/%s" % (MOD, block_id) if paint else None

    yield bid, "cube", source, STONES[stone] + paint, name, opts
    cap = look("cap", "_cap")
    for cube, cube_name, slab_id, slab_name, texture_, side in (
            ("polished_cut_" + bid, "Polished Cut " + name, "polished_cut_" + bid, "Polished Cut " + name,
             look("polished", "_polished"), look("slab", "_slab")),
            ("cut_" + bid, "Cut " + name, "cut_" + bid, "Cut " + name, look("cut"), None),
            ("cut_%s_bricks" % bid, "Cut %s Bricks" % name, "cut_%s_brick" % bid, "Cut %s Brick" % name,
             look("brick", "_brick"), None),
            ("small_%s_bricks" % bid, "Small %s Bricks" % name, "small_%s_brick" % bid, "Small %s Brick" % name,
             look("small_brick", "_small_brick"), None)):
        yield cube, "cube", bid, texture_, cube_name, child
        yield from parts(cube, cube_name, made(cube) or texture_, child, slab_id, slab_name, side)
    yield "layered_" + bid, "cube", bid, look("layered", "_layered") + "|" + cap, "Layered " + name, child
    yield bid + "_pillar", "pillar", bid, look("pillar", "_pillar") + "|" + cap, name + " Pillar", child


def lines():
    """BLOCKS with each family ("set", "partial", "full") written out."""
    for bid, shape, source, tex, name, *rest in BLOCKS:
        opts = rest[0] if rest else {}
        if set(opts) - OPTIONS:
            sys.exit("%s: unknown options %s" % (bid, sorted(set(opts) - OPTIONS)))
        if shape not in SHAPES and shape not in BOXES and shape not in FAMILIES + ("boxes",):
            sys.exit("%s: unknown shape %r" % (bid, shape))
        if shape == "boxes" and (not opts.get("boxes") or opts.get("turns", "none") not in ("none", "facing", "axis")):
            sys.exit('%s: "boxes" needs the options "boxes" and "turns" (tools/decor/shapes.py)' % bid)
        if set(opts) & {"light", "smoke", "render", "blink"} and (shape in SHAPES or shape in FAMILIES):
            sys.exit("%s: light, smoke and render are for stock shapes and boxes" % bid)
        if (source is None) != ("craft" in opts or "found" in opts):
            sys.exit('%s: give a stonecutting source, or None and "craft"' % bid)
        if shape == "full":
            yield from full_family(bid, source, tex, name, opts)
            continue
        yield bid, "cube" if shape in FAMILIES else shape, source, tex, name, opts
        if shape in FAMILIES:
            # parts() reuses the cube's recoloured PNG rather than writing three more
            yield from parts(bid, name, tex, opts)


def block(bid, shape, source, tex, files, opts):
    """Writes one block's asset and data files, appending each path to `files`."""
    ref = "%s:block/%s" % (MOD, bid)

    def put(path, obj):
        write_json(path, obj)
        files.append(path)

    def model(suffix, parent, textures, **more):
        put(ASSETS / ("models/block/%s%s.json" % (bid, suffix)), {"parent": "minecraft:block/" + parent, "textures": textures, **more})

    state = None
    item = ref
    if shape not in SHAPES:
        turns, boxes = boxed(shape, opts)
        used = [texture(t, bid, "" if not n else "_%d" % n, files, opts.get("blink") if not n else None) for n, t in enumerate(tex.split("|"))]
        more = {"render_type": "minecraft:" + opts["render"]} if "render" in opts else {}
        model("", "block", {"particle": used[0], **{str(n): t for n, t in enumerate(used)}},
              elements=[g.box(a, b, "#%d" % min(n, len(used) - 1)) for a, b, n in boxes], **more)
        state = {"variants": {"none": {"": {"model": ref}},
                              "facing": {"facing=" + side: {"model": ref, **({"y": y} if y else {})}
                                         for side, y in (("north", 0), ("east", 90), ("south", 180), ("west", 270))},
                              "axis": {"axis=x": {"model": ref, "x": 90, "y": 90}, "axis=y": {"model": ref}, "axis=z": {"model": ref, "x": 90}}}[turns]}
    elif shape == "pillar":
        side, end = (texture(t, bid, s, files) for t, s in zip(tex.split("|"), ("_side", "_end")))
        model("", "cube_column", {"end": end, "side": side})
        model("_horizontal", "cube_column_horizontal", {"end": end, "side": side})
        flat = ref + "_horizontal"
        state = {"variants": {"axis=x": {"model": flat, "x": 90, "y": 90}, "axis=y": {"model": ref},
                              "axis=z": {"model": flat, "x": 90}}}
    else:
        column = None
        if shape in ("cube", "slab") and "|" in tex:  # sides of its own: "side|end"
            side, tex = (texture(t, bid, s, files) for t, s in zip(tex.split("|"), ("_side", "_end")))
            column = {"end": tex, "side": side}
        else:
            tex = texture(tex, bid, "", files)
            side = tex
        sides = {"bottom": tex, "side": side, "top": tex}
        if shape == "cube":
            model("", *(("cube_column", column) if column else ("cube_all", {"all": tex})))
            state = {"variants": {"": {"model": ref}}}
        elif shape == "stairs":
            for suffix, parent in (("", "stairs"), ("_inner", "inner_stairs"), ("_outer", "outer_stairs")):
                model(suffix, parent, sides)
            state = vanilla_state("stairs", [("stone_brick_stairs", ref)])
        elif shape == "slab":
            model("", "slab", sides)
            model("_top", "slab_top", sides)
            model("_double", *(("cube_column", column) if column else ("cube_all", {"all": tex})))
            state = vanilla_state("slab", [("stone_brick_slab", ref), ("stone_bricks", ref + "_double")])
        elif shape == "wall":
            for suffix, parent in (("_post", "template_wall_post"), ("_side", "template_wall_side"),
                                   ("_side_tall", "template_wall_side_tall"), ("_inventory", "wall_inventory")):
                model(suffix, parent, {"wall": tex})
            state = vanilla_state("wall", [("stone_brick_wall", ref)])
            item = ref + "_inventory"
        elif shape == "fence":
            for suffix, parent in (("_post", "fence_post"), ("_side", "fence_side"), ("_inventory", "fence_inventory")):
                model(suffix, parent, {"texture": tex})
            state = vanilla_joined("oak_fence", ref)
            item = ref + "_inventory"
        elif shape == "gate":
            for suffix in ("", "_open", "_wall", "_wall_open"):
                model(suffix, "template_fence_gate" + suffix, {"texture": tex})
            state = vanilla_joined("oak_fence_gate", ref)
        elif shape == "bars":
            for part in ("post", "post_ends", "cap", "cap_alt", "side", "side_alt"):
                model("_" + part, "iron_bars_" + part, {"particle": tex, "bars": tex, "edge": tex}, render_type="minecraft:cutout")
            state = vanilla_joined("iron_bars", ref)
    put(ASSETS / ("blockstates/%s.json" % bid), state)

    if shape == "bars":
        write_json(ASSETS / ("models/item/%s.json" % bid), {"parent": "minecraft:item/generated", "textures": {"layer0": tex}})
    else:
        item_model(bid, item)
    loot(bid, "slab" if shape == "slab" else "self")
    recipe = None
    if "found" in opts:
        pass
    elif "craft" in opts:
        pattern, keys, *count = opts["craft"]
        recipe = DATA / ("recipe/crafting/decor/%s.json" % bid)
        g.shaped("crafting/decor/" + bid, pattern, {k: one(v) for k, v in keys.items()}, bid, *count)
    else:
        recipe = DATA / ("recipe/stonecutting/decor/%s.json" % bid)
        cutting(recipe, source, bid, 2 if shape == "slab" else 1)
    files += [ASSETS / ("models/item/%s.json" % bid), DATA / ("loot_table/blocks/%s.json" % bid)] + ([recipe] if recipe else [])


def java(specs):
    lines = []
    for bid, shape, like, opts in specs:
        if shape not in SHAPES:
            turns, boxes = boxed(shape, opts)
            lines.append('        shaped("%s", BoxDecorBlock%s::new, Blocks.%s, %d, %s%s);' % (
                bid, {"none": "", "facing": ".Facing", "axis": ".Pillar"}[turns], like, opts.get("light", 0), str(bool(opts.get("smoke"))).lower(),
                "".join(",\n            new double[] {%s}" % ", ".join("%g" % v for v in (*a, *b)) for a, b, _ in boxes)))
            continue
        factory = SHAPES[shape] or "p -> new StairBlock(Blocks.%s.defaultBlockState(), p)" % like
        lines.append('        add("%s", %s, Blocks.%s);' % (bid, factory, like))
    return """package com.more_recipes.even_more_recipes.decor;

import java.util.ArrayList;
import java.util.List;
import java.util.function.Function;

import com.more_recipes.even_more_recipes.CreateEvenMoreRecipes;

import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.FenceBlock;
import net.minecraft.world.level.block.FenceGateBlock;
import net.minecraft.world.level.block.IronBarsBlock;
import net.minecraft.world.level.block.RotatedPillarBlock;
import net.minecraft.world.level.block.SlabBlock;
import net.minecraft.world.level.block.StairBlock;
import net.minecraft.world.level.block.WallBlock;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.block.state.properties.WoodType;
import net.neoforged.neoforge.registries.DeferredItem;

/** Generated by tools/decor/gen_decor.py: never edit by hand, add a line to its BLOCKS list instead. */
public final class GeneratedDecor {

    private static final List<DeferredItem<BlockItem>> ITEMS = new ArrayList<>();

    static {
%s
    }

    private GeneratedDecor() {}

    private static void add(String id, Function<BlockBehaviour.Properties, Block> factory, Block like) {
        ITEMS.add(CreateEvenMoreRecipes.ITEMS.registerSimpleBlockItem(
            CreateEvenMoreRecipes.BLOCKS.registerBlock(id, factory, BlockBehaviour.Properties.ofFullCopy(like))));
    }

    private interface Shaped {
        Block create(BlockBehaviour.Properties properties, boolean smokes, double[]... boxes);
    }

    private static void shaped(String id, Shaped factory, Block like, int light, boolean smokes, double[]... boxes) {
        BlockBehaviour.Properties properties = BlockBehaviour.Properties.ofFullCopy(like).noOcclusion();
        ITEMS.add(CreateEvenMoreRecipes.ITEMS.registerSimpleBlockItem(CreateEvenMoreRecipes.BLOCKS.registerBlock(id,
            p -> factory.create(p, smokes, boxes), light > 0 ? properties.lightLevel(state -> light) : properties)));
    }

    /** Loading the class registers everything above. */
    public static void init() {}

    public static List<ItemStack> tabItems() {
        return ITEMS.stream().map(DeferredItem::toStack).toList();
    }
}
""" % "\n".join(lines)


def main():
    old = json.loads(MANIFEST.read_text()) if MANIFEST.exists() else {}
    new, names, specs = {}, {}, []
    for bid, shape, source, tex, name, opts in lines():
        like, tool = opts.get("like", "ANDESITE"), opts.get("tool", "pickaxe")
        if bid in new:
            sys.exit("%s is listed twice" % bid)
        if bid not in old and (ASSETS / ("blockstates/%s.json" % bid)).exists():
            sys.exit("%s is already a block of the mod; pick another id" % bid)
        files = []
        block(bid, shape, source, tex, files, opts)
        new[bid] = {"shape": shape, "tool": tool, "files": [str(f.relative_to(ROOT)) for f in files]}
        names["block.%s.%s" % (MOD, bid)] = name
        specs.append((bid, shape, like, opts))

    # Whatever an earlier run wrote and this one did not
    kept = {f for entry in new.values() for f in entry["files"]}
    for bid, entry in old.items():
        for f in set(entry["files"]) - kept:
            (ROOT / f).unlink(missing_ok=True)
        wanted = tags(new[bid]["shape"], new[bid]["tool"]) if bid in new else []
        for tag in tags(entry["shape"], entry["tool"]):
            if tag not in wanted:
                tag_add.main(["--rm", tag_file(*tag), "%s:%s" % (MOD, bid)])

    added = {}
    for bid, entry in new.items():
        for tag in tags(entry["shape"], entry["tool"]):
            added.setdefault(tag, []).append("%s:%s" % (MOD, bid))
    for tag, ids in added.items():
        tag_add.main([tag_file(*tag), *ids])

    gone = ["block.%s.%s" % (MOD, b) for b in old if b not in new]
    pairs = ["%s=%s" % p for p in names.items()]
    if gone or pairs:
        lang_add.main(pairs + (["--rm", *gone] if gone else []))

    JAVA.parent.mkdir(parents=True, exist_ok=True)
    JAVA.write_text(java(specs))
    if new:
        MANIFEST.write_text(json.dumps(new, indent=2) + "\n")
    else:
        MANIFEST.unlink(missing_ok=True)
    print("%d decor blocks, %d removed" % (len(new), len(gone)))


if __name__ == "__main__":
    main()

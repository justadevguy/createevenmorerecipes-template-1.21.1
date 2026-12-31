#!/usr/bin/env python3
"""Deterministic generator for Homestead & Frontier Expansion assets, recipes, tags, advancements, and lang."""

import json
import os
import sys
from pathlib import Path
from PIL import Image, ImageDraw

sys.path.insert(0, str(Path(__file__).resolve().parent.parent / "workshop"))
from workshop_common import food_art_file  # noqa: E402

# Recipes that share a grid get their signature item back when this script exits (tools/recipe_variants.py).
sys.path.insert(0, str(Path(__file__).resolve().parents[1]))
import recipe_variants  # noqa: E402,F401

ROOT = Path(__file__).resolve().parent.parent.parent
ASSETS = ROOT / "src/main/resources/assets/createevenmorerecipes"
DATA = ROOT / "src/main/resources/data/createevenmorerecipes"
MC_DATA = ROOT / "src/main/resources/data/minecraft"
CREATE_DATA = ROOT / "src/main/resources/data/create"
C_DATA = ROOT / "src/main/resources/data/c"
MOD = "createevenmorerecipes"

def write_json(path: Path, obj):
    path.parent.mkdir(parents=True, exist_ok=True)
    path.write_text(json.dumps(obj, indent=2) + "\n", encoding="utf-8")

def make_tex(path: Path, base_rgb, accent_rgb, pattern="solid"):
    path.parent.mkdir(parents=True, exist_ok=True)
    img = Image.new("RGBA", (16, 16), (*base_rgb, 255))
    px = img.load()
    for y in range(16):
        for x in range(16):
            if pattern == "border" and (x in (0, 15) or y in (0, 15)):
                px[x, y] = (*accent_rgb, 255)
            elif pattern == "plank" and y % 4 == 0:
                px[x, y] = (*accent_rgb, 255)
            elif pattern == "brick" and (y % 4 == 0 or (x + (y // 4) * 4) % 8 == 0):
                px[x, y] = (*accent_rgb, 255)
            elif pattern == "weave" and (x + y) % 2 == 0:
                px[x, y] = (*accent_rgb, 255)
            elif pattern == "checker" and ((x // 2 + y // 2) % 2 == 0):
                px[x, y] = (*accent_rgb, 255)
            elif pattern == "shingle" and (y % 4 == 3 or (x + (y // 4) * 2) % 4 == 0):
                px[x, y] = (*accent_rgb, 255)
    if not food_art_file(path):
        img.save(path)

def make_item_tex(path: Path, base_rgb, accent_rgb, shape="gem"):
    path.parent.mkdir(parents=True, exist_ok=True)
    img = Image.new("RGBA", (16, 16), (0, 0, 0, 0))
    d = ImageDraw.Draw(img)
    if shape == "gem":
        d.polygon([(8, 2), (13, 7), (8, 13), (3, 7)], fill=(*base_rgb, 255), outline=(*accent_rgb, 255))
    elif shape == "bar":
        d.rectangle([3, 5, 12, 11], fill=(*base_rgb, 255), outline=(*accent_rgb, 255))
    elif shape == "bottle":
        d.rectangle([6, 2, 9, 4], fill=(*accent_rgb, 255))
        d.rectangle([4, 5, 11, 13], fill=(*base_rgb, 255), outline=(*accent_rgb, 255))
    elif shape == "tool":
        d.line([(3, 13), (11, 5)], fill=(120, 82, 46, 255), width=2)
        d.rectangle([9, 2, 13, 6], fill=(*base_rgb, 255), outline=(*accent_rgb, 255))
    elif shape == "flare":
        d.rectangle([6, 3, 9, 13], fill=(*base_rgb, 255), outline=(*accent_rgb, 255))
        d.rectangle([7, 1, 8, 3], fill=(255, 240, 180, 255))
    else:
        d.ellipse([3, 3, 12, 12], fill=(*base_rgb, 255), outline=(*accent_rgb, 255))
    if not food_art_file(path):
        img.save(path)

def append_tag(path: Path, entries):
    data = json.loads(path.read_text(encoding="utf-8")) if path.exists() else {"replace": False, "values": []}
    vals = list(data.get("values", []))
    for e in entries:
        if e not in vals:
            vals.append(e)
    data["values"] = vals
    write_json(path, data)

# ---- 1. Definitions -----------------------------------------------------------------------------------------------

ITEMS = [
    ("rendered_tallow", (235, 224, 185), (185, 170, 125), "bar"),
    ("evaporated_salt", (245, 248, 252), (195, 210, 225), "gem"),
    ("river_silt", (112, 102, 86), (76, 68, 56), "orb"),
    ("paydirt", (142, 106, 62), (205, 165, 85), "orb"),
    ("hardtack", (196, 164, 110), (140, 110, 68), "bar"),
    ("pemmican", (135, 58, 48), (92, 34, 28), "bar"),
    ("bone_broth", (218, 188, 120), (156, 120, 68), "bottle"),
    ("smoked_jerky", (128, 48, 38), (82, 26, 20), "bar"),
    ("smoked_fish", (188, 118, 78), (128, 72, 44), "bar"),
    ("churned_butter", (245, 222, 112), (208, 178, 68), "bar"),
    ("cheese_wedge", (242, 204, 78), (196, 152, 42), "gem"),
    ("whey_bottle", (232, 236, 206), (182, 188, 156), "bottle"),
    ("herbal_poultice", (102, 168, 92), (62, 112, 54), "orb"),
    ("miners_salve", (238, 186, 72), (178, 124, 38), "orb"),
    ("antidote_tonic", (98, 198, 172), (56, 132, 112), "bottle"),
    ("prospecting_pan", (162, 168, 176), (104, 110, 118), "orb"),
    ("prospector_pick", (184, 112, 68), (122, 68, 38), "tool"),
    ("handcar", (152, 108, 68), (96, 98, 104), "bar"),
    ("mortar_and_pestle", (148, 148, 152), (96, 96, 102), "orb"),
    ("zipline_pulley", (198, 158, 74), (112, 78, 44), "tool"),
    ("grappling_hook", (156, 162, 170), (96, 102, 110), "tool"),
    ("wheelbarrow", (158, 112, 66), (98, 66, 36), "bar"),
    ("signal_flare_red", (228, 64, 64), (148, 32, 32), "flare"),
    ("signal_flare_amber", (238, 168, 48), (168, 102, 24), "flare"),
    ("signal_flare_green", (68, 208, 98), (36, 136, 56), "flare"),
    ("flare_tube", (192, 118, 68), (122, 72, 38), "tool"),
    ("surveyors_transit", (212, 174, 78), (138, 106, 38), "tool"),
    ("cave_chalk", (242, 242, 236), (192, 192, 184), "bar"),
]

# Simple cube-all or slab/horizontal/custom blocks
SIMPLE_CUBES = [
    ("counterweight_winch", (138, 102, 64), (84, 88, 94), "border", "axe"),
    ("undershot_paddle_wheel", (144, 104, 62), (96, 66, 38), "plank", "axe"),
    ("canvas_windmill_sail", (228, 218, 192), (178, 166, 138), "weave", "axe"),
    ("wind_vane", (188, 116, 68), (122, 72, 38), "border", "pickaxe"),
    ("rope_drive_pulley", (148, 108, 68), (192, 162, 112), "border", "axe"),
    ("sluice_box", (148, 108, 66), (96, 68, 42), "plank", "axe"),
    ("compressed_sluice_box", (134, 82, 38), (196, 136, 64), "border", "pickaxe"),
    ("tripod_kettle", (178, 102, 58), (82, 84, 88), "border", "pickaxe"),
    ("smokehouse", (132, 74, 58), (88, 48, 38), "brick", "pickaxe"),
    ("compressed_smokehouse", (134, 82, 38), (196, 136, 64), "brick", "pickaxe"),
    ("dairy_churn", (166, 122, 76), (118, 82, 46), "plank", "axe"),
    ("compressed_dairy_churn", (134, 82, 38), (196, 136, 64), "border", "pickaxe"),
    ("solar_pan", (188, 116, 68), (138, 82, 46), "border", "pickaxe"),
    ("compressed_solar_pan", (134, 82, 38), (196, 136, 64), "border", "pickaxe"),
    ("whetstone_bench", (138, 138, 142), (96, 96, 102), "border", "pickaxe"),
    ("wooden_cask", (144, 102, 62), (88, 62, 36), "plank", "axe"),
    ("brass_spigot", (212, 174, 78), (148, 116, 46), "border", "pickaxe"),
    ("grain_bin", (168, 126, 78), (112, 82, 46), "plank", "axe"),
    ("chalk_crate", (158, 118, 72), (222, 222, 212), "border", "axe"),
    ("rope_bridge_anchor", (142, 102, 62), (186, 154, 104), "border", "axe"),
    ("iron_piton", (148, 154, 162), (88, 92, 98), "border", "pickaxe"),
    ("blasting_keg", (146, 78, 48), (78, 42, 28), "plank", "axe"),
    ("fuse_cord", (212, 186, 128), (156, 128, 78), "weave", "axe"),
    ("oil_lantern", (164, 126, 68), (242, 206, 98), "border", "pickaxe"),
    ("tallow_candle", (236, 224, 186), (186, 170, 128), "solid", "pickaxe"),
    ("stone_brazier", (118, 118, 122), (228, 126, 48), "brick", "pickaxe"),
    ("canvas_awning", (224, 212, 186), (172, 158, 132), "weave", "axe"),
    ("canvas_tent", (216, 204, 178), (166, 152, 126), "weave", "axe"),
    ("split_rail_fence", (148, 106, 64), (104, 72, 42), "plank", "axe"),
    ("chinked_log_wall", (134, 94, 56), (214, 206, 190), "brick", "axe"),
    ("wood_shingle_roof", (138, 92, 52), (96, 62, 34), "shingle", "axe"),
    ("slate_shingle_roof", (78, 82, 92), (52, 56, 64), "shingle", "pickaxe"),
    ("directional_milepost", (156, 114, 68), (104, 72, 40), "plank", "axe"),
    ("hitching_post", (138, 98, 58), (88, 62, 34), "plank", "axe"),
    ("frontier_scarecrow", (206, 168, 72), (138, 98, 52), "weave", "axe"),
    ("cheese_wheel", (242, 204, 78), (196, 152, 42), "solid", "axe"),
    ("rope_bridge", (156, 116, 72), (192, 162, 112), "plank", "axe"),
    ("cave_chalk_mark", (244, 244, 238), (198, 198, 190), "solid", "pickaxe"),
]

# Blocks that are blocks-only (no BlockItem)
NO_ITEM_BLOCKS = {"rope_bridge", "cave_chalk_mark"}

def generate_assets():
    for name, base, accent, shape in ITEMS:
        make_item_tex(ASSETS / f"textures/item/{name}.png", base, accent, shape)
        write_json(ASSETS / f"models/item/{name}.json", {
            "parent": "minecraft:item/generated",
            "textures": {"layer0": f"{MOD}:item/{name}"}
        })

    pickaxe_blocks = []
    axe_blocks = []
    homestead_items = [f"{MOD}:{n}" for n, *_ in ITEMS]

    for name, base, accent, pat, tool in SIMPLE_CUBES:
        make_tex(ASSETS / f"textures/block/homestead/{name}.png", base, accent, pat)
        tex_ref = f"{MOD}:block/homestead/{name}"
        if name == "rope_bridge":
            write_json(ASSETS / f"models/block/homestead/{name}.json", {
                "parent": "minecraft:block/slab",
                "textures": {"bottom": tex_ref, "top": tex_ref, "side": tex_ref}
            })
        elif name == "canvas_awning":
            write_json(ASSETS / f"models/block/homestead/{name}.json", {
                "parent": "minecraft:block/slab_top",
                "textures": {"bottom": tex_ref, "top": tex_ref, "side": tex_ref}
            })
        elif name in ("wood_shingle_roof", "slate_shingle_roof", "canvas_tent"):
            write_json(ASSETS / f"models/block/homestead/{name}.json", {
                "parent": "minecraft:block/stairs",
                "textures": {"bottom": tex_ref, "top": tex_ref, "side": tex_ref}
            })
        elif name == "split_rail_fence":
            write_json(ASSETS / f"models/block/homestead/{name}.json", {
                "parent": "minecraft:block/fence_inventory",
                "textures": {"texture": tex_ref}
            })
        elif name == "chinked_log_wall":
            write_json(ASSETS / f"models/block/homestead/{name}.json", {
                "parent": "minecraft:block/wall_inventory",
                "textures": {"wall": tex_ref}
            })
        else:
            write_json(ASSETS / f"models/block/homestead/{name}.json", {
                "parent": "minecraft:block/cube_all",
                "textures": {"all": tex_ref}
            })

        # Blockstate (catch-all "" variant works cleanly for all states!)
        write_json(ASSETS / f"blockstates/{name}.json", {
            "variants": {"": {"model": f"{MOD}:block/homestead/{name}"}}
        })

        write_json(ASSETS / f"models/item/{name}.json", {
            "parent": f"{MOD}:block/homestead/{name}"
        })
        if name not in NO_ITEM_BLOCKS:
            homestead_items.append(f"{MOD}:{name}")

        # Loot table
        if name == "cave_chalk_mark":
            write_json(DATA / f"loot_table/blocks/{name}.json", {"type": "minecraft:empty"})
        elif name == "rope_bridge":
            write_json(DATA / f"loot_table/blocks/{name}.json", {
                "type": "minecraft:block",
                "pools": [{"rolls": 1, "entries": [{"type": "minecraft:item", "name": f"{MOD}:rope"}],
                           "conditions": [{"condition": "minecraft:survives_explosion"}]}]
            })
        else:
            write_json(DATA / f"loot_table/blocks/{name}.json", {
                "type": "minecraft:block",
                "pools": [{"rolls": 1, "entries": [{"type": "minecraft:item", "name": f"{MOD}:{name}"}],
                           "conditions": [{"condition": "minecraft:survives_explosion"}]}]
            })

        if tool == "pickaxe":
            pickaxe_blocks.append(f"{MOD}:{name}")
        else:
            axe_blocks.append(f"{MOD}:{name}")

    append_tag(MC_DATA / "tags/block/mineable/pickaxe.json", pickaxe_blocks)
    append_tag(MC_DATA / "tags/block/mineable/axe.json", axe_blocks)
    append_tag(MC_DATA / "tags/block/climbable.json", [f"{MOD}:iron_piton"])
    append_tag(CREATE_DATA / "tags/block/windmill_sails.json", [f"{MOD}:canvas_windmill_sail"])
    append_tag(C_DATA / "tags/item/salts.json", [f"{MOD}:evaporated_salt"])
    write_json(DATA / "tags/item/homestead_items.json", {"replace": False, "values": homestead_items})

def shaped(path, pattern, key, result_id, count=1):
    write_json(DATA / f"recipe/crafting/homestead/{path}.json", {
        "type": "minecraft:crafting_shaped",
        "pattern": pattern,
        "key": key,
        "result": {"id": result_id, "count": count}
    })

def shapeless(path, ingredients, result_id, count=1):
    write_json(DATA / f"recipe/crafting/homestead/{path}.json", {
        "type": "minecraft:crafting_shapeless",
        "ingredients": ingredients,
        "result": {"id": result_id, "count": count}
    })

def compressed_recipe(name, base_id):
    shaped(f"compressed_{name}", ["GMG", "SXS", "RSR"], {
        "G": {"item": f"{MOD}:bronze_gear"},
        "M": {"item": f"{MOD}:thermal_mechanism"},
        "S": {"item": f"{MOD}:bronze_sheet_block"},
        "X": {"item": base_id},
        "R": {"item": f"{MOD}:bronze_rivets"},
    }, f"{MOD}:compressed_{name}")

def generate_recipes():
    # Crafting
    shaped("counterweight_winch", ["ASA", "CMC", " R "], {
        "A": {"item": "create:andesite_alloy"}, "S": {"item": "create:shaft"},
        "C": {"item": "create:andesite_casing"}, "M": {"item": f"{MOD}:andesite_mechanism"},
        "R": {"item": f"{MOD}:rope"}
    }, f"{MOD}:counterweight_winch")
    shaped("undershot_paddle_wheel", ["PSP", "SAS", "PSP"], {
        "P": {"tag": "minecraft:planks"}, "S": {"item": "create:shaft"},
        "A": {"item": "create:andesite_alloy"}
    }, f"{MOD}:undershot_paddle_wheel")
    shaped("canvas_windmill_sail", ["CC", "SS"], {
        "C": {"item": f"{MOD}:canvas"}, "S": {"item": "minecraft:stick"}
    }, f"{MOD}:canvas_windmill_sail", 4)
    shaped("wind_vane", [" C ", " C ", " A "], {
        "C": {"tag": "c:plates/copper"}, "A": {"item": "create:andesite_alloy"}
    }, f"{MOD}:wind_vane")
    shaped("rope_drive_pulley", [" P ", "RSR", " C "], {
        "P": {"tag": "minecraft:planks"}, "R": {"item": f"{MOD}:rope"},
        "S": {"item": "create:shaft"}, "C": {"item": "create:andesite_casing"}
    }, f"{MOD}:rope_drive_pulley", 2)

    shaped("prospecting_pan", ["I I", " I "], {"I": {"tag": "c:plates/iron"}}, f"{MOD}:prospecting_pan")
    shaped("prospector_pick", ["CCI", " S ", " S "], {
        "C": {"item": "minecraft:copper_ingot"}, "I": {"item": "create:andesite_alloy"}, "S": {"item": "minecraft:stick"}
    }, f"{MOD}:prospector_pick")
    shaped("sluice_box", ["PMP", "P P", "CSC"], {
        "P": {"tag": "minecraft:planks"}, "M": {"item": f"{MOD}:andesite_mechanism"},
        "C": {"item": "create:andesite_casing"}, "S": {"item": "create:shaft"}
    }, f"{MOD}:sluice_box")
    compressed_recipe("sluice_box", f"{MOD}:sluice_box")

    shaped("blasting_keg", ["PBP", "GCG", "PBP"], {
        "P": {"tag": "minecraft:planks"}, "B": {"item": "minecraft:gunpowder"},
        "G": {"item": "minecraft:charcoal"}, "C": {"item": "minecraft:copper_ingot"}
    }, f"{MOD}:blasting_keg")
    shapeless("fuse_cord", [{"item": "minecraft:string"}, {"item": "minecraft:gunpowder"}], f"{MOD}:fuse_cord", 4)
    shaped("handcar", ["S S", "PMP", "I I"], {
        "S": {"item": "minecraft:stick"}, "P": {"tag": "minecraft:planks"},
        "M": {"item": f"{MOD}:andesite_mechanism"}, "I": {"item": "minecraft:iron_ingot"}
    }, f"{MOD}:handcar")

    shaped("tripod_kettle", ["S S", " C ", "I I"], {
        "S": {"item": "minecraft:stick"}, "C": {"item": "minecraft:cauldron"}, "I": {"item": "minecraft:copper_ingot"}
    }, f"{MOD}:tripod_kettle")
    shaped("smokehouse", ["BMB", "BSB", "ACA"], {
        "B": {"item": "minecraft:bricks"}, "M": {"item": f"{MOD}:andesite_mechanism"},
        "S": {"item": "minecraft:smoker"}, "A": {"item": "create:andesite_alloy"}, "C": {"item": "create:andesite_casing"}
    }, f"{MOD}:smokehouse")
    compressed_recipe("smokehouse", f"{MOD}:smokehouse")

    shaped("dairy_churn", [" S ", "PMP", "ACA"], {
        "S": {"item": "create:shaft"}, "P": {"tag": "minecraft:planks"},
        "M": {"item": f"{MOD}:andesite_mechanism"}, "A": {"item": "create:andesite_alloy"}, "C": {"item": "create:andesite_casing"}
    }, f"{MOD}:dairy_churn")
    compressed_recipe("dairy_churn", f"{MOD}:dairy_churn")

    shaped("solar_pan", ["C C", "CCC"], {"C": {"tag": "c:plates/copper"}}, f"{MOD}:solar_pan")
    compressed_recipe("solar_pan", f"{MOD}:solar_pan")

    shaped("mortar_and_pestle", [" S ", "B B", " B "], {
        "S": {"item": "minecraft:stick"}, "B": {"item": "minecraft:stone"}
    }, f"{MOD}:mortar_and_pestle")
    shaped("whetstone_bench", ["GGG", "SMS", " C "], {
        "G": {"item": "minecraft:grindstone"}, "S": {"item": "create:shaft"},
        "M": {"item": f"{MOD}:andesite_mechanism"}, "C": {"item": "create:andesite_casing"}
    }, f"{MOD}:whetstone_bench")

    shapeless("herbal_poultice", [
        {"item": f"{MOD}:mortar_and_pestle"}, {"tag": "minecraft:small_flowers"}, {"item": f"{MOD}:rendered_tallow"}
    ], f"{MOD}:herbal_poultice", 2)
    shapeless("miners_salve", [
        {"item": f"{MOD}:mortar_and_pestle"}, {"item": "minecraft:glow_berries"}, {"item": f"{MOD}:rendered_tallow"}
    ], f"{MOD}:miners_salve", 2)
    shapeless("antidote_tonic", [
        {"item": f"{MOD}:mortar_and_pestle"}, {"item": "minecraft:glass_bottle"}, {"item": "minecraft:honey_bottle"}, {"item": "minecraft:charcoal"}
    ], f"{MOD}:antidote_tonic")

    shaped("wooden_cask", ["PIP", "P P", "PIP"], {
        "P": {"tag": "minecraft:planks"}, "I": {"item": "minecraft:iron_nugget"}
    }, f"{MOD}:wooden_cask")
    shaped("brass_spigot", ["BB", " B"], {"B": {"tag": "c:ingots/brass"}}, f"{MOD}:brass_spigot")
    shaped("grain_bin", ["P P", "P P", "PPP"], {"P": {"tag": "minecraft:planks"}}, f"{MOD}:grain_bin")
    shaped("chalk_crate", ["PPP", "PCP", "PPP"], {
        "P": {"tag": "minecraft:planks"}, "C": {"item": f"{MOD}:cave_chalk"}
    }, f"{MOD}:chalk_crate")

    shaped("rope_bridge_anchor", ["P P", "RMR", "P P"], {
        "P": {"tag": "minecraft:planks"}, "R": {"item": f"{MOD}:rope"}, "M": {"item": f"{MOD}:andesite_mechanism"}
    }, f"{MOD}:rope_bridge_anchor", 2)
    shaped("iron_piton", ["II", " I"], {"I": {"item": "minecraft:iron_ingot"}}, f"{MOD}:iron_piton", 4)
    shaped("zipline_pulley", [" B ", "IRI", " S "], {
        "B": {"tag": "c:ingots/brass"}, "I": {"item": "minecraft:iron_ingot"},
        "R": {"item": f"{MOD}:rope"}, "S": {"item": "minecraft:stick"}
    }, f"{MOD}:zipline_pulley")
    shaped("grappling_hook", [" I ", "III", " R "], {
        "I": {"item": "minecraft:iron_ingot"}, "R": {"item": f"{MOD}:rope"}
    }, f"{MOD}:grappling_hook")
    shaped("wheelbarrow", ["P P", "PCP", " I "], {
        "P": {"tag": "minecraft:planks"}, "C": {"item": "minecraft:chest"}, "I": {"item": "minecraft:iron_ingot"}
    }, f"{MOD}:wheelbarrow")

    shaped("oil_lantern", [" I ", "IGI", " T "], {
        "I": {"item": "minecraft:iron_nugget"}, "G": {"item": "minecraft:glass_pane"}, "T": {"item": f"{MOD}:rendered_tallow"}
    }, f"{MOD}:oil_lantern")
    shapeless("tallow_candle", [{"item": f"{MOD}:rendered_tallow"}, {"item": "minecraft:string"}], f"{MOD}:tallow_candle", 2)
    shaped("stone_brazier", ["S S", "SCS", "SSS"], {
        "S": {"item": "minecraft:cobblestone"}, "C": {"item": "minecraft:charcoal"}
    }, f"{MOD}:stone_brazier")
    shapeless("signal_flare_red", [{"item": "minecraft:paper"}, {"item": "minecraft:gunpowder"}, {"item": "minecraft:red_dye"}], f"{MOD}:signal_flare_red", 2)
    shapeless("signal_flare_amber", [{"item": "minecraft:paper"}, {"item": "minecraft:gunpowder"}, {"item": "minecraft:orange_dye"}], f"{MOD}:signal_flare_amber", 2)
    shapeless("signal_flare_green", [{"item": "minecraft:paper"}, {"item": "minecraft:gunpowder"}, {"item": "minecraft:green_dye"}], f"{MOD}:signal_flare_green", 2)
    shaped("flare_tube", ["C C", "C C", " F "], {
        "C": {"item": "minecraft:copper_ingot"}, "F": {"item": "minecraft:flint_and_steel"}
    }, f"{MOD}:flare_tube")

    shaped("canvas_awning", ["CCC"], {"C": {"item": f"{MOD}:waterproof_canvas"}}, f"{MOD}:canvas_awning", 6)
    shaped("canvas_tent", ["C  ", "CC ", "CCC"], {"C": {"item": f"{MOD}:waterproof_canvas"}}, f"{MOD}:canvas_tent", 4)
    shaped("split_rail_fence", ["PSP", "PSP"], {"P": {"tag": "minecraft:planks"}, "S": {"item": "minecraft:stick"}}, f"{MOD}:split_rail_fence", 4)
    shaped("chinked_log_wall", ["LCL", "LCL"], {"L": {"tag": "minecraft:logs"}, "C": {"item": "minecraft:clay_ball"}}, f"{MOD}:chinked_log_wall", 6)
    shaped("wood_shingle_roof", ["P  ", "PP ", "PPP"], {"P": {"tag": "minecraft:planks"}}, f"{MOD}:wood_shingle_roof", 4)
    shaped("slate_shingle_roof", ["D  ", "DD ", "DDD"], {"D": {"item": "minecraft:cobbled_deepslate"}}, f"{MOD}:slate_shingle_roof", 4)
    shaped("directional_milepost", ["PP", " S", " S"], {"P": {"tag": "minecraft:planks"}, "S": {"item": "minecraft:stick"}}, f"{MOD}:directional_milepost", 2)
    shaped("hitching_post", [" I ", " S ", " S "], {"I": {"item": "minecraft:iron_nugget"}, "S": {"item": "minecraft:stick"}}, f"{MOD}:hitching_post")
    shaped("frontier_scarecrow", [" P ", "CHC", " S "], {
        "P": {"item": "minecraft:carved_pumpkin"}, "C": {"item": f"{MOD}:canvas"},
        "H": {"item": "minecraft:hay_block"}, "S": {"item": "minecraft:stick"}
    }, f"{MOD}:frontier_scarecrow")

    shaped("surveyors_transit", [" B ", "GCG", " S "], {
        "B": {"tag": "c:ingots/brass"}, "G": {"item": "minecraft:glass_pane"},
        "C": {"item": "minecraft:compass"}, "S": {"item": "minecraft:stick"}
    }, f"{MOD}:surveyors_transit")
    shapeless("cave_chalk", [{"item": "minecraft:calcite"}, {"item": "minecraft:clay_ball"}], f"{MOD}:cave_chalk", 1)

    # Sluicing (strictly nuggets only!)
    for mat, res in [
        ("minecraft:gravel", [
            {"id": "minecraft:flint", "chance": 0.4},
            {"id": "minecraft:iron_nugget", "chance": 0.25},
            {"id": "create:copper_nugget", "chance": 0.20},
            {"id": f"{MOD}:paydirt", "chance": 0.20},
        ]),
        ("minecraft:sand", [
            {"id": f"{MOD}:river_silt", "chance": 0.45},
            {"id": "minecraft:gold_nugget", "chance": 0.12},
            {"id": "create:zinc_nugget", "chance": 0.15},
        ]),
        (f"{MOD}:paydirt", [
            {"id": "minecraft:iron_nugget", "chance": 0.45},
            {"id": "create:copper_nugget", "chance": 0.35},
            {"id": "create:zinc_nugget", "chance": 0.25},
            {"id": "minecraft:gold_nugget", "chance": 0.18},
        ]),
    ]:
        slug = mat.split(":")[1]
        write_json(DATA / f"recipe/sluicing/{slug}.json", {
            "type": f"{MOD}:sluicing",
            "ingredients": [{"item": mat}, {"type": "neoforge:single", "fluid": "minecraft:water", "amount": 100}],
            "processing_time": 120,
            "results": res
        })

    # Kettle cooking
    write_json(DATA / "recipe/kettle_cooking/hardtack.json", {
        "type": f"{MOD}:kettle_cooking",
        "ingredients": [{"item": "minecraft:wheat"}, {"item": "minecraft:wheat"}, {"item": f"{MOD}:evaporated_salt"},
                        {"type": "neoforge:single", "fluid": "minecraft:water", "amount": 250}],
        "processing_time": 120,
        "results": [{"id": f"{MOD}:hardtack", "count": 2}]
    })
    write_json(DATA / "recipe/kettle_cooking/pemmican.json", {
        "type": f"{MOD}:kettle_cooking",
        "ingredients": [{"item": f"{MOD}:smoked_jerky"}, {"item": f"{MOD}:rendered_tallow"}, {"item": "minecraft:sweet_berries"}],
        "processing_time": 140,
        "results": [{"id": f"{MOD}:pemmican", "count": 2}]
    })
    write_json(DATA / "recipe/kettle_cooking/bone_broth.json", {
        "type": f"{MOD}:kettle_cooking",
        "ingredients": [{"item": "minecraft:bone"}, {"item": "minecraft:bowl"}, {"item": f"{MOD}:evaporated_salt"},
                        {"type": "neoforge:single", "fluid": "minecraft:water", "amount": 250}],
        "processing_time": 120,
        "results": [{"id": f"{MOD}:bone_broth", "count": 1}]
    })
    write_json(DATA / "recipe/kettle_cooking/tallow.json", {
        "type": f"{MOD}:kettle_cooking",
        "ingredients": [{"item": "minecraft:rotten_flesh"}, {"item": "minecraft:rotten_flesh"}],
        "processing_time": 100,
        "results": [{"id": f"{MOD}:rendered_tallow", "count": 2}]
    })

    # Smokehouse
    for slug, meat, out in [
        ("jerky_from_beef", "minecraft:beef", f"{MOD}:smoked_jerky"),
        ("jerky_from_pork", "minecraft:porkchop", f"{MOD}:smoked_jerky"),
        ("fish_from_cod", "minecraft:cod", f"{MOD}:smoked_fish"),
        ("fish_from_salmon", "minecraft:salmon", f"{MOD}:smoked_fish"),
    ]:
        write_json(DATA / f"recipe/homestead_smoking/{slug}.json", {
            "type": f"{MOD}:homestead_smoking",
            "ingredients": [{"item": meat}, {"tag": "minecraft:logs"}],
            "processing_time": 100,
            "results": [{"id": out, "count": 1}]
        })

    # Churning
    write_json(DATA / "recipe/churning/butter.json", {
        "type": f"{MOD}:churning",
        "ingredients": [{"type": "neoforge:single", "fluid": "minecraft:milk", "amount": 1000}],
        "processing_time": 120,
        "results": [{"id": f"{MOD}:churned_butter", "count": 2}, {"id": f"{MOD}:whey_bottle", "count": 1}]
    })
    write_json(DATA / "recipe/churning/cheese_wheel.json", {
        "type": f"{MOD}:churning",
        "ingredients": [{"item": f"{MOD}:evaporated_salt"}, {"type": "neoforge:single", "fluid": "minecraft:milk", "amount": 1000}],
        "processing_time": 160,
        "results": [{"id": f"{MOD}:cheese_wheel", "count": 1}]
    })

    # Solar evaporating
    write_json(DATA / "recipe/solar_evaporating/salt.json", {
        "type": f"{MOD}:solar_evaporating",
        "ingredients": [{"type": "neoforge:single", "fluid": "minecraft:water", "amount": 1000}],
        "processing_time": 400,
        "results": [{"id": f"{MOD}:evaporated_salt", "count": 2}]
    })

def generate_advancements():
    write_json(DATA / "advancement/homestead/root.json", {
        "display": {
            "icon": {"id": f"{MOD}:prospecting_pan"},
            "title": {"translate": f"advancements.{MOD}.homestead.root.title"},
            "description": {"translate": f"advancements.{MOD}.homestead.root.description"},
            "background": "minecraft:textures/block/oak_planks.png",
            "frame": "task",
            "show_toast": True,
            "announce_to_chat": True,
            "hidden": False
        },
        "criteria": {
            "has_item": {
                "trigger": "minecraft:inventory_changed",
                "conditions": {"items": [{"items": f"#{MOD}:homestead_items"}]}
            }
        }
    })
    for adv, parent, icon, trig_type in [
        ("panning_strike", "root", "prospecting_pan", f"{MOD}:homestead_panning_strike"),
        ("prospector_ping", "panning_strike", "prospector_pick", f"{MOD}:homestead_prospector_ping"),
        ("tool_honed", "root", "whetstone_bench", f"{MOD}:homestead_tool_honed"),
        ("zipline_ride", "root", "zipline_pulley", f"{MOD}:homestead_zipline_ride"),
        ("flare_fired", "root", "flare_tube", f"{MOD}:homestead_flare_fired"),
    ]:
        write_json(DATA / f"advancement/homestead/{adv}.json", {
            "parent": f"{MOD}:homestead/{parent}",
            "display": {
                "icon": {"id": f"{MOD}:{icon}"},
                "title": {"translate": f"advancements.{MOD}.homestead.{adv}.title"},
                "description": {"translate": f"advancements.{MOD}.homestead.{adv}.description"},
                "frame": "task",
                "show_toast": True,
                "announce_to_chat": True,
                "hidden": False
            },
            "criteria": {"done": {"trigger": trig_type}}
        })

def generate_lang():
    lang_path = ASSETS / "lang/en_us.json"
    lang = json.loads(lang_path.read_text(encoding="utf-8"))

    # Pretty display names for all items & blocks
    for n, *_ in ITEMS:
        lang[f"item.{MOD}.{n}"] = n.replace("_", " ").title()
    for n, *_ in SIMPLE_CUBES:
        lang[f"block.{MOD}.{n}"] = n.replace("_", " ").title()

    extra = {
        f"tooltip.{MOD}.honed": "Honed (%s uses)",
        f"{MOD}.homestead.wind_vane.strength": "Wind Strength: %s / 15",
        f"{MOD}.homestead.winch.charge": "Counterweight: %s%% (%s)",
        f"{MOD}.homestead.winch.winding": "Winding",
        f"{MOD}.homestead.winch.releasing": "Generating",
        f"{MOD}.homestead.pulley.first": "First pulley marked — right-click a second aligned pulley with Rope.",
        f"{MOD}.homestead.pulley.invalid": "Pulleys must be aligned on an axis within 24 blocks.",
        f"{MOD}.homestead.pulley.need_rope": "Requires %s Rope to link.",
        f"{MOD}.homestead.pulley.linked": "Rope Drive linked (%s blocks)!",
        f"{MOD}.homestead.prospector.found": "Detected %s ~%s blocks away.",
        f"{MOD}.homestead.prospector.none": "No ore veins detected nearby.",
        f"{MOD}.homestead.kettle.needs_heat": "Needs a lit Campfire or Blaze Burner below",
        f"{MOD}.homestead.whetstone.too_slow": "Spin the Whetstone Bench at 8+ RPM to hone tools",
        f"{MOD}.homestead.bin.empty": "Empty Grain Bin",
        f"{MOD}.homestead.crate.slots": "Crate: %s / %s slots used",
        f"{MOD}.homestead.bridge.first": "First anchor marked — right-click an aligned anchor with Rope.",
        f"{MOD}.homestead.bridge.invalid": "Anchors must be level and aligned within 24 blocks.",
        f"{MOD}.homestead.bridge.need_rope": "Requires %s Rope to span bridge.",
        f"{MOD}.homestead.bridge.built": "Rope Bridge spanned (%s blocks)!",
        f"{MOD}.homestead.hitching.tethered": "Tethered %s mount(s) to post.",
        f"{MOD}.homestead.transit.marked": "Survey point A marked at (%s, %s, %s).",
        f"{MOD}.homestead.transit.measure": "Distance: %s blocks | ΔY: %s",
        f"{MOD}.recipe.sluicing": "Sluicing",
        f"{MOD}.recipe.kettle_cooking": "Kettle Cooking",
        f"{MOD}.recipe.homestead_smoking": "Smokehouse Curing",
        f"{MOD}.recipe.churning": "Dairy Churning",
        f"{MOD}.recipe.solar_evaporating": "Solar Evaporation",
        f"{MOD}.info.homestead.counterweight_winch": "Gravity battery: unpowered, input SU winds up to 1600 ticks of charge. Powered by redstone, it outputs 256 SU at 16 RPM.",
        f"{MOD}.info.homestead.undershot_paddle_wheel": "Compact 1-block paddle wheel. Place directly over flowing water (128 SU) or still water (64 SU).",
        f"{MOD}.info.homestead.rope_drive_pulley": "Right-click two aligned pulleys within 24 blocks with Rope to transmit rotation across gaps.",
        f"{MOD}.info.homestead.prospecting_pan": "Stand in water with Gravel, Sand, Mud, Clay, or Paydirt in your offhand and use to pan for nuggets and silt.",
        f"{MOD}.info.homestead.prospector_pick": "Right-click stone to ping for ore veins within 6 blocks.",
        f"{MOD}.info.homestead.handcar": "Place on rails and press forward while riding to pump your way down the track.",
        f"{MOD}.info.homestead.whetstone_bench": "Spin at 8+ RPM and right-click with a tool or sword to apply Honed (+20%% speed, +1.5 damage for 128 uses).",
        f"{MOD}.info.homestead.wooden_cask": "Early 4,000 mB wooden fluid barrel. Pair with a Brass Spigot to tap fluids.",
        f"{MOD}.info.homestead.rope_bridge": "Right-click two level, aligned Rope Bridge Anchors within 24 blocks with Rope to span a walkable bridge.",
        f"{MOD}.info.homestead.zipline_pulley": "Right-click a Cable Anchor to ride its cable, or any Rope or Rope Bridge to launch across on a hand zipline.",
        f"{MOD}.info.homestead.wheelbarrow": "Rideable 18-slot early mobile chest that moves faster on Dirt Paths and Cobblestone.",
        f"{MOD}.info.homestead.flare_tube": "Carry Signal Flares and fire bright sky beacons to mark outposts or cave exits.",
        f"{MOD}.info.homestead.surveyors_transit": "Right-click two blocks to measure exact 3D distance and elevation difference.",
        f"advancements.{MOD}.homestead.root.title": "Frontier Homestead",
        f"advancements.{MOD}.homestead.root.description": "Craft or gather your first Homestead & Frontier gear.",
        f"advancements.{MOD}.homestead.panning_strike.title": "Color in the Pan",
        f"advancements.{MOD}.homestead.panning_strike.description": "Pan gravel, sand, or paydirt in water.",
        f"advancements.{MOD}.homestead.prospector_ping.title": "Dowsing the Vein",
        f"advancements.{MOD}.homestead.prospector_ping.description": "Ping a nearby ore vein with a Prospector's Pick.",
        f"advancements.{MOD}.homestead.tool_honed.title": "Keen Edge",
        f"advancements.{MOD}.homestead.tool_honed.description": "Hone a tool on a spinning Whetstone Bench.",
        f"advancements.{MOD}.homestead.zipline_ride.title": "Line Flyer",
        f"advancements.{MOD}.homestead.zipline_ride.description": "Zip across a Rope or Rope Bridge with a Zipline Pulley.",
        f"advancements.{MOD}.homestead.flare_fired.title": "Sky Beacon",
        f"advancements.{MOD}.homestead.flare_fired.description": "Launch a Signal Flare with a Copper Flare Tube.",
    }
    lang.update(extra)
    write_json(lang_path, lang)

if __name__ == "__main__":
    generate_assets()
    generate_recipes()
    generate_advancements()
    generate_lang()
    print("Homestead assets, recipes, advancements, and lang generated.")

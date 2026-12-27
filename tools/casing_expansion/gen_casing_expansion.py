#!/usr/bin/env python3
"""Casing Expansion update (Cast Iron, Steel, Titanium casings):
Generates textures, blockstates, block/item models, loot tables, recipes, and advancements.

    python3 tools/casing_expansion/gen_casing_expansion.py

Deterministic: a rerun leaves `git status` clean.
"""

import json
import sys
from pathlib import Path
from PIL import Image, ImageDraw

sys.path.insert(0, str(Path(__file__).resolve().parent.parent / "workshop"))
from workshop_common import ASSETS, MOD, ROOT, create_texture, recolour, save_texture  # noqa: E402

# Recipes that share a grid get their signature item back when this script exits (tools/recipe_variants.py).
sys.path.insert(0, str(Path(__file__).resolve().parents[1]))
import recipe_variants  # noqa: E402,F401

DATA = ROOT / "src/main/resources/data" / MOD

# Ramps matching transport/gen_transport.py
CAST = [(0.0, (30, 31, 34)), (0.33, (59, 61, 66)), (0.66, (85, 88, 94)), (1.0, (122, 126, 134))]
STEEL = [(0.0, (32, 34, 38)), (0.25, (53, 57, 63)), (0.5, (69, 74, 82)), (0.75, (131, 141, 156)), (1.0, (154, 166, 184))]
TITANIUM = [(0.0, (58, 61, 77)), (0.35, (105, 111, 136)), (0.65, (158, 166, 194)), (1.0, (205, 212, 234))]

TIERS = {
    "cast_iron": {
        "ramp": CAST,
        "casing": f"{MOD}:cast_iron_casing",
        "mech": f"{MOD}:heavy_mechanism",
        "plate_tag": f"{MOD}:gated/plates/cast_iron",
        "ingot_tag": f"{MOD}:gated/ingots/cast_iron",
        "border": (50, 52, 56, 255),
        "accent": (110, 114, 122, 255),
        "fill": (74, 76, 82, 255),
    },
    "steel": {
        "ramp": STEEL,
        "casing": f"{MOD}:steel_casing",
        "mech": f"{MOD}:structural_mechanism",
        "plate_tag": f"{MOD}:gated/plates/steel",
        "ingot_tag": f"{MOD}:gated/ingots/steel",
        "border": (58, 64, 72, 255),
        "accent": (146, 158, 176, 255),
        "fill": (102, 110, 124, 255),
    },
    "titanium": {
        "ramp": TITANIUM,
        "casing": f"{MOD}:titanium_casing",
        "mech": f"{MOD}:aero_mechanism",
        "plate_tag": f"{MOD}:gated/plates/titanium",
        "ingot_tag": f"{MOD}:gated/ingots/titanium",
        "border": (92, 99, 122, 255),
        "accent": (196, 206, 232, 255),
        "fill": (142, 150, 178, 255),
    },
}


def write_json(path: Path, data):
    path.parent.mkdir(parents=True, exist_ok=True)
    path.write_text(json.dumps(data, indent=2) + "\n")


def loot_self(block_id: str):
    write_json(DATA / f"loot_table/blocks/{block_id}.json", {
        "type": "minecraft:block",
        "pools": [{
            "bonus_rolls": 0.0,
            "conditions": [{"condition": "minecraft:survives_explosion"}],
            "entries": [{"type": "minecraft:item", "name": f"{MOD}:{block_id}"}],
            "rolls": 1.0,
        }],
    })


def gen_simple_cube(block_id: str, tex_name: str, render_type=None):
    model = {
        "parent": "minecraft:block/cube_all",
        "textures": {"all": f"{MOD}:block/casing_expansion/{tex_name}"},
    }
    if render_type:
        model["render_type"] = render_type
    write_json(ASSETS / f"models/block/casing_expansion/{block_id}.json", model)
    write_json(ASSETS / f"models/item/{block_id}.json", {"parent": f"{MOD}:block/casing_expansion/{block_id}"})
    write_json(ASSETS / f"blockstates/{block_id}.json", {
        "variants": {"": {"model": f"{MOD}:block/casing_expansion/{block_id}"}}
    })
    loot_self(block_id)


def gen_facing_cube(block_id: str, tex_name: str, prop="facing"):
    model_path = f"{MOD}:block/casing_expansion/{block_id}"
    write_json(ASSETS / f"models/block/casing_expansion/{block_id}.json", {
        "parent": "minecraft:block/cube_all",
        "textures": {"all": f"{MOD}:block/casing_expansion/{tex_name}"},
    })
    write_json(ASSETS / f"models/item/{block_id}.json", {"parent": model_path})
    if prop == "axis":
        variants = {
            "axis=x": {"model": model_path, "x": 90, "y": 90},
            "axis=y": {"model": model_path},
            "axis=z": {"model": model_path, "x": 90},
        }
    elif prop == "horizontal":
        variants = {
            "facing=north": {"model": model_path},
            "facing=east": {"model": model_path, "y": 90},
            "facing=south": {"model": model_path, "y": 180},
            "facing=west": {"model": model_path, "y": 270},
        }
    else:
        variants = {
            "facing=north": {"model": model_path},
            "facing=east": {"model": model_path, "y": 90},
            "facing=south": {"model": model_path, "y": 180},
            "facing=west": {"model": model_path, "y": 270},
            "facing=up": {"model": model_path, "x": -90},
            "facing=down": {"model": model_path, "x": 90},
        }
    write_json(ASSETS / f"blockstates/{block_id}.json", {"variants": variants})
    loot_self(block_id)


def gen_packager_blockstate(block_id: str, tex_name: str):
    model_path = f"{MOD}:block/casing_expansion/{block_id}"
    write_json(ASSETS / f"models/block/casing_expansion/{block_id}.json", {
        "parent": "minecraft:block/cube_all",
        "textures": {"all": f"{MOD}:block/casing_expansion/{tex_name}"},
    })
    write_json(ASSETS / f"models/item/{block_id}.json", {"parent": model_path})
    variants = {}
    for d, rot in [("north", (0, 0)), ("east", (0, 90)), ("south", (0, 180)), ("west", (0, 270)), ("up", (-90, 0)), ("down", (90, 0))]:
        for powered in ("false", "true"):
            for linked in ("false", "true"):
                key = f"facing={d},linked={linked},powered={powered}"
                v = {"model": model_path}
                if rot[0]:
                    v["x"] = rot[0]
                if rot[1]:
                    v["y"] = rot[1]
                variants[key] = v
    write_json(ASSETS / f"blockstates/{block_id}.json", {"variants": variants})
    loot_self(block_id)


def gen_drive_blockstate(block_id: str, tex_name: str):
    model_path = f"{MOD}:block/casing_expansion/{block_id}"
    write_json(ASSETS / f"models/block/casing_expansion/{block_id}.json", {
        "parent": "minecraft:block/cube_all",
        "textures": {"all": f"{MOD}:block/casing_expansion/{tex_name}"},
        "render_type": "minecraft:cutout",
    })
    write_json(ASSETS / f"models/item/{block_id}.json", {"parent": model_path})
    variants = {}
    for d, rot in [("north", (0, 0)), ("east", (0, 90)), ("south", (0, 180)), ("west", (0, 270)), ("up", (-90, 0)), ("down", (90, 0))]:
        for status in ("idle", "unlinked", "linked"):
            key = f"facing={d},status={status}"
            v = {"model": model_path}
            if rot[0]:
                v["x"] = rot[0]
            if rot[1]:
                v["y"] = rot[1]
            variants[key] = v
    write_json(ASSETS / f"blockstates/{block_id}.json", {"variants": variants})
    loot_self(block_id)


def gen_aggregator_blockstate(block_id: str, tex_name: str):
    model_path = f"{MOD}:block/casing_expansion/{block_id}"
    write_json(ASSETS / f"models/block/casing_expansion/{block_id}.json", {
        "parent": "minecraft:block/cube_all",
        "textures": {"all": f"{MOD}:block/casing_expansion/{tex_name}"},
    })
    write_json(ASSETS / f"models/item/{block_id}.json", {"parent": model_path})
    variants = {
        f"powered={p},stalled={s}": {"model": model_path}
        for p in ("false", "true")
        for s in ("false", "true")
    }
    write_json(ASSETS / f"blockstates/{block_id}.json", {"variants": variants})
    loot_self(block_id)


def gen_dock_blockstate(block_id: str, tex_name: str):
    model_path = f"{MOD}:block/casing_expansion/{block_id}"
    write_json(ASSETS / f"models/block/casing_expansion/{block_id}.json", {
        "parent": "minecraft:block/cube_all",
        "textures": {"all": f"{MOD}:block/casing_expansion/{tex_name}"},
    })
    write_json(ASSETS / f"models/item/{block_id}.json", {"parent": model_path})
    write_json(ASSETS / f"blockstates/{block_id}.json", {
        "variants": {
            "full=false": {"model": model_path},
            "full=true": {"model": model_path},
        }
    })
    loot_self(block_id)


def gen_panel_texture(tier_id: str, style: str):
    t = TIERS[tier_id]
    img = Image.new("RGBA", (16, 16), t["fill"])
    d = ImageDraw.Draw(img)
    d.rectangle([0, 0, 15, 15], outline=t["border"])
    if style == "panel":
        d.rectangle([2, 2, 13, 13], outline=t["accent"])
        for x, y in [(3, 3), (12, 3), (3, 12), (12, 12)]:
            d.point((x, y), fill=t["border"])
    elif style == "riveted":
        for x in (2, 7, 13):
            for y in (2, 13):
                d.point((x, y), fill=t["accent"])
        d.line([(0, 8), (15, 8)], fill=t["border"])
    elif style == "ribbed":
        for y in (3, 7, 11):
            d.line([(2, y), (13, y)], fill=t["accent"])
            d.line([(2, y + 1), (13, y + 1)], fill=t["border"])
    elif style == "glass":
        img = Image.new("RGBA", (16, 16), (210, 232, 244, 72))
        d = ImageDraw.Draw(img)
        d.rectangle([0, 0, 15, 15], outline=t["border"])
        d.rectangle([1, 1, 14, 14], outline=t["accent"])
        d.line([(3, 4), (5, 2)], fill=(255, 255, 255, 190))
        d.line([(10, 12), (12, 10)], fill=(255, 255, 255, 150))
    save_texture(f"block/casing_expansion/{tier_id}_{style}", img)


def gen_machine_texture(name: str, tier_id: str, stripe_color):
    t = TIERS[tier_id]
    img = Image.new("RGBA", (16, 16), t["fill"])
    d = ImageDraw.Draw(img)
    d.rectangle([0, 0, 15, 15], outline=t["border"])
    d.rectangle([2, 2, 13, 13], outline=t["accent"])
    d.rectangle([5, 5, 10, 10], fill=stripe_color)
    d.rectangle([6, 6, 9, 9], outline=t["border"])
    save_texture(f"block/casing_expansion/{name}", img)


def gen_mechanism_textures():
    base_mech = ASSETS / "textures/item/kinetic_mechanism.png"
    src = Image.open(base_mech).convert("RGBA") if base_mech.exists() else Image.new("RGBA", (16, 16), (120, 120, 120, 255))
    for mech_id, tier_id in [("heavy_mechanism", "cast_iron"), ("structural_mechanism", "steel"), ("aero_mechanism", "titanium")]:
        tex = recolour(src, TIERS[tier_id]["ramp"])
        save_texture(f"item/{mech_id}", tex)
        save_texture(f"item/incomplete_{mech_id}", tex)
        write_json(ASSETS / f"models/item/{mech_id}.json", {
            "parent": "minecraft:item/generated",
            "textures": {"layer0": f"{MOD}:item/{mech_id}"},
        })
        write_json(ASSETS / f"models/item/incomplete_{mech_id}.json", {
            "parent": "minecraft:item/generated",
            "textures": {"layer0": f"{MOD}:item/incomplete_{mech_id}"},
        })


def gen_gauge_tier_assets():
    # Copy & recolour advanced_factory_gauge partial models & textures for each new tier
    adv_models = ASSETS / "models/block/advanced_factory_gauge"
    base_panel = Image.open(ASSETS / "textures/block/advanced_factory_gauge/factory_panel.png").convert("RGBA")
    base_restocker = Image.open(ASSETS / "textures/block/advanced_factory_gauge/factory_panel_packager_mode.png").convert("RGBA")
    for tier_id in ("cast_iron", "steel", "titanium"):
        folder = f"{tier_id}_factory_gauge"
        save_texture(f"block/{folder}/factory_panel", recolour(base_panel, TIERS[tier_id]["ramp"]))
        save_texture(f"block/{folder}/factory_panel_packager_mode", recolour(base_restocker, TIERS[tier_id]["ramp"]))
        write_json(ASSETS / f"models/item/{folder}.json", {
            "parent": "create:block/factory_gauge/item",
            "textures": {
                "0": f"{MOD}:block/{folder}/factory_panel",
                "particle": f"{MOD}:block/{folder}/factory_panel",
            },
        })
        for model_file in adv_models.glob("*.json"):
            data = json.loads(model_file.read_text())
            txt = json.dumps(data).replace("advanced_factory_gauge", folder)
            write_json(ASSETS / f"models/block/{folder}/{model_file.name}", json.loads(txt))


def gen_shaped_recipe(name: str, pattern, key, result_id: str, count=1):
    write_json(DATA / f"recipe/crafting/casing_expansion/{name}.json", {
        "type": "minecraft:crafting_shaped",
        "pattern": pattern,
        "key": key,
        "result": {"id": f"{MOD}:{result_id}", "count": count},
    })


def gen_sequenced_mech(mech_id: str, base_item: str, plate_tag: str, fluid_id: str, order="deploy-fill-press"):
    inc = f"{MOD}:incomplete_{mech_id}"
    steps = {
        "deploy": {
            "type": "create:deploying",
            "ingredients": [{"item": inc}, {"tag": plate_tag}],
            "results": [{"id": inc}],
        },
        "fill": {
            "type": "create:filling",
            "ingredients": [{"item": inc}, {"type": "fluid_stack", "amount": 250, "fluid": fluid_id}],
            "results": [{"id": inc}],
        },
        "press": {
            "type": "create:pressing",
            "ingredients": [{"item": inc}],
            "results": [{"id": inc}],
        },
    }
    sequence = [steps[k] for k in order.split("-")]
    write_json(DATA / f"recipe/sequenced_assembly/{mech_id}.json", {
        "type": "create:sequenced_assembly",
        "ingredient": {"item": base_item},
        "loops": 2,
        "results": [{"id": f"{MOD}:{mech_id}"}],
        "sequence": sequence,
        "transitional_item": {"id": inc},
    })


def gen_advancement(name: str, icon: str, parent: str, item_req: str, title: str, desc: str, frame="task", is_root=False):
    adv = {
        "display": {
            "icon": {"id": f"{MOD}:{icon}"},
            "title": {"translate": f"advancement.{MOD}.casing_expansion.{name}.title"},
            "description": {"translate": f"advancement.{MOD}.casing_expansion.{name}.desc"},
            "frame": frame,
            "show_toast": not is_root,
            "announce_to_chat": not is_root,
            "hidden": False,
        },
        "criteria": {
            "has_item": {
                "trigger": "minecraft:inventory_changed",
                "conditions": {"items": [{"items": f"{MOD}:{item_req}"}]},
            }
        },
    }
    if is_root:
        adv["display"]["background"] = "minecraft:textures/block/iron_block.png"
    else:
        adv["parent"] = f"{MOD}:casing_expansion/{parent}"
    write_json(DATA / f"advancement/casing_expansion/{name}.json", adv)


def main():
    # Textures: panels & framed glass
    gen_panel_texture("cast_iron", "panel")
    gen_panel_texture("steel", "riveted")
    gen_panel_texture("titanium", "ribbed")
    for tier_id in ("cast_iron", "steel", "titanium"):
        gen_panel_texture(tier_id, "glass")

    # Textures: machines & logistics
    accents = {
        "cast_iron": (180, 108, 62, 255),
        "steel": (98, 168, 210, 255),
        "titanium": (122, 224, 218, 255),
    }
    block_defs = [
        # Simple cubes
        ("cast_iron_panel", "cast_iron", "simple", "cast_iron_panel"),
        ("steel_riveted_panel", "steel", "simple", "steel_riveted"),
        ("titanium_ribbed_panel", "titanium", "simple", "titanium_ribbed"),
        ("cast_iron_framed_glass", "cast_iron", "glass", "cast_iron_glass"),
        ("steel_framed_glass", "steel", "glass", "steel_glass"),
        ("titanium_framed_glass", "titanium", "glass", "titanium_glass"),
        ("cast_iron_chain_conveyor", "cast_iron", "simple", "cast_iron_chain_conveyor"),
        ("steel_chain_conveyor", "steel", "simple", "steel_chain_conveyor"),
        ("titanium_chain_conveyor", "titanium", "simple", "titanium_chain_conveyor"),
        ("steel_chain_booster", "steel", "simple", "steel_chain_booster"),
        ("titanium_chain_booster", "titanium", "simple", "titanium_chain_booster"),
        ("cast_iron_gauge_backplate", "cast_iron", "facing", "cast_iron_gauge_backplate"),
        ("steel_gauge_aggregator", "steel", "aggregator", "steel_gauge_aggregator"),
        ("titanium_gauge_controller", "titanium", "simple", "titanium_gauge_controller"),
        ("cast_iron_packager", "cast_iron", "packager", "cast_iron_packager"),
        ("cast_iron_repackager", "cast_iron", "packager", "cast_iron_repackager"),
        ("steel_packager", "steel", "packager", "steel_packager"),
        ("titanium_packager", "titanium", "packager", "titanium_packager"),
        ("steel_packager_drive", "steel", "drive", "steel_packager_drive"),
        ("titanium_packager_drive", "titanium", "drive", "titanium_packager_drive"),
        ("cast_iron_frogport", "cast_iron", "simple", "cast_iron_frogport"),
        ("steel_frogport", "steel", "simple", "steel_frogport"),
        ("titanium_frogport", "titanium", "simple", "titanium_frogport"),
        ("cast_iron_frogport_dock", "cast_iron", "dock", "cast_iron_frogport_dock"),
        ("steel_package_buffer", "steel", "horizontal", "steel_package_buffer"),
        ("steel_stock_bridge", "steel", "simple", "steel_stock_bridge"),
        ("titanium_logistics_terminal", "titanium", "simple", "titanium_logistics_terminal"),
        ("cast_iron_stabilizer", "cast_iron", "axis", "cast_iron_stabilizer"),
        ("cast_iron_compactor", "cast_iron", "horizontal", "cast_iron_compactor"),
        ("cast_iron_slag_separator", "cast_iron", "horizontal", "cast_iron_slag_separator"),
        ("cast_iron_steam_manifold", "cast_iron", "simple", "cast_iron_steam_manifold"),
        ("steel_heavy_gearbox", "steel", "simple", "steel_heavy_gearbox"),
        ("steel_rotary_packer", "steel", "horizontal", "steel_rotary_packer"),
        ("steel_tube_launcher", "steel", "facing", "steel_tube_launcher"),
        ("steel_load_balancer", "steel", "simple", "steel_load_balancer"),
        ("titanium_centrifugal_sorter", "titanium", "simple", "titanium_centrifugal_sorter"),
        ("titanium_kinetic_booster", "titanium", "axis", "titanium_kinetic_booster"),
        ("titanium_micro_assembler", "titanium", "horizontal", "titanium_micro_assembler"),
        ("titanium_cryo_vault", "titanium", "simple", "titanium_cryo_vault"),
    ]

    for bid, tier_id, kind, tex in block_defs:
        if not tex.endswith(("_panel", "_riveted", "_ribbed", "_glass")):
            gen_machine_texture(tex, tier_id, accents[tier_id])
        if kind == "simple":
            gen_simple_cube(bid, tex)
        elif kind == "glass":
            gen_simple_cube(bid, tex, render_type="minecraft:cutout")
        elif kind == "axis":
            gen_facing_cube(bid, tex, prop="axis")
        elif kind == "horizontal":
            gen_facing_cube(bid, tex, prop="horizontal")
        elif kind == "facing":
            gen_facing_cube(bid, tex, prop="facing")
        elif kind == "packager":
            gen_packager_blockstate(bid, tex)
        elif kind == "drive":
            gen_drive_blockstate(bid, tex)
        elif kind == "aggregator":
            gen_aggregator_blockstate(bid, tex)
        elif kind == "dock":
            gen_dock_blockstate(bid, tex)

    # Mechanisms & Factory Gauge items
    gen_mechanism_textures()
    gen_gauge_tier_assets()

    # Sequenced Assembly recipes for the 3 mechanisms (unique first steps to avoid Create route collisions)
    gen_sequenced_mech("heavy_mechanism", f"{MOD}:thermal_mechanism", TIERS["cast_iron"]["plate_tag"], "minecraft:lava", order="fill-deploy-press")
    gen_sequenced_mech("structural_mechanism", f"{MOD}:kinetic_mechanism", TIERS["steel"]["plate_tag"], "minecraft:water", order="press-deploy-fill")
    gen_sequenced_mech("aero_mechanism", f"{MOD}:structural_mechanism", TIERS["titanium"]["plate_tag"], "minecraft:water", order="deploy-fill-press")

    # Crafted recipes (all gated metal tags!)
    for tier_id, t in TIERS.items():
        c = {"item": t["casing"]}
        m = {"item": t["mech"]}
        p = {"tag": t["plate_tag"]}
        i = {"tag": t["ingot_tag"]}
        gen_shaped_recipe(f"{tier_id}_chain_conveyor", ["PMP", "PCP", " P "], {"P": p, "M": m, "C": c}, f"{tier_id}_chain_conveyor")
        gen_shaped_recipe(f"{tier_id}_packager", [" P ", "CMC", " P "], {"P": p, "M": m, "C": c}, f"{tier_id}_packager")
        gen_shaped_recipe(f"{tier_id}_frogport", [" P ", "PM ", " C "], {"P": p, "M": m, "C": c}, f"{tier_id}_frogport")
        gen_shaped_recipe(f"{tier_id}_factory_gauge", [" M ", "PGP", " C "], {"P": p, "M": m, "C": c, "G": {"item": "create:factory_gauge"}}, f"{tier_id}_factory_gauge")
        gen_shaped_recipe(f"{tier_id}_framed_glass", ["P P", " G ", "P P"], {"P": p, "G": {"item": "minecraft:glass"}}, f"{tier_id}_framed_glass", count=4)

    # Panels
    gen_shaped_recipe("cast_iron_panel", ["PP", "PC"], {"P": {"tag": TIERS["cast_iron"]["plate_tag"]}, "C": {"item": TIERS["cast_iron"]["casing"]}}, "cast_iron_panel", count=4)
    gen_shaped_recipe("steel_riveted_panel", ["PP", "PC"], {"P": {"tag": TIERS["steel"]["plate_tag"]}, "C": {"item": TIERS["steel"]["casing"]}}, "steel_riveted_panel", count=4)
    gen_shaped_recipe("titanium_ribbed_panel", ["PP", "PC"], {"P": {"tag": TIERS["titanium"]["plate_tag"]}, "C": {"item": TIERS["titanium"]["casing"]}}, "titanium_ribbed_panel", count=4)

    # Companion / network / drive / repackager recipes
    gen_shaped_recipe("steel_chain_booster", ["MPM", "PCP", " P "], {"M": {"item": f"{MOD}:structural_mechanism"}, "P": {"tag": TIERS["steel"]["plate_tag"]}, "C": {"item": TIERS["steel"]["casing"]}}, "steel_chain_booster")
    gen_shaped_recipe("titanium_chain_booster", ["MPM", "PCP", " P "], {"M": {"item": f"{MOD}:aero_mechanism"}, "P": {"tag": TIERS["titanium"]["plate_tag"]}, "C": {"item": TIERS["titanium"]["casing"]}}, "titanium_chain_booster")
    gen_shaped_recipe("cast_iron_repackager", ["PMP", "CRC", "PPP"], {"P": {"tag": TIERS["cast_iron"]["plate_tag"]}, "M": {"item": f"{MOD}:heavy_mechanism"}, "C": {"item": TIERS["cast_iron"]["casing"]}, "R": {"item": "create:repackager"}}, "cast_iron_repackager")
    gen_shaped_recipe("steel_packager_drive", ["PSP", "CMC", "PSP"], {"P": {"tag": TIERS["steel"]["plate_tag"]}, "S": {"item": "create:shaft"}, "C": {"item": TIERS["steel"]["casing"]}, "M": {"item": f"{MOD}:structural_mechanism"}}, "steel_packager_drive")
    gen_shaped_recipe("titanium_packager_drive", ["PSP", "CMC", "PSP"], {"P": {"tag": TIERS["titanium"]["plate_tag"]}, "S": {"item": "create:shaft"}, "C": {"item": TIERS["titanium"]["casing"]}, "M": {"item": f"{MOD}:aero_mechanism"}}, "titanium_packager_drive")
    gen_shaped_recipe("cast_iron_frogport_dock", ["P P", "PCP", "PPP"], {"P": {"tag": TIERS["cast_iron"]["plate_tag"]}, "C": {"item": TIERS["cast_iron"]["casing"]}}, "cast_iron_frogport_dock")
    gen_shaped_recipe("steel_package_buffer", ["PCP", "BMB", "PCP"], {"P": {"tag": TIERS["steel"]["plate_tag"]}, "C": {"item": TIERS["steel"]["casing"]}, "B": {"item": "minecraft:barrel"}, "M": {"item": f"{MOD}:structural_mechanism"}}, "steel_package_buffer")
    gen_shaped_recipe("steel_stock_bridge", ["PMP", "CLC", "P P"], {"P": {"tag": TIERS["steel"]["plate_tag"]}, "M": {"item": f"{MOD}:structural_mechanism"}, "C": {"item": TIERS["steel"]["casing"]}, "L": {"item": "create:stock_link"}}, "steel_stock_bridge")
    gen_shaped_recipe("titanium_logistics_terminal", ["PMP", "CTC", "P P"], {"P": {"tag": TIERS["titanium"]["plate_tag"]}, "M": {"item": f"{MOD}:aero_mechanism"}, "C": {"item": TIERS["titanium"]["casing"]}, "T": {"item": "create:stock_ticker"}}, "titanium_logistics_terminal")
    gen_shaped_recipe("cast_iron_gauge_backplate", ["PPP", "PCP", "PPP"], {"P": {"tag": TIERS["cast_iron"]["plate_tag"]}, "C": {"item": TIERS["cast_iron"]["casing"]}}, "cast_iron_gauge_backplate", count=2)
    gen_shaped_recipe("steel_gauge_aggregator", ["PMP", "CLC", "PRP"], {"P": {"tag": TIERS["steel"]["plate_tag"]}, "M": {"item": f"{MOD}:structural_mechanism"}, "C": {"item": TIERS["steel"]["casing"]}, "L": {"item": "create:display_link"}, "R": {"item": "minecraft:comparator"}}, "steel_gauge_aggregator")
    gen_shaped_recipe("titanium_gauge_controller", ["PMP", "CRC", "PMP"], {"P": {"tag": TIERS["titanium"]["plate_tag"]}, "M": {"item": f"{MOD}:aero_mechanism"}, "C": {"item": TIERS["titanium"]["casing"]}, "R": {"item": "minecraft:comparator"}}, "titanium_gauge_controller")

    # 12 machine recipes
    gen_shaped_recipe("cast_iron_stabilizer", ["PSP", "CMC", "PSP"], {"P": {"tag": TIERS["cast_iron"]["plate_tag"]}, "S": {"item": "create:shaft"}, "C": {"item": TIERS["cast_iron"]["casing"]}, "M": {"item": f"{MOD}:heavy_mechanism"}}, "cast_iron_stabilizer")
    gen_shaped_recipe("cast_iron_compactor", ["PMP", "CPC", "PPP"], {"P": {"tag": TIERS["cast_iron"]["plate_tag"]}, "M": {"item": f"{MOD}:heavy_mechanism"}, "C": {"item": TIERS["cast_iron"]["casing"]}}, "cast_iron_compactor")
    gen_shaped_recipe("cast_iron_slag_separator", ["PMP", "CSC", "P P"], {"P": {"tag": TIERS["cast_iron"]["plate_tag"]}, "M": {"item": f"{MOD}:heavy_mechanism"}, "C": {"item": TIERS["cast_iron"]["casing"]}, "S": {"item": "create:shaft"}}, "cast_iron_slag_separator")
    gen_shaped_recipe("cast_iron_steam_manifold", [" P ", "PCP", " P "], {"P": {"item": "create:fluid_pipe"}, "C": {"item": TIERS["cast_iron"]["casing"]}}, "cast_iron_steam_manifold")

    gen_shaped_recipe("steel_heavy_gearbox", ["PSP", "SMS", "PSP"], {"P": {"tag": TIERS["steel"]["plate_tag"]}, "S": {"item": "create:shaft"}, "M": {"item": f"{MOD}:structural_mechanism"}}, "steel_heavy_gearbox")
    gen_shaped_recipe("steel_rotary_packer", ["PMP", "CSC", "PBP"], {"P": {"tag": TIERS["steel"]["plate_tag"]}, "M": {"item": f"{MOD}:structural_mechanism"}, "C": {"item": TIERS["steel"]["casing"]}, "S": {"item": "create:shaft"}, "B": {"item": "create:belt_connector"}}, "steel_rotary_packer")
    gen_shaped_recipe("steel_tube_launcher", ["PPP", "CMC", "P P"], {"P": {"tag": TIERS["steel"]["plate_tag"]}, "M": {"item": f"{MOD}:structural_mechanism"}, "C": {"item": TIERS["steel"]["casing"]}}, "steel_tube_launcher")
    gen_shaped_recipe("steel_load_balancer", [" P ", "CMC", " P "], {"P": {"tag": TIERS["steel"]["plate_tag"]}, "M": {"item": f"{MOD}:structural_mechanism"}, "C": {"item": TIERS["steel"]["casing"]}}, "steel_load_balancer")

    gen_shaped_recipe("titanium_centrifugal_sorter", ["PMP", "CSC", "PPP"], {"P": {"tag": TIERS["titanium"]["plate_tag"]}, "M": {"item": f"{MOD}:aero_mechanism"}, "C": {"item": TIERS["titanium"]["casing"]}, "S": {"item": "create:smart_chute"}}, "titanium_centrifugal_sorter")
    gen_shaped_recipe("titanium_kinetic_booster", ["PSP", "CMC", "PSP"], {"P": {"tag": TIERS["titanium"]["plate_tag"]}, "S": {"item": "create:shaft"}, "C": {"item": TIERS["titanium"]["casing"]}, "M": {"item": f"{MOD}:aero_mechanism"}}, "titanium_kinetic_booster")
    gen_shaped_recipe("titanium_micro_assembler", ["PMP", "CTC", "PPP"], {"P": {"tag": TIERS["titanium"]["plate_tag"]}, "M": {"item": f"{MOD}:aero_mechanism"}, "C": {"item": TIERS["titanium"]["casing"]}, "T": {"item": "minecraft:crafting_table"}}, "titanium_micro_assembler")
    gen_shaped_recipe("titanium_cryo_vault", ["PMP", "CVC", "PPP"], {"P": {"tag": TIERS["titanium"]["plate_tag"]}, "M": {"item": f"{MOD}:aero_mechanism"}, "C": {"item": TIERS["titanium"]["casing"]}, "V": {"item": "create:item_vault"}}, "titanium_cryo_vault")

    # Advancements under new root: casing_expansion/root
    gen_advancement("root", "cast_iron_casing", "", "heavy_mechanism", "Casing Expansion", "Heavy, Structural, and Aero logistics.", is_root=True)
    gen_advancement("cast_iron_logistics", "cast_iron_chain_conveyor", "root", "cast_iron_chain_conveyor", "Heavy Lines", "Build a Cast Iron Chain Conveyor.")
    gen_advancement("steel_mechanism", "structural_mechanism", "root", "structural_mechanism", "Structural Tier", "Assemble a Structural Mechanism.")
    gen_advancement("steel_logistics", "steel_chain_conveyor", "steel_mechanism", "steel_chain_conveyor", "Industrial Networks", "Build a Steel Chain Conveyor.")
    gen_advancement("aero_mechanism", "aero_mechanism", "steel_mechanism", "aero_mechanism", "Aero Precision", "Assemble an Aero Mechanism.", frame="goal")
    gen_advancement("titanium_logistics", "titanium_chain_conveyor", "aero_mechanism", "titanium_chain_conveyor", "Express Chains", "Build a Titanium Chain Conveyor.", frame="challenge")
    gen_advancement("titanium_vault", "titanium_cryo_vault", "aero_mechanism", "titanium_cryo_vault", "Deep Cryo Storage", "Build a Titanium Cryo-Preservation Vault.", frame="goal")

    print(f"Generated Casing Expansion assets, recipes, and advancements ({len(block_defs)} blocks, 3 mechanisms, 3 gauge tiers).")


if __name__ == "__main__":
    main()

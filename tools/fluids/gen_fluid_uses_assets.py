#!/usr/bin/env python3
"""Generates textures, models, blockstates, loot tables, tags, crafting recipes, and lang for Fluid Expansion Uses.

Usage (from repo root, needs Pillow): python3 tools/fluids/gen_fluid_uses_assets.py
"""

import json
import sys
from pathlib import Path

from PIL import Image

sys.path.insert(0, str(Path(__file__).resolve().parent.parent / "workshop"))
from workshop_common import ASSETS, MOD, ROOT, TEXTURES, box, create_texture, minecraft_texture, recolour, save_texture  # noqa: E402

DATA = ROOT / "src/main/resources/data/createevenmorerecipes"
MC_TAGS = ROOT / "src/main/resources/data/minecraft/tags/block"
LANG = ASSETS / "lang/en_us.json"

STEEL = [(0.0, (32, 34, 38)), (0.35, (53, 57, 63)), (0.65, (69, 74, 82)), (1.0, (154, 166, 184))]
BRONZE = [(0.0, (70, 38, 12)), (0.35, (117, 65, 18)), (0.65, (164, 89, 22)), (1.0, (222, 170, 112))]
CAST_IRON = [(0.0, (30, 31, 34)), (0.35, (59, 61, 66)), (0.65, (85, 88, 94)), (1.0, (122, 126, 134))]
COMPRESSED = [(0.0, (22, 26, 36)), (0.4, (44, 52, 74)), (0.75, (78, 92, 124)), (1.0, (140, 164, 206))]
RED = [(0.0, (40, 10, 10)), (0.5, (140, 36, 32)), (1.0, (214, 96, 84))]
MAGENTA = [(0.0, (40, 10, 38)), (0.5, (136, 40, 130)), (1.0, (210, 100, 200))]
CRYO = [(0.0, (24, 54, 72)), (0.45, (58, 128, 164)), (0.8, (120, 200, 232)), (1.0, (205, 242, 255))]
GOLD_ACCENT = [(0.0, (92, 62, 16)), (0.5, (186, 132, 38)), (1.0, (248, 212, 92))]
GREEN_ACCENT = [(0.0, (22, 54, 24)), (0.5, (58, 136, 54)), (1.0, (120, 210, 105))]
ACID_ACCENT = [(0.0, (44, 62, 18)), (0.5, (126, 168, 44)), (1.0, (200, 236, 98))]


def write_json(path, obj):
    path.parent.mkdir(parents=True, exist_ok=True)
    path.write_text(json.dumps(obj, indent=2) + "\n")


def loot(block):
    write_json(DATA / f"loot_table/blocks/{block}.json", {
        "type": "minecraft:block",
        "pools": [{"rolls": 1.0, "bonus_rolls": 0.0,
                   "entries": [{"type": "minecraft:item", "name": f"{MOD}:{block}"}],
                   "conditions": [{"condition": "minecraft:survives_explosion"}]}],
        "random_sequence": f"{MOD}:blocks/{block}",
    })


def item_model(bid, model):
    write_json(ASSETS / f"models/item/{bid}.json", {"parent": model})


def state(bid, obj):
    write_json(ASSETS / f"blockstates/{bid}.json", obj)


def tag_append(path, ids):
    obj = json.loads(path.read_text())
    for i in ids:
        if i not in obj["values"]:
            obj["values"].append(i)
    path.write_text(json.dumps(obj, indent=2) + "\n")


def solid_img(rgb, alpha=255):
    return Image.new("RGBA", (16, 16), (*rgb, alpha))


def banded_img(base, band_rgb, y0=6, y1=10):
    img = base.copy()
    px = img.load()
    for y in range(y0, y1):
        for x in range(16):
            r, g, b, a = px[x, y]
            px[x, y] = (int(r * 0.4 + band_rgb[0] * 0.6),
                        int(g * 0.4 + band_rgb[1] * 0.6),
                        int(b * 0.4 + band_rgb[2] * 0.6), a)
    return img


def mref(sub):
    return f"{MOD}:block/fluid_expansion/uses/{sub}"


def tref(sub):
    return f"{MOD}:block/fluid_expansion/uses/{sub}"


def save_t(name, img):
    save_texture(f"block/fluid_expansion/uses/{name}", img)


def cube_top_side_model(name, top, side, bottom=None):
    write_json(ASSETS / f"models/block/fluid_expansion/uses/{name}.json", {
        "parent": "minecraft:block/cube_bottom_top",
        "textures": {
            "top": tref(top),
            "bottom": tref(bottom or top),
            "side": tref(side),
            "particle": tref(side),
        },
    })


def horizontal_variants(mdl):
    rot = {"north": 0, "east": 90, "south": 180, "west": 270}
    out = {}
    for f, y in rot.items():
        v = {"model": mdl}
        if y:
            v["y"] = y
        out[f"facing={f}"] = v
    return out


def directional_variants(mdl):
    rot = {
        "north": {},
        "south": {"y": 180},
        "east": {"y": 90},
        "west": {"y": 270},
        "up": {"x": 270},
        "down": {"x": 90},
    }
    return {f"facing={f}": {"model": mdl, **extra} for f, extra in rot.items()}


def shaped(name, pattern, key, result, count=1):
    write_json(DATA / f"recipe/crafting/fluids/{name}.json", {
        "type": "minecraft:crafting_shaped",
        "category": "misc",
        "pattern": pattern,
        "key": key,
        "result": {"id": f"{MOD}:{result}", "count": count},
    })


def shapeless(name, ings, result, count=1):
    write_json(DATA / f"recipe/crafting/fluids/{name}.json", {
        "type": "minecraft:crafting_shapeless",
        "category": "misc",
        "ingredients": ings,
        "result": {"id": f"{MOD}:{result}", "count": count},
    })


def it(x):
    return {"item": x if ":" in x else f"{MOD}:{x}"}


def tg(x):
    return {"tag": x if ":" in x else f"{MOD}:{x}"}


def build_assets():
    casing = create_texture("block/andesite_casing")
    brass_casing = create_texture("block/brass_casing")
    steel_base = recolour(casing, STEEL)
    bronze_base = recolour(brass_casing, BRONZE)
    cast_base = recolour(casing, CAST_IRON)
    comp_base = recolour(casing, COMPRESSED)
    red_base = recolour(casing, RED)
    mag_base = recolour(casing, MAGENTA)
    cryo_base = recolour(casing, CRYO)

    save_t("steel_top", steel_base)
    save_t("comp_top", comp_base)
    save_t("cast_top", cast_base)
    save_t("bronze_top", bronze_base)
    save_t("red_top", red_base)
    save_t("magenta_top", mag_base)
    save_t("cryo_top", cryo_base)
    save_t("blade_cryo", recolour(casing, CRYO))
    save_t("blade_solvent", recolour(brass_casing, GOLD_ACCENT))

    # 1. Catalytic Reformer (+ Compressed)
    save_t("reformer_side", banded_img(steel_base, (220, 170, 50)))
    save_t("comp_reformer_side", banded_img(comp_base, (220, 170, 50)))
    cube_top_side_model("catalytic_reformer", "steel_top", "reformer_side")
    cube_top_side_model("compressed_catalytic_reformer", "comp_top", "comp_reformer_side")
    state("catalytic_reformer", {"variants": {"": {"model": mref("catalytic_reformer")}}})
    state("compressed_catalytic_reformer", {"variants": {"": {"model": mref("compressed_catalytic_reformer")}}})
    item_model("catalytic_reformer", mref("catalytic_reformer"))
    item_model("compressed_catalytic_reformer", mref("compressed_catalytic_reformer"))

    # 2. Gas Turbine (+ Compressed)
    save_t("turbine_side", banded_img(steel_base, (100, 195, 235)))
    save_t("turbine_front_lit", banded_img(steel_base, (130, 230, 255), 3, 13))
    save_t("comp_turbine_side", banded_img(comp_base, (100, 195, 235)))
    save_t("comp_turbine_front_lit", banded_img(comp_base, (130, 230, 255), 3, 13))
    for bid, top, side, front_lit in (
        ("gas_turbine", "steel_top", "turbine_side", "turbine_front_lit"),
        ("compressed_gas_turbine", "comp_top", "comp_turbine_side", "comp_turbine_front_lit"),
    ):
        for lit, ftex in (("false", side), ("true", front_lit)):
            suf = "_lit" if lit == "true" else ""
            write_json(ASSETS / f"models/block/fluid_expansion/uses/{bid}{suf}.json", {
                "parent": "minecraft:block/orientable",
                "textures": {"top": tref(top), "front": tref(ftex), "side": tref(side)},
            })
        rot = {"north": 0, "east": 90, "south": 180, "west": 270}
        variants = {}
        for f, y in rot.items():
            for lit in ("false", "true"):
                v = {"model": mref(bid + ("_lit" if lit == "true" else ""))}
                if y:
                    v["y"] = y
                variants[f"facing={f},lit={lit}"] = v
        state(bid, {"variants": variants})
        item_model(bid, mref(bid))

    # 3. Oxygen Injector
    save_t("lance_side", banded_img(cast_base, (110, 205, 255)))
    save_t("lance_front", banded_img(cast_base, (170, 230, 255), 4, 12))
    save_t("lance_front_lit", banded_img(cast_base, (220, 250, 255), 2, 14))
    for lit, ftex in (("false", "lance_front"), ("true", "lance_front_lit")):
        suf = "_lit" if lit == "true" else ""
        write_json(ASSETS / f"models/block/fluid_expansion/uses/oxygen_injector{suf}.json", {
            "parent": "minecraft:block/block",
            "textures": {"side": tref("lance_side"), "front": tref(ftex), "back": tref("cast_top"), "particle": tref("lance_side")},
            "elements": [
                box([3, 3, 4], [13, 13, 16], {"north": "#front", "south": "#back", "east": "#side",
                                              "west": "#side", "up": "#side", "down": "#side"}),
                box([5, 5, 0], [11, 11, 4], "#front"),
            ],
        })
    rot6 = {"north": {}, "south": {"y": 180}, "east": {"y": 90}, "west": {"y": 270}, "up": {"x": 270}, "down": {"x": 90}}
    state("oxygen_injector", {"variants": {
        f"facing={f},lit={lit}": {"model": mref("oxygen_injector" + ("_lit" if lit == "true" else "")), **ex}
        for f, ex in rot6.items() for lit in ("false", "true")
    }})
    item_model("oxygen_injector", mref("oxygen_injector"))

    # 4. Liquid Sprayer
    save_t("sprayer_side", banded_img(cast_base, (210, 145, 55)))
    save_t("sprayer_front", banded_img(bronze_base, (240, 170, 60), 4, 12))
    write_json(ASSETS / "models/block/fluid_expansion/uses/liquid_sprayer.json", {
        "parent": "minecraft:block/block",
        "textures": {"side": tref("sprayer_side"), "front": tref("sprayer_front"), "back": tref("cast_top"), "particle": tref("sprayer_side")},
        "elements": [
            box([2, 2, 3], [14, 14, 16], {"north": "#front", "south": "#back", "east": "#side",
                                          "west": "#side", "up": "#side", "down": "#side"}),
            box([6, 6, 0], [10, 10, 3], "#front"),
        ],
    })
    state("liquid_sprayer", {"variants": directional_variants(mref("liquid_sprayer"))})
    item_model("liquid_sprayer", mref("liquid_sprayer"))

    # 5. Acid Etching Bath (+ Compressed, Parallel, Routed)
    save_t("etcher_side", banded_img(steel_base, (190, 232, 85)))
    save_t("comp_etcher_side", banded_img(comp_base, (190, 232, 85)))
    save_t("par_etcher_side", banded_img(red_base, (190, 232, 85)))
    save_t("routed_etcher_side", banded_img(mag_base, (190, 232, 85)))
    for bid, top, side in (
        ("acid_etcher", "steel_top", "etcher_side"),
        ("compressed_acid_etcher", "comp_top", "comp_etcher_side"),
        ("parallel_acid_etcher", "red_top", "par_etcher_side"),
        ("routed_acid_etcher", "magenta_top", "routed_etcher_side"),
    ):
        write_json(ASSETS / f"models/block/fluid_expansion/uses/{bid}.json", {
            "parent": "minecraft:block/block",
            "textures": {"top": tref(top), "side": tref(side), "particle": tref(side)},
            "elements": [
                box([0, 0, 0], [16, 4, 16], {"up": "#top", "down": "#top", "north": "#side", "south": "#side", "east": "#side", "west": "#side"}),
                box([0, 4, 0], [2, 13, 16], "#side"),
                box([14, 4, 0], [16, 13, 16], "#side"),
                box([2, 4, 0], [14, 13, 2], "#side"),
                box([2, 4, 14], [14, 13, 16], "#side"),
            ],
        })
        state(bid, {"variants": horizontal_variants(mref(bid))})
        item_model(bid, mref(bid))
    for bid in ("parallel_acid_etcher", "routed_acid_etcher"):
        state(f"{bid}_lane", {"variants": {
            f"{fk},positive={p}": v
            for fk, v in horizontal_variants(mref(bid)).items()
            for p in ("false", "true")
        }})

    # 6. Cryo-Quench Chamber (+ Compressed, with impeller partials!)
    save_t("cryo_quench_side", banded_img(cryo_base, (165, 235, 255)))
    save_t("comp_cryo_quench_side", banded_img(comp_base, (165, 235, 255)))
    for bid, top, side, btex in (
        ("cryo_quench_chamber", "cryo_top", "cryo_quench_side", "blade_cryo"),
        ("compressed_cryo_quench_chamber", "comp_top", "comp_cryo_quench_side", "blade_cryo"),
    ):
        cube_top_side_model(bid, top, side)
        state(bid, {"variants": {"": {"model": mref(bid)}}})
        item_model(bid, mref(bid))
        write_json(ASSETS / f"models/block/{bid}/impeller.json", {
            "parent": "minecraft:block/block",
            "textures": {"axis": "create:block/axis", "axis_top": "create:block/axis_top",
                         "blade": tref(btex), "particle": tref(side)},
            "elements": [
                box([6, 4, 6], [10, 16, 10], {"north": "#axis", "south": "#axis", "east": "#axis",
                                              "west": "#axis", "up": "#axis_top", "down": "#axis_top"}),
                box([3, 10, 7], [13, 12, 9], "#blade"),
                box([7, 10, 3], [9, 12, 13], "#blade"),
            ],
        })

    # 7. Solvent Extractor (+ Compressed, Parallel, Routed, with agitator partials!)
    save_t("extractor_side", banded_img(bronze_base, (240, 195, 70)))
    save_t("comp_extractor_side", banded_img(comp_base, (240, 195, 70)))
    save_t("par_extractor_side", banded_img(red_base, (240, 195, 70)))
    save_t("routed_extractor_side", banded_img(mag_base, (240, 195, 70)))
    for bid, top, side in (
        ("solvent_extractor", "bronze_top", "extractor_side"),
        ("compressed_solvent_extractor", "comp_top", "comp_extractor_side"),
        ("parallel_solvent_extractor", "red_top", "par_extractor_side"),
        ("routed_solvent_extractor", "magenta_top", "routed_extractor_side"),
    ):
        cube_top_side_model(bid, top, side)
        item_model(bid, mref(bid))
    state("solvent_extractor", {"variants": {"": {"model": mref("solvent_extractor")}}})
    state("compressed_solvent_extractor", {"variants": {"": {"model": mref("compressed_solvent_extractor")}}})
    for bid in ("parallel_solvent_extractor", "routed_solvent_extractor"):
        state(bid, {"variants": {
            "axis=x": {"model": mref(bid)},
            "axis=z": {"model": mref(bid), "y": 90},
        }})
        state(f"{bid}_lane", {"variants": {
            f"axis={ax},positive={p}": ({"model": mref(bid)} if ax == "x" else {"model": mref(bid), "y": 90})
            for ax in ("x", "z") for p in ("false", "true")
        }})
    for bid, btex, ptex in (
        ("solvent_extractor", "blade_solvent", "extractor_side"),
        ("compressed_solvent_extractor", "blade_solvent", "comp_extractor_side"),
    ):
        write_json(ASSETS / f"models/block/{bid}/agitator.json", {
            "parent": "minecraft:block/block",
            "textures": {"axis": "create:block/axis", "axis_top": "create:block/axis_top",
                         "blade": tref(btex), "particle": tref(ptex)},
            "elements": [
                box([6, 4, 6], [10, 16, 10], {"north": "#axis", "south": "#axis", "east": "#axis",
                                              "west": "#axis", "up": "#axis_top", "down": "#axis_top"}),
                box([3, 11, 7], [13, 13, 9], "#blade"),
                box([7, 11, 3], [9, 13, 13], "#blade"),
            ],
        })

    # 8. Multi-Gas Discharge Lamp, Greenhouse Diffuser, Cryo Diffuser
    gas_cols = {
        "none": ((70, 74, 82), (90, 94, 102)),
        "argon": ((120, 82, 168), (212, 160, 255)),
        "nitrogen": ((86, 138, 188), (168, 224, 255)),
        "chlorine": ((110, 152, 54), (190, 245, 96)),
        "ammonia": ((52, 148, 164), (132, 240, 255)),
        "lpg": ((176, 112, 42), (255, 200, 102)),
    }
    save_t("lamp_cage", bronze_base)
    lamp_variants = {}
    rot_y = {"north": 0, "east": 90, "south": 180, "west": 270}
    face_x = {"floor": 0, "wall": 90, "ceiling": 180}
    for gas, (dim, bright) in gas_cols.items():
        save_t(f"lamp_glass_{gas}", solid_img(dim, 200))
        save_t(f"lamp_glow_{gas}", solid_img(bright, 240))
        for lit in ("false", "true"):
            suf = "_lit" if lit == "true" else ""
            core = tref(f"lamp_glow_{gas}" if lit == "true" else f"lamp_glass_{gas}")
            write_json(ASSETS / f"models/block/fluid_expansion/uses/discharge_lamp_{gas}{suf}.json", {
                "parent": "minecraft:block/block",
                "render_type": "minecraft:translucent",
                "textures": {"cage": tref("lamp_cage"), "core": core, "particle": tref("lamp_cage")},
                "elements": [
                    box([4, 0, 4], [12, 2, 12], "#cage"),
                    box([4, 9, 4], [12, 11, 12], "#cage"),
                    box([5, 2, 5], [11, 9, 11], "#core"),
                ],
            })
            for face, x in face_x.items():
                for f, y in rot_y.items():
                    v = {"model": mref(f"discharge_lamp_{gas}{suf}")}
                    if x:
                        v["x"] = x
                    if y:
                        v["y"] = y
                    lamp_variants[f"face={face},facing={f},gas={gas},lit={lit}"] = v
    state("discharge_lamp", {"variants": lamp_variants})
    item_model("discharge_lamp", mref("discharge_lamp_argon_lit"))

    save_t("greenhouse_side", banded_img(bronze_base, (105, 205, 85)))
    save_t("greenhouse_side_lit", banded_img(bronze_base, (150, 245, 110), 3, 13))
    save_t("cryo_diff_side", banded_img(steel_base, (140, 225, 255)))
    save_t("cryo_diff_side_lit", banded_img(steel_base, (195, 245, 255), 3, 13))
    for bid, top, off, on in (
        ("greenhouse_diffuser", "bronze_top", "greenhouse_side", "greenhouse_side_lit"),
        ("cryo_diffuser", "steel_top", "cryo_diff_side", "cryo_diff_side_lit"),
    ):
        cube_top_side_model(bid, top, off)
        cube_top_side_model(bid + "_lit", top, on)
        state(bid, {"variants": {
            "lit=false": {"model": mref(bid)},
            "lit=true": {"model": mref(bid + "_lit")},
        }})
        item_model(bid, mref(bid))

    # Loot tables (all except lanes)
    own_blocks = [
        "catalytic_reformer", "compressed_catalytic_reformer",
        "gas_turbine", "compressed_gas_turbine",
        "oxygen_injector", "liquid_sprayer",
        "acid_etcher", "compressed_acid_etcher", "parallel_acid_etcher", "routed_acid_etcher",
        "cryo_quench_chamber", "compressed_cryo_quench_chamber",
        "solvent_extractor", "compressed_solvent_extractor", "parallel_solvent_extractor", "routed_solvent_extractor",
        "discharge_lamp", "greenhouse_diffuser", "cryo_diffuser",
    ]
    lanes = [
        "parallel_acid_etcher_lane", "routed_acid_etcher_lane",
        "parallel_solvent_extractor_lane", "routed_solvent_extractor_lane",
    ]
    for b in own_blocks:
        loot(b)

    tag_append(MC_TAGS / "mineable/pickaxe.json", [f"{MOD}:{b}" for b in own_blocks + lanes])
    steel_blocks = [b for b in own_blocks if b not in ("oxygen_injector", "liquid_sprayer", "discharge_lamp", "greenhouse_diffuser")]
    tag_append(MC_TAGS / "needs_iron_tool.json", [f"{MOD}:{b}" for b in steel_blocks])
    tag_append(DATA / "tags/item/fluid_expansion_items.json", [f"{MOD}:{b}" for b in own_blocks])

    # Crafting recipes (strictly using gated metal tags + Thermal/Chemical mechanisms!)
    st = tg("gated/plates/steel")
    bz = tg("gated/plates/bronze")
    ci = tg("gated/plates/cast_iron")
    cm = it("chemical_mechanism")
    tm = it("thermal_mechanism")
    pm = it("parallel_mechanism")
    lm = it("logistics_mechanism")

    shaped("catalytic_reformer", ["SMS", "STS", "SFS"],
           {"S": st, "M": cm, "T": it("create:fluid_tank"), "F": it("zeolite_catalyst")}, "catalytic_reformer")
    shaped("compressed_catalytic_reformer", ["GMG", "SBS", "GSG"],
           {"G": tg("gated/gears/steel"), "M": cm, "S": it("steel_sheet_block"), "B": it("catalytic_reformer")},
           "compressed_catalytic_reformer")

    shaped("gas_turbine", ["SMS", "PTK", " S "],
           {"S": st, "M": tm, "P": it("create:propeller"), "T": it("steel_fluid_tank"), "K": it("create:shaft")}, "gas_turbine")
    shaped("compressed_gas_turbine", ["GMG", "SBS", "GSG"],
           {"G": tg("gated/gears/steel"), "M": tm, "S": it("blazesteel_sheet_block"), "B": it("gas_turbine")},
           "compressed_gas_turbine")

    shaped("oxygen_injector", ["CPC", "CTC", " M "],
           {"C": ci, "P": it("create:fluid_pipe"), "T": it("cast_iron_fluid_tank"), "M": tm}, "oxygen_injector")
    shaped("liquid_sprayer", ["CPC", "NTC", " M "],
           {"C": ci, "P": it("create:fluid_pipe"), "N": it("create:spout"), "T": it("create:fluid_tank"), "M": tm},
           "liquid_sprayer")

    shaped("acid_etcher", ["SMS", "PTP", "S S"],
           {"S": st, "M": cm, "P": it("pvc_fluid_pipe"), "T": it("pvc_fluid_tank")}, "acid_etcher")
    shaped("compressed_acid_etcher", ["GMG", "SBS", "GSG"],
           {"G": tg("gated/gears/steel"), "M": cm, "S": it("steel_sheet_block"), "B": it("acid_etcher")},
           "compressed_acid_etcher")
    shaped("parallel_acid_etcher", ["BBB", "SMS", " C "],
           {"B": it("acid_etcher"), "S": st, "M": pm, "C": it("steel_casing")}, "parallel_acid_etcher")
    shapeless("routed_acid_etcher", [it("parallel_acid_etcher"), it("logistics_node"), lm], "routed_acid_etcher")

    shaped("cryo_quench_chamber", ["SMS", "ITI", "S S"],
           {"S": st, "M": cm, "I": it("minecraft:blue_ice"), "T": it("steel_fluid_tank")}, "cryo_quench_chamber")
    shaped("compressed_cryo_quench_chamber", ["GMG", "SBS", "GSG"],
           {"G": tg("gated/gears/steel"), "M": cm, "S": it("steel_sheet_block"), "B": it("cryo_quench_chamber")},
           "compressed_cryo_quench_chamber")

    shaped("solvent_extractor", ["BMB", "PTK", " B "],
           {"B": bz, "M": tm, "P": it("create:mechanical_mixer"), "T": it("bronze_fluid_tank"), "K": it("create:shaft")},
           "solvent_extractor")
    shaped("compressed_solvent_extractor", ["GMG", "SBS", "GSG"],
           {"G": tg("gated/gears/bronze"), "M": tm, "S": it("bronze_sheet_block"), "B": it("solvent_extractor")},
           "compressed_solvent_extractor")
    shaped("parallel_solvent_extractor", ["BBB", "SMS", " C "],
           {"B": it("solvent_extractor"), "S": bz, "M": pm, "C": it("bronze_casing")}, "parallel_solvent_extractor")
    shapeless("routed_solvent_extractor", [it("parallel_solvent_extractor"), it("logistics_node"), lm],
              "routed_solvent_extractor")

    shaped("discharge_lamp", [" B ", "BGB", " P "],
           {"B": bz, "G": it("minecraft:glass"), "P": it("create:fluid_pipe")}, "discharge_lamp", 2)
    shaped("greenhouse_diffuser", ["BGB", "BTB", " M "],
           {"B": bz, "G": it("minecraft:bone_meal"), "T": it("bronze_fluid_tank"), "M": tm}, "greenhouse_diffuser")
    shaped("cryo_diffuser", ["SIS", "STS", " M "],
           {"S": st, "I": it("dry_ice"), "T": it("steel_fluid_tank"), "M": tm}, "cryo_diffuser")

    # Lang entries
    lang_entries = {
        "block.createevenmorerecipes.catalytic_reformer": "Catalytic Reformer",
        "block.createevenmorerecipes.catalytic_reformer.tooltip.summary": "Upgrades Naphtha, Methanol, Fuel Oil, and Coal Tar into _Gasoline_ and aromatics over a _Zeolite Catalyst_.",
        "block.createevenmorerecipes.compressed_catalytic_reformer": "Compressed Catalytic Reformer",
        "block.createevenmorerecipes.compressed_catalytic_reformer.tooltip.summary": "A _2x faster_ Catalytic Reformer with 8x tank capacity that completes up to _16 runs_ per cycle.",
        "block.createevenmorerecipes.gas_turbine": "Gas Turbine",
        "block.createevenmorerecipes.gas_turbine.tooltip.summary": "Burns fuel gases (Fuel Gas, Petroleum Gas, Hydrogen, Coal/Wood Gas, Natural Gas, LPG) and liquid Kerosene or Jet Fuel for _8192 SU at 64 RPM_. Supply _Oxygen_ for _1.5x_ capacity.",
        "block.createevenmorerecipes.compressed_gas_turbine": "Compressed Gas Turbine",
        "block.createevenmorerecipes.compressed_gas_turbine.tooltip.summary": "High-output Gas Turbine delivering _8x stress capacity_ with 8x tanks and Oxygen overdrive.",
        "block.createevenmorerecipes.oxygen_injector": "Oxygen Injector",
        "block.createevenmorerecipes.oxygen_injector.tooltip.summary": "Injects _Oxygen_ or _Liquid Oxygen_ into Blast Furnace Tuyeres, Bessemer Converters, Hot Blast Stoves, and Steel Crucibles for _+150°C_ and _+50%% speed_.",
        "block.createevenmorerecipes.liquid_sprayer": "Liquid Sprayer",
        "block.createevenmorerecipes.liquid_sprayer.tooltip.summary": "Applies _Liquid Concrete_, _Bitumen_ (Asphalt), _Varnish_, or _Liquid Fertilizer_ in-world or mounted on a _contraption_.",
        "block.createevenmorerecipes.acid_etcher": "Acid Etching Bath",
        "block.createevenmorerecipes.acid_etcher.tooltip.summary": "PVC-lined bath for _Quartz polishing_, stone etching, _Redstone_ processing, and stripping enchantments with _Hydrochloric Acid_.",
        "block.createevenmorerecipes.compressed_acid_etcher": "Compressed Acid Etching Bath",
        "block.createevenmorerecipes.compressed_acid_etcher.tooltip.summary": "A _2x faster_ Acid Etching Bath with 8x tank capacity and 16-run batching.",
        "block.createevenmorerecipes.parallel_acid_etcher": "Parallel Acid Etching Bath",
        "block.createevenmorerecipes.parallel_acid_etcher.tooltip.summary": "Three-lane Acid Etching row sharing a _12000 mB_ bath.",
        "block.createevenmorerecipes.parallel_acid_etcher_lane": "Parallel Acid Etching Bath",
        "block.createevenmorerecipes.routed_acid_etcher": "Routed Acid Etching Bath",
        "block.createevenmorerecipes.routed_acid_etcher.tooltip.summary": "Three-lane Acid Etching row with per-lane _package routing_.",
        "block.createevenmorerecipes.routed_acid_etcher_lane": "Routed Acid Etching Bath",
        "block.createevenmorerecipes.cryo_quench_chamber": "Cryo-Quench Chamber",
        "block.createevenmorerecipes.cryo_quench_chamber.tooltip.summary": "Sub-zero quenching chamber for _Hardened Steel_, _Frost Quartz_, and ice using _Chilled Brine_ or _Liquid Nitrogen_. _+50%% speed_ beside a Frozen Cold Plate.",
        "block.createevenmorerecipes.compressed_cryo_quench_chamber": "Compressed Cryo-Quench Chamber",
        "block.createevenmorerecipes.compressed_cryo_quench_chamber.tooltip.summary": "A _2x faster_ Cryo-Quench Chamber with 8x tanks and 16-run batching.",
        "block.createevenmorerecipes.solvent_extractor": "Solvent Extractor",
        "block.createevenmorerecipes.solvent_extractor.tooltip.summary": "Extracts oils, waxes, _Rosin_, and dyes from _Oil Sludge_, _Shale Ash_, wood, and plants using industrial solvents. _+50%% speed_ when heated.",
        "block.createevenmorerecipes.compressed_solvent_extractor": "Compressed Solvent Extractor",
        "block.createevenmorerecipes.compressed_solvent_extractor.tooltip.summary": "A _2x faster_ Solvent Extractor with 8x tanks and 16-run batching.",
        "block.createevenmorerecipes.parallel_solvent_extractor": "Parallel Solvent Extractor",
        "block.createevenmorerecipes.parallel_solvent_extractor.tooltip.summary": "Three-lane kinetic Solvent Extractor row.",
        "block.createevenmorerecipes.parallel_solvent_extractor_lane": "Parallel Solvent Extractor",
        "block.createevenmorerecipes.routed_solvent_extractor": "Routed Solvent Extractor",
        "block.createevenmorerecipes.routed_solvent_extractor.tooltip.summary": "Three-lane kinetic Solvent Extractor row with per-lane _package routing_.",
        "block.createevenmorerecipes.routed_solvent_extractor_lane": "Routed Solvent Extractor",
        "block.createevenmorerecipes.discharge_lamp": "Multi-Gas Discharge Lamp",
        "block.createevenmorerecipes.discharge_lamp.tooltip.summary": "Glows in different colors based on gas: _Argon_ (violet), _Nitrogen_ (blue), _Chlorine_ (green), _Ammonia_ (cyan), _LPG_ (amber).",
        "block.createevenmorerecipes.greenhouse_diffuser": "Greenhouse Diffuser",
        "block.createevenmorerecipes.greenhouse_diffuser.tooltip.summary": "Emits _Carbon Dioxide_ or _Ammonia_ (2x boost) to speed up nearby crops, saplings, and _Verdant Quartz_.",
        "block.createevenmorerecipes.cryo_diffuser": "Cryo Diffuser",
        "block.createevenmorerecipes.cryo_diffuser.tooltip.summary": "Consumes _Dry Ice_ or _Liquid Nitrogen_ to freeze nearby water, cool entities, and boost adjacent _Bulk Freezing_ fans.",
        "createevenmorerecipes.recipe.reforming": "Catalytic Reforming",
        "createevenmorerecipes.recipe.acid_etching": "Acid Etching",
        "createevenmorerecipes.recipe.cryo_quenching": "Cryo-Quenching",
        "createevenmorerecipes.recipe.solvent_extracting": "Solvent Extraction",
        "createevenmorerecipes.fluids.gas_turbine.running": "Running (64 RPM)",
        "createevenmorerecipes.fluids.gas_turbine.idle": "Idle (needs fuel)",
        "createevenmorerecipes.fluids.gas_turbine.powered": "Shut off by redstone",
        "createevenmorerecipes.fluids.gas_turbine.oxygen_boost": "Oxygen Overdrive: x1.5 SU",
        "createevenmorerecipes.fluids.oxygen_injector.injecting": "Injecting Oxygen (+150°C, +50%% speed)",
        "createevenmorerecipes.fluids.oxygen_injector.no_target": "No metallurgical target in front",
        "createevenmorerecipes.fluids.oxygen_injector.idle": "Standby (target idle)",
        "createevenmorerecipes.fluids.oxygen_injector.powered": "Shut off by redstone",
        "createevenmorerecipes.fluids.sprayer.powered": "Shut off by redstone",
        "createevenmorerecipes.fluids.sprayer.dye": "Concrete Dye: %s",
        "createevenmorerecipes.fluids.etcher.status.etching": "Etching (%s%%)",
        "createevenmorerecipes.fluids.etcher.status.stalled": "Stalled (output full)",
        "createevenmorerecipes.fluids.etcher.status.missing_fluid": "Needs acid",
        "createevenmorerecipes.fluids.etcher.status.idle": "Idle",
        "createevenmorerecipes.fluids.greenhouse_diffuser.co2": "Diffusing CO2 (x1 growth)",
        "createevenmorerecipes.fluids.greenhouse_diffuser.ammonia": "Diffusing Ammonia (x2 growth)",
        "createevenmorerecipes.fluids.greenhouse_diffuser.idle": "Idle",
        "createevenmorerecipes.fluids.cryo_diffuser.cooling": "Cooling area",
        "createevenmorerecipes.fluids.cryo_diffuser.idle": "Idle",
    }

    lines = LANG.read_text().rstrip().split("\n")
    assert lines[-1] == "}"
    existing = {}
    for idx, line in enumerate(lines):
        if '": "' in line:
            k = line.split('"', 2)[1]
            existing[k] = idx
    add = []
    for k, v in lang_entries.items():
        if k in existing:
            comma = "," if lines[existing[k]].rstrip().endswith(",") else ""
            lines[existing[k]] = '  "%s": %s%s' % (k, json.dumps(v), comma)
        else:
            add.append((k, v))
    if add:
        if not lines[-2].rstrip().endswith(","):
            lines[-2] = lines[-2] + ","
        for i, (k, v) in enumerate(add):
            comma = "," if i < len(add) - 1 else ""
            lines.insert(-1, '  "%s": %s%s' % (k, json.dumps(v), comma))
    LANG.write_text("\n".join(lines) + "\n")
    print(f"Generated assets/recipes/tags for {len(own_blocks)} blocks + {len(lanes)} lanes.")


if __name__ == "__main__":
    build_assets()

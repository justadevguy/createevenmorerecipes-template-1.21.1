#!/usr/bin/env python3
"""Fluid Expansion III chat 4, Compressed tier: assets, recipes and lang of the ten Compressed twins of the chat 1-3 machines
(Compressed Hydro Turbine, Binary-Cycle Turbine, Redox Charger, Redox Discharger, Heat Pump, Atmospheric Water Generator, Ozone
Generator, Aquifer Well, Geothermal Well, and the Rain Barrel = Compressed Rain Catcher). Never hand-edit what it writes; rerun it
(idempotent, a rerun leaves git status clean). Needs Pillow.

It READS the files of the plain machines (blockstate, models, textures written by gen_fe3_power / gen_fe3_water / gen_fe3_earth /
gen_fe3_chem) and writes a Compressed copy of each: a gold-framed texture (`compressed_<texture>.png`), the models and blockstate
pointing at them, item model, loot table, pickaxe entry, `recipe/crafting/fluids3/tiers/<id>.json` and the lang block. Change a plain
machine's look, rerun the generators of chat 1-3 first and this one last.

Usage (from the repo root): python3 tools/fluids3/gen_fe3_tiers.py
Numbers quoted in the lang come from fluids3/Tiered (FACTOR 8) and the block entities: change both together.
"""

import json
from pathlib import Path

from PIL import Image

ROOT = Path(__file__).resolve().parent.parent.parent
ASSETS = ROOT / "src/main/resources/assets/createevenmorerecipes"
DATA = ROOT / "src/main/resources/data/createevenmorerecipes"
MC_TAGS = ROOT / "src/main/resources/data/minecraft/tags/block"
TEX = ASSETS / "textures/block/fluids3"
LANG = ASSETS / "lang/en_us.json"
MOD = "createevenmorerecipes"

LIGHT = (0xF2, 0xCC, 0x6A, 255)
DARK = (0x8E, 0x62, 0x18, 255)
RIVET = (0xFF, 0xEE, 0xA0, 255)

# base id, Compressed id, display name, sheet block of the recipe, short description of what scales
MACHINES = [
    ("hydro_turbine", "compressed_hydro_turbine", "Compressed Hydro Turbine", "steel", "generator"),
    ("binary_cycle_turbine", "compressed_binary_cycle_turbine", "Compressed Binary-Cycle Turbine", "steel", "generator"),
    ("redox_discharger", "compressed_redox_discharger", "Compressed Redox Discharger", "steel", "generator"),
    ("redox_charger", "compressed_redox_charger", "Compressed Redox Charger", "steel", "consumer"),
    ("heat_pump", "compressed_heat_pump", "Compressed Heat Pump", "steel", "consumer"),
    ("atmospheric_water_generator", "compressed_atmospheric_water_generator", "Compressed Atmospheric Water Generator", "bronze", "consumer"),
    ("ozone_generator", "compressed_ozone_generator", "Compressed Ozone Generator", "steel", "consumer"),
    ("aquifer_well", "compressed_aquifer_well", "Compressed Aquifer Well", "steel", "well"),
    ("geothermal_well", "compressed_geothermal_well", "Compressed Geothermal Well", "steel", "well"),
    ("rain_catcher", "rain_barrel", "Rain Barrel", "bronze", "barrel"),
]


def write_json(path, data):
    path.parent.mkdir(parents=True, exist_ok=True)
    path.write_text(json.dumps(data, indent=2) + "\n")


def compressed_name(base_id, new_id, tex):
    """Texture / model name of the Compressed twin: the Rain Barrel's files start with rain_barrel."""
    return "compressed_" + tex if new_id.startswith("compressed_") else tex.replace(base_id, new_id, 1) if tex.startswith(base_id) else "rain_barrel_" + tex


def frame(src):
    """A gold frame (light top/left, dark bottom/right) and rivets in the corners, only over opaque pixels."""
    img = src.convert("RGBA")
    w, h = img.size
    px, base = img.load(), src.convert("RGBA").load()

    def put(x, y, colour):
        if 0 <= x < w and 0 <= y < h and base[x, y][3] > 0:
            px[x, y] = colour

    for x in range(w):
        put(x, 0, LIGHT)
        put(x, h - 1, DARK)
    for y in range(h):
        put(0, y, LIGHT)
        put(w - 1, y, DARK)
    for x, y in ((1, 1), (w - 2, 1), (1, h - 2), (w - 2, h - 2)):
        put(x, y, RIVET)
    return img


def model_names(blockstate):
    out = []
    for variant in blockstate["variants"].values():
        if variant["model"] not in out:
            out.append(variant["model"])
    return out


def build_assets(base_id, new_id):
    state = json.loads((ASSETS / "blockstates" / (base_id + ".json")).read_text())
    prefix = "%s:block/fluids3/" % MOD
    textures = {}

    def tex_name(tex):
        return compressed_name(base_id, new_id, tex)

    def new_model(model):
        return prefix + tex_name(model[len(prefix):])

    for model in model_names(state):
        name = model[len(prefix):]
        doc = json.loads((ASSETS / "models/block/fluids3" / (name + ".json")).read_text())
        for key, ref in doc.get("textures", {}).items():
            path = ref.split("block/", 1)[1]  # fluids3/<tex> or another folder (the wells use oil/wellhead_top)
            tex = path.split("/")[-1]
            textures[path] = tex_name(tex)
            doc["textures"][key] = prefix + tex_name(tex)
        write_json(ASSETS / "models/block/fluids3" / (tex_name(name) + ".json"), doc)
    for src, dst in textures.items():
        out = TEX / (dst + ".png")
        out.parent.mkdir(parents=True, exist_ok=True)
        frame(Image.open(ASSETS / "textures/block" / (src + ".png"))).save(out)
    for variant in state["variants"].values():
        variant["model"] = new_model(variant["model"])
    write_json(ASSETS / "blockstates" / (new_id + ".json"), state)
    write_json(ASSETS / "models/item" / (new_id + ".json"), {"parent": "%s:block/fluids3/%s" % (MOD, new_id)})
    write_json(DATA / ("loot_table/blocks/%s.json" % new_id), {
        "type": "minecraft:block",
        "pools": [{"rolls": 1, "entries": [{"type": "minecraft:item", "name": "%s:%s" % (MOD, new_id)}],
                   "conditions": [{"condition": "minecraft:survives_explosion"}]}]})


def pickaxe():
    path = MC_TAGS / "mineable/pickaxe.json"
    doc = json.loads(path.read_text())
    new = ["%s:%s" % (MOD, m[1]) for m in MACHINES if "%s:%s" % (MOD, m[1]) not in doc["values"]]
    if new:
        doc["values"] = sorted(doc["values"] + new)  # other generators sort this file
        write_json(path, doc)


def recipes():
    for base_id, new_id, _name, sheet, _kind in MACHINES:
        write_json(DATA / "recipe/crafting/fluids3/tiers" / (new_id + ".json"), {
            "type": "minecraft:crafting_shaped", "category": "misc",
            "pattern": ["SMS", " X ", "S S"],
            "key": {"S": {"item": "%s:%s_sheet_block" % (MOD, sheet)}, "M": {"item": MOD + ":thermal_mechanism"},
                    "X": {"item": "%s:%s" % (MOD, base_id)}},
            "result": {"count": 1, "id": "%s:%s" % (MOD, new_id)}})


K = MOD + "."
B = "block.%s." % MOD

GENERATOR_BODY = {
    "hydro_turbine": "_800 mB_ of water a second spin it at _32 RPM_ with _1024 SU per RPM_ (32768 SU); _600 mB_ a second leave through the tailwater tank",
    "binary_cycle_turbine": "_160 mB_ of Geothermal Brine (or _128 mB_ of steam) a second spin it at _64 RPM_ with _768 SU per RPM_ (49152 SU, 73728 SU on steam)",
    "redox_discharger": "_800 mB_ of Charged Electrolyte a second spin it at _64 RPM_ with _560 SU per RPM_ (35840 SU)",
}


def summary(base_id, kind):
    if kind == "generator":
        return ("The _Compressed_ %s: _8x_ the tanks and _8x_ the flow for _8x_ the stress capacity, so the same efficiency in an eighth of the space. %s. "
                % (base_id.replace("_", " ").title().replace("Binary Cycle", "Binary-Cycle"), GENERATOR_BODY[base_id]))
    if kind == "consumer":
        return "The _Compressed_ %s: _8x_ the tanks and _8x_ the output for _8x_ the stress per RPM, so the same efficiency in an eighth of the space. Same minimum speed as the plain machine." % base_id.replace("_", " ").title()
    if kind == "well":
        return "The _Compressed_ %s: pumps _8x_ as fast (up to _%s mB_ a second at richness 1) into a _64,000 mB_ tank. Still only one active well of its kind per chunk (a plain well in the same chunk shares that claim)." % (
            base_id.replace("_", " ").title(), "1600" if base_id == "aquifer_well" else "960")
    return "A _Rain Catcher_ in a barrel: a _32,000 mB_ tank that fills _8x_ as fast (160 mB a second in rain, 320 in a storm) with the same open-sky rule."


def lang():
    data = json.loads(LANG.read_text(encoding="utf-8"))
    for base_id, new_id, name, sheet, kind in MACHINES:
        data[B + new_id] = name
        data[B + new_id + ".tooltip.summary"] = summary(base_id, kind)
        data[B + new_id + ".tooltip.condition1"] = "Crafted from the plain machine"
        data[B + new_id + ".tooltip.behaviour1"] = ("Compressed machine: a Thermal Mechanism and four %s Sheet Blocks around it. Works like the plain machine otherwise."
                                                    % sheet.title())
    data[K + "info.fluids3.compressed_power"] = (
        "A Compressed twin from Fluid Expansion III: a plain machine with a Thermal Mechanism and four Sheet Blocks (Steel, or Bronze for the "
        "Atmospheric Water Generator and the Rain Catcher). 8x the tanks and 8x the throughput for 8x the stress (generators: 8x the stress "
        "capacity), so the efficiency is the same and the machine is an eighth of the size. The Redox pair still returns 70 percent. "
        "Wells pump 8x as fast; the Rain Catcher's Compressed twin is the Rain Barrel.")
    LANG.write_text(json.dumps(data, indent=2) + "\n", encoding="utf-8")


if __name__ == "__main__":
    for base, new, *_ in MACHINES:
        build_assets(base, new)
    pickaxe()
    recipes()
    lang()
    print("ok: %d Compressed machines" % len(MACHINES))

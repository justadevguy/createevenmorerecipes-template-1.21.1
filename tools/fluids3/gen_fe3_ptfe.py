#!/usr/bin/env python3
"""Fluid Expansion III chat 2: assets, recipes, tags and lang of the PTFE and Compressed PTFE fluid tiers (tank, pipe,
encased pipe, glass pipe, pump, smart pipe, valve; no steam engine). Never hand-edit what it writes; rerun it (idempotent).
Needs Pillow. Run tools/smart_pump/gen_smart_pump_assets.py afterwards (its PREFIXES list has ptfe_ / compressed_ptfe_).

Usage (from the repo root): python3 tools/fluids3/gen_fe3_ptfe.py

Textures: every texture of the Steel (and Compressed Steel) fluid tank and pipe sets is recoloured onto the PTFE ramp (milky
mint-white, `#7E968E` shadow .. `#EEFAF6` highlight), the same way as tools/fluids/gen_pvc_textures.py (grey pixels only,
luminance stretched over the 1st-99th percentile of the set). Models, blockstates, item models and loot tables are the
(Compressed) Galvanized ones with `galvanized_` -> `ptfe_`. Recipes: recipe/crafting/fluids3/ptfe/*.json and
recipe/crafting/smart_pump/{,compressed_}ptfe_smart_mechanical_pump.json. Tags: mineable/pickaxe, smart_mechanical_pumps,
fluids3_items (appended once). Lang: block names and the tier tooltips (numbers from FluidTier.Material.PTFE: grade 2,
melts above 590 K, corrosion resistance 3).
"""

import json
from pathlib import Path

from PIL import Image

ROOT = Path(__file__).resolve().parent.parent.parent
ASSETS = ROOT / "src/main/resources/assets/createevenmorerecipes"
DATA = ROOT / "src/main/resources/data/createevenmorerecipes"
MC_TAGS = ROOT / "src/main/resources/data/minecraft/tags/block"
TEXTURES = ASSETS / "textures"
LANG = ASSETS / "lang/en_us.json"
MOD = "createevenmorerecipes"
FOLDERS = ("fluid_tank", "fluid_pipe")
BLOCKS = ("encased_fluid_pipe", "fluid_pipe", "fluid_tank", "fluid_valve", "glass_fluid_pipe", "mechanical_pump",
          "smart_fluid_pipe")
ITEMS = ("fluid_pipe", "fluid_tank", "fluid_valve", "mechanical_pump", "smart_fluid_pipe")
MODEL_DIRS = ("encased_fluid_pipe", "fluid_pipe", "fluid_tank", "fluid_valve", "mechanical_pump", "smart_fluid_pipe")
GREY_SPREAD = 40
RAMP = [(0.0, (0x7E, 0x96, 0x8E)), (1 / 3, (0xA8, 0xC4, 0xBA)), (2 / 3, (0xCE, 0xE4, 0xDC)), (1.0, (0xEE, 0xFA, 0xF6))]
# (prefix of the new tier, galvanized source prefix, steel texture source prefix)
SETS = (("ptfe_", "galvanized_", "steel_"), ("compressed_ptfe_", "compressed_galvanized_", "compressed_steel_"))


def luminance(rgb):
    r, g, b = rgb[:3]
    return (0.299 * r + 0.587 * g + 0.114 * b) / 255.0


def is_grey(p):
    return max(p[:3]) - min(p[:3]) <= GREY_SPREAD


def ramp_colour(t):
    t = max(0.0, min(1.0, t))
    for (p0, c0), (p1, c1) in zip(RAMP, RAMP[1:]):
        if t <= p1:
            f = (t - p0) / (p1 - p0)
            return tuple(round(a + (b - a) * f) for a, b in zip(c0, c1))
    return RAMP[-1][1]


def recolour_set(pairs):
    images = [(Image.open(src).convert("RGBA"), dst) for src, dst in pairs]
    lums = sorted(luminance(p) for img, _ in images for p in img.getdata() if p[3] > 0 and is_grey(p))
    lo = lums[int(len(lums) * 0.01)]
    hi = lums[min(len(lums) - 1, int(len(lums) * 0.99))]
    span = (hi - lo) or 1.0
    for img, dst in images:
        out = Image.new("RGBA", img.size)
        src_px, px = img.load(), out.load()
        for y in range(img.height):
            for x in range(img.width):
                p = src_px[x, y]
                px[x, y] = (ramp_colour((luminance(p) - lo) / span) + (p[3],)) if p[3] > 0 and is_grey(p) else p
        dst.parent.mkdir(parents=True, exist_ok=True)
        out.save(dst)


def write_json(path, data):
    path.parent.mkdir(parents=True, exist_ok=True)
    path.write_text(json.dumps(data, indent=2) + "\n")


def copy_text(src, dst, old, new):
    dst.parent.mkdir(parents=True, exist_ok=True)
    dst.write_text(src.read_text().replace(old, new))


def assets():
    n = 0
    for prefix, galv, steel in SETS:
        pairs = []
        for folder in FOLDERS:
            for src in sorted((TEXTURES / "block" / (steel + folder)).glob("*.png")):
                pairs.append((src, TEXTURES / "block" / (prefix + folder) / src.name))
        recolour_set(pairs)
        n += len(pairs)
        # compressed_galvanized_x -> compressed_ptfe_x, galvanized_x -> ptfe_x
        old, new = "galvanized_", "ptfe_"
        for b in BLOCKS:
            copy_text(ASSETS / "blockstates" / (galv + b + ".json"), ASSETS / "blockstates" / (prefix + b + ".json"), old, new)
            copy_text(DATA / "loot_table/blocks" / (galv + b + ".json"), DATA / "loot_table/blocks" / (prefix + b + ".json"), old, new)
        for i in ITEMS:
            copy_text(ASSETS / "models/item" / (galv + i + ".json"), ASSETS / "models/item" / (prefix + i + ".json"), old, new)
        for d in MODEL_DIRS:
            base = ASSETS / "models/block" / (galv + d)
            for src in sorted(base.rglob("*.json")):
                copy_text(src, ASSETS / "models/block" / (prefix + d) / src.relative_to(base), old, new)
    return n


# ---- recipes --------------------------------------------------------------------------------------------------------

def m(i):
    return "%s:%s" % (MOD, i)


def it(i):
    return {"item": i}


TI_PLATE = {"tag": m("gated/plates/titanium")}
SHEET = it(m("ptfe_sheet"))


def shapeless(name, ingredients, result, count=1, folder="crafting/fluids3/ptfe"):
    write_json(DATA / "recipe" / folder / (name + ".json"), {
        "type": "minecraft:crafting_shapeless", "category": "misc", "ingredients": ingredients,
        "result": {"count": count, "id": result}})


def recipes():
    # Base PTFE: Create's copper block lined with PTFE Sheet.
    shapeless("ptfe_fluid_pipe", [it("create:fluid_pipe"), it("create:fluid_pipe"), SHEET], m("ptfe_fluid_pipe"), 2)
    for part in ("fluid_tank", "mechanical_pump", "fluid_valve", "smart_fluid_pipe"):
        shapeless("ptfe_" + part, [it("create:" + part), SHEET, SHEET], m("ptfe_" + part))
    # Compressed PTFE: PTFE-lined Titanium (the titanium plate carries the Titanium gate).
    write_json(DATA / "recipe/crafting/fluids3/ptfe/compressed_ptfe_fluid_pipe.json", {
        "type": "minecraft:crafting_shaped", "category": "misc", "pattern": ["PPP", "PTP", "PPP"],
        "key": {"P": it(m("ptfe_fluid_pipe")), "T": TI_PLATE}, "result": {"count": 8, "id": m("compressed_ptfe_fluid_pipe")}})
    for part in ("fluid_tank", "mechanical_pump", "fluid_valve", "smart_fluid_pipe"):
        shapeless("compressed_ptfe_" + part, [it(m("ptfe_" + part)), TI_PLATE, SHEET, SHEET], m("compressed_ptfe_" + part))
    for prefix in ("ptfe_", "compressed_ptfe_"):
        shapeless(prefix + "smart_mechanical_pump", [it(m(prefix + "mechanical_pump")), it(m(prefix + "smart_fluid_pipe"))],
                  m(prefix + "smart_mechanical_pump"), folder="crafting/smart_pump")


# ---- tags -----------------------------------------------------------------------------------------------------------

def append_tag(path, ids):
    doc = json.loads(path.read_text()) if path.exists() else {"values": []}
    changed = False
    for full in ids:
        if full not in doc["values"]:
            doc["values"].append(full)
            changed = True
    if changed or not path.exists():
        write_json(path, doc)


def all_blocks():
    return [m(p + b) for p, _, _ in SETS for b in BLOCKS + ("smart_mechanical_pump",)]


def tags():
    append_tag(MC_TAGS / "mineable/pickaxe.json", all_blocks())
    append_tag(DATA / "tags/item/smart_mechanical_pumps.json", [m("ptfe_smart_mechanical_pump"), m("compressed_ptfe_smart_mechanical_pump")])


# ---- lang -----------------------------------------------------------------------------------------------------------

NAMES = {"fluid_tank": "%s Fluid Tank", "fluid_pipe": "%s Fluid Pipe", "encased_fluid_pipe": "Encased %s Fluid Pipe",
         "glass_fluid_pipe": "%s Glass Fluid Pipe", "mechanical_pump": "%s Mechanical Pump",
         "smart_fluid_pipe": "%s Smart Fluid Pipe", "fluid_valve": "%s Fluid Valve",
         "smart_mechanical_pump": "%s Smart Mechanical Pump"}
PLAIN = {"fluid_tank": "Fluid Tank", "fluid_pipe": "Fluid Pipe", "mechanical_pump": "Mechanical Pump",
         "smart_fluid_pipe": "Smart Fluid Pipe", "fluid_valve": "Fluid Valve"}


def lang():
    data = json.loads(LANG.read_text(encoding="utf-8"))
    b = "block.%s." % MOD
    for prefix, title, grade in (("ptfe_", "PTFE", "twice"), ("compressed_ptfe_", "Compressed PTFE", "20 times")):
        for part, fmt in NAMES.items():
            data[b + prefix + part] = fmt % title
        for part, plain in PLAIN.items():
            key = b + prefix + part + ".tooltip"
            data[key + ".summary"] = ("A _fluoropolymer_-lined %s: %s the capacity and strength of Create's copper one, gas-tight, and the "
                                      "_only_ fluid block that holds _superacids_ (Fluorine, Fluorosulfuric Acid) without corroding." % (plain, grade))
            data[key + ".condition1"] = "When holding a fluid hotter than 590 K"
            data[key + ".behaviour1"] = "Melts away on a random tick and leaves a _PTFE Sheet_."
        src = b + "titanium_smart_mechanical_pump.tooltip"
        for k in [k for k in data if k.startswith(src)]:
            data[k.replace("titanium_", prefix, 1)] = data[k]
    LANG.write_text(json.dumps(data, indent=2) + "\n", encoding="utf-8")


if __name__ == "__main__":
    n = assets()
    recipes()
    tags()
    lang()
    print("PTFE tiers: %d textures" % n)

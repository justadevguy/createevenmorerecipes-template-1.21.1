#!/usr/bin/env python3
"""Fluid Expansion III chat 2, Exotic Chemistry: items, the (Compressed) Titanium Chemical Reactor and the Ozone Generator, and the
chemistry recipes (fluorine, superacids, PTFE, ozone, syngas). Never hand-edit what it writes; rerun it (idempotent, a rerun leaves
git status clean). Needs Pillow. The PTFE fluid tiers are tools/fluids3/gen_fe3_ptfe.py; the Gasifier, Fischer-Tropsch Reactor and
the Scrubber Tower's fluorite recipe are frame recipes in tools/industry3/gen_industry3_assets.py.

Usage (from the repo root): python3 tools/fluids3/gen_fe3_chem.py

Writes: textures/item/fluids3/{fluorite,ptfe_resin,ptfe_sheet,ptfe_tape}.png (recoloured from ember_quartz, polyethylene_pellets,
plastic_sheet; the tape is drawn), textures/block/fluids3/{titanium_reactor_*,compressed_titanium_reactor_*,ozone_generator_*}.png,
models/block/fluids3/*.json, blockstates, item models, loot tables, mineable/pickaxe (appended once), tags/item/pipe_patches.json,
recipe/{crafting,reacting,electrolyzing,polymerizing,pressing,stamping,distilling}/fluids3/chem/*.json and one block of lang keys
(names, tooltips, goggles, JEI info pages). Numbers quoted in the lang come from OzoneGeneratorBlockEntity,
TitaniumReactorBlockEntity, ChemFuels and the recipes below: change both together.
"""

import json
import random
import sys
from pathlib import Path

from PIL import Image

ROOT = Path(__file__).resolve().parent.parent.parent
sys.path.insert(0, str(ROOT / "tools/workshop"))
sys.path.insert(0, str(ROOT / "tools/fluids"))
from workshop_common import box  # noqa: E402
import gen_oil_blocks as oil  # noqa: E402  (plate, band, grille, disc)

ASSETS = ROOT / "src/main/resources/assets/createevenmorerecipes"
DATA = ROOT / "src/main/resources/data/createevenmorerecipes"
MC_TAGS = ROOT / "src/main/resources/data/minecraft/tags/block"
TEX = ASSETS / "textures"
LANG = ASSETS / "lang/en_us.json"
MOD = "createevenmorerecipes"
ITEMS = ["fluorite", "ptfe_resin", "ptfe_sheet", "ptfe_tape"]
BLOCKS = ["titanium_chemical_reactor", "compressed_titanium_chemical_reactor", "ozone_generator"]

TITANIUM = [(0x46, 0x4A, 0x5A), (0x74, 0x7A, 0x8E), (0xA0, 0xA8, 0xBA), (0xCC, 0xD2, 0xE0)]
PTFE = [(0x8E, 0xA4, 0x9C), (0xC0, 0xD6, 0xCE), (0xE0, 0xEE, 0xE8), (0xF8, 0xFF, 0xFC)]
FLUORITE = [(0x3A, 0x1E, 0x5A), (0x6A, 0x3C, 0x9C), (0x8C, 0x6C, 0xD0), (0x9C, 0xE8, 0xC8)]
OZONE = [(0x1E, 0x3A, 0x6A), (0x3C, 0x6C, 0xB4), (0x6C, 0x9C, 0xE4), (0xB8, 0xD8, 0xFF)]


def write_json(path, data):
    path.parent.mkdir(parents=True, exist_ok=True)
    path.write_text(json.dumps(data, indent=2) + "\n")


def save(rel, img):
    out = TEX / rel
    out.parent.mkdir(parents=True, exist_ok=True)
    img.save(out)


def lum(p):
    return (0.299 * p[0] + 0.587 * p[1] + 0.114 * p[2]) / 255.0


def ramp_at(ramp, t):
    t = max(0.0, min(1.0, t)) * (len(ramp) - 1)
    i = min(int(t), len(ramp) - 2)
    f = t - i
    return tuple(round(a + (b - a) * f) for a, b in zip(ramp[i], ramp[i + 1]))


def recolour(src, ramp, grey_only=False):
    """Every opaque pixel (or only the grey ones) mapped by its luminance, stretched over the image, onto the ramp."""
    img = Image.open(src).convert("RGBA")
    px = img.load()
    pick = [px[x, y] for y in range(img.height) for x in range(img.width)
            if px[x, y][3] > 0 and (not grey_only or max(px[x, y][:3]) - min(px[x, y][:3]) <= 40)]
    ls = sorted(lum(p) for p in pick) or [0.0, 1.0]
    lo, hi = ls[int(len(ls) * 0.02)], ls[min(len(ls) - 1, int(len(ls) * 0.98))]
    span = (hi - lo) or 1.0
    out = Image.new("RGBA", img.size)
    po = out.load()
    for y in range(img.height):
        for x in range(img.width):
            p = px[x, y]
            grey = max(p[:3]) - min(p[:3]) <= 40
            po[x, y] = (ramp_at(ramp, (lum(p) - lo) / span) + (p[3],)) if p[3] > 0 and (grey or not grey_only) else p
    return out


def tape():
    img = Image.new("RGBA", (16, 16), (0, 0, 0, 0))
    px = img.load()
    for y in range(16):
        for x in range(16):
            d = ((x - 7.5) ** 2 + (y - 7.5) ** 2) ** 0.5
            if 2.5 < d < 6.8:
                shade = 3 if (x + y) < 12 else 2 if d < 5 else 1
                px[x, y] = PTFE[shade] + (255,)
            elif 6.8 <= d < 7.6:
                px[x, y] = PTFE[0] + (255,)
            elif 1.6 < d <= 2.5:
                px[x, y] = (0x8A, 0x6A, 0x48, 255)  # cardboard core
    for x in range(10, 16):  # loose tail
        px[x, 13] = PTFE[2] + (255,)
        px[x, 14] = PTFE[1] + (255,)
    return img


def ozone_side():
    img = oil.plate(TITANIUM, 301)
    px = img.load()
    for y in range(3, 13):  # glass corona tube with a blue glow
        for x in range(4, 12):
            c = OZONE[2] if (x + y) % 5 else OZONE[3]
            px[x, y] = (OZONE[0] if x in (4, 11) or y in (3, 12) else c) + (255,)
    for y in range(4, 12):
        px[7, y] = (0xE8, 0xF4, 0xFF, 255)
        px[8, y] = (0xC8, 0xE0, 0xFF, 255)
    return img


def textures():
    save("item/fluids3/fluorite.png", recolour(TEX / "item/ember_quartz.png", FLUORITE))
    save("item/fluids3/ptfe_resin.png", recolour(TEX / "item/fluid_expansion/polyethylene_pellets.png", PTFE))
    save("item/fluids3/ptfe_sheet.png", recolour(TEX / "item/fluid_expansion/plastic_sheet.png", PTFE))
    save("item/fluids3/ptfe_tape.png", tape())
    for part in ("vessel", "band", "top"):
        save("block/fluids3/titanium_reactor_%s.png" % part,
             recolour(TEX / ("block/fluid_expansion/reactor_%s.png" % part), TITANIUM, grey_only=True))
        save("block/fluids3/compressed_titanium_reactor_%s.png" % part,
             recolour(TEX / ("block/compressed_fluids/compressed_chemical_reactor/%s_reactor_%s.png" % (part, part)), TITANIUM,
                      grey_only=True))
    save("block/fluids3/ozone_generator_side.png", ozone_side())
    save("block/fluids3/ozone_generator_top.png", oil.grille(TITANIUM, 302))
    save("block/fluids3/ozone_generator_end.png", oil.disc(TITANIUM, 303, OZONE[1]))


# ---- models, blockstates, items, loot ---------------------------------------------------------------------------------

def tex(name):
    return "%s:block/fluids3/%s" % (MOD, name)


def models():
    out = ASSETS / "models/block/fluids3"
    for block, base, prefix in (("titanium_chemical_reactor", "fluid_expansion/chemical_reactor", "titanium_reactor_"),
                                ("compressed_titanium_chemical_reactor", "compressed_fluids/compressed_chemical_reactor",
                                 "compressed_titanium_reactor_")):
        write_json(out / (block + ".json"), {"parent": "%s:block/%s" % (MOD, base), "textures": {
            "vessel": tex(prefix + "vessel"), "band": tex(prefix + "band"), "top": tex(prefix + "top"), "particle": tex(prefix + "band")}})
    side, top, end = tex("ozone_generator_side"), tex("ozone_generator_top"), tex("ozone_generator_end")
    write_json(out / "ozone_generator.json", {"textures": {"side": side, "top": top, "end": end, "particle": side}, "elements": [
        box((0, 0, 2), (16, 16, 14), {"north": "#end", "south": "#end", "east": "#side", "west": "#side", "up": "#top", "down": "#top"})]})


def blockstates():
    bs = ASSETS / "blockstates"
    m = lambda n: "%s:block/fluids3/%s" % (MOD, n)
    for block in BLOCKS[:2]:
        write_json(bs / (block + ".json"), {"variants": {"": {"model": m(block)}}})
    write_json(bs / "ozone_generator.json", {"variants": {
        "facing=%s" % f: ({"model": m("ozone_generator")} if y == 0 else {"model": m("ozone_generator"), "y": y})
        for f, y in (("north", 0), ("east", 90), ("south", 180), ("west", 270))}})


def items_and_loot():
    for item in ITEMS:
        write_json(ASSETS / ("models/item/%s.json" % item),
                   {"parent": "minecraft:item/generated", "textures": {"layer0": "%s:item/fluids3/%s" % (MOD, item)}})
    for block in BLOCKS:
        write_json(ASSETS / ("models/item/%s.json" % block), {"parent": "%s:block/fluids3/%s" % (MOD, block)})
        write_json(DATA / ("loot_table/blocks/%s.json" % block), {
            "type": "minecraft:block",
            "pools": [{"rolls": 1, "entries": [{"type": "minecraft:item", "name": "%s:%s" % (MOD, block)}],
                       "conditions": [{"condition": "minecraft:survives_explosion"}]}]})


def append_tag(path, ids):
    doc = json.loads(path.read_text()) if path.exists() else {"values": []}
    new = [i for i in ids if i not in doc["values"]]
    if new or not path.exists():
        doc["values"] += new
        write_json(path, doc)


def tags():
    append_tag(MC_TAGS / "mineable/pickaxe.json", ["%s:%s" % (MOD, b) for b in BLOCKS])
    append_tag(DATA / "tags/item/pipe_patches.json", ["%s:pipe_patch" % MOD, "%s:ptfe_tape" % MOD])


# ---- recipes --------------------------------------------------------------------------------------------------------

def m(i):
    return i if ":" in i else "%s:%s" % (MOD, i)


def item(i):
    return {"item": m(i)}


def tag(t):
    return {"tag": m(t)}


def fl(f, amount):
    return {"type": "neoforge:single", "fluid": m(f), "amount": amount}


def fo(f, amount):
    return {"id": m(f), "amount": amount}


def io(i, count=1, chance=None):
    r = {"id": m(i)}
    if count != 1:
        r["count"] = count
    if chance is not None:
        r["chance"] = chance
    return r


ZEOLITE = item("zeolite_catalyst")
REC = DATA / "recipe"


def processing(rtype, folder, name, ingredients, results, heat=None, time=200, catalyst=None, titanium=False, extra=None):
    doc = {"type": rtype}
    if heat:
        doc["heat_requirement"] = heat
    doc["processing_time"] = time
    if catalyst:
        doc["catalyst"] = catalyst
    if titanium:
        doc["titanium"] = True
    doc.update(extra or {})
    doc["ingredients"] = ingredients
    doc["results"] = results
    write_json(REC / folder / "fluids3/chem" / (name + ".json"), doc)


def reacting(name, ingredients, results, **kw):
    processing("%s:reacting" % MOD, "reacting", name, ingredients, results, **kw)


# (name, ingredients, results, keyword args): the plain Chemical Reactor recipes, then the Titanium-only ones.
REACTING = [
    ("fluorite_digestion", [item("fluorite"), fl("sulfuric_acid", 250)], [fo("hydrofluoric_acid", 500), io("gypsum")], {"heat": "heated"}),
    ("fluorite_from_concentrate", [fl("mineral_concentrate", 1000), fl("lime_water", 500)],
     [io("fluorite"), io("salt"), fo("spent_brine", 500)], {}),
    ("chloroform", [fl("natural_gas", 500), fl("chlorine", 1000)], [fo("chloroform", 250), fo("hydrochloric_acid", 500)], {"heat": "heated"}),
    ("ozone_disinfection", [fl("greywater", 1000), fl("ozone", 50)], [fo("potable_water", 900)], {}),
    ("ozonolysis", [fl("ethylene", 500), fl("ozone", 250)], [fo("formaldehyde", 500)], {}),
    ("water_gas_shift", [fl("syngas", 1000), fl("minecraft:water", 500)], [fo("crude_hydrogen", 700), fo("carbon_dioxide", 300)],
     {"heat": "heated", "catalyst": ZEOLITE}),
    ("syngas_methanol", [fl("syngas", 1000), fl("crude_hydrogen", 250)], [fo("methanol", 500)], {"heat": "superheated", "catalyst": ZEOLITE}),
    ("boudouard", [item("coke"), fl("carbon_dioxide", 500)], [fo("carbon_monoxide", 1000)], {"heat": "superheated"}),
    ("carbon_monoxide_shift", [fl("carbon_monoxide", 500), fl("minecraft:water", 500)], [fo("crude_hydrogen", 400), fo("carbon_dioxide", 400)],
     {"heat": "heated", "catalyst": ZEOLITE}),
    ("carbonylation", [fl("methanol", 500), fl("carbon_monoxide", 500)], [fo("acetic_acid", 750)], {"heat": "heated", "catalyst": ZEOLITE}),
    # Titanium Chemical Reactor only
    ("chlorodifluoromethane", [fl("chloroform", 250), fl("hydrofluoric_acid", 500)],
     [fo("chlorodifluoromethane", 250), fo("hydrochloric_acid", 250)], {"heat": "heated", "catalyst": ZEOLITE, "titanium": True}),
    ("tetrafluoroethylene", [fl("chlorodifluoromethane", 1000)], [fo("tetrafluoroethylene", 500), fo("hydrochloric_acid", 500)],
     {"heat": "superheated", "time": 300, "titanium": True}),
    ("fluorosulfuric_acid", [fl("hydrofluoric_acid", 500), fl("sulfuric_acid", 500), fl("fluorine", 100)], [fo("fluorosulfuric_acid", 500)],
     {"titanium": True}),
    ("superacid_regeneration", [fl("spent_superacid", 500), fl("fluorine", 100)], [fo("fluorosulfuric_acid", 400)], {"titanium": True}),
    ("superacid_isomerization", [fl("naphtha", 1000), fl("fluorosulfuric_acid", 25)], [fo("reformate", 900), fo("spent_superacid", 25)],
     {"heat": "heated", "titanium": True}),
    ("superacid_cracking", [fl("bitumen", 1000), fl("fluorosulfuric_acid", 50)], [fo("naphtha", 600), fo("spent_superacid", 50)],
     {"heat": "superheated", "titanium": True}),
    ("hf_alkylation", [fl("propylene", 500), fl("petroleum_gas", 500), fl("hydrofluoric_acid", 25)], [fo("alkylate", 1000)], {"titanium": True}),
]


def shaped(name, pattern, key, result=None, count=1, folder="crafting/fluids3/chem"):
    write_json(REC / folder / (name + ".json"), {
        "type": "minecraft:crafting_shaped", "category": "misc", "pattern": pattern, "key": key,
        "result": {"count": count, "id": m(result or name)}})


def recipes():
    for name, ings, res, kw in REACTING:
        reacting(name, ings, res, **kw)
    processing("%s:electrolyzing" % MOD, "electrolyzing", "fluorine", [fl("hydrofluoric_acid", 1000)],
               [fo("fluorine", 400), fo("crude_hydrogen", 400)])
    processing("%s:polymerizing" % MOD, "polymerizing", "ptfe_resin", [fl("tetrafluoroethylene", 500), fl("distilled_water", 250)],
               [io("ptfe_resin", 2)])
    write_json(REC / "pressing/fluids3/chem/ptfe_sheet.json", {
        "type": "create:pressing", "ingredients": [item("ptfe_resin")], "results": [io("ptfe_sheet")]})
    write_json(REC / "stamping/fluids3/chem/ptfe_sheet.json", {
        "type": "%s:stamping" % MOD, "die": m("plate_die"), "processing_time": 1, "ingredients": [item("ptfe_resin")],
        "results": [io("ptfe_sheet", 2)]})
    write_json(REC / "distilling/fluids3/chem/synthetic_crude.json", {
        "type": "%s:distilling" % MOD, "heat_requirement": "heated", "levels": [1, 2, 3, 4, 5], "item_levels": [1],
        "ingredients": [fl("synthetic_crude", 1000)],
        "results": [fo("base_oil", 150), fo("diesel", 350), fo("kerosene", 200), fo("naphtha", 200), fo("petroleum_gas", 100),
                    io("paraffin_wax", chance=0.5)],
        "processing_time": 200})
    write_json(REC / "crafting/fluids3/chem/ptfe_tape.json", {
        "type": "minecraft:crafting_shapeless", "category": "misc", "ingredients": [item("ptfe_sheet")],
        "result": {"count": 4, "id": m("ptfe_tape")}})
    shaped("titanium_chemical_reactor", ["PMP", "TXT", "PBP"],
           {"P": tag("gated/plates/titanium"), "M": item("chemical_mechanism"), "T": item("create:fluid_tank"),
            "X": item("chemical_reactor"), "B": tag("gated/bolts/titanium")})
    shaped("compressed_titanium_chemical_reactor", ["GMG", "SXS", "RSR"],
           {"S": item("titanium_sheet_block"), "X": item("titanium_chemical_reactor"), "M": item("chemical_mechanism"),
            "G": tag("gated/gears/titanium"), "R": tag("gated/bolts/titanium")})
    shaped("compressed_titanium_chemical_reactor_from_compressed", ["PMP", "TXT", "PBP"],
           {"P": tag("gated/plates/titanium"), "M": item("chemical_mechanism"), "T": item("titanium_sheet_block"),
            "X": item("compressed_chemical_reactor"), "B": tag("gated/bolts/titanium")}, result="compressed_titanium_chemical_reactor")
    shaped("ozone_generator", ["PGP", "EME", "PTP"],
           {"P": tag("gated/plates/steel"), "G": item("minecraft:glass_pane"), "E": item("copper_electrode"),
            "M": item("thermal_mechanism"), "T": item("create:fluid_pipe")})


# ---- lang -----------------------------------------------------------------------------------------------------------

K = MOD + "."
B = "block.%s." % MOD
I = "item.%s." % MOD
O = K + "fluids3.chem.ozone."
LANG_BLOCK = {
    I + "fluorite": "Fluorite",
    I + "ptfe_resin": "PTFE Resin",
    I + "ptfe_sheet": "PTFE Sheet",
    I + "ptfe_tape": "PTFE Tape",
    I + "ptfe_tape.tooltip.summary": "Works like a _Pipe Patch_: right-click a corroded fluid block to clear its corrosion. Four from one PTFE Sheet.",
    B + "titanium_chemical_reactor": "Titanium Chemical Reactor",
    B + "titanium_chemical_reactor.tooltip.summary": "A _Chemical Reactor_ with a titanium vessel. It runs _every_ reacting recipe, including the _Titanium-only_ ones (fluorine, superacids, refrigerants, TFE), and works _1.5x_ as fast.",
    B + "compressed_titanium_chemical_reactor": "Compressed Titanium Chemical Reactor",
    B + "compressed_titanium_chemical_reactor.tooltip.summary": "The _Compressed_ Titanium Chemical Reactor: Compressed Reactor tanks and batches, the Titanium-only recipes, and _1.5x_ speed on top.",
    B + "ozone_generator": "Ozone Generator",
    B + "ozone_generator.tooltip.summary": "A kinetic _corona discharge_ cell. Needs _32 RPM_ (12 SU per RPM). Turns _Oxygen_ (2 mB per mB) or _Compressed Air_ (10 mB per mB) piped in into _Ozone_ that pipes drain: _5 mB x RPM / 32_ a second.",
    B + "ozone_generator.tooltip.condition1": "Cold Plate",
    B + "ozone_generator.tooltip.behaviour1": "A Cold Plate beside it boosts the output (Chilled _1.5x_, Frozen _2.5x_, Cryogenic _3x_) and spends its fluid only while the generator works.",
    O + "slow": "Too slow: needs %s RPM",
    O + "full": "Ozone tank full",
    O + "no_feed": "Needs Oxygen or Compressed Air",
    O + "rate": "Making %s mB Ozone/s",
    K + "jei.reacting.titanium_only": "Titanium Reactor only",
    # JEI info pages
    K + "info.fluids3.fluorite": "Fluorite (calcium fluoride) is the start of the fluorine chain. A Scrubber Tower with a Mist Eliminator washes Fumarole Gas over Calcite into Fluorite, Hydrofluoric Acid and Carbon Dioxide; a Chemical Reactor precipitates it from Mineral Concentrate and Lime Water. Digest it in Sulfuric Acid (heated Chemical Reactor) for 500 mB of Hydrofluoric Acid and Gypsum.",
    K + "info.fluids3.ptfe_sheet": "PTFE (Teflon) chain: Natural Gas + Chlorine -> Chloroform (Chemical Reactor), Chloroform + Hydrofluoric Acid -> Chlorodifluoromethane, then pyrolysis -> Tetrafluoroethylene (both Titanium Chemical Reactor only). A Polymerizer turns 500 mB of Tetrafluoroethylene and 250 mB of Distilled Water into 2 PTFE Resin; press it into a PTFE Sheet (a Stamping Press with a Plate Die gives 2). Sheets line the PTFE fluid blocks; one sheet crafts into 4 PTFE Tape.",
    K + "info.fluids3.ptfe_tape": "PTFE Tape is a cheap Pipe Patch: right-click a corroded fluid block (rusting or leaking) to clear the corrosion, one tape per patch. Four from one PTFE Sheet.",
    K + "info.fluids3.titanium_chemical_reactor": "A Chemical Reactor (same tanks, heat, catalyst slot and Compressed batches) that also runs the recipes marked Titanium Reactor only: Hydrofluoric Acid and Fluorine chemistry, Fluorosulfuric Acid (a superacid) and its regeneration, superacid isomerization and cracking, HF alkylation, Chlorodifluoromethane and Tetrafluoroethylene. It works 1.5x as fast as the plain reactor. Its tanks never corrode. Plain and Compressed Chemical Reactors never see the Titanium-only recipes.",
    K + "info.fluids3.ozone_generator": "Needs 32 RPM (12 SU per RPM). Pipe Oxygen (2 mB per mB of Ozone) or Compressed Air (10 mB per mB) into its 4000 mB feed tank; every second it makes 5 mB x RPM / 32 of Ozone into a 4000 mB tank that pipes drain (40 mB/s at 256 RPM). A Cold Plate on any side multiplies the output: Chilled 1.5x, Frozen 2.5x, Cryogenic 3x. Ozone disinfects Greywater into Potable Water and splits Ethylene into Formaldehyde in a Chemical Reactor.",
    K + "info.fluids3.ptfe_tier": "PTFE fluid blocks (tank, pipe, pump, smart pipe, valve and the Smart Mechanical Pump) are grade 2: twice Create's copper capacity and pump strength, 20x for Compressed PTFE. They are gas-tight and the only fluid blocks that hold superacids (Fluorine, Fluorosulfuric Acid) without corroding: superacids corrode every metal tier and PVC at the strong-acid rate and eat copper, iron and bronze twice as fast. PTFE melts when a fluid hotter than 590 K gets into it (it leaves a PTFE Sheet). It has no steam engine.",
}


def lang():
    data = json.loads(LANG.read_text(encoding="utf-8"))
    data.update(LANG_BLOCK)
    LANG.write_text(json.dumps(data, indent=2) + "\n", encoding="utf-8")


if __name__ == "__main__":
    textures()
    models()
    blockstates()
    items_and_loot()
    tags()
    recipes()
    lang()
    print("ok: %d reacting recipes" % len(REACTING))

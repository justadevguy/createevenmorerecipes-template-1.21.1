#!/usr/bin/env python3
"""Generates the Oil Expansion chat 4 (heavy crude) assets, recipes, loot, tags, lang and advancements. Never hand-edit
them.

Usage (from the repo root, needs Pillow): python3 tools/fluids/gen_heavy.py

The Java is fluids/heavy/ (+ four ChemRecipe kinds); the two fluid textures and buckets come from gen_fluid_textures.py.
"""

import sys
from pathlib import Path

from PIL import Image

sys.path.insert(0, str(Path(__file__).resolve().parent))
sys.path.insert(0, str(Path(__file__).resolve().parents[1]))
import genlib as g
from gen_drilling import GREY, STEEL, item_art, plate

B = "block.%s." % g.MOD
I = "item.%s." % g.MOD
K = "%s." % g.MOD
TEX = "block/oil_expansion"
RED = ((40, 10, 10), (112, 30, 28), (150, 44, 38), (214, 96, 84))
MAGENTA = ((40, 10, 38), (108, 32, 104), (142, 44, 136), (210, 100, 200))
FLUIDS = {"deasphalted_oil": "Deasphalted Oil", "blown_bitumen": "Blown Bitumen"}
# id, title, casing band colour
MACHINES = (("hydrocracker", "Hydrocracker", (232, 120, 32)), ("visbreaker", "Visbreaker", (150, 40, 28)),
            ("propane_deasphalter", "Propane Deasphalter", (96, 170, 226)), ("bitumen_oxidiser", "Bitumen Oxidiser", (236, 196, 64)))
ROWS = ("parallel", "routed")
LUMPS = [
    "................",
    "................",
    "................",
    ".......bb.......",
    "......bccb......",
    "......bcdb......",
    "...bb.abbb.bb...",
    "..bccbaaaabccb..",
    "..bcdbbbbbbcdb..",
    "..abbbccbbbbba..",
    "...aabccdbaaa...",
    "....abbbbbba....",
    ".....aaaaaa.....",
    "................",
    "................",
    "................",
]


def tex(name):
    return "%s:%s/%s" % (g.MOD, TEX, name)


def banded(ramp, name, colour):
    """A casing plate with two bands in the unit's accent colour."""
    img = plate(ramp, name)
    px = img.load()
    for y in (3, 4, 11, 12):
        for x in range(1, 15):
            r, gr, b, a = px[x, y]
            px[x, y] = (int(r * 0.4 + colour[0] * 0.6), int(gr * 0.4 + colour[1] * 0.6), int(b * 0.4 + colour[2] * 0.6), a)
    return img


def textures():
    folder = g.ASSETS / "textures" / TEX
    for uid, _, colour in MACHINES:
        banded(GREY, uid, colour).save(folder / ("heavy_%s.png" % uid))
        banded(STEEL, "compressed_" + uid, colour).save(folder / ("heavy_compressed_%s.png" % uid))
    for tier, ramp in zip(ROWS, (RED, MAGENTA)):
        banded(ramp, tier, (232, 120, 32)).save(folder / ("heavy_%s_hydrocracker.png" % tier))
    dark = {"a": (0x0C, 0x0A, 0x09), "b": (0x22, 0x1C, 0x18), "c": (0x3A, 0x30, 0x28), "d": (0x6A, 0x5A, 0x4C)}
    item = g.ASSETS / "textures/item/oil_expansion/asphaltene.png"
    item_art(LUMPS, dark).save(item)
    g.flat_item("asphaltene", "%s:item/oil_expansion/asphaltene" % g.MOD)


def shape(uid):
    """One silhouette per unit; "#side" is the banded casing, "#drum" the plain steel."""
    if uid == "hydrocracker":          # a tall thick-walled reactor between flanges
        return [g.box((1, 0, 1), (15, 2, 15), "#drum"), g.box((3, 2, 3), (13, 14, 13), "#side"),
                g.box((1, 14, 1), (15, 16, 15), "#drum")]
    if uid == "visbreaker":            # a furnace box with tube bends on two faces
        return [g.box((1, 0, 1), (15, 12, 15), "#side"), g.box((0, 3, 4), (16, 5, 12), "#drum"),
                g.box((0, 8, 4), (16, 10, 12), "#drum"), g.box((5, 12, 5), (11, 16, 11), "#drum")]
    if uid == "propane_deasphalter":   # two settling drums joined at the top
        return [g.box((0, 0, 0), (16, 3, 16), "#drum"), g.box((1, 3, 3), (7, 13, 13), "#side"),
                g.box((9, 3, 3), (15, 13, 13), "#side"), g.box((1, 13, 5), (15, 16, 11), "#drum")]
    return [g.box((0, 0, 0), (16, 5, 16), "#drum"), g.box((2, 5, 2), (14, 12, 14), "#side"),  # oxidiser: still + air duct
            g.box((0, 6, 6), (2, 10, 10), "#drum"), g.box((4, 12, 4), (12, 16, 12), "#drum")]


def models():
    for uid, _, _ in MACHINES:
        for prefix, side, drum in (("", "heavy_" + uid, "recovery_side"),
                                   ("compressed_", "heavy_compressed_" + uid, "recovery_side_compressed")):
            name = prefix + uid
            g.write_model("block/%s/block" % name, {
                "parent": "minecraft:block/block",
                "textures": {"side": tex(side), "drum": tex(drum), "particle": tex(side)}, "elements": shape(uid)})
            g.cube_blockstate(name)
            g.block_item(name)
            g.loot(name)
            g.tag("minecraft:block/mineable/pickaxe", [name])
    for tier in ROWS:
        name = tier + "_hydrocracker"
        g.write_model("block/%s/block" % name, {
            "parent": "minecraft:block/block",
            "textures": {"side": tex("heavy_" + name), "drum": tex("recovery_side"), "particle": tex("heavy_" + name)},
            "elements": shape("hydrocracker")})
        model = "%s:block/%s/block" % (g.MOD, name)
        g.write_json(g.ASSETS / ("blockstates/%s.json" % name),
                     {"variants": {"axis=x": {"model": model}, "axis=z": {"model": model, "y": 90}}})
        g.write_json(g.ASSETS / ("blockstates/%s_lane.json" % name), {"variants": {
            "axis=%s,positive=%s" % (axis, positive): {"model": model, **({"y": 90} if axis == "z" else {})}
            for axis in ("x", "z") for positive in ("true", "false")}})
        g.block_item(name)
        g.loot(name)
        g.tag("minecraft:block/mineable/pickaxe", [name, name + "_lane"])
    g.tag("fluid/viscous", [p + n for n in FLUIDS for p in ("", "flowing_")])


# ---- Recipes --------------------------------------------------------------------------------------------------------

ZEOLITE = {"item": g.ref("zeolite_catalyst")}


def chem(kind, name, fluids, results, time, heat=None, pressure=None, catalyst=None):
    recipe = {"type": g.ref(kind)}
    if heat:
        recipe["heat_requirement"] = heat
    if pressure:
        recipe["pressure"] = pressure
    if catalyst:
        recipe["catalyst"] = catalyst
    recipe["processing_time"] = time
    recipe["ingredients"] = [g.fluid(f, mb) for f, mb in fluids]
    recipe["results"] = [g.fluid_out(f, mb) if isinstance(mb, int) and mb >= 10 else g.out(f, mb) for f, mb in results]
    g.write_json(g.RECIPES / ("%s/heavy/%s.json" % (kind, name)), recipe)


def recipes():
    for name, feed, out in (("deasphalted_oil", "deasphalted_oil", [("jet_fuel", 400), ("diesel", 450)]),
                            ("fuel_oil", "fuel_oil", [("diesel", 600), ("naphtha", 250)])):
        chem("hydrocracking", name, [(feed, 1000), ("crude_hydrogen", 250)], out + [("hydrogen_sulfide", 80)], 240,
             "superheated", "high", ZEOLITE)
    chem("visbreaking", "bitumen", [("bitumen", 1000)],
         [("fuel_oil", 700), ("naphtha", 100), ("petroleum_gas", 100)], 200, "superheated")
    chem("visbreaking", "asphalt_binder", [("asphalt_binder", 1000)],
         [("fuel_oil", 600), ("diesel", 150), ("petroleum_gas", 80)], 200, "superheated")
    chem("deasphalting", "bitumen", [("bitumen", 1000), ("propane", 200)],
         [("deasphalted_oil", 600), ("asphaltene", 3)], 200, pressure="pressurised")
    chem("deasphalting", "asphalt_binder", [("asphalt_binder", 1000), ("propane", 200)],
         [("deasphalted_oil", 450), ("asphaltene", 4)], 200, pressure="pressurised")
    chem("bitumen_oxidising", "bitumen_air", [("bitumen", 1000), ("compressed_air", 500)],
         [("blown_bitumen", 1000)], 200, "heated")
    chem("bitumen_oxidising", "bitumen_oxygen", [("bitumen", 1000), ("oxygen", 200)],
         [("blown_bitumen", 1000)], 120, "heated")
    chem("bitumen_oxidising", "asphalt_binder", [("asphalt_binder", 1000), ("compressed_air", 300)],
         [("blown_bitumen", 900)], 160, "heated")
    g.write_json(g.RECIPES / "hydrotreating/heavy/deasphalted_oil.json", {
        "type": g.ref("hydrotreating"), "heat_requirement": "superheated", "catalyst": ZEOLITE, "processing_time": 200,
        "ingredients": [g.fluid("deasphalted_oil", 1000), g.fluid("crude_hydrogen", 200)],
        "results": [g.fluid_out("synthetic_crude", 950), g.fluid_out("hydrogen_sulfide", 50)]})

    g.processing("create:mixing", "mixing/heavy/blown_bitumen_asphalt",
                 ["#c:gravels", "#c:gravels", "minecraft:sand", "minecraft:sand", g.fluid("blown_bitumen", 125)],
                 [("asphalt", 6)], heat="heated")
    g.processing("create:mixing", "mixing/heavy/asphaltene_asphalt",
                 ["#c:gravels", "#c:gravels", "minecraft:sand", "minecraft:sand", "asphaltene"], [("asphalt", 5)],
                 heat="heated")
    g.processing("create:filling", "filling/heavy/tar_paper",
                 ["minecraft:paper", g.fluid("blown_bitumen", 100)], ["tar_paper"])
    g.processing("create:compacting", "compacting/heavy/petroleum_coke", ["asphaltene"] * 4, ["petroleum_coke"])
    g.processing("create:crushing", "crushing/heavy/asphaltene", ["asphaltene"],
                 [g.out("carbon_black", chance=0.6)], time=150)
    fuel = g.RES_DATA / "neoforge/data_maps/item/furnace_fuels.json"
    import json
    data = json.loads(fuel.read_text(encoding="utf-8"))
    data["values"][g.ref("asphaltene")] = {"burn_time": 1600}
    g.write_json(fuel, data)


def crafting():
    st, ci = "#%s:gated/plates/steel" % g.MOD, "#%s:gated/plates/cast_iron" % g.MOD
    cm, tm, path = "chemical_mechanism", "thermal_mechanism", "crafting/oil_expansion/"
    g.shaped(path + "hydrocracker", ["SMS", "PTP", "SZS"],
             {"S": st, "M": cm, "P": "create:fluid_pipe", "T": "steel_fluid_tank", "Z": "zeolite_catalyst"}, "hydrocracker")
    g.shaped(path + "propane_deasphalter", ["SMS", "TPT", " K "],
             {"S": st, "M": cm, "T": "steel_fluid_tank", "P": "create:mechanical_pump", "K": "create:shaft"},
             "propane_deasphalter")
    g.shaped(path + "visbreaker", ["CMC", "PTP", "C C"],
             {"C": ci, "M": tm, "T": "cast_iron_fluid_tank", "P": "cast_iron_fluid_pipe"}, "visbreaker")
    g.shaped(path + "bitumen_oxidiser", ["CMC", "FTK", " C "],
             {"C": ci, "M": tm, "T": "cast_iron_fluid_tank", "F": "create:propeller", "K": "create:shaft"},
             "bitumen_oxidiser")
    steel = ("steel_sheet_block", cm, "#%s:gated/gears/steel" % g.MOD)
    cast = ("cast_iron_sheet_block", tm, "#%s:gated/gears/cast_iron" % g.MOD)
    for uid, _, _ in MACHINES:
        sheet, mech, gear = cast if uid in ("visbreaker", "bitumen_oxidiser") else steel
        g.shaped(path + "compressed_" + uid, ["GMG", "SBS", "GSG"],
                 {"G": gear, "M": mech, "S": sheet, "B": uid}, "compressed_" + uid)
    g.shaped(path + "parallel_hydrocracker", ["BBB", "SMS", " C "],
             {"B": "hydrocracker", "S": st, "M": "parallel_mechanism", "C": "steel_casing"}, "parallel_hydrocracker")
    g.shapeless(path + "routed_hydrocracker", ["parallel_hydrocracker", "logistics_node", "logistics_mechanism"],
                "routed_hydrocracker")


# ---- Advancements and lang ------------------------------------------------------------------------------------------

ADVANCEMENTS = [
    ("bottom_of_the_barrel", "propane_deasphalter", "live_stream", "Bottom of the Barrel",
     "Build a Propane Deasphalter for your heaviest residue"),
    ("high_pressure_work", "hydrocracker", "bottom_of_the_barrel", "High-Pressure Work",
     "Build a Hydrocracker to crack it into jet fuel and diesel"),
    ("blown_away", "bitumen_oxidiser", "bottom_of_the_barrel", "Blown Away", "Build a Bitumen Oxidiser"),
]


def advancements():
    lang = {}
    for name, icon, parent, title, description in ADVANCEMENTS:
        key = "advancements.%s.oil_expansion.%s." % (g.MOD, name)
        g.write_json(g.DATA / ("advancement/oil_expansion/%s.json" % name), {
            "display": {"icon": {"id": g.ref(icon)}, "title": {"translate": key + "title"},
                        "description": {"translate": key + "description"}, "frame": "task", "show_toast": True,
                        "announce_to_chat": True, "hidden": False},
            "parent": g.ref("oil_expansion/" + parent),
            "criteria": {"done": {"trigger": "minecraft:inventory_changed",
                                  "conditions": {"items": [{"items": [g.ref(icon)]}]}}},
            "requirements": [["done"]]})
        lang[key + "title"] = title
        lang[key + "description"] = description
    return lang


SUMMARY = {
    "hydrocracker": ("Cracks _Deasphalted Oil_ and _Fuel Oil_ with hydrogen into jet fuel and diesel.",
                     "Needs _High pressure_, _Superheat_ and a _Zeolite Catalyst_."),
    "visbreaker": ("Thins _Bitumen_ and _Asphalt Binder_ into _Fuel Oil_.", "Needs _Superheated_ heat below."),
    "propane_deasphalter": ("Washes _Asphaltene_ out of residue with _Propane_.", "Needs a _Pressurised_ booster."),
    "bitumen_oxidiser": ("Blows air or _Oxygen_ through residue to make _Blown Bitumen_.", "Needs _Heated_ below."),
}
INFO = {
    "hydrocracker": "Kinetic (24 SU/RPM) with a top shaft, a Superheated burner below, a Zeolite Catalyst and a High "
        "pressure booster beside it. 1000 mB with 250 mB of Crude Hydrogen in 240 ticks at 64 RPM: Deasphalted Oil gives "
        "400 mB Jet Fuel and 450 mB Diesel; Fuel Oil gives 600 mB Diesel and 250 mB Naphtha; both give 80 mB Hydrogen "
        "Sulfide for the sulfur plant. Compressed runs 2x faster with 8x tanks; Parallel and Routed rows hold three.",
    "visbreaker": "No shaft: a Cast Iron furnace coil on a Superheated burner. 1000 mB Bitumen in 200 ticks gives 700 mB "
        "Fuel Oil, 100 mB Naphtha and 100 mB Petroleum Gas; 1000 mB Asphalt Binder gives 600 mB Fuel Oil, 150 mB Diesel "
        "and 80 mB Petroleum Gas. The Hydrocracker takes the Fuel Oil. Compressed runs 2x faster with 8x tanks.",
    "propane_deasphalter": "Kinetic (12 SU/RPM) with a Pressurised booster beside it, no heat. 1000 mB Bitumen with "
        "200 mB Propane gives 600 mB Deasphalted Oil and 3 Asphaltene; 1000 mB Asphalt Binder gives 450 mB and 4. "
        "Deasphalted Oil goes to the Hydrocracker or the Hydrotreater. Compressed runs 2x faster with 8x tanks.",
    "bitumen_oxidiser": "Kinetic (8 SU/RPM) over a Heated burner. Blows 1000 mB Bitumen with 500 mB Compressed Air (or "
        "200 mB Oxygen, faster) into 1000 mB Blown Bitumen. Use it for more Asphalt (Mixer) or Tar Paper (Spout). "
        "Compressed runs 2x faster with 8x tanks.",
    "asphaltene": "The heaviest part of the residue, left by the Propane Deasphalter. Burns for 8 items in a furnace; "
        "4 compact into Petroleum Coke, crushing gives Carbon Black (60%%), and it replaces the Tar in Asphalt.",
}


def lang(extra):
    names = {I + "asphaltene": "Asphaltene"}
    for fid, name in FLUIDS.items():
        names[I + fid + "_bucket"] = name + " Bucket"
        names["fluid_type.%s.%s" % (g.MOD, fid)] = name
    for kind, title in (("hydrocracking", "Hydrocracking"), ("visbreaking", "Visbreaking"),
                        ("deasphalting", "Deasphalting"), ("bitumen_oxidising", "Bitumen Oxidising")):
        names[K + "recipe." + kind] = title
    for uid, text in INFO.items():
        names[K + "info.fluids." + uid] = text
    for uid, title, _ in MACHINES:
        summary, need = SUMMARY[uid]
        names[B + uid] = title
        names[B + "compressed_" + uid] = "Compressed " + title
        names.update(g.tooltip(B + uid, summary, ("When running", need)))
        names.update(g.tooltip(B + "compressed_" + uid, "A _2x faster_ %s with 8x tanks." % title,
                               ("When running", need)))
    for tier in ROWS:
        title = "%s Hydrocracker" % tier.capitalize()
        names[B + tier + "_hydrocracker"] = title
        names[B + tier + "_hydrocracker_lane"] = title
    names[B + "parallel_hydrocracker.tooltip.summary"] = "Three-lane Hydrocracker row on one shaft, each lane with its own tanks and burner."
    names[B + "routed_hydrocracker.tooltip.summary"] = "Three-lane Hydrocracker row with per-lane _package routing_ (catalyst in)."
    g.lang({**names, **extra})


if __name__ == "__main__":
    textures()
    models()
    recipes()
    crafting()
    lang(advancements())

#!/usr/bin/env python3
"""Fluid Expansion F8a: the recipes of the Fluid Expansion update on existing machines, and the top-level recipes of its
new machine types, plus the rule checks.

Usage (from the repo root, stdlib only): python3 tools/fluids/gen_fluid_recipes.py

Owns (never hand-edit; a rerun rewrites every file it owns, deletes stale ones, and leaves `git status` clean):
- `recipe/<type>/fluids/` for the existing types distilling, crucible_smelting, autoclaving, chilling, centrifuging,
  pot_distilling, rendering, oil_pressing, mixing, filling, milling, campfire_cooking;
- the TOP-LEVEL json files (never a subdirectory) of the new types' dirs tree_tapping, fermenting, evaporating, settling,
  blending, dipping, vulcanizing, leaching, pyrolysis, glass_melting, concrete_mixing, reacting, electrolyzing,
  hydrotreating, steam_cracking, polymerizing, prilling (the hand-written ones of F3-F5 live in LEGACY below, the
  settling / blending / dipping / vulcanizing ones moved here from gen_bronze_b.py);
- `data/createevenmorerecipes/tags/fluid/pickling_acids.json`.
It does NOT own `recipe/gas_compressing/`, `recipe/bottling/` or `recipe/{dipping,filling}/varnish/`.

Recipes of other generators are entries IN those generators: Plastic Sheet / Rubber Gasket / Bakelite Sheet (Stamping
Press), PVC Pipe / Hose (Extruder) in `tools/fabrication/gen_fabrication_recipes.py`; Corroded Pipe / Tank Plate in
`tools/gen_salvage_recipes.py`; Cement and Ceramic Nozzle (Pottery Kiln) in `tools/frontier/gen_kiln_recipes.py`.

Checks (exit 1): no recipe of this generator outputs metal (a new metal source); only Bulk Fluxing consumes Blazesteel
Blend / Crystal; Dry Hydrogen is only made by `reacting/hydrogen_drying`, Liquid Oxygen only by the `liquid_air`
distilling recipe and recipes that consume Liquid Air (any recipe in the repo); no loop between different expansion fluids. Warning only: every expansion
fluid should have a producer and a consumer in the recipe JSON of the repo (the lists below allow the ones a Java
machine makes or uses).
"""

import json
import re
import sys
from pathlib import Path

ROOT = Path(__file__).resolve().parent.parent.parent
DATA = ROOT / "src/main/resources/data/createevenmorerecipes"
RECIPES = DATA / "recipe"
MOD = "createevenmorerecipes"

# Existing types: only `fluids/` is ours. New types: only the top-level files.
SUBDIR_TYPES = ["distilling", "crucible_smelting", "autoclaving", "chilling", "centrifuging", "pot_distilling",
                "rendering", "oil_pressing", "mixing", "filling", "milling", "campfire_cooking",
                "compacting", "freezing", "growing", "sand_casting"]
TOP_TYPES = ["tree_tapping", "fermenting", "evaporating", "settling", "blending", "dipping", "vulcanizing", "leaching",
             "pyrolysis", "glass_melting", "concrete_mixing", "reacting", "electrolyzing", "hydrotreating",
             "steam_cracking", "polymerizing", "prilling",
             "reforming", "acid_etching", "cryo_quenching", "solvent_extracting"]


def m(n):
    return "%s:%s" % (MOD, n)


def fl(fid, amount):
    return {"type": "neoforge:single", "fluid": fid, "amount": amount}


def fltag(tag, amount):
    return {"type": "neoforge:tag", "tag": tag, "amount": amount}


def it(iid, n=1):
    return [{"item": iid}] * n


def tg(tag):
    return {"tag": tag}


def fr(fid, amount):
    return {"id": fid, "amount": amount}


def ir(iid, count=1, chance=None):
    r = {"id": iid}
    if count != 1:
        r["count"] = count
    if chance is not None:
        r["chance"] = chance
    return r


WANTED = {}  # path -> json


def put(rtype, name, data, sub=None):
    path = RECIPES / rtype / ((sub + "/") if sub else "") / (name + ".json")
    path = Path(str(path).replace("//", "/"))
    assert path not in WANTED, path
    WANTED[path] = data


def processing(rtype, name, ingredients, results, time=None, heat=None, sub=None, **extra):
    r = {"type": rtype if ":" in rtype else "%s:%s" % (MOD, rtype)}
    r.update(extra)
    if heat:
        r["heat_requirement"] = heat
    r["ingredients"] = ingredients
    r["results"] = results
    if time:
        r["processing_time"] = time
    put(rtype.split(":")[-1], name, r, sub)


LEGACY = {  # hand-written by the build stages (F3-F5), reproduced exactly: {type: {name: json}}
    "tree_tapping": {
        "birch_tree_sap": {"type": "createevenmorerecipes:tree_tapping", "log": "#minecraft:birch_logs", "result": {"id": "createevenmorerecipes:tree_sap", "amount": 25}},
        "dark_oak_tree_sap": {"type": "createevenmorerecipes:tree_tapping", "log": "#minecraft:dark_oak_logs", "result": {"id": "createevenmorerecipes:tree_sap", "amount": 25}},
        "jungle_latex": {"type": "createevenmorerecipes:tree_tapping", "log": "#minecraft:jungle_logs", "result": {"id": "createevenmorerecipes:latex", "amount": 25}},
        "oak_tree_sap": {"type": "createevenmorerecipes:tree_tapping", "log": "#minecraft:oak_logs", "result": {"id": "createevenmorerecipes:tree_sap", "amount": 25}},
        "spruce_pine_resin": {"type": "createevenmorerecipes:tree_tapping", "log": "#minecraft:spruce_logs", "result": {"id": "createevenmorerecipes:pine_resin", "amount": 25}},
    },
    "fermenting": {
        "cider": {"type": "createevenmorerecipes:fermenting", "processing_time": 1800, "ingredients": [{"item": "minecraft:apple"}, {"item": "minecraft:apple"}, {"item": "minecraft:apple"}, {"type": "neoforge:single", "fluid": "minecraft:water", "amount": 1000}], "results": [{"id": "createevenmorerecipes:cider", "amount": 1000}, {"id": "createevenmorerecipes:carbon_dioxide", "amount": 100}]},
        "mash": {"type": "createevenmorerecipes:fermenting", "processing_time": 1200, "ingredients": [{"item": "minecraft:wheat"}, {"item": "minecraft:wheat"}, {"item": "minecraft:wheat"}, {"item": "minecraft:wheat"}, {"type": "neoforge:single", "fluid": "minecraft:water", "amount": 1000}], "results": [{"id": "createevenmorerecipes:mash", "amount": 1000}, {"id": "createevenmorerecipes:carbon_dioxide", "amount": 50}]},
        "mead": {"type": "createevenmorerecipes:fermenting", "processing_time": 1800, "ingredients": [{"type": "neoforge:single", "fluid": "create:honey", "amount": 500}, {"type": "neoforge:single", "fluid": "minecraft:water", "amount": 500}], "results": [{"id": "createevenmorerecipes:mead", "amount": 1000}, {"id": "createevenmorerecipes:carbon_dioxide", "amount": 100}]},
        "vinegar": {"type": "createevenmorerecipes:fermenting", "processing_time": 2400, "ingredients": [{"type": "neoforge:single", "fluid": "createevenmorerecipes:cider", "amount": 1000}], "results": [{"id": "createevenmorerecipes:vinegar", "amount": 1000}]},
    },
    "evaporating": {
        "maple_syrup_from_tree_sap": {"type": "createevenmorerecipes:evaporating", "processing_time": 2400, "ingredients": [{"type": "neoforge:single", "fluid": "createevenmorerecipes:tree_sap", "amount": 1000}], "results": [{"id": "createevenmorerecipes:maple_syrup", "amount": 100}]},
        "salt_from_brine": {"type": "createevenmorerecipes:evaporating", "processing_time": 2400, "ingredients": [{"type": "neoforge:single", "fluid": "createevenmorerecipes:brine", "amount": 1000}], "results": [{"id": "createevenmorerecipes:salt", "count": 4}]},
        "salt_from_seawater": {"type": "createevenmorerecipes:evaporating", "processing_time": 2400, "ingredients": [{"type": "neoforge:single", "fluid": "createevenmorerecipes:seawater", "amount": 1000}], "results": [{"id": "createevenmorerecipes:salt", "count": 2}]},
    },
    "leaching": {
        "wood_ash_lye": {"type": "createevenmorerecipes:leaching", "ingredients": [{"item": "createevenmorerecipes:wood_ash"}, {"type": "neoforge:single", "fluid": "minecraft:water", "amount": 250}], "results": [{"id": "createevenmorerecipes:lye", "amount": 100}], "processing_time": 200},
    },
    "pyrolysis": {
        "bark_mulch_to_biochar": {"type": "createevenmorerecipes:pyrolysis", "heat_requirement": "heated", "processing_time": 160, "ingredients": [{"item": "createevenmorerecipes:bark_mulch"}, {"item": "createevenmorerecipes:bark_mulch"}], "results": [{"id": "createevenmorerecipes:biochar"}, {"id": "createevenmorerecipes:wood_gas", "amount": 150}]},
        "coal_to_coke": {"type": "createevenmorerecipes:pyrolysis", "heat_requirement": "superheated", "processing_time": 200, "ingredients": [{"item": "minecraft:coal"}], "results": [{"id": "createevenmorerecipes:coke"}, {"id": "createevenmorerecipes:coal_tar", "amount": 200}, {"id": "createevenmorerecipes:coal_gas", "amount": 300}]},
        "logs_to_charcoal": {"type": "createevenmorerecipes:pyrolysis", "heat_requirement": "heated", "processing_time": 200, "ingredients": [{"tag": "minecraft:logs_that_burn"}], "results": [{"id": "minecraft:charcoal"}, {"id": "createevenmorerecipes:pyroligneous_acid", "amount": 250}, {"id": "createevenmorerecipes:wood_gas", "amount": 250}]},
        "oil_shale": {"type": "createevenmorerecipes:pyrolysis", "heat_requirement": "heated", "processing_time": 200, "ingredients": [{"item": "createevenmorerecipes:oil_shale"}], "results": [{"id": "createevenmorerecipes:shale_ash"}, {"id": "createevenmorerecipes:shale_oil", "amount": 250}]},
    },
    "glass_melting": {
        "cullet_heated": {"type": "createevenmorerecipes:glass_melting", "heat_requirement": "heated", "processing_time": 60, "ingredients": [{"tag": "c:glass_blocks"}], "results": [{"id": "createevenmorerecipes:molten_glass", "amount": 250}]},
        "sand_soda_ash_heated": {"type": "createevenmorerecipes:glass_melting", "heat_requirement": "heated", "processing_time": 140, "ingredients": [{"tag": "c:sands"}, {"item": "createevenmorerecipes:soda_ash"}, {"item": "createevenmorerecipes:soda_ash"}], "results": [{"id": "createevenmorerecipes:molten_glass", "amount": 250}]},
        "sand_soda_ash_superheated": {"type": "createevenmorerecipes:glass_melting", "heat_requirement": "superheated", "processing_time": 100, "ingredients": [{"tag": "c:sands"}, {"item": "createevenmorerecipes:soda_ash"}], "results": [{"id": "createevenmorerecipes:molten_glass", "amount": 250}]},
    },
    "concrete_mixing": {
        "cement": {"type": "createevenmorerecipes:concrete_mixing", "processing_time": 200, "ingredients": [{"item": "createevenmorerecipes:cement"}, {"tag": "minecraft:sand"}, {"tag": "minecraft:sand"}, {"item": "minecraft:gravel"}, {"item": "minecraft:gravel"}, {"type": "neoforge:single", "fluid": "minecraft:water", "amount": 1000}], "results": [{"id": "createevenmorerecipes:liquid_concrete", "amount": 1000}]},
        "slag_cement": {"type": "createevenmorerecipes:concrete_mixing", "processing_time": 200, "ingredients": [{"item": "createevenmorerecipes:slag_cement"}, {"tag": "minecraft:sand"}, {"tag": "minecraft:sand"}, {"item": "minecraft:gravel"}, {"item": "minecraft:gravel"}, {"type": "neoforge:single", "fluid": "minecraft:water", "amount": 1000}], "results": [{"id": "createevenmorerecipes:liquid_concrete", "amount": 1000}]},
    },
    "reacting": {
        "brine_softening": {"type": "createevenmorerecipes:reacting", "processing_time": 200, "ingredients": [{"type": "neoforge:single", "fluid": "createevenmorerecipes:brine", "amount": 1000}, {"item": "createevenmorerecipes:soda_ash"}], "results": [{"id": "createevenmorerecipes:purified_brine", "amount": 1000}]},
        "claus_sulfur": {"type": "createevenmorerecipes:reacting", "heat_requirement": "heated", "processing_time": 200, "catalyst": {"item": "createevenmorerecipes:zeolite_catalyst"}, "ingredients": [{"type": "neoforge:single", "fluid": "createevenmorerecipes:hydrogen_sulfide", "amount": 1000}, {"type": "neoforge:single", "fluid": "createevenmorerecipes:oxygen", "amount": 500}], "results": [{"id": "createevenmorerecipes:brimstone", "count": 2}, {"id": "minecraft:water", "amount": 250}]},
        "formaldehyde": {"type": "createevenmorerecipes:reacting", "heat_requirement": "heated", "processing_time": 200, "catalyst": {"item": "createevenmorerecipes:zeolite_catalyst"}, "ingredients": [{"type": "neoforge:single", "fluid": "createevenmorerecipes:methanol", "amount": 500}, {"type": "neoforge:single", "fluid": "createevenmorerecipes:oxygen", "amount": 250}], "results": [{"id": "createevenmorerecipes:formaldehyde", "amount": 500}]},
        "hydrochloric_acid": {"type": "createevenmorerecipes:reacting", "processing_time": 200, "ingredients": [{"type": "neoforge:single", "fluid": "createevenmorerecipes:crude_hydrogen", "amount": 500}, {"type": "neoforge:single", "fluid": "createevenmorerecipes:chlorine", "amount": 500}, {"type": "neoforge:single", "fluid": "minecraft:water", "amount": 250}], "results": [{"id": "createevenmorerecipes:hydrochloric_acid", "amount": 500}]},
        "hydrogen_drying": {"type": "createevenmorerecipes:reacting", "processing_time": 200, "ingredients": [{"type": "neoforge:single", "fluid": "createevenmorerecipes:crude_hydrogen", "amount": 1000}, {"type": "neoforge:single", "fluid": "createevenmorerecipes:sulfuric_acid", "amount": 50}], "results": [{"id": "createevenmorerecipes:dry_hydrogen", "amount": 900}, {"id": "createevenmorerecipes:etching_acid", "amount": 40}]},
        "nitric_acid": {"type": "createevenmorerecipes:reacting", "heat_requirement": "superheated", "processing_time": 200, "catalyst": {"item": "createevenmorerecipes:zeolite_catalyst"}, "ingredients": [{"type": "neoforge:single", "fluid": "createevenmorerecipes:ammonia", "amount": 500}, {"type": "neoforge:single", "fluid": "createevenmorerecipes:oxygen", "amount": 1000}, {"type": "neoforge:single", "fluid": "minecraft:water", "amount": 250}], "results": [{"id": "createevenmorerecipes:nitric_acid", "amount": 500}]},
        "nitrocellulose": {"type": "createevenmorerecipes:reacting", "processing_time": 200, "ingredients": [{"item": "minecraft:paper"}, {"item": "minecraft:paper"}, {"type": "neoforge:single", "fluid": "createevenmorerecipes:nitric_acid", "amount": 100}, {"type": "neoforge:single", "fluid": "createevenmorerecipes:sulfuric_acid", "amount": 50}], "results": [{"id": "createevenmorerecipes:nitrocellulose", "count": 2}]},
        "phenol": {"type": "createevenmorerecipes:reacting", "heat_requirement": "superheated", "processing_time": 200, "catalyst": {"item": "createevenmorerecipes:zeolite_catalyst"}, "ingredients": [{"type": "neoforge:single", "fluid": "createevenmorerecipes:benzene", "amount": 500}, {"type": "neoforge:single", "fluid": "createevenmorerecipes:oxygen", "amount": 250}], "results": [{"id": "createevenmorerecipes:phenol", "amount": 400}]},
        "smokeless_powder": {"type": "createevenmorerecipes:reacting", "heat_requirement": "heated", "processing_time": 200, "ingredients": [{"item": "createevenmorerecipes:nitrocellulose"}, {"item": "createevenmorerecipes:nitrocellulose"}, {"type": "neoforge:single", "fluid": "createevenmorerecipes:methanol", "amount": 100}], "results": [{"id": "createevenmorerecipes:smokeless_powder", "count": 3}]},
        "smokeless_powder_ammonium_nitrate": {"type": "createevenmorerecipes:reacting", "heat_requirement": "heated", "processing_time": 200, "ingredients": [{"item": "createevenmorerecipes:nitrocellulose"}, {"item": "createevenmorerecipes:ammonium_nitrate"}, {"type": "neoforge:single", "fluid": "createevenmorerecipes:methanol", "amount": 100}], "results": [{"id": "createevenmorerecipes:smokeless_powder", "count": 3}]},
        "solvay": {"type": "createevenmorerecipes:reacting", "heat_requirement": "heated", "processing_time": 200, "ingredients": [{"type": "neoforge:single", "fluid": "createevenmorerecipes:brine", "amount": 1000}, {"type": "neoforge:single", "fluid": "createevenmorerecipes:ammonia", "amount": 250}, {"type": "neoforge:single", "fluid": "createevenmorerecipes:carbon_dioxide", "amount": 500}], "results": [{"id": "createevenmorerecipes:soda_ash", "count": 2}, {"id": "createevenmorerecipes:ammonia", "amount": 200}]},
        "sulfuric_acid": {"type": "createevenmorerecipes:reacting", "heat_requirement": "heated", "processing_time": 200, "catalyst": {"item": "createevenmorerecipes:zeolite_catalyst"}, "ingredients": [{"type": "neoforge:single", "fluid": "createevenmorerecipes:sulfur_dioxide", "amount": 1000}, {"type": "neoforge:single", "fluid": "minecraft:water", "amount": 250}], "results": [{"id": "createevenmorerecipes:sulfuric_acid", "amount": 500}]},
        "synthetic_lubricant": {"type": "createevenmorerecipes:reacting", "heat_requirement": "superheated", "processing_time": 200, "catalyst": {"item": "createevenmorerecipes:zeolite_catalyst"}, "ingredients": [{"type": "neoforge:single", "fluid": "createevenmorerecipes:base_oil", "amount": 500}, {"type": "neoforge:single", "fluid": "createevenmorerecipes:ethylene", "amount": 250}], "results": [{"id": "createevenmorerecipes:synthetic_lubricant", "amount": 500}]},
    },
    "electrolyzing": {
        "brine": {"type": "createevenmorerecipes:electrolyzing", "processing_time": 200, "ingredients": [{"type": "neoforge:single", "fluid": "createevenmorerecipes:purified_brine", "amount": 1000}], "results": [{"id": "createevenmorerecipes:chlorine", "amount": 500}, {"id": "createevenmorerecipes:crude_hydrogen", "amount": 500}, {"id": "createevenmorerecipes:lye", "amount": 250}]},
        "water": {"type": "createevenmorerecipes:electrolyzing", "processing_time": 200, "ingredients": [{"type": "neoforge:single", "fluid": "createevenmorerecipes:distilled_water", "amount": 1000}], "results": [{"id": "createevenmorerecipes:crude_hydrogen", "amount": 1000}, {"id": "createevenmorerecipes:oxygen", "amount": 500}]},
    },
    "hydrotreating": {
        "sour_crude": {"type": "createevenmorerecipes:hydrotreating", "heat_requirement": "superheated", "processing_time": 200, "catalyst": {"item": "createevenmorerecipes:zeolite_catalyst"}, "ingredients": [{"type": "neoforge:single", "fluid": "createevenmorerecipes:sour_crude", "amount": 1000}, {"type": "neoforge:single", "fluid": "createevenmorerecipes:dry_hydrogen", "amount": 50}], "results": [{"id": "createevenmorerecipes:crude_oil", "amount": 950}, {"id": "createevenmorerecipes:hydrogen_sulfide", "amount": 100}]},
        "spent_oil": {"type": "createevenmorerecipes:hydrotreating", "heat_requirement": "superheated", "processing_time": 200, "ingredients": [{"type": "neoforge:single", "fluid": "createevenmorerecipes:spent_oil", "amount": 1000}, {"type": "neoforge:single", "fluid": "createevenmorerecipes:dry_hydrogen", "amount": 50}], "results": [{"id": "createevenmorerecipes:base_oil", "amount": 700}]},
    },
    "steam_cracking": {
        "bitumen": {"type": "createevenmorerecipes:steam_cracking", "ultra": True, "heat_requirement": "superheated", "processing_time": 300, "ingredients": [{"type": "neoforge:single", "fluid": "createevenmorerecipes:bitumen", "amount": 1000}], "results": [{"id": "createevenmorerecipes:diesel", "amount": 300}, {"id": "createevenmorerecipes:gasoline", "amount": 200}, {"id": "createevenmorerecipes:coke"}]},
        "naphtha": {"type": "createevenmorerecipes:steam_cracking", "heat_requirement": "superheated", "processing_time": 200, "ingredients": [{"type": "neoforge:single", "fluid": "createevenmorerecipes:naphtha", "amount": 1000}, {"type": "neoforge:single", "fluid": "minecraft:water", "amount": 200}], "results": [{"id": "createevenmorerecipes:ethylene", "amount": 400}, {"id": "createevenmorerecipes:propylene", "amount": 200}, {"id": "createevenmorerecipes:benzene", "amount": 100}, {"id": "createevenmorerecipes:fuel_gas", "amount": 100}]},
        "petroleum_gas": {"type": "createevenmorerecipes:steam_cracking", "heat_requirement": "superheated", "processing_time": 200, "ingredients": [{"type": "neoforge:single", "fluid": "createevenmorerecipes:petroleum_gas", "amount": 1000}], "results": [{"id": "createevenmorerecipes:ethylene", "amount": 600}, {"id": "createevenmorerecipes:propylene", "amount": 200}]},
    },
    "polymerizing": {
        "bakelite_resin": {"type": "createevenmorerecipes:polymerizing", "heat_requirement": "heated", "processing_time": 200, "ingredients": [{"type": "neoforge:single", "fluid": "createevenmorerecipes:phenol", "amount": 250}, {"type": "neoforge:single", "fluid": "createevenmorerecipes:formaldehyde", "amount": 250}], "results": [{"id": "createevenmorerecipes:bakelite_resin", "count": 2}]},
        "polyethylene": {"type": "createevenmorerecipes:polymerizing", "processing_time": 200, "ingredients": [{"type": "neoforge:single", "fluid": "createevenmorerecipes:ethylene", "amount": 1000}], "results": [{"id": "createevenmorerecipes:polyethylene_pellets", "count": 4}]},
        "pvc_resin": {"type": "createevenmorerecipes:polymerizing", "processing_time": 200, "ingredients": [{"type": "neoforge:single", "fluid": "createevenmorerecipes:ethylene", "amount": 500}, {"type": "neoforge:single", "fluid": "createevenmorerecipes:chlorine", "amount": 500}], "results": [{"id": "createevenmorerecipes:pvc_resin", "count": 2}]},
        "synthetic_rubber": {"type": "createevenmorerecipes:polymerizing", "processing_time": 200, "ingredients": [{"type": "neoforge:single", "fluid": "createevenmorerecipes:propylene", "amount": 1000}], "results": [{"id": "createevenmorerecipes:synthetic_rubber_blend", "count": 3}]},
    },
    "prilling": {
        "ammonium_nitrate": {"type": "createevenmorerecipes:prilling", "processing_time": 200, "ingredients": [{"type": "neoforge:single", "fluid": "createevenmorerecipes:ammonia", "amount": 500}, {"type": "neoforge:single", "fluid": "createevenmorerecipes:nitric_acid", "amount": 500}], "results": [{"id": "createevenmorerecipes:ammonium_nitrate"}]},
    },
}


def legacy():
    for rtype, files in LEGACY.items():
        for name, data in files.items():
            put(rtype, name, data)


# ---- moved from gen_bronze_b.py: Settling, Blending, Dipping, Vulcanizing ---------------------------------------------
def bronze_b():
    processing("settling", "seawater", [fl(m("seawater"), 1000)], [fr(m("brine"), 600), fr("minecraft:water", 400)], 600)
    processing("settling", "crude_oil_knockout", [fl(m("crude_oil"), 1000)],
               [fr(m("crude_oil"), 900), fr(m("brine"), 100)], 600)
    processing("settling", "milk_cream", [fltag("c:milk", 1000)], [fr(m("cream"), 250), fr("minecraft:water", 700)], 1200)
    processing("settling", "spent_oil_sludge", [fl(m("spent_oil"), 1000)],
               [fr(m("spent_oil"), 800), ir(m("oil_sludge"))], 1200)
    processing("blending", "coolant", [fl(m("distilled_water"), 750), fl(m("glycerin"), 250)], [fr(m("coolant"), 1000)])
    processing("blending", "gear_oil", [fl(m("base_oil"), 500), fl(m("plant_oil"), 500)], [fr(m("gear_oil"), 1000)])
    processing("dipping", "rubberised_canvas", [{"item": m("waterproof_canvas")}, fl(m("latex"), 100)],
               [ir(m("rubberised_canvas"))], 40)
    states = ["", "exposed_", "weathered_", "oxidized_"]
    for family in ("copper_block", "cut_copper", "cut_copper_stairs", "cut_copper_slab", "chiseled_copper", "copper_grate",
                   "copper_bulb", "copper_door", "copper_trapdoor"):
        # copper_block is "copper" with a state prefix ("exposed_copper"), but the plain / waxed ones keep "_block".
        base = "copper" if family == "copper_block" else family
        for w in ("", "waxed_"):
            for s in states:
                if w == "" and s == "":
                    continue
                iid = "minecraft:" + w + (s + base if s else family)
                processing("dipping", "pickling_" + iid.split(":")[1],
                           [{"item": iid}, fltag("%s:pickling_acids" % MOD, 25)], [ir("minecraft:" + family)], 40)
    processing("vulcanizing", "rubber_from_latex", [fl(m("latex"), 250), tg("%s:sulfur" % MOD)],
               [ir(m("rubber"), 2)], 200, "heated")
    processing("vulcanizing", "rubber_from_synthetic", it(m("synthetic_rubber_blend"), 2) + [tg("%s:sulfur" % MOD)],
               [ir(m("rubber"), 3)], 200, "heated")


PICKLING_TAG = {"values": [m("sulfuric_acid"), m("flowing_sulfuric_acid"), m("hydrochloric_acid"),
                           m("flowing_hydrochloric_acid")]}


# ---- new in F8a -----------------------------------------------------------------------------------------------------
def distilling():
    """Every recipe 1000 mB in. Results are (fluid, mB, level); `levels` is one level per fluid result."""
    def col(name, fluid_in, outs, items=(), item_levels=None, heat="heated", **extra):
        results = [fr(m(f), a) for f, a, _ in outs] + list(items)
        kw = dict(extra)
        kw["levels"] = [lv for _, _, lv in outs]
        if item_levels:
            kw["item_levels"] = item_levels
        processing("distilling", name, [fl(fluid_in, 1000)], results, 200, heat, "fluids", **kw)

    col("crude_oil", m("crude_oil"), [("bitumen", 150, 1), ("fuel_oil", 150, 2), ("base_oil", 100, 3), ("diesel", 200, 4),
                                       ("kerosene", 120, 5), ("naphtha", 120, 6), ("gasoline", 100, 7),
                                       ("petroleum_gas", 60, 8)], [ir(m("paraffin_wax"), 1, 0.25)], [4])
    col("shale_oil", m("shale_oil"), [("bitumen", 250, 1), ("fuel_oil", 250, 2), ("diesel", 200, 4), ("naphtha", 100, 6),
                                       ("petroleum_gas", 50, 8)])
    col("bio_crude", m("bio_crude"), [("tar", 200, 1), ("fuel_oil", 200, 2), ("diesel", 150, 4), ("ethanol", 100, 7),
                                       ("fuel_gas", 50, 8)])
    col("coal_tar", m("coal_tar"), [("bitumen", 300, 1), ("phenol", 100, 3), ("benzene", 150, 5), ("naphtha", 100, 6)],
        [ir(m("coke"), 1, 0.5)])
    col("pyroligneous_acid", m("pyroligneous_acid"), [("distilled_water", 400, 1), ("acetic_acid", 250, 2),
                                                       ("methanol", 150, 4)])
    col("liquid_air", m("liquid_air"), [("liquid_nitrogen", 700, 1), ("argon", 10, 4), ("liquid_oxygen", 200, 6)],
        heat=None, cold="frozen")
    col("coal_gas", m("coal_gas"), [("fuel_gas", 500, 2), ("crude_hydrogen", 300, 6)], heat=None, cold="cryogenic")
    col("vinegar", m("vinegar"), [("distilled_water", 400, 1), ("acetic_acid", 600, 3)])
    col("diesel_cracking", m("diesel"), [("gasoline", 400, 7), ("petroleum_gas", 200, 8)], heat="superheated")
    col("bitumen_cracking", m("bitumen"), [("fuel_oil", 300, 2), ("diesel", 300, 4), ("gasoline", 150, 7)],
        heat="superheated", ultra=True)


def other_machines():
    # Steel Crucible
    processing("crucible_smelting", "molten_salt", it(m("salt")), [fr(m("molten_salt"), 250)], 100, "heated", "fluids")
    processing("crucible_smelting", "molten_sulfur", [tg("%s:sulfur" % MOD)], [fr(m("molten_sulfur"), 250)], 100,
               "heated", "fluids")
    processing("crucible_smelting", "molten_glass", [tg("c:sands")] + it(m("soda_ash")), [fr(m("molten_glass"), 250)], 100,
               "superheated", "fluids")
    processing("crucible_smelting", "molten_slag", it(m("slag")), [fr(m("molten_slag"), 250)], 100, "superheated", "fluids")
    # Autoclave: biomass into Bio-Crude, the Zeolite Catalyst. (The Haber process takes two gases, so it is a Reactor
    # recipe, `reacting/haber`: the Autoclave has exactly one fluid ingredient.)
    water = fl("minecraft:water", 1000)
    processing("autoclaving", "bio_crude_from_bark_mulch", it(m("bark_mulch"), 4) + [water], [fr(m("bio_crude"), 100)], 200,
               "superheated", "fluids")
    processing("autoclaving", "bio_crude_from_rich_compost", it(m("rich_compost"), 2) + [water], [fr(m("bio_crude"), 100)],
               200, "superheated", "fluids")
    processing("autoclaving", "bio_crude_from_kelp", it("minecraft:kelp", 6) + [water], [fr(m("bio_crude"), 100)], 200,
               "superheated", "fluids")
    processing("autoclaving", "zeolite_catalyst", it("minecraft:clay_ball", 2) + it("minecraft:quartz") +
               [fl(m("lye"), 250)], [ir(m("zeolite_catalyst"))], 200, "heated", "fluids")
    # Cryo Chiller
    processing("chilling", "liquid_air", [fl(m("compressed_air"), 1000)], [fr(m("liquid_air"), 100)], 200, None, "fluids",
               cold="frozen")
    processing("chilling", "chilled_brine", it("minecraft:packed_ice") + [fl(m("brine"), 1000)],
               [fr(m("chilled_brine"), 1000)], 200, None, "fluids", cold="chilled")
    processing("chilling", "dry_ice", [fl(m("carbon_dioxide"), 1000)], [ir(m("dry_ice"), 2)], 200, None, "fluids")
    # Centrifuge
    processing("centrifuging", "milk_cream", [fltag("c:milk", 1000)], [fr(m("cream"), 300), fr("minecraft:water", 700)],
               100, None, "fluids")
    processing("centrifuging", "sour_crude_knockout", [fl(m("sour_crude"), 1000)],
               [fr(m("sour_crude"), 900), fr(m("brine"), 100)], 100, None, "fluids")
    # Pot Still (the Column's route is better; the Still takes no bottle, so the brandy comes out bottled)
    processing("pot_distilling", "turpentine_from_pine_resin", [fl(m("pine_resin"), 1000)],
               [fr(m("turpentine"), 600), ir(m("rosin"), 2)], 200, "heated", "fluids")
    processing("pot_distilling", "methanol_from_pyroligneous_acid", [fl(m("pyroligneous_acid"), 1000)],
               [fr(m("methanol"), 100), fr(m("distilled_water"), 500)], 200, "heated", "fluids")
    processing("pot_distilling", "apple_brandy", [fl(m("cider"), 1000)], [ir(m("apple_brandy"), 2)], 300, "heated", "fluids")
    # Rendering Vat (it has no fluid output, so no Glycerin here) and the grease route
    processing("rendering", "soap_from_tallow", it(m("tallow"), 2) + [fl(m("lye"), 250)], [ir(m("soap"), 3)], 100,
               "heated", "fluids")
    processing("rendering", "grease_from_base_oil", it(m("soap")) + [fl(m("base_oil"), 250)], [ir(m("grease"), 3)], 150,
               "heated", "fluids")
    # Oil Press
    for fish, mb in (("cod", 100), ("salmon", 100), ("tropical_fish", 50)):
        processing("oil_pressing", "fish_oil_from_" + fish, it("minecraft:" + fish), [fr(m("fish_oil"), mb)], 100, None,
                   "fluids")
    # Mechanical Mixer
    processing("create:mixing", "varnish", [fl(m("turpentine"), 500), fl(m("plant_oil"), 500)] + it(m("rosin")),
               [fr(m("varnish"), 1000)], None, "heated", "fluids")
    processing("create:mixing", "drilling_mud", it("minecraft:clay_ball", 2) + it(m("gypsum")) + [fl("minecraft:water", 1000)],
               [fr(m("drilling_mud"), 1000)], None, None, "fluids")
    processing("create:mixing", "slag_cement", it(m("slag"), 2) + it(m("gypsum")), [ir(m("slag_cement"), 2)], None, None,
               "fluids")
    processing("create:mixing", "etching_acid", [fl(m("sulfuric_acid"), 250), fl("minecraft:water", 750)],
               [fr(m("etching_acid"), 1000)], None, None, "fluids")
    processing("create:mixing", "liquid_fertilizer", [fl(m("ammonia"), 250), fl("minecraft:water", 750)],
               [fr(m("liquid_fertilizer"), 1000)], None, None, "fluids")
    processing("create:mixing", "slag_wool_from_molten_slag", [fl(m("molten_slag"), 250)] + it("minecraft:string"),
               [ir(m("slag_wool"), 2)], None, None, "fluids")
    processing("create:mixing", "gear_oil", [fl(m("base_oil"), 500), fl(m("plant_oil"), 500)], [fr(m("gear_oil"), 1000)],
               None, "heated", "fluids")
    # Spout
    processing("create:filling", "rubberised_canvas", it(m("waterproof_canvas")) + [fl(m("latex"), 100)],
               [ir(m("rubberised_canvas"))], None, None, "fluids")
    # Wood Ash (it feeds the Lye Leacher): Crushing Wheels crush Charcoal, a Campfire burns logs down. NOT a Millstone: Create's own
    # create:milling/charcoal (Black Dye) already takes Charcoal there, and two recipes on one input make the machine pick one at random
    # (tools/check_recipe_conflicts.py).
    put("crushing", "wood_ash_from_charcoal", {"type": "create:crushing", "ingredients": [{"item": "minecraft:charcoal"}],
                                               "processing_time": 150,
                                               "results": [ir(m("wood_ash"), 2), ir(m("wood_ash"), 1, 0.25)]}, "fluids")
    put("campfire_cooking", "wood_ash_from_logs", {"type": "minecraft:campfire_cooking", "category": "food",
                                                   "ingredient": {"tag": "minecraft:logs_that_burn"},
                                                   "result": {"id": m("wood_ash")}, "cookingtime": 600,
                                                   "experience": 0.0}, "fluids")
    # Haber process (a Reactor recipe: two gases in)
    processing("reacting", "haber", [fl(m("nitrogen"), 500), fl(m("crude_hydrogen"), 1500)], [fr(m("ammonia"), 1000)], 200,
               "superheated", None, catalyst={"item": m("zeolite_catalyst")})

    # ---- Fluid Expansion Uses: Part A cross-system gap closure ------------------------------------------------------
    # Bio & Culinary (Cream -> Butter, Bottling, Vinegar -> Acetic Acid, Pickled & Maple foods, Fish Oil & Lye)
    processing("centrifuging", "butter_from_cream", [fl(m("cream"), 250)], [ir(m("butter"), 2)], 100, None, "fluids")
    processing("create:mixing", "butter_from_cream", [fl(m("cream"), 250)], [ir(m("butter"), 2)], None, None, "fluids")
    for drink, bottle in (("maple_syrup", "maple_syrup_bottle"), ("cider", "cider_bottle"), ("mead", "mead_bottle")):
        processing("create:filling", bottle, it("minecraft:glass_bottle") + [fl(m(drink), 250)],
                   [ir(m(bottle))], None, None, "fluids")
    processing("pot_distilling", "acetic_acid_from_vinegar", [fl(m("vinegar"), 1000)],
               [fr(m("acetic_acid"), 500), fr(m("distilled_water"), 400)], 200, "heated", "fluids")
    processing("create:mixing", "buttered_bread", it("minecraft:bread") + it(m("butter")),
               [ir(m("buttered_bread"))], None, None, "fluids")
    processing("create:mixing", "buttered_potato", it("minecraft:baked_potato") + it(m("butter")) + it(m("salt")),
               [ir(m("buttered_potato"))], None, None, "fluids")
    processing("create:filling", "maple_glazed_apple", it("minecraft:apple") + [fl(m("maple_syrup"), 100)],
               [ir(m("maple_glazed_apple"))], None, None, "fluids")
    processing("create:mixing", "maple_pancakes",
               it("minecraft:wheat") + it("minecraft:egg") + it(m("butter")) + [fl(m("maple_syrup"), 100)],
               [ir(m("maple_pancakes"))], None, "heated", "fluids")
    processing("create:mixing", "sugar_from_maple_syrup", [fl(m("maple_syrup"), 250)],
               [ir("minecraft:sugar", 4)], None, "heated", "fluids")
    for item_in, item_out, name in (
        ("minecraft:dried_kelp", "pickled_kelp", "pickled_kelp"),
        ("minecraft:beetroot", "pickled_beetroot", "pickled_beetroot"),
        ("minecraft:egg", "pickled_egg", "pickled_egg"),
    ):
        processing("create:mixing", name, it(item_in, 2) + it(m("salt")) + [fl(m("vinegar"), 200)],
                   [ir(m(name), 2)], None, None, "fluids")
    processing("create:mixing", "soap_from_fish_oil", [fl(m("fish_oil"), 250), fl(m("lye"), 250)],
               [ir(m("soap"), 3)], None, "heated", "fluids")
    processing("create:compacting", "candle_from_fish_oil", it("minecraft:string") + [fl(m("fish_oil"), 100)],
               [ir("minecraft:candle")], None, None, "fluids")
    processing("create:mixing", "paper_from_lye", [tg("minecraft:logs_that_burn"), fl(m("lye"), 250)],
               [ir("minecraft:paper", 4)], None, "heated", "fluids")

    # Turpentine Frothing Agent alt, Chlorine Bleaching, Ammonium Nitrate Fertilizer/Explosives/Growing
    processing("create:mixing", "frothing_agent_from_turpentine",
               it(m("rosin")) + [fl(m("turpentine"), 500), fl("minecraft:water", 500)],
               [fr(m("frothing_agent"), 1000)], None, "heated", "fluids")
    processing("create:mixing", "bleach_wool", [tg("minecraft:wool"), fl(m("chlorine"), 100), fl("minecraft:water", 250)],
               [ir("minecraft:white_wool")], None, None, "fluids")
    processing("create:mixing", "liquid_fertilizer_ammonium_nitrate",
               it(m("ammonium_nitrate")) + [fl("minecraft:water", 1000)],
               [fr(m("liquid_fertilizer"), 2000)], None, None, "fluids")
    processing("create:mixing", "seismic_charge_ammonium_nitrate",
               it(m("ammonium_nitrate")) + it("minecraft:charcoal") + it("minecraft:clay_ball") + [fl(m("diesel"), 100)],
               [ir(m("seismic_charge"), 6)], None, None, "fluids")
    processing("create:mixing", "moss_ammonium_nitrate",
               it("minecraft:cobblestone") + it(m("ammonium_nitrate")) + [fl("minecraft:water", 250)],
               [ir("minecraft:mossy_cobblestone", 2)], None, None, "fluids")
    processing("create:mixing", "grass_ammonium_nitrate",
               it("minecraft:dirt") + it(m("ammonium_nitrate")) + [fl("minecraft:water", 250)],
               [ir("minecraft:grass_block", 2)], None, None, "fluids")

    # Cryo fluids in Cryo Chiller & Compacting
    processing("chilling", "packed_ice_from_chilled_brine",
               it("minecraft:ice", 2) + [fl(m("chilled_brine"), 250)], [ir("minecraft:packed_ice", 2)], 120, None, "fluids")
    processing("chilling", "blue_ice_from_liquid_nitrogen",
               it("minecraft:packed_ice", 2) + [fl(m("liquid_nitrogen"), 250)], [ir("minecraft:blue_ice", 2)], 120, None, "fluids")
    processing("chilling", "obsidian_from_liquid_nitrogen",
               it("minecraft:magma_block", 2) + [fl(m("liquid_nitrogen"), 250)], [ir("minecraft:obsidian", 2)], 120, None, "fluids")
    processing("create:compacting", "dry_ice_packed_ice", it("minecraft:snow_block", 2) + it(m("dry_ice")),
               [ir("minecraft:packed_ice", 2)], None, None, "fluids")

    # Sand Caster (Molten Glass & Molten Slag) + Slag Decor recipes
    processing("sand_casting", "glass", it(m("casting_sand")) + [fl(m("molten_glass"), 250)],
               [ir("minecraft:glass")], 60, None, "fluids")
    processing("sand_casting", "slag_glass", it(m("casting_sand")) + [fl(m("molten_slag"), 250)],
               [ir(m("slag_glass"), 2)], 80, None, "fluids")
    processing("create:mixing", "slag_glass", [tg("c:sands"), fl(m("molten_slag"), 250)],
               [ir(m("slag_glass"), 2)], None, "heated", "fluids")
    processing("create:compacting", "slag_bricks", [fl(m("molten_slag"), 250)],
               [ir(m("slag_bricks"), 2)], None, None, "fluids")

    # ---- Fluid Expansion Uses: Part B new machines (reforming, acid_etching, cryo_quenching, solvent_extracting) -----
    # Catalytic Reformer (`reforming`, ChemRecipe: fluids only, catalyst optional)
    processing("reforming", "naphtha_to_gasoline", [fl(m("naphtha"), 1000), fl(m("dry_hydrogen"), 50)],
               [fr(m("gasoline"), 700), fr(m("crude_hydrogen"), 200)], 200, "superheated",
               catalyst={"item": m("zeolite_catalyst")})
    processing("reforming", "methanol_to_gasoline", [fl(m("methanol"), 1000)],
               [fr(m("gasoline"), 400), fr(m("petroleum_gas"), 200)], 200, "superheated",
               catalyst={"item": m("zeolite_catalyst")})
    processing("reforming", "fuel_oil_reforming", [fl(m("fuel_oil"), 1000)],
               [fr(m("diesel"), 500), fr(m("naphtha"), 250)], 200, "superheated",
               catalyst={"item": m("zeolite_catalyst")})
    processing("reforming", "coal_tar_aromatics", [fl(m("coal_tar"), 1000)],
               [fr(m("benzene"), 350), fr(m("fuel_gas"), 200)], 200, "heated",
               catalyst={"item": m("zeolite_catalyst")})

    # Acid Etching Bath (`acid_etching`: Quartz polishing, stone/glass decor, hardware/circuit etching, copper pickling)
    for infused, polished in (
        ("smoky_quartz", "polished_smoky_quartz"),
        ("frost_quartz", "polished_frost_quartz"),
        ("citrine", "polished_citrine"),
        ("storm_quartz", "polished_storm_quartz"),
        ("ender_quartz", "polished_ender_quartz"),
        ("verdant_quartz", "polished_verdant_quartz"),
        ("ember_quartz", "polished_ember_quartz"),
        ("black_onyx", "polished_black_onyx"),
        ("prismatic_quartz", "polished_prismatic_quartz"),
    ):
        processing("acid_etching", "polish_" + infused,
                   it(m(infused)) + [fl(m("etching_acid"), 50)], [ir(m(polished))], 40)
    processing("acid_etching", "polish_rose_quartz",
               it("create:rose_quartz") + [fl(m("etching_acid"), 50)], [ir("create:polished_rose_quartz")], 40)
    processing("acid_etching", "etched_electron_tube",
               it("create:polished_rose_quartz") + [tg("%s:gated/plates/red_alloy" % MOD), fl(m("etching_acid"), 100)],
               [ir("create:electron_tube", 2)], 60)
    processing("acid_etching", "chiseled_stone_bricks",
               it("minecraft:stone_bricks") + [fl(m("nitric_acid"), 25)], [ir("minecraft:chiseled_stone_bricks")], 40)
    processing("acid_etching", "cracked_stone_bricks",
               it("minecraft:stone_bricks") + [fl(m("acetic_acid"), 25)], [ir("minecraft:cracked_stone_bricks")], 40)
    processing("acid_etching", "frosted_slag_glass",
               it("minecraft:glass") + [fl(m("hydrochloric_acid"), 50)], [ir(m("slag_glass"))], 40)
    processing("acid_etching", "etched_copper_cleaning",
               it("minecraft:oxidized_copper") + [fltag("%s:pickling_acids" % MOD, 25)],
               [ir("minecraft:copper_block")], 30)

    # Cryo-Quench Chamber (`cryo_quenching`: Red-hot Steel tempering, Frost Quartz, ice/obsidian)
    processing("cryo_quenching", "hardened_steel_chilled_brine",
               it(m("red_hot_steel_sheet")) + [fl(m("chilled_brine"), 100)], [ir(m("hardened_steel_sheet"))], 50)
    processing("cryo_quenching", "hardened_steel_liquid_nitrogen",
               it(m("red_hot_steel_sheet")) + [fl(m("liquid_nitrogen"), 50)], [ir(m("hardened_steel_sheet"))], 25)
    processing("cryo_quenching", "frost_quartz_liquid_nitrogen",
               [tg("c:gems/quartz"), fl(m("liquid_nitrogen"), 100)], [ir(m("frost_quartz"), 2)], 60)
    processing("cryo_quenching", "frost_quartz_chilled_brine",
               [tg("c:gems/quartz"), fl(m("chilled_brine"), 200)], [ir(m("frost_quartz"))], 80)
    processing("cryo_quenching", "blue_ice_quench",
               it("minecraft:packed_ice", 2) + [fl(m("liquid_nitrogen"), 100)], [ir("minecraft:blue_ice", 2)], 40)
    processing("cryo_quenching", "packed_ice_quench",
               it("minecraft:ice", 2) + [fl(m("chilled_brine"), 100)], [ir("minecraft:packed_ice", 2)], 40)
    processing("cryo_quenching", "obsidian_quench",
               it("minecraft:magma_block") + [fl(m("liquid_nitrogen"), 100)], [ir("minecraft:obsidian")], 40)

    # Solvent Extractor (`solvent_extracting`: Oil Sludge/Shale Ash recovery, Rosin/Latex/Wax/Dyes)
    processing("solvent_extracting", "oil_sludge_recovery",
               it(m("oil_sludge"), 2) + [fl(m("benzene"), 250)],
               [fr(m("base_oil"), 400), ir(m("brimstone"))], 100)
    processing("solvent_extracting", "oil_sludge_gasoline",
               it(m("oil_sludge"), 2) + [fl(m("gasoline"), 250)],
               [fr(m("base_oil"), 350), ir(m("paraffin_wax"))], 100)
    processing("solvent_extracting", "shale_ash_leach",
               it(m("shale_ash"), 2) + [fl(m("acetic_acid"), 250)],
               [ir(m("gypsum"), 2), ir(m("soda_ash"))], 100)
    processing("solvent_extracting", "rosin_from_spruce",
               [tg("minecraft:spruce_logs"), fl(m("methanol"), 200)],
               [ir(m("rosin"), 3), fr(m("pine_resin"), 200)], 80)
    processing("solvent_extracting", "rosin_from_bark_mulch",
               it(m("bark_mulch"), 4) + [fl(m("turpentine"), 200)],
               [ir(m("rosin"), 2), ir("minecraft:paper", 2)], 80)
    processing("solvent_extracting", "latex_from_jungle",
               [tg("minecraft:jungle_logs"), fl(m("methanol"), 200)],
               [fr(m("latex"), 400)], 80)
    processing("solvent_extracting", "paraffin_from_coal",
               it("minecraft:coal", 2) + [fl(m("benzene"), 250)],
               [ir(m("paraffin_wax"), 3), fr(m("fuel_gas"), 150)], 100)
    processing("solvent_extracting", "red_dye_extraction",
               it("minecraft:poppy", 2) + [fl(m("methanol"), 100)], [ir("minecraft:red_dye", 4)], 60)
    processing("solvent_extracting", "blue_dye_extraction",
               it("minecraft:cornflower", 2) + [fl(m("methanol"), 100)], [ir("minecraft:blue_dye", 4)], 60)
    processing("solvent_extracting", "yellow_dye_extraction",
               it("minecraft:dandelion", 2) + [fl(m("methanol"), 100)], [ir("minecraft:yellow_dye", 4)], 60)


def build():
    legacy()
    bronze_b()
    distilling()
    other_machines()


# ---- writing --------------------------------------------------------------------------------------------------------
def owned(path):
    """True if the generator owns this file (so a stale one may be deleted)."""
    rel = path.relative_to(RECIPES).parts
    if rel in (("fermenting", "cheese.json"), ("fermenting", "wood_mash.json")):  # tools/nature/gen_nature_{foundation,timber}.py
        return False
    if rel[0] in SUBDIR_TYPES:
        return len(rel) >= 2 and rel[1] == "fluids"
    return rel[0] in TOP_TYPES and len(rel) == 2


def write_all():
    changed = 0
    for path, data in WANTED.items():
        text = json.dumps(data, indent=2) + "\n"
        if not path.exists() or path.read_text() != text:
            path.parent.mkdir(parents=True, exist_ok=True)
            path.write_text(text)
            changed += 1
    for rtype in SUBDIR_TYPES + TOP_TYPES:
        base = RECIPES / rtype
        if not base.is_dir():
            continue
        for path in base.rglob("*.json"):
            if path not in WANTED and owned(path):
                path.unlink()
                changed += 1
    tag = DATA / "tags/fluid/pickling_acids.json"
    text = json.dumps(PICKLING_TAG, indent=2) + "\n"
    if not tag.exists() or tag.read_text() != text:
        tag.parent.mkdir(parents=True, exist_ok=True)
        tag.write_text(text)
        changed += 1
    return changed


# ---- checks ---------------------------------------------------------------------------------------------------------
METAL_RESULT = re.compile(r"(ingot|nugget|crystal|^[a-z_:]*raw_|ore_dust|_scrap$|molten_(iron|copper|gold|zinc|tin|bronze|steel|"
                          r"cast_iron|titanium|blazesteel|brass|lead|silver|nickel|aluminum|osmium|uranium|netherite))")


def results_of(data):
    """[(id, is_fluid)] of a recipe's results (Create 6 JSON `results`, vanilla `result`)."""
    out = []
    for r in data.get("results", []):
        if isinstance(r, dict) and "id" in r:
            out.append((r["id"], "amount" in r))
    r = data.get("result")
    if isinstance(r, dict):
        if "id" in r:
            out.append((r["id"], "amount" in r))
    return out


def ingredients_of(data):
    """([item ids], [fluid ids], [tags]) of a recipe's inputs."""
    items, fluids, tags = [], [], []
    ings = list(data.get("ingredients", []))
    for k in ("ingredient", "input", "log"):
        if k in data:
            ings.append(data[k] if isinstance(data[k], dict) else {"tag": data[k][1:]} if str(data[k]).startswith("#") else {})
    for i in ings:
        if not isinstance(i, dict):
            continue
        if "item" in i:
            items.append(i["item"])
        elif "fluid" in i:
            fluids.append(i["fluid"])
        elif i.get("type") == "neoforge:tag" and "tag" in i:
            tags.append("#" + i["tag"])
        elif "tag" in i:
            tags.append("#" + i["tag"])
    return items, fluids, tags


def all_recipes():
    for path in sorted(RECIPES.rglob("*.json")):
        try:
            yield path, json.loads(path.read_text())
        except json.JSONDecodeError:
            continue


def expansion_fluids():
    src = (ROOT / "src/main/java/com/more_recipes/even_more_recipes/fluids/ExpansionFluids.java").read_text()
    return re.findall(r'def\("([a-z_0-9]+):', src)


# Fluids a Java machine / block makes or uses (the recipe JSON can't show it).
JAVA_PRODUCED = {"crude_oil", "sour_crude", "seawater", "compressed_air", "nitrogen", "spent_coolant", "carbon_dioxide",
                 "liquid_nitrogen", "brine", "lye", "chlorine", "crude_hydrogen", "oxygen", "chilled_brine", "ammonia",
                 "diesel", "gasoline", "lpg", "petroleum_gas", "cider", "mead", "molten_glass", "molten_slag",
                 "wood_gas", "coal_gas", "sulfur_dioxide", "drilling_mud", "liquid_concrete",
                 "spent_mud"}
JAVA_CONSUMED = {"crude_oil", "diesel", "gasoline", "lpg", "petroleum_gas", "drilling_mud", "chilled_brine", "spent_coolant",
                 "liquid_nitrogen", "argon", "dry_hydrogen", "liquid_oxygen", "oxygen", "molten_salt", "molten_sulfur", "molten_glass",
                 "molten_slag", "wood_gas", "coal_gas", "methanol", "fish_oil", "benzene", "mead", "cider", "maple_syrup",
                 "cream", "vinegar", "liquid_concrete", "nitrogen", "carbon_dioxide", "sulfur_dioxide", "compressed_air",
                 "seawater", "turpentine", "acetic_acid", "latex", "tree_sap", "pine_resin", "varnish", "bitumen"}


def main():
    build()
    changed = write_all()
    errors = []

    # 1. No metal out of this generator's recipes (plastic and bakelite sheets are not metal).
    for path, data in WANTED.items():
        for rid, _ in results_of(data):
            if METAL_RESULT.search(rid.split(":")[-1]) and not rid.endswith(("plastic_sheet", "bakelite_sheet")):
                if rid.startswith(MOD + ":molten_salt") or rid.startswith(MOD + ":molten_sulfur"):
                    continue
                errors.append("metal out: %s makes %s" % (path.relative_to(RECIPES), rid))

    # 2-3. Whole-repo gates.
    produced, consumed = {}, {}
    graph = {}
    pickling = {f.split(":")[1] for f in PICKLING_TAG["values"] if "flowing" not in f}
    for path, data in all_recipes():
        rel = str(path.relative_to(RECIPES))
        items, fluids, tags = ingredients_of(data)
        if "#" + MOD + ":pickling_acids" in tags:
            fluids += [m(f) for f in pickling]
        res = results_of(data)
        if any("blazesteel_blend" in i or "blazesteel_crystal" in i for i in items) and not rel.startswith("fluxing/"):
            if path in WANTED:
                errors.append("Blazesteel Blend / Crystal consumed outside Bulk Fluxing: " + rel)
        for rid, _ in res:
            if rid == m("dry_hydrogen") and rel != "reacting/hydrogen_drying.json":
                errors.append("Dry Hydrogen made by %s (only reacting/hydrogen_drying may)" % rel)
            if rid == m("liquid_oxygen") and rel != "distilling/fluids/liquid_air.json" and m("liquid_air") not in fluids:
                errors.append("Liquid Oxygen made by %s (only recipes that consume Liquid Air may)" % rel)
        # Loop graph: only main flows count (at least 200 mB in and out), not reagents, catalysts or byproducts.
        big_in = {i["fluid"] for i in data.get("ingredients", []) if isinstance(i, dict) and i.get("fluid")
                  and i.get("amount", 0) >= 200}
        fout = [r["id"] for r in data.get("results", []) if isinstance(r, dict) and r.get("amount", 0) >= 200]
        for f in fluids:
            consumed.setdefault(f, set()).add(rel)
        for f in big_in:
            for o in fout:
                if o != f and "minecraft:water" not in (o, f):
                    graph.setdefault(f, set()).add(o)
        for rid, isf in res:
            if isf:
                produced.setdefault(rid, set()).add(rel)
        # The Cryo Chiller / Spout style fluid inputs of a tag are not tracked.
    # LOOPS_OK: closed solvent cycles that lose fluid on every pass and need an outside feed (Oil Works: the Amine
    # Treater sweetens Sour Gas with Lean Amine -> Rich Amine, and regenerating gives back 96%).
    # Siemens line (Fluid Expansion IV chat 3): Trichlorosilane is made from Hydrochloric Acid + Silicon Lump and deposits polysilicon, giving
    # back 50-60% of the acid: a recycle that loses fluid on every pass and eats silicon.
    LOOPS_OK = [{"lean_amine", "rich_amine"}, {"hydrochloric_acid", "trichlorosilane"}]
    # 4. Loops between different fluids (Tarjan-free DFS on the small graph).
    exp = {m(f) for f in expansion_fluids()}
    seen_cycles = set()

    def dfs(start, node, path, visited):
        for nxt in graph.get(node, ()):
            if nxt == start and len(path) > 1:
                seen_cycles.add(tuple(sorted(path)))
            elif nxt not in visited and nxt in exp:
                dfs(start, nxt, path + [nxt], visited | {nxt})

    for f in sorted(exp):
        dfs(f, f, [f], {f})
    for cyc in sorted(seen_cycles):
        if {c.split(":")[1] for c in cyc} in LOOPS_OK:
            continue
        errors.append("fluid loop: " + " <-> ".join(c.split(":")[1] for c in cyc))

    print("Fluid recipes: %d files (%d written or removed)." % (len(WANTED), changed))
    missing_p = [f for f in sorted(exp) if f not in produced and f.split(":")[1] not in JAVA_PRODUCED]
    missing_c = [f for f in sorted(exp) if f not in consumed and f.split(":")[1] not in JAVA_CONSUMED]
    if missing_p:
        print("WARNING no producer in any recipe JSON: " + ", ".join(f.split(":")[1] for f in missing_p))
    if missing_c:
        print("WARNING no consumer in any recipe JSON: " + ", ".join(f.split(":")[1] for f in missing_c))
    if errors:
        print("\n%d violation(s):" % len(errors))
        for e in errors:
            print("  " + e)
        return 1
    print("OK: no metal out, Blazesteel and Oxy-Hydrogen gates hold, no fluid loops.")
    return 0


if __name__ == "__main__":
    sys.exit(main())

#!/usr/bin/env python3
"""Generates the Gemworks recipes (chat 1, Lab Diamond) and checks the lab-gem rules over every recipe of the repo.

Usage (from the repo root): python3 tools/gemworks/gen_gemworks_recipes.py

Owns (deletes and rewrites) recipe/<each type of DIRS>/gemworks/.
Numbers come from tools/gemworks/gemworks_table.py. A rerun leaves `git status` clean. Exits 1 on a rule violation:
  (a) a lab item (graphite, grit, seed plate, lab rough gems, Diamond Sandpaper) is only ever made by a recipe in a
      gemworks/ directory;
  (b) a lab rough gem is only consumed by a recipe type of LAB_ROUGH_CONSUMERS (no Autoclave Grow, no smelting, ...);
  (c) no recipe turns a gem (Diamond, any rough diamond, lab rough) into graphite, grit or a seed plate;
  (d) no gemworks recipe makes metal (nuggets, ingots, dusts), and nothing in a gemworks recipe is a ore-line dust.
"""

import json
import shutil
import sys
from pathlib import Path

sys.path.insert(0, str(Path(__file__).resolve().parent))
import gemworks_table as T  # noqa: E402

ROOT = Path(__file__).resolve().parents[2]
RECIPES = ROOT / "src/main/resources/data/createevenmorerecipes/recipe"
MOD = T.MOD
DIRS = ("compacting", "mixing", "crafting", "hpht_pressing", "cvd_growing", "sandpaper_polishing",
        "milling", "blasting", "flame_fusion", "autoclaving", "faceting", "optics_grinding", "photonic_assembly")


def item(name):
    return {"item": name if ":" in name else "%s:%s" % (MOD, name)}


def fluid(name, amount):
    return {"type": "neoforge:single", "fluid": name if ":" in name else "%s:%s" % (MOD, name), "amount": amount}


def result(name, count=1, chance=None):
    out = {"id": name if ":" in name else "%s:%s" % (MOD, name)}
    if count != 1:
        out["count"] = count
    if chance is not None:
        out["chance"] = chance
    return out


def write(rel, data):
    path = RECIPES / rel
    path.parent.mkdir(parents=True, exist_ok=True)
    path.write_text(json.dumps(data, indent=2) + "\n")


def repeated(ingredient, n):
    return [dict(ingredient) for _ in range(n)]


def shaped(pattern, key, res, count=1):
    return {"type": "minecraft:crafting_shaped", "category": "misc", "pattern": pattern, "key": key,
            "result": {"count": count, "id": res}}


def build():
    # ---- Graphite ------------------------------------------------------------------------------------------------
    for (n, src), name in ((T.GRAPHITE_FROM_COKE, "coke"), (T.GRAPHITE_FROM_PETCOKE, "petroleum_coke"),
                           (T.GRAPHITE_FROM_CARBON_BLACK, "carbon_black")):
        write("compacting/gemworks/graphite_from_%s.json" % name,
              {"type": "create:compacting", "heat_requirement": "superheated",
               "ingredients": repeated(item(src), n), "results": [result("graphite")]})
    write("mixing/gemworks/graphite_from_methane.json",
          {"type": "create:mixing", "heat_requirement": "superheated",
           "ingredients": [fluid("liquid_methane", T.GRAPHITE_FROM_METHANE_MB)], "results": [result("graphite")]})
    write("crafting/gemworks/graphite_block.json",
          {"type": "minecraft:crafting_shapeless", "category": "building",
           "ingredients": repeated(item("graphite"), 9), "result": {"count": 1, "id": MOD + ":graphite_block"}})
    write("crafting/gemworks/graphite_from_block.json",
          {"type": "minecraft:crafting_shapeless", "category": "misc",
           "ingredients": [item("graphite_block")], "result": {"count": 9, "id": MOD + ":graphite"}})

    # ---- HPHT Press ----------------------------------------------------------------------------------------------
    for name, solvent, graphite, grit in T.HPHT_RUNS:
        write("hpht_pressing/gemworks/grit_%s.json" % name,
              {"type": MOD + ":hpht_pressing", "heat_requirement": "heated", "processing_time": T.HPHT_TIME,
               "ingredients": repeated(item("graphite"), graphite) + [solvent],
               "results": [result("industrial_diamond_grit", grit)]})

    # ---- Seed plate, CVD ---------------------------------------------------------------------------------------
    write("crafting/gemworks/diamond_seed_plate.json",
          shaped([" G ", "GWG", " G "], {"G": item("industrial_diamond_grit"), "W": item("silicon_wafer")},
                 MOD + ":diamond_seed_plate"))
    write("mixing/gemworks/cvd_feed_gas.json",
          {"type": "create:mixing",
           "ingredients": [fluid("liquid_methane", T.FEED_GAS_METHANE_MB), fluid("liquid_hydrogen", T.FEED_GAS_HYDROGEN_MB)],
           "results": [{"id": MOD + ":cvd_feed_gas", "amount": T.FEED_GAS_METHANE_MB + T.FEED_GAS_HYDROGEN_MB}]})
    write("cvd_growing/gemworks/lab_diamond.json",
          {"type": MOD + ":cvd_growing", "heat_requirement": "superheated", "processing_time": T.CVD_TIME,
           "ingredients": [item("diamond_seed_plate"), fluid("cvd_feed_gas", T.CVD_GAS_MB)],
           "results": [result("lab_rough_diamond"), result("flawless_lab_rough_diamond", chance=T.CVD_FLAWLESS_CHANCE)]})

    # ---- Polishing, sandpaper ------------------------------------------------------------------------------------
    write("sandpaper_polishing/gemworks/lab_rough_diamond.json",
          {"type": "create:sandpaper_polishing", "ingredients": [item("lab_rough_diamond")],
           "results": [result("minecraft:diamond", T.LAB_ROUGH_DIAMONDS)]})
    write("sandpaper_polishing/gemworks/flawless_lab_rough_diamond.json",
          {"type": "create:sandpaper_polishing", "ingredients": [item("flawless_lab_rough_diamond")],
           "results": [result("minecraft:diamond", T.FLAWLESS_LAB_ROUGH_DIAMONDS)]})
    write("crafting/gemworks/diamond_sandpaper.json",
          {"type": "minecraft:crafting_shapeless", "category": "equipment",
           "ingredients": [item("create:sand_paper"), item("minecraft:paper")] + repeated(item("industrial_diamond_grit"), T.SANDPAPER_GRIT),
           "result": {"count": 1, "id": MOD + ":diamond_sandpaper"}})

    build_new_gems()
    build_uses()

    # ---- Machines ------------------------------------------------------------------------------------------------
    write("crafting/gemworks/hpht_press.json",
          shaped(["SMS", "SPS", "SCS"], {"S": {"tag": MOD + ":gated/plates/steel"}, "M": item("thermal_mechanism"),
                                         "P": item("create:mechanical_press"), "C": item("create:brass_casing")},
                 MOD + ":hpht_press"))
    write("crafting/gemworks/cvd_reactor.json",
          shaped(["TMT", "GCG", "TET"], {"T": {"tag": MOD + ":gated/plates/titanium"}, "M": item("chemical_mechanism"),
                                         "G": {"tag": "c:glass_blocks"}, "C": item("create:fluid_tank"),
                                         "E": item("create:electron_tube")}, MOD + ":cvd_reactor"))


def build_new_gems():
    """Chat 2: the alumina line, the dopants, the Verneuil Furnace and Autoclave growth, polishing and storage blocks."""
    # Alumina line: Clay Ball -> Kaolin (millstone) -> acid leach (heated Mixer) -> Aluminium Hydroxide -> blast -> Alumina.
    write("milling/gemworks/kaolin.json",
          {"type": "create:milling", "ingredients": [item("minecraft:clay_ball")], "processing_time": T.KAOLIN_MILL_TIME,
           "results": [result("kaolin")]})
    write("mixing/gemworks/aluminium_hydroxide.json",
          {"type": "create:mixing", "heat_requirement": "heated",
           "ingredients": repeated(item("kaolin"), T.LEACH_KAOLIN) + [fluid("hydrochloric_acid", T.LEACH_ACID_MB),
                                                                       fluid("lye", T.LEACH_LYE_MB)],
           "results": [result("aluminium_hydroxide", T.LEACH_OUT)]})
    write("blasting/gemworks/alumina.json",
          {"type": "minecraft:blasting", "category": "misc", "cookingtime": T.CALCINE_TIME, "experience": 0.1,
           "ingredient": item("aluminium_hydroxide"), "result": {"id": MOD + ":alumina"}})
    write("mixing/gemworks/fluorosilicate_solution.json",
          {"type": "create:mixing",
           "ingredients": [fluid("silica_sol", T.FLUOROSILICATE_SILICA_MB), fluid("hydrofluoric_acid", T.FLUOROSILICATE_HF_MB)],
           "results": [{"id": MOD + ":fluorosilicate_solution", "amount": T.FLUOROSILICATE_SILICA_MB + T.FLUOROSILICATE_HF_MB}]})

    # Dopants: non-metal ingredients only.
    for gem, parts, out in T.DOPANTS:
        ingredients = []
        for name, count in parts:
            ingredients += repeated(item(name), count)
        write("mixing/gemworks/%s_dopant.json" % gem,
              {"type": "create:mixing", "ingredients": ingredients, "results": [result(gem + "_dopant", out)]})

    # Growth. Ruby and sapphire: Verneuil Furnace (flame fusion, Ultra heat).
    for gem in ("ruby", "sapphire"):
        write("flame_fusion/gemworks/%s.json" % gem,
              {"type": MOD + ":flame_fusion", "ultra": True, "processing_time": T.VERNEUIL_TIME,
               "ingredients": repeated(item("alumina"), T.VERNEUIL_ALUMINA) + [item(gem + "_dopant")],
               "results": [result("lab_rough_" + gem), result("flawless_lab_rough_" + gem, chance=T.VERNEUIL_FLAWLESS_CHANCE)]})
    # Topaz, peridot, opal: hydrothermal growth in the existing Autoclave.
    write("autoclaving/gemworks/topaz.json",
          {"type": MOD + ":autoclaving", "ultra": True, "processing_time": T.TOPAZ_TIME,
           "ingredients": repeated(item("alumina"), T.TOPAZ_ALUMINA) + [item("topaz_dopant"),
                                                                         fluid("fluorosilicate_solution", T.TOPAZ_SOLUTION_MB)],
           "results": [result("lab_rough_topaz"), result("flawless_lab_rough_topaz", chance=T.TOPAZ_FLAWLESS_CHANCE)]})
    write("autoclaving/gemworks/peridot.json",
          {"type": MOD + ":autoclaving", "heat_requirement": "superheated", "processing_time": T.PERIDOT_TIME,
           "ingredients": repeated(item("minecraft:sand"), T.PERIDOT_SAND) + [item("peridot_dopant"),
                                                                              fluid("nether_brine", T.PERIDOT_BRINE_MB)],
           "results": [result("lab_rough_peridot"), result("flawless_lab_rough_peridot", chance=T.PERIDOT_FLAWLESS_CHANCE)]})
    write("autoclaving/gemworks/opal.json",
          {"type": MOD + ":autoclaving", "heat_requirement": "heated", "processing_time": T.OPAL_TIME,
           "ingredients": repeated(item("minecraft:prismarine_shard"), T.OPAL_SHARDS) + [fluid("silica_sol", T.OPAL_SOL_MB)],
           "results": [result("lab_rough_opal"), result("flawless_lab_rough_opal", chance=T.OPAL_FLAWLESS_CHANCE)]})

    for gem in T.GEMS:
        write("sandpaper_polishing/gemworks/lab_rough_%s.json" % gem,
              {"type": "create:sandpaper_polishing", "ingredients": [item("lab_rough_" + gem)],
               "results": [result(gem, T.GEM_FROM_ROUGH)]})
        write("sandpaper_polishing/gemworks/flawless_lab_rough_%s.json" % gem,
              {"type": "create:sandpaper_polishing", "ingredients": [item("flawless_lab_rough_" + gem)],
               "results": [result(gem, T.GEM_FROM_FLAWLESS)]})
        write("crafting/gemworks/%s_block.json" % gem,
              {"type": "minecraft:crafting_shapeless", "category": "building",
               "ingredients": repeated(item(gem), 9), "result": {"count": 1, "id": "%s:%s_block" % (MOD, gem)}})
        write("crafting/gemworks/%s_from_block.json" % gem,
              {"type": "minecraft:crafting_shapeless", "category": "misc",
               "ingredients": [item(gem + "_block")], "result": {"count": 9, "id": "%s:%s" % (MOD, gem)}})

    write("crafting/gemworks/verneuil_furnace.json",
          shaped(["SMS", "SFS", "SCS"], {"S": {"tag": MOD + ":gated/plates/steel"}, "M": item("chemical_mechanism"),
                                         "F": item("minecraft:blast_furnace"), "C": item("create:brass_casing")},
                 MOD + ":verneuil_furnace"))


def cut_source(gem):
    """The ingredient of a gem at the Lapidary Bench: the common tag for vanilla gems, the item for the lab gems."""
    return {"tag": T.CUT_GEM_TAG[gem]} if gem in T.VANILLA_CUT_GEMS else item(gem)


def build_uses():
    """Chat 3: Lapidary Bench cuts, gem lamps and glass, gem lenses (Optics Bench), lens kits, optics tie-ins, the Bench."""
    grit = item("industrial_diamond_grit")
    for gem in T.CUT_GEMS:
        write("faceting/gemworks/%s_cabochon.json" % gem,
              {"type": MOD + ":faceting", "processing_time": T.CABOCHON_TIME,
               "ingredients": [cut_source(gem)] + repeated(grit, T.CABOCHON_GRIT), "results": [result(gem + "_cabochon")]})
        write("faceting/gemworks/%s_brilliant.json" % gem,
              {"type": MOD + ":faceting", "processing_time": T.BRILLIANT_TIME,
               "ingredients": [cut_source(gem)] + repeated(grit, T.BRILLIANT_GRIT), "results": [result(gem + "_brilliant")]})
        write("faceting/gemworks/%s_flawless_brilliant.json" % gem,
              {"type": MOD + ":faceting", "processing_time": T.FLAWLESS_TIME,
               "ingredients": [item(gem + "_brilliant")] + repeated(grit, T.FLAWLESS_GRIT),
               "results": [result(gem + "_flawless_brilliant")]})
        write("crafting/gemworks/%s_lamp.json" % gem,
              {"type": "minecraft:crafting_shapeless", "category": "building",
               "ingredients": [item(gem + "_brilliant"), item("minecraft:glowstone")],
               "result": {"count": T.LAMP_PER_CRAFT, "id": "%s:%s_lamp" % (MOD, gem)}})
        write("crafting/gemworks/%s_glass.json" % gem,
              shaped(["GGG", "GCG", "GGG"], {"G": item("minecraft:glass"), "C": item(gem + "_cabochon")},
                     "%s:%s_glass" % (MOD, gem), T.GLASS_PER_CRAFT))
    glass = fluid("molten_glass", T.LENS_GLASS_MB)
    for gem in T.LENS_GEMS:
        write("optics_grinding/gemworks/%s_lens.json" % gem,
              {"type": MOD + ":optics_grinding", "processing_time": T.LENS_TIME,
               "ingredients": [item(gem + "_flawless_brilliant"), item("optic_lens"), glass],
               "results": [result(gem + "_lens")]})
        write("crafting/gemworks/%s_lens_kit.json" % gem,
              shaped(["BLB", "BMB", " B "], {"B": item("create:brass_sheet"), "L": item(gem + "_lens"),
                                             "M": item("create:precision_mechanism")}, "%s:%s_lens_kit" % (MOD, gem)))
    # Optics tie-ins: a Sapphire Lens coats Precision Lenses, a Ruby Lens is the heart of a laser diode.
    write("optics_grinding/gemworks/sapphire_precision_lens.json",
          {"type": MOD + ":optics_grinding", "processing_time": T.PRECISION_LENS_TIME,
           "ingredients": [item("sapphire_lens"), glass], "results": [result("precision_lens", T.PRECISION_LENS_OUT)]})
    write("photonic_assembly/gemworks/ruby_laser_diode.json",
          {"type": MOD + ":photonic_assembly", "processing_time": T.RUBY_LASER_TIME,
           "ingredients": [item("led"), item("mirror"), item("mirror"), item("ruby_lens"), item("gold_wire")],
           "results": [result("laser_diode", T.RUBY_LASER_OUT)]})
    write("crafting/gemworks/lapidary_bench.json",
          shaped(["BPB", "GCG", "BBB"], {"B": item("create:brass_sheet"), "P": item("create:precision_mechanism"),
                                         "G": grit, "C": item("create:brass_casing")}, MOD + ":lapidary_bench"))


def results_of(data):
    out = []
    for r in data.get("results", []) or []:
        if isinstance(r, dict) and "id" in r:
            out.append(r["id"])
    res = data.get("result")
    if isinstance(res, dict):
        out.append(res.get("id") or res.get("item") or "")
    elif isinstance(res, str):
        out.append(res)
    return out


def ingredients_of(data):
    found = []

    def walk(x):
        if isinstance(x, dict):
            for k in ("item", "tag", "fluid"):
                if isinstance(x.get(k), str):
                    found.append(x[k])
            for v in x.values():
                walk(v)
        elif isinstance(x, list):
            for v in x:
                walk(v)

    for key in ("ingredients", "key", "ingredient", "input", "inputs"):
        if key in data:
            walk(data[key])
    return found


def check():
    lab = {MOD + ":" + i for i in T.LAB_ITEMS}
    lab_rough = {MOD + ":lab_rough_diamond", MOD + ":flawless_lab_rough_diamond"}
    new_gems = set()
    for g in T.GEMS:
        lab_rough |= {MOD + ":lab_rough_" + g, MOD + ":flawless_lab_rough_" + g}
        new_gems |= {MOD + ":" + g, MOD + ":" + g + "_block"}
    gems = lab_rough | new_gems | {"minecraft:diamond", MOD + ":rough_diamond", MOD + ":flawless_rough_diamond"}
    # Chat 3: a cut stone is a gem too (nothing turns it back into graphite, grit or a seed plate), and every cut is 1:1.
    gems |= {MOD + ":" + i for i in T.CUT_ITEMS}
    grit_like = {MOD + ":graphite", MOD + ":graphite_block", MOD + ":industrial_diamond_grit", MOD + ":diamond_seed_plate"}
    # The alumina line and the dopants are feed, never a product of a gem.
    grit_like |= {MOD + ":" + i for i in ("kaolin", "aluminium_hydroxide", "alumina")} | {MOD + ":%s_dopant" % g for g in T.DOPANT_GEMS}
    alumina_consumers = {MOD + ":alumina": T.ALUMINA_CONSUMERS, MOD + ":aluminium_hydroxide": ("minecraft:blasting",),
                         MOD + ":kaolin": ("create:mixing",)}
    metal_words = ("nugget", "ingot", "_dust", "dust_", "concentrate", "crystal")
    errors = []
    for path in sorted(RECIPES.rglob("*.json")):
        rel = path.relative_to(RECIPES).as_posix()
        data = json.loads(path.read_text())
        mine = "/gemworks/" in "/" + rel
        res = results_of(data)
        ing = set(ingredients_of(data))
        if data.get("type") == MOD + ":faceting":
            for r in data.get("results", []):
                if r.get("count", 1) != 1:
                    errors.append("%s: a faceting cut must be 1:1, not %s" % (rel, r.get("count")))
        for r in res:
            if r in lab and not mine:
                errors.append("%s: makes the lab item %s outside a gemworks/ directory" % (rel, r))
        if ing & lab_rough and data.get("type") not in T.LAB_ROUGH_CONSUMERS:
            errors.append("%s: type %s consumes a lab rough gem" % (rel, data.get("type")))
        for feed, allowed in alumina_consumers.items():
            if feed in ing and data.get("type") not in allowed and not rel.startswith("crafting/"):
                errors.append("%s: type %s consumes %s (allowed: %s)" % (rel, data.get("type"), feed, ", ".join(allowed)))
            if feed in ing and rel.startswith("crafting/") and not mine:
                errors.append("%s: a crafting recipe outside gemworks/ consumes %s" % (rel, feed))
        if ing & gems and set(res) & grit_like:
            errors.append("%s: turns a gem back into graphite, grit or a seed plate" % rel)
        if mine:
            for r in res:
                if r.startswith(MOD + ":") and any(w in r for w in metal_words):
                    errors.append("%s: a gemworks recipe makes %s (no metal, dust or crystal)" % (rel, r))
    return errors


def main():
    for d in DIRS:
        shutil.rmtree(RECIPES / d / "gemworks", ignore_errors=True)
    build()
    errors = check()
    for e in errors:
        print("RULE VIOLATION:", e)
    n = sum(1 for d in DIRS for _ in (RECIPES / d / "gemworks").glob("*.json"))
    print("Wrote %d Gemworks recipes, %d rule violations." % (n, len(errors)))
    sys.exit(1 if errors else 0)


if __name__ == "__main__":
    main()

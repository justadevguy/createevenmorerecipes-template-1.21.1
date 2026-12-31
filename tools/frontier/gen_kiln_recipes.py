#!/usr/bin/env python3
"""Generates the recipes of Frontier FR4 (the Pottery Kiln). Usage (from the repo root): python3 tools/frontier/gen_kiln_recipes.py

Owns (never hand-edit): every file of `recipe/kiln_firing/` except its `redstone/` subdirectory (the Redstone generator's) and the 16 glaze crafting
recipes `recipe/crafting/frontier/glaze_<colour>.json`. The Pottery Kiln's own crafting recipes
(`recipe/crafting/frontier/pottery_kiln.json`, `compressed_pottery_kiln.json`) are hand-written.

A kiln_firing recipe is Create's standard processing JSON; the first ingredient is the material (an entry repeated is a
count), an optional different last entry the glaze. `processing_time` is the cycle length in ticks (1 cycle fires up to
8 runs, Compressed 32).
"""

import json
import shutil
from pathlib import Path

ROOT = Path(__file__).resolve().parent.parent.parent
DATA = ROOT / "src/main/resources/data/createevenmorerecipes/recipe"
KILN = DATA / "kiln_firing"
CRAFTING = DATA / "crafting/frontier"
MOD = "createevenmorerecipes"

COLOURS = ["white", "orange", "magenta", "light_blue", "yellow", "lime", "pink", "gray", "light_gray", "cyan", "purple",
           "blue", "brown", "green", "red", "black"]


def item(name):
    return {"item": name}


def tag(name):
    return {"tag": name}


def result(name, count=1):
    r = {"id": name}
    if count != 1:
        r["count"] = count
    return r


def write(path, data):
    path.parent.mkdir(parents=True, exist_ok=True)
    path.write_text(json.dumps(data, indent=2) + "\n")


def kiln(name, ingredients, results, time=100):
    write(KILN / (name + ".json"), {
        "type": "%s:kiln_firing" % MOD,
        "ingredients": ingredients,
        "results": results,
        "processing_time": time,
    })


def main():
    # Everything but what other generators write here (redstone, alloys, oilworks, trades).
    if KILN.exists():
        for entry in KILN.iterdir():
            if entry.name in ("redstone", "alloys", "oilworks", "trades", "wrought_iron_ingot.json"):
                continue
            if entry.is_dir():
                shutil.rmtree(entry)
            else:
                entry.unlink()

    # Clay and ceramics.
    kiln("brick", [item("minecraft:clay_ball")], [result("minecraft:brick")])
    kiln("terracotta", [item("minecraft:clay")], [result("minecraft:terracotta")])
    kiln("firebrick", [item("%s:fireclay_ball" % MOD)], [result("%s:firebrick" % MOD)])
    kiln("decorated_pot", [item("minecraft:brick")] * 4, [result("minecraft:decorated_pot")], 200)
    for colour in COLOURS:
        kiln("glazed_terracotta/%s" % colour, [item("minecraft:%s_terracotta" % colour)],
             [result("minecraft:%s_glazed_terracotta" % colour)])
        # A glaze skips the stained step: plain terracotta + the glaze.
        kiln("glazing/%s" % colour, [item("minecraft:terracotta"), item("%s:glaze_%s" % (MOD, colour))],
             [result("minecraft:%s_glazed_terracotta" % colour)])

    # Stone and glass.
    kiln("glass", [tag("c:sands")], [result("minecraft:glass")])
    kiln("stone", [tag("c:cobblestones/normal")], [result("minecraft:stone")])
    kiln("deepslate", [item("minecraft:cobbled_deepslate")], [result("minecraft:deepslate")])
    kiln("smooth_stone", [item("minecraft:stone")], [result("minecraft:smooth_stone")])
    kiln("smooth_sandstone", [item("minecraft:sandstone")], [result("minecraft:smooth_sandstone")])
    kiln("smooth_red_sandstone", [item("minecraft:red_sandstone")], [result("minecraft:smooth_red_sandstone")])
    kiln("smooth_quartz", [item("minecraft:quartz_block")], [result("minecraft:smooth_quartz")])
    kiln("smooth_basalt", [item("minecraft:basalt")], [result("minecraft:smooth_basalt")])
    for src, dst in (("stone_bricks", "cracked_stone_bricks"), ("deepslate_bricks", "cracked_deepslate_bricks"),
                     ("deepslate_tiles", "cracked_deepslate_tiles"), ("nether_bricks", "cracked_nether_bricks"),
                     ("polished_blackstone_bricks", "cracked_polished_blackstone_bricks")):
        kiln(dst, [item("minecraft:" + src)], [result("minecraft:" + dst)])
    kiln("nether_brick", [item("minecraft:netherrack")], [result("minecraft:nether_brick")])

    # Fluid Expansion F8a: Cement (limestone and clay, for the Concentrate Mixer's Liquid Concrete) and the Ceramic Nozzle
    # (refractory Firebricks and clay, fired long).
    kiln("cement", [item("create:limestone"), item("create:limestone"), item("minecraft:clay_ball")],
         [result("%s:cement" % MOD, 2)], 200)
    kiln("ceramic_nozzle", [item("%s:firebrick" % MOD)] * 3 + [item("minecraft:clay_ball")] * 2,
         [result("%s:ceramic_nozzle" % MOD)], 300)

    # Odds and ends.
    kiln("sponge", [item("minecraft:wet_sponge")], [result("minecraft:sponge")])
    kiln("dried_kelp", [item("minecraft:kelp")], [result("minecraft:dried_kelp")])
    kiln("green_dye", [item("minecraft:cactus")], [result("minecraft:green_dye")])
    kiln("lime_dye", [item("minecraft:sea_pickle")], [result("minecraft:lime_dye")])

    # Charring: any log into Charcoal and a little Creosote.
    kiln("charcoal", [tag("minecraft:logs_that_burn")],
         [result("minecraft:charcoal"), {"id": "%s:creosote" % MOD, "amount": 25}], 200)

    # Glaze crafting: a dye, a clay ball and some sand make 4.
    for colour in COLOURS:
        write(CRAFTING / ("glaze_%s.json" % colour), {
            "type": "minecraft:crafting_shapeless",
            "category": "misc",
            "ingredients": [item("minecraft:%s_dye" % colour), item("minecraft:clay_ball"), tag("c:sands")],
            "result": {"count": 4, "id": "%s:glaze_%s" % (MOD, colour)},
        })
    print("Wrote the Pottery Kiln recipes.")


if __name__ == "__main__":
    main()

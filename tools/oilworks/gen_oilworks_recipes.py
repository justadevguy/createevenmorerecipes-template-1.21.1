#!/usr/bin/env python3
"""Oil Works O8: recipes of existing machines (Reformer, Distillation Column, Cryo Chiller, Gas Compressor, Chemical
Reactor, Create Mixer, Solvent Extractor, Dip Tank). Never hand-edit what it writes.

Usage (repo root): python3 tools/oilworks/gen_oilworks_recipes.py

Writes recipe/<type>/oilworks_o8/*.json only (other Oil Works generators own recipe/<type>/oilworks/ and
oilworks_sources/; this script never deletes anything outside its own directories). No metal outputs, no loops: nothing
here turns a product back into its input.
"""
import json
from pathlib import Path

ROOT = Path(__file__).resolve().parent.parent.parent
R = ROOT / "src/main/resources/data/createevenmorerecipes/recipe"
MOD = "createevenmorerecipes"
SUB = "oilworks_o8"
written = []


def f(fluid, amount):
    fid = fluid if ":" in fluid else f"{MOD}:{fluid}"
    return {"type": "neoforge:single", "fluid": fid, "amount": amount}


def fr(fluid, amount):
    fid = fluid if ":" in fluid else f"{MOD}:{fluid}"
    return {"id": fid, "amount": amount}


def it(item):
    return {"item": item if ":" in item else f"{MOD}:{item}"}


def ir(item, count=None, chance=None):
    d = {"id": item if ":" in item else f"{MOD}:{item}"}
    if count:
        d["count"] = count
    if chance:
        d["chance"] = chance
    return d


def put(rtype, name, data):
    path = R / rtype / SUB / (name + ".json")
    path.parent.mkdir(parents=True, exist_ok=True)
    path.write_text(json.dumps({"type": data.pop("type"), **data}, indent=2, ensure_ascii=False) + "\n",
                    encoding="utf-8")
    written.append(path)


def main():
    # Reformer: Naphtha -> Reformate (high octane) + Crude Hydrogen (Dry Hydrogen is Reactor-acid-drying only).
    put("reforming", "naphtha_to_reformate", {
        "type": f"{MOD}:reforming", "catalyst": it("zeolite_catalyst"), "heat_requirement": "superheated",
        "ingredients": [f("naphtha", 1000)],
        "results": [fr("reformate", 800), fr("crude_hydrogen", 150)], "processing_time": 200})

    # Distillation Column (results in tower-level order, like distilling/fluids/crude_oil.json).
    put("distilling", "reformate", {
        "type": f"{MOD}:distilling", "heat_requirement": "heated", "levels": [2, 3, 5, 8],
        "ingredients": [f("reformate", 1000)],
        "results": [fr("benzene", 150), fr("toluene", 300), fr("gasoline", 300), fr("petroleum_gas", 50)],
        "processing_time": 200})
    put("distilling", "lng", {
        "type": f"{MOD}:distilling", "cold": "cryogenic", "levels": [1, 2, 3, 6],
        "ingredients": [f("lng", 1000)],
        "results": [fr("lpg", 300), fr("fuel_gas", 500), fr("nitrogen", 50), fr("helium", 5)],
        "processing_time": 200})
    crude = [("bitumen", 150), ("fuel_oil", 150), ("base_oil", 100), ("diesel", 200), ("kerosene", 120),
             ("naphtha", 120), ("gasoline", 100), ("petroleum_gas", 60)]
    put("distilling", "desalted_crude", {
        "type": f"{MOD}:distilling", "heat_requirement": "heated", "levels": [1, 2, 3, 4, 5, 6, 7, 8],
        "item_levels": [4], "ingredients": [f("desalted_crude", 1000)],
        "results": [fr(n, int(a * 1.15)) for n, a in crude] + [ir("paraffin_wax", chance=0.35)],
        "processing_time": 200})
    put("distilling", "heavy_crude", {
        "type": f"{MOD}:distilling", "heat_requirement": "heated", "levels": [1, 2, 3, 4, 6, 8],
        "ingredients": [f("heavy_crude", 1000)],
        "results": [fr("bitumen", 300), fr("fuel_oil", 250), fr("base_oil", 80), fr("diesel", 200),
                    fr("gasoline", 50), fr("petroleum_gas", 40)], "processing_time": 240})

    # Hydrotreater: Lube Cut -> Base Oil.
    put("hydrotreating", "lube_cut_to_base_oil", {
        "type": f"{MOD}:hydrotreating", "heat_requirement": "superheated", "processing_time": 200,
        "catalyst": it("zeolite_catalyst"),
        "ingredients": [f("lube_cut", 1000), f("dry_hydrogen", 50)],
        "results": [fr("base_oil", 900)]})

    # Cryo Chiller / Gas Compressor.
    put("chilling", "natural_gas_to_lng", {
        "type": f"{MOD}:chilling", "cold": "frozen", "ingredients": [f("natural_gas", 1000)],
        "results": [fr("lng", 1000)], "processing_time": 200})
    put("gas_compressing", "natural_gas_to_lpg", {
        "type": f"{MOD}:gas_compressing", "processing_time": 100, "ingredients": [f("natural_gas", 4000)],
        "results": [fr("lpg", 1000)]})

    # Chemical Reactor.
    put("reacting", "alkylate", {
        "type": f"{MOD}:reacting", "heat_requirement": "heated", "processing_time": 200,
        "catalyst": it("zeolite_catalyst"),
        "ingredients": [f("propylene", 400), f("petroleum_gas", 400), f("sulfuric_acid", 200)],
        "results": [fr("alkylate", 900)]})
    put("reacting", "biodiesel", {
        "type": f"{MOD}:reacting", "heat_requirement": "heated", "processing_time": 240,
        "ingredients": [f("plant_oil", 1000), f("methanol", 200), f("lye", 100)],
        "results": [fr("biodiesel", 1000), fr("glycerin", 100)]})
    put("reacting", "lean_amine", {
        "type": f"{MOD}:reacting", "heat_requirement": "heated", "processing_time": 160,
        "ingredients": [f("ammonia", 500), f("ethylene", 500),
                        {"type": "neoforge:single", "fluid": "minecraft:water", "amount": 250}], "results": [fr("lean_amine", 800)]})
    put("reacting", "octane_booster", {
        "type": f"{MOD}:reacting", "processing_time": 160,
        "ingredients": [f("toluene", 500), f("methanol", 500)], "results": [fr("octane_booster", 800)]})
    put("reacting", "cetane_improver", {
        "type": f"{MOD}:reacting", "processing_time": 160,
        "ingredients": [f("nitric_acid", 300), f("petroleum_gas", 300)],
        "results": [fr("cetane_improver", 500)]})

    # Create Mixer.
    put("mixing", "fire_foam", {
        "type": "create:mixing",
        "ingredients": [it("soap"), f("minecraft:water", 500), f("carbon_dioxide", 500)],
        "results": [fr("fire_foam", 1000)]})
    put("mixing", "road_paint", {
        "type": "create:mixing",
        "ingredients": [it("minecraft:white_dye"), it("minecraft:white_dye"), f("varnish", 500)],
        "results": [fr("road_paint", 1000)]})

    # Solvent Extractor (Toluene).
    put("solvent_extracting", "rosin_from_spruce", {
        "type": f"{MOD}:solvent_extracting",
        "ingredients": [{"tag": "minecraft:spruce_logs"}, {"tag": "minecraft:spruce_logs"}, f("toluene", 150)],
        "results": [ir("rosin", count=3)], "processing_time": 80})
    put("solvent_extracting", "paraffin_from_sludge", {
        "type": f"{MOD}:solvent_extracting",
        "ingredients": [it("oil_sludge"), it("oil_sludge"), f("toluene", 200)],
        "results": [ir("paraffin_wax", count=2)], "processing_time": 100})
    put("solvent_extracting", "red_dye_from_beetroot", {
        "type": f"{MOD}:solvent_extracting",
        "ingredients": [it("minecraft:beetroot"), it("minecraft:beetroot"), f("toluene", 100)],
        "results": [ir("minecraft:red_dye", count=4)], "processing_time": 60})

    # Dip Tank: Toluene strips dye (paint stripper), one recipe per dyed wool.
    for colour in ("orange", "magenta", "light_blue", "yellow", "lime", "pink", "gray", "light_gray", "cyan",
                   "purple", "blue", "brown", "green", "red", "black"):
        put("dipping", f"toluene_strips_{colour}_wool", {
            "type": f"{MOD}:dipping",
            "ingredients": [it(f"minecraft:{colour}_wool"), f("toluene", 25)],
            "results": [ir("minecraft:white_wool")], "processing_time": 40})
    print(f"oilworks recipes: {len(written)} files")


if __name__ == "__main__":
    main()

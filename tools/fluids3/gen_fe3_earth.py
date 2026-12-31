#!/usr/bin/env python3
"""Fluid Expansion III chat 1 (Earth Fluids), wells and deposits: assets, data, recipes and lang. Never hand-edit what it writes.

Usage (from the repo root, needs Pillow): python3 tools/fluids3/gen_fe3_earth.py

Blocks: aquifer_well, geothermal_well (the Rain Catcher, Atmospheric Water Generator, Spa Bath and Hot Spring come from
gen_fe3_water.py). Writes, idempotently:
  assets: textures/block/fluids3/*.png, models/block/fluids3/*.json, blockstates/<id>.json, models/item/<id>.json
  data:   loot_table/blocks/<id>.json, minecraft pickaxe / needs_iron_tool tags, tags/worldgen/biome/{aquifer_rich,geothermal_rich}.json,
          recipe/crafting/fluids3/<id>.json
  lang:   one contiguous block (setdefault) plus in-place edits of the Seismic Surveyor texts that quote the report markers
"""

import json
import sys
from pathlib import Path

from PIL import Image  # noqa: F401  (oil helpers return PIL images)

ROOT = Path(__file__).resolve().parent.parent.parent
sys.path.insert(0, str(ROOT / "tools/workshop"))
sys.path.insert(0, str(ROOT / "tools/fluids"))
from workshop_common import box  # noqa: E402
import gen_oil_blocks as oil  # noqa: E402

ASSETS = ROOT / "src/main/resources/assets/createevenmorerecipes"
DATA = ROOT / "src/main/resources/data/createevenmorerecipes"
MC_TAGS = ROOT / "src/main/resources/data/minecraft/tags/block"
LANG = ASSETS / "lang/en_us.json"
MOD = "createevenmorerecipes"
K = "createevenmorerecipes."

BLOCKS = ["aquifer_well", "geothermal_well"]


def save(path, img):
    out = ASSETS / path
    out.parent.mkdir(parents=True, exist_ok=True)
    img.save(out)


def write_json(path, data):
    path.parent.mkdir(parents=True, exist_ok=True)
    path.write_text(json.dumps(data, indent=2) + "\n")


def tex(name):
    return "%s:block/fluids3/%s" % (MOD, name)


def textures():
    g, s = oil.GRAPHITE, oil.STEEL
    save("textures/block/fluids3/aquifer_ring.png", oil.band(oil.plate(g, 301), 3, 13, (0x3A, 0x8A, 0xC8), (0x1C, 0x4A, 0x78)))
    save("textures/block/fluids3/aquifer_vent.png", oil.grille(s, 302))
    save("textures/block/fluids3/geothermal_ring.png", oil.band(oil.plate(g, 311), 3, 13, (0xE0, 0x58, 0x1C), (0x78, 0x20, 0x08)))
    save("textures/block/fluids3/geothermal_vent.png", oil.grille(g, 312))


def models():
    out = ASSETS / "models/block/fluids3"
    plate = "%s:block/oil/wellhead_top" % MOD
    for name in BLOCKS:
        short = name.split("_")[0]
        write_json(out / (name + ".json"), {
            "textures": {"plate": plate, "ring": tex(short + "_ring"), "vent": tex(short + "_vent"), "particle": plate},
            "elements": [box((0, 0, 0), (16, 3, 16), "#plate"),
                         box((2, 3, 2), (14, 9, 14), "#ring"),
                         box((5, 9, 5), (11, 14, 11), "#vent"),
                         box((3, 14, 3), (13, 16, 13), "#plate")]})
        write_json(ASSETS / ("blockstates/%s.json" % name), {"variants": {"": {"model": "%s:block/fluids3/%s" % (MOD, name)}}})
        write_json(ASSETS / ("models/item/%s.json" % name), {"parent": "%s:block/fluids3/%s" % (MOD, name)})
        write_json(DATA / ("loot_table/blocks/%s.json" % name), {
            "type": "minecraft:block",
            "pools": [{"rolls": 1, "entries": [{"type": "minecraft:item", "name": "%s:%s" % (MOD, name)}],
                       "conditions": [{"condition": "minecraft:survives_explosion"}]}]})


def append_tag(path, ids):
    doc = json.loads(path.read_text())
    changed = False
    for bid in ids:
        full = "%s:%s" % (MOD, bid)
        if full not in doc["values"]:
            doc["values"].append(full)
            changed = True
    if changed:
        path.write_text(json.dumps(doc, indent=2) + "\n")


def tags():
    append_tag(MC_TAGS / "mineable/pickaxe.json", BLOCKS)
    append_tag(MC_TAGS / "needs_iron_tool.json", BLOCKS)
    write_json(DATA / "tags/worldgen/biome/aquifer_rich.json", {"values": [
        "#minecraft:is_forest", "#minecraft:is_taiga", "#minecraft:is_river", "minecraft:plains", "minecraft:sunflower_plains",
        "minecraft:meadow", "minecraft:swamp"]})
    write_json(DATA / "tags/worldgen/biome/geothermal_rich.json", {"values": [
        "#minecraft:is_badlands", "#minecraft:is_mountain", "minecraft:savanna_plateau", "minecraft:windswept_savanna",
        "minecraft:ice_spikes", "minecraft:dripstone_caves"]})


CAST = {"tag": "createevenmorerecipes:gated/plates/cast_iron"}


def item(i):
    return {"item": i}


def shapeless(name, ingredients):
    write_json(DATA / ("recipe/crafting/fluids3/%s.json" % name), {
        "type": "minecraft:crafting_shapeless", "category": "misc", "ingredients": ingredients,
        "result": {"id": "%s:%s" % (MOD, name), "count": 1}})


def recipes():
    shapeless("aquifer_well", [item("create:fluid_tank"), item("create:mechanical_pump"), CAST, CAST, CAST,
                               item("%s:thermal_mechanism" % MOD)])
    shapeless("geothermal_well", [item("%s:aquifer_well" % MOD), CAST, CAST, item("create:fluid_valve"),
                                  item("%s:thermal_mechanism" % MOD)])


LANG_BLOCK = {
    "block.%s.aquifer_well" % MOD: "Aquifer Well",
    "block.%s.aquifer_well.tooltip.summary" % MOD: "A passive well over an aquifer. Draws _200 mB/s_ times the richness of the groundwater of its chunk into an _8000 mB_ tank that pipes drain. No power needed.",
    "block.%s.aquifer_well.tooltip.condition1" % MOD: "One active Aquifer Well per chunk",
    "block.%s.aquifer_well.tooltip.behaviour1" % MOD: "About _1 chunk in 4_ has an aquifer (1 in 2 in green biomes). It recharges _2 mB/s_ up to its size, so a rich well runs dry and then gives what recharged. The Seismic Surveyor marks aquifers with their kind.",
    "block.%s.geothermal_well" % MOD: "Geothermal Well",
    "block.%s.geothermal_well.tooltip.summary" % MOD: "A deep well into a geothermal field. Draws _120 mB/s_ times the richness of Geothermal Brine (or Steam) into an _8000 mB_ tank that pipes drain. The field never runs dry.",
    "block.%s.geothermal_well.tooltip.condition1" % MOD: "At or below Y 0, one active Geothermal Well per chunk",
    "block.%s.geothermal_well.tooltip.behaviour1" % MOD: "About _1 chunk in 14_ has a field (1 in 4 in badlands and mountains). Brine heats a Heat Exchanger with no fuel; steam condenses in a Water Treatment Tower.",
    # goggles
    K + "fluids3.well.no_aquifer": "No aquifer under this chunk",
    K + "fluids3.well.no_field": "No geothermal field under this chunk",
    K + "fluids3.well.too_shallow": "Too shallow: dig down to Y %s or lower",
    K + "fluids3.well.other_well": "Another well drains this chunk",
    K + "fluids3.well.aquifer": "%1$s aquifer: %2$s of %3$s B",
    K + "fluids3.well.rate": "Pumping %s mB/s",
    K + "fluids3.well.full": "Tank full (%s mB/s)",
    K + "fluids3.well.type.fresh": "Fresh",
    K + "fluids3.well.type.hard": "Hard",
    K + "fluids3.well.type.warm": "Warm",
    K + "fluids3.well.type.brine": "Brine",
    K + "fluids3.well.type.sulfur": "Sulfur",
    K + "fluids3.well.type.carbonic": "Carbonic",
    K + "fluids3.well.field.brine": "Liquid field (Geothermal Brine)",
    K + "fluids3.well.field.steam": "Dry steam field (Geothermal Steam)",
    K + "fluids3.well.field.sour_steam": "Sour steam field (Fumarole Gas)",
    K + "fluids3.well.field.none": "No field",
    # Display Source
    K + "display_source.earth_well": "Aquifer / Geothermal Well",
    K + "display_source.earth_well.empty": "Empty",
    K + "display_source.earth_well.tank": "%1$s: %2$s / %3$s mB",
    K + "display_source.earth_well.rate": "Rate: %s mB/s",
    K + "display_source.earth_well.status.idle": "Idle",
    K + "display_source.earth_well.status.pumping": "Pumping",
    K + "display_source.earth_well.status.full": "Tank full",
    K + "display_source.earth_well.status.other_well": "Another well drains this chunk",
    K + "display_source.earth_well.status.no_deposit": "No deposit",
    K + "display_source.earth_well.status.too_shallow": "Too shallow",
    # Seismic Surveyor: water and heat grid
    K + "fluids.surveyor.water_title": "Aquifers and geothermal fields",
    K + "fluids.surveyor.water_legend": "f fresh, h hard, w warm, b brine, s sulfur, c carbonic water; T hot brine, S steam, X sour steam",
    K + "fluids.surveyor.own_aquifer": "This chunk: %1$s aquifer, %2$s B now, richness %3$s",
    # JEI info pages
    K + "info.fluids3.aquifer_well": "About one chunk in four has an aquifer of 100 to 400 buckets (one in two in forests, taigas, rivers, plains, meadows and swamps): fresh, hard, warm, brine, sulfur or carbonic water. An Aquifer Well draws 200 mB/s times the richness into an 8000 mB tank that pipes drain, and the aquifer recharges 2 mB/s, so a drained one gives what recharged. One active Aquifer Well per chunk. The Seismic Surveyor marks aquifers with the letter of their kind.",
    K + "info.fluids3.geothermal_well": "About one chunk in fourteen has a geothermal field (one in four in badlands and mountains): 60%% liquid (Geothermal Brine), 25%% dry steam, 15%% sour steam (Fumarole Gas). A Geothermal Well at Y 0 or below draws 120 mB/s times the richness into an 8000 mB tank that pipes drain. The field never runs dry. Geothermal Brine is a fuel of the Heat Exchanger (Heated, 8 mB per 60 ticks of work, 1 Salt per 500 mB). One active Geothermal Well per chunk.",
}

# Existing texts that quote the Surveyor's markers, edited in place: key -> (old, new)
LANG_EDITS = {
    K + "info.fluids.seismic_surveyor": ("", "A second grid marks aquifers by kind (f fresh, h hard, w warm, b brine, s sulfur, c carbonic) and geothermal fields (T hot brine, S steam, X sour steam)."),
}


def lang():
    data = json.loads(LANG.read_text(encoding="utf-8"))
    for key, (old, new) in LANG_EDITS.items():
        current = data.get(key)
        if current is None:
            continue
        if old is None:
            data[key] = new
        elif old == "":
            if new not in current:
                data[key] = current + " " + new
        elif old in current and new not in current:
            data[key] = current.replace(old, new)
    for key, value in LANG_BLOCK.items():
        data.setdefault(key, value)
    LANG.write_text(json.dumps(data, indent=2, ensure_ascii=True) + "\n", encoding="utf-8")


if __name__ == "__main__":
    textures()
    models()
    tags()
    recipes()
    lang()
    print("fluids3 earth wells: %d blocks" % len(BLOCKS))

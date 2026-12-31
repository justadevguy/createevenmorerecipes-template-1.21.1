#!/usr/bin/env python3
"""Fluid Expansion V chat 5: Diving Air Pump, District Radiator, Snow Gun and Item Flume (models, loot, crafting, tags, lang, JEI pages).
The hatchery, raceway, extractor, ice maker, diving gear, Waterworks, advancements and scenes come from the tables.

    python3 tools/fluids5/gen_living.py
"""

import sys
from pathlib import Path

TOOLS = Path(__file__).resolve().parents[1]
sys.path[:0] = [str(TOOLS)]
import genlib as g  # noqa: E402

# Recipes that share a grid get their signature item back when this script exits (tools/recipe_variants.py).
sys.path.insert(0, str(Path(__file__).resolve().parents[1]))
import recipe_variants  # noqa: E402,F401

M = "createevenmorerecipes:"
PICK = "minecraft:block/mineable/pickaxe"
TURNS = (("north", 0), ("east", 90), ("south", 180), ("west", 270))


def model(path, textures, boxes, **extra):
    face = lambda t: {f: t for f in ("north", "south", "east", "west", "up", "down")}
    g.write_model(path, {"parent": "minecraft:block/block", "textures": {**textures, "particle": textures["body"]},
                         "elements": [g.box(a, b, face(t)) for a, b, t in boxes], **extra})


def state(name, variants):
    g.write_json(g.ASSETS / ("blockstates/%s.json" % name), variants)


def turned(mdl, y):
    return {"model": mdl, **({"y": y} if y else {})}


def pump():
    model("block/diving_air_pump/block", {"body": M + "block/bronze_sheet_block", "side": "create:block/andesite_casing",
                                          "brass": "create:block/brass_block"},
          [((0, 0, 0), (16, 4, 16), "#side"), ((2, 4, 2), (14, 12, 14), "#body"), ((5, 12, 5), (11, 16, 11), "#brass")])
    state("diving_air_pump", {"variants": {"facing=%s" % s: turned(M + "block/diving_air_pump/block", y) for s, y in TURNS}})


def radiator():
    fins = [((x, 2, 2), (x + 2, 15, 14), "#fin") for x in (1, 4, 7, 10, 13)]
    for name, fin in (("block", M + "block/cast_iron_sheet_block"), ("warm", "minecraft:block/copper_block")):
        model("block/district_radiator/%s" % name, {"body": M + "block/cast_iron_sheet_block", "fin": fin},
              [((0, 0, 1), (16, 2, 15), "#body"), ((0, 11, 6), (16, 13, 10), "#body")] + fins)
    state("district_radiator", {"variants": {"warm=false": {"model": M + "block/district_radiator/block"},
                                             "warm=true": {"model": M + "block/district_radiator/warm"}}})


def snow_gun():
    model("block/snow_gun/block", {"body": M + "block/steel_sheet_block", "side": "create:block/andesite_casing"},
          [((3, 0, 3), (13, 3, 13), "#side"), ((6, 3, 6), (10, 8, 10), "#side"), ((4, 8, 2), (12, 15, 14), "#body"),
           ((5, 9, 0), (11, 14, 2), "#side")])
    state("snow_gun", {"variants": {"facing=%s" % s: turned(M + "block/snow_gun/block", y) for s, y in TURNS}})


def flume():
    wall = {"body": "minecraft:block/cut_copper"}
    # the dry model runs north to south
    model("block/item_flume/block", wall, [((0, 0, 0), (16, 3, 16), "#body"), ((0, 3, 0), (2, 9, 16), "#body"),
                                           ((14, 3, 0), (16, 9, 16), "#body")])
    model("block/item_flume/water", {"body": "minecraft:block/light_blue_stained_glass"}, [((2, 3, 0), (14, 5, 16), "#body")],
          render_type="minecraft:translucent")
    wet = "|".join(str(i) for i in range(1, 33))
    state("item_flume", {"multipart": [
        {"when": {"facing": s}, "apply": turned(M + "block/item_flume/block", y)} for s, y in TURNS] + [
        {"when": {"facing": s, "reach": wet}, "apply": turned(M + "block/item_flume/water", y)} for s, y in TURNS]})


BLOCKS = {
    "diving_air_pump": ("Diving Air Pump", ["PTP", "SCS", "PMP"],
                        {"P": "#createevenmorerecipes:gated/plates/bronze", "T": "create:fluid_tank", "S": "create:shaft",
                         "C": "create:mechanical_pump", "M": M + "thermal_mechanism"},
                        "Turned at 16 RPM or more, it gives air to anyone under water within 32 blocks who wears a Surface Diving "
                        "Helmet. A trail of bubbles shows the line.",
                        "Feeds air to _divers_.", ("With a shaft turning", "Divers in a _Surface Diving Helmet_ within 32 blocks breathe.")),
    "district_radiator": ("District Radiator", ["PFP", "FMF", "PFP"],
                          {"P": "#createevenmorerecipes:gated/plates/cast_iron", "F": "create:fluid_pipe", "M": M + "thermal_mechanism"},
                          "Pipe in Steam or hot Thermal Oil. Players within 12 blocks stop freezing, and snow and ice around it thaw. "
                          "100 mB a second: Steam comes back as 80 mB of Water, hot oil as Thermal Oil. It does not heat machines. "
                          "A redstone signal shuts it off.",
                          "Warms a _district_.", ("Fed Steam or hot oil", "Thaws snow and ice within _12_ blocks and keeps players warm.")),
    "snow_gun": ("Snow Gun", [" N ", "PTP", "PMP"],
                 {"P": "#createevenmorerecipes:gated/plates/steel", "N": "create:fluid_pipe", "T": "create:fluid_tank",
                  "M": M + "thermal_mechanism"},
                 "Filled with water and powered by redstone, it blows snow over the ground up to 8 blocks in front, three layers "
                 "deep, using 25 mB a layer. It does nothing in the Nether.",
                 "Blows _snow_.", ("With a redstone signal", "Covers the ground in front with snow, _25 mB_ of water a layer.")),
    "item_flume": ("Item Flume", ["C C", "CCC"], {"C": "create:copper_sheet"},
                   "A water channel that carries dropped items the way it faces. Put water against its head: it stays wet for 32 "
                   "pieces downstream. Sneak while placing to turn it round.",
                   "Floats _items_ along.", ("With water at its head", "Carries dropped items for _32_ pieces.")),
}


def main():
    pump()
    radiator()
    snow_gun()
    flume()
    entries = {"createevenmorerecipes.device.part.heating": "Heating", "createevenmorerecipes.device.part.returned": "Returned"}
    for name, (title, pattern, key, info, tip, when) in BLOCKS.items():
        g.block_item(name, M + "block/%s/block" % name)
        g.loot(name)
        g.shaped("crafting/fluids5/" + name, pattern, key, name, *([8] if name == "item_flume" else []))
        entries["block.createevenmorerecipes." + name] = title
        entries.update(g.info(name, info))
        entries.update(g.tooltip("block.createevenmorerecipes." + name, tip, when))
    g.tag(PICK, list(BLOCKS))
    g.lang(entries)


if __name__ == "__main__":
    main()

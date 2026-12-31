#!/usr/bin/env python3
"""Sifting Industry chat 8: the Worm Bin and the graded soils (models, textures, loot, tags, crafting, lang, JEI pages,
advancements). Worms and Leaf Mould are in items_table.py, the Soil Grader in machines_table.py.

Usage (from the repo root): python3 tools/sifting/gen_soil.py
"""
import sys
from pathlib import Path

sys.path.insert(0, str(Path(__file__).resolve().parents[1]))
import genlib as g

# Recipes that share a grid get their signature item back when this script exits (tools/recipe_variants.py).
sys.path.insert(0, str(Path(__file__).resolve().parents[1]))
import recipe_variants  # noqa: E402,F401

PLANKS, LOG = "minecraft:block/spruce_planks", "minecraft:block/stripped_spruce_log"
SOILS = {"graded_loam": [(0.0, (52, 34, 22)), (0.5, (112, 80, 50)), (1.0, (164, 126, 84))],
         "black_earth": [(0.0, (26, 18, 12)), (0.5, (70, 48, 32)), (1.0, (130, 104, 68))]}


def assets():
    for soil, ramp in SOILS.items():
        g.save_texture("block/%s" % soil, g.recolour(g.minecraft_texture("block/dirt"), ramp))
        g.write_model("block/%s/block" % soil, {"parent": "minecraft:block/cube_all", "textures": {"all": g.ref("block/%s" % soil)}})
        g.cube_blockstate(soil)
        g.block_item(soil)
    walls = [g.box([0, 0, 0], [16, 14, 2], "#planks"), g.box([0, 0, 14], [16, 14, 16], "#planks"),
             g.box([0, 0, 2], [2, 14, 14], "#planks"), g.box([14, 0, 2], [16, 14, 14], "#planks")]
    walls += [g.box([x, 0, z], [x + 2.2, 14.5, z + 2.2], "#wood") for x in (-0.1, 13.9) for z in (-0.1, 13.9)]
    walls.append(g.box([2, 0, 2], [14, 10, 14], "#soil"))
    g.write_model("block/worm_bin/block", {"parent": "minecraft:block/block", "textures": {
        "planks": PLANKS, "wood": LOG, "soil": g.ref("block/black_earth"), "particle": PLANKS}, "elements": walls})
    g.cube_blockstate("worm_bin")
    g.block_item("worm_bin")


def data():
    for block in ("worm_bin", "graded_loam", "black_earth"):
        g.loot(block)
    g.tag("minecraft:block/mineable/axe", ["worm_bin"])
    g.tag("minecraft:block/mineable/shovel", ["graded_loam", "black_earth"])
    g.tag("minecraft:block/dirt", ["graded_loam", "black_earth"])
    g.shaped("crafting/worm_bin", ["P P", "PDP", "PPP"], {"P": "#minecraft:planks", "D": "minecraft:dirt"}, "worm_bin")


def lang():
    entries = {"block.%s.%s" % (g.MOD, k): v for k, v in
               {"worm_bin": "Worm Bin", "graded_loam": "Graded Loam", "black_earth": "Black Earth"}.items()}
    entries.update(g.tooltip("block.%s.worm_bin" % g.MOD, "Worms turn scraps into Rich Compost.",
                             ("With worms and scraps", "Makes compost over time, and now and then a new worm.")))
    entries.update(g.tooltip("block.%s.graded_loam" % g.MOD, "Graded soil.", ("Under a crop", "Gives it extra growth now and then.")))
    entries.update(g.tooltip("block.%s.black_earth" % g.MOD, "The best graded soil.",
                             ("Under a crop", "Gives it extra growth often.")))
    entries.update(g.info("worm_bin", "Put up to 16 Earthworms or Grubs in, then compostable scraps (by hand or hopper)."
                   " 8 scraps make 1 Rich Compost, with a 25%% chance of a new worm. 16 worms eat one scrap a second."))
    entries.update(g.info("graded_loam", "Use Graded Loam as dirt, or put it under farmland. The plant above gets extra growth ticks now"
                   " and then."))
    entries.update(g.info("black_earth", "Like Graded Loam, but it feeds the plant above much more often."))
    entries["createevenmorerecipes.info.workshop.fisher_bait.worms"] = (
        "Worm bait for a Mechanical Fisher over water: one item per catch, %s%%%% fish / %s%%%% junk / %s%%%% treasure"
        " (instead of 85 / 10 / 5) and %s%%%% faster.").replace("%%%%", "%%")
    entries.update(g.advancement("workshop/worm_bin", "worm_bin", "workshop/sifter", "Down to Earth", "Make a Worm Bin"))
    entries.update(g.advancement("workshop/black_earth", "black_earth", "workshop/soil_grader", "Black Gold", "Make Black Earth"))
    g.lang(entries)


assets()
data()
lang()

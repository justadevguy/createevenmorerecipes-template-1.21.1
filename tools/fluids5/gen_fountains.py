#!/usr/bin/env python3
"""Fluid Expansion V chat 1: the Drinking Fountain and Water Cooler (models, loot, crafting, tags, lang, JEI page, advancements).

    python3 tools/fluids5/gen_fountains.py
"""

import sys
from pathlib import Path

sys.path.insert(0, str(Path(__file__).resolve().parents[1]))
import genlib as g  # noqa: E402

STEEL = "minecraft:block/iron_block"
BLUE = "minecraft:block/light_blue_concrete"
STONE = "minecraft:block/smooth_stone"


def model(name, textures, boxes):
    refs = {k: v for k, v in textures.items()}
    refs["particle"] = textures["body"]
    g.write_model("block/%s/block" % name, {"parent": "minecraft:block/block", "textures": refs,
                                            "elements": [g.box(*b) for b in boxes]})


def main():
    face = lambda t: {f: t for f in ("north", "south", "east", "west", "up", "down")}
    model("drinking_fountain", {"body": STONE, "bowl": STEEL, "water": BLUE}, [
        ((5, 0, 5), (11, 9, 11), face("#body")), ((2, 9, 2), (14, 11, 14), face("#bowl")),
        ((2, 11, 2), (14, 13, 3), face("#bowl")), ((2, 11, 13), (14, 13, 14), face("#bowl")),
        ((2, 11, 3), (3, 13, 13), face("#bowl")), ((13, 11, 3), (14, 13, 13), face("#bowl")),
        ((3, 11, 3), (13, 12, 13), face("#water")), ((7, 12, 11), (9, 16, 13), face("#bowl"))])
    model("water_cooler", {"body": "minecraft:block/white_concrete", "bowl": STEEL, "water": BLUE}, [
        ((4, 0, 4), (12, 9, 12), face("#body")), ((5, 9, 5), (11, 10, 11), face("#bowl")),
        ((5, 10, 5), (11, 16, 11), face("#water")), ((6, 5, 3), (10, 7, 4), face("#bowl"))])
    for name in ("drinking_fountain", "water_cooler"):
        g.cube_blockstate(name)
        g.block_item(name)
        g.loot(name)
        g.tag("minecraft:block/mineable/pickaxe", [name])
    g.shaped("crafting/fluids5/drinking_fountain", ["ZBZ", " P ", " S "],
             {"Z": "#c:ingots/zinc", "B": "minecraft:bowl", "P": "create:fluid_pipe", "S": "minecraft:smooth_stone"}, "drinking_fountain")
    g.shaped("crafting/fluids5/water_cooler", ["G", "T", "I"],
             {"G": "minecraft:glass", "T": "create:fluid_tank", "I": "#c:plates/iron"}, "water_cooler")
    entries = {}
    entries.update({"block.createevenmorerecipes.drinking_fountain": "Drinking Fountain",
                    "block.createevenmorerecipes.water_cooler": "Water Cooler",
                    "createevenmorerecipes.device.part.drinking_water": "Water"})
    entries.update(g.tooltip("block.createevenmorerecipes.drinking_fountain",
                             "Pipe water in, then drink from it with an _empty hand_.",
                             ("When drunk from", "Uses _250 mB_. What you get depends on the water.")))
    entries.update(g.tooltip("block.createevenmorerecipes.water_cooler",
                             "A _Drinking Fountain_ that can be chilled for stronger sips.",
                             ("Beside a Cold Plate", "At _Chilled_ or colder, effects last _twice_ as long.")))
    page = ("Holds 2000 mB, piped in. Right-click with an empty hand to drink 250 mB: Potable Water regenerates, Mineral Water "
            "quickens walking and digging, Soft Water gives absorption, Chilled Water resists fire, and plain water only puts out "
            "a burning player.")
    entries.update(g.info("drinking_fountain", page))
    entries.update(g.info("water_cooler", page + " A Water Cooler beside a Cold Plate (Chilled or colder) doubles how long effects last."))
    entries.update(g.advancement("fluid5/drinking_fountain", "drinking_fountain", "createevenmorerecipes:fluid5/membrane_press",
                                 "Stay Hydrated", "Make a Drinking Fountain"))
    entries.update(g.advancement("fluid5/water_cooler", "water_cooler", "createevenmorerecipes:fluid5/drinking_fountain",
                                 "Office Gossip", "Make a Water Cooler"))
    g.lang(entries)


if __name__ == "__main__":
    main()

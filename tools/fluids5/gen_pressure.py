#!/usr/bin/env python3
"""Fluid Expansion V chat 4: Intensifier Pump and Hydraulic Jack (models, textures, loot, crafting, tags, lang, JEI pages). The fluids,
Waterjet Cutter, Parts Washer, Water Monitor, washer gear, advancements and scenes come from tools/tables.

    python3 tools/fluids5/gen_pressure.py
"""

import sys
from pathlib import Path

TOOLS = Path(__file__).resolve().parents[1]
sys.path[:0] = [str(TOOLS)]
import genlib as g  # noqa: E402

M = "createevenmorerecipes:"
PICK = "minecraft:block/mineable/pickaxe"


def model(name, textures, boxes):
    face = lambda t: {f: t for f in ("north", "south", "east", "west", "up", "down")}
    g.write_model("block/%s/block" % name, {
        "parent": "minecraft:block/block", "textures": {**textures, "particle": textures["body"]},
        "elements": [g.box(a, b, face(t)) for a, b, t in boxes]})


def pump():
    model("intensifier_pump", {"body": M + "block/carbon_steel_casing", "side": "create:block/andesite_casing",
                               "ram": M + "block/carbon_steel_sheet_block"},
          [((0, 0, 0), (16, 4, 16), "#side"), ((2, 4, 1), (14, 12, 15), "#body"), ((5, 12, 4), (11, 16, 12), "#ram"),
           ((0, 6, 6), (2, 10, 10), "#ram"), ((14, 6, 6), (16, 10, 10), "#ram")])
    g.write_json(g.ASSETS / "blockstates/intensifier_pump.json", {"variants": {
        "facing=%s" % side: {"model": M + "block/intensifier_pump/block", **({"y": y} if y else {})}
        for side, y in (("north", 0), ("east", 90), ("south", 180), ("west", 270))}})


def jack():
    model("hydraulic_jack", {"body": M + "block/carbon_steel_casing", "ram": M + "block/carbon_steel_sheet_block"},
          [((1, 0, 1), (15, 4, 15), "#body"), ((4, 4, 4), (12, 12, 12), "#body"), ((5, 12, 5), (11, 14, 11), "#ram"),
           ((2, 14, 2), (14, 16, 14), "#ram")])
    model("jack_ram", {"body": M + "block/carbon_steel_sheet_block"},
          [((5, 0, 5), (11, 14, 11), "#body"), ((2, 14, 2), (14, 16, 14), "#body")])
    for name in ("hydraulic_jack", "jack_ram"):
        g.write_json(g.ASSETS / ("blockstates/%s.json" % name), {"variants": {"": {"model": M + "block/%s/block" % name}}})


def main():
    pump()
    jack()
    for name in ("intensifier_pump", "hydraulic_jack"):
        g.block_item(name, M + "block/%s/block" % name)
        g.loot(name)
    g.block_item("jack_ram", M + "block/jack_ram/block")
    g.write_json(g.DATA / "loot_table/blocks/jack_ram.json", {"type": "minecraft:block", "pools": []})
    g.tag(PICK, ["intensifier_pump", "hydraulic_jack", "jack_ram"])
    g.shaped("crafting/fluids5/intensifier_pump", ["PTP", "SCS", "PMP"],
             {"P": "#createevenmorerecipes:gated/plates/carbon_steel", "T": "create:fluid_tank", "S": "create:shaft",
              "C": "create:mechanical_pump", "M": M + "thermal_mechanism"}, "intensifier_pump")
    g.shaped("crafting/fluids5/hydraulic_jack", [" P ", " R ", "PMP"],
             {"P": "#createevenmorerecipes:gated/plates/carbon_steel", "R": "create:piston_extension_pole",
              "M": M + "thermal_mechanism"}, "hydraulic_jack")

    entries = {"block.createevenmorerecipes.intensifier_pump": "Intensifier Pump",
               "block.createevenmorerecipes.hydraulic_jack": "Hydraulic Jack",
               "block.createevenmorerecipes.jack_ram": "Jack Ram",
               "createevenmorerecipes.device.part.water": "Water",
               "createevenmorerecipes.device.part.pressurised": "Pressurised"}
    pump_text = ("Pipe water in and turn it at 64 RPM or more: every 250 mB comes out as High-Pressure Water, which it pushes into a "
                 "tank touching it. Faster is quicker.")
    entries.update(g.info("intensifier_pump", pump_text))
    entries.update(g.info("hydraulic_jack", "Filled with High-Pressure Water, it pushes the block above it up by one while it has a "
                          "redstone signal from the side or below, using 250 mB a lift, and lets it down when the signal stops. It "
                          "leaves chests, machines and unbreakable blocks alone, and needs free space to lift into."))
    entries.update(g.tooltip("block.createevenmorerecipes.intensifier_pump", "Squeezes water to _High Pressure_.",
                             ("With a shaft turning", "Takes _64 RPM_ or more. Fills the tanks touching it.")))
    entries.update(g.tooltip("block.createevenmorerecipes.hydraulic_jack", "Raises the block above by _one_.",
                             ("With a redstone signal", "Uses _250 mB_ of High-Pressure Water a lift. Lets go without the signal.")))
    g.lang(entries)


if __name__ == "__main__":
    main()

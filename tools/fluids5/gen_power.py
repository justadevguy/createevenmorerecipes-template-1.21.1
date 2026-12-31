#!/usr/bin/env python3
"""Fluid Expansion V chat 3: Salinity Power Unit, Chain Pump and Pumped Storage (models, textures, loot, crafting, tags, lang,
JEI pages, advancements). Current and Tesla Turbine come from tables/generators_table.py, the hull blocks from decor/gen_decor.py.

    python3 tools/fluids5/gen_power.py
"""

import json
import sys
from pathlib import Path

TOOLS = Path(__file__).resolve().parents[1]
sys.path[:0] = [str(TOOLS), str(TOOLS / "tables")]
import genlib as g  # noqa: E402
import gen_generators  # noqa: E402

M = "createevenmorerecipes:"
PICK = "minecraft:block/mineable/pickaxe"


class Unowned:
    def file(self, *paths):
        pass

    def tag(self, *args):
        pass


def salinity():
    look = {"id": "salinity_power_unit", "look": ("steel", (80, 190, 170)), "fuel": "water"}
    for name, compressed in (("salinity_power_unit", False), ("compressed_salinity_power_unit", True)):
        gen_generators.assets(Unowned(), look, name, compressed)
        g.tag(PICK, [name])


def chain_pump():
    face = lambda t: {f: t for f in ("north", "south", "east", "west", "up", "down")}
    boxes = [((0, 0, 0), (16, 3, 16), "#body"), ((1, 3, 1), (4, 16, 15), "#side"), ((12, 3, 1), (15, 16, 15), "#side"),
             ((4, 13, 2), (12, 16, 14), "#body"), ((6, 0, 4), (10, 13, 6), "#chain"), ((6, 0, 10), (10, 13, 12), "#chain")]
    g.write_model("block/chain_pump/block", {
        "parent": "minecraft:block/block",
        "textures": {"body": M + "block/steel_casing", "side": "create:block/andesite_casing", "chain": "minecraft:block/chain",
                     "particle": M + "block/steel_casing"},
        "elements": [g.box(a, b, face(t)) for a, b, t in boxes], "render_type": "minecraft:cutout"})
    g.write_json(g.ASSETS / "blockstates/chain_pump.json", {"variants": {
        "facing=%s" % side: {"model": M + "block/chain_pump/block", **({"y": y} if y else {})}
        for side, y in (("north", 0), ("east", 90), ("south", 180), ("west", 270))}})
    g.block_item("chain_pump")
    g.loot("chain_pump")
    g.tag(PICK, ["chain_pump"])


def pumped_storage():
    def swap(text):
        return (text.replace(M + "block/steel_casing", M + "block/cast_iron_casing")
                .replace(M + "block/flywheel_accumulator_disc", "minecraft:block/blue_ice")
                .replace("block/flywheel_accumulator/", "block/pumped_storage/"))
    for n in ["frame"] + ["charge_%d" % i for i in range(5)]:
        source = json.loads((g.ASSETS / ("models/block/flywheel_accumulator/%s.json" % n)).read_text())
        g.write_json(g.ASSETS / ("models/block/pumped_storage/%s.json" % n), json.loads(swap(json.dumps(source))))
    for rel in ("blockstates/%s.json", "models/item/%s.json"):
        text = (g.ASSETS / (rel % "flywheel_accumulator")).read_text()
        g.write_json(g.ASSETS / (rel % "pumped_storage"), json.loads(swap(text)))
    loot = (g.DATA / "loot_table/blocks/flywheel_accumulator.json").read_text()
    g.write_json(g.DATA / "loot_table/blocks/pumped_storage.json", json.loads(loot.replace("flywheel_accumulator", "pumped_storage")))
    g.tag(PICK, ["pumped_storage"])


def main():
    salinity()
    chain_pump()
    pumped_storage()
    g.shaped("crafting/fluids5/salinity_power_unit", ["PBP", "BCB", "PTP"],
             {"P": "#createevenmorerecipes:gated/plates/steel", "B": M + "membrane", "C": "create:fluid_tank",
              "T": M + "thermal_mechanism"}, "salinity_power_unit")
    g.shaped("crafting/fluids5/compressed_salinity_power_unit", ["GMG", "SUS", "GSG"],
             {"G": M + "steel_gear", "M": M + "thermal_mechanism", "S": M + "steel_sheet_block", "U": M + "salinity_power_unit"},
             "compressed_salinity_power_unit")
    g.shaped("crafting/fluids5/chain_pump", ["ICI", "ASA", "ICI"],
             {"I": "#c:plates/iron", "C": "minecraft:chain", "A": "create:andesite_alloy", "S": "create:shaft"}, "chain_pump")
    g.shaped("crafting/fluids5/pumped_storage", ["PSP", "WTW", "PMP"],
             {"P": "#createevenmorerecipes:gated/plates/steel", "S": "create:shaft", "W": "create:water_wheel",
              "T": "create:fluid_tank", "M": M + "thermal_mechanism"}, "pumped_storage")

    entries = {"block.createevenmorerecipes.salinity_power_unit": "Salinity Power Unit",
               "block.createevenmorerecipes.compressed_salinity_power_unit": "Compressed Salinity Power Unit",
               "block.createevenmorerecipes.chain_pump": "Chain Pump",
               "block.createevenmorerecipes.pumped_storage": "Pumped Storage",
               "createevenmorerecipes.device.part.lifted": "Lifted"}
    salt = ("Pipe in Brine and fresh water (water, soft, potable or rain water). Each second 250 mB of each become 500 mB of "
            "Brackish Water and turn the back shaft at 16 RPM with 1,024 su. A full outlet or a redstone signal stops it.")
    entries.update(g.info("salinity_power_unit", salt))
    entries.update(g.info("compressed_salinity_power_unit", salt + " The Compressed unit gives 4x the su for 4x the fluid."))
    pump = ("Lifts liquid from a source block up to 32 blocks straight below it, a bucket at a time, without pipes. Needs 16 RPM; "
            "faster is quicker. Water with two source neighbours is never used up. Pipe it out, or set a tank on top.")
    entries.update(g.info("chain_pump", pump))
    entries.update(g.info("pumped_storage", "Stores spare rotation as water raised to a reservoir: a fluid tank with water up to 24 "
                          "blocks above. More water and more height store more, up to 5,120 su·min. It charges and pays back like a "
                          "Flywheel Accumulator at up to 1,024 su, but only 70%% of what it takes comes back. The water is not used up."))
    entries.update(g.tooltip("block.createevenmorerecipes.chain_pump", "Lifts liquid from far _below_ without pipes.",
                             ("With a shaft turning", "Takes a bucket at a time from a source up to _32 blocks_ straight down.")))
    entries.update(g.tooltip("block.createevenmorerecipes.pumped_storage", "Stores spare _stress_ as raised water, at a _loss_.",
                             ("With a tank above", "Water up to 24 blocks above sets the capacity: _more_ and _higher_ holds more."),
                             ("When the power goes out", "Keeps the shaft turning. Only _70%%_ of the charge comes back.")))
    for path, icon, parent, title, text in (
            ("salinity_power_unit", "salinity_power_unit", "membrane_press", "Worth Its Salt", "Make a Salinity Power Unit"),
            ("chain_pump", "chain_pump", "drinking_fountain", "From the Deep", "Make a Chain Pump"),
            ("pumped_storage", "pumped_storage", "chain_pump", "Uphill Battle", "Make Pumped Storage")):
        entries.update(g.advancement("fluid5/" + path, icon, M + "fluid5/" + parent, title, text))
    g.lang(entries)


if __name__ == "__main__":
    main()

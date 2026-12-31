#!/usr/bin/env python3
"""Generates the Oil Expansion chat 9 (fuel and power) assets, recipes, loot, tags, lang and advancements. Never hand-edit
them. Usage (from the repo root, needs Pillow): python3 tools/fluids/gen_power.py

The Java is fluids/power/ (Drum Filling Line, Filling Station, Engine Sump; the Pyro
Turbocharger also boosts an oiled Combustion Engine). The Trunk Station is a line in
tools/tables/links_table.py, Heavy Marine Diesel one in fluids_table.py.
"""

import sys
from pathlib import Path

sys.path.insert(0, str(Path(__file__).resolve().parent))
sys.path.insert(0, str(Path(__file__).resolve().parents[1]))
import genlib as g
from gen_drilling import STEEL
from gen_heavy import TEX, banded, tex

K = g.MOD + "."

BLOCKS = {  # id: (title, stripe colour, elements, facing)
    "drum_filling_line": ("Drum Filling Line", (210, 170, 40), [
        ((0, 0, 0), (16, 5, 16)), ((0, 5, 12), (16, 14, 16)), ((3, 11, 3), (13, 14, 12)), ((6, 8, 5), (10, 11, 9)),
        ((3, 5, 2), (13, 7, 11))], True),
    "filling_station": ("Filling Station", (190, 40, 30), [
        ((2, 0, 4), (14, 2, 12)), ((3, 2, 5), (13, 14, 11)), ((2, 14, 4), (14, 16, 12)), ((13, 6, 7), (15, 12, 9))], False),
    "engine_sump": ("Engine Sump", (150, 104, 24), [
        ((0, 0, 0), (16, 8, 16)), ((2, 8, 2), (14, 11, 14)), ((6, 11, 6), (10, 14, 10))], False),
}

CRAFT = {
    "drum_filling_line": (["PSP", "FMF", "PKP"], {"P": "#createevenmorerecipes:gated/plates/cast_iron", "S": "create:spout",
                                                   "F": "create:fluid_pipe", "M": "thermal_mechanism",
                                                   "K": "create:shaft"}),
    "filling_station": (["PCP", "PFP", "PMP"], {"P": "#createevenmorerecipes:gated/plates/steel", "C": "create:content_observer",
                                                "F": "fuel_pump", "M": "create:precision_mechanism"}),
    "engine_sump": (["P P", "PMP", "PPP"], {"P": "#createevenmorerecipes:gated/plates/steel", "M": "thermal_mechanism"}),
}

TOOLTIPS = {
    "drum_filling_line": ("Fills _Jerrycans_, _Steel Drums_ and buckets from its tank.",
                          ("When turned", "Fills one _container_ at a time, faster at higher speed."),
                          ("When fed", "Pipes bring the fluid, chutes bring empties and take full ones.")),
    "filling_station": ("Sells the _fuel_ in its tank.",
                        ("Owner uses an item", "Names the _price_ of 1000 mB."),
                        ("Used with a container", "Takes the price and _fills_ it.")),
    "engine_sump": ("Keeps a _Combustion Engine_ in _Motor Oil_.",
                    ("Next to an engine", "Fuel lasts a third longer."),
                    ("When it runs", "Half the Motor Oil comes back as _Spent Oil_.")),
}

INFO = {
    "drum_filling_line": "Fills Jerrycans, Steel Drums and buckets with any fluid from its 8000 mB tank, one full container at a "
                         "time. Needs a shaft.",
    "filling_station": "Holds 8000 mB of fuel. Its owner uses any item on it to name the price of 1000 mB; others use a "
                       "Jerrycan or bucket on it and pay that from their inventory. The owner takes the till by hand or hopper.",
    "engine_sump": "Put it against a Combustion Engine and pipe in Motor Oil. Each unit of fuel then lasts a third longer, "
                   "1 mB of oil a second is used and half of it comes back as Spent Oil, to be distilled again. A Turbocharger beside an "
                   "oiled engine gives 50%% more stress capacity; fuel and oil then run down twice as fast.",
}

LANG = {
    K + "filling_station.price": "Price: %s x %s per 1000 mB",
    K + "filling_station.no_price": "No price set yet",
    K + "filling_station.not_owner": "Only the owner can set the price",
    K + "filling_station.empty": "The station cannot fill that",
    K + "filling_station.cannot_pay": "You need %s x %s",
    K + "filling_station.till_full": "The till is full",
    K + "combustion.oiled": "Running on Motor Oil",
    K + "combustion.turbo": "Turbocharged",
    K + "device.part.fluid": "Tank",
    K + "device.part.containers": "Empties",
    K + "device.part.filled": "Filled",
    K + "device.part.fuel": "Fuel",
    K + "device.part.till": "Till",
    K + "device.part.motor_oil": "Motor Oil",
    K + "device.part.spent_oil": "Spent Oil",
}


def assets():
    folder = g.ASSETS / "textures" / TEX
    for uid, (title, colour, boxes, facing) in BLOCKS.items():
        banded(STEEL, uid, colour).save(folder / ("power_%s.png" % uid))
        g.write_model("block/%s/block" % uid, {
            "parent": "minecraft:block/block",
            "textures": {"all": tex("power_" + uid), "particle": tex("power_" + uid)},
            "elements": [g.box(a, b, "#all") for a, b in boxes]})
        (g.facing_blockstate if facing else g.cube_blockstate)(uid)
        g.block_item(uid)
        g.loot(uid)
        g.tag("minecraft:block/mineable/pickaxe", [uid])


def data():
    lang = dict(LANG)
    for uid, (title, _, _, _) in BLOCKS.items():
        pattern, key = CRAFT[uid]
        g.shaped("crafting/oil_expansion/" + uid, pattern, key, uid)
        lang["block.%s.%s" % (g.MOD, uid)] = title
        summary, *pairs = TOOLTIPS[uid]
        lang.update(g.tooltip("block.%s.%s" % (g.MOD, uid), summary, *pairs))
        lang.update(g.info(uid, INFO[uid]))
    lang.update(g.advancement("oil_expansion/full_drum", "drum_filling_line", "oil_expansion/crumbs",
                              "Roll Out the Barrel", "Build a Drum Filling Line"))
    lang.update(g.advancement("oil_expansion/open_for_business", "filling_station", "oil_expansion/full_drum",
                              "Open for Business", "Build a Filling Station"))
    lang.update(g.advancement("oil_expansion/well_oiled", "engine_sump", "oil_expansion/crumbs",
                              "Well Oiled", "Build an Engine Sump"))
    return lang


if __name__ == "__main__":
    assets()
    g.lang(data())

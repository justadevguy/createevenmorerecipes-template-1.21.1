#!/usr/bin/env python3
"""Generates the Oil Expansion chat 3 (well stream and recovery) assets, recipes, loot, tags, lang and advancements.
Never hand-edit them.

Usage (from the repo root, needs Pillow): python3 tools/fluids/gen_recovery.py

The Java is fluids/recovery/; the four fluid textures and buckets come from gen_fluid_textures.py.
"""

import sys
from pathlib import Path

sys.path.insert(0, str(Path(__file__).resolve().parent))
sys.path.insert(0, str(Path(__file__).resolve().parents[1]))
import genlib as g
from gen_drilling import GREY, STEEL, faces, plate

B = "block.%s." % g.MOD
I = "item.%s." % g.MOD
K = "%s.fluids." % g.MOD
FLUIDS = {"live_crude": "Live Crude", "sour_live_crude": "Sour Live Crude",
          "produced_water": "Produced Water", "injection_water": "Injection Water"}
MACHINES = ("three_phase_separator", "compressed_three_phase_separator", "produced_water_treater",
            "compressed_produced_water_treater", "injection_well", "gas_lift_valve")


def tex(name):
    return "%s:block/oil_expansion/%s" % (g.MOD, name)


def textures():
    folder = g.ASSETS / "textures/block/oil_expansion"
    folder.mkdir(parents=True, exist_ok=True)
    for name, ramp in (("recovery_side", GREY), ("recovery_side_compressed", STEEL), ("recovery_drum", STEEL)):
        plate(ramp, name).save(folder / (name + ".png"))


def models():
    def block(name, side, elements):
        g.write_model("block/%s/block" % name, {
            "parent": "minecraft:block/block", "textures": {"side": tex(side), "drum": tex("recovery_drum"),
                                                            "particle": tex(side)},
            "elements": elements})
        g.cube_blockstate(name)

    for prefix, side in (("", "recovery_side"), ("compressed_", "recovery_side_compressed")):
        # A lying drum on two saddles, with the shaft seat on top.
        block(prefix + "three_phase_separator", side, [
            g.box((0, 0, 1), (4, 4, 15), "#side"), g.box((12, 0, 1), (16, 4, 15), "#side"),
            g.box((0, 4, 2), (16, 14, 14), "#drum"), g.box((5, 14, 5), (11, 16, 11), "#side")])
        # An upright settling vessel with a lid.
        block(prefix + "produced_water_treater", side, [
            g.box((0, 0, 0), (16, 3, 16), "#side"), g.box((2, 3, 2), (14, 13, 14), "#drum"),
            g.box((1, 13, 1), (15, 15, 15), "#side"), g.box((5, 15, 5), (11, 16, 11), "#side")])
    block("injection_well", "recovery_side", [
        g.box((0, 0, 0), (16, 4, 16), "#side"), g.box((4, 4, 4), (12, 12, 12), "#drum"),
        g.box((2, 6, 6), (14, 10, 10), "#side"), g.box((3, 12, 3), (13, 16, 13), "#side")])
    block("gas_lift_valve", "recovery_side", [
        g.box((3, 0, 3), (13, 3, 13), "#side"), g.box((6, 3, 6), (10, 10, 10), "#drum"),
        g.box((0, 5, 6), (16, 9, 10), "#drum"), g.box((5, 10, 5), (11, 12, 11), "#side"),
        g.box((3, 13, 7), (13, 14, 9), "#side")])
    for name in MACHINES:
        g.block_item(name)
        g.loot(name)
        g.tag("minecraft:block/mineable/pickaxe", [name])
    g.tag("fluid/viscous", [prefix + name for name in ("live_crude", "sour_live_crude") for prefix in ("", "flowing_")])


CI = "#%s:gated/plates/cast_iron" % g.MOD
CRAFT = "crafting/oil_expansion/"


def recipes():
    g.shaped(CRAFT + "three_phase_separator", ["PPP", "TMT", "PSP"],
             {"P": CI, "T": "create:fluid_tank", "M": "thermal_mechanism", "S": "create:shaft"}, "three_phase_separator")
    g.shaped(CRAFT + "produced_water_treater", ["PSP", "WMW", "PTP"],
             {"P": CI, "S": "create:shaft", "W": "minecraft:iron_bars", "M": "thermal_mechanism",
              "T": "create:fluid_tank"}, "produced_water_treater")
    g.shaped(CRAFT + "injection_well", ["PSP", "FMF", "PFP"],
             {"P": CI, "S": "create:shaft", "F": "create:fluid_pipe", "M": "thermal_mechanism"}, "injection_well")
    g.shapeless(CRAFT + "gas_lift_valve", [CI, CI, "create:fluid_pipe", "create:fluid_valve", "thermal_mechanism"],
                "gas_lift_valve")
    for name in ("three_phase_separator", "produced_water_treater"):
        g.shaped(CRAFT + "compressed_" + name, ["GMG", "SBS", "GSG"],
                 {"G": "#%s:gated/gears/cast_iron" % g.MOD, "M": "thermal_mechanism", "S": "cast_iron_sheet_block",
                  "B": name}, "compressed_" + name)

    for name, stream, oil, gas in (("live_crude", "live_crude", "crude_oil", "petroleum_gas"),
                                   ("sour_live_crude", "sour_live_crude", "sour_crude", "sour_gas")):
        g.processing("three_phase_separating", "three_phase_separating/" + name, [g.fluid(stream, 1000)],
                     [g.fluid_out(oil, 850), g.fluid_out(gas, 200), g.fluid_out("produced_water", 250)], time=100)
    g.processing("water_treating", "water_treating/injection_water",
                 [g.fluid("produced_water", 500), g.fluid("minecraft:water", 500)],
                 [g.fluid_out("injection_water", 1000), g.fluid_out("crude_oil", 25)], time=100)
    g.processing("water_treating", "water_treating/brine", [g.fluid("produced_water", 1000)],
                 [g.fluid_out("brine", 400), g.fluid_out("crude_oil", 50)], time=200, heat="heated")


ADVANCEMENTS = [
    ("live_stream", "three_phase_separator", "createevenmorerecipes:oil_expansion/drill_deeper", "Live Stream",
     "Build a Three-Phase Separator for the crude of your drilled well"),
    ("second_wind", "injection_well", "createevenmorerecipes:oil_expansion/live_stream", "Second Wind",
     "Build an Injection Well to revive a drained deposit"),
]


def advancements():
    lang = {}
    for name, icon, parent, title, description in ADVANCEMENTS:
        key = "advancements.%s.oil_expansion.%s." % (g.MOD, name)
        g.write_json(g.DATA / ("advancement/oil_expansion/%s.json" % name), {
            "display": {"icon": {"id": g.ref(icon)}, "title": {"translate": key + "title"},
                        "description": {"translate": key + "description"}, "frame": "task", "show_toast": True,
                        "announce_to_chat": True, "hidden": False},
            "parent": parent,
            "criteria": {"done": {"trigger": "minecraft:inventory_changed",
                                  "conditions": {"items": [{"items": [g.ref(icon)]}]}}},
            "requirements": [["done"]]})
        lang[key + "title"] = title
        lang[key + "description"] = description
    return lang


def lang(extra):
    names = {
        B + "three_phase_separator": "Three-Phase Separator",
        B + "compressed_three_phase_separator": "Compressed Three-Phase Separator",
        B + "produced_water_treater": "Produced Water Treater",
        B + "compressed_produced_water_treater": "Compressed Produced Water Treater",
        B + "injection_well": "Injection Well", B + "gas_lift_valve": "Gas Lift Valve",
        "%s.recipe.three_phase_separating" % g.MOD: "Three-Phase Separating",
        "%s.recipe.water_treating" % g.MOD: "Water Treating",
        K + "injection_well.restored": "Restored %s of %s buckets",
        K + "gas_lift_valve.lifting": "Lifting with Petroleum Gas",
        K + "gas_lift_valve.empty": "No Petroleum Gas",
    }
    for fid, name in FLUIDS.items():
        names[I + fid + "_bucket"] = name + " Bucket"
        names["fluid_type.%s.%s" % (g.MOD, fid)] = name
    for status, text in (("idle", "Idle"), ("slow", "Needs at least 32 RPM"), ("not_drilled", "Drill this chunk first"),
                         ("no_fluid", "Needs Injection Water, Carbon Dioxide or Steam"),
                         ("wrong_fluid", "Steam only helps heavy oil"), ("not_drained", "Waiting: the oil is not drained"),
                         ("spent", "This chunk has been flooded already"), ("injecting", "Injecting"),
                         ("flooding", "Steam flooding: heavy oil flows faster")):
        names[K + "injection_well." + status] = text
    info = "%s.info.fluids." % g.MOD
    names[info + "three_phase_separator"] = (
        "A drilled well brings up Live Crude instead of Crude Oil (Sour Live Crude from a sour one; heavy oil is "
        "unchanged). 1000 mB of it splits into 850 mB of crude, 200 mB of Petroleum Gas (Sour Gas if sour) and 250 mB "
        "of Produced Water.")
    names[info + "produced_water_treater"] = (
        "500 mB of Produced Water washed with 500 mB of water makes 1000 mB of Injection Water and skims 25 mB of crude. "
        "Heated from below with Produced Water alone, 1000 mB boils down to 400 mB of Brine and 50 mB of crude.")
    names[info + "injection_well"] = (
        "Set it in a drilled chunk and drive it at 32 RPM or more. It injects 200 mB/s at 64 RPM and puts oil back into a "
        "drained deposit: each mB of Injection Water returns 0.5 mB (0.25 in heavy oil), Carbon Dioxide or Steam 1 mB. "
        "At most 30%% of the capacity comes back, once per chunk. Steam works only on heavy oil, and while the oil lasts "
        "it warms it so the Pumpjack pumps 1.2x instead of 0.7x.")
    names[info + "gas_lift_valve"] = (
        "Place beside a Wellhead and pipe in Petroleum Gas. The Pumpjack or Production Choke pumps 1.35x faster, using "
        "0.1 mB of gas per mB of oil (pumping boosts are capped at 3.5x together). A choked deep well also keeps "
        "flowing down to 0.5 bar per metre of depth instead of 0.75.")
    for block, summary, pairs in (
            ("three_phase_separator", "Splits _Live Crude_ into oil, gas and water.", [("When powered", "Takes _Live Crude_.")]),
            ("compressed_three_phase_separator", "A _faster_ Separator with _bigger_ tanks.",
             [("When powered", "Needs 8x the stress.")]),
            ("produced_water_treater", "Makes _Injection Water_ or _Brine_ from _Produced Water_.",
             [("When powered", "Skims a little crude too.")]),
            ("compressed_produced_water_treater", "A _faster_ Treater with _bigger_ tanks.",
             [("When powered", "Needs 8x the stress.")]),
            ("injection_well", "Pushes oil back into a _drained_ deposit.",
             [("When powered in a drilled chunk", "Takes _Injection Water_, _Carbon Dioxide_ or _Steam_.")]),
            ("gas_lift_valve", "Speeds a _Wellhead_ with _Petroleum Gas_.",
             [("When beside a Wellhead", "Pumping is _1.35x_ faster.")])):
        names.update(g.tooltip(B + block, summary, *pairs))
    g.lang({**names, **extra})


if __name__ == "__main__":
    textures()
    models()
    recipes()
    lang(advancements())

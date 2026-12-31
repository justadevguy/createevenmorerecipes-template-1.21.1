#!/usr/bin/env python3
"""Generates the Oil Expansion chat 5 (tar) assets, recipes, loot, tags, lang and advancements. Never hand-edit them.

Usage (from the repo root, needs Pillow): python3 tools/fluids/gen_tar.py

The Java is fluids/tar/ (+ the tar_stilling ChemRecipe kind).
"""

import json
import sys
from pathlib import Path

sys.path.insert(0, str(Path(__file__).resolve().parent))
sys.path.insert(0, str(Path(__file__).resolve().parents[1]))
import genlib as g
from gen_drilling import GREY, STEEL, item_art
from gen_heavy import LUMPS, MAGENTA, RED, TEX, banded, tex

B = "block.%s." % g.MOD
I = "item.%s." % g.MOD
K = "%s." % g.MOD

BALL = ["................"] * 4 + [
    ".....aaaa.......", "....acddca......", "....bddccb......", "....bcccbb......", "....abbbbaaaa...",
    ".....aaaacddca..", "........bddccb..", "........bcccbb..", "........abbbba..", ".........aaaa..."] + ["................"] * 2
COIL = ["................"] * 3 + [
    ".....aaaaaa.....", "...aabccccbaa...", "..abcbaaaabcba..", "..acbaaccaabca..", "..acaacbbcaaca..",
    "..acbaaccaabca..", "..abcbaaaabcba..", "...aabccccbaa...", ".....aaaaaa.cb..", ".............cb.", "................"]
CAN = ["................"] * 3 + [
    "....aaaaaaa.....", "...abbbbbbba....", "...aaaaaaaaa....", "...acddcccba....", "...abbbbbbba....",
    "...abbbbbbba....", "...acccccccb....", "...acccccccb....", "...aaaaaaaaa....", "................"]


def ramp(a, b, c, d):
    return {"a": a, "b": b, "c": c, "d": d}


ITEMS = {  # id: (title, art, colours)
    "naphthalene": ("Naphthalene", LUMPS, ramp((120, 124, 132), (186, 190, 196), (222, 225, 230), (250, 252, 255))),
    "coal_tar_pitch": ("Coal Tar Pitch", LUMPS, ramp((8, 6, 6), (26, 20, 18), (48, 38, 32), (96, 78, 66))),
    "mothballs": ("Mothballs", BALL, ramp((130, 134, 140), (190, 194, 200), (228, 232, 236), (255, 255, 255))),
    "oakum": ("Oakum", COIL, ramp((50, 34, 20), (96, 68, 40), (134, 100, 62), (170, 136, 90))),
    "tar_coating": ("Tar Coating", CAN, ramp((40, 40, 44), (104, 108, 114), (24, 16, 12), (70, 52, 40))),
}
MACHINES = (("tar_still", "Tar Still", (120, 84, 40)),
            ("pressure_treating_cylinder", "Pressure Treating Cylinder", (92, 60, 30)))
ROWS = ("parallel", "routed")


def shape(uid):
    if uid == "tar_still":   # a squat pot still with a swan neck
        return [g.box((1, 0, 1), (15, 3, 15), "#drum"), g.box((2, 3, 2), (14, 11, 14), "#side"),
                g.box((5, 11, 5), (11, 14, 11), "#drum"), g.box((6, 14, 6), (10, 16, 16), "#drum")]
    return [g.box((1, 0, 2), (4, 3, 14), "#drum"), g.box((12, 0, 2), (15, 3, 14), "#drum"),   # a lying cylinder
            g.box((0, 3, 2), (16, 15, 14), "#side"), g.box((2, 5, 0), (14, 13, 2), "#drum"),
            g.box((2, 5, 14), (14, 13, 16), "#drum")]


def block(name, side, drum, elements):
    g.write_model("block/%s/block" % name, {
        "parent": "minecraft:block/block", "textures": {"side": tex(side), "drum": tex(drum), "particle": tex(side)},
        "elements": elements})
    g.block_item(name)
    g.loot(name)
    g.tag("minecraft:block/mineable/pickaxe", [name])


def assets():
    folder = g.ASSETS / "textures" / TEX
    for uid, _, colour in MACHINES:
        banded(GREY, uid, colour).save(folder / ("tar_%s.png" % uid))
        banded(STEEL, "compressed_" + uid, colour).save(folder / ("tar_compressed_%s.png" % uid))
        for prefix, drum in (("", "recovery_side"), ("compressed_", "recovery_side_compressed")):
            block(prefix + uid, "tar_%s%s" % (prefix, uid), drum, shape(uid))
            g.cube_blockstate(prefix + uid)
    for tier, colours in zip(ROWS, (RED, MAGENTA)):
        name = tier + "_tar_still"
        banded(colours, tier, (120, 84, 40)).save(folder / ("tar_%s.png" % name))
        block(name, "tar_" + name, "recovery_side", shape("tar_still"))
        model = "%s:block/%s/block" % (g.MOD, name)
        g.write_json(g.ASSETS / ("blockstates/%s.json" % name),
                     {"variants": {"axis=x": {"model": model}, "axis=z": {"model": model, "y": 90}}})
        g.write_json(g.ASSETS / ("blockstates/%s_lane.json" % name), {"variants": {
            "axis=%s,positive=%s" % (axis, positive): {"model": model, **({"y": 90} if axis == "z" else {})}
            for axis in ("x", "z") for positive in ("true", "false")}})
        g.tag("minecraft:block/mineable/pickaxe", [name + "_lane"])
    banded(((2, 2, 2), (14, 10, 8), (28, 20, 16), (60, 46, 36)), "tar_pit", (8, 6, 6)).save(folder / "tar_pit_surface.png")
    block("tar_pit", "tar_pit_surface", "recovery_side", [
        g.box((0, 0, 0), (16, 1, 16), "#side"), g.box((0, 1, 0), (16, 2, 1), "#drum"),
        g.box((0, 1, 15), (16, 2, 16), "#drum"), g.box((0, 1, 1), (1, 2, 15), "#drum"),
        g.box((15, 1, 1), (16, 2, 15), "#drum")])
    g.cube_blockstate("tar_pit")
    items = g.ASSETS / "textures/item/oil_expansion"
    for uid, (_, art, colours) in ITEMS.items():
        item_art(art, colours).save(items / (uid + ".png"))
        g.flat_item(uid, "%s:item/oil_expansion/%s" % (g.MOD, uid))


def recipes():
    g.write_json(g.RECIPES / "tar_stilling/tar/tar.json", {
        "type": g.ref("tar_stilling"), "heat_requirement": "superheated", "processing_time": 200,
        "ingredients": [g.fluid("tar", 1000)],
        "results": [g.fluid_out("creosote", 450), g.fluid_out("naphtha", 150), g.out("naphthalene", 2),
                    g.out("coal_tar_pitch", 3)]})
    g.processing("create:compacting", "compacting/tar/mothballs", ["naphthalene"] * 2, [g.out("mothballs", 2)])
    g.write_json(g.RECIPES / "reacting/tar/plasticizer.json", {
        "type": g.ref("reacting"), "heat_requirement": "heated", "processing_time": 200,
        "ingredients": [{"item": g.ref("naphthalene")}, {"item": g.ref("naphthalene")},
                        g.fluid("plant_oil", 250), g.fluid("oxygen", 100)],
        "results": [g.fluid_out("plasticizer", 750)]})
    g.processing("create:mixing", "mixing/tar/tar_coating", ["coal_tar_pitch", g.fluid("naphtha", 100)],
                 [g.out("tar_coating", 2)])
    g.processing("create:mixing", "mixing/tar/pitch_asphalt",
                 ["#c:gravels", "#c:gravels", "minecraft:sand", "minecraft:sand", "coal_tar_pitch"], [("asphalt", 5)],
                 heat="heated")
    g.shapeless("crafting/oil_expansion/oakum", ["minecraft:string", "minecraft:string", "coal_tar_pitch"],
                "oakum", 2)
    fuel = g.RES_DATA / "neoforge/data_maps/item/furnace_fuels.json"
    data = json.loads(fuel.read_text(encoding="utf-8"))
    data["values"][g.ref("coal_tar_pitch")] = {"burn_time": 1200}
    g.write_json(fuel, data)


def crafting():
    ci, tm, path = "#%s:gated/plates/cast_iron" % g.MOD, "thermal_mechanism", "crafting/oil_expansion/"
    g.shaped(path + "tar_still", ["CMC", "PTP", "CKC"],
             {"C": ci, "M": tm, "T": "cast_iron_fluid_tank", "P": "cast_iron_fluid_pipe", "K": "create:shaft"},
             "tar_still")
    g.shaped(path + "pressure_treating_cylinder", ["CMC", "T T", "CPC"],
             {"C": ci, "M": tm, "T": "cast_iron_fluid_tank", "P": "create:mechanical_pump"},
             "pressure_treating_cylinder")
    for uid, _, _ in MACHINES:
        g.shaped(path + "compressed_" + uid, ["GMG", "SBS", "GSG"],
                 {"G": "#%s:gated/gears/cast_iron" % g.MOD, "M": tm, "S": "cast_iron_sheet_block", "B": uid},
                 "compressed_" + uid)
    g.shaped(path + "parallel_tar_still", ["BBB", "SMS", " C "],
             {"B": "tar_still", "S": ci, "M": "parallel_mechanism", "C": "cast_iron_sheet_block"}, "parallel_tar_still")
    g.shapeless(path + "routed_tar_still", ["parallel_tar_still", "logistics_node", "logistics_mechanism"],
                "routed_tar_still")
    g.shaped(path + "tar_pit", ["S S", "SPS", "STS"],
             {"S": "#c:plates/iron", "P": "coal_tar_pitch", "T": "create:fluid_tank"}, "tar_pit")


ADVANCEMENTS = [
    ("tar_very_much", "tar_still", "live_stream", "Tar Very Much", "Build a Tar Still and split your Tar"),
    ("built_to_last", "pressure_treating_cylinder", "tar_very_much", "Built to Last",
     "Build a Pressure Treating Cylinder"),
    ("seal_of_approval", "oakum", "tar_very_much", "Seal of Approval", "Make Oakum to caulk a leaking pipe"),
]


def advancements():
    lang = {}
    for name, icon, parent, title, description in ADVANCEMENTS:
        key = "advancements.%s.oil_expansion.%s." % (g.MOD, name)
        g.write_json(g.DATA / ("advancement/oil_expansion/%s.json" % name), {
            "display": {"icon": {"id": g.ref(icon)}, "title": {"translate": key + "title"},
                        "description": {"translate": key + "description"}, "frame": "task", "show_toast": True,
                        "announce_to_chat": True, "hidden": False},
            "parent": g.ref("oil_expansion/" + parent),
            "criteria": {"done": {"trigger": "minecraft:inventory_changed",
                                  "conditions": {"items": [{"items": [g.ref(icon)]}]}}},
            "requirements": [["done"]]})
        lang[key + "title"] = title
        lang[key + "description"] = description
    return lang


INFO = {
    "tar_still": "Kinetic (8 SU/RPM) over a Superheated burner. 1000 mB Tar in 200 ticks at 64 RPM gives 450 mB "
        "Creosote, 150 mB Naphtha, 2 Naphthalene and 3 Coal Tar Pitch. Compressed runs 2x faster with 8x tanks; "
        "Parallel and Routed rows hold three.",
    "pressure_treating_cylinder": "No shaft, no heat. Holds Creosote (4000 mB) and every 5 seconds soaks up to 16 "
        "planks (30 mB each) or logs (100 mB each, 5 Treated Planks a log). Right-click to load, empty hand to take "
        "out; funnels and pipes work. Compressed takes 64 with a 32000 mB tank.",
    "tar_pit": "Holds 2000 mB of Tar. A target the filter accepts (and any survival player) is held almost still; "
        "each second of holding costs 20 mB. Wrench to change the filter.",
    "naphthalene": "Comes out of the Tar Still. 2 compact into 2 Mothballs; in the Reactor, 2 with 250 mB Plant Oil "
        "and 100 mB Oxygen make 750 mB of Plasticizer.",
    "coal_tar_pitch": "Comes out of the Tar Still. Burns for 6 items, makes 5 Asphalt in the Mixer, and goes into "
        "Oakum and Tar Coating.",
    "mothballs": "Use one and you count as rested: Phantoms leave you alone for another three days.",
    "oakum": "Use on a rusting or leaking fluid pipe, pump, valve or tank to caulk it. One Oakum per block.",
    "tar_coating": "Use on a fluid pipe, pump, valve or tank to waterproof it: mild corrosion never starts until it "
        "breaks. Strong acids still eat through.",
}


def lang(extra):
    names = {I + uid: title for uid, (title, _, _) in ITEMS.items()}
    names[K + "recipe.tar_stilling"] = "Tar Stilling"
    for key, text in (("mothball", "You feel rested."), ("sealed", "Caulked."), ("coated", "Coated in tar.")):
        names[K + "tar." + key] = text
    for uid, text in INFO.items():
        names[K + "info.fluids." + uid] = text
    for uid, summary, need in (
            ("tar_still", "Splits _Tar_ into _Creosote_, _Naphtha_, _Naphthalene_ and _Pitch_.",
             "Needs _Superheat_ below."),
            ("pressure_treating_cylinder", "_Creosotes_ planks and logs in bulk.", "Needs _Creosote_ inside.")):
        title = dict((m[0], m[1]) for m in MACHINES)[uid]
        names[B + uid] = title
        names[B + "compressed_" + uid] = "Compressed " + title
        names.update(g.tooltip(B + uid, summary, ("When running", need)))
        bigger = "A _2x faster_ Tar Still with 8x tanks." if uid == "tar_still" else "Treats _4x_ as much at once."
        names.update(g.tooltip(B + "compressed_" + uid, bigger, ("When running", need)))
    names[B + "tar_pit"] = "Tar Pit"
    names.update(g.tooltip(B + "tar_pit", "A shallow pit of _Tar_ that holds targets fast.",
                           ("Pipe or bucket", "Holds _2000 mB_ of Tar.")))
    for tier in ROWS:
        title = "%s Tar Still" % tier.capitalize()
        names[B + tier + "_tar_still"] = title
        names[B + tier + "_tar_still_lane"] = title
    names[B + "parallel_tar_still.tooltip.summary"] = "Three-lane Tar Still row on one shaft, each lane with its own tanks and burner."
    names[B + "routed_tar_still.tooltip.summary"] = "Three-lane Tar Still row with per-lane _package routing_."
    g.lang({**names, **extra})


if __name__ == "__main__":
    assets()
    recipes()
    crafting()
    lang(advancements())

#!/usr/bin/env python3
"""Generates the Oil Expansion chat 6 (lube, wax and road) assets, recipes, loot, tags, lang and advancements. Never
hand-edit them.

Usage (from the repo root, needs Pillow): python3 tools/fluids/gen_lube.py

The Java is fluids/lube/ (+ the dewaxing ChemRecipe kind and the asphalt_batching Workshop recipe type). The Motor Oil
and Bunker Fuel buckets come from gen_fluid_textures.py.
"""

import sys
from pathlib import Path

sys.path.insert(0, str(Path(__file__).resolve().parent))
sys.path.insert(0, str(Path(__file__).resolve().parents[1]))
import genlib as g
from gen_drilling import GREY, STEEL, item_art
from gen_heavy import LUMPS, TEX, banded, tex

B = "block.%s." % g.MOD
I = "item.%s." % g.MOD
K = "%s." % g.MOD

JAR = ["................"] * 3 + [
    ".....aaaaaa.....", ".....abbbba.....", "....aaaaaaaa....", "....acddccba....", "....acdccbba....",
    "....accccbba....", "....accccbba....", "....acccbbba....", "....abbbbbba....", "....aaaaaaaa....",
    "................", "................", "................"]
SHEET = ["................"] * 2 + [
    "...aaaaaaaa.....", "...addddddca....", "...adccccccca...", "...adcbbbbccca..", "...adcccccccca..",
    "...adcbbbbbbca..", "...adcccccccca..", "...adcbbbbbcca..", "...adcccccccca..", "...acccccccccb..",
    "...aaaaaaaaaaa..", "................", "................", "................"]
CRAYON = ["................"] * 2 + [
    "...........aa...", "..........acda..", ".........acdca..", "........bbbcba..", ".......bddbbb...",
    "......bdddbb....", ".....bdddbb.....", "....bdddbb......", "...bdddbb.......", "..acddbb........",
    "..acdcb.........", "..aaaa..........", "................", "................"]

DYES = {"white": (240, 240, 240), "orange": (240, 130, 30), "magenta": (190, 70, 180), "light_blue": (80, 170, 220),
        "yellow": (250, 210, 50), "lime": (120, 200, 30), "pink": (240, 140, 170), "gray": (72, 80, 84),
        "light_gray": (150, 150, 145), "cyan": (20, 145, 150), "purple": (130, 50, 180), "blue": (52, 60, 165),
        "brown": (120, 78, 42), "green": (92, 120, 24), "red": (175, 46, 38), "black": (32, 32, 36)}


def ramp(a, b, c, d):
    return {"a": a, "b": b, "c": c, "d": d}


def shade(c, f):
    return tuple(max(0, min(255, int(v * f))) for v in c)


ITEMS = {  # id: (title, art, colours)
    "slack_wax": ("Slack Wax", LUMPS, ramp((110, 88, 40), (170, 142, 70), (204, 176, 100), (232, 208, 140))),
    "petroleum_jelly": ("Petroleum Jelly", JAR, ramp((60, 70, 76), (176, 140, 60), (222, 190, 96), (248, 228, 160))),
    "waxed_paper": ("Waxed Paper", SHEET, ramp((120, 98, 56), (196, 172, 116), (228, 208, 154), (248, 236, 196))),
    "graded_aggregate": ("Graded Aggregate", LUMPS, ramp((60, 58, 56), (110, 106, 100), (150, 144, 134), (190, 182, 166))),
    "detergent": ("Detergent", JAR, ramp((60, 70, 90), (60, 120, 190), (110, 170, 226), (200, 232, 252))),
}
for name, colour in DYES.items():
    title = " ".join(w.capitalize() for w in name.split("_")) + " Crayon"
    ITEMS[name + "_crayon"] = (title, CRAYON, {"a": shade(colour, 0.45), "b": shade(colour, 0.72), "c": colour,
                                              "d": shade(colour, 1.25)})

MACHINES = (("dewaxing_unit", "Dewaxing Unit", (84, 150, 190)),
            ("asphalt_batch_plant", "Asphalt Batch Plant", (70, 70, 74)))


def shape(uid):
    if uid == "dewaxing_unit":   # a chilled drum filter between two end plates
        return [g.box((0, 0, 0), (16, 4, 16), "#drum"), g.box((1, 4, 2), (3, 13, 14), "#drum"),
                g.box((13, 4, 2), (15, 13, 14), "#drum"), g.box((3, 5, 3), (13, 12, 13), "#side"),
                g.box((5, 12, 5), (11, 16, 11), "#drum")]
    return [g.box((0, 0, 0), (16, 6, 16), "#side"), g.box((2, 6, 2), (14, 9, 14), "#drum"),   # hopper on a drum
            g.box((3, 9, 3), (13, 12, 13), "#side"), g.box((1, 12, 1), (15, 16, 3), "#side"),
            g.box((1, 12, 13), (15, 16, 15), "#side"), g.box((1, 12, 3), (3, 16, 13), "#side"),
            g.box((13, 12, 3), (15, 16, 13), "#side")]


def assets():
    folder = g.ASSETS / "textures" / TEX
    for uid, _, colour in MACHINES:
        banded(GREY, uid, colour).save(folder / ("lube_%s.png" % uid))
        banded(STEEL, "compressed_" + uid, colour).save(folder / ("lube_compressed_%s.png" % uid))
        for prefix, drum in (("", "recovery_side"), ("compressed_", "recovery_side_compressed")):
            name = prefix + uid
            g.write_model("block/%s/block" % name, {
                "parent": "minecraft:block/block",
                "textures": {"side": tex("lube_" + name), "drum": tex(drum), "particle": tex("lube_" + name)},
                "elements": shape(uid)})
            g.block_item(name)
            g.loot(name)
            g.cube_blockstate(name)
            g.tag("minecraft:block/mineable/pickaxe", [name])
    items = g.ASSETS / "textures/item/oil_expansion"
    for uid, (_, art, colours) in ITEMS.items():
        item_art(art, colours).save(items / (uid + ".png"))
        g.flat_item(uid, "%s:item/oil_expansion/%s" % (g.MOD, uid))


def recipes():
    g.write_json(g.RECIPES / "dewaxing/lube/lube_cut.json", {
        "type": g.ref("dewaxing"), "processing_time": 200,
        "ingredients": [g.fluid("lube_cut", 1000), g.fluid("toluene", 100)],
        "results": [g.fluid_out("motor_oil", 750), g.out("slack_wax", 2)]})
    g.write_json(g.RECIPES / "fuel_blending/lube/bunker_fuel.json", {
        "type": g.ref("fuel_blending"), "processing_time": 200,
        "ingredients": [g.fluid("fuel_oil", 750), g.fluid("asphalt_binder", 250)],
        "results": [g.fluid_out("bunker_fuel", 1000)]})
    g.processing("create:mixing", "mixing/lube/petroleum_jelly", ["slack_wax", "slack_wax", g.fluid("base_oil", 250)],
                 [g.out("petroleum_jelly", 2)], heat="heated")
    g.processing("create:compacting", "compacting/lube/gear_grease", ["petroleum_jelly", g.fluid("gear_oil", 250)],
                 [g.out("gear_grease", 2)])
    g.shapeless("crafting/oil_expansion/jelly_torch", ["petroleum_jelly", "minecraft:stick"], "minecraft:torch", 8)
    for wax in ("slack_wax", "paraffin_wax"):
        g.processing("wax_pressing", "wax_pressing/lube/waxed_paper_from_" + wax, ["minecraft:paper"] * 4 + [wax],
                     [g.out("waxed_paper", 4)], time=60)
    g.shapeless("crafting/oil_expansion/waxed_rocket", ["waxed_paper", "minecraft:gunpowder"],
                "minecraft:firework_rocket", 4)
    g.processing("create:filling", "filling/lube/tar_paper", ["waxed_paper", g.fluid("tar", 100)], [g.out("tar_paper", 2)])
    for name in DYES:
        g.shapeless("crafting/oil_expansion/%s_crayon" % name, ["slack_wax", "#c:dyes/" + name], name + "_crayon", 4)
    g.processing("create:mixing", "mixing/lube/graded_aggregate",
                 ["#c:gravels", "#c:gravels", "minecraft:sand", "minecraft:sand", "minecraft:flint"],
                 [g.out("graded_aggregate", 5)])
    for path, solids, binder, mb, count in (
            ("asphalt", ["graded_aggregate"] * 4, "asphalt_binder", 250, 8),
            ("blown_asphalt", ["graded_aggregate"] * 4, "blown_bitumen", 250, 10),
            ("hard_asphalt", ["graded_aggregate"] * 3 + ["asphaltene"], "asphalt_binder", 100, 8)):
        g.processing("asphalt_batching", "asphalt_batching/" + path, solids + [g.fluid(binder, mb)],
                     [g.out("asphalt", count)], time=120)
    g.processing("create:mixing", "mixing/lube/detergent", [g.fluid("kerosene", 250), g.fluid("sulfuric_acid", 100)],
                 [g.out("detergent", 4)], heat="heated")
    g.processing("create:mixing", "mixing/lube/degreaser", [g.fluid("lye", 250), g.fluid("kerosene", 250), "detergent"],
                 [g.fluid_out("degreaser", 500)])
    g.processing("create:mixing", "mixing/lube/thinner", [g.fluid("kerosene", 500), g.fluid("toluene", 500)],
                 [g.fluid_out("thinner", 1000)])
    for what, tag in (("wool", "wool"), ("carpet", "wool_carpets"), ("bed", "beds")):
        src = (g.RECIPES / ("pressure_cooking/laundry_%s.json" % what)).read_text(encoding="utf-8")
        import json
        recipe = json.loads(src)
        recipe["ingredients"][0] = {"item": g.ref("detergent")}
        g.write_json(g.RECIPES / ("pressure_cooking/lube/laundry_%s.json" % what), recipe)


def crafting():
    ci, tm, path = "#%s:gated/plates/cast_iron" % g.MOD, "thermal_mechanism", "crafting/oil_expansion/"
    g.shaped(path + "dewaxing_unit", ["CMC", "PTP", "CKC"],
             {"C": ci, "M": tm, "T": "cast_iron_fluid_tank", "P": "cast_iron_fluid_pipe", "K": "create:cogwheel"},
             "dewaxing_unit")
    g.shaped(path + "asphalt_batch_plant", ["CHC", "PMP", "CKC"],
             {"C": ci, "H": "create:chute", "P": "cast_iron_fluid_pipe", "M": tm, "K": "create:shaft"},
             "asphalt_batch_plant")
    for uid, _, _ in MACHINES:
        g.shaped(path + "compressed_" + uid, ["GMG", "SBS", "GSG"],
                 {"G": "#%s:gated/gears/cast_iron" % g.MOD, "M": tm, "S": "cast_iron_sheet_block", "B": uid},
                 "compressed_" + uid)


ADVANCEMENTS = [
    ("cold_shoulder", "dewaxing_unit", "tar_very_much", "Cold Shoulder", "Build a Dewaxing Unit for your Lube Cut"),
    ("wax_lyrical", "red_crayon", "cold_shoulder", "Wax Lyrical", "Make a Crayon out of Slack Wax"),
    ("hot_mix", "asphalt_batch_plant", "tar_very_much", "Hot Mix", "Build an Asphalt Batch Plant"),
    ("squeaky_clean", "detergent", "cold_shoulder", "Squeaky Clean", "Make Detergent from Kerosene"),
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
    "dewaxing_unit": "Kinetic (8 SU/RPM), no heat. 1000 mB Lube Cut and 100 mB Toluene in 200 ticks at 64 RPM give "
        "750 mB Motor Oil and 2 Slack Wax. Compressed runs 2x faster with 8x tanks.",
    "asphalt_batch_plant": "Kinetic (8 SU/RPM, shaft below). Takes Graded Aggregate in its slots and a binder in its "
        "tank: 4 aggregate and 250 mB Asphalt Binder make 8 Asphalt (Blown Bitumen: 10); 3 aggregate, 1 Asphaltene and "
        "100 mB Binder also make 8. Compressed runs 2x faster and batches.",
    "slack_wax": "The wax chilled out of Lube Cut in the Dewaxing Unit. Makes Petroleum Jelly, Crayons and Waxed Paper.",
    "petroleum_jelly": "2 Slack Wax and 250 mB Base Oil in a heated Mixer. Compacted with Gear Oil it makes Gear "
        "Grease; with a stick, 8 torches.",
    "waxed_paper": "4 paper and a wax in the Wax Press. Makes 4 rockets with gunpowder, or 2 Tar Paper when a Spout "
        "coats it with Tar.",
    "graded_aggregate": "2 gravel, 2 sand and a flint in the Mixer make 5. The Asphalt Batch Plant turns it into "
        "Asphalt.",
    "detergent": "Kerosene and Sulfuric Acid in a heated Mixer make 4. A Pressure Cooker washes wool, carpets and beds "
        "white with it, and it helps make Degreaser.",
    "crayon": "Use on a sign to colour its text. Slack Wax and a dye make 4.",
}
FLUIDS = {
    "motor_oil": ("Motor Oil", "Motor Oil comes out of the Dewaxing Unit. It is a lubricant: oiled machines work "
                  "x1.75 as fast (Trip Hammer x2.25), 1 mB lasts 50 ticks."),
    "bunker_fuel": ("Bunker Fuel", "750 mB Fuel Oil and 250 mB Asphalt Binder in a Fuel Blending Tank. 100 mB keep a "
                    "burner going for 1800 ticks; a Heat Exchanger uses 15 mB per 60 ticks (Heated)."),
}


def lang(extra):
    names = {I + uid: title for uid, (title, _, _) in ITEMS.items()}
    names[K + "recipe.dewaxing"] = "Dewaxing"
    names[K + "recipe.asphalt_batching"] = "Asphalt Batching"
    names[K + "lubricant.motor_oil"] = "Motor Oil"
    for uid, (title, info) in FLUIDS.items():
        names["fluid_type.%s.%s" % (g.MOD, uid)] = title
        names[I + uid + "_bucket"] = title + " Bucket"
        names[K + "info.fluids." + uid] = info
    for uid, text in INFO.items():
        names[K + "info.fluids." + uid] = text
    for uid, summary, need in (
            ("dewaxing_unit", "Chills the _wax_ out of _Lube Cut_, leaving _Motor Oil_.", "Needs _Toluene_."),
            ("asphalt_batch_plant", "Mixes _Asphalt_ in bulk.", "Needs _Asphalt Binder_ or _Blown Bitumen_.")):
        title = dict((m[0], m[1]) for m in MACHINES)[uid]
        names[B + uid] = title
        names[B + "compressed_" + uid] = "Compressed " + title
        names.update(g.tooltip(B + uid, summary, ("When running", need)))
        names.update(g.tooltip(B + "compressed_" + uid, "A _2x faster_ %s with bigger tanks." % title,
                               ("When running", need)))
    g.lang({**names, **extra})


if __name__ == "__main__":
    assets()
    recipes()
    crafting()
    lang(advancements())

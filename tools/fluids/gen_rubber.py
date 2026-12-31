#!/usr/bin/env python3
"""Generates the Oil Expansion chat 7 (rubber) assets, recipes, loot, tags, lang and advancements. Never hand-edit them.

Usage (from the repo root, needs Pillow): python3 tools/fluids/gen_rubber.py

The Java is fluids/rubber/ (the banbury_mixing, calendering, tyre_pressing and tyre_shredding Workshop recipe types).
"""

import math
import sys
from pathlib import Path

from PIL import Image

sys.path.insert(0, str(Path(__file__).resolve().parent))
sys.path.insert(0, str(Path(__file__).resolve().parents[1]))
import genlib as g
from gen_drilling import GREY, STEEL, item_art
from gen_heavy import LUMPS, TEX, banded, tex

# Recipes that share a grid get their signature item back when this script exits (tools/recipe_variants.py).
sys.path.insert(0, str(Path(__file__).resolve().parents[1]))
import recipe_variants  # noqa: E402,F401

B = "block.%s." % g.MOD
I = "item.%s." % g.MOD
K = "%s." % g.MOD

SHEET = ["................"] * 2 + [
    "..aaaaaaaaaaaa..", "..abbbbbbbbbba..", "..abcccccccbba..", "..abcddddddcba..", "..abcdccccdcba..",
    "..abcdccccdcba..", "..abcdccccdcba..", "..abcddddddcba..", "..abbccccccbba..", "..abbbbbbbbbba..",
    "..aaaaaaaaaaaa..", "................", "................", "................"]
CORD = ["................"] * 2 + [
    "....aaaaaaaa....", "...abbbbbbbba...", "...accccccccb...", "...abbbbbbbba...", "...accccccccb...",
    "...abbbbbbbba...", "...accccccccb...", "...abbbbbbbba...", "...accccccccb...", "...abbbbbbbba...",
    "....aaaaaaaa....", "................", "................", "................"]
BOOTS = ["................"] * 3 + [
    "..aaaa....aaaa..", "..abba....abba..", "..abca....abca..", "..abca....abca..", "..abca....abca..",
    "..abca....abca..", "..abcaa...abcaa.", "..abbbba..abbbba", "..aaaaaa..aaaaaa",
    "................", "................", "................", "................"]


def ramp(a, b, c, d):
    return {"a": a, "b": b, "c": c, "d": d}


ITEMS = {  # id: (title, art, colours)
    "crumb_rubber": ("Crumb Rubber", LUMPS, ramp((20, 20, 22), (44, 42, 44), (66, 62, 62), (100, 94, 90))),
    "rubber_compound": ("Rubber Compound", SHEET, ramp((10, 10, 12), (30, 30, 34), (48, 48, 54), (76, 76, 84))),
    "rubberised_fabric": ("Rubberised Fabric", SHEET, ramp((26, 40, 30), (52, 84, 60), (74, 112, 82), (112, 150, 116))),
    "tyre_cord": ("Tyre Cord", CORD, ramp((40, 30, 20), (92, 76, 56), (150, 128, 96), (190, 170, 138))),
    "waders": ("Waders", BOOTS, ramp((20, 30, 20), (46, 70, 46), (72, 102, 66), (110, 140, 96))),
}
# id, title, casing band colour
MACHINES = (("banbury_mixer", "Banbury Mixer", (60, 60, 66)), ("calender", "Calender", (150, 150, 160)),
            ("tyre_press", "Tyre Press", (176, 46, 38)), ("tyre_shredder", "Tyre Shredder", (150, 100, 50)))
TYRES = (("small_tyre", "Small Tyre", 5, 6), ("medium_tyre", "Medium Tyre", 7, 8), ("large_tyre", "Large Tyre", 8, 12))


def shape(uid):
    if uid == "banbury_mixer":   # a closed mixing chamber with a ram on top
        return [g.box((0, 0, 0), (16, 5, 16), "#drum"), g.box((2, 5, 1), (14, 12, 15), "#side"),
                g.box((5, 12, 5), (11, 16, 11), "#drum")]
    if uid == "calender":        # two frames holding three rolls
        return [g.box((0, 0, 0), (16, 3, 16), "#side"), g.box((0, 3, 1), (3, 15, 15), "#side"),
                g.box((13, 3, 1), (16, 15, 15), "#side"), g.box((3, 4, 5), (13, 7, 11), "#drum"),
                g.box((3, 8, 5), (13, 11, 11), "#drum"), g.box((3, 12, 5), (13, 15, 11), "#drum")]
    if uid == "tyre_press":      # mould table, posts and a heated platen
        return [g.box((0, 0, 0), (16, 6, 16), "#side"), g.box((3, 6, 3), (13, 8, 13), "#drum"),
                g.box((0, 6, 6), (2, 14, 10), "#drum"), g.box((14, 6, 6), (16, 14, 10), "#drum"),
                g.box((2, 11, 2), (14, 16, 14), "#side")]
    return [g.box((0, 0, 0), (16, 8, 16), "#side"), g.box((1, 8, 1), (15, 16, 3), "#drum"),   # toothed hopper
            g.box((1, 8, 13), (15, 16, 15), "#drum"), g.box((1, 8, 3), (3, 16, 13), "#drum"),
            g.box((13, 8, 3), (15, 16, 13), "#drum"), g.box((3, 8, 4), (13, 11, 7), "#side"),
            g.box((3, 8, 9), (13, 11, 12), "#side")]


def tyre_textures():
    folder = g.ASSETS / "textures/block/oil_expansion"
    tread, wall = Image.new("RGBA", (16, 16)), Image.new("RGBA", (16, 16))
    for y in range(16):
        for x in range(16):
            v = 24 if (x + abs(y - 8) // 2) % 4 == 0 else 44 + (x * 7 + y * 3) % 6
            tread.putpixel((x, y), (v, v, v + 3, 255))
            r = math.hypot(x - 7.5, y - 7.5)
            if r < 1.5:
                c = (60, 62, 68)
            elif r < 4.0:
                c = (150, 156, 166) if (x + y) % 3 else (112, 118, 128)
            elif r < 5.0:
                c = (26, 26, 30)
            else:
                c = (48, 48, 52) if int(r) % 2 else (38, 38, 42)
            wall.putpixel((x, y), c + (255,))
    tread.save(folder / "tyre_tread.png")
    wall.save(folder / "tyre_wall.png")


def tyre_model(uid, radius, width):
    lo, hi, a, b = 8 - radius, 8 + radius, 8 - width / 2, 8 + width / 2
    cut = round(radius * 0.4)
    faces = {f: {"texture": "#wall" if f in ("up", "down") else "#tread"}
             for f in ("north", "south", "east", "west", "up", "down")}
    # axle along Y: an octagon of two crossed slabs
    elements = [{"from": [lo + cut, a, lo], "to": [hi - cut, b, hi], "faces": faces},
                {"from": [lo, a, lo + cut], "to": [hi, b, hi - cut], "faces": faces}]
    g.write_model("block/%s/block" % uid, {"parent": "minecraft:block/block",
                  "textures": {"tread": tex("tyre_tread"), "wall": tex("tyre_wall"), "particle": tex("tyre_tread")},
                  "elements": elements})


def assets():
    folder = g.ASSETS / "textures" / TEX
    for uid, _, colour in MACHINES:
        banded(GREY, uid, colour).save(folder / ("rubber_%s.png" % uid))
        banded(STEEL, "compressed_" + uid, colour).save(folder / ("rubber_compressed_%s.png" % uid))
        for prefix, drum in (("", "recovery_side"), ("compressed_", "recovery_side_compressed")):
            name = prefix + uid
            g.write_model("block/%s/block" % name, {
                "parent": "minecraft:block/block",
                "textures": {"side": tex("rubber_" + name), "drum": tex(drum), "particle": tex("rubber_" + name)},
                "elements": shape(uid)})
            g.block_item(name)
            g.loot(name)
            g.cube_blockstate(name)
            g.tag("minecraft:block/mineable/pickaxe", [name])
    tyre_textures()
    for uid, _, radius, width in TYRES:
        tyre_model(uid, radius, width)
        model = "%s:block/%s/block" % (g.MOD, uid)
        g.write_json(g.ASSETS / ("blockstates/%s.json" % uid), {"variants": {
            "axis=y": {"model": model}, "axis=x": {"model": model, "x": 90, "y": 90},
            "axis=z": {"model": model, "x": 90}}})
        g.block_item(uid)
        g.loot(uid)
    banded(GREY, "dock_bumper", (30, 30, 32)).save(folder / "rubber_dock_bumper.png")
    g.write_model("block/dock_bumper/block", {"parent": "minecraft:block/cube_all",
                                             "textures": {"all": tex("rubber_dock_bumper")}})
    g.cube_blockstate("dock_bumper")
    g.block_item("dock_bumper")
    g.loot("dock_bumper")
    g.tag("minecraft:block/mineable/pickaxe", ["dock_bumper", "small_tyre", "medium_tyre", "large_tyre"])
    g.tag("minecraft:item/foot_armor", ["waders"])
    g.tag("minecraft:item/dyeable", ["waders"])
    items = g.ASSETS / "textures/item/oil_expansion"
    for uid, (_, art, colours) in ITEMS.items():
        item_art(art, colours).save(items / (uid + ".png"))
        g.flat_item(uid, "%s:item/oil_expansion/%s" % (g.MOD, uid))


def recipes():
    sulfur = "#%s:sulfur" % g.MOD
    g.processing("create:mixing", "mixing/rubber/synthetic_latex",
                 [g.fluid("butadiene", 500), g.fluid("styrene", 250)],
                 [g.fluid_out("latex", 1000)], heat="heated")
    g.processing("create:mixing", "mixing/rubber/crumb_rubber", [g.fluid("latex", 500), g.fluid("sulfuric_acid", 50)],
                 [g.out("crumb_rubber", 3)])
    g.processing("banbury_mixing", "banbury_mixing/rubber_compound",
                 ["crumb_rubber"] * 4 + ["carbon_black", sulfur, g.fluid("base_oil", 250)],
                 [g.out("rubber_compound", 4)], time=200)
    g.processing("calendering", "calendering/rubberised_fabric", ["rubber_compound"] * 2 + ["synthetic_fabric"],
                 [g.out("rubberised_fabric", 2)], time=100)
    g.processing("calendering", "calendering/tyre_cord", ["rubber_compound"] + ["minecraft:string"] * 4,
                 [g.out("tyre_cord", 2)], time=100)
    for uid, ingredients in (
            ("small_tyre", ["rubber_compound"] * 2 + ["tyre_cord", "minecraft:string"]),
            ("medium_tyre", ["rubber_compound"] * 4 + ["tyre_cord", "rubberised_fabric"]),
            ("large_tyre", ["rubber_compound"] * 6 + ["tyre_cord"] * 2 + ["#%s:gated/wires/steel" % g.MOD])):
        g.processing("tyre_pressing", "tyre_pressing/" + uid, ingredients, [g.out(uid)], time=200)
    for uid, crumb, black, oil in (("small_tyre", 1, 0.25, 50), ("medium_tyre", 2, 0.5, 100), ("large_tyre", 3, 1, 150)):
        g.processing("tyre_shredding", "tyre_shredding/" + uid, [uid],
                     [g.out("crumb_rubber", crumb), g.out("carbon_black", chance=None if black == 1 else black),
                      g.fluid_out("fuel_oil", oil)], time=100)
    g.processing("vulcanizing", "vulcanizing/rubber/crumb_rubber", ["crumb_rubber", "crumb_rubber", sulfur],
                 [g.out("rubber", 1)], time=200, heat="heated")
    g.processing("create:compacting", "compacting/rubber/cured_compound", ["rubber_compound"] * 2,
                 [g.out("rubber", 2)], heat="heated")


def crafting():
    ci, tm, path = "#%s:gated/plates/cast_iron" % g.MOD, "thermal_mechanism", "crafting/oil_expansion/"
    centre = {"banbury_mixer": "cast_iron_fluid_tank", "calender": "create:mechanical_press",
              "tyre_press": "create:mechanical_press", "tyre_shredder": "create:crushing_wheel"}
    top = {"banbury_mixer": "create:mechanical_mixer", "calender": "create:cogwheel",
           "tyre_press": "#%s:gated/gears/cast_iron" % g.MOD, "tyre_shredder": "create:cogwheel"}
    for uid, _, _ in MACHINES:
        g.shaped(path + uid, ["CTC", "PMP", "CKC"],
                 {"C": ci, "M": tm, "T": top[uid], "P": centre[uid], "K": "create:shaft"}, uid)
        g.shaped(path + "compressed_" + uid, ["GMG", "SBS", "GSG"],
                 {"G": "#%s:gated/gears/cast_iron" % g.MOD, "M": tm, "S": "cast_iron_sheet_block", "B": uid},
                 "compressed_" + uid)
    g.shaped(path + "dock_bumper", ["CTC", "PPP"],
             {"C": "minecraft:chain", "T": "medium_tyre", "P": "#minecraft:planks"}, "dock_bumper", 2)
    g.shaped(path + "waders", ["F F", "F F"], {"F": "rubberised_fabric"}, "waders")


ADVANCEMENTS = [
    ("crumbs", "crumb_rubber", "tar_very_much", "Crumbs", "Coagulate Latex into Crumb Rubber"),
    ("compound_interest", "rubber_compound", "crumbs", "Compound Interest", "Mix Rubber Compound in a Banbury Mixer"),
    ("where_the_rubber_meets", "large_tyre", "compound_interest", "Where the Rubber Meets the Road",
     "Press a Large Tyre"),
    ("retired", "tyre_shredder", "compound_interest", "Retired", "Build a Tyre Shredder"),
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
    "banbury_mixer": "Kinetic (8 SU/RPM, shaft below). 4 Crumb Rubber, 1 Carbon Black, 1 sulfur and 250 mB Base Oil make "
        "4 Rubber Compound. Compressed runs 2x faster and batches.",
    "calender": "Kinetic (8 SU/RPM, shaft below). 2 Compound and 1 Synthetic Fabric make 2 Rubberised Fabric; 1 Compound "
        "and 4 string make 2 Tyre Cord.",
    "tyre_press": "Kinetic (8 SU/RPM, shaft below). Small: 2 Compound, 1 Cord, 1 string. Medium: 4 Compound, 1 Cord, 1 "
        "Rubberised Fabric. Large: 6 Compound, 2 Cord, 1 Steel Wire.",
    "tyre_shredder": "Kinetic (8 SU/RPM, shaft below). Shreds a tyre into Crumb Rubber, sometimes Carbon Black, and Fuel "
        "Oil. You always get back less than went in.",
    "crumb_rubber": "500 mB Latex and 50 mB Sulfuric Acid in a Mixer make 3. Latex comes from trees, or from Butadiene and "
        "Styrene in a heated Mixer. 2 Crumb and sulfur vulcanize into 1 Rubber.",
    "rubber_compound": "Mixed in the Banbury Mixer. Calendered and pressed into tyres, or 2 compacted with heat into 2 "
        "Rubber.",
    "rubberised_fabric": "Calendered from Compound and Synthetic Fabric. Used in Medium Tyres and Waders.",
    "tyre_cord": "Calendered from Compound and string. The ply of every tyre.",
    "waders": "Boots that let you walk through water at full speed.",
    "tyres": "A wheel block that turns to lie along the face you place it on, for building vehicles and contraptions. "
        "A fall onto it costs half as much. Pressed in three sizes and shredded when done with.",
    "dock_bumper": "A rubber fender. Whatever bumps into it loses most of its speed, and a fall onto it is free.",
}


def lang(extra):
    names = {I + uid: title for uid, (title, _, _) in ITEMS.items()}
    for uid, title in (("banbury_mixing", "Banbury Mixing"), ("calendering", "Calendering"),
                       ("tyre_pressing", "Tyre Pressing"), ("tyre_shredding", "Tyre Shredding")):
        names[K + "recipe." + uid] = title
    for uid, text in INFO.items():
        names[K + "info.fluids." + uid] = text
    for uid, title, _, _ in TYRES:
        names[B + uid] = title
        names.update(g.tooltip(B + uid, "A rubber _wheel_ block.", ("When fallen on", "Takes _half_ the damage.")))
    names[B + "dock_bumper"] = "Dock Bumper"
    names.update(g.tooltip(B + "dock_bumper", "A rubber _fender_.", ("When bumped", "_Stops_ whatever hits it.")))
    for uid, summary in (("banbury_mixer", "Mixes _Rubber Compound_."), ("calender", "Rolls _fabric_ and _tyre cord_."),
                         ("tyre_press", "Presses _tyres_ in three sizes."), ("tyre_shredder", "Shreds old _tyres_.")):
        title = dict((m[0], m[1]) for m in MACHINES)[uid]
        names[B + uid] = title
        names[B + "compressed_" + uid] = "Compressed " + title
        names.update(g.tooltip(B + uid, summary, ("When running", "Turns on a shaft from _below_.")))
        names.update(g.tooltip(B + "compressed_" + uid, "A _2x faster_ %s." % title,
                               ("When running", "Turns on a shaft from _below_.")))
    g.lang({**names, **extra})


if __name__ == "__main__":
    assets()
    recipes()
    crafting()
    lang(advancements())

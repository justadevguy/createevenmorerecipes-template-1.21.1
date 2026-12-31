#!/usr/bin/env python3
"""Generates the Oil Expansion chat 8 (plastics) assets, recipes, loot, tags, lang and advancements. Never hand-edit them.

Usage (from the repo root, needs Pillow): python3 tools/fluids/gen_plastics.py

The Java is fluids/plastics/ (the blow_moulding, film_blowing, thermoforming and plastics_recycling Workshop types).
"""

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

BOTTLE = ["................", "......aaa.......", "......aba.......", ".....abbba......", "....abcccba.....",
          "....abcdcba.....", "....abcdcba.....", "....abcdcba.....", "....abcccba.....", "....abbbbba.....",
          "....abcccba.....", "....abbbbba.....", "....aaaaaaa.....", "................", "................",
          "................"]
CAN = ["................", "....aaaa........", "....abbaaaaaa...", "...abbbbbbbbba..", "...abccccccbba..",
       "...abcdddddcba..", "...abcdccccdba..", "...abcdcccdcba..", "...abccdddccba..", "...abccccccbba..",
       "...abbbbbbbbba..", "...aaaaaaaaaaa..", "................", "................", "................",
       "................"]
DRUM = ["................", "....aaaaaaaa....", "...abbbbbbbba...", "...aaaaaaaaaa...", "...abccccccba...",
        "...abccccccba...", "...aaaaaaaaaa...", "...abccccccba...", "...abccccccba...", "...aaaaaaaaaa...",
        "...abccccccba...", "...abbbbbbbba...", "....aaaaaaaa....", "................", "................",
        "................"]
ROLL = ["................"] * 3 + [
    "...aaaaaaaaaa...", "..abbbbbbbbbba..", "..abccccccccba..", "..abcddddddcba..", "..abccccccccba..",
    "..abbbbbbbbbba..", "..abccccccccba..", "...aaaaaaaaaa...", "................", "................",
    "................", "................", "................"]
TRAY = ["................"] * 4 + [
    ".aaaaaaaaaaaaaa.", ".abbbbbbbbbbbba.", ".abccccaccccbba.", ".abcddcacddcbba.", ".abccccaccccbba.",
    ".abbbbbbbbbbbba.", "..aaaaaaaaaaaa..", "................", "................", "................",
    "................", "................"]
BOARD = ["................"] * 3 + [
    "..aaaaaaaaaaaa..", "..abbcbbbbcbba..", "..abbbbcbbbbba..", "..acbbbbbbbcba..", "..abbbcbbbbbba..",
    "..abbbbbbcbbba..", "..abcbbbbbbcba..", "..abbbbcbbbbba..", "..aaaaaaaaaaaa..", "................",
    "................", "................", "................"]


def ramp(a, b, c, d):
    return {"a": a, "b": b, "c": c, "d": d}


WHITE = ramp((100, 110, 124), (200, 210, 220), (226, 234, 240), (250, 252, 255))
ITEMS = {  # id: (title, art, colours)
    "plastic_bottle": ("Plastic Bottle", BOTTLE, ramp((40, 90, 120), (130, 190, 220), (180, 224, 244), (232, 248, 255))),
    "plastic_can": ("Plastic Can", CAN, ramp((90, 20, 16), (170, 46, 34), (204, 76, 54), (240, 140, 110))),
    "plastic_drum": ("Plastic Drum", DRUM, ramp((10, 24, 70), (30, 64, 150), (52, 98, 196), (100, 150, 230))),
    "polythene_film": ("Polythene Film", ROLL, WHITE),
    "acrylic_tray": ("Acrylic Tray", TRAY, WHITE),
    "foam_board": ("Foam Board", BOARD, ramp((150, 96, 110), (232, 172, 186), (244, 206, 214), (255, 232, 236))),
    "plastic_regrind": ("Plastic Regrind", LUMPS, ramp((50, 70, 60), (100, 140, 116), (150, 176, 190), (214, 190, 120))),
}
MACHINES = (("blow_moulder", "Blow Moulder", (80, 150, 200)), ("film_blower", "Film Blower", (210, 220, 230)),
            ("thermoformer", "Thermoformer", (210, 120, 40)), ("plastics_recycler", "Plastics Recycler", (60, 140, 80)))


def shape(uid):
    if uid == "blow_moulder":   # two mould halves under an air head
        return [g.box((0, 0, 0), (16, 5, 16), "#side"), g.box((1, 5, 3), (7, 13, 13), "#drum"),
                g.box((9, 5, 3), (15, 13, 13), "#drum"), g.box((6, 13, 6), (10, 16, 10), "#side")]
    if uid == "film_blower":    # a die ring, the bubble and the nip rolls
        return [g.box((0, 0, 0), (16, 5, 16), "#side"), g.box((4, 5, 4), (12, 13, 12), "#drum"),
                g.box((1, 5, 1), (3, 16, 3), "#side"), g.box((13, 5, 13), (15, 16, 15), "#side"),
                g.box((2, 13, 6), (14, 16, 10), "#drum")]
    if uid == "thermoformer":   # a bed with a heater hood
        return [g.box((0, 0, 0), (16, 7, 16), "#side"), g.box((2, 7, 2), (14, 9, 14), "#drum"),
                g.box((0, 7, 0), (2, 14, 2), "#drum"), g.box((14, 7, 14), (16, 14, 16), "#drum"),
                g.box((0, 13, 0), (16, 16, 16), "#side")]
    return [g.box((0, 0, 0), (16, 9, 16), "#side"), g.box((2, 9, 2), (14, 12, 14), "#drum"),   # hopper
            g.box((1, 12, 1), (15, 16, 3), "#drum"), g.box((1, 12, 13), (15, 16, 15), "#drum"),
            g.box((1, 12, 3), (3, 16, 13), "#drum"), g.box((13, 12, 3), (15, 16, 13), "#drum")]


def noise(path, base, alpha, edge):
    img = Image.new("RGBA", (16, 16))
    for y in range(16):
        for x in range(16):
            border = x in (0, 15) or y in (0, 15)
            d = -26 if border else (x * 5 + y * 11) % 7 - 3
            img.putpixel((x, y), tuple(max(0, min(255, c + d)) for c in base) + (edge if border else alpha,))
    img.save(path)


def model(name, texture, elements=None, render=None):
    data = {"parent": "minecraft:block/block" if elements else "minecraft:block/cube_all",
            "textures": {"all": tex("plastics_" + texture), "particle": tex("plastics_" + texture)}}
    if elements:
        data["elements"] = elements
    if render:
        data["render_type"] = "minecraft:" + render
    g.write_model("block/%s/block" % name, data)


# id: (title, colour, alpha, edge alpha, elements, render type, mining tool)
DECOR = {
    "greenhouse_sheeting": ("Greenhouse Sheeting", (206, 232, 224), 80, 180, None, "translucent", None),
    "acrylic_dome": ("Acrylic Dome", (196, 224, 246), 90, 200,
                     [((1, 0, 1), (15, 3, 15)), ((2, 3, 2), (14, 6, 14)), ((4, 6, 4), (12, 9, 12))], "translucent", None),
    "curved_acrylic_window": ("Curved Acrylic Window", (196, 224, 246), 90, 200,
                              [((0, 0, 3), (3, 16, 5)), ((3, 0, 1), (6, 16, 3)), ((6, 0, 0), (10, 16, 2)),
                               ((10, 0, 1), (13, 16, 3)), ((13, 0, 3), (16, 16, 5))], "translucent", None),
    "plant_cloche": ("Plant Cloche", (180, 226, 200), 100, 210,
                     [((3, 0, 3), (13, 8, 13)), ((5, 8, 5), (11, 11, 11)), ((7, 11, 7), (9, 12, 9))],
                     "translucent", None),
    "can_rack": ("Can Rack", (172, 100, 60), 255, 255,
                 [((0, 0, 3), (2, 13, 13)), ((14, 0, 3), (16, 13, 13)), ((2, 1, 4), (7, 6, 12)),
                  ((9, 1, 4), (14, 6, 12)), ((2, 8, 4), (7, 13, 12)), ((9, 8, 4), (14, 13, 12)),
                  ((0, 6, 3), (16, 8, 13))], None, "axe"),
    "pontoon": ("Pontoon", (52, 98, 180), 255, 255, [((0, 0, 0), (16, 6, 16)), ((0, 6, 0), (16, 8, 16))], None, "axe"),
    "wrapped_fodder_bale": ("Wrapped Fodder Bale", (170, 200, 150), 255, 255, None, None, "hoe"),
}


def assets():
    folder = g.ASSETS / "textures" / TEX
    for uid, _, colour in MACHINES:
        banded(GREY, uid, colour).save(folder / ("plastics_%s.png" % uid))
        banded(STEEL, "compressed_" + uid, colour).save(folder / ("plastics_compressed_%s.png" % uid))
        for prefix, drum in (("", "recovery_side"), ("compressed_", "recovery_side_compressed")):
            name = prefix + uid
            g.write_model("block/%s/block" % name, {
                "parent": "minecraft:block/block",
                "textures": {"side": tex("plastics_" + name), "drum": tex(drum), "particle": tex("plastics_" + name)},
                "elements": shape(uid)})
            g.block_item(name)
            g.loot(name)
            g.cube_blockstate(name)
            g.tag("minecraft:block/mineable/pickaxe", [name])
    for uid, (_, colour, alpha, edge, boxes, render, tool) in DECOR.items():
        noise(folder / ("plastics_%s.png" % uid), colour, alpha, edge)
        model(uid, uid, [g.box(a, b, "#all") for a, b in boxes] if boxes else None, render)
        if uid == "curved_acrylic_window":
            g.write_json(g.ASSETS / ("blockstates/%s.json" % uid), {"variants": {
                "facing=%s" % face: dict({"model": "%s:block/%s/block" % (g.MOD, uid)}, **({"y": y} if y else {}))
                for face, y in (("north", 0), ("east", 90), ("south", 180), ("west", 270))}})
        else:
            g.cube_blockstate(uid)
        g.block_item(uid)
        g.loot(uid)
        if tool:
            g.tag("minecraft:block/mineable/" + tool, [uid])
    g.tag("c:block/glass_blocks", ["greenhouse_sheeting"])
    items = g.ASSETS / "textures/item/oil_expansion"
    for uid, (_, art, colours) in ITEMS.items():
        item_art(art, colours).save(items / (uid + ".png"))
        g.flat_item(uid, "%s:item/oil_expansion/%s" % (g.MOD, uid))


# Recycling: (name, input item, how many, regrind). 4 regrind give 1 pellet, always well under what went in.
RECYCLE = (("plastic_bottle", 8, 1), ("plastic_can", 4, 1), ("plastic_drum", 1, 1), ("polythene_film", 8, 1),
           ("acrylic_tray", 8, 1), ("acrylic_dome", 1, 1), ("curved_acrylic_window", 1, 1), ("foam_board", 8, 1))


def recipes():
    pellets = "polyethylene_pellets"
    g.processing("blow_moulding", "blow_moulding/plastic_bottle", [pellets], [g.out("plastic_bottle", 4)], time=100)
    g.processing("blow_moulding", "blow_moulding/plastic_can", ["pvc_resin"] * 2, [g.out("plastic_can", 2)], time=100)
    g.processing("blow_moulding", "blow_moulding/plastic_drum", ["plastic_sheet"] * 4, [g.out("plastic_drum")], time=200)
    g.processing("film_blowing", "film_blowing/polythene_film", [pellets], [g.out("polythene_film", 4)], time=100)
    g.processing("thermoforming", "thermoforming/acrylic_dome", ["acrylic_sheet"] * 3 + ["minecraft:quartz"],
                 [g.out("acrylic_dome", 2)], time=200)
    g.processing("thermoforming", "thermoforming/curved_acrylic_window",
                 ["acrylic_sheet"] * 2 + ["minecraft:glass_pane"], [g.out("curved_acrylic_window", 2)], time=150)
    g.processing("thermoforming", "thermoforming/acrylic_tray", ["plastic_sheet"], [g.out("acrylic_tray", 4)], time=100)
    for fluid in ("butane", "isobutane"):
        g.processing("create:mixing", "mixing/plastics/foam_board_" + fluid,
                     ["polystyrene_pellets"] * 2 + [g.fluid(fluid, 250)], [g.out("foam_board", 4)], heat="heated")
    for uid, count, regrind in RECYCLE:
        g.processing("plastics_recycling", "plastics_recycling/" + uid, [uid] * count,
                     [g.out("plastic_regrind", regrind)], time=100)
    g.processing("create:mixing", "mixing/plastics/polyethylene_from_regrind", ["plastic_regrind"] * 4,
                 [g.out("polyethylene_pellets")], heat="heated")
    g.processing("create:compacting", "compacting/plastics/silage_bale", ["wrapped_fodder_bale"],
                 [g.out("silage_bale")])


def crafting():
    ci, tm, path = "#%s:gated/plates/cast_iron" % g.MOD, "thermal_mechanism", "crafting/oil_expansion/"
    centre = {"blow_moulder": "create:mechanical_pump", "film_blower": "create:encased_fan",
              "thermoformer": "create:mechanical_press", "plastics_recycler": "create:crushing_wheel"}
    top = {"blow_moulder": "create:fluid_pipe", "film_blower": "create:cogwheel",
           "thermoformer": "#%s:gated/gears/cast_iron" % g.MOD, "plastics_recycler": "create:cogwheel"}
    for uid, _, _ in MACHINES:
        g.shaped(path + uid, ["CTC", "PMP", "CKC"],
                 {"C": ci, "M": tm, "T": top[uid], "P": centre[uid], "K": "create:shaft"}, uid)
        g.shaped(path + "compressed_" + uid, ["GMG", "SBS", "GSG"],
                 {"G": "#%s:gated/gears/cast_iron" % g.MOD, "M": tm, "S": "cast_iron_sheet_block", "B": uid},
                 "compressed_" + uid)
    g.shaped(path + "greenhouse_sheeting", ["FSF", "FSF"], {"F": "polythene_film", "S": "minecraft:stick"},
             "greenhouse_sheeting", 4)
    g.shaped(path + "plant_cloche", ["BBB", "BTB"], {"B": "plastic_bottle", "T": "acrylic_tray"}, "plant_cloche", 2)
    g.shaped(path + "can_rack", ["SCS", "SCS"], {"S": "minecraft:stick", "C": "plastic_can"}, "can_rack", 2)
    g.shaped(path + "pontoon", ["PPP", "D D"], {"P": "#minecraft:planks", "D": "plastic_drum"}, "pontoon", 4)
    g.shaped(path + "foam_insulation", ["FF", "FF"], {"F": "foam_board"}, "foam_insulation", 2)
    g.shapeless(path + "wrapped_fodder_bale", ["fodder_bale", "polythene_film", "polythene_film"],
                "wrapped_fodder_bale")


ADVANCEMENTS = [
    ("bottled_up", "plastic_bottle", "crumbs", "Bottled Up", "Blow a Plastic Bottle"),
    ("thin_end", "polythene_film", "bottled_up", "Thin End of the Wedge", "Blow Polythene Film"),
    ("under_glass", "greenhouse_sheeting", "thin_end", "Under (Not) Glass", "Make Greenhouse Sheeting"),
    ("round_again", "plastics_recycler", "bottled_up", "Round Again", "Build a Plastics Recycler"),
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
    "blow_moulder": "Kinetic (8 SU/RPM, shaft below). 1 Polyethylene Pellets make 4 Plastic Bottles, 2 PVC Resin 2 "
        "Plastic Cans and 4 Plastic Sheets 1 Plastic Drum.",
    "film_blower": "Kinetic (8 SU/RPM, shaft below). 1 Polyethylene Pellets make 4 Polythene Film.",
    "thermoformer": "Kinetic (8 SU/RPM, shaft below). 3 Acrylic Sheet and 1 Quartz make 2 Domes, 2 Sheet and a Glass "
        "Pane 2 Curved Windows, 1 Plastic Sheet 4 Trays.",
    "plastics_recycler": "Kinetic (8 SU/RPM, shaft below). Grinds bottles, cans, drums, film, trays, domes, windows and "
        "foam board into Plastic Regrind. 4 Regrind in a heated Mixer make 1 Polyethylene Pellets. Always a loss.",
    "polythene_film": "Blown from Polyethylene Pellets. Makes Greenhouse Sheeting and wraps Fodder Bales.",
    "foam_board": "2 Polystyrene Pellets and 250 mB Butane or Isobutane in a heated Mixer make 4. 4 boards make 2 Foam "
        "Insulation.",
    "plastic_regrind": "Shredded plastic. 4 in a heated Mixer make 1 Polyethylene Pellets.",
    "greenhouse_sheeting": "A light film pane. It counts as glass for the roof of a Greenhouse Controller room.",
    "wrapped_fodder_bale": "A Fodder Bale wrapped in film. Compact it to ferment it into a Silage Bale.",
}


def lang(extra):
    names = {I + uid: title for uid, (title, _, _) in ITEMS.items()}
    for uid, title in (("blow_moulding", "Blow Moulding"), ("film_blowing", "Film Blowing"),
                       ("thermoforming", "Thermoforming"), ("plastics_recycling", "Plastics Recycling")):
        names[K + "recipe." + uid] = title
    for uid, text in INFO.items():
        names[K + "info.fluids." + uid] = text
    for uid, spec in DECOR.items():
        names[B + uid] = spec[0]
    for uid, summary in (("blow_moulder", "Blows _bottles_, cans and drums."), ("film_blower", "Blows _polythene film_."),
                         ("thermoformer", "Forms _acrylic_ and plastic sheet."),
                         ("plastics_recycler", "Grinds old _plastic_.")):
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

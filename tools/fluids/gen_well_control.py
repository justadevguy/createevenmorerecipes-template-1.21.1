#!/usr/bin/env python3
"""Generates the Oil Expansion chat 2 (well control) assets, recipes, loot, tags, lang and advancements. Never hand-edit them.

Usage (from the repo root, needs Pillow): python3 tools/fluids/gen_well_control.py

The Java is fluids/drilling/; the shared metal plates come from gen_drilling.py.
"""

import sys
from pathlib import Path

sys.path.insert(0, str(Path(__file__).resolve().parents[1]))
import genlib as g
from gen_drilling import GREY, STEEL, CI, HS, B, I, K, item_art, plate, ramp_colours, tex, faces

CRAFT = "crafting/oil_expansion/"
RED = ((0x5A, 0x1A, 0x14), (0x9E, 0x2E, 0x22), (0xB8, 0x40, 0x30), (0xD8, 0x6A, 0x52))
BRASS = ((0x6E, 0x54, 0x22), (0xB0, 0x8A, 0x3C), (0xC8, 0xA2, 0x4E), (0xE8, 0xCA, 0x7C))


# ---- Textures -------------------------------------------------------------------------------------------------------

def wheel(ramp, rim, seed):
    """A plate with a hand wheel on it."""
    img = plate(ramp, seed)
    px = img.load()
    for y in range(16):
        for x in range(16):
            d = ((x - 7.5) ** 2 + (y - 7.5) ** 2) ** 0.5
            if 3.5 < d < 5.5 or d < 1.5 or (d < 4 and (abs(x - 7.5) < 1 or abs(y - 7.5) < 1)):
                px[x, y] = rim[2 if y < 8 else 1] + (255,)
    return img


def readout():
    img = plate(GREY, "logger_front")
    px = img.load()
    for y in range(3, 11):
        for x in range(3, 13):
            trace = y == 9 - (0, 1, 3, 2, 5, 4, 2, 3, 1, 1)[x - 3]
            px[x, y] = ((0x6A, 0xE0, 0x7A) if trace else (0x10, 0x20, 0x14)) + (255,)
    for x in (4, 7, 10):
        px[x, 12] = BRASS[3] + (255,)
    return img


CASING = [
    "................",
    ".....aaaaaa.....",
    "....abbbbbba....",
    "....a.aaaa.a....",
    "....accbbbba....",
    "....acbbbbba....",
    "....acbbbbba....",
    "....addddddd....",
    "....acbbbbba....",
    "....acbbbbba....",
    "....acbbbbba....",
    "....addddddd....",
    "....acbbbbba....",
    ".....aaaaaa.....",
    "................",
    "................",
]
GUN = [
    "................",
    ".......aa.......",
    "......abca......",
    "......abca......",
    "....ffabcaff....",
    "......abca......",
    "......abca......",
    "....ffabcaff....",
    "......abca......",
    "......abca......",
    "....ffabcaff....",
    "......abca......",
    "......abca......",
    ".......aa.......",
    "................",
    "................",
]
STACK = [
    "................",
    "......dddd......",
    ".......cc.......",
    "....eeeccee.....",
    "......abba......",
    "....aaabbaaa....",
    "....acbbbbba....",
    "..ddacbbbbbadd..",
    "..ddacbbbbbadd..",
    "....acbbbbba....",
    "....aaabbaaa....",
    "......abba......",
    "....aaabbaaa....",
    "....addddda.....",
    "................",
    "................",
]


def textures():
    block = g.ASSETS / "textures/block/oil_expansion"
    item = g.ASSETS / "textures/item/oil_expansion"
    for name, img in (("preventer_side", wheel(RED, BRASS, "preventer_side")), ("preventer_top", plate(GREY, "preventer_top")),
                      ("choke_body", plate(RED, "choke_body")), ("choke_wheel", wheel(GREY, BRASS, "choke_wheel")),
                      ("logger_side", plate(GREY, "logger_side")), ("logger_front", readout())):
        img.save(block / (name + ".png"))
    for name, img in (("well_casing", item_art(CASING, ramp_colours(STEEL))),
                      ("perforating_gun", item_art(GUN, {**ramp_colours(GREY), "f": (0xE0, 0x8A, 0x30)})),
                      ("capping_stack", item_art(STACK, {**ramp_colours(RED), "d": BRASS[3], "e": BRASS[1]}))):
        img.save(item / (name + ".png"))
        g.flat_item(name, "%s:item/oil_expansion/%s" % (g.MOD, name))


# ---- Models, blockstates, loot, tags --------------------------------------------------------------------------------

def model(block, textures_, elements):
    g.write_model("block/%s/block" % block, {
        "parent": "minecraft:block/block",
        "textures": {**{k: tex(v) for k, v in textures_.items()}, "particle": tex(next(iter(textures_.values())))},
        "elements": elements})
    g.cube_blockstate(block)


def models():
    model("blowout_preventer", {"side": "preventer_side", "top": "preventer_top"}, [
        g.box((1, 0, 1), (15, 3, 15), "#top"),
        g.box((2, 3, 2), (14, 13, 14), faces("#side", "#top")),
        g.box((1, 13, 1), (15, 16, 15), "#top")])
    model("production_choke", {"body": "choke_body", "wheel": "choke_wheel"}, [
        g.box((2, 0, 2), (14, 3, 14), "#body"),
        g.box((5, 3, 5), (11, 16, 11), "#body"),
        g.box((2, 7, 6), (14, 11, 10), "#body"),
        g.box((3, 5, 3), (13, 13, 5), "#wheel"),
        g.box((3, 5, 11), (13, 13, 13), "#wheel")])
    model("well_logger", {"side": "logger_side", "front": "logger_front"}, [
        g.box((1, 0, 1), (15, 14, 15), {f: "#side" if f in ("up", "down") else "#front"
                                        for f in ("north", "east", "south", "west", "up", "down")})])
    for block in ("blowout_preventer", "production_choke", "well_logger"):
        g.block_item(block)
        g.loot(block)
        g.tag("minecraft:block/mineable/pickaxe", [block])


# ---- Recipes --------------------------------------------------------------------------------------------------------

def recipes():
    g.shaped(CRAFT + "well_casing", ["P P", "P P", "P P"], {"P": CI}, "well_casing", 8)
    g.shaped(CRAFT + "blowout_preventer", ["PWP", "HMH", "PPP"],
             {"P": CI, "H": HS, "W": "create:copper_valve_handle", "M": "thermal_mechanism"}, "blowout_preventer")
    g.shapeless(CRAFT + "capping_stack", [HS, HS, "create:fluid_valve", "create:fluid_pipe", CI, CI, "thermal_mechanism"],
                "capping_stack")
    g.shapeless(CRAFT + "perforating_gun", ["drill_pipe", "seismic_charge", "seismic_charge", HS], "perforating_gun")
    g.shaped(CRAFT + "production_choke", [" W ", "HVH", "PMP"],
             {"W": "create:copper_valve_handle", "H": HS, "V": "create:fluid_valve", "P": CI, "M": "thermal_mechanism"},
             "production_choke")
    g.shapeless(CRAFT + "well_logger", ["create:precision_mechanism", "create:display_link", "drill_pipe", "minecraft:clock", CI, CI],
                "well_logger")


# ---- Advancements and lang ------------------------------------------------------------------------------------------

ADVANCEMENTS = [
    ("kick_control", "blowout_preventer", "createevenmorerecipes:oil_expansion/drill_deeper", "Kick Control",
     "Build a Blowout Preventer before the bit finds deep oil"),
    ("punching_through", "perforating_gun", "createevenmorerecipes:oil_expansion/kick_control", "Punching Through",
     "Make a Perforating Gun to open a cased deep well"),
    ("free_flow", "production_choke", "createevenmorerecipes:oil_expansion/punching_through", "Under Its Own Power",
     "Build a Production Choke and let a well flow without a pump"),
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
        B + "blowout_preventer": "Blowout Preventer", B + "production_choke": "Production Choke",
        B + "well_logger": "Well Logger", I + "well_casing": "Well Casing", I + "perforating_gun": "Perforating Gun",
        I + "capping_stack": "Capping Stack",
        "%s.display_source.well_logger" % g.MOD: "Well Log",
        K + "core_sampler.cased": "Cased to %s m",
        K + "core_sampler.cased_perforated": "Cased to %s m and perforated",
        K + "rotary_table.cased": "Cased %s / %s m (Well Casing: %s, Cement Slurry: %s mB)",
        K + "rotary_table.no_preventer": "Deep oil below: no Blowout Preventer beside the Wellhead!",
        K + "wellhead.gushing": "GUSHING! Use a Capping Stack",
        K + "gusher.start": "Gusher at %s, %s, %s! Cap it with a Capping Stack and keep fire away",
        K + "well_tool.capped": "Well capped", K + "well_tool.not_gushing": "This well is not gushing",
        K + "well_tool.no_reservoir": "No deep reservoir below this well",
        K + "well_tool.gushing": "Cap the gusher first", K + "well_tool.not_drilled": "Drill down to the deep reservoir first",
        K + "well_tool.not_cased": "Case and cement the hole down to the reservoir first",
        K + "well_tool.already": "Already perforated", K + "well_tool.perforated": "Casing perforated: the deep oil can flow",
        K + "production_choke.set": "Choke %s%% open",
        K + "production_choke.opening": "Opening: %s%%",
        K + "production_choke.pressure": "Pressure %s bar (flows from %s bar)",
        K + "well_logger.no_well": "No Wellhead beside the logger",
        K + "well_logger.shallow": "Shallow oil at %s m: %s / %s B",
        K + "well_logger.no_shallow": "No shallow oil",
        K + "well_logger.deep": "Deep oil at %s m: %s / %s B",
        K + "well_logger.no_deep": "No deep reservoir",
        K + "well_logger.pressure": "Pressure %s bar (flows from %s)",
        K + "well_logger.hole": "Drilled %s m, cased %s m",
        K + "well_logger.perforated": "Perforated",
        K + "well_logger.gushing": "GUSHING",
    }
    for status, text in (("gushing", "Gusher! Drilling stopped"), ("casing", "Casing and cementing the hole"),
                         ("no_casing", "Out of Well Casing"), ("no_cement", "Needs 100 mB of Cement Slurry")):
        names[K + "rotary_table.status." + status] = text
    for status, text in (("idle", "No well below"), ("flowing", "Flowing freely"), ("shut", "Shut in"),
                         ("not_perforated", "Needs a perforated deep well"), ("low_pressure", "Pressure too low: fit a Pumpjack"),
                         ("other_well", "Another well drains this chunk"), ("full", "Wellhead tank is full")):
        names[K + "production_choke.status." + status] = text
    info = "%s.info.fluids." % g.MOD
    names[info + "well_casing"] = (
        "Once a hole is drilled to its target, leave the Rotary Table on it with Well Casing inside and Cement Slurry piped "
        "in: every 10 m takes one casing and 100 mB. A deep well must be cased before it can be perforated.")
    names[info + "blowout_preventer"] = (
        "Set it beside the Wellhead before drilling into a deep reservoir. Without it the well gushes: the reservoir wastes "
        "400 mB a second, flammable gas gathers over the well and Oil Slicks spread around it, until a Capping Stack is used "
        "or the pressure falls too low.")
    names[info + "capping_stack"] = "Use on a gushing well (its Wellhead or what stands on it) to shut it in. One use."
    names[info + "perforating_gun"] = (
        "Use on a well drilled and cased down to its deep reservoir to open it. Only then can a Pumpjack or a Production "
        "Choke draw the deep oil. One use.")
    names[info + "production_choke"] = (
        "Set it on a perforated deep Wellhead instead of a Pumpjack: the oil flows up by itself, up to 200 mB a second "
        "times the reservoir's richness, with 1.2x the oil from each bucket taken. Click to change the opening in steps of "
        "25 percent (sneak to reverse); redstone shuts it. The pressure falls as the reservoir empties, and below 0.75 bar "
        "per metre of depth it stops: fit a Pumpjack for the rest. The comparator reads the spare pressure.")
    names[info + "well_logger"] = (
        "Set it beside a Wellhead: goggles and a Display Link show the oil left, the pressure, the drilled and cased depth "
        "and whether the well is perforated or gushing. The comparator reads how full the reservoir in use is.")
    for block, summary, pairs in (
            ("blowout_preventer", "Stops a _gusher_ before it starts.",
             [("Beside a Wellhead", "Holds the pressure when the bit reaches _deep oil_.")]),
            ("production_choke", "Lets a _deep well_ flow without power.",
             [("On a perforated Wellhead", "Flows while the _pressure_ lasts. Click to set the _opening_.")]),
            ("well_logger", "Reads out the _well_ beside it.",
             [("Beside a Wellhead", "Works with _Goggles_, a _Display Link_ and a _comparator_.")])):
        names.update(g.tooltip(B + block, summary, *pairs))
    g.lang({**names, **extra})


if __name__ == "__main__":
    textures()
    models()
    recipes()
    lang(advancements())

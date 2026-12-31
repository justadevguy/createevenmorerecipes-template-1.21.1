#!/usr/bin/env python3
"""Fluid and Industry chat 1 (Bronze plumbing): textures, models, blockstates, item models, loot, recipes, lang,
advancements, tags and the Silt Water bucket. Never hand-edit what it writes.

Usage (from the repo root): python3 tools/fluidindustry/gen_chat1.py
The numbers in the lang text are copied by hand from fluidindustry/plumbing/*BlockEntity.java.
"""

import json
import random
import sys
from pathlib import Path

TOOLS = Path(__file__).resolve().parents[1]
sys.path[:0] = [str(TOOLS), str(TOOLS / "fluids"), str(TOOLS / "workshop")]
import genlib as g  # noqa: E402
import gen_fluid_textures as fluid_tex  # noqa: E402
import workshop_common as wc  # noqa: E402
from PIL import Image  # noqa: E402

MOD = g.MOD
P = "block/fluid_industry/"


def tex(name):
    return "%s:%s%s" % (MOD, P, name)


# ---- textures --------------------------------------------------------------------------------------------------

def noise(colour, seed, spread=8):
    rng = random.Random(seed)
    img = Image.new("RGBA", (16, 16))
    for y in range(16):
        for x in range(16):
            d = rng.randint(-spread, spread)
            img.putpixel((x, y), tuple(max(0, min(255, c + d)) for c in colour) + (255,))
    return img


def plate(colour, seed):
    img = noise(colour, seed)
    light = tuple(min(255, c + 45) for c in colour) + (255,)
    dark = tuple(c * 6 // 10 for c in colour) + (255,)
    for i in range(16):
        img.putpixel((i, 0), light)
        img.putpixel((0, i), light)
        img.putpixel((i, 15), dark)
        img.putpixel((15, i), dark)
    for x, y in ((2, 2), (13, 2), (2, 13), (13, 13)):
        img.putpixel((x, y), light)
        img.putpixel((x + 1 if x < 8 else x - 1, y), dark)
    return img


def textures():
    bronze = (176, 112, 54)
    dark = (112, 82, 62)
    wc.save_texture(P + "bronze", plate(bronze, 1))
    wc.save_texture(P + "bronze_dark", plate(dark, 2))
    grate = plate(bronze, 3)
    for y in range(2, 14):
        for x in range(2, 14):
            if x % 3 != 1:
                grate.putpixel((x, y), (34, 26, 22, 255))
    wc.save_texture(P + "grate", grate)
    wc.save_texture(P + "silt", noise((140, 122, 88), 4, 16))
    wc.save_texture(P + "water", noise((64, 108, 196), 5, 10))
    dial = plate(bronze, 6)
    for y in range(3, 13):
        for x in range(3, 13):
            if (x - 7.5) ** 2 + (y - 7.5) ** 2 < 22:
                dial.putpixel((x, y), (232, 224, 204, 255))
    for i in range(4):
        dial.putpixel((8 + i, 7 - i), (170, 30, 30, 255))
    wc.save_texture(P + "dial", dial)
    wc.save_texture(P + "warning", plate((214, 176, 40), 7))

    bucket, water = fluid_tex.load_bucket_sources(fluid_tex.CLIENT_JAR)
    wc.save_texture("item/fluid_expansion/silt_water_bucket",
                    fluid_tex.make_bucket(bucket, water, "WATERY", (140, 122, 88)))
    g.write_json(g.ASSETS / "models/item/silt_water_bucket.json", {
        "parent": "minecraft:item/generated",
        "textures": {"layer0": MOD + ":item/fluid_expansion/silt_water_bucket"}})


# ---- models ----------------------------------------------------------------------------------------------------

def box(frm, to, texture):
    return wc.box(frm, to, "#" + texture)


def model(name, textures_used, elements):
    wc.write_model("block/fluid_industry/" + name, {
        "parent": "minecraft:block/block",
        "textures": dict({t: tex(t) for t in textures_used}, particle=tex(textures_used[0])),
        "elements": elements})


def river_intake(name, metal):
    el = [box((0, 0, 0), (16, 3, 16), metal), box((0, 12, 0), (16, 14, 16), metal)]
    for x in (0, 13):
        for z in (0, 13):
            el.append(box((x, 3, z), (x + 3, 12, z + 3), metal))
    el += [box((3, 3, 1), (13, 12, 2), "grate"), box((3, 3, 14), (13, 12, 15), "grate"),
           box((1, 3, 3), (2, 12, 13), "grate"), box((14, 3, 3), (15, 12, 13), "grate"),
           box((5, 14, 5), (11, 16, 11), metal)]
    model(name, [metal, "grate"], el)


def strainer(name, metal):
    el = [box((0, 0, 0), (16, 7, 16), metal),
          box((0, 7, 0), (16, 13, 2), "grate"), box((0, 7, 14), (16, 13, 16), "grate"),
          box((0, 7, 2), (2, 13, 14), "grate"), box((14, 7, 2), (16, 13, 14), "grate"),
          box((2, 7, 2), (14, 9, 14), "silt")]
    for z in (4, 10):
        el.append(box((0, 13, z), (16, 15, z + 2), metal))
    model(name, [metal, "grate", "silt"], el)


def build_models():
    river_intake("river_intake", "bronze")
    river_intake("compressed_river_intake", "bronze_dark")
    strainer("strainer", "bronze")
    strainer("compressed_strainer", "bronze_dark")
    # Pipe fittings point north (the outlet, or for the feeder the machine).
    model("flow_regulator", ["bronze", "bronze_dark", "dial"], [
        box((4, 4, 0), (12, 12, 16), "bronze"),
        box((3, 3, 0), (13, 13, 2), "bronze_dark"), box((3, 3, 14), (13, 13, 16), "bronze_dark"),
        box((3, 3, 5), (13, 13, 11), "bronze_dark"),
        box((5, 13, 5), (11, 15, 11), "dial"), box((13, 5, 5), (15, 11, 11), "dial"),
        box((1, 5, 5), (3, 11, 11), "dial")])
    model("hand_transfer_pump", ["bronze", "bronze_dark", "warning"], [
        box((4, 4, 0), (12, 12, 16), "bronze"),
        box((3, 3, 0), (13, 13, 3), "bronze_dark"), box((3, 3, 13), (13, 13, 16), "bronze"),
        box((6, 12, 7), (10, 13, 9), "bronze_dark"), box((7, 13, 7), (9, 16, 9), "bronze_dark"),
        box((3, 14, 6), (7, 16, 10), "warning")])
    model("safety_shower", ["bronze", "warning", "grate"], [
        box((6, 11, 6), (10, 16, 10), "bronze"),
        box((4, 9, 4), (12, 11, 12), "warning"),
        box((2, 7, 2), (14, 9, 14), "warning"),
        box((3, 6, 3), (13, 7, 13), "grate")])
    model("drip_feeder", ["bronze", "bronze_dark", "water"], [
        box((6, 6, 0), (10, 10, 4), "bronze_dark"),
        box((3, 3, 4), (13, 5, 14), "bronze"),
        box((4, 5, 5), (12, 12, 13), "water"),
        box((3, 12, 4), (13, 14, 14), "bronze"),
        box((6, 14, 7), (10, 16, 11), "bronze_dark")])


ROTATIONS = {"north": {}, "east": {"y": 90}, "south": {"y": 180}, "west": {"y": 270},
             "up": {"x": 270}, "down": {"x": 90}}
SIMPLE = ["river_intake", "compressed_river_intake", "strainer", "compressed_strainer", "safety_shower"]
FACING = ["flow_regulator", "hand_transfer_pump", "drip_feeder"]


def states_and_loot():
    for name in SIMPLE + FACING:
        ref = "%s:%s%s" % (MOD, P, name)
        if name in FACING:
            variants = {"facing=" + d: dict({"model": ref}, **rot) for d, rot in ROTATIONS.items()}
        else:
            variants = {"": {"model": ref}}
        g.write_json(g.ASSETS / "blockstates" / (name + ".json"), {"variants": variants})
        g.block_item(name, ref)
        g.loot(name)
    g.tag("minecraft:block/mineable/pickaxe", SIMPLE + FACING)
    g.tag("item/fluid_expansion_buckets", ["silt_water_bucket"])


# ---- recipes ---------------------------------------------------------------------------------------------------

def recipes():
    plate_tag, rivet, bush = "#createevenmorerecipes:gated/plates/bronze", "bronze_rivets", "bronze_bushing"
    pipe, mech = "create:fluid_pipe", "thermal_mechanism"
    base = "crafting/fluid_industry/"

    def shaped(name, pattern, **key):
        g.shaped(base + name, pattern, key, name)

    shaped("river_intake", ["BGB", "PTP", "BSB"], B=plate_tag, G="minecraft:iron_bars", P=pipe, S=bush, T=mech)
    shaped("strainer", ["BGB", "STS", "BHB"], B=plate_tag, G="minecraft:iron_bars", S=bush, T=mech, H="create:shaft")
    shaped("flow_regulator", ["BEB", "PTP", "BRB"], B=plate_tag, E="minecraft:redstone", P=pipe, T=mech, R=rivet)
    shaped("hand_transfer_pump", [" H ", "PTP", "BRB"], H="create:hand_crank", P=pipe, T=mech, B=plate_tag, R=rivet)
    shaped("safety_shower", ["BPB", "RTR", " G "], B=plate_tag, P=pipe, R=rivet, T=mech, G="minecraft:iron_bars")
    shaped("drip_feeder", ["BPB", "GTG", " R "], B=plate_tag, P=pipe, G="minecraft:glass_pane", T=mech, R=rivet)

    for name in ("river_intake", "strainer"):
        g.write_json(g.RECIPES / "mechanical_crafting/fluid_industry" / ("compressed_%s.json" % name), {
            "type": "create:mechanical_crafting", "accept_mirrored": False, "category": "misc",
            "key": {"B": g.ing("bronze_sheet_block"), "W": g.ing(name), "M": g.ing("thermal_mechanism")},
            "pattern": ["BMB", "BWB", "BMB"],
            "result": {"count": 1, "id": "%s:compressed_%s" % (MOD, name)},
            "show_notification": False})

    g.processing("straining", "straining/silt_water", [g.fluid("silt_water", 500)],
                 [g.fluid_out("minecraft:water", 450), g.out("minecraft:sand", 1, 0.5),
                  g.out("minecraft:clay_ball", 1, 0.4), g.out("river_silt", 1, 0.3)], time=100)


# ---- advancements and lang -------------------------------------------------------------------------------------

ADVANCEMENTS = [
    # id, parent, items (any of), title, description
    ("root", None, ["river_intake"], "Fluid and Industry", "Tap a river with a River Intake"),
    ("strainer", "root", ["strainer"], "What Is In The Water", "Make a Strainer"),
    ("plumbing", "root", ["flow_regulator", "drip_feeder", "hand_transfer_pump"], "Measure for Measure",
     "Make a Flow Regulator, Drip Feeder or Hand Transfer Pump"),
    ("safety_shower", "root", ["safety_shower"], "Health and Safety", "Make a Safety Shower"),
    ("compressed", "strainer", ["compressed_strainer", "compressed_river_intake"], "Settling Down to Business",
     "Compress a River Intake or Strainer"),
]


def advancements():
    for name, parent, items, _, _ in ADVANCEMENTS:
        key = "advancements.%s.fluid_industry.%s." % (MOD, name)
        data = {"display": {"icon": {"id": "%s:%s" % (MOD, items[0])}, "title": {"translate": key + "title"},
                            "description": {"translate": key + "description"}, "frame": "task",
                            "show_toast": True, "announce_to_chat": True, "hidden": False}}
        if parent:
            data["parent"] = "%s:fluid_industry/%s" % (MOD, parent)
        else:
            data["display"]["background"] = "minecraft:textures/block/copper_block.png"
        data["criteria"] = {i: {"trigger": "minecraft:inventory_changed",
                                "conditions": {"items": [{"items": "%s:%s" % (MOD, i)}]}} for i in items}
        data["requirements"] = [items]
        g.write_json(g.DATA / "advancement/fluid_industry" / (name + ".json"), data)


BLOCKS = {
    # id: (name, tooltip summary, condition, behaviour, JEI info)
    "river_intake": ("River Intake", "A grated crib that collects _Silt Water_ from rivers and swamps.",
                     "In a river or swamp", "With water below or beside it, gains _100 mB_ of Silt Water a second.",
                     "In a river or swamp biome, with water below or beside it, collects 100 mB of Silt Water a second "
                     "into a 4,000 mB tank. Needs no power; pipe the water out into a Strainer."),
    "compressed_river_intake": ("Compressed River Intake", "A River Intake with _4x_ the yield and _8x_ the tank.",
                                "In a river or swamp", "With water below or beside it, gains _400 mB_ of Silt Water "
                                "a second.", "Like the River Intake, but 400 mB of Silt Water a second into a "
                                "32,000 mB tank."),
    "strainer": ("Strainer", "Strains _Silt Water_ into clean water, sand, clay and River Silt.",
                 "When powered from below", "Takes 500 mB of Silt Water for _450 mB_ of water, with chances of sand, "
                 "clay and River Silt.", "Powered by a shaft from below (4 su/RPM). Every 500 mB of Silt Water gives "
                 "450 mB of water and a chance of sand (50%%), clay (40%%) and River Silt (30%%), one run every 5 s "
                 "at 32 RPM and faster with speed. Empty hand takes the items."),
    "compressed_strainer": ("Compressed Strainer", "A Strainer working _twice_ as fast with _8x_ the tanks.",
                            "When powered from below", "Strains Silt Water at _2x_ speed, using 8x the stress.",
                            "Like the Strainer, but twice as fast with 32,000 mB tanks, at 32 su/RPM."),
    "flow_regulator": ("Flow Regulator", "Lets no more than a _dialled rate_ of fluid through.",
                       "When pumped into", "Passes up to _1 to 200 mB_ a tick from any side to the outlet. A redstone "
                       "signal shuts it.", "Pump fluid into any side but the outlet: it takes at most the dialled "
                       "1 to 200 mB a tick (default 20) and passes it to the outlet, which pipes can also pull from. "
                       "A redstone signal shuts it. It never draws fluid by itself. Sneak while placing to flip it."),
    "hand_transfer_pump": ("Hand Transfer Pump", "Moves fluid between two tanks _by hand_.",
                           "When used", "Moves up to _250 mB_ from the tank behind it to the tank in front.",
                           "Right-click to move up to 250 mB from the tank behind it into the tank at its outlet. "
                           "Hold to keep pumping. No power. Sneak while placing to flip it."),
    "safety_shower": ("Safety Shower", "Hung overhead, washes off _fire_ and _harmful effects_.",
                      "When piped water", "Washes anyone burning or poisoned within _3 blocks_ below, for 250 mB.",
                      "Pipe water in (4,000 mB). Anything alive up to 3 blocks below that is burning or has a harmful "
                      "effect is washed: the fire goes out and harmful effects end, for 250 mB. Helpful effects stay."),
    "drip_feeder": ("Drip Feeder", "Mounted on a machine, feeds it fluid in _set doses_.",
                    "When piped fluid", "Puts the dialled _10 to 1,000 mB_ into the machine every second. While "
                    "powered, one dose per redstone pulse.", "Place it against a machine or tank and pipe fluid into "
                    "it (4,000 mB). Every second it moves the dialled dose (10 to 1,000 mB, default 50) into that "
                    "block. While it has a redstone signal it stops, and each new pulse gives exactly one dose."),
}


def lang():
    key = "createevenmorerecipes."
    out = {
        "fluid_type.%s.silt_water" % MOD: "Silt Water",
        "item.%s.silt_water_bucket" % MOD: "Silt Water Bucket",
        key + "info.fluids.silt_water": "River water full of sand and clay. Made by: River Intake. Used by: Strainer.",
        key + "recipe.straining": "Straining",
        key + "recipe.straining.time": "%s s at 32 RPM",
        key + "plumbing.tank": "%1$s: %2$s / %3$s mB",
        key + "plumbing.tank_empty": "Empty (%s mB)",
        key + "plumbing.intake.dry": "Needs river or swamp water below or beside it",
        key + "plumbing.regulator.rate": "Flow Rate",
        key + "plumbing.regulator.open": "Open: up to %s mB/t",
        key + "plumbing.regulator.shut": "Shut by redstone",
        key + "plumbing.hand_pump.moved": "Moved %1$s mB of %2$s",
        key + "plumbing.hand_pump.nothing": "Nothing to move",
        key + "plumbing.feeder.dose": "Dose",
        key + "plumbing.feeder.steady": "%s mB every second",
        key + "plumbing.feeder.pulsed": "%s mB per redstone pulse",
    }
    for block, (name, summary, condition, behaviour, info) in BLOCKS.items():
        base = "block.%s.%s" % (MOD, block)
        out[base] = name
        out.update(g.tooltip(base, summary, (condition, behaviour)))
        out[key + "info.plumbing." + block] = info
    for name, _, _, title, description in ADVANCEMENTS:
        base = "advancements.%s.fluid_industry.%s." % (MOD, name)
        out[base + "title"] = title
        out[base + "description"] = description
    g.lang(out)


def main():
    textures()
    build_models()
    states_and_loot()
    recipes()
    advancements()
    lang()
    print("fluid and industry chat 1: %d blocks" % len(BLOCKS))


if __name__ == "__main__":
    main()

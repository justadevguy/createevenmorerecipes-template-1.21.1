#!/usr/bin/env python3
"""Fluid and Industry chat 3 (Cast Iron heat loops): textures, models, blockstates, item models, loot, recipes, lang,
advancements, tags and buckets of the thermal oil fluids, Thermal Oil Heaters, Heat Jacket, Expansion Tank, Heat Meter
and Slag Wool Lagging. Never hand-edit what it writes.

Usage (from the repo root): python3 tools/fluidindustry/gen_chat3.py
The numbers in the lang text are copied by hand from fluidindustry/heat/*.java.
"""

import gen_chat1 as c1  # also sets up sys.path for genlib and workshop_common
import genlib as g
import gen_fluid_textures as fluid_tex
import workshop_common as wc

MOD = g.MOD
P = "block/fluid_industry/"

FLUIDS = {"thermal_oil": ("Thermal Oil", (168, 112, 28)), "hot_thermal_oil": ("Hot Thermal Oil", (216, 100, 26)),
          "scalding_thermal_oil": ("Scalding Thermal Oil", (232, 58, 26))}
HEATERS = ["thermal_oil_heater", "compressed_thermal_oil_heater"]
OTHERS = ["expansion_tank", "heat_meter"]
ALL = HEATERS + ["heat_jacket"] + OTHERS
HOT_LEVELS = ("fading", "kindled", "seething")


def textures():
    for name, seed, colour in (("cast_iron", 31, (94, 96, 102)), ("cast_iron_dark", 32, (62, 64, 70)),
                               ("lagging", 33, (182, 174, 156))):
        wc.save_texture(P + name, c1.plate(colour, seed))
    wc.save_texture(P + "coil", c1.noise((184, 108, 60), 34, 14))
    wc.save_texture(P + "coil_hot", c1.noise((240, 130, 40), 35, 18))
    wc.save_texture(P + "oil", c1.noise((168, 112, 28), 36, 10))

    bucket, water = fluid_tex.load_bucket_sources(fluid_tex.CLIENT_JAR)
    for name, (_, colour) in FLUIDS.items():
        wc.save_texture("item/fluid_expansion/%s_bucket" % name, fluid_tex.make_bucket(bucket, water, "OILY", colour))
        g.write_json(g.ASSETS / ("models/item/%s_bucket.json" % name), {
            "parent": "minecraft:item/generated",
            "textures": {"layer0": "%s:item/fluid_expansion/%s_bucket" % (MOD, name)}})

    img = c1.noise((182, 174, 156), 37, 14)
    for y in range(16):
        for x in range(16):
            if not (1 <= x <= 14 and 3 <= y <= 12):
                img.putpixel((x, y), (0, 0, 0, 0))
            elif x in (4, 11):
                img.putpixel((x, y), (108, 96, 80, 255))
    wc.save_texture("item/fluid_industry/slag_wool_lagging", img)
    g.flat_item("slag_wool_lagging", MOD + ":item/fluid_industry/slag_wool_lagging")


def band(y0, y1):
    """A lagging wrap just proud of the sides."""
    return [c1.box((-0.25, y0, -0.25), (16.25, y1, 16.25), "lagging")]


def models():
    box = c1.box
    for name, metal in (("thermal_oil_heater", "cast_iron"), ("compressed_thermal_oil_heater", "cast_iron_dark")):
        el = [box((0, 0, 0), (16, 3, 16), metal), box((0, 13, 0), (16, 16, 16), metal)]
        for x in (0, 13):
            for z in (0, 13):
                el.append(box((x, 3, z), (x + 3, 13, z + 3), metal))
        for y in (4, 7, 10):
            el.append(box((2, y, 2), (14, y + 2, 14), "coil"))
        c1.model(name, [metal, "coil"], el)
        c1.model(name + "_lagged", [metal, "coil", "lagging"], el + band(5, 11))
    for name, coil in (("heat_jacket", "coil"), ("heat_jacket_hot", "coil_hot")):
        el = [box((0, 0, 0), (16, 4, 16), "cast_iron"), box((2, 4, 2), (14, 12, 14), coil)]
        for x in (0, 13):
            for z in (0, 13):
                el.append(box((x, 4, z), (x + 3, 14, z + 3), "cast_iron"))
        el += [box((0, 14, 0), (16, 16, 3), "cast_iron"), box((0, 14, 13), (16, 16, 16), "cast_iron"),
               box((0, 14, 3), (3, 16, 13), "cast_iron"), box((13, 14, 3), (16, 16, 13), "cast_iron"),
               box((3, 14, 5), (13, 15, 7), coil), box((3, 14, 9), (13, 15, 11), coil)]
        c1.model(name, ["cast_iron", coil], el)
        c1.model(name + "_lagged", ["cast_iron", coil, "lagging"], el + band(5, 11))
    c1.model("expansion_tank", ["cast_iron", "cast_iron_dark", "oil"], [
        box((5, 0, 5), (11, 3, 11), "cast_iron_dark"), box((1, 3, 1), (15, 13, 15), "cast_iron"),
        box((6, 5, 0.5), (10, 11, 1), "oil"), box((3, 13, 3), (13, 15, 13), "cast_iron_dark"),
        box((7, 15, 7), (9, 16, 9), "cast_iron_dark")])
    # Built for FACING=up: the block it reads is below.
    c1.model("heat_meter", ["cast_iron", "cast_iron_dark", "dial"], [
        box((5, 0, 5), (11, 1, 11), "cast_iron_dark"), box((3, 1, 3), (13, 3, 13), "cast_iron"),
        box((4, 3, 4), (12, 4, 12), "dial")])


def loot_with_lagging(block):
    g.write_json(g.DATA / ("loot_table/blocks/%s.json" % block), {
        "type": "minecraft:block",
        "pools": [
            {"rolls": 1.0, "bonus_rolls": 0.0, "entries": [{"type": "minecraft:item", "name": g.ref(block)}],
             "conditions": [{"condition": "minecraft:survives_explosion"}]},
            {"rolls": 1.0, "bonus_rolls": 0.0,
             "entries": [{"type": "minecraft:item", "name": g.ref("slag_wool_lagging")}],
             "conditions": [{"condition": "minecraft:block_state_property", "block": g.ref(block),
                             "properties": {"lagged": "true"}}]}],
        "random_sequence": "%s:blocks/%s" % (MOD, block)})


def states_and_loot():
    ref = lambda name: "%s:%s%s" % (MOD, P, name)
    states = g.ASSETS / "blockstates"
    for name in HEATERS:
        g.write_json(states / (name + ".json"), {"variants": {
            "lagged=false": {"model": ref(name)}, "lagged=true": {"model": ref(name + "_lagged")}}})
        loot_with_lagging(name)
    variants = {}
    for heat in ("none", "smouldering") + HOT_LEVELS:
        model = "heat_jacket_hot" if heat in HOT_LEVELS else "heat_jacket"
        variants["blaze=%s,lagged=false" % heat] = {"model": ref(model)}
        variants["blaze=%s,lagged=true" % heat] = {"model": ref(model + "_lagged")}
    g.write_json(states / "heat_jacket.json", {"variants": variants})
    loot_with_lagging("heat_jacket")
    g.write_json(states / "expansion_tank.json", {"variants": {"": {"model": ref("expansion_tank")}}})
    g.write_json(states / "heat_meter.json", {"variants": {
        "facing=" + d: dict({"model": ref("heat_meter")}, **rot) for d, rot in (
            ("up", {}), ("down", {"x": 180}), ("north", {"x": 90}), ("south", {"x": 90, "y": 180}),
            ("east", {"x": 90, "y": 90}), ("west", {"x": 90, "y": 270}))}})
    for name in ALL:
        g.block_item(name, ref(name))
    for name in OTHERS:
        g.loot(name)
    g.tag("minecraft:block/mineable/pickaxe", ALL)
    g.tag("item/fluid_expansion_buckets", [f + "_bucket" for f in FLUIDS])


def recipes():
    plate, mech = "#createevenmorerecipes:gated/plates/cast_iron", "thermal_mechanism"
    base = "crafting/fluid_industry/"

    def shaped(name, pattern, count=1, **key):
        g.shaped(base + name, pattern, key, name, count)

    shaped("thermal_oil_heater", ["CPC", "PTP", "CCC"], C=plate, P="create:fluid_pipe", T=mech)
    shaped("heat_jacket", ["C C", "PTP", "CWC"], C=plate, P="create:fluid_pipe", T=mech, W="slag_wool")
    shaped("expansion_tank", [" C ", "CTC", " P "], C=plate, P="create:fluid_pipe", T=mech)
    shaped("heat_meter", [" G ", "CTC"], C=plate, G="minecraft:clock", T=mech)
    shaped("slag_wool_lagging", ["WCW"], count=2, W="slag_wool", C=plate)
    g.write_json(g.RECIPES / "mechanical_crafting/fluid_industry/compressed_thermal_oil_heater.json", {
        "type": "create:mechanical_crafting", "accept_mirrored": False, "category": "misc",
        "key": {"C": g.ing(plate), "W": g.ing("thermal_oil_heater"), "M": g.ing(mech)},
        "pattern": ["CMC", "CWC", "CMC"],
        "result": {"count": 1, "id": "%s:compressed_thermal_oil_heater" % MOD},
        "show_notification": False})
    g.processing("create:mixing", "mixing/fluid_industry/thermal_oil",
                 [g.fluid("base_oil", 500), "minecraft:redstone"], [g.fluid_out("thermal_oil", 500)], heat="heated")
    g.processing("create:mixing", "mixing/fluid_industry/thermal_oil_from_plant_oil",
                 [g.fluid("plant_oil", 1000), "minecraft:redstone", "minecraft:redstone"],
                 [g.fluid_out("thermal_oil", 500)], heat="heated")


ADVANCEMENTS = [
    ("thermal_oil", "root", ["thermal_oil_bucket"], "Heat Carrier", "Fill a bucket with Thermal Oil"),
    ("heat_loop", "root", ["heat_jacket"], "Piping Hot", "Make a Heat Jacket"),
    ("heat_meter", "heat_loop", ["heat_meter"], "Taking Its Temperature", "Make a Heat Meter"),
    ("lagging", "heat_loop", ["slag_wool_lagging"], "Keep It In", "Make Slag Wool Lagging"),
]

BLOCKS = {
    "thermal_oil_heater": (
        "Thermal Oil Heater", "Turns _Thermal Oil_ hot over a burner.", "When on a heated block",
        "Heats _20 mB_ a tick: Hot over heated, Scalding over superheated.",
        "Set it on a lit Blaze Burner or other heater and pipe Thermal Oil in (4,000 mB each way). It makes 20 mB a "
        "tick of Hot Thermal Oil over heated, or Scalding Thermal Oil over superheated. Lagged: 25 mB a tick. A Heat "
        "Jacket underneath does not count."),
    "compressed_thermal_oil_heater": (
        "Compressed Thermal Oil Heater", "A Thermal Oil Heater with _2x_ the rate and _8x_ the tanks.",
        "When on a heated block", "Heats _40 mB_ a tick.",
        "Like the Thermal Oil Heater, but 40 mB a tick (50 lagged) with 32,000 mB tanks."),
    "heat_jacket": (
        "Heat Jacket", "Heats the machine _above_ it with hot oil.", "When piped hot oil",
        "Heats only while the machine needs it, using _10 mB_ a tick.",
        "Pipe Hot or Scalding Thermal Oil in and pump the cooled oil out. It gives heated (Hot) or superheated "
        "(Scalding) heat to the machine above, only while that machine wants it, using 10 mB a tick (lagged: 8). "
        "It heats no boilers."),
    "expansion_tank": (
        "Expansion Tank", "Stores cold oil and feeds the block _below_.", "When filled",
        "Lets _40 mB_ a tick fall into the block below. Comparators read its fill.",
        "Holds 16,000 mB of cold Thermal Oil and lets 40 mB a tick fall into the block below, such as a Thermal Oil "
        "Heater, without a pump."),
    "heat_meter": (
        "Heat Meter", "Reads the _heat_ of the block it is on.", "When mounted on a block",
        "Comparators read _0_, _8_ (heated) or _15_ (superheated). Works with _Display Links_.",
        "Mount it on a burner, jacket, heater, pipe or tank. It reads that block's heat and hot oil: comparator 0 "
        "cold, 8 heated, 15 superheated. Goggles and Display Links show the oil amount too."),
}

LAGGING_INFO = ("Use it on a Thermal Oil Heater or Heat Jacket to wrap it: a lagged heater heats a quarter more oil, "
                "a lagged jacket uses 8 mB a tick instead of 10. Breaking the block gives it back.")


def lang():
    key = "createevenmorerecipes."
    out = {
        "item.%s.slag_wool_lagging" % MOD: "Slag Wool Lagging",
        key + "info.plumbing.slag_wool_lagging": LAGGING_INFO,
        key + "info.fluids.thermal_oil": "A heat carrying oil. Mixed from Base Oil or Plant Oil. Used by: Thermal Oil "
                                         "Heater.",
        key + "info.fluids.hot_thermal_oil": "Made by: Thermal Oil Heater over heated. Used by: Heat Jacket.",
        key + "info.fluids.scalding_thermal_oil": "Made by: Thermal Oil Heater over superheated. Used by: Heat Jacket.",
        key + "heat_loop.heating": "Heating",
        key + "heat_loop.cold_below": "No heat below",
        key + "heat_loop.giving": "Giving heat",
        key + "heat_loop.idle": "Idle",
        key + "heat_loop.lagged": "Lagged",
        key + "heat_loop.oil": "Thermal oil: %s mB",
        key + "display_source.heat_meter": "Heat Meter",
    }
    for name, (title, _) in FLUIDS.items():
        out["fluid_type.%s.%s" % (MOD, name)] = title
        out["item.%s.%s_bucket" % (MOD, name)] = title + " Bucket"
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
    models()
    states_and_loot()
    recipes()
    c1.ADVANCEMENTS = ADVANCEMENTS
    c1.advancements()
    lang()
    print("fluid and industry chat 3 done")


if __name__ == "__main__":
    main()

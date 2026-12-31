#!/usr/bin/env python3
"""Fluid and Industry chat 2 (Bronze foundry and water): textures, models, blockstates, item models, loot, crafting
recipes, lang, advancements and tags of the Tide Mill, Bucket Dredges, Tuned Alarm Bell and foundry parts. The three
casting machines are written by tools/industry4/gen_industry4.py and Fountain Works by
tools/multiblocks/gen_multiblocks.py. Never hand-edit what these write.

Usage (from the repo root): python3 tools/fluidindustry/gen_chat2.py
The numbers in the lang text are copied by hand from fluidindustry/foundry/*.java.
"""

import random

from PIL import Image

import gen_chat1 as c1  # also sets up sys.path for genlib and workshop_common
import genlib as g
import workshop_common as wc

MOD = g.MOD
P = "block/fluid_industry/"


def item_art(name, colour, inside, seed):
    """A 16x16 ring-like part: an outer disc of `colour` with the pixels where inside(dx, dy) cut out."""
    rng = random.Random(seed)
    img = Image.new("RGBA", (16, 16), (0, 0, 0, 0))
    for y in range(16):
        for x in range(16):
            dx, dy = x - 7.5, y - 7.5
            keep = inside(dx, dy)
            if keep:
                shade = int(-(dx + dy) * 4) + rng.randint(-7, 7)
                img.putpixel((x, y), tuple(max(0, min(255, c + shade)) for c in colour) + (255,))
    wc.save_texture("item/fluid_industry/" + name, img)
    g.write_json(g.ASSETS / "models/item" / (name + ".json"), {
        "parent": "minecraft:item/generated", "textures": {"layer0": "%s:item/fluid_industry/%s" % (MOD, name)}})


def parts():
    bronze = (176, 112, 54)
    item_art("wax_mould", (196, 152, 108), lambda x, y: max(abs(x), abs(y)) < 6.5 and x * x + y * y > 9, 11)
    item_art("cast_bronze_fitting", bronze, lambda x, y: (abs(x) < 3 or abs(y) < 3) and max(abs(x), abs(y)) < 7, 12)
    item_art("bronze_ring", bronze, lambda x, y: 14 < x * x + y * y < 40, 13)
    item_art("bronze_sleeve", bronze, lambda x, y: abs(x) < 5 and abs(y) < 7 and not (abs(x) < 2 and y < -3), 14)


def models():
    for metal, seed, colour in (("bronze", 1, (176, 112, 54)), ("bronze_dark", 2, (112, 82, 62))):
        wc.save_texture(P + metal, c1.plate(colour, seed))
    # Tide Mill: a paddle case around the through shaft (north to south).
    el = [c1.box((0, 0, 0), (16, 3, 16), "bronze"), c1.box((0, 13, 0), (16, 16, 16), "bronze")]
    for x in (0, 13):
        el += [c1.box((x, 3, 0), (x + 3, 13, 3), "bronze_dark"), c1.box((x, 3, 13), (x + 3, 13, 16), "bronze_dark")]
    el += [c1.box((1, 4, 6), (3, 12, 10), "warning"), c1.box((13, 4, 6), (15, 12, 10), "warning")]
    c1.model("tide_mill", ["bronze", "bronze_dark", "warning"], el)
    for name, metal in (("bucket_dredge", "bronze"), ("compressed_bucket_dredge", "bronze_dark")):
        el = [c1.box((0, 11, 0), (16, 16, 3), metal), c1.box((0, 11, 13), (16, 16, 16), metal),
              c1.box((0, 11, 3), (3, 16, 13), metal), c1.box((13, 11, 3), (16, 16, 13), metal)]
        for x in (0, 13):
            for z in (0, 13):
                el.append(c1.box((x, 3, z), (x + 3, 11, z + 3), metal))
        for x in (2, 10):
            el.append(c1.box((x, 0, 5), (x + 4, 6, 11), "silt"))
        c1.model(name, [metal, "silt"], el)
    c1.model("tuned_alarm_bell", ["bronze", "bronze_dark"], [
        c1.box((2, 14, 7), (14, 16, 9), "bronze_dark"), c1.box((7, 12, 7), (9, 14, 9), "bronze_dark"),
        c1.box((5, 6, 5), (11, 12, 11), "bronze"), c1.box((3, 2, 3), (13, 6, 13), "bronze"),
        c1.box((7, 0, 7), (9, 2, 9), "bronze_dark"),
        c1.box((2, 0, 7), (3, 14, 9), "bronze_dark"), c1.box((13, 0, 7), (14, 14, 9), "bronze_dark")])


HORIZONTAL = ["tide_mill", "bucket_dredge", "compressed_bucket_dredge"]


def states_and_loot():
    for name in HORIZONTAL + ["tuned_alarm_bell"]:
        ref = "%s:%s%s" % (MOD, P, name)
        if name in HORIZONTAL:
            variants = {"facing=" + d: dict({"model": ref}, **c1.ROTATIONS[d]) for d in ("north", "east", "south", "west")}
        else:
            variants = {"": {"model": ref}}
        g.write_json(g.ASSETS / "blockstates" / (name + ".json"), {"variants": variants})
        g.block_item(name, ref)
        g.loot(name)
    g.tag("minecraft:block/mineable/pickaxe", HORIZONTAL + ["tuned_alarm_bell"])


def recipes():
    plate, mech = "#createevenmorerecipes:gated/plates/bronze", "thermal_mechanism"
    base = "crafting/fluid_industry/"
    g.shaped(base + "tide_mill", ["BLB", "HTH", "BLB"],
             {"B": plate, "L": "bronze_sleeve", "H": "create:shaft", "T": mech}, "tide_mill")
    g.shaped(base + "bucket_dredge", ["BRB", "HTH", "KRK"],
             {"B": plate, "R": "bronze_ring", "H": "create:shaft", "T": mech, "K": "minecraft:bucket"}, "bucket_dredge")
    g.write_json(g.RECIPES / "mechanical_crafting/fluid_industry/compressed_bucket_dredge.json", {
        "type": "create:mechanical_crafting", "accept_mirrored": False, "category": "misc",
        "key": {"B": g.ing("bronze_sheet_block"), "W": g.ing("bucket_dredge"), "M": g.ing(mech)},
        "pattern": ["BMB", "BWB", "BMB"],
        "result": {"count": 1, "id": "%s:compressed_bucket_dredge" % MOD},
        "show_notification": False})


ADVANCEMENTS = [
    ("foundry", "root", ["lost_wax_bench", "centrifugal_caster"], "Lost and Found", "Make a Bronze casting machine"),
    ("bell", "foundry", ["tuned_alarm_bell"], "For Whom It Rings", "Cast a Tuned Alarm Bell"),
    ("tide_mill", "root", ["tide_mill"], "Time and Tide", "Make a Tide Mill"),
    ("dredge", "root", ["bucket_dredge", "compressed_bucket_dredge"], "Muck and Brass", "Make a Bucket Dredge"),
    ("fountain_works", "foundry", ["fountain_works_controller"], "Waterworks", "Make a Fountain Works Controller"),
]

PARTS = {"wax_mould": "Wax Mould", "cast_bronze_fitting": "Cast Bronze Fitting", "bronze_ring": "Bronze Ring",
         "bronze_sleeve": "Bronze Sleeve"}

BLOCKS = {
    "tide_mill": ("Tide Mill", "Turns with the _tide_ on an ocean or beach.", "In an ocean or beach with water below",
                  "Turns at _8 RPM_. Spring tides give twice the capacity of neap tides.",
                  "Set it with water directly below, in an ocean or beach biome. It turns its shaft at 8 RPM. Capacity "
                  "follows the moon: 512 su at full and new moon, 384 su between, 256 su at the quarter moons."),
    "bucket_dredge": ("Bucket Dredge", "Scoops _gravel_, _sand_, _clay_ and _River Silt_ from the water bed.",
                      "When powered, with water below", "Scoops every few seconds in a river, swamp, ocean or beach.",
                      "Powered along its shaft (4 su/RPM) with water below, in a river, swamp, ocean or beach biome. One "
                      "scoop every 5 s at 32 RPM: gravel 40%%, sand 35%%, clay ball 25%%, River Silt 20%%. Empty hand "
                      "takes the items."),
    "compressed_bucket_dredge": ("Compressed Bucket Dredge", "A Bucket Dredge working _twice_ as fast.",
                                 "When powered, with water below", "Scoops at _2x_ speed, using 8x the stress.",
                                 "Like the Bucket Dredge, but twice as fast at 32 su/RPM."),
    "tuned_alarm_bell": ("Tuned Alarm Bell", "A bell tuned to one of _twelve notes_.", "When used or powered",
                         "Use to raise a _semitone_ (sneak to only ring). Each redstone pulse rings it.",
                         "Right-click to raise it a semitone and ring it; sneak and right-click to ring it without "
                         "retuning. Each rising redstone signal rings it. Cast in the Bell Casting Pit."),
}


def lang():
    key = "createevenmorerecipes."
    out = {key + "tide_mill.turning": "The tide is turning it",
           key + "tide_mill.dry": "Needs ocean or beach water below",
           key + "dredge.dry": "Needs river, swamp or sea water below",
           key + "alarm_bell.note": "Note: %s"}
    for item, name in PARTS.items():
        out["item.%s.%s" % (MOD, item)] = name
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
    parts()
    models()
    states_and_loot()
    recipes()
    c1.ADVANCEMENTS = ADVANCEMENTS
    c1.advancements()
    lang()
    print("fluid and industry chat 2 done")


if __name__ == "__main__":
    main()

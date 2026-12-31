#!/usr/bin/env python3
"""Fast Travel chat 6 (personal flight): textures, models, blockstate, loot, recipes, tags, advancements and lang of the
two gliders, two jetpacks, Glider Booster and Fuelling Stand. Needs Pillow. Run from the repo root.
Numbers in the lang text come from GliderItem.Tier, JetpackItem.Tier, GliderBoosterItem and FuellingStandBlockEntity."""

import sys
from pathlib import Path

from PIL import Image, ImageDraw

sys.path.insert(0, str(Path(__file__).resolve().parents[1]))
sys.path.insert(0, str(Path(__file__).resolve().parent))
import genlib as g  # noqa: E402
from gen_travel_chat1 import advancement  # noqa: E402

GLIDERS = {"canvas_glider": [(0.0, (112, 88, 60)), (0.5, (186, 160, 118)), (1.0, (232, 214, 178))],
           "steel_glider": [(0.0, (52, 58, 70)), (0.5, (118, 128, 146)), (1.0, (196, 204, 220))]}
JETPACKS = {"jetpack": ((60, 62, 70), (138, 144, 156), (208, 214, 224)),
            "titanium_jetpack": ((34, 74, 108), (96, 154, 194), (178, 220, 244))}
LEATHER = (96, 62, 36, 255)
FLAME = (255, 168, 48, 255)


def icon_glider(ramp):
    img = Image.new("RGBA", (16, 16), (0, 0, 0, 0))
    d = ImageDraw.Draw(img)
    mid, light, dark = [c[1] + (255,) for c in (ramp[1], ramp[2], ramp[0])]
    d.polygon([(7, 2), (1, 13), (4, 12), (7, 9)], fill=mid, outline=dark)
    d.polygon([(8, 2), (14, 13), (11, 12), (8, 9)], fill=mid, outline=dark)
    d.line([(7, 3), (3, 11)], fill=light)
    d.line([(8, 3), (12, 11)], fill=light)
    d.rectangle([7, 2, 8, 9], fill=LEATHER)
    return img


def icon_jetpack(colours):
    dark, mid, light = [c + (255,) for c in colours]
    img = Image.new("RGBA", (16, 16), (0, 0, 0, 0))
    d = ImageDraw.Draw(img)
    for x in (2, 9):
        d.rectangle([x, 2, x + 4, 11], fill=mid, outline=dark)
        d.line([(x + 1, 3), (x + 1, 10)], fill=light)
        d.rectangle([x + 1, 12, x + 3, 12], fill=dark)
        d.line([(x + 2, 13), (x + 2, 15)], fill=FLAME)
    d.rectangle([7, 4, 8, 8], fill=LEATHER)
    return img


def icon_booster():
    img = Image.new("RGBA", (16, 16), (0, 0, 0, 0))
    d = ImageDraw.Draw(img)
    d.polygon([(4, 9), (10, 3), (13, 6), (7, 12)], fill=(150, 158, 170, 255), outline=(60, 62, 70, 255))
    d.line([(6, 9), (10, 5)], fill=(214, 220, 228, 255))
    d.polygon([(4, 9), (7, 12), (2, 14)], fill=FLAME, outline=(196, 72, 32, 255))
    d.rectangle([11, 2, 13, 4], fill=(196, 112, 60, 255))
    return img


def armor_layer(colours):
    """The chest of a 64x32 armor sheet: straps on the front, two tanks on the back (body UV at 16,16)."""
    dark, mid, light = [c + (255,) for c in colours]
    img = Image.new("RGBA", (64, 32), (0, 0, 0, 0))
    d = ImageDraw.Draw(img)
    for x in (21, 26):  # front straps
        d.rectangle([x, 20, x + 1, 30], fill=LEATHER)
    d.rectangle([21, 26, 27, 27], fill=LEATHER)
    for x in (33, 37):  # back tanks, x 32..39
        d.rectangle([x, 21, x + 2, 29], fill=mid, outline=dark)
        d.line([(x + 1, 22), (x + 1, 28)], fill=light)
        d.point((x + 1, 30), FLAME)
    d.rectangle([36, 23, 36, 25], fill=LEATHER)
    return img


def textures():
    elytra = g.minecraft_texture("entity/elytra")
    for name, ramp in GLIDERS.items():
        g.save_texture("entity/" + name, g.recolour(elytra, ramp))
        g.save_texture("item/" + name, icon_glider(ramp))
    for name, colours in JETPACKS.items():
        g.save_texture("item/" + name, icon_jetpack(colours))
        g.save_texture("models/armor/%s_layer_1" % name, armor_layer(colours))
        g.save_texture("models/armor/%s_layer_2" % name, Image.new("RGBA", (64, 32), (0, 0, 0, 0)))
    g.save_texture("item/glider_booster", icon_booster())
    body = Image.new("RGBA", (16, 16), (92, 98, 108, 255))
    d = ImageDraw.Draw(body)
    d.rectangle([0, 0, 15, 15], outline=(48, 52, 60, 255))
    d.rectangle([3, 3, 12, 7], fill=(224, 160, 32, 255), outline=(110, 74, 12, 255))
    for x in (2, 13):
        for y in (11, 13):
            d.point((x, y), (188, 194, 204, 255))
    g.save_texture("block/fuelling_stand", body)


def cuboid(lo, hi):
    return {"from": lo, "to": hi, "faces": {d: {"texture": "#side"}
                                             for d in ("north", "south", "east", "west", "up", "down")}}


def models():
    for name in list(GLIDERS) + list(JETPACKS) + ["glider_booster"]:
        g.flat_item(name)
    g.write_json(g.ASSETS / "models/block/fuelling_stand.json", {
        "parent": "minecraft:block/block",
        "textures": {"side": "%s:block/fuelling_stand" % g.MOD, "particle": "%s:block/fuelling_stand" % g.MOD},
        "elements": [cuboid([3, 0, 3], [13, 2, 13]), cuboid([5, 2, 5], [11, 14, 11]), cuboid([11, 9, 7], [14, 11, 9])]})
    g.write_json(g.ASSETS / "blockstates/fuelling_stand.json",
                 {"variants": {"": {"model": "%s:block/fuelling_stand" % g.MOD}}})
    g.block_item("fuelling_stand", "%s:block/fuelling_stand" % g.MOD)
    g.loot("fuelling_stand")


def recipes():
    base = "crafting/travel/"
    steel = "#%s:gated/plates/steel" % g.MOD
    titanium = "#%s:gated/plates/titanium" % g.MOD
    g.shaped(base + "canvas_glider", ["SAS", "LWL", "L L"],
             {"S": "#c:rods/wooden", "A": "andesite_mechanism", "L": "minecraft:leather", "W": "#minecraft:wool"},
             "canvas_glider")
    g.shaped(base + "steel_glider", ["PMP", "PGP", "P P"],
             {"P": steel, "M": "create:precision_mechanism", "G": "canvas_glider"}, "steel_glider")
    g.shaped(base + "jetpack", ["PCP", "TLT", "P P"],
             {"P": steel, "C": "combustion_mechanism", "T": "create:fluid_tank", "L": "minecraft:leather"}, "jetpack")
    g.shaped(base + "titanium_jetpack", ["PCP", "PJP", "PMP"],
             {"P": titanium, "C": "combustion_mechanism", "J": "jetpack", "M": "thermal_mechanism"}, "titanium_jetpack")
    g.shapeless(base + "glider_booster", ["fire_mechanism", "create:fluid_tank", "#c:plates/iron"], "glider_booster")
    g.shapeless(base + "fuelling_stand",
                ["andesite_mechanism", "create:andesite_casing", "create:fluid_tank", "#c:plates/iron"], "fuelling_stand")


def tags():
    g.tag("minecraft:block/mineable/pickaxe", ["fuelling_stand"])
    jet = []
    for fuel in ("jet_fuel", "bio_jet_fuel", "rocket_kerosene"):
        jet += [fuel, "flowing_" + fuel]
    g.own_tag("fluid/jet_grade_fuels", jet)


def lang():
    text = "createevenmorerecipes.flight."
    entries = {
        text + "not_gliding": "Use it while gliding.",
        text + "no_fuel": "Out of fuel.",
        text + "moved": "Moved %s mB of %s",
        text + "nothing_moved": "Nothing to move: the tank is empty or full, or holds another fuel.",
        text + "hud": "Jetpack fuel: %s%%",
    }
    fuels = ("Burns any liquid fuel a Jerrycan holds; Jet Fuel, Bio Jet Fuel and Rocket Kerosene burn half as fast. "
             "Fill it at a Fuelling Stand or a Spout.")
    items = {
        "canvas_glider": ("Canvas Glider", "Simple wings for gliding.", ("Jump in mid-air", "Spread the wings."),
            "Wear it in the chest slot and press jump while falling. Glides like an Elytra, but slower, with more drag. "
            "240 seconds of flight; repair with Leather. Fireworks and the Glider Booster boost it."),
        "steel_glider": ("Steel Glider", "Fast, sturdy wings.", ("Jump in mid-air", "Spread the wings."),
            "Wear it in the chest slot and press jump while falling. Flies as well as an Elytra, for 900 seconds; repair "
            "with Steel Plates. Fireworks and the Glider Booster boost it."),
        "jetpack": ("Jetpack", "Burns fuel to fly.", ("Hold jump in the air", "Climb."),
            "Wear it in the chest slot, jump and keep holding jump to climb. 2,000 mB: about 50 seconds of thrust. "
            "Steer with the movement keys. " + fuels),
        "titanium_jetpack": ("Titanium Jetpack", "A bigger, faster jetpack that hovers.", ("Sneak in the air", "Hover."),
            "Hold jump to climb faster and fly faster than with the Jetpack; sneak to hover, which lets you land gently. "
            "6,000 mB: about 150 seconds of thrust. " + fuels),
        "glider_booster": ("Glider Booster", "A burst of speed while gliding.", ("R-Click while gliding", "Boost forward."),
            "Hold it and R-Click while gliding for a burst the way you look. 1,000 mB, 100 mB a boost (50 with jet grade "
            "fuel). " + fuels),
    }
    for item, (name, summary, pair, info) in items.items():
        key = "item.%s.%s" % (g.MOD, item)
        entries[key] = name
        entries.update(g.tooltip(key, summary, pair))
        entries["createevenmorerecipes.info.travel." + item] = info
    key = "block.%s.fuelling_stand" % g.MOD
    entries[key] = "Fuelling Stand"
    entries.update(g.tooltip(key, "Fills jetpacks with fuel.", ("R-Click", "Fill the held or worn tank.")))
    entries["createevenmorerecipes.info.travel.fuelling_stand"] = (
        "An 8,000 mB fuel tank that pipes fill. R-Click it with a Jetpack or Glider Booster to fill it, sneak-click to "
        "give the fuel back, or R-Click with an empty hand to top up the jetpack you wear. Buckets and Jerrycans pour in.")
    for adv, title, desc in (("gliders", "Take Wing", "Make a Canvas Glider"),
                             ("jetpacks", "Rocketeer", "Make a Jetpack")):
        entries["advancements.%s.kinetic.%s.title" % (g.MOD, adv)] = title
        entries["advancements.%s.kinetic.%s.description" % (g.MOD, adv)] = desc
    g.lang(entries)


def main():
    textures()
    models()
    recipes()
    tags()
    advancement("gliders", "launchers", "canvas_glider", ["canvas_glider"])
    advancement("jetpacks", "gliders", "jetpack", ["jetpack"])
    lang()
    print("Wrote the Fast Travel chat 6 assets and data.")


if __name__ == "__main__":
    main()

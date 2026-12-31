#!/usr/bin/env python3
"""Fast Travel chat 4 (minecart lines): textures (vanilla rails recoloured), models, blockstates, loot, recipes, tags,
advancements and lang of the six rails. Needs Pillow and the client jar. Run from the repo root."""

import sys
from pathlib import Path

sys.path.insert(0, str(Path(__file__).resolve().parents[1]))
sys.path.insert(0, str(Path(__file__).resolve().parent))
import genlib as g  # noqa: E402
from gen_travel_chat1 import advancement  # noqa: E402

# id -> (vanilla rail, dark, light)
RAILS = {
    "steel_speed_rail": ("powered_rail", (44, 48, 58), (168, 180, 196)),
    "titanium_express_rail": ("powered_rail", (70, 66, 86), (222, 214, 236)),
    "timed_station_rail": ("detector_rail", (60, 40, 22), (226, 180, 104)),
    "brake_rail": ("detector_rail", (64, 22, 22), (214, 112, 96)),
    "cart_dispenser_rail": ("activator_rail", (24, 56, 34), (128, 200, 132)),
    "cart_catcher_rail": ("activator_rail", (22, 40, 70), (110, 164, 224)),
}
MODELS = {"": "minecraft:block/rail_flat", "_raised_ne": "minecraft:block/template_rail_raised_ne",
          "_raised_sw": "minecraft:block/template_rail_raised_sw"}
# The vanilla powered rail blockstate, one entry per straight shape.
SHAPES = {"north_south": ("", 0), "east_west": ("", 90), "ascending_north": ("_raised_ne", 0),
          "ascending_east": ("_raised_ne", 90), "ascending_south": ("_raised_sw", 0),
          "ascending_west": ("_raised_sw", 90)}


def lg(name):
    return "%s:block/%s" % (g.MOD, name)


def assets():
    for name, (vanilla, dark, light) in RAILS.items():
        for on in ("", "_on"):
            g.save_texture("block/" + name + on,
                           g.recolour(g.minecraft_texture("block/" + vanilla + on), [(0.0, dark), (1.0, light)]))
            for suffix, parent in MODELS.items():
                g.write_json(g.ASSETS / ("models/block/%s%s%s.json" % (name, on, suffix)),
                             {"parent": parent, "render_type": "minecraft:cutout", "textures": {"rail": lg(name + on)}})
        variants = {}
        for powered, on in (("false", ""), ("true", "_on")):
            for shape, (suffix, y) in SHAPES.items():
                variant = {"model": lg(name + on + suffix)}
                if y:
                    variant["y"] = y
                variants["powered=%s,shape=%s" % (powered, shape)] = variant
        g.write_json(g.ASSETS / ("blockstates/%s.json" % name), {"variants": variants})
        g.flat_item(name, lg(name))
        g.loot(name)


def recipes():
    base = "crafting/travel/"
    steel = "#%s:gated/ingots/steel" % g.MOD
    titanium = "#%s:gated/ingots/titanium" % g.MOD
    powered, redstone = "minecraft:powered_rail", "minecraft:redstone"
    g.shaped(base + "steel_speed_rail", ["S S", "STS", "SRS"],
             {"S": steel, "T": "minecraft:stick", "R": redstone}, "steel_speed_rail", 6)
    g.shaped(base + "titanium_express_rail", ["S S", "SMS", "SRS"],
             {"S": titanium, "M": "thermal_mechanism", "R": redstone}, "titanium_express_rail", 8)
    g.shaped(base + "brake_rail", ["I I", "IBI", "I I"],
             {"I": "#c:ingots/iron", "B": "minecraft:slime_ball"}, "brake_rail", 6)
    g.shapeless(base + "timed_station_rail", [powered, "minecraft:clock"], "timed_station_rail")
    g.shapeless(base + "cart_dispenser_rail", [powered, "minecraft:dispenser"], "cart_dispenser_rail")
    g.shapeless(base + "cart_catcher_rail", [powered, "minecraft:hopper"], "cart_catcher_rail")


def lang():
    names = {"steel_speed_rail": "Steel Speed Rail", "titanium_express_rail": "Titanium Express Rail",
             "timed_station_rail": "Timed Station Rail", "brake_rail": "Brake Rail",
             "cart_dispenser_rail": "Cart Dispenser Rail", "cart_catcher_rail": "Cart Catcher Rail"}
    info = {
        "steel_speed_rail": "A Powered Rail that lets carts reach 16 blocks a second (a plain rail stops at 8) and pushes "
                            "harder. Unpowered it brakes. The speed lasts only while the cart is on it, so lay them in a row.",
        "titanium_express_rail": "The fastest rail: 24 blocks a second with a strong push. Unpowered it brakes.",
        "timed_station_rail": "Holds a cart with a rider, then sends it on the way it came. R-Click to set the wait: 2, 5, "
                              "10 or 20 seconds. Empty carts pass, and so does everything while it has a redstone signal.",
        "brake_rail": "Slows every cart to 3 blocks a second without stopping it. A redstone signal switches it off.",
        "cart_dispenser_rail": "On a redstone pulse takes a vanilla minecart from an inventory beside or below it and puts "
                               "it on the rail, if no cart is there.",
        "cart_catcher_rail": "Takes carts off the track into an inventory beside or below it and sets the rider down. A cart "
                             "that carries items, or has no room to go, waits on the rail. A redstone signal lets carts pass.",
    }
    entries = {"createevenmorerecipes.rail.station_delay": "Station wait: %s s"}
    for rail, name in names.items():
        entries["block.%s.%s" % (g.MOD, rail)] = name
        entries["createevenmorerecipes.info.travel." + rail] = info[rail]
    for rail, summary, pair in (
            ("steel_speed_rail", "Faster Powered Rail.", ("When powered", "16 blocks a second.")),
            ("titanium_express_rail", "Fastest Powered Rail.", ("When powered", "24 blocks a second.")),
            ("timed_station_rail", "Stops riders for a while.", ("R-Click", "Change the wait.")),
            ("brake_rail", "Slows carts.", ("When powered", "Lets carts pass.")),
            ("cart_dispenser_rail", "Puts a cart on the track.", ("Redstone pulse", "Takes one from a chest.")),
            ("cart_catcher_rail", "Takes carts off the track.", ("When powered", "Lets carts pass."))):
        entries.update(g.tooltip("block.%s.%s" % (g.MOD, rail), summary, pair))
    for adv, title, text in (("speed_rails", "Full Steam", "Make a Steel Speed Rail"),
                             ("express_rails", "Express Line", "Make a Titanium Express Rail")):
        entries["advancements.%s.kinetic.%s.title" % (g.MOD, adv)] = title
        entries["advancements.%s.kinetic.%s.description" % (g.MOD, adv)] = text
    g.lang(entries)


def main():
    assets()
    recipes()
    g.tag("minecraft:block/rails", list(RAILS))
    g.tag("minecraft:block/mineable/pickaxe", list(RAILS))
    advancement("speed_rails", "ropeways", "steel_speed_rail", ["steel_speed_rail"])
    advancement("express_rails", "speed_rails", "titanium_express_rail", ["titanium_express_rail"])
    lang()
    print("Wrote the Fast Travel chat 4 assets and data.")


if __name__ == "__main__":
    main()

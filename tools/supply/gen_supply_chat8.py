#!/usr/bin/env python3
"""Generates Supply Chain chat 8's assets and data (never hand-edit them): Intermodal Terminal, Trolley Delivery Dock and Hatch Feed
Station (textures, models, blockstates, recipes, loot, lang, advancement). The two rail stations reuse the Addressed Station's model
shapes with their own colours. The Tracking Checkpoint is a line in tools/tables/trolleys_table.py, the rail freight contracts are in
tools/tables/contracts_table.py. Run it after the trolley generators.

Usage (from the repo root, needs Pillow and Create's jar in the Gradle cache):

    python3 tools/supply/gen_supply_chat8.py
"""

import json

import gen_supply_chat6 as c6
from PIL import Image

g, rect = c6.g, c6.rect
STATIONS = {"trolley_delivery_dock": [(0.0, (60, 30, 8)), (0.5, (196, 110, 36)), (1.0, (250, 196, 110))],
            "hatch_feed_station": [(0.0, (12, 36, 60)), (0.5, (52, 132, 180)), (1.0, (170, 224, 244))]}
ALL = list(STATIONS) + ["intermodal_terminal"]


def station(name, ramp):
    """A copy of the Addressed Station's blockstate and models, its own textures recoloured."""
    models = g.ASSETS / "models/block/trolley"
    textures = g.ASSETS / "textures/block/trolley"
    swaps = {}
    for png in sorted(textures.glob("addressed_[hlu]*.png")):
        part = png.stem[len("addressed_"):]
        g.save_texture("block/%s/%s" % (name, part), g.recolour(Image.open(png).convert("RGBA"), ramp))
        swaps["%s:block/trolley/%s" % (g.MOD, png.stem)] = "%s:block/%s/%s" % (g.MOD, name, part)
    for source in sorted(models.glob("addressed_*.json")):
        if source.stem.startswith("addressed_fluid"):
            continue
        model = json.loads(source.read_text())
        model["textures"] = {k: swaps.get(v, v) for k, v in model.get("textures", {}).items()}
        g.write_model("block/%s/%s" % (name, source.stem[len("addressed_"):]), model)
    for kind, target in (("blockstates", "blockstates/%s.json" % name), ("models/item", "models/item/%s.json" % name)):
        text = (g.ASSETS / kind / "addressed_station.json").read_text()
        (g.ASSETS / target).write_text(text.replace("block/trolley/addressed_", "block/%s/" % name))


def terminal():
    casing = g.create_texture("block/copper_casing")
    g.save_texture("block/intermodal_terminal/body", g.recolour(casing, c6.DARK))
    face = g.recolour(casing, c6.DARK)
    px = face.load()
    for x, colour in ((1, (188, 70, 50, 255)), (6, (60, 110, 170, 255)), (11, (96, 150, 80, 255))):
        rect(px, x, 3, x + 4, 9, colour)
        for y in (4, 6):
            rect(px, x, y, x + 4, y + 1, (20, 20, 24, 255))
    rect(px, 1, 11, 15, 12, (170, 176, 184, 255))
    for x in (3, 11):
        rect(px, x, 12, x + 2, 14, (240, 200, 70, 255))
    g.save_texture("block/intermodal_terminal/front", face)
    faces = {f: "#body" for f in ("east", "south", "west", "up", "down")}
    c6.cabinet("intermodal_terminal", [g.box((0, 0, 0), (16, 16, 16), dict(faces, north="#front"))])


def data():
    for name, ingredients in (
            ("intermodal_terminal", ["delivery_dock", "create:railway_casing", "create:portable_storage_interface",
                                     "create:precision_mechanism", "logistics_mechanism"]),
            ("trolley_delivery_dock", ["delivery_dock", "loading_station", "logistics_mechanism"]),
            ("hatch_feed_station", ["addressed_station", "create:chute", "logistics_mechanism"])):
        g.shapeless("crafting/supply/%s" % name, ingredients, name)
        g.loot(name)
    g.tag("minecraft:block/mineable/pickaxe", ALL)


def lang():
    names = {"intermodal_terminal": ("Intermodal Terminal", "Fills four contracts at once, rail freight included",
                                     "A dock for four contract clipboards, and the only one that takes rail freight. It works "
                                     "on a 3x3 floor of Industrial Iron Blocks. Fill it from a train through a Portable Storage "
                                     "Interface, or with funnels, chutes, pipes and trolleys."),
             "trolley_delivery_dock": ("Trolley Delivery Dock", "Trolleys unload straight into a contract",
                                       "A rail stop holding its own contract clipboard. Item trolleys and tankers unload what "
                                       "the contract still wants and ride on."),
             "hatch_feed_station": ("Hatch Feed Station", "Trolleys feed a multiblock's supply hatch",
                                    "Place it against a Supply Hatch: trolleys carrying that hatch's address unload into it. "
                                    "No filter needed.")}
    entries = {"%s.contract.tag.freight" % g.MOD: "[Rail freight]",
               "%s.contract.needs_terminal" % g.MOD: "Rail freight needs an Intermodal Terminal",
               "%s.contract.terminal_unformed" % g.MOD: "Needs a 3x3 floor of Industrial Iron Blocks"}
    for name, (title, summary, info) in names.items():
        entries["block.%s.%s" % (g.MOD, name)] = title
        entries.update(g.tooltip("block.%s.%s" % (g.MOD, name), summary))
        entries.update(g.info(name, info))
    entries.update(g.advancement("kinetic/rail_freight", "intermodal_terminal", "kinetic/freight_contracts",
                                 "End of the Line", "Craft an Intermodal Terminal"))
    g.lang(entries)


if __name__ == "__main__":
    for name, ramp in STATIONS.items():
        station(name, ramp)
    terminal()
    data()
    lang()

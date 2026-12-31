#!/usr/bin/env python3
"""Generates Supply Chain chat 9's assets and data (never hand-edit them): the Compressed Fluid Stock Link, Dispensing Tap and
Delivery Dock and the Steel and Titanium Freight Office (recoloured copies of the plain models, recipes, loot, lang, advancement).
The decor is lines in tools/decor/gen_decor.py. Run it after gen_supply_chat1.py and gen_supply_chat6.py.

Usage (from the repo root, needs Pillow and Create's jar in the Gradle cache):

    python3 tools/supply/gen_supply_chat9.py
"""

import json

import gen_supply_chat6 as c6
from PIL import Image

g = c6.g
COMPRESSED = [(0.0, (24, 10, 36)), (0.5, (120, 70, 150)), (1.0, (222, 180, 240))]
STEEL = [(0.0, (20, 24, 30)), (0.5, (96, 108, 124)), (1.0, (200, 212, 226))]
TITANIUM = [(0.0, (40, 40, 48)), (0.5, (164, 168, 182)), (1.0, (244, 246, 252))]
# new block: (copied block, colours)
COPIES = {"compressed_fluid_stock_link": ("fluid_stock_link", COMPRESSED),
          "compressed_dispensing_tap": ("dispensing_tap", COMPRESSED),
          "compressed_delivery_dock": ("delivery_dock", COMPRESSED),
          "steel_freight_office": ("freight_office", STEEL),
          "titanium_freight_office": ("freight_office", TITANIUM)}


def recoloured(texture, name, ramp):
    """Recolours one of our block textures into the new block's folder and returns its id."""
    path = texture.split(":", 1)[1]
    part = path.split("/")[-1]
    source = g.ASSETS / ("textures/%s.png" % path)
    g.save_texture("block/%s/%s" % (name, part), g.recolour(Image.open(source).convert("RGBA"), ramp))
    return "%s:block/%s/%s" % (g.MOD, name, part)


def copy(name, base, ramp):
    """The plain block's blockstate and every model of ours it uses, with their textures recoloured."""
    seen = {}

    def model(ref):
        if not ref.startswith(g.MOD + ":"):
            return ref
        if ref in seen:
            return seen[ref]
        path = ref.split(":", 1)[1]
        source = g.ASSETS / ("models/%s.json" % path)
        if not source.exists():
            return ref
        tail = path[len("block/"):].replace(base, "").strip("/_") or "block"
        target = "block/%s/%s" % (name, tail.replace("/", "_"))
        seen[ref] = "%s:%s" % (g.MOD, target)
        data = json.loads(source.read_text())
        if "parent" in data:
            data["parent"] = model(data["parent"])
        if "textures" in data:
            data["textures"] = {k: recoloured(v, name, ramp) if v.startswith(g.MOD + ":") else v
                                for k, v in data["textures"].items()}
        g.write_model(target, data)
        return seen[ref]

    def walk(node):
        if isinstance(node, dict):
            return {k: model(v) if k in ("model", "parent") and isinstance(v, str) else walk(v) for k, v in node.items()}
        return [walk(v) for v in node] if isinstance(node, list) else node

    for kind in ("blockstates/%s.json", "models/item/%s.json"):
        data = walk(json.loads((g.ASSETS / (kind % base)).read_text()))
        g.write_json(g.ASSETS / (kind % name), data)


def data():
    steel = "#%s:gated/plates/steel" % g.MOD
    titanium = "#%s:gated/plates/titanium" % g.MOD
    for name, ingredients in (
            ("compressed_fluid_stock_link", ["fluid_stock_link", "fluid_stock_link", "thermal_mechanism"]),
            ("compressed_dispensing_tap", ["dispensing_tap", "dispensing_tap", "thermal_mechanism"]),
            ("compressed_delivery_dock", ["delivery_dock", "delivery_dock", "thermal_mechanism"]),
            ("steel_freight_office", ["freight_office", steel, steel, "logistics_mechanism"]),
            ("titanium_freight_office", ["steel_freight_office", titanium, titanium, "logistics_mechanism"])):
        g.shapeless("crafting/supply/%s" % name, ingredients, name)
        g.loot(name)
    g.tag("minecraft:block/mineable/pickaxe", list(COPIES))


def lang():
    blocks = {
        "compressed_fluid_stock_link": ("Compressed Fluid Stock Link", "Its tank is used before the others",
                                        "A Fluid Stock Link that ranks first: orders draw from its tank before plain links."),
        "compressed_dispensing_tap": ("Compressed Dispensing Tap", "Fills a whole stack of containers",
                                      "Fills every container of the held stack in one click, while the network has enough."),
        "compressed_delivery_dock": ("Compressed Delivery Dock", "Fills three contracts at once",
                                     "A Delivery Dock that holds three contract clipboards."),
        "steel_freight_office": ("Steel Freight Office", "More offers, more contracts, better pay",
                                 "Shows 6 offers, lets you hold one more contract and pays 15%% more vouchers."),
        "titanium_freight_office": ("Titanium Freight Office", "The most offers, contracts and pay",
                                    "Shows 8 offers, lets you hold two more contracts and pays 30%% more vouchers."),
    }
    entries = {}
    for name, (title, summary, info) in blocks.items():
        entries["block.%s.%s" % (g.MOD, name)] = title
        entries.update(g.tooltip("block.%s.%s" % (g.MOD, name), summary))
        entries.update(g.info(name, info))
    entries.update(g.advancement("kinetic/freight_upgrade", "steel_freight_office", "kinetic/freight_contracts",
                                 "Head Office", "Craft a Steel Freight Office"))
    g.lang(entries)


if __name__ == "__main__":
    for name, (base, ramp) in COPIES.items():
        copy(name, base, ramp)
    data()
    lang()

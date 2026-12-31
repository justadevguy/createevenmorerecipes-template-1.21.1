#!/usr/bin/env python3
"""Trolley Expansion chat 1 (kinds + upgrades): textures, item models, recipes and the `trolley_upgrades` / `hyper_freight`
advancements of the Cryosteel and Hyper Trolleys and the Trolley Bearing, Rack and Lock (never hand-edit them;
guide/systems/trolley.md "Trolley Expansion chat 1").

Usage (from the repo root, needs Pillow):

    python3 tools/trolley/gen_trolley_x1.py

Reuses the chat 1 helpers (`gen_trolley_chat1.py`) and the trolley body shape of chat 3. Writes `textures/item/trolley/*.png`,
`models/item/<id>.json`, `recipe/crafting/trolley/<id>.json` and `advancement/kinetic/{trolley_upgrades,hyper_freight}.json`.
Deterministic: a rerun leaves `git status` clean. Lang keys are not written here (tools/lang_add.py once, then hand-edited).
"""

import sys
from pathlib import Path

from PIL import Image

HERE = Path(__file__).resolve().parent
sys.path.insert(0, str(HERE))
from gen_trolley_chat1 import (  # noqa: E402
    ASSETS, DATA, I, TEX_ITEM, box, item, lg, paint_band, panel, save, tag, write_json)


def plates(metal):
    return tag("createevenmorerecipes:gated/plates/" + metal)


def icon(rows, palette):
    """A 16x16 item icon from 16 strings (a palette letter per pixel, space = clear)."""
    img = Image.new("RGBA", (16, 16), (0, 0, 0, 0))
    px = img.load()
    for y, row in enumerate(rows):
        for x, ch in enumerate(row):
            if ch != " ":
                px[x, y] = palette[ch] + (255,)
    return img


BEARING = [
    "                ",
    "     oooooo     ",
    "    oOOOOOOo    ",
    "   oOddddddOo   ",
    "  oOdLLLLLLdOo  ",
    "  oOdLsssssLdOo ",
    " oOdLs    sLdOo ",
    " oOdLs  ss sLdOo",
    " oOdLs  ss sLdOo",
    " oOdLs    sLdOo ",
    "  oOdLsssssLdOo ",
    "  oOdLLLLLLdOo  ",
    "   oOddddddOo   ",
    "    oOOOOOOo    ",
    "     oooooo     ",
    "                ",
]
RACK = [
    "                ",
    " iiiiiiiiiiiiii ",
    " iggggggggggggi ",
    " ig  gg  gg  gi ",
    " ig  gg  gg  gi ",
    " iggggggggggggi ",
    " iiiiiiiiiiiiii ",
    " iggggggggggggi ",
    " ig  gg  gg  gi ",
    " ig  gg  gg  gi ",
    " iggggggggggggi ",
    " iiiiiiiiiiiiii ",
    "  i          i  ",
    "  i          i  ",
    "  i          i  ",
    "                ",
]
LOCK = [
    "                ",
    "      kkkk      ",
    "     kssssk     ",
    "    ks    sk    ",
    "    ks    sk    ",
    "    ks    sk    ",
    "  kkkkkkkkkkkk  ",
    "  kbbbbbbbbbbk  ",
    "  kbbbbyybbbbk  ",
    "  kbbbyyyybbbk  ",
    "  kbbbbyybbbbk  ",
    "  kbbbbyybbbbk  ",
    "  kbbbbbbbbbbk  ",
    "  kkkkkkkkkkkk  ",
    "                ",
    "                ",
]
PALETTE = {
    "o": (60, 32, 10), "O": (150, 92, 44), "d": (110, 62, 24), "L": (212, 142, 72), "s": (86, 90, 100),
    "i": (36, 42, 52), "g": (150, 160, 176), "k": (30, 34, 42), "b": (110, 118, 130), "y": (244, 212, 110),
}
BEARING_PALETTE = dict(PALETTE, s=(120, 124, 134))


def textures():
    # Cryosteel Trolley: frosted blue body; Hyper Trolley: slim dark-blue body with a white stripe.
    save(panel((60, 108, 150), (190, 232, 250), 90, border=(24, 50, 78), rivets=True, stripes=3), TEX_ITEM / "cryosteel_body.png")
    save(panel((120, 176, 214), (240, 252, 255), 91, border=(54, 96, 130), stripes=2), TEX_ITEM / "cryosteel_plate.png")
    save(panel((30, 44, 96), (110, 150, 236), 92, border=(12, 18, 50), stripes=4), TEX_ITEM / "hyper_body.png")
    save(panel((236, 244, 255), (255, 255, 255), 93, border=(120, 150, 200), stripes=2), TEX_ITEM / "hyper_plate.png")
    save(icon(BEARING, BEARING_PALETTE), TEX_ITEM / "trolley_bearing.png")
    save(icon(RACK, PALETTE), TEX_ITEM / "trolley_rack.png")
    save(icon(LOCK, PALETTE), TEX_ITEM / "trolley_lock.png")


DISPLAY = {
    "gui": {"rotation": [30, 225, 0], "translation": [0, 1, 0], "scale": [0.8, 0.8, 0.8]},
    "ground": {"rotation": [0, 0, 0], "translation": [0, 0, 0], "scale": [1, 1, 1]},
    "fixed": {"rotation": [0, 90, 0], "translation": [0, 0, 0], "scale": [0.8, 0.8, 0.8]},
    "thirdperson_righthand": {"rotation": [75, 45, 0], "translation": [0, 2.5, 0], "scale": [0.5, 0.5, 0.5]},
    "firstperson_righthand": {"rotation": [0, 45, 0], "translation": [0, 3, 0], "scale": [0.55, 0.55, 0.55]},
    "firstperson_lefthand": {"rotation": [0, 225, 0], "translation": [0, 3, 0], "scale": [0.55, 0.55, 0.55]},
}


def models():
    variants = {  # id: (texture prefix, body box (from, to))
        "cryosteel_trolley": ("cryosteel", ((1.5, 1, 2), (14.5, 10, 14))),
        "hyper_trolley": ("hyper", ((6, 4, 1.5), (10, 9, 14.5))),
    }
    for vid, (prefix, (lo, hi)) in variants.items():
        ttex = {"body": I + prefix + "_body", "plate": I + prefix + "_plate", "wheel": I + "trolley_wheel", "particle": I + prefix + "_body",
                "paint": I + "trolley_paint"}
        elements = [
            box(lo, hi, "#body"),
            paint_band(lo, hi),
            box((4.5, 9, 4), (6, 15, 12), "#plate"),
            box((10, 9, 4), (11.5, 15, 12), "#plate"),
            box((3.5, 12, 4.5), (4.5, 15, 7), "#wheel"),
            box((3.5, 12, 9), (4.5, 15, 11.5), "#wheel"),
            box((11.5, 12, 4.5), (12.5, 15, 7), "#wheel"),
            box((11.5, 12, 9), (12.5, 15, 11.5), "#wheel"),
        ]
        write_json(ASSETS / "models/item" / (vid + ".json"),
                   {"parent": "minecraft:block/block", "textures": ttex, "elements": elements, "display": DISPLAY})
    for uid in ("trolley_bearing", "trolley_rack", "trolley_lock"):
        write_json(ASSETS / "models/item" / (uid + ".json"),
                   {"parent": "minecraft:item/generated", "textures": {"layer0": I + uid}})


# Cryosteel and Hyper: Cryo Mechanism + gated Cryosteel plates, never a Cryosteel Blend. Bearing: Bronze (Thermal gate).
# Rack: Frontier (Andesite Mechanism). Lock: Frontier (Create's Precision Mechanism).
RECIPES = {
    "cryosteel_trolley": {"type": "minecraft:crafting_shaped", "category": "misc", "pattern": ["TPT", "PMP", "TPT"],
                          "key": {"T": item(lg("compressed_trolley")), "P": plates("cryosteel"), "M": item(lg("cryo_mechanism"))},
                          "result": {"count": 1, "id": lg("cryosteel_trolley")}},
    "hyper_trolley": {"type": "minecraft:crafting_shapeless", "category": "misc",
                      "ingredients": [item(lg("express_trolley")), plates("cryosteel"), plates("cryosteel"),
                                      item(lg("cryo_mechanism")), item("create:shaft")],
                      "result": {"count": 1, "id": lg("hyper_trolley")}},
    "trolley_bearing": {"type": "minecraft:crafting_shaped", "category": "misc", "pattern": [" P ", "PMP", " S "],
                        "key": {"P": plates("bronze"), "M": item(lg("thermal_mechanism")), "S": item("create:shaft")},
                        "result": {"count": 1, "id": lg("trolley_bearing")}},
    "trolley_rack": {"type": "minecraft:crafting_shaped", "category": "misc", "pattern": ["III", "AMA"],
                     "key": {"I": item("create:iron_sheet"), "A": item("create:andesite_alloy"), "M": item(lg("andesite_mechanism"))},
                     "result": {"count": 1, "id": lg("trolley_rack")}},
    "trolley_lock": {"type": "minecraft:crafting_shapeless", "category": "misc",
                     "ingredients": [item("create:precision_mechanism"), item("create:iron_sheet"), item("create:iron_sheet"),
                                     item("minecraft:tripwire_hook")],
                     "result": {"count": 1, "id": lg("trolley_lock")}},
}


def advancement(name, icon_id, items):
    write_json(DATA / "advancement/kinetic" / (name + ".json"), {
        "display": {
            "icon": {"id": lg(icon_id)},
            "title": {"translate": "advancements.createevenmorerecipes.kinetic.%s.title" % name},
            "description": {"translate": "advancements.createevenmorerecipes.kinetic.%s.description" % name},
            "frame": "task", "show_toast": True, "announce_to_chat": True, "hidden": False,
        },
        "parent": lg("kinetic/rail_tiers"),
        "criteria": {i: {"trigger": "minecraft:inventory_changed", "conditions": {"items": [{"items": lg(i)}]}} for i in items},
        "requirements": [items],
    })


def main():
    textures()
    models()
    for name, recipe in RECIPES.items():
        write_json(DATA / "recipe/crafting/trolley" / ("%s.json" % name), recipe)
    advancement("trolley_upgrades", "trolley_bearing", ["trolley_bearing", "trolley_rack", "trolley_lock"])
    advancement("hyper_freight", "hyper_trolley", ["cryosteel_trolley", "hyper_trolley"])
    print("Wrote the Trolley Expansion chat 1 assets and data.")


if __name__ == "__main__":
    main()

#!/usr/bin/env python3
"""Generates Fluid Expansion Slag Decor: Slag Glass and Slag Glass Pane (Slag Bricks live in Refinery).

Usage (from the repo root, needs Pillow): python3 tools/fluids/gen_slag_decor.py
"""

import sys
from pathlib import Path

from PIL import Image

sys.path.insert(0, str(Path(__file__).resolve().parent))
from decor_common import *  # noqa: E402,F401,F403

GLASS_EDGE = evenly("#3A2516", "#5E3B22", "#8C5932", "#C4844A")
RP = "block/fluid_expansion/slag/"
RECIPES = DATA / "recipe"


def slag_glass():
    img = Image.new("RGBA", (16, 16))
    px = img.load()
    for y in range(16):
        for x in range(16):
            border = x in (0, 15) or y in (0, 15)
            inner = x in (1, 14) or y in (1, 14)
            if border:
                r, g, b = ramp_colour(GLASS_EDGE, 0.35 + noise(x, y, 81) * 0.25)
                px[x, y] = (r, g, b, 240)
            elif inner:
                r, g, b = ramp_colour(GLASS_EDGE, 0.6 + noise(x, y, 83) * 0.2)
                px[x, y] = (r, g, b, 175)
            elif (x + y) in (6, 7, 22, 23):
                px[x, y] = (230, 178, 120, 125)
            else:
                px[x, y] = (145, 92, 46, 95)
    return img


def slag_glass_edge():
    img = Image.new("RGBA", (16, 16))
    px = img.load()
    for y in range(16):
        for x in range(16):
            if 7 <= x <= 8:
                r, g, b = ramp_colour(GLASS_EDGE, 0.45 + noise(x, y, 89) * 0.2)
                px[x, y] = (r, g, b, 225)
            else:
                px[x, y] = (0, 0, 0, 0)
    return img


def m(name):
    return "%s:block/fluid_expansion/slag/%s" % (MOD, name)


def state(bid, obj):
    write_json(ASSETS / ("blockstates/%s.json" % bid), obj)


def main():
    save_tex(slag_glass(), RP + "slag_glass.png")
    save_tex(slag_glass_edge(), RP + "slag_glass_pane_top.png")

    gt = "%s:%sslag_glass" % (MOD, RP)
    ge = "%s:%sslag_glass_pane_top" % (MOD, RP)
    write_json(ASSETS / "models/block/fluid_expansion/slag/slag_glass.json",
               {"parent": "minecraft:block/cube_all", "render_type": "minecraft:translucent", "textures": {"all": gt}})
    state("slag_glass", {"variants": {"": {"model": m("slag_glass")}}})
    item_model("slag_glass", m("slag_glass"))

    pt = {"pane": gt, "edge": ge}
    for n, parent in (("post", "template_glass_pane_post"), ("side", "template_glass_pane_side"),
                      ("side_alt", "template_glass_pane_side_alt"), ("noside", "template_glass_pane_noside"),
                      ("noside_alt", "template_glass_pane_noside_alt")):
        write_json(ASSETS / ("models/block/fluid_expansion/slag/slag_glass_pane_%s.json" % n),
                   {"parent": "minecraft:block/" + parent, "render_type": "minecraft:translucent", "textures": pt})
    state("slag_glass_pane", {"multipart": [
        {"apply": {"model": m("slag_glass_pane_post")}},
        {"when": {"north": "true"}, "apply": {"model": m("slag_glass_pane_side")}},
        {"when": {"east": "true"}, "apply": {"model": m("slag_glass_pane_side"), "y": 90}},
        {"when": {"south": "true"}, "apply": {"model": m("slag_glass_pane_side_alt")}},
        {"when": {"west": "true"}, "apply": {"model": m("slag_glass_pane_side_alt"), "y": 90}},
        {"when": {"north": "false"}, "apply": {"model": m("slag_glass_pane_noside")}},
        {"when": {"east": "false"}, "apply": {"model": m("slag_glass_pane_noside_alt")}},
        {"when": {"south": "false"}, "apply": {"model": m("slag_glass_pane_noside_alt"), "y": 90}},
        {"when": {"west": "false"}, "apply": {"model": m("slag_glass_pane_noside"), "y": 270}}]})
    write_json(ASSETS / "models/item/slag_glass_pane.json", {
        "parent": "minecraft:item/generated", "render_type": "minecraft:translucent", "textures": {"layer0": gt}})

    loot("slag_glass")
    loot("slag_glass_pane")

    shaped(RECIPES / "crafting/slag/slag_glass_pane.json", ["###", "###"], {"#": "slag_glass"}, "slag_glass_pane", 16)
    tag_append(DATA / "tags/item/fluid_expansion_items.json",
               ["%s:%s" % (MOD, i) for i in ("slag_glass", "slag_glass_pane")])
    lang({
        "slag_glass": "Slag Glass",
        "slag_glass_pane": "Slag Glass Pane",
    })


if __name__ == "__main__":
    main()

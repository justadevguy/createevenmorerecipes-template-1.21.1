#!/usr/bin/env python3
"""Generates Fluid Expansion F11c plastic decor: 16 Plastic Blocks, 16 Plastic Panels, Bakelite Tiles.

Usage (from the repo root, needs Pillow): python3 tools/fluids/gen_plastic.py

Owns (a rerun leaves git status clean):
  textures/block/fluid_expansion/plastic/<colour>_plastic_block.png, bakelite_tiles.png
  models/block/fluid_expansion/plastic/*, models/item/<id>.json, blockstates/<id>.json, loot_table/blocks/<id>.json
  recipe/crafting/plastic/, recipe/stonecutting/plastic/, tags/item/plastic_blocks.json
  mineable/pickaxe tag entries and the lang entries of the 33 blocks
"""

import sys
from pathlib import Path

from PIL import Image

sys.path.insert(0, str(Path(__file__).resolve().parent))
from decor_common import *  # noqa: E402,F401,F403
import decor_common as dc  # noqa: E402

COLOURS = {
    "white": "#F2F4F4", "orange": "#F2801A", "magenta": "#C74EBD", "light_blue": "#3AB3DA", "yellow": "#FED83D",
    "lime": "#80C71F", "pink": "#F38BAA", "gray": "#474F52", "light_gray": "#9D9D97", "cyan": "#169C9C",
    "purple": "#8932B8", "blue": "#3C44AA", "brown": "#835432", "green": "#5E7C16", "red": "#B02E26",
    "black": "#1D1D21",
}
RP = "block/fluid_expansion/plastic/"


def title(c):
    return " ".join(w.capitalize() for w in c.split("_"))


def shade(rgb, f):
    return tuple(max(0, min(255, round(c * f))) for c in rgb)


def plastic_tex(colour, rgb):
    """Glossy flat plastic: faint grain, darker bevelled border, soft diagonal sheen highlight."""
    img = Image.new("RGBA", (16, 16))
    px = img.load()
    for y in range(16):
        for x in range(16):
            f = 1.0 + (noise(x, y, 7) - 0.5) * 0.04
            edge = min(x, y, 15 - x, 15 - y)
            if edge == 0:
                f *= 0.86 if (x + y) > 15 else 0.93
            elif edge == 1:
                f *= 1.05
            c = shade(rgb, f)
            d = x + y
            if d in (5, 6) and 2 <= x <= 9 and 2 <= y <= 9:
                c = tuple(round(v + (255 - v) * 0.38) for v in c)
            elif d == 7 and 2 <= x <= 9 and 2 <= y <= 9:
                c = tuple(round(v + (255 - v) * 0.15) for v in c)
            put(px, x, y, c)
    return img


def bakelite_tex():
    ramp = evenly("#120C08", "#2A1A10", "#4A2E1C", "#6B4630")
    img = Image.new("RGBA", (16, 16))
    px = img.load()
    for y in range(16):
        for x in range(16):
            if x % 8 == 0 or y % 8 == 0:
                put(px, x, y, (10, 7, 5))
                continue
            tx, ty = x // 8, y // 8
            base = 0.25 + 0.2 * noise(tx, ty, 21)
            t = base + (noise(x, y, 23) - 0.5) * 0.08
            if (x % 8, y % 8) in ((1, 1), (2, 1), (1, 2)):
                t += 0.35
            put(px, x, y, ramp_colour(ramp, t))
    return img


def main():
    ids, names = [], {}
    pick = []
    for colour, hx in COLOURS.items():
        rgb = hexc(hx)
        blk, pnl = colour + "_plastic_block", colour + "_plastic_panel"
        save_tex(plastic_tex(colour, rgb), RP + blk + ".png")
        tex = "%s:%s%s" % (MOD, RP, blk)
        write_json(ASSETS / ("models/block/fluid_expansion/plastic/%s.json" % blk),
                   {"parent": "minecraft:block/cube_all", "textures": {"all": tex}})
        write_json(ASSETS / ("blockstates/%s.json" % blk),
                   {"variants": {"": {"model": "%s:block/fluid_expansion/plastic/%s" % (MOD, blk)}}})
        item_model(blk, "%s:block/fluid_expansion/plastic/%s" % (MOD, blk))
        loot(blk)
        # panel: base model is the plate at the bottom (facing=up), rotated like a piston
        face = {"texture": "#all"}
        write_json(ASSETS / ("models/block/fluid_expansion/plastic/%s.json" % pnl), {
            "parent": "minecraft:block/block", "textures": {"all": tex, "particle": tex},
            "elements": [{"from": [0, 0, 0], "to": [16, 2, 16],
                          "faces": {d: dict(face) for d in ("down", "up", "north", "south", "east", "west")}}]})
        pm = "%s:block/fluid_expansion/plastic/%s" % (MOD, pnl)
        write_json(ASSETS / ("blockstates/%s.json" % pnl), {"variants": {
            "facing=up": {"model": pm}, "facing=down": {"model": pm, "x": 180},
            "facing=north": {"model": pm, "x": 90}, "facing=south": {"model": pm, "x": 90, "y": 180},
            "facing=east": {"model": pm, "x": 90, "y": 90}, "facing=west": {"model": pm, "x": 90, "y": 270}}})
        item_model(pnl, pm)
        loot(pnl)
        ids += [blk, pnl]
        names[blk] = title(colour) + " Plastic Block"
        names[pnl] = title(colour) + " Plastic Panel"

        dye = "minecraft:%s_dye" % colour
        shapeless(RECIPES / ("crafting/plastic/%s.json" % blk), ["plastic_sheet"] * 4 + [dye], blk, 4)
        shaped(RECIPES / ("crafting/plastic/%s_redye.json" % blk), ["###", "#D#", "###"],
               {"#": "#%s:plastic_blocks" % MOD, "D": dye}, blk, 8)
        cutting(RECIPES / ("stonecutting/plastic/%s_from_block.json" % pnl), blk, pnl, 4)

    # Bakelite Tiles
    save_tex(bakelite_tex(), RP + "bakelite_tiles.png")
    write_json(ASSETS / "models/block/fluid_expansion/plastic/bakelite_tiles.json",
               {"parent": "minecraft:block/cube_all", "textures": {"all": "%s:%sbakelite_tiles" % (MOD, RP)}})
    write_json(ASSETS / "blockstates/bakelite_tiles.json",
               {"variants": {"": {"model": "%s:block/fluid_expansion/plastic/bakelite_tiles" % MOD}}})
    item_model("bakelite_tiles", "%s:block/fluid_expansion/plastic/bakelite_tiles" % MOD)
    loot("bakelite_tiles")
    shaped(RECIPES / "crafting/plastic/bakelite_tiles.json", ["##", "##"], {"#": "bakelite_sheet"}, "bakelite_tiles", 4)
    ids.append("bakelite_tiles")
    names["bakelite_tiles"] = "Bakelite Tiles"

    write_json(DATA / "tags/item/plastic_blocks.json", {
        "replace": False, "values": ["%s:%s_plastic_block" % (MOD, c) for c in COLOURS]})
    tag_append(MC_TAGS / "mineable/pickaxe.json", ["%s:%s" % (MOD, i) for i in ids])
    lang(names)


RECIPES = DATA / "recipe"

if __name__ == "__main__":
    main()

#!/usr/bin/env python3
"""Generates the Stamping Press assets: blockstate, loot table, models, textures, and the Die and Offcut items.

Usage (from the repo root): python3 tools/fabrication/gen_stamping_press.py     (needs Pillow)

Writes (a run leaves `git status` clean):
  blockstates/stamping_press.json, data loot_table/blocks/stamping_press.json
  models/block/stamping_press/{block,item,head}.json   Create's Mechanical Press models (child models) in gunmetal
  models/item/stamping_press.json
  blockstates/{parallel,routed}_stamping_press.json, models/block/{parallel,routed}_stamping_press/{block,item,head}.json,
  models/item/{parallel,routed}_stamping_press.json   the Parallel (red) and Routed (magenta) tiers: texture-swapping
      children of the press's models, reusing the Parallel Press's textures (textures/block/parallel_kinetics/ and
      routed_parallel_kinetics/) for the frame, and their pole for the head (the plate stays gunmetal); no new PNGs
  textures/block/stamping_press/{side,top,bottom,pole,head}.png   dark iron / gunmetal recolours of Create's press
  models/item/{plate,frame,shell,rail}_die.json and {iron,copper,gold,brass}_offcuts.json, with their textures:
      each Die is a bevelled steel block with a different engraving (plate: flat panel, frame: hollow square, shell:
      dome, rail: two rails and ties); Offcuts are a little heap of stamped-out scrap in the metal's colours.
The mineable/pickaxe tag entry, lang, recipes and advancements are hand-written (recipes: gen_fabrication_recipes.py).
The tiers' loot tables are hand-written too (the single press's is written here).
"""

import json
import sys
from pathlib import Path

sys.path.insert(0, str(Path(__file__).resolve().parent.parent / "workshop"))
from workshop_common import (ASSETS, MOD, MODELS, ROOT, create_texture, ramp_colour, recolour, save_texture,
                             write_model)

GUNMETAL = [(0.0, (12, 13, 17)), (0.4, (50, 54, 64)), (0.7, (84, 90, 102)), (1.0, (150, 158, 172))]
DIE_RAMPS = {  # a faint tint per family so the four dies read apart in a hotbar
    "plate": [(0.0, (14, 16, 22)), (0.5, (74, 84, 104)), (1.0, (196, 208, 228))],
    "frame": [(0.0, (22, 16, 14)), (0.5, (96, 82, 74)), (1.0, (214, 198, 186))],
    "shell": [(0.0, (12, 20, 18)), (0.5, (70, 96, 88)), (1.0, (186, 214, 204))],
    "rail": [(0.0, (20, 14, 22)), (0.5, (90, 76, 102)), (1.0, (206, 190, 220))],
}
OFFCUT_RAMPS = {
    "iron": [(0.0, (46, 46, 50)), (0.45, (128, 128, 134)), (1.0, (236, 236, 236))],
    "copper": [(0.0, (62, 28, 16)), (0.5, (186, 104, 66)), (1.0, (255, 196, 150))],
    "gold": [(0.0, (120, 80, 10)), (0.5, (232, 182, 32)), (1.0, (255, 250, 170))],
    "brass": [(0.0, (74, 62, 34)), (0.5, (168, 146, 86)), (1.0, (232, 218, 168))],
}
DATA = ROOT / "src/main/resources/data/createevenmorerecipes"


def write_json(path, data):
    path.parent.mkdir(parents=True, exist_ok=True)
    path.write_text(json.dumps(data, indent=2) + "\n")


# ---- Block ----------------------------------------------------------------------------------------------------------

def block_assets():
    variants = {}
    for facing, y in (("north", 0), ("east", 90), ("south", 180), ("west", 270)):
        v = {"model": "%s:block/stamping_press/block" % MOD}
        if y:
            v["y"] = y
        variants["facing=" + facing] = v
    write_json(ASSETS / "blockstates/stamping_press.json", {"variants": variants})
    tex = {"4": "%s:block/stamping_press/side" % MOD, "particle": "%s:block/stamping_press/side" % MOD,
           "mechanical_press_top": "%s:block/stamping_press/top" % MOD,
           "mechanical_press_bottom": "%s:block/stamping_press/bottom" % MOD}
    write_model("block/stamping_press/block", {"parent": "create:block/mechanical_press/block", "textures": tex})
    write_model("block/stamping_press/item", {"parent": "create:block/mechanical_press/item", "textures": {
        "8": tex["4"], "particle": tex["particle"], "mechanical_press_top": tex["mechanical_press_top"],
        "mechanical_press_bottom": tex["mechanical_press_bottom"],
        "mechanical_press_pole": "%s:block/stamping_press/pole" % MOD,
        "mechanical_press_head": "%s:block/stamping_press/head" % MOD}})
    write_model("block/stamping_press/head", {"parent": "create:block/mechanical_press/head", "textures": {
        "mechanical_press_pole": "%s:block/stamping_press/pole" % MOD,
        "mechanical_press_head": "%s:block/stamping_press/head" % MOD}})
    write_json(MODELS / "item/stamping_press.json", {"parent": "%s:block/stamping_press/item" % MOD})
    write_json(DATA / "loot_table/blocks/stamping_press.json", {
        "type": "minecraft:block",
        "pools": [{"rolls": 1.0, "bonus_rolls": 0.0,
                   "entries": [{"type": "minecraft:item", "name": "%s:stamping_press" % MOD}],
                   "conditions": [{"condition": "minecraft:survives_explosion"}]}],
        "random_sequence": "%s:blocks/stamping_press" % MOD})
    for name in ("side", "top", "bottom", "pole", "head"):
        save_texture("block/stamping_press/" + name, recolour(create_texture("block/mechanical_press_" + name), GUNMETAL))


TIERS = {  # block id -> the folder of the Parallel Press's textures in the tier's colour
    "parallel_stamping_press": "parallel_kinetics",
    "routed_stamping_press": "routed_parallel_kinetics",
}


def tier_assets():
    for block, folder in TIERS.items():
        t = lambda name: "%s:block/%s/%s" % (MOD, folder, name)
        frame = {"4": t("mechanical_press_side"), "particle": t("mechanical_press_side"),
                 "gearbox_top": t("gearbox_top"), "gearbox": t("gearbox"),
                 "mechanical_press_top": t("mechanical_press_top"), "mechanical_press_bottom": t("mechanical_press_bottom")}
        variants = {}
        for facing, y in (("north", 0), ("east", 90), ("south", 180), ("west", 270)):
            v = {"model": "%s:block/%s/block" % (MOD, block)}
            if y:
                v["y"] = y
            variants["facing=" + facing] = v
        write_json(ASSETS / ("blockstates/%s.json" % block), {"variants": variants})
        write_model("block/%s/block" % block, {"parent": "%s:block/stamping_press/block" % MOD, "textures": frame})
        item = {k: v for k, v in frame.items() if k != "4"}
        item.update({"0": t("axis"), "1": t("axis_top"), "8": t("mechanical_press_side"),
                     "mechanical_press_pole": t("mechanical_press_pole")})
        write_model("block/%s/item" % block, {"parent": "%s:block/stamping_press/item" % MOD, "textures": item})
        write_model("block/%s/head" % block, {"parent": "%s:block/stamping_press/head" % MOD,
                                              "textures": {"mechanical_press_pole": t("mechanical_press_pole")}})
        write_json(MODELS / ("item/%s.json" % block), {"parent": "%s:block/%s/item" % (MOD, block)})


# ---- Item textures (luminance maps through a ramp) --------------------------------------------------------------------

def _canvas():
    from PIL import Image
    return Image.new("RGBA", (16, 16), (0, 0, 0, 0))


def _put(px, x, y, lum):
    if 0 <= x < 16 and 0 <= y < 16:
        px[x, y] = (int(max(0.0, min(1.0, lum)) * 255), 0, 0, 255)


def _shade(img, ramp):
    from PIL import Image
    out = Image.new("RGBA", img.size)
    src, px = img.load(), out.load()
    for y in range(img.height):
        for x in range(img.width):
            r, _, _, a = src[x, y]
            px[x, y] = (0, 0, 0, 0) if a == 0 else ramp_colour(ramp, r / 255.0) + (255,)
    return out


def _die_base(px):
    """A bevelled 12x12 block (x, y 2..13) with a recessed 8x8 panel (4..11) and four corner bolts."""
    for y in range(2, 14):
        for x in range(2, 14):
            lum = 0.55
            if y == 2 or x == 2:
                lum = 0.88
            elif y == 13 or x == 13:
                lum = 0.18
            _put(px, x, y, lum)
    for y in range(4, 12):
        for x in range(4, 12):
            lum = 0.34
            if y == 4 or x == 4:
                lum = 0.16
            elif y == 11 or x == 11:
                lum = 0.62
            _put(px, x, y, lum)
    for bx, by in ((3, 3), (12, 3), (3, 12), (12, 12)):
        _put(px, bx, by, 0.95)


def _motif(kind, px):
    if kind == "plate":      # a raised flat panel
        for y in range(6, 10):
            for x in range(6, 10):
                _put(px, x, y, 0.8 if (x == 6 or y == 6) else 0.3 if (x == 9 or y == 9) else 0.6)
    elif kind == "frame":    # a raised hollow square, open in the middle
        for i in range(5, 11):
            for (x, y) in ((i, 5), (i, 10), (5, i), (10, i)):
                _put(px, x, y, 0.85 if (x + y) % 2 == 0 else 0.7)
        for x in (6, 7, 8, 9):
            _put(px, x, 6, 0.28)
            _put(px, x, 9, 0.28)
    elif kind == "shell":    # a dome: concentric rings
        cx = cy = 7.5
        for y in range(5, 11):
            for x in range(5, 11):
                r = ((x - cx) ** 2 + (y - cy) ** 2) ** .5
                if r <= 3.3:
                    _put(px, x, y, 0.88 - r * 0.17 - (0.1 if x > cx else 0) - (0.1 if y > cy else 0))
    elif kind == "rail":     # two rails across ties
        for x in (6, 9):
            for y in range(5, 11):
                _put(px, x, y, 0.92 if x == 6 else 0.7)
        for y in (6, 8, 10):
            for x in range(5, 11):
                if x not in (6, 9):
                    _put(px, x, y, 0.5)


def die_textures():
    for kind, ramp in DIE_RAMPS.items():
        img = _canvas()
        px = img.load()
        _die_base(px)
        _motif(kind, px)
        save_texture("item/%s_die" % kind, _shade(img, ramp))
        write_json(MODELS / ("item/%s_die.json" % kind), {"parent": "minecraft:item/generated",
                                                          "textures": {"layer0": "%s:item/%s_die" % (MOD, kind)}})


def offcut_textures():
    scraps = [  # (x, y, w, h): thin stamped-out strips, cut corners
        (3, 9, 6, 2), (7, 6, 5, 2), (5, 11, 7, 2), (9, 9, 3, 3), (2, 6, 3, 2),
    ]
    for metal, ramp in OFFCUT_RAMPS.items():
        img = _canvas()
        px = img.load()
        for sx, sy, w, h in scraps:
            for dy in range(h):
                for dx in range(w):
                    if (dx, dy) in ((0, 0), (w - 1, h - 1)) and w > 3:
                        continue  # clipped corners
                    lum = 0.9 if dy == 0 else 0.25 if dy == h - 1 else 0.6
                    if dx == w - 1:
                        lum -= 0.12
                    _put(px, sx + dx, sy + dy, lum)
        save_texture("item/%s_offcuts" % metal, _shade(img, ramp))
        write_json(MODELS / ("item/%s_offcuts.json" % metal), {"parent": "minecraft:item/generated",
                                                               "textures": {"layer0": "%s:item/%s_offcuts" % (MOD, metal)}})


if __name__ == "__main__":
    block_assets()
    tier_assets()
    die_textures()
    offcut_textures()
    print("Stamping Press (and tiers), Die and Offcut assets written.")

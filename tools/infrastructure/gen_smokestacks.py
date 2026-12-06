#!/usr/bin/env python3
"""Generates the Infrastructure update's I8 assets: the Smokestack (Cast Iron graphite) and Compressed Smokestack
(Blazesteel palette): textures, block models (single / bottom / middle / top), item models, blockstates and loot tables.

Usage (from the repo root, needs Pillow):

    python3 tools/infrastructure/gen_smokestacks.py

Textures (block/infrastructure/<id>_{side,side_soot,band,top}.png, 16x16): a plated column with seams and rivets, the same
column with soot streaks near the top (the upper body of the top / single pieces), a ring for the collar and the flared
cap, and the cap's dark opening. Deterministic (fixed seeds): a rerun leaves git status clean.
"""

import json
import random
from pathlib import Path

from PIL import Image

ROOT = Path(__file__).resolve().parent.parent.parent
ASSETS = ROOT / "src/main/resources/assets/createevenmorerecipes"
TEX = ASSETS / "textures/block/infrastructure"
MODELS = ASSETS / "models/block"
ITEMS = ASSETS / "models/item"
STATES = ASSETS / "blockstates"
LOOT = ROOT / "src/main/resources/data/createevenmorerecipes/loot_table/blocks"


def rgb(h):
    return tuple(int(h[i:i + 2], 16) for i in (1, 3, 5)) + (255,)


# dark, shade, mid, light, highlight, soot
PALETTES = {
    "smokestack": [rgb(c) for c in ("#1E1F22", "#2D2F33", "#3B3D42", "#55585E", "#7A7E86", "#0F1011")],
    "compressed_smokestack": [rgb(c) for c in ("#24161A", "#492722", "#6B3224", "#F48F32", "#FFD070", "#120A0C")],
}


def side(p, seed):
    d, sh, mid, light, hi, _ = p
    img = Image.new("RGBA", (16, 16))
    px = img.load()
    for y in range(16):
        for x in range(16):
            if x <= 1:
                c = light if x == 0 and p is not PALETTES["compressed_smokestack"] else mid
            elif x <= 9:
                c = mid
            elif x <= 12:
                c = sh
            else:
                c = d if x >= 14 else sh
            px[x, y] = c
    for y in range(16):                       # plate seams every 8 px
        if y in (0, 8):
            for x in range(16):
                px[x, y] = d
        if y in (1, 9):
            for x in range(14):
                px[x, y] = light if px[x, y] == mid else px[x, y]
    for (x, y) in ((3, 4), (11, 4), (3, 12), (11, 12)):   # rivets
        px[x, y] = hi
        px[x + 1, y] = sh
    rnd = random.Random(seed)
    for _ in range(14):                       # light wear speckles
        x, y = rnd.randrange(16), rnd.randrange(2, 16)
        if y not in (8, 9):
            px[x, y] = sh if px[x, y] == mid else px[x, y]
    return img


def soot(base, p, seed):
    img = base.copy()
    px = img.load()
    soot_c = p[5]
    rnd = random.Random(seed)
    streak = [rnd.randrange(3) for _ in range(16)]
    for y in range(16):
        for x in range(16):
            # heaviest around texture rows 4..7 (the top of a top piece's body), fading by row 13
            strength = max(0.0, min(1.0, (13 - y) / 9.0)) * (0.55 + 0.15 * streak[x])
            if rnd.random() < strength:
                px[x, y] = soot_c if rnd.random() < 0.6 else p[0]
    return img


def band(p, seed):
    d, sh, mid, light, hi, _ = p
    img = Image.new("RGBA", (16, 16))
    px = img.load()
    rows = [light, light, mid, mid, mid, mid, mid, mid, mid, mid, mid, mid, sh, sh, d, d]
    for y in range(16):
        for x in range(16):
            px[x, y] = rows[y]
    for x in range(1, 16, 4):                 # bolts
        px[x, 5] = hi
        px[x, 9] = d
    for x in range(16):
        px[x, 0] = hi if p is not PALETTES["compressed_smokestack"] else light
    return img


def top(p, seed):
    d, sh, mid, light, hi, soot_c = p
    img = Image.new("RGBA", (16, 16))
    px = img.load()
    rnd = random.Random(seed)
    for y in range(16):
        for x in range(16):
            dx, dy = x - 7.5, y - 7.5
            r = (dx * dx + dy * dy) ** 0.5
            if r > 7.9:
                c = d
            elif r > 6.4:
                c = light if (dx + dy) < 0 else mid
            elif r > 5.4:
                c = sh
            else:
                c = soot_c if rnd.random() < 0.8 else d
            px[x, y] = c
    return img


def cube(frm, to, faces, tex, uv_full=()):
    face = {}
    for f in faces:
        entry = {"texture": "#" + tex}
        if f in uv_full:
            entry["uv"] = [0, 0, 16, 16]
        face[f] = entry
    return {"from": frm, "to": to, "faces": face}


SIDES = ("north", "south", "west", "east")


def body(y0, y1, tex):
    # A plus-shaped pair of boxes: a 10x10 column with 1 px chamfered corners (round-ish).
    return [cube([4, y0, 3], [12, y1, 13], SIDES, tex), cube([3, y0, 4], [13, y1, 12], SIDES, tex)]


def collar():
    return [cube([2, 0, 2], [14, 3, 14], SIDES + ("down", "up"), "band")]


def cap():
    return [cube([2.5, 12, 2.5], [13.5, 14, 13.5], SIDES + ("down",), "band"),
            cube([2, 14, 2], [14, 16, 14], SIDES + ("down",), "band"),
            {"from": [2, 14, 2], "to": [14, 16, 14], "faces": {"up": {"texture": "#top", "uv": [0, 0, 16, 16]}}}]


DISPLAY = {
    "gui": {"rotation": [30, 225, 0], "translation": [0, 0, 0], "scale": [0.7, 0.7, 0.7]},
    "ground": {"rotation": [0, 0, 0], "translation": [0, 3, 0], "scale": [0.5, 0.5, 0.5]},
    "fixed": {"rotation": [0, 0, 0], "translation": [0, 0, 0], "scale": [0.6, 0.6, 0.6]},
    "thirdperson_righthand": {"rotation": [0, 0, 0], "translation": [0, 3, 1], "scale": [0.45, 0.45, 0.45]},
    "firstperson_righthand": {"rotation": [0, 45, 0], "translation": [0, 0, 0], "scale": [0.45, 0.45, 0.45]},
}


def write_json(path, data):
    path.parent.mkdir(parents=True, exist_ok=True)
    path.write_text(json.dumps(data, indent=2) + "\n")


def main():
    TEX.mkdir(parents=True, exist_ok=True)
    mod = "createevenmorerecipes"
    for bid, p in PALETTES.items():
        s = side(p, 11)
        s.save(TEX / f"{bid}_side.png")
        soot(s, p, 12).save(TEX / f"{bid}_side_soot.png")
        band(p, 13).save(TEX / f"{bid}_band.png")
        top(p, 14).save(TEX / f"{bid}_top.png")

    def textures(bid, tex_side):
        t = f"{mod}:block/infrastructure/{bid}"
        return {"particle": t + "_band", "side": f"{t}_{tex_side}", "soot": t + "_side_soot", "band": t + "_band",
                "top": t + "_top"}

    # plain models (geometry), compressed ones parent them
    shapes = {
        "single": collar() + body(3, 12, "soot") + cap(),
        "bottom": collar() + body(3, 16, "side"),
        "middle": body(0, 16, "side"),
        "top": body(0, 12, "soot") + cap(),
    }
    for bid in PALETTES:
        for shape, elements in shapes.items():
            if bid == "smokestack":
                model = {"render_type": "minecraft:cutout", "textures": textures(bid, "side"), "elements": elements}
            else:
                model = {"parent": f"{mod}:block/smokestack_{shape}", "textures": textures(bid, "side")}
            write_json(MODELS / f"{bid}_{shape}.json", model)
        write_json(STATES / f"{bid}.json", {"variants": {
            f"shape={shape}": {"model": f"{mod}:block/{bid}_{shape}"} for shape in shapes}})
        write_json(ITEMS / f"{bid}.json", {"parent": f"{mod}:block/{bid}_single", "display": DISPLAY})
        write_json(LOOT / f"{bid}.json", {
            "type": "minecraft:block",
            "pools": [{"rolls": 1.0, "bonus_rolls": 0.0,
                       "entries": [{"type": "minecraft:item", "name": f"{mod}:{bid}"}],
                       "conditions": [{"condition": "minecraft:survives_explosion"}]}],
            "random_sequence": f"{mod}:blocks/{bid}"})


if __name__ == "__main__":
    main()

#!/usr/bin/env python3
"""Generates the Extruder's models and textures (Fabrication, Bronze tier). Needs Pillow for the textures.

Usage (from the repo root): python3 tools/fabrication/gen_extruder.py

models/block/extruder/:
  block.json  the static frame: a footing plate, four corner posts round a billet chamber, lintels over the top of the
              windows, a top plate with a collar for the shaft, a die nozzle on the south face and a lubricant port on
              the west face. Create's half shaft on top is drawn by the renderer.
  ram.json    the partial that presses down while the Extruder runs: a plunger head in the chamber and its stem.
  item.json   all of it plus the half shaft stub.
textures/block/extruder/ (the bronze palette, recoloured from Create's copper casing and this mod's Bronze Sheet Block):
  casing (footing, top plate, port), stripe (lintels), post, ram (plunger), die (nozzle with a bore), billet (glowing
  metal in the chamber).
Everything is deterministic (a hash, no random), so a run leaves `git status` clean.
"""

import sys
from pathlib import Path

HERE = Path(__file__).resolve().parent
sys.path.insert(0, str(HERE.parent / "workshop"))
from workshop_common import (BRONZE, MOD, TEXTURES, box, create_texture, recolour, save_texture,  # noqa: E402
                             write_model)

TEX = {k: "%s:block/extruder/%s" % (MOD, k) for k in ("casing", "stripe", "post", "ram", "die", "billet")}
TEX["axis"] = "create:block/axis"
TEX["axis_top"] = "create:block/axis_top"

DARK_BRONZE = [(0.0, (34, 18, 8)), (0.5, (92, 52, 20)), (1.0, (150, 96, 44))]
BRIGHT_BRONZE = [(0.0, (110, 62, 20)), (0.45, (190, 118, 40)), (1.0, (246, 214, 150))]
IRON = [(16, 14, 14), (34, 30, 28), (58, 50, 46), (96, 90, 84)]


def noise(x, y, salt=0):
    n = (x * 73856093) ^ (y * 19349663) ^ (salt * 83492791)
    n = (n ^ (n >> 13)) * 1274126177
    return ((n ^ (n >> 16)) & 0xFFFF) / 65535.0


# ---- Models ---------------------------------------------------------------------------------------------------------

def frame():
    e = [box([0, 0, 0], [16, 3, 16], "#casing", name="footing")]
    for i, (x, z) in enumerate([(2, 2), (11, 2), (2, 11), (11, 11)]):
        e.append(box([x, 3, z], [x + 3, 11, z + 3], "#post", name="post%d" % i))
    e += [
        box([5, 9, 2], [11, 11, 4], "#stripe", name="lintel_n"),
        box([5, 9, 12], [11, 11, 14], "#stripe", name="lintel_s"),
        box([2, 9, 5], [4, 11, 11], "#stripe", name="lintel_w"),
        box([12, 9, 5], [14, 11, 11], "#stripe", name="lintel_e"),
        box([5.5, 3, 5.5], [10.5, 5, 10.5], "#billet", name="billet"),
        box([2, 11, 2], [14, 13, 14], "#casing", name="plate"),
        box([5, 13, 5], [11, 14, 11], "#casing", name="collar"),
        # The nozzle: a die block between the two front posts, its bore on the south face.
        box([5.5, 3, 11], [10.5, 8, 16], "#die", uv={"south": [5.5, 5, 10.5, 10]}, name="die"),
        # The lubricant port on the west face.
        box([0, 5, 6], [2, 9, 10], "#casing", name="port"),
    ]
    return e


def ram():
    return [
        box([5.25, 9, 5.25], [10.75, 11, 10.75], "#ram", name="head"),
        box([5.75, 11, 7], [7.25, 14, 9], "#ram", name="stem_w"),
        box([8.75, 11, 7], [10.25, 14, 9], "#ram", name="stem_e"),
    ]


def shaft():
    """The half shaft the renderer draws on top, for the item model: 4x4, from the collar to the top face."""
    side = [6, 0, 10, 2]
    end = [6, 6, 10, 10]
    return [box([6, 14, 6], [10, 16, 10],
                {f: "#axis" for f in ("north", "east", "south", "west")} | {"up": "#axis_top", "down": "#axis_top"},
                uv={"north": side, "east": side, "south": side, "west": side, "up": end, "down": end}, name="shaft")]


def model(elements, keys):
    return {"parent": "minecraft:block/block", "textures": {k: TEX[k] for k in keys} | {"particle": TEX["casing"]},
            "elements": elements}


# ---- Textures -------------------------------------------------------------------------------------------------------

def die_texture():
    """Dark iron with a bronze-rimmed round bore in the middle (the nozzle's south face; the other faces show its edge)."""
    from PIL import Image
    img = Image.new("RGBA", (16, 16))
    px = img.load()
    for y in range(16):
        for x in range(16):
            v = noise(x, y, 61)
            px[x, y] = (IRON[0] if v < 0.3 else IRON[2] if v > 0.85 else IRON[1]) + (255,)
    for i in range(16):
        px[i, 0] = IRON[3] + (255,)
        px[0, i] = IRON[3] + (255,)
        px[i, 15] = IRON[0] + (255,)
        px[15, i] = IRON[0] + (255,)
    cx = cy = 7.5
    for y in range(16):
        for x in range(16):
            d = ((x - cx) ** 2 + (y - cy) ** 2) ** 0.5
            if d <= 1.7:
                px[x, y] = (8, 6, 6, 255)
            elif d <= 2.6:
                px[x, y] = (196, 118, 40, 255) if d <= 2.2 else (120, 66, 22, 255)
    return img


def billet_texture():
    """Metal heated in the chamber: orange noise, brighter in the middle."""
    from PIL import Image
    img = Image.new("RGBA", (16, 16))
    px = img.load()
    for y in range(16):
        for x in range(16):
            v = noise(x, y, 62)
            glow = 1 - (((x - 7.5) ** 2 + (y - 7.5) ** 2) ** 0.5) / 11
            t = max(0.0, min(1.0, 0.35 + 0.45 * glow + 0.3 * (v - 0.5)))
            px[x, y] = (int(120 + 130 * t), int(36 + 120 * t * t), int(10 + 40 * t * t * t), 255)
    return img


def textures():
    from PIL import Image
    sheet = Image.open(TEXTURES / "block/bronze_sheet_block.png").convert("RGBA")
    save_texture("block/extruder/casing", recolour(create_texture("block/copper_casing"), BRONZE))
    save_texture("block/extruder/stripe", recolour(create_texture("block/copper_casing"), DARK_BRONZE))
    save_texture("block/extruder/post", sheet)
    save_texture("block/extruder/ram", recolour(sheet, BRIGHT_BRONZE))
    save_texture("block/extruder/die", die_texture())
    save_texture("block/extruder/billet", billet_texture())


def main():
    frame_keys = ("casing", "stripe", "post", "die", "billet")
    write_model("block/extruder/block", model(frame(), frame_keys))
    write_model("block/extruder/ram", model(ram(), ("ram", "casing")))
    write_model("block/extruder/item", model(frame() + ram() + shaft(), frame_keys + ("ram", "axis", "axis_top")))
    textures()
    print("Wrote the Extruder models and textures.")


if __name__ == "__main__":
    main()

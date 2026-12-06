#!/usr/bin/env python3
"""Generates the Sand Caster's models and textures (Fabrication, Cast Iron tier). Needs Pillow for the textures.

Usage (from the repo root): python3 tools/fabrication/gen_sand_caster.py

models/block/sand_caster/:
  block.json  the static machine: a footing, a cast-iron flask (a box with a lip round its top) holding a bed of tan casting
              sand with a gear-shaped mould cavity, a lug and a molten-metal port on the west face, a sand bin on the east
              face and a post under the shaft. Create's half shaft on top is drawn by the renderer.
  ladle.json  the partial that dips toward the flask while the Sand Caster runs: a pouring ladle on a short arm.
  item.json   all of it plus the half shaft stub.
textures/block/sand_caster/ (the foundry graphite ramp, recoloured from Create's casings; sand is #B39B6A):
  casing, flask (riveted plate), sand (the bin), sand_top (the bed with the mould cavity), ladle, melt (glowing metal).
Everything is deterministic (a hash, no random), so a run leaves `git status` clean.
"""

import sys
from pathlib import Path

HERE = Path(__file__).resolve().parent
sys.path.insert(0, str(HERE.parent / "workshop"))
from workshop_common import (MOD, box, create_texture, recolour, save_texture, write_model)  # noqa: E402

KEYS = ("casing", "flask", "sand", "sand_top", "ladle", "melt")
TEX = {k: "%s:block/sand_caster/%s" % (MOD, k) for k in KEYS}
TEX["axis"] = "create:block/axis"
TEX["axis_top"] = "create:block/axis_top"

# Cast Iron's graphite (foundry spec): #1E1F22 shadow, #3B3D42, #55585E, #7A7E86 highlight.
GRAPHITE = [(0.0, (30, 31, 34)), (0.45, (59, 61, 66)), (0.75, (85, 88, 94)), (1.0, (122, 126, 134))]
DARK_GRAPHITE = [(0.0, (22, 23, 26)), (0.5, (43, 45, 50)), (1.0, (85, 88, 94))]
SAND = (179, 155, 106)   # #B39B6A


def noise(x, y, salt=0):
    n = (x * 73856093) ^ (y * 19349663) ^ (salt * 83492791)
    n = (n ^ (n >> 13)) * 1274126177
    return ((n ^ (n >> 16)) & 0xFFFF) / 65535.0


# ---- Models ---------------------------------------------------------------------------------------------------------

def frame():
    e = [
        box([0, 0, 0], [16, 3, 16], "#casing", name="footing"),
        # The flask: a plate box, the sand bed sunk inside it, a lip round the edge.
        box([2, 3, 2], [14, 9, 14], "#flask", name="flask"),
        box([4, 8, 4], [12, 9.5, 12], {"north": "#sand", "east": "#sand", "south": "#sand", "west": "#sand",
                                       "up": "#sand_top", "down": "#sand"}, uv={"up": [4, 4, 12, 12]}, name="bed"),
        box([2, 9, 2], [14, 10.5, 4], "#casing", name="lip_n"),
        box([2, 9, 12], [14, 10.5, 14], "#casing", name="lip_s"),
        box([2, 9, 4], [4, 10.5, 12], "#casing", name="lip_w"),
        box([12, 9, 4], [14, 10.5, 12], "#casing", name="lip_e"),
        # Lug and molten-metal port on the west face, the sand bin on the east face.
        box([0, 4, 5], [2, 8, 11], "#casing", name="port"),
        box([14, 4, 5], [16, 9, 11], "#sand", name="bin"),
        # The post the shaft sits on.
        box([6, 10.5, 6], [10, 14, 10], "#casing", name="post"),
    ]
    return e


def ladle():
    """A pouring ladle on a short arm: a bowl with glowing metal in it, over the east half of the flask."""
    return [
        box([10, 11.5, 5.5], [13.5, 13.5, 10.5], {"north": "#ladle", "east": "#ladle", "south": "#ladle", "west": "#ladle",
                                                  "up": "#melt", "down": "#ladle"}, name="bowl"),
        box([9.5, 12.5, 7.25], [10, 13.5, 8.75], "#ladle", name="arm"),
        box([8, 13, 7.5], [10, 14, 8.5], "#ladle", name="grip"),
    ]


def shaft():
    """The half shaft the renderer draws on top, for the item model: 4x4, from the post to the top face."""
    side = [6, 0, 10, 2]
    end = [6, 6, 10, 10]
    return [box([6, 14, 6], [10, 16, 10],
                {f: "#axis" for f in ("north", "east", "south", "west")} | {"up": "#axis_top", "down": "#axis_top"},
                uv={"north": side, "east": side, "south": side, "west": side, "up": end, "down": end}, name="shaft")]


def model(elements, keys):
    return {"parent": "minecraft:block/block", "textures": {k: TEX[k] for k in keys} | {"particle": TEX["casing"]},
            "elements": elements}


# ---- Textures -------------------------------------------------------------------------------------------------------

def flask_texture():
    """Dark riveted plate: graphite noise with a lighter edge and a rivet in each corner."""
    from PIL import Image
    img = recolour(create_texture("block/copper_casing"), DARK_GRAPHITE)
    px = img.load()
    for i in range(16):
        px[i, 0] = GRAPHITE[3][1] + (255,)
        px[0, i] = GRAPHITE[2][1] + (255,)
        px[i, 15] = GRAPHITE[0][1] + (255,)
        px[15, i] = GRAPHITE[0][1] + (255,)
    for cx, cy in ((2, 2), (13, 2), (2, 13), (13, 13), (7, 2), (8, 13)):
        px[cx, cy] = GRAPHITE[3][1] + (255,)
        px[cx + (1 if cx < 8 else -1), cy + (1 if cy < 8 else -1)] = GRAPHITE[0][1] + (255,)
    return img


def sand_texture(salt, cavity):
    """Tan sand (#B39B6A) with a hash of light and dark grains; the top face gets a gear-shaped mould cavity."""
    from PIL import Image
    img = Image.new("RGBA", (16, 16))
    px = img.load()
    for y in range(16):
        for x in range(16):
            v = noise(x, y, salt)
            shade = 0.86 if v < 0.25 else 1.1 if v > 0.82 else 1.0
            px[x, y] = tuple(max(0, min(255, round(c * shade))) for c in SAND) + (255,)
    if cavity:
        import math
        cx = cy = 7.5
        for y in range(16):
            for x in range(16):
                dx, dy = x - cx, y - cy
                d = math.hypot(dx, dy)
                ang = math.atan2(dy, dx)
                # 8 teeth: the outline reaches 4.6 on a tooth and 3.6 between teeth
                edge = 4.1 + 0.55 * math.copysign(1, math.cos(8 * ang)) if d > 0 else 0
                if d <= 1.4:
                    px[x, y] = (88, 72, 46, 255)          # the hub
                elif d <= 2.6:
                    px[x, y] = (120, 100, 66, 255)        # the web
                elif d <= edge:
                    px[x, y] = (96, 80, 52, 255) if noise(x, y, salt + 1) < 0.7 else (110, 92, 60, 255)
                elif d <= edge + 0.9:
                    px[x, y] = (211, 190, 140, 255)       # the packed rim
    return img


def ladle_texture():
    img = recolour(create_texture("block/andesite_casing"), GRAPHITE)
    return img


def melt_texture():
    """Molten metal in the ladle: orange noise, brighter in the middle."""
    from PIL import Image
    img = Image.new("RGBA", (16, 16))
    px = img.load()
    for y in range(16):
        for x in range(16):
            v = noise(x, y, 71)
            glow = 1 - (((x - 7.5) ** 2 + (y - 7.5) ** 2) ** 0.5) / 11
            t = max(0.0, min(1.0, 0.4 + 0.45 * glow + 0.3 * (v - 0.5)))
            px[x, y] = (int(150 + 105 * t), int(50 + 140 * t * t), int(14 + 60 * t * t * t), 255)
    return img


def textures():
    save_texture("block/sand_caster/casing", recolour(create_texture("block/andesite_casing"), GRAPHITE))
    save_texture("block/sand_caster/flask", flask_texture())
    save_texture("block/sand_caster/sand", sand_texture(81, False))
    save_texture("block/sand_caster/sand_top", sand_texture(82, True))
    save_texture("block/sand_caster/ladle", ladle_texture())
    save_texture("block/sand_caster/melt", melt_texture())


def main():
    frame_keys = ("casing", "flask", "sand", "sand_top")
    write_model("block/sand_caster/block", model(frame(), frame_keys))
    write_model("block/sand_caster/ladle", model(ladle(), ("ladle", "melt")))
    write_model("block/sand_caster/item", model(frame() + ladle() + shaft(), frame_keys + ("ladle", "melt", "axis", "axis_top")))
    textures()
    print("Wrote the Sand Caster models and textures.")


if __name__ == "__main__":
    main()

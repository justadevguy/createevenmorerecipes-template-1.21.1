#!/usr/bin/env python3
"""Generates the Lubrication update's visual assets (textures, models, blockstates).

Usage (from the repo root, needs Pillow):

    python3 tools/lubrication/gen_lubrication_assets.py

Blocks:
  drip_oiler            blockstate (facing, rotated like the end rod), model (copper plate, glass sight cup with oil,
                        copper lid, brass knob), item model; textures block/lubrication/drip_oiler_{copper,glass,brass}.png
  compressed_drip_oiler cube_bottom_top model, item model; textures block/lubrication/compressed_drip_oiler_{side,top}.png
  central_lubricator    blockstate (axis, oiled) like the Lubricator's, two models and an item model that parent the
                        Lubricator's; textures block/central_lubricator_side{,_oiled}.png, made from the Lubricator's
Items (item/generated, textures/item/lubrication/): oil_can, steel_oil_can, grease, gear_grease, synthetic_grease,
blazing_grease.

Everything is deterministic (no random), so a rerun changes nothing.
"""

import json
from pathlib import Path

from PIL import Image

ROOT = Path(__file__).resolve().parent.parent.parent
ASSETS = ROOT / "src/main/resources/assets/createevenmorerecipes"
TEX = ASSETS / "textures"
MOD = "createevenmorerecipes"


def hexc(s):
    s = s.lstrip("#")
    return tuple(int(s[i:i + 2], 16) for i in (0, 2, 4)) + (255,)


def ramp(*cols):
    return [hexc(c) for c in cols]


def lerp(a, b, f):
    return tuple(round(x + (y - x) * f) for x, y in zip(a, b))


def pick(r, t):
    """Sample a ramp (dark to light) at t in 0..1."""
    t = max(0.0, min(1.0, t))
    pos = t * (len(r) - 1)
    i = min(int(pos), len(r) - 2)
    return lerp(r[i], r[i + 1], pos - i)


COPPER = ramp("#5e301d", "#7b4229", "#b56540", "#c87a53", "#e09b70")
BRASS = ramp("#6b4f12", "#9c7a22", "#d1a93a", "#ecca58", "#f8e48a")
BRONZE = ramp("#4a2e17", "#6e4524", "#9a6535", "#c08a4e", "#dcae72")
STEEL = ramp("#2a2e36", "#4b525e", "#80889a", "#aab3c2", "#d6dde8")
GUNMETAL = ramp("#202226", "#2c2f34", "#383c42", "#454a52", "#575d68")
OIL = ramp("#7a4d08", "#b8862b", "#e0a93c", "#f6cd6e", "#fff0b0")
TRANSPARENT = (0, 0, 0, 0)


def save(img, rel):
    dest = TEX / rel
    dest.parent.mkdir(parents=True, exist_ok=True)
    img.save(dest)
    print("wrote", dest.relative_to(ROOT))


def write_json(rel, data):
    dest = ASSETS / rel
    dest.parent.mkdir(parents=True, exist_ok=True)
    dest.write_text(json.dumps(data, indent=2) + "\n")
    print("wrote", dest.relative_to(ROOT))


def new():
    return Image.new("RGBA", (16, 16), TRANSPARENT)


def rect(px, x0, y0, x1, y1, c):
    """Fill x0..x1, y0..y1 inclusive."""
    for y in range(y0, y1 + 1):
        for x in range(x0, x1 + 1):
            px[x, y] = c


# ---------------------------------------------------------------------------------------------------------------------
# Drip Oiler textures
# ---------------------------------------------------------------------------------------------------------------------

def plate(r, rivets):
    """A shaded square plate: bright top-left edge, dark bottom-right edge, a faint brushed grain."""
    img = new()
    px = img.load()
    for y in range(16):
        for x in range(16):
            t = 0.5 + 0.06 * ((x * 3 + y * 5) % 4 - 1.5)
            if x == 0 or y == 0:
                t = 0.88
            elif x == 15 or y == 15:
                t = 0.1
            elif x == 1 or y == 1:
                t = 0.68
            elif x == 14 or y == 14:
                t = 0.28
            px[x, y] = pick(r, t)
    if rivets:
        for x, y in ((3, 3), (12, 3), (3, 12), (12, 12)):
            px[x, y] = pick(r, 0.92)
            px[x + 1 if x < 8 else x - 1, y + 1 if y < 8 else y - 1] = pick(r, 0.12)
    return img


def oiler_glass():
    """The sight cup: pale glass edges, an empty top, golden oil below. Opaque or fully clear (cutout)."""
    img = new()
    px = img.load()
    glass = ramp("#7fb0bd", "#a9d3dc", "#e3f6fa")
    for y in range(16):
        for x in range(16):
            edge = x in (5, 10)
            if y >= 10:                                  # oil, rows 10..15 (the cup shows 7..13)
                depth = (y - 10) / 5
                t = 0.78 - 0.55 * depth
                if y == 10:
                    t = 0.95                              # bright meniscus
                if edge:
                    t -= 0.18
                px[x, y] = pick(OIL, t)
                if x in (6, 7) and 11 <= y <= 12 and not edge:
                    px[x, y] = pick(OIL, 0.88)            # glint
            elif edge:
                px[x, y] = pick(glass, 0.6 if x == 5 else 0.3)
            elif x == 6 and 7 <= y <= 9:
                px[x, y] = pick(glass, 1.0)               # glass highlight streak
            elif y == 7 and 5 <= x <= 10:
                px[x, y] = pick(glass, 0.5)               # glass rim
    # Outside the cup's columns the texture is never sampled by the model; keep it the same pattern for the top face.
    return img


def oiler_item_display():
    return {
        "gui": {"rotation": [30, 45, 0], "translation": [0, -1, 0], "scale": [1.1, 1.1, 1.1]},
        "ground": {"rotation": [0, 0, 0], "translation": [0, 3, 0], "scale": [0.6, 0.6, 0.6]},
        "fixed": {"rotation": [0, 0, 0], "translation": [0, -1, 0], "scale": [1.0, 1.0, 1.0]},
        "thirdperson_righthand": {"rotation": [75, 45, 0], "translation": [0, 2.5, 0], "scale": [0.5, 0.5, 0.5]},
        "firstperson_righthand": {"rotation": [0, 45, 0], "translation": [0, 1, 0], "scale": [0.55, 0.55, 0.55]},
    }


def cube_element(frm, to, tex, faces=("north", "east", "south", "west", "up", "down")):
    return {"from": frm, "to": to, "faces": {f: {"texture": "#" + tex} for f in faces}}


def gen_drip_oiler():
    save(plate(COPPER, True), "block/lubrication/drip_oiler_copper.png")
    save(oiler_glass(), "block/lubrication/drip_oiler_glass.png")
    save(plate(BRASS, False), "block/lubrication/drip_oiler_brass.png")
    tex = "%s:block/lubrication/drip_oiler_" % MOD
    write_json("models/block/drip_oiler.json", {
        "render_type": "minecraft:cutout",
        "textures": {"copper": tex + "copper", "glass": tex + "glass", "brass": tex + "brass",
                     "particle": tex + "copper"},
        "elements": [
            cube_element([4, 0, 4], [12, 2, 12], "copper"),
            cube_element([5, 2, 5], [11, 9, 11], "glass"),
            cube_element([4.5, 9, 4.5], [11.5, 10, 11.5], "copper"),
            cube_element([7, 10, 7], [9, 12, 9], "brass"),
        ],
    })
    write_json("models/item/drip_oiler.json", {
        "parent": "%s:block/drip_oiler" % MOD,
        "display": oiler_item_display(),
    })
    rot = {"up": {}, "down": {"x": 180}, "north": {"x": 90}, "south": {"x": 90, "y": 180},
           "east": {"x": 90, "y": 90}, "west": {"x": 90, "y": 270}}
    write_json("blockstates/drip_oiler.json", {"variants": {
        "facing=%s" % f: dict({"model": "%s:block/drip_oiler" % MOD}, **r) for f, r in rot.items()}})


# ---------------------------------------------------------------------------------------------------------------------
# Compressed Drip Oiler
# ---------------------------------------------------------------------------------------------------------------------

def compressed_side():
    img = plate(BRONZE, False)
    px = img.load()
    # Sight window 4..11 x 3..8: dark frame, golden oil filling it, a glint.
    for y in range(3, 9):
        for x in range(4, 12):
            if x in (4, 11) or y in (3, 8):
                px[x, y] = pick(BRONZE, 0.05)
            else:
                t = 0.85 - 0.5 * (y - 4) / 4
                px[x, y] = pick(OIL, t)
    for x, y in ((5, 4), (6, 4), (5, 5)):
        px[x, y] = pick(OIL, 1.0)
    # Window rivets in the corners, a drip nozzle: a small brass spigot with a falling drop below the window.
    for x, y in ((2, 2), (13, 2), (2, 13), (13, 13)):
        px[x, y] = pick(BRONZE, 0.95)
    rect(px, 7, 9, 8, 10, pick(BRASS, 0.55))
    px[7, 9] = pick(BRASS, 0.85)
    px[7, 10] = pick(BRASS, 0.7)
    px[8, 10] = pick(BRASS, 0.25)
    rect(px, 6, 11, 9, 11, pick(BRASS, 0.3))
    px[7, 12] = pick(OIL, 0.9)
    px[7, 13] = pick(OIL, 0.6)
    px[8, 13] = pick(OIL, 0.35)
    return img


def compressed_top():
    img = plate(BRONZE, True)
    px = img.load()
    # Central filler cap: a brass disc with a slot.
    for y in range(5, 11):
        for x in range(5, 11):
            d = (x - 7.5) ** 2 + (y - 7.5) ** 2
            if d <= 10.5:
                t = 0.3 if d > 7 else (0.65 + 0.12 * ((x + y) % 2) if d > 2 else 0.85)
                px[x, y] = pick(BRASS, t if (x + y) < 15 or d > 7 else t - 0.1)
    rect(px, 6, 7, 9, 7, pick(BRASS, 0.12))
    return img


def gen_compressed_drip_oiler():
    save(compressed_side(), "block/lubrication/compressed_drip_oiler_side.png")
    save(compressed_top(), "block/lubrication/compressed_drip_oiler_top.png")
    tex = "%s:block/lubrication/compressed_drip_oiler_" % MOD
    write_json("models/block/compressed_drip_oiler.json", {
        "parent": "minecraft:block/cube_bottom_top",
        "textures": {"top": tex + "top", "bottom": tex + "top", "side": tex + "side"},
    })
    write_json("models/item/compressed_drip_oiler.json", {"parent": "%s:block/compressed_drip_oiler" % MOD})
    write_json("blockstates/compressed_drip_oiler.json", {"variants": {
        "": {"model": "%s:block/compressed_drip_oiler" % MOD}}})


# ---------------------------------------------------------------------------------------------------------------------
# Central Lubricator: the Lubricator's casing, darkened, with a brass band and a gauge
# ---------------------------------------------------------------------------------------------------------------------

def central_side(src_name, oiled):
    img = Image.open(TEX / ("block/%s.png" % src_name)).convert("RGBA")
    px = img.load()
    for y in range(16):
        for x in range(16):
            r, g, b, a = px[x, y]
            px[x, y] = (round(r * 0.72), round(g * 0.74), round(b * 0.8), a)
    # Brass bands along the top and bottom rows, with corner rivets.
    for x in range(16):
        px[x, 0] = pick(BRASS, 0.85)
        px[x, 1] = pick(BRASS, 0.45)
        px[x, 14] = pick(BRASS, 0.4)
        px[x, 15] = pick(BRASS, 0.12)
    for x in (2, 13):
        px[x, 0] = pick(BRASS, 1.0)
        px[x, 15] = pick(BRASS, 0.25)
    # Brass sight-glass frame around the Lubricator's window (5..10 x 3..12).
    for y in range(3, 13):
        for x in range(5, 11):
            if x in (5, 10) or y in (3, 12):
                px[x, y] = pick(BRASS, 0.7 if (x + y) % 2 else 0.5)
    # Gauge dial at 12..14 x 5..9: a dark face with a needle (green high when oiled, red low when dry).
    rect(px, 12, 5, 14, 9, pick(GUNMETAL, 0.0))
    for x, y in ((11, 4), (11, 5), (11, 6), (11, 7), (11, 8), (11, 9), (11, 10)):
        px[x, y] = pick(BRASS, 0.3)   # gauge frame, left edge
    for x in (12, 13, 14):
        px[x, 4] = pick(BRASS, 0.6)
        px[x, 10] = pick(BRASS, 0.3)
    for y in range(5, 10):
        px[15, y] = pick(BRASS, 0.3)
    px[12, 9] = hexc("#c23a2a")
    px[14, 9] = hexc("#40c060")
    if oiled:
        px[14, 6] = hexc("#9bffb0")
        px[13, 7] = hexc("#40c060")
        px[13, 8] = hexc("#2a8a44")
    else:
        px[12, 6] = hexc("#ff7a68")
        px[13, 7] = hexc("#c23a2a")
        px[13, 8] = hexc("#8c2418")
    return img


def gen_central_lubricator():
    save(central_side("lubricator_side", False), "block/central_lubricator_side.png")
    save(central_side("lubricator_side_oiled", True), "block/central_lubricator_side_oiled.png")
    for name, tex, parent in (("central_lubricator", "central_lubricator_side", "lubricator"),
                              ("central_lubricator_oiled", "central_lubricator_side_oiled", "lubricator_oiled")):
        write_json("models/block/%s.json" % name, {
            "parent": "%s:block/%s" % (MOD, parent),
            "textures": {"casing": "%s:block/%s" % (MOD, tex), "particle": "%s:block/%s" % (MOD, tex)},
        })
    write_json("models/item/central_lubricator.json", {
        "parent": "create:block/encased_shaft/item",
        "textures": {"casing": "%s:block/central_lubricator_side" % MOD,
                     "opening": "%s:block/steel_casing_opening" % MOD},
    })
    rot = {"x": {"x": 90, "y": 90}, "y": {}, "z": {"x": 90, "y": 180}}
    variants = {}
    for oiled in ("false", "true"):
        for axis in ("x", "y", "z"):
            model = "central_lubricator_oiled" if oiled == "true" else "central_lubricator"
            variants["axis=%s,oiled=%s" % (axis, oiled)] = dict(
                {"model": "%s:block/%s" % (MOD, model), "uvlock": True}, **rot[axis])
    write_json("blockstates/central_lubricator.json", {"variants": variants})


# ---------------------------------------------------------------------------------------------------------------------
# Items: oil cans and grease tins
# ---------------------------------------------------------------------------------------------------------------------

def outline(img):
    """Add a dark 1px outline round the opaque pixels, only onto transparent neighbours."""
    px = img.load()
    edge = []
    for y in range(16):
        for x in range(16):
            if px[x, y][3]:
                continue
            for dx, dy in ((1, 0), (-1, 0), (0, 1), (0, -1)):
                nx, ny = x + dx, y + dy
                if 0 <= nx < 16 and 0 <= ny < 16 and px[nx, ny][3]:
                    edge.append((x, y))
                    break
    return edge


def oil_can(metal, handle_ramp, pump):
    img = new()
    px = img.load()
    # Body: x 3..10, y 8..14, lit from the top-left.
    for y in range(8, 15):
        for x in range(3, 11):
            t = 0.78 - 0.5 * (x - 3) / 7
            if y == 8:
                t += 0.14
            if y == 14:
                t -= 0.2
            px[x, y] = pick(metal, t)
    for y in (10, 12):                                   # two pressed ribs
        for x in range(3, 11):
            px[x, y] = pick(metal, 0.2 + 0.3 * (10 - x) / 7 + 0.1)
    rect(px, 5, 6, 8, 7, pick(metal, 0.55))              # shoulder and filler cap
    px[5, 6] = pick(metal, 0.85)
    px[6, 6] = pick(metal, 0.7)
    px[8, 7] = pick(metal, 0.25)
    # Handle: an arc on the left.
    for x, y in ((2, 7), (1, 8), (1, 9), (1, 10), (1, 11), (2, 12)):
        px[x, y] = pick(metal, 0.3 + 0.1 * (y % 2))
    px[2, 8] = pick(metal, 0.7)
    # Long thin spout: from the shoulder up to the top right.
    spout = [(10, 9), (11, 8), (11, 7), (12, 6), (12, 5), (13, 4), (13, 3), (14, 2)]
    for i, (x, y) in enumerate(spout):
        px[x, y] = pick(metal, 0.8 - 0.35 * (i % 2) - 0.05 * i / 4)
    px[14, 2] = pick(metal, 0.12)
    px[15, 1] = pick(OIL, 0.8)                           # a drop leaving the spout tip
    if pump:
        # Brass pump handle: a rod up out of the cap with a crossbar.
        for y in (3, 4, 5):
            px[6, y] = pick(BRASS, 0.75 if y == 4 else 0.5)
        rect(px, 4, 2, 8, 2, pick(BRASS, 0.6))
        px[4, 2] = pick(BRASS, 0.95)
        px[8, 2] = pick(BRASS, 0.25)
        rect(px, 5, 1, 7, 1, pick(BRASS, 0.85))
    for x, y in outline(img):
        px[x, y] = pick(metal, 0.0) if metal is not COPPER else pick(COPPER, 0.0)
    return img


def tin(tin_metal, grease_ramp, gear=False, blazing=False, tilt_lid=True):
    img = new()
    px = img.load()
    # Body: x 3..12, y 8..14, cylinder shading by column.
    for y in range(8, 15):
        for x in range(3, 13):
            t = 0.28 + 0.6 * (1 - abs(x - 5.5) / 6.5) if x < 9 else 0.45 - 0.25 * (x - 9) / 3
            t = max(0.12, min(0.95, t))
            if y == 14:
                t -= 0.15
            px[x, y] = pick(tin_metal, t)
    for x in range(3, 13):                              # rolled bottom edge
        px[x, 14] = pick(tin_metal, 0.12 if x > 5 else 0.3)
    if gear:
        # A small embossed gear, 5x5, centred on the body.
        g = ["..#..",
             ".###.",
             "##.##",
             ".###.",
             "..#.."]
        for j, row in enumerate(g):
            for i, ch in enumerate(row):
                px[6 + i, 10 + j] = pick(tin_metal, 0.06)          # dark recess behind the gear
                if ch == "#" and (i, j) != (2, 2):
                    px[6 + i, 10 + j] = pick(tin_metal, 0.97 if (i + j) < 4 else 0.7)
    else:
        for x in range(4, 12):                           # label band
            px[x, 11] = pick(tin_metal, 0.2)
            px[x, 12] = pick(tin_metal, 0.8 if x < 9 else 0.4)
    # Top: rim ellipse x 2..13, y 4..9, grease inside it.
    for y in range(4, 10):
        for x in range(2, 14):
            dx, dy = (x - 7.5) / 6.0, (y - 6.5) / 2.6
            d = dx * dx + dy * dy
            if d > 1.0:
                continue
            if d > 0.72:
                px[x, y] = pick(tin_metal, 0.92 if x < 8 else 0.55)
            else:
                t = 0.7 - 0.25 * (y - 4) / 4 + (0.1 if (x + y) % 5 == 0 else 0)
                px[x, y] = pick(grease_ramp, t)
    for x, y in ((5, 5), (6, 5), (5, 6)):               # glossy highlight on the grease
        px[x, y] = pick(grease_ramp, 1.0)
    if blazing:
        for x, y in ((4, 6), (8, 7), (10, 5), (7, 5)):
            px[x, y] = hexc("#ffd23a")
        for x, y in ((6, 3), (9, 2), (9, 3), (5, 2)):    # tiny flames over the grease
            px[x, y] = hexc("#ff7a1a")
        px[9, 1] = hexc("#ffd23a")
        px[6, 2] = hexc("#ffd23a")
    if tilt_lid:                                         # the open lid leaning against the back, right
        for (x, y) in ((11, 2), (12, 2), (13, 2), (12, 3), (13, 3), (14, 3), (13, 4), (14, 4), (14, 5), (15, 5)):
            px[x, y] = pick(tin_metal, 0.85 if y <= 3 else 0.35)
        px[11, 2] = pick(tin_metal, 0.98)
        px[15, 4] = pick(tin_metal, 0.2)
        px[15, 3] = pick(tin_metal, 0.5)
    for x, y in outline(img):
        px[x, y] = pick(tin_metal, 0.0)
    return img


def gen_items():
    tex = "textures/item/lubrication/"
    items = {
        "oil_can": oil_can(COPPER, None, False),
        "steel_oil_can": oil_can(STEEL, BRASS, True),
        "grease": tin(BRASS, ramp("#8a6a10", "#c9a21c", "#f0cf3a", "#fbe66a", "#fff6b0")),
        "gear_grease": tin(BRONZE, ramp("#3e230d", "#6a3f16", "#93601f", "#b98238", "#dfaa5c"), gear=True),
        "synthetic_grease": tin(STEEL, ramp("#2c7a70", "#4fb0a0", "#7fd6c8", "#a8ece0", "#dcfff8")),
        "blazing_grease": tin(GUNMETAL, ramp("#8a1d06", "#d2400d", "#ff6a1a", "#ff9a3a", "#ffd070"), blazing=True),
    }
    for name, img in items.items():
        save(img, "item/lubrication/%s.png" % name)
        write_json("models/item/%s.json" % name, {
            "parent": "minecraft:item/generated",
            "textures": {"layer0": "%s:item/lubrication/%s" % (MOD, name)},
        })


if __name__ == "__main__":
    gen_drip_oiler()
    gen_compressed_drip_oiler()
    gen_central_lubricator()
    gen_items()

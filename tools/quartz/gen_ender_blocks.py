#!/usr/bin/env python3
"""Generates the Quartz Q9 (Ender) assets: Ender Lens, Ender Amplifier, Ender Receptacle and Ender Relay.

Usage (from the repo root; needs Pillow): python3 tools/quartz/gen_ender_blocks.py

Writes (a rerun leaves git status clean; nothing here is random):
- textures/item/quartz/ender_lens.png and ender_amplifier.png (+ models/item/<id>.json): a brass-ringed lens with an
  Ender-teal glass, and a brass pole with a teal dish and signal arcs.
- textures/block/quartz/ender_receptacle_{side,top}.png and ender_relay_{front,side,back,top}.png: Create's brass casing
  recoloured with the Ender ramp (0x2A9D86), with a dark portal opening on the receptacle's top, an eye on the relay's
  front and two slot marks on the relay's top.
- models/block/quartz/ender_receptacle.json (a cube), ender_relay.json (a cube whose back is cut 2 pixels shorter, so the
  half shaft shows), their blockstates (the relay's `facing`, facing=south is the unrotated model), item models and loot
  tables (each drops itself).
"""

import sys
from pathlib import Path

sys.path.insert(0, str(Path(__file__).resolve().parent))
import gen_quartz_assets as g  # noqa: E402  (its main() only runs when it is executed itself)
import gen_verdant_blocks as v  # noqa: E402  (brass_casing, box, loot)
from PIL import Image  # noqa: E402

MOD = g.MOD
ENDER = g.hexc("#2A9D86")
DARK = (10, 24, 22, 255)
GLOW = g.mix(ENDER, g.WHITE, 0.45) + (255,)
MID = ENDER + (255,)
DEEP = g.scale(ENDER, 0.45) + (255,)


def casing():
    ramp = g.make_ramp(ENDER, lift=0.03)
    return g.recolour(v.brass_casing(), lambda x, y: ramp)


def put(img, x, y, colour):
    if 0 <= x < img.width and 0 <= y < img.height:
        img.putpixel((x, y), colour)


# ---- Items ------------------------------------------------------------------------------------------------------

def lens_texture():
    img = Image.new("RGBA", (16, 16), (0, 0, 0, 0))
    cx, cy = 7.0, 7.0
    for y in range(16):
        for x in range(16):
            d = ((x - cx) ** 2 + (y - cy) ** 2) ** 0.5
            if d > 6.3:
                continue
            if d > 5.4:
                put(img, x, y, g.BRASS_OUTLINE + (255,))
            elif d > 4.2:
                shade = 3 if x + y < 11 else (2 if x + y < 15 else 1)
                put(img, x, y, g.BRASS[shade] + (255,))
            else:
                t = 0.55 + 0.4 * (1 - (x + y) / 22.0)
                put(img, x, y, g.ramp_colour(g.make_ramp(ENDER, lift=0.05), t) + (255,))
    # glint and a handle to the lower right
    for x, y in ((4, 4), (5, 4), (4, 5)):
        put(img, x, y, g.WHITE + (255,))
    for i in range(3):
        put(img, 11 + i, 11 + i, g.BRASS_OUTLINE + (255,))
        put(img, 12 + i, 11 + i, g.BRASS[1] + (255,))
    put(img, 14, 14, g.BRASS_OUTLINE + (255,))
    put(img, 15, 14, g.BRASS_OUTLINE + (255,))
    return img


def amplifier_texture():
    img = Image.new("RGBA", (16, 16), (0, 0, 0, 0))
    brass, brass_dark, brass_light, outline = g.BRASS[1] + (255,), g.BRASS[0] + (255,), g.BRASS[3] + (255,), g.BRASS_OUTLINE + (255,)
    # base
    for x in range(4, 12):
        put(img, x, 14, outline)
        put(img, x, 13, brass_dark)
        put(img, x, 12, brass)
    for x in range(4, 12):
        put(img, x, 11, brass_light if x < 7 else brass)
    # pole
    for y in range(6, 11):
        put(img, 7, y, brass_light)
        put(img, 8, y, brass)
        put(img, 6, y, outline)
        put(img, 9, y, outline)
    # dish: a teal bowl opening to the upper right, with a tip
    bowl = [(3, 5), (4, 6), (5, 7), (6, 7), (7, 7), (8, 7), (9, 7), (10, 6), (11, 5)]
    for x, y in bowl:
        put(img, x, y, DEEP)
        put(img, x, y - 1, MID)
    for x, y in ((4, 4), (5, 5), (6, 6)):
        put(img, x, y, GLOW)
    for x, y in ((9, 6), (10, 5), (11, 4)):
        put(img, x, y, MID)
    put(img, 7, 4, brass_light)
    put(img, 7, 3, outline)
    # signal arcs
    for x, y in ((9, 2), (10, 1), (11, 1), (12, 2), (12, 3), (13, 3), (14, 4)):
        put(img, x, y, GLOW)
    return img


# ---- Blocks -----------------------------------------------------------------------------------------------------

def receptacle_top():
    img = casing()
    # a dark portal opening 3..12 with a teal rim and a few sparks
    for y in range(2, 14):
        for x in range(2, 14):
            rim = x in (2, 13) or y in (2, 13)
            put(img, x, y, MID if rim else (DEEP if x in (3, 12) or y in (3, 12) else DARK))
    for x, y in ((5, 5), (9, 6), (7, 9), (10, 10), (6, 11), (11, 4)):
        put(img, x, y, GLOW)
    for x, y in ((8, 8), (7, 7), (8, 7)):
        put(img, x, y, MID)
    return img


def receptacle_side():
    img = casing()
    # a dark slit band with teal trim, like a letter box
    for x in range(3, 13):
        put(img, x, 6, MID)
        put(img, x, 7, DARK)
        put(img, x, 8, DARK)
        put(img, x, 9, DEEP)
    return img


def relay_front():
    img = casing()
    # a dark window with an eye: teal iris, dark pupil, glint
    for y in range(3, 13):
        for x in range(3, 13):
            edge = x in (3, 12) or y in (3, 12)
            put(img, x, y, DEEP if edge else DARK)
    for y in range(5, 11):
        for x in range(5, 11):
            d = ((x - 7.5) ** 2 + (y - 7.5) ** 2) ** 0.5
            if d <= 2.9:
                put(img, x, y, MID if d > 1.4 else DARK)
    put(img, 6, 6, GLOW)
    put(img, 10, 5, GLOW)
    put(img, 5, 10, GLOW)
    return img


def relay_back():
    img = casing()
    # a dark collar around the shaft (the shaft itself is drawn by the renderer)
    for y in range(5, 11):
        for x in range(5, 11):
            put(img, x, y, DARK if 6 <= x <= 9 and 6 <= y <= 9 else DEEP)
    return img


def relay_top():
    img = casing()
    # two slot marks for the frequency items, side by side across the facing
    for cx in (3, 13):
        for y in range(6, 11):
            for x in range(cx - 3, cx + 3):
                if x < 0 or x > 15:
                    continue
                edge = x in (cx - 3, cx + 2) or y in (6, 10)
                put(img, x, y, DEEP if edge else DARK)
    return img


def main():
    a = g.ASSETS
    g.item_texture("ender_lens", lens_texture())
    g.item_texture("ender_amplifier", amplifier_texture())

    g.write_png(receptacle_top(), a / "textures/block/quartz/ender_receptacle_top.png")
    g.write_png(receptacle_side(), a / "textures/block/quartz/ender_receptacle_side.png")
    g.write_png(relay_front(), a / "textures/block/quartz/ender_relay_front.png")
    g.write_png(casing(), a / "textures/block/quartz/ender_relay_side.png")
    g.write_png(relay_back(), a / "textures/block/quartz/ender_relay_back.png")
    g.write_png(relay_top(), a / "textures/block/quartz/ender_relay_top.png")

    # Receptacle: a cube with the opening on top.
    cube = {f: "#side" for f in ("north", "east", "south", "west", "down")} | {"up": "#top"}
    g.write_json(a / "models/block/quartz/ender_receptacle.json", {
        "textures": {"side": MOD + ":block/quartz/ender_receptacle_side", "top": MOD + ":block/quartz/ender_receptacle_top",
                     "particle": MOD + ":block/quartz/ender_receptacle_side"},
        "elements": [v.box([0, 0, 0], [16, 16, 16], cube)]})
    g.write_json(a / "blockstates/ender_receptacle.json",
                 {"variants": {"": {"model": MOD + ":block/quartz/ender_receptacle"}}})
    g.write_json(a / "models/item/ender_receptacle.json", {"parent": MOD + ":block/quartz/ender_receptacle"})
    g.write_json(g.DATA / "loot_table/blocks/ender_receptacle.json", v.loot("ender_receptacle"))

    # Relay: front on the south face (facing=south is the unrotated model); the back is cut 2 pixels short so the
    # half shaft shows. Top and bottom use the slot-marked top texture.
    body = {"north": "#back", "south": "#front", "east": "#side", "west": "#side", "up": "#top", "down": "#side"}
    g.write_json(a / "models/block/quartz/ender_relay.json", {
        "textures": {"front": MOD + ":block/quartz/ender_relay_front", "side": MOD + ":block/quartz/ender_relay_side",
                     "back": MOD + ":block/quartz/ender_relay_back", "top": MOD + ":block/quartz/ender_relay_top",
                     "particle": MOD + ":block/quartz/ender_relay_side"},
        "elements": [v.box([0, 0, 2], [16, 16, 16], body)]})
    model = MOD + ":block/quartz/ender_relay"
    g.write_json(a / "blockstates/ender_relay.json", {"variants": {
        "facing=south": {"model": model},
        "facing=west": {"model": model, "y": 90},
        "facing=north": {"model": model, "y": 180},
        "facing=east": {"model": model, "y": 270},
        "facing=up": {"model": model, "x": 90},
        "facing=down": {"model": model, "x": 270}}})
    g.write_json(a / "models/item/ender_relay.json", {"parent": model})
    g.write_json(g.DATA / "loot_table/blocks/ender_relay.json", v.loot("ender_relay"))
    print("wrote %d files" % len(g.written))


if __name__ == "__main__":
    main()

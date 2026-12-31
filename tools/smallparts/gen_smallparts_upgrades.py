#!/usr/bin/env python3
"""Bits & Bobs (chat 2): the item textures and models of the three Machine Upgrades (Pillow).

Run from the repo root:  python3 tools/smallparts/gen_smallparts_upgrades.py   (a rerun changes nothing; run after
`gen_smallparts_textures.py`, whose part icons the Worm Gearset is built from).
  roller_bearing_kit   a steel race ring with a brass cage and eight bright rollers round a titanium hub
  worm_gearset         the steel worm gear scaled down with the steel helical gear meshing at the corner
  seal_kit             a dark rubber ring clamped by a steel collar, with a bright piston ring across the lower right
Writes textures/item/<id>.png and models/item/<id>.json (the models are `item/generated`).
"""
import json
import math
from pathlib import Path

from PIL import Image

ROOT = Path(__file__).resolve().parents[2]
ASSETS = ROOT / "src/main/resources/assets/createevenmorerecipes"
TEX = ASSETS / "textures/item"
MODELS = ASSETS / "models/item"

OUTLINE = (24, 22, 24)
STEEL = [(32, 34, 38), (102, 109, 121), (131, 141, 156), (154, 166, 184)]
BRASS = [(110, 80, 20), (176, 136, 40), (214, 176, 70), (236, 208, 120)]
TITANIUM = [(58, 61, 77), (105, 111, 136), (158, 166, 194), (205, 212, 234)]
RUBBER = [(14, 14, 16), (36, 36, 40), (60, 60, 66), (92, 92, 100)]


def put(img, x, y, rgb):
    if 0 <= x < 16 and 0 <= y < 16:
        img.putpixel((x, y), (*rgb, 255))


def roller_bearing_kit():
    img = Image.new("RGBA", (16, 16), (0, 0, 0, 0))
    cx = cy = 7.5
    for y in range(16):
        for x in range(16):
            d = math.hypot(x - cx, y - cy)
            if 6.2 < d <= 7.5:
                put(img, x, y, OUTLINE)
            elif 5.4 < d <= 6.2:
                put(img, x, y, STEEL[2] if x + y < 15 else STEEL[1])
            elif 3.0 < d <= 5.4:
                put(img, x, y, BRASS[1] if (x + y) % 2 else BRASS[0])      # the cage
            elif 2.4 < d <= 3.0:
                put(img, x, y, STEEL[1])
            elif 1.6 < d <= 2.4:
                put(img, x, y, OUTLINE)
            elif d <= 1.6:
                put(img, x, y, TITANIUM[3] if d <= 0.9 else TITANIUM[2])
    for i in range(8):                                                       # the rollers
        a = i * math.pi / 4 + math.pi / 8
        px, py = round(cx + 4.3 * math.cos(a)), round(cy + 4.3 * math.sin(a))
        put(img, px, py, STEEL[3])
        put(img, px + 1, py, STEEL[2])
    return img


def worm_gearset():
    img = Image.new("RGBA", (16, 16), (0, 0, 0, 0))
    big = Image.open(TEX / "steel_worm_gear.png").convert("RGBA").resize((11, 11), Image.NEAREST)
    small = Image.open(TEX / "steel_helical_gear.png").convert("RGBA").resize((8, 8), Image.NEAREST)
    img.alpha_composite(big, (0, 0))
    img.alpha_composite(small, (8, 8))
    return img


def seal_kit():
    img = Image.new("RGBA", (16, 16), (0, 0, 0, 0))
    cx = cy = 7.5
    for y in range(16):
        for x in range(16):
            d = math.hypot(x - cx, y - cy)
            if 6.4 < d <= 7.6:
                put(img, x, y, OUTLINE)
            elif 4.2 < d <= 6.4:
                put(img, x, y, RUBBER[3] if (x < cx and y < cy) else RUBBER[2] if (x + y) % 3 else RUBBER[1])
            elif 3.2 < d <= 4.2:
                put(img, x, y, STEEL[2] if x + y < 15 else STEEL[1])        # the collar clamping the seal
            elif 2.2 < d <= 3.2:
                put(img, x, y, OUTLINE)
    for i in range(5):                                                       # a piston ring across the lower right
        a = -0.2 + i * 0.28
        put(img, round(cx + 5.6 * math.cos(a)), round(cy + 5.6 * math.sin(a)), STEEL[3])
        put(img, round(cx + 6.4 * math.cos(a)), round(cy + 6.4 * math.sin(a)), STEEL[2])
    return img


ITEMS = {"roller_bearing_kit": roller_bearing_kit, "worm_gearset": worm_gearset, "seal_kit": seal_kit}


def write_if_changed(path, data):
    if not path.exists() or path.read_bytes() != data:
        path.write_bytes(data)


def main():
    import io
    for name, make in ITEMS.items():
        buf = io.BytesIO()
        make().save(buf, format="PNG", optimize=True)
        write_if_changed(TEX / (name + ".png"), buf.getvalue())
        model = {"parent": "minecraft:item/generated", "textures": {"layer0": "createevenmorerecipes:item/" + name}}
        write_if_changed(MODELS / (name + ".json"), (json.dumps(model, indent=2) + "\n").encode())
    print("gen_smallparts_upgrades: %d upgrades" % len(ITEMS))


if __name__ == "__main__":
    main()

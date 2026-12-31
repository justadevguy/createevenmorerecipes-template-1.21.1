#!/usr/bin/env python3
"""Generates the Machine Upgrade item textures + item models. Never hand-edit the PNGs/JSON; rerun this.

Usage (from the repo root, needs Pillow):  python3 tools/hardware/gen_upgrade_textures.py

Bearing kits: a ring of balls in bronze / steel / fortified / titanium colours (the steel kit has a bronze hub: it is built from the bronze kit; the fortified and titanium ones a steel hub, the Carbon Steel one a titanium hub, the Cryosteel one a carbon steel hub). Cryosteel chat 5 adds the Cryosteel kit and gearset, the Superconducting Gearset (a Cryosteel gear meshing a Superconducting Coil) and the Cryo Spring Loader.
Gearsets: the mod's steel / hardened steel gear scaled down, with a small second gear meshing at the corner.
Spring loaders: a coil spring on a casing block (andesite for the plain one, brass + steel coil for the advanced one).
Flywheel Upgrade: a graphite (Cast Iron) flywheel disc with a bronze hub, spokes and a heavy rim.
Output: textures/item/<id>.png and models/item/<id>.json for the seven upgrades.
"""

import json
import math
from pathlib import Path

from PIL import Image

ROOT = Path(__file__).resolve().parent.parent.parent
ASSETS = ROOT / "src/main/resources/assets/createevenmorerecipes"
TEX = ASSETS / "textures/item"
MODELS = ASSETS / "models/item"

OUTLINE = (24, 22, 24)
BRONZE = [(93, 51, 15), (164, 89, 22), (196, 118, 48), (214, 148, 90)]
STEEL = [(32, 34, 38), (102, 109, 121), (131, 141, 156), (154, 166, 184)]
TITANIUM = [(58, 61, 77), (105, 111, 136), (158, 166, 194), (205, 212, 234)]
CARBON = [(18, 22, 34), (36, 46, 68), (60, 76, 108), (154, 174, 206)]  # the Carbon Steel ramp of the alloy generators
CRYO = [(30, 58, 82), (78, 132, 168), (168, 220, 240), (232, 248, 255)]  # the Cryosteel ramp of the alloy generators
FORTIFIED = [(16, 32, 34), (32, 68, 72), (62, 122, 122), (166, 212, 206)]  # the Fortified Steel ramp of the alloy generators
ANDESITE = [(70, 68, 66), (118, 114, 108), (150, 145, 136), (176, 170, 160)]
BRASS = [(110, 80, 20), (176, 136, 40), (214, 176, 70), (236, 208, 120)]
IRON = [(46, 46, 50), (107, 107, 112), (169, 169, 173), (236, 236, 236)]


def put(img, x, y, rgb):
    if 0 <= x < 16 and 0 <= y < 16:
        img.putpixel((x, y), (*rgb, 255))


def ring(palette, hub):
    img = Image.new("RGBA", (16, 16), (0, 0, 0, 0))
    cx = cy = 7.5
    for y in range(16):
        for x in range(16):
            d = math.hypot(x - cx, y - cy)
            if 6.2 < d <= 7.4:
                put(img, x, y, OUTLINE)
            elif 3.4 < d <= 6.2:
                put(img, x, y, palette[1] if (x + y) % 2 else palette[2])
            elif 2.2 < d <= 3.4:
                put(img, x, y, OUTLINE)
            elif d <= 2.2:
                put(img, x, y, hub[2] if d > 1 else hub[3])
    # balls: eight bright dots on the ring
    for i in range(8):
        a = i * math.pi / 4 + math.pi / 8
        put(img, round(cx + 4.8 * math.cos(a)), round(cy + 4.8 * math.sin(a)), palette[3])
    return img


def gearset(big_name, small_name):
    img = Image.new("RGBA", (16, 16), (0, 0, 0, 0))
    big = Image.open(TEX / f"{big_name}.png").convert("RGBA").resize((11, 11), Image.NEAREST)
    small = Image.open(TEX / f"{small_name}.png").convert("RGBA").resize((8, 8), Image.NEAREST)
    img.alpha_composite(big, (0, 0))
    img.alpha_composite(small, (8, 8))
    return img


def spring_loader(base, coil):
    img = Image.new("RGBA", (16, 16), (0, 0, 0, 0))
    for y in range(10, 15):  # casing block
        for x in range(2, 14):
            edge = x in (2, 13) or y in (10, 14)
            put(img, x, y, OUTLINE if edge else base[2] if y == 11 else base[1] if (x + y) % 5 else base[0])
    for x in (4, 11):  # bolts
        put(img, x, 12, base[3])
    for y in range(1, 10):  # coil: a zigzag wound around a rod, loops every 3 rows
        phase = (y % 3)
        for x in range(5, 11):
            if phase == 1 and 5 <= x <= 10:
                put(img, x, y, coil[2] if x < 8 else coil[1])
            elif phase == 0 and x in (5, 6, 9, 10):
                put(img, x, y, coil[1] if x < 8 else coil[0])
            elif phase == 2 and x in (6, 7, 8, 9):
                put(img, x, y, coil[1])
        if phase == 1:
            put(img, 5, y, OUTLINE)
            put(img, 10, y, OUTLINE)
    return img


GRAPHITE = [(22, 24, 28), (52, 56, 62), (82, 88, 96), (118, 126, 136)]


def flywheel():
    """A graphite disc: dark rim ring, lighter body with six cut-out holes, bronze hub, highlight on the upper left."""
    img = Image.new("RGBA", (16, 16), (0, 0, 0, 0))
    cx = cy = 7.5
    for y in range(16):
        for x in range(16):
            d = math.hypot(x - cx, y - cy)
            if 6.4 < d <= 7.6:
                put(img, x, y, OUTLINE)
            elif 5.2 < d <= 6.4:
                put(img, x, y, GRAPHITE[3] if (x < cx and y < cy) else GRAPHITE[2] if (x + y) % 3 else GRAPHITE[1])
            elif 2.6 < d <= 5.2:
                put(img, x, y, GRAPHITE[1] if (x + y) % 2 else GRAPHITE[0])
            elif 1.6 < d <= 2.6:
                put(img, x, y, OUTLINE)
            elif d <= 1.6:
                put(img, x, y, BRONZE[3] if d <= 0.8 else BRONZE[2])
    for i in range(6):  # lightening holes between the spokes
        a = i * math.pi / 3 + math.pi / 6
        put(img, round(cx + 3.9 * math.cos(a)), round(cy + 3.9 * math.sin(a)), OUTLINE)
    return img


ITEMS = {
    "bronze_bearing_kit": lambda: ring(BRONZE, BRONZE),
    "steel_bearing_kit": lambda: ring(STEEL, BRONZE),
    "fortified_steel_bearing_kit": lambda: ring(FORTIFIED, STEEL),
    "titanium_bearing_kit": lambda: ring(TITANIUM, STEEL),
    "carbon_steel_bearing_kit": lambda: ring(CARBON, TITANIUM),
    "cryosteel_bearing_kit": lambda: ring(CRYO, CARBON),
    "steel_gearset": lambda: gearset("steel_gear", "steel_gear"),
    "hardened_gearset": lambda: gearset("hardened_steel_gear", "steel_gear"),
    "fortified_steel_gearset": lambda: gearset("fortified_steel_gear", "steel_gear"),
    "titanium_gearset": lambda: gearset("titanium_gear", "steel_gear"),
    "carbon_steel_gearset": lambda: gearset("carbon_steel_gear", "titanium_gear"),
    "cryosteel_gearset": lambda: gearset("cryosteel_gear", "carbon_steel_gear"),
    "superconducting_gearset": lambda: gearset("cryosteel_gear", "superconducting_coil"),
    "spring_loader": lambda: spring_loader(ANDESITE, IRON),
    "advanced_spring_loader": lambda: spring_loader(BRASS, STEEL),
    "cryo_spring_loader": lambda: spring_loader(CRYO, CRYO),
    "superconducting_bearing_kit": lambda: ring(CRYO, TITANIUM),  # Deep Freeze chat 4
    "cryo_cutting_blade": lambda: gearset("cryo_treated_saw_blade", "cryosteel_gear"),
    "flywheel_upgrade": flywheel,
}


def main():
    MODELS.mkdir(parents=True, exist_ok=True)
    for name, make in ITEMS.items():
        make().save(TEX / f"{name}.png")
        model = {"parent": "minecraft:item/generated", "textures": {"layer0": f"createevenmorerecipes:item/{name}"}}
        (MODELS / f"{name}.json").write_text(json.dumps(model, indent=2) + "\n")


if __name__ == "__main__":
    main()

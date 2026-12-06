#!/usr/bin/env python3
"""Generates the Infrastructure update's I1 textures: the Bronze Casing, in bronze.

Usage (from the repo root, needs Pillow):

    python3 tools/infrastructure/gen_bronze_casing.py

Every Steel Casing texture (this mod's own, from the Kinetic tier) is recoloured onto the Bronze ramp
(#5D330F > #754112 > #A45916 > #D6945A > #D5B08F): each opaque pixel's luminance, stretched to the source's own min/max, picks a
colour, so the casing's frame, panel and the connected-texture sheet's tiles keep their shading. The Steel textures are
all grey (no brass or wood left), so one ramp is enough. A rerun is deterministic and leaves git status clean.

  block/steel_casing                         > block/infrastructure/bronze_casing
  block/steel_casing_connected               > block/infrastructure/bronze_casing_connected      (128x128 CT sheet)
  block/steel_casing_end                     > block/infrastructure/bronze_casing_end
  block/steel_casing_opening                 > block/infrastructure/bronze_casing_opening
  block/steel_encased_cogwheel_side          > block/infrastructure/bronze_encased_cogwheel_side
  block/steel_encased_cogwheel_side_connected> block/infrastructure/bronze_encased_cogwheel_side_connected
"""

from pathlib import Path

from PIL import Image

ROOT = Path(__file__).resolve().parent.parent.parent
TEX = ROOT / "src/main/resources/assets/createevenmorerecipes/textures/block"
OUT = TEX / "infrastructure"

BRONZE = [(0.0, (0x5D, 0x33, 0x0F)), (1 / 4, (0x75, 0x41, 0x12)), (2 / 4, (0xA4, 0x59, 0x16)), (3 / 4, (0xD6, 0x94, 0x5A)), (1.0, (0xD5, 0xB0, 0x8F))]

NAMES = ["casing", "casing_connected", "casing_end", "casing_opening",
         "encased_cogwheel_side", "encased_cogwheel_side_connected"]


def luminance(rgb):
    r, g, b = rgb[:3]
    return (0.299 * r + 0.587 * g + 0.114 * b) / 255.0


def ramp_colour(ramp, t):
    t = max(0.0, min(1.0, t))
    for (p0, c0), (p1, c1) in zip(ramp, ramp[1:]):
        if t <= p1:
            f = (t - p0) / (p1 - p0) if p1 > p0 else 0.0
            return tuple(round(a + (b - a) * f) for a, b in zip(c0, c1))
    return ramp[-1][1]


def recolour(img, ramp):
    img = img.convert("RGBA")
    src = img.load()
    lums = [luminance(src[x, y]) for y in range(img.height) for x in range(img.width) if src[x, y][3] > 0]
    lo, hi = min(lums), max(lums)
    out = Image.new("RGBA", img.size, (0, 0, 0, 0))
    px = out.load()
    for y in range(img.height):
        for x in range(img.width):
            p = src[x, y]
            if p[3] == 0:
                continue
            px[x, y] = ramp_colour(ramp, (luminance(p) - lo) / ((hi - lo) or 1.0)) + (p[3],)
    return out


def main():
    OUT.mkdir(parents=True, exist_ok=True)
    for name in NAMES:
        recolour(Image.open(TEX / f"steel_{name}.png"), BRONZE).save(OUT / f"bronze_{name}.png")
        print("wrote block/infrastructure/bronze_" + name + ".png")


if __name__ == "__main__":
    main()

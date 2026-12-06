#!/usr/bin/env python3
"""Generates the Foundry update's F9b textures: the Cast Iron Casing, in graphite.

Usage (from the repo root, needs Pillow):

    python3 tools/foundry/gen_cast_iron_casing.py

Every Steel Casing texture (this mod's own, from the Kinetic tier) is recoloured onto the Cast Iron graphite ramp
(#1E1F22 > #3B3D42 > #55585E > #7A7E86): each opaque pixel's luminance, stretched to the source's own min/max, picks a
colour, so the casing's frame, panel and the connected-texture sheet's tiles keep their shading. The Steel textures are
all grey (no brass or wood left), so one ramp is enough. A rerun is deterministic and leaves git status clean.

  block/steel_casing                         > block/cast_iron_casing
  block/steel_casing_connected               > block/cast_iron_casing_connected      (128x128 CT sheet)
  block/steel_casing_end                     > block/cast_iron_casing_end
  block/steel_casing_opening                 > block/cast_iron_casing_opening
  block/steel_encased_cogwheel_side          > block/cast_iron_encased_cogwheel_side
  block/steel_encased_cogwheel_side_connected> block/cast_iron_encased_cogwheel_side_connected
"""

from pathlib import Path

from PIL import Image

ROOT = Path(__file__).resolve().parent.parent.parent
TEX = ROOT / "src/main/resources/assets/createevenmorerecipes/textures/block"

GRAPHITE = [(0.0, (0x1E, 0x1F, 0x22)), (1 / 3, (0x3B, 0x3D, 0x42)), (2 / 3, (0x55, 0x58, 0x5E)), (1.0, (0x7A, 0x7E, 0x86))]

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
    for name in NAMES:
        recolour(Image.open(TEX / f"steel_{name}.png"), GRAPHITE).save(TEX / f"cast_iron_{name}.png")
        print("wrote block/cast_iron_" + name + ".png")


if __name__ == "__main__":
    main()

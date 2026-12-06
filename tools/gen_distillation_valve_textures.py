#!/usr/bin/env python3
"""Generates the Draw-off Valve Segment's block textures from the Distillation Segment's own.

Usage (from the repo root, needs Pillow):

    python3 tools/gen_distillation_valve_textures.py

  valve_front  from block/distillation/segment_side.png: the sight glass is cut away and a round valve port (a bolted
               flange ring around a dark opening with a short pipe collar) is drawn in the middle of the shell. Used
               by the front (north) face of the core; the other sides keep segment_side.
  valve_wheel  from block/distillation/segment_cap.png: the flange bands mapped onto a rust-red ramp, for the
               handwheel's spokes and stub (fully opaque, so no cutout render type is needed).

The sources are committed PNGs of this mod, so a run is repeatable; the outputs are committed too.
"""

from pathlib import Path

from PIL import Image

from gen_industry_textures import luminance, ramp_colour

ROOT = Path(__file__).resolve().parent.parent
DISTILLATION = ROOT / "src/main/resources/assets/createevenmorerecipes/textures/block/distillation"

DARK = (32, 34, 38, 255)
RIVET_HI = (154, 166, 184, 255)
FLANGE = [(0.0, (70, 76, 86)), (1.0, (138, 150, 168))]
WHEEL = [(0.0, (92, 22, 16)), (0.5, (160, 44, 28)), (1.0, (214, 96, 52))]


def valve_front():
    img = Image.open(DISTILLATION / "segment_side.png").convert("RGBA")
    shell = img.copy()
    px = shell.load()
    src = img.load()
    # Cut the sight glass away: the shell's plain steel is the column next to it.
    for y in range(3, 13):
        for x in (7, 8, 9):
            px[x, y] = src[6, y]
    # The port: centre (8, 8) of the shell's u 2..14 span.
    cx, cy = 7.5, 7.5
    for y in range(16):
        for x in range(16):
            d = ((x - cx) ** 2 + (y - cy) ** 2) ** 0.5
            if d <= 2.6:
                px[x, y] = (14, 14, 16, 255)
            elif d <= 3.6:
                px[x, y] = DARK
            elif d <= 5.6:
                px[x, y] = ramp_colour(FLANGE, 0.35 + 0.65 * (1.0 - (d - 3.6) / 2.0)) + (255,)
            elif d <= 6.3:
                px[x, y] = DARK
    # Four bolts on the flange ring.
    for bx, by in ((4, 4), (11, 4), (4, 11), (11, 11)):
        px[bx, by] = RIVET_HI
    return shell


def valve_wheel():
    cap = Image.open(DISTILLATION / "segment_cap.png").convert("RGBA")
    out = Image.new("RGBA", cap.size)
    px = out.load()
    src = cap.load()
    lo = min(luminance(src[x, y]) for y in range(16) for x in range(16))
    hi = max(luminance(src[x, y]) for y in range(16) for x in range(16))
    span = max(hi - lo, 1e-6)
    for y in range(16):
        for x in range(16):
            t = (luminance(src[x, y]) - lo) / span
            px[x, y] = ramp_colour(WHEEL, t) + (255,)
    return out


if __name__ == "__main__":
    valve_front().save(DISTILLATION / "valve_front.png")
    valve_wheel().save(DISTILLATION / "valve_wheel.png")

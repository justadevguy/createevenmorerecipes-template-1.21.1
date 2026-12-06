#!/usr/bin/env python3
"""Generates the Compressed Distillation Column and Segment block textures.

Usage (from the repo root, needs Pillow):

    python3 tools/gen_compressed_distillation_textures.py

Each `textures/block/distillation/<name>.png` of the plain Distillation Column / Segment is recoloured into
`textures/block/distillation/compressed_<name>.png`: its luminance (stretched over the range of all five textures, so
the parts keep their relative brightness) is mapped onto the ember ramp of `block/blazesteel_sheet_block.png`, the
look every Compressed Industry machine uses (see `gen_industry_textures.py`, which does the same for the Compressed
Steel Crucible). Alpha is kept. The sources are committed PNGs of this mod, so a run is repeatable and leaves
`git status` clean.
"""

from pathlib import Path

from PIL import Image

ROOT = Path(__file__).resolve().parent.parent
BLOCKS = ROOT / "src/main/resources/assets/createevenmorerecipes/textures/block"
DISTILLATION = BLOCKS / "distillation"
NAMES = ("column_side", "column_top", "segment_cap", "segment_side", "segment_top")


def luminance(rgb):
    r, g, b = rgb[:3]
    return (0.299 * r + 0.587 * g + 0.114 * b) / 255.0


def ember_ramp():
    """The distinct colours of the Blazesteel sheet block, darkest first, evenly spaced over 0..1."""
    img = Image.open(BLOCKS / "blazesteel_sheet_block.png").convert("RGBA")
    colours = sorted({p[:3] for p in img.getdata() if p[3] > 0}, key=luminance)
    return [(i / (len(colours) - 1), c) for i, c in enumerate(colours)]


def ramp_colour(ramp, t):
    t = max(0.0, min(1.0, t))
    for (p0, c0), (p1, c1) in zip(ramp, ramp[1:]):
        if t <= p1:
            f = (t - p0) / (p1 - p0) if p1 > p0 else 0.0
            return tuple(round(a + (b - a) * f) for a, b in zip(c0, c1))
    return ramp[-1][1]


def main():
    ramp = ember_ramp()
    sources = {name: Image.open(DISTILLATION / (name + ".png")).convert("RGBA") for name in NAMES}
    lums = [luminance(p) for img in sources.values() for p in img.getdata() if p[3] > 0]
    lo, hi = min(lums), max(lums)
    span = (hi - lo) or 1.0
    for name, img in sources.items():
        out = Image.new("RGBA", img.size)
        src, px = img.load(), out.load()
        for y in range(img.height):
            for x in range(img.width):
                p = src[x, y]
                if p[3] == 0:
                    px[x, y] = (0, 0, 0, 0)
                else:
                    px[x, y] = ramp_colour(ramp, (luminance(p) - lo) / span) + (p[3],)
        out.save(DISTILLATION / ("compressed_" + name + ".png"))


if __name__ == "__main__":
    main()

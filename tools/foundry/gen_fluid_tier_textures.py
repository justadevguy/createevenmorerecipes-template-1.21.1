#!/usr/bin/env python3
"""Foundry F2: textures of the Cast Iron and Compressed Cast Iron fluid tiers and the Cast Iron Canister.

Usage (from the repo root, needs Pillow):

    python3 tools/foundry/gen_fluid_tier_textures.py

Every texture of the Steel fluid blocks (`block/steel_{fluid_tank,fluid_pipe,steam_engine}/`) and of the Compressed
Steel ones, and `item/steel_canister.png`, is recoloured onto the graphite ramp of the Cast Iron tier
(`#1E1F22` shadow, `#3B3D42`, `#55585E`, `#7A7E86` highlight, slightly blue-cool): the luminance of every GREY pixel
(channel spread of at most 40) is stretched over the 1st to 99th percentile of all grey pixels of the set (so the
textures of one set keep their relative brightness, which matters for the connected-texture sheets) and mapped onto the
ramp. Pixels with colour (the brass accents, the valve's and smart pipe's coloured parts) and alpha are kept.
The sources are committed PNGs of this mod, so a run is deterministic and leaves `git status` clean.
Names: `block/steel_X/` -> `block/cast_iron_X/`, `block/compressed_steel_X/` -> `block/compressed_cast_iron_X/`,
`item/steel_canister.png` -> `item/cast_iron_canister.png`.
"""

from pathlib import Path

from PIL import Image

ROOT = Path(__file__).resolve().parent.parent.parent
TEXTURES = ROOT / "src/main/resources/assets/createevenmorerecipes/textures"
FOLDERS = ("fluid_tank", "fluid_pipe", "steam_engine")
#: Channel spread up to which a pixel counts as grey (the Steel textures are slightly blue, spread up to 32).
GREY_SPREAD = 40
RAMP = [(0.0, (0x1E, 0x1F, 0x22)), (1 / 3, (0x3B, 0x3D, 0x42)), (2 / 3, (0x55, 0x58, 0x5E)), (1.0, (0x7A, 0x7E, 0x86))]


def luminance(rgb):
    r, g, b = rgb[:3]
    return (0.299 * r + 0.587 * g + 0.114 * b) / 255.0


def is_grey(p):
    return max(p[:3]) - min(p[:3]) <= GREY_SPREAD


def ramp_colour(t):
    t = max(0.0, min(1.0, t))
    for (p0, c0), (p1, c1) in zip(RAMP, RAMP[1:]):
        if t <= p1:
            f = (t - p0) / (p1 - p0)
            return tuple(round(a + (b - a) * f) for a, b in zip(c0, c1))
    return RAMP[-1][1]


def recolour_set(pairs):
    """pairs: [(source path, target path)]. Writes every target."""
    images = [(Image.open(src).convert("RGBA"), dst) for src, dst in pairs]
    lums = sorted(luminance(p) for img, _ in images for p in img.getdata() if p[3] > 0 and is_grey(p))
    lo = lums[int(len(lums) * 0.01)]
    hi = lums[min(len(lums) - 1, int(len(lums) * 0.99))]
    span = (hi - lo) or 1.0
    for img, dst in images:
        out = Image.new("RGBA", img.size)
        src_px, px = img.load(), out.load()
        for y in range(img.height):
            for x in range(img.width):
                p = src_px[x, y]
                if p[3] > 0 and is_grey(p):
                    px[x, y] = ramp_colour((luminance(p) - lo) / span) + (p[3],)
                else:
                    px[x, y] = p
        dst.parent.mkdir(parents=True, exist_ok=True)
        out.save(dst)


def main():
    plain, compressed = [], []
    for folder in FOLDERS:
        for src in sorted((TEXTURES / "block" / ("steel_" + folder)).glob("*.png")):
            plain.append((src, TEXTURES / "block" / ("cast_iron_" + folder) / src.name))
        for src in sorted((TEXTURES / "block" / ("compressed_steel_" + folder)).glob("*.png")):
            compressed.append((src, TEXTURES / "block" / ("compressed_cast_iron_" + folder) / src.name))
    plain.append((TEXTURES / "item/steel_canister.png", TEXTURES / "item/cast_iron_canister.png"))
    recolour_set(plain)
    recolour_set(compressed)
    print("wrote %d + %d textures" % (len(plain), len(compressed)))


if __name__ == "__main__":
    main()

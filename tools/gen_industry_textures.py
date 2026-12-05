#!/usr/bin/env python3
"""Generates the Industry update's item textures by recolouring this mod's own steel and Blazesteel textures.

Usage (from the repo root, needs Pillow):

    python3 tools/gen_industry_textures.py

  hardened_steel_sheet / hardened_steel_gear  from item/steel_sheet.png / item/steel_gear.png: the steel's shading
                                              mapped onto a darker, bluish tempered-steel ramp, plus a faint heat-tint
                                              sheen (straw on the brightest pixels, violet-blue on the next band, in a
                                              diagonal so it reads as light across the metal).
  blazesteel_rod                              from item/steel_rod.png: luminance mapped onto Blazesteel's ember ramp,
                                              taken from item/blazesteel_sheet.png (the same colours as its other
                                              items).

The sources are committed PNGs of this mod, so a run is repeatable; the outputs are committed too. Later stages add
entries here when they add parts.
"""

from pathlib import Path

from PIL import Image

ROOT = Path(__file__).resolve().parent.parent
ITEMS = ROOT / "src/main/resources/assets/createevenmorerecipes/textures/item"

# Tempered steel: a darker, bluer grey than Steel (position 0..1, (r, g, b)).
HARDENED = [(0.0, (14, 18, 28)), (0.35, (38, 48, 68)), (0.7, (74, 90, 120)), (1.0, (146, 166, 198))]
STRAW = (214, 178, 96)      # the colour of steel heated to ~230 C
TEMPER_BLUE = (92, 120, 196)  # and of steel tempered at ~300 C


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


def ramp_from_image(path):
    """A ramp from an image's distinct opaque colours, darkest first, evenly spaced."""
    img = Image.open(path).convert("RGBA")
    colours = sorted({p[:3] for p in img.getdata() if p[3] > 0}, key=luminance)
    return [(i / (len(colours) - 1), c) for i, c in enumerate(colours)]


def mix(a, b, f):
    return tuple(round(x + (y - x) * f) for x, y in zip(a, b))


def recolour(img, ramp, sheen=False):
    """Maps each opaque pixel's luminance (stretched over the image's own range) onto the ramp; alpha is kept. With
    `sheen`, the brightest pixels pick up a faint temper tint along a diagonal band."""
    img = img.convert("RGBA")
    lums = [luminance(p) for p in img.getdata() if p[3] > 0]
    lo, hi = min(lums), max(lums)
    span = (hi - lo) or 1.0
    out = Image.new("RGBA", img.size)
    src, px = img.load(), out.load()
    for y in range(img.height):
        for x in range(img.width):
            p = src[x, y]
            if p[3] == 0:
                px[x, y] = (0, 0, 0, 0)
                continue
            t = (luminance(p) - lo) / span
            c = ramp_colour(ramp, t)
            if sheen and t > 0.45:
                band = (x + y) % 8
                tint = STRAW if band < 3 else TEMPER_BLUE if band < 6 else None
                if tint:
                    c = mix(c, tint, 0.16 * (t - 0.3))
            px[x, y] = c + (p[3],)
    return out


def main():
    for src, dst in (("steel_sheet", "hardened_steel_sheet"), ("steel_gear", "hardened_steel_gear")):
        recolour(Image.open(ITEMS / (src + ".png")), HARDENED, sheen=True).save(ITEMS / (dst + ".png"))
    ember = ramp_from_image(ITEMS / "blazesteel_sheet.png")
    recolour(Image.open(ITEMS / "steel_rod.png"), ember).save(ITEMS / "blazesteel_rod.png")


# ---- Stage 2: Distillation Column ---------------------------------------------------------------------------------
# Block textures under block/distillation/, drawn over this mod's steel textures (block/steel_casing.png,
# block/steel_polished.png):
#   column_side    the base: the steel casing with a firebox grate glowing ember orange in its lower half.
#   column_top     the casing with the round collar the first segment sits in.
#   segment_side   a column shell (polished steel; the model uses u 2..14) with dark seams, rivets and a narrow
#                  sight glass, so a stack reads as one tall column.
#   segment_cap    the flanges and the tray ring (steel casing edge colours).
#   segment_top    the cap's top: a vapour vent.

BLOCKS = ROOT / "src/main/resources/assets/createevenmorerecipes/textures/block"
DISTILLATION = BLOCKS / "distillation"

EMBER = [(0.0, (60, 14, 6)), (0.4, (168, 52, 12)), (0.75, (236, 128, 34)), (1.0, (255, 214, 120))]
GLASS = [(0.0, (46, 70, 86)), (1.0, (168, 214, 232))]
DARK = (32, 34, 38, 255)
RIVET_HI = (154, 166, 184, 255)
RIVET_LO = (54, 58, 64, 255)


def distillation_textures():
    DISTILLATION.mkdir(parents=True, exist_ok=True)
    casing = Image.open(BLOCKS / "steel_casing.png").convert("RGBA")
    polished = Image.open(BLOCKS / "steel_polished.png").convert("RGBA")

    # column_side: a grate in the casing's inner panel (x 3..12, y 8..12), bars every other column.
    side = casing.copy()
    px = side.load()
    for y in range(8, 13):
        for x in range(3, 13):
            if x % 2 == 0:
                px[x, y] = DARK
            else:
                t = (y - 8) / 4.0
                px[x, y] = ramp_colour(EMBER, 0.35 + 0.6 * t) + (255,)
    for x in range(3, 13):
        px[x, 7] = DARK
        px[x, 13] = RIVET_LO
    side.save(DISTILLATION / "column_side.png")

    # column_top: a round collar (radius 6 rim, radius 4 opening) in the casing.
    top = casing.copy()
    px = top.load()
    for y in range(16):
        for x in range(16):
            d = ((x - 7.5) ** 2 + (y - 7.5) ** 2) ** 0.5
            if d <= 4.2:
                px[x, y] = (24, 25, 28, 255) if d > 3.2 else (14, 14, 16, 255)
            elif d <= 6.2:
                px[x, y] = RIVET_HI if (x + y) % 5 == 0 else (110, 120, 134, 255)
    top.save(DISTILLATION / "column_top.png")

    # segment_side: polished steel shell in u 2..14, seams at its edges, a rivet row, a sight glass.
    seg = polished.copy()
    px = seg.load()
    for y in range(16):
        px[2, y] = DARK
        px[13, y] = (60, 64, 72, 255)
        for x in (0, 1, 14, 15):
            px[x, y] = (54, 58, 64, 255)
    for x in range(3, 13):
        if x % 3 == 0:
            px[x, 1] = RIVET_HI
            px[x, 14] = RIVET_HI
    for y in range(3, 13):
        px[7, y] = DARK
        px[9, y] = DARK
        px[8, y] = ramp_colour(GLASS, 1.0 - (y - 3) / 9.0) + (255,)
    px[8, 2] = DARK
    px[8, 13] = DARK
    seg.save(DISTILLATION / "segment_side.png")

    # segment_cap: the casing's border colours as a plain banded flange.
    cap = Image.new("RGBA", (16, 16))
    px = cap.load()
    src = casing.load()
    for y in range(16):
        for x in range(16):
            band = y % 4
            base = src[x, 0] if band == 0 else src[x, 1] if band in (1, 2) else src[x, 15]
            px[x, y] = base[:3] + (255,)
    cap.save(DISTILLATION / "segment_cap.png")

    # segment_top: the cap's top face, a vent grille in a ring.
    vent = cap.copy()
    px = vent.load()
    for y in range(16):
        for x in range(16):
            d = ((x - 7.5) ** 2 + (y - 7.5) ** 2) ** 0.5
            if d <= 4.5:
                px[x, y] = DARK if y % 2 == 0 else (70, 76, 86, 255)
            elif d <= 5.5:
                px[x, y] = RIVET_HI
    vent.save(DISTILLATION / "segment_top.png")


if __name__ == "__main__":
    main()
    distillation_textures()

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


# ---- Stage 3: Cryo Chiller, Red-hot Steel Sheet, Asphalt ---------------------------------------------------------------

BLOCKS = ROOT / "src/main/resources/assets/createevenmorerecipes/textures/block"

# Red-hot steel: the sheet's shading mapped onto a glowing ramp, white-hot at the highlights.
RED_HOT = [(0.0, (60, 8, 4)), (0.35, (168, 34, 10)), (0.7, (240, 112, 24)), (1.0, (255, 226, 150))]
# Frosted steel for the Cryo Chiller's frame, and its frozen vessel.
FROST_STEEL = [(0.0, (22, 38, 54)), (0.5, (70, 110, 142)), (1.0, (178, 216, 238))]
ICE_VESSEL = [(0.0, (60, 120, 176)), (0.5, (126, 190, 232)), (1.0, (226, 246, 255))]


def stage3_textures():
    import random
    recolour(Image.open(ITEMS / "steel_sheet.png"), RED_HOT).save(ITEMS / "red_hot_steel_sheet.png")

    out = BLOCKS / "cryo_chiller"
    out.mkdir(parents=True, exist_ok=True)
    steel_block = Image.open(BLOCKS / "steel_sheet_block.png")
    recolour(steel_block, FROST_STEEL).save(out / "casing.png")
    recolour(steel_block, ICE_VESSEL).save(out / "vessel.png")
    recolour(Image.open(ITEMS / "steel_sheet.png"), ICE_VESSEL).save(out / "blade.png")

    # Asphalt: dark grey with fine light aggregate specks (fixed seed, so a run is repeatable).
    rng = random.Random(3030)
    img = Image.new("RGBA", (16, 16))
    px = img.load()
    for y in range(16):
        for x in range(16):
            base = rng.choice((34, 36, 38, 40, 42))
            px[x, y] = (base, base, base + 2, 255)
    for _ in range(34):
        x, y = rng.randrange(16), rng.randrange(16)
        v = rng.choice((96, 112, 128, 150))
        px[x, y] = (v, v, v + 4, 255)
    for _ in range(10):
        x, y = rng.randrange(16), rng.randrange(16)
        px[x, y] = (22, 22, 24, 255)
    img.save(BLOCKS / "asphalt.png")


def main():
    for src, dst in (("steel_sheet", "hardened_steel_sheet"), ("steel_gear", "hardened_steel_gear")):
        recolour(Image.open(ITEMS / (src + ".png")), HARDENED, sheen=True).save(ITEMS / (dst + ".png"))
    ember = ramp_from_image(ITEMS / "blazesteel_sheet.png")
    recolour(Image.open(ITEMS / "steel_rod.png"), ember).save(ITEMS / "blazesteel_rod.png")
    stage3_textures()


if __name__ == "__main__":
    main()

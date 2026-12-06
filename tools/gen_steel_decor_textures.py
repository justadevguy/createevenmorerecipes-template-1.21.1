#!/usr/bin/env python3
"""Generates the steel decor textures (Distillation update) and the two paraffin textures.

Usage (from the repo root, needs Pillow):

    python3 tools/gen_steel_decor_textures.py

Steel decor, drawn in the five colours of this mod's textures/block/steel_sheet_block.png (so they match the steel
casing and sheet blocks), written to textures/block/steel_decor/:
  steel_grating.png       full block: 2 px bars in a grid (columns/rows 0-1, 5-6, 9-10, 14-15), transparent holes.
  steel_catwalk.png       walkable plate top and bottom: 1 px frame and bars, wide cross bar, transparent holes.
  steel_catwalk_plate.png solid riveted plate: the sides of the catwalk, the stairs' risers.
  steel_railing.png       solid brushed steel for the railing's posts and bars.
  steel_ladder.png        two rails and four rungs on transparency (block and item sprite of the Steel Ladder).

Paraffin (a model for them is added by the Distillation update):
  textures/item/paraffin_wax.png    a cream wax bar item.
  textures/block/paraffin_block.png a cream wax block with soft, subtle layering.

Every pixel comes from a hash (no random), so a rerun leaves git status clean.
"""

from pathlib import Path

from PIL import Image, ImageDraw

ROOT = Path(__file__).resolve().parent.parent
TEX = ROOT / "src/main/resources/assets/createevenmorerecipes/textures"
BLOCKS = TEX / "block"
DECOR = BLOCKS / "steel_decor"


def luminance(rgb):
    r, g, b = rgb[:3]
    return 0.299 * r + 0.587 * g + 0.114 * b


def steel_ramp():
    """The five steel sheet block colours, darkest first."""
    img = Image.open(BLOCKS / "steel_sheet_block.png").convert("RGBA")
    return sorted({p[:3] for p in img.getdata() if p[3] > 0}, key=luminance)


def noise(x, y, salt=0):
    """A repeatable 0..1 value per pixel."""
    n = (x * 73856093) ^ (y * 19349663) ^ (salt * 83492791)
    n = (n ^ (n >> 13)) * 1274126177
    return ((n ^ (n >> 16)) & 0xFFFF) / 65535.0


def blank():
    return Image.new("RGBA", (16, 16), (0, 0, 0, 0))


def save(img, path):
    path.parent.mkdir(parents=True, exist_ok=True)
    img.save(path)


def put(px, x, y, rgb):
    px[x, y] = tuple(rgb) + (255,)


# ---------------------------------------------------------------------------------------------------------------
# Steel decor
# ---------------------------------------------------------------------------------------------------------------

def bar_shade(ramp, pos, width, x, y, salt):
    """Colour for a bar pixel: the first pixel across the bar lit, the last one in shadow, a little grain between."""
    if width == 1:
        return ramp[3] if noise(x, y, salt) > 0.25 else ramp[2]
    if pos == 0:
        return ramp[3] if noise(x, y, salt) > 0.2 else ramp[4]
    if pos == width - 1:
        return ramp[1] if noise(x, y, salt) > 0.2 else ramp[0]
    return ramp[2]


def grating(ramp):
    """A full block: a grid of 2 px bars (3 / 2 / 3 px holes), symmetric."""
    cols = {0: (0, 2), 1: (1, 2), 5: (0, 2), 6: (1, 2), 9: (0, 2), 10: (1, 2), 14: (0, 2), 15: (1, 2)}
    img = blank()
    px = img.load()
    for y in range(16):
        for x in range(16):
            cx, cy = cols.get(x), cols.get(y)
            if cx is None and cy is None:
                continue
            if cx is not None and cy is not None:
                # crossing: a flat, slightly raised join with a rivet-like bright corner
                put(px, x, y, ramp[4] if (cx[0] == 0 and cy[0] == 0) else ramp[2])
            elif cx is not None:
                put(px, x, y, bar_shade(ramp, cx[0], 2, x, y, 1))
            else:
                put(px, x, y, bar_shade(ramp, cy[0], 2, x, y, 2))
    return img


def catwalk(ramp):
    """A catwalk plate: 1 px frame and bars every 5 px lengthwise, a wide cross bar in the middle."""
    img = blank()
    px = img.load()
    bar_cols = {0, 5, 10, 15}
    bar_rows = {0, 7, 8, 15}
    for y in range(16):
        for x in range(16):
            col, row = x in bar_cols, y in bar_rows
            if not (col or row):
                continue
            if col and row:
                put(px, x, y, ramp[4])
            elif col:
                put(px, x, y, ramp[3] if noise(x, y, 3) > 0.3 else ramp[2])
            elif y in (0, 7):
                put(px, x, y, ramp[3] if noise(x, y, 4) > 0.2 else ramp[4])
            else:
                put(px, x, y, ramp[1] if noise(x, y, 4) > 0.2 else ramp[0])
    return img


def plate(ramp):
    """A solid riveted steel plate with a lit top-left edge and a shaded bottom-right one."""
    img = blank()
    px = img.load()
    for y in range(16):
        for x in range(16):
            c = ramp[2] if noise(x, y, 5) > 0.35 else ramp[1]
            if y == 0 or x == 0:
                c = ramp[3]
            elif y == 15 or x == 15:
                c = ramp[0]
            put(px, x, y, c)
    for x, y in ((2, 2), (13, 2), (2, 13), (13, 13)):
        put(px, x, y, ramp[4])
        put(px, x + 1, y + 1, ramp[0])
    return img


def railing(ramp):
    """Brushed steel: horizontal streaks, no hard edges (the boxes of the model use it on every face)."""
    img = blank()
    px = img.load()
    for y in range(16):
        streak = noise(0, y, 6)
        for x in range(16):
            n = noise(x // 3, y, 7)
            c = ramp[3] if streak > 0.7 else ramp[2] if (streak > 0.25 or n > 0.8) else ramp[1]
            if streak > 0.9:
                c = ramp[4]
            put(px, x, y, c)
    return img


def ladder(ramp):
    """Two 2 px rails and four 2 px rungs; everything else transparent."""
    img = blank()
    px = img.load()
    for y in range(16):
        for x, c in ((2, ramp[4]), (3, ramp[2]), (12, ramp[3]), (13, ramp[1])):
            put(px, x, y, c)
    for top in (1, 5, 9, 13):
        for x in range(4, 12):
            put(px, x, top, ramp[3])
            put(px, x, top + 1, ramp[1])
    return img


# ---------------------------------------------------------------------------------------------------------------
# Paraffin
# ---------------------------------------------------------------------------------------------------------------

OUTLINE = (150, 134, 98)
WAX_LIGHT = (253, 249, 232)
WAX_MID = (240, 230, 198)
WAX_DARK = (214, 200, 160)
WAX_SHADE = (190, 174, 132)


def paraffin_wax():
    """A cream wax bar seen from above-left: lit top face, mid front face, shaded right face, a glint."""
    img = blank()
    d = ImageDraw.Draw(img)
    top = [(2, 7), (7, 3), (14, 3), (14, 5), (9, 8), (2, 8)]
    front = [(2, 8), (9, 8), (9, 13), (2, 13)]
    right = [(10, 8), (14, 5), (14, 9), (10, 13)]
    d.polygon(right, fill=WAX_DARK, outline=OUTLINE)
    d.polygon(top, fill=WAX_LIGHT, outline=OUTLINE)
    d.polygon(front, fill=WAX_MID, outline=OUTLINE)
    px = img.load()
    # shading on the front face: a darker bottom row, and translucent-looking pale speckles
    for x in range(3, 9):
        px[x, 12] = WAX_DARK + (255,)
    for x in range(11, 14):
        for y in range(9, 13):
            if px[x, y][3] and px[x, y][:3] == WAX_DARK and x - 10 >= 12 - y + 1:
                px[x, y] = WAX_SHADE + (255,)
    for (x, y) in ((4, 9), (5, 10), (7, 9), (10, 5), (6, 5)):
        px[x, y] = WAX_LIGHT + (255,)
    px[3, 6] = (255, 255, 255, 255)
    px[8, 4] = (255, 255, 255, 255)
    return img


def paraffin_block():
    """A cream block: soft horizontal layers (cooled wax), faint speckle, a slightly darker rim."""
    base = (241, 233, 204)
    img = Image.new("RGBA", (16, 16))
    px = img.load()
    for y in range(16):
        layer = 6 if y % 5 == 2 else 0  # a pale layer line every five rows
        for x in range(16):
            v = int((noise(x, y, 8) - 0.5) * 8) + layer
            c = [min(255, max(0, ch + v)) for ch in base]
            if noise(x, y, 9) > 0.93:
                c = [ch - 9 for ch in c]
            if x in (0, 15) or y in (0, 15):
                c = [ch - 7 for ch in c]
            px[x, y] = tuple(c) + (255,)
    return img


def main():
    ramp = steel_ramp()
    save(grating(ramp), DECOR / "steel_grating.png")
    save(catwalk(ramp), DECOR / "steel_catwalk.png")
    save(plate(ramp), DECOR / "steel_catwalk_plate.png")
    save(railing(ramp), DECOR / "steel_railing.png")
    save(ladder(ramp), DECOR / "steel_ladder.png")
    save(paraffin_wax(), TEX / "item/paraffin_wax.png")
    save(paraffin_block(), BLOCKS / "paraffin_block.png")


if __name__ == "__main__":
    main()

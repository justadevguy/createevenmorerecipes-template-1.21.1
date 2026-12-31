"""Pixel art of Bakery chat 3, Showpieces (needs Pillow): the Wedding and Birthday Cake icons, the Number Candles and the flame, the
Cake Stand, Cake Dome and Cupcake Tower textures and the Sugar Rush icon. Imported by `gen_culinary_showpieces.py`; every function
returns an RGBA image (16x16, the effect icon 18x18) and draws the same pixels on every run (noise is seeded)."""

import random

from PIL import Image

from culinary_art import blob, dots, line, lighten, new, put, rect, ring, shade  # noqa: F401
from culinary_bakery_art import _outline, _topping, draw_cake_icon

GLYPHS = {
    0: ("111", "101", "101", "101", "111"), 1: ("010", "110", "010", "010", "111"), 2: ("111", "001", "111", "100", "111"),
    3: ("111", "001", "111", "001", "111"), 4: ("101", "101", "111", "001", "001"), 5: ("111", "100", "111", "001", "111"),
    6: ("111", "100", "111", "101", "111"), 7: ("111", "001", "010", "010", "010"), 8: ("111", "101", "111", "101", "111"),
    9: ("111", "101", "111", "001", "111"),
}


def draw_wedding_icon(cols, topping):
    """Three stacked tiers with a fondant flower on top."""
    sponge, frosting, topcol = cols
    img = new()
    for x0, x1, y0, y1 in ((2, 13, 10, 14), (4, 11, 6, 9), (6, 9, 3, 5)):
        rect(img, x0, y0, x1, y1, frosting)
        rect(img, x0, y1 - 1, x1, y1 - 1, sponge)
        rect(img, x0, y1, x1, y1, shade(sponge, 0.72))
        rect(img, x1, y0, x1, y1, shade(frosting, 0.84))
        for x in range(x0 + 1, x1, 2):
            put(img, x, y0 + 1, lighten(frosting, 1.0))
    dots(img, [(7, 2), (8, 2), (7, 1)], topcol)
    put(img, 8, 1, (250, 220, 90))
    _outline(img)
    return img


def draw_birthday_icon(cols, topping):
    """The usual cake icon with a candle in the middle."""
    img = draw_cake_icon(cols, topping)
    for y in range(1, 5):
        put(img, 8, y, (250, 250, 250) if y % 2 else (120, 190, 250))
    put(img, 8, 0, (250, 200, 60))
    put(img, 7, 0, (250, 130, 40))
    return img


def draw_number_candle(digit, cols):
    """A candle with the digit on it, a wick on top (the item icon and the block overlay card)."""
    body, ink = cols
    img = new()
    rect(img, 3, 2, 12, 15, body)
    rect(img, 3, 2, 3, 15, lighten(body, 1.2))
    rect(img, 12, 2, 12, 15, shade(body, 0.78))
    rect(img, 3, 15, 12, 15, shade(body, 0.62))
    rect(img, 3, 2, 12, 2, lighten(body, 1.3))
    rect(img, 8, 0, 8, 1, (60, 44, 36))
    for gy, row in enumerate(GLYPHS[digit]):
        for gx, bit in enumerate(row):
            if bit == "1":
                rect(img, 5 + gx * 2, 4 + gy * 2, 6 + gx * 2, 5 + gy * 2, ink)
    return img


def draw_flame():
    """A candle flame; it sits in the lower half of its texture so the overlay quad can float right above the card."""
    img = new()
    blob(img, 8, 11, 3.0, 4.2, (250, 150, 40), outline=False)
    blob(img, 8, 12, 1.6, 2.6, (252, 232, 120), outline=False)
    put(img, 8, 6, (250, 150, 40))
    put(img, 8, 7, (250, 150, 40))
    return img


# ---- Cake Stand, Cake Dome, Cupcake Tower -------------------------------------------------------------------------------

def _porcelain(seed, base=(246, 244, 240), rim=(120, 170, 230)):
    rnd = random.Random(seed)
    img = new()
    rect(img, 0, 0, 15, 15, base)
    for _ in range(18):
        put(img, rnd.randrange(16), rnd.randrange(16), shade(base, rnd.choice((0.95, 0.9))))
    for x in range(16):
        put(img, x, 0, rim)
        put(img, x, 15, shade(rim, 0.8))
    for y in range(16):
        put(img, 0, y, rim)
        put(img, 15, y, shade(rim, 0.8))
    for x in range(2, 14, 4):  # a little painted pattern
        put(img, x, 7, rim)
        put(img, x + 1, 8, rim)
    return img


def cake_stand_texture():
    return _porcelain(11)


def cupcake_tower_texture():
    return _porcelain(12, base=(250, 238, 238), rim=(240, 140, 170))


def cake_dome_texture():
    """Glass for a cutout model: a frame, a sheen and bare glass between (transparent pixels)."""
    img = new()
    edge = (214, 232, 244)
    for i in range(16):
        for x, y in ((i, 0), (i, 15), (0, i), (15, i)):
            put(img, x, y, edge)
    for i in range(3, 8):  # the sheen
        put(img, 3, i + 1, (255, 255, 255))
        put(img, 4, i, (236, 246, 252))
    put(img, 11, 11, (255, 255, 255))
    put(img, 12, 10, (236, 246, 252))
    return img


def cupcake_texture():
    """The tower's little cupcakes: frosting in rows 0-7 (the top), the paper wrapper in rows 8-15."""
    img = new()
    rect(img, 0, 0, 15, 7, (250, 150, 180))
    for x in range(0, 16, 3):
        put(img, x, 2, (255, 200, 216))
        put(img, x + 1, 5, (232, 120, 156))
    rect(img, 0, 8, 15, 15, (236, 196, 120))
    for x in range(0, 16, 2):
        rect(img, x, 8, x, 15, (206, 160, 84))
    return img


def sugar_rush_icon():
    """18x18 effect icon: a pink lollipop swirl with sparkles."""
    img = Image.new("RGBA", (18, 18), (0, 0, 0, 0))

    def p(x, y, c):
        if 0 <= x < 18 and 0 <= y < 18:
            img.putpixel((x, y), tuple(c[:3]) + (255,))

    for y in range(18):
        for x in range(18):
            d = ((x - 8) ** 2 + (y - 7) ** 2) ** 0.5
            if d <= 6.0:
                ring_i = int(d)
                p(x, y, (250, 110, 168) if ring_i % 2 == 0 else (252, 220, 232))
            elif d <= 7.0:
                p(x, y, (170, 50, 100))
    for y in range(13, 18):
        p(8, y, (230, 224, 210))
        p(9, y, (190, 184, 170))
    for x, y in ((14, 2), (3, 12), (15, 12)):
        p(x, y, (255, 240, 130))
        p(x - 1, y, (255, 240, 130))
        p(x + 1, y, (255, 240, 130))
        p(x, y - 1, (255, 240, 130))
        p(x, y + 1, (255, 240, 130))
    return img

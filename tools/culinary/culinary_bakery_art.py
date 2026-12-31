"""Pixel art of Bakery chat 1, Cakes (needs Pillow): batters, sponge layers, toppings, cake slices, the cake block faces and icons, the
Cake Knife and the Decorating Station textures. Imported by `gen_culinary_bakery.py`; every function returns a 16x16 RGBA image and
draws the same pixels on every run (noise is seeded)."""

import random

from culinary_art import (blob, dots, line, lighten, metal, new, put, rect, ring, shade)  # noqa: F401


def _row(img, y, x0, x1, c):
    rect(img, x0, y, x1, y, c)


# ---- Ingredients ---------------------------------------------------------------------------------------------------

def draw_bakery_ingredient(shape, cols):
    base, accent = cols
    img = new()
    if shape == "batter":  # a mixing bowl of batter
        blob(img, 8, 10, 7.0, 4.6, (176, 180, 190), lit=False)
        blob(img, 8, 9, 5.8, 3.2, base, outline=False)
        dots(img, [(6, 8), (9, 9), (11, 8), (8, 10)], accent)
        dots(img, [(7, 8), (10, 8)], lighten(base, 1.25))
        rect(img, 4, 12, 12, 12, (140, 144, 156))
    elif shape == "sponge":  # a round layer with a golden crust
        blob(img, 8, 9.5, 7.0, 3.8, shade(base, 0.8))
        blob(img, 8, 8, 6.6, 3.2, base, outline=False)
        dots(img, [(5, 8), (8, 7), (10, 9), (7, 9), (11, 7)], accent)
        _row(img, 11, 3, 12, shade(base, 0.72))
    elif shape == "sprinkles":
        for x, y, c in ((4, 6, base), (7, 4, accent), (10, 6, (250, 220, 90)), (5, 9, accent), (9, 9, base), (12, 10, (130, 220, 150)),
                        (7, 12, (250, 220, 90)), (3, 12, accent)):
            line(img, x, y, x + 1, y, c)
            put(img, x, y + 1, shade(c, 0.8))
    elif shape == "berry":  # a candied berry, glossy with a sugar shell
        blob(img, 8, 9, 5.0, 4.8, base)
        dots(img, [(6, 7), (7, 7)], lighten(base, 1.6))
        dots(img, [(10, 11), (9, 12), (11, 9)], accent)
        rect(img, 7, 3, 8, 4, (70, 140, 70))
    elif shape == "flower":  # a fondant flower
        for dx, dy in ((0, -3), (3, -1), (2, 3), (-2, 3), (-3, -1)):
            blob(img, 8 + dx, 8 + dy, 2.6, 2.6, base, outline=True, lit=False)
        blob(img, 8, 8, 2.0, 2.0, accent, outline=False, lit=False)
        dots(img, [(8, 8)], (250, 220, 90))
    elif shape == "shavings":  # curls of chocolate
        for cx, cy in ((5, 6), (10, 7), (7, 11), (12, 12)):
            blob(img, cx, cy, 2.6, 1.3, base, angle=25)
            line(img, cx - 1, cy, cx + 1, cy, accent)
        dots(img, [(4, 12), (11, 4)], base)
    elif shape == "sugar":  # a pile of sugar with a cinnamon stripe
        blob(img, 8, 10, 6.4, 3.8, base)
        blob(img, 8, 8.5, 4.6, 2.8, lighten(base, 1.15), outline=False)
        dots(img, [(6, 8), (9, 7), (10, 9), (7, 10), (5, 10)], accent)
    elif shape == "crunch":  # clusters of honeycomb in caramel
        for cx, cy in ((5, 7), (10, 6), (8, 11), (12, 11)):
            blob(img, cx, cy, 2.7, 2.4, base, angle=15)
            dots(img, [(cx - 1, cy), (cx + 1, cy - 1)], accent)
            dots(img, [(cx, cy - 1)], lighten(base, 1.4))
    else:
        raise ValueError(shape)
    return img


# ---- Cake slices and icons ----------------------------------------------------------------------------------------

def draw_slice(cols):
    """A wedge of cake: sponge, a frosting layer, sponge, frosted top."""
    sponge, frosting, topping = cols
    img = new()
    # side view of a wedge: front face 10 wide, 7 tall, top face slanting back
    rect(img, 3, 6, 12, 12, sponge)
    rect(img, 3, 6, 12, 7, frosting)
    rect(img, 3, 9, 12, 9, frosting)
    rect(img, 3, 12, 12, 12, shade(sponge, 0.7))
    rect(img, 12, 6, 13, 11, shade(sponge, 0.78))
    rect(img, 4, 4, 13, 5, lighten(frosting, 1.04))
    rect(img, 13, 5, 13, 5, shade(frosting, 0.8))
    for x in range(3, 13, 3):  # a little crumb texture
        put(img, x, 8, shade(sponge, 0.88))
        put(img, x + 1, 11, shade(sponge, 0.88))
    dots(img, [(6, 3), (9, 3)], topping)
    put(img, 7, 4, topping)
    put(img, 11, 4, topping)
    _outline(img)
    return img


def _outline(img):
    from culinary_art import get, OUTLINE
    pts = []
    for y in range(16):
        for x in range(16):
            if get(img, x, y)[3] == 0:
                for dx, dy in ((1, 0), (-1, 0), (0, 1), (0, -1)):
                    px = get(img, x + dx, y + dy)
                    if px[3] > 0:
                        pts.append((x, y, shade(px[:3], OUTLINE)))
                        break
    for x, y, c in pts:
        put(img, x, y, c)


def draw_cake_icon(cols, topping):
    sponge, frosting, topcol = cols
    img = new()
    blob(img, 8, 6.5, 6.8, 3.2, frosting)
    rect(img, 2, 7, 13, 12, sponge)
    rect(img, 2, 7, 13, 8, frosting)
    rect(img, 2, 10, 13, 10, frosting)
    rect(img, 2, 12, 13, 12, shade(sponge, 0.7))
    rect(img, 13, 8, 13, 11, shade(sponge, 0.8))
    blob(img, 8, 6.5, 6.4, 2.9, frosting, outline=False)
    _topping(img, topping, topcol, 3, 4, 12, 9)
    _outline(img)
    return img


def _topping(img, kind, c, x0, y0, x1, y1):
    """Decorates the rectangle (x0..x1, y0..y1) of a cake top."""
    cx, cy = (x0 + x1) // 2, (y0 + y1) // 2
    if kind == "sprinkles":
        for i, (x, y) in enumerate(((x0 + 1, cy), (cx - 1, y0), (cx + 2, cy), (cx, y1), (x1 - 1, cy - 1), (cx - 2, cy + 1), (cx + 1, y0 + 1))):
            put(img, x, y, (c, (120, 190, 250), (250, 220, 90), (130, 220, 150))[i % 4])
    elif kind == "shavings":
        for x, y in ((cx - 3, cy), (cx - 1, cy - 1), (cx + 1, cy), (cx + 3, cy - 1), (cx, cy + 1)):
            line(img, x, y, x + 1, y, c)
    elif kind == "stripes":
        for y in (cy - 1, cy + 1):
            line(img, x0 + 1, y, x1 - 1, y, c)
        dots(img, [(cx, y0), (cx - 2, y1), (cx + 2, y1)], (110, 160, 70))
    elif kind in ("flower", "crunch"):
        dots(img, [(cx, cy), (cx - 1, cy), (cx + 1, cy), (cx, cy - 1), (cx, cy + 1)], c)
        put(img, cx, cy, (250, 220, 90))
    elif kind in ("berry", "berry_shavings"):
        for x, y in ((cx - 3, cy), (cx, cy - 1), (cx + 3, cy), (cx - 1, cy + 1), (cx + 1, cy + 1)):
            put(img, x, y, c)
            put(img, x, y - 1, lighten(c, 1.4))
        if kind == "berry_shavings":
            for x in (cx - 4, cx + 4):
                line(img, x, cy, x + 1, cy, (90, 54, 34))


def cake_textures(cid, cols, topping):
    """{name: image}: `<id>_top`, `_side`, `_inside` (the cut face) and `_bottom` of the placed cake. The side faces use rows 8-15."""
    sponge, frosting, topcol = cols
    rnd = random.Random(sum(map(ord, cid)))
    out = {}

    top = new()
    rect(top, 0, 0, 15, 15, frosting)
    for _ in range(26):  # frosting swirls
        put(top, rnd.randrange(16), rnd.randrange(16), shade(frosting, rnd.choice((0.93, 1.05))))
    ring(top, 8, 8, 7.2, 6.2, lighten(frosting, 1.08), outline=False)
    _topping(top, topping, topcol, 3, 3, 12, 12)
    out["top"] = top

    def layers(img, dripping):
        for y in range(8, 16):
            for x in range(16):
                put(img, x, y, sponge)
        _row(img, 8, 0, 15, frosting)
        _row(img, 9, 0, 15, frosting)
        _row(img, 12, 0, 15, frosting)
        _row(img, 15, 0, 15, shade(sponge, 0.72))
        _row(img, 11, 0, 15, shade(sponge, 0.9))
        _row(img, 14, 0, 15, shade(sponge, 0.9))
        for x in range(16):
            if dripping and (x + rnd.randrange(3)) % 4 == 0:
                put(img, x, 10, frosting)
        for _ in range(14):
            put(img, rnd.randrange(16), rnd.choice((10, 11, 13, 14)), shade(sponge, rnd.choice((0.84, 1.1))))

    side = new()
    layers(side, True)
    out["side"] = side
    inside = new()
    layers(inside, False)
    for _ in range(14):
        put(inside, rnd.randrange(16), rnd.choice((10, 11, 13, 14)), lighten(sponge, 1.18))
    out["inside"] = inside
    bottom = new()
    rect(bottom, 0, 0, 15, 15, shade(sponge, 0.82))
    for _ in range(16):
        put(bottom, rnd.randrange(16), rnd.randrange(16), shade(sponge, 0.7))
    out["bottom"] = bottom
    return out


def draw_cake_knife():
    img = new()
    line(img, 3, 12, 11, 4, (214, 220, 230), width=2)  # the blade
    line(img, 4, 12, 11, 5, (150, 158, 172))
    put(img, 12, 3, (232, 236, 242))
    line(img, 2, 14, 5, 11, (176, 122, 66), width=2)  # the handle
    put(img, 5, 10, (206, 170, 78))
    put(img, 6, 11, (206, 170, 78))
    put(img, 4, 13, (126, 82, 42))
    _outline(img)
    return img


# ---- Decorating Station --------------------------------------------------------------------------------------------

def decorating_station_textures():
    out = {}
    pink, brass, cream = (232, 150, 176), (206, 170, 78), (252, 244, 232)
    out["decorating_station_side"] = metal(pink, 171)
    front = metal(pink, 172)
    rect(front, 2, 3, 13, 4, cream)
    for x, c in ((4, (250, 120, 170)), (8, (120, 190, 250)), (12, (250, 220, 90))):
        rect(front, x - 1, 6, x + 1, 7, c)
        rect(front, x, 8, x, 10, brass)
    rect(front, 3, 12, 12, 13, cream)
    dots(front, [(5, 12), (8, 12), (11, 12)], (206, 120, 150))
    out["decorating_station_front"] = front
    top = metal(shade(pink, 1.08), 173)
    ring(top, 8, 8, 6.4, 4.6, cream, outline=False)
    blob(top, 8, 8, 4.0, 4.0, (246, 214, 140), outline=False, lit=False)
    ring(top, 8, 8, 4.0, 2.8, (252, 240, 220), outline=False)
    rect(top, 7, 7, 8, 8, brass)
    out["decorating_station_top"] = top
    return out

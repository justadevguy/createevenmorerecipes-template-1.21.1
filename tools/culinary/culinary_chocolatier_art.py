"""Pixel art of Bakery chat 4, Chocolatier (needs Pillow): the iced and dipped treats, the Gingerbread House piece, the textures of the
Cooling Rack, the Chocolate Fountain, the Gingerbread House and the Pinata. Imported by `gen_culinary_chocolatier.py`; every function
returns a 16x16 RGBA image and draws the same pixels on every run (noise is seeded)."""

import random

from culinary_art import blob, dots, lighten, line, new, noise, outlined_rect, planks, put, rect, shade, stone  # noqa: F401
from culinary_pastry_art import OUTLINE

CHOCOLATE = (84, 48, 30)


def _bar(img, x0, y0, x1, y1, base):
    outlined_rect(img, x0, y0, x1, y1, base)
    rect(img, x0 + 1, y0 + 1, x1 - 1, y0 + 1, lighten(base, 1.12))


def draw_choc(shape, cols):
    base, accent, top = cols
    img = new()
    if shape == "iced":  # a cookie with a glaze coat and a few dots
        blob(img, 8, 8.5, 6.2, 5.6, base)
        blob(img, 8, 8, 4.8, 4.2, accent if sum(accent) > 600 else top, outline=False)
        dots(img, [(6, 7), (9, 6), (10, 9), (7, 10), (8, 8)], top if sum(accent) > 600 else accent)
    elif shape == "dipbar":  # a biscotti with one end in chocolate
        line(img, 2, 12, 13, 4, shade(base, OUTLINE), 5)
        line(img, 2, 12, 13, 4, base, 4)
        line(img, 9, 8, 13, 4, top, 4)
        line(img, 10, 9, 14, 5, shade(top, 0.8), 1)
        dots(img, [(5, 10), (7, 9)], accent)
    elif shape == "fudge":  # a brownie square with a glossy fudge top
        outlined_rect(img, 2, 4, 13, 12, base)
        rect(img, 3, 5, 12, 8, accent)
        rect(img, 3, 5, 12, 5, lighten(accent, 1.5))
        dots(img, [(5, 6), (9, 7), (11, 6)], lighten(accent, 1.8))
        rect(img, 3, 11, 12, 11, shade(base, 0.8))
    elif shape == "carbar":  # shortbread with a caramel stripe and a chocolate drizzle
        outlined_rect(img, 2, 5, 13, 12, base)
        rect(img, 3, 6, 12, 8, top)
        rect(img, 3, 6, 12, 6, lighten(top, 1.3))
        line(img, 3, 7, 12, 10, CHOCOLATE, 1)
        line(img, 5, 6, 12, 8, CHOCOLATE, 1)
    elif shape == "petit":  # a small iced cube
        outlined_rect(img, 3, 6, 12, 12, base)
        rect(img, 3, 4, 12, 6, accent)
        rect(img, 3, 4, 12, 4, lighten(accent, 1.25))
        rect(img, 3, 7, 12, 7, shade(base, 0.8))
        put(img, 7, 3, top)
        put(img, 8, 2, top)
        put(img, 8, 3, (206, 40, 56))
    elif shape == "bonbon":  # a round chocolate with a gold swirl
        blob(img, 8, 9, 5, 4.6, base)
        line(img, 5, 8, 10, 6, accent, 1)
        line(img, 6, 10, 11, 8, accent, 1)
        dots(img, [(7, 7), (9, 9)], top)
        rect(img, 4, 12, 11, 12, shade((200, 180, 90), 0.8))
    elif shape == "dipberry":  # a strawberry in a chocolate coat, leaves on top
        blob(img, 8, 9, 4.8, 5.4, base)
        blob(img, 8, 10.5, 4.2, 3.6, accent, outline=False)
        dots(img, [(6, 9), (9, 8)], top)
        rect(img, 6, 3, 10, 4, (66, 150, 60))
        put(img, 8, 2, (66, 150, 60))
    elif shape == "dippretzel":  # a pretzel knot half dipped
        for cx in (5.5, 10.5):
            blob(img, cx, 9, 3.2, 3.2, shade(base, 1.0), outline=False)
        line(img, 3, 6, 13, 12, shade(base, 1.0), 2)
        line(img, 13, 6, 3, 12, shade(base, 1.0), 2)
        blob(img, 8, 5, 5, 2.6, accent, outline=False)
        rect(img, 3, 4, 13, 6, accent)
        dots(img, [(5, 5), (9, 4), (11, 6)], top)
        dots(img, [(4, 10), (12, 10)], shade(base, 0.7))
    elif shape == "dipmarsh":  # a marshmallow cube with chocolate over the top
        outlined_rect(img, 3, 5, 12, 12, base)
        rect(img, 3, 5, 12, 8, accent)
        rect(img, 4, 8, 4, 10, accent)
        rect(img, 9, 8, 9, 10, accent)
        rect(img, 3, 5, 12, 5, lighten(accent, 1.4))
        rect(img, 3, 12, 12, 12, top)
    elif shape == "dipapple":  # an apple wedge with a chocolate band
        blob(img, 8, 9, 6.2, 4.4, base, angle=0)
        blob(img, 8, 8, 6, 3.0, accent, outline=False)
        line(img, 3, 11, 13, 11, top, 1)
        dots(img, [(6, 9), (9, 10)], lighten(base, 1.1))
    elif shape == "ginger_piece":  # a wall-and-roof piece of gingerbread with white icing
        outlined_rect(img, 3, 6, 12, 13, base)
        line(img, 2, 7, 8, 2, shade(base, OUTLINE), 1)
        line(img, 13, 7, 8, 2, shade(base, OUTLINE), 1)
        rect(img, 4, 5, 11, 6, shade(base, 1.1))
        rect(img, 3, 6, 12, 6, accent)
        dots(img, [(5, 9), (10, 9)], accent)
        put(img, 7, 11, top)
        put(img, 8, 11, top)
        rect(img, 7, 12, 8, 13, shade(base, 0.7))
    else:
        raise ValueError(shape)
    return img


# ---- Machines ---------------------------------------------------------------------------------------------------------

def cooling_rack_textures():
    out = {}
    wood, wire, cookie = (214, 190, 150), (206, 210, 216), (226, 178, 104)
    out["cooling_rack_side"] = planks(wood, 211)
    front = planks(shade(wood, 1.04), 212)
    for y in (2, 6, 10):
        rect(front, 2, y, 13, y + 3, shade(wood, 0.5))
        for x in range(3, 13, 2):
            put(front, x, y + 1, wire)
        rect(front, 3, y + 2, 12, y + 2, wire)
        blob(front, 5, y + 1.2, 1.6, 1.2, cookie, outline=False)
        blob(front, 10, y + 1.2, 1.6, 1.2, shade(cookie, 0.8), outline=False)
    out["cooling_rack_front"] = front
    top = planks(shade(wood, 1.1), 213)
    rect(top, 2, 2, 13, 13, shade(wood, 0.55))
    for x in range(3, 13, 2):
        rect(top, x, 3, x, 12, wire)
    for y in range(4, 13, 3):
        rect(top, 3, y, 12, y, shade(wire, 0.85))
    blob(top, 6, 6, 1.8, 1.8, cookie, outline=False)
    blob(top, 10, 9, 1.8, 1.8, (84, 48, 30), outline=False)
    blob(top, 6, 11, 1.8, 1.4, (250, 244, 232), outline=False)
    out["cooling_rack_top"] = top
    return out


def chocolate_fountain_textures():
    out = {}
    choc, gold, steel = (96, 56, 34), (230, 188, 80), (190, 194, 202)
    side = stone(shade(choc, 1.05), 221)
    for y in (0, 15):
        rect(side, 0, y, 15, y, gold)
    for x in (0, 15):
        rect(side, x, 0, x, 15, shade(gold, 0.8))
    out["chocolate_fountain_side"] = side
    front = stone(shade(choc, 1.1), 222)
    for y in (0, 15):
        rect(front, 0, y, 15, y, gold)
    rect(front, 3, 3, 12, 9, shade(choc, 0.6))
    rect(front, 3, 3, 12, 3, gold)
    rect(front, 3, 9, 12, 9, gold)
    rect(front, 6, 5, 9, 12, (120, 70, 40))
    rect(front, 6, 12, 9, 12, shade(steel, 0.9))
    out["chocolate_fountain_front"] = front
    top = stone(shade(choc, 1.0), 223)
    blob(top, 8, 8, 6.5, 6.5, gold)
    blob(top, 8, 8, 5.2, 5.2, (112, 64, 36), outline=False)
    blob(top, 8, 8, 2.2, 2.2, lighten((112, 64, 36), 1.4), outline=False)
    dots(top, [(5, 6), (10, 9), (7, 11)], lighten((112, 64, 36), 1.3))
    out["chocolate_fountain_top"] = top
    return out


# ---- Gingerbread House and Pinata ---------------------------------------------------------------------------------------

def gingerbread_wall(base, accent):
    img = noise(base, 0.12, 231)
    for y in (0, 15):
        rect(img, 0, y, 15, y, accent)
    for x in (0, 15):
        rect(img, x, 0, x, 15, shade(accent, 0.92))
    for x, y in ((4, 4), (11, 4), (4, 11), (11, 11)):  # gumdrop windows
        rect(img, x - 1, y - 1, x + 1, y + 1, shade(base, 0.62))
        put(img, x, y, (250, 214, 90))
    for x in range(2, 14, 4):
        put(img, x, 7, accent)
    return img


def gingerbread_roof(accent, candy):
    img = noise(accent, 0.05, 232)
    for x in range(0, 16, 4):
        rect(img, x, 12, x + 2, 14, shade(accent, 0.92))  # icing drips
        rect(img, x, 14, x + 1, 15, shade(accent, 0.88))
    rnd = random.Random(233)
    for _ in range(9):
        put(img, rnd.randrange(16), rnd.randrange(11), rnd.choice([candy, (74, 170, 92), (232, 190, 70)]))
    return img


def gingerbread_base(accent):
    img = noise(accent, 0.05, 234)
    for i in range(16):
        for c in ((i, 0), (i, 15), (0, i), (15, i)):
            put(img, c[0], c[1], shade(accent, 0.86))
    return img


def pinata_paper(tears):
    """The paper of a Pinata, striped pink / yellow / blue with a fringe line; `tears` (0-3) rips more holes in it."""
    cols = [(236, 96, 150), (250, 214, 70), (96, 170, 236), (110, 200, 120)]
    img = new()
    for y in range(16):
        for x in range(16):
            c = cols[((x + y // 4) // 2) % 4]
            if y % 4 == 3:
                c = shade(c, 0.82)  # fringe
            put(img, x, y, c)
    rnd = random.Random(240)
    spots = [(rnd.randrange(1, 14), rnd.randrange(1, 14)) for _ in range(9)]
    for sx, sy in spots[:tears * 3]:
        rect(img, sx, sy, sx + 1, sy + 1, (70, 46, 40))
        put(img, sx, sy, (250, 244, 232))
    return img


def pinata_rope():
    img = noise((176, 140, 86), 0.2, 241)
    for y in range(0, 16, 3):
        rect(img, 0, y, 15, y, shade((176, 140, 86), 0.7))
    return img

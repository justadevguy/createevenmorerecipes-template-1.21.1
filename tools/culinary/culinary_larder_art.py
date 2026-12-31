"""Pixel art of Culinary chat 3 (needs Pillow): the sweets, ice creams, cheeses, pickles and cans, and the textures of the five larder
machines. Imported by `gen_culinary_larder.py`; builds on `culinary_art.py` (same helpers); every function returns a 16x16 RGBA image
and draws the same pixels on every run."""

from culinary_art import OUTLINE, blob, dots, lighten, line, metal, new, noise, outline_of, put, rect, ring, shade, stone

WOOD = (214, 176, 120)
GLASS = (198, 216, 226)


def bear(img, cx, cy, col):
    blob(img, cx, cy + 1.4, 2.4, 2.6, col)
    blob(img, cx, cy - 1.4, 2.0, 1.8, col)
    dots(img, [(cx - 1.5, cy - 3.2), (cx + 1.5, cy - 3.2)], shade(col, 0.8))
    dots(img, [(cx - 0.6, cy - 1.8)], lighten(col, 1.5))


def draw_larder_dish(shape, cols):
    base, accent, top = cols
    img = new()
    if shape == "bar":
        rect(img, 2, 4, 13, 12, shade(base, OUTLINE))
        rect(img, 3, 5, 12, 11, base)
        for x in (6, 9):
            rect(img, x, 5, x, 11, accent)
        rect(img, 3, 8, 12, 8, accent)
        rect(img, 3, 5, 12, 5, top)
        dots(img, [(4, 6), (7, 6), (10, 6), (4, 9), (7, 9)], lighten(top, 1.1))
    elif shape == "candy":
        blob(img, 8, 8, 3.8, 3.6, base)
        for ox in (-1, 1):
            line(img, 8 + ox * 4, 8, 8 + ox * 6.4, 5.6, accent)
            line(img, 8 + ox * 4, 8, 8 + ox * 6.4, 10.4, accent)
            line(img, 8 + ox * 4, 8, 8 + ox * 6.6, 8, accent)
        dots(img, [(7, 6), (6, 7)], top)
        line(img, 6, 9, 10, 7, accent)
    elif shape == "lollipop":
        line(img, 9, 9, 4, 14, shade(WOOD, 0.7), width=2)
        line(img, 9, 9, 4, 14, WOOD)
        blob(img, 9, 6, 4.8, 4.8, base)
        ring(img, 9, 6, 3.6, 2.8, accent, outline=False)
        ring(img, 9, 6, 1.6, 0.8, top, outline=False)
        dots(img, [(7, 3), (6, 4)], lighten(base, 1.6))
    elif shape == "cube":
        rect(img, 3, 5, 12, 12, shade(base, OUTLINE))
        rect(img, 4, 6, 11, 11, base)
        rect(img, 4, 6, 11, 7, top)
        rect(img, 4, 11, 11, 11, shade(base, 0.8))
        dots(img, [(6, 9), (9, 8), (7, 10), (10, 10)], accent)
    elif shape == "applestick":
        line(img, 8, 6, 8, 1, shade(WOOD, 0.7), width=2)
        line(img, 8, 6, 8, 1, WOOD)
        blob(img, 8, 9.5, 5.6, 5.2, base)
        for x in range(4, 13):
            rect(img, x, 5, x, 7 + ((x * 5) % 4), accent)
        dots(img, [(5, 12), (7, 13), (10, 12)], shade(base, 0.7))
        dots(img, [(6, 7), (9, 6), (10, 8), (7, 9)], top)
        outline_of(img, shade(accent, OUTLINE))
    elif shape == "truffle":
        blob(img, 8, 9, 5.4, 5.2, base)
        dots(img, [(6, 6), (9, 5), (10, 8), (7, 8), (5, 9), (8, 11), (10, 11)], top)
        dots(img, [(6, 6), (7, 7)], lighten(base, 1.8))
    elif shape == "bears":
        bear(img, 5, 9, base)
        bear(img, 11, 8, accent)
        bear(img, 8, 13, top)
    elif shape == "scoop":
        for y in range(8, 16):
            half = max(0, 4 - (y - 8) * 0.55)
            rect(img, round(8 - half), y, round(8 + half), y, shade(accent, 1.0 - 0.03 * (y - 8)))
        for i in range(4):
            line(img, 4 + i * 1.5, 8 + i * 1.6, 8 + i * 1.2, 15, shade(accent, 0.7))
        blob(img, 8, 6, 5.0, 4.6, base)
        for x in range(3, 14):
            put(img, x, 9 + (x % 2), base)
        dots(img, [(6, 4), (5, 5)], top)
        dots(img, [(9, 6), (7, 7), (10, 4)], shade(base, 0.8))
        outline_of(img, shade(base, OUTLINE))
    elif shape == "popsicle":
        rect(img, 7, 11, 8, 15, shade(WOOD, 0.8))
        rect(img, 7, 11, 7, 15, WOOD)
        rect(img, 4, 1, 11, 11, shade(base, OUTLINE))
        rect(img, 5, 2, 10, 10, base)
        rect(img, 5, 2, 6, 10, accent)
        rect(img, 5, 2, 10, 2, lighten(base, 1.3))
        dots(img, [(9, 4), (9, 7)], shade(base, 0.8))
        img.putpixel((4, 1), (0, 0, 0, 0))
        img.putpixel((11, 1), (0, 0, 0, 0))
    elif shape == "cupscoop":
        for y in range(9, 15):
            half = 5 - (y - 9) * 0.5
            rect(img, round(8 - half), y, round(8 + half), y, shade(accent, 1.0 - 0.04 * (y - 9)))
        rect(img, 3, 9, 12, 9, lighten(accent, 1.1))
        blob(img, 8, 6.5, 4.4, 3.8, base)
        dots(img, [(6, 5), (5, 6)], top)
        dots(img, [(10, 7), (8, 8)], shade(base, 0.8))
        outline_of(img, shade(base, OUTLINE))
    elif shape == "wedge":
        for x in range(2, 15):
            ytop = 12 - round((x - 2) * 7 / 12)
            for y in range(ytop, 13):
                f = 1.0 - 0.04 * (y - ytop)
                put(img, x, y, shade(base, f))
            put(img, x, ytop, top)
        rect(img, 2, 12, 14, 12, shade(base, 0.75))
        rect(img, 12, 6, 14, 12, shade(base, 0.85))
        dots(img, [(5, 11), (8, 10), (10, 9), (6, 9), (11, 11), (9, 12)], accent)
        outline_of(img, shade(base, OUTLINE))
    elif shape == "sausage":
        blob(img, 8, 8, 7.2, 3.4, base, angle=-28)
        dots(img, [(5, 9), (7, 8), (9, 7), (11, 6), (8, 10), (6, 7), (10, 9)], top)
        dots(img, [(6, 10), (9, 8), (11, 8)], accent)
        dots(img, [(2, 11), (13, 5)], (150, 112, 72))
    elif shape == "ham":
        blob(img, 7, 9, 6.0, 4.6, base, angle=-20)
        blob(img, 12.8, 4.6, 1.5, 1.5, top, outline=True)
        line(img, 11, 6, 6, 11, accent)
        dots(img, [(5, 8), (8, 7), (9, 11), (6, 12)], accent)
        dots(img, [(5, 7), (6, 7)], lighten(base, 1.5))
    elif shape == "jarfood":
        rect(img, 5, 1, 10, 2, (150, 108, 66))
        rect(img, 5, 1, 10, 1, (180, 138, 92))
        rect(img, 3, 3, 12, 14, shade(accent, OUTLINE))
        rect(img, 4, 4, 11, 13, accent)
        rect(img, 5, 5, 10, 12, base)
        rect(img, 5, 5, 10, 5, lighten(base, 1.25))
        dots(img, [(6, 7), (9, 6), (7, 9), (10, 8), (6, 11), (9, 10)], top)
        rect(img, 5, 9, 10, 11, (240, 236, 220))
        rect(img, 6, 10, 9, 10, shade(base, 0.8))
        rect(img, 4, 4, 4, 12, lighten(accent, 1.15))
    elif shape == "can":
        draw_can(img, base, accent, top, label=True)
    else:
        raise ValueError(shape)
    return img


def draw_can(img, base, metal_colour, top, label):
    rect(img, 3, 3, 12, 14, shade(metal_colour, OUTLINE))
    rect(img, 4, 4, 11, 13, metal_colour)
    rect(img, 4, 3, 11, 3, lighten(metal_colour, 1.25))
    rect(img, 4, 4, 11, 4, lighten(metal_colour, 1.1))
    rect(img, 4, 13, 11, 13, shade(metal_colour, 0.75))
    rect(img, 5, 3, 10, 3, shade(metal_colour, 1.0))
    if label:
        rect(img, 4, 6, 11, 11, base)
        rect(img, 4, 6, 11, 6, lighten(base, 1.25))
        rect(img, 4, 11, 11, 11, shade(base, 0.8))
        rect(img, 6, 8, 9, 9, top)
        dots(img, [(7, 8), (8, 9)], shade(base, 0.8))
    rect(img, 4, 4, 4, 13, lighten(metal_colour, 1.2))


def draw_larder_ingredient(shape, cols):
    base, accent = cols
    img = new()
    if shape == "can":
        draw_can(img, base, accent, base, label=False)
        rect(img, 5, 5, 10, 12, shade(base, 0.95))
        line(img, 5, 8, 10, 8, shade(accent, 0.8))
        rect(img, 4, 4, 4, 13, lighten(base, 1.2))
    else:
        raise ValueError(shape)
    return img


# ---- Machine textures ----------------------------------------------------------------------------------------------

def larder_textures():
    """{texture name: image} of the five larder machines: `<id>_front`, `<id>_side`, `<id>_top`."""
    out = {}
    copper, frost, slate, clay, steel = (178, 106, 54), (196, 218, 230), (74, 76, 86), (188, 112, 68), (134, 144, 156)

    # Confectionery Kettle: copper pot with bubbling amber caramel on top.
    out["confectionery_kettle_side"] = metal(copper, 61)
    front = metal(copper, 62)
    rect(front, 3, 4, 12, 9, shade(copper, 0.5))
    rect(front, 4, 5, 11, 8, (232, 160, 56))
    dots(front, [(5, 6), (8, 5), (10, 7), (7, 8)], (250, 206, 110))
    rect(front, 5, 11, 10, 12, (60, 44, 34))
    out["confectionery_kettle_front"] = front
    top = metal(shade(copper, 1.1), 63)
    rect(top, 2, 2, 13, 13, shade(copper, 0.6))
    rect(top, 3, 3, 12, 12, (222, 146, 48))
    dots(top, [(5, 5), (9, 6), (6, 9), (11, 10), (8, 11)], (250, 210, 120))
    dots(top, [(4, 4), (10, 4), (5, 11)], (170, 100, 30))
    out["confectionery_kettle_top"] = top

    # Ice Cream Churn: frosted steel drum with a dial, white lid.
    out["ice_cream_churn_side"] = metal(frost, 71)
    front = metal(frost, 72)
    ring(front, 8, 7, 4.4, 3.2, (120, 150, 176), outline=False)
    blob(front, 8, 7, 3.2, 3.2, (248, 250, 252), outline=False, lit=False)
    line(front, 8, 7, 10, 5, (60, 110, 190))
    for x, y in ((3, 12), (6, 13), (9, 12), (12, 13)):
        put(front, x, y, (250, 252, 255))
    out["ice_cream_churn_front"] = front
    top = metal(shade(frost, 1.05), 73)
    blob(top, 8, 8, 5.8, 5.8, (240, 246, 252), lit=False)
    ring(top, 8, 8, 5.6, 4.6, (150, 180, 204), outline=False)
    rect(top, 7, 7, 8, 8, (90, 100, 116))
    out["ice_cream_churn_top"] = top

    # Cheese Cave: dark stone with an arched door showing wheels of cheese.
    out["cheese_cave_side"] = stone(slate, 81)
    out["cheese_cave_top"] = stone(shade(slate, 1.1), 82)
    front = stone(slate, 83)
    for y in range(3, 15):
        half = 5 if y > 6 else 2 + (y - 3)
        for x in range(8 - half, 8 + half):
            put(front, x, y, (30, 28, 32))
    for x0, y0 in ((4, 9), (9, 9), (6, 12)):
        rect(front, x0, y0, x0 + 2, y0 + 1, (232, 178, 62))
        rect(front, x0, y0, x0 + 2, y0, (250, 214, 110))
    rect(front, 3, 14, 12, 14, (120, 92, 60))
    out["cheese_cave_front"] = front

    # Pickling Crock: glazed clay with a lid and a label.
    out["pickling_crock_side"] = noise(clay, 0.12, 91)
    rect(out["pickling_crock_side"], 0, 7, 15, 7, shade(clay, 0.7))
    front = noise(clay, 0.12, 92)
    rect(front, 0, 7, 15, 7, shade(clay, 0.7))
    rect(front, 4, 3, 11, 6, (244, 236, 214))
    rect(front, 5, 4, 10, 4, (96, 130, 70))
    rect(front, 5, 5, 9, 5, (160, 120, 80))
    for y in range(9, 14):
        put(front, 2, y, lighten(clay, 1.2))
    out["pickling_crock_front"] = front
    top = noise(shade(clay, 1.05), 0.1, 93)
    blob(top, 8, 8, 6.2, 6.2, shade(clay, 0.9), lit=False)
    blob(top, 8, 8, 4.4, 4.4, clay, outline=False)
    rect(top, 7, 7, 8, 8, (96, 60, 36))
    out["pickling_crock_top"] = top

    # Canning Line: steel hood over a conveyor with cans.
    out["canning_line_side"] = metal(steel, 101)
    front = metal(steel, 102)
    rect(front, 2, 3, 13, 9, (50, 56, 66))
    for x in range(2, 14, 2):
        rect(front, x, 10, x, 12, (80, 86, 98))
    rect(front, 3, 5, 5, 8, (210, 60, 50))
    rect(front, 7, 5, 9, 8, (240, 200, 70))
    rect(front, 11, 5, 12, 8, (90, 140, 200))
    for x0 in (3, 7, 11):
        rect(front, x0, 4, min(x0 + 2, 12), 4, (216, 220, 228))
    out["canning_line_front"] = front
    top = metal(shade(steel, 1.1), 103)
    rect(top, 3, 3, 12, 12, (60, 66, 76))
    ring(top, 8, 8, 3.8, 2.6, (196, 202, 212), outline=False)
    rect(top, 7, 7, 8, 8, (30, 32, 38))
    out["canning_line_top"] = top
    return out

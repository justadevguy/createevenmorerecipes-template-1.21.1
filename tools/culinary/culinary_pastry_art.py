"""Pixel art of Bakery chat 2, Pastry (needs Pillow): pastries, cookies, donuts, sourdough breads, filled pastries, the dough sheets and
shells, and the textures of the Pastry Sheeter, Glazing Rack and Sourdough Crock. Imported by `gen_culinary_pastry.py`; every function
returns a 16x16 RGBA image and draws the same pixels on every run (noise is seeded). Shapes already drawn by `culinary_art.draw_dish`
(crescent, swirl, ring, loaf, flat, pie, stick) are reused."""

from culinary_art import (blob, dots, draw_dish, draw_ingredient, lighten, line, metal, new, outline_of, outlined_rect, planks, put, rect,  # noqa: F401
                          ring, shade, stone)

OUTLINE = 0.45


def draw_pastry(shape, cols):
    base, accent, top = cols
    img = new()
    if shape == "cookie":
        blob(img, 8, 8.5, 6.2, 5.6, base)
        dots(img, [(5, 6), (9, 5), (10, 9), (6, 10), (8, 8), (12, 7)], accent)
        dots(img, [(7, 6), (11, 10)], top)
    elif shape == "bar":
        outlined_rect(img, 2, 5, 13, 12, base)
        rect(img, 3, 6, 12, 8, lighten(base, 1.1))
        dots(img, [(4, 7), (7, 6), (10, 8), (12, 7)], top)
        rect(img, 3, 11, 12, 11, shade(accent, 0.9))
        dots(img, [(5, 9), (9, 10)], accent)
    elif shape == "biscotti":
        line(img, 2, 12, 13, 4, shade(base, OUTLINE), 5)
        line(img, 2, 12, 13, 4, base, 4)
        for t in (0.2, 0.45, 0.7):
            line(img, 2 + 11 * t - 1, 12 - 8 * t + 1.5, 2 + 11 * t + 1, 12 - 8 * t - 1.5, accent)
        dots(img, [(5, 9), (9, 6), (12, 4)], top)
    elif shape == "pain":
        outlined_rect(img, 2, 5, 13, 11, base)
        for x in (4, 7, 10):
            line(img, x, 5, x + 1, 11, shade(base, 0.8))
        rect(img, 5, 7, 10, 9, accent)
        rect(img, 5, 7, 10, 7, lighten(accent, 1.3))
        dots(img, [(3, 6), (12, 10)], top)
    elif shape == "palmier":
        blob(img, 5, 8, 3.8, 4.6, base)
        blob(img, 11, 8, 3.8, 4.6, base)
        line(img, 8, 5, 8, 11, accent)
        for y in (6, 8, 10):
            put(img, 5, y, accent)
            put(img, 11, y, accent)
        dots(img, [(4, 6), (12, 6), (5, 10), (11, 10)], top)
    elif shape == "twist":
        for i in range(4):
            y = 3 + i * 3
            line(img, 3, y + 2, 12, y, shade(base, OUTLINE), 3)
            line(img, 3, y + 2, 12, y, base, 2)
        line(img, 3, 12, 12, 3, accent)
        dots(img, [(4, 5), (7, 8), (10, 11), (11, 6)], top)
    elif shape == "danish":
        outlined_rect(img, 2, 3, 13, 13, base)
        outlined_rect(img, 5, 6, 10, 10, accent)
        dots(img, [(6, 7), (8, 8), (9, 9)], top)
        line(img, 2, 3, 5, 6, shade(base, 0.8))
        line(img, 13, 3, 10, 6, shade(base, 0.8))
    elif shape == "turnover":
        for y in range(3, 14):
            half = (y - 2) * 0.75
            for x in range(16):
                if abs(x + 0.5 - 8) <= half:
                    put(img, x, y, shade(base, 1.1 - 0.02 * (y - 3)))
        outline_of(img, shade(base, OUTLINE))
        for y in range(5, 13, 2):
            put(img, 8 - int((y - 2) * 0.75), y, accent)
            put(img, 7 + int((y - 2) * 0.75), y, accent)
        dots(img, [(8, 7), (8, 9), (7, 11), (9, 11)], top)
    elif shape == "boule":
        blob(img, 8, 9, 7.0, 5.4, base)
        for x in (5, 8, 11):
            line(img, x - 1, 6, x + 1, 9, top)
        dots(img, [(4, 10), (12, 10), (8, 12)], accent)
    elif shape == "eclair":
        blob(img, 8, 9, 7.4, 3.8, base, angle=-20)
        blob(img, 8, 7.6, 6.0, 2.3, accent, angle=-20, outline=False, lit=False)
        dots(img, [(5, 8), (8, 7), (11, 6)], top)
        put(img, 3, 12, top)
    elif shape == "puff":
        blob(img, 8, 9, 6.0, 5.4, base)
        blob(img, 8, 6.4, 4.4, 2.2, top, outline=False)
        dots(img, [(6, 6), (8, 5), (10, 6), (7, 8)], accent)
        dots(img, [(5, 10), (11, 10)], shade(base, 0.8))
    elif shape == "cannoli":
        line(img, 2, 13, 13, 3, shade(base, OUTLINE), 5)
        line(img, 2, 13, 13, 3, base, 4)
        for t in (0.25, 0.5, 0.75):
            put(img, 2 + 11 * t, 13 - 10 * t, accent)
        blob(img, 3, 12, 1.8, 1.8, accent, outline=False)
        blob(img, 12, 4, 1.8, 1.8, accent, outline=False)
        dots(img, [(2, 12), (13, 3)], top)
    elif shape == "baklava":
        for y in range(16):
            for x in range(16):
                if abs(x + 0.5 - 8) + abs(y + 0.5 - 8.5) <= 6.4:
                    layer = int(abs(y + 0.5 - 8.5) * 1.4) % 2
                    put(img, x, y, shade(base if layer == 0 else accent, 1.0))
        outline_of(img, shade(base, OUTLINE))
        dots(img, [(8, 8), (7, 9), (9, 7)], top)
        line(img, 8, 4, 8, 12, shade(top, 0.9))
    elif shape == "log":
        line(img, 2, 12, 13, 5, shade(base, OUTLINE), 6)
        line(img, 2, 12, 13, 5, base, 5)
        for t in (0.15, 0.35, 0.55, 0.75):
            line(img, 2 + 11 * t - 1, 12 - 7 * t + 2, 2 + 11 * t + 1, 12 - 7 * t - 2, accent)
        blob(img, 13, 5, 1.8, 1.8, accent, outline=False)
        dots(img, [(6, 7), (10, 5)], top)
        put(img, 8, 5, top)
    elif shape == "man":
        blob(img, 8, 4, 2.4, 2.4, base)
        outlined_rect(img, 6, 6, 9, 11, base)
        line(img, 3, 7, 12, 7, shade(base, OUTLINE), 3)
        line(img, 3, 7, 12, 7, base, 2)
        line(img, 6, 12, 5, 14, base, 2)
        line(img, 9, 12, 10, 14, base, 2)
        dots(img, [(7, 4), (9, 4), (8, 8), (8, 10)], top)
        dots(img, [(4, 7), (11, 7), (6, 14), (10, 14)], accent)
    else:
        return draw_dish(shape, cols)
    return img


def draw_pastry_ingredient(shape, cols):
    base, accent = cols
    img = new()
    if shape == "layers":
        for i in range(4):
            y = 4 + i * 2
            c = base if i % 2 == 0 else accent
            rect(img, 2, y, 13, y + 1, shade(c, 1.0 + 0.04 * i))
        outline_of(img, shade(base, OUTLINE))
        dots(img, [(4, 5), (9, 7), (6, 9), (11, 11)], lighten(base, 1.2))
    elif shape == "shell":
        blob(img, 8, 9, 6.4, 5.0, base)
        blob(img, 8, 8, 3.8, 2.8, shade(accent, 0.55), outline=False, lit=False)
        dots(img, [(4, 8), (12, 9), (7, 12), (10, 12)], accent)
    elif shape == "tube":
        line(img, 3, 13, 12, 4, shade(base, OUTLINE), 5)
        line(img, 3, 13, 12, 4, base, 4)
        for t in (0.25, 0.5, 0.75):
            put(img, 3 + 9 * t, 13 - 9 * t - 1, accent)
        blob(img, 12, 4, 1.6, 1.6, shade(accent, 0.5), outline=False)
    else:
        return draw_ingredient(shape, cols)
    return img


# ---- Machine textures ----------------------------------------------------------------------------------------------

def pastry_sheeter_textures():
    out = {}
    wood, steel, flour = (206, 164, 96), (190, 194, 202), (250, 246, 236)
    out["pastry_sheeter_side"] = planks(wood, 181)
    front = planks(shade(wood, 1.05), 182)
    rect(front, 2, 3, 13, 5, shade(steel, 0.9))
    rect(front, 2, 3, 13, 3, lighten(steel, 1.2))
    for x in (4, 8, 12):
        put(front, x, 4, shade(steel, 0.6))
    rect(front, 3, 9, 12, 13, flour)
    for x, y in ((5, 10), (9, 11), (7, 12)):
        put(front, x, y, shade(flour, 0.8))
    out["pastry_sheeter_front"] = front
    top = planks(shade(wood, 1.08), 183)
    for y in (4, 10):
        rect(top, 1, y, 14, y + 2, steel)
        rect(top, 1, y, 14, y, lighten(steel, 1.25))
        rect(top, 1, y + 2, 14, y + 2, shade(steel, 0.7))
    rect(top, 3, 7, 12, 8, flour)
    dots(top, [(5, 7), (9, 8)], shade(flour, 0.82))
    out["pastry_sheeter_top"] = top
    return out


def glazing_rack_textures():
    out = {}
    wood, wire, glaze = (186, 150, 108), (206, 210, 216), (252, 250, 244)
    out["glazing_rack_side"] = planks(wood, 191)
    front = planks(shade(wood, 1.04), 192)
    for y in (3, 7, 11):
        rect(front, 2, y, 13, y + 2, shade(wood, 0.5))
        rect(front, 3, y + 1, 12, y + 1, wire)
        for x in (4, 6, 8, 10):
            put(front, x, y, wire)
    dots(front, [(5, 4), (9, 8), (7, 12)], glaze)
    out["glazing_rack_front"] = front
    top = planks(shade(wood, 1.1), 193)
    rect(top, 2, 2, 13, 13, shade(wood, 0.55))
    for x in range(3, 13, 2):
        rect(top, x, 3, x, 12, wire)
    for y in range(4, 13, 3):
        rect(top, 3, y, 12, y, shade(wire, 0.85))
    blob(top, 6, 6, 1.6, 1.6, glaze, outline=False)
    blob(top, 10, 10, 1.6, 1.6, (250, 214, 226), outline=False)
    out["glazing_rack_top"] = top
    return out


def sourdough_crock_textures():
    out = {}
    clay, dark, dough = (196, 140, 84), (140, 92, 52), (240, 222, 178)
    out["sourdough_crock_side"] = stone(clay, 201)
    front = stone(shade(clay, 1.03), 202)
    rect(front, 3, 4, 12, 4, dark)
    rect(front, 3, 12, 12, 12, dark)
    for x in (4, 7, 10):
        line(front, x, 6, x + 1, 10, shade(dark, 1.1))
    rect(front, 5, 6, 10, 10, shade(clay, 1.12))
    dots(front, [(6, 7), (8, 8), (9, 9), (7, 9)], dough)
    out["sourdough_crock_front"] = front
    top = stone(shade(clay, 1.06), 203)
    ring(top, 8, 8, 6.4, 5.0, dark, outline=False)
    blob(top, 8, 8, 4.6, 4.6, dough, outline=False)
    dots(top, [(6, 6), (9, 7), (7, 10), (10, 9), (8, 8)], shade(dough, 0.85))
    dots(top, [(7, 7), (9, 9)], (255, 252, 240))
    out["sourdough_crock_top"] = top
    return out

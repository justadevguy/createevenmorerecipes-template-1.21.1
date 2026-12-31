"""Pixel art of Culinary chat 2 (needs Pillow): the dishes, the kitchen ingredients and the textures of the five kitchen machines.
Imported by `gen_culinary_kitchen.py`; every function returns a 16x16 RGBA image and draws the same pixels on every run
(random noise is seeded)."""

import math
import random

from PIL import Image

OUTLINE = 0.45  # outline = fill x 0.45


def shade(c, f):
    return tuple(max(0, min(255, round(v * f))) for v in c[:3])


def lighten(c, f=1.3):
    return tuple(min(255, round(v * f + 14)) for v in c[:3])


def new():
    return Image.new("RGBA", (16, 16), (0, 0, 0, 0))


def put(img, x, y, c):
    x, y = int(round(x)), int(round(y))
    if 0 <= x < 16 and 0 <= y < 16:
        img.putpixel((x, y), tuple(c[:3]) + (255,))


def get(img, x, y):
    return img.getpixel((x, y)) if 0 <= x < 16 and 0 <= y < 16 else (0, 0, 0, 0)


def blob(img, cx, cy, rx, ry, base, angle=0.0, outline=True, lit=True):
    """A filled ellipse (rotated by `angle` degrees) with a light top-left, a dark bottom-right and a dark outline."""
    a = math.radians(angle)
    ca, sa = math.cos(a), math.sin(a)
    for y in range(16):
        for x in range(16):
            dx, dy = x + 0.5 - cx, y + 0.5 - cy
            u = (dx * ca + dy * sa) / rx
            v = (-dx * sa + dy * ca) / ry
            d = u * u + v * v
            if d <= 1.0:
                f = 1.0
                if lit:
                    f = 1.0 - 0.18 * (dx + dy) / (rx + ry) * 2
                    if d < 0.55 and dx + dy < -0.5:
                        f += 0.12
                put(img, x, y, shade(base, max(0.65, min(1.25, f))))
            elif outline and d <= 1.0 + 1.6 / max(rx, ry):
                if get(img, x, y)[3] == 0:
                    put(img, x, y, shade(base, OUTLINE))


def ring(img, cx, cy, r_out, r_in, base, outline=True):
    for y in range(16):
        for x in range(16):
            d = math.hypot(x + 0.5 - cx, y + 0.5 - cy)
            if r_in <= d <= r_out:
                f = 1.0 - 0.16 * ((x + 0.5 - cx) + (y + 0.5 - cy)) / (r_out * 2)
                put(img, x, y, shade(base, max(0.65, min(1.25, f))))
            elif outline and (r_out < d <= r_out + 0.9 or r_in - 0.9 <= d < r_in) and get(img, x, y)[3] == 0:
                put(img, x, y, shade(base, OUTLINE))


def line(img, x0, y0, x1, y1, c, width=1):
    steps = int(max(abs(x1 - x0), abs(y1 - y0)) * 2) + 1
    for i in range(steps + 1):
        t = i / steps
        x, y = x0 + (x1 - x0) * t, y0 + (y1 - y0) * t
        for ox in range(width):
            for oy in range(width):
                put(img, x + ox - (width - 1) / 2, y + oy - (width - 1) / 2, c)


def dots(img, points, c):
    for x, y in points:
        put(img, x, y, c)


def rect(img, x0, y0, x1, y1, c):
    for y in range(y0, y1 + 1):
        for x in range(x0, x1 + 1):
            put(img, x, y, c)


def outlined_rect(img, x0, y0, x1, y1, c):
    rect(img, x0 - 1, y0 - 1, x1 + 1, y1 + 1, shade(c, OUTLINE))
    rect(img, x0, y0, x1, y1, c)
    rect(img, x0, y0, x1, y0, lighten(c, 1.1))


# ---- Dish shapes ---------------------------------------------------------------------------------------------------

def plate(img, cx=8, cy=10):
    blob(img, cx, cy, 7.2, 4.4, (236, 238, 244), lit=False)
    blob(img, cx, cy, 5.2, 3.0, (250, 250, 252), outline=False, lit=False)


def draw_dish(shape, cols):
    base, accent, top = cols
    img = new()
    if shape == "loaf":
        blob(img, 8, 8, 8.2, 3.0, base, angle=-45)
        for i in range(3):
            line(img, 5 + i * 2.2 - 0.6, 10 - i * 2.2 - 1.2, 5 + i * 2.2 + 0.6, 10 - i * 2.2 + 0.2, top)
        dots(img, [(6, 6), (9, 9)], accent)
    elif shape == "crescent":
        for y in range(16):
            for x in range(16):
                dx, dy = x + 0.5 - 8, y + 0.5 - 11
                d = math.hypot(dx, dy)
                ang = math.degrees(math.atan2(dy, dx))
                if 3.4 <= d <= 7.4 and -170 <= ang <= -10:
                    put(img, x, y, shade(base, 1.12 - 0.35 * (d - 3.4) / 4))
        blob(img, 8, 8, 0.01, 0.01, base, outline=False)
        outline_of(img, shade(base, OUTLINE))
        line(img, 4, 8, 12, 8, accent)
        dots(img, [(6, 5), (10, 5)], accent)
    elif shape == "swirl":
        blob(img, 8, 8, 6.5, 6.5, base)
        ring(img, 8, 8, 4.6, 3.6, top, outline=False)
        ring(img, 8, 8, 2.4, 1.6, accent, outline=False)
        dots(img, [(8, 8), (12, 8)], accent)
    elif shape == "muffin":
        for y in range(10, 15):
            rect(img, 4 + (y - 10) // 2, y, 11 - (y - 10) // 2, y, shade(accent, 1.0 + 0.04 * (y - 10)))
        blob(img, 8, 7.5, 6.2, 4.4, base)
        dots(img, [(5, 6), (8, 4), (10, 7), (7, 8), (11, 5)], top)
        line(img, 5, 10, 11, 10, shade(accent, 0.7))
    elif shape == "slice":
        for y in range(4, 14):
            half = (y - 3) * 0.75
            for x in range(16):
                if abs(x + 0.5 - 8) <= half + 0.5 and y < 14:
                    layer = (y - 4) // 3
                    put(img, x, y, base if layer % 2 == 0 else accent)
        rect(img, 4, 13, 11, 13, shade(base, 0.7))
        outline_of(img, shade(base, OUTLINE))
        dots(img, [(8, 4), (7, 5), (9, 5)], top)
    elif shape == "flat":
        blob(img, 8, 8, 7.0, 5.0, base)
        dots(img, [(5, 7), (8, 6), (11, 8), (7, 10), (10, 11), (4, 10)], accent)
        dots(img, [(6, 8), (9, 9)], top)
    elif shape == "pretzel":
        ring(img, 8, 7, 5.2, 2.4, base)
        line(img, 3, 12, 13, 12, base, 2)
        line(img, 4, 11, 11, 5, shade(base, 0.9), 2)
        line(img, 12, 11, 5, 5, shade(base, 0.9), 2)
        dots(img, [(5, 5), (8, 3), (11, 5), (5, 12), (10, 12), (8, 8)], top)
    elif shape == "square":
        outlined_rect(img, 2, 5, 13, 12, base)
        rect(img, 3, 6, 12, 7, lighten(base, 1.12))
        dots(img, [(4, 6), (6, 7), (9, 6), (11, 7), (5, 10), (8, 9), (10, 10)], top)
        dots(img, [(4, 11), (7, 11), (11, 11)], accent)
    elif shape == "pizza":
        blob(img, 8, 8, 7.4, 7.0, base)
        blob(img, 8, 8, 5.8, 5.4, accent, outline=False, lit=False)
        dots(img, [(6, 5), (10, 6), (8, 9), (5, 9), (11, 10), (8, 12), (4, 7), (12, 8)], top)
        dots(img, [(7, 6), (9, 10), (5, 11)], shade(accent, 0.6))
    elif shape == "pie":
        blob(img, 8, 9, 7.4, 5.0, base)
        blob(img, 8, 8.4, 5.6, 3.5, top, outline=False, lit=False)
        for i in (-3, 0, 3):
            line(img, 8 + i - 3, 6, 8 + i + 3, 11, accent)
            line(img, 8 + i + 3, 6, 8 + i - 3, 11, accent)
        ring(img, 8, 8.8, 7.2, 5.6, accent, outline=False)
    elif shape == "fries":
        outlined_rect(img, 3, 9, 12, 14, top)
        for i, x in enumerate((4, 6, 8, 10, 11)):
            line(img, x, 8, x + (i % 2) - 0.5, 2 + (i * 3) % 4, base)
            put(img, x, 2 + (i * 3) % 4, accent)
        dots(img, [(5, 11), (9, 12)], lighten(top, 1.2))
    elif shape == "ring":
        ring(img, 8, 8, 6.4, 2.5, base)
        ring(img, 8, 8, 5.4, 3.4, top, outline=False)
        dots(img, [(5, 5), (9, 4), (11, 8), (4, 9), (7, 12), (11, 11)], accent)
    elif shape == "drumstick":
        blob(img, 6.5, 6.5, 5.2, 4.2, base, angle=-45)
        line(img, 9, 9, 13, 13, top, 2)
        dots(img, [(14, 12), (12, 14)], top)
        dots(img, [(4, 5), (6, 4), (7, 7), (5, 8)], accent)
    elif shape == "fillet":
        blob(img, 8, 8.5, 7.4, 4.4, base)
        line(img, 3, 8, 12, 8, accent)
        dots(img, [(5, 6), (7, 6), (9, 6), (11, 6), (6, 11), (9, 11)], accent)
        dots(img, [(4, 9), (8, 10), (12, 9)], top)
    elif shape == "stick":
        line(img, 3, 13, 12, 4, shade(base, OUTLINE), 4)
        line(img, 3, 13, 12, 4, base, 3)
        for t in (0.25, 0.5, 0.75):
            put(img, 3 + 9 * t - 1, 13 - 9 * t - 1, accent)
            put(img, 3 + 9 * t, 13 - 9 * t - 1, accent)
        dots(img, [(5, 10), (8, 8), (10, 5)], top)
    elif shape == "blob":
        blob(img, 8, 8, 5.6, 4.8, base)
        dots(img, [(6, 6), (9, 5), (10, 8), (7, 10), (5, 9), (11, 7)], accent)
        dots(img, [(8, 7), (7, 8)], top)
    elif shape == "noodles":
        nest(img, 8, 9, base, accent, top)
    elif shape == "rice":
        blob(img, 8, 10, 6.6, 3.6, (84, 120, 176))
        blob(img, 8, 7.5, 5.2, 4.2, base)
        dots(img, [(6, 5), (9, 4), (10, 7), (7, 8), (5, 7), (8, 6)], accent)
        dots(img, [(7, 5), (9, 6)], top)
    elif shape == "bowl":  # Culinary II soups: a pale bowl full of broth with bits floating in it
        blob(img, 8, 10, 7.2, 4.6, (214, 218, 228))
        blob(img, 8, 8.8, 6.0, 3.0, base, outline=False, lit=False)
        dots(img, [(5, 8), (8, 7), (10, 9), (7, 10), (11, 8), (6, 10)], accent)
        dots(img, [(6, 8), (9, 8), (8, 10)], top)
    elif shape.startswith("plate_"):
        plate(img)
        food_on_plate(img, shape[6:], base, accent, top)
    else:
        raise ValueError(shape)
    return img


def outline_of(img, colour):
    """A one pixel outline around every opaque pixel of `img` that touches transparency."""
    edge = []
    for y in range(16):
        for x in range(16):
            if get(img, x, y)[3] == 0:
                for ox, oy in ((1, 0), (-1, 0), (0, 1), (0, -1)):
                    if get(img, x + ox, y + oy)[3] != 0:
                        edge.append((x, y))
                        break
    for x, y in edge:
        put(img, x, y, colour)


def nest(img, cx, cy, base, accent, top):
    """A nest of noodles: wavy strands in two shades over a dark underlayer."""
    blob(img, cx, cy, 6.4, 4.4, shade(accent, 0.85), lit=False)
    inside = {(x, y) for y in range(16) for x in range(16)
              if get(img, x, y)[3] != 0 and get(img, x, y)[:3] != shade(shade(accent, 0.85), OUTLINE)}
    for i in range(7):
        for x in range(16):
            y = round(cy - 3.6 + i * 1.2 + math.sin(x * 0.85 + i * 1.7) * 1.1)
            if (x, y) in inside:
                put(img, x, y, base if i % 2 == 0 else lighten(base, 1.12))
    dots(img, [(6, 7), (10, 8)], top)


def food_on_plate(img, kind, base, accent, top):
    if kind == "noodles":
        nest(img, 8, 9, base, shade(base, 0.8), top)
        blob(img, 8, 8, 2.4, 1.6, accent, outline=False, lit=False)
        dots(img, [(6, 7), (10, 9), (8, 11)], top)
    elif kind == "fries":
        for i, x in enumerate((4, 5, 6, 7, 8)):
            line(img, x, 10, x + 2, 5 + i % 2, base)
        blob(img, 11, 10, 3.6, 2.2, accent)
        dots(img, [(11, 9), (9, 10)], top)
    elif kind == "burger":
        blob(img, 8, 6.5, 5.4, 2.8, base)
        rect(img, 3, 8, 12, 8, top)
        rect(img, 3, 9, 12, 10, accent)
        rect(img, 3, 11, 12, 11, base)
        dots(img, [(6, 5), (8, 4), (10, 5)], lighten(base, 1.3))
    elif kind == "mound":
        blob(img, 8, 8.5, 5.6, 3.4, base)
        dots(img, [(5, 8), (8, 6), (11, 8), (7, 10), (10, 10)], accent)
        dots(img, [(6, 7), (9, 8), (8, 10)], top)
    elif kind == "rolls":
        for cx, cy in ((5, 8), (11, 8), (8, 11)):
            ring(img, cx, cy, 2.8, 1.8, top, outline=False)
            blob(img, cx, cy, 1.8, 1.8, base, outline=False, lit=False)
            put(img, cx, cy, accent)
    elif kind == "roast":
        blob(img, 6, 9, 3.8, 2.6, base)
        blob(img, 12, 9, 2.2, 2.0, accent)
        line(img, 5, 6, 11, 6, top, 1)
        dots(img, [(10, 11), (8, 12), (13, 11)], top)
    elif kind == "dumplings":
        for cx, cy in ((5, 8), (11, 8), (8, 11)):
            blob(img, cx, cy, 2.8, 2.0, base)
            put(img, cx, cy - 1, accent)
        dots(img, [(8, 7)], top)
    else:
        raise ValueError(kind)


# ---- Ingredients ---------------------------------------------------------------------------------------------------

def draw_ingredient(shape, cols):
    base, accent = cols
    img = new()
    if shape == "lump":
        blob(img, 8, 9, 6.2, 5.0, base)
        dots(img, [(6, 7), (9, 6), (10, 10), (7, 11)], accent)
        dots(img, [(7, 7), (8, 6)], lighten(base, 1.2))
    elif shape == "flat":
        blob(img, 8, 8.5, 7.2, 4.6, base)
        dots(img, [(5, 8), (8, 7), (11, 9), (7, 10)], accent)
    elif shape == "dish":
        blob(img, 8, 9.5, 7.4, 4.6, (172, 176, 186))
        blob(img, 8, 9, 6.2, 3.7, base, outline=False)
        ring(img, 8, 9, 6.2, 4.8, accent, outline=False)
    elif shape == "noodles":
        nest(img, 8, 9, base, accent, lighten(base, 1.2))
    elif shape == "jar":
        rect(img, 5, 3, 10, 4, (150, 108, 66))
        outlined_rect(img, 4, 5, 11, 13, (196, 214, 224))
        rect(img, 5, 7, 10, 12, base)
        rect(img, 5, 7, 10, 7, lighten(base, 1.2))
        dots(img, [(6, 9), (8, 10), (9, 8)], accent)
    elif shape == "plate":
        blob(img, 8, 8.5, 7.2, 5.4, (230, 232, 240), lit=False)
        blob(img, 8, 8.5, 5.2, 3.7, base, outline=False, lit=False)
        ring(img, 8, 8.5, 7.0, 6.0, accent, outline=False)
    else:
        raise ValueError(shape)
    return img


# ---- Machine textures ----------------------------------------------------------------------------------------------

def noise(base, var, seed, size=16):
    rnd = random.Random(seed)
    img = new()
    for y in range(size):
        for x in range(size):
            f = 1 + (rnd.random() - 0.5) * var
            put(img, x, y, shade(base, f))
    return img


def planks(base, seed):
    img = noise(base, 0.10, seed)
    for y in (0, 5, 10, 15):
        rect(img, 0, y, 15, y, shade(base, 0.62))
    rnd = random.Random(seed + 1)
    for y in range(16):
        if y % 5 == 0:
            continue
        for _ in range(2):
            x = rnd.randrange(16)
            put(img, x, y, shade(base, 0.82))
    return img


def bricks(base, seed):
    img = noise(base, 0.14, seed)
    mortar = (176, 170, 160)
    for row in range(4):
        y = row * 4
        rect(img, 0, y + 3, 15, y + 3, mortar)
        for x in range(0 if row % 2 == 0 else 4, 16, 8):
            rect(img, x % 16, y, x % 16, y + 2, mortar)
    return img


def metal(base, seed):
    img = noise(base, 0.08, seed)
    for x in (0, 15):
        rect(img, x, 0, x, 15, shade(base, 0.6))
    for y in (0, 15):
        rect(img, 0, y, 15, y, shade(base, 0.6))
    for x, y in ((1, 1), (14, 1), (1, 14), (14, 14)):
        put(img, x, y, lighten(base, 1.4))
    return img


def stone(base, seed):
    img = noise(base, 0.16, seed)
    rnd = random.Random(seed + 7)
    for _ in range(14):
        put(img, rnd.randrange(16), rnd.randrange(16), shade(base, 0.7))
    return img


def machine_textures():
    """{texture name: image} of the five machines: `<id>_front`, `<id>_side`, `<id>_top` (`deep_fryer_oil` as well)."""
    out = {}
    wood, brick, iron, grey, brass = (170, 126, 74), (176, 84, 62), (60, 62, 68), (132, 134, 140), (206, 170, 78)

    # Proofing Cabinet: a wooden cupboard, glass door with a warm glow.
    out["proofing_cabinet_side"] = planks(wood, 11)
    out["proofing_cabinet_top"] = planks(shade(wood, 1.1), 12)
    front = planks(wood, 13)
    rect(front, 2, 2, 13, 13, shade(wood, 0.55))
    rect(front, 3, 3, 12, 12, (232, 214, 150))
    rect(front, 3, 3, 12, 4, (246, 232, 176))
    for y in (6, 9):
        rect(front, 3, y, 12, y, shade(wood, 0.7))
    rect(front, 11, 7, 11, 9, (60, 60, 64))
    out["proofing_cabinet_front"] = front

    # Brick Oven: a brick dome with a glowing mouth.
    out["brick_oven_side"] = bricks(brick, 21)
    out["brick_oven_top"] = bricks(shade(brick, 0.92), 22)
    front = bricks(brick, 23)
    for y in range(3, 15):
        half = 5 if y > 6 else 3 + (y - 3)
        for x in range(8 - half, 8 + half):
            put(front, x, y, (36, 24, 20))
    for y in range(8, 15):
        for x in range(4, 12):
            put(front, x, y, (230, 118, 30) if y > 10 else (168, 62, 24))
    rect(front, 5, 12, 10, 14, (250, 190, 70))
    out["brick_oven_front"] = front

    # Deep Fryer: dark iron tub with a gauge, golden oil on top.
    out["deep_fryer_side"] = metal(iron, 31)
    front = metal(iron, 32)
    ring(front, 8, 7, 4.2, 3.0, (210, 200, 190), outline=False)
    blob(front, 8, 7, 3.0, 3.0, (246, 240, 226), outline=False, lit=False)
    line(front, 8, 7, 10, 5, (190, 40, 36))
    rect(front, 3, 12, 12, 13, (30, 30, 34))
    out["deep_fryer_front"] = front
    top = metal(shade(iron, 1.1), 33)
    rect(top, 2, 2, 13, 13, (216, 164, 40))
    rect(top, 3, 3, 12, 12, (236, 190, 60))
    dots(top, [(5, 5), (9, 7), (6, 10), (11, 11)], (250, 220, 120))
    out["deep_fryer_top"] = top

    # Noodle Press: grey stone body with a cutter plate.
    out["noodle_press_side"] = stone(grey, 41)
    out["noodle_press_top"] = stone(shade(grey, 1.08), 42)
    front = stone(grey, 43)
    rect(front, 3, 4, 12, 11, shade(grey, 0.5))
    for x in range(4, 12, 2):
        rect(front, x, 5, x, 10, (236, 220, 160))
    rect(front, 3, 12, 12, 13, shade(grey, 0.7))
    out["noodle_press_front"] = front

    # Plating Station: brass counter, white serving plate on top.
    out["plating_station_side"] = metal(brass, 51)
    top = metal(brass, 52)
    blob(top, 8, 8, 6.2, 6.2, (240, 242, 248), lit=False)
    ring(top, 8, 8, 6.0, 4.6, (210, 214, 226), outline=False)
    out["plating_station_top"] = top
    front = metal(brass, 53)
    rect(front, 2, 3, 13, 9, shade(brass, 0.5))
    rect(front, 3, 4, 12, 8, (246, 238, 214))
    rect(front, 6, 11, 9, 12, (60, 60, 64))
    out["plating_station_front"] = front
    return out

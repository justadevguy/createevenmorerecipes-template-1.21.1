"""Pixel art shared by the generators, part of genlib (use it as g.<name>). Needs Pillow; every colour is (r, g, b).

shade(colour, factor)                darker below 1, towards white above
rect(img, x0, y0, x1, y1, colour)    a filled box, x1 / y1 not included; colour may have an alpha
pixels(rows, colours)                a picture from 16 strings: "." is clear, any other letter a key of `colours`
noise(colour, seed, spread=8)        a 16x16 grainy surface
plate(colour, seed=0)                the same with a bevelled edge and four rivets
item_shape(shape, base, accent)      a drawn item; shapes: ITEM_SHAPES (`gen_items.py --art OUT` shows them)
casing(metal, accent, compressed)    a machine's bolted side with a coloured band; `compressed` gives it the gold frame
ribbed(metal, accent, compressed)    a machine's inner body
MACHINE_SHAPES, METALS, SUPER_LINE, PARTS, MECHANISM   stock machine models (boxes with "#side" and "#drum") and casing colours (`gen_machines.py --art OUT`)
"""

import random
import sys

from PIL import Image, ImageDraw

METALS = {
    "cast_iron": (92, 95, 102),
    "bronze": (176, 122, 62),
    "steel": (128, 138, 150),
    "titanium": (150, 156, 180),
    "carbon_steel": (66, 76, 100),
    "blazesteel": (112, 52, 40),
    "cryosteel": (94, 148, 181),
}
# The metal whose Sheet Blocks upgrade a Compressed block of each metal to Supercompressed (gen_supercompressed.py LINES)
SUPER_LINE = {
    "cast_iron": "fortified_steel",
    "bronze": "titanium",
    "steel": "blazesteel",
    "titanium": "blazesteel",
    "carbon_steel": "blazesteel",
    "blazesteel": "cryosteel",
    "cryosteel": "cryosteel",  # the top metal: upgraded with its own Sheet Blocks
}
# Where a metal differs in the recipes: the gated form that stands in for gears and bolts it lacks, and the mechanism of its blocks
PARTS = {"blazesteel": "rods"}
MECHANISM = {"cryosteel": "cryo_mechanism"}
# The frame gen_supercompressed.py recognises by its exact colours and recasts in the upgrade metal (its GOLD_FRAME)
GOLD_LIGHT, GOLD_DARK, GOLD_RIVET = (0xF2, 0xCC, 0x6A), (0x8E, 0x62, 0x18), (0xFF, 0xEE, 0xA0)
MACHINE_SHAPES = {
    "press": [((0, 0, 0), (16, 6, 16), "#side"), ((1, 6, 1), (3, 14, 3), "#drum"), ((13, 6, 13), (15, 14, 15), "#drum"),
              ((1, 6, 13), (3, 14, 15), "#drum"), ((13, 6, 1), (15, 14, 3), "#drum"), ((4, 7, 4), (12, 11, 12), "#drum"),
              ((0, 13, 0), (16, 16, 16), "#side")],
    "drum": [((0, 0, 0), (16, 5, 16), "#side"), ((1, 5, 3), (15, 15, 13), "#drum"), ((0, 5, 5), (1, 12, 11), "#side"),
             ((15, 5, 5), (16, 12, 11), "#side")],
    "hood": [((0, 0, 0), (16, 7, 16), "#side"), ((2, 7, 2), (14, 9, 14), "#drum"), ((0, 7, 14), (16, 13, 16), "#side"),
             ((0, 13, 0), (16, 16, 16), "#side")],
    "hopper": [((0, 0, 0), (16, 9, 16), "#side"), ((2, 9, 2), (14, 12, 14), "#drum"), ((0, 12, 0), (16, 16, 3), "#side"),
               ((0, 12, 13), (16, 16, 16), "#side"), ((0, 12, 3), (3, 16, 13), "#side"), ((13, 12, 3), (16, 16, 13), "#side")],
    "tank": [((0, 0, 0), (16, 4, 16), "#side"), ((1, 4, 1), (15, 14, 15), "#drum"), ((0, 14, 0), (16, 16, 16), "#side")],
    "tower": [((0, 0, 0), (16, 4, 16), "#side"), ((3, 4, 3), (13, 13, 13), "#drum"), ((1, 7, 1), (15, 9, 15), "#side"),
              ((5, 13, 5), (11, 16, 11), "#side")],
    "bed": [((0, 0, 0), (16, 8, 16), "#side"), ((1, 8, 5), (15, 11, 11), "#drum"), ((0, 8, 1), (2, 14, 15), "#side"),
            ((14, 8, 1), (16, 14, 15), "#side")],
}

# Drawn in order: (primitive, coordinates, colour). b = base, a = accent, d = dark accent, 0 = cut a hole.
ITEM_SHAPES = {
    # finds (tools/tables/treasure_table.py)
    "fossil": [("oval", (2, 2, 13, 13), "b"), ("oval", (4, 4, 11, 11), "d"), ("oval", (5, 5, 11, 11), "b"), ("oval", (7, 7, 9, 9), "a")],
    "coin": [("oval", (3, 3, 12, 12), "b"), ("oval", (5, 5, 10, 10), "d"), ("rect", (7, 6, 8, 9), "a")],
    "bone": [("line", (4, 11, 11, 4), "b"), ("line", (5, 11, 12, 4), "b"), ("line", (4, 10, 11, 3), "b"), ("rect", (2, 10, 3, 11), "b"),
             ("rect", (4, 12, 5, 13), "b"), ("rect", (10, 2, 11, 3), "a"), ("rect", (12, 4, 13, 5), "a")],
    "tablet": [("poly", (3, 2, 12, 2, 13, 5, 12, 13, 5, 13, 2, 10), "b"), ("line", (5, 5, 10, 5), "d"), ("line", (5, 7, 8, 7), "d"),
               ("line", (6, 9, 10, 9), "d"), ("rect", (10, 7, 10, 7), "a")],
    "vase": [("rect", (5, 2, 10, 3), "a"), ("rect", (6, 4, 9, 4), "b"), ("oval", (3, 5, 12, 13), "b"), ("line", (3, 9, 12, 9), "a"),
             ("rect", (6, 14, 9, 14), "b")],
    "plate": [("poly", (1, 8, 9, 3, 14, 7, 6, 12), "b")],
    "disc": [("oval", (1, 2, 14, 13), "b"), ("oval", (3, 4, 12, 11), "a")],
    "sheet": [("poly", (2, 3, 13, 3, 13, 12, 2, 12), "b"), ("line", (4, 6, 11, 6), "a"), ("line", (4, 9, 11, 9), "a")],
    "rod": [("poly", (2, 12, 11, 3, 13, 5, 4, 14), "b")],
    "tube": [("poly", (1, 11, 9, 3, 13, 7, 5, 15), "b"), ("oval", (8, 2, 14, 8), "a"), ("oval", (10, 4, 12, 6), "0")],
    "ring": [("oval", (2, 2, 13, 13), "b"), ("oval", (5, 5, 10, 10), "0")],
    "gear": [("rect", (6, 1, 9, 14), "b"), ("rect", (1, 6, 14, 9), "b"), ("poly", (3, 4, 4, 3, 12, 11, 11, 12), "b"),
             ("poly", (11, 3, 12, 4, 4, 12, 3, 11), "b"), ("oval", (3, 3, 12, 12), "b"), ("oval", (5, 5, 10, 10), "a"),
             ("rect", (7, 7, 8, 8), "0")],
    "coil": [("rect", (3, 2, 12, 3), "d"), ("rect", (3, 12, 12, 13), "d"), ("rect", (4, 4, 11, 11), "b"),
             ("line", (4, 5, 11, 5), "a"), ("line", (4, 8, 11, 8), "a"), ("line", (4, 11, 11, 11), "a")],
    "bolt": [("rect", (4, 2, 11, 5), "b"), ("rect", (6, 6, 9, 14), "b"), ("line", (6, 8, 9, 8), "a"),
             ("line", (6, 10, 9, 10), "a"), ("line", (6, 12, 9, 12), "a")],
    "ingot": [("poly", (1, 9, 4, 5, 13, 4, 14, 8, 11, 12, 2, 13), "b"), ("poly", (4, 6, 12, 5, 11, 8, 3, 9), "a")],
    "brick": [("rect", (1, 5, 14, 11), "b"), ("line", (3, 7, 12, 7), "a")],
    "board": [("poly", (1, 9, 10, 4, 14, 7, 14, 9, 5, 14, 1, 11), "b"), ("line", (5, 13, 14, 8), "a")],
    "chip": [("rect", (3, 3, 12, 12), "b"), ("rect", (6, 6, 9, 9), "a")]
            + [("rect", box, "d") for n in (4, 7, 10) for box in ((1, n, 2, n), (13, n, 14, n), (n, 1, n, 2), (n, 13, n, 14))],
    "lump": [("poly", (3, 7, 6, 3, 11, 3, 14, 8, 12, 13, 5, 13, 2, 11), "b"), ("rect", (6, 6, 8, 7), "a"), ("rect", (9, 10, 10, 10), "a")],
    "powder": [("poly", (1, 13, 4, 9, 7, 6, 9, 6, 12, 9, 14, 13), "b"), ("rect", (7, 9, 7, 9), "a"), ("rect", (5, 11, 5, 11), "a"),
               ("rect", (10, 11, 10, 11), "a")],
    "pellets": [("oval", (x, y, x + 4, y + 4), c) for x, y, c in ((2, 3, "b"), (8, 2, "a"), (5, 7, "b"), (10, 8, "b"), (1, 10, "a"), (7, 11, "b"))],
    "bottle": [("rect", (6, 1, 9, 2), "a"), ("rect", (6, 3, 9, 5), "b"), ("rect", (4, 6, 11, 14), "b"), ("rect", (4, 9, 11, 11), "a")],
    "can": [("rect", (4, 2, 11, 14), "b"), ("rect", (4, 5, 11, 11), "a")],
    "drum": [("rect", (3, 1, 12, 14), "b"), ("line", (3, 5, 12, 5), "d"), ("line", (3, 10, 12, 10), "d"), ("rect", (5, 7, 10, 8), "a")],
    "roll": [("rect", (2, 5, 12, 11), "b"), ("oval", (9, 5, 14, 11), "a"), ("rect", (11, 8, 12, 8), "0")],
    "fibre": [("line", (x, 2, x + d, 13), c) for x, d, c in ((3, 2, "b"), (5, -1, "a"), (7, 1, "b"), (9, -1, "b"), (11, 1, "a"), (12, -2, "b"))]
             + [("rect", (3, 7, 12, 8), "d")],
    "pistol": [("rect", (1, 4, 11, 7), "b"), ("rect", (12, 5, 14, 6), "a"), ("poly", (3, 8, 7, 8, 5, 14, 1, 14), "d"), ("rect", (4, 2, 8, 3), "a")],
    "nozzle": [("rect", (3, 6, 8, 14), "a"), ("rect", (4, 4, 7, 5), "b"), ("rect", (4, 2, 12, 3), "b"), ("rect", (11, 4, 13, 5), "b"),
               ("rect", (3, 9, 8, 10), "d")],
    "handle": [("poly", (1, 12, 7, 6, 9, 8, 3, 14), "d"), ("poly", (6, 5, 10, 1, 14, 5, 10, 9), "b"), ("line", (9, 3, 12, 6), "a")],
    "bomb": [("oval", (2, 4, 12, 14), "b"), ("rect", (6, 2, 9, 4), "d"), ("line", (10, 2, 13, 1), "a"), ("line", (3, 9, 11, 9), "a")],
    "mask": [("poly", (2, 3, 13, 3, 13, 9, 10, 13, 5, 13, 2, 9), "b"), ("oval", (3, 5, 6, 8), "a"), ("oval", (9, 5, 12, 8), "a"),
             ("rect", (6, 10, 9, 13), "d")],
    "vest": [("poly", (2, 2, 5, 1, 7, 4, 8, 4, 10, 1, 13, 2, 12, 14, 3, 14), "b"), ("line", (4, 8, 11, 8), "a"), ("line", (4, 11, 11, 11), "a")],
    "boots": [("rect", (2, 3, 6, 12), "b"), ("rect", (9, 3, 13, 12), "b"), ("rect", (1, 11, 6, 13), "d"), ("rect", (9, 11, 14, 13), "d"),
              ("line", (2, 5, 6, 5), "a"), ("line", (9, 5, 13, 5), "a")],
    "crystal": [("poly", (7, 1, 10, 5, 9, 14, 5, 14, 4, 5), "b"), ("poly", (11, 6, 14, 9, 12, 14, 9, 14), "a"), ("line", (6, 5, 6, 12), "a")],
}


def shade(colour, factor):
    """factor < 1 darkens, > 1 lightens towards white."""
    if factor <= 1:
        return tuple(int(c * factor) for c in colour)
    return tuple(int(c + (255 - c) * (factor - 1)) for c in colour)


def _rgba(colour):
    return tuple(colour) + (255,) if len(colour) == 3 else tuple(colour)


def rect(img, x0, y0, x1, y1, colour):
    for y in range(y0, y1):
        for x in range(x0, x1):
            img.putpixel((x, y), _rgba(colour))


def pixels(rows, colours):
    if len(rows) != 16 or any(len(r) != 16 for r in rows):
        raise ValueError("pixels() needs 16 rows of 16 letters")
    img = Image.new("RGBA", (16, 16))
    for y, row in enumerate(rows):
        for x, letter in enumerate(row):
            if letter != ".":
                img.putpixel((x, y), _rgba(colours[letter]))
    return img


def noise(colour, seed, spread=8):
    rng, img = random.Random(seed), Image.new("RGBA", (16, 16))
    for y in range(16):
        for x in range(16):
            d = rng.randint(-spread, spread)
            img.putpixel((x, y), tuple(max(0, min(255, c + d)) for c in colour) + (255,))
    return img


def plate(colour, seed=0):
    img = noise(colour, seed)
    light, dark = shade(colour, 1.35), shade(colour, 0.6)
    rect(img, 0, 15, 16, 16, dark)
    rect(img, 15, 0, 16, 16, dark)
    rect(img, 0, 0, 15, 1, light)
    rect(img, 0, 0, 1, 15, light)
    for x in (2, 13):
        for y in (2, 13):
            rect(img, x, y, x + 1, y + 1, light)
    return img


def item_shape(shape, base, accent=None):
    """The 16x16 picture: flat shapes, then a light top-left edge, a dark bottom-right edge and an outline."""
    if shape not in ITEM_SHAPES:
        sys.exit("unknown art shape %r (one of %s)" % (shape, " ".join(ITEM_SHAPES)))
    accent = accent or shade(base, 1.35)
    colours = {"b": base, "a": accent, "d": shade(accent, 0.55)}
    flat = Image.new("RGBA", (16, 16))
    d = ImageDraw.Draw(flat)
    for kind, at, colour in ITEM_SHAPES[shape]:
        fill = colours[colour] + (255,) if colour != "0" else (0, 0, 0, 0)
        if kind == "poly":
            d.polygon(at, fill=fill)
        elif kind == "rect":
            d.rectangle(at, fill=fill)
        elif kind == "oval":
            d.ellipse(at, fill=fill)
        else:
            d.line(at, fill=fill)
    out = flat.copy()

    def solid(x, y):
        return 0 <= x < 16 and 0 <= y < 16 and flat.getpixel((x, y))[3] > 0
    for y in range(16):
        for x in range(16):
            if not solid(x, y):
                continue
            c = flat.getpixel((x, y))[:3]
            if not solid(x + 1, y) or not solid(x, y + 1):
                c = shade(c, 0.5)
            elif not solid(x - 1, y) or not solid(x, y - 1):
                c = shade(c, 1.3)
            else:
                c = shade(c, 0.94 + 0.03 * ((x * 5 + y * 3) % 5))
            out.putpixel((x, y), c + (255,))
    return out


def _grain(x, y):
    return 0.95 + 0.025 * ((x * 5 + y * 11) % 5)


def casing(metal, accent, compressed):
    """Bolted casing with a band in the machine's colour; the Compressed one has the gold frame."""
    img = Image.new("RGBA", (16, 16))
    for y in range(16):
        for x in range(16):
            edge_light, edge_dark = x == 0 or y == 0, x == 15 or y == 15
            if x in (0, 15) and y in (0, 15) and compressed:
                c = GOLD_RIVET
            elif edge_dark:
                c = GOLD_DARK if compressed else shade(metal, 0.55)
            elif edge_light:
                c = GOLD_LIGHT if compressed else shade(metal, 1.35)
            elif y in (6, 7, 8, 9):
                c = shade(accent, {6: 1.25, 9: 0.65}.get(y, 1.0) * _grain(x, y) if y != 6 else 1.25)
            elif x in (2, 13) and y in (3, 12):
                c = shade(metal, 1.5)
            elif x in (2, 13) and y in (4, 13):
                c = shade(metal, 0.6)
            else:
                c = shade(metal, _grain(x, y))
            img.putpixel((x, y), c + (255,))
    return img


def ribbed(metal, accent, compressed):
    """Ribbed inner body, a darker cut of the same metal with thin seams in the machine's colour."""
    img = Image.new("RGBA", (16, 16))
    body = shade(metal, 0.72 if not compressed else 0.6)
    for y in range(16):
        for x in range(16):
            rib = x % 4
            c = shade(accent, 0.8) if y in (2, 13) else shade(body, (1.18, 1.0, 0.92, 0.7)[rib])
            img.putpixel((x, y), c + (255,))
    return img

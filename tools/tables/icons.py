"""The picture of an icons_table shape."""
from PIL import Image

from icons_table import SHAPES

WOOD = {"=": (112, 80, 44)}


def shape(name, dark, light):
    """SHAPES[name] as a 16x16 icon: "#" in the colour between `dark` and `light`, lit from the top left."""
    rows = SHAPES[name]
    img = Image.new("RGBA", (16, 16), (0, 0, 0, 0))
    middle = tuple((a + b) // 2 for a, b in zip(dark, light))
    for y, row in enumerate(rows):
        for x, ch in enumerate(row):
            if ch == ".":
                continue
            if ch == "#":
                lit = y == 0 or rows[y - 1][x] == "." or x == 0 or row[x - 1] == "."
                shaded = y == 15 or rows[y + 1][x] == "." or x == 15 or row[x + 1:x + 2] == "."
                colour = light if lit else dark if shaded else middle
            else:
                colour = WOOD.get(ch) or (light if ch == "l" else dark)
            img.putpixel((x, y), (*colour, 255))
            if ch == "=" and x < 15 and row[x + 1] == ".":  # the shaft's shaded side
                img.putpixel((x + 1, y), (68, 46, 24, 255))
    return img

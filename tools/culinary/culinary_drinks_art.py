"""Pixel art of Culinary chat 4 (needs Pillow): the tea, coffee and cocoa ingredients and the textures of the six drink machines.
Imported by `gen_culinary_drinks.py`; every function returns a 16x16 RGBA image and draws the same pixels on every run (noise is
seeded). The drink items themselves (bottle and mug sprites tinted by the fluid) come from `tools/fluids2/gen_x1b_cellar.py`."""

from culinary_art import (blob, dots, line, lighten, metal, new, noise, planks, put, rect, ring, shade,  # noqa: F401
                          stone)

GREEN_LEAF = (92, 150, 62)


def leaf(img, cx, cy, angle_x, angle_y, base, vein):
    """A small leaf: an ellipse with a vein along its long axis (angle_x, angle_y = the end of the vein)."""
    blob(img, cx, cy, 2.6, 1.6, base, angle=0.8 if angle_x * angle_y > 0 else -0.8)
    line(img, cx - angle_x, cy - angle_y, cx + angle_x, cy + angle_y, vein)


def draw_drink_ingredient(shape, cols):
    base, accent = cols
    img = new()
    if shape == "leaves":
        leaf(img, 5, 6, 2, 1, base, accent)
        leaf(img, 10, 7, -2, 1, shade(base, 1.1), accent)
        leaf(img, 7, 11, 2, 1, lighten(base, 1.05), accent)
        dots(img, [(11, 11), (4, 10)], accent)
    elif shape == "powder":
        blob(img, 8, 10, 6.2, 3.8, base)
        blob(img, 8, 8, 4.2, 3.2, lighten(base, 1.1), outline=False)
        dots(img, [(6, 8), (9, 7), (10, 9), (7, 10), (5, 11)], accent)
        dots(img, [(8, 6)], lighten(base, 1.5))
    elif shape == "beans":
        for cx, cy in ((5, 6), (10, 6), (7, 10), (12, 11), (3, 11)):
            blob(img, cx, cy, 2.4, 1.8, base, angle=0.6)
            line(img, cx - 1, cy - 1, cx + 1, cy + 1, accent)
        dots(img, [(5, 5), (10, 5), (7, 9)], lighten(base, 1.4))
    else:
        raise ValueError(shape)
    return img


def drink_machine_textures():
    """{texture name: image} of the six drink machines: `<id>_front`, `<id>_side`, `<id>_top`."""
    out = {}
    wood, brass, iron, chrome, red = (170, 126, 74), (206, 170, 78), (62, 64, 70), (186, 194, 204), (178, 52, 48)

    # Tea Press: a wooden press with a brass screw over a green-glazed pot.
    out["tea_press_side"] = planks(wood, 111)
    front = planks(wood, 112)
    rect(front, 3, 3, 12, 8, (70, 120, 70))
    rect(front, 4, 4, 11, 7, (110, 164, 84))
    dots(front, [(5, 5), (8, 6), (10, 5)], (150, 200, 110))
    rect(front, 6, 10, 9, 12, brass)
    rect(front, 6, 12, 9, 12, shade(brass, 0.7))
    out["tea_press_front"] = front
    top = planks(shade(wood, 1.1), 113)
    ring(top, 8, 8, 5.4, 3.4, brass, outline=False)
    rect(top, 7, 7, 8, 8, shade(brass, 0.6))
    out["tea_press_top"] = top

    # Withering Rack: open slatted frame, trays of tea leaves.
    out["withering_rack_side"] = planks(shade(wood, 0.9), 121)
    front = planks(shade(wood, 0.9), 122)
    rect(front, 2, 2, 13, 13, shade(wood, 0.45))
    for y in (4, 8, 12):
        rect(front, 2, y, 13, y, shade(wood, 0.8))
        rect(front, 3, y - 1, 12, y - 1, GREEN_LEAF)
        dots(front, [(4, y - 1), (7, y - 1), (10, y - 1)], shade(GREEN_LEAF, 1.3))
    out["withering_rack_front"] = front
    top = planks(shade(wood, 1.05), 123)
    for x in (3, 6, 9, 12):
        rect(top, x, 1, x, 14, shade(wood, 0.55))
    out["withering_rack_top"] = top

    # Coffee Roaster: an iron drum with a round window showing beans, hopper on top.
    out["coffee_roaster_side"] = metal(iron, 131)
    front = metal(iron, 132)
    ring(front, 8, 8, 5.2, 3.8, (150, 150, 158), outline=False)
    blob(front, 8, 8, 3.8, 3.8, (70, 40, 26), outline=False, lit=False)
    dots(front, [(7, 7), (9, 8), (8, 9), (6, 8)], (126, 80, 48))
    rect(front, 3, 13, 12, 13, (214, 120, 40))
    out["coffee_roaster_front"] = front
    top = metal(shade(iron, 1.1), 133)
    blob(top, 8, 8, 5.4, 5.4, shade(iron, 0.7), lit=False)
    blob(top, 8, 8, 3.4, 3.4, (90, 56, 36), outline=False)
    dots(top, [(7, 7), (9, 9)], (140, 92, 56))
    out["coffee_roaster_top"] = top

    # Espresso Machine: brass body, a pressure gauge and a portafilter.
    out["espresso_machine_side"] = metal(brass, 141)
    front = metal(brass, 142)
    blob(front, 8, 5, 2.8, 2.8, (240, 240, 236), outline=True, lit=False)
    line(front, 8, 5, 9, 4, (190, 40, 36))
    rect(front, 5, 9, 10, 10, iron)
    rect(front, 7, 11, 8, 13, (90, 56, 36))
    rect(front, 6, 13, 9, 13, (240, 240, 236))
    out["espresso_machine_front"] = front
    top = metal(shade(brass, 1.1), 143)
    rect(top, 3, 3, 12, 12, shade(brass, 0.6))
    rect(top, 4, 4, 11, 11, (210, 176, 92))
    rect(top, 7, 7, 8, 8, iron)
    out["espresso_machine_top"] = top

    # Cocktail Shaker: a chrome shaker with a strainer lid and a stripe.
    out["cocktail_shaker_side"] = metal(chrome, 151)
    front = metal(chrome, 152)
    rect(front, 3, 5, 12, 6, (196, 60, 60))
    rect(front, 3, 9, 12, 9, shade(chrome, 0.7))
    dots(front, [(5, 7), (8, 7), (11, 7)], (250, 250, 252))
    rect(front, 6, 11, 9, 12, (70, 90, 130))
    out["cocktail_shaker_front"] = front
    top = metal(shade(chrome, 1.05), 153)
    ring(top, 8, 8, 5.2, 3.6, shade(chrome, 0.75), outline=False)
    dots(top, [(7, 7), (9, 7), (7, 9), (9, 9), (8, 8)], (80, 86, 96))
    out["cocktail_shaker_top"] = top

    # Soda Fountain: red cabinet, three taps with coloured lights, white counter.
    out["soda_fountain_side"] = metal(red, 161)
    front = metal(red, 162)
    rect(front, 2, 3, 13, 4, (244, 244, 240))
    for x, c in ((4, (60, 40, 30)), (8, (232, 212, 150)), (12, (210, 60, 110))):
        rect(front, x - 1, 6, x + 1, 7, c)
        rect(front, x, 8, x, 10, (190, 196, 206))
    rect(front, 3, 12, 12, 13, (230, 232, 238))
    out["soda_fountain_front"] = front
    top = metal((236, 238, 242), 163)
    rect(top, 3, 3, 12, 12, (210, 214, 224))
    ring(top, 8, 8, 3.6, 2.4, (170, 176, 190), outline=False)
    out["soda_fountain_top"] = top
    return out

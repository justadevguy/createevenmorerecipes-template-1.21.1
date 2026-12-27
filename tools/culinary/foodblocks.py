"""The food art kit's block faces: placed cakes, feasts, giant bars, showpieces and every food crop, bush and tree stage.

`textures()` returns {path under textures/: 16x16 RGBA image}. Colours are the hue shifted ramps of foodart, light comes from
the top left and nothing is single pixel noise: details are clusters of 2 to 4 pixels. gen_food_art.py writes them and
`paths()` tells the other generators to leave these files alone. Every random choice is seeded by the name, so a rerun is
identical.
"""

import random

from PIL import Image

from foodart import MATERIALS, ramp  # noqa: E402

BLOCK = "block/culinary/"


def _new():
    return Image.new("RGBA", (16, 16), (0, 0, 0, 0))


def tone(mat, i):
    """Tone 0 (outline) .. 4 (highlight) of a material."""
    return ramp(MATERIALS[mat])[i] + (255,)


def put(img, x, y, mat, i):
    if 0 <= x < 16 and 0 <= y < 16:
        img.putpixel((x, y), tone(mat, i))


def rect(img, x0, y0, x1, y1, mat, i):
    for y in range(y0, y1):
        for x in range(x0, x1):
            put(img, x, y, mat, i)


def blob(img, x, y, mat, rows):
    """A small cluster; rows are strings of tone digits, '.' is empty."""
    for dy, row in enumerate(rows.split()):
        for dx, ch in enumerate(row):
            if ch != ".":
                put(img, x + dx, y + dy, mat, int(ch))


def field(mat, seed, base=2, clusters=14, x0=0, y0=0, x1=16, y1=16):
    """A lit surface: the base tone with soft clusters, lighter towards the top left, darker towards the bottom right."""
    img, rnd = _new(), random.Random(seed)
    rect(img, x0, y0, x1, y1, mat, base)
    for _ in range(clusters):
        x, y = rnd.randrange(x0, x1 - 1), rnd.randrange(y0, y1 - 1)
        i = base + 1 if x + y < 14 else base - 1
        for dx, dy in ((0, 0), (1, 0), (0, 1))[: rnd.randrange(2, 4)]:
            put(img, x + dx, y + dy, mat, i)
    return img


def bevel(img, mat, x0=0, y0=0, x1=16, y1=16):
    rect(img, x0, y0, x1, y0 + 1, mat, 3)
    rect(img, x0, y0, x0 + 1, y1, mat, 3)
    rect(img, x0, y1 - 1, x1, y1, mat, 1)
    rect(img, x1 - 1, y0, x1, y1, mat, 1)


# ---- Cakes: name -> (frosting, sponge, filling, crust, decoration) ------------------------------------------------

CAKES = {
    "vanilla_cake": ("sugar", "vanilla", "cream", "crust", "sprinkles"),
    "chocolate_cake": ("darkchoc", "chocolate", "caramel", "darkbread", "swirl"),
    "strawberry_cake": ("pink", "vanilla", "strawberry", "crust", "strawberry"),
    "cheesecake": ("cream", "vanilla", "cream", "darkbread", "cherry"),
    "carrot_cake": ("white", "caramel", "sugar", "darkbread", "carrot"),
    "red_velvet_cake": ("white", "redvelvet", "sugar", "redvelvet", "crumbs"),
    "honey_cake": ("honey", "pastry", "cream", "crust", "comb"),
    "black_forest_cake": ("white", "chocolate", "cherry", "darkbread", "forest"),
    "birthday_cake": ("pink", "vanilla", "strawberry", "crust", "party"),
    "wedding_cake": ("white", "cream", "pink", "crust", "roses"),
}


def _decorate(img, kind, name):
    ring = ((3, 3), (7, 2), (11, 3), (12, 7), (11, 11), (7, 12), (3, 11), (2, 7))
    if kind == "sprinkles":
        for k, (x, y) in enumerate(ring + ((6, 6), (9, 8))):
            mat = ("pink", "sky", "yolk", "mint")[k % 4]
            blob(img, x, y, mat, "32" if k % 2 else "3 2")
    elif kind == "swirl":
        blob(img, 3, 3, "chocolate", "..33333.. .3.....3. 3..333..2 3.3...3.2 3.3.33..2 3.3....2. .3.2222.. ..3......")
        blob(img, 7, 7, "caramel", "43 32")
    elif kind == "strawberry":
        for x, y in ring[::2]:
            blob(img, x, y, "strawberry", "43 21")
        blob(img, 6, 5, "leaf", "3.3 .2.")
        blob(img, 6, 6, "cherry", "4332 3221 .21.")
    elif kind == "cherry":
        blob(img, 3, 6, "cherry", "..111111.. .12222221. 1223322221 1222222221 .12222211. ..111111..")
        for x, y in ((4, 5), (8, 3), (10, 9), (5, 10)):
            blob(img, x, y, "cherry", "43 21")
    elif kind == "carrot":
        for x, y in ((3, 3), (9, 4), (5, 9)):
            blob(img, x, y, "carrot", "432. .321 ...2")
            blob(img, x - 1, y - 1, "leaf", "3. .2")
        blob(img, 11, 11, "peanut", "32 21")
        blob(img, 3, 12, "peanut", "32")
    elif kind == "crumbs":
        rnd = random.Random(name)
        for x, y in ring + ((7, 7), (8, 6), (6, 8)):
            blob(img, x, y, "redvelvet", "32" if rnd.random() < 0.5 else "3 2")
    elif kind == "comb":
        for x, y in ((2, 2), (8, 2), (5, 6), (11, 6), (2, 10), (8, 10)):
            blob(img, x, y, "yolk", ".33. 3..2 .22.")
    elif kind == "forest":
        for x, y in ring[::2] + ((7, 7),):
            blob(img, x, y, "cherry", "43 21")
        for x, y in ((5, 4), (10, 6), (5, 10), (9, 11), (2, 8)):
            blob(img, x, y, "chocolate", "31")
    elif kind == "party":
        for k, (x, y) in enumerate(ring):
            blob(img, x, y, ("sky", "yolk", "mint", "white")[k % 4], "43 32")
        blob(img, 6, 6, "white", ".44. 4..3 3..2 .22.")
    elif kind == "roses":
        for x, y in ((2, 2), (10, 3), (3, 10), (10, 10)):
            blob(img, x, y, "pink", ".43. 4213 3132 .22.")
            blob(img, x + 3, y + 3, "leaf", "32")
        blob(img, 6, 6, "yolk", ".4. 432 .2.")


def _layers(img, sponge, filling):
    """Cake seen from the front: sponge and a filling line, y 10 to 15."""
    rect(img, 0, 10, 16, 16, sponge, 2)
    rect(img, 0, 12, 16, 13, filling, 2)
    rect(img, 0, 15, 16, 16, sponge, 1)
    for x in range(1, 16, 4):
        put(img, x, 12, filling, 3)
        put(img, x + 1, 12, filling, 3)


def cake(name):
    frost, sponge, filling, crust, deco = CAKES[name]
    out = {}
    top = field(frost, name + "top", clusters=9)
    bevel(top, frost, 0, 0)
    bevel(top, frost, 1, 1, 15, 15)
    _decorate(top, deco, name)
    out["top"] = top

    side = field(sponge, name + "side", clusters=16)
    _layers(side, sponge, filling)
    rect(side, 0, 8, 16, 10, frost, 2)
    rect(side, 0, 8, 16, 9, frost, 3)
    for k, x in enumerate(range(0, 16, 3)):  # the icing drips over the edge
        put(side, x, 10, frost, 2)
        put(side, x + 1, 10, frost, 1)
        if k % 2 == 0:
            put(side, x, 11, frost, 1)
    for x in (2, 7, 11, 14):
        put(side, x, 14, sponge, 3)
    if deco in ("party", "roses", "sprinkles"):
        for k, x in enumerate(range(1, 16, 4)):
            blob(side, x, 13, ("sky", "yolk", "mint", "pink")[k % 4] if deco != "roses" else "pink", "32")
    out["side"] = side

    inside = field(sponge, name + "cut", clusters=0)
    rect(inside, 0, 8, 16, 9, frost, 3)
    rect(inside, 0, 9, 16, 10, frost, 2)
    rect(inside, 0, 10, 16, 16, sponge, 3)
    rect(inside, 0, 11, 16, 12, filling, 2)
    rect(inside, 0, 13, 16, 14, filling, 2)
    rect(inside, 0, 15, 16, 16, crust, 1)
    rnd = random.Random(name + "crumb")
    for y in (10, 12, 14):  # open crumb in every sponge layer
        for x in range(rnd.randrange(3), 16, 4):
            put(inside, x, y, sponge, 2)
            put(inside, x + 1, y, sponge, 4)
    for x in range(2, 16, 5):
        put(inside, x, 11, filling, 3)
        put(inside, x + 2, 13, filling, 1)
    if deco == "forest":
        for x in (3, 9, 13):
            blob(inside, x, 11, "cherry", "32")
    if deco == "carrot":
        for x, y in ((2, 10), (7, 14), (12, 12)):
            blob(inside, x, y, "carrot", "32")
    out["inside"] = inside

    bottom = field(crust, name + "bottom", clusters=12)
    bevel(bottom, crust)
    out["bottom"] = bottom
    return {"%s%s_%s" % (BLOCK, name, part): img for part, img in out.items()}


# ---- Feasts: the top (x, z 2..13 show) and the side (rows 5..11 show, fewer as it is served) ----------------------

def _stack(seed, layers):
    """The cut face of a feast: layers of (material, rows) from row 5 down, each with its own chunks."""
    img, rnd, y = _new(), random.Random(seed), 5
    rect(img, 0, 0, 16, 16, layers[0][0], 2)
    for mat, height in layers:
        rect(img, 0, y, 16, y + height, mat, 2)
        rect(img, 0, y + height - 1, 16, y + height, mat, 1)
        for x in range(rnd.randrange(3), 16, rnd.randrange(3, 5)):
            put(img, x, y, mat, 3)
            put(img, x + 1, y, mat, 3)
        y += height
    rect(img, 0, y, 16, 16, layers[-1][0], 1)
    return img


def feasts():
    out = {}

    def feast(name, top, layers, crumbs=()):
        side = _stack(name + "side", layers)
        inside = _stack(name + "inside", layers)
        for k, mat in enumerate(crumbs):
            for x, y in ((2 + k * 5, 6), (4 + k * 5, 9)):
                blob(side, x, y, mat, "43 21")
                blob(inside, x + 2, y + 1, mat, "32")
        for part, img in (("top", top), ("side", side), ("inside", inside)):
            out["%s%s_%s" % (BLOCK, name, part)] = img

    top = field("bbq", "bbqtop")  # ribs, sausages and corn
    for y in (2, 5):
        blob(top, 2, y, "bbq", "4444443 3333332 1111111")
        for x in (3, 6):
            blob(top, x, y, "bone", "3 2")
    for x, y in ((9, 2), (9, 5)):
        blob(top, x, y, "sausage", ".4443 43322 .221.")
    for x in (2, 6, 10):
        blob(top, x, 9, "corn", "434 343 232 323")
    feast("barbecue_spread", top, (("bbq", 2), ("sausage", 2), ("greenpepper", 1), ("fried", 2)), ("corn", "bone"))

    top = field("wood", "charcuterie")
    bevel(top, "wood")
    for x, y in ((2, 2), (4, 3), (3, 5)):
        blob(top, x, y, "salami", ".44. 4314 3232 .22.")
    blob(top, 9, 2, "cheese", "4444. 33233 22322")
    blob(top, 10, 6, "mozzarella", "443 332 221")
    for x, y in ((3, 10), (5, 11), (7, 10), (6, 8)):
        blob(top, x, y, "grape", "43 21")
    for x, y in ((10, 10), (12, 11), (9, 12)):
        blob(top, x, y, "bread", "44 32")
    feast("charcuterie_board", top, (("salami", 2), ("cheese", 2), ("salami", 1), ("darkwood", 2)), ("mozzarella", "grape"))

    top = field("cheese", "lasagna", clusters=10)  # bubbled cheese, sauce showing through, basil
    bevel(top, "crust")
    for x, y in ((3, 3), (9, 4), (5, 9), (11, 10)):
        blob(top, x, y, "tomato", ".32. 3222 .21.")
    for x, y in ((7, 6), (3, 11), (11, 2)):
        blob(top, x, y, "herb", "43 .2")
    for x, y in ((6, 3), (10, 7), (8, 11)):
        blob(top, x, y, "crust", "32")
    feast("lasagna_tray", top, (("cheese", 1), ("tomato", 1), ("pasta", 1), ("beef", 1), ("pasta", 1), ("tomato", 1), ("pasta", 2)))

    top = field("glass", "seafood", clusters=12)  # crushed ice with prawns, lemon and shells
    for x, y in ((2, 2), (9, 3), (4, 9), (10, 10)):
        blob(top, x, y, "shrimp", ".443 43.2 32.. .21.")
    for x, y in ((6, 5), (11, 7), (3, 6)):
        blob(top, x, y, "lemon", "444 3.2 222")
    blob(top, 6, 11, "nori", "323 222")
    blob(top, 7, 2, "salmon", "43 32")
    feast("seafood_tower", top, (("shrimp", 2), ("glass", 1), ("salmon", 2), ("glass", 2)), ("lemon", "whitefish"))

    top = field("lettuce", "tacos")
    for y in (2, 7):
        for x in (2, 9):
            blob(top, x, y, "taco", ".4444. 444443 43..32 3....2")
            blob(top, x + 1, y + 2, "beef", "3232 2121")
            blob(top, x + 1, y + 1, "tomato", "3..3")
    for x, y in ((7, 4), (7, 11), (3, 12), (12, 12)):
        blob(top, x, y, "lime", "43 32")
    feast("taco_platter", top, (("taco", 2), ("lettuce", 1), ("tomato", 1), ("beef", 2), ("taco", 1)), ("cheese", "tomato"))

    top = field("leaf", "roast")  # a glazed bird on herbs with potatoes and carrots
    blob(top, 3, 3, "roast", "..44444... .444444433 4443333333 4333333332 4333333322 .333333222 ..222222..")
    for x, y in ((2, 2), (12, 2)):
        blob(top, x, y, "bone", "4. .3")
    for x in (2, 6, 10):
        blob(top, x, 11, "potato", "443 332 .21")
    for x, y in ((12, 6), (12, 9)):
        blob(top, x, y, "carrot", "43 32")
    feast("whole_roast", top, (("roast", 3), ("chicken", 2), ("roast", 1), ("leaf", 1)), ("fat",))
    return out


# ---- Giant bars, showpieces and other served blocks ---------------------------------------------------------------

BARS = {"giant_dark_chocolate_bar": "darkchoc", "giant_milk_chocolate_bar": "chocolate", "giant_ruby_chocolate_bar": "ruby",
        "giant_white_chocolate_bar": "whitechoc"}
SCULPTURES = {"chocolate_bunny": "chocolate", "chocolate_castle": "darkchoc", "chocolate_heart": "ruby",
              "chocolate_swan": "whitechoc"}
PLAIN = {"chocolate_pudding_body": "chocolate", "chocolate_pudding_top": "darkchoc", "flan_body": "honey",
         "flan_top": "caramel", "panna_cotta_body": "cream", "panna_cotta_top": "sugar", "fondue_dark": "darkchoc",
         "fondue_milk": "chocolate", "fondue_ruby": "ruby", "fondue_white": "whitechoc", "fondue_pot": "clay",
         "jamun_bowl_clay": "clay", "jamun_bowl_syrup": "honey", "assortment_box": "redvelvet", "assortment_gold": "honey",
         "dessert_plate": "china", "roast_meat": "roast"}
BOXES = {"box_berry_praline": "ruby", "box_caramel_praline": "caramel", "box_enrobed_apple": "chocolate",
         "box_enrobed_marshmallow": "darkchoc", "box_enrobed_shortbread": "chocolate", "box_honey_praline": "chocolate",
         "box_matcha_praline": "whitechoc"}
BOX_DOT = {"box_berry_praline": "cherry", "box_caramel_praline": "honey", "box_enrobed_apple": "redapple",
           "box_enrobed_marshmallow": "sugar", "box_enrobed_shortbread": "crumb", "box_honey_praline": "honey",
           "box_matcha_praline": "matcha"}


def _squares(mat, seed):
    """A moulded bar from above: squares of 4 by 4 with a lit and a shaded edge."""
    img = field(mat, seed, clusters=0)
    for y in range(0, 16, 4):
        for x in range(0, 16, 4):
            bevel(img, mat, x, y, x + 4, y + 4)
            put(img, x + 1, y + 1, mat, 4)
    return img


def _gloss(mat, seed, marks):
    """Smooth and shiny: two soft diagonal glints and a few shadows."""
    img = field(mat, seed, clusters=marks)
    for x, y, n in ((1, 2, 4), (9, 9, 3)):
        for k in range(n):
            put(img, x + k, y + n - k, mat, 3)
            put(img, x + k + 1, y + n - k, mat, 4 if k == n // 2 else 3)
    return img


def served():
    out = {}
    for name, mat in BARS.items():
        top = _squares(mat, name)
        out[BLOCK + name] = top
        out["%s%s_square" % (BLOCK, name)] = _gloss(mat, name + "square", 4)
        bevel(out["%s%s_square" % (BLOCK, name)], mat)
    for name, mat in SCULPTURES.items():
        body = _gloss(mat, name, 9)
        trim = field(mat, name + "trim", base=3, clusters=4)
        for y in range(1, 16, 5):
            for x in range((y % 2) * 2 + 1, 16, 5):
                blob(trim, x, y, mat, "44 41")
        out[BLOCK + name], out["%s%s_trim" % (BLOCK, name)] = body, trim
    for name, mat in PLAIN.items():
        out[BLOCK + name] = _gloss(mat, name, 8)
    for name, mat in BOXES.items():
        img = field(mat, name, clusters=5)
        bevel(img, mat)
        for y in (3, 10):
            for x in (3, 10):
                blob(img, x, y, BOX_DOT[name], ".43. 4332 .21.")
        out[BLOCK + name] = img
    jamun = field("honey", "jamun", clusters=6)
    for y in (1, 6, 11):
        for x in (1, 6, 11):
            blob(jamun, x, y, "bourguignon", ".43. 4332 3221 .21.")
    out[BLOCK + "jamun_bowl_jamun"] = jamun

    for name, mat, bits in (("skewer_meat", "steak", "greenpepper"), ("skewer_veg", "greenpepper", "pepper")):
        img = field(mat, name, clusters=10)
        for y in (2, 8, 13):
            for x in ((2, 9) if y != 8 else (5, 12)):
                blob(img, x, y, bits if (x + y) % 2 else mat, "443 321")
            rect(img, 0, y + 3 if y < 13 else 15, 16, y + 4 if y < 13 else 16, "char", 2)
        out[BLOCK + name] = img

    base = field("bread", "ginger_base", clusters=10)
    for x in range(0, 16):
        put(base, x, 0, "sugar", 2 if x % 4 else 4)
        put(base, x, 1 if x % 4 in (1, 2) else 0, "sugar", 2)
    wall = field("bread", "ginger_wall", clusters=10)
    for x in (2, 10):
        blob(wall, x, 4, "honey", "2222 2442 2432 2222")
        rect(wall, x, 3, x + 4, 4, "sugar", 3)
        rect(wall, x, 8, x + 4, 9, "sugar", 2)
    for x in (1, 7, 14):
        blob(wall, x, 12, "cherry", "43 21")
    for x in range(0, 16, 2):
        put(wall, x, 0, "sugar", 3)
    roof = field("sugar", "ginger_roof", clusters=6)
    for y in (4, 9, 14):
        for x in range(0, 16, 4):
            blob(roof, x, y, "sugar", "1..1 .11.")
    for k, (x, y) in enumerate(((2, 1), (8, 2), (13, 1), (5, 6), (11, 7), (1, 11), (8, 11), (14, 11))):
        blob(roof, x, y, ("cherry", "lime", "yolk", "sky")[k % 4], "43 21")
    out[BLOCK + "gingerbread_house_base"] = base
    out[BLOCK + "gingerbread_house_wall"] = wall
    out[BLOCK + "gingerbread_house_roof"] = roof

    cup = field("pastry", "cupcake", clusters=0)
    for x in range(0, 16, 3):
        rect(cup, x, 7, x + 1, 16, "crust", 2)
        rect(cup, x + 1, 7, x + 2, 16, "pastry", 3)
    rect(cup, 0, 0, 16, 7, "pink", 2)
    rect(cup, 0, 0, 16, 1, "pink", 4)
    rect(cup, 0, 6, 16, 7, "pink", 1)
    for k, x in enumerate(range(1, 16, 4)):
        blob(cup, x, 2 + k % 2, ("sugar", "sky", "yolk", "mint")[k], "43 32")
    out[BLOCK + "cupcake_tower_cupcake"] = cup
    return out


# ---- Crops, bushes and trees --------------------------------------------------------------------------------------

def _leaf(img, x, y, mat, side=1, big=False):
    """A pointed leaf leaving (x, y) to the left (side -1) or right (1)."""
    cells = ((0, 0, 1), (1, 0, 2), (1, -1, 3), (2, -1, 4 if side < 0 else 3), (2, 0, 2))
    if big:
        cells += ((3, -1, 2), (2, -2, 4), (3, 0, 1), (1, 1, 1))
    for dx, dy, i in cells:
        put(img, x + side * dx, y + dy, mat, i)


def _stem(img, x, top, mat):
    for y in range(top, 16):
        put(img, x, y, mat, 2 if y % 3 else 1)


HEIGHTS = (4, 7, 11, 14)


def upright(name, stage, leaf, fruit, shape, spots):
    """Two staked plants (tomato, pepper, bean ...); `spots` are where fruit hangs once it forms."""
    img = _new()
    h = HEIGHTS[stage]
    for n, cx in enumerate((4, 11)):
        _stem(img, cx, 16 - h + n, leaf)
        for i, y in enumerate(range(16 - h + 2 + n, 16, 3)):
            side = -1 if (i + n) % 2 == 0 else 1
            _leaf(img, cx, y, leaf, side, stage > 1)
            if stage > 1:
                _leaf(img, cx, y + 1, leaf, -side)
        blob(img, cx - 1, 16 - h - 1 + n, leaf, "4.3 .2.")
    if stage >= 2:
        for x, y in spots[: len(spots) if stage == 3 else 2]:
            blob(img, x, y, fruit if stage == 3 else "greenpea", shape if stage == 3 else "32")
    return img


def grass(name, stage, leaf, fruit, grain):
    img = _new()
    h = HEIGHTS[stage]
    for i, cx in enumerate((1, 4, 7, 10, 13)):
        top = 16 - max(2, h - (i % 2) * 2)
        for y in range(top, 16):
            lean = 1 if y < top + 3 and i % 2 == 0 else 0
            put(img, cx + lean, y, leaf, 2 if (y + i) % 4 else 3)
            if stage and y > top + 2:
                put(img, cx + 1, y, leaf, 1)
        if stage >= 2:
            blob(img, cx, top, fruit if stage == 3 else leaf, grain if stage == 3 else "4 3")
    return img


def bulb(name, stage, leaf, fruit, shape):
    img = _new()
    h = HEIGHTS[stage]
    for i, cx in enumerate((3, 8, 12)):
        top = 16 - max(2, h - 2 - (i % 2) * 2)
        for k, y in enumerate(range(top, 16)):
            put(img, cx - (1 if k < 2 else 0), y, leaf, 3 if k < 3 else 2)
            if stage:
                put(img, cx + (2 if k < 2 else 1), y + 1, leaf, 1 if k % 2 else 2)
    if stage >= 2:
        for cx in (2, 7, 11):
            blob(img, cx, 13 if stage == 3 else 14, fruit, shape if stage == 3 else "43 21")
    return img


def rosette(name, stage, leaf, heart):
    img = _new()
    rings = ((8, 14, 3), (8, 13, 4), (8, 12, 6), (8, 11, 7))
    cx, cy, half = rings[stage]
    for y in range(cy - half // 2 - (stage > 1), 16):
        width = half - max(0, cy - y)
        for x in range(cx - width, cx + width):
            put(img, x, y, leaf, 3 if x < cx - 1 and y < 14 else 1 if y > 14 or x > cx + 3 else 2)
    for x in range(cx - half + 1, cx + half - 1, 3):
        blob(img, x, cy - 1 - (x % 2), leaf, "44. .32 ..1")
    if stage >= 2:
        blob(img, cx - 2, cy - 2, heart, ".44. 4332 3321 .21." if stage == 3 else "43 21")
    return img


def stalk(name, stage, leaf, fruit, cob):
    """Tall paired stalks (corn, ginger, sesame)."""
    img = _new()
    h = HEIGHTS[stage] + 1
    for n, cx in enumerate((4, 11)):
        for y in range(16 - h + n, 16):
            put(img, cx, y, leaf, 2)
            put(img, cx + 1, y, leaf, 1)
        for i, y in enumerate(range(16 - h + 4 + n, 15, 4)):
            _leaf(img, cx, y, leaf, -1 if (i + n) % 2 == 0 else 1, stage > 1)
        blob(img, cx, 16 - h - 1 + n, leaf, "4. 32")
        if stage >= 2:
            blob(img, cx + (2 if n == 0 else -2), 16 - h + 6, fruit if stage == 3 else "leaf", cob if stage == 3 else "43 32 21")
    return img


def bush(name, stage, leaf, fruit, shape, spots):
    """A rounded bush of leaf clusters, seeded so each has its own outline."""
    img, rnd = _new(), random.Random(name)
    rx, ry = ((4, 3), (5, 5), (7, 8), (7, 11))[stage]
    cells = [(x, y) for y in range(16 - ry, 16) for x in range(8 - rx, 8 + rx)
             if ((x - 7.5) / rx) ** 2 + ((y - 15.5) / ry) ** 2 <= 1.05]
    for x, y in cells:
        put(img, x, y, leaf, 1)
    for k in range(len(cells) // 6 + 2):
        x, y = cells[rnd.randrange(len(cells))]
        lit = x < 8 and y < 16 - ry // 2
        blob(img, x - 1, y - 1, leaf, ".44 432 32." if lit else ".32 321 21.")
    if stage >= 2:
        for x, y in spots[: len(spots) if stage == 3 else 3]:
            if stage == 3:
                blob(img, x, y, fruit, shape)
            else:
                blob(img, x, y, "leaf", "43")
    return img


def vanilla(stage):
    img = _new()
    h = HEIGHTS[stage]
    _stem(img, 8, 16 - h, "wood")
    _stem(img, 7, 16 - h, "wood")
    for i, y in enumerate(range(16 - h + 1, 16, 3)):
        _leaf(img, 7 if i % 2 else 8, y, "greenpea", -1 if i % 2 else 1, stage > 0)
    if stage >= 2:
        for x, y in ((4, 16 - h + 4), (11, 16 - h + 6), (5, 16 - h + 8)):
            blob(img, x, y, "darkchoc" if stage == 3 else "leaf", "3 2 2 2 1" if stage == 3 else "4 3 2")
    if stage == 3:
        blob(img, 9, 16 - h, "vanilla", ".4. 434 .3.")
    return img


def trellis(stage):
    img = _new()
    for x in (1, 14):
        _stem(img, x, 1, "wood")
    rect(img, 1, 2, 15, 3, "wood", 3)
    rect(img, 1, 3, 15, 4, "wood", 1)
    rnd = random.Random("trellis")
    count = (4, 9, 16, 20)[stage]
    spots = [(x, y) for y in (13, 10, 7, 4) for x in (2, 6, 10, 8, 4)]
    for x, y in spots[:count]:
        blob(img, x + rnd.randrange(2), y + rnd.randrange(2), "leaf", ".44. 4322 .21.")
    if stage >= 2:
        for x, y in ((3, 6), (9, 5), (6, 9)):
            if stage == 3:
                blob(img, x, y, "grape", "43432 32321 .221. ..1..")
            else:
                blob(img, x, y, "greenpea", "43 32 .2")
    return img


def tree_leaves(name, leaf, fruit, ripe):
    img, rnd = _new(), random.Random(name)
    rect(img, 0, 0, 16, 16, leaf, 1)
    for y in range(0, 16, 3):
        for x in range((y % 2) * 2, 16, 4):
            blob(img, x + rnd.randrange(2), y, leaf, ".44 432 32." if rnd.random() < 0.6 else ".33 322 21.")
    for _ in range(12):  # holes: the leaf is cutout
        x, y = rnd.randrange(16), rnd.randrange(16)
        img.putpixel((x, y), (0, 0, 0, 0))
        img.putpixel(((x + 1) % 16, y), (0, 0, 0, 0))
    for x, y in ((2, 2), (10, 3), (6, 8), (12, 11), (2, 11)):
        if ripe:
            blob(img, x, y, fruit, ".43. 4332 3221 .11.")
        else:
            blob(img, x + 1, y + 1, "lettuce", "43")
    return img


def sapling(name, leaf, fruit):
    img = bush(name + "sapling", 2, leaf, fruit, "43", ())
    crown = img.crop((0, 8, 16, 16))
    img = _new()
    for y in range(9, 16):
        put(img, 7, y, "wood", 3)
        put(img, 8, y, "wood", 1)
    img.alpha_composite(crown, (0, 2))
    for x, y in ((5, 5), (9, 6), (7, 3)):
        blob(img, x, y, fruit, "43 32")
    return img


def plants():
    out = {}
    red = ((1, 7), (6, 9), (12, 5), (8, 11), (13, 11))
    for name, leaf, fruit, shape, spots in (
            ("tomato", "herb", "tomato", "43 32", red), ("pepper", "greenpepper", "cherry", "43 32 .2", red),
            ("bell_pepper", "leaf", "pepper", "434 332 .21", ((1, 7), (7, 9), (12, 6), (8, 12))),
            ("chili", "herb", "chili", "4 3 3 2", ((2, 7), (6, 9), (9, 6), (13, 9), (6, 4))),
            ("eggplant", "leaf", "eggplant", "43 32 32 .2", ((1, 7), (7, 8), (12, 6))),
            ("cucumber", "leaf", "greenpepper", "4. 33 32 .2", ((2, 8), (7, 7), (12, 9))),
            ("zucchini", "greenpepper", "cucumber", "4.. 43. .32 ..2", ((1, 10), (6, 11), (10, 9))),
            ("soybean", "greenpea", "cornbread", "4. 32 .2", ((2, 7), (6, 10), (9, 6), (13, 9), (6, 5)))):
        for stage in range(4):
            out["%s%s_plant_stage%d" % (BLOCK, name, stage)] = upright(name, stage, leaf, fruit, shape, spots)
    for stage in range(4):
        def add(name, img, suffix="_plant"):
            out["%s%s%s_stage%d" % (BLOCK, name, suffix, stage)] = img
        add("rice", grass("rice", stage, "leaf", "saffron", "44 43 33 .2"))
        add("onion", bulb("onion", stage, "leaf", "pastry", ".44. 4332 .21."))
        add("garlic", bulb("garlic", stage, "greenpea", "sugar", ".4. 432 321"))
        add("peanut", bulb("peanut", stage, "herb", "peanut", "43. 3243 .232"))
        add("sweet_potato", bulb("sweet_potato", stage, "greenpepper", "clay", "443. 3332 .221"))
        add("cabbage", rosette("cabbage", stage, "cabbage", "lettuce"))
        add("lettuce", rosette("lettuce", stage, "lettuce", "leaf"))
        add("spinach", rosette("spinach", stage, "herb", "leaf"))
        add("corn", stalk("corn", stage, "leaf", "corn", "43 43 32 32"))
        add("ginger", stalk("ginger", stage, "greenpea", "pastry", "43. 332 .2."))
        add("sesame", stalk("sesame", stage, "herb", "crumb", "4.3 .2. 3.2"))
        add("vanilla", vanilla(stage))
        add("grape", trellis(stage), "_trellis")
        low = ((4, 10), (9, 9), (7, 13), (11, 12), (3, 13))
        high = ((3, 8), (9, 6), (6, 11), (11, 10), (7, 4))
        for name, leaf, fruit, shape, spots in (
                ("strawberry", "leaf", "cherry", "343 232 .1.", low), ("blueberry", "herb", "blueberry", "43 32", high),
                ("raspberry", "greenpepper", "cherry", "43 32 .2", high), ("tea", "herb", "lettuce", "4.4 .3.", high),
                ("basil", "leaf", "sugar", "4 3", high), ("mint", "greenpea", "taro", "43 .2", high),
                ("rosemary", "rosemary", "sky", "4.3", high), ("thyme", "sage", "pink", "43", high),
                ("cardamom", "greenpea", "saffron", ".4 43 32", low)):
            add(name, bush(name, stage, leaf, fruit, shape, spots), "_bush")
        out["block/fluids2/coffee_bush_stage%d" % stage] = bush("coffee", stage, "greenpepper", "redapple", "43 32", high)
    for name, leaf, fruit in (("lemon", "leaf", "lemon"), ("olive", "sage", "olive"), ("orange", "herb", "orange"),
                              ("peach", "leaf", "peach")):
        out["%s%s_leaves" % (BLOCK, name)] = tree_leaves(name, leaf, fruit, False)
        out["%s%s_leaves_ripe" % (BLOCK, name)] = tree_leaves(name, leaf, fruit, True)
        out["%s%s_sapling" % (BLOCK, name)] = sapling(name, leaf, fruit)
    return out


def textures():
    out = {}
    for name in CAKES:
        out.update(cake(name))
    out.update(feasts())
    out.update(served())
    out.update(plants())
    return out


_PATHS = None


def paths():
    """The texture paths this module owns (no extension)."""
    global _PATHS
    if _PATHS is None:
        _PATHS = frozenset(textures())
    return _PATHS

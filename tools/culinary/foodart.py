"""The food art kit: hand pixelled 16x16 icons built from grids, stamps and shared vessels, in one painted style.

An icon is `render(template, materials, extras)`:
  template   a vessel of VESSELS (bowl, plate, ...) or a hand drawn shape of SHAPES
  materials  names of MATERIALS separated by spaces; a shape's slots take them in order (slot a = digits 1-4, b = qwer,
             c = asdf, d = zxcv; 1/q/a/z is the darkest tone, 4/r/f/v the highlight). A vessel takes one: what fills it
             ("-" for nothing).
  extras     "stamp:material@x,y" separated by spaces: a STAMPS piece with its top left corner at x,y, painted in order

Every material is a ramp with hue shift (shadows redder, highlights yellower) and the outline is added at the end in the
darkest tone of the pixel it borders, so no outline is ever black. Light comes from the top left.
"""

import colorsys

from PIL import Image

MATERIALS = {
    # broths and sauces
    "stew": (146, 74, 40), "gravy": (120, 62, 36), "tomato": (214, 62, 36), "curry": (224, 146, 30), "cream": (240, 222, 176),
    "clear": (204, 148, 62), "miso": (196, 142, 70), "wine": (112, 36, 52), "coconut": (238, 160, 74), "chili": (188, 40, 26),
    "tonkotsu": (226, 200, 150), "bourguignon": (104, 44, 34), "butter": (232, 112, 40), "greenpea": (120, 156, 60),
    # meats and fish
    "beef": (162, 78, 46), "steak": (130, 56, 40), "rare": (206, 88, 88), "chicken": (232, 184, 112), "roast": (190, 108, 44),
    "fried": (218, 140, 44), "pork": (222, 140, 122), "bacon": (184, 60, 44), "fat": (244, 208, 180), "sausage": (172, 82, 46),
    "ham": (226, 118, 118), "salami": (168, 44, 44), "lamb": (142, 66, 52), "char": (92, 50, 34), "bbq": (138, 46, 30),
    "tandoor": (212, 70, 30), "salmon": (240, 128, 84), "tuna": (190, 56, 72), "whitefish": (236, 224, 200),
    "shrimp": (244, 138, 96), "bone": (240, 230, 206), "tofu": (244, 236, 204), "friedtofu": (222, 164, 68),
    # plants
    "carrot": (242, 140, 36), "potato": (236, 204, 110), "onion": (232, 214, 190), "redonion": (156, 60, 120),
    "herb": (80, 140, 44), "leaf": (124, 184, 56), "lettuce": (150, 204, 80), "cucumber": (170, 212, 120), "pea": (110, 172, 48),
    "pepper": (220, 46, 34), "greenpepper": (80, 150, 46), "yellowpepper": (244, 196, 40), "mushroom": (184, 146, 108),
    "corn": (250, 202, 46), "eggplant": (108, 48, 116), "olive": (70, 70, 46), "greenolive": (140, 150, 52), "lemon": (248, 218, 56),
    "lime": (146, 196, 50), "cabbage": (174, 208, 130), "nori": (38, 66, 46), "bean": (136, 82, 46), "yam": (224, 112, 34),
    "pumpkin": (222, 120, 30), "apple": (240, 208, 120), "redapple": (196, 44, 36), "berry": (122, 40, 112), "cherry": (204, 30, 58),
    "kiwi": (128, 180, 52), "orange": (246, 154, 34),
    # grains, dough, dairy, sweets
    "rice": (240, 236, 222), "saffron": (242, 188, 50), "jollof": (220, 100, 40), "noodle": (242, 210, 120), "udon": (240, 230, 204),
    "ramen": (240, 196, 80), "pasta": (240, 200, 90), "bread": (214, 152, 68), "crust": (184, 112, 44), "darkbread": (128, 76, 40),
    "crumb": (244, 220, 160), "dough": (238, 214, 162), "pastry": (232, 176, 84), "steamed": (240, 232, 214), "tortilla": (238, 206, 130),
    "taco": (236, 186, 70), "cornbread": (238, 188, 56), "egg": (248, 244, 232), "yolk": (248, 176, 30), "omelette": (246, 204, 62),
    "cheese": (250, 190, 40), "mozzarella": (248, 236, 198), "chocolate": (110, 62, 38), "jam": (150, 30, 70), "peanut": (190, 130, 66),
    "sugar": (250, 244, 232), "pesto": (100, 138, 36), "mayo": (246, 236, 196),
    # vessels
    "wood": (142, 86, 44), "darkwood": (104, 62, 36), "china": (222, 224, 232), "bluechina": (76, 108, 170), "lacquer": (58, 46, 58),
    "redlacquer": (162, 40, 40), "iron": (78, 80, 92), "bamboo": (202, 164, 88), "paper": (236, 228, 208), "redpaper": (206, 48, 44),
    "clay": (178, 94, 56), "teal": (60, 136, 128),
}


def _toward(hue, target, amount):
    diff = (target - hue + 0.5) % 1.0 - 0.5
    return (hue + max(-amount, min(amount, diff))) % 1.0


def ramp(rgb):
    """(outline, dark, mid, light, highlight) of a material."""
    h, s, v = colorsys.rgb_to_hsv(*(c / 255 for c in rgb))
    grey = s < 0.08
    steps = [  # hue target, hue shift, value factor, value add, saturation factor, saturation add
        (0.0, 0.07, 0.32, 0.02, 1.15, 0.22 if not grey else 0.0),
        (0.0, 0.045, 0.72, 0.0, 1.05, 0.12 if not grey else 0.02),
        (0.0, 0.0, 1.0, 0.0, 1.0, 0.0),
        (0.12, 0.022, 1.07, 0.025, 0.88, 0.0),
        (0.15, 0.04, 1.13, 0.085, 0.62, 0.0),
    ]
    out = []
    for target, shift, vf, va, sf, sa in steps:
        rgb2 = colorsys.hsv_to_rgb(_toward(h, target, shift), max(0.0, min(1.0, s * sf + sa)), max(0.0, min(1.0, v * vf + va)))
        out.append(tuple(round(c * 255) for c in rgb2))
    return out


# ---- Stamps: digits 1-4 are the tones of the one material ----------------------------------------------------------

def _g(text):
    return text.split()


STAMPS = {
    "dot": _g("3"), "speck": _g("1"), "shine": _g("4"), "pair": _g("43"), "diag": _g("4. .2"),
    "bit": _g("43 32"), "cube": _g("443 432 321"), "chunk": _g(".44. 4332 .221"), "big": _g(".443. 43332 33221 .211."),
    "slice": _g(".43. 4313 .32."), "coin": _g("444 4.2 222"), "ring": _g(".44. 4..3 3..2 .22."), "hoop": _g(".43. 3..2 .21."),
    "leaf": _g("43. .32"), "frond": _g(".4. 432 .2."), "sprig": _g("4.4 .3. 2.."), "bush": _g(".44.4. 433432 .32221"),
    "strip": _g("...43 .432. 32..."), "flat": _g("44443 32221"), "bar": _g("4443 3221"), "stick": _g("4 3 3 3 2"),
    "short": _g("4 3 2"), "slant": _g("..4 .3. 2.."), "ball": _g(".43. 4432 3321 .21."), "small": _g(".4. 432 .21"),
    "noodles": _g("..44..44.. .3..33..3. 3.44..44.3 .2..22..2."), "nest": _g("...4444... .43..3344. 4.3344..33 .33..2233."),
    "wave": _g(".44..44. 4..33..3"), "curl": _g(".443 43.. 3... .32."), "squig": _g("4.. .3. ..4 .3. 2.."),
    "heap": _g("....44.... ..444333.. .433333322 4333332221"), "mound": _g("..4444.. .444333. 44333332 33332221"),
    "egg": _g(".444. 44443 44433 .332."), "halfegg": _g(".44. 4..3 4..3 .32."), "dumpling": _g("..4.. .444. 44333 32221"),
    "moon": _g("..444.. .43334. 4332223 .2...2."), "parcel": _g(".4.4. .343. 43332 32221 .221."),
    "fan": _g("43.43.43 32132132 21.21.21"), "slab": _g(".44443. 4333332 3222221"), "patty": _g(".444443. 43333332 .222211."),
    "sausage": _g(".....44. ...4433. .44332.. 4332.... .2......"), "link": _g(".44443. 4333332 .22221."),
    "fish": _g("..444.4. .4333343 43333222 .222..1."), "cutlet": _g("..4443.. .444333. 44343332 .3332321 ..2221.."),
    "drum": _g(".444... 44433.. 43333.. .33322. ..222.."), "knob": _g("4.4 .3. 3.2"), "shin": _g("4.. .3. ..2"),
    "shrimp": _g(".443 4.32 3..1 .21."), "wedge": _g("...4 ..43 .433 3332"), "half": _g(".444. 43334 32223"),
    "fries": _g("4..4.4 3.43.3 343343 323232"), "chip": _g("..4.. .443. 44332 22221"), "drizzle": _g("4...4... .3.3.3.3 ..2...2."),
    "swirl": _g(".444. 4...3 4.43. .3... ..32."), "line": _g("433332"), "dash": _g("43"), "tall": _g("4. 43 32 32 21"),
    "crisscross": _g("4...4 .3.3. ..2.. .3.3. 2...2"), "tail": _g("43. .32 43."), "cup": _g("44443 43332 .321."),
}

# ---- Vessels: (under, over) grids. The filling goes on `under`, the extras on top of it, `over` last. ---------------

_E = "................"


def _rows(start, rows):
    return [_E] * start + [r.ljust(16, ".")[:16] for r in rows] + [_E] * (16 - start - len(rows))


# 'F' marks where the filling shows; its tone follows the position (light at the top left)
VESSELS = {
    "bowl": (_rows(5, ["....FFFFFFFF....", "..FFFFFFFFFFFF..", ".FFFFFFFFFFFFFF.", ".FFFFFFFFFFFFFF."]),
             _rows(9, [".33333333333322.", ".33333333333322.", "..333333333322..", "..233333333221..", "...2222222211...", ".....111111....."])),
    "deep": (_rows(4, ["....FFFFFFFF....", "..FFFFFFFFFFFF..", "..FFFFFFFFFFFF..", "..FFFFFFFFFFFF.."]),
             _rows(8, ["..444444444443..", ".44333333333322.", ".43333333333322.", "..333333333322..", "...3333333322...", "....22222221....",
                       ".....222211....."])),
    "plate": (_rows(10, ["...FFFFFFFFFF..."]),
              _rows(11, [".44..........43.", ".34444444444432.", "..222222222221.."])),
    "board": (_rows(11, [".44444444444443.", ".32333323333232.", ".21222212222121."]), _rows(0, [])),
    "basket": (_rows(7, [".FFFFFFFFFFFFFF.", ".FFFFFFFFFFFFFF."]),
               _rows(9, [".44444444444433.", ".31313131313121.", ".43434343434322.", ".31313131313121.", "..222222222211.."])),
    "box": (_rows(3, [".44444444444443.", ".4FFFFFFFFFFFF2.", ".4FFFFFFFFFFFF2.", ".4FFFFFFFFFFFF2.", ".4FFFFFFFFFFFF2.", ".4FFFFFFFFFFFF2.",
                      ".4FFFFFFFFFFFF2.", ".4FFFFFFFFFFFF2.", ".33333333333322.", ".22222222222211."]), _rows(0, [])),
    "tray": (_rows(8, ["..FFFFFFFFFFFF.."]),
             _rows(9, [".43434343434343.", "..343434343432..", "..343434343432..", "...3434343432...", "...2323232321..."])),
    "pan": (_rows(7, ["..FFFFFFFFFF....", ".FFFFFFFFFFFF...", ".FFFFFFFFFFFF..."]),
            _rows(9, ["4............444", "4444444444444332", ".33333333333....", "..222222222....."])),
    "none": (_rows(0, []), _rows(0, [])),
}

# ---- Hand drawn shapes: digits = slot a, qwer = slot b, asdf = slot c, zxcv = slot d --------------------------------

SHAPES = {}


def shape(name, start, rows):
    SHAPES[name] = _rows(start, rows.split())


# breads
shape("boule", 3, """.....444443..... ...44433333322.. ..4443333333322. .44333333333332. .43333333333322. .33333333333221. .23333333322221.
                     ..222222222221.. ...1111111111...""")
shape("batard", 4, """....44444443.... ..444333333332.. .44333333333322. 4433333333333221 4333333333332221 .23333333332221. ..222222222211..""")
shape("long", 1, """............443. ..........444332 .........4433332 ........44333322 .......44333322. ......44333322.. .....44333322...
                    ....44333322.... ...44333322..... ..44333322...... .44333322....... .4333322........ .333322......... ..222...........""")
shape("tin", 3, """...444444443.... ..44433333333... .4433333333333.. .433333333333322 ..qqqqqqqqqq2221 ..qrrrrrrrrq2221 ..qrrrrrrrrq221.
                   ..qqqqqqqqqq21.. ...22222222221..""")
shape("round", 4, """....44444443.... ..444333333332.. .44333333333332. .43333333333322. .23333333333221. ..222222222221.. ....11111111....""")
shape("flatbread", 4, """.....4444443.... ...44433333332.. .443333333333332 4433333333333322 .433333333333322 ..3333333333322. ....22222222211.
                         ......1111......""")
shape("naan", 3, """.........44443.. ......444433332. ....443333333332 ..44333333333322 .433333333333322 4333333333333221 .33333333332221.
                    ..222222222211.. ....1111111.....""")
shape("square", 4, """..444444444443.. .44333333333332. .43333333333332. .43333333333332. .33333333333322. .qqqqqqqqqqqqqq. .wwwwwwwwwwwqqq.
                      ..qqqqqqqqqqqq..""")
shape("cresc", 4, """......4444...... ....44333344.... ...4333222333... ..433322.222333. .4332.......2332 .332.........232 .22...........22 ..1...........1.""")
shape("ringbread", 3, """.....444443..... ...44433333322.. ..4433333333332. .443332....23332 .43332......2332 .33333......3322 .23333322223322.
                         ..222333333222.. ....22222222....""")
shape("twist", 2, """..444......443.. .43333....43332. 433.333..433.332 43...333433...32 43....3333....32 .33..333333..32. ..33334..33332..
                     ...4332..2332... ..432......232.. ..22........22..""")
shape("bun", 4, """.....444443..... ...4443333333... ..443333333333.. .44333333333322. .43333333333322. .33333333333221. ..qqqqqqqqqqqq.. ...222222222....""")
shape("bao", 3, """......4443...... .....432342..... ...44332333422.. ..4443332333322. .444333333333322 .443333333333322 .433333333333221 ..2233333332221.
                   ...qqqqqqqqqqq..""")
shape("roll", 3, """.....444443..... ...4433333333... ..433222222333.. .4332333333233.. .4323322223323.. .3323323323323.. .3323332333323.. .3332333333233..
                    ..33322222233... ....333333......""")
# pies, tarts, pizza
shape("pie", 4, """.....444443..... ...44qqqqqq32... ..4qqqqqqqqqq3.. .4qqqqqqqqqqqq2. .4qqqqqqqqqqqq2. .33qqqqqqqqqq22. .33333333333222. ..qqqqqqqqqqqq..
                   ...2222222221...""")
shape("lattice", 4, """.....444443..... ...443qq3qq32... ..4qq3qq3qq3q3.. .4333333333333q. .4qq3qq3qq3qq32. .43333333333332. .3qq3qq3qq3qq22. ..333333333322..
                       ...2222222221...""")
shape("domepie", 2, """......4444...... ....44333333.... ...4433q33q33... ..4333333333332. .433q333333q3332 .433333qq3333322 4444444444444332 .33333333333322.
                       ..qqqqqqqqqqqq.. ...222222222....""")
shape("tart", 5, """...4.4.4.4.4.... .444444444444443 .43qqqqqqqqqq32. .3qqqqqqqqqqqq2. .4343434343432.. ..333333333322.. ...222222222.... """)
shape("wedgepie", 3, """............44.. .........443332. ......444qqq3332 ...444qqqqqqqq32 .44qqqqqqqqqqq32 .4qqqqqqqqqqqq32 .asasasasasasa32 .aaaaaaaaaaaaa32
                        .333333333333322 ..2222222222221.""")
shape("strudel", 3, """..........4443.. ........44333332 ......4433233332 ....443323333232 ..44332333323322 .443233332333221 .4233332333222.. .qw3323322....... .qqw33222.......
                       ..22222.........""")
shape("turnover", 3, """..............4. ............443. .........443332. .......4433q332. .....4433q3q332. ...443333q33332. .4433q3q3333332. 433333q33333332.
                        .22222222222221.""")
shape("halfmoon", 4, """......44443..... ...4443333332... ..433333333333.. .43333333333332. 4333333333333322 4343434343434321 .2.2.2.2.2.2.2..""")
shape("pizza", 1, """.....444443..... ...443qqqqq32... ..43qqqqqqqq32.. .43qqqqqqqqqq32. .4qqqqqqqqqqqq2. 43qqqqqqqqqqqq32 4qqqqqqqqqqqqqq2 4qqqqqqqqqqqqqq2
                     33qqqqqqqqqqqq32 .3qqqqqqqqqqqq2. .33qqqqqqqqqq22. ..33qqqqqqqq22.. ...333qqqq322... .....222222.....""")
shape("quarter", 2, """.444444444443... 4433333333333322 qqqqqqqqqqqqqqqq .qqqqqqqqqqqqq.. ..qqqqqqqqqqq... ...qqqqqqqqq.... ....qqqqqqq..... .....qqqqq......
                       ......qqq....... .......q........""")
# sandwiches, burgers, wraps
shape("burger", 2, """.....444443..... ...44433333322.. ..4433333333332. .43333333333322. .ssssssssssssss. .qwqwqwqwqwqwq.. .zzzzzzzzzzzzzz. .zzzzzzzzzzzzz..
                      .333333333333322 ..222222222222..""")
shape("tallburger", 1, """.....444443..... ...44433333322.. ..4433333333332. .43333333333322. .zzzzzzzzzzzzzz. ..ssssssssssss.. .zzzzzzzzzzzzzz. .qwqwqwqwqwqwq..
                          .3333333333332.. .zzzzzzzzzzzzzz. .333333333333322 ..222222222222..""")
shape("sandwich", 3, """.............44. ..........44433. .......4443333q. ....4443333qqqq. .4443333qqqqaaa. 43333qqqqaaaqqq. qqqqqaaaqqq3332. aaaaqqq3333222..
                        qqq3333222...... 33222...........""")
shape("stack", 2, """.......44....... .......ww....... ...4444ww443.... .444333333333... .qqqqqqqqqqqqq.. .aaaaaaaaaaaaa.. .333333333333... .zzzzzzzzzzzzz..
                     .sssssssssssss.. .333333333333... .222222222222...""")
shape("toastie", 3, """.444444444443... 4433333333333... 4333233323333... 4333323332333... 4333233323333... qqqqqqqqqqqqq... .qrqqqqqrqqq.... 3333333333333...
                       .q22222222222... .q..............""")
shape("sub", 4, """.........444443. .....4444333332. ..444333333333.. .4qsqaqsqaqsq32. .qaqsqaqsqaqs32. .333333333333322 ..3333333222221. ...222222.......""")
shape("hotdog", 4, """...........ww... ......wwwwwqqw.. ..44wqqqqqqqqq.. .43qqqqqqqqwwq3. .433wwwwwww3332. ..33333333333322 ...333333332221. ....222222......""")
shape("taco", 4, """....asasas...... ..aqsaqqsasq.... .qqsqaqsqaqsq... .444444444443... 4433333333333... 4333333333333... .33333333333.... ..222222222.....""")
shape("wrap", 2, """.........qsaqs.. ........aqsqaqs. ......44qaqsqaq. ....443333qaqs.. ...4333333333... ..4333333333.... .4333333333..... .zzzzzz33....... .zzzzzzz2.......
                    ..zzzzz2........ ...zz2..........""")
shape("folded", 4, """......44443..... ...4443333332... ..433333333333.. .43333333333332. 4333333333333322 qqqqqqqqqqqqqqqq 2222222222222221""")
# skewers and meats
shape("katsu", 3, """........44...... .....44.4332.... ..44.4332qrr32.. .4332qrr32qrr32. .qrr32qrr32qrr32 .3qrr32qrr32332. ..3qrr32q332.... ...3q332.22..... ....22.........""")
shape("samosas", 3, """....44.......... ...4333......... ...43333....44.. ..433333...4333. ..4323333..43332 .433323334333332 .433332343323332 2222222222222222""")
shape("skewer", 0, """..............44 .............43. ............43.. ...........43... ..........43.... .........43..... ........43...... .......43....... ......43........
                      .....43......... ....43.......... ...43........... ..43............ .43............. 43..............""")
shape("twosticks", 2, """............4... ...........4...4 ..........4...4. .........4...4.. ........4...4... .......4...4.... ......4...4..... .....4...4......
                         ....4...4....... ...4...4........ ..4...4......... ......4.........""")
shape("rashers", 3, """..........4433.. .......443qq332. ....443qq33qq32. .443qq33qq33q... 43q33qq33q...... 3qqq3....4433... .......443qq332. ....443qq33qq32.
                       .443qq33qq33q... .3q33qq33.......""")
shape("jerky", 2, """.........4432... ........43323... .......432332.43 ......43323.4332 .....43233.43232 ....43323.43323. ...43233.43233.. ..43323.43323... .43233.43233....
                     .4332..4332..... ..22....22......""")
shape("disc", 4, """....44444443.... ..443333333332.. .43333333333332. .33333333333322. .22333333333221. ..222222222221.. ....11111111....""")
shape("slices", 3, """......44444..... .....4qqqqq3.... ..444qqqqqq3.... .4qqq3qqqqq3.... 4qqqqq3qqq344... 4qqqqq3333qqq3.. 4qqqqq3.4qqqqq3. .3qqq32.4qqqqq3.
                      ..333...4qqqqq2. .........33322..""")
shape("joint", 3, """....444443...... ..4443333333.... .443333333333... 4433333333qqq3.. 433333333qrrrq3. 433333333qrwrq3. .33333333qrrrq2. ..2233333qqqq2.. ....222222221...""")
shape("tied", 3, """....4q4443q..... ..44q333q333q... .443q333q333q33. 4433q333q333qaa. 4333q333q333aqqa 4333q333q333aqqa .333q333q333qaa. ..22q222q222q2..""")
shape("bird", 3, """.....44443...... ...443333333.... ..4433333333..ww .443333333333ww. 4433333333333w.. 4333333332333... 4333333323332... .33322223332.... ..2233333322ww..
                    ....222222...ww.""")
shape("leg", 2, """....4444........ ..44433333...... .443333333...... .4333333333..... .3333333332..... ..33333332...... ...233332qq..... .....222..qq.... ...........qqww.
                   ............wwww ............ww..""")
shape("chops", 2, """..ww...ww...ww.. ...qq...qq...qq. ...qq...qq...qq. ..443..443..443. .43333433334333. 4333333333333332 4333233332333322 .33323333233322. ..222222222221..""")
shape("steak", 3, """.....44444...... ...444qqqq33.... .444qqqqqqq33... .4qqqqwqqqqq33.. 44qqqqqwwqqqq33. 43qqqqqqqwqqq32. 333qqqqqqqqq332. .2333333333322.. ...22222222.....""")
shape("fillet", 4, """.....4444443.... ..44433333333... .4333433343333.. 4333433343333332 .33343334333322. ..2223333333221. ......22222.....""")
shape("cutlets", 3, """....4444........ ..44333344...... .43433343344.... 4333334333334... 434333333343344. .333333343333332 .2233333333333322 ...2222233333322 ........22222...""")
shape("strips", 3, """..444......444.. .43332....43332. .4q332..44q3332. .43q32.4q33q332. ..33q324333q32.. ...3332433332... ..443324333244.. .433q3243q33332. .33332..3333322. ..222....22222..""")

SLOTS = {"a": "1234", "b": "qwer", "c": "asdf", "d": "zxcv"}
_SLOT_OF = {ch: (i, tone + 1) for i, chars in enumerate(SLOTS.values()) for tone, ch in enumerate(chars)}


def render(template, materials="", extras=""):
    """The icon as a 16x16 RGBA image."""
    mats = materials.split()
    ramps = {}

    def tones(name):
        if name not in ramps:
            ramps[name] = ramp(MATERIALS[name])
        return ramps[name]

    pixels = {}

    def grid(rows, names, x0=0, y0=0):
        for y, row in enumerate(rows):
            for x, ch in enumerate(row[:16]):
                if ch == ".":
                    continue
                slot, tone = _SLOT_OF[ch]
                if 0 <= x + x0 < 16 and 0 <= y + y0 < 16:
                    pixels[(x + x0, y + y0)] = (names[min(slot, len(names) - 1)], tone)

    vessel = None
    if template in SHAPES:
        grid(SHAPES[template], mats)
    else:
        # a vessel's name may carry its material: bowl:china
        kind, _, wall = template.partition(":")
        vessel = VESSELS[kind]
        wall = wall or {"bowl": "wood", "deep": "lacquer", "plate": "china", "board": "wood", "basket": "bamboo",
                        "box": "redlacquer", "tray": "redpaper", "pan": "iron", "none": "wood"}[kind]
        fill = mats[0] if mats and mats[0] != "-" else None
        for y, row in enumerate(vessel[0]):
            for x, ch in enumerate(row):
                if ch == "F" and fill:
                    pixels[(x, y)] = (fill, 4 if x + y * 2 <= 16 and (x + y) % 5 == 0 else 1 if x >= 12 else 3 if x < 8 else 2)
                elif ch in _SLOT_OF:
                    pixels[(x, y)] = (wall, _SLOT_OF[ch][1])
    for piece in extras.split():
        name, _, rest = piece.partition(":")
        mat, _, at = rest.partition("@")
        x, y = (int(v) for v in at.split(","))
        grid(STAMPS[name], [mat], x, y)
    if vessel:
        kind, _, wall = template.partition(":")
        wall = wall or {"bowl": "wood", "deep": "lacquer", "plate": "china", "basket": "bamboo", "tray": "redpaper", "pan": "iron"}.get(kind, "wood")
        grid(vessel[1], [wall])

    image = Image.new("RGBA", (16, 16), (0, 0, 0, 0))
    for (x, y), (mat, tone) in pixels.items():
        image.putpixel((x, y), tones(mat)[tone] + (255,))
    for y in range(16):
        for x in range(16):
            if (x, y) in pixels:
                continue
            near = [tones(pixels[p][0])[0] for p in ((x, y - 1), (x - 1, y), (x + 1, y), (x, y + 1)) if p in pixels]
            if near:
                image.putpixel((x, y), min(near, key=sum) + (255,))
    return image

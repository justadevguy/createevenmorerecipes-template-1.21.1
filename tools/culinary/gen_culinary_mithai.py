#!/usr/bin/env python3
"""Gulab jamun (culinary/mithai): the Syrup Vat, the serving bowl, Gulab Syrup, khoa, the jamuns, the murabbas and the baba
(needs Pillow; a rerun leaves git status clean).

Usage (repo root): python3 tools/culinary/gen_culinary_mithai.py   (then gen_culinary_core.py, gen_culinary_twins.py and
tools/fluids/gen_fluid_textures.py)

Writes:
- textures/block/culinary/{syrup_vat_{front,side,top},jamun_bowl_{clay,syrup,jamun,kala,}}.png, textures/item/culinary/<id>.png
- the Syrup Vat's models / blockstate / loot table, the bowl's models (fill 0-4) / blockstate / loot table
- recipe/{mixing,frying,syrup_soaking,dish_plating}/culinary/, recipe/crafting/culinary/{syrup_vat,gulab_jamun_bowl}
- tags: item/gulab_jamuns, fluid/viscous and item/fluid_expansion_buckets (appended), mineable/pickaxe (appended)
- lang: names, tooltips, JEI title and info pages
The table is culinary_mithai_table.py. Times are ticks at 16 RPM (soaking 200, frying 100), copied into the lang text below.
"""

import sys
from pathlib import Path

sys.path.insert(0, str(Path(__file__).resolve().parent))
from culinary_common import ASSETS, DATA, MOD, MODID_DATA, append_tag, asset, mod, write_json, write_lang  # noqa: E402
from culinary_mithai_table import MITHAI_DISHES, MITHAI_FLUIDS, MITHAI_INGREDIENTS, MITHAI_STATIONS  # noqa: E402
from culinary_table import title  # noqa: E402
from gen_culinary_kitchen import RECIPES, ing, out, processing, shaped, station_model, water  # noqa: E402
from workshop_common import box, save_texture  # noqa: E402
from PIL import Image  # noqa: E402

JAMUNS = ["gulab_jamun", "kala_jamun", "stuffed_gulab_jamun"]


# ---- Textures ------------------------------------------------------------------------------------------------------

def shade(c, f):
    return tuple(max(0, min(255, int(v * f))) for v in c)


def image():
    return Image.new("RGBA", (16, 16), (0, 0, 0, 0))


def rect(img, x0, y0, x1, y1, c):
    for y in range(y0, y1 + 1):
        for x in range(x0, x1 + 1):
            img.putpixel((x, y), tuple(c) + (255,))


def ball(img, cx, cy, r, c):
    for y in range(16):
        for x in range(16):
            d = ((x - cx) ** 2 + (y - cy) ** 2) ** 0.5
            if d <= r:
                lit = 1.25 if (x - cx) + (y - cy) < -r * 0.7 else 0.82 if (x - cx) + (y - cy) > r * 0.7 else 1.0
                img.putpixel((x, y), shade(c, lit) + (255,))
            elif d <= r + 0.8:
                img.putpixel((x, y), shade(c, 0.5) + (255,))


def item_art(shape, cols):
    base, accent = cols
    img = image()
    if shape == "ball":
        ball(img, 7.5, 8.5, 4.6, base)
        for p in ((6, 10), (9, 7), (10, 10)):
            img.putpixel(p, accent + (255,))
    elif shape in ("jamun", "stuffed", "sundae", "cake"):
        rect(img, 2, 11, 13, 12, (206, 214, 224))
        rect(img, 4, 13, 11, 13, (158, 168, 182))
        if shape == "sundae":
            ball(img, 7.5, 6, 3.6, base)
            ball(img, 4.5, 9, 2.4, accent)
            ball(img, 10.5, 9, 2.4, accent)
        elif shape == "cake":
            rect(img, 4, 6, 11, 10, base)
            rect(img, 4, 5, 11, 5, accent)
            rect(img, 3, 10, 12, 10, accent)
        else:
            rect(img, 3, 10, 12, 10, (232, 150, 60))
            ball(img, 5, 8, 2.8, base)
            ball(img, 10.5, 8, 2.8, base)
            if shape == "stuffed":
                for p in ((5, 6), (10, 6), (6, 7), (11, 7)):
                    img.putpixel(p, accent + (255,))
    elif shape in ("jar", "bottle"):
        rect(img, 6, 2, 9, 3, (150, 108, 66) if shape == "jar" else (182, 190, 200))
        x0, x1, y0 = (4, 11, 5) if shape == "jar" else (5, 10, 7)
        if shape == "bottle":
            rect(img, 6, 4, 9, 6, (196, 214, 224))
        rect(img, x0, y0 - 1, x1, 13, (196, 214, 224))
        rect(img, x0 + 1, y0 + 1, x1 - 1, 12, base)
        rect(img, x0 + 2, y0 + 2, x0 + 2, 11, accent)
    else:  # lump
        ball(img, 7.5, 9, 5, base)
        for p in ((6, 8), (9, 10), (10, 7), (5, 11)):
            img.putpixel(p, accent + (255,))
    return img


def flat(c, seed):
    img = image()
    for y in range(16):
        for x in range(16):
            img.putpixel((x, y), shade(c, 0.93 + 0.07 * ((x * 7 + y * 13 + seed) % 3)) + (255,))
    return img


def vat_texture(face):
    copper = (188, 108, 76)
    img = flat(copper, 1)
    rect(img, 0, 0, 15, 1, shade(copper, 1.3))
    rect(img, 0, 14, 15, 15, shade(copper, 0.6))
    if face == "top":
        rect(img, 2, 2, 13, 13, (232, 146, 74))
        for cx, cy in ((5, 6), (10, 5), (8, 10)):
            ball(img, cx, cy, 1.6, (150, 74, 30))
    else:
        for x in (2, 13):
            for y in (3, 7, 11):
                img.putpixel((x, y), (250, 196, 132, 255))
        if face == "front":
            rect(img, 4, 4, 11, 11, (90, 52, 40))
            rect(img, 5, 7, 10, 10, (232, 146, 74))
            ball(img, 7.5, 8.5, 1.4, (150, 74, 30))
    return img


BOWL_TEX = {"clay": (176, 96, 66), "syrup": (232, 150, 60), "jamun": (168, 82, 32)}


def textures():
    for face in ("front", "side", "top"):
        save_texture("block/culinary/syrup_vat_" + face, vat_texture(face))
    for i, (name, c) in enumerate(BOWL_TEX.items()):
        save_texture("block/culinary/jamun_bowl_" + name, flat(c, i))
    for d in MITHAI_DISHES:
        save_texture("item/culinary/" + d[0], item_art(d[3], d[4]))
    for ident, shape, cols, _ in MITHAI_INGREDIENTS:
        save_texture("item/culinary/" + ident, item_art(shape, cols))


# ---- Models --------------------------------------------------------------------------------------------------------

def faces(front="#front", side="#side", top="#top"):
    return {"north": front, "east": side, "south": side, "west": side, "up": top, "down": side}


def one(tex):
    return faces(tex, tex, tex)


def bowl_elements(fill):
    elements = [box([4, 0, 4], [12, 1, 12], one("#clay"), name="foot"),
                box([3, 1, 3], [13, 2, 13], one("#clay"), name="base")]
    for x0, z0, x1, z1 in ((3, 3, 13, 4), (3, 12, 13, 13), (3, 4, 4, 12), (12, 4, 13, 12)):
        elements.append(box([x0, 2, z0], [x1, 5, z1], one("#clay"), name="wall"))
    if fill:
        elements.append(box([4, 2, 4], [12, 3, 12], one("#syrup"), name="syrup"))
    for x, z in [(4.5, 4.5), (8.5, 8.5), (8.5, 4.5), (4.5, 8.5)][:fill]:
        elements.append(box([x, 2.5, z], [x + 3, 5.5, z + 3], one("#jamun"), name="jamun"))
    return elements


def models():
    vat = [box([1, 3, 1], [15, 5, 15], faces(), name="base"),
           box([0, 5, 0], [16, 13, 16], faces(), name="vat"),
           box([6, 13, 6], [10, 14, 10], faces("#side", "#side", "#side"), name="hub"),
           box([7, 14, 7], [9, 16, 9], faces("#side", "#side", "#side"), name="paddle")]
    station_model("syrup_vat", vat)
    tex = {k: mod("block/culinary/jamun_bowl_" + k) for k in BOWL_TEX}
    tex["particle"] = tex["clay"]
    for fill in range(5):
        asset("models/block/gulab_jamun_bowl/fill%d.json" % fill,
              {"parent": "minecraft:block/block", "textures": tex, "elements": bowl_elements(fill)})
    asset("blockstates/gulab_jamun_bowl.json", {"variants": {"fill=%d" % f: {"model": mod("block/gulab_jamun_bowl/fill%d" % f)}
                                                            for f in range(5)}})
    asset("models/item/gulab_jamun_bowl.json", {"parent": mod("block/gulab_jamun_bowl/fill0")})
    write_json(MODID_DATA / "loot_table/blocks/gulab_jamun_bowl.json", {
        "type": "minecraft:block",
        "pools": [{"rolls": 1.0, "bonus_rolls": 0.0, "entries": [{"type": "minecraft:item", "name": mod("gulab_jamun_bowl")}],
                   "conditions": [{"condition": "minecraft:survives_explosion"}]}],
        "random_sequence": mod("blocks/gulab_jamun_bowl")})
    for ident in [d[0] for d in MITHAI_DISHES] + [i[0] for i in MITHAI_INGREDIENTS]:
        asset("models/item/%s.json" % ident, {"parent": "minecraft:item/generated", "textures": {"layer0": mod("item/culinary/" + ident)}})


# ---- Recipes -------------------------------------------------------------------------------------------------------

def fluid(ident, amount):
    return {"type": "neoforge:single", "fluid": ident if ":" in ident else mod(ident), "amount": amount}


def mixing(name, ingredients, fluids, results, heated):
    recipe = {"type": "create:mixing"}
    if heated:
        recipe["heat_requirement"] = "heated"
    recipe["ingredients"] = [ing(i) for i in ingredients] + fluids
    recipe["results"] = results
    write_json(RECIPES / ("mixing/culinary/%s.json" % name), recipe)


def recipes():
    mixing("khoa", [], [fluid("minecraft:milk", 500)], [out("khoa")], True)
    mixing("jamun_dough", ["khoa", "c:wheat_flour"], [], [out("jamun_dough", 4)], False)
    mixing("stuffed_jamun_dough", ["jamun_dough", "cardamom", "m:sugar"], [], [out("stuffed_jamun_dough")], False)
    mixing("rose_water", ["m:rose_bush", "m:glass_bottle"], [water(250)], [out("rose_water")], True)
    mixing("gulab_syrup", ["rose_water", "cardamom"], [fluid("sugar_syrup", 500)],
           [{"amount": 500, "id": mod("gulab_syrup")}, out("m:glass_bottle")], True)

    oil = fluid("plant_oil", 50)
    for name, source, result in (("fried_jamun", "jamun_dough", "fried_jamun"),
                                 ("dark_fried_jamun", "fried_jamun", "dark_fried_jamun"),
                                 ("stuffed_fried_jamun", "stuffed_jamun_dough", "stuffed_fried_jamun")):
        processing("frying", name, [source], [result], 100, heat="heated", fluid=oil)

    for name, source, syrup, mb in (("gulab_jamun", "fried_jamun", "gulab_syrup", 100),
                                    ("kala_jamun", "dark_fried_jamun", "gulab_syrup", 100),
                                    ("stuffed_gulab_jamun", "stuffed_fried_jamun", "gulab_syrup", 100),
                                    ("syrup_baba", "rich_dough", "sugar_syrup", 250),
                                    ("apple_murabba", "m:apple", "sugar_syrup", 250),
                                    ("carrot_murabba", "m:carrot", "sugar_syrup", 250)):
        processing("syrup_soaking", name, [source], [name], 200, heat="heated", fluid=fluid(syrup, mb))

    processing("dish_plating", "jamun_sundae", ["dinner_plate", "gulab_jamun", "gulab_jamun", "vanilla_ice_cream"],
               [("jamun_sundae", 1)], 60)

    shaped("syrup_vat", ["C C", "CTC", "AMA"],
           {"C": "m:copper_ingot", "T": "c:fluid_tank", "A": "c:andesite_casing", "M": "andesite_mechanism"}, "syrup_vat")
    shaped("gulab_jamun_bowl", ["T T", " T "], {"T": "m:terracotta"}, "gulab_jamun_bowl")


# ---- Tags and lang -------------------------------------------------------------------------------------------------

def tags():
    write_json(MODID_DATA / "tags/item/gulab_jamuns.json", {"values": [mod(j) for j in JAMUNS]})
    append_tag(DATA / "minecraft/tags/block/mineable/pickaxe.json", [mod(s[0]) for s in MITHAI_STATIONS])
    for f in MITHAI_FLUIDS:
        append_tag(MODID_DATA / "tags/fluid/viscous.json", [mod(f[0]), mod("flowing_" + f[0])])
        append_tag(MODID_DATA / "tags/item/fluid_expansion_buckets.json", [mod(f[0] + "_bucket")])


def lang():
    L = {}
    for d in MITHAI_DISHES:
        L["item.%s.%s" % (MOD, d[0])] = title(d[0])
    for ident, _, _, how in MITHAI_INGREDIENTS:
        L["item.%s.%s" % (MOD, ident)] = title(ident)
        L["item.%s.%s.tooltip.summary" % (MOD, ident)] = "A kitchen ingredient. " + how
    for f in MITHAI_FLUIDS:
        for prefix in ("fluid_type", "fluid"):
            L["%s.%s.%s" % (prefix, MOD, f[0])] = f[6]
        L["item.%s.%s_bucket" % (MOD, f[0])] = f[6] + " Bucket"
        L["createevenmorerecipes.info.fluids." + f[0]] = "%s. Made by: %s. Used by: %s." % (f[6], f[7], f[8])

    def tooltip(key, summary, c1, b1, c2, b2):
        L[key + ".tooltip.summary"] = summary
        L[key + ".tooltip.condition1"], L[key + ".tooltip.behaviour1"] = c1, b1
        L[key + ".tooltip.condition2"], L[key + ".tooltip.behaviour2"] = c2, b2

    L["block.%s.syrup_vat" % MOD] = "Syrup Vat"
    tooltip("block.%s.syrup_vat" % MOD, "A copper vat that _soaks_ fried jamun, sponge and fruit in warm syrup.",
            "When it soaks", "It needs _heat_ like the Brick Oven. Jamun take 100 mB of Gulab Syrup, the others 250 mB of Sugar "
                             "Syrup. At 16 RPM a batch takes 10 seconds.",
            "When it is fed", "Pipes fill the 2000 mB syrup tank; funnels and arms feed the 3 slots and take the 3 outputs.")
    L["block.%s.gulab_jamun_bowl" % MOD] = "Gulab Jamun Bowl"
    tooltip("block.%s.gulab_jamun_bowl" % MOD, "A serving bowl for up to _four jamuns_ of any kind.",
            "When used", "Right click with a jamun to add it; with an empty hand to eat one, which also gives _Sugar Rush_.",
            "When sneaking", "An empty hand takes one out. Hoppers and pipes work too, and a comparator reads how full it is.")
    L["createevenmorerecipes.recipe.syrup_soaking"] = "Syrup Soaking"
    info = "createevenmorerecipes.info.culinary."
    L[info + "syrup_vat"] = ("Soaks food in syrup from its tank. It needs heat from a Blaze Burner or Brazier at its back or above "
                             "it. Gulab Jamun, Kala Jamun and Stuffed Gulab Jamun take 100 mB of Gulab Syrup; Syrup Baba (from "
                             "Rich Dough), Apple Murabba and Carrot Murabba take 250 mB of Sugar Syrup.")
    L[info + "gulab_jamun_bowl"] = ("Holds up to four jamuns. Eating one from the bowl (only when hungry) also gives Sugar Rush "
                                    "for 20 seconds.")
    L[info + "mithai"] = ("Gulab jamun: reduce 500 mB of Milk to Khoa in a heated Mixer, mix it with Wheat Flour into 4 Jamun "
                          "Dough, deep fry it, then soak it in Gulab Syrup in a Syrup Vat. Fry it twice for Kala Jamun. Rose "
                          "Water comes from a Rose Bush, Cardamom from a Cardamom Bush.")
    write_lang(L)


def main():
    textures()
    models()
    recipes()
    tags()
    lang()
    print("Mithai: %d dishes, %d ingredients" % (len(MITHAI_DISHES), len(MITHAI_INGREDIENTS)))


if __name__ == "__main__":
    main()

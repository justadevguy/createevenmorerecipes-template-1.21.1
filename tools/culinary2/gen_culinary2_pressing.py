#!/usr/bin/env python3
"""Culinary II chat 2, Pressing and culturing: the Cold Press and the Culturing Crock, the pressed fluids (oils, juices, soy milk) with their
bottles, the 30 dishes and 11 ingredients of the chat (assets, lang, recipes on the new and the existing stations), the dried fruit line
and the Mixer sauces. Never hand-edit what it writes. Needs Pillow; a rerun leaves git status clean.

Usage (repo root): python3 tools/culinary2/gen_culinary2_pressing.py   (then gen_culinary_core.py and gen_culinary_kitchen.py for the
shared tags `culinary_foods` / `culinary_ingredients`, which read this update's rows through `culinary_table.py`)

Writes:
- textures/block/culinary/<machine>_{front,side,top}.png, textures/item/culinary/<food, ingredient, bottle>.png
- models/block/<machine>/{block,shaft,item}.json, models/item/*, blockstates/<machine>.json, loot_table/blocks/<machine>.json
- recipe/{cold_pressing,culturing}/culinary2/ (the machines' own types) and, on existing stations, recipe/{confectionery,
  ice_cream_churning,pickling,canning,baking,frying,dish_plating}/culinary2/, recipe/drying/culinary2/, recipe/mixing/culinary2/,
  recipe/filling/culinary2/ (the bottles), recipe/crafting/culinary/<machine>
- tags: mineable/pickaxe (appended), the fluid tags drinks / viscous and the bucket item tag (appended)
- lang: the machines, tooltips, JEI titles and info pages, the foods and ingredients, the fluids, buckets and bottles
- culinary2/pressing/PressFluids.java (generated: the fluid definitions and the bottled drinks of `culinary2_table.PRESS_DRINKS`)
The Java mirrors: culinary2/pressing/Pressing.java (+ the last two rows of culinary/kitchen/Station.java), culinary2/orchard/OrchardFoods.java.
Numbers copied by hand into lang and the guide: cold pressing 120 ticks (3 fruit or soybeans, 3 olives, 3 toasted sesame -> 250 mB),
culturing 300 ticks, drying 1 for 1, the other stations as their guides.
"""

import json
import sys
from pathlib import Path

HERE = Path(__file__).resolve().parent
sys.path.insert(0, str(HERE))
sys.path.insert(0, str(HERE.parent / "culinary"))
sys.path.insert(0, str(HERE.parent / "workshop"))
sys.path.insert(0, str(HERE.parent / "fluids2"))
from culinary_common import DATA, MOD, MODID_DATA, ROOT, append_tag, asset, mod, write_json, write_lang  # noqa: E402
from culinary2_table import (FLUIDS2, NAMES2, ORCHARD_DISHES, ORCHARD_INGREDIENTS, PRESS_DRINKS, PRESS_OILS, PRESS_STATIONS,  # noqa: E402
                             press_item)
from culinary_art import blob, draw_dish, draw_ingredient, dots, lighten, line, metal, put, rect, ring, shade  # noqa: E402
from gen_x1b_cellar import drink_texture  # noqa: E402
from culinary_larder_art import draw_larder_dish  # noqa: E402
from gen_culinary_drinks import fluid_in, fluid_out, tint_of  # noqa: E402
from gen_culinary_kitchen import RECIPES, ing, oil, out, shaped, station_model, water  # noqa: E402
from workshop_common import box, save_texture  # noqa: E402

JAVA = ROOT / "src/main/java/com/more_recipes/even_more_recipes/culinary2/pressing/PressFluids.java"
TAGS = DATA / MOD / "tags"
SERVING = 250
LARDER_SHAPES = {"bar", "candy", "lollipop", "cube", "applestick", "truffle", "bears", "scoop", "popsicle", "cupscoop", "wedge", "sausage",
                 "ham", "jarfood", "can"}


def title(ident):
    return NAMES2.get(ident) or ident.replace("_", " ").title()


def processing(kind, name_, ingredients, results, time, heat=None, fluid=None):
    """Create-style processing recipe of one of the kitchen types, written to recipe/<kind>/culinary2/."""
    recipe = {"type": "%s:%s" % (MOD, kind)}
    if heat:
        recipe["heat_requirement"] = heat
    recipe["processing_time"] = time
    recipe["ingredients"] = [ing(i) for i in ingredients] + ([fluid] if fluid else [])
    recipe["results"] = [out(*r) for r in results]
    write_json(RECIPES / ("%s/culinary2/%s.json" % (kind, name_)), recipe)


# ---- Textures ------------------------------------------------------------------------------------------------------------

def machine_textures():
    out_ = {}
    sage, clay = (126, 156, 96), (214, 184, 96)

    # Cold Press: a green-grey frame with a screw press and a spout.
    out_["cold_press_side"] = metal(sage, 81)
    front = metal(sage, 82)
    rect(front, 3, 3, 12, 8, shade(sage, 0.5))
    rect(front, 4, 4, 11, 7, (236, 224, 150))
    dots(front, [(5, 5), (8, 4), (10, 6)], (250, 246, 190))
    rect(front, 6, 10, 9, 11, (60, 62, 66))
    rect(front, 7, 12, 8, 14, (232, 214, 96))
    out_["cold_press_front"] = front
    top = metal(shade(sage, 1.08), 83)
    ring(top, 8, 8, 5.6, 4.4, shade(sage, 0.5), outline=False)
    blob(top, 8, 8, 3.6, 3.6, (74, 76, 82), outline=False, lit=False)
    line(top, 8, 8, 12, 4, (180, 184, 190))
    dots(top, [(4, 4), (11, 11)], (196, 200, 206))
    out_["cold_press_top"] = top

    # Culturing Crock: a glazed yellow crock with a cloth-tied lid.
    out_["culturing_crock_side"] = metal(clay, 91)
    front = metal(clay, 92)
    rect(front, 3, 4, 12, 10, shade(clay, 0.55))
    rect(front, 4, 5, 11, 9, (246, 238, 196))
    dots(front, [(5, 6), (8, 7), (10, 6), (6, 8)], (216, 196, 120))
    rect(front, 5, 12, 10, 13, shade(clay, 0.7))
    out_["culturing_crock_front"] = front
    top = metal(shade(clay, 1.06), 93)
    blob(top, 8, 8, 5.8, 5.8, (240, 232, 204), lit=False)
    ring(top, 8, 8, 5.4, 4.4, shade(clay, 0.6), outline=False)
    blob(top, 8, 8, 1.6, 1.6, shade(clay, 0.7), outline=False, lit=False)
    out_["culturing_crock_top"] = top
    return out_


def dish_art(shape, cols):
    return draw_larder_dish(shape, cols) if shape in LARDER_SHAPES else draw_dish(shape, cols)


def textures():
    for tex, img in machine_textures().items():
        save_texture("block/culinary/" + tex, img)
    for dish in ORCHARD_DISHES:
        save_texture("item/culinary/" + dish[0], dish_art(dish[3], dish[4]))
    for ident, shape, cols, _ in ORCHARD_INGREDIENTS:
        save_texture("item/culinary/" + ident, draw_ingredient(shape, cols))
    for d in PRESS_DRINKS:
        save_texture("item/culinary/" + press_item(d[0]), drink_texture(tint_of(d[2])))


# ---- Models --------------------------------------------------------------------------------------------------------------

def faces(front="#front", side="#side", top="#top"):
    return {"north": front, "east": side, "south": side, "west": side, "up": top, "down": side}


def elements(sid):
    if sid == "cold_press":
        return [box([1, 3, 1], [15, 8, 15], faces(), name="trough"),
                box([2, 8, 2], [14, 10, 14], faces("#side", "#side", "#top"), name="plate"),
                box([6, 10, 6], [10, 16, 10], faces("#side", "#side", "#top"), name="screw"),
                box([5, 4, 0], [11, 6, 1], faces("#front", "#side", "#side"), name="spout")]
    if sid == "culturing_crock":
        return [box([3, 3, 3], [13, 12, 13], faces(), name="crock"),
                box([2, 12, 2], [14, 13, 14], faces("#top", "#side", "#top"), name="rim"),
                box([4, 13, 4], [12, 14, 12], faces("#side", "#side", "#top"), name="cloth"),
                box([7, 14, 7], [9, 16, 9], faces("#side", "#side", "#side"), name="knot"),
                box([1, 6, 6], [3, 9, 10], faces("#side", "#side", "#side"), name="handle_west"),
                box([13, 6, 6], [15, 9, 10], faces("#side", "#side", "#side"), name="handle_east")]
    raise ValueError(sid)


def models():
    for sid, *_ in PRESS_STATIONS:
        station_model(sid, elements(sid))
    idents = [d[0] for d in ORCHARD_DISHES] + [i[0] for i in ORCHARD_INGREDIENTS] + [press_item(d[0]) for d in PRESS_DRINKS]
    for ident in idents:
        asset("models/item/%s.json" % ident, {"parent": "minecraft:item/generated", "textures": {"layer0": mod("item/culinary/" + ident)}})


# ---- Recipes -------------------------------------------------------------------------------------------------------------

def milk(amount):
    return {"type": "neoforge:single", "fluid": "minecraft:milk", "amount": amount}


def fluid_ing(name, amount=SERVING):
    return {"type": "neoforge:single", "fluid": mod(name), "amount": amount}


# Cold Press: name, items (a repeat is a count), fluid in or None, fluid out, extra item result or None, ticks
COLD_PRESS = [
    ("olive_oil", ["olives"] * 3, None, "olive_oil", None, 120),
    ("sesame_oil", ["toasted_sesame"] * 3, None, "sesame_oil", None, 120),
    ("lemon_juice", ["lemon"] * 3, None, "lemon_juice", ("citrus_zest", 1), 120),
    ("orange_juice", ["orange"] * 3, None, "orange_juice", ("citrus_zest", 1), 120),
    ("peach_juice", ["peach"] * 3, None, "peach_juice", None, 120),
    ("soy_milk", ["soybeans"] * 3, water(SERVING), "soy_milk", None, 120),
]

# Culturing Crock: name, items, fluid in or None, results, ticks
CULTURING = [
    ("tofu", ["lemon"], fluid_ing("soy_milk"), [("tofu", 2)], 300),
    ("rice_vinegar", ["rice", "rice", "m:sugar"], water(SERVING), [("rice_vinegar", 2)], 300),
    ("soy_sauce", ["soybeans", "m:wheat", "salt"], water(SERVING), [("soy_sauce", 2)], 300),
    ("miso", ["soybeans", "rice", "salt"], None, [("miso", 2)], 300),
    ("tempeh", ["soybeans", "soybeans", "rice_vinegar"], None, [("tempeh", 2)], 300),
    ("natto", ["soybeans", "soybeans", "salt"], None, [("natto", 2)], 300),
]

# Existing stations: name, ingredients (at most 3 entries; a repeat is a count), results, ticks
KETTLE = [
    ("orange_marmalade", ["orange", "orange", "m:sugar"], [("orange_marmalade", 1)], 120),
    ("peach_jam", ["peach", "peach", "m:sugar"], [("peach_jam", 1)], 120),
    ("lemon_curd", ["lemon", "butter", "m:sugar"], [("lemon_curd", 1)], 120),
    ("candied_citrus", ["citrus_zest", "citrus_zest", "m:sugar"], [("candied_citrus", 3)], 120),
]
CHURN = [  # name, ingredients, fluid, results, ticks
    ("lemon_sorbet", ["lemon", "lemon", "m:sugar"], water(SERVING), [("lemon_sorbet", 2)], 200),
    ("orange_sorbet", ["orange", "orange", "m:sugar"], water(SERVING), [("orange_sorbet", 2)], 200),
    ("peach_ice_cream", ["peach_jam", "m:sugar", "m:egg"], milk(SERVING), [("peach_ice_cream", 2)], 200),
]
CROCK = [
    ("preserved_lemon", ["lemon", "lemon", "salt"], [("preserved_lemon", 2)], 400),
    ("pickled_olives", ["olives", "olives", "salt"], [("pickled_olives", 2)], 400),
    ("pickled_ginger", ["ginger", "ginger", "salt"], [("pickled_ginger", 2)], 400),
]
CANNING = [("canned_peaches", ["empty_can", "peach", "peach"], [("canned_peaches", 1)], 160)]
BAKING = [("olive_pizza", ["pizza_base", "olives", "cheese"], [("olive_pizza", 1)], 200)]
FRYING = [
    ("sweet_potato_fries", ["sweet_potato", "sweet_potato"], [("sweet_potato_fries", 3)], 100),
    ("zucchini_fritters", ["zucchini", "c:wheat_flour"], [("zucchini_fritters", 3)], 100),
    ("fried_tofu", ["tofu", "tofu"], [("fried_tofu", 3)], 100),
]
PLATING = [
    ("tofu_scramble", ["tofu", "spinach", "soy_sauce", "onion"]),
    ("eggplant_parmesan", ["eggplant", "tomato_sauce", "cheese"]),
    ("stuffed_peppers", ["bell_pepper", "cooked_rice", "cheese"]),
    ("greek_salad", ["cucumber", "tomato", "olives", "vinaigrette"]),
    ("lemon_herb_chicken", ["m:cooked_chicken", "preserved_lemon", "rosemary", "thyme"]),
    ("orange_glazed_salmon", ["m:cooked_salmon", "orange_marmalade", "spinach"]),
    ("candied_yams", ["sweet_potato", "butter", "cinnamon_stick"]),
    ("cabbage_rolls", ["cabbage", "cabbage", "cooked_rice", "tomato_sauce"]),
    ("miso_glazed_tofu", ["tofu", "miso", "toasted_sesame"]),
    ("peanut_noodles", ["ramen_noodles", "peanut_butter", "toasted_sesame", "spinach"]),
    ("pesto_pasta", ["pasta", "pesto", "cheese"]),
    ("tempeh_rice_bowl", ["tempeh", "cooked_rice", "soy_sauce", "cabbage"]),
]
DRYING = [  # name, source, result (1 for 1)
    ("raisins", "grapes", "raisins"),
    ("dried_lemon_wheels", "lemon", "dried_citrus_wheels"),
    ("dried_orange_wheels", "orange", "dried_citrus_wheels"),
    ("dried_peaches", "peach", "dried_peaches"),
    ("fruit_leather", "peach_jam", "fruit_leather"),
]
MIXING = [  # name, items, fluid ingredients, results
    ("pesto", ["basil", "basil", "peanuts", "garlic_powder"], [fluid_ing("olive_oil")], [("pesto", 2)]),
    ("vinaigrette", ["rice_vinegar", "salt"], [fluid_ing("olive_oil")], [("vinaigrette", 2)]),
]


def press_recipe(kind, name_, items, fluid_in_, results, time):
    recipe = {"type": "%s:%s" % (MOD, kind), "processing_time": time, "ingredients": [ing(i) for i in items] + ([fluid_in_] if fluid_in_ else []),
              "results": results}
    write_json(RECIPES / ("%s/culinary2/%s.json" % (kind, name_)), recipe)


def recipes():
    for name_, items, fluid, fluid_out_name, extra, time in COLD_PRESS:
        results = ([out(*extra)] if extra else []) + [fluid_out(fluid_out_name)]
        press_recipe("cold_pressing", name_, items, fluid, results, time)
    for name_, items, fluid, results, time in CULTURING:
        press_recipe("culturing", name_, items, fluid, [out(*r) for r in results], time)
    for name_, ings, results, time in KETTLE:
        processing("confectionery", name_, ings, results, time, heat="heated")
    for name_, ings, fluid, results, time in CHURN:
        processing("ice_cream_churning", name_, ings, results, time, fluid=fluid)
    for name_, ings, results, time in CROCK:
        processing("pickling", name_, ings, results, time, fluid=water(SERVING))
    for name_, ings, results, time in CANNING:
        processing("canning", name_, ings, results, time, heat="heated")
    for name_, ings, results, time in BAKING:
        processing("baking", name_, ings, results, time, heat="heated")
    for name_, ings, results, time in FRYING:
        processing("frying", name_, ings, results, time, heat="heated", fluid=oil(50))
    for name_, ings in PLATING:
        processing("dish_plating", name_, ["dinner_plate"] + ings, [(name_, 1)], 60)
    for name_, source, result in DRYING:
        write_json(RECIPES / ("drying/culinary2/%s.json" % name_), {
            "type": "%s:drying" % MOD, "ingredients": [ing(source)], "results": [out(result)]})
    for name_, items, fluids, results in MIXING:
        write_json(RECIPES / ("mixing/culinary2/%s.json" % name_), {
            "type": "create:mixing", "ingredients": [ing(i) for i in items] + fluids, "results": [out(*r) for r in results]})
    for d in PRESS_DRINKS:
        write_json(RECIPES / ("filling/culinary2/%s.json" % press_item(d[0])), {
            "type": "create:filling",
            "ingredients": [{"item": "minecraft:glass_bottle"}, fluid_in(d[0])],
            "results": [{"id": mod(press_item(d[0]))}]})
    shaped("cold_press", ["PKP", "BMB", "PCP"],
           {"P": "#minecraft:planks", "K": "c:mechanical_press", "B": "m:barrel", "M": "andesite_mechanism", "C": "c:andesite_casing"},
           "cold_press")
    shaped("culturing_crock", ["TLT", "TMT", "TCT"],
           {"T": "m:terracotta", "L": "m:brown_mushroom", "M": "andesite_mechanism", "C": "c:andesite_casing"}, "culturing_crock")


# ---- Java ----------------------------------------------------------------------------------------------------------------

def spec(fid, kind, tint, flags):
    return "%s:%s:%s" % (fid, kind, tint) + (":" + flags if flags else "")


def java():
    lines = ["package com.more_recipes.even_more_recipes.culinary2.pressing;", "",
             "import com.more_recipes.even_more_recipes.fluids.ExpansionFluid;",
             "import com.more_recipes.even_more_recipes.fluids.ExpansionFluids;",
             "import com.more_recipes.even_more_recipes.fluids2.drinks.Fluids2Drinks;", "",
             "import net.minecraft.world.effect.MobEffects;", "",
             "/** Culinary II chat 2 pressed fluids and bottled drinks. GENERATED by tools/culinary2/gen_culinary2_pressing.py from culinary2_table.py: do not edit. */",
             "public final class PressFluids {", "    private PressFluids() {}", ""]
    for d in PRESS_DRINKS:
        lines.append('    public static final ExpansionFluid %s = ExpansionFluids.def("%s");' % (d[0].upper(), spec(d[0], d[6], d[2], d[7])))
    for o in PRESS_OILS:
        lines.append('    public static final ExpansionFluid %s = ExpansionFluids.def("%s");' % (o[0].upper(), spec(o[0], o[3], o[2], o[4])))
    lines += ["", "    /** Loading the class registers the fluids. */", "    public static void init() {}", "",
              "    /** Registers the bottled drinks and their fluid table rows (called from {@code Pressing.init}). */",
              "    static void registerDrinks() {"]
    for d in PRESS_DRINKS:
        eff, secs, amp = d[5]
        lines.append('        Fluids2Drinks.register("%s", "%s", false, false, %d, %sf, false, false, Fluids2Drinks.effect(MobEffects.%s, %d, %d));' % (
            d[0], press_item(d[0]), d[3], d[4], eff, secs, amp))
    lines += ["    }", "}", ""]
    JAVA.parent.mkdir(parents=True, exist_ok=True)
    JAVA.write_text("\n".join(lines), encoding="utf-8")


# ---- Tags ----------------------------------------------------------------------------------------------------------------

def both(ids):
    out_ = []
    for i in ids:
        out_ += [mod(i), mod("flowing_" + i)]
    return out_


def tags():
    append_tag(DATA / "minecraft/tags/block/mineable/pickaxe.json", [mod(s[0]) for s in PRESS_STATIONS])
    append_tag(TAGS / "fluid/drinks.json", both([d[0] for d in PRESS_DRINKS]))
    append_tag(TAGS / "fluid/viscous.json", both([f[0] for f in FLUIDS2 if f[3].startswith("V")]))
    append_tag(TAGS / "item/fluid_expansion_buckets.json", [mod(f[0] + "_bucket") for f in FLUIDS2])


# ---- Lang ----------------------------------------------------------------------------------------------------------------

FED = ("When it is fed", "Funnels, belts and arms fill the 3 input slots; pipes fill and empty the tanks.")

STATION_TEXT = {
    "cold_press": (
        "A wooden screw press that _cold presses_ olives, citrus, peaches, sesame and soybeans into oils, juices and soy milk.",
        "When turned", "A shaft from below at 16 RPM finishes a batch in 6 seconds and pours 250 mB into the output tank; no heat is needed. "
                       "Citrus also leaves a piece of zest.",
        "When it is fed", "Funnels, belts and arms fill the 3 input slots and take the zest; pipes fill the 2000 mB input tank (Water, for soy "
                          "milk) and empty the 2000 mB output tank."),
    "culturing_crock": (
        "A glazed crock where soy and rice are cultured into tofu, miso, soy sauce, tempeh, vinegar and natto.",
        "When turned", "A shaft from below at 16 RPM finishes a batch in 15 seconds; no heat is needed. Soy sauce and vinegar use 250 mB of "
                       "Water, tofu 250 mB of Soy Milk.",
        "When it is fed", "Pipes fill the 2000 mB tank; funnels and arms feed the 3 slots and take the 3 outputs."),
}

INFO = {
    "cold_press": "Presses 3 Lemons, Oranges, Peaches or Soybeans (with Water), 3 Olives or 3 Toasted Sesame into 250 mB of juice, soy milk or "
                  "oil; citrus also gives a Citrus Zest. Pipe the fluid out of the output tank, or bottle it with a Spout. A batch takes "
                  "6 seconds.",
    "culturing_crock": "Cultures Soybeans, Rice and Salt into Miso, Natto and Tempeh (with Rice Vinegar), Soy Sauce and Rice Vinegar (with "
                       "250 mB of Water) and Tofu (a Lemon and 250 mB of Soy Milk). A batch takes 15 seconds and gives two portions.",
    "pressed_fluid": "A fluid pressed in a Cold Press. Bottle it with a Spout, drink it from a Beverage Tap, or pipe it into a Mixer "
                     "(Olive Oil makes Pesto and Vinaigrette) or a Culturing Crock (Soy Milk makes Tofu).",
    "culture": "A cultured ingredient or sauce from the Culturing Crock, Cold Press and Mixer; the JEI recipe pages show each one. "
               "Nothing turns a food back into an ingredient.",
}

RECIPE_TITLES = {"cold_pressing": "Cold Pressing", "culturing": "Culturing"}


def lang():
    L = {}
    for sid, sname, *_ in PRESS_STATIONS:
        L["block.%s.%s" % (MOD, sid)] = sname
        summary, c1, b1, c2, b2 = STATION_TEXT[sid]
        k = "block.%s.%s.tooltip." % (MOD, sid)
        L[k + "summary"] = summary
        L[k + "condition1"], L[k + "behaviour1"] = c1, b1
        L[k + "condition2"], L[k + "behaviour2"] = c2, b2
        L["createevenmorerecipes.info.culinary2." + sid] = INFO[sid]
    for dish in ORCHARD_DISHES:
        L["item.%s.%s" % (MOD, dish[0])] = title(dish[0])
    for ident, _, _, how in ORCHARD_INGREDIENTS:
        L["item.%s.%s" % (MOD, ident)] = title(ident)
        L["item.%s.%s.tooltip.summary" % (MOD, ident)] = "A kitchen ingredient. " + how
    for f in FLUIDS2:
        fid, name = f[0], f[6]
        L["fluid_type.%s.%s" % (MOD, fid)] = name
        L["item.%s.%s_bucket" % (MOD, fid)] = name + " Bucket"
        L["%s.info.fluids.%s" % (MOD, fid)] = "%s. Made by: %s. Used by: %s." % (name, f[7], f[8])
    for d in PRESS_DRINKS:
        L["item.%s.%s" % (MOD, press_item(d[0]))] = "Bottle of " + d[1]
    for kind, text in RECIPE_TITLES.items():
        L["createevenmorerecipes.recipe.%s" % kind] = text
    L["createevenmorerecipes.info.culinary2.pressed_fluid"] = INFO["pressed_fluid"]
    L["createevenmorerecipes.info.culinary2.culture"] = INFO["culture"]
    write_lang(L)


def main():
    java()
    textures()
    models()
    recipes()
    tags()
    lang()
    print("Culinary II pressing: %d dishes, %d ingredients, %d machines, %d fluids" % (
        len(ORCHARD_DISHES), len(ORCHARD_INGREDIENTS), len(PRESS_STATIONS), len(FLUIDS2)))


if __name__ == "__main__":
    main()

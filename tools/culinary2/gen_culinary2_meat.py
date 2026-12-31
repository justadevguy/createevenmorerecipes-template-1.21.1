#!/usr/bin/env python3
"""Culinary II chat 3, Meat and Wok: the Butcher's Block, Sausage Stuffer, BBQ Smoker, Wok Station, Soup Pot and Griddle, the Bone Stock fluid,
the 15 ingredients and 29 dishes of the chat (assets, lang, recipes), the three Mixer seasonings. Never hand-edit what it writes. Needs Pillow;
a rerun leaves git status clean.

Usage (repo root): python3 tools/culinary2/gen_culinary2_meat.py   (then gen_culinary_core.py and gen_culinary_kitchen.py for the shared
tags `culinary_foods` / `culinary_ingredients`, which read this update's rows through `culinary_table.py`)

Writes:
- textures/block/culinary/<machine>_{front,side,top}.png, textures/item/culinary/<food, ingredient>.png
- models/block/<machine>/{block,shaft,item}.json, models/item/*, blockstates/<machine>.json, loot_table/blocks/<machine>.json
- recipe/{butchering,stuffing,bbq_smoking,stir_frying,simmering,griddling}/culinary2/ (the machines' own types), recipe/mixing/culinary2/ (the
  seasonings), recipe/crafting/culinary/<machine>
- tags: mineable/pickaxe (appended), the bucket item tag (appended)
- lang: the machines, tooltips, JEI titles and info pages, the foods and ingredients, the Bone Stock fluid and bucket
- culinary2/meat/MeatFluids.java (generated: the Bone Stock definition)
The Java mirrors: culinary2/meat/Meat.java (+ the last six rows of culinary/kitchen/Station.java), culinary2/meat/MeatFoods.java.
Numbers copied by hand into lang and the guide: butchering 5 s (bone stock 10 s), stuffing 5 s, smoking 15 s (brisket 20 s), stir frying 5 s with
50 mB of Sesame Oil, simmering 15 s with 250 mB of broth, water or milk, griddling 5 s.
"""

import sys
from pathlib import Path

HERE = Path(__file__).resolve().parent
sys.path.insert(0, str(HERE))
sys.path.insert(0, str(HERE.parent / "culinary"))
sys.path.insert(0, str(HERE.parent / "workshop"))
sys.path.insert(0, str(HERE.parent / "fluids2"))
from culinary_common import DATA, MOD, ROOT, append_tag, asset, mod, write_json, write_lang  # noqa: E402
from culinary2_table import MEAT_DISHES, MEAT_FLUIDS, MEAT_INGREDIENTS, MEAT_STATIONS, NAMES2  # noqa: E402
from culinary_art import blob, dots, draw_ingredient, line, metal, rect, ring, shade  # noqa: E402
from gen_culinary2_pressing import dish_art, faces, fluid_ing, milk, processing, press_recipe, title  # noqa: E402
from gen_culinary_drinks import fluid_out  # noqa: E402
from gen_culinary_kitchen import RECIPES, ing, out, shaped, station_model, water  # noqa: E402
from workshop_common import box, save_texture  # noqa: E402

JAVA = ROOT / "src/main/java/com/more_recipes/even_more_recipes/culinary2/meat/MeatFluids.java"
TAGS = DATA / MOD / "tags"
SERVING = 250
OIL = 50  # mB of Sesame Oil per stir fry


# ---- Textures ------------------------------------------------------------------------------------------------------------

def machine_textures():
    out_ = {}
    wood, pink, char, iron, copper, plate = (150, 104, 62), (214, 150, 150), (84, 66, 58), (88, 90, 96), (190, 110, 60), (62, 64, 70)

    # Butcher's Block: a thick chopping block with a cleaver stuck in it.
    out_["butchers_block_side"] = metal(wood, 101)
    front = metal(wood, 102)
    rect(front, 3, 3, 12, 11, shade(wood, 0.7))
    line(front, 3, 6, 12, 6, shade(wood, 0.5))
    line(front, 3, 9, 12, 9, shade(wood, 0.5))
    rect(front, 6, 12, 9, 13, (150, 40, 36))
    out_["butchers_block_front"] = front
    top = metal(shade(wood, 1.1), 103)
    ring(top, 8, 8, 6.6, 5.4, shade(wood, 0.6), outline=False)
    rect(top, 4, 7, 12, 8, (198, 202, 208))
    rect(top, 11, 6, 13, 9, (96, 60, 36))
    dots(top, [(5, 11), (9, 4)], (150, 40, 36))
    out_["butchers_block_top"] = top

    # Sausage Stuffer: a pink metal drum with a funnel and a crank.
    out_["sausage_stuffer_side"] = metal(iron, 111)
    front = metal(iron, 112)
    rect(front, 5, 4, 10, 6, shade(iron, 0.5))
    rect(front, 6, 7, 9, 10, pink)
    rect(front, 7, 11, 8, 13, (240, 226, 200))
    out_["sausage_stuffer_front"] = front
    top = metal(shade(iron, 1.1), 113)
    blob(top, 8, 8, 5.6, 5.6, (170, 172, 178), outline=False, lit=False)
    blob(top, 8, 8, 3.4, 3.4, pink, outline=False, lit=False)
    dots(top, [(7, 7), (9, 8)], (250, 200, 200))
    out_["sausage_stuffer_top"] = top

    # BBQ Smoker: a charcoal barrel with a vent door and a chimney.
    out_["bbq_smoker_side"] = metal(char, 121)
    front = metal(char, 122)
    rect(front, 3, 4, 12, 11, shade(char, 0.55))
    rect(front, 4, 5, 11, 7, (200, 80, 36))
    for x in (4, 6, 8, 10):
        line(front, x, 9, x, 10, (150, 150, 156))
    rect(front, 7, 12, 8, 13, (190, 192, 198))
    out_["bbq_smoker_front"] = front
    top = metal(shade(char, 1.1), 123)
    ring(top, 8, 8, 6.2, 5.0, (60, 50, 46), outline=False)
    rect(top, 10, 10, 12, 12, (40, 34, 32))
    dots(top, [(4, 5), (6, 4), (8, 5)], (120, 110, 104))
    out_["bbq_smoker_top"] = top

    # Wok Station: a dark iron wok on a brick stand.
    out_["wok_station_side"] = metal(iron, 131)
    front = metal(iron, 132)
    rect(front, 3, 3, 12, 6, shade(iron, 0.55))
    dots(front, [(5, 4), (8, 5), (10, 4)], (230, 150, 50))
    rect(front, 3, 9, 12, 12, (150, 70, 52))
    out_["wok_station_front"] = front
    top = metal(shade(iron, 0.9), 133)
    blob(top, 8, 8, 6.6, 6.6, (44, 44, 50), outline=False, lit=False)
    blob(top, 8, 8, 4.6, 4.6, (70, 56, 40), outline=False, lit=False)
    dots(top, [(6, 7), (9, 6), (8, 9), (10, 9)], (120, 190, 84))
    dots(top, [(7, 9), (10, 7)], (210, 56, 44))
    out_["wok_station_top"] = top

    # Soup Pot: a copper pot with a lid and two handles.
    out_["soup_pot_side"] = metal(copper, 141)
    front = metal(copper, 142)
    rect(front, 3, 3, 12, 5, shade(copper, 0.6))
    rect(front, 4, 8, 11, 12, shade(copper, 1.15))
    dots(front, [(5, 9), (8, 10), (10, 9)], (240, 190, 130))
    out_["soup_pot_front"] = front
    top = metal(shade(copper, 1.08), 143)
    blob(top, 8, 8, 5.8, 5.8, shade(copper, 0.8), outline=False, lit=False)
    blob(top, 8, 8, 1.8, 1.8, (60, 50, 44), outline=False, lit=False)
    out_["soup_pot_top"] = top

    # Griddle: a flat black plate over a stone base.
    out_["griddle_side"] = metal(plate, 151)
    front = metal(plate, 152)
    rect(front, 3, 4, 12, 8, shade(plate, 0.55))
    dots(front, [(5, 6), (8, 6), (11, 6)], (200, 200, 206))
    rect(front, 5, 11, 10, 12, (96, 60, 36))
    out_["griddle_front"] = front
    top = metal(shade(plate, 0.8), 153)
    for y in (3, 6, 9, 12):
        line(top, 2, y, 13, y, (96, 98, 106))
    dots(top, [(5, 4), (9, 7), (6, 10)], (240, 220, 160))
    out_["griddle_top"] = top
    return out_


def textures():
    for tex, img in machine_textures().items():
        save_texture("block/culinary/" + tex, img)
    for dish in MEAT_DISHES:
        save_texture("item/culinary/" + dish[0], dish_art(dish[3], dish[4]))
    for ident, shape, cols, _ in MEAT_INGREDIENTS:
        save_texture("item/culinary/" + ident, draw_ingredient(shape, cols))


# ---- Models --------------------------------------------------------------------------------------------------------------

def elements(sid):
    if sid == "butchers_block":
        return [box([2, 3, 2], [14, 10, 14], faces(), name="stump"),
                box([1, 10, 1], [15, 12, 15], faces("#side", "#side", "#top"), name="board"),
                box([6, 12, 7], [10, 15, 8], faces("#side", "#side", "#side"), name="blade"),
                box([10, 13, 7], [14, 14, 8], faces("#side", "#side", "#side"), name="grip")]
    if sid == "sausage_stuffer":
        return [box([3, 3, 3], [13, 10, 13], faces(), name="drum"),
                box([5, 10, 5], [11, 13, 11], faces("#side", "#side", "#top"), name="neck"),
                box([4, 13, 4], [12, 16, 12], faces("#side", "#side", "#top"), name="funnel"),
                box([6, 5, 0], [10, 8, 3], faces("#front", "#side", "#side"), name="spout"),
                box([13, 6, 6], [16, 7, 7], faces("#side", "#side", "#side"), name="crank")]
    if sid == "bbq_smoker":
        return [box([1, 3, 1], [15, 11, 15], faces(), name="barrel"),
                box([0, 11, 0], [16, 13, 16], faces("#side", "#side", "#top"), name="lid"),
                box([10, 13, 10], [13, 16, 13], faces("#side", "#side", "#top"), name="chimney")]
    if sid == "wok_station":
        return [box([3, 3, 3], [13, 6, 13], faces(), name="stand"),
                box([2, 6, 2], [14, 8, 14], faces("#side", "#side", "#top"), name="bowl"),
                box([0, 8, 0], [16, 10, 16], faces("#side", "#side", "#top"), name="rim"),
                box([14, 8, 6], [16, 9, 10], faces("#side", "#side", "#side"), name="handle")]
    if sid == "soup_pot":
        return [box([2, 3, 2], [14, 11, 14], faces(), name="pot"),
                box([1, 11, 1], [15, 12, 15], faces("#side", "#side", "#top"), name="rim"),
                box([3, 12, 3], [13, 13, 13], faces("#side", "#side", "#top"), name="lid"),
                box([7, 13, 7], [9, 15, 9], faces("#side", "#side", "#side"), name="knob"),
                box([0, 6, 6], [2, 9, 10], faces("#side", "#side", "#side"), name="handle_west"),
                box([14, 6, 6], [16, 9, 10], faces("#side", "#side", "#side"), name="handle_east")]
    if sid == "griddle":
        return [box([0, 3, 0], [16, 9, 16], faces(), name="base"),
                box([1, 9, 1], [15, 10, 15], faces("#side", "#side", "#top"), name="plate"),
                box([5, 10, 0], [11, 11, 2], faces("#side", "#side", "#side"), name="handle")]
    raise ValueError(sid)


def models():
    for sid, *_ in MEAT_STATIONS:
        station_model(sid, elements(sid))
    for ident in [d[0] for d in MEAT_DISHES] + [i[0] for i in MEAT_INGREDIENTS]:
        asset("models/item/%s.json" % ident, {"parent": "minecraft:item/generated", "textures": {"layer0": mod("item/culinary/" + ident)}})


# ---- Recipes -------------------------------------------------------------------------------------------------------------

# Butcher's Block: name, items (a repeat is a count), fluid in or None, item results, fluid result or None, ticks
BUTCHERING = [
    ("ground_beef", ["m:beef"], None, [("ground_beef", 2)], None, 100),
    ("ground_pork", ["m:porkchop"], None, [("ground_pork", 2)], None, 100),
    ("ground_lamb", ["m:mutton"], None, [("ground_lamb", 2)], None, 100),
    ("pork_belly", ["m:porkchop"], None, [("pork_belly", 1)], None, 100),
    ("beef_brisket", ["m:beef", "m:beef"], None, [("beef_brisket", 1)], None, 100),
    ("beef_strips", ["m:beef"], None, [("beef_strips", 2)], None, 100),
    ("chicken_strips", ["m:chicken"], None, [("chicken_strips", 2)], None, 100),
    ("cod_fillet", ["m:cod"], None, [("fish_fillet", 2)], None, 100),
    ("salmon_fillet", ["m:salmon"], None, [("fish_fillet", 2)], None, 100),
    ("sausage_casing", ["m:dried_kelp"], None, [("sausage_casing", 2)], None, 100),
    ("bone_stock", ["m:bone"] * 3, water(SERVING), [], "bone_stock", 200),
]

# Sausage Stuffer: name, items, results, ticks
STUFFING = [
    ("raw_sausage", ["ground_pork", "sausage_casing", "salt"], [("raw_sausage", 3)], 100),
    ("raw_bratwurst", ["ground_pork", "ground_beef", "sausage_casing"], [("raw_bratwurst", 3)], 100),
    ("raw_hot_dog", ["ground_beef", "sausage_casing", "paprika"], [("raw_hot_dog", 3)], 100),
]

# BBQ Smoker (heated; charcoal is the smoke): name, items, results, ticks
SMOKING = [
    ("bacon", ["pork_belly", "salt", "m:charcoal"], [("bacon", 2)], 300),
    ("smoked_sausage", ["raw_sausage", "raw_sausage", "m:charcoal"], [("smoked_sausage", 2)], 300),
    ("beef_jerky", ["beef_strips", "beef_strips", "m:charcoal"], [("beef_jerky", 2)], 300),
    ("smoked_fillet", ["fish_fillet", "fish_fillet", "m:charcoal"], [("smoked_fillet", 2)], 300),
    ("smoked_brisket", ["beef_brisket", "bbq_rub", "m:charcoal"], [("smoked_brisket", 1)], 400),
]

# Wok Station (heated, 50 mB Sesame Oil): name, items, results, ticks
STIR_FRYING = [
    ("beef_stir_fry", ["beef_strips", "bell_pepper", "stir_fry_sauce"], [("beef_stir_fry", 1)], 100),
    ("chicken_stir_fry", ["chicken_strips", "cabbage", "stir_fry_sauce"], [("chicken_stir_fry", 1)], 100),
    ("veggie_stir_fry", ["bell_pepper", "m:carrot", "stir_fry_sauce"], [("veggie_stir_fry", 2)], 100),
    ("teriyaki_chicken", ["chicken_strips", "chicken_strips", "teriyaki_sauce"], [("teriyaki_chicken", 1)], 100),
    ("kung_pao_chicken", ["chicken_strips", "peanuts", "stir_fry_sauce"], [("kung_pao_chicken", 1)], 100),
    ("chow_mein", ["ramen_noodles", "cabbage", "stir_fry_sauce"], [("chow_mein", 1)], 100),
    ("mapo_tofu", ["tofu", "ground_pork", "stir_fry_sauce"], [("mapo_tofu", 1)], 100),
]

# Soup Pot (heated; the bowl is used up and comes back when the soup is eaten): name, items, fluid, results, ticks
SIMMERING = [
    ("chicken_noodle_soup", ["m:bowl", "chicken_strips", "ramen_noodles"], fluid_ing("bone_stock"), [("chicken_noodle_soup", 1)], 300),
    ("tomato_soup", ["m:bowl", "tomato", "tomato"], water(SERVING), [("tomato_soup", 1)], 300),
    ("vegetable_soup", ["m:bowl", "m:carrot", "m:potato"], water(SERVING), [("vegetable_soup", 1)], 300),
    ("beef_stew", ["m:bowl", "beef_strips", "m:potato"], fluid_ing("bone_stock"), [("beef_stew", 1)], 300),
    ("onion_soup", ["m:bowl", "onion", "cheese"], fluid_ing("bone_stock"), [("onion_soup", 1)], 300),
    ("miso_soup", ["m:bowl", "miso", "tofu"], water(SERVING), [("miso_soup", 1)], 300),
    ("fish_chowder", ["m:bowl", "fish_fillet", "m:potato"], milk(SERVING), [("fish_chowder", 1)], 300),
]

# Griddle (heated): name, items, results, ticks
GRIDDLING = [
    ("fried_eggs", ["m:egg", "m:egg"], [("fried_eggs", 2)], 100),
    ("scrambled_eggs", ["m:egg", "m:egg", "butter"], [("scrambled_eggs", 2)], 100),
    ("omelette", ["m:egg", "m:egg", "cheese"], [("omelette", 1)], 100),
    ("hash_browns", ["m:potato", "m:potato", "onion"], [("hash_browns", 3)], 100),
    ("grilled_cheese", ["m:bread", "cheese", "butter"], [("grilled_cheese", 1)], 100),
    ("quesadilla", ["flatbread", "cheese", "chili_pepper"], [("quesadilla", 1)], 100),
    ("breakfast_sausage", ["raw_sausage", "raw_sausage"], [("breakfast_sausage", 2)], 100),
    ("grilled_bratwurst", ["raw_bratwurst", "raw_bratwurst"], [("grilled_bratwurst", 2)], 100),
    ("hot_dog", ["raw_hot_dog", "raw_hot_dog"], [("hot_dog", 2)], 100),
    ("beef_patty", ["ground_beef", "ground_beef", "salt"], [("beef_patty", 2)], 100),
]

MIXING = [  # name, items, fluid ingredients, results
    ("bbq_rub", ["paprika", "m:sugar", "black_pepper", "salt"], [], [("bbq_rub", 2)]),
    ("stir_fry_sauce", ["soy_sauce", "ginger_powder", "m:sugar"], [fluid_ing("sesame_oil", OIL)], [("stir_fry_sauce", 2)]),
    ("teriyaki_sauce", ["soy_sauce", "ginger_powder", "m:sugar", "rice_vinegar"], [], [("teriyaki_sauce", 2)]),
]


def recipes():
    for name_, items, fluid, results, fluid_result, time in BUTCHERING:
        res = [out(*r) for r in results] + ([fluid_out(fluid_result)] if fluid_result else [])
        press_recipe("butchering", name_, items, fluid, res, time)
    for name_, ings, results, time in STUFFING:
        processing("stuffing", name_, ings, results, time)
    for name_, ings, results, time in SMOKING:
        processing("bbq_smoking", name_, ings, results, time, heat="heated")
    for name_, ings, results, time in STIR_FRYING:
        processing("stir_frying", name_, ings, results, time, heat="heated", fluid=fluid_ing("sesame_oil", OIL))
    for name_, ings, fluid, results, time in SIMMERING:
        processing("simmering", name_, ings, results, time, heat="heated", fluid=fluid)
    for name_, ings, results, time in GRIDDLING:
        processing("griddling", name_, ings, results, time, heat="heated")
    for name_, items, fluids, results in MIXING:
        write_json(RECIPES / ("mixing/culinary2/%s.json" % name_), {
            "type": "create:mixing", "ingredients": [ing(i) for i in items] + fluids, "results": [out(*r) for r in results]})
    shaped("butchers_block", ["LAL", "LML", "LCL"],
           {"L": "#minecraft:logs", "A": "m:iron_axe", "M": "andesite_mechanism", "C": "c:andesite_casing"}, "butchers_block")
    shaped("sausage_stuffer", ["SHS", "SMS", "SCS"],
           {"S": "c:brass_sheet", "H": "m:hopper", "M": "c:precision_mechanism", "C": "c:brass_casing"}, "sausage_stuffer")
    shaped("bbq_smoker", ["IBI", "BSB", "BMB"],
           {"I": "m:iron_bars", "B": "m:bricks", "S": "m:smoker", "M": "andesite_mechanism"}, "bbq_smoker")
    shaped("wok_station", ["IKI", "BMB"],
           {"I": "m:iron_ingot", "K": "m:cauldron", "B": "m:bricks", "M": "andesite_mechanism"}, "wok_station")
    shaped("soup_pot", ["T", "K", "M"],
           {"T": "m:iron_trapdoor", "K": "m:cauldron", "M": "andesite_mechanism"}, "soup_pot")
    shaped("griddle", ["SSS", "IMI", "BBB"],
           {"S": "m:smooth_stone", "I": "m:iron_ingot", "B": "m:bricks", "M": "andesite_mechanism"}, "griddle")


# ---- Java ----------------------------------------------------------------------------------------------------------------

def java():
    lines = ["package com.more_recipes.even_more_recipes.culinary2.meat;", "",
             "import com.more_recipes.even_more_recipes.fluids.ExpansionFluid;",
             "import com.more_recipes.even_more_recipes.fluids.ExpansionFluids;", "",
             "/** Culinary II chat 3 fluids (Bone Stock). GENERATED by tools/culinary2/gen_culinary2_meat.py from culinary2_table.py: do not edit. */",
             "public final class MeatFluids {", "    private MeatFluids() {}", ""]
    for f in MEAT_FLUIDS:
        spec = "%s:%s:%s" % (f[0], f[1], f[2]) + (":" + f[3] if f[3] else "")
        lines.append('    public static final ExpansionFluid %s = ExpansionFluids.def("%s");' % (f[0].upper(), spec))
    lines += ["", "    /** Loading the class registers the fluids. */", "    public static void init() {}", "}", ""]
    JAVA.parent.mkdir(parents=True, exist_ok=True)
    JAVA.write_text("\n".join(lines), encoding="utf-8")


# ---- Tags ----------------------------------------------------------------------------------------------------------------

def tags():
    append_tag(DATA / "minecraft/tags/block/mineable/pickaxe.json", [mod(s[0]) for s in MEAT_STATIONS])
    append_tag(TAGS / "item/fluid_expansion_buckets.json", [mod(f[0] + "_bucket") for f in MEAT_FLUIDS])


# ---- Lang ----------------------------------------------------------------------------------------------------------------

HEAT = "It needs _heat_ like the Brick Oven: a Blaze Burner or Brazier against its back or above it."

STATION_TEXT = {
    "butchers_block": (
        "A heavy chopping block where _raw meat_ is cut into strips, ground, filleted and boned.",
        "When turned", "A shaft from below at 16 RPM finishes a batch in 5 seconds; no heat is needed. 3 Bones and 250 mB of Water make 250 mB "
                       "of Bone Stock in 10 seconds.",
        "When it is fed", "Funnels, belts and arms fill the 3 input slots and take the 3 outputs; pipes fill the Water tank and empty the "
                          "Bone Stock tank. A filter on top picks the cut when a meat has several."),
    "sausage_stuffer": (
        "A brass hand-press that _stuffs_ ground meat into casings: sausages, bratwurst and hot dogs.",
        "When turned", "A shaft from below at 16 RPM finishes a batch in 5 seconds and gives three raw sausages; no heat is needed. Cook them on "
                       "a Griddle or smoke them in a BBQ Smoker.",
        "When it is fed", "Funnels, belts and arms fill the 3 input slots and take the 3 outputs."),
    "bbq_smoker": (
        "A charcoal barrel that _smokes_ bacon, sausage, jerky, fish and brisket.",
        "When it smokes", HEAT + " Every recipe burns a piece of Charcoal as smoke. A batch takes 15 seconds, brisket 20.",
        "When it is fed", "Funnels, belts and arms fill the 3 input slots and take the 2 outputs."),
    "wok_station": (
        "A roaring wok that _stir fries_ strips of meat and vegetables in Sesame Oil.",
        "When it fries", HEAT + " Every batch uses 50 mB of Sesame Oil and takes 5 seconds.",
        "When it is fed", "Pipes fill the 2000 mB oil tank (a Cold Press makes Sesame Oil); funnels and arms feed the 3 slots and take the 2 outputs."),
    "soup_pot": (
        "A copper pot that _simmers_ soups and stews in a bowl.",
        "When it simmers", HEAT + " Every batch uses a Bowl and 250 mB of Bone Stock, Water or Milk and takes 15 seconds; eating a soup gives the Bowl back.",
        "When it is fed", "Pipes fill the 2000 mB tank; funnels and arms feed the 3 slots and take the soup."),
    "griddle": (
        "A flat iron plate that _griddles_ eggs, potatoes, sandwiches and sausages.",
        "When it cooks", HEAT + " A batch takes 5 seconds.",
        "When it is fed", "Funnels, belts and arms fill the 3 input slots and take the 2 outputs."),
}

INFO = {
    "butchers_block": "Cuts raw Beef, Porkchops, Mutton, Chicken, Cod and Salmon into ground meat, strips, belly, brisket and fillets, "
                      "and Dried Kelp into Sausage Casings. A filter on top picks which cut (Ground Beef or Beef Strips, Ground Pork or "
                      "Pork Belly); with no filter the first recipe by id runs. 3 Bones and Water make Bone Stock for the Soup Pot. It never "
                      "gives back bones, leather or raw meat.",
    "sausage_stuffer": "Stuffs Ground Pork, Beef and a Sausage Casing into raw Sausages, Bratwurst and Hot Dogs. Cook them on a Griddle, or "
                       "smoke the sausages in a BBQ Smoker.",
    "bbq_smoker": "Smokes Pork Belly (Bacon), raw Sausages, Beef Strips (Jerky), Fish Fillets and Beef Brisket with a BBQ Rub. Every recipe "
                  "burns a Charcoal. It needs heat from a Blaze Burner or Brazier at its back or above it.",
    "wok_station": "Stir fries meat strips, vegetables, noodles and tofu with a sauce (Stir Fry Sauce or Teriyaki Sauce, made in a Mixer) "
                   "and 50 mB of Sesame Oil. It needs heat from a Blaze Burner or Brazier at its back or above it.",
    "soup_pot": "Simmers a Bowl, an ingredient or two and 250 mB of Bone Stock, Water or Milk into a soup or stew. It needs heat from a "
                "Blaze Burner or Brazier at its back or above it. Eating a soup gives the Bowl back.",
    "griddle": "Fries eggs, hash browns, grilled cheese, quesadillas, patties and sausages. It needs heat from a Blaze Burner or Brazier at "
               "its back or above it.",
    "meat_cut": "A cut, sausage or seasoning of the meat line. Make it in a Butcher's Block, Sausage Stuffer or Mixer; the JEI recipe pages "
                "show each one. Nothing turns a food back into a cut.",
}

RECIPE_TITLES = {"butchering": "Butchering", "stuffing": "Stuffing", "bbq_smoking": "BBQ Smoking", "stir_frying": "Stir Frying",
                 "simmering": "Simmering", "griddling": "Griddling"}


def lang():
    L = {}
    for sid, sname, *_ in MEAT_STATIONS:
        L["block.%s.%s" % (MOD, sid)] = sname
        summary, c1, b1, c2, b2 = STATION_TEXT[sid]
        k = "block.%s.%s.tooltip." % (MOD, sid)
        L[k + "summary"] = summary
        L[k + "condition1"], L[k + "behaviour1"] = c1, b1
        L[k + "condition2"], L[k + "behaviour2"] = c2, b2
        L["createevenmorerecipes.info.culinary2." + sid] = INFO[sid]
    for dish in MEAT_DISHES:
        L["item.%s.%s" % (MOD, dish[0])] = title(dish[0])
    for ident, _, _, how in MEAT_INGREDIENTS:
        L["item.%s.%s" % (MOD, ident)] = title(ident)
        L["item.%s.%s.tooltip.summary" % (MOD, ident)] = "A kitchen ingredient. " + how
    for f in MEAT_FLUIDS:
        fid, name = f[0], f[6]
        L["fluid_type.%s.%s" % (MOD, fid)] = name
        L["item.%s.%s_bucket" % (MOD, fid)] = name + " Bucket"
        L["%s.info.fluids.%s" % (MOD, fid)] = "%s. Made by: %s. Used by: %s." % (name, f[7], f[8])
    for kind, text in RECIPE_TITLES.items():
        L["createevenmorerecipes.recipe.%s" % kind] = text
    L["createevenmorerecipes.info.culinary2.meat_cut"] = INFO["meat_cut"]
    write_lang(L)


def main():
    java()
    textures()
    models()
    recipes()
    tags()
    lang()
    print("Culinary II meat: %d dishes, %d ingredients, %d machines, %d fluids" % (
        len(MEAT_DISHES), len(MEAT_INGREDIENTS), len(MEAT_STATIONS), len(MEAT_FLUIDS)))


if __name__ == "__main__":
    main()

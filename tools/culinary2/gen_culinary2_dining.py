#!/usr/bin/env python3
"""Culinary II chat 5, Dining and Feasts: the six Feast blocks (models, textures, blockstates, loot, Plating Station recipes) and their
six serving dishes, the Lunch Box / Thermos / Picnic Basket, the Food Journal and the Chef's Hat (textures, models, recipes), the Balanced
Diet effect icon, the six food group tags and all lang text of the chat. Never hand-edit what it writes. Needs Pillow; a rerun leaves
git status clean.

Usage (repo root): python3 tools/culinary2/gen_culinary2_dining.py   (then gen_culinary_core.py for the shared tag `culinary_foods`, which
reads the six servings through `culinary_table.py`)

Writes under src/main/resources/:
- textures/block/culinary/feast/<feast>_<part>.png, textures/item/culinary/<serving, container, journal, hat>.png,
  textures/mob_effect/balanced_diet.png
- models/block/culinary/feast/<feast>_{full,mid,low}.json, models/item/*, blockstates/<feast>.json, loot_table/blocks/<feast>.json
- recipe/dish_plating/culinary2/<feast>.json, recipe/crafting/culinary2/<box, journal>.json
- tags: item food_group/<group>.json (written whole), mineable/axe (appended)
- lang: blocks, items, tooltips, info pages `createevenmorerecipes.info.culinary2.*`, HUD / journal / group texts, the effect
Java mirrors: culinary2/dining/FeastFoods.java (servings), Feasts.java, Packed.java; checks in tools/check_food2.py (`food2-dining`).
Numbers copied by hand into lang and the guide: 6 servings per Feast, Balanced Diet 4+ groups of the last 8 foods for 5 minutes (+5% speed,
+1 armour per level, levels I to III), journal milestones 25 / 50 / 100 / 150 / 200 with the Chef's Hat at 100, Lunch Box and Thermos 9 slots,
Picnic Basket 18 slots.
"""

import json
import math
import random
import re
import sys
from pathlib import Path

HERE = Path(__file__).resolve().parent
sys.path.insert(0, str(HERE))
sys.path.insert(0, str(HERE.parent / "culinary"))
sys.path.insert(0, str(HERE.parent / "workshop"))
sys.path.insert(0, str(HERE.parent / "fluids2"))
from culinary_common import DATA, MOD, MODID_DATA, append_tag, asset, mod, write_json, write_lang  # noqa: E402
from foods_table import FOODS  # noqa: E402
from culinary2_table import (BALANCED_MIN_GROUPS, BALANCED_TICKS, FEAST_ART, FEAST_DISHES, FEAST_SERVINGS, FEASTS, FOOD_GROUPS,  # noqa: E402
                             HAT_MILESTONE, JOURNAL_MILESTONES, PACKED)
import culinary_table as ct  # noqa: E402
from PIL import Image  # noqa: E402
from culinary_art import new as new_image, put, shade  # noqa: E402
from gen_culinary2_pressing import dish_art, processing, title  # noqa: E402
from gen_culinary_kitchen import ing, shaped  # noqa: E402
from gen_culinary_decor import faces  # noqa: E402
from workshop_common import save_texture, write_model  # noqa: E402

RECIPES = MODID_DATA / "recipe"
TAGS = MODID_DATA / "tags"
BLOCK_TEX = "block/culinary/feast"
ITEM_TEX = "item/culinary"


def fmt(v):
    return int(v) if float(v) == int(v) else v


# ---- Feast shapes ----------------------------------------------------------------------------------------------------------
# Boxes per feast and stage (full = 5 or 6 servings, mid = 3 or 4, low = 1 or 2): (x0, y0, z0, x1, y1, z1, part). The part names are the
# keys of FEAST_ART in the table.

STAGES = ("full", "mid", "low")
STAGE_OF = {6: "full", 5: "full", 4: "mid", 3: "mid", 2: "low", 1: "low"}


def walls(x0, z0, x1, z1, y0, y1, part, t=1):
    return [(x0, y0, z0, x1, y1, z0 + t, part), (x0, y0, z1 - t, x1, y1, z1, part),
            (x0, y0, z0 + t, x0 + t, y1, z1 - t, part), (x1 - t, y0, z0 + t, x1, y1, z1 - t, part)]


def roast_turkey(stage):
    boxes = [(1, 0, 1, 15, 1, 15, "plate")]
    if stage == "full":
        boxes += [(4, 1, 4, 12, 5, 12, "meat"), (5, 5, 5, 11, 7, 11, "meat"), (2, 1, 6, 4, 4, 10, "meat"), (12, 1, 6, 14, 4, 10, "meat"),
                  (1, 1, 1, 4, 2, 4, "green"), (12, 1, 12, 15, 2, 15, "green"), (1, 1, 12, 4, 2, 15, "green")]
    elif stage == "mid":
        boxes += [(4, 1, 4, 12, 4, 12, "meat"), (12, 1, 6, 14, 4, 10, "meat"), (1, 1, 1, 4, 2, 4, "green"), (12, 1, 12, 15, 2, 15, "green")]
    else:
        boxes += [(5, 1, 5, 11, 2, 11, "meat"), (1, 1, 1, 4, 2, 4, "green")]
    return boxes


def pot_roast(stage):
    level = {"full": 7, "mid": 5, "low": 3}[stage]
    boxes = walls(2, 2, 14, 14, 0, 8, "pot") + [(3, 0, 3, 13, level, 13, "stew")]
    if stage == "full":
        boxes += [(5, level, 5, 11, level + 3, 11, "meat"), (3.5, level, 3.5, 5.5, level + 1, 5.5, "veg"), (10.5, level, 10.5, 12.5, level + 1, 12.5, "veg")]
    elif stage == "mid":
        boxes += [(6, level, 6, 10, level + 2, 10, "meat"), (10.5, level, 10.5, 12.5, level + 1, 12.5, "veg")]
    return boxes + [(0, 5, 6, 2, 6, 10, "pot"), (14, 5, 6, 16, 6, 10, "pot")]


def paella_pan(stage):
    level = {"full": 2, "mid": 1.5, "low": 1}[stage]
    boxes = walls(1, 1, 15, 15, 0, 2, "pan") + [(2, 0, 2, 14, level, 14, "rice"), (0, 1, 7, 1, 2, 9, "pan"), (15, 1, 7, 16, 2, 9, "pan")]
    if stage != "low":
        boxes.append((3, level, 3, 13, level + 0.5, 13, "topping"))
    return boxes


def hot_pot(stage):
    level = {"full": 6.5, "mid": 5.5, "low": 4.5}[stage]
    boxes = [(4, 0, 4, 12, 2, 12, "pot")] + walls(3, 3, 13, 13, 2, 7, "pot") + [(4, 2, 4, 12, level, 12, "broth"),
                                                                              (2, 5, 6, 3, 6, 10, "pot"), (13, 5, 6, 14, 6, 10, "pot")]
    if stage == "full":
        boxes += [(5, level, 5, 8, level + 1, 8, "veg"), (8, level, 8, 11, level + 1, 11, "meat"), (5, level, 9, 7, level + 1, 11, "veg")]
    elif stage == "mid":
        boxes += [(5, level, 5, 8, level + 1, 8, "veg"), (8, level, 8, 11, level + 1, 11, "meat")]
    return boxes


def fondue_set(stage):
    level = {"full": 8, "mid": 7, "low": 6}[stage]
    boxes = [(3, 0, 3, 13, 2, 13, "stand"), (6, 2, 6, 10, 4, 10, "stand")] + walls(4, 4, 12, 12, 4, 9, "pot") + [(5, 4, 5, 11, level, 11, "cheese")]
    skewers = [(5.5, 5.5), (9.5, 9.5), (9.5, 5.5)]
    for x, z in skewers[:{"full": 3, "mid": 2, "low": 1}[stage]]:
        boxes.append((x, level, z, x + 1, 15, z + 1, "skewer"))
    return boxes


def sushi_boat(stage):
    boxes = [(1, 0, 4, 15, 1, 12, "wood"), (1, 1, 4, 15, 3, 5, "wood"), (1, 1, 11, 15, 3, 12, "wood"), (0, 1, 5, 1, 4, 11, "wood"),
             (15, 1, 5, 16, 4, 11, "wood")]
    spots = [(2, 5.5), (5.5, 5.5), (9, 5.5), (2, 8.5), (5.5, 8.5), (9, 8.5)]
    for i, (x, z) in enumerate(spots[:{"full": 6, "mid": 4, "low": 2}[stage]]):
        if i % 3 == 2:
            boxes.append((x, 1, z, x + 3, 3.5, z + 2.5, "nori"))
        else:
            boxes += [(x, 1, z, x + 3, 2.5, z + 2.5, "rice"), (x, 2.5, z, x + 3, 3.5, z + 2.5, "fish")]
    return boxes


SHAPES = {"roast_turkey": roast_turkey, "pot_roast": pot_roast, "paella_pan": paella_pan, "hot_pot": hot_pot, "fondue_set": fondue_set,
          "sushi_boat": sushi_boat}


# ---- Textures ------------------------------------------------------------------------------------------------------------

def part_texture(fid, part, main, accent, pattern):
    img, rnd = new_image(), random.Random("feast_%s_%s" % (fid, part))
    for y in range(16):
        for x in range(16):
            f = 0.93 + rnd.random() * 0.14
            c = main
            if pattern == "ridges" and y % 4 == 3:
                c = shade(main, 0.8)
            put(img, x, y, shade(c, f))
    if pattern == "dots":
        for _ in range(14):
            put(img, rnd.randrange(16), rnd.randrange(16), accent)
    if pattern == "ridges":
        for _ in range(5):
            put(img, rnd.randrange(16), rnd.randrange(16), accent)
    return img


def fill(img, x0, y0, x1, y1, c):
    for y in range(y0, y1 + 1):
        for x in range(x0, x1 + 1):
            put(img, x, y, c)


def box_outline(img, x0, y0, x1, y1, c):
    for x in range(x0, x1 + 1):
        put(img, x, y0, c)
        put(img, x, y1, c)
    for y in range(y0, y1 + 1):
        put(img, x0, y, c)
        put(img, x1, y, c)


def lunch_box_texture():
    img = new_image()
    red, dark = (204, 62, 50), (126, 34, 30)
    box_outline(img, 5, 2, 10, 4, (150, 154, 164))  # handle
    fill(img, 2, 5, 13, 13, red)
    fill(img, 2, 5, 13, 6, shade(red, 1.15))
    fill(img, 2, 8, 13, 8, dark)  # lid seam
    fill(img, 7, 7, 8, 9, (236, 200, 70))  # clasp
    fill(img, 4, 10, 6, 11, (250, 240, 220))  # label
    box_outline(img, 2, 5, 13, 13, dark)
    return img


def thermos_texture():
    img = new_image()
    steel, dark = (186, 192, 204), (96, 102, 116)
    fill(img, 6, 1, 9, 3, (204, 62, 50))  # cap
    fill(img, 5, 4, 10, 14, steel)
    fill(img, 6, 5, 6, 13, (232, 236, 244))  # highlight
    fill(img, 5, 8, 10, 8, dark)
    fill(img, 5, 11, 10, 11, (204, 62, 50))
    box_outline(img, 5, 4, 10, 14, dark)
    box_outline(img, 6, 1, 9, 3, (126, 34, 30))
    return img


def picnic_basket_texture():
    img, rnd = new_image(), random.Random("picnic_basket")
    wicker, dark = (190, 140, 76), (112, 78, 38)
    for x, y in [(3, 3), (3, 4), (3, 5), (12, 3), (12, 4), (12, 5), (4, 2), (11, 2)] + [(x, 2) for x in range(5, 11)]:
        put(img, x, y, dark)
    for y in range(7, 14):
        for x in range(2, 14):
            put(img, x, y, shade(wicker, 0.9 if (x + y) % 2 else 1.1))
    for x in range(2, 14):
        for y in (5, 6):
            put(img, x, y, (214, 60, 60) if (x // 2 + y) % 2 else (246, 240, 232))
    box_outline(img, 2, 7, 13, 13, dark)
    return img


def journal_texture():
    img = new_image()
    green, dark = (52, 112, 72), (28, 64, 40)
    fill(img, 3, 1, 12, 14, green)
    fill(img, 2, 1, 2, 14, dark)  # spine
    fill(img, 12, 2, 12, 13, (240, 232, 204))  # pages
    fill(img, 5, 4, 10, 4, (232, 196, 80))  # gold fork and spoon
    fill(img, 6, 5, 6, 10, (232, 196, 80))
    fill(img, 9, 5, 9, 10, (232, 196, 80))
    fill(img, 5, 5, 5, 6, (232, 196, 80))
    fill(img, 7, 6, 8, 6, (232, 196, 80))
    box_outline(img, 2, 1, 12, 14, dark)
    return img


def hat_texture():
    img, rnd = new_image(), random.Random("chefs_hat")
    for y in range(16):
        for x in range(16):
            put(img, x, y, shade((246, 244, 238), 0.95 + rnd.random() * 0.07))
    for y in range(0, 16, 4):  # pleats
        for x in range(16):
            put(img, x, y, shade((246, 244, 238), 0.84))
    return img


def effect_icon():
    img = Image.new("RGBA", (18, 18), (0, 0, 0, 0))
    cols = [(232, 80, 106), (92, 184, 74), (224, 176, 80), (196, 96, 60), (242, 232, 192), (176, 112, 216)]
    for y in range(18):
        for x in range(18):
            dx, dy = x + 0.5 - 9, y + 0.5 - 9
            d = math.hypot(dx, dy)
            if d <= 7.6:
                sector = int(((math.degrees(math.atan2(dy, dx)) + 360 + 90) % 360) // 60)
                c = cols[sector]
                put18(img, x, y, shade(c, 0.78) if d > 6.4 else c)
            elif d <= 8.6:
                put18(img, x, y, (40, 40, 40))
    return img


def put18(img, x, y, colour):
    img.putpixel((x, y), tuple(colour[:3]) + (255,))


def textures():
    for fid, *_ in FEASTS:
        for part, (main, accent, pattern) in FEAST_ART[fid].items():
            save_texture("%s/%s_%s" % (BLOCK_TEX, fid, part), part_texture(fid, part, main, accent, pattern))
    for dish in FEAST_DISHES:
        save_texture("%s/%s" % (ITEM_TEX, dish[0]), dish_art(dish[3], dish[4]))
    save_texture(ITEM_TEX + "/lunch_box", lunch_box_texture())
    save_texture(ITEM_TEX + "/thermos", thermos_texture())
    save_texture(ITEM_TEX + "/picnic_basket", picnic_basket_texture())
    save_texture(ITEM_TEX + "/food_journal", journal_texture())
    save_texture(ITEM_TEX + "/chefs_hat", hat_texture())
    save_texture("mob_effect/balanced_diet", effect_icon())


# ---- Models, blockstates, loot -------------------------------------------------------------------------------------------

def element(b):
    x0, y0, z0, x1, y1, z1, part = b
    return {"from": [fmt(x0), fmt(y0), fmt(z0)], "to": [fmt(x1), fmt(y1), fmt(z1)],
            "faces": faces(*[fmt(v) for v in b[:6]], part)}


def feast_model(fid, boxes):
    parts = sorted({b[-1] for b in boxes})
    textures_ = {p: mod("%s/%s_%s" % (BLOCK_TEX, fid, p)) for p in parts}
    textures_["particle"] = textures_[boxes[0][-1]]
    return {"parent": "minecraft:block/block", "textures": textures_, "elements": [element(b) for b in boxes]}


def item_model(ident, texture):
    asset("models/item/%s.json" % ident, {"parent": "minecraft:item/generated", "textures": {"layer0": mod(texture)}})


def models():
    for fid, *_ in FEASTS:
        for stage in STAGES:
            write_model("block/culinary/feast/%s_%s" % (fid, stage), feast_model(fid, SHAPES[fid](stage)))
        asset("blockstates/%s.json" % fid, {"variants": {
            "servings=%d" % n: {"model": mod("block/culinary/feast/%s_%s" % (fid, STAGE_OF[n]))} for n in range(1, FEAST_SERVINGS + 1)}})
        asset("models/item/%s.json" % fid, {"parent": mod("block/culinary/feast/%s_full" % fid)})
        write_json(MODID_DATA / ("loot_table/blocks/%s.json" % fid), {
            "type": "minecraft:block", "random_sequence": mod("blocks/%s" % fid),
            "pools": [{"rolls": 1.0, "bonus_rolls": 0.0, "conditions": [{"condition": "minecraft:survives_explosion"}],
                       "entries": [{"type": "minecraft:item", "name": mod(fid)}]}]})
    for dish in FEAST_DISHES:
        item_model(dish[0], "%s/%s" % (ITEM_TEX, dish[0]))
    for ident in ("lunch_box", "thermos", "picnic_basket", "food_journal"):
        item_model(ident, "%s/%s" % (ITEM_TEX, ident))
    band = (2, 0, 2, 14, 4, 14, "hat")
    puff = (1, 4, 1, 15, 13, 15, "hat")
    asset("models/item/chefs_hat.json", {
        "parent": "minecraft:block/block",
        "textures": {"hat": mod(ITEM_TEX + "/chefs_hat"), "particle": mod(ITEM_TEX + "/chefs_hat")},
        "elements": [element(band), element(puff)],
        "display": {"head": {"rotation": [0, 0, 0], "translation": [0, 14.4, 0], "scale": [1, 1, 1]},
                    "gui": {"rotation": [30, 225, 0], "translation": [0, -1.5, 0], "scale": [0.6, 0.6, 0.6]}}})


# ---- Recipes -------------------------------------------------------------------------------------------------------------

def recipes():
    for fid, _, _, ingredients, _ in FEASTS:
        processing("dish_plating", fid, ["dinner_plate"] + ingredients, [(fid, 1)], 60)
    shaped("lunch_box", [" L ", "IPI", "III"], {"L": "m:leather", "I": "m:iron_ingot", "P": "dinner_plate"}, "lunch_box")
    shaped("thermos", [" N ", "IBI", "III"], {"N": "m:iron_nugget", "I": "m:iron_ingot", "B": "m:glass_bottle"}, "thermos")
    shaped("picnic_basket", ["RRR", "SCS", "SSS"], {"R": "m:red_carpet", "S": "m:sugar_cane", "C": "m:chest"}, "picnic_basket")
    write_json(RECIPES / "crafting/culinary/food_journal.json", {
        "type": "minecraft:crafting_shapeless", "category": "misc",
        "ingredients": [ing("m:book"), ing("dinner_plate"), ing("m:ink_sac")],
        "result": {"count": 1, "id": mod("food_journal")}})


# ---- Food groups ---------------------------------------------------------------------------------------------------------
# Leaves: item id (minecraft: when it has a colon, ours otherwise) -> groups. Everything else is worked out from the recipes: a dish
# gets the groups of what it is made from, except the seasonings in NO_SPREAD, with sweets first for the dishes that match SWEET_DISH and
# then protein, grain, vegetable, dairy, fruit; at most three groups. A food in no group is neutral.

BASE = {
    "minecraft:apple": "fruit", "minecraft:melon_slice": "fruit", "minecraft:sweet_berries": "fruit", "minecraft:glow_berries": "fruit",
    "minecraft:golden_apple": "fruit", "minecraft:enchanted_golden_apple": "fruit",
    "minecraft:carrot": "vegetable", "minecraft:golden_carrot": "vegetable", "minecraft:potato": "vegetable",
    "minecraft:baked_potato": "vegetable", "minecraft:beetroot": "vegetable", "minecraft:beetroot_soup": "vegetable",
    "minecraft:pumpkin": "vegetable", "minecraft:kelp": "vegetable", "minecraft:dried_kelp": "vegetable",
    "minecraft:brown_mushroom": "vegetable", "minecraft:red_mushroom": "vegetable", "minecraft:mushroom_stew": "vegetable",
    "minecraft:wheat": "grain", "minecraft:bread": "grain", "minecraft:cookie": "grain,sweets", "minecraft:pumpkin_pie": "grain,sweets",
    "minecraft:cake": "grain,dairy,sweets",
    "minecraft:beef": "protein", "minecraft:cooked_beef": "protein", "minecraft:porkchop": "protein", "minecraft:cooked_porkchop": "protein",
    "minecraft:chicken": "protein", "minecraft:cooked_chicken": "protein", "minecraft:mutton": "protein", "minecraft:cooked_mutton": "protein",
    "minecraft:rabbit": "protein", "minecraft:cooked_rabbit": "protein", "minecraft:cod": "protein", "minecraft:cooked_cod": "protein",
    "minecraft:salmon": "protein", "minecraft:cooked_salmon": "protein", "minecraft:tropical_fish": "protein", "minecraft:egg": "protein",
    "minecraft:rabbit_stew": "protein,vegetable",
    "minecraft:sugar": "sweets", "minecraft:honey_bottle": "sweets", "minecraft:cocoa_beans": "sweets",
    "create:wheat_flour": "grain", "create:dough": "grain",
    "tomato": "vegetable", "lettuce": "vegetable", "cucumber": "vegetable", "corn_cob": "vegetable", "onion": "vegetable", "bell_pepper": "vegetable",
    "eggplant": "vegetable", "cabbage": "vegetable", "spinach": "vegetable", "zucchini": "vegetable", "sweet_potato": "vegetable",
    "grapes": "fruit", "strawberry": "fruit", "blueberries": "fruit", "raspberries": "fruit", "lemon": "fruit", "orange": "fruit",
    "peach": "fruit", "olives": "fruit", "rice": "grain",
    "soybeans": "protein", "peanuts": "protein", "tofu": "protein", "tempeh": "protein", "miso": "protein", "soy_sauce": "protein",
    "beef_strips": "protein", "chicken_strips": "protein", "fish_fillet": "protein", "ground_beef": "protein", "ground_pork": "protein",
    "ground_lamb": "protein", "pork_belly": "protein", "beef_brisket": "protein", "bacon": "protein",
    "cheese": "dairy", "butter": "dairy", "chocolate_bar": "sweets", "white_chocolate_bar": "sweets", "caramel": "sweets",
    "cocoa_nibs": "sweets",
}
# Never give their group to what they season (a pinch of sugar or butter does not make a dish a sweet or a dairy food).
NO_SPREAD = {"minecraft:sugar", "butter", "salt", "minecraft:water_bucket"}
SPICE_IDS = {s[0] for s in ct.SPICES}
FLUID_GROUPS = {"cream": "dairy", "milk": "dairy", "soy_milk": "protein", "bone_stock": "protein", "citrus_juice": "fruit", "juice": "fruit"}
TAG_WORDS = [("grain", ("flour", "dough", "wheat", "grain", "rice", "bread")), ("protein", ("meat", "fish", "egg", "raw_beef", "raw_pork")),
             ("vegetable", ("vegetable", "potato", "mushroom", "crop")), ("fruit", ("fruit", "berry")),
             ("dairy", ("milk", "cheese", "dairy")), ("sweets", ("sugar", "honey", "chocolate", "candy"))]
SWEET_DISH = re.compile(r"cake|cookie|doughnut|brownie|blondie|pie|tart|candy|ice_cream|sorbet|fudge|truffle|toffee|lollipop|marshmallow|gummy|"
                        r"churro|caramel|baklava|eclair|cannoli|cream_puff|danish|cinnamon|strudel|jam|jelly|popsicle|fruit_leather|candied|palmier|"
                        r"turnover|flapjack|muffin|cupcake|shortbread|biscotti|chocolate|honey|curd|croissant_sweet|marmalade|raisins|gelato|soft_serve|shaved_ice|choc_ice|taffy|jawbreaker")
PRIORITY = ["sweets", "protein", "grain", "vegetable", "dairy", "fruit"]
SERVING_GROUPS = {"sliced_turkey": "protein,vegetable", "pot_roast_plate": "protein,vegetable,grain", "paella_portion": "grain,protein,vegetable",
                  "hot_pot_bowl": "protein,vegetable", "fondue_skewer": "dairy,grain,fruit", "sushi_sampler": "protein,grain,vegetable"}


def normalise(ident):
    return ident.split(":", 1)[1] if ident.startswith(MOD + ":") else ident


def load_recipes():
    """item id -> list of the input ids of every culinary recipe that makes it (minecraft: kept, ours without the namespace)."""
    made = {}
    for path in sorted((RECIPES).glob("*/culinary*/**/*.json")):
        data = json.loads(path.read_text(encoding="utf-8"))
        inputs, outputs = set(), set()

        def walk(node, in_result=False):
            if isinstance(node, dict):
                for key, value in node.items():
                    here = in_result or key in ("result", "results")
                    if isinstance(value, str):
                        if key == "id" and here:
                            outputs.add(normalise(value))
                        elif key in ("item", "tag", "fluid", "fluid_tag") and not here:
                            inputs.add(("tag:" if key == "tag" else "fluid:" if key.startswith("fluid") else "") + normalise(value))
                    else:
                        walk(value, here)
            elif isinstance(node, list):
                for value in node:
                    walk(value, in_result)

        walk(data)
        for out in outputs:
            made.setdefault(out, []).append(inputs)
    return made


def groups_of_input(token, resolve):
    if token.startswith("tag:"):
        name = token[4:].split(":", 1)[-1]
        return {g for g, words in TAG_WORDS if any(w in name for w in words)}
    if token.startswith("fluid:"):
        name = token[6:].split(":", 1)[-1]
        return {FLUID_GROUPS[k] for k in FLUID_GROUPS if name == k or name.endswith("_" + k)}
    if token in NO_SPREAD or token in SPICE_IDS or token == "salt":
        return set()
    return resolve(token)


def food_groups():
    made = load_recipes()
    memo = {}

    def resolve(item):
        if item in memo:
            return memo[item]
        memo[item] = set()  # a cycle gives nothing
        groups = set()
        if item in BASE:
            groups |= set(BASE[item].split(","))
        elif item in made:
            for inputs in made[item]:
                for token in inputs:
                    groups |= groups_of_input(token, resolve)
        if SWEET_DISH.search(item) and item in {d[0] for d in ct.ALL_DISHES}:
            groups.add("sweets")
        memo[item] = groups
        return groups

    result = {}
    for dish in [d[0] for d in ct.ALL_DISHES]:
        groups = set(SERVING_GROUPS[dish].split(",")) if dish in SERVING_GROUPS else resolve(dish)
        ordered = [g for g in PRIORITY if g in groups] if dish not in SERVING_GROUPS else [g for g in SERVING_GROUPS[dish].split(",")]
        if ordered:
            result[dish] = ordered[:3]
    for line in FOODS:  # tools/culinary/foods_table.py lines that name their groups
        if len(line) > 4 and "groups" in line[4]:
            result[line[0]] = line[4]["groups"].split(",")
    edible = set(ct.edible_ids())
    for item, spec in BASE.items():
        if item not in result and (item.startswith("minecraft:") or item in edible):
            result[item] = spec.split(",")
    return result


def write_groups():
    groups = food_groups()
    counts = {}
    for group in FOOD_GROUPS:
        values = sorted(item if ":" in item else mod(item) for item, gs in groups.items() if group in gs)
        write_json(TAGS / ("item/food_group/%s.json" % group), {"values": values})
        counts[group] = len(values)
    return counts, len(groups)


# ---- Tags ----------------------------------------------------------------------------------------------------------------

def tags():
    append_tag(DATA / "minecraft/tags/block/mineable/axe.json", [mod(f[0]) for f in FEASTS])


# ---- Lang ----------------------------------------------------------------------------------------------------------------

INFO = {
    "feast": ("A Feast is a placeable meal with six servings. Make one in a Plating Station from a Dinner Plate and four ingredients (Roast "
              "Turkey, Pot Roast, Paella Pan, Hot Pot, Fondue Set, Sushi Boat), then place it on any solid block. An empty-handed right "
              "click eats one serving when you are hungry (10 to 13 hunger, counted for Well Fed, the Food Journal and the "
              "Balanced Diet); a Dinner Plate takes a serving as an item instead. The last serving removes the block, and a redstone "
              "comparator or a Display Link reads the servings left. Servings never turn back into a Feast or an ingredient."),
    "feast_serving": ("One serving of a Feast. No recipe makes it: right click a placed Feast with a Dinner Plate to take one. It is a "
                      "Feast-tier food that counts for Well Fed, the Food Journal and the Balanced Diet."),
    "lunch_box": ("A tin box with nine slots for food. Sneak and right click to open it; a plain right click eats the first food inside, "
                  "one at a time, with its own eating time and effects (a bowl is handed back). Everything you eat from it counts for "
                  "Well Fed, the Food Journal and the Balanced Diet."),
    "thermos": ("A flask rack with nine slots for drinks. Sneak and right click to open it; a plain right click drinks the first drink inside, "
                "one at a time, with its own effects (the bottle or mug is handed back)."),
    "picnic_basket": ("A wicker basket with eighteen slots for food and drinks. Sneak and right click to open it; a plain right click "
                      "eats or drinks the first thing inside, one at a time, exactly as if you held it."),
    "food_journal": ("The Food Journal remembers every food of this mod that you have eaten, and keeps the list when you die. Right click "
                     "it to read it: found foods are in colour, the rest are dark. Foods you have not eaten yet say so on their tooltip. "
                     "25, 50, 100, 150 and 200 foods give a message, and the 100th also gives a cosmetic Chef's Hat. Nothing else is "
                     "rewarded: no items of value, no effects."),
    "chefs_hat": "A cosmetic hat, the only reward of the Food Journal (the 100th food). Right click to wear it. It gives no armour and no effect.",
    "balanced_diet": ("Balanced Diet: eat from four or more of the six food groups (fruit, vegetable, grain, protein, dairy, sweets) within your "
                      "last eight foods and you get the Balanced Diet effect for five minutes: level I at four groups, II at five, III at "
                      "six (+5%% speed and +1 armour per level). It stacks with Well Fed, which stays capped at IV. Every food's tooltip "
                      "lists its groups; a small overlay in the top left shows Well Fed, Balanced Diet and the groups you have covered "
                      "while either effect is active."),
}

FEAST_TEXT = {
    "roast_turkey": "Six servings of roast turkey. Made in a Plating Station.",
    "pot_roast": "Six servings of pot roast. Made in a Plating Station.",
    "paella_pan": "Six servings of paella. Made in a Plating Station.",
    "hot_pot": "Six servings of hot pot. Made in a Plating Station.",
    "fondue_set": "Six servings of cheese fondue. Made in a Plating Station.",
    "sushi_boat": "Six servings of sushi. Made in a Plating Station.",
}

ITEM_TEXT = {
    "lunch_box": "A tin box for food. Sneak and right click to open it; right click to eat the first food inside.",
    "thermos": "A flask rack for drinks. Sneak and right click to open it; right click to drink the first drink inside.",
    "picnic_basket": "A wicker basket for food and drinks. Sneak and right click to open it; right click to eat or drink the first thing inside.",
    "food_journal": "Right click to read every food you have eaten. 100 foods earn a cosmetic Chef's Hat.",
    "chefs_hat": "A cosmetic hat. Right click to wear it. The reward of 100 foods in the Food Journal.",
}

GROUP_NAMES = {"fruit": "Fruit", "vegetable": "Vegetables", "grain": "Grain", "protein": "Protein", "dairy": "Dairy", "sweets": "Sweets"}


def lang():
    L = {}
    for fid, name, serving, _, blurb in FEASTS:
        k = "block.%s.%s" % (MOD, fid)
        L[k] = name
        L[k + ".tooltip.summary"] = "%s %s" % (blurb, FEAST_TEXT[fid])
        L[k + ".tooltip.condition1"] = "When placed"
        L[k + ".tooltip.behaviour1"] = ("Right click with an empty hand to eat a serving; with a Dinner Plate to take one. "
                                        "Six servings, then the block is gone.")
        L["item.%s.%s" % (MOD, serving)] = title(serving)
        L["item.%s.%s.tooltip.summary" % (MOD, serving)] = "A serving of _%s_, taken from a placed Feast with a Dinner Plate." % name
        L["createevenmorerecipes.info.culinary2.feast"] = INFO["feast"]
    for ident, text in ITEM_TEXT.items():
        L["item.%s.%s" % (MOD, ident)] = {"lunch_box": "Lunch Box", "thermos": "Thermos", "picnic_basket": "Picnic Basket",
                                          "food_journal": "Food Journal", "chefs_hat": "Chef's Hat"}[ident]
        L["item.%s.%s.tooltip.summary" % (MOD, ident)] = text
    for key in ("feast_serving", "lunch_box", "thermos", "picnic_basket", "food_journal", "chefs_hat", "balanced_diet"):
        L["createevenmorerecipes.info.culinary2." + key] = INFO[key]
    L["effect.%s.balanced_diet" % MOD] = "Balanced Diet"
    L["createevenmorerecipes.balanced_diet.gain"] = "Balanced Diet %s: %s food groups in your last meals"
    L["createevenmorerecipes.packed.contents"] = "%s items inside"
    L["createevenmorerecipes.packed.hint.food"] = "Sneak + right click to open; right click to eat"
    L["createevenmorerecipes.packed.hint.drink"] = "Sneak + right click to open; right click to drink"
    L["createevenmorerecipes.packed.hint.both"] = "Sneak + right click to open; right click to eat or drink"
    L["createevenmorerecipes.food_info"] = "Restores %s hunger, %s saturation"
    L["createevenmorerecipes.food_groups"] = "Food groups:"
    for group, name in GROUP_NAMES.items():
        L["createevenmorerecipes.food_group.%s" % group] = name
    L["createevenmorerecipes.hud.well_fed"] = "Well Fed %s  %s"
    L["createevenmorerecipes.hud.balanced"] = "Balanced Diet %s  %s"
    L["createevenmorerecipes.hud.groups"] = "%s / %s groups"
    L["createevenmorerecipes.journal.title"] = "Food Journal"
    L["createevenmorerecipes.journal.count"] = "%s / %s foods"
    L["createevenmorerecipes.journal.new"] = "New for your Food Journal: %s (%s / %s)"
    L["createevenmorerecipes.journal.milestone"] = "Food Journal: %s different foods eaten!"
    L["createevenmorerecipes.journal.hat"] = "A tiny chef's hat falls out of the journal: your Chef's Hat!"
    L["createevenmorerecipes.journal.tooltip_new"] = "New for your Food Journal!"
    L["createevenmorerecipes.journal.unknown"] = "???"
    L["createevenmorerecipes.journal.next"] = "Next milestone: %s foods"
    L["createevenmorerecipes.journal.next_hat"] = "Next milestone: %s foods and a Chef's Hat"
    L["createevenmorerecipes.journal.done"] = "Every milestone reached"
    L["createevenmorerecipes.display_source.feast"] = "Feast"
    L["createevenmorerecipes.display_source.feast.servings"] = "Feast: %s of %s servings left"
    write_lang(L)


def main():
    textures()
    models()
    recipes()
    tags()
    counts, total = write_groups()
    lang()
    print("Culinary II dining: %d feasts, %d servings, %d container items; food groups %s over %d foods (min %d groups, %d ticks, "
          "journal %s hat at %d)" % (len(FEASTS), len(FEAST_DISHES), len(PACKED), counts, total, BALANCED_MIN_GROUPS, BALANCED_TICKS,
                                     JOURNAL_MILESTONES, HAT_MILESTONE))


if __name__ == "__main__":
    main()

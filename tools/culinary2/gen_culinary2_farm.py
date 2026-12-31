#!/usr/bin/env python3
"""Culinary II chat 1, Farm: ten crops, three berry bushes, four herbs, four spices, the Large Spice Rack, four staples and four farm
decor blocks (assets, loot, recipes, tags, lang and the generated Java shape table). Never hand-edit what it writes.

Usage (repo root, needs Pillow): python3 tools/culinary2/gen_culinary2_farm.py

Writes, all under src/main/resources/ (deterministic; a rerun leaves git status clean):
  textures/block/culinary/<plant>_stage0..3.png, textures/block/culinary/decor/farm_*.png, textures/item/culinary/<item>.png
  models/block/culinary/<plant>_stage0..3.json, large_spice_rack.json, decor/<piece>.json; models/item/*; blockstates/*
  loot_table/blocks/*; recipe/{milling,smelting,smoking,campfire_cooking,mixing}/culinary(2)/*, recipe/crafting/culinary2/*
  tags: minecraft crops / maintains_farmland / mineable/axe (appended), compostables data map (appended)
  lang: crops, bushes, spices, staples, decor, the Large Spice Rack, JEI info pages `createevenmorerecipes.info.culinary2.*`
  culinary2/farm/FarmPieces.java (generated: the boxes of the farm decor, model and collision shape in one)
The shared tags (`culinary_foods`, `culinary_seeds`, `culinary_spices`, `culinary_ingredients`) are written whole by gen_culinary_core.py /
gen_culinary_kitchen.py from `culinary_table.py`, which imports this update's rows from `culinary2_table.py`: run those two after this one.
Java mirrors: culinary2/farm/{FarmCrops,FarmBushes,FarmSpices,FarmFoods}.java; tools/check_food2.py compares them.
Numbers copied by hand into lang and the guide: milling 100 ticks (2 powder per Ginger / Bell Pepper, 1 flour per Soybean / Sweet
Potato), Peanut Butter 3 Peanuts + Salt -> 2, Tahini 3 Toasted Sesame + 250 mB Water -> 2, Turmeric 2 Ginger Powder + Black Pepper + Dandelion -> 2.
"""

import json
import random
import sys
from pathlib import Path

HERE = Path(__file__).resolve().parent
sys.path.insert(0, str(HERE))
sys.path.insert(0, str(HERE.parent / "culinary"))
from culinary_common import ASSETS, DATA, MOD, MODID_DATA, ROOT, append_tag, asset, mod, write_json, write_lang  # noqa: E402
from culinary2_table import (BUSH_ART2, BUSH_ITEM_COLOUR2, CROPS2, DECOR2, DECOR_RECIPES2, INGREDIENTS2, LARGE_RACK_SLOTS, NAMES2,  # noqa: E402
                             PERENNIALS2, PRODUCE_ART2, SPICES2)
import culinary_table  # noqa: E402
import gen_culinary_core as core  # noqa: E402
from gen_culinary_core import BTEX, ITEX  # noqa: E402
from gen_culinary_decor import faces as _faces, planks as _planks  # noqa: E402
from gen_culinary_kitchen import ing, out, water  # noqa: E402
from gen_culinary_bakery import mixing  # noqa: E402
from workshop_common import box, save_texture, write_model  # noqa: E402

# Recipes that share a grid get their signature item back when this script exits (tools/recipe_variants.py).
sys.path.insert(0, str(Path(__file__).resolve().parents[1]))
import recipe_variants  # noqa: E402,F401

JAVA = ROOT / "src/main/java/com/more_recipes/even_more_recipes/culinary2/farm/FarmPieces.java"
DECOR_TEX = "block/culinary/decor"
RECIPES = MODID_DATA / "recipe"


def title(ident):
    return NAMES2.get(ident) or culinary_table.title(ident)


def item_model(item_id, texture):
    core.item_model(item_id, texture)


# ---- Textures ------------------------------------------------------------------------------------------------------------

def bush_texture(bid, stage):
    kind, greens, accent = BUSH_ART2[bid]
    img = core.new_image()
    h = [5, 8, 11, 14][stage]
    rnd = random.Random("%s%d" % (bid, stage))
    if kind == "berry":
        for y in range(16 - h, 16):
            span = 3 + int((y - (16 - h)) * (6.5 / max(h, 1)))
            for x in range(8 - span, 8 + span):
                if rnd.random() < 0.9:
                    core.put(img, x, y, greens[rnd.randrange(3)])
        if stage >= 2:
            fruit = accent if stage == 3 else (170, 190, 90)
            for _ in range(7):
                x, y = rnd.randrange(3, 13), rnd.randrange(16 - h + 2, 15)
                core.circle(img, x, y, 1.2, fruit, core.shade(fruit, 0.55))
    else:
        for sx in (3, 5, 7, 9, 11, 13):
            top = 16 - max(3, h - rnd.randrange(0, 3))
            for y in range(top, 16):
                core.put(img, sx, y, greens[0] if y % 3 else greens[1])
            for y in range(top, 16, 2):
                core.put(img, sx - 1, y, greens[rnd.randrange(3)])
                core.put(img, sx + 1, y + 1 if y + 1 < 16 else y, greens[rnd.randrange(3)])
            if stage == 3:
                core.put(img, sx, top - 1 if top > 0 else top, accent)
    return img


def berry_item(bid):
    img = core.new_image()
    colour = BUSH_ITEM_COLOUR2[{"strawberry_bush": "strawberry", "blueberry_bush": "blueberries", "raspberry_bush": "raspberries"}[bid]]
    leaf = (62, 128, 52)
    if bid == "strawberry_bush":
        core.circle(img, 8, 9.5, 4.6, colour, core.shade(colour, 0.45))
        for x, y in ((6, 8), (9, 8), (7, 11), (10, 11), (8, 9)):
            core.put(img, x, y, (250, 224, 130))
        for x, y in ((5, 4), (7, 3), (9, 3), (11, 4), (8, 4)):
            core.put(img, x, y, leaf)
    elif bid == "blueberry_bush":
        for cx, cy in ((5, 9), (10, 9), (7.5, 5.5), (7.5, 11.5)):
            core.circle(img, cx, cy, 2.4, colour, core.shade(colour, 0.45))
            core.put(img, int(cx) - 1, int(cy) - 1, core.lighten(colour, 1.6))
            core.put(img, int(cx), int(cy), core.shade(colour, 0.5))
    else:
        for cx, cy in ((5, 9), (8, 7), (11, 9), (6.5, 12), (9.5, 12), (8, 10), (8, 4)):
            core.circle(img, cx, cy, 1.9, colour, core.shade(colour, 0.5))
            core.put(img, int(cx) - 1, int(cy) - 1, core.lighten(colour, 1.5))
        core.put(img, 8, 2, leaf)
        core.put(img, 9, 2, leaf)
    return img


def jar_or_flour(shape, base, accent):
    if shape == "jar":
        return core.paint(core.JAR, core.item_palette(base, F=base, C=accent, D=core.shade(base, 0.75), H=core.lighten(base)))
    return core.paint(core.POUCH, core.item_palette(base, P=base, S=accent, A=core.shade(accent, 0.6)))


def soil_texture():
    img, rnd = core.new_image(), random.Random("farm_soil")
    for y in range(16):
        for x in range(16):
            core.put(img, x, y, core.shade((92, 62, 38), 0.8 + rnd.random() * 0.4))
    return img


def leaf_texture():
    img, rnd = core.new_image(), random.Random("farm_leaf")
    greens = [(48, 112, 44), (66, 138, 56), (92, 164, 70)]
    for y in range(16):
        for x in range(16):
            core.put(img, x, y, greens[rnd.randrange(3)])
    return img


def produce_texture():
    img, rnd = core.new_image(), random.Random("farm_produce")
    for y in range(16):
        for x in range(16):
            core.put(img, x, y, core.shade((88, 132, 56), 0.8 + rnd.random() * 0.3))
    for colour in ((206, 44, 36), (122, 62, 130), (236, 164, 46), (196, 210, 120), (96, 170, 72)):
        for _ in range(7):
            x, y = rnd.randrange(1, 15), rnd.randrange(1, 15)
            core.circle(img, x, y, 1.6, colour, core.shade(colour, 0.55))
    return img


def textures():
    for spec in CROPS2:
        for stage in range(4):
            save_texture("%s/%s_plant_stage%d" % (BTEX, spec[0], stage), core.crop_texture(spec, stage))
    for bid, *_ in PERENNIALS2:
        for stage in range(4):
            save_texture("%s/%s_stage%d" % (BTEX, bid, stage), bush_texture(bid, stage))
    template = {"round": core.ROUND, "long": core.LONG, "bulb": core.BULB, "leaf": core.LEAF, "pile": core.PILE}
    for spec in CROPS2:
        cid, seed, produce = spec[0], spec[1], spec[2]
        shape, override = PRODUCE_ART2[produce]
        colour = override or spec[10]
        extra = {"S": (62, 122, 52)}
        if shape == "bulb":
            extra["R"] = (214, 200, 170)
        save_texture("%s/%s" % (ITEX, produce), core.paint(template[shape], core.item_palette(colour, **extra)))
        if seed != produce:
            save_texture("%s/%s" % (ITEX, seed), core.paint(core.POUCH, core.item_palette(spec[10], S=spec[10], A=core.shade(spec[10], 0.5))))
    for bid, cuttings, produce, edible in PERENNIALS2:
        leaf = BUSH_ART2[bid][1][1]
        save_texture("%s/%s" % (ITEX, cuttings), core.paint(core.CUTTING, core.item_palette(leaf, S=(118, 82, 50))))
        if edible:
            save_texture("%s/%s" % (ITEX, produce), berry_item(bid))
        else:
            save_texture("%s/%s" % (ITEX, produce), core.paint(core.LEAF, core.item_palette(BUSH_ITEM_COLOUR2[produce])))
    for sid, colour, _ in SPICES2:
        save_texture("%s/%s" % (ITEX, sid), core.paint(core.JAR, core.item_palette(colour)))
    for ident, shape, (base, accent), _ in INGREDIENTS2:
        save_texture("%s/%s" % (ITEX, ident), jar_or_flour(shape, base, accent))
    save_texture(DECOR_TEX + "/farm_wood", _planks((196, 152, 96), "farm_wood", 0.84))
    save_texture(DECOR_TEX + "/farm_dark", _planks((96, 62, 40), "farm_dark", 0.8))
    save_texture(DECOR_TEX + "/farm_soil", soil_texture())
    save_texture(DECOR_TEX + "/farm_leaf", leaf_texture())
    save_texture(DECOR_TEX + "/farm_produce", produce_texture())


# ---- Models, blockstates ---------------------------------------------------------------------------------------------------

def decor_model(boxes):
    keys = sorted({b[-1] for b in boxes})
    return {"parent": "minecraft:block/block", "textures": {**{k: mod("%s/farm_%s" % (DECOR_TEX, k)) for k in keys},
                                                           "particle": mod("%s/farm_%s" % (DECOR_TEX, boxes[0][-1]))},
            "elements": [_element(b) for b in boxes]}


def _fmt(v):
    return int(v) if float(v) == int(v) else v


def _element(b):
    x0, y0, z0, x1, y1, z1, key = b
    return {"from": [_fmt(x0), _fmt(y0), _fmt(z0)], "to": [_fmt(x1), _fmt(y1), _fmt(z1)],
            "faces": _faces(*[_fmt(v) for v in b[:6]], key)}


def large_rack_model():
    wood, jars = "#wood", "#jars"
    elements = [
        box((0, 0, 14), (16, 16, 16), wood, name="back"),
        box((0, 0, 11), (1, 16, 16), wood, name="post_west"),
        box((15, 0, 11), (16, 16, 16), wood, name="post_east"),
    ]
    for i, y in enumerate((0, 5, 10, 15)):
        elements.append(box((1, y, 11), (15, y + 1, 16), wood, name="board_%d" % i))
    for row, y in enumerate((1, 6, 11)):
        for i in range(5):
            x = 1.2 + i * 2.9
            band = (i + row * 2) % 5
            u0 = [0, 3, 6, 9, 12][band]
            side = [u0, 4, u0 + 3, 9]
            elements.append(box((x, y, 11.5), (x + 2.6, y + 4, 14.5), jars,
                                uv={"north": side, "south": side, "east": side, "west": side, "up": [u0, 0, u0 + 3, 3],
                                    "down": [u0, 0, u0 + 3, 3]}, name="jar_%d_%d" % (row, i)))
    return {"parent": "minecraft:block/block",
            "textures": {"wood": mod("%s/spice_rack" % BTEX), "jars": mod("%s/spice_rack_jars" % BTEX),
                         "particle": mod("%s/spice_rack" % BTEX)},
            "elements": elements}


def models():
    plants = ["%s_plant" % c[0] for c in CROPS2] + [p[0] for p in PERENNIALS2]
    for plant in plants:
        for stage in range(4):
            write_model("block/culinary/%s_stage%d" % (plant, stage), {
                "parent": "minecraft:block/crop", "render_type": "minecraft:cutout",
                "textures": {"crop": mod("%s/%s_stage%d" % (BTEX, plant, stage))}})
        asset("blockstates/%s.json" % plant, {"variants": {
            "age=%d" % i: {"model": mod("block/culinary/%s_stage%d" % (plant, i))} for i in range(4)}})
    for spec in CROPS2:
        item_model(spec[2], "%s/%s" % (ITEX, spec[2]))
        if spec[1] != spec[2]:
            item_model(spec[1], "%s/%s" % (ITEX, spec[1]))
    for bid, cuttings, produce, _ in PERENNIALS2:
        item_model(cuttings, "%s/%s" % (ITEX, cuttings))
        item_model(produce, "%s/%s" % (ITEX, produce))
    for sid, _, _ in SPICES2:
        item_model(sid, "%s/%s" % (ITEX, sid))
    for ident, *_ in INGREDIENTS2:
        item_model(ident, "%s/%s" % (ITEX, ident))
    write_model("block/culinary/large_spice_rack", large_rack_model())
    asset("blockstates/large_spice_rack.json", {"variants": {
        "facing=%s" % f: ({"model": mod("block/culinary/large_spice_rack")} if y == 0 else
                          {"model": mod("block/culinary/large_spice_rack"), "y": y})
        for f, y in (("north", 0), ("east", 90), ("south", 180), ("west", 270))}})
    asset("models/item/large_spice_rack.json", {"parent": mod("block/culinary/large_spice_rack")})
    for pid, (_, boxes, _) in DECOR2.items():
        write_json(ASSETS / ("models/block/culinary/decor/%s.json" % pid), decor_model(boxes))
        model_id = mod("block/culinary/decor/" + pid)
        asset("blockstates/%s.json" % pid, {"variants": {"": {"model": model_id}}})
        asset("models/item/%s.json" % pid, {"parent": model_id})


# ---- Loot ----------------------------------------------------------------------------------------------------------------

def loot():
    core.loot_tables(CROPS2, PERENNIALS2, rack=False)
    for block in ["large_spice_rack"] + list(DECOR2):
        write_json(MODID_DATA / ("loot_table/blocks/%s.json" % block), core.loot(block, [
            {"rolls": 1.0, "bonus_rolls": 0.0, "conditions": core.survives(),
             "entries": [{"type": "minecraft:item", "name": mod(block)}]}]))


# ---- Recipes -------------------------------------------------------------------------------------------------------------

def cooking(kind, name, source, result, time, xp):
    write_json(RECIPES / ("%s/culinary2/%s.json" % (kind, name)), {
        "type": "minecraft:" + kind, "category": "food", "cookingtime": time, "experience": xp,
        "ingredient": {"item": mod(source)}, "result": {"id": mod(result)}})


def recipes():
    for src, res, count in (("ginger", "ginger_powder", 2), ("bell_pepper", "paprika", 2), ("soybeans", "soy_flour", 1),
                            ("sweet_potato", "sweet_potato_flour", 1)):
        write_json(RECIPES / ("milling/culinary/%s.json" % res), {
            "type": "create:milling", "ingredients": [{"item": mod(src)}], "processing_time": 100,
            "results": [{"id": mod(res), "count": count}]})
    cooking("smelting", "toasted_sesame", "sesame_seeds", "toasted_sesame", 100, 0.1)
    cooking("smoking", "toasted_sesame", "sesame_seeds", "toasted_sesame", 50, 0.1)
    cooking("campfire_cooking", "toasted_sesame", "sesame_seeds", "toasted_sesame", 300, 0.1)
    mixing("turmeric_powder", ["ginger_powder", "ginger_powder", "black_pepper", "m:dandelion"], [("turmeric_powder", 2)])
    mixing("peanut_butter", ["peanuts", "peanuts", "peanuts", "salt"], [("peanut_butter", 2)])
    mixing("tahini", ["toasted_sesame", "toasted_sesame", "toasted_sesame"], [("tahini", 2)], fluid_ingredients=[water(250)])
    write_json(RECIPES / "crafting/culinary2/large_spice_rack.json", {
        "type": "minecraft:crafting_shaped", "category": "misc", "pattern": ["RR", "PP"],
        "key": {"R": {"item": mod("spice_rack")}, "P": {"tag": "minecraft:planks"}},
        "result": {"count": 1, "id": mod("large_spice_rack")}})
    for rid, (count, pattern, key) in DECOR_RECIPES2.items():
        write_json(RECIPES / ("crafting/culinary2/%s.json" % rid), {
            "type": "minecraft:crafting_shaped", "category": "misc", "pattern": pattern, "key": key,
            "result": {"count": count, "id": mod(rid)}})


# ---- Tags, compost ---------------------------------------------------------------------------------------------------------

def tags():
    plants = [mod("%s_plant" % c[0]) for c in CROPS2]
    append_tag(DATA / "minecraft/tags/block/crops.json", plants + [mod(p[0]) for p in PERENNIALS2])
    append_tag(DATA / "minecraft/tags/block/maintains_farmland.json", plants)
    append_tag(DATA / "minecraft/tags/block/mineable/axe.json", [mod("large_spice_rack")] + [mod(p) for p in DECOR2])
    chances = {}
    for spec in CROPS2:
        chances[mod(spec[1])] = 0.3
        chances[mod(spec[2])] = 0.5 if spec[3] else 0.4
    for _, cuttings, produce, edible in PERENNIALS2:
        chances[mod(cuttings)] = 0.3
        chances[mod(produce)] = 0.5
    path = DATA / "neoforge/data_maps/item/compostables.json"
    data = json.loads(path.read_text(encoding="utf-8"))
    for k, v in chances.items():
        data["values"].setdefault(k, {"chance": v})
    write_json(path, data)


# ---- Java -------------------------------------------------------------------------------------------------------------------

def java():
    lines = []
    for pid, (_, boxes, _) in DECOR2.items():
        rows = ",\n".join("            {%s}" % ", ".join(str(_fmt(v)) for v in b[:6]) for b in boxes)
        lines.append('        new DiningPieces.Piece("%s", false, false, new double[][] {\n%s})' % (pid, rows))
    text = '''package com.more_recipes.even_more_recipes.culinary2.farm;

import java.util.List;

import com.more_recipes.even_more_recipes.culinary.decor.DiningPieces;

/**
 * GENERATED by tools/culinary2/gen_culinary2_farm.py (never hand-edit): the boxes of the farm decor, in 1/16 blocks. The same boxes are
 * the models, so the collision shape and the picture cannot drift. Used with the dining decor's {@code DiningBlock}.
 */
public final class FarmPieces {

    public static final List<DiningPieces.Piece> ALL = List.of(
%s);

    private FarmPieces() {}
}
''' % ",\n".join(lines)
    JAVA.parent.mkdir(parents=True, exist_ok=True)
    JAVA.write_text(text, encoding="utf-8")


# ---- Lang ------------------------------------------------------------------------------------------------------------------

INFO = {
    "berry_bush": ("Berry bushes bear fruit again and again. Plant the cuttings on farmland or dirt; a ripe bush gives 2 to 3 "
                   "berries when you right click it and grows back from stage 1. A Crop Harvester picks it without uprooting it. "
                   "Farmers sell the cuttings."),
    "herb_bush": ("Herbs (Basil, Mint, Rosemary, Thyme) grow like the Tea Bush: plant the cuttings on farmland or dirt and right "
                  "click a ripe plant to pick it, it grows back from stage 1. Herbs are not eaten; keep them in a Spice Rack or "
                  "a Pantry Cabinet for the recipes of later updates."),
    "spices": ("A spice for the kitchen. Ginger Powder and Paprika come from a Millstone (2 each), Turmeric Powder from a Mixer, "
               "Toasted Sesame from a Furnace, Smoker or Campfire. Keep them in a Spice Rack."),
    "large_spice_rack": ("Holds 18 stacks of spices, herbs and salt, and nothing else: twice the Spice Rack. Right click with a spice "
                         "to store it, with an empty hand to list the contents, sneak to take the last stack. Hoppers, chutes and "
                         "belts can fill and empty it, and a comparator reads how full it is."),
    "staples": ("A kitchen staple. Soy Flour and Sweet Potato Flour come from a Millstone, Peanut Butter from a Mixer (3 Peanuts "
                "and Salt make 2) and Tahini from a Mixer (3 Toasted Sesame and Water make 2). Staples are ingredients, not food."),
    "farm_decor": ("Farm decoration made from planks, dirt and flower pots. Pure decoration: it has no recipe use and "
                   "nothing sits on it."),
}


def lang():
    L = {}
    core.crop_lang(L, CROPS2, PERENNIALS2)
    for sid, _, how in SPICES2:
        L["item.%s.%s" % (MOD, sid)] = title(sid)
        L["item.%s.%s.tooltip.summary" % (MOD, sid)] = "A spice for the kitchen. " + how
    for ident, _, _, how in INGREDIENTS2:
        L["item.%s.%s" % (MOD, ident)] = title(ident)
        L["item.%s.%s.tooltip.summary" % (MOD, ident)] = "A kitchen staple. " + how
    for bid, _, produce, edible in PERENNIALS2:
        if not edible:
            L["item.%s.%s.tooltip.summary" % (MOD, produce)] = "A fresh herb. Keep it in a _Spice Rack_ for later recipes."
    k = "block.%s.large_spice_rack" % MOD
    L[k] = "Large Spice Rack"
    L[k + ".tooltip.summary"] = "A full-height wall shelf for _spices and herbs_ (%d slots, spices, herbs and salt only)." % LARGE_RACK_SLOTS
    L[k + ".tooltip.condition1"] = "When used"
    L[k + ".tooltip.behaviour1"] = ("Right click with spices to put them in, with an empty hand to list them, sneak with an empty "
                                    "hand to take the last stack. Hoppers, chutes and belts can fill and empty it.")
    for pid, (name, _, blurb) in DECOR2.items():
        k = "block.%s.%s" % (MOD, pid)
        L[k] = name
        L[k + ".tooltip.summary"] = "%s _Decoration only_: it has no recipe use and nothing sits on it." % blurb
        L[k + ".tooltip.condition1"] = "When placed"
        L[k + ".tooltip.behaviour1"] = "It stands on any block. Part of the farm decor set."
    for key, text in INFO.items():
        L["createevenmorerecipes.info.culinary2." + key] = text
    write_lang(L)


def main():
    textures()
    models()
    loot()
    recipes()
    tags()
    java()
    lang()
    print("Culinary II farm: %d crops, %d bushes, %d spices, %d staples, %d decor blocks" % (
        len(CROPS2), len(PERENNIALS2), len(SPICES2), len(INGREDIENTS2), len(DECOR2)))


if __name__ == "__main__":
    main()

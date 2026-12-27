#!/usr/bin/env python3
"""Culinary II chat 6, Industrial Kitchen: the Dishwasher, the Dirty Plate, the Refrigerator, the kitchen decor II (Range Hood, Stove, Prep
Counter, Hanging Pot Rack) and the `plated_meals` item tag. (The Dairy & Cannery Plant and the Compressed / Supercompressed twins of the
13 Culinary II stations are written by tools/multiblocks/gen_multiblocks.py, tools/culinary/gen_culinary_twins.py and
tools/supercompressed/gen_supercompressed.py.) Never hand-edit what it writes. Needs Pillow; a rerun leaves git status clean.

Usage (repo root): python3 tools/culinary2/gen_culinary2_kitchen.py   (run it AFTER gen_culinary2_world.py / gen_culinary2_dining.py and the
other recipe generators: it reads every `recipe/dish_plating/**` result for the tag)

Writes:
- textures/block/culinary/dishwasher_{front,side,top}.png, textures/block/culinary/decor/{refrigerator_*,kitchen_*}.png, textures/item/culinary/dirty_plate.png
- models/block/dishwasher/{block,shaft,item}.json, models/item/{dishwasher,dirty_plate,<decor>}.json, blockstates, loot tables
- models/block/culinary/decor/{refrigerator,<decor piece>}.json
- recipe/dishwashing/culinary2/, recipe/crafting/culinary/dishwasher.json (a station), recipe/crafting/culinary2/{refrigerator,<decor>}.json
- tags: mineable/pickaxe and mineable/axe (appended), item tag `plated_meals` (written whole)
- lang: the machine and blocks, tooltips, JEI info pages, the Dirty Plate, the warm-fridge message
- culinary2/industrial/IndustrialPieces.java (generated: the boxes of the kitchen decor II, model and collision shape in one)
The Java mirrors: culinary2/industrial/Industrial.java (+ the last row of culinary/kitchen/Station.java), RefrigeratorBlockEntity (27 slots).
Numbers copied by hand into lang and the guide: dishwashing 3 s for 1 plate with 50 mB of Water, 4 s for 2 plates with 100 mB; the Refrigerator
has 27 slots and takes input only beside a Cold Plate at CHILLED or colder.
"""

import json
import random
import sys
from pathlib import Path

HERE = Path(__file__).resolve().parent
sys.path.insert(0, str(HERE))
sys.path.insert(0, str(HERE.parent / "culinary"))
sys.path.insert(0, str(HERE.parent / "workshop"))
sys.path.insert(0, str(HERE.parent / "fluids2"))
from PIL import Image  # noqa: E402
from culinary_common import ASSETS, DATA, MOD, MODID_DATA, ROOT, append_tag, asset, mod, write_json, write_lang  # noqa: E402
from culinary2_table import (DISHWASHING, FEAST_DISHES, FEASTS, KITCHEN_DECOR2, KITCHEN_DECOR_RECIPES2, KITCHEN_STATIONS,  # noqa: E402
                             REFRIGERATOR_SLOTS)
from foods_table import FOODS  # noqa: E402
from culinary_art import dots, line, metal, rect, shade  # noqa: E402
from gen_culinary2_pressing import faces, processing  # noqa: E402
from gen_culinary_kitchen import station_model, water  # noqa: E402
import gen_culinary_decor as decor  # noqa: E402
from workshop_common import box, save_texture  # noqa: E402

JAVA = ROOT / "src/main/java/com/more_recipes/even_more_recipes/culinary2/industrial/IndustrialPieces.java"
RECIPES = MODID_DATA / "recipe"
TAGS = DATA / MOD / "tags"
DECOR_TEX = "block/culinary/decor"
ITEM_TEX = ASSETS / "textures/item/culinary"
TEXT = ASSETS / "textures"


# ---- Textures ------------------------------------------------------------------------------------------------------------

def machine_textures():
    out_ = {}
    steel = (226, 230, 236)
    out_["dishwasher_side"] = metal(steel, 301)
    front = metal(steel, 302)
    rect(front, 3, 3, 12, 9, shade(steel, 0.55))
    rect(front, 4, 4, 11, 8, (60, 84, 118))
    line(front, 5, 5, 8, 5, (150, 184, 220))
    dots(front, [(6, 7), (9, 6), (10, 7)], (210, 232, 250))
    rect(front, 3, 11, 12, 11, shade(steel, 0.6))
    dots(front, [(4, 13), (6, 13)], (84, 200, 120))
    dots(front, [(11, 13)], (210, 70, 60))
    out_["dishwasher_front"] = front
    top = metal(shade(steel, 1.04), 303)
    rect(top, 3, 3, 12, 12, shade(steel, 0.78))
    for x in range(4, 12, 2):
        line(top, x, 4, x, 11, (176, 182, 190))
    for y in (5, 8, 11):
        line(top, 4, y, 11, y, (150, 156, 166))
    out_["dishwasher_top"] = top
    return out_


def noise_tex(base, name, spread):
    im, rnd = decor.img(), random.Random(name)
    for y in range(16):
        for x in range(16):
            decor.px(im, x, y, decor.shade(base, 1 - spread / 2 + rnd.random() * spread))
    return im


def steel_tex():
    im, rnd = decor.img(), random.Random("kitchen_steel")
    for y in range(16):
        f = 0.96 + (y % 3) * 0.02
        for x in range(16):
            decor.px(im, x, y, decor.shade((190, 196, 204), f + rnd.random() * 0.05))
    return im


def board_tex():
    im, rnd = decor.img(), random.Random("kitchen_board")
    for y in range(16):
        for x in range(16):
            c = decor.shade((212, 168, 104), 0.9 + rnd.random() * 0.12)
            if x % 4 == 3:
                c = decor.shade(c, 0.78)
            decor.px(im, x, y, c)
    return im


def burner_tex():
    im = noise_tex((46, 46, 52), "kitchen_burner", 0.1)
    for r, c in ((7.2, (30, 30, 34)), (5.6, (92, 92, 100)), (4.2, (36, 36, 40)), (2.6, (92, 92, 100)), (1.4, (24, 24, 28))):
        for y in range(16):
            for x in range(16):
                if (x - 7.5) ** 2 + (y - 7.5) ** 2 <= r * r:
                    decor.px(im, x, y, c)
    return im


def glass_tex():
    im = noise_tex((34, 40, 52), "kitchen_glass", 0.08)
    for i in range(3, 9):
        decor.px(im, i + 1, 13 - i, (110, 130, 160))
    return im


def fridge_textures():
    white = (238, 242, 246)
    side = noise_tex(white, "fridge_side", 0.05)
    for y in range(16):
        decor.px(side, 0, y, decor.shade(white, 0.8))
        decor.px(side, 15, y, decor.shade(white, 0.8))
    top = noise_tex(decor.shade(white, 1.0), "fridge_top", 0.05)
    for x in range(16):
        decor.px(top, x, 0, decor.shade(white, 0.8))
        decor.px(top, x, 15, decor.shade(white, 0.8))
    front = noise_tex(white, "fridge_front", 0.04)
    for x in range(16):
        decor.px(front, x, 6, decor.shade(white, 0.62))
        decor.px(front, x, 7, decor.shade(white, 0.9))
    for y in range(16):
        decor.px(front, 0, y, decor.shade(white, 0.8))
        decor.px(front, 15, y, decor.shade(white, 0.8))
    for y in (2, 3, 4):
        decor.px(front, 12, y, (92, 98, 108))
    for y in (9, 10, 11, 12):
        decor.px(front, 12, y, (92, 98, 108))
    for x, y in ((3, 3), (4, 3)):
        decor.px(front, x, y, (120, 190, 230))  # a small blue "cold" tag
    return side, top, front


def dirty_plate():
    base = Image.open(ITEM_TEX / "dinner_plate.png").convert("RGBA")
    rnd = random.Random("dirty_plate")
    px = base.load()
    spots = []
    for y in range(16):
        for x in range(16):
            if px[x, y][3] > 0 and rnd.random() < 0.27:
                spots.append((x, y))
    for x, y in spots:
        colour = rnd.choice(((126, 82, 44), (170, 112, 56), (96, 120, 52), (190, 150, 70)))
        px[x, y] = colour + (255,)
    return base


def textures():
    for tex, im in machine_textures().items():
        save_texture("block/culinary/" + tex, im)
    decor.save("kitchen_steel", steel_tex())
    decor.save("kitchen_dark", noise_tex((50, 52, 58), "kitchen_dark", 0.12))
    decor.save("kitchen_wood", decor.planks((176, 134, 84), "kitchen_wood", 0.8))
    decor.save("kitchen_board", board_tex())
    decor.save("kitchen_burner", burner_tex())
    decor.save("kitchen_glass", glass_tex())
    decor.save("kitchen_light", noise_tex((255, 244, 188), "kitchen_light", 0.05))
    decor.save("kitchen_copper", noise_tex((196, 114, 64), "kitchen_copper", 0.18))
    decor.save("kitchen_iron", noise_tex((92, 94, 100), "kitchen_iron", 0.12))
    side, top, front = fridge_textures()
    decor.save("refrigerator_side", side)
    decor.save("refrigerator_top", top)
    decor.save("refrigerator_front", front)
    ITEM_TEX.mkdir(parents=True, exist_ok=True)
    save_texture("item/culinary/dirty_plate", dirty_plate())


# ---- Models --------------------------------------------------------------------------------------------------------------

def dishwasher_elements():
    return [box([1, 3, 1], [15, 13, 15], faces(), name="body"),
            box([0, 13, 0], [16, 15, 16], faces("#side", "#side", "#top"), name="worktop"),
            box([5, 15, 5], [11, 16, 11], faces("#side", "#side", "#top"), name="rack")]


def _fmt(v):
    return int(v) if float(v) == int(v) else v


def _element(b):
    x0, y0, z0, x1, y1, z1, key = b
    return {"from": [_fmt(x0), _fmt(y0), _fmt(z0)], "to": [_fmt(x1), _fmt(y1), _fmt(z1)],
            "faces": decor.faces(*[_fmt(v) for v in b[:6]], key)}


def decor_model(boxes):
    keys = sorted({b[-1] for b in boxes})
    model = {"parent": "minecraft:block/block",
             "textures": {**{k: mod("%s/kitchen_%s" % (DECOR_TEX, k)) for k in keys}, "particle": mod("%s/kitchen_%s" % (DECOR_TEX, boxes[0][-1]))},
             "elements": [_element(b) for b in boxes]}
    if "glass" in keys:
        model["render_type"] = "minecraft:cutout"
    return model


def models():
    station_model("dishwasher", dishwasher_elements())
    for pid, (_, facing, _, boxes, _) in KITCHEN_DECOR2.items():
        write_json(ASSETS / ("models/block/culinary/decor/%s.json" % pid), decor_model(boxes))
        model_id = mod("block/culinary/decor/" + pid)
        asset("blockstates/%s.json" % pid, decor.facing_state(model_id) if facing else {"variants": {"": {"model": model_id}}})
        asset("models/item/%s.json" % pid, {"parent": model_id})
        decor.loot(pid)
    asset("models/block/culinary/decor/refrigerator.json", {
        "parent": "minecraft:block/orientable",
        "textures": {"front": mod(DECOR_TEX + "/refrigerator_front"), "side": mod(DECOR_TEX + "/refrigerator_side"),
                     "top": mod(DECOR_TEX + "/refrigerator_top")}})
    asset("blockstates/refrigerator.json", decor.facing_state(mod("block/culinary/decor/refrigerator")))
    asset("models/item/refrigerator.json", {"parent": mod("block/culinary/decor/refrigerator")})
    decor.loot("refrigerator")
    asset("models/item/dirty_plate.json", {"parent": "minecraft:item/generated", "textures": {"layer0": mod("item/culinary/dirty_plate")}})


# ---- Recipes ---------------------------------------------------------------------------------------------------------------

def plated_meals():
    """Every result of a Plating Station recipe (the Feast blocks excluded: they are placed, not eaten) plus the Feast portions."""
    # Placeable feasts of foods_table.py: the block is not eaten, its serving is (and hands the plate back)
    placed = [line for line in FOODS if len(line) > 4 and line[4].get("servings") == "feast"]
    feast_blocks = {f[0] for f in FEASTS} | {line[4]["block"] for line in placed}
    found = set()
    for path in sorted((RECIPES / "dish_plating").rglob("*.json")):
        for res in json.loads(path.read_text(encoding="utf-8")).get("results", []):
            name = res["id"].split(":")[1]
            if name not in feast_blocks:
                found.add(name)
    found |= {d[0] for d in FEAST_DISHES} | {line[0] for line in placed}
    return sorted(found)


def recipes():
    for name_, plates, mb, back, ticks in DISHWASHING:
        processing("dishwashing", name_, ["dirty_plate"] * plates, [("dinner_plate", back)], ticks, fluid=water(mb))
    for rid, (count, pattern, key) in KITCHEN_DECOR_RECIPES2.items():
        write_json(RECIPES / ("crafting/culinary2/%s.json" % rid), {
            "type": "minecraft:crafting_shaped", "category": "misc", "pattern": pattern, "key": key,
            "result": {"count": count, "id": mod(rid)}})
    write_json(RECIPES / "crafting/culinary/dishwasher.json", {
        "type": "minecraft:crafting_shaped", "category": "misc", "pattern": ["SGS", "SMS", "SCS"],
        "key": {"S": {"item": "create:brass_sheet"}, "G": {"item": "minecraft:glass"}, "M": {"item": "create:precision_mechanism"},
                "C": {"item": "create:brass_casing"}},
        "result": {"count": 1, "id": mod("dishwasher")}})
    write_json(RECIPES / "crafting/culinary2/refrigerator.json", {
        "type": "minecraft:crafting_shaped", "category": "misc", "pattern": ["III", "IPI", "ICI"],
        "key": {"I": {"item": "minecraft:iron_ingot"}, "P": {"item": mod("pantry_cabinet")}, "C": {"item": mod("cold_plate")}},
        "result": {"count": 1, "id": mod("refrigerator")}})


def tags():
    metal_ids = [mod("dishwasher"), mod("refrigerator")] + [mod(p) for p, d in KITCHEN_DECOR2.items() if d[2]]
    wood_ids = [mod(p) for p, d in KITCHEN_DECOR2.items() if not d[2]]
    append_tag(DATA / "minecraft/tags/block/mineable/pickaxe.json", metal_ids)
    append_tag(DATA / "minecraft/tags/block/mineable/axe.json", wood_ids)
    write_json(TAGS / "item/plated_meals.json", {"values": [mod(n) for n in plated_meals()]})


# ---- Java ------------------------------------------------------------------------------------------------------------------

def java():
    rows = []
    for pid, (_, facing, metal_flag, boxes, _) in KITCHEN_DECOR2.items():
        body = ",\n".join("            {%s}" % ", ".join(str(_fmt(v)) for v in b[:6]) for b in boxes)
        rows.append('        new DiningPieces.Piece("%s", %s, %s, new double[][] {\n%s})' % (pid, str(facing).lower(), str(metal_flag).lower(), body))
    text = '''package com.more_recipes.even_more_recipes.culinary2.industrial;

import java.util.List;

import com.more_recipes.even_more_recipes.culinary.decor.DiningPieces;

/**
 * GENERATED by tools/culinary2/gen_culinary2_kitchen.py (never hand-edit): the boxes of the kitchen decor II, in 1/16 blocks, facing north.
 * The same boxes are the models, so the collision shape and the picture cannot drift. Used with the dining decor's {@code DiningBlock}
 * ({@code facing} pieces get a facing property, {@code ceramic} here means metal: pickaxe and metal sound).
 */
public final class IndustrialPieces {

    public static final List<DiningPieces.Piece> ALL = List.of(
%s);

    private IndustrialPieces() {}
}
''' % ",\n".join(rows)
    JAVA.parent.mkdir(parents=True, exist_ok=True)
    JAVA.write_text(text, encoding="utf-8")


# ---- Lang ------------------------------------------------------------------------------------------------------------------

INFO = {
    "dishwasher": "Washes Dirty Plates back into Dinner Plates: 1 plate with 50 mB of Water in 3 seconds, or 2 plates with 100 mB in 4 seconds "
                  "(at 16 RPM, no heat). Eating a meal made in a Plating Station (or a Feast portion) hands the plate back dirty, so the cycle "
                  "only ever makes plates, never food. Pipes fill the 2000 mB Water tank; funnels and arms feed the 2 input slots and take the 2 outputs.",
    "dirty_plate": "A used Dinner Plate. Eating a Plating Station meal or a Feast portion gives one back (not eating from a Feast block). It has no "
                   "other use: wash it in a Dishwasher with Water to get a Dinner Plate again.",
    "refrigerator": "A Pantry Cabinet with 27 slots of food that needs cold: it only takes food in (by hand, pipe or hopper) while a Cold Plate at "
                    "CHILLED or colder touches it, and takes food out always. It asks the plate for cold only while it holds something, so an empty "
                    "one costs the plate nothing. A comparator reads how full it is and a Display Link shows its fill.",
    "kitchen_decor": "Kitchen decoration (Range Hood, Stove, Prep Counter, Hanging Pot Rack). Pure decoration: it has no recipe use, does not heat "
                     "anything and nothing sits on it.",
}


def lang():
    L = {}
    for sid, sname, *_ in KITCHEN_STATIONS:
        k = "block.%s.%s" % (MOD, sid)
        L[k] = sname
        L[k + ".tooltip.summary"] = "A steel washer that turns _Dirty Plates_ back into Dinner Plates with Water."
        L[k + ".tooltip.condition1"] = "When turned"
        L[k + ".tooltip.behaviour1"] = ("A shaft from below at 16 RPM washes 1 plate in 3 seconds (50 mB of Water) or 2 plates in 4 seconds "
                                        "(100 mB); no heat is needed.")
        L[k + ".tooltip.condition2"] = "When it is fed"
        L[k + ".tooltip.behaviour2"] = "Pipes fill the 2000 mB Water tank; funnels and arms feed the 2 input slots and take the 2 outputs."
        L["createevenmorerecipes.info.culinary2." + sid] = INFO["dishwasher"]
    L["item.%s.dirty_plate" % MOD] = "Dirty Plate"
    L["item.%s.dirty_plate.tooltip.summary" % MOD] = "A used plate. Wash it in a _Dishwasher_ with Water."
    L["createevenmorerecipes.info.culinary2.dirty_plate"] = INFO["dirty_plate"]
    k = "block.%s.refrigerator" % MOD
    L[k] = "Refrigerator"
    L[k + ".tooltip.summary"] = "A _%d-slot_ cabinet for food that stays closed to new food unless a _Cold Plate_ chills it." % REFRIGERATOR_SLOTS
    L[k + ".tooltip.condition1"] = "When a Cold Plate is beside it"
    L[k + ".tooltip.behaviour1"] = ("A Cold Plate at CHILLED or colder on any side lets food in; it only asks the plate for cold while it holds "
                                    "something. Food can always be taken out.")
    L[k + ".tooltip.condition2"] = "When used"
    L[k + ".tooltip.behaviour2"] = "Right-click opens it. A comparator reads how full it is."
    L["createevenmorerecipes.info.culinary2.refrigerator"] = INFO["refrigerator"]
    L["createevenmorerecipes.refrigerator.warm"] = "The Refrigerator is warm: put a Cold Plate beside it to put food in."
    L["createevenmorerecipes.recipe.dishwashing"] = "Dishwashing"
    for pid, (name, facing, _, _, blurb) in KITCHEN_DECOR2.items():
        k = "block.%s.%s" % (MOD, pid)
        L[k] = name
        L[k + ".tooltip.summary"] = "%s _Decoration only_: it has no recipe use and nothing sits on it." % blurb
        L[k + ".tooltip.condition1"] = "When placed"
        L[k + ".tooltip.behaviour1"] = ("It faces away from you." if facing else "It stands on any block.") + " Part of the kitchen decor II set."
        L["createevenmorerecipes.info.culinary2.kitchen_decor"] = INFO["kitchen_decor"]
    write_lang(L)


def main():
    textures()
    models()
    recipes()
    tags()
    java()
    lang()
    print("Culinary II industrial kitchen: dishwasher, dirty plate, refrigerator (%d slots), %d decor blocks, %d plated meals" % (
        REFRIGERATOR_SLOTS, len(KITCHEN_DECOR2), len(plated_meals())))


if __name__ == "__main__":
    main()

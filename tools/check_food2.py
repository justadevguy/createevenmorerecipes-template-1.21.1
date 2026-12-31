#!/usr/bin/env python3
"""Checks the Culinary II update (farm, orchard, kitchen, feasts; `guide/systems/culinary-2.md`) is registered and wired correctly,
standard library only.

Usage (repo root):  python3 tools/check_food2.py [--only s] [--changed] [--no-warn]

The table in tools/culinary2/culinary2_table.py is the source of the generated assets; this script compares it with the Java holders in
`culinary2/`. The shared rules (no infinite food: seeds and produce only from loot, grass drops and trades; nothing turns food back into
an ingredient; nutrition caps) are `check_food.py`'s (`food-source`, `food-loop`, `food-cap`, `food-kitchen`): the Culinary II foods,
ingredients, seeds and ranks are part of its tables through the hook in `culinary_table.py`.

Errors:
  food2-table    FarmCrops / FarmBushes / FarmSpices / FarmPieces disagree with culinary2_table.py (ids, seed, produce, nutrition,
                 saturation, slowdown, height, boxes), a plant class is not a CropBlock / SweetBerryBushBlock, or the hub misses a hook
  food2-assets   a crop or bush lacks a blockstate age, stage model or texture, an item model or lang key, a loot table that drops its
                 produce (and seed or cuttings), its place in `minecraft:crops` / `maintains_farmland`, or its item tags
  food2-decor    a farm decor block or the Large Spice Rack lacks its blockstate, model, item model, loot table, recipe, lang name or
                 `mineable/axe` entry, has a box outside 0..16, or the Large Spice Rack has the wrong slot count
  food2-orchard  a fruit tree disagrees with OrchardTrees.java (id, fruit, nutrition, saturation, count) or its ripening odds with
                 the table, or lacks a blockstate (ripe true / false), models, textures, a loot table that drops the fruit only when
                 ripe, a configured feature, item models, lang keys, its place in the leaves / saplings tags; an orchard decor piece
                 lacks its blockstate, model, loot, recipe or `mineable/axe` entry; a press fluid is not registered in PressFluids.java;
                 the Cold Press or Culturing Crock is not registered in Pressing.java
  food2-spice    a Culinary II spice or staple is made by no recipe, or a herb / spice is missing from the item tag culinary_spices
  food2-meat     a meat machine (Butcher's Block, Sausage Stuffer, BBQ Smoker, Wok Station, Soup Pot, Griddle) is not registered in Meat.java, has
                 no recipes, a recipe with more than 3 item ingredients, a heated machine's recipe with no heat_requirement, a butchering
                 recipe that gives back bones, leather or raw meat, a soup that is not a bowl food or a simmering recipe without a Bowl
  food2-world    a world machine (Tortilla Press, Tandoor Oven, Sushi Counter, Sandwich Station, Steamer) is not registered in World.java, has no
                 recipes, a recipe with more than 3 (sushi, stacking: 4) item ingredients, a heated machine's recipe with no heat_requirement,
                 a Steamer recipe without Water, two recipes of one machine with the same ingredients, a plated meal below 10 hunger or
                 without a Dinner Plate, a world food made by no recipe
  food2-dining   chat 5: a Feast block or serving that differs between culinary2_table.py and Feasts.java / FeastFoods.java, a Feast without
                 its three stage models, blockstate (all servings), loot table, Plating Station recipe (Dinner Plate first) or lang / info
                 key, a serving at or below 10 hunger or above the cap, a missing food group tag, a container item missing in Packed.java
  food2-industrial  chat 6: the Dishwasher / Dirty Plate / Refrigerator not registered or hooked, a Station.DISHWASHER row that differs from the table,
                 a Dishwashing recipe without a Dirty Plate, Water and a Dinner Plate result, a Refrigerator not 27 slots, a Dairy & Cannery Plant
                 without its wall, recipes or casing, a decor II piece that differs from IndustrialPieces.java or lacks its blockstate, model,
                 loot, recipe, lang or tool tag, a plated meal missing from the plated_meals tag, a Culinary II station without a twin
  food2-final    chat 7 (audit): a Culinary II station, twin, tree sapling, Feast, packed item or the Dairy & Cannery Plant without a Ponder
                 scene registration in CulinaryPonderScenes.java, a station without the workshop_machine Display Source, a Feast without
                 its Display Source hook, a tick event or inventoryTick in `culinary2/` (the update is event driven), fruit leaves that
                 keep random ticking when ripe, a Culinary II advancement without a parent, title or description
Later chats add their machines and foods here.
"""

import re
import sys
from pathlib import Path

from _check_common import ASSETS, DATA, MOD, RES, ROOT, cli, own, walk  # noqa: F401

sys.path.insert(0, str(Path(__file__).resolve().parent / "culinary"))
sys.path.insert(0, str(Path(__file__).resolve().parent / "culinary2"))
from culinary2_table import (FRUIT_RIPEN_ODDS, ORCHARD_DECOR2, ORCHARD_DECOR_RECIPES2, PRESS_DRINKS, PRESS_OILS, TREES2, BERRY_FOOD2, CROPS2, DECOR2, DECOR_RECIPES2, INGREDIENTS2, LARGE_RACK_SLOTS, PERENNIALS2,  # noqa: E402
                             SPICES2, edible_ids2, seed_ids2, spice_tag_ids2)
from culinary2_table import MEAT_DISHES, MEAT_FLUIDS, MEAT_INGREDIENTS, MEAT_STATIONS, STATION_RECIPE_TYPES2  # noqa: E402
from culinary2_table import WORLD_DISHES, WORLD_INGREDIENTS, WORLD_STATIONS  # noqa: E402
from culinary2_table import FEAST_DISHES, FEAST_SERVINGS, FEASTS, FOOD_GROUPS, PACKED  # noqa: E402
from culinary2_table import DISHWASHING, KITCHEN_DECOR2, KITCHEN_DECOR_RECIPES2, KITCHEN_STATIONS, REFRIGERATOR_SLOTS, STATIONS2  # noqa: E402
from check_food import read, recipe_io, tag_values  # noqa: E402

NAME = "check_food2"
PREFIXES = ("food2-",)

JAVA2 = "src/main/java/com/more_recipes/even_more_recipes/culinary2/"
CROP_ROW = re.compile(r'CulinaryCrops\.crop\("(\w+)",\s*"(\w+)",\s*"(\w+)",\s*(\d+),\s*([\d.]+)f,\s*(\d+),\s*(\d+),')
BUSH_ROW = re.compile(r'\bbush\("(\w+)",\s*"(\w+)",\s*"(\w+)",\s*(\d+),\s*([\d.]+)f\)')
SPICE_ROW = re.compile(r'\bspice\("(\w+)"\)')
PIECE_ROW = re.compile(r'new DiningPieces\.Piece\("(\w+)",\s*(true|false),\s*(true|false),\s*new double\[\]\[\] \{(.*?)\}\)', re.S)
HOOKS = ("Culinary2.init()", "Culinary2.commonSetup()", "Culinary2.registerCapabilities(event)", "Culinary2.tabItems()")


def check_java(ctx):
    crops = read(JAVA2 + "farm/FarmCrops.java")
    rows = {m.group(1): m.groups() for m in CROP_ROW.finditer(crops)}
    for spec in CROPS2:
        cid, seed, produce, nutrition, saturation, slowdown, height = spec[:7]
        row = rows.get(cid)
        if row is None:
            ctx.error("food2-table", "crop %s is in culinary2_table.py but not in FarmCrops.java" % cid, file=JAVA2 + "farm/FarmCrops.java")
        elif (row[1], row[2], int(row[3]), float(row[4]), int(row[5]), int(row[6])) != (seed, produce, nutrition, saturation, slowdown, height):
            ctx.error("food2-table", "crop %s differs: Java %s, table %s" % (cid, row, spec[:7]), file=JAVA2 + "farm/FarmCrops.java")
        if nutrition > 20 or saturation > 1.2:
            ctx.error("food2-table", "%s: nutrition %s / saturation %s is above the cap (20 / 1.2)" % (produce, nutrition, saturation))
    for cid in rows:
        if cid not in {c[0] for c in CROPS2}:
            ctx.error("food2-table", "crop %s is in FarmCrops.java but not in culinary2_table.py" % cid, file=JAVA2 + "farm/FarmCrops.java")
    bushes = {m.group(1): m.groups() for m in BUSH_ROW.finditer(read(JAVA2 + "farm/FarmBushes.java"))}
    for bid, cuttings, produce, edible in PERENNIALS2:
        row = bushes.get(bid)
        if row is None:
            ctx.error("food2-table", "bush %s is in culinary2_table.py but not in FarmBushes.java" % bid, file=JAVA2 + "farm/FarmBushes.java")
            continue
        want_n, want_s = BERRY_FOOD2 if edible else (0, 0.0)
        if (row[1], row[2], int(row[3]), float(row[4])) != (cuttings, produce, want_n, want_s):
            ctx.error("food2-table", "bush %s differs: Java %s, table %s" % (bid, row[1:], (cuttings, produce, want_n, want_s)),
                      file=JAVA2 + "farm/FarmBushes.java")
    for bid in bushes:
        if bid not in {p[0] for p in PERENNIALS2}:
            ctx.error("food2-table", "bush %s is in FarmBushes.java but not in culinary2_table.py" % bid, file=JAVA2 + "farm/FarmBushes.java")
    spices = set(SPICE_ROW.findall(read(JAVA2 + "farm/FarmSpices.java")))
    if spices != {s[0] for s in SPICES2}:
        ctx.error("food2-table", "FarmSpices.java and culinary2_table.py spices differ: %s" % sorted(spices ^ {s[0] for s in SPICES2}),
                  file=JAVA2 + "farm/FarmSpices.java")
    pieces = {m.group(1): m.group(4) for m in PIECE_ROW.finditer(read(JAVA2 + "farm/FarmPieces.java"))}
    if set(pieces) != set(DECOR2):
        ctx.error("food2-table", "FarmPieces.java and culinary2_table.py decor differ: %s (run gen_culinary2_farm.py)"
                  % sorted(set(pieces) ^ set(DECOR2)), file=JAVA2 + "farm/FarmPieces.java")
    for pid, text in pieces.items():
        for numbers in re.findall(r"\{([^{}]*)\}", text):
            values = [float(v) for v in numbers.split(",")]
            if len(values) != 6 or min(values) < 0 or max(values) > 16:
                ctx.error("food2-decor", "%s: box {%s} is outside 0..16" % (pid, numbers.strip()), file=JAVA2 + "farm/FarmPieces.java")
    if not re.search(r"class\s+LargeSpiceRackBlockEntity\s+extends\s+SpiceRackBlockEntity\b", read(JAVA2 + "farm/LargeSpiceRackBlockEntity.java")):
        ctx.error("food2-table", "LargeSpiceRackBlockEntity must extend SpiceRackBlockEntity", file=JAVA2 + "farm/LargeSpiceRackBlockEntity.java")
    slots = re.search(r"SLOTS\s*=\s*(\d+)", read(JAVA2 + "farm/LargeSpiceRackBlockEntity.java"))
    if not slots or int(slots.group(1)) != LARGE_RACK_SLOTS:
        ctx.error("food2-decor", "the Large Spice Rack must have %d slots (culinary2_table.LARGE_RACK_SLOTS)" % LARGE_RACK_SLOTS,
                  file=JAVA2 + "farm/LargeSpiceRackBlockEntity.java")
    hub = read("src/main/java/com/more_recipes/even_more_recipes/culinary/Culinary.java")
    for hook in HOOKS:
        if hook not in hub:
            ctx.error("food2-table", "Culinary.java does not call %s" % hook, file="src/main/java/com/more_recipes/even_more_recipes/culinary/Culinary.java")


def check_assets(ctx):
    lang = ctx.lang()
    crops_tag = set((ctx.load(RES / "data/minecraft/tags/block/crops.json") or {}).get("values", []))
    farmland = set((ctx.load(RES / "data/minecraft/tags/block/maintains_farmland.json") or {}).get("values", []))
    plants = [("%s_plant" % c[0], c[2], None if c[1] == c[2] else c[1], True) for c in CROPS2]
    plants += [(p[0], p[2], p[1], False) for p in PERENNIALS2]
    for plant, produce, seed, farmland_crop in plants:
        state = ctx.load(ASSETS / ("blockstates/%s.json" % plant))
        if state is None:
            ctx.error("food2-assets", "%s: missing blockstate" % plant)
        else:
            for age in range(4):
                variant = state.get("variants", {}).get("age=%d" % age)
                model = variant.get("model") if isinstance(variant, dict) else None
                model_path = ASSETS / "models" / (own(model) + ".json") if model and own(model) else None
                data = ctx.load(model_path) if model_path and model_path.exists() else None
                if data is None:
                    ctx.error("food2-assets", "%s: age=%d has no model" % (plant, age))
                    continue
                tex = own(data.get("textures", {}).get("crop", ""))
                if not tex or not (ASSETS / "textures" / (tex + ".png")).exists():
                    ctx.error("food2-assets", "%s: age=%d texture is missing (%s)" % (plant, age, tex))
        loot = DATA / "loot_table/blocks" / (plant + ".json")
        text = loot.read_text(encoding="utf-8") if loot.exists() else ""
        for needed in (produce, seed):
            if needed and "%s:%s" % (MOD, needed) not in text:
                ctx.error("food2-assets", "%s: loot table does not drop %s" % (plant, needed))
        if "%s:%s" % (MOD, plant) not in crops_tag:
            ctx.error("food2-assets", "%s is not in minecraft:crops" % plant)
        if farmland_crop and "%s:%s" % (MOD, plant) not in farmland:
            ctx.error("food2-assets", "%s is not in minecraft:maintains_farmland" % plant)
        if "block.%s.%s" % (MOD, plant) not in lang:
            ctx.error("food2-assets", "%s: lang key block.%s.%s is missing" % (plant, MOD, plant))
        for item in (produce, seed):
            if item and item not in ctx.item_models():
                ctx.error("food2-assets", "%s: item model %s is missing" % (plant, item))
            if item and "item.%s.%s" % (MOD, item) not in lang:
                ctx.error("food2-assets", "%s: lang key item.%s.%s is missing" % (plant, MOD, item))
            if item and not (ASSETS / ("textures/item/culinary/%s.png" % item)).exists():
                ctx.error("food2-assets", "%s: item texture %s is missing" % (plant, item))
    for name, want in (("culinary_seeds", seed_ids2()), ("culinary_foods", edible_ids2()), ("culinary_spices", spice_tag_ids2()),
                       ("culinary_ingredients", [i[0] for i in INGREDIENTS2])):
        have = tag_values(name)
        for ident in want:
            if have is None or "%s:%s" % (MOD, ident) not in have:
                ctx.error("food2-assets", "%s is not in the item tag %s (run gen_culinary_core.py / gen_culinary_kitchen.py)" % (ident, name))
    for spice in SPICES2:
        if spice[0] not in ctx.item_models() or "item.%s.%s" % (MOD, spice[0]) not in lang:
            ctx.error("food2-assets", "spice %s has no item model or lang key" % spice[0])


def check_decor(ctx):
    lang = ctx.lang()
    axe = set((ctx.load(RES / "data/minecraft/tags/block/mineable/axe.json") or {}).get("values", []))
    blocks = ["large_spice_rack"] + list(DECOR2)
    for block in blocks:
        for rel, what in (("blockstates/%s.json" % block, "blockstate"), ("models/item/%s.json" % block, "item model")):
            if not (ASSETS / rel).exists():
                ctx.error("food2-decor", "%s has no %s" % (block, what))
        if not (DATA / "loot_table/blocks" / (block + ".json")).exists():
            ctx.error("food2-decor", "%s has no loot table" % block)
        if not (DATA / "recipe/crafting/culinary2" / (block + ".json")).exists():
            ctx.error("food2-decor", "%s has no crafting recipe" % block)
        if "%s:%s" % (MOD, block) not in axe:
            ctx.error("food2-decor", "%s is not in mineable/axe" % block)
        for key in ("block.%s.%s" % (MOD, block), "block.%s.%s.tooltip.summary" % (MOD, block)):
            if key not in lang:
                ctx.error("food2-decor", "%s: lang key %s is missing" % (block, key))
    for pid in DECOR2:
        if not (ASSETS / ("models/block/culinary/decor/%s.json" % pid)).exists():
            ctx.error("food2-decor", "%s has no block model" % pid)
        if pid not in DECOR_RECIPES2:
            ctx.error("food2-decor", "%s has no row in DECOR_RECIPES2" % pid)
    if not (ASSETS / "models/block/culinary/large_spice_rack.json").exists():
        ctx.error("food2-decor", "the Large Spice Rack has no block model")
    for key in ("createevenmorerecipes.info.culinary2.berry_bush", "createevenmorerecipes.info.culinary2.herb_bush",
                "createevenmorerecipes.info.culinary2.spices", "createevenmorerecipes.info.culinary2.large_spice_rack",
                "createevenmorerecipes.info.culinary2.staples", "createevenmorerecipes.info.culinary2.farm_decor"):
        if key not in lang:
            ctx.error("food2-decor", "lang key %s (a JEI info page) is missing" % key)


def check_spices(ctx):
    made = set()
    for _, data in ctx.recipes():
        made |= recipe_io(data)[1]
    for ident in [s[0] for s in SPICES2] + [i[0] for i in INGREDIENTS2]:
        if ident not in made:
            ctx.error("food2-spice", "%s is made by no recipe" % ident)


TREE_ROW = re.compile(r'\btree\("(\w+)",\s*"(\w+)",\s*(\d+),\s*([\d.]+)f,\s*(\d+),\s*(\d+)\)')


def check_orchard(ctx):
    import json
    lang = ctx.lang()
    trees = read(JAVA2 + "orchard/OrchardTrees.java")
    rows = {m.group(1): m.groups() for m in TREE_ROW.finditer(trees)}
    if "RIPEN_ODDS = %d;" % FRUIT_RIPEN_ODDS not in trees:
        ctx.error("food2-orchard", "OrchardTrees.RIPEN_ODDS differs from FRUIT_RIPEN_ODDS = %d in culinary2_table.py" % FRUIT_RIPEN_ODDS)
    leaves_tag = set((ctx.load(RES / "data/minecraft/tags/block/leaves.json") or {}).get("values", []))
    sapling_tag = set((ctx.load(RES / "data/minecraft/tags/block/saplings.json") or {}).get("values", []))
    for tid, _, fruit, nutrition, saturation, (lo, hi) in [t[:6] for t in TREES2]:
        row = rows.get(tid)
        if row is None:
            ctx.error("food2-orchard", "tree %s is in culinary2_table.py but not in OrchardTrees.java" % tid)
        elif (row[1], int(row[2]), float(row[3]), int(row[4]), int(row[5])) != (fruit, nutrition, saturation, lo, hi):
            ctx.error("food2-orchard", "tree %s differs: Java %s, table %s" % (tid, row, (fruit, nutrition, saturation, lo, hi)))
        if nutrition > 20 or saturation > 1.2:
            ctx.error("food2-orchard", "%s: nutrition %s / saturation %s is above the cap (20 / 1.2)" % (fruit, nutrition, saturation))
        for rel in ("blockstates/%s_leaves.json" % tid, "blockstates/%s_sapling.json" % tid, "models/block/culinary/%s_leaves.json" % tid,
                    "models/block/culinary/%s_leaves_ripe.json" % tid, "models/block/culinary/%s_sapling.json" % tid,
                    "models/item/%s_leaves.json" % tid, "models/item/%s_sapling.json" % tid, "models/item/%s.json" % fruit,
                    "textures/block/culinary/%s_leaves.png" % tid, "textures/block/culinary/%s_leaves_ripe.png" % tid,
                    "textures/block/culinary/%s_sapling.png" % tid, "textures/item/culinary/%s.png" % fruit):
            if not (ASSETS / rel).exists():
                ctx.error("food2-orchard", "tree %s: missing asset %s" % (tid, rel))
        for rel in ("loot_table/blocks/%s_leaves.json" % tid, "loot_table/blocks/%s_sapling.json" % tid,
                    "worldgen/configured_feature/%s_tree.json" % tid):
            if not (DATA / rel).exists():
                ctx.error("food2-orchard", "tree %s: missing data file %s" % (tid, rel))
        loot = DATA / ("loot_table/blocks/%s_leaves.json" % tid)
        if loot.exists():
            text = loot.read_text(encoding="utf-8")
            if "%s:%s" % (MOD, fruit) not in text or '"ripe": "true"' not in text:
                ctx.error("food2-orchard", "tree %s: the leaves loot must drop %s only when ripe" % (tid, fruit))
        if "%s:%s_leaves" % (MOD, tid) not in leaves_tag:
            ctx.error("food2-orchard", "%s_leaves is not in minecraft:leaves" % tid)
        if "%s:%s_sapling" % (MOD, tid) not in sapling_tag:
            ctx.error("food2-orchard", "%s_sapling is not in minecraft:saplings" % tid)
        state = DATA / ("worldgen/configured_feature/%s_tree.json" % tid)
        if state.exists() and '"ripe": "false"' not in state.read_text(encoding="utf-8"):
            ctx.error("food2-orchard", "tree %s: the configured feature must grow unripe leaves (ripe=false)" % tid)
        for key in ("block.%s.%s_sapling" % (MOD, tid), "block.%s.%s_leaves" % (MOD, tid), "item.%s.%s" % (MOD, fruit)):
            if key not in lang:
                ctx.error("food2-orchard", "tree %s: lang key %s is missing" % (tid, key))
    for key in ("fruit_tree", "orchard_decor", "cold_press", "culturing_crock", "pressed_fluid", "culture"):
        if "createevenmorerecipes.info.culinary2." + key not in lang:
            ctx.error("food2-orchard", "lang key createevenmorerecipes.info.culinary2.%s (a JEI info page) is missing" % key)
    axe = set((ctx.load(RES / "data/minecraft/tags/block/mineable/axe.json") or {}).get("values", []))
    for piece in ORCHARD_DECOR2:
        for rel, what in (("blockstates/%s.json" % piece, "blockstate"), ("models/item/%s.json" % piece, "item model"),
                          ("models/block/culinary/decor/%s.json" % piece, "block model")):
            if not (ASSETS / rel).exists():
                ctx.error("food2-orchard", "%s has no %s" % (piece, what))
        if not (DATA / "loot_table/blocks" / (piece + ".json")).exists():
            ctx.error("food2-orchard", "%s has no loot table" % piece)
        if not (DATA / "recipe/crafting/culinary2" / (piece + ".json")).exists():
            ctx.error("food2-orchard", "%s has no crafting recipe" % piece)
        if piece not in ORCHARD_DECOR_RECIPES2:
            ctx.error("food2-orchard", "%s has no row in ORCHARD_DECOR_RECIPES2" % piece)
        if "%s:%s" % (MOD, piece) not in axe:
            ctx.error("food2-orchard", "%s is not in mineable/axe" % piece)
    fluids = read(JAVA2 + "pressing/PressFluids.java")
    press = read(JAVA2 + "pressing/Pressing.java")
    for fid in [d[0] for d in PRESS_DRINKS] + [o[0] for o in PRESS_OILS]:
        if '"%s' % fid not in fluids:
            ctx.error("food2-orchard", "press fluid %s is not in PressFluids.java" % fid)
    for machine in ("COLD_PRESS", "CULTURING_CROCK"):
        if "Station.%s" % machine not in press:
            ctx.error("food2-orchard", "Pressing.java does not register the %s" % machine)
    for kind in ("cold_pressing", "culturing"):
        files = list((DATA / "recipe" / kind / "culinary2").glob("*.json"))
        if not files:
            ctx.error("food2-orchard", "no %s recipes in recipe/%s/culinary2" % (kind, kind))
        for path in files:  # the machines have 3 input slots (the recipe class rejects more at load time)
            data = ctx.load(path) or {}
            if len([i for i in data.get("ingredients", []) if "item" in i or "tag" in i]) > 3:
                ctx.error("food2-orchard", "%s has more than 3 item ingredients" % path.name, file=str(path))


def check_meat(ctx):
    """Chat 3: the six meat machines, their recipes (limits, heat, no bone / leather / raw meat loop), the soups' bowls and the Bone Stock."""
    meat = read(JAVA2 + "meat/Meat.java")
    foods = read(JAVA2 + "meat/MeatFoods.java")
    lang = ctx.lang()
    heated = {s[0]: s[2] for s in MEAT_STATIONS}
    for sid, sname, *_ in MEAT_STATIONS:
        if "Station.%s" % sid.upper() not in meat:
            ctx.error("food2-meat", "Meat.java does not register the %s" % sname)
        if "createevenmorerecipes.info.culinary2." + sid not in lang:
            ctx.error("food2-meat", "lang key createevenmorerecipes.info.culinary2.%s (a JEI info page) is missing" % sid)
        kind = STATION_RECIPE_TYPES2[sid]
        files = list((DATA / "recipe" / kind / "culinary2").glob("*.json"))
        if not files:
            ctx.error("food2-meat", "no %s recipes in recipe/%s/culinary2" % (kind, kind))
        for path in files:
            data = ctx.load(path) or {}
            if len([i for i in data.get("ingredients", []) if "item" in i or "tag" in i]) > 3:
                ctx.error("food2-meat", "%s has more than 3 item ingredients" % path.name, file=str(path))
            if heated[sid] and data.get("heat_requirement") != "heated":
                ctx.error("food2-meat", "%s: the %s needs heat, the recipe must say heat_requirement heated" % (path.name, sname), file=str(path))
            if not heated[sid] and "heat_requirement" in data:
                ctx.error("food2-meat", "%s: the %s takes no heat" % (path.name, sname), file=str(path))
            inputs, outputs = recipe_io(data)
            if kind == "butchering":  # no bone, leather or raw meat loop (Bone Stock is made from bones, nothing makes bones)
                bad = {o for o in outputs if o.startswith("minecraft:") and o.split(":", 1)[1] in
                       ("bone", "bone_meal", "leather", "rabbit_hide", "beef", "porkchop", "mutton", "chicken", "rabbit", "cod", "salmon", "rotten_flesh")}
                if bad:
                    ctx.error("food2-meat", "%s gives back %s: the Butcher's Block never makes bones, leather or raw meat" % (path.name, sorted(bad)), file=str(path))
            if kind == "simmering" and "minecraft:bowl" not in inputs:
                ctx.error("food2-meat", "%s does not use a Bowl" % path.name, file=str(path))
            if kind == "stir_frying" and "sesame_oil" not in str(data):
                ctx.error("food2-meat", "%s needs Sesame Oil" % path.name, file=str(path))
    soups = {d[0] for d in MEAT_DISHES if d[5] == "soup"}
    java_soups = set(re.findall(r'\bsoup\("(\w+)"', foods))
    if soups != java_soups:
        ctx.error("food2-meat", "the soups of the table and MeatFoods.java differ: %s" % sorted(soups ^ java_soups))
    if "usingConvertsTo(Items.BOWL)" not in foods:
        ctx.error("food2-meat", "MeatFoods.soup must give the Bowl back (usingConvertsTo(Items.BOWL))")
    fluids = read(JAVA2 + "meat/MeatFluids.java")
    for f in MEAT_FLUIDS:
        if '"%s:' % f[0] not in fluids:
            ctx.error("food2-meat", "fluid %s is not in MeatFluids.java" % f[0])
    for d in MEAT_DISHES:
        if d[1] > 20 or d[2] > 1.2:
            ctx.error("food2-meat", "%s is above the nutrition cap (20 / 1.2)" % d[0])
    made = set()
    for kind in STATION_RECIPE_TYPES2.values():
        for path in (DATA / "recipe" / kind / "culinary2").glob("*.json"):
            made |= {o for o in recipe_io(ctx.load(path) or {})[1]}
    for path in (DATA / "recipe/mixing/culinary2").glob("*.json"):
        made |= {o for o in recipe_io(ctx.load(path) or {})[1]}
    for ident in [d[0] for d in MEAT_DISHES] + [i[0] for i in MEAT_INGREDIENTS]:
        if ident not in made:
            ctx.error("food2-meat", "%s is made by no recipe" % ident)


def check_world(ctx):
    """Chat 4: the five world machines, their recipes (limits, heat, water, no twin recipes), the 25 plated meals and that every food is made."""
    world = read(JAVA2 + "world/World.java")
    lang = ctx.lang()
    heated = {s[0]: s[2] for s in WORLD_STATIONS}
    limit = {"sushi_counter": 4, "sandwich_station": 4}
    for sid, sname, *_ in WORLD_STATIONS:
        if "Station.%s" % sid.upper() not in world:
            ctx.error("food2-world", "World.java does not register the %s" % sname)
        if "createevenmorerecipes.info.culinary2." + sid not in lang:
            ctx.error("food2-world", "lang key createevenmorerecipes.info.culinary2.%s (a JEI info page) is missing" % sid)
        kind = STATION_RECIPE_TYPES2[sid]
        files = list((DATA / "recipe" / kind / "culinary2").glob("*.json"))
        if not files:
            ctx.error("food2-world", "no %s recipes in recipe/%s/culinary2" % (kind, kind))
        seen = {}
        for path in files:
            data = ctx.load(path) or {}
            items = [i.get("item") or i.get("tag") for i in data.get("ingredients", []) if "item" in i or "tag" in i]
            if len(items) > limit.get(sid, 3):
                ctx.error("food2-world", "%s has more than %d item ingredients" % (path.name, limit.get(sid, 3)), file=str(path))
            key = tuple(sorted(items))
            if key in seen:
                ctx.error("food2-world", "%s and %s have the same ingredients: the machine could only ever make one" % (path.name, seen[key]), file=str(path))
            seen[key] = path.name
            if heated[sid] and data.get("heat_requirement") != "heated":
                ctx.error("food2-world", "%s: the %s needs heat, the recipe must say heat_requirement heated" % (path.name, sname), file=str(path))
            if not heated[sid] and "heat_requirement" in data:
                ctx.error("food2-world", "%s: the %s takes no heat" % (path.name, sname), file=str(path))
            if sid == "steamer" and "minecraft:water" not in str(data):
                ctx.error("food2-world", "%s needs Water" % path.name, file=str(path))
    plated = {d[0] for d in WORLD_DISHES if d[5] == "plated"}
    for d in WORLD_DISHES:
        if d[1] > 20 or d[2] > 1.2:
            ctx.error("food2-world", "%s is above the nutrition cap (20 / 1.2)" % d[0])
        if d[0] in plated and d[1] < 10:
            ctx.error("food2-world", "%s is a plated meal below 10 hunger (it must be a Feast)" % d[0])
    made = set()
    for kind in list(STATION_RECIPE_TYPES2.values()) + ["dish_plating", "milling", "drying"]:
        for path in (DATA / "recipe" / kind / "culinary2").glob("*.json"):
            data = ctx.load(path) or {}
            made |= recipe_io(data)[1]
            if kind == "dish_plating" and path.stem in plated and "createevenmorerecipes:dinner_plate" not in str(data):
                ctx.error("food2-world", "%s needs a Dinner Plate" % path.name, file=str(path))
    for ident in [d[0] for d in WORLD_DISHES] + [i[0] for i in WORLD_INGREDIENTS]:
        if ident not in made:
            ctx.error("food2-world", "%s is made by no recipe" % ident)


def check_dining(ctx):
    """Chat 5: the six Feasts and their servings, the container items, the food group tags."""
    lang = ctx.lang()
    feasts = read(JAVA2 + "dining/Feasts.java")
    foods = read(JAVA2 + "dining/FeastFoods.java")
    packed = read(JAVA2 + "dining/Packed.java")
    rows = {m.group(1): (int(m.group(2)), float(m.group(3))) for m in re.finditer(r'dish\("(\w+)",\s*(\d+),\s*([\d.]+)f\)', foods)}
    for d in FEAST_DISHES:
        row = rows.get(d[0])
        if row is None:
            ctx.error("food2-dining", "serving %s is in culinary2_table.py but not in FeastFoods.java" % d[0], file=JAVA2 + "dining/FeastFoods.java")
        elif row != (d[1], d[2]):
            ctx.error("food2-dining", "serving %s differs: Java %s, table %s" % (d[0], row, d[1:3]), file=JAVA2 + "dining/FeastFoods.java")
        if d[1] < 10 or d[1] > 20 or d[2] > 1.2:
            ctx.error("food2-dining", "serving %s must be 10..20 hunger and at most 1.2 saturation" % d[0])
        if not (ASSETS / ("textures/item/culinary/%s.png" % d[0])).exists() or not (ASSETS / ("models/item/%s.json" % d[0])).exists():
            ctx.error("food2-dining", "serving %s has no texture or item model" % d[0])
    for fid, name, serving, ingredients, _ in FEASTS:
        if '"%s"' % fid not in feasts:
            ctx.error("food2-dining", "Feasts.java does not register %s" % fid, file=JAVA2 + "dining/Feasts.java")
        if "block.%s.%s" % (MOD, fid) not in lang or "item.%s.%s" % (MOD, serving) not in lang:
            ctx.error("food2-dining", "lang name of %s or its serving %s is missing" % (fid, serving))
        state = ctx.load(ASSETS / ("blockstates/%s.json" % fid)) or {}
        for n in range(1, FEAST_SERVINGS + 1):
            variant = state.get("variants", {}).get("servings=%d" % n)
            if not variant:
                ctx.error("food2-dining", "blockstate of %s has no servings=%d" % (fid, n))
            elif not (ASSETS / ("models/%s.json" % variant["model"].split(":", 1)[1])).exists():
                ctx.error("food2-dining", "blockstate of %s points at the missing model %s" % (fid, variant["model"]))
        if not (DATA / ("loot_table/blocks/%s.json" % fid)).exists():
            ctx.error("food2-dining", "no loot table for %s" % fid)
        recipe = ctx.load(DATA / ("recipe/dish_plating/culinary2/%s.json" % fid)) or {}
        first = (recipe.get("ingredients") or [{}])[0]
        if first.get("item") != "createevenmorerecipes:dinner_plate":
            ctx.error("food2-dining", "the Plating Station recipe of %s must start with a Dinner Plate" % fid)
        if len(recipe.get("ingredients", [])) > 5:
            ctx.error("food2-dining", "the Plating Station recipe of %s has more than 5 ingredients" % fid)
    for pid, *_ in PACKED:
        if '"%s"' % pid not in packed:
            ctx.error("food2-dining", "Packed.java does not register %s" % pid, file=JAVA2 + "dining/Packed.java")
        if "item.%s.%s" % (MOD, pid) not in lang:
            ctx.error("food2-dining", "lang name of %s is missing" % pid)
    for key in ("feast", "feast_serving", "lunch_box", "thermos", "picnic_basket", "food_journal", "chefs_hat", "balanced_diet"):
        if "createevenmorerecipes.info.culinary2." + key not in lang:
            ctx.error("food2-dining", "JEI info lang key createevenmorerecipes.info.culinary2.%s is missing" % key)
    for group in FOOD_GROUPS:
        data = ctx.load(DATA / ("tags/item/food_group/%s.json" % group))
        if not data or not data.get("values"):
            ctx.error("food2-dining", "food group tag %s is missing or empty (run gen_culinary2_dining.py)" % group)
        if "createevenmorerecipes.food_group." + group not in lang:
            ctx.error("food2-dining", "lang name of the food group %s is missing" % group)


def check_industrial(ctx):
    """Chat 6: Dishwasher, Dirty Plate, Refrigerator, kitchen decor II, the Dairy & Cannery Plant and the 13 twins."""
    lang = ctx.lang()
    ind = read(JAVA2 + "industrial/Industrial.java")
    for needle in ("DISHWASHER", "DIRTY_PLATE", "REFRIGERATOR", "PLATED_MEALS", "MACHINE_DISPLAY_SOURCE"):
        if needle not in ind:
            ctx.error("food2-industrial", "Industrial.java has no %s" % needle, file=JAVA2 + "industrial/Industrial.java")
    cul2 = read(JAVA2 + "Culinary2.java")
    for hook in ("Industrial.init()", "Industrial.commonSetup()", "Industrial.registerCapabilities(event)", "Industrial.tabItems()"):
        if hook not in cul2:
            ctx.error("food2-industrial", "Culinary2.java does not call %s" % hook, file=JAVA2 + "Culinary2.java")
    if "Industrial.onEaten" not in read("src/main/java/com/more_recipes/even_more_recipes/culinary/eating/FoodEvents.java"):
        ctx.error("food2-industrial", "FoodEvents.onFinished must call Industrial.onEaten (the Dirty Plate)")
    if "Industrial.onEaten" not in read(JAVA2 + "dining/PackedFoodItem.java"):
        ctx.error("food2-industrial", "PackedFoodItem must call Industrial.onEaten (the Dirty Plate)")
    fridge = read(JAVA2 + "industrial/RefrigeratorBlockEntity.java")
    if "REFRIGERATOR_SLOTS" not in fridge and ("%d" % REFRIGERATOR_SLOTS) not in fridge and "27" not in fridge:
        ctx.error("food2-industrial", "the Refrigerator must have %d slots" % REFRIGERATOR_SLOTS)
    station = read("src/main/java/com/more_recipes/even_more_recipes/culinary/kitchen/Station.java")
    for sid, sname, *_ in KITCHEN_STATIONS:
        if "%s(\"%s\"" % (sid.upper(), sid) not in station:
            ctx.error("food2-industrial", "Station.java has no %s row" % sid.upper())
        for key in ("block.%s.%s" % (MOD, sid), "createevenmorerecipes.info.culinary2." + sid):
            if key not in lang:
                ctx.error("food2-industrial", "lang key %s is missing" % key)
    for key in ("item.%s.dirty_plate" % MOD, "block.%s.refrigerator" % MOD, "createevenmorerecipes.info.culinary2.refrigerator",
                "createevenmorerecipes.info.culinary2.dirty_plate", "createevenmorerecipes.refrigerator.warm"):
        if key not in lang:
            ctx.error("food2-industrial", "lang key %s is missing" % key)
    for name, n, mb, plates, _ in DISHWASHING:
        path = DATA / "recipe/dishwashing/culinary2" / (name + ".json")
        data = ctx.load(path)
        if not data:
            ctx.error("food2-industrial", "dishwashing recipe %s is missing" % name)
            continue
        text = str(data)
        for needed in ("dirty_plate", "minecraft:water", "dinner_plate"):
            if needed not in text:
                ctx.error("food2-industrial", "%s: the recipe must contain %s" % (name, needed), file=str(path))
        if "heat_requirement" in data:
            ctx.error("food2-industrial", "%s: the Dishwasher takes no heat" % name, file=str(path))
    tagdata = ctx.load(DATA / "tags/item/plated_meals.json") or {}
    values = tagdata.get("values", [])
    if len(values) < 20:
        ctx.error("food2-industrial", "the item tag plated_meals is missing or nearly empty (run gen_culinary2_kitchen.py)")
    for ident in values:
        if ident.startswith(MOD + ":") and ident.split(":")[1] in {f[0] for f in FEASTS}:
            ctx.error("food2-industrial", "plated_meals lists the Feast block %s: eating from a Feast gives no plate" % ident)
    pieces = read(JAVA2 + "industrial/IndustrialPieces.java")
    java_ids = set(re.findall(r'Piece\("(\w+)"', pieces))
    if java_ids != set(KITCHEN_DECOR2):
        ctx.error("food2-industrial", "IndustrialPieces.java and KITCHEN_DECOR2 differ: %s (run gen_culinary2_kitchen.py)" % sorted(java_ids ^ set(KITCHEN_DECOR2)))
    pick = set((ctx.load(RES / "data/minecraft/tags/block/mineable/pickaxe.json") or {}).get("values", []))
    axe = set((ctx.load(RES / "data/minecraft/tags/block/mineable/axe.json") or {}).get("values", []))
    for pid, spec in KITCHEN_DECOR2.items():
        for rel, what in (("blockstates/%s.json" % pid, "blockstate"), ("models/item/%s.json" % pid, "item model"),
                          ("models/block/culinary/decor/%s.json" % pid, "block model")):
            if not (ASSETS / rel).exists():
                ctx.error("food2-industrial", "%s has no %s" % (pid, what))
        if not (DATA / "loot_table/blocks" / (pid + ".json")).exists():
            ctx.error("food2-industrial", "%s has no loot table" % pid)
        if not (DATA / "recipe/crafting/culinary2" / (pid + ".json")).exists():
            ctx.error("food2-industrial", "%s has no crafting recipe" % pid)
        if pid not in KITCHEN_DECOR_RECIPES2:
            ctx.error("food2-industrial", "%s has no row in KITCHEN_DECOR_RECIPES2" % pid)
        if "%s:%s" % (MOD, pid) not in (pick if spec[2] else axe):
            ctx.error("food2-industrial", "%s is not in mineable/%s" % (pid, "pickaxe" if spec[2] else "axe"))
        if "block.%s.%s" % (MOD, pid) not in lang:
            ctx.error("food2-industrial", "lang name of %s is missing" % pid)
    # the Dairy & Cannery Plant
    mb = read("src/main/java/com/more_recipes/even_more_recipes/multiblocks/MultiblockDef.java")
    if "DAIRY_CANNERY_PLANT" not in mb:
        ctx.error("food2-industrial", "MultiblockDef has no DAIRY_CANNERY_PLANT")
    if "dairy_plant_casing" not in read("src/main/java/com/more_recipes/even_more_recipes/multiblocks/GrandMultiblocks.java"):
        ctx.error("food2-industrial", "GrandMultiblocks.WALL_IDS has no dairy_plant_casing")
    files = list((DATA / "recipe/grand_multiblock/dairy_cannery_plant").glob("*.json"))
    if len(files) < 5:
        ctx.error("food2-industrial", "the Dairy & Cannery Plant has only %d bulk recipes (expected 5 or more)" % len(files))
    for path in files:
        if (ctx.load(path) or {}).get("machine") != "dairy_cannery_plant":
            ctx.error("food2-industrial", "%s: machine must be dairy_cannery_plant" % path.name, file=str(path))
    # the twins
    twins = read("src/main/java/com/more_recipes/even_more_recipes/culinary/twins/CulinaryTwins.java")
    for s in [x[0] for x in STATIONS2 if x[0] != "dishwasher"]:
        if s.upper() not in twins:
            ctx.error("food2-industrial", "CulinaryTwins.STATIONS has no %s twin" % s.upper())


def check_final(ctx):
    """Chat 7 audit: Ponder scenes, Display Sources, performance rules and the advancement tree of the whole update."""
    scenes = read("src/main/java/com/more_recipes/even_more_recipes/culinary/ponder/CulinaryPonderScenes.java")
    lang = ctx.lang()
    wanted = []
    for station in STATIONS2:
        sid = station[0]
        wanted.append(sid)
        if sid != "dishwasher" and not re.search(r'(?:withTwins|twinsOnly)\([^)]*"%s"' % sid, scenes):
            ctx.error("food2-final", "%s: its Compressed and Supercompressed twins have no Ponder scene (withTwins / twinsOnly)" % sid)
    wanted += [t[0] + "_sapling" for t in TREES2] + [f[0] for f in FEASTS] + [p[0] for p in PACKED]
    wanted += ["food_journal", "chefs_hat", "dairy_cannery_plant_controller", "refrigerator", "dirty_plate", "large_spice_rack"]
    wanted += [p[1] for p in PERENNIALS2] + [c[1] for c in CROPS2]
    for ident in wanted:
        if '"%s"' % ident not in scenes:
            ctx.error("food2-final", "%s has no Ponder scene (CulinaryPonderScenes.java)" % ident, file="src/main/java/com/more_recipes/even_more_recipes/culinary/ponder/CulinaryPonderScenes.java")
    for holder in ("pressing/Pressing", "meat/Meat", "world/World", "industrial/Industrial"):
        if "MACHINE_DISPLAY_SOURCE" not in read(JAVA2 + holder + ".java"):
            ctx.error("food2-final", "%s.java does not hook the workshop_machine Display Source" % holder.split("/")[1])
    if "BY_BLOCK.add" not in read(JAVA2 + "dining/Feasts.java") or "Dining.commonSetup()" not in read(JAVA2 + "Culinary2.java"):
        ctx.error("food2-final", "the Feast Display Source is not hooked (Feasts.commonSetup, Culinary2.commonSetup)")
    for path in sorted((ROOT / JAVA2).rglob("*.java")):
        text = path.read_text(encoding="utf-8")
        if re.search(r"TickEvent|inventoryTick|LevelTickEvent|ServerTickEvent|PlayerTickEvent", text):
            ctx.error("food2-final", "%s uses a tick event or inventoryTick: Culinary II is event driven" % path.name, file=str(path))
    if "!state.getValue(RIPE)" not in read(JAVA2 + "orchard/FruitLeavesBlock.java"):
        ctx.error("food2-final", "FruitLeavesBlock.isRandomlyTicking must be true only while a leaf is unripe")
    tree = DATA / "advancement" / "culinary2"
    for path in sorted(tree.glob("*.json")):
        data = ctx.load(path) or {}
        name = path.stem
        if "parent" in data and not (tree / (data["parent"].split("/")[-1] + ".json")).exists():
            ctx.error("food2-final", "advancement %s has the missing parent %s" % (name, data["parent"]), file=str(path))
        for part in ("title", "description"):
            key = "advancements.%s.culinary2.%s.%s" % (MOD, name, part)
            if key not in lang:
                ctx.error("food2-final", "lang key %s is missing" % key, file=str(path))


def run(ctx):
    check_java(ctx)
    check_assets(ctx)
    check_decor(ctx)
    check_orchard(ctx)
    check_meat(ctx)
    check_world(ctx)
    check_dining(ctx)
    check_industrial(ctx)
    check_spices(ctx)
    check_final(ctx)


if __name__ == "__main__":
    sys.exit(cli(NAME, run))

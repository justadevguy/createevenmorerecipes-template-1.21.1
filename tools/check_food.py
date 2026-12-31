#!/usr/bin/env python3
"""Checks the Culinary update (crops, foods, spices) is registered and wired correctly, standard library only.

Usage (repo root):  python3 tools/check_food.py [--only s] [--changed] [--no-warn]

The table in tools/culinary/culinary_table.py is the source of the generated assets; this script compares it with the Java
holders and checks what the machines and the game need from every crop.

Errors:
  food-table      CulinaryCrops.java / Spices.java / Perennials.java disagree with tools/culinary/culinary_table.py (ids, seed,
                  produce, nutrition, saturation, slowdown, height)
  food-block      a plant block class is not a CropBlock (crops) or SweetBerryBushBlock (Tea Bush, Grape Trellis): Create's
                  harvester and the Nature Crop Harvester / Planter would ignore it
  food-assets     a plant is missing a blockstate age (0..3), a stage model or texture, an item model or lang key, a loot table
                  that drops its produce (and seed), or a place in `minecraft:crops` / `maintains_farmland`
  food-tag        a seed, a food or a spice is missing from culinary_seeds / culinary_foods / culinary_spices
  food-cap        a food's nutrition is above 20 or its saturation modifier above 1.2 (balance cap)
  food-source     a recipe makes a seed, cuttings or a crop produce (they only come from loot tables, grass drops and trades)
  food-loop       a recipe turns a higher-rank culinary item into a lower one (seed 0, produce 1, spice 2, prepared food 3), or the
                  recipes of culinary items form a cycle: nothing may turn food back into an ingredient
  food-kitchen    (chat 2) Dishes.java / Station.java disagree with culinary_table.py (ALL_DISHES, ALL_INGREDIENTS, ALL_STATIONS: ids, nutrition,
                  saturation, heated, stress, slots, tank), a dish or ingredient lacks a texture / item model / lang key / tag, a station lacks
                  its blockstate, models, loot table, lang key, crafting recipe, `mineable/pickaxe` entry or recipe folder, a dish or
                  ingredient is made by no recipe, a Plating Station recipe has no Dinner Plate, or a Deep Fryer recipe has no Plant Oil
  food-larder     (chat 3) a Canning Line recipe has no Empty Can, an Ice Cream Churn recipe takes a fluid other than Milk / Water, a Pickling Crock
                  recipe takes anything but Water, a Kettle / Canning recipe lacks `heated`, an Empty Can is made by anything but the three-nugget
                  crafting recipe, or the Churn / Kettle / Canning Line crafting recipe lacks its gate (Cold Plate, gated Bronze, gated Cast Iron)
  food-drinks     (chat 4) CulinaryDrinkTable.java / CulinaryFluids.java disagree with culinary_drinks_table.py, a drink lacks its item texture /
                  model / lang keys / bucket / `drinks` fluid tag entry / filling recipe, no recipe makes a drink fluid, a drink machine recipe has
                  the wrong fluids (Tea Press and Espresso Machine take Water or Milk, the Soda Fountain Sparkling Water, every drink recipe has one
                  fluid in and one 250 mB fluid out) or lacks `heated` (Tea Press, Coffee Roaster, Espresso Machine), or a machine's crafting recipe
                  lacks its gate (Andesite Mechanism without Bronze / Cast Iron / Steel / Thermal on the Tea Press and Withering Rack, gated Cast Iron
                  on the Coffee Roaster, Precision Mechanism on the Espresso Machine and Cocktail Shaker, a Cold Plate on the Soda Fountain)
  food-twins      (chat 5) CulinaryTwins.STATIONS and the Compressed twin files disagree (blockstate, loot table, three textures, lang name,
                  `mineable/pickaxe` entry, crafting recipe), a twin recipe lacks the Thermal Mechanism or the plain machine, or a Food Factory
                  recipe has the wrong `machine`, a result that is no Culinary food or ingredient, or a result count above 16
  food-decor      (chat 5) a dining piece of DiningPieces.java has a box outside 0..16, or lacks its blockstate, model, item model, loot table,
                  recipe or lang name; the Pantry Cabinet / Food Display Case lack their assets, recipe (a Dinner Plate) or lang, or the
                  Pantry's menu is not registered
  food-bakery     (Bakery chat 1; chat 2 adds the Glazing Rack / Sourdough Crock fluid rules and the flour-only Starter) BakeryFluids.java and the frosting table disagree, a cake block lacks its Java row, blockstate, 7 bite models,
                  4 textures, loot table, lang name, Decorating Station recipe or 7-slice cutting recipe, a cake decorating recipe does not take
                  exactly 250 mB of one frosting, or a Bakery rank is below 4 (batter < sponge < cake < slice)
  food-bakery     (chat 4) the Cooling Rack / Chocolate Fountain take one frosting of at most 250 mB, the Gingerbread House and the Pinata lack
                  their files, the Pinata's burst drops anything but sugar sweets (no metal, no gem, no chocolate bar), or a baker decor block
                  is missing
Later chats extend the Java and table checks as they add machines and foods.
"""

import json
import re
import sys
from pathlib import Path

from _check_common import ASSETS, DATA, MOD, RES, ROOT, cli, own, walk

sys.path.insert(0, str(Path(__file__).resolve().parent / "culinary"))
from culinary_drinks_table import DRINKS, drink_items  # noqa: E402
from culinary_bakery_table import (BAKER_DECOR, BAKERY_RANKS, CAKES, CHOC_DISHES, FROSTED_CUPCAKES, FROSTINGS, SHOWPIECE_CAKES,  # noqa: E402
                                   SHOWPIECE_DISHES, SHOWPIECE_INGREDIENTS)
sys.path.insert(0, str(Path(__file__).resolve().parent / "culinary2"))
from culinary2_table import NOT_CRAFTED2, RANKS2  # noqa: E402
from culinary_chocolate_table import CHOCOLATIER_RANKS  # noqa: E402
from culinary_frozen_table import FROZEN_RANKS  # noqa: E402
from culinary_candy_table import CANDY_RANKS  # noqa: E402
from culinary_custard_table import CUSTARD_RANKS  # noqa: E402
from culinary_worldsweets_table import WORLD_SWEETS_RANKS  # noqa: E402
from culinary_boba_table import BOBA_RANKS  # noqa: E402
from culinary2_table import STATIONS2  # noqa: E402

from foods_table import FOOD_SERVINGS  # noqa: E402
# only jungle leaves give a banana (gen_culinary_parlour.py); a placed food gives its servings (servings.py)
NOT_CRAFTED2 = set(NOT_CRAFTED2) | {"banana"} | set(FOOD_SERVINGS)
STATIONS2_IDS = {s[0] for s in STATIONS2}  # Culinary II stations keep their recipes in culinary2/
from culinary_table import (ALL_DISHES, ALL_INGREDIENTS, ALL_STATIONS, CROPS, PERENNIALS, SPICES, STATION_RECIPE_TYPES,  # noqa: E402
                            edible_ids, seed_ids)

NAME = "check_food"
PREFIXES = ("food-",)

JAVA = "src/main/java/com/more_recipes/even_more_recipes/culinary/"
JAVA2 = "src/main/java/com/more_recipes/even_more_recipes/culinary2/"  # Culinary II (checked by check_food2.py; its foods count here too)
CROP_ROW = re.compile(r'crop\("(\w+)",\s*"(\w+)",\s*"(\w+)",\s*(\d+),\s*([\d.]+)f,\s*(\d+),\s*(\d+),')
SPICE_ROW = re.compile(r'spice\("(\w+)"\)')
DISH_ROW = re.compile(r'(?:dish|soup)\("(\w+)",\s*(\d+),\s*([\d.]+)f\)')
INGREDIENT_ROW = re.compile(r'ingredient\("(\w+)"\)')
STATION_ROW = re.compile(r'\w+\("(\w+)",\s*(true|false),\s*([\d.]+),\s*MachineLayout\.items\((\d+),\s*(\d+)\)(?:\.withInputTank\((\d+)\))?')


def read(path):
    p = ROOT / path
    return p.read_text(encoding="utf-8") if p.exists() else ""


def tag_values(name):
    path = DATA / "tags/item" / (name + ".json")
    import json
    return set(json.loads(path.read_text(encoding="utf-8")).get("values", [])) if path.exists() else None


def check_java(ctx):
    crops = read(JAVA + "crops/CulinaryCrops.java")
    rows = {m.group(1): m.groups() for m in CROP_ROW.finditer(crops)}
    for spec in CROPS:
        cid, seed, produce, nutrition, saturation, slowdown, height = spec[:7]
        row = rows.get(cid)
        want = (cid, seed, produce, str(nutrition), "%s" % saturation, str(slowdown), str(height))
        if row is None:
            ctx.error("food-table", "crop %s is in culinary_table.py but not in CulinaryCrops.java" % cid, file=JAVA + "crops/CulinaryCrops.java")
        elif tuple(row[:3]) + (row[3], str(float(row[4])), row[5], row[6]) != tuple(want[:3]) + (want[3], str(float(want[4])), want[5], want[6]):
            ctx.error("food-table", "crop %s differs: Java %s, table %s" % (cid, row, want), file=JAVA + "crops/CulinaryCrops.java")
    for cid in rows:
        if cid not in {c[0] for c in CROPS}:
            ctx.error("food-table", "crop %s is in CulinaryCrops.java but not in culinary_table.py" % cid, file=JAVA + "crops/CulinaryCrops.java")
    spices = set(SPICE_ROW.findall(read(JAVA + "spices/Spices.java")))
    if spices != {s[0] for s in SPICES}:
        ctx.error("food-table", "Spices.java and culinary_table.py differ: %s" % sorted(spices ^ {s[0] for s in SPICES}),
                  file=JAVA + "spices/Spices.java")
    perennials = read(JAVA + "crops/Perennials.java")
    for bid, cuttings, produce, _ in PERENNIALS:
        for ident in (bid, cuttings, produce):
            if '"%s"' % ident not in perennials:
                ctx.error("food-table", "%s is in culinary_table.py but not registered in Perennials.java" % ident,
                          file=JAVA + "crops/Perennials.java")
    if not re.search(r"class\s+CulinaryCropBlock\s+extends\s+CropBlock\b", read(JAVA + "crops/CulinaryCropBlock.java")):
        ctx.error("food-block", "CulinaryCropBlock must extend CropBlock (the crop machines rely on it)", file=JAVA + "crops/CulinaryCropBlock.java")
    if not re.search(r"class\s+PerennialBlock\s+extends\s+SweetBerryBushBlock\b", read(JAVA + "crops/PerennialBlock.java")):
        ctx.error("food-block", "PerennialBlock must extend SweetBerryBushBlock (the crop machines rely on it)", file=JAVA + "crops/PerennialBlock.java")
    for spec in CROPS:
        if spec[3] > 20 or spec[4] > 1.2:
            ctx.error("food-cap", "%s: nutrition %s / saturation %s is above the cap (20 / 1.2)" % (spec[2], spec[3], spec[4]))


def check_assets(ctx):
    lang = ctx.lang()
    crops_tag = set((ctx.load(RES / "data/minecraft/tags/block/crops.json") or {}).get("values", []))
    farmland = set((ctx.load(RES / "data/minecraft/tags/block/maintains_farmland.json") or {}).get("values", []))
    plants = [("%s_plant" % c[0], c[2], None if c[1] == c[2] else c[1], True) for c in CROPS]
    plants += [(p[0], p[2], p[1], False) for p in PERENNIALS]
    for plant, produce, seed, farmland_crop in plants:
        where = "blockstates/%s.json" % plant
        state = ctx.load(ASSETS / where)
        if state is None:
            ctx.error("food-assets", "%s: missing blockstate" % plant, file="src/main/resources/assets/%s/%s" % (MOD, where))
        else:
            for age in range(4):
                variant = state.get("variants", {}).get("age=%d" % age)
                model = variant.get("model") if isinstance(variant, dict) else None
                if not model:
                    ctx.error("food-assets", "%s: blockstate has no model for age=%d" % (plant, age))
                    continue
                model_path = ASSETS / "models" / (own(model) + ".json") if own(model) else None
                data = ctx.load(model_path) if model_path and model_path.exists() else None
                if data is None:
                    ctx.error("food-assets", "%s: age=%d model %s does not exist" % (plant, age, model))
                    continue
                tex = own(data.get("textures", {}).get("crop", ""))
                if not tex or not (ASSETS / "textures" / (tex + ".png")).exists():
                    ctx.error("food-assets", "%s: age=%d texture is missing (%s)" % (plant, age, tex))
        loot = DATA / "loot_table/blocks" / (plant + ".json")
        text = loot.read_text(encoding="utf-8") if loot.exists() else ""
        for needed in (produce, seed):
            if needed and "%s:%s" % (MOD, needed) not in text:
                ctx.error("food-assets", "%s: loot table does not drop %s" % (plant, needed))
        if "%s:%s" % (MOD, plant) not in crops_tag:
            ctx.error("food-assets", "%s is not in minecraft:crops" % plant)
        if farmland_crop and "%s:%s" % (MOD, plant) not in farmland:
            ctx.error("food-assets", "%s is not in minecraft:maintains_farmland (farmland would dry out under it)" % plant)
        if "block.%s.%s" % (MOD, plant) not in lang:
            ctx.error("food-assets", "%s: lang key block.%s.%s is missing" % (plant, MOD, plant))
        for item in (produce, seed):
            if item and item not in ctx.item_models():
                ctx.error("food-assets", "%s: item model %s is missing" % (plant, item))
            if item and "item.%s.%s" % (MOD, item) not in lang:
                ctx.error("food-assets", "%s: lang key item.%s.%s is missing" % (plant, MOD, item))
    for spice in SPICES:
        if spice[0] not in ctx.item_models() or "item.%s.%s" % (MOD, spice[0]) not in lang:
            ctx.error("food-assets", "spice %s has no item model or lang key" % spice[0])
    if "spice_rack" not in ctx.blockstates():
        ctx.error("food-assets", "the Spice Rack has no blockstate")


def check_kitchen_java(ctx):
    """Chat 2: Dishes.java and Station.java against the table."""
    dishes_java = read(JAVA + "kitchen/Dishes.java") + read(JAVA + "larder/LarderFoods.java") + read(JAVA + "mithai/MithaiFoods.java") + read(JAVA + "chocolate/ChocolateFoods.java") + read(JAVA + "frozen/FrozenFoods.java") + read(JAVA + "candy/CandyFoods.java") + read(JAVA + "custard/Custard.java") + read(JAVA + "worldsweets/WorldSweets.java") + read(JAVA + "drinks/Drinks.java") + read(JAVA + "bakery/BakeryFoods.java") + read(JAVA + "bakery/BakeryPastryFoods.java") + read(JAVA + "bakery/BakeryShowpieceFoods.java") + read(JAVA + "bakery/BakeryChocolatierFoods.java") + read(JAVA2 + "farm/FarmFoods.java") + read(JAVA2 + "orchard/OrchardFoods.java") + read(JAVA2 + "meat/MeatFoods.java") + read(JAVA2 + "world/WorldFoods.java") + read(JAVA2 + "dining/FeastFoods.java") + read(JAVA + "FoodTable.java")
    rows = {m.group(1): m.groups() for m in DISH_ROW.finditer(dishes_java)}
    for ident, nutrition, saturation, *_ in ALL_DISHES:
        row = rows.get(ident)
        if row is None:
            ctx.error("food-kitchen", "dish %s is in culinary_table.py but not in Dishes.java" % ident, file=JAVA + "kitchen/Dishes.java")
        elif (int(row[1]), float(row[2])) != (nutrition, saturation):
            ctx.error("food-kitchen", "dish %s differs: Java %s / %s, table %s / %s" % (ident, row[1], row[2], nutrition, saturation),
                      file=JAVA + "kitchen/Dishes.java")
        if nutrition > 20 or saturation > 1.2:
            ctx.error("food-cap", "%s: nutrition %s / saturation %s is above the cap (20 / 1.2)" % (ident, nutrition, saturation))
    for ident in rows:
        if ident not in {d[0] for d in ALL_DISHES}:
            ctx.error("food-kitchen", "dish %s is in Dishes.java but not in culinary_table.py" % ident, file=JAVA + "kitchen/Dishes.java")
    ingredients = set(INGREDIENT_ROW.findall(dishes_java))
    if ingredients != {i[0] for i in ALL_INGREDIENTS}:
        ctx.error("food-kitchen", "Dishes.java / LarderFoods.java and culinary_table.py ingredients differ: %s" % sorted(ingredients ^ {i[0] for i in ALL_INGREDIENTS}),
                  file=JAVA + "kitchen/Dishes.java")
    stations = {m.group(1): m.groups() for m in STATION_ROW.finditer(read(JAVA + "kitchen/Station.java"))}
    for sid, _, heated, stress, slots_in, slots_out, tank, _ in ALL_STATIONS:
        row = stations.get(sid)
        want = (sid, "true" if heated else "false", float(stress), slots_in, slots_out, tank)
        if row is None:
            ctx.error("food-kitchen", "station %s is in culinary_table.py but not in Station.java" % sid, file=JAVA + "kitchen/Station.java")
        elif (row[0], row[1], float(row[2]), int(row[3]), int(row[4]), int(row[5] or 0)) != want:
            ctx.error("food-kitchen", "station %s differs: Java %s, table %s" % (sid, row, want), file=JAVA + "kitchen/Station.java")
    for sid in stations:
        if sid not in {s[0] for s in ALL_STATIONS}:
            ctx.error("food-kitchen", "station %s is in Station.java but not in culinary_table.py" % sid, file=JAVA + "kitchen/Station.java")


def check_kitchen_assets(ctx):
    lang = ctx.lang()
    foods = tag_values("culinary_foods") or set()
    ingredient_tag = tag_values("culinary_ingredients") or set()
    pickaxe = set((ctx.load(RES / "data/minecraft/tags/block/mineable/pickaxe.json") or {}).get("values", []))
    for ident, *_ in ALL_DISHES:
        if "%s:%s" % (MOD, ident) not in foods:
            ctx.error("food-kitchen", "dish %s is not in the item tag culinary_foods" % ident)
    for ident, *_ in ALL_INGREDIENTS:
        if "%s:%s" % (MOD, ident) not in ingredient_tag:
            ctx.error("food-kitchen", "ingredient %s is not in the item tag culinary_ingredients" % ident)
    for ident in [d[0] for d in ALL_DISHES] + [i[0] for i in ALL_INGREDIENTS]:
        if not (ASSETS / ("textures/item/culinary/%s.png" % ident)).exists():
            ctx.error("food-kitchen", "%s has no texture textures/item/culinary/%s.png" % (ident, ident))
        if ident not in ctx.item_models():
            ctx.error("food-kitchen", "%s has no item model" % ident)
        if "item.%s.%s" % (MOD, ident) not in lang and "block.%s.%s" % (MOD, ident) not in lang:  # placeable desserts
            ctx.error("food-kitchen", "%s has no lang key item.%s.%s" % (ident, MOD, ident))
    recipe_dirs = {}
    for sid, _, _, _, slots_in, slots_out, *_ in ALL_STATIONS:
        kind = STATION_RECIPE_TYPES[sid]
        recipe_dirs[sid] = DATA / "recipe" / kind / ("culinary2" if sid in STATIONS2_IDS else "culinary")
        for need, what in (("blockstates/%s.json" % sid, "blockstate"), ("models/block/%s/block.json" % sid, "block model"),
                           ("models/item/%s.json" % sid, "item model")):
            if not (ASSETS / need).exists():
                ctx.error("food-kitchen", "station %s has no %s (%s)" % (sid, what, need))
        for face in ("front", "side", "top"):
            if not (ASSETS / ("textures/block/culinary/%s_%s.png" % (sid, face))).exists():
                ctx.error("food-kitchen", "station %s has no texture %s_%s.png" % (sid, sid, face))
        if not (DATA / "loot_table/blocks" / (sid + ".json")).exists():
            ctx.error("food-kitchen", "station %s has no loot table" % sid)
        if not (DATA / "recipe/crafting/culinary" / (sid + ".json")).exists():
            ctx.error("food-kitchen", "station %s has no crafting recipe" % sid)
        if "%s:%s" % (MOD, sid) not in pickaxe:
            ctx.error("food-kitchen", "station %s is not in mineable/pickaxe" % sid)
        for key in ("block.%s.%s" % (MOD, sid), "block.%s.%s.tooltip.summary" % (MOD, sid), "createevenmorerecipes.recipe.%s" % kind):
            if key not in lang:
                ctx.error("food-kitchen", "station %s: lang key %s is missing" % (sid, key))
        if not list(recipe_dirs[sid].glob("*.json")):
            ctx.error("food-kitchen", "station %s has no recipes in %s" % (sid, recipe_dirs[sid].relative_to(ROOT)))
        # the boot refuses a recipe with more item inputs than the machine has slots (a repeat is an entry)
        for rpath in sorted(recipe_dirs[sid].glob("*.json")):
            node = json.loads(rpath.read_text(encoding="utf-8"))
            n_in = len({i.get("item") or i.get("tag") for i in node.get("ingredients", []) if "item" in i or "tag" in i})  # a repeat merges into one stack
            if n_in > slots_in:
                ctx.error("food-kitchen", "%s has %d item inputs but %s has %d slots" % (rpath.name, n_in, sid, slots_in), file=str(rpath))


def check_kitchen_recipes(ctx):
    made = set()
    for path, data in ctx.recipes():
        _, outputs = recipe_io(data)
        made |= outputs
        kind = str(data.get("type", ""))
        if kind == "%s:dish_plating" % MOD and not any(i.get("item") == "%s:dinner_plate" % MOD for i in data.get("ingredients", [])):
            ctx.error("food-kitchen", "%s: a Plating Station recipe needs a Dinner Plate" % path, file=path)
        if kind == "%s:frying" % MOD and not any("fluid" in i and i["fluid"] == "%s:plant_oil" % MOD for i in data.get("ingredients", [])):
            ctx.error("food-kitchen", "%s: a Deep Fryer recipe needs Plant Oil" % path, file=path)
    for ident in [d[0] for d in ALL_DISHES] + [i[0] for i in ALL_INGREDIENTS]:
        if ident not in made and ident not in NOT_CRAFTED2:
            ctx.error("food-kitchen", "%s is made by no recipe" % ident)


def check_larder(ctx):
    """Chat 3: the larder machines' recipe rules and gates, and nothing but crafting makes an Empty Can."""
    for path, data in ctx.recipes():
        kind = str(data.get("type", ""))
        items = [i.get("item") for i in data.get("ingredients", []) if "item" in i]
        fluids = [i.get("fluid") for i in data.get("ingredients", []) if "fluid" in i]
        if kind == "%s:canning" % MOD and "%s:empty_can" % MOD not in items:
            ctx.error("food-larder", "%s: a Canning Line recipe needs an Empty Can" % path, file=path)
        if kind == "%s:ice_cream_churning" % MOD and not set(fluids) <= {"minecraft:milk", "minecraft:water"}:
            ctx.error("food-larder", "%s: an Ice Cream Churn recipe takes Milk or Water, not %s" % (path, fluids), file=path)
        if kind == "%s:pickling" % MOD and fluids != ["minecraft:water"]:
            ctx.error("food-larder", "%s: a Pickling Crock recipe takes exactly Water, not %s" % (path, fluids), file=path)
        if kind in ("%s:confectionery" % MOD, "%s:canning" % MOD) and data.get("heat_requirement") != "heated":
            ctx.error("food-larder", "%s: this machine's recipes need heat_requirement heated" % path, file=path)
        _, outputs = recipe_io(data)
        if "empty_can" in outputs and kind != "minecraft:crafting_shapeless":
            ctx.error("food-larder", "%s makes an Empty Can: only the crafting table does (three Iron Nuggets, never a refund)" % path, file=path)
        if "empty_can" in outputs and items != ["minecraft:iron_nugget"] * 3:
            ctx.error("food-larder", "%s: an Empty Can is made from exactly three Iron Nuggets" % path, file=path)
    gates = {"ice_cream_churn": "%s:cold_plate" % MOD, "confectionery_kettle": "createevenmorerecipes:gated/plates/bronze",
             "canning_line": "createevenmorerecipes:gated/plates/cast_iron"}
    for sid, needle in gates.items():
        path = DATA / "recipe/crafting/culinary" / (sid + ".json")
        if path.exists() and needle not in path.read_text(encoding="utf-8"):
            ctx.error("food-larder", "%s: the crafting recipe must contain %s (Thermal / Cold Plate gate)" % (sid, needle), file=path)


def check_tags(ctx):
    for name, want in (("culinary_seeds", seed_ids()), ("culinary_foods", edible_ids()), ("culinary_spices", [s[0] for s in SPICES])):
        have = tag_values(name)
        if have is None:
            ctx.error("food-tag", "tag culinary_foods / culinary_seeds / culinary_spices file %s.json is missing" % name)
            continue
        for ident in want:
            if "%s:%s" % (MOD, ident) not in have:
                ctx.error("food-tag", "%s is not in the item tag %s" % (ident, name))


def culinary_ranks():
    ranks = {}
    for spec in CROPS:
        ranks[spec[1]] = 0
    for spec in CROPS:
        ranks[spec[2]] = max(ranks.get(spec[2], 1), 1) if spec[1] != spec[2] else 1
    for bid, cuttings, produce, _ in PERENNIALS:
        ranks[cuttings] = 0
        ranks[produce] = 1
    for spice in SPICES:
        ranks[spice[0]] = 2
    for ingredient in ALL_INGREDIENTS:
        ranks[ingredient[0]] = 2
    for have in (tag_values("culinary_foods") or ()):
        ident = have.split(":", 1)[1]
        ranks.setdefault(ident, 3)
    ranks.update(BAKERY_RANKS)  # Bakery chat 1: batter < sponge < cake < slice
    ranks.update(CHOCOLATIER_RANKS)  # Dessert Expansion chat 2
    ranks.update(FROZEN_RANKS)  # Dessert Expansion chat 3
    ranks.update(CANDY_RANKS)  # Dessert Expansion chat 5
    ranks.update(CUSTARD_RANKS)  # Dessert Expansion chat 6
    ranks.update(WORLD_SWEETS_RANKS)  # Dessert Expansion chat 7
    ranks.update(BOBA_RANKS)  # Dessert Expansion chat 8
    ranks.update(RANKS2)  # Culinary II: seed / cutting 0 < produce 1 < spice / staple 2 < food 3
    return ranks


def recipe_io(data):
    inputs, outputs = set(), set()
    for path, node in walk(data):
        if not path or not isinstance(node, str):
            continue
        key = path[-1]
        in_result = any(p in ("result", "results") for p in path if isinstance(p, str))
        if key == "id" and in_result:
            outputs.add(own(node) or node)
        elif key == "item" and not in_result:
            inputs.add(own(node) or node)
    return inputs, outputs


def check_recipes(ctx):
    ranks = culinary_ranks()
    graph = {}
    for path, data in ctx.recipes():
        inputs, outputs = recipe_io(data)
        cul_in = {i for i in inputs if i in ranks}
        cul_out = {o for o in outputs if o in ranks}
        for out in cul_out:
            if ranks[out] <= 1:
                ctx.error("food-source", "%s makes %s: seeds, cuttings and crop produce only come from loot tables, grass drops and "
                          "trades" % (path, out), file=path)
            lowest = max((ranks[i] for i in cul_in), default=-1)
            if cul_in and ranks[out] < lowest:
                ctx.error("food-loop", "%s turns a rank-%d item into %s (rank %d): food must not become an ingredient again"
                          % (path, lowest, out, ranks[out]), file=path)
            if out in cul_in:
                ctx.error("food-loop", "%s consumes and makes %s" % (path, out), file=path)
        for i in cul_in:
            graph.setdefault(i, set()).update(cul_out)
    # cycle search over the culinary items
    state = {}

    def visit(node, stack):
        state[node] = 1
        for nxt in sorted(graph.get(node, ())):
            if state.get(nxt) == 1:
                ctx.error("food-loop", "recipes form a cycle: %s" % " -> ".join(stack + [node, nxt]))
            elif nxt not in state:
                visit(nxt, stack + [node])
        state[node] = 2

    for node in sorted(graph):
        if node not in state:
            visit(node, [])


DRINK_ROW = re.compile(r'Fluids2Drinks\.register\("(\w+)",\s*"(\w+)",\s*(true|false),\s*(true|false),\s*(\d+),\s*([\d.]+)f')
FLUID_DEF = re.compile(r'ExpansionFluids\.def\("(\w+):(\w+):(\w+)')
DRINK_MACHINES = {"tea_pressing": ({"minecraft:water", "minecraft:milk"}, True), "espresso": ({"minecraft:water", "minecraft:milk"}, True),
                  "shaking": (None, False), "soda_dispensing": ({MOD + ":sparkling_water"}, False)}


def check_drinks(ctx):
    """Chat 4: the drink table against the generated Java, the drinks' assets and sources, the drink machines' recipe rules and gates."""
    table = read(JAVA + "drinks/CulinaryDrinkTable.java")
    rows = {m.group(1): m.groups() for m in DRINK_ROW.finditer(table)}
    fluids = {m.group(1): m.groups() for m in FLUID_DEF.finditer(read(JAVA + "drinks/CulinaryFluids.java"))}
    lang = ctx.lang()
    drinks_tag = set((ctx.load(DATA / "tags/fluid/drinks.json") or {}).get("values", []))
    buckets = tag_values("culinary_drink_buckets") or set()
    made = set()
    for _, data in ctx.recipes():
        for r in data.get("results", []) if isinstance(data.get("results"), list) else []:
            if isinstance(r, dict) and "amount" in r:
                made.add(r.get("id"))
    for row in DRINKS:
        fid, name, tint, container, alcoholic, nutrition, saturation = row[:7]
        item = fid + "_bottle" if container == "bottle" else "mug_of_" + fid
        java = rows.get(fid)
        want = (fid, item, "true" if container == "mug" else "false", "true" if alcoholic else "false", str(nutrition), str(saturation))
        if java is None:
            ctx.error("food-drinks", "drink %s is in culinary_drinks_table.py but not in CulinaryDrinkTable.java (run gen_culinary_drinks.py)" % fid)
        elif (java[0], java[1], java[2], java[3], java[4], str(float(java[5]))) != want[:5] + (str(float(want[5])),):
            ctx.error("food-drinks", "drink %s differs: Java %s, table %s" % (fid, java, want), file=JAVA + "drinks/CulinaryDrinkTable.java")
        if fid not in fluids or fluids[fid][2].upper() != tint.upper():
            ctx.error("food-drinks", "fluid %s is missing from CulinaryFluids.java or has another tint" % fid, file=JAVA + "drinks/CulinaryFluids.java")
        if nutrition > 20 or saturation > 1.2:
            ctx.error("food-cap", "%s: nutrition %s / saturation %s is above the cap (20 / 1.2)" % (fid, nutrition, saturation))
        for need in ("textures/item/culinary/%s.png" % item, "models/item/%s.json" % item, "textures/item/fluid_expansion/%s_bucket.png" % fid):
            if not (ASSETS / need).exists():
                ctx.error("food-drinks", "drink %s has no %s" % (fid, need))
        for key in ("item.%s.%s" % (MOD, item), "item.%s.%s_bucket" % (MOD, fid), "fluid_type.%s.%s" % (MOD, fid),
                    "%s.info.fluids.%s" % (MOD, fid)):
            if key not in lang:
                ctx.error("food-drinks", "drink %s: lang key %s is missing" % (fid, key))
        for fluid in (fid, "flowing_" + fid):
            if "%s:%s" % (MOD, fluid) not in drinks_tag:
                ctx.error("food-drinks", "fluid %s is not in the fluid tag drinks (the Beverage Tap would ignore it)" % fluid)
        if "%s:%s_bucket" % (MOD, fid) not in buckets:
            ctx.error("food-drinks", "%s_bucket is not in the item tag culinary_drink_buckets" % fid)
        filling = DATA / "recipe/filling/culinary" / (item + ".json")
        if not filling.exists():
            ctx.error("food-drinks", "drink %s has no Spout recipe %s" % (fid, filling.relative_to(ROOT)))
        if "%s:%s" % (MOD, fid) not in made:
            ctx.error("food-drinks", "no recipe makes the fluid %s" % fid)
    if set(rows) - {d[0] for d in DRINKS}:
        ctx.error("food-drinks", "CulinaryDrinkTable.java has drinks missing from culinary_drinks_table.py: %s" % sorted(set(rows) - {d[0] for d in DRINKS}))
    for path, data in ctx.recipes():
        kind = str(data.get("type", "")).replace(MOD + ":", "")
        if kind not in DRINK_MACHINES and kind not in ("roasting", "withering"):
            continue
        heat = data.get("heat_requirement")
        if kind in ("tea_pressing", "espresso", "roasting") and heat != "heated":
            ctx.error("food-drinks", "%s: this machine's recipes need heat_requirement heated" % path, file=path)
        if kind in ("withering", "shaking", "soda_dispensing") and heat:
            ctx.error("food-drinks", "%s: this machine takes no heat requirement" % path, file=path)
        if kind in DRINK_MACHINES:
            allowed, _ = DRINK_MACHINES[kind]
            fluids_in = [i for i in data.get("ingredients", []) if "fluid" in i]
            fluids_out = [r for r in data.get("results", []) if "amount" in r]
            if len(fluids_in) != 1 or len(fluids_out) != 1 or len(data.get("results", [])) != 1:
                ctx.error("food-drinks", "%s: a %s recipe takes exactly one fluid and pours exactly one fluid" % (path, kind), file=path)
                continue
            if kind == "soda_dispensing" and fluids_out[0].get("id", "").endswith("_float"):
                allowed = {MOD + ":" + d for d in ("cola", "cream_soda", "berry_soda", "apple_soda")}  # a float starts from a soda
            if allowed is not None and fluids_in[0]["fluid"] not in allowed:
                ctx.error("food-drinks", "%s: a %s recipe takes %s, not %s" % (path, kind, sorted(allowed), fluids_in[0]["fluid"]), file=path)
            if fluids_out[0]["amount"] != 250 or fluids_in[0]["amount"] != 250:
                ctx.error("food-drinks", "%s: a %s recipe moves 250 mB in and 250 mB out" % (path, kind), file=path)
    gates = {"tea_press": ("createevenmorerecipes:andesite_mechanism", True), "withering_rack": ("createevenmorerecipes:andesite_mechanism", True),
             "coffee_roaster": ("createevenmorerecipes:gated/plates/cast_iron", False), "espresso_machine": ("create:precision_mechanism", False),
             "cocktail_shaker": ("create:precision_mechanism", False), "soda_fountain": ("%s:cold_plate" % MOD, False)}
    for sid, (needle, frontier) in gates.items():
        path = DATA / "recipe/crafting/culinary" / (sid + ".json")
        if not path.exists():
            continue
        text = path.read_text(encoding="utf-8")
        if needle not in text:
            ctx.error("food-drinks", "%s: the crafting recipe must contain %s" % (sid, needle), file=path)
        if frontier and any(w in text for w in ("bronze", "cast_iron", "steel", "blazesteel", "thermal_mechanism")):
            ctx.error("food-drinks", "%s is Frontier tier: no Bronze, Cast Iron, Steel, Blazesteel or Thermal Mechanism" % sid, file=path)
    for _, item, _, _ in drink_items():
        if item not in (ctx.item_models() or ()):
            ctx.error("food-drinks", "%s has no item model" % item)


def check_chat5(ctx):
    """Chat 5: the Compressed twins, the Food Factory recipes, the dining decor and the Pantry."""
    java = read(JAVA + "twins/CulinaryTwins.java")
    stations = re.search(r"STATIONS = List\.of\((.*?)\);", java, re.S)
    ids = [m.lower() for m in re.findall(r"Station\.(\w+)", stations.group(1))] if stations else []
    if not ids:
        ctx.error("food-twins", "CulinaryTwins.java: STATIONS not found")
    lang = ctx.lang()
    pick = set((ctx.load(RES / "data/minecraft/tags/block/mineable/pickaxe.json") or {}).get("values", []))
    food = (tag_values("culinary_foods") or set()) | (tag_values("culinary_ingredients") or set())
    for sid in ids:
        twin = "compressed_" + sid
        for rel in ("blockstates/%s.json" % twin, "models/item/%s.json" % twin):
            if not (ASSETS / rel).exists():
                ctx.error("food-twins", "%s: missing %s" % (twin, rel), file=str(ASSETS / rel))
        for face in ("front", "side", "top"):
            if not (ASSETS / ("textures/block/culinary/%s_%s.png" % (twin, face))).exists():
                ctx.error("food-twins", "%s: missing texture %s" % (twin, face))
        if not (DATA / ("loot_table/blocks/%s.json" % twin)).exists():
            ctx.error("food-twins", "%s: missing loot table" % twin)
        if "%s:%s" % (MOD, twin) not in pick:
            ctx.error("food-twins", "%s: missing from mineable/pickaxe" % twin)
        recipe = DATA / ("recipe/crafting/culinary/twins/%s.json" % twin)
        text = recipe.read_text(encoding="utf-8") if recipe.exists() else ""
        if not text:
            ctx.error("food-twins", "%s: missing crafting recipe" % twin)
        elif "%s:thermal_mechanism" % MOD not in text or '"%s:%s"' % (MOD, sid) not in text:
            ctx.error("food-twins", "%s: the recipe needs a Thermal Mechanism (Thermal gate) and the plain %s" % (twin, sid), file=str(recipe))
        if not ("block.%s.%s" % (MOD, twin)) in lang:
            ctx.error("food-twins", "%s: missing lang name" % twin)
    for path, data in ctx.recipes():
        if data.get("type") != "%s:grand_multiblock" % MOD or data.get("machine") != "food_factory":
            if "/food_factory/" in path.replace("\\", "/") and data.get("machine") != "food_factory":
                ctx.error("food-twins", "%s: a Food Factory recipe needs machine food_factory" % path, file=path)
            continue
        for res in data.get("results", []):
            if "amount" in res:  # a drink (fluid result)
                continue
            name = res.get("id", "")
            if name not in food:
                ctx.error("food-twins", "%s: result %s is not a Culinary food or ingredient" % (path, name), file=path)
            if res.get("count", 1) > 16:
                ctx.error("food-twins", "%s: result count %s is above 16" % (path, res.get("count")), file=path)
    pieces = read(JAVA + "decor/DiningPieces.java")
    for pid in re.findall(r'new Piece\("(\w+)"', pieces):
        for rel in ("blockstates/%s.json" % pid, "models/block/culinary/decor/%s.json" % pid, "models/item/%s.json" % pid):
            if not (ASSETS / rel).exists():
                ctx.error("food-decor", "%s: missing %s" % (pid, rel))
        for rel in ("loot_table/blocks/%s.json" % pid, "recipe/crafting/culinary/decor/%s.json" % pid):
            if not (DATA / rel).exists():
                ctx.error("food-decor", "%s: missing %s" % (pid, rel))
        if not ("block.%s.%s" % (MOD, pid)) in lang:
            ctx.error("food-decor", "%s: missing lang name" % pid)
    for row in re.findall(r"\{([\d., ]+)\}", pieces):
        vals = [float(v) for v in row.split(",")]
        if len(vals) == 6 and (min(vals) < 0 or max(vals) > 16 or vals[0] >= vals[3] or vals[1] >= vals[4] or vals[2] >= vals[5]):
            ctx.error("food-decor", "DiningPieces.java: box {%s} is empty or outside 0..16" % row)
    for pid in ("pantry_cabinet", "food_display_case"):
        for rel in ("blockstates/%s.json" % pid, "models/block/culinary/decor/%s.json" % pid, "models/item/%s.json" % pid):
            if not (ASSETS / rel).exists():
                ctx.error("food-decor", "%s: missing %s" % (pid, rel))
        recipe = DATA / ("recipe/crafting/culinary/decor/%s.json" % pid)
        if not recipe.exists() or "%s:dinner_plate" % MOD not in recipe.read_text(encoding="utf-8"):
            ctx.error("food-decor", "%s: the crafting recipe needs a Dinner Plate" % pid)
        if not (DATA / ("loot_table/blocks/%s.json" % pid)).exists() or not ("block.%s.%s" % (MOD, pid)) in lang:
            ctx.error("food-decor", "%s: missing loot table or lang name" % pid)
    if "MENUS.register(modEventBus)" not in read(JAVA + "pantry/Pantry.java"):
        ctx.error("food-decor", "Pantry.java must register its menu type (MENUS.register(modEventBus))")


NO_ITEM_BLOCKS = {"%s:%s" % (MOD, p[0]) for p in PERENNIALS}  # planted blocks that only a place trigger names


def check_final(ctx):
    """Chat 6: the finished update. Every advancement has a parent, lang and existing items; every kitchen food and ingredient has a
    recipe that makes it; every machine has an info page, an advancement and a Ponder scene entry."""
    import json
    adv_dir = DATA / "advancement/culinary"
    lang = ctx.lang()
    known = {p.stem for p in adv_dir.glob("*.json")} | {p.stem for p in (DATA / "advancement/culinary2").glob("*.json")}  # Culinary II machines
    for path in sorted(adv_dir.glob("*.json")):
        data = json.loads(path.read_text(encoding="utf-8"))
        parent = data.get("parent")
        if parent and parent.split("/", 1)[-1] not in known:
            ctx.error("food-final", "%s: parent %s does not exist" % (path.name, parent), file=str(path))
        for key in ("title", "description"):
            if data["display"][key].get("translate") not in lang:
                ctx.error("food-final", "%s: missing lang key %s" % (path.name, data["display"][key].get("translate")))
        items = [data["display"]["icon"]["id"]]
        for crit in data["criteria"].values():
            cond = crit.get("conditions", {})
            for entry in cond.get("items", []):
                items.append(entry.get("items"))
            for loc in cond.get("location", []):
                items.append(loc.get("block"))
        for item in items[:1] + [i for i in items[1:] if i not in NO_ITEM_BLOCKS]:
            if isinstance(item, str) and item.startswith(MOD + ":") and not (ASSETS / ("models/item/%s.json" % item.split(":", 1)[1])).exists():
                ctx.error("food-final", "%s: item %s has no item model" % (path.name, item), file=str(path))
    made = set()
    for path, data in ctx.recipes():
        made |= recipe_io(data)[1]
    for item in [d[0] for d in ALL_DISHES] + [i[0] for i in ALL_INGREDIENTS]:
        if item not in made and item not in NOT_CRAFTED2:  # a Feast block gives its servings, no recipe does
            ctx.error("food-final", "%s: no recipe makes it" % item)
    ponder = read(JAVA + "ponder/CulinaryPonderTags.java")
    for station in ALL_STATIONS:
        sid = station[0] if isinstance(station, (list, tuple)) else station
        if "createevenmorerecipes.info.culinary.%s" % sid not in lang and "createevenmorerecipes.info.culinary2.%s" % sid not in lang:
            ctx.error("food-final", "%s: missing JEI info page" % sid)
        if sid not in known:
            ctx.error("food-final", "%s: no advancement" % sid)
        if not ponder:
            continue
        if '"%s"' % sid not in ponder:
            ctx.error("food-final", "%s: not listed in CulinaryPonderTags" % sid)
    if not ponder:
        ctx.error("food-final", "culinary/ponder/CulinaryPonderTags.java is missing")


def check_bakery(ctx):
    """Bakery chat 1: frosting fluids against BakeryFluids.java, cake blocks (blockstate, 7 bite models, loot, lang, one slice per
    cake, a cutting recipe into 7 slices, a Decorating Station recipe), the Decorating Station's frosting rule, no recipe that
    turns a cake or slice back into an ingredient."""
    fluids = read(JAVA + "bakery/BakeryFluids.java")
    java_ids = set(re.findall(r'ExpansionFluids\.def\("(\w+):', fluids))
    if java_ids != {f[0] for f in FROSTINGS}:
        ctx.error("food-bakery", "BakeryFluids.java and culinary_bakery_table.py frostings differ: %s (run gen_culinary_bakery.py)"
                  % sorted(java_ids ^ {f[0] for f in FROSTINGS}))
    cakes_java = read(JAVA + "bakery/BakeryCakes.java")
    lang = ctx.lang()
    for cid, _, slice_id, *_ in CAKES:
        if 'cake("%s"' % cid not in cakes_java:
            ctx.error("food-bakery", "cake %s is in culinary_bakery_table.py but not in BakeryCakes.java" % cid)
        for rel in ["blockstates/%s.json" % cid, "models/item/%s.json" % cid] + ["models/block/culinary/cake/%s_%d.json" % (cid, b) for b in range(7)]:
            if not (ASSETS / rel).exists():
                ctx.error("food-bakery", "cake %s: missing %s" % (cid, rel))
        for face in ("top", "side", "inside", "bottom"):
            if not (ASSETS / ("textures/block/culinary/%s_%s.png" % (cid, face))).exists():
                ctx.error("food-bakery", "cake %s: missing texture %s" % (cid, face))
        if not (DATA / ("loot_table/blocks/%s.json" % cid)).exists() or "block.%s.%s" % (MOD, cid) not in lang:
            ctx.error("food-bakery", "cake %s: missing loot table or lang name" % cid)
        for rel in ("recipe/cake_decorating/culinary/%s.json" % cid, "recipe/cutting/culinary/%s.json" % slice_id):
            if not (DATA / rel).exists():
                ctx.error("food-bakery", "cake %s: missing recipe %s" % (cid, rel))
    for path, data in ctx.recipes():
        if data.get("type") == "%s:cake_decorating" % MOD:
            fl = [i for i in data.get("ingredients", []) if "fluid" in i]
            if len(fl) != 1 or fl[0].get("amount") != 250 or not fl[0]["fluid"].split(":")[1] in {f[0] for f in FROSTINGS}:
                ctx.error("food-bakery", "%s: a cake decorating recipe needs exactly 250 mB of one frosting" % path, file=path)
    if "Station.DECORATING_STATION" not in read(JAVA + "kitchen/Station.java") and "DECORATING_STATION(" not in read(JAVA + "kitchen/Station.java"):
        ctx.error("food-bakery", "Station.java has no DECORATING_STATION row")
    frostings = {f[0] for f in FROSTINGS}
    for path, data in ctx.recipes():
        kind = str(data.get("type", "")).replace(MOD + ":", "")
        fl = [i for i in data.get("ingredients", []) if "fluid" in i]
        if kind == "glazing" and (len(fl) != 1 or fl[0]["fluid"].split(":")[1] not in frostings or fl[0].get("amount", 0) > 100):
            ctx.error("food-bakery", "%s: a Glazing Rack recipe takes one frosting, at most 100 mB" % path, file=path)
        if kind == "sourdough" and any(f["fluid"] not in ("minecraft:water", MOD + ":plant_oil") for f in fl):
            ctx.error("food-bakery", "%s: a Sourdough Crock recipe takes Water or Plant Oil" % path, file=path)
    starter = DATA / "recipe/sourdough/culinary/sourdough_starter.json"
    if starter.exists():
        items = {i.get("item") for i in (ctx.load(starter) or {}).get("ingredients", []) if "item" in i}
        if items != {"create:wheat_flour"}:
            ctx.error("food-bakery", "sourdough_starter must be made from Wheat Flour only (no food loop), not %s" % sorted(items), file=str(starter))
    else:
        ctx.error("food-bakery", "recipe/sourdough/culinary/sourdough_starter.json is missing")
    for ident, rank in BAKERY_RANKS.items():
        if rank < 4:
            ctx.error("food-bakery", "%s: rank %d is below 4 (a Chocolate Bar is rank 3)" % (ident, rank))


def check_showpieces(ctx):
    """Bakery chat 3: the Wedding / Birthday Cake files, the Cake Stand, Cake Dome and Cupcake Tower, Sugar Rush capped at level I with
    the dessert tag, the Number Candle stonecutting recipes and the cupcake tag."""
    java = read(JAVA + "bakery/BakeryShowpieces.java") + read(JAVA + "bakery/BakeryShowpieceFoods.java")
    lang = ctx.lang()
    for cid, _, slice_id, *_ in SHOWPIECE_CAKES:
        if 'registerBlock("%s"' % cid not in java:
            ctx.error("food-bakery", "showpiece cake %s is in culinary_bakery_table.py but not in BakeryShowpieces.java" % cid)
        for rel in ["blockstates/%s.json" % cid, "models/item/%s.json" % cid]:
            if not (ASSETS / rel).exists():
                ctx.error("food-bakery", "showpiece cake %s: missing %s" % (cid, rel))
        for face in ("top", "side", "inside", "bottom"):
            if not (ASSETS / ("textures/block/culinary/%s_%s.png" % (cid, face))).exists():
                ctx.error("food-bakery", "showpiece cake %s: missing texture %s" % (cid, face))
        for rel in ("loot_table/blocks/%s.json" % cid, "recipe/cake_decorating/culinary/%s.json" % cid, "recipe/cutting/culinary/%s.json" % slice_id):
            if not (DATA / rel).exists():
                ctx.error("food-bakery", "showpiece cake %s: missing %s" % (cid, rel))
        if "block.%s.%s" % (MOD, cid) not in lang:
            ctx.error("food-bakery", "showpiece cake %s: missing lang name" % cid)
    for tiers in (1, 2, 3):
        for bites in range(7):
            if not (ASSETS / ("models/block/culinary/cake/wedding_cake_%d_%d.json" % (tiers, bites))).exists():
                ctx.error("food-bakery", "wedding_cake: missing model for tiers %d bites %d (run gen_culinary_showpieces.py)" % (tiers, bites))
    for d in range(10):
        if not (DATA / ("recipe/stonecutting/culinary/number_candle_%d.json" % d)).exists():
            ctx.error("food-bakery", "number_candle_%d: missing stonecutting recipe" % d)
    for ident in [d[0] for d in SHOWPIECE_DISHES] + [i[0] for i in SHOWPIECE_INGREDIENTS]:
        if 'dish("%s"' % ident not in java and 'ingredient("%s"' % ident not in java:
            ctx.error("food-bakery", "%s is in culinary_bakery_table.py but not in BakeryShowpieceFoods.java" % ident)
    for block in ("cake_stand", "cupcake_tower"):
        for rel in ("blockstates/%s.json" % block, "models/item/%s.json" % block):
            if not (ASSETS / rel).exists():
                ctx.error("food-bakery", "%s: missing %s" % (block, rel))
        if "block.%s.%s" % (MOD, block) not in lang:
            ctx.error("food-bakery", "%s: missing lang name" % block)
    rush = read(JAVA + "bakery/SugarRush.java")
    if not re.search(r"new MobEffectInstance\(SUGAR_RUSH, DURATION, 0,", rush) or "DURATION = 400" not in rush:
        ctx.error("food-bakery", "SugarRush must stay level I (amplifier 0) and 400 ticks: no stacking")
    desserts = DATA / "tags/item/culinary_desserts.json"
    if not desserts.exists() or len((ctx.load(desserts) or {}).get("values", [])) < 20:
        ctx.error("food-bakery", "tags/item/culinary_desserts.json is missing or short (run gen_culinary_showpieces.py)")
    cupcakes = {v.split(":")[1] for v in (ctx.load(DATA / "tags/item/cupcakes.json") or {}).get("values", [])} if (DATA / "tags/item/cupcakes.json").exists() else set()
    if cupcakes != {"vanilla_cupcake"} | {c[0] for c in FROSTED_CUPCAKES}:
        ctx.error("food-bakery", "tags/item/cupcakes.json differs from the cupcake table: %s" % sorted(cupcakes))


PINATA_SWEETS = {"hard_candy", "lollipop", "gummy_bears", "marshmallow", "toffee", "sprinkles"}


def check_chocolatier(ctx):
    """Bakery chat 4: the Cooling Rack and Chocolate Fountain recipes (one frosting, at most 250 mB, up to 4 item entries), the
    Gingerbread House (7 bite models, blockstate, loot, recipe), the Pinata (4 hit models, loot of sugar sweets only) and the baker decor."""
    lang = ctx.lang()
    frostings = {f[0] for f in FROSTINGS}
    for path, data in ctx.recipes():
        kind = str(data.get("type", "")).replace(MOD + ":", "")
        if kind not in ("bakery_cooling", "chocolate_dipping"):
            continue
        fl = [i for i in data.get("ingredients", []) if "fluid" in i]
        if len(fl) != 1 or fl[0]["fluid"].split(":")[1] not in frostings or fl[0].get("amount", 0) > 250:
            ctx.error("food-bakery", "%s: a %s recipe takes one frosting, at most 250 mB" % (path, kind), file=path)
        if len([i for i in data.get("ingredients", []) if "fluid" not in i]) > 4:
            ctx.error("food-bakery", "%s: a %s recipe takes at most 4 item entries" % (path, kind), file=path)
    for ident, *_ in CHOC_DISHES:
        if 'dish("%s"' % ident not in read(JAVA + "bakery/BakeryChocolatierFoods.java"):
            ctx.error("food-bakery", "%s is in culinary_bakery_table.py but not in BakeryChocolatierFoods.java" % ident)
    for block, states in (("gingerbread_house", ["bites=%d" % b for b in range(7)]), ("pinata", ["hits=%d" % h for h in range(4)])):
        for rel in ("blockstates/%s.json" % block, "models/item/%s.json" % block):
            if not (ASSETS / rel).exists():
                ctx.error("food-bakery", "%s: missing %s" % (block, rel))
        if not (DATA / ("loot_table/blocks/%s.json" % block)).exists() or "block.%s.%s" % (MOD, block) not in lang:
            ctx.error("food-bakery", "%s: missing loot table or lang name" % block)
        state_file = ctx.load(ASSETS / ("blockstates/%s.json" % block)) or {}
        for state in states:
            model = (state_file.get("variants", {}).get(state) or {}).get("model", "")
            if not model or not (ASSETS / ("models/block/culinary/%s.json" % model.split("culinary/")[-1])).exists():
                ctx.error("food-bakery", "%s: no model for %s" % (block, state))
    if not (DATA / "recipe/cake_decorating/culinary/gingerbread_house.json").exists():
        ctx.error("food-bakery", "gingerbread_house: missing the Decorating Station recipe")
    loot = ctx.load(DATA / "loot_table/blocks/pinata.json") or {}
    dropped = {e.get("name", "").split(":")[-1] for pool in loot.get("pools", []) for e in pool.get("entries", [])}
    if not (dropped - {"pinata"}) <= PINATA_SWEETS or not (dropped - {"pinata"}):
        ctx.error("food-bakery", "pinata loot drops %s: only sugar sweets %s are allowed (no metal, gem or chocolate bar)"
                  % (sorted(dropped - {"pinata"}), sorted(PINATA_SWEETS)))
    for piece in BAKER_DECOR:
        if "block.%s.%s" % (MOD, piece) not in lang or not (DATA / ("recipe/crafting/culinary/decor/%s.json" % piece)).exists():
            ctx.error("food-bakery", "baker decor %s: missing lang name or recipe" % piece)


def run(ctx):
    check_java(ctx)
    check_kitchen_java(ctx)
    check_assets(ctx)
    check_kitchen_assets(ctx)
    check_tags(ctx)
    check_recipes(ctx)
    check_kitchen_recipes(ctx)
    check_larder(ctx)
    check_drinks(ctx)
    check_bakery(ctx)
    check_showpieces(ctx)
    check_chocolatier(ctx)
    check_chat5(ctx)
    check_final(ctx)


if __name__ == "__main__":
    sys.exit(cli(NAME, run))

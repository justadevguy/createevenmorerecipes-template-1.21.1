#!/usr/bin/env python3
"""Culinary II chat 2, Orchard: four fruit trees (Lemon, Orange, Olive, Peach: sapling, fruiting leaves, fruit, the tree feature), the
orchard decor (Fruit Crate, Orchard Ladder, Picking Basket) and their assets, loot, recipes, tags and lang. Never hand-edit what it
writes.

Usage (repo root, needs Pillow): python3 tools/culinary2/gen_culinary2_orchard.py

Writes, all under src/main/resources/ (deterministic; a rerun leaves git status clean):
  textures/block/culinary/<tree>_leaves(_ripe).png, <tree>_sapling.png, decor/orchard_*.png, textures/item/culinary/<fruit>.png
  models/block/culinary/<tree>_leaves(_ripe).json, <tree>_sapling.json, decor/<piece>.json; models/item/*; blockstates/*
  loot_table/blocks/<tree>_leaves|<tree>_sapling|<piece>.json; recipe/crafting/culinary2/<piece>.json
  data/createevenmorerecipes/worldgen/configured_feature/<tree>_tree.json
  tags: minecraft blocks leaves / saplings / mineable/hoe / mineable/axe and items leaves / saplings (appended), compostables (appended)
  lang: the trees, the fruit, the decor, the info pages `createevenmorerecipes.info.culinary2.{fruit_tree,orchard_decor}`
  culinary2/orchard/OrchardPieces.java (generated: the boxes of the orchard decor, model and collision shape in one)
The foods and the machines are written by gen_culinary2_pressing.py. Java mirrors: culinary2/orchard/OrchardTrees.java (ids, fruit,
nutrition, fruit count), FruitLeavesBlock (ripening odds, `FRUIT_RIPEN_ODDS` in the table); tools/check_food2.py compares them.
Numbers copied by hand into lang and the guide: a random tick ripens an unripe leaf 1 time in 8; a ripe leaf gives 1 to 2 fruit (Olive
1 to 3); saplings drop from the leaves with 2% (fortune raises it).
"""

import json
import random
import sys
from pathlib import Path

HERE = Path(__file__).resolve().parent
sys.path.insert(0, str(HERE))
sys.path.insert(0, str(HERE.parent / "culinary"))
from culinary_common import ASSETS, DATA, MOD, MODID_DATA, ROOT, append_tag, asset, mod, write_json, write_lang  # noqa: E402
from culinary2_table import (FRUIT_RIPEN_ODDS, NAMES2, ORCHARD_DECOR2, ORCHARD_DECOR_RECIPES2, TREES2, TREE_FRUIT_ART)  # noqa: E402
import gen_culinary_core as core  # noqa: E402
from gen_culinary_core import BTEX, ITEX  # noqa: E402
from gen_culinary_decor import faces as _faces, planks as _planks  # noqa: E402
from workshop_common import save_texture, write_model  # noqa: E402

# Recipes that share a grid get their signature item back when this script exits (tools/recipe_variants.py).
sys.path.insert(0, str(Path(__file__).resolve().parents[1]))
import recipe_variants  # noqa: E402,F401

JAVA = ROOT / "src/main/java/com/more_recipes/even_more_recipes/culinary2/orchard/OrchardPieces.java"
DECOR_TEX = "block/culinary/decor"
RECIPES = MODID_DATA / "recipe"
FEATURES = MODID_DATA / "worldgen/configured_feature"


def title(ident):
    return NAMES2.get(ident) or ident.replace("_", " ").title()


# ---- Textures ------------------------------------------------------------------------------------------------------------

def leaves_texture(tree, ripe):
    tid, greens, fruit = tree[0], tree[6], tree[7]
    img = core.new_image()
    rnd = random.Random("%s_leaves" % tid)
    for y in range(16):
        for x in range(16):
            if rnd.random() < 0.13:
                continue  # a hole: the leaf is cutout
            core.put(img, x, y, greens[rnd.randrange(3)])
    fr = random.Random("%s_fruit" % tid)
    spots = [(fr.randrange(2, 14), fr.randrange(2, 14)) for _ in range(6)]
    for x, y in spots:
        if ripe:
            core.circle(img, x, y, 1.3, fruit, core.shade(fruit, 0.55))
            core.put(img, x - 1, y - 1, core.lighten(fruit, 1.4))
        else:
            core.circle(img, x, y, 0.6, (176, 206, 120))  # a small green bud
    return img


def sapling_texture(tree):
    tid, greens, fruit = tree[0], tree[6], tree[7]
    img = core.new_image()
    rnd = random.Random("%s_sapling" % tid)
    for y in range(9, 16):
        for x in (7, 8):
            core.put(img, x, y, (112, 78, 46) if x == 7 else (92, 62, 36))
    for y in range(1, 11):
        for x in range(3, 13):
            d = ((x - 7.5) ** 2 + (y - 5.5) ** 2) ** 0.5
            if d < 4.6 and rnd.random() < 0.9:
                core.put(img, x, y, greens[rnd.randrange(3)])
    core.put(img, 5, 5, fruit)
    core.put(img, 9, 7, fruit)
    return img


def fruit_item(produce):
    shape, colour = TREE_FRUIT_ART[produce]
    template = {"round": core.ROUND, "pile": core.PILE}[shape]
    return core.paint(template, core.item_palette(colour, S=(62, 122, 52)))


def wood_texture():
    return _planks((200, 160, 100), "orchard_wood", 0.82)


def straw_texture():
    img, rnd = core.new_image(), random.Random("orchard_straw")
    for y in range(16):
        for x in range(16):
            base = (222, 190, 112) if (x + y) % 4 < 2 else (196, 160, 84)
            core.put(img, x, y, core.shade(base, 0.92 + rnd.random() * 0.16))
    return img


def fruit_texture():
    img, rnd = core.new_image(), random.Random("orchard_fruit")
    for y in range(16):
        for x in range(16):
            core.put(img, x, y, core.shade((96, 70, 44), 0.8 + rnd.random() * 0.3))
    for colour in ((246, 222, 60), (244, 150, 34), (248, 170, 124), (246, 222, 60), (244, 150, 34), (248, 170, 124)):
        for _ in range(5):
            x, y = rnd.randrange(1, 15), rnd.randrange(1, 15)
            core.circle(img, x, y, 1.7, colour, core.shade(colour, 0.55))
    return img


def textures():
    for tree in TREES2:
        save_texture("%s/%s_leaves" % (BTEX, tree[0]), leaves_texture(tree, False))
        save_texture("%s/%s_leaves_ripe" % (BTEX, tree[0]), leaves_texture(tree, True))
        save_texture("%s/%s_sapling" % (BTEX, tree[0]), sapling_texture(tree))
        save_texture("%s/%s" % (ITEX, tree[2]), fruit_item(tree[2]))
    save_texture(DECOR_TEX + "/orchard_wood", wood_texture())
    save_texture(DECOR_TEX + "/orchard_straw", straw_texture())
    save_texture(DECOR_TEX + "/orchard_fruit", fruit_texture())


# ---- Models, blockstates --------------------------------------------------------------------------------------------------

def _fmt(v):
    return int(v) if float(v) == int(v) else v


def _element(b):
    x0, y0, z0, x1, y1, z1, key = b
    return {"from": [_fmt(x0), _fmt(y0), _fmt(z0)], "to": [_fmt(x1), _fmt(y1), _fmt(z1)],
            "faces": _faces(*[_fmt(v) for v in b[:6]], key)}


def decor_model(boxes):
    keys = sorted({b[-1] for b in boxes})
    return {"parent": "minecraft:block/block", "textures": {**{k: mod("%s/orchard_%s" % (DECOR_TEX, k)) for k in keys},
                                                           "particle": mod("%s/orchard_%s" % (DECOR_TEX, boxes[0][-1]))},
            "elements": [_element(b) for b in boxes]}


def models():
    for tree in TREES2:
        tid = tree[0]
        for suffix in ("", "_ripe"):
            write_model("block/culinary/%s_leaves%s" % (tid, suffix), {
                "parent": "minecraft:block/cube_all", "render_type": "minecraft:cutout_mipped",
                "textures": {"all": mod("%s/%s_leaves%s" % (BTEX, tid, suffix))}})
        asset("blockstates/%s_leaves.json" % tid, {"variants": {
            "ripe=false": {"model": mod("block/culinary/%s_leaves" % tid)},
            "ripe=true": {"model": mod("block/culinary/%s_leaves_ripe" % tid)}}})
        asset("models/item/%s_leaves.json" % tid, {"parent": mod("block/culinary/%s_leaves" % tid)})
        write_model("block/culinary/%s_sapling" % tid, {
            "parent": "minecraft:block/cross", "render_type": "minecraft:cutout",
            "textures": {"cross": mod("%s/%s_sapling" % (BTEX, tid))}})
        asset("blockstates/%s_sapling.json" % tid, {"variants": {"": {"model": mod("block/culinary/%s_sapling" % tid)}}})
        core.item_model("%s_sapling" % tid, "%s/%s_sapling" % (BTEX, tid))
        core.item_model(tree[2], "%s/%s" % (ITEX, tree[2]))
    for pid, (_, boxes, _) in ORCHARD_DECOR2.items():
        write_json(ASSETS / ("models/block/culinary/decor/%s.json" % pid), decor_model(boxes))
        model_id = mod("block/culinary/decor/" + pid)
        asset("blockstates/%s.json" % pid, {"variants": {"": {"model": model_id}}})
        asset("models/item/%s.json" % pid, {"parent": model_id})


# ---- Worldgen --------------------------------------------------------------------------------------------------------------

def tree_feature(tree):
    tid, base, rand, height = tree[0], tree[8], tree[9], tree[10]
    return {
        "type": "minecraft:tree",
        "config": {
            "ignore_vines": True,
            "force_dirt": False,
            "minimum_size": {"type": "minecraft:two_layers_feature_size", "limit": 1, "lower_size": 0, "upper_size": 1},
            "dirt_provider": {"type": "minecraft:simple_state_provider", "state": {"Name": "minecraft:dirt"}},
            "trunk_provider": {"type": "minecraft:simple_state_provider",
                               "state": {"Name": "minecraft:oak_log", "Properties": {"axis": "y"}}},
            "foliage_provider": {"type": "minecraft:simple_state_provider",
                                 "state": {"Name": mod(tid + "_leaves"),
                                           "Properties": {"distance": "7", "persistent": "false", "ripe": "false",
                                                          "waterlogged": "false"}}},
            "trunk_placer": {"type": "minecraft:straight_trunk_placer", "base_height": base, "height_rand_a": rand, "height_rand_b": 0},
            "foliage_placer": {"type": "minecraft:blob_foliage_placer", "radius": 2, "offset": 0, "height": height},
            "decorators": [],
        },
    }


def worldgen():
    for tree in TREES2:
        write_json(FEATURES / ("%s_tree.json" % tree[0]), tree_feature(tree))


# ---- Loot ----------------------------------------------------------------------------------------------------------------

def shears_or_silk():
    return {"condition": "minecraft:any_of", "terms": [
        {"condition": "minecraft:match_tool", "predicate": {"items": "minecraft:shears"}},
        {"condition": "minecraft:match_tool", "predicate": {"predicates": {"minecraft:enchantments": [
            {"enchantments": "minecraft:silk_touch", "levels": {"min": 1}}]}}}]}


def loot():
    for tree in TREES2:
        tid, fruit = tree[0], tree[2]
        leaves = tid + "_leaves"
        write_json(MODID_DATA / ("loot_table/blocks/%s.json" % leaves), core.loot(leaves, [
            {"rolls": 1.0, "bonus_rolls": 0.0, "entries": [{"type": "minecraft:alternatives", "children": [
                {"type": "minecraft:item", "name": mod(leaves), "conditions": [shears_or_silk()]},
                {"type": "minecraft:item", "name": mod(tid + "_sapling"), "conditions": [
                    {"condition": "minecraft:survives_explosion"},
                    {"condition": "minecraft:table_bonus", "enchantment": "minecraft:fortune",
                     "chances": [0.02, 0.025, 0.03, 0.04]}]}]}]},
            {"rolls": 1.0, "bonus_rolls": 0.0, "conditions": [{"condition": "minecraft:inverted", "term": shears_or_silk()}],
             "entries": [{"type": "minecraft:item", "name": "minecraft:stick", "functions": [
                 {"function": "minecraft:set_count", "count": {"type": "minecraft:uniform", "min": 1.0, "max": 2.0}}],
                 "conditions": [{"condition": "minecraft:table_bonus", "enchantment": "minecraft:fortune",
                                 "chances": [0.02, 0.022222223, 0.025, 0.033333335, 0.1]}]}]},
            {"rolls": 1.0, "bonus_rolls": 0.0, "conditions": [
                {"condition": "minecraft:inverted", "term": shears_or_silk()},
                {"condition": "minecraft:block_state_property", "block": mod(leaves), "properties": {"ripe": "true"}}],
             "entries": [{"type": "minecraft:item", "name": mod(fruit)}]}]))
        write_json(MODID_DATA / ("loot_table/blocks/%s_sapling.json" % tid), core.loot(tid + "_sapling", [
            {"rolls": 1.0, "bonus_rolls": 0.0, "conditions": core.survives(),
             "entries": [{"type": "minecraft:item", "name": mod(tid + "_sapling")}]}]))
    for block in ORCHARD_DECOR2:
        write_json(MODID_DATA / ("loot_table/blocks/%s.json" % block), core.loot(block, [
            {"rolls": 1.0, "bonus_rolls": 0.0, "conditions": core.survives(),
             "entries": [{"type": "minecraft:item", "name": mod(block)}]}]))


# ---- Recipes, tags, compost ------------------------------------------------------------------------------------------------

def recipes():
    for rid, (count, pattern, key) in ORCHARD_DECOR_RECIPES2.items():
        write_json(RECIPES / ("crafting/culinary2/%s.json" % rid), {
            "type": "minecraft:crafting_shaped", "category": "misc", "pattern": pattern, "key": key,
            "result": {"count": count, "id": mod(rid)}})


def tags():
    leaves = [mod(t[0] + "_leaves") for t in TREES2]
    saplings = [mod(t[0] + "_sapling") for t in TREES2]
    append_tag(DATA / "minecraft/tags/block/leaves.json", leaves)
    append_tag(DATA / "minecraft/tags/block/saplings.json", saplings)
    append_tag(DATA / "minecraft/tags/item/leaves.json", leaves)
    append_tag(DATA / "minecraft/tags/item/saplings.json", saplings)
    append_tag(DATA / "minecraft/tags/block/mineable/hoe.json", leaves)
    append_tag(DATA / "minecraft/tags/block/mineable/axe.json", [mod(p) for p in ORCHARD_DECOR2])
    path = DATA / "neoforge/data_maps/item/compostables.json"
    data = json.loads(path.read_text(encoding="utf-8"))
    for tree in TREES2:
        data["values"].setdefault(mod(tree[0] + "_sapling"), {"chance": 0.3})
        data["values"].setdefault(mod(tree[0] + "_leaves"), {"chance": 0.3})
        data["values"].setdefault(mod(tree[2]), {"chance": 0.5})
    write_json(path, data)


# ---- Java ------------------------------------------------------------------------------------------------------------------

def java():
    lines = []
    for pid, (_, boxes, _) in ORCHARD_DECOR2.items():
        rows = ",\n".join("            {%s}" % ", ".join(str(_fmt(v)) for v in b[:6]) for b in boxes)
        lines.append('        new DiningPieces.Piece("%s", false, false, new double[][] {\n%s})' % (pid, rows))
    text = '''package com.more_recipes.even_more_recipes.culinary2.orchard;

import java.util.List;

import com.more_recipes.even_more_recipes.culinary.decor.DiningPieces;

/**
 * GENERATED by tools/culinary2/gen_culinary2_orchard.py (never hand-edit): the boxes of the orchard decor, in 1/16 blocks. The same boxes
 * are the models, so the collision shape and the picture cannot drift. Used with the dining decor's {@code DiningBlock}.
 */
public final class OrchardPieces {

    public static final List<DiningPieces.Piece> ALL = List.of(
%s);

    private OrchardPieces() {}
}
''' % ",\n".join(lines)
    JAVA.parent.mkdir(parents=True, exist_ok=True)
    JAVA.write_text(text, encoding="utf-8")


# ---- Lang ------------------------------------------------------------------------------------------------------------------

INFO = {
    "fruit_tree": ("Fruit trees grow from a sapling like any tree and need no bonemeal: Lemon, Orange, Olive and Peach. The leaves "
                   "carry the fruit: an unripe leaf ripens by itself (random ticks, so the tree has to be loaded), a ripe leaf "
                   "shows its fruit, and a right click picks 1 to 2 (Olives 1 to 3) and sets it back. Breaking a ripe leaf gives "
                   "one fruit too. Saplings are not found in the wild: farmers sell them at level 4 and 5, the Wandering Trader "
                   "sells Lemon and Orange, and the leaves drop a sapling rarely (2%%, more with Fortune)."),
    "orchard_decor": ("Orchard decoration made from planks, sticks and sugar cane. Pure decoration: it has no recipe use and "
                      "nothing sits on it."),
}


def lang():
    L = {}
    for tid, name, fruit, nutrition, saturation, count, *_ in TREES2:
        L["block.%s.%s_sapling" % (MOD, tid)] = "%s Sapling" % name
        L["block.%s.%s_sapling.tooltip.summary" % (MOD, tid)] = "Grows a _%s Tree_. Sold by farmers and the Wandering Trader." % name
        L["block.%s.%s_leaves" % (MOD, tid)] = "%s Leaves" % name
        k = "block.%s.%s_leaves.tooltip." % (MOD, tid)
        L[k + "summary"] = "The leaves of a _%s Tree_ bear its fruit." % name
        L[k + "condition1"] = "When ripe"
        L[k + "behaviour1"] = ("The leaf shows its fruit: right click to pick %s (it ripens again by itself), or break it for one."
                               % ("1 to %d" % count[1]))
        L["item.%s.%s" % (MOD, fruit)] = title(fruit)
        L["item.%s.%s.tooltip.summary" % (MOD, fruit)] = "Picked from the leaves of a _%s Tree_." % name
    for pid, (name, _, blurb) in ORCHARD_DECOR2.items():
        k = "block.%s.%s" % (MOD, pid)
        L[k] = name
        L[k + ".tooltip.summary"] = "%s _Decoration only_: it has no recipe use and nothing sits on it." % blurb
        L[k + ".tooltip.condition1"] = "When placed"
        L[k + ".tooltip.behaviour1"] = "It stands on any block. Part of the orchard decor set."
    for key, text in INFO.items():
        L["createevenmorerecipes.info.culinary2." + key] = text
    write_lang(L)


def main():
    textures()
    models()
    worldgen()
    loot()
    recipes()
    tags()
    java()
    lang()
    print("Culinary II orchard: %d trees, %d decor blocks (ripening odds 1 in %d)" % (len(TREES2), len(ORCHARD_DECOR2), FRUIT_RIPEN_ODDS))


if __name__ == "__main__":
    main()

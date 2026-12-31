#!/usr/bin/env python3
"""Writes the crops and bushes of crops_table.py (format there): lines of culinary/crops/GeneratedCrops, with the art, loot and names of
tools/culinary/gen_culinary_core.py."""

import sys
from pathlib import Path

HERE = Path(__file__).resolve().parent
sys.path[:0] = [str(HERE), str(HERE.parent / "culinary")]
from tables_common import Owned, check_keys, check_trades, fill_marks, g, load, title, trade_code, trade_words  # noqa: E402
from crops_table import CROPS  # noqa: E402

JAVA = g.JAVA / "culinary/crops/GeneratedCrops.java"
TEX = "block/crops/"
COMPOST = g.RES_DATA / "neoforge/data_maps/item/compostables.json"
SHAPES = {"crop": "vine grass tall bulb rosette orchid".split(), "bush": ["berry", "herb"]}
ITEMS = {"round": "ROUND", "long": "LONG", "bulb": "BULB", "leaf": "LEAF", "pile": "PILE"}


def check(e):
    uid = e["id"]
    check_keys(e, {"id", "grows", "seed", "gives", "look", "info"}, {"food", "height", "slow", "wild", "trades", "name"})
    shape, _, _, item = e["look"]
    if shape not in SHAPES.get(e["grows"], ()) or item not in ITEMS:
        sys.exit("%s: grows %s; items %s" % (uid, SHAPES, " ".join(ITEMS)))
    if e["grows"] == "bush" and (e["seed"] == e["gives"] or "height" in e or "slow" in e):
        sys.exit("%s: a bush has cuttings of its own, and no height or slow" % uid)
    if not 6 <= e.get("height", 12) <= 16 or e.get("slow", 1) not in (1, 2, 3, 4):
        sys.exit("%s: height is 6 to 16, slow 1 to 4" % uid)
    if "wild" in e and set(e["wild"]) != {"in", "one_in"}:
        sys.exit('%s: wild is {"in": biome or "#tag", "one_in": chunks}' % uid)
    trades = check_trades(uid, e.get("trades", ()))
    if e["grows"] == "bush" and "wild" not in e and not any(t[2] == "sells" for t in trades):
        sys.exit("%s: nothing gives the first cuttings; add \"wild\" or a trade that sells them" % uid)


def art(e, plant, owned, core, farm):
    shape, leaf, produce, item = e["look"]
    greens = [core.shade(leaf, 0.75), leaf, core.lighten(leaf, 1.25)]
    half = tuple((a + b) // 2 for a, b in zip(leaf, produce))
    if e["grows"] == "bush":
        farm.BUSH_ART2[plant] = (shape, greens, produce)
    for stage in range(4):
        picture = farm.bush_texture(plant, stage) if e["grows"] == "bush" else core.crop_texture(
            (e["id"], e["seed"], e["gives"], 0, 0, 1, e.get("height", 12), shape, core.shade(leaf, 0.85), greens, produce, half), stage)
        name = "%s%s_stage%d" % (TEX, plant, stage)
        g.save_texture(name, picture)
        g.write_model(name, {"parent": "minecraft:block/crop", "render_type": "minecraft:cutout", "textures": {"crop": g.ref(name)}})
        owned.file(g.ASSETS / ("textures/%s.png" % name), g.ASSETS / ("models/%s.json" % name))
    if e["grows"] == "bush":
        seed = core.paint(core.CUTTING, core.item_palette(leaf, S=(118, 82, 50)))
    else:
        seed = core.paint(core.POUCH, core.item_palette(produce, S=produce, A=core.shade(produce, 0.5)))
    pictures = {e["seed"]: seed, e["gives"]: core.paint(getattr(core, ITEMS[item]), core.item_palette(produce, S=leaf))}
    for name, picture in pictures.items():
        g.save_texture("item/crops/" + name, picture)
        g.flat_item(name, "%s:item/crops/%s" % (g.MOD, name))
        owned.file(g.ASSETS / ("textures/item/crops/%s.png" % name), g.ASSETS / ("models/item/%s.json" % name))


def blockstate(block, variants, owned):
    path = g.ASSETS / ("blockstates/%s.json" % block)
    g.write_json(path, {"variants": variants})
    owned.file(path)


def wild(e, plant, owned, core):
    """A patch of the ripe plant: a block of its own for a crop (farmland keeps those), the bush itself for a bush."""
    feature, state = "wild_" + e["id"], {"Name": g.ref(plant), "Properties": {"age": "3"}}
    if e["grows"] == "crop":
        block = feature + "_plant"
        blockstate(block, {"": {"model": g.ref("%s%s_stage3" % (TEX, plant))}}, owned)
        path = g.DATA / ("loot_table/blocks/%s.json" % block)
        g.write_json(path, core.loot(block, [{"rolls": 1.0, "bonus_rolls": 0.0, "conditions": core.survives(), "entries": [
            {"type": "minecraft:item", "name": g.ref(e["seed"]), "functions": [core.uniform(1, 2)]}]}]))
        owned.file(path)
        state = {"Name": g.ref(block)}
    free = {"type": "minecraft:all_of", "predicates": [{"type": "minecraft:matching_blocks", "blocks": "minecraft:air"},
                                                       {"type": "minecraft:matching_block_tag", "tag": "minecraft:dirt", "offset": [0, -1, 0]}]}
    for path, data in (
            ("worldgen/configured_feature/" + feature, {"type": "minecraft:random_patch", "config": {
                "tries": 32, "xz_spread": 5, "y_spread": 2, "feature": {
                    "feature": {"type": "minecraft:simple_block", "config": {"to_place": {"type": "minecraft:simple_state_provider", "state": state}}},
                    "placement": [{"type": "minecraft:block_predicate_filter", "predicate": free}]}}}),
            ("worldgen/placed_feature/" + feature, {"feature": g.ref(feature), "placement": [
                {"type": "minecraft:rarity_filter", "chance": e["wild"]["one_in"]}, {"type": "minecraft:in_square"},
                {"type": "minecraft:heightmap", "heightmap": "WORLD_SURFACE_WG"}, {"type": "minecraft:biome"}]}),
            ("neoforge/biome_modifier/" + feature, {"type": "neoforge:add_features", "biomes": e["wild"]["in"],
                                                    "features": g.ref(feature), "step": "vegetal_decoration"})):
        g.write_json(g.DATA / (path + ".json"), data)
        owned.file(g.DATA / (path + ".json"))


def main():
    owned, rows = Owned(HERE / "generated_crops.json", __file__), []
    core = load("culinary/gen_culinary_core.py") if CROPS else None
    farm = load("culinary2/gen_culinary2_farm.py") if CROPS else None
    for e in CROPS:
        check(e)
        uid, seed, gives, crop = e["id"], e["seed"], e["gives"], e["grows"] == "crop"
        plant, key = uid + ("_plant" if crop else "_bush"), "item.%s.%s" % (g.MOD, e["gives"])
        owned.new(uid, e, key)
        food = "%d, %sf" % e.get("food", (0, 0))
        if crop:
            made = 'CulinaryCrops.crop("%s", "%s", "%s", %s, %d, %d, null)' % (uid, seed, gives, food, e.get("slow", 1), e.get("height", 12))
            rows.append("        " + ('wild("wild_%s", %s);' % (plant, made) if "wild" in e else made + ";"))
        else:
            rows.append('        FarmBushes.bush("%s", "%s", "%s", %s);' % (plant, seed, gives, food))
        rows += trade_code(e.get("trades", ()), seed, gives)
        art(e, plant, owned, core, farm)
        blockstate(plant, {"age=%d" % i: {"model": g.ref("%s%s_stage%d" % (TEX, plant, i))} for i in range(4)}, owned)
        crops, bushes = ([(uid, seed, gives)], []) if crop else ([], [(plant, seed, gives, "food" in e)])
        core.loot_tables(crops, bushes, rack=False)
        owned.file(g.DATA / ("loot_table/blocks/%s.json" % plant))
        owned.tag("minecraft:block/crops", plant)
        if crop:
            owned.tag("minecraft:block/maintains_farmland", plant)
        for item, chance in {seed: 0.3, gives: 0.5}.items():
            owned.json(COMPOST, "values", g.ref(item), {"chance": chance})
        if "wild" in e:
            wild(e, plant, owned, core)
        lang = {}
        core.crop_lang(lang, crops, bushes)
        if "name" in e:
            lang[key] = e["name"]
        if "wild" in e and crop:
            lang["block.%s.wild_%s" % (g.MOD, plant)] = "Wild " + title(uid)
        where = " ".join(filter(None, ("Tall grass sometimes drops its seed." if crop else "",
                                       "It grows wild in some biomes." if "wild" in e else "", trade_words(e.get("trades", ())))))
        owned.lang({**lang, **g.info(gives, " ".join((e["info"], where))),
                    **(g.info(seed, " ".join(("It grows %s." % title(gives), where))) if seed != gives else {})})
    fill_marks(JAVA, rows)
    if owned.changed():  # the same contents as gen_culinary_core.py and gen_foods.py write
        table = load("culinary/culinary_table.py")
        g.own_tag("item/culinary_foods", table.edible_ids() + table.dish_ids())
        g.own_tag("item/culinary_seeds", table.seed_ids())
    print("%d crops and bushes, %d removed" % (len(CROPS), owned.finish()))


if __name__ == "__main__":
    main()

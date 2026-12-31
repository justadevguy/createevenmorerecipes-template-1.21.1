#!/usr/bin/env python3
"""Writes the metals of metals_table.py (format there) with the art and recipe functions of the Utility Metals (tools/alloys/)."""

import io
import subprocess
import sys
import zipfile
from pathlib import Path

from PIL import Image

HERE = Path(__file__).resolve().parent
sys.path[:0] = [str(HERE)]
import metal_blocks  # noqa: E402
from metals_table import METALS  # noqa: E402
from recipe_lines import expand, write  # noqa: E402
from tables_common import Owned, check_keys, colours, files_named, fill_marks, g, load, names, stops, title, write_text  # noqa: E402

PACKAGE = g.ROOT / "src/main/java/com/more_recipes/even_more_recipes/utility_alloys/materials"
CLIENT_JAR = Path.home() / ".gradle/caches/neoformruntime/artifacts/minecraft_1.21.1_client.jar"
C_TAGS = g.RES_DATA / "c/tags/item"
NEEDED = {"id", "ramp", "info", "recipes"}
OPTIONAL = {"name", "hardness", "resistance", "map", "molten", "ore", "blocks"}
ORE_KEYS = {"size", "per_chunk", "y", "biomes", "tool"}
ITEMS = {"ingot": "ingots", "nugget": "nuggets", "sheet": "plates", "rod": "rods", "gear": "gears", "bolts": "bolts", "spring": "springs",
         "wire": "wires", "bushing": "bushings", "offcuts": None}
BLOCKS = {"sheet_block": "Block of %s", "bolt_keg": "%s Bolt Keg", "rod_bundle": "%s Rod Bundle", "gear_crate": "%s Gear Crate",
          "spring_crate": "%s Spring Crate", "wire_spool": "%s Wire Spool"}
FILE = r"%s_(?:" + "|".join([*ITEMS, *BLOCKS]) + r")(?:_(?:pack|unpack|horizontal|top|bottom|side|end))?"


def name_of(m):
    return m.get("name", title(m["id"]))


def fluid_lines():
    """The molten metals as lines of fluids_table.py (gen_fluids.py reads them)."""
    out = []
    for m in METALS:
        if "molten" not in m:
            continue
        uid, fluid = m["id"], "molten_" + m["id"]
        ingot = "#gated/ingots/" + uid
        recipes = [("mixing", uid + "_remelt", [ingot], [(fluid, 90)], {"heat": "superheated"})]
        recipes += [("compacting", "%s_cast_%s" % (uid, what), [mould, (fluid, mb)], ["%s_%s" % (uid, part), mould])
                    for what, mould, mb, part in (("ingot", "ingot_mold", 90, "ingot"), ("nugget", "nugget_mold", 10, "nugget"),
                                                  ("sheet", "sheet_mold", 90, "sheet"), ("block", "block_mold", 810, "sheet_block"))]
        out.append((fluid, "MOLTEN", m["ramp"][len(m["ramp"]) // 2], "H,K%d" % m["molten"], {
            "name": "Molten " + name_of(m), "made": "Melting %s Ingots in a superheated Mechanical Mixer (90 mB each)." % name_of(m),
            "used": "Casting ingots, nuggets, sheets and blocks in a mould under a Mechanical Press.", "recipes": recipes}))
    return out


# ---- Ore ------------------------------------------------------------------------------------------------------------

def vanilla(name):
    with zipfile.ZipFile(CLIENT_JAR) as z:
        return Image.open(io.BytesIO(z.read("assets/minecraft/textures/%s.png" % name))).convert("RGBA")


def tinted(img, ramp, base=None):
    """`img` in the ramp by brightness; with `base`, only where it differs from that texture (the specks of an ore)."""
    spots = [(x, y) for x in range(16) for y in range(16) if img.getpixel((x, y))[3] and (not base or img.getpixel((x, y)) != base.getpixel((x, y)))]
    light = {p: sum(img.getpixel(p)[:3]) for p in spots}
    low, span = min(light.values()), max(1, max(light.values()) - min(light.values()))
    rgb, out = colours(ramp), img.copy()
    for p in spots:
        at = (light[p] - low) / span * (len(rgb) - 1)
        a, b = rgb[int(at)], rgb[min(int(at) + 1, len(rgb) - 1)]
        out.putpixel(p, tuple(round(a[i] + (b[i] - a[i]) * (at % 1)) for i in range(3)) + (255,))
    return out


def ore(owned, m):
    uid, o, raw = m["id"], m["ore"], "raw_" + m["id"]
    ores = {uid + "_ore": "stone", "deepslate_%s_ore" % uid: "deepslate"}
    for block, stone in ores.items():
        iron = "block/iron_ore" if stone == "stone" else "block/deepslate_iron_ore"
        g.save_texture("block/ore/" + block, tinted(vanilla(iron), m["ramp"], vanilla("block/" + stone)))
        g.write_json(g.ASSETS / ("models/block/%s.json" % block), {"parent": "minecraft:block/cube_all",
                                                                  "textures": {"all": "%s:block/ore/%s" % (g.MOD, block)}})
        g.write_json(g.ASSETS / ("blockstates/%s.json" % block), {"variants": {"": {"model": "%s:block/%s" % (g.MOD, block)}}})
        g.block_item(block, "%s:block/%s" % (g.MOD, block))
        silk = {"condition": "minecraft:match_tool", "predicate": {"predicates": {"minecraft:enchantments": [
            {"enchantments": "minecraft:silk_touch", "levels": {"min": 1}}]}}}
        g.write_json(g.DATA / ("loot_table/blocks/%s.json" % block), {"type": "minecraft:block", "pools": [{"rolls": 1, "entries": [
            {"type": "minecraft:alternatives", "children": [
                {"type": "minecraft:item", "name": g.ref(block), "conditions": [silk]},
                {"type": "minecraft:item", "name": g.ref(raw), "functions": [
                    {"function": "minecraft:apply_bonus", "enchantment": "minecraft:fortune", "formula": "minecraft:ore_drops"},
                    {"function": "minecraft:explosion_decay"}]}]}]}]})
        owned.file(g.ASSETS / ("textures/block/ore/%s.png" % block), g.ASSETS / ("models/block/%s.json" % block),
                   g.ASSETS / ("blockstates/%s.json" % block), g.ASSETS / ("models/item/%s.json" % block),
                   g.DATA / ("loot_table/blocks/%s.json" % block))
        owned.tag("minecraft:block/mineable/pickaxe", block)
        owned.tag("minecraft:block/needs_%s_tool" % o.get("tool", "iron"), block)
        for kind in ("block", "item"):
            owned.tag("c:%s/ores/%s" % (kind, uid), block)
            owned.tag("c:%s/ores_in_ground/%s" % (kind, stone), block)
    g.save_texture("item/" + raw, tinted(vanilla("item/raw_iron"), m["ramp"]))
    g.write_model("item/" + raw, {"parent": "minecraft:item/generated", "textures": {"layer0": "%s:item/%s" % (g.MOD, raw)}})
    owned.file(g.ASSETS / ("textures/item/%s.png" % raw), g.ASSETS / ("models/item/%s.json" % raw))
    owned.tag("c:item/raw_materials/" + uid, raw)
    for umbrella in ("block/ores", "item/ores", "item/raw_materials"):
        owned.tag("c:" + umbrella, "#c:%s/%s" % (umbrella.split("/")[1], uid))
    for source, what in ((raw, "raw"), (uid + "_ore", "ore"), ("deepslate_%s_ore" % uid, "deepslate_ore")):
        for kind in ("smelting", "blasting"):
            write(owned, (kind, "%s_from_%s" % (uid, what), source, uid + "_ingot", {"xp": 0.7}), "table_metals")
    feature, (low, high) = uid + "_ore", o["y"]
    targets = [{"state": {"Name": g.ref(b)}, "target": {"predicate_type": "minecraft:tag_match", "tag": "minecraft:%s_ore_replaceables" % s}}
               for b, s in ores.items()]
    for path, data in (
            ("worldgen/configured_feature/" + feature, {"type": "minecraft:ore", "config": {
                "discard_chance_on_air_exposure": 0.0, "size": o["size"], "targets": targets}}),
            ("worldgen/placed_feature/" + feature, {"feature": g.ref(feature), "placement": [
                {"type": "minecraft:count", "count": o["per_chunk"]}, {"type": "minecraft:in_square"},
                {"type": "minecraft:height_range", "height": {"type": "minecraft:trapezoid", "min_inclusive": {"absolute": low},
                                                              "max_inclusive": {"absolute": high}}}, {"type": "minecraft:biome"}]}),
            ("neoforge/biome_modifier/" + feature, {"type": "neoforge:add_features", "biomes": o.get("biomes", "#minecraft:is_overworld"),
                                                    "features": g.ref(feature), "step": "underground_ores"})):
        g.write_json(g.DATA / (path + ".json"), data)
        owned.file(g.DATA / (path + ".json"))
    name = name_of(m)
    owned.lang({"block.%s.%s_ore" % (g.MOD, uid): name + " Ore", "block.%s.deepslate_%s_ore" % (g.MOD, uid): "Deepslate %s Ore" % name,
                "item.%s.%s" % (g.MOD, raw): "Raw " + name})


# ---- Java -----------------------------------------------------------------------------------------------------------

def java():
    fill_marks(PACKAGE / "UtilityMetal.java", [
        '    %s("%s", "%s", 0xFF%s, %gf, %gf, MapColor.%s),' % (m["id"].upper(), m["id"], name_of(m), m["ramp"][len(m["ramp"]) // 2].upper(),
                                                               m.get("hardness", 5.5), m.get("resistance", 7), m.get("map", "METAL"))
        for m in METALS])
    rows = "".join('        ore("%s");\n' % m["id"] for m in METALS if "ore" in m)
    write_text(PACKAGE / "GeneratedOres.java", """package com.more_recipes.even_more_recipes.utility_alloys.materials;

import java.util.ArrayList;
import java.util.List;

import net.minecraft.world.level.ItemLike;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockBehaviour;

import com.more_recipes.even_more_recipes.CreateEvenMoreRecipes;

/** Generated by tools/tables/gen_metals.py: never edit by hand, add an entry to tools/tables/metals_table.py instead. */
public final class GeneratedOres {

    public static final List<ItemLike> ITEMS = new ArrayList<>();

    static {
%s    }

    private GeneratedOres() {}

    /** The ore, its deepslate version and the raw metal; the rest of the metal is {@link UtilityMetals}. */
    private static void ore(String metal) {
        block(metal + "_ore", BlockBehaviour.Properties.ofFullCopy(Blocks.IRON_ORE));
        block("deepslate_" + metal + "_ore", BlockBehaviour.Properties.ofFullCopy(Blocks.DEEPSLATE_IRON_ORE));
        ITEMS.add(CreateEvenMoreRecipes.ITEMS.registerSimpleItem("raw_" + metal));
    }

    private static void block(String id, BlockBehaviour.Properties properties) {
        ITEMS.add(CreateEvenMoreRecipes.ITEMS.registerSimpleBlockItem(CreateEvenMoreRecipes.BLOCKS.registerSimpleBlock(id, properties)));
    }

    /** Loading the class registers everything above. */
    public static void init() {}
}
""" % rows)


def main():
    owned = Owned(HERE / "generated_metals.json", __file__, HERE / "recipe_lines.py", HERE / "metal_blocks.py")
    art, parts = (load("alloys/gen_alloy_assets.py"), load("alloys/gen_alloy_recipes.py")) if METALS else (None, None)
    for m in METALS:
        check_keys(m, NEEDED, OPTIONAL)
        uid, name = m["id"], name_of(m)
        if not m["recipes"] and "ore" not in m:
            sys.exit("%s: nothing makes its ingot (\"recipes\" or \"ore\")" % uid)
        if "ore" in m and ({"size", "per_chunk", "y"} - set(m["ore"]) or set(m["ore"]) - ORE_KEYS):
            sys.exit("%s: ore takes %s" % (uid, sorted(ORE_KEYS)))
        owned.new(uid, m, "item.%s.%s_ingot" % (g.MOD, uid))
        tags = [root / form / (uid + ".json") for form in [f for f in ITEMS.values() if f] + ["storage_blocks"]
                for root in (g.DATA / "tags/item/gated", C_TAGS)]
        taken = [str(t.relative_to(g.ROOT)) for t in tags if uid not in owned.old and t.exists()]
        if taken:
            sys.exit("%s: the mod already has tags of that metal: %s" % (uid, taken[0]))
        art.generate_metal(uid, name, stops(m["ramp"]))
        parts.generate_metal_parts_and_storage(uid)
        owned.file(*files_named(FILE % uid), *tags)
        for part, form in ITEMS.items():
            if form not in (None, "ingots", "nuggets", "plates"):
                owned.tag("item/hardware_parts", "%s_%s" % (uid, part))
            if form not in (None, "bushings"):
                owned.tag("c:item/" + form, "#c:%s/%s" % (form, uid))
        owned.tag("item/hardware_parts", uid + "_offcuts")
        owned.tag("item/scrap", uid + "_offcuts")
        owned.tag("item/fasteners", uid + "_bolts")
        for block in BLOCKS:
            owned.tag("minecraft:block/mineable/" + ("pickaxe" if block in ("sheet_block", "rod_bundle") else "axe"), "%s_%s" % (uid, block))
        for line in expand(m["recipes"]):
            write(owned, line, "table_metals")
        if "ore" in m:
            ore(owned, m)
        if m.get("blocks"):
            metal_blocks.blocks(owned, m, name)
        owned.lang({"item.%s.%s_%s" % (g.MOD, uid, part): "%s %s" % (name, title(part)) for part in ITEMS})
        owned.lang({"block.%s.%s_%s" % (g.MOD, uid, block): text % name for block, text in BLOCKS.items()})
        owned.lang({"%s.info.utility_alloys.metal.%s" % (g.MOD, uid): m["info"]})
    java()
    metal_blocks.java(METALS)
    changed = owned.changed()
    print("%d metals, %d removed" % (len(METALS), owned.finish()))
    if changed:
        subprocess.run([sys.executable, str(HERE / "gen_fluids.py")], check=True)


if __name__ == "__main__":
    main()

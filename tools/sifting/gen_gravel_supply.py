#!/usr/bin/env python3
"""Sifting Industry chat 4: the Rock Breaker recipes (the stones that have a mill or crusher gravel recipe), the Rock
Breaker / Gravel Bin / Tailings Path models, loot and crafting recipes, the Gravel Tailings and River Silt recipes, the
Silt Water settling recipe, tags, textures, advancements and lang.

Usage (from the repo root): python3 tools/sifting/gen_gravel_supply.py
"""
import json
import sys
from pathlib import Path

sys.path.insert(0, str(Path(__file__).resolve().parents[1]))
import genlib as g
from PIL import Image

# The stones the Rock Breaker takes: exactly the ones a Millstone or Crushing Wheel already turns into their gravel.
# (Ochrum, Veridium, Asurine and Crimsite gravel are compacted from flint and stay that way: their stones are free.)
STONE_SOURCES = ("milling", "crushing")


def rock_breaking():
    for folder in STONE_SOURCES:
        for path in sorted((g.RECIPES / folder).glob("*_gravel.json")):
            recipe = json.loads(path.read_text())
            out = recipe["results"][0]["id"]
            if out != g.ref(path.stem):  # crushing/<x>_gravel may also be the gravel being crushed
                continue
            write_breaking(path.stem, recipe["ingredients"][0], out)
    write_breaking("gravel", {"item": "minecraft:cobblestone"}, "minecraft:gravel")


def write_breaking(name, ingredient, result):
    g.processing("rock_breaking", "rock_breaking/%s" % name, [ingredient], [result, g.out("minecraft:flint", chance=0.1)],
                 time=150)


def recipes():
    rock_breaking()
    water = lambda mb: g.fluid("minecraft:water", mb)
    silt = "river_silt"
    g.processing("create:compacting", "compacting/river_silt_clay", [silt] * 4 + [water(250)], ["minecraft:clay"])
    g.processing("create:mixing", "mixing/nature/silt_fertilizer", [silt] * 4 + [water(500)],
                 [g.fluid_out("liquid_fertilizer", 500)])
    g.processing("glaze_milling", "glaze_milling/trades/river_silt_slip", [silt, water(100)], [("clay_slip", 2)], time=50)
    g.shapeless("crafting/nature/basic_fertilizer_silt", [silt, silt, "minecraft:bone_meal"], "basic_fertilizer", 2)
    g.shapeless("crafting/frontier/glaze_brown_silt", ["minecraft:brown_dye", silt, "#c:sands"], "glaze_brown", 4)
    g.write_json(g.RECIPES / "settling/sifting/silt_water.json", {
        "type": g.ref("settling"), "ingredients": [g.fluid("silt_water", 1000)],
        "results": [g.fluid_out("minecraft:water", 900), g.out(silt, chance=0.5)], "processing_time": 800})
    g.shaped("crafting/tailings_path", ["TT", "CC"], {"T": "gravel_tailings", "C": "minecraft:clay_ball"},
             "tailings_path", 4)
    g.processing("create:compacting", "compacting/tailings_concrete", ["gravel_tailings"] * 4 + [water(100)],
                 [("tailings_concrete", 2)])
    g.shaped("crafting/rock_breaker", ["I I", "FCF", " M "],
             {"I": "#c:ingots/iron", "F": "minecraft:flint", "C": "create:andesite_casing", "M": "andesite_mechanism"},
             "rock_breaker")
    g.shaped("crafting/gravel_bin", ["P P", "PIP", "PPP"], {"P": "#minecraft:planks", "I": "#c:ingots/iron"},
             "gravel_bin")


# ---- Art ------------------------------------------------------------------------------------------------------------

def textures():
    ramp = [(0.0, (62, 56, 46)), (0.5, (128, 118, 100)), (1.0, (176, 166, 146))]
    g.save_texture("block/tailings_path", g.recolour(g.minecraft_texture("block/gravel"), ramp))
    img = Image.new("RGBA", (16, 16))
    base = g.minecraft_texture("block/gravel")
    tint = g.recolour(base, ramp)
    for y in range(16):
        for x in range(16):
            half = 1 + (y - 6) * 7 // 7 if y >= 6 else -1
            if 6 <= y <= 13 and abs(x - 7.5) <= half:
                img.putpixel((x, y), tint.getpixel((x, y))[:3] + (255,))
    g.save_texture("item/gravel_tailings", img)
    g.flat_item("gravel_tailings")


CASING, IRON, PLANKS = "create:block/andesite_casing", "minecraft:block/iron_block", "minecraft:block/spruce_planks"
LOG = "minecraft:block/stripped_spruce_log"


def model(name, textures_, elements):
    g.write_model(name, {"parent": "minecraft:block/block", "textures": textures_, "elements": elements})


def walls(low, high, texture):
    return [g.box([0, low, 0], [16, high, 2], texture), g.box([0, low, 14], [16, high, 16], texture),
            g.box([0, low, 2], [2, high, 14], texture), g.box([14, low, 2], [16, high, 14], texture)]


def models():
    textures_ = {"casing": CASING, "iron": IRON, "particle": CASING}
    frame = [g.box([0, 0, 0], [16, 4, 16], "#casing")] + walls(4, 13, "#casing")
    drum = [g.box([6, 0, 6], [10, 6, 10], "#iron"), g.box([4, 6, 4], [12, 11, 12], "#iron"),
            g.box([3, 8, 7], [13, 10, 9], "#casing"), g.box([7, 8, 3], [9, 10, 13], "#casing")]
    model("block/rock_breaker/block", textures_, frame)
    model("block/rock_breaker/drum", textures_, drum)
    model("block/rock_breaker/item", textures_, frame + drum)

    bin_ = [g.box([0, 0, 0], [16, 2, 16], "#planks")] + walls(2, 16, "#planks")
    bin_ += [g.box([x, 0, z], [x + 2.2, 16, z + 2.2], "#wood") for x in (-0.1, 13.9) for z in (-0.1, 13.9)]
    model("block/gravel_bin/block", {"planks": PLANKS, "wood": LOG, "particle": PLANKS}, bin_)

    model_path = {"parent": "minecraft:block/cube_all", "textures": {"all": g.ref("block/tailings_path")}}
    g.write_model("block/tailings_path/block", model_path)
    for block in ("rock_breaker", "gravel_bin", "tailings_path"):
        g.cube_blockstate(block)
    g.block_item("rock_breaker", "%s:block/rock_breaker/item" % g.MOD)
    g.block_item("gravel_bin")
    g.block_item("tailings_path")


# ---- Data -----------------------------------------------------------------------------------------------------------

def advancement(name, icon, parent):
    g.write_json(g.DATA / ("advancement/workshop/%s.json" % name), {
        "display": {"icon": {"id": g.ref(icon)},
                    "title": {"translate": "advancements.%s.workshop.%s.title" % (g.MOD, name)},
                    "description": {"translate": "advancements.%s.workshop.%s.description" % (g.MOD, name)},
                    "frame": "task", "show_toast": True, "announce_to_chat": True, "hidden": False},
        "parent": g.ref(parent),
        "criteria": {icon: {"trigger": "minecraft:inventory_changed", "conditions": {"items": [{"items": g.ref(icon)}]}}},
        "requirements": [[icon]]})


def data():
    for block in ("rock_breaker", "gravel_bin", "tailings_path"):
        g.loot(block)
    g.tag("minecraft:block/mineable/pickaxe", ["rock_breaker", "tailings_path"])
    g.tag("minecraft:block/mineable/axe", ["gravel_bin"])
    g.own_tag("item/gravel_bin_contents", ["#%s:sifting/gravels" % g.MOD, "minecraft:gravel", "minecraft:sand",
                                           "minecraft:red_sand", "minecraft:dirt", "minecraft:soul_sand",
                                           "minecraft:soul_soil", "mixed_spoil", "ocean_sand"])
    advancement("rock_breaker", "rock_breaker", "workshop/sifter")
    advancement("gravel_bin", "gravel_bin", "workshop/sifter")
    advancement("gravel_tailings", "gravel_tailings", "workshop/sifter")


def lang():
    info = "%s.info.workshop." % g.MOD
    adv = "advancements.%s.workshop." % g.MOD
    block = "block.%s." % g.MOD
    entries = {block + "rock_breaker": "Rock Breaker", block + "gravel_bin": "Gravel Bin",
               block + "tailings_path": "Tailings Path", "item.%s.gravel_tailings" % g.MOD: "Gravel Tailings"}
    entries.update(g.tooltip(block + "rock_breaker", "Breaks a stone into its own gravel.",
                             ("When powered", "Faster than a Millstone, with a chance of flint. A filter limits what it takes.")))
    entries.update(g.tooltip(block + "gravel_bin", "Bulk storage for one sifting material.",
                             ("Above a Kinetic Sifter", "Feeds the Sifter.")))
    entries.update({
        g.MOD + ".recipe.rock_breaking": "Rock Breaking",
        g.MOD + ".gravel_bin.empty": "The bin is empty",
        g.MOD + ".gravel_bin.holds": "%s x %s",
        info + "rock_breaker": "The Rock Breaker (8 SU/RPM, shaft below) turns a stone into its own gravel, with a 10%%"
            " chance of flint. Cobblestone gives Gravel. It takes the stones a Millstone or Crushing Wheel can turn into"
            " gravel. Set the filter on its side to limit it to one stone or gravel.",
        info + "gravel_bin": "Holds 32 stacks of one gravel, sand, dirt or soul soil. Click with more to add it, with an"
            " empty hand to take a stack. Set on top of a Kinetic Sifter, it keeps the Sifter filled.",
        info + "gravel_tailings": "The spent fines of sifting any gravel (20%% per item). They make Tailings Bricks,"
            " Tailings Concrete and Tailings Paths. They never turn back into gravel.",
        info + "tailings_path": "Walking on a Tailings Path is a quarter faster.",
        info + "river_silt": "4 River Silt and water compact into a Clay Block, or mix into 500 mB of Liquid Fertilizer."
            " It also makes Basic Fertilizer, Clay Slip and Brown Glaze.",
        info + "wash_water": "A Settling Tank touching a Kinetic Sifter catches 75 mB of Silt Water from every run washed"
            " with water. Settling 1000 mB of Silt Water gives 900 mB of clean water and a 50%% chance of River Silt.",
        adv + "rock_breaker.title": "Rock and Roll", adv + "rock_breaker.description": "Make a Rock Breaker",
        adv + "gravel_bin.title": "Well Stocked", adv + "gravel_bin.description": "Make a Gravel Bin",
        adv + "gravel_tailings.title": "Leftovers", adv + "gravel_tailings.description": "Sift out some Gravel Tailings",
    })
    g.lang(entries)


recipes()
textures()
models()
data()
lang()

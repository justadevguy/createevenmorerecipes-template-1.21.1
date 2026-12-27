#!/usr/bin/env python3
"""Gas Expansion chat 2: cracking, the Isomerisation Unit and the Carbon Black Furnace.

Owns: their blockstates, models, loot, recipes, fluid tags (Carbon Black itself is Oil Works'). Lang keys and the pickaxe
tag entries were added with lang_add.py and tag_add.py. Guide: guide/systems/gas-expansion.md.
"""
import sys
from pathlib import Path

sys.path.insert(0, str(Path(__file__).resolve().parents[1]))
import genlib as g  # noqa: E402

# Recipes that share a grid get their signature item back when this script exits (tools/recipe_variants.py).
sys.path.insert(0, str(Path(__file__).resolve().parents[1]))
import recipe_variants  # noqa: E402,F401

MOD = g.MOD


def mod(name):
    return "%s:%s" % (MOD, name)


def casing_model(core):
    elements = [g.box((0, 0, 0), (16, 3, 16), "#body"), g.box((0, 13, 0), (16, 16, 16), "#body"),
                g.box((2, 3, 2), (14, 13, 14), "#core", faces=("north", "east", "south", "west"))]
    for x, z in ((0, 0), (13, 0), (0, 13), (13, 13)):
        elements.append(g.box((x, 3, z), (x + 3, 13, z + 3), "#body", faces=("north", "east", "south", "west")))
    return {"parent": "minecraft:block/block",
            "textures": {"body": mod("block/steel_casing"), "core": core, "particle": mod("block/steel_casing")},
            "elements": elements}


def blocks():
    for block, core in (("isomerisation_unit", mod("block/bronze_sheet_block")),
                        ("carbon_black_furnace", "minecraft:block/blackstone")):
        g.write_model("block/%s/block" % block, casing_model(core))
        g.cube_blockstate(block)
        g.block_item(block)
        g.loot(block)

    stove = {"parent": "minecraft:block/block",
             "render_type": "minecraft:cutout",
             "textures": {"body": mod("block/steel_casing"), "top": "minecraft:block/iron_bars",
                          "particle": mod("block/steel_casing")},
             "elements": [g.box((2, 0, 2), (14, 5, 14), "#body"), g.box((3, 6, 3), (13, 7, 13), "#top")]}
    g.write_model("block/camp_stove/block", stove)
    g.write_model("block/aerosol_canner/block", casing_model(mod("block/bronze_sheet_block")))
    for block in ("camp_stove", "aerosol_canner"):
        g.cube_blockstate(block)
        g.block_item(block)
        g.loot(block)
    g.flat_item("spray_can", "minecraft:item/glass_bottle")


def chem(kind, name, fluids, results, time, **extra):
    g.write_json(g.RECIPES / ("%s/gasworks/%s.json" % (kind, name)), {
        "type": mod(kind), **extra, "ingredients": fluids, "results": results, "processing_time": time})


def recipes():
    water = g.fluid("minecraft:water", 200)
    chem("steam_cracking", "ethane", [g.fluid("ethane", 1000), water],
         [g.fluid_out("ethylene", 800)], 200, heat_requirement="superheated")
    chem("steam_cracking", "propane", [g.fluid("propane", 1000), water],
         [g.fluid_out("ethylene", 450), g.fluid_out("propylene", 350), g.fluid_out("fuel_gas", 150)], 200,
         heat_requirement="superheated")
    chem("isomerising", "butane", [g.fluid("butane", 1000)], [g.fluid_out("isobutane", 950)], 160,
         heat_requirement="heated", pressure="high", catalyst=g.ing("zeolite_catalyst"))
    chem("fuel_blending", "isobutane_premium_gasoline", [g.fluid("gasoline", 750), g.fluid("isobutane", 250)],
         [g.fluid_out("premium_gasoline", 1000)], 100)
    for gas, amount, soot in (("methane", 1000, 2), ("ethane", 1000, 3)):
        chem("gas_pyrolysis", gas, [g.fluid(gas, amount)],
             [{"id": mod("carbon_black"), "count": soot}], 200,
             heat_requirement="superheated")
    g.shapeless("crafting/gasworks/black_dye_from_carbon_black", ["carbon_black"], "minecraft:black_dye")

    plate = "#%s:gated/plates/steel" % MOD
    for block, core in (("isomerisation_unit", "zeolite_catalyst"), ("carbon_black_furnace", "minecraft:furnace")):
        g.shaped("crafting/gasworks/" + block, ["PZP", "TMT", "PPP"],
                 {"P": plate, "Z": core, "T": "create:fluid_tank", "M": "chemical_mechanism"}, block)

    g.shaped("crafting/gasworks/camp_stove", [" B ", "PTP", " F "],
             {"B": "minecraft:iron_bars", "P": plate, "T": "create:fluid_tank", "F": "fire_mechanism"}, "camp_stove")
    g.shaped("crafting/gasworks/aerosol_canner", ["PSP", "TMT", "PPP"],
             {"P": plate, "S": "create:spout", "T": "create:fluid_tank", "M": "chemical_mechanism"}, "aerosol_canner")
    g.shaped("crafting/gasworks/spray_can", [" N ", "P P", " P "],
             {"N": "minecraft:iron_nugget", "P": "#c:plates/iron"}, "spray_can")


def advancements():
    for name, block in (("gas_isomerisation", "isomerisation_unit"), ("gas_carbon_black", "carbon_black_furnace")):
        key = "advancements.%s.industry.%s." % (MOD, name)
        g.write_json(g.DATA / ("advancement/industry/%s.json" % name), {
            "display": {"icon": {"id": mod(block)}, "title": {"translate": key + "title"},
                        "description": {"translate": key + "description"}, "frame": "task", "show_toast": True,
                        "announce_to_chat": True, "hidden": False},
            "parent": mod("industry/gas_dehydrator"),
            "criteria": {"placed": {"trigger": "minecraft:placed_block", "conditions": {"location": [
                {"condition": "minecraft:block_state_property", "block": mod(block)}]}}},
            "requirements": [["placed"]]})


def tags():
    for name in ("gases", "flare_fuels"):
        g.tag("fluid/" + name, ["isobutane", "flowing_isobutane"])


if __name__ == "__main__":
    blocks()
    recipes()
    tags()
    advancements()
    print("gas chemistry: done")

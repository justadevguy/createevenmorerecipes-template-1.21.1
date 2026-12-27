#!/usr/bin/env python3
"""Gas Expansion chat 1: Pressure Boosters, Gas Dehydrator and the light gases.

Owns: blockstates, models, textures/block/gasworks/, loot tables, recipe/{distilling,gas_drying,gas_compressing,chilling}/gasworks/,
recipe/crafting/gasworks/, the advancements in advancement/industry/gas_*.json, their tag entries and lang keys.
Fluids are registered in ExpansionFluids.java and textured by tools/fluids/gen_fluid_textures.py.
Guide: guide/systems/gas-expansion.md.
"""
import sys
from pathlib import Path

sys.path.insert(0, str(Path(__file__).resolve().parents[1]))
import genlib as g  # noqa: E402

# Recipes that share a grid get their signature item back when this script exits (tools/recipe_variants.py).
sys.path.insert(0, str(Path(__file__).resolve().parents[1]))
import recipe_variants  # noqa: E402,F401

MOD = g.MOD
BOOSTERS = {  # id: (title, body texture, level word, min RPM, SU per RPM)
    "bronze_pressure_booster": ("Bronze Pressure Booster", "bronze_sheet_block", "Pressurised", 32, 8),
    "steel_pressure_booster": ("Steel Pressure Booster", "steel_casing", "High", 64, 16),
    "titanium_pressure_booster": ("Titanium Pressure Booster", "titanium_casing", "Extreme", 128, 32),
}
GASES = {
    "methane": ("Methane", "Methane is the lightest hydrocarbon, split from Natural Gas in a pressurised Column or dried out of Biogas. It chills to Liquid Methane."),
    "ethane": ("Ethane", "Ethane is a light hydrocarbon split from Natural Gas or Petroleum Gas in a pressurised Column."),
    "propane": ("Propane", "Propane is split from Natural Gas or Petroleum Gas in a pressurised Column. It compresses to LPG."),
    "butane": ("Butane", "Butane is the heaviest of the light gases, split from Natural Gas or Petroleum Gas in a pressurised Column. It compresses to LPG."),
    "dry_natural_gas": ("Dry Natural Gas", "Dry Natural Gas comes out of a Gas Dehydrator. A pressurised Column splits it better than wet gas, and more so at higher pressure (Extreme also gives Helium)."),
}


def mod(name):
    return "%s:%s" % (MOD, name)


# ---- Models and textures --------------------------------------------------------------------------------------------

def textures():
    from PIL import Image, ImageDraw
    for name, needle in (("gauge", (200, 60, 50)), ("gauge_active", (60, 210, 90))):
        img = Image.new("RGBA", (16, 16), (60, 60, 66, 255))
        d = ImageDraw.Draw(img)
        d.ellipse((1, 1, 14, 14), fill=(225, 222, 205, 255), outline=(40, 40, 46, 255))
        for x, y in ((3, 8), (5, 4), (8, 3), (11, 4), (12, 8)):
            d.point((x, y), fill=(60, 60, 66, 255))
        tip = (4, 11) if name == "gauge" else (11, 4)
        d.line((8, 8, *tip), fill=needle + (255,))
        d.point((8, 8), fill=(40, 40, 46, 255))
        g.save_texture("block/gasworks/" + name, img)


def booster_model(body, gauge):
    elements = []
    for y1, y2 in ((0, 3), (13, 16)):  # rings around the shaft
        for x1, z1, x2, z2 in ((0, 0, 16, 5), (0, 11, 16, 16), (0, 5, 5, 11), (11, 5, 16, 11)):
            elements.append(g.box((x1, y1, z1), (x2, y2, z2), "#body"))
    for x1, z1, x2, z2 in ((1, 1, 15, 4), (1, 12, 15, 15), (1, 4, 4, 12), (12, 4, 15, 12)):
        elements.append(g.box((x1, 3, z1), (x2, 13, z2), "#body", faces=("north", "east", "south", "west")))
    for frm, to in (((5, 5, 0), (11, 11, 1)), ((5, 5, 15), (11, 11, 16)), ((0, 5, 5), (1, 11, 11)), ((15, 5, 5), (16, 11, 11))):
        elements.append(g.box(frm, to, "#gauge", uv=[0, 0, 16, 16]))
    return {"parent": "minecraft:block/block",
            "textures": {"body": mod("block/" + body), "gauge": mod("block/gasworks/" + gauge), "particle": mod("block/" + body)},
            "elements": elements}


def dehydrator_model():
    elements = [g.box((0, 0, 0), (16, 3, 16), "#body"), g.box((0, 13, 0), (16, 16, 16), "#body"),
                g.box((3, 3, 3), (13, 13, 13), "#tank", faces=("north", "east", "south", "west"))]
    for x, z in ((0, 0), (13, 0), (0, 13), (13, 13)):
        elements.append(g.box((x, 3, z), (x + 3, 13, z + 3), "#body", faces=("north", "east", "south", "west")))
    return {"parent": "minecraft:block/block",
            "textures": {"body": mod("block/steel_casing"), "tank": mod("block/bronze_sheet_block"),
                         "particle": mod("block/steel_casing")},
            "elements": elements}


def blocks():
    textures()
    for block, (_, body, _, _, _) in BOOSTERS.items():
        g.write_model("block/%s/block" % block, booster_model(body, "gauge"))
        g.write_model("block/%s/active" % block, booster_model(body, "gauge_active"))
        g.write_json(g.ASSETS / ("blockstates/%s.json" % block), {"variants": {
            "active=false": {"model": mod("block/%s/block" % block)},
            "active=true": {"model": mod("block/%s/active" % block)}}})
    g.write_model("block/gas_dehydrator/block", dehydrator_model())
    g.cube_blockstate("gas_dehydrator")
    for block in [*BOOSTERS, "gas_dehydrator"]:
        g.block_item(block)
        g.loot(block)
    g.tag("minecraft:block/mineable/pickaxe", [*BOOSTERS, "gas_dehydrator"])


# ---- Recipes --------------------------------------------------------------------------------------------------------

def column(name, source, pressure, results, time=200):
    """results: (fluid, mB, tower level), lightest at the top."""
    g.write_json(g.RECIPES / ("distilling/gasworks/%s.json" % name), {
        "type": mod("distilling"), "pressure": pressure, "levels": [r[2] for r in results],
        "ingredients": [g.fluid(source, 1000)], "results": [g.fluid_out(r[0], r[1]) for r in results],
        "processing_time": time})


def chem(kind, name, ingredient, results, time, **extra):
    g.write_json(g.RECIPES / ("%s/gasworks/%s.json" % (kind, name)), {
        "type": mod(kind), **extra, "ingredients": [ingredient], "results": results, "processing_time": time})


def recipes():
    split = lambda butane, propane, ethane, methane: [
        ("butane", butane, 1), ("propane", propane, 2), ("ethane", ethane, 3), ("methane", methane, 4)]
    column("natural_gas", "natural_gas", "pressurised", split(35, 70, 130, 600))
    column("dry_natural_gas", "dry_natural_gas", "pressurised", split(40, 80, 150, 680))
    column("dry_natural_gas_high", "dry_natural_gas", "high", split(50, 90, 160, 700), 160)
    column("dry_natural_gas_extreme", "dry_natural_gas", "extreme", split(50, 90, 160, 700) + [("helium", 5, 6)], 120)
    column("petroleum_gas", "petroleum_gas", "pressurised", [("butane", 350, 1), ("propane", 450, 2), ("ethane", 150, 3)])

    zeolite = {"catalyst": g.ing("zeolite_catalyst")}
    dried = [g.fluid_out("dry_natural_gas", 950), g.fluid_out("minecraft:water", 50)]
    chem("gas_drying", "natural_gas", g.fluid("natural_gas", 1000), dried, 200, heat_requirement="heated", **zeolite)
    chem("gas_drying", "natural_gas_pressure_swing", g.fluid("natural_gas", 1000), dried, 140, pressure="high", **zeolite)
    chem("gas_drying", "biogas", g.fluid("biogas", 1000),
         [g.fluid_out("methane", 550), g.fluid_out("carbon_dioxide", 200)], 200, heat_requirement="heated", **zeolite)

    for gas in ("propane", "butane"):
        chem("gas_compressing", gas + "_to_lpg", g.fluid(gas, 3000), [g.fluid_out("lpg", 1000)], 100)
    chem("chilling", "methane", g.fluid("methane", 1500), [g.fluid_out("liquid_methane", 500)], 300, cold="cryogenic")

    plate = lambda metal: "#%s:gated/plates/%s" % (MOD, metal)
    g.shaped("crafting/gasworks/bronze_pressure_booster", ["PSP", "UMT", "PSP"],
             {"P": plate("bronze"), "S": "create:shaft", "U": "create:mechanical_pump", "M": "thermal_mechanism",
              "T": "create:fluid_tank"}, "bronze_pressure_booster")
    for block, metal, base in (("steel_pressure_booster", "steel", "bronze_pressure_booster"),
                               ("titanium_pressure_booster", "titanium", "steel_pressure_booster")):
        g.shaped("crafting/gasworks/" + block, [" P ", "PBP", " M "],
                 {"P": plate(metal), "B": base, "M": "chemical_mechanism"}, block)
    g.shaped("crafting/gasworks/gas_dehydrator", ["PZP", "TMT", "PPP"],
             {"P": plate("steel"), "Z": "zeolite_catalyst", "T": "create:fluid_tank", "M": "chemical_mechanism"},
             "gas_dehydrator")


# ---- Tags, advancements, lang ---------------------------------------------------------------------------------------

def tags():
    both = [x for gas in GASES for x in (gas, "flowing_" + gas)]
    for name in ("gases", "flare_fuels"):
        g.tag("fluid/" + name, both)
    # fluid/lamp_gases lists these in tools/millworks/gen_gas.py, which owns the whole file


def advancement(name, parent, block, title, description, frame="task"):
    key = "advancements.%s.industry.%s." % (MOD, name)
    g.write_json(g.DATA / ("advancement/industry/%s.json" % name), {
        "display": {"icon": {"id": mod(block)}, "title": {"translate": key + "title"},
                    "description": {"translate": key + "description"}, "frame": frame, "show_toast": True,
                    "announce_to_chat": True, "hidden": False},
        "parent": mod("industry/" + parent),
        "criteria": {"placed": {"trigger": "minecraft:placed_block", "conditions": {"location": [
            {"condition": "minecraft:block_state_property", "block": mod(block)}]}}},
        "requirements": [["placed"]]})
    return {key + "title": title, key + "description": description}


def lang():
    entries = {}
    for block, (title, _, level, rpm, su) in BOOSTERS.items():
        key = "block.%s.%s" % (MOD, block)
        entries[key] = title
        entries.update(g.tooltip(key, "A compressor driven by a shaft from above or below.",
                                 ("Spinning at %d RPM or more" % rpm,
                                  "Gives _%s pressure_ to the machines on its four sides. Uses %d SU per RPM." % (level, su))))
    key = "block.%s.gas_dehydrator" % MOD
    entries[key] = "Gas Dehydrator"
    entries.update(g.tooltip(key, "A desiccant column that dries gases.",
                             ("With a Zeolite Catalyst and heat", "Dries _Natural Gas_ and turns Biogas into _Methane_."),
                             ("With High pressure", "Dries Natural Gas without heat.")))
    for gas, (title, info) in GASES.items():
        entries["fluid_type.%s.%s" % (MOD, gas)] = title
        entries["%s.info.fluids.%s" % (MOD, gas)] = info
    entries.update({"%s.%s" % (MOD, k): v for k, v in {
        "pressure.none": "No", "pressure.pressurised": "Pressurised", "pressure.high": "High",
        "pressure.extreme": "Extreme",
        "chem.pressure": "Pressure: %s",
        "chem.state.needs_pressure": "Needs more pressure",
        "booster.pressure_on": "Supplying %s pressure",
        "booster.pressure_off": "Needs %s RPM for %s pressure",
        "recipe.pressure": "Needs %s pressure",
        "recipe.gas_drying": "Gas Drying",
        "distillation.needs_pressure": "Needs %s pressure",
        "display_source.distillation_column.needs_pressure": "Needs pressure",
        "info.gasworks.pressure_booster": "A Pressure Booster gives pressure to any machine on its four sides while it spins fast enough: Bronze 32 RPM for Pressurised (8 SU/RPM), Steel 64 RPM for High (16 SU/RPM), Titanium 128 RPM for Extreme (32 SU/RPM). A higher level does every lower one. Distillation Columns and chemistry machines use it.",
        "info.gasworks.gas_dehydrator": "The Gas Dehydrator needs a Zeolite Catalyst. Heated from below it dries Natural Gas and turns Biogas into Methane and Carbon Dioxide; with High pressure it dries Natural Gas without heat.",
    }.items()})
    entries.update(advancement("gas_pressure", "distillation", "bronze_pressure_booster", "Under Pressure",
                               "Place a Bronze Pressure Booster"))
    entries.update(advancement("gas_extreme_pressure", "gas_pressure", "titanium_pressure_booster", "Extreme Measures",
                               "Place a Titanium Pressure Booster", "goal"))
    entries.update(advancement("gas_dehydrator", "gas_pressure", "gas_dehydrator", "Bone Dry",
                               "Place a Gas Dehydrator"))
    g.lang(entries)


if __name__ == "__main__":
    blocks()
    recipes()
    tags()
    lang()
    print("gas pressure: done")

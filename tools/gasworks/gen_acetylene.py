#!/usr/bin/env python3
"""Gas Expansion chat 3: acetylene and welding.

Owns: the Carbide Furnace, Acetylene Generator and Carbide Lamp blockstates, models and loot; the torch, helmet lamp and
Calcium Carbide item models and textures; recipe/{carbide_smelting,acetylene_generation}/, recipe/polymerizing/gasworks/,
recipe/hydrotreating/gasworks/, recipe/crafting/gasworks/ (chat 3's), tags/item/weldable.json, the advancements
advancement/industry/gas_{carbide,torch,helmet}.json, their tag entries and lang keys.
The acetylene fluid is in ExpansionFluids.java (textured by tools/fluids/gen_fluid_textures.py).
Guide: guide/systems/gas-expansion.md.
"""
import sys
from pathlib import Path

from PIL import Image, ImageDraw

sys.path.insert(0, str(Path(__file__).resolve().parents[1]))
import genlib as g  # noqa: E402

MOD = g.MOD
GREY, DARK, BRASS, FLAME = (150, 152, 160, 255), (60, 62, 70, 255), (196, 150, 70, 255), (255, 214, 90, 255)


def mod(name):
    return "%s:%s" % (MOD, name)


# ---- Models and textures --------------------------------------------------------------------------------------------

def machine_model(body, core):
    elements = [g.box((0, 0, 0), (16, 3, 16), "#body"), g.box((0, 11, 0), (16, 14, 16), "#body"),
                g.box((2, 3, 2), (14, 11, 14), "#core", faces=("north", "east", "south", "west"))]
    for x, z in ((0, 0), (13, 0), (0, 13), (13, 13)):
        elements.append(g.box((x, 3, z), (x + 3, 11, z + 3), "#body", faces=("north", "east", "south", "west")))
    return {"parent": "minecraft:block/block", "textures": {"body": body, "core": core, "particle": body},
            "elements": elements}


def stub_model():
    shaft = g.box((6, 14, 6), (10, 16, 10), "#axis")
    shaft["faces"]["up"]["texture"] = "#axis_top"
    return {"parent": "minecraft:block/block",
            "textures": {"axis": "create:block/axis", "axis_top": "create:block/axis_top", "particle": "create:block/axis"},
            "elements": [shaft]}


def blocks():
    for block, body, core in (("carbide_furnace", mod("block/steel_casing"), "minecraft:block/blast_furnace_front_on"),
                              ("acetylene_generator", mod("block/bronze_sheet_block"), "minecraft:block/barrel_side")):
        g.write_model("block/%s/block" % block, machine_model(body, core))
        g.write_model("block/%s/stub" % block, stub_model())
        g.cube_blockstate(block)
        g.block_item(block)
        g.loot(block)

    for name, glow in (("carbide_lamp", False), ("carbide_lamp_lit", True)):
        parts = {"body": mod("block/bronze_sheet_block"),
                 "glass": "minecraft:block/glowstone" if glow else "minecraft:block/tinted_glass",
                 "particle": mod("block/bronze_sheet_block")}
        g.write_model("block/carbide_lamp/" + name, {
            "parent": "minecraft:block/block", **({} if glow else {"render_type": "minecraft:translucent"}), "textures": parts, "elements": [
                g.box((5, 0, 5), (11, 3, 11), "#body"), g.box((5, 9, 5), (11, 11, 11), "#body"), g.box((6, 3, 6), (10, 9, 10), "#glass")]})
    g.write_json(g.ASSETS / "blockstates/carbide_lamp.json", {"variants": {
        "fuel=%d" % n: {"model": mod("block/carbide_lamp/carbide_lamp" + ("_lit" if n else ""))} for n in range(5)}})
    g.block_item("carbide_lamp", mod("block/carbide_lamp/carbide_lamp_lit"))
    g.loot("carbide_lamp")


def art(name, draw):
    img = Image.new("RGBA", (16, 16), (0, 0, 0, 0))
    draw(ImageDraw.Draw(img))
    g.save_texture("item/" + name, img)
    g.flat_item(name)


def items():
    def carbide(d):
        d.polygon([(3, 11), (5, 5), (9, 3), (13, 7), (12, 12), (7, 14)], fill=(92, 96, 108, 255), outline=DARK)
        for x, y in ((6, 7), (9, 6), (10, 10), (7, 11)):
            d.point((x, y), fill=(178, 184, 200, 255))

    def torch(tip):
        def draw(d):
            d.line((2, 13, 9, 6), fill=DARK, width=3)
            d.line((8, 7, 11, 4), fill=BRASS, width=2)
            d.line((11, 4, 12, 3), fill=tip, width=2)
            d.point((14, 1), fill=tip)
            d.point((5, 12), fill=BRASS)
        return draw

    def helmet(d):
        d.pieslice((2, 4, 13, 17), 180, 360, fill=(214, 178, 60, 255), outline=DARK)
        d.rectangle((1, 11, 14, 12), fill=DARK)
        d.rectangle((6, 5, 9, 8), fill=GREY, outline=DARK)
        d.point((7, 6), fill=FLAME)
        d.point((8, 7), fill=FLAME)

    art("calcium_carbide", carbide)
    art("cutting_torch", torch(FLAME))
    art("welding_torch", torch((120, 190, 255, 255)))
    art("carbide_helmet_lamp", helmet)


# ---- Recipes --------------------------------------------------------------------------------------------------------

def recipes():
    g.write_json(g.RECIPES / "carbide_smelting/calcium_carbide.json", {
        "type": mod("carbide_smelting"), "heat_requirement": "superheated", "processing_time": 200,
        "ingredients": [g.ing("create:limestone"), g.ing("create:limestone"), g.ing("coke")],
        "results": [g.out("calcium_carbide", 2)]})
    g.write_json(g.RECIPES / "acetylene_generation/acetylene.json", {
        "type": mod("acetylene_generation"), "processing_time": 100,
        "ingredients": [g.ing("calcium_carbide"), g.fluid("minecraft:water", 250)],
        "results": [g.fluid_out("acetylene", 500), g.fluid_out("quicklime_slurry", 125)]})

    # Acetylene plastics
    def chem(kind, name, fluids, results, time, **extra):
        g.write_json(g.RECIPES / ("%s/gasworks/%s.json" % (kind, name)), {
            "type": mod(kind), **extra, "ingredients": fluids, "results": results, "processing_time": time})

    chem("polymerizing", "acetylene_pvc_resin", [g.fluid("acetylene", 500), g.fluid("hydrochloric_acid", 500)],
         [g.out("pvc_resin", 2)], 200)
    chem("polymerizing", "acetylene_neoprene", [g.fluid("acetylene", 500), g.fluid("chlorine", 250)],
         [g.out("synthetic_rubber_blend", 2)], 240, heat_requirement="heated")
    chem("hydrotreating", "acetylene_ethylene", [g.fluid("acetylene", 500), g.fluid("dry_hydrogen", 250)],
         [g.fluid_out("ethylene", 500)], 100)

    bronze, steel = "#%s:gated/plates/bronze" % MOD, "#%s:gated/plates/steel" % MOD
    g.shaped("crafting/gasworks/carbide_furnace", ["PFP", "TMT", "PPP"],
             {"P": steel, "F": "minecraft:blast_furnace", "T": "create:fluid_tank", "M": "thermal_mechanism"},
             "carbide_furnace")
    g.shaped("crafting/gasworks/acetylene_generator", ["PHP", "TMT", "PPP"],
             {"P": bronze, "H": "create:fluid_pipe", "T": "create:fluid_tank", "M": "thermal_mechanism"},
             "acetylene_generator")
    g.shaped("crafting/gasworks/cutting_torch", ["  H", " F ", "PT "],
             {"H": "create:fluid_pipe", "F": "fire_mechanism", "P": steel, "T": "create:fluid_tank"}, "cutting_torch")
    g.shaped("crafting/gasworks/welding_torch", ["  H", " F ", "PT "],
             {"H": "create:fluid_pipe", "F": "fire_mechanism", "P": bronze, "T": "create:fluid_tank"}, "welding_torch")
    g.shaped("crafting/gasworks/carbide_lamp", [" P ", "GFG", " P "],
             {"P": bronze, "G": "minecraft:glass_pane", "F": "fire_mechanism"}, "carbide_lamp")
    g.shaped("crafting/gasworks/carbide_helmet_lamp", ["PLP", "PTP"],
             {"P": bronze, "L": "carbide_lamp", "T": "create:fluid_tank"}, "carbide_helmet_lamp")


# ---- Tags, advancements, lang ---------------------------------------------------------------------------------------

def tags():
    for name in ("gases", "flare_fuels"):
        g.tag("fluid/" + name, ["acetylene", "flowing_acetylene"])
    for block in ("carbide_furnace", "acetylene_generator", "carbide_lamp"):
        g.tag("minecraft:block/mineable/pickaxe", [block])
    vanilla = ["shears", "flint_and_steel", "shield"]
    for metal in ("iron", "golden", "netherite", "chainmail"):
        vanilla += ["%s_%s" % (metal, x) for x in ("helmet", "chestplate", "leggings", "boots")]
        if metal != "chainmail":
            vanilla += ["%s_%s" % (metal, x) for x in ("pickaxe", "axe", "shovel", "hoe", "sword")]
    ours = [mod(x + "_wire_cutters") for x in ("iron", "steel", "titanium")]
    g.own_tag("item/weldable", ["minecraft:" + x for x in vanilla] + ours)


def advancement(name, parent, item, title, description, trigger="inventory_changed"):
    key = "advancements.%s.industry.%s." % (MOD, name)
    g.write_json(g.DATA / ("advancement/industry/%s.json" % name), {
        "display": {"icon": {"id": mod(item)}, "title": {"translate": key + "title"},
                    "description": {"translate": key + "description"}, "frame": "task", "show_toast": True,
                    "announce_to_chat": True, "hidden": False},
        "parent": mod("industry/" + parent),
        "criteria": {"got": {"trigger": "minecraft:inventory_changed", "conditions": {"items": [{"items": mod(item)}]}}},
        "requirements": [["got"]]})
    return {key + "title": title, key + "description": description}


def lang():
    entries = {}

    def block(name, title, summary, *pairs):
        key = "block.%s.%s" % (MOD, name)
        entries[key] = title
        entries.update(g.tooltip(key, summary, *pairs))

    def item(name, title, summary, *pairs):
        key = "item.%s.%s" % (MOD, name)
        entries[key] = title
        entries.update(g.tooltip(key, summary, *pairs))

    block("carbide_furnace", "Carbide Furnace", "A furnace that fuses limestone and coke into Calcium Carbide.",
          ("Over a Superheated burner", "Turns 2 _Limestone_ and 1 _Coke_ into 2 _Calcium Carbide_. Needs 32 RPM, 8 SU per RPM."))
    block("acetylene_generator", "Acetylene Generator", "Drips water onto Calcium Carbide to give off _Acetylene_.",
          ("With water and Calcium Carbide",
           "1 Carbide and 250 mB water give 500 mB _Acetylene_ and 125 mB _Quicklime Slurry_. Needs 8 RPM, 4 SU per RPM."))
    block("carbide_lamp", "Carbide Lamp", "A small bright lamp that burns _Calcium Carbide_.",
          ("Right-click with Calcium Carbide", "Burns for 5 minutes each, up to 4 at once."))
    item("calcium_carbide", "Calcium Carbide", "Made in the Carbide Furnace. Gives _Acetylene_ when wet.")
    item("cutting_torch", "Cutting Torch", "Burns _Acetylene_ to cut metal loose.",
         ("Right-click a metal block", "Breaks it at once and drops its usual loot. 25 mB."),
         ("Right-click an Acetylene tank", "Fills the torch (1000 mB)."))
    item("welding_torch", "Welding Torch", "Burns _Acetylene_ to weld metal back together.",
         ("Right-click a corroded pipe or tank", "Makes it sound again. 50 mB."),
         ("Right-click with a damaged metal tool in the other hand", "Repairs 50 durability for 50 mB."))
    item("carbide_helmet_lamp", "Carbide Helmet Lamp", "A helmet with a flame on the front. It gives no armour.",
         ("Worn, in the dark", "Gives _Night Vision_ and burns 1 mB of Acetylene a second."),
         ("Right-click an Acetylene tank", "Fills it (1000 mB)."))
    entries["fluid_type.%s.acetylene" % MOD] = "Acetylene"
    info = "%s.info.gasworks." % MOD
    entries.update({"%s.%s" % (MOD, k): v for k, v in {
        "info.fluids.acetylene": "Acetylene comes off wet Calcium Carbide in the Acetylene Generator. It fuels the Cutting and Welding Torches and the Helmet Lamp, and makes plastics.",
        "recipe.carbide_smelting": "Carbide Smelting",
        "recipe.acetylene_generation": "Acetylene Generation",
        "gasworks.acetylene_held": "Acetylene: %s / %s mB",
        "gasworks.welded": "Welded sound",
    }.items()})
    entries.update({info + k: v for k, v in {
        "carbide_furnace": "The Carbide Furnace needs a Superheated burner below and a shaft on top (32 RPM, 8 SU/RPM). 2 Limestone and 1 Coke make 2 Calcium Carbide.",
        "acetylene_generator": "The Acetylene Generator needs a shaft on top (8 RPM, 4 SU/RPM). Feed it Calcium Carbide and water: 500 mB Acetylene and 125 mB Quicklime Slurry per carbide.",
        "calcium_carbide": "Made in the Carbide Furnace. Wet it in the Acetylene Generator for Acetylene, or burn it in a Carbide Lamp.",
        "cutting_torch": "Holds 1000 mB of Acetylene. Right-click a metal block to cut it loose (25 mB); it drops only its usual loot. Hitting a mob sets it alight (10 mB). Blocks harder than a netherite block's class are left alone.",
        "welding_torch": "Holds 1000 mB of Acetylene. Right-click a corroded pipe, pump, valve or tank to weld it (50 mB). Hold a damaged metal tool or armour piece in the other hand and right-click to repair 50 durability (50 mB).",
        "carbide_lamp": "Each Calcium Carbide burns 5 minutes at light level 14; it holds 4.",
        "carbide_helmet_lamp": "Worn in the dark it gives Night Vision for 1 mB of Acetylene a second (1000 mB held). No armour.",
    }.items()})
    entries.update(advancement("gas_carbide", "gas_pressure", "calcium_carbide", "Rock That Fizzes",
                               "Make Calcium Carbide"))
    entries.update(advancement("gas_torch", "gas_carbide", "cutting_torch", "Hot Knife", "Craft a Cutting Torch"))
    entries.update(advancement("gas_helmet", "gas_carbide", "carbide_helmet_lamp", "Lamp's On", "Craft a Carbide Helmet Lamp"))
    g.lang(entries)


if __name__ == "__main__":
    blocks()
    items()
    recipes()
    tags()
    lang()
    print("acetylene: done")

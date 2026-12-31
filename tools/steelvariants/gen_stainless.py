#!/usr/bin/env python3
"""Steel Variants, chat 2: the Stainless fluid set, the four Stainless process machines and Pasteurised Milk.

Usage (repo root, needs Pillow and the 1.21.1 client jar):  python3 tools/steelvariants/gen_stainless.py
(a rerun must leave `git status` clean). Run after gen_steel_variants.py (needs its Stainless casing textures) and then run
tools/smart_pump/gen_smart_pump_assets.py (the Stainless Smart Mechanical Pump's assets).

Owns: textures / models / blockstates / item models / loot of the `stainless_steel_` fluid tank, pipes, pump, smart pipe and
valve and their crafting recipes; assets, crafting and processing recipes of the Pasteuriser, Hygienic Mixer, CIP Washer and
Pickling Bath; the Pasteurised Milk bucket; tags/fluid/food_grade; their advancements and lang keys.
Java: `steelvariants/`; guide: `guide/systems/steel-variants.md`.
"""
from __future__ import annotations

import json
import subprocess
import sys
from pathlib import Path

HERE = Path(__file__).resolve().parent
sys.path.insert(0, str(HERE))
sys.path.insert(0, str(HERE.parent / "fluids"))
import gen_steel_variants as gsv  # noqa: E402
import gen_pvc_textures as pvc  # noqa: E402
import gen_fluid_textures as fluid_tex  # noqa: E402

ROOT, MOD, ASSETS, DATA, CEMR, REC, TEX = gsv.ROOT, gsv.MOD, gsv.ASSETS, gsv.DATA, gsv.CEMR, gsv.REC, gsv.TEX
m, item, tag, shaped, write_json, tag_add, box, tan = (gsv.m, gsv.item, gsv.tag, gsv.shaped, gsv.write_json,
                                                       gsv.tag_add, gsv.box, gsv.tan)
LANG: dict[str, str] = {}

PREFIX = "stainless_steel_"
PLATE = tag(m("gated/plates/stainless_steel"))
BOLT = tag(m("gated/bolts/stainless_steel"))
MECHANISM = item(m("thermal_mechanism"))
# block id suffix -> display name pattern
FLUID_NAMES = {"fluid_tank": "Stainless Steel Fluid Tank", "fluid_pipe": "Stainless Steel Fluid Pipe",
               "encased_fluid_pipe": "Encased Stainless Steel Fluid Pipe",
               "glass_fluid_pipe": "Stainless Steel Glass Fluid Pipe",
               "mechanical_pump": "Stainless Steel Mechanical Pump", "smart_fluid_pipe": "Stainless Steel Smart Fluid Pipe",
               "fluid_valve": "Stainless Steel Fluid Valve", "smart_mechanical_pump": "Stainless Steel Smart Mechanical Pump"}

# id -> (name, stress per RPM, spinning part, centre ingredient, what it does, info)
MACHINES = {
    "pasteuriser": ("Pasteuriser", 6, "drum", item(m(PREFIX + "fluid_tank")),
                    "Heats and cools _milk_ into _Pasteurised Milk_.",
                    "Pipe milk into its tank; 1,000 mB of Pasteurised Milk comes out of the other side, ready for a Hygienic Mixer "
                    "(200 ticks at 16 RPM)."),
    "hygienic_mixer": ("Hygienic Mixer", 8, "paddle", item("create:whisk"),
                       "Makes _dairy_ from _Pasteurised Milk_ at better yields than the open routes.",
                       "Takes items and Pasteurised Milk: 3 Cheese (Salt) or 3 Churned Butter (Paper) from 1,000 mB, 2 Khoa (Sugar) "
                       "from 500 mB, and 400 mB of Chocolate Milk or a milkshake from 250 mB."),
    "cip_washer": ("Clean-in-Place Washer", 6, "rotor", item(m(PREFIX + "mechanical_pump")),
                   "A _lye wash_ that strips dye and moss.",
                   "Per 100 mB of Lye: dyed Wool and Carpet turn white, dyed Terracotta plain, and Mossy Cobblestone and Mossy "
                   "Stone Bricks clean."),
    "pickling_bath": ("Pickling Bath", 4, "rack", item("create:item_drain"),
                      "A _sulfuric acid_ bath that strips the patina off _copper_.",
                      "Per 50 mB of Sulfuric Acid: an exposed, weathered or oxidised Copper Block, Cut Copper, Cut Copper Slab or "
                      "Cut Copper Stairs comes out bright again."),
}

COLOURS = ("orange", "magenta", "light_blue", "yellow", "lime", "pink", "gray", "light_gray", "cyan", "purple", "blue",
           "brown", "green", "red", "black")


# ---- The Stainless fluid set ---------------------------------------------------------------------------------------

def fluid_set() -> None:
    pvc.RAMP = [(p, tuple(c)) for p, c in gsv.RAMPS["stainless_steel"]]
    pairs = [(src, pvc.TEXTURES / "block" / (PREFIX + folder) / src.name)
             for folder in pvc.FOLDERS for src in sorted((pvc.TEXTURES / "block" / ("steel_" + folder)).glob("*.png"))]
    pvc.recolour_set(pairs)

    def copy(src: Path, dst: Path) -> None:
        dst.parent.mkdir(parents=True, exist_ok=True)
        dst.write_text(src.read_text().replace("galvanized_", PREFIX))

    for b in pvc.BLOCKS:
        copy(ASSETS / f"blockstates/galvanized_{b}.json", ASSETS / f"blockstates/{PREFIX}{b}.json")
        copy(CEMR / f"loot_table/blocks/galvanized_{b}.json", CEMR / f"loot_table/blocks/{PREFIX}{b}.json")
    for i in pvc.ITEMS:
        copy(ASSETS / f"models/item/galvanized_{i}.json", ASSETS / f"models/item/{PREFIX}{i}.json")
    for d in pvc.MODEL_DIRS:
        source = ASSETS / "models/block" / ("galvanized_" + d)
        for src in sorted(source.rglob("*.json")):
            copy(src, ASSETS / "models/block" / (PREFIX + d) / src.relative_to(source))

    def shapeless(name: str, ingredients: list) -> None:
        write_json(REC / f"crafting/steel_variants/{PREFIX}{name}.json",
                   {"type": "minecraft:crafting_shapeless", "category": "misc", "ingredients": ingredients,
                    "result": {"count": 1, "id": m(PREFIX + name)}})

    for name in ("fluid_tank", "fluid_valve", "mechanical_pump"):
        shapeless(name, [item(m("steel_" + name)), PLATE, MECHANISM, BOLT, BOLT])
    shapeless("smart_fluid_pipe", [item(m("steel_smart_fluid_pipe")), PLATE, MECHANISM])
    shapeless("smart_mechanical_pump", [item(m(PREFIX + "mechanical_pump")), item(m(PREFIX + "smart_fluid_pipe"))])
    write_json(REC / f"crafting/steel_variants/{PREFIX}fluid_pipe.json",
               shaped(["PPP", "PSP", "PPP"], {"P": item(m("steel_fluid_pipe")), "S": PLATE}, m(PREFIX + "fluid_pipe"), 8,
                      category="misc"))


# ---- Machines ------------------------------------------------------------------------------------------------------

def machines() -> None:
    tex = {"casing": m("block/stainless_steel_casing"), "sheet": m("block/stainless_steel_sheet_block"),
           "dark": "minecraft:block/deepslate_bricks", "milk": "minecraft:block/white_concrete",
           "lye": "minecraft:block/white_stained_glass", "acid": "minecraft:block/yellow_terracotta",
           "copper": "minecraft:block/copper_block", "axis": "create:block/axis", "axis_top": "create:block/axis_top",
           "particle": m("block/stainless_steel_sheet_block")}
    legs = [box([x, 4, z], [x + 2, 14, z + 2], "#sheet", name="post%d" % i)
            for i, (x, z) in enumerate([(0, 0), (14, 0), (0, 14), (14, 14)])]
    plinth = box([0, 0, 0], [16, 4, 16], "#casing", name="plinth")
    rim = [box([0, 14, 0], [16, 16, 2], "#casing", name="rim_n"), box([0, 14, 14], [16, 16, 16], "#casing", name="rim_s")]
    shaft = tan.shaft([7, 4, 7], [9, 12, 9])
    specs = {
        # Pasteuriser: a milk trough either side of a heat-exchanger drum.
        "pasteuriser": ([box([1, 4, 2], [5, 9, 14], "#milk", name="raw"), box([11, 4, 2], [15, 9, 14], "#milk", name="clean")],
                        [shaft, box([5, 6, 4], [11, 12, 12], "#sheet", name="drum"),
                         box([4, 8, 5], [12, 10, 11], "#dark", name="band")]),
        # Hygienic Mixer: a closed milk tub with a flat paddle.
        "hygienic_mixer": ([box([2, 4, 2], [14, 8, 14], "#milk", name="tub"), box([2, 8, 2], [14, 11, 3], "#sheet", name="wall_n"),
                            box([2, 8, 13], [14, 11, 14], "#sheet", name="wall_s")],
                           [shaft, box([3, 9, 7], [13, 11, 9], "#sheet", name="paddle"),
                            box([7, 12, 3], [9, 13, 13], "#dark", name="arm")]),
        # CIP Washer: a lye bay with a spray rotor on top.
        "cip_washer": ([box([2, 4, 2], [14, 6, 14], "#lye", name="sump"), box([1, 4, 1], [15, 8, 2], "#casing", name="lip_n"),
                        box([1, 4, 14], [15, 8, 15], "#casing", name="lip_s")],
                       [shaft, box([2, 12, 7], [14, 13, 9], "#sheet", name="bar_x"),
                        box([7, 12, 2], [9, 13, 14], "#sheet", name="bar_z")]),
        # Pickling Bath: an open acid tank with a turning rack of copper.
        "pickling_bath": ([box([1, 4, 1], [15, 7, 15], "#acid", name="acid"), box([0, 4, 0], [16, 10, 1], "#sheet", name="wall_n"),
                           box([0, 4, 15], [16, 10, 16], "#sheet", name="wall_s")],
                          [shaft, box([3, 10, 6], [13, 11, 10], "#dark", name="rack"),
                           box([4, 7, 7], [6, 10, 9], "#copper", name="load_a"),
                           box([10, 7, 7], [12, 10, 9], "#copper", name="load_b")]),
    }
    for block_id, (inside, part) in specs.items():
        frame = [plinth, *legs, *inside, *rim]
        keys = lambda els: tuple(dict.fromkeys(["casing", *(f["texture"].lstrip("#") for e in els for f in e["faces"].values())]))
        _, _, part_name, centre, *_ = MACHINES[block_id]
        tan.machine(block_id, tex, frame, keys(frame), part_name, part, keys(part),
                    clear="lye" if block_id == "cip_washer" else None)
        tan.loot_table(block_id)
        write_json(REC / f"crafting/steel_variants/{block_id}.json", shaped(
            ["PMP", "SRS", "PCP"], {"P": PLATE, "M": MECHANISM, "S": item("create:shaft"), "R": centre,
                                    "C": item(m("stainless_steel_casing"))}, m(block_id), category="misc"))


def tool_tags() -> None:
    ids = [PREFIX + n for n in FLUID_NAMES] + list(MACHINES)
    tag_add("mineable/pickaxe", ids)
    tag_add("needs_iron_tool", ids)


# ---- Processing recipes, Pasteurised Milk --------------------------------------------------------------------------

def fluid(fid: str, amount: int) -> dict:
    return {"type": "neoforge:single", "fluid": fid, "amount": amount}


def recipe(kind: str, name: str, ingredients: list, results: list, ticks: int) -> None:
    write_json(REC / f"{kind}/{name}.json", {"type": m(kind), "ingredients": ingredients, "results": results,
                                             "processing_time": ticks})


def processing() -> None:
    milk = m("pasteurised_milk")
    recipe("pasteurising", "pasteurised_milk", [fluid("minecraft:milk", 1000)], [{"id": milk, "amount": 1000}], 200)

    salt = item(m("salt"))
    for name, items, amount, results in (
            ("cheese", [salt], 1000, [{"id": m("cheese"), "count": 3}]),
            ("churned_butter", [item("minecraft:paper")], 1000, [{"id": m("churned_butter"), "count": 3}, {"id": m("whey_bottle")}]),
            ("khoa", [item("minecraft:sugar")], 500, [{"id": m("khoa"), "count": 2}]),
            ("chocolate_milk", [item(m("chocolate_bar"))], 250, [{"id": m("chocolate_milk"), "amount": 400}]),
            ("vanilla_milkshake", [item(m("vanilla_ice_cream"))], 250, [{"id": m("vanilla_milkshake"), "amount": 400}]),
            ("berry_milkshake", [item(m("berry_ice_cream"))], 250, [{"id": m("berry_milkshake"), "amount": 400}])):
        recipe("hygienic_mixing", name, items + [fluid(milk, amount)], results, 120)

    lye = fluid(m("lye"), 100)
    for name, choices, result in (
            ("white_wool", [f"minecraft:{c}_wool" for c in COLOURS], "minecraft:white_wool"),
            ("white_carpet", [f"minecraft:{c}_carpet" for c in COLOURS], "minecraft:white_carpet"),
            ("terracotta", [f"minecraft:{c}_terracotta" for c in ("white",) + COLOURS], "minecraft:terracotta"),
            ("cobblestone", ["minecraft:mossy_cobblestone"], "minecraft:cobblestone"),
            ("stone_bricks", ["minecraft:mossy_stone_bricks"], "minecraft:stone_bricks")):
        ing = [item(c) for c in choices]
        recipe("cip_washing", name, [ing if len(ing) > 1 else ing[0], lye], [{"id": result}], 60)

    acid = fluid(m("sulfuric_acid"), 50)
    for stage in ("exposed", "weathered", "oxidized"):
        for src, result in ((f"{stage}_copper", "copper_block"), (f"{stage}_cut_copper", "cut_copper"),
                            (f"{stage}_cut_copper_slab", "cut_copper_slab"),
                            (f"{stage}_cut_copper_stairs", "cut_copper_stairs")):
            recipe("acid_pickling", src, [item("minecraft:" + src), acid], [{"id": "minecraft:" + result}], 80)


def pasteurised_milk() -> None:
    bucket, water = fluid_tex.load_bucket_sources(fluid_tex.CLIENT_JAR)
    fluid_tex.write_png(TEX / "item/fluid_expansion/pasteurised_milk_bucket.png",
                        fluid_tex.make_bucket(bucket, water, "WATERY", (0xF8, 0xF6, 0xE8)))
    write_json(ASSETS / "models/item/pasteurised_milk_bucket.json", {
        "parent": "minecraft:item/generated",
        "textures": {"layer0": m("item/fluid_expansion/pasteurised_milk_bucket")}})
    # Fluids a Stainless network moves at full speed (FluidViscosity.FOOD_GRADE).
    syrups = ("maple_syrup", "sugar_syrup", "soda_syrup", "molasses", "buttercream", "chocolate_ganache",
              "cream_cheese_frosting", "fondant", "caramel_sauce", "gulab_syrup", "soy_milk", "olive_oil", "sesame_oil",
              "tempered_dark_chocolate", "tempered_milk_chocolate", "tempered_white_chocolate", "tempered_ruby_chocolate")
    values: list = [{"id": "minecraft:milk", "required": False}, "#" + m("drinks")]
    for fid in ("pasteurised_milk", "cream", *syrups):
        values += [m(fid), m("flowing_" + fid)]
    write_json(CEMR / "tags/fluid/food_grade.json", {"values": values})


# ---- Advancements and lang -----------------------------------------------------------------------------------------

def advancements() -> None:
    placed = lambda block: {"place": {"trigger": "minecraft:placed_block", "conditions": {"location": [
        {"condition": "minecraft:block_state_property", "block": m(block)}]}}}
    pipe = {"pipe": {"trigger": "minecraft:inventory_changed", "conditions": {"items": [{"items": m(PREFIX + "fluid_pipe")}]}}}
    for adv, parent, icon, criteria, title, desc in (
            ("stainless_fluids", "root", PREFIX + "fluid_pipe", pipe, "Food Grade", "Make a Stainless Steel Fluid Pipe"),
            ("pasteuriser", "stainless_fluids", "pasteuriser", placed("pasteuriser"), "Best Before", "Place a Pasteuriser"),
            ("hygienic_mixer", "pasteuriser", "hygienic_mixer", placed("hygienic_mixer"), "Spotless Dairy",
             "Place a Hygienic Mixer")):
        key = f"advancements.{MOD}.steel_variants.{adv}"
        write_json(CEMR / f"advancement/steel_variants/{adv}.json", {
            "display": {"icon": {"id": m(icon)}, "title": {"translate": key + ".title"},
                        "description": {"translate": key + ".description"}, "frame": "task", "show_toast": True,
                        "announce_to_chat": True, "hidden": False},
            "criteria": criteria, "requirements": [list(criteria)], "parent": m(f"steel_variants/{parent}")})
        LANG[key + ".title"], LANG[key + ".description"] = title, desc


def tooltip(block: str, summary: str, *pairs: tuple[str, str]) -> None:
    key = f"block.{MOD}.{block}.tooltip."
    LANG[key + "summary"] = summary
    for i, (cond, behaviour) in enumerate(pairs, 1):
        LANG[key + f"condition{i}"], LANG[key + f"behaviour{i}"] = cond, behaviour


def lang() -> None:
    for suffix, name in FLUID_NAMES.items():
        block = PREFIX + suffix
        LANG[f"block.{MOD}.{block}"] = name
        if suffix in ("fluid_tank", "fluid_pipe", "mechanical_pump", "smart_fluid_pipe", "fluid_valve"):
            tooltip(block, "A _food-grade_ version with the strength of the _Steel_ one.",
                    ("When carrying food", "Milk, syrups, chocolate and drinks flow at _full speed_, however thick."),
                    ("When carrying acid", "Resists the same acids as _Steel_."))
    tooltip(PREFIX + "smart_mechanical_pump",
            "A _Mechanical Pump_ with a built-in _fluid filter_, in _food-grade_ Stainless Steel.",
            ("Filter slot", "Only the filtered fluid may pass. Toggle _Invert_ in the settings to pump everything _except_ it."),
            ("Modes", "_Normal_, _Limited_, _Metered_ or _Stock Demand_."),
            ("Right-click with an empty hand", "Opens the settings. The face shows the live flow in mB/t."))
    K = f"{MOD}.info.steel_variants."
    for block_id, (name, stress, _, _, summary, info) in MACHINES.items():
        LANG[f"block.{MOD}.{block_id}"] = name
        tooltip(block_id, summary, ("When powered from below", "Works what is put in, faster the faster it turns."),
                ("When its output is full", "It _stalls_ until there is room."))
        LANG[K + block_id] = f"The {name} (Thermal gated, {stress} SU per RPM). {info}"
    LANG[K + "stainless_fluids"] = (
        "The Stainless Steel fluid set (tank, pipes, pumps, valve; no steam engine) has Steel's capacity, pressure and acid "
        "resistance, and is food-grade: milk, syrups, chocolate and drinks flow through it at full speed.")
    for kind, title in (("pasteurising", "Pasteurising"), ("hygienic_mixing", "Hygienic Mixing"),
                        ("cip_washing", "Clean-in-Place Washing"), ("acid_pickling", "Acid Pickling")):
        LANG[f"{MOD}.recipe.{kind}"] = title
    LANG[f"fluid_type.{MOD}.pasteurised_milk"] = "Pasteurised Milk"
    LANG[f"item.{MOD}.pasteurised_milk_bucket"] = "Pasteurised Milk Bucket"
    LANG[f"{MOD}.info.fluids.pasteurised_milk"] = "Made by a Pasteuriser from milk. Used by the Hygienic Mixer."
    subprocess.run(["python3", str(ROOT / "tools/lang_add.py"), "-f", "-"], input=json.dumps(LANG).encode(), check=True, cwd=ROOT)


def main() -> None:
    fluid_set()
    machines()
    tool_tags()
    processing()
    pasteurised_milk()
    advancements()
    lang()
    print(f"Generated Steel Variants chat 2: the Stainless fluid set, {len(MACHINES)} machines, {len(LANG)} lang keys.")


if __name__ == "__main__":
    main()

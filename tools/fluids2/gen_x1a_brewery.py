#!/usr/bin/env python3
"""Fluid Expansion II X1a: the Brewery. Never hand-edit what it writes.

Usage (from the repo root, needs Pillow): python3 tools/fluids2/gen_x1a_brewery.py

Machines: Brewing Kettle (+ Compressed, Parallel, Routed), Juice Press (+ Compressed), Carbonator. Writes, all under
src/main/resources/ and deterministic (a rerun leaves git status clean):
  assets/.../textures/block/fluids2/{kettle_inside,..._band,...}.png   recoloured from the Bronze casing
  assets/.../models/block/fluids2/{brewing_kettle,compressed_...,parallel_...,routed_...,carbonator}.json
  assets/.../models/block/{juice_press,compressed_juice_press}/{block,screw,item}.json (children of the Seed Oil Press)
  assets/.../blockstates/<id>.json, models/item/<id>.json, data/.../loot_table/blocks/<id>.json (lanes: blockstate only)
  data/.../recipe/crafting/fluids2/<id>.json                        crafting recipes of the seven machines
  data/.../recipe/{brewing,juicing,carbonating}/fluids2/*.json      the recipes
  lang (one contiguous appended block, keys that are missing), mineable/pickaxe and create:non_movable (appended)
"""

import json
import sys
from pathlib import Path

sys.path.insert(0, str(Path(__file__).resolve().parent.parent / "workshop"))
from workshop_common import (ASSETS, BRONZE, DARK_COPPER, MOD, TEXTURES, box, child_model, create_texture,  # noqa: E402
                             recolour, save_texture, write_model)

ROOT = Path(__file__).resolve().parent.parent.parent
DATA = ROOT / "src/main/resources/data"
MODID_DATA = DATA / MOD
LANG = ASSETS / "lang/en_us.json"

CASING = "%s:block/infrastructure/bronze_casing" % MOD
SHEET = "%s:block/bronze_sheet_block" % MOD
TEXDIR = "block/fluids2"

DARK = [(0.0, (14, 10, 8)), (0.5, (44, 30, 22)), (1.0, (86, 60, 40))]
RED = [(0.0, (40, 10, 10)), (0.5, (140, 36, 32)), (1.0, (214, 96, 84))]
MAGENTA = [(0.0, (40, 10, 38)), (0.5, (136, 40, 130)), (1.0, (210, 100, 200))]
BLUE_STEEL = [(0.0, (16, 30, 48)), (0.5, (60, 104, 140)), (1.0, (156, 200, 226))]
BERRY = [(0.0, (46, 10, 16)), (0.5, (150, 40, 52)), (1.0, (222, 120, 120))]
DARK_BERRY = [(0.0, (30, 8, 12)), (0.5, (96, 28, 36)), (1.0, (160, 80, 80))]

KETTLES = ["brewing_kettle", "compressed_brewing_kettle", "parallel_brewing_kettle", "routed_brewing_kettle"]
BLOCKS = KETTLES + ["juice_press", "compressed_juice_press", "carbonator"]
LANES = ["parallel_brewing_kettle_lane", "routed_brewing_kettle_lane"]
MASTERS = ["parallel_brewing_kettle", "routed_brewing_kettle"]


def write_json(path, data):
    path.parent.mkdir(parents=True, exist_ok=True)
    path.write_text(json.dumps(data, indent=2, ensure_ascii=False) + "\n", encoding="utf-8")


def asset(path, data):
    write_json(ASSETS / path, data)


def mod(path):
    return "%s:%s" % (MOD, path)


# ---- Textures -------------------------------------------------------------------------------------------------------

def casing_image():
    from PIL import Image
    return Image.open(TEXTURES / "block/infrastructure/bronze_casing.png").convert("RGBA")


def textures():
    base = casing_image()
    save_texture("%s/kettle_inside" % TEXDIR, recolour(base, DARK))
    save_texture("%s/kettle_band_parallel" % TEXDIR, recolour(base, RED))
    save_texture("%s/kettle_band_routed" % TEXDIR, recolour(base, MAGENTA))
    save_texture("%s/compressed_kettle_body" % TEXDIR, recolour(base, DARK_COPPER))
    save_texture("%s/carbonator_body" % TEXDIR, recolour(base, BLUE_STEEL))
    save_texture("%s/carbonator_inside" % TEXDIR, recolour(base, DARK))
    save_texture("block/juice_press/vat", recolour(create_texture("block/copper_casing"), BERRY))
    save_texture("block/compressed_juice_press/vat", recolour(create_texture("block/copper_casing"), DARK_BERRY))


# ---- Models ---------------------------------------------------------------------------------------------------------

def kettle_model():
    """A bronze cauldron on a plate: body with an open top (the shaft is the stirrer, drawn by the renderer)."""
    walls = {"north": "#body", "east": "#body", "south": "#body", "west": "#body", "up": "#inside", "down": "#body"}
    e = [
        box([0, 0, 0], [16, 2, 16], "#rim", name="plate"),
        box([1, 2, 1], [15, 12, 15], walls, name="body"),
        box([0.5, 5, 0.5], [15.5, 7, 15.5], "#band", name="hoop"),
        box([0, 12, 0], [16, 14, 2], "#rim", name="rim_n"),
        box([0, 12, 14], [16, 14, 16], "#rim", name="rim_s"),
        box([0, 12, 2], [2, 14, 14], "#rim", name="rim_w"),
        box([14, 12, 2], [16, 14, 14], "#rim", name="rim_e"),
        box([15, 8, 6], [17, 10, 10], "#band", name="handle_e"),
        box([-1, 8, 6], [1, 10, 10], "#band", name="handle_w"),
    ]
    return {
        "parent": "minecraft:block/block",
        "textures": {"body": CASING, "rim": SHEET, "band": SHEET, "inside": mod("%s/kettle_inside" % TEXDIR),
                     "particle": CASING},
        "elements": e,
    }


def carbonator_model():
    """A pressure vessel: tall blue-steel cylinder with bands, a domed cap and a gas inlet."""
    e = [
        box([1, 0, 1], [15, 2, 15], "#band", name="foot"),
        box([2, 2, 2], [14, 11, 14], "#body", name="body"),
        box([1.5, 4, 1.5], [14.5, 5.5, 14.5], "#band", name="hoop_low"),
        box([1.5, 8, 1.5], [14.5, 9.5, 14.5], "#band", name="hoop_high"),
        box([3, 11, 3], [13, 13, 13], {"north": "#band", "east": "#band", "south": "#band", "west": "#band",
                                       "up": "#inside", "down": "#band"}, name="cap"),
        box([14, 5.5, 7], [16, 8.5, 9], "#band", name="inlet"),
        box([6, 3, 14], [10, 6, 16], "#band", name="outlet"),
    ]
    return {
        "parent": "minecraft:block/block",
        "textures": {"body": mod("%s/carbonator_body" % TEXDIR), "band": SHEET,
                     "inside": mod("%s/carbonator_inside" % TEXDIR), "particle": mod("%s/carbonator_body" % TEXDIR)},
        "elements": e,
    }


def models():
    base = "block/fluids2/brewing_kettle"
    write_model(base, kettle_model())
    write_model("block/fluids2/compressed_brewing_kettle", child_model(
        mod(base), {"body": mod("%s/compressed_kettle_body" % TEXDIR), "particle": mod("%s/compressed_kettle_body" % TEXDIR)}))
    for tier in ("parallel", "routed"):
        band = mod("%s/kettle_band_%s" % (TEXDIR, tier))
        write_model("block/fluids2/%s_brewing_kettle" % tier, child_model(
            mod(base), {"band": band, "rim": band, "particle": band}))
    write_model("block/fluids2/carbonator", carbonator_model())
    # Juice Press: children of the Seed Oil Press's models (the screw is a partial spinning with the shaft below).
    for pid, vat, frame in (("juice_press", mod("block/juice_press/vat"), CASING),
                            ("compressed_juice_press", mod("block/compressed_juice_press/vat"),
                             mod("block/compressed_seed_oil_press/casing"))):
        frame_tex = {"casing": frame, "frame": frame, "vat": vat, "particle": vat}
        plate = {"plate": SHEET if pid == "juice_press" else mod("block/compressed_seed_oil_press/plate")}
        write_model("block/%s/block" % pid, child_model(mod("block/seed_oil_press/block"), frame_tex))
        write_model("block/%s/screw" % pid, child_model(mod("block/seed_oil_press/screw"), plate | {"particle": vat}))
        write_model("block/%s/item" % pid, child_model(mod("block/seed_oil_press/item"), frame_tex | plate))


def block_model(block_id):
    if block_id in ("juice_press", "compressed_juice_press"):
        return mod("block/%s/block" % block_id)
    return mod("block/fluids2/%s" % block_id)


def item_model(block_id):
    if block_id in ("juice_press", "compressed_juice_press"):
        return mod("block/%s/item" % block_id)
    return mod("block/fluids2/%s" % block_id)


def loot(block_id):
    return {
        "type": "minecraft:block",
        "pools": [{"rolls": 1.0, "bonus_rolls": 0.0,
                   "entries": [{"type": "minecraft:item", "name": mod(block_id)}],
                   "conditions": [{"condition": "minecraft:survives_explosion"}]}],
        "random_sequence": mod("blocks/%s" % block_id),
    }


def blockstates():
    for b in BLOCKS:
        model = block_model(b)
        if b in MASTERS:
            states = {"axis=x": {"model": model}, "axis=z": {"model": model, "y": 90}}
        else:
            states = {"": {"model": model}}
        asset("blockstates/%s.json" % b, {"variants": states})
        asset("models/item/%s.json" % b, {"parent": item_model(b)})
        write_json(MODID_DATA / ("loot_table/blocks/%s.json" % b), loot(b))
    for lane in LANES:
        model = block_model(lane[:-len("_lane")])
        states = {}
        for axis, extra in (("x", {}), ("z", {"y": 90})):
            for positive in ("true", "false"):
                states["axis=%s,positive=%s" % (axis, positive)] = {"model": model, **extra}
        asset("blockstates/%s.json" % lane, {"variants": states})


# ---- Crafting recipes -----------------------------------------------------------------------------------------------

def item(i):
    return {"item": i}


def tag(t):
    return {"tag": t}


PLATES = tag("createevenmorerecipes:gated/plates/bronze")
THERMAL = item(mod("thermal_mechanism"))


def shaped(result, pattern, key):
    return {"type": "minecraft:crafting_shaped", "category": "misc", "pattern": pattern, "key": key,
            "result": {"count": 1, "id": mod(result)}}


def compressed_of(result, base):
    return shaped(result, ["GMG", "SXS", "RSR"], {
        "S": item(mod("bronze_sheet_block")), "X": item(mod(base)), "M": THERMAL, "G": item(mod("bronze_gear")),
        "R": item(mod("bronze_rivets"))})


def crafting():
    out = {
        "brewing_kettle": shaped("brewing_kettle", [" W ", "SCS", " M "], {
            "W": item("create:whisk"), "C": item("minecraft:cauldron"), "S": PLATES, "M": THERMAL}),
        "compressed_brewing_kettle": compressed_of("compressed_brewing_kettle", "brewing_kettle"),
        "parallel_brewing_kettle": shaped("parallel_brewing_kettle", ["HHH", "SMS", " C "], {
            "H": item(mod("brewing_kettle")), "M": item(mod("parallel_mechanism")), "S": PLATES,
            "C": item(mod("bronze_casing"))}),
        "routed_brewing_kettle": {
            "type": "minecraft:crafting_shapeless", "category": "misc",
            "ingredients": [item(mod("parallel_brewing_kettle")), item(mod("logistics_node")),
                            item(mod("logistics_mechanism"))],
            "result": {"count": 1, "id": mod("routed_brewing_kettle")}},
        "juice_press": shaped("juice_press", ["SMS", "TXT", "S S"], {
            "S": PLATES, "M": THERMAL, "T": item("create:fluid_pipe"), "X": item(mod("seed_oil_press"))}),
        "compressed_juice_press": compressed_of("compressed_juice_press", "juice_press"),
        "carbonator": shaped("carbonator", ["SMS", "TXT", "S S"], {
            "S": PLATES, "M": THERMAL, "T": item("create:fluid_pipe"), "X": item("create:fluid_tank")}),
    }
    for name, recipe in out.items():
        write_json(MODID_DATA / ("recipe/crafting/fluids2/%s.json" % name), recipe)


# ---- Machine recipes ------------------------------------------------------------------------------------------------

WATER = {"type": "neoforge:single", "fluid": "minecraft:water", "amount": 1000}


def fluid_in(fluid, amount):
    return {"type": "neoforge:single", "fluid": fluid, "amount": amount}


def fluid_out(fluid, amount):
    return {"id": mod(fluid), "amount": amount}


def repeat(i, n):
    return [item(i)] * n


# name, processing_time, heat, ingredients, result
BREWING = [
    ("wort", 400, [*repeat("minecraft:wheat", 3), fluid_in("minecraft:water", 1000)], ("wort", 1000)),
    ("sugar_syrup_from_cane", 300, [*repeat("minecraft:sugar_cane", 4), fluid_in("minecraft:water", 1000)],
     ("sugar_syrup", 1000)),
    ("sugar_syrup_from_sugar", 300, [*repeat("minecraft:sugar", 4), fluid_in("minecraft:water", 1000)],
     ("sugar_syrup", 1000)),
    ("soda_syrup", 400, [*repeat("minecraft:sugar", 2), *repeat("minecraft:sweet_berries", 2),
                         fluid_in("minecraft:water", 1000)], ("soda_syrup", 1000)),
    ("broth_from_bones", 600, [*repeat("minecraft:bone", 2), fluid_in("minecraft:water", 1000)], ("broth", 1000)),
    ("broth_from_beef", 400, [item("minecraft:cooked_beef"), fluid_in("minecraft:water", 1000)], ("broth", 1000)),
    ("broth_from_chicken", 400, [item("minecraft:cooked_chicken"), fluid_in("minecraft:water", 1000)],
     ("broth", 1000)),
]

BONE_MEAL = {"id": "minecraft:bone_meal", "chance": 0.1}
WOOD_PULP = {"id": mod("wood_pulp"), "chance": 0.1}
# name, ingredient, fluid, amount, byproduct
JUICING = [
    ("apple_juice", "minecraft:apple", 4, "apple_juice", 400, BONE_MEAL),
    ("berry_juice", "minecraft:sweet_berries", 6, "berry_juice", 300, BONE_MEAL),
    ("glow_berry_juice", "minecraft:glow_berries", 4, "glow_berry_juice", 200, BONE_MEAL),
    ("melon_juice", "minecraft:melon_slice", 4, "melon_juice", 200, BONE_MEAL),
    ("carrot_juice", "minecraft:carrot", 4, "carrot_juice", 250, BONE_MEAL),
    ("liquid_egg", "minecraft:egg", 4, "liquid_egg", 200, None),
    ("sugar_syrup_from_cane", "minecraft:sugar_cane", 4, "sugar_syrup", 200, WOOD_PULP),
    ("sugar_syrup_from_beetroot", "minecraft:beetroot", 4, "sugar_syrup", 150, BONE_MEAL),
    ("chorus_juice", "minecraft:chorus_fruit", 1, "chorus_juice", 250, None),
    ("starch_slurry_from_potato", "minecraft:potato", 4, "starch_slurry", 200, None),
    ("starch_slurry_from_wheat", "minecraft:wheat", 4, "starch_slurry", 150, None),
]

CARBONATING = [
    ("soda_pop", 200, [fluid_in(mod("soda_syrup"), 250), fluid_in(mod("carbon_dioxide"), 500)], ("soda_pop", 750)),
    ("sparkling_water", 200, [fluid_in("minecraft:water", 1000), fluid_in(mod("carbon_dioxide"), 500)],
     ("sparkling_water", 1000)),
    ("mineral_water", 200, [fluid_in(mod("sparkling_water"), 500), item(mod("salt"))], ("mineral_water", 500)),
]


def machine_recipes():
    for name, time, ing, (res, amt) in BREWING:
        write_json(MODID_DATA / ("recipe/brewing/fluids2/%s.json" % name), {
            "type": mod("brewing"), "heat_requirement": "heated", "processing_time": time,
            "ingredients": ing, "results": [fluid_out(res, amt)]})
    for name, ing, count, res, amt, by in JUICING:
        results = [fluid_out(res, amt)] + ([by] if by else [])
        write_json(MODID_DATA / ("recipe/juicing/fluids2/%s.json" % name), {
            "type": mod("juicing"), "ingredients": repeat(ing, count),
            "results": results, "processing_time": 100})
    for name, time, ing, (res, amt) in CARBONATING:
        write_json(MODID_DATA / ("recipe/carbonating/fluids2/%s.json" % name), {
            "type": mod("carbonating"), "processing_time": time, "ingredients": ing,
            "results": [fluid_out(res, amt)]})


# ---- Tags -----------------------------------------------------------------------------------------------------------

def append_tag(path, entries):
    data = json.loads(path.read_text(encoding="utf-8"))
    for e in entries:
        if e not in data["values"]:
            data["values"].append(e)
    write_json(path, data)


def tags():
    append_tag(DATA / "minecraft/tags/block/mineable/pickaxe.json", [mod(b) for b in BLOCKS + LANES])
    append_tag(DATA / "create/tags/block/non_movable.json", [mod(b) for b in MASTERS + LANES])


# ---- Lang -----------------------------------------------------------------------------------------------------------

NAMES = {
    "brewing_kettle": "Brewing Kettle",
    "compressed_brewing_kettle": "Compressed Brewing Kettle",
    "parallel_brewing_kettle": "Parallel Brewing Kettle",
    "routed_brewing_kettle": "Routed Brewing Kettle",
    "juice_press": "Juice Press",
    "compressed_juice_press": "Compressed Juice Press",
    "carbonator": "Carbonator",
}


def lang_entries():
    L = {}
    for b, n in NAMES.items():
        L["block.%s.%s" % (MOD, b)] = n
    L["block.%s.parallel_brewing_kettle_lane" % MOD] = "Parallel Brewing Kettle Cauldron"
    L["block.%s.routed_brewing_kettle_lane" % MOD] = "Routed Brewing Kettle Cauldron"

    def tip(b, summary, *pairs):
        k = "block.%s.%s.tooltip." % (MOD, b)
        L[k + "summary"] = summary
        for i, (cond, beh) in enumerate(pairs, 1):
            L[k + "condition%d" % i] = cond
            L[k + "behaviour%d" % i] = beh

    tip("brewing_kettle",
        "A heated bronze cauldron that brews _items and up to 2 fluids_ into a fluid: wort, syrups, soda syrup and broth.",
        ("When powered from the top",
         "Runs at _16 RPM_ or more (8 SU per RPM) and faster the faster it turns. The shaft goes on top because the burner goes below."),
        ("When it sits on a burner",
         "A recipe runs only when the burner below is hot enough: a _heated_ Blaze Burner, an Extreme Blaze Burner or a Heat Exchanger. A recipe that needs no heat brews cold at _half speed_."),
        ("When it is fed",
         "Two _4 bucket_ input tanks, 4 item slots and one _4 bucket_ output tank. Click with a recipe item to add it, with an empty hand to take things out; pipes and funnels work from any side but the top."),
        ("When the output is full", "It _stalls_ until there is room: pipe the brew away from any side but the top."))
    tip("compressed_brewing_kettle",
        "A reinforced _Brewing Kettle_ that brews _4 times as fast_, with _4 times_ the tanks.",
        ("When powered from the top", "Takes _8x_ the stress of a Brewing Kettle (64 SU per RPM). Heat from below works as for the Kettle."),
        ("When it is fed", "Two _16 bucket_ input tanks, a _16 bucket_ output tank, 4 input slots and 8 output slots."))
    tip("parallel_brewing_kettle",
        "A row of _three_ Brewing Kettles. Place it and the two side kettles appear.",
        ("When powered from the top",
         "One shaft turns all three kettles (_24 SU per RPM_, three Kettles' worth). Each kettle has its own tanks and slots and is heated by its own burner."),
        ("When brews run side by side",
         "Every kettle picks its own recipe, so three different brews (or three of the same) are made at once at the speed of a single Kettle."))
    tip("routed_brewing_kettle",
        "A Parallel Brewing Kettle whose three cauldrons take _packages by address_.",
        ("When a cauldron has a route (click it with a Wrench)",
         "A package the cauldron's address filter accepts can be inserted. The kettle unpacks recipe items into its input slots and anything else into the output buffer."),
        ("When the package is empty and every brew is done",
         "The kettle packs its output items into new packages, addressed by the route's _output address_ and marked done, so the same machine does not open them again."))
    tip("juice_press",
        "Presses _fruit, berries, vegetables, cane, eggs and chorus_ into juices and syrups, with a small chance of a byproduct.",
        ("When powered from below",
         "Presses what funnels, chutes, belts or arms put in (4 SU per RPM), faster the faster it turns. The juice collects in a _4 bucket_ tank."),
        ("When its tank is full", "It _stalls_ until there is room: pipe the juice away from any side but the bottom."))
    tip("compressed_juice_press",
        "A _Juice Press_ that works _twice as fast_, up to _16 presses_ per cycle, with a _32 bucket_ tank and _18_ output slots.",
        ("When powered from below", "Takes _8x_ the stress of a Juice Press."))
    tip("carbonator",
        "Dissolves _Carbon Dioxide_ into a liquid under pressure: Soda Pop, Sparkling Water and Mineral Water.",
        ("When powered from the top",
         "Runs at _16 RPM_ or more (8 SU per RPM). It needs no heat. Pipe the liquid and the gas in from any side but the top."),
        ("When it is fed",
         "Two _4 bucket_ input tanks, one item slot (the salt of Mineral Water) and a _4 bucket_ output tank. A brew takes 10 seconds at 64 RPM."),
        ("When its output is full", "It _stalls_ until there is room."))

    # Goggles lines and the Display Source (the Kettle's and the Carbonator's).
    L["createevenmorerecipes.brewing.heat"] = "Heat: %s"
    L["createevenmorerecipes.brewing.too_slow"] = "Too slow (<%s RPM)"
    L["createevenmorerecipes.brewing.running"] = "Brewing %s%%"
    L["createevenmorerecipes.brewing.stalled"] = "Stalled: output full"
    L["createevenmorerecipes.brewing.cold_brew"] = "Cold brew: half speed"
    ds = "createevenmorerecipes.display_source.brewing_kettle"
    L[ds] = "Brewing Kettle"
    L[ds + ".mode"] = "Show"
    L[ds + ".mode.all"] = "Status, heat and tanks"
    L[ds + ".mode.status"] = "Status only"
    L[ds + ".mode.fluids"] = "Tanks only"
    L[ds + ".running"] = "Brewing %s%%"
    L[ds + ".stalled"] = "Stalled: output full"
    L[ds + ".too_slow"] = "Too slow (<%s RPM)"
    L[ds + ".needs_heat"] = "Needs more heat"
    L[ds + ".idle"] = "Idle"
    L[ds + ".heat"] = "Heat: %s"
    L[ds + ".input"] = "In:"
    L[ds + ".output"] = "Out:"

    # JEI
    L["createevenmorerecipes.recipe.brewing"] = "Brewing"
    L["createevenmorerecipes.recipe.juicing"] = "Juicing"
    L["createevenmorerecipes.recipe.carbonating"] = "Carbonating"
    L["createevenmorerecipes.jei.brewing.cold_brew"] = "Cold brew (no burner)"
    info = "createevenmorerecipes.info.fluids2."
    L[info + "brewing_kettle"] = ("The Brewing Kettle brews items and up to 2 fluids into a fluid on a heated burner: Wort, "
                                  "Sugar Syrup, Soda Syrup and Broth. Recipes without a heat requirement (from other "
                                  "stages) run cold at half speed. Needs 16 RPM, 8 SU per RPM.")
    L[info + "compressed_brewing_kettle"] = ("A Brewing Kettle that brews 4 times as fast with 16 bucket tanks and 8 output "
                                             "slots. 64 SU per RPM.")
    L[info + "parallel_brewing_kettle"] = "Three Brewing Kettles in a row on one shaft (24 SU per RPM), each with its own burner."
    L[info + "routed_brewing_kettle"] = "A Parallel Brewing Kettle whose three kettles take packages by address."
    L[info + "juice_press"] = ("Presses 4 apples (400 mB), 6 sweet berries, 4 glow berries, melon slices, carrots, eggs, "
                               "sugar cane, beetroot, potatoes or wheat, or 1 chorus fruit, into a fluid. About 10%% "
                               "of the plant juices leave bone meal (cane: wood pulp).")
    L[info + "compressed_juice_press"] = "A Juice Press with twice the speed, 16 presses per cycle, a 32 bucket tank and 18 output slots."
    L[info + "carbonator"] = ("Soda Syrup 250 + Carbon Dioxide 500 gives 750 Soda Pop; Water 1000 + Carbon Dioxide 500 gives "
                              "1000 Sparkling Water; 500 Sparkling Water + 1 Salt gives 500 Mineral Water. 10 s at 64 RPM.")
    return L


def lang():
    data = json.loads(LANG.read_text(encoding="utf-8"))
    for k, v in lang_entries().items():
        data.setdefault(k, v)
    write_json(LANG, data)


def main():
    textures()
    models()
    blockstates()
    crafting()
    machine_recipes()
    tags()
    lang()
    print("Brewery X1a: %d machines, %d brewing, %d juicing, %d carbonating recipes"
          % (len(BLOCKS), len(BREWING), len(JUICING), len(CARBONATING)))


if __name__ == "__main__":
    main()

#!/usr/bin/env python3
"""Generates the Hardware update's optional part recipes (the hand alternatives, the cheaper Mechanism routes and the
Offcut -> part recipes). Stdlib only; imports `tools/fabrication/part_costs.py`.

Usage (repo root):   python3 tools/hardware/gen_hardware_recipes.py

Owns (never hand-edit; a run rewrites them and deletes stale files, so `git status` stays clean):
  recipe/crafting/hardware/alt/          ~80 crafting alternatives for Create and vanilla blocks (1.35x - 1.5x)
  recipe/sequenced_assembly/hardware/    cheaper alternative Mechanism routes (same transitional item as the original)
  recipe/fabricating/hardware/           cheaper alternative Mechanism Fabricator recipes
  recipe/hammering/hardware/             Offcut -> part Trip Hammer recipes, and the Brittle Cast Iron recipes (Cast Iron
                                         ingot / plate -> Cast Iron Offcuts, strictly lossy)
  and any other recipe/<type>/hardware/ dir (everything in it), EXCEPT recipe/crafting/hardware/*.json, which other
  stages hand-write (Coil Winder, bearing kits, gearsets, spring loaders, nail guns, storage blocks).

Run order of the whole Hardware recipe set (the hardware recipes are routes for the cost model, so the others read them):
  python3 tools/hardware/gen_hardware_recipes.py
  python3 tools/fabrication/gen_fabrication_recipes.py
  python3 tools/gen_salvage_recipes.py
  python3 tools/fabrication/gen_fabrication_recipes.py
(this script itself runs the last three, in that order, after writing, and exits 1 if one fails).

Rules checked here (exit 1 on a violation):
  * ALTERNATIVES: every alternative yields RATIO_MIN..RATIO_MAX (1.35 .. 1.5) of the normal recipe, measured the cost
    model's way: (outputs x the item's baseline) / (the inputs at raw cost, parts at their own raw cost). An item whose
    baseline has fewer than 3 metal nuggets (wood items, Andesite items) is measured on its wooden ingredients instead
    (planks 1, slab / stick 0.5, log 4, bamboo 1), the parts being the price. An alternative must stay strictly below the
    ratio of every Fabrication route that makes the same item.
  * MECHANISM ROUTES: fewer loops OR a higher success chance than the original, the same transitional item, the same
    failure returns (so a failed run never gives back more than before), and every deployed input costs no more than the
    original's (precision mechanism: exempt, see the guide). Fabricator alternatives are faster, use no more fluid and
    cost no more metal (precision exempt).
  * OFFCUT RECIPES: the Offcuts put in are worth at least the parts that come out (no metal gain).
  * BRITTLE CAST IRON: the Trip Hammer turns a Cast Iron ingot / plate into Cast Iron Offcuts, and the Offcuts that come
    out are worth strictly less than what went in.
"""

import json
import re
import subprocess
import sys
from fractions import Fraction as F
from pathlib import Path

ROOT = Path(__file__).resolve().parent.parent.parent
sys.path.insert(0, str(ROOT / "tools" / "fabrication"))
import part_costs as pc  # noqa: E402

RC = ROOT / "src/main/resources/data/createevenmorerecipes/recipe"
MOD = "createevenmorerecipes"
RATIO_MIN, RATIO_MAX = F(135, 100), F(3, 2)

# ---- ids ----------------------------------------------------------------------------------------------------------------
NAILS, RIVET, BOLT = MOD + ":iron_nails", MOD + ":bronze_rivets", MOD + ":steel_bolts"
IROD, SROD = MOD + ":iron_rod", MOD + ":steel_rod"
CWIRE, GWIRE, SWIRE = MOD + ":copper_wire", MOD + ":gold_wire", MOD + ":steel_wire"
RWIRE = MOD + ":red_alloy_wire"
ISPRING, SSPRING = MOD + ":iron_spring", MOD + ":steel_spring"
BRASS_GEAR = MOD + ":brass_gear"
BUSHING, BEARING = MOD + ":bronze_bushing", MOD + ":steel_ball_bearing"
TUBE, CASING_A, CASING_B, CASING_C = "create:electron_tube", "create:andesite_casing", "create:brass_casing", "create:copper_casing"
PIPE, COG, SHAFT, RAILCASE = "create:fluid_pipe", "create:cogwheel", "create:shaft", "create:railway_casing"
PLANKS, SLABS, STICK, RODW = "#minecraft:planks", "#minecraft:wooden_slabs", "minecraft:stick", "#c:rods/wooden"
REDSTONE = "#c:dusts/redstone"

#: Items that carry no metal in this cost model and no wood we count (typos in an ingredient id raise below).
NEUTRAL = {
    "minecraft:redstone", "minecraft:cobblestone", "minecraft:glass", "minecraft:quartz", "minecraft:book",
    "minecraft:string", "minecraft:paper", "minecraft:crafting_table", "create:polished_rose_quartz", "create:cardboard_block",
    "minecraft:dried_kelp", "minecraft:dried_kelp_block", "minecraft:leather", "minecraft:torch",
    "#c:barrels/wooden", "#c:plates/obsidian", "#c:stones", "#c:player_workstations/crafting_tables",
    "#minecraft:wool", "#minecraft:wooden_pressure_plates", "#create:sleepers", "#c:dusts/redstone", "minecraft:redstone_torch",
}
#: Items the cost model has no entry for: priced here from their own Create recipes (nuggets).
EXTRA = {
    "create:depot": pc.BASE["create:andesite_alloy"] + pc.raw_cost(CASING_A).metal(),
    "minecraft:lightning_rod": None,  # filled below from the cost model
}
EXTRA["minecraft:lightning_rod"] = pc.raw_cost("minecraft:lightning_rod").metal()
EXTRA["create:transmitter"] = pc.m(copper=27) + EXTRA["minecraft:lightning_rod"]
# Redstone Synthesis R8: the signal blocks the Red Alloy alternatives start from, priced from their own recipes.
EXTRA["create:redstone_link"] = (EXTRA["create:transmitter"] + pc.raw_cost(CASING_A).metal()) * F(1, 2)
EXTRA["create:package_filter"] = pc.m(zinc=2)  # 2 zinc nuggets + wool
EXTRA["createevenmorerecipes:logistics_node"] = (pc.raw_cost(TUBE).metal() * 2 + pc.BASE["create:brass_sheet"]
                                                 + EXTRA["create:package_filter"] + pc.raw_cost(MOD + ":copper_wire").metal())
WOOD = {"minecraft:stick": F(1, 2), "#c:rods/wooden": F(1, 2), "#minecraft:planks": F(1), "#minecraft:wooden_slabs": F(1, 2),
        "minecraft:bamboo": F(1), "createevenmorerecipes:treated_planks": F(1)}


def wood_weight(ing):
    if ing in WOOD:
        return WOOD[ing]
    if ing.endswith("_planks"):
        return F(1)
    return F(0)


def metal_cost(ing):
    """Metal vector of ONE `ing` (an item id or '#tag') at raw cost: parts at their own raw (baseline) cost."""
    if ing in EXTRA:
        return EXTRA[ing]
    if ing.startswith("#"):
        c = pc.tag_cost(ing[1:])
        if c is not None:
            return c
        it = pc.tag_item(ing[1:])
        if it:
            return pc.raw_cost(it).metal()
        if ing in NEUTRAL or ing in WOOD:
            return pc.ZERO
        raise KeyError("hardware: unknown tag %r" % ing)
    if ing in pc.BASE:
        return pc.BASE[ing]
    if ing in pc.CRAFT or ing in pc._load_json_routes():
        return pc.raw_cost(ing).metal()
    if ing in NEUTRAL or ing in WOOD or wood_weight(ing) > 0:
        return pc.ZERO
    raise KeyError("hardware: unknown ingredient %r (add it to NEUTRAL, EXTRA or the cost model)" % ing)


def total(ings, fn):
    return sum((fn(i) * n for i, n in ings.items()), pc.ZERO if fn is metal_cost else F(0))


# ---- recipe JSON ----------------------------------------------------------------------------------------------------
def ing_json(ing):
    return {"tag": ing[1:]} if ing.startswith("#") else {"item": ing}


def dump(path, data):
    path.parent.mkdir(parents=True, exist_ok=True)
    path.write_text(json.dumps(data, indent=2) + "\n")


class Alt:
    def __init__(self, group, name, out, n, ings, orig, orig_n, measure=None, shaped=None):
        self.group, self.name, self.out, self.n = group, name, out, n
        self.ings, self.orig, self.orig_n, self.shaped = ings, orig, orig_n, shaped
        self.measure = measure

    def json(self):
        res = {"count": self.n, "id": self.out}
        if self.shaped:
            pattern, key = self.shaped
            return {"type": "minecraft:crafting_shaped", "category": "misc", "pattern": pattern,
                    "key": {c: ing_json(i) for c, i in key.items()}, "result": res}
        ingredients = []
        for i, c in self.ings.items():
            ingredients += [ing_json(i)] * c
        return {"type": "minecraft:crafting_shapeless", "category": "misc", "ingredients": ingredients, "result": res}

    def ratio(self):
        orig_metal = total(self.orig, metal_cost).total()
        mode = self.measure or ("metal" if orig_metal >= 3 else "wood")
        self.mode = mode
        if mode == "metal":
            o = orig_metal / self.orig_n
            a = total(self.ings, metal_cost).total() / self.n
        else:
            o = total(self.orig, wood_weight) / self.orig_n
            a = total(self.ings, wood_weight) / self.n
        if a == 0 or o == 0:
            raise ValueError("%s: nothing to measure (%s)" % (self.name, mode))
        return o / a


ALTS = []


def shaped(group, name, out, n, rows, key, orig, orig_n, measure=None):
    ings = {}
    for row in rows:
        for ch in row:
            if ch != " ":
                ings[key[ch]] = ings.get(key[ch], 0) + 1
    ALTS.append(Alt(group, name, out, n, ings, orig, orig_n, measure, (rows, key)))


def shapeless(group, name, out, n, ings, orig, orig_n, measure=None):
    assert sum(ings.values()) <= 9, name
    ALTS.append(Alt(group, name, out, n, ings, orig, orig_n, measure))


# ---- 1. nailed woodwork (Iron Nails) --------------------------------------------------------------------------------------
G_WOOD = "Nailed woodwork (Iron Nails)"
shaped(G_WOOD, "chest", "minecraft:chest", 1, ["PPP", "N N", "PSP"], {"P": PLANKS, "N": NAILS, "S": SLABS},
       {PLANKS: 8}, 1)
shaped(G_WOOD, "barrel", "minecraft:barrel", 1, ["PSP", "N N", "PSP"], {"P": PLANKS, "S": SLABS, "N": NAILS},
       {PLANKS: 6, SLABS: 2}, 1)
shaped(G_WOOD, "ladder", "minecraft:ladder", 3, ["S S", "SNS", " S "], {"S": STICK, "N": NAILS}, {STICK: 7}, 3)
shaped(G_WOOD, "scaffolding", "minecraft:scaffolding", 6, ["I~I", "N N", "I I"],
       {"I": "minecraft:bamboo", "~": "minecraft:string", "N": NAILS},
       {"minecraft:bamboo": 6, "minecraft:string": 1}, 6)
shaped(G_WOOD, "bookshelf", "minecraft:bookshelf", 1, ["PNP", "BBB", "PNP"],
       {"P": PLANKS, "N": NAILS, "B": "minecraft:book"}, {PLANKS: 6, "minecraft:book": 3}, 1)
shaped(G_WOOD, "crafting_table", "minecraft:crafting_table", 2, ["PPN", "PPN", "PS "],
       {"P": PLANKS, "N": NAILS, "S": SLABS}, {PLANKS: 4}, 1)
shaped(G_WOOD, "composter", "minecraft:composter", 1, ["S S", "SNS", "N S"], {"S": SLABS, "N": NAILS},
       {SLABS: 7}, 1)
for wood in ("oak", "spruce", "birch", "jungle", "acacia", "dark_oak", "mangrove", "cherry", "bamboo", "crimson", "warped"):
    p = "minecraft:%s_planks" % wood
    shaped(G_WOOD, wood + "_door", "minecraft:%s_door" % wood, 5, ["PPP", "PNP", "PNP"], {"P": p, "N": NAILS},
           {p: 6}, 3)
    shaped(G_WOOD, wood + "_trapdoor", "minecraft:%s_trapdoor" % wood, 4, ["PPP", "PNP", "PPP"], {"P": p, "N": NAILS},
           {p: 6}, 2)
    shaped(G_WOOD, wood + "_sign", "minecraft:%s_sign" % wood, 3, ["PPN", "PPN", " S "],
           {"P": p, "N": NAILS, "S": STICK}, {p: 6, STICK: 1}, 3)
TP, TREATED_PLANKS = "createevenmorerecipes:treated_planks", "createevenmorerecipes:treated_planks"
shaped(G_WOOD, "treated_fence", MOD + ":treated_fence", 4, ["PNP", "SNS", "P S"], {"P": TP, "N": NAILS, "S": RODW},
       {TP: 4, RODW: 2}, 3)
shaped(G_WOOD, "treated_fence_gate", MOD + ":treated_fence_gate", 2, ["SPS", "SPS", "SPN"],
       {"P": TP, "N": NAILS, "S": RODW}, {TP: 2, RODW: 4}, 1)
shapeless(G_WOOD, "treated_slab", MOD + ":treated_slab", 9, {TP: 3, NAILS: 1}, {TP: 3}, 6)

# ---- 2. railway (Iron Nails as spikes, Iron Rods) --------------------------------------------------------------------------
G_RAIL = "Railway (spikes, rods, Bronze Rivets)"
shapeless(G_RAIL, "track", "create:track", 5, {"#create:sleepers": 5, IROD: 1, NAILS: 3},
          {"#create:sleepers": 1, "minecraft:iron_nugget": 2}, 1, measure="metal")
shapeless(G_RAIL, "railway_casing", RAILCASE, 3, {CASING_B: 2, "#c:plates/obsidian": 3, RIVET: 1},
          {CASING_B: 1, "#c:plates/obsidian": 1}, 1)
shapeless(G_RAIL, "track_signal", "create:track_signal", 6, {RAILCASE: 1, TUBE: 1, NAILS: 1},
          {RAILCASE: 1, TUBE: 1}, 4)
shapeless(G_RAIL, "track_observer", "create:track_observer", 3,
          {RAILCASE: 1, "#minecraft:wooden_pressure_plates": 1, NAILS: 1},
          {RAILCASE: 1, "#minecraft:wooden_pressure_plates": 1}, 2)

# ---- 3. riveted pressure (Bronze Rivets) ---------------------------------------------------------------------------------
G_RIV = "Riveted pressure (Bronze Rivets)"
shapeless(G_RIV, "fluid_tank", "create:fluid_tank", 2, {"#c:plates/copper": 2, "#c:barrels/wooden": 2, RIVET: 5},
          {"#c:plates/copper": 2, "#c:barrels/wooden": 1}, 1)
shapeless(G_RIV, "mechanical_pump", "create:mechanical_pump", 3, {COG: 3, PIPE: 2, NAILS: 1}, {COG: 1, PIPE: 1}, 1)
shapeless(G_RIV, "fluid_valve", "create:fluid_valve", 3, {"#c:plates/iron": 2, PIPE: 2, RIVET: 1},
          {"#c:plates/iron": 1, PIPE: 1}, 1)
shapeless(G_RIV, "smart_fluid_pipe", "create:smart_fluid_pipe", 2,
          {"#c:plates/brass": 1, PIPE: 2, TUBE: 1, RIVET: 2}, {"#c:plates/brass": 1, PIPE: 1, TUBE: 1}, 1)
shapeless(G_RIV, "hose_pulley", "create:hose_pulley", 1,
          {CASING_C: 1, "minecraft:dried_kelp_block": 1, RIVET: 2, NAILS: 1},
          {CASING_C: 1, "minecraft:dried_kelp_block": 1, "#c:plates/copper": 1}, 1)
shapeless(G_RIV, "spout", "create:spout", 2, {CASING_C: 1, "minecraft:dried_kelp": 2, RIVET: 2, NAILS: 1},
          {CASING_C: 1, "minecraft:dried_kelp": 1}, 1)
shapeless(G_RIV, "item_drain", "create:item_drain", 2, {CASING_C: 1, "minecraft:iron_bars": 2, RIVET: 1},
          {CASING_C: 1, "minecraft:iron_bars": 1}, 1)

# ---- 4. wired logistics (Copper / Gold Wire) ---------------------------------------------------------------------------------
G_WIRE = "Wired logistics (Copper / Gold Wire)"
shaped(G_WIRE, "transmitter", "create:transmitter", 1, [" L ", "WWW", "WRW"],
       {"L": "minecraft:lightning_rod", "W": CWIRE, "R": REDSTONE},
       {"#c:plates/copper": 3, "minecraft:lightning_rod": 1, REDSTONE: 1}, 1)
shapeless(G_WIRE, "electron_tube", TUBE, 2,
          {"#c:plates/iron": 1, "create:polished_rose_quartz": 2, CWIRE: 1, NAILS: 2},
          {"#c:plates/iron": 1, "create:polished_rose_quartz": 1}, 1)
shapeless(G_WIRE, "packager", "create:packager", 1,
          {"#c:ingots/iron": 2, CWIRE: 3, "create:cardboard_block": 1, REDSTONE: 2},
          {"#c:ingots/iron": 4, "create:cardboard_block": 1, REDSTONE: 2}, 1)
shaped(G_WIRE, "redstone_contact", "create:redstone_contact", 3, [" S ", "CWC", "CNC"],
       {"S": "#c:plates/iron", "C": "minecraft:cobblestone", "W": REDSTONE, "N": NAILS},
       {"minecraft:cobblestone": 5, "#c:plates/iron": 1, REDSTONE: 1}, 2)
shaped(G_WIRE, "daylight_detector", "minecraft:daylight_detector", 1, ["GGG", "QQQ", "SWS"],
       {"G": "minecraft:glass", "Q": "minecraft:quartz", "S": SLABS, "W": CWIRE},
       {"minecraft:glass": 3, "minecraft:quartz": 3, SLABS: 3}, 1)
shapeless(G_WIRE, "steam_whistle", "create:steam_whistle", 2,
          {"#c:plates/gold": 1, "#c:ingots/copper": 1, CWIRE: 3}, {"#c:plates/gold": 1, "#c:ingots/copper": 1}, 1)
shapeless(G_WIRE, "brass_funnel", "create:brass_funnel", 3, {TUBE: 1, "#c:ingots/brass": 1, "minecraft:dried_kelp": 1, NAILS: 1},
          {TUBE: 1, "#c:ingots/brass": 1, "minecraft:dried_kelp": 1}, 2)
shapeless(G_WIRE, "brass_tunnel", "create:brass_tunnel", 3,
          {TUBE: 1, "#c:ingots/brass": 2, "minecraft:dried_kelp": 2, NAILS: 1},
          {TUBE: 1, "#c:ingots/brass": 2, "minecraft:dried_kelp": 2}, 2)
shapeless(G_WIRE, "sequenced_gearshift", "create:sequenced_gearshift", 1, {CASING_B: 1, COG: 1, RIVET: 2},
          {CASING_B: 1, COG: 1, TUBE: 1}, 1)

# ---- 4b. signal blocks (Red Alloy Wire, Redstone Synthesis R8) ---------------------------------------------------------------
G_RED = "Signal blocks (Red Alloy Wire)"
TRANSMITTER = "create:transmitter"
shapeless(G_RED, "redstone_link", "create:redstone_link", 3, {TRANSMITTER: 1, CASING_A: 1, RWIRE: 2},
          {TRANSMITTER: 1, CASING_A: 1}, 2)
shapeless(G_RED, "logistics_node", MOD + ":logistics_node", 2,
          {TUBE: 2, "#c:plates/brass": 2, "create:package_filter": 2, RWIRE: 2},
          {TUBE: 2, "#c:plates/brass": 1, "create:package_filter": 1, CWIRE: 1}, 1)
shapeless(G_RED, "logistics_filter", MOD + ":logistics_filter", 3,
          {MOD + ":logistics_node": 2, "minecraft:paper": 3, RWIRE: 4},
          {MOD + ":logistics_node": 1, "minecraft:paper": 1, CWIRE: 1}, 1)
# No Advanced Redstone Link route: the cost model does not price the Logistics Mechanism it needs.

# ---- 5. springs (Iron / Steel Springs) ---------------------------------------------------------------------------------------
G_SPR = "Springs (Iron / Steel Springs)"
shapeless(G_SPR, "weighted_ejector", "create:weighted_ejector", 2,
          {"#c:plates/gold": 1, GWIRE: 1, "create:depot": 2, COG: 2},
          {"#c:plates/gold": 1, "create:depot": 1, COG: 1}, 1)
shaped(G_SPR, "piston", "minecraft:piston", 1, ["TTT", "CXC", "NRN"],
       {"T": PLANKS, "C": "minecraft:cobblestone", "X": ISPRING, "N": NAILS, "R": "minecraft:redstone"},
       {PLANKS: 3, "minecraft:cobblestone": 4, "minecraft:iron_ingot": 1, "minecraft:redstone": 1}, 1)
shapeless(G_SPR, "clockwork_bearing", "create:clockwork_bearing", 2,
          {SLABS: 2, CASING_B: 1, TUBE: 1, ISPRING: 1, NAILS: 3}, {SLABS: 1, CASING_B: 1, TUBE: 1}, 1, measure="metal")

# ---- 6. bearings and bushings (Steel Ball Bearing / Bronze Bushing) --------------------------------------------------------
G_BEAR = "Bearings and bushings (Bronze Bushing / Steel Ball Bearing)"
shapeless(G_BEAR, "mechanical_bearing", "create:mechanical_bearing", 3, {SLABS: 2, CASING_A: 3, SHAFT: 3, BUSHING: 1},
          {SLABS: 1, CASING_A: 1, SHAFT: 1}, 1)
shapeless(G_BEAR, "windmill_bearing", "create:windmill_bearing", 3, {SLABS: 2, "#c:stones": 3, SHAFT: 3, BUSHING: 1},
          {SLABS: 1, "#c:stones": 1, SHAFT: 1}, 1)
shapeless(G_BEAR, "turntable", "create:turntable", 3, {SLABS: 2, SHAFT: 3, BUSHING: 1}, {SLABS: 1, SHAFT: 1}, 1)
shapeless(G_BEAR, "gantry_carriage", "create:gantry_carriage", 3, {SLABS: 2, CASING_A: 3, COG: 3, BUSHING: 1},
          {SLABS: 1, CASING_A: 1, COG: 1}, 1)
shapeless(G_BEAR, "mechanical_piston", "create:mechanical_piston", 3,
          {SLABS: 2, CASING_A: 3, "create:piston_extension_pole": 3, BUSHING: 1},
          {SLABS: 1, CASING_A: 1, "create:piston_extension_pole": 1}, 1)
shapeless(G_BEAR, "analog_lever", "create:analog_lever", 3, {RODW: 2, CASING_A: 3, BUSHING: 1},
          {RODW: 1, CASING_A: 1}, 1)
shapeless(G_BEAR, "mechanical_crafter", "create:mechanical_crafter", 4,
          {CASING_B: 1, "#c:player_workstations/crafting_tables": 1, BEARING: 1, RIVET: 2},
          {TUBE: 1, CASING_B: 1, "#c:player_workstations/crafting_tables": 1}, 3)

# ---- 7. rods and wire (Steel Wire) -------------------------------------------------------------------------------------------
G_ROD = "Rods and wire (Steel Wire)"
shapeless(G_ROD, "rope_pulley", "create:rope_pulley", 1, {CASING_A: 1, "#minecraft:wool": 1, SWIRE: 2, RIVET: 1},
          {CASING_A: 1, "#minecraft:wool": 1, "#c:plates/iron": 1}, 1)
shapeless(G_ROD, "elevator_pulley", "create:elevator_pulley", 1,
          {CASING_B: 1, "minecraft:dried_kelp_block": 1, SWIRE: 1, RIVET: 1},
          {CASING_B: 1, "minecraft:dried_kelp_block": 1, "#c:plates/iron": 1}, 1)

# ---- 8. Cast Iron hardware (Foundry F9a: Cast Iron Flange / Gear) ------------------------------------------------------------
CI_FLANGE, CI_GEAR = MOD + ":cast_iron_flange", MOD + ":cast_iron_gear"
G_CI = "Cast Iron hardware (Flange / Gear)"
shapeless(G_CI, "flanged_fluid_pipe", PIPE, 5, {"#c:plates/copper": 2, CI_FLANGE: 1}, {"#c:plates/copper": 2, "#c:ingots/copper": 1}, 4)
shapeless(G_CI, "flanged_mechanical_pump", "create:mechanical_pump", 4, {CI_FLANGE: 1, PIPE: 2, COG: 2}, {COG: 1, PIPE: 1}, 1)
shapeless(G_CI, "flanged_fluid_valve", "create:fluid_valve", 2, {CI_FLANGE: 1, PIPE: 1, "#c:plates/iron": 1},
          {"#c:plates/iron": 1, PIPE: 1}, 1)
shapeless(G_CI, "geared_chain_gearshift", "create:adjustable_chain_gearshift", 2, {CI_GEAR: 1, CASING_A: 1, REDSTONE: 1},
          {"create:encased_chain_drive": 1, TUBE: 1}, 1)


# ---- 2. mechanism routes -------------------------------------------------------------------------------------------------------
def deploy(t, ing):
    return {"type": "create:deploying", "ingredients": [{"item": t}, ing], "results": [{"id": t}]}


def fill(t, fluid, amount):
    return {"type": "create:filling", "ingredients": [{"item": t}, {"type": "neoforge:single", "fluid": fluid, "amount": amount}],
            "results": [{"id": t}]}


def press(t):
    return {"type": "create:pressing", "ingredients": [{"item": t}], "results": [{"id": t}]}


def item(i):
    return {"item": i}


def tag(t):
    return {"tag": t}


class Mech:
    def __init__(self, name, original, ingredient, loops, main_chance, sequence, transitional):
        self.name, self.original = name, original  # original: path of the original sequenced_assembly JSON (or a dict)
        self.ingredient, self.loops, self.main_chance = ingredient, loops, main_chance
        self.sequence, self.transitional = sequence, transitional

    def orig_data(self):
        if isinstance(self.original, dict):
            return self.original
        return json.loads((RC / self.original).read_text())

    def json(self):
        o = self.orig_data()
        # Failure returns are the original's minus ore-line inputs (Create's Precision Mechanism drops Crushed Raw
        # Gold): a route that deploys nuggets must never make an ore-line item (gen_sifter_recipes.py checks this).
        results = [dict(r) for r in o["results"] if not ORE_LINE.match(r["id"])]
        results[0] = dict(results[0], chance=self.main_chance)
        return {"type": "create:sequenced_assembly", "ingredient": self.ingredient, "loops": self.loops,
                "results": results, "sequence": self.sequence, "transitional_item": {"id": self.transitional}}


#: Ore-line inputs (crushed ore); never a failure return of a hardware route.
ORE_LINE = re.compile(r"^create:crushed_raw_")
#: Create's SequencedAssemblyRecipe codec default when a recipe has no "loops" key.
DEFAULT_LOOPS = 1


def junk(results):
    return [(r["id"], F(r.get("chance", 1)).limit_denominator(100)) for r in results[1:]]


def success(results):
    tot = sum(F(r.get("chance", 1)).limit_denominator(100) for r in results)
    return F(results[0].get("chance", 1)).limit_denominator(100) / tot


def step_cost(step):
    """Cheapest metal of what a step consumes (the transitional item and fluids are free)."""
    t = step["type"]
    if t != "create:deploying":
        return pc.ZERO
    ing = step["ingredients"][1]
    if "tag" in ing:
        c = pc.tag_cost(ing["tag"])
        if c is not None:
            return c
        it = pc.tag_item(ing["tag"])
        return pc.item_cost(it).metal() if it else pc.ZERO
    i = ing["item"]
    return EXTRA.get(i, pc.item_cost(i).metal()) if i in EXTRA or i in pc.CRAFT or i in pc.BASE or i in pc._load_json_routes() else pc.ZERO


def seq_cost(seq, loops):
    return sum((step_cost(s) for s in seq), pc.ZERO) * loops


PRECISION_ORIG = {
    "type": "create:sequenced_assembly", "ingredient": tag("c:plates/gold"), "loops": 5,
    "results": [{"chance": 120.0, "id": "create:precision_mechanism"}, {"chance": 8.0, "id": "create:golden_sheet"},
                {"chance": 8.0, "id": "create:andesite_alloy"}, {"chance": 5.0, "id": "create:cogwheel"},
                {"chance": 3.0, "id": "minecraft:gold_nugget"}, {"chance": 2.0, "id": "create:shaft"},
                {"chance": 2.0, "id": "create:crushed_raw_gold"}, {"id": "minecraft:iron_ingot"}, {"id": "minecraft:clock"}],
    "sequence": [deploy("create:incomplete_precision_mechanism", item(COG)),
                 deploy("create:incomplete_precision_mechanism", item("create:large_cogwheel")),
                 deploy("create:incomplete_precision_mechanism", tag("c:nuggets/iron"))],
    "transitional_item": {"id": "create:incomplete_precision_mechanism"}}

IP, IT, IL, IPAR, IK = (MOD + ":incomplete_%s_mechanism" % n for n in ("precision", "thermal", "logistics", "parallel", "kinetic"))
IP = "create:incomplete_precision_mechanism"
MECHS = [
    Mech("precision_mechanism", PRECISION_ORIG, tag("c:plates/gold"), 3, 140.0,
         [deploy(IP, item(BRASS_GEAR)), deploy(IP, item(ISPRING)), deploy(IP, tag("c:nuggets/iron"))], IP),
    Mech("thermal_mechanism", "sequenced_assembly/thermal_mechanism.json", item("create:precision_mechanism"), 2, 120.0,
         [deploy(IT, item(RIVET)), deploy(IT, item(BUSHING)), fill(IT, "minecraft:lava", 250), press(IT)], IT),
    Mech("logistics_mechanism", "sequenced_assembly/logistics_mechanism.json", item("create:precision_mechanism"), 2, 120.0,
         [deploy(IL, item(CWIRE)), deploy(IL, item(TUBE)), deploy(IL, tag("c:plates/gold")), press(IL), deploy(IL, item(CWIRE))], IL),
    Mech("parallel_mechanism", "sequenced_assembly/parallel_mechanism.json", item(MOD + ":logistics_mechanism"), 2, 120.0,
         [deploy(IPAR, item(GWIRE)), deploy(IPAR, item("create:polished_rose_quartz")), deploy(IPAR, item(GWIRE)),
          fill(IPAR, "minecraft:lava", 100), press(IPAR)], IPAR),
    Mech("kinetic_mechanism", "sequenced_assembly/kinetic_mechanism.json", item(MOD + ":parallel_mechanism"), 2, 120.0,
         [deploy(IK, item(BEARING)), deploy(IK, item(SSPRING)), fill(IK, MOD + ":gear_oil", 100), press(IK)], IK),
]
PRECISION_EXEMPT = {"precision_mechanism"}


def fabricating(ingredients, time, fluid=None):
    ings = []
    for i, c in ingredients:
        ings += [i] * c
    if fluid:
        ings.append({"type": "neoforge:single", "fluid": fluid[0], "amount": fluid[1]})
    return {"type": "createevenmorerecipes:fabricating", "ingredients": ings, "results": None, "processing_time": time}


#: FabricatingRecipe validation: at most 9 item ingredient entries (a repeated entry counts each time).
FABRICATOR_MAX_ITEMS = 9

FABS = {
    "precision_mechanism": ("create:precision_mechanism", [(tag("c:plates/gold"), 1), (item(BRASS_GEAR), 1), (item(ISPRING), 1),
                                                          (tag("c:nuggets/iron"), 2)], 70, None),
    "thermal_mechanism": (MOD + ":thermal_mechanism", [(item("create:precision_mechanism"), 1), (item(RIVET), 4), (item(BUSHING), 1)],
                          100, ("minecraft:lava", 250)),
    "logistics_mechanism": (MOD + ":logistics_mechanism", [(item("create:precision_mechanism"), 1), (item(TUBE), 2),
                                                           (tag("c:plates/gold"), 2), (item(CWIRE), 4)], 100, None),
    "parallel_mechanism": (MOD + ":parallel_mechanism", [(item(MOD + ":logistics_mechanism"), 1),
                                                         (item("create:polished_rose_quartz"), 2), (tag("createevenmorerecipes:gated/plates/steel"), 1),
                                                         (item(GWIRE), 4)], 140, ("minecraft:lava", 100)),
    "kinetic_mechanism": (MOD + ":kinetic_mechanism", [(item(MOD + ":parallel_mechanism"), 1), (item(BEARING), 2),
                                                       (item(SSPRING), 2), (item(MOD + ":blazesteel_rod"), 1)], 250,
                          (MOD + ":gear_oil", 100)),
}


def fab_cost(data):
    total_ = pc.ZERO
    fluid = 0
    for ing in data["ingredients"]:
        if "fluid" in ing:
            fluid += ing["amount"]
            continue
        if "tag" in ing:
            c = pc.tag_cost(ing["tag"])
            if c is None:
                it = pc.tag_item(ing["tag"])
                c = pc.item_cost(it).metal() if it else pc.ZERO
        else:
            c = EXTRA.get(ing["item"]) or pc.item_cost(ing["item"]).metal()
        total_ = total_ + c
    return total_.total(), fluid


# ---- 3. Offcut recipes --------------------------------------------------------------------------------------------------------------
OFFCUTS = [  # (file, offcut item, offcut count, part, part count, strikes)
    ("iron_nails", MOD + ":iron_offcuts", 3, NAILS, 4, 2),
    ("copper_wire", MOD + ":copper_offcuts", 9, CWIRE, 4, 3),
    ("gold_wire", MOD + ":gold_offcuts", 9, GWIRE, 4, 3),
    ("titanium_bolts", MOD + ":titanium_offcuts", 4, MOD + ":titanium_bolts", 2, 2),
]


#: Brittle Cast Iron: (file, tag, offcuts out, strikes). 1 ingot / plate = 9 nuggets; the Offcuts are 1 nugget each.
BRITTLE = [
    ("cast_iron_ingot_cracks", "createevenmorerecipes:gated/ingots/cast_iron", 6, 3),
    ("cast_iron_plate_cracks", "createevenmorerecipes:gated/plates/cast_iron", 6, 3),
]
CI_OFFCUTS = MOD + ":cast_iron_offcuts"


def brittle_json(tag_, k, time):
    return {"type": MOD + ":hammering", "ingredients": [{"tag": tag_}], "results": [{"id": CI_OFFCUTS, "count": k}],
            "processing_time": time}


def offcut_json(off, n, part, k, time):
    return {"type": MOD + ":hammering", "ingredients": [{"item": off}] * n, "results": [{"id": part, "count": k}],
            "processing_time": time}


# ---- main -------------------------------------------------------------------------------------------------------------------------
def main():
    errors, written = [], {}

    def put(rel, data):
        written[rel] = data

    # alternatives
    rows = []
    fab_routes = {}
    for d in pc.FAB_DIRS:
        base = RC / d
        for path in sorted(base.rglob("*.json")) if base.is_dir() else []:
            data = json.loads(path.read_text())
            for r_item, r_count, r_chance, _ in pc.recipe_results(data):
                fab_routes.setdefault(r_item, []).append((d, path.stem))
    for a in ALTS:
        try:
            ratio = a.ratio()
        except (KeyError, ValueError) as e:
            errors.append(str(e))
            continue
        if not RATIO_MIN <= ratio <= RATIO_MAX:
            errors.append("%s: ratio %.3f outside %.2f..%.2f" % (a.name, float(ratio), float(RATIO_MIN), float(RATIO_MAX)))
        for r in pc.raw_json_routes(a.out, set(pc.FAB_DIRS)):
            base = pc.baseline(a.out)
            use_metal = base.total() > 0
            fab = (base.total() / (r.total / r.out).total()) if use_metal and (r.total / r.out).total() > 0 else None
            if fab is not None and ratio >= fab:
                errors.append("%s: ratio %.3f is not below the Fabrication route %s (%.3f)" % (a.name, float(ratio), r.source, float(fab)))
        put("crafting/hardware/alt/%s.json" % a.name, a.json())
        rows.append((a.group, a.name, a.out, a.n, a.mode, ratio))

    # mechanism routes
    mrows = []
    for mech in MECHS:
        o, alt = mech.orig_data(), mech.json()
        if alt["transitional_item"] != o["transitional_item"]:
            errors.append("%s: transitional item differs" % mech.name)
        # Create picks the recipe at the FIRST step (the transitional item then remembers it): two recipes for one
        # ingredient that open with the same step make the original unreachable, so the first steps must differ.
        if alt["ingredient"] == o["ingredient"] and alt["sequence"][0]["ingredients"][1] == o["sequence"][0]["ingredients"][1] \
                and alt["sequence"][0]["type"] == o["sequence"][0]["type"]:
            errors.append("%s: opens with the same step as the original (Create would always pick one of them)" % mech.name)
        better = mech.loops < o.get("loops", DEFAULT_LOOPS) or success(alt["results"]) > success(o["results"])
        if not better:
            errors.append("%s: neither fewer loops nor a higher success chance" % mech.name)
        if junk(alt["results"]) != [j for j in junk(o["results"]) if not ORE_LINE.match(j[0])]:
            errors.append("%s: the failure returns differ" % mech.name)
        c_alt, c_orig = seq_cost(alt["sequence"], mech.loops), seq_cost(o["sequence"], o.get("loops", DEFAULT_LOOPS))
        if mech.name not in PRECISION_EXEMPT and c_alt.total() > c_orig.total():
            errors.append("%s: deployed inputs cost %s > the original's %s" % (mech.name, pc._fmt(c_alt.total()), pc._fmt(c_orig.total())))
        tot_w = sum(F(r.get("chance", 1)).limit_denominator(100) for r in alt["results"])
        ret = sum((pc.result_value(i, 1, w / tot_w) for i, w in junk(alt["results"])), pc.ZERO).total()
        if ret >= c_alt.total():
            errors.append("%s: a failed run returns %s nuggets, the deployed inputs are worth %s" % (mech.name, pc._fmt(ret), pc._fmt(c_alt.total())))
        put("sequenced_assembly/hardware/%s.json" % mech.name, alt)
        mrows.append((mech.name, "assembly", "%d loops (orig %d)" % (mech.loops, o.get("loops", DEFAULT_LOOPS)),
                      "%.1f%% (orig %.1f%%)" % (100 * float(success(alt["results"])), 100 * float(success(o["results"]))),
                      pc._fmt(c_alt.total()), pc._fmt(c_orig.total())))
    for name, (out, ings, time, fluid) in FABS.items():
        data = fabricating(ings, time, fluid)
        data["results"] = [{"id": out}]
        o = json.loads((RC / "fabricating" / (name + ".json")).read_text())
        n_items = sum(1 for i in data["ingredients"] if "fluid" not in i)
        if n_items > FABRICATOR_MAX_ITEMS:
            errors.append("%s fabricating: %d item inputs, the Fabricator takes %d" % (name, n_items, FABRICATOR_MAX_ITEMS))
        c_alt, f_alt = fab_cost(data)
        c_orig, f_orig = fab_cost(o)
        if time >= o["processing_time"]:
            errors.append("%s fabricating: not faster" % name)
        if f_alt > f_orig:
            errors.append("%s fabricating: more fluid" % name)
        if name not in PRECISION_EXEMPT and c_alt > c_orig:
            errors.append("%s fabricating: inputs cost %s > %s" % (name, pc._fmt(c_alt), pc._fmt(c_orig)))
        put("fabricating/hardware/%s.json" % name, data)
        mrows.append((name, "fabricator", "%d ticks (orig %d)" % (time, o["processing_time"]), "-", pc._fmt(c_alt), pc._fmt(c_orig)))

    # offcut recipes
    orows = []
    for fname, off, n, part, k, time in OFFCUTS:
        put_val = pc.BASE[off] * n
        out_val = pc.baseline(part) * k
        if out_val.total() > put_val.total():
            errors.append("%s: gains metal (%s in, %s out)" % (fname, pc._fmt(put_val.total()), pc._fmt(out_val.total())))
        put("hammering/hardware/%s_from_offcuts.json" % fname, offcut_json(off, n, part, k, time))
        orows.append((off.split(":")[1], n, part.split(":")[1], k, pc._fmt(put_val.total()), pc._fmt(out_val.total())))

    # brittle cast iron
    for fname, tag_, k, time in BRITTLE:
        put_val = pc.tag_cost(tag_)
        out_val = pc.BASE[CI_OFFCUTS] * k
        if out_val.total() >= put_val.total():
            errors.append("%s: not lossy (%s in, %s out)" % (fname, pc._fmt(put_val.total()), pc._fmt(out_val.total())))
        put("hammering/hardware/%s.json" % fname, brittle_json(tag_, k, time))
        orows.append((tag_, 1, "cast_iron_offcuts", k, pc._fmt(put_val.total()), pc._fmt(out_val.total())))

    # print
    print("Alternatives: %d recipes" % len(rows))
    for g in dict.fromkeys(r[0] for r in rows):
        sel = [r for r in rows if r[0] == g]
        print("  %s (%d)" % (g, len(sel)))
        for _, name, out, n, mode, ratio in sel:
            print("    %-26s %2d x %-42s %-5s %.3f" % (name, n, out, mode, float(ratio)))
    print("Mechanism routes")
    for r in mrows:
        print("  %-22s %-10s %-22s %-24s inputs %s (orig %s)" % r)
    print("Offcut recipes")
    for r in orows:
        print("  %d x %s -> %d x %s  (in %s, out %s nuggets)" % (r[1], r[0], r[3], r[2], r[4], r[5]))
    if errors:
        print("\nERRORS:\n  " + "\n  ".join(errors))
        sys.exit(1)

    # write + delete stale
    owned = {}
    for d in RC.glob("*/hardware"):
        if d.parent.name == "crafting":
            continue
        owned[d] = True
    owned[RC / "crafting/hardware/alt"] = True
    for rel in written:
        owned[(RC / rel).parent] = True
    keep = {RC / rel for rel in written}
    for d in owned:
        if d.is_dir():
            for f in d.rglob("*.json"):
                if f not in keep:
                    f.unlink()
    for rel, data in written.items():
        dump(RC / rel, data)
    for d in sorted(owned, key=lambda p: -len(p.parts)):
        if d.is_dir() and not any(d.iterdir()):
            d.rmdir()
    print("wrote %d files" % len(written))

    if "--no-chain" in sys.argv:
        return
    for script in ("tools/fabrication/gen_fabrication_recipes.py", "tools/gen_salvage_recipes.py",
                   "tools/fabrication/gen_fabrication_recipes.py"):
        print("== " + script)
        r = subprocess.run([sys.executable, str(ROOT / script)], cwd=str(ROOT), capture_output=True, text=True)
        tail = "\n".join(r.stdout.strip().splitlines()[-3:])
        print(tail)
        if r.returncode != 0:
            print(r.stderr[-2000:])
            sys.exit(1)


if __name__ == "__main__":
    main()

#!/usr/bin/env python3
"""Cost model of the Fabrication update: the metal cost of every part, per metal, in NUGGETS.

Stdlib only; import it from other scripts in tools/ (`sys.path.insert(0, ".../tools/fabrication")`, `import part_costs`).
Run it directly for a table of every part:   python3 tools/fabrication/part_costs.py

Units (per metal, a vector keyed by METALS):
  nugget = 1, ingot = sheet = 9, block (and sheet block) = 81, molten fluid 10 mB = 1 nugget (90 mB = 1 ingot),
  Andesite Alloy = 1 iron nugget (Create's mixing recipe), Brass Ingot = 4.5 copper + 4.5 zinc nuggets (Create mixes
  1 copper + 1 zinc ingot into 2 brass ingots, so the `brass` slot of the vector stays 0 and is kept only as a metal
  of its own for later use).
  Bronze, Steel and Blazesteel are metals of their own (an ingot is 9 of that metal), because this mod's routes to
  them are long (smelting chains, coke, Ultra heat) and no recycler may turn them back into iron.
  A Netherite Ingot is 9 netherite + 36 gold (4 scrap + 4 gold ingots); a Netherite Scrap is 2.25 netherite.
  Non-metal ingredients (planks, sticks, kelp, redstone, chests, ...) are kept under keys `~<item id>` so the
  generator can scale them and compare parts with no metal at all; they are ignored by every metal check.

Where the numbers come from (re-check after a Create or Minecraft update):
  vanilla recipes   the Minecraft client jar (data/minecraft/recipe)
  Create recipes    create-1.21.1-6.0.11-346.jar (data/create/recipe: crafting, cutting, stonecutting,
                    item_application, mixing, sequenced_assembly/track)
  this mod          src/main/resources/data/createevenmorerecipes/recipe
`CRAFT` below is the hand-written table of crafting-style routes (crafting, cutting, stonecutting, item application,
mechanical crafting, encasing). Hammering and the four Fabrication recipe types are READ from the JSON, so a recipe the
generator writes lowers a part's cheapest cost automatically (`cheapest`), which is what the recyclers are checked
against (`gen_fabrication_recipes.py`, `gen_salvage_recipes.py`).

Cheapest route = fewest total metal nuggets per item over every route (crafting, cutting, hammering, Fabrication),
offcuts and any other metal results subtracted (expected value, `chance` applied). It is what the loop checks use.
`baseline` is the reference the yield ladder (1.5x / 2x / 2.25x / 2.5x) is measured against, ONE rule for every machine:
the item's CRAFTING recipe (crafting table, stonecutting, item application, ...; never Create's saw, Mechanical Crafting
bulk recipes or a Fabrication route), with every input priced at ITS OWN raw crafting cost, recursively. Only an item with
no crafting recipe (this mod's rods, gears, nails, rivets, wire, and the Hardware parts: copper/gold wire, springs, bushing, ball bearing,
bolts, brass gear) takes the Trip Hammer's `hammering` recipe as baseline.
Hardware alternatives (hand recipes under `recipe/crafting/hardware/alt/` and any `recipe/<type>/hardware/` hammering
recipe, written by tools/hardware/gen_hardware_recipes.py) are routes for `cheapest` only, never a baseline.
`raw_cost` is that price; a Fabrication recipe's inputs are priced the same way (`raw_json_routes`), so a recipe's ratio is
(its parts x the part's baseline) / (its inputs at raw crafting cost). Machines chained by hand compound by design.
"""

import json
import re
from collections import namedtuple
from fractions import Fraction
from pathlib import Path

ROOT = Path(__file__).resolve().parent.parent.parent
MODID = "createevenmorerecipes"
RECIPES = ROOT / "src/main/resources/data/createevenmorerecipes/recipe"

METALS = ("iron", "gold", "copper", "zinc", "brass", "bronze", "steel", "titanium", "blazesteel", "netherite")
FAB_DIRS = ("stamping", "extruding", "sand_casting", "hobbing", "die_casting", "coiling")
#: Recipe types (dirs) a part can be made by besides crafting, read from JSON.
ROUTE_DIRS = ("hammering",) + FAB_DIRS
#: Hand "hardware" alternatives (tools/hardware/gen_hardware_recipes.py): a recipe file under a dir named `hardware` of a
#: ROUTE_DIRS type (the Offcut -> part Trip Hammer recipes) and the crafting alternatives in `crafting/hardware/alt`.
#: They are real routes (`cheapest`, the loop checks and the Salvager see them) but NEVER a baseline: `baseline` /
#: `raw_cost` / `raw_json_routes` ignore them, so the yield ladder stays measured against the plain crafting recipe.
HARDWARE_ALT_CRAFTING = "crafting/hardware/alt"

F = Fraction


class V(dict):
    """A cost vector: metal (or `~item`) -> Fraction. Missing keys are 0."""

    def __add__(self, other):
        out = V(self)
        for k, x in other.items():
            out[k] = out.get(k, F(0)) + x
        return out

    def __sub__(self, other):
        return self + other * -1

    def __mul__(self, n):
        n = F(n).limit_denominator(100000)
        return V({k: x * n for k, x in self.items() if x * n != 0})

    __rmul__ = __mul__

    def __truediv__(self, n):
        return self * (1 / F(n).limit_denominator(100000))

    def metal(self):
        """Only the metals."""
        return V({k: x for k, x in self.items() if k in METALS})

    def misc(self):
        return V({k: x for k, x in self.items() if k not in METALS})

    def total(self):
        """Total metal nuggets (all metals count the same)."""
        return sum((x for k, x in self.items() if k in METALS), F(0))

    def misc_total(self):
        return sum((x for k, x in self.items() if k not in METALS), F(0))

    def __repr__(self):
        return "{" + ", ".join("%s: %s" % (k, _fmt(x)) for k, x in sorted(self.items())) + "}"


def _fmt(x):
    x = F(x)
    return str(x.numerator) if x.denominator == 1 else "%.4g" % float(x)


def m(**kw):
    """m(iron=9) -> V."""
    for k in kw:
        assert k in METALS, k
    return V({k: F(x).limit_denominator(100000) for k, x in kw.items() if x})


ZERO = V()
IRON_N, GOLD_N, COPPER_N, ZINC_N = m(iron=1), m(gold=1), m(copper=1), m(zinc=1)
BRASS_N = m(copper=F(1, 2), zinc=F(1, 2))
BRONZE_N, STEEL_N, TITANIUM_N, BLAZE_N = m(bronze=1), m(steel=1), m(titanium=1), m(blazesteel=1)
NETHERITE_N = m(netherite=1)

#: item id -> vector, for items that ARE metal (not parts): nuggets, ingots, sheets, blocks, scrap, offcuts, the
#: Andesite Alloy. Anything that can be returned by a recycler as "metal" must be here.
BASE = {}


def _metal(name, nugget, ids):
    """ids: {suffix-or-id: nuggets}; strings are full ids."""
    for item, n in ids.items():
        BASE[item] = nugget * n


_metal("iron", IRON_N, {"minecraft:iron_nugget": 1, "minecraft:iron_ingot": 9, "create:iron_sheet": 9,
                        "minecraft:iron_block": 81, "createevenmorerecipes:iron_sheet_block": 81,
                        "createevenmorerecipes:iron_offcuts": 1, "create:andesite_alloy": 1,
                        "create:andesite_alloy_block": 9,
                        # Cast Iron (Foundry update) is priced as iron, nugget for nugget: the Blast Furnace makes it only
                        # from iron ingots (1 ingot -> 1 cast iron ingot) and the coke and flux it also burns carry no
                        # metal in this model, so nothing here may turn Cast Iron into more iron than went in.
                        "createevenmorerecipes:cast_iron_nugget": 1, "createevenmorerecipes:cast_iron_ingot": 9,
                        "createevenmorerecipes:cast_iron_sheet": 9, "createevenmorerecipes:cast_iron_sheet_block": 81,
                        # Brittle Cast Iron: only the Trip Hammer makes these (hardware/cast_iron_*_cracks), 1 nugget each.
                        "createevenmorerecipes:cast_iron_offcuts": 1})
_metal("gold", GOLD_N, {"minecraft:gold_nugget": 1, "minecraft:gold_ingot": 9, "create:golden_sheet": 9,
                        "minecraft:gold_block": 81, "createevenmorerecipes:gold_sheet_block": 81,
                        "createevenmorerecipes:gold_offcuts": 1})
_metal("copper", COPPER_N, {"create:copper_nugget": 1, "minecraft:copper_ingot": 9, "create:copper_sheet": 9,
                            "minecraft:copper_block": 81, "createevenmorerecipes:copper_sheet_block": 81,
                            "createevenmorerecipes:copper_offcuts": 1})
# Red Alloy (Redstone Synthesis R8): 1 copper ingot + 4 redstone (not metal here), priced as its copper, nugget for nugget.
_metal("copper", COPPER_N, {"createevenmorerecipes:red_alloy_ingot": 9, "createevenmorerecipes:red_alloy_sheet": 9})
_metal("zinc", ZINC_N, {"create:zinc_nugget": 1, "create:zinc_ingot": 9, "create:zinc_block": 81})
_metal("brass", BRASS_N, {"create:brass_nugget": 1, "create:brass_ingot": 9, "create:brass_sheet": 9,
                          "create:brass_block": 81, "createevenmorerecipes:brass_sheet_block": 81,
                          "createevenmorerecipes:brass_offcuts": 1,
                          "createevenmorerecipes:babbitt_metal_ingot": 9, "createevenmorerecipes:babbitt_metal_sheet": 9,
                          "createevenmorerecipes:babbitt_metal_nugget": 1})
_metal("bronze", BRONZE_N, {"createevenmorerecipes:bronze_ingot": 9, "createevenmorerecipes:bronze_sheet": 9,
                            "createevenmorerecipes:bronze_sheet_block": 81,
                            "createevenmorerecipes:forged_bronze_sheet": 9,
                            "createevenmorerecipes:forged_bronze_sheet_block": 81})
_metal("steel", STEEL_N, {"createevenmorerecipes:steel_ingot": 9, "createevenmorerecipes:steel_sheet": 9,
                          "createevenmorerecipes:steel_sheet_block": 81,
                          "createevenmorerecipes:hardened_steel_sheet": 9,
                          "createevenmorerecipes:red_hot_steel_sheet": 9,
                          "createevenmorerecipes:spring_steel_ingot": 9, "createevenmorerecipes:spring_steel_sheet": 9,
                          "createevenmorerecipes:spring_steel_nugget": 1})
_metal("titanium", TITANIUM_N, {"createevenmorerecipes:titanium_nugget": 1, "createevenmorerecipes:titanium_ingot": 9,
                                "createevenmorerecipes:titanium_sheet": 9, "createevenmorerecipes:titanium_sheet_block": 81,
                                "createevenmorerecipes:titanium_offcuts": 1})
_metal("blazesteel", BLAZE_N, {"createevenmorerecipes:blazesteel_ingot": 9, "createevenmorerecipes:blazesteel_sheet": 9,
                               "createevenmorerecipes:blazesteel_sheet_block": 81})
BASE["minecraft:netherite_ingot"] = NETHERITE_N * 9 + GOLD_N * 36
BASE["minecraft:netherite_scrap"] = NETHERITE_N * F(9, 4)

#: metal -> (nugget vector, ids of this metal's gear/rod tags) for tag resolution
METAL_NUGGET = {"cast_iron": IRON_N, "iron": IRON_N, "gold": GOLD_N, "copper": COPPER_N, "red_alloy": COPPER_N, "zinc": ZINC_N,
                "brass": BRASS_N, "babbitt_metal": BRASS_N, "bronze": BRONZE_N, "steel": STEEL_N, "spring_steel": STEEL_N,
                "titanium": TITANIUM_N, "blazesteel": BLAZE_N, "netherite": NETHERITE_N}
TAG_UNITS = {"ingots": 9, "plates": 9, "nuggets": 1, "storage_blocks": 81}

#: Molten fluids: id suffix -> nugget vector. 10 mB = 1 nugget.
MOLTEN = {"cast_iron": IRON_N, "iron": IRON_N, "gold": GOLD_N, "copper": COPPER_N, "zinc": ZINC_N, "bronze": BRONZE_N, "steel": STEEL_N,
          "titanium": TITANIUM_N, "netherite": NETHERITE_N}

#: Items that are not metal and not a part: ingredients that carry no metal cost. Every ingredient id written in
#: CRAFT must be a part, a BASE item or listed here (a typo raises at import time).
NONMETAL = {
    "minecraft:stick", "minecraft:redstone", "minecraft:dried_kelp", "minecraft:torch", "minecraft:soul_torch",
    "minecraft:chest", "minecraft:barrel", "minecraft:string", "minecraft:leather", "minecraft:diamond",
    "minecraft:flint", "minecraft:stone_pressure_plate", "minecraft:redstone_torch", "minecraft:planks",
    "minecraft:andesite", "minecraft:obsidian_sheet", "create:polished_rose_quartz", "minecraft:log",
    "minecraft:sleeper_slab", "minecraft:wool", "minecraft:glass", "minecraft:wooden_slabs",
}


def nonmetal(item, n=1):
    return V({"~" + item: F(n)})


# --------------------------------------------------------------------------------------------------------------
# CRAFT: item id -> [(kind, outputs per craft, {ingredient id: count}, note)]
# Each ingredient is a BASE item, a part (any key of CRAFT or a recipe-JSON part) or a NONMETAL item.
# --------------------------------------------------------------------------------------------------------------
CRAFT = {}


def craft(out, n, ings, kind="crafting", note=""):
    CRAFT.setdefault(out, []).append((kind, F(n), dict(ings), note))


I, G, C = "minecraft:iron_ingot", "minecraft:gold_ingot", "minecraft:copper_ingot"
IN = "minecraft:iron_nugget"
ISH, CSH, BSH, GSH = "create:iron_sheet", "create:copper_sheet", "create:brass_sheet", "create:golden_sheet"
AA, BI = "create:andesite_alloy", "create:brass_ingot"
SHAFT, COG, LCOG = "create:shaft", "create:cogwheel", "create:large_cogwheel"
PIPE, TUBE = "create:fluid_pipe", "create:electron_tube"
ACASE, CCASE, BCASE = "create:andesite_casing", "create:copper_casing", "create:brass_casing"
SCASE = "createevenmorerecipes:steel_casing"
PLANK, STICK, KELP, REDSTONE = "minecraft:planks", "minecraft:stick", "minecraft:dried_kelp", "minecraft:redstone"

# ---- Hardware: early recipes for Iron Nails (Mechanical Saw, so the Mixer cannot auto-craft them) and the Iron Gear
# (same cost as the Trip Hammer recipes) ------------
craft("createevenmorerecipes:iron_nails", 12, {ISH: 1}, kind="cutting", note="Mechanical Saw: 1 iron sheet -> 12")
craft("createevenmorerecipes:iron_gear", 1, {ISH: 2}, note="Hardware early crafting: 2 iron sheets -> 1")

# ---- Foundry: Cast Iron parts. The Cast Iron Gear has NO crafting recipe (the Sand Caster is its only source), so its
# baseline is priced like the Iron Gear (2 sheets -> 1), which makes the Sand Caster's ratio exact by construction.
CIS = "createevenmorerecipes:cast_iron_sheet"
craft("createevenmorerecipes:cast_iron_gear", 1, {CIS: 2}, kind="priced", note="no recipe: priced like the Iron Gear, 2 sheets")
craft("createevenmorerecipes:cast_iron_flange", 3, {CIS: 2, IN: 1}, note="Foundry crafting: 2 cast iron sheets + 1 iron nugget -> 3")

# ---- Infrastructure decor (I9 Classic, I10 Modern): the crafting recipes of `recipe/crafting/infrastructure/decor/`. Only the
# metal-bearing base pieces are listed; slabs, stairs, walls, stonecutting copies and the paint / re-dye recipes return the
# same plating 1:1 or in the same metal per piece and never return metal, so they carry no CRAFT entry (no loop, no free metal).
_T_ = "createevenmorerecipes:"
BSHT, STSH, CINGOT, CNUG = _T_ + "bronze_sheet", _T_ + "steel_sheet", _T_ + "cast_iron_ingot", _T_ + "cast_iron_nugget"
BING, STING = _T_ + "bronze_ingot", _T_ + "steel_ingot"
BROD, STROD, BRIV, SBOLT, CFLANGE = _T_ + "bronze_rod", _T_ + "steel_rod", _T_ + "bronze_rivets", _T_ + "steel_bolts", _T_ + "cast_iron_flange"
craft(_T_ + "riveted_bronze_plating", 4, {BSHT: 2, BRIV: 2})
craft(_T_ + "steel_plating", 4, {STSH: 2, SBOLT: 2})
craft(_T_ + "bronze_door", 3, {BSHT: 6})
craft(_T_ + "steel_door", 3, {STSH: 6})
craft(_T_ + "bronze_trapdoor", 1, {BSHT: 4})
craft(_T_ + "steel_trapdoor", 1, {STSH: 4})
craft(_T_ + "steel_shutter", 2, {STSH: 4, STROD: 2})
craft(_T_ + "bronze_bars", 16, {BING: 6})
craft(_T_ + "steel_bars", 16, {STING: 6})
craft(_T_ + "bronze_chain", 2, {BROD: 2})
craft(_T_ + "steel_chain", 2, {STROD: 2})
craft(_T_ + "cast_iron_chain", 1, {CNUG: 2, CINGOT: 1})
craft(_T_ + "cast_iron_checker_plate", 4, {CIS: 4})
craft(_T_ + "cast_iron_pillar", 3, {CIS: 2, CINGOT: 1})
craft(_T_ + "cast_iron_bollard", 2, {CFLANGE: 1, CINGOT: 2})
craft(_T_ + "cast_iron_door", 3, {CIS: 6})
craft(_T_ + "steel_i_beam", 6, {STSH: 6, STING: 1})
craft(_T_ + "pipe_rack", 4, {STROD: 4, STSH: 3})
TSHT, TING, TBOLT = _T_ + "titanium_sheet", _T_ + "titanium_ingot", _T_ + "titanium_bolts"
TCASE = _T_ + "titanium_casing"
craft(TCASE, 1, {ACASE: 1, TSHT: 1}, kind="item_application", note="Titanium Casing: Andesite Casing + Titanium Sheet")
for enc, base in (("shaft", SHAFT), ("cogwheel", COG), ("large_cogwheel", LCOG)):
    craft(_T_ + "titanium_encased_" + enc, 1, {base: 1, TCASE: 1}, kind="encasing",
          note="applying a Titanium Casing to the block (no recipe file)")
craft(_T_ + "titanium_plating", 4, {TSHT: 2, TBOLT: 2})
craft(_T_ + "titanium_door", 3, {TSHT: 6})
craft(_T_ + "titanium_bars", 16, {TING: 6})
craft(_T_ + "titanium_catwalk", 6, {TSHT: 3})
craft(_T_ + "titanium_grating", 4, {TSHT: 2, "minecraft:iron_bars": 2})

# ---- Millworks (M11): the crafting recipes of the sheet-built blocks that get a Fabrication route. Only these are listed;
# the machines, tracks and Shipping Containers have no route (see guide/systems/millworks.md).
_G_, _SL_ = "minecraft:glass", "minecraft:wooden_slabs"
craft(_T_ + "steel_chute", 4, {STSH: 2})
craft(_T_ + "pneumatic_tube", 6, {BSHT: 2, _G_: 1})
craft(_T_ + "pallet_rack", 2, {STSH: 6, _SL_: 1})
craft(_T_ + "brazier", 1, {CIS: 5, CINGOT: 2})
craft(_T_ + "semaphore_signal", 1, {CIS: 1, CINGOT: 2, "minecraft:redstone_torch": 1})

# ---- Create: shafts, gears, casings, kinetic parts -------------------------------------------------------------
craft(SHAFT, 8, {AA: 2}, note="Create crafting: 4 per alloy")
craft(SHAFT, 6, {AA: 1}, kind="cutting", note="Mechanical Saw: 6 per alloy")
craft("create:piston_extension_pole", 8, {AA: 1, PLANK: 2})
craft(COG, 1, {SHAFT: 1, PLANK: 1})
craft(LCOG, 1, {SHAFT: 1, PLANK: 2})
craft(LCOG, 1, {COG: 1, PLANK: 1}, note="from a cogwheel")
craft(ACASE, 1, {AA: 1, "minecraft:log": 1}, kind="item_application")
craft(CCASE, 1, {C: 1, "minecraft:log": 1}, kind="item_application")
craft(BCASE, 1, {BI: 1, "minecraft:log": 1}, kind="item_application")
craft("create:railway_casing", 1, {BCASE: 1, "minecraft:obsidian_sheet": 1}, kind="item_application")
craft(SCASE, 1, {ACASE: 1, "createevenmorerecipes:steel_sheet": 1}, kind="item_application",
      note="Steel Casing: Andesite Casing + Steel Sheet")
craft("create:gearbox", 1, {ACASE: 1, COG: 4})
craft("create:vertical_gearbox", 1, {ACASE: 1, COG: 4})
craft("create:clutch", 1, {ACASE: 1, SHAFT: 1, REDSTONE: 1})
craft("create:gearshift", 1, {ACASE: 1, COG: 1, REDSTONE: 1})
craft("create:encased_chain_drive", 1, {ACASE: 1, IN: 3})
craft("create:adjustable_chain_gearshift", 1, {"create:encased_chain_drive": 1, TUBE: 1})
craft(TUBE, 1, {"create:polished_rose_quartz": 1, ISH: 1})
for enc, base in (("shaft", SHAFT), ("cogwheel", COG), ("large_cogwheel", LCOG)):
    craft("createevenmorerecipes:steel_encased_" + enc, 1, {base: 1, SCASE: 1}, kind="encasing",
          note="applying a Steel Casing to the block (no recipe file)")
# ---- Create: frames, rails, bars --------------------------------------------------------------------------------
craft("create:metal_bracket", 4, {IN: 3, I: 2, AA: 1})
craft("create:metal_girder", 8, {ISH: 3, AA: 3})
craft("create:chute", 4, {ISH: 2, I: 1})
craft("create:andesite_bars", 4, {AA: 1}, kind="stonecutting")
craft("create:copper_bars", 4, {C: 1}, kind="stonecutting")
craft("create:brass_bars", 4, {BI: 1}, kind="stonecutting")
for mat, base in (("andesite", AA), ("copper", C), ("brass", BI)):
    craft("create:%s_ladder" % mat, 2, {base: 1}, kind="stonecutting")
    craft("create:%s_scaffolding" % mat, 2, {base: 1}, kind="stonecutting")
craft("create:track", 1, {"minecraft:sleeper_slab": 1, IN: 2}, kind="sequenced_assembly",
      note="sleeper + 2 iron (or zinc) nuggets, 1 loop")
craft("create:belt_connector", 1, {KELP: 6})
craft("create:propeller", 1, {AA: 1, ISH: 4})
craft("create:whisk", 1, {AA: 2, ISH: 5})
craft("create:brass_hand", 1, {AA: 1, BSH: 4})
# ---- Create: fluid hardware ---------------------------------------------------------------------------------------
craft(PIPE, 4, {CSH: 2, C: 1})
craft("create:fluid_tank", 1, {CSH: 2, "minecraft:barrel": 1})
craft("create:item_vault", 1, {ISH: 2, "minecraft:barrel": 1})
craft("create:fluid_valve", 1, {ISH: 1, PIPE: 1})
craft("create:mechanical_pump", 1, {COG: 1, PIPE: 1})
craft("create:smart_fluid_pipe", 1, {BSH: 1, PIPE: 1, TUBE: 1})
for part in ("fluid_tank", "fluid_valve", "mechanical_pump", "smart_fluid_pipe"):
    craft("createevenmorerecipes:iron_" + part, 1, {"create:" + part: 1, ISH: 1})
# This mod's tiered pipes (crafting JSON `crafting/<tier>_fluid_pipe.json`: 8 lower pipes + 1 sheet -> 8).
for tier, lower, sheet in (("iron", PIPE, ISH), ("bronze", "createevenmorerecipes:iron_fluid_pipe", "createevenmorerecipes:bronze_sheet"),
                           ("cast_iron", "createevenmorerecipes:bronze_fluid_pipe", "createevenmorerecipes:cast_iron_sheet"),
                           ("steel", "createevenmorerecipes:cast_iron_fluid_pipe", "createevenmorerecipes:steel_sheet"),
                           ("titanium", "createevenmorerecipes:steel_fluid_pipe", "createevenmorerecipes:titanium_sheet"),
                           ("blazesteel", "createevenmorerecipes:titanium_fluid_pipe", "createevenmorerecipes:blazesteel_sheet")):
    craft("createevenmorerecipes:%s_fluid_pipe" % tier, 8, {lower: 8, sheet: 1})
# ---- Create: logistics hardware (the two Mechanical Crafting recipes that drop the electron tubes) -------------------
craft("create:andesite_funnel", 2, {AA: 1, KELP: 1})
craft("create:andesite_tunnel", 2, {AA: 2, KELP: 2})
craft("create:brass_funnel", 2, {TUBE: 1, BI: 1, KELP: 1})
craft("create:brass_tunnel", 2, {TUBE: 1, BI: 2, KELP: 2})
craft("create:brass_funnel", 24, {BI: 12, KELP: 24, "~mechanism": 1}, kind="mechanical_crafting",
      note="recipe/mechanical_crafting/brass_funnel: a Logistics Mechanism instead of tubes")
craft("create:brass_tunnel", 12, {BI: 10, KELP: 8, "~mechanism": 1}, kind="mechanical_crafting",
      note="recipe/mechanical_crafting/brass_tunnel: a Logistics Mechanism instead of tubes")
# ---- Vanilla -------------------------------------------------------------------------------------------------------
craft("minecraft:bucket", 1, {I: 3})
craft("minecraft:cauldron", 1, {I: 7})
craft("minecraft:minecart", 1, {I: 5})
craft("minecraft:hopper", 1, {I: 5, "minecraft:chest": 1})
craft("minecraft:rail", 16, {I: 6, STICK: 1})
craft("minecraft:powered_rail", 6, {G: 6, STICK: 1, REDSTONE: 1})
craft("minecraft:detector_rail", 6, {I: 6, "minecraft:stone_pressure_plate": 1, REDSTONE: 1})
craft("minecraft:activator_rail", 6, {I: 6, STICK: 2, "minecraft:redstone_torch": 1})
craft("minecraft:iron_door", 3, {I: 6})
craft("minecraft:iron_trapdoor", 1, {I: 4})
craft("minecraft:copper_door", 3, {C: 6})
craft("minecraft:copper_trapdoor", 2, {C: 6})
craft("minecraft:heavy_weighted_pressure_plate", 1, {I: 2})
craft("minecraft:light_weighted_pressure_plate", 1, {G: 2})
craft("minecraft:iron_bars", 16, {I: 6})
craft("minecraft:chain", 1, {IN: 2, I: 1})
craft("minecraft:lightning_rod", 1, {C: 3})
craft("minecraft:tripwire_hook", 2, {I: 1, STICK: 1, PLANK: 1})
craft("minecraft:lantern", 1, {IN: 8, "minecraft:torch": 1})
craft("minecraft:soul_lantern", 1, {IN: 8, "minecraft:soul_torch": 1})
craft("minecraft:anvil", 1, {"minecraft:iron_block": 3, I: 4})
for worn in ("chipped_anvil", "damaged_anvil"):
    craft("minecraft:" + worn, 1, {"minecraft:iron_block": 3, I: 4}, kind="wear", note="an Anvil worn by use")
craft("minecraft:compass", 1, {I: 4, REDSTONE: 1})
craft("minecraft:clock", 1, {G: 4, REDSTONE: 1})
craft("minecraft:shears", 1, {I: 2})
craft("minecraft:flint_and_steel", 1, {I: 1, "minecraft:flint": 1})
craft("minecraft:shield", 1, {I: 1, PLANK: 6})
craft("minecraft:crossbow", 1, {STICK: 3, I: 1, "minecraft:string": 2, "minecraft:tripwire_hook": 1})
craft("minecraft:bow", 1, {STICK: 3, "minecraft:string": 3})
craft("minecraft:fishing_rod", 1, {STICK: 3, "minecraft:string": 2})
# Vanilla horse armor has no recipe: the Salvager prices it as 7 ingots (like the armor of its material).
for mat, ing in (("iron", I), ("golden", G)):
    craft("minecraft:%s_horse_armor" % mat, 1, {ing: 7}, kind="priced", note="no recipe: priced as 7 ingots")
craft("minecraft:diamond_horse_armor", 1, {"minecraft:diamond": 7}, kind="priced", note="no recipe: priced as 7 diamonds")
# ---- Vanilla tools and armor (the Salvager's table) ---------------------------------------------------------------
TOOLS = {"sword": (2, 1), "pickaxe": (3, 2), "axe": (3, 2), "shovel": (1, 2), "hoe": (2, 2)}  # (material, sticks)
ARMOR = {"helmet": 5, "chestplate": 8, "leggings": 7, "boots": 4}
for kind_, ing in (("iron", I), ("golden", G), ("diamond", "minecraft:diamond")):
    for tool, (count, sticks) in TOOLS.items():
        craft("minecraft:%s_%s" % (kind_, tool), 1, {ing: count, STICK: sticks})
    for piece, count in ARMOR.items():
        craft("minecraft:%s_%s" % (kind_, piece), 1, {ing: count})
for tool, (count, sticks) in TOOLS.items():
    craft("minecraft:netherite_" + tool, 1, {"minecraft:diamond_" + tool: 1, "minecraft:netherite_ingot": 1}, kind="smithing")
for piece in ARMOR:
    craft("minecraft:netherite_" + piece, 1, {"minecraft:diamond_" + piece: 1, "minecraft:netherite_ingot": 1}, kind="smithing")
# Chainmail is not craftable: the Salvager counts half of the iron armor's metal.
for piece, count in ARMOR.items():
    craft("minecraft:chainmail_" + piece, 1, {IN: F(9 * count, 2)}, kind="priced", note="no recipe: half the iron armor")
for piece, count in ARMOR.items():
    craft("minecraft:leather_" + piece, 1, {"minecraft:leather": count})

# Diamonds and the netherite upgrade: "minecraft:diamond_<tool>" costs ~diamond only, no metal.
NONMETAL.update({"minecraft:diamond"})

# --------------------------------------------------------------------------------------------------------------
# Tags and recipe-JSON parsing
# --------------------------------------------------------------------------------------------------------------
_TAG_RE = re.compile(r"^(?:c:|createevenmorerecipes:gated/)(ingots|plates|nuggets|storage_blocks)/([a-z_]+)$")
_PART_TAG_RE = re.compile(r"^(?:c:|createevenmorerecipes:gated/)(gears|rods|wires|springs|bolts)/([a-z_]+)$")
_PART_NAME = {"gears": "gear", "rods": "rod", "wires": "wire", "springs": "spring", "bolts": "bolts"}
#: tags that stand for one specific item of this mod / Create
TAG_ITEMS = {"c:barrels/wooden": "minecraft:barrel", "c:dusts/redstone": REDSTONE, "minecraft:planks": PLANK}


def tag_item(tag):
    """The part item a gear/rod/wire tag stands for, or None."""
    mt = _PART_TAG_RE.match(tag)
    if mt:
        return "createevenmorerecipes:%s_%s" % (mt.group(2), _PART_NAME[mt.group(1)])
    return TAG_ITEMS.get(tag)


def tag_cost(tag):
    """Vector of a metal tag (ingots/plates/nuggets/storage_blocks of a metal), or None."""
    mt = _TAG_RE.match(tag)
    if mt and mt.group(2) in METAL_NUGGET:
        return METAL_NUGGET[mt.group(2)] * TAG_UNITS[mt.group(1)]
    return None


def _entries(entry):
    """One recipe ingredient entry -> list of alternatives [(kind, id, amount)]; kind item/tag/fluid."""
    if isinstance(entry, list):
        out = []
        for e in entry:
            out += _entries(e)
        return out
    if isinstance(entry, str):
        return [("item", entry, 1)]
    if "item" in entry:
        return [("item", entry["item"], entry.get("count", 1))]
    if "tag" in entry:
        return [("tag", entry["tag"], entry.get("count", 1))]
    if "fluid" in entry:
        return [("fluid", entry["fluid"], entry.get("amount", 1000))]
    if "fluid_tag" in entry:
        return [("fluidtag", entry["fluid_tag"], entry.get("amount", 1000))]
    return [("unknown", json.dumps(entry), 1)]


def recipe_inputs(data):
    """[[alternatives], ...] one list per consumed ingredient (a repeated entry is repeated here)."""
    t = data.get("type", "")
    out = []
    if t == "minecraft:crafting_shaped":
        for row in data["pattern"]:
            for ch in row:
                if ch != " ":
                    out.append(_entries(data["key"][ch]))
    elif "ingredients" in data:
        for e in data["ingredients"]:
            alts = _entries(e)
            n = alts[0][2] if alts and alts[0][0] in ("item", "tag") else 1
            if alts and alts[0][0] in ("item", "tag") and n != 1:
                alts = [(k, i, 1) for k, i, _ in alts]
                out += [alts] * n
            else:
                out.append(alts)
    elif "ingredient" in data:
        out.append(_entries(data["ingredient"]))
    if "supply" in data:  # a stamping recipe's supply-slot item (counted: a metal supply costs metal)
        alts = _entries(data["supply"])
        alts = [(k, i, 1) for k, i, _ in alts]
        out += [alts] * int(data.get("supply_count", 1))
    return out


def recipe_results(data):
    """[(id, count, chance, is_fluid)]."""
    r = data.get("results", data.get("result"))
    if r is None:
        return []
    if isinstance(r, (str, dict)):
        r = [r]
    out = []
    for x in r:
        if isinstance(x, str):
            out.append((x, F(data.get("count", 1)), F(1), False))
            continue
        item = x.get("id") or x.get("item") or x.get("fluid")
        fluid = "amount" in x and x.get("count") is None and ("molten" in item or "fluid" in x or _is_fluid_id(item))
        count = F(x["amount"]) if "amount" in x else F(x.get("count", 1))
        chance = F(x.get("chance", 1)).limit_denominator(10000)
        out.append((item, count, chance, bool(fluid)))
    return out


def _is_fluid_id(item):
    return item is not None and ("molten_" in item or item.endswith(("_slurry", "coolant", "tar", "naphtha", "ethanol")))


# --------------------------------------------------------------------------------------------------------------
# Item cost
# --------------------------------------------------------------------------------------------------------------
Route = namedtuple("Route", "kind source out total note")  # total = cost of `out` items (expected), a V


def fluid_cost(fluid_id, amount):
    name = fluid_id.split(":")[-1]
    if name.startswith("molten_") and name[len("molten_"):] in MOLTEN:
        return MOLTEN[name[len("molten_"):]] * (F(amount) / 10)
    return ZERO


def is_metal_result(item):
    return item in BASE or (item.split(":")[-1].startswith("molten_") and item.split(":")[-1][7:] in MOLTEN)


def result_value(item, count, chance, is_fluid=False):
    """Metal value of one recipe result (expected), ZERO for anything that is not metal."""
    if item in BASE and not is_fluid:
        return BASE[item] * (F(count) * F(chance))
    if is_fluid or item.split(":")[-1].startswith("molten_"):
        return fluid_cost(item, count) * F(chance)
    return ZERO


_json_routes = None


def _load_json_routes():
    """item id -> [raw route] from recipe/hammering and the four Fabrication dirs (read every call of reload()). Only the
    JSON is parsed here; the costs are worked out per item by `_json_route_costs` (pricing needs `item_cost`, and doing it
    while loading made the first `item_cost` call see its own item as a cycle)."""
    global _json_routes
    if _json_routes is not None:
        return _json_routes
    raw = {}
    sources = [(d, RECIPES / d) for d in ROUTE_DIRS] + [("crafting", RECIPES / HARDWARE_ALT_CRAFTING)]
    for d, base in sources:
        if not base.is_dir():
            continue
        for path in sorted(base.rglob("*.json")):
            data = json.loads(path.read_text())
            results = recipe_results(data)
            products = [r for r in results if not is_metal_result(r[0])]
            if len(products) != 1:
                continue  # several products: not a single-part recipe
            prod = products[0]
            hw = d == "crafting" or "hardware" in path.relative_to(base).parts or "alloys_alt" in path.relative_to(base).parts
            raw.setdefault(prod[0], []).append(
                (d, str(path.relative_to(RECIPES)), prod[1] * prod[2], recipe_inputs(data),
                 [r for r in results if is_metal_result(r[0])], hw))
    _json_routes = raw
    return raw


def _json_route_costs(item, raw=False):
    """The Routes of `item` that come from JSON recipes, priced (`raw`: every input at its raw crafting cost)."""
    out = []
    alt_cost = _raw_alt_cost if raw else _alt_cost
    for d, source, count, inputs, metal_results, hw in _load_json_routes().get(item, []):
        if raw and hw:
            continue  # hardware alternatives are never a baseline
        total = ZERO
        for alts in inputs:
            total = total + alt_cost(alts)
        for r_item, r_count, chance, fl in metal_results:
            total = total - result_value(r_item, r_count, chance, fl)  # offcuts and other metal handed back
        out.append(Route(d, source, count, total, ""))
    return out


def reload():
    """Forget the cached JSON routes and costs (the generator rewrites the recipe files, then calls this)."""
    global _json_routes
    _json_routes = None
    _cheap.clear()
    _raw.clear()


def raw_json_routes(item, kinds=None):
    """The JSON routes (hammering, Fabrication) of `item` with every input priced at its raw crafting cost."""
    out = _json_route_costs(item, raw=True)
    if kinds is not None:
        out = [r for r in out if r.kind in kinds]
    return out


def _raw_alt_cost(alts):
    return min((_raw_one(a) for a in alts), key=lambda v: (v.total(), v.misc_total()))


def _raw_one(alt):
    kind, ident, amount = alt
    if kind == "item":
        return raw_cost(ident) * amount
    if kind == "tag":
        c = tag_cost(ident)
        if c is not None:
            return c * amount
        it = tag_item(ident)
        if it is not None:
            return raw_cost(it) * amount
        return nonmetal("#" + ident, amount)
    return _one_cost(alt)


def _alt_cost(alts):
    """Cost of one ingredient: the cheapest alternative."""
    return min((_one_cost(a) for a in alts), key=lambda v: (v.total(), v.misc_total()))


def _one_cost(alt):
    kind, ident, amount = alt
    if kind == "item":
        return item_cost(ident) * amount
    if kind == "tag":
        c = tag_cost(ident)
        if c is not None:
            return c * amount
        it = tag_item(ident)
        if it is not None:
            return item_cost(it) * amount
        return nonmetal("#" + ident, amount)
    if kind == "fluid":
        return fluid_cost(ident, amount)
    return ZERO


_cheap = {}
_stack = []


def routes(item, kinds=None):
    """Every route to `item`: crafting-style ones from CRAFT, hammering/Fabrication from JSON."""
    out = []
    for kind, n, ings, note in CRAFT.get(item, ()):
        total = ZERO
        for ing, cnt in ings.items():
            total = total + _ingredient_cost(ing) * cnt
        out.append(Route(kind, "CRAFT", n, total, note))
    out += _json_route_costs(item)
    if kinds is not None:
        out = [r for r in out if r.kind in kinds]
    return out


def _ingredient_cost(ing):
    if ing in BASE:
        return BASE[ing]
    if ing in NONMETAL or ing.startswith("~"):
        return nonmetal(ing.lstrip("~"))
    if ing in CRAFT or ing in _load_json_routes():
        return item_cost(ing)
    raise KeyError("part_costs: unknown ingredient %r (add it to BASE, NONMETAL or CRAFT)" % ing)


def item_cost(item, kinds=None):
    """Cheapest cost of ONE item (a V). BASE items give their metal; unknown ids cost nothing (a V with only ~id)."""
    if item in BASE:
        return BASE[item]
    if kinds is None and item in _cheap:
        return _cheap[item]
    if item in _stack:
        return V({"~cycle:" + item: F(1)})
    _stack.append(item)
    try:
        best = None
        for r in routes(item, kinds):
            per = r.total / r.out
            if best is None or (per.total(), per.misc_total()) < (best.total(), best.misc_total()):
                best = per
        if best is None:
            best = nonmetal(item)
    finally:
        _stack.pop()
    if kinds is None:
        _cheap[item] = best
    return best


def cheapest(item):
    """Cheapest cost of one `item` over crafting, cutting, hammering and Fabrication (V, metals and ~misc)."""
    return item_cost(item)


#: Machine-only parts with no hand route (Bits & Bobs small parts): item id -> reference cost of ONE piece (a V, nuggets),
#: what it would cost to make by hand. It is the `baseline` of such a part when it has no crafting and no hammering recipe.
#: Filled from tools/smallparts/forms.py (the one table of forms, metals and baselines).
REFERENCE = {}


def _load_reference():
    import sys
    sys.path.insert(0, str(ROOT / "tools" / "smallparts"))
    import forms
    for metal in forms.METALS:
        for form in forms.FORMS:
            REFERENCE["%s:%s" % (MODID, forms.part_id(metal, form))] = V(
                {k: F(x * form["baseline"]).limit_denominator(100000) for k, x in metal["cost"].items()})


_load_reference()


#: Route kinds that are real (so `cheapest` counts them, for the loop checks) but are not the reference the ladder is
#: measured against: Create's saw (6 shafts per alloy, not crafting's 4) and this mod's Mechanical Crafting bulk recipes
#: (they swap a mechanism for the electron tubes).
NOT_BASELINE = {"cutting", "mechanical_crafting"}


_raw = {}
_raw_stack = []


def baseline_routes(item):
    """[(per-item raw cost V, (kind, outputs per craft, [(kind, id, count), ...]))] the baseline candidates of `item`:
    its crafting-style routes (never `NOT_BASELINE` kinds, never Fabrication); only when there is none, its `hammering`
    routes. Every ingredient is priced at its own raw crafting cost."""
    out = []
    for kind, n, ings, _ in CRAFT.get(item, ()):
        if kind in NOT_BASELINE:
            continue
        total = ZERO
        for ing, cnt in ings.items():
            total = total + raw_cost(ing) * cnt
        out.append((total / n, (kind, n, [("item", ing, F(cnt)) for ing, cnt in ings.items()])))
    if not out and item in REFERENCE:  # machine-only part (Bits & Bobs): no hand route exists, the reference cost stands in
        out.append((REFERENCE[item], ("reference", F(1), [])))
    if not out:  # no crafting recipe: the Trip Hammer is the baseline
        for d, source, count, inputs, metal_results, hw in _load_json_routes().get(item, []):
            if d != "hammering" or hw:
                continue
            r = [r for r in raw_json_routes(item, {"hammering"}) if r.source == source][0]
            ins = {}
            for alts in inputs:
                k, ident, _ = alts[0]
                ins[(k, ident)] = ins.get((k, ident), 0) + 1
            out.append((r.total / r.out, ("hammering", count, [(k, ident, F(c)) for (k, ident), c in ins.items()])))
    return out


def baseline_route(item):
    """The (kind, outputs, inputs) description of the route `raw_cost` uses for `item`, or None (no recipe)."""
    cands = baseline_routes(item)
    if not cands:
        return None
    return min(cands, key=lambda c: (c[0].total(), c[0].misc_total()))[1]


def raw_cost(item):
    """Raw crafting cost of ONE `item` (a V): the cheapest of `baseline_routes`; with no route a non-metal `~item`."""
    if item in BASE:
        return BASE[item]
    if item in NONMETAL or item.startswith("~"):
        return nonmetal(item.lstrip("~"))
    if item in _raw:
        return _raw[item]
    if item in _raw_stack:
        return V({"~cycle:" + item: F(1)})
    _raw_stack.append(item)
    try:
        cands = baseline_routes(item)
        best = min((c[0] for c in cands), key=lambda v: (v.total(), v.misc_total())) if cands else nonmetal(item)
    finally:
        _raw_stack.pop()
    _raw[item] = best
    return best


def baseline(item):
    """The yield ladder's reference cost of one `item`: its raw crafting cost (see the module docstring)."""
    return raw_cost(item)


def route_table(item):
    """[(kind, per-item cost V, note)] of every route, cheapest first."""
    rows = [(r.kind, r.total / r.out, r.note) for r in routes(item)]
    return sorted(rows, key=lambda x: (x[1].total(), x[1].misc_total()))


def is_part(item):
    """True for an item with a route (so recyclers of it are checked); BASE items are metal, not parts."""
    return item not in BASE and (item in CRAFT or item in _load_json_routes())


def all_parts():
    return sorted(set(CRAFT) | set(_load_json_routes()))


def _selfcheck():
    for out, rs in CRAFT.items():
        for kind, n, ings, note in rs:
            for ing in ings:
                _ingredient_cost(ing)  # raises on an unknown id


_selfcheck()


def main():
    print("%-52s %s" % ("part (per item, nuggets)", "baseline | cheapest"))
    for item in all_parts():
        b, c = baseline(item), cheapest(item)
        print("%-52s %s | %s" % (item, b.metal() or "-", c.metal() or "-"))


if __name__ == "__main__":
    main()

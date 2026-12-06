#!/usr/bin/env python3
"""Generates the Fabrication machines' recipes and runs the loop checker.

Usage (from the repo root, stdlib only):

    python3 tools/fabrication/gen_fabrication_recipes.py            # write recipes, run the checks, exit 1 on a violation
    python3 tools/fabrication/gen_fabrication_recipes.py --yields   # also print the part / yield table
    python3 tools/fabrication/gen_fabrication_recipes.py --selftest # test the batch picker on sample parts, write nothing

Owns `recipe/{stamping,extruding,hobbing,die_casting}/` (and, from the Stamping stage, the Offcut recipes; list them
in EXTRA_OWNED_DIRS): never hand-edit them. A run rewrites every file it owns and deletes stale ones, so `git status`
stays clean when nothing changed. `tools/gen_salvage_recipes.py` prices its returns from `part_costs.cheapest`, which
READS the recipes this script writes: run THIS script first, then the salvage script, then this one again if the
salvage output changed anything (the last line of this script's output says if a rerun is needed; both are
idempotent, and the checker below proves no recycler returns more than a part's cheapest cost).

Each machine has ONE table of `Part`s (empty until its stage). A Part names the output, the metal-bearing inputs of a
batch of one unit, the non-metal inputs and the machine's own JSON keys (die, filter, fluid...). The batch picker
chooses the smallest integer batch k whose ratio is at most the tier's target and within 10% of it: the recipe takes k
units of the metal inputs and makes n parts, where
    ratio = (baseline cost per part) / (this recipe's cost per part)
and the baseline is the part's cheapest crafting / hammering route (`part_costs.baseline`). Non-metal inputs scale with
the number of parts made, rounded up. Parts with no metal at all (belt connectors) are compared by their non-metal
inputs instead.

Checks (a violation prints a line and exits 1):
  1. every Fabrication recipe's ratio against the part's baseline is at most 2.5 (the hard cap, offcuts and any other
     metal returned included);
  2. no loops: for EVERY recipe in this mod's data dir that takes a costed part (any part in `part_costs`) and returns
     metal (nuggets, ingots, sheets, blocks, scrap, offcuts, molten metal), the metal returned (expected value) is
     strictly less than the metal that went in (all its inputs, per metal). For the Salvager that is exactly "less than
     the part's cheapest cost";
  3. Fabrication outputs and Offcuts are never inputs of `recipe/*/{ore,refinery,alloy,gem}/`, and no Offcut is in a
     `c:nuggets` tag.
"""

import argparse
import json
import math
import sys
from dataclasses import dataclass, field
from fractions import Fraction
from pathlib import Path

HERE = Path(__file__).resolve().parent
sys.path.insert(0, str(HERE))
import part_costs as pc  # noqa: E402

F = Fraction
ROOT = pc.ROOT
RECIPES = pc.RECIPES
DATA = ROOT / "src/main/resources/data"

CAP = F(5, 2)                 # no part from any machine is cheaper than 1/2.5 of its baseline
WINDOW = F(9, 10)             # the picked ratio is at least this fraction of the target
MAX_BATCH = 64
#: Expected output multiplier of a machine's bonus (the Extruder's lubrication gives 12.5% more items), counted against
#: the cap by check_ratios: 2x x 1.125 = 2.25x.
BONUS = {"extruding": F(9, 8)}
#: Directories (under recipe/) of recipes this script writes besides the machine dirs (Offcut recipes, from stage 1).
EXTRA_OWNED_DIRS = ["compacting/fabrication", "mixing/fabrication"]
#: Offcuts: item -> (ingot the compacting returns, molten fluid the remelt returns or None). 12 Offcuts = 1 ingot
#: (heated compacting), 1 Offcut = 5 mB (superheated mixing; 10 mB = 1 nugget, so both are losses).
OFFCUTS = {
    "iron": ("minecraft:iron_ingot", "createevenmorerecipes:molten_iron"),
    "copper": ("minecraft:copper_ingot", "createevenmorerecipes:molten_copper"),
    "gold": ("minecraft:gold_ingot", "createevenmorerecipes:molten_gold"),
    "brass": ("create:brass_ingot", None),
}
OFFCUTS_PER_INGOT = 12
OFFCUT_MOLTEN_MB = 5


@dataclass
class Part:
    """One Fabrication recipe family: `inputs` (metal-bearing, per unit) -> `n` parts of `out`."""
    out: str                                   # output item id
    inputs: dict                               # {"item id" or "#tag": count} per UNIT, scaled by the batch
    name: str = ""                             # file name stem; default = output path
    nonmetal: dict = field(default_factory=dict)   # {item id or "#tag": per part} (planks, sticks, kelp ...), scaled by n
    supply: dict = field(default_factory=dict)     # {item id or "#tag": per unit}: metal-bearing item for the supply slot (Stamping), scaled by the batch
    fluid: tuple = None                        # (fluid id, mB per unit) for the Die Caster, scaled by the batch
    offcut: tuple = None                       # (offcut item id, chance per run) added as an extra result
    extra: dict = field(default_factory=dict)  # machine-specific JSON keys (die, filter, processing_time, ...)
    target: F = None                           # overrides the machine's target ratio (never above CAP)

    def file_name(self):
        return self.name or self.out.split(":")[1]


@dataclass
class Machine:
    dir: str                                   # recipe/<dir>/, recipe type createevenmorerecipes:<dir>
    target: F                                  # the tier's target ratio
    parts: list = field(default_factory=list)
    max_inputs: int = 0                        # most item ingredient entries a recipe may have (0 = no limit; Stamping: 9)

    @property
    def type(self):
        return "createevenmorerecipes:" + self.dir


# --- the tables: one per machine, filled by the machine's stage ------------------------------------------------------
STAMPING = Machine("stamping", F(3, 2), max_inputs=9)        # Iron: Stamping Press (+ Parallel, Routed)
EXTRUDING = Machine("extruding", F(2))         # Bronze: Extruder (lubrication adds expected +12.5% on top, not in the recipe)
HOBBING = Machine("hobbing", F(9, 4))          # Steel: Gear Hobber
DIE_CASTING = Machine("die_casting", F(5, 2))  # Blazesteel: Die Caster (the cap)

# --- Die Caster (stage 5): molten metal + up to 2 item types -> parts at 2.5x --------------------------------------------
# `fluid` = (molten fluid, mB per UNIT of the batch); `inputs` are per UNIT too; `nonmetal` is per PART made. A unit is
# the metal one crafting recipe's worth of the part's metal cost where possible. Never Bronze/Steel/Blazesteel fluid
# blocks (Thermal gate), never Brass Funnels/Tunnels (a bulk Mechanical Crafting route with a mechanism exists), nothing
# with a mechanism in it; the Iron Smart Fluid Pipe is left out (see fabrication.md).
_MI, _MC, _MS = "createevenmorerecipes:molten_iron", "createevenmorerecipes:molten_copper", "createevenmorerecipes:molten_steel"
_ANDESITE, _KELP = "minecraft:andesite", "minecraft:dried_kelp"
_raw = {}


def raw_baseline(item):
    """Like `part_costs.baseline`, but every ingredient part is priced by ITS raw crafting cost too (not its cheapest
    route), so a recipe cannot use a Fabrication-made part and multiply it again: the cost of `item` made from nothing
    but raw metal by crafting-style routes and hammering."""
    if item in pc.BASE:
        return pc.BASE[item]
    if item in pc.NONMETAL or item.startswith("~"):
        return pc.nonmetal(item.lstrip("~"))
    if item in _raw:
        return _raw[item]
    best = None
    for kind, n, ings, _ in pc.CRAFT.get(item, ()):
        if kind in pc.NOT_BASELINE:
            continue
        total = pc.ZERO
        for ing, cnt in ings.items():
            total = total + raw_baseline(ing) * cnt
        per = total / n
        if best is None or (per.total(), per.misc_total()) < (best.total(), best.misc_total()):
            best = per
    for r in pc.routes(item, {"hammering"}):
        per = r.total / r.out
        if best is None or (per.total(), per.misc_total()) < (best.total(), best.misc_total()):
            best = per
    _raw[item] = best if best is not None else pc.nonmetal(item)
    return _raw[item]


def raw_target(item, target=CAP):
    """`target`, lowered so that the part is at most `target` times cheaper than its RAW crafting cost, not only than
    its baseline at the cheapest prices (`baseline` uses Fabrication-made ingredients, which would compound ratios)."""
    cheap, raw = pc.baseline(item).total(), raw_baseline(item).total()
    return min(F(target), F(target) * cheap / raw) if raw > 0 else F(target)


def cast(out, inputs, **kw):
    """A Die Caster Part whose target is held to the raw crafting cost (see `raw_target`)."""
    return Part(out, inputs, target=raw_target(out, F(5, 2)), **kw)


DIE_CASTING.parts += [
    # One Andesite Alloy's worth of molten iron (10 mB) + 1 Andesite -> 10 shafts (the ladder's top: crafting 4, saw 6, Extruder 8).
    cast("create:shaft", {_ANDESITE: 1}, fluid=(_MI, 10)),
    cast("create:fluid_pipe", {}, fluid=(_MC, 10)),
    cast("create:andesite_casing", {_ANDESITE: 1}, fluid=(_MI, 10)),
    cast("create:copper_casing", {}, fluid=(_MC, 90)),
    # Brass is mixed from 1 copper + 1 zinc ingot (2 brass ingots): molten copper + a Zinc Ingot.
    cast("create:brass_casing", {"create:zinc_ingot": 1}, fluid=(_MC, 90)),
    cast("create:railway_casing", {"create:zinc_ingot": 1}, nonmetal={"#c:plates/obsidian": 1}, fluid=(_MC, 90)),
    # Steel Casing: an Andesite Alloy (the casing's Andesite Casing without its wood) + molten Steel for the sheet.
    cast("createevenmorerecipes:steel_casing", {"create:andesite_alloy": 1}, fluid=(_MS, 90)),
    cast("create:fluid_tank", {}, nonmetal={"minecraft:barrel": 1}, fluid=(_MC, 180)),
    cast("create:item_vault", {}, nonmetal={"minecraft:barrel": 1}, fluid=(_MI, 180)),
    cast("create:fluid_valve", {"create:iron_sheet": 1}, fluid=(_MC, 67.5)),
    cast("create:mechanical_pump", {"create:cogwheel": 1}, fluid=(_MC, 67.5)),
    cast("create:smart_fluid_pipe", {"create:brass_sheet": 1, "create:electron_tube": 1}, fluid=(_MC, 67.5)),
    # This mod's Iron tier (iron sheet on top of Create's part); Bronze/Steel/Blazesteel ones are Thermal-gated.
    cast("createevenmorerecipes:iron_fluid_tank", {"create:iron_sheet": 1}, nonmetal={"minecraft:barrel": 1}, fluid=(_MC, 180)),
    cast("createevenmorerecipes:iron_fluid_valve", {"create:iron_sheet": 2}, fluid=(_MC, 67.5)),
    cast("createevenmorerecipes:iron_mechanical_pump", {"create:iron_sheet": 1, "create:cogwheel": 1}, fluid=(_MC, 67.5)),
    cast("create:andesite_funnel", {_ANDESITE: 1}, nonmetal={_KELP: F(1, 2)}, fluid=(_MI, 10)),
    cast("create:andesite_tunnel", {_ANDESITE: 1}, nonmetal={_KELP: 1}, fluid=(_MI, 10)),
    cast("minecraft:anvil", {}, fluid=(_MI, 100)),
    cast("minecraft:lantern", {}, nonmetal={"minecraft:torch": 1}, fluid=(_MI, 80)),
    cast("minecraft:soul_lantern", {}, nonmetal={"minecraft:soul_torch": 1}, fluid=(_MI, 80)),
]
MACHINES = [STAMPING, EXTRUDING, HOBBING, DIE_CASTING]
# stage hooks: each machine's stage appends its Parts to its list here, e.g.
#   STAMPING.parts += [Part(out="create:metal_bracket", inputs={...}, extra={"die": "createevenmorerecipes:plate_die"}), ...]

# --- Stamping Press (Iron, stage 1): four die families at 1.5x ----------------------------------------------------------
# One belt stack matches every ingredient (so each recipe has ONE metal item on the belt) and the press has ONE supply
# slot (so at most one secondary item: a recipe whose crafting needs two kinds keeps the dearer one). Every stamp has a
# 10% chance of an Offcut of its metal (Andesite Alloy is iron, so those drop Iron Offcuts).
# Dropped (and why): Create's Track (a sequenced assembly with a sleeper slab, nothing a press can stamp from a belt
# stack), the Powered / Detector / Activator Rail's SECOND secondary item (the stick / the redstone: the supply slot
# holds one kind, so powered rail takes the redstone, detector the pressure plate, activator the redstone torch).
OFFCUT = F(1, 10)
IRON_I, GOLD_I, COPPER_I, BRASS_I = "#c:ingots/iron", "#c:ingots/gold", "#c:ingots/copper", "#c:ingots/brass"
AA_ = "create:andesite_alloy"


def _stamp(die, strikes, out, inputs, metal="iron", nonmetal=None, supply=None):
    STAMPING.parts.append(Part(
        out=out, inputs=inputs, nonmetal=nonmetal or {}, supply=supply or {},
        offcut=("createevenmorerecipes:%s_offcuts" % metal, OFFCUT),
        extra={"die": "createevenmorerecipes:" + die, "processing_time": strikes}))


# Plate Die: plates and doors.
for _out, _in, _metal in (("create:metal_bracket", IRON_I, "iron"),
                          ("minecraft:heavy_weighted_pressure_plate", IRON_I, "iron"),
                          ("minecraft:light_weighted_pressure_plate", GOLD_I, "gold"),
                          ("minecraft:iron_door", IRON_I, "iron"), ("minecraft:iron_trapdoor", IRON_I, "iron"),
                          ("minecraft:copper_door", COPPER_I, "copper"), ("minecraft:copper_trapdoor", COPPER_I, "copper")):
    _stamp("plate_die", 1, _out, {_in: 1}, _metal)
# Frame Die: girders, bars, ladders and scaffolding.
_stamp("frame_die", 1, "create:metal_girder", {"#c:plates/iron": 1}, "iron", supply={AA_: 1})
_stamp("frame_die", 1, "minecraft:iron_bars", {IRON_I: 1})
for _mat, _in, _metal in (("andesite", AA_, "iron"), ("copper", COPPER_I, "copper"), ("brass", BRASS_I, "brass")):
    for _part in ("bars", "ladder", "scaffolding"):
        _stamp("frame_die", 1, "create:%s_%s" % (_mat, _part), {_in: 1}, _metal)
# Shell Die: drawn and pressed hollow shapes.
for _out in ("create:chute", "minecraft:bucket", "minecraft:cauldron", "minecraft:minecart"):
    _stamp("shell_die", 2, _out, {IRON_I: 1})
_stamp("shell_die", 2, "minecraft:hopper", {IRON_I: 1}, nonmetal={"minecraft:chest": 1})
# Rail Die: rails.
_stamp("rail_die", 1, "minecraft:rail", {IRON_I: 1}, nonmetal={"minecraft:stick": F(1, 16)})
_stamp("rail_die", 1, "minecraft:powered_rail", {GOLD_I: 1}, "gold", nonmetal={"minecraft:redstone": F(1, 6)})
_stamp("rail_die", 1, "minecraft:detector_rail", {IRON_I: 1}, nonmetal={"minecraft:stone_pressure_plate": F(1, 6)})
_stamp("rail_die", 1, "minecraft:activator_rail", {IRON_I: 1}, nonmetal={"minecraft:redstone_torch": F(1, 6)})


# --- Gear Hobber (Steel, stage 4) ------------------------------------------------------------------------------------
# Inputs are the crafting inputs of each part (shafts + planks for cogs, a casing + cogwheels for boxes). The Hob is not an
# ingredient. `processing_time` is in ticks at 16 RPM (half with Coolant).
_SHAFT, _COG, _ACASE, _SCASE = "create:shaft", "create:cogwheel", "create:andesite_casing", "createevenmorerecipes:steel_casing"
_PLANKS, _REDSTONE = "#minecraft:planks", "minecraft:redstone"


def _hob(out, inputs, nonmetal=None, time=100, **kw):
    return Part(out=out, inputs=inputs, nonmetal=nonmetal or {}, extra={"processing_time": time}, **kw)


HOBBING.parts += [
    _hob("create:cogwheel", {_SHAFT: 1}, {_PLANKS: 1}, time=60),
    _hob("create:large_cogwheel", {_COG: 1}, {_PLANKS: 1}, time=80),  # the "from a cogwheel" crafting route
    _hob("create:gearbox", {_ACASE: 1, _COG: 4}, time=120),
    _hob("create:vertical_gearbox", {_ACASE: 1, _COG: 4}, time=120),
    _hob("create:clutch", {_ACASE: 1, _SHAFT: 1}, {_REDSTONE: 1}),
    _hob("create:gearshift", {_ACASE: 1, _COG: 1}, {_REDSTONE: 1}),
    _hob("create:encased_chain_drive", {_ACASE: 1, "minecraft:iron_nugget": 3}),
    _hob("create:adjustable_chain_gearshift", {"create:encased_chain_drive": 1, "create:electron_tube": 1}),
    _hob("createevenmorerecipes:iron_gear", {"#c:plates/iron": 2}, time=80),
    _hob("createevenmorerecipes:bronze_gear", {"#c:plates/bronze": 2}, time=80),
    _hob("createevenmorerecipes:steel_gear", {"#c:plates/steel": 2}, time=80),
    _hob("createevenmorerecipes:steel_encased_shaft", {_SHAFT: 1, _SCASE: 1}),
    _hob("createevenmorerecipes:steel_encased_cogwheel", {_COG: 1, _SCASE: 1}),
    _hob("createevenmorerecipes:steel_encased_large_cogwheel", {"create:large_cogwheel": 1, _SCASE: 1}),
    _hob("minecraft:clock", {"minecraft:gold_ingot": 4}, {_REDSTONE: 1}),
    _hob("minecraft:compass", {"minecraft:iron_ingot": 4}, {_REDSTONE: 1}),
]


# --- Extruder (Bronze, stage 3): 2x; the Extruder adds 12.5% more items when lubricated (2.25x, under the 2.5x cap).
# One unit of `inputs` per batch; `processing_time` is in ticks at 16 RPM. Tiered pipes: crafting is 8 lower pipes + 1
# sheet for 8, so 8 lower pipes + 1 ingot (the same 9 nuggets) give 16 here.
_EX = {"processing_time": 80}
_T = "createevenmorerecipes:"
EXTRUDING.parts += [
    Part("create:shaft", {"create:andesite_alloy": 1}, extra=_EX),
    Part("create:piston_extension_pole", {"create:andesite_alloy": 1}, nonmetal={"#minecraft:planks": F(1, 4)}, extra=_EX),
    Part("create:fluid_pipe", {"minecraft:copper_ingot": 1}, extra=_EX),
    Part(_T + "iron_fluid_pipe", {"create:fluid_pipe": 8, "minecraft:iron_ingot": 1}, extra=_EX),
    Part(_T + "bronze_fluid_pipe", {_T + "iron_fluid_pipe": 8, "#c:ingots/bronze": 1}, extra=_EX),
    Part(_T + "steel_fluid_pipe", {_T + "bronze_fluid_pipe": 8, "#c:ingots/steel": 1}, extra=_EX),
    Part(_T + "blazesteel_fluid_pipe", {_T + "steel_fluid_pipe": 8, "#c:ingots/blazesteel": 1}, extra=_EX),
    Part(_T + "iron_rod", {"minecraft:iron_ingot": 1}, extra=_EX),
    Part(_T + "bronze_rod", {"#c:ingots/bronze": 1}, extra=_EX),
    Part(_T + "steel_rod", {"#c:ingots/steel": 1}, extra=_EX),
    Part(_T + "steel_wire", {"#c:ingots/steel": 1}, extra=_EX),
    Part(_T + "iron_nails", {"minecraft:iron_ingot": 1}, extra=_EX),
    Part(_T + "bronze_rivets", {"#c:ingots/bronze": 1}, extra=_EX),
    Part("minecraft:chain", {"minecraft:iron_ingot": 1}, extra=_EX),
    Part("minecraft:lightning_rod", {"minecraft:copper_ingot": 1}, extra=_EX),
    Part("minecraft:tripwire_hook", {"minecraft:iron_ingot": 1}, nonmetal={"minecraft:stick": F(1, 2), "#minecraft:planks": F(1, 2)}, extra=_EX),
    Part("create:belt_connector", {"minecraft:dried_kelp": 1}, extra=_EX),
]


# --- ingredient helpers ----------------------------------------------------------------------------------------------
def ing_json(key):
    return {"tag": key[1:]} if key.startswith("#") else {"item": key}


def ing_cost(key):
    if key.startswith("#"):
        tag = key[1:]
        c = pc.tag_cost(tag)
        if c is not None:
            return c
        it = pc.tag_item(tag)
        return pc.item_cost(it) if it else pc.nonmetal(key)
    return pc.item_cost(key)


def unit_cost(part):
    """Metal and non-metal cost of one UNIT of inputs (before offcuts), a V."""
    total = pc.ZERO
    for key, count in part.inputs.items():
        total = total + ing_cost(key) * count
    for key, count in part.supply.items():
        total = total + ing_cost(key) * count
    if part.fluid:
        total = total + pc.fluid_cost(part.fluid[0], part.fluid[1])
    return total


def offcut_value(part):
    if not part.offcut:
        return pc.ZERO
    return pc.result_value(part.offcut[0], 1, F(part.offcut[1]).limit_denominator(1000))


def _measure(v, use_metal):
    return v.total() if use_metal else v.misc_total()


def pick_batch(part, target, max_inputs=0):
    """(k, n, ratio): the smallest batch k of unit inputs whose ratio is <= target and within 10% of it. With
    `max_inputs` (the machine's ingredient entry limit) only batches that fit are tried; when none is within 10% the best
    one is used if it is at least 80% of the target (a warning says so), else the part cannot be made."""
    target = F(target)
    base = pc.baseline(part.out)
    use_metal = base.total() > 0
    cb = _measure(base, use_metal)
    assert cb > 0, "%s: no baseline cost" % part.out
    unit = unit_cost(part)
    u = _measure(unit, use_metal)
    assert u > 0, "%s: inputs cost nothing" % part.out
    ret = _measure(offcut_value(part), use_metal)
    best = None
    units = sum(part.inputs.values())
    limit = MAX_BATCH if not max_inputs else min(MAX_BATCH, int(max_inputs // units))
    assert limit >= 1, "%s: one unit already has more than %d ingredient entries" % (part.out, max_inputs)
    for k in range(1, limit + 1):
        cost = k * u - ret                    # what one run costs after the expected offcut
        if cost <= 0:
            continue
        n = math.floor(target * cost / cb)    # largest n with ratio = n * cb / cost <= target
        if n < 1:
            continue
        ratio = n * cb / cost
        if ratio >= target * WINDOW:
            return k, n, ratio
        if best is None or ratio > best[2]:
            best = (k, n, ratio)
    assert best is not None and (not max_inputs or best[2] >= target * F(4, 5)), \
        "%s: no batch (up to %d) makes parts at 80%% of the target, drop it" % (part.out, limit)
    print("WARNING: %s: no batch within 10%% of %s, using k=%d n=%d ratio %.3f" % (part.out, target, best[0], best[1], float(best[2])))
    return best


def recipe_json(machine, part, k, n):
    target = part.target or machine.target
    ingredients = []
    for key, count in part.inputs.items():
        ingredients += [ing_json(key)] * int(count * k)
    supply_items = {}  # stamping: the one secondary item goes in the press's supply slot, not on the belt
    if machine.dir == "stamping":
        for key, per_unit in part.supply.items():
            supply_items[key] = supply_items.get(key, 0) + int(per_unit * k)
        for key, per_part in part.nonmetal.items():
            supply_items[key] = supply_items.get(key, 0) + math.ceil(F(per_part) * n)
        assert len(supply_items) <= 1, "%s: a press has ONE supply slot, got %s" % (part.out, list(supply_items))
        assert all(c <= 64 for c in supply_items.values()), "%s: supply over 64" % part.out
        assert n <= 64, "%s: %d parts per run is over a stack" % (part.out, n)
    else:
        assert not part.supply, "%s: supply is for the Stamping Press" % part.out
        for key, per_part in part.nonmetal.items():
            ingredients += [ing_json(key)] * math.ceil(F(per_part) * n)
    results = [{"id": part.out, "count": n} if n != 1 else {"id": part.out}]
    if part.offcut:
        results.append({"id": part.offcut[0], "chance": float(part.offcut[1])})
    data = {"type": machine.type}
    data.update(part.extra)
    if part.fluid:  # Create 6 processing JSON: a fluid ingredient is an entry of "ingredients"
        ingredients.append({"type": "neoforge:single", "fluid": part.fluid[0], "amount": math.ceil(F(part.fluid[1]).limit_denominator(1000) * k)})
    data["ingredients"] = ingredients
    for key, count in supply_items.items():
        data["supply"] = ing_json(key)
        if count != 1:
            data["supply_count"] = count
    data["results"] = results
    return data


def offcut_recipes():
    """{path: text} of the Offcut recipes: 12 -> 1 ingot (heated compacting), 1 -> 5 mB molten (superheated mixing)."""
    out = {}
    for metal, (ingot, molten) in OFFCUTS.items():
        offcut = "createevenmorerecipes:%s_offcuts" % metal
        compact = {"type": "create:compacting", "heat_requirement": "heated",
                   "ingredients": [{"item": offcut}] * OFFCUTS_PER_INGOT, "results": [{"id": ingot}]}
        out[RECIPES / "compacting/fabrication" / ("%s_offcuts_to_ingot.json" % metal)] = json.dumps(compact, indent=2) + "\n"
        if molten:
            mix = {"type": "create:mixing", "heat_requirement": "superheated", "ingredients": [{"item": offcut}],
                   "results": [{"id": molten, "amount": OFFCUT_MOLTEN_MB}]}
            out[RECIPES / "mixing/fabrication" / ("%s_offcuts_to_molten.json" % metal)] = json.dumps(mix, indent=2) + "\n"
    return out


# --- writing ---------------------------------------------------------------------------------------------------------
def write_all():
    """Write every owned file, delete stale ones. Returns {path: text}."""
    wanted = {}
    for machine in MACHINES:
        names = set()
        for part in machine.parts:
            k, n, ratio = pick_batch(part, part.target or machine.target, machine.max_inputs)
            name = part.file_name()
            assert name not in names, "%s: duplicate recipe name %s" % (machine.dir, name)
            names.add(name)
            wanted[RECIPES / machine.dir / (name + ".json")] = json.dumps(recipe_json(machine, part, k, n), indent=2) + "\n"
    wanted.update(offcut_recipes())
    changed = False
    for path, text in wanted.items():
        if not path.exists() or path.read_text() != text:
            path.parent.mkdir(parents=True, exist_ok=True)
            path.write_text(text)
            changed = True
    for d in [m.dir for m in MACHINES] + EXTRA_OWNED_DIRS:
        folder = RECIPES / d
        if not folder.is_dir():
            continue
        for path in folder.rglob("*.json"):
            if path not in wanted and not _extra_owned(path):
                path.unlink()
                changed = True
        if not any(folder.iterdir()):
            folder.rmdir()
    pc.reload()
    return wanted, changed


def _extra_owned(path):
    return False  # the Offcut recipe writer (stage 1) registers its files here


# --- checks ----------------------------------------------------------------------------------------------------------
def fab_outputs():
    """Item ids that Fabrication recipes produce, plus every Offcut."""
    out = {p.out for m in MACHINES for p in m.parts}
    for d in pc.FAB_DIRS:
        base = RECIPES / d
        if base.is_dir():
            for path in base.rglob("*.json"):
                out |= {r[0] for r in pc.recipe_results(json.loads(path.read_text())) if not pc.is_metal_result(r[0])}
    out |= {i for i in pc.BASE if i.endswith("_offcuts")}
    return out


def check_ratios(errors):
    rows = []
    for item in pc.all_parts():
        base = pc.baseline(item)
        use_metal = base.total() > 0
        cb = _measure(base, use_metal)
        for r in pc.routes(item, set(pc.FAB_DIRS)):
            per = r.total / r.out
            cost = _measure(per, use_metal)
            ratio = cb / cost if cost > 0 else F(10 ** 6)
            ratio *= BONUS.get(r.kind, 1)
            rows.append((item, r.kind, r.source, ratio))
            if ratio > CAP:
                errors.append("ratio %.3f > 2.5: %s (%s)" % (float(ratio), item, r.source))
    return rows


def _consumed_returned(data):
    """(consumed V, returned V, has part input) of one recipe JSON, metal only."""
    consumed, has_part = pc.ZERO, False
    for alts in pc.recipe_inputs(data):
        cheapest_alt = min((pc._one_cost(a) for a in alts), key=lambda v: (v.total(), v.misc_total()))
        consumed = consumed + cheapest_alt
        for kind, ident, _ in alts:
            item = ident if kind == "item" else (pc.tag_item(ident) if kind == "tag" else None)
            if item and (pc.is_part(item) or item.endswith("_offcuts")):  # Offcut returns are counted like a part's
                has_part = True
    returned = pc.ZERO
    for item, count, chance, fl in pc.recipe_results(data):
        returned = returned + pc.result_value(item, count, chance, fl)
    return consumed.metal(), returned.metal(), has_part


def check_loops(errors):
    """No recipe turns a costed part back into more metal than it cost (per metal)."""
    count = 0
    for path in sorted(RECIPES.rglob("*.json")):
        data = json.loads(path.read_text())
        consumed, returned, has_part = _consumed_returned(data)
        if not has_part or not returned:
            continue
        count += 1
        for metal, amount in returned.items():
            if amount >= consumed.get(metal, F(0)):
                errors.append("LOOP: %s returns %s %s nuggets, its inputs are worth %s" % (
                    path.relative_to(RECIPES), pc._fmt(amount), metal, pc._fmt(consumed.get(metal, F(0)))))
    return count


def check_ore_inputs(errors):
    outs = fab_outputs()
    for folder in RECIPES.iterdir():
        if not folder.is_dir():
            continue
        for sub in ("ore", "refinery", "alloy", "gem"):
            base = folder / sub
            if not base.is_dir():
                continue
            for path in base.rglob("*.json"):
                for alts in pc.recipe_inputs(json.loads(path.read_text())):
                    for kind, ident, _ in alts:
                        item = ident if kind == "item" else (pc.tag_item(ident) if kind == "tag" else None)
                        if item in outs:
                            errors.append("ore line takes a Fabrication output: %s uses %s" % (path.relative_to(RECIPES), item))
    for path in DATA.rglob("tags/item/**/*.json"):
        try:
            text = path.read_text()
        except OSError:
            continue
        if "_offcuts" in text and ("nuggets" in path.as_posix() or path.parent.name == "nuggets"):
            errors.append("an Offcut is in a nugget tag: %s" % path.relative_to(DATA))


# --- output ----------------------------------------------------------------------------------------------------------
def print_yields(rows):
    print("\nPart yields (per item, nuggets; ratio = baseline / route)")
    print("%-50s %-9s %-14s %-10s %s" % ("part", "route", "baseline", "cheapest", "ratio"))
    for item, kind, source, ratio in sorted(rows):
        print("%-50s %-9s %-14s %-10s %.3f" % (item, kind, pc.baseline(item).metal() or "-", pc.cheapest(item).metal() or "-", float(ratio)))
    print("\nParts whose cheapest route is not their baseline (hammering, saw, bulk crafting, Fabrication):")
    for item in pc.all_parts():
        b, c = pc.baseline(item), pc.cheapest(item)
        if b.metal() != c.metal():
            print("  %-46s baseline %s -> cheapest %s" % (item, b.metal(), c.metal()))


def selftest():
    """The batch picker on parts of fabrication.md (nothing is written)."""
    cases = [
        ("shaft @ 2x", Part("create:shaft", {"create:andesite_alloy": 1}), F(2), (1, 8)),
        ("shaft @ 2.5x", Part("create:shaft", {"create:andesite_alloy": 1}), F(5, 2), (1, 10)),
        ("rail @ 1.5x", Part("minecraft:rail", {"minecraft:iron_ingot": 6}, nonmetal={"minecraft:stick": F(1, 16)}), F(3, 2), None),
        ("iron bars @ 1.5x", Part("minecraft:iron_bars", {"minecraft:iron_ingot": 1}), F(3, 2), None),
        ("chain @ 2x", Part("minecraft:chain", {"minecraft:iron_nugget": 8}), F(2), None),
    ]
    for label, part, target, expect in cases:
        k, n, ratio = pick_batch(part, target)
        print("%-18s batch %d -> %d parts, ratio %.3f (target %s)" % (label, k, n, float(ratio), target))
        assert ratio <= target and ratio >= target * WINDOW, label
        if expect:
            assert (k, n) == expect, (label, k, n)
        js = recipe_json(STAMPING, part, k, n)
        assert js["results"][0]["id"] == part.out
    print("selftest ok")


def main():
    ap = argparse.ArgumentParser()
    ap.add_argument("--yields", action="store_true", help="print the part / yield table")
    ap.add_argument("--selftest", action="store_true", help="run the batch picker on sample parts and exit")
    args = ap.parse_args()
    if args.selftest:
        selftest()
        return 0
    wanted, changed = write_all()
    errors = []
    rows = check_ratios(errors)
    checked = check_loops(errors)
    check_ore_inputs(errors)
    print("Fabrication recipes: %d written (%s), %d parts costed, %d recyclers checked for loops, %d Fabrication routes checked against the 2.5x cap."
          % (len(wanted), ", ".join("%s %d" % (m.dir, len(m.parts)) for m in MACHINES), len(pc.all_parts()), checked, len(rows)))
    if args.yields:
        print_yields(rows)
    if errors:
        print("\n%d violation(s):" % len(errors))
        for e in errors:
            print("  " + e)
        return 1
    print("OK: no loops, no ratio above 2.5, ore line clean." + ("  (recipes changed: rerun gen_salvage_recipes.py, then this script)" if changed else ""))
    return 0


if __name__ == "__main__":
    sys.exit(main())

#!/usr/bin/env python3
"""Generates the Fabrication machines' recipes and runs the loop checker.

Usage (from the repo root, stdlib only):

    python3 tools/fabrication/gen_fabrication_recipes.py            # write recipes, run the checks, exit 1 on a violation
    python3 tools/fabrication/gen_fabrication_recipes.py --yields   # also print the part / yield table
    python3 tools/fabrication/gen_fabrication_recipes.py --selftest # test the batch picker on sample parts, write nothing

Owns `recipe/{stamping,extruding,sand_casting,hobbing,die_casting,coiling}/` (and, from the Stamping stage, the Offcut recipes; list them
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
where ONE rule serves all four machines: the baseline is the part's CRAFTING recipe (hammering only for a part with no
crafting recipe) with every input at its own raw crafting cost, and this recipe's inputs are priced the same way
(`part_costs.baseline` / `raw_cost`; never the cheapest route, which only the loop checks use). Non-metal inputs scale with
the number of parts made, rounded up. Parts with no metal at all (belt connectors) are compared by their non-metal
inputs instead.

Checks (a violation prints a line and exits 1):
  1. every Fabrication recipe's ratio against the part's baseline is at most its machine's target (Stamping 1.5,
     Extruder 2, Sand Caster 2.1, Hobber 2.25, Die Caster 2.5) and with the machine's bonus (Extruder lubrication) at most 2.5 (the hard
     cap, offcuts and any other metal returned included);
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
#: The Part Yields JEI category reads this on the client; this script owns it (never hand-edit).
YIELDS_JSON = ROOT / "src/main/resources/assets/createevenmorerecipes/fabrication/yields.json"
MACHINE_IDS = {"stamping": "stamping_press", "extruding": "extruder", "sand_casting": "sand_caster", "hobbing": "gear_hobber", "die_casting": "die_caster", "coiling": "coil_winder"}
#: Crafting-table stand-ins in `part_costs.CRAFT` that are tags (or not real items) in game.
BASELINE_TAGS = {"minecraft:planks": "minecraft:planks", "minecraft:log": "minecraft:logs", "minecraft:wool": "minecraft:wool",
                 "minecraft:obsidian_sheet": "c:plates/obsidian"}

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
    # Brittle Cast Iron (Foundry F9a): the Trip Hammer cracks Cast Iron into these (never a part), so they compact back at a loss.
    "cast_iron": ("createevenmorerecipes:cast_iron_ingot", "createevenmorerecipes:molten_cast_iron"),
    "titanium": ("createevenmorerecipes:titanium_ingot", "createevenmorerecipes:molten_titanium"),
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
    flask: dict = field(default_factory=dict)  # Sand Caster: {item id: count} used ONCE per run whatever the batch (Casting Sand); never priced
    batch: int = 0                             # a fixed batch k (0 = let the batch picker choose)
    exempt: bool = False                       # a plastic / rubber part (no metal): exempt from the 2.5x ratio check

    def file_name(self):
        return self.name or self.out.split(":")[1]


@dataclass
class Machine:
    dir: str                                   # recipe/<dir>/, recipe type createevenmorerecipes:<dir>
    target: F                                  # the tier's target ratio
    parts: list = field(default_factory=list)
    max_inputs: int = 0                        # most item ingredient entries a recipe may have (0 = no limit; Stamping: 9)
    window: F = WINDOW                         # the picked ratio is at least this fraction of the target

    @property
    def type(self):
        return "createevenmorerecipes:" + self.dir


# --- the tables: one per machine, filled by the machine's stage ------------------------------------------------------
STAMPING = Machine("stamping", F(3, 2), max_inputs=9)        # Iron: Stamping Press (+ Parallel, Routed)
EXTRUDING = Machine("extruding", F(2))         # Bronze: Extruder (lubrication adds expected +12.5% on top, not in the recipe)
SAND_CASTING = Machine("sand_casting", F(21, 10), window=F(19, 20))  # Cast Iron: Sand Caster (molten Cast Iron / Steel + 1 Casting Sand per run)
HOBBING = Machine("hobbing", F(9, 4))          # Steel: Gear Hobber
DIE_CASTING = Machine("die_casting", F(5, 2))  # Blazesteel: Die Caster (the cap)
COILING = Machine("coiling", F(2))             # Hardware: Coil Winder (wire and springs)

# --- Die Caster (stage 5): molten metal + up to 2 item types -> parts at 2.5x --------------------------------------------
# `fluid` = (molten fluid, mB per UNIT of the batch); `inputs` are per UNIT too; `nonmetal` is per PART made. A unit is
# the metal one crafting recipe's worth of the part's metal cost where possible. Never Bronze/Steel/Blazesteel fluid
# blocks (Thermal gate), never Brass Funnels/Tunnels (a bulk Mechanical Crafting route with a mechanism exists), nothing
# with a mechanism in it; the Iron Smart Fluid Pipe is left out (see fabrication.md).
_MI, _MC, _MS = "createevenmorerecipes:molten_iron", "createevenmorerecipes:molten_copper", "createevenmorerecipes:molten_steel"
_MB, _MTI = "createevenmorerecipes:molten_bronze", "createevenmorerecipes:molten_titanium"
_T = "createevenmorerecipes:"
_ANDESITE, _KELP = "minecraft:andesite", "minecraft:dried_kelp"
DIE_CASTING.parts += [
    # One Andesite Alloy's worth of molten iron (10 mB) + 1 Andesite -> 10 shafts (the ladder's top: crafting 4, saw 6, Extruder 8).
    Part("create:shaft", {_ANDESITE: 1}, fluid=(_MI, 10)),
    Part("create:fluid_pipe", {}, fluid=(_MC, 10)),
    Part("create:andesite_casing", {_ANDESITE: 1}, fluid=(_MI, 10)),
    Part("create:copper_casing", {}, fluid=(_MC, 90)),
    # Brass is mixed from 1 copper + 1 zinc ingot (2 brass ingots): molten copper + a Zinc Ingot.
    Part("create:brass_casing", {"create:zinc_ingot": 1}, fluid=(_MC, 90)),
    Part("create:railway_casing", {"create:zinc_ingot": 1}, nonmetal={"#c:plates/obsidian": 1}, fluid=(_MC, 90)),
    # Steel Casing: an Andesite Alloy (the casing's Andesite Casing without its wood) + molten Steel for the sheet.
    Part("createevenmorerecipes:steel_casing", {"create:andesite_alloy": 1}, fluid=(_MS, 90)),
    Part("createevenmorerecipes:titanium_casing", {"create:andesite_alloy": 1}, fluid=(_MTI, 90)),
    Part("create:fluid_tank", {}, nonmetal={"minecraft:barrel": 1}, fluid=(_MC, 180)),
    Part("create:item_vault", {}, nonmetal={"minecraft:barrel": 1}, fluid=(_MI, 180)),
    Part("create:fluid_valve", {"create:iron_sheet": 1}, fluid=(_MC, 67.5)),
    Part("create:mechanical_pump", {"create:cogwheel": 1}, fluid=(_MC, 67.5)),
    Part("create:smart_fluid_pipe", {"create:brass_sheet": 1, "create:electron_tube": 1}, fluid=(_MC, 67.5)),
    # This mod's Iron tier (iron sheet on top of Create's part); Bronze/Steel/Blazesteel ones are Thermal-gated.
    Part("createevenmorerecipes:iron_fluid_tank", {"create:iron_sheet": 1}, nonmetal={"minecraft:barrel": 1}, fluid=(_MC, 180)),
    Part("createevenmorerecipes:iron_fluid_valve", {"create:iron_sheet": 2}, fluid=(_MC, 67.5)),
    Part("createevenmorerecipes:iron_mechanical_pump", {"create:iron_sheet": 1, "create:cogwheel": 1}, fluid=(_MC, 67.5)),
    Part("create:andesite_funnel", {_ANDESITE: 1}, nonmetal={_KELP: F(1, 2)}, fluid=(_MI, 10)),
    Part("create:andesite_tunnel", {_ANDESITE: 1}, nonmetal={_KELP: 1}, fluid=(_MI, 10)),
    # Hardware parts: a bushing / ball bearing cast from one plate's worth of molten Bronze / Steel.
    Part(_T + "bronze_bushing", {}, fluid=(_MB, 10)),
    Part(_T + "steel_ball_bearing", {}, fluid=(_MS, 10)),
    Part("minecraft:anvil", {}, fluid=(_MI, 100)),
    Part("minecraft:lantern", {}, nonmetal={"minecraft:torch": 1}, fluid=(_MI, 80)),
    Part("minecraft:soul_lantern", {}, nonmetal={"minecraft:soul_torch": 1}, fluid=(_MI, 80)),
]
MACHINES = [STAMPING, EXTRUDING, SAND_CASTING, HOBBING, DIE_CASTING, COILING]

# Fluid Expansion F8a: plastics and rubber. No metal, so the 2.5x part cap does not apply (`exempt`, `target` is the
# parts per unit input): Polyethylene -> Plastic Sheet, Rubber -> Rubber Gasket, Bakelite Resin -> Bakelite Sheet (Stamping
# Press, Plate Die), PVC Resin -> 8 PVC Pipe and Rubber -> Hose (Extruder).
STAMPING.parts += [
    Part(_T + "plastic_sheet", {_T + "polyethylene_pellets": 1}, target=F(2), exempt=True, batch=1,
         extra={"die": _T + "plate_die", "processing_time": 1}),
    Part(_T + "rubber_gasket", {_T + "rubber": 1}, target=F(2), exempt=True, batch=1,
         extra={"die": _T + "plate_die", "processing_time": 1}),
    Part(_T + "bakelite_sheet", {_T + "bakelite_resin": 1}, target=F(2), exempt=True, batch=1,
         extra={"die": _T + "plate_die", "processing_time": 1}),
]
EXTRUDING.parts += [
    Part(_T + "pvc_pipe", {_T + "pvc_resin": 1}, target=F(8), exempt=True, batch=1, extra={"processing_time": 80}),
    Part(_T + "hose", {_T + "rubber": 1}, target=F(2), exempt=True, batch=1, extra={"processing_time": 80}),
]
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


# Small Parts: propellers and brass hands (whisks only on the Extruder: their 7 ingredients a unit do not fit a belt stack
# of 9). No Offcut: it would push the only batch that fits (8 sheets + 2 alloy -> 3) over 1.5x.
STAMPING.parts += [
    Part(out="create:propeller", inputs={"create:iron_sheet": 4}, supply={AA_: 1}, extra={"die": _T + "plate_die", "processing_time": 2}),
    Part(out="create:brass_hand", inputs={"create:brass_sheet": 4}, supply={AA_: 1}, extra={"die": _T + "plate_die", "processing_time": 2}),
]


# Infrastructure decor (I11): Bronze and Steel plating, doors, trapdoors, shutter and bars. No Offcut (there is no Bronze or
# Steel Offcut), the ingot is the unit and the picker finds the batch at the press's 1.5x. Plate Die: plating, doors,
# trapdoors; Frame Die: bars and the shutter.
for _mat in ("bronze", "steel"):
    _ing = "#createevenmorerecipes:gated/ingots/" + _mat
    for _out, _die in (("riveted_bronze_plating" if _mat == "bronze" else "steel_plating", "plate_die"),
                       (_mat + "_door", "plate_die"), (_mat + "_trapdoor", "plate_die"), (_mat + "_bars", "frame_die")):
        STAMPING.parts.append(Part(out=_T + _out, inputs={_ing: 1}, extra={"die": _T + _die, "processing_time": 1}))
STAMPING.parts.append(Part(out=_T + "steel_shutter", inputs={"#createevenmorerecipes:gated/ingots/steel": 1}, extra={"die": _T + "frame_die", "processing_time": 1}))
for _out, _die in (("titanium_plating", "plate_die"), ("titanium_door", "plate_die"),
                   ("titanium_catwalk", "plate_die"), ("titanium_bars", "frame_die")):
    STAMPING.parts.append(Part(out=_T + _out, inputs={"#createevenmorerecipes:gated/ingots/titanium": 1},
                               offcut=(_T + "titanium_offcuts", OFFCUT),
                               extra={"die": _T + _die, "processing_time": 1}))


# Millworks (M11): Shell Die for the Steel Chute and Pneumatic Tube, Frame Die for the Pallet Rack. One ingot a unit, no Offcut.
STAMPING.parts += [
    Part(out=_T + "steel_chute", inputs={"#createevenmorerecipes:gated/ingots/steel": 1}, extra={"die": _T + "shell_die", "processing_time": 1}),
    Part(out=_T + "pneumatic_tube", inputs={"#createevenmorerecipes:gated/ingots/bronze": 1}, nonmetal={"minecraft:glass": F(1, 6)},
         extra={"die": _T + "shell_die", "processing_time": 1}),
    Part(out=_T + "pallet_rack", inputs={"#createevenmorerecipes:gated/ingots/steel": 1}, nonmetal={"#minecraft:wooden_slabs": F(1, 2)},
         extra={"die": _T + "frame_die", "processing_time": 1}),
]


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
    _hob("createevenmorerecipes:bronze_gear", {"#createevenmorerecipes:gated/plates/bronze": 2}, time=80),
    _hob("createevenmorerecipes:steel_gear", {"#createevenmorerecipes:gated/plates/steel": 2}, time=80),
    _hob("createevenmorerecipes:titanium_gear", {"#createevenmorerecipes:gated/plates/titanium": 2}, time=80),
    _hob("createevenmorerecipes:brass_gear", {"#c:plates/brass": 2}, time=80),
    _hob("createevenmorerecipes:steel_encased_shaft", {_SHAFT: 1, _SCASE: 1}),
    _hob("createevenmorerecipes:steel_encased_cogwheel", {_COG: 1, _SCASE: 1}),
    _hob("createevenmorerecipes:steel_encased_large_cogwheel", {"create:large_cogwheel": 1, _SCASE: 1}),
    _hob("createevenmorerecipes:titanium_encased_shaft", {_SHAFT: 1, _T + "titanium_casing": 1}),
    _hob("createevenmorerecipes:titanium_encased_cogwheel", {_COG: 1, _T + "titanium_casing": 1}),
    _hob("createevenmorerecipes:titanium_encased_large_cogwheel", {"create:large_cogwheel": 1, _T + "titanium_casing": 1}),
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
    Part(_T + "bronze_fluid_pipe", {_T + "iron_fluid_pipe": 8, "#createevenmorerecipes:gated/ingots/bronze": 1}, extra=_EX),
    Part(_T + "cast_iron_fluid_pipe", {_T + "bronze_fluid_pipe": 8, "#createevenmorerecipes:gated/ingots/cast_iron": 1}, extra=_EX),
    Part(_T + "steel_fluid_pipe", {_T + "cast_iron_fluid_pipe": 8, "#createevenmorerecipes:gated/ingots/steel": 1}, extra=_EX),
    Part(_T + "titanium_fluid_pipe", {_T + "steel_fluid_pipe": 8, "#createevenmorerecipes:gated/ingots/titanium": 1}, extra=_EX),
    Part(_T + "blazesteel_fluid_pipe", {_T + "titanium_fluid_pipe": 8, "#createevenmorerecipes:gated/ingots/blazesteel": 1}, extra=_EX),
    Part(_T + "iron_rod", {"minecraft:iron_ingot": 1}, extra=_EX),
    Part(_T + "bronze_rod", {"#createevenmorerecipes:gated/ingots/bronze": 1}, extra=_EX),
    Part(_T + "steel_rod", {"#createevenmorerecipes:gated/ingots/steel": 1}, extra=_EX),
    Part(_T + "titanium_rod", {"#createevenmorerecipes:gated/ingots/titanium": 1}, extra=_EX),
    Part(_T + "steel_wire", {"#createevenmorerecipes:gated/ingots/steel": 1}, extra=_EX),
    Part(_T + "iron_nails", {"minecraft:iron_ingot": 1}, extra=_EX),
    Part(_T + "bronze_rivets", {"#createevenmorerecipes:gated/ingots/bronze": 1}, extra=_EX),
    Part(_T + "steel_bolts", {"#createevenmorerecipes:gated/ingots/steel": 1}, extra=_EX),
    Part(_T + "titanium_bolts", {"#createevenmorerecipes:gated/ingots/titanium": 1}, extra=_EX),
    Part("minecraft:chain", {"minecraft:iron_ingot": 1}, extra=_EX),
    Part("minecraft:lightning_rod", {"minecraft:copper_ingot": 1}, extra=_EX),
    Part("minecraft:tripwire_hook", {"minecraft:iron_ingot": 1}, nonmetal={"minecraft:stick": F(1, 2), "#minecraft:planks": F(1, 2)}, extra=_EX),
    Part("create:belt_connector", {"minecraft:dried_kelp": 1}, extra=_EX),
    Part("create:propeller", {"create:iron_sheet": 4, "create:andesite_alloy": 1}, extra=_EX),
    Part("create:whisk", {"create:iron_sheet": 5, "create:andesite_alloy": 2}, extra=_EX),
    Part("create:brass_hand", {"create:brass_sheet": 4, "create:andesite_alloy": 1}, extra=_EX),
]

# Infrastructure decor (I11): chains of the three metals, the Steel I-Beam and the Pipe Rack, one ingot a unit.
EXTRUDING.parts += [
    Part(_T + "bronze_chain", {"#createevenmorerecipes:gated/ingots/bronze": 1}, extra=_EX),
    Part(_T + "steel_chain", {"#createevenmorerecipes:gated/ingots/steel": 1}, extra=_EX),
    Part(_T + "cast_iron_chain", {"#createevenmorerecipes:gated/ingots/cast_iron": 1}, extra=_EX),
    Part(_T + "steel_i_beam", {"#createevenmorerecipes:gated/ingots/steel": 1}, extra=_EX),
    Part(_T + "pipe_rack", {"#createevenmorerecipes:gated/ingots/steel": 1}, extra=_EX),
]


# --- Sand Caster (Foundry, Cast Iron tier): molten Cast Iron / Steel + 1 Casting Sand per run -> parts at 2.1x ---------------
# `fluid` = (molten fluid, mB per UNIT of the batch); `nonmetal` is per PART made; `flask` is used once per run and is
# never priced (Casting Sand carries no metal). Cast Iron is priced as iron (part_costs), the Cast Iron Gear's baseline as
# the Iron Gear's (2 sheets), so the Gear is exactly 2.1x by construction: 1800 mB (20 x 90) -> 21 gears. Parts only: no
# ingot, nugget, sheet or block, no mechanism, nothing Thermal-gated that does not contain Cast Iron. Processing time is
# in ticks at 16 RPM.
_MCI = "createevenmorerecipes:molten_cast_iron"
_SAND = {"createevenmorerecipes:casting_sand": 1}
_SC = {"processing_time": 100}
SAND_CASTING.parts += [
    Part(_T + "cast_iron_gear", {}, fluid=(_MCI, 90), flask=_SAND, batch=20, extra=_SC),
    Part(_T + "cast_iron_flange", {}, fluid=(_MCI, 10), flask=_SAND, extra=_SC),
    # Wooden patterns: the planks are the pattern wood, one per cogwheel / two per large cogwheel as in crafting.
    Part("create:cogwheel", {}, nonmetal={"#minecraft:planks": 1}, fluid=(_MCI, 10), flask=_SAND, extra=_SC),
    Part("create:large_cogwheel", {}, nonmetal={"#minecraft:planks": 2}, fluid=(_MCI, 10), flask=_SAND, extra=_SC),
    Part("minecraft:cauldron", {}, fluid=(_MCI, 10), flask=_SAND, extra=_SC),
    Part(_T + "steel_gear", {}, fluid=(_MS, 90), flask=_SAND, batch=20, extra=_SC),
    Part(_T + "titanium_gear", {}, fluid=(_MTI, 90), flask=_SAND, batch=20, extra=_SC),
    # Steel Casing: an Andesite Alloy (the casing's Andesite Casing without its wood, as in the Die Caster) + molten Steel.
    Part(_T + "steel_casing", {"create:andesite_alloy": 1}, fluid=(_MS, 90), flask=_SAND, extra=_SC),
    Part(_T + "titanium_casing", {"create:andesite_alloy": 1}, fluid=(_MTI, 90), flask=_SAND, extra=_SC),
]

# Infrastructure decor (I11): Cast Iron checker plate, pillar, bollard and door, cast from molten Cast Iron (an ingot's 90 mB a unit).
SAND_CASTING.parts += [
    Part(_T + n, {}, fluid=(_MCI, 90), flask=_SAND, extra=_SC)
    for n in ("cast_iron_checker_plate", "cast_iron_pillar", "cast_iron_bollard", "cast_iron_door")
]

# Millworks (M11): the Brazier (7 ingots' worth in crafting, 3.5 here) and the Semaphore Signal (3 ingots' worth, 1.5 here).
SAND_CASTING.parts += [
    Part(_T + "brazier", {}, fluid=(_MCI, 315), flask=_SAND, extra=_SC),
    Part(_T + "semaphore_signal", {}, nonmetal={"minecraft:redstone_torch": 1}, fluid=(_MCI, 135), flask=_SAND, extra=_SC),
]


# --- Coil Winder (Hardware): wire and springs at 2x; `processing_time` in ticks at 16 RPM ---------------------------------
COILING.parts += [
    Part(_T + "copper_wire", {"#c:ingots/copper": 1}, extra={"processing_time": 80}),
    Part(_T + "gold_wire", {"#c:ingots/gold": 1}, extra={"processing_time": 80}),
    Part(_T + "red_alloy_wire", {"#createevenmorerecipes:gated/ingots/red_alloy": 1}, extra={"processing_time": 80}),  # Redstone R8
    Part(_T + "iron_spring", {_T + "iron_rod": 2}, extra={"processing_time": 100}),
    Part(_T + "steel_spring", {_T + "steel_wire": 2}, extra={"processing_time": 100}),
    Part(_T + "titanium_spring", {_T + "titanium_rod": 2}, extra={"processing_time": 100}),
]


# --- ingredient helpers ----------------------------------------------------------------------------------------------
def ing_json(key):
    return {"tag": key[1:]} if key.startswith("#") else {"item": key}


def ing_cost(key):
    """Raw crafting cost of an input (tags: the metal or the part they stand for). Inputs are priced raw, like the
    baseline, so a recipe's ratio does not depend on how cheaply another Fabrication machine makes its inputs."""
    if key.startswith("#"):
        tag = key[1:]
        c = pc.tag_cost(tag)
        if c is not None:
            return c
        it = pc.tag_item(tag)
        return pc.raw_cost(it) if it else pc.nonmetal(key)
    return pc.raw_cost(key)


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


def pick_batch(part, target, max_inputs=0, window=WINDOW):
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
    for k in ([part.batch] if part.batch else range(1, limit + 1)):
        cost = k * u - ret                    # what one run costs after the expected offcut
        if cost <= 0:
            continue
        n = math.floor(target * cost / cb)    # largest n with ratio = n * cb / cost <= target
        if n < 1:
            continue
        ratio = n * cb / cost
        if ratio >= target * window or part.batch:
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
    for key, count in part.flask.items():
        ingredients += [ing_json(key)] * int(count)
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
            k, n, ratio = pick_batch(part, part.target or machine.target, machine.max_inputs, machine.window)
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
    """True for a file another generator writes inside one of our machine directories (never delete those)."""
    parts = path.relative_to(RECIPES).parts
    return parts[:2] in (("sand_casting", "fluids"), ("stamping", "fluids3"), ("stamping", "fluids4"))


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


def route_ratio(item, r):
    """Ratio of one Fabrication Route (priced raw, see `part_costs.raw_json_routes`) against the baseline, no bonus."""
    base = pc.baseline(item)
    use_metal = base.total() > 0
    cost = _measure(r.total / r.out, use_metal)
    return _measure(base, use_metal) / cost if cost > 0 else F(10 ** 6)


def check_ratios(errors):
    """Every Fabrication route: ratio <= its machine's target (the Part's own when set), and with the machine's bonus
    <= 2.5. The ONE baseline for every machine is `part_costs.baseline` (raw crafting cost)."""
    targets = {}
    for machine in MACHINES:
        for part in machine.parts:
            targets["%s/%s.json" % (machine.dir, part.file_name())] = part.target or machine.target
    rows = []
    exempt = {p.out for m in MACHINES for p in m.parts if p.exempt}
    for item in pc.all_parts():
        if item in exempt:
            continue
        for r in pc.raw_json_routes(item, set(pc.FAB_DIRS)):
            plain = route_ratio(item, r)
            ratio = plain * BONUS.get(r.kind, 1)
            rows.append((item, r.kind, r.source, ratio))
            if plain > targets.get(r.source, CAP):
                errors.append("ratio %.3f > its machine's target %s: %s (%s)" % (float(plain), targets.get(r.source), item, r.source))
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


# --- yields.json (the Part Yields JEI category) ------------------------------------------------------------------------
def _num(x):
    x = F(x)
    return int(x) if x.denominator == 1 else round(float(x), 3)


def _baseline_input(kind, ident, count):
    if kind == "item" and ident in BASELINE_TAGS:
        kind, ident = "tag", BASELINE_TAGS[ident]
    return {kind: ident, "count": _num(count)}


def _recipe_inputs_json(data):
    """The machine recipe's item inputs (repeated entries merged, the supply item included) and its fluid, for the page."""
    items, fluid = {}, None
    for ing in data.get("ingredients", []):
        if "fluid" in ing:
            fluid = {"id": ing["fluid"], "amount": ing.get("amount", 1000)}
            continue
        key = ("item", ing["item"]) if "item" in ing else ("tag", ing["tag"])
        items[key] = items.get(key, 0) + 1
    if "supply" in data:
        sup = data["supply"]
        key = ("item", sup["item"]) if "item" in sup else ("tag", sup["tag"])
        items[key] = items.get(key, 0) + data.get("supply_count", 1)
    return [{k: ident, "count": c} for (k, ident), c in items.items()], fluid


def yields_json(rows):
    """The text of yields.json: one entry per Fabrication recipe (machine order, then recipe id), deterministic."""
    entries = []
    for item, kind, source, ratio in rows:
        data = json.loads((RECIPES / source).read_text())
        out = data["results"][0]
        route = pc.baseline_route(item)
        if route is None:
            continue
        b_kind, b_out, b_inputs = route
        entry = {
            "machine": MACHINE_IDS[kind],
            "recipe": "%s:%s" % (pc.MODID, source[:-len(".json")]),
            "output": {"id": out["id"], "count": out.get("count", 1)},
            "inputs": _recipe_inputs_json(data)[0],
            "baseline": {"kind": b_kind, "output_count": _num(b_out),
                         "inputs": [_baseline_input(*i) for i in b_inputs if not i[1].startswith("~")]},
            "ratio": round(float(ratio / BONUS.get(kind, 1)), 3),
        }
        if _recipe_inputs_json(data)[1]:
            entry["fluid"] = _recipe_inputs_json(data)[1]
        if kind in BONUS:
            entry["ratio_lubricated"] = round(float(ratio), 3)
        entries.append(entry)
    order = list(MACHINE_IDS.values())
    entries.sort(key=lambda e: (order.index(e["machine"]), e["recipe"]))
    return json.dumps({"entries": entries}, indent=2) + "\n"


def write_yields(rows):
    """Write yields.json; True when it changed."""
    text = yields_json(rows)
    if YIELDS_JSON.exists() and YIELDS_JSON.read_text() == text:
        return False
    YIELDS_JSON.parent.mkdir(parents=True, exist_ok=True)
    YIELDS_JSON.write_text(text)
    return True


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
    write_yields(rows)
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

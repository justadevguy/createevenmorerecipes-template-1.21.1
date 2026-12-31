#!/usr/bin/env python3
"""Generates the ore refining recipes under src/main/resources/data/createevenmorerecipes/recipe/<type>/ore/ and
<type>/refinery/, <type>/alloy/ and <type>/gem/ (the chemicals and slag blocks of ore_processing/Refinery.java).

Usage (from the repo root):

    python3 tools/gen_ore_recipes.py

THE OUTPUT IS GENERATED: do not hand-edit the JSON under any recipe/<type>/ore/ or recipe/<type>/refinery/ directory.
Edit this script (the METALS table or a step function) and run it again. Every run rewrites every file it owns and
deletes any .json in an ore/ or refinery/ directory that it did not write, so removing a recipe here removes the file.

Standard library only. The ore line (see CLAUDE.md, "Ore Refining"), per metal:

    grind        milling      crushed ore -> Ore Dust (+ a chance for a second one)
    leach        mixing       3 dust + water (lava for netherite) -> Dirty Slurry
    clarify      mixing       Dirty Slurry + flux -> Clean Slurry + byproducts + Slag
    centrifuge   centrifuging Dirty Slurry -> 75% Clean Slurry + Tailings + first byproduct (no flux, no slag)
    precipitate  compacting   Clean Slurry -> Crystal
    grow         mixing       Crystal + Clean Slurry (superheated) -> more Crystals
    smelt/blast  smelting, blasting   dust, concentrate (not netherite) or crystal -> ingot (one recipe per mod for modded
                                      metals)
    melt         melting      crystal -> ingot + chance (Bulk Melting fan)
    flux         fluxing      crystal -> ingot + larger chance (Bulk Fluxing fan)
    pressure_dissolve, pure_growth   autoclaving   the Autoclave's two metal steps (see Pure tier below); the Pure
                                      growth (Ultra heat) is what brings every metal to exactly 10x, the hard cap

After writing, tools/ore_yields.py loads the generated JSON and models the yields (core = main line, full = with
Flawless Crystals, Tailings reclamation and slag): it enforces the 10x cap (YIELD_CAP) on every metal and gem, a rank
check that no recipe turns a key into a lower-rank key of the same metal/gem/alloy (no loops), and the Blazesteel
Ultra-heat gate, and it rewrites the JEI ladder numbers in en_us.json. Failed checks exit 1; `--yields` prints every
metal's ladder and every alloy ratio. See that module's docstring (it also says how to add a ladder row).

Adding a step: write a function that calls write(type, name, obj) (and cond() for conditions), then call it from
main(). Refinery recipes use write(..., sub=REFINERY) and live in the "Refinery" section below. Adding a metal: add a Metal(...) to METALS. Adding a one-off: write it in one_offs().
"""

import json
import sys
from pathlib import Path

import ore_yields

ROOT = Path(__file__).resolve().parent.parent
RECIPES = ROOT / "src/main/resources/data/createevenmorerecipes/recipe"
MOD = "createevenmorerecipes"
LANG = ROOT / "src/main/resources/assets/createevenmorerecipes/lang/en_us.json"

# The directories this script owns under each recipe type, and every file written this run as (type, sub, name);
# used to delete stale files afterwards.
ORE = "ore"
REFINERY = "refinery"
ALLOY = "alloy"
# Metals whose recipes take our private gated/ tags, so other mods' Steel, Bronze, ... can't skip the gates.
GATED_METALS = ("steel", "bronze", "cast_iron", "blazesteel", "galvanized_iron", "hardened_steel", "red_alloy")
GEM = "gem"
OWNED_DIRS = (ORE, REFINERY, ALLOY, GEM)
_written = set()


# --------------------------------------------------------------------------------------------------------------------
# Metal table
# --------------------------------------------------------------------------------------------------------------------

class Metal:
    """One ore line.

    id          metal id: item ids are <id>_ore_dust, <id>_crystal, <id>_slurry, dirty_<id>_slurry
    ingot       output of smelting / melting / fluxing for vanilla-ish metals: a single item id (no mod condition)
    ingots      for modded metals: {mod id: ingot item id}; one recipe per mod, gated on mod_loaded
    modded      gate every recipe on c:raw_materials/<id> being non-empty (Create's compat crushed ore condition)
    crushed     the item milled into dust
    mill_extra  chance of the second dust from grinding
    leach       (dust count, fluid id, amount mB, heat requirement)
    leach_extra the leach byproduct (item id, chance)
    flux_item   clarify reagent, as a recipe ingredient
    byproducts  clarify results after the slurry: (item id, count or None, chance or None)
    slurry_mb   Clean Slurry per Crystal when precipitating
    grow        (slurry mB, crystals produced) for growth
    melt_chance / flux_chance   chance of the bonus ingot from Bulk Melting / Bulk Fluxing
    trace       metal id of the Ore Dust that Pure Crystals sometimes shed (see centrifuge_pure)
    trace_fallback   metal id of the dust used instead when `trace` is modded and absent (None: no trace then)
    dissolve_tailings   Tailings (mB) left by dissolving a crystal
    pure_melt / pure_flux   chance of a second ingot from a Pure Crystal in Bulk Melting / Fluxing
    flawless_melt   (ingot count, chance of one more) from a Flawless Crystal in Bulk Melting
    flawless_flux   ingot count from a Flawless Crystal in Bulk Fluxing
    molten      (mB of molten metal from a Pure Crystal, from a Flawless Crystal); 90 mB is one ingot
    casts       {shape: item id} of what the molds make; modded metals only cast ingots (see METALS)
    """

    def __init__(self, id, *, ingot=None, ingots=None, modded=False, crushed=None, mill_extra=0.5,
                 leach=(3, "minecraft:water", 1000, "heated"), leach_extra=("minecraft:gravel", 0.25),
                 flux_item=None, byproducts=(), slurry_mb=250, grow=(500, 4),
                 melt_chance=0.25, flux_chance=0.5, trace=None, trace_fallback=None, dissolve_tailings=50,
                 pure_melt=0.5, pure_flux=0.75, flawless_melt=(2, 0.5), flawless_flux=3,
                 molten=(180, 270), casts=None):
        self.id = id
        self.ingot = ingot
        self.ingots = ingots
        self.modded = modded
        self.crushed = crushed or "create:crushed_raw_" + id
        self.mill_extra = mill_extra
        self.leach = leach
        self.leach_extra = leach_extra
        self.flux_item = flux_item or {"tag": MOD + ":flux"}
        self.byproducts = byproducts
        self.slurry_mb = slurry_mb
        self.grow = grow
        self.melt_chance = melt_chance
        self.flux_chance = flux_chance
        self.trace = trace
        self.trace_fallback = trace_fallback
        self.dissolve_tailings = dissolve_tailings
        self.pure_melt = pure_melt
        self.pure_flux = pure_flux
        self.flawless_melt = flawless_melt
        self.flawless_flux = flawless_flux
        self.molten_mb = molten
        self.casts = casts

    @property
    def dust(self):
        return MOD + ":" + self.id + "_ore_dust"

    @property
    def concentrate(self):
        return MOD + ":" + self.id + "_concentrate"

    @property
    def crystal(self):
        return MOD + ":" + self.id + "_crystal"

    @property
    def slurry(self):
        return MOD + ":" + self.id + "_slurry"

    @property
    def dirty_slurry(self):
        return MOD + ":dirty_" + self.id + "_slurry"

    @property
    def pure_slurry(self):
        return MOD + ":pure_" + self.id + "_slurry"

    @property
    def pure_crystal(self):
        return MOD + ":pure_" + self.id + "_crystal"

    @property
    def flawless_crystal(self):
        return MOD + ":flawless_" + self.id + "_crystal"

    @property
    def molten(self):
        return MOD + ":molten_" + self.id

    def ingot_variants(self):
        """(file name suffix, mod id or None, ingot item id) for every ingot recipe of this metal."""
        if self.ingots:
            return [("_" + mod, mod, ingot) for mod, ingot in self.ingots.items()]
        return [("", None, self.ingot)]


METALS = [
    Metal("iron", ingot="minecraft:iron_ingot", trace="nickel", trace_fallback="copper",
          casts={"ingot": "minecraft:iron_ingot", "nugget": "minecraft:iron_nugget", "sheet": "create:iron_sheet",
                 "block": "minecraft:iron_block"},
          byproducts=(("minecraft:redstone", None, None), ("minecraft:redstone", None, 0.5))),
    Metal("copper", ingot="minecraft:copper_ingot", trace="gold",
          casts={"ingot": "minecraft:copper_ingot", "nugget": "create:copper_nugget", "sheet": "create:copper_sheet",
                 "block": "minecraft:copper_block"},
          byproducts=(("minecraft:clay_ball", 2, None), ("minecraft:lapis_lazuli", None, 0.25))),
    Metal("gold", ingot="minecraft:gold_ingot", trace="silver", trace_fallback="copper",
          casts={"ingot": "minecraft:gold_ingot", "nugget": "minecraft:gold_nugget", "sheet": "create:golden_sheet",
                 "block": "minecraft:gold_block"},
          byproducts=(("minecraft:quartz", None, None), ("minecraft:quartz", None, 0.5))),
    Metal("zinc", ingot="create:zinc_ingot", trace="lead", trace_fallback="iron",
          casts={"ingot": "create:zinc_ingot", "nugget": "create:zinc_nugget", "block": "create:zinc_block"},
          byproducts=(("minecraft:gunpowder", None, None), ("minecraft:gunpowder", None, 0.25))),
    # Netherite: starts from crushed ancient debris, leaches in lava at superheat, clarifies with blaze powder, and
    # uses flatter numbers. Its ingot is netherite scrap.
    Metal("netherite", ingot="minecraft:netherite_scrap", crushed=MOD + ":crushed_ancient_debris", mill_extra=0.25,
          leach=(2, "minecraft:lava", 1000, "superheated"), leach_extra=("minecraft:blackstone", 0.25),
          flux_item={"item": "minecraft:blaze_powder"},
          byproducts=(("minecraft:gold_nugget", 3, None), ("minecraft:quartz", None, 0.25)),
          slurry_mb=400, grow=(600, 3), melt_chance=0.1, flux_chance=0.25,
          trace="gold", dissolve_tailings=100, pure_melt=0.2, pure_flux=0.35, flawless_melt=(1, 0.5), flawless_flux=2,
          molten=(135, 180), casts={"ingot": "minecraft:netherite_scrap"}),
    # Modded metals: gated on c:raw_materials/<id>, ingot ids from Create's own blasting/*_compat_* recipes.
    Metal("tin", modded=True, trace="iron",
          ingots={"ic2": "ic2:ingot_tin", "mekanism": "mekanism:ingot_tin", "thermal": "thermal:tin_ingot"},
          byproducts=(("minecraft:clay_ball", None, None), ("minecraft:iron_nugget", 2, 0.25))),
    Metal("lead", modded=True, trace="silver", trace_fallback="iron",
          ingots={"immersiveengineering": "immersiveengineering:ingot_lead", "mekanism": "mekanism:ingot_lead",
                  "oreganized": "oreganized:lead_ingot", "thermal": "thermal:lead_ingot"},
          byproducts=(("minecraft:gold_nugget", 2, None), ("minecraft:gunpowder", None, 0.25))),
    Metal("silver", modded=True, trace="lead", trace_fallback="gold",
          ingots={"ic2": "ic2:ingot_silver", "iceandfire": "iceandfire:silver_ingot",
                  "immersiveengineering": "immersiveengineering:ingot_silver",
                  "oreganized": "oreganized:silver_ingot", "thermal": "thermal:silver_ingot"},
          byproducts=(("minecraft:amethyst_shard", None, None), ("minecraft:quartz", None, 0.25))),
    Metal("nickel", modded=True, trace="copper",
          ingots={"immersiveengineering": "immersiveengineering:ingot_nickel", "thermal": "thermal:nickel_ingot"},
          byproducts=(("minecraft:iron_nugget", 3, None), ("minecraft:redstone", None, 0.25))),
    Metal("aluminum", modded=True, trace="iron",
          ingots={"ic2": "ic2:ingot_aluminium", "immersiveengineering": "immersiveengineering:ingot_aluminum"},
          byproducts=(("minecraft:red_sand", None, None), ("minecraft:clay_ball", None, 0.25))),
    Metal("uranium", modded=True, trace="lead", trace_fallback="iron",
          ingots={"ic2": "ic2:ingot_uranium", "immersiveengineering": "immersiveengineering:ingot_uranium",
                  "mekanism": "mekanism:ingot_uranium"},
          byproducts=(("minecraft:glowstone_dust", None, None), ("minecraft:glowstone_dust", None, 0.5))),
    Metal("osmium", modded=True, trace="iron", ingots={"mekanism": "mekanism:ingot_osmium"},
          byproducts=(("minecraft:iron_nugget", 2, None), ("minecraft:amethyst_shard", None, 0.25))),
]

SLAG = MOD + ":slag"
TAILINGS = MOD + ":tailings"
SLAG_CHANCE = 0.5


# --------------------------------------------------------------------------------------------------------------------
# Helpers
# --------------------------------------------------------------------------------------------------------------------

def write(type_, name, obj, sub=ORE):
    """Write recipe/<type_>/<sub>/<name>.json: two-space indent, trailing newline, keys in insertion order."""
    path = RECIPES / type_ / sub / (name + ".json")
    path.parent.mkdir(parents=True, exist_ok=True)
    with open(path, "w", encoding="utf-8", newline="\n") as f:
        f.write(json.dumps(obj, indent=2) + "\n")
    _written.add((type_, sub, name))


def cond(metal, mod=None):
    """neoforge:conditions list: modded metals need a non-empty c:raw_materials/<id>; per-mod recipes need the mod."""
    conds = []
    if metal.modded:
        conds.append({"type": "neoforge:not",
                      "value": {"type": "neoforge:tag_empty", "tag": "c:raw_materials/" + metal.id}})
    if mod:
        conds.append({"type": "neoforge:mod_loaded", "modid": mod})
    return conds


def with_cond(conds, body):
    """The recipe body, with neoforge:conditions first when there are any."""
    if not conds:
        return body
    out = {"neoforge:conditions": conds}
    out.update(body)
    return out


def result(id_, amount=None, count=None, chance=None):
    r = {"id": id_}
    if amount is not None:
        r["amount"] = amount
    if count is not None:
        r["count"] = count
    if chance is not None:
        r["chance"] = chance
    return r


def item(id_):
    return {"item": id_}


def fluid(id_, amount):
    return {"type": "neoforge:single", "fluid": id_, "amount": amount}


# --------------------------------------------------------------------------------------------------------------------
# Steps
# --------------------------------------------------------------------------------------------------------------------

def grind(m):
    """milling: crushed ore -> dust."""
    write("milling", m.id + "_ore_dust", with_cond(cond(m), {
        "type": "create:milling",
        "processing_time": 150,
        "ingredients": [item(m.crushed)],
        "results": [result(m.dust), result(m.dust, chance=m.mill_extra)],
    }))


def leach(m):
    """mixing: dust + water (or lava) -> Dirty Slurry."""
    dusts, fluid_id, amount, heat = m.leach
    write("mixing", m.id + "_leaching", with_cond(cond(m), {
        "type": "create:mixing",
        "heat_requirement": heat,
        "ingredients": [item(m.dust)] * dusts + [fluid(fluid_id, amount)],
        "results": [result(m.dirty_slurry, amount=1000), result(m.leach_extra[0], chance=m.leach_extra[1])],
    }))


FLOTATION_TIME = 200
FROTHING_MB = 250
FLOTATION_DUST = 3
FLOTATION_CONCENTRATE = 4
FLOTATION_TAILINGS = 100


def flotation(m):
    """flotation (Flotation Cell): 3 dust + Frothing Agent -> 4 Concentrate + Tailings. Nothing may turn a Concentrate
    back into dust, and nothing but this recipe (and its gem twin) may make one."""
    write("flotation", m.id + "_flotation", with_cond(cond(m), {
        "type": MOD + ":flotation",
        "processing_time": FLOTATION_TIME,
        "ingredients": [item(m.dust)] * FLOTATION_DUST + [fluid(FROTHING_AGENT, FROTHING_MB)],
        "results": [result(m.concentrate, count=FLOTATION_CONCENTRATE), result(TAILINGS, amount=FLOTATION_TAILINGS)],
    }))


def leach_concentrate(m):
    """mixing: the same leach as `leach`, with the same count of Concentrate instead of dust (4/3 the slurry per dust)."""
    dusts, fluid_id, amount, heat = m.leach
    write("mixing", m.id + "_concentrate_leaching", with_cond(cond(m), {
        "type": "create:mixing",
        "heat_requirement": heat,
        "ingredients": [item(m.concentrate)] * dusts + [fluid(fluid_id, amount)],
        "results": [result(m.dirty_slurry, amount=1000), result(m.leach_extra[0], chance=m.leach_extra[1])],
    }))


def clarify(m):
    """mixing (no heat): Dirty Slurry + flux -> Clean Slurry + byproducts + Slag."""
    results = [result(m.slurry, amount=1000)]
    results += [result(i, count=c, chance=ch) for i, c, ch in m.byproducts]
    results.append(result(SLAG, chance=SLAG_CHANCE))
    write("mixing", m.id + "_clarifying", with_cond(cond(m), {
        "type": "create:mixing",
        "ingredients": [m.flux_item, fluid(m.dirty_slurry, 1000)],
        "results": results,
    }))


def centrifuge(m):
    """centrifuging: Dirty Slurry -> 75% Clean Slurry + Tailings + the first byproduct (no flux, no slag)."""
    write("centrifuging", m.id + "_clarifying", with_cond(cond(m), {
        "type": MOD + ":centrifuging",
        "processing_time": 200,
        "ingredients": [fluid(m.dirty_slurry, 1000)],
        "results": [
            result(m.slurry, amount=750),
            result(TAILINGS, amount=250),
            result(m.byproducts[0][0]),
        ],
    }))


def precipitate(m):
    """compacting: Clean Slurry -> Crystal."""
    write("compacting", m.id + "_crystal", with_cond(cond(m), {
        "type": "create:compacting",
        "ingredients": [fluid(m.slurry, m.slurry_mb)],
        "results": [result(m.crystal)],
    }))


def grow(m):
    """mixing (superheated): Crystal + Clean Slurry -> more Crystals."""
    amount, count = m.grow
    write("mixing", m.id + "_crystal_growth", with_cond(cond(m), {
        "type": "create:mixing",
        "heat_requirement": "superheated",
        "ingredients": [item(m.crystal), fluid(m.slurry, amount)],
        "results": [result(m.crystal, count=count)],
    }))


def cook(m, kind, source, time, experience=0.7):
    """smelting / blasting of `source` (an item id) into the metal's ingot, one recipe per mod for modded metals.
    File names are <source name>[_<mod>]; callers pass the source item id, whose path is the file base."""
    base = source.split(":")[1]
    for suffix, mod, ingot in m.ingot_variants():
        write(kind, base + suffix, with_cond(cond(m, mod), {
            "type": "minecraft:" + kind,
            "category": "misc",
            "cookingtime": time,
            "experience": experience,
            "ingredient": item(source),
            "result": {"id": ingot},
        }))


def smelt(m):
    # Netherite Concentrate is not smelted: it would beat the smelted Crystal (see CLAUDE.md, "Concentrates").
    for source in (m.dust, m.crystal) if m.id == "netherite" else (m.dust, m.concentrate, m.crystal):
        cook(m, "smelting", source, 200)
        cook(m, "blasting", source, 100)


def bulk(m, kind, chance, source=None, count=1):
    """melting / fluxing: crystal -> `count` ingots + (when `chance`) a chance of one more."""
    source = source or m.crystal
    for suffix, mod, ingot in m.ingot_variants():
        results = [result(ingot, count=count if count > 1 else None)]
        if chance:
            results.append(result(ingot, chance=chance))
        write(kind, source.split(":")[1] + suffix, with_cond(cond(m, mod), {
            "type": MOD + ":" + kind,
            "ingredients": [item(source)],
            "results": results,
        }))


def melt(m):
    bulk(m, "melting", m.melt_chance)


def flux(m):
    bulk(m, "fluxing", m.flux_chance)


# --------------------------------------------------------------------------------------------------------------------
# Pure tier
# --------------------------------------------------------------------------------------------------------------------

PURE_SLURRY_MB = 250
TAILINGS_PER_PURE = 25
TRACE_CHANCE = 0.10
FLAWLESS_CHANCE = 0.025
METALS_BY_ID = {}


def dissolve(m):
    """mixing (superheated): Crystal + Etching Acid -> Pure Slurry + Tailings."""
    write("mixing", m.id + "_dissolving", with_cond(cond(m), {
        "type": "create:mixing",
        "heat_requirement": "superheated",
        "ingredients": [item(m.crystal), fluid(MOD + ":etching_acid", 250)],
        "results": [result(m.pure_slurry, amount=250), result(TAILINGS, amount=m.dissolve_tailings)],
    }))


AUTOCLAVE_TIME = 300
PURE_GROWTH_SLURRY_MB = 1000
PURE_GROWTH_CRYSTALS = 6


def pressure_dissolve(m):
    """autoclaving (superheated): Crystal + Etching Acid -> Pure Slurry + half the mixer's Tailings. Same yield as the
    mixer's dissolving, less waste."""
    write("autoclaving", m.id + "_pressure_dissolving", with_cond(cond(m), {
        "type": MOD + ":autoclaving",
        "heat_requirement": "superheated",
        "processing_time": 100,
        "ingredients": [item(m.crystal), fluid(MOD + ":etching_acid", 250)],
        "results": [result(m.pure_slurry, amount=250), result(TAILINGS, amount=m.dissolve_tailings // 2)],
    }))


def pure_growth(m):
    """autoclaving (Ultra heat): a Pure Crystal is a seed, 1000 mB of Pure Slurry makes it six (5 net, against the
    Centrifuge's 4 from the same slurry). This is the last step that raises the metal yield: it brings every
    non-netherite metal to exactly 10x (the cap, enforced by ore_yields.run_checks)."""
    write("autoclaving", m.id + "_pure_growth", with_cond(cond(m), {
        "type": MOD + ":autoclaving",
        "ultra": True,
        "processing_time": AUTOCLAVE_TIME,
        "ingredients": [item(m.pure_crystal), fluid(m.pure_slurry, PURE_GROWTH_SLURRY_MB)],
        "results": [result(m.pure_crystal, count=PURE_GROWTH_CRYSTALS)],
    }))


def centrifuge_pure(m):
    """centrifuging: Pure Slurry -> Pure Crystal + trace dust of another metal + a chance of a Flawless Crystal.

    When the trace metal is modded, the recipe is written twice, conditioned on c:raw_materials/<trace> being
    non-empty (its dust) or empty (the fallback metal's dust, or no trace at all)."""
    trace = METALS_BY_ID[m.trace]
    variants = [("", trace, [] if not trace.modded else [
        {"type": "neoforge:not", "value": {"type": "neoforge:tag_empty", "tag": "c:raw_materials/" + trace.id}}])]
    if trace.modded:
        variants.append(("_no_" + trace.id, METALS_BY_ID[m.trace_fallback] if m.trace_fallback else None,
                         [{"type": "neoforge:tag_empty", "tag": "c:raw_materials/" + trace.id}]))
    for suffix, dust_metal, extra_conds in variants:
        results = [result(m.pure_crystal)]
        if dust_metal:
            results.append(result(dust_metal.dust, chance=TRACE_CHANCE))
        results.append(result(m.flawless_crystal, chance=FLAWLESS_CHANCE))
        results.append(result(TAILINGS, amount=TAILINGS_PER_PURE))
        write("centrifuging", m.id + "_pure" + suffix, with_cond(cond(m) + extra_conds, {
            "type": MOD + ":centrifuging",
            "processing_time": 200,
            "ingredients": [fluid(m.pure_slurry, PURE_SLURRY_MB)],
            "results": results,
        }))


def finish_pure(m):
    """smelting / blasting / melting / fluxing of Pure and Flawless Crystals into ingots."""
    for source in (m.pure_crystal, m.flawless_crystal):
        cook(m, "smelting", source, 200)
        cook(m, "blasting", source, 100)
    bulk(m, "melting", m.pure_melt, m.pure_crystal)
    bulk(m, "fluxing", m.pure_flux, m.pure_crystal)
    count, chance = m.flawless_melt
    bulk(m, "melting", chance, m.flawless_crystal, count)
    bulk(m, "fluxing", None, m.flawless_crystal, m.flawless_flux)


# --------------------------------------------------------------------------------------------------------------------
# Molten metals and casting
# --------------------------------------------------------------------------------------------------------------------

MOLTEN_BLAZE = MOD + ":molten_blaze"
MOLTEN_BLAZE_MB = 50
INGOT_MB = 90
# shape -> (mB of molten metal per cast, mold item)
SHAPES = {
    "ingot": (90, MOD + ":ingot_mold"),
    "nugget": (10, MOD + ":nugget_mold"),
    "sheet": (90, MOD + ":sheet_mold"),
    "block": (810, MOD + ":block_mold"),
}


def melt_to_molten(m):
    """mixing (superheated): Pure / Flawless Crystal + a little Molten Blaze -> molten metal."""
    pure_mb, flawless_mb = m.molten_mb
    for source, name, mb in ((m.pure_crystal, "_molten", pure_mb), (m.flawless_crystal, "_molten_flawless", flawless_mb)):
        write("mixing", m.id + name, with_cond(cond(m), {
            "type": "create:mixing",
            "heat_requirement": "superheated",
            "ingredients": [item(source), fluid(MOLTEN_BLAZE, MOLTEN_BLAZE_MB)],
            "results": [result(m.molten, amount=mb)],
        }))


def remelt(m):
    """mixing: an ingot back into molten metal, 1:1, so ingots can be cast into other shapes. Superheated, except zinc:
    the Galvanizing Vat melts zinc ingots on plain Heat (Frontier, before Bronze), so its remelt must not need Superheated
    or Galvanized Iron would be gated behind it."""
    ingredient = item(m.ingot) if m.ingot == "minecraft:netherite_scrap" else {"tag": ("createevenmorerecipes:gated/ingots/" if m.id in GATED_METALS else "c:ingots/") + m.id}
    write("mixing", m.id + "_remelt", with_cond(cond(m), {
        "type": "create:mixing",
        "heat_requirement": "heated" if m.id == "zinc" else "superheated",
        "ingredients": [ingredient],
        "results": [result(m.molten, amount=INGOT_MB)],
    }))


def cast(m):
    """compacting (a basin under a press, no heat): mold + molten metal -> product + the mold back.
    Modded metals only cast ingots, one recipe per mod (the same ingot ids as their other recipes)."""
    if m.casts:
        shapes = [(shape, [("", None, product)]) for shape, product in m.casts.items()]
    else:
        shapes = [("ingot", m.ingot_variants())]
    for shape, variants in shapes:
        mb, mold = SHAPES[shape]
        for suffix, mod, product in variants:
            write("compacting", m.id + "_cast_" + shape + suffix, with_cond(cond(m, mod), {
                "type": "create:compacting",
                "ingredients": [item(mold), fluid(m.molten, mb)],
                "results": [result(product), result(mold)],
            }))


def one_offs():
    """Recipes that don't belong to a metal's ladder."""
    # Ancient debris is crushed (Crushing Wheels only) into the netherite line's crushed ore.
    write("crushing", "ancient_debris", {
        "type": "create:crushing",
        "processing_time": 500,
        "ingredients": [item("minecraft:ancient_debris")],
        "results": [result(MOD + ":crushed_ancient_debris"), result("minecraft:netherrack", chance=0.25)],
    })
    # Crushed ancient debris can also go straight into a furnace, for 1 scrap and generous experience.
    for kind, time in (("smelting", 200), ("blasting", 100)):
        write(kind, "netherite_scrap_from_crushed_debris", {
            "type": "minecraft:" + kind,
            "category": "misc",
            "cookingtime": time,
            "experience": 2.0,
            "ingredient": item(MOD + ":crushed_ancient_debris"),
            "result": {"id": "minecraft:netherite_scrap"},
        })
    # Slag, the byproduct of clarifying, is ground for scraps.
    write("milling", "slag", {
        "type": "create:milling",
        "processing_time": 100,
        "ingredients": [item(SLAG)],
        "results": [
            result("minecraft:gravel"),
            result("minecraft:iron_nugget", chance=0.15),
            result("create:copper_nugget", chance=0.1),
            result("minecraft:gold_nugget", chance=0.05),
        ],
    })


# --------------------------------------------------------------------------------------------------------------------
# Refinery (recipe/<type>/refinery/): Brimstone, Etching Acid and the slag blocks
# --------------------------------------------------------------------------------------------------------------------

BRIMSTONE = MOD + ":brimstone"
ETCHING_ACID = MOD + ":etching_acid"
FROTHING_AGENT = MOD + ":frothing_agent"
SULFUR_TAG = {"tag": MOD + ":sulfur"}

# Block sets made from Slag: (full block id, id stem of its stairs/slab/wall). The crafting and stonecutting recipes
# below are the same for every set.
SLAG_SETS = (("slag_bricks", "slag_brick"), ("slag_concrete", "slag_concrete"))


def rwrite(type_, name, obj):
    write(type_, name, obj, sub=REFINERY)


def shaped(pattern, keys, out, count):
    return {
        "type": "minecraft:crafting_shaped",
        "category": "building",
        "pattern": pattern,
        "key": {k: item(v) for k, v in keys.items()},
        "result": result(out, count=count),
    }


def stonecutting(source, out, count):
    return {
        "type": "minecraft:stonecutting",
        "ingredient": item(source),
        "result": result(out, count=count),
    }


def refinery_chemicals():
    # Brimstone: 2 netherrack + blaze powder in a heated mixer.
    rwrite("mixing", "brimstone", {
        "type": "create:mixing",
        "heat_requirement": "heated",
        "ingredients": [item("minecraft:netherrack"), item("minecraft:netherrack"), item("minecraft:blaze_powder")],
        "results": [result(BRIMSTONE, count=2)],
    })
    # Coal ore sawn on a Mechanical Saw: the ore's coal plus a chance of a second coal and of Brimstone.
    for ore, stone in (("coal_ore", "cobblestone"), ("deepslate_coal_ore", "cobbled_deepslate")):
        rwrite("cutting", ore, {
            "type": "create:cutting",
            "processing_time": 100,
            "ingredients": [item("minecraft:" + ore)],
            "results": [
                result("minecraft:coal"),
                result("minecraft:coal", chance=0.75),
                result(BRIMSTONE, chance=0.5),
                result("minecraft:" + stone),
            ],
        })
    # Etching Acid: sulfur dissolved in water.
    rwrite("mixing", "etching_acid", {
        "type": "create:mixing",
        "heat_requirement": "heated",
        "ingredients": [SULFUR_TAG, fluid("minecraft:water", 1000)],
        "results": [result(ETCHING_ACID, amount=500)],
    })
    # Frothing Agent: the froth flotation reagent, from sulfur and dried kelp.
    rwrite("mixing", "frothing_agent", {
        "type": "create:mixing",
        "heat_requirement": "heated",
        "ingredients": [SULFUR_TAG, item("minecraft:dried_kelp"), item("minecraft:dried_kelp"),
                        fluid("minecraft:water", 1000)],
        "results": [result(FROTHING_AGENT, amount=1000)],
    })


def refinery_molds():
    """Stonecutting: Smooth Slag -> one of each casting mold."""
    for shape, (mb, mold) in SHAPES.items():
        rwrite("stonecutting", shape + "_mold", stonecutting(MOD + ":smooth_slag", mold, 1))


def refinery_slag_blocks():
    gravel, smooth = MOD + ":slag_gravel", MOD + ":smooth_slag"
    rwrite("compacting", "slag_gravel", {
        "type": "create:compacting",
        "ingredients": [item(SLAG)] * 4,
        "results": [result(gravel)],
    })
    for kind, time in (("smelting", 200), ("blasting", 100)):
        rwrite(kind, "smooth_slag", {
            "type": "minecraft:" + kind,
            "category": "blocks",
            "cookingtime": time,
            "experience": 0.1,
            "ingredient": item(gravel),
            "result": {"id": smooth},
        })
    rwrite("mixing", "slag_concrete", {
        "type": "create:mixing",
        "ingredients": [item(gravel), item("minecraft:sand"), fluid("minecraft:water", 250)],
        "results": [result(MOD + ":slag_concrete", count=2)],
    })
    # Slag back into flux: calcite.
    rwrite("mixing", "calcite_from_slag", {
        "type": "create:mixing",
        "heat_requirement": "heated",
        "ingredients": [item(SLAG), item(SLAG), fluid("minecraft:water", 250)],
        "results": [result("minecraft:calcite")],
    })
    # Bricks from smooth slag.
    rwrite("crafting", "slag_bricks", shaped(["SS", "SS"], {"S": smooth}, MOD + ":slag_bricks", 4))
    rwrite("stonecutting", "slag_bricks", stonecutting(smooth, MOD + ":slag_bricks", 1))
    # Stairs, slabs and walls for both sets.
    for full_name, stem in SLAG_SETS:
        full = MOD + ":" + full_name
        for suffix, pattern, count, cut in (("stairs", ["B  ", "BB ", "BBB"], 4, 1),
                                            ("slab", ["BBB"], 6, 2),
                                            ("wall", ["BBB", "BBB"], 6, 1)):
            out = MOD + ":" + stem + "_" + suffix
            rwrite("crafting", stem + "_" + suffix, shaped(pattern, {"B": full}, out, count))
            rwrite("stonecutting", stem + "_" + suffix + "_from_" + full_name, stonecutting(full, out, cut))


# --------------------------------------------------------------------------------------------------------------------
# Tailings settling and reclamation
# --------------------------------------------------------------------------------------------------------------------
# Metal only ever comes from mined ore: Tailings are produced solely by the ore line (clarifying in the Centrifuge,
# dissolving, Pure centrifuging), Metallic Sludge solely by settling Tailings, and reclamation only returns nuggets
# of the common metals from Sludge. Nothing here may produce Tailings or Sludge from anything else.

SLUDGE = MOD + ":metallic_sludge"


def refinery_tailings():
    # Settling in a basin (no heat): clay and sand, and some sludge.
    rwrite("compacting", "tailings_settling", {
        "type": "create:compacting",
        "ingredients": [fluid(TAILINGS, 1000)],
        "results": [result("minecraft:clay_ball"), result("minecraft:sand", chance=0.5), result(SLUDGE, chance=0.5)],
    })
    # Centrifugal settling: the water is recovered and more sludge falls out.
    rwrite("centrifuging", "tailings", {
        "type": MOD + ":centrifuging",
        "processing_time": 300,
        "ingredients": [fluid(TAILINGS, 1000)],
        "results": [
            result("minecraft:water", amount=500),
            result("minecraft:clay_ball"),
            result("minecraft:sand", chance=0.5),
            result(SLUDGE, chance=0.75),
        ],
    })
    # Reclamation: Bulk Melting gives a little, Bulk Fluxing more. There is no smelting or blasting recipe for sludge.
    rwrite("melting", "metallic_sludge", {
        "type": MOD + ":melting",
        "ingredients": [item(SLUDGE)],
        "results": [
            result("minecraft:iron_nugget", count=2),
            result("create:copper_nugget"),
            result("minecraft:gold_nugget", chance=0.5),
        ],
    })
    rwrite("fluxing", "metallic_sludge", {
        "type": MOD + ":fluxing",
        "ingredients": [item(SLUDGE)],
        "results": [
            result("minecraft:iron_nugget", count=3),
            result("create:copper_nugget", count=2),
            result("minecraft:gold_nugget"),
            result("create:zinc_nugget", count=2, chance=0.5),
        ],
    })


# --------------------------------------------------------------------------------------------------------------------
# Alloy slurries: recipe/<type>/alloy/
# --------------------------------------------------------------------------------------------------------------------
# Bronze, Steel, Electrum and Blazesteel made from the ore line's slurries, plus Molten Bronze / Molten Steel. The
# Blazesteel Crystal has exactly ONE recipe that consumes it: Bulk Fluxing (Ultra heat). It must never get a smelting,
# blasting, melting or molten recipe, or Ultra heat would stop being required (CLAUDE.md, "Blazesteel").

IGNITION_CORE = MOD + ":ignition_core"
ALLOY_INGOTS = {"bronze": MOD + ":bronze_ingot", "steel": MOD + ":steel_ingot", "blazesteel": MOD + ":blazesteel_ingot"}
ALLOY_SHEETS = {"bronze": MOD + ":bronze_sheet", "steel": MOD + ":steel_sheet"}
# Electrum has no ingot of our own: one per mod that provides it, like the modded ore metals.
ELECTRUM_INGOTS = {"thermal": "thermal:electrum_ingot", "immersiveengineering": "immersiveengineering:ingot_electrum"}
ELECTRUM_CONDS = [
    {"type": "neoforge:not", "value": {"type": "neoforge:tag_empty", "tag": "c:raw_materials/silver"}},
    {"type": "neoforge:not", "value": {"type": "neoforge:tag_empty", "tag": "c:ingots/electrum"}},
]
TIN_CONDS = [{"type": "neoforge:not", "value": {"type": "neoforge:tag_empty", "tag": "c:raw_materials/tin"}}]
# crystal finishing, per alloy: (bulk melting bonus chance, bulk fluxing bonus chance)
ALLOY_BULK = {"bronze": (0.25, 0.5), "steel": (0.25, 0.5), "electrum": (0.25, 0.5), "blazesteel": (None, 0.25)}


def awrite(type_, name, obj):
    write(type_, name, obj, sub=ALLOY)


def aslurry(alloy):
    return MOD + ":" + alloy + "_slurry"


def acrystal(alloy):
    return MOD + ":" + alloy + "_crystal"


def alloy_slurries():
    # Bronze: iron and copper slurry (heated), or copper with a little tin.
    awrite("mixing", "bronze_slurry", {
        "type": "create:mixing",
        "heat_requirement": "heated",
        "ingredients": [fluid(MOD + ":iron_slurry", 500), fluid(MOD + ":copper_slurry", 500)],
        "results": [result(aslurry("bronze"), amount=750)],
    })
    awrite("mixing", "bronze_slurry_from_tin", with_cond(TIN_CONDS, {
        "type": "create:mixing",
        "heat_requirement": "heated",
        "ingredients": [fluid(MOD + ":copper_slurry", 750), fluid(MOD + ":tin_slurry", 250)],
        "results": [result(aslurry("bronze"), amount=1000)],
    }))
    # Steel: iron slurry and coal, superheated.
    awrite("mixing", "steel_slurry", {
        "type": "create:mixing",
        "heat_requirement": "superheated",
        "ingredients": [fluid(MOD + ":iron_slurry", 1000), {"tag": "minecraft:coals"}, {"tag": "minecraft:coals"}],
        "results": [result(aslurry("steel"), amount=750)],
    })
    # The same with Coke (Coke Oven, Workshop update): one Coke stands in for the two coals, the yield is unchanged.
    awrite("mixing", "steel_slurry_from_coke", {
        "type": "create:mixing",
        "heat_requirement": "superheated",
        "ingredients": [fluid(MOD + ":iron_slurry", 1000), {"tag": "c:coal_coke"}],
        "results": [result(aslurry("steel"), amount=750)],
    })
    awrite("mixing", "electrum_slurry", with_cond(ELECTRUM_CONDS, {
        "type": "create:mixing",
        "heat_requirement": "heated",
        "ingredients": [fluid(MOD + ":gold_slurry", 500), fluid(MOD + ":silver_slurry", 500)],
        "results": [result(aslurry("electrum"), amount=1000)],
    }))
    # Blazesteel: steel and netherite slurry, an Ignition Core and blaze powder (exactly two fluids: the basin limit).
    awrite("mixing", "blazesteel_slurry", {
        "type": "create:mixing",
        "heat_requirement": "superheated",
        "ingredients": [fluid(aslurry("steel"), 1000), fluid(MOD + ":netherite_slurry", 250), item(IGNITION_CORE),
                        item("minecraft:blaze_powder"), item("minecraft:blaze_powder")],
        "results": [result(aslurry("blazesteel"), amount=1000)],
    })


ALLOY_GROWTH_SLURRY_MB = 750
ALLOY_GROWTH_CRYSTALS = 5


def alloy_growth():
    """autoclaving (Ultra heat): 1 alloy Crystal + 750 mB of its slurry -> 5 Crystals (4 net per 750 mB, against
    precipitating 3 per 750). Crystal to Crystal only, so the Blazesteel gate (only Bulk Fluxing finishes it) holds."""
    for alloy in ("bronze", "steel", "electrum", "blazesteel"):
        awrite("autoclaving", alloy + "_crystal_growth", with_cond(ELECTRUM_CONDS if alloy == "electrum" else [], {
            "type": MOD + ":autoclaving",
            "ultra": True,
            "processing_time": AUTOCLAVE_TIME,
            "ingredients": [item(acrystal(alloy)), fluid(aslurry(alloy), ALLOY_GROWTH_SLURRY_MB)],
            "results": [result(acrystal(alloy), count=ALLOY_GROWTH_CRYSTALS)],
        }))


def alloy_crystals():
    """compacting: 250 mB slurry -> Crystal; then the ways a Crystal becomes metal."""
    for alloy in ("bronze", "steel", "electrum", "blazesteel"):
        awrite("compacting", alloy + "_crystal", with_cond(ELECTRUM_CONDS if alloy == "electrum" else [], {
            "type": "create:compacting",
            "ingredients": [fluid(aslurry(alloy), 250)],
            "results": [result(acrystal(alloy))],
        }))
    # Bronze and Steel: furnace, blast furnace, Bulk Melting, Bulk Fluxing.
    for alloy in ("bronze", "steel"):
        ingot = ALLOY_INGOTS[alloy]
        for kind, time in (("smelting", 200), ("blasting", 100)):
            awrite(kind, alloy + "_crystal", {
                "type": "minecraft:" + kind, "category": "misc", "cookingtime": time, "experience": 0.7,
                "ingredient": item(acrystal(alloy)), "result": {"id": ingot},
            })
        melt_chance, flux_chance = ALLOY_BULK[alloy]
        for kind, chance in (("melting", melt_chance), ("fluxing", flux_chance)):
            awrite(kind, alloy + "_crystal", {
                "type": MOD + ":" + kind,
                "ingredients": [item(acrystal(alloy))],
                "results": [result(ingot), result(ingot, chance=chance)],
            })
    # Electrum: one set per mod that provides the ingot.
    melt_chance, flux_chance = ALLOY_BULK["electrum"]
    for mod, ingot in ELECTRUM_INGOTS.items():
        conds = ELECTRUM_CONDS + [{"type": "neoforge:mod_loaded", "modid": mod}]
        for kind, time in (("smelting", 200), ("blasting", 100)):
            awrite(kind, "electrum_crystal_" + mod, with_cond(conds, {
                "type": "minecraft:" + kind, "category": "misc", "cookingtime": time, "experience": 0.7,
                "ingredient": item(acrystal("electrum")), "result": {"id": ingot},
            }))
        for kind, chance in (("melting", melt_chance), ("fluxing", flux_chance)):
            awrite(kind, "electrum_crystal_" + mod, with_cond(conds, {
                "type": MOD + ":" + kind,
                "ingredients": [item(acrystal("electrum"))],
                "results": [result(ingot), result(ingot, chance=chance)],
            }))
    # Blazesteel Crystal: ONLY Bulk Fluxing. Nothing else may consume it (the Ultra-heat gate).
    blazesteel = ALLOY_INGOTS["blazesteel"]
    awrite("fluxing", "blazesteel_crystal", {
        "type": MOD + ":fluxing",
        "ingredients": [item(acrystal("blazesteel"))],
        "results": [result(blazesteel), result(blazesteel, chance=ALLOY_BULK["blazesteel"][1])],
    })


def alloy_molten():
    """Molten Bronze / Steel: alloying, remelting, melting crystals, and casting (mold returned, like ore casts)."""
    iron, copper = MOD + ":molten_iron", MOD + ":molten_copper"
    awrite("mixing", "molten_bronze_alloying", {
        "type": "create:mixing",
        "heat_requirement": "heated",
        "ingredients": [fluid(iron, 90), fluid(copper, 90)],
        "results": [result(MOD + ":molten_bronze", amount=135)],
    })
    awrite("mixing", "molten_steel_alloying", {
        "type": "create:mixing",
        "heat_requirement": "superheated",
        "ingredients": [fluid(iron, 180), {"tag": "minecraft:coals"}],
        "results": [result(MOD + ":molten_steel", amount=135)],
    })
    awrite("mixing", "molten_steel_alloying_from_coke", {
        "type": "create:mixing",
        "heat_requirement": "superheated",
        "ingredients": [fluid(iron, 180), {"tag": "c:coal_coke"}],
        "results": [result(MOD + ":molten_steel", amount=135)],
    })
    for alloy in ("bronze", "steel"):
        molten = MOD + ":molten_" + alloy
        awrite("mixing", alloy + "_remelt", {
            "type": "create:mixing",
            "heat_requirement": "superheated",
            "ingredients": [{"tag": "createevenmorerecipes:gated/ingots/" + alloy}],
            "results": [result(molten, amount=INGOT_MB)],
        })
        awrite("mixing", alloy + "_crystal_melt", {
            "type": "create:mixing",
            "heat_requirement": "superheated",
            "ingredients": [item(acrystal(alloy))],
            "results": [result(molten, amount=INGOT_MB)],
        })
        for shape, product in (("ingot", ALLOY_INGOTS[alloy]), ("sheet", ALLOY_SHEETS[alloy])):
            mb, mold = SHAPES[shape]
            awrite("compacting", alloy + "_cast_" + shape, {
                "type": "create:compacting",
                "ingredients": [item(mold), fluid(molten, mb)],
                "results": [result(product), result(mold)],
            })


# --------------------------------------------------------------------------------------------------------------------
# Gem line: recipe/<type>/gem/
# --------------------------------------------------------------------------------------------------------------------
# Ore block -> chunks (Mechanical Saw) -> grit (Millstone) -> slurry (leach) -> rough gems (Centrifuge, or growth) ->
# gems (sandpaper polishing, which a Deployer holding sandpaper also does). NO LOOPS: nothing takes a finished or rough
# gem and makes chunks, grit or slurry (check the whole recipe set when adding a step). Yield per ore block:
# 1.5 chunks -> 3.375 grit -> 4.5 Concentrate (flotation) -> 1500 mB slurry -> 4.5 rough gems (growth: 1 rough +
# 1000 mB -> 4, the seed loops back; 3.375 without flotation).
# Needs ore BLOCKS (Silk Touch), like Create's own ore crushing.

class Gem:
    """id, the ore blocks as (block id, stone byproduct or None), the finished gem and the polish multiplier."""

    def __init__(self, id, ores, gem, polish):
        self.id, self.ores, self.gem, self.polish = id, ores, gem, polish
        self.chunk = MOD + ":" + id + "_ore_chunk"
        self.grit = MOD + ":" + id + "_grit"
        self.concentrate = MOD + ":" + id + "_concentrate"
        self.rough = MOD + ":rough_" + id
        self.flawless = MOD + ":flawless_rough_" + id
        self.slurry = MOD + ":" + id + "_slurry"


GEMS = [
    Gem("diamond", [("diamond_ore", "minecraft:cobblestone"), ("deepslate_diamond_ore", "minecraft:cobbled_deepslate")],
        "minecraft:diamond", 1),
    Gem("emerald", [("emerald_ore", "minecraft:cobblestone"), ("deepslate_emerald_ore", "minecraft:cobbled_deepslate")],
        "minecraft:emerald", 1),
    Gem("lapis", [("lapis_ore", "minecraft:cobblestone"), ("deepslate_lapis_ore", "minecraft:cobbled_deepslate")],
        "minecraft:lapis_lazuli", 6),
    Gem("redstone", [("redstone_ore", "minecraft:cobblestone"), ("deepslate_redstone_ore", "minecraft:cobbled_deepslate")],
        "minecraft:redstone", 4),
    Gem("quartz", [("nether_quartz_ore", "minecraft:netherrack")], "minecraft:quartz", 1),
    Gem("amethyst", [("amethyst_cluster", None)], "minecraft:amethyst_shard", 4),
]


def gwrite(type_, name, obj):
    write(type_, name, obj, sub=GEM)


GEM_GROWTH_SLURRY_MB = 800


def gem_line():
    for g in GEMS:
        # Cut: an ore block (any of its blocks) -> a chunk, a 50% second chunk and the stone it was in.
        for block, stone in g.ores:
            results = [result(g.chunk), result(g.chunk, chance=0.5)]
            if stone:
                results.append(result(stone))
            gwrite("cutting", block, {
                "type": "create:cutting",
                "ingredients": [item("minecraft:" + block)],
                "processing_time": 100,
                "results": results,
            })
        # Mill: chunk -> grit.
        gwrite("milling", g.id + "_ore_chunk", {
            "type": "create:milling",
            "processing_time": 150,
            "ingredients": [item(g.chunk)],
            "results": [result(g.grit, count=2), result(g.grit, chance=0.25)],
        })
        # Leach (heated): 3 grit + water -> slurry.
        gwrite("mixing", g.id + "_leaching", {
            "type": "create:mixing",
            "heat_requirement": "heated",
            "ingredients": [item(g.grit)] * 3 + [fluid("minecraft:water", 1000)],
            "results": [result(g.slurry, amount=1000)],
        })
        # Flotation (Flotation Cell): 3 grit + Frothing Agent -> 4 Concentrate + waste. Amethyst leaves water, not
        # Tailings, for the same reason as its Centrifuge recipe below. Nothing turns a Concentrate back into grit.
        gwrite("flotation", g.id + "_flotation", {
            "type": MOD + ":flotation",
            "processing_time": FLOTATION_TIME,
            "ingredients": [item(g.grit)] * FLOTATION_DUST + [fluid(FROTHING_AGENT, FROTHING_MB)],
            "results": [result(g.concentrate, count=FLOTATION_CONCENTRATE),
                        result("minecraft:water" if g.id == "amethyst" else TAILINGS, amount=FLOTATION_TAILINGS)],
        })
        # Leach the Concentrate (heated): 3 Concentrate + water -> slurry (4/3 the slurry per grit).
        gwrite("mixing", g.id + "_concentrate_leaching", {
            "type": "create:mixing",
            "heat_requirement": "heated",
            "ingredients": [item(g.concentrate)] * 3 + [fluid("minecraft:water", 1000)],
            "results": [result(g.slurry, amount=1000)],
        })
        # Centrifuge: slurry -> rough gems, a rare flawless one, and Tailings. Amethyst clusters regrow (budding
        # amethyst), so amethyst leaves water instead: Tailings reclaim into metal nuggets, and metal must only ever
        # come from mined ore, never from a renewable source.
        waste = "minecraft:water" if g.id == "amethyst" else TAILINGS
        gwrite("centrifuging", g.id, {
            "type": MOD + ":centrifuging",
            "processing_time": 300,
            "ingredients": [fluid(g.slurry, 1000)],
            "results": [result(g.rough, count=2), result(g.flawless, chance=0.025), result(waste, amount=250)],
        })
        # Grow (superheated): a rough gem is a seed; slurry makes it into four.
        gwrite("mixing", g.id + "_growth", {
            "type": "create:mixing",
            "heat_requirement": "superheated",
            "ingredients": [item(g.rough), fluid(g.slurry, 1000)],
            "results": [result(g.rough, count=4)],
        })
        # Autoclave growth (Ultra heat): 800 mB per seed instead of the mixer's 1000 (3 net per 800 mB against 3 per
        # 1000, x1.25).
        gwrite("autoclaving", g.id + "_growth", {
            "type": MOD + ":autoclaving",
            "ultra": True,
            "processing_time": AUTOCLAVE_TIME,
            "ingredients": [item(g.rough), fluid(g.slurry, GEM_GROWTH_SLURRY_MB)],
            "results": [result(g.rough, count=4)],
        })
        # Polish: sandpaper (by hand or in a Deployer). A flawless rough gem gives three times as many.
        gwrite("sandpaper_polishing", "rough_" + g.id, {
            "type": "create:sandpaper_polishing",
            "ingredients": [item(g.rough)],
            "results": [result(g.gem, count=g.polish) if g.polish > 1 else result(g.gem)],
        })
        gwrite("sandpaper_polishing", "flawless_rough_" + g.id, {
            "type": "create:sandpaper_polishing",
            "ingredients": [item(g.flawless)],
            "results": [result(g.gem, count=3 * g.polish)],
        })


# --------------------------------------------------------------------------------------------------------------------
# Main
# --------------------------------------------------------------------------------------------------------------------

def delete_stale():
    deleted = 0
    for sub in OWNED_DIRS:
        for owned_dir in sorted(RECIPES.glob("*/" + sub)):
            for path in sorted(owned_dir.glob("*.json")):
                if (owned_dir.parent.name, sub, path.stem) not in _written:
                    path.unlink()
                    print("deleted stale", path.relative_to(ROOT), file=sys.stderr)
                    deleted += 1
    return deleted


def main():
    METALS_BY_ID.update({m.id: m for m in METALS})
    for m in METALS:
        grind(m)
        flotation(m)
        leach(m)
        leach_concentrate(m)
        clarify(m)
        centrifuge(m)
        precipitate(m)
        grow(m)
        smelt(m)
        melt(m)
        flux(m)
        dissolve(m)
        pressure_dissolve(m)
        pure_growth(m)
        centrifuge_pure(m)
        finish_pure(m)
        melt_to_molten(m)
        remelt(m)
        cast(m)
    one_offs()
    refinery_chemicals()
    refinery_slag_blocks()
    refinery_molds()
    refinery_tailings()
    alloy_slurries()
    alloy_crystals()
    alloy_growth()
    alloy_molten()
    gem_line()
    deleted = delete_stale()
    print("wrote %d recipes, deleted %d stale files" % (len(_written), deleted))
    alloys = {"bronze": [ALLOY_INGOTS["bronze"]], "steel": [ALLOY_INGOTS["steel"]],
              "electrum": list(ELECTRUM_INGOTS.values()), "blazesteel": [ALLOY_INGOTS["blazesteel"]]}
    ore_yields.report(RECIPES, LANG, METALS, GEMS, alloys, OWNED_DIRS, verbose="--yields" in sys.argv)


if __name__ == "__main__":
    main()

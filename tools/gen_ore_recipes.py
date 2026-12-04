#!/usr/bin/env python3
"""Generates the ore refining recipes under src/main/resources/data/createevenmorerecipes/recipe/<type>/ore/ and
<type>/refinery/ (the chemicals and slag blocks of ore_processing/Refinery.java).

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
    smelt/blast  smelting, blasting   dust or crystal -> ingot (one recipe per mod for modded metals)
    melt         melting      crystal -> ingot + chance (Bulk Melting fan)
    flux         fluxing      crystal -> ingot + larger chance (Bulk Fluxing fan)

Adding a step: write a function that calls write(type, name, obj) (and cond() for conditions), then call it from
main(). Refinery recipes use write(..., sub=REFINERY) and live in the "Refinery" section below. Adding a metal: add a Metal(...) to METALS. Adding a one-off: write it in one_offs().
"""

import json
import sys
from pathlib import Path

ROOT = Path(__file__).resolve().parent.parent
RECIPES = ROOT / "src/main/resources/data/createevenmorerecipes/recipe"
MOD = "createevenmorerecipes"

# The directories this script owns under each recipe type, and every file written this run as (type, sub, name);
# used to delete stale files afterwards.
ORE = "ore"
REFINERY = "refinery"
OWNED_DIRS = (ORE, REFINERY)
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
    """

    def __init__(self, id, *, ingot=None, ingots=None, modded=False, crushed=None, mill_extra=0.5,
                 leach=(3, "minecraft:water", 1000, "heated"), leach_extra=("minecraft:gravel", 0.25),
                 flux_item=None, byproducts=(), slurry_mb=250, grow=(500, 4),
                 melt_chance=0.25, flux_chance=0.5):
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

    @property
    def dust(self):
        return MOD + ":" + self.id + "_ore_dust"

    @property
    def crystal(self):
        return MOD + ":" + self.id + "_crystal"

    @property
    def slurry(self):
        return MOD + ":" + self.id + "_slurry"

    @property
    def dirty_slurry(self):
        return MOD + ":dirty_" + self.id + "_slurry"

    def ingot_variants(self):
        """(file name suffix, mod id or None, ingot item id) for every ingot recipe of this metal."""
        if self.ingots:
            return [("_" + mod, mod, ingot) for mod, ingot in self.ingots.items()]
        return [("", None, self.ingot)]


METALS = [
    Metal("iron", ingot="minecraft:iron_ingot",
          byproducts=(("minecraft:redstone", None, None), ("minecraft:redstone", None, 0.5))),
    Metal("copper", ingot="minecraft:copper_ingot",
          byproducts=(("minecraft:clay_ball", 2, None), ("minecraft:lapis_lazuli", None, 0.25))),
    Metal("gold", ingot="minecraft:gold_ingot",
          byproducts=(("minecraft:quartz", None, None), ("minecraft:quartz", None, 0.5))),
    Metal("zinc", ingot="create:zinc_ingot",
          byproducts=(("minecraft:gunpowder", None, None), ("minecraft:gunpowder", None, 0.25))),
    # Netherite: starts from crushed ancient debris, leaches in lava at superheat, clarifies with blaze powder, and
    # uses flatter numbers. Its ingot is netherite scrap.
    Metal("netherite", ingot="minecraft:netherite_scrap", crushed=MOD + ":crushed_ancient_debris", mill_extra=0.25,
          leach=(2, "minecraft:lava", 1000, "superheated"), leach_extra=("minecraft:blackstone", 0.25),
          flux_item={"item": "minecraft:blaze_powder"},
          byproducts=(("minecraft:gold_nugget", 3, None), ("minecraft:quartz", None, 0.25)),
          slurry_mb=400, grow=(600, 3), melt_chance=0.1, flux_chance=0.25),
    # Modded metals: gated on c:raw_materials/<id>, ingot ids from Create's own blasting/*_compat_* recipes.
    Metal("tin", modded=True,
          ingots={"ic2": "ic2:ingot_tin", "mekanism": "mekanism:ingot_tin", "thermal": "thermal:tin_ingot"},
          byproducts=(("minecraft:clay_ball", None, None), ("minecraft:iron_nugget", 2, 0.25))),
    Metal("lead", modded=True,
          ingots={"immersiveengineering": "immersiveengineering:ingot_lead", "mekanism": "mekanism:ingot_lead",
                  "oreganized": "oreganized:lead_ingot", "thermal": "thermal:lead_ingot"},
          byproducts=(("minecraft:gold_nugget", 2, None), ("minecraft:gunpowder", None, 0.25))),
    Metal("silver", modded=True,
          ingots={"ic2": "ic2:ingot_silver", "iceandfire": "iceandfire:silver_ingot",
                  "immersiveengineering": "immersiveengineering:ingot_silver",
                  "oreganized": "oreganized:silver_ingot", "thermal": "thermal:silver_ingot"},
          byproducts=(("minecraft:amethyst_shard", None, None), ("minecraft:quartz", None, 0.25))),
    Metal("nickel", modded=True,
          ingots={"immersiveengineering": "immersiveengineering:ingot_nickel", "thermal": "thermal:nickel_ingot"},
          byproducts=(("minecraft:iron_nugget", 3, None), ("minecraft:redstone", None, 0.25))),
    Metal("aluminum", modded=True,
          ingots={"ic2": "ic2:ingot_aluminium", "immersiveengineering": "immersiveengineering:ingot_aluminum"},
          byproducts=(("minecraft:red_sand", None, None), ("minecraft:clay_ball", None, 0.25))),
    Metal("uranium", modded=True,
          ingots={"ic2": "ic2:ingot_uranium", "immersiveengineering": "immersiveengineering:ingot_uranium",
                  "mekanism": "mekanism:ingot_uranium"},
          byproducts=(("minecraft:glowstone_dust", None, None), ("minecraft:glowstone_dust", None, 0.5))),
    Metal("osmium", modded=True, ingots={"mekanism": "mekanism:ingot_osmium"},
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
    for source in (m.dust, m.crystal):
        cook(m, "smelting", source, 200)
        cook(m, "blasting", source, 100)


def bulk(m, kind, chance):
    """melting / fluxing: crystal -> ingot + a chance of one more."""
    for suffix, mod, ingot in m.ingot_variants():
        write(kind, m.id + "_crystal" + suffix, with_cond(cond(m, mod), {
            "type": MOD + ":" + kind,
            "ingredients": [item(m.crystal)],
            "results": [result(ingot), result(ingot, chance=chance)],
        }))


def melt(m):
    bulk(m, "melting", m.melt_chance)


def flux(m):
    bulk(m, "fluxing", m.flux_chance)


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
    for m in METALS:
        grind(m)
        leach(m)
        clarify(m)
        centrifuge(m)
        precipitate(m)
        grow(m)
        smelt(m)
        melt(m)
        flux(m)
    one_offs()
    refinery_chemicals()
    refinery_slag_blocks()
    deleted = delete_stale()
    print("wrote %d recipes, deleted %d stale files" % (len(_written), deleted))


if __name__ == "__main__":
    main()

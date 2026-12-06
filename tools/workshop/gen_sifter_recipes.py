#!/usr/bin/env python3
"""Generates every sifting recipe of the Kinetic Sifter. NEVER hand-edit the generated files.

Usage (from the repo root): python3 tools/workshop/gen_sifter_recipes.py

Owns the whole of recipe/sifting/: one file per (material group, mesh), named <group>_<mesh>.json, plus a
<group>_<mesh>_wet.json variant for every group that has metal (an extra 100 mB water ingredient, drained per run; the
Sifter prefers the wet recipe when its tank holds enough water). A recipe has one item ingredient (1 per run), a "mesh"
ingredient (the mesh item that must sit in the mesh slot; it only wears, 1 per run), chanced "results" and, for the
modded metals, "tag_results" (a nugget tag, skipped at roll time when the tag is empty). Better meshes are faster
(TIME_FACTOR) and luckier (the (count, chance) tables below, in mesh order string < netting < iron < bronze < steel <
blazesteel; steel is bronze x 1.2 and blazesteel bronze x 1.4 in expected value). A run rewrites its files and deletes
stale ones, so it must leave `git status` clean.

THE RULE (see CLAUDE.md, "No infinite metal"): sifting may give metal NUGGETS only. It never gives raw ore, crushed ore,
Ore Dust, concentrates, crystals or gems, and no nugget may ever become an input to the ore line. The sifting gravels
may only be consumed by sifting (nothing turns them back into stone). This script enforces it:
  1. every metal result id ends in _nugget, every tag result is c:nuggets/*, and no result id has a forbidden token;
  2. the expected nuggets per sifted item stay <= MAX_NUGGETS for every recipe;
  3. a scan of the whole datapack: no recipe outside recipe/sifting/ takes a sifting gravel as an ingredient, and no
     recipe that makes an ore-line intermediate takes a nugget.
Any violation exits with status 1.
"""

import json
import math
import re
import sys
from pathlib import Path

ROOT = Path(__file__).resolve().parent.parent.parent
DATA = ROOT / "src/main/resources/data"
OUT = DATA / "createevenmorerecipes/recipe/sifting"
MOD = "createevenmorerecipes"

MESHES = ["string", "netting", "iron", "bronze", "steel", "blazesteel"]
# Time = base time of the material x factor (ticks at 16 RPM): better meshes are faster.
TIME_FACTOR = [1.0, 0.8, 0.6, 0.4, 0.3, 0.2]
# Metal nuggets scale with the mesh (string and netting find no metal at all).
METAL_MULT = [0.0, 0.0, 1.0, 1.5, 2.0, 3.0]
# Organic tables: steel and blazesteel continue the bronze trend (expected value x 1.2 and x 1.4).
EXTEND = [1.2, 1.4]
IRON_UP = 2  # the first mesh tier that finds metal
MAX_NUGGETS = 4.0
WATER = {"type": "neoforge:single", "fluid": "minecraft:water", "amount": 100}
WET_HEAVY = 2.0   # wet multiplier for heavy metals
WET_LIGHT = 1.25  # ... and for the rest


def _norm(ev, count):
    """(count, chance) with the given expected value; the count grows when the chance would pass 1."""
    chance = ev / count
    if chance > 1 + 1e-9:
        count = math.ceil(ev - 1e-9)
        chance = ev / count
    chance = min(chance, 1.0)
    return (count, round(chance, 3 if chance < 0.02 else 2))


def p(*chances):
    """A chance table from the four hand-set meshes (string, netting, iron, bronze): each a chance (count 1) or a
    (count, chance) pair. Steel and blazesteel are derived from bronze (expected value x 1.2 / x 1.4)."""
    assert len(chances) == 4
    table = [c if isinstance(c, tuple) else (1, c) for c in chances]
    count, chance = table[3]
    for factor in EXTEND:
        table.append(_norm(count * chance * factor, count))
    return table


def p_up(*chances):
    """A table for the metal-only gravels: four values (iron, bronze, steel, blazesteel), no string or netting."""
    assert len(chances) == 4
    return [None, None] + [c if isinstance(c, tuple) else (1, c) for c in chances]


def scaled(table, factor):
    """The same table with every expected value multiplied by factor."""
    return [None if c is None else _norm(c[0] * c[1] * factor, c[0]) for c in table]


# ---- Loot tables ------------------------------------------------------------------------------------------------
# Organic byproducts: (result id, [(count, chance) per mesh]). The metals of a group are listed separately below.

SEEDS = ["minecraft:wheat_seeds", "minecraft:beetroot_seeds", "minecraft:melon_seeds", "minecraft:pumpkin_seeds"]
SAPLINGS = ["minecraft:oak_sapling", "minecraft:birch_sapling", "minecraft:spruce_sapling", "minecraft:jungle_sapling",
            "minecraft:acacia_sapling", "minecraft:dark_oak_sapling", "minecraft:cherry_sapling",
            "minecraft:mangrove_propagule"]

FLINT = p(0.45, 0.65, 0.85, (2, 0.65))
SAND_LOOT = [("minecraft:clay_ball", p(0.50, 0.70, 1.00, (2, 0.70))),
             ("minecraft:bone_meal", p(0.02, 0.03, 0.05, 0.08)),
             ("minecraft:dead_bush", p(0.02, 0.03, 0.04, 0.06)),
             ("minecraft:string", p(0.02, 0.03, 0.04, 0.06)),
             ("minecraft:stick", p(0.03, 0.04, 0.06, 0.09)),
             ("minecraft:short_grass", p(0.03, 0.04, 0.06, 0.09))]
RED_SAND_LOOT = [(i, scaled(t, 2.0) if i == "minecraft:dead_bush" else t) for i, t in SAND_LOOT]

# Heavy metals get x2 in the wet recipes, the rest x1.25.
HEAVY = {"gold", "silver", "lead", "uranium", "osmium"}
# Vanilla and Create metals are plain item results; the rest are nugget tags (an empty tag is skipped).
ITEM_METALS = {"iron": "minecraft:iron_nugget", "copper": "create:copper_nugget", "zinc": "create:zinc_nugget",
               "gold": "minecraft:gold_nugget"}
TAG_METALS = ["tin", "lead", "silver", "nickel", "aluminum", "uranium", "osmium"]

# Material group -> (ingredient, base time, first mesh tier, organics, metals [(metal, count, chance at Iron Mesh)]).
GROUPS = {
    # Gravel: flint is the main product; sand and seeds beside it; traces of Brimstone, string, sticks and grass.
    "gravel": ({"item": "minecraft:gravel"}, 100, 0,
        [("minecraft:flint", FLINT),
         ("minecraft:sand", p(0.25, 0.35, 0.50, 0.65))]
        + [(seed, p(0.03, 0.04, 0.06, 0.09)) for seed in SEEDS]
        + [("%s:brimstone" % MOD, p(0.02, 0.03, 0.05, 0.08)),
           ("minecraft:string", p(0.03, 0.04, 0.06, 0.09)),
           ("minecraft:stick", p(0.06, 0.08, 0.11, 0.15)),
           ("minecraft:short_grass", p(0.05, 0.07, 0.10, 0.14))],
        [("iron", 1, 0.08), ("copper", 1, 0.03), ("zinc", 1, 0.03)]),
    # Sand: clay balls; traces of bone meal, dead bush, string, sticks and grass.
    "sand": ({"tag": "%s:sifting/sand" % MOD}, 100, 0, SAND_LOOT,
        [("copper", 1, 0.03), ("zinc", 1, 0.02)]),
    # Red sand: the sand table with twice the dead bush.
    "red_sand": ({"tag": "%s:sifting/red_sand" % MOD}, 100, 0, RED_SAND_LOOT,
        [("gold", 2, 0.08)]),
    # Dirt, coarse dirt and rooted dirt: the garden table. No metal.
    "dirt": ({"tag": "%s:sifting/dirt" % MOD}, 80, 0,
        [(seed, p(0.08, 0.11, 0.15, 0.20)) for seed in SEEDS]
        + [(sapling, p(0.015, 0.02, 0.03, 0.04)) for sapling in SAPLINGS]
        + [("minecraft:bone_meal", p(0.05, 0.08, 0.12, 0.18)),
           ("minecraft:stick", p(0.10, 0.14, 0.20, 0.28)),
           ("minecraft:short_grass", p(0.08, 0.12, 0.16, 0.22)),
           ("minecraft:string", p(0.03, 0.04, 0.06, 0.09))],
        []),
    # Soul sand and soul soil: bone meal, Brimstone and a trace of nether wart.
    "soul_soil": ({"tag": "%s:sifting/soul_soil" % MOD}, 120, 0,
        [("minecraft:bone_meal", p(0.35, 0.50, 0.70, (2, 0.60))),
         ("%s:brimstone" % MOD, p(0.10, 0.15, 0.22, 0.30)),
         ("minecraft:nether_wart", p(0.02, 0.03, 0.05, 0.08))],
        [("gold", 1, 0.03)]),
}


def gravel_group(gid, base_time, organics, metals):
    """The eight sifting gravels are prospecting material: Iron Mesh and better only."""
    GROUPS[gid] = ({"item": "%s:%s" % (MOD, gid)}, base_time, IRON_UP, organics, metals)


gravel_group("tuff_gravel", 100, [("minecraft:flint", FLINT)],
             [("iron", 1, 0.05), ("copper", 1, 0.05), ("zinc", 1, 0.05), ("gold", 1, 0.03),
              ("tin", 1, 0.04), ("lead", 1, 0.03)])
gravel_group("deepslate_gravel", 100, [("minecraft:flint", FLINT)],
             [("iron", 1, 0.10), ("gold", 1, 0.04), ("nickel", 1, 0.03), ("silver", 1, 0.02),
              ("osmium", 1, 0.03), ("uranium", 1, 0.01)])
gravel_group("blackstone_gravel", 100, [("minecraft:flint", FLINT)],
             [("gold", 2, 0.08), ("iron", 1, 0.03), ("silver", 1, 0.03), ("lead", 1, 0.02)])
gravel_group("calcite_gravel", 100, [("minecraft:bone_meal", p_up(0.12, 0.18, 0.22, 0.26))],
             [("zinc", 1, 0.08), ("copper", 1, 0.03), ("aluminum", 1, 0.04)])
gravel_group("ochrum_gravel", 120, [], [("gold", 2, 0.20)])
gravel_group("veridium_gravel", 120, [], [("copper", 2, 0.50)])
gravel_group("asurine_gravel", 120, [], [("zinc", 2, 0.25)])
gravel_group("crimsite_gravel", 120, [], [("iron", 2, 0.35)])

# Words (whole tokens of an id) that may never appear in a sifting result.
FORBIDDEN_TOKENS = {"ingot", "ingots", "raw", "crushed", "dust", "ore", "ores", "concentrate", "crystal", "slurry",
                    "diamond", "emerald", "lapis", "quartz", "amethyst", "gem", "gems", "scrap", "redstone"}


def tokens(ident):
    return set(re.split(r"[:/_]", ident))


def fail(message):
    print("FAIL: " + message)
    sys.exit(1)


def organic(item, count, chance):
    bad = tokens(item) & FORBIDDEN_TOKENS
    if bad:
        fail("sifting gives metal or gems only as nuggets: %s (%s)" % (item, ", ".join(sorted(bad))))
    return {"id": item, "count": count, "chance": chance}


def metal_rolls(count, chance, mult):
    """(count, chance) rolls for a metal with the given base chance x multiplier: a guaranteed part when it passes 1."""
    cm = chance * mult
    if cm <= 1 + 1e-9:
        return [(count, round(cm, 3))]
    whole = math.floor(cm + 1e-9)
    frac = cm - whole
    rolls = [(count * whole, 1.0)]
    if frac > 0.005:
        rolls.append((count, round(frac, 3)))
    return rolls


def entry(count, chance):
    out = {}
    if count > 1:
        out["count"] = count
    if chance < 1:
        out["chance"] = chance
    return out


def build(group, tier, wet):
    """The recipe dict of one (group, mesh tier, wet) combination, and its expected nuggets per sifted item."""
    ingredient, base_time, _first, organics, metals = GROUPS[group]
    results, tag_results = [], []
    for item, table in organics:
        count, chance = table[tier]
        results.append(dict(id=item, **entry(count, chance)))
        organic(item, count, chance)
    nuggets = 0.0
    for metal, count, chance in metals if METAL_MULT[tier] > 0 else []:
        factor = (WET_HEAVY if metal in HEAVY else WET_LIGHT) if wet else 1.0
        for n, c in metal_rolls(count, chance, METAL_MULT[tier] * factor):
            nuggets += n * c
            if metal in ITEM_METALS:
                item = ITEM_METALS[metal]
                if not item.endswith("_nugget"):
                    fail("metal result is not a nugget: " + item)
                results.append(dict(id=item, **entry(n, c)))
            else:
                if metal not in TAG_METALS:
                    fail("unknown metal " + metal)
                tag_results.append(dict(tag="c:nuggets/" + metal, **entry(n, c)))
    if len(results) + len(tag_results) > 24:
        fail("%s has more than 24 results" % group)
    recipe = {
        "type": "%s:sifting" % MOD,
        "ingredients": [ingredient, dict(WATER)] if wet else [ingredient],
        "mesh": {"item": "%s:%s_mesh" % (MOD, MESHES[tier])},
        "results": results,
    }
    if tag_results:
        recipe["tag_results"] = tag_results
    recipe["processing_time"] = round(base_time * TIME_FACTOR[tier])
    return recipe, nuggets


# ---- Datapack scan ----------------------------------------------------------------------------------------------

GRAVEL_IDS = {"%s:%s" % (MOD, g) for g in GROUPS if g.endswith("_gravel")}
GRAVEL_TAG = "%s:sifting/gravels" % MOD
RESULT_KEYS = {"results", "result", "output", "outputs"}
INTERMEDIATE = re.compile(r"^(create:crushed_raw_.*|%s:.*(_ore_dust|_concentrate|_crystal|_slurry))$" % MOD)


def refs(node, out):
    """Every item / tag / fluid id mentioned anywhere under node."""
    if isinstance(node, dict):
        for key in ("item", "id", "fluid", "tag"):
            value = node.get(key)
            if isinstance(value, str):
                out.add(("tag:" if key == "tag" else "") + value)
        for value in node.values():
            refs(value, out)
    elif isinstance(node, list):
        for value in node:
            refs(value, out)
    elif isinstance(node, str) and ":" in node and " " not in node:
        out.add(node)


def scan_datapack():
    checked = 0
    for path in sorted(DATA.glob("*/recipe/**/*.json")):
        rel = path.relative_to(DATA)
        data = json.loads(path.read_text())
        if not isinstance(data, dict):
            continue
        checked += 1
        inputs, results = set(), set()
        for key, value in data.items():
            if key in ("type", "category", "group"):
                continue
            refs(value, results if key in RESULT_KEYS else inputs)
        in_sifting = rel.parts[0] == MOD and rel.parts[1:3] == ("recipe", "sifting")
        if not in_sifting and (inputs & GRAVEL_IDS or "tag:" + GRAVEL_TAG in inputs):
            fail("%s takes a sifting gravel as an ingredient" % rel)
        if any(INTERMEDIATE.match(r) for r in results):
            for i in inputs:
                if i.endswith("_nugget") or i.startswith("tag:c:nuggets/"):
                    fail("%s makes an ore-line intermediate from a nugget (%s)" % (rel, i))
    return checked


def main():
    OUT.mkdir(parents=True, exist_ok=True)
    wanted, peak = {}, {}
    for group, (_ing, _time, first, _org, metals) in GROUPS.items():
        for tier, mesh in enumerate(MESHES):
            if tier < first:
                continue
            for wet in (False, True):
                if wet and (not metals or METAL_MULT[tier] == 0):
                    continue
                recipe, nuggets = build(group, tier, wet)
                if nuggets > MAX_NUGGETS:
                    fail("%s %s%s gives %.2f nuggets per item (max %.1f)" % (group, mesh, " wet" if wet else "", nuggets, MAX_NUGGETS))
                peak[group] = max(peak.get(group, 0.0), nuggets)
                wanted["%s_%s%s.json" % (group, mesh, "_wet" if wet else "")] = recipe
    for old in OUT.glob("*.json"):
        if old.name not in wanted:
            old.unlink()
    for name, data in wanted.items():
        (OUT / name).write_text(json.dumps(data, indent=2) + "\n")
    checked = scan_datapack()
    print("Wrote %d sifting recipes; scanned %d datapack recipes (checks 1-3 passed)." % (len(wanted), checked))
    print("Max expected nuggets per sifted item:")
    for group, value in peak.items():
        print("  %-18s %.3f" % (group, value))


if __name__ == "__main__":
    main()

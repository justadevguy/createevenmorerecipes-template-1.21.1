#!/usr/bin/env python3
"""Generates every sifting recipe of the Kinetic Sifter. NEVER hand-edit the generated files.

Usage (from the repo root): python3 tools/workshop/gen_sifter_recipes.py

Owns the whole of recipe/sifting/: one file per (material group, mesh), named <group>_<mesh>.json. A recipe has one item
ingredient (1 per run), a "mesh" ingredient (the mesh item that must sit in the mesh slot; it only wears, 1 per run)
and chanced results. Better meshes are faster (TIME_FACTOR) and luckier (the (count, chance) tables below, in mesh
order string < netting < iron < bronze). A run rewrites its files and deletes stale ones, so it must leave
`git status` clean.

THE RULE (see CLAUDE.md, Ore Refining): no renewable metal. Nothing here may give a metal item, an ore, a nugget or a
gem; sifting is for flint, clay, seeds, saplings, bone meal and similar. Keep it that way when adding loot.
"""

import json
from pathlib import Path

ROOT = Path(__file__).resolve().parent.parent.parent
OUT = ROOT / "src/main/resources/data/createevenmorerecipes/recipe/sifting"
MOD = "createevenmorerecipes"

MESHES = ["string", "netting", "iron", "bronze"]
# Time = base time of the material x factor (ticks at 16 RPM): better meshes are faster.
TIME_FACTOR = [1.0, 0.8, 0.6, 0.4]


def p(*chances):
    """A chance table: one value per mesh, each a chance (count 1) or a (count, chance) pair."""
    assert len(chances) == 4
    return [c if isinstance(c, tuple) else (1, c) for c in chances]


# ---- Loot tables ------------------------------------------------------------------------------------------------
# Material group -> (ingredient, base time, [(result id, [(count, chance) per mesh])]).

SEEDS = ["minecraft:wheat_seeds", "minecraft:beetroot_seeds", "minecraft:melon_seeds", "minecraft:pumpkin_seeds"]
SAPLINGS = ["minecraft:oak_sapling", "minecraft:birch_sapling", "minecraft:spruce_sapling", "minecraft:jungle_sapling",
            "minecraft:acacia_sapling", "minecraft:dark_oak_sapling", "minecraft:cherry_sapling",
            "minecraft:mangrove_propagule"]

GROUPS = {
    # Gravel: flint is the main product; sand and seeds beside it; traces of Brimstone, string, sticks and grass.
    "gravel": ({"item": "minecraft:gravel"}, 100,
        [("minecraft:flint", p(0.45, 0.65, 0.85, (2, 0.65))),
         ("minecraft:sand", p(0.25, 0.35, 0.50, 0.65))]
        + [(seed, p(0.03, 0.04, 0.06, 0.09)) for seed in SEEDS]
        + [("%s:brimstone" % MOD, p(0.02, 0.03, 0.05, 0.08)),
           ("minecraft:string", p(0.03, 0.04, 0.06, 0.09)),
           ("minecraft:stick", p(0.06, 0.08, 0.11, 0.15)),
           ("minecraft:short_grass", p(0.05, 0.07, 0.10, 0.14))]),
    # Sand (and red sand): clay balls; traces of bone meal, dead bush, string, sticks and grass.
    "sand": ({"tag": "minecraft:sand"}, 100,
        [("minecraft:clay_ball", p(0.50, 0.70, 1.00, (2, 0.70))),
         ("minecraft:bone_meal", p(0.02, 0.03, 0.05, 0.08)),
         ("minecraft:dead_bush", p(0.02, 0.03, 0.04, 0.06)),
         ("minecraft:string", p(0.02, 0.03, 0.04, 0.06)),
         ("minecraft:stick", p(0.03, 0.04, 0.06, 0.09)),
         ("minecraft:short_grass", p(0.03, 0.04, 0.06, 0.09))]),
    # Dirt, coarse dirt and rooted dirt: the garden table.
    "dirt": ({"tag": "%s:sifting/dirt" % MOD}, 80,
        [(seed, p(0.08, 0.11, 0.15, 0.20)) for seed in SEEDS]
        + [(sapling, p(0.015, 0.02, 0.03, 0.04)) for sapling in SAPLINGS]
        + [("minecraft:bone_meal", p(0.05, 0.08, 0.12, 0.18)),
           ("minecraft:stick", p(0.10, 0.14, 0.20, 0.28)),
           ("minecraft:short_grass", p(0.08, 0.12, 0.16, 0.22)),
           ("minecraft:string", p(0.03, 0.04, 0.06, 0.09))]),
    # Soul sand and soul soil: bone meal, Brimstone and a trace of nether wart.
    "soul_soil": ({"tag": "%s:sifting/soul_soil" % MOD}, 120,
        [("minecraft:bone_meal", p(0.35, 0.50, 0.70, (2, 0.60))),
         ("%s:brimstone" % MOD, p(0.10, 0.15, 0.22, 0.30)),
         ("minecraft:nether_wart", p(0.02, 0.03, 0.05, 0.08))]),
}

FORBIDDEN = ("nugget", "ingot", "_ore", "raw_", "dust", "scrap", "diamond", "emerald", "lapis", "redstone", "quartz",
             "amethyst", "crystal", "gem")


def result(item, count, chance):
    assert not any(word in item for word in FORBIDDEN), "no metal or gems from sifting: " + item
    out = {"id": item}
    if count > 1:
        out["count"] = count
    if chance < 1:
        out["chance"] = chance
    return out


def main():
    OUT.mkdir(parents=True, exist_ok=True)
    wanted = {}
    for group, (ingredient, base_time, loot) in GROUPS.items():
        for tier, mesh in enumerate(MESHES):
            results = []
            for item, table in loot:
                count, chance = table[tier]
                results.append(result(item, count, chance))
            wanted["%s_%s.json" % (group, mesh)] = {
                "type": "%s:sifting" % MOD,
                "ingredients": [ingredient],
                "mesh": {"item": "%s:%s_mesh" % (MOD, mesh)},
                "results": results,
                "processing_time": round(base_time * TIME_FACTOR[tier]),
            }
    for old in OUT.glob("*.json"):
        if old.name not in wanted:
            old.unlink()
    for name, data in wanted.items():
        (OUT / name).write_text(json.dumps(data, indent=2) + "\n")
    print("Wrote %d sifting recipes." % len(wanted))


if __name__ == "__main__":
    main()

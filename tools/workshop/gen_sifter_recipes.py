#!/usr/bin/env python3
"""Generates every sifting recipe of the Kinetic Sifter. NEVER hand-edit the generated files.

Usage (from the repo root): python3 tools/workshop/gen_sifter_recipes.py

Owns the whole of recipe/sifting/: one file per (material group, mesh), named <group>_<mesh>.json, plus a
<group>_<mesh>_wet.json variant for every group that has metal (an extra 100 mB water ingredient, drained per run; the
Sifter prefers the wet recipe when its tank holds enough water). A recipe has one item ingredient (1 per run), a "mesh"
ingredient (the mesh item that must sit in the mesh slot; it only wears, 1 per run), chanced "results" and, for the
modded metals, "tag_results" (a nugget tag, skipped at roll time when the tag is empty). Better meshes are faster
(TIME_FACTOR) and luckier (the (count, chance) tables below, in mesh order string < netting < iron < bronze < cast iron
< steel < blazesteel; cast iron is bronze x 1.1, steel bronze x 1.2 and blazesteel bronze x 1.4 in expected value). A run rewrites its files and deletes
stale ones, so it must leave `git status` clean.

Every group has a MINIMUM MESH (the `first` field of GROUPS): no file exists below it. Organic groups (clay, moss, mud,
podzol, mycelium, the nylia, the ten leaves, dirt, sand, ...) start at string; the sifting gravels are prospecting
material (iron; scoria, scorchia, netherrack and basalt gravel bronze; end stone gravel steel). Besides the dry recipe a
group with metal gets a `_wet` variant (100 mB water per run: heavy metals x2, the rest x1.25) and, for the hot groups
in LAVA_GROUPS, a Blazesteel-only `<group>_blazesteel_lava.json` (100 mB lava: heavy metals x3, the rest x1.5). Sand,
red sand and gravel also give pottery sherds (SHERDS) on the Steel and Blazesteel meshes, in the dry and wet recipes.
The same run rewrites the shift tooltips of the 18 sifting gravels in en_us.json (one contiguous block after the
`info.workshop.sifter_wet` line), built from the same tables, so the numbers cannot drift.

THE RULE (see CLAUDE.md, "No infinite metal"): sifting may give metal NUGGETS only. It never gives raw ore, crushed ore,
Ore Dust, concentrates, crystals or gems, and no nugget may ever become an input to the ore line. The sifting gravels
may only be consumed by sifting (nothing turns them back into stone). This script enforces it:
  1. every metal result id ends in _nugget, every tag result is c:nuggets/*, and no result id has a forbidden token;
     (ALLOWED_RESULTS names the exceptions: glowstone dust is not part of the ore or gem line);
  2. the expected nuggets per sifted item stay <= MAX_NUGGETS for every recipe (lava ones included);
  3. a scan of the whole datapack: no recipe outside recipe/sifting/ takes a sifting gravel as an ingredient (a recipe
     that only MAKES a gravel is fine), and no recipe that makes an ore-line intermediate takes a nugget.
Further checks: a recipe has at most 24 results + tag results (the Java `validate` limit); a product that crafts back
into its own input stays under 4 per input (clay balls per Clay Block, pointed dripstone per Dripstone Gravel); no item
is in two sifting group tags and every group tag file exists.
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

MESHES = ["string", "netting", "iron", "bronze", "cast_iron", "steel", "blazesteel"]
# Time = base time of the material x factor (ticks at 16 RPM): better meshes are faster.
TIME_FACTOR = [1.0, 0.8, 0.6, 0.4, 0.35, 0.3, 0.2]
# Metal nuggets scale with the mesh (string and netting find no metal at all).
METAL_MULT = [0.0, 0.0, 1.0, 1.5, 1.75, 2.0, 3.0]
# Organic tables: cast iron, steel and blazesteel continue the bronze trend (expected value x 1.1, x 1.2 and x 1.4).
EXTEND = [1.1, 1.2, 1.4]
IRON_UP = 2  # the first mesh tier that finds metal
MAX_NUGGETS = 4.0
WATER = {"type": "neoforge:single", "fluid": "minecraft:water", "amount": 100}
WET_HEAVY = 2.0   # wet multiplier for heavy metals
WET_LIGHT = 1.25  # ... and for the rest
LAVA = {"type": "neoforge:single", "fluid": "minecraft:lava", "amount": 100}
LAVA_HEAVY = 3.0  # the Blazesteel "hot wash" multipliers
LAVA_LIGHT = 1.5
MAX_RESULTS = 24  # results + tag results per recipe (the Java validate limit)
# Mode -> (fluid ingredient or None, heavy multiplier, light multiplier).
MODES = {"dry": (None, 1.0, 1.0), "wet": (WATER, WET_HEAVY, WET_LIGHT), "lava": (LAVA, LAVA_HEAVY, LAVA_LIGHT)}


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
    (count, chance) pair. Cast iron, steel and blazesteel are derived from bronze (expected value x 1.1 / x 1.2 / x 1.4)."""
    assert len(chances) == 4
    table = [c if isinstance(c, tuple) else (1, c) for c in chances]
    count, chance = table[3]
    for factor in EXTEND:
        table.append(_norm(count * chance * factor, count))
    return table


def p_up(*chances):
    """A table for the metal-only gravels: four values (iron, bronze, steel, blazesteel), no string or netting; the
    cast iron value is derived from bronze (expected value x 1.1)."""
    assert len(chances) == 4
    table = [c if isinstance(c, tuple) else (1, c) for c in chances]
    count, chance = table[1]
    table.insert(2, _norm(count * chance * EXTEND[0], count))
    return [None, None] + table


def P(*percents):
    """Like p, but every value is a percent (or a (count, percent) pair): P(40, 50, 60, (2, 70))."""
    return p(*[(c[0], round(c[1] / 100, 4)) if isinstance(c, tuple) else round(c / 100, 4) for c in percents])


def P_from(iron, bronze):
    """A table for a group with a minimum mesh: the iron and bronze percents, cast iron, steel and blazesteel derived from bronze
    (a group whose minimum is bronze or steel only uses the iron value to read as a table)."""
    table = P(0, 0, iron, bronze)
    return [None, None] + table[2:]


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


BRONZE_UP = 3
STEEL_UP = 5


def gravel_group(gid, base_time, organics, metals, first=IRON_UP):
    """The sifting gravels are prospecting material: Iron Mesh and better only (a few need Bronze or Steel)."""
    GROUPS[gid] = ({"item": "%s:%s" % (MOD, gid)}, base_time, first, organics, metals)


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

# Ten more rock gravels. Organic tables are (iron, bronze) percents; steel and blazesteel are derived from bronze.
gravel_group("granite_gravel", 100, [("minecraft:flint", FLINT)],
             [("copper", 1, 0.06), ("iron", 1, 0.05), ("tin", 1, 0.04), ("gold", 1, 0.02)])
gravel_group("diorite_gravel", 100, [],
             [("zinc", 1, 0.06), ("aluminum", 1, 0.05), ("nickel", 1, 0.03)])
gravel_group("andesite_gravel", 100, [("minecraft:flint", FLINT)],
             [("zinc", 1, 0.07), ("iron", 1, 0.06), ("copper", 1, 0.03)])
gravel_group("dripstone_gravel", 100, [("minecraft:clay_ball", P_from(30, 45)),
                                        ("minecraft:pointed_dripstone", P_from(4, 6))],
             [("copper", 2, 0.08)])
gravel_group("limestone_gravel", 100, [("minecraft:bone_meal", p_up(0.12, 0.18, 0.22, 0.26))],
             [("zinc", 1, 0.05), ("aluminum", 1, 0.05)])
gravel_group("scoria_gravel", 120, [("minecraft:magma_cream", P_from(3, 5))],
             [("iron", 2, 0.15), ("nickel", 1, 0.04)], first=BRONZE_UP)
gravel_group("scorchia_gravel", 120, [],
             [("gold", 2, 0.12), ("lead", 1, 0.04), ("silver", 1, 0.03)], first=BRONZE_UP)
gravel_group("netherrack_gravel", 100, [("minecraft:glowstone_dust", P_from(10, 15)),
                                         ("%s:brimstone" % MOD, P_from(8, 12)),
                                         ("minecraft:nether_wart", P_from(3, 5))],
             [("gold", 1, 0.06)], first=BRONZE_UP)
gravel_group("basalt_gravel", 120, [],
             [("iron", 1, 0.06), ("nickel", 1, 0.04), ("lead", 1, 0.03), ("osmium", 1, 0.02)], first=BRONZE_UP)
gravel_group("end_stone_gravel", 140, [("minecraft:chorus_fruit", P_from(15, 22)),
                                        ("minecraft:ender_pearl", P_from(1, 1.5))],
             [("iron", 1, 0.03), ("gold", 1, 0.03), ("osmium", 1, 0.04), ("uranium", 1, 0.02)], first=STEEL_UP)

# The sifting gravels in display order (existing eight first), and the ones that can be washed in lava.
SIFTING_GRAVELS = [g for g in GROUPS if g.endswith("_gravel")]
LAVA_GROUPS = {"netherrack_gravel", "scoria_gravel", "scorchia_gravel", "basalt_gravel", "blackstone_gravel", "soul_soil"}

# ---- Organic groups: no metal, so no wet recipes; all six meshes. Percents on string / netting / iron / bronze.
# Each group's ingredient is an item tag (the tag file lists the blocks) or one plain item.
TAG = "%s:sifting/" % MOD


def organic_group(gid, ingredient, base_time, rows):
    GROUPS[gid] = (ingredient, base_time, 0, [(item, P(*vals)) for item, *vals in rows], [])


organic_group("clay", {"item": "minecraft:clay"}, 80, [
    ("minecraft:clay_ball", (2, 40), (2, 50), (2, 60), (2, 70)),
    ("minecraft:sand", 10, 14, 20, 28),
    ("minecraft:seagrass", 4, 6, 8, 11),
    ("minecraft:kelp", 3, 4, 6, 9),
    ("minecraft:lily_pad", 2, 3, 4, 6),
    ("minecraft:sugar_cane", 2, 3, 4, 6),
    ("minecraft:sea_pickle", 1, 1.5, 2, 3)])
organic_group("moss", {"tag": TAG + "moss"}, 80, [
    ("minecraft:moss_carpet", 30, 40, 55, 70),
    ("minecraft:azalea", 3, 4, 6, 8),
    ("minecraft:flowering_azalea", 2, 3, 4, 6),
    ("minecraft:small_dripleaf", 2, 3, 4, 6),
    ("minecraft:big_dripleaf", 1.5, 2, 3, 4),
    ("minecraft:glow_berries", 3, 4, 6, 8),
    ("minecraft:hanging_roots", 3, 4, 6, 8),
    ("minecraft:spore_blossom", 0, 0, 0, 0.5)])
organic_group("mud", {"tag": TAG + "mud"}, 80, [
    ("minecraft:clay_ball", 20, 28, 40, 55),
    ("minecraft:mangrove_propagule", 2, 3, 4, 6),
    ("minecraft:mangrove_roots", 4, 6, 8, 11),
    ("minecraft:wheat_seeds", 4, 6, 8, 11),
    ("minecraft:slime_ball", 0.5, 1, 1.5, 2)])
organic_group("podzol", {"tag": TAG + "podzol"}, 80, [
    ("minecraft:spruce_sapling", 3, 4, 6, 8),
    ("minecraft:fern", 5, 7, 10, 14),
    ("minecraft:large_fern", 1.5, 2, 3, 4),
    ("minecraft:sweet_berries", 3, 4, 6, 8),
    ("minecraft:brown_mushroom", 3, 4, 6, 8),
    ("minecraft:stick", 8, 11, 15, 20)])
organic_group("mycelium", {"tag": TAG + "mycelium"}, 80, [
    ("minecraft:red_mushroom", 5, 7, 10, 14),
    ("minecraft:brown_mushroom", 5, 7, 10, 14)])
organic_group("crimson_nylium", {"tag": TAG + "crimson_nylium"}, 100, [
    ("minecraft:crimson_fungus", 4, 6, 8, 11),
    ("minecraft:crimson_roots", 8, 11, 15, 20),
    ("minecraft:weeping_vines", 3, 4, 6, 8),
    ("minecraft:nether_wart", 2, 3, 5, 8),
    ("minecraft:shroomlight", 0, 0, 0, 1)])
organic_group("warped_nylium", {"tag": TAG + "warped_nylium"}, 100, [
    ("minecraft:warped_fungus", 4, 6, 8, 11),
    ("minecraft:warped_roots", 8, 11, 15, 20),
    ("minecraft:nether_sprouts", 8, 11, 15, 20),
    ("minecraft:twisting_vines", 3, 4, 6, 8),
    ("minecraft:shroomlight", 0, 0, 0, 1)])

# Leaves: sticks, the matching sapling and a signature drop.
LEAF_SAPLING = {"azalea": "minecraft:azalea", "flowering_azalea": "minecraft:flowering_azalea",
                "mangrove": "minecraft:mangrove_propagule"}
LEAF_EXTRA = {"oak": ("minecraft:apple", 1.5, 2, 3, 4), "dark_oak": ("minecraft:apple", 1.5, 2, 3, 4),
              "jungle": ("minecraft:cocoa_beans", 2, 3, 4, 6), "cherry": ("minecraft:pink_petals", 3, 4, 6, 8)}
for wood in ["oak", "spruce", "birch", "jungle", "acacia", "dark_oak", "mangrove", "cherry", "azalea", "flowering_azalea"]:
    rows = [("minecraft:stick", 30, 40, 55, 70),
            (LEAF_SAPLING.get(wood, "minecraft:%s_sapling" % wood), 5, 7, 10, 14)]
    if wood in LEAF_EXTRA:
        rows.append(LEAF_EXTRA[wood])
    organic_group(wood + "_leaves", {"item": "minecraft:%s_leaves" % wood}, 40, rows)

# Archaeology: pottery sherds on the Steel and Blazesteel meshes only (a plain result each), dry and wet.
SHERD_CHANCE = {5: 0.003, 6: 0.005}
SHERDS = {
    "sand": ["archer", "miner", "prize", "skull", "arms_up", "brewer"],
    "gravel": ["angler", "shelter", "snort", "blade", "explorer", "mourner", "plenty"],
    "red_sand": ["burn", "danger", "friend", "heart", "heartbreak", "howl", "sheaf"],
}

# Words (whole tokens of an id) that may never appear in a sifting result.
FORBIDDEN_TOKENS = {"ingot", "ingots", "raw", "crushed", "dust", "ore", "ores", "concentrate", "crystal", "slurry",
                    "diamond", "emerald", "lapis", "quartz", "amethyst", "gem", "gems", "scrap", "redstone"}
# Results exempt from the token check. Glowstone dust has the token "dust" but is not part of the ore or gem line.
ALLOWED_RESULTS = {"minecraft:glowstone_dust"}
# (group, result) -> the most this result may average per input item: it crafts back into the input, so a higher
# expected count would be a dupe (4 clay balls = 1 Clay Block, 4 pointed dripstone = 1 Dripstone Block).
SELF_RETURN_LIMIT = 3.99
SELF_RETURN = {("clay", "minecraft:clay_ball"), ("dripstone_gravel", "minecraft:pointed_dripstone")}


def tokens(ident):
    return set(re.split(r"[:/_]", ident))


def fail(message):
    print("FAIL: " + message)
    sys.exit(1)


def organic(item, count, chance):
    bad = set() if item in ALLOWED_RESULTS else tokens(item) & FORBIDDEN_TOKENS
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


def build(group, tier, mode):
    """The recipe dict of one (group, mesh tier, mode) combination (mode: dry, wet or lava), its expected nuggets per
    sifted item and its expected count of every result item."""
    ingredient, base_time, _first, organics, metals = GROUPS[group]
    fluid, heavy_mult, light_mult = MODES[mode]
    results, tag_results = [], []
    expected = {}
    for item, table in organics:
        count, chance = table[tier]
        if count * chance <= 0:
            continue  # not found on this mesh (e.g. a trace that only bronze and up find)
        results.append(dict(id=item, **entry(count, chance)))
        organic(item, count, chance)
        expected[item] = expected.get(item, 0.0) + count * chance
    if tier in SHERD_CHANCE and mode != "lava":
        for sherd in SHERDS.get(group, []):
            item = "minecraft:%s_pottery_sherd" % sherd
            results.append(dict(id=item, chance=SHERD_CHANCE[tier]))
            organic(item, 1, SHERD_CHANCE[tier])
    nuggets = 0.0
    for metal, count, chance in metals if METAL_MULT[tier] > 0 else []:
        factor = heavy_mult if metal in HEAVY else light_mult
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
    if len(results) + len(tag_results) > MAX_RESULTS:
        fail("%s has more than %d results" % (group, MAX_RESULTS))
    recipe = {
        "type": "%s:sifting" % MOD,
        "ingredients": [ingredient, dict(fluid)] if fluid else [ingredient],
        "mesh": {"item": "%s:%s_mesh" % (MOD, MESHES[tier])},
        "results": results,
    }
    if tag_results:
        recipe["tag_results"] = tag_results
    recipe["processing_time"] = round(base_time * TIME_FACTOR[tier])
    return recipe, nuggets, len(results) + len(tag_results), expected


# ---- Input tags -------------------------------------------------------------------------------------------------

TAG_DIR = DATA / MOD / "tags/item/sifting"


def check_input_tags():
    """Every tag ingredient has its tag file, and no item is in two groups (no stack may match two groups)."""
    owner = {}
    for group, (ingredient, *_rest) in GROUPS.items():
        if "tag" in ingredient:
            name = ingredient["tag"].split("/", 1)[1]
            path = TAG_DIR / (name + ".json")
            if not path.exists():
                fail("%s: tag file %s is missing" % (group, path.relative_to(ROOT)))
            values = json.loads(path.read_text())["values"]
        else:
            values = [ingredient["item"]]
        for value in values:
            if not isinstance(value, str) or value.startswith("#"):
                fail("%s: tag %s must list plain item ids" % (group, ingredient))
            if value in owner and owner[value] != group:
                fail("%s is an input of two sifting groups: %s and %s" % (value, owner[value], group))
            owner[value] = group


# ---- Datapack scan ----------------------------------------------------------------------------------------------

GRAVEL_IDS = {"%s:%s" % (MOD, g) for g in SIFTING_GRAVELS}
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


# ---- Shift tooltips ---------------------------------------------------------------------------------------------

LANG = ROOT / "src/main/resources/assets/createevenmorerecipes/lang/en_us.json"
LANG_ANCHOR = '  "createevenmorerecipes.info.workshop.sifter_wet": '


def pct(chance):
    return ("%.2f" % (chance * 100)).rstrip("0").rstrip(".") + "%%"


def item_name(item):
    return item.split(":")[1].replace("_", " ")


def a_mesh(tier):
    name = "%s Mesh" % MESHES[tier].replace("_", " ").title()
    return ("an _%s_" if name[0] in "AEIOU" else "a _%s_") % name


def fmt_rolls(rolls):
    parts = []
    for n, c in rolls:
        if c >= 1:
            parts.append("always %d" % n)
        else:
            parts.append(("%dx at %s" % (n, pct(c))) if n > 1 else pct(c))
    return " + ".join(parts)


def join(names):
    names = ["_%s_" % n for n in names]
    return names[0] if len(names) == 1 else ", ".join(names[:-1]) + " and " + names[-1]


def wash_sentence(metals, heavy_mult, light_mult):
    heavy = [m for m, _c, _x in metals if m in HEAVY]
    light = [m for m, _c, _x in metals if m not in HEAVY]
    parts = []
    if heavy:
        parts.append("%s nuggets _%gx_ as often" % (join(heavy), heavy_mult))
    if light:
        parts.append("%s nuggets _%gx_ as often" % (join(light), light_mult))
    return " and ".join(parts)


def tooltip_lines():
    """The generated shift-tooltip keys of the sifting gravels, in en_us.json order."""
    out = []
    for gid in SIFTING_GRAVELS:
        _ing, _time, first, organics, metals = GROUPS[gid]
        key = "block.%s.%s.tooltip." % (MOD, gid)
        mesh = a_mesh(first)
        found = []
        for metal, count, chance in metals:
            found.append("_%s_ %s" % (metal, fmt_rolls(metal_rolls(count, chance, METAL_MULT[first]))))
        sifted = "On %s, nuggets per item: %s." % (mesh, ", ".join(found))
        drops = ["_%s_ %s" % (item_name(i), fmt_rolls([table[first]]))
                 for i, table in organics if table[first][0] * table[first][1] > 0]
        if drops:
            sifted += " Also gives " + ", ".join(drops) + "."
        tag_metals = [m for m, _c, _x in metals if m in TAG_METALS]
        if tag_metals:
            sifted += " The %s nuggets only drop when another mod adds them." % join(tag_metals)
        sifted += " Better meshes find more, and faster."
        washed = "With water in the Sifter's tank (100 mB per item): %s." % wash_sentence(metals, WET_HEAVY, WET_LIGHT)
        if gid in LAVA_GROUPS:
            washed += (" On a _Blazesteel Mesh_, lava in the tank (100 mB per item) finds %s."
                       % wash_sentence(metals, LAVA_HEAVY, LAVA_LIGHT))
        summary = "Sifted on a _Kinetic Sifter_ with %s or better, it gives metal nuggets%s." % (
            mesh, " and the odd byproduct" if organics else "")
        out += [(key + "summary", summary), (key + "condition1", "When sifted"), (key + "behaviour1", sifted),
                (key + "condition2", "When washed"), (key + "behaviour2", washed)]
    return out


def write_lang():
    """Rewrite the generated tooltip block in en_us.json: one contiguous block after LANG_ANCHOR, key order and
    formatting of the rest untouched. Returns whether the file changed."""
    texts = tooltip_lines()
    prefixes = tuple('  "block.%s.%s.tooltip.' % (MOD, g) for g in SIFTING_GRAVELS)
    old = LANG.read_text(encoding="utf-8")
    lines = [l for l in old.split("\n") if not l.startswith(prefixes)]
    at = [i for i, l in enumerate(lines) if l.startswith(LANG_ANCHOR)]
    if len(at) != 1:
        fail("lang anchor %s not found exactly once" % LANG_ANCHOR.strip())
    block = ['  "%s": %s,' % (k, json.dumps(v, ensure_ascii=False)) for k, v in texts]
    lines[at[0] + 1:at[0] + 1] = block
    new = "\n".join(lines)
    json.loads(new)  # must stay valid JSON
    if new != old:
        LANG.write_text(new, encoding="utf-8")
    return new != old


RED_ROCK_TIME = 80
RED_ROCK_RESULTS = [("%s:cinnabar_flakes" % MOD, 1, 1.0), ("%s:red_silt" % MOD, 1, 0.25)]


def main():
    OUT.mkdir(parents=True, exist_ok=True)
    check_input_tags()
    wanted, peak, peak_results = {}, {}, {}
    for group, (_ing, _time, first, _org, metals) in GROUPS.items():
        for tier, mesh in enumerate(MESHES):
            if tier < first:
                continue
            modes = ["dry"]
            if metals and METAL_MULT[tier] > 0:
                modes.append("wet")
                if group in LAVA_GROUPS and tier == len(MESHES) - 1:
                    modes.append("lava")
            for mode in modes:
                recipe, nuggets, n_results, expected = build(group, tier, mode)
                label = "%s %s%s" % (group, mesh, "" if mode == "dry" else " " + mode)
                if nuggets > MAX_NUGGETS:
                    fail("%s gives %.2f nuggets per item (max %.1f)" % (label, nuggets, MAX_NUGGETS))
                for g, item in SELF_RETURN:
                    if g == group and expected.get(item, 0.0) > SELF_RETURN_LIMIT:
                        fail("%s gives %.2f x %s per item (max %.2f): it crafts back into the input"
                             % (label, expected[item], item, SELF_RETURN_LIMIT))
                peak[group] = max(peak.get(group, 0.0), nuggets)
                peak_results[group] = max(peak_results.get(group, 0), n_results)
                suffix = "" if mode == "dry" else "_" + mode
                wanted["%s_%s%s.json" % (group, mesh, suffix)] = recipe
    # Redstone Synthesis step 2: wet-only Red Rock Grit -> Cinnabar Flakes (+ Red Silt), any mesh, no dry recipe.
    # Flakes are not metal (the token check runs on them); the grit is only an input.
    for tier, mesh in enumerate(MESHES):
        results = [dict(id=item, **entry(count, chance)) for item, count, chance in RED_ROCK_RESULTS]
        for item, count, chance in RED_ROCK_RESULTS:
            organic(item, count, chance)
        wanted["red_rock_grit_%s_wet.json" % mesh] = {
            "type": "%s:sifting" % MOD,
            "ingredients": [{"item": "%s:red_rock_grit" % MOD}, dict(WATER)],
            "mesh": {"item": "%s:%s_mesh" % (MOD, MESHES[tier])},
            "results": results,
            "processing_time": round(RED_ROCK_TIME * TIME_FACTOR[tier]),
        }
    for old in OUT.glob("*.json"):
        if old.name not in wanted:
            old.unlink()
    for name, data in wanted.items():
        (OUT / name).write_text(json.dumps(data, indent=2) + "\n")
    checked = scan_datapack()
    lang_changed = write_lang()
    print("Wrote %d sifting recipes; scanned %d datapack recipes (checks passed)." % (len(wanted), checked))
    print("Sifting gravel tooltips in en_us.json: %s." % ("rewritten" if lang_changed else "unchanged"))
    print("Max expected nuggets per sifted item / max results (limit %d):" % MAX_RESULTS)
    for group, value in peak.items():
        print("  %-22s %.3f  %2d" % (group, value, peak_results[group]))


if __name__ == "__main__":
    main()

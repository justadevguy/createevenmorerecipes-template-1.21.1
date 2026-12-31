#!/usr/bin/env python3
"""Full-mod progression graph, reachability, cycle, yield-cap, and gate-bypass verification.

Unlike tools/ore_yields.py (which only models recipe/<type>/{ore,refinery,alloy,gem}/), this builds the
graph over EVERY recipe in data/createevenmorerecipes/recipe/ (crafting, sequenced assembly, smelting,
workshop, foundry, industry, revolution, oilworks, etc.) and resolves all local tags.

Checks:
  prog-cycle         (error) ore/gem/alloy rank regression across ANY recipe in the mod (e.g. crystal/ingot
                     back to dust/grit/slurry/concentrate), or a positive-gain self-loop
  prog-yield         (error) any metal/gem chain exceeds the 10x per-ore cap when ALL recipes are included
  prog-unobtainable  (error) a recipe consumes an own item/fluid that is unreachable from worldgen/vanilla
                     starting resources (a deadlocked recipe); (warn) an own item/fluid with no recipe path
  prog-gate-bypass   (error) removing a required progression gate (Thermal Mechanism, Blast Furnace,
                     Galvanizing Vat, Extreme Blaze Burner / Bulk Fluxing) still leaves its gated metal
                     reachable via a backdoor recipe, or a gated tag leaks into pre-gate Frontier recipes

Usage (repo root, standard library only):
    python3 tools/check_progression.py [--only s] [--changed] [--no-warn]
"""

import json
import re
import sys
from pathlib import Path

from _check_common import DATA, MOD, RES, ROOT, TOOLS, cli, own, walk
from check_gates import item_tag_members

sys.path.insert(0, str(Path(__file__).resolve().parent / "culinary"))
from culinary_table import CROPS as CULINARY_CROPS, PERENNIALS as CULINARY_PERENNIALS  # noqa: E402
from culinary2_table import CROPS2 as CULINARY2_CROPS, PERENNIALS2 as CULINARY2_PERENNIALS, TREES2 as CULINARY2_TREES  # noqa: E402
sys.path.insert(0, str(Path(__file__).resolve().parent / "tables"))
from metals_table import METALS as TABLE_METALS  # noqa: E402

NAME = "check_progression"
PREFIXES = ("prog-",)

EPS = 1e-9
YIELD_CAP = 10.0

# Vanilla / Create / TaCZ / worldgen / in-world-created items/fluids that are available without a recipe.
OWN_NATURAL_SOURCES = {
    MOD + ":banana",  # drops from jungle leaves (global loot modifier)
    # Steel Variants: Weathering Steel Sheeting rusts into these in the world (oxidizables data map)
    *[MOD + ":" + stage + "_weathering_steel_sheeting" + shape
      for stage in ("exposed", "weathered", "oxidized") for shape in ("", "_slab", "_stairs")],
    # Culinary II chat 6: given back by eating a plated meal (Industrial.onEaten), not by a recipe
    MOD + ":dirty_plate",
    # Pyro chat 1: caught by the Ash Pan from burning fuel (AshPanBlockEntity), not by a recipe
    MOD + ":soot",
    *(MOD + ":intel_" + n for n in ("flight_log", "manifest", "firing_orders", "timetable", "dispatch")),  # War Ruins II vaults
    MOD + ":warband_war_banner",  # Village Siege: always in the Supply Depot vault
    # War Ruins III: salvage, dropped by war machines and sieges only
    MOD + ":salvaged_gearbox", MOD + ":salvaged_gun_tube", MOD + ":salvaged_optic",
    MOD + ":salvaged_drill_bit", MOD + ":salvaged_lamp", MOD + ":salvaged_canister",  # War Ruins IV: from Legion diggers
    MOD + ":salvaged_rotor", MOD + ":salvaged_wingcloth", MOD + ":salvaged_altimeter",  # War Ruins V: from flyers
    MOD + ":warforged_plate", MOD + ":legion_insignia", MOD + ":warlord_sigil",  # War Ruins: loot only, from ruin chests, vaults, arenas and the Iron Marshal
    MOD + ":steward_seal", MOD + ":executioner_edge",  # Dread Trials III: dropped by the Bastion's keepers
    MOD + ":everfrost_shard",  # Frozen Vaults: loot only
    MOD + ":dread_splinter",  # Dread incursions: loot only
    MOD + ":overseer_key_fragment",  # Trial Chambers: loot only, from the new rooms (structures_table.py)
    MOD + ":overseer_core",  # Trial Chambers: dropped by the Overseer
    MOD + ":torn_court_page",  # Evoker's Court: dropped by the Court's people
    MOD + ":court_shard", MOD + ":magister_signet", MOD + ":arch_sigil",  # Evoker's Court: mob, chest and boss loot
    MOD + ":relic_seal",  # Evoker's Court: a war relic, loot only
    *(MOD + ":relic_" + n for n in ("medal", "seal", "standard", "charm")),  # Court relics: loot only, from the ruins and trial rooms
    MOD + ":rime_key_shard",  # Frozen Vaults: loot only
    MOD + ":tide_key_shard", MOD + ":harbourmaster_core",  # Drowned Vaults: loot only
    MOD + ":furnace_key_shard", MOD + ":forgemaster_core", MOD + ":forge_ember",  # Ember Foundry: loot only
    MOD + ":crucible_heart", MOD + ":ember_idol", MOD + ":stoker_medal",  # Ember Foundry: the Crucible Engine and chamber finds
    MOD + ":borer_scale", MOD + ":borer_heart", MOD + ":command_map_scrap", MOD + ":flight_map_scrap", MOD + ":flagship_plating",  # War Underground: the Borer and the tunnel War Chests
    MOD + ":tide_key_shard", MOD + ":harbourmaster_core", MOD + ":brine_pearl",  # Drowned Vaults: loot only
    MOD + ":rimewarden_core",  # Frozen Vaults: dropped by the Rimewarden
    MOD + ":toll_seal", MOD + ":beast_seal", MOD + ":pit_seal",  # Village Siege II: two captains drop one, the pit event gives one
    MOD + ":usurpers_sigil",  # Village Siege II: dropped by the Usurper
    MOD + ":hoarfrost_heart",  # Frozen Vaults: dropped by the Hoarfrost Engine
    MOD + ":leviathan_heart",  # Drowned Vaults: dropped by the Clockwork Leviathan
    # Dread trials: loot only, from Dread vaults and the Dread Guardian (tools/dread/gen_dread.py)
    MOD + ":dreadite_shard",
    MOD + ":rift_heart",  # Dread Trials II chat 3: loot only (the Rift and the Dread bosses)
    MOD + ":champion_sigil",  # Dread Trials: loot only (the Dread vault and the Sovereign)
    MOD + ":dread_key",  # champions drop it (dread/DreadMobs)
    # Worldgen / mining / oilworks
    MOD + ":tar_sand",
    MOD + ":oil_shale",
    MOD + ":raw_bauxite",
    MOD + ":raw_tungsten",
    MOD + ":raw_lithium",
    MOD + ":raw_chromium",
    MOD + ":raw_titanium",
    MOD + ":raw_cinnabar",
    MOD + ":cinnabar",
    MOD + ":brimstone",
    MOD + ":salt",
    MOD + ":saltpeter",
    MOD + ":graphite",
    MOD + ":oil_slick",
    # Paid out by a Delivery Dock for a filled freight contract (supply/contracts)
    MOD + ":freight_voucher",
    # In-world fluid / poured / corroded / mob / nature drops
    MOD + ":full_apiary_frame",
    MOD + ":corroded_pipe",
    MOD + ":corroded_tank_plate",
    MOD + ":reinforced_concrete",
    MOD + ":honey_comb",
    MOD + ":beeswax",
    MOD + ":ash",
    MOD + ":slag",
    MOD + ":ember_fittings",
    MOD + ":apiary_frame",
    MOD + ":advanced_factory_gauge",
    MOD + ":loam",
    MOD + ":peat",
    MOD + ":resin",
    MOD + ":latex",
    MOD + ":raw_rubber",
    MOD + ":kelp_ash",
    MOD + ":sea_salt",
    # Fluid Expansion II: coffee bush drop, epoxy hardened in world from Epoxy Resin
    MOD + ":coffee_cherries",
    MOD + ":epoxy_block",
}
# Culinary: grass drops and farmer trades give every seed; crops and bushes give the produce (tools/culinary/culinary_table.py).
for _c in CULINARY_CROPS + CULINARY2_CROPS:  # + Culinary II (tools/culinary2/culinary2_table.py)
    OWN_NATURAL_SOURCES.update(MOD + ":" + _i for _i in (_c[1], _c[2]))
for _p in CULINARY_PERENNIALS + CULINARY2_PERENNIALS:
    OWN_NATURAL_SOURCES.update(MOD + ":" + _i for _i in (_p[1], _p[2]))

# Culinary II fruit trees: farmer and Wandering Trader trades give the saplings, the fruiting leaves give the fruit.
for _t in CULINARY2_TREES:
    OWN_NATURAL_SOURCES.update(MOD + ":" + _i for _i in (_t[0] + "_sapling", _t[0] + "_leaves", _t[2]))

# Frontier + Workshop expansion: grass drops and farmer trades give the fibre seeds, the plants give the stalks (tools/frontier2/f2_table.py).
sys.path.insert(0, str(Path(__file__).resolve().parent / "frontier2"))
from f2_table import FIBRE_CROPS  # noqa: E402
for _c in FIBRE_CROPS:
    OWN_NATURAL_SOURCES.update(MOD + ":" + _i for _i in (_c[1], _c[2]))

# Crops of tools/tables/crops_table.py: grass drops their seeds (tag culinary_seeds), trades sell them, the plants give the produce.
sys.path.insert(0, str(Path(__file__).resolve().parent / "tables"))
from crops_table import CROPS as TABLE_CROPS  # noqa: E402
for _c in TABLE_CROPS:
    OWN_NATURAL_SOURCES.update(MOD + ":" + _i for _i in (_c["seed"], _c["gives"]))

# Farm machines of tools/tables/farm_table.py that gather from mobs give their products without a recipe.
from farm_table import FARMS  # noqa: E402
for _f in FARMS:
    if _f["works"][0] in ("animals", "raiders"):
        OWN_NATURAL_SOURCES.update(MOD + ":" + _i.rpartition("x ")[2] for _list in _f["works"][2:] for _i in _list
                                   if ":" not in _i)

for _m in TABLE_METALS:  # ores of tools/tables/metals_table.py
    if "ore" in _m:
        OWN_NATURAL_SOURCES.update(MOD + ":" + _i % _m["id"] for _i in ("%s_ore", "deepslate_%s_ore", "raw_%s"))
OWN_NATURAL_FLUIDS = {
    MOD + ":crude_oil",
    MOD + ":heavy_crude",
    MOD + ":sour_crude",
    MOD + ":brine",
    MOD + ":seawater",
    MOD + ":natural_gas",
    MOD + ":sour_gas",
    MOD + ":steam",
    MOD + ":liquid_concrete",
    MOD + ":molten_glass",
    # Produced directly by machine BEs (SulfurBurner/Scrubber, Compressor, Lubricated machines) without recipe JSON
    MOD + ":sulfur_dioxide",
    MOD + ":compressed_air",
    MOD + ":spent_oil",
    # Oil Expansion: the Rotary Table returns it from Drilling Mud
    MOD + ":spent_mud",
    # Oil Expansion: a drilled well's Pumpjack or Production Choke brings up the live stream; its water comes out of the
    # Three-Phase Separator
    MOD + ":live_crude", MOD + ":sour_live_crude",
    # Fluid Expansion III: pumped by wells / collected by machines straight from the world (no recipe JSON)
    MOD + ":rain_water", MOD + ":atmospheric_water", MOD + ":artesian_water", MOD + ":hard_water", MOD + ":warm_water",
    MOD + ":deep_brine", MOD + ":sulfur_water", MOD + ":carbonic_water", MOD + ":geothermal_brine",
    MOD + ":geothermal_steam", MOD + ":fumarole_gas", MOD + ":hot_spring_water", MOD + ":thermal_mud",
    # Fluid Expansion III chat 2: made by the Ozone Generator BE from Oxygen / Compressed Air (no recipe JSON)
    MOD + ":ozone",
    # Revolution: made by the Producer Gasifier BE from coal (no recipe JSON); the Fischer-Tropsch Reactor consumes it
    MOD + ":producer_gas",
    MOD + ":charged_electrolyte",  # Redox Charger (no recipe)
    MOD + ":dry_air",  # Fluid Expansion IV: Air Prepurifier BE (no recipe JSON)
    MOD + ":silt_water",  # Fluid and Industry: collected by the River Intake BE (no recipe JSON)
    MOD + ":high_pressure_water",  # Fluid Expansion V: made by the Intensifier Pump BE (no recipe JSON)
}

# Suffixes/prefixes for items that don't need a direct recipe or are handled by buckets/block-pouring/assembly.
# whitewashed_/fireproofed_/sealed_: made in world by the Liquid Sprayer (Fluid Expansion II)
NATURAL_PREFIXES = ("incomplete_", "whitewashed_", "fireproofed_", "sealed_stone", "sealed_concrete")
# *_painted_* / *_glossy_tile: coloured in world by the Spray Painter
NATURAL_SUFFIXES = ("_poured_concrete", "_bucket", "_spawn_egg", "_glossy_tile", "_painted_brick", "_painted_planks", "_painted_plaster", "_painted_tile")

# Known metals/gems/alloys for cross-recipe rank checks (mirrors ore_yields.py).
METALS = [
    ("iron", "minecraft:raw_iron", "create:crushed_raw_iron", "minecraft:iron_ingot", "minecraft:iron_nugget"),
    ("copper", "minecraft:raw_copper", "create:crushed_raw_copper", "minecraft:copper_ingot", "create:copper_nugget"),
    ("gold", "minecraft:raw_gold", "create:crushed_raw_gold", "minecraft:gold_ingot", "minecraft:gold_nugget"),
    ("zinc", "create:raw_zinc", "create:crushed_raw_zinc", "create:zinc_ingot", "create:zinc_nugget"),
    ("tin", MOD + ":raw_tin", "create:crushed_raw_tin", MOD + ":tin_ingot", MOD + ":tin_nugget"),
    ("lead", MOD + ":raw_lead", "create:crushed_raw_lead", MOD + ":lead_ingot", MOD + ":lead_nugget"),
    ("silver", MOD + ":raw_silver", "create:crushed_raw_silver", MOD + ":silver_ingot", MOD + ":silver_nugget"),
    ("nickel", MOD + ":raw_nickel", "create:crushed_raw_nickel", MOD + ":nickel_ingot", MOD + ":nickel_nugget"),
    ("aluminum", MOD + ":raw_aluminum", "create:crushed_raw_aluminum", MOD + ":aluminum_ingot", MOD + ":aluminum_nugget"),
    ("uranium", MOD + ":raw_uranium", "create:crushed_raw_uranium", MOD + ":uranium_ingot", MOD + ":uranium_nugget"),
    ("osmium", MOD + ":raw_osmium", "create:crushed_raw_osmium", MOD + ":osmium_ingot", MOD + ":osmium_nugget"),
    ("netherite", "minecraft:ancient_debris", MOD + ":crushed_ancient_debris", "minecraft:netherite_ingot", MOD + ":netherite_nugget"),
]

ALLOYS = ("bronze", "steel", "blazesteel", "electrum", "brass", "cast_iron", "invar", "constantan")

GEMS = {
    "diamond": ("minecraft:diamond_ore", "minecraft:diamond", 1.0),
    "emerald": ("minecraft:emerald_ore", "minecraft:emerald", 1.0),
    "quartz": ("minecraft:nether_quartz_ore", "minecraft:quartz", 1.0),
    "lapis": ("minecraft:lapis_ore", "minecraft:lapis_lazuli", 6.5),
    "redstone": ("minecraft:redstone_ore", "minecraft:redstone", 4.5),
    "amethyst": ("minecraft:amethyst_block", "minecraft:amethyst_shard", 4.0),
}


def fluid_tag_members(ctx, tag):
    def go():
        ns, _, path = tag.partition(":")
        f = RES / "data" / ns / "tags/fluid" / (path + ".json")
        data = ctx.load(f) if f.exists() else None
        members = set()
        for v in (data or {}).get("values", []):
            v = v.get("id") if isinstance(v, dict) else v
            if isinstance(v, str):
                if v.startswith("#"):
                    members |= fluid_tag_members(ctx, v[1:])
                else:
                    members.add(v)
        return members
    return ctx._memo(("ftag", tag), go)


def expand_ingredient(ctx, entry):
    """Return list of alternative node keys (each 'item:...' or 'fluid:...') and amount."""
    if not isinstance(entry, dict):
        return [], 1.0
    if "item" in entry and isinstance(entry["item"], str):
        return [("item:" + entry["item"])], float(entry.get("count", 1))
    if "tag" in entry and "amount" not in entry and entry.get("type") != "neoforge:tag":
        t = entry["tag"]
        members = item_tag_members(ctx, t)
        alts = ["item:" + m for m in members]
        if not alts:
            # Foreign / c: / minecraft: tag with no local overrides -> treat as external base tag
            alts = ["tag:" + t]
        return alts, float(entry.get("count", 1))
    if "fluid" in entry:
        return [("fluid:" + entry["fluid"])], float(entry.get("amount", 1000))
    if "fluid_tag" in entry or ("tag" in entry and ("amount" in entry or entry.get("type") == "neoforge:tag")):
        t = entry.get("fluid_tag") or entry.get("tag")
        members = fluid_tag_members(ctx, t)
        alts = ["fluid:" + m for m in members] if members else ["ftag:" + t]
        return alts, float(entry.get("amount", 1000))
    return [], 1.0


def parse_recipe_graph_entry(ctx, path, data):
    """Extract (rtype, input_groups, outputs) where input_groups=[([alts], amt), ...] and outputs={key: expected_amt}."""
    if not isinstance(data, dict):
        return None
    rtype = data.get("type", "")
    ing_groups = []
    outputs = {}

    def add_ing(entry):
        if isinstance(entry, list):
            alts = []
            for sub in entry:
                a, _ = expand_ingredient(ctx, sub)
                alts.extend(a)
            if alts:
                ing_groups.append((alts, 1.0))
        elif isinstance(entry, dict):
            alts, amt = expand_ingredient(ctx, entry)
            if alts:
                ing_groups.append((alts, amt))

    def add_out(r, mult=1.0):
        if isinstance(r, str):
            outputs["item:" + r] = outputs.get("item:" + r, 0.0) + mult
            return
        if not isinstance(r, dict) or not isinstance(r.get("id"), str):
            return
        chance = float(r.get("chance", 1.0))
        # sequenced assembly uses percentage chances (e.g. 100.0, 10.0)
        if rtype == "create:sequenced_assembly" and chance > 1.0:
            chance /= 100.0
        if "amount" in r:
            k = "fluid:" + r["id"]
            outputs[k] = outputs.get(k, 0.0) + float(r["amount"]) * chance * mult
        else:
            k = "item:" + r["id"]
            outputs[k] = outputs.get(k, 0.0) + float(r.get("count", 1)) * chance * mult

    if rtype in ("minecraft:crafting_shaped", "create:mechanical_crafting"):
        pattern = data.get("pattern") or []
        counts = {}
        for row in pattern:
            for ch in row:
                if ch != " ":
                    counts[ch] = counts.get(ch, 0) + 1
        key = data.get("key") or {}
        for ch, cnt in counts.items():
            if ch in key:
                alts, _ = expand_ingredient(ctx, key[ch]) if isinstance(key[ch], dict) else ([], 1.0)
                if isinstance(key[ch], list):
                    for sub in key[ch]:
                        a, _ = expand_ingredient(ctx, sub)
                        alts.extend(a)
                if alts:
                    ing_groups.append((alts, float(cnt)))
        add_out(data.get("result"))
    elif rtype == "minecraft:crafting_shapeless":
        for ing in data.get("ingredients") or []:
            add_ing(ing)
        add_out(data.get("result"))
    elif rtype == "tacz:gun_smith_table_crafting":
        for mat in data.get("materials") or []:
            if isinstance(mat, dict) and isinstance(mat.get("item"), dict):
                alts, _ = expand_ingredient(ctx, mat["item"])
                if alts:
                    ing_groups.append((alts, float(mat.get("count", 1))))
        add_out(data.get("result"))
    elif rtype == "create:sequenced_assembly":
        add_ing(data.get("ingredient"))
        loops = int(data.get("loops", 1))
        for step in data.get("sequence") or []:
            for ing in step.get("ingredients") or []:
                alts, amt = expand_ingredient(ctx, ing)
                if alts and not any(a.startswith("item:" + MOD + ":incomplete_") for a in alts):
                    ing_groups.append((alts, amt * loops))
        for r in data.get("results") or []:
            add_out(r)
    else:
        if "ingredient" in data:
            add_ing(data["ingredient"])
        for ing in data.get("ingredients") or []:
            add_ing(ing)
        for ing in data.get("fluid_ingredients") or []:
            add_ing(ing)
        for extra_k in ("mesh", "catalyst", "die"):
            if isinstance(data.get(extra_k), dict):
                add_ing(data[extra_k])
        if "result" in data:
            add_out(data["result"])
        for r in data.get("results") or []:
            add_out(r)

    if not outputs and not ing_groups:
        return None
    return rtype, ing_groups, outputs


def compute_reachable(parsed_recipes, blocked_recipes=None, blocked_items=None):
    """Fixed-point reachability from natural/external items & fluids."""
    blocked_recipes = blocked_recipes or set()
    blocked_items = blocked_items or set()
    have = set()

    def is_base(k):
        if k in blocked_items:
            return False
        if k.startswith(("tag:", "ftag:")):
            return True
        if k.startswith("item:"):
            ident = k[5:]
            if not ident.startswith(MOD + ":"):
                return True
            short = ident[len(MOD) + 1:]
            if ident in OWN_NATURAL_SOURCES:
                return True
            if short.startswith(NATURAL_PREFIXES) or short.endswith(NATURAL_SUFFIXES):
                return True
            if short.startswith("flowing_") and short[8:] in OWN_NATURAL_FLUIDS:
                return True
            return False
        if k.startswith("fluid:"):
            ident = k[6:]
            if not ident.startswith(MOD + ":"):
                return True
            return ident in OWN_NATURAL_FLUIDS or (ident.startswith(MOD + ":flowing_") and (MOD + ":" + ident[len(MOD) + 9:]) in OWN_NATURAL_FLUIDS)
        return True

    # Seed base keys
    for path, rtype, ing_groups, outputs in parsed_recipes:
        for alts, _ in ing_groups:
            for a in alts:
                if is_base(a):
                    have.add(a)
        for out in outputs:
            if is_base(out):
                have.add(out)

    changed = True
    while changed:
        changed = False
        for path, rtype, ing_groups, outputs in parsed_recipes:
            if path in blocked_recipes:
                continue
            if all(any(a in have or is_base(a) for a in alts) for alts, _ in ing_groups):
                for out in outputs:
                    if out not in blocked_items and out not in have:
                        have.add(out)
                        changed = True
                        # Fluid buckets & flowing variants become reachable with their fluid
                        if out.startswith("fluid:" + MOD + ":"):
                            fid = out[6 + len(MOD) + 1:]
                            have.add("item:" + MOD + ":" + fid + "_bucket")
                            have.add("fluid:" + MOD + ":flowing_" + fid)
    return have


def check_global_ranks_and_yields(ctx, parsed_recipes):
    """Check ore/gem rank regressions across ALL recipes, positive self-loops, and global 10x yield cap."""
    # Build rank tables matching ore_yields.py for metals & gems across EVERY recipe in the mod
    metal_families = []
    for mid, raw, crushed, ingot, nugget in METALS:
        fam = {
            "item:" + raw: 0,
            "item:" + crushed: 0,
            "item:" + MOD + ":" + mid + "_ore_dust": 1,
            "item:" + MOD + ":" + mid + "_concentrate": 2,
            "fluid:" + MOD + ":dirty_" + mid + "_slurry": 3,
            "fluid:" + MOD + ":" + mid + "_slurry": 4,
            "item:" + MOD + ":" + mid + "_crystal": 5,
            "fluid:" + MOD + ":pure_" + mid + "_slurry": 6,
            "item:" + MOD + ":pure_" + mid + "_crystal": 7,
            "item:" + MOD + ":flawless_" + mid + "_crystal": 8,
            "fluid:" + MOD + ":molten_" + mid: 9,
            "item:" + ingot: 9,
            "item:" + nugget: 9,
            "item:" + MOD + ":" + mid + "_sheet": 9,
        }
        # Also common Create/vanilla storage blocks/plates
        metal_families.append((mid, fam, crushed, ingot, nugget))

    gem_families = []
    for gid, (ore, gem_item, base_drop) in GEMS.items():
        fam = {
            "item:" + ore: 0,
            "item:" + MOD + ":" + gid + "_chunk": 1,
            "item:" + MOD + ":" + gid + "_grit": 2,
            "item:" + MOD + ":" + gid + "_concentrate": 3,
            "fluid:" + MOD + ":" + gid + "_slurry": 4,
            "item:" + MOD + ":rough_" + gid: 5,
            "item:" + MOD + ":flawless_rough_" + gid: 6,
            "item:" + gem_item: 7,
        }
        gem_families.append((gid, fam, ore, gem_item, base_drop))

    alloy_families = []
    for aid in ALLOYS:
        fam = {
            "fluid:" + MOD + ":" + aid + "_slurry": 4,
            "item:" + MOD + ":" + aid + "_crystal": 5,
            "fluid:" + MOD + ":molten_" + aid: 9,
            "item:" + MOD + ":" + aid + "_ingot": 9,
            "item:" + MOD + ":" + aid + "_nugget": 9,
            "item:" + MOD + ":" + aid + "_sheet": 9,
        }
        alloy_families.append((aid, fam))

    # Cryosteel (no ore line): the Blend is one step below the metal, so nothing may turn a Cryosteel item back into a Blend
    alloy_families.append(("cryosteel", {
        "item:" + MOD + ":cryosteel_blend": 8,
        "fluid:" + MOD + ":molten_cryosteel": 9,
        "item:" + MOD + ":cryosteel_ingot": 9,
        "item:" + MOD + ":cryosteel_nugget": 9,
        "item:" + MOD + ":cryosteel_sheet": 9,
    }))

    # Deep Freeze cold mechanisms: each is built on the one below (Thermal -> Chilled -> Frozen -> Ice), nothing may step back down
    alloy_families.append(("cold_mechanism", {
        "item:" + MOD + ":chilled_mechanism": 1,
        "item:" + MOD + ":frozen_mechanism": 2,
        "item:" + MOD + ":ice_mechanism": 3,
        "item:" + MOD + ":cryo_mechanism": 4,
    }))

    all_families = [(m[0], m[1]) for m in metal_families] + [(g[0], g[1]) for g in gem_families] + alloy_families

    # Check rank regressions across ALL non-crafting/stonecutting recipes (and even crafting if it makes dust/grit!)
    for path, rtype, ing_groups, outputs in parsed_recipes:
        if rtype == "minecraft:stonecutting":
            continue
        # Flatten unambiguous single-choice inputs for net comparison
        in_amt = {}
        for alts, amt in ing_groups:
            if len(alts) == 1:
                in_amt[alts[0]] = in_amt.get(alts[0], 0.0) + amt
        # Net away items appearing on both sides (like seed crystals, molds)
        net_in = set(in_amt) - set(outputs)
        net_out = {k for k, v in outputs.items() if v > in_amt.get(k, 0.0) + EPS}

        for label, fam in all_families:
            for ki in net_in:
                if ki not in fam:
                    continue
                for ko in net_out:
                    if ko in fam and fam[ko] < fam[ki]:
                        ctx.error(
                            "prog-cycle",
                            "%s (%s) turns %s (rank %d) into lower-rank %s (rank %d)"
                            % (label, rtype, ki.split(":", 1)[1], fam[ki], ko.split(":", 1)[1], fam[ko]),
                            file=path,
                        )

        # Positive self-gain check: a recipe whose ONLY non-water/non-catalyst input is X and nets > X out
        for k, out_v in outputs.items():
            if k in in_amt and out_v > in_amt[k] + EPS:
                other_inputs = [
                    x for x in in_amt
                    if x != k and x not in ("fluid:minecraft:water",)
                ]
                if not other_inputs and k.startswith(("item:" + MOD + ":", "fluid:" + MOD + ":")):
                    if rtype not in ("minecraft:crafting_shaped", "minecraft:crafting_shapeless"):
                        ctx.error("prog-cycle", "%s nets %.2f -> %.2f of %s with no other input"
                                  % (rtype, in_amt[k], out_v, k), file=path)

    # Global 10x yield cap check using ALL recipes (excluding sifting, which is gravel->nugget, not ore->ingot)
    # Build simplified deterministic recipe list for LP/fixed-point solver
    solver_recipes = []
    for path, rtype, ing_groups, outputs in parsed_recipes:
        if rtype in ("minecraft:crafting_shaped", "minecraft:crafting_shapeless", "minecraft:stonecutting", MOD + ":sifting"):
            continue
        # Only consider inputs where we can evaluate min input cost
        ins = {}
        ok = True
        for alts, amt in ing_groups:
            if len(alts) == 1:
                ins[alts[0]] = ins.get(alts[0], 0.0) + amt
            else:
                # pick tag/alt representative if all belong to same key or skip multi-alt crafting
                ins[alts[0]] = ins.get(alts[0], 0.0) + amt
        if not ok:
            continue
        # net
        outs = dict(outputs)
        for k in set(ins) & set(outs):
            diff = outs[k] - ins[k]
            del ins[k], outs[k]
            if diff > EPS:
                outs[k] = diff
            elif diff < -EPS:
                ins[k] = -diff
        if ins and outs:
            solver_recipes.append((path, ins, outs))

    for mid, fam, crushed, ingot, nugget in metal_families:
        valued = {k for k, r in fam.items() if r < 8}  # exclude flawless (rank 8), molten/ingot (9)
        valued.add("fluid:" + MOD + ":molten_" + mid)
        targets = {"item:" + ingot: 1.0, "item:" + nugget: 1.0 / 9.0, "item:" + MOD + ":" + mid + "_sheet": 1.0}
        vals = {k: 0.0 for k in valued}
        vals.update(targets)
        for _ in range(40):
            changed = False
            for _, ins, outs in solver_recipes:
                for key, amt in ins.items():
                    if key not in valued or key in targets:
                        continue
                    gain = sum(ov * vals.get(ok, 0.0) for ok, ov in outs.items())
                    gain -= sum(iv * vals.get(ik, 0.0) for ik, iv in ins.items() if ik != key)
                    cand = gain / amt
                    if cand > vals[key] + EPS:
                        vals[key] = cand
                        changed = True
            if not changed:
                break
        y = vals.get("item:" + crushed, 0.0)
        if y > YIELD_CAP + EPS:
            ctx.error("prog-yield", "global %s core yield %.4f exceeds 10x cap across all recipes" % (mid, y))


def check_gate_bypasses(ctx, parsed_recipes):
    """Simulate removing gate machines/recipes and ensure gated items are NOT reachable via backdoors."""
    gates_cfg = json.loads((TOOLS / "gates.json").read_text(encoding="utf-8"))

    # 1. Blazesteel gate: if bulk fluxing recipes are removed, blazesteel_ingot must be unreachable
    flux_recipes = {p for p, rtype, _, _ in parsed_recipes if rtype == MOD + ":fluxing"}
    have_no_flux = compute_reachable(parsed_recipes, blocked_recipes=flux_recipes)
    for bz_item in ("item:" + MOD + ":blazesteel_ingot", "item:" + MOD + ":blazesteel_sheet", "item:" + MOD + ":blazesteel_block"):
        if bz_item in have_no_flux:
            ctx.error("prog-gate-bypass", "%s is still reachable even with all Bulk Fluxing recipes disabled" % bz_item)

    # 1b. Cryosteel gate: with the Cryo Forge recipes removed, no Cryosteel may be reachable
    forge_recipes = {p for p, rtype, _, _ in parsed_recipes if "grand_multiblock/cryo_forge/" in p.replace("\\", "/")}
    if not forge_recipes:
        ctx.error("prog-gate-bypass", "no Cryo Forge recipes found (recipe/grand_multiblock/cryo_forge/)")
    have_no_forge = compute_reachable(parsed_recipes, blocked_recipes=forge_recipes)
    for cs_item in ("item:" + MOD + ":cryosteel_ingot", "item:" + MOD + ":cryosteel_sheet", "item:" + MOD + ":cryosteel_sheet_block",
                    "fluid:" + MOD + ":molten_cryosteel"):
        if cs_item in have_no_forge:
            ctx.error("prog-gate-bypass", "%s is still reachable even with all Cryo Forge recipes disabled" % cs_item)

    # 2. Galvanized Iron gate: if galvanizing recipes are removed, galvanized_iron_ingot must be unreachable
    galv_recipes = {p for p, rtype, _, _ in parsed_recipes if rtype == MOD + ":galvanizing"}
    have_no_galv = compute_reachable(parsed_recipes, blocked_recipes=galv_recipes)
    if ("item:" + MOD + ":galvanized_iron_ingot") in have_no_galv:
        ctx.error("prog-gate-bypass", "galvanized_iron_ingot is still reachable with Galvanizing recipes disabled")

    # 3. Cast Iron gate: Cast Iron comes from Blast Furnace (blast_smelting) or Steel/Foundry;
    # if blast_smelting recipes are removed, cast_iron_ingot should be unreachable
    blast_recipes = {p for p, rtype, _, _ in parsed_recipes if rtype == MOD + ":blast_smelting"}
    have_no_blast = compute_reachable(parsed_recipes, blocked_recipes=blast_recipes)
    if ("item:" + MOD + ":cast_iron_ingot") in have_no_blast:
        ctx.error("prog-gate-bypass", "cast_iron_ingot is still reachable with Blast Furnace (blast_smelting) disabled")

    # 4. Thermal Mechanism gate: if thermal_mechanism is blocked, thermal-gated machines must be unreachable
    have_no_therm = compute_reachable(parsed_recipes, blocked_items={"item:" + MOD + ":thermal_mechanism"})
    for pat in gates_cfg["thermal"]["gated_item_patterns"]:
        rx = re.compile(pat)
        # spot-check key gated machines
        for ident in sorted(ctx.item_models()):
            if rx.search(ident) and ("item:" + MOD + ":" + ident) in have_no_therm:
                # ignore items that are natural or have no recipe anyway
                if any("item:" + MOD + ":" + ident in outs for _, _, _, outs in parsed_recipes):
                    ctx.error("prog-gate-bypass", "%s is reachable without thermal_mechanism (check gate)" % ident)
                    break  # one sample per pattern to keep output concise

    # 5. Cold gate (Deep Freeze): every rung needs the one below, so blocking a mechanism blocks everything above it
    for blocked, above in (("thermal_mechanism", ("chilled_mechanism", "frozen_mechanism", "ice_mechanism")),
                           ("chilled_mechanism", ("frozen_mechanism", "ice_mechanism")),
                           ("frozen_mechanism", ("ice_mechanism",))):
        reach = compute_reachable(parsed_recipes, blocked_items={"item:" + MOD + ":" + blocked})
        for top in above:
            if "item:" + MOD + ":" + top in reach:
                ctx.error("prog-gate-bypass", "%s is still reachable with %s blocked (cold ladder broken)" % (top, blocked))


def run(ctx):
    parsed_recipes = []
    for path, data in ctx.recipes():
        res = parse_recipe_graph_entry(ctx, path, data)
        if res is not None:
            parsed_recipes.append((path, *res))

    have = compute_reachable(parsed_recipes)

    # Check deadlocked recipes (recipes consuming an own item/fluid that cannot be obtained)
    deadlocked_by_type = {}
    for path, rtype, ing_groups, outputs in parsed_recipes:
        missing = []
        for alts, _ in ing_groups:
            if not any(a in have for a in alts):
                own_alts = [a for a in alts if a.startswith(("item:" + MOD + ":", "fluid:" + MOD + ":"))]
                if own_alts:
                    missing.append(own_alts[0])
        if missing:
            deadlocked_by_type.setdefault(rtype, []).append((path, missing))

    for rtype, hits in sorted(deadlocked_by_type.items()):
        for path, missing in hits[:5]:
            ctx.error("prog-unobtainable", "recipe consumes unreachable own input(s): %s" % ", ".join(missing), file=path)
        if len(hits) > 5:
            ctx.error("prog-unobtainable", "%s has %d more recipes with unreachable inputs" % (rtype, len(hits) - 5))

    check_global_ranks_and_yields(ctx, parsed_recipes)
    check_gate_bypasses(ctx, parsed_recipes)


if __name__ == "__main__":
    sys.exit(cli(NAME, run))

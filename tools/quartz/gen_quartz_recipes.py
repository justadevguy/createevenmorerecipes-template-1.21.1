#!/usr/bin/env python3
"""Generates every recipe of the Quartz update (Q0d) and checks its rules.

Usage (from the repo root, stdlib only):

    python3 tools/quartz/gen_quartz_recipes.py

Owns (never hand-edit; a run deletes stale files and rewrites everything, so `git status` stays clean):
  * `recipe/<type>/quartz/` for mixing, compacting, charging, freezing, haunting, sanding, sandpaper_polishing,
    mechanical_crafting, crafting (tubes, budding blocks, `alt/` hardware tubes, `tuning/` crystals),
    crucible_smelting and crystal_growing;
  * the fluid tag `tags/fluid/crystal_growth_solutions.json`.

The numbers are the ones in `guide/systems/quartz.md` ("Recipes"). Rules checked (exit 1 on a violation):
  (a) no recipe written here has a metal result (ingot / nugget / raw / crushed / dust / ore / concentrate);
  (b) no recipe in the repo turns one of our infused / polished / grown / flawless quartzes (or Create's rose pair)
      back into `minecraft:quartz` or a lower step of its own ladder;
  (c) no recipe in the repo mentions a bud or cluster id (they are loot-only).
"""

import json
import re
import shutil
import sys
from pathlib import Path

ROOT = Path(__file__).resolve().parent.parent.parent
DATA = ROOT / "src/main/resources/data"
MOD = DATA / "createevenmorerecipes"
RECIPES = MOD / "recipe"
M = "createevenmorerecipes:"

# type -> (infused, polished, tube, grown, flawless, budding, bud prefix)
TYPES = {
    "rose": ("create:rose_quartz", "create:polished_rose_quartz", "create:electron_tube",
             M + "grown_rose_quartz", M + "flawless_rose_quartz", M + "budding_rose_quartz", "rose_quartz"),
    "smoky": (M + "smoky_quartz", M + "polished_smoky_quartz", M + "smoky_tube",
              M + "grown_smoky_quartz", M + "flawless_smoky_quartz", M + "budding_smoky_quartz", "smoky_quartz"),
    "frost": (M + "frost_quartz", M + "polished_frost_quartz", M + "frost_tube",
              M + "grown_frost_quartz", M + "flawless_frost_quartz", M + "budding_frost_quartz", "frost_quartz"),
    "citrine": (M + "citrine", M + "polished_citrine", M + "citrine_tube",
                M + "grown_citrine", M + "flawless_citrine", M + "budding_citrine", "citrine"),
    "storm": (M + "storm_quartz", M + "polished_storm_quartz", M + "storm_tube",
              M + "grown_storm_quartz", M + "flawless_storm_quartz", M + "budding_storm_quartz", "storm_quartz"),
    "ender": (M + "ender_quartz", M + "polished_ender_quartz", M + "ender_tube",
              M + "grown_ender_quartz", M + "flawless_ender_quartz", M + "budding_ender_quartz", "ender_quartz"),
    "verdant": (M + "verdant_quartz", M + "polished_verdant_quartz", M + "verdant_tube",
                M + "grown_verdant_quartz", M + "flawless_verdant_quartz", M + "budding_verdant_quartz", "verdant_quartz"),
    "ember": (M + "ember_quartz", M + "polished_ember_quartz", M + "ember_tube",
              M + "grown_ember_quartz", M + "flawless_ember_quartz", M + "budding_ember_quartz", "ember_quartz"),
    "onyx": (M + "black_onyx", M + "polished_black_onyx", M + "onyx_tube",
             M + "grown_black_onyx", M + "flawless_black_onyx", M + "budding_black_onyx", "black_onyx"),
    "prismatic": (M + "prismatic_quartz", M + "polished_prismatic_quartz", M + "prismatic_tube",
                  M + "grown_prismatic_quartz", M + "flawless_prismatic_quartz", M + "budding_prismatic_quartz",
                  "prismatic_quartz"),
}
INFUSED, POLISHED, TUBE, GROWN, FLAWLESS, BUDDING, PREFIX = range(7)
NINE = ["smoky", "frost", "citrine", "storm", "ender", "verdant", "ember", "onyx", "prismatic"]
PRISM_SOURCES = ["rose", "smoky", "frost", "citrine", "storm", "ender", "verdant", "ember", "onyx"]
SHEETS = {"smoky": "iron", "frost": "iron", "citrine": "iron", "storm": "iron", "verdant": "iron", "onyx": "iron",
          "ender": "brass", "ember": "steel", "prismatic": "blazesteel"}
TUNING = ["rose", "smoky", "frost", "ender", "verdant", "onyx", "prismatic"]
BUD_PREFIXES = [t[PREFIX] for t in TYPES.values()] + ["nether_quartz"]

OWNED_TYPES = ["mixing", "compacting", "charging", "freezing", "haunting", "sanding", "sandpaper_polishing",
               "mechanical_crafting", "crafting", "crucible_smelting", "crystal_growing"]

QUARTZ = {"tag": "c:gems/quartz"}
WATER = "minecraft:water"

written = []  # (type, relative path)


def item(i):
    return {"item": i}


def tag(t):
    return {"tag": t}


def fluid(f, amount):
    return {"type": "neoforge:single", "fluid": f, "amount": amount}


def fluid_tag(t, amount):
    return {"type": "neoforge:tag", "tag": t, "amount": amount}


def out(i, count=None, amount=None):
    r = {"id": i}
    if count is not None and count != 1:
        r["count"] = count
    if amount is not None:
        r["amount"] = amount
    return r


def write(path, obj):
    path.parent.mkdir(parents=True, exist_ok=True)
    path.write_text(json.dumps(obj, indent=2) + "\n")


def recipe(rtype, name, obj):
    """Writes recipe/<rtype>/quartz/<name>.json (name may contain a subdirectory)."""
    write(RECIPES / rtype / "quartz" / (name + ".json"), obj)
    written.append((rtype, f"{rtype}/quartz/{name}.json"))


def processing(rtype, ingredients, results, heat=None, time=None, extra=None):
    r = {"type": rtype}
    if extra:
        r.update(extra)
    if heat:
        r["heat_requirement"] = heat
    if time:
        r["processing_time"] = time
    r["ingredients"] = ingredients
    r["results"] = results
    return r


def shaped(pattern, key, result, count=1):
    return {"type": "minecraft:crafting_shaped", "category": "misc", "pattern": pattern, "key": key,
            "result": {"count": count, "id": result}}


def short(i):
    return i.split(":", 1)[1]


def generate():
    for t in OWNED_TYPES:
        shutil.rmtree(RECIPES / t / "quartz", ignore_errors=True)

    # --- Infusion -----------------------------------------------------------------------------------------------
    smoky = TYPES["smoky"][INFUSED]
    recipe("mixing", "smoky_quartz_from_coal", processing(
        "create:mixing", [QUARTZ, QUARTZ, tag("minecraft:coals")], [out(smoky, 2)], heat="heated"))
    recipe("mixing", "smoky_quartz_from_coke", processing(
        "create:mixing", [QUARTZ, QUARTZ, item(M + "coke")], [out(smoky, 3)], heat="heated"))
    recipe("mixing", "frost_quartz", processing(
        "create:mixing", [QUARTZ, QUARTZ] + [item("minecraft:snowball")] * 4 + [item("minecraft:ice")],
        [out(TYPES["frost"][INFUSED], 2)]))
    recipe("freezing", "frost_quartz", {
        "type": "createevenmorerecipes:freezing", "ingredients": [QUARTZ],
        "results": [out(TYPES["frost"][INFUSED])]})
    recipe("mixing", "citrine", processing(
        "create:mixing", [QUARTZ, QUARTZ, item("minecraft:glowstone_dust"), item("minecraft:glowstone_dust")],
        [out(TYPES["citrine"][INFUSED], 2)], heat="heated"))
    recipe("charging", "storm_quartz", {
        "type": "createevenmorerecipes:charging", "charge": 500,
        "ingredients": [item("minecraft:quartz_block")], "results": [out(TYPES["storm"][INFUSED], 4)]})
    recipe("mixing", "ender_quartz", processing(
        "create:mixing", [QUARTZ, QUARTZ, item("minecraft:ender_pearl")],
        [out(TYPES["ender"][INFUSED], 2)], heat="superheated"))
    recipe("mixing", "verdant_quartz", processing(
        "create:mixing", [QUARTZ, QUARTZ, item("minecraft:bone_meal"), item("minecraft:bone_meal"),
                          item("minecraft:moss_block"), fluid(WATER, 250)],
        [out(TYPES["verdant"][INFUSED], 2)]))
    recipe("mixing", "cinder_quartz", processing(
        "create:mixing", [QUARTZ, QUARTZ, item(M + "cinder_dust")], [out(M + "cinder_quartz", 2)], heat="heated"))
    recipe("compacting", "ember_quartz", processing(
        "create:compacting", [item(M + "cinder_quartz"), item(M + "cinder_quartz"), fluid(M + "molten_blaze", 100)],
        [out(TYPES["ember"][INFUSED], 2)], heat="heated"))
    recipe("haunting", "black_onyx", {
        "type": "create:haunting", "ingredients": [QUARTZ], "results": [out(TYPES["onyx"][INFUSED])]})
    recipe("mechanical_crafting", "prismatic_quartz", {
        "type": "create:mechanical_crafting", "accept_mirrored": False, "category": "misc",
        "pattern": ["ABC", "DEF", "GHI"],
        "key": {k: item(TYPES[n][POLISHED]) for k, n in zip("ABCDEFGHI", PRISM_SOURCES)},
        "result": {"count": 3, "id": TYPES["prismatic"][INFUSED]}, "show_notification": False})

    # --- Polishing: nine non-rose infused -> polished, sandpaper and Bulk Sanding ---------------------------------
    for n in NINE:
        t = TYPES[n]
        name = short(t[POLISHED])
        recipe("sandpaper_polishing", name, {
            "type": "create:sandpaper_polishing", "ingredients": [item(t[INFUSED])], "results": [out(t[POLISHED])]})
        recipe("sanding", name, {
            "type": "createevenmorerecipes:sanding", "ingredients": [item(t[INFUSED])], "results": [out(t[POLISHED])]})

    # --- Tubes -----------------------------------------------------------------------------------------------------
    for n in NINE:
        t = TYPES[n]
        sheet = ("createevenmorerecipes:gated/plates/" if SHEETS[n] in ("steel", "blazesteel") else "c:plates/") + SHEETS[n]
        recipe("crafting", short(t[TUBE]), shaped(["P", "S"], {"P": item(t[POLISHED]), "S": tag(sheet)}, t[TUBE]))
        recipe("crafting", "alt/" + short(t[TUBE]), {
            "type": "minecraft:crafting_shapeless", "category": "misc",
            "ingredients": [tag(sheet), item(t[POLISHED]), item(t[POLISHED]), item(M + "copper_wire"),
                            item(M + "iron_nails"), item(M + "iron_nails")],
            "result": {"count": 2, "id": t[TUBE]}})

    # --- Quartz Solution and Molten Quartz ---------------------------------------------------------------------------
    recipe("mixing", "quartz_solution", processing(
        "create:mixing", [QUARTZ, QUARTZ, fluid(WATER, 1000)], [out(M + "quartz_solution", amount=1000)],
        heat="heated"))
    recipe("crucible_smelting", "molten_quartz_from_block", processing(
        "createevenmorerecipes:crucible_smelting", [item("minecraft:quartz_block")],
        [out(M + "molten_quartz", amount=250)], heat="superheated", time=100))
    recipe("crucible_smelting", "molten_quartz", processing(
        "createevenmorerecipes:crucible_smelting", [QUARTZ] * 4,
        [out(M + "molten_quartz", amount=250)], heat="superheated", time=100))

    # --- Growing (all ten types) ---------------------------------------------------------------------------------------
    solutions = "createevenmorerecipes:crystal_growth_solutions"
    for n, t in TYPES.items():
        recipe("crystal_growing", short(t[GROWN]), processing(
            "createevenmorerecipes:crystal_growing", [item(t[POLISHED]), fluid_tag(solutions, 250)],
            [out(t[GROWN], 2)], heat="heated", time=200))
        recipe("crystal_growing", short(t[FLAWLESS]), processing(
            "createevenmorerecipes:crystal_growing", [item(t[GROWN]), fluid_tag(solutions, 500)],
            [out(t[FLAWLESS])], time=400, extra={"ultra": True}))
    # Redstone R14 tie-in: a Charged Redstone Lattice grows Rose with plain heat, two at a time (the redstone generator's
    # datapack scan allows this one recipe to consume a line item).
    rose = TYPES["rose"]
    recipe("crystal_growing", "flawless_rose_quartz_from_lattice", processing(
        "createevenmorerecipes:crystal_growing",
        [item(rose[GROWN]), item(M + "charged_redstone_lattice"), fluid_tag(solutions, 250)],
        [out(rose[FLAWLESS], 2)], heat="heated", time=400))

    # --- Budding blocks --------------------------------------------------------------------------------------------------
    pattern = ["QPQ", "PFP", "QPQ"]
    for n, t in TYPES.items():
        recipe("crafting", short(t[BUDDING]), shaped(
            pattern, {"Q": item("minecraft:quartz_block"), "P": item(t[POLISHED]), "F": item(t[FLAWLESS])},
            t[BUDDING]))
    recipe("crafting", "budding_nether_quartz", shaped(
        pattern, {"Q": item("minecraft:quartz_block"), "P": item("minecraft:quartz"),
                  "F": item(M + "flawless_rough_quartz")}, M + "budding_nether_quartz"))

    # --- Tuning Crystals -------------------------------------------------------------------------------------------------
    for n in TUNING:
        t = TYPES[n]
        recipe("crafting", f"tuning/{n}_tuning_crystal", shaped(
            ["SPS", "PGP", "SPS"],
            {"S": tag("c:plates/brass"), "P": item(t[POLISHED]), "G": item(t[GROWN])}, M + f"{n}_tuning_crystal"))

    # --- Fluid tag -----------------------------------------------------------------------------------------------------------
    write(MOD / "tags/fluid/crystal_growth_solutions.json", {"values": [M + "quartz_solution", M + "quartz_slurry"]})


# ---------------------------------------------------------------------------------------------------------------------
# Rule checks
# ---------------------------------------------------------------------------------------------------------------------
METAL = {"ingot", "ingots", "nugget", "nuggets", "raw", "crushed", "dust", "dusts", "ore", "ores", "concentrate"}


def result_ids(node):
    ids = []
    if isinstance(node, dict):
        if isinstance(node.get("id"), str):
            ids.append(node["id"])
        if isinstance(node.get("item"), str):
            ids.append(node["item"])
        for v in node.values():
            if isinstance(v, (dict, list)):
                ids += result_ids(v)
    elif isinstance(node, list):
        for v in node:
            ids += result_ids(v)
    return ids


def input_items(node):
    ids = []
    if isinstance(node, dict):
        for k, v in node.items():
            if k == "item" and isinstance(v, str):
                ids.append(v)
            elif isinstance(v, (dict, list)):
                ids += input_items(v)
    elif isinstance(node, list):
        for v in node:
            ids += input_items(v)
    return ids


def check():
    errors = []
    # (a) metal results of our own recipes
    for rtype, rel in written:
        data = json.loads((RECIPES / rel).read_text())
        res = data.get("results") or [data.get("result", {})]
        for i in result_ids(res):
            if set(re.split(r"[:/_]", i)) & METAL:
                errors.append(f"(a) {rel}: metal result {i}")
        for entry in res:
            if isinstance(entry, dict) and str(entry.get("tag", "")).startswith(("c:ingots", "c:nuggets")):
                errors.append(f"(a) {rel}: metal result tag {entry['tag']}")

    # (b) ladders: 0 infused, 1 polished, 2 grown, 3 flawless
    step = {}
    for n, t in TYPES.items():
        for s, idx in enumerate((INFUSED, POLISHED, GROWN, FLAWLESS)):
            step[t[idx]] = (n, s)
    alt = "|".join(BUD_PREFIXES)
    bud_re = re.compile(r"(?<![a-z_])(?:(?:small|medium|large)_(?:%s)_bud|(?:%s)_cluster)(?![a-z_])" % (alt, alt))
    scanned = 0
    for path in sorted(DATA.glob("*/recipe/**/*.json")):
        scanned += 1
        rel = path.relative_to(DATA)
        text = path.read_text()
        for m in bud_re.finditer(text):  # (c)
            errors.append(f"(c) {rel}: references {m.group(0)}")
        try:
            data = json.loads(text)
        except ValueError:
            continue
        if not isinstance(data, dict):
            continue
        ins = [i for i in input_items({k: v for k, v in data.items() if k not in ("result", "results")}) if i in step]
        if not ins:
            continue
        outs = result_ids({k: v for k, v in data.items() if k in ("result", "results")})
        for i in ins:
            n, s = step[i]
            for o in outs:
                if o == "minecraft:quartz":
                    errors.append(f"(b) {rel}: {i} -> minecraft:quartz")
                elif o in step and step[o][0] == n and step[o][1] < s:
                    errors.append(f"(b) {rel}: {i} -> lower step {o}")
        results = data.get("results")
        for entry in results if isinstance(results, list) else []:
            if isinstance(entry, dict) and entry.get("tag") == "c:gems/quartz":
                errors.append(f"(b) {rel}: {ins[0]} -> #c:gems/quartz")
    return errors, scanned


def main():
    generate()
    errors, scanned = check()
    counts = {}
    for rtype, _ in written:
        counts[rtype] = counts.get(rtype, 0) + 1
    print(f"Quartz recipes: {len(written)} written + fluid tag crystal_growth_solutions")
    for rtype in sorted(counts):
        print(f"  {rtype}: {counts[rtype]}")
    print(f"Rule scan: {scanned} recipe files, {len(errors)} violation(s)")
    for e in errors:
        print("  VIOLATION " + e)
    sys.exit(1 if errors else 0)


if __name__ == "__main__":
    main()

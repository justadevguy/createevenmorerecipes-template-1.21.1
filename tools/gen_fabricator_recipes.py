#!/usr/bin/env python3
"""Generates the Mechanism Fabricator's recipes (recipe/fabricating/*.json) from the sequenced assembly recipes.

Usage (from the repo root): python3 tools/gen_fabricator_recipes.py

For each mechanism the script reads its `create:sequenced_assembly` recipe (this mod's, or Create's own for the
Precision Mechanism, straight out of Create's jar) and writes a one-step `createevenmorerecipes:fabricating` recipe:

  * the same base item as the assembly's ingredient (the tier ladder can't be skipped),
  * about half of every deployed item over all loops (loops x steps, rounded up), trimmed if the machine's 9 ingredient
    limit needs it,
  * about half of the fluid filled over all loops, rounded up to 5 mB, as the fluid ingredient,
  * this tier's gear (and a Blazesteel Rod for the top two tiers),
  * one guaranteed result: the mechanism (no incomplete item, no chance outputs).

The script asserts that each recipe consumes strictly fewer deployed items than its assembly and at most 9 item
ingredients, prints a comparison table, rewrites every file it owns and deletes stale ones. A run must leave
`git status` clean.
"""

import json
import math
import zipfile
from pathlib import Path

ROOT = Path(__file__).resolve().parent.parent
DATA = ROOT / "src/main/resources/data/createevenmorerecipes"
ASSEMBLY = DATA / "recipe/sequenced_assembly"
OUT = DATA / "recipe/fabricating"
CREATE_JARS = sorted(p for p in (Path.home() / ".gradle/caches/modules-2/files-2.1/com.simibubi.create").glob(
    "create-1.21.1/*/*/create-1.21.1-*.jar") if not p.name.endswith("-sources.jar"))
MAX_INGREDIENTS = 9

HARDENED_GEAR = {"item": "createevenmorerecipes:hardened_steel_gear"}
BLAZESTEEL_ROD = {"item": "createevenmorerecipes:blazesteel_rod"}

# name -> (where its assembly lives, gear ingredients, processing_time in ticks at 64 RPM)
MECHANISMS = {
    "precision_mechanism": ("create", [{"tag": "c:gears/iron"}], 100),
    "logistics_mechanism": ("ours", [{"tag": "createevenmorerecipes:gated/gears/bronze"}], 150),
    "thermal_mechanism": ("ours", [{"tag": "createevenmorerecipes:gated/gears/bronze"}], 150),
    "parallel_mechanism": ("ours", [{"tag": "createevenmorerecipes:gated/gears/steel"}], 200),
    "network_mechanism": ("ours", [HARDENED_GEAR, BLAZESTEEL_ROD], 300),
    "kinetic_mechanism": ("ours", [HARDENED_GEAR, BLAZESTEEL_ROD], 300),
}


def load_assembly(name, where):
    if where == "ours":
        return json.loads((ASSEMBLY / (name + ".json")).read_text())
    with zipfile.ZipFile(CREATE_JARS[-1]) as z:
        return json.loads(z.read("data/create/recipe/sequenced_assembly/%s.json" % name))


def key(ingredient):
    return json.dumps(ingredient, sort_keys=True)


def analyse(recipe):
    """(base ingredient, [(ingredient, total deployed over all loops)], [(fluid ingredient, total mB)], result id)."""
    loops = recipe["loops"]
    deployed, fluids = {}, {}
    for step in recipe["sequence"]:
        if step["type"] == "create:deploying":
            ing = step["ingredients"][1]
            deployed[key(ing)] = deployed.get(key(ing), 0) + loops
        elif step["type"] == "create:filling":
            ing = dict(step["ingredients"][1])
            amount = ing.pop("amount")
            fluids[key(ing)] = fluids.get(key(ing), 0) + loops * amount
    return (recipe["ingredient"],
            [(json.loads(k), n) for k, n in deployed.items()],
            [(json.loads(k), n) for k, n in fluids.items()],
            recipe["results"][0]["id"])


def build(name, where, gears, time):
    recipe = load_assembly(name, where)
    base, deployed, fluids, result = analyse(recipe)
    assert len(fluids) <= 1, name + ": the fabricator takes one fluid"
    old_deployed = sum(n for _, n in deployed)
    counts = [math.ceil(n / 2) for _, n in deployed]
    fixed = 1 + len(gears)
    while sum(counts) + fixed > MAX_INGREDIENTS:
        counts[counts.index(max(counts))] -= 1
        assert min(counts) >= 1, name + ": does not fit the 9 ingredient limit"
    new_deployed = sum(counts)
    assert new_deployed < old_deployed, name + ": must use fewer deployed items than the assembly"

    ingredients = [base]
    for (ing, _), n in zip(deployed, counts):
        ingredients += [ing] * n
    ingredients += gears
    assert len(ingredients) <= MAX_INGREDIENTS
    item_count = len(ingredients)
    out = {"type": "createevenmorerecipes:fabricating", "ingredients": ingredients}
    old_fluid = new_fluid = 0
    if fluids:
        fluid, total = fluids[0]
        old_fluid = total
        new_fluid = int(math.ceil(total / 2 / 5) * 5)
        assert new_fluid < old_fluid
        out["ingredients"].append({"type": fluid["type"], "fluid": fluid["fluid"], "amount": new_fluid})
    out["results"] = [{"id": result}]
    out["processing_time"] = time
    return out, (name, old_deployed, new_deployed, old_fluid, new_fluid, item_count)


def main():
    OUT.mkdir(parents=True, exist_ok=True)
    rows, written = [], set()
    for name, (where, gears, time) in MECHANISMS.items():
        recipe, row = build(name, where, gears, time)
        (OUT / (name + ".json")).write_text(json.dumps(recipe, indent=2) + "\n")
        written.add(name + ".json")
        rows.append(row)
    for stale in OUT.glob("*.json"):
        if stale.name not in written:
            stale.unlink()
    print("%-20s %9s %9s %9s %9s %7s" % ("mechanism", "assembly", "fabric.", "asm mB", "fab mB", "items"))
    for name, od, nd, of, nf, items in rows:
        print("%-20s %9d %9d %9d %9d %7d" % (name, od, nd, of, nf, items))


if __name__ == "__main__":
    main()

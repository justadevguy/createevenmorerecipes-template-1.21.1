#!/usr/bin/env python3
"""Generates the Brass Lathe (FR15) turning recipes: src/main/resources/data/createevenmorerecipes/recipe/turning/.

Usage (from the repo root): python3 tools/frontier/gen_lathe_recipes.py

Wood only (no metal, nothing from the ore line). The rule: a turning recipe yields at most 1.5x what vanilla crafting
gets out of the same wood. Vanilla baselines, in "plank-equivalents" (a log or stem = 4 planks, a bamboo block = 2
planks, a plank = 1, a stick = 1/2 plank):
  sticks     2 planks -> 4 sticks                             : 2 per plank
  bowl       3 planks -> 4 bowls                              : 4/3 per plank
  ladder     7 sticks (3.5 planks) -> 3 ladders               : 6/7 per plank
  fence      4 planks + 2 sticks (5 planks) -> 3 fences       : 3/5 per plank
  fence gate 2 planks + 4 sticks (4 planks) -> 1 gate         : 1/4 per plank
  trapdoor   6 planks -> 2 trapdoors                          : 1/3 per plank
  sign       6 planks + 1 stick (6.5 planks) -> 3 signs       : 6/13 per plank
  button     1 plank -> 1 button                              : 1 per plank
Every recipe takes ONE input item, so the yield is a guaranteed count plus (when the 1.5x budget has room left) one
extra item at a chance in steps of 0.05; the expected yield is checked against 1.5x and the script exits 1 on a
violation. A rerun deletes recipe/turning/ first and rewrites it, so it leaves `git status` clean.
"""

import json
import math
import sys
from fractions import Fraction
from pathlib import Path

ROOT = Path(__file__).resolve().parent.parent.parent
OUT = ROOT / "src/main/resources/data/createevenmorerecipes/recipe/turning"
CAP = Fraction(3, 2)

# wood -> (stripped log or stem, stripped wood or hyphae or None, planks, plank-equivalents of the log)
WOODS = {
    "oak": ("minecraft:stripped_oak_log", "minecraft:stripped_oak_wood", "minecraft:oak_planks", 4),
    "spruce": ("minecraft:stripped_spruce_log", "minecraft:stripped_spruce_wood", "minecraft:spruce_planks", 4),
    "birch": ("minecraft:stripped_birch_log", "minecraft:stripped_birch_wood", "minecraft:birch_planks", 4),
    "jungle": ("minecraft:stripped_jungle_log", "minecraft:stripped_jungle_wood", "minecraft:jungle_planks", 4),
    "acacia": ("minecraft:stripped_acacia_log", "minecraft:stripped_acacia_wood", "minecraft:acacia_planks", 4),
    "dark_oak": ("minecraft:stripped_dark_oak_log", "minecraft:stripped_dark_oak_wood", "minecraft:dark_oak_planks", 4),
    "mangrove": ("minecraft:stripped_mangrove_log", "minecraft:stripped_mangrove_wood", "minecraft:mangrove_planks", 4),
    "cherry": ("minecraft:stripped_cherry_log", "minecraft:stripped_cherry_wood", "minecraft:cherry_planks", 4),
    "bamboo": ("minecraft:stripped_bamboo_block", None, "minecraft:bamboo_planks", 2),
    "crimson": ("minecraft:stripped_crimson_stem", "minecraft:stripped_crimson_hyphae", "minecraft:crimson_planks", 4),
    "warped": ("minecraft:stripped_warped_stem", "minecraft:stripped_warped_hyphae", "minecraft:warped_planks", 4),
}
TREATED = "createevenmorerecipes:treated_planks"

# product -> (vanilla yield per plank-equivalent, processing time in ticks)
PER_PLANK = {
    "sticks": (Fraction(2), 40),
    "bowl": (Fraction(4, 3), 40),
    "ladder": (Fraction(6, 7), 60),
    "fence": (Fraction(3, 5), 60),
    "fence_gate": (Fraction(1, 4), 80),
    "trapdoor": (Fraction(1, 3), 60),
    "sign": (Fraction(6, 13), 80),
    "button": (Fraction(1), 40),
}
violations = []


def yields(product, planks_eq, name):
    """Guaranteed count and extra-item chance for one input worth `planks_eq` plank-equivalents."""
    vanilla = PER_PLANK[product][0] * planks_eq
    budget = vanilla * CAP
    count = math.floor(budget)
    chance = Fraction(math.floor((budget - count) * 20), 20)
    expected = count + chance
    if expected > budget:
        violations.append("%s: expected %s > cap %s" % (name, float(expected), float(budget)))
    return count, chance, vanilla


def results(item, count, chance):
    out = []
    if count:
        out.append({"id": item, "count": count} if count > 1 else {"id": item})
    if chance:
        out.append({"id": item, "chance": float(chance)})
    return out


def write(name, ingredient, product, item, planks_eq):
    count, chance, _ = yields(product, planks_eq, name)
    res = results(item, count, chance)
    recipe = {
        "type": "createevenmorerecipes:turning",
        "ingredients": [ingredient],
        "results": res,
        "processing_time": PER_PLANK[product][1],
    }
    (OUT / (name + ".json")).write_text(json.dumps(recipe, indent=2) + "\n")


def item(i):
    return {"item": i}


def main():
    if OUT.exists():
        for f in OUT.glob("*.json"):
            f.unlink()
    OUT.mkdir(parents=True, exist_ok=True)
    for wood, (log, stripped_wood, planks, eq) in WOODS.items():
        for src, label in ((log, "log"), (stripped_wood, "wood")):
            if src:
                write("%s_%s_sticks" % (wood, label), item(src), "sticks", "minecraft:stick", eq)
        write("%s_fence" % wood, item(log), "fence", "minecraft:%s_fence" % wood, eq)
        write("%s_fence_gate" % wood, item(log), "fence_gate", "minecraft:%s_fence_gate" % wood, eq)
        write("%s_trapdoor" % wood, item(log), "trapdoor", "minecraft:%s_trapdoor" % wood, eq)
        write("%s_sign" % wood, item(log), "sign", "minecraft:%s_sign" % wood, eq)
        write("%s_button" % wood, item(planks), "button", "minecraft:%s_button" % wood, 1)
    # Wood-agnostic products from any plank.
    write("bowls", {"tag": "minecraft:planks"}, "bowl", "minecraft:bowl", 1)
    write("ladders", {"tag": "minecraft:planks"}, "ladder", "minecraft:ladder", 1)
    # Treated Planks (this mod's Create-style treated wood; not in #minecraft:planks).
    write("treated_planks_sticks", item(TREATED), "sticks", "minecraft:stick", 1)
    write("treated_planks_bowls", item(TREATED), "bowl", "minecraft:bowl", 1)
    write("treated_planks_ladders", item(TREATED), "ladder", "minecraft:ladder", 1)
    if violations:
        print("\n".join(violations))
        sys.exit(1)
    print("Wrote %d turning recipes, all within %sx of vanilla." % (len(list(OUT.glob("*.json"))), float(CAP)))


if __name__ == "__main__":
    main()

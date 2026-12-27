#!/usr/bin/env python3
"""Generates the Salvager's recipes (`recipe/salvaging/`, recipe type `createevenmorerecipes:salvaging`).

Usage (from the repo root, stdlib only):

    python3 tools/gen_salvage_recipes.py

This script owns the whole `recipe/salvaging/` directory: never hand-edit it. A run rewrites every file it owns and
deletes stale ones, so `git status` stays clean when nothing changed.

Each recipe is Create's standard processing JSON: one item ingredient, item results. The results are the FULL durability
return. The machine multiplies every result count by the item's remaining durability fraction at run time (see
SalvagerBlockEntity), rounding down and turning the remainder into a chance of one more.

The iron and gold of every item are priced by `tools/fabrication/part_costs.py`: the CHEAPEST route to the item
(crafting, Create's saw, the Trip Hammer's `hammering`, and any Fabrication recipe), not the crafting recipe. The
Trip Hammer makes a Bucket from 2 sheets instead of 3 ingots, a Cauldron from 5 sheets instead of 7 and a Minecart
from 7 sheets for 2, so 75% of the crafting cost would give back more metal than the cheapest route puts in (a loop).
Run `python3 tools/fabrication/gen_fabrication_recipes.py` BEFORE this script (it writes the Fabrication recipes this
one reads), and rerun that script afterwards (its loop checker scans the recipes written here).

Rules (the script asserts the first one for every item):
  * The full-durability return is strictly LESS than the CHEAPEST cost of the item: 75% of each material, rounded down.
    Chipped and Damaged Anvils are already worn, so they return 50% and 25%.
  * Iron and gold come back as nuggets (9 per ingot), rounded down with no chance entry. Everything else (diamonds,
    leather, string, sticks, ...) is rounded down and the remainder is a `chance` entry for one more.
  * Netherite gear is a diamond item upgraded with a Netherite Ingot: it returns what the diamond item returns, plus
    one Netherite Scrap at 75% chance. Never a Netherite Ingot.
  * Chainmail armor is not craftable; it counts as half of the matching iron armor's metal.
  * Wooden and stone tools are skipped.
"""

import json
from fractions import Fraction
from math import floor
import sys
from pathlib import Path

ROOT = Path(__file__).resolve().parent.parent
sys.path.insert(0, str(ROOT / "tools" / "fabrication"))
import part_costs  # noqa: E402  (the cost model: cheapest route of every item)
OUT = ROOT / "src/main/resources/data/createevenmorerecipes/recipe/salvaging"

FACTOR = Fraction(3, 4)
NUGGETS = {"minecraft:iron_nugget", "minecraft:gold_nugget"}
IRON, GOLD = "minecraft:iron_nugget", "minecraft:gold_nugget"
DIAMOND, SCRAP = "minecraft:diamond", "minecraft:netherite_scrap"
STICK, STRING, LEATHER = "minecraft:stick", "minecraft:string", "minecraft:leather"

# Crafting cost in material units (nuggets for iron and gold, ingots-equivalent of scrap for netherite).
TOOLS = {  # name -> (material count, sticks)
    "sword": (2, 1), "pickaxe": (3, 2), "axe": (3, 2), "shovel": (1, 2), "hoe": (2, 2),
}
ARMOR = {"helmet": 5, "chestplate": 8, "leggings": 7, "boots": 4}


def nuggets(ingots):
    return Fraction(ingots) * 9


class Salvage:
    def __init__(self, item, cost, time=100, factor=FACTOR, extra=None):
        self.item = item            # the salvaged item id
        self.cost = cost            # {result item: crafting cost in units}
        self.time = time
        self.factor = factor
        self.extra = extra or []    # [(item, count, chance)] added as they are (netherite scrap)

    def results(self):
        """[(item id, count, chance)] at full durability."""
        out = []
        for item, cost in self.cost.items():
            value = cost * self.factor
            whole = floor(value)
            frac = value - whole
            if whole > 0:
                remaining = whole
                while remaining > 0:
                    take = min(64, remaining)
                    out.append((item, take, 1.0))
                    remaining -= take
            if item not in NUGGETS and frac > 0:
                out.append((item, 1, round(float(frac), 4)))
        return out + list(self.extra)

    def expected(self):
        """{item: expected count} of results(), for the check."""
        totals = {}
        for item, count, chance in self.results():
            totals[item] = totals.get(item, Fraction(0)) + count * Fraction(chance).limit_denominator(10000)
        return totals


def check(salvage, costs):
    """The return of every material is strictly less than what crafting the item took."""
    got = salvage.expected()
    assert got, "%s returns nothing" % salvage.item
    for item, amount in got.items():
        assert item in costs, "%s returns %s, which it does not cost" % (salvage.item, item)
        assert amount < costs[item], "%s returns %s x%s, crafting cost %s" % (salvage.item, item, amount, costs[item])
    assert not any(i == "minecraft:netherite_ingot" for i in got), "%s returns a Netherite Ingot" % salvage.item


REPRICED = []  # (item, material, crafting cost in nuggets, cheapest cost in nuggets) for the items a cheaper route changed


def price(salvage):
    """Replace the iron and gold cost of the item by its cheapest route (part_costs), in nuggets."""
    cheapest = part_costs.cheapest(salvage.item)
    for nugget, metal in ((IRON, "iron"), (GOLD, "gold")):
        if nugget not in salvage.cost:
            continue
        new = cheapest.get(metal, Fraction(0))
        assert new > 0, "%s: part_costs has no %s cost" % (salvage.item, metal)
        if new != salvage.cost[nugget]:
            REPRICED.append((salvage.item, metal, salvage.cost[nugget], new))
        salvage.cost[nugget] = new


def build():
    recipes = []  # (Salvage, full cost table used by the check)

    def add(salvage, costs=None):
        price(salvage)
        recipes.append((salvage, costs if costs is not None else dict(salvage.cost)))

    # Tools and armor in iron, gold and diamond; netherite = diamond + scrap.
    for kind, base in (("iron", IRON), ("golden", GOLD), ("diamond", DIAMOND)):
        per = nuggets(1) if base != DIAMOND else Fraction(1)
        for tool, (count, sticks) in TOOLS.items():
            cost = {base: per * count, STICK: Fraction(sticks)}
            add(Salvage("minecraft:%s_%s" % (kind, tool), cost, time=100))
        for piece, count in ARMOR.items():
            cost = {base: per * count}
            add(Salvage("minecraft:%s_%s" % (kind, piece), cost, time=120))
    for tool, (count, sticks) in TOOLS.items():
        cost = {DIAMOND: Fraction(count), STICK: Fraction(sticks)}
        full = dict(cost, **{SCRAP: Fraction(4)})  # a Netherite Ingot is 4 scrap and 4 gold
        add(Salvage("minecraft:netherite_%s" % tool, cost, time=140, extra=[(SCRAP, 1, 0.75)]), full)
    for piece, count in ARMOR.items():
        cost = {DIAMOND: Fraction(count)}
        full = dict(cost, **{SCRAP: Fraction(4)})
        add(Salvage("minecraft:netherite_%s" % piece, cost, time=160, extra=[(SCRAP, 1, 0.75)]), full)

    # Chainmail: half of the iron armor's metal.
    for piece, count in ARMOR.items():
        add(Salvage("minecraft:chainmail_%s" % piece, {IRON: nuggets(count) / 2}, time=100))
    # Leather armor.
    for piece, count in ARMOR.items():
        add(Salvage("minecraft:leather_%s" % piece, {LEATHER: Fraction(count)}, time=80))
    # Horse armor.
    add(Salvage("minecraft:iron_horse_armor", {IRON: nuggets(7)}, time=140))
    add(Salvage("minecraft:golden_horse_armor", {GOLD: nuggets(7)}, time=140))
    add(Salvage("minecraft:diamond_horse_armor", {DIAMOND: Fraction(7)}, time=160))

    # Equipment and metal goods.
    add(Salvage("minecraft:shears", {IRON: nuggets(2)}, time=80))
    add(Salvage("minecraft:flint_and_steel", {IRON: nuggets(1), "minecraft:flint": Fraction(1)}, time=80))
    add(Salvage("minecraft:shield", {IRON: nuggets(1), "minecraft:oak_planks": Fraction(6)}, time=100))
    add(Salvage("minecraft:bow", {STICK: Fraction(3), STRING: Fraction(3)}, time=80))
    # Crossbow: 3 sticks, 2 string, 1 iron ingot and a Tripwire Hook (half an ingot, half a stick, half a plank).
    add(Salvage("minecraft:crossbow", {IRON: nuggets(1) + Fraction(9, 2), STICK: Fraction(7, 2), STRING: Fraction(2),
                                       "minecraft:oak_planks": Fraction(1, 2)}, time=100))
    add(Salvage("minecraft:fishing_rod", {STICK: Fraction(3), STRING: Fraction(2)}, time=80))
    add(Salvage("minecraft:compass", {IRON: nuggets(4), "minecraft:redstone": Fraction(1)}, time=100))
    add(Salvage("minecraft:clock", {GOLD: nuggets(4), "minecraft:redstone": Fraction(1)}, time=100))
    add(Salvage("minecraft:bucket", {IRON: nuggets(3)}, time=80))
    add(Salvage("minecraft:cauldron", {IRON: nuggets(7)}, time=140))
    # Anvil: 3 Iron Blocks and 4 Iron Ingots. The worn ones return less.
    anvil = nuggets(27) + nuggets(4)
    add(Salvage("minecraft:anvil", {IRON: anvil}, time=200))
    add(Salvage("minecraft:chipped_anvil", {IRON: anvil}, time=200, factor=Fraction(1, 2)))
    add(Salvage("minecraft:damaged_anvil", {IRON: anvil}, time=200, factor=Fraction(1, 4)))
    add(Salvage("minecraft:minecart", {IRON: nuggets(5)}, time=100))
    # Rails: 16 / 6 / 6 / 6 rails per craft.
    add(Salvage("minecraft:rail", {IRON: nuggets(6) / 16, STICK: Fraction(1, 16)}, time=40))
    add(Salvage("minecraft:powered_rail", {GOLD: nuggets(6) / 6, STICK: Fraction(1, 6), "minecraft:redstone": Fraction(1, 6)}, time=40))
    add(Salvage("minecraft:detector_rail", {IRON: nuggets(6) / 6, "minecraft:redstone": Fraction(1, 6)}, time=40))
    add(Salvage("minecraft:activator_rail", {IRON: nuggets(6) / 6, STICK: Fraction(2, 6)}, time=40))
    # Small Parts chat 2: shafts and cogwheels back out of Create's machines. Each count is what the CHEAPEST route puts into
    # one (Gear Hobber and hardware recipes included: 16 cogwheels make 9 gearboxes, 4 shafts 9 clutches, 2 cogwheels and
    # molten copper 5 pumps), so the 75% that comes back is always less than went in.
    for item, part, count in (
            ("millstone", "cogwheel", 1), ("mechanical_mixer", "cogwheel", 1), ("gantry_carriage", "cogwheel", 1),
            ("sequenced_gearshift", "cogwheel", 1), ("gearshift", "cogwheel", Fraction(4, 9)), ("mechanical_pump", "cogwheel", Fraction(2, 5)),
            ("gearbox", "cogwheel", Fraction(16, 9)), ("vertical_gearbox", "cogwheel", Fraction(16, 9)),
            ("mechanical_press", "shaft", 1), ("encased_fan", "shaft", 1), ("mechanical_bearing", "shaft", 1),
            ("windmill_bearing", "shaft", 1), ("turntable", "shaft", 1), ("water_wheel", "shaft", 1),
            ("clutch", "shaft", Fraction(4, 9)), ("chain_conveyor", "large_cogwheel", Fraction(1, 2))):
        sv = Salvage("create:" + item, {"create:" + part: Fraction(count)}, time=100)
        recipes.append((sv, dict(sv.cost)))
    # Fluid Expansion F8a: what a corroded copper pipe / tank leaves behind. Not priced by part_costs (they are not
    # crafted): a pipe is about 2.25 copper nuggets of a Fluid Pipe, a tank plate one ingot's 9; the Salvager gives back
    # a little less (floor of 75%), and a repaired block never costs more than it returns.
    for item, nugs, time in (("corroded_pipe", Fraction(9, 4), 60), ("corroded_tank_plate", Fraction(9), 80)):
        sv = Salvage("createevenmorerecipes:" + item, {"create:copper_nugget": nugs}, time=time)
        recipes.append((sv, dict(sv.cost)))
    return recipes


def recipe_json(salvage):
    results = []
    for item, count, chance in salvage.results():
        entry = {"id": item}
        if count != 1:
            entry["count"] = count
        if chance != 1.0:
            entry["chance"] = chance
        results.append(entry)
    return {
        "type": "createevenmorerecipes:salvaging",
        "processing_time": salvage.time,
        "ingredients": [{"item": salvage.item}],
        "results": results,
    }


def main():
    OUT.mkdir(parents=True, exist_ok=True)
    wanted = {}
    for salvage, costs in build():
        check(salvage, costs)
        name = salvage.item.split(":")[1]
        assert name not in wanted, name
        wanted[name] = recipe_json(salvage)
    for name, data in wanted.items():
        text = json.dumps(data, indent=2) + "\n"
        path = OUT / (name + ".json")
        if not path.exists() or path.read_text() != text:
            path.write_text(text)
    for path in OUT.glob("*.json"):
        if path.stem not in wanted:
            path.unlink()
    print("Wrote %d salvaging recipes." % len(wanted))
    for item, metal, old, new in REPRICED:
        print("  priced by its cheapest route: %s %s %s -> %s nuggets" % (item, metal, float(old), float(new)))


if __name__ == "__main__":
    main()

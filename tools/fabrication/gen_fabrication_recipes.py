#!/usr/bin/env python3
"""Generates the Fabrication machines' recipes and runs the loop checker.

Usage (from the repo root, stdlib only):

    python3 tools/fabrication/gen_fabrication_recipes.py            # write recipes, run the checks, exit 1 on a violation
    python3 tools/fabrication/gen_fabrication_recipes.py --yields   # also print the part / yield table
    python3 tools/fabrication/gen_fabrication_recipes.py --selftest # test the batch picker on sample parts, write nothing

Owns `recipe/{stamping,extruding,hobbing,die_casting}/` (and, from the Stamping stage, the Offcut recipes; list them
in EXTRA_OWNED_DIRS): never hand-edit them. A run rewrites every file it owns and deletes stale ones, so `git status`
stays clean when nothing changed. `tools/gen_salvage_recipes.py` prices its returns from `part_costs.cheapest`, which
READS the recipes this script writes: run THIS script first, then the salvage script, then this one again if the
salvage output changed anything (the last line of this script's output says if a rerun is needed; both are
idempotent, and the checker below proves no recycler returns more than a part's cheapest cost).

Each machine has ONE table of `Part`s (empty until its stage). A Part names the output, the metal-bearing inputs of a
batch of one unit, the non-metal inputs and the machine's own JSON keys (die, filter, fluid...). The batch picker
chooses the smallest integer batch k whose ratio is at most the tier's target and within 10% of it: the recipe takes k
units of the metal inputs and makes n parts, where
    ratio = (baseline cost per part) / (this recipe's cost per part)
and the baseline is the part's cheapest crafting / hammering route (`part_costs.baseline`). Non-metal inputs scale with
the number of parts made, rounded up. Parts with no metal at all (belt connectors) are compared by their non-metal
inputs instead.

Checks (a violation prints a line and exits 1):
  1. every Fabrication recipe's ratio against the part's baseline is at most 2.5 (the hard cap, offcuts and any other
     metal returned included);
  2. no loops: for EVERY recipe in this mod's data dir that takes a costed part (any part in `part_costs`) and returns
     metal (nuggets, ingots, sheets, blocks, scrap, offcuts, molten metal), the metal returned (expected value) is
     strictly less than the metal that went in (all its inputs, per metal). For the Salvager that is exactly "less than
     the part's cheapest cost";
  3. Fabrication outputs and Offcuts are never inputs of `recipe/*/{ore,refinery,alloy,gem}/`, and no Offcut is in a
     `c:nuggets` tag.
"""

import argparse
import json
import math
import sys
from dataclasses import dataclass, field
from fractions import Fraction
from pathlib import Path

HERE = Path(__file__).resolve().parent
sys.path.insert(0, str(HERE))
import part_costs as pc  # noqa: E402

F = Fraction
ROOT = pc.ROOT
RECIPES = pc.RECIPES
DATA = ROOT / "src/main/resources/data"

CAP = F(5, 2)                 # no part from any machine is cheaper than 1/2.5 of its baseline
WINDOW = F(9, 10)             # the picked ratio is at least this fraction of the target
MAX_BATCH = 64
#: Directories (under recipe/) of recipes this script writes besides the machine dirs (Offcut recipes, from stage 1).
EXTRA_OWNED_DIRS = []


@dataclass
class Part:
    """One Fabrication recipe family: `inputs` (metal-bearing, per unit) -> `n` parts of `out`."""
    out: str                                   # output item id
    inputs: dict                               # {"item id" or "#tag": count} per UNIT, scaled by the batch
    name: str = ""                             # file name stem; default = output path
    nonmetal: dict = field(default_factory=dict)   # {item id or "#tag": per part} (planks, sticks, kelp ...), scaled by n
    fluid: tuple = None                        # (fluid id, mB per unit) for the Die Caster, scaled by the batch
    offcut: tuple = None                       # (offcut item id, chance per run) added as an extra result
    extra: dict = field(default_factory=dict)  # machine-specific JSON keys (die, filter, processing_time, ...)
    target: F = None                           # overrides the machine's target ratio (never above CAP)

    def file_name(self):
        return self.name or self.out.split(":")[1]


@dataclass
class Machine:
    dir: str                                   # recipe/<dir>/, recipe type createevenmorerecipes:<dir>
    target: F                                  # the tier's target ratio
    parts: list = field(default_factory=list)

    @property
    def type(self):
        return "createevenmorerecipes:" + self.dir


# --- the tables: one per machine, filled by the machine's stage ------------------------------------------------------
STAMPING = Machine("stamping", F(3, 2))        # Iron: Stamping Press (+ Parallel, Routed)
EXTRUDING = Machine("extruding", F(2))         # Bronze: Extruder (lubrication adds expected +12.5% on top, not in the recipe)
HOBBING = Machine("hobbing", F(9, 4))          # Steel: Gear Hobber
DIE_CASTING = Machine("die_casting", F(5, 2))  # Blazesteel: Die Caster (the cap)

# --- Die Caster (stage 5): molten metal + up to 2 item types -> parts at 2.5x --------------------------------------------
# `fluid` = (molten fluid, mB per UNIT of the batch); `inputs` are per UNIT too; `nonmetal` is per PART made. A unit is
# the metal one crafting recipe's worth of the part's metal cost where possible. Never Bronze/Steel/Blazesteel fluid
# blocks (Thermal gate), never Brass Funnels/Tunnels (a bulk Mechanical Crafting route with a mechanism exists), nothing
# with a mechanism in it; the Iron Smart Fluid Pipe is left out (see fabrication.md).
_MI, _MC, _MS = "createevenmorerecipes:molten_iron", "createevenmorerecipes:molten_copper", "createevenmorerecipes:molten_steel"
_ANDESITE, _KELP = "minecraft:andesite", "minecraft:dried_kelp"
_raw = {}


def raw_baseline(item):
    """Like `part_costs.baseline`, but every ingredient part is priced by ITS raw crafting cost too (not its cheapest
    route), so a recipe cannot use a Fabrication-made part and multiply it again: the cost of `item` made from nothing
    but raw metal by crafting-style routes and hammering."""
    if item in pc.BASE:
        return pc.BASE[item]
    if item in pc.NONMETAL or item.startswith("~"):
        return pc.nonmetal(item.lstrip("~"))
    if item in _raw:
        return _raw[item]
    best = None
    for kind, n, ings, _ in pc.CRAFT.get(item, ()):
        if kind in pc.NOT_BASELINE:
            continue
        total = pc.ZERO
        for ing, cnt in ings.items():
            total = total + raw_baseline(ing) * cnt
        per = total / n
        if best is None or (per.total(), per.misc_total()) < (best.total(), best.misc_total()):
            best = per
    for r in pc.routes(item, {"hammering"}):
        per = r.total / r.out
        if best is None or (per.total(), per.misc_total()) < (best.total(), best.misc_total()):
            best = per
    _raw[item] = best if best is not None else pc.nonmetal(item)
    return _raw[item]


def raw_target(item, target=CAP):
    """`target`, lowered so that the part is at most `target` times cheaper than its RAW crafting cost, not only than
    its baseline at the cheapest prices (`baseline` uses Fabrication-made ingredients, which would compound ratios)."""
    cheap, raw = pc.baseline(item).total(), raw_baseline(item).total()
    return min(F(target), F(target) * cheap / raw) if raw > 0 else F(target)


def cast(out, inputs, **kw):
    """A Die Caster Part whose target is held to the raw crafting cost (see `raw_target`)."""
    return Part(out, inputs, target=raw_target(out, F(5, 2)), **kw)


DIE_CASTING.parts += [
    # One Andesite Alloy's worth of molten iron (10 mB) + 1 Andesite -> 10 shafts (the ladder's top: crafting 4, saw 6, Extruder 8).
    cast("create:shaft", {_ANDESITE: 1}, fluid=(_MI, 10)),
    cast("create:fluid_pipe", {}, fluid=(_MC, 10)),
    cast("create:andesite_casing", {_ANDESITE: 1}, fluid=(_MI, 10)),
    cast("create:copper_casing", {}, fluid=(_MC, 90)),
    # Brass is mixed from 1 copper + 1 zinc ingot (2 brass ingots): molten copper + a Zinc Ingot.
    cast("create:brass_casing", {"create:zinc_ingot": 1}, fluid=(_MC, 90)),
    cast("create:railway_casing", {"create:zinc_ingot": 1}, nonmetal={"#c:plates/obsidian": 1}, fluid=(_MC, 90)),
    # Steel Casing: an Andesite Alloy (the casing's Andesite Casing without its wood) + molten Steel for the sheet.
    cast("createevenmorerecipes:steel_casing", {"create:andesite_alloy": 1}, fluid=(_MS, 90)),
    cast("create:fluid_tank", {}, nonmetal={"minecraft:barrel": 1}, fluid=(_MC, 180)),
    cast("create:item_vault", {}, nonmetal={"minecraft:barrel": 1}, fluid=(_MI, 180)),
    cast("create:fluid_valve", {"create:iron_sheet": 1}, fluid=(_MC, 67.5)),
    cast("create:mechanical_pump", {"create:cogwheel": 1}, fluid=(_MC, 67.5)),
    cast("create:smart_fluid_pipe", {"create:brass_sheet": 1, "create:electron_tube": 1}, fluid=(_MC, 67.5)),
    # This mod's Iron tier (iron sheet on top of Create's part); Bronze/Steel/Blazesteel ones are Thermal-gated.
    cast("createevenmorerecipes:iron_fluid_tank", {"create:iron_sheet": 1}, nonmetal={"minecraft:barrel": 1}, fluid=(_MC, 180)),
    cast("createevenmorerecipes:iron_fluid_valve", {"create:iron_sheet": 2}, fluid=(_MC, 67.5)),
    cast("createevenmorerecipes:iron_mechanical_pump", {"create:iron_sheet": 1, "create:cogwheel": 1}, fluid=(_MC, 67.5)),
    cast("create:andesite_funnel", {_ANDESITE: 1}, nonmetal={_KELP: F(1, 2)}, fluid=(_MI, 10)),
    cast("create:andesite_tunnel", {_ANDESITE: 1}, nonmetal={_KELP: 1}, fluid=(_MI, 10)),
    cast("minecraft:anvil", {}, fluid=(_MI, 100)),
    cast("minecraft:lantern", {}, nonmetal={"minecraft:torch": 1}, fluid=(_MI, 80)),
    cast("minecraft:soul_lantern", {}, nonmetal={"minecraft:soul_torch": 1}, fluid=(_MI, 80)),
]
MACHINES = [STAMPING, EXTRUDING, HOBBING, DIE_CASTING]
# stage hooks: each machine's stage appends its Parts to its list here, e.g.
#   STAMPING.parts += [Part(out="create:metal_bracket", inputs={...}, extra={"die": "createevenmorerecipes:plate_die"}), ...]


# --- ingredient helpers ----------------------------------------------------------------------------------------------
def ing_json(key):
    return {"tag": key[1:]} if key.startswith("#") else {"item": key}


def ing_cost(key):
    if key.startswith("#"):
        tag = key[1:]
        c = pc.tag_cost(tag)
        if c is not None:
            return c
        it = pc.tag_item(tag)
        return pc.item_cost(it) if it else pc.nonmetal(key)
    return pc.item_cost(key)


def unit_cost(part):
    """Metal and non-metal cost of one UNIT of inputs (before offcuts), a V."""
    total = pc.ZERO
    for key, count in part.inputs.items():
        total = total + ing_cost(key) * count
    if part.fluid:
        total = total + pc.fluid_cost(part.fluid[0], part.fluid[1])
    return total


def offcut_value(part):
    if not part.offcut:
        return pc.ZERO
    return pc.result_value(part.offcut[0], 1, F(part.offcut[1]).limit_denominator(1000))


def _measure(v, use_metal):
    return v.total() if use_metal else v.misc_total()


def pick_batch(part, target):
    """(k, n, ratio): the smallest batch k of unit inputs whose ratio is <= target and within 10% of it."""
    target = F(target)
    base = pc.baseline(part.out)
    use_metal = base.total() > 0
    cb = _measure(base, use_metal)
    assert cb > 0, "%s: no baseline cost" % part.out
    unit = unit_cost(part)
    u = _measure(unit, use_metal)
    assert u > 0, "%s: inputs cost nothing" % part.out
    ret = _measure(offcut_value(part), use_metal)
    best = None
    for k in range(1, MAX_BATCH + 1):
        cost = k * u - ret                    # what one run costs after the expected offcut
        if cost <= 0:
            continue
        n = math.floor(target * cost / cb)    # largest n with ratio = n * cb / cost <= target
        if n < 1:
            continue
        ratio = n * cb / cost
        if ratio >= target * WINDOW:
            return k, n, ratio
        if best is None or ratio > best[2]:
            best = (k, n, ratio)
    assert best is not None, "%s: no batch makes one part" % part.out
    print("WARNING: %s: no batch within 10%% of %s, using k=%d n=%d ratio %.3f" % (part.out, target, best[0], best[1], float(best[2])))
    return best


def recipe_json(machine, part, k, n):
    target = part.target or machine.target
    ingredients = []
    for key, count in part.inputs.items():
        ingredients += [ing_json(key)] * int(count * k)
    for key, per_part in part.nonmetal.items():
        ingredients += [ing_json(key)] * math.ceil(F(per_part) * n)
    results = [{"id": part.out, "count": n} if n != 1 else {"id": part.out}]
    if part.offcut:
        results.append({"id": part.offcut[0], "chance": float(part.offcut[1])})
    data = {"type": machine.type}
    data.update(part.extra)
    if part.fluid:  # Create 6 processing JSON: a fluid ingredient is an entry of "ingredients"
        ingredients.append({"type": "neoforge:single", "fluid": part.fluid[0], "amount": math.ceil(F(part.fluid[1]).limit_denominator(1000) * k)})
    data["ingredients"] = ingredients
    data["results"] = results
    return data


# --- writing ---------------------------------------------------------------------------------------------------------
def write_all():
    """Write every owned file, delete stale ones. Returns {path: text}."""
    wanted = {}
    for machine in MACHINES:
        names = set()
        for part in machine.parts:
            k, n, ratio = pick_batch(part, part.target or machine.target)
            name = part.file_name()
            assert name not in names, "%s: duplicate recipe name %s" % (machine.dir, name)
            names.add(name)
            wanted[RECIPES / machine.dir / (name + ".json")] = json.dumps(recipe_json(machine, part, k, n), indent=2) + "\n"
    changed = False
    for path, text in wanted.items():
        if not path.exists() or path.read_text() != text:
            path.parent.mkdir(parents=True, exist_ok=True)
            path.write_text(text)
            changed = True
    for d in [m.dir for m in MACHINES] + EXTRA_OWNED_DIRS:
        folder = RECIPES / d
        if not folder.is_dir():
            continue
        for path in folder.rglob("*.json"):
            if path not in wanted and not _extra_owned(path):
                path.unlink()
                changed = True
        if not any(folder.iterdir()):
            folder.rmdir()
    pc.reload()
    return wanted, changed


def _extra_owned(path):
    return False  # the Offcut recipe writer (stage 1) registers its files here


# --- checks ----------------------------------------------------------------------------------------------------------
def fab_outputs():
    """Item ids that Fabrication recipes produce, plus every Offcut."""
    out = {p.out for m in MACHINES for p in m.parts}
    for d in pc.FAB_DIRS:
        base = RECIPES / d
        if base.is_dir():
            for path in base.rglob("*.json"):
                out |= {r[0] for r in pc.recipe_results(json.loads(path.read_text())) if not pc.is_metal_result(r[0])}
    out |= {i for i in pc.BASE if i.endswith("_offcuts")}
    return out


def check_ratios(errors):
    rows = []
    for item in pc.all_parts():
        base = pc.baseline(item)
        use_metal = base.total() > 0
        cb = _measure(base, use_metal)
        for r in pc.routes(item, set(pc.FAB_DIRS)):
            per = r.total / r.out
            cost = _measure(per, use_metal)
            ratio = cb / cost if cost > 0 else F(10 ** 6)
            rows.append((item, r.kind, r.source, ratio))
            if ratio > CAP:
                errors.append("ratio %.3f > 2.5: %s (%s)" % (float(ratio), item, r.source))
    return rows


def _consumed_returned(data):
    """(consumed V, returned V, has part input) of one recipe JSON, metal only."""
    consumed, has_part = pc.ZERO, False
    for alts in pc.recipe_inputs(data):
        cheapest_alt = min((pc._one_cost(a) for a in alts), key=lambda v: (v.total(), v.misc_total()))
        consumed = consumed + cheapest_alt
        for kind, ident, _ in alts:
            item = ident if kind == "item" else (pc.tag_item(ident) if kind == "tag" else None)
            if item and pc.is_part(item):
                has_part = True
    returned = pc.ZERO
    for item, count, chance, fl in pc.recipe_results(data):
        returned = returned + pc.result_value(item, count, chance, fl)
    return consumed.metal(), returned.metal(), has_part


def check_loops(errors):
    """No recipe turns a costed part back into more metal than it cost (per metal)."""
    count = 0
    for path in sorted(RECIPES.rglob("*.json")):
        data = json.loads(path.read_text())
        consumed, returned, has_part = _consumed_returned(data)
        if not has_part or not returned:
            continue
        count += 1
        for metal, amount in returned.items():
            if amount >= consumed.get(metal, F(0)):
                errors.append("LOOP: %s returns %s %s nuggets, its inputs are worth %s" % (
                    path.relative_to(RECIPES), pc._fmt(amount), metal, pc._fmt(consumed.get(metal, F(0)))))
    return count


def check_ore_inputs(errors):
    outs = fab_outputs()
    for folder in RECIPES.iterdir():
        if not folder.is_dir():
            continue
        for sub in ("ore", "refinery", "alloy", "gem"):
            base = folder / sub
            if not base.is_dir():
                continue
            for path in base.rglob("*.json"):
                for alts in pc.recipe_inputs(json.loads(path.read_text())):
                    for kind, ident, _ in alts:
                        item = ident if kind == "item" else (pc.tag_item(ident) if kind == "tag" else None)
                        if item in outs:
                            errors.append("ore line takes a Fabrication output: %s uses %s" % (path.relative_to(RECIPES), item))
    for path in DATA.rglob("tags/item/**/*.json"):
        try:
            text = path.read_text()
        except OSError:
            continue
        if "_offcuts" in text and ("nuggets" in path.as_posix() or path.parent.name == "nuggets"):
            errors.append("an Offcut is in a nugget tag: %s" % path.relative_to(DATA))


# --- output ----------------------------------------------------------------------------------------------------------
def print_yields(rows):
    print("\nPart yields (per item, nuggets; ratio = baseline / route)")
    print("%-50s %-9s %-14s %-10s %s" % ("part", "route", "baseline", "cheapest", "ratio"))
    for item, kind, source, ratio in sorted(rows):
        print("%-50s %-9s %-14s %-10s %.3f" % (item, kind, pc.baseline(item).metal() or "-", pc.cheapest(item).metal() or "-", float(ratio)))
    print("\nParts whose cheapest route is not their baseline (hammering, saw, bulk crafting, Fabrication):")
    for item in pc.all_parts():
        b, c = pc.baseline(item), pc.cheapest(item)
        if b.metal() != c.metal():
            print("  %-46s baseline %s -> cheapest %s" % (item, b.metal(), c.metal()))


def selftest():
    """The batch picker on parts of fabrication.md (nothing is written)."""
    cases = [
        ("shaft @ 2x", Part("create:shaft", {"create:andesite_alloy": 1}), F(2), (1, 8)),
        ("shaft @ 2.5x", Part("create:shaft", {"create:andesite_alloy": 1}), F(5, 2), (1, 10)),
        ("rail @ 1.5x", Part("minecraft:rail", {"minecraft:iron_ingot": 6}, nonmetal={"minecraft:stick": F(1, 16)}), F(3, 2), None),
        ("iron bars @ 1.5x", Part("minecraft:iron_bars", {"minecraft:iron_ingot": 1}), F(3, 2), None),
        ("chain @ 2x", Part("minecraft:chain", {"minecraft:iron_nugget": 8}), F(2), None),
    ]
    for label, part, target, expect in cases:
        k, n, ratio = pick_batch(part, target)
        print("%-18s batch %d -> %d parts, ratio %.3f (target %s)" % (label, k, n, float(ratio), target))
        assert ratio <= target and ratio >= target * WINDOW, label
        if expect:
            assert (k, n) == expect, (label, k, n)
        js = recipe_json(STAMPING, part, k, n)
        assert js["results"][0]["id"] == part.out
    print("selftest ok")


def main():
    ap = argparse.ArgumentParser()
    ap.add_argument("--yields", action="store_true", help="print the part / yield table")
    ap.add_argument("--selftest", action="store_true", help="run the batch picker on sample parts and exit")
    args = ap.parse_args()
    if args.selftest:
        selftest()
        return 0
    wanted, changed = write_all()
    errors = []
    rows = check_ratios(errors)
    checked = check_loops(errors)
    check_ore_inputs(errors)
    print("Fabrication recipes: %d written (%s), %d parts costed, %d recyclers checked for loops, %d Fabrication routes checked against the 2.5x cap."
          % (len(wanted), ", ".join("%s %d" % (m.dir, len(m.parts)) for m in MACHINES), len(pc.all_parts()), checked, len(rows)))
    if args.yields:
        print_yields(rows)
    if errors:
        print("\n%d violation(s):" % len(errors))
        for e in errors:
            print("  " + e)
        return 1
    print("OK: no loops, no ratio above 2.5, ore line clean." + ("  (recipes changed: rerun gen_salvage_recipes.py, then this script)" if changed else ""))
    return 0


if __name__ == "__main__":
    sys.exit(main())

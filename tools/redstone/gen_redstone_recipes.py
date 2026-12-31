#!/usr/bin/env python3
"""Redstone Synthesis recipes (stage R0c). Spec: guide/systems/redstone.md.

Writes every recipe of the line (steps 1 and 3-22), the ladder cash-outs and the byproduct recipes into
`recipe/<type>/redstone/` (byproducts in `recipe/<type>/redstone/byproduct/`), then checks the ladder and exits 1 on any
violation:
  (a) no recipe on the line outputs more grit-equivalents (ge) than it consumes (expected values for chances);
  (b) each cash-out gives exactly its ladder value of redstone per ge;
  (c) nothing gives more than 2.5 redstone per ge;
  (d) no loops: no recipe turns a line item into an earlier one (Spent Quicksilver is the one wearing catalyst);
  (e) no recipe of the line outputs a metal, and no Quicksilver goes into any other recipe;
  (f) the whole datapack (`recipe/**`) is scanned: any other recipe that consumes or outputs a line item and is not
      known here fails (the sifting recipes of gen_sifter_recipes.py and `recipe/*/redstone_decor/` are allowed).
`recipe/sifting/` belongs to tools/workshop/gen_sifter_recipes.py (step 2 lives there).
Owned: `recipe/<type>/redstone/` for every type below except crafting, where only `crafting/redstone/byproduct/` is
owned (machine and gadget crafting recipes of other stages live in `crafting/redstone/`).
"""
import json
import shutil
import sys
from pathlib import Path

ROOT = Path(__file__).resolve().parent.parent.parent
RECIPES = ROOT / "src/main/resources/data/createevenmorerecipes/recipe"
MOD = "createevenmorerecipes"
EPS = 1e-9


def fail(message):
    print("FAIL: " + message)
    sys.exit(1)


# ---- JSON helpers -----------------------------------------------------------------------------------------------

def m(name):
    return name if ":" in name else "%s:%s" % (MOD, name)


def I(name, n=1):
    return [{"item": m(name)} for _ in range(n)]


def F(name, amount):
    return [{"type": "neoforge:single", "fluid": m(name), "amount": amount}]


def R(name, count=None, chance=None, amount=None):
    out = {"id": m(name)}
    if amount is not None:
        out["amount"] = amount
    if count is not None:
        out["count"] = count
    if chance is not None:
        out["chance"] = chance
    return out


# ---- The recipes ------------------------------------------------------------------------------------------------
# (type dir, file name, json, ladder cash-out id or None, "source" flag for step 1)

RECIPE_LIST = []


def add(type_dir, name, data, ladder=None, source=False, sub=""):
    RECIPE_LIST.append(dict(dir=type_dir, name=name, data=data, ladder=ladder, source=source, sub=sub))


def typed(ty, **fields):
    return dict(type=ty, **fields)


# 1. Jaw Crusher (Granite and Red Sandstone already have recipes)
add("jaw_crushing", "crimsite", typed(MOD + ":jaw_crushing", ingredients=[{"item": "create:crimsite"}],
    results=[R("red_rock_grit"), R("red_rock_grit", chance=0.25)], processing_time=200), source=True)
add("jaw_crushing", "netherrack", typed(MOD + ":jaw_crushing", ingredients=[{"item": "minecraft:netherrack"}],
    results=[R("red_rock_grit", chance=0.5)], processing_time=200), source=True)
add("jaw_crushing", "red_sand", typed(MOD + ":jaw_crushing", ingredients=[{"item": "minecraft:red_sand"}],
    results=[R("red_rock_grit", chance=0.5)], processing_time=200), source=True)
# 2. Sifter: tools/workshop/gen_sifter_recipes.py

# 3-6. Frontier
add("kiln_firing", "vermilion_powder", typed(MOD + ":kiln_firing", ingredients=I("cinnabar_flakes"),
    results=[R("vermilion_powder")], processing_time=100))
add("splashing", "washed_vermilion", typed("create:splashing", ingredients=I("vermilion_powder"),
    results=[R("washed_vermilion")]))
add("drying", "vermilion_cake", typed(MOD + ":drying", ingredients=I("washed_vermilion"),
    results=[R("vermilion_cake")]))
add("milling", "fine_vermilion", typed("create:milling", ingredients=I("vermilion_cake"), processing_time=100,
    results=[R("fine_vermilion")]))

# 7-9. Thermal
add("mixing", "cinnabar_slurry", typed("create:mixing", ingredients=I("fine_vermilion", 4) + F("distilled_water", 1000),
    results=[R("cinnabar_slurry", amount=1000)], heat_requirement="heated"))
add("centrifuging", "cinnabar_concentrate", typed(MOD + ":centrifuging", processing_time=300,
    ingredients=F("cinnabar_slurry", 1000),
    results=[R("cinnabar_concentrate", count=4), R("red_silt", chance=0.25), R("minecraft:water", amount=250)]))
add("flotation", "purified_cinnabar", typed(MOD + ":flotation", processing_time=200,
    ingredients=I("cinnabar_concentrate", 4) + F("frothing_agent", 250),
    results=[R("purified_cinnabar", count=4), R("minecraft:water", amount=100)]))

# 10-11. Foundry
add("retorting", "quicksilver", typed(MOD + ":retorting", ingredients=I("purified_cinnabar", 5),
    results=[R("quicksilver", amount=1000), R("sulfur", count=1)], processing_time=200, min_temperature=800))
add("quicksilver_refining", "refined_quicksilver", typed(MOD + ":quicksilver_refining",
    ingredients=F("quicksilver", 1000), results=[R("refined_quicksilver", amount=1000)],
    processing_time=200, heat_requirement="heated"))
add("quicksilver_refining", "spent_quicksilver", typed(MOD + ":quicksilver_refining",
    ingredients=F("spent_quicksilver", 1000), results=[R("refined_quicksilver", amount=900)],
    processing_time=300, heat_requirement="heated"))

# 12-15. Industry
add("amalgamating", "signal_amalgam", typed(MOD + ":amalgamating",
    ingredients=I("minecraft:glowstone_dust", 2) + I("sulfur") + F("refined_quicksilver", 1000),
    results=[R("signal_amalgam", count=5)], processing_time=160))
add("mixing", "molten_amalgam", typed("create:mixing", ingredients=I("signal_amalgam", 4),
    results=[R("molten_amalgam", amount=1000)], heat_requirement="superheated"))
add("distilling", "molten_amalgam", typed(MOD + ":distilling", heat_requirement="superheated", processing_time=200,
    ingredients=F("molten_amalgam", 1000),
    results=[R("charge_distillate", amount=1000), R("red_vapor", amount=250)], levels=[5, 8]))
add("chilling", "redstone_seed_crystal", typed(MOD + ":chilling",
    ingredients=I("minecraft:quartz") + F("charge_distillate", 250),
    results=[R("redstone_seed_crystal")], processing_time=200))

# 16-22. Kinetic
add("autoclaving", "raw_redstone_crystal", typed(MOD + ":autoclaving", processing_time=300,
    ingredients=I("redstone_seed_crystal") + F("charge_distillate", 250),
    results=[R("raw_redstone_crystal", count=2)]))
add("cutting", "faceted_redstone_lattice", typed("create:cutting", ingredients=I("raw_redstone_crystal"),
    processing_time=100, results=[R("faceted_redstone_lattice")]))
add("charge_infusing", "charged_redstone_lattice", typed(MOD + ":charge_infusing",
    ingredients=I("faceted_redstone_lattice"), results=[R("charged_redstone_lattice")],
    processing_time=200, min_speed=128))
add("charging", "supercharged_redstone_lattice", typed(MOD + ":charging", charge=400,
    ingredients=I("charged_redstone_lattice"), results=[R("supercharged_redstone_lattice", count=1)]))
add("stabilizing", "stabilized_redstone_lattice", typed(MOD + ":stabilizing",
    ingredients=I("supercharged_redstone_lattice") + F("refined_quicksilver", 100) + F("coolant", 100),
    results=[R("stabilized_redstone_lattice"), R("spent_quicksilver", amount=100)], processing_time=200))
add("crushing", "redstone_lattice_shard", typed("create:crushing", ingredients=I("stabilized_redstone_lattice"),
    processing_time=150, results=[R("redstone_lattice_shard", count=2), R("redstone_lattice_shard", chance=0.5)]))
add("milling", "redstone_from_shard", typed("create:milling", ingredients=I("redstone_lattice_shard"),
    processing_time=50, results=[R("minecraft:redstone", count=1)]), ladder="L11")

# Ladder cash-outs L1-L10 (L11 is step 22). (id, ladder, input item or (fluid, mB), n, redstone)
CASH_ITEMS = [("L1", "vermilion_powder", 5, 1), ("L2", "fine_vermilion", 10, 3), ("L3", "cinnabar_concentrate", 20, 9),
              ("L4", "purified_cinnabar", 5, 3), ("L7", "signal_amalgam", 4, 5), ("L8", "redstone_seed_crystal", 2, 3),
              ("L9", "charged_redstone_lattice", 5, 9), ("L10", "supercharged_redstone_lattice", 10, 21)]
for lid, item, n, out in CASH_ITEMS:
    add("compacting", "cash_out_%s_%s" % (lid.lower(), item), typed("create:compacting", ingredients=I(item, n),
        results=[R("minecraft:redstone", count=out)]), ladder=lid)
for lid, fluid, out in [("L5", "quicksilver", 4), ("L6", "refined_quicksilver", 5)]:
    add("mixing", "cash_out_%s_%s" % (lid.lower(), fluid), typed("create:mixing", ingredients=F(fluid, 1000),
        results=[R("minecraft:redstone", count=out)]), ladder=lid)

LADDER = {"L1": 0.2, "L2": 0.3, "L3": 0.45, "L4": 0.6, "L5": 0.8, "L6": 1.0, "L7": 1.25, "L8": 1.5, "L9": 1.8,
          "L10": 2.1, "L11": 2.5}
MAX_PER_GE = 2.5

# Byproducts
add("mixing", "gunpowder", typed("create:mixing",
    ingredients=I("sulfur") + I("minecraft:charcoal") + I("minecraft:bone_meal"),
    results=[R("minecraft:gunpowder", count=2)]), sub="byproduct")
add("crafting", "red_dye", {"type": "minecraft:crafting_shapeless", "category": "misc",
    "ingredients": I("vermilion_powder"), "result": R("minecraft:red_dye", count=2)}, sub="byproduct")
add("kiln_firing", "red_silt_brick", typed(MOD + ":kiln_firing", ingredients=I("red_silt"),
    results=[R("red_silt_brick")], processing_time=100), sub="byproduct")
add("splashing", "red_silt_clay", typed("create:splashing", ingredients=I("red_silt"),
    results=[R("minecraft:clay_ball", chance=0.5)]), sub="byproduct")
# Red Vapor is a fuel through a fluid tag and BurnerFluidFuel.register (R0a / R0d), not a recipe.

# R14 Quartz tie-in: a cheaper Electron Tube, a mercury-vapour tube (no Rose Quartz). The Rose lattice growth route is
# tools/quartz/gen_quartz_recipes.py's (allowed in scan_datapack).
add("filling", "electron_tube", typed("create:filling",
    ingredients=[{"tag": "c:plates/iron"}] + F("refined_quicksilver", 100), results=[R("create:electron_tube")]))

# Fluid Expansion Acid Etching tie-in: advance washed vermilion straight to purified cinnabar with HCl.
add("acid_etching", "cinnabar_acid_etch", typed(MOD + ":acid_etching",
    ingredients=I("washed_vermilion") + [{"type": "neoforge:single", "fluid": MOD + ":hydrochloric_acid", "amount": 100}],
    results=[R("purified_cinnabar")], processing_time=80))


# ---- Item / ge tables -------------------------------------------------------------------------------------------

LINE_ORDER = ["red_rock_grit", "cinnabar_flakes", "vermilion_powder", "washed_vermilion", "vermilion_cake",
              "fine_vermilion", "cinnabar_slurry", "cinnabar_concentrate", "purified_cinnabar", "quicksilver",
              "refined_quicksilver", "signal_amalgam", "molten_amalgam", "charge_distillate",
              "redstone_seed_crystal", "raw_redstone_crystal", "faceted_redstone_lattice", "charged_redstone_lattice",
              "supercharged_redstone_lattice", "stabilized_redstone_lattice", "redstone_lattice_shard"]
STAGE = {m(n): i for i, n in enumerate(LINE_ORDER)}
STAGE[m("spent_quicksilver")] = STAGE[m("refined_quicksilver")]
SOLID_GE = {m(n): 1.0 for n in LINE_ORDER[:20] if n not in ("cinnabar_slurry", "quicksilver", "refined_quicksilver",
                                                          "molten_amalgam", "charge_distillate")}
SOLID_GE[m("redstone_lattice_shard")] = 0.4
FLUID_GE = {m(n): 5.0 for n in ("quicksilver", "refined_quicksilver", "spent_quicksilver")}  # per 1000 mB
FLUID_GE.update({m(n): 4.0 for n in ("cinnabar_slurry", "molten_amalgam", "charge_distillate")})
GE = dict(SOLID_GE)
GE.update(FLUID_GE)
QUICKSILVERS = {m(n) for n in ("quicksilver", "refined_quicksilver", "spent_quicksilver")}
# Everything the datapack scan watches (line items and fluids, the wearing Spent Quicksilver).
WATCH = set(GE) | QUICKSILVERS
REDSTONE = "minecraft:redstone"
# Allowed Spent Quicksilver "loop": the Stabilizing Bath wears Refined into Spent, the Still gives 900 back per 1000.
CATALYST = m("spent_quicksilver")

METAL_WORDS = {"iron", "copper", "gold", "zinc", "brass", "bronze", "steel", "silver", "lead", "tin", "nickel",
               "aluminum", "aluminium", "osmium", "uranium", "blazesteel", "galvanized", "netherite", "cast_iron",
               "andesite_alloy", "quicksilver", "mercury"}
METAL_FORMS = ("ingot", "nugget", "raw_", "crushed", "dust", "concentrate", "crystal", "slurry", "scrap", "ore")


def is_metal(item_id):
    path = item_id.split(":", 1)[1]
    if item_id.startswith("#") or path in {n for n in LINE_ORDER}:
        return False
    if path.endswith("_ingot") or path.endswith("_nugget"):
        return True
    return any(w in path for w in METAL_WORDS) and any(f in path for f in METAL_FORMS)


# ---- Parsing ----------------------------------------------------------------------------------------------------

def ingredient_ge(data):
    """(ge in, redstone in, line inputs {id: amount}) of a recipe; non-line inputs are ignored."""
    total = 0.0
    seen = {}
    for ing in data.get("ingredients", []):
        if ing.get("type") == "neoforge:single":
            key, amount = ing["fluid"], ing["amount"] / 1000.0
        elif "item" in ing:
            key, amount = ing["item"], 1.0
        else:
            continue
        if key in GE:
            total += GE[key] * amount
            seen[key] = seen.get(key, 0) + amount
    return total, seen


def result_list(data):
    res = data.get("results")
    if res is None:
        res = [data["result"]] if "result" in data else []
    return res


def output_ge(data):
    """(ge out, expected redstone out, {line id: expected amount}, all output ids)."""
    total, red, seen, ids = 0.0, 0.0, {}, []
    for r in result_list(data):
        key = r["id"]
        ids.append(key)
        chance = r.get("chance", 1.0)
        if "amount" in r:
            amount = r["amount"] / 1000.0 * chance
        else:
            amount = r.get("count", 1) * chance
        if key in GE:
            total += GE[key] * amount
            seen[key] = seen.get(key, 0) + amount
        if key == REDSTONE:
            red += amount
    return total, red, seen, ids


def check_recipe(label, data, ladder, source):
    ge_in, in_ids = ingredient_ge(data)
    ge_out, red, out_line, ids = output_ge(data)
    if source:
        if ge_in > EPS:
            fail("%s: a source recipe consumes line items" % label)
    elif ge_out > ge_in + EPS:
        fail("%s outputs %.4f ge but consumes %.4f ge" % (label, ge_out, ge_in))
    if red > EPS:
        if ge_in <= EPS:
            fail("%s outputs redstone without consuming any line item" % label)
        per = red / ge_in
        if per > MAX_PER_GE + EPS:
            fail("%s gives %.4f redstone per ge (max %.1f)" % (label, per, MAX_PER_GE))
        if ladder is None:
            fail("%s outputs redstone but is not a ladder cash-out" % label)
    if ladder is not None:
        if red <= EPS:
            fail("%s is cash-out %s but outputs no redstone" % (label, ladder))
        per = red / ge_in
        if abs(per - LADDER[ladder]) > 1e-6:
            fail("%s is cash-out %s: gives %.4f redstone per ge, ladder says %.4f" % (label, ladder, per, LADDER[ladder]))
        if ladder == "L11" and len(in_ids) != 1:
            fail("%s: the last cash-out takes exactly the shard" % label)
    # no loops: no output at an earlier stage than any input (Spent Quicksilver is the wearing catalyst)
    if in_ids and out_line:
        top = max(STAGE[k] for k in in_ids)
        for k in out_line:
            if k == CATALYST:
                continue
            if STAGE[k] < top:
                fail("%s turns a later line item into an earlier one (%s)" % (label, k))
    # no metal, nothing takes Quicksilver into a non-line recipe is checked by the datapack scan
    for i in ids:
        if is_metal(i):
            fail("%s outputs a metal-like item: %s" % (label, i))
    if data["type"] == "minecraft:crafting_shapeless" and any(i in QUICKSILVERS for i in in_ids):
        fail("%s: Quicksilver in a crafting recipe" % label)


# ---- Write ------------------------------------------------------------------------------------------------------

def out_dir(r):
    base = RECIPES / r["dir"] / "redstone"
    return base / r["sub"] if r["sub"] else base


def write_all():
    names = set()
    for r in RECIPE_LIST:
        key = (r["dir"], r["sub"], r["name"])
        if key in names:
            fail("duplicate recipe %s" % (key,))
        names.add(key)
    # clear the owned directories
    for d in {r["dir"] for r in RECIPE_LIST}:
        target = RECIPES / d / "redstone"
        if d == "crafting":
            target = target / "byproduct"
        if target.exists():
            shutil.rmtree(target)
    for r in RECIPE_LIST:
        path = out_dir(r)
        path.mkdir(parents=True, exist_ok=True)
        (path / (r["name"] + ".json")).write_text(json.dumps(r["data"], indent=2) + "\n")


# ---- Datapack scan ----------------------------------------------------------------------------------------------

def refs(node, out):
    if isinstance(node, dict):
        for key in ("item", "id", "fluid"):
            value = node.get(key)
            if isinstance(value, str):
                out.add(value)
        for value in node.values():
            refs(value, out)
    elif isinstance(node, list):
        for value in node:
            refs(value, out)


def scan_datapack(own):
    """Every recipe outside the generated ones that mentions a line item or fluid must be known."""
    checked = 0
    for path in sorted(RECIPES.glob("**/*.json")):
        rel = path.relative_to(RECIPES)
        if path in own:
            continue
        data = json.loads(path.read_text())
        if not isinstance(data, dict):
            continue
        checked += 1
        ids = set()
        refs(data, ids)
        hit = ids & WATCH
        if not hit:
            continue
        parts = rel.parts
        label = str(rel)
        if parts[0] == "sifting" and parts[1].startswith("red_rock_grit_"):
            # step 2, from gen_sifter_recipes.py: held to the same ladder checks
            check_recipe(label, data, None, False)
            continue
        if len(parts) > 2 and parts[1] == "redstone_decor":
            # storage blocks: 9 purified_cinnabar / sulfur <-> 1 block is ge-neutral; no other line item comes out
            _, red, out_line, ids_out = output_ge(data)
            if red > EPS:
                fail("%s (decor) outputs redstone" % label)
            blocks = {m("purified_cinnabar"): m("cinnabar_block"), m("sulfur"): m("sulfur_block")}
            for k in out_line:
                if k not in blocks or data.get("ingredients") and \
                        [i.get("item") for i in data["ingredients"]] != [blocks[k]]:
                    fail("%s (decor) outputs line item %s other than 9 of it from its storage block" % (label, k))
            continue
        if parts[:3] == ("crafting", "redstone", "decor"):
            # R10 decor (bricks, sulfur-free blocks, Charged Redstone Lamps): consumes a line item, but must not
            # output redstone or any line item (nothing here ever gives a line item back).
            _, red, out_line, ids_out = output_ge(data)
            if red > EPS or out_line or any(is_metal(i) for i in ids_out):
                fail("%s (decor) outputs redstone, a line item or a metal" % label)
            continue
        if parts[:2] == ("crystal_growing", "quartz") and parts[2] == "flawless_rose_quartz_from_lattice.json":
            # R14 Quartz tie-in: a Charged Lattice is used up growing Rose; no redstone or line item comes back
            _, red, out_line, ids_out = output_ge(data)
            if red > EPS or out_line or any(is_metal(i) for i in ids_out):
                fail("%s (quartz tie-in) outputs redstone, a line item or a metal" % label)
            continue
        if parts[:2] in (("crafting", "maintenance"), ("crafting", "booster")):
            # Maintenance (Overclock Governor, Overdrive Charge, ...) and Booster Fluids (Cryo Governor): uses up a Charged
            # Lattice; no redstone or line item comes back
            _, red, out_line, ids_out = output_ge(data)
            if red > EPS or out_line or any(is_metal(i) for i in ids_out):
                fail("%s (maintenance) outputs redstone, a line item or a metal" % label)
            continue
        if parts[:3] == ("crafting", "redstone", "gadget"):
            # R9 gadgets: consume line items into a non-line, non-redstone block
            _, red, out_line, ids_out = output_ge(data)
            if red > EPS or out_line:
                fail("%s (gadget) outputs redstone or a line item" % label)
            continue
        fail("%s is not known to the redstone generator but uses line ids: %s. Add it to the allow-list "
             "in tools/redstone/gen_redstone_recipes.py after checking the ladder" % (label, ", ".join(sorted(hit))))
    return checked


def main():
    if set(LADDER) != {"L%d" % i for i in range(1, 12)}:
        fail("ladder table incomplete")
    seen = set()
    for r in RECIPE_LIST:
        check_recipe("%s/redstone/%s%s" % (r["dir"], r["sub"] + "/" if r["sub"] else "", r["name"]),
                     r["data"], r["ladder"], r["source"])
        if r["ladder"]:
            seen.add(r["ladder"])
    if seen != set(LADDER):
        fail("missing cash-outs: %s" % sorted(set(LADDER) - seen))
    write_all()
    own = {out_dir(r) / (r["name"] + ".json") for r in RECIPE_LIST}
    checked = scan_datapack(own)
    counts = {}
    for r in RECIPE_LIST:
        counts[r["dir"]] = counts.get(r["dir"], 0) + 1
    print("Wrote %d redstone recipes; scanned %d other datapack recipes (checks passed)." % (len(RECIPE_LIST), checked))
    for k in sorted(counts):
        print("  %-22s %d" % (k, counts[k]))


if __name__ == "__main__":
    main()

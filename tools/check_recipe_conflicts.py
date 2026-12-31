#!/usr/bin/env python3
"""Finds recipes that fight over the same inputs: the same things put into one machine (or grid) that make two different results.

Usage (repo root, standard library only):  python3 tools/check_recipe_conflicts.py [--only s] [--changed] [--no-warn]

Why: a machine (Millstone, Crushing Wheel, Fan, furnace, crafting grid, ...) takes the FIRST recipe that matches what is inside it, and
which one is first depends on the recipe id and on other mods, so the player cannot choose. Two recipes with the same type, the same
single input and different results are a bug: one of them is silently unreachable or comes out at random. (The case that started this
check: our Wood Ash recipe and Create's own `create:milling/charcoal` (Black Dye) both milled Charcoal.)

What is compared: every recipe of ours against ours, Create's, vanilla's and TaCZ's (read from their jars in the Gradle cache; two
recipes of others are never reported). Tags are expanded to their items (ours, Create's, Minecraft's, NeoForge's `c:`, TaCZ's).
  - one item input: same `type`, same extra requirements (heat_requirement, machine, ... : every field except results, times,
    experience, category, group) and an overlapping input;
  - crafting table and Mechanical Crafter (shaped, shapeless): one grid can be laid out that matches both recipes;
  - several inputs or a fluid: same type and requirements and exactly the same inputs (amounts aside).
A crafting clash is fixed with a signature item: a line in tools/recipe_variants.py (or in the recipe's own generator or table).

Types that are one-to-many on purpose (stonecutting, smithing, crafting_special_*, sequenced_assembly).
Machines with a FILTER slot (FILTER_TYPES below: Create's Saw, the Trip Hammer, Lathe, Glassworks, Extruder, Stamping Press, Hobber, Die
Caster, Sand Caster, Loom, Butcher's Block and the Bits & Bobs machines) pick the recipe by its FIRST result, so there several recipes per input are by
design; they only clash when two recipes make the same first result (the filter cannot tell them apart). A new machine with a
`FilteringBehaviour.forRecipes()` slot goes into FILTER_TYPES.

Errors:
  recipe-conflict       two recipes that take the same inputs, different results
  recipe-conflict-jar   a jar (Create, Minecraft, NeoForge, TaCZ) was not found, so its recipes were not compared
Warnings:
  recipe-conflict-dup   two recipes, same type and inputs, the SAME results (one is redundant; only the time / experience differs)

A deliberate overlap goes in tools/check_allow.json under "recipe-conflict": ["<type>|<input>", ...] (globs; the key is the type, `|`, then
the item or `#tag`). Prefer moving one recipe to another machine, as Wood Ash did (Millstone -> Crushing Wheel).

Not seen: a machine recipe whose inputs are a superset of another's; several inputs that only overlap through a tag; custom
ingredient types (compound, components, ...); recipes with `neoforge:conditions` (skipped); other mods' recipes; a filter-slot
machine missing from FILTER_TYPES (Industry IV ones are read from Industry4Kind.java, the rest is hand-maintained: a missing one
shows as a false error); machines that choose a recipe some other way.
"""

import json
import re
import sys
import zipfile
from pathlib import Path

from _check_common import DATA, cli

NAME = "check_recipe_conflicts"
PREFIXES = ("recipe-conflict",)

CRAFTING_TYPES = {"minecraft:crafting_shaped", "minecraft:crafting_shapeless", "create:mechanical_crafting"}
SKIP_TYPES = {"minecraft:stonecutting", "minecraft:smithing_transform", "minecraft:smithing_trim",
              "create:sequenced_assembly", "create:item_application", "create:deploying"}
SKIP_TYPE_PREFIXES = ("minecraft:crafting_special_", "minecraft:crafting_decorated_pot")
# Fields that do not say WHEN a recipe applies (what it makes and how long it takes), so they are left out of the machine key.
NOT_REQUIREMENTS = {"result", "results", "processing_time", "processingTime", "experience", "category", "group", "cookingtime",
                    "cooking_time", "show_notification", "neoforge:conditions", "ingredient", "ingredients", "key", "pattern"}
# Recipe types whose machine has a filter slot that selects the recipe by its first result (so one input may have many recipes).
FILTER_TYPES = {
    "create:cutting",  # Mechanical Saw (SawBlockEntity.getRecipes: outputMatchesFilter)
    "create:mixing", "create:compacting",  # Basin filter (BasinRecipe.match)
    "createevenmorerecipes:grand_multiblock",  # a Recipe Card or Fluid Marker on the controller picks the product
    "createevenmorerecipes:hammering",  # Trip Hammer
    "createevenmorerecipes:turning",  # Lathe
    "createevenmorerecipes:glassblowing",  # Glassworks
    "createevenmorerecipes:extruding", "createevenmorerecipes:stamping", "createevenmorerecipes:hobbing",
    "createevenmorerecipes:die_casting", "createevenmorerecipes:sand_casting",  # Fabrication
    "createevenmorerecipes:weaving",  # Loom
    "createevenmorerecipes:butchering",  # Butcher's Block (StationBlockEntity filter slot on top, only this station)
    # Bits & Bobs (BitsMachineBlockEntity)
    "createevenmorerecipes:wire_forming", "createevenmorerecipes:thread_rolling", "createevenmorerecipes:ring_rolling",
    "createevenmorerecipes:punching", "createevenmorerecipes:gear_shaping", "createevenmorerecipes:cold_heading",
    "createevenmorerecipes:bearing_assembly", "createevenmorerecipes:micro_moulding",
}
GRADLE = Path.home() / ".gradle" / "caches" / "modules-2" / "files-2.1" / "com.simibubi.create"
MAX_TAG_ITEMS = 5000


INDUSTRY4_KINDS = DATA.parents[2] / "java/com/more_recipes/even_more_recipes/industry4/Industry4Kind.java"


def industry4_filter_types():
    """Recipe types of the Industry IV machines that have a product filter (the `filter` flag of their Industry4Kind line)."""
    rows = re.findall(r'\("\w+", "(\w+)",[^()]*?(?:true|false), (?:true|false), true, MapColor', INDUSTRY4_KINDS.read_text())
    return {"createevenmorerecipes:" + r for r in rows}


def find_create_jar():
    jars = sorted((p for p in GRADLE.glob("create-1.21.1/*/*/create-1.21.1-*.jar") if "sources" not in p.name),
                  key=lambda p: p.stat().st_mtime, reverse=True)
    return jars[0] if jars else None


def other_jars():
    """[(what, jar or None)] of the other recipe sources a player has: Minecraft, NeoForge (the `c:` tags) and TaCZ."""
    home = Path.home() / ".gradle" / "caches"
    out = []
    for what, pattern in (("Minecraft", "neoformruntime/artifacts/minecraft_1.21.1_client.jar"),
                          ("NeoForge", "modules-2/files-2.1/net.neoforged/neoforge/21.*/*/neoforge-*-universal.jar"),
                          ("TaCZ", "modules-2/files-2.1/curse.maven/*timeless*/*/*/*.jar")):
        jars = sorted((p for p in home.glob(pattern) if "sources" not in p.name), key=lambda p: p.stat().st_mtime, reverse=True)
        out.append((what, jars[0] if jars else None))
    return out


def load_jar(jar):
    """({recipe id: data}, {item tag id: json}) of a jar."""
    recipes, tags = {}, {}
    with zipfile.ZipFile(jar) as z:
        for name in z.namelist():
            parts = name.split("/", 2)
            if len(parts) < 3 or parts[0] != "data" or not name.endswith(".json"):
                continue
            ns, rest = parts[1], parts[2][:-5]
            for prefix, into in (("recipe/", recipes), ("tags/item/", tags)):
                if rest.startswith(prefix):
                    try:
                        into["%s:%s" % (ns, rest[len(prefix):])] = json.loads(z.read(name))
                    except ValueError:
                        pass
    return recipes, tags


def own_tags():
    """{tag id: json} of every item tag in our data (namespaces createevenmorerecipes, c, minecraft, create, ...)."""
    out = {}
    data_root = DATA.parent
    for ns in data_root.iterdir():
        base = ns / "tags" / "item"
        if not base.is_dir():
            continue
        for p in base.rglob("*.json"):
            try:
                out["%s:%s" % (ns.name, p.relative_to(base).with_suffix("").as_posix())] = json.loads(p.read_text())
            except ValueError:
                pass
    return out


class TagIndex:
    """Expands a tag id to the item ids it holds, merging our files with Create's (a tag can be spread over both)."""

    def __init__(self, *sources):
        self.merged = {}
        for src in sources:
            for tid, data in src.items():
                self.merged.setdefault(tid, []).extend(data.get("values", []) if isinstance(data, dict) else [])
        self.cache = {}

    def items(self, tid, seen=()):
        if tid in self.cache:
            return self.cache[tid]
        if tid not in self.merged or tid in seen:
            return None  # unknown: the caller keeps the tag itself as the input
        out = set()
        for v in self.merged[tid]:
            v = v.get("id") if isinstance(v, dict) else v
            if not isinstance(v, str):
                continue
            if v.startswith("#"):
                sub = self.items(v[1:], seen + (tid,))
                if sub is None:
                    out.add(v)  # a tag we cannot expand stays as a token
                else:
                    out |= sub
            else:
                out.add(v)
        self.cache[tid] = out
        return out


def ingredient_tokens(ing, tags):
    """The set of things one input slot accepts (item ids, `#tag` for a tag that cannot be expanded, `fluid:id`), or None."""
    if isinstance(ing, list):
        parts = [ingredient_tokens(i, tags) for i in ing]
        return None if not parts or any(p is None for p in parts) else frozenset().union(*parts)
    if not isinstance(ing, dict):
        return None
    if "fluid" in ing:
        return frozenset({"fluid:" + str(ing["fluid"])})
    if "fluid_tag" in ing or str(ing.get("type", "")).startswith("neoforge:") and "tag" in ing and "amount" in ing:
        return frozenset({"fluid:#" + str(ing.get("fluid_tag", ing.get("tag")))})
    if "type" in ing:
        return None  # custom ingredient types (compound, components, ...) are not compared
    if isinstance(ing.get("item"), str):
        return frozenset({ing["item"]})
    if isinstance(ing.get("tag"), str):
        return frozenset(tags.items(ing["tag"]) or {"#" + ing["tag"]})
    return None


def single_input(recipe):
    """The ingredient of a recipe with exactly one item input, else None."""
    ing = recipe.get("ingredient")
    if ing is None:
        lst = recipe.get("ingredients")
        if not isinstance(lst, list) or len(lst) != 1:
            return None
        ing = lst[0]
    if isinstance(ing, dict) and ("fluid" in ing or "fluid_tag" in ing or "amount" in ing):
        return None
    return ing


def result_key(recipe):
    """Canonical (sorted) text of what a recipe makes: ids and amounts, not the chance."""
    res = recipe.get("results", recipe.get("result"))
    if res is None:
        return ""
    if not isinstance(res, list):
        res = [res]
    out = []
    for r in res:
        if isinstance(r, dict):
            out.append("%s x%s" % (r.get("id") or r.get("item") or r.get("fluid") or "?", r.get("count", r.get("amount", 1))))
        else:
            out.append(str(r))
    return " + ".join(sorted(out))


def first_result(recipe):
    res = recipe.get("results", recipe.get("result"))
    if isinstance(res, list):
        res = res[0] if res else None
    return (res.get("id") or res.get("item") or res.get("fluid")) if isinstance(res, dict) else res


def machine_key(recipe):
    """The type plus every field that limits when the recipe applies (heat, machine, ...); for a filter machine also the first result."""
    extras = {k: v for k, v in recipe.items() if k not in NOT_REQUIREMENTS}
    if recipe.get("type") in FILTER_TYPES:
        extras["_first_result"] = first_result(recipe)
    return json.dumps(extras, sort_keys=True)


def usable(data):
    if not isinstance(data, dict) or "neoforge:conditions" in data:
        return False
    rtype = data.get("type", "")
    return not (rtype in SKIP_TYPES or rtype.startswith(SKIP_TYPE_PREFIXES))


def collect(recipes, tags, label_is_own):
    """[(rkey, input token, label, results, is_own)] for every recipe with a single plain item input."""
    out = []
    for label, data in recipes:
        if not usable(data) or data.get("type") in CRAFTING_TYPES:
            continue
        ing = single_input(data)
        tokens = ingredient_tokens(ing, tags) if ing is not None else None
        if tokens is None or len(tokens) > MAX_TAG_ITEMS:
            continue
        rkey = machine_key(data)
        for tok in tokens:
            out.append((rkey, tok, label, result_key(data), label_is_own))
    return out


def grid_of(data, tags):
    """A crafting recipe as ('shaped', rows of token sets or None) / ('shapeless', [token sets]), or None."""
    if "pattern" in data:
        keys = {k: ingredient_tokens(v, tags) for k, v in data.get("key", {}).items()}
        rows = [list(r) for r in data["pattern"]]
        if any(c != " " and keys.get(c) is None for r in rows for c in r):
            return None
        while rows and all(c == " " for c in rows[0]):
            rows.pop(0)
        while rows and all(c == " " for c in rows[-1]):
            rows.pop()
        used = [i for r in rows for i, c in enumerate(r) if c != " "]
        if not used:
            return None
        return ("shaped", tuple(tuple(keys.get(c) for c in r[min(used):max(used) + 1]) for r in rows))
    slots = [ingredient_tokens(i, tags) for i in data.get("ingredients", [])]
    return None if not slots or any(x is None for x in slots) else ("shapeless", tuple(slots))


def perfect_match(a, b):
    """True when the slots of `a` and `b` can be paired off so that every pair accepts a common item."""
    owner = {}

    def place(i, seen):
        for j, other in enumerate(b):
            if j not in seen and a[i] & other:
                seen.add(j)
                if j not in owner or place(owner[j], seen):
                    owner[j] = i
                    return True
        return False

    return len(a) == len(b) and all(place(i, set()) for i in range(len(a)))


def grids_meet(a, b):
    if a[0] == "shaped" and b[0] == "shaped":
        ra, rb = a[1], b[1]
        if len(ra) != len(rb) or len(ra[0]) != len(rb[0]):
            return False

        def same(other):
            return all((x is None) == (y is None) and (x is None or x & y) for p, q in zip(ra, other) for x, y in zip(p, q))

        return same(rb) or same([r[::-1] for r in rb])
    flat = [[s for r in g[1] for s in r if s is not None] if g[0] == "shaped" else list(g[1]) for g in (a, b)]
    return perfect_match(*flat)


def crafting_clashes(recipes, tags):
    """[(rtype, [(label, results, is_own)], shared item)] for every pair of grid recipes that the same grid can match."""
    buckets = {}
    for label, data, is_own in recipes:
        if not usable(data) and data.get("type") != "minecraft:crafting_shaped":
            continue
        rtype = data.get("type")
        if rtype not in CRAFTING_TYPES or "neoforge:conditions" in data:
            continue
        grid = grid_of(data, tags)
        if grid is None:
            continue
        count = sum(1 for r in grid[1] for x in r if x is not None) if grid[0] == "shaped" else len(grid[1])
        family = "create:mechanical_crafting" if rtype == "create:mechanical_crafting" else "minecraft:crafting"
        buckets.setdefault((family, count), []).append((label, data, is_own, grid))
    for (family, _), members in buckets.items():
        for i, (label, data, is_own, grid) in enumerate(members):
            if not is_own:
                continue
            for j, (other, odata, oown, ogrid) in enumerate(members):
                if (oown and j <= i) or not grids_meet(grid, ogrid):
                    continue
                first = sorted(min((s for r in grid[1] for s in (r if grid[0] == "shaped" else [r]) if s), key=sorted))[0]
                yield family, [(label, result_key(data), is_own), (other, result_key(odata), oown)], first


def multi_clashes(recipes):
    """Processing recipes with several inputs (or a fluid) written with exactly the same inputs: {(rkey, inputs): [...]}."""
    groups = {}
    for label, data, is_own in recipes:
        if not usable(data) or data.get("type") in CRAFTING_TYPES or single_input(data) is not None:
            continue
        lst = data.get("ingredients")
        if not isinstance(lst, list) or not lst:
            continue
        inputs = tuple(sorted(json.dumps({k: v for k, v in i.items() if k != "amount"} if isinstance(i, dict) else i,
                                         sort_keys=True) for i in lst))
        groups.setdefault((machine_key(data), inputs), []).append((label, result_key(data), is_own))
    return {k: v for k, v in groups.items() if len(v) > 1 and any(m[2] for m in v)}


def run(ctx):
    FILTER_TYPES.update(industry4_filter_types())
    own = [(p, d) for p, d in ctx.recipes()]
    # Ids of our own files that replace a recipe of another source (data/<their namespace>/recipe/).
    replaced = set()
    for ns in DATA.parent.iterdir():
        base = ns / "recipe"
        replaced |= {"%s:%s" % (ns.name, p.relative_to(base).with_suffix("").as_posix()) for p in base.rglob("*.json")}
    theirs, their_tags = {}, []
    for what, jar in [("Create", find_create_jar())] + other_jars():
        if jar is None:
            ctx.error("recipe-conflict-jar", "%s's jar not found in the Gradle cache: its recipes and tags were not compared "
                      "(run ./gradlew build once)" % what)
            continue
        recipes, tags_ = load_jar(jar)
        theirs.update({k: v for k, v in recipes.items() if k not in replaced})
        their_tags.append(tags_)
    tags = TagIndex(own_tags(), *their_tags)
    every = [(l, d, True) for l, d in own] + [(l, d, False) for l, d in theirs.items()]

    groups = {}
    for rkey, tok, label, results, is_own in collect(own, tags, True) + collect(theirs.items(), tags, False):
        groups.setdefault((rkey, tok), []).append((label, results, is_own))
    found = [(json.loads(rkey), tok, members) for (rkey, tok), members in groups.items()]
    found += [({"type": family}, item, members) for family, members, item in crafting_clashes(every, tags)]
    found += [(json.loads(rkey), " + ".join(next(iter(json.loads(i).values())) if i.startswith("{") else i for i in inputs), members)
              for (rkey, inputs), members in multi_clashes(every).items()]

    seen = set()
    for machine, tok, members in found:
        by_label = {label: (results, is_own) for label, results, is_own in members}
        if len(by_label) < 2 or not any(v[1] for v in by_label.values()):
            continue  # a clash needs at least one of our recipes; Create against Create is Create's business
        rtype = machine.get("type", "?")
        key = "%s|%s" % (rtype, tok)
        names = sorted(by_label)
        sig = (rtype, tuple(names))
        if sig in seen:
            continue
        seen.add(sig)
        own_file = next(l for l in names if by_label[l][1])
        extras = {k: v for k, v in machine.items() if k not in ("type", "_first_result")}
        what = "%s%s" % (tok, "  (%s)" % ", ".join("%s=%s" % kv for kv in extras.items()) if extras else "")
        detail = "; ".join("%s -> %s" % (n if not by_label[n][1] else n.rsplit("/recipe/", 1)[-1], by_label[n][0] or "(nothing)") for n in names)
        file = own_file if own_file.startswith("src/") else None
        distinct = {v[0] for v in by_label.values()}
        if len(distinct) > 1:
            ctx.error("recipe-conflict", "%s: input %s has %d recipes with different results: %s" % (rtype, what, len(by_label), detail),
                      file=file, key=key)
        else:
            ctx.warn("recipe-conflict-dup", "%s: input %s has %d recipes with the same result (%s); one is redundant: %s" %
                     (rtype, what, len(by_label), next(iter(distinct)) or "(nothing)", ", ".join(names)), file=file, key=key)


if __name__ == "__main__":
    sys.exit(cli(NAME, run))

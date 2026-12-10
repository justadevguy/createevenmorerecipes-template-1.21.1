#!/usr/bin/env python3
"""Checks the progression gates and the no-infinite-metal rules of CLAUDE.md against the recipe and loot JSON.

Usage (repo root, standard library only):  python3 tools/check_gates.py [--only s] [--changed] [--no-warn]

The ids and patterns live in tools/gates.json (add a gated item there). Item tags are resolved through this
repo's own tag files (data/{createevenmorerecipes,c,minecraft,create}/tags/item), so a gated item reaching a recipe
through a tag is caught too; other mods' tag members are not known and are ignored.

Errors:
  gate-blazesteel   a Blazesteel Blend / Crystal consumed by anything but Bulk Fluxing (smelting, blasting, melting,
                    molten recipes included)
  gate-frontier     a base-tier Frontier recipe (not a Compressed result) with a Bronze, Cast Iron, Steel, Blazesteel,
                    Hardened Steel or Thermal Mechanism ingredient
  gate-thermal      (warning) a recipe for a Thermal-gated item (tools/gates.json) with neither a Thermal Mechanism nor another gated
                    item among its ingredients
  gate-sifting      a sifting result that is metal beyond nuggets (crushed / raw ore, dust, concentrate, crystal, ingot,
                    rough gem, gem); a sifting gravel consumed by anything but sifting
  gate-dust-tag     one of our ore-line intermediates (ore dust, concentrate, crystal, slurry, grit) in a `c:dusts/*` tag
  gate-loot         metal in a non-block loot table or loot modifier (fishing and other loot stay metal-free)

The yield cap (10x per crushed ore) and the no-loop ranks are checked where the ore recipes are generated
(tools/ore_yields.py via gen_ore_recipes.py); check_generated.py reruns that.
"""

import json
import re
import sys

from _check_common import DATA, MOD, RES, TOOLS, cli, own, rel, walk

NAME = "check_gates"
PREFIXES = ("gate-",)  # finding ids this check emits (stale-allowlist detection)
RESULT_KEYS = {"results", "result", "tag_results", "transitional_item"}


def item_tag_members(ctx, tag, seen=None):
    """Item ids ("ns:path") of an item tag, from this repo's tag files only."""
    def go():
        ns, _, path = tag.partition(":")
        f = RES / "data" / ns / "tags/item" / (path + ".json")
        data = ctx.load(f) if f.exists() else None
        members = set()
        for v in (data or {}).get("values", []):
            v = v.get("id") if isinstance(v, dict) else v
            if isinstance(v, str):
                if v.startswith("#"):
                    members |= item_tag_members(ctx, v[1:])
                else:
                    members.add(v)
        return members
    return ctx._memo(("tag", tag), go)


def ingredient_ids(ctx, data):
    """({item ids}, {tag ids}) the recipe consumes (result side and conditions excluded)."""
    items, tags = set(), set()

    def visit(node, key=None):
        if isinstance(node, dict):
            for k, v in node.items():
                if k in RESULT_KEYS or k == "neoforge:conditions":
                    continue
                if k == "item" and isinstance(v, str):
                    items.add(v)
                elif k == "items" and isinstance(v, list):
                    items.update(x for x in v if isinstance(x, str))
                elif k == "tag" and isinstance(v, str) and "amount" not in node:
                    tags.add(v)
                else:
                    visit(v, k)
        elif isinstance(node, list):
            for v in node:
                visit(v, key)
    visit(data)
    for t in tags:
        items |= item_tag_members(ctx, t)
    return items, tags


def result_ids(data):
    out = []
    for key in ("results", "result"):
        node = data.get(key)
        for r in node if isinstance(node, list) else [node]:
            if isinstance(r, dict) and isinstance(r.get("id"), str) and "amount" not in r:
                out.append(r["id"])
            elif isinstance(r, str):
                out.append(r)
    return out


def full(ident):
    return ident if ":" in ident else "%s:%s" % (MOD, ident)


def run(ctx):
    gates = json.loads((TOOLS / "gates.json").read_text())
    recipes = ctx.recipes()
    parsed = []
    for path, data in recipes:
        if isinstance(data, dict):
            items, tags = ingredient_ids(ctx, data)
            parsed.append((path, data, items, tags, result_ids(data)))

    # --- Blazesteel gate ---
    bz = {full(i) for i in gates["blazesteel"]["items"]}
    for path, data, items, tags, results in parsed:
        if data.get("type") in gates["blazesteel"]["consumed_only_by"]:
            continue
        hit = sorted((items & bz) - set(results))  # crystal growth hands its seed crystal back, net it away
        if hit:
            ctx.error("gate-blazesteel", "consumes %s in a %s recipe (only Bulk Fluxing may)" % (", ".join(hit), data.get("type")), file=path)

    # --- Pre-Bronze Frontier ---
    fr = gates["frontier"]
    bad_item = [re.compile(p) for p in fr["forbidden_item_patterns"]]
    bad_tag = [re.compile(p) for p in fr["forbidden_tag_patterns"]]
    for path, data, items, tags, results in parsed:
        if not (any(s in path for s in fr["path_contains"]) or data.get("type") in fr["types"]):
            continue
        if any(r.split(":")[-1].startswith(fr["compressed_result_prefix"]) for r in results):
            continue  # Compressed versions are Bronze-graded and Thermal-gated
        direct = {i for i in items if any(p.search(i.split(":")[-1]) for p in bad_item)}
        via_tag = {t for t in tags if any(p.search(t) for p in bad_tag)}
        if direct or via_tag:
            ctx.error("gate-frontier", "base-tier Frontier recipe contains %s" % ", ".join(sorted(direct | via_tag)), file=path)

    # --- Thermal gate ---
    th = gates["thermal"]
    gated = [re.compile(p) for p in th["gated_item_patterns"]]
    mech = full(th["mechanism"])

    def is_gated(ident):
        return ident.startswith(MOD + ":") and any(p.search(ident.split(":")[-1]) for p in gated)
    # Derived gating: an item is gated when every recipe that makes it has the mechanism or a gated input
    # (routes from a gated block inherit the gate), computed to a fixed point.
    made_by = {}
    for path, data, items, tags, results in parsed:
        for r in results:
            made_by.setdefault(r, []).append(items)
    derived = set()
    changed = True
    while changed:
        changed = False
        for item, recipes_for in made_by.items():
            if item not in derived and all(mech in ing or any(is_gated(i) or i in derived for i in ing) for ing in recipes_for):
                derived.add(item)
                changed = True
    for path, data, items, tags, results in parsed:
        targets = [r for r in results if is_gated(r)]
        if not targets or data.get("type") == "minecraft:stonecutting":
            continue
        if mech in items or any(is_gated(i) or i in derived for i in items):
            continue
        ctx.warn("gate-thermal", "makes %s with no Thermal Mechanism or gated input (review: the pattern list approximates the prose rules)"
                 % ", ".join(targets), file=path)

    # --- Sifting ---
    sf = gates["sifting"]
    bad_res = [re.compile(p) for p in sf["forbidden_result_patterns"]]
    bad_gems = [re.compile(p) for p in sf["forbidden_gem_patterns"]]
    bad_tags = set()
    for t in sf["forbidden_result_tags"]:
        bad_tags |= item_tag_members(ctx, "%s:%s" % (MOD, t))
    gravel = re.compile(sf["gravel_pattern"])
    sifting_gravels = set()
    for path, data, items, tags, results in parsed:
        if data.get("type") == sf["type"]:
            sifting_gravels |= {i for i in items if i.startswith(MOD + ":") and gravel.search(i)}
            for r in results:
                if r in bad_tags or any(p.search(r) for p in bad_res + bad_gems):
                    ctx.error("gate-sifting", "sifting gives %s (sifting may give metal NUGGETS only)" % r, file=path)
    for path, data, items, tags, results in parsed:
        if data.get("type") == sf["type"]:
            continue
        hit = sorted(items & sifting_gravels)
        if hit:
            ctx.error("gate-sifting", "%s consumes %s (sifting gravels may only be consumed by sifting)" % (data.get("type"), ", ".join(hit)), file=path)

    # --- c:dusts tags ---
    excl = [re.compile(p) for p in gates["dust_tags_exclude_patterns"]]
    dust_files = list((RES / "data/c/tags/item").glob("dusts/*.json")) + [RES / "data/c/tags/item/dusts.json"]
    for f in dust_files:
        if not f.exists():
            continue
        for v in (ctx.load(f) or {}).get("values", []):
            v = v.get("id") if isinstance(v, dict) else v
            if isinstance(v, str) and own(v) and any(p.search(own(v)) for p in excl):
                ctx.error("gate-dust-tag", "%s is in %s (our intermediates stay out of c:dusts/*)" % (v, rel(f)), file=f)

    # --- loot ---
    loot_bad = bad_res + [re.compile(r"_nugget$"), re.compile(r"(^|:)(netherite|ancient_debris)")]
    loot_files = [p for p in (DATA / "loot_table").rglob("*.json") if "blocks" not in p.relative_to(DATA / "loot_table").parts[:1]]
    loot_files += list((DATA / "loot_modifiers").glob("*.json"))
    for f in sorted(loot_files):
        data = ctx.load(f)
        for p, node in walk(data):
            if isinstance(node, str) and p and p[-1] in ("name", "item", "id") and re.fullmatch(r"[a-z0-9_.:/-]+", node):
                if node in bad_tags or any(q.search(node) for q in loot_bad):
                    ctx.error("gate-loot", "loot gives %s (non-block loot stays metal-free)" % node, file=f)


if __name__ == "__main__":
    sys.exit(cli(NAME, run))

#!/usr/bin/env python3
"""Checks every recipe JSON under data/createevenmorerecipes/recipe/ for shape and dangling references.

Usage (repo root, standard library only):  python3 tools/check_recipes.py [--only s] [--changed] [--no-warn]

Errors:
  recipe-ref     a `createevenmorerecipes:x` value that is no item, block, fluid or registered name; an own tag that has
                 no tags/{item,block,fluid}/ file
  recipe-shape   item result with `amount` (the grease bug: it made 1), fluid result without `amount` or with `count`,
                 item ingredient with `amount`, fluid ingredient without `type` / a positive `amount`, bad `chance` /
                 `count`, shaped recipe whose pattern and key disagree (undefined / unused key, ragged rows, > 3x3)
  recipe-type    no `type`, or an own recipe type that no Java file mentions
  recipe-dir     a plural `recipes/` folder (ignored by the game in 1.21.1)
Warnings:
  recipe-dup     two recipe files with identical content
  recipe-dir     own recipe type whose folder name differs from the type
  recipe-time    processing_time that is not a positive integer
"""

import json
import sys

from _check_common import DATA, MOD, RES, cli, own, walk

NAME = "check_recipes"
PREFIXES = ("recipe-",)  # finding ids this check emits (stale-allowlist detection)

# Recipe types whose folder is not named after the type.
DIR_OK = {
    "minecraft:crafting_shaped": {"crafting"}, "minecraft:crafting_shapeless": {"crafting"},
    "minecraft:smelting": {"smelting"}, "minecraft:blasting": {"blasting"},
    "minecraft:campfire_cooking": {"campfire_cooking"}, "minecraft:stonecutting": {"stonecutting"},
}


def type_dir(rel_path):
    parts = rel_path.split("/recipe/", 1)[1].split("/")
    return parts[0]


def item_like_ref_ok(ctx, ident):
    return (ctx.own_item_exists(ident) or ident in ctx.fluids() or ident in ctx.java_literals()
            or ident in ctx.blockstates())


def tacz_ammo(ident):
    """An ammo id of our gun pack: TaCZ ammo is one item, told apart by its index file."""
    return (DATA / "index/ammo" / (ident.split(":")[-1] + ".json")).is_file()


def check_refs(ctx, path, data):
    ammo = data.get("result", {}).get("id") if isinstance(data.get("result"), dict) and data["result"].get("type") == "ammo" else None
    for p, node in walk(data):
        if "neoforge:conditions" in p:
            continue
        if isinstance(node, str) and p and p[-1] != "type":
            ident = own(node.lstrip("#"))
            if ident is None:
                continue
            key = p[-1]
            if key == "tag" or node.startswith("#"):
                continue  # tags: checked with their parent dict below
            if not item_like_ref_ok(ctx, ident) and not (node == ammo and tacz_ammo(ident)):
                ctx.error("recipe-ref", "%s -> %s does not exist (no item model, blockstate, fluid or registered name)"
                          % ("/".join(str(x) for x in p), node), file=path)
        elif isinstance(node, dict) and isinstance(node.get("tag"), str):
            ident = own(node["tag"])
            if ident is None:
                continue
            kinds = ("fluid",) if "amount" in node else ("item", "block")
            if not any(ident in ctx.tags(k) for k in kinds):
                ctx.error("recipe-ref", "tag %s has no tags/%s/ file" % (node["tag"], "/".join(kinds)), file=path)


def is_fluid_id(ctx, ident):
    return ident in ctx.fluids()


def check_result(ctx, path, res, where, rtype=""):
    if not isinstance(res, dict):
        return
    rid = res.get("id")
    ident = own(rid)
    if "item" in res and "id" not in res:
        ctx.error("recipe-shape", "%s uses `item` (Create 6 / 1.21.1 results use `id`)" % where, file=path)
    if "chance" in res and not rtype.endswith("sequenced_assembly") and not (isinstance(res["chance"], (int, float)) and 0 < res["chance"] <= 1):
        ctx.error("recipe-shape", "%s chance %r not in (0, 1]" % (where, res["chance"]), file=path)
    if "count" in res and not (isinstance(res["count"], int) and 1 <= res["count"] <= 100):
        ctx.error("recipe-shape", "%s count %r not an int in 1..100" % (where, res["count"]), file=path)
    if "amount" in res and not (isinstance(res["amount"], int) and res["amount"] > 0):
        ctx.error("recipe-shape", "%s amount %r not a positive int" % (where, res["amount"]), file=path)
    if ident is None:
        return
    if is_fluid_id(ctx, ident):
        both = ctx.own_item_exists(ident)  # a fluid with an item of the same id (e.g. a bucket): either shape is possible
        if "amount" not in res and not both:
            ctx.error("recipe-shape", "%s: fluid %s result has no `amount`" % (where, rid), file=path)
        if "count" in res and "amount" not in res and not both:
            ctx.error("recipe-shape", "%s: fluid %s result has `count` (use `amount`)" % (where, rid), file=path)
    elif ctx.own_item_exists(ident) and "amount" in res:  # an id that is both fluid and item (bucket) was handled above
        ctx.error("recipe-shape", "%s: item %s result has `amount` (use `count`; `amount` makes 1)" % (where, rid), file=path)


def check_ingredient(ctx, path, ing, where):
    if not isinstance(ing, dict):
        return
    if "fluid" in ing or ("tag" in ing and "amount" in ing):
        if not isinstance(ing.get("type"), str):
            ctx.error("recipe-shape", "%s: fluid ingredient has no `type`" % where, file=path)
        if not (isinstance(ing.get("amount"), int) and ing["amount"] > 0):
            ctx.error("recipe-shape", "%s: fluid ingredient needs a positive int `amount`" % where, file=path)
    elif "item" in ing or "tag" in ing:
        if "amount" in ing:
            ctx.error("recipe-shape", "%s: item ingredient has `amount`" % where, file=path)
        if "count" in ing and not (isinstance(ing["count"], int) and ing["count"] > 0):
            ctx.error("recipe-shape", "%s: ingredient count %r" % (where, ing["count"]), file=path)


def check_shaped(ctx, path, data):
    pattern, key = data.get("pattern"), data.get("key")
    if not isinstance(pattern, list) or not isinstance(key, dict):
        ctx.error("recipe-shape", "shaped recipe without pattern / key", file=path)
        return
    if not (1 <= len(pattern) <= 3) or any(not isinstance(r, str) or not (1 <= len(r) <= 3) for r in pattern):
        ctx.error("recipe-shape", "pattern must be 1-3 rows of 1-3 characters", file=path)
        return
    if len({len(r) for r in pattern}) != 1:
        ctx.error("recipe-shape", "pattern rows differ in width", file=path)
    used = set("".join(pattern)) - {" "}
    for ch in sorted(used - set(key)):
        ctx.error("recipe-shape", "pattern uses %r, not defined in key" % ch, file=path)
    for ch in sorted(set(key) - used):
        ctx.error("recipe-shape", "key %r is never used in the pattern" % ch, file=path)


def run(ctx):
    for plural in sorted(RES.glob("data/*/recipes")):
        ctx.error("recipe-dir", "plural `recipes/` folder (1.21.1 reads `recipe/`)", file=plural)

    dup = {}
    types_seen = {}
    for path, data in ctx.recipes():
        if not isinstance(data, dict):
            ctx.error("recipe-type", "recipe is not a JSON object", file=path)
            continue
        rtype = data.get("type")
        if not isinstance(rtype, str):
            ctx.error("recipe-type", "no `type`", file=path)
            continue
        types_seen.setdefault(rtype, path)
        if own(rtype) is not None and type_dir(path) != own(rtype) and type_dir(path) != "crafting":
            ctx.warn("recipe-dir", "type %s in folder %s/" % (rtype, type_dir(path)), file=path)
        elif rtype in DIR_OK and type_dir(path) not in DIR_OK[rtype] and type_dir(path) != "crafting":
            pass  # vanilla types live in many folders (crafting/, stonecutting/, ...); nothing to enforce

        check_refs(ctx, path, data)

        if rtype == "minecraft:crafting_shaped":
            check_shaped(ctx, path, data)
        for i, ing in enumerate(data.get("ingredients") if isinstance(data.get("ingredients"), list) else []):
            check_ingredient(ctx, path, ing, "ingredients[%d]" % i)
        if isinstance(data.get("ingredient"), dict):
            check_ingredient(ctx, path, data["ingredient"], "ingredient")
        for k, ing in (data.get("key") or {}).items() if isinstance(data.get("key"), dict) else []:
            check_ingredient(ctx, path, ing, "key[%s]" % k)
        results = data.get("results")
        if isinstance(results, list):
            for i, res in enumerate(results):
                check_result(ctx, path, res, "results[%d]" % i, rtype)
        for single in ("result",):
            if isinstance(data.get(single), dict):
                check_result(ctx, path, data[single], single, rtype)
        for p, node in walk(data):  # sequenced assembly steps, transitional items
            if p and p[-1] == "transitional_item":
                check_result(ctx, path, node, "transitional_item", rtype)
        if "processing_time" in data and not (isinstance(data["processing_time"], int) and data["processing_time"] > 0):
            ctx.warn("recipe-time", "processing_time %r" % data["processing_time"], file=path)

        # Two files with identical content (copy-paste leftovers); same inputs with other results is normal
        # (dies, meshes and cutting patterns pick the output).
        fingerprint = json.dumps(data, sort_keys=True)
        first = dup.setdefault(fingerprint, path)
        if first != path:
            ctx.warn("recipe-dup", "identical to %s" % first, file=path)

    java = ctx.java_text()
    for rtype, path in sorted(types_seen.items()):
        ident = own(rtype)
        if ident is not None and '"%s"' % ident not in java:
            ctx.error("recipe-type", "own recipe type %s is not mentioned in any Java file" % rtype, file=path)


if __name__ == "__main__":
    sys.exit(cli(NAME, run))

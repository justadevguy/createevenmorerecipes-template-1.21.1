#!/usr/bin/env python3
"""Checks this mod's tag files (data/createevenmorerecipes/tags/{item,block,fluid}/) and the hand-listed advancement tags.

Usage (repo root, standard library only):  python3 tools/check_tags.py [--only s] [--changed] [--no-warn]
       python3 tools/check_tags.py --fix    adds missing items to the advancement tags (ore_dusts, crystals, ...)

Errors:
  tag-entry     an own-namespace entry that does not exist (item: item model or blockstate; block: blockstate; fluid:
                registered fluid), a `#createevenmorerecipes:x` reference to a tag with no file, a tag cycle, a
                malformed `values`
  tag-coverage  an ore dust / crystal / concentrate / rough gem item missing from its advancement tag (`ore_dusts`,
                `crystals`, `pure_crystals`, `flawless_crystals`, `alloy_crystals`, `rough_gems`, `flawless_rough_gems`,
                `ore_concentrates`, `gem_concentrates`), or listed in the wrong one
Warnings:
  tag-dup       the same entry twice in one tag
  tag-empty     a tag with no values (and no `#` entries)
"""

import re
import sys

from _check_common import ASSETS, DATA, MOD, cli, own

NAME = "check_tags"
PREFIXES = ("tag-",)  # finding ids this check emits (stale-allowlist detection)

# <regex on the item id> -> tags that may hold it (the first match wins). Names follow the Ore Refining line
# (guide/systems/ore-refining.md): flawless_/pure_ prefixes first, then the plain forms.
COVERAGE = [
    (r"flawless_rough_(\w+)", ("flawless_rough_gems",)),
    (r"flawless_(\w+)_crystal", ("flawless_crystals",)),
    (r"pure_(\w+)_crystal", ("pure_crystals",)),
    (r"rough_(\w+)", ("rough_gems",)),
    (r"(\w+)_ore_dust", ("ore_dusts",)),
    (r"(\w+)_crystal", ("crystals", "alloy_crystals")),
    (r"(\w+)_concentrate", ("ore_concentrates", "gem_concentrates")),
]
# Item ids that match a pattern above but are not part of the line.
COVERAGE_SKIP = {"crystal_chimes", "rough_stone", "rough_cut_gem"}


def entries(ctx, path):
    data = ctx.load(path)
    if data is None:
        return []
    values = data.get("values") if isinstance(data, dict) else None
    if not isinstance(values, list):
        ctx.error("tag-entry", "`values` is not a list", file=path)
        return []
    out = []
    for v in values:
        if isinstance(v, dict) and isinstance(v.get("id"), str):
            out.append(v["id"])
        elif isinstance(v, str):
            out.append(v)
        else:
            ctx.error("tag-entry", "malformed value %r" % (v,), file=path)
    return out


def run(ctx):
    graph = {}
    for kind in ("item", "block", "fluid"):
        base = DATA / "tags" / kind
        for path in sorted(base.rglob("*.json")) if base.exists() else []:
            tag = path.relative_to(base).with_suffix("").as_posix()
            vals = entries(ctx, path)
            if not vals:
                ctx.warn("tag-empty", "%s tag %s has no values" % (kind, tag), file=path)
            if len(set(vals)) != len(vals):
                dups = sorted({v for v in vals if vals.count(v) > 1})
                ctx.warn("tag-dup", "%s tag %s lists %s twice" % (kind, tag, ", ".join(dups)), file=path)
            refs = []
            for v in vals:
                if v.startswith("#"):
                    ident = own(v[1:])
                    if ident is not None:
                        refs.append(ident)
                        if ident not in ctx.tags(kind):
                            ctx.error("tag-entry", "%s tag %s references #%s, which has no file" % (kind, tag, v[1:]), file=path)
                    continue
                ident = own(v)
                if ident is None:
                    continue
                if kind == "item":
                    ok = ctx.own_item_exists(ident)
                elif kind == "block":
                    ok = ident in ctx.blockstates()
                else:
                    ok = ident in ctx.fluids() or (ident.startswith("flowing_") and ident[8:] in ctx.fluids())
                if not ok:
                    ctx.error("tag-entry", "%s tag %s lists %s, which does not exist" % (kind, tag, v), file=path)
            graph[(kind, tag)] = refs

    # Cycles through own `#` references.
    def visit(node, stack):
        if node in stack:
            ctx.error("tag-entry", "tag cycle: %s" % " -> ".join("%s:%s" % n for n in stack[stack.index(node):] + [node]))
            return
        for ref in graph.get(node, []):
            visit((node[0], ref), stack + [node])
    done = set()
    for node in graph:
        if node not in done:
            visit(node, [])
            done.add(node)

    # Advancement tags are hand-listed: every refinery item must be in one.
    values = {t: set(entries(ctx, DATA / "tags/item" / (t + ".json"))) for _, tags in COVERAGE for t in tags
              if (DATA / "tags/item" / (t + ".json")).exists()}
    for item, tags in missing(ctx.item_models(), values):
        ctx.error("tag-coverage", "%s is in none of the tags %s (python3 tools/check_tags.py --fix)" % (item, ", ".join(tags)),
                  file=DATA / "tags/item" / (tags[0] + ".json"))


def missing(models, values):
    """(item, tags that may hold it) of every refinery item in none of them."""
    # The line's materials: every `<x>_ore_dust` item, every alloy crystal, every `rough_<gem>` item.
    materials = {m.group(1) for i in models for m in [re.fullmatch(r"(\w+)_ore_dust", i)] if m}
    materials |= {m.group(1) for i in models for m in [re.fullmatch(r"(\w+)_crystal", i)]
                  if m and "%s:%s" % (MOD, i) in values.get("alloy_crystals", set())}
    materials |= {m.group(1) for i in models for m in [re.fullmatch(r"rough_(\w+)", i)] if m}
    for item in sorted(models):
        if item in COVERAGE_SKIP:
            continue
        for pattern, tags in COVERAGE:
            m = re.fullmatch(pattern, item)
            if m:
                if m.group(1) not in materials:
                    break  # a crystal / concentrate of something outside the metal and gem line (tuning crystals, ...)
                if not any("%s:%s" % (MOD, item) in values.get(t, set()) for t in tags):
                    yield item, tags
                break


def fix():
    """Adds every missing item to its advancement tag: alloy and gem forms to the second tag of their pair."""
    import json
    import tag_add
    from check_progression import ALLOYS
    models = {p.stem for p in (ASSETS / "models/item").glob("*.json")}
    paths = {t: DATA / "tags/item" / (t + ".json") for _, tags in COVERAGE for t in tags}
    values = {t: set(json.loads(p.read_text())["values"]) for t, p in paths.items() if p.exists()}
    for item, tags in list(missing(models, values)):
        material = re.sub(r"_(crystal|concentrate)$", "", item)
        second = len(tags) > 1 and (material in ALLOYS or "rough_" + material in models)
        tag_add.main([str(paths[tags[second]]), "%s:%s" % (MOD, item)])


if __name__ == "__main__":
    if "--fix" in sys.argv:
        sys.exit(fix())
    sys.exit(cli(NAME, run))

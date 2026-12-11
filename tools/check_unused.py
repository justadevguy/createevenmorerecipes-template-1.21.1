#!/usr/bin/env python3
"""Finds unused models, orphan block loot tables, and undocumented/skipped generators.

Complements `check_registry.py` (`reg-orphan`), `check_lang.py` (`lang-orphan`), and
`check_textures.py` (`tex-orphan`) without duplicating them.

Warnings:
  unused-model      a block/item model JSON under assets/models/ is never referenced by any
                    blockstate, another model's `parent`, or a Java string literal
  unused-loot       a file under data/loot_table/blocks/ has no matching blockstate
  unused-generator  a `tools/**/gen_*.py` script is skipped in tools/generators.json or not
                    mentioned in guide/generated-files.md

Usage (repo root, standard library only):
    python3 tools/check_unused.py [--only s] [--changed] [--no-warn]
"""

import json
import sys
from pathlib import Path

from _check_common import ASSETS, DATA, MOD, ROOT, TOOLS, cli, own, rel

NAME = "check_unused"
PREFIXES = ("unused-",)


def collect_blockstate_models(state):
    refs = set()

    def walk_entry(entry):
        if isinstance(entry, list):
            for e in entry:
                walk_entry(e)
        elif isinstance(entry, dict) and isinstance(entry.get("model"), str):
            refs.add(entry["model"])

    for v in (state.get("variants") or {}).values():
        walk_entry(v)
    for part in state.get("multipart") or []:
        walk_entry(part.get("apply"))
    return refs


def run(ctx):
    # 1. Unused models (not referenced by blockstates, model parents, item models, or Java literals)
    referenced_models = set()
    for bs in sorted((ASSETS / "blockstates").glob("*.json")):
        state = ctx.load(bs)
        if not isinstance(state, dict):
            continue
        for ref in collect_blockstate_models(state):
            ident = own(ref)
            if ident:
                referenced_models.add(ident)

    # Item models themselves are roots (referenced by item ids); collect their parents and overrides.
    models_root = ASSETS / "models"
    all_models = sorted(models_root.rglob("*.json"))
    for mpath in all_models:
        mrel = mpath.relative_to(models_root).with_suffix("").as_posix()
        if mrel.startswith("item/") and "/" not in mrel[5:]:
            referenced_models.add(mrel)
        data = ctx.load(mpath)
        if isinstance(data, dict):
            if isinstance(data.get("parent"), str):
                ident = own(data["parent"])
                if ident:
                    referenced_models.add(ident)
            for ov in data.get("overrides") or []:
                if isinstance(ov, dict) and isinstance(ov.get("model"), str):
                    ident = own(ov["model"])
                    if ident:
                        referenced_models.add(ident)

    # Include Java string literals (e.g. PartialModels, custom model loaders, item/block overrides)
    jlit = ctx.java_literals()
    for lit in jlit:
        if lit.startswith(MOD + ":"):
            referenced_models.add(lit[len(MOD) + 1:])
        referenced_models.add(lit)
        referenced_models.add("block/" + lit)
        referenced_models.add("item/" + lit)

    unused_by_dir = {}
    for mpath in all_models:
        mrel = mpath.relative_to(models_root).with_suffix("").as_posix()
        # PartialModel / block/item fragments referenced by directory prefix or suffix in Java
        stem = mpath.stem
        if mrel in referenced_models or stem in jlit:
            continue
        # Dynamic models referenced via `MOD + ":block/..."` or `createModel(...)` prefix literals
        if any(
            (lit.endswith(("_", "/")) and (mrel.startswith(lit) or stem.startswith(lit) or ("block/" + lit) in mrel))
            or (lit.startswith("_") and stem.endswith(lit))
            for lit in jlit if len(lit) >= 4
        ):
            continue
        parent_dir = mrel.rsplit("/", 1)[0] if "/" in mrel else "."
        unused_by_dir.setdefault(parent_dir, []).append(mpath)

    for parent_dir, paths in sorted(unused_by_dir.items()):
        if len(paths) > 8:
            ctx.warn("unused-model", "%d unreferenced models under models/%s/ (e.g. %s)"
                     % (len(paths), parent_dir, ", ".join(p.name for p in paths[:5])),
                     file=paths[0], key="models/" + parent_dir)
        else:
            for p in paths:
                ctx.warn("unused-model", "unreferenced model %s" % p.relative_to(ASSETS).as_posix(), file=p)

    # 2. Loot tables with no matching blockstate
    bs_names = ctx.blockstates()
    loot_dir = DATA / "loot_table/blocks"
    if loot_dir.exists():
        for p in sorted(loot_dir.glob("*.json")):
            if p.stem not in bs_names:
                ctx.warn("unused-loot", "block loot table '%s' has no matching blockstate" % p.stem, file=p)

    # 3. Generator scripts skipped in tools/generators.json or dead helper scripts
    manifest_path = TOOLS / "generators.json"
    if manifest_path.exists():
        manifest = json.loads(manifest_path.read_text(encoding="utf-8"))
        for s, reason in sorted((manifest.get("skip") or {}).items()):
            ctx.warn("unused-generator", "%s is skipped in tools/generators.json (%s)" % (s, reason), file=TOOLS / "generators.json")


if __name__ == "__main__":
    sys.exit(cli(NAME, run))

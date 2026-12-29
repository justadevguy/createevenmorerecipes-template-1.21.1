#!/usr/bin/env python3
"""Checks JEI category registration, recipe titles, catalysts, info pages, and Shift-tooltip keys.

Errors:
  jei-category    an own recipe type (`createevenmorerecipes:X` in recipe JSON) has no matching
                  JEI category / RecipeType or `createevenmorerecipes.recipe.<id>` title lang key
  jei-info-key    a `*Info.java` or `*JEI.java` info-page registration references a lang key that
                  does not exist in `en_us.json`
  jei-tooltip-ref a `<kind>.createevenmorerecipes.<id>.tooltip.summary` lang key refers to an item/block
                  that does not exist
  jei-kit         a `MachineKit.machine(...)` lacks its recipe title, info page or block names in `en_us.json`,
                  or a blockstate / item model (of any of the three tiers)
Warnings:
  jei-catalyst    a JEI category class has no visible catalyst registration
  jei-tooltip     a registered block-entity machine block has no `.tooltip.summary` (or postal `tooltip.<mod>.<id>`) lang entry

Usage (repo root, standard library only):
    python3 tools/check_jei.py [--only s] [--changed] [--no-warn]
"""

import re
from pathlib import Path
import sys

from _check_common import ASSETS, MOD, cli

NAME = "check_jei"
PREFIXES = ("jei-",)

# Own recipe types that intentionally share another category or use vanilla/Create/special handling.
SHARED_OR_SPECIAL_TYPES = {
    "drill_enchant",
    "turning",
    "ammo_box_upgrade",  # a crafting-table recipe: JEI shows any ShapedRecipe itself
}


def run(ctx):
    lang = ctx.lang()
    lang_file = ASSETS / "lang/en_us.json"

    # 1. Collect all own recipe types actually used in recipe JSON
    used_types = set()
    for _, data in ctx.recipes():
        if isinstance(data, dict):
            t = data.get("type", "")
            if isinstance(t, str) and t.startswith(MOD + ":"):
                used_types.add(t[len(MOD) + 1:])

    # Collect JEI Java sources
    jei_files = {p: txt for p, txt in ctx.java_files().items() if "/compat/jei/" in p}
    jei_text = "\n".join(jei_files.values())

    # Known JEI category ids (emptyBackground/RecipeType/title/createevenmorerecipes.recipe.<id>)
    recipe_title_ids = {
        k[len(MOD + ".recipe."):] for k in lang
        if k.startswith(MOD + ".recipe.") and "." not in k[len(MOD + ".recipe."):]
    }

    # Detect SimpleCraftingRecipeSerializer special crafting serializers (handled as vanilla crafting, no JEI page)
    special_crafting = set()
    for path, txt in ctx.java_files().items():
        for m in re.finditer(r'SERIALIZERS\.register\(\s*"([a-z0-9_]+)"[^;]*SimpleCraftingRecipeSerializer', txt):
            special_crafting.add(m.group(1))

    # Also detect enum-driven categories (e.g. ArmoryKind.values() in ArmoryJEI, Industry4Kind in Industry4JEI):
    # enum constant (id, recipeName, ...) -> recipe type, counted when the JEI code names that enum.
    ENUM_KINDS = ("ArmoryKind", "Industry4Kind")
    enum_types = {}
    for path, txt in ctx.java_files().items():
        for enum in ENUM_KINDS:
            if path.endswith(enum + ".java"):
                for m in re.finditer(r'\(\s*"[a-z0-9_]+"(?:\s*,\s*"([a-z0-9_]+)")?', txt):
                    if m.group(1):
                        enum_types[m.group(1)] = enum

    # MachineKit machines: MachineKitJEI gives each a category and an info page, so only their texts can be missing
    kit_types = {kind for _id, kind, _limits, _path in ctx.kit_machines()}
    for ident, kind, _limits, path in ctx.kit_machines():
        for key in ("%s.recipe.%s" % (MOD, kind), "%s.info.machine.%s" % (MOD, ident),
                    "block.%s.%s" % (MOD, ident), "block.%s.compressed_%s" % (MOD, ident),
                    "block.%s.supercompressed_%s" % (MOD, ident), "%s.info.supercompressed.supercompressed_%s" % (MOD, ident)):
            if key not in lang:
                ctx.error("jei-kit", "MachineKit machine '%s' has no lang key '%s'" % (ident, key), file=path, key=key)
        for block in (ident, "compressed_" + ident, "supercompressed_" + ident):
            if block not in ctx.blockstates() or block not in ctx.item_models():
                ctx.error("jei-kit", "MachineKit machine '%s' has no blockstate or item model%s" % (block,
                          " (run tools/supercompressed/gen_supercompressed.py)" if block.startswith("super") else ""), file=path, key=block)

    benches = Path(__file__).resolve().parents[1] / "src/main/java/com/more_recipes/even_more_recipes/benchkit/GeneratedBenches.java"
    bench_types = set(re.findall(r'BenchKit\.bench\("(\w+)"', benches.read_text(encoding="utf-8")))

    # Find registered category recipe-type tokens in JEI java
    for rtype in sorted(used_types):
        if rtype in SHARED_OR_SPECIAL_TYPES or rtype in special_crafting:
            continue
        has_jei_ref = (
            re.search(r'"' + re.escape(rtype) + r'"', jei_text)
            or re.search(r'\b' + re.escape(rtype.upper()) + r'\b', jei_text)
            or re.search(r'\b' + re.escape(rtype.replace("_", "")) + r'(?:Category|Recipe)\b', jei_text, re.I)
            or (rtype in enum_types and enum_types[rtype] in jei_text)
            or (rtype in kit_types and "MachineKit.all()" in jei_text)
            or rtype in bench_types  # BenchKit adds its own RecipeViews line
        )
        if not has_jei_ref:
            ctx.error("jei-category", "own recipe type '%s:%s' has no matching JEI category/registration in compat/jei/" % (MOD, rtype))
        if rtype not in recipe_title_ids and ("fan_" + rtype) not in recipe_title_ids:
            ctx.error("jei-category", "missing lang key '%s.recipe.%s' (or fan_%s) for recipe type" % (MOD, rtype, rtype),
                      file=lang_file, key=rtype)

    # 2. Check every *Category.java in compat/jei/ registers a catalyst (directly or via *JEI.java)
    for path, txt in sorted(jei_files.items()):
        if not path.endswith("Category.java"):
            continue
        cls = path.rsplit("/", 1)[-1][:-5]
        # Skip abstract/base classes
        if "abstract class " in txt:
            continue
        has_cat = ("catalyst" in txt.lower()) or re.search(r"\b" + re.escape(cls) + r"\b[^;]*", jei_text.replace(txt, ""))
        if "catalyst" not in txt.lower() and "addRecipeCatalyst" not in jei_text:
            ctx.warn("jei-catalyst", "%s defines no catalyst" % cls, file=path)

    # 3. Check info-page lang keys constructed in compat/jei/ (KEY + "suffix" or full "createevenmorerecipes.info.x")
    for path, txt in sorted(jei_files.items()):
        base_m = re.search(r'private\s+static\s+final\s+String\s+KEY\s*=\s*"([^"]+)";', txt)
        base = base_m.group(1) if base_m else None
        if base:
            for m in re.finditer(r'\bKEY\s*\+\s*"([a-z0-9_.]+)"', txt):
                full_key = base + m.group(1)
                if full_key not in lang:
                    # Skip prefix patterns concatenated in a loop
                    tail = txt[m.end():m.end() + 12]
                    if not re.match(r"\s*\+", tail):
                        ctx.error("jei-info-key", "%s references missing info lang key '%s'" % (path.rsplit("/", 1)[-1], full_key),
                                  file=path, key=full_key)

    # `info.item.<id>` pages are added by AutoInfoJEI: the id must be one of our items
    for key in sorted(lang):
        if key.startswith(MOD + ".info.item.") and not ctx.own_item_exists(key.rsplit(".", 1)[-1]):
            ctx.error("jei-info-key", "info page '%s' names no own item" % key, file=lang_file, key=key)

    # 4. Check tooltip.summary lang keys resolve to existing items/blocks/fluids
    for key in sorted(lang):
        m = re.fullmatch(r"(item|block)\." + re.escape(MOD) + r"\.([a-z0-9_]+)\.tooltip\.summary", key)
        if not m:
            continue
        kind, ident = m.groups()
        if not ctx.own_item_exists(ident) and ident not in ctx.fluids() and ident not in ctx.java_literals():
            ctx.error("jei-tooltip-ref", "%s has no registered item/block '%s'" % (key, ident), file=lang_file, key=key)

    # 5. Low-confidence check: registered BlockEntity machines lacking `.tooltip.summary`
    # Map field name -> block id for literal registrations
    field_to_bid = {}
    for path, txt in ctx.java_files().items():
        for m in re.finditer(r'(\w+)\s*=\s*[A-Z_]*BLOCKS\.register\w*\(\s*"([a-z0-9_]+)"', txt):
            field_to_bid[m.group(1)] = m.group(2)
    be_blocks = set(ctx.kit_blocks())
    for path, txt in ctx.java_files().items():
        for m in re.finditer(r'BlockEntityType\.Builder\.of\s*\([^;]+?\.build\(', txt, re.S):
            chunk = m.group(0)
            for fm in re.findall(r'\b([A-Z][A-Z0-9_]{2,})(?:\.get\(\))?', chunk):
                if fm in field_to_bid:
                    bid = field_to_bid[fm]
                    if not bid.endswith(("_lane", "_part", "_top", "_controller")):
                        be_blocks.add(bid)
    missing_tips = [
        bid for bid in sorted(be_blocks)
        if ("block.%s.%s.tooltip.summary" % (MOD, bid)) not in lang and ("item.%s.%s.tooltip.summary" % (MOD, bid)) not in lang
        and "tooltip.%s.%s" % (MOD, bid) not in lang  # one plain line, shown by postal's TooltipBlockItem
    ]
    if len(missing_tips) > 15:
        ctx.warn("jei-tooltip", "%d registered BE blocks lack a .tooltip.summary entry (sample: %s)"
                 % (len(missing_tips), ", ".join(missing_tips[:8])), key="jei-tooltip-summary")
    else:
        for bid in missing_tips:
            ctx.warn("jei-tooltip", "BE block '%s' has no .tooltip.summary lang entry" % bid, key=bid)


if __name__ == "__main__":
    sys.exit(cli(NAME, run))

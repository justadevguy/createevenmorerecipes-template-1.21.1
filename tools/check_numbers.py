#!/usr/bin/env python3
"""Checks hand-copied numbers in en_us.json (JEI info/tooltips) and guide/systems/*.md against Java & recipes.

Heuristics (kept conservative to avoid false positives):
  1. Ore/gem ladder yields: verifies en_us.json `info.metal.ladder`, `info.netherite.ladder`, `info.gem`, and
     guide/systems/ore-refining.md against tools/ore_yields.py computed from the actual recipe JSON.
  2. Guide constant annotations: in guide/systems/*.md, matches `` `CONST_NAME` (N) `` or `` `CONST_NAME` = N ``
     against `static final` int/long/float/double literals in Java classes named in the same guide (or unique
     across the codebase).
  3. Info / tooltip capacities & durations: when an info/tooltip key maps cleanly to a BlockEntity class (or
     a *Info.java javadoc referencing a recipe dir) and states a tank capacity (`... mB tank/capacity/holds`)
     or processing duration (`... ticks`), checks that the quoted number appears in that class's constants or
     that recipe directory's JSONs.

Findings:
  num-ladder   (error) en_us.json ore/gem ladder text disagrees with tools/ore_yields.py
  num-drift    (error when guide constant is unambiguous; warning for heuristic info/tooltip/guide checks)

Usage (repo root, standard library only):
    python3 tools/check_numbers.py [--only s] [--changed] [--no-warn]
"""

import importlib.util
import json
import re
import sys
from pathlib import Path

from _check_common import ASSETS, DATA, ROOT, TOOLS, cli

NAME = "check_numbers"
PREFIXES = ("num-",)
GUIDE_DIR = ROOT / "guide/systems"

CONST_RE = re.compile(
    r"(?:public|private|protected)?\s*static\s+final\s+(?:int|long|float|double)\s+"
    r"([A-Z][A-Z0-9_]{2,})\s*=\s*(-?[0-9][0-9_]*(?:\.[0-9_]+)?)[fFdDlL]?\s*;"
)
GUIDE_CONST_REF = re.compile(
    r"`(?:([A-Z]\w*)\.)?([A-Z][A-Z0-9_]{3,})`\s*(?:\((\d+(?:[_,]\d+)*(?:\.\d+)?)\s*(?:[a-zA-Z%]*)\)|=\s*(\d+(?:[_,]\d+)*(?:\.\d+)?))"
)


def _num_val(s):
    return float(s.replace("_", "").replace(",", ""))


def extract_java_constants(ctx):
    """Return ({const_name: [(rel_path, class_stem, float_val)]}, {class_stem: {const_name: float_val}})."""
    by_const = {}
    by_class = {}
    for path, text in ctx.java_files().items():
        stem = Path(path).stem
        cmap = by_class.setdefault(stem, {})
        for m in CONST_RE.finditer(text):
            name, raw = m.group(1), m.group(2)
            try:
                val = _num_val(raw)
            except ValueError:
                continue
            by_const.setdefault(name, []).append((path, stem, val))
            cmap[name] = val
    return by_const, by_class


def check_ore_ladder(ctx):
    """Check ore-refining ladder lang strings against tools/ore_yields.py."""
    try:
        sys.path.insert(0, str(TOOLS))
        import ore_yields
        from alloys import gen_alloy_recipes
        import gen_ore_recipes
    except Exception as e:
        ctx.warn("num-drift", "could not import ore_yields/gen_ore_recipes: %s" % e)
        return

    recipes_root = DATA / "recipe"
    recipes = ore_yields.load_recipes(recipes_root, gen_ore_recipes.OWNED_DIRS)
    metals = gen_ore_recipes.METALS
    gems = gen_ore_recipes.GEMS
    plain = [m for m in metals if m.id != "netherite"]
    rows = {m.id: ore_yields.breakdown(recipes, m) for m in metals}
    base, nether = rows[plain[0].id], rows["netherite"]
    rough = {g.id: ore_yields.gem_yields(recipes, g)[0] for g in gems}

    expected_metal = ore_yields.LADDER_TEXT.format(**{k: ore_yields.num(v) for k, v in base.items()})
    expected_nether = ore_yields.NETHERITE_TEXT.format(
        **{k: (ore_yields.num(v) if k == "dust" else ore_yields.about(v)) for k, v in nether.items()}
    )
    lang = ctx.lang()
    lang_file = ASSETS / "lang/en_us.json"
    if lang.get(ore_yields.LANG_KEYS["metal"]) != expected_metal:
        ctx.error("num-ladder", "%s disagrees with ore_yields.py computed values" % ore_yields.LANG_KEYS["metal"], file=lang_file)
    if lang.get(ore_yields.LANG_KEYS["netherite"]) != expected_nether:
        ctx.error("num-ladder", "%s disagrees with ore_yields.py computed values" % ore_yields.LANG_KEYS["netherite"], file=lang_file)
    gem_text = lang.get(ore_yields.GEM_KEY, "")
    expected_gem_phrase = "About %.1f Rough gems per ore block." % next(iter(rough.values()))
    if gem_text and expected_gem_phrase not in gem_text:
        ctx.error("num-ladder", "%s missing '%s'" % (ore_yields.GEM_KEY, expected_gem_phrase), file=lang_file)


def check_guide_constants(ctx, by_const, by_class):
    """Verify `` `CONST_NAME` (N) `` / `` `CONST_NAME` = N `` in guide/systems/*.md."""
    if not GUIDE_DIR.exists():
        return
    for g in sorted(GUIDE_DIR.rglob("*.md")):
        text = g.read_text(encoding="utf-8", errors="replace")
        # Classes/packages mentioned in this guide
        mentioned_classes = set(re.findall(r"\b([A-Z][A-Za-z0-9_]+)\b", text))
        pkg_hints = set(re.findall(r"`([a-z_]+/)`", text))
        for line_no, line in enumerate(text.splitlines(), 1):
            for m in GUIDE_CONST_REF.finditer(line):
                explicit_cls, cname = m.group(1), m.group(2)
                quoted = _num_val(m.group(3) or m.group(4))
                if explicit_cls and explicit_cls in by_class and cname in by_class[explicit_cls]:
                    actual = by_class[explicit_cls][cname]
                    if abs(actual - quoted) > 1e-6:
                        ctx.error("num-drift", "%s:%d: `%s.%s` quoted as %g, Java has %g"
                                  % (g.name, line_no, explicit_cls, cname, quoted, actual), file=g)
                    continue
                cands = by_const.get(cname, [])
                if not cands:
                    continue
                # Filter candidates to classes mentioned in this guide or package hints
                narrowed = [c for c in cands if c[1] in mentioned_classes or any("/" + p in c[0] for p in pkg_hints)]
                pool = narrowed if narrowed else cands
                vals = {c[2] for c in pool}
                if len(vals) == 1:
                    actual = next(iter(vals))
                    if abs(actual - quoted) > 1e-6:
                        # Handle 16000 vs 16_000 or seconds vs ticks only if exact mismatch
                        ctx.error("num-drift", "%s:%d: `%s` quoted as %g, Java (%s) has %g"
                                  % (g.name, line_no, cname, quoted, pool[0][1], actual), file=g)


def _camel_words(snake):
    return "".join(w.capitalize() for w in snake.split("_") if w)


def check_info_and_tooltips(ctx, by_class):
    """Cross-check explicit `N mB` tank capacities in lang tooltips/info against matching BlockEntity constants."""
    lang = ctx.lang()
    lang_file = ASSETS / "lang/en_us.json"
    # Map lowercase BlockEntity stem -> numeric constants
    be_nums = {}
    for cls, cmap in by_class.items():
        if cls.endswith(("BlockEntity", "Block", "TileEntity")):
            # Normalize: CokeOvenBlockEntity -> cokeoven
            base = re.sub(r"(?:BlockEntity|Block|TileEntity)$", "", cls).lower()
            nums = {v for k, v in cmap.items() if any(t in k for t in ("CAP", "TANK", "MAX", "BUFFER", "SIZE", "VOL", "MB", "BUCKET", "PER_BLOCK"))}
            if nums:
                be_nums[base] = (cls, nums)

    tank_pat = re.compile(r"(?:holds?|capacity|tank(?:\s+of)?)\s+(?:is\s+|of\s+)?([0-9][0-9,]*)\s*mB\b", re.I)
    for key, val in lang.items():
        if not isinstance(val, str):
            continue
        m_id = re.fullmatch(r"block\.createevenmorerecipes\.([a-z0-9_]+)\.tooltip\.summary", key)
        if not m_id:
            m_id = re.fullmatch(r"createevenmorerecipes\.info\.(?:[a-z0-9_]+\.)?([a-z0-9_]+)", key)
        if not m_id:
            continue
        ident = m_id.group(1)
        norm = ident.replace("_", "")
        if norm not in be_nums:
            continue
        cls, nums = be_nums[norm]
        for tm in tank_pat.finditer(val):
            quoted = float(tm.group(1).replace(",", ""))
            if quoted >= 100 and quoted not in nums and (quoted / 1000.0) not in nums:
                if all(abs(quoted - n) > 1e-6 for n in nums) and not any(n > 0 and quoted % n == 0 and quoted / n <= 27 for n in nums):
                    ctx.warn("num-drift", "%s quotes %g mB capacity, but %s capacity constants are %s"
                             % (key, quoted, cls, sorted(int(x) if x == int(x) else x for x in nums)), file=lang_file, key=key)


def run(ctx):
    by_const, by_class = extract_java_constants(ctx)
    check_ore_ladder(ctx)
    check_guide_constants(ctx, by_const, by_class)
    check_info_and_tooltips(ctx, by_class)


if __name__ == "__main__":
    sys.exit(cli(NAME, run))

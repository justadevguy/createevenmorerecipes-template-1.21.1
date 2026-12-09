"""Yield model for the ore refining line; imported by gen_ore_recipes.py (stdlib only).

Everything here is computed FROM THE GENERATED JSON, not from the generator's tables, so a hand edit or a wrong number in
a step function shows up in the yields.

Model
-----
Every recipe under the owned directories is normalised to `inputs` / `outputs` ({key: amount}; key = item id, `#tag`,
or `fluid:<id>` with amounts in mB; outputs are expected values, count x chance). A key on both sides is netted away
(growth `1 crystal + 500 mB -> 4 crystals` becomes `500 mB -> 3 crystals`; a cast gives its mold back, so the mold nets
to 0).

For one metal the "ladder keys" are its crushed ore, dust, dirty/clean/pure slurry, crystal, pure/flawless crystal and
molten fluid; its targets are fixed in ingot units (ingot 1, nugget 1/9, sheet 1, block 9, `#c:ingots/<m>` 1). Anything
else is a free reagent worth 0 to that metal. value(key) = max over recipes consuming the key of
(sum of output values - sum of the other ladder input values) / amount consumed, never below 0, iterated to a fixed
point. The yield of a metal is value(crushed ore). Two modes:

    core  the main line only: Flawless Crystals, Tailings, Metallic Sludge and Slag are worth 0
    full  everything counts (Flawless chances, Tailings reclamation, slag milling)

The JEI ladder numbers come from ROWS (restricted recipe sets, see below). Gems and alloys use the same solver.

Checks (`run_checks`, exit 1 on failure): the core yield of every metal is at most YIELD_CAP, and gem items per ore block
at most 10x the base drop; no recipe may turn a key of rank r into a same-family key of lower rank (no loops); only
Bulk Fluxing may consume the Blazesteel Crystal or Blend (the Ultra-heat gate).

Adding a row to the ladder
--------------------------
GROUPS maps a group name to (recipe dirs, file-name regex with `{m}` standing for the metal id). ROWS is the ordered row
table: `row(key, label, *groups, base=<earlier row key>)` is that row's groups plus its base row's. Add the groups the
new step needs to GROUPS, add a `row(...)` line, and use `{key}` in the lang templates (LADDER_TEXT).
"""

import json
import re
import sys
from pathlib import Path

MOD = "createevenmorerecipes"
YIELD_CAP = 10.0
EPS = 1e-9

# Types that are part of a processing ladder. Crafting and stonecutting are not.
SKIPPED_TYPES = ("minecraft:crafting_", "minecraft:stonecutting")

TAILINGS = "fluid:" + MOD + ":tailings"
SLUDGE = MOD + ":metallic_sludge"
SLAG = MOD + ":slag"
EXTRAS = (TAILINGS, SLUDGE, SLAG)

# Base drop of an ore block (what mining it yields), per gem id.
GEM_BASE_DROP = {"diamond": 1, "emerald": 1, "quartz": 1, "lapis": 6.5, "redstone": 4.5, "amethyst": 4}

# Rank of each ladder key. A recipe may never turn a key of rank r into a same-family key of lower rank.
METAL_RANKS = {"crushed": 0, "dust": 1, "concentrate": 2, "dirty": 3, "clean": 4, "crystal": 5, "pure_slurry": 6,
               "pure_crystal": 7, "flawless": 8, "molten": 9, "target": 9}
GEM_RANKS = {"ore": 0, "chunk": 1, "grit": 2, "concentrate": 3, "slurry": 4, "rough": 5, "flawless": 6, "gem": 7}
ALLOY_RANKS = {"slurry": 4, "crystal": 5, "molten": 9, "target": 9}


# --------------------------------------------------------------------------------------------------------------------
# Loading
# --------------------------------------------------------------------------------------------------------------------

class Recipe:
    def __init__(self, dir_, sub, name, rtype, inputs, outputs):
        self.dir, self.sub, self.name, self.type = dir_, sub, name, rtype
        self.inputs, self.outputs = inputs, outputs

    def __repr__(self):
        return "%s/%s/%s" % (self.dir, self.sub, self.name)


def _ingredient(entry):
    """(key, amount) of one ingredient entry."""
    if "item" in entry:
        return entry["item"], 1
    if "tag" in entry:
        return "#" + entry["tag"], 1
    if "fluid" in entry:
        return "fluid:" + entry["fluid"], entry.get("amount", 1000)
    raise ValueError("unknown ingredient " + json.dumps(entry))


def _result(entry):
    """(key, expected amount) of one result entry."""
    chance = entry.get("chance", 1.0)
    if "amount" in entry:
        return "fluid:" + entry["id"], entry["amount"] * chance
    return entry["id"], entry.get("count", 1) * chance


def normalise(data):
    """(inputs, outputs) of one recipe JSON with a key on both sides netted, or None for a type that is no ladder step."""
    rtype = data.get("type", "")
    if rtype.startswith(SKIPPED_TYPES):
        return None
    if "ingredient" in data:  # vanilla cooking
        ingredients, results = [data["ingredient"]], [data["result"]]
    elif "ingredients" in data and "results" in data:
        ingredients, results = data["ingredients"], data["results"]
    else:
        return None
    inputs, outputs = {}, {}
    for entry in ingredients:
        key, amount = _ingredient(entry)
        inputs[key] = inputs.get(key, 0) + amount
    for entry in results:
        key, amount = _result(entry)
        outputs[key] = outputs.get(key, 0) + amount
    for key in set(inputs) & set(outputs):
        net = outputs[key] - inputs[key]
        del inputs[key], outputs[key]
        if net > EPS:
            outputs[key] = net
        elif net < -EPS:
            inputs[key] = -net
    return inputs, outputs


def load_recipes(recipes_root, subs=None):
    """Every normalisable recipe under recipe/<type>/<sub>/ for the given subs (None: every file under every type)."""
    recipes = []
    for path in sorted(Path(recipes_root).glob("*/**/*.json")):
        rel = path.relative_to(recipes_root).parts
        if len(rel) < 3:
            continue  # recipe/<type>/<name>.json: hand-written, not ours
        if subs is not None and rel[1] not in subs:
            continue
        try:
            with open(path, encoding="utf-8") as f:
                data = json.load(f)
            normalised = normalise(data)
        except (ValueError, KeyError, TypeError):
            if subs is not None:
                raise
            continue
        if normalised:
            recipes.append(Recipe(rel[0], rel[1], path.stem, data["type"], *normalised))
    return recipes


# --------------------------------------------------------------------------------------------------------------------
# Solver
# --------------------------------------------------------------------------------------------------------------------

def solve(recipes, valued, targets, passes=50):
    """Value of every key in `valued` given the fixed `targets` ({key: value}); other keys are worth 0."""
    value = {k: 0.0 for k in valued}
    value.update(targets)
    consumers = {}
    for r in recipes:
        for key in r.inputs:
            if key in valued and key not in targets:
                consumers.setdefault(key, []).append(r)
    for _ in range(passes):
        changed = False
        for key, rs in consumers.items():
            best = 0.0
            for r in rs:
                gain = sum(amount * value.get(k, 0.0) for k, amount in r.outputs.items())
                gain -= sum(amount * value.get(k, 0.0) for k, amount in r.inputs.items() if k != key)
                best = max(best, gain / r.inputs[key])
            if abs(best - value[key]) > EPS:
                value[key] = best
                changed = True
        if not changed:
            break
    return value


def fx(key):
    return "fluid:" + key


def metal_keys(m):
    """role -> key for a metal's ladder (everything but the targets)."""
    return {"crushed": m.crushed, "dust": m.dust, "concentrate": m.concentrate, "dirty": fx(m.dirty_slurry), "clean": fx(m.slurry),
            "crystal": m.crystal, "pure_slurry": fx(m.pure_slurry), "pure_crystal": m.pure_crystal,
            "flawless": m.flawless_crystal, "molten": fx(m.molten)}


def metal_targets(m):
    """{key: value in ingots}: ingot ids and the ingot tag 1, nugget 1/9, sheet 1, block 9."""
    t = {"#c:ingots/" + m.id: 1.0, "#createevenmorerecipes:gated/ingots/" + m.id: 1.0}
    for _, _, ingot in m.ingot_variants():
        t[ingot] = 1.0
    for shape, product in (m.casts or {}).items():
        t[product] = {"ingot": 1.0, "nugget": 1.0 / 9, "sheet": 1.0, "block": 9.0}[shape]
    return t


def metal_values(recipes, m, mode):
    """Value of every ladder key of metal m ('core' or 'full')."""
    keys = metal_keys(m)
    valued = set(keys.values())
    if mode == "core":
        valued.discard(keys["flawless"])
    else:
        valued.update(EXTRAS)
    targets = metal_targets(m)
    return solve(recipes, valued | set(targets), targets), keys


def metal_yield(recipes, m, mode="core"):
    values, keys = metal_values(recipes, m, mode)
    return values[keys["crushed"]]


# --------------------------------------------------------------------------------------------------------------------
# Ladder rows
# --------------------------------------------------------------------------------------------------------------------

# group name -> (recipe dirs, file name regex; {m} is the metal id). All under recipe/<dir>/ore/.
GROUPS = {
    "mill": (("milling",), "{m}_ore_dust"),
    "cook_dust": (("smelting", "blasting"), "{m}_ore_dust(_[a-z0-9]+)?"),
    "flotation": (("flotation",), "{m}_flotation"),
    "cook_concentrate": (("smelting", "blasting"), "{m}_concentrate(_[a-z0-9]+)?"),
    "leach": (("mixing",), "{m}_leaching"),
    "leach_concentrate": (("mixing",), "{m}_concentrate_leaching"),
    "clarify": (("mixing",), "{m}_clarifying"),
    "precipitate": (("compacting",), "{m}_crystal"),
    "cook_crystal": (("smelting", "blasting"), "{m}_crystal(_[a-z0-9]+)?"),
    "grow": (("mixing",), "{m}_crystal_growth"),
    "melt": (("melting",), "{m}_crystal(_[a-z0-9]+)?"),
    "flux": (("fluxing",), "{m}_crystal(_[a-z0-9]+)?"),
    "dissolve": (("mixing",), "{m}_dissolving"),
    "pressure_dissolve": (("autoclaving",), "{m}_pressure_dissolving"),
    "pure_growth": (("autoclaving",), "{m}_pure_growth"),
    "pure_centrifuge": (("centrifuging",), "{m}_pure(_no_[a-z]+)?"),
    "pure_melt": (("melting",), "pure_{m}_crystal(_[a-z0-9]+)?"),
    "pure_flux": (("fluxing",), "pure_{m}_crystal(_[a-z0-9]+)?"),
    "molten": (("mixing",), "{m}_molten"),
    "cast": (("compacting",), "{m}_cast_[a-z]+(_[a-z0-9]+)?"),
}

ROWS = []  # (key, label, tuple of group names)


def row(key, label, *groups, base=None):
    """Append a ladder row: its own groups plus those of the row `base` (cumulative rows)."""
    inherited = dict((k, g) for k, _, g in ROWS)[base] if base else ()
    ROWS.append((key, label, tuple(inherited) + groups))


row("dust", "Ore Dust", "mill", "cook_dust")
row("concentrate", "Concentrate", "flotation", "cook_concentrate", base="dust")
row("crystal", "Crystal", "leach", "leach_concentrate", "clarify", "precipitate", "cook_crystal", base="concentrate")
row("grown", "grown Crystals", "grow", base="crystal")
row("melt", "Bulk Melting", "melt", base="grown")
row("flux", "Bulk Fluxing", "flux", base="grown")
row("pure_melt", "Pure Crystals (melting)", "melt", "dissolve", "pure_centrifuge", "pure_melt", base="grown")
row("pure_flux", "Pure Crystals (fluxing)", "flux", "dissolve", "pure_centrifuge", "pure_flux", base="grown")
row("cast", "molten casting", "melt", "flux", "dissolve", "pure_centrifuge", "pure_melt", "pure_flux", "molten", "cast",
    base="grown")
# The Autoclave's Ultra growth of Pure Crystals (1 Pure Crystal + 1000 mB Pure Slurry -> 6): the final tier, 10x.
row("auto_pure_melt", "Pure Crystals (melting, Autoclave)", "pressure_dissolve", "pure_growth", base="pure_melt")
row("auto_pure_flux", "Pure Crystals (fluxing, Autoclave)", "pressure_dissolve", "pure_growth", base="pure_flux")
row("auto_cast", "molten casting (Autoclave)", "pressure_dissolve", "pure_growth", base="cast")
# The same two steps without the flotation path (the pre-flotation ladder), for the table only.
_PLAIN = ("mill", "cook_dust", "leach", "clarify", "precipitate", "cook_crystal")
row("crystal_plain", "Crystal (no flotation)", *_PLAIN)
row("cast_plain", "molten casting (no flotation)", *_PLAIN, "grow", "melt", "flux", "dissolve", "pure_centrifuge",
    "pure_melt", "pure_flux", "molten", "cast")


def row_recipes(recipes, m, groups):
    """The ore-line recipes of metal m that belong to one of the groups."""
    patterns = [(dirs, re.compile(pattern.format(m=re.escape(m.id)))) for dirs, pattern in (GROUPS[g] for g in groups)]
    return [r for r in recipes if r.sub == "ore" and any(r.dir in dirs and rx.fullmatch(r.name) for dirs, rx in patterns)]


def breakdown(recipes, m):
    """{row key: core yield per crushed ore} for one metal."""
    return {key: metal_yield(row_recipes(recipes, m, groups), m) for key, _, groups in ROWS}


# --------------------------------------------------------------------------------------------------------------------
# Gems
# --------------------------------------------------------------------------------------------------------------------

def gem_keys(g):
    return {"ore": "minecraft:" + g.ores[0][0], "chunk": g.chunk, "grit": g.grit, "concentrate": g.concentrate,
            "slurry": fx(g.slurry),
            "rough": g.rough, "flawless": g.flawless, "gem": g.gem}


def gem_yields(recipes, g, mode="core"):
    """(rough gems, gem items) per ore block."""
    keys = gem_keys(g)
    valued = {keys[k] for k in ("ore", "chunk", "grit", "concentrate", "slurry", "rough", "flawless")}
    if mode == "core":
        valued.discard(keys["flawless"])
    else:
        valued.update((TAILINGS, SLUDGE))
    out = []
    for target in (keys["rough"], keys["gem"]):
        v = solve(recipes, valued | {target}, {target: 1.0})
        out.append(v[keys["ore"]])
    return tuple(out)


# --------------------------------------------------------------------------------------------------------------------
# Alloys
# --------------------------------------------------------------------------------------------------------------------

def alloy_ladder(a, ingots):
    """role -> key for an alloy ('bronze', ...) and its target dict {key: value}."""
    keys = {"slurry": fx(MOD + ":" + a + "_slurry"), "crystal": MOD + ":" + a + "_crystal"}
    if a in ("bronze", "steel"):
        keys["molten"] = fx(MOD + ":molten_" + a)
    targets = {"#c:ingots/" + a: 1.0, "#createevenmorerecipes:gated/ingots/" + a: 1.0}
    for ingot in ingots:
        targets[ingot] = 1.0
    if a in ("bronze", "steel"):
        targets[MOD + ":" + a + "_sheet"] = 1.0
    return keys, targets


def alloy_report(recipes, metals, alloys):
    """For each alloy-making recipe: (recipe, value out, value in, ratio). Values are in ingots of the family each
    key belongs to (the source metal's core values, the alloy's own ladder for an alloy input)."""
    families = []  # (name, key -> value)
    for m in metals:
        values, keys = metal_values(recipes, m, "core")
        families.append((m.id, {k: values[k] for k in keys.values() if values.get(k, 0) > 0}))
    alloy_values = {}
    for a, ingots in alloys.items():
        keys, targets = alloy_ladder(a, ingots)
        v = solve(recipes, set(keys.values()) | set(targets), targets)
        alloy_values[a] = {k: v[k] for k in keys.values()}
        families.append((a, alloy_values[a]))
    report = []
    for r in recipes:
        if r.sub != "alloy":
            continue
        for a, own in alloy_values.items():
            produced = [k for k in r.outputs if k in own]
            if not produced:
                continue
            foreign = [k for k in r.inputs if any(k in vals for name, vals in families if name != a)]
            if not foreign:
                continue  # remelting or melting the alloy's own crystal
            out = sum(r.outputs[k] * own[k] for k in produced)
            into = sum(amount * vals[k] for k, amount in r.inputs.items() for name, vals in families
                       if name != a and k in vals)
            report.append((r, a, out, into))
    return report


# --------------------------------------------------------------------------------------------------------------------
# Checks
# --------------------------------------------------------------------------------------------------------------------

def rank_check(recipes, family, ranks, errors, label):
    """No recipe may consume a key of rank r and output a key of the same family with a lower rank."""
    for r in recipes:
        for k_in in r.inputs:
            if k_in not in family:
                continue
            for k_out in r.outputs:
                if k_out in family and family[k_out] < family[k_in]:
                    errors.append("loop: %s (%s) turns %s (rank %d) into %s (rank %d)" %
                                  (r, label, k_in, family[k_in], k_out, family[k_out]))


def run_checks(recipes, all_recipes, metals, gems, alloys, errors):
    for m in metals:
        y = metal_yield(recipes, m)
        if y > YIELD_CAP + EPS:
            errors.append("cap: %s core yield %.4f exceeds %g" % (m.id, y, YIELD_CAP))
        family = {key: METAL_RANKS[role] for role, key in metal_keys(m).items()}
        family.update({k: METAL_RANKS["target"] for k in metal_targets(m)})
        rank_check(recipes, family, METAL_RANKS, errors, m.id)
    for g in gems:
        rough, items = gem_yields(recipes, g)
        if items > 10 * GEM_BASE_DROP[g.id] + EPS:
            errors.append("cap: %s gems per ore block %.4f exceeds 10 x %g" % (g.id, items, GEM_BASE_DROP[g.id]))
        family = {key: GEM_RANKS[role] for role, key in gem_keys(g).items()}
        rank_check(recipes, family, GEM_RANKS, errors, g.id)
    for a, ingots in alloys.items():
        keys, targets = alloy_ladder(a, ingots)
        family = {k: ALLOY_RANKS[role] for role, k in keys.items()}
        family.update({k: ALLOY_RANKS["target"] for k in targets})
        rank_check(recipes, family, ALLOY_RANKS, errors, a)
    # Blazesteel gate: only Bulk Fluxing (Ultra heat) may consume the Crystal or Blend.
    gated = (MOD + ":blazesteel_crystal", MOD + ":blazesteel_blend")
    for r in all_recipes:
        if any(k in r.inputs for k in gated) and r.type != MOD + ":fluxing":
            errors.append("gate: %s (%s) consumes the Blazesteel Crystal/Blend but is not a fluxing recipe" % (r, r.type))


# --------------------------------------------------------------------------------------------------------------------
# Generated lang text
# --------------------------------------------------------------------------------------------------------------------

# {key} are ROWS keys. "%%" is a literal percent in a lang string.
LADDER_TEXT = ("The %1$s ladder, per crushed ore: Ore Dust {dust}x, Concentrate {concentrate}x, Crystal {crystal}x, "
               "grown Crystals {grown}x, Bulk Melting {melt}x or Bulk Fluxing {flux}x, Pure Crystals {pure_melt}x or "
               "{pure_flux}x, molten casting {cast}x; with Autoclave growth (Ultra heat) Pure Crystals {auto_pure_melt}x or "
               "{auto_pure_flux}x, molten casting {auto_cast}x, the final tier and the 10x cap (every step after Ore Dust floats the dust "
               "into Concentrate first). Nothing turns a crystal or a Concentrate back into dust, so there are no loops.")
NETHERITE_TEXT = ("The Netherite ladder is flatter, per crushed Ancient Debris: Ore Dust {dust} scrap, Crystal "
                  "about {crystal}, grown Crystals about {grown}, Bulk Melting about {melt} or Bulk Fluxing about "
                  "{flux}, Pure Crystals about {pure_melt} or {pure_flux}, molten casting about {cast}; with Autoclave growth (Ultra heat) Pure Crystals about "
                  "{auto_pure_melt} or {auto_pure_flux}, molten casting about {auto_cast} (every step "
                  "after Ore Dust floats the dust into Concentrate first, which is not smelted). Nothing turns scrap "
                  "or a Concentrate back into debris.")
LANG_KEYS = {"metal": "createevenmorerecipes.info.metal.ladder", "netherite": "createevenmorerecipes.info.netherite.ladder"}
GEM_KEY = "createevenmorerecipes.info.gem"
GEM_SENTENCE = re.compile(r"About [0-9.]+ Rough gems per ore block\.")


def num(v):
    """1.5 -> '1.5', 2.0 -> '2', 3.75 -> '3.75'."""
    return ("%.2f" % v).rstrip("0").rstrip(".")


def about(v):
    """One decimal, rounded down (the netherite text promises 'about', never more than it gives)."""
    return num(int(v * 10 + EPS) / 10.0)


def write_lang(lang_path, texts, gem_rough):
    """Replace just the generated lang lines in place; returns the keys that changed."""
    lines = Path(lang_path).read_text(encoding="utf-8").split("\n")
    changed = []
    for i, line in enumerate(lines):
        for key, text in texts.items():
            prefix = '  "%s": ' % key
            if line.startswith(prefix):
                comma = "," if line.endswith(",") else ""
                new = prefix + json.dumps(text, ensure_ascii=False) + comma
                if new != line:
                    lines[i] = new
                    changed.append(key)
        if line.startswith('  "%s": ' % GEM_KEY):
            new = GEM_SENTENCE.sub("About %s Rough gems per ore block." % gem_rough, line)
            if new != line:
                lines[i] = new
                changed.append(GEM_KEY)
    missing = [k for k in list(texts) + [GEM_KEY] if not any(l.startswith('  "%s": ' % k) for l in lines)]
    if missing:
        raise SystemExit("lang file lacks keys: %s" % missing)
    if changed:
        Path(lang_path).write_text("\n".join(lines), encoding="utf-8")
    return changed


# --------------------------------------------------------------------------------------------------------------------
# Entry point
# --------------------------------------------------------------------------------------------------------------------

def report(recipes_root, lang_path, metals, gems, alloy_ingots, owned_dirs, verbose=False):
    """Load the generated recipes, run the checks, write the lang text and print the yield tables."""
    recipes = load_recipes(recipes_root, owned_dirs)
    all_recipes = load_recipes(recipes_root)
    errors = []
    run_checks(recipes, all_recipes, metals, gems, alloy_ingots, errors)

    rows = {m.id: breakdown(recipes, m) for m in metals}
    plain = [m for m in metals if m.id != "netherite"]
    for m in plain[1:]:
        if any(abs(rows[m.id][k] - rows[plain[0].id][k]) > 1e-6 for k, _, _ in ROWS):
            errors.append("ladder: %s's breakdown differs from %s's, but the lang key is shared: %s vs %s" %
                          (m.id, plain[0].id, rows[m.id], rows[plain[0].id]))
    rough = {g.id: gem_yields(recipes, g)[0] for g in gems}
    if len({round(v, 6) for v in rough.values()}) != 1:
        errors.append("gems: rough gems per ore block differ, but the lang sentence is shared: %s" % rough)
    if errors:
        print("YIELD CHECKS FAILED:", file=sys.stderr)
        for e in errors:
            print("  " + e, file=sys.stderr)
        sys.exit(1)

    base, nether = rows[plain[0].id], rows["netherite"]
    texts = {
        LANG_KEYS["metal"]: LADDER_TEXT.format(**{k: num(v) for k, v in base.items()}),
        LANG_KEYS["netherite"]: NETHERITE_TEXT.format(
            **{k: (num(v) if k == "dust" else about(v)) for k, v in nether.items()}),
    }
    changed = write_lang(lang_path, texts, "%.1f" % next(iter(rough.values())))
    if changed:
        print("updated lang: " + ", ".join(changed))

    # Tables.
    print("yield per crushed ore (core = main line, full = with Flawless, Tailings, slag):")
    for m in metals:
        print("  %-10s core %6.3f  full %6.3f" % (m.id, metal_yield(recipes, m, "core"), metal_yield(recipes, m, "full")))
    shown = metals if verbose else [plain[0], metals[[m.id for m in metals].index("netherite")]]
    for m in shown:
        print("  ladder %-9s " % m.id + ", ".join("%s %s" % (label, num(rows[m.id][k])) for k, label, _ in ROWS))
    print("gems per ore block (rough / items, core; full rough / items):")
    for g in gems:
        r, i = gem_yields(recipes, g)
        fr, fi = gem_yields(recipes, g, "full")
        print("  %-9s %5.2f / %6.2f   full %5.2f / %6.2f   (cap %g)" % (g.id, r, i, fr, fi, 10 * GEM_BASE_DROP[g.id]))
    alloy_rows = alloy_report(recipes, metals, alloy_ingots)
    for r, a, out, into in alloy_rows:
        ratio = out / into if into else float("inf")
        flag = "  WARNING: more out than in" if out > into + EPS else ""
        if verbose or flag:
            print("  alloy %-34s out %.3f %s ingots, in %.3f ingots (%.0f%%)%s" % (r.name, out, a, into, ratio * 100, flag))
    if not verbose:
        print("  alloy recipes: %d checked (run with --yields for each ratio)" % len(alloy_rows))

#!/usr/bin/env python3
"""Checks every recipe JSON against the limits of its recipe class, the way Create's `ProcessingRecipe.validate()` does at load.

Usage (repo root, standard library only):  python3 tools/check_limits.py [--only s] [--changed] [--no-warn]

A processing recipe class declares how many item inputs / item outputs / fluid inputs / fluid outputs a recipe may list
(`getMaxInputCount()`, `getMaxOutputCount()`, `getMaxFluidInputCount()`, `getMaxFluidOutputCount()`), whether it may have a
`processing_time` (`canSpecifyDuration()`) and a `heat_requirement` (`canRequireHeat()`). The game rejects a recipe that goes over
("Recipe has more item inputs (3) than supported (2)") and logs it at load, which is easy to miss: this check finds it without
running the game. The limits are read from the Java source: for an own recipe type the class is found where the type name is
registered (`WorkshopRecipeType.create("reacting", ReactingRecipe.Serializer::new)`, or `"name", params -> new X(...)`), then
its `extends` chain is followed; Create's own types (`create:mixing`, `create:pressing`, ...) use CREATE_LIMITS below
(copied from Create 6.0.11's classes). Every entry of the `ingredients` / `results` lists counts once, whatever its `count`:
fluid entries (a `fluid` / `fluid_tag`, or a `tag` with an `amount`) count as fluids, results with an `amount` as fluid results.

Two more things are checked: the simple rules a class adds in its own `validate()` (`if (ingredients.size() != 1) errors.add(...)`:
conditions built only from item / fluid ingredient and result counts, `.isEmpty()`, `.size() <op> N`, `!`, `&&`, `||` are
evaluated, anything that reads other fields (`params`, `kind`, ...) is skipped), and every step of a `create:sequenced_assembly`
recipe, against the limits of the step's own type.

Errors:
  limit-rule      a recipe that trips a simple `validate()` rule of its class (message shows the rule and the class's own text)
  limit-count     more item inputs / item outputs / fluid inputs / fluid outputs than the class allows
  limit-duration  a `processing_time` on a class that cannot specify a duration (Create rejects it)
  limit-heat      a `heat_requirement` other than "none" on a class that cannot require heat (Create rejects it)
Warnings:
  limit-unmapped  an own recipe type whose class this check could not find or read (its recipes are not checked)
ChemRecipe's limits come from its `Kind` enum rows, the six Armory types' from the `ArmoryKind` rows,
Industry IV's from the `Industry4Kind` rows, a
MachineKit machine's from its inline `MachineLayout`. Not checked: `validate()` rules that read anything but the four counts (params, kind, levels, ...).
"""

import re
from pathlib import Path
import sys

from _check_common import MOD, cli, own

NAME = "check_limits"
PREFIXES = ("limit-",)  # finding ids this check emits (stale-allowlist detection)

# (item inputs, item outputs, fluid inputs, fluid outputs, can specify duration, can require heat) of Create 6.0.11's types.
CREATE_LIMITS = {
    "create:pressing": (1, 2, 0, 0, False, False),
    "create:cutting": (1, 4, 0, 0, True, False),
    "create:crushing": (1, 7, 0, 0, True, False),
    "create:milling": (1, 4, 0, 0, True, False),
    "create:splashing": (1, 12, 0, 0, False, False),
    "create:haunting": (1, 12, 0, 0, False, False),
    "create:mixing": (64, 4, 2, 2, True, True),
    "create:compacting": (64, 4, 2, 2, True, True),
    "create:filling": (1, 1, 1, 0, False, False),
    "create:emptying": (1, 1, 0, 1, False, False),
    "create:deploying": (2, 4, 0, 0, False, False),
    "create:item_application": (2, 4, 0, 0, False, False),
    "create:sandpaper_polishing": (1, 1, 0, 0, False, False),
}
# The same limits for Create classes our own recipe classes extend: (item in, item out, fluid in, fluid out, duration, heat);
# None = the subclass must decide. StandardProcessingRecipe / ProcessingRecipe declare nothing (fluids 0, no duration, no heat).
CREATE_BASES = {
    "BasinRecipe": (64, 4, 2, 2, True, True),
    "AbstractCrushingRecipe": (1, None, 0, 0, True, False),
    "StandardProcessingRecipe": (None, None, 0, 0, False, False),
    "ProcessingRecipe": (None, None, 0, 0, False, False),
}
METHODS = {"getMaxInputCount": 0, "getMaxOutputCount": 1, "getMaxFluidInputCount": 2, "getMaxFluidOutputCount": 3,
           "canSpecifyDuration": 4, "canRequireHeat": 5}
METHOD_RE = re.compile(r"(?:protected|public)\s+(?:int|boolean)\s+(%s)\s*\(\s*\)\s*\{\s*return\s+([^;]+?)\s*;\s*\}"
                       % "|".join(METHODS))
FIELD_RE = re.compile(r"([a-z]\w*)(?:\s*\?\s*(\d+)\s*:\s*(\d+))?")
CLASS_RE = re.compile(r"\b(?:class|record)\s+(\w+)(?:<[^{]*?>)?(?:\s+extends\s+(\w+))?")


NESTED_RE = re.compile(r"\b(?:class|record)\s+(\w+)(?:<[^{]*?>)?(?:\([^{]*?\))?(?:\s+extends\s+(\w+))?[^{;]*\{")


def _balanced(text, start, opening="(", closing=")"):
    """Index just past the bracket that closes the one at text[start]."""
    depth = 0
    for i in range(start, len(text)):
        if text[i] == opening:
            depth += 1
        elif text[i] == closing:
            depth -= 1
            if depth == 0:
                return i + 1
    return -1


COUNT_NAMES = {"ingredients": "item_in", "getRollableResults()": "item_out", "results": "item_out",
               "fluidIngredients": "fluid_in", "fluidResults": "fluid_out", "getFluidResults()": "fluid_out"}
TERM_RE = re.compile(r"(ingredients|fluidIngredients|results|fluidResults|getRollableResults\(\)|getFluidResults\(\))"
                     r"\s*\.\s*(isEmpty\(\)|size\(\))")


def rules_of(text):
    """[(java condition, python expression over item_in / item_out / fluid_in / fluid_out, error text)] for every
    `if (cond) errors.add(...)` of the file's `validate()` whose condition only uses the four counts."""
    start = text.find("List<String> validate()")
    if start < 0:
        return []
    end = text.find("\n    }", start)
    body = text[start:end if end > 0 else len(text)]
    rules = []
    for m in re.finditer(r"\bif\s*\(", body):
        close = _balanced(body, m.end() - 1)
        if close < 0 or not re.match(r"\s*(?:\{\s*)?errors\.add\(", body[close:]):
            continue
        cond = body[m.end():close - 1].strip()
        expr = TERM_RE.sub(lambda t: "%s%s" % (COUNT_NAMES[t.group(1)], " == 0" if t.group(2) == "isEmpty()" else ""), cond)
        expr = re.sub(r"!(?!=)", " not ", expr).replace("&&", " and ").replace("||", " or ")
        # after the substitutions only the four names, numbers, comparison operators, and / or / not and parentheses may remain
        leftover = re.sub(r"\b(item_in|item_out|fluid_in|fluid_out|and|or|not)\b|[0-9]+|[()<>=! +\-]", "", expr)
        if leftover or "size()" in cond and ".size" in expr:
            continue
        msg = re.match(r"\s*(?:\{\s*)?errors\.add\(\s*\"([^\"]*)\"", body[close:])
        rules.append((cond, expr, msg.group(1) if msg else ""))
    return rules


def _value(text, raw):
    raw = raw.strip()
    if raw in ("true", "false"):
        return raw == "true"
    if re.fullmatch(r"\d+", raw):
        return int(raw)
    m = re.search(r"\b(?:static\s+)?final\s+int\s+%s\s*=\s*(\d+)\s*;" % re.escape(raw.split(".")[-1]), text)
    return int(m.group(1)) if m else None


def _overrides(text, body):
    """{method: value, None (unknown) or a field expression (`inputs`, `fluids ? 1 : 0`)} of the limit methods in a class body;
    constants are looked up in the whole file."""
    out = {}
    for name, raw in METHOD_RE.findall(body):
        value = _value(text, raw)
        out[name] = raw.strip() if value is None and FIELD_RE.fullmatch(raw.strip()) else value
    return out


def _constructor(body, name):
    """(parameter names, `super(...)` arguments) of a class's constructor; empty lists when it has none."""
    m = re.search(r"\b%s\(([^)]*)\)\s*\{\s*super\(([^;]*)\);" % re.escape(name), body)
    if not m:
        return [], []
    return [p.split()[-1] for p in m.group(1).split(",") if p.strip()], [a.strip() for a in m.group(2).split(",")]


def _argument(expr, params, args):
    """The limit a field expression of a base class gets from the subclass's super(...) arguments, or None."""
    m = FIELD_RE.fullmatch(expr)
    if m.group(1) not in params or len(params) != len(args):
        return None
    raw = args[params.index(m.group(1))]
    if m.group(2) is not None:
        return {"true": int(m.group(2)), "false": int(m.group(3))}.get(raw)
    return _value("", raw)


def parse_classes(java_files):
    """{class name: (parent name or None, {method: value or None}, validate() rules)} of the first class of every Java file and of
    the classes nested in it, under `MeatRecipes.Griddling` and, when no other class has it, the short name. The 4th value holds
    what limits_of needs for a base class that takes its limits as constructor arguments: (constructor parameters, super(...) arguments)."""
    classes, nested = {}, {}
    for text in java_files.values():
        text = re.sub(r"/\*.*?\*/", "", text, flags=re.S)       # comments say "class" too
        text = re.sub(r"(?m)^\s*//.*$", "", text)
        m = CLASS_RE.search(text)
        if not m:
            continue
        outer = text
        for n in reversed(list(NESTED_RE.finditer(text, m.end())) if "ProcessingRecipeParams" in text else []):  # innermost / last first, so the cuts keep the offsets valid
            end = _balanced(outer, n.end() - 1, "{", "}")
            if end < 0:
                continue
            body = outer[n.start():end]
            outer = outer[:n.start()] + outer[end:]
            nested.setdefault(n.group(1), []).append((m.group(1), n.group(2), body, text))
        classes[m.group(1)] = (m.group(2), _overrides(text, outer), rules_of(outer), _constructor(outer, m.group(1)))
    for name, found in nested.items():
        for owner, parent, body, text in found:
            if any(o == owner for o, *_ in nested.get(parent, ())):
                parent = "%s.%s" % (owner, parent)  # the base class of the same file, not another file's `Base`
            entry = (parent, _overrides(text, body), rules_of(body), _constructor(body, name))
            classes["%s.%s" % (owner, name)] = entry
            if len(found) == 1:
                classes.setdefault(name, entry)
    return classes


def limits_of(classes, name):
    """The six limits of a class; None in place of one the source does not spell out. None when it is no processing recipe."""
    found = _inherited_limits(classes, name)
    return found and [None if isinstance(v, str) else v for v in found]


def _inherited_limits(classes, name, seen=()):
    """The six limits of a class, following `extends`; None when the chain does not end in a known processing recipe."""
    if name in CREATE_BASES:
        return list(CREATE_BASES[name])
    if name not in classes or name in seen:
        return None
    parent, overrides, _rules, (_params, args) = classes[name]
    if parent is None:
        return None
    inherited = _inherited_limits(classes, parent, seen + (name,))
    if inherited is None:
        return None
    params = classes[parent][3][0] if parent in classes else []
    inherited = [_argument(v, params, args) if isinstance(v, str) else v for v in inherited]
    for method, index in METHODS.items():
        if method in overrides:
            inherited[index] = overrides[method]
    return inherited


KIND_ROW_RE = re.compile(r'([A-Z][A-Z_0-9]*)\(\s*"(\w+)"\s*,\s*(\d+)\s*,\s*(\d+)\s*,\s*(\d+)\s*,\s*(true|false)\s*,'
                         r'\s*(?:true|false)\s*,\s*(?:true|false)\s*\)')


def chem_kinds(java_files):
    """{type name: limits} of ChemRecipe.Kind rows: KIND("id", fluid in, fluid out, item out, heat, ultra, catalyst).
    ChemRecipe takes no item ingredient (a catalyst has its own key) and always allows a duration."""
    text = next((t for path, t in java_files.items() if path.endswith("/ChemRecipe.java")), "")
    return {m.group(2): [0, int(m.group(5)), int(m.group(3)), int(m.group(4)), True, m.group(6) == "true"]
            for m in KIND_ROW_RE.finditer(text)}


ARMORY_ROW_RE = re.compile(r'[A-Z][A-Z_0-9]*\(\s*"\w+"\s*,\s*"(\w+)"\s*,\s*(\d+)\s*,\s*(\d+)\s*,\s*(\d+)\s*,')


def armory_kinds(java_files, classes):
    """{recipe type name: limits} of ArmoryKind rows: KIND("id", "recipe name", material slots, output slots, tank mB, ...).
    All six types share ArmoryRecipe, whose fluid input limit is `kind.tankMb > 0 ? 1 : 0` (read here as: 1 when the row has a tank)."""
    text = next((t for path, t in java_files.items() if path.endswith("/ArmoryKind.java")), "")
    base = limits_of(classes, "ArmoryRecipe")
    if base is None:
        return {}
    kinds = {}
    for m in ARMORY_ROW_RE.finditer(text):
        limits = list(base)
        if limits[2] is None:
            limits[2] = 1 if int(m.group(4)) > 0 else 0
        kinds[m.group(1)] = limits
    return kinds


INDUSTRY4_ROW_RE = re.compile(r'[A-Z][A-Z_0-9]*\(\s*"\w+"\s*,\s*"(\w+)"\s*,\s*\d+\s*,\s*\d+\s*,\s*(\d+)\s*,\s*\d+\s*,\s*[\d.]+\s*,\s*(true|false)\s*,')


def industry4_kinds(java_files, classes):
    """{recipe type name: limits} of Industry4Kind rows: KIND("id", "recipe name", in slots, out slots, tank mB, runs, stress, heated, ...).
    All share Industry4Recipe: one fluid input when the row has a tank, heat only when it is heated."""
    text = next((t for path, t in java_files.items() if path.endswith("/Industry4Kind.java")), "")
    base = limits_of(classes, "Industry4Recipe")
    if base is None:
        return {}
    return {m.group(1): base[:2] + [1 if int(m.group(2)) > 0 else 0] + base[3:4] + [base[4], m.group(3) == "true"]
            for m in INDUSTRY4_ROW_RE.finditer(text)}


def limited_types(java_text):
    """{recipe type name: limits} of `WorkshopRecipeType.create("name", RecipeLimits.items(a, b).withFluids(c, d).withHeat())`."""
    out = {}
    for m in re.finditer(r'\bcreate\(\s*"([a-z0-9_]+)"\s*,\s*RecipeLimits\s*\.items\(\s*(\d+)\s*,\s*(\d+)\s*\)([^;]*);', java_text):
        fluids = re.search(r"\.withFluids\(\s*(\d+)\s*,\s*(\d+)", m.group(4))
        out[m.group(1)] = [int(m.group(2)), int(m.group(3)), *(map(int, fluids.groups()) if fluids else (0, 0)), True,
                           ".withHeat(" in m.group(4)]
    return out


def index_java(java_text):
    """(string literal -> end positions in the text, [(ENUM CONSTANT, class)] of `NAME(X::new)` constants), built once."""
    literals = {}
    for m in re.finditer(r'"([a-z0-9_]+)"', java_text):
        literals.setdefault(m.group(1), []).append(m.end())
    enums = [(m.group(1), m.group(2)) for m in re.finditer(r"\b([A-Z][A-Z_0-9]+)\(\s*(\w+)(?:\.Serializer)?::new\s*\)", java_text)]
    return literals, enums


def rules_for(classes, name, seen=()):
    """The validate() rules of a class and its parents."""
    if name not in classes or name in seen:
        return []
    parent, _limits, rules, _ctor = classes[name]
    return list(rules) + (rules_for(classes, parent, seen + (name,)) if parent else [])


def registered_class(java_text, index, classes, type_name):
    """(class, limits) registered for an own recipe type name. The class is the first one named next to the type name that really
    is a processing recipe (its `extends` chain ends in Create's ProcessingRecipe: a JEI category registered under the same name
    does not count); (class, None) when only a non-processing recipe class (a special crafting recipe) is named; (None, None)
    when nothing is found. Handles `create("x", X::new)`, `register("x", () -> new ...Serializer<>(X::new))`,
    `"x", () -> new X.Serializer()`, `"x", params -> new X(...)` (the text from the name literal to the end of the statement)
    and the Bulk enum's `NAME(X::new)`."""
    found = []
    literals, enums = index
    for end in literals.get(type_name, ()):
        statement = java_text[end:end + 400].split(";", 1)[0]
        for pattern in (r"((?:\w+\.)*\w+)::new", r"new\s+(\w+)\.Serializer\b", r"->\s*new\s+(\w+)\s*\("):
            for f in re.finditer(pattern, statement):
                full = f.group(1).removesuffix(".Serializer")
                found += [n for n in (full, full.split(".")[-1]) if n in classes][:1]
    for constant, name in enums:
        if constant.lower() == type_name and name in classes:
            found.append(name)
    for name in found:
        limits = limits_of(classes, name)
        if limits is not None:
            return name, limits
    others = [n for n in found if n.endswith("Recipe")]
    return (others[0], None) if others else (None, None)


def is_fluid_entry(entry):
    return isinstance(entry, dict) and ("fluid" in entry or "fluid_tag" in entry or ("tag" in entry and "amount" in entry))


def run(ctx):
    classes = parse_classes(ctx.java_files())
    java = ctx.java_text()
    kinds = chem_kinds(ctx.java_files())
    armory = armory_kinds(ctx.java_files(), classes)
    industry4 = industry4_kinds(ctx.java_files(), classes)
    index = index_java(java)
    kit = {kind: limits for _id, kind, limits, _path in ctx.kit_machines()}
    limited = limited_types(java)
    unmapped = {}
    resolved = {}

    made = Path(__file__).resolve().parents[1] / "src/main/java/com/more_recipes/even_more_recipes/benchkit/GeneratedBenches.java"
    benches = set(re.findall(r'BenchKit\.bench\("(\w+)"', made.read_text(encoding="utf-8")))

    def resolve(rtype, path):
        """(limits, who, rules) of a recipe type, or None when it has no limits to check."""
        if rtype in CREATE_LIMITS:
            return list(CREATE_LIMITS[rtype]), rtype, []
        if own(rtype) is None:
            return None
        if rtype not in resolved:
            if own(rtype) in kinds:
                resolved[rtype] = (list(kinds[own(rtype)]), "ChemRecipe.Kind", rules_for(classes, "ChemRecipe"))
            elif own(rtype) in armory:
                resolved[rtype] = (list(armory[own(rtype)]), "ArmoryRecipe", rules_for(classes, "ArmoryRecipe"))
            elif own(rtype) in industry4:
                resolved[rtype] = (list(industry4[own(rtype)]), "Industry4Recipe", rules_for(classes, "Industry4Recipe"))
            elif own(rtype) in benches:  # BenchKit: RecipeLimits.items(4 slots, 4)
                resolved[rtype] = ([4, 4, 0, 0, False, False], "BenchKit", [])
            elif own(rtype) in limited:
                resolved[rtype] = (limited[own(rtype)], "RecipeLimits", [])
            elif kit.get(own(rtype)):
                resolved[rtype] = (list(kit[own(rtype)][:4]) + [True, kit[own(rtype)][4]], "KitRecipe", [])
            else:
                cls, found = registered_class(java, index, classes, own(rtype))
                resolved[rtype] = (found, cls, rules_for(classes, cls) if cls else [])
        limits, cls, rules = resolved[rtype]
        if cls is None:
            unmapped.setdefault(rtype, path)  # no class found for this type name
            return None
        if limits is None:
            return None  # a class that is no processing recipe (special crafting recipes, ...)
        return limits, "%s (%s)" % (cls, rtype), rules

    def check(path, data, rtype, where=""):
        info = resolve(rtype, path)
        if info is None:
            return
        limits, who, rules = info
        max_in, max_out, max_fin, max_fout, can_time, can_heat = limits
        ingredients = data.get("ingredients") if isinstance(data.get("ingredients"), list) else []
        results = data.get("results") if isinstance(data.get("results"), list) else []
        fluid_in = sum(1 for i in ingredients if is_fluid_entry(i))
        item_in = len(ingredients) - fluid_in
        fluid_out = sum(1 for r in results if isinstance(r, dict) and "amount" in r)
        item_out = len(results) - fluid_out
        for label, have, cap in (("item inputs", item_in, max_in), ("item outputs", item_out, max_out),
                                 ("fluid inputs", fluid_in, max_fin), ("fluid outputs", fluid_out, max_fout)):
            if cap is not None and have > cap:
                ctx.error("limit-count", "%s%d %s, but %s allows %d (the game rejects the recipe at load)"
                          % (where, have, label, who, cap), file=path)
        if isinstance(data.get("processing_time"), int) and data["processing_time"] > 0 and can_time is False:
            ctx.error("limit-duration", "%shas processing_time, but %s cannot specify a duration" % (where, who), file=path)
        heat = data.get("heat_requirement")
        if isinstance(heat, str) and heat != "none" and can_heat is False:
            ctx.error("limit-heat", "%shas heat_requirement %r, but %s cannot require heat" % (where, heat, who), file=path)
        counts = {"item_in": item_in, "item_out": item_out, "fluid_in": fluid_in, "fluid_out": fluid_out}
        for cond, expr, message in rules:
            try:
                tripped = bool(eval(expr, {"__builtins__": {}}, counts))  # expr only holds the four names, numbers and operators
            except Exception:
                continue
            if tripped:
                ctx.error("limit-rule", "%s%s rejects this recipe: `%s`%s" % (where, who, cond, " (\"%s\")" % message if message else ""),
                          file=path)

    for path, data in ctx.recipes():
        rtype = data.get("type") if isinstance(data, dict) else None
        if not isinstance(rtype, str):
            continue
        check(path, data, rtype)
        if rtype == "create:sequenced_assembly" and isinstance(data.get("sequence"), list):
            for i, step in enumerate(data["sequence"]):
                if isinstance(step, dict) and isinstance(step.get("type"), str):
                    check(path, step, step["type"], "sequence[%d] (%s): " % (i, step["type"]))

    for rtype, path in sorted(unmapped.items()):
        ctx.warn("limit-unmapped", "no recipe class found for %s (limits not checked)" % rtype, file=path, key=rtype)


if __name__ == "__main__":
    sys.exit(cli(NAME, run))

#!/usr/bin/env python3
"""Warns when new code writes by hand what a template already does (standard library only).

    python3 tools/check_templates.py               (also part of check_all.py)
    python3 tools/check_templates.py --baseline    accept everything as it is now: only after moving or renaming old code

Only code newer than tools/templates_baseline.json counts: the file holds how often each older file does it, so old code never has to
be converted. Findings (guide/adding_blocks.md has the table of templates):

  tpl-block-entity  `BlockEntityType.Builder.of(...)`: use `BlockKit.block(...).entity(...)`, or `WorkshopMachines.register` for a machine
  tpl-facing        a Block that only turns its front to the player by hand: extend `util/HorizontalFacingBlock`
  tpl-recipe-class  a recipe class with nothing but limits: `WorkshopRecipeType.create(name, RecipeLimits.items(..))`
  tpl-machine       a machine block entity with nothing but its recipe type: tools/tables/machines_table.py or `MachineKit.machine`
  tpl-device        a Smart or Kinetic block entity that makes its own tanks or slots: extend `util/device/SmartDevice` or `KineticDevice`
  tpl-item          `registerSimpleItem("...")`: a line in tools/tables/items_table.py (foods: tools/culinary/foods_table.py)
  tpl-jei-info      an info page added in Java: the lang key `createevenmorerecipes.info.item.<id>` is enough (`g.info`)
  tpl-display       a `DisplaySource` subclass: `DisplayKit.source(id, X.class, DisplayKit.mode(..))` needs no class
  tpl-freight       a heavy package or packager class by hand: a line in tools/tables/freight_table.py
  tpl-table         a travel part, board or rack registered by hand: a line in travel_table.py, boards_table.py or storage_table.py
  tpl-genlib        a generator with its own copy of a genlib function (write_json, shaped, loot, rect, ...): use `g.<name>`

A new warning fails check_all (tools/check_warnings.json). When the template really does not fit, allow that file in
tools/check_allow.json with the reason; do not run --baseline for it.
"""

import ast
import json
import re
import sys

from _check_common import ROOT, cli

NAME = "check_templates"
PREFIXES = ("tpl-",)
BASELINE = ROOT / "tools/templates_baseline.json"

ADVICE = {
    "tpl-block-entity": "registers a block entity type by hand: use BlockKit.block(..).entity(..) (or WorkshopMachines.register for a machine)",
    "tpl-facing": "turns its front to the player by hand: extend util/HorizontalFacingBlock",
    "tpl-recipe-class": "is a recipe class with only limits: WorkshopRecipeType.create(name, RecipeLimits.items(..)) needs no class",
    "tpl-machine": "is a machine with only a recipe type: use tools/tables/machines_table.py or MachineKit.machine",
    "tpl-device": "declares its own tanks or slots: extend util/device/SmartDevice or KineticDevice (save, load, sync, capabilities included)",
    "tpl-item": "registers a plain item by hand: add a line to tools/tables/items_table.py (a food: tools/culinary/foods_table.py)",
    "tpl-jei-info": "adds a JEI info page in Java: the lang key createevenmorerecipes.info.item.<id> is enough",
    "tpl-display": "writes a DisplaySource class: DisplayKit.source(id, X.class, DisplayKit.mode(..)) needs none",
    "tpl-freight": "writes a heavy package or packager by hand: add a line to tools/tables/freight_table.py",
    "tpl-table": "registers a part that has a table: add a line to tools/tables/travel_table.py, boards_table.py or storage_table.py (rack)",
    "tpl-genlib": "defines its own %s: genlib has it (g.<name>)",
}
FREIGHT = re.compile(r"\bclass \w+ extends (?:CargoCrateItem|(?:Cargo|Container)Packager(?:Block|BlockEntity))\b")
TABLED = re.compile(r"\bnew (?:SpeedRailBlock|BrakeRailBlock|TimedStationRailBlock|WalkwayBlock|EscalatorBlock|LaunchCannonBlock|"
                    r"AngledLaunchPadBlock|GravityRollerBlock|RiderSeatItem|CarrierItem|GliderItem|JetpackItem|SkatesItem|ClimbingBootsItem|"
                    r"BoardBlock|RackingBayBlock)\(")
METHOD = re.compile(r"^    (?:(?:public|protected|private|static|final|abstract) )*[\w<>\[\], ?.]+ (\w+)\([^;{=]*\)[^;{=]*\{", re.M)
CLASS = re.compile(r"\bclass (\w+)(?:<[^{]*?>)? extends (\w+)")
LIMITS = {"getMaxInputCount", "getMaxOutputCount", "getMaxFluidInputCount", "getMaxFluidOutputCount", "canRequireHeat", "canSpecifyDuration",
          "matches"}
STORE = re.compile(r"new (?:SmartFluidTank|FluidTank|ItemStackHandler|SyncedItemHandler)\b")
FRONT = re.compile(r"defaultBlockState\(\)\s*\.setValue\(\w*FACING, context\.getHorizontalDirection\(\)\.getOpposite\(\)\);")
# Where the templates themselves live
OWN = ("util/BlockKit.java", "util/DisplayKit.java", "util/HorizontalFacingBlock.java", "workshop/machine/WorkshopMachines.java", "workshop/machine/LimitedRecipe.java",
       "workshop/machine/kit/KitRecipe.java", "workshop/machine/kit/KitMachineBlockEntity.java", "compat/jei/AutoInfoJEI.java",
       "compat/jei/MachineKitJEI.java", "travel/TravelKit.java", "util/board/Boards.java", "indlog/freight/FreightPackageItem.java",
       "indlog/freight/KitPackagerBlock.java", "indlog/freight/KitPackagerBlockEntity.java")


def strip(text):
    return re.sub(r"/\*.*?\*/|//[^\n]*", "", text, flags=re.S)


def java_counts(path, text):
    code = strip(text)
    yield "tpl-block-entity", code.count("BlockEntityType.Builder.of(")
    yield "tpl-item", len(re.findall(r"\bregisterSimpleItem\(", code))
    yield "tpl-display", len(re.findall(r"\bextends (?:NumericSingleLine|PercentOrProgressBar|SingleLine)?DisplaySource\b", code))
    if "/jei/" in path:
        yield "tpl-jei-info", len(re.findall(r"\binfo\(registration\b|\.add(?:Ingredient|ItemStack)Info\(", code))
    yield "tpl-freight", len(FREIGHT.findall(code))
    yield "tpl-table", len(TABLED.findall(code))
    head = CLASS.search(code)
    if not head:
        return
    name, base = head.groups()
    if base in ("SmartBlockEntity", "KineticBlockEntity") and "/util/device/" not in path and STORE.search(code):
        yield "tpl-device", 1
    methods = set(METHOD.findall(code)) - {name}
    if base in ("Block", "HorizontalDirectionalBlock", "BaseEntityBlock"):
        yield "tpl-facing", len(FRONT.findall(code))
    if base in ("StandardProcessingRecipe", "TradeRecipe") and methods <= LIMITS:
        yield "tpl-recipe-class", 1
    if base in ("WorkshopMachineBlockEntity", "TradeBlockEntity") and methods <= {"recipeTypeInfo"} and "abstract class" not in code:
        yield "tpl-machine", 1


def genlib_names():
    """Public functions of genlib and of tools/art.py."""
    out = set()
    for file in ("genlib.py", "art.py"):
        out |= {n.name for n in ast.parse((ROOT / "tools" / file).read_text(encoding="utf-8")).body if isinstance(n, ast.FunctionDef)}
    # Names a generator uses for its own steps, or for a wrapper that fills in its prefix: not a copy
    return {n for n in out if not n.startswith("_")} - {"tag", "lang", "info", "machine", "ref", "ing", "out", "fluid", "tooltip"}


def counts(ctx):
    """{finding: {file: count}} of the whole tree, and {file: names} for tpl-genlib."""
    found, copies = {}, {}
    for path, text in ctx.java_files().items():
        if path.endswith(OWN) or re.search(r"/Generated\w*\.java$|/gametest/", path):
            continue
        for rule, n in java_counts(path, text):
            if n:
                found.setdefault(rule, {})[path] = n
    known = genlib_names()
    for file in sorted((ROOT / "tools").rglob("gen_*.py")):
        path = file.relative_to(ROOT).as_posix()
        own = sorted(set(re.findall(r"^def (\w+)\(", file.read_text(encoding="utf-8"), re.M)) & known)
        if own:
            found.setdefault("tpl-genlib", {})[path] = len(own)
            copies[path] = ", ".join(own)
    return found, copies


def run(ctx):
    if not BASELINE.exists():
        ctx.error("tpl-baseline", "tools/templates_baseline.json is missing: restore it from git")
        return
    old = json.loads(BASELINE.read_text(encoding="utf-8"))
    found, copies = counts(ctx)
    for rule, files in sorted(found.items()):
        for path, n in sorted(files.items()):
            extra = n - old.get(rule, {}).get(path, 0)
            if extra > 0:
                advice = ADVICE[rule] % copies[path] if rule == "tpl-genlib" else ADVICE[rule]
                ctx.warn(rule, "%s %s%s" % (path.rsplit("/", 1)[-1], advice, " (%d new)" % extra if n > 1 else ""), file=path, key=path)


if __name__ == "__main__":
    if sys.argv[1:] == ["--baseline"]:
        from _check_common import Ctx
        data = {rule: dict(sorted(files.items())) for rule, files in sorted(counts(Ctx())[0].items())}
        BASELINE.write_text(json.dumps(data, indent=0) + "\n", encoding="utf-8")
        print("; ".join("%s: %d in %d files" % (r, sum(f.values()), len(f)) for r, f in data.items()))
        sys.exit(0)
    sys.exit(cli(NAME, run))

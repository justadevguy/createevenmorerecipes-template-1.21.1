#!/usr/bin/env python3
"""Checks that every item reaches JEI through the Create creative tab, standard library only.

Usage (repo root):  python3 tools/check_tabs.py [--only s] [--changed] [--no-warn]

JEI builds its item list from the creative tabs only (never from the registry), so an item that is in no tab is not
searchable and its recipes / uses cannot be looked up. Worse, NeoForge throws when one item is added to a tab twice:
the exception aborts our `addCreative` handler half way, JEI then drops the WHOLE tab ("Item Group crashed while
building contents"), and most of the mod's items vanish at once (this is how 1.0.50 shipped: Steel Chute and the
Blazesteel Belt Connector were each listed twice). Every item of this mod is added in the Create-tab branch of
`CreateEvenMoreRecipes.addCreative`, directly (`out.accept(X)`) or through a holder's `tabItems()` (`X.tabItems().forEach(out)`),
and `out` skips (and records) a duplicate instead of throwing.

The script models that listing statically: the Create-tab branch plus the bodies of every `tabItems()` it calls, followed
transitively.
Errors:
  tab-twice      the same item constant (or the same `X.tabItems()`) is listed twice in that listing
  tab-direct     `event.accept(` inside the Create-tab branch: use `out.accept(` (a duplicate would abort the tab)
  tab-blockitem  our class extends a Create BlockItem whose constructor fixes the block (`super(AllBlocks.X.get(), ..)`,
                 e.g. BeltConnectorItem) without overriding `registerBlocks`: BlockItem makes the last item registered the
                 item of Create's block (Item.BY_BLOCK), so Create's own tab lists ours instead of its item and our own
                 tab list adds it a second time
Items that are listed through a loop or a collection, and items missing from every tab, are not seen here: that is the
smoke test's job.

The authoritative check is the smoke test `everyItemIsInACreativeTab` (gametest/SmokeGameTests, run by check_boot.py): it
builds the real tab and fails on any own item that is in no tab and on any duplicate. This script is the fast static part
(runs in `--fast` and CI) and names the likely culprit.
"""

import glob
import os
import re
import sys
import zipfile

from _check_common import ROOT, cli

NAME = "check_tabs"
PREFIXES = ("tab-",)

HANDLER = "addCreative"
TAB_METHOD = re.compile(r"\bstatic\b[^;={]*?\btabItems\s*\(([^)]*)\)\s*\{")
CALL = re.compile(r"\b([A-Z][A-Za-z0-9_]*)\s*\.\s*tabItems\s*\(")
ITEM_FIELD = re.compile(r"\bstatic\s+(?:final\s+)?(?:\w+\.)*DeferredItem\s*<[^;=]*>\s+([A-Z][A-Z0-9_]*)\s*=")


def block(text, open_brace):
    """Text from `open_brace` (index of '{') to its matching '}' (strings and comments are not special-cased: fine for
    this code base)."""
    depth = 0
    for i in range(open_brace, len(text)):
        c = text[i]
        if c == "{":
            depth += 1
        elif c == "}":
            depth -= 1
            if depth == 0:
                return text[open_brace:i + 1]
    return text[open_brace:]


def strip_comments(text):
    text = re.sub(r"/\*.*?\*/", lambda m: "\n" * m.group(0).count("\n"), text, flags=re.S)
    return re.sub(r"//[^\n]*", "", text)


def create_sources():
    """Zip of Create's sources jar from the Gradle cache (next to the jar the build uses), or None."""
    props = (ROOT / "gradle.properties").read_text()
    m = re.search(r"^create_version=(\S+)", props, re.M)
    version = m.group(1) if m else "*"
    pattern = os.path.expanduser("~/.gradle/caches/modules-2/files-2.1/com.simibubi.create/create-1.21.1/%s/*/create-1.21.1-%s-sources.jar"
                                 % (version, version))
    jars = glob.glob(pattern)
    return zipfile.ZipFile(jars[0]) if jars else None


def fixed_block_item_classes(zf, texts):
    """Create classes (simple name -> source) whose constructor passes a fixed block up: `super(AllBlocks.X.get(), ...)`,
    followed through Create-side subclasses, for the Create classes our own classes extend."""
    out = {}
    wanted = set()
    for text in texts:
        for m in re.finditer(r"\bclass\s+\w+\s+extends\s+(\w+)", text):
            wanted.add(m.group(1))
    names = {n.rsplit("/", 1)[-1][:-5]: n for n in zf.namelist() if n.endswith(".java")}
    for simple in wanted:
        path = names.get(simple)
        if not path:
            continue
        src = zf.read(path).decode("utf-8", "replace")
        if re.search(r"\bsuper\(\s*All(?:Blocks|PaletteBlocks)\.\w+\s*\.get\(\)", src):
            out[simple] = path
    return out


def run(ctx):
    files = {f: strip_comments(t) for f, t in ctx.java_files().items()}
    main = next((f for f, t in files.items() if "void %s(" % HANDLER in t), None)
    if main is None:
        ctx.error("tab-twice", "no %s method found: update tools/check_tabs.py" % HANDLER)
        return
    text = files[main]
    start = text.index("void %s(" % HANDLER)
    body = block(text, text.index("{", start))
    cs = body.index("AllCreativeModeTabs.BASE_CREATIVE_TAB")
    branch = block(body, body.index("{", cs))

    for _ in re.finditer(r"\bevent\s*\.\s*accept\(", branch):
        ctx.error("tab-direct", "event.accept( inside the Create-tab branch: use out.accept( so a duplicate is skipped, not thrown",
                  file=ROOT / main, key="event.accept")
        break

    # holders: simple class name -> (file, tabItems body)
    holders = {}
    stems = {}
    for f in files:
        stems[os.path.basename(f)[:-5]] = stems.get(os.path.basename(f)[:-5], 0) + 1
    item_fields = {}  # FIELD -> [Class]
    for f, t in files.items():
        cls = os.path.basename(f)[:-5]
        for m in TAB_METHOD.finditer(t):
            holders.setdefault(cls, (f, block(t, m.end() - 1)))
        for field in ITEM_FIELD.findall(t):
            item_fields.setdefault(field, []).append(cls)

    seen = {}  # key -> count
    order = []

    def count(key):
        seen[key] = seen.get(key, 0) + 1
        order.append(key)

    def visit(src, owner, stack):
        """Count the items and holder calls in `src` (a tabItems body of class `owner`, or the branch)."""
        for m in re.finditer(r"\b(?:([A-Z][A-Za-z0-9_]*)\s*\.\s*)?([A-Z][A-Z0-9_]{2,})\b(?!\s*\()", src):
            qual, field = m.group(1), m.group(2)
            classes = [c for c in item_fields.get(field, []) if stems.get(c) == 1]
            if not classes:
                continue
            cls = qual if qual in classes else owner if owner in classes else classes[0] if len(classes) == 1 and not qual else None
            if cls:
                count(("item", "%s.%s" % (cls, field)))
        for m in re.finditer(r"\b(?:[a-z0-9_]+\.)*([A-Z][A-Za-z0-9_]*)\s*\.\s*tabItems\s*\(\s*\)", src):
            cls = m.group(1)
            if stems.get(cls) != 1:
                continue  # two classes of that name: cannot tell which one this is
            count(("holder", cls))
            if cls in holders and cls not in stack:
                visit(holders[cls][1], cls, stack + (cls,))

    visit(branch, "CreateEvenMoreRecipes", ())
    for key, n in seen.items():
        if n > 1:
            kind, name = key
            ctx.error("tab-twice", "%s %s is listed %d times in the Create tab: NeoForge throws on the second, which (without "
                      "acceptOnce) removes the whole tab from JEI; list it once" % ("holder" if kind == "holder" else "item",
                                                                                      name + (".tabItems()" if kind == "holder" else ""), n),
                      file=ROOT / main, key=name)

    # BlockItem subclasses that take Create's block over
    zf = create_sources()
    if zf is None:
        ctx.warn("tab-blockitem", "Create's sources jar is not in the Gradle cache: the BlockItem takeover check is skipped")
        return
    with zf:
        fixed = fixed_block_item_classes(zf, files.values())
        for f, text in files.items():
            for m in re.finditer(r"\bclass\s+(\w+)\s+extends\s+(\w+)", text):
                if m.group(2) in fixed:
                    cls_body = block(text, text.index("{", m.end()))
                    if not re.search(r"\bregisterBlocks\s*\(", cls_body):
                        ctx.error("tab-blockitem", "%s extends Create's %s, whose constructor fixes the block (%s) so every instance "
                                  "registers itself as that block's item (Item.BY_BLOCK): override registerBlocks(Map<Block, Item>, Item) "
                                  "with an empty body (see TierBeltConnectorItem)" % (m.group(1), m.group(2), fixed[m.group(2)]),
                                  file=ROOT / f, key=m.group(1))


if __name__ == "__main__":
    sys.exit(cli(NAME, run))

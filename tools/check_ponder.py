#!/usr/bin/env python3
"""Checks Ponder scene registrations, structures (.nbt), target components, and Ponder lang keys.

Errors:
  ponder-pkg        a `*/ponder/scenes/*.java` package is missing from tools/gen_ponder_lang.py
                    PONDERS or its `*PonderScenes` holder is not called by KineticPonderScenes
  ponder-nbt        an `addStoryBoard("name", ...)` structure `assets/.../ponder/<name>.nbt` is missing
  ponder-item       a `forComponents(...)` item/block id in a Ponder scene does not exist
  ponder-lang       a Ponder scene `.header` / `.text_N` or tag lang key is missing from en_us.json
Warnings:
  ponder-unused-nbt a `.nbt` file under assets/.../ponder/ is not referenced by any scene

Usage (repo root, standard library only):
    python3 tools/check_ponder.py [--only s] [--changed] [--no-warn]
"""

import re
import sys
from pathlib import Path

from _check_common import ASSETS, JAVA, MOD, ROOT, TOOLS, cli, rel

NAME = "check_ponder"
PREFIXES = ("ponder-",)

PONDER_ASSETS = ASSETS / "ponder"
PKG_ROOT = JAVA / "com/more_recipes/even_more_recipes"


def run(ctx):
    lang = ctx.lang()

    # 1. Cross-check Ponder scene packages vs gen_ponder_lang.py and KineticPonderScenes
    sys.path.insert(0, str(TOOLS))
    import gen_ponder_lang

    listed_dirs = {p.resolve() for p, _ in gen_ponder_lang.PONDERS}
    scene_dirs = sorted({p.parent.parent.resolve() for p in PKG_ROOT.rglob("ponder/scenes/*.java")})
    for d in scene_dirs:
        if d not in listed_dirs:
            ctx.error("ponder-pkg", "%s has ponder/scenes/*.java but is missing from gen_ponder_lang.PONDERS" % rel(d), file=d)

    kinetic_scenes = PKG_ROOT / "kinetic/ponder/KineticPonderScenes.java"
    ks_txt = ctx.java_files().get(rel(kinetic_scenes), "")
    for path, txt in sorted(ctx.java_files().items()):
        if path.endswith("PonderScenes.java") and "KineticPonderScenes" not in path:
            cls = Path(path).stem
            if cls not in ks_txt:
                ctx.error("ponder-pkg", "%s is not called from KineticPonderScenes.java" % cls, file=path)

    # 2. Check gen_ponder_lang scene & tag lang keys exist in en_us.json
    try:
        entries = gen_ponder_lang.scene_entries() + gen_ponder_lang.tag_entries()
    except SystemExit as e:
        ctx.error("ponder-lang", "gen_ponder_lang failed to parse scenes/tags: %s" % e)
        entries = []
    missing_lang = [k for k, _ in entries if k not in lang]
    for k in missing_lang[:15]:
        ctx.error("ponder-lang", "missing Ponder lang key '%s' (run python3 tools/gen_ponder_lang.py)" % k,
                  file=ASSETS / "lang/en_us.json", key=k)
    if len(missing_lang) > 15:
        ctx.error("ponder-lang", "%d more Ponder lang keys missing" % (len(missing_lang) - 15))

    # 3. Parse addStoryBoard("<nbt>", ...) / addStoryBoard(id, "<nbt>", ...) and forComponents(...)
    referenced_nbts = set()
    named = set()  # every quoted path in Ponder code: a structure held in a constant is used too
    # `add(helper, "<nbt>", ...)` is a scene class's own shorthand for it.
    sb_re = re.compile(r'(?:\.addStoryBoard\(\s*(?:[^,"()]+(?:\([^)]*\))?\s*,\s*)?|\badd\(\s*helper\s*,\s*)"([a-z0-9_/]+)"')
    fc_re = re.compile(r'\.forComponents\(([^;]+?)\)\s*\.', re.S)
    id_call_re = re.compile(r'\b(?:id|loc|ResourceLocation\.fromNamespaceAndPath\([^,]+,)\(\s*"([a-z0-9_]+)"\s*\)')
    # Also match simple id("foo")
    simple_id_re = re.compile(r'(?:^|[^a-zA-Z0-9_])id\(\s*"([a-z0-9_]+)"\s*\)')

    for path, txt in sorted(ctx.java_files().items()):
        if "/ponder/" not in path or not path.endswith(".java"):
            continue
        named.update(re.findall(r'"([a-z0-9_]+(?:/[a-z0-9_]+)+)"', txt))
        for m in sb_re.finditer(txt):
            nbt_name = m.group(1)
            referenced_nbts.add(nbt_name)
            nbt_path = PONDER_ASSETS / (nbt_name + ".nbt")
            if not nbt_path.exists():
                ctx.error("ponder-nbt", "storyBoard '%s' references missing structure %s"
                          % (nbt_name, rel(nbt_path)), file=path)

        for m in fc_re.finditer(txt):
            block = m.group(1)
            for im in simple_id_re.finditer(block):
                ident = im.group(1)
                if not ctx.own_item_exists(ident) and ident not in ctx.fluids():
                    ctx.error("ponder-item", "forComponents references nonexistent item/block '%s'" % ident, file=path)

    # 4. Unused .nbt files in assets/createevenmorerecipes/ponder/
    if PONDER_ASSETS.exists():
        on_disk = {
            p.relative_to(PONDER_ASSETS).with_suffix("").as_posix(): p
            for p in sorted(PONDER_ASSETS.rglob("*.nbt"))
        }
        unused = sorted(set(on_disk) - referenced_nbts - named)
        if len(unused) > 10:
            ctx.warn("ponder-unused-nbt", "%d unused Ponder .nbt structure(s) (e.g. %s)"
                     % (len(unused), ", ".join(unused[:5])), file=on_disk[unused[0]], key="ponder-unused")
        else:
            for u in unused:
                ctx.warn("ponder-unused-nbt", "unused Ponder structure ponder/%s.nbt" % u, file=on_disk[u])


if __name__ == "__main__":
    sys.exit(cli(NAME, run))

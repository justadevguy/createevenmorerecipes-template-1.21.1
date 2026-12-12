#!/usr/bin/env python3
"""Checks that JEI categories show translated text, not raw lang keys.

Errors:
  jeitext-title   a Create `CreateRecipeCategory.Builder` is finished with `.build("name", ...)`: that overload uses
                  Create's own namespace, so JEI shows the raw key `create.recipe.name`. Use
                  `.build(ResourceLocation.fromNamespaceAndPath(CreateEvenMoreRecipes.MODID, "name"), ...)`.
  jeitext-heat    `Component.translatable(heat.getTranslationKey())` on a Create `HeatCondition`: its key is relative to
                  Create's lang, so JEI shows `recipe.heat_requirement.heated`. Use
                  `CreateLang.translateDirect(heat.getTranslationKey())`.

Usage (repo root, standard library only):
    python3 tools/check_jei_text.py [--only s] [--changed] [--no-warn]
"""

import re
import sys

from _check_common import cli

NAME = "check_jei_text"
PREFIXES = ("jeitext-",)

BUILD_RAW = re.compile(r'\.build\(\s*"')
HEAT_RAW = re.compile(r'Component\.translatable\(\s*[\w.()]*?[hH]eat[\w.()]*?\.getTranslationKey\(\)\s*\)')


def run(ctx):
    for path, txt in sorted(ctx.java_files().items()):
        if "compat/jei/" not in path:
            continue
        if "CreateRecipeCategory" in txt:
            for m in BUILD_RAW.finditer(txt):
                line = txt.count("\n", 0, m.start()) + 1
                ctx.error("jeitext-title", "%s:%d: `.build(\"...\")` on a CreateRecipeCategory.Builder shows the raw "
                          "key create.recipe.<name>; build with a %s ResourceLocation" % (path, line, "createevenmorerecipes"),
                          file=path)
        for m in HEAT_RAW.finditer(txt):
            line = txt.count("\n", 0, m.start()) + 1
            ctx.error("jeitext-heat", "%s:%d: heat text needs CreateLang.translateDirect(heat.getTranslationKey()), "
                      "Component.translatable shows the raw key" % (path, line), file=path)


if __name__ == "__main__":
    sys.exit(cli(NAME, run))

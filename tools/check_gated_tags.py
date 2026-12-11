#!/usr/bin/env python3
"""Fail if a recipe or Java check accepts other mods' versions of a gated metal.

Steel, Bronze, Cast Iron, Blazesteel, Galvanized Iron, Hardened Steel and Red Alloy sit behind this mod's
progression gates. Other mods (Mekanism, Immersive Engineering, Thermal, Create Big Cannons, ...) add items to
the shared `c:` tags of some of them, so a recipe INPUT must use the private tag
`createevenmorerecipes:gated/<form>/<metal>` (only this mod's items; pack makers may extend it by datapack).
Our items stay in the `c:` tags, and recipe RESULTS may keep `c:` tags.

Checks every recipe under data/*/recipe/ (ingredient side only) and every Java `fromNamespaceAndPath("c", ...)`.
Also checks that each gated tag a recipe uses exists. Exit 1 on a violation.
"""
import json
import re
import sys
from pathlib import Path

ROOT = Path(__file__).resolve().parent.parent
RES = ROOT / "src" / "main" / "resources"
METALS = "steel|bronze|cast_iron|titanium|blazesteel|galvanized_iron|hardened_steel|red_alloy|wrought_iron|pewter|babbitt_metal|brazing_alloy|silicon_bronze|spring_steel|tool_steel|ferrosilicon|nichrome|invar|constantan|titanium_carbide|ductile_iron|gunmetal|stainless_steel"
FORMS = "ingots|plates|nuggets|rods|wires|gears|bolts|springs|bushings|flanges|storage_blocks|dusts"
COMMON = re.compile(r"^#?c:(%s)/(%s)$" % (FORMS, METALS))
GATED = re.compile(r"^#?createevenmorerecipes:gated/([a-z_]+)/([a-z_]+)$")
JAVA = re.compile(r'fromNamespaceAndPath\(\s*"c"\s*,\s*"(%s)/(%s)"' % (FORMS, METALS))
OUTPUT_KEYS = {"result", "results", "tag_results"}


def walk(node, path, found):
    if isinstance(node, dict):
        for k, v in node.items():
            if k not in OUTPUT_KEYS:
                walk(v, path, found)
    elif isinstance(node, list):
        for v in node:
            walk(v, path, found)
    elif isinstance(node, str):
        found.append(node)


def main():
    errors = []
    for f in sorted(RES.glob("data/*/recipe/**/*.json")):
        strings = []
        try:
            walk(json.loads(f.read_text()), f, strings)
        except json.JSONDecodeError as e:
            errors.append(f"{f.relative_to(ROOT)}: bad JSON ({e})")
            continue
        for s in strings:
            if COMMON.match(s):
                errors.append(f"{f.relative_to(ROOT)}: input uses {s}; use createevenmorerecipes:gated/{s.split(':', 1)[1]}")
            m = GATED.match(s)
            if m and not (RES / f"data/createevenmorerecipes/tags/item/gated/{m[1]}/{m[2]}.json").exists():
                errors.append(f"{f.relative_to(ROOT)}: tag {s} does not exist (add tags/item/gated/{m[1]}/{m[2]}.json)")
    for f in sorted((ROOT / "src" / "main" / "java").rglob("*.java")):
        for i, line in enumerate(f.read_text().splitlines(), 1):
            if JAVA.search(line):
                errors.append(f"{f.relative_to(ROOT)}:{i}: c: tag of a gated metal; use the createevenmorerecipes gated/ tag")
    for e in errors:
        print(e)
    print(f"check_gated_tags: {len(errors)} problem(s)")
    return 1 if errors else 0


if __name__ == "__main__":
    sys.exit(main())

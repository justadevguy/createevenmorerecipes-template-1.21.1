#!/usr/bin/env python3
"""Fail if a recipe or Java check accepts other mods' versions of a gated metal.

Steel, Bronze, Forged Bronze, Cast Iron, Blazesteel, Galvanized Iron, Hardened Steel, Titanium and Red Alloy
(and the other METALS below) sit behind this mod's progression gates. Other mods (Mekanism, Immersive Engineering,
Thermal, Create Big Cannons, ...) add items to the shared `c:` tags of some of them, so a recipe INPUT must use
the private tag `createevenmorerecipes:gated/<form>/<metal>` (only this mod's items; pack makers may extend it
by datapack). Our items stay in the `c:` tags, and recipe RESULTS may keep `c:` tags.

Any other `c:<form>/<metal>` input must be listed in UNGATED (a metal other mods may supply freely, e.g. iron or
brass); an unlisted name fails, so a new metal form cannot slip past the gate by being left off METALS.

Checks every recipe under data/*/recipe/ (ingredient side only) and every Java `fromNamespaceAndPath("c", ...)`.
Also checks that each gated tag a recipe uses exists.

Usage (repo root, standard library only):  python3 tools/check_gated_tags.py [--only s] [--changed] [--no-warn]

Errors: gated-tag
"""
import re
import sys
from pathlib import Path

from _check_common import RES, cli

NAME = "check_gated_tags"
PREFIXES = ("gated-tag",)  # finding ids this check emits (stale-allowlist detection)
METALS = "steel|bronze|forged_bronze|cast_iron|titanium|blazesteel|galvanized_iron|hardened_steel|red_alloy|calloy|wrought_iron|pewter|babbitt_metal|brazing_alloy|silicon_bronze|spring_steel|tool_steel|ferrosilicon|nichrome|invar|constantan|titanium_carbide|ductile_iron|gunmetal|stainless_steel|carbon_steel|fortified_steel|cryosteel|electrical_steel|weathering_steel|armour_steel|white_iron|silal"
sys.path.insert(0, str(Path(__file__).resolve().parent / "tables"))
from metals_table import METALS as TABLE_METALS  # noqa: E402
METALS = "|".join([METALS, *(m["id"] for m in TABLE_METALS)])
# Names a foreign mod may fill in a c: form without a gate. Anything else under a metal form fails the check.
UNGATED = {"iron", "copper", "gold", "lead", "tin", "zinc", "nickel", "silver", "aluminum", "uranium", "osmium",
           "brass", "electrum", "obsidian", "redstone", "wooden", "blaze", "fiberglass"}
FORMS = "ingots|plates|nuggets|rods|wires|gears|bolts|springs|bushings|flanges|storage_blocks|dusts|washers|lock_washers|shims|circlips|screws|hex_nuts|blind_rivets|ferrules|studs|threaded_rods|staples|cotter_pins|hooks_and_eyes|bevel_gears|worm_gears|helical_gears|racks|sprockets|piston_rings|collars|roller_bearings|thrust_bearings"
COMMON = re.compile(r"^#?c:(%s)/(%s)$" % (FORMS, METALS))
GENERIC = re.compile(r"^#?c:(%s)/([a-z_]+)$" % FORMS)
GATED = re.compile(r"^#?createevenmorerecipes:gated/([a-z_]+)/([a-z_]+)$")
JAVA = re.compile(r'fromNamespaceAndPath\(\s*"c"\s*,\s*"(%s)/([a-z_]+)"' % FORMS)


def unknown_metal(form, name):
    """True for a c: metal form name that is neither gated nor on the UNGATED list (raw_* storage blocks are ungated)."""
    return name not in UNGATED and not name.startswith("raw_") and not re.fullmatch(METALS, name)


OUTPUT_KEYS = {"result", "results", "tag_results"}


def input_strings(node, found):
    if isinstance(node, dict):
        for k, v in node.items():
            if k not in OUTPUT_KEYS:
                input_strings(v, found)
    elif isinstance(node, list):
        for v in node:
            input_strings(v, found)
    elif isinstance(node, str):
        found.append(node)


def run(ctx):
    for f in ctx.json_files():
        parts = f.relative_to(RES).parts
        if parts[0] != "data" or len(parts) < 4 or parts[2] != "recipe":
            continue
        strings = []
        input_strings(ctx.load(f), strings)
        for s in strings:
            if COMMON.match(s):
                ctx.error("gated-tag", f"input uses {s}; use createevenmorerecipes:gated/{s.split(':', 1)[1]}", file=f)
            g = GENERIC.match(s)
            if g and unknown_metal(g[1], g[2]):
                ctx.error("gated-tag", f"input uses {s}, a metal form that is neither gated nor in UNGATED (add it to METALS or UNGATED in tools/check_gated_tags.py)", file=f)
            m = GATED.match(s)
            if m and not ctx.has_file(RES / f"data/createevenmorerecipes/tags/item/gated/{m[1]}/{m[2]}.json"):
                ctx.error("gated-tag", f"tag {s} does not exist (add tags/item/gated/{m[1]}/{m[2]}.json)", file=f)
    for path, text in ctx.java_files().items():
        for j in JAVA.finditer(text):
            if COMMON.match(f"c:{j[1]}/{j[2]}") or unknown_metal(j[1], j[2]):
                line = text.count("\n", 0, j.start()) + 1
                ctx.error("gated-tag", f"line {line}: c:{j[1]}/{j[2]} is a gated metal or unlisted; use the createevenmorerecipes gated/ tag or add it to UNGATED", file=path)


if __name__ == "__main__":
    sys.exit(cli(NAME, run))

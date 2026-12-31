#!/usr/bin/env python3
"""Checks mod version, dependency ranges, and template placeholders across gradle.properties and neoforge.mods.toml.

Errors:
  ver-props       `mod_id` disagrees with _check_common.MOD or mixin config file; `mod_version` is
                  not semver; invalid Maven version range syntax
  ver-create-cap  `create_version_range` upper bound widened past `[6.0.10,6.1)` (mixins target Create internals)
  ver-toml        unresolved `${...}` placeholder in neoforge.mods.toml, or wrong dependency types
                  (Create, JEI, TaCZ, NeoForge, Minecraft must be `required`; Sable must be `optional`)
  ver-conflict    a leftover git merge conflict marker in any tracked or new file
Warnings:
  ver-changelog   if a CHANGELOG* file exists at repo root, `mod_version` is missing from it

Usage (repo root, standard library only):
    python3 tools/check_version.py [--only s] [--changed] [--no-warn]
"""

import re
import subprocess
import sys

from _check_common import MOD, RES, ROOT, cli

NAME = "check_version"
PREFIXES = ("ver-",)

# Built from repeats so that this file never matches itself.
CONFLICT_RE = r"^(<{7}|>{7}|\|{7})( |$)"

RANGE_RE = re.compile(r"^[\[(][0-9A-Za-z._+-]*(?:,[0-9A-Za-z._+-]*)?[\])]$")


def parse_properties(path):
    props = {}
    for line in path.read_text(encoding="utf-8").splitlines():
        s = line.strip()
        if not s or s.startswith("#") or "=" not in s:
            continue
        k, v = s.split("=", 1)
        props[k.strip()] = v.strip()
    return props


def check_conflict_markers(ctx):
    """A version bump after `git merge main` has committed `<<<<<<<` lines before (they reached main)."""
    found = subprocess.run(["git", "grep", "--untracked", "-nIE", CONFLICT_RE], cwd=ROOT, capture_output=True, text=True)
    if found.returncode not in (0, 1):  # 1 = no match
        ctx.warn("ver-conflict", "git grep failed, conflict markers not checked: %s" % found.stderr.strip())
        return
    for hit in found.stdout.splitlines():
        path, lineno = hit.split(":", 2)[:2]
        ctx.error("ver-conflict", "merge conflict marker on line %s" % lineno, file=ROOT / path)


def run(ctx):
    check_conflict_markers(ctx)
    gp = ROOT / "gradle.properties"
    toml = ROOT / "src/main/templates/META-INF/neoforge.mods.toml"
    if not gp.exists() or not toml.exists():
        ctx.error("ver-props", "missing gradle.properties or neoforge.mods.toml")
        return

    props = parse_properties(gp)
    mod_id = props.get("mod_id", "")
    if mod_id != MOD:
        ctx.error("ver-props", "gradle.properties mod_id=%r disagrees with _check_common.MOD=%r" % (mod_id, MOD), file=gp)

    mixin_cfg = RES / ("%s.mixins.json" % mod_id)
    if not mixin_cfg.exists():
        ctx.error("ver-props", "mixin config %s does not exist" % mixin_cfg.name, file=gp)

    ver = props.get("mod_version", "")
    if not re.fullmatch(r"\d+\.\d+\.\d+(?:[-+][\w.]+)?", ver):
        ctx.error("ver-props", "mod_version=%r is not semver (expected X.Y.Z)" % ver, file=gp)

    # Check all *_version_range entries in gradle.properties
    for k, v in sorted(props.items()):
        if k.endswith("_version_range") and not RANGE_RE.fullmatch(v):
            ctx.error("ver-props", "%s=%r is not a valid Maven/NeoForge version range" % (k, v), file=gp)

    # Enforce Create version cap [...,6.1) per CLAUDE.md
    cr = props.get("create_version_range", "")
    m_cr = re.fullmatch(r"[\[(][^,]*,([^)\]]+)[\])]", cr)
    if not m_cr:
        ctx.error("ver-create-cap", "create_version_range=%r must have an upper bound capped at 6.1)" % cr, file=gp)
    else:
        upper = m_cr.group(1).strip()
        parts = [int(p) for p in re.findall(r"\d+", upper)[:2]]
        if not parts or parts > [6, 1] or (parts == [6, 1] and cr.endswith("]")):
            ctx.error("ver-create-cap", "create_version_range=%r widens upper bound beyond [6.0.10,6.1)" % cr, file=gp)

    # Check neoforge.mods.toml placeholders & dependency requirements
    toml_txt = toml.read_text(encoding="utf-8")
    for ph in sorted(set(re.findall(r"\$\{([A-Za-z0-9_.-]+)\}", toml_txt))):
        if ph not in props:
            ctx.error("ver-toml", "neoforge.mods.toml references ${%s}, which is missing from gradle.properties" % ph, file=toml)

    if 'config="${mod_id}.mixins.json"' not in toml_txt and ('config="%s.mixins.json"' % MOD) not in toml_txt:
        ctx.error("ver-toml", "neoforge.mods.toml does not declare ${mod_id}.mixins.json", file=toml)

    # Parse [[dependencies.*]] blocks
    dep_blocks = re.split(r"(?m)^\[\[dependencies\.[^\]]+\]\]", toml_txt)[1:]
    deps = {}
    for blk in dep_blocks:
        mid = re.search(r'^\s*modId\s*=\s*"([^"]+)"', blk, re.M)
        typ = re.search(r'^\s*type\s*=\s*"([^"]+)"', blk, re.M)
        if mid and typ:
            deps[mid.group(1)] = typ.group(1).lower()

    for req in ("neoforge", "minecraft", "create", "jei", "tacz"):
        if deps.get(req) != "required":
            ctx.error("ver-toml", "dependency '%s' must have type=\"required\" in neoforge.mods.toml (got %r)"
                      % (req, deps.get(req)), file=toml)
    if deps.get("sable") != "optional":
        ctx.error("ver-toml", "dependency 'sable' must have type=\"optional\" in neoforge.mods.toml (got %r)"
                  % deps.get("sable"), file=toml)

    # Optional CHANGELOG check if one exists
    for ch in sorted(ROOT.glob("CHANGELOG*")):
        if ch.is_file() and ver and ver not in ch.read_text(encoding="utf-8", errors="replace"):
            ctx.warn("ver-changelog", "%s does not mention current mod_version %s" % (ch.name, ver), file=ch)


if __name__ == "__main__":
    sys.exit(cli(NAME, run))

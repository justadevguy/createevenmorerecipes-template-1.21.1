#!/usr/bin/env python3
"""Audit of the Frontier + Workshop expansion (`guide/systems/frontier-workshop.md`), standard library only.

Usage (repo root):  python3 tools/check_frontier2.py [--only s] [--changed] [--no-warn]

Errors:
  f2-advancement  an advancement of `advancement/frontier2/` has a missing parent, a parent cycle, no title or description lang key, or
                  an icon without an item model; the root is missing
  f2-coverage     an item of the item tag `frontier2_items` that is no criterion of any frontier2 advancement (stairs, slabs and planking
                  are allowed: their full block is)
  f2-ponder       a machine of the update (item tag entries ending in bench, wheel, tank, walk, chipper, planer, dresser) has no scene
                  registered in `frontier2/ponder/Frontier2PonderScenes.java` or is missing from `Frontier2PonderTags.java`
"""
import re
import sys

from _check_common import ASSETS, DATA, MOD, ROOT, cli, own  # noqa: F401

NAME = "check_frontier2"
PREFIXES = ("f2-",)

ADV = DATA / "advancement" / "frontier2"
TAG = DATA / "tags" / "item" / "frontier2_items.json"
PONDER = "src/main/java/com/more_recipes/even_more_recipes/frontier2/ponder/"
MACHINE_SUFFIX = ("_bench", "_wheel", "_tank", "_walk", "_chipper", "_planer", "_dresser", "_press", "_loom", "_extractor", "_drum")
SOFT_SUFFIX = ("_stairs", "_slab", "_planking")


def check_advancements(ctx):
    advs = {}
    for f in sorted(ADV.glob("*.json")):
        data = ctx.load(f)
        if data:
            advs[f.stem] = data
    if "root" not in advs:
        ctx.error("f2-advancement", "advancement frontier2/root is missing")
    lang = ctx.lang()
    covered = set()
    for aid, data in advs.items():
        parent = data.get("parent")
        seen, cur = {aid}, parent
        while cur:
            name = own(cur)
            name = name.split("/")[-1] if name else None
            if name not in advs:
                ctx.error("f2-advancement", "%s: parent %s does not exist" % (aid, cur))
                break
            if name in seen:
                ctx.error("f2-advancement", "%s: parent cycle through %s" % (aid, name))
                break
            seen.add(name)
            cur = advs[name].get("parent")
        for part in ("title", "description"):
            key = "advancements.%s.frontier2.%s.%s" % (MOD, aid, part)
            if key not in lang:
                ctx.error("f2-advancement", "%s: lang key %s is missing" % (aid, key))
        icon = data["display"]["icon"]["id"].split(":")[1]
        if not (ASSETS / "models/item" / (icon + ".json")).exists():
            ctx.error("f2-advancement", "%s: icon %s has no item model" % (aid, icon))
        for crit in data["criteria"].values():
            cond = crit.get("conditions", {})
            for entry in cond.get("items", []):
                covered.add(str(entry.get("items", "")).split(":")[-1])
            for entry in cond.get("location", []):
                covered.add(str(entry.get("block", "")).split(":")[-1])
    tag = ctx.load(TAG) or {"values": []}
    for value in tag["values"]:
        name = value.split(":")[-1]
        if name not in covered and not name.endswith(SOFT_SUFFIX):
            ctx.error("f2-coverage", "%s is in frontier2_items but no frontier2 advancement asks for it" % name)


def check_ponder(ctx):
    scenes = ROOT / PONDER / "Frontier2PonderScenes.java"
    tags = ROOT / PONDER / "Frontier2PonderTags.java"
    if not scenes.exists() or not tags.exists():
        ctx.error("f2-ponder", "frontier2/ponder/Frontier2PonderScenes.java or Frontier2PonderTags.java is missing")
        return
    stext, ttext = scenes.read_text(), tags.read_text()
    tag = ctx.load(TAG) or {"values": []}
    for value in tag["values"]:
        name = value.split(":")[-1]
        base = re.sub(r"^(calloy_|compressed_|supercompressed_)", "", name)
        if base.endswith(MACHINE_SUFFIX) and base == name:
            if '"%s"' % name not in stext:
                ctx.error("f2-ponder", "machine %s has no scene registered in Frontier2PonderScenes" % name)
            if '"%s"' % name not in ttext:
                ctx.error("f2-ponder", "machine %s is missing from Frontier2PonderTags" % name)


def run(ctx):
    check_advancements(ctx)
    check_ponder(ctx)


if __name__ == "__main__":
    sys.exit(cli(NAME, run))

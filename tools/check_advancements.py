#!/usr/bin/env python3
"""Checks advancement parent cycles, criterion/reward/trigger references, and machine progression coverage.

Complements `check_lang.py` (which already checks advancement display `translate` keys and missing
`createevenmorerecipes:` parent files).

Errors:
  adv-cycle     a cycle in advancement `parent` links
  adv-ref       an own item, block, tag, or custom trigger referenced in an advancement does not exist
Warnings:
  adv-coverage  registered machine blocks (with BlockEntities) never mentioned in any advancement
                criterion, icon, or advancement tag (grouped by Java package)

Usage (repo root, standard library only):
    python3 tools/check_advancements.py [--only s] [--changed] [--no-warn]
"""

import re
import sys

from _check_common import DATA, MOD, cli, own, walk

NAME = "check_advancements"
PREFIXES = ("adv-",)


def run(ctx):
    adv_dir = DATA / "advancement"
    if not adv_dir.exists():
        return

    parents = {}
    referenced_items = set()
    referenced_blocks = set()
    jlit = ctx.java_literals()
    jtxt = ctx.java_text()

    adv_files = sorted(adv_dir.rglob("*.json"))
    all_ids = {p.relative_to(adv_dir).with_suffix("").as_posix() for p in adv_files}
    # TaCZ gunpack index entries (guns, ammo, attachments) are valid own item ids without models/item/*.json
    tacz_ids = {p.stem for sub in ("guns", "ammo", "attachments") for p in (DATA / "index" / sub).glob("*.json")} if (DATA / "index").exists() else set()

    def item_exists(ident):
        return ctx.own_item_exists(ident) or ident in tacz_ids

    for p in adv_files:
        aid = p.relative_to(adv_dir).with_suffix("").as_posix()
        data = ctx.load(p)
        if not isinstance(data, dict):
            continue

        parent = data.get("parent")
        if isinstance(parent, str):
            pid = own(parent)
            if pid:
                parents[aid] = pid

        # Check icon id
        icon = (data.get("display") or {}).get("icon")
        if isinstance(icon, dict) and isinstance(icon.get("id"), str):
            ident = own(icon["id"])
            if ident:
                referenced_items.add(ident)
                if not item_exists(ident):
                    ctx.error("adv-ref", "advancement icon '%s' does not exist" % icon["id"], file=p)

        # Check criteria triggers and item/tag/block conditions
        criteria = data.get("criteria")
        if isinstance(criteria, dict):
            for cname, crit in criteria.items():
                if not isinstance(crit, dict):
                    continue
                trig = crit.get("trigger")
                if isinstance(trig, str):
                    tid = own(trig)
                    if tid and tid not in jlit:
                        ctx.error("adv-ref", "criterion '%s' uses unknown own trigger '%s'" % (cname, trig), file=p)
                cond = crit.get("conditions") or {}
                for path, node in walk(cond):
                    if not isinstance(node, str) or not path:
                        continue
                    key = path[-1]
                    if key == "block" or (len(path) >= 2 and path[-2] == "blocks") or (key == "tag" and "block" in str(path)):
                        ident = own(node)
                        if ident:
                            referenced_blocks.add(ident)
                            if ident not in ctx.blockstates() and ident not in ctx.tags("block"):
                                ctx.error("adv-ref", "criterion '%s' references missing block/tag '%s'" % (cname, node), file=p)
                    elif key == "items":
                        if node.startswith("#"):
                            tid = own(node[1:])
                            if tid and tid not in ctx.tags("item"):
                                ctx.error("adv-ref", "criterion '%s' references missing item tag '%s'" % (cname, node), file=p)
                        else:
                            ident = own(node)
                            if ident:
                                referenced_items.add(ident)
                                if not item_exists(ident):
                                    ctx.error("adv-ref", "criterion '%s' references missing item '%s'" % (cname, node), file=p)
                    elif key == "tag" and isinstance(node, str):
                        tid = own(node)
                        if tid and tid not in ctx.tags("item") and tid not in ctx.tags("block"):
                            ctx.error("adv-ref", "criterion '%s' references missing tag '%s'" % (cname, node), file=p)
        # Also walk list items under "items": ["createevenmorerecipes:..."]
        for path, node in walk(data.get("criteria") or {}):
            if isinstance(node, list) and path and path[-1] == "items":
                for x in node:
                    if isinstance(x, str):
                        ident = own(x)
                        if ident:
                            referenced_items.add(ident)
                            if not item_exists(ident):
                                ctx.error("adv-ref", "criterion references missing item '%s'" % x, file=p)

        # Check rewards.recipes if present
        rewards = data.get("rewards") or {}
        for rec in rewards.get("recipes") or []:
            rid = own(rec)
            if rid and not (DATA / "recipe" / (rid + ".json")).exists():
                ctx.error("adv-ref", "reward recipe '%s' does not exist" % rec, file=p)

    # Parent cycle detection
    for aid in sorted(parents):
        seen = []
        cur = aid
        while cur in parents:
            if cur in seen:
                ctx.error("adv-cycle", "advancement parent cycle: %s" % " -> ".join(seen[seen.index(cur):] + [cur]))
                break
            seen.append(cur)
            cur = parents[cur]

    # Collect items covered indirectly via item tags referenced by advancements
    # Plus the main refinery advancement tags
    covered = referenced_items | referenced_blocks
    for path, data in [(p, ctx.load(p)) for p in adv_files]:
        if not isinstance(data, dict):
            continue
        for _, node in walk(data.get("criteria") or {}):
            if isinstance(node, str):
                tag_id = own(node[1:]) if node.startswith("#") else None
                if tag_id and tag_id in ctx.tags("item"):
                    tdata = ctx.load(DATA / "tags/item" / (tag_id + ".json")) or {}
                    for v in tdata.get("values") or []:
                        s = v.get("id") if isinstance(v, dict) else v
                        if isinstance(s, str) and own(s):
                            covered.add(own(s))

    # Progression coverage: registered BE blocks (via BlockEntityType.Builder.of) grouped by package
    field_to_bid = {}
    for path, txt in ctx.java_files().items():
        for m in re.finditer(r'(\w+)\s*=\s*[A-Z_]*BLOCKS\.register\w*\(\s*"([a-z0-9_]+)"', txt):
            field_to_bid[m.group(1)] = (m.group(2), path)

    be_by_pkg = {}
    for path, txt in ctx.java_files().items():
        pkg = path.split("even_more_recipes/", 1)[-1].split("/", 1)[0]
        for m in re.finditer(r'BlockEntityType\.Builder\.of\s*\([^;]+?\.build\(', txt, re.S):
            for fm in re.findall(r'\b([A-Z][A-Z0-9_]{2,})(?:\.get\(\))?', m.group(0)):
                if fm in field_to_bid:
                    bid, _ = field_to_bid[fm]
                    if bid.endswith(("_lane", "_part", "_top", "_controller")):
                        continue
                    if bid not in covered:
                        be_by_pkg.setdefault(pkg, set()).add(bid)

    for bid, path in ctx.kit_blocks().items():
        if bid not in covered:
            be_by_pkg.setdefault(path.split("even_more_recipes/", 1)[-1].split("/", 1)[0], set()).add(bid)

    for pkg, bids in sorted(be_by_pkg.items()):
        sample = ", ".join(sorted(bids)[:5])
        ctx.warn("adv-coverage", "%s: %d BE block(s) not referenced by any advancement (e.g. %s)"
                 % (pkg, len(bids), sample), key="adv-cov-" + pkg)


if __name__ == "__main__":
    sys.exit(cli(NAME, run))

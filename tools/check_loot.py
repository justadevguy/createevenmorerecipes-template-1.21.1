#!/usr/bin/env python3
"""Checks block mineable tags, tool-tier tags, explosion survival, and loot-drop consistency.

Does not duplicate `check_assets.py` (which already checks that every non-technical block has a loot
table and that every dropped item has an item model).

Warnings:
  loot-mineable       a non-fluid, droppable block (from blockstates) is in no `minecraft:mineable/*` tag
  loot-tag-ref        a `data/minecraft/tags/block/` tag lists an own block with no blockstate
  loot-explosion      a block loot table lacks `minecraft:survives_explosion` (or `explosion_decay`)
  loot-drop-mismatch  a single-entry block loot table drops an item different from its expected drop

Usage (repo root, standard library only):
    python3 tools/check_loot.py [--only s] [--changed] [--no-warn]
"""

import re
import sys

from _check_common import DATA, MOD, RES, cli, own, walk
from check_assets import FLUID_BLOCKS, NO_LOOT

NAME = "check_loot"
PREFIXES = ("loot-",)

SKIP_MINEABLE = set(FLUID_BLOCKS) | set(NO_LOOT)
# Glass / candle / chime blocks deliberately breakable by hand without a preferred tool
HAND_BREAK_SUFFIXES = ("_glass", "_glass_pane", "_candle", "_chimes")


def _tag_members(ctx, path):
    data = ctx.load(path)
    out = set()
    for v in (data or {}).get("values", []):
        s = v.get("id") if isinstance(v, dict) else v
        if isinstance(s, str):
            ident = own(s)
            if ident:
                out.add(ident)
    return out


def run(ctx):
    bs = ctx.blockstates()

    # 1. minecraft:mineable/* coverage
    mineable = set()
    mineable_dir = RES / "data/minecraft/tags/block/mineable"
    if mineable_dir.exists():
        for p in sorted(mineable_dir.glob("*.json")):
            mineable |= _tag_members(ctx, p)

    for ident in sorted(bs - SKIP_MINEABLE):
        if ident.endswith(HAND_BREAK_SUFFIXES):
            continue
        if ident not in mineable:
            ctx.warn("loot-mineable", "block '%s' is not in any minecraft:mineable/* tag" % ident,
                     file=RES / "assets" / MOD / "blockstates" / (ident + ".json"), key=ident)

    # 2. Validate own entries in data/minecraft/tags/block/**/*.json (mineable & needs_*_tool)
    mc_block_tags = RES / "data/minecraft/tags/block"
    if mc_block_tags.exists():
        for p in sorted(mc_block_tags.rglob("*.json")):
            for ident in sorted(_tag_members(ctx, p)):
                if ident not in bs:
                    ctx.warn("loot-tag-ref", "minecraft block tag %s lists '%s', which has no blockstate"
                             % (p.relative_to(mc_block_tags).as_posix(), ident), file=p, key=ident)

    # 3. Loot table explosion survival and drop identity
    loot_dir = DATA / "loot_table/blocks"
    if not loot_dir.exists():
        return
    for p in sorted(loot_dir.glob("*.json")):
        bid = p.stem
        data = ctx.load(p)
        if not isinstance(data, dict):
            continue
        pools = data.get("pools") or []
        if not pools:
            continue
        txt_nodes = [node for _, node in walk(data) if isinstance(node, str)]
        if "minecraft:survives_explosion" not in txt_nodes and "minecraft:explosion_decay" not in txt_nodes:
            if not any("silk_touch" in s for s in txt_nodes):
                ctx.warn("loot-explosion", "block loot table lacks minecraft:survives_explosion", file=p, key=bid)

        # Single simple item drop mismatch check
        if len(pools) == 1:
            entries = pools[0].get("entries") or []
            if len(entries) == 1 and isinstance(entries[0], dict) and entries[0].get("type") == "minecraft:item":
                dropped = own(entries[0].get("name", ""))
                if dropped:
                    m_pipe = re.fullmatch(r"(.+)_(?:encased|glass)_fluid_pipe", bid)
                    expected = (m_pipe.group(1) + "_fluid_pipe") if m_pipe else bid
                    if dropped != expected and not bid.endswith(("_crop", "_ore", "_top", "_leaves", "_bush", "_plant")):
                        ctx.warn("loot-drop-mismatch", "block '%s' drops '%s' (expected '%s')" % (bid, dropped, expected),
                                 file=p, key=bid)


if __name__ == "__main__":
    sys.exit(cli(NAME, run))

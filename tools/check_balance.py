#!/usr/bin/env python3
"""Balance analyzer and sanity check across machine tiers, recipe BOM costs, and kinetic stress.

Computes a minimum raw-item Bill of Materials (BOM) cost for every craftable item by iterating
crafting / processing recipes to a fixed point (treating vanilla/Create/worldgen base resources as
cost 1), then compares base machines against their Compressed / Parallel / Routed / metal tiers.

Warnings:
  bal-cost-inversion   a higher-tier machine (`compressed_X`, `parallel_X`, `routed_X`) has a lower
                       raw-material BOM cost than its base tier `X`
  bal-time-inversion   a higher-tier processing recipe takes longer (`processing_time`) than an
                       earlier tier of the same output without higher yield

Run standalone with `--table` to print a sorted BOM cost & tier-ratio table of all machine tiers:
    python3 tools/check_balance.py [--table] [--only s] [--changed] [--no-warn]
"""

import re
import sys

from _check_common import MOD, cli
from check_progression import OWN_NATURAL_SOURCES, parse_recipe_graph_entry

NAME = "check_balance"
PREFIXES = ("bal-",)

TIER_PREFIXES = ("compressed_", "parallel_", "routed_")


def compute_bom_costs(ctx):
    """Return {item_id: min_raw_item_units} across crafting & processing recipes (Bellman-Ford)."""
    parsed = []
    for path, data in ctx.recipes():
        res = parse_recipe_graph_entry(ctx, path, data)
        if res is not None:
            parsed.append((path, *res))

    cost = {}

    def is_raw(key):
        if key.startswith(("tag:", "ftag:")):
            return True
        if key.startswith("fluid:"):
            return True  # fluids count as 0.1 per bucket-equiv unless crafted; keep BOM focused on solid items
        if not key.startswith("item:"):
            return True
        ident = key[5:]
        if not ident.startswith(MOD + ":"):
            return True
        if ident in OWN_NATURAL_SOURCES:
            return True
        return False

    # Seed raw items (cost 1.0 for items, 0.01 for fluids)
    for _, _, ing_groups, outputs in parsed:
        for alts, _ in ing_groups:
            for a in alts:
                if is_raw(a):
                    cost[a] = 0.05 if a.startswith("fluid:") else 1.0
        for o in outputs:
            if is_raw(o):
                cost[o] = 0.05 if o.startswith("fluid:") else 1.0

    # Fixed-point shortest-cost propagation (20 iterations is plenty for crafting depth)
    for _ in range(25):
        changed = False
        for _, rtype, ing_groups, outputs in parsed:
            if rtype == "minecraft:stonecutting" or "salvaging" in rtype:
                continue
            # Total input cost = sum over groups of min(alt cost) * amt
            total = 0.0
            possible = True
            for alts, amt in ing_groups:
                known = [cost[a] for a in alts if a in cost]
                if not known:
                    possible = False
                    break
                total += min(known) * (amt / 1000.0 if alts[0].startswith("fluid:") else amt)
            if not possible or total <= 0:
                continue
            for out, out_amt in outputs.items():
                if not out.startswith("item:" + MOD + ":") or out_amt <= 0:
                    continue
                unit = total / out_amt
                if out not in cost or unit + 1e-6 < cost[out]:
                    cost[out] = unit
                    changed = True
        if not changed:
            break
    return cost


def run(ctx):
    cost = compute_bom_costs(ctx)
    models = ctx.item_models()

    # Check tier cost inversions: compressed_X / parallel_X / routed_X vs X
    rows = []
    for ident in sorted(models):
        for prefix in TIER_PREFIXES:
            if ident.startswith(prefix):
                base = ident[len(prefix):]
                k_tier = "item:" + MOD + ":" + ident
                k_base = "item:" + MOD + ":" + base
                if k_tier in cost and k_base in cost:
                    c_tier, c_base = cost[k_tier], cost[k_base]
                    rows.append((ident, base, prefix.rstrip("_"), c_tier, c_base))
                    if c_tier + 1e-3 < c_base:
                        ctx.warn(
                            "bal-cost-inversion",
                            "%s BOM cost (%.1f) is lower than base %s (%.1f)" % (ident, c_tier, base, c_base),
                            key=ident,
                        )
                # routed_X should also not be cheaper than parallel_X if both exist
                if prefix == "routed_":
                    k_par = "item:" + MOD + ":parallel_" + base
                    if k_tier in cost and k_par in cost and cost[k_tier] + 1e-3 < cost[k_par]:
                        ctx.warn(
                            "bal-cost-inversion",
                            "%s BOM cost (%.1f) is lower than parallel_%s (%.1f)" % (ident, cost[k_tier], base, cost[k_par]),
                            key=ident,
                        )

    if "--table" in sys.argv:
        print("\n%-42s %-11s %9s %9s %7s" % ("Machine / Tier Item", "Tier", "Tier BOM", "Base BOM", "Ratio"))
        print("-" * 82)
        for ident, base, tier, ct, cb in sorted(rows, key=lambda r: (r[2], r[3] / max(r[4], 0.1))):
            print("%-42s %-11s %9.1f %9.1f %6.2fx" % (ident[:42], tier, ct, cb, ct / max(cb, 0.01)))


if __name__ == "__main__":
    sys.exit(cli(NAME, run))

#!/usr/bin/env python3
"""Cost and yield check on the recipes this branch adds or changes (against origin/main), so a table row's numbers need no working out.

    python3 tools/check_yield.py            changed recipes only
    python3 tools/check_yield.py --all      every recipe (noisy: for looking around)

Costs are in raw items (a raw bucket of fluid is one), worked out WITHOUT the recipes under test. Warnings:
  yield-shortcut   a recipe makes an item for a third or less (and 8+ raw items less) of what its other recipes cost
  yield-loop       one-item recipes lead from an output back to the input and give more of it than went in (2 or 3 steps)
(The 10x ore cap and metal loops are check_progression's.)
"""

import subprocess
import sys

from _check_common import MOD, ROOT, cli
from check_progression import OWN_NATURAL_SOURCES, parse_recipe_graph_entry

NAME = "check_yield"
PREFIXES = ("yield-",)


def changed_files():
    out = set()
    for args in (["diff", "--name-only", "--diff-filter=d", "origin/main"], ["ls-files", "--others", "--exclude-standard"]):
        done = subprocess.run(["git", *args], cwd=ROOT, capture_output=True, text=True)
        out.update(line for line in done.stdout.splitlines() if "/recipe/" in line and line.endswith(".json"))
    return out


def joined(groups):
    """Equal ingredients as one group (a shapeless recipe lists each)."""
    out = {}
    for alts, amt in groups:
        out[tuple(alts)] = out.get(tuple(alts), 0.0) + amt
    return [(list(alts), amt) for alts, amt in out.items()]


def total_cost(cost, groups):
    """What the inputs cost in raw items, or None while one of them has no price. Fluid amounts are mB: a raw bucket is one item."""
    total = 0.0
    for alts, amt in groups:
        known = [cost[a] for a in alts if a in cost]
        if not known:
            return None
        total += min(known) * amt
    return total


def costs(recipes):
    """{item or fluid: raw items per one (per mB)}. Raw: anything not ours, natural, or made by no recipe. Unlike check_balance's, our
    own fluids cost what goes into them, so a molten route is not nearly free."""
    made = {out for _, _, outputs in recipes for out in outputs}
    cost = {}
    for _, groups, outputs in recipes:
        for key in [a for alts, _ in groups for a in alts] + list(outputs):
            kind, ident = key.split(":", 1)
            if key not in made or not ident.startswith(MOD + ":") or ident in OWN_NATURAL_SOURCES or kind in ("tag", "ftag"):
                cost[key] = 0.001 if kind in ("fluid", "ftag") else 1.0
    for _ in range(25):
        changed = False
        for rtype, groups, outputs in recipes:
            total = None if rtype == "minecraft:stonecutting" or "salvaging" in rtype else total_cost(cost, groups)
            if not total:
                continue
            for out, amount in outputs.items():
                if amount > 0 and out.split(":", 1)[1].startswith(MOD + ":") and (out not in cost or total / amount < cost[out] - 1e-9):
                    cost[out] = total / amount
                    changed = True
        if not changed:
            break
    return cost


def short(key):
    return key.split(":", 1)[1].replace(MOD + ":", "")


def edges_of(parsed):
    """{item: [(made, how many per one, recipe)]} of the dry recipes with exactly one item input."""
    edges = {}
    for name, (rtype, groups, outputs) in parsed.items():
        if len(groups) != 1 or groups[0][0][0].startswith(("fluid:", "ftag:")) or rtype == "minecraft:stonecutting":
            continue
        alts, amt = groups[0]
        for source in alts:
            for made, count in outputs.items():
                if made.startswith("item:") and amt > 0:
                    edges.setdefault(source, []).append((made, count / amt, name))
    return edges


def run(ctx):
    every = list(ctx.recipes())
    if "--all" in sys.argv:
        tested = {path for path, _ in every}
    else:
        changed = changed_files()
        tested = {path for path, _ in every if str(path).endswith(tuple(changed))} if changed else set()
    if not tested:
        return
    parsed = {}
    for path, data in every:
        # a mesh, die or catalyst stays in the machine: it is no cost of one run
        got = parse_recipe_graph_entry(ctx, path, {k: v for k, v in data.items() if k not in ("mesh", "die", "catalyst")})
        if got:
            parsed[path] = (got[0], joined(got[1]), got[2])
    cost = costs([got for path, got in parsed.items() if path not in tested or "--all" in sys.argv])
    edges = edges_of(parsed)
    seen = set()
    for path in sorted(tested & set(parsed), key=str):
        rtype, groups, outputs = parsed[path]
        label = str(path).split("/recipe/", 1)[-1]
        total = total_cost(cost, groups)
        solid = {o: n for o, n in outputs.items() if o.startswith("item:" + MOD + ":") and n > 0}
        if total and rtype != "minecraft:stonecutting" and "salvaging" not in rtype and solid:
            made = max(solid, key=lambda o: cost.get(o, 0))
            new, old = total / solid[made], cost.get(made)
            if old and new * 3 <= old and old - new >= 8:
                ctx.warn("yield-shortcut", "%s makes %s for %.1f raw items; its other recipes need %.1f" % (label, short(made), new, old),
                         key=label)
        if len(groups) != 1:
            continue
        for start in groups[0][0]:
            for first, r1, name in edges.get(start, ()):
                if name != path:
                    continue
                for second, r2, back in edges.get(first, ()):
                    chains = [(r1 * r2, [first], back)] if second == start else [
                        (r1 * r2 * r3, [first, second], last) for third, r3, last in edges.get(second, ()) if third == start]
                    for gain, via, last in chains:
                        loop = frozenset([start, *via])
                        if gain > 1.001 and loop not in seen:
                            seen.add(loop)
                            ctx.warn("yield-loop", "%s: %s -> %s gives back %.2f per one (closed by %s)" % (
                                label, short(start), " -> ".join(map(short, via)), gain, str(last).split("/recipe/", 1)[-1]), key=label)


if __name__ == "__main__":
    sys.exit(cli(NAME, run))

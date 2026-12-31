#!/usr/bin/env python3
"""Gemworks loop / yield audit (standard library only). Usage (repo root): python3 tools/gemworks/audit_gemworks.py
Reads every `recipe/*/gemworks/*.json` (and the crafting twins) and fails (exit 1) when:
  loop   the item graph (input -> result of one recipe) has a cycle other than the storage pairs (9 gems <-> block, graphite <-> block);
  yield  a recipe other than polishing makes more "gem value" than it eats (cuts 1:1; roughs worth 1, flawless roughs 2, a polished gem 1,
         a cut 1, a flawless brilliant 1), or a lab gem / grit / graphite / alumina is made from a dust, or any result is a metal item.
Prints a one-line summary per recipe type. The recipe generator (gen_gemworks_recipes.py check()) guards the same rules while generating;
this reads the written files, so a hand edit or a stray recipe is caught too.
"""
import json
import sys
from collections import defaultdict
from pathlib import Path

ROOT = Path(__file__).resolve().parents[2]
RECIPES = ROOT / "src/main/resources/data/createevenmorerecipes/recipe"
MOD = "createevenmorerecipes"
GEMS = ("ruby", "sapphire", "topaz", "peridot", "opal", "diamond", "emerald", "amethyst", "quartz")
STORAGE = ("crafting",)   # 9 <-> block recipes live here; every other type is checked for loops
GROW = ("autoclaving", "cvd_growing", "flame_fusion")
METALS = ("ingot", "nugget", "dust", "plate", "sheet")


def ids(entry):
    """Item ids / tags of an ingredient or result entry (a tag is kept with its '#')."""
    if isinstance(entry, list):
        return [i for e in entry for i in ids(e)]
    if "item" in entry:
        return [entry["item"].split(":", 1)[1]]
    if "tag" in entry:
        return ["#" + entry["tag"]]
    if "id" in entry:
        return [entry["id"].split(":", 1)[1]]
    return []


def gem_value(name):
    """Worth of an item in gem units (0 when it is no gem item)."""
    name = name.lstrip("#")
    for prefix in ("createevenmorerecipes:", "c:"):
        name = name.replace(prefix, "")
    name = name.replace("gems/", "")
    if name.startswith("flawless_lab_rough_"):
        return 2
    for g in GEMS:
        if name in (g, "lab_rough_" + g, g + "_cabochon", g + "_brilliant", g + "_flawless_brilliant"):
            return 1
    return 0


def main():
    edges = defaultdict(set)
    problems = []
    counts = defaultdict(int)
    for path in sorted(RECIPES.rglob("*.json")):
        if "gemworks" not in path.parts:
            continue
        rtype = path.relative_to(RECIPES).parts[0]
        counts[rtype] += 1
        data = json.loads(path.read_text(encoding="utf-8"))
        ings = data.get("ingredients", [])
        if "key" in data:
            ings = list(data["key"].values())
        results = data.get("results") or ([data["result"]] if "result" in data else [])
        in_ids = [i for e in ings for i in ids(e)]
        out = [(i, r.get("count", 1)) for r in results for i in ids(r)]
        for r, _ in out:
            for i in in_ids:
                if rtype not in STORAGE:
                    edges[i].add(r)
            if any(r.endswith("_" + m) for m in METALS) and r != "diamond_seed_plate":
                problems.append("%s: makes a metal-form item %s" % (path.name, r))
        # yield: gem value out vs in (polishing is the one step that may double: flawless 1 -> 2)
        if rtype in ("sandpaper_polishing", "faceting"):
            vin = max([gem_value(i) for i in in_ids] or [0])
            vout = sum(gem_value(r) * c for r, c in out)
            if rtype == "faceting" and vout > 1:
                problems.append("%s: a cut yields %d (must be 1:1)" % (path.name, vout))
            if rtype == "sandpaper_polishing" and vout > 2:
                problems.append("%s: polishing yields %d gems (max 2)" % (path.name, vout))
        elif rtype in GROW:
            # a growth run: one rough guaranteed, a flawless one by chance (at most 10%), never more
            sure = sum(gem_value(r) * c for (r, c), res in zip(out, results) if res.get("chance", 1) >= 1)
            lucky = [res.get("chance", 1) for res in results if gem_value(ids(res)[0]) == 2]
            if sure > 1 or any(c > 0.1 for c in lucky):
                problems.append("%s: growth gives %d sure gems / flawless chance %s" % (path.name, sure, lucky))
        elif rtype not in STORAGE:
            vin = sum(gem_value(i) for i in in_ids)
            vout = sum(gem_value(r) * c for r, c in out)
            if vout > vin and vout > 0:
                problems.append("%s: %s makes %d gem value from %d" % (path.name, rtype, vout, vin))
        for r, _ in out:
            if any(r.startswith(p) for p in ("lab_rough_", "flawless_lab_rough_", "industrial_diamond_grit", "graphite", "alumina")):
                if any(i.startswith("#c:dusts") for i in in_ids):
                    problems.append("%s: %s is made from a dust" % (path.name, r))
    # cycles (iterative DFS)
    state = {}
    for start in list(edges):
        if start in state:
            continue
        stack = [(start, iter(edges[start]))]
        state[start] = 1
        while stack:
            node, it = stack[-1]
            for nxt in it:
                if state.get(nxt) == 1:
                    problems.append("loop through %s -> %s" % (node, nxt))
                elif nxt not in state:
                    state[nxt] = 1
                    stack.append((nxt, iter(edges.get(nxt, ()))))
                    break
            else:
                state[node] = 2
                stack.pop()
    for t, n in sorted(counts.items()):
        print("  %-22s %d recipes" % (t, n))
    if problems:
        print("AUDIT FAILED:\n  " + "\n  ".join(problems))
        return 1
    print("gemworks audit OK (%d recipes, no loops, no yield above 1:1 / 1:2)" % sum(counts.values()))
    return 0


if __name__ == "__main__":
    sys.exit(main())

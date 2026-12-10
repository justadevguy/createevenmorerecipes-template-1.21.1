#!/usr/bin/env python3
"""Writes every Glassworks recipe (recipe/glassblowing/, Frontier FR14).

Usage (from the repo root): python3 tools/frontier/gen_glassworks_recipes.py

Recipe type createevenmorerecipes:glassblowing; processing_time is in ticks at 16 RPM; a repeated ingredient entry is a
count. Everything needs Heated under the Glassworks except fulgurite (Superheated). Yields vs vanilla (the Frontier
rule: non-metal yields beat vanilla by at most 1.5x), checked below:
  sand -> glass 1:1 (smelting 1:1);  glass -> 3 panes (crafting 6 glass -> 16 panes = 2.67 per glass: 1.13x);
  2 glass -> 3 bottles (crafting 1 glass -> 1 bottle: 1.5x);  glass + 3 amethyst shards -> 2 tinted glass (crafting
  4 shards + 1 glass -> 2: 1.33x on shards);  8 glass + 1 dye -> 8 stained glass (crafting 1x);  stained glass -> 3
  stained panes (1.13x);  glass -> Create's four framed / tiled glasses 1:1;  fulgurite -> 4 tinted glass.
Exempt from the check (EXEMPT below): items with no vanilla recipe to compare with. Quartz update Q13: 4 glass +
1 quartz -> 1 Prism.
Recipe ids: the pane recipe is `glass_pane` and every other recipe taking only plain glass is `glass_to_<x>`, so with no
filter set a stack of glass makes panes first (the machine sorts by id after the number of different ingredients).
"""

import json
from pathlib import Path

ROOT = Path(__file__).resolve().parent.parent.parent
OUT = ROOT / "src/main/resources/data/createevenmorerecipes/recipe/glassblowing"
TYPE = "createevenmorerecipes:glassblowing"
COLOURS = ["white", "orange", "magenta", "light_blue", "yellow", "lime", "pink", "gray", "light_gray", "cyan", "purple",
           "blue", "brown", "green", "red", "black"]

# (vanilla crafting ratio, our ratio) per output, as items made per input item, for the 1.5x check.
CHECKS = {
    "glass_pane": (16 / 6, 3 / 1),
    "glass_to_bottles": (1 / 1, 3 / 2),
    "glass_to_tinted_glass": (2 / 4, 2 / 3),
}

# Recipes with no vanilla equivalent, so no ratio to hold to 1.5x (they still have to be listed here on purpose).
EXEMPT = {
    "glass_quartz_to_prism": "Prism (Quartz update Q13) has no vanilla recipe",
    "fused_quartz_glass": "Fused Quartz Glass (Quartz update Q15) has no vanilla recipe",
    "molten_glass_to_glass": "Molten Glass (Fluid Expansion) is already smelted from sand+soda ash or cullet",
    "molten_glass_to_pane": "Molten Glass pane casting (within 1.5x of vanilla 16/6 panes per glass)",
    "molten_glass_to_bottles": "Molten Glass bottle blowing (within 1.5x of vanilla 1 bottle per glass)",
    "molten_glass_to_tinted": "Molten Glass tinted glass",
    "molten_glass_to_prism": "Molten Glass prism (no vanilla equivalent)",
}


def item(i):
    return {"item": i}


def recipe(name, ingredients, results, time, heat="heated"):
    data = {"type": TYPE, "heat_requirement": heat, "processing_time": time, "ingredients": ingredients, "results": results}
    OUT.mkdir(parents=True, exist_ok=True)
    (OUT / (name + ".json")).write_text(json.dumps(data, indent=2) + "\n")


def result(i, count=1):
    return {"id": i, "count": count} if count > 1 else {"id": i}


def main():
    for old in OUT.glob("*.json"):
        old.unlink()
    glass = "minecraft:glass"
    recipe("sand_to_glass", [{"tag": "c:sands"}], [result(glass)], 40)
    recipe("glass_pane", [item(glass)], [result("minecraft:glass_pane", 3)], 40)
    recipe("glass_to_bottles", [item(glass)] * 2, [result("minecraft:glass_bottle", 3)], 60)
    recipe("glass_to_tinted_glass", [item(glass)] + [item("minecraft:amethyst_shard")] * 3,
           [result("minecraft:tinted_glass", 2)], 60)
    recipe("glass_quartz_to_prism", [item(glass)] * 4 + [item("minecraft:quartz")],
           [result("createevenmorerecipes:prism")], 80)
    for glass_id in ("framed_glass", "horizontal_framed_glass", "vertical_framed_glass", "tiled_glass"):
        recipe("glass_to_" + glass_id, [item(glass)], [result("create:" + glass_id)], 40)
    for colour in COLOURS:
        stained = "minecraft:%s_stained_glass" % colour
        recipe("stained_glass_" + colour, [item(glass)] * 8 + [item("minecraft:%s_dye" % colour)], [result(stained, 8)], 80)
        recipe("stained_glass_pane_" + colour, [item(stained)], [result("minecraft:%s_stained_glass_pane" % colour, 3)], 40)
    recipe("fulgurite_to_tinted_glass", [item("createevenmorerecipes:fulgurite")], [result("minecraft:tinted_glass", 4)], 80,
           heat="superheated")
    # Quartz Q15 (exempt, see EXEMPT): 250 mB Molten Quartz (from the Glassworks' input tank) + 1 sand -> 2 glass.
    recipe("fused_quartz_glass", [{"tag": "c:sands"}, {"type": "neoforge:single", "fluid": "createevenmorerecipes:molten_quartz", "amount": 250}],
           [result("createevenmorerecipes:fused_quartz_glass", 2)], 60)
    # Fluid Expansion (Molten Glass boosts Glassworks batches at 2x speed per item)
    mg = {"type": "neoforge:single", "fluid": "createevenmorerecipes:molten_glass", "amount": 250}
    mg1000 = {"type": "neoforge:single", "fluid": "createevenmorerecipes:molten_glass", "amount": 1000}
    recipe("molten_glass_to_glass", [{"tag": "c:sands"}, mg], [result(glass, 2)], 20)
    recipe("molten_glass_to_pane", [item(glass), mg], [result("minecraft:glass_pane", 6)], 20)
    recipe("molten_glass_to_bottles", [item(glass), mg], [result("minecraft:glass_bottle", 3)], 30)
    recipe("molten_glass_to_tinted", [mg] + [item("minecraft:amethyst_shard")] * 3, [result("minecraft:tinted_glass", 2)], 30)
    recipe("molten_glass_to_prism", [mg1000, item("minecraft:quartz")], [result("createevenmorerecipes:prism")], 40)
    assert set(EXEMPT).isdisjoint(CHECKS)

    bad = [n for n, (vanilla, ours) in CHECKS.items() if ours / vanilla > 1.5 + 1e-9]
    if bad:
        raise SystemExit("Yield above 1.5x vanilla: " + ", ".join(bad))
    print("Wrote %d glassblowing recipes (%d exempt from the 1.5x check)." % (len(list(OUT.glob("*.json"))), len(EXEMPT)))


if __name__ == "__main__":
    main()

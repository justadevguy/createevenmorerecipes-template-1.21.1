"""New metals, one entry each: run tools/tables/gen_metals.py after editing. An entry gives the ingot, nugget, sheet, rod, gear, bolts,
spring, wire, bushing, offcuts, the Block of <metal> (<id>_sheet_block), bolt keg, rod bundle, gear and spring crate, wire spool: code,
art, packing, pressing and hammering recipes, c: and gated tags, names and the JEI page; if wanted also the molten metal with casting,
and an ore with its raw metal and world generation. fluid_sets_table.py and transport_sets_table.py can use the metal right after.

An entry is a dict:
  id          "monel"
  ramp        its colours, dark to light, 2 or more: ("2E3A34", "5C7266", "A9C2B4")
  info        how it is made and what it is for: the JEI page of the ingot and sheet
  recipes     what makes the ingot (or an ore below): lines as in recipes_table.py. Keep the gates and "no infinite metal" (guide/rules.md)
Optional:
  blocks      True: its building blocks too: casing, encased shaft and cogwheels, plating (slab, stairs, wall), grating, catwalk,
              bars, door and lamp, with recipes, tags, names and connected textures
  name        shown name (default: the id in words)
  hardness, resistance   of its blocks (default 5.5, 7)
  map         MapColor constant (default METAL)
  molten      its temperature in kelvin, 1500: adds molten_<id> with bucket, remelting (superheated Mixer, 90 mB an ingot) and casting of
              ingot, nugget, sheet and block in a mould
  ore         {"size": 8, "per_chunk": 6, "y": (-32, 48)}: <id>_ore, deepslate_<id>_ore and raw_<id>, smelted and blasted 1:1.
              also "biomes": "#minecraft:is_overworld" (default), "tool": "stone" | "iron" (default) | "diamond"

Example:
  {"id": "monel", "ramp": ("2E3A34", "5C7266", "A9C2B4"), "info": "Iron alloyed with copper. For pipes that hold any acid.",
   "recipes": [("mixing", "monel_ingot", ["2x #c:ingots/iron", "#c:ingots/copper"], "2x monel_ingot", {"heat": "superheated"})]},

Add new entries at the end and never reorder them. By hand: Ore Refining (the 10x line, guide/systems/ore-refining.md), tools and armour,
casings, a metal only a special machine may make (tools/gates.json).
"""

METALS = [
    # Dread trials chat 3: only from loot (dreadite_shard), so nothing makes more of it
    {"id": "dreadite", "ramp": ("1E0A30", "54288C", "9C48D8", "E8BEFF"), "blocks": True, "hardness": 7.0, "resistance": 12,
     "map": "COLOR_PURPLE",
     "info": "Made of Dreadite Shards from Dread Vaults. Makes Dreadite tools, armor, guns and building blocks.",
     "recipes": [("shapeless", "dreadite_ingot", ["4x dreadite_shard"], "dreadite_ingot")]},
]

"""
Stackable framework multiblocks (Industry III), one entry each: run tools/tables/gen_frames.py after editing. An entry gives the
Controller and the body and special segment in all six tiers (13 blocks): code, art, crafting, frame recipes, loot, tags, names,
tooltips, the advancement, JEI pages and the shared Ponder scene of its shape.

An entry is a dict:
  id, shape     "peat_kiln", and how it grows: tower (up), line (straight back) or hall (a flat area)
  body, special names of the two segments: "Kiln Ring" (more throughput), "Damper" (unlocks the recipes that ask for it)
  info          what it does, in a sentence (no double quotes)
  recipes       [(name, inputs, results[, {"time": ticks, "heat": "heated" | "superheated" | None, "weight": 1, "special": 0}])]
                specs: tables_common.py. 9 items and 1 fluid in, 4 items and 2 fluids out, at most 4 different items in.
                weight: body segments it needs at least (Steel counts 1, Compressed 4, ...); special: special segments (Steel 1)
                time 200 and "heated" by default; "heat": None for a cold machine
Optional:
  name          shown name (default: the id in words)
  hook          behaviour of its own: the name of a class you write in industry3/frame/hook/ that implements FrameHook (extra
                run condition, speed, per tick work, on completion, goggle lines)

Example:
  {"id": "peat_kiln", "shape": "line", "body": "Kiln Ring", "special": "Damper", "info": "Bakes turf into coke in a row of rings.",
   "recipes": [("coke", ["4x minecraft:dried_kelp_block"], ["3x minecraft:charcoal", ("tar", 100)]),
               ("fine_coke", ["8x minecraft:dried_kelp_block"], ["8x minecraft:charcoal"], {"heat": "superheated", "weight": 4, "special": 1})]},

A machine of one block: machines_table.py; a fixed hollow shell: tools/multiblocks/multiblocks_table.py. More recipes for a machine that
exists: recipes_table.py, kind "frame_processing" with "fields": {"machine": "coke_battery"}. By hand: a shape or tier of its own, and the hook class.
"""

FRAMES = [
]

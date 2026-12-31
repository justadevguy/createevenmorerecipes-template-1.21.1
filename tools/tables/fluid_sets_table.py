"""Pipe, pump and tank sets, one entry per material: run tools/tables/gen_fluid_sets.py after editing. An entry gives the Fluid Tank,
Steam Engine, Fluid Pipe (encased and glass too), Mechanical Pump, Smart Fluid Pipe, Fluid Valve and Smart Mechanical Pump, plus their
Compressed versions: code, art (recoloured from Steel), models, recipes, loot, tags, names, tooltips and a JEI page.

An entry is a dict:
  id          "monel": the prefix of every block (monel_fluid_tank, compressed_monel_fluid_tank)
  grade       multiplies tank size, pump pressure and engine output (Create 1, Bronze 2, Steel 4, Titanium 6, Blazesteel 8;
              Compressed 10x that)
  ramp        its colours, dark to light, 2 or more: ("2E3A34", "5C7266", "A9C2B4")
  from        the set it is upgraded from: "steel", "titanium", ... (each block = that block + a sheet + the mechanism + 2 bolts)
  metal       the metal of its sheets, bolts and sheet block: gated/plates/<metal>, gated/bolts/<metal> (blazesteel: its rods), <metal>_sheet_block (these
              must exist: a new metal needs them first)
Optional:
  name        shown name (default: the id in words)
  mechanism   default "thermal_mechanism"
  corrosion   0 none, 2 mild and strong acids (default), 3 superacids too
  max_temp    the hottest fluid it carries, in kelvin (default: any)
  ultra       True: its boilers only take Ultra heat (as Blazesteel)
  engine      False: no Steam Engine
  compressed  False: no Compressed set

Example:
  {"id": "monel", "grade": 5, "ramp": ("2E3A34", "5C7266", "A9C2B4"), "from": "steel", "metal": "steel", "corrosion": 3},

Add new entries at the end and never reorder them. Not included: a Canister, and special behaviour of the material (hand-written).
"""

SETS = [
]

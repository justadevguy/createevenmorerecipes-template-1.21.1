"""New fluids, one line each: run tools/tables/gen_fluids.py after editing. A line gives the fluid (still, flowing, tinted), its bucket and
art, names, hazard tags, the JEI page and, if wanted, its recipes.

(id, KIND, "RRGGBB", flags, {extra})
  KIND     WATERY OILY MOLTEN CRYO, or GAS (no bucket)
  flags    comma list, "" for none: P placeable (a block in the world) - F flammable - C1 C2 C3 corrosive (mild, strong, superacid) -
           T toxic - H hot - Vn viscosity divisor - Kn temperature in kelvin - Ln light level. Tags follow from them.
  extra    made, used (required): how it is made and what it is for, for JEI ("Made by: ... Used by: ...")
           name      shown name (default: the id in words)
           tags      more fluid tags it joins: ["c:fuels"] (a bare tag is ours)
           bottle    (empty item, full item, mB): filled by a Spout, emptied by an Item Drain
           recipes   lines as in recipes_table.py

Example:
  ("brine_wash", "WATERY", "9FC4CF", "C1", {"made": "Mixing water and salt.", "used": "Washing hides.",
   "recipes": [("mixing", "brine_wash", ["minecraft:sugar", ("minecraft:water", 250)], ("brine_wash", 250))]}),

A Create Item Drain and Spout already handle the bucket. New item for a bottle: items_table.py. Molten metals with moulds and casting,
and fluids with their own behaviour, stay hand-written (guide/systems/fluids-and-metals.md).
"""

FLUIDS = [
    ("flocculant", "WATERY", "C9C08A", "", {
        "made": "Mixing Alum into water.", "used": "The Flocculator, to clear silt water, greywater, sewage and brackish water.",
        "recipes": [("mixing", "flocculant", ["alum", ("minecraft:water", 250)], ("flocculant", 250))]}),
    ("blended_crude", "OILY", "3A2410", "F,V4", {
        "made": "Mixing matched crudes in a Crude Assay Lab.",
        "used": "Feeds the Petroleum Complex or a Distillation Column, which get more out of it than out of plain crude."}),
    ("heavy_marine_diesel", "OILY", "1E2A18", "F,V3", {
        "made": "Mixing 750 mB Bunker Fuel with 250 mB Diesel, heated.",
        "used": "The richest fuel of the Combustion Engine, also carried in a Jerrycan and sold at a Filling Station.",
        "tags": ["jerrycan_fuels", "c:fuels"],
        "recipes": [("mixing", "heavy_marine_diesel",
                     [("bunker_fuel", 750), ("diesel", 250)], ("heavy_marine_diesel", 1000), {"heat": "heated"})]}),
    # Fluid Expansion V: pressure and hydraulics
    ("high_pressure_water", "WATERY", "BFE4F5", "", {
        "name": "High-Pressure Water", "made": "Squeezing water in an Intensifier Pump.",
        "used": "The Waterjet Cutter and the Hydraulic Jack."}),
    ("abrasive_slurry", "WATERY", "8C7458", "V2", {
        "made": "Mixing sand and flint into water.", "used": "The Waterjet Cutter, to get through hard stone and crystal.",
        "recipes": [("mixing", "abrasive_slurry", ["minecraft:sand", "minecraft:flint", ("minecraft:water", 500)], ("abrasive_slurry", 500))]}),
    ("quench_polymer", "WATERY", "7FD0B0", "", {
        "made": "Dissolving PVC Resin in water, heated.",
        "used": "A quenching medium for the Quench and Temper Line and the Cryo Quench Chamber that goes further than the others.",
        "recipes": [("mixing", "quench_polymer", ["pvc_resin", ("minecraft:water", 500)], ("quench_polymer", 500), {"heat": "heated"})]}),
    # Bad Omen chat 1
    ("omen_extract", "WATERY", "3D6A62", "", {
        "tags": ["omen_extracts"],
        "made": "Mixing Gloom Pulp and water, heated, with an Omen Focus.",
        "used": "Fills bottles into Ominous Bottles (level I); spun in a Centrifuge into level II."}),
    ("dark_omen_extract", "WATERY", "355466", "", {
        "tags": ["omen_extracts"],
        "made": "Spinning Omen Extract in a Centrifuge.",
        "used": "Fills level II Ominous Bottles; spun into level III."}),
    ("deep_omen_extract", "WATERY", "3A3E6C", "", {
        "tags": ["omen_extracts"],
        "made": "Spinning Dark Omen Extract in a Centrifuge, or mixing Omen Extract with Omen Essence.",
        "used": "Fills level III Ominous Bottles; spun into level IV."}),
    ("grim_omen_extract", "WATERY", "46286A", "", {
        "tags": ["omen_extracts"],
        "made": "Spinning Deep Omen Extract in a Centrifuge.",
        "used": "Fills level IV Ominous Bottles; spun into level V."}),
    ("dire_omen_extract", "WATERY", "55125A", "", {
        "tags": ["omen_extracts"],
        "made": "Spinning Grim Omen Extract in a Centrifuge, or mixing Deep Omen Extract with Omen Essence.",
        "used": "Fills level V Ominous Bottles."}),
]

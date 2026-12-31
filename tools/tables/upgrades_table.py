"""
Machine upgrades, one entry each: run tools/tables/gen_upgrades.py after editing. An upgrade is an item a player clicks onto a Workshop
machine (every machine of machines_table.py is one; hardware/upgrade). An entry gives the item: code, art, recipe, names, tooltip, JEI page.

An entry is a dict:
  id      "rotor_kit"
  slot    a machine takes one upgrade of each slot kind, one in all (two when Compressed):
          bearing gearset loader flywheel seal servo governor lens motor, or "special": a kind of its own for what fits none of these
  look    (shape, base RGB, accent RGB); shapes of items_table.py
  craft   (pattern, key[, count]). Keep the gates: guide/rules.md. Without one it is loot only
  info    what it is, in a sentence. Its numbers are added to the tooltip and JEI page
Numbers, at least one (a "flywheel", which keeps it running when the power stops, and a "seal", no stress while idle, work without):
  speed   1.25   the machine works 25% faster
  stress  0.8    it needs 20% less stress
  needs   0.5    its minimum speed is halved
  cap     64     it never works faster than at 64 RPM ("governor")
  push    4      it gives 4 items every 8 ticks to the inventory it was clicked towards ("loader"); "pulls": True also fetches inputs from the opposite side
  yield   1.2    by-products are 20% likelier. Never on a recipe that gives metal, and 1.5 with everything else at most
Optional:
  only    ["kinetic_sifter"]   fits only these machines (their Compressed versions too)
  name    shown name (default: the id in words)

Example:
  {"id": "rotor_kit", "slot": "special", "speed": 1.2, "stress": 1.1, "yield": 1.1, "only": ["kinetic_sifter"],
   "look": ("gear", (140, 146, 152), (200, 160, 80)), "info": "A balanced rotor for a spinning machine.",
   "craft": ([" P ", "PMP", " P "], {"P": "#gated/plates/steel", "M": "thermal_mechanism"})},

By hand: an effect that is not one of these numbers (a Kind and its code), a shape drawn on the machine.
"""

UPGRADES = [
    {"id": "vibration_motor", "slot": "motor", "speed": 1.5, "stress": 1.5, "only": ["kinetic_sifter", "deck_sifter", "rotary_screen", "shaker_table"],
     "look": ("coil", (168, 172, 186), (200, 150, 70)), "info": "Shakes a screening machine harder.",
     "craft": ([" P ", "EME", " P "], {"P": "#gated/plates/titanium", "E": "titanium_eccentric", "M": "thermal_mechanism"})},
    {"id": "stainless_kit", "slot": "special", "yield": 1.15, "look": ("gear", (206,214,224), (60, 64, 70)),
     "craft": ([" P ", "XTX", " P "], {"P": "#createevenmorerecipes:gated/plates/stainless_steel", "X": "polished_stainless_sheet", "T": "thermal_mechanism"}), "info": "Wipes down clean, so by-products drop a little more often."},
    {"id": "electrical_lens_kit", "slot": "lens", "needs": 0.5, "look": ("gear", (120,160,210), (60, 64, 70)),
     "craft": ([" P ", "XTX", " P "], {"P": "#createevenmorerecipes:gated/plates/electrical_steel", "X": "electrical_lamination", "T": "thermal_mechanism"}), "info": "A magnetic pickup that lets a machine run at half its usual minimum speed."},
    {"id": "weathering_seal_kit", "slot": "seal", "stress": 0.95, "look": ("gear", (166,92,56), (60, 64, 70)),
     "craft": ([" P ", "XTX", " P "], {"P": "#createevenmorerecipes:gated/plates/weathering_steel", "X": "weathering_cladding_sheet", "T": "thermal_mechanism"}), "info": "A weatherproof seal: an idle machine costs no stress."},
    {"id": "armour_flywheel_kit", "slot": "flywheel", "stress": 1.05, "look": ("gear", (110,122,96), (60, 64, 70)),
     "craft": ([" P ", "XTX", " P "], {"P": "#createevenmorerecipes:gated/plates/armour_steel", "X": "armour_plate", "T": "thermal_mechanism"}), "info": "A heavy flywheel that keeps a machine going through a power cut."},
    {"id": "white_iron_gear_kit", "slot": "gearset", "speed": 1.3, "stress": 1.2, "look": ("gear", (214,214,206), (60, 64, 70)),
     "craft": ([" P ", "XTX", " P "], {"P": "#createevenmorerecipes:gated/plates/white_iron", "X": "white_iron_grinding_ball", "T": "thermal_mechanism"}), "info": "Hard-wearing gears that run a machine faster."},
    {"id": "silal_bearing_kit", "slot": "bearing", "stress": 0.8, "look": ("gear", (150,104,80), (60, 64, 70)),
     "craft": ([" P ", "XTX", " P "], {"P": "#createevenmorerecipes:gated/plates/silal", "X": "silal_grate_bar", "T": "thermal_mechanism"}), "info": "Heat-proof bearings that need less stress."},
    # Industry V chat 3: balanced and calibrated kits
    {"id": "precision_bearing_kit", "slot": "bearing", "stress": 0.45, "look": ("gear", (204, 208, 218), (80, 120, 180)), "info": "Matched bearings that need far less stress.",
     "craft": ([" P ", "XTX", " P "], {"P": "#createevenmorerecipes:gated/plates/titanium", "X": "precision_bearing", "T": "thermal_mechanism"})},
    {"id": "balanced_flywheel_kit", "slot": "flywheel", "stress": 0.9, "look": ("gear", (176, 184, 196), (80, 120, 180)), "info": "A balanced flywheel: keeps a machine going through a power cut and costs it less stress.",
     "craft": ([" P ", "XTX", " P "], {"P": "#createevenmorerecipes:gated/plates/steel", "X": "ground_steel_plate", "T": "thermal_mechanism"})},
    {"id": "balanced_spindle_kit", "slot": "motor", "speed": 2.0, "stress": 1.0, "look": ("gear", (150, 160, 180), (80, 120, 180)), "info": "A balanced spindle that runs a machine twice as fast for no extra stress.",
     "craft": ([" P ", "XTX", " P "], {"P": "#createevenmorerecipes:gated/plates/carbon_steel", "X": "precision_bearing", "T": "thermal_mechanism"})},
    {"id": "calibrated_gearset", "slot": "gearset", "speed": 2.6, "stress": 0.95, "look": ("gear", (130, 150, 170), (80, 120, 180)), "info": "Gears lapped against gauge blocks: fast and light running.",
     "craft": ([" P ", "XTX", " P "], {"P": "#createevenmorerecipes:gated/plates/titanium", "X": "gauge_block", "T": "thermal_mechanism"})},
    # Dread trials: loot only (the purple vault and the Dread Guardian)
    {"id": "dread_gearset", "slot": "gearset", "speed": 2.2, "stress": 0.75, "look": ("gear", (120, 72, 168), (232, 190, 255)),
     "info": "Gears of an unknown purple alloy that run fast and nearly without drag."},
    {"id": "dread_lens", "slot": "lens", "yield": 1.25, "look": ("disc", (168, 112, 216), (232, 190, 255)),
     "info": "A purple lens that picks out what a machine would otherwise throw away."},
    # Dread Trials III chat 3: loot only (Dread rooms in the trial chambers)
    {"id": "dread_flywheel", "slot": "flywheel", "stress": 0.85, "look": ("disc", (96, 56, 140), (232, 190, 255)),
     "info": "A heavy purple wheel that carries a machine through a power cut and eases its load."},
    {"id": "dread_bearing", "slot": "bearing", "speed": 1.35, "stress": 0.8, "look": ("gear", (84, 48, 122), (150, 232, 200)),
     "info": "A bearing that turns on nothing anyone can see."},
]

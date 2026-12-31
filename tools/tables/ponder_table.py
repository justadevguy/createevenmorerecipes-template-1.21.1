"""Standard Ponder scenes of single-block machines powered by a shaft from below, one entry each; run tools/tables/gen_machine_ponder.py
after editing. Works for any machine on WorkshopMachineBlockEntity. Machines of machines_table.py get theirs without an entry here.

The scene: the machine appears and turns, takes items (and a fluid), gives the result (and a fluid), notes on speed and stress, your
extra lines, then the Compressed machine swaps in. Special behaviour, several blocks or belts: write the scene by hand
(guide/systems of a sibling, `*SceneKit`).

An entry is a dict:
  id, title   the machine's block id; the scene title ("Washing parts with the Parts Washer")
  intro       the first text: what it does
  stress      SU per RPM
  item        what goes in, "8x minecraft:sand" or "#c:ingots/iron", or None
  result      what comes out, "slag", or None
Optional:
  heat          True (or "ultra"): the machine stands on a burner, its shaft is on top
  cold          True: a Cold Plate beside it
  second_fluid  a second fluid that goes in, ("minecraft:lava", 100)
  fluid       ("minecraft:water", 4000): piped in from a tank
  fluid_result  piped out into a tank
  extra       ["More text.", ...]
  compressed  the last text, when the default (twice as fast, bigger batches, 8x the stress) is wrong; False when there is no such block
"""

SCENES = [
    # the Bronze foundry of Fluid and Industry chat 2, added with Industry V
    {"id": "lost_wax_bench", "title": "Casting with the Lost-Wax Bench", "intro": "The Lost-Wax Bench presses wax moulds, then pours bronze into them.",
     "stress": 6, "item": "createevenmorerecipes:wax_mould", "result": "createevenmorerecipes:cast_bronze_fitting",
     "fluid": ("createevenmorerecipes:molten_bronze", 2000), "extra": ["A filter on its side picks what it makes."]},
    {"id": "bell_casting_pit", "title": "Casting bells in the Bell Casting Pit", "intro": "The Bell Casting Pit casts Tuned Alarm Bells.",
     "stress": 8, "item": "createevenmorerecipes:wax_mould", "result": "createevenmorerecipes:tuned_alarm_bell",
     "fluid": ("createevenmorerecipes:molten_bronze", 2000), "extra": ["A bell also needs clay and a Cast Bronze Fitting."]},
    {"id": "centrifugal_caster", "title": "Spinning rings in the Centrifugal Caster", "intro": "The Centrifugal Caster spins molten bronze into rings and sleeves.",
     "stress": 10, "item": "minecraft:sand", "result": "createevenmorerecipes:bronze_ring",
     "fluid": ("createevenmorerecipes:molten_bronze", 2000), "extra": ["A filter on its side picks what it makes."]},
    # Dessert Expansion chat 9: the dessert kitchen
    {'id': 'cocoa_conche', 'title': 'Conching cocoa in the Cocoa Conche', 'intro': 'The Cocoa Conche grinds Cocoa Beans or Nibs into Cocoa Mass', 'stress': 3, 'item': '2x minecraft:cocoa_beans', 'result': 'cocoa_mass'},
    {'id': 'tempering_table', 'title': 'Tempering chocolate', 'intro': 'The Tempering Table, on a burner, melts Cocoa Mass, Butter and Sugar into tempered chocolate', 'stress': 2, 'item': 'cocoa_mass', 'result': None, 'heat': True, 'fluid_result': ('tempered_dark_chocolate', 1000)},
    {'id': 'chocolate_moulder', 'title': 'Moulding chocolate bars', 'intro': 'The Chocolate Moulder pours chocolate from a tank into the mould you put in', 'stress': 2, 'item': 'chocolate_bar_mould', 'result': 'chocolate_bar', 'fluid': ('tempered_milk_chocolate', 4000)},
    {'id': 'enrober', 'title': 'Coating treats in the Enrober', 'intro': 'The Enrober coats one item in tempered chocolate', 'stress': 2, 'item': 'shortbread', 'result': 'enrobed_shortbread', 'fluid': ('tempered_milk_chocolate', 4000)},
    {'id': 'gelato_freezer', 'title': 'Making gelato', 'intro': 'The Gelato Freezer churns Milk, Sugar and a flavour into gelato, with a Cold Plate beside it', 'stress': 4, 'item': 'minecraft:sugar', 'result': 'vanilla_gelato', 'cold': True, 'fluid': ('minecraft:milk', 4000)},
    {'id': 'soft_serve_machine', 'title': 'Pulling soft serve', 'intro': 'The Soft Serve Machine fills a cone from Milk and a flavour, with a Cold Plate beside it', 'stress': 3, 'item': 'waffle_cone', 'result': 'vanilla_soft_serve', 'cold': True, 'fluid': ('minecraft:milk', 4000)},
    {'id': 'cone_iron', 'title': 'Baking waffle cones', 'intro': 'The Cone Iron bakes Dough and Sugar into Waffle Cones on a burner', 'stress': 2, 'item': 'create:dough', 'result': '3x waffle_cone', 'heat': True},
    {'id': 'ice_shaver', 'title': 'Shaving ice', 'intro': 'The Ice Shaver turns Ice and a topping into shaved ice, with a Cold Plate beside it', 'stress': 2, 'item': 'minecraft:ice', 'result': '2x matcha_shaved_ice', 'cold': True},
    {'id': 'cotton_candy_spinner', 'title': 'Spinning cotton candy', 'intro': 'The Cotton Candy Spinner spins Sugar on a burner', 'stress': 2, 'item': '2x minecraft:sugar', 'result': 'pink_cotton_candy', 'heat': True},
    {'id': 'taffy_puller', 'title': 'Pulling taffy', 'intro': 'The Taffy Puller stretches Caramel and Butter with a flavour into taffy', 'stress': 3, 'item': 'caramel', 'result': '3x vanilla_taffy'},
    {'id': 'rock_candy_crystallizer', 'title': 'Growing rock candy', 'intro': 'The Rock Candy Crystallizer grows candy on a stick from Sugar and Water', 'stress': 2, 'item': 'minecraft:sugar', 'result': '2x clear_rock_candy', 'fluid': ('minecraft:water', 4000)},
    {'id': 'jawbreaker_drum', 'title': 'Coating jawbreakers', 'intro': 'The Jawbreaker Drum tumbles sweets into layered Jawbreakers', 'stress': 4, 'item': 'minecraft:sugar', 'result': 'jawbreaker'},
    {'id': 'custard_pot', 'title': 'Cooking custard', 'intro': 'The Custard Pot cooks Eggs, Sugar and Milk into custard on a burner', 'stress': 2, 'item': 'minecraft:egg', 'result': 'custard', 'heat': True, 'fluid': ('minecraft:milk', 4000)},
    {'id': 'waffle_iron', 'title': 'Ironing waffles', 'intro': 'The Waffle Iron bakes waffles on a burner', 'stress': 2, 'item': 'create:wheat_flour', 'result': '2x waffle', 'heat': True},
    {'id': 'crepe_griddle', 'title': 'Griddling crepes', 'intro': 'The Crepe Griddle cooks thin crepes from Flour, Eggs and Milk on a burner', 'stress': 2, 'item': 'create:wheat_flour', 'result': '2x crepe', 'heat': True, 'fluid': ('minecraft:milk', 4000)},
    {'id': 'mochi_mortar', 'title': 'Pounding mochi', 'intro': 'The Mochi Mortar pounds Cooked Rice and Sugar with Water into mochi', 'stress': 3, 'item': '2x cooked_rice', 'result': '3x mochi', 'fluid': ('minecraft:water', 4000)},
    # Steel Variants chat 10
    {'id': 'alloy_annealer', 'title': 'Annealing alloys', 'intro': 'The Alloy Annealer finishes alloy metals into their signature parts.', 'stress': 6, 'item': 'createevenmorerecipes:stainless_steel_sheet', 'result': 'createevenmorerecipes:polished_stainless_sheet', 'fluid': ('minecraft:water', 4000)},
    {'id': 'pasteuriser', 'title': 'Pasteurising milk', 'intro': 'The Pasteuriser heats milk until it is safe.', 'stress': 6, 'item': None, 'result': None, 'fluid': ('minecraft:milk', 4000), 'fluid_result': ('createevenmorerecipes:pasteurised_milk', 1000)},
    {'id': 'hygienic_mixer', 'title': 'Making cheese', 'intro': 'The Hygienic Mixer makes dairy from Pasteurised Milk.', 'stress': 8, 'item': 'createevenmorerecipes:salt', 'result': '3x createevenmorerecipes:cheese', 'fluid': ('createevenmorerecipes:pasteurised_milk', 4000)},
    {'id': 'cip_washer', 'title': 'Washing in place', 'intro': 'The CIP Washer strips dye and moss with Lye.', 'stress': 6, 'item': 'minecraft:mossy_cobblestone', 'result': 'minecraft:cobblestone', 'fluid': ('createevenmorerecipes:lye', 1000)},
    {'id': 'pickling_bath', 'title': 'Pickling copper', 'intro': 'The Pickling Bath takes the patina off copper with Sulfuric Acid.', 'stress': 4, 'item': 'minecraft:exposed_copper', 'result': 'minecraft:copper_block', 'fluid': ('createevenmorerecipes:sulfuric_acid', 1000)},
    {'id': 'magnetic_separator', 'title': 'Separating parts', 'intro': 'The Magnetic Separator gets some parts back from motors and coils.', 'stress': 8, 'item': 'createevenmorerecipes:inductor_coil', 'result': 'createevenmorerecipes:copper_wire'},
    {'id': 'shot_blaster', 'title': 'Blasting stone smooth', 'intro': 'The Shot Blaster smooths and polishes rock.', 'stress': 6, 'item': '8x minecraft:andesite', 'result': '8x minecraft:polished_andesite', 'compressed': False},
]

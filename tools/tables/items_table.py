"""Plain items and parts (no behaviour of their own), one line each; run tools/tables/gen_items.py after editing.

A line is (id, art, recipes[, options]):
  art      (shape, base[, accent]) with RGB colours; shapes: plate sheet rod tube ring gear coil bolt ingot brick board chip lump
           powder pellets bottle can drum roll fibre crystal pistol nozzle handle bomb mask vest boots
           or "minecraft:item/x@#rrggbb" / "create:item/x@#rrggbb": a recoloured copy of a vanilla or Create texture
  recipes  one or a list of: (kind, inputs, count[, extra])   kind: a processing type of ours ("turning") or Create's ("create:pressing")
                             ("shapeless", inputs, count)
                             ("shaped", ["AB", "BA"], {"A": "x", "B": "#c:y"}, count)
                             ("stonecutting", input, count)
           extra: {"time": ticks, "heat": "heated", "also": ["25% slag"]} (more results). Input specs: tables_common.py
           [] when the item comes from somewhere else (a drop, another table's recipe)
  options  {"name": "Shown Name", "tip": "Tooltip summary.", "when": [("When held", "Does this.")], "tags": ["c:rods/zinc"],
            "stack": 16, "fireproof": True, "fuel": burn ticks, "advancement": (path, parent, title, description[, frame])}

Example:
  ("shot_media", ("pellets", (120, 126, 134)), ("create:mixing", ["2x #c:nuggets/iron", ("minecraft:water", 100)], 4),
   {"tip": "Steel shot. Feeds the Shot Blaster."}),
"""

ITEMS = [
    # Fluid Expansion V: clean water
    ("ion_exchange_resin", ("pellets", (214, 168, 66)), ("create:mixing", ["2x pvc_resin", "sulfur", ("minecraft:water", 250)], 4, {"heat": "heated"}),
     {"tip": "Beads for the _Ion Exchange Column_. Come out spent; salt water regenerates them."}),
    ("spent_resin", ("pellets", (128, 112, 90)), [], {"name": "Spent Resin", "tip": "Full of hardness. An _Ion Exchange Column_ regenerates it with salt."}),
    ("alum", ("crystal", (226, 232, 240)), ("create:mixing", ["minecraft:clay_ball", "sulfur", ("minecraft:water", 250)], 2, {"heat": "heated"}),
     {"tip": "Mix it into water to make _Flocculant_."}),
    ("halite_crystal", ("crystal", (222, 228, 236)), [], {"name": "Halite Crystal", "tip": "Grown in a _Salt Crystallizer_. For decoration."}),
    ("rose_salt_crystal", ("crystal", (232, 146, 138)), [], {"name": "Rose Salt Crystal", "tip": "Grown from Nether Brine in a _Salt Crystallizer_."}),
    ("epsom_salt", ("powder", (236, 236, 230)), [], {"name": "Epsom Salt", "tip": "Crystallized from Deep Brine. For decoration."}),
    # ---- Sifting Industry chat 9: the sea ----
    ("scallop_shell", ("plate", (232, 190, 160)), [], {"tip": "Sifted from _Ocean Sand_. Makes _Shell Bricks_."}),
    ("conch_shell", ("coil", (236, 214, 190)), [], {"tip": "Sifted from _Ocean Sand_. Makes _Mother of Pearl_."}),
    ("pearl", ("pellets", (236, 232, 240)), [], {"tip": "A lucky find in _Ocean Sand_.",
     "advancement": ("workshop/pearl", "workshop/sifter", "Pearl of Great Price", "Sift out a Pearl", "goal")}),
    ("black_pearl", ("pellets", (60, 58, 76)), [], {"tip": "Very rare. Collectors pay well for it."}),
    # ---- Sifting Industry chat 8: soil and life ----
    ("earthworm", ("tube", (188, 116, 112)), [], {"tip": "Sifted from dirt, mud and podzol. Lives in a _Worm Bin_ and makes good bait.",
     "tags": ["createevenmorerecipes:worms", "createevenmorerecipes:fishing_bait/worms"]}),
    ("grub", ("lump", (224, 208, 160)), [], {"tip": "Sifted from podzol and mycelium. Lives in a _Worm Bin_ and makes good bait.",
     "tags": ["createevenmorerecipes:worms", "createevenmorerecipes:fishing_bait/worms"]}),
    ("leaf_mould", ("powder", (112, 84, 52)), ("create:compacting", ["9x #minecraft:leaves"], 2),
     {"tip": "Rotted leaves. Goes into _graded soils_."}),
    # ---- Oil Expansion chat 10 ----
    ("spent_catalyst", ("powder", (74, 70, 66)), [],
     {"tip": "Coked catalyst fines out of the Catalytic Cracker. Burn them clean in a Catalyst Regenerator."}),
    # ---- Sifting Industry chat 6: big screening ----
    ("titanium_screen_panel", ("plate", (188, 190, 200)),
     ("shaped", ["RWR", "WWW", "RWR"], {"R": "#createevenmorerecipes:gated/rods/titanium", "W": "steel_wire"}, 2),
     {"name": "Titanium Screen Panel", "tip": "A woven deck for the _Grand Screening Plant_."}),
    ("titanium_eccentric", ("gear", (178, 180, 192), (110, 116, 130)),
     ("shaped", [" P ", "PSP", " T "], {"P": "#createevenmorerecipes:gated/plates/titanium", "S": "create:shaft", "T": "thermal_mechanism"}, 1),
     {"name": "Titanium Eccentric", "tip": "An off-centre weight that shakes. Goes into the _Grand Screening Plant_ and the _Vibration Motor_."}),
    ("factory_time_upgrade", ("board", (176, 141, 66), (90, 170, 220)),
     ("shaped", [" P ", "BCB", " P "], {"P": "create:precision_mechanism", "B": "#c:plates/brass", "C": "minecraft:clock"}, 1),
     {"name": "Factory Time Upgrade", "tip": "Right-click a Factory Ledger: trips may last _1 hour_ longer. Two at most, never over 8 hours.", "stack": 16,
      "tags": ["createevenmorerecipes:away_time_upgrades"]}),
    ("factory_efficiency_upgrade", ("board", (176, 141, 66), (230, 180, 70)),
     ("shaped", [" P ", "BCB", " P "], {"P": "create:precision_mechanism", "B": "#c:plates/brass", "C": "create:electron_tube"}, 1),
     {"name": "Factory Efficiency Upgrade", "tip": "Right-click a Factory Ledger: _5%%_ more of the measured speed. Two at most, never over 75%%.", "stack": 16,
      "tags": ["createevenmorerecipes:away_efficiency_upgrades"]}),
    # ---- Industry V chat 1: scrapyard and sheet shop ----
    ("firewood", ("rod", (146, 101, 58), (196, 150, 96)), [],
     {"tip": "Split logs from the _Log Splitter_. Burns for _250 ticks_, six to a log.", "fuel": 250, "tags": ["createevenmorerecipes:industry5_items"]}),
    ("steel_strip", ("rod", (128, 134, 143)), [],
     {"tip": "Sheared from a _Steel Plate_ by the _Alligator Shear_. Feeds the _Press Brake_.", "tags": ["createevenmorerecipes:industry5_items"]}),
    ("steel_curved_plate", ("tube", (128, 134, 143)), [],
     {"tip": "Rolled by the _Plate Bending Rolls_ for ducting and boiler shells.", "tags": ["createevenmorerecipes:industry5_items"]}),
    ("galvanized_strip", ("rod", (176, 184, 190)), [],
     {"tip": "Sheared from a _Galvanized Plate_ by the _Alligator Shear_. Feeds the _Press Brake_.", "tags": ["createevenmorerecipes:industry5_items"]}),
    ("galvanized_curved_plate", ("tube", (176, 184, 190)), [],
     {"tip": "Rolled by the _Plate Bending Rolls_ for ducting and boiler shells.", "tags": ["createevenmorerecipes:industry5_items"]}),
    ("stainless_strip", ("rod", (205, 210, 216)), [],
     {"tip": "Sheared from a _Stainless Plate_ by the _Alligator Shear_. Feeds the _Press Brake_.", "tags": ["createevenmorerecipes:industry5_items"]}),
    ("stainless_curved_plate", ("tube", (205, 210, 216)), [],
     {"tip": "Rolled by the _Plate Bending Rolls_ for ducting and boiler shells.", "tags": ["createevenmorerecipes:industry5_items"]}),
    ("steel_channel", ("brick", (128, 134, 143)), [],
     {"tip": "A folded section from the _Press Brake_.", "tags": ["createevenmorerecipes:industry5_items"]}),
    ("galvanized_bracket", ("coil", (176, 184, 190)), [],
     {"tip": "A folded angle from the _Press Brake_.", "tags": ["createevenmorerecipes:industry5_items"]}),
    ("stainless_trim", ("rod", (205, 210, 216), (120, 140, 170)), [],
     {"tip": "A folded edging from the _Press Brake_.", "tags": ["createevenmorerecipes:industry5_items"]}),
    ("phosphated_steel_plate", ("plate", (58, 62, 70)), [],
     {"tip": "A steel plate with a dark _phosphate_ coat, for dark steel finishes.", "tags": ["createevenmorerecipes:industry5_items"]}),
    ("iron_scrap_bale", ("brick", (190, 190, 195)), [],
     {"tip": "Nine _Iron Offcuts_ pressed tight. _4_ bales heated-compact into _3_ ingots.", "tags": ["createevenmorerecipes:industry5_items", "createevenmorerecipes:scrap"]}),
    ("copper_scrap_bale", ("brick", (201, 112, 78)), [],
     {"tip": "Nine _Copper Offcuts_ pressed tight. _4_ bales heated-compact into _3_ ingots.", "tags": ["createevenmorerecipes:industry5_items", "createevenmorerecipes:scrap"]}),
    ("gold_scrap_bale", ("brick", (236, 196, 72)), [],
     {"tip": "Nine _Gold Offcuts_ pressed tight. _4_ bales heated-compact into _3_ ingots.", "tags": ["createevenmorerecipes:industry5_items", "createevenmorerecipes:scrap"]}),
    ("brass_scrap_bale", ("brick", (214, 171, 88)), [],
     {"tip": "Nine _Brass Offcuts_ pressed tight. _4_ bales heated-compact into _3_ ingots.", "tags": ["createevenmorerecipes:industry5_items", "createevenmorerecipes:scrap"]}),
    ("cast_iron_scrap_bale", ("brick", (86, 88, 94)), [],
     {"tip": "Nine _Cast Iron Offcuts_ pressed tight. _4_ bales heated-compact into _3_ ingots.", "tags": ["createevenmorerecipes:industry5_items", "createevenmorerecipes:scrap"]}),
    ("titanium_scrap_bale", ("brick", (196, 188, 176)), [],
     {"tip": "Nine _Titanium Offcuts_ pressed tight. _4_ bales heated-compact into _3_ ingots.", "tags": ["createevenmorerecipes:industry5_items", "createevenmorerecipes:scrap"]}),
    # ---- Steel Variants chat 8: armour ----
    ("ballistic_plate", ("plate", (86, 96, 82), (150, 160, 140)), [],
     {"tip": "Stamped from two _Armour Plates_ by the _Drop Press_. Goes into _Armour Steel_ armour."}),
    ("blast_hinge", ("gear", (96, 108, 92)), [],
     {"tip": "Stamped by the _Drop Press_. Hangs a _Bulkhead Door_."}),
    # ---- Industry V chat 2: boiler shop and steelwork ----
    ("steel_rivets", ("bolt", (150, 154, 162)), [],
     {"tip": "Set by the _Riveting Press_. Hold boiler shells and drums together.", "tags": ["createevenmorerecipes:industry5_items"]}),
    ("boiler_shell", ("drum", (108, 114, 124)), [],
     {"tip": "A riveted barrel of two curved plates, from the _Riveting Press_.", "tags": ["createevenmorerecipes:industry5_items"]}),
    ("steel_dished_end", ("ring", (132, 138, 148)), [],
     {"tip": "The domed cap of a boiler drum, pressed by the _Riveting Press_.", "tags": ["createevenmorerecipes:industry5_items"]}),
    ("boiler_drum", ("drum", (80, 86, 98), (190, 150, 90)), [],
     {"tip": "A shell with both ends riveted on. The _Boiler Shop_ builds Steel Fluid Tanks around it.", "tags": ["createevenmorerecipes:industry5_items"]}),
    # Industry V chat 3: balancing and precision
    ("unbalanced_steel_rotor", ("gear", (132, 138, 148), (190, 90, 60)),
     ("shaped", [" P ", "RTR", " P "], {"P": "#createevenmorerecipes:gated/plates/steel", "R": "#createevenmorerecipes:gated/rods/steel", "T": "thermal_mechanism"}, 1),
     {"tip": "Spins off centre. A _Balancing Machine_ turns it into a _Steel Rotor_; a worn out rotor comes back as this."}),
    ("unbalanced_titanium_rotor", ("gear", (188, 190, 200), (190, 90, 60)),
     ("shaped", [" P ", "RTR", " P "], {"P": "#createevenmorerecipes:gated/plates/titanium", "R": "#createevenmorerecipes:gated/rods/titanium", "T": "thermal_mechanism"}, 1),
     {"tip": "Spins off centre. A _Balancing Machine_ turns it into a _Titanium Rotor_."}),
    ("unbalanced_carbon_steel_rotor", ("gear", (86, 90, 100), (190, 90, 60)),
     ("shaped", [" P ", "RTR", " P "], {"P": "#createevenmorerecipes:gated/plates/carbon_steel", "R": "#createevenmorerecipes:gated/rods/carbon_steel", "T": "thermal_mechanism"}, 1),
     {"tip": "Spins off centre. A _Balancing Machine_ turns it into a _Carbon Steel Rotor_."}),
    ("balance_weight", ("bolt", (170, 176, 180)), ("create:pressing", ["#c:nuggets/zinc"], 1),
     {"tip": "Small clip-on weights for the _Balancing Machine_."}),
    ("quartz_abrasive_wheel", ("ring", (226, 222, 214), (120, 110, 100)), [],
     {"tip": "Made in the _Wheel Press_. Grinds steel on the _Surface Grinder_."}),
    ("emerald_abrasive_wheel", ("ring", (90, 170, 120), (120, 110, 100)), [],
     {"tip": "Made in the _Wheel Press_. Grinds titanium on the _Surface Grinder_."}),
    ("diamond_abrasive_wheel", ("ring", (130, 210, 220), (120, 110, 100)), [],
     {"tip": "Made in the _Wheel Press_. Grinds carbon steel on the _Surface Grinder_."}),
    ("ground_steel_plate", ("plate", (176, 184, 196)), [], {"tip": "Ground flat on the _Surface Grinder_."}),
    ("ground_titanium_plate", ("plate", (216, 220, 232)), [], {"tip": "Ground flat on the _Surface Grinder_."}),
    ("ground_carbon_steel_plate", ("plate", (120, 126, 140)), [], {"tip": "Ground flat on the _Surface Grinder_."}),
    ("gauge_block", ("ingot", (198, 204, 214), (80, 120, 180)), [],
     {"tip": "A reference block of known size, from the _Calibration Bench_."}),
    ("precision_bearing", ("ring", (204, 208, 218), (200, 160, 80)), [],
     {"tip": "A bearing matched against _Gauge Blocks_."}),
    ("vibration_probe", ("rod", (110, 120, 140), (200, 90, 60)), [],
     {"tip": "A calibrated pickup for the _Vibration Monitor_."}),
    # Fluid Expansion V chat 5: fish farming
    ("fish_feed", ("pellets", (150, 115, 70)), ("create:mixing", ["minecraft:wheat", "minecraft:bone_meal"], 4),
     {"tip": "Feeds the fish in a Fish Hatchery and a Raceway."}),
    ("cod_fry", ("lump", (170, 150, 110)), [], {"tip": "Young cod. Grow them in a Raceway."}),
    ("salmon_fry", ("lump", (200, 110, 90)), [], {"tip": "Young salmon. Grow them in a Raceway."}),
    # Industry V chat 4: carbon composites
    ("precursor_fibre", ("fibre", (226, 226, 232)), [], {"tip": "Spun in a _Wet Spinner_. Baked into _Carbon Tow_."}),
    ("carbon_tow", ("coil", (52, 52, 58)), [], {"tip": "Baked in a _Carbonising Oven_. Press it into _Carbon Fibre_."}),
    ("carbon_fibre", ("fibre", (36, 36, 42)), ("create:pressing", ["carbon_tow"], 2),
     {"tip": "Stronger than steel for its weight.",
      "advancement": ("industry5/carbon_fibre", "createevenmorerecipes:industry5/carbonising_oven", "Black Gold", "Make Carbon Fibre")}),
    ("carbon_cloth", ("sheet", (44, 44, 52)), ("shaped", ["FF", "FF"], {"F": "carbon_fibre"}, 1), {"tip": "Woven Carbon Fibre."}),
    ("carbon_prepreg", ("sheet", (70, 60, 48)), ("create:filling", ["carbon_cloth", ("createevenmorerecipes:epoxy_resin", 250)], 1),
     {"tip": "Cloth soaked in resin. A _Curing Oven_ sets it."}),
    ("carbon_composite_sheet", ("plate", (32, 34, 40)), [], {"tip": "Cured carbon composite, for armour, gliders and tanks."}),
    ("wet_tank_winding", ("drum", (90, 82, 66)), [], {"tip": "Still wet. Cure it in a _Curing Oven_."}),
    ("composite_tank_shell", ("drum", (34, 36, 44)), [], {"tip": "A wound carbon pressure shell for the _Composite Tank_."}),
    ("wet_composite_tube", ("tube", (90, 82, 66)), [], {"tip": "Still wet. Cure it in a _Curing Oven_."}),
    ("composite_tube", ("tube", (34, 36, 44)), [], {"tip": "A light, stiff carbon tube."}),
    ("composite_end_fitting", ("ring", (150, 156, 170)), ("shaped", ["SP", "PS"], {"S": "composite_tube", "P": "#gated/plates/carbon_steel"}, 2),
     {"tip": "Threaded ends that close a wound tank."}),
    # Kitchen: plates are fired from clay blanks, so a Clay Ball still smelts into a Brick
    ("unfired_plate", ("disc", (162, 168, 182), (146, 152, 166)), ("shaped", ["CCC"], {"C": "minecraft:clay_ball"}, 3),
     {"tip": "A soft clay blank. Smelt it into a _Dinner Plate_."}),
    # Dread trials: the key of the purple vault (from the Dread spawner and its champion)
    ("dread_key", "minecraft:item/ominous_trial_key@#9040d0", [], {"tip": "Opens a _Dread Vault_, once per player."}),
    # Dread trials: trophies of the Dread Sanctum and the purple vault
    ("guardian_skull", ("mask", (120, 72, 168), (232, 190, 255)), [], {"tip": "A trophy of the _Dread Guardian_.", "stack": 16, "tags": ["createevenmorerecipes:dread_trophies"]}),
    ("champion_sigil", ("disc", (132, 72, 196), (232, 190, 255)), [], {"tip": "A trophy of a _Dread champion_.", "tags": ["createevenmorerecipes:dread_trophies"]}),
    ("sanctum_idol", "minecraft:item/totem_of_undying@#9040d0", [], {"tip": "A rare trophy from the _Dread Vault_.", "tags": ["createevenmorerecipes:dread_trophies"]}),
    # War Ruins: the key of the War Chest vaults
    ("war_chest_key", "minecraft:item/trial_key@#b9803c", [], {"name": "War Chest Key", "tip": "Opens a _War Chest_ in a ruin."}),
    # Dread trials chat 3: from the Dread vault and Guardian only; four make a Dreadite Ingot
    ("dreadite_shard", ("crystal", (132, 72, 196), (232, 190, 255)), [], {"tip": "Found in _Dread Vaults_. Four make a _Dreadite Ingot_."}),
    # War Ruins chat 3: only from the ruins
    ("warforged_plate", ("plate", (86, 78, 74), (176, 62, 44)), [], {"tip": "Old war plate. Found only in ruins.", "stack": 64}),
    # War Ruins II: the Iron Legion campaign (intel from the battlefields' war chests)
    ("intel_flight_log", ("sheet", (196, 172, 120)), [], {"name": "Flight Log", "tip": "Legion intel from the _Crashed Dreadnought_.", "stack": 16}),
    ("intel_manifest", ("sheet", (150, 178, 190)), [], {"name": "Cargo Manifest", "tip": "Legion intel from the _Drowned Dock_.", "stack": 16}),
    ("intel_firing_orders", ("sheet", (190, 130, 100)), [], {"name": "Firing Orders", "tip": "Legion intel from the _Artillery Fort_.", "stack": 16}),
    ("intel_timetable", ("sheet", (160, 160, 168)), [], {"name": "Troop Timetable", "tip": "Legion intel from the _Rail Depot_.", "stack": 16}),
    ("intel_dispatch", ("sheet", (170, 70, 60)), [], {"name": "Sealed Dispatch", "tip": "Legion intel from the _Nether Siege Camp_.", "stack": 16}),
    ("war_dossier", ("plate", (108, 84, 60), (196, 40, 36)), ("shapeless", ["intel_flight_log", "intel_manifest", "intel_firing_orders", "intel_timetable", "intel_dispatch"], 1),
     {"name": "War Dossier", "tip": "Read it to draw the map to the _Warlord's Stronghold_.", "stack": 1}),
    # War Ruins II chat 3: siege spoils (loot only)
    ("legion_insignia", ("plate", (60, 56, 64), (216, 176, 64)), [], {"name": "Legion Insignia", "tip": "Spoils of a siege you called."}),
    ("warlord_sigil", ("plate", (120, 30, 28), (240, 196, 80)), [], {"name": "Warlord's Sigil", "tip": "The Warlord's seal.", "stack": 16}),
    # Trial Chambers expansion chat 2
    ("overseer_key_fragment", ("chip", (188, 108, 76), (110, 200, 170)), [], {"tip": "A piece of the _Overseer's_ key. Found in the new trial chamber rooms."}),
    ("overseer_key", "minecraft:item/trial_key@#4fae90", ("shaped", ["FF", "FF"], {"F": "overseer_key_fragment"}, 1),
     {"tip": "Wakes _the Overseer_ at the lever of their wing.", "stack": 16}),
    ("overseer_core", ("gear", (110, 200, 170), (222, 132, 88)), [], {"tip": "Taken from _the Overseer_. Trial gear is built around it.", "fireproof": True}),
    ("rime_key_shard", ("chip", (150, 214, 240), (236, 252, 255)), [], {"tip": "A shard of the _Rimewarden's_ key. Found in the Frozen Vaults."}),
    ("rime_key", "minecraft:item/trial_key@#8fd8f4", ("shaped", ["FF", "FF"], {"F": "rime_key_shard"}, 1),
     {"tip": "Wakes _the Rimewarden_ at the lever of their hall.", "stack": 16}),
    ("rimewarden_core", ("gear", (150, 214, 240), (236, 252, 255)), [], {"tip": "Taken from _the Rimewarden_. It never thaws.", "fireproof": True}),
    # Bad Omen chat 1
    ("gloom_pulp", ("lump", (108, 72, 124)), ("create:milling", ["gloomroot"], 2, {"also": ["25% gloom_pulp"]}),
     {"tip": "Milled _Gloomroot_. Mixed into _Omen Extract_."}),
    ("omen_focus", ("ring", (128, 96, 176)), ("shaped", [" A ", "APA", " A "], {"A": "minecraft:amethyst_shard", "P": "create:precision_mechanism"}, 1),
     {"tip": "Steadies the mix of _Omen Extract_. Usually comes back out.", "stack": 16}),
    ("tempered_omen_focus", ("ring", (196, 112, 64)),
     ("shaped", [" S ", "SFS", " T "], {"S": "#c:plates/brass", "F": "omen_focus", "T": "thermal_mechanism"}, 1),
     {"tip": "Lets _Omen Essence_ jump two levels. Usually comes back out.", "stack": 16, "gate": "thermal"}),
    ("omen_essence", ("crystal", (84, 44, 108), (150, 232, 200)), [],
     {"tip": "Drawn from illagers by an _Omen Collector_."}),
]

---
name: small-items-plan
description: "Small Items plan, 2026-12-20: ~36 small component items (electronic, mechanical, fluid, optical/sensor parts like the Electron Tube) + 4 assembler machines + gadgets, 26 features in 5 sequential chats; package components/; ALL 5 chats DONE (v1.0.125, .127, .130, .133, .135); plan finished"
metadata:
  node_type: memory
  type: project
  chat_topic: SmallItems
  originSessionId: 8e3dba7f-b16e-4206-bc18-3aca09f793d6
  modified: 2026-12-20T20:17:36.483Z
---

Planned 2026-12-20 (`/plan-update more small items like the electron tube`). Package `components/` (holder `Components`, client `components/client/`, JEI `compat/jei/components/`), generators `tools/components/` (one table `comp_table.py` -> textures, tags, lang, recipes, like `tools/smallparts/forms.py`), guide `guide/systems/components.md` (add to `guide/README.md` in chat 1), advancement root `components/root`. Builds on Bits & Bobs (shared `BitsMachineBlock` / `BitsMachineBlockEntity` / `BitsRecipe`: copy that pattern so a machine = table row), Hardware (`PartUsageTooltips`, Machine Upgrades `hardware/upgrade/`), Quartz tubes, FE4 chips (`fluids4/chips/Chips`: Microchip, Logic Chip).

## User decisions
- Kinds wanted: ALL four: electronic parts, fluid parts, mechanical / clockwork, optical / sensor.
- Role: **required parts in NEW recipes only** (new machines, gadgets, upgrades, blocks). Existing recipes are NOT rewritten.
- Plan approved as presented 2026-12-20; model + effort per chat are my suggestions; stretch items 11, 16, 22, 24 droppable.

## Design (decided in the plan)
- Gate = the machine that makes the part. Component Assembler (Brass, Frontier-safe: no Bronze/Cast Iron/Steel/Blazesteel/Thermal Mechanism), Precision Assembler and Vacuum Sealer (Thermal-gated: crafting recipe holds a Thermal Mechanism), Optics Bench (Titanium, uses Microchip / Logic Chip).
- Parts are MACHINE-ONLY and return no metal: no salvage, offcut, melting or recycler route; nothing feeds the ore line; metal inputs use `gated/` tags; generator should fail if another recipe type consumes a part (copy Bits & Bobs `ALLOWED_CONSUMERS`).
- Tag `createevenmorerecipes:components` (+ per kind) so the Hardware "Used in" tooltip also lists component uses.
- Id clashes to avoid (already blocks): `thermocouple`, `capacitor_bank`, `piezo_generator`, `superconductor_winder`; name the sensor item Thermopile, the part Capacitor is fine. `nichrome_wire`, `copper_wire`, `glass_tube`, `gas_tube`, springs, lenses, gaskets, `microchip`, `logic_chip` exist.

## Features and chats (sequential, each merged into main via /finish before the next)
1. **Chat 1 DONE 2026-12-20 (merged into main as v1.0.125):** (1) Framework (package, table, textures, tags, JEI "Component Catalog", guide, root advancement); (2) Component Assembler (`component_assembly`); (3) Passive parts: Resistor, Capacitor, Inductor Coil, Ferrite Magnet, Fuse, Bare PCB; (4) Precision Assembler; (5) Active parts: Diode, Transistor, Relay, Piezo Element, LED, Circuit Board.
2. **Chat 2 DONE 2026-12-20 (merged as v1.0.127):** (6) Escapement, Cam, Ratchet, Governor Weight, Clutch Plate, Planetary Gear Set; (7) Servo Motor, Stepper Motor; (8) Check Valve, Diaphragm, O-Ring, Nozzle Tip, Impeller, Filter Element; (9) Heating Element (Nichrome wire), Pressure Sensor; (10) Vacuum Sealer; (11) Component Cabinet + Kitting packs (STRETCH, copy Parts Cabinet / Kitting Bench).
3. **Chat 3, Optical, sensor, graded (Sonnet high):** (12) Optics Bench; (13) Photodiode, Laser Diode, Prism, Mirror, Fibre Optic Strand; (14) Gyroscope, Hall Sensor, Radio Antenna, Accelerometer; (15) Graded parts (Basic / Industrial / Precision Resistor, Capacitor, Inductor, Servo); (16) Quartz Oscillator tied to quartz types (STRETCH).
4. **Chat 4, Consumers (Sonnet high; Opus high only if a mixin is needed):** (17) Multimeter handheld (stress, progress, fluid, heat); (18) Infrared Thermometer + Pressure Gauge; (19) Laser Rangefinder + Gyro Compass (`SableCompat`, degrade without Sable); (20) Servo Kit + Governor Kit as new Machine Upgrade kinds; (21) Check Valve pipe block + Fibre Optic Light Pipe (event-driven, no area scans); (22) Signal Relay block (STRETCH).
5. **Chat 5, Twins, decor, polish (Sonnet medium; haiku agent for bulk decor JSON, sonnet agent for Ponder):** (23) Compressed twins of the four machines; (24) Parallel Component Assembler (STRETCH); (25) Decor: Circuit Panel blocks, Fibre Lamp; (26) ~6 Ponder scenes, JEI info pages, advancements audit, lang, guide + `gen_guide_toc.py`, `check_all`, `check_boot --sable`.

## Extras to fold in per chat
Display source on every machine, JEI info page, 2-3 advancements, lang via `lang_add.py`, guide section, `check_all.py` per chat; Ponder only in chat 5. Item textures are generated (pixel scripts), never checked by eye.

## VERIFY before building
- Chat 1: can `BitsMachineBlock` / `BitsRecipe` be reused or copied for `component_assembly` (`java_outline.py`); `reg_find.py` every new id.
- Chat 3: FE4 chat 4 (glass / fibre, branch fluids4-chat4) and the Frontier+Workshop plan (textiles, fibre) may add fibre items: reuse theirs, check for duplicate Fibre Optic ids; Glass Fibre Mat exists.
- Chat 4: `MachineUpgradeItem.Kind` + `MachineUpgradeState` hooks for new kinds; how Create goggle info (`IHaveGoggleInformation`) can be read for the Multimeter without a mixin (`create_src.py`).
- Chat 5: whether `check_supercompressed.py` requires Supercompressed twins (Bits & Bobs chat 4 had only Compressed twins).

## Rules that bite
No infinite metal (no part returns metal), Thermal gate on Precision Assembler / Vacuum Sealer, Frontier-safe Component Assembler, gated metal tags, Sable for distance / heading gadgets, hand-copied numbers into lang, JEI and guide. Machine-pumped fluids (none planned) would go in `OWN_NATURAL_FLUIDS`. Run `gen_ponder_lang.py` last after lang-writing generators.

## Why
User loves extra content: 26 features over 5 chats. No new gate or mixin planned, so Sonnet throughout. Parts first (chats 1-3), consumers in chat 4 so every part has a use, polish last. Parallel plans (FE4, Cryosteel, Culinary, Frontier+Workshop) share only lang, tags and `mod_version`: run chats sequentially, each merged first. Related: [[fluid-expansion-4-plan]], [[finished-updates]].

## Chat 1 facts (built)
- Guide `guide/systems/components.md`; tools `tools/components/{comp_table,gen_components,gen_components_assets,gen_components_lang}.py`; package `components/` (`Components`, `ComponentMachineBlock extends BitsMachineBlock`, `ComponentPartItem`). Machines REUSE `BitsMachineBlockEntity` + `BitsRecipe` (layout 4 input / 4 output slots, `Components.LAYOUT`): a machine = a table row + a `Components.machine(...)` line + JEI line + `gates.json` pattern (Thermal) + `tag_add mineable/pickaxe`.
- 12 parts built (6 passive, 6 active); a machine recipe has at most 4 different inputs. `ALLOWED_CONSUMERS` in gen_components.py = `crafting/components`: later chats' new crafting dirs must be added there. `components` tag is nested in `hardware_parts`.
- Catalog JEI built from `Components.PARTS` (no JSON). Not seen in game: icons, models, machines never run with a motor (no temp game test); smoke tests pass.
- Chat 2 notes: `o_ring` / `grommet` already exist (Bits soft parts, reuse); `quartz_oscillator` exists (chat 3 item 16).

## Chat 2 facts (built)
- 15 parts + Vacuum Sealer (`vacuum_sealing`, 8 SU, Thermal: crafting holds Thermal Mechanism + 2 Relays + Mechanical Pump; `gates.json` pattern extended). Kinds now: passive + mechanical (Component Assembler), active + drive (Precision Assembler: Planetary Gear Set, Servo, Stepper), fluid (Vacuum Sealer: Check Valve, Diaphragm, Nozzle Tip, Impeller, Filter Element, Heating Element, Pressure Sensor). 27 parts, 3 machines. Catalog JEI = one page per kind (names the kind's first part's machine, so keep one machine per kind).
- Deviations: O-Ring NOT remade (Bits soft part exists); item 11 Component Cabinet + kitting packs DROPPED: Parts Hopper / Cabinet already take components (`components` nested in `hardware_parts`). Heating Element uses `createevenmorerecipes:gated/wires/nichrome`.
- No consumers yet for motors / sensors / valves: chat 4 uses them. Chat 3 must add its kinds to `comp_table.KINDS`, `Components.PARTS`, ICONS, lang catalog keys (gen_components_lang) and `ALLOWED_CONSUMERS` for new crafting dirs. Not seen in game: icons, Vacuum Sealer model; machines never run with a motor.


## Chat 3 facts (DONE 2026-12-20, merged as v1.0.130)
- Machine named **Photonics Bench** (`photonics_bench`, `photonic_assembly`, 12 SU, Titanium + Thermal): `optics_bench` is the TACZ armory block. 19 parts: optical (Mirror, Photodiode, Laser Diode, Beam Splitter, Fibre Optic Strand), sensors on the Precision Assembler (Hall Sensor, Radio Antenna, Accelerometer, Thermopile, Crystal Resonator, Gyroscope), industrial grade (Precision Assembler) and precision grade (Photonics Bench) Resistor / Capacitor / Inductor / Servo. 46 parts, 4 machines. `prism` reused (Prismatic Quartz item); stretch item 16 became the Crystal Resonator part (`quartz_oscillator` is a block).
- Chat 4 consumers: Thermopile -> Infrared Thermometer; Pressure Sensor -> Pressure Gauge; Gyroscope / Radio Antenna / Accelerometer / Hall Sensor / graded servos -> Laser Rangefinder, Gyro Compass, Servo / Governor Kits. Not seen in game: icons (graded = base icon + corner badge), Photonics Bench model.

## Chat 4 facts (DONE 2026-12-20, merged as v1.0.133)
- Package `components/gadgets/` (`ComponentGadgets`), generator `tools/components/gen_gadgets.py` (11 shapeless recipes in `crafting/components_gadgets`, in `ALLOWED_CONSUMERS`). Built: Multimeter, Infrared Thermometer, Pressure Probe (not "gauge": block exists), Laser Rangefinder, Gyro Compass, One-Way Valve (buffer block, no pipe behaviour), Fibre Light Pipe, Servo / Precision Servo Kit (min RPM x0.5 / x0.25) and Governor / Precision Governor Kit (cap 64 / 128 RPM) as new `MachineUpgradeItem.Kind.SERVO` / `GOVERNOR` (hooks `effectiveRequiredRpm()` + cap in `processTick`). `SableCompat.headingDegrees` / `speedAt` added.
- Dropped: stretch item 22 Signal Relay (the Fibre Light Pipe covers the signal-lamp idea). No mixin needed. Not seen in game: icons, block models, kits on a running machine, Sable gadgets on a live sub-level. Ponder / JEI polish / twins for chat 5 (Servo/Governor kits have no Ponder yet).

## Chat 5 facts (DONE 2026-12-20, merged as v1.0.135)
- Four Compressed twins (`gen_twins.py`, Titanium: NOT in check_supercompressed), decor Circuit Panel set + Fibre Lamp (`gen_decor.py`), 3 Ponder scenes (`components/ponder/`). Stretch 24 (Parallel Component Assembler) dropped. Not seen in game: twin models, decor textures, scenes.

---
name: supercompressed-plan
description: "2026-12-18 plan for a tier above Compressed (\"Supercompressed\"): Bronze->Titanium, Steel->Blazesteel, Cast Iron->Fortified Steel; chats 1-4b + Fortified Steel 5a/5b built and on main (v1.0.57-1.0.71); all chats done incl. 5c and the Industry IV Steel twins (chat 8, v1.0.77)"
metadata:
  node_type: memory
  type: project
  originSessionId: b901657f-2b3b-40a7-983f-b5348e16662e
  modified: 2026-12-19T18:01:21.583Z
---

Planned 2026-12-18 (branched off main at v1.0.55). Goal: Compressed machines with no further upgrade get a third tier, **Supercompressed**.

**Ladder (by the metal of the Compressed recipe's sheet block):**
- Bronze-graded Compressed (~51 machines) -> Supercompressed with **Titanium** sheet blocks.
- Steel-graded Compressed (~45) -> Supercompressed with **Blazesteel** sheet blocks.
- Cast Iron-graded Compressed (8: Pyrolysis Retort, Soul Still, Desalter, Delayed Coker, Mercury Still, Sewage Digester, Glass Tank Furnace, Concrete Mixer) -> Supercompressed with **Fortified Steel**, the new metal between Steel and Titanium (decided 2026-12-18, built in chat 5a/5b). Until chat 5c the 8 machines have no Supercompressed version (the check_all exempt list names them).
- Already Titanium/Blazesteel Compressed (tiered fluid sets, Ball Mill, Cone Crusher, Distillation Column, Steam Hammer, Compressed Parallel line, Industry III frame segments): **no change**. Press/Mixer/Deployer/Trip Hammer/Dual Arm/Assembly Station already have Compressed Parallel: skip.
- Parallel-row machines without a Compressed Parallel tier (Dip Tank, Fermentation Vat, Coil Winder, Chemical Reactor, Electrolyzer): DO get Supercompressed (user confirmed).
- Not decided / left for later: Iron generators (Water Wheel, Windmill Bearing), Brass (Packager, Frogport), Nichrome (Induction Heater).

**Stats (user-approved), relative to Compressed:** 4x stress, 4x tanks, 2x slots, 1.5x speed, 2x batch size.

**Design:** `CompressionTier` (NONE/COMPRESSED/SUPER) added to `compressed_kinetics/CompressedMachine`; `isCompressed()` stays true for Supercompressed so existing mixins keep working. Reuse the Compressed BE class under its own BlockEntityType; no new tickers. Upgrade recipe = Compressed machine + ring of Titanium/Blazesteel sheet blocks + the Compressed recipe's mechanism (Thermal gate kept; use `gated/` tags). One generator `tools/supercompressed/` derives models, blockstates, loot, recoloured textures, recipes, lang from the Compressed ones; rerun leaves git clean.

**Split (sequential, each merged to main first):** 1 foundation + kinetic pilot; 2 the Workshop-base machines; 3 (+3b) Fluid Expansion / Quartz / Redstone / Hardware / Nature one-offs; 4 leftovers + JEI pages, Ponder, extras (+4b the Fluid Expansion III twins); 5 Fortified Steel (5a metal + route, 5b parts / decor / Bearing Kit + Gearset / Ponder, 5c the 8 Cast Iron machines).

Name "Supercompressed" confirmed by user ("Ultra" is taken by Ultra Glue/Ultra heat).

**Why:** several Compressed machines are dead ends; user wants a progression rung past them. **How to apply:** when the user says "begin compressed chat N" (matching the split above), follow it; update the guide and run check_all before committing. Visuals never checked by eye in earlier updates. Related: [[finished-updates]], [[extensions-plan]].

**Chats 1-4b DONE, merged into main** (v1.0.57 foundation + pilot, v1.0.59 26 Workshop-base machines, v1.0.61 chat 3 22 machines, v1.0.63 chat 3b 26 Nature/Armory/Maintenance/Lubrication machines, v1.0.64 Item Vacuum + Coke Oven / Blast Furnace controllers + JEI pages + Ponder + Ultra Glue, v1.0.66 nine Fluid Expansion III twins). The mechanism (`WorkshopMachines.registerSuper` + `typeOf`, the `SupercompressedMachines*` tables, generator `AUTO` list, `VacuumTier.SUPER`, `fluids3/Tiered` SUPER, the 3x oil fix) is in `guide/systems/compressed.md` ("Supercompressed tier", "Chat 2" to "Chat 4b"); `PENDING` in `tools/check_supercompressed.py` was empty after 4b, but every Industry IV chat adds Compressed twins that land in `PENDING` (4 Steel twins from Industry IV chat 4 at 2026-12-19; chats 5-7 add more): a small "chat 4c"-style pass (Supercompressed entries + generator `AUTO` + client/JEI twins) clears them. Not done: Water Wheel / Windmill / Spout-Drain full-stack extras, Nature arm points. Super stats for generators (Copper Kettle 48 RPM x4 capacity, Horse Gin +12 RPM x5) are a judgement call: tell the user if they want them changed. Visuals never checked in a client; no Sable run (no mixin changes).

**Fortified Steel (chat 5) 5a + 5b DONE, merged** (5a v1.0.69: `UtilityMetal.FORTIFIED_STEEL`, grade 5, Tempering Bath 1 Steel Ingot + 1 Salt + 250 mB Ammonia -> 1 ingot, 140 ticks in `gen_alloy_recipes.py`, molten + casts + advancements + JEI via `tools/fortified/gen_fortified.py`; 5b v1.0.71: decor via `tools/fortified/gen_fortified_decor.py`, `MachineUpgrades.FORTIFIED_BEARING_KIT` (stress x0.62) / `FORTIFIED_GEARSET` (x2.25 speed, x1.20 stress), Ponder `fortified/nitriding` + `fortified/decor`; Fabrication/Salvager integration deliberately skipped, like Carbon Steel). Guide `systems/fortified.md`. After adding a utility metal also rerun `tools/extensions/gen_extensions.py` and `tools/gen_ponder_lang.py` (check_all gen-drift otherwise). Merge conflicts in `en_us.json`: `git checkout --ours`, then rerun the generators (never Read it).

**Chat 5c DONE and MERGED into main (2026-12-19, v1.0.74, merge c17197b86; worktree and branch deleted):** the 14 Cast Iron machines -> Fortified Steel (`SupercompressedMachines5c`, generator `LINES["fortified_steel"]`, frame texture as the visual tell, guide `compressed.md` "Chat 5c"). Also fixed the old `gen_fluid_recipes.py` failure: the Grand Multiblock air plant now consumes 1000 mB Liquid Air -> 700 LN2 + 200 LOX, and the generator rule allows Liquid Oxygen from recipes that consume Liquid Air; check_all is fully green. Left: `PENDING` in `check_supercompressed.py` (4 Industry IV Steel twins: Wire Drawing Bench, Shot Peening Cabinet, Tube Mill, Ultrasonic Flaw Detector) + chats 6-7 twins. Industry IV chat 6 (branch `industry4-6`, was 1.0.73) still unmerged: needs a rebase and a version bump above 1.0.74. Running one generator alone (e.g. `gen_fluid_recipes.py`) deletes `recipe/fermenting/cheese.json` + `wood_mash.json` (the Nature generators rewrite them in check_all): `git checkout` them. The Compressed Concrete Mixer / Glass Tank Furnace are flat cubes without bigger tanks / renderers (existing gaps, not fixed).

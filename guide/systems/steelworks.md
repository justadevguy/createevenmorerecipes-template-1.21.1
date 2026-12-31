# Steel Works update (Steel expansion)

Status: **spec written 2026-12-11.** Branch `steel-works` (worktree `.worktrees/steel-works`). Part 2 of 2 (Part 1: `ironworks.md`). Package `steelworks/`, holder `SteelWorks`, client `steelworks/client/SteelWorksClient`, advancement root `advancement/steelworks/root`.

**Not built yet:** the blocks from `SteelWorks.machine(...)` share `SteelWorksBlockEntity`, one plain tank plus the Fire Suppression Sprinkler, the two gas / cryo traps and the Foam Cannon. No other one processes anything, whatever its tooltip or JEI page says.

## Rules
- Thermal gate: every Steel Works machine/block recipe contains `#c:plates/steel`, `#c:flanges/cast_iron`, or `chemical_mechanism`.
- **No infinite metal.** `stainless_steel` outputs no more ingots than it takes in (2 Steel + 1 Copper + 1 Zinc -> 4 Stainless Steel). `spring_steel` already exists in `UtilityMetal` and is reused.
- Hand-copied numbers (lang, JEI info, guide) change together.

## Stages
- **S0 Stainless Steel**: `UtilityMetal.STAINLESS_STEEL` + Alloy Hearth recipe (superheated, 2 Steel + 1 Copper + 1 Zinc -> 4) + gated tags.
- **S1 Pressure & Heat Treatment**: `steel_pressure_vessel` (multiblock fluid/pressure tank), `heat_treatment_furnace` (heats + quenches parts into Tempered grade), `annealing_oven` (stress-relieves parts).
- **S2 Power & Pneumatics**: `fuel_cell_stack` (Hydrogen + Oxygen -> SU + Water), `hydrogen_boiler` (Dry Hydrogen -> Steam), `steam_accumulator` (SU/steam buffer), `compressed_air_receiver`, `pneumatic_drill_rig` (block breaker).
- **S3 Hydraulics & Fire/Safety**: `hydraulic_press` (Gear Oil actuated heavy press), `hydraulic_lift` (fluid-powered platform), `fire_suppression_sprinkler` (extinguishes fires), `foam_cannon` (area denial), `fractionating_tray` (early steel distillation).
- **S4 Tier Gaps & Logistics** (the Compressed Steam Cracker, Hydrotreater and Prilling Tower live with their base machines now: `compressed.md`): `steel_pipe_bridge` (long-span corrosion-proof pipe), `blast_hatch` (reinforced door/airlock), `steel_winch` + `steel_cable` (Sable-aware), `electroplating_bath` (decor finish), `hot_rolling_line` (belt-fed rolling), `smart_boiler_controller` (redstone/comparator).
- **S5 Fluids, Welding, Traps & Decor**: `arc_welder` + `welding_rod`, `flamethrower` (TaCZ/fuel tie-in), `chlorine_gas_trap`, `cryo_freezer_trap`, `steel_spike_pit`, `steel_girder`, `steel_scaffold`, `corrugated_steel_panel`, `enamelled_steel_block` (4 colours).
- **S6 Polish**: Ponder scenes (`SteelWorksPonder`), advancements (`advancement/steelworks/`), JEI info pages (`SteelWorksJEI`).

## As built
- **S0**: `UtilityMetal.STAINLESS_STEEL` (`0xFFD0D8E0`), Alloy Hearth recipe (2 Steel + 1 Copper + 1 Zinc -> 4 Stainless Steel, superheated), `tools/check_gated_tags.py` updated.
- **S1-S5**: `steelworks/SteelWorks.java`, `SteelWorksBlock.java`, `SteelWorksBlockEntity.java`, `BlastHatchBlock.java`, `SteelSpikePitBlock.java`, `WeldingRodItem.java`, `FlamethrowerItem.java`.
- **S6**: `SteelWorksClient.java`, `SteelWorksPonder.java`, `compat/jei/steelworks/SteelWorksJEI.java`, `tools/steelworks/gen_steelworks_assets.py`, `advancement/steelworks/` (root + 9 children).

Note: `compressed_gas_turbine` (Fluid Expansion, `fluids/turbine/`) and `steel_catwalk` (Industry, `industry/decor/SteelDecor`) already exist and are not registered again here (a duplicate registration crashes boot); Steel Works' generator must not write their assets.

---
name: pyro-as-built
description: "Per-chat notes of the Pyro update as built: hooks to reuse, deviations, what was never seen in a client (split from pyro-plan)"
metadata:
  type: project
---

Read only the chat you need; `guide/systems/pyro.md` also has a section per chat. Plan: [[pyro-plan]].
Each new chat's "as built" notes are appended HERE, not to the plan.

## Chat 1 as built (facts the guide `guide/systems/pyro.md` also holds)
- Machines reuse `trades/` `TradeBlock` / `TradeBlockEntity` / `TradeRecipe` (Workshop base); hooks in `Frontier` / `FrontierClient` / `FrontierJEI` like Trades. Fuel table is a Java table (`PyroFuels`, items per 1000 burn ticks), no custom data map; burn times of the 4 new fuels are `furnace_fuels` entries merged by `tools/pyro/gen_pyro_chat1.py`.
- `Ignitable` (blocks) and `AshSource` (burners, drained by the Ash Pan under them) are the hooks later chats implement: Fire Pit, Bonfire, Fireplace, Pellet Burner, ... Soot is in `check_progression` natural sources. `gates.json` has `fire` / `combustion` pattern lists of the PLANNED ids: extend per chat; `check_gates` warns `gate-fire` / `gate-combustion`.
- Not seen in a client: Press, Ash Pan and item art, Oil Lighter in a Spout, Ash Pan under a Blaze Burner. No Ponder (chat 11).

## Chat 2 as built (guide `pyro.md` holds the detail)
- One `OpenFireBlock` (Kind: Fire Pit / Bonfire / Fireplace) + one BE type; `FlueDraft.Burner` (4 percent per pipe, cap 6) used by them and by the Brazier. Deviation: the Flue Pipe does NOT feed `SmokestackDraft` (kilns, boilers, multiblocks unchanged) so Cast Iron Smokestacks keep their role; no Display Source for the fires (comparator + goggles only). Warmth effect = freeze immunity, `Warmth.isWarm(entity)` is the hook for Deep Freeze.
- Verified: NeoForge `Block.getRespawnPosition` is what vanilla calls for a non-forced spawn on any block (bytecode); a temporary game test confirmed lit Bonfire gives a spot, unlit none, and the Fire Pit burn / flue maths. Not seen: models, flames, effect icon; a real death at a Bonfire.
- Chat 3 reuses: `Ignitable`, `AshSource`, `PyroFuels`, `tools/pyro/gen_pyro_chat2.py` helpers (`flame_planes`, `write_block_model`, `tilted`), `Pyro.register(modEventBus)` mod-bus hook.

## Chat 3 as built (guide `pyro.md` holds the detail)
- Package `pyro/fireworks/` (holder `PyroFireworks`, hooked from `Pyro` with one line per method), generator `tools/pyro/gen_pyro_chat3.py`. Rollers are dynamic: the recipe fixes shape / casing, the extras in other slots (`RollerBlockEntity.isExtra`) shape the product, so exactly one recipe matches; reuse this pattern for chat 4 (Dynamite Roller) and chat 7. Colourant Salt is in `minecraft:dyeable` (vanilla armour-dye recipe blends any RGB). Aerial Shells and mortars are harmless via a tagged `FireworkRocketEntity` + `LivingIncomingDamageEvent` cancel (`MortarShots`). Firing Board steps strength 1..N; Rack slot N fires on strength N, 15 = all. Chat 8's Fire Control Panel may link boards / racks.
- Not seen in a client: models, drum parts, art, bursts, belt feeding, Sable. Free parts: Rocket Roller rockets are plain vanilla (burst can hurt); no Ponder (chat 11).

## Chat 4 as built (guide `pyro.md` holds the detail)
- Package `pyro/demolition/` (holder `PyroDemolition`, shared `Blasting` helper, `BlastBlanketBlock` with the `ExplosionEvent.Detonate` hook), generator `tools/pyro/gen_pyro_chat4.py`, new `pyro/PyroConfig` (COMMON `createevenmorerecipes-pyro.toml`, `explosiveBlockDamage`; reuse it for later toggles). Deviations: Dynamite Roller is a plain recipe (no extras pattern); Trench / Terrace Charge are ungated (built around the ungated Quarry Charge); Dynamite Stick is a placed block, not a thrown entity. The Quarry Charge has no config toggle (left alone).
- Game-test trap: scheduled block ticks (a keg's fuse) do NOT run in a game-test chunk without a player, even forced; call `state.tick(level, pos, random)` directly. Chat 5 can reuse the pattern for any scheduled-tick logic.
- Not seen in a client: models, art, plunger animation, drum, action-bar text, Sable. No Ponder (chat 11).

## Chat 5 as built (guide `pyro.md` holds the detail)
- Package `pyro/engines/` (holder `PyroEngines`, `EngineKind` enum, ONE `EngineBlock` + ONE BE type `pyro_engine` for the five engines, `CogenerationBlock` adds `HEAT_LEVEL`, `ThrottleValveBlock` has no BE), generator `tools/pyro/gen_pyro_chat5.py` (no pixel art, vanilla / Create textures only). Verified: `BasinBlockEntity.getHeatLevelOf` is the heat read; throttling a `GeneratingKineticBlockEntity` works by returning a scaled `getGeneratedSpeed()` and calling `updateGeneratedRotation()` (stress capacity per RPM is multiplied by speed). Stirling accepts only Kindled+ (never smouldering) so lava / campfire give no free power; a Stirling runs on a Cogeneration Unit.
- Deviations: Throttle Valve does not reach the old Combustion Engine / Gas Turbine; no Display Source and no Arm point for the engines; compressed twins are chat 10. Temporary game test (3 tests, deleted) passed: Stirling on Cogeneration, Two-Stroke + valve + Ash Pan, Gas / Rotary / blaze Rotary / redstone off.
- Chat 6 can reuse: `HeatDemander`, the `blaze` HEAT_LEVEL trick of `CogenerationBlock`, `EngineBlockEntity.readHeat()`. Not seen in a client: models, shaft in a real network, Basin on the Cogeneration Unit.

## Chat 6 as built (guide `pyro.md` holds the detail)
- Package `pyro/heat/` (holder `PyroHeat`), generator `tools/pyro/gen_pyro_chat6.py` (no pixel art). One `BurnerBlock` + BE type `pyro_burner` for Pellet / Gas / Oil. `HeatWork.find` = shared work lookup for later heaters. Conduit demand is hooked once inside `thermal/HeatDemand.required` (`HeatConduits.demandThrough`), so all existing on-demand heaters work through conduits without edits; one heater per vent (vent caches its source).
- Verified (VERIFY chat 6): Basins and the heat probe read any block with `HEAT_LEVEL`; Superheated is no progression gate (several heaters already reach it). Deviation: Oil Burner refuses lava (no lava -> Seething). Temporary game tests (3, deleted) passed.
- Not seen in a client: all models, vent cutout grate, Display Link text, Oil Burner Seething under a real Superheated recipe (not game tested), Sable. Chat 8's Fire Control Panel / Heat Detector can read `HeatReadout` / `HeatWork.comparator`.

## Chat 7 as built (guide `pyro.md` holds the detail)
- Package `pyro/charring/` (holder `PyroCharring`, `HeatFanType` shared by Bulk Charring over a lit Fire Pit and Bulk Roasting over a lit Fireplace), generator `tools/pyro/gen_pyro_chat7.py`. Deviations: the Candle Dipper already existed (Workshop), so Tapers are `candle_dipping/pyro/` recipes; no fan "extension" items (gate patterns removed from gates.json); Soul Brazier always burns (Create's haunting check ignores unlit state). Blowtorch = Oil Lighter pattern with fuel gas.
- Not seen in a client: models, art, JEI fan scenes, a real fan over a Fire Pit. Chat 8 can reuse Blowtorch/Taper as Ignitable examples.

## Chat 8 as built (guide `pyro.md` holds the detail)
- Package `pyro/safety/` (holder `PyroSafety`), generator `tools/pyro/gen_pyro_chat8.py`. VERIFY chat 8: Fire Suppression Sprinkler / Foam Cannon exist but are inert SteelWorks blocks; Flare Cartridge exists (`Propellants`, `ThrownFlask`), so the Flare Gun fires it. No NeoForge fire-spread event: Firebreak = mixin `FireBlockFirebreakMixin` (HEAD of `tick`, `checkBurnOut` 6-arg, `getIgniteOdds(LevelReader,BlockPos)`) + BE-backed `Firebreaks` registry.
- Fire Control Panel drives outputs through `FireControl.driven` (one check added to `FactorySirenBlockEntity.tick` and `SprinklerBlockEntity.run`); Warning Beacons set `lit` directly. Links made with the panel ITEM (sneak-click), since sneaking with an item bypasses block use. Fire Suit ungated, Firebreak Fire gated (added to gates.json).
- Temporary game tests (4, deleted) passed incl. `--sable`. Not seen in a client: all models / art / suit layers, a real forest fire vs Firebreak, a driven Sprinkler spraying, Flare Gun range. Chat 9 can reuse `HeatDetectorBlock.reading`, `FireControl` roles for traps.

## Chat 9 as built (guide `pyro.md` holds the detail)
- Package `pyro/weapons/` (holder `PyroWeapons`), generator `tools/pyro/gen_pyro_chat9.py`. Flame Jet tiers are Iron / Bronze / Steel / Blazesteel; arrows are ungated; Napalm Pit Combustion, the rest Fire gated. Traps reuse the `traps/` owner / filter / damage helpers. Chat 10 compressed twins: the new blocks are candidates (Flame Jet tiers, Smoke Screen, Napalm Pit).
- Temporary game tests (3, deleted) passed. Not seen in a client: models, art, particles, a shot Fire Arrow, Sable (no Sable run; no mixins).

## Chat 10 as built (guide `pyro.md` holds the detail)
- `pyro/upgrades/`, generator `tools/pyro/gen_pyro_chat10.py`. 12 Compressed twins (press, 3 rollers, 5 engines, 3 burners); none for Flame Jet / Smoke Screen / Napalm Pit; no Supercompressed (in `check_supercompressed` PENDING). Upgrades only affect the five Pyro engines, not the old Combustion Engine / Gas Turbine.
- Temporary game test (1, deleted) passed. Not seen in a client: models, gold bands, twin spinning parts; no Sable run (no mixins).
- Chat 11: Ponder, JEI pages and advancements should include the upgrades; twin JEI catalysts for the plain categories were NOT added (info pages only).

## Chat 11 as built (guide `pyro.md` holds the detail)
- 11 Ponder scenes (`pyro/ponder/`), twin JEI catalysts, two info-page fixes. A sonnet read-only audit of info pages found only those two; six advancement descriptions say more than their trigger needs (left as usage hints). Not seen in a client: Ponder scenes, twin catalysts.
- A fresh worktree's first `check_boot` fails once on missing server.properties; rerun passes.

## Chat 12 as built (guide `pyro.md` holds the detail)
- 13 temporary game tests (deleted); 8 failed on the old code, all pass after the fixes, also `--sable`. Bugs: free heat from a second vent, engine fuel lost on break, valve signal stopping the engine, Firing Board skipping pulses, last-fuel ash rate, empty Ember Bed, Smoke Screen extraction.
- Traps worth remembering: a block that emits `getDirectSignal` into its own floor reads that signal back as input; a full block next to a machine passes redstone on unless `isRedstoneConductor` is false.
- Open for the user (balance): Friction Heater under a Compressed Stirling Engine nets +512 SU without fuel; Compressed Induction Heater not measured.
- Nothing of Pyro was ever seen in a client: the consolidated list is in the guide's Chat 12 section.

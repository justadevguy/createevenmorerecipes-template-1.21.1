---
name: pyro-plan
description: "Pyro plan, 2026-12-20: 60 combustion / burning features in 12 sequential chats (10 build x 6, polish, audit + testing); package pyro/; FINISHED 2026-12-21 (chat 12 merged as v1.0.224)"
metadata:
  node_type: memory
  type: project
  chat_topic: PyroCombustion
  originSessionId: 3cab910e-386a-4621-89e6-3dab505e9014
  modified: 2026-12-21T04:51:51.450Z
---

Planned 2026-12-20 (`/plan-update Pyro update, with a bunch more combustion/burning things; 60 features, 12 chats (6 per chat, 1 polish chat, 1 audit + testing chat)`). Package `pyro/` (holder `Pyro`, client `pyro/client/`), generators `tools/pyro/`, guide `guide/systems/pyro.md` (add to `guide/README.md` in chat 1), advancement tab `advancement/pyro/`, Ponder structures `tools/ponder/pyro.py`. Lang via `lang_add.py`.

## User decisions (2026-12-20)
- 60 features, 12 chats: chats 1-10 build 6 each, chat 11 polish, chat 12 audit + testing. Plan approved as presented ("save this"); the defaults below were presented and not changed.
- **Two new mechanisms (user, 2026-12-20, after the plan was saved): the Fire Mechanism and the Combustion Mechanism; Combustion is later game than Fire.** Proposed design (settle exact recipes in chat 1, Opus high because it is a new progression gate):
  - **Fire Mechanism** (Brass tier, mid): sequenced assembly on a Create Precision Mechanism, 3 loops, steps from pre-Bronze inputs (e.g. deploy Flint / a fired brick, fill Pine Pitch or Lamp Oil, press); NO Bronze / Cast Iron / Steel / Thermal, so it is Frontier-safe. Gates the mid fire machines.
  - **Combustion Mechanism** (Steel-era, late): sequenced assembly on a Fire Mechanism, containing a Thermal Mechanism step, gated Steel plates (`gated/plates/steel`) and a fuel fluid (Diesel or Kerosene); so every Combustion item inherits the Thermal gate. Gates the engine / gas / upgrade / twin items.
  - Ungated (Andesite Mechanism or plain): Ignition tools, Briquette Press, Ash Pan, Fire Pit, Bonfire, torches, Flue Pipe, Fireplace, Hand Warmer.
  - Fire Mechanism: Star / Rocket Roller, Mortar, Firing Board, detonators, charges, Dynamite Roller, Stirling, Two-Stroke, Pellet Burner, Heat Conduit, Candle Dipper, Blowtorch, Soul Brazier, Bulk Charring / Roasting, Heat Detector, Extinguisher, Flame Jet Trap, Smoke Screen, Incendiary Mine, Ember Bed, Flare Gun.
  - Combustion Mechanism: Gas Engine, Rotary Engine, Cogeneration, Throttle Valve, Gas / Oil Burner, Storage Heater, Fire Control Panel, Napalm Pit, Turbocharger, Nitrous Injector, Exhaust Recuperator, Catalytic Converter, and the Compressed twins (which keep their Thermal Mechanism too). Per-chat notes below are the starting assignment; adjust per chat.
  - Name clash: `ignition_core` already exists (Blazesteel); do not reuse it.
- Otherwise early items use Andesite Mechanism or Brass (Precision Mechanism), no Bronze / Cast Iron / Steel / Blazesteel / Thermal (Frontier rule). Heavy items use Thermal Mechanism (via the Combustion Mechanism) and `gated/` tags; every new gated block is added to `tools/gates.json`, `guide/rules.md` and `guide/systems/thermal.md`.
- Explosives follow Quarry Charge: capped patterns, hardness cap, plain drops, no fortune, config toggle for block damage, Blast Blanket protects builds. Fireworks do no damage.
- Nothing outputs metal; nothing new touches the Blazesteel / Cryosteel gates (Oil Burner reaches Superheated at most, never Ultra). Soot / ash stay out of `c:dusts/*`. Fuel Economy cap x4 holds.
- Performance: warmth / flame / heat checks cached (40 ticks), no big per-tick scans; radius checks that mix block position with entities go through `SableCompat`.

## Already built (extend, never rebuild)
Brazier, Gas Lamp, Gasometer, Coal Bunker, Coke Firebox, Hot Blast Stove, Pottery Kiln, Cooking Range, Safety Lamp, Combustion Engine, Gas Turbine, Heat Exchanger, Friction Heater, Pipe Heater, Lava Heater, Burner Controller, Extreme Blaze Burner, Oxy-Hydrogen Burner, Oxygen Injector, Fuel Economy additives, Flare Stack, Smokestack, Incinerator, Smoke Detector, Fire Hydrant, Factory Siren, Flash Fire, Foam Cannon / Fire Suppression Sprinkler (models seen, VERIFY registered), Blasting Keg, Quarry Charge, Fuse Cord, Black Powder, Seismic / Hardened Demolition Charge, Flamethrower, Molotov, Napalm Grenade / Sprayer, Incendiary Flask, Fire Pot, Signal Flare, Smoke Canister, Thermite Grenade, Coffee Roaster (+twins), Wood Ash / Lye Leacher, Chip Briquette, Peat, Sawdust, Ember Quartz / Lining / Core, Grand Multiblock kilns (Lime, Pitch, Charcoal Pit, Tunnel, Rotary, Gasifier, Coke Battery).

## Features and chats (sequential, each merged into main via /finish before the next)
1. **Chat 1, Foundation + Mechanisms: DONE 2026-12-21, merged as v1.0.172 (built as v1.0.164). (Opus high suggested, built on Sonnet.)** (1) Pyro framework (holder, fuel table with burn / soot / ash, goggles helper, advancement tab, JEI fuel values, generator); (2) Fire Mechanism (item, `incomplete_` item, sequenced assembly, texture, tooltip, advancement); (3) Combustion Mechanism (same, built on the Fire Mechanism + a Thermal Mechanism); (4) Ignition tools (Flint Striker, Tinderbox, Oil Lighter, refillable via fluid component); (5) Fuel Briquette Press (`briquetting`) + the fuel items it makes (Firelogs, Pitch Brands, Coal Bricks, Pellets); (6) Ash Pan + Soot. (Features 2-3 are the new mechanisms; the three ignition tools and the press with its fuels were merged to keep 60 features and 6 per chat.) Also: `tools/gates.json` entries + `check_gates.py` rules `gate-fire` / `gate-combustion` (warnings like `gate-thermal`), `check_progression.py` reachability, `guide/rules.md` + `thermal.md` + `progression.md` text.
2. **Chat 2, Open Fires: DONE 2026-12-21, merged as v1.0.180 (Sonnet high).** (7) Fire Pit; (8) Bonfire (sets respawn, regeneration nearby); (9) Pitch Torch + Oil Sconce; (10) Flue Pipe (draft saves fuel, extends Smokestack logic to Fire Pit / Brazier / kilns); (11) Fireplace + mantel; (12) Hand Warmer + Warmth effect.
3. **Chat 3, Fireworks: DONE 2026-12-21, merged as v1.0.185 (Sonnet high, main agent only).** (13) Star Roller; (14) Rocket Roller; (15) Colourant Salts (custom RGB stars, non-metal sources); (16) Mortar Tube + Rack; (17) Aerial Shells I-III; (18) Firing Board (timed sequencer).
4. **Chat 4, Demolition: DONE 2026-12-21, merged as v1.0.192 (Sonnet high, main agent only).** (19) Plunger Detonator; (20) Remote Detonator (linking item); (21) Trench Charge; (22) Terrace Charge; (23) Blast Blanket; (24) Dynamite Roller + Dynamite Sticks (Nitroglycerin).
5. **Chat 5, Engines: DONE 2026-12-21, merged as v1.0.197 (Sonnet high, main agent only).** (25) Stirling Engine (any heat below, `HeatDemander`); (26) Two-Stroke Engine; (27) Gas Engine (pipe-fed gases); (28) Rotary Engine; (29) Cogeneration Unit (stress + heat); (30) Throttle Valve.
6. **Chat 6, Burners & Heat: DONE 2026-12-21, merged as v1.0.204 (Opus high, main agent only).** (31) Pellet Burner; (32) Gas Burner; (33) Oil Burner; (34) Heat Conduit + Vent; (35) Storage Heater (never outputs more than it took in); (36) Burner Gauge (comparator, Display Source).
7. **Chat 7, Charring & Candles: DONE 2026-12-21, merged as v1.0.206 (Sonnet, main agent only).** (37) Bulk Charring (Fan); (38) Charred Wood set; (39) Bulk Roasting (Fan; inputs must not clash with Coffee Roaster); (40) Candle Dipper + Tapers (burn down to stubs; Molten Beeswax / Tallow); (41) Blowtorch (hand tool, fuel gas); (42) Soul Brazier (haunting catalyst).
8. **Chat 8, Fire Safety: DONE 2026-12-21, merged as v1.0.214 (Opus, main agent only).** (43) Fire Extinguisher (Fire Foam); (44) Heat Detector; (45) Firebreak Block (fallback: cached extinguish scan); (46) Fire Suit (4 pieces); (47) Fire Control Panel (links detectors, sirens, sprinklers); (48) Flare Gun.
9. **Chat 9, Fire Weapons & Traps: DONE 2026-12-21, merged as v1.0.217 (main agent only).** (49) Flame Jet Trap (Traps tiers); (50) Pitch-tipped and Fire Arrows; (51) Incendiary Mine; (52) Smoke Screen Generator; (53) Ember Bed; (54) Napalm Pit.
10. **Chat 10, Upgrades, Twins & Decor: DONE 2026-12-21, merged as v1.0.219 (main agent only).** (55) Compressed twins of every new machine (Thermal Mechanism); (56) Turbocharger; (57) Nitrous Injector; (58) Exhaust Recuperator (waste heat to a Basin); (59) Catalytic Converter (no soot); (60) Pyro decor set (grate, andirons, stove pipe, cinder blocks, firebrick hearth).
11. **Chat 11, Polish: DONE 2026-12-21, merged as v1.0.221.** no new features: ~10 Ponder scenes, JEI info pages, advancements, lang + hand-copied numbers re-check, guide + `gen_guide_toc.py`.
12. **Chat 12, Audit + Testing: DONE 2026-12-21, merged as v1.0.224 (Opus, main agent only).** `check_all` full, `check_boot` + `--sable`, temporary game tests per system (explosions, engines, heat network, fireworks), performance audit, never-seen-in-a-client list.
- Stretch (droppable): Screw Stoker (auto-feeds heaters from a Coal Bunker), Flame Turret, Rocket Engine as Sable thruster.

## Gate notes per chat (starting assignment, see User decisions)
Chat 2 ungated; chat 3 Fire (rollers, Mortar, Firing Board); chat 4 Fire (Dynamite Roller, detonators; Blast Blanket ungated); chat 5 Fire for Stirling + Two-Stroke, Combustion for Gas Engine, Rotary, Cogeneration, Throttle; chat 6 Fire for Pellet Burner + Heat Conduit, Combustion for Gas / Oil Burner, Storage Heater, Burner Gauge ungated; chat 7 Fire; chat 8 Fire for Heat Detector, Extinguisher, Flare Gun, Combustion for Fire Control Panel (Firebreak, Fire Suit ungated or Fire); chat 9 Fire for traps, Combustion for Napalm Pit; chat 10 Combustion for upgrades and twins.

## Extras to fold in per chat
Goggles, Display Source and comparator where there is a reading, JEI info page, 2-3 advancements, lang via `lang_add.py`, `check_all.py` per chat; Ponder only in chat 11. Numbers are starting points: settle them in the chat and keep lang, JEI and guide in sync.

## VERIFY before building
- Chat 1 (mechanisms): pre-Bronze-safe inputs for the Fire Mechanism (is `firebricks` pre-Bronze? it is used by the Cast Iron Coke Firebox); `check_assembly_routes.py` (unique first step per base item: the Fire Mechanism's base is the Precision Mechanism, which the Thermal Mechanism also uses, so open with a different step); `tools/gates.json` format; `check_progression.py` reachability; how Create names the `incomplete_*` item; generators that draw mechanism textures (`tools/revolution/gen_r0_textures.py`).
- Chat 1: how heaters decrement fuel (`MachineBuffs.burnStep`, `BlazeBurnerEmberLiningMixin`) so the ash hook needs no new mixin; Soot vs the existing Black Dye milling recipe (`check_recipe_conflicts.py`).
- Chat 5: whether Throttle can scale the speed of a `GeneratingKineticBlockEntity`.
- Chat 6: a Heat Vent setting `BlazeBurnerBlock.HEAT_LEVEL` read by Basins and the heat probe; whether superheating without a Blaze cake skips any recipe gate.
- Chat 7: `create_src.py` for fan catalyst tags; Fan Extension bulk-process registration.
- Chat 8: `FireBlock` spread hooks; whether Fire Suppression Sprinkler, Foam Cannon, Flare Cartridge already exist as items.
- Chat 10: `check_supercompressed.py` needs; Machine Upgrades slots (`guide/systems/cryosteel.md`).

## Why
User asked for a Pyro update with many more combustion / burning things (60 features, 12 chats). Orientation found much fire content already built (list above), so the plan fills the gaps: ignition and fuels, open fires, fireworks, demolition, engines, burners and heat distribution, charring and candles, fire safety, fire weapons and traps, upgrades and twins. Parallel plans (Logistics Extensions, Trolley, Precious Gems, Workshop Machines) share no generator or tag file; only the lang block and version number race, so run sequentially after them.

## As built
Per-chat notes (deviations, VERIFY answers, what was never seen in a client) are in [[pyro-as-built]] (`pyro-as-built.md`);
**append new "as built" notes there, not here.** Hooks later chats reuse: `trades/` `TradeBlock` / `TradeRecipe`,
`Ignitable`, `AshSource`, `PyroFuels`, `HeatWork.find`, `HeatDemander`, `traps/` owner / filter helpers, `Warmth.isWarm`.
Game-test trap: scheduled block ticks do not run without a player; call `state.tick(level, pos, random)` directly.
Chat 10 twin candidates: Flame Jet tiers, Smoke Screen, Napalm Pit, the engines.

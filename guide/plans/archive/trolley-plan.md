---
name: trolley-plan
description: "Overhead Trolley transport plan, 2026-12-20: 21 features in 4 chats (ceiling rail + trolley cars for items/packages, Frontier to Blazesteel ladder); package trolley/; chats 1-3 DONE (foundation, logistics, tiers + variants), next chat 4 (decor, Ponder, polish) on Sonnet medium"
metadata:
  node_type: memory
  type: project
  modified: 2026-12-20T04:32:38.306Z
  originSessionId: 6f0a4b6c-a347-4727-857d-b6bab343e006
---

"New type of transport (other than belt/chain conveyor)", planned with the user 2026-12-20 (`/plan-update new type of transport`). New package `trolley/` (own holder, client class, generator `tools/trolley/gen_trolley_chatN.py`, guide `guide/systems/trolley.md`, added to `guide/README.md` in chat 1). Builds on [[finished-updates]]: Millworks pneumatic engine and Logistics II tubes (`logistics2.md`, `millworks.md`), Network tier (`network.md`), Transport (`transport.md`), Compressed rules (`compressed.md`). Related plans running in parallel: [[industrial-logistics-plan]], [[multiblocks-2-plan]].

## User decisions
- **Cargo:** items and packages only (no players, no fluids).
- **Headline:** Overhead Trolleys (ceiling-hung rail, discrete trolley cars with cargo slots).
- **Tiers:** Frontier to Blazesteel ladder (Frontier, Bronze, Steel, Titanium, Blazesteel) plus a Compressed trolley.
- **Overlap rule:** the user said to drop anything that overlaps the other running plans. Dropped from this plan: the Trolley Lift stretch (overlaps indlog Freight Lift), the Bulk Hopper Trolley (overlaps indlog Pallet bulk package; replaced by an Express Trolley). Not a standalone Roller Conveyor: gravity-only downhill running is only a property of Frontier rails (indlog owns Roller Conveyor, Freight Lift, Transfer Shuttle, Cross-Dock Gate).
- Model + effort per chat are my suggestions, not confirmed.

## Design (settled in chat 1)
Trolleys are NOT entities. **Chat 1 reused the Millworks Pneumatic Tube engine as lane 2** (no separate `TrolleyNetwork`): the flight's stack is the `TrolleyItem` (cargo = vanilla `container` component), rails are `PneumaticBlock` parts (`trolley/RailPartBlock`), routing is `PneumaticNetwork.plan` (nearest terminal that `acceptedCount`s the trolley). Drive Wheel = an `AirCompressorBlock` subclass (`powersLane(2)`); gravity speed 0.3 on routes that never climb. Full notes: `guide/systems/trolley.md`.
**Constraint for chat 2+:** Depots / Loading Stations are terminals (dead ends: the planner never passes through a terminal). An Addressed Station, Package Stop etc. either sit on branch ends or the engine needs a `passThrough` hook (`isTerminal` that still lets a route continue) in `PneumaticNetwork.plan`: decide at the start of chat 2. Trolley recipes use `create:iron_sheet`, `create:andesite_alloy`, `andesite_mechanism` (Frontier).

## Features and chats (sequential, each merged into main via /finish before the next)
1. **Chat 1, Foundation (Sonnet high) — DONE 2026-12-19, merged as v1.0.96 (jar 1.0.96):** (1) Overhead Rail (straight, bend, crossing, vertical riser; Frontier tier); (2) Trolley (item with own cargo slots); (3) Trolley Depot (stores and launches trolleys); (4) Drive Wheel (kinetic friction drive; unpowered Frontier rails run gravity-only downhill); (5) Rail Switch (redstone or filter steered); (6) Loading Station (loads from / unloads into an adjacent inventory).
2. **Chat 2, Logistics (Sonnet high) - DONE 2026-12-20, merged as v1.0.100:** (7) Addressed Station (trolley goes to the station whose filter matches); (8) Package Stop (Packager and Frogport hand-off like Tube Ports, `PackagePortAutomationInventoryWrapper`); (9) Signal Block (anti-collision); (10) Buffer Stop (built as `trolley_buffer`: `buffer_stop` is Millworks' railway block); (11) Rail Booster / Brake; (12) Trolley Display Source + Detector (count, last address).
3. **Chat 3, Tiers + variants (Sonnet high) - DONE 2026-12-20, merged as v1.0.103:** (13) Bronze, Steel, Titanium, Blazesteel rail tiers (speed, trolleys per line, slots); (14) Compressed Trolley; (15) Express Trolley (fast, few slots); (16) Cargo Crate Trolley (carries crates, like the Cargo Tube); (17) Sorting Yard (multi-way switch by address; droppable if it overlaps indlog Cross-Dock Gate when that is built).
4. **Chat 4, Polish + decor (Sonnet medium):** (18) Decor set (gantry supports, platform canopy, station signs, hanging lanterns; generated); (19) Ponder scenes (rail, station, switch and signals, sorting yard); (20) JEI info pages + advancement line; (21) `check_all.py`, `check_boot.py --sable`, guide + `gen_guide_toc.py`, advancement item tags.
Stretch (droppable): Compressed Rail, Trolley Painter (colours).

## Extras to fold in per chat
JEI info page, lang, advancement, guide section, `check_all.py` per chat; Ponder only in chat 4. Display Source in chat 2.

## VERIFY before building
- (answered, chat 1: reused as lane 2.)
- `PackagePortAutomationInventoryWrapper` hand-off (as for Tube Ports).
- BER vs Flywheel visual for hanging rails: check `PneumaticsClient` and `guide/architecture.md`.
- `python3 tools/reg_find.py <id>` on every new id (indlog may register similar names such as roller, lift, shuttle).

## Rules
- Thermal gate: Bronze / Steel / Titanium / Blazesteel tier recipes contain a Thermal Mechanism or an already gated input; inputs use `createevenmorerecipes:gated/<form>/<metal>`; Blazesteel only via the Bulk Fluxing route.
- Frontier tier: Andesite Mechanism, Brass parts use Create's Precision Mechanism; no Bronze, Cast Iron, Steel, Blazesteel or Thermal Mechanism in base Frontier recipes.
- No infinite metal: rails and trolleys only move cargo.
- Shared `en_us.json`, `mod_version`, tag files with indlog and multiblocks-2: the user (2026-12-19) allowed running chats in PARALLEL worktrees and resolving conflicts at rebase/merge (chat 1 started while multiblocks-2-chat2 and industrial-logistics-chat1 were open). Use `lang_add.py` (one contiguous block), `tag_add.py`, let `/finish` pick `mod_version` after merging `main`, and on a conflict keep both sides' lines.

## Why
Chain conveyors and tubes are the only long-haul movers; the user wanted a different mechanism. Trolleys add routed, stack-carrying, addressable freight with physical stations and signals, without floor space or entities.

## How to apply
Run `/chat trolley` for the next chat (4).

## Chat 2 facts (not in the guide's TL;DR)
- Pass-through decided: `PneumaticNodeBlockEntity.passThrough()` plus hold/`onEnter`/`resend` hooks and mutable `TubeItem.speed` (guide: trolley.md "Chat 2"). Chat 3 tiers can reuse `speedCap()`, `BOOST`/`BRAKE_SPEED` ideas; Sorting Yard can reuse `TrolleyItem.address`.
- Addresses: trolley name (anvil) or first package's address; plain Unload stations reject addressed trolleys. Always run `reg_find.py` on new ids: `buffer_stop` clashed with Millworks.
- Not tested: Package Stop with a real Packager/Frogport, Booster speed gain, save/reload with a held trolley, client drawing, visuals. Parallel with other plans' chats is allowed (see Rules); worktree off main, rebase on main before `/finish`.

## Chat 3 facts (not in the guide's TL;DR)
- Built: `RailTier` (speed 1/1.5/2/3/4, trolleys 8/12/16/24/32), 4 tier rails, Express (3 slots, Bronze+, x1.5), Cargo Crate (6 slots, packages/crates only, Steel+), Compressed (27 slots, Titanium+) trolleys, Sorting Yard (per-face addresses via Package Filter). Only RAILS cap speed/limit now; `PneumaticNetwork.build` takes the min over lane-2 parts. Guide: trolley.md "Chat 3".
- Not done / chat 4 leftovers: Sorting Yard has no Ponder; stretch (Compressed Rail, Trolley Painter) dropped; flights above speed 1, Package Stop with crates and every new model/texture never seen in a client.
- v1.0.103 (1.0.102 was taken by multiblocks-2-chat5); lang conflict resolved by keeping both blocks.

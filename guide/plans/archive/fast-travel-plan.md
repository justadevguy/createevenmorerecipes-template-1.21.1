---
name: fast-travel-plan
description: "Fast Travel plan, 2026-12-21, expanded 2026-12-22: 66 features; chats 1-11 DONE, next chat 12 Sonnet low; 4-11 build, 12 polish, 13 audit (Opus high)"
metadata:
  node_type: memory
  type: project
  chat_topic: FastTravel
  originSessionId: 810afc36-0df7-499a-8579-35cf89e997a9
  modified: 2026-12-22T04:47:17.269Z
---

Planned 2026-12-21 (`/plan-update Transportation, like faster ways to get to places`). Approved as presented ("save").

## User decisions (2026-12-21)
- Focus: lines and rails, plus air and launchers. NOT picked: ground vehicles / roads, instant travel (teleport).
- No new vehicles (infrastructure and wearables only).
- About 36 features: 6 build chats, then polish + audit (chat 7). Replaced by the expansion below.

## User decisions (2026-12-22, expansion)
- Add all four new areas: walkways and lifts, water routes (vanilla boats only), travel wearables, network and stations.
- One chat that deepens rider seats, ziplines and ropeways.
- Planned chats 4-6 are built before the new content; polish and audit come last.

## Already exists (build on it, don't redo)
- Create: players ride chain conveyors with a wrench; Weighted Ejector launches players; belts carry players.
- Ours: Overhead Trolleys (`guide/systems/trolley.md`, items/packages only, flights not entities), Zipline Pulley + Grappling Hook (`homestead/traversal/`, pulley is only a velocity hop on Rope / Rope Bridge), Spring Boots, Spring Launch Pad (`SpringBumperBlock`, "Titanium Spring Launch Pad"), Parachute (slow falling), Handcar, Wheelbarrow, Rolled Asphalt (1.5x walk).

## Features and chats (sequential, each merged via /finish before the next)
1. **Rider trolleys (Sonnet medium; riding needs a new entity path):** (1) Trolley Seat, ride the Overhead Rail; (2) Boarding Station with destination picker (trolley addresses); (3) Express Seat (Steel); (4) Titanium Seat; (5) Rider Call Button; (6) Departure Board (display source). Basic seat pre-Bronze; faster seats follow `RailTier`.
   - DONE 2026-12-22, merged as v1.0.242 (`guide/systems/fast-travel.md`, package `travel/`, generator `tools/travel/gen_travel_chat1.py`). Deviations: seats have own speeds 1/2/4 capped by the rail (no minTier); riders use their own entity and BFS, not the tube engine. Never seen in a client; free ride, sneak dismount, picker screen, Sable untested. Game test note: `FakePlayer` cannot mount and the mock server player throws on TaCZ login; use a `new ServerPlayer` with the fake player's connection.
2. **Ziplines (Sonnet medium, new cable system):** (7) Cable Anchor + cable between any two points; (8) existing Zipline Pulley rides it; (9) Motorised Winch (uphill); (10) Powered Pulley; (11) Arrival Brake; (12) Package Runner (parcels down a line). Rope cable early, steel cable for long spans.
   - DONE 2026-12-22, merged as v1.0.248 (`travel/zip/`, `gen_travel_chat2.py`; guide section "Chat 2: ziplines"). Deviations: steel item is `steel_zip_cable` (`steel_cable` is a Steelworks block); anchors take 4 links, so ropeways can reuse `CableMath`/`CableRoute`. New holder classes must be loaded from `Travel.init` (`Ziplines.init`). Unseen in a client; winch, momentum throw, multi-span, Sable untested.
3. **Ropeways (Sonnet medium, moving loop on the chat 2 cable):** (13) Drive Station; (14) Support Tower; (15) Chairlift; (16) Gondola (several riders); (17) Cargo Bucket; (18) Express Gondola (Titanium). Brass (Precision Mechanism), express is Thermal. DONE 2026-12-22, v1.0.258 (towers-only lines; cars are drawn, not entities, until ridden).
4. **Minecart lines (Sonnet low, single blocks):** (19) Steel Speed Rail; (20) Titanium Express Rail; (21) Timed Station Stop for ridden carts (Postal's `cart_stop_rail` and Trades' `minecart_station` already exist: don't redo them); (22) Brake Rail; (23) Cart Dispenser; (24) Cart Catcher. VERIFY first: a NeoForge hook lets a rail raise the minecart speed cap. No Steel or above in pre-Bronze recipes. DONE 2026-12-22 (`travel/rail/`, `gen_travel_chat4.py`; NeoForge `getRailMaxSpeed` verified; ids `timed_station_rail`, `cart_dispenser_rail`, `cart_catcher_rail`).
5. **Launchers (Sonnet medium, aimed flight paths):** (25) Launch Cannon (aimed, safe landing); (26) Launch Marker; (27) Compressed Launch Cannon; (28) Landing Net; (29) Angled Launch Pad; (30) Updraft Vent. Cannons Fire gated. DONE 2026-12-22 (v1.0.283, `travel/launch/`, `gen_travel_chat5.py`; feature 28 is `rescue_net` "Rescue Net", as `landing_net` is a Package Cannon block).
6. **Personal flight (Sonnet medium, flight controls):** (31) Canvas Glider; (32) Steel Glider; (33) Jetpack (burns our fuels); (34) Titanium Jetpack; (35) Glider Booster; (36) Fuelling Stand. Jetpacks Combustion gated. VERIFY first: a glider item can use elytra flight without a mixin; if not, the chat may need Opus.
   - DONE 2026-12-22 (`travel/flight/`, `gen_travel_chat6.py`; guide section "Personal flight (chat 6)"). Elytra hooks needed no glider mixin; one vanilla accessor mixin stops the floating kick.
7. **Deeper lines (Sonnet medium):** DONE 2026-12-22, v1.0.296. (37) Rider Switch (per-rider branch choice); (38) multi-leg rider routes with transfers; (39) Tandem Seat; (40) zipline Cable Junction; (41) Ropeway Mid-Station; (42) Compressed Drive Station (more carriers, longer lines). Don't edit the `trolley/` engine (`trolley-automation-plan.md` changes it).
   - DONE 2026-12-22, v1.0.296 (`Journeys`, `RiderSwitchBlock`, `gen_travel_chat7.py`; guide section "Deeper lines (chat 7)"). No mixins. The rider swap at switches, junctions and transfers is untested (no rider in a test world).
8. **Walkways and lifts (Sonnet medium, moves players):** DONE 2026-12-22, v1.0.300. (43) Moving Walkway (pre-Bronze); (44) Express Walkway (Steel); (45) Escalator; (46) Paternoster Lift; (47) Passenger Tube with stations (Brass, riders on a fixed path, id distinct from the item `pneumatic_tube`); (48) Slide Pole + Spiral Chute (down only).
9. **Water routes (Sonnet medium, acts on boats):** DONE 2026-12-22. (49) Current Jet; (50) Express Jet (Steel); (51) Boat Tow Line (on chat 2 cables); (52) Boat Lock (gate + chamber); (53) Mooring Stage (holds, relaunches); (54) Guide Buoys (boats follow the chain). No new vehicles. VERIFY first: a player-steered boat is moved on the client, so pushes must apply there.
10. **Wearables (Sonnet medium):** DONE 2026-12-23, v1.0.308. (55) Roller Skates (faster on asphalt and walkways); (56) Steel Skates; (57) Rail Grinders (grind rails and cables); (58) Magnet Boots (VERIFY: may need a mixin; droppable); (59) Steel Grapple; (60) Titanium Grapple (tiers of the existing `grappling_hook`).
11. **Network and stations (Sonnet medium):** DONE 2026-12-23, v1.0.311. (61) Route Map Table; (62) Waypoint Signpost; (63) Tickets + Ticket Punch; (64) Turnstile; (65) Station Announcer; (66) station decor set (`tools/decor/gen_decor.py` for plain blocks). `station_sign`, `station_bell` and the departure board already exist.
12. **Polish (Sonnet low):** DONE 2026-12-25. Ponder scenes, advancements, decor for stations and towers. No new features.
13. **Audit (Opus high):** DONE 2026-12-25 (on Sonnet medium). all build chats, performance, Sable run, balance, bug pass.

## Extras to fold in per chat
- Own recipes, lang and JEI info in each build chat; Ponder waits for chat 12.
- Sable: cables, cannons and stations work within one sub-level and refuse to link across two; position checks through `SableCompat`.
- Performance: riders follow a precomputed path, no per-tick area scans.
- Gates: walkways pre-Bronze (express Steel), tubes Brass, Titanium tiers Thermal, cannons Fire, jetpacks Combustion.
- Stretch cuts if a chat runs long: 23, 35, 39, 54, 58.

**Why:** the user wants faster ways to get places; trolleys could not carry players and the zipline pulley was only a hop. Expanded after chat 3 to cover walking, lifts, water, gear and wayfinding.

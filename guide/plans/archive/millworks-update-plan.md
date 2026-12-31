---
name: millworks-update-plan
description: "Millworks update (v1.0.37): 48 industrial blocks, 24 Cast Iron / 12 Bronze / 12 Steel; all stages M1-M14 built + merged into main (32db9e3f), not checked by eye"
metadata:
  node_type: memory
  type: project
  originSessionId: cfa31f3b-1d2f-4547-a7eb-b567d7e8ee1f
  modified: 2026-12-08T12:03:50.626Z
---

Planning started 2026-12-07 on branch version-1.0.36. Working name "Millworks" (package `millworks/`), not yet confirmed by the user.

User decisions so far:
- Split is **by block count**: 24 Cast Iron / 12 Bronze / 12 Steel (48 blocks; user raised it from the drafted 12/6/6).
- Keep all four risky pieces: boiler consumers (Steam Hammer, Steam Turbine; boiler-counting mixin), track materials (Create TrackMaterial API), Pneumatic Tubes (fan-powered Bronze item network), Bronze Shaft Bushing (greased, -2% stress each, cap 20%; stress mixin).
- Extras all taken: Compressed tiers (Steam Hammer, Bucket Elevator, Water Tower, Turbine), Display Sources + Smoke Detector link for gas lamps, Cooking Range/Skillet/Brazier food line, Ponder/JEI/advancements/Fabrication routes.

First 24 drafted: CI Steam Hammer, Edge Runner Mill, Cooking Range, Gas Lamp, Gas Street Light, Brazier, Water Tower, Tower Clock, Strongbox, Feeding Trough, Roller Conveyor, Cast Iron Track; Bronze Engine Order Telegraph, Weather Vane, Bilge Pump, Pneumatic Tubes, Shaft Bushing, Hydraulic Ram; Steel Shipping Container, Pallet Rack, Steel Chute, Industrial Fan, Bucket Elevator, Steam Turbine.

Locked 2026-12-07: name **Millworks**, package `millworks/`, guide `guide/systems/millworks.md`, **v1.0.37**. All 48 blocks kept. Tracks: Cast Iron, Bronze AND Steel.
Blocks 25-48: CI Vertical Boiler, Coal Bunker, Pressure Cooker, Rendering Vat (Tallow, Soap), Pug Mill, Tumbler, Printing Press, Pitcher Pump, Postbox, Semaphore Signal, Buffer Stop, Water Crane; Bronze Anemometer, Barometer, Water Propeller, Potion Fountain, Diving Bell, Handwheel; Steel Gasometer, Air Compressor (powers Pneumatic Tubes 2x), Scissor Lift, Item Counter, Train Loading Chute, Railway Crossing Gate.

Build started 2026-12-07: feature branch `millworks` (worktree `../cemr-millworks`, base commit dcc4f03d = spec in guide/systems/millworks.md + skeleton + SteamConsumers/StressReducers APIs and mixins). Stage worktrees `../cemr-mw-<stage>` on branches `mw-<stage>` (m1..m9, m5a/m5b, m6a/m6b, m7a/m7b, m10). M10 Kinetic queued until a slot frees (12-agent cap). Then M11 fab routes, M12 advancements, M13 Ponder, M14 mixins (Opus).

2026-12-07 progress: M1-M10 all built and merged into `millworks`; full build, check_assets, a smoke game test placing all 73 blocks (also with Sable) and a client resource load all pass (Brazier blockstate fix). Opus fixes during merge: Coal Bunker feeds Blaze Burners via tryUpdateFuel; Feeding Trough uses tag `feeding_trough_food` (vanilla `<animal>_food` tags DO exist in 1.21.1); all Steel blocks in needs_iron_tool. Wrap-up running: M11 fab routes, M12 advancements (Haiku), M13a/M13b Ponder. Still open: optional Steel/Create chute linking mixin, visual polish list (static shafts on Pressure Cooker/Vat/Air Compressor, Crossing Gate arm 2 not 3 blocks), nothing checked by eye in a world yet. JSON merge-conflict resolver lives in the session scratchpad (union of both sides).

2026-12-07 done: M11 fab routes (5 blocks), M12 34 advancements, M13 17 Ponder scenes, M14 guide closed. Branch `millworks` (worktree ../cemr-millworks, 39 commits on version-1.0.36) awaits the user's OK to merge; open items listed at the end of guide/systems/millworks.md.
2026-12-08: user said merge into main: fast-forwarded main to 32db9e3f (also brings the Version 1.0.36 commit); build + check_assets pass on main; millworks worktree/branch removed.

Related: [[industrial-update-plan]], [[foundry-tier-plan]], [[lubrication-update-plan]], [[parallel-stage-agents]]

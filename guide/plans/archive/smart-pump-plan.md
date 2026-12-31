---
name: smart-pump-plan
description: "Smart Mechanical Pump (pump + smart pipe filter) plan (planned as v1.0.39, which Redstone Synthesis took; use the next version): user's decisions on tiers, controls, Stock Link demand, face label"
metadata:
  node_type: memory
  type: project
  originSessionId: 7917c827-41da-4484-907b-ff42d09d1121
  modified: 2026-12-08T21:52:59.542Z
---

Built + merged into main (62def1d9, v1.0.40) on 2026-12-08; mixins verified by a temporary game test (flow, filter, invert, limiter, metering all passed); visuals (face label, value boxes, Ponder) not checked by eye. Filter slot and label moved to model +Z so they sit on TOP of horizontal pumps. User's decisions:
- Base (Create/copper) + every FluidTier (13: Iron, Galvanized, Bronze, Cast Iron, Steel, Blazesteel and the Compressed versions, incl. plain Compressed) = 14 blocks.
- Controls: blacklist/invert, redstone mode, flow limiter (mB/t cap), metering (N mB per redstone pulse).
- Live mB/t label drawn as text ON THE PUMP FACE, always visible (not floating, not crosshair-only).
- Level keeper = "pump on item demand" ONLY via a Stock Link: pump is tuned to a Stock Link (like Factory Gauge / Production Port) and runs while the network holds < N of an item. No fluid stock tracking.
- Comparator output, Display Source + goggles, Ponder + advancement + JEI info.
- Recipe: shapeless Mechanical Pump + Smart Fluid Pipe (tiers: that tier's pump + smart pipe).

Technical approach found: Create's PumpFluidTransferBehaviour is package-private, so the filter goes through a mixin on FluidTransportBehaviour.canPullFluidFrom. Limiter/metering/real mB/t go through a mixin on FluidNetwork.tick (its `visited` set + `transferSpeed`, measured at its drain/fill).
Related: [[thermal-mechanism-plan]] (tier gate inherited from tiered pumps).

---
name: distillation-update-plan
description: "Distillation Column 3 -> 8 levels: per-result condense level, new fractions, reflux, cracking, Condenser/Valve/Compressed segments, steel decor; planned 2026-12-06, not built"
metadata:
  node_type: memory
  type: project
  originSessionId: 6bd6ac37-772a-4dc5-9b44-85cd81fb5f63
  modified: 2026-12-06T05:22:29.375Z
---

Planned and built 2026-12-06 on branch `distillation` (worktree ../cemr-distillation), version 1.0.33; merged into main as 4ae48c7 after the Hardware update (1.0.32). 13 temporary game tests passed (deleted before commit); client log clean; visuals and Ponder framing not checked by eye. Also fixed: Distillation Column now implements HeatDemander (Heat Exchanger used to heat it for free). User felt 3 levels too small for an industrial block.

User's decisions (picked every option offered):
- MAX_LEVELS 3 -> 8 (Compressed Column also 8, not 16).
- Payoff: per-result `level` in recipe JSON (heavy low, light high), more fractions per recipe (new fluids Fuel Oil, Kerosene, Fuel Gas, Glycerin + Paraffin Wax item), reflux speed bonus for spare segments, cracking recipes (Superheated / Ultra).
- New blocks: Condenser Segment (Coolant -> speed), Draw-off Valve Segment (push / reflux / vent), Compressed Column + Compressed Segment, Steel Catwalk/Stairs/Railing/Ladder/Grating decor.
- Extras: comparator output, new fuel uses (Heat Exchanger becomes a fuel table), Paraffin Wax uses (waxes copper, candles, torches), advancements + JEI pages + Ponder.

Confirmed 2026-12-06: reflux +15%/spare segment cap +60%, Condenser +25% (max 2), Naphtha moves L3 -> L6 (breaking for 3-tall towers), Fuel Gas = Superheated in Heat Exchanger at 30 mB per 60 ticks of work (expensive drain; user choice).

**Why:** user loves content; extra levels need a reason to exist.
**How to apply:** full stage table was given in chat; version 1.0.32 (Hardware update shifts to 1.0.33 if built after). Related: [[industry-line-plan]], [[hardware-update-plan]], [[parallel-stage-agents]].

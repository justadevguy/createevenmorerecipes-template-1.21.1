---
name: parallel-gauge-plan
description: "Parallel Factory Gauge, the final (third) factory gauge tier above the Advanced Factory Gauge; user's decisions from 2026-12-03"
metadata:
  node_type: memory
  type: project
  originSessionId: de049d74-c700-4f9e-a721-3d25bacf5a86
  modified: 2026-12-04T02:34:59.034Z
---

Final factory gauge tier: Create → Advanced (Logistics Mechanism, purple) → Parallel Factory Gauge (Parallel Mechanism, red). Built and merged into main 2026-12-04 (bacb94e); game tests passed, in-game client check not yet done.

User's decisions:
- Features: batch requests (up to 3 crafts' inputs per request when far below target, promises 3x output), partial batches (request as many crafts as the network can cover instead of failing), bigger restocker (27 stacks per order vs Create's 9).
- Rejected: multiple recipe addresses.
- Limits: 27 inputs (third input grid), 96-block links, 10-tick request interval.
- Recipe: shapeless Advanced Factory Gauge + Parallel Mechanism + Steel Sheet Block.

- Also a Compressed Parallel Factory Gauge (added 2026-12-03): 2x the Parallel's link range (192) and up to 9 crafts per request; everything else as Parallel. Recipe: Parallel gauge + 4 Bronze Sheet Blocks (user found Copper Sheet Blocks too plain, 2026-12-04).

**Why:** "Parallel" tier theme = more throughput per request, matching the Parallel machines.
**How to apply:** Generalise the Advanced gauge's boolean flag into a tier (keep the saved `Advanced` NBT readable); the tiers are NORMAL / ADVANCED / PARALLEL / COMPRESSED_PARALLEL. Related: [[network-tier-plan]].

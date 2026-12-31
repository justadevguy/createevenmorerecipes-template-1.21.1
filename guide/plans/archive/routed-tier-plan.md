---
name: routed-tier-plan
description: "Routed machine tier between Parallel and Compressed Parallel (package-routing lanes): built and merged into main (4671e55) on 2026-12-04"
metadata:
  node_type: memory
  type: project
  originSessionId: 40e02663-8041-4b3d-9bad-64cbc2fb5f07
  modified: 2026-12-04T22:20:57.273Z
---

**Routed** tier, magenta, sits Parallel → Routed → Compressed Parallel. The user decided the design on 2026-12-04 and asked for all of it to be built in order. All 8 steps were built and game-tested, then merged into main (4671e55) on 2026-12-04. The worktree and branch are deleted. Nothing was pushed.

User decisions:
- All five machines are routed: Press, Mixer, Deployer, Dual Arm, Assembly Station.
- Each lane has an AddressFilter plus a "send output to" address, edited in the Logistics Node screen.
- Compressed Parallel inherits routing.
- The Dual Arm becomes a sorting arm.
- The Assembly Station gets 3 recipe lanes.
- The tier replaces the Production Port for these machines (see [[network-tier-plan]]).

Defaults Claude picked (the user didn't object):
- Parallel speed, 1.5x Parallel stress.
- One stack per stroke inside a package (Compressed Parallel: the whole package).
- Processed packages lose Create order data.
- Recipe: Parallel machine + Logistics Node + Logistics Mechanism.

Choices made while building:
- Each station lane takes its result from a "Makes" ghost slot in the route screen; empty falls back to the top filter.
- Station sizes: Routed 3x4 work slots and 18 outputs; Compressed 3x6 and 27 (was 16/18).
- On the sorting arm, filtered outputs win; unfiltered outputs only take what no filter claims.

**Why:** the user wanted a machine tier tied to the Logistics Node.
**How to apply:** the CLAUDE.md "Parallel machines" section documents the design. The route screen's ghost slots are shared with the Smart Logistics Node: index 1 is the contents filter, index 2 the station's lane result.

---
name: network-tier-plan
description: "Network logistics tier above Parallel: user's decisions (2026-12-03) and what was built (all 7 stages, 2026-12-04)"
metadata:
  node_type: memory
  type: project
  originSessionId: db8a64fb-0cc7-4afb-bb1f-62e04f3d7b5f
  modified: 2026-12-04T21:42:59.845Z
---

Next tier above Parallel / Parallel Mechanism is themed on Create 6 logistics ("Parallel made machines fast; this tier makes the network keep up").

User's decisions (2026-12-03):
- Build: Production Port, Cargo Crate (+ Cargo Packager), Reinforced Chain, Cargo Frogport, Cargo Postbox, Smart Logistics Node, Network Monitor.
- Physical transport only: ingredients always arrive as packages, never pulled straight from network inventories.
- Production Port is one attachment block for any machine, not Networked versions of each machine. It reads the recipe automatically from the machine it faces.
- Crates are heavy-lane only (Reinforced Chain links, Cargo Frogport, Cargo Postbox).
- Chain upgrade = a Reinforced Chain item used to connect existing Chain Conveyors, not a new conveyor block.
- Mechanism: "Network Mechanism", teal, sequenced assembly on a Parallel Mechanism.
- No Compressed variants. On-demand autocrafting "Dispatch Core" is a LATER phase (not built).
- 2026-12-04: the Routed machine tier ([[routed-tier-plan]]) does the Port's job for the five Parallel-line machines; the Port is for Create's and other mods' machines.

Built 2026-12-04 on branch worktree-network-tier (stages 1-7 committed, see CLAUDE.md "Network tier"). Deviations from the plan: the Cargo Postbox keeps 18 slots (Create's postbox menu is fixed at 2x9), not 54; the Production Port orders item ingredients only (fluids piped).

**Why:** Create 6 already does keep-in-stock factories via gauges; the gaps are throughput, make-to-order, multi-step chains and visibility.
**How to apply:** Keep new blocks single-tier. A Dispatch Core would drive Production Ports through `ProductionPorts.on(network)`. Related: [[blazesteel-tier-plan]].

---
name: supply-chain-plan
description: "Supply Chain plan, 2026-12-22: 48 features in 8 build chats + a mixin review after chat 2 + polish/audit (fluid stock network, package tracking, control centre, smart factories, contracts, trolley/train links)"
metadata:
  type: project
  chat_topic: SupplyChain
---

Planned 2026-12-22. An expansion of Create's logistics that ties in Overhead Trolleys, fluids and the industry systems. Builds on `guide/systems/`: `logistics2.md` (Fluid Packager, Tank Port), `industrial-logistics.md`, `logistics-extensions.md`, `postal.md`, `grand-multiblocks.md`, `trolley.md`. Add a guide `guide/systems/supply-chain.md` in chat 1 and a section per chat.

**User decisions (2026-12-22):**
- All four headlines: contracts, fluid stock network, smart factories, tracking and control.
- 48 features.
- Contracts work solo and multiplayer (generated contracts, and players post their own orders).
- Trolley Automation (`trolley-automation-plan.md`) stays as planned; this plan only adds links to trolleys.
- Chats 1 and 2 are built on Sonnet (not Opus), then an Opus review of their mixins right after chat 2, before chat 4 builds on them.

## Features and chats (sequential, each merged before the next; model + effort are suggestions)
1. **DONE 2026-12-22, v1.0.280. Fluid stock (Sonnet medium, mixins into Create's stock network):** (1) Fluid Stock Link (a tank reports its fluid to the network in mB); (2) fluids in the Stock Keeper (icons, amounts, search); (3) ordering in buckets, delivered as canister packages; (4) Factory Gauge fluid mode; (5) Dispensing Tap (fills the held container from the network); (6) Tank Farm Board (network-wide fluid totals). VERIFY FIRST: prove a fluid stand-in entry can live in `InventorySummary` (keyed by item) without breaking ordinary Create orders; stop and re-plan 1-4 if not.
   - As built (`guide/systems/supply-chain.md`): VERIFY passed (stand-in item keys beside items). The Fluid Stock Link sits on a Fluid Packager and needs no stock-network mixin (it overrides `PackagerLinkBlockEntity`); mixins only for the Factory Gauge and Stock Keeper. A new Fluid Marker item names a fluid for the gauge and tap. Stand-in counts are mB: later readers of summaries must handle them (`FluidStock.is`).
2. **DONE 2026-12-22, v1.0.286. Tracking (Sonnet medium, mixins):** (7) tracking numbers and package history; (8) Scan Post; (9) Tracking Tablet; (10) order priorities; (11) packager queue viewer (reorder, cancel); (12) Lost Package Office. Verified: Create has no request queue, only `PackagerBlockEntity.queuedExitingPackages`; hooks are `attemptToSend` (one `List.add`, one `heldBox` write) and `unwrapBox` (no `LogisticsManager` mixin).
3. **DONE 2026-12-22, v1.0.291. Mixin review (Opus high, no features):** review every mixin and mixin-backed path of chats 1-2 and fix what it finds: lost or duplicated fluid and packages, changed behaviour of ordinary Create orders, state across a world reload, per-tick cost, Sable run. A clean launch does not prove any of these.
   - As built (`guide/systems/supply-chain.md`, "Mixin review"): about 20 fixes. For later chats: ask `FluidStockLinkBlockEntity.shippable` before promising fluid, use `FluidStock.itemsMatching` for filter lookups, and expect boxes without address and order to have no tracking number.
4. **DONE 2026-12-22, v1.0.297. Control centre (Sonnet medium):** (13) Network Monitor; (14) throughput history graph; (15) Stock Alarm Panel (min/max rules); (16) Order Scheduler; (17) stock reservations; (18) handheld Network Remote.
   - As built (`guide/systems/supply-chain.md`, "Control centre"): the existing `network_monitor` block got the screen and graph (no second block); reservations are per network and enforced in the request planner, so later chats that record what they order must count with `Reservations.free`.
5. **DONE 2026-12-22, v1.0.298. Smart factories (Sonnet medium):** (19) Supply Hatch (Grand Multiblocks order their own inputs); (20) Dispatch Hatch; (21) recipe choice by Recipe Card; (22) Fluid Supply Hatch; (23) Maintenance Supply Bin (lubricant, spare parts); (24) Factory Floor Board. Hatches have no ticker: the controller drives them.
   - As built (`guide/systems/supply-chain.md`, "Smart factories"): four new `HatchRole`s driven by the controller; recipe choice also takes a Fluid Marker; chat 9 Compressed hatches and chat 8 trolley-fed hatches build on `FactorySupply`.
6. **DONE 2026-12-23, v1.0.310.** **Contracts (Sonnet medium, new framework):** (25) Freight Office (datapack contracts); (26) Delivery Dock; (27) Contract Clipboard; (28) reputation levels; (29) Freight Vouchers and exchange; (30) contract board and Display Source.
7. **DONE 2026-12-25. Advanced and multiplayer contracts (Sonnet medium):** (31) Player Order Board with held payment; (32) sealed-crate courier runs (distance through `SableCompat`); (33) rush orders; (34) standing contracts filled from the network; (35) industrial and bulk fluid contracts; (36) company ledger and leaderboard.
8. **DONE 2026-12-25. Transport links (Sonnet medium):** (37) Trolley Delivery Dock; (38) trolley tracking checkpoints; (39) Tanker Trolley fluid deliveries; (40) train freight contracts; (41) Intermodal Terminal multiblock; (42) trolley-fed supply hatches. Check `plan_section.py trolley-automation` first and build on what is merged.
9. **DONE 2026-12-25. Tiers and decor (Sonnet low):** (43) Compressed Fluid Stock Link; (44) Compressed Dispensing Tap; (45) Compressed Supply and Dispatch Hatches; (46) Compressed Delivery Dock; (47) Steel and Titanium Freight Office upgrades; (48) logistics decor and voucher cosmetics.
10. **DONE 2026-12-25. Polish + audit (Sonnet low):** Ponder, JEI pages, advancements, guide, Sable run, performance check.

## Extras to fold in per chat
- Recipes, JEI info, lang, guide notes, goggles, comparator output; a Display Source wherever there is a reading; Ponder waits for chat 10.
- Gates: base machines use Brass-level mechanisms (Precision / Logistics Mechanism); Steel and Titanium versions use `gated/` metal tags; Steel fluid parts stay Thermal gated.
- Vouchers never buy metal or gated items (no infinite metal, no skipping progression).
- Cache network reads; no area scans per tick.
- Sable: anything comparing block and global positions goes through `SableCompat`; run `-Pwith_sable=true` for mixin changes.
- Shared ground with Trolley Automation (its priority tags, stock orders and Factory Gauge trolley mode): share the priority concept, check its mixins before touching `FactoryPanelBehaviour`, and run the two plans one chat at a time.

## Why
The mod has many separate logistics systems (packages, links, gauges, trolleys, freight, fluid packagers, multiblocks). This update joins them: fluids become first-class network stock, packages can be followed, factories supply themselves, and contracts give the output somewhere to go.

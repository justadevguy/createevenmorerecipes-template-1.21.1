---
name: industrial-logistics-plan
description: "Industrial Logistics plan, 2026-12-20: 27 features in 5 sequential chats (demand-driven industry, freight containers, bulk fluid/gas, factory floor + warehouse, Compressed/Supercompressed twins + polish); package indlog/; chat 1 DONE (v1.0.94), chat 2 DONE (merged v1.0.101), chat 3 DONE (merged v1.0.104), chat 4 DONE (merged v1.0.107), next chat 5 on Sonnet medium"
metadata:
  node_type: memory
  type: project
  modified: 2026-12-20T04:31:55.420Z
  originSessionId: 795bf40a-c198-4592-9819-00f75e647236
---

"Industry x logistics", planned with the user 2026-12-20 (`/plan-update industry x logistics`). New package `indlog/` (own holder, client class, generator `tools/indlog/gen_indlog_chatN.py`, guide `guide/systems/industrial-logistics.md`, added to `guide/README.md` in chat 1). Builds on [[finished-updates]]: Network tier (Production Port, Dispatch Core, Network Monitor, Cargo Crate / Postbox / Frogport, Reinforced Chain: `network.md`), Logistics II (Fluid Packager + Canisters, Package Tubes on the Millworks pneumatic engine, Gateway, Cannon: `logistics2.md`), Casing Expansion, Transport, Industry III/IV, Grand Multiblocks, Supercompressed (`compressed.md`). Related plan: [[multiblocks-2-plan]] (chat 1 merged v1.0.91).

## User decisions
- **All four directions:** demand-driven industry, freight and warehouse, bulk fluid and gas logistics, factory-floor transport.
- **Independent:** no new Grand Multiblocks or Industry III frame structures, no edits to their generators. Line Feeder reads frame / Industry IV / Grand hatch recipes generically, so More Multiblocks can land before or after.
- **Supercompressed twins added** (chat 5), next to the Compressed twins.
- Model + effort per chat are my suggestions, not confirmed (user was offered: chat 2 on Sonnet, dropping stretch items, reordering; they only asked for the Supercompressed twins).

## Features and chats (sequential, each merged into main via /finish before the next)
1. **Chat 1, Demand-driven core (Sonnet high) - DONE 2026-12-19, merged as v1.0.94:** (1) Line Feeder (Production Port variant that resolves Industry IV, frame_processing and Grand-hatch recipes); (2) Fluid Production Port (also orders fluid ingredients as canisters via the Fluid Packager; Production Port leaves fluids to pipes today); (3) Production Planner (Dispatch Core extension: breaks a goal into sub-goals up to 4 levels deep); (4) Line Efficiency Meter (cycles / idle %, Display Source, comparator; event counters, no scans); (5) Andon Tower (Running / Starved / Blocked light tower); (6) Shift Timer (redstone windows by time of day).
2. **Chat 2, Freight and containers - DONE 2026-12-20, merged as v1.0.101; built on Sonnet (Opus high: generalises the crate mixins into Create's package / postbox / station code):** (7) Shipping Container (81-slot heavy package, 3x a Cargo Crate); (8) Container Packager / Unpacker; (9) Freight Postbox (station postbox for containers and crates); (10) Freight Frogport (reach 32); (11) Pallet + Pallet Wrapper (single-item bulk package); (12) Inbound Manifest Display Source (small, droppable).
3. **Chat 3, Bulk fluid and gas - DONE 2026-12-20, merged as v1.0.104 (reshaped, see Chat 3 facts; Sonnet high):** (13) Tank Container (bulk-fluid carrier built on chat 2); (14) Gas Cylinder + Cylinder Rack (gases travel as items); (15) Loading Arm / Unloading Arm (fill and empty containers, Rail Tanks, cylinders); (16) Fluid Manifold (filtered 1-to-N fluid routing); (17) Pumping Station (pipeline booster).
4. **Chat 4, Factory floor and warehouse - DONE 2026-12-20, merged as v1.0.107 (reshaped, see Chat 4 facts; Sonnet high):** (18) Roller Conveyor (unpowered downhill conveyor, 3 tiers); (19) Freight Lift (vertical item / package lift); (20) Racking Bay (stock-aware rack, 3 tiers); (21) Picking Display (Order Slip lines on a wall display); (22) Cross-Dock Gate (splits containers by address; STRETCH); (23) Transfer Shuttle (rail shuttle between two lines; STRETCH).
5. **Chat 5, Twins and polish (Sonnet medium):** (24) Compressed twins (Line Feeder, Container Packager, Loading Arm); (25) Supercompressed twins of the same machines (follow `compressed.md` "Supercompressed tier"; `check_supercompressed.py` has a `PENDING` list: keep it empty); (26) Ponder for all of it (about 8 scenes); (27) JEI info pages, advancements audit, guide + `gen_guide_toc.py`, `check_all.py`, `check_boot.py --sable`.
Droppable: 12, 22, 23.

## Extras to fold in per chat
JEI info page, lang, advancements, Display Source where listed, guide section, `check_all.py` per chat; Ponder only in chat 5. Counters and meters update on events, not per-tick area scans.

## VERIFY before building
- Chat 1: can `ProductionRecipes.typesFor` take a resolver list; do Frame / Industry IV machines expose item handlers a Packager can attach to; can `DispatchPlanner` (plain Java) recurse.
- Chat 2: do `CrateCarrier` and `PackageItemCrateMixin` generalise to 81 slots; how `StationBlockEntityMixin` marks cargo ports. If it needs a second wave of Create mixins, split chat 2 in two. Check descriptors with `javap -c -p` (defaultRequire 1).
- Chat 3: Create packages carry NO fluids; Canisters (`fluid_content`) are the carrier (see logistics-2 plan). Check Fluid Packager, Canister capacity and Rail Tank first, so Tank Container / Gas Cylinder do not duplicate them. Corrosion / viscosity / gas rules.
- Chat 4: whether Create 6's elevator or contraption code helps the Freight Lift; Racking Bay overlaps Bulk Silo / Cryo Vault, so it only adds Stock Link view + per-item-type layout.
- All: `python3 tools/reg_find.py <id>` on every new id.

## Chat 1 facts (not in the guide beyond `industrial-logistics.md`)
- Industry IV machines were already readable by a plain Production Port (Workshop machines); Line Feeder only adds Frame controllers + Grand item hatches. Planner is a Dispatch Core subclass (depth 4, 60 ticks), not a new menu. Grand output hatch = `Status.OUTPUT_ONLY`.
- Fluid Production Port: empties go to an adjacent sign starting "Empties". Verified in a temp game test; NOT verified: ordering from a real Fluid Packager, a Grand hatch pair, visuals.
- Merge note: `en_us.json` conflicts are resolved by taking main's file and re-adding keys with `lang_add.py -f`.
- Chat 5 Ponder should cover Line Feeder, Fluid Production Port, Planner, Meter/Andon/Shift (no Ponder yet).

## Chat 2 facts (not in the guide beyond `industrial-logistics.md`)
- No new Create mixins: containers/pallets extend `CargoCrateItem` (`slots()`, `isFreight()`), so the heavy lane applied for free; Freight ports = `FreightCarrier`. Item id is `freight_container` (Millworks owns `shipping_container`; run `reg_find.py` on ids BEFORE building). Pallet is 108 slots, one item type.
- Dropped: Inbound Manifest Display Source (12), separate Container Unpacker. Freight Frogport frog stays teal. NOT verified: chain/train end to end, refused-box behaviour on a chain, visuals, Stock Ticker orders through the new packagers.
- Chat 3 can build the Tank Container on `CargoCrateItem`/`FreightCarrier` the same way (own slots, freight flag).

## Chat 3 facts (not in the guide beyond `industrial-logistics.md`)
- Reshaped: Fluid Loading Arm, Gas Cylinder, Rail Tank, Fluid Manifold already existed. Built: Tank Container (512-bucket `CanisterItem`, Fluid Packager needs a 512,000 mB tank), Canister Rack + Cylinder Rack (load/unload items from pipes; replace Loading/Unloading Arm), Fluid Router (replaces filtered manifold), Pumping Station (moves between handlers, not a pipe booster). Holder `indlog/bulk/IndBulk`, generator `gen_indlog_chat3.py`.
- Chat 5 twins: Loading Arm twin dropped (no new arm); use Container Packager / Line Feeder / (optionally Canister Rack, Pumping Station). Ponder for chat 5 should add the racks, router, pump.
- Worktrees multiblocks-2-chat5 and trolley-chat3 were open with uncommitted work when chat 3 started (parallel, despite the one-at-a-time rule): merges touch en_us.json / mod_version.

## Chat 4 facts (not in the guide beyond `industrial-logistics.md`)
- Reshaped: Millworks already had flat Roller Conveyor, Bucket Elevator, Scissor Lift. Built in `indlog/floor/` (holder `IndFloor`, generator `gen_indlog_chat4.py`): 3 Gravity Rollers (stepped ramps), Freight Lift (package-only, column partner scan, 64 range), 3 Racking Bays (lanes, one item type per lane, pin), Picking Display (Order Slip vs inventory behind, renderer), Cross-Dock Gate (sign address filter). Dropped: Transfer Shuttle.
- Chat 5 twins candidates: Container Packager, Line Feeder, Racking Bay (Compressed Racking Bay already exists as a tier, not a Compressed twin), Pumping Station. Ponder for chat 5 should also cover Gravity Roller, Freight Lift, Racking Bay, Picking Display, Gate. NOT verified: Gravity Roller carrying entities, visuals (Picking Display text layout, lift door), Sable run, Display Link on a bay.
- Merge note: main was at 1.0.106 when finishing; the merge of en_us.json was clean this time.

## Rules and collisions
- Thermal gate: Heavy Mechanism (thermal_mechanism based) or a gated input in every Cast Iron / Steel / Titanium recipe; Steel/Titanium/etc. inputs use `createevenmorerecipes:gated/<form>/<metal>`; Network-tier parts use the Network Mechanism.
- No infinite metal: containers, pallets, racks only move or store; no recipe makes metal.
- Frontier: nothing in this update is pre-Bronze.
- Sable: Freight Lift, Shuttle, Pumping Station distance / entity checks via `SableCompat`; run `check_boot.py --sable` in chat 5 (and after any mixin, chat 2).
- Shared `en_us.json`, `mod_version`, tag files with multiblocks-2: strictly one chat at a time across both plans, no parallel worktrees.

## Why
User loves extra content and picked all four directions. Gaps: Production Ports cannot feed Industry IV / frame machines or fluids, no bulk package above a 27-slot crate, no train freight terminal for bulk, no pipeline/gas logistics beyond Canisters, no factory-floor movers, no Supercompressed logistics twins.

## How to apply
Run `/chat industrial-logistics` in a new chat for chat 1. Each chat: worktree off main, bump `mod_version` (currently 1.0.91 + whatever merged), run `/finish`.

---
name: trolley-automation-plan
description: "Trolley Automation plan, 2026-12-22: 48 features in 8 build chats + polish/audit (upgrades, servicing, workshop automation, dispatch, stock orders, bulk freight, trains)"
metadata:
  type: project
  chat_topic: TrolleyAutomation
---

Planned 2026-12-22. Extends Overhead Trolleys (`guide/systems/trolley.md`, plans `archive/trolley-plan.md` and `archive/trolley-expansion-plan.md`): package `trolley/`, engine `millworks/pneumatic`, JEI `compat/jei/TrolleyInfo`. Add a guide section per chat and run `gen_guide_toc.py`.

**User decisions (2026-12-22):**
- Themes: upgrade system, fleet automation, Create stock network logistics, bulk freight (all four).
- About 48 features.
- Servicing and bonus: real wear (slows a trolley, never breaks it), fixed by servicing, plus a temporary lubrication speed bonus; a gamerule turns wear off. Trolleys without the data count as unworn.

## Features and chats (sequential, each merged before the next; model + effort are suggestions)
1. **Upgrades (Sonnet medium, new upgrade data; old trolleys keep working):** (1) Bearing and Rack tiers II and III; (2) Address Plate upgrade; (3) Cargo Filter upgrade; (4) Self-Drive Motor (moves without a Drive Wheel); (5) Upgrade Bench (installs and removes automatically); (6) Upgrade Template (copies one setup). Higher tiers Thermal gated. DONE 2026-12-22, v1.0.268.
2. **Servicing (Sonnet medium, new system):** (7) wear, odometer, gamerule; (8) Service Bay; (9) Lubricator Arm (our lubricants); (10) hand Maintenance Kit; (11) Wear Detector + display source; (12) Sealed Bearing upgrade. Base servicing is pre-Bronze. DONE 2026-12-22, v1.0.272.
3. **Workshop automation (Sonnet low, single machines):** (13) Trolley Assembler (keeps each recipe's gate); (14) Auto Painter; (15) Route Programmer; (16) Cargo Dumper; (17) Bulk Loader; (18) Trolley Inserter and Ejector (funnels, belts). DONE 2026-12-22, v1.0.276.
4. **DONE 2026-12-22, v1.0.281.** **Smart dispatch (Sonnet medium, network-wide logic, no area scans per tick):** (19) Dispatch Controller; (20) Demand Station; (21) priority tags; (22) Parking Yard; (23) auto-return of idle empties; (24) Dispatch Monitor.
5. **DONE 2026-12-22, v1.0.285.** **Stock orders (Sonnet medium; Opus high if a mixin is needed):** (25) Freight Requester (orders from Create's stock network); (26) stock-linked Loading Station; (27) Restock Station; (28) Order Ticket; (29) Freight Board; (30) sorting by stock address.
6. **DONE 2026-12-22, v1.0.288.** **Supply chains (Sonnet medium, builds on chat 5):** (31) Factory Gauge trolley mode; (32) empty package returns; (33) Batch Station; (34) Cross-dock (splits cargo by address); (35) Overflow Warehouse stop; (36) Shortage Alarm.
7. **DONE 2026-12-22, v1.0.295.** **Bulk freight (Sonnet medium, mostly Titanium):** (37) Vault Dock; (38) high-rate Fluid Dock; (39) Freight Trolley; (40) Hopper Trolley (drops cargo while passing); (41) Floor Grabber; (42) Compressed Vault Dock.
8. **DONE 2026-12-22, v1.0.301.** **Trolley trains (Opus high, shared tube engine, highest risk so last):** (43) Coupler; (44) Tractor Trolley; (45) Train Station; (46) Train Signal; (47) Decoupling Yard; (48) train display.
9. **DONE 2026-12-22.** **Polish + audit (Sonnet low):** Ponder, advancements, decor, balance, performance, Sable run. No new features.


## Extras to fold in per chat
- Recipes, JEI info, lang, guide notes, goggles, comparator output; Display Source wherever there is a reading; Ponder waits for chat 9.
- Sable: anything comparing block and global positions goes through `SableCompat`; run `-Pwith_sable=true` for engine changes.
- Metal: nothing returns or multiplies metal. Gates and `gated/` tags as in `guide/rules.md`.
- Droppable if a chat runs long: 6, 12, 18, 29, 36, 41, 47.
- Other open plans share lang, tag files and `mod_version`: run these chats one at a time.

## VERIFY before building
- Chat 1: how the upgrade bit mask (`Trolleys.UPGRADES`) extends to tiers without breaking saved stacks. ANSWERED: append constants to `TrolleyUpgrade` (bit = ordinal), one per `Family`; go through `TrolleyUpgrades.change`, never the mask. A servicing station (chat 2) can copy `UpgradeBenchBlockEntity` (`passThrough`, `nextStep`, `cargoConditions`).
- Chat 2: where distance travelled can be counted in the tube engine without per-tick cost.
- Chat 3: Assembler recipe source (reuse the crafting recipes, so gates hold).
- Chats 5 and 6: Create's stock request and Factory Gauge APIs (`create_src.py LogisticsManager`, `PackagerBlockEntity`, `FactoryPanelBehaviour`). ANSWERED for requests: static `LogisticsManager`, see the chat 5 guide section (`OrderBook`); Factory Gauges ANSWERED (chat 6): gauges mounted on a station are read directly (`FactoryPanelBlockEntity.panels`), no mixin.
- Chat 8: how `PneumaticNetwork` could move coupled flights together; item and package tubes must stay unchanged. ANSWERED: it does not; a train is one flight carrying its wagons in a component.

**Why:** the user wants deeper upgrades, complete automation and logistics; trolleys have no link yet to Create's Stock Links or Factory Gauges.

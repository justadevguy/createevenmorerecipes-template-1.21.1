---
name: travel-templates-plan
description: "Travel Templates plan, 2026-12-25: 21 templates in 3 chats for the families of Fast Travel, Supply Chain and Industrial Logistics that no table covers"
metadata:
  type: project
  chat_topic: TravelTemplates
---

Planned 2026-12-25. Tooling only: no new in-game content, no new recipes, no new gates.

## User decisions
- One update for all three gaps, one chat each. The full list of 21 was chosen over a trimmed 16 (without 6, 7, 13, 16, 20).
- For new content only: don't port existing blocks, screens or contracts.

## Features and chats (sequential, each merged via /finish before the next)
1. **Fast Travel (Sonnet medium, new tables) DONE 2026-12-25:** (1) rails table: speed, brake, station, dispenser and catcher rails per metal (`travel/StraightRailBlock`); (2) moving floors: walkway and escalator tiers (`FlowBlockEntity`); (3) `gear_table.py`: gliding; (4) `gear_table.py`: fuel-burning flight (`FlightTank`); (5) `gear_table.py`: skates and climbing boots; (6) launch cannons and pads (`CannonTier`, `LaunchArc`); (7) seat and ropeway carrier tiers (`SeatTier`, `CarrierTier`).
2. **Supply Chain (Sonnet medium, new framework) DONE 2026-12-25** (as built: `guide/systems/supply-chain.md`, "Shared screens, ledger and tables"; feature 11 was mostly there as `NetworkBlockEntity`): (8) shared control screen: rows, scrolling, search; (9) shared screen packets with distance and `SableCompat` checks; (10) shared `SavedData` ledger base; (11) base for blocks linked to the stock network (`NetworkBlockEntity`); (12) alarm and order boards, one table line each; (13) rule and priority editor rows for the shared screen; (14) contracts table that writes the contract datapack JSON.
3. **Industrial Logistics (Sonnet medium) DONE 2026-12-25** (as built: `guide/systems/industrial-logistics.md`, "Tables for new parts"; efficiency meter and status lights skipped; travel parts and boards have no sibling Ponder scene to join): (15) heavy packages table: containers, pallets, sealed crates; (16) packager variants; (17) roller and gravity conveyors, reusing template 2; (18) warehouse racks in `storage_table.py`; (19) factory meters: efficiency, shift timer, status lights; (20) Compressed and Supercompressed twins for logistics blocks (`IndTwins`); (21) `check_templates` warnings, Ponder scenes and `CLAUDE.md` list lines for all three chats' templates.

## Extras to fold in per chat
- Every chat, verify first: that the family repeats enough to be worth a template (read the classes and `tools/tables/` docstrings), and what `area_devices`, `links`, `gear`, `transport_sets`, `storage` and the `util/` handlers already cover. Build only the gap; say what was skipped and why.
- Every chat: prove each template with one temporary entry that is removed again, then `check_all.py` and `check_boot.py` (`--sable` where positions are involved); `check_client.py` for renderers and screens. Each template gets its format in the table docstring and one short line in `CLAUDE.md`.
- Order: chat 1 of `template-kits-plan.md` (device block entity base) goes before chats 2 and 3, since 12 and 19 build on it. It shares `tools/check_all.py`, `CLAUDE.md` and `guide/architecture.md` with this plan, so don't run the two at the same time.
- Chat 3 starts after chat 1, which builds template 2.
- Weakest, expected to save the least (not measured): 6, 7, 13, 16, 20.

## Why
These three updates hold families that no table or planned template writes: rails, rides and flight gear; network screens, boards and contracts; heavy packages, conveyors and meters. A template pays off only when more content of that kind is added.

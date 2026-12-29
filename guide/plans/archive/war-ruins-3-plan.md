---
name: war-ruins-3-plan
description: "War Ruins III, War Machines: salvage and build your own war machines, older machines wake up, a colossus boss; 23 features, 3 chats"
type: project
chat_topic: WarMachines
---

Approved 2026-12-29. Names can change. War Ruins I and II are built (`guide/systems/war-ruins.md`).

## User decisions
- Theme: war machines. The player salvages the war's machines and builds their own, while older machines wake up.
- Three chats, 23 features, content first. Existing worlds must not break.
- No new illager content here (a separate illager update covers it); the Iron Legion stays as it is.

## Features and chats
1. DONE 2026-12-29 Chat 1 (Sonnet medium, player arsenal, new framework, 8): (1) salvage parts dropped by war machines (the existing Sentry Turret and Siege Walker too); (2) Salvage Bench (`benches_table`), hand-worked, turns salvage into war parts; (3) Field Cannon, aimed and fired by hand; (4) Field Mortar for lobbing over walls; (5) shell types: blast, fire, flash, net; (6) Walker Companion that follows its owner and fights; (7) Scout Drone that marks enemies; (8) battlefield defences: sandbags, razor wire, tank traps, mines.
2. DONE 2026-12-29 Chat 2 (Sonnet medium, machines that wake up, 8): (9) Burrower that surfaces under its target; (10) Flame Strider; (11) Aegis Drone that shields other machines; (12) Repair Drone; (13) Mine Layer; (14) Walker Graveyard ruin; (15) Munitions Factory ruin, still running; (16) Crashed Airfield ruin.
3. DONE 2026-12-29 Chat 3 (Sonnet medium, big fight and rewards, 7): (17) the Colossus, a huge boss with weak points that break off; (18) factory assault event: defend a charge until it blows; (19) Exosuit armor set with a set bonus; (20) Arc weapons; (21) War Sentry upgrades: flame and arc heads; (22) trophies and war decor; (23) advancements, field manual and Ponder scenes.

- Chat 1 notes: sandbags already existed (decor set), the bench is `war_salvage_bench`; `arsenal/OwnedMachine` is the base for any
  other player-owned machine (`mobkit` cannot carry owned friendly entities).

## Build notes (VERIFY first)
- Order matters: chat 2's enemies must exist before its ruins, because spawners are saved into the world when a ruin generates.
- Use the tables: `enemies_table` (`mobkit/`), `structures_table` + `rooms.py`, `benches_table`, `gear_table`, `armor_sets_table`, `weapons_table`, `gen_decor`, `advancements_table`.
- Java and hand art are likely for: the cannon and mortar (aiming), the companion and drone (owned, friendly entities; VERIFY what `mobkit` can carry), new machine bodies and attacks, the Colossus, the assault event.
- Craftable war machines are Combustion gated (`tools/gates.json`). Salvage comes from fights only; nothing gives ore or metal and nothing turns back into metal.
- Player-owned cannons, drones and mines do not hurt players or pets by default. Nothing breaks blocks. No per-tick area scans; distance checks go through `SableCompat`; run with `-Pwith_sable=true`.
- New ruins appear only in unexplored chunks; no vanilla structure or block is replaced.

## Extras to fold in per chat
Lang, JEI pages, Ponder for placeable machines, the War Ruins guide, Sable check, `check_client --mobs/--structures` pictures.

## Why
The first two War Ruins updates gave enemies and places; this one lets the player fight back with machines of their own.

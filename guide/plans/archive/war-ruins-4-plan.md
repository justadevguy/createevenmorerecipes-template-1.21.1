---
name: war-ruins-4-plan
description: "War Ruins IV, War Underground: tunnelling gear you build, the Legion's sappers and diggers, buried bunkers and a digging-machine boss; 24 features, 3 chats"
type: project
chat_topic: WarUnderground
---

Approved 2026-12-30. Names can change. War Ruins I-III are built (`guide/systems/war-ruins.md`).

## User decisions
- Plan of the next version (III to IV). Theme: War Underground (chosen over air, territory and sea).
- Content first. Existing worlds must not break.

## Story
Losing on the surface, the Iron Legion went down. It tunnels under the old battlefields, breaks into caves and keeps
building, led from a buried command complex around one giant digging machine.

## Features and chats
1. DONE 2026-12-30 Chat 1 (Sonnet medium; the player's tunnel war kit, 8): (1) tunnel salvage from underground enemies, worked on the existing War Salvage Bench; (2) Seismic Listener, pings and points at enemies moving through rock nearby; (3) Miner's Helmet with a lamp that shows enemies in the dark, and a gas filter; (4) Pneumatic Pick, a weapon and tool that breaks shields and armour; (5) Breaching Charges, thrown or placed, that stun and collapse enemy machines without breaking blocks; (6) Gas Canisters and a flare for caves (two throwables); (7) Tunnel Sentry, a low ceiling- or floor-mounted turret; (8) Blast Door / barricade and support-beam decor set for holding a tunnel.
2. DONE 2026-12-30 Chat 2 (Sonnet medium; Legion sappers and diggers, 8): (9) Tunneler, digs up beside its target; (10) Gas Trooper, leaves a choking cloud; (11) Powder Sapper, lays timed charges behind the player; (12) Lurker, hides in the dark and pounces, revealed by light; (13) Drill Crawler, a small fast digging machine; (14) Foreman, a mid-boss that shores up and reinforces its squad; (15) Sapper Tunnels structure; (16) Collapsed Mine structure with rockfall traps.
3. DONE 2026-12-30 Chat 3 (Sonnet medium; the deep and the boss, 7 + polish): (17) Buried Bunker Complex, large, several wings; (18) Deep Foundry, where the digger is built, near lava; (19) campaign: tunnel maps pieced from finds give the map to the command complex; (20) Tunnel Assault: a charge planted in the deep that the player defends from waves; (21) the Borer, a huge digging-machine boss with a drill head and armour plates that break off; (22) Deepguard armour set (explosion and gas resistance bonus); (23) Borer Drill weapon from the boss; (24) trophies, decor, advancements, field manual pages and Ponder scenes.

## Gates and rules
- Craftable war gear is Combustion gated (`tools/gates.json`). Salvage comes from fights only; nothing gives ore or metal and nothing turns back into metal.
- Digging enemies, charges, gas and cave-ins never break or place player-visible blocks: they are movement, particles and damage.
- Player-owned turrets, charges and gas do not hurt players or pets by default.
- No per-tick area scans (the Listener pings on an interval over entities only); distance checks go through `SableCompat`; run with `-Pwith_sable=true`.
- Check every new id with `tools/reg_find.py`; inputs with `tools/check_recipe_conflicts.py`.

## Build notes (VERIFY before building)
- Order matters: chat 2's enemies exist before any structure, because spawners are saved when a structure generates.
- Already built, reuse and don't redo: Burrower (surfaces under its target, III), Sapper (I), Trench Bunker and Ruined Foundry (I), Rail Depot (II), Munitions Factory (III), dynamite (`pyro`), frontier headlamp, War Horn waves. New content must play differently from these.
- Use the templates, including the five built after War Ruins III (player-owned machines, own-model blocks, boss bodies, item ability actions, text-map layouts): read `guide/systems/` for their table names first. Also `enemies_table`, `structures_table` + `rooms.py`, `gear_table`, `armor_sets_table`, `weapons_table`, `triggers_table`, `area_devices`, `advancements_table`, `gen_decor`.
- Underground structures use `"where": "underground"` with `heights`; at most 48 per side, so a larger complex needs two structures or a jigsaw pool.
- Likely Java: the Seismic Listener, the dig-in movement for new enemies, the defend-the-charge waves (III's factory assault is the model; no wave table yet).
- Other update plans (Evoker's Court II, Trial Chambers III, Dread Trials II) edit the same tables: add entries at the end of each list, and on conflicts rerun the generators.

## Extras to fold in per chat
Lang, JEI info pages, Ponder for placeable machines, advancements, spawn eggs, boot test coverage, `check_client --mobs/--structures` pictures, `guide/systems/war-ruins.md`, Sable check.

## Why
Three updates fought on the surface; going down changes how fights play (dark, tight, ambushes) with the same salvage and campaign systems.

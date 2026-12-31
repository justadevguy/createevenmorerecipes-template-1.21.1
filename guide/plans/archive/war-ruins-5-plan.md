---
name: war-ruins-5-plan
description: "War Ruins V, War in the Air: anti-air you build, the Legion's flyers, airfields and an airship boss; 32 features, 4 chats"
type: project
chat_topic: WarInTheAir
---

Approved 2026-12-30. Names can change. War Ruins I-IV are built (`guide/systems/war-ruins.md`).

## User decisions
- Theme: War in the Air. Size: about 32 features in 4 chats.
- The player fights mostly from the ground (existing gliders and jetpacks help). No player-built war aircraft.
- Final fight: an airfield on the ground with a giant airship hovering overhead; break its engines. Nothing to board.
- Content first. Existing worlds must not break.

## Story
With its tunnels lost, the Iron Legion takes to the sky: scouts, bombers, dropped troops and a flagship airship that
moors over a hidden airfield.

## Features and chats
1. Chat 1 DONE 2026-12-31 (Sonnet medium; the player's anti-air kit, 8): (1) air salvage from flying enemies, worked on the War Salvage Bench; (2) Flak Turret (turret, long range, burst damage round the target) [`owned_table`]; (3) Flak Cannon, a lobbed or flat hand-loaded gun with flak and net rounds [`owned_table` gun + `items_table`]; (4) Harpoon Winch, drags a flyer to the ground [`gear_table` + new `ground` action in `acts.py`, Java]; (5) Searchlight, marks flyers in the dark so turrets hit harder [`area_devices`; VERIFY]; (6) Air Raid Siren, warns and names the direction of flyers [`sensors_table`; VERIFY that it can read entities, else Java]; (7) Barrage Balloon, a tethered block that slows and stops dives [`devices_table` or `triggers_table`; VERIFY]; (8) sandbag, camouflage-net and gun-pit decor set [`gen_decor`].
2. Chat 2 DONE 2026-12-31 (Sonnet medium; the Legion air force, 8): (9) Scout Kite, weak, calls reinforcements [`enemies_table` body + `fly`]; (10) Bomber, flies over and drops charges [body; strafing-run movement is Java]; (11) Gunship Drone, strafes with arrows [`drone` or body]; (12) Paratrooper, floats down and fights on foot [`enemies_table`; slow-fall on spawn VERIFY]; (13) Rocket Trooper, leaps in short jetpack hops [composed attack or one Java power]; (14) Balloon Spotter, marks the player so the others focus [body + `("on_hit", ...)`/buff]; (15) Air Marshal mid-boss, keeps a squad aloft [body, boss bar]; (16) Downed Zeppelin wreck structure [`PREFABS` or a text-map layout].
3. Chat 3 DONE 2026-12-31 (Sonnet medium; the airfields, 8): (17) `airfield` piece in `prefabs.py` (hangars, runway, control tower), used for Legion Airfields; (18) Flak Tower structure [`PREFABS` tower]; (19) Mooring Mast outpost [`PREFABS`]; (20) Air Raid event, defend a block against waves of flyers [`events_table`]; (21) Hold the Radio Mast event with champions and pacts [`events_table`]; (22) flight maps pieced from finds lead to the flagship's airfield [`items_table` + Field Maps, as IV's `command_map`]; (23) Flight Goggles and Aviator set (worn: see flyers, take less fall and blast damage) [`armor_sets_table`]; (24) flyer weapons: Sky Lance and Boarding Axe [`weapons_table`, `icons_table` shapes].
4. Chat 4 DONE 2026-12-31 (Sonnet medium; the flagship and the rewards, 8): (25) the Leviathan airfield, the boss site [`structures_table` + `rooms.py`]; (26) the Leviathan, a huge airship boss with breakable engines, gun gondolas and a bomb bay [`enemies_table` body + `fly`, parts]; (27) its phases: bombing runs, paratrooper drops, comes down low when engines break [composed attacks; the descent is Java]; (28) Leviathan Cannon, weapon from the boss; (29) Skyguard Turret upgrade built from boss drops [`owned_table`]; (30) escort drone companion for the player [`owned_table` hover]; (31) trophies, air-force banners and hangar decor [`gen_decor`]; (32) advancements, field manual pages, Ponder scenes.

## Gates and rules
- Craftable war gear is Combustion gated (`tools/gates.json`). Salvage comes from fights only; nothing gives ore or metal and nothing turns back into metal.
- Bombs, flak and nets never break or place player-visible blocks: damage, particles and movement only.
- Player turrets and gas do not hurt players or pets by default.
- No per-tick area scans (sensors and the siren ping on an interval over entities); distance checks go through `SableCompat`; run with `-Pwith_sable=true`.
- Check every new id with `tools/reg_find.py`; inputs with `tools/check_recipe_conflicts.py`.

## Build notes (VERIFY before building)
- Already built, reuse and don't redo: Grappling Hook (the winch drags enemies, it does not pull the player), Parachute, gliders and jetpacks, `war_machines` drones, War Horn waves, III/IV war bosses.
- Order: chat 2's enemies before any structure that spawns them.
- Likely Java: the `ground` action, strafing and bombing movement, the boss descent. Everything else is a table line.
- Flyers need a height cap and must not spawn inside roofs; check turrets and melee can reach them.
- Start from `guide/systems/action-templates.md` "Start here" (`events_table`, `PREFABS`, art and shapes).
- Other follow-up plans edit the same tables: add entries at the end of each list, and on conflicts rerun the generators.

## Extras to fold in per chat
Lang, JEI info pages, Ponder for placeable machines, advancements, spawn eggs, boot test coverage,
`check_client --mobs/--structures` pictures, `guide/systems/war-ruins.md`, Sable check.

## Why
Four updates fought on the ground and under it; flyers change which weapons matter, with the same salvage, boss-body,
event and structure templates.

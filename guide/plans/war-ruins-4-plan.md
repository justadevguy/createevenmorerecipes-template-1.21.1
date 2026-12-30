---
name: war-ruins-4-plan
description: "War Ruins IV, War in the Air: air defence you build, the Legion's air corps, sky fortresses and a flying flagship; 24 features, 3 chats"
type: project
chat_topic: WarInTheAir
---

Drafted 2026-12-30; theme not yet confirmed. Names can change. War Ruins I-III are built (`guide/systems/war-ruins.md`).

## User decisions
- Plan of the next version (III to IV). Theme to confirm: War in the Air (recommended).
- Content first. Existing worlds must not break.

## Story
The Iron Legion kept an air corps in reserve. With the war machines beaten on the ground, its airships come out: they raid,
drop troops and retreat to fortresses in the sky, led by one flagship.

## Features and chats
1. Chat 1 (Sonnet medium; air defence you build, 8): (1) aero parts, salvage from flying enemies (plus Scout and Aegis drones), worked on the existing War Salvage Bench; (2) Flak Gun, aimed and fired by hand, shells burst in the air; (3) Auto Flak, a turret fed ammo that only targets flyers; (4) Harpoon Cannon that drags a flyer to the ground; (5) Searchlight that marks and reveals flyers at night; (6) Barrage Net, an area device that stops dives and bombs over a base; (7) airburst and flare TaCZ special rounds; (8) Air Raid Siren that calls a player-chosen air assault on a base, three difficulties (as the War Horns).
2. Chat 2 (Sonnet medium; the Legion air corps and ground sites, 8): (9) Kite Trooper that glides in and lands fighting; (10) Bomber Drone that bombs a marked ring; (11) Stinger, a fast diving attacker; (12) Paratrooper drop, troops arriving by parachute in raids and sieges; (13) Signal Officer whose flare calls a drop until they die; (14) Gunship, a mid-boss with side guns; (15) Legion Airship Hangar structure; (16) Signal Tower structure with flak emplacements.
3. Chat 3 (Sonnet medium; sky fortresses and the flagship, 8): (17) Sky Platform, a small floating structure; (18) Sky Fortress, a large floating structure with decks; (19) Updraft Beacon, the way up and back down (a lift of air, besides glider and jetpack); (20) campaign: flight charts from the ground sites make a map to the flagship; (21) the Flagship boss, engines and gun pods that break off, weak core; (22) Aviator armour set (no fall damage from the set bonus, air-combat bonus); (23) Sky Lance weapon that hits flyers harder; (24) decor, trophies, advancements, field manual pages and Ponder scenes.

## Gates and rules
- Craftable war machines and flyer gear are Combustion gated (`tools/gates.json`). Salvage comes from fights only; nothing gives ore or metal and nothing turns back into metal.
- No block damage from bombs, shells or the flagship. Player-owned guns and nets do not hurt players or pets by default.
- Air raids start only when the player uses the siren; nothing raids on its own.
- No per-tick area scans; distance and line-of-sight checks go through `SableCompat`; run with `-Pwith_sable=true`.
- Check every new id with `tools/reg_find.py`; inputs with `tools/check_recipe_conflicts.py`.

## Build notes (VERIFY before building)
- Order matters: chat 2's enemies exist before any structure, because spawners are saved when a structure generates.
- Sky placement: `gen_structures.py` has surface, buried, sea, underground and nether. A floating structure needs a `sky` case (fixed height range, no terrain adaptation, like the nether branch); VERIFY spawners, vaults and field maps work there.
- Flying enemies: `MobBases.Drones` is the only flying base in `enemies_table`; VERIFY what it carries before adding the Kite Trooper, Stinger and Gunship.
- Already built, reuse and don't redo: parachute (`oilworks`), jetpacks and gliders (`travel/flight`), grapnel launcher, War Sentry and War Horns (`war_horn` waves), Scout/Aegis drones and the Colossus (War Ruins III), Crashed Airfield and Crashed Dreadnought structures.
- Use the templates, including the five built after War Ruins III (player-owned machines, own-model blocks, boss bodies, item ability actions, text-map layouts): read `guide/systems/` for their table names before building. Also `enemies_table`, `structures_table` + `rooms.py`, `gear_table`, `armor_sets_table`, `weapons_table`, `special_ammo`, `area_devices`, `advancements_table`, `gen_decor`.
- Likely Java: the air-raid drops, the Harpoon pull, the sky placement. Paratrooper and siege waves are Java lists (no wave table yet).
- Other update plans (Evoker's Court II, Trial Chambers III, Dread Trials II) edit the same tables: add entries at the end of each list, and on conflicts rerun the generators.

## Extras to fold in per chat
Lang, JEI info pages, Ponder for placeable machines, advancements, spawn eggs, boot test coverage, `check_client --mobs/--structures` pictures, `guide/systems/war-ruins.md`, Sable check.

## Why
Three updates fought on the ground; the sky is new, reuses the salvage and siege systems, and gives the glider, jetpack and parachute something to fight with.

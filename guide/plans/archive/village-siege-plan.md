---
name: village-siege-plan
description: "Illager update II, Village Siege: illager war camps besiege villages; you raid the camps, fortify, hire defenders and break the Warlord, 32 features in 4 chats"
type: project
chat_topic: VillageSiege
---

Drafted 2026-12-30. Names can change. Builds on `guide/systems/evokers-court.md`, `action-templates.md`, `war-ruins.md`, `bad-omen.md`.

## User decisions
- Theme: village siege. Illagers build war camps and besiege villages; the player fortifies and defends them with new gear and guards.
- 32 features in 4 chats. Content is the main focus. Existing worlds must not break; vanilla raids stay as they are.
- Planner's default (change if asked): sieges are opt-in. One starts only when the player sounds a captured war horn or takes a
  camp's war banner into a village, never on its own, and no mob or engine breaks player or village blocks.

## Story
With the Arch-Evoker dead, the pillager captains have their own war. A Warlord gathers them in camps around villages. Raid the
camps, take their horns, hold the village through the siege, then march on the Warlord.

## Features and chats
1. Chat 1 (Sonnet medium; the siege and the warband, 8) DONE 2026-12-30: (1) siege event with a wave table (`tools/tables/sieges_table.py` + generator: waves, rewards, boss bar; one active siege per village, saved in a `Ledger`); (2) War Horn, starts a siege; (3) Warband Skirmisher, throws javelins along a warned line; (4) Shield Bearer, covers allies; (5) Battering Brute, a warned charge that scatters defenders; (6) War Drummer, buffs the line; (7) Houndmaster with war hounds; (8) Alarm Bell, shows which side the next wave comes from.
2. Chat 2 (Sonnet medium; the war camps, 8) DONE 2026-12-30: (9) Forward Camp, a surface structure; (10) Supply Depot, a camp with a vault; (11) Siege Yard, where engines are built; (12) Prisoner Cages, free villagers who then trade with a discount; (13) War Table, gives a map to the next camp; (14) war banners, taken from a camp to call its siege; (15) Camp Captain, mini boss that drops the War Horn; (16) camp loot and finds in vanilla outpost chests.
3. Chat 3 (Sonnet medium; holding the village, 8) DONE 2026-12-30: (17) Village Guard, a hired defender that holds a post; (18) Watch Ballista, a player-owned defence weapon; (19) Caltrop Strip, slows and cuts attackers; (20) Tar Spout, a shaft-driven area device; (21) Field Kitchen, heals villagers and guards nearby; (22) palisade, barricade and gate decor set; (23) Pavise Shield and Rally Horn; (24) Town Watch armour set.
4. Chat 4 (Sonnet medium; the Warlord, 8) DONE 2026-12-30: (25) Siege Ram engine, a new body with its own health; (26) Field Catapult, lobs warned shots; (27) Great Siege, the hardest wave list with engines; (28) Warlord's Stronghold, finale structure; (29) the Warlord, three-phase boss on a war beast; (30) Warlord's weapon and a TaCZ round or attachment; (31) village thanks: chest, trades, banner of protection; (32) trophies, final advancements and guide pass.

## Gates and rules
- Rewards are loot only: no ore, no metal, nothing that skips the Thermal, Fire, Combustion, Blazesteel or Cryosteel gates.
- Crafted gear and devices need a Fire or Combustion Mechanism or an already gated input; check inputs with `tools/check_recipe_conflicts.py`.
- Bosses come from horns, banners or levers, never from a trial spawner that Dread can multiply.
- No new source of Totems of Undying; siege mobs drop nothing that makes a siege a farm.
- Check every new id with `tools/reg_find.py`.

## Build notes (VERIFY before building)
- Siege event: copy the shape of `court/CourtRaids.java` (roster by wave, `Ledger` state, village chest). It is its own event, not a vanilla `Raid`: VERIFY how to find a village's bounds and how mobs path to it. Survive server restarts and unloaded chunks; Sable distance checks go through `SableCompat`.
- Performance: check siege state every 20 ticks or more, no per-tick area scans, cap live siege mobs.
- Templates: enemies (attacks, phases), triggers, rooms, gear, weapons, armor_sets, area_devices, attachments, special_ammo or gun_mods, treasure, decor, advancements, `acts.py`, `tools/probe.py`.
- The five templates built 2026-12-30 (text-map structure layouts, item ability actions, own-model blocks with behaviour, boss bodies, player-owned machines): find their names in `guide/README.md` after merging `main`; use them for features 9-11, 18, 23, 25, 26, 28 and 29.
- Village Guard AI and the siege event are Java; keep the guard on the `mobkit` table where it can be.
- War Ruins IV owns war machines: keep the illager engines wooden and separate, and do not edit War Ruins ids.
- Add table entries at the end of each list (War Ruins IV, Dread Trials II and Trial Chambers III share the tables); on conflicts rerun the generators.

## Chat 1 facts
- Horns are lines of `sieges_table.py`; chat 2's Camp Captain drops `warband_horn` (it is also craftable now), chat 4's Great Siege is a new line.
- Siege besiegers carry the tag `cemr_village_siege`; guards and defences of chat 3 can look for it.
- Sieges on Sable sub-levels are not handled.

## Chat 2 facts
- War camps are `group` "warcamp" structures with `tree` "village_siege"; their mobs are loadouts `warcamp_*`.
- The War Banner (`warband_war_banner`) is a siege line; chat 4's Great Siege is another.

## Chat 3 facts
- Defences and guards are table lines ("Village Siege chat 3"); the only new Java is the `guard` kind in `ownedkit/KitMachine`. Gate shape added to `gen_decor.py`.
- `#town_watch` (guards, ballistas, golems) and `#town_folk` (those, players, villagers) are entity tags; chat 4 can use them.

## Extras to fold in per chat
Lang, JEI info pages, advancements, spawn eggs, boot test coverage, pictures of new mobs and structures, `guide/systems/village-siege.md`, Sable check.

## Why
Illagers already have raids and the Court; a siege gives villages something to defend and gives defences a reason to exist.

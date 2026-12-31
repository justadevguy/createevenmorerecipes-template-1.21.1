---
name: dread-trials-3-plan
description: "Dread Trials III: Dread incursions, a way into the Sanctum, an arsenal, and the Hollow King's citadel, 32 features in 4 chats"
type: project
chat_topic: DreadTrials
---

Agreed 2026-12-30. Names can change. Builds on `guide/systems/purple-trials.md` and `guide/systems/action-templates.md`.
The table each feature is built with is in brackets.

## User decisions
- Theme: the Dread spills into the world (incursions), then the Hollow King's citadel is the finale. No new dimension.
- Way into the Sanctum: a surface gatehouse with a waygate to the nearest Sanctum, existing ones included.
- 32 features in 4 chats.
- Base incursions start only from a crafted Dread Beacon; no random raids.
- Dread stays ungated by any machine; rewards are loot only.

## Features and chats
1. **DONE 2026-12-31** Chat 1 (Sonnet medium, the incursion, 8): (1) Dread Gatehouse with the waygate (`PREFABS`; Java for the gate); (2) Rift Tears, surface fights you hold out in (`events_table`); (3) Dread Beacon, crafted and defended at your base (`events_table`); (4) incursion camps and towers (`PREFABS`); (5) Sapper, Howler, Priest and Hound (`enemies_table`, composed attacks); (6) three incursion champions with phases (`enemies_table`); (7) snares, pyres and ward braziers (`triggers_table`); (8) incursion salvage (`treasure_table`).
2. **DONE 2026-12-31** Chat 2 (Sonnet medium, the arsenal, 8): (9) Dread turrets and a posted guard (`owned_table`); (10) Dread mines and wire (`triggers_table`); (11) glaive, flail and throwing knives (`weapons_table`, `icons_table`); (12) Death Charm, Banishing Horn and Shadow Cloak (`gear_table`, `use`/`death` hooks); (13) a second Dread armor set (`armor_sets_table`); (14) new sigils (`tools/dread/sigils.py`); (15) banishing bombs and wards to throw (`gear_table`); (16) Dread attachments and gun skins (`gun_mods`, `skins.py`).
3. **DONE 2026-12-31** Chat 3 (Sonnet medium, the home front, 8): (17) Freight Office bounties and voucher offers (`contracts`); (18) warding herb crop (`crops_table`); (19) warding foods with eat hooks (`foods_table`); (20) Dread Hound companion (`owned_table`); (21) Dread rooms in vanilla trial chambers (`TRIAL_ROOMS`); (22) Dread siege horn waves for villages (`sieges_table`); (23) charts to the gatehouse and camps (existing chart item; the Bastion's moves to chat 4 with the Bastion); (24) Dread upgrades and fittings (`upgrades`, `fittings_table`).
4. **DONE 2026-12-31** Chat 4 (Sonnet medium, the Hollow King, 8): (25) Dread Bastion, a surface citadel (`b.draw` text maps, `PREFABS`); (26) its trap and puzzle rooms (`rooms.py`, `triggers_table`); (27) two mid-bosses with their own bodies (`enemies_table` `"base": "body"`); (28) the Hollow King, weak points and phases (same); (29) new pacts for the citadel (`events_table`); (30) endless Bastion siege, milestones paid once per player (`events_table`); (31) a third Dread decor set (`gen_decor`); (32) Codex volume II, the Bastion chart, advancements, JEI and guide pass.

## Gates and rules
- No recipe or repeatable fight yields more Dreadite, sigils or relics than loot already does. The beacon and horn are repeatable, so their rewards hold none of them.
- Warding herb and foods give no metal and are not a route to Dreadite.
- Hollow King and mid-bosses come from keys or items, never from a spawner Dread can multiply.
- New structure ids only. Waygate, braziers and guards: no per-tick area scans; distance checks go through `SableCompat`.

## Built in chat 1
- `PREFABS` got pieces `gatehouse` and `crater` and a `"traps"` key; advancements got `{"code": True}`.
- Waygate verified in a generated world. Braziers are placed by hand or crafted, not by the structures.

## Build notes (VERIFY before building)
- Waygate is the one planned Java: find the nearest Sanctum as `DreadChartItem` does, place the player in a safe spot (check cost and chunk loading), and put a return gate there, because existing Sanctums have none.
- Event goals are beat, hold, defend and endless only; do not add escort or protect goals.
- Whether `sieges_table` can use Dread mobs and a village check unchanged.
- Other follow-up plans (War Ruins V and others) edit the same tables: add entries at the end of each list and rerun generators on conflicts.

## Extras to fold in per chat
Lang, JEI info pages, advancements, spawn eggs, Ponder for any new machine, boot test coverage, pictures of new mobs and
structures, `guide/systems/purple-trials.md` (split into parts if it grows too large).

## Why
Dread Trials II stays in trial spaces and deep structures. This brings the Dread to the surface and to the player's base, gives the
Sanctum a way in, and ends the line with one boss.

---
name: trial-chambers-plan
description: "Trial Chambers expansion: new rooms, subrooms, mobs, a boss wing and loot inside vanilla chambers"
type: project
chat_topic: TrialRooms
---

Drafted 2026-12-28. Names can change.

## User decisions
- An expansion on vanilla Trial Chambers with new rooms or subrooms. Content is the main focus.
- Existing worlds must not break.

- Create-flavoured copper and tuff theme.
- A rare boss wing with its own boss and key.
- 24 features in 3 chats. Build the whole update: each chat starts once the one before it is merged.
- Building starts after the token-saving templates are merged, so use any new template that fits.

## Features and chats
1. Chat 1 (Sonnet medium, rooms, 8): (1) adding our pieces to the vanilla jigsaw pools, plus a test command or boot test that places each piece; (2) Copper Gearworks chamber (trap presses, catwalks); (3) Flooded Cistern chamber (bridges, drowned and bogged waves); (4) Wind Shaft chamber (vertical breeze fight, updraft fans); (5) Gauntlet Arena chamber (pull a lever, fight waves, one reward per player); (6) hidden treasury subroom behind cracked bricks; (7) trapped crossing and parkour hallway subrooms; (8) copper bulb puzzle vault subroom. **DONE 2026-12-28** (guide `systems/trial-rooms.md`; all pieces use pool `hallway` through `TRIAL_ROOMS`).
2. Chat 2 DONE 2026-12-28 (Sonnet medium, inhabitants and rewards, 8): (9) three new mobs (copper sentry, rust crawler, gale shade); (10) Overseer's Wing, a rare boss room; (11) the Overseer boss and a key pieced together from fragments found in the new rooms; (12) trial gear (a gale hammer, a grapple or wind boots, a copper shield); (13) consumables; (14) trophies for plinths; (15) a copper and tuff decor set; (16) advancements and JEI info pages.
3. Chat 3 DONE 2026-12-28 (Sonnet medium, more places and rewards, 8): (17) Archive chamber; (18) Menagerie chamber (spider and silverfish nests); (19) Forge chamber; (20) a new atrium variant; (21) a second set of hallway subrooms; (22) a locator chart to the Overseer's Wing or a chamber; (23) two TaCZ attachments in vault loot; (24) advancements, JEI pages and guide polish for the new content.

## How it fits the Dread trials
- New rooms use normal trial spawners and vaults with normal and ominous configs, so Dread Omen and Dread Keys work in them with no extra code (`DreadSwap` reads block entities near the player).
- The boss must not come from a trial spawner Dread can swap: `DreadWaves.harden` raises the mob total, which would make several bosses.

## Build notes (VERIFY first in chat 1)
- Add pool elements at server start (additive, no override of vanilla JSON, so other mods' changes survive). Check the access needed on `StructureTemplatePool` and whether `lower hallway`, `chamber` and `intersection` pools accept the new connector names. Read the vanilla template NBT for jigsaw names and sizes.
- Only chambers generated after the update get the new pieces. Keep weights modest so vanilla rooms still dominate.
- Stay within the jigsaw's size and distance limits; test that new pieces really appear.
- `tools/tables/structures_table.py`'s Builder has no jigsaw blocks. Put the pieces in their own generator (`tools/trials/`): War Ruins II is planned in parallel and will likely edit the structures table and mob registration.
- Rewards are loot only: no ore, no metal, nothing that skips a gate.
- Trap and arena logic: reuse the ruin traps (`area_devices_table.py`) and War Drum arena code. No per-tick area scans; player distance checks use `SableCompat`.

## Extras to fold in per chat
Sable check, lang, guide page `guide/systems/trial-rooms.md` (chat 1).

## Why
Vanilla chambers repeat quickly; new rooms give a reason to explore fresh ones at normal, ominous and Dread difficulty.

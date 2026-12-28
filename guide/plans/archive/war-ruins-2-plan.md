---
name: war-ruins-2-plan
description: "War Ruins II: Iron Legion enemies and two bosses, six battlefields with a campaign, base sieges and rewards, 3 chats"
type: project
chat_topic: WarRuinsTwo
---

Approved 2026-12-28. Theme: the Iron Legion never surrendered. Names can change. Builds on `guide/systems/war-ruins.md`.

## User decisions
- All 23 features in 3 chats; content is the main focus.
- Combat focused, trial spawners featured, existing worlds must not break (War Ruins rules still hold).
- Base sieges are in: the player calls them, and they damage no blocks.

## Features and chats
1. DONE 2026-12-28 Chat 1 (Sonnet medium, enemies and bosses on the existing enemy base, 8): (1) Grenadier, lobs shells onto a marked spot; (2) Marksman, a visible aiming beam before a heavy shot, weak up close; (3) Hookman, grapples players out of cover; (4) War Hound, fast pack animal; (5) Standard Bearer, buffs the squad until killed; (6) Sentry Turret, stationary, deadly in front and weak behind; (7) Siege Walker boss, a walking war machine with an exposed core; (8) the Warlord boss, three phases.
2. DONE 2026-12-28 Chat 2 (Sonnet medium, battlefields, 8): (9) Crashed Dreadnought airship; (10) Drowned Dock with a wrecked gunboat; (11) Mountain Artillery Fort that shells the approach; (12) underground Rail Depot with an armoured train; (13) Nether Siege Camp; (14) Warlord's Stronghold, the finale; (15) campaign: intel collected from ruins makes the map to the Stronghold; (16) objectives: break alarm bells to stop reinforcements, blow up ammo dumps.
3. DONE 2026-12-28 Chat 3 (Sonnet medium, sieges and rewards, 7): (17) War Horn that calls an assault on your own base; (18) three siege difficulties with better loot; (19) deployable player sentry fed TaCZ ammo; (20) War Banner that buffs allies; (21) Grapnel launcher; (22) a second armor set and the Warlord's weapon; (23) new decor, trophies and war journals.

## Build notes (VERIFY first)
- Order matters: spawners are saved into the world when a structure generates, so chat 1's enemies come first.
- Existing worlds: only new structure sets; never edit War Ruins I structures' ids or vanilla structures.
- `structures_table.py` knows surface, buried and underground, at most 48 per side. Check sea, mountain and Nether placement, and whether the Dreadnought or Stronghold need more than one piece.
- Artillery, grapples, beams and turrets: no per-tick area scans; distance and line-of-sight checks go through `SableCompat`; run with `-Pwith_sable=true`.
- Sieges: mobs and state must survive save and reload, end cleanly (Peaceful, player leaves), and break no blocks (the War Drum is the closest example).
- The deployable sentry and Grapnel are crafted: gate them with a Fire or Combustion Mechanism. Rewards give no ore or metal and skip no gate; spawners repeat.
- A Trial Chambers expansion plan may share the structure, lang, advancement and loot generators: do not build the two plans at the same time.

## Extras to fold in per chat
Lang, `guide/systems/war-ruins.md`, advancements, JEI info pages, boot test coverage, Sable check.

## Why
War Ruins I gave places to raid; this gives a reason to chain them, new fights and fights at home.

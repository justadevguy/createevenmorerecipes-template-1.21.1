---
name: war-ruins-plan
description: "War ruins: custom enemies, five combat structures with trial spawners, rewards and a gear set, 3 chats"
type: project
chat_topic: WarRuins
---

Approved 2026-12-28. Names can change.

## User decisions
- Combat structures with trial spawners; existing worlds must not break.
- Enemies mix illagers and trial mobs (bogged, breeze and the like), plus new custom enemies with themed gear.
- Rewards: TaCZ ammo and attachments, consumables, trophies, decor, and a new gear set.
- Five structures over two chats, and one more chat for the new enemies.

## Features and chats
1. DONE 2026-12-28. Chat 1 (Sonnet medium, enemies, new framework, 7): (1) enemy base: entity registration, renderers on vanilla-shaped models with own textures, spawn eggs, loot, lang; (2) Sapper, a pillager that throws short-fused charges; (3) Bulwark, a vindicator with a large shield that must be flanked; (4) Mire Stalker, a bogged that shoots gas arrows; (5) Squall Trooper, an armoured breeze whose gusts drag players in; (6) Field Artificer, an illager that heals and buffs others; (7) Iron Marshal, a champion with a boss bar.
2. DONE 2026-12-28. Chat 2 (Sonnet medium, structures, new framework, 8): (8) structure template `tools/tables/structures_table.py` + generator (layout, loot, spawner config, worldgen, a boot test that places each one); (9) spawner loadouts, normal and ominous, mixing vanilla illagers, trial mobs and chat 1's enemies; (10) Watchtower Camp (surface, easy); (11) Trench Bunker (half buried, ranged); (12) Ruined Foundry (underground, hazards); (13) War Chest vaults with their own loot; (14) field maps that lead to a ruin; (15) advancements.
3. DONE 2026-12-28. Chat 3 (Sonnet medium, big fights and rewards, 8): (16) Proving Grounds wave arena; (17) Siege Citadel (large, several wings, Iron Marshal at the end); (18) live traps in rooms (none harvestable to skip a gate); (19) ruin decor blocks (`gen_decor`); (20) a trophy per ruin; (21) TaCZ ammo and attachment supply caches; (22) combat consumables; (23) Warforged gear: armor with a set bonus and a weapon, from ruin drops (`armor_sets`, `gear`).

## Build notes (VERIFY first)
- Order matters: enemies come first because a ruin's spawners are saved into the world when it generates, so ruins generated before the enemies exist would never get them.
- Existing worlds: only add new structure sets; ruins appear in unexplored chunks. No replacing or editing vanilla structures or blocks.
- 1.21.1 trial spawner `normal_config` / `ominous_config` and vault `config` formats in block entity data.
- Custom enemies extend the vanilla mob classes where possible; check which animations and projectiles carry over. No per-tick area scans; player distance checks go through `SableCompat`; run with `-Pwith_sable=true`.
- Enemies carry no TaCZ guns. Enemies spawn only from the ruins' spawners (and eggs), not naturally.
- Rewards never skip a gate and give no ore or metal; spawners repeat.
- Structure spacing so ruins do not crowd vanilla trial chambers.
- Separate from the Dread Sanctum (purple trials plan). Shared lang, advancement and loot generators, so do not build the two plans at the same time.

## Extras to fold in per chat
Lang, guide page `guide/systems/war-ruins.md` (chat 1), Ponder or JEI info pages for the items, Sable check.

## Why
More places and enemies to fight, using only new chunks, with a table so later ruins are one entry each.

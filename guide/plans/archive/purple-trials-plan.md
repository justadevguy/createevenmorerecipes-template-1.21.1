---
name: purple-trials-plan
description: "Dread (purple) trials: a third trial spawner and vault difficulty, a new structure, rewards"
type: project
chat_topic: PurpleTrials
---

Agreed 2026-12-28. "Dread" is the purple difficulty.

## User decisions
- A crafted bottle gives a purple omen; a trial spawner turns purple when its holder walks up.
- Found in vanilla trial chambers and in a new purple structure. No craftable base spawner.
- Harder: more and tougher mobs with better gear, random modifiers, a mini-boss. Mobs carry no TaCZ guns.
- Purple vault with its own key: new material with tools and armor, trophies, Create machine upgrades/parts, TaCZ guns, ammo, attachments.
- No machine gate: anyone who can beat an ominous trial can start (recipe uses ominous trial rewards only).
- Multiplayer; each player opens a purple vault once.

## Assumptions
- A chamber's ominous vault turns purple while a player holding a purple key is near, then turns back (own looted-players list).
- A purple spawner turns back into the vanilla one after its cooldown.

## Features and chats
1. Chat 1 DONE 2026-12-28 (Sonnet medium, core fight, 8): (1) Bottle of Dread + Dread Omen effect; (2) Dread Spawner: swaps in for a vanilla spawner, purple textures and particles; (3) bigger waves with better-geared mobs; (4) random modifiers (shielded, explosive, swift, vampiric, splitting); (5) mini-boss with boss bar; (6) Dread Key + Dread Vault; (7) purple hazards dropped during the fight; (8) advancements and JEI info pages.
2. Chat 2 DONE 2026-12-28 (Sonnet medium, structure and Create rewards, 7): (9) Dread Sanctum worldgen structure; (10) its decor block set; (11) a locator item; (12) final guardian boss in the Sanctum; (13) machine upgrades and wearing parts from the vault; (14) trophies and display plinths; (15) Ponder scenes.
3. Chat 3 DONE 2026-12-28 (Sonnet medium, gear and TaCZ, 7): (16) Dreadite material and building blocks; (17) Dreadite tools; (18) Dreadite armor with set bonus; (19) two TaCZ guns; (20) special ammo; (21) attachments; (22) Dread Ward, a consumable that cancels one modifier.

## Build notes (VERIFY first in chat 1)
- Vanilla ominous is a boolean (`TrialSpawner.isOminous`, `VaultBlock.OMINOUS`) with `normal_config` / `ominous_config`. Do not add a third state: swap the block for our subclass that reuses vanilla `TrialSpawner` logic, storing the original block entity data. Check `BlockEntityTypeAddBlocksEvent`, the omen check in `TrialSpawnerState`, and the client textures/particles. Mixins only if this fails.
- Vault key and loot table are already block entity data (`VaultConfig`).
- Player distance checks go through `SableCompat`. No big-area scans: react from the spawner's own player detector.
- Rewards are loot only: no ore, and no recipe may multiply Dreadite (no infinite metal; spawners repeat).
- Templates: `treasure`, `armor_sets`, `gear`, `metals`, `upgrades`, `fittings`, `storage`, `advancements`, `gen_decor`.
- Custom work: spawner/vault logic, mob modifiers, bosses, worldgen structure, TaCZ gun data (check `guide/systems/tacz.md` for reusing gun models).

## Built in chat 1
`dread/` (see `guide/systems/purple-trials.md`): no mixins; Dread blocks are vanilla subclasses on the vanilla block entity types. Chat 2 structures can place `dread_trial_spawner` and `dread_vault` directly (no original data, so they stay purple); add rewards to `loot_table/dread/vault` in `tools/dread/gen_dread.py`.

## Built in chat 2
`tools/dread/gen_sanctum.py` (Sanctum template and worldgen), `DreadGuardian`, `DreadChartItem`; vault parts and upgrades are table
lines without `craft` (loot only); trophies are `items_table.py` lines tagged `dread_trophies`. Chat 3 adds its gear to the vault
table in `gen_dread.py`.

## Built in chat 3
Dreadite (`metals_table.py`, `armor_sets_table.py`), tools and Dread Ward in `dread/`, `tools/dread/gen_dread_guns.py` (2 guns,
2 rounds, 3 attachments). Deviation: each gun takes only its own Dread round (any-gun ammo is the TaCZ expansion plan).

## Extras to fold in per chat
Sable check, lang, guide page `guide/systems/purple-trials.md` (chat 1), smoke test with `-Pwith_sable=true` for any mixin.

## Why
Trial chambers end at ominous; this adds a harder tier that feeds back into gear, Create and TaCZ.

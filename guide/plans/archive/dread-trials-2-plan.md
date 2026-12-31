---
name: dread-trials-2-plan
description: "Dread Trials II: Dread Pacts, Omen levels, the Dread Spire and Sovereign, sigils, relics, a sentry, 31 features in 4 chats"
type: project
chat_topic: DreadTrials
---

Agreed 2026-12-30. Names can change. Builds on `guide/systems/purple-trials.md` (`dread/`, `tools/dread/`) and
`guide/systems/action-templates.md`. Feature numbers are the brainstorm's, so they are not in order below.

## User decisions
- All 31 brainstormed features, in 4 chats.
- Dread stays ungated by any machine (as in Dread Trials I); rewards are loot only, so nothing makes Dreadite renewable.

## Features and chats
1. Chat 1 DONE (Sonnet medium, the harder fight and sigils, 8): (1) Dread Pacts: take curses at an altar before a trial for better vault loot; (2) Dread Omen II and III: harder waves, two modifiers on normal mobs, better rolls; (3) five new modifiers: frost, blinking, summoner, thorned, chaining; (4) champion types with their own attacks (e.g. Reaver, Hexer, Gaoler); (5) mid-wave events: darkness, spikes, closing walls; (6) Dread elite mobs with their own paint; (17) sigils socketed into Dreadite gear; (25) Sigil Anvil, a kinetic machine that fits and removes sigils.
2. Chat 2 DONE 2026-12-30 (Sonnet medium, the Spire and its boss, 8): (7) Dread Spire, a tower climbed floor by floor; (8) its trap, puzzle and arena floors; (10) an entrance and new wing for the Dread Sanctum; (11) surface shrines that lead to the Spire; (14) Chain Warden mid-boss; (13) Dread Sovereign, three phases, at the top of the Spire; (9) endless Dread Gauntlet arena with a score; (26) Dread Monitor showing wave, pacts and score, as a Display Link source.
3. Chat 3 DONE 2026-12-30 (Sonnet medium, deeper places and power, 8): (12) Dread Rift, an underground chasm with hazards; (15) Ascended Guardian rematch; (16) Dread versions of bosses from other updates, called by the player; (18) relics with abilities: blink, ward, summon souls; (19) Dread scythe, shield and thrown blade; (22) allied Dread Sentry turret; (23) soul wisp companion; (24) Dreadite wings.
4. Chat 4 DONE 2026-12-30 (Sonnet medium, TaCZ, base and finish, 7): (20) a third Dread TaCZ gun and its round; (21) champion-dropped attachments; (31) Dread rounds for every TaCZ caliber; (27) stronger wards in several kinds; (28) more trophies and a second decor set; (30) Dread bounties at the Freight Office; (29) Dread Codex, final advancements, JEI, Ponder and guide pass.

## Gates and rules
- No ore, no new metal, no recipe that multiplies Dreadite, sigils, relics or other loot-only rewards. Removing a sigil gives back that one sigil.
- Gauntlet and pacts repeat forever: pay each milestone or bonus once per player (as the vaults do), so they cannot be farmed.
- Ward and sentry recipes use loot-only inputs or an already gated part; run `check_recipe_conflicts.py`.
- Bosses come from keys, levers or items, never from a trial spawner that Dread can multiply.
- Pact, wisp, sentry, trap and aura checks: no per-tick area scans; distance checks go through `SableCompat`.
- Existing worlds: new structure sets only, never change existing structure ids. The Sanctum wing only reaches newly generated Sanctums.

## Build notes (VERIFY before building)
- Omen levels: whether `Dread.OMEN` amplifiers can drive `DreadWaves` / `DreadMobs`, and how a stronger bottle is made without an item-data recipe (the recipe table cannot set item data).
- Where pacts and Gauntlet scores are saved (player attachment or `util/data/Ledger`).
- Spire height: `structures_table.py` was limited to 48 per side; use stacked pieces or a jigsaw pool if it needs more.
- Sigils: socket stored as a data component; check how armour set bonuses and `hooks` read it, so effects reuse `tools/tables/acts.py`.
- Third gun: reuse an existing model as `tools/dread/gen_dread_guns.py` does (`guide/systems/tacz.md`).
- Check what the player-owned machine, own-model block, boss body, item ability and text-map layout templates merged as, and use them for the sentry, wisp, bosses, relics and floors.
- Other plans (War Ruins IV, Evoker's Court II, Trial Chambers III) may edit the same tables: add entries at the end of each list and rerun generators on conflicts.
- Templates: enemies (with attacks and phases), triggers, rooms, structures, weapons, gear, armor_sets, gun_mods, special_ammo, contracts, upgrades, treasure, advancements, decor, `probe.py`.

## Extras to fold in per chat
Lang, JEI info pages, advancements, spawn eggs, Ponder for new machines, boot test coverage, pictures of new mobs and structures,
Sable check (`-Pwith_sable=true` for any mixin), `guide/systems/purple-trials.md` (split into parts if it grows too large).

## Why
Dread Trials I ends once the Guardian and Dreadite are done. This adds choice (pacts, levels), a goal to climb to (the Spire and
Sovereign) and rewards that keep changing how you fight (sigils, relics).

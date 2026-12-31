---
name: frozen-vaults-plan
description: "Trial Chambers Expansion II, the Frozen Vaults: an iced-over wing of vanilla trial chambers, two bosses, 32 features in 4 chats"
type: project
chat_topic: FrozenVaults
---

Drafted 2026-12-28. Trial Chambers Expansion II. Names can change. Builds on `guide/systems/trial-rooms.md`.

## User decisions
- Theme: Frozen Vaults (ice and cold rooms, slippery floors, freezing traps, frost mobs, a frost boss, cold gear).
- 32 features in 4 chats, with a second boss. Content is the main focus.
- Existing worlds must not break (only newly generated chambers change).

## Shape
A **Frost Gate** room joins the vanilla hallway pool and leads into our own template pool of frozen pieces, so the Frozen Vaults is
one linked wing under one weight and vanilla rooms (and our copper rooms) stay as common as before. A few small frozen subrooms
also go in the hallway pool on their own, so ice shows up when no gate does.

## Features and chats
1. Chat 1 DONE 2026-12-28 (Sonnet medium; the wing and its rules, 8): (1) Frost Gate room and the `frozen_vaults` template pool, with a frozen look (ice, packed ice, tuff, Frost Quartz blocks) as a new theme in `rooms.py`; (2) Glacier Galleries (slippery slopes and ledges over powder snow); (3) Frozen Cistern (thin ice over water, drowned below); (4) Rime Traps: rime vent, icicle drop and frost plate; (5) braziers that warm a player and hold off freezing, lit by flint and steel; (6) Icebound Reliquary (vault room behind ice that must be melted); (7) two hallway subrooms: Snowdrift Passage and Ice Bridge; (8) a boot test that places every piece and checks the wing generates.
2. Chat 2 DONE 2026-12-28 (Sonnet medium; inhabitants and the first boss, 8): (9) Rime Husk and Icebound Sentry; (10) Frost Weaver (spider, web and chill) and Sleet Breeze; (11) Frozen Gauntlet arena with waves; (12) Thaw Puzzle room (heat the right crystals in order); (13) Rimewarden's Hall; (14) the Rimewarden, boss one, with phases; (15) Rime Keys pieced from shards found in chat 1 rooms; (16) Rimewarden rewards: a core and two trophies.
3. Chat 3 DONE 2026-12-28 (Sonnet medium; gear and rewards, 8): (17) Rimebreaker (melee weapon that chills); (18) frost armor set with a freeze-immunity set bonus; (19) ice skates or cleats for grip on the ice; (20) Thermal Flask and warming foods; (21) throwables and consumables (icicle bomb, thaw tonic); (22) frozen chest, barrel and vault loot tables, with rare treasure finds; (23) frozen decor set (rime bricks, carved tuff, icicle lamp, frosted grates); (24) advancements and JEI info pages for chats 1-3.
4. Chat 4 DONE 2026-12-28 (Sonnet medium; the deep vault and the second boss, 8): (25) Buried Engine room (a frozen machine hall that thaws when its levers are pulled); (26) Frozen Archive and Hoarfrost Barracks; (27) Deep Vault antechamber and a second key made from Rimewarden's core plus shards; (28) the Hoarfrost Engine, boss two (a frozen war machine, turret and beam phases); (29) its rewards: a cold-themed tool or cannon gear piece; (30) a Chart to the Frozen Vaults (exploration map); (31) an ominous-vault bonus table and Dread trial check for every frozen spawner; (32) final advancements, JEI, guide page and a generation-frequency pass on the weights.

## Gates and rules
- Rewards are loot only: no ore, no metal, and never Cryosteel Blend or anything that skips the Cryo Forge gate.
- New recipes (gear, decor) follow the usual gates; check inputs with `tools/check_recipe_conflicts.py`.
- Bosses come from levers or keys, never from a trial spawner Dread can multiply (as with the Overseer).
- Existing ids to avoid: `frost_grenade`, `frost_quartz*`, `frost_glass*`, `frost_tube`, `rime_dust`. Check every new id with `tools/reg_find.py`.

## Build notes (VERIFY before building)
- Our own jigsaw pool from a vanilla hallway piece: trial chambers limit jigsaw depth and distance from the start, so confirm the wing really generates more than the gate. If it often stops short, make the gate piece larger and self-contained.
- A jigsaw multi-piece structure has no template yet: extend `structures_table.py` / `gen_structures.py` once for custom pools rather than writing JSON by hand.
- Which area-device actions can freeze or warm a player; powder snow freeze ticks are the vanilla way to do cold damage.
- Skates or cleats: check what `gear_table.py` skates already do on ice.
- Use the PR 172 tables: enemies, weapons, rooms/TRIAL_ROOMS, `check_client.py --mobs/--structures` pictures, enter/kill advancements. Also gear, armor_sets, treasure and foods tables.
- Traps and boss logic: no per-tick area scans; player distance checks use `SableCompat`.

## Extras to fold in per chat
Lang, JEI info pages, advancements, Sable check, guide page `guide/systems/trial-rooms.md` (or a `frozen-vaults.md` part), pictures of every new room.

## Why
The first expansion filled chambers with copper rooms; a frozen wing with its own rules (cold, ice, warmth) gives explorers a harder goal further in. The TaCZ attachments update is planned separately, so this one adds no guns or attachments.

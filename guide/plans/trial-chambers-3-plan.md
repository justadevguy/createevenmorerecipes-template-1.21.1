---
name: trial-chambers-3-plan
description: "Trial Chambers Expansion III, the Molten Vaults: a lava foundry wing of vanilla trial chambers, heat that builds and is quenched, two bosses, 32 features in 4 chats"
type: project
chat_topic: MoltenVaults
---

Drafted 2026-12-30. Trial Chambers Expansion III. Names can change. Builds on `guide/systems/trial-rooms.md`.

## User decisions
- Theme: Molten Vaults (the recommended choice, asked while drafting; a different answer rewrites this plan before chat 1).
- Same size as the Frozen Vaults: 32 features in 4 chats, two bosses, content first.
- Existing worlds must not break (only newly generated chambers change).

## Shape
A **Cinder Gate** room joins the vanilla hallway pool and leads into our own pool `molten_vaults`, the same way the Frost Gate does, so the
wing is one linked piece under one weight and vanilla, copper and frozen rooms stay about as common as before. A few small molten
subrooms also sit in the hallway pool on their own.

## The wing's rule
Heat is the opposite of the Frozen Vaults' cold: standing by open furnaces and lava builds it up, and water, quench troughs and the right
gear take it away. A vanilla Fire Resistance potion must not switch the wing off, so scorch damage is not fire damage.

## Features and chats
1. Chat 1 (Sonnet medium; the wing and its rules, 8): (1) Cinder Gate room, the `molten_vaults` pool and a molten theme in `rooms.py` (blackstone, basalt, tuff, copper, lava); (2) Crucible Galleries (walkways and chains over lava); (3) Slag Channels (flowing slag, sluice levers that stop a channel to open a path); (4) Heat Traps: slag vent, falling ingot mould, scorch plate; (5) quench troughs that cool a player and clear heat; (6) Sealed Armoury (vaults behind cinder seals that water from a trough cracks); (7) two hallway subrooms: Ash Drift and Chain Bridge; (8) boot test that places every piece and checks the wing generates.
2. Chat 2 (Sonnet medium; inhabitants and the first boss, 8): (9) Slag Husk and Cinder Sentry; (10) Ash Weaver and Ember Breeze; (11) Foundry Gauntlet arena with waves; (12) Bellows Puzzle room (pump the furnaces in the right order); (13) Forgemaster's Hall; (14) the Forgemaster, boss one, with phases; (15) Cinder Keys pieced from shards found in chat 1 rooms; (16) Forgemaster rewards: a core and two trophies.
3. Chat 3 (Sonnet medium; gear and rewards, 8): (17) Slagbreaker (melee weapon that sets alight and cracks armour); (18) Kilnweave armour with a no-scorch set bonus; (19) magma treads that walk on lava for a short time; (20) Coolant Flask and cooling foods; (21) throwables and consumables (quench bomb, ash tonic); (22) molten chest, barrel and vault loot tables with rare finds; (23) molten decor set (slag bricks, chased blackstone, crucible lamp, forge grates); (24) advancements and JEI info pages for chats 1-3.
4. Chat 4 (Sonnet medium; the deep foundry and the second boss, 8): (25) Cold Furnace hall (levers relight it and open the way); (26) Casting Archive and Smelters' Barracks; (27) Deep Forge antechamber and a second key from the Forgemaster's core plus shards; (28) the Crucible Colossus, boss two (a new-body war furnace with pour, slam and summon phases); (29) its reward: a slag cannon or a tool ability; (30) Chart to the Molten Vaults; (31) ominous-vault bonus table and Dread check for every molten spawner; (32) final advancements, JEI, guide and a generation-frequency pass on the weights.

## Gates and rules
- Rewards are loot only: no ore, no metal, nothing that skips the Blazesteel or Cryosteel gates.
- New recipes (decor, keys, gear) follow the usual gates; check inputs with `tools/check_recipe_conflicts.py`.
- Bosses come from levers or keys, never from a trial spawner that Dread can multiply.
- Check every new id with `tools/reg_find.py`. Names to avoid: `bellows` (a Workshop machine), `quench_*`, `magma_*`, `ember_dumpling`.

## Build notes (VERIFY before building)
- Five new templates (own-model blocks, boss bodies, player-owned machines, item ability actions, text-map layouts) were being built when this was written. Read their guide page first, and use text maps for the rooms, the boss table for the Colossus and the block table for troughs, seals and levers.
- Heat build-up: check whether an action in `tools/tables/acts.py` can do it (a counted effect or a damage type that Fire Resistance ignores); if not, one small Java rule shared by every hazard, like `ruins/FrostGear`.
- Lava near jigsaw pieces: keep every lava body sealed inside its piece so it cannot spill into vanilla rooms; the boot test should check piece borders.
- Jigsaw pools and `TRIAL_ROOMS` work as in the Frozen Vaults (children only if they fit; bosses in hallway rooms of their own).
- Other expansions (War Ruins IV, Evoker's Court II, Dread Trials II) may be building at the same time and share `structures_table.py`, `enemies_table.py`, `gear_table.py` and the lang file: append, do not reorder.

## Extras to fold in per chat
Lang, JEI info pages, advancements, Sable check (player distances through `SableCompat`, no area scans), guide part in `guide/systems/trial-rooms.md`, pictures of every new room.

## Why
The copper rooms and the frozen wing leave fire as the open element. A foundry wing gives explorers a heat rule to learn, fits Create's forges, and reuses the pool, trap, key and boss machinery the Frozen Vaults proved.

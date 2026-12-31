---
name: trial-chambers-4-plan
description: "Trial Chambers Expansion IV, the Ember Foundry: a molten wing of vanilla trial chambers, lava channels, bellows and dampers, two bosses, finds in vanilla chambers, 32 features in 4 chats"
type: project
chat_topic: EmberFoundry
---

Drafted 2026-12-30. Trial Chambers Expansion IV. Names can change. Builds on `guide/systems/trial-rooms.md`.

## User decisions
- Theme: Ember Foundry (lava channels, bellows and furnaces to shut down, heat hazards, molten mobs).
- A new wing, plus our new finds added to vanilla trial chamber chest and vault loot. No vanilla room or file is replaced.
- 32 features in 4 chats, two bosses, content first.
- Existing worlds must not break (only newly generated chambers change).

## Shape
A **Furnace Gate** room joins the vanilla hallway pool and leads into our own pool `ember_foundry`, as the Frost and Sluice Gates do, so
the wing is one linked piece under one weight. A few small subrooms also sit in the hallway pool on their own.

## The wing's rule
Heat. Running furnaces light flame jets and keep lava high; a player shuts dampers and works bellows to cool a hall and open the way.
Fire Resistance helps against lava and flame but must not skip the dampers, seals or fights (heat bursts from furnaces do `magic` damage).

## Features and chats
1. Chat 1 (DONE; Sonnet medium; the wing and its rules, 8): (1) Furnace Gate room, the `ember_foundry` pool and an `ember` theme in `rooms.py`; (2) Slag Galleries (crust walkways over lava); (3) Damper Hall (levers shut the furnaces and drain the channel); (4) Foundry Traps: flame jet, falling slag and cracking crust; (5) Bellows that give a cool breath of Fire Resistance; (6) Sealed Melt Store (vaults behind seals that open when the hall cools); (7) two hallway subrooms: Overflow Passage and Chain Bridge; (8) boot test that places every piece and checks the wing generates. Tables: `triggers_table.py`, `rooms.py` text maps.
2. Chat 2 (DONE; Sonnet medium; inhabitants and the first boss, 8): (9) Cinder Husk and Forge Sentry; (10) Soot Weaver and Ember Breeze; (11) Overheat Gauntlet (hold out while furnaces fire up); (12) Casting Puzzle room (pour the moulds in order); (13) Forgemaster's Hall; (14) the Forgemaster, boss one, with phases; (15) Furnace Keys pieced from shards found in chat 1 rooms; (16) Forgemaster rewards: a core and two trophies. Tables: `enemies_table.py` (composed attacks, phases), `events_table.py`, `triggers_table.py` (order puzzle).
3. Chat 3 (DONE; Sonnet medium; gear and rewards, 8): (17) Slag Maul (melee weapon that sets alight and slams); (18) Foundry armor with a heat-proof set bonus; (19) Tongs or grapple gauntlet that pulls a mob in (item ability); (20) Quench Flask and foundry foods; (21) throwables and consumables (quench bomb, coal tonic); (22) ember chest, barrel and vault loot tables; (23) foundry decor set (ember bricks, riveted plate, grate, furnace lamp); (24) advancements and JEI info pages for chats 1-3. Tables: `weapons_table.py`, `armor_sets`, `gear` (hooks), `icons_table.py`, `foods_table.py`, `decor/gen_decor.py`, `advancements_table.py`.
4. Chat 4 (DONE; Sonnet medium; the deep works and the second boss, 8): (25) Ore Hoist hall (restart the cranks to lift the cage seals); (26) Pattern Loft and Stokers' Barracks; (27) Crucible Lock antechamber and a second key from the Forgemaster's core plus shards; (28) the Crucible Engine, boss two (own body, weak points, pour and ring and summon phases); (29) its reward: a slag launcher or a tool ability; (30) finds in vanilla trial chamber chests and vaults (`treasure_table.py`: trophies, relics, shards); (31) Chart to the Ember Foundry and an ominous-vault bonus table; (32) final advancements, JEI, guide and a generation-frequency pass on the weights.

## Gates and rules
- Rewards are loot only: no ore, no metal, nothing that skips the Blazesteel or Cryosteel gates (no Blaze blend or crystal drops).
- New recipes (decor, keys, gear) follow the usual gates; check inputs with `tools/check_recipe_conflicts.py`.
- Bosses come from levers or keys, never from a trial spawner that Dread can multiply.
- Check every new id with `tools/reg_find.py`. Taken already: `ember_quartz*`, `cinder_dust`, `cinder_quartz`, `cinder_block`, `slag*`, `scorched_brick*`, `soot`, `bellows`, `foundry_trophy`, `foundry_floor_casing`, `magma_slurry_bucket`.

## Tables first
Use `guide/systems/action-templates.md` "Start here": triggers for every lever, trap, vent and puzzle; events for the gauntlet; the
enemy table for mobs and both bosses; weapon, gear, icon and decor tables for items. Rooms use `rooms.py` helpers and text maps
(`PREFABS` "hall" is always the copper `trial` theme, so it does not fit this wing). No Java is planned.

## Build notes (VERIFY before building)
- Lava in jigsaw pieces: seal every channel inside its piece so it cannot flow into vanilla rooms; extend the boot test's border check.
- Draining lava: check that the `("blocks", ...)` action handles a lava channel and can refill it; if not, a solid-block swap is the fallback.
- `treasure_table.py` `"chest"` finds: confirm `trial_chambers/reward`, `reward_ominous` and `supply` work as table names.
- Which `enemies_table.py` bases are fire-proof; the others need Fire Resistance as a power or they die in the channels.
- Gear set bonus and pull ability: check the table actions cover them before writing Java.
- Other follow-up updates may build at the same time and share `structures_table.py`, `enemies_table.py`, gear tables and the lang file: append, do not reorder.

## Extras to fold in per chat
Lang, JEI info pages, advancements, Sable check (player distances through `SableCompat`, no area scans), guide part in
`guide/systems/trial-rooms.md`, pictures of every new room.

## Why
Copper, ice and water are done. A foundry gives a heat rule, fits the mod's Create machinery, and reuses the pool, trap, key and boss
machinery the earlier wings proved, now mostly from tables.

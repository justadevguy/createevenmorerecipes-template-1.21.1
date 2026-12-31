---
name: trial-chambers-3-plan
description: "Trial Chambers Expansion III, the Drowned Vaults: a flooded clockwork wing of vanilla trial chambers, air pockets and tide levers, two bosses, 32 features in 4 chats"
type: project
chat_topic: DrownedVaults
---

Drafted 2026-12-30. Trial Chambers Expansion III. Names can change. Builds on `guide/systems/trial-rooms.md`.

## User decisions
- Theme: Drowned Vaults (flooded clockwork wing: rising water, air pockets, tide levers, deep-water mobs, diving gear).
- Same size as the Frozen Vaults: 32 features in 4 chats, two bosses, content first.
- Existing worlds must not break (only newly generated chambers change).

## Shape
A **Sluice Gate** room joins the vanilla hallway pool and leads into our own pool `drowned_vaults`, the same way the Frost Gate does, so the
wing is one linked piece under one weight and vanilla, copper and frozen rooms stay about as common as before. A few small flooded
subrooms also sit in the hallway pool on their own.

## The wing's rule
Air. Rooms are partly or wholly under water; a player moves from air pocket to air pocket, and tide levers raise or drain water to open
a way. Vanilla Water Breathing makes this easier but must not skip the levers, seals or fights.

## Features and chats
1. Chat 1 (Sonnet medium; the wing and its rules, 8) DONE 2026-12-30: (1) Sluice Gate room, the `drowned_vaults` pool and a drowned theme in `rooms.py` (prismarine, tuff, weathered and oxidised copper, sea lanterns); (2) Flooded Galleries (swim tunnels between air pockets); (3) Tide Chamber (levers drain or fill the hall to open the way); (4) Tide Traps: current jet, snapping clam and depth charge; (5) bubble vents that give breath, lit by a lever; (6) Sunken Strongroom (vaults behind sluice seals that open when the room is drained); (7) two hallway subrooms: Leaking Passage and Grate Bridge; (8) boot test that places every piece and checks the wing generates.
2. Chat 2 (Sonnet medium; inhabitants and the first boss, 8) DONE 2026-12-30: (9) Brine Husk and Sluice Sentry; (10) Kelp Weaver and Riptide Breeze; (11) Flooding Gauntlet arena: waves while the water rises; (12) Valve Puzzle room (set the valves so the water reaches the right marks); (13) Harbourmaster's Hall; (14) the Drowned Harbourmaster, boss one, with phases; (15) Tide Keys pieced from shards found in chat 1 rooms; (16) Harbourmaster rewards: a core and two trophies.
3. Chat 3 (Sonnet medium; gear and rewards, 8) DONE 2026-12-30: (17) Anchor Flail (melee weapon that pulls and slows); (18) Tidewrought armour with a breathe-and-mine-under-water set bonus; (19) ballast boots that let a player walk the floor against currents; (20) Air Flask and sea foods; (21) throwables and consumables (depth bomb, breath tonic); (22) drowned chest, barrel and vault loot tables with rare finds; (23) drowned decor set (brine bricks, riveted prismarine, porthole lamp, sluice grates); (24) advancements and JEI info pages for chats 1-3.
4. Chat 4 (Sonnet medium; the deep works and the second boss, 8) DONE 2026-12-30: (25) Pump Works hall (restart the pumps to drain it); (26) Sunken Archive and Divers' Barracks; (27) Abyssal Lock antechamber and a second key from the Harbourmaster's core plus shards; (28) the Clockwork Leviathan, boss two (a new-body war machine with surge, harpoon and summon phases); (29) its reward: a harpoon launcher or a tool ability; (30) Chart to the Drowned Vaults; (31) ominous-vault bonus table and Dread check for every drowned spawner; (32) final advancements, JEI, guide and a generation-frequency pass on the weights.

## Gates and rules
- Rewards are loot only: no ore, no metal, nothing that skips the Blazesteel or Cryosteel gates.
- New recipes (decor, keys, gear) follow the usual gates; check inputs with `tools/check_recipe_conflicts.py`.
- Bosses come from levers or keys, never from a trial spawner that Dread can multiply.
- Check every new id with `tools/reg_find.py`.
- Diving gear already exists (Fluid Expansion V: `diving_air_pump`, `diving_bell`, `surface_diving_helmet`, `diving_flippers`). The new gear must do something else, and the wing should work with the old gear too.

## Build notes (VERIFY before building)
- Five new templates (own-model blocks, boss bodies, player-owned machines, item ability actions, text-map layouts) were being built when this was written. Read their guide page first, and use text maps for the rooms, the boss table for the Leviathan and the block table for vents, seals and levers.
- Water in jigsaw pieces: check that placed water and waterlogged blocks stay as saved (vanilla can waterlog blocks from the terrain it overwrites), and keep every water body sealed inside its piece so it cannot flood vanilla rooms. The boot test should check piece borders.
- Raising and draining water: a lever changing a marked volume needs a bounded list of positions (no per-tick area scan). Check what trigger-block `("blocks", ...)` actions can already do before writing Java.
- Mobs that must fight under water: check which vanilla bases in `enemies_table.py` swim or survive there (drowned does; husks and spiders need care).
- Jigsaw pools and `TRIAL_ROOMS` work as in the Frozen Vaults (children only if they fit; bosses in hallway rooms of their own).
- Other expansions (War Ruins IV, Evoker's Court II, Dread Trials II) may be building at the same time and share `structures_table.py`, `enemies_table.py`, `gear_table.py` and the lang file: append, do not reorder.

## Extras to fold in per chat
Lang, JEI info pages, advancements, Sable check (player distances through `SableCompat`, no area scans), guide part in `guide/systems/trial-rooms.md`, pictures of every new room.

## Why
The copper rooms and the frozen wing have dry floors. A flooded wing gives explorers a new rule (air and water level), uses the clockwork style of the mod, and reuses the pool, trap, key and boss machinery the Frozen Vaults proved.

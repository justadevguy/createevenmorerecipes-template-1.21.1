# War Ruins

Custom enemies now, five combat structures with trial spawners later. Plan: `guide/plans/war-ruins-plan.md`. Java:
`ruins/` (`Ruins` registers everything); entity textures, loot, entity type tags and text: `tools/ruins/gen_ruins.py`.

## Enemies

Six mobs, each extending its vanilla class, so AI, sounds and animations carry over. Spawn eggs only; no natural spawning.
None carries a TaCZ gun. All implement `RuinEnemy`: they cannot damage each other and shrug off poison and nausea.

| Id | Base | What it does |
|---|---|---|
| `sapper` | Pillager (28 hp) | Throws a charge every 2.5 s (`SapperCharge`: 25 tick fuse, power 1.8 at 0.4x damage, no block damage) |
| `bulwark` | Vindicator (40 hp, 4 armor) | Blocks everything from the front; turns 5°/tick; guard open 20 ticks after a swing, 5 s after an axe hit |
| `mire_stalker` | Bogged (24 hp) | Arrows leave a 4 s cloud of poison and slowness; shoots every 3-4 s; no sunburn, no shearing |
| `squall_trooper` | Breeze (40 hp, 8 armor) | Wind charges, plus every 6 s a 1 s wind-up and a pull on players 2-12 blocks away that it can see |
| `field_artificer` | SpellcasterIllager (30 hp) | Every 8 s heals hostile mobs within 12 blocks 8 hp and gives Strength and Speed; alone, it weakens you |
| `iron_marshal` | Vindicator (150 hp, 8 armor, 1.3x) | Boss bar, ground slam (7 damage, 4.5 blocks, every 8 s), rally below half health; never despawns |

## Rendering

`ruins/client/RuinsClient`: vanilla renderers with `textures/entity/ruins/`. `TowerShieldLayer` draws the Bulwark's shield
(64x32 texture, box 14x22x2). The Squall Trooper keeps vanilla's wind and eye layers. `check_client --world` pictures
blocks only, so entities need a temporary spawn in `WorldShots.place`.

## For chat 2

Loot is in `loot_table/entities/` (supplies only, no ore or metal). Spawner configs name the ids above. No advancements yet.

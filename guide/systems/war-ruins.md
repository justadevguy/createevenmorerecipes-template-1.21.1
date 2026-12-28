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

## Ruins

`tools/tables/structures_table.py` + `gen_structures.py`: one entry per ruin (size, placement, biomes, a `build(b)` layout
function), spawner loadouts, chest / vault / reward loot. The generator writes the NBT template, worldgen JSON, biome tag,
advancement and the shared loot, field map and War Chest text. A new ruin is one entry plus its layout.

| Id | Where | Spawners | Vaults |
|---|---|---|---|
| `watchtower_camp` | surface | camp yard, tower lookout (easy) | 1 |
| `trench_bunker` | floor 6 below ground, open trench | two trench, one bunker (ranged) | 1 |
| `ruined_foundry` | y -36 to -8, sealed hall with lava channels and magma | four (melee, Artificer, Squall Trooper) | 2 |

- Vanilla trial spawners (30 min cooldown, ominous with Bad Omen, ominous mobs wear trial chamber armor). Every potential has
  `custom_spawn_rules` with all light levels, or pillagers would not spawn beside a lamp.
- War Chests are vanilla vaults keyed to `war_chest_key` (spawner reward: 40%, ominous always). Once per player each.
- Field maps: an `exploration_map` loot function to the tag `war_ruins`; in ruin chests, pillager outposts (50%),
  cartographer houses (35%) and dungeons (20%).
- One structure set each, kept 6 chunks off trial chambers. Only new chunks get ruins.
- Boot test `everyRuinPlacesWithItsSpawnersAndLoot` places every `<id>/main` template and checks mobs, loot tables and keys.
  Vanilla omits `ominous_config` from a saved spawner when it equals the normal one.
- Not tried in a game: finding one in a world, the spawner fights and the walk through.

## For chat 3

Proving Grounds and Siege Citadel are new entries; `iron_marshal` is in no loadout yet. A template is at most 48 blocks a side.

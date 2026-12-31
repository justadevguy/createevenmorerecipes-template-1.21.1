# War Ruins

Custom enemies, five combat structures with trial spawners, rewards and the Warforged set. Plan: `guide/plans/archive/war-ruins-plan.md`. Java:
`ruins/` (`Ruins` registers everything); entity textures, loot, entity type tags and text: `tools/ruins/gen_ruins.py`.

## Templates for later content
- **Enemies:** `tools/tables/enemies_table.py` (one entry each; `mobkit/`: `MobKit` registers, `MobPowers` runs the "does" list from events, `MobBases` the vanilla bases). The six enemies below are older, hand-written classes. A new power is `MobPowers.CUSTOM` or one more `case` there.
- **Rooms:** `tools/tables/rooms.py` (the Builder's `room`, `corridor`, `arena`, `tower`, `yard`, furnishings).
- **Trial chamber rooms:** `TRIAL_ROOMS` in `structures_table.py`; `ruins/TrialRooms` adds them to the vanilla pools when a server starts (no vanilla file replaced), so only new chambers get them. A piece in pool `hallway` needs `b.entrance(room)`. The rooms: `trial-rooms.md`.
- **Trigger blocks, composed attacks, hooks, more room shapes, the probe:** `action-templates.md`.
- **Weapons and tools:** `tools/tables/weapons_table.py` (`weaponkit/`).
- **Advancements:** `{"enter": structure}` / `{"kill": entity}` in `advancements_table.py`.
- **Pictures:** `python3 tools/check_client.py --mobs REGEX --structures REGEX` (rooms are `trial/<id>`).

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

## The Iron Legion (War Ruins II chat 1)

Eight table enemies (`enemies_table.py`): spawn eggs, and the battlefields' spawners.

| Id | Base | What it does |
|---|---|---|
| `legion_grenadier` | pillager | Marks a 2.5 block ring, shell 1.5 s later (9 damage); keeps 7-16 blocks away |
| `legion_marksman` | pillager | Red aiming line for 2 s, then 14 damage; cannot aim within 6 blocks or without sight |
| `legion_hookman` | vindicator | Chain drawn for 0.75 s, then drags one player in (range 16) |
| `war_hound` | wolf | Fast, leaps |
| `standard_bearer` | vindicator | Strength, Resistance and Speed to allies within 12 |
| `sentry_turret` | turret | Never moves; turns 3°/tick; 0.3x damage from the front, 2x from behind; bursts on death |
| `siege_walker` | walker | Boss, 300 hp; 0.35x from front and sides, 1.5x from behind; slam, shells, calls Grenadiers below half |
| `legion_warlord` | vindicator 1.4x | Boss, 350 hp; phases at 66% (rally, hounds, shells) and 33% (leaps, chains, enraged) |

- New powers (`mobkit/MobAttacks`): `mortar`, `beam`, `hook`, `turret`, `front_armor`, `below` (boss phases).
- New bases: `wolf` (`MobBases.Wolves`), `walker` and `turret` (own models in `mobkit/client/MachineModels`, painted by
  `gen_enemies.machine`; the core box is at (0, 0) of the 128x64 texture and the sensor at (32, 0)).
- None of them breaks blocks. Advancements: `war_ruins/legion_sweep`, `siege_walker`, `warlord`.
- Not tried in a game: the fights, the telegraphs' timing and how the turret and walker look in motion.

## Battlefields (War Ruins II chat 2)

Six more entries of `structures_table.py` (`"group": "battle"`), spawning the Iron Legion.

| Id | Where | Fight and objectives | Intel in its war chest |
|---|---|---|---|
| `crashed_dreadnought` | surface 47x23 | hold, mid and deck spawners; alarm bell, dumps | `intel_flight_log` |
| `drowned_dock` | `"where": "sea"` (floor 5 under the water, oceans) | warehouse and pier spawners; mortar on the gunboat, bell | `intel_manifest` |
| `artillery_fort` | mountains and hills | Siege Walker boss, three mortars, magazine, bell | `intel_firing_orders` |
| `rail_depot` | underground y -28 to 8 | platform and train spawners; mortar on the engine | `intel_timetable` |
| `nether_siege_camp` | `"where": "nether"` (y 38-70) | hounds, blazes, wither skeletons; mortar, bell | `intel_dispatch` |
| `warlord_stronghold` | rare, 47x47 | the Warlord (never scales), two mortars, two bells, dumps | two war chests with plates |

- **Campaign:** the five intel items (`items_table.py`, loot only) make a `war_dossier`; right-clicking it
  (`Ruins.readDossier`) rolls `loot_table/ruins/stronghold_map.json` and is used up only if a map came out (Overworld).
  The Nether camp and the Stronghold are not on Field Maps (`"own_map"`).
- **Alarm bell** (`legion_alarm_bell`): with a survival player within 16, two soldiers every 15 s, at most 4 alive and 8 in
  all, then 30 minutes of silence. Its soldiers are the structure's `b.bell(x, y, z, mobs)`. Breaking it stops it.
- **Siege mortar** (`siege_mortar`): shells a survival player in the open (sees the sky) 7-40 blocks away, 8 damage in a
  2.5 ring, 1.5 s warning, every 5 s. Shares `MobAttacks.ring` / `land` with the Grenadier.
- **Ammo dump** (`ammo_dump`): Flint and Steel, Fire Charge or a projectile; 3 s fuse, lights dumps within 6 blocks, explodes
  with no block damage, drops `ruins/chest/dump`.
- Objective block art, models and text: `tools/ruins/gen_ruins.py`. Advancements (bell, mortar, dump, dossier, every
  battlefield) come from `gen_structures.py`.
- Not tried in a game: finding the places, the fights, mortar and bell pacing, the dossier map, and whether TaCZ bullets
  light a dump.

## Sieges and rewards (War Ruins II chat 3)

- **War Horns** (`war_horn`, `siege_horn`, `doom_horn`): `ruins/SiegeHornBlockEntity extends WarDrumBlockEntity`, one block entity
  type for the three. Waves are in `wavesOf(tier)` (3, 4 and 5 waves; the great siege ends with a Siege Walker and an Iron
  Marshal). Attackers spawn on standable ground 18-26 blocks out, get follow range 64 and walk to the horn. Each carries
  `cemr_siege` (the horn's position); `MobPowers.summon` copies it, so summoned help is removed when the fight ends. They
  cannot trample farmland. 30 minute cooldown per player and per horn; called off on Peaceful, after 30 s with nobody within
  56 blocks, or by breaking the horn.
- **War Banner:** Strength and Resistance to players and tamed pets within 12, on a 2 s scheduled tick.
- **War Sentry:** a `SmartDevice` with three TaCZ ammo slots; every 10 ticks shoots the nearest `Enemy` in sight within 20
  (5 / 8 / 12 damage by calibre; redstone holds fire).
- **Grapnel Launcher:** `GrapnelItem`; the client moves the player, the server only resets fall distance.
- **Spoils:** `loot_table/ruins/siege/{skirmish,siege,great}` (Legion Insignia, a trophy each, supplies; no ore, metal or gems).
  Insignia craft the bigger horns, the banner and Officer's armor (`legion_officer`); the Warlord's Sigil makes the
  Warlord Hammer. War journals (`ruins/war_journal`, written books) come from sieges and battlefield war chests.
- Blocks, art, recipes, text and spoils: `tools/ruins/gen_sieges.py`; decor and trophies are `gen_decor` lines.
- Not tried in a game: the sieges' difficulty, mobs' pathing to a walled base, the grapnel's feel, the new models.

## Rendering

`ruins/client/RuinsClient`: vanilla renderers with `textures/entity/ruins/`. `TowerShieldLayer` draws the Bulwark's shield
(64x32 texture, box 14x22x2). The Squall Trooper keeps vanilla's wind and eye layers. `check_client --world` pictures
and `--mobs REGEX` pictures mobs (`gametest/StructureShots`).

## Ruins

`tools/tables/structures_table.py` + `gen_structures.py`: one entry per ruin (size, placement, biomes, a `build(b)` layout
function), spawner loadouts, chest / vault / reward loot. The generator writes the NBT template, worldgen JSON, biome tag,
advancement and the shared loot, field map and War Chest text. A new ruin is one entry plus its layout.

| Id | Where | Spawners | Vaults |
|---|---|---|---|
| `watchtower_camp` | surface | camp yard, tower lookout (easy) | 1 |
| `trench_bunker` | floor 6 below ground, open trench | two trench, one bunker (ranged) | 1 |
| `ruined_foundry` | y -36 to -8, sealed hall with lava channels and magma | four (melee, Artificer, Squall Trooper) | 2 |
| `proving_grounds` | surface, walled arena with a War Drum | one gate guard | 1 |
| `siege_citadel` | surface 47x47, two wings, a keep | five, one of them the Iron Marshal (never scales with players) | 3 |

- Vanilla trial spawners (30 min cooldown, ominous with Bad Omen, ominous mobs wear trial chamber armor). Every potential has
  `custom_spawn_rules` with all light levels, or pillagers would not spawn beside a lamp.
- War Chests are vanilla vaults keyed to `war_chest_key` (spawner reward: 40%, ominous always). Once per player each.
- Field maps: an `exploration_map` loot function to the tag `war_ruins`; in ruin chests, pillager outposts (50%),
  cartographer houses (35%) and dungeons (20%).
- One structure set each, kept 6 chunks off trial chambers. Only new chunks get ruins.
- Boot test `everyRuinPlacesWithItsSpawnersAndLoot` places every `<id>/main` template and checks mobs, loot tables and keys.
  Vanilla omits `ominous_config` from a saved spawner when it equals the normal one.
- Not tried in a game: finding one in a world, the spawner fights and the walk through.

## War Drum (Proving Grounds)

`ruins/WarDrumBlock(Entity)`: right-click starts five waves stored in its block entity (`ARENAS` in the structures table,
`Builder.drum`). Next wave 3 s after the last mob dies; 30 s with no player within 32 blocks or Peaceful ends the fight and
removes the mobs. Winning drops the arena loot table, awards `war_ruins/arena_champion`, then the drum rests 30 minutes.
Unbreakable in survival terms (hardness 50, no drop); a drum placed by hand has no waves.

## Traps, decor, rewards

- Traps are `area_devices_table.py` entries with `"ruin": True` (`ruin_flame_vent`, `ruin_dart_slot`, `ruin_spike_plate`,
  `ruin_gas_vent`): no recipe, no drop, spare mobs, work when a player is near. Placed with `Builder.trap`.
- Decor and one trophy per ruin are `gen_decor` lines (`"found": True` = no recipe). The trophy is the guaranteed third part
  of that ruin's `VAULTS` entry (the Proving Grounds': of its arena reward).
- `ammo_cache` barrels: TaCZ rounds and simple attachments (no rockets or grenades). Loot items `tacz:ammo@9mm`.
- Consumables: `frag_charge`, `flash_charge`, `rally_flask`, `field_dressing` (`gear_table.py`, craftable and looted).
- Warforged: `warforged_plate` (loot only; listed in `check_progression.OWN_NATURAL_SOURCES`), armor set
  (`armor_sets_table.py`) and `warforged_cleaver` (`Ruins.java`, `gen_ruins.py`).
- Not tried in a game: finding the new ruins, the trap placement and the look of the layouts.

## War Machines: the player's arsenal (War Ruins III chat 1)

- **Salvage** (`salvaged_gearbox` / `_gun_tube` / `_optic`, loot only): Sentry Turrets, Siege Walkers, the Hoarfrost Engine and
  siege spoils (`SALVAGE` in `gen_sieges.py`). The War Salvage Bench (`benches_table`; `salvage_bench` is Ironworks') makes
  `war_barrel`, `war_drive` and `war_sight`. Every war machine also needs a Combustion Mechanism (`gates.json`).
- **Field Cannon / Mortar** (`arsenal/WarGunBlock(Entity)`): load by hand, fire the way you look, 2 s reload. The cannon flies
  nearly flat (pitch -20 to 34 degrees); the mortar fires at 60 degrees to 10 / 18 / 26 / 34 / 42 blocks (sneak click),
  speed found by `lobSpeed`. Shells (`items_table`, `arsenal/WarShell`): blast 16 cannon / 12 mortar, fire 6 and 8 s alight,
  flash 2 with blind, weak, slow and glow, net slows hard. Burst radius 3 (cannon) / 4 (mortar).
- **Defences:** `razor_wire` (2 damage twice a second), `land_mine` (20 damage in 3 blocks, gone after), `tank_trap` (24 high
  collision). Sandbags are the existing decor set.
- **Owned machines** (`arsenal/OwnedMachine extends TamableAnimal`): `walker_companion` (60 hp, 8 armor, 8 damage, walker model
  at 0.55) and `scout_drone` (12 hp, glows enemies it sees within 24 blocks every 1.5 s). `MachineItem` unfolds them; sneak click
  folds, click stays / follows, iron ingot mends a fifth; wrecked, the kit drops and redeploys at a quarter health.
- **Friendly fire:** shells, mines and wire only touch `Enemy` mobs; the owner cannot hurt their own machines. Nothing breaks blocks.
- Art, models, recipes and text: `tools/ruins/gen_arsenal.py`.
- Not tried in a game: aiming by hand, the companion's fighting and pathing, mobs walking into wire and traps, anything on a
  moving Sable contraption.

## War Machines: the machines that wake up (War Ruins III chat 2)

- **Enemies** (`enemies_table.py`): `burrower` (spider base; `burrow`: digs in unharmed, marks the ground, bursts up),
  `flame_strider` (walker at 0.75, fire cone "attack", resists fire), `aegis_drone` (`aegis`: machines within 10 take 35%,
  strongest only), `repair_drone` (`heal`), `mine_layer` (walker at 0.65; `mines`: drops `legion_mine` every 4.5 s, needs
  mob griefing). All drop salvage parts.
- **`drone` base** (`MobBases.Drones`, `MachineModels.Drone`): flies over the nearest other war machine, else its target.
  "Machine" (what aegis covers) is `MobPowers.isMachine`: walker, turret, drone bases and burrowers.
- **Legion Mine** (`triggers_table.py`): goes off under a player's step (not while sneaking), breaks nothing but itself.
- **Ruins** (`"group": "works"`, so not part of "every battlefield"): `walker_graveyard` (burrowers, repair and aegis drones),
  `munitions_factory` (lit furnaces, falling presses, flame vents; striders, mine layers) and `crashed_airfield` (tower,
  hangar, wrecked plane). War chests are the battlefields' plus a trophy each.
- Not tried in a game: the drones' flight, burrowing on rough ground, walking the three ruins.

## War Machines: the Colossus and rewards (War Ruins III chat 3)

- **Colossus** (`mobkit/ColossusEntity`, base `colossus` in `enemies_table.py`): a `Walkers` with three `ColossusPart` weak points
  (NeoForge `PartEntity`; left gun, right gun, reactor on its back, 70 health each). While any holds, hits on the body do 30%.
  Breaking the left gun stops `mortar`, the right `beam`, the reactor `summon` (`ColossusEntity.armed`). Called by the
  `colossus_beacon`, a tier 3 War Horn: two machine waves, then the Colossus (500 health).
- **Demolition Charge** (`assault_charge`, `ruins/AssaultChargeBlockEntity`): waves repeat until a 150 s fuse ends; each mob
  within 3.5 blocks takes 1% a second off the charge. Half the mobs ignore players and march on it. War Drum hooks:
  `cycles()`, `holdOut()`.
- **Sentry heads** (`flame_war_sentry`, `arc_war_sentry`): own blocks and block entity types, the same `WarSentryBlockEntity`.
- **Arc weapons** (`weapons_table`, hook action `arc` in `acts.py`), **Exosuit** (`armor_sets_table`), decor and trophies
  (`gen_decor`), advancements, Ponder, and a craftable manual (written book). Models, recipes and text: `tools/ruins/gen_colossus.py`.
- Not tried in a game: hitting the weak points, the Colossus model, pathing of a mob that big, both fights.

## War Underground: the tunnel war kit (War Ruins IV chat 1)
- **Salvage:** `salvaged_drill_bit`, `salvaged_lamp`, `salvaged_canister` (Burrower and Sapper loot; chat 2's diggers add theirs).
  The War Salvage Bench turns them into `war_drill`, `war_lens` and `war_filter` (`benches_table`). All craftable gear is Combustion gated.
- **Gear** (`gear_table`): `seismic_listener` (("sense", 32): moving hostile mobs glow, trail and hotbar message), `tunnel_helmet`
  (filter cures poison, nausea, blindness; ("lamp", 14) outlines mobs in the dark), `breaching_charge` (("crush", 14) against the
  `war_machines` entity tag), `gas_canister`, `cave_flare`. `"hostile": True` keeps thrown gear off players and pets.
- **Pneumatic Pickaxe** (`weapons_table`): magic (armour-ignoring) bonus hit; item tag `shield_breakers` knocks mob shields down.
- **Tunnel Sentry** (`owned_table`): a turret used on a block's underside hangs there (no gravity). **Placed Breaching Charge**
  (`triggers_table`). Decor: Bunker Shoring set, Shoring Beam and Brace, Tunnel Barricade, Tunnel Lamp.
- `war_machines` is filled by `gen_enemies.py` for walker, turret and drone bases; the Colossus is added by hand in the tag file.
- Not tried by hand: the listener, the helmet lamp, the thrown gear, the ceiling sentry.

## War Underground: the diggers and their tunnels (War Ruins IV chat 2)
| Id | Base | What it does |
|---|---|---|
| `legion_tunneler` | vindicator | `("tunnel", 140)`: digs in and comes up 2.5 blocks beside its target, spot marked for 1.5 s, no blow of its own |
| `legion_gas_trooper` | pillager | Lobs poison clouds; vents slowness and nausea around itself (a Miner's Helmet clears poison and nausea) |
| `legion_powder_sapper` | vindicator | Attack shape `behind`: a charge marked 2.5 blocks behind the player, 2.5 s fuse |
| `legion_lurker` | husk | `("lurk", 6)`: invisible where light is below 6 until its target is within 4.5 blocks; leaps; darkness on hit |
| `drill_crawler` | body | Own model; drill (breakable, stops its lane rush) and engine; in `war_machines` (`"machine": True`) |
| `legion_foreman` | vindicator | Mid-boss (160 hp): resistance and healing to its crew, calls Tunnelers, shoring slam, rockfall rain below 60% |

- New in `mobkit`: powers `tunnel` (`MobAttacks.tunnel`) and `lurk`, attack shape `behind` (`MobCombos`).
- **Cracked Prop** (`triggers_table`): rockfall where the nearest player stands.
- **Sapper Tunnels** (39 x 7 x 39, y -24 to 12): five rooms joined by timbered drifts (`_drift`), Legion Mines, gas vents,
  cracked props. **Collapsed Mine** (43 x 13 x 33, y -40 to -4): cavern with rail line, rock falls, a gallery up a ladder and the
  Foreman's office (a trial spawner). Both are `group: "tunnels"` (not part of the older "every ruin" advancements), with new
  `tunnel` chests and the `tunnels` war chest (no fixed trophy yet: chat 3).
- Advancements: enter each, `war_ruins/foreman`, `war_ruins/diggers`.
- Not tried by hand: the fights, the tunnel and lurk powers, walking the two structures.

## War Underground: the deep and the Borer (War Ruins IV chat 3)
- **Ruins** (`structures_table.py`): **Deep Foundry** (41 x 14 x 31, y -54 to -40: lava channels, a half-built digger, `foundry_line`
  spawners) and the **Buried Command Complex** (47 x 13 x 47, y -44 to -20, `own_map`: nine rooms, the Borer's dock in the middle). New
  war chests `deep_foundry` and `command`; the `tunnels` chest now gives a trophy and a map scrap.
- **Campaign:** four `command_map_scrap` (War Chests, tunnel chests, the Deep Charge) craft the `command_map`; reading it
  (`Ruins.MAP_READERS`) draws the map to the complex.
- **The Borer** (`enemies_table.py`, `body` base): 520 hp; drill (stops `burrow`), three plates and engine (stops `summon`); the hull takes
  35% while any holds. Burrow, lane rush, ring quake below 66%, rockfall and enrage below 33%. Drops `borer_scale`, `borer_heart`, a trophy.
- **Borer Drill** (`weapons_table`, `names` key): made from `borer_drill_bit`; magic bonus hit, right-click lunges.
  **Deepguard** armour (`armor_sets_table`): explosion and fire resistance; poison, nausea and wither cannot take hold.
- **Deep Charge** (`deep_charge`, `AssaultChargeBlock` tier 5): only starts at y 32 or lower; waves of diggers and the Foreman for 150 s;
  reward `ruins/siege/deep`. Model, recipe, reward, manual and text: `tools/ruins/gen_deep.py`.
- Body cube anim `roll` turns a drill about its front-to-back axis (`spin` is a rotor).
- Not tried by hand: the Borer fight and its pathing, the Deep Charge's difficulty, walking the two structures.

## War in the Air: anti-air kit (War Ruins V chat 1)
- Flyers: entity tag `createevenmorerecipes:flyers` (hand-written file; **chat 2 adds its mobs**, and their loot drops the air salvage). `skywar/SkyWar`: the tag, `flyers()`, the siren's direction message and the `grounded` effect (moves the mob down by hand each tick, so no flight AI beats it).
- New actions (`acts.py`): `("ground", s)`, `("flyers", r, [..])`, `("burst", r, [..])`. Owned turrets take `"only": "#tag"`; they deal x1.5 to a glowing flyer (the Searchlight). Hand-gun shells burst within 2.5 blocks of a flyer.
- Sensor reading `flyers` (Air Raid Siren, range 48). Salvage (`salvaged_rotor`, `_wingcloth`, `_altimeter`, treasure table, from phantom/ghast/blaze/vex) -> War Salvage Bench -> `war_rotor`, `war_canvas`, `war_gyro`.
- Blocks: `flak_turret`, `flak_cannon` (`flak_round`, `net_round`), `harpoon_winch`, `searchlight`, `air_raid_siren`, `barrage_balloon` (trigger block); decor `camouflage_netting`, `gun_pit_boards` (sandbags already existed). Fights not tried by hand.

## War in the Air: the Legion air force (War Ruins V chat 2)
- `scout_kite` (circles, calls paratroopers), `legion_bomber` (passes overhead, drops charges), `gunship_drone` (passes, arrow bursts), `paratrooper` (floats down), `rocket_trooper` (jet hops), `balloon_spotter` (marks you), mid-boss `air_marshal`. Table lines in `enemies_table.py`; the flying ones are in `entity_type/flyers`.
- Body key `"flight"`: `("run", n)` passes, `("circle", n)` orbits (`BodyEntity.fly`; grounded stops it). Powers `bombs`, `strafe`, `spot`, `jet`, `paradrop` (`MobAttacks`).
- `downed_zeppelin`: prefab piece `"wreck"` (`prefabs.py`), Air Marshal in the second drum wave.
- `probe.py` force-loads chunks round its arena so flyers keep ticking. Fights not tried by hand.


## War in the Air: the airfields (War Ruins V chat 3)

- Structures (`PREFABS`): `legion_airfield` (new piece `airfield`: runway, two hangars, control tower; boss waves ending in the Air Marshal), `flak_tower` (piece `tower`), `mooring_mast` (new piece `mast`; its event is `radio_mast`).
- Events: `air_raid_post` (craftable, defend 80 over four waves), `radio_mast` (hold 150 s, champions, affixes, two pacts).
- Flight Map: 4 `flight_map_scrap` (airfield, tower, mast, zeppelin, both events) -> `flight_map`; `Ruins.MAP_READERS` rolls `ruins/flight_map`. It points at the tag `flagship_airfield` = `legion_airfield` (written in `gen_structures.py`): **chat 4 retargets it to the Leviathan airfield**.
- Aviator set (`armor_sets_table.py`): the helmet (Flight Goggles) has a `worn` hook that makes flyers within 48 blocks glow. Armour sets now take `"hooks"` and `"names"`.
- Weapons: Sky Lance (bonus against `#flyers`), Boarding Axe (bonus against `#war_machines`); shapes `lance`, `axe` in `icons_table.py`.

## War in the Air: the flagship (War Ruins V chat 4)

- Structure (`PREFABS`, new piece `flagship` = `airfield` + mast, banners, runway lamps): `leviathan_airfield`, boss waves ending in `sky_leviathan`. The `flagship_airfield` tag (`gen_structures.py`) points the Flight Map at it.
- The Leviathan (`enemies_table.py` body, 700 health): flies runs 14 up; new power `("descend", 3)` (`BodyEntity.flyHeight`): each of its three engines broken brings it a third of the way down to 3, and a harpoon drags it there (it never falls as other flyers do). Gondolas stop its strafing and shells, the bay its bombs.
- Drops: `flagship_cannon` (Leviathan Cannon, `weapons_table.py`), `flagship_plating` (4-6, plus the bay's), `flagship_trophy`.
- From the plating (`owned_table.py`): `skyguard_turret` (flyers only, range 40, grounds them), `escort_drone` (hover).
- Third field manual "War in the Air" (book + salvaged wingcloth, `tools/ruins/gen_deep.py`).

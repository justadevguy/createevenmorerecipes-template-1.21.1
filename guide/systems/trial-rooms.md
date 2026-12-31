# Trial Rooms

The Trial Chambers expansion (plan: `guide/plans/archive/trial-chambers-plan.md`): rooms inside vanilla trial chambers, copper and tuff
themed. Only chambers generated after the update get them.

## How rooms join a chamber
`TRIAL_ROOMS` in `tools/tables/structures_table.py` + `gen_structures.py`; `ruins/TrialRooms` adds each to the vanilla pool
`trial_chambers/hallway` when a server starts (no vanilla file replaced). Vanilla's own chamber pieces weigh 150 each there.
The boot test `everyRuinPlacesWithItsSpawnersAndLoot` places every room and checks its spawners, loot and keys.
All eight appeared in 200 test-generated chambers (chat 1; weights of the big rooms were raised after that run).

- Loadouts with `"reward": "trial"` throw out what vanilla trial spawners do (Trial Keys, consumables), ominous too.
- `b.vault(..., "trial" | "trial_ominous")` is a vanilla vault; a `VAULTS` table named `trial_...` opens with a Trial Key.
- `b.room(..., deck=N)` raises doors and furniture N blocks above the floor (water, pits).

## Rooms (chat 1)

| Id | Weight | What is in it |
|---|---|---|
| `copper_gearworks` | 60 | grate catwalks, four `ruin_press` traps, two spawners, a vault of each kind |
| `flooded_cistern` | 80 | water under bridges, drowned and bogged spawners, two vaults |
| `wind_shaft` | 60 | `ruin_updraft` fans (levitation, then slow falling), ledges, two breeze spawners |
| `gauntlet_arena` | 80 | Gauntlet Lever: four waves |
| `hidden_treasury` | 5 | a side room behind Cracked Tuff Bricks: vault, chest, barrel |
| `trapped_crossing` | 6 | dart slots and spike plates |
| `parkour_hallway` | 8 | stepping stones over magma, a ladder back up |
| `bulb_vault` | 6 | five bulbs to match, bars open by the Bulb Lock |

## Inhabitants and the boss wing (chat 2)

| What | Where it is | Notes |
|---|---|---|
| `copper_sentry`, `rust_crawler`, `gale_shade` | `enemies_table.py`, in the `trial_*` spawner loadouts | copper decor, no new powers |
| `overseer` | arena `overseer` in `structures_table.py` | spawned by a lever, so Dread trials never multiply it |
| `overseer_wing` | `TRIAL_ROOMS`, weight 40 | in 23 of 300 test-generated chambers |

- An arena with `"key": item` takes that item when the lever is pulled (Creative players need none). An abandoned fight drops it back.
- Key: four `overseer_key_fragment` (loot of the chat 1 rooms' chests, the treasury vault, the gauntlet) craft an `overseer_key`.
- Rewards: `overseer_core` (boss drop) makes the `gale_hammer` (`weapons_table.py`, piece `hammer`) and `wind_boots`;
  `copper_shield` is crafted from copper (piece `shield`: any weapons-table set can have one); `gale_flask`, `verdigris_bomb`,
  `copper_tonic` (`gear_table.py`); three trophies; copper and tuff decor (`decor/gen_decor.py`); advancements `trial_rooms/*`.

## Blocks
- `gauntlet_lever` (`ruins/GauntletLeverBlock`): the War Drum's block entity with `per_player` set: every player within 32
  blocks at the win gets their own roll of `ruins/arena/gauntlet` in their inventory. No recipe; hand-placed ones have no waves.
- `bulb_lock` (`ruins/BulbLockBlock`): each copper bulb with a button on it must match the bulb two above; then the iron bars
  within 7 blocks break. Works in any rotation.
- Block art, lang and JEI pages: `tools/ruins/gen_ruins.py`.

## Rooms and rewards (chat 3)

| Id | Weight | What is in it |
|---|---|---|
| `archive` | 40 | book stacks, a gallery up two ladders, both vault kinds, Archivist Trophy in a chest |
| `menagerie` | 40 | four barred pens: two spider nests, two silverfish burrows; Broodkeeper Trophy |
| `forge` | 40 | lava channels, flame vents, furnace banks; Forgehand Trophy |
| `flame_gallery`, `gas_cellar`, `web_tunnel`, `chart_room` | 6, 5, 6, 5 | hallway subrooms |
| `copper_atrium` | 1 (pool `corridor`) | takes vanilla's atrium's place half the time: stairs to a balcony, the way on leaves from up there |

- A piece in pool `corridor` enters by a jigsaw named `atrium` at floor level (`b.jigsaw(cx, 1, 0, "north_up", name="atrium")`
  in a `room` with y 0) and goes on with target `entrance`. Its reliefs are our cog panels, not vanilla's relief pieces.
- **Chamber Chart** (`ruins/chamber_chart` loot table): an exploration map to a trial chamber in chunks nobody has generated, so
  the chamber can hold the new rooms. In chart rooms, Archives, treasuries, ruin camps and (global loot modifiers) village
  cartographers, stronghold libraries, mineshafts and dungeons. It cannot point at one room: the game only locates structures.
- **Overseer's Optic** and **Gale Muzzle** (`guns_table.py` `ATTACHMENTS` with `None` as recipe: loot only): treasury vaults,
  the Overseer's reward, and 10% on vanilla's ominous vault.
- Advancements `trial_rooms/archivist`, `broodkeeper`, `forgehand`, `curator`.
- In 300 test-generated chambers (chat 3) every room appeared: archive 26, menagerie 32, forge 28, overseer_wing 23
  (weight raised to 40), copper_atrium 163.

## Frozen Vaults (chat 1)

The iced-over wing (plan: `guide/plans/archive/frozen-vaults-plan.md`). The **Frost Gate** (`frost_gate`, hallway, weight 80) has three
exits into pools of our own, so the wing is one linked piece under one weight. A `TRIAL_ROOMS` entry whose `pool` has a
namespace goes into that pool (`worldgen/template_pool/frozen_vaults/*.json`, written by `gen_structures.py`), `POOL_FALLBACKS`
says what a pool ends in, and `b.way_on(room, side, pool)` leads into it (side `s`, `e` or `w`). Children are placed only if
they fit, so keep a branch's room no wider than the gate's side (21) or the branches collide.

| Room | Where | What is in it |
|---|---|---|
| `frost_gate` | hallway, 80 | arch of blue ice, two braziers, frost plates, two spawners |
| `glacier_galleries` | south exit | powder snow pit, blue ice stepping stones, icicle drops, a gallery vault |
| `frozen_cistern` | east exit | thin ice over water with one sound path, drowned below |
| `icebound_reliquary` | west exit | two vaults behind Rime Seals; the braziers melt them |
| `frost_alcove` | a branch that does not fit | brazier and barrel |
| `snowdrift_passage`, `ice_bridge` | hallway, 6 each | subrooms that show ice without the gate |

- Blocks (`ruins/FrozenVaults`): `thin_rime_ice` breaks to water 12 ticks after a player steps on it without sneaking;
  `rime_seal` is obsidian-hard ice; `rime_brazier` (flint and steel; crafted from campfire, tuff bricks, Frost Quartz) thaws
  players within 5 blocks each second, and lighting it melts seals within 4 blocks and the seals touching those. A seal put
  beside a brazier that is already lit does not melt.
- Rime Traps are area devices (`ruin_rime_vent`, `ruin_icicle_drop`, `ruin_frost_plate`) with the `("chill", seconds)`
  action: the target is fully frozen (powder snow rules) for that long; leather armour protects.
- Test `theFrozenVaultsGenerateBehindTheirGate` generates (does not place) trial chambers until three hold the whole wing.
  First run: 25 chambers, 7 with a gate, 3 whole.

## Frozen Vaults (chat 2): inhabitants and the Rimewarden

| What | Where it is |
|---|---|
| `rime_husk`, `icebound_sentry`, `frost_weaver`, `sleet_breeze` | `enemies_table.py`, in the frozen rooms' `trial_*` loadouts |
| `frozen_gauntlet` | pool `frozen_vaults/gauntlet`, behind the Glacier Galleries: four waves, `rimebound_trophy` |
| `thaw_puzzle` | pool `frozen_vaults/puzzle`, behind the Frozen Cistern: four `thaw_crystal`s, seal wall, two vaults |
| `rimewarden_hall` | hallway, weight 60: a lever that takes a `rime_key`, six braziers |

- Enemy powers added for them (`mobkit/MobPowers`): `("chill", seconds)` (every hit, shots too), `("web", range, cooldown)`,
  `("nova", range, damage, cooldown)`: after 2 s, everyone in range is hurt and frozen unless a lit Rime Brazier within 5
  blocks shelters them, and that brazier goes out.
- `thaw_crystal` (`ruins/ThawCrystalBlock`): state `order` 1-4; fire in order, shown by the height of the snow drift beside
  each. A wrong one refreezes all and chills. The last one melts Rime Seals within 12 blocks. No block entity.
- Key: four `rime_key_shard` (frozen chests, the gauntlet) craft a `rime_key`. `rimewarden_core` drops from the boss (used by
  the chat 4 deep vault). The hall is a hallway room of its own, not behind the gate, so the boss does not depend on a deep
  jigsaw chain.

## Frozen Vaults (chat 3): gear and loot

| What | Where it is | Notes |
|---|---|---|
| `everfrost_shard` | treasure table (igloo, ancient city ice box) and frozen chests and vaults | the material of everything below; loot only |
| `rimebreaker_hammer` | `weapons_table.py` | `("chill", 5)` on hit (a new weapons-table hit), bonus on fire creatures |
| Rimeweave armour (`rime_*`) | `armor_sets_table.py` | full set: `warm` once a second, so no freezing; boots grip ice |
| `rime_cleats`, `thermal_flask`, `icicle_bomb`, `thaw_tonic` | `gear_table.py` | the flask is a `drink` with a fluid: refilled with Broth, not used up |
| `ginger_snap`, `pepper_pasty`, `ember_dumpling` | `foods_table.py` | tag `warming_foods` (also soups, broth, coffee) |
| `rime_amber`, `frostbound_tablet` | `treasure_table.py` | rare finds |
| `hoar_tile` set, `carved_hoarstone`, `icicle_lamp`, `frosted_grate` | `decor/gen_decor.py` | hoar tile is in the `frost` wall mix |

- Frozen rooms use their own vaults, `VAULTS["trial_frozen"]` and `["trial_frozen_ominous"]` (a name ending `_ominous` takes an
  Ominous Trial Key).
- `ruins/FrostGear`: tag `grips_ice` (cleats, Rimeweave boots) lowers ice to stone friction through `LivingEntityIceGripMixin`;
  a warming food thaws the eater and keeps a player thawed for 30 s.

## Frozen Vaults (chat 4): the deep vault and the second boss

| Room (hallway) | Weight | What is in it |
|---|---|---|
| `buried_engine` | 30 | three `frost_engine_lever`s (`ruins/EngineLeverBlock`: the last pull lights braziers, melts seals within 14), two vaults behind seals |
| `frozen_archive` | 30 | ice-bound stacks, a gallery up a ladder; Chart to the Frozen Vaults in its chests |
| `hoarfrost_barracks` | 30 | bunks, powder snow, a vent, two spawners |
| `deep_vault` | 60 | antechamber, then the Hoarfrost Engine's hall: a lever that takes a `deep_vault_key` |

- Key: `rimewarden_core` + four `rime_key_shard`. Boss `hoarfrost_engine` (`enemies_table.py`, base `walker`): beam, then
  turret and mortar, then nova and sentries. Drops `hoarfrost_heart`, which makes the `hoarfrost_cannon` (`gear_table.py`).
- `ruins/frost_chart` (`gen_structures.py`): a map to an unvisited trial chamber. It cannot aim at the wing: only structures
  can be located.
- Every ominous frozen vault also rolls `ruins/chest/frost_bonus`. The boot test turns each frozen room's spawners Dread.
- Frequency in 300 test-generated chambers: Frost Gate 71, whole wing 28, Rimewarden's Hall 46, Deep Vault 44, the other new
  rooms 24 to 44.

## Drowned Vaults (chat 1): the wing and its rules

The flooded wing (plan: `guide/plans/archive/trial-chambers-3-plan.md`). The **Sluice Gate** (`sluice_gate`, hallway, weight 70) leads into
our pools `drowned_vaults/galleries` (south), `/tide` (east) and `/strongroom` (west). Theme `drowned` in `rooms.py`.

| Room | What is in it |
|---|---|
| `flooded_galleries` | three dry compartments on a deck; tunnels under it are the only way between them; vents, clams, a depth charge, a jet |
| `tide_chamber` | a dry basin: flood it to cross, dive for the Sluice Latch that opens the grate to the way on; a drain lever |
| `sunken_strongroom` | a flooded pit; the Strongroom Lever drops the Sluice Seals and drains it to reach the vaults |
| `drowned_alcove` | a branch that does not fit |
| `leaking_passage`, `grate_bridge` | hallway subrooms, weight 6 |

- **Water never reaches a door:** flooded rooms have `deck=` doors above the water. `gen_structures.py` (`check_sealed`) fails on
  water with air or a tide mark beside or below it.
- **Tides** (`("blocks", ...)` action, `acts/Acts.java`): from `minecraft:water` to `minecraft:light` drains everything connected
  (waterlogged blocks too, up to 4096) and leaves marks; from light to water fills them again. Keep the lever's reach small: it
  only has to touch the basin, and a wider one can reach a neighbouring room's water.
- **Breath:** a Capped Vent (decor) turns into soul sand, and so into a bubble column, when a Vent Lever is pulled.
- Trigger blocks are waterloggable (`b.trigger(..., wet=True)` in a layout). Traps: `ruin_current_jet` (area device),
  `snapping_clam`, `depth_charge` (triggers table). Sluice Seals are a trigger block for its toughness.
- Boot tests `theDrownedVaultsGenerateBehindTheirGate` (first run: 45 chambers, 11 with the gate, 5 with all three branches) and
  `theTideDrainsAndFillsABasin`. Water Breathing skips no lever, seal or grate.
- Chat 3 added the gear to the drowned tables.

## Drowned Vaults (chat 2): inhabitants and the Harbourmaster

| What | Where it is |
|---|---|
| `brine_husk`, `sluice_sentry`, `kelp_weaver`, `riptide_breeze` | `enemies_table.py`, in the drowned loadouts (no new powers) |
| `flooding_gauntlet` | pool `drowned_vaults/gauntlet`, behind the Flooded Galleries: four waves, `sluice_champion_trophy` |
| `valve_puzzle` | pool `drowned_vaults/puzzle`, behind the Tide Chamber: four `tide_valve`s, a seal wall, two vaults |
| `harbourmaster_hall` | hallway, weight 60: a lever that takes a `tide_key` |

- **Rising pit:** an arena with `"tide": N` fills the `light[level=0]` marks from the lever's height up, one more layer each
  wave (N layers at most), within 10 blocks, and drains them when the fight ends (`ruins/WarDrumBlockEntity.tide`). The marks
  must be walled in, and doors stay on a deck above the top layer.
- **Tide Valve** (triggers table, `sequence`): each fills its own glass gauge; open them from the lowest gold mark to the
  highest. A wrong one empties every gauge; the fourth drops the Sluice Seals.
- **Boss:** `drowned_harbourmaster` is a `"base": "body"` enemy. Breaking the lantern stops its summons, the anchor its chain.
- Key: four `tide_key_shard` (drowned chests and vaults, the gauntlet) craft a `tide_key`. `harbourmaster_core` drops from the
  boss; chat 4 makes the second key from it. Advancements `trial_rooms/tide_*`, `drowned_folk`, `sluice_champion`,
  `harbourmaster`.

## Drowned Vaults (chat 3): gear and rewards

| What | Where it is | Notes |
|---|---|---|
| `brine_pearl` | treasure table (shipwreck, underwater ruin) and drowned chests, barrels, vaults | material of the gear; loot only |
| `anchor_flail` | `weapons_table.py` (piece `flail`, new in `gen_weapons.py`) | drags the target toward the wielder and slows |
| Tidewrought armour | `armor_sets_table.py` | full set: Conduit Power, and `ruins/DiveGear` lifts the underwater mining penalty |
| `ballast_boots`, `air_flask`, `depth_bomb`, `breath_tonic` | `gear_table.py` | `air` is a new gear "does" (fills the air bar) |
| `kelp_wrap`, `diver_pasty`, `sea_salt_taffy` | `foods_table.py` | eat hooks: water breathing, dolphin's grace |
| `brine_bricks` and `riveted_prismarine` sets, `porthole_lamp`, `sluice_grate` | `decor/gen_decor.py` | the `drowned` theme of `rooms.py` uses them |
| `trial_drowned_barrel` | `structures_table.py` | the barrels of the wing |

- Ballast Boots (tag `ballast_boots`): in water the wearer sinks, walks at speed, cannot be pushed by jets (knockback
  resistance) or flowing water (`PlayerBallastMixin`). Jumping still climbs slowly; bubble columns still lift.

## Drowned Vaults (chat 4): the deep works and the second boss

| Room (hallway) | Weight | What is in it |
|---|---|---|
| `pump_works` | 40 | flooded basin, three `pump_crank`s on piers: all three drain it and drop the cage seals (two vaults) |
| `sunken_archive` | 40 | stacks, a gallery, Chart to the Drowned Vaults in its chests |
| `divers_barracks` | 30 | bunks, a moon pool with a vent, two spawners |
| `abyssal_lock` | 60 | antechamber, then the lock hall: a lever that takes an `abyssal_key` |

- Key: `harbourmaster_core` + four `tide_key_shard`. Boss `clockwork_leviathan` (`enemies_table.py`, `"base": "body"`):
  harpoon chain, surge pull and ring, rain, summons; break the launcher, screw or horn to stop one. Drops
  `leviathan_heart`, which makes the `harpoon_launcher` (`gear_table.py`, pulls what it hits).
- `ruins/drowned_chart` (`gen_structures.py`); every ominous drowned vault also rolls `ruins/chest/drowned_bonus`.
- The boot test turns every drowned room's spawners Dread. 50 test chambers (before pump_works and sunken_archive went
  from weight 30 to 40): Abyssal Lock 4, barracks 8, pump works 3, archive 1.

## Ember Foundry (chat 1): the wing and its rules

The molten wing (plan: `guide/plans/archive/trial-chambers-4-plan.md`). The **Furnace Gate** (`furnace_gate`, hallway, weight 70) leads into
our pools `ember_foundry/galleries` (south), `/dampers` (east) and `/store` (west). Theme `ember` in `rooms.py`.

| Room | What is in it |
|---|---|
| `slag_galleries` | a lava lake crossed on a zigzag of solid slag; Cracking Crust short cuts, a flame jet, a slag drop, a ladder out |
| `damper_hall` | two Damper Levers drain the channel, turn the flame jets to stone and drop the Cinder Seals |
| `sealed_melt_store` | two Cooling Valves (one past the melt) drop the seals, cool the magma floor and drain the melt |
| `ember_alcove` | a branch that does not fit |
| `overflow_passage`, `chain_bridge` | hallway subrooms, weight 6 |

- **Lava** is sealed inside its piece like water (`check_sealed` covers both). A `("blocks", "minecraft:lava", "minecraft:light", n)`
  action drains it, flowing lava too, up to 256 blocks; do **not** drain to air (`destroyBlock` keeps the fluid). Test
  `theDampersDrainALavaChannel`.
- Traps: `ruin_flame_jet`, `ruin_slag_drop` (area devices), `cracking_crust` (trigger; connected crust falls together, so keep the
  patches apart). The **Foundry Bellows** give 20 s of Fire Resistance (30 s cooldown); it skips no lever or seal.
- Boot test `theEmberFoundryGeneratesBehindItsGate` (first run: 60 chambers, 5 with the gate, 3 with all three branches).
- Loot is `trial_ember*` in `structures_table.py`; chat 3 adds the gear to it.

## Ember Foundry (chat 2): inhabitants and the Forgemaster

| What | Where it is |
|---|---|
| `cinder_husk`, `forge_sentry`, `soot_weaver`, `ember_breeze` | `enemies_table.py`, in the ember loadouts; all `("resist", "fire", 0.0)` (lava and magma) |
| `overheat_yard` | pool `ember_foundry/gauntlet`, behind the Slag Galleries: the **Overheating Boiler** (`events_table.py`, hold 90 s) |
| `mould_floor` | pool `ember_foundry/puzzle`, behind the Damper Hall: four `casting_ladle`s, a seal wall, two vaults |
| `forgemaster_hall` | hallway, weight 60: a lever that takes a `furnace_key` |

- **Boiler:** `start` turns the gilded blackstone plates within 9 blocks into magma, `win` / `lose` turn them back; each wave is a
  burst of `magic` heat (Fire Resistance does not help).
- **Casting Ladle** (triggers table, `sequence`): pours lava into its mould (`light[level=0]` cells sunk in the floor, 1-4 long);
  fill from the shortest. A wrong one drains them all. A ladle's 3-block reach must not touch another mould.
- **Boss:** `forgemaster` is a `"base": "body"` enemy. Breaking the bellows stops its summons, the maul its slam.
- Key: four `furnace_key_shard` (ember chests and vaults, the boiler) craft a `furnace_key`. `forgemaster_core` drops from the
  boss; chat 4 makes the second key from it. Advancements `trial_rooms/ember_*`, `overheat`, `forgemaster`.

## Ember Foundry (chat 3): gear and rewards

| What | Where it is | Notes |
|---|---|---|
| `forge_ember` | treasure table (nether fortress, bastion, ruined portal), ember chests and vaults | material of the gear; loot only |
| Slag Maul (`slag_hammer`) | `weapons_table.py` | sets alight; a hit now and then slams (knock up, damage, fire) |
| Foundry armour | `armor_sets_table.py` | 80% less fire and lava damage with all four; not `magic` heat bursts |
| `ember_tongs`, `quench_flask`, `quench_bomb`, `coal_tonic` | `gear_table.py` | tongs pull and burn in a line; the flask holds water (4 drinks) |
| `forge_flatbread`, `cinder_skewer`, `furnace_toffee` | `foods_table.py` | eat hooks: fire resistance, strength, haste |
| `ember_brick` and `foundry_plating` sets, `foundry_grate`, `furnace_lamp` | `decor/gen_decor.py` | the `ember` theme of `rooms.py` uses the bricks, plating and lamp |

## Ember Foundry (chat 4): the deep works and the Crucible Engine

| What | Where it is | Notes |
|---|---|---|
| `ore_hoist` | pool `ember_foundry/hoist`, behind the Overheating Yard | two Hoist Cranks lift the Hoist Cages |
| `pattern_loft` | pool `ember_foundry/loft`, behind the hoist | a ladder to a loft with a chest and a vault |
| `stokers_barracks` | hallway, weight 6 | a spawner among the bunks |
| `crucible_antechamber` | hallway, weight 45 | two damper levers drop the seals; leads into `crucible` |
| `crucible_hall` | pool `ember_foundry/crucible` | lever that takes a `crucible_key` |

- **Crucible Key:** three `furnace_key_shard` and a `forgemaster_core`. **Crucible Engine** (`crucible_engine`, 520 health): slam and
  molten pours (mortar), then a ring shockwave with husks, then rain with breezes. Break the furnace (stops the summons) and the
  spout (stops the pours). Drops `crucible_heart`, used for the **Slag Launcher** (lava-fuelled, 14 block line).
- **Vanilla chambers** (loot modifiers, no vanilla file replaced): `ember_idol`, `stoker_medal`, `forge_ember`, key shards, the
  Chart to the Ember Foundry (`EMBER_CHART`) and `ruins/ember_ominous_bonus` in ominous vaults.

## Not tried in a game
The fights, the fan lift, the jumps, the puzzle by hand, and finding the rooms in a fresh world. The new rooms were only seen in top-down pictures. Frozen Vaults: walking the thin ice, the stepping stones, the
brazier and seals, the traps' feel, the Rimewarden fight and the Thaw Puzzle were not tried by hand. Chat 3: walking on ice with cleats, drinking the flask, eating a warming food and the new vault loot were not tried by hand. Chat 4: the engine levers, the
Hoarfrost Engine fight and the cannon were not tried by hand. Drowned Vaults chat 1: the levers, swimming the tunnels, the vents and the traps were not tried by hand. Drowned Vaults chat 2: the rising pit in a real fight, the valves by hand and the Harbourmaster fight were not tried by hand. Drowned Vaults chat 4: the cranks by hand, the Leviathan fight and the harpoon were not tried by hand (the drain was checked with a temporary test). Ember Foundry chat 3: the maul's slam, the armour, the tongs, flask and bombs and the new loot were not tried by hand.

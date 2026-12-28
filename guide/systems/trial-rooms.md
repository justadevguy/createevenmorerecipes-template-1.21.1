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

## Not tried in a game
The fights, the fan lift, the jumps, the puzzle by hand, and finding the rooms in a fresh world. The new rooms were only seen in top-down pictures.

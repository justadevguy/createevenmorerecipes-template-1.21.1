# Dread (purple) trials

A third trial difficulty above ominous. Plan: `guide/plans/archive/purple-trials-plan.md`. Java: `dread/`; art, models, loot and text:
`tools/dread/gen_dread.py`, the structure by `tools/dread/gen_sanctum.py`; the key, trophies, plinth, vault parts, scenes and
advancements are table lines.

## Start

Bottle of Dread (Ominous Bottle + Ominous Trial Key, shapeless) gives the **Dread Omen** for 30 minutes (`Dread.OMEN`).
`DreadMobs.onPlayerTick` (every 10 ticks, `DreadSwap.around`) looks only at the block entities of the 3x3 chunks around a player
with the omen or a Dread Key.

## Spawner swap

`DreadSpawnerBlock` / `DreadVaultBlock` extend the vanilla blocks and are added to the vanilla block entity types
(`BlockEntityTypeAddBlocksEvent`), so vanilla's spawner states, rewards, vault logic and renderers run unchanged. No mixins.
The replaced block's NBT is the `dread_original` attachment. The Dread spawner is always `ominous=true`; when vanilla clears that at
the end of the cooldown, the original comes back. A Dread spawner or vault with no original (placed by a structure) stays purple.
An ominous vault turns purple within 8 blocks of a key holder and back beyond 10; who looted the Dread one is kept on the vanilla
vault (`dread_vault_memory`).

## The fight

`DreadWaves.harden`: from the ominous config, total mobs x1.5 + 2, +1 at a time, +1 total per extra player, armor (plus weapon
where the old spawner gave one), `loot_table/dread/hazards` as the ominous item drops (purple lingering potions) and
`dread/spawner_reward` as the ejected loot.

`DreadMobs` (on `FinalizeSpawnEvent` from a Dread spawner): +30% health, +20% damage, one modifier (`DreadModifier`): shielded
(cancels 3 hits), explosive (power 2, no block damage), swift (+35% speed), vampiric (heals half its damage), splitting (two
half-health copies, not tracked by the spawner). Mob number `total / 2 + 1` is the champion: 4x health, +60% damage, 1.25x size,
two modifiers, boss bar within 40 blocks, drops a Dread Key.

## Harder Omens, pacts and sigils (Dread Trials II chat 1)

- **Omen II and III:** `bottle_of_dread_2` / `_3` (effect amplifier 1 / 2). `DreadSwap` passes the level to `DreadWaves.harden`
  (more mobs, `spawner_reward_2` / `_3`) and saves it as `dread_level` in the spawner's `dread_original`. Every mob gets two
  modifiers from II; the champion three at III.
- **Elites:** `dread_stalker`, `dread_arbalist`, `dread_brute` (`enemies_table.py`) join every Dread wave and the Sanctum spawners.
- **Champion types** (`DreadFight.ATTACKS`): Reaver (cone), Hexer (marked circle), Gaoler (line that drags in), run by `MobCombos`.
  `DreadFight` also ticks the five newer modifiers: frost, blinking, summoner, thorned, chaining.
- **Events** (`DreadEvents`): at half the wave (again near the end at III) darkness, evoker fangs, or a ring closing from 12 to 4 blocks.
- **Pacts** (`DreadAltarBlock`, `DreadPacts`): Frailty (bone), Wrath (blaze powder), Famine (rotten flesh), Lead (chain), in the
  `dread_pacts` player attachment (lost on death). A Dread Vault that takes a key pays one `dread/pact_bonus` roll for each pact
  held through 6 Dread kills, plus the Omen level proven by 6 kills, then clears both.
- **Sigils** (`DreadSigils`, `tools/dread/sigils.py`): loot only; one per Dreadite piece as the `sigil` data component. The effects
  are item hooks under `sigil:<name>` (run `item_hooks.py`). The Sigil Anvil (`devices_table.py`) fits one, and takes it out of
  a piece put in with no sigil waiting.

## Dread Spire and Sovereign (Dread Trials II chat 2)

- **Spire** (`structures_table.py`, `spire`): surface, 27x48x27, spacing 72; six floors joined by ladders on alternating walls:
  Dread spawners (`"reward": "dread"` loadouts place `dread_trial_spawner`), traps, the rune puzzle (four `dread_rune` in the
  order their lanterns count; `done` removes the `dread_grate` cage round the ladder), the **Chain Warden**, a high hall with a
  Dread vault, and the **Dread Sovereign**. The grates can be mined, as any block of the tower can.
- **Shrines** (`dread_shrine`): small surface structures whose chest always holds a **Spire Chart** (`DreadChartItem`).
- **Bosses**: `enemies_table.py` entries called by a `dread_seal` (`DreadSealBlockEntity`, a war drum with no ruin
  advancement), 30 minute rest. The Sovereign's seal takes a Dread Key. It is the first `"base": "body"` boss: two shoulder
  shards break off (they stop its hook / its summons); phases at 2/3 and 1/3.
- **Dread Gauntlet** (`DreadGauntletBlockEntity`): in the Sanctum's new south wing (`gen_sanctum.py`, template now 29x11x48,
  newly generated Sanctums only; the doorway from the hall is the wing's entrance). Endless rounds of six waves; modifiers grow
  by a quarter of the round plus the Omen level, a champion every fifth. Rounds 5, 10, 15, 20 pay `dread/gauntlet_milestone`
  once per player (`dread_gauntlet_record` attachment, kept on death). Its mobs drop no items or experience.
- **Dread Monitor** (`dread_monitor`, craftable): round, the nearest player's best score and pacts; on use, or as a Display
  Link source. It looks for a Gauntlet within 16 blocks only when asked.
- Art, recipe, milestone loot and text: `tools/dread/gen_spire.py`. Ponder scenes: `scenes_table.py`.

## Dread Rift, echoes, relics and allies (Dread Trials II chat 3)

- **Rift** (`structures_table.py`, `dread_rift`, 45x24x21, y -50..-20, spacing 56): two ledges over a lava cleft, two cracked
  bridges (`rift_crust`, gives way underfoot), `rift_vent` (wither cloud), ruin flame vents and dart slots, Dread spawners,
  chests (`rift`), a Dread vault and a `dread_seal` for the **Ascended Guardian** (takes a Dread Key). Found with a **Rift
  Chart** (`DreadChartItem`, in Spire and shrine chests).
- **Echoes** (`triggers_table.py`): `warlord_echo`, `rimewarden_echo`, `arch_echo`, crafted from the old boss's trophy, a
  Dread Key and a Dreadite Shard; used once, each calls its Dread version (`enemies_table.py`). Their loot holds no
  Dreadite, so an echo cannot pay for itself.
- **Rift Heart** (loot only: Rift chests, the Ascended Guardian, Dread bosses) crafts the relics (`rift_step_relic`,
  `warding_relic`, `soul_relic`, `dread_blade`: `gear_table.py`), the Dread Sentry and Soul Wisp (`owned_table.py`) and the
  Dreadite Wings.
- **Weapons**: Dread Scythe (new `"scythe"` piece of `weapons_table.py`) and Dread Shield.
- Not done: no Ponder scene (none of these are machines); no spawn egg is needed beyond the generated ones.

## Dread TaCZ, wards, bounties and Codex (Dread Trials II chat 4)

- **Third gun:** Dread Repeater (ump45) with `dread_45acp` (`gen_dread_guns.py`, also in the vault loot and `DreadGunEvents`).
- **Dreadtip rounds** for every caliber (`special_ammo_table.py`): wither 4 s, +10% armour ignore; needs a Dreadite nugget.
- **Champion attachments** (loot only, `dread/champion_drop`, 1 in 4 champions): Reaver's Bayonet, Hexer's Eye, Gaoler's Muzzle.
- **Stronger wards** (`DreadWardItem.Kind`): Greater (all modifiers), Wide (one from each Dread mob within 8), Binding (one, plus a 6 s hold).
- **Trophies:** Warden Shackle, Sovereign Crown, Ascended Halo (boss loot). **Bounties:** five `bounty_*` contracts.
- **Decor:** Sovereign Bricks set, Gilded Dreadstone, Sovereign Pillar, Lamp and Railing (`gen_decor.py`).
- **Dread Codex:** a vanilla written book (book + Dread Ward), pages `dread.codex.N`, recipe and text from `gen_dread.py`.
- Ponder for the Gauntlet and Monitor is in `scenes_table.py`. The Codex has no advancement (written books share one id).

## Dread Sanctum

A single-template jigsaw structure (29x11x48, the hall and the Gauntlet wing; buried at y -40..-20, trial chamber biomes, spacing 48 chunks, kept 6 chunks from
trial chambers): four Dread spawners (config written by `gen_sanctum.py`, no original, so they stay purple and restart their champion
count after each cooldown), two Dread vaults, three chests (`dread/sanctum_chest`) and the **Dread Guardian**. No entrance: players
dig in. The **Dread Chart** (Ominous Trial Key + Map, or the Dread spawner's reward) turns into an explorer map to the nearest one.

`DreadGuardian` (a `WitherSkeleton` subclass with its own entity type and purple skin): 300 health, 9 attack, boss bar, slam every
6 s (6 damage + Wither within 6 blocks), three modified skeletons at 2/3 and 1/3 health. Drops (`loot_table/entities/dread_guardian`):
Guardian Skull, 2-3 Dread Keys, two vault parts.

## Vault rewards

Loot-only fittings (Dread Rotor, Dread Catalyst) and upgrades (Dread Gearset, Dread Lens): table entries without `craft`. Trophies
(`#createevenmorerecipes:dread_trophies`): Guardian Skull, Champion Sigil, Sanctum Idol; the Dread Plinth shows one.
Decor: `dreadstone`, `dread_bricks` sets, chiseled, pillar, lantern, grate (`gen_decor.py`).

## Dreadite (chat 3)

`dreadite_shard` is loot only (vault: 2-4 each open, Guardian: 6-10); four craft a Dreadite Ingot, and no recipe makes more
(`check_progression.py` counts the shard as a natural source). The metal and its building blocks are a `metals_table.py` line,
the armor set (magic damage -60%, no wither or darkness) an `armor_sets_table.py` line. Tools (netherite level, 2400 uses, the
sword withers) and the `DreadWardItem` are in `dread/`; the Ward takes one random modifier off the Dread mob it is used on.

TaCZ (`tools/dread/gen_dread_guns.py`, run after `gen_frontline.py`): Dread Longrifle (m700) and Dread Scattergun (m870), each
with its own round (`dread_30_06`, `dread_12g`, also in the vault loot), and the Dread Scope, Suppressor and Choke.
`DreadGunEvents`: anything the two guns hit withers for 4 s.

## Limits

Spawners and vaults on Sable sub-levels are not found by the chunk lookup.

## Incursion: waygate, tears, beacon (Dread Trials III chat 1)

- **Gatehouse** (`PREFABS` piece `gatehouse`): the `dread_waygate` in its arch (`DreadWaygateBlock`/`Entity`, the only new
  Java) takes you to the nearest Dread Sanctum. On first use it loads the Sanctum's chunks, sets a return gate on a free
  floor spot of the structure piece (not the start's grown box) far from the spawners, and both gates remember each other.
- **Rift Tear** (hold 90 s, in the `crater` piece) and **Dread Beacon** (crafted, defend; four waves) are lines of
  `events_table.py`. Neither pays Dreadite, sigils or relics.
- **Camp** (Rift Marshal) and **Watch Tower** (Tear Caller) are `PREFABS`; the new `"traps"` key puts trigger blocks on the
  floor. Sapper, Howler, Priest, Hound and three champions are `enemies_table.py` lines.
- **Dread Snare**, **Dread Pyre** and **Ward Brazier** are `triggers_table.py` lines. **Dread Splinter**, **Howler Horn**
  and **Hollow Idol** are `treasure_table.py` salvage (loot only).

## The arsenal (Dread Trials III chat 2)

- **Defenders** (`owned_table.py`): Dread Arbalest (long range), Dread Pylon (hits all nearby), Sworn Revenant (posted guard).
- **Dread Mine** (goes off once, under hostile mobs only) and **Dread Wire** (`triggers_table.py`).
- **Weapons**: Gloam Glaive and Flail (`weapons_table.py`); throwing knife, Death Charm, Banishing Horn, Shadow Cloak,
  Banishing Bomb and Binding Ward (`gear_table.py`); **Nightveil** armour (`armor_sets_table.py`).
- **Sigils** Ruin, Thorns and Lantern (`dread/sigils.py`, names also in `DreadSigils`). `gen_dread.py` weighs loot pools so
  more sigil kinds do not mean more sigils.
- **TaCZ**: Dreadnight Scope, Banisher's Brake, Gloam Bayonet (`gun_mods_table.py`); Gloam Line Rifle and Banisher Carbine
  skins (`guns_table.py`). All need Dreadite; none gives it back.

## The home front (Dread Trials III chat 3)

- **Warding Herb** (`crops_table.py` bush; wild in forests, traded) and four foods with eat hooks (`foods_table.py`): Warding
  Bread, Warding Broth, Hallow Biscuit, Warded Jerky. None gives metal or Dreadite.
- **Warded Hound** (`owned_table.py` walker), mended with Warded Jerky.
- **Dread Siege Horn** (`sieges_table.py`): five waves of incursion mobs; the reward holds no Dreadite, sigils or relics.
- **Freight Office**: splinter, howler horn, idol and warding orders plus three decoration offers (`contracts_table.py`).
- **Charts**: Gatehouse Chart and Incursion Chart (`DreadChartItem` lines in `DreadSpire`, art and tags in `gen_spire.py`,
  trades and loot via `SPARES`). The Bastion's chart comes with the Bastion in chat 4.
- **Trial chambers**: `dread_breach` and `dread_reliquary` hallway rooms (end of `structures_table.py`, `TRIAL_ROOMS`).
- **Loot only**, from the reliquary's vault: Dread Flywheel and Bearing (upgrades), Dread Whetstone and Ram (fittings).

## The Hollow King (Dread Trials III chat 4)

- **Dread Bastion** (`dread_bastion` in `structures_table.py`, 47 x 32 x 47, surface, `own_map`): walls and gate, the siege stone in
  the yard, the Hollow Steward's hall west and the Hollow Executioner's east (war drums, no key), and a keep: trap floor
  (Hollow Maws, vents, darts), candle floor (four Hollow Candles in order open the Hollow Bars) and the throne.
- **Hollow King**: the throne's seal takes a **Hollow Key** (Steward Seal + Executioner Edge + Dread Key). Weak points: crown
  (summons), one hand each (drag, quake); phases at 75, 50 and 25 %. His Dreadite (6-10, arena 2-4) stays below the Sovereign's.
- **Bastion Siege Stone** (`events_table.py`, endless): milestones every 5th round, `"once": True`, so each round pays a player
  only the first time (kept in persisted player data). Pacts (Howler Horn, Hollow Idol, Dread Splinter) add rolls. No Dreadite,
  sigils or relics.
- Also: Hollow Stone decor set, Dread Codex II (book + splinter), **Bastion Chart** (camps, watch towers, cartographers).

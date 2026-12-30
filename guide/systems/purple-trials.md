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

## Dread Sanctum

A single-template jigsaw structure (29x11x29, buried at y -40..-20, trial chamber biomes, spacing 48 chunks, kept 6 chunks from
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

# Dread (purple) trials

A third trial difficulty above ominous. Plan: `guide/plans/purple-trials-plan.md`. Java: `dread/`; art, models, loot and text:
`tools/dread/gen_dread.py`; the key, the bottle recipe and the advancements are table lines.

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

## Limits

Spawners and vaults on Sable sub-levels are not found by the chunk lookup.

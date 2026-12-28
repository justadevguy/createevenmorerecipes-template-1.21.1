# Bad Omen: renewable Ominous Bottles

Plan: `guide/plans/bad-omen-plan.md` (chat 1 built: making the omen; chat 2: using it). Everything is table content; the only Java is the
`raiders` farm work.

## Chat 1: making the omen (built)

- **Gloomroot** (`crops_table.py`): wild near pillager outposts (`#minecraft:has_structure/pillager_outpost`), or bought from a wandering
  trader; seeds also join tall grass drops like every crop. Milled into 2 Gloom Pulp (+25% a third).
- **Omen Focus** (Precision Mechanism + 4 amethyst shards, `items_table.py`): heated mixing of 4 pulp + 500 mB water + Focus gives 250 mB
  Omen Extract; the Focus comes back 95% of the time.
- **Levels** (`recipes_table.py`): Centrifuge 400 mB of level n into 250 mB of level n+1 (`omen_extract`, `dark_`, `deep_`, `grim_`,
  `dire_omen_extract`). The Centrifuge is Thermal gated, which is what gates levels II-V.
- **Filling:** a Spout turns a Glass Bottle + 250 mB into `minecraft:ominous_bottle` with `ominous_bottle_amplifier` 0-4. Nothing turns a
  bottle back into extract (no loops). Vanilla drops are untouched.
- **Omen Collector** (`farm_table.py`, works `raiders`): pillagers, vindicators, evokers and illusioners in reach give 1 Omen Essence each
  every 2400 ticks, a raid captain 4. Mobs are not hurt. Compressed and Supercompressed come with the farm table.
- **Essence shortcut:** heated mixing with a Tempered Omen Focus (Thermal Mechanism, `items_table.py`, `gate: thermal`; 95% returned):
  250 mB level I + 2 essence = level III; 250 mB level III + 4 essence = level V.
- Advancements `omen/*`, Ponder `omen_line` (`scenes_table.py`) and the farm table's collector scene, JEI info on the items and fluids.

## For chat 2

Level of a held bottle: `DataComponents.OMINOUS_BOTTLE_AMPLIFIER`. The Bottle of Dread still needs an Ominous Trial Key.

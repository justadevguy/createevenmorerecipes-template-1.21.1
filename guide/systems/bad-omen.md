# Bad Omen: renewable Ominous Bottles

Plan: `guide/plans/archive/bad-omen-plan.md` (chat 1: making the omen; chat 2: using it). Content is table lines; the Java is the `raiders`
farm work, the censer's omen, the two omen readings and the drink and cure kinds of gear.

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

## Chat 2: using the omen (built)

- **Omen Censer** (`area_devices_table.py`, `("omen", 600)`; Compressed too): 6 blocks around, only with a redstone signal, 100 mB a gift
  from `#createevenmorerecipes:omen_extracts`. The extract sets the level (I-V). Players who already have a Raid or Trial Omen are skipped,
  and nothing is used when nobody needs it (`AreaDeviceBlockEntity.giveOmen`).
- **Omen Sensor** (`sensors_table.py`, reads `omen`): 3 a level of the strongest Bad, Raid or Trial Omen within 16 blocks. Display Link:
  player omens or raid waves (`workshop/sensor/OmenReadout`).
- **Raid Siren** (reads `raid`): signal while a raid runs where it stands, raid horn when it starts.
- **Flasks and drinks** (`gear_table.py`): Omen Flask (I) and Dire Omen Flask (V), thrown, 100 minutes like a drunk bottle; Lingering Omen Tonic (I, 10
  hours); Omen Antidote takes off Bad, Raid and Trial Omen. New gear kind `"drink"`, action `"cure"` and option `"self"` (a thrown item
  hits its thrower; also set on the older "you and everyone near" flasks, which did not).
- **Decor** (`gen_decor.py`): Ominous Masonry and Tile sets, chiseled block, column, lantern, bars, idol.

Level of a held bottle: `DataComponents.OMINOUS_BOTTLE_AMPLIFIER`. The Bottle of Dread still needs an Ominous Trial Key.

NOT done: nothing seen or played in game (raid detection, censer, drinks).

# Hardware: part storage blocks

17 decorative storage blocks, 9 parts <-> 1 block (crafting both ways). Package `hardware/storage/` (holder `HardwareStorage`, client stub `storage/client/StorageClient`). Textures in `textures/block/hardware_storage/` (`<id>_side|_top|_bottom|_end.png`, all opaque, no render type).

## Blocks

| Block id | Part (9 <-> 1) | Shape | Tool | Textures |
|---|---|---|---|---|
| `iron_nail_keg` | `iron_nails` | plain (`cube_bottom_top`) | axe | side, top, bottom |
| `bronze_rivet_keg` | `bronze_rivets` | plain | axe | side, top, bottom |
| `steel_bolt_keg` | `steel_bolts` | plain | axe | side, top, bottom |
| `copper_wire_spool` | `copper_wire` | pillar | axe | side, end |
| `gold_wire_spool` | `gold_wire` | pillar | axe | side, end |
| `steel_wire_spool` | `steel_wire` | pillar | axe | side, end |
| `iron_rod_bundle` | `iron_rod` | pillar | pickaxe | side, end |
| `bronze_rod_bundle` | `bronze_rod` | pillar | pickaxe | side, end |
| `steel_rod_bundle` | `steel_rod` | pillar | pickaxe | side, end |
| `blazesteel_rod_bundle` | `blazesteel_rod` | pillar | pickaxe | side, end |
| `iron_gear_crate` | `iron_gear` | plain (`cube_column`) | axe | side, top |
| `bronze_gear_crate` | `bronze_gear` | plain | axe | side, top |
| `steel_gear_crate` | `steel_gear` | plain | axe | side, top |
| `hardened_steel_gear_crate` | `hardened_steel_gear` | plain | axe | side, top |
| `brass_gear_crate` | `brass_gear` | plain | axe | side, top |
| `iron_spring_crate` | `iron_spring` | plain | axe | side, top |
| `steel_spring_crate` | `steel_spring` | plain | axe | side, top |

Kegs use `minecraft:block/cube_bottom_top` (`top`, `bottom`, `side`). Crates use `minecraft:block/cube_column` with `end` = `_top`. Pillars use `cube_column` (`<id>.json`) and `cube_column_horizontal` (`<id>_horizontal.json`), `end` = `_end`, `side` = `_side`.

## Properties

- Wooden (kegs, spools, crates): `mapColor(WOOD)`, `strength(2.0f)`, `SoundType.WOOD`.
- Rod bundles: `mapColor(METAL)`, `strength(5.0f, 6.0f)`, `SoundType.METAL`, `requiresCorrectToolForDrops()` (pickaxe tag).
- Blazesteel rod bundle item: `fireResistant()`.

## Classes

- `HardwareStorage`: `plain(...)` (Block + `registerSimpleBlockItem`) and `pillar(...)` (`RotatedPillarBlock` + `BlockItem`, optional fire resistance). Each adds its item to `ITEMS_IN_ORDER`; `tabItems()` returns them in table order. Blocks are public static fields.
- Nothing else is hooked: `Hardware` already calls `HardwareStorage.init()/register/commonSetup/registerCapabilities/tabItems`.

## Data

- Blockstates `assets/createevenmorerecipes/blockstates/<id>.json`: plain = one `""` variant; pillars = vanilla log shape (`axis=y`, `axis=z` with `x: 90`, `axis=x` with `x: 90, y: 90`).
- Item models `models/item/<id>.json` parent the block model.
- Loot tables `data/createevenmorerecipes/loot_table/blocks/<id>.json` drop the block itself.
- Mineable tags: the 13 axe blocks in `mineable/axe.json`, the 4 rod bundles in `mineable/pickaxe.json`.
- Recipes in `data/createevenmorerecipes/recipe/crafting/hardware/storage/`: `<id>.json` (shaped `###` x3 of the part -> 1 block) and `<id>_unpack.json` (shapeless 1 block -> 9 parts). Both use category `building`.
- Lang: `block.createevenmorerecipes.<id>` names and `block.createevenmorerecipes.<id>.tooltip.summary` ("Stores _9 <parts>_ in one block.") right after `item.createevenmorerecipes.steel_spring.tooltip.summary`.

## Notes

- These recipes are hand-written. `tools/hardware/gen_hardware_recipes.py` does not own `recipe/crafting/hardware/storage/` yet; if it is later made to own the `hardware/` recipe dirs, move this generation into it, or the storage files will be overwritten or left stale.
- Storage blocks are decorative; they add no route for metal (the parts are already costed by Fabrication). Unpacking gives back exactly the 9 parts that were packed, so there is no loop gain.

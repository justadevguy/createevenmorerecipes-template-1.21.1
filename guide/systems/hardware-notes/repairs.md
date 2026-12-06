# Hardware: repairs (Dies, Hobs, Meshes)

## What changed

The Trip Hammer already repairs an item on its Trip Anvil whenever `Item#isValidRepairItem(toRepair, supply)` accepts the supply (`workshop/trip_hammer/HammerHeads.anvilJob`, `REPAIR`): each strike uses one material and restores a quarter of max durability. The 14 tools below were plain `Item`s whose default `isValidRepairItem` is false, so they could not be repaired. They now override it and accept their part.

## Table (tool -> repair material)

| Tool | Repair material |
|---|---|
| `frame_die`, `plate_die`, `rail_die`, `shell_die` | `iron_offcuts` |
| `iron_hob` | `iron_offcuts` |
| `bronze_hob` | `bronze_rivets` |
| `steel_hob` | `steel_bolts` |
| `blazesteel_hob` | `blazesteel_rod` |
| `string_mesh` | `minecraft:string` |
| `netting_mesh` | `netting` |
| `iron_mesh` | `iron_nails` |
| `bronze_mesh` | `bronze_rivets` |
| `steel_mesh` | `steel_wire` |
| `blazesteel_mesh` | `blazesteel_rod` |

All 14 tool ids and all material ids exist in `lang/en_us.json`.

## Classes

- `hardware/HardwareRepairs`: the map (private), `isRepairMaterial(ItemStack tool, ItemStack material)`, and `all()` (unmodifiable, used by JEI).
- `fabrication/stamping/DieItem` (new): used by `StampingPresses.die(...)`.
- `fabrication/hobber/HobItem` (new): used by `GearHobbers.hob(...)`.
- `workshop/sifter/MeshItem` (new): used by `Sifters.mesh(...)` and the Blazesteel Mesh registration.

Each class only overrides `isValidRepairItem` (`HardwareRepairs.isRepairMaterial(...) || super...`). Durability, fire resistance and every other property are unchanged.

## JEI

`compat/jei/HardwareJEI.registerRecipes` adds one `addItemStackInfo` page over the 14 tools with `createevenmorerecipes.info.hardware.repair`. The text is generic (no `%s`), so no argument is passed.

## Lang

`createevenmorerecipes.info.hardware.repair`, one block right after `item.createevenmorerecipes.copper_wire.tooltip.summary`.

# Machine Upgrades (Hardware, Wave 1 E)

Package `hardware/upgrade/`: `MachineUpgrades` (holder, six items, the right-click event), `MachineUpgradeItem` (kind + numbers), `MachineUpgradeState` (per-machine list, factors, Loader, NBT, goggles). Generator `tools/hardware/gen_upgrade_textures.py` (textures + item models; a rerun leaves `git status` clean).

## Numbers (copied by hand into lang `item.*.tooltip.*` and `info.hardware.upgrade.*`)
| item | kind | effect |
|---|---|---|
| bronze_bearing_kit | BEARING | stress x0.85 |
| steel_bearing_kit | BEARING | stress x0.70 |
| steel_gearset | GEARSET | speed x1.5, stress x1.25 |
| hardened_gearset | GEARSET | speed x2.0, stress x1.25 |
| spring_loader | LOADER | every 8 ticks pushes up to 16 items from the output slots into the handler on the stored face |
| advanced_spring_loader | LOADER | pushes up to 64, and pulls up to 16 per 8 ticks from the handler on the opposite face into the inputs |

## Design
- `WorkshopMachineBlockEntity` has `public final MachineUpgradeState upgrades` and small hooks: `tick` (`upgrades.serverTick()`, progress step `* upgrades.speedFactor()` on top of `speedMultiplier()`), `write`/`read` (NBT list `Upgrades`, also in client packets), `destroy` (drops), goggles (one line per upgrade), `calculateStressApplied()` override (`super * stressFactor`) and `onUpgradesChanged()`.
- **Stress update**: `onUpgradesChanged()` calls `getOrCreateNetwork().updateStressFor(this, calculateStressApplied())` when the machine has a network (what Create's `GeneratingKineticBlockEntity` does); `lastStressApplied` is set so saves and goggles agree.
- **Fitting** is a `PlayerInteractEvent.RightClickBlock` listener at HIGH priority (registered in `MachineUpgrades.register`), so it beats every machine's own `useItemOn` (Hobber Hob, Sifter mesh, fluid containers) for upgrade items only. Not sneaking. The clicked face is the Loader's face. Refusals (full, duplicate kind) show an action-bar message. A normal machine holds 1 upgrade, a Compressed one 2 of different kinds (BEARING / GEARSET / LOADER).
- **Removal**: sneak + empty main hand takes the last upgrade back first (before the Sifter's mesh / Hobber's Hob sneak-click, which come through once none is fitted).
- **Loader**: server only, every 8 ticks (offset by the position hash), `BlockCapabilityCache`s on the two neighbours. The pull goes through the machine's own `itemHandler().insertItem`, so `canInsert` (the machine's own input rules) applies. Nothing ever adds items.
- Advancement `hardware/machine_upgrade` (impossible; `FanAdvancements.awardNear` on a successful fit).
- Recipes `recipe/crafting/hardware/<id>.json`; tag `createevenmorerecipes:machine_upgrades`; JEI info pages in `HardwareJEI.registerRecipes` (keys `info.hardware.upgrade.{bearing,gearset,loader}`).

## Testing
A temporary game test (deleted again, 3 tests passed) on a Seed Oil Press with a Creative Motor: stress 4 -> 3.4 with the Bronze Kit and the network total 64 -> 54.4, a second upgrade refused, removal returns the item and restores the network, Steel Gearset gives x1.25 stress and exactly 15 progress over 10 ticks (10 without), the Spring Loader pushed 16 per pulse into a chest, the Advanced one pushed 64 and pulled 16 seeds per pulse from the chest behind (the dirt stayed). Not checked in a client: item textures, goggle lines, action-bar text.

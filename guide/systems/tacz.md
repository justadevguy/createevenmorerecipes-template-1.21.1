# TaCZ automation

Mechanical Gunsmith, the ammo line, and Deployers that load and fire guns. Moved verbatim from CLAUDE.md's "Cross-file systems" section; keep it up to date when changing these systems.

## TaCZ automation

**TaCZ automation** (`tacz/`). TaCZ guns, ammo and attachments are all one item each (`tacz:modern_kinetic_gun`, `tacz:ammo`, ...) told apart by custom data, so `TaczCompat.taczKey` compares them by TaCZ id.
- Mechanical Gunsmith (`tacz/gunsmith/`): a `KineticBlock` powered from below, like the Millstone. The filter slot on top picks the result. Every `tacz:gun_smith_table_crafting` recipe in the recipe manager (any gun pack, plus ours) that makes it is a candidate. The input capability only accepts what a candidate uses, up to two crafts' worth. A craft takes 6400 / RPM ticks. TaCZ builds gun results lazily, so `TaczCompat.output` calls `recipe.init` when needed.  **Lubrication**: a `LubricatedMachine`; its work rate is multiplied by `Lubrications.speedFactor(this)` (`guide/systems/lubrication.md`).
- Ammo line (`tacz/ammo/`): `CartridgeClass` holds the numbers. A Mechanical Saw cuts a Block of Copper Sheets into casings. Sequenced Assembly turns a casing into a cartridge pack. Generated Gun Smith Table recipes in `recipe/gunsmith/` turn packs into each caliber of TaCZ's group (explosives excluded). They also show up in TaCZ's own table.
- Smokeless Powder (Fluid Expansion F8b): `tools/tacz/gen_smokeless_ammo.py` copies the gunpowder ammo recipes (`mixing/9mm`, the four `sequenced_assembly/*_pack`) into `smokeless/` subdirs with `createevenmorerecipes:smokeless_powder` instead of `#c:gunpowders`; same outputs. A rerun leaves `git status` clean.
- TaCZ's Ammo Storage registers no item capability; `TaczCompat.registerCapabilities` adds one.
- Deployer ammo loading: `AmmoLoading.onDeployerRecipeSearch` answers Create's `DeployerRecipeSearchEvent` with the marker `AmmoLoadingRecipe`. `BeltDeployerCallbacksMixin` then loads the held ammo into the gun or Ammo Box on the belt or Depot.
- Deployer firing (`DeployerGuns`):
  - `DeployerHandlerMixin` fires instead of using the item in use mode. Its `mode` argument is `@Coerce Object`, because Create's `Mode` enum is package-private.
  - Create never ticks its fake player, so `DeployerBlockEntityMixin` runs TaCZ's bolt and heat updates by rebuilding TaCZ's helper classes around the shooter's data holder. The same mixin keeps ammo for the held gun out of Create's overflow sweep.
  - `DeployerItemHandlerMixin` adds an always-empty extra slot that accepts that ammo. Insert helpers skip full slots, and the held slot holds the gun.
  - Reloading refills the magazine directly from the kept ammo. TaCZ's reload state machine isn't used.

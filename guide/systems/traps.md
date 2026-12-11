# Traps & Fortifications

Defense, area-denial, and mob-farm trap update across all 7 main metal tiers (`Iron`, `Galvanized Iron`, `Bronze`, `Cast Iron`, `Steel`, `Titanium`, `Blazesteel`). Package `traps/`, holder `Traps`, client `traps/client/TrapsClient`, JEI `compat/jei/TrapsInfo`, advancements `advancement/traps/`.

## Metal Tiers & Scaling (`TrapTier`)

- **Iron** (Grade 1.0): baseline damage and blast power.
- **Galvanized Iron** (Grade 1.5): corrosion-resistant, bonus durability.
- **Bronze** (Grade 2.0): Thermal-gated; unlocks Electrified & Fluid traps.
- **Cast Iron** (Grade 3.0): heavy shrapnel and bleed (`Wither` I).
- **Steel** (Grade 4.0): armor-piercing (`indirectMagic`), blast-resistant wire/spikes.
- **Titanium** (Grade 6.0): high blast resistance, shaped-charge AP.
- **Blazesteel** (Grade 8.0): fireproof, ignites targets, intrinsic `FakePlayer` kill credit (player-only loot & XP drops).

## Shared Ownership, Filtering & Mob-Farm Credit

- `TrapOwnerBlockEntity` / `TrapKineticBlockEntity` store `Owner` UUID, `FilterMode` (`HOSTILES_ONLY`, `NON_ALLIES`, `EVERYONE`), and `Executioner` upgrade flag.
- Right-click with a Create **Wrench** to cycle `FilterMode`.
- Right-click with an **Executioner Module** (`executioner_module`) to enable `FakePlayer` player-kill loot & XP drops on lower-tier traps.
- Static traps use `entityInside` / `stepOn` with per-entity game-time cooldowns (`TrapDamageHelper`), avoiding per-tick world scans. All range/cone checks use `SableCompat`.

## Blocks & Tools

- **Spikes** (`SpikeBlock`, `RetractableSpikeBlock`): `<tier>_spikes`, `compressed_<tier>_spikes` (2.5x damage + bleed), `<tier>_retractable_spikes` (Redstone or step-triggered).
- **Landmines** (`LandmineBlock`, `ChemicalLandmineBlock`): `<tier>_landmine`, `compressed_<tier>_cluster_mine` (Steel, Titanium, Blazesteel), `<tier>_chemical_landmine` (1000 mB fluid tank, spawns `AreaEffectCloud` on detonation). Re-arm with Gunpowder; disarm with Wire Cutters.
- **Wire** (`BarbedWireBlock`, `ConcertinaWireBlock`): `<tier>_barbed_wire`, `<tier>_electrified_wire` (Bronze, Steel, Titanium, Blazesteel), `<tier>_concertina_wire` (tall collision, heavy bleed).
- **Bear Traps & Pitfalls** (`BearTrapBlock`, `PitfallTrapdoorBlock`): `<tier>_bear_trap` (roots + bleeds, re-arm with empty hand), `<tier>_pitfall_trapdoor` (auto-closes after 2s).
- **Kinetic, Cone & Fluid Traps**: `<tier>_catapult_pad` (`CatapultPadBlock`), `<tier>_spinning_grinder` (`SpinningGrinderBlock`), `<tier>_claymore_mine` (`ClaymoreBlock`, 6-block cone via `SableCompat`), `<tier>_tripwire_post` (`TripwirePostBlock`, 12-block beam), `<tier>_fluid_sprayer_trap` (`FluidSprayerTrapBlock`, 2000 mB tank).
- **Fortifications & Counterplay**: `<tier>_czech_hedgehog`, `<tier>_embrasure`, `sandbag_barrier`, `galvanized_hesco_barrier`, `steel_hesco_barrier`, `mine_sweeper` (`MineSweeperMovementBehaviour`), `<tier>_wire_cutters`, `<tier>_mine_detector`.

## Generators

- Assets, textures, blockstates, models, loot tables, mineable tags, and `en_us.json` entries: `tools/traps/gen_traps_assets.py`.
- Crafting recipes and advancements: `tools/traps/gen_traps_recipes.py`.

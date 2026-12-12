# Industry II: Heavy Industry

Packages `industry2/` (`column/`, `heat/`, `castiron/`, `world/`), generators `tools/industry2/gen_industry2{a,b,c}_assets.py`. Holders `Industry2A/B/C` (+ `client/`, `compat/jei/industry2/`), hooked with one line per method in `CreateEvenMoreRecipes`, the client class and `CreateEvenMoreRecipesJEI`. Branches off Iron Works and Steel Works; none of its content is in either.

## Part A: Steel / Blazesteel
- **Column levels** (`column/ColumnLevels`, one shared `distillation_column_level` BE type): Side-Draw Tray (16,000 mB tank, +10% speed), Pump-Around (2 extra reflux levels, summed with the tower's, capped at 4), Packed Bed (+35% speed, no Coolant; a tower counts at most +50% from levels), Reboiler (Heated fuel also runs Superheated recipes at x0.6 speed, `REBOIL_PENALTY`). They are `DistillationLevel`s; the column hooks are `maxTowerLevels()`, `reboils()`, `extraRefluxLevels()` in `DistillationColumnBlockEntity` / `DistillationLevel`.
- **Compressed Heat Exchanger** (`heat/HeatBlocks`): 16,000 mB tank, burns 0.75x fuel (hooks `capacity()`, `fuelUse()` in `HeatExchangerBlockEntity`; byproducts follow the fuel burnt).
- **Compressed Flare Stack**: 16,000 mB, 250 mB/tick (hooks `capacity()`, `burnPerTick()`).
- Advancements `industry2/root` and part A's; assets, recipes and lang from `gen_industry2a_assets.py`.

## Part B: Cast Iron (branch industry-2-b)
Cast Iron Pot Still (2000 mB, 3 levels, `cast_iron_pot_still`), Cast Iron Heat Exchanger (4 slots, solid fuel, Heated only), Smelter Pot (2000 mB, 2 in / 4 out, 0.5x speed), Cast Iron Flare Stack (2000 mB, 25 mB/tick), Cast Iron Smokestack (decor only, no draft), five decor blocks, Washing Sluice (`washing` recipes, 1000 mB water, 100 mB per item, 6 outputs, input limit 16), Settling Tank recipes `settling/castiron/`, Smelter Pot recipes `crucible_smelting/castiron/`.

## Part C: world and decor (branch industry-2-c)
Cryogenic Trap (4000 mB Coolant, 1 mB / 20 ticks while a neighbour demands cold), Asphalt Paver (16 RPM, 8 SU/RPM, 1 Asphalt / 20 ticks), Rolled Asphalt (+ slab, stairs; pressing recipe), Enchantment Press (16 SU/RPM, 150 ticks at 64 RPM, type `enchantment_pressing`), industrial decor (reinforced steel door, hatch, pipe rack, Industrial Lamp light 15, hazard stripes, chimney, water tower tank).

## Not built / known gaps
Column Controller, Heat Pipe + Manifold, Continuous Caster, Tempering Bath, Smart Flare Stack, Ponder scenes. Visuals never checked by eye.

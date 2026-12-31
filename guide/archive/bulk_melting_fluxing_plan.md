# Plan: Bulk Melting and Bulk Fluxing (Encased Fan)

Two new fan processing types, alongside Create's Bulk Washing / Smoking / Blasting / Haunting.

| Type | Catalyst in front of the fan | Recipe type | Falls back to |
|---|---|---|---|
| Bulk Melting | Blaze Burner or Extreme Blaze Burner at **Superheated** (`HEAT_LEVEL = SEETHING`) | `createevenmorerecipes:melting` | Bulk Blasting |
| Bulk Fluxing | Extreme Blaze Burner at **Ultra** (`ULTRA = true`) | `createevenmorerecipes:fluxing` | Bulk Melting, then Bulk Blasting |

## How Create picks a fan type

Create 6 has a real registry for fan types (`CreateRegistries.FAN_PROCESSING_TYPE`). For each block in the
air current, `FanProcessingType.getAt` walks the registered types from highest `getPriority()` down and uses
the first one whose `isValidAt` is true. Create's priorities: Splashing 400, Haunting 300, Smoking 200,
Blasting 100. A superheated burner currently matches Blasting (`HEAT_LEVEL >= FADING`).

So no mixin is needed: we register two types with priorities above Blasting.

- Melting: priority 110. Valid on blocks in `#createevenmorerecipes:fan_processing_catalysts/melting`
  (`create:blaze_burner`, `createevenmorerecipes:extreme_blaze_burner`) when `HEAT_LEVEL == SEETHING`.
- Fluxing: priority 120. Valid on blocks in `#createevenmorerecipes:fan_processing_catalysts/fluxing`
  (`createevenmorerecipes:extreme_blaze_burner`) when `ULTRA == true`.
  An Ultra burner is also SEETHING, so Melting is valid there too, but Fluxing wins on priority.

Fallback (chosen): `canProcess` is "has own recipe OR fallback.canProcess"; `process` uses own recipe, else
delegates to the fallback type. So existing superheated blasting lines keep working, and items with no recipe
behave exactly as they do today (Blasting burns non-fire-resistant items with no smelting recipe).

The Fan Extension speed-up (`FanProcessingMixin`) wraps `FanProcessing.applyProcessing` for every type, so it
applies to the new types with no changes.

## Code

New package `bulk_processing/`:

- `MeltingRecipe`, `FluxingRecipe`: `StandardProcessingRecipe<SingleRecipeInput>`, 1 input, up to 12 outputs
  (same shape as Create's `HauntingRecipe`). Standard Create JSON with chance outputs.
- `BulkRecipeTypes`: enum implementing Create's `IRecipeTypeInfo`; registers the `RecipeType` and
  `StandardProcessingRecipe.Serializer` for `melting` and `fluxing` via `DeferredRegister`.
- `BulkFanType`: shared base implementing `FanProcessingType` (tag check, recipe lookup, fallback).
  `MeltingFanType` / `FluxingFanType` add the heat check, air-flow colours/particles and entity effect.
  - Melting: white-hot orange air, lava + flame particles; sets entities on fire (10 s) and 6 damage.
  - Fluxing: purple air (matches the Ultra burner), witch/reverse-portal particles; fire (15 s) and 8 damage.
- `BulkFanTypes`: `DeferredRegister` on `CreateRegistries.FAN_PROCESSING_TYPE`. Create's registry rebuilds its
  sorted list when frozen, so our types are included automatically.

Registration: `BulkRecipeTypes.register(modEventBus)` and `BulkFanTypes.register(modEventBus)` in the
mod constructor.

## Data

- Block tags `data/createevenmorerecipes/tags/block/fan_processing_catalysts/{melting,fluxing}.json`
  (data packs can add more catalysts).
- Starter recipes in `recipe/melting/` and `recipe/fluxing/`:
  - Melting: raw iron / copper / gold / zinc blocks to metal blocks, netherrack to magma block. Each gives
    1, plus 1 at 50%, plus 1 at 10% (max 3).
  - Fluxing: crushed raw iron / copper / gold / zinc to ingots: 1, plus 1 at 75%, plus 2 at 30% (max 4).
    Ancient debris to netherite scrap plus a 25% bonus scrap, obsidian to crying obsidian, end stone to
    purpur block.
  - Create rolls each chance output independently.

## JEI

`compat/jei/` gets two categories, `createevenmorerecipes:fan_melting` and `:fan_fluxing`, subclassing Create's
`ProcessingViaFanCategory.MultiOutput` (same layout as Create's Bulk Haunting page). The attached block is
drawn as a burner with the superheated head (Melting) or the purple Ultra head (Fluxing). Catalysts: an
Encased Fan renamed "Fan behind Superheated / Ultra-heated Blaze Burner", plus the burner blocks.

## Lang

JEI titles and catalyst fan names in `en_us.json`.

## Verify

1. `./gradlew build`.
2. `./gradlew runClient`, grep the log for `/ERROR]`, `Unable to`, recipe parse errors.
3. In game: superheated Blaze Burner in front of a fan melts raw iron blocks and still blasts raw iron;
   Ultra Extreme Burner fluxes crushed iron, melts raw blocks and blasts sand; JEI shows both pages.

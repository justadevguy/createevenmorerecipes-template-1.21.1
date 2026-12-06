# Used in tooltips (hardware parts)

`hardware/client/PartUsageTooltips`: with Shift held, items of the tag `createevenmorerecipes:hardware_parts` list up to 6 result items of recipes that use them, then "...and N more".

- Index (part -> results) built lazily on the first Shift tooltip from the client recipe manager in one pass over all recipes; dropped on `RecipesUpdatedEvent` and `ClientPlayerNetworkEvent.LoggingOut`. Nothing is built when no level is loaded.
- A recipe uses a part if any ingredient of `getIngredients()` matches it. Extras: `StampingRecipe.supply()`, and for Create's `SequencedAssemblyRecipe` the start ingredient and every step recipe's ingredients. Other mod recipe types are `ProcessingRecipe`s whose ingredients are in `getIngredients()`.
- Skipped: recipe type `createevenmorerecipes:salvaging`, results in `c:nuggets`, `c:ingots`, `c:plates`, `c:storage_blocks`, buckets, results equal to the part. Fluid-only recipes have an empty result item and drop out.
- Order: this mod's and Create's items first, then display name. The tooltip listener is `EventPriority.LOWEST` so it follows Create's `TooltipModifier` lines.
- Lang: `createevenmorerecipes.hardware.used_in`, `.used_in.more`.

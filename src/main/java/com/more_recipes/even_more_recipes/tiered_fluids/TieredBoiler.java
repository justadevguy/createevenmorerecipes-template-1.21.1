package com.more_recipes.even_more_recipes.tiered_fluids;

import org.jetbrains.annotations.Nullable;

/** Added to Create's BoilerData by BoilerDataMixin: the tier of the tank the boiler belongs to (null = Create's tank). */
public interface TieredBoiler {

    @Nullable
    FluidTier createevenmorerecipes$getTier();

    void createevenmorerecipes$setTier(@Nullable FluidTier tier);
}

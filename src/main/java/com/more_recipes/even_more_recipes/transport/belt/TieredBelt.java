package com.more_recipes.even_more_recipes.transport.belt;

import com.more_recipes.even_more_recipes.transport.TransportTier;

import org.jetbrains.annotations.Nullable;

/** Implemented (by mixin) on Create's belt block entity: the metal tier of a belt, or null for a plain Create belt. */
public interface TieredBelt {

    @Nullable
    TransportTier createevenmorerecipes$getTier();

    void createevenmorerecipes$setTier(@Nullable TransportTier tier);
}

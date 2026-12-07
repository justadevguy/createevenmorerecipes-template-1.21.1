package com.more_recipes.even_more_recipes.lubrication;

import org.jetbrains.annotations.Nullable;

/**
 * Added to Create's {@code KineticBlockEntity} by {@code KineticBlockEntityLubricationMixin}: the lubricant a machine
 * was last given and the game time it lasts until. Saved with the block entity and sent to the client (only when a
 * lubricant is applied, see {@link Lubrications#apply}). Read it through {@link Lubrications}, not directly.
 */
public interface Lubricated {

    @Nullable Lubricant createevenmorerecipes$getLubricant();

    long createevenmorerecipes$getLubricatedUntil();

    void createevenmorerecipes$setLubrication(@Nullable Lubricant lubricant, long until);
}

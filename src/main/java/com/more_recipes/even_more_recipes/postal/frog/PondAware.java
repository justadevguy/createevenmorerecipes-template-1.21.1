package com.more_recipes.even_more_recipes.postal.frog;

/**
 * Added to every {@code FrogportBlockEntity} by {@code FrogportBlockEntityMixin}: a cached "is a Frog Pond next to me" flag.
 * Worked out on the first throw after it was forgotten; a Frog Pond placed or broken next to the frogport forgets it.
 */
public interface PondAware {

    boolean createevenmorerecipes$nearPond();

    void createevenmorerecipes$forgetPond();
}

package com.more_recipes.even_more_recipes.compressed_tank;

/** Added to Create's BoilerData by BoilerDataMixin: marks the boiler of a Compressed Fluid Tank. */
public interface CompressedBoiler {

    /** Water a compressed boiler needs per level, compared to a normal boiler (10 mB/t becomes 100 mB/t). */
    int WATER_MULTIPLIER = 10;

    boolean createevenmorerecipes$isCompressed();

    void createevenmorerecipes$setCompressed(boolean compressed);
}

package com.more_recipes.even_more_recipes.quartz.growth;

import com.more_recipes.even_more_recipes.workshop.machine.WorkshopRecipeType;

/**
 * Holder of the {@code createevenmorerecipes:crystal_growing} recipe type (recipes in {@code recipe/crystal_growing/},
 * see {@link CrystalGrowingRecipe}). Declared through {@link WorkshopRecipeType}, whose registers the Workshop binds
 * to the mod bus; loading this class (from {@code Quartz.init}) adds the type and serializer. The machine is Q1.
 */
public final class CrystalGrowing {
    public static final WorkshopRecipeType TYPE =
        WorkshopRecipeType.create("crystal_growing", CrystalGrowingRecipe.Serializer::new);

    private CrystalGrowing() {}

    public static void init() {}
}

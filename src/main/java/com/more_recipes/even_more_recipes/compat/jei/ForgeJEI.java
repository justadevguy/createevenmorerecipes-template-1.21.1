package com.more_recipes.even_more_recipes.compat.jei;

import java.util.List;

import com.simibubi.create.compat.jei.category.CreateRecipeCategory;

/**
 * JEI pages of Industry stage 5 (Pressure Forge and Mechanism Fabricator). {@link CreateEvenMoreRecipesJEI} calls
 * {@link #addCategories} once. Title lang keys: {@code createevenmorerecipes.recipe.<id>}.
 */
public final class ForgeJEI {

    private ForgeJEI() {}

    static void addCategories(List<CreateRecipeCategory<?>> categories) {
        categories.add(PressureForgingCategory.create());
        categories.add(FabricatingCategory.create());
    }
}

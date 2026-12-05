package com.more_recipes.even_more_recipes.compat.jei;

import java.util.List;

import com.more_recipes.even_more_recipes.CreateEvenMoreRecipes;
import com.simibubi.create.compat.jei.category.CreateRecipeCategory;

import net.minecraft.resources.ResourceLocation;

/**
 * JEI pages of Industry stage 4 (Salvager and Enchantment Extractor). {@link CreateEvenMoreRecipesJEI} calls
 * {@link #addCategories} once. Title lang keys: {@code createevenmorerecipes.recipe.<id>}.
 */
public final class SalvagerJEI {

    private SalvagerJEI() {}

    static void addCategories(List<CreateRecipeCategory<?>> categories) {
        categories.add(SalvagingCategory.create());
        categories.add(ExtractingCategory.create());
    }

    static ResourceLocation id(String path) {
        return ResourceLocation.fromNamespaceAndPath(CreateEvenMoreRecipes.MODID, path);
    }
}

package com.more_recipes.even_more_recipes.compat.jei.ironworks;

import java.util.List;

import com.more_recipes.even_more_recipes.CreateEvenMoreRecipes;
import com.more_recipes.even_more_recipes.ironworks.hammer.CastIronTripHammers;
import com.simibubi.create.compat.jei.category.CreateRecipeCategory;

import mezz.jei.api.recipe.RecipeType;
import mezz.jei.api.registration.IRecipeCatalystRegistration;
import mezz.jei.api.registration.IRecipeRegistration;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.ItemStack;

/**
 * JEI aggregator for Iron Works stages I6-I9, I12-I14.
 */
public final class IronWorksBJEI {

    private IronWorksBJEI() {}

    public static void addCategories(List<CreateRecipeCategory<?>> categories) {
    }

    public static void registerRecipes(IRecipeRegistration registration) {
    }

    public static void registerCatalysts(IRecipeCatalystRegistration registration) {
        registration.addRecipeCatalysts(
            RecipeType.create(CreateEvenMoreRecipes.MODID, "hammering", Object.class),
            new ItemStack(CastIronTripHammers.CAST_IRON_TRIP_HAMMER.block().get()));
    }
}

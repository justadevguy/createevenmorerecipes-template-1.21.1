package com.more_recipes.even_more_recipes.compat.jei;

import java.util.List;

import com.simibubi.create.compat.jei.category.CreateRecipeCategory;

import com.more_recipes.even_more_recipes.quartz.extras.QuartzExtras;

import mezz.jei.api.registration.IRecipeCatalystRegistration;
import mezz.jei.api.registration.IRecipeRegistration;
import net.minecraft.resources.ResourceLocation;

/**
 * JEI pages of the Quartz update. {@link CreateEvenMoreRecipesJEI} calls each method once; every stage adds ONE line
 * per method under its own comment (its category class has a static {@code create()}, its info class a static
 * {@code registerInfo(registration)}), so parallel stages only add lines. Title lang key:
 * {@code createevenmorerecipes.recipe.<id>}; info keys {@code createevenmorerecipes.info.quartz.*}.
 */
public final class QuartzJEI {

    private QuartzJEI() {}

    static void addCategories(List<CreateRecipeCategory<?>> categories) {
        // Q1 Crystal Growth Chamber
        categories.add(CrystalGrowingCategory.create());
    }

    /** Info pages and extra recipes. */
    static void registerRecipes(IRecipeRegistration registration) {
        // Q1 Crystal Growth Chamber
        CrystalGrowingCategory.registerInfo(registration);
        // Q16a info pages for every other Quartz block and item
        QuartzInfo.register(registration);
    }

    /** Our quartz items on Create's categories where they do the same work. */
    static void registerCatalysts(IRecipeCatalystRegistration registration) {
        // Q15 Quartz Sandpaper polishes like Create's (it is a SandPaperItem, so every sandpaper_polishing recipe takes it)
        registration.getJeiHelpers()
            .getRecipeType(ResourceLocation.fromNamespaceAndPath("create", "sandpaper_polishing"))
            .ifPresent(type -> registration.addRecipeCatalysts(type, QuartzExtras.QUARTZ_SANDPAPER.get()));
    }
}

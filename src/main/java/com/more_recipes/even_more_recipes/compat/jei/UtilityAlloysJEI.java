package com.more_recipes.even_more_recipes.compat.jei;

import java.util.List;

import com.more_recipes.even_more_recipes.utility_alloys.heater.InductionHeaters;
import com.more_recipes.even_more_recipes.utility_alloys.materials.UtilityMetal;
import com.more_recipes.even_more_recipes.utility_alloys.materials.UtilityMetals;
import com.simibubi.create.compat.jei.category.CreateRecipeCategory;

import mezz.jei.api.registration.IRecipeCatalystRegistration;
import mezz.jei.api.registration.IRecipeRegistration;
import net.minecraft.network.chat.Component;

/**
 * JEI integration for the Utility Alloys update.
 */
public final class UtilityAlloysJEI {

    private UtilityAlloysJEI() {}

    static void addCategories(List<CreateRecipeCategory<?>> categories) {
        categories.add(AlloyingCategory.create());
        categories.add(TemperingCategory.create());
    }

    static void registerRecipes(IRecipeRegistration registration) {
        registration.addItemStackInfo(
            InductionHeaters.tabItems(),
            Component.translatable("createevenmorerecipes.info.utility_alloys.induction_heater"));
        for (UtilityMetal metal : UtilityMetal.values()) {
            var set = UtilityMetals.get(metal);
            registration.addItemStackInfo(
                List.of(set.ingot().toStack(), set.sheet().toStack()),
                Component.translatable("createevenmorerecipes.info.utility_alloys.metal." + metal.id));
        }
    }

    static void registerCatalysts(IRecipeCatalystRegistration registration) {
    }
}

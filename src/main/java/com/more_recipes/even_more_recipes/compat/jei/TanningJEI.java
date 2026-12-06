package com.more_recipes.even_more_recipes.compat.jei;

import java.util.List;

import com.more_recipes.even_more_recipes.frontier.tanning.Tanning;
import com.simibubi.create.compat.jei.category.CreateRecipeCategory;

import mezz.jei.api.registration.IRecipeRegistration;
import net.minecraft.network.chat.Component;

/** JEI pages of the Debarker and the Tanning Vat (FR3): the two categories and the info pages. */
final class TanningJEI {

    private static final String KEY = "createevenmorerecipes.info.frontier.";

    static void addCategories(List<CreateRecipeCategory<?>> categories) {
        categories.add(DebarkingCategory.create());
        categories.add(TanningCategory.create());
    }

    static void registerRecipes(IRecipeRegistration registration) {
        registration.addItemStackInfo(Tanning.BARK.toStack(), Component.translatable(KEY + "bark"));
        registration.addItemStackInfo(Tanning.BARK_MULCH_ITEM.toStack(), Component.translatable(KEY + "bark_mulch"));
        registration.addItemStackInfo(Tanning.TANNING_VAT.stack(), Component.translatable(KEY + "tanning_vat"));
    }

    private TanningJEI() {}
}

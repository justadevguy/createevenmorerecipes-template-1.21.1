package com.more_recipes.even_more_recipes.compat.jei;

import java.util.List;

import com.simibubi.create.compat.jei.category.CreateRecipeCategory;

import mezz.jei.api.registration.IRecipeCatalystRegistration;
import mezz.jei.api.registration.IRecipeRegistration;

/**
 * JEI categories and info pages for the Homestead & Frontier Expansion.
 */
public final class HomesteadJEI {

    private HomesteadJEI() {}

    static void addCategories(List<CreateRecipeCategory<?>> categories) {
        // H3 Prospecting & Panning
        categories.add(SluicingCategory.create());
        // H5 Field Kitchen & Preservation
        categories.add(KettleCookingCategory.create());
        categories.add(HomesteadSmokingCategory.create());
        // H6 Dairy & Solar Salt
        categories.add(ChurningCategory.create());
        categories.add(SolarEvaporatingCategory.create());
        // H7 Herbalism & Tool Maintenance
    }

    static void registerRecipes(IRecipeRegistration registration) {
        HomesteadInfo.register(registration);
    }

    static void registerCatalysts(IRecipeCatalystRegistration registration) {
        // H3 Prospecting & Panning
        // H5 Field Kitchen & Preservation
        // H6 Dairy & Solar Salt
        // H7 Herbalism & Tool Maintenance
    }
}

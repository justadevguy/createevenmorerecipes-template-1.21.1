package com.more_recipes.even_more_recipes.compat.jei;

import com.more_recipes.even_more_recipes.millworks.water.fountain.FountainWorks;

import mezz.jei.api.registration.IRecipeRegistration;
import net.minecraft.network.chat.Component;

/** JEI info pages of the Fountains (M5b). The numbers in the text are copied by hand from the fountain classes. */
final class MillworksFountainJEI {

    static void registerRecipes(IRecipeRegistration registration) {
        registration.addItemStackInfo(FountainWorks.WATER_PROPELLER.stack(), Component.translatable(MillworksJEI.KEY + "water_propeller"));
        registration.addItemStackInfo(FountainWorks.POTION_FOUNTAIN.stack(), Component.translatable(MillworksJEI.KEY + "potion_fountain"));
        registration.addItemStackInfo(FountainWorks.DIVING_BELL.stack(), Component.translatable(MillworksJEI.KEY + "diving_bell"));
    }

    private MillworksFountainJEI() {}
}

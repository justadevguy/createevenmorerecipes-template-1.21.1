package com.more_recipes.even_more_recipes.compat.jei;

import com.more_recipes.even_more_recipes.workshop.grinding.GrindingWheels;

import mezz.jei.api.registration.IRecipeRegistration;
import net.minecraft.network.chat.Component;

/**
 * JEI info page of the Grinding Wheel and the Trip Anvil's Books slot ({@code createevenmorerecipes.info.workshop.grinding_*}).
 * The numbers in that text are copied by hand from {@code GrindingHead}: update both together.
 */
final class GrindingInfo {

    private static final String KEY = "createevenmorerecipes.info.workshop.";

    static void register(IRecipeRegistration registration) {
        registration.addItemStackInfo(GrindingWheels.GRINDING_WHEEL.toStack(),
            Component.translatable(KEY + "grinding_wheel"), Component.translatable(KEY + "grinding_books"),
            Component.translatable(KEY + "grinding_xp"));
    }

    private GrindingInfo() {}
}

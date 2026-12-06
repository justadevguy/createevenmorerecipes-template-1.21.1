package com.more_recipes.even_more_recipes.compat.jei;

import com.more_recipes.even_more_recipes.frontier.FrontierFluids;
import com.more_recipes.even_more_recipes.frontier.sprinkler.Sprinklers;

import mezz.jei.api.neoforge.NeoForgeTypes;
import mezz.jei.api.registration.IRecipeRegistration;
import net.minecraft.network.chat.Component;
import net.neoforged.neoforge.fluids.FluidStack;

/**
 * JEI info pages of the Irrigation Sprinkler and Liquid Fertilizer ({@code createevenmorerecipes.info.frontier.*}). The
 * numbers in that text are copied by hand from {@code IrrigationSprinklerBlockEntity} and {@code recipe/mixing/frontier/}.
 */
final class SprinklerInfo {

    private static final String KEY = "createevenmorerecipes.info.frontier.";

    static void register(IRecipeRegistration registration) {
        registration.addItemStackInfo(Sprinklers.SPRINKLER.stack(), Component.translatable(KEY + "irrigation_sprinkler"));
        registration.addIngredientInfo(new FluidStack(FrontierFluids.LIQUID_FERTILIZER.source().get(), 1000),
            NeoForgeTypes.FLUID_STACK, Component.translatable(KEY + "liquid_fertilizer"));
    }

    private SprinklerInfo() {}
}

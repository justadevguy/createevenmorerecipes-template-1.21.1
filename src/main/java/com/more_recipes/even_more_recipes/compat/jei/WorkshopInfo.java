package com.more_recipes.even_more_recipes.compat.jei;

import com.more_recipes.even_more_recipes.workshop.WorkshopFluids;
import com.more_recipes.even_more_recipes.workshop.bellows.Bellows;
import com.simibubi.create.AllBlocks;

import mezz.jei.api.neoforge.NeoForgeTypes;
import mezz.jei.api.registration.IRecipeRegistration;
import net.minecraft.network.chat.Component;
import net.neoforged.neoforge.fluids.FluidStack;

/**
 * JEI "info" pages of the Workshop update ({@code createevenmorerecipes.info.workshop.*}). The burner fuel numbers in
 * that text are copied by hand from {@code Workshop.commonSetup} (BurnerFluidFuel): update both together.
 */
final class WorkshopInfo {

    private static final String KEY = "createevenmorerecipes.info.workshop.";

    static void register(IRecipeRegistration registration) {
        registration.addIngredientInfo(new FluidStack(WorkshopFluids.PLANT_OIL.source().get(), 1000), NeoForgeTypes.FLUID_STACK,
            Component.translatable(KEY + "plant_oil"));
        registration.addIngredientInfo(new FluidStack(WorkshopFluids.CREOSOTE.source().get(), 1000), NeoForgeTypes.FLUID_STACK,
            Component.translatable(KEY + "creosote"));
        registration.addItemStackInfo(AllBlocks.BLAZE_BURNER.asStack(), Component.translatable(KEY + "burner_fluid_fuel"));
        registration.addItemStackInfo(Bellows.BELLOWS.stack(), Component.translatable(KEY + "bellows"));
    }

    private WorkshopInfo() {}
}

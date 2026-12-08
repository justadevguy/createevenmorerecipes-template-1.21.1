package com.more_recipes.even_more_recipes.compat.jei;

import com.more_recipes.even_more_recipes.fluids.ExpansionFluid;
import com.more_recipes.even_more_recipes.fluids.ExpansionFluids;

import mezz.jei.api.neoforge.NeoForgeTypes;
import mezz.jei.api.registration.IRecipeRegistration;
import net.minecraft.network.chat.Component;
import net.neoforged.neoforge.fluids.FluidStack;

/** JEI info pages of the Fluid Expansion: one per fluid, on its bucket (gases: on the fluid itself). */
final class FluidExpansionJEI {
    private static final String KEY = "createevenmorerecipes.info.fluids.";

    private FluidExpansionJEI() {}

    /** Stage hooks: one line per stage. */
    static void addCategories(java.util.List<com.simibubi.create.compat.jei.category.CreateRecipeCategory<?>> categories) {
        com.more_recipes.even_more_recipes.compat.jei.fluids.BronzeCJEI.addCategories(categories);
    }

    static void registerCatalysts(mezz.jei.api.registration.IRecipeCatalystRegistration registration) {
        com.more_recipes.even_more_recipes.compat.jei.fluids.BronzeCJEI.registerCatalysts(registration);
    }

    static void register(IRecipeRegistration registration) {
        com.more_recipes.even_more_recipes.compat.jei.fluids.BronzeCJEI.register(registration);
        for (ExpansionFluid fluid : ExpansionFluids.all()) {
            Component text = Component.translatable(KEY + fluid.id());
            if (fluid.bucket() != null)
                registration.addItemStackInfo(fluid.bucket().toStack(), text);
            else
                registration.addIngredientInfo(new FluidStack(fluid.source().get(), 1000), NeoForgeTypes.FLUID_STACK, text);
        }
    }
}

package com.more_recipes.even_more_recipes.compat.jei;

import com.more_recipes.even_more_recipes.fluids.ExpansionFluid;
import com.more_recipes.even_more_recipes.fluids.ExpansionFluids;

import java.util.List;

import com.more_recipes.even_more_recipes.compat.jei.fluids.SteelAJEI;
import com.simibubi.create.compat.jei.category.CreateRecipeCategory;

import mezz.jei.api.neoforge.NeoForgeTypes;
import mezz.jei.api.registration.IRecipeRegistration;
import net.minecraft.network.chat.Component;
import net.neoforged.neoforge.fluids.FluidStack;

/** JEI info pages of the Fluid Expansion: one per fluid, on its bucket (gases: on the fluid itself). */
final class FluidExpansionJEI {
    private static final String KEY = "createevenmorerecipes.info.fluids.";

    private FluidExpansionJEI() {}

    /** Categories of the stage classes under {@code compat/jei/fluids/}. */
    static void addCategories(List<CreateRecipeCategory<?>> categories) {
        SteelAJEI.addCategories(categories);
    }

    static void register(IRecipeRegistration registration) {
        SteelAJEI.register(registration);
        for (ExpansionFluid fluid : ExpansionFluids.all()) {
            Component text = Component.translatable(KEY + fluid.id());
            if (fluid.bucket() != null)
                registration.addItemStackInfo(fluid.bucket().toStack(), text);
            else
                registration.addIngredientInfo(new FluidStack(fluid.source().get(), 1000), NeoForgeTypes.FLUID_STACK, text);
        }
    }
}

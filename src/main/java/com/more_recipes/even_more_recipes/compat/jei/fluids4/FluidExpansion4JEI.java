package com.more_recipes.even_more_recipes.compat.jei.fluids4;

import com.more_recipes.even_more_recipes.fluids4.air.Air;
import com.more_recipes.even_more_recipes.fluids4.bio.Bio;
import com.more_recipes.even_more_recipes.fluids4.chips.Chips;
import com.more_recipes.even_more_recipes.fluids4.decor.Fe4Decor;
import com.more_recipes.even_more_recipes.fluids4.glass.Glass;

import mezz.jei.api.registration.IRecipeRegistration;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.ItemStack;

/** JEI info pages of Fluid Expansion IV, one call per chat sub-holder. Text keys {@code createevenmorerecipes.info.fluids4.<id>}. */
public final class FluidExpansion4JEI {
    private static final String KEY = "createevenmorerecipes.info.fluids4.";

    private FluidExpansion4JEI() {}

    public static void register(IRecipeRegistration registration) {
        Air.registerInfo((stack, id) -> info(registration, stack, id)); // chat 1
        Bio.registerInfo((stack, id) -> info(registration, stack, id)); // chat 2
        Chips.registerInfo((stack, id) -> info(registration, stack, id)); // chat 3
        Glass.registerInfo((stack, id) -> info(registration, stack, id)); // chat 4
        Fe4Decor.registerInfo((stack, id) -> info(registration, stack, id)); // chat 5
    }

    private static void info(IRecipeRegistration registration, ItemStack stack, String id) {
        registration.addItemStackInfo(stack, Component.translatable(KEY + id));
    }
}

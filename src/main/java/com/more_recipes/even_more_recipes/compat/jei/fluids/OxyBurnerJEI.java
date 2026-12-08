package com.more_recipes.even_more_recipes.compat.jei.fluids;

import com.more_recipes.even_more_recipes.fluids.oxyburner.OxyBurners;

import mezz.jei.api.registration.IRecipeRegistration;
import net.minecraft.network.chat.Component;

/** F7 JEI: the Oxy-Hydrogen Burner info page. It is also listed next to the Extreme Blaze Burner as an Ultra source. */
public final class OxyBurnerJEI {

    private OxyBurnerJEI() {}

    public static void register(IRecipeRegistration registration) {
        registration.addItemStackInfo(OxyBurners.OXY_BURNER_ITEM.toStack(),
            Component.translatable("createevenmorerecipes.info.fluids.oxy_hydrogen_burner"));
    }
}

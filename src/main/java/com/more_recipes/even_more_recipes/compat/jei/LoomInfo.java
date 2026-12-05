package com.more_recipes.even_more_recipes.compat.jei;

import com.more_recipes.even_more_recipes.workshop.loom.Looms;

import mezz.jei.api.registration.IRecipeRegistration;
import net.minecraft.network.chat.Component;

/** JEI "info" pages of the Mechanical Loom ({@code createevenmorerecipes.info.workshop.loom.*}). */
final class LoomInfo {

    private static final String KEY = "createevenmorerecipes.info.workshop.loom.";

    static void register(IRecipeRegistration registration) {
        registration.addItemStackInfo(Looms.ROPE_ITEM.toStack(), Component.translatable(KEY + "rope"));
        registration.addItemStackInfo(Looms.LOOM.stack(), Component.translatable(KEY + "filter"));
    }

    private LoomInfo() {}
}

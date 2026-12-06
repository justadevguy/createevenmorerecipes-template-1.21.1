package com.more_recipes.even_more_recipes.compat.jei;

import com.more_recipes.even_more_recipes.frontier.still.PotStills;

import mezz.jei.api.registration.IRecipeRegistration;
import net.minecraft.network.chat.Component;

/**
 * JEI info pages of the Pot Still, the Compressed Pot Still and Spent Grain
 * ({@code createevenmorerecipes.info.frontier.pot_still} / {@code spent_grain}). The numbers in that text are copied by
 * hand from {@code PotStillBlockEntity}, {@code SpentGrainItem} and the {@code pot_distilling} recipes.
 */
final class PotStillInfo {

    private static final String KEY = "createevenmorerecipes.info.frontier.";

    static void register(IRecipeRegistration registration) {
        registration.addItemStackInfo(PotStills.STILL.stack(), Component.translatable(KEY + "pot_still"));
        registration.addItemStackInfo(PotStills.COMPRESSED_STILL.stack(), Component.translatable(KEY + "pot_still"));
        registration.addItemStackInfo(PotStills.SPENT_GRAIN.toStack(), Component.translatable(KEY + "spent_grain"));
    }

    private PotStillInfo() {}
}

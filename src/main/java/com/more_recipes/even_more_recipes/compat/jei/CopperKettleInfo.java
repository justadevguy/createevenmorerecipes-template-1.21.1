package com.more_recipes.even_more_recipes.compat.jei;

import com.more_recipes.even_more_recipes.frontier.kettle.CopperKettles;

import mezz.jei.api.registration.IRecipeRegistration;
import net.minecraft.network.chat.Component;

/**
 * JEI "info" page of the Copper Kettle ({@code createevenmorerecipes.info.frontier.copper_kettle}). The numbers in
 * that text (tank sizes, water use, RPM, stress, Distilled Water bonus, Bellows) are copied by hand from
 * {@code CopperKettleBlockEntity}: update both together.
 */
final class CopperKettleInfo {

    static void register(IRecipeRegistration registration) {
        registration.addItemStackInfo(CopperKettles.COPPER_KETTLE_ITEM.toStack(),
            Component.translatable("createevenmorerecipes.info.frontier.copper_kettle"));
    }

    private CopperKettleInfo() {}
}

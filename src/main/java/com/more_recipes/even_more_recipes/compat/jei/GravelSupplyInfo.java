package com.more_recipes.even_more_recipes.compat.jei;

import com.more_recipes.even_more_recipes.fluids.settling.Settling;
import com.more_recipes.even_more_recipes.homestead.materials.HomesteadMaterials;
import com.more_recipes.even_more_recipes.workshop.gravel.GravelSupply;

import mezz.jei.api.registration.IRecipeRegistration;
import net.minecraft.network.chat.Component;

/** JEI "info" pages of the gravel supply ({@code createevenmorerecipes.info.workshop.*}). */
final class GravelSupplyInfo {

    private static final String KEY = "createevenmorerecipes.info.workshop.";

    static void register(IRecipeRegistration registration) {
        registration.addItemStackInfo(GravelSupply.BREAKER.stack(), Component.translatable(KEY + "rock_breaker"));
        registration.addItemStackInfo(GravelSupply.BIN_ITEM.toStack(), Component.translatable(KEY + "gravel_bin"));
        registration.addItemStackInfo(GravelSupply.TAILINGS.toStack(), Component.translatable(KEY + "gravel_tailings"));
        registration.addItemStackInfo(GravelSupply.PATH_ITEM.toStack(), Component.translatable(KEY + "tailings_path"));
        registration.addItemStackInfo(HomesteadMaterials.RIVER_SILT.toStack(), Component.translatable(KEY + "river_silt"));
        registration.addItemStackInfo(Settling.TANK.stack(), Component.translatable(KEY + "wash_water"));
    }

    private GravelSupplyInfo() {}
}

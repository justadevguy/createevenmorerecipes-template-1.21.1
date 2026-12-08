package com.more_recipes.even_more_recipes.compat.jei;

import com.more_recipes.even_more_recipes.millworks.gas.GasWorks;

import mezz.jei.api.registration.IRecipeRegistration;
import net.minecraft.network.chat.Component;

/**
 * JEI info pages of Millworks stage M2 ({@code createevenmorerecipes.info.millworks.<id>}). The numbers in that text are copied
 * by hand from {@code GasLampBlockEntity} (250 mB, 1 mB per 40 / 20 ticks), {@code GasometerBlockEntity} (16 000 mB per block,
 * 8 high) and {@code BrazierBlockEntity} (Coke x2, 2 s of fire): update both together.
 */
final class MillworksGasJEI {

    static void registerRecipes(IRecipeRegistration registration) {
        registration.addItemStackInfo(GasWorks.GAS_LAMP_ITEM.toStack(), Component.translatable(MillworksJEI.KEY + "gas_lamp"));
        registration.addItemStackInfo(GasWorks.GAS_STREET_LIGHT_ITEM.toStack(), Component.translatable(MillworksJEI.KEY + "gas_street_light"));
        registration.addItemStackInfo(GasWorks.GASOMETER_ITEM.toStack(), Component.translatable(MillworksJEI.KEY + "gasometer"));
        registration.addItemStackInfo(GasWorks.BRAZIER_ITEM.toStack(), Component.translatable(MillworksJEI.KEY + "brazier"));
        registration.addItemStackInfo(GasWorks.COAL_BUNKER_ITEM.toStack(), Component.translatable(MillworksJEI.KEY + "coal_bunker"));
    }

    private MillworksGasJEI() {}
}

package com.more_recipes.even_more_recipes.compat.jei;

import com.more_recipes.even_more_recipes.millworks.instruments.MillInstruments;

import mezz.jei.api.registration.IRecipeRegistration;
import net.minecraft.network.chat.Component;

/**
 * JEI info pages of Millworks stage M9 (Instruments). The numbers in that text (hours, RPM formula, capacity, dial signals,
 * ranges, caps) are copied by hand from the classes in {@code millworks/instruments/}: update both together.
 */
final class MillworksInstrumentsJEI {

    static void registerRecipes(IRecipeRegistration registration) {
        registration.addItemStackInfo(MillInstruments.TOWER_CLOCK_ITEM.toStack(), Component.translatable(MillworksJEI.KEY + "tower_clock"));
        registration.addItemStackInfo(MillInstruments.ENGINE_ORDER_TELEGRAPH_ITEM.toStack(),
            Component.translatable(MillworksJEI.KEY + "engine_order_telegraph"));
        registration.addItemStackInfo(MillInstruments.WEATHER_VANE_ITEM.toStack(), Component.translatable(MillworksJEI.KEY + "weather_vane"));
        registration.addItemStackInfo(MillInstruments.ANEMOMETER_ITEM.toStack(), Component.translatable(MillworksJEI.KEY + "anemometer"));
        registration.addItemStackInfo(MillInstruments.BAROMETER_ITEM.toStack(), Component.translatable(MillworksJEI.KEY + "barometer"));
        registration.addItemStackInfo(MillInstruments.FEEDING_TROUGH_ITEM.toStack(), Component.translatable(MillworksJEI.KEY + "feeding_trough"));
        registration.addItemStackInfo(MillInstruments.BRONZE_HANDWHEEL_ITEM.toStack(), Component.translatable(MillworksJEI.KEY + "bronze_handwheel"));
    }

    private MillworksInstrumentsJEI() {}
}

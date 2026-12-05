package com.more_recipes.even_more_recipes.compat.jei;

import java.util.List;

import com.more_recipes.even_more_recipes.thermal.Thermal;

import mezz.jei.api.registration.IRecipeRegistration;
import net.minecraft.network.chat.Component;

/**
 * JEI "info" pages for the Thermal Mechanism tier: the Forged Bronze Sheet (and its block), the Thermal Mechanism and
 * what it gates, the Lava Heater, Burner Controller, Boiler Monitor and Thermal Fan Extension. Text is in the lang
 * file under {@code createevenmorerecipes.info.thermal.*}; the numbers there (Fan Extension boosts and stress, the
 * heater's burn time) are copied by hand from the code, so update both together.
 */
final class ThermalInfo {

    private static final String KEY = "createevenmorerecipes.info.thermal.";

    static void register(IRecipeRegistration registration) {
        registration.addItemStackInfo(List.of(Thermal.FORGED_BRONZE_SHEET.toStack(), Thermal.FORGED_BRONZE_SHEET_BLOCK_ITEM.toStack()),
            Component.translatable(KEY + "forged_bronze_sheet"));
        registration.addItemStackInfo(Thermal.THERMAL_MECHANISM.toStack(), Component.translatable(KEY + "thermal_mechanism"));
        registration.addItemStackInfo(Thermal.LAVA_HEATER_ITEM.toStack(), Component.translatable(KEY + "lava_heater"));
        registration.addItemStackInfo(Thermal.BURNER_CONTROLLER_ITEM.toStack(), Component.translatable(KEY + "burner_controller"));
        registration.addItemStackInfo(Thermal.BOILER_MONITOR_ITEM.toStack(), Component.translatable(KEY + "boiler_monitor"));
        registration.addItemStackInfo(Thermal.THERMAL_FAN_EXTENSION_ITEM.toStack(), Component.translatable(KEY + "thermal_fan_extension"));
    }

    private ThermalInfo() {}
}

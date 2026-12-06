package com.more_recipes.even_more_recipes.compat.jei;

import com.more_recipes.even_more_recipes.infrastructure.signals.Signals;

import mezz.jei.api.registration.IRecipeRegistration;
import net.minecraft.network.chat.Component;

/** JEI info pages of the Signals stage (I4): one per block, {@code createevenmorerecipes.info.infrastructure.<id>}. */
final class SignalsInfo {

    static void register(IRecipeRegistration registration) {
        registration.addItemStackInfo(Signals.BELL_ALARM_ITEM.toStack(), Component.translatable(InfrastructureInfo.KEY + "bell_alarm"));
        registration.addItemStackInfo(Signals.FACTORY_SIREN_ITEM.toStack(), Component.translatable(InfrastructureInfo.KEY + "factory_siren"));
        registration.addItemStackInfo(Signals.WARNING_BEACON_ITEM.toStack(), Component.translatable(InfrastructureInfo.KEY + "warning_beacon"));
        registration.addItemStackInfo(Signals.FLOODLIGHT_ITEM.toStack(), Component.translatable(InfrastructureInfo.KEY + "floodlight"));
        registration.addItemStackInfo(Signals.SMOKE_DETECTOR_ITEM.toStack(), Component.translatable(InfrastructureInfo.KEY + "smoke_detector"));
        registration.addItemStackInfo(Signals.EMERGENCY_STOP_ITEM.toStack(), Component.translatable(InfrastructureInfo.KEY + "emergency_stop"));
    }

    private SignalsInfo() {}
}

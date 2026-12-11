package com.more_recipes.even_more_recipes.compat.jei;

import java.util.List;

import com.more_recipes.even_more_recipes.tacz.arsenal.TaczArsenal;

import mezz.jei.api.registration.IRecipeRegistration;
import net.minecraft.network.chat.Component;

/**
 * JEI info pages for TaCZ Arsenal knives, grenades, and shared gun part intermediates.
 */
final class TaczArsenalInfo {

    private static final String KEY = "createevenmorerecipes.info.tacz_arsenal.";

    static void register(IRecipeRegistration registration) {
        registration.addItemStackInfo(List.of(
            TaczArsenal.STAMPED_BRONZE_RECEIVER.toStack(),
            TaczArsenal.MACHINED_STEEL_RECEIVER.toStack(),
            TaczArsenal.HARDENED_HEAVY_RECEIVER.toStack(),
            TaczArsenal.RIFLED_TOOL_STEEL_BARREL.toStack(),
            TaczArsenal.CLOCKWORK_TRIGGER_ASSEMBLY.toStack(),
            TaczArsenal.THERMAL_CORE_ASSEMBLY.toStack()
        ), Component.translatable(KEY + "gun_parts"));

        registration.addItemStackInfo(List.of(
            TaczArsenal.BRONZE_TRENCH_KNIFE.toStack(),
            TaczArsenal.STEEL_COMBAT_KNIFE.toStack(),
            TaczArsenal.TOOL_STEEL_STILETTO.toStack(),
            TaczArsenal.RED_ALLOY_SHOCK_KNIFE.toStack(),
            TaczArsenal.BLAZESTEEL_THERMAL_BLADE.toStack(),
            TaczArsenal.TITANIUM_CARBIDE_KUKRI.toStack()
        ), Component.translatable(KEY + "knives"));

        registration.addItemStackInfo(List.of(
            TaczArsenal.STEEL_FRAG_GRENADE.toStack(),
            TaczArsenal.BLAZESTEEL_THERMITE_GRENADE.toStack(),
            TaczArsenal.PEWTER_FLASHBANG_GRENADE.toStack(),
            TaczArsenal.RED_ALLOY_EMP_GRENADE.toStack(),
            TaczArsenal.STICKY_STEEL_GRENADE.toStack(),
            TaczArsenal.HARDENED_DEMOLITION_CHARGE.toStack()
        ), Component.translatable(KEY + "grenades"));
    }

    private TaczArsenalInfo() {}
}

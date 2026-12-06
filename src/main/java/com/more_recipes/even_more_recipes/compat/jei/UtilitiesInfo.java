package com.more_recipes.even_more_recipes.compat.jei;

import com.more_recipes.even_more_recipes.infrastructure.utility.Utilities;

import mezz.jei.api.registration.IRecipeRegistration;
import net.minecraft.network.chat.Component;

/**
 * JEI "info" pages of Infrastructure stage I5 ({@code createevenmorerecipes.info.infrastructure.<id>}). The numbers in
 * that text (rain fill, burn caps, void rates, lift heights, water use) are copied by hand from {@code FloorDrainBlock},
 * {@code IncineratorBlockEntity}, {@code SteamVentBlockEntity} and {@code CastIronAnvilMenu}: update both together.
 */
final class UtilitiesInfo {

    static void register(IRecipeRegistration registration) {
        registration.addItemStackInfo(Utilities.FLOOR_DRAIN_ITEM.toStack(),
            Component.translatable(InfrastructureInfo.KEY + "floor_drain"));
        registration.addItemStackInfo(Utilities.CAST_IRON_ANVIL_ITEM.toStack(),
            Component.translatable(InfrastructureInfo.KEY + "cast_iron_anvil"));
        registration.addItemStackInfo(Utilities.INCINERATOR_ITEM.toStack(),
            Component.translatable(InfrastructureInfo.KEY + "incinerator"));
        registration.addItemStackInfo(Utilities.STEAM_VENT_ITEM.toStack(),
            Component.translatable(InfrastructureInfo.KEY + "steam_vent"));
    }

    private UtilitiesInfo() {}
}

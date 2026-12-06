package com.more_recipes.even_more_recipes.compat.jei;

import com.more_recipes.even_more_recipes.infrastructure.storage.InfraStorage;

import mezz.jei.api.registration.IRecipeRegistration;
import net.minecraft.network.chat.Component;

/**
 * JEI info pages of Infrastructure stage I7 (Steel Drum, Steel Silo). The numbers in that text (8000 mB, 20 slots per
 * block, 3x3 wide, 24 tall, 16 items every 10 ticks) are copied by hand from {@code SteelDrumBlockEntity} and
 * {@code SteelSiloBlockEntity}: update both together.
 */
final class InfraStorageInfo {

    static void register(IRecipeRegistration registration) {
        registration.addItemStackInfo(InfraStorage.STEEL_DRUM_ITEM.toStack(),
            Component.translatable(InfrastructureInfo.KEY + "steel_drum"));
        registration.addItemStackInfo(InfraStorage.STEEL_SILO_ITEM.toStack(),
            Component.translatable(InfrastructureInfo.KEY + "steel_silo"));
    }

    private InfraStorageInfo() {}
}

package com.more_recipes.even_more_recipes.compat.jei;

import java.util.ArrayList;
import java.util.List;

import com.more_recipes.even_more_recipes.millworks.storage.MillStorage;

import mezz.jei.api.registration.IRecipeRegistration;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.ItemStack;

/** JEI info pages of the Millworks Storage stage (M8): Strongbox, Shipping Container, Pallet Rack, Postbox. */
final class MillworksStorageJEI {

    static void register(IRecipeRegistration registration) {
        registration.addItemStackInfo(MillStorage.STRONGBOX_ITEM.toStack(), Component.translatable(MillworksJEI.KEY + "strongbox"));
        List<ItemStack> containers = new ArrayList<>();
        containers.add(MillStorage.SHIPPING_CONTAINER_ITEM.toStack());
        MillStorage.PAINTED_ITEMS.values().forEach(item -> containers.add(item.toStack()));
        registration.addItemStackInfo(containers, Component.translatable(MillworksJEI.KEY + "shipping_container"));
        registration.addItemStackInfo(MillStorage.PALLET_RACK_ITEM.toStack(), Component.translatable(MillworksJEI.KEY + "pallet_rack"));
        registration.addItemStackInfo(MillStorage.POSTBOX_ITEM.toStack(), Component.translatable(MillworksJEI.KEY + "postbox"));
    }

    private MillworksStorageJEI() {}
}

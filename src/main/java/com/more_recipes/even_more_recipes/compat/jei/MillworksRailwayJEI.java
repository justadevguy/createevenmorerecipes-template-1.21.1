package com.more_recipes.even_more_recipes.compat.jei;

import com.more_recipes.even_more_recipes.millworks.railway.RailWorks;

import mezz.jei.api.registration.IRecipeRegistration;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.ItemStack;

/** JEI info pages of M6b Railway ({@code createevenmorerecipes.info.millworks.<id>}). Numbers are copied from the block entities. */
final class MillworksRailwayJEI {

    private MillworksRailwayJEI() {}

    static void registerRecipes(IRecipeRegistration registration) {
        info(registration, new ItemStack(RailWorks.SEMAPHORE_SIGNAL_ITEM.get()), "semaphore_signal");
        info(registration, new ItemStack(RailWorks.BUFFER_STOP_ITEM.get()), "buffer_stop");
        info(registration, new ItemStack(RailWorks.WATER_CRANE_ITEM.get()), "water_crane");
        info(registration, new ItemStack(RailWorks.TRAIN_LOADING_CHUTE_ITEM.get()), "train_loading_chute");
        info(registration, new ItemStack(RailWorks.CROSSING_GATE_ITEM.get()), "railway_crossing_gate");
    }

    private static void info(IRecipeRegistration registration, ItemStack stack, String id) {
        registration.addItemStackInfo(stack, Component.translatable(MillworksJEI.KEY + id));
    }
}

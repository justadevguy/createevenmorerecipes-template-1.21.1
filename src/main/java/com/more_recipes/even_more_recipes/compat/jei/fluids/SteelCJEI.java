package com.more_recipes.even_more_recipes.compat.jei.fluids;

import com.more_recipes.even_more_recipes.fluids.loading.FluidLoadingArms;
import com.more_recipes.even_more_recipes.fluids.railtank.RailTanks;

import mezz.jei.api.registration.IRecipeRegistration;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.ItemStack;

/** JEI info pages of Fluid Expansion stage F5c: Fluid Loading Arm, Rail Tank, Compressed Rail Tank. */
public final class SteelCJEI {
    private static final String KEY = "createevenmorerecipes.info.fluids.";

    private SteelCJEI() {}

    public static void register(IRecipeRegistration registration) {
        registration.addItemStackInfo(new ItemStack(FluidLoadingArms.FLUID_LOADING_ARM_ITEM.get()),
            Component.translatable(KEY + "fluid_loading_arm"));
        registration.addItemStackInfo(new ItemStack(RailTanks.RAIL_TANK_ITEM.get()), Component.translatable(KEY + "rail_tank"));
        registration.addItemStackInfo(new ItemStack(RailTanks.COMPRESSED_RAIL_TANK_ITEM.get()),
            Component.translatable(KEY + "compressed_rail_tank"));
    }
}

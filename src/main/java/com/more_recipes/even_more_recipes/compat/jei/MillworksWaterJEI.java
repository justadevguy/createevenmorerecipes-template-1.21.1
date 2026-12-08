package com.more_recipes.even_more_recipes.compat.jei;

import com.more_recipes.even_more_recipes.millworks.water.WaterWorks;

import mezz.jei.api.registration.IRecipeRegistration;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.ItemStack;

/**
 * JEI info pages of Millworks M5a Water ({@code createevenmorerecipes.info.millworks.<id>}). The numbers in that text are
 * copied by hand from {@code WaterTowerBlockEntity}, {@code PitcherPumpBlockEntity}, {@code HydraulicRamBlockEntity} and
 * {@code BilgePumpBlockEntity}.
 */
final class MillworksWaterJEI {

    private MillworksWaterJEI() {}

    static void registerRecipes(IRecipeRegistration registration) {
        info(registration, new ItemStack(WaterWorks.WATER_TOWER_ITEM.get()), "water_tower");
        info(registration, new ItemStack(WaterWorks.COMPRESSED_WATER_TOWER_ITEM.get()), "compressed_water_tower");
        info(registration, WaterWorks.PITCHER_PUMP.stack(), "pitcher_pump");
        info(registration, WaterWorks.HYDRAULIC_RAM.stack(), "hydraulic_ram");
        info(registration, WaterWorks.BILGE_PUMP.stack(), "bilge_pump");
    }

    private static void info(IRecipeRegistration registration, ItemStack stack, String id) {
        registration.addItemStackInfo(stack, Component.translatable(MillworksJEI.KEY + id));
    }
}

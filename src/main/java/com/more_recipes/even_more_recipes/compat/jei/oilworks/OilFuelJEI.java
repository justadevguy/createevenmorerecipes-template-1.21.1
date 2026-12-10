package com.more_recipes.even_more_recipes.compat.jei.oilworks;

import com.more_recipes.even_more_recipes.oilworks.fuel.OilFuel;
import com.more_recipes.even_more_recipes.oilworks.vacuum.Vacuums;

import mezz.jei.api.registration.IRecipeRegistration;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.ItemStack;

/** Oil Works S3: JEI info pages of the Vacuum Segment, Vacuum Pump, Jerrycan and Fuel Pump. */
public final class OilFuelJEI {
    private OilFuelJEI() {}

    public static void register(IRecipeRegistration registration) {
        info(registration, Vacuums.SEGMENT_ITEM.toStack(), "vacuum_segment");
        info(registration, Vacuums.PUMP_ITEM.toStack(), "vacuum_pump");
        info(registration, OilFuel.JERRYCAN.toStack(), "jerrycan");
        info(registration, OilFuel.FUEL_PUMP_ITEM.toStack(), "fuel_pump");
    }

    private static void info(IRecipeRegistration registration, ItemStack stack, String id) {
        registration.addItemStackInfo(stack, Component.translatable("createevenmorerecipes.info.fluids." + id));
    }
}

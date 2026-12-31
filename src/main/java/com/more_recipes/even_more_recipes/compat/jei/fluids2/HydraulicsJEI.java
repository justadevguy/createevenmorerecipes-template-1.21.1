package com.more_recipes.even_more_recipes.compat.jei.fluids2;

import com.more_recipes.even_more_recipes.fluids2.hydraulics.Hydraulics;

import mezz.jei.api.registration.IRecipeCatalystRegistration;
import mezz.jei.api.registration.IRecipeRegistration;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.ItemLike;

/**
 * JEI of Fluid Expansion II stage X6 (Hydraulics): info pages ({@code createevenmorerecipes.info.fluids2.<id>}) for the
 * lines, units, motors, accumulator and presses, and the presses as catalysts of Create's pressing and packing pages.
 * Hooked from {@code FluidExpansion2JEI}.
 */
public final class HydraulicsJEI {

    private HydraulicsJEI() {}

    public static void register(IRecipeRegistration registration) {
        info(registration, Hydraulics.LINE_ITEM.toStack(), "hydraulic_line");
        info(registration, Hydraulics.STEEL_LINE_ITEM.toStack(), "steel_hydraulic_line");
        info(registration, Hydraulics.POWER_UNIT_ITEM.toStack(), "hydraulic_power_unit");
        info(registration, Hydraulics.STEEL_POWER_UNIT_ITEM.toStack(), "steel_hydraulic_power_unit");
        info(registration, Hydraulics.MOTOR_ITEM.toStack(), "hydraulic_motor");
        info(registration, Hydraulics.STEEL_MOTOR_ITEM.toStack(), "steel_hydraulic_motor");
        info(registration, Hydraulics.ACCUMULATOR_ITEM.toStack(), "hydraulic_accumulator");
        info(registration, Hydraulics.PRESS_ITEM.toStack(), "hydrostatic_press");
        info(registration, Hydraulics.COMPRESSED_PRESS_ITEM.toStack(), "compressed_hydrostatic_press");
    }

    public static void registerCatalysts(IRecipeCatalystRegistration registration) {
        for (String page : new String[] {"pressing", "packing"}) {
            catalyst(registration, page, Hydraulics.PRESS_ITEM.get());
            catalyst(registration, page, Hydraulics.COMPRESSED_PRESS_ITEM.get());
            catalyst(registration, page, Hydraulics.SUPER_PRESS_ITEM.get());
        }
    }

    private static void catalyst(IRecipeCatalystRegistration registration, String page, ItemLike machine) {
        registration.getJeiHelpers().getRecipeType(ResourceLocation.fromNamespaceAndPath("create", page))
            .ifPresent(type -> registration.addRecipeCatalysts(type, machine));
    }

    private static void info(IRecipeRegistration registration, ItemStack stack, String id) {
        registration.addItemStackInfo(stack, Component.translatable("createevenmorerecipes.info.fluids2." + id));
    }
}

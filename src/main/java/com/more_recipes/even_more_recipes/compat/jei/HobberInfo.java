package com.more_recipes.even_more_recipes.compat.jei;

import java.util.List;

import com.more_recipes.even_more_recipes.fabrication.hobber.GearHobbers;

import mezz.jei.api.registration.IRecipeRegistration;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.ItemStack;

/**
 * JEI info pages of the Gear Hobber and its Hobs ({@code createevenmorerecipes.info.fabrication.gear_hobber*}). The numbers
 * in that text are copied by hand from {@code GearHobbers} and {@code GearHobberBlockEntity}: update them together.
 */
final class HobberInfo {

    private static final String KEY = "createevenmorerecipes.info.fabrication.";

    static void register(IRecipeRegistration registration) {
        registration.addItemStackInfo(List.of(GearHobbers.HOBBER.stack()),
            Component.translatable(KEY + "gear_hobber"), Component.translatable(KEY + "gear_hobber_coolant"));
        registration.addItemStackInfo(List.<ItemStack>of(GearHobbers.IRON_HOB.toStack(), GearHobbers.BRONZE_HOB.toStack(),
            GearHobbers.CAST_IRON_HOB.toStack(), GearHobbers.STEEL_HOB.toStack(), GearHobbers.BLAZESTEEL_HOB.toStack()),
            Component.translatable(KEY + "hobs"));
    }

    private HobberInfo() {}
}

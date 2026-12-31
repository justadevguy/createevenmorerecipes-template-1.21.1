package com.more_recipes.even_more_recipes.compat.jei;

import java.util.List;

import com.more_recipes.even_more_recipes.CreateEvenMoreRecipes;
import com.more_recipes.even_more_recipes.tacz.arsenal.GrenadeItem.GrenadeKind;
import com.more_recipes.even_more_recipes.tacz.frontline.Frontline;
import com.more_recipes.even_more_recipes.tacz.frontline.FrontlineMeleeItem;

import mezz.jei.api.registration.IRecipeRegistration;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.ItemStack;

/** JEI info pages of TaCZ Frontline (lang {@code createevenmorerecipes.info.tacz_frontline.*}). */
final class FrontlineInfo {

    private static final String KEY = "createevenmorerecipes.info.tacz_frontline.";

    static void register(IRecipeRegistration registration) {
        ItemStack gunsmith = CreateEvenMoreRecipes.COMPRESSED_MECHANICAL_GUNSMITH_ITEM.toStack();
        registration.addItemStackInfo(List.of(gunsmith), Component.translatable(KEY + "compressed_gunsmith"));
        registration.addItemStackInfo(List.of(gunsmith), Component.translatable(KEY + "guns"));
        registration.addItemStackInfo(List.of(gunsmith), Component.translatable(KEY + "finishes"));
        registration.addItemStackInfo(List.of(gunsmith), Component.translatable(KEY + "ammo"));
        registration.addItemStackInfo(
            java.util.Arrays.stream(FrontlineMeleeItem.Kind.values()).map(k -> new ItemStack(Frontline.melee(k))).toList(),
            Component.translatable(KEY + "melee"));
        registration.addItemStackInfo(
            java.util.Arrays.stream(GrenadeKind.values()).filter(k -> k.ordinal() >= GrenadeKind.MOLOTOV.ordinal() && k.ordinal() <= GrenadeKind.CALTROPS.ordinal())
                .map(k -> new ItemStack(Frontline.grenade(k))).toList(),
            Component.translatable(KEY + "throwables"));
    }

    private FrontlineInfo() {}
}

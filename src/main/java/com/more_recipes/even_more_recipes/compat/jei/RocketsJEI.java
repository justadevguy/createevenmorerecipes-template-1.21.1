package com.more_recipes.even_more_recipes.compat.jei;

import java.util.List;

import com.more_recipes.even_more_recipes.tacz.rockets.Rockets;

import mezz.jei.api.registration.IRecipeRegistration;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.ItemStack;

/** JEI info pages of the TaCZ Rockets. Numbers in the lang text are copied from {@code RocketBehavior}. */
final class RocketsJEI {

    private static final String KEY = "createevenmorerecipes.info.tacz_rockets.";

    static void registerRecipes(IRecipeRegistration registration) {
        registration.addItemStackInfo(List.of(new ItemStack(Rockets.ROCKET_MECHANISM.get())), Component.translatable(KEY + "mechanism"));
        registration.addItemStackInfo(List.of(new ItemStack(Rockets.GUIDANCE_MODULE.get())), Component.translatable(KEY + "guided"));
        registration.addItemStackInfo(List.of(new ItemStack(Rockets.BOMBLET_DISPENSER.get())), Component.translatable(KEY + "cluster"));
        registration.addItemStackInfo(List.of(new ItemStack(Rockets.WARHEAD_CASING.get())), Component.translatable(KEY + "blocks"));
    }

    private RocketsJEI() {}
}

package com.more_recipes.even_more_recipes.compat.jei;

import java.util.List;

import com.more_recipes.even_more_recipes.smart_pump.SmartPumps;

import mezz.jei.api.registration.IRecipeRegistration;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.ItemStack;

/** One JEI info page for all 14 Smart Mechanical Pumps ({@code createevenmorerecipes.jei.info.smart_mechanical_pump}). */
final class SmartPumpInfo {

    static void register(IRecipeRegistration registration) {
        List<ItemStack> pumps = SmartPumps.ALL.stream().map(entry -> entry.item().toStack()).toList();
        registration.addItemStackInfo(pumps, Component.translatable("createevenmorerecipes.jei.info.smart_mechanical_pump"));
    }

    private SmartPumpInfo() {}
}

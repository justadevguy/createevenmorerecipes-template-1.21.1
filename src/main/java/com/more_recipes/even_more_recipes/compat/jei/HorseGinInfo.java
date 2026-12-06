package com.more_recipes.even_more_recipes.compat.jei;

import java.util.List;

import com.more_recipes.even_more_recipes.frontier.horse_gin.HorseGins;

import mezz.jei.api.registration.IRecipeRegistration;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.ItemStack;

/**
 * JEI "info" page of the Horse Gin (FR5): how to harness an animal, the size classes and the harness bonuses. The numbers
 * in {@code createevenmorerecipes.info.frontier.horse_gin} are copied by hand from {@code HorseGinBlockEntity}; update both together.
 */
final class HorseGinInfo {

    static void register(IRecipeRegistration registration) {
        registration.addItemStackInfo(List.of(new ItemStack(HorseGins.HORSE_GIN.get())),
            Component.translatable("createevenmorerecipes.info.frontier.horse_gin"));
    }

    private HorseGinInfo() {}
}

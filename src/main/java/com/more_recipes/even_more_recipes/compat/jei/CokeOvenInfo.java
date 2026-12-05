package com.more_recipes.even_more_recipes.compat.jei;

import com.more_recipes.even_more_recipes.workshop.coke_oven.CokeOvens;
import com.more_recipes.even_more_recipes.workshop.coke_oven.TreatedWood;

import mezz.jei.api.registration.IRecipeRegistration;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.ItemStack;

/**
 * JEI info pages of the Coke Oven line ({@code createevenmorerecipes.info.workshop.coke_*}, {@code treated_wood}). The
 * numbers in that text are copied by hand from {@code CokeOvenBlockEntity} and the recipes in {@code recipe/coking/}.
 */
final class CokeOvenInfo {

    private static final String KEY = "createevenmorerecipes.info.workshop.";

    static void register(IRecipeRegistration registration) {
        Component oven = Component.translatable(KEY + "coke_oven");
        registration.addItemStackInfo(CokeOvens.CONTROLLER.stack(), oven);
        registration.addItemStackInfo(CokeOvens.BRICKS_ITEM.toStack(), oven);
        registration.addItemStackInfo(CokeOvens.VALVE.stack(), Component.translatable(KEY + "coke_oven_valve"));
        Component compressed = Component.translatable(KEY + "compressed_coke_oven");
        registration.addItemStackInfo(CokeOvens.COMPRESSED_CONTROLLER.stack(), compressed);
        registration.addItemStackInfo(CokeOvens.COMPRESSED_BRICKS_ITEM.toStack(), compressed);
        registration.addItemStackInfo(CokeOvens.COMPRESSED_VALVE.stack(), Component.translatable(KEY + "coke_oven_valve"));
        registration.addItemStackInfo(CokeOvens.COKE.toStack(), Component.translatable(KEY + "coke"));
        registration.addItemStackInfo(CokeOvens.COKE_BLOCK_ITEM.toStack(), Component.translatable(KEY + "coke"));
        Component treated = Component.translatable(KEY + "treated_wood");
        for (ItemStack stack : TreatedWood.tabItems())
            registration.addItemStackInfo(stack, treated);
    }

    private CokeOvenInfo() {}
}

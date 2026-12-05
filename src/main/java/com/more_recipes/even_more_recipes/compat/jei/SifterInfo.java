package com.more_recipes.even_more_recipes.compat.jei;

import java.util.List;

import com.more_recipes.even_more_recipes.workshop.sifter.Sifters;

import mezz.jei.api.registration.IRecipeRegistration;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.ItemStack;

/**
 * JEI info pages of the Kinetic Sifter and its meshes ({@code createevenmorerecipes.info.workshop.sifter*}). The
 * numbers in that text are copied by hand from {@code tools/workshop/gen_sifter_recipes.py} and {@code Sifters}: update
 * them together.
 */
final class SifterInfo {

    private static final String KEY = "createevenmorerecipes.info.workshop.";

    static void register(IRecipeRegistration registration) {
        registration.addItemStackInfo(List.of(Sifters.SIFTER.stack(), Sifters.COMPRESSED_SIFTER.stack()),
            Component.translatable(KEY + "sifter"), Component.translatable(KEY + "sifter_loot"));
        registration.addItemStackInfo(List.<ItemStack>of(Sifters.STRING_MESH.toStack(), Sifters.NETTING_MESH.toStack(),
            Sifters.IRON_MESH.toStack(), Sifters.BRONZE_MESH.toStack()), Component.translatable(KEY + "sifter_meshes"));
    }

    private SifterInfo() {}
}

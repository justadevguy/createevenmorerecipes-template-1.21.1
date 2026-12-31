package com.more_recipes.even_more_recipes.compat.jei;

import com.more_recipes.even_more_recipes.supercompressed.Supercompressed;

import mezz.jei.api.registration.IRecipeRegistration;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.ItemStack;

/**
 * One JEI info page per Supercompressed block ({@code createevenmorerecipes.info.supercompressed.<id>}), written by
 * {@code tools/supercompressed/gen_supercompressed.py} from the same summary as the tooltip (numbers copied from the Java
 * by hand: change them together). The list is the Supercompressed creative tab, so a new machine needs no entry here.
 */
final class SupercompressedInfo {

    private static final String KEY = "createevenmorerecipes.info.supercompressed.";

    static void register(IRecipeRegistration registration) {
        for (ItemStack stack : Supercompressed.tabItems()) {
            String id = BuiltInRegistries.ITEM.getKey(stack.getItem()).getPath();
            registration.addItemStackInfo(stack, Component.translatable(KEY + id));
        }
    }

    private SupercompressedInfo() {}
}

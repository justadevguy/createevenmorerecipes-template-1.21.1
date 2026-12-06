package com.more_recipes.even_more_recipes.compat.jei;

import com.more_recipes.even_more_recipes.frontier.copper_tools.CopperTools;

import mezz.jei.api.registration.IRecipeRegistration;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.Item;
import net.neoforged.neoforge.registries.DeferredItem;

/**
 * JEI info page of the Copper Tools ({@code createevenmorerecipes.info.frontier.copper_tools}). The numbers in that text
 * are copied by hand from {@code CopperTool} (1 in 120, speed factors) and {@code CopperTools.TIER}.
 */
final class CopperToolsInfo {

    static void register(IRecipeRegistration registration) {
        Component info = Component.translatable("createevenmorerecipes.info.frontier.copper_tools");
        for (DeferredItem<? extends Item> tool : CopperTools.tools())
            registration.addItemStackInfo(tool.toStack(), info);
    }

    private CopperToolsInfo() {}
}

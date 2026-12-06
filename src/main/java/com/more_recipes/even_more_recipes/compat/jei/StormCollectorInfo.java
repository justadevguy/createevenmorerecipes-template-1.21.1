package com.more_recipes.even_more_recipes.compat.jei;

import com.more_recipes.even_more_recipes.frontier.storm.StormCollectors;

import mezz.jei.api.registration.IRecipeRegistration;
import net.minecraft.network.chat.Component;

/**
 * JEI "info" pages of the Storm Collector ({@code createevenmorerecipes.info.frontier.storm_collector} and
 * {@code ...fulgurite}). The numbers in that text (charge cap, strike, rain and thunder charge, 5% bolt every 600 ticks,
 * 100 charge per un-oxidising, 10 ticks per item) are copied by hand from {@code StormCollectorBlockEntity}: update both.
 */
final class StormCollectorInfo {

    static void register(IRecipeRegistration registration) {
        registration.addItemStackInfo(StormCollectors.STORM_COLLECTOR_ITEM.toStack(),
            Component.translatable("createevenmorerecipes.info.frontier.storm_collector"));
        registration.addItemStackInfo(StormCollectors.FULGURITE.toStack(),
            Component.translatable("createevenmorerecipes.info.frontier.fulgurite"));
    }

    private StormCollectorInfo() {}
}

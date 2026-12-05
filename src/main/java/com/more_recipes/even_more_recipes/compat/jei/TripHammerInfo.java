package com.more_recipes.even_more_recipes.compat.jei;

import java.util.List;

import com.more_recipes.even_more_recipes.ore_processing.OreProcessing;
import com.more_recipes.even_more_recipes.workshop.trip_hammer.HammerTiers;
import com.more_recipes.even_more_recipes.workshop.trip_hammer.TripHammers;

import mezz.jei.api.registration.IRecipeRegistration;
import net.minecraft.network.chat.Component;

/**
 * JEI info pages of the Trip Anvil and Trip Hammer ({@code createevenmorerecipes.info.workshop.trip_*}): repair,
 * merge, prior-work reset and lubrication. The numbers in that text are copied by hand from {@code HammerHeads} and
 * {@code TripHammerBlockEntity}: update both together.
 */
final class TripHammerInfo {

    private static final String KEY = "createevenmorerecipes.info.workshop.";

    static void register(IRecipeRegistration registration) {
        registration.addItemStackInfo(TripHammers.TRIP_HAMMER_ITEM.toStack(),
            Component.translatable(KEY + "trip_hammer"), Component.translatable(KEY + "trip_hammer_jobs"),
            Component.translatable(KEY + "trip_hammer_oil"));
        registration.addItemStackInfo(TripHammers.TRIP_ANVIL_ITEM.toStack(), Component.translatable(KEY + "trip_anvil"));
        registration.addItemStackInfo(OreProcessing.SLAG.toStack(), Component.translatable(KEY + "slag_reset"));
        // The higher tiers (HammerTiers): numbers from TripHammerBlockEntity, ParallelTripHammerBlock and ParallelTier.
        registration.addItemStackInfo(HammerTiers.COMPRESSED_TRIP_HAMMER_ITEM.toStack(),
            Component.translatable(KEY + "compressed_trip_hammer"));
        registration.addItemStackInfo(List.of(HammerTiers.PARALLEL_TRIP_HAMMER_ITEM.toStack(),
                HammerTiers.ROUTED_TRIP_HAMMER_ITEM.toStack(), HammerTiers.COMPRESSED_PARALLEL_TRIP_HAMMER_ITEM.toStack()),
            Component.translatable(KEY + "parallel_trip_hammer"),
            Component.translatable(KEY + "routed_trip_hammer"));
    }

    private TripHammerInfo() {}
}

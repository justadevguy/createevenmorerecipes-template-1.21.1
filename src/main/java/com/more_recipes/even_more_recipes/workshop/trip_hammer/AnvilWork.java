package com.more_recipes.even_more_recipes.workshop.trip_hammer;

import java.util.List;

import net.minecraft.world.item.ItemStack;

/**
 * One piece of work a Trip Hammer found for the stack on its anvil (see {@link HammerHead#find}). It may take
 * several strikes; when the last one lands the hammer takes {@link #inputCount()} items (times the runs) from the
 * anvil stack, calls {@link #apply} and puts the results on the anvil in their place.
 */
public interface AnvilWork {

    /** What kind of work this is (advancements, goggles). */
    enum Kind { FORGE, REPAIR, MERGE, RESET, GRIND }

    Kind kind();

    /** Strikes before the work happens (1 for repairs, merges and resets; {@code processing_time} for forging). */
    int strikes();

    /** Items of the anvil stack one run takes. */
    int inputCount();

    /** Whether several runs may happen on one strike (a Compressed hammer's whole-stack batches). */
    default boolean batchable() {
        return false;
    }

    /**
     * Performs {@code runs} runs on a copy of the anvil items they take ({@code runs x inputCount()} of them) and
     * returns what goes back on the anvil instead. May take items from the hammer's supply slot. Server only.
     */
    List<ItemStack> apply(TripHammerBlockEntity hammer, ItemStack taken, int runs);
}

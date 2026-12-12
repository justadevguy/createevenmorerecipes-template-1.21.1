package com.more_recipes.even_more_recipes.transport.belt;

import com.more_recipes.even_more_recipes.transport.TransportTier;

import org.jetbrains.annotations.Nullable;

/**
 * The tier of the Belt Connector being used right now. Create builds a belt chain in one static call, so the connector item sets
 * this around it and the belt block entity constructor (see {@code BeltBlockEntityMixin}) reads it. Server thread only.
 */
public final class BeltTierContext {

    @Nullable
    private static TransportTier pending;

    private BeltTierContext() {}

    @Nullable
    public static TransportTier pending() {
        return pending;
    }

    public static void set(@Nullable TransportTier tier) {
        pending = tier;
    }
}

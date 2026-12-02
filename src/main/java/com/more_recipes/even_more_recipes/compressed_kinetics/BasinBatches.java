package com.more_recipes.even_more_recipes.compressed_kinetics;

/** Shared tuning for the compressed basin machines (press and mixer). */
public final class BasinBatches {

    /**
     * Basin recipes applied per press stroke or mix. Each one still has to match (and its outputs fit), so it stops
     * early when the basin runs out of ingredients or room.
     */
    public static final int BATCHES = 8;

    private BasinBatches() {}
}

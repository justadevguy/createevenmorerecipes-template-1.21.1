package com.more_recipes.even_more_recipes.postal.shop;

import java.util.UUID;

import javax.annotation.Nullable;

/** A block entity tuned to a logistics network (the {@code Freq} of its tuned block item); a Stock Catalog can read it. */
public interface NetworkTuned {

    /** The network, or null when the block was placed untuned. */
    @Nullable
    UUID network();
}

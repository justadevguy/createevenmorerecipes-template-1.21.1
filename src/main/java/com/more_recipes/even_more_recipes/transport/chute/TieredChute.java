package com.more_recipes.even_more_recipes.transport.chute;

import com.more_recipes.even_more_recipes.transport.TransportTier;

/** Marks the block entities of our tier chutes (plain and filtered), which link only to chutes of their own tier. */
public interface TieredChute {
    TransportTier chuteTier();
}

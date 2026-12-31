package com.more_recipes.even_more_recipes.pyro;

/**
 * A fuel burner that leaves ash and soot behind. An Ash Pan right under it ({@code pos.below()}) drains {@link #takeBurnedTicks}
 * every 20 ticks and turns the burn time into Wood Ash and Soot at {@link #ashRate} / {@link #sootRate} items per 1000 burn ticks
 * (see {@link PyroFuels}). Implement it on the block entity; Create's Blaze Burner (regular fuel only) is handled by the pan itself.
 */
public interface AshSource {

    /** Burn ticks spent since the last call (and reset to 0): 0 while idle. */
    int takeBurnedTicks();

    default float ashRate() {
        return PyroFuels.DEFAULT_ASH;
    }

    default float sootRate() {
        return PyroFuels.DEFAULT_SOOT;
    }
}

package com.more_recipes.even_more_recipes.foundry.heat;

/**
 * Implemented by a block entity a Hot Blast Stove can blow into (the block on the stove's FACING side): the Blast
 * Furnace Tuyere, the Bessemer Converter and the Coke Firebox. The stove calls {@link #onHotBlast} on the server once
 * per tick while it blows. Like {@code BellowsTarget}, the target keeps what it got this tick and reads it on its own
 * tick (a value older than 20 ticks counts as no blast).
 */
public interface HotBlastTarget {

    /**
     * @param strength 0 to 1: the strength of the air blown into the stove (the Bellows behind it, summed and capped at 1)
     * @param grade    how hot the air is
     */
    void onHotBlast(float strength, BlastGrade grade);
}

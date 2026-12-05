package com.more_recipes.even_more_recipes.workshop.bellows;

/**
 * Implemented by a block entity that a {@link BellowsBlockEntity} can blow into (the block directly in front of the
 * Bellows). The Bellows calls {@link #onBellows} on the server once per tick while it turns, so the target can speed
 * its own work up. The Coke Oven of a later stage is the first such machine.
 */
public interface BellowsTarget {

    /**
     * Called every server tick while a Bellows blows into this block entity.
     *
     * @param strength 0 to 1: the Bellows's speed as a fraction of 256 RPM (1 = full blast)
     */
    void onBellows(float strength);
}

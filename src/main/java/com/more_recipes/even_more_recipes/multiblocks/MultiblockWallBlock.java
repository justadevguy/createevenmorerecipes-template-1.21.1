package com.more_recipes.even_more_recipes.multiblocks;

import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.TransparentBlock;

/**
 * Passive shell block for Grand Multiblocks: NO BlockEntity and NO ticker, so even massive
 * structures cost zero per-tick overhead.
 */
public class MultiblockWallBlock extends Block {
    public MultiblockWallBlock(Properties properties) {
        super(properties);
    }

    /** Translucent glazing variant for the Industrial Greenhouse Dome. */
    public static class Glass extends TransparentBlock {
        public Glass(Properties properties) {
            super(properties);
        }
    }
}

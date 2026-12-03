package com.more_recipes.even_more_recipes.advanced_logistics.links;

import com.simibubi.create.AllBlocks;

import net.minecraft.world.level.block.state.BlockState;

/**
 * Advanced Display Link helpers (the mixin package can't hold helper classes). Create only checks a Display Link's
 * reach when the link is placed ({@link AdvancedDisplayLinkBlockItem}). Two places look for Create's own block and
 * are widened: {@code DisplayLinkBlockMixin} (sources pushing updates to the links next to them) and
 * {@code DisplayTargetMixin} (display lines a link has reserved).
 */
public final class AdvancedDisplayLink {

    /** Reach as a multiple of Create's {@code displayLinkRange} server config (default 64, so 256). */
    public static final int RANGE_MULTIPLIER = 4;

    /** Create's "is this a Display Link" block check, also accepting the Advanced Display Link. */
    public static boolean isDisplayLink(Object entry, BlockState state, boolean original) {
        return original || entry == AllBlocks.DISPLAY_LINK && state.getBlock() instanceof AdvancedDisplayLinkBlock;
    }

    private AdvancedDisplayLink() {}
}

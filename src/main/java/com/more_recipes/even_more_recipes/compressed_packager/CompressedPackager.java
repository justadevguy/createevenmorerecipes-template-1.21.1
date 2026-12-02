package com.more_recipes.even_more_recipes.compressed_packager;

import com.simibubi.create.AllBlocks;

import net.minecraft.world.level.block.state.BlockState;

/** Helpers shared by the packager mixins (the mixin package can't hold helper classes). */
public final class CompressedPackager {

    /** Create's "is this a packager block" check ({@code AllBlocks.PACKAGER.has}), also accepting ours. */
    public static boolean isPackager(Object entry, BlockState state, boolean original) {
        return original || entry == AllBlocks.PACKAGER && state.getBlock() instanceof CompressedPackagerBlock;
    }

    private CompressedPackager() {}
}

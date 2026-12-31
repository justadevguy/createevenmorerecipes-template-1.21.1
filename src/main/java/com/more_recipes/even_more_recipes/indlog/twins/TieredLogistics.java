package com.more_recipes.even_more_recipes.indlog.twins;

import com.more_recipes.even_more_recipes.compressed_kinetics.CompressionTier;

import net.minecraft.world.level.block.state.BlockState;

/** A logistics block that comes in plain, Compressed and Supercompressed versions of one class (Line Feeder, Container Packager, Pumping Station). */
public interface TieredLogistics {

    CompressionTier logisticsTier();

    /** The tier of a block state (NONE for any other block). */
    static CompressionTier of(BlockState state) {
        return state.getBlock() instanceof TieredLogistics tiered ? tiered.logisticsTier() : CompressionTier.NONE;
    }

    /** Fluid or batch throughput relative to the plain machine: 1, 8, 24 (as the Fluid Expansion III twins). */
    static int throughput(CompressionTier tier) {
        return switch (tier) {
            case NONE, CALLOY -> 1;
            case COMPRESSED -> 8;
            case SUPER -> 24;
        };
    }
}

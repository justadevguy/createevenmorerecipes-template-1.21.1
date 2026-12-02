package com.more_recipes.even_more_recipes.compressed_pipes;

import com.simibubi.create.content.fluids.FluidPropagator;

import net.minecraft.core.BlockPos;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;

/**
 * Marks a compressed pipe-network block (pipe, encased/glass pipe, pump, ...).
 *
 * Compressed and normal pipe networks are kept apart: a pipe-network block never connects to one of the
 * other kind. Fluid containers (tanks, basins, ...) are not pipe-network blocks, so both kinds connect to them.
 */
public interface CompressedFluidBlock {

    static boolean isCompressed(BlockState state) {
        return state.getBlock() instanceof CompressedFluidBlock;
    }

    /**
     * True if a pipe-network block of the given kind must not connect to the block at {@code neighbourPos},
     * because that block is part of a pipe network of the other kind.
     */
    static boolean isOtherNetwork(boolean selfCompressed, BlockGetter world, BlockPos neighbourPos, BlockState neighbour) {
        // Don't load chunks just to check a neighbour.
        if (world instanceof Level level && !level.isLoaded(neighbourPos))
            return false;
        if (FluidPropagator.getPipe(world, neighbourPos) == null)
            return false;
        return isCompressed(neighbour) != selfCompressed;
    }
}

package com.more_recipes.even_more_recipes.tiered_fluids;

import java.util.Objects;

import org.jetbrains.annotations.Nullable;

import com.simibubi.create.content.fluids.FluidPropagator;

import net.minecraft.core.BlockPos;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;

/**
 * One of our tiered fluid blocks (see FluidTier).
 *
 * Pipe networks of different tiers are kept apart: a pipe-network block (pipe, encased/glass pipe, pump,
 * smart pipe, valve) never connects to one of another tier, and Create's copper blocks count as their own
 * tier (null). Fluid containers (tanks, basins, ...) are not pipe-network blocks, so every tier connects to them.
 */
public interface TieredFluidBlock {

    FluidTier tier();

    /**
     * True if a pipe-network block of the given tier (null = Create's) must not connect to the block at
     * {@code neighbourPos}, because that block is part of a pipe network of another tier.
     */
    static boolean isOtherNetwork(@Nullable FluidTier self, BlockGetter world, BlockPos neighbourPos, BlockState neighbour) {
        // Don't load chunks just to check a neighbour.
        if (world instanceof Level level && !level.isLoaded(neighbourPos))
            return false;
        if (FluidPropagator.getPipe(world, neighbourPos) == null)
            return false;
        return !Objects.equals(FluidTier.of(neighbour), self);
    }
}

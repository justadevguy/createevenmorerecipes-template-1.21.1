package com.more_recipes.even_more_recipes.casing_expansion.chain;

import org.jetbrains.annotations.Nullable;

import com.more_recipes.even_more_recipes.casing_expansion.CasingTier;
import com.simibubi.create.AllBlocks;
import com.simibubi.create.content.kinetics.chainConveyor.ChainConveyorBlockEntity;

import net.minecraft.core.BlockPos;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;

/**
 * Shared helpers for tiered Chain Conveyors (cross-tier linking range, launch speed, and Create widening checks).
 */
public final class ChainConveyorTierHelper {

    public static final int CREATE_DEFAULT_RANGE = 32;

    /** Widens {@code AllBlocks.CHAIN_CONVEYOR.has(state)} checks to include our tiered conveyors. */
    public static boolean isChainConveyor(Object entry, BlockState state, boolean original) {
        return original || entry == AllBlocks.CHAIN_CONVEYOR && state.getBlock() instanceof TieredChainConveyorBlock;
    }

    @Nullable
    public static CasingTier tierOf(@Nullable ChainConveyorBlockEntity be) {
        return be instanceof TieredChainConveyorBlockEntity tiered ? tiered.tier() : null;
    }

    public static int rangeOf(@Nullable ChainConveyorBlockEntity be) {
        CasingTier tier = tierOf(be);
        return tier == null ? CREATE_DEFAULT_RANGE : tier.chainRange;
    }

    public static float speedOf(@Nullable ChainConveyorBlockEntity be) {
        CasingTier tier = tierOf(be);
        return tier == null ? 1.0f : tier.chainSpeedMultiplier;
    }

    /** Incremental cross-tier range: the shorter of the two hubs' ranges. */
    public static int linkRange(Level level, BlockPos a, BlockPos b) {
        ChainConveyorBlockEntity beA = level.getBlockEntity(a) instanceof ChainConveyorBlockEntity c ? c : null;
        ChainConveyorBlockEntity beB = level.getBlockEntity(b) instanceof ChainConveyorBlockEntity c ? c : null;
        return Math.min(rangeOf(beA), rangeOf(beB));
    }

    /** Incremental cross-tier speed: the lower tier hub governs travel speed on the link. */
    public static float linkSpeed(@Nullable ChainConveyorBlockEntity a, @Nullable ChainConveyorBlockEntity b) {
        return Math.min(speedOf(a), speedOf(b));
    }

    private ChainConveyorTierHelper() {}
}

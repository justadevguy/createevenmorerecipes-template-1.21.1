package com.more_recipes.even_more_recipes.oilworks.offshore;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.tags.FluidTags;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.material.Fluid;
import net.minecraft.world.level.material.FluidState;
import net.neoforged.neoforge.fluids.BaseFlowingFluid;

/**
 * The fluid of the {@code oil_slick}: a normal flowing fluid that floats. It never flows down into water (so it spreads over
 * the surface instead of replacing the water), and it never flows into an {@link OilBoomBlock}.
 */
public final class OilSlickFluid {
    private OilSlickFluid() {}

    /** True if a slick may not spread into {@code toState} in {@code direction}. */
    static boolean blocked(Direction direction, BlockState toState, FluidState toFluid) {
        return toState.getBlock() instanceof OilBoomBlock || direction == Direction.DOWN && toFluid.is(FluidTags.WATER);
    }

    public static class Source extends BaseFlowingFluid.Source {
        public Source(Properties properties) {
            super(properties);
        }

        @Override
        protected boolean canSpreadTo(BlockGetter level, BlockPos fromPos, BlockState fromState, Direction direction, BlockPos toPos,
                                      BlockState toState, FluidState toFluid, Fluid fluid) {
            return !blocked(direction, toState, toFluid) && super.canSpreadTo(level, fromPos, fromState, direction, toPos, toState, toFluid, fluid);
        }
    }

    public static class Flowing extends BaseFlowingFluid.Flowing {
        public Flowing(Properties properties) {
            super(properties);
        }

        @Override
        protected boolean canSpreadTo(BlockGetter level, BlockPos fromPos, BlockState fromState, Direction direction, BlockPos toPos,
                                      BlockState toState, FluidState toFluid, Fluid fluid) {
            return !blocked(direction, toState, toFluid) && super.canSpreadTo(level, fromPos, fromState, direction, toPos, toState, toFluid, fluid);
        }
    }
}

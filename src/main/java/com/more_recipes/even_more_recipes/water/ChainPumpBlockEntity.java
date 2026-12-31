package com.more_recipes.even_more_recipes.water;

import org.jetbrains.annotations.Nullable;
import com.more_recipes.even_more_recipes.util.device.KineticDevice;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.tags.FluidTags;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.LiquidBlock;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.material.FluidState;
import net.neoforged.neoforge.capabilities.Capabilities;
import net.neoforged.neoforge.fluids.FluidStack;
import net.neoforged.neoforge.fluids.capability.IFluidHandler;
import net.neoforged.neoforge.fluids.capability.templates.FluidTank;

/** Lifts source blocks of any liquid from up to {@link #DEPTH} blocks straight below, with no pipes. */
public class ChainPumpBlockEntity extends KineticDevice {
    public static final int DEPTH = 32;
    public static final int LIFT = 1000;

    private final FluidTank output = parts.output("lifted", 4000);
    private @Nullable BlockPos found;
    private long surveyed = -100;

    public ChainPumpBlockEntity(BlockEntityType<?> type, BlockPos pos, BlockState state) {
        super(type, pos, state);
        parts.cycle(40).minRpm(16).perRpm(64)
            .when(this::sourceBelow)
            .room(() -> output.fill(new FluidStack(level.getFluidState(found).getType(), LIFT), IFluidHandler.FluidAction.SIMULATE) == LIFT)
            .then(this::lift);
    }

    private boolean sourceBelow() {
        if (level.getGameTime() - surveyed >= 20 || found != null && !level.getFluidState(found).isSource()) {
            surveyed = level.getGameTime();
            found = survey();
        }
        return found != null;
    }

    private @Nullable BlockPos survey() {
        for (int depth = 1; depth <= DEPTH; depth++) {
            BlockPos at = worldPosition.below(depth);
            if (!level.isLoaded(at))
                return null;
            BlockState state = level.getBlockState(at);
            FluidState fluid = state.getFluidState();
            if (fluid.isSource() && state.getBlock() instanceof LiquidBlock)
                return at;
            if (fluid.isEmpty() && state.blocksMotion())
                return null;
        }
        return null;
    }

    private void lift() {
        FluidState fluid = level.getFluidState(found);
        if (!fluid.isSource())
            return;
        output.fill(new FluidStack(fluid.getType(), LIFT), IFluidHandler.FluidAction.EXECUTE);
        if (!endless(fluid)) {
            level.setBlockAndUpdate(found, Blocks.AIR.defaultBlockState());
            surveyed = -100;
        }
    }

    /** Water that refills itself (two source neighbours) is not used up. */
    private boolean endless(FluidState fluid) {
        if (!fluid.is(FluidTags.WATER))
            return false;
        int beside = 0;
        for (Direction side : Direction.Plane.HORIZONTAL) {
            FluidState other = level.getFluidState(found.relative(side));
            if (other.isSource() && other.is(FluidTags.WATER))
                beside++;
        }
        return beside >= 2;
    }

    @Override
    public void tick() {
        super.tick();
        if (level == null || level.isClientSide || output.isEmpty() || level.getGameTime() % 10 != 0)
            return;
        IFluidHandler above = level.getCapability(Capabilities.FluidHandler.BLOCK, worldPosition.above(), Direction.DOWN);
        if (above == null)
            return;
        int moved = above.fill(output.getFluid().copy(), IFluidHandler.FluidAction.EXECUTE);
        if (moved > 0) {
            output.drain(moved, IFluidHandler.FluidAction.EXECUTE);
            parts.changed();
        }
    }
}

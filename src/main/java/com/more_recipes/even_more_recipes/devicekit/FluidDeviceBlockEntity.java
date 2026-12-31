package com.more_recipes.even_more_recipes.devicekit;

import java.util.ArrayList;
import java.util.List;

import org.jetbrains.annotations.Nullable;

import com.more_recipes.even_more_recipes.util.device.KineticDevice;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.tags.FluidTags;
import net.minecraft.tags.TagKey;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.LiquidBlock;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.material.FluidState;
import net.neoforged.neoforge.capabilities.Capabilities;
import net.neoforged.neoforge.fluids.FluidStack;
import net.neoforged.neoforge.fluids.capability.IFluidHandler;
import net.neoforged.neoforge.fluids.capability.templates.FluidTank;

/** The block entity of every {@link DeviceKit#fluid} device. It pushes what it made to any neighbour by itself. */
public class FluidDeviceBlockEntity extends KineticDevice {

    private static final int TANK = 4000;
    private static final String[] NAMES = { "kit_in", "kit_second" };

    private final FluidDeviceSpec spec;
    private final List<FluidTank> inputs = new ArrayList<>(2);
    private final FluidTank output;
    private @Nullable BlockPos found;
    private long surveyed = -100;

    public FluidDeviceBlockEntity(BlockEntityType<?> type, BlockPos pos, BlockState state, FluidDeviceSpec spec) {
        super(type, pos, state);
        this.spec = spec;
        for (FluidDeviceSpec.In in : spec.in)
            inputs.add(parts.input(NAMES[inputs.size()], TANK, stack -> matches(stack, in.match())));
        output = parts.output("kit_out", TANK);
        var cycle = parts.cycle(spec.ticks).minRpm(spec.minRpm).perRpm(64).heated(spec.heat).cooled(spec.cold)
            .when(this::ready)
            .room(() -> output.fill(result(), IFluidHandler.FluidAction.SIMULATE) == result().getAmount())
            .then(this::run);
        if (spec.pausable)
            cycle.pausedByRedstone();
    }

    private static boolean matches(FluidStack stack, String match) {
        return match.startsWith("#") ? stack.is(TagKey.create(Registries.FLUID, ResourceLocation.parse(match.substring(1))))
            : BuiltInRegistries.FLUID.getKey(stack.getFluid()).equals(ResourceLocation.parse(match));
    }

    private boolean ready() {
        for (int i = 0; i < inputs.size(); i++)
            if (inputs.get(i).getFluidAmount() < spec.in.get(i).mb())
                return false;
        return spec.lift == 0 || sourceBelow();
    }

    private FluidStack result() {
        if (spec.lift > 0)
            return found == null ? FluidStack.EMPTY : new FluidStack(level.getFluidState(found).getType(), spec.lift);
        return new FluidStack(BuiltInRegistries.FLUID.get(ResourceLocation.parse(spec.out)), spec.outMb);
    }

    private boolean sourceBelow() {
        if (level.getGameTime() - surveyed >= 20 || found != null && !level.getFluidState(found).isSource()) {
            surveyed = level.getGameTime();
            found = survey();
        }
        return found != null;
    }

    private @Nullable BlockPos survey() {
        for (int down = 1; down <= spec.depth; down++) {
            BlockPos at = worldPosition.below(down);
            if (!level.isLoaded(at))
                return null;
            BlockState state = level.getBlockState(at);
            FluidState fluid = state.getFluidState();
            if (fluid.isSource() && state.getBlock() instanceof LiquidBlock)
                return spec.only == null || matches(new FluidStack(fluid.getType(), 1), spec.only) ? at : null;
            if (fluid.isEmpty() && state.blocksMotion())
                return null;
        }
        return null;
    }

    private void run() {
        FluidStack made = result();
        if (spec.lift > 0) {
            FluidState fluid = level.getFluidState(found);
            if (!fluid.isSource())
                return;
            if (!endless(fluid)) {
                level.setBlockAndUpdate(found, Blocks.AIR.defaultBlockState());
                surveyed = -100;
            }
        }
        for (int i = 0; i < inputs.size(); i++)
            inputs.get(i).drain(spec.in.get(i).mb(), IFluidHandler.FluidAction.EXECUTE);
        output.fill(made, IFluidHandler.FluidAction.EXECUTE);
    }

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
        if (level == null || level.isClientSide || level.getGameTime() % 10 != 0)
            return;
        for (Direction side : Direction.values()) {
            if (output.isEmpty())
                return;
            if (level.getBlockEntity(worldPosition.relative(side)) instanceof FluidDeviceBlockEntity)
                continue;
            IFluidHandler next = level.getCapability(Capabilities.FluidHandler.BLOCK, worldPosition.relative(side), side.getOpposite());
            if (next == null)
                continue;
            int moved = next.fill(output.getFluid().copy(), IFluidHandler.FluidAction.EXECUTE);
            if (moved > 0) {
                output.drain(moved, IFluidHandler.FluidAction.EXECUTE);
                parts.changed();
            }
        }
    }
}

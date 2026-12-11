package com.more_recipes.even_more_recipes.fluids2.foam;

import java.util.List;

import org.jetbrains.annotations.Nullable;

import com.more_recipes.even_more_recipes.fluids2.Fluids2;
import com.simibubi.create.api.equipment.goggles.IHaveGoggleInformation;
import com.simibubi.create.foundation.blockEntity.SmartBlockEntity;
import com.simibubi.create.foundation.blockEntity.behaviour.BlockEntityBehaviour;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.material.Fluid;
import net.neoforged.neoforge.fluids.FluidStack;
import net.neoforged.neoforge.fluids.capability.IFluidHandler;
import net.neoforged.neoforge.fluids.capability.templates.FluidTank;

/**
 * The Foam Sprayer's tank (4000 mB of PU Foam Mix, fill-only from every side but the front) and its spray loop: every
 * {@link #INTERVAL} ticks (not while powered) it places Foam Insulation in the air blocks of the line in front, at most
 * {@link #RANGE} blocks, {@link #COST} mB each. {@link #fillLine} is shared with {@link FoamSprayerMovementBehaviour}.
 */
public class FoamSprayerBlockEntity extends SmartBlockEntity implements IHaveGoggleInformation {

    public static final int CAPACITY = 4000;
    public static final int INTERVAL = 40;
    /** Longest line of air blocks one stationary spray fills. */
    public static final int RANGE = 6;
    public static final int COST = 50;

    private final FluidTank tank;
    private final IFluidHandler fillOnly;
    private int cooldown;
    private boolean dirty;

    public FoamSprayerBlockEntity(BlockEntityType<?> type, BlockPos pos, BlockState state) {
        super(type, pos, state);
        tank = new FluidTank(CAPACITY, FoamSprayerBlockEntity::isFoam) {
            @Override
            protected void onContentsChanged() {
                dirty = true;
                setChanged();
            }
        };
        fillOnly = new FillOnlyTank();
    }

    public static boolean isFoam(FluidStack stack) {
        if (stack.isEmpty())
            return false;
        Fluid f = stack.getFluid();
        return f == Fluids2.PU_FOAM_MIX.source().get() || f == Fluids2.PU_FOAM_MIX.flowing().get();
    }

    @Override
    public void addBehaviours(List<BlockEntityBehaviour> behaviours) {}

    public @Nullable IFluidHandler fluidHandler(@Nullable Direction side) {
        return side == getBlockState().getValue(FoamSprayerBlock.FACING) ? null : fillOnly;
    }

    @Override
    public void tick() {
        super.tick();
        if (level == null || level.isClientSide)
            return;
        if (dirty && level.getGameTime() % 5 == 0) {
            dirty = false;
            sendData();
        }
        if (level.hasNeighborSignal(worldPosition) || ++cooldown < INTERVAL)
            return;
        cooldown = 0;
        Direction facing = getBlockState().getValue(FoamSprayerBlock.FACING);
        fillLine(level, worldPosition.relative(facing), facing, RANGE, tank);
    }

    /**
     * Places Foam Insulation in the air blocks from {@code start} along {@code facing}, up to {@code range} blocks and
     * stopping at the first block that is neither air nor Foam Insulation; each placed block drains {@link #COST} mB
     * from {@code handler}. Returns whether at least one block was placed.
     */
    public static boolean fillLine(Level level, BlockPos start, Direction facing, int range, IFluidHandler handler) {
        boolean placed = false;
        for (int i = 0; i < range; i++) {
            BlockPos pos = start.relative(facing, i);
            BlockState there = level.getBlockState(pos);
            if (there.is(Foam.FOAM_INSULATION.get()))
                continue;
            if (!there.isAir())
                break;
            if (!drainCost(handler))
                break;
            level.setBlock(pos, Foam.FOAM_INSULATION.get().defaultBlockState(), Block.UPDATE_ALL);
            placed = true;
        }
        return placed;
    }

    /** Drains {@link #COST} mB of PU Foam Mix from any tank of {@code handler}; false (nothing drained) if there is not enough. */
    public static boolean drainCost(IFluidHandler handler) {
        for (int t = 0; t < handler.getTanks(); t++) {
            FluidStack fs = handler.getFluidInTank(t);
            if (!isFoam(fs))
                continue;
            FluidStack want = new FluidStack(fs.getFluid(), COST);
            if (handler.drain(want, IFluidHandler.FluidAction.SIMULATE).getAmount() < COST)
                continue;
            handler.drain(want, IFluidHandler.FluidAction.EXECUTE);
            return true;
        }
        return false;
    }

    @Override
    public void invalidate() {
        super.invalidate();
        invalidateCapabilities();
    }

    @Override
    protected void write(CompoundTag tag, HolderLookup.Provider registries, boolean clientPacket) {
        super.write(tag, registries, clientPacket);
        tag.put("Tank", tank.writeToNBT(registries, new CompoundTag()));
    }

    @Override
    protected void read(CompoundTag tag, HolderLookup.Provider registries, boolean clientPacket) {
        super.read(tag, registries, clientPacket);
        tank.readFromNBT(registries, tag.getCompound("Tank"));
    }

    @Override
    public boolean addToGoggleTooltip(List<Component> tooltip, boolean isPlayerSneaking) {
        tooltip.add(Component.literal("    ").append(getBlockState().getBlock().getName()));
        containedFluidTooltip(tooltip, isPlayerSneaking, fillOnly);
        return true;
    }

    private final class FillOnlyTank implements IFluidHandler {
        @Override
        public int getTanks() {
            return 1;
        }

        @Override
        public FluidStack getFluidInTank(int t) {
            return tank.getFluid();
        }

        @Override
        public int getTankCapacity(int t) {
            return tank.getCapacity();
        }

        @Override
        public boolean isFluidValid(int t, FluidStack stack) {
            return isFoam(stack);
        }

        @Override
        public int fill(FluidStack resource, FluidAction action) {
            return tank.fill(resource, action);
        }

        @Override
        public FluidStack drain(FluidStack resource, FluidAction action) {
            return FluidStack.EMPTY;
        }

        @Override
        public FluidStack drain(int maxDrain, FluidAction action) {
            return FluidStack.EMPTY;
        }
    }
}

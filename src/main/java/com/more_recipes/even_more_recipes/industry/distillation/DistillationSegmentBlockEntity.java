package com.more_recipes.even_more_recipes.industry.distillation;

import java.util.List;

import org.jetbrains.annotations.Nullable;

import com.simibubi.create.api.equipment.goggles.IHaveGoggleInformation;
import com.simibubi.create.foundation.blockEntity.SmartBlockEntity;
import com.simibubi.create.foundation.blockEntity.behaviour.BlockEntityBehaviour;

import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.neoforged.neoforge.fluids.FluidStack;
import net.neoforged.neoforge.fluids.capability.IFluidHandler;
import net.neoforged.neoforge.fluids.capability.templates.FluidTank;

/**
 * One level of a Distillation Column ({@link DistillationLevel}): a {@value #CAPACITY} mB tank (or the capacity a
 * subclass passes to the protected constructor) that only the column below fills (through {@link #outputTank()}) and
 * pipes only drain. Goggles on it show the whole tower (the column's tooltip).
 * <p>
 * The base lookup ({@link #base()}) walks down through levels (at most {@value DistillingRecipe#MAX_LEVELS}) and
 * caches the base's position; the cache is checked cheaply on every call and dropped on a neighbour change.
 */
public class DistillationSegmentBlockEntity extends SmartBlockEntity implements IHaveGoggleInformation, DistillationLevel {

    public static final int CAPACITY = 4000;

    private final FluidTank tank;
    private final IFluidHandler fluidHandler = new DrainOnly();
    private boolean dirty;
    /** Cached position of the base under this segment (a hint: {@link #base()} validates it). */
    private @Nullable BlockPos basePos;

    public DistillationSegmentBlockEntity(BlockEntityType<?> type, BlockPos pos, BlockState state) {
        this(type, pos, state, CAPACITY);
    }

    /** For a subclass with a bigger (or smaller) tank, such as a Compressed Segment. */
    protected DistillationSegmentBlockEntity(BlockEntityType<?> type, BlockPos pos, BlockState state, int capacity) {
        super(type, pos, state);
        tank = new FluidTank(capacity) {
            @Override
            protected void onContentsChanged() {
                dirty = true;
                setChanged();
                if (level != null && !level.isClientSide)
                    level.updateNeighbourForOutputSignal(worldPosition, getBlockState().getBlock());
            }
        };
    }

    @Override
    public void addBehaviours(List<BlockEntityBehaviour> behaviours) {}

    /** The tank itself: the column fills it directly. */
    public FluidTank tank() {
        return tank;
    }

    @Override
    public FluidTank outputTank() {
        return tank;
    }

    /** A plain segment only builds a plain tower. */
    @Override
    public boolean fitsTower(boolean compressedBase) {
        return !compressedBase;
    }

    /** Forgets the cached base position (a neighbour changed); the next {@link #base()} looks again. */
    public void clearBaseCache() {
        basePos = null;
    }

    public IFluidHandler fluidHandler() {
        return fluidHandler;
    }

    @Override
    public void tick() {
        super.tick();
        if (level != null && !level.isClientSide && dirty && level.getGameTime() % 5 == 0) {
            dirty = false;
            sendData();
        }
    }

    /**
     * The column base under this level: walks down through {@link DistillationLevel}s (at most
     * {@value DistillingRecipe#MAX_LEVELS}) to a {@link DistillationColumnBlockEntity} whose tower this level fits.
     * The result is cached by position; the cache is valid while the block entity there is still a column and this
     * level is within the levels it counted, otherwise the walk repeats.
     */
    @Override
    public @Nullable DistillationColumnBlockEntity base() {
        if (level == null)
            return null;
        if (basePos != null && level.getBlockEntity(basePos) instanceof DistillationColumnBlockEntity cached
            && basePos.getX() == worldPosition.getX() && basePos.getZ() == worldPosition.getZ()) {
            int height = worldPosition.getY() - basePos.getY();
            if (height >= 1 && height <= cached.levels())
                return cached;
        }
        basePos = null;
        DistillationLevel[] walked = new DistillationLevel[DistillingRecipe.MAX_LEVELS];
        walked[0] = this;
        int count = 1;
        BlockPos pos = worldPosition;
        for (int i = 0; i < DistillingRecipe.MAX_LEVELS; i++) {
            pos = pos.below();
            BlockEntity be = level.getBlockEntity(pos);
            if (be instanceof DistillationColumnBlockEntity column) {
                for (int k = 0; k < count; k++)
                    if (!walked[k].fitsTower(column.isCompressed()))
                        return null;
                basePos = pos;
                return column;
            }
            if (!(be instanceof DistillationLevel next) || count >= walked.length)
                return null;
            walked[count++] = next;
        }
        return null;
    }

    @Override
    public void invalidate() {
        super.invalidate();
        invalidateCapabilities();
    }

    @Override
    public void write(CompoundTag compound, HolderLookup.Provider registries, boolean clientPacket) {
        compound.put("Tank", tank.writeToNBT(registries, new CompoundTag()));
        super.write(compound, registries, clientPacket);
    }

    @Override
    protected void read(CompoundTag compound, HolderLookup.Provider registries, boolean clientPacket) {
        tank.readFromNBT(registries, compound.getCompound("Tank"));
        super.read(compound, registries, clientPacket);
    }

    @Override
    public boolean addToGoggleTooltip(List<Component> tooltip, boolean isPlayerSneaking) {
        DistillationColumnBlockEntity column = base();
        if (column != null)
            return column.addToGoggleTooltip(tooltip, isPlayerSneaking);
        tooltip.add(Component.literal("    ").append(getBlockState().getBlock().getName()));
        tooltip.add(Component.literal("    ").append(Component.translatable("createevenmorerecipes.distillation.no_column"))
            .withStyle(ChatFormatting.RED));
        containedFluidTooltip(tooltip, isPlayerSneaking, fluidHandler);
        return true;
    }

    /** Pipes take the fluid out; nothing goes in from outside. */
    private class DrainOnly implements IFluidHandler {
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
            return false;
        }

        @Override
        public int fill(FluidStack resource, FluidAction action) {
            return 0;
        }

        @Override
        public FluidStack drain(FluidStack resource, FluidAction action) {
            return tank.drain(resource, action);
        }

        @Override
        public FluidStack drain(int maxDrain, FluidAction action) {
            return tank.drain(maxDrain, action);
        }
    }
}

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
 * One level of a Distillation Column: a {@value #CAPACITY} mB tank that only the column below fills (through
 * {@link #tank()}) and pipes only drain. Goggles on it show the whole tower (the column's tooltip).
 */
public class DistillationSegmentBlockEntity extends SmartBlockEntity implements IHaveGoggleInformation {

    public static final int CAPACITY = 4000;

    private final FluidTank tank = new FluidTank(CAPACITY) {
        @Override
        protected void onContentsChanged() {
            dirty = true;
            setChanged();
        }
    };
    private final IFluidHandler fluidHandler = new DrainOnly();
    private boolean dirty;

    public DistillationSegmentBlockEntity(BlockEntityType<?> type, BlockPos pos, BlockState state) {
        super(type, pos, state);
    }

    @Override
    public void addBehaviours(List<BlockEntityBehaviour> behaviours) {}

    /** The tank itself: the column fills it directly. */
    public FluidTank tank() {
        return tank;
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

    /** The column base under this segment's stack (at most {@value DistillingRecipe#MAX_LEVELS} levels down), or null. */
    public @Nullable DistillationColumnBlockEntity column() {
        if (level == null)
            return null;
        BlockPos pos = worldPosition;
        for (int i = 0; i < DistillingRecipe.MAX_LEVELS; i++) {
            pos = pos.below();
            BlockEntity be = level.getBlockEntity(pos);
            if (be instanceof DistillationColumnBlockEntity column)
                return column;
            if (!(be instanceof DistillationSegmentBlockEntity))
                return null;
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
        DistillationColumnBlockEntity column = column();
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

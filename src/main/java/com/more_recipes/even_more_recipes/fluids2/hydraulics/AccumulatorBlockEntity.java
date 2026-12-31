package com.more_recipes.even_more_recipes.fluids2.hydraulics;

import java.util.List;

import com.more_recipes.even_more_recipes.fluids2.Fluids2;
import com.more_recipes.even_more_recipes.util.OneTankFluidHandler;
import com.simibubi.create.api.equipment.goggles.IHaveGoggleInformation;
import com.simibubi.create.foundation.blockEntity.SmartBlockEntity;
import com.simibubi.create.foundation.blockEntity.behaviour.BlockEntityBehaviour;

import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.neoforged.neoforge.fluids.capability.IFluidHandler;
import net.neoforged.neoforge.fluids.capability.templates.FluidTank;

/**
 * The Hydraulic Accumulator's block entity: a {@value #CAPACITY} mB tank of Hydraulic Fluid (pipes and buckets fill it,
 * nothing drains it). When the drive of its network stops, up to {@value HydraulicNetwork#MAX_ACCUMULATORS} accumulators
 * of the network each spend {@value HydraulicNetwork#HOLD_COST} mB ({@link #spend}) and keep the pressure up for
 * {@value HydraulicNetwork#HOLD_TICKS} ticks each, fading to zero.
 */
public class AccumulatorBlockEntity extends SmartBlockEntity implements IHaveGoggleInformation {

    public static final int CAPACITY = 1000;

    private final FluidTank tank = new FluidTank(CAPACITY, stack -> stack.getFluid().isSame(Fluids2.HYDRAULIC_FLUID.source().get())) {
        @Override
        protected void onContentsChanged() {
            setChanged();
            if (level != null && !level.isClientSide)
                sendData();
        }
    };
    private final IFluidHandler fluidHandler = OneTankFluidHandler.fillOnly(tank);

    public AccumulatorBlockEntity(BlockEntityType<?> type, BlockPos pos, BlockState state) {
        super(type, pos, state);
    }

    @Override
    public void addBehaviours(List<BlockEntityBehaviour> behaviours) {}

    public IFluidHandler fluidHandler() {
        return fluidHandler;
    }

    public FluidTank tank() {
        return tank;
    }

    /** Takes {@code mB} of fluid; false (and nothing taken) when there is less. */
    public boolean spend(int mB) {
        if (tank.getFluidAmount() < mB)
            return false;
        tank.drain(mB, IFluidHandler.FluidAction.EXECUTE);
        return true;
    }

    @Override
    protected void write(CompoundTag compound, HolderLookup.Provider registries, boolean clientPacket) {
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
        HydraulicGoggles.title(tooltip, getBlockState());
        int holds = tank.getFluidAmount() / HydraulicNetwork.HOLD_COST;
        HydraulicGoggles.line(tooltip, "accumulator.holds", holds > 0 ? ChatFormatting.AQUA : ChatFormatting.DARK_GRAY, holds);
        containedFluidTooltip(tooltip, isPlayerSneaking, fluidHandler);
        return true;
    }
}

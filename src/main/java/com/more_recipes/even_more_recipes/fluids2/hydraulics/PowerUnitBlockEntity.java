package com.more_recipes.even_more_recipes.fluids2.hydraulics;

import java.util.List;

import com.simibubi.create.content.kinetics.base.KineticBlockEntity;

import com.more_recipes.even_more_recipes.util.OneTankFluidHandler;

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
 * The Hydraulic Power Unit's block entity. A consumer of shaft power ({@code tier.unitImpact} SU per RPM) that feeds
 * the Hydraulic network it touches: while it is {@link #isDriving driving} the group's power is the unit's RPM times
 * its impact (see {@link HydraulicNetwork}).
 * <p>
 * It drives when it turns (not overstressed), holds fluid, touches a Hydraulic Line and the group is not too big.
 * It uses 1 mB of Hydraulic Fluid per {@value #WORK_TICKS} working ticks (30 s), Synthetic Hydraulic Fluid 1 mB per
 * {@value #SYNTHETIC_WORK_TICKS} (2.5 minutes). Its 2000 mB tank takes fluid from pipes and buckets and never gives
 * it back.
 */
public class PowerUnitBlockEntity extends KineticBlockEntity {

    public static final int TANK_CAPACITY = 2000;
    public static final int WORK_TICKS = 600;
    public static final int SYNTHETIC_WORK_TICKS = 3000;

    /** What the unit is doing (goggles). */
    public enum State { DRIVING, NO_FLUID, NO_LINE, OVERSIZE, STALLED }

    private final FluidTank tank = new FluidTank(TANK_CAPACITY, stack -> HydraulicFluids.isAny(stack)) {
        @Override
        protected void onContentsChanged() {
            setChanged();
            if (level != null && !level.isClientSide)
                sendData();
        }
    };
    private final IFluidHandler fluidHandler = OneTankFluidHandler.fillOnly(tank);

    private int work;
    private boolean driving;
    private State state = State.NO_LINE;
    private int netSize;
    private int netMax;
    private int netConsumers = 1;

    public PowerUnitBlockEntity(BlockEntityType<?> type, BlockPos pos, BlockState blockState) {
        super(type, pos, blockState);
    }

    public HydraulicTier tier() {
        return ((PowerUnitBlock) getBlockState().getBlock()).tier();
    }

    public IFluidHandler fluidHandler() {
        return fluidHandler;
    }

    public FluidTank tank() {
        return tank;
    }

    /** Whether the unit pumped on its last tick. Read by {@link HydraulicNetwork#update}. */
    public State state() {
        return state;
    }

    public int networkSize() {
        return netSize;
    }

    public int networkMax() {
        return netMax;
    }

    public boolean isDriving() {
        return driving;
    }

    public boolean isSynthetic() {
        return HydraulicFluids.isSynthetic(tank.getFluid().getFluid());
    }

    @Override
    public void tick() {
        super.tick();
        if (level == null || level.isClientSide)
            return;
        HydraulicNetwork net = HydraulicNetworks.get(level, worldPosition);
        State next;
        if (net == null || net.lineCount() == 0)
            next = State.NO_LINE;
        else if (net.isOversize())
            next = State.OVERSIZE;
        else if (tank.isEmpty())
            next = State.NO_FLUID;
        else if (getSpeed() == 0)
            next = State.STALLED;
        else
            next = State.DRIVING;
        boolean now = next == State.DRIVING;
        if (now) {
            work++;
            if (work >= (isSynthetic() ? SYNTHETIC_WORK_TICKS : WORK_TICKS)) {
                work = 0;
                tank.drain(1, IFluidHandler.FluidAction.EXECUTE);
            }
        }
        driving = now;
        int size = net == null ? 0 : net.size();
        int max = net == null ? 0 : net.maxSize();
        int consumers = net == null ? 1 : net.consumers();
        if (next != state || size != netSize || max != netMax || consumers != netConsumers) {
            state = next;
            netSize = size;
            netMax = max;
            netConsumers = consumers;
            sendData();
        }
        if (net != null)
            net.update(level.getGameTime());
    }

    @Override
    public void write(CompoundTag compound, HolderLookup.Provider registries, boolean clientPacket) {
        compound.put("Tank", tank.writeToNBT(registries, new CompoundTag()));
        compound.putInt("Work", work);
        compound.putInt("State", state.ordinal());
        compound.putInt("NetSize", netSize);
        compound.putInt("NetMax", netMax);
        compound.putInt("Consumers", netConsumers);
        super.write(compound, registries, clientPacket);
    }

    @Override
    protected void read(CompoundTag compound, HolderLookup.Provider registries, boolean clientPacket) {
        tank.readFromNBT(registries, compound.getCompound("Tank"));
        work = compound.getInt("Work");
        state = State.values()[Math.max(0, Math.min(State.values().length - 1, compound.getInt("State")))];
        driving = state == State.DRIVING;
        netSize = compound.getInt("NetSize");
        netMax = compound.getInt("NetMax");
        netConsumers = compound.getInt("Consumers");
        super.read(compound, registries, clientPacket);
    }

    @Override
    public boolean addToGoggleTooltip(List<Component> tooltip, boolean isPlayerSneaking) {
        HydraulicGoggles.title(tooltip, getBlockState());
        switch (state) {
            case DRIVING -> HydraulicGoggles.line(tooltip, "state.driving", ChatFormatting.AQUA);
            case NO_FLUID -> HydraulicGoggles.line(tooltip, "state.no_fluid", ChatFormatting.GOLD);
            case NO_LINE -> HydraulicGoggles.line(tooltip, "state.no_line", ChatFormatting.DARK_GRAY);
            case OVERSIZE -> HydraulicGoggles.line(tooltip, "state.oversize", ChatFormatting.RED);
            case STALLED -> HydraulicGoggles.line(tooltip, "state.stalled", ChatFormatting.GOLD);
        }
        if (netSize > 0) {
            HydraulicGoggles.line(tooltip, "network", state == State.OVERSIZE ? ChatFormatting.RED : ChatFormatting.GRAY, netSize, netMax);
            HydraulicGoggles.line(tooltip, "consumers", ChatFormatting.GRAY, netConsumers);
        }
        containedFluidTooltip(tooltip, isPlayerSneaking, fluidHandler);
        super.addToGoggleTooltip(tooltip, isPlayerSneaking);
        return true;
    }
}

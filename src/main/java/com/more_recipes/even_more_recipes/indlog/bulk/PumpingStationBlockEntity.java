package com.more_recipes.even_more_recipes.indlog.bulk;

import java.util.List;

import com.more_recipes.even_more_recipes.fluids.mechanics.FluidHazards;
import com.more_recipes.even_more_recipes.indlog.twins.TieredLogistics;
import com.simibubi.create.content.kinetics.base.HorizontalKineticBlock;
import com.simibubi.create.content.kinetics.base.KineticBlockEntity;

import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.neoforged.neoforge.capabilities.Capabilities;
import net.neoforged.neoforge.fluids.FluidStack;
import net.neoforged.neoforge.fluids.FluidUtil;
import net.neoforged.neoforge.fluids.capability.IFluidHandler;

/**
 * Moves fluid from the fluid handler behind it to the one in front of it ({@value #PER_RPM} mB per tick per RPM,
 * slowed by viscosity), straight through, with no tank. Between two tanks, Racks, Fluid Packagers, Rail Tanks or
 * anything else with a handler; it needs no pipe.
 */
public class PumpingStationBlockEntity extends KineticBlockEntity {

    /** Stress per RPM. */
    public static final double STRESS_IMPACT = 8;
    public static final int PER_RPM = 4;

    public enum Status { NO_ROTATION, NO_SOURCE, NO_TARGET, IDLE, PUMPING }

    private Status status = Status.NO_ROTATION;
    private int lastRate;

    public PumpingStationBlockEntity(BlockEntityType<?> type, BlockPos pos, BlockState state) {
        super(type, pos, state);
    }

    public Direction facing() {
        return getBlockState().getValue(HorizontalKineticBlock.HORIZONTAL_FACING);
    }

    public Status status() {
        return status;
    }

    @Override
    public void tick() {
        super.tick();
        if (level == null || level.isClientSide)
            return;
        Status now = Status.NO_ROTATION;
        int moved = 0;
        float speed = Math.abs(getSpeed());
        if (speed > 0) {
            Direction out = facing();
            IFluidHandler source = level.getCapability(Capabilities.FluidHandler.BLOCK, worldPosition.relative(out.getOpposite()), out);
            IFluidHandler target = level.getCapability(Capabilities.FluidHandler.BLOCK, worldPosition.relative(out), out.getOpposite());
            if (source == null)
                now = Status.NO_SOURCE;
            else if (target == null)
                now = Status.NO_TARGET;
            else {
                FluidStack probe = source.drain(1, IFluidHandler.FluidAction.SIMULATE);
                int rate = Math.max(1, (int) (speed * PER_RPM * TieredLogistics.throughput(TieredLogistics.of(getBlockState())) / Math.max(1, FluidHazards.viscosityDivisor(probe))));
                FluidStack transferred = probe.isEmpty() ? FluidStack.EMPTY : FluidUtil.tryFluidTransfer(target, source, rate, true);
                moved = transferred.getAmount();
                now = moved > 0 ? Status.PUMPING : Status.IDLE;
            }
        }
        if (now != status || (now == Status.PUMPING && moved != lastRate && level.getGameTime() % 20 == 0)) {
            status = now;
            lastRate = moved;
            notifyUpdate();
        }
    }

    @Override
    public void write(CompoundTag compound, HolderLookup.Provider registries, boolean clientPacket) {
        compound.putInt("Status", status.ordinal());
        compound.putInt("Rate", lastRate);
        super.write(compound, registries, clientPacket);
    }

    @Override
    protected void read(CompoundTag compound, HolderLookup.Provider registries, boolean clientPacket) {
        Status[] all = Status.values();
        status = all[Math.max(0, Math.min(all.length - 1, compound.getInt("Status")))];
        lastRate = compound.getInt("Rate");
        super.read(compound, registries, clientPacket);
    }

    @Override
    public boolean addToGoggleTooltip(List<Component> tooltip, boolean isPlayerSneaking) {
        tooltip.add(Component.literal("    ").append(getBlockState().getBlock().getName()));
        ChatFormatting colour = status == Status.PUMPING ? ChatFormatting.GREEN
            : status == Status.IDLE ? ChatFormatting.YELLOW : ChatFormatting.RED;
        tooltip.add(Component.literal("    ").append(Component.translatable("createevenmorerecipes.pumping_station.status",
            Component.translatable("createevenmorerecipes.pumping_station.status." + status.name().toLowerCase()).withStyle(colour)))
            .withStyle(ChatFormatting.GRAY));
        if (status == Status.PUMPING)
            tooltip.add(Component.literal("    ").append(Component.translatable("createevenmorerecipes.pumping_station.rate",
                lastRate * 20)).withStyle(ChatFormatting.AQUA));
        TieredLogistics.of(getBlockState()).addGoggleLine(tooltip);
        super.addToGoggleTooltip(tooltip, isPlayerSneaking);
        return true;
    }
}

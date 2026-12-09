package com.more_recipes.even_more_recipes.fluids.airintake;

import java.util.List;

import org.jetbrains.annotations.Nullable;

import com.more_recipes.even_more_recipes.fluids.DrainOnlyHandler;
import com.more_recipes.even_more_recipes.fluids.ExpansionFluids;
import com.simibubi.create.content.kinetics.base.DirectionalKineticBlock;
import com.simibubi.create.content.kinetics.base.KineticBlockEntity;

import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.neoforged.neoforge.fluids.FluidStack;
import net.neoforged.neoforge.fluids.capability.IFluidHandler;
import net.neoforged.neoforge.fluids.capability.templates.FluidTank;

/**
 * The Air Intake: pumps Compressed Air, {@value #RATE_PER_SECOND} mB/s at 64 RPM (linear with the speed, either
 * direction), into an 8000 mB drain-only tank. It works only while the 3x3 of blocks directly in front of its face is
 * all air (looked at every {@value #SCAN_INTERVAL} ticks). Goggles say why it is idle.
 */
public class AirIntakeBlockEntity extends KineticBlockEntity {

    /** Stress per RPM. */
    public static final double STRESS_IMPACT = 4;
    public static final int CAPACITY = 8000;
    /** mB per second at 64 RPM. */
    public static final int RATE_PER_SECOND = 500;
    public static final int SCAN_INTERVAL = 20;

    public enum Status { PUMPING, NO_ROTATION, BLOCKED, FULL }

    public final FluidTank tank = new FluidTank(CAPACITY) {
        @Override
        protected void onContentsChanged() {
            setChanged();
        }
    };

    private float pending;
    private int scan;
    private Status status = Status.NO_ROTATION;
    private boolean siteOpen = false;

    public AirIntakeBlockEntity(BlockEntityType<?> type, BlockPos pos, BlockState state) {
        super(type, pos, state);
    }

    public Direction shaftSide() {
        return getBlockState().getValue(DirectionalKineticBlock.FACING).getOpposite();
    }

    /** Drain only, from every face except the shaft's. */
    public @Nullable IFluidHandler fluidHandler(@Nullable Direction side) {
        return side != null && side == shaftSide() ? null : new DrainOnlyHandler(tank);
    }

    public Status status() {
        return status;
    }

    /** True if the 3x3 of blocks in front of the face {@code facing} of {@code pos} is all air. */
    public static boolean frontIsOpen(Level level, BlockPos pos, Direction facing) {
        BlockPos centre = pos.relative(facing);
        Direction.Axis axis = facing.getAxis();
        Direction u = axis == Direction.Axis.Y ? Direction.EAST : Direction.UP;
        Direction v = axis == Direction.Axis.Y ? Direction.SOUTH : (axis == Direction.Axis.X ? Direction.SOUTH : Direction.EAST);
        for (int a = -1; a <= 1; a++)
            for (int b = -1; b <= 1; b++)
                if (!level.getBlockState(centre.relative(u, a).relative(v, b)).isAir())
                    return false;
        return true;
    }

    @Override
    public void tick() {
        super.tick();
        if (level == null || level.isClientSide)
            return;
        if (scan-- <= 0) {
            scan = SCAN_INTERVAL;
            siteOpen = frontIsOpen(level, worldPosition, getBlockState().getValue(DirectionalKineticBlock.FACING));
        }
        Status now;
        float speed = Math.abs(getSpeed());
        if (speed == 0)
            now = Status.NO_ROTATION;
        else if (!siteOpen)
            now = Status.BLOCKED;
        else if (tank.getFluidAmount() >= CAPACITY)
            now = Status.FULL;
        else
            now = Status.PUMPING;
        if (now == Status.PUMPING) {
            pending += RATE_PER_SECOND / 20f * speed / 64f;
            int whole = (int) pending;
            if (whole > 0) {
                pending -= whole;
                tank.fill(new FluidStack(ExpansionFluids.COMPRESSED_AIR.source().get(), whole), IFluidHandler.FluidAction.EXECUTE);
            }
        }
        if (now != status) {
            status = now;
            notifyUpdate();
        }
    }

    @Override
    public void invalidate() {
        super.invalidate();
        invalidateCapabilities();
    }

    @Override
    public void write(CompoundTag compound, HolderLookup.Provider registries, boolean clientPacket) {
        compound.put("Tank", tank.writeToNBT(registries, new CompoundTag()));
        compound.putInt("Status", status.ordinal());
        compound.putFloat("Pending", pending);
        super.write(compound, registries, clientPacket);
    }

    @Override
    protected void read(CompoundTag compound, HolderLookup.Provider registries, boolean clientPacket) {
        tank.readFromNBT(registries, compound.getCompound("Tank"));
        Status[] all = Status.values();
        status = all[Math.max(0, Math.min(all.length - 1, compound.getInt("Status")))];
        pending = compound.getFloat("Pending");
        super.read(compound, registries, clientPacket);
    }

    @Override
    public boolean addToGoggleTooltip(List<Component> tooltip, boolean isPlayerSneaking) {
        tooltip.add(Component.literal("    ").append(getBlockState().getBlock().getName()));
        ChatFormatting colour = status == Status.PUMPING ? ChatFormatting.GREEN : ChatFormatting.RED;
        tooltip.add(Component.literal("    ").append(Component.translatable("createevenmorerecipes.air_intake.status",
            Component.translatable("createevenmorerecipes.air_intake.status." + status.name().toLowerCase())
                .withStyle(colour))).withStyle(ChatFormatting.GRAY));
        if (status == Status.PUMPING)
            tooltip.add(Component.literal("    ").append(Component.translatable("createevenmorerecipes.air_intake.rate",
                Math.round(RATE_PER_SECOND * Math.abs(getSpeed()) / 64f))).withStyle(ChatFormatting.AQUA));
        containedFluidTooltip(tooltip, isPlayerSneaking, new DrainOnlyHandler(tank));
        super.addToGoggleTooltip(tooltip, isPlayerSneaking);
        return true;
    }
}

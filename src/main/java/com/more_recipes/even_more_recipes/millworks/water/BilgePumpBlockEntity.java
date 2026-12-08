package com.more_recipes.even_more_recipes.millworks.water;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;

import org.jetbrains.annotations.Nullable;

import com.simibubi.create.content.kinetics.base.DirectionalKineticBlock;
import com.simibubi.create.content.kinetics.base.KineticBlockEntity;

import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.BucketPickup;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.material.FluidState;
import net.minecraft.world.level.material.Fluids;
import net.neoforged.neoforge.fluids.FluidStack;
import net.neoforged.neoforge.fluids.capability.IFluidHandler;
import net.neoforged.neoforge.fluids.capability.templates.FluidTank;

/**
 * The Bilge Pump: removes water SOURCE blocks (and un-waterlogs blocks) in the 7x7x7 cube centred
 * {@value #CENTRE_DISTANCE} blocks in front of it. Every {@code max(5, 320 / |RPM|)} ticks it removes the nearest one and
 * adds 1000 mB to its 8000 mB tank; it stops while the tank is full. The cube is scanned once and the list cached for
 * {@value #SCAN_CACHE} ticks (dropped when a removal fails). Block positions stay in the pump's own level, so a Sable
 * sub-level needs no conversion here.
 */
public class BilgePumpBlockEntity extends KineticBlockEntity {

    public static final double STRESS_IMPACT = 6;
    public static final int CAPACITY = 8000;
    public static final int PER_BLOCK = 1000;
    public static final int RADIUS = 3;
    public static final int CENTRE_DISTANCE = 4;
    public static final int SCAN_CACHE = 100;
    public static final int MIN_INTERVAL = 5;
    public static final int INTERVAL_NUMERATOR = 320;

    private final FluidTank tank = new FluidTank(CAPACITY, stack -> stack.getFluid() == Fluids.WATER) {
        @Override
        protected void onContentsChanged() {
            tankDirty = true;
            setChanged();
        }
    };
    private final IFluidHandler drainOnly = new DrainOnly();
    private boolean tankDirty;
    private int timer;
    private @Nullable List<BlockPos> candidates;
    private int next;
    private long scannedAt;

    public BilgePumpBlockEntity(BlockEntityType<?> type, BlockPos pos, BlockState state) {
        super(type, pos, state);
    }

    public Direction facing() {
        return getBlockState().getValue(DirectionalKineticBlock.FACING);
    }

    public FluidTank tank() {
        return tank;
    }

    /** Drain only, from every side but the front. */
    @Nullable
    public IFluidHandler fluidHandler(@Nullable Direction side) {
        return side == facing() ? null : drainOnly;
    }

    public static int intervalFor(float rpm) {
        return Math.max(MIN_INTERVAL, (int) (INTERVAL_NUMERATOR / Math.max(1f, Math.abs(rpm))));
    }

    @Override
    public void tick() {
        super.tick();
        if (!(level instanceof net.minecraft.server.level.ServerLevel server))
            return;
        long time = server.getGameTime();
        if (tankDirty && time % 10 == 0) {
            tankDirty = false;
            sendData();
        }
        float speed = Math.abs(getSpeed());
        if (speed == 0 || tank.getSpace() < PER_BLOCK)
            return;
        if (++timer < intervalFor(speed))
            return;
        timer = 0;
        removeOne(server, time);
    }

    private void removeOne(net.minecraft.server.level.ServerLevel server, long time) {
        if (candidates == null || time - scannedAt >= SCAN_CACHE || time < scannedAt)
            scan(server, time);
        while (next < candidates.size()) {
            BlockPos pos = candidates.get(next++);
            BlockState state = server.getBlockState(pos);
            FluidState fluid = state.getFluidState();
            if (fluid.getType() != Fluids.WATER || !(state.getBlock() instanceof BucketPickup pickup))
                continue; // gone since the scan: try the next one
            ItemStack bucket = pickup.pickupBlock(null, server, pos, state);
            if (bucket.isEmpty()) {
                candidates = null; // a failed removal drops the cache
                return;
            }
            tank.fill(new FluidStack(Fluids.WATER, PER_BLOCK), IFluidHandler.FluidAction.EXECUTE);
            return;
        }
    }

    /** Lists the water sources of the cube, nearest to the pump first. */
    private void scan(net.minecraft.server.level.ServerLevel server, long time) {
        scannedAt = time;
        next = 0;
        BlockPos centre = worldPosition.relative(facing(), CENTRE_DISTANCE);
        List<BlockPos> found = new ArrayList<>();
        for (BlockPos pos : BlockPos.betweenClosed(centre.offset(-RADIUS, -RADIUS, -RADIUS), centre.offset(RADIUS, RADIUS, RADIUS))) {
            if (!server.isLoaded(pos))
                continue;
            BlockState state = server.getBlockState(pos);
            FluidState fluid = state.getFluidState();
            if (fluid.getType() == Fluids.WATER && fluid.isSource() && state.getBlock() instanceof BucketPickup)
                found.add(pos.immutable());
        }
        found.sort(Comparator.comparingDouble(pos -> pos.distSqr(worldPosition)));
        candidates = found;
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
        String key = "createevenmorerecipes.millworks.bilge_pump.";
        tooltip.add(Component.literal("    ").append(getBlockState().getBlock().getName()));
        tooltip.add(Component.literal("    ").append(Component.translatable(key + "tank", tank.getFluidAmount(), CAPACITY)
            .withStyle(ChatFormatting.AQUA)));
        if (tank.getSpace() < PER_BLOCK)
            tooltip.add(Component.literal("    ").append(Component.translatable(key + "full").withStyle(ChatFormatting.GOLD)));
        super.addToGoggleTooltip(tooltip, isPlayerSneaking);
        return true;
    }

    /** A water tank that pipes can drain and nothing can fill. */
    private final class DrainOnly implements IFluidHandler {
        @Override
        public int getTanks() {
            return 1;
        }

        @Override
        public FluidStack getFluidInTank(int index) {
            return tank.getFluid();
        }

        @Override
        public int getTankCapacity(int index) {
            return CAPACITY;
        }

        @Override
        public boolean isFluidValid(int index, FluidStack stack) {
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

package com.more_recipes.even_more_recipes.maintenance.service;

import java.util.List;
import java.util.UUID;

import org.jetbrains.annotations.Nullable;

import com.more_recipes.even_more_recipes.lubrication.GreaseItem;
import com.more_recipes.even_more_recipes.lubrication.Lubricant;
import com.more_recipes.even_more_recipes.lubrication.Lubrications;
import com.more_recipes.even_more_recipes.maintenance.BuffChannel;
import com.more_recipes.even_more_recipes.maintenance.BuffGrade;
import com.more_recipes.even_more_recipes.maintenance.BuffGrades;
import com.more_recipes.even_more_recipes.maintenance.BuffItem;
import com.more_recipes.even_more_recipes.maintenance.MachineBuffs;
import com.simibubi.create.api.equipment.goggles.IHaveGoggleInformation;
import com.simibubi.create.content.logistics.BigItemStack;
import com.simibubi.create.content.logistics.packagePort.PackagePortBlockEntity;
import com.simibubi.create.content.logistics.packagerLink.LogisticallyLinkedBehaviour.RequestType;
import com.simibubi.create.content.logistics.packagerLink.LogisticsManager;
import com.simibubi.create.content.logistics.stockTicker.PackageOrderWithCrafts;
import com.simibubi.create.foundation.blockEntity.SmartBlockEntity;
import com.simibubi.create.foundation.blockEntity.behaviour.BlockEntityBehaviour;
import com.simibubi.create.foundation.blockEntity.behaviour.ValueBoxTransform;
import com.simibubi.create.foundation.blockEntity.behaviour.filtering.FilteringBehaviour;
import com.simibubi.create.foundation.blockEntity.behaviour.scrollValue.ScrollValueBehaviour;

import net.createmod.catnip.math.VecHelper;
import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.fluids.FluidStack;
import net.neoforged.neoforge.fluids.FluidUtil;

/**
 * Service Gauge. The filter picks a channel: a buff item its channel, a grease or a lubricant container Lubrication, a
 * container of coolant or cutting fluid that channel. Every {@value #CHECK_TICKS} ticks it reads the machine behind it:
 * comparator 1-15 = time left / the channel's maximum (0 when off), and {@code POWERED} while below the threshold
 * (percent, default 25). Placed from a tuned item (click a Stock Link with it, like a Factory Gauge), it orders the
 * filter item (count = the filter's amount) to the address of a Frogport next to it when below the threshold, at most
 * once per {@value #REQUEST_TICKS} ticks.
 */
public class ServiceGaugeBlockEntity extends SmartBlockEntity implements IHaveGoggleInformation {

    public static final int CHECK_TICKS = 10;
    public static final int REQUEST_TICKS = 200;
    public static final int DEFAULT_THRESHOLD = 25;
    private static final String KEY = "createevenmorerecipes.maintenance.service_gauge.";

    // Set in addBehaviours, which runs inside the super constructor: no initialisers.
    private FilteringBehaviour filter;
    private ScrollValueBehaviour threshold;
    private @Nullable UUID network;
    private long lastRequest = Long.MIN_VALUE / 2;
    private int signal;
    private int remaining = -1;
    private int maxTicks;

    public ServiceGaugeBlockEntity(BlockEntityType<?> type, BlockPos pos, BlockState state) {
        super(type, pos, state);
    }

    @Override
    public void addBehaviours(List<BlockEntityBehaviour> behaviours) {
        behaviours.add(filter = new FilteringBehaviour(this, new FaceSlot(5, 8)).showCount()
            .withCallback(stack -> lastRequest = Long.MIN_VALUE / 2));
        filter.setLabel(Component.translatable(KEY + "channel"));
        behaviours.add(threshold = new ScrollValueBehaviour(Component.translatable(KEY + "threshold"), this,
            new FaceSlot(11, 8)).between(0, 100).withFormatter(v -> v + "%"));
        threshold.setValue(DEFAULT_THRESHOLD);
    }

    /** A Lubrication target is {@code null} with {@code lube} true; a buff channel otherwise. */
    public record Target(boolean lube, @Nullable BuffChannel channel) {}

    public static @Nullable Target targetOf(ItemStack stack) {
        if (stack.isEmpty())
            return null;
        if (stack.getItem() instanceof BuffItem item)
            return new Target(false, item.grade().channel());
        if (stack.getItem() instanceof GreaseItem)
            return new Target(true, null);
        FluidStack fluid = FluidUtil.getFluidContained(stack).orElse(FluidStack.EMPTY);
        if (fluid.isEmpty())
            return null;
        if (Lubricant.isLubricant(fluid))
            return new Target(true, null);
        BuffGrade grade = BuffGrades.forFluid(fluid.getFluid());
        return grade == null ? null : new Target(false, grade.channel());
    }

    public @Nullable BlockEntity machine() {
        if (level == null)
            return null;
        Direction facing = getBlockState().getValue(ServiceGaugeBlock.FACING);
        return Lubrications.resolve(level.getBlockEntity(worldPosition.relative(facing.getOpposite())));
    }

    public int comparatorSignal() {
        return signal;
    }

    @Override
    public void tick() {
        super.tick();
        if (level == null || level.isClientSide || level.getGameTime() % CHECK_TICKS != 0)
            return;
        Target target = targetOf(filter.getFilter());
        BlockEntity machine = machine();
        int ticks = -1;
        int max = 1;
        if (target != null && machine != null) {
            if (target.lube() && Lubrications.isMachine(machine)) {
                ticks = Lubrications.remainingTicks(machine);
                max = Lubrications.MAX_TICKS;
            } else if (!target.lube() && MachineBuffs.accepts(machine, target.channel())) {
                ticks = MachineBuffs.remainingTicks(machine, target.channel());
                max = target.channel().maxTicks();
            }
        }
        int newSignal = ticks <= 0 ? 0 : Math.max(1, Math.min(15, (int) Math.ceil(ticks * 15.0 / max)));
        boolean below = ticks >= 0 && ticks * 100L < (long) threshold.getValue() * max;
        if (ticks != remaining || max != maxTicks) {
            remaining = ticks;
            maxTicks = max;
            sendData();
        }
        if (newSignal != signal) {
            signal = newSignal;
            level.updateNeighbourForOutputSignal(worldPosition, getBlockState().getBlock());
        }
        BlockState state = getBlockState();
        if (state.getValue(ServiceGaugeBlock.POWERED) != below)
            level.setBlock(worldPosition, state.setValue(ServiceGaugeBlock.POWERED, below), 3);
        if (below)
            request();
    }

    private void request() {
        long now = level.getGameTime();
        if (network == null || filter.getFilter().isEmpty() || now - lastRequest < REQUEST_TICKS)
            return;
        String address = address();
        if (address == null)
            return;
        lastRequest = now;
        int amount = Math.max(1, filter.getAmount());
        LogisticsManager.broadcastPackageRequest(network, RequestType.RESTOCK, PackageOrderWithCrafts.simple(
            List.of(new BigItemStack(filter.getFilter().copyWithCount(1), amount))), null, address);
        setChanged();
    }

    /** The address of a Frogport next to the gauge that accepts packages, or null. */
    public @Nullable String address() {
        for (Direction direction : Direction.values())
            if (level.getBlockEntity(worldPosition.relative(direction)) instanceof PackagePortBlockEntity port
                && port.acceptsPackages && port.addressFilter != null && !port.addressFilter.isBlank())
                return port.addressFilter;
        return null;
    }

    public @Nullable UUID network() {
        return network;
    }

    @Override
    protected void write(CompoundTag tag, HolderLookup.Provider registries, boolean clientPacket) {
        super.write(tag, registries, clientPacket);
        if (network != null)
            tag.putUUID("Freq", network);
        tag.putLong("LastRequest", lastRequest);
        tag.putInt("Signal", signal);
        tag.putInt("Remaining", remaining);
        tag.putInt("MaxTicks", maxTicks);
    }

    @Override
    protected void read(CompoundTag tag, HolderLookup.Provider registries, boolean clientPacket) {
        super.read(tag, registries, clientPacket);
        network = tag.hasUUID("Freq") ? tag.getUUID("Freq") : null;
        lastRequest = tag.contains("LastRequest") ? tag.getLong("LastRequest") : Long.MIN_VALUE / 2;
        signal = tag.getInt("Signal");
        remaining = tag.contains("Remaining") ? tag.getInt("Remaining") : -1;
        maxTicks = tag.getInt("MaxTicks");
    }

    @Override
    public boolean addToGoggleTooltip(List<Component> tooltip, boolean isPlayerSneaking) {
        tooltip.add(Component.literal("    ").append(getBlockState().getBlock().getName()));
        if (remaining < 0) {
            tooltip.add(Component.literal("    ").append(Component.translatable(KEY + "idle")).withStyle(ChatFormatting.DARK_GRAY));
        } else {
            boolean low = remaining * 100L < (long) threshold.getValue() * Math.max(1, maxTicks);
            tooltip.add(Component.literal("    ").append(Component.translatable(KEY + "left", MachineBuffs.time(remaining),
                threshold.getValue())).withStyle(low ? ChatFormatting.RED : ChatFormatting.GREEN));
        }
        if (network != null)
            tooltip.add(Component.literal("    ").append(Component.translatable(KEY + "tuned")).withStyle(ChatFormatting.GOLD));
        return true;
    }

    /** A value box on the gauge's dial face (the face pointing away from the machine). */
    private static class FaceSlot extends ValueBoxTransform.Sided {

        private final float x;
        private final float y;

        FaceSlot(float x, float y) {
            this.x = x;
            this.y = y;
        }

        @Override
        protected Vec3 getSouthLocation() {
            return VecHelper.voxelSpace(x, y, 3.05);
        }

        @Override
        protected boolean isSideActive(BlockState state, Direction direction) {
            return state.getValue(ServiceGaugeBlock.FACING) == direction;
        }

        @Override
        public float getScale() {
            return 0.35f;
        }
    }
}

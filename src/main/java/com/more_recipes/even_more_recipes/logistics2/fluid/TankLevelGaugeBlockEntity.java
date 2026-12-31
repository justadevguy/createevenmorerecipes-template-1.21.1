package com.more_recipes.even_more_recipes.logistics2.fluid;

import java.util.List;
import java.util.UUID;

import org.jetbrains.annotations.Nullable;

import com.more_recipes.even_more_recipes.canister.CanisterItem;
import com.more_recipes.even_more_recipes.logistics2.orders.OrderSlipData;
import com.more_recipes.even_more_recipes.logistics2.orders.OrderSlips;
import com.simibubi.create.api.equipment.goggles.IHaveGoggleInformation;
import com.simibubi.create.content.logistics.BigItemStack;
import com.simibubi.create.content.logistics.packager.InventorySummary;
import com.simibubi.create.content.logistics.packagerLink.LogisticallyLinkedBehaviour.RequestType;
import com.simibubi.create.content.logistics.packagerLink.LogisticsManager;
import com.simibubi.create.foundation.blockEntity.SmartBlockEntity;
import com.simibubi.create.foundation.blockEntity.behaviour.BlockEntityBehaviour;
import com.simibubi.create.foundation.blockEntity.behaviour.CenteredSideValueBoxTransform;
import com.simibubi.create.foundation.blockEntity.behaviour.filtering.FilteringBehaviour;
import com.simibubi.create.foundation.blockEntity.behaviour.scrollValue.ScrollOptionBehaviour;
import com.simibubi.create.foundation.blockEntity.behaviour.scrollValue.ScrollValueBehaviour;

import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.neoforged.neoforge.capabilities.Capabilities;
import net.neoforged.neoforge.fluids.capability.IFluidHandler;

/**
 * The Tank Level Gauge's settings and reading. Settings through value boxes: an Order Slip (top, a ghost copy: the
 * player keeps the slip), the threshold (front, 5-95 %), the signal mode (left and right). The network comes from the
 * item as {@code Freq}, like the Stock Sensor's.
 * <p>
 * Every {@link #READ_INTERVAL} ticks it reads the tank (signal, low lamp). Every {@link #ORDER_INTERVAL} ticks, while
 * the tank plus what is on the way is below the threshold, it sends the slip's order to its network
 * ({@link OrderSlips#send}, short stock sends what there is). What is on the way is the fluid in the canisters it
 * ordered: it shrinks as the tank rises and is forgotten after {@link #TRANSIT_EXPIRY} ticks, so a lost package never
 * blocks it for good. It never sends twice within {@link #MIN_GAP} ticks.
 */
public class TankLevelGaugeBlockEntity extends SmartBlockEntity implements IHaveGoggleInformation, TankReadout {

    public static final int READ_INTERVAL = 10;
    public static final int ORDER_INTERVAL = 40;
    public static final int MIN_GAP = 200;
    public static final int TRANSIT_EXPIRY = 20 * 60 * 5;

    public enum Status { NO_TANK, NO_SLIP, ENOUGH, ORDERED, NOT_IN_STOCK }

    private UUID network;
    // Set in addBehaviours, which runs inside the super constructor: no initialisers.
    private FilteringBehaviour slip;
    private ScrollValueBehaviour threshold;
    private ScrollOptionBehaviour<TankGaugeMode> mode;

    private int signal;
    private Status status = Status.NO_SLIP;
    private long inTransit;
    private long transitUntil;
    private long lastSent = Long.MIN_VALUE / 2;
    private long lastAmount = -1;
    private int timer;

    public TankLevelGaugeBlockEntity(BlockEntityType<?> type, BlockPos pos, BlockState state) {
        super(type, pos, state);
        network = UUID.randomUUID();
    }

    @Override
    public void addBehaviours(List<BlockEntityBehaviour> behaviours) {
        slip = new FilteringBehaviour(this, new CenteredSideValueBoxTransform((state, face) -> face == Direction.UP))
            .withPredicate(OrderSlips::isSlip);
        slip.setLabel(Component.translatable("createevenmorerecipes.tank_level_gauge.slip"));
        behaviours.add(slip);

        threshold = new ScrollValueBehaviour(Component.translatable("createevenmorerecipes.tank_level_gauge.threshold"), this,
            new CenteredSideValueBoxTransform((state, face) -> face == state.getValue(TankLevelGaugeBlock.FACING))) {
            { value = 5; }
        };
        threshold.between(1, 19);
        threshold.withFormatter(step -> (step * 5) + "%");
        threshold.withCallback(value -> refreshSoon());
        behaviours.add(threshold);

        mode = new ScrollOptionBehaviour<>(TankGaugeMode.class, Component.translatable("createevenmorerecipes.tank_level_gauge.mode"),
            this, new CenteredSideValueBoxTransform((state, face) -> face.getAxis().isHorizontal()
                && face.getAxis() != state.getValue(TankLevelGaugeBlock.FACING).getAxis()));
        mode.withCallback(value -> refreshSoon());
        behaviours.add(mode);
    }

    public UUID network() {
        return network;
    }

    public int thresholdPercent() {
        return threshold == null ? 25 : Math.clamp(threshold.getValue(), 1, 19) * 5;
    }

    public TankGaugeMode mode() {
        return mode == null ? TankGaugeMode.LEVEL : mode.get();
    }

    public int signal() {
        return signal;
    }

    public Status status() {
        return status;
    }

    @Nullable
    @Override
    public IFluidHandler tank() {
        if (level == null)
            return null;
        Direction facing = getBlockState().getValue(TankLevelGaugeBlock.FACING);
        BlockPos pos = worldPosition.relative(facing.getOpposite());
        if (!level.isLoaded(pos))
            return null;
        return level.getCapability(Capabilities.FluidHandler.BLOCK, pos, facing);
    }

    // --- ticking ---

    private void refreshSoon() {
        if (level != null && !level.isClientSide)
            readTank();
    }

    @Override
    public void tick() {
        super.tick();
        if (level == null || level.isClientSide || ++timer % READ_INTERVAL != 0)
            return;
        Reading reading = readTank();
        if (timer % ORDER_INTERVAL == 0)
            order(reading);
    }

    private Reading readTank() {
        Reading reading = TankReadout.read(tank());
        long now = level.getGameTime();
        if (lastAmount >= 0 && reading.amount() > lastAmount)
            inTransit = Math.max(0, inTransit - (reading.amount() - lastAmount));
        if (now > transitUntil)
            inTransit = 0;
        lastAmount = reading.amount();

        int newSignal = mode().signal(reading.amount(), reading.capacity(), thresholdPercent());
        boolean low = reading.capacity() > 0 && reading.amount() * 100 < (long) thresholdPercent() * reading.capacity();
        BlockState state = getBlockState();
        if (state.getValue(TankLevelGaugeBlock.POWERED) != low)
            level.setBlock(worldPosition, state.setValue(TankLevelGaugeBlock.POWERED, low), 3);
        if (newSignal != signal) {
            signal = newSignal;
            level.updateNeighborsAt(worldPosition, state.getBlock());
            for (Direction side : Direction.values())
                level.updateNeighborsAt(worldPosition.relative(side), state.getBlock());
            notifyUpdate();
        }
        return reading;
    }

    private void order(Reading reading) {
        Status before = status;
        status = computeOrder(reading);
        if (status != before)
            notifyUpdate();
    }

    private Status computeOrder(Reading reading) {
        if (reading.capacity() <= 0)
            return Status.NO_TANK;
        OrderSlipData data = slip == null ? null : OrderSlips.data(slip.getFilter());
        if (data == null)
            return Status.NO_SLIP;
        long wantedAtLeast = (long) thresholdPercent() * reading.capacity();
        if ((reading.amount() + inTransit) * 100 >= wantedAtLeast)
            return inTransit > 0 ? Status.ORDERED : Status.ENOUGH;
        long now = level.getGameTime();
        if (now - lastSent < MIN_GAP)
            return inTransit > 0 ? Status.ORDERED : status;

        long volume = volumeOf(data);
        OrderSlips.Result result = OrderSlips.send(network, data, true, RequestType.RESTOCK);
        if (result == OrderSlips.Result.EMPTY)
            return Status.NO_SLIP;
        if (result == OrderSlips.Result.NOT_IN_STOCK)
            return Status.NOT_IN_STOCK;
        lastSent = now;
        inTransit += volume;
        transitUntil = now + TRANSIT_EXPIRY;
        setChanged();
        return Status.ORDERED;
    }

    /** mB of fluid in the canisters of the order that the network can send now (what a partial send would cut it to). */
    private long volumeOf(OrderSlipData data) {
        InventorySummary stock = LogisticsManager.getSummaryOfNetwork(network, true);
        long volume = 0;
        for (BigItemStack wanted : data.order().stacks()) {
            if (!CanisterStock.isCanister(wanted.stack))
                continue;
            int sent = Math.min(wanted.count, stock.getCountOf(wanted.stack));
            volume += (long) CanisterItem.contents(wanted.stack).getAmount() * sent;
        }
        return volume;
    }

    // --- saving ---

    @Override
    protected void write(CompoundTag tag, HolderLookup.Provider registries, boolean clientPacket) {
        super.write(tag, registries, clientPacket);
        tag.putUUID("Freq", network);
        tag.putInt("Signal", signal);
        tag.putString("Status", status.name());
        tag.putLong("InTransit", inTransit);
        if (!clientPacket) {
            tag.putLong("TransitUntil", transitUntil);
            tag.putLong("LastSent", lastSent);
        }
    }

    @Override
    protected void read(CompoundTag tag, HolderLookup.Provider registries, boolean clientPacket) {
        super.read(tag, registries, clientPacket);
        if (tag.hasUUID("Freq"))
            network = tag.getUUID("Freq");
        signal = tag.getInt("Signal");
        try {
            status = Status.valueOf(tag.getString("Status"));
        } catch (IllegalArgumentException e) {
            status = Status.NO_SLIP;
        }
        inTransit = tag.getLong("InTransit");
        if (!clientPacket) {
            transitUntil = tag.getLong("TransitUntil");
            lastSent = tag.contains("LastSent") ? tag.getLong("LastSent") : Long.MIN_VALUE / 2;
        }
    }

    // --- goggles ---

    @Override
    public boolean addToGoggleTooltip(List<Component> tooltip, boolean isPlayerSneaking) {
        tooltip.add(Component.literal("    ").append(Component.translatable("block.createevenmorerecipes.tank_level_gauge")));
        Reading reading = TankReadout.read(tank());
        if (reading.capacity() <= 0) {
            tooltip.add(Component.literal("    ").append(Component.translatable("createevenmorerecipes.canister_packager.no_tank")
                .withStyle(ChatFormatting.RED)));
            return true;
        }
        Component fluid = reading.fluid().isEmpty()
            ? Component.translatable("createevenmorerecipes.canister_packager.empty")
            : reading.fluid().getHoverName();
        tooltip.add(gray("level", fluid.copy().withStyle(ChatFormatting.WHITE),
            white(reading.percent() + "%"), white(thresholdPercent() + "%")));
        tooltip.add(gray("signal", Component.literal(String.valueOf(signal)).withStyle(ChatFormatting.RED),
            Component.translatable(mode().getTranslationKey()).withStyle(ChatFormatting.AQUA)));
        if (inTransit > 0)
            tooltip.add(gray("in_transit", white(TankReadout.mb(inTransit))));
        tooltip.add(Component.literal("    ").append(Component.translatable(
            "createevenmorerecipes.tank_level_gauge.status." + status.name().toLowerCase()).withStyle(switch (status) {
                case ENOUGH, ORDERED -> ChatFormatting.GREEN;
                case NO_SLIP -> ChatFormatting.GRAY;
                case NOT_IN_STOCK -> ChatFormatting.GOLD;
                case NO_TANK -> ChatFormatting.RED;
            })));
        return true;
    }

    private static Component gray(String key, Object... args) {
        return Component.literal("    ").append(Component.translatable("createevenmorerecipes.tank_level_gauge.goggles." + key, args)
            .withStyle(ChatFormatting.GRAY));
    }

    private static Component white(String text) {
        return Component.literal(text).withStyle(ChatFormatting.WHITE);
    }

    /** The slip's ghost copy, for tests. */
    public ItemStack slip() {
        return slip == null ? ItemStack.EMPTY : slip.getFilter();
    }

    /** Sets the slip slot (tests and Ponder). */
    public void setSlip(ItemStack stack) {
        if (slip != null)
            slip.setFilter(stack);
    }
}

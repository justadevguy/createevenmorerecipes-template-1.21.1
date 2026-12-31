package com.more_recipes.even_more_recipes.logistics2.sensor;

import com.more_recipes.even_more_recipes.supply.FluidStock;
import java.util.List;
import java.util.UUID;

import com.more_recipes.even_more_recipes.canister.CanisterItem;
import com.more_recipes.even_more_recipes.logistics2.fluid.CanisterStock;
import com.simibubi.create.api.equipment.goggles.IHaveGoggleInformation;
import com.simibubi.create.content.logistics.packager.InventorySummary;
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

/**
 * The sensor's settings (item filter on top, threshold on the front, mode on the back; the network comes from the item
 * as {@code Freq}, like the Network Monitor) and its reading. It asks Create's network summary (cached by Create for a
 * second) once a second and again the moment a setting changes, so it costs nothing in between.
 */
public class StockSensorBlockEntity extends SmartBlockEntity implements IHaveGoggleInformation {

    /** The threshold values the scroll steps through: finer at the low end, 1 to 16,384 in 24 steps. */
    public static final int[] STEPS = { 1, 2, 4, 8, 16, 32, 48, 64, 96, 128, 192, 256, 384, 512, 768, 1024, 1536, 2048,
        3072, 4096, 6144, 8192, 12288, 16384 };

    private UUID network;
    // Set in addBehaviours, which runs inside the super constructor: no initialisers.
    private FilteringBehaviour filter;
    private ScrollValueBehaviour threshold;
    private ScrollOptionBehaviour<StockSensorMode> mode;
    private int stock;
    private int signal;

    public StockSensorBlockEntity(BlockEntityType<?> type, BlockPos pos, BlockState state) {
        super(type, pos, state);
        network = UUID.randomUUID();
        setLazyTickRate(20);
    }

    @Override
    public void addBehaviours(List<BlockEntityBehaviour> behaviours) {
        filter = new FilteringBehaviour(this, new CenteredSideValueBoxTransform((state, face) -> face == Direction.UP))
            .withCallback(stack -> refreshSoon());
        behaviours.add(filter);

        threshold = new ScrollValueBehaviour(Component.translatable("createevenmorerecipes.stock_sensor.threshold"), this,
            new CenteredSideValueBoxTransform((state, face) -> face == state.getValue(StockSensorBlock.FACING))) {
            { value = 8; }
        };
        threshold.between(1, STEPS.length);
        threshold.withFormatter(step -> String.valueOf(STEPS[Math.clamp(step, 1, STEPS.length) - 1]));
        threshold.withCallback(value -> refreshSoon());
        behaviours.add(threshold);

        mode = new ScrollOptionBehaviour<>(StockSensorMode.class, Component.translatable("createevenmorerecipes.stock_sensor.mode"),
            this, new CenteredSideValueBoxTransform((state, face) -> face == state.getValue(StockSensorBlock.FACING).getOpposite()));
        mode.withCallback(value -> refreshSoon());
        behaviours.add(mode);
    }

    public UUID network() {
        return network;
    }

    public void tune(UUID network) {
        this.network = network;
        refreshSoon();
    }

    public ItemStack filter() {
        return filter == null ? ItemStack.EMPTY : filter.getFilter();
    }

    public int thresholdValue() {
        return threshold == null ? STEPS[7] : STEPS[Math.clamp(threshold.getValue(), 1, STEPS.length) - 1];
    }

    public StockSensorMode mode() {
        return mode == null ? StockSensorMode.FILL : mode.get();
    }

    /** The stock read last (of the filter, or of everything with no filter). */
    public int stock() {
        return stock;
    }

    public int signal() {
        return signal;
    }

    private void refreshSoon() {
        if (level != null && !level.isClientSide)
            refresh();
    }

    @Override
    public void lazyTick() {
        super.lazyTick();
        if (level != null && !level.isClientSide)
            refresh();
    }

    private void refresh() {
        InventorySummary summary = LogisticsManager.getSummaryOfNetwork(network, false);
        ItemStack item = filter();
        // A filled Canister as the filter counts buckets of its fluid over every canister, whatever the size.
        int count = CanisterStock.isFilledCanister(item)
            ? CanisterStock.buckets(CanisterStock.amountOf(summary, CanisterItem.contents(item)))
            : FluidStock.itemsMatching(summary, filter::test);
        int newSignal = mode().signal(count, thresholdValue());
        boolean changed = count != stock || newSignal != signal;
        stock = count;
        if (newSignal != signal) {
            signal = newSignal;
            BlockState state = getBlockState();
            boolean lit = signal > 0;
            if (state.getValue(StockSensorBlock.POWERED) != lit)
                level.setBlock(worldPosition, state.setValue(StockSensorBlock.POWERED, lit), 3);
            level.updateNeighborsAt(worldPosition, state.getBlock());
            for (Direction side : Direction.values())
                level.updateNeighborsAt(worldPosition.relative(side), state.getBlock());
        }
        if (changed)
            notifyUpdate();
    }

    @Override
    protected void write(CompoundTag tag, HolderLookup.Provider registries, boolean clientPacket) {
        super.write(tag, registries, clientPacket);
        tag.putUUID("Freq", network);
        tag.putInt("Stock", stock);
        tag.putInt("Signal", signal);
    }

    @Override
    protected void read(CompoundTag tag, HolderLookup.Provider registries, boolean clientPacket) {
        super.read(tag, registries, clientPacket);
        if (tag.hasUUID("Freq"))
            network = tag.getUUID("Freq");
        stock = tag.getInt("Stock");
        signal = tag.getInt("Signal");
    }

    @Override
    public boolean addToGoggleTooltip(List<Component> tooltip, boolean isPlayerSneaking) {
        tooltip.add(Component.literal("    ").append(Component.translatable("block.createevenmorerecipes.stock_sensor")));
        ItemStack item = filter();
        Component what = item.isEmpty() ? Component.translatable("createevenmorerecipes.stock_sensor.goggles.everything")
            : CanisterStock.isFilledCanister(item)
                ? Component.translatable("createevenmorerecipes.dispatch_core.fluid_goal", CanisterItem.contents(item).getHoverName())
            : item.getHoverName();
        tooltip.add(Component.literal("    ").append(Component.translatable("createevenmorerecipes.stock_sensor.goggles.stock",
            Component.literal(String.valueOf(stock)).withStyle(ChatFormatting.GOLD),
            Component.literal(String.valueOf(thresholdValue())).withStyle(ChatFormatting.AQUA), what).withStyle(ChatFormatting.GRAY)));
        tooltip.add(Component.literal("    ").append(Component.translatable("createevenmorerecipes.stock_sensor.goggles.signal",
            Component.literal(String.valueOf(signal)).withStyle(ChatFormatting.RED),
            Component.translatable(mode().getTranslationKey()).withStyle(ChatFormatting.AQUA)).withStyle(ChatFormatting.GRAY)));
        return true;
    }
}

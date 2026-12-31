package com.more_recipes.even_more_recipes.casing_expansion.gauge;

import java.util.ArrayList;
import java.util.List;

import com.more_recipes.even_more_recipes.compat.sable.SableCompat;
import com.simibubi.create.api.equipment.goggles.IHaveGoggleInformation;
import com.simibubi.create.content.logistics.factoryBoard.FactoryPanelBehaviour;
import com.simibubi.create.content.logistics.factoryBoard.FactoryPanelBlockEntity;
import com.simibubi.create.foundation.blockEntity.SmartBlockEntity;
import com.simibubi.create.foundation.blockEntity.behaviour.BlockEntityBehaviour;
import com.simibubi.create.foundation.utility.CreateLang;

import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.nbt.NbtUtils;
import net.minecraft.nbt.Tag;
import net.minecraft.network.chat.Component;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;

/**
 * Monitors up to {@link #MAX_GAUGES} nearby Factory Gauges on {@code lazyTick} (never scanning chunks every tick).
 * Distances are checked through {@link SableCompat}.
 */
public class SteelGaugeAggregatorBlockEntity extends SmartBlockEntity implements IHaveGoggleInformation {

    public static final int MAX_GAUGES = 16;
    public static final int SCAN_RADIUS = 12;

    private final List<BlockPos> linkedGauges = new ArrayList<>();
    private int totalPanels;
    private int satisfiedPanels;
    private int stalledPanels;
    private int rescanCooldown;

    public SteelGaugeAggregatorBlockEntity(BlockEntityType<?> type, BlockPos pos, BlockState state) {
        super(type, pos, state);
        setLazyTickRate(20);
    }

    @Override
    public void addBehaviours(List<BlockEntityBehaviour> behaviours) {}

    public int totalPanels() {
        return totalPanels;
    }

    public int satisfiedPanels() {
        return satisfiedPanels;
    }

    public int stalledPanels() {
        return stalledPanels;
    }

    public boolean isPaused() {
        return getBlockState().getOptionalValue(SteelGaugeAggregatorBlock.PAUSED).orElse(false);
    }

    public int comparatorOutput() {
        if (totalPanels <= 0)
            return 0;
        return Math.min(15, Math.round(15f * satisfiedPanels / totalPanels));
    }

    /** Scans a small bounding box around this aggregator once on placement or periodic slow refresh. */
    public void rescanNearby() {
        if (level == null || level.isClientSide)
            return;
        linkedGauges.clear();
        for (int dx = -SCAN_RADIUS; dx <= SCAN_RADIUS && linkedGauges.size() < MAX_GAUGES; dx++) {
            for (int dy = -6; dy <= 6 && linkedGauges.size() < MAX_GAUGES; dy++) {
                for (int dz = -SCAN_RADIUS; dz <= SCAN_RADIUS && linkedGauges.size() < MAX_GAUGES; dz++) {
                    BlockPos p = worldPosition.offset(dx, dy, dz);
                    if (!level.isLoaded(p))
                        continue;
                    if (level.getBlockEntity(p) instanceof FactoryPanelBlockEntity
                        && SableCompat.distanceSqr(level, worldPosition, p) <= SCAN_RADIUS * SCAN_RADIUS) {
                        linkedGauges.add(p.immutable());
                    }
                }
            }
        }
        setChanged();
    }

    @Override
    public void lazyTick() {
        super.lazyTick();
        if (level == null || level.isClientSide)
            return;
        if (rescanCooldown-- <= 0 || linkedGauges.isEmpty()) {
            rescanCooldown = 10; // ~10s at lazyTickRate=20
            rescanNearby();
        }
        int total = 0;
        int ok = 0;
        int stalled = 0;
        for (BlockPos p : linkedGauges) {
            if (!level.isLoaded(p) || !(level.getBlockEntity(p) instanceof FactoryPanelBlockEntity be))
                continue;
            for (FactoryPanelBehaviour panel : be.panels.values()) {
                if (panel == null || !panel.isActive())
                    continue;
                total++;
                if (panel.satisfied)
                    ok++;
                else if (panel.waitingForNetwork || panel.redstonePowered)
                    stalled++;
            }
        }
        if (total != totalPanels || ok != satisfiedPanels || stalled != stalledPanels) {
            totalPanels = total;
            satisfiedPanels = ok;
            stalledPanels = stalled;
            BlockState state = getBlockState();
            boolean shouldStall = stalled > 0;
            if (state.hasProperty(SteelGaugeAggregatorBlock.STALLED)
                && state.getValue(SteelGaugeAggregatorBlock.STALLED) != shouldStall) {
                level.setBlock(worldPosition, state.setValue(SteelGaugeAggregatorBlock.STALLED, shouldStall), Block.UPDATE_ALL);
            }
            level.updateNeighbourForOutputSignal(worldPosition, state.getBlock());
            sendData();
        }
    }

    @Override
    protected void write(CompoundTag tag, HolderLookup.Provider registries, boolean clientPacket) {
        super.write(tag, registries, clientPacket);
        tag.putInt("Total", totalPanels);
        tag.putInt("Satisfied", satisfiedPanels);
        tag.putInt("Stalled", stalledPanels);
        ListTag list = new ListTag();
        for (BlockPos p : linkedGauges)
            list.add(NbtUtils.writeBlockPos(p));
        tag.put("Gauges", list);
    }

    @Override
    protected void read(CompoundTag tag, HolderLookup.Provider registries, boolean clientPacket) {
        super.read(tag, registries, clientPacket);
        totalPanels = tag.getInt("Total");
        satisfiedPanels = tag.getInt("Satisfied");
        stalledPanels = tag.getInt("Stalled");
        linkedGauges.clear();
        ListTag list = tag.getList("Gauges", Tag.TAG_INT_ARRAY);
        for (int i = 0; i < list.size(); i++) {
            int[] arr = list.getIntArray(i);
            if (arr.length == 3)
                linkedGauges.add(new BlockPos(arr[0], arr[1], arr[2]));
        }
    }

    @Override
    public boolean addToGoggleTooltip(List<Component> tooltip, boolean isPlayerSneaking) {
        CreateLang.builder().add(Component.translatable("tooltip.createevenmorerecipes.steel_gauge_aggregator.title")
            .withStyle(ChatFormatting.WHITE)).forGoggles(tooltip);
        CreateLang.builder().add(Component.translatable("tooltip.createevenmorerecipes.steel_gauge_aggregator.status",
            satisfiedPanels, totalPanels).withStyle(satisfiedPanels == totalPanels && totalPanels > 0 ? ChatFormatting.GREEN : ChatFormatting.GOLD))
            .forGoggles(tooltip);
        if (stalledPanels > 0)
            CreateLang.builder().add(Component.translatable("tooltip.createevenmorerecipes.steel_gauge_aggregator.stalled",
                stalledPanels).withStyle(ChatFormatting.RED)).forGoggles(tooltip);
        if (isPaused())
            CreateLang.builder().add(Component.translatable("tooltip.createevenmorerecipes.steel_gauge_aggregator.paused")
                .withStyle(ChatFormatting.GRAY)).forGoggles(tooltip);
        return true;
    }
}
